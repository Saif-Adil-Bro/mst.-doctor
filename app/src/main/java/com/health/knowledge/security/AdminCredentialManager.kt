package com.health.knowledge.security

import java.security.SecureRandom

sealed class AdminLoginOutcome {
    data object Unlocked : AdminLoginOutcome()
    data object PasswordChangeRequired : AdminLoginOutcome()
    data object SetupRequired : AdminLoginOutcome()
    data class Failed(val lockRemainingMillis: Long = 0L) : AdminLoginOutcome()
}

sealed class AdminSetupOutcome {
    data class Success(val recoveryCode: String) : AdminSetupOutcome()
    data class Failure(val message: String, val lockRemainingMillis: Long = 0L) : AdminSetupOutcome()
}

sealed class AdminResetOutcome {
    data class Success(val newRecoveryCode: String) : AdminResetOutcome()
    data class Failure(val message: String, val lockRemainingMillis: Long = 0L) : AdminResetOutcome()
}

sealed class AdminPasswordChangeOutcome {
    data class Success(val newRecoveryCode: String? = null) : AdminPasswordChangeOutcome()
    data class Failure(val message: String) : AdminPasswordChangeOutcome()
}

interface AdminCredentialStorage {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
    fun getInt(key: String, defaultValue: Int): Int
    fun putInt(key: String, value: Int)
    fun getLong(key: String, defaultValue: Long): Long
    fun putLong(key: String, value: Long)
}

object AdminCredentialKeys {
    // Reuses the existing preference keys so existing installs are detected.
    const val PASSWORD_HASH = "admin_password_sha256_hash"
    const val RECOVERY_HASH = "admin_recovery_sha256_hash"
    const val LEGACY_PASSWORD = "admin_password"
    const val FAILED_ATTEMPTS = "admin_login_failed_attempts"
    const val LOCKOUT_UNTIL = "admin_login_lockout_until"
}

/**
 * Pure, JVM-testable admin credential state machine.
 *
 * - First run requires creating a strong password and generates a one-time recovery code.
 * - Password and recovery code are stored only as salted PBKDF2 hashes.
 * - Old static-salt SHA-256 credentials are accepted only once to force a password change.
 * - Old/default recovery codes are never accepted.
 * - Changing a password or recovery code invalidates the old value immediately.
 * - Repeated failures lock admin login for a cooling-off period stored in persistent storage.
 */
class AdminCredentialManager(
    private val storage: AdminCredentialStorage,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val random: SecureRandom = SecureRandom()
) {
    private var legacyPasswordVerified = false

    private fun storedPasswordHash(): String? {
        val saved = storage.getString(AdminCredentialKeys.PASSWORD_HASH)?.takeIf { it.isNotBlank() }
        if (saved != null) return saved

        // Migrate legacy plaintext key once into the legacy hash format so the owner
        // can log in and is then forced to set a new strong password.
        val legacyPlain = storage.getString(AdminCredentialKeys.LEGACY_PASSWORD)?.takeIf { it.isNotBlank() }
        if (legacyPlain != null) {
            val migrated = PasswordHasher.legacySha256(legacyPlain)
            storage.putString(AdminCredentialKeys.PASSWORD_HASH, migrated)
            storage.remove(AdminCredentialKeys.LEGACY_PASSWORD)
            return migrated
        }
        return null
    }

    fun isSetupRequired(): Boolean = storedPasswordHash().isNullOrBlank()

    fun requiresPasswordChange(): Boolean {
        val stored = storedPasswordHash() ?: return false
        return !PasswordHasher.isModernHash(stored)
    }

    fun hasModernRecoveryCode(): Boolean {
        return PasswordHasher.isModernHash(storage.getString(AdminCredentialKeys.RECOVERY_HASH))
    }

    fun lockRemainingMillis(): Long {
        return lockoutState().remainingMillis(clock())
    }

    fun isLockedOut(): Boolean = lockRemainingMillis() > 0L

    private fun lockoutState(): AdminLockoutState {
        val failed = storage.getInt(AdminCredentialKeys.FAILED_ATTEMPTS, 0)
        val until = storage.getLong(AdminCredentialKeys.LOCKOUT_UNTIL, 0L)
        val now = clock()
        if (until > 0L && until <= now) {
            saveLockout(AdminLockoutState())
            return AdminLockoutState()
        }
        return AdminLockoutState(failedAttempts = failed, lockoutUntilMillis = until)
    }

    private fun saveLockout(state: AdminLockoutState) {
        storage.putInt(AdminCredentialKeys.FAILED_ATTEMPTS, state.failedAttempts)
        storage.putLong(AdminCredentialKeys.LOCKOUT_UNTIL, state.lockoutUntilMillis)
    }

    private fun registerFailure(): Long {
        val now = clock()
        val next = AdminLoginGuard.registerFailure(lockoutState(), now)
        saveLockout(next)
        return next.remainingMillis(now)
    }

    private fun clearFailures() {
        saveLockout(AdminLoginGuard.registerSuccess())
    }

    fun verifyPassword(inputPassword: String): AdminLoginOutcome {
        val now = clock()
        val remaining = lockoutState().remainingMillis(now)
        if (remaining > 0L) {
            legacyPasswordVerified = false
            return AdminLoginOutcome.Failed(remaining)
        }

        val stored = storedPasswordHash()
        if (stored.isNullOrBlank()) {
            legacyPasswordVerified = false
            return AdminLoginOutcome.SetupRequired
        }

        val isModern = PasswordHasher.isModernHash(stored)
        val matched = if (isModern) {
            PasswordHasher.verify(inputPassword, stored)
        } else {
            PasswordHasher.matchesLegacySha256(inputPassword, stored)
        }

        if (!matched) {
            legacyPasswordVerified = false
            val lockRemaining = registerFailure()
            return AdminLoginOutcome.Failed(lockRemaining)
        }

        clearFailures()
        if (isModern) {
            legacyPasswordVerified = false
            return AdminLoginOutcome.Unlocked
        }

        // Legacy/default credential: allow this login only to force a new password.
        legacyPasswordVerified = true
        return AdminLoginOutcome.PasswordChangeRequired
    }

    fun completeFirstRunSetup(newPassword: String): AdminSetupOutcome {
        if (!isSetupRequired()) {
            return AdminSetupOutcome.Failure("অ্যাডমিন পাসওয়ার্ড ইতিমধ্যে সেট করা আছে")
        }
        return createCredentials(newPassword)
    }

    fun completeForcedPasswordChange(newPassword: String): AdminSetupOutcome {
        if (!legacyPasswordVerified) {
            return AdminSetupOutcome.Failure("পুরনো পাসওয়ার্ড দিয়ে লগইন নিশ্চিত করুন")
        }
        if (!requiresPasswordChange()) {
            legacyPasswordVerified = false
            return AdminSetupOutcome.Failure("পুরনো পাসওয়ার্ড আর ব্যবহারযোগ্য নয়")
        }
        return createCredentials(newPassword)
    }

    private fun createCredentials(newPassword: String): AdminSetupOutcome {
        if (!AdminPasswordPolicy.isStrongPassword(newPassword)) {
            return AdminSetupOutcome.Failure(WEAK_PASSWORD_MESSAGE)
        }
        val recoveryCode = RecoveryCodeGenerator.generate(random)
        val passwordHash = PasswordHasher.hash(newPassword, random)
        val recoveryHash = PasswordHasher.hash(RecoveryCodeGenerator.normalize(recoveryCode), random)
        storage.putString(AdminCredentialKeys.PASSWORD_HASH, passwordHash)
        storage.putString(AdminCredentialKeys.RECOVERY_HASH, recoveryHash)
        storage.remove(AdminCredentialKeys.LEGACY_PASSWORD)
        legacyPasswordVerified = false
        clearFailures()
        return AdminSetupOutcome.Success(recoveryCode)
    }

    fun resetPasswordWithRecovery(inputRecoveryCode: String, newPassword: String): AdminResetOutcome {
        val now = clock()
        val remaining = lockoutState().remainingMillis(now)
        if (remaining > 0L) {
            return AdminResetOutcome.Failure(LOCKED_MESSAGE, remaining)
        }

        val storedRecoveryHash = storage.getString(AdminCredentialKeys.RECOVERY_HASH)?.takeIf { it.isNotBlank() }
        if (storedRecoveryHash == null || !PasswordHasher.isModernHash(storedRecoveryHash)) {
            // No modern recovery code exists. Legacy/default recovery codes are never accepted.
            val lockRemaining = registerFailure()
            return AdminResetOutcome.Failure(INVALID_RECOVERY_MESSAGE, lockRemaining)
        }

        val normalized = RecoveryCodeGenerator.normalize(inputRecoveryCode)
        if (normalized.isEmpty() || !PasswordHasher.verify(normalized, storedRecoveryHash)) {
            val lockRemaining = registerFailure()
            return AdminResetOutcome.Failure(INVALID_RECOVERY_MESSAGE, lockRemaining)
        }

        if (!AdminPasswordPolicy.isStrongPassword(newPassword)) {
            return AdminResetOutcome.Failure(WEAK_PASSWORD_MESSAGE)
        }

        // Invalidate the used recovery code and generate a new one immediately.
        val newRecoveryCode = RecoveryCodeGenerator.generate(random)
        val passwordHash = PasswordHasher.hash(newPassword, random)
        val recoveryHash = PasswordHasher.hash(RecoveryCodeGenerator.normalize(newRecoveryCode), random)
        storage.putString(AdminCredentialKeys.PASSWORD_HASH, passwordHash)
        storage.putString(AdminCredentialKeys.RECOVERY_HASH, recoveryHash)
        storage.remove(AdminCredentialKeys.LEGACY_PASSWORD)
        legacyPasswordVerified = false
        clearFailures()
        return AdminResetOutcome.Success(newRecoveryCode)
    }

    fun changePassword(newPassword: String, newRecoveryCode: String = ""): AdminPasswordChangeOutcome {
        if (!AdminPasswordPolicy.isStrongPassword(newPassword)) {
            return AdminPasswordChangeOutcome.Failure(WEAK_PASSWORD_MESSAGE)
        }

        val existingRecoveryHash = storage.getString(AdminCredentialKeys.RECOVERY_HASH)
            ?.takeIf { PasswordHasher.isModernHash(it) }
        val suppliedRecovery = newRecoveryCode.trim()
        val recoveryHash: String
        val generatedRecoveryCode: String?

        if (suppliedRecovery.isNotEmpty()) {
            val normalized = RecoveryCodeGenerator.normalize(suppliedRecovery)
            if (normalized.length < MIN_CUSTOM_RECOVERY_LENGTH) {
                return AdminPasswordChangeOutcome.Failure(
                    "রিকভারি কোড কমপক্ষে $MIN_CUSTOM_RECOVERY_LENGTH অক্ষরের হতে হবে"
                )
            }
            recoveryHash = PasswordHasher.hash(normalized, random)
            generatedRecoveryCode = null
        } else if (existingRecoveryHash != null) {
            recoveryHash = existingRecoveryHash
            generatedRecoveryCode = null
        } else {
            val generated = RecoveryCodeGenerator.generate(random)
            recoveryHash = PasswordHasher.hash(RecoveryCodeGenerator.normalize(generated), random)
            generatedRecoveryCode = generated
        }

        storage.putString(AdminCredentialKeys.PASSWORD_HASH, PasswordHasher.hash(newPassword, random))
        storage.putString(AdminCredentialKeys.RECOVERY_HASH, recoveryHash)
        storage.remove(AdminCredentialKeys.LEGACY_PASSWORD)
        legacyPasswordVerified = false
        clearFailures()
        return AdminPasswordChangeOutcome.Success(generatedRecoveryCode)
    }

    /**
     * Adopts remote hashes only when they use the modern PBKDF2 format and the
     * device has no modern credential yet. This migrates existing installs and
     * prevents a legacy/default remote hash from downgrading local credentials.
     */
    fun adoptRemoteCredentials(remotePasswordHash: String?, remoteRecoveryHash: String?) {
        if (!PasswordHasher.isModernHash(remotePasswordHash)) return
        val localPasswordHash = storage.getString(AdminCredentialKeys.PASSWORD_HASH)?.takeIf { it.isNotBlank() }
        if (localPasswordHash == null || !PasswordHasher.isModernHash(localPasswordHash)) {
            storage.putString(AdminCredentialKeys.PASSWORD_HASH, remotePasswordHash!!)
            storage.remove(AdminCredentialKeys.LEGACY_PASSWORD)
            legacyPasswordVerified = false
        }
        if (PasswordHasher.isModernHash(remoteRecoveryHash)) {
            val localRecovery = storage.getString(AdminCredentialKeys.RECOVERY_HASH)
            if (!PasswordHasher.isModernHash(localRecovery)) {
                storage.putString(AdminCredentialKeys.RECOVERY_HASH, remoteRecoveryHash!!)
            }
        }
    }

    fun currentPasswordHashForSync(): String? {
        return storage.getString(AdminCredentialKeys.PASSWORD_HASH)
            ?.takeIf { PasswordHasher.isModernHash(it) }
    }

    fun currentRecoveryHashForSync(): String? {
        return storage.getString(AdminCredentialKeys.RECOVERY_HASH)
            ?.takeIf { PasswordHasher.isModernHash(it) }
    }

    companion object {
        const val MIN_CUSTOM_RECOVERY_LENGTH = 8

        const val WEAK_PASSWORD_MESSAGE =
            "পাসওয়ার্ড কমপক্ষে ১০ অক্ষরের হতে হবে এবং এতে বড় হাতের ও ছোট হাতের ইংরেজি অক্ষর এবং একটি সংখ্যা থাকতে হবে"
        const val INVALID_RECOVERY_MESSAGE = "রিকভারি কোড সঠিক নয়"
        const val LOCKED_MESSAGE = "অনেকবার ভুল চেষ্টা হয়েছে। কিছুক্ষণ পরে আবার চেষ্টা করুন"
    }
}

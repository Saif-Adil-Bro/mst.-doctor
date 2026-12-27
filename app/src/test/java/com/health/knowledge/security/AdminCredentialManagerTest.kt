package com.health.knowledge.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminCredentialManagerTest {

    private class InMemoryStorage : AdminCredentialStorage {
        val strings = mutableMapOf<String, String>()
        val ints = mutableMapOf<String, Int>()
        val longs = mutableMapOf<String, Long>()

        override fun getString(key: String): String? = strings[key]
        override fun putString(key: String, value: String) {
            strings[key] = value
        }
        override fun remove(key: String) {
            strings.remove(key)
        }
        override fun getInt(key: String, defaultValue: Int): Int = ints[key] ?: defaultValue
        override fun putInt(key: String, value: Int) {
            ints[key] = value
        }
        override fun getLong(key: String, defaultValue: Long): Long = longs[key] ?: defaultValue
        override fun putLong(key: String, value: Long) {
            longs[key] = value
        }
    }

    private val strongPassword = "StrongPass123"
    private val anotherStrongPassword = "SecondPass456"

    @Test
    fun `pbkdf2 hash verifies correct secret and rejects wrong secret`() {
        val hash1 = PasswordHasher.hash(strongPassword)
        val hash2 = PasswordHasher.hash(strongPassword)

        assertTrue(PasswordHasher.isModernHash(hash1))
        assertNotEquals(hash1, hash2) // random salt per hash
        assertTrue(hash1.startsWith("pbkdf2:"))
        assertTrue(PasswordHasher.verify(strongPassword, hash1))
        assertFalse(PasswordHasher.verify("WrongPass123", hash1))
        assertFalse(PasswordHasher.verify(strongPassword, "not-a-hash"))
        assertFalse(PasswordHasher.verify(strongPassword, PasswordHasher.legacySha256(strongPassword)))
    }

    @Test
    fun `password policy rejects weak passwords and accepts strong ones`() {
        assertFalse(AdminPasswordPolicy.isStrongPassword(""))
        assertFalse(AdminPasswordPolicy.isStrongPassword("Short1A"))
        assertFalse(AdminPasswordPolicy.isStrongPassword("alllowercase123"))
        assertFalse(AdminPasswordPolicy.isStrongPassword("ALLUPPERCASE123"))
        assertFalse(AdminPasswordPolicy.isStrongPassword("NoDigitsHere"))
        assertTrue(AdminPasswordPolicy.isStrongPassword(strongPassword))
    }

    @Test
    fun `legacy static-salt credential forces password change and legacy recovery is rejected`() {
        val storage = InMemoryStorage()
        val legacySecret = "old-legacy-secret"
        val legacyHash = PasswordHasher.legacySha256(legacySecret)
        storage.putString(AdminCredentialKeys.PASSWORD_HASH, legacyHash)
        storage.putString(AdminCredentialKeys.RECOVERY_HASH, PasswordHasher.legacySha256("old-legacy-recovery"))

        val manager = AdminCredentialManager(storage)

        assertTrue(manager.requiresPasswordChange())
        assertFalse(manager.isSetupRequired())
        assertEquals(AdminLoginOutcome.PasswordChangeRequired, manager.verifyPassword(legacySecret))

        // Old static-salt recovery hash must never be accepted.
        val resetOutcome = manager.resetPasswordWithRecovery("old-legacy-recovery", anotherStrongPassword)
        assertTrue(resetOutcome is AdminResetOutcome.Failure)
        assertFalse(manager.isSetupRequired())
        assertTrue(manager.requiresPasswordChange())
    }

    @Test
    fun `first run requires setup and stores only salted hashes`() {
        val storage = InMemoryStorage()
        val manager = AdminCredentialManager(storage)

        assertTrue(manager.isSetupRequired())
        assertEquals(AdminLoginOutcome.SetupRequired, manager.verifyPassword("anything"))

        assertTrue(manager.completeFirstRunSetup("weak") is AdminSetupOutcome.Failure)

        val setup = manager.completeFirstRunSetup(strongPassword)
        assertTrue(setup is AdminSetupOutcome.Success)
        val recoveryCode = (setup as AdminSetupOutcome.Success).recoveryCode

        assertTrue(recoveryCode.isNotBlank())
        assertFalse(manager.isSetupRequired())
        assertFalse(manager.requiresPasswordChange())

        val storedPassword = storage.strings[AdminCredentialKeys.PASSWORD_HASH]!!
        val storedRecovery = storage.strings[AdminCredentialKeys.RECOVERY_HASH]!!
        assertNotEquals(strongPassword, storedPassword)
        assertNotEquals(RecoveryCodeGenerator.normalize(recoveryCode), storedRecovery)
        assertTrue(PasswordHasher.isModernHash(storedPassword))
        assertTrue(PasswordHasher.isModernHash(storedRecovery))
        assertFalse(storedPassword.contains(strongPassword))

        assertEquals(AdminLoginOutcome.Unlocked, manager.verifyPassword(strongPassword))
        assertTrue(manager.verifyPassword("WrongPass123") is AdminLoginOutcome.Failed)
        assertTrue(manager.completeFirstRunSetup(anotherStrongPassword) is AdminSetupOutcome.Failure)
    }

    @Test
    fun `legacy login requires forced password change before unlock and invalidates old password`() {
        val storage = InMemoryStorage()
        val legacySecret = "old-legacy-secret"
        storage.putString(AdminCredentialKeys.PASSWORD_HASH, PasswordHasher.legacySha256(legacySecret))

        val manager = AdminCredentialManager(storage)

        // Cannot force change without the legacy login step.
        assertTrue(manager.completeForcedPasswordChange(strongPassword) is AdminSetupOutcome.Failure)

        assertEquals(AdminLoginOutcome.PasswordChangeRequired, manager.verifyPassword(legacySecret))
        assertTrue(manager.completeForcedPasswordChange("weak") is AdminSetupOutcome.Failure)

        val setup = manager.completeForcedPasswordChange(strongPassword)
        assertTrue(setup is AdminSetupOutcome.Success)
        assertTrue((setup as AdminSetupOutcome.Success).recoveryCode.isNotBlank())

        assertFalse(manager.requiresPasswordChange())
        assertTrue(manager.verifyPassword(legacySecret) is AdminLoginOutcome.Failed)
        assertEquals(AdminLoginOutcome.Unlocked, manager.verifyPassword(strongPassword))
    }

    @Test
    fun `recovery code resets password once and old recovery code is invalid immediately`() {
        val storage = InMemoryStorage()
        val manager = AdminCredentialManager(storage)
        val recoveryCode = (manager.completeFirstRunSetup(strongPassword) as AdminSetupOutcome.Success).recoveryCode

        // A weak new password must not consume the code.
        assertTrue(manager.resetPasswordWithRecovery(recoveryCode, "weak") is AdminResetOutcome.Failure)

        val reset = manager.resetPasswordWithRecovery(recoveryCode, anotherStrongPassword)
        assertTrue(reset is AdminResetOutcome.Success)
        val newRecoveryCode = (reset as AdminResetOutcome.Success).newRecoveryCode
        assertNotEquals(RecoveryCodeGenerator.normalize(recoveryCode), RecoveryCodeGenerator.normalize(newRecoveryCode))

        // Old password is invalid and new password works.
        assertTrue(manager.verifyPassword(strongPassword) is AdminLoginOutcome.Failed)
        assertEquals(AdminLoginOutcome.Unlocked, manager.verifyPassword(anotherStrongPassword))

        // Old recovery code is rejected immediately after single use.
        assertTrue(manager.resetPasswordWithRecovery(recoveryCode, strongPassword) is AdminResetOutcome.Failure)
        assertEquals(AdminLoginOutcome.Unlocked, manager.verifyPassword(anotherStrongPassword))

        // The new recovery code works and accepts lowercase/spaces without hyphens.
        val normalizedInput = newRecoveryCode.lowercase().replace("-", " ")
        assertTrue(manager.resetPasswordWithRecovery(normalizedInput, strongPassword) is AdminResetOutcome.Success)
    }

    @Test
    fun `changing password or recovery code invalidates old credentials immediately`() {
        val storage = InMemoryStorage()
        val manager = AdminCredentialManager(storage)
        val oldRecoveryCode = (manager.completeFirstRunSetup(strongPassword) as AdminSetupOutcome.Success).recoveryCode

        val newRecoveryCode = "MYNEWCODE99"
        assertTrue(manager.changePassword(anotherStrongPassword, newRecoveryCode) is AdminPasswordChangeOutcome.Success)

        assertTrue(manager.verifyPassword(strongPassword) is AdminLoginOutcome.Failed)
        assertEquals(AdminLoginOutcome.Unlocked, manager.verifyPassword(anotherStrongPassword))
        assertTrue(manager.resetPasswordWithRecovery(oldRecoveryCode, strongPassword) is AdminResetOutcome.Failure)
        assertTrue(manager.resetPasswordWithRecovery(newRecoveryCode, strongPassword) is AdminResetOutcome.Success)
    }

    @Test
    fun `repeated failed logins lock admin login and lock survives app restart`() {
        val storage = InMemoryStorage()
        var now = 1_000_000L
        val manager = AdminCredentialManager(storage, clock = { now })
        manager.completeFirstRunSetup(strongPassword)

        repeat(AdminLoginGuard.MAX_FAILED_ATTEMPTS - 1) {
            val outcome = manager.verifyPassword("wrong-password")
            assertTrue(outcome is AdminLoginOutcome.Failed)
            assertEquals(0L, (outcome as AdminLoginOutcome.Failed).lockRemainingMillis)
        }

        val lastFailure = manager.verifyPassword("wrong-password")
        assertTrue(lastFailure is AdminLoginOutcome.Failed)
        assertEquals(
            AdminLoginGuard.LOCKOUT_DURATION_MILLIS,
            (lastFailure as AdminLoginOutcome.Failed).lockRemainingMillis
        )

        // Correct password is rejected during cooling-off period.
        val duringLock = manager.verifyPassword(strongPassword)
        assertTrue(duringLock is AdminLoginOutcome.Failed)
        assertTrue((duringLock as AdminLoginOutcome.Failed).lockRemainingMillis > 0L)

        // A new manager instance (app restart) reads the persisted lockout state.
        val restartedManager = AdminCredentialManager(storage, clock = { now })
        assertTrue(restartedManager.isLockedOut())
        assertTrue(restartedManager.verifyPassword(strongPassword) is AdminLoginOutcome.Failed)

        // After cooling-off period ends, login works again.
        now += AdminLoginGuard.LOCKOUT_DURATION_MILLIS + 1L
        assertFalse(restartedManager.isLockedOut())
        assertEquals(AdminLoginOutcome.Unlocked, restartedManager.verifyPassword(strongPassword))
    }

    @Test
    fun `remote legacy hashes are rejected and modern local credentials are not downgraded`() {
        val storage = InMemoryStorage()
        val manager = AdminCredentialManager(storage)
        manager.completeFirstRunSetup(strongPassword)
        val localPasswordHash = storage.strings[AdminCredentialKeys.PASSWORD_HASH]
        val localRecoveryHash = storage.strings[AdminCredentialKeys.RECOVERY_HASH]

        manager.adoptRemoteCredentials(
            PasswordHasher.legacySha256("legacy"),
            PasswordHasher.legacySha256("legacy-recovery")
        )
        assertEquals(localPasswordHash, storage.strings[AdminCredentialKeys.PASSWORD_HASH])
        assertEquals(localRecoveryHash, storage.strings[AdminCredentialKeys.RECOVERY_HASH])

        // An existing legacy install can adopt modern remote credentials.
        val legacyStorage = InMemoryStorage()
        legacyStorage.putString(AdminCredentialKeys.PASSWORD_HASH, PasswordHasher.legacySha256("legacy"))
        val remotePasswordHash = PasswordHasher.hash("RemotePass123")
        val remoteRecoveryHash = PasswordHasher.hash(RecoveryCodeGenerator.normalize("ABCD-EFGH-JKLM"))
        val migratedManager = AdminCredentialManager(legacyStorage)
        migratedManager.adoptRemoteCredentials(remotePasswordHash, remoteRecoveryHash)

        assertFalse(migratedManager.requiresPasswordChange())
        assertEquals(AdminLoginOutcome.Unlocked, migratedManager.verifyPassword("RemotePass123"))
    }
}

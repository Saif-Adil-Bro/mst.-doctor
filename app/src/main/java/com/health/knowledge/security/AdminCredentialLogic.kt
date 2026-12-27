package com.health.knowledge.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Pure JVM-safe password hashing helpers.
 *
 * New credentials use PBKDF2 with a random per-credential salt.
 * The legacy static-salt SHA-256 check exists only to detect existing installs
 * so they can be forced to set a new password. Legacy hashes are never treated
 * as valid modern credentials and legacy recovery codes are never accepted.
 */
object PasswordHasher {
    private const val PREFIX = "pbkdf2"
    private const val SALT_BYTES = 16
    private const val ITERATIONS = 120_000
    private const val KEY_BITS = 256
    private const val ALGO_SHA256 = "sha256"
    private const val ALGO_SHA1 = "sha1"
    private const val LEGACY_SALT_PREFIX = "HK_ADMIN_SALT_2026_"

    private val defaultRandom = SecureRandom()

    fun hash(secret: String, random: SecureRandom = defaultRandom): String {
        val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
        val (algoName, jcaAlgo) = selectAlgorithm()
        val derived = derive(secret, salt, ITERATIONS, KEY_BITS, jcaAlgo)
        return listOf(PREFIX, algoName, ITERATIONS.toString(), toHex(salt), toHex(derived)).joinToString(":")
    }

    fun verify(secret: String, storedHash: String): Boolean {
        if (!isModernHash(storedHash)) return false
        val parts = storedHash.split(":")
        if (parts.size != 5 || parts[0] != PREFIX) return false
        val jcaAlgo = when (parts[1]) {
            ALGO_SHA256 -> "PBKDF2WithHmacSHA256"
            ALGO_SHA1 -> "PBKDF2WithHmacSHA1"
            else -> return false
        }
        val iterations = parts[2].toIntOrNull() ?: return false
        if (iterations < 1) return false
        val salt = fromHex(parts[3]) ?: return false
        val expected = fromHex(parts[4]) ?: return false
        if (salt.isEmpty() || expected.isEmpty()) return false
        val actual = try {
            derive(secret, salt, iterations, expected.size * 8, jcaAlgo)
        } catch (_: Exception) {
            return false
        }
        return MessageDigest.isEqual(actual, expected)
    }

    fun isModernHash(value: String?): Boolean {
        return !value.isNullOrBlank() && value.startsWith("$PREFIX:")
    }

    /** Old static-salt SHA-256 format, kept only for detecting and migrating existing installs. */
    fun legacySha256(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$LEGACY_SALT_PREFIX${raw.trim()}".toByteArray(Charsets.UTF_8))
        return toHex(digest)
    }

    fun matchesLegacySha256(raw: String, storedHash: String): Boolean {
        val actual = legacySha256(raw).toByteArray(Charsets.UTF_8)
        val expected = storedHash.trim().lowercase().toByteArray(Charsets.UTF_8)
        return actual.size == expected.size && MessageDigest.isEqual(actual, expected)
    }

    private fun selectAlgorithm(): Pair<String, String> {
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            ALGO_SHA256 to "PBKDF2WithHmacSHA256"
        } catch (_: Exception) {
            ALGO_SHA1 to "PBKDF2WithHmacSHA1"
        }
    }

    private fun derive(
        secret: String,
        salt: ByteArray,
        iterations: Int,
        keyBits: Int,
        jcaAlgo: String
    ): ByteArray {
        val spec = PBEKeySpec(secret.toCharArray(), salt, iterations, keyBits)
        return try {
            SecretKeyFactory.getInstance(jcaAlgo).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun toHex(bytes: ByteArray): String = buildString(bytes.size * 2) {
        for (byteValue in bytes) {
            val value = byteValue.toInt() and 0xFF
            append(HEX_CHARS[value ushr 4])
            append(HEX_CHARS[value and 0x0F])
        }
    }

    private fun fromHex(hex: String): ByteArray? {
        if (hex.isEmpty() || hex.length % 2 != 0) return null
        val out = ByteArray(hex.length / 2)
        for (index in out.indices) {
            val high = Character.digit(hex[index * 2], 16)
            val low = Character.digit(hex[index * 2 + 1], 16)
            if (high < 0 || low < 0) return null
            out[index] = ((high shl 4) or low).toByte()
        }
        return out
    }

    private const val HEX_CHARS = "0123456789abcdef"
}

object AdminPasswordPolicy {
    const val MIN_LENGTH = 10

    fun isStrongPassword(password: String): Boolean {
        if (password.length < MIN_LENGTH) return false
        val hasUpper = password.any { it in 'A'..'Z' }
        val hasLower = password.any { it in 'a'..'z' }
        val hasDigit = password.any { it in '0'..'9' }
        return hasUpper && hasLower && hasDigit
    }
}

object RecoveryCodeGenerator {
    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val CODE_LENGTH = 12
    private const val GROUP_SIZE = 4
    private val defaultRandom = SecureRandom()

    fun generate(random: SecureRandom = defaultRandom): String {
        val raw = buildString(CODE_LENGTH) {
            repeat(CODE_LENGTH) {
                append(ALPHABET[random.nextInt(ALPHABET.length)])
            }
        }
        return raw.chunked(GROUP_SIZE).joinToString("-")
    }

    fun normalize(code: String): String {
        return code.trim().uppercase().filter { it.isLetterOrDigit() }
    }
}

data class AdminLockoutState(
    val failedAttempts: Int = 0,
    val lockoutUntilMillis: Long = 0L
) {
    fun remainingMillis(nowMillis: Long): Long = (lockoutUntilMillis - nowMillis).coerceAtLeast(0L)
    fun isLocked(nowMillis: Long): Boolean = lockoutUntilMillis > nowMillis
}

object AdminLoginGuard {
    const val MAX_FAILED_ATTEMPTS = 5
    const val LOCKOUT_DURATION_MILLIS = 15 * 60 * 1000L

    fun registerFailure(state: AdminLockoutState, nowMillis: Long): AdminLockoutState {
        val nextAttempts = state.failedAttempts + 1
        return if (nextAttempts >= MAX_FAILED_ATTEMPTS) {
            AdminLockoutState(
                failedAttempts = 0,
                lockoutUntilMillis = nowMillis + LOCKOUT_DURATION_MILLIS
            )
        } else {
            AdminLockoutState(failedAttempts = nextAttempts, lockoutUntilMillis = 0L)
        }
    }

    fun registerSuccess(): AdminLockoutState = AdminLockoutState()
}

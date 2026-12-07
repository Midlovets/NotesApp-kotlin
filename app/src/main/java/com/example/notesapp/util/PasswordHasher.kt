package com.example.notesapp.util

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Simple salted SHA-256 password hashing.
 * Stored format: "<saltHex>:<hashHex>"
 */
object PasswordHasher {

    private fun sha256(input: ByteArray): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(input)

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun hexToBytes(hex: String): ByteArray =
        ByteArray(hex.length / 2) { i ->
            ((Character.digit(hex[i * 2], 16) shl 4) + Character.digit(hex[i * 2 + 1], 16)).toByte()
        }

    fun hash(password: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val digest = sha256(salt + password.toByteArray(Charsets.UTF_8))
        return "${salt.toHex()}:${digest.toHex()}"
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(":")
        if (parts.size != 2) return false
        val salt = hexToBytes(parts[0])
        val expected = parts[1]
        val digest = sha256(salt + password.toByteArray(Charsets.UTF_8)).toHex()
        return digest == expected
    }
}

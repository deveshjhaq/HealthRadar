package com.healthradar.app.data.security

import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Utility class for signing sensitive API requests
 * Provides HMAC-based request signing for additional security
 */
object RequestSigningUtil {

    private const val HMAC_ALGORITHM = "HmacSHA256"
    private const val HASH_ALGORITHM = "SHA-256"

    /**
     * Generate a secure random nonce for request signing
     * @return Base64 encoded nonce
     */
    fun generateNonce(): String {
        val nonce = ByteArray(16)
        SecureRandom().nextBytes(nonce)
        return Base64.encodeToString(nonce, Base64.NO_WRAP)
    }

    /**
     * Get current timestamp in seconds
     * @return Current timestamp
     */
    fun getCurrentTimestamp(): Long {
        return System.currentTimeMillis() / 1000
    }

    /**
     * Create signature for request
     * @param method HTTP method (GET, POST, etc.)
     * @param path Request path
     * @param body Request body (null for GET requests)
     * @param timestamp Request timestamp
     * @param nonce Request nonce
     * @param secretKey Secret key for signing
     * @return Base64 encoded signature
     */
    fun createSignature(
        method: String,
        path: String,
        body: String?,
        timestamp: Long,
        nonce: String,
        secretKey: String
    ): String {
        // Create string to sign
        val stringToSign = buildStringToSign(method, path, body, timestamp, nonce)
        
        // Create HMAC signature
        val mac = Mac.getInstance(HMAC_ALGORITHM)
        val secretKeySpec = SecretKeySpec(secretKey.toByteArray(StandardCharsets.UTF_8), HMAC_ALGORITHM)
        mac.init(secretKeySpec)
        
        val signature = mac.doFinal(stringToSign.toByteArray(StandardCharsets.UTF_8))
        return Base64.encodeToString(signature, Base64.NO_WRAP)
    }

    /**
     * Build string to sign from request components
     * @param method HTTP method
     * @param path Request path
     * @param body Request body
     * @param timestamp Request timestamp
     * @param nonce Request nonce
     * @return String to sign
     */
    private fun buildStringToSign(
        method: String,
        path: String,
        body: String?,
        timestamp: Long,
        nonce: String
    ): String {
        val bodyHash = if (body != null) {
            hashString(body)
        } else {
            hashString("")
        }

        return "$method\n$path\n$timestamp\n$nonce\n$bodyHash"
    }

    /**
     * Hash string using SHA-256
     * @param input String to hash
     * @return Base64 encoded hash
     */
    private fun hashString(input: String): String {
        val digest = MessageDigest.getInstance(HASH_ALGORITHM)
        val hash = digest.digest(input.toByteArray(StandardCharsets.UTF_8))
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    /**
     * Verify request signature
     * @param method HTTP method
     * @param path Request path
     * @param body Request body
     * @param timestamp Request timestamp
     * @param nonce Request nonce
     * @param signature Signature to verify
     * @param secretKey Secret key for verification
     * @return true if signature is valid
     */
    fun verifySignature(
        method: String,
        path: String,
        body: String?,
        timestamp: Long,
        nonce: String,
        signature: String,
        secretKey: String
    ): Boolean {
        val expectedSignature = createSignature(method, path, body, timestamp, nonce, secretKey)
        return constantTimeEquals(signature, expectedSignature)
    }

    /**
     * Constant time string comparison to prevent timing attacks
     * @param a First string
     * @param b Second string
     * @return true if strings are equal
     */
    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) {
            return false
        }

        var result = 0
        for (i in a.indices) {
            result = result or (a[i].code xor b[i].code)
        }
        return result == 0
    }

    /**
     * Create authorization header for signed request
     * @param signature Request signature
     * @param timestamp Request timestamp
     * @param nonce Request nonce
     * @return Authorization header value
     */
    fun createAuthorizationHeader(signature: String, timestamp: Long, nonce: String): String {
        return "HMAC-SHA256 signature=$signature, timestamp=$timestamp, nonce=$nonce"
    }

    /**
     * Parse authorization header
     * @param authHeader Authorization header value
     * @return Map of authorization components
     */
    fun parseAuthorizationHeader(authHeader: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        
        if (authHeader.startsWith("HMAC-SHA256 ")) {
            val components = authHeader.substring(12).split(", ")
            for (component in components) {
                val parts = component.split("=", limit = 2)
                if (parts.size == 2) {
                    result[parts[0]] = parts[1]
                }
            }
        }
        
        return result
    }

    /**
     * Check if timestamp is within acceptable range (prevents replay attacks)
     * @param timestamp Timestamp to check
     * @param maxAgeSeconds Maximum age in seconds (default: 5 minutes)
     * @return true if timestamp is valid
     */
    fun isTimestampValid(timestamp: Long, maxAgeSeconds: Long = 300): Boolean {
        val currentTime = getCurrentTimestamp()
        val age = currentTime - timestamp
        return age >= 0 && age <= maxAgeSeconds
    }

    /**
     * Generate API key for request signing
     * This should be securely stored and retrieved from secure storage
     * @return Generated API key
     */
    fun generateApiKey(): String {
        val keyBytes = ByteArray(32) // 256 bits
        SecureRandom().nextBytes(keyBytes)
        return Base64.encodeToString(keyBytes, Base64.NO_WRAP)
    }
}
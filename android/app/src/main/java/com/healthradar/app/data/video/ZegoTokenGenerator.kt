package com.healthradar.app.data.video

import android.util.Base64
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Utility class for generating ZegoCloud tokens
 * This is a simplified implementation - in production, tokens should be generated server-side
 */
object ZegoTokenGenerator {
    
    /**
     * Generate a ZegoCloud token for user authentication
     * Note: In production, this should be done on the server side for security
     */
    fun generateToken(
        appId: Long,
        appSecret: String,
        userId: String,
        effectiveTimeInSeconds: Long = 3600 // 1 hour default
    ): String {
        return try {
            val currentTime = System.currentTimeMillis() / 1000
            val expireTime = currentTime + effectiveTimeInSeconds
            
            // Create payload
            val payload = JSONObject().apply {
                put("iss", appId)
                put("exp", expireTime)
            }
            
            // Create header
            val header = JSONObject().apply {
                put("alg", "HS256")
                put("typ", "JWT")
            }
            
            // Encode header and payload
            val encodedHeader = base64UrlEncode(header.toString())
            val encodedPayload = base64UrlEncode(payload.toString())
            
            // Create signature
            val message = "$encodedHeader.$encodedPayload"
            val signature = hmacSha256(message, appSecret)
            val encodedSignature = base64UrlEncode(signature)
            
            "$encodedHeader.$encodedPayload.$encodedSignature"
            
        } catch (e: Exception) {
            throw RuntimeException("Failed to generate ZegoCloud token: ${e.message}", e)
        }
    }
    
    /**
     * Base64 URL encode (without padding)
     */
    private fun base64UrlEncode(input: String): String {
        return Base64.encodeToString(
            input.toByteArray(StandardCharsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
        )
    }
    
    /**
     * Base64 URL encode byte array
     */
    private fun base64UrlEncode(input: ByteArray): String {
        return Base64.encodeToString(
            input,
            Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
        )
    }
    
    /**
     * HMAC SHA256 signature
     */
    private fun hmacSha256(message: String, secret: String): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        val secretKeySpec = SecretKeySpec(secret.toByteArray(StandardCharsets.UTF_8), "HmacSHA256")
        mac.init(secretKeySpec)
        return mac.doFinal(message.toByteArray(StandardCharsets.UTF_8))
    }
}
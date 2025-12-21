package com.healthradar.app.data.remote.interceptor

import com.healthradar.app.data.local.SecureTokenStorage
import com.healthradar.app.data.security.RequestSigningUtil
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okio.Buffer
import java.io.IOException

/**
 * Interceptor for signing sensitive API requests
 * Adds HMAC signature to requests that require additional security
 */
class RequestSigningInterceptor(
    private val secureTokenStorage: SecureTokenStorage
) : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // Check if this request requires signing
        if (shouldSignRequest(originalRequest)) {
            val signedRequest = signRequest(originalRequest)
            return chain.proceed(signedRequest)
        }
        
        return chain.proceed(originalRequest)
    }

    /**
     * Determine if request should be signed
     * @param request Original request
     * @return true if request should be signed
     */
    private fun shouldSignRequest(request: Request): Boolean {
        val path = request.url.encodedPath
        
        // Sign sensitive endpoints
        return when {
            path.contains("/auth/") -> true
            path.contains("/payments/") -> true
            path.contains("/profile") -> true
            path.contains("/medical-records") -> true
            path.contains("/refunds") -> true
            else -> false
        }
    }

    /**
     * Sign the request with HMAC signature
     * @param request Original request
     * @return Signed request
     */
    private fun signRequest(request: Request): Request {
        try {
            // Get signing key from secure storage
            val signingKey = getSigningKey()
            if (signingKey == null) {
                // If no signing key available, return original request
                return request
            }

            // Extract request components
            val method = request.method
            val path = request.url.encodedPath
            val body = getRequestBody(request)
            val timestamp = RequestSigningUtil.getCurrentTimestamp()
            val nonce = RequestSigningUtil.generateNonce()

            // Create signature
            val signature = RequestSigningUtil.createSignature(
                method = method,
                path = path,
                body = body,
                timestamp = timestamp,
                nonce = nonce,
                secretKey = signingKey
            )

            // Create authorization header
            val authHeader = RequestSigningUtil.createAuthorizationHeader(
                signature = signature,
                timestamp = timestamp,
                nonce = nonce
            )

            // Add signature headers to request
            return request.newBuilder()
                .addHeader("X-Request-Signature", authHeader)
                .addHeader("X-Request-Timestamp", timestamp.toString())
                .addHeader("X-Request-Nonce", nonce)
                .build()

        } catch (e: Exception) {
            // If signing fails, return original request
            return request
        }
    }

    /**
     * Get request body as string
     * @param request Request to extract body from
     * @return Request body as string or null
     */
    private fun getRequestBody(request: Request): String? {
        return try {
            val requestBody = request.body
            if (requestBody != null) {
                val buffer = Buffer()
                requestBody.writeTo(buffer)
                buffer.readUtf8()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Get signing key from secure storage
     * @return Signing key or null if not available
     */
    private fun getSigningKey(): String? {
        return try {
            // Try to get existing signing key
            var signingKey = secureTokenStorage.getSensitiveData(SIGNING_KEY_NAME)
            
            if (signingKey == null) {
                // Generate new signing key if none exists
                signingKey = RequestSigningUtil.generateApiKey()
                secureTokenStorage.storeSensitiveData(
                    key = SIGNING_KEY_NAME,
                    value = signingKey,
                    requireBiometric = false // Don't require biometric for signing key
                )
            }
            
            signingKey
        } catch (e: Exception) {
            null
        }
    }

    companion object {
        private const val SIGNING_KEY_NAME = "request_signing_key"
    }
}
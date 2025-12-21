package com.healthradar.app.data.security

import com.healthradar.app.BuildConfig

/**
 * Central security configuration for the HealthRadar app
 * Manages security settings and policies across the application
 */
object SecurityConfig {

    /**
     * Security levels for different operations
     */
    enum class SecurityLevel {
        LOW,      // Basic security measures
        MEDIUM,   // Standard security with encryption
        HIGH,     // Enhanced security with biometric authentication
        CRITICAL  // Maximum security with all measures enabled
    }

    /**
     * Get security level for different operations
     * @param operation Operation type
     * @return Required security level
     */
    fun getSecurityLevel(operation: SecurityOperation): SecurityLevel {
        return when (operation) {
            SecurityOperation.LOGIN -> SecurityLevel.MEDIUM
            SecurityOperation.PAYMENT -> SecurityLevel.HIGH
            SecurityOperation.MEDICAL_RECORDS -> SecurityLevel.HIGH
            SecurityOperation.PROFILE_UPDATE -> SecurityLevel.MEDIUM
            SecurityOperation.TOKEN_REFRESH -> SecurityLevel.MEDIUM
            SecurityOperation.SENSITIVE_DATA_ACCESS -> SecurityLevel.HIGH
            SecurityOperation.BIOMETRIC_SETUP -> SecurityLevel.CRITICAL
        }
    }

    /**
     * Check if certificate pinning should be enabled
     * @return true if certificate pinning should be enabled
     */
    fun isCertificatePinningEnabled(): Boolean {
        return BuildConfig.BUILD_TYPE_NAME == "release"
    }

    /**
     * Check if request signing should be enabled
     * @return true if request signing should be enabled
     */
    fun isRequestSigningEnabled(): Boolean {
        return true // Enable for all builds
    }

    /**
     * Check if biometric authentication is required for operation
     * @param operation Operation type
     * @return true if biometric authentication is required
     */
    fun requiresBiometricAuth(operation: SecurityOperation): Boolean {
        val securityLevel = getSecurityLevel(operation)
        return securityLevel == SecurityLevel.HIGH || securityLevel == SecurityLevel.CRITICAL
    }

    /**
     * Get token validity duration in milliseconds
     * @return Token validity duration
     */
    fun getTokenValidityDuration(): Long {
        return 72 * 60 * 60 * 1000L // 72 hours as per requirements
    }

    /**
     * Get token refresh threshold in milliseconds
     * @return Token refresh threshold (1 hour before expiration)
     */
    fun getTokenRefreshThreshold(): Long {
        return 60 * 60 * 1000L // 1 hour
    }

    /**
     * Get maximum number of failed authentication attempts
     * @return Maximum failed attempts
     */
    fun getMaxFailedAuthAttempts(): Int {
        return 5
    }

    /**
     * Get lockout duration after max failed attempts (in milliseconds)
     * @return Lockout duration
     */
    fun getLockoutDuration(): Long {
        return 15 * 60 * 1000L // 15 minutes
    }

    /**
     * Get session timeout duration in milliseconds
     * @return Session timeout duration
     */
    fun getSessionTimeout(): Long {
        return 30 * 60 * 1000L // 30 minutes of inactivity
    }

    /**
     * Check if debug security features should be enabled
     * @return true if debug security features should be enabled
     */
    fun isDebugSecurityEnabled(): Boolean {
        return BuildConfig.DEBUG
    }

    /**
     * Get encryption key size for secure storage
     * @return Key size in bits
     */
    fun getEncryptionKeySize(): Int {
        return 256 // AES-256
    }

    /**
     * Get HMAC key size for request signing
     * @return Key size in bits
     */
    fun getHmacKeySize(): Int {
        return 256 // HMAC-SHA256
    }

    /**
     * Get allowed TLS versions
     * @return List of allowed TLS versions
     */
    fun getAllowedTlsVersions(): List<String> {
        return listOf("TLSv1.2", "TLSv1.3")
    }

    /**
     * Get allowed cipher suites
     * @return List of allowed cipher suites
     */
    fun getAllowedCipherSuites(): List<String> {
        return listOf(
            "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256",
            "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384",
            "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
            "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384",
            "TLS_AES_128_GCM_SHA256",
            "TLS_AES_256_GCM_SHA384"
        )
    }

    /**
     * Security policies for different data types
     */
    object DataSecurity {
        /**
         * Check if data should be encrypted at rest
         * @param dataType Type of data
         * @return true if data should be encrypted
         */
        fun shouldEncryptAtRest(dataType: DataType): Boolean {
            return when (dataType) {
                DataType.JWT_TOKEN -> true
                DataType.REFRESH_TOKEN -> true
                DataType.USER_CREDENTIALS -> true
                DataType.MEDICAL_RECORDS -> true
                DataType.PAYMENT_INFO -> true
                DataType.BIOMETRIC_DATA -> true
                DataType.PERSONAL_INFO -> true
                DataType.CACHE_DATA -> false
                DataType.LOGS -> false
            }
        }

        /**
         * Check if data should be encrypted in transit
         * @param dataType Type of data
         * @return true if data should be encrypted in transit
         */
        fun shouldEncryptInTransit(dataType: DataType): Boolean {
            return true // All data should be encrypted in transit
        }

        /**
         * Get data retention period in days
         * @param dataType Type of data
         * @return Retention period in days
         */
        fun getRetentionPeriod(dataType: DataType): Int {
            return when (dataType) {
                DataType.JWT_TOKEN -> 3 // 3 days (72 hours)
                DataType.REFRESH_TOKEN -> 30 // 30 days
                DataType.USER_CREDENTIALS -> -1 // Indefinite
                DataType.MEDICAL_RECORDS -> -1 // Indefinite
                DataType.PAYMENT_INFO -> 2555 // 7 years (regulatory requirement)
                DataType.BIOMETRIC_DATA -> -1 // Indefinite (until user removes)
                DataType.PERSONAL_INFO -> -1 // Indefinite
                DataType.CACHE_DATA -> 7 // 7 days
                DataType.LOGS -> 30 // 30 days
            }
        }
    }
}

/**
 * Security operations that require different levels of protection
 */
enum class SecurityOperation {
    LOGIN,
    PAYMENT,
    MEDICAL_RECORDS,
    PROFILE_UPDATE,
    TOKEN_REFRESH,
    SENSITIVE_DATA_ACCESS,
    BIOMETRIC_SETUP
}

/**
 * Data types with different security requirements
 */
enum class DataType {
    JWT_TOKEN,
    REFRESH_TOKEN,
    USER_CREDENTIALS,
    MEDICAL_RECORDS,
    PAYMENT_INFO,
    BIOMETRIC_DATA,
    PERSONAL_INFO,
    CACHE_DATA,
    LOGS
}
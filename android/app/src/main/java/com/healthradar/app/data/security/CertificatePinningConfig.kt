package com.healthradar.app.data.security

import com.healthradar.app.BuildConfig
import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * Certificate pinning configuration for secure network communication
 * Implements SSL/TLS validation with certificate pinning for production builds
 */
object CertificatePinningConfig {

    /**
     * Create certificate pinner for production environment
     * @return CertificatePinner configured with production certificates
     */
    fun createCertificatePinner(): CertificatePinner? {
        return if (BuildConfig.BUILD_TYPE_NAME == "release") {
            CertificatePinner.Builder()
                // Production API certificate pins
                // Note: These are example pins - replace with actual certificate pins for your domain
                .add("api.healthradar.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
                .add("api.healthradar.com", "sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=")
                // Backup certificate pins
                .add("*.healthradar.com", "sha256/CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC=")
                .build()
        } else {
            // No certificate pinning in debug builds for easier development
            null
        }
    }

    /**
     * Create custom trust manager for additional SSL validation
     * @return Custom X509TrustManager
     */
    fun createCustomTrustManager(): X509TrustManager {
        return object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {
                // Default implementation - accept all client certificates
            }

            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
                if (BuildConfig.BUILD_TYPE_NAME == "release") {
                    // In production, perform additional certificate validation
                    chain?.let { certificates ->
                        if (certificates.isEmpty()) {
                            throw CertificateException("Certificate chain is empty")
                        }

                        val serverCert = certificates[0]
                        
                        // Check certificate validity period
                        try {
                            serverCert.checkValidity()
                        } catch (e: Exception) {
                            throw CertificateException("Certificate is not valid", e)
                        }

                        // Check certificate subject
                        val subject = serverCert.subjectDN.name
                        if (!isValidSubject(subject)) {
                            throw CertificateException("Invalid certificate subject: $subject")
                        }

                        // Additional custom validation can be added here
                        performAdditionalValidation(serverCert)
                    } ?: throw CertificateException("Certificate chain is null")
                }
                // In debug builds, accept all certificates for easier development
            }

            override fun getAcceptedIssuers(): Array<X509Certificate> {
                return arrayOf()
            }

            private fun isValidSubject(subject: String): Boolean {
                // Check if the certificate subject contains expected domain
                return subject.contains("healthradar.com", ignoreCase = true) ||
                       subject.contains("CN=*.healthradar.com", ignoreCase = true) ||
                       subject.contains("CN=api.healthradar.com", ignoreCase = true)
            }

            private fun performAdditionalValidation(certificate: X509Certificate) {
                // Additional custom validation logic
                // For example, check certificate extensions, key usage, etc.
                
                // Check key usage
                val keyUsage = certificate.keyUsage
                if (keyUsage != null) {
                    // Ensure the certificate can be used for digital signatures and key encipherment
                    if (!keyUsage[0] && !keyUsage[2]) { // digitalSignature and keyEncipherment
                        throw CertificateException("Certificate key usage is not appropriate for HTTPS")
                    }
                }

                // Check extended key usage
                try {
                    val extendedKeyUsage = certificate.extendedKeyUsage
                    if (extendedKeyUsage != null) {
                        val serverAuthOid = "1.3.6.1.5.5.7.3.1" // Server Authentication
                        if (!extendedKeyUsage.contains(serverAuthOid)) {
                            throw CertificateException("Certificate extended key usage does not include server authentication")
                        }
                    }
                } catch (e: Exception) {
                    // Extended key usage extension might not be present
                }
            }
        }
    }

    /**
     * Create SSL context with custom trust manager
     * @param trustManager Custom trust manager
     * @return Configured SSLContext
     */
    fun createSSLContext(trustManager: X509TrustManager): SSLContext {
        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, arrayOf<TrustManager>(trustManager), null)
        return sslContext
    }

    /**
     * Configure OkHttpClient with certificate pinning and custom SSL validation
     * @param builder OkHttpClient.Builder to configure
     * @return Configured OkHttpClient.Builder
     */
    fun configureCertificatePinning(builder: OkHttpClient.Builder): OkHttpClient.Builder {
        if (BuildConfig.BUILD_TYPE_NAME == "release") {
            // Apply certificate pinning in production
            val certificatePinner = createCertificatePinner()
            certificatePinner?.let { pinner ->
                builder.certificatePinner(pinner)
            }

            // Apply custom trust manager
            val trustManager = createCustomTrustManager()
            val sslContext = createSSLContext(trustManager)
            
            builder.sslSocketFactory(sslContext.socketFactory, trustManager)
        }

        return builder
    }

    /**
     * Get certificate pins for manual verification
     * This can be used for debugging or manual certificate validation
     * @return Map of hostname to certificate pins
     */
    fun getCertificatePins(): Map<String, List<String>> {
        return mapOf(
            "api.healthradar.com" to listOf(
                "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
                "sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB="
            ),
            "*.healthradar.com" to listOf(
                "sha256/CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC="
            )
        )
    }

    /**
     * Validate certificate pin manually
     * @param hostname Hostname to validate
     * @param certificatePin Certificate pin to validate
     * @return true if pin is valid for the hostname
     */
    fun validateCertificatePin(hostname: String, certificatePin: String): Boolean {
        val pins = getCertificatePins()
        return pins[hostname]?.contains(certificatePin) == true ||
               pins["*.healthradar.com"]?.contains(certificatePin) == true
    }
}
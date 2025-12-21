package com.healthradar.app.util

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Helper class for biometric authentication operations
 * Provides simplified interface for biometric authentication across the app
 */
@Singleton
class BiometricAuthHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val biometricManager = BiometricManager.from(context)

    /**
     * Check if biometric authentication is available on the device
     * @return BiometricAvailability status
     */
    fun getBiometricAvailability(): BiometricAvailability {
        return when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricAvailability.NO_HARDWARE
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricAvailability.HARDWARE_UNAVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NONE_ENROLLED
            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> BiometricAvailability.SECURITY_UPDATE_REQUIRED
            BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED -> BiometricAvailability.UNSUPPORTED
            BiometricManager.BIOMETRIC_STATUS_UNKNOWN -> BiometricAvailability.UNKNOWN
            else -> BiometricAvailability.UNKNOWN
        }
    }

    /**
     * Check if biometric authentication is available and ready to use
     * @return true if biometric authentication is available
     */
    fun isBiometricAvailable(): Boolean {
        return getBiometricAvailability() == BiometricAvailability.AVAILABLE
    }

    /**
     * Authenticate user with biometrics
     * @param activity Fragment activity for displaying the biometric prompt
     * @param title Title for the biometric prompt
     * @param subtitle Subtitle for the biometric prompt
     * @param description Description for the biometric prompt
     * @param negativeButtonText Text for the negative button
     * @return BiometricAuthResult indicating the result of authentication
     */
    suspend fun authenticateWithBiometrics(
        activity: FragmentActivity,
        title: String = "Biometric Authentication",
        subtitle: String = "Use your biometric credential to authenticate",
        description: String? = null,
        negativeButtonText: String = "Cancel"
    ): BiometricAuthResult = suspendCancellableCoroutine { continuation ->
        
        if (!isBiometricAvailable()) {
            continuation.resume(BiometricAuthResult.Error("Biometric authentication not available"))
            return@suspendCancellableCoroutine
        }

        val executor = ContextCompat.getMainExecutor(context)
        val biometricPrompt = BiometricPrompt(activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    if (continuation.isActive) {
                        val result = when (errorCode) {
                            BiometricPrompt.ERROR_USER_CANCELED -> BiometricAuthResult.UserCanceled
                            BiometricPrompt.ERROR_NEGATIVE_BUTTON -> BiometricAuthResult.NegativeButton
                            BiometricPrompt.ERROR_LOCKOUT -> BiometricAuthResult.Lockout
                            BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> BiometricAuthResult.PermanentLockout
                            else -> BiometricAuthResult.Error(errString.toString())
                        }
                        continuation.resume(result)
                    }
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    if (continuation.isActive) {
                        continuation.resume(BiometricAuthResult.Success)
                    }
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    // Don't resume here - let the user try again
                    // The prompt will continue to show until user cancels or succeeds
                }
            })

        val promptInfoBuilder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText(negativeButtonText)

        description?.let { promptInfoBuilder.setDescription(it) }

        val promptInfo = promptInfoBuilder.build()

        continuation.invokeOnCancellation {
            // Cancel the biometric prompt if the coroutine is cancelled
        }

        biometricPrompt.authenticate(promptInfo)
    }

    /**
     * Get user-friendly message for biometric availability status
     * @param availability BiometricAvailability status
     * @return User-friendly message
     */
    fun getBiometricAvailabilityMessage(availability: BiometricAvailability): String {
        return when (availability) {
            BiometricAvailability.AVAILABLE -> "Biometric authentication is available"
            BiometricAvailability.NO_HARDWARE -> "No biometric hardware available"
            BiometricAvailability.HARDWARE_UNAVAILABLE -> "Biometric hardware is currently unavailable"
            BiometricAvailability.NONE_ENROLLED -> "No biometric credentials enrolled. Please set up biometric authentication in device settings"
            BiometricAvailability.SECURITY_UPDATE_REQUIRED -> "Security update required for biometric authentication"
            BiometricAvailability.UNSUPPORTED -> "Biometric authentication is not supported"
            BiometricAvailability.UNKNOWN -> "Biometric authentication status unknown"
        }
    }

    /**
     * Check if the user should be prompted to set up biometric authentication
     * @return true if user should be prompted to set up biometrics
     */
    fun shouldPromptForBiometricSetup(): Boolean {
        return getBiometricAvailability() == BiometricAvailability.NONE_ENROLLED
    }
}

/**
 * Enum representing biometric availability status
 */
enum class BiometricAvailability {
    AVAILABLE,
    NO_HARDWARE,
    HARDWARE_UNAVAILABLE,
    NONE_ENROLLED,
    SECURITY_UPDATE_REQUIRED,
    UNSUPPORTED,
    UNKNOWN
}

/**
 * Sealed class representing biometric authentication results
 */
sealed class BiometricAuthResult {
    object Success : BiometricAuthResult()
    object UserCanceled : BiometricAuthResult()
    object NegativeButton : BiometricAuthResult()
    object Lockout : BiometricAuthResult()
    object PermanentLockout : BiometricAuthResult()
    data class Error(val message: String) : BiometricAuthResult()
}
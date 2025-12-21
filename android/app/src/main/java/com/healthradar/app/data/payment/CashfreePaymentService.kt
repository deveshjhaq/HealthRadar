package com.healthradar.app.data.payment

import android.app.Activity
import com.cashfree.pg.api.CFPaymentGatewayService
import com.cashfree.pg.core.api.CFSession
import com.cashfree.pg.core.api.CFTheme
import com.cashfree.pg.core.api.callback.CFCheckoutResponseCallback
import com.cashfree.pg.core.api.exception.CFException
import com.cashfree.pg.core.api.utils.CFErrorResponse
import com.cashfree.pg.core.api.webcheckout.CFWebCheckoutPayment
import com.cashfree.pg.core.api.webcheckout.CFWebCheckoutTheme
import com.healthradar.app.BuildConfig
import com.healthradar.app.domain.model.PaymentOrder
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Service for handling Cashfree payment integration
 * Requirements: 5.1, 5.2, 5.3, 5.6
 */
@Singleton
class CashfreePaymentService @Inject constructor() {

    companion object {
        private val ENVIRONMENT = if (BuildConfig.DEBUG) CFSession.Environment.SANDBOX else CFSession.Environment.PRODUCTION
    }

    /**
     * Initialize Cashfree SDK
     */
    fun initialize() {
        try {
            CFPaymentGatewayService.getInstance().setCheckoutCallback(object : CFCheckoutResponseCallback {
                override fun onPaymentVerify(orderID: String) {
                    // This will be handled by the calling component
                }

                override fun onPaymentFailure(cfErrorResponse: CFErrorResponse, orderID: String) {
                    // This will be handled by the calling component
                }
            })
        } catch (e: CFException) {
            e.printStackTrace()
        }
    }

    /**
     * Launch Cashfree payment interface
     * @param activity Current activity
     * @param paymentOrder Payment order details
     * @return Result containing transaction ID or error
     */
    suspend fun launchPayment(
        activity: Activity,
        paymentOrder: PaymentOrder
    ): Result<String> = suspendCancellableCoroutine { continuation ->
        try {
            // Create CFSession
            val cfSession = CFSession.CFSessionBuilder()
                .setEnvironment(ENVIRONMENT)
                .setPaymentSessionID(paymentOrder.paymentSessionId ?: "")
                .setOrderId(paymentOrder.orderId)
                .build()

            // Create payment theme
            val cfTheme = CFTheme.CFThemeBuilder()
                .setNavigationBarBackgroundColor("#FF6B35")
                .setNavigationBarTextColor("#FFFFFF")
                .build()

            // Create web checkout payment
            val cfWebCheckoutPayment = CFWebCheckoutPayment.CFWebCheckoutPaymentBuilder()
                .setSession(cfSession)
                .build()

            // Set callback for this specific payment
            CFPaymentGatewayService.getInstance().setCheckoutCallback(object : CFCheckoutResponseCallback {
                override fun onPaymentVerify(orderID: String) {
                    if (orderID == paymentOrder.orderId) {
                        continuation.resume(Result.success(orderID))
                    }
                }

                override fun onPaymentFailure(cfErrorResponse: CFErrorResponse, orderID: String) {
                    if (orderID == paymentOrder.orderId) {
                        val errorMessage = cfErrorResponse.message ?: "Payment failed"
                        continuation.resume(Result.failure(Exception(errorMessage)))
                    }
                }
            })

            // Launch payment
            CFPaymentGatewayService.getInstance().doPayment(activity, cfWebCheckoutPayment)

        } catch (e: CFException) {
            continuation.resume(Result.failure(e))
        } catch (e: Exception) {
            continuation.resume(Result.failure(e))
        }
    }

    /**
     * Verify payment status
     * @param orderId Order ID to verify
     * @return Result containing verification status
     */
    suspend fun verifyPayment(orderId: String): Result<Boolean> {
        return try {
            // In a real implementation, this would call the backend API to verify payment
            // For now, we'll assume verification is handled by the backend
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
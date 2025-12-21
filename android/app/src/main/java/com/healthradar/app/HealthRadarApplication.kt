package com.healthradar.app

import android.app.Application
import com.google.firebase.FirebaseApp
import com.healthradar.app.data.payment.CashfreePaymentService
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class HealthRadarApplication : Application() {
    
    @Inject
    lateinit var cashfreePaymentService: CashfreePaymentService
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
        // Initialize Cashfree SDK
        cashfreePaymentService.initialize()
    }
}

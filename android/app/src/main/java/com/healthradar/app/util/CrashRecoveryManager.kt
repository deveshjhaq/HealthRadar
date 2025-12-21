package com.healthradar.app.util

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages crash recovery and state restoration for the application
 * Provides mechanisms to save and restore application state after crashes
 */
@Singleton
class CrashRecoveryManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    companion object {
        private const val TAG = "CrashRecoveryManager"
        private const val PREFS_NAME = "crash_recovery_prefs"
        private const val KEY_CRASH_COUNT = "crash_count"
        private const val KEY_LAST_CRASH_TIME = "last_crash_time"
        private const val KEY_APP_STATE = "app_state"
        private const val KEY_NAVIGATION_STATE = "navigation_state"
        private const val KEY_FORM_DATA = "form_data"
        private const val MAX_CRASH_COUNT = 3
        private const val CRASH_RESET_INTERVAL = 24 * 60 * 60 * 1000L // 24 hours
    }

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, 
        Context.MODE_PRIVATE
    )

    private val _recoveryState = MutableStateFlow(RecoveryState())
    val recoveryState: StateFlow<RecoveryState> = _recoveryState.asStateFlow()

    /**
     * Initialize crash recovery manager
     * Should be called in Application.onCreate()
     */
    fun initialize() {
        Log.d(TAG, "Initializing crash recovery manager")
        
        // Set up uncaught exception handler
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, exception ->
            handleCrash(exception)
            defaultHandler?.uncaughtException(thread, exception)
        }
        
        // Check if app recovered from crash
        checkCrashRecovery()
    }

    /**
     * Handle application crash
     */
    private fun handleCrash(exception: Throwable) {
        Log.e(TAG, "Application crashed", exception)
        
        try {
            // Increment crash count
            val crashCount = getCrashCount() + 1
            saveCrashCount(crashCount)
            
            // Save crash timestamp
            saveLastCrashTime(System.currentTimeMillis())
            
            // Save crash details
            saveCrashDetails(exception)
            
            Log.i(TAG, "Crash data saved. Crash count: $crashCount")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save crash data", e)
        }
    }

    /**
     * Check if app is recovering from a crash
     */
    private fun checkCrashRecovery() {
        val crashCount = getCrashCount()
        val lastCrashTime = getLastCrashTime()
        val currentTime = System.currentTimeMillis()
        
        // Reset crash count if enough time has passed
        if (currentTime - lastCrashTime > CRASH_RESET_INTERVAL) {
            resetCrashData()
            return
        }
        
        if (crashCount > 0) {
            Log.i(TAG, "App recovered from crash. Crash count: $crashCount")
            
            val recoveredState = RecoveryState(
                hasRecoveredFromCrash = true,
                crashCount = crashCount,
                lastCrashTime = Date(lastCrashTime),
                shouldShowRecoveryDialog = crashCount <= MAX_CRASH_COUNT,
                canRestoreState = crashCount <= MAX_CRASH_COUNT
            )
            
            _recoveryState.value = recoveredState
        }
    }

    /**
     * Save application state for recovery
     */
    fun saveAppState(state: Map<String, Any>) {
        try {
            val stateJson = gson.toJson(state)
            sharedPreferences.edit()
                .putString(KEY_APP_STATE, stateJson)
                .apply()
            
            Log.d(TAG, "App state saved for recovery")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save app state", e)
        }
    }

    /**
     * Restore application state after crash
     */
    fun restoreAppState(): Map<String, Any>? {
        return try {
            val stateJson = sharedPreferences.getString(KEY_APP_STATE, null)
            if (stateJson != null) {
                val type = object : TypeToken<Map<String, Any>>() {}.type
                gson.fromJson<Map<String, Any>>(stateJson, type)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to restore app state", e)
            null
        }
    }

    /**
     * Save navigation state for recovery
     */
    fun saveNavigationState(route: String, arguments: Bundle? = null) {
        try {
            val navigationState = NavigationState(
                route = route,
                arguments = arguments?.let { bundleToMap(it) } ?: emptyMap(),
                timestamp = System.currentTimeMillis()
            )
            
            val stateJson = gson.toJson(navigationState)
            sharedPreferences.edit()
                .putString(KEY_NAVIGATION_STATE, stateJson)
                .apply()
            
            Log.d(TAG, "Navigation state saved: $route")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save navigation state", e)
        }
    }

    /**
     * Restore navigation state after crash
     */
    fun restoreNavigationState(): NavigationState? {
        return try {
            val stateJson = sharedPreferences.getString(KEY_NAVIGATION_STATE, null)
            if (stateJson != null) {
                gson.fromJson(stateJson, NavigationState::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to restore navigation state", e)
            null
        }
    }

    /**
     * Save form data for recovery
     */
    fun saveFormData(formId: String, data: Map<String, String>) {
        try {
            val existingData = getFormData()
            val updatedData = existingData.toMutableMap()
            updatedData[formId] = data
            
            val dataJson = gson.toJson(updatedData)
            sharedPreferences.edit()
                .putString(KEY_FORM_DATA, dataJson)
                .apply()
            
            Log.d(TAG, "Form data saved for recovery: $formId")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save form data", e)
        }
    }

    /**
     * Restore form data after crash
     */
    fun restoreFormData(formId: String): Map<String, String>? {
        return try {
            val allFormData = getFormData()
            allFormData[formId]
        } catch (e: Exception) {
            Log.e(TAG, "Failed to restore form data", e)
            null
        }
    }

    /**
     * Clear form data after successful submission
     */
    fun clearFormData(formId: String) {
        try {
            val existingData = getFormData()
            val updatedData = existingData.toMutableMap()
            updatedData.remove(formId)
            
            val dataJson = gson.toJson(updatedData)
            sharedPreferences.edit()
                .putString(KEY_FORM_DATA, dataJson)
                .apply()
            
            Log.d(TAG, "Form data cleared: $formId")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to clear form data", e)
        }
    }

    /**
     * Mark recovery as handled
     */
    fun markRecoveryHandled() {
        _recoveryState.value = _recoveryState.value.copy(
            shouldShowRecoveryDialog = false
        )
    }

    /**
     * Reset crash data (after successful recovery or timeout)
     */
    fun resetCrashData() {
        sharedPreferences.edit()
            .remove(KEY_CRASH_COUNT)
            .remove(KEY_LAST_CRASH_TIME)
            .remove(KEY_APP_STATE)
            .remove(KEY_NAVIGATION_STATE)
            .remove(KEY_FORM_DATA)
            .apply()
        
        _recoveryState.value = RecoveryState()
        Log.i(TAG, "Crash data reset")
    }

    /**
     * Get current crash count
     */
    private fun getCrashCount(): Int {
        return sharedPreferences.getInt(KEY_CRASH_COUNT, 0)
    }

    /**
     * Save crash count
     */
    private fun saveCrashCount(count: Int) {
        sharedPreferences.edit()
            .putInt(KEY_CRASH_COUNT, count)
            .apply()
    }

    /**
     * Get last crash time
     */
    private fun getLastCrashTime(): Long {
        return sharedPreferences.getLong(KEY_LAST_CRASH_TIME, 0)
    }

    /**
     * Save last crash time
     */
    private fun saveLastCrashTime(time: Long) {
        sharedPreferences.edit()
            .putLong(KEY_LAST_CRASH_TIME, time)
            .apply()
    }

    /**
     * Save crash details for debugging
     */
    private fun saveCrashDetails(exception: Throwable) {
        try {
            val crashDetails = CrashDetails(
                message = exception.message ?: "Unknown error",
                stackTrace = exception.stackTraceToString(),
                timestamp = System.currentTimeMillis()
            )
            
            val detailsJson = gson.toJson(crashDetails)
            sharedPreferences.edit()
                .putString("crash_details", detailsJson)
                .apply()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save crash details", e)
        }
    }

    /**
     * Get all form data
     */
    private fun getFormData(): Map<String, Map<String, String>> {
        return try {
            val dataJson = sharedPreferences.getString(KEY_FORM_DATA, null)
            if (dataJson != null) {
                val type = object : TypeToken<Map<String, Map<String, String>>>() {}.type
                gson.fromJson(dataJson, type)
            } else {
                emptyMap()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get form data", e)
            emptyMap()
        }
    }

    /**
     * Convert Bundle to Map for JSON serialization
     */
    private fun bundleToMap(bundle: Bundle): Map<String, Any> {
        val map = mutableMapOf<String, Any>()
        for (key in bundle.keySet()) {
            val value = bundle.get(key)
            if (value != null) {
                map[key] = value
            }
        }
        return map
    }
}

/**
 * Recovery state data class
 */
data class RecoveryState(
    val hasRecoveredFromCrash: Boolean = false,
    val crashCount: Int = 0,
    val lastCrashTime: Date? = null,
    val shouldShowRecoveryDialog: Boolean = false,
    val canRestoreState: Boolean = false
)

/**
 * Navigation state for recovery
 */
data class NavigationState(
    val route: String,
    val arguments: Map<String, Any>,
    val timestamp: Long
)

/**
 * Crash details for debugging
 */
data class CrashDetails(
    val message: String,
    val stackTrace: String,
    val timestamp: Long
)
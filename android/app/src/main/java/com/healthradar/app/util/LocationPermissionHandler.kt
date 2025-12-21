package com.healthradar.app.util

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat

/**
 * Location permission states
 */
sealed class LocationPermissionState {
    object NotRequested : LocationPermissionState()
    object Granted : LocationPermissionState()
    object Denied : LocationPermissionState()
    object PermanentlyDenied : LocationPermissionState()
    object LocationDisabled : LocationPermissionState()
}

/**
 * Location accuracy levels
 */
enum class LocationAccuracy {
    HIGH,    // GPS + Network
    MEDIUM,  // Network only
    LOW      // Passive
}

/**
 * Utility class for handling location permissions
 */
class LocationPermissionHandler(private val context: Context) {
    
    companion object {
        private val LOCATION_PERMISSIONS = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }
    
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    
    /**
     * Check if location permissions are granted
     */
    fun hasLocationPermission(): Boolean {
        return LOCATION_PERMISSIONS.any { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }
    
    /**
     * Check if fine location permission is granted
     */
    fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, 
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Check if coarse location permission is granted
     */
    fun hasCoarseLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, 
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Check if location services are enabled on the device
     */
    fun isLocationEnabled(): Boolean {
        return LocationManagerCompat.isLocationEnabled(locationManager)
    }
    
    /**
     * Get the best available location accuracy based on permissions
     */
    fun getLocationAccuracy(): LocationAccuracy {
        return when {
            hasFineLocationPermission() -> LocationAccuracy.HIGH
            hasCoarseLocationPermission() -> LocationAccuracy.MEDIUM
            else -> LocationAccuracy.LOW
        }
    }
    
    /**
     * Check if location permission was permanently denied
     */
    fun isPermissionPermanentlyDenied(permission: String): Boolean {
        // This would need to be called from an Activity context to check shouldShowRequestPermissionRationale
        // For now, we'll return false and handle this in the composable
        return false
    }
    
    /**
     * Validate location accuracy meets minimum requirements
     */
    fun validateLocationAccuracy(accuracy: Float?, requiredAccuracy: Float = 100f): Boolean {
        return accuracy != null && accuracy <= requiredAccuracy
    }
    
    /**
     * Open location settings
     */
    fun openLocationSettings() {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }
    
    /**
     * Open app settings
     */
    fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }
}

/**
 * Composable function to handle location permission requests with enhanced flow
 */
@Composable
fun rememberLocationPermissionState(
    onPermissionResult: (LocationPermissionState) -> Unit = {}
): LocationPermissionStateManager {
    val context = LocalContext.current
    val permissionHandler = remember { LocationPermissionHandler(context) }
    
    var permissionState by remember {
        mutableStateOf<LocationPermissionState>(
            when {
                permissionHandler.hasLocationPermission() && permissionHandler.isLocationEnabled() -> 
                    LocationPermissionState.Granted
                permissionHandler.hasLocationPermission() && !permissionHandler.isLocationEnabled() -> 
                    LocationPermissionState.LocationDisabled
                else -> LocationPermissionState.NotRequested
            }
        )
    }
    
    var shouldShowRationale by remember { mutableStateOf(false) }
    
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        
        val newState = when {
            fineLocationGranted || coarseLocationGranted -> {
                if (permissionHandler.isLocationEnabled()) {
                    LocationPermissionState.Granted
                } else {
                    LocationPermissionState.LocationDisabled
                }
            }
            shouldShowRationale -> LocationPermissionState.PermanentlyDenied
            else -> LocationPermissionState.Denied
        }
        
        permissionState = newState
        onPermissionResult(newState)
    }
    
    val locationSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        // Check location state after returning from settings
        val newState = when {
            permissionHandler.hasLocationPermission() && permissionHandler.isLocationEnabled() -> 
                LocationPermissionState.Granted
            permissionHandler.hasLocationPermission() && !permissionHandler.isLocationEnabled() -> 
                LocationPermissionState.LocationDisabled
            else -> permissionState // Keep current state
        }
        
        if (newState != permissionState) {
            permissionState = newState
            onPermissionResult(newState)
        }
    }
    
    val requestPermission = {
        shouldShowRationale = false // Reset rationale flag
        launcher.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ))
    }
    
    val openLocationSettings = {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        locationSettingsLauncher.launch(intent)
    }
    
    val openAppSettings = {
        permissionHandler.openAppSettings()
    }
    
    return LocationPermissionStateManager(
        state = permissionState,
        requestPermission = requestPermission,
        openLocationSettings = openLocationSettings,
        openAppSettings = openAppSettings,
        accuracy = permissionHandler.getLocationAccuracy()
    )
}

/**
 * Data class to manage location permission state and actions
 */
data class LocationPermissionStateManager(
    val state: LocationPermissionState,
    val requestPermission: () -> Unit,
    val openLocationSettings: () -> Unit,
    val openAppSettings: () -> Unit,
    val accuracy: LocationAccuracy
)

/**
 * Extension function to check if permission state allows location access
 */
fun LocationPermissionState.isGranted(): Boolean {
    return this is LocationPermissionState.Granted
}

/**
 * Extension function to check if permission was denied
 */
fun LocationPermissionState.isDenied(): Boolean {
    return this is LocationPermissionState.Denied || this is LocationPermissionState.PermanentlyDenied
}
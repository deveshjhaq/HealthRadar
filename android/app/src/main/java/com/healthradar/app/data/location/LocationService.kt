package com.healthradar.app.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.*
import com.google.android.gms.tasks.CancellationTokenSource
import com.healthradar.app.util.LocationPermissionHandler
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Data class representing location coordinates
 */
data class LocationCoordinates(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float? = null
)

/**
 * Sealed class representing location result states
 */
sealed class LocationResult {
    data class Success(val coordinates: LocationCoordinates) : LocationResult()
    data class Error(val message: String) : LocationResult()
    object PermissionDenied : LocationResult()
    object LocationDisabled : LocationResult()
}

/**
 * Service for handling location operations
 */
@Singleton
class LocationService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val fusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }
    
    private val settingsClient: SettingsClient by lazy {
        LocationServices.getSettingsClient(context)
    }
    
    private val locationPermissionHandler by lazy {
        LocationPermissionHandler(context)
    }
    
    /**
     * Check location settings and request resolution if needed
     */
    suspend fun checkLocationSettings(highAccuracy: Boolean = true): LocationResult {
        return try {
            val locationRequest = LocationRequest.Builder(
                if (highAccuracy) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                10000L
            ).build()
            
            val locationSettingsRequest = LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest)
                .setAlwaysShow(true)
                .build()
            
            suspendCancellableCoroutine { continuation ->
                settingsClient.checkLocationSettings(locationSettingsRequest)
                    .addOnSuccessListener {
                        continuation.resume(LocationResult.Success(
                            LocationCoordinates(0.0, 0.0) // Placeholder, actual location will be fetched separately
                        ))
                    }
                    .addOnFailureListener { exception ->
                        continuation.resume(LocationResult.LocationDisabled)
                    }
            }
        } catch (e: Exception) {
            LocationResult.Error("Location settings check failed: ${e.message}")
        }
    }
    
    /**
     * Get current location once with accuracy validation
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(requiredAccuracy: Float = 100f): LocationResult {
        return try {
            if (!locationPermissionHandler.hasLocationPermission()) {
                return LocationResult.PermissionDenied
            }
            
            if (!locationPermissionHandler.isLocationEnabled()) {
                return LocationResult.LocationDisabled
            }
            
            val location = suspendCancellableCoroutine<Location?> { continuation ->
                val cancellationTokenSource = CancellationTokenSource()
                
                continuation.invokeOnCancellation {
                    cancellationTokenSource.cancel()
                }
                
                val priority = if (locationPermissionHandler.hasFineLocationPermission()) {
                    Priority.PRIORITY_HIGH_ACCURACY
                } else {
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY
                }
                
                fusedLocationClient.getCurrentLocation(
                    priority,
                    cancellationTokenSource.token
                ).addOnSuccessListener { location ->
                    continuation.resume(location)
                }.addOnFailureListener { exception ->
                    continuation.resume(null)
                }
            }
            
            if (location != null) {
                val coordinates = LocationCoordinates(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracy = location.accuracy
                )
                
                // Validate accuracy if required
                if (locationPermissionHandler.validateLocationAccuracy(location.accuracy, requiredAccuracy)) {
                    LocationResult.Success(coordinates)
                } else {
                    LocationResult.Error("Location accuracy too low: ${location.accuracy}m (required: ${requiredAccuracy}m)")
                }
            } else {
                LocationResult.Error("Unable to get current location")
            }
        } catch (e: Exception) {
            LocationResult.Error("Location error: ${e.message}")
        }
    }
    
    /**
     * Get last known location with accuracy validation
     */
    @SuppressLint("MissingPermission")
    suspend fun getLastKnownLocation(requiredAccuracy: Float = 200f): LocationResult {
        return try {
            if (!locationPermissionHandler.hasLocationPermission()) {
                return LocationResult.PermissionDenied
            }
            
            if (!locationPermissionHandler.isLocationEnabled()) {
                return LocationResult.LocationDisabled
            }
            
            val location = suspendCancellableCoroutine<Location?> { continuation ->
                fusedLocationClient.lastLocation
                    .addOnSuccessListener { location ->
                        continuation.resume(location)
                    }
                    .addOnFailureListener { exception ->
                        continuation.resume(null)
                    }
            }
            
            if (location != null) {
                val coordinates = LocationCoordinates(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracy = location.accuracy
                )
                
                // Validate accuracy if required (more lenient for last known location)
                if (locationPermissionHandler.validateLocationAccuracy(location.accuracy, requiredAccuracy)) {
                    LocationResult.Success(coordinates)
                } else {
                    LocationResult.Error("Last known location accuracy too low: ${location.accuracy}m (required: ${requiredAccuracy}m)")
                }
            } else {
                LocationResult.Error("No last known location available")
            }
        } catch (e: Exception) {
            LocationResult.Error("Location error: ${e.message}")
        }
    }
    
    /**
     * Get location updates as a Flow with enhanced settings check
     */
    @SuppressLint("MissingPermission")
    fun getLocationUpdates(
        intervalMs: Long = 10000,
        requiredAccuracy: Float = 100f,
        highAccuracy: Boolean = true
    ): Flow<LocationResult> = callbackFlow {
        if (!locationPermissionHandler.hasLocationPermission()) {
            trySend(LocationResult.PermissionDenied)
            close()
            return@callbackFlow
        }
        
        if (!locationPermissionHandler.isLocationEnabled()) {
            trySend(LocationResult.LocationDisabled)
            close()
            return@callbackFlow
        }
        
        val priority = if (highAccuracy && locationPermissionHandler.hasFineLocationPermission()) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }
        
        val locationRequest = LocationRequest.Builder(priority, intervalMs)
            .setMinUpdateDistanceMeters(10f) // Only update if moved 10 meters
            .setMaxUpdateDelayMillis(intervalMs * 2) // Max delay before forced update
            .build()
        
        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: com.google.android.gms.location.LocationResult) {
                locationResult.locations.lastOrNull()?.let { location ->
                    val coordinates = LocationCoordinates(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        accuracy = location.accuracy
                    )
                    
                    // Validate accuracy
                    if (locationPermissionHandler.validateLocationAccuracy(location.accuracy, requiredAccuracy)) {
                        trySend(LocationResult.Success(coordinates))
                    } else {
                        trySend(LocationResult.Error("Location accuracy too low: ${location.accuracy}m"))
                    }
                }
            }
            
            override fun onLocationAvailability(availability: LocationAvailability) {
                if (!availability.isLocationAvailable) {
                    trySend(LocationResult.LocationDisabled)
                }
            }
        }
        
        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: Exception) {
            trySend(LocationResult.Error("Failed to request location updates: ${e.message}"))
        }
        
        awaitClose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }
    
    /**
     * Calculate distance between two coordinates in kilometers
     */
    fun calculateDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return (results[0] / 1000.0) // Convert to kilometers
    }
}
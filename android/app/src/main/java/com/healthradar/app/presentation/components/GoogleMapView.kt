package com.healthradar.app.presentation.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.*
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.ClusterItem
import com.google.maps.android.clustering.view.DefaultClusterRenderer
import com.healthradar.app.R
import com.healthradar.app.data.location.LocationCoordinates
import com.healthradar.app.domain.model.Provider

/**
 * Data class for map markers
 */
data class MapMarker(
    val id: String,
    val position: LatLng,
    val title: String,
    val snippet: String? = null,
    val provider: Provider? = null
)

/**
 * Cluster item for provider markers
 */
data class ProviderClusterItem(
    private val position: LatLng,
    private val title: String,
    private val snippet: String,
    val provider: Provider
) : ClusterItem {
    override fun getPosition(): LatLng = position
    override fun getTitle(): String = title
    override fun getSnippet(): String = snippet
    override fun getZIndex(): Float = 0f
}

/**
 * Custom cluster renderer for provider markers
 */
class ProviderClusterRenderer(
    context: Context,
    map: GoogleMap,
    clusterManager: ClusterManager<ProviderClusterItem>,
    private val selectedProviderId: String?
) : DefaultClusterRenderer<ProviderClusterItem>(context, map, clusterManager) {
    
    override fun onBeforeClusterItemRendered(item: ProviderClusterItem, markerOptions: MarkerOptions) {
        super.onBeforeClusterItemRendered(item, markerOptions)
        
        // Customize marker appearance based on selection
        val icon = if (item.provider.id == selectedProviderId) {
            BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
        } else {
            BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
        }
        
        markerOptions.icon(icon)
    }
    
    override fun shouldRenderAsCluster(cluster: com.google.maps.android.clustering.Cluster<ProviderClusterItem>): Boolean {
        // Only cluster if there are 3 or more items
        return cluster.size >= 3
    }
}

/**
 * Enhanced Google Maps composable for displaying provider locations with clustering
 */
@Composable
fun GoogleMapView(
    modifier: Modifier = Modifier,
    userLocation: LocationCoordinates? = null,
    providers: List<Provider> = emptyList(),
    selectedProvider: Provider? = null,
    onProviderMarkerClick: (Provider) -> Unit = {},
    onMapClick: (LatLng) -> Unit = {},
    showUserLocation: Boolean = true,
    showProviderMarkers: Boolean = true,
    enableClustering: Boolean = true,
    initialZoom: Float = 12f,
    onMyLocationClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var map by remember { mutableStateOf<GoogleMap?>(null) }
    var mapView by remember { mutableStateOf<MapView?>(null) }
    var clusterManager by remember { mutableStateOf<ClusterManager<ProviderClusterItem>?>(null) }

    // Create cluster items from providers
    val clusterItems = remember(providers) {
        providers.mapNotNull { provider ->
            val lat = provider.latitude
            val lon = provider.longitude
            if (lat != null && lon != null) {
                ProviderClusterItem(
                    position = LatLng(lat, lon),
                    title = provider.name,
                    snippet = "${provider.specialty} • ${provider.fees?.let { "₹$it" } ?: ""}",
                    provider = provider
                )
            } else null
        }
    }

    // Update map when data changes
    LaunchedEffect(map, userLocation, clusterItems, selectedProvider, enableClustering) {
        map?.let { googleMap ->
            updateMapContent(
                googleMap = googleMap,
                userLocation = userLocation,
                clusterItems = clusterItems,
                selectedProvider = selectedProvider,
                showUserLocation = showUserLocation,
                showProviderMarkers = showProviderMarkers,
                enableClustering = enableClustering,
                onProviderMarkerClick = onProviderMarkerClick,
                clusterManager = clusterManager,
                context = context
            )
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    mapView = this
                    onCreate(null)
                    getMapAsync { googleMap ->
                        map = googleMap
                        setupMap(googleMap, onMapClick)
                        
                        // Initialize cluster manager if clustering is enabled
                        if (enableClustering) {
                            val manager = ClusterManager<ProviderClusterItem>(ctx, googleMap)
                            clusterManager = manager
                            
                            // Set custom renderer
                            manager.renderer = ProviderClusterRenderer(
                                ctx, googleMap, manager, selectedProvider?.id
                            )
                            
                            // Set cluster item click listener
                            manager.setOnClusterItemClickListener { item ->
                                onProviderMarkerClick(item.provider)
                                true
                            }
                            
                            // Set map click listeners to cluster manager
                            googleMap.setOnCameraIdleListener(manager)
                            googleMap.setOnMarkerClickListener(manager)
                        }
                        
                        // Set initial camera position
                        val initialPosition = userLocation?.let {
                            LatLng(it.latitude, it.longitude)
                        } ?: LatLng(28.6139, 77.2090) // Default: Delhi
                        
                        googleMap.moveCamera(
                            CameraUpdateFactory.newLatLngZoom(initialPosition, initialZoom)
                        )
                        
                        // Enable current location if permission is available
                        try {
                            googleMap.isMyLocationEnabled = showUserLocation && userLocation != null
                        } catch (e: SecurityException) {
                            // Permission not granted
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { view ->
            mapView = view
        }

        // Enhanced map controls
        MapControls(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            onMyLocationClick = {
                onMyLocationClick?.invoke() ?: run {
                    userLocation?.let { location ->
                        map?.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(
                                LatLng(location.latitude, location.longitude),
                                15f
                            )
                        )
                    }
                }
            },
            onNavigateClick = {
                selectedProvider?.let { provider ->
                    openNavigation(context, provider.latitude, provider.longitude, provider.name)
                }
            },
            onZoomToFitClick = {
                zoomToFitAllMarkers(map, userLocation, clusterItems)
            },
            hasUserLocation = userLocation != null,
            hasSelectedProvider = selectedProvider != null,
            hasProviders = clusterItems.isNotEmpty()
        )
    }

    // Handle lifecycle
    DisposableEffect(mapView) {
        mapView?.onResume()
        onDispose {
            mapView?.onPause()
            mapView?.onDestroy()
        }
    }
}

/**
 * Setup map configuration with enhanced settings
 */
private fun setupMap(
    googleMap: GoogleMap,
    onMapClick: (LatLng) -> Unit
) {
    googleMap.apply {
        mapType = GoogleMap.MAP_TYPE_NORMAL
        uiSettings.apply {
            isZoomControlsEnabled = false
            isMyLocationButtonEnabled = false
            isMapToolbarEnabled = false
            isCompassEnabled = true
            isRotateGesturesEnabled = true
            isScrollGesturesEnabled = true
            isTiltGesturesEnabled = true
            isZoomGesturesEnabled = true
        }
        
        setOnMapClickListener { latLng ->
            onMapClick(latLng)
        }
        
        // Set map style (optional - can be customized)
        try {
            // You can add custom map styling here if needed
        } catch (e: Exception) {
            // Handle styling errors
        }
    }
}

/**
 * Update map content with clustering support
 */
private fun updateMapContent(
    googleMap: GoogleMap,
    userLocation: LocationCoordinates?,
    clusterItems: List<ProviderClusterItem>,
    selectedProvider: Provider?,
    showUserLocation: Boolean,
    showProviderMarkers: Boolean,
    enableClustering: Boolean,
    onProviderMarkerClick: (Provider) -> Unit,
    clusterManager: ClusterManager<ProviderClusterItem>?,
    context: Context
) {
    if (enableClustering && clusterManager != null) {
        // Clear existing cluster items
        clusterManager.clearItems()
        
        // Add provider markers to cluster manager
        if (showProviderMarkers) {
            clusterManager.addItems(clusterItems)
        }
        
        // Update cluster renderer for selection changes
        clusterManager.renderer = ProviderClusterRenderer(
            context, googleMap, clusterManager, selectedProvider?.id
        )
        
        clusterManager.cluster()
    } else {
        // Fallback to regular markers
        updateMapContentLegacy(
            googleMap, userLocation, clusterItems.map { item ->
                MapMarker(
                    id = item.provider.id,
                    position = item.position,
                    title = item.title,
                    snippet = item.snippet,
                    provider = item.provider
                )
            }, selectedProvider, showUserLocation, showProviderMarkers, onProviderMarkerClick
        )
    }
    
    // Add user location marker (not clustered)
    if (showUserLocation && userLocation != null) {
        googleMap.addMarker(
            MarkerOptions()
                .position(LatLng(userLocation.latitude, userLocation.longitude))
                .title("Your Location")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
        )
    }
}

/**
 * Legacy update method for non-clustered markers
 */
private fun updateMapContentLegacy(
    googleMap: GoogleMap,
    userLocation: LocationCoordinates?,
    providerMarkers: List<MapMarker>,
    selectedProvider: Provider?,
    showUserLocation: Boolean,
    showProviderMarkers: Boolean,
    onProviderMarkerClick: (Provider) -> Unit
) {
    // Clear existing markers
    googleMap.clear()

    // Add user location marker
    if (showUserLocation && userLocation != null) {
        googleMap.addMarker(
            MarkerOptions()
                .position(LatLng(userLocation.latitude, userLocation.longitude))
                .title("Your Location")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
        )
    }

    // Add provider markers
    if (showProviderMarkers) {
        providerMarkers.forEach { marker ->
            val markerOptions = MarkerOptions()
                .position(marker.position)
                .title(marker.title)
                .snippet(marker.snippet)
                .icon(
                    if (marker.provider?.id == selectedProvider?.id) {
                        BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                    } else {
                        BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                    }
                )

            val mapMarker = googleMap.addMarker(markerOptions)
            mapMarker?.tag = marker.provider
        }

        // Set marker click listener
        googleMap.setOnMarkerClickListener { marker ->
            val provider = marker.tag as? Provider
            if (provider != null) {
                onProviderMarkerClick(provider)
                true
            } else {
                false
            }
        }
    }
}

/**
 * Zoom to fit all markers on the map
 */
private fun zoomToFitAllMarkers(
    googleMap: GoogleMap?,
    userLocation: LocationCoordinates?,
    clusterItems: List<ProviderClusterItem>
) {
    googleMap?.let { map ->
        if (clusterItems.isNotEmpty() || userLocation != null) {
            val boundsBuilder = LatLngBounds.Builder()
            
            userLocation?.let {
                boundsBuilder.include(LatLng(it.latitude, it.longitude))
            }
            
            clusterItems.forEach { item ->
                boundsBuilder.include(item.position)
            }

            try {
                val bounds = boundsBuilder.build()
                val padding = 100 // padding in pixels
                map.animateCamera(
                    CameraUpdateFactory.newLatLngBounds(bounds, padding)
                )
            } catch (e: Exception) {
                // Handle case where bounds are invalid
            }
        }
    }
}

/**
 * Enhanced map control buttons
 */
@Composable
private fun MapControls(
    modifier: Modifier = Modifier,
    onMyLocationClick: () -> Unit,
    onNavigateClick: () -> Unit,
    onZoomToFitClick: () -> Unit,
    hasUserLocation: Boolean,
    hasSelectedProvider: Boolean,
    hasProviders: Boolean
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Zoom to fit all markers button
        if (hasProviders) {
            FloatingActionButton(
                onClick = onZoomToFitClick,
                modifier = Modifier.size(48.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation, // Using MyLocation as placeholder
                    contentDescription = "Zoom to fit all",
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // My Location button
        if (hasUserLocation) {
            FloatingActionButton(
                onClick = onMyLocationClick,
                modifier = Modifier.size(48.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = stringResource(R.string.current_location),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Navigate button
        if (hasSelectedProvider) {
            FloatingActionButton(
                onClick = onNavigateClick,
                modifier = Modifier.size(48.dp),
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Directions,
                    contentDescription = "Navigate",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * Enhanced navigation function with multiple app support
 */
private fun openNavigation(
    context: Context,
    latitude: Double?,
    longitude: Double?,
    destinationName: String
) {
    if (latitude == null || longitude == null) return

    // Try Google Maps first
    val googleMapsUri = Uri.parse("google.navigation:q=$latitude,$longitude")
    val googleMapsIntent = Intent(Intent.ACTION_VIEW, googleMapsUri).apply {
        setPackage("com.google.android.apps.maps")
    }

    when {
        googleMapsIntent.resolveActivity(context.packageManager) != null -> {
            context.startActivity(googleMapsIntent)
        }
        else -> {
            // Fallback to generic geo intent
            val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($destinationName)")
            val geoIntent = Intent(Intent.ACTION_VIEW, geoUri)
            
            if (geoIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(geoIntent)
            } else {
                // Final fallback - open in browser
                val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude")
                val webIntent = Intent(Intent.ACTION_VIEW, webUri)
                context.startActivity(webIntent)
            }
        }
    }
}

/**
 * Simple map view for displaying a single location
 */
@Composable
fun SimpleMapView(
    modifier: Modifier = Modifier,
    latitude: Double,
    longitude: Double,
    title: String = "",
    zoom: Float = 15f
) {
    GoogleMapView(
        modifier = modifier,
        providers = emptyList(),
        showUserLocation = false,
        showProviderMarkers = false,
        enableClustering = false,
        initialZoom = zoom
    )
}

/**
 * Map view specifically for provider search results
 */
@Composable
fun ProviderSearchMapView(
    modifier: Modifier = Modifier,
    userLocation: LocationCoordinates? = null,
    providers: List<Provider> = emptyList(),
    selectedProvider: Provider? = null,
    onProviderMarkerClick: (Provider) -> Unit = {},
    onMyLocationClick: (() -> Unit)? = null
) {
    GoogleMapView(
        modifier = modifier,
        userLocation = userLocation,
        providers = providers,
        selectedProvider = selectedProvider,
        onProviderMarkerClick = onProviderMarkerClick,
        showUserLocation = true,
        showProviderMarkers = true,
        enableClustering = providers.size > 10, // Enable clustering for large result sets
        initialZoom = 12f,
        onMyLocationClick = onMyLocationClick
    )
}
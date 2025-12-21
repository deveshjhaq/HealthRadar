package com.healthradar.app.presentation.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.healthradar.app.domain.model.Provider
import com.healthradar.app.presentation.components.GoogleMapView
import com.healthradar.app.presentation.components.LocationPermissionDenied
import com.healthradar.app.presentation.components.ManualLocationEntry
import com.healthradar.app.presentation.viewmodel.SearchViewModel
import com.healthradar.app.presentation.viewmodel.SearchFilters
import com.healthradar.app.presentation.viewmodel.LocationState
import com.healthradar.app.util.LocationPermissionState
import com.healthradar.app.util.rememberLocationPermissionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onNavigateToProviderProfile: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val filtersState by viewModel.filtersState.collectAsStateWithLifecycle()
    val locationState by viewModel.locationState.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    // Enhanced location permission state
    val locationPermissionManager = rememberLocationPermissionState { state ->
        when (state) {
            is LocationPermissionState.Granted -> viewModel.onLocationPermissionGranted()
            is LocationPermissionState.Denied -> viewModel.onLocationPermissionDenied()
            is LocationPermissionState.LocationDisabled -> {
                // Handle location services disabled
                viewModel.onLocationServicesDisabled()
            }
            is LocationPermissionState.PermanentlyDenied -> {
                // Handle permanently denied permission
                viewModel.onLocationPermissionPermanentlyDenied()
            }
            else -> {}
        }
    }

    var showFilters by remember { mutableStateOf(false) }
    var showManualLocationEntry by remember { mutableStateOf(false) }
    var showMapView by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search Header
        SearchHeader(
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onSearch = { 
                viewModel.updateNameFilter(searchQuery.takeIf { it.isNotBlank() })
                viewModel.searchWithCurrentFilters()
                keyboardController?.hide()
            },
            onToggleFilters = { showFilters = !showFilters },
            hasActiveFilters = hasActiveFilters(filtersState),
            onLocationRequest = {
                when (locationPermissionManager.state) {
                    is LocationPermissionState.NotRequested,
                    is LocationPermissionState.Denied -> {
                        locationPermissionManager.requestPermission()
                    }
                    is LocationPermissionState.LocationDisabled -> {
                        locationPermissionManager.openLocationSettings()
                    }
                    is LocationPermissionState.PermanentlyDenied -> {
                        locationPermissionManager.openAppSettings()
                    }
                    is LocationPermissionState.Granted -> {
                        viewModel.getCurrentLocation()
                    }
                }
            },
            locationState = locationState,
            showMapView = showMapView,
            onToggleMapView = { showMapView = !showMapView }
        )

        // Filters Section
        if (showFilters) {
            FiltersSection(
                filters = filtersState,
                onServiceTypeChange = viewModel::updateServiceTypeFilter,
                onLocationChange = viewModel::updateLocationFilter,
                onSpecialtyChange = viewModel::updateSpecialtyFilter,
                onRadiusChange = viewModel::updateRadiusFilter,
                onClearFilters = {
                    viewModel.clearFilters()
                    searchQuery = ""
                },
                onApplyFilters = {
                    viewModel.searchWithCurrentFilters()
                    showFilters = false
                    keyboardController?.hide()
                }
            )
        }

        // Location Permission Denied Section
        if (locationState.permissionDenied && !locationState.hasLocation) {
            Spacer(modifier = Modifier.height(8.dp))
            LocationPermissionDenied(
                onRequestPermission = { requestPermission() },
                onManualEntry = { showManualLocationEntry = true },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Manual Location Entry Section
        if (showManualLocationEntry) {
            Spacer(modifier = Modifier.height(8.dp))
            ManualLocationEntry(
                onLocationEntered = { coordinates ->
                    viewModel.setManualLocation(coordinates.latitude, coordinates.longitude)
                    showManualLocationEntry = false
                },
                onCancel = { showManualLocationEntry = false },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Getting Location Indicator
        if (locationState.isGettingLocation) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    Text(
                        text = "Getting your location...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Search Results
        SearchResults(
            searchState = searchState,
            locationState = locationState,
            onProviderClick = onNavigateToProviderProfile,
            onRetry = { viewModel.searchWithCurrentFilters() },
            onSortByDistance = { viewModel.sortProvidersByDistance() },
            onSortByRating = { viewModel.sortProvidersByRating() },
            onSortByFees = { viewModel.sortProvidersByFees() },
            hasLocation = locationState.hasLocation,
            showMapView = showMapView
        )
    }
}

@Composable
private fun SearchHeader(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onToggleFilters: () -> Unit,
    hasActiveFilters: Boolean,
    onLocationRequest: () -> Unit,
    locationState: LocationState,
    showMapView: Boolean,
    onToggleMapView: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search providers, specialties...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear"
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Filters Button
                FilterChip(
                    onClick = onToggleFilters,
                    label = { Text("Filters") },
                    selected = hasActiveFilters,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )

                // Location Button
                FilterChip(
                    onClick = onLocationRequest,
                    label = { 
                        Text(
                            if (locationState.hasLocation) "Location On" 
                            else if (locationState.hasPermission) "Get Location"
                            else "Enable Location"
                        )
                    },
                    selected = locationState.hasLocation,
                    leadingIcon = {
                        Icon(
                            imageVector = if (locationState.hasLocation) Icons.Default.LocationOn 
                                         else Icons.Default.LocationOff,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )

                // Map Toggle Button
                FilterChip(
                    onClick = onToggleMapView,
                    label = { Text(if (showMapView) "List" else "Map") },
                    selected = showMapView,
                    leadingIcon = {
                        Icon(
                            imageVector = if (showMapView) Icons.Default.List else Icons.Default.Map,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )

                // Search Button
                Button(
                    onClick = onSearch,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Search")
                }
            }

            // Location Status
            if (locationState.locationError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = locationState.locationError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun FiltersSection(
    filters: SearchFilters,
    onServiceTypeChange: (String?) -> Unit,
    onLocationChange: (String?) -> Unit,
    onSpecialtyChange: (String?) -> Unit,
    onRadiusChange: (Double?) -> Unit,
    onClearFilters: () -> Unit,
    onApplyFilters: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Filters",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Service Type Filter
            ServiceTypeFilter(
                selectedServiceType = filters.serviceType,
                onServiceTypeChange = onServiceTypeChange
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Location Filter
            OutlinedTextField(
                value = filters.location ?: "",
                onValueChange = onLocationChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Location") },
                placeholder = { Text("Enter city or area") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null
                    )
                },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Specialty Filter
            SpecialtyFilter(
                selectedSpecialty = filters.specialty,
                onSpecialtyChange = onSpecialtyChange
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Radius Filter
            RadiusFilter(
                selectedRadius = filters.radius,
                onRadiusChange = onRadiusChange
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onClearFilters,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Clear")
                }

                Button(
                    onClick = onApplyFilters,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Apply")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceTypeFilter(
    selectedServiceType: String?,
    onServiceTypeChange: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val serviceTypes = listOf(
        "Doctor",
        "Dentist", 
        "Laboratory",
        "Ultrasound",
        "Pharmacy",
        "Physiotherapy",
        "Mental Health"
    )

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedServiceType ?: "",
            onValueChange = { },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            readOnly = true,
            label = { Text("Service Type") },
            placeholder = { Text("Select service type") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("All Services") },
                onClick = {
                    onServiceTypeChange(null)
                    expanded = false
                }
            )
            serviceTypes.forEach { serviceType ->
                DropdownMenuItem(
                    text = { Text(serviceType) },
                    onClick = {
                        onServiceTypeChange(serviceType)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpecialtyFilter(
    selectedSpecialty: String?,
    onSpecialtyChange: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val specialties = listOf(
        "General Medicine",
        "Cardiology",
        "Dermatology",
        "Orthopedics",
        "Pediatrics",
        "Gynecology",
        "Neurology",
        "Psychiatry",
        "Ophthalmology",
        "ENT"
    )

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedSpecialty ?: "",
            onValueChange = { },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            readOnly = true,
            label = { Text("Specialty") },
            placeholder = { Text("Select specialty") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("All Specialties") },
                onClick = {
                    onSpecialtyChange(null)
                    expanded = false
                }
            )
            specialties.forEach { specialty ->
                DropdownMenuItem(
                    text = { Text(specialty) },
                    onClick = {
                        onSpecialtyChange(specialty)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun RadiusFilter(
    selectedRadius: Double?,
    onRadiusChange: (Double?) -> Unit
) {
    var sliderValue by remember { mutableStateOf(selectedRadius?.toFloat() ?: 10f) }
    
    Column {
        Text(
            text = "Search Radius: ${sliderValue.toInt()} km",
            style = MaterialTheme.typography.bodyMedium
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Slider(
            value = sliderValue,
            onValueChange = { 
                sliderValue = it
                onRadiusChange(it.toDouble())
            },
            valueRange = 1f..50f,
            steps = 49,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SearchResults(
    searchState: com.healthradar.app.presentation.viewmodel.SearchState,
    locationState: LocationState,
    onProviderClick: (String) -> Unit,
    onRetry: () -> Unit,
    onSortByDistance: () -> Unit,
    onSortByRating: () -> Unit,
    onSortByFees: () -> Unit,
    hasLocation: Boolean,
    showMapView: Boolean
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Sort Options
        if (searchState.providers.isNotEmpty()) {
            SortOptionsRow(
                onSortByDistance = onSortByDistance,
                onSortByRating = onSortByRating,
                onSortByFees = onSortByFees,
                hasLocation = hasLocation
            )
        }

        // Results Content
        when {
            searchState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Searching providers...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            searchState.error != null -> {
                ErrorState(
                    error = searchState.error,
                    onRetry = onRetry
                )
            }

            !searchState.hasSearched -> {
                EmptySearchState()
            }

            searchState.isEmpty -> {
                NoResultsState()
            }

            else -> {
                if (showMapView) {
                    // Map View
                    GoogleMapView(
                        modifier = Modifier.fillMaxSize(),
                        userLocation = if (hasLocation) {
                            com.healthradar.app.data.location.LocationCoordinates(
                                latitude = locationState.latitude!!,
                                longitude = locationState.longitude!!,
                                accuracy = locationState.accuracy
                            )
                        } else null,
                        providers = searchState.providers,
                        onProviderMarkerClick = { provider ->
                            onProviderClick(provider.id)
                        },
                        showUserLocation = hasLocation,
                        showProviderMarkers = true,
                        initialZoom = 12f
                    )
                } else {
                    // List View
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "${searchState.providers.size} providers found",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }

                        items(searchState.providers) { provider ->
                            ProviderCard(
                                provider = provider,
                                onClick = { onProviderClick(provider.id) },
                                userLatitude = if (hasLocation) locationState.latitude else null,
                                userLongitude = if (hasLocation) locationState.longitude else null
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SortOptionsRow(
    onSortByDistance: () -> Unit,
    onSortByRating: () -> Unit,
    onSortByFees: () -> Unit,
    hasLocation: Boolean
) {
    LazyColumn {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Sort by:",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )

                if (hasLocation) {
                    FilterChip(
                        onClick = onSortByDistance,
                        label = { Text("Distance") },
                        selected = false,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.NearMe,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                FilterChip(
                    onClick = onSortByRating,
                    label = { Text("Rating") },
                    selected = false,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )

                FilterChip(
                    onClick = onSortByFees,
                    label = { Text("Fees") },
                    selected = false,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.AttachMoney,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun EmptySearchState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Find Healthcare Providers",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Search for doctors, dentists, labs, and other healthcare services near you",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun NoResultsState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.SearchOff,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No providers found",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Try adjusting your search criteria or location",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun ErrorState(
    error: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Search Failed",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

private fun hasActiveFilters(filters: SearchFilters): Boolean {
    return filters.serviceType != null ||
            filters.location != null ||
            filters.specialty != null ||
            filters.radius != null
}
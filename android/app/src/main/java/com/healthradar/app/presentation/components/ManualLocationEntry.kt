package com.healthradar.app.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.healthradar.app.R
import com.healthradar.app.data.location.LocationCoordinates

/**
 * Composable for manual location entry when GPS is not available
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualLocationEntry(
    onLocationEntered: (LocationCoordinates) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }
    var isLatitudeError by remember { mutableStateOf(false) }
    var isLongitudeError by remember { mutableStateOf(false) }
    
    fun validateAndSubmit() {
        val lat = latitude.toDoubleOrNull()
        val lon = longitude.toDoubleOrNull()
        
        isLatitudeError = lat == null || lat < -90 || lat > 90
        isLongitudeError = lon == null || lon < -180 || lon > 180
        
        if (!isLatitudeError && !isLongitudeError && lat != null && lon != null) {
            onLocationEntered(LocationCoordinates(lat, lon))
        }
    }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.manual_location_entry),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Text(
                text = stringResource(R.string.manual_location_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            OutlinedTextField(
                value = latitude,
                onValueChange = { 
                    latitude = it
                    isLatitudeError = false
                },
                label = { Text(stringResource(R.string.latitude)) },
                placeholder = { Text("e.g., 28.6139") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = isLatitudeError,
                supportingText = if (isLatitudeError) {
                    { Text(stringResource(R.string.invalid_latitude)) }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )
            
            OutlinedTextField(
                value = longitude,
                onValueChange = { 
                    longitude = it
                    isLongitudeError = false
                },
                label = { Text(stringResource(R.string.longitude)) },
                placeholder = { Text("e.g., 77.2090") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = isLongitudeError,
                supportingText = if (isLongitudeError) {
                    { Text(stringResource(R.string.invalid_longitude)) }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                TextButton(onClick = onCancel) {
                    Text(stringResource(R.string.cancel))
                }
                
                Button(
                    onClick = { validateAndSubmit() },
                    enabled = latitude.isNotBlank() && longitude.isNotBlank()
                ) {
                    Text(stringResource(R.string.use_location))
                }
            }
        }
    }
}

/**
 * Composable for location permission denied state
 */
@Composable
fun LocationPermissionDenied(
    onRequestPermission: () -> Unit,
    onManualEntry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.location_permission_denied),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            
            Text(
                text = stringResource(R.string.location_permission_explanation),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onManualEntry,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.enter_manually))
                }
                
                Button(
                    onClick = onRequestPermission,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.grant_permission))
                }
            }
        }
    }
}
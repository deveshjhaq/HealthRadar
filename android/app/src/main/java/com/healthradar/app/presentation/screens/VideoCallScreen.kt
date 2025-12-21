package com.healthradar.app.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.healthradar.app.R
import com.healthradar.app.data.video.VideoCallState
import com.healthradar.app.presentation.viewmodel.VideoCallViewModel
import im.zego.zegoexpress.ZegoExpressEngine
import im.zego.zegoexpress.entity.ZegoCanvas
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoCallScreen(
    appointmentId: String,
    onNavigateBack: () -> Unit,
    viewModel: VideoCallViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] == true
        val audioGranted = permissions[Manifest.permission.RECORD_AUDIO] == true
        
        if (cameraGranted && audioGranted) {
            viewModel.initializeVideoCall(context, appointmentId)
        } else {
            viewModel.setError("Camera and microphone permissions are required for video calls")
        }
    }
    
    // Check permissions on first composition
    LaunchedEffect(Unit) {
        val cameraPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        val audioPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
        
        if (cameraPermission == PackageManager.PERMISSION_GRANTED && 
            audioPermission == PackageManager.PERMISSION_GRANTED) {
            viewModel.initializeVideoCall(context, appointmentId)
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO
                )
            )
        }
    }
    
    // Handle back navigation when call ends
    LaunchedEffect(uiState.connectionState) {
        if (uiState.connectionState == VideoCallState.DISCONNECTED && uiState.hasJoinedRoom) {
            delay(1000) // Brief delay to show disconnection state
            onNavigateBack()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when (uiState.connectionState) {
            VideoCallState.DISCONNECTED -> {
                if (uiState.error != null) {
                    VideoCallErrorScreen(
                        error = uiState.error,
                        onRetry = { viewModel.initializeVideoCall(context, appointmentId) },
                        onBack = onNavigateBack
                    )
                } else {
                    VideoCallLoadingScreen()
                }
            }
            VideoCallState.CONNECTING -> {
                VideoCallLoadingScreen()
            }
            VideoCallState.CONNECTED -> {
                VideoCallActiveScreen(
                    uiState = uiState,
                    onToggleMicrophone = viewModel::toggleMicrophone,
                    onToggleCamera = viewModel::toggleCamera,
                    onSwitchCamera = viewModel::switchCamera,
                    onEndCall = {
                        viewModel.endCall()
                        onNavigateBack()
                    }
                )
            }
        }
        
        // Top bar with appointment info
        if (uiState.connectionState == VideoCallState.CONNECTED) {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.video_consultation),
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black.copy(alpha = 0.7f)
                ),
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun VideoCallLoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = stringResource(R.string.connecting_to_video_call),
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun VideoCallErrorScreen(
    error: String,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(48.dp)
                )
                
                Text(
                    text = stringResource(R.string.video_call_error),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.go_back))
                    }
                    
                    Button(
                        onClick = onRetry,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoCallActiveScreen(
    uiState: VideoCallUiState,
    onToggleMicrophone: () -> Unit,
    onToggleCamera: () -> Unit,
    onSwitchCamera: () -> Unit,
    onEndCall: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Video preview area - Mock implementation
        AndroidView(
            factory = { context ->
                // Create a mock view for video rendering
                val view = android.view.View(context)
                view.setBackgroundColor(android.graphics.Color.BLACK)
                
                // TODO: Replace with actual ZegoCloud video rendering when SDK is available:
                /*
                val canvas = ZegoCanvas(view)
                ZegoExpressEngine.getEngine()?.startPreview(canvas)
                */
                
                view
            },
            modifier = Modifier.fillMaxSize()
        )
        
        // Call duration
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp)
                .background(
                    Color.Black.copy(alpha = 0.6f),
                    RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = formatCallDuration(uiState.callDuration),
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        
        // Control buttons
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .background(
                    Color.Black.copy(alpha = 0.8f),
                    RoundedCornerShape(32.dp)
                )
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Microphone toggle
            VideoCallControlButton(
                icon = if (uiState.isMicrophoneEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                isEnabled = uiState.isMicrophoneEnabled,
                onClick = onToggleMicrophone,
                contentDescription = if (uiState.isMicrophoneEnabled) "Mute microphone" else "Unmute microphone"
            )
            
            // Camera toggle
            VideoCallControlButton(
                icon = if (uiState.isCameraEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                isEnabled = uiState.isCameraEnabled,
                onClick = onToggleCamera,
                contentDescription = if (uiState.isCameraEnabled) "Turn off camera" else "Turn on camera"
            )
            
            // Switch camera
            VideoCallControlButton(
                icon = Icons.Default.Cameraswitch,
                isEnabled = true,
                onClick = onSwitchCamera,
                contentDescription = "Switch camera"
            )
            
            // End call
            VideoCallControlButton(
                icon = Icons.Default.CallEnd,
                isEnabled = true,
                onClick = onEndCall,
                contentDescription = "End call",
                backgroundColor = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun VideoCallControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isEnabled: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    backgroundColor: Color = MaterialTheme.colorScheme.surface
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(
                if (isEnabled) backgroundColor else backgroundColor.copy(alpha = 0.5f)
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isEnabled) Color.White else Color.Gray,
            modifier = Modifier.size(24.dp)
        )
    }
}

private fun formatCallDuration(seconds: Int): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return String.format("%02d:%02d", minutes, remainingSeconds)
}

// Data class for UI state
data class VideoCallUiState(
    val connectionState: VideoCallState = VideoCallState.DISCONNECTED,
    val isMicrophoneEnabled: Boolean = true,
    val isCameraEnabled: Boolean = true,
    val callDuration: Int = 0,
    val error: String? = null,
    val hasJoinedRoom: Boolean = false
)
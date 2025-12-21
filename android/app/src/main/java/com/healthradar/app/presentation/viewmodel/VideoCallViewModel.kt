package com.healthradar.app.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.data.video.VideoCallManager
import com.healthradar.app.data.video.VideoCallState
import com.healthradar.app.presentation.screens.VideoCallUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideoCallViewModel @Inject constructor(
    private val videoCallManager: VideoCallManager
) : ViewModel() {

    private val _callDuration = MutableStateFlow(0)
    private var callDurationJob: Job? = null
    private var hasJoinedRoom = false

    val uiState: StateFlow<VideoCallUiState> = combine(
        videoCallManager.connectionState,
        videoCallManager.isMicrophoneEnabled,
        videoCallManager.isCameraEnabled,
        videoCallManager.error,
        _callDuration
    ) { connectionState, isMicEnabled, isCameraEnabled, error, duration ->
        VideoCallUiState(
            connectionState = connectionState,
            isMicrophoneEnabled = isMicEnabled,
            isCameraEnabled = isCameraEnabled,
            callDuration = duration,
            error = error,
            hasJoinedRoom = hasJoinedRoom
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VideoCallUiState()
    )

    /**
     * Initialize video call for the given appointment
     */
    fun initializeVideoCall(context: Context, appointmentId: String) {
        viewModelScope.launch {
            try {
                // Check if video call provider is available
                if (!videoCallManager.isProviderAvailable()) {
                    setError("Video call service is not available")
                    return@launch
                }
                
                // Clear any previous errors
                videoCallManager.clearError()
                
                // Initialize the video engine
                videoCallManager.initializeEngine(context)
                
                // Generate user info from appointment (in real app, get from user session)
                val userId = "patient_${System.currentTimeMillis()}" // In real app, use actual user ID
                val userName = "Patient" // In real app, use actual user name
                
                // Join the video room using appointment ID
                videoCallManager.joinRoom(appointmentId, userId, userName)
                hasJoinedRoom = true
                
                // Start call duration timer when connected
                videoCallManager.connectionState.collect { state ->
                    if (state == VideoCallState.CONNECTED) {
                        startCallDurationTimer()
                    } else {
                        stopCallDurationTimer()
                    }
                }
                
            } catch (e: Exception) {
                setError("Failed to initialize video call: ${e.message}")
            }
        }
    }

    /**
     * Toggle microphone on/off
     */
    fun toggleMicrophone() {
        videoCallManager.toggleMicrophone()
    }

    /**
     * Toggle camera on/off
     */
    fun toggleCamera() {
        videoCallManager.toggleCamera()
    }

    /**
     * Switch between front and back camera
     */
    fun switchCamera() {
        videoCallManager.switchCamera()
    }

    /**
     * End the video call
     */
    fun endCall() {
        stopCallDurationTimer()
        videoCallManager.leaveRoom()
        hasJoinedRoom = false
    }

    /**
     * Set error message
     */
    fun setError(message: String) {
        // This would typically be handled by the service, but we can add it here for UI-specific errors
        viewModelScope.launch {
            // For now, we'll handle this through the service's error flow
        }
    }

    /**
     * Start the call duration timer
     */
    private fun startCallDurationTimer() {
        callDurationJob?.cancel()
        callDurationJob = viewModelScope.launch {
            while (true) {
                delay(1000) // Update every second
                _callDuration.value += 1
            }
        }
    }

    /**
     * Stop the call duration timer
     */
    private fun stopCallDurationTimer() {
        callDurationJob?.cancel()
        _callDuration.value = 0
    }

    override fun onCleared() {
        super.onCleared()
        stopCallDurationTimer()
        videoCallManager.cleanup()
    }
}
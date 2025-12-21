package com.healthradar.app.data.video

import android.content.Context
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager class that handles video call functionality with multiple provider support
 */
@Singleton
class VideoCallManager @Inject constructor(
    private val zegoCloudService: VideoCallService
) {
    
    // Currently using ZegoCloud as the primary provider
    // Jitsi Meet can be added as an alternative when dependency issues are resolved
    private val currentProvider = VideoCallProvider.ZEGO_CLOUD
    
    enum class VideoCallProvider {
        ZEGO_CLOUD,
        JITSI_MEET // Future implementation
    }
    
    // Delegate to the current provider
    val connectionState: StateFlow<VideoCallState> = zegoCloudService.connectionState
    val isMicrophoneEnabled: StateFlow<Boolean> = zegoCloudService.isMicrophoneEnabled
    val isCameraEnabled: StateFlow<Boolean> = zegoCloudService.isCameraEnabled
    val error: StateFlow<String?> = zegoCloudService.error
    
    /**
     * Initialize the video call engine
     */
    fun initializeEngine(context: Context) {
        when (currentProvider) {
            VideoCallProvider.ZEGO_CLOUD -> zegoCloudService.initializeEngine(context)
            VideoCallProvider.JITSI_MEET -> {
                // TODO: Implement Jitsi Meet initialization when dependency is available
                throw UnsupportedOperationException("Jitsi Meet not yet implemented")
            }
        }
    }
    
    /**
     * Join a video call room
     */
    fun joinRoom(appointmentId: String, userId: String, userName: String) {
        when (currentProvider) {
            VideoCallProvider.ZEGO_CLOUD -> zegoCloudService.joinRoom(appointmentId, userId, userName)
            VideoCallProvider.JITSI_MEET -> {
                // TODO: Implement Jitsi Meet room joining
                throw UnsupportedOperationException("Jitsi Meet not yet implemented")
            }
        }
    }
    
    /**
     * Leave the video call room
     */
    fun leaveRoom() {
        when (currentProvider) {
            VideoCallProvider.ZEGO_CLOUD -> zegoCloudService.leaveRoom()
            VideoCallProvider.JITSI_MEET -> {
                // TODO: Implement Jitsi Meet room leaving
            }
        }
    }
    
    /**
     * Toggle microphone on/off
     */
    fun toggleMicrophone() {
        when (currentProvider) {
            VideoCallProvider.ZEGO_CLOUD -> zegoCloudService.toggleMicrophone()
            VideoCallProvider.JITSI_MEET -> {
                // TODO: Implement Jitsi Meet microphone toggle
            }
        }
    }
    
    /**
     * Toggle camera on/off
     */
    fun toggleCamera() {
        when (currentProvider) {
            VideoCallProvider.ZEGO_CLOUD -> zegoCloudService.toggleCamera()
            VideoCallProvider.JITSI_MEET -> {
                // TODO: Implement Jitsi Meet camera toggle
            }
        }
    }
    
    /**
     * Switch between front and back camera
     */
    fun switchCamera() {
        when (currentProvider) {
            VideoCallProvider.ZEGO_CLOUD -> zegoCloudService.switchCamera()
            VideoCallProvider.JITSI_MEET -> {
                // TODO: Implement Jitsi Meet camera switch
            }
        }
    }
    
    /**
     * Clean up resources
     */
    fun cleanup() {
        when (currentProvider) {
            VideoCallProvider.ZEGO_CLOUD -> zegoCloudService.cleanup()
            VideoCallProvider.JITSI_MEET -> {
                // TODO: Implement Jitsi Meet cleanup
            }
        }
    }
    
    /**
     * Clear error state
     */
    fun clearError() {
        when (currentProvider) {
            VideoCallProvider.ZEGO_CLOUD -> zegoCloudService.clearError()
            VideoCallProvider.JITSI_MEET -> {
                // TODO: Implement Jitsi Meet error clearing
            }
        }
    }
    
    /**
     * Get the current video call provider
     */
    fun getCurrentProvider(): VideoCallProvider = currentProvider
    
    /**
     * Check if the current provider is available
     */
    fun isProviderAvailable(): Boolean {
        return when (currentProvider) {
            VideoCallProvider.ZEGO_CLOUD -> true // ZegoCloud is available
            VideoCallProvider.JITSI_MEET -> false // Jitsi Meet dependency issue
        }
    }
}
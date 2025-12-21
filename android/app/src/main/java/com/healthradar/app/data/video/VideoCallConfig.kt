package com.healthradar.app.data.video

/**
 * Configuration class for video call settings
 */
data class VideoCallConfig(
    val appId: Long,
    val appSign: String,
    val maxRoomMembers: Int = 10,
    val enableAudioAutoGainControl: Boolean = true,
    val enableAudioNoiseSuppress: Boolean = true,
    val enableAudioEchoCancellation: Boolean = true,
    val videoResolution: VideoResolution = VideoResolution.RESOLUTION_720P,
    val videoBitrate: Int = 1200, // kbps
    val videoFrameRate: Int = 15
) {
    
    enum class VideoResolution(val width: Int, val height: Int) {
        RESOLUTION_360P(640, 360),
        RESOLUTION_540P(960, 540),
        RESOLUTION_720P(1280, 720),
        RESOLUTION_1080P(1920, 1080)
    }
    
    companion object {
        /**
         * Default configuration for HealthRadar video calls
         */
        fun defaultConfig(appId: Long, appSign: String): VideoCallConfig {
            return VideoCallConfig(
                appId = appId,
                appSign = appSign,
                maxRoomMembers = 2, // Patient + Provider
                enableAudioAutoGainControl = true,
                enableAudioNoiseSuppress = true,
                enableAudioEchoCancellation = true,
                videoResolution = VideoResolution.RESOLUTION_720P,
                videoBitrate = 800, // Lower bitrate for mobile
                videoFrameRate = 15
            )
        }
        
        /**
         * High quality configuration for stable connections
         */
        fun highQualityConfig(appId: Long, appSign: String): VideoCallConfig {
            return VideoCallConfig(
                appId = appId,
                appSign = appSign,
                maxRoomMembers = 2,
                enableAudioAutoGainControl = true,
                enableAudioNoiseSuppress = true,
                enableAudioEchoCancellation = true,
                videoResolution = VideoResolution.RESOLUTION_1080P,
                videoBitrate = 1500,
                videoFrameRate = 30
            )
        }
        
        /**
         * Low bandwidth configuration for poor connections
         */
        fun lowBandwidthConfig(appId: Long, appSign: String): VideoCallConfig {
            return VideoCallConfig(
                appId = appId,
                appSign = appSign,
                maxRoomMembers = 2,
                enableAudioAutoGainControl = true,
                enableAudioNoiseSuppress = true,
                enableAudioEchoCancellation = true,
                videoResolution = VideoResolution.RESOLUTION_360P,
                videoBitrate = 400,
                videoFrameRate = 10
            )
        }
    }
}
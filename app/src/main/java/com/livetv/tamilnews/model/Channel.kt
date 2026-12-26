package com.livetv.tamilnews.model

enum class SourceType {
    YOUTUBE,
    HLS
}

data class Channel(
    val id: String,
    val number: Int,
    val name: String,
    val shortName: String,
    val language: String,
    val category: String,
    val sourceType: SourceType,
    val youtubeChannelId: String = "",
    val youtubeHandle: String = "",
    val streamUrl: String = "",
    val accentColorHex: Long = 0xFF00E5FF,
    val description: String = "",
    val isCustom: Boolean = false
) {
    /** Official watch URL to open inside the YouTube app if embedding is disabled. */
    val youtubeLiveUrl: String
        get() = when {
            youtubeChannelId.isNotBlank() -> "https://www.youtube.com/channel/$youtubeChannelId/live"
            youtubeHandle.isNotBlank() -> {
                val handle = if (youtubeHandle.startsWith("@")) youtubeHandle else "@$youtubeHandle"
                "https://www.youtube.com/$handle/live"
            }
            else -> streamUrl
        }
}

sealed interface PlaybackStatus {
    data object Idle : PlaybackStatus
    data object Buffering : PlaybackStatus
    data object Playing : PlaybackStatus
    data object Paused : PlaybackStatus
    data class Reconnecting(val reason: String, val secondsRemaining: Int) : PlaybackStatus
    data class Error(
        val code: String,
        val title: String,
        val message: String,
        val isEmbedRestricted: Boolean = false
    ) : PlaybackStatus
}

data class AppSettings(
    val autoHideControlsSeconds: Int = 5,
    val highContrastFocus: Boolean = false,
    val reduceMotion: Boolean = false,
    val enableTouchGestures: Boolean = true,
    val autoReconnectOnEnd: Boolean = true,
    val remotePlaylistUrl: String = ""
)

data class HudFeedback(
    val icon: String,
    val label: String,
    val progress: Float? = null
)

enum class ChannelFilter(val label: String) {
    ALL("All"),
    FAVORITES("Favorites"),
    TAMIL("Tamil"),
    ENGLISH("English"),
    CUSTOM("Playlist")
}

enum class AspectMode(val label: String) {
    FIT("Fit"),
    FILL("Zoom")
}

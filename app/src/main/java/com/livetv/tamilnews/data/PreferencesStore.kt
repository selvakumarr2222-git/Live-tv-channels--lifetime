package com.livetv.tamilnews.data

import android.content.Context
import com.livetv.tamilnews.model.AppSettings

class PreferencesStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getFavoriteIds(): Set<String> =
        prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

    fun setFavoriteIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, ids).apply()
    }

    fun getLastChannelId(): String? = prefs.getString(KEY_LAST_CHANNEL, null)

    fun setLastChannelId(id: String) {
        prefs.edit().putString(KEY_LAST_CHANNEL, id).apply()
    }

    fun getSettings(): AppSettings = AppSettings(
        autoHideControlsSeconds = prefs.getInt(KEY_AUTOHIDE_SEC, 5),
        highContrastFocus = prefs.getBoolean(KEY_HIGH_CONTRAST, false),
        reduceMotion = prefs.getBoolean(KEY_REDUCE_MOTION, false),
        enableTouchGestures = prefs.getBoolean(KEY_TOUCH_GESTURES, true),
        autoReconnectOnEnd = prefs.getBoolean(KEY_AUTO_RECONNECT, true),
        remotePlaylistUrl = prefs.getString(KEY_PLAYLIST_URL, "").orEmpty()
    )

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putInt(KEY_AUTOHIDE_SEC, settings.autoHideControlsSeconds)
            .putBoolean(KEY_HIGH_CONTRAST, settings.highContrastFocus)
            .putBoolean(KEY_REDUCE_MOTION, settings.reduceMotion)
            .putBoolean(KEY_TOUCH_GESTURES, settings.enableTouchGestures)
            .putBoolean(KEY_AUTO_RECONNECT, settings.autoReconnectOnEnd)
            .putString(KEY_PLAYLIST_URL, settings.remotePlaylistUrl)
            .apply()
    }

    fun getCachedPlaylist(): String = prefs.getString(KEY_CACHED_PLAYLIST, "").orEmpty()

    fun saveCachedPlaylist(rawContent: String) {
        prefs.edit().putString(KEY_CACHED_PLAYLIST, rawContent).apply()
    }

    companion object {
        private const val PREFS_NAME = "live_tv_prefs"
        private const val KEY_FAVORITES = "favorite_channel_ids"
        private const val KEY_LAST_CHANNEL = "last_channel_id"
        private const val KEY_AUTOHIDE_SEC = "auto_hide_seconds"
        private const val KEY_HIGH_CONTRAST = "high_contrast_focus"
        private const val KEY_REDUCE_MOTION = "reduce_motion"
        private const val KEY_TOUCH_GESTURES = "touch_gestures"
        private const val KEY_AUTO_RECONNECT = "auto_reconnect"
        private const val KEY_PLAYLIST_URL = "remote_playlist_url"
        private const val KEY_CACHED_PLAYLIST = "cached_playlist_raw"
    }
}

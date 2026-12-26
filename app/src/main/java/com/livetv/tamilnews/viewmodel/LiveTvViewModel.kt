package com.livetv.tamilnews.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.livetv.tamilnews.data.ChannelRepository
import com.livetv.tamilnews.data.PreferencesStore
import com.livetv.tamilnews.model.AppSettings
import com.livetv.tamilnews.model.AspectMode
import com.livetv.tamilnews.model.Channel
import com.livetv.tamilnews.model.ChannelFilter
import com.livetv.tamilnews.model.HudFeedback
import com.livetv.tamilnews.model.PlaybackStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LiveTvUiState(
    val channels: List<Channel> = emptyList(),
    val activeChannelIndex: Int = 0,
    val favoriteIds: Set<String> = emptySet(),
    val activeFilter: ChannelFilter = ChannelFilter.ALL,
    val searchQuery: String = "",
    val isPlaying: Boolean = true,
    val isMuted: Boolean = false,
    val aspectMode: AspectMode = AspectMode.FIT,
    val playbackStatus: PlaybackStatus = PlaybackStatus.Buffering,
    val showControls: Boolean = true,
    val showGuide: Boolean = false,
    val showSettings: Boolean = false,
    val showChannelBanner: Boolean = true,
    val numericBuffer: String = "",
    val reloadToken: Int = 0,
    val hudFeedback: HudFeedback? = null,
    val settings: AppSettings = AppSettings(),
    val isImportingPlaylist: Boolean = false,
    val playlistMessage: String? = null,
    val isInPipMode: Boolean = false,
    val exitWarningVisible: Boolean = false,
    val accessibilityAnnouncement: String = ""
) {
    val activeChannel: Channel?
        get() = channels.getOrNull(activeChannelIndex)

    val filteredChannels: List<Channel>
        get() = channels.filter { ch ->
            val matchesFilter = when (activeFilter) {
                ChannelFilter.ALL -> true
                ChannelFilter.FAVORITES -> ch.id in favoriteIds
                ChannelFilter.TAMIL -> ch.language.equals("Tamil", ignoreCase = true)
                ChannelFilter.ENGLISH -> ch.language.equals("English", ignoreCase = true)
                ChannelFilter.CUSTOM -> ch.isCustom
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                ch.name.contains(q, ignoreCase = true) ||
                ch.shortName.contains(q, ignoreCase = true) ||
                ch.number.toString() == q ||
                ch.category.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }
}

class LiveTvViewModel(application: Application) : AndroidViewModel(application) {
    private val store = PreferencesStore(application.applicationContext)
    private val repository = ChannelRepository(store)

    private val _uiState = MutableStateFlow(LiveTvUiState())
    val uiState: StateFlow<LiveTvUiState> = _uiState.asStateFlow()

    private var autoHideJob: Job? = null
    private var bannerJob: Job? = null
    private var numericJob: Job? = null
    private var hudJob: Job? = null
    private var reconnectJob: Job? = null
    private var exitWarningJob: Job? = null
    private var lastAutoReconnectChannelId: String? = null
    private var autoReconnectAttempts: Int = 0

    init {
        val loadedChannels = repository.loadChannels()
        val favorites = store.getFavoriteIds()
        val settings = store.getSettings()
        val lastId = store.getLastChannelId()
        val initialIdx = loadedChannels.indexOfFirst { it.id == lastId }.takeIf { it >= 0 } ?: 0

        _uiState.value = LiveTvUiState(
            channels = loadedChannels,
            activeChannelIndex = initialIdx,
            favoriteIds = favorites,
            settings = settings,
            showControls = true,
            showChannelBanner = true
        )
        scheduleControlsAutoHide()
        scheduleBannerAutoHide()
    }

    fun selectChannel(channel: Channel) {
        val idx = _uiState.value.channels.indexOfFirst { it.id == channel.id }
        if (idx < 0) return
        switchToIndex(idx, keepGuideOpen = false)
    }

    fun nextChannel() {
        val size = _uiState.value.channels.size
        if (size == 0) return
        val next = (_uiState.value.activeChannelIndex + 1) % size
        switchToIndex(next, keepGuideOpen = false)
    }

    fun previousChannel() {
        val size = _uiState.value.channels.size
        if (size == 0) return
        val prev = (_uiState.value.activeChannelIndex - 1 + size) % size
        switchToIndex(prev, keepGuideOpen = false)
    }

    private fun switchToIndex(index: Int, keepGuideOpen: Boolean) {
        reconnectJob?.cancel()
        val channel = _uiState.value.channels.getOrNull(index) ?: return
        lastAutoReconnectChannelId = null
        autoReconnectAttempts = 0
        store.setLastChannelId(channel.id)
        _uiState.update {
            it.copy(
                activeChannelIndex = index,
                isPlaying = true,
                playbackStatus = PlaybackStatus.Buffering,
                showGuide = keepGuideOpen,
                showChannelBanner = true,
                numericBuffer = "",
                accessibilityAnnouncement = "Channel ${channel.number}, ${channel.name}, ${channel.language}"
            )
        }
        scheduleBannerAutoHide()
        scheduleControlsAutoHide()
    }

    fun onDigitPressed(digit: Int) {
        val current = _uiState.value.numericBuffer
        val updated = if (current.length >= 3) digit.toString() else current + digit.toString()
        _uiState.update { it.copy(numericBuffer = updated) }
        numericJob?.cancel()
        numericJob = viewModelScope.launch {
            delay(1_400)
            commitNumericChannel()
        }
    }

    fun commitNumericChannel(): Boolean {
        numericJob?.cancel()
        val num = _uiState.value.numericBuffer.toIntOrNull() ?: return false
        _uiState.update { it.copy(numericBuffer = "") }
        val idx = _uiState.value.channels.indexOfFirst { it.number == num }
        if (idx >= 0) {
            switchToIndex(idx, keepGuideOpen = false)
            return true
        }
        showHud("CH", "Channel $num not found")
        return false
    }

    fun togglePlayPause() {
        val nowPlaying = !_uiState.value.isPlaying
        _uiState.update {
            it.copy(
                isPlaying = nowPlaying,
                showControls = true,
                accessibilityAnnouncement = if (nowPlaying) "Playing" else "Paused"
            )
        }
        showHud(if (nowPlaying) "PLAY" else "PAUSE", if (nowPlaying) "Playing" else "Paused")
        if (nowPlaying) {
            scheduleControlsAutoHide()
        } else {
            autoHideJob?.cancel()
        }
    }

    fun setPlaying(play: Boolean) {
        if (_uiState.value.isPlaying == play) return
        togglePlayPause()
    }

    fun toggleMute() {
        val nowMuted = !_uiState.value.isMuted
        _uiState.update {
            it.copy(
                isMuted = nowMuted,
                showControls = true,
                accessibilityAnnouncement = if (nowMuted) "Muted" else "Unmuted"
            )
        }
        showHud(if (nowMuted) "MUTE" else "VOL", if (nowMuted) "Audio Muted" else "Audio On")
        scheduleControlsAutoHide()
    }

    fun toggleAspectMode() {
        val next = if (_uiState.value.aspectMode == AspectMode.FIT) AspectMode.FILL else AspectMode.FIT
        _uiState.update {
            it.copy(
                aspectMode = next,
                accessibilityAnnouncement = "Aspect ratio ${next.label}"
            )
        }
        showHud("FIT", "View: ${next.label}")
        scheduleControlsAutoHide()
    }

    fun reloadCurrentChannel() {
        reconnectJob?.cancel()
        _uiState.update {
            it.copy(
                reloadToken = it.reloadToken + 1,
                isPlaying = true,
                playbackStatus = PlaybackStatus.Buffering,
                showControls = true,
                accessibilityAnnouncement = "Reloading live stream"
            )
        }
        showHud("SYNC", "Refreshing Live Feed")
        scheduleControlsAutoHide()
    }

    fun toggleFavorite(channelId: String? = _uiState.value.activeChannel?.id) {
        if (channelId.isNullOrBlank()) return
        val updated = _uiState.value.favoriteIds.toMutableSet()
        val added = if (channelId in updated) {
            updated.remove(channelId)
            false
        } else {
            updated.add(channelId)
            true
        }
        store.setFavoriteIds(updated)
        _uiState.update {
            it.copy(
                favoriteIds = updated,
                accessibilityAnnouncement = if (added) "Added to favorites" else "Removed from favorites"
            )
        }
        showHud("FAV", if (added) "Added to Favorites" else "Removed from Favorites")
        scheduleControlsAutoHide()
    }

    fun setFilter(filter: ChannelFilter) {
        _uiState.update { it.copy(activeFilter = filter) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun showControlsOverlay(autoHide: Boolean = true) {
        _uiState.update { it.copy(showControls = true) }
        if (autoHide && _uiState.value.isPlaying && !_uiState.value.showGuide && !_uiState.value.showSettings) {
            scheduleControlsAutoHide()
        } else {
            autoHideJob?.cancel()
        }
    }

    fun toggleControlsOverlay() {
        val next = !_uiState.value.showControls
        _uiState.update { it.copy(showControls = next) }
        if (next && _uiState.value.isPlaying) {
            scheduleControlsAutoHide()
        } else {
            autoHideJob?.cancel()
        }
    }

    fun hideControlsOverlay() {
        autoHideJob?.cancel()
        _uiState.update { it.copy(showControls = false) }
    }

    fun setGuideVisible(visible: Boolean) {
        _uiState.update {
            it.copy(
                showGuide = visible,
                showSettings = if (visible) false else it.showSettings,
                showControls = if (visible) true else it.showControls
            )
        }
        if (visible) {
            autoHideJob?.cancel()
        } else {
            scheduleControlsAutoHide()
        }
    }

    fun setSettingsVisible(visible: Boolean) {
        _uiState.update {
            it.copy(
                showSettings = visible,
                showGuide = if (visible) false else it.showGuide,
                playlistMessage = if (visible) null else it.playlistMessage
            )
        }
        if (visible) {
            autoHideJob?.cancel()
        } else {
            scheduleControlsAutoHide()
        }
    }

    fun onPlaybackStatusChanged(status: PlaybackStatus) {
        if (status is PlaybackStatus.Playing) {
            reconnectJob?.cancel()
            autoReconnectAttempts = 0
        }
        _uiState.update { it.copy(playbackStatus = status) }
    }

    /**
     * Live news channels sometimes restart their YouTube broadcast around the 12-24h mark.
     * Gracefully reconnect up to 2 times with a short countdown before showing an error card.
     */
    fun onStreamEnded() {
        val state = _uiState.value
        val active = state.activeChannel ?: return
        if (!state.settings.autoReconnectOnEnd) {
            _uiState.update {
                it.copy(
                    playbackStatus = PlaybackStatus.Error(
                        code = "ENDED",
                        title = "Broadcast Ended",
                        message = "This live broadcast restarted or ended. Select Retry to reconnect."
                    )
                )
            }
            return
        }

        if (lastAutoReconnectChannelId != active.id) {
            lastAutoReconnectChannelId = active.id
            autoReconnectAttempts = 0
        }

        if (autoReconnectAttempts >= 2) {
            _uiState.update {
                it.copy(
                    playbackStatus = PlaybackStatus.Error(
                        code = "ENDED",
                        title = "Channel Off-Air",
                        message = "Stream ended repeatedly. Retry manually or open on YouTube."
                    )
                )
            }
            return
        }

        autoReconnectAttempts++
        reconnectJob?.cancel()
        reconnectJob = viewModelScope.launch {
            for (sec in 6 downTo 1) {
                _uiState.update {
                    it.copy(
                        playbackStatus = PlaybackStatus.Reconnecting(
                            reason = "Broadcast restarting — reconnecting",
                            secondsRemaining = sec
                        )
                    )
                }
                delay(1_000)
            }
            _uiState.update {
                it.copy(
                    reloadToken = it.reloadToken + 1,
                    isPlaying = true,
                    playbackStatus = PlaybackStatus.Buffering
                )
            }
        }
    }

    fun showHud(icon: String, label: String, progress: Float? = null) {
        _uiState.update {
            it.copy(hudFeedback = HudFeedback(icon = icon, label = label, progress = progress))
        }
        hudJob?.cancel()
        hudJob = viewModelScope.launch {
            delay(1_300)
            _uiState.update { it.copy(hudFeedback = null) }
        }
    }

    fun updateSettings(newSettings: AppSettings) {
        store.saveSettings(newSettings)
        _uiState.update { it.copy(settings = newSettings) }
        scheduleControlsAutoHide()
    }

    fun importRemotePlaylist(url: String) {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(playlistMessage = "Enter a valid GitHub raw M3U or JSON URL.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isImportingPlaylist = true, playlistMessage = null) }
            val result = repository.fetchAndCacheRemotePlaylist(trimmed)
            result.fold(
                onSuccess = { imported ->
                    val updatedSettings = _uiState.value.settings.copy(remotePlaylistUrl = trimmed)
                    store.saveSettings(updatedSettings)
                    val merged = repository.loadChannels()
                    _uiState.update {
                        it.copy(
                            channels = merged,
                            settings = updatedSettings,
                            isImportingPlaylist = false,
                            activeFilter = ChannelFilter.CUSTOM,
                            playlistMessage = "Imported ${imported.size} channels from playlist."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isImportingPlaylist = false,
                            playlistMessage = err.message ?: "Failed to load playlist URL."
                        )
                    }
                }
            )
        }
    }

    fun clearRemotePlaylist() {
        repository.clearRemotePlaylist()
        val updatedSettings = _uiState.value.settings.copy(remotePlaylistUrl = "")
        store.saveSettings(updatedSettings)
        val base = repository.loadChannels()
        _uiState.update {
            it.copy(
                channels = base,
                activeChannelIndex = it.activeChannelIndex.coerceIn(0, (base.size - 1).coerceAtLeast(0)),
                settings = updatedSettings,
                activeFilter = if (it.activeFilter == ChannelFilter.CUSTOM) ChannelFilter.ALL else it.activeFilter,
                playlistMessage = "Cleared imported playlist."
            )
        }
    }

    fun setPipMode(inPip: Boolean) {
        _uiState.update {
            it.copy(
                isInPipMode = inPip,
                showControls = if (inPip) false else it.showControls,
                showGuide = if (inPip) false else it.showGuide,
                showSettings = if (inPip) false else it.showSettings
            )
        }
    }

    /**
     * Returns true if back was consumed inside the app, false if the Activity may exit.
     */
    fun handleBackPress(): Boolean {
        val state = _uiState.value
        return when {
            state.numericBuffer.isNotEmpty() -> {
                numericJob?.cancel()
                _uiState.update { it.copy(numericBuffer = "") }
                true
            }
            state.showSettings -> {
                setSettingsVisible(false)
                true
            }
            state.showGuide -> {
                setGuideVisible(false)
                true
            }
            state.showControls -> {
                hideControlsOverlay()
                true
            }
            !state.exitWarningVisible -> {
                _uiState.update { it.copy(exitWarningVisible = true) }
                exitWarningJob?.cancel()
                exitWarningJob = viewModelScope.launch {
                    delay(2_200)
                    _uiState.update { it.copy(exitWarningVisible = false) }
                }
                true
            }
            else -> false
        }
    }

    fun notifyUserInteraction() {
        if (_uiState.value.showControls && _uiState.value.isPlaying &&
            !_uiState.value.showGuide && !_uiState.value.showSettings
        ) {
            scheduleControlsAutoHide()
        }
    }

    private fun scheduleControlsAutoHide() {
        autoHideJob?.cancel()
        val seconds = _uiState.value.settings.autoHideControlsSeconds.coerceIn(3, 30)
        autoHideJob = viewModelScope.launch {
            delay(seconds * 1_000L)
            val s = _uiState.value
            if (s.isPlaying && !s.showGuide && !s.showSettings) {
                _uiState.update { it.copy(showControls = false) }
            }
        }
    }

    private fun scheduleBannerAutoHide() {
        bannerJob?.cancel()
        bannerJob = viewModelScope.launch {
            delay(4_000)
            _uiState.update { it.copy(showChannelBanner = false) }
        }
    }
}

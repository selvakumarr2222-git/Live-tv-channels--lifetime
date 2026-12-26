package com.livetv.tamilnews.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.livetv.tamilnews.model.PlaybackStatus
import com.livetv.tamilnews.model.SourceType
import com.livetv.tamilnews.player.HlsVideoPlayer
import com.livetv.tamilnews.player.YouTubeLivePlayer
import com.livetv.tamilnews.ui.components.ChannelBannerOverlay
import com.livetv.tamilnews.ui.components.ChannelGuideOverlay
import com.livetv.tamilnews.ui.components.ControlBarOverlay
import com.livetv.tamilnews.ui.components.ExitToastOverlay
import com.livetv.tamilnews.ui.components.GestureOverlay
import com.livetv.tamilnews.ui.components.HudFeedbackPill
import com.livetv.tamilnews.ui.components.NumericEntryOverlay
import com.livetv.tamilnews.ui.components.PlaybackStateOverlay
import com.livetv.tamilnews.ui.components.SettingsDialogOverlay
import com.livetv.tamilnews.viewmodel.LiveTvViewModel

@Composable
fun LiveTvApp(
    viewModel: LiveTvViewModel,
    isTvDevice: Boolean,
    supportsPip: Boolean,
    onEnterPip: () -> Unit,
    onOpenYouTube: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current
    val playPauseFocusRequester = remember { FocusRequester() }
    val activeChannel = state.activeChannel

    // Announce important state changes for TalkBack / screen-reader accessibility
    LaunchedEffect(state.accessibilityAnnouncement) {
        if (state.accessibilityAnnouncement.isNotBlank()) {
            @Suppress("DEPRECATION")
            view.announceForAccessibility(state.accessibilityAnnouncement)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. Live Video Layer (YouTube IFrame API or Native Media3 HLS)
        if (activeChannel != null) {
            when (activeChannel.sourceType) {
                SourceType.HLS -> {
                    HlsVideoPlayer(
                        streamUrl = activeChannel.streamUrl,
                        isPlaying = state.isPlaying,
                        isMuted = state.isMuted,
                        aspectMode = state.aspectMode,
                        reloadToken = state.reloadToken,
                        onStatusChanged = viewModel::onPlaybackStatusChanged,
                        onStreamEnded = viewModel::onStreamEnded,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                SourceType.YOUTUBE -> {
                    if (activeChannel.youtubeChannelId.isNotBlank()) {
                        YouTubeLivePlayer(
                            channelId = activeChannel.youtubeChannelId,
                            isPlaying = state.isPlaying,
                            isMuted = state.isMuted,
                            aspectMode = state.aspectMode,
                            reloadToken = state.reloadToken,
                            onStatusChanged = viewModel::onPlaybackStatusChanged,
                            onStreamEnded = viewModel::onStreamEnded,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LaunchedEffect(activeChannel.id) {
                            viewModel.onPlaybackStatusChanged(
                                PlaybackStatus.Error(
                                    code = "NO_CHANNEL_ID",
                                    title = "Open on YouTube",
                                    message = "This channel only has a @handle link. Open it directly on YouTube.",
                                    isEmbedRestricted = true
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. Touch Gesture Layer (Phone & Tablet) — sits cleanly under interactive controls
        if (!state.isInPipMode && !state.showGuide && !state.showSettings) {
            GestureOverlay(
                gesturesEnabled = !isTvDevice && state.settings.enableTouchGestures,
                onSingleTap = { viewModel.toggleControlsOverlay() },
                onDoubleTap = { viewModel.togglePlayPause() },
                onNextChannel = { viewModel.nextChannel() },
                onPreviousChannel = { viewModel.previousChannel() },
                onHudFeedback = { icon, label, progress ->
                    viewModel.showHud(icon, label, progress)
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // 3. Playback Status / Buffering / Reconnecting / Embed-Blocked Recovery Overlay
        if (!state.isInPipMode) {
            PlaybackStateOverlay(
                status = state.playbackStatus,
                channel = activeChannel,
                highContrastFocus = state.settings.highContrastFocus,
                reduceMotion = state.settings.reduceMotion,
                onRetry = { viewModel.reloadCurrentChannel() },
                onOpenYouTube = {
                    activeChannel?.youtubeLiveUrl?.let(onOpenYouTube)
                },
                onNextChannel = { viewModel.nextChannel() }
            )
        }

        // 4. Top-Left TV Channel Banner
        if (!state.isInPipMode && !state.showGuide && !state.showSettings) {
            ChannelBannerOverlay(
                visible = state.showChannelBanner,
                channel = activeChannel,
                isPlaying = state.isPlaying,
                isBuffering = state.playbackStatus is PlaybackStatus.Buffering,
                isTvLayout = isTvDevice,
                modifier = Modifier.align(Alignment.TopStart)
            )
        }

        // 5. Top-Right Remote Numeric Entry Pill (e.g. pressing 1, 6 on TV remote)
        if (!state.isInPipMode) {
            val matchedName = state.numericBuffer.toIntOrNull()?.let { num ->
                state.channels.firstOrNull { it.number == num }?.name
            }
            NumericEntryOverlay(
                digits = state.numericBuffer,
                matchedChannelName = matchedName,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(if (isTvDevice) 36.dp else 16.dp)
            )
        }

        // 6. Center HUD Feedback Pill (Brightness / Volume / Play / Pause / Mute)
        if (!state.isInPipMode) {
            HudFeedbackPill(
                feedback = state.hudFeedback,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 7. Bottom Playback & Remote Control Bar
        if (!state.isInPipMode && !state.showGuide && !state.showSettings) {
            ControlBarOverlay(
                visible = state.showControls,
                channel = activeChannel,
                isPlaying = state.isPlaying,
                isMuted = state.isMuted,
                isFavorite = activeChannel?.id?.let { it in state.favoriteIds } == true,
                aspectMode = state.aspectMode,
                playbackStatus = state.playbackStatus,
                isTvLayout = isTvDevice,
                supportsPip = supportsPip && !isTvDevice,
                highContrastFocus = state.settings.highContrastFocus,
                reduceMotion = state.settings.reduceMotion,
                playPauseFocusRequester = playPauseFocusRequester,
                requestInitialFocus = isTvDevice && state.showControls && !state.showGuide && !state.showSettings,
                onInteraction = { viewModel.notifyUserInteraction() },
                onTogglePlayPause = { viewModel.togglePlayPause() },
                onPreviousChannel = { viewModel.previousChannel() },
                onNextChannel = { viewModel.nextChannel() },
                onToggleMute = { viewModel.toggleMute() },
                onReload = { viewModel.reloadCurrentChannel() },
                onToggleFavorite = { viewModel.toggleFavorite() },
                onOpenGuide = { viewModel.setGuideVisible(true) },
                onToggleAspect = { viewModel.toggleAspectMode() },
                onEnterPip = onEnterPip,
                onOpenYouTube = { activeChannel?.youtubeLiveUrl?.let(onOpenYouTube) },
                onOpenSettings = { viewModel.setSettingsVisible(true) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // 8. Slide-Over Live TV Channel Guide
        if (!state.isInPipMode) {
            ChannelGuideOverlay(
                visible = state.showGuide,
                channels = state.filteredChannels,
                activeChannelId = activeChannel?.id,
                favoriteIds = state.favoriteIds,
                activeFilter = state.activeFilter,
                searchQuery = state.searchQuery,
                isTvLayout = isTvDevice,
                highContrastFocus = state.settings.highContrastFocus,
                reduceMotion = state.settings.reduceMotion,
                onSelectChannel = { viewModel.selectChannel(it) },
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onFilterSelected = { viewModel.setFilter(it) },
                onSearchChanged = { viewModel.setSearchQuery(it) },
                onClose = { viewModel.setGuideVisible(false) }
            )
        }

        // 9. Settings & Future GitHub Playlist Importer Modal
        if (!state.isInPipMode) {
            SettingsDialogOverlay(
                visible = state.showSettings,
                settings = state.settings,
                isImporting = state.isImportingPlaylist,
                playlistMessage = state.playlistMessage,
                isTvLayout = isTvDevice,
                onUpdateSettings = { viewModel.updateSettings(it) },
                onImportPlaylist = { viewModel.importRemotePlaylist(it) },
                onClearPlaylist = { viewModel.clearRemotePlaylist() },
                onClose = { viewModel.setSettingsVisible(false) }
            )
        }

        // 10. Double-back Exit Guard Toast
        ExitToastOverlay(
            visible = state.exitWarningVisible,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
        )
    }
}

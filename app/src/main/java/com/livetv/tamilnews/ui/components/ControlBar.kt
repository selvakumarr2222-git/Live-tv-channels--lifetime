package com.livetv.tamilnews.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livetv.tamilnews.model.AspectMode
import com.livetv.tamilnews.model.Channel
import com.livetv.tamilnews.model.PlaybackStatus
import com.livetv.tamilnews.ui.theme.TvColors
import com.livetv.tamilnews.ui.theme.tvFocusRing

@Composable
fun ControlBarOverlay(
    visible: Boolean,
    channel: Channel?,
    isPlaying: Boolean,
    isMuted: Boolean,
    isFavorite: Boolean,
    aspectMode: AspectMode,
    playbackStatus: PlaybackStatus,
    isTvLayout: Boolean,
    supportsPip: Boolean,
    highContrastFocus: Boolean,
    reduceMotion: Boolean,
    playPauseFocusRequester: FocusRequester,
    requestInitialFocus: Boolean,
    onInteraction: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPreviousChannel: () -> Unit,
    onNextChannel: () -> Unit,
    onToggleMute: () -> Unit,
    onReload: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenGuide: () -> Unit,
    onToggleAspect: () -> Unit,
    onEnterPip: () -> Unit,
    onOpenYouTube: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(visible, requestInitialFocus) {
        if (visible && requestInitialFocus) {
            runCatching { playPauseFocusRequester.requestFocus() }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.72f),
                            Color.Black.copy(alpha = 0.94f)
                        )
                    )
                )
                .padding(
                    horizontal = if (isTvLayout) 36.dp else 16.dp,
                    vertical = if (isTvLayout) 28.dp else 16.dp
                )
        ) {
            if (channel != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChannelLogoBadge(channel = channel, size = if (isTvLayout) 48.dp else 40.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "CH ${channel.number} • ${channel.name}",
                                color = TvColors.TextPrimary,
                                fontSize = if (isTvLayout) 20.sp else 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            LiveBadge(
                                isPlaying = isPlaying,
                                isBuffering = playbackStatus is PlaybackStatus.Buffering
                            )
                        }
                        Text(
                            text = if (isTvLayout) {
                                "${channel.language} • ${channel.description}  |  ↑↓ Channels  •  0-9 Jump  •  OK Play/Pause"
                            } else {
                                "${channel.language} • Swipe L/R channel • Up/Down left=bright right=vol"
                            },
                            color = TvColors.TextSecondary,
                            fontSize = if (isTvLayout) 13.sp else 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isTvLayout) 12.dp else 8.dp)
            ) {
                ControlButton(
                    icon = Icons.Rounded.SkipPrevious,
                    label = "Prev",
                    accessibilityLabel = "Previous channel",
                    isTvLayout = isTvLayout,
                    highContrast = highContrastFocus,
                    reduceMotion = reduceMotion,
                    onClick = {
                        onInteraction()
                        onPreviousChannel()
                    }
                )
                ControlButton(
                    icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    label = if (isPlaying) "Pause" else "Play",
                    accessibilityLabel = if (isPlaying) "Pause live stream" else "Play live stream",
                    stateText = if (isPlaying) "Playing" else "Paused",
                    isPrimary = true,
                    isTvLayout = isTvLayout,
                    highContrast = highContrastFocus,
                    reduceMotion = reduceMotion,
                    modifier = Modifier.focusRequester(playPauseFocusRequester),
                    onClick = {
                        onInteraction()
                        onTogglePlayPause()
                    }
                )
                ControlButton(
                    icon = Icons.Rounded.SkipNext,
                    label = "Next",
                    accessibilityLabel = "Next channel",
                    isTvLayout = isTvLayout,
                    highContrast = highContrastFocus,
                    reduceMotion = reduceMotion,
                    onClick = {
                        onInteraction()
                        onNextChannel()
                    }
                )
                ControlButton(
                    icon = Icons.Rounded.GridView,
                    label = "Channels",
                    accessibilityLabel = "Open channel guide",
                    isTvLayout = isTvLayout,
                    highContrast = highContrastFocus,
                    reduceMotion = reduceMotion,
                    onClick = {
                        onInteraction()
                        onOpenGuide()
                    }
                )
                ControlButton(
                    icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    label = if (isMuted) "Unmute" else "Mute",
                    accessibilityLabel = if (isMuted) "Unmute audio" else "Mute audio",
                    stateText = if (isMuted) "Muted" else "Unmuted",
                    isTvLayout = isTvLayout,
                    highContrast = highContrastFocus,
                    reduceMotion = reduceMotion,
                    onClick = {
                        onInteraction()
                        onToggleMute()
                    }
                )
                ControlButton(
                    icon = Icons.Rounded.Refresh,
                    label = "Reload",
                    accessibilityLabel = "Reload current live stream",
                    isTvLayout = isTvLayout,
                    highContrast = highContrastFocus,
                    reduceMotion = reduceMotion,
                    onClick = {
                        onInteraction()
                        onReload()
                    }
                )
                ControlButton(
                    icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    label = if (isFavorite) "Saved" else "Fav",
                    accessibilityLabel = if (isFavorite) "Remove from favorites" else "Add to favorites",
                    stateText = if (isFavorite) "Favorite" else "Not favorite",
                    tint = if (isFavorite) TvColors.FavoriteGold else TvColors.TextPrimary,
                    isTvLayout = isTvLayout,
                    highContrast = highContrastFocus,
                    reduceMotion = reduceMotion,
                    onClick = {
                        onInteraction()
                        onToggleFavorite()
                    }
                )
                ControlButton(
                    icon = Icons.Rounded.AspectRatio,
                    label = aspectMode.label,
                    accessibilityLabel = "Toggle video zoom mode, currently ${aspectMode.label}",
                    isTvLayout = isTvLayout,
                    highContrast = highContrastFocus,
                    reduceMotion = reduceMotion,
                    onClick = {
                        onInteraction()
                        onToggleAspect()
                    }
                )
                if (supportsPip) {
                    ControlButton(
                        icon = Icons.Rounded.PictureInPictureAlt,
                        label = "PiP",
                        accessibilityLabel = "Enter picture in picture mode",
                        isTvLayout = isTvLayout,
                        highContrast = highContrastFocus,
                        reduceMotion = reduceMotion,
                        onClick = {
                            onInteraction()
                            onEnterPip()
                        }
                    )
                }
                if (channel != null &&
                    (channel.youtubeChannelId.isNotBlank() || channel.youtubeHandle.isNotBlank())
                ) {
                    ControlButton(
                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                        label = "YouTube",
                        accessibilityLabel = "Open channel directly on YouTube",
                        isTvLayout = isTvLayout,
                        highContrast = highContrastFocus,
                        reduceMotion = reduceMotion,
                        onClick = {
                            onInteraction()
                            onOpenYouTube()
                        }
                    )
                }
                ControlButton(
                    icon = Icons.Rounded.Settings,
                    label = "Settings",
                    accessibilityLabel = "Open settings and playlist import",
                    isTvLayout = isTvLayout,
                    highContrast = highContrastFocus,
                    reduceMotion = reduceMotion,
                    onClick = {
                        onInteraction()
                        onOpenSettings()
                    }
                )
            }
        }
    }
}

@Composable
private fun ControlButton(
    icon: ImageVector,
    label: String,
    accessibilityLabel: String,
    stateText: String? = null,
    isPrimary: Boolean = false,
    isTvLayout: Boolean,
    highContrast: Boolean,
    reduceMotion: Boolean,
    tint: Color = TvColors.TextPrimary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    val bgColor = when {
        isPrimary && focused -> Color.White
        isPrimary -> TvColors.FocusCyan
        focused -> TvColors.SurfaceElevated
        else -> Color.White.copy(alpha = 0.12f)
    }
    val contentTint = when {
        isPrimary -> TvColors.Obsidian
        focused -> TvColors.FocusCyan
        else -> tint
    }

    Row(
        modifier = modifier
            .tvFocusRing(
                isFocused = focused,
                highContrast = highContrast,
                reduceMotion = reduceMotion,
                shape = shape
            )
            .clip(shape)
            .background(bgColor)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (isTvLayout) 16.dp else 13.dp,
                vertical = if (isTvLayout) 12.dp else 11.dp
            )
            .semantics {
                role = Role.Button
                contentDescription = accessibilityLabel
                if (stateText != null) stateDescription = stateText
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentTint,
            modifier = Modifier.size(if (isTvLayout) 22.dp else 20.dp)
        )
        Text(
            text = label,
            color = if (isPrimary) TvColors.Obsidian else TvColors.TextPrimary,
            fontSize = if (isTvLayout) 14.sp else 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

package com.livetv.tamilnews.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livetv.tamilnews.model.Channel
import com.livetv.tamilnews.model.HudFeedback
import com.livetv.tamilnews.model.PlaybackStatus
import com.livetv.tamilnews.model.SourceType
import com.livetv.tamilnews.ui.theme.TvColors
import com.livetv.tamilnews.ui.theme.tvFocusRing

@Composable
fun ChannelLogoBadge(
    channel: Channel,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val accent = Color(channel.accentColorHex)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(accent.copy(alpha = 0.92f), accent.copy(alpha = 0.55f))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = channel.shortName,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (size >= 52.dp) 16.sp else 13.sp,
            letterSpacing = 0.5.sp,
            maxLines = 1
        )
    }
}

@Composable
fun LiveBadge(
    isPlaying: Boolean,
    isBuffering: Boolean,
    modifier: Modifier = Modifier
) {
    val (bg, dot, label) = when {
        isBuffering -> Triple(Color(0xFF332900), Color(0xFFFFCA28), "LOADING")
        isPlaying -> Triple(TvColors.LiveRed.copy(alpha = 0.22f), TvColors.LiveRed, "LIVE")
        else -> Triple(Color(0x33FFFFFF), TvColors.TextSecondary, "PAUSED")
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, dot.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dot)
        )
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
fun ChannelBannerOverlay(
    visible: Boolean,
    channel: Channel?,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isTvLayout: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible && channel != null,
        enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 2 }),
        modifier = modifier
    ) {
        if (channel == null) return@AnimatedVisibility
        Row(
            modifier = Modifier
                .padding(horizontal = if (isTvLayout) 36.dp else 16.dp, vertical = if (isTvLayout) 28.dp else 14.dp)
                .widthIn(max = if (isTvLayout) 540.dp else 360.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(TvColors.SurfaceTranslucent)
                .border(1.dp, TvColors.BorderSubtle, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = "Now tuned to channel ${channel.number}, ${channel.name}, ${channel.language}"
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ChannelLogoBadge(channel = channel, size = if (isTvLayout) 54.dp else 44.dp)
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "CH ${channel.number}",
                        color = TvColors.FocusCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isTvLayout) 14.sp else 12.sp,
                        letterSpacing = 0.8.sp
                    )
                    LiveBadge(isPlaying = isPlaying, isBuffering = isBuffering)
                    Text(
                        text = if (channel.sourceType == SourceType.HLS) "HLS" else "YT",
                        color = TvColors.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = channel.name,
                    color = TvColors.TextPrimary,
                    fontSize = if (isTvLayout) 22.sp else 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${channel.language} • ${channel.category}",
                    color = TvColors.TextSecondary,
                    fontSize = if (isTvLayout) 13.sp else 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun NumericEntryOverlay(
    digits: String,
    matchedChannelName: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = digits.isNotEmpty(),
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(TvColors.SurfaceTranslucent)
                .border(2.dp, TvColors.FocusCyan, RoundedCornerShape(16.dp))
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Assertive
                    contentDescription = "Channel number $digits ${matchedChannelName ?: ""}"
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "CH $digits",
                color = TvColors.FocusCyan,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
            if (matchedChannelName != null) {
                Text(
                    text = matchedChannelName,
                    color = TvColors.TextPrimary,
                    fontSize = 14.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun HudFeedbackPill(
    feedback: HudFeedback?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = feedback != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (feedback == null) return@AnimatedVisibility
        val icon: ImageVector = when (feedback.icon) {
            "PLAY" -> Icons.Rounded.PlayArrow
            "PAUSE" -> Icons.Rounded.Pause
            "MUTE" -> Icons.AutoMirrored.Rounded.VolumeOff
            "VOL" -> Icons.AutoMirrored.Rounded.VolumeUp
            "BRIGHT" -> Icons.Rounded.Brightness6
            "FAV" -> Icons.Rounded.Favorite
            "FIT" -> Icons.Rounded.FitScreen
            "SYNC" -> Icons.Rounded.Refresh
            else -> Icons.Rounded.Tv
        }
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(TvColors.SurfaceTranslucent)
                .border(1.dp, TvColors.BorderSubtle, RoundedCornerShape(16.dp))
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(min = 160.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = feedback.label
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TvColors.FocusCyan,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = feedback.label,
                    color = TvColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (feedback.progress != null) {
                LinearProgressIndicator(
                    progress = { feedback.progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = TvColors.FocusCyan,
                    trackColor = Color.White.copy(alpha = 0.18f)
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun PlaybackStateOverlay(
    status: PlaybackStatus,
    channel: Channel?,
    highContrastFocus: Boolean,
    reduceMotion: Boolean,
    onRetry: () -> Unit,
    onOpenYouTube: () -> Unit,
    onNextChannel: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (status) {
        PlaybackStatus.Buffering -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(TvColors.SurfaceTranslucent)
                        .padding(horizontal = 28.dp, vertical = 20.dp)
                        .semantics { contentDescription = "Loading ${channel?.name ?: "live stream"}" },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        color = TvColors.FocusCyan,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "Tuning ${channel?.name ?: "Live TV"}…",
                        color = TvColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        is PlaybackStatus.Reconnecting -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(TvColors.Surface)
                        .border(1.dp, TvColors.FocusCyan.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .padding(28.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        color = TvColors.FocusCyan,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = status.reason,
                        color = TvColors.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Retrying in ${status.secondsRemaining}s…",
                        color = TvColors.TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        }

        is PlaybackStatus.Error -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.82f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .widthIn(max = 500.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(TvColors.Surface)
                        .border(1.dp, TvColors.LiveRed.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                        .padding(28.dp)
                        .semantics {
                            liveRegion = LiveRegionMode.Assertive
                            contentDescription = "${status.title}. ${status.message}"
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = TvColors.LiveRed,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = status.title,
                        color = TvColors.TextPrimary,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = status.message,
                        color = TvColors.TextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RecoveryActionButton(
                            label = "Retry",
                            icon = Icons.Rounded.Refresh,
                            primary = !status.isEmbedRestricted,
                            highContrast = highContrastFocus,
                            reduceMotion = reduceMotion,
                            onClick = onRetry
                        )
                        if (channel != null &&
                            (channel.youtubeChannelId.isNotBlank() || channel.youtubeHandle.isNotBlank())
                        ) {
                            RecoveryActionButton(
                                label = "YouTube",
                                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                primary = status.isEmbedRestricted,
                                highContrast = highContrastFocus,
                                reduceMotion = reduceMotion,
                                onClick = onOpenYouTube
                            )
                        }
                        RecoveryActionButton(
                            label = "Next Ch",
                            icon = Icons.Rounded.SkipNext,
                            primary = false,
                            highContrast = highContrastFocus,
                            reduceMotion = reduceMotion,
                            onClick = onNextChannel
                        )
                    }
                }
            }
        }

        else -> Unit
    }
}

@Composable
private fun RecoveryActionButton(
    label: String,
    icon: ImageVector,
    primary: Boolean,
    highContrast: Boolean,
    reduceMotion: Boolean,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val bg = when {
        primary -> TvColors.FocusCyan
        focused -> TvColors.SurfaceElevated
        else -> Color.White.copy(alpha = 0.1f)
    }
    val fg = if (primary) TvColors.Obsidian else TvColors.TextPrimary
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .tvFocusRing(
                isFocused = focused,
                highContrast = highContrast,
                reduceMotion = reduceMotion,
                shape = RoundedCornerShape(12.dp)
            )
            .background(bg)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics {
                role = Role.Button
                contentDescription = label
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
        Text(
            text = label,
            color = fg,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun ExitToastOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(TvColors.SurfaceTranslucent)
                .border(1.dp, TvColors.BorderSubtle, RoundedCornerShape(24.dp))
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Press Back again to exit",
                color = TvColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

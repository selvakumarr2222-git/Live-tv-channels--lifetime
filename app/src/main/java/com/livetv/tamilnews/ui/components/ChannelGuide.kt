package com.livetv.tamilnews.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livetv.tamilnews.model.Channel
import com.livetv.tamilnews.model.ChannelFilter
import com.livetv.tamilnews.model.SourceType
import com.livetv.tamilnews.ui.theme.TvColors
import com.livetv.tamilnews.ui.theme.tvFocusRing

@Composable
fun ChannelGuideOverlay(
    visible: Boolean,
    channels: List<Channel>,
    activeChannelId: String?,
    favoriteIds: Set<String>,
    activeFilter: ChannelFilter,
    searchQuery: String,
    isTvLayout: Boolean,
    highContrastFocus: Boolean,
    reduceMotion: Boolean,
    onSelectChannel: (Channel) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onFilterSelected: (ChannelFilter) -> Unit,
    onSearchChanged: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeItemFocusRequester = remember { FocusRequester() }

    LaunchedEffect(visible) {
        if (visible) {
            runCatching { activeItemFocusRequester.requestFocus() }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInHorizontally(initialOffsetX = { -it }),
        exit = fadeOut() + slideOutHorizontally(targetOffsetX = { -it }),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(onClick = onClose)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(if (isTvLayout) 460.dp else 340.dp)
                    .background(TvColors.SurfaceTranslucent)
                    .border(
                        width = 1.dp,
                        color = TvColors.BorderSubtle
                    )
                    .clickable(enabled = false) {}
                    .padding(
                        horizontal = if (isTvLayout) 24.dp else 16.dp,
                        vertical = if (isTvLayout) 24.dp else 16.dp
                    )
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Live TV Guide",
                            color = TvColors.TextPrimary,
                            fontSize = if (isTvLayout) 24.sp else 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${channels.size} channels ready",
                            color = TvColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    GuideIconButton(
                        icon = Icons.Rounded.Close,
                        description = "Close channel guide",
                        highContrast = highContrastFocus,
                        reduceMotion = reduceMotion,
                        onClick = onClose
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Filter tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChannelFilter.entries.forEach { filter ->
                        FilterTabChip(
                            label = filter.label,
                            isSelected = filter == activeFilter,
                            highContrast = highContrastFocus,
                            reduceMotion = reduceMotion,
                            onClick = { onFilterSelected(filter) }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Search field (accessible on phone/tablet and TV keyboards)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Search channels by name or number" },
                    placeholder = {
                        Text("Search channel or number…", color = TvColors.TextMuted, fontSize = 13.sp)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = TvColors.TextSecondary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (highContrastFocus) TvColors.FocusHighContrast else TvColors.FocusCyan,
                        unfocusedBorderColor = TvColors.BorderSubtle,
                        focusedTextColor = TvColors.TextPrimary,
                        unfocusedTextColor = TvColors.TextPrimary,
                        focusedContainerColor = TvColors.Surface,
                        unfocusedContainerColor = TvColors.Surface
                    )
                )

                Spacer(Modifier.height(12.dp))

                if (channels.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (activeFilter) {
                                ChannelFilter.FAVORITES -> "No favorites saved yet.\nTap ★ / Fav while watching."
                                ChannelFilter.CUSTOM -> "No GitHub playlist imported yet.\nAdd one inside Settings."
                                else -> "No matching channels."
                            },
                            color = TvColors.TextSecondary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(
                            items = channels,
                            key = { _, ch -> ch.id }
                        ) { index, channel ->
                            val isActive = channel.id == activeChannelId
                            val shouldAttachFocus = isActive || (activeChannelId == null && index == 0)
                            ChannelRowItem(
                                channel = channel,
                                isActive = isActive,
                                isFavorite = channel.id in favoriteIds,
                                isTvLayout = isTvLayout,
                                highContrast = highContrastFocus,
                                reduceMotion = reduceMotion,
                                modifier = if (shouldAttachFocus) {
                                    Modifier.focusRequester(activeItemFocusRequester)
                                } else {
                                    Modifier
                                },
                                onClick = { onSelectChannel(channel) },
                                onToggleFavorite = { onToggleFavorite(channel.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterTabChip(
    label: String,
    isSelected: Boolean,
    highContrast: Boolean,
    reduceMotion: Boolean,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(20.dp)
    val bg = when {
        isSelected -> TvColors.FocusCyan
        focused -> TvColors.SurfaceElevated
        else -> Color.White.copy(alpha = 0.08f)
    }
    val textColor = if (isSelected) TvColors.Obsidian else TvColors.TextPrimary

    Box(
        modifier = Modifier
            .tvFocusRing(
                isFocused = focused,
                highContrast = highContrast,
                reduceMotion = reduceMotion,
                shape = shape
            )
            .clip(shape)
            .background(bg)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
            .semantics {
                role = Role.Tab
                selected = isSelected
                contentDescription = "$label filter"
            }
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun ChannelRowItem(
    channel: Channel,
    isActive: Boolean,
    isFavorite: Boolean,
    isTvLayout: Boolean,
    highContrast: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    val bg = when {
        isActive && focused -> TvColors.SurfaceElevated
        isActive -> TvColors.FocusCyan.copy(alpha = 0.16f)
        focused -> TvColors.SurfaceElevated
        else -> TvColors.Surface.copy(alpha = 0.85f)
    }
    val borderColor = if (isActive) TvColors.FocusCyan.copy(alpha = 0.65f) else TvColors.BorderSubtle

    Row(
        modifier = modifier
            .fillMaxWidth()
            .tvFocusRing(
                isFocused = focused,
                highContrast = highContrast,
                reduceMotion = reduceMotion,
                shape = shape,
                unfocusedBorder = borderColor
            )
            .clip(shape)
            .background(bg)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = if (isTvLayout) 12.dp else 10.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                selected = isActive
                contentDescription = "Channel ${channel.number}, ${channel.name}, ${channel.language}, " +
                    "${channel.category}${if (isActive) ", currently playing" else ""}${if (isFavorite) ", favorite" else ""}"
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = channel.number.toString().padStart(2, '0'),
            color = if (isActive) TvColors.FocusCyan else TvColors.TextMuted,
            fontSize = if (isTvLayout) 15.sp else 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(26.dp)
        )
        ChannelLogoBadge(channel = channel, size = if (isTvLayout) 44.dp else 38.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = channel.name,
                color = TvColors.TextPrimary,
                fontSize = if (isTvLayout) 16.sp else 14.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${channel.language} • ${channel.category}",
                    color = TvColors.TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (channel.sourceType == SourceType.HLS) {
                                TvColors.LiveGreen.copy(alpha = 0.2f)
                            } else {
                                Color.White.copy(alpha = 0.1f)
                            }
                        )
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (channel.sourceType == SourceType.HLS) "HLS" else "YT",
                        color = if (channel.sourceType == SourceType.HLS) TvColors.LiveGreen else TvColors.TextSecondary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onToggleFavorite)
                .semantics {
                    role = Role.Button
                    contentDescription = if (isFavorite) {
                        "Remove ${channel.name} from favorites"
                    } else {
                        "Add ${channel.name} to favorites"
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = null,
                tint = if (isFavorite) TvColors.FavoriteGold else TvColors.TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun GuideIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    highContrast: Boolean,
    reduceMotion: Boolean,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .tvFocusRing(
                isFocused = focused,
                highContrast = highContrast,
                reduceMotion = reduceMotion,
                shape = shape
            )
            .clip(shape)
            .background(if (focused) TvColors.SurfaceElevated else Color.White.copy(alpha = 0.08f))
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = description
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = TvColors.TextPrimary)
    }
}

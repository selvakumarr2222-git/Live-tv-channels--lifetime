package com.livetv.tamilnews.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livetv.tamilnews.model.AppSettings
import com.livetv.tamilnews.ui.theme.TvColors
import com.livetv.tamilnews.ui.theme.tvFocusRing

@Composable
fun SettingsDialogOverlay(
    visible: Boolean,
    settings: AppSettings,
    isImporting: Boolean,
    playlistMessage: String?,
    isTvLayout: Boolean,
    onUpdateSettings: (AppSettings) -> Unit,
    onImportPlaylist: (String) -> Unit,
    onClearPlaylist: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var urlInput by remember(settings.remotePlaylistUrl, visible) {
        mutableStateOf(settings.remotePlaylistUrl)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(if (isTvLayout) 32.dp else 16.dp)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(TvColors.Surface)
                    .border(1.dp, TvColors.BorderSubtle, RoundedCornerShape(22.dp))
                    .clickable(enabled = false) {}
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Settings & Accessibility",
                        color = TvColors.TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    SettingsActionButton(
                        label = "Close",
                        icon = Icons.Rounded.Close,
                        primary = false,
                        highContrast = settings.highContrastFocus,
                        reduceMotion = settings.reduceMotion,
                        onClick = onClose
                    )
                }

                // GitHub Playlist Integration section (ready for future integration)
                SectionCard(title = "GitHub Free Channels (M3U / JSON)") {
                    Text(
                        text = "Paste a raw GitHub M3U or JSON playlist URL to append free live HLS or YouTube channels.",
                        color = TvColors.TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                "https://raw.githubusercontent.com/.../channels.json",
                                color = TvColors.TextMuted,
                                fontSize = 12.sp
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (settings.highContrastFocus) TvColors.FocusHighContrast else TvColors.FocusCyan,
                            unfocusedBorderColor = TvColors.BorderSubtle,
                            focusedTextColor = TvColors.TextPrimary,
                            unfocusedTextColor = TvColors.TextPrimary
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsActionButton(
                            label = if (isImporting) "Syncing…" else "Sync Playlist",
                            icon = if (isImporting) null else Icons.Rounded.CloudDownload,
                            loading = isImporting,
                            primary = true,
                            highContrast = settings.highContrastFocus,
                            reduceMotion = settings.reduceMotion,
                            onClick = { if (!isImporting) onImportPlaylist(urlInput) }
                        )
                        if (settings.remotePlaylistUrl.isNotBlank()) {
                            SettingsActionButton(
                                label = "Clear",
                                icon = Icons.Rounded.DeleteOutline,
                                primary = false,
                                highContrast = settings.highContrastFocus,
                                reduceMotion = settings.reduceMotion,
                                onClick = {
                                    urlInput = ""
                                    onClearPlaylist()
                                }
                            )
                        }
                    }
                    if (!playlistMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = playlistMessage,
                            color = TvColors.FocusCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Accessibility & Controls section
                SectionCard(title = "Accessibility & Controls") {
                    SettingToggleRow(
                        title = "High-contrast TV focus ring",
                        subtitle = "Bright yellow extra-thick border for remote navigation",
                        checked = settings.highContrastFocus,
                        highContrast = settings.highContrastFocus,
                        reduceMotion = settings.reduceMotion,
                        onCheckedChange = { onUpdateSettings(settings.copy(highContrastFocus = it)) }
                    )
                    SettingToggleRow(
                        title = "Reduce motion",
                        subtitle = "Disables zoom animations on D-pad focus changes",
                        checked = settings.reduceMotion,
                        highContrast = settings.highContrastFocus,
                        reduceMotion = settings.reduceMotion,
                        onCheckedChange = { onUpdateSettings(settings.copy(reduceMotion = it)) }
                    )
                    SettingToggleRow(
                        title = "Phone & tablet touch gestures",
                        subtitle = "Double-tap play/pause, swipe brightness, volume & channels",
                        checked = settings.enableTouchGestures,
                        highContrast = settings.highContrastFocus,
                        reduceMotion = settings.reduceMotion,
                        onCheckedChange = { onUpdateSettings(settings.copy(enableTouchGestures = it)) }
                    )
                    SettingToggleRow(
                        title = "Auto-reconnect on stream restart",
                        subtitle = "Automatically refreshes live feeds after broadcaster restarts",
                        checked = settings.autoReconnectOnEnd,
                        highContrast = settings.highContrastFocus,
                        reduceMotion = settings.reduceMotion,
                        onCheckedChange = { onUpdateSettings(settings.copy(autoReconnectOnEnd = it)) }
                    )
                }

                // Remote & Gesture Reference
                SectionCard(title = "TV Remote & Gesture Guide") {
                    val items = listOf(
                        "CH↑ / CH↓ or ↑ / ↓" to "Next / Previous channel (when overlay hidden)",
                        "OK / Enter / Space" to "Show controls or Play/Pause focused button",
                        "0 – 9 keys" to "Direct channel number jump (e.g., 16 → WION)",
                        "Menu / Guide / Info" to "Open channel list & filters",
                        "Phone Left / Right swipe" to "Adjust brightness (left) or volume (right)",
                        "Phone Horizontal swipe" to "Surf to previous / next channel"
                    )
                    items.forEach { (key, desc) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = key,
                                color = TvColors.FocusCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(0.45f)
                            )
                            Text(
                                text = desc,
                                color = TvColors.TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(0.55f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(TvColors.SurfaceElevated.copy(alpha = 0.65f))
            .border(1.dp, TvColors.BorderSubtle, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            color = TvColors.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    highContrast: Boolean,
    reduceMotion: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tvFocusRing(
                isFocused = focused,
                highContrast = highContrast,
                reduceMotion = reduceMotion,
                shape = RoundedCornerShape(10.dp)
            )
            .clip(RoundedCornerShape(10.dp))
            .background(if (focused) Color.White.copy(alpha = 0.08f) else Color.Transparent)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Switch
                contentDescription = "$title. $subtitle"
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, color = TvColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = TvColors.TextSecondary, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TvColors.Obsidian,
                checkedTrackColor = TvColors.FocusCyan,
                uncheckedThumbColor = TvColors.TextSecondary,
                uncheckedTrackColor = Color.White.copy(alpha = 0.16f)
            )
        )
    }
}

@Composable
private fun SettingsActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    primary: Boolean,
    highContrast: Boolean,
    reduceMotion: Boolean,
    loading: Boolean = false,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val bg = when {
        primary -> TvColors.FocusCyan
        focused -> Color.White.copy(alpha = 0.2f)
        else -> Color.White.copy(alpha = 0.1f)
    }
    val fg = if (primary) TvColors.Obsidian else TvColors.TextPrimary
    Row(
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
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .semantics {
                role = Role.Button
                contentDescription = label
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = fg,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
        } else if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
        }
        Text(text = label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

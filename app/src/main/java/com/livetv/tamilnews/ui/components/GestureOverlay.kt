package com.livetv.tamilnews.ui.components

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.abs

private enum class GestureAxis { NONE, HORIZONTAL, VERTICAL_LEFT, VERTICAL_RIGHT }

/**
 * Full-screen touch gesture layer designed for Android phones and tablets:
 * - Single tap: toggle player controls
 * - Double tap: toggle play/pause
 * - Left vertical swipe: screen brightness
 * - Right vertical swipe: media volume
 * - Horizontal swipe left/right: next/previous channel
 */
@Composable
fun GestureOverlay(
    gesturesEnabled: Boolean,
    onSingleTap: () -> Unit,
    onDoubleTap: () -> Unit,
    onNextChannel: () -> Unit,
    onPreviousChannel: () -> Unit,
    onHudFeedback: (icon: String, label: String, progress: Float?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    val currentOnSingleTap by rememberUpdatedState(onSingleTap)
    val currentOnDoubleTap by rememberUpdatedState(onDoubleTap)
    val currentOnNext by rememberUpdatedState(onNextChannel)
    val currentOnPrev by rememberUpdatedState(onPreviousChannel)
    val currentOnHud by rememberUpdatedState(onHudFeedback)

    var axis by remember { mutableStateOf(GestureAxis.NONE) }
    var startOnLeft by remember { mutableStateOf(true) }
    var cumulativeX by remember { mutableFloatStateOf(0f) }
    var cumulativeY by remember { mutableFloatStateOf(0f) }
    var startBrightness by remember { mutableFloatStateOf(0.5f) }
    var startVolume by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics {
                contentDescription = "Live video player area. Tap to toggle controls, double tap to play or pause."
            }
            .pointerInput(gesturesEnabled) {
                detectTapGestures(
                    onTap = { currentOnSingleTap() },
                    onDoubleTap = {
                        if (gesturesEnabled) currentOnDoubleTap() else currentOnSingleTap()
                    }
                )
            }
            .then(
                if (gesturesEnabled) {
                    Modifier.pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                axis = GestureAxis.NONE
                                cumulativeX = 0f
                                cumulativeY = 0f
                                startOnLeft = offset.x < size.width / 2f
                                val currentBright = activity?.window?.attributes?.screenBrightness
                                    ?.takeIf { it in 0f..1f } ?: 0.5f
                                startBrightness = currentBright
                                val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                startVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) / maxVol.toFloat()
                            },
                            onDrag = { change, dragAmount ->
                                if (axis == GestureAxis.NONE) {
                                    cumulativeX += dragAmount.x
                                    cumulativeY += dragAmount.y
                                    if (abs(cumulativeX) > 22f || abs(cumulativeY) > 22f) {
                                        axis = if (abs(cumulativeX) > abs(cumulativeY)) {
                                            GestureAxis.HORIZONTAL
                                        } else if (startOnLeft) {
                                            GestureAxis.VERTICAL_LEFT
                                        } else {
                                            GestureAxis.VERTICAL_RIGHT
                                        }
                                    }
                                    return@detectDragGestures
                                }

                                change.consume()
                                when (axis) {
                                    GestureAxis.HORIZONTAL -> {
                                        cumulativeX += dragAmount.x
                                    }
                                    GestureAxis.VERTICAL_LEFT -> {
                                        cumulativeY += dragAmount.y
                                        val delta = -cumulativeY / size.height.coerceAtLeast(1) * 1.4f
                                        val target = (startBrightness + delta).coerceIn(0.05f, 1.0f)
                                        activity?.window?.let { window ->
                                            val lp = window.attributes
                                            lp.screenBrightness = target
                                            window.attributes = lp
                                        }
                                        val pct = (target * 100).toInt()
                                        currentOnHud("BRIGHT", "Brightness $pct%", target)
                                    }
                                    GestureAxis.VERTICAL_RIGHT -> {
                                        cumulativeY += dragAmount.y
                                        val delta = -cumulativeY / size.height.coerceAtLeast(1) * 1.4f
                                        val targetRatio = (startVolume + delta).coerceIn(0f, 1f)
                                        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                        val targetVol = (targetRatio * maxVol).toInt().coerceIn(0, maxVol)
                                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                                        val pct = (targetVol * 100f / maxVol).toInt()
                                        currentOnHud("VOL", "Volume $pct%", targetVol / maxVol.toFloat())
                                    }
                                    GestureAxis.NONE -> Unit
                                }
                            },
                            onDragEnd = {
                                if (axis == GestureAxis.HORIZONTAL) {
                                    if (cumulativeX < -95f) {
                                        currentOnNext()
                                    } else if (cumulativeX > 95f) {
                                        currentOnPrev()
                                    }
                                }
                                axis = GestureAxis.NONE
                                cumulativeX = 0f
                                cumulativeY = 0f
                            },
                            onDragCancel = {
                                axis = GestureAxis.NONE
                                cumulativeX = 0f
                                cumulativeY = 0f
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
    )
}

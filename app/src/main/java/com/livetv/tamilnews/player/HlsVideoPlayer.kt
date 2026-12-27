package com.livetv.tamilnews.player

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.livetv.tamilnews.model.AspectMode
import com.livetv.tamilnews.model.PlaybackStatus

@OptIn(UnstableApi::class)
@Composable
fun HlsVideoPlayer(
    streamUrl: String,
    isPlaying: Boolean,
    isMuted: Boolean,
    aspectMode: AspectMode,
    reloadToken: Int,
    onStatusChanged: (PlaybackStatus) -> Unit,
    onStreamEnded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentOnStatusChanged by rememberUpdatedState(onStatusChanged)
    val currentOnStreamEnded by rememberUpdatedState(onStreamEnded)

    val exoPlayer = remember {
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("TamilNewsLiveTV/1.0 (Android)")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(15_000)

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                /* handleAudioFocus = */ true
            )
            .build()
            .apply {
                playWhenReady = true
            }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> currentOnStatusChanged(PlaybackStatus.Buffering)
                    Player.STATE_READY -> {
                        if (exoPlayer.isPlaying) {
                            currentOnStatusChanged(PlaybackStatus.Playing)
                        } else {
                            currentOnStatusChanged(PlaybackStatus.Paused)
                        }
                    }
                    Player.STATE_ENDED -> currentOnStreamEnded()
                    Player.STATE_IDLE -> Unit
                }
            }

            override fun onIsPlayingChanged(isNowPlaying: Boolean) {
                if (exoPlayer.playbackState == Player.STATE_READY) {
                    currentOnStatusChanged(
                        if (isNowPlaying) PlaybackStatus.Playing else PlaybackStatus.Paused
                    )
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                    exoPlayer.seekToDefaultPosition()
                    exoPlayer.prepare()
                    return
                }
                currentOnStatusChanged(
                    PlaybackStatus.Error(
                        code = error.errorCodeName,
                        title = "Stream Unavailable",
                        message = error.localizedMessage
                            ?: "Could not load this live stream. Check your connection or try another channel."
                    )
                )
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(streamUrl, reloadToken) {
        if (streamUrl.isBlank()) return@LaunchedEffect
        currentOnStatusChanged(PlaybackStatus.Buffering)
        val mediaItemBuilder = MediaItem.Builder().setUri(streamUrl)
        if (streamUrl.contains(".m3u8", ignoreCase = true)) {
            mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
        }
        exoPlayer.setMediaItem(mediaItemBuilder.build())
        exoPlayer.prepare()
        exoPlayer.playWhenReady = isPlaying
    }

    LaunchedEffect(isPlaying) {
        exoPlayer.playWhenReady = isPlaying
    }

    LaunchedEffect(isMuted) {
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false
                keepScreenOn = true
                isFocusable = false
                isFocusableInTouchMode = false
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        update = { playerView ->
            playerView.resizeMode = when (aspectMode) {
                AspectMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                AspectMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            }
        }
    )
}

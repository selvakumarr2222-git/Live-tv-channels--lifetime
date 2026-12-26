package com.livetv.tamilnews.player

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.livetv.tamilnews.model.AspectMode
import com.livetv.tamilnews.model.PlaybackStatus

private const val EMBED_BASE_ORIGIN = "https://com.livetv.tamilnews"
private val SAFE_ID_REGEX = Regex("[^A-Za-z0-9@._-]")

/**
 * Plays official YouTube live broadcasts inside a WebView using the YouTube IFrame Player API.
 *
 * Key design choices:
 * - Uses loadDataWithBaseURL(EMBED_BASE_ORIGIN, ...) + strict-origin-when-cross-origin referrer
 *   so YouTube receives a valid Referer header (prevents Error 153).
 * - Disables direct WebView focus stealing so Android TV D-pad remote controls stay trapped-free
 *   inside our Compose UI while Play/Pause/Mute/Reload go through the official IFrame JS API.
 * - Reports embed restrictions (101/150) and off-air/network errors back to Kotlin cleanly.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeLivePlayer(
    channelId: String,
    isPlaying: Boolean,
    isMuted: Boolean,
    aspectMode: AspectMode,
    reloadToken: Int,
    onStatusChanged: (PlaybackStatus) -> Unit,
    onStreamEnded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeChannelId = remember(channelId) { channelId.replace(SAFE_ID_REGEX, "") }
    val currentOnStatusChanged by rememberUpdatedState(onStatusChanged)
    val currentOnStreamEnded by rememberUpdatedState(onStreamEnded)
    val currentIsPlaying by rememberUpdatedState(isPlaying)
    val currentIsMuted by rememberUpdatedState(isMuted)

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var bridgeReady by remember { mutableStateOf(false) }

    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    val bridge = remember {
        object {
            @JavascriptInterface
            fun onPlayerReady() {
                mainHandler.post {
                    bridgeReady = true
                    val webView = webViewRef ?: return@post
                    webView.evaluateJavascript(
                        "window.tvSetMuted(${currentIsMuted});" +
                            "if (${currentIsPlaying}) { window.tvPlay(); } else { window.tvPause(); }",
                        null
                    )
                }
            }

            @JavascriptInterface
            fun onStateChange(state: Int) {
                mainHandler.post {
                    when (state) {
                        1 -> currentOnStatusChanged(PlaybackStatus.Playing)
                        2 -> currentOnStatusChanged(PlaybackStatus.Paused)
                        3 -> currentOnStatusChanged(PlaybackStatus.Buffering)
                        0 -> currentOnStreamEnded()
                        -1, 5 -> currentOnStatusChanged(PlaybackStatus.Buffering)
                    }
                }
            }

            @JavascriptInterface
            fun onError(code: Int) {
                mainHandler.post {
                    currentOnStatusChanged(mapYouTubeError(code))
                }
            }
        }
    }

    LaunchedEffect(safeChannelId, reloadToken) {
        if (safeChannelId.isBlank()) {
            currentOnStatusChanged(
                PlaybackStatus.Error(
                    code = "MISSING_ID",
                    title = "Channel Not Configured",
                    message = "No YouTube channel ID was provided for this channel."
                )
            )
            return@LaunchedEffect
        }
        bridgeReady = false
        currentOnStatusChanged(PlaybackStatus.Buffering)
        webViewRef?.loadDataWithBaseURL(
            EMBED_BASE_ORIGIN,
            buildYouTubeEmbedHtml(
                channelId = safeChannelId,
                startMuted = currentIsMuted,
                fillScale = aspectMode == AspectMode.FILL
            ),
            "text/html",
            "UTF-8",
            null
        )
    }

    LaunchedEffect(isPlaying, bridgeReady) {
        if (!bridgeReady) return@LaunchedEffect
        val cmd = if (isPlaying) "window.tvPlay();" else "window.tvPause();"
        webViewRef?.evaluateJavascript(cmd, null)
    }

    LaunchedEffect(isMuted, bridgeReady) {
        if (!bridgeReady) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.tvSetMuted($isMuted);", null)
    }

    LaunchedEffect(aspectMode, bridgeReady) {
        if (!bridgeReady) return@LaunchedEffect
        val scale = if (aspectMode == AspectMode.FILL) "1.18" else "1.0"
        webViewRef?.evaluateJavascript("window.tvSetScale($scale);", null)
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.let { wv ->
                wv.stopLoading()
                wv.removeJavascriptInterface("AndroidBridge")
                wv.destroy()
            }
            webViewRef = null
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(Color.BLACK)
                // Keep D-pad focus in Compose UI so the TV remote never gets trapped in the iframe
                isFocusable = false
                isFocusableInTouchMode = false
                isClickable = false
                isLongClickable = false
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    cacheMode = WebSettings.LOAD_DEFAULT
                    builtInZoomControls = false
                    displayZoomControls = false
                }

                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        if (request?.isForMainFrame == true) {
                            currentOnStatusChanged(
                                PlaybackStatus.Error(
                                    code = "NET_${error?.errorCode ?: -1}",
                                    title = "Connection Issue",
                                    message = "Could not reach YouTube. Check internet connection and retry."
                                )
                            )
                        }
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        // Keep playback locked inside the embedded player frame
                        return true
                    }
                }

                addJavascriptInterface(bridge, "AndroidBridge")
                webViewRef = this

                if (safeChannelId.isNotBlank()) {
                    loadDataWithBaseURL(
                        EMBED_BASE_ORIGIN,
                        buildYouTubeEmbedHtml(
                            channelId = safeChannelId,
                            startMuted = currentIsMuted,
                            fillScale = aspectMode == AspectMode.FILL
                        ),
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
            }
        }
    )
}

private fun mapYouTubeError(code: Int): PlaybackStatus.Error = when (code) {
    101, 150 -> PlaybackStatus.Error(
        code = "YT_$code",
        title = "Embedding Disabled",
        message = "This broadcaster does not allow playback inside external apps. You can watch it directly on YouTube.",
        isEmbedRestricted = true
    )
    153 -> PlaybackStatus.Error(
        code = "YT_153",
        title = "Player Configuration Error",
        message = "YouTube rejected the embed referrer. Retry or open directly in the YouTube app.",
        isEmbedRestricted = true
    )
    100 -> PlaybackStatus.Error(
        code = "YT_100",
        title = "Channel Off-Air",
        message = "No active public live stream was found right now. Try retrying or check on YouTube."
    )
    2, 5 -> PlaybackStatus.Error(
        code = "YT_$code",
        title = "Stream Unavailable",
        message = "This live broadcast could not be played in the embedded player. You can retry or open it on YouTube."
    )
    else -> PlaybackStatus.Error(
        code = "YT_$code",
        title = "Live Stream Interrupted",
        message = "Could not play this channel right now (code $code). Retry or open on YouTube."
    )
}

private fun buildYouTubeEmbedHtml(
    channelId: String,
    startMuted: Boolean,
    fillScale: Boolean
): String {
    val muteParam = if (startMuted) 1 else 0
    val initialScale = if (fillScale) "1.18" else "1.0"
    val embedSrc = "https://www.youtube.com/embed/live_stream" +
        "?channel=$channelId" +
        "&autoplay=1" +
        "&mute=$muteParam" +
        "&controls=0" +
        "&playsinline=1" +
        "&rel=0" +
        "&modestbranding=1" +
        "&iv_load_policy=3" +
        "&enablejsapi=1" +
        "&origin=$EMBED_BASE_ORIGIN"

    return """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <meta name="referrer" content="strict-origin-when-cross-origin" />
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    html, body {
      width: 100%;
      height: 100%;
      overflow: hidden;
      background: #000000;
    }
    #stage {
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
      overflow: hidden;
    }
    iframe {
      width: 100%;
      height: 100%;
      border: 0;
      transform: scale($initialScale);
      transform-origin: center center;
      transition: transform 0.2s ease-out;
      pointer-events: none;
    }
  </style>
</head>
<body>
  <div id="stage">
    <iframe
      id="ytplayer"
      src="$embedSrc"
      referrerpolicy="strict-origin-when-cross-origin"
      allow="autoplay; encrypted-media; picture-in-picture; fullscreen"
      allowfullscreen>
    </iframe>
  </div>
  <script>
    var player = null;
    function onYouTubeIframeAPIReady() {
      player = new YT.Player('ytplayer', {
        events: {
          'onReady': function() {
            if (window.AndroidBridge && AndroidBridge.onPlayerReady) {
              AndroidBridge.onPlayerReady();
            }
          },
          'onStateChange': function(event) {
            if (window.AndroidBridge && AndroidBridge.onStateChange) {
              AndroidBridge.onStateChange(event.data);
            }
          },
          'onError': function(event) {
            if (window.AndroidBridge && AndroidBridge.onError) {
              AndroidBridge.onError(event.data);
            }
          }
        }
      });
    }
    window.tvPlay = function() {
      try { if (player && player.playVideo) player.playVideo(); } catch (e) {}
    };
    window.tvPause = function() {
      try { if (player && player.pauseVideo) player.pauseVideo(); } catch (e) {}
    };
    window.tvSetMuted = function(muted) {
      try {
        if (!player) return;
        if (muted && player.mute) player.mute();
        else if (!muted && player.unMute) player.unMute();
      } catch (e) {}
    };
    window.tvSetScale = function(scale) {
      var el = document.getElementById('ytplayer');
      if (el) el.style.transform = 'scale(' + scale + ')';
    };
  </script>
  <script src="https://www.youtube.com/iframe_api" async></script>
</body>
</html>
""".trimIndent()
}

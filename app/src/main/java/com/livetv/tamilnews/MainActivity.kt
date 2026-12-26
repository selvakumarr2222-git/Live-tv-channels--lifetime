package com.livetv.tamilnews

import android.app.PictureInPictureParams
import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.livetv.tamilnews.ui.LiveTvApp
import com.livetv.tamilnews.ui.theme.TamilNewsLiveTvTheme
import com.livetv.tamilnews.viewmodel.LiveTvViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LiveTvViewModel by viewModels()
    private var isTvDevice: Boolean = false
    private var supportsPip: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val uiModeManager = getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
        isTvDevice = uiModeManager.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
        supportsPip = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        applyImmersiveFullscreen()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!viewModel.handleBackPress()) {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        setContent {
            TamilNewsLiveTvTheme {
                LiveTvApp(
                    viewModel = viewModel,
                    isTvDevice = isTvDevice,
                    supportsPip = supportsPip,
                    onEnterPip = ::enterPipIfSupported,
                    onOpenYouTube = ::openExternalUrl
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyImmersiveFullscreen()
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (!isTvDevice && viewModel.uiState.value.isPlaying) {
            enterPipIfSupported()
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        viewModel.setPipMode(isInPictureInPictureMode)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            val state = viewModel.uiState.value
            val overlayOpen = state.showGuide || state.showSettings

            // Always allow direct media keys and global TV shortcuts
            when (event.keyCode) {
                KeyEvent.KEYCODE_CHANNEL_UP,
                KeyEvent.KEYCODE_MEDIA_NEXT -> {
                    viewModel.nextChannel()
                    return true
                }
                KeyEvent.KEYCODE_CHANNEL_DOWN,
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                    viewModel.previousChannel()
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                KeyEvent.KEYCODE_SPACE -> {
                    if (!state.showSettings && !state.showGuide) {
                        viewModel.togglePlayPause()
                        return true
                    }
                }
                KeyEvent.KEYCODE_MEDIA_PLAY -> {
                    viewModel.setPlaying(true)
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                    viewModel.setPlaying(false)
                    return true
                }
                KeyEvent.KEYCODE_VOLUME_MUTE,
                KeyEvent.KEYCODE_M -> {
                    viewModel.toggleMute()
                    return true
                }
                KeyEvent.KEYCODE_GUIDE,
                KeyEvent.KEYCODE_MENU,
                KeyEvent.KEYCODE_INFO,
                KeyEvent.KEYCODE_G -> {
                    viewModel.setGuideVisible(!state.showGuide)
                    return true
                }
                KeyEvent.KEYCODE_R -> {
                    if (!overlayOpen) {
                        viewModel.reloadCurrentChannel()
                        return true
                    }
                }
                KeyEvent.KEYCODE_F -> {
                    if (!overlayOpen) {
                        viewModel.toggleFavorite()
                        return true
                    }
                }
                KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_2,
                KeyEvent.KEYCODE_3, KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_5,
                KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_7, KeyEvent.KEYCODE_8,
                KeyEvent.KEYCODE_9 -> {
                    if (!overlayOpen) {
                        val digit = event.keyCode - KeyEvent.KEYCODE_0
                        viewModel.onDigitPressed(digit)
                        return true
                    }
                }
            }

            // When all overlays are hidden, map D-pad directly like a real TV set-top box
            if (!overlayOpen && !state.showControls) {
                when (event.keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        viewModel.nextChannel()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        viewModel.previousChannel()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER,
                    KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                        if (state.numericBuffer.isNotEmpty()) {
                            viewModel.commitNumericChannel()
                        } else {
                            viewModel.showControlsOverlay(autoHide = true)
                        }
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_LEFT,
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        viewModel.showControlsOverlay(autoHide = true)
                        return true
                    }
                }
            } else if (!overlayOpen && state.showControls) {
                // Keep the controls overlay alive while the user navigates with D-pad
                viewModel.notifyUserInteraction()
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun enterPipIfSupported() {
        if (!supportsPip || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val params = PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))
            .build()
        runCatching { enterPictureInPictureMode(params) }
    }

    private fun applyImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun openExternalUrl(url: String) {
        if (url.isBlank()) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching { startActivity(intent) }
            .onFailure {
                Toast.makeText(this, "Could not open YouTube link", Toast.LENGTH_SHORT).show()
            }
    }
}

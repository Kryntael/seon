package com.seon.camera

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.seon.camera.core.model.VolumeButtonAction
import com.seon.camera.core.model.VolumeShutterKey
import com.seon.camera.ui.navigation.SeonApp
import com.seon.camera.ui.theme.SeonTheme
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class MainActivity : ComponentActivity() {

    private val _volumeShutterEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val volumeShutterEvents = _volumeShutterEvents.asSharedFlow()

    private val _volumeZoomEvents = MutableSharedFlow<Boolean>(extraBufferCapacity = 4)
    val volumeZoomEvents = _volumeZoomEvents.asSharedFlow()

    private val _shortcutEvents = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val shortcutEvents = _shortcutEvents.asSharedFlow()

    var volumeButtonAction: VolumeButtonAction = VolumeButtonAction.SHUTTER
    var volumeShutterKey: VolumeShutterKey = VolumeShutterKey.VOLUME_UP
    var isOnCameraScreen: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        intent?.getStringExtra("seon_shortcut")?.let { _shortcutEvents.tryEmit(it) }

        setContent {
            SeonTheme {
                SeonApp(
                    volumeShutterEvents = volumeShutterEvents,
                    volumeZoomEvents = volumeZoomEvents,
                    shortcutEvents = shortcutEvents,
                    onVolumeActionChanged = { volumeButtonAction = it },
                    onVolumeShutterKeyChanged = { volumeShutterKey = it },
                    onCameraScreenVisibilityChanged = { isOnCameraScreen = it }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra("seon_shortcut")?.let { _shortcutEvents.tryEmit(it) }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (isOnCameraScreen && (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)) {
            if (volumeShutterKey != VolumeShutterKey.OFF && volumeButtonAction == VolumeButtonAction.SHUTTER) {
                val matchesKey = (volumeShutterKey == VolumeShutterKey.VOLUME_UP && keyCode == KeyEvent.KEYCODE_VOLUME_UP) ||
                    (volumeShutterKey == VolumeShutterKey.VOLUME_DOWN && keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)
                if (matchesKey) {
                    if (event?.repeatCount == 0) _volumeShutterEvents.tryEmit(Unit)
                    return true
                }
                return super.onKeyDown(keyCode, event)
            }
            return when (volumeButtonAction) {
                VolumeButtonAction.VOLUME -> super.onKeyDown(keyCode, event)
                VolumeButtonAction.SHUTTER -> super.onKeyDown(keyCode, event)
                VolumeButtonAction.ZOOM -> {
                    _volumeZoomEvents.tryEmit(keyCode == KeyEvent.KEYCODE_VOLUME_UP)
                    true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }
}

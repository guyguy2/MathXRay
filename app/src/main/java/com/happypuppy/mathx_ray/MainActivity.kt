package com.happypuppy.mathx_ray

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.happypuppy.mathx_ray.data.AppSettings
import com.happypuppy.mathx_ray.data.SettingsRepository
import com.happypuppy.mathx_ray.ui.MathXRayApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val FIRST_READ_TIMEOUT_MS = 1000L

internal suspend fun loadInitialSettings(
    timeoutMs: Long = FIRST_READ_TIMEOUT_MS,
    readSettings: suspend () -> AppSettings,
    onSplashReady: () -> Unit,
    onSettingsLoaded: (AppSettings?) -> Unit,
) {
    var initialSettings: AppSettings? = null
    try {
        initialSettings = withTimeoutOrNull(timeoutMs) { readSettings() }
    } finally {
        onSplashReady()
    }
    onSettingsLoaded(initialSettings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Hold the branded Buddy splash screen until saved settings resolve (with a 1 s safety
        // cap), so a user who chose Dark or disabled dynamic color never sees a default-theme flash.
        var firstFrameReady = false
        splashScreen.setKeepOnScreenCondition { !firstFrameReady }

        lifecycleScope.launch {
            loadInitialSettings(
                readSettings = { SettingsRepository(applicationContext).settings.first() },
                onSplashReady = { firstFrameReady = true },
                onSettingsLoaded = { settings ->
                    if (!isDestroyed && !isFinishing) {
                        setContent {
                            MathXRayApp(initialSettings = settings)
                        }
                    }
                },
            )
        }
    }
}

package com.happypuppy.mathx_ray

import android.os.Bundle
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.lifecycle.lifecycleScope
import com.happypuppy.mathx_ray.data.SettingsRepository
import com.happypuppy.mathx_ray.ui.MathXRayApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Hold the first frame (the system splash stays up on API 31+, which is our minSdk) until
        // the saved settings are read, so a user who chose Dark or turned dynamic color off never
        // sees one frame of the System/dynamic defaults. Same mechanism as the SplashScreen
        // library's keep-on-screen condition, without the dependency.
        var firstFrameReady = false
        val content = findViewById<View>(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (!firstFrameReady) return false
                content.viewTreeObserver.removeOnPreDrawListener(this)
                return true
            }
        })

        lifecycleScope.launch {
            val initialSettings = SettingsRepository(applicationContext).settings.first()
            setContent {
                val windowSizeClass = calculateWindowSizeClass(this@MainActivity)
                MathXRayApp(windowSizeClass = windowSizeClass, initialSettings = initialSettings)
            }
            firstFrameReady = true
        }
    }
}

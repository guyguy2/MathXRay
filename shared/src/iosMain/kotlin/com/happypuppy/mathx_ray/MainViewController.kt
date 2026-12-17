package com.happypuppy.mathx_ray

import androidx.compose.ui.window.ComposeUIViewController
import com.happypuppy.mathx_ray.ui.MathXRayApp
import platform.UIKit.UIViewController

@Suppress("FunctionName")
fun MainViewController(): UIViewController = ComposeUIViewController {
    MathXRayApp()
}

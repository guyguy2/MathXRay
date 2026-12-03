package com.happypuppy.mathx_ray.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/**
 * Safe external link and Google Play Store launcher with ActivityNotFoundException fallback.
 */
internal object ExternalLinkLauncher {
    fun openUrl(
        context: Context,
        url: String,
        onError: () -> Unit,
    ) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            onError()
        }
    }

    fun openPlayStore(
        context: Context,
        packageName: String = context.packageName,
        onError: () -> Unit,
    ) {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            "market://details?id=$packageName".toUri(),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(marketIntent)
        } catch (_: ActivityNotFoundException) {
            openUrl(
                context = context,
                url = "https://play.google.com/store/apps/details?id=$packageName",
                onError = onError,
            )
        }
    }
}

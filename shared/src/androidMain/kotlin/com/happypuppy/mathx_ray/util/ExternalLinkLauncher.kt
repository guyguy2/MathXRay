package com.happypuppy.mathx_ray.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/**
 * Safe external link and Google Play Store launcher with ActivityNotFoundException
 * and SecurityException fallback (e.g., Family Link / managed tablets).
 */
object ExternalLinkLauncher {

    internal fun isSafeHttpsUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) return false
        val afterScheme = trimmed.substring("https://".length)
        val host = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        return host.isNotBlank() && !host.any { it.isWhitespace() }
    }

    internal fun launchUrlSafely(
        url: String,
        startBrowser: (String) -> Unit,
        onError: () -> Unit,
    ) {
        if (!isSafeHttpsUrl(url)) {
            onError()
            return
        }
        try {
            startBrowser(url)
        } catch (_: ActivityNotFoundException) {
            onError()
        } catch (_: SecurityException) {
            onError()
        }
    }

    internal fun launchPlayStoreSafely(
        packageName: String,
        startMarket: (String) -> Unit,
        startWebFallback: (String) -> Unit,
        onError: () -> Unit,
    ) {
        val marketUri = "market://details?id=$packageName"
        val webUrl = "https://play.google.com/store/apps/details?id=$packageName"
        try {
            startMarket(marketUri)
        } catch (_: ActivityNotFoundException) {
            launchUrlSafely(webUrl, startWebFallback, onError)
        } catch (_: SecurityException) {
            launchUrlSafely(webUrl, startWebFallback, onError)
        }
    }

    fun openUrl(
        context: Context,
        url: String,
        onError: () -> Unit,
    ) {
        launchUrlSafely(
            url = url,
            startBrowser = { safeUrl ->
                val uri = safeUrl.toUri()
                if (!uri.scheme.equals("https", ignoreCase = true)) {
                    throw SecurityException("Only https URLs are permitted")
                }
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            },
            onError = onError,
        )
    }

    fun openPlayStore(
        context: Context,
        packageName: String = context.packageName,
        onError: () -> Unit,
    ) {
        launchPlayStoreSafely(
            packageName = packageName,
            startMarket = { marketUri ->
                val marketIntent = Intent(Intent.ACTION_VIEW, marketUri.toUri()).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(marketIntent)
            },
            startWebFallback = { webUrl ->
                val uri = webUrl.toUri()
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            },
            onError = onError,
        )
    }
}

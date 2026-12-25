package com.happypuppy.mathx_ray

import com.happypuppy.mathx_ray.data.AppSettings
import com.happypuppy.mathx_ray.domain.ThemeMode
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MainActivityStartupTest {

    @Test
    fun `cancellation during settings read releases splash without invoking setContent`() = runTest {
        val gate = CompletableDeferred<AppSettings>()
        var splashReady = false
        var contentCalled = false

        val job = launch {
            loadInitialSettings(
                readSettings = { gate.await() },
                onSplashReady = { splashReady = true },
                onSettingsLoaded = { contentCalled = true },
            )
        }
        testScheduler.runCurrent()
        assertFalse(splashReady)
        assertFalse(contentCalled)

        job.cancel()
        advanceUntilIdle()

        assertTrue("Splash condition must unblock on cancellation", splashReady)
        assertFalse("setContent must not run when lifecycle coroutine is cancelled", contentCalled)
    }

    @Test
    fun `successful settings read passes loaded settings to content`() = runTest {
        val expected = AppSettings(themeMode = ThemeMode.Dark, quizMode = true)
        var splashReady = false
        var received: AppSettings? = null

        loadInitialSettings(
            readSettings = { expected },
            onSplashReady = { splashReady = true },
            onSettingsLoaded = { received = it },
        )

        assertTrue(splashReady)
        assertEquals(expected, received)
    }

    @Test
    fun `timeout falls back to null initial settings and still renders content`() = runTest {
        val never = CompletableDeferred<AppSettings>()
        var splashReady = false
        var contentCalled = false
        var received: AppSettings? = AppSettings(themeMode = ThemeMode.Dark)

        val job = launch {
            loadInitialSettings(
                timeoutMs = 1000L,
                readSettings = { never.await() },
                onSplashReady = { splashReady = true },
                onSettingsLoaded = {
                    contentCalled = true
                    received = it
                },
            )
        }
        advanceTimeBy(1001L)
        advanceUntilIdle()
        job.join()

        assertTrue(splashReady)
        assertTrue(contentCalled)
        assertNull(received)
    }
}

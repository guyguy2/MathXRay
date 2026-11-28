package com.happypuppy.mathx_ray.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsRepositoryTest {

    @get:Rule val tmp = TemporaryFolder()

    private lateinit var repo: SettingsRepository
    private val dispatcher = StandardTestDispatcher()
    private val scope = TestScope(dispatcher)

    @Before fun setup() {
        val file = tmp.newFile("settings.preferences_pb")
        file.delete()
        val store = PreferenceDataStoreFactory.create(scope = scope) { file }
        repo = SettingsRepository(store)
    }

    @After fun tearDown() {
        scope.cancel()
    }

    @Test fun `defaults when empty`() = runTest(dispatcher) {
        val s = repo.settings.first()
        assertEquals(ThemeMode.System, s.themeMode)
        assertEquals(true, s.dynamicColor)
        assertEquals(DigitRange.Three, s.digitRange)
        assertEquals(true, s.soundEffects)
    }

    @Test fun `theme mode round trip`() = runTest(dispatcher) {
        repo.setThemeMode(ThemeMode.Dark)
        assertEquals(ThemeMode.Dark, repo.settings.first().themeMode)
        repo.setThemeMode(ThemeMode.Light)
        assertEquals(ThemeMode.Light, repo.settings.first().themeMode)
    }

    @Test fun `dynamic color round trip`() = runTest(dispatcher) {
        repo.setDynamicColor(false)
        assertEquals(false, repo.settings.first().dynamicColor)
        repo.setDynamicColor(true)
        assertEquals(true, repo.settings.first().dynamicColor)
    }

    @Test fun `digit range round trip`() = runTest(dispatcher) {
        repo.setDigitRange(DigitRange.One)
        assertEquals(DigitRange.One, repo.settings.first().digitRange)
        repo.setDigitRange(DigitRange.Two)
        assertEquals(DigitRange.Two, repo.settings.first().digitRange)
    }

    @Test fun `sound effects round trip`() = runTest(dispatcher) {
        repo.setSoundEffects(false)
        assertEquals(false, repo.settings.first().soundEffects)
        repo.setSoundEffects(true)
        assertEquals(true, repo.settings.first().soundEffects)
    }

    @Test fun `resetAll clears everything`() = runTest(dispatcher) {
        repo.setThemeMode(ThemeMode.Dark)
        repo.setDynamicColor(false)
        repo.setDigitRange(DigitRange.One)
        repo.setSoundEffects(false)
        repo.resetAll()
        val s = repo.settings.first()
        assertEquals(ThemeMode.System, s.themeMode)
        assertEquals(true, s.dynamicColor)
        assertEquals(DigitRange.Three, s.digitRange)
        assertEquals(true, s.soundEffects)
    }

    @Test fun `unknown token falls back to default`() = runTest(dispatcher) {
        val file = tmp.newFile("settings2.preferences_pb")
        file.delete()
        val store = PreferenceDataStoreFactory.create(scope = scope) { file }
        store.edit { it[stringPreferencesKey("theme_mode")] = "ultraviolet" }
        val r = SettingsRepository(store)
        assertEquals(ThemeMode.System, r.settings.first().themeMode)
    }

    @Test fun `multiple writes accumulate`() = runTest(dispatcher) {
        repo.setThemeMode(ThemeMode.Light)
        repo.setDigitRange(DigitRange.Two)
        val s = repo.settings.first()
        assertEquals(ThemeMode.Light, s.themeMode)
        assertEquals(DigitRange.Two, s.digitRange)
        assertEquals(true, s.dynamicColor)
    }
}

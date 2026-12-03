package com.happypuppy.mathx_ray.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.happypuppy.mathx_ray.domain.ColorPalette
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.MathSticker
import com.happypuppy.mathx_ray.domain.SoundPack
import com.happypuppy.mathx_ray.domain.ThemeMode
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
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
        assertEquals(false, s.dynamicColor)
        assertEquals(DigitRange.Three, s.digitRange)
        assertEquals(true, s.soundEffects)
        assertEquals(ColorPalette.Playroom, s.colorPalette)
        assertEquals(SoundPack.Marimba, s.soundPack)
        assertEquals(false, s.quizMode)
        assertEquals(0, s.solvedCount)
        assertEquals(0, s.quizSolvedCount)
        assertEquals(emptySet<String>(), s.unlockedStickers)
    }

    @Test fun `theme mode round trip`() = runTest(dispatcher) {
        repo.setThemeMode(ThemeMode.Dark)
        assertEquals(ThemeMode.Dark, repo.settings.first().themeMode)
        repo.setThemeMode(ThemeMode.Light)
        assertEquals(ThemeMode.Light, repo.settings.first().themeMode)
    }

    @Test fun `dynamic color round trip`() = runTest(dispatcher) {
        repo.setDynamicColor(true)
        assertEquals(true, repo.settings.first().dynamicColor)
        repo.setDynamicColor(false)
        assertEquals(false, repo.settings.first().dynamicColor)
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

    @Test fun `color palette, sound pack, quiz mode and solved stickers persist`() = runTest(dispatcher) {
        repo.setColorPalette(ColorPalette.XRayLab)
        repo.setSoundPack(SoundPack.Arcade)
        repo.setQuizMode(true)
        repo.recordSolvedProblem(
            wasQuiz = true,
            newStickers = setOf(MathSticker.FirstSpark.id, MathSticker.QuizStarter.id),
        )

        val s = repo.settings.first()
        assertEquals(ColorPalette.XRayLab, s.colorPalette)
        assertEquals(SoundPack.Arcade, s.soundPack)
        assertEquals(true, s.quizMode)
        assertEquals(1, s.solvedCount)
        assertEquals(1, s.quizSolvedCount)
        assertEquals(setOf(MathSticker.FirstSpark.id, MathSticker.QuizStarter.id), s.unlockedStickers)
    }

    @Test fun `resetAll clears everything`() = runTest(dispatcher) {
        repo.setThemeMode(ThemeMode.Dark)
        repo.setDynamicColor(true)
        repo.setDigitRange(DigitRange.One)
        repo.setSoundEffects(false)
        repo.setColorPalette(ColorPalette.Ocean)
        repo.setSoundPack(SoundPack.ToyPop)
        repo.setQuizMode(true)
        repo.recordSolvedProblem(wasQuiz = true, newStickers = setOf(MathSticker.FirstSpark.id))
        repo.resetAll()
        val s = repo.settings.first()
        assertEquals(ThemeMode.System, s.themeMode)
        assertEquals(false, s.dynamicColor)
        assertEquals(DigitRange.Three, s.digitRange)
        assertEquals(true, s.soundEffects)
        assertEquals(ColorPalette.Playroom, s.colorPalette)
        assertEquals(SoundPack.Marimba, s.soundPack)
        assertEquals(false, s.quizMode)
        assertEquals(0, s.solvedCount)
        assertEquals(0, s.quizSolvedCount)
        assertEquals(emptySet<String>(), s.unlockedStickers)
    }

    @Test fun `unknown token falls back to default`() = runTest(dispatcher) {
        val file = tmp.newFile("settings2.preferences_pb")
        file.delete()
        val store = PreferenceDataStoreFactory.create(scope = scope) { file }
        store.edit {
            it[stringPreferencesKey("theme_mode")] = "ultraviolet"
            it[stringPreferencesKey("color_palette")] = "infrared"
            it[stringPreferencesKey("sound_pack")] = "kazoo"
        }
        val r = SettingsRepository(store)
        val s = r.settings.first()
        assertEquals(ThemeMode.System, s.themeMode)
        assertEquals(ColorPalette.Playroom, s.colorPalette)
        assertEquals(SoundPack.Marimba, s.soundPack)
    }

    @Test fun `multiple writes accumulate`() = runTest(dispatcher) {
        repo.setThemeMode(ThemeMode.Light)
        repo.setDigitRange(DigitRange.Two)
        val s = repo.settings.first()
        assertEquals(ThemeMode.Light, s.themeMode)
        assertEquals(DigitRange.Two, s.digitRange)
        assertEquals(false, s.dynamicColor)
    }
}

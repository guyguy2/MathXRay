package com.happypuppy.mathx_ray.ui

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.action_challenges
import com.happypuppy.mathx_ray.resources.action_quiz_mode
import com.happypuppy.mathx_ray.resources.action_randomize
import com.happypuppy.mathx_ray.resources.action_stickers
import com.happypuppy.mathx_ray.resources.app_tab_title
import com.happypuppy.mathx_ray.resources.app_title
import com.happypuppy.mathx_ray.resources.tab_add_label
import com.happypuppy.mathx_ray.resources.tab_settings
import com.happypuppy.mathx_ray.resources.tab_subtract_label

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.datastore.core.IOException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.happypuppy.mathx_ray.audio.LocalSoundPlayer
import com.happypuppy.mathx_ray.audio.LocalTtsSpeaker
import com.happypuppy.mathx_ray.data.AppSettings
import com.happypuppy.mathx_ray.domain.MathSticker
import com.happypuppy.mathx_ray.domain.ThemeMode
import com.happypuppy.mathx_ray.domain.challengeAdditionProblem
import com.happypuppy.mathx_ray.domain.challengeSubtractionProblem
import com.happypuppy.mathx_ray.domain.evaluateNewStickers
import com.happypuppy.mathx_ray.domain.fitAdditionToRange
import com.happypuppy.mathx_ray.domain.fitSubtractionToRange
import com.happypuppy.mathx_ray.domain.randomAdditionProblem
import com.happypuppy.mathx_ray.domain.randomSubtractionProblem
import com.happypuppy.mathx_ray.platform.PlatformBackHandler
import com.happypuppy.mathx_ray.platform.logWarning
import com.happypuppy.mathx_ray.platform.rememberPlatformSettingsRepository
import com.happypuppy.mathx_ray.platform.rememberPlatformSoundPlayer
import com.happypuppy.mathx_ray.platform.rememberPlatformTtsSpeaker
import com.happypuppy.mathx_ray.ui.components.AdditionChallengeSheet
import com.happypuppy.mathx_ray.ui.components.StickerTrayDialog
import com.happypuppy.mathx_ray.ui.components.SubtractionChallengeSheet
import com.happypuppy.mathx_ray.ui.screens.AboutScreen
import com.happypuppy.mathx_ray.ui.screens.AdditionScreen
import com.happypuppy.mathx_ray.ui.screens.SettingsScreen
import com.happypuppy.mathx_ray.ui.screens.SubtractionScreen
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import org.jetbrains.compose.resources.stringResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private const val MEDIUM_WIDTH_DP = 600

private val tabs = listOf(
    Icons.Rounded.Remove to Res.string.tab_subtract_label,
    Icons.Rounded.Add to Res.string.tab_add_label,
    Icons.Rounded.Settings to Res.string.tab_settings,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathXRayApp(initialSettings: AppSettings? = null) {
    val settingsRepo = rememberPlatformSettingsRepository()
    val scope = rememberCoroutineScope()
    val loadedSettings by settingsRepo.settings.collectAsStateWithLifecycle(initialValue = initialSettings)
    val settings = loadedSettings ?: AppSettings()

    val themeMode = settings.themeMode
    val dynamicColor = settings.dynamicColor
    val digitRange = settings.digitRange
    val soundEffects = settings.soundEffects
    val colorPalette = settings.colorPalette
    val soundPack = settings.soundPack
    val quizMode = settings.quizMode

    val currentSoundEffects by rememberUpdatedState(soundEffects)
    val currentSoundPack by rememberUpdatedState(soundPack)
    val soundPlayer = rememberPlatformSoundPlayer(
        soundPackProvider = { currentSoundPack },
        isEnabled = { currentSoundEffects },
    )
    DisposableEffect(soundPlayer) {
        onDispose { soundPlayer.release() }
    }

    val ttsSpeaker = rememberPlatformTtsSpeaker()
    DisposableEffect(ttsSpeaker) {
        onDispose { ttsSpeaker.release() }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showChallenges by rememberSaveable { mutableStateOf(false) }
    var showStickers by rememberSaveable { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    var newlyUnlockedStickerId by rememberSaveable { mutableStateOf<String?>(null) }

    var subTopInput by rememberSaveable { mutableIntStateOf(423) }
    var subBottomInput by rememberSaveable { mutableIntStateOf(156) }
    var subStep by rememberSaveable { mutableIntStateOf(0) }
    var addTopInput by rememberSaveable { mutableIntStateOf(256) }
    var addBottomInput by rememberSaveable { mutableIntStateOf(378) }
    var addStep by rememberSaveable { mutableIntStateOf(0) }

    PlatformBackHandler(enabled = showAbout || selectedTab != 0) {
        if (showAbout) {
            showAbout = false
        } else {
            selectedTab = 0
        }
    }

    val isDark = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    LaunchedEffect(loadedSettings?.digitRange) {
        val range = loadedSettings?.digitRange ?: return@LaunchedEffect
        val (newSubTop, newSubBottom) = fitSubtractionToRange(subTopInput, subBottomInput, range)
        if (newSubTop != subTopInput || newSubBottom != subBottomInput) {
            subTopInput = newSubTop
            subBottomInput = newSubBottom
            subStep = 0
        }
        val (newAddTop, newAddBottom) = fitAdditionToRange(addTopInput, addBottomInput, range)
        if (newAddTop != addTopInput || newAddBottom != addBottomInput) {
            addTopInput = newAddTop
            addBottomInput = newAddBottom
            addStep = 0
        }
    }

    val saveableStateHolder = rememberSaveableStateHolder()

    val onRandomize = remember(selectedTab, digitRange, soundPlayer) {
        {
            newlyUnlockedStickerId = null
            when (selectedTab) {
                0 -> {
                    val (t, b) = randomSubtractionProblem(digitRange)
                    subTopInput = t
                    subBottomInput = b
                    subStep = 0
                    soundPlayer.playStepPop(0)
                }
                1 -> {
                    val (t, b) = randomAdditionProblem(digitRange)
                    addTopInput = t
                    addBottomInput = b
                    addStep = 0
                    soundPlayer.playStepPop(0)
                }
                else -> {}
            }
        }
    }

    val handleSolveCompleted = { hadRegroup: Boolean, hadAcrossZero: Boolean, reachedThousand: Boolean, wasQuiz: Boolean ->
        val newSolved = settings.solvedCount + 1
        val newQuizSolved = settings.quizSolvedCount + if (wasQuiz) 1 else 0
        val newStickers = evaluateNewStickers(
            currentUnlocked = settings.unlockedStickers,
            newSolvedCount = newSolved,
            newQuizSolvedCount = newQuizSolved,
            hadRegroup = hadRegroup,
            hadAcrossZero = hadAcrossZero,
            reachedThousand = reachedThousand,
            wasQuiz = wasQuiz,
        )
        newlyUnlockedStickerId = newStickers.firstOrNull()?.id
        scope.writeSetting("solve progress") {
            settingsRepo.recordSolvedProblem(
                wasQuiz = wasQuiz,
                newStickers = newStickers.map { it.id }.toSet(),
            )
        }
    }

    val newlyUnlockedSticker = newlyUnlockedStickerId?.let { MathSticker.fromId(it) }

    CompositionLocalProvider(
        LocalSoundPlayer provides soundPlayer,
        LocalTtsSpeaker provides ttsSpeaker,
    ) {
        MathXRayTheme(
            darkTheme = isDark,
            dynamicColor = dynamicColor,
            colorPalette = colorPalette,
            themeMode = loadedSettings?.themeMode,
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val wide = maxWidth >= MEDIUM_WIDTH_DP.dp
                if (showAbout && selectedTab == 2) {
                AboutScreen(onNavigateBack = { showAbout = false })
            } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = ScaffoldDefaults.contentWindowInsets.union(WindowInsets.displayCutout),
                    topBar = {
                        if (!wide) {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = if (selectedTab == 2) {
                                            stringResource(
                                                Res.string.app_tab_title,
                                                stringResource(Res.string.app_title),
                                                stringResource(Res.string.tab_settings),
                                            )
                                        } else {
                                            stringResource(Res.string.app_title)
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                actions = {
                                    if (selectedTab != 2) {
                                        QuizModeButton(
                                            checked = quizMode,
                                            onCheckedChange = { enabled ->
                                                scope.writeSetting("quiz mode") { settingsRepo.setQuizMode(enabled) }
                                            },
                                        )
                                        StickersButton { showStickers = true }
                                        ChallengeButton { showChallenges = true }
                                        RandomizeButton(onRandomize)
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                ),
                            )
                        }
                    },
                    bottomBar = {
                        if (!wide) {
                            Column {
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                )
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                ) {
                                    tabs.forEachIndexed { index, (icon, label) ->
                                        NavigationBarItem(
                                            selected = selectedTab == index,
                                            onClick = {
                                                selectedTab = index
                                                if (index != 2) showAbout = false
                                            },
                                            icon = { Icon(icon, contentDescription = null) },
                                            label = { Text(stringResource(label)) },
                                        )
                                    }
                                }
                            }
                        }
                    },
                ) { outerPad ->
                    Row(modifier = Modifier.fillMaxSize().padding(outerPad).consumeWindowInsets(outerPad)) {
                        if (wide) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                header = if (selectedTab != 2) {
                                    {
                                        Column {
                                            QuizModeButton(
                                                checked = quizMode,
                                                onCheckedChange = { enabled ->
                                                    scope.writeSetting("quiz mode") { settingsRepo.setQuizMode(enabled) }
                                                },
                                            )
                                            StickersButton { showStickers = true }
                                            ChallengeButton { showChallenges = true }
                                            RandomizeButton(onRandomize)
                                        }
                                    }
                                } else null,
                            ) {
                                tabs.forEachIndexed { index, (icon, label) ->
                                    NavigationRailItem(
                                        selected = selectedTab == index,
                                        onClick = {
                                            selectedTab = index
                                            if (index != 2) showAbout = false
                                        },
                                        icon = { Icon(icon, contentDescription = null) },
                                        label = { Text(stringResource(label)) },
                                    )
                                }
                            }
                        }
                        saveableStateHolder.SaveableStateProvider(key = selectedTab) {
                            when (selectedTab) {
                                0 -> SubtractionScreen(
                                    wide = wide,
                                    topInput = subTopInput,
                                    bottomInput = subBottomInput,
                                    digitRange = digitRange,
                                    step = subStep,
                                    onStepChange = { subStep = it },
                                    onTopChange = { newTop ->
                                        val t = newTop.coerceIn(1, digitRange.max)
                                        subTopInput = t
                                        if (subBottomInput > t) subBottomInput = t
                                        subStep = 0
                                        newlyUnlockedStickerId = null
                                    },
                                    onBottomChange = { newBottom ->
                                        subBottomInput = newBottom.coerceIn(0, subTopInput)
                                        subStep = 0
                                        newlyUnlockedStickerId = null
                                    },
                                    quizMode = quizMode,
                                    newlyUnlockedSticker = newlyUnlockedSticker,
                                    onSolveCompleted = { hadRegroup, hadAcrossZero, wasQuiz ->
                                        handleSolveCompleted(hadRegroup, hadAcrossZero, false, wasQuiz)
                                    },
                                )
                                1 -> AdditionScreen(
                                    wide = wide,
                                    topInput = addTopInput,
                                    bottomInput = addBottomInput,
                                    digitRange = digitRange,
                                    step = addStep,
                                    onStepChange = { addStep = it },
                                    onTopChange = {
                                        addTopInput = it.coerceIn(1, digitRange.max)
                                        addStep = 0
                                        newlyUnlockedStickerId = null
                                    },
                                    onBottomChange = {
                                        addBottomInput = it.coerceIn(0, digitRange.max)
                                        addStep = 0
                                        newlyUnlockedStickerId = null
                                    },
                                    quizMode = quizMode,
                                    newlyUnlockedSticker = newlyUnlockedSticker,
                                    onSolveCompleted = { hadRegroup, reachedThousand, wasQuiz ->
                                        handleSolveCompleted(hadRegroup, false, reachedThousand, wasQuiz)
                                    },
                                )
                                else -> SettingsScreen(
                                    themeMode = themeMode,
                                    onThemeModeChange = { mode ->
                                        scope.writeSetting("theme mode") { settingsRepo.setThemeMode(mode) }
                                    },
                                    dynamicColor = dynamicColor,
                                    onDynamicColorChange = { enabled ->
                                        scope.writeSetting("dynamic color") { settingsRepo.setDynamicColor(enabled) }
                                    },
                                    digitRange = digitRange,
                                    onDigitRangeChange = { range ->
                                        scope.writeSetting("digit range") { settingsRepo.setDigitRange(range) }
                                    },
                                    soundEffects = soundEffects,
                                    onSoundEffectsChange = { enabled ->
                                        scope.writeSetting("sound effects") { settingsRepo.setSoundEffects(enabled) }
                                    },
                                    colorPalette = colorPalette,
                                    onColorPaletteChange = { palette ->
                                        scope.writeSetting("color palette") { settingsRepo.setColorPalette(palette) }
                                    },
                                    soundPack = soundPack,
                                    onSoundPackChange = { pack ->
                                        scope.writeSetting("sound pack") { settingsRepo.setSoundPack(pack) }
                                    },
                                    quizMode = quizMode,
                                    onQuizModeChange = { enabled ->
                                        scope.writeSetting("quiz mode") { settingsRepo.setQuizMode(enabled) }
                                    },
                                    onOpenAbout = { showAbout = true },
                                )
                            }
                        }
                    }
                }
            }

            if (showStickers) {
                StickerTrayDialog(
                    unlockedIds = settings.unlockedStickers,
                    solvedCount = settings.solvedCount,
                    onDismiss = { showStickers = false },
                )
            }

            if (showChallenges && selectedTab == 0) {
                SubtractionChallengeSheet(
                    digitRange = digitRange,
                    onSelect = { preset ->
                        val (t, b) = challengeSubtractionProblem(preset, digitRange)
                        subTopInput = t
                        subBottomInput = b
                        subStep = 0
                        newlyUnlockedStickerId = null
                        showChallenges = false
                        soundPlayer.playStepPop(0)
                    },
                    onDismiss = { showChallenges = false },
                )
            } else if (showChallenges && selectedTab == 1) {
                AdditionChallengeSheet(
                    digitRange = digitRange,
                    onSelect = { preset ->
                        val (t, b) = challengeAdditionProblem(preset, digitRange)
                        addTopInput = t
                        addBottomInput = b
                        addStep = 0
                        newlyUnlockedStickerId = null
                        showChallenges = false
                        soundPlayer.playStepPop(0)
                    },
                    onDismiss = { showChallenges = false },
                )
            }
            }
        }
    }
}

@Composable
private fun QuizModeButton(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    IconToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
    ) {
        Icon(
            Icons.Rounded.Psychology,
            contentDescription = stringResource(Res.string.action_quiz_mode),
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StickersButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.Rounded.EmojiEvents, contentDescription = stringResource(Res.string.action_stickers))
    }
}

@Composable
private fun RandomizeButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.Rounded.Casino, contentDescription = stringResource(Res.string.action_randomize))
    }
}

@Composable
private fun ChallengeButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = stringResource(Res.string.action_challenges))
    }
}

private fun CoroutineScope.writeSetting(name: String, update: suspend () -> Unit) {
    launch {
        try {
            update()
        } catch (e: IOException) {
            logWarning("MathXRayApp", "Failed to write $name", e)
        }
    }
}

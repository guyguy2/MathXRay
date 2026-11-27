package com.happypuppy.mathx_ray.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.data.AppSettings
import com.happypuppy.mathx_ray.data.SettingsRepository
import com.happypuppy.mathx_ray.domain.ThemeMode
import com.happypuppy.mathx_ray.domain.fitAdditionToRange
import com.happypuppy.mathx_ray.domain.fitSubtractionToRange
import com.happypuppy.mathx_ray.domain.randomAdditionProblem
import com.happypuppy.mathx_ray.domain.randomSubtractionProblem
import com.happypuppy.mathx_ray.ui.screens.AdditionScreen
import com.happypuppy.mathx_ray.ui.screens.SettingsScreen
import com.happypuppy.mathx_ray.ui.screens.SubtractionScreen
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathXRayApp(windowSizeClass: WindowSizeClass, initialSettings: AppSettings? = null) {
    val context = LocalContext.current
    val settingsRepo = remember(context) { SettingsRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()
    // MainActivity passes the already-read first value as initialSettings, so normally this is
    // non-null from the first frame and the saved theme applies immediately. It is null only if
    // that read timed out or failed; then it stays null until DataStore emits, so the range-fit
    // effect below does not run against the defaults and discard a restored problem before the
    // persisted range is known.
    val loadedSettings by settingsRepo.settings.collectAsState(initial = initialSettings)
    val settings = loadedSettings ?: AppSettings()

    val themeMode = settings.themeMode
    val dynamicColor = settings.dynamicColor
    val digitRange = settings.digitRange

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var subTopInput by rememberSaveable { mutableIntStateOf(423) }
    var subBottomInput by rememberSaveable { mutableIntStateOf(156) }
    var subStep by rememberSaveable { mutableIntStateOf(0) }
    var addTopInput by rememberSaveable { mutableIntStateOf(256) }
    var addBottomInput by rememberSaveable { mutableIntStateOf(378) }
    var addStep by rememberSaveable { mutableIntStateOf(0) }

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

    val tabName = when (selectedTab) {
        0 -> stringResource(R.string.tab_subtraction)
        1 -> stringResource(R.string.tab_addition)
        else -> stringResource(R.string.tab_settings)
    }

    val onRandomize = remember(selectedTab, digitRange) {
        {
            when (selectedTab) {
                0 -> {
                    val (t, b) = randomSubtractionProblem(digitRange)
                    subTopInput = t
                    subBottomInput = b
                    subStep = 0
                }
                1 -> {
                    val (t, b) = randomAdditionProblem(digitRange)
                    addTopInput = t
                    addBottomInput = b
                    addStep = 0
                }
                else -> {}
            }
        }
    }

    MathXRayTheme(darkTheme = isDark, dynamicColor = dynamicColor) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "${stringResource(R.string.app_title)} · $tabName",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                        )
                    },
                    actions = {
                        if (selectedTab == 0 || selectedTab == 1) {
                            IconButton(onClick = onRandomize) {
                                Icon(Icons.Rounded.Casino, contentDescription = stringResource(R.string.action_randomize))
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                )
            },
            bottomBar = {
                Column {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    )
                    NavigationBar {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = { Icon(Icons.Rounded.Remove, contentDescription = null) },
                            label = { Text(stringResource(R.string.tab_subtract_label)) },
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            label = { Text(stringResource(R.string.tab_add_label)) },
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                            label = { Text(stringResource(R.string.tab_settings)) },
                        )
                    }
                }
            },
        ) { outerPad ->
            Box(modifier = Modifier.fillMaxSize().padding(outerPad).consumeWindowInsets(outerPad)) {
                saveableStateHolder.SaveableStateProvider(key = selectedTab) {
                    when (selectedTab) {
                        0 -> SubtractionScreen(
                            windowSizeClass = windowSizeClass,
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
                            },
                            onBottomChange = { newBottom ->
                                subBottomInput = newBottom.coerceIn(0, subTopInput)
                                subStep = 0
                            },
                        )
                        1 -> AdditionScreen(
                            windowSizeClass = windowSizeClass,
                            topInput = addTopInput,
                            bottomInput = addBottomInput,
                            digitRange = digitRange,
                            step = addStep,
                            onStepChange = { addStep = it },
                            onTopChange = {
                                addTopInput = it.coerceIn(1, digitRange.max)
                                addStep = 0
                            },
                            onBottomChange = {
                                addBottomInput = it.coerceIn(0, digitRange.max)
                                addStep = 0
                            },
                        )
                        else -> SettingsScreen(
                            themeMode = themeMode,
                            onThemeModeChange = { mode ->
                                scope.launch {
                                    try {
                                        settingsRepo.setThemeMode(mode)
                                    } catch (e: java.io.IOException) {
                                        android.util.Log.w("MathXRayApp", "Failed to write theme mode", e)
                                    }
                                }
                            },
                            dynamicColor = dynamicColor,
                            onDynamicColorChange = { enabled ->
                                scope.launch {
                                    try {
                                        settingsRepo.setDynamicColor(enabled)
                                    } catch (e: java.io.IOException) {
                                        android.util.Log.w("MathXRayApp", "Failed to write dynamic color", e)
                                    }
                                }
                            },
                            digitRange = digitRange,
                            onDigitRangeChange = { range ->
                                scope.launch {
                                    try {
                                        settingsRepo.setDigitRange(range)
                                    } catch (e: java.io.IOException) {
                                        android.util.Log.w("MathXRayApp", "Failed to write digit range", e)
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

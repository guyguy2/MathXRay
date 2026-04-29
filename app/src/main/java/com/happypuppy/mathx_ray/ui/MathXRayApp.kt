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
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.data.AppSettings
import com.happypuppy.mathx_ray.data.SettingsRepository
import com.happypuppy.mathx_ray.domain.ThemeMode
import com.happypuppy.mathx_ray.ui.screens.AdditionScreen
import com.happypuppy.mathx_ray.ui.screens.SettingsScreen
import com.happypuppy.mathx_ray.ui.screens.SubtractionScreen
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathXRayApp(windowSizeClass: WindowSizeClass) {
    val context = LocalContext.current
    val settingsRepo = remember(context) { SettingsRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val settings by settingsRepo.settings.collectAsState(initial = AppSettings())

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

    LaunchedEffect(digitRange) {
        val max = digitRange.max
        val min = digitRange.min
        val newSubTop = subTopInput.coerceIn(min, max)
        val newSubBottom = subBottomInput.coerceIn(0, newSubTop)
        if (newSubTop != subTopInput || newSubBottom != subBottomInput) {
            subTopInput = newSubTop
            subBottomInput = newSubBottom
            subStep = 0
        }
        val newAddTop = addTopInput.coerceIn(min, max)
        val newAddBottom = addBottomInput.coerceIn(0, max)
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
            val max = digitRange.max
            val min = digitRange.min
            when (selectedTab) {
                0 -> {
                    val t = Random.nextInt(min, max + 1)
                    val b = Random.nextInt(0, t)
                    subTopInput = t
                    subBottomInput = b
                    subStep = 0
                }
                1 -> {
                    val primary = Random.nextInt(min, max + 1)
                    val secondaryMin = (min / 10).coerceAtLeast(1)
                    val secondary = Random.nextInt(secondaryMin, max + 1)
                    if (Random.nextBoolean()) {
                        addTopInput = primary
                        addBottomInput = secondary
                    } else {
                        addTopInput = secondary
                        addBottomInput = primary
                    }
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
                        Column {
                            Text(
                                text = stringResource(R.string.app_title),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                            )
                            Text(
                                text = tabName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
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

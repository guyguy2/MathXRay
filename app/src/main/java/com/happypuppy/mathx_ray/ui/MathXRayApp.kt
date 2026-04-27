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
import com.happypuppy.mathx_ray.data.AppSettings
import com.happypuppy.mathx_ray.data.SettingsRepository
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
    var addTopInput by rememberSaveable { mutableIntStateOf(256) }
    var addBottomInput by rememberSaveable { mutableIntStateOf(378) }

    val isDark = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    LaunchedEffect(digitRange) {
        val max = digitRange.max
        subTopInput = subTopInput.coerceIn(1, max)
        subBottomInput = subBottomInput.coerceAtMost(subTopInput)
        addTopInput = addTopInput.coerceIn(1, max)
        addBottomInput = addBottomInput.coerceAtMost(max)
    }

    val saveableStateHolder = rememberSaveableStateHolder()

    val tabName = when (selectedTab) {
        0 -> "Subtraction"
        1 -> "Addition"
        else -> "Settings"
    }

    val onRandomize = {
        val max = digitRange.max
        val min = digitRange.min
        when (selectedTab) {
            0 -> {
                val t = Random.nextInt(min, max + 1)
                val b = Random.nextInt(0, t)
                subTopInput = t
                subBottomInput = b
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
            }
            else -> {}
        }
    }

    val onResetDefaults = {
        scope.launch { settingsRepo.resetAll() }
        subTopInput = 423
        subBottomInput = 156
        addTopInput = 256
        addBottomInput = 378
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
                                text = "Math X-Ray",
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
                                Icon(Icons.Rounded.Casino, contentDescription = "Randomize")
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
                        label = { Text("Subtract") },
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        label = { Text("Add") },
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                        label = { Text("Settings") },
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
                            onTopChange = { newTop ->
                                val t = newTop.coerceIn(1, digitRange.max)
                                subTopInput = t
                                if (subBottomInput > t) subBottomInput = t
                            },
                            onBottomChange = { newBottom ->
                                subBottomInput = newBottom.coerceIn(0, subTopInput)
                            },
                        )
                        1 -> AdditionScreen(
                            windowSizeClass = windowSizeClass,
                            topInput = addTopInput,
                            bottomInput = addBottomInput,
                            onTopChange = { addTopInput = it.coerceIn(1, digitRange.max) },
                            onBottomChange = { addBottomInput = it.coerceIn(0, digitRange.max) },
                        )
                        else -> SettingsScreen(
                            themeMode = themeMode,
                            onThemeModeChange = { mode -> scope.launch { settingsRepo.setThemeMode(mode) } },
                            dynamicColor = dynamicColor,
                            onDynamicColorChange = { enabled -> scope.launch { settingsRepo.setDynamicColor(enabled) } },
                            digitRange = digitRange,
                            onDigitRangeChange = { range -> scope.launch { settingsRepo.setDigitRange(range) } },
                            onResetDefaults = onResetDefaults,
                        )
                    }
                }
            }
        }
    }
}

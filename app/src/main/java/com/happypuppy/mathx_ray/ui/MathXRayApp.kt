package com.happypuppy.mathx_ray.ui

import android.app.UiModeManager
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private const val MEDIUM_WIDTH_DP = 600

private val tabs = listOf(
    Icons.Rounded.Remove to R.string.tab_subtract_label,
    Icons.Rounded.Add to R.string.tab_add_label,
    Icons.Rounded.Settings to R.string.tab_settings,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathXRayApp(initialSettings: AppSettings? = null) {
    val context = LocalContext.current
    val settingsRepo = remember(context) { SettingsRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()
    // MainActivity passes the already-read first value as initialSettings, so normally this is
    // non-null from the first frame and the saved theme applies immediately. It is null only if
    // that read timed out or failed; then it stays null until DataStore emits, so the range-fit
    // effect below does not run against the defaults and discard a restored problem before the
    // persisted range is known.
    val loadedSettings by settingsRepo.settings.collectAsStateWithLifecycle(initialValue = initialSettings)
    val settings = loadedSettings ?: AppSettings()

    val themeMode = settings.themeMode
    val dynamicColor = settings.dynamicColor
    val digitRange = settings.digitRange
    val wide = LocalConfiguration.current.screenWidthDp >= MEDIUM_WIDTH_DP

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var subTopInput by rememberSaveable { mutableIntStateOf(423) }
    var subBottomInput by rememberSaveable { mutableIntStateOf(156) }
    var subStep by rememberSaveable { mutableIntStateOf(0) }
    var addTopInput by rememberSaveable { mutableIntStateOf(256) }
    var addBottomInput by rememberSaveable { mutableIntStateOf(378) }
    var addStep by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    val isDark = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    // Android uses the persisted app override before the next cold-start splash is drawn.
    LaunchedEffect(loadedSettings?.themeMode) {
        val nightMode = when (loadedSettings?.themeMode) {
            ThemeMode.System -> UiModeManager.MODE_NIGHT_AUTO // Clears the app override.
            ThemeMode.Light -> UiModeManager.MODE_NIGHT_NO
            ThemeMode.Dark -> UiModeManager.MODE_NIGHT_YES
            null -> return@LaunchedEffect
        }
        context.getSystemService(UiModeManager::class.java)?.setApplicationNightMode(nightMode)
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
                if (!wide) {
                    TopAppBar(
                        title = {
                            Text(
                                text = stringResource(
                                    R.string.app_tab_title, stringResource(R.string.app_title), tabName,
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                            )
                        },
                        actions = {
                            if (selectedTab != 2) RandomizeButton(onRandomize)
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                    )
                }
            },
            bottomBar = {
                if (!wide) {
                    Column {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        )
                        NavigationBar {
                            tabs.forEachIndexed { index, (icon, label) ->
                                NavigationBarItem(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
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
                        header = if (selectedTab != 2) { { RandomizeButton(onRandomize) } } else null,
                    ) {
                        tabs.forEachIndexed { index, (icon, label) ->
                            NavigationRailItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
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
                            },
                            onBottomChange = { newBottom ->
                                subBottomInput = newBottom.coerceIn(0, subTopInput)
                                subStep = 0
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
                            },
                            onBottomChange = {
                                addBottomInput = it.coerceIn(0, digitRange.max)
                                addStep = 0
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
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RandomizeButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.Rounded.Casino, contentDescription = stringResource(R.string.action_randomize))
    }
}

private fun CoroutineScope.writeSetting(name: String, update: suspend () -> Unit) {
    launch {
        try {
            update()
        } catch (e: IOException) {
            Log.w("MathXRayApp", "Failed to write $name", e)
        }
    }
}

package com.happypuppy.mathx_ray.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

private const val MEDIUM_HEIGHT_DP = 480
private const val LARGE_FONT_SCALE = 1.5f
private val SideBySideMinWidth = 600.dp
private val LargeFontSideBySideMinWidth = 840.dp

@Composable
fun LessonScaffold(
    wide: Boolean,
    inputCard: @Composable () -> Unit,
    numericalView: @Composable (Modifier) -> Unit,
    drawingView: @Composable (Modifier) -> Unit,
    bottomBar: @Composable () -> Unit,
    celebrateFinish: Boolean = false,
    celebrateKey: Any? = null,
) {
    val largeFont = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
    val sideBySideMinWidth = if (largeFont) LargeFontSideBySideMinWidth else SideBySideMinWidth
    val content: @Composable ColumnScope.() -> Unit = {
        inputCard()
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (wide && maxWidth >= sideBySideMinWidth) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    numericalView(Modifier.weight(1f))
                    drawingView(Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    numericalView(Modifier.fillMaxWidth())
                    drawingView(Modifier.fillMaxWidth())
                }
            }
        }
    }

    val compactHeight = LocalConfiguration.current.screenHeightDp < MEDIUM_HEIGHT_DP || largeFont
    Box(modifier = Modifier.fillMaxSize()) {
        if (compactHeight) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    content = content,
                )
                bottomBar()
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize().imePadding(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = bottomBar,
            ) { pad ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(pad)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    content = content,
                )
            }
        }
        FinishConfetti(
            active = celebrateFinish,
            burstKey = celebrateKey,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

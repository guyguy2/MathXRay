package com.happypuppy.mathx_ray.ui.components

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.unit.dp

@Composable
fun LessonScaffold(
    wide: Boolean,
    compactHeight: Boolean,
    inputCard: @Composable () -> Unit,
    numericalView: @Composable (Modifier) -> Unit,
    drawingView: @Composable (Modifier) -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    val content: @Composable ColumnScope.() -> Unit = {
        inputCard()
        if (wide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                numericalView(Modifier.weight(1f))
                drawingView(Modifier.weight(1f))
            }
        } else {
            numericalView(Modifier.fillMaxWidth())
            drawingView(Modifier.fillMaxWidth())
        }
    }

    if (compactHeight) {
        // Short window (landscape phone): a pinned panel would leave no room for the views,
        // so the panel scrolls with the content instead.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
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
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content,
            )
        }
    }
}

package com.happypuppy.mathx_ray.ui.components

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.sticker_first_spark_desc
import com.happypuppy.mathx_ray.resources.sticker_first_spark_title
import com.happypuppy.mathx_ray.resources.sticker_five_star_desc
import com.happypuppy.mathx_ray.resources.sticker_five_star_title
import com.happypuppy.mathx_ray.resources.sticker_quiz_champ_desc
import com.happypuppy.mathx_ray.resources.sticker_quiz_champ_title
import com.happypuppy.mathx_ray.resources.sticker_quiz_starter_desc
import com.happypuppy.mathx_ray.resources.sticker_quiz_starter_title
import com.happypuppy.mathx_ray.resources.sticker_regroup_rookie_desc
import com.happypuppy.mathx_ray.resources.sticker_regroup_rookie_title
import com.happypuppy.mathx_ray.resources.sticker_ten_star_desc
import com.happypuppy.mathx_ray.resources.sticker_ten_star_title
import com.happypuppy.mathx_ray.resources.sticker_thousand_builder_desc
import com.happypuppy.mathx_ray.resources.sticker_thousand_builder_title
import com.happypuppy.mathx_ray.resources.sticker_zero_hero_desc
import com.happypuppy.mathx_ray.resources.sticker_zero_hero_title
import com.happypuppy.mathx_ray.resources.stickers_close
import com.happypuppy.mathx_ray.resources.stickers_locked_label
import com.happypuppy.mathx_ray.resources.stickers_progress
import com.happypuppy.mathx_ray.resources.stickers_title
import com.happypuppy.mathx_ray.resources.stickers_unlocked_label

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.happypuppy.mathx_ray.domain.MathSticker
import com.happypuppy.mathx_ray.ui.theme.Blue400
import com.happypuppy.mathx_ray.ui.theme.Blue700
import com.happypuppy.mathx_ray.ui.theme.Emerald500
import com.happypuppy.mathx_ray.ui.theme.Emerald700
import com.happypuppy.mathx_ray.ui.theme.Gold400
import com.happypuppy.mathx_ray.ui.theme.Indigo400
import com.happypuppy.mathx_ray.ui.theme.Indigo700
import com.happypuppy.mathx_ray.ui.theme.LocalIsDarkTheme
import com.happypuppy.mathx_ray.ui.theme.Orange500
import com.happypuppy.mathx_ray.ui.theme.Orange700
import com.happypuppy.mathx_ray.ui.theme.Pink400
import com.happypuppy.mathx_ray.ui.theme.Rose700
import com.happypuppy.mathx_ray.ui.theme.SunnyAmber700

@Composable
internal fun MathSticker.localizedTitle(): String = stringResource(
    when (this) {
        MathSticker.FirstSpark -> Res.string.sticker_first_spark_title
        MathSticker.RegroupRookie -> Res.string.sticker_regroup_rookie_title
        MathSticker.ZeroHero -> Res.string.sticker_zero_hero_title
        MathSticker.ThousandBuilder -> Res.string.sticker_thousand_builder_title
        MathSticker.QuizStarter -> Res.string.sticker_quiz_starter_title
        MathSticker.FiveStarSolver -> Res.string.sticker_five_star_title
        MathSticker.QuizChamp -> Res.string.sticker_quiz_champ_title
        MathSticker.TenStarMaster -> Res.string.sticker_ten_star_title
    },
)

@Composable
private fun MathSticker.localizedDescription(): String = stringResource(
    when (this) {
        MathSticker.FirstSpark -> Res.string.sticker_first_spark_desc
        MathSticker.RegroupRookie -> Res.string.sticker_regroup_rookie_desc
        MathSticker.ZeroHero -> Res.string.sticker_zero_hero_desc
        MathSticker.ThousandBuilder -> Res.string.sticker_thousand_builder_desc
        MathSticker.QuizStarter -> Res.string.sticker_quiz_starter_desc
        MathSticker.FiveStarSolver -> Res.string.sticker_five_star_desc
        MathSticker.QuizChamp -> Res.string.sticker_quiz_champ_desc
        MathSticker.TenStarMaster -> Res.string.sticker_ten_star_desc
    },
)

internal fun MathSticker.accentColor(darkTheme: Boolean): Color = if (darkTheme) {
    when (this) {
        MathSticker.FirstSpark -> Gold400
        MathSticker.RegroupRookie -> Emerald500
        MathSticker.ZeroHero -> Blue400
        MathSticker.ThousandBuilder -> Indigo400
        MathSticker.QuizStarter -> Orange500
        MathSticker.FiveStarSolver -> Pink400
        MathSticker.QuizChamp -> Gold400
        MathSticker.TenStarMaster -> Emerald500
    }
} else {
    when (this) {
        MathSticker.FirstSpark -> SunnyAmber700
        MathSticker.RegroupRookie -> Emerald700
        MathSticker.ZeroHero -> Blue700
        MathSticker.ThousandBuilder -> Indigo700
        MathSticker.QuizStarter -> Orange700
        MathSticker.FiveStarSolver -> Rose700
        MathSticker.QuizChamp -> SunnyAmber700
        MathSticker.TenStarMaster -> Emerald700
    }
}

@Composable
fun StickerTrayDialog(
    unlockedIds: Set<String>,
    solvedCount: Int,
    onDismiss: () -> Unit,
) {
    val allStickers = MathSticker.entries
    val unlockedCount = allStickers.count { it.id in unlockedIds }

    val parentDensity = LocalDensity.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        CompositionLocalProvider(LocalDensity provides parentDensity) {
            Surface(
                modifier = Modifier
                    .padding(16.dp)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(Res.string.stickers_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.semantics { heading() },
                            )
                            Text(
                                text = stringResource(
                                    Res.string.stickers_progress,
                                    unlockedCount,
                                    allStickers.size,
                                    solvedCount,
                                ),
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                    }

                    val singleColumn = LocalDensity.current.fontScale >= 1.5f
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (singleColumn) {
                            for (sticker in allStickers) {
                                StickerCard(
                                    sticker = sticker,
                                    unlocked = sticker.id in unlockedIds,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        } else {
                            for (pair in allStickers.chunked(2)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    for (sticker in pair) {
                                        StickerCard(
                                            sticker = sticker,
                                            unlocked = sticker.id in unlockedIds,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(Res.string.stickers_close))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StickerCard(
    sticker: MathSticker,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier.semantics(mergeDescendants = true) {},
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) colors.surfaceContainerLow else colors.surfaceContainer,
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (unlocked) colors.primary.copy(alpha = 0.5f) else colors.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            StickerEmblem(
                accent = sticker.accentColor(darkTheme = LocalIsDarkTheme.current),
                unlocked = unlocked,
                outlineFallback = colors.outline,
            )
            Text(
                text = sticker.localizedTitle(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (unlocked) colors.onSurface else colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Text(
                text = sticker.localizedDescription(),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Surface(
                shape = CircleShape,
                color = if (unlocked) colors.secondaryContainer else colors.surfaceContainerHighest,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (unlocked) colors.onSecondaryContainer else colors.onSurfaceVariant,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = stringResource(
                            if (unlocked) Res.string.stickers_unlocked_label else Res.string.stickers_locked_label,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (unlocked) colors.onSecondaryContainer else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun StickerEmblem(
    accent: Color,
    unlocked: Boolean,
    outlineFallback: Color,
) {
    Canvas(modifier = Modifier.size(40.dp)) {
        val r = size.minDimension / 2f - 2.dp.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)
        if (unlocked) {
            drawCircle(color = accent.copy(alpha = 0.22f), radius = r, center = center)
            drawCircle(color = accent, radius = r * 0.86f, center = center, style = Stroke(width = 2.dp.toPx()))
            val star = Path().apply {
                moveTo(center.x, center.y - r * 0.56f)
                lineTo(center.x + r * 0.20f, center.y - r * 0.16f)
                lineTo(center.x + r * 0.56f, center.y)
                lineTo(center.x + r * 0.20f, center.y + r * 0.16f)
                lineTo(center.x, center.y + r * 0.56f)
                lineTo(center.x - r * 0.20f, center.y + r * 0.16f)
                lineTo(center.x - r * 0.56f, center.y)
                lineTo(center.x - r * 0.20f, center.y - r * 0.16f)
                close()
            }
            drawPath(star, color = accent)
        } else {
            drawCircle(
                color = outlineFallback.copy(alpha = 0.5f),
                radius = r * 0.82f,
                center = center,
                style = Stroke(width = 1.6.dp.toPx()),
            )
            drawCircle(
                color = outlineFallback.copy(alpha = 0.25f),
                radius = r * 0.35f,
                center = center,
            )
        }
    }
}

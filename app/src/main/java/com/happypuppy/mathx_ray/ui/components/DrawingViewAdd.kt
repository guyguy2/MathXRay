package com.happypuppy.mathx_ray.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.domain.AdditionDisplayState
import com.happypuppy.mathx_ray.domain.AdditionStage
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.additionDisplayState
import com.happypuppy.mathx_ray.domain.drawingSummary
import com.happypuppy.mathx_ray.ui.theme.Blue400
import com.happypuppy.mathx_ray.ui.theme.Blue600
import com.happypuppy.mathx_ray.ui.theme.Emerald500
import com.happypuppy.mathx_ray.ui.theme.Emerald700
import com.happypuppy.mathx_ray.ui.theme.Indigo500
import com.happypuppy.mathx_ray.ui.theme.Indigo700
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import com.happypuppy.mathx_ray.ui.theme.PlaceColumnLabel
import com.happypuppy.mathx_ray.ui.theme.Orange500
import com.happypuppy.mathx_ray.ui.theme.Orange700

@Composable
fun DrawingViewAdd(
    state: AdditionDisplayState,
    digitRange: DigitRange,
    modifier: Modifier = Modifier,
) {
    val a = state.top
    val b = state.bottom
    val carriedToTens = state.carriedToTens
    val carriedToHundreds = state.carriedToHundreds
    val carriedToThousands = state.carriedToThousands
    val showHundreds = digitRange == DigitRange.Three ||
        carriedToHundreds > 0 || a.hundreds + b.hundreds > 0
    val showTens = digitRange != DigitRange.One ||
        carriedToTens > 0 || a.tens + b.tens > 0

    val description = drawingDescription(state.drawingSummary(digitRange))

    Card(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(3.dp, MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                Text(stringResource(R.string.label_proof_drawing), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 320.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(8.dp),
            ) {
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    if (carriedToThousands > 0) {
                        PlaceColumn(stringResource(R.string.label_place_thousands), divider = true) {
                            ThousandsCol(carriedToThousands)
                        }
                    }
                    if (showHundreds) {
                        PlaceColumn(stringResource(R.string.label_place_hundreds), divider = true) {
                            HundredsCol(a.hundreds, b.hundreds, carriedToHundreds)
                        }
                    }
                    if (showTens) {
                        PlaceColumn(stringResource(R.string.label_place_tens), divider = true) {
                            TensCol(a.tens, b.tens, carriedToTens)
                        }
                    }
                    PlaceColumn(stringResource(R.string.label_place_ones), divider = false) {
                        OnesCol(a.ones, b.ones)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceColumn(label: String, divider: Boolean, content: @Composable () -> Unit) {
    Row(modifier = Modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier.widthIn(min = 56.dp).fillMaxHeight().padding(horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                label,
                style = PlaceColumnLabel,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            content()
        }
        if (divider) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outline),
            )
        }
    }
}

@Composable
private fun OnesCol(topCount: Int, bottomCount: Int) {
    val total = topCount + bottomCount
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val rows = (total + 4) / 5
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (c in 0 until 5) {
                    val i = r * 5 + c
                    if (i >= total) break
                    val isFromBottom = i >= topCount
                    OneDot(color = Orange500, stroke = Orange700, faded = isFromBottom)
                }
            }
        }
    }
}

@Composable
private fun TensCol(topCount: Int, bottomCount: Int, carriedIn: Int) {
    val regular = topCount + bottomCount
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val rows = (regular + 4) / 5
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (c in 0 until 5) {
                    val i = r * 5 + c
                    if (i >= regular) break
                    val isFromBottom = i >= topCount
                    TenStick(faded = isFromBottom)
                }
            }
        }
        if (carriedIn > 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (i in 0 until carriedIn) {
                    TenStick(faded = false, carried = true)
                }
            }
        }
    }
}

@Composable
private fun HundredsCol(topCount: Int, bottomCount: Int, carriedIn: Int) {
    val regular = topCount + bottomCount
    Column(verticalArrangement = Arrangement.spacedBy(3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val rows = (regular + 1) / 2
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (c in 0 until 2) {
                    val i = r * 2 + c
                    if (i >= regular) break
                    val isFromBottom = i >= topCount
                    HundredBlockAdd(faded = isFromBottom)
                }
            }
        }
        if (carriedIn > 0) {
            for (i in 0 until carriedIn) {
                HundredBlockAdd(faded = false, carried = true)
            }
        }
    }
}

@Composable
private fun ThousandsCol(count: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        for (i in 0 until count) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(Indigo500, RoundedCornerShape(4.dp))
                    .border(1.5.dp, Indigo700, RoundedCornerShape(4.dp)),
            )
        }
    }
}

@Composable
private fun OneDot(color: Color, stroke: Color, faded: Boolean) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .background(color, CircleShape)
            .border(1.dp, stroke, CircleShape)
            .alpha(if (faded) 0.55f else 1f),
    )
}

@Composable
private fun TenStick(faded: Boolean, carried: Boolean = false) {
    Box(
        modifier = Modifier
            .width(5.dp)
            .height(40.dp)
            .background(Emerald500, RoundedCornerShape(3.dp))
            .border(if (carried) 1.5.dp else 1.dp, if (carried) Indigo700 else Emerald700, RoundedCornerShape(3.dp))
            .alpha(if (faded) 0.55f else 1f),
    )
}

@Composable
private fun HundredBlockAdd(faded: Boolean, carried: Boolean = false) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .background(Blue400, RoundedCornerShape(3.dp))
            .border(if (carried) 1.5.dp else 1.dp, if (carried) Indigo700 else Blue600, RoundedCornerShape(3.dp))
            .alpha(if (faded) 0.55f else 1f),
    )
}

@Preview(showBackground = true, widthDp = 480, heightDp = 520)
@Preview(name = "font scale 2.0", showBackground = true, fontScale = 2f, widthDp = 480)
@Preview(name = "landscape phone", showBackground = true, device = "spec:width=891dp,height=411dp")
@Composable
private fun DrawingViewAddPreview() {
    MathXRayTheme(dynamicColor = false) {
        val state = additionDisplayState(256, 378, AdditionStage.Finish)
        DrawingViewAdd(state, DigitRange.Three, modifier = Modifier.padding(16.dp))
    }
}

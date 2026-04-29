package com.happypuppy.mathx_ray.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme

@Composable
fun InputCard(
    top: Int,
    bottom: Int,
    onTopChange: (Int) -> Unit,
    onBottomChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    separator: String = stringResource(R.string.separator_subtract),
    topMin: Int = 1,
    topMax: Int = 999,
    bottomMin: Int = 0,
    bottomMax: Int = top,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NumField(
                value = top,
                onChange = { onTopChange(it.coerceIn(topMin, topMax)) },
                label = stringResource(R.string.input_label_top),
                modifier = Modifier.weight(1f),
            )
            Text(separator, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            NumField(
                value = bottom,
                onChange = { onBottomChange(it.coerceIn(bottomMin, bottomMax)) },
                label = stringResource(R.string.input_label_bottom),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun NumField(value: Int, onChange: (Int) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value.toString(),
        onValueChange = { s ->
            val n = s.filter { it.isDigit() }.take(3).toIntOrNull() ?: 0
            onChange(n)
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = MaterialTheme.typography.headlineMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black,
            fontSize = 22.sp,
            textAlign = TextAlign.Center,
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    )
}

@Preview(showBackground = true, widthDp = 600)
@Composable
private fun InputCardPreview() {
    MathXRayTheme(dynamicColor = false) {
        InputCard(423, 156, {}, {}, modifier = Modifier.padding(16.dp))
    }
}

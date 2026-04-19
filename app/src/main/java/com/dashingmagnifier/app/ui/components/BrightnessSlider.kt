package com.dashingmagnifier.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BrightnessSlider(
    exposureCompensation: Int,
    minExposure: Int,
    maxExposure: Int,
    onExposureChange: (Int) -> Unit,
    onResetExposure: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.WbSunny,
            contentDescription = "Brightness",
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Slider(
            value = exposureCompensation.toFloat(),
            onValueChange = { onExposureChange(it.toInt()) },
            valueRange = minExposure.toFloat()..maxExposure.toFloat(),
            steps = (maxExposure - minExposure - 1).coerceAtLeast(0),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )
        Text(
            text = if (exposureCompensation >= 0) "+$exposureCompensation" else "$exposureCompensation",
            style = MaterialTheme.typography.labelMedium,
            color = if (exposureCompensation != 0) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clickable(enabled = exposureCompensation != 0) { onResetExposure() },
        )
    }
}

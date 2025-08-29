package com.example.myapplication.presentation.components.molecules

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.example.myapplication.presentation.components.atoms.TemperatureDisplay
import com.example.myapplication.util.formatDateTime
import java.util.Date

@Composable
fun TemperatureWithTimestamp(
    temperature: Double,
    timestamp: Date,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End
    ) {
        TemperatureDisplay(temperature = temperature)
        Text(
            text = formatDateTime(timestamp),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

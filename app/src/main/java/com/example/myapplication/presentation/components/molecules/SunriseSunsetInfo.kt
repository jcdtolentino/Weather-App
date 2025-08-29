package com.example.myapplication.presentation.components.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.presentation.components.atoms.SunIcon
import com.example.myapplication.ui.theme.SunriseEnd
import com.example.myapplication.ui.theme.SunriseStart
import com.example.myapplication.util.formatTime

@Composable
fun SunriseSunsetInfo(
    sunrise: Long,
    sunset: Long,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        SunTimeInfo(
            icon = Icons.Default.WbSunny,
            label = stringResource(R.string.sunrise),
            time = formatTime(sunrise),
            tint = SunriseStart
        )
        
        SunTimeInfo(
            icon = Icons.Default.Nightlight,
            label = stringResource(R.string.sunset),
            time = formatTime(sunset),
            tint = SunriseEnd
        )
    }
}

@Composable
private fun SunTimeInfo(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    time: String,
    tint: androidx.compose.ui.graphics.Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        SunIcon(
            icon = icon,
            tint = tint,
            contentDescription = label
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = time,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

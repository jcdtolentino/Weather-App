package com.example.myapplication.presentation.components.atoms

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun SunIcon(
    icon: ImageVector,
    tint: Color,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    Icon(
        icon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(24.dp)
    )
}

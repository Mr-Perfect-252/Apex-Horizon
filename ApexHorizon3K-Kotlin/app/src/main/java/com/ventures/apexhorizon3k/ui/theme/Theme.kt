package com.ventures.apexhorizon3k.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object ApexColors {
    val DeepNight = Color(0xFF090D16)
    val HudGlass = Color(0xCC0F172A)
    val F1Crimson = Color(0xFFEF4444)
    val BikeElectric = Color(0xFF0EA5E9)
    val DrsGreen = Color(0xFF10B981)
    val TunnelAmber = Color(0xFFF59E0B)
    val ObbyCyan = Color(0xFF22D3EE)
    val TextMuted = Color(0xFF94A3B8)
}

private val ApexDarkScheme = darkColorScheme(
    primary = ApexColors.F1Crimson,
    secondary = ApexColors.BikeElectric,
    tertiary = ApexColors.DrsGreen,
    background = ApexColors.DeepNight,
    surface = Color(0xFF1E293B)
)

@Composable
fun ApexHorizonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ApexDarkScheme,
        content = content
    )
}

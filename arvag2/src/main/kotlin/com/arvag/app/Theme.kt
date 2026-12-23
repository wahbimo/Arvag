package com.arvag.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val Ocean = Color(0xFF0A4B45)
val Seafoam = Color(0xFFD8EDE6)
val Sand = Color(0xFFF5F5EF)

private val Light = lightColorScheme(
    primary = Ocean, onPrimary = Color.White, primaryContainer = Seafoam,
    onPrimaryContainer = Color(0xFF0B3D38), secondary = Color(0xFF426A65),
    secondaryContainer = Color(0xFFE0ECE7), background = Sand, surface = Color.White,
    onSurface = Color(0xFF172925), onBackground = Color(0xFF172925),
    surfaceVariant = Color(0xFFE4EBE4), outline = Color(0xFF899F94)
)
private val Dark = darkColorScheme(
    primary = Color(0xFF98D4C5), onPrimary = Color(0xFF063D37),
    primaryContainer = Color(0xFF145C52), onPrimaryContainer = Color(0xFFDEF4ED),
    secondary = Color(0xFFA9CCC1), background = Color(0xFF101D19),
    surface = Color(0xFF182A25), onSurface = Color(0xFFE5EEE8)
)
@Composable
fun ArvagTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(26.dp)
        ),
        content = content
    )
}

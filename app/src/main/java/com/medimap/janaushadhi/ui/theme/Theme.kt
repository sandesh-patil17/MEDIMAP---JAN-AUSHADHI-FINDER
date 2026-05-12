package com.medimap.janaushadhi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Brand Colours ──────────────────────────────────────────────────────────
val Teal700    = Color(0xFF00796B)
val Teal900    = Color(0xFF004D40)
val TealLight  = Color(0xFFB2DFDB)
val Amber700   = Color(0xFFFF8F00)
val AmberLight = Color(0xFFFFF8E1)
val Green600   = Color(0xFF43A047)
val Red600     = Color(0xFFE53935)
val BgGrey     = Color(0xFFF5F5F5)
val CardWhite  = Color(0xFFFFFFFF)
val TextDark   = Color(0xFF212121)
val TextGrey   = Color(0xFF757575)

private val LightColors = lightColorScheme(
    primary          = Teal700,
    onPrimary        = Color.White,
    primaryContainer = TealLight,
    onPrimaryContainer = Teal900,
    secondary        = Amber700,
    onSecondary      = Color.White,
    secondaryContainer = AmberLight,
    onSecondaryContainer = Color(0xFF4E2600),
    background       = BgGrey,
    onBackground     = TextDark,
    surface          = CardWhite,
    onSurface        = TextDark,
    error            = Red600,
    onError          = Color.White,
)

@Composable
fun JanAushadhiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography  = Typography,
        content     = content
    )
}

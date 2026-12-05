package org.helium.tv.browser.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object RadionColors {
    // Deep Slate / Charcoal Tonal Surfaces (No pure #000000 black)
    val SlateBackground = Color(0xFF0F1117)
    val ElevatedPill = Color(0xFF1C1F2B)
    val ElevatedPillFrosted = Color(0xFF1C1F2B).copy(alpha = 0.85f)

    val BackgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F1117), // Deep Slate Charcoal
            Color(0xFF131722), // Elevated Midnight Slate
            Color(0xFF0F1117)
        )
    )

    // Liquid Glass Surface Gradient (85% Frosted Slate Sheen)
    val GlassSurfaceGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF232736).copy(alpha = 0.88f),
            Color(0xFF1C1F2B).copy(alpha = 0.85f)
        )
    )

    val GlassSurfaceHoverGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF2A2F42).copy(alpha = 0.92f),
            Color(0xFF1F2331).copy(alpha = 0.88f)
        )
    )

    val GlassSurfaceActiveGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF242B3D).copy(alpha = 0.94f),
            Color(0xFF1C1F2B).copy(alpha = 0.90f)
        )
    )

    // Subtle 1.dp Translucent Gradient Borders
    val GlassBorderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.18f),
            Color.White.copy(alpha = 0.12f),
            Color.White.copy(alpha = 0.06f)
        )
    )

    val GlassBorderFocusedBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF38BDF8).copy(alpha = 0.85f),
            Color(0xFFA78BFA).copy(alpha = 0.75f),
            Color(0xFF38BDF8).copy(alpha = 0.45f)
        )
    )

    val GlassDarkSurface = Color(0xFF1C1F2B).copy(alpha = 0.85f)
    val GlassDarkBorder = Color.White.copy(alpha = 0.12f)

    // Flat fallbacks
    val GlassSurface = Color(0xFF1C1F2B).copy(alpha = 0.85f)
    val GlassSurfaceHover = Color(0xFF262A3A).copy(alpha = 0.90f)
    val GlassSurfaceActive = Color(0x4D38BDF8)

    val GlassBorder = Color.White.copy(alpha = 0.12f)
    val GlassBorderFocused = Color(0xFF38BDF8)

    // Flagship Gemini / Arc Radiant Accents
    val AccentCyan = Color(0xFF38BDF8)
    val AccentPurple = Color(0xFFA78BFA)
    val AccentPink = Color(0xFFF472B6)
    val AccentGreen = Color(0xFF34D399)
    val AccentAmber = Color(0xFFFBBF24)
    val AccentCoral = Color(0xFFF87171)

    val GlowCyan = Color(0x3338BDF8)
    val GlowPurple = Color(0x33A78BFA)

    // High Contrast Clean Typography
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xB3F8FAFC)
    val TextTertiary = Color(0x73F8FAFC)
    val TextAccent = Color(0xFF38BDF8)
}

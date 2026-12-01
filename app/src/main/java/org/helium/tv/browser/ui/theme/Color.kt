package org.helium.tv.browser.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object RadionColors {
    // Deep Cosmic OLED Wallpaper with Ambient Nebular Tones
    val BackgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF030712), // Deep Cosmic Black
            Color(0xFF070E22), // Midnight Sapphire
            Color(0xFF05101E)  // Deep Aurora Navy
        )
    )

    // Liquid Glass Surface Gradient (Reflective Frosted Sheen)
    val GlassSurfaceGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0x26FFFFFF), // Top specular reflection
            Color(0x0EFFFFFF)  // Bottom translucent depth
        )
    )

    val GlassSurfaceHoverGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0x38FFFFFF),
            Color(0x1AFFFFFF)
        )
    )

    val GlassSurfaceActiveGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0x3800E5FF),
            Color(0x1A9D4EDD)
        )
    )

    // Dual-Tone Light-Angle Border Gradients (Mimics light hitting glass bevels)
    val GlassBorderBrush = Brush.linearGradient(
        colors = listOf(
            Color(0x59FFFFFF), // Bright top-left edge highlight
            Color(0x1FFFFFFF), // Mid tone
            Color(0x0DFFFFFF)  // Subtle bottom-right shadow edge
        )
    )

    val GlassBorderFocusedBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF00E5FF), // Neon Cyan specular highlight
            Color(0xFF7928CA), // Electric Violet
            Color(0xFFFF0080)  // Cyber Magenta
        )
    )

    val GlassDarkSurface = Color(0xE0070D1A) // For floating sheets & omnibox
    val GlassDarkBorder = Color(0x33475569)

    // Flat colors for fallbacks & accents
    val GlassSurface = Color(0x20FFFFFF)
    val GlassSurfaceHover = Color(0x33FFFFFF)
    val GlassSurfaceActive = Color(0x4D00E5FF)

    val GlassBorder = Color(0x33FFFFFF)
    val GlassBorderFocused = Color(0xFF00E5FF)

    // Radiant Accent Palette
    val AccentCyan = Color(0xFF00E5FF)
    val AccentPurple = Color(0xFFB388FF)
    val AccentPink = Color(0xFFFF4081)
    val AccentGreen = Color(0xFF00E676)
    val AccentAmber = Color(0xFFFFD600)
    val AccentCoral = Color(0xFFFF5252)

    val GlowCyan = Color(0x4D00E5FF)
    val GlowPurple = Color(0x4DB388FF)

    // High Contrast Glass Typography
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xA6F8FAFC)
    val TextTertiary = Color(0x66F8FAFC)
    val TextAccent = Color(0xFF38BDF8)
}

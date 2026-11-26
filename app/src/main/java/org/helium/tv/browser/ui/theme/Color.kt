package org.helium.tv.browser.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object RadionColors {
    // Cosmic OLED Wallpaper Gradients
    val BackgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF030712), // Deep Cosmic Black
            Color(0xFF080E24), // Midnight Sapphire
            Color(0xFF06101E)  // Deep Aurora Navy
        )
    )

    val GlassSurface = Color(0x24FFFFFF)
    val GlassSurfaceHover = Color(0x38FFFFFF)
    val GlassSurfaceActive = Color(0x4D00E5FF)

    val GlassBorder = Color(0x33FFFFFF)
    val GlassBorderFocused = Color(0xFF00E5FF) // Neon Cyan Glow

    val AccentCyan = Color(0xFF00E5FF)
    val AccentPurple = Color(0xFFB388FF)
    val AccentGreen = Color(0xFF00E676)
    val AccentAmber = Color(0xFFFFD600)
    val AccentCoral = Color(0xFFFF5252)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0x99F8FAFC)
    val TextTertiary = Color(0x66F8FAFC)
}

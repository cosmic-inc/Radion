package org.helium.tv.browser.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * High-performance Liquid Glass Modifier with Specular Light Bevels & Depth.
 * Emulates frosted glass aesthetics (Opera One / visionOS) while staying
 * backwards-compatible with custom flat surface/border color overrides.
 */
@Composable
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(24.dp),
    isFocused: Boolean = false,
    focusedScale: Float = 1.05f,
    surfaceColor: Color? = null,
    borderColor: Color? = null,
    focusedBorderColor: Color? = null,
    surfaceGradient: Brush = RadionColors.GlassSurfaceGradient,
    focusedSurfaceGradient: Brush = RadionColors.GlassSurfaceHoverGradient,
    borderBrush: Brush = RadionColors.GlassBorderBrush,
    focusedBorderBrush: Brush = RadionColors.GlassBorderFocusedBrush,
    elevation: Dp = 8.dp
): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1.0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f),
        label = "liquidGlassScale"
    )

    val resolvedBackground: Brush = when {
        isFocused && surfaceColor != null -> SolidColor(RadionColors.GlassSurfaceHover)
        surfaceColor != null -> SolidColor(surfaceColor)
        isFocused -> focusedSurfaceGradient
        else -> surfaceGradient
    }

    val resolvedBorder: Brush = when {
        isFocused && focusedBorderColor != null -> SolidColor(focusedBorderColor)
        !isFocused && borderColor != null -> SolidColor(borderColor)
        isFocused -> focusedBorderBrush
        else -> borderBrush
    }

    return this
        .scale(scale)
        .shadow(
            elevation = if (isFocused) elevation * 1.8f else elevation,
            shape = shape,
            ambientColor = Color.Black,
            spotColor = if (isFocused) (focusedBorderColor ?: RadionColors.AccentCyan) else Color(0x33000000)
        )
        .clip(shape)
        .background(brush = resolvedBackground)
        .border(
            width = if (isFocused) 1.5.dp else 1.0.dp,
            brush = resolvedBorder,
            shape = shape
        )
}

/**
 * Universal Liquid Glass Container
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    isFocused: Boolean = false,
    focusedScale: Float = 1.04f,
    surfaceColor: Color? = null,
    borderColor: Color? = null,
    focusedBorderColor: Color? = null,
    surfaceGradient: Brush = RadionColors.GlassSurfaceGradient,
    borderBrush: Brush = RadionColors.GlassBorderBrush,
    elevation: Dp = 8.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.liquidGlass(
            shape = shape,
            isFocused = isFocused,
            focusedScale = focusedScale,
            surfaceColor = surfaceColor,
            borderColor = borderColor,
            focusedBorderColor = focusedBorderColor,
            surfaceGradient = surfaceGradient,
            borderBrush = borderBrush,
            elevation = elevation
        ),
        content = content
    )
}

/**
 * Dynamic Frosted Glass Capsule (Pill) for the Omnibox / Floating Address Bar
 */
@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    isFocused: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(36.dp)
    val baseModifier = modifier.liquidGlass(
        shape = shape,
        isFocused = isFocused,
        focusedScale = 1.02f,
        surfaceGradient = if (isFocused) RadionColors.GlassSurfaceActiveGradient else RadionColors.GlassSurfaceGradient,
        borderBrush = if (isFocused) RadionColors.GlassBorderFocusedBrush else RadionColors.GlassBorderBrush,
        elevation = 12.dp
    )

    val pillModifier = if (onClick != null) {
        baseModifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = RadionColors.AccentCyan),
            onClick = onClick
        )
    } else {
        baseModifier
    }

    Box(
        modifier = pillModifier,
        content = content
    )
}

/**
 * Tactile Speed-Dial Card with Frosted Sheen & Glow
 */
@Composable
fun LiquidGlassCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFocused: Boolean = false,
    shape: Shape = RoundedCornerShape(22.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .liquidGlass(
                shape = shape,
                isFocused = isFocused,
                focusedScale = 1.06f,
                surfaceGradient = if (isFocused) RadionColors.GlassSurfaceHoverGradient else RadionColors.GlassSurfaceGradient,
                borderBrush = if (isFocused) RadionColors.GlassBorderFocusedBrush else RadionColors.GlassBorderBrush,
                elevation = 8.dp
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = RadionColors.AccentCyan),
                onClick = onClick
            ),
        content = content
    )
}

/**
 * Animated Cosmic Nebula Background so frosted glass panels visibly refract
 * moving cyan, violet, and deep sapphire light orbs.
 */
@Composable
fun CosmicNebulaBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nebula")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "nebulaDrift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RadionColors.BackgroundGradient)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top-left Cyan Aurora Orb
            val cyanCenter = Offset(
                x = w * (0.18f + 0.14f * drift),
                y = h * (0.16f + 0.08f * drift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x3800E5FF),
                        Color(0x1400E5FF),
                        Color.Transparent
                    ),
                    center = cyanCenter,
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = cyanCenter
            )

            // Mid-right Electric Violet Orb
            val violetCenter = Offset(
                x = w * (0.86f - 0.16f * drift),
                y = h * (0.44f - 0.09f * drift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x337928CA),
                        Color(0x147928CA),
                        Color.Transparent
                    ),
                    center = violetCenter,
                    radius = w * 0.7f
                ),
                radius = w * 0.7f,
                center = violetCenter
            )

            // Bottom-left Subtle Magenta/Teal Glow
            val bottomCenter = Offset(
                x = w * (0.28f + 0.18f * (1f - drift)),
                y = h * (0.85f - 0.06f * drift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x2638BDF8),
                        Color(0x0EFF0080),
                        Color.Transparent
                    ),
                    center = bottomCenter,
                    radius = w * 0.6f
                ),
                radius = w * 0.6f,
                center = bottomCenter
            )
        }
        content()
    }
}

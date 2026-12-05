package org.helium.tv.browser.ui.theme

import android.os.Build
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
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
 * Flagship Liquid Glass Modifier (Gemini / Arc Search aesthetic).
 * Uses frosted slate translucency, subtle 1.dp gradient borders, soft shadows,
 * and Spring.DampingRatioMediumBouncy animations.
 */
@Composable
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(24.dp),
    isFocused: Boolean = false,
    focusedScale: Float = 1.03f,
    surfaceColor: Color? = null,
    borderColor: Color? = null,
    focusedBorderColor: Color? = null,
    surfaceGradient: Brush = RadionColors.GlassSurfaceGradient,
    focusedSurfaceGradient: Brush = RadionColors.GlassSurfaceHoverGradient,
    borderBrush: Brush = RadionColors.GlassBorderBrush,
    focusedBorderBrush: Brush = RadionColors.GlassBorderFocusedBrush,
    elevation: Dp = 12.dp
): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "liquidGlassScale"
    )

    val resolvedBackground: Brush = when {
        isFocused && surfaceColor != null -> SolidColor(surfaceColor.copy(alpha = 0.92f))
        surfaceColor != null -> SolidColor(surfaceColor.copy(alpha = 0.85f))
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
            elevation = if (isFocused) elevation * 1.4f else elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.45f),
            spotColor = if (isFocused) (focusedBorderColor ?: RadionColors.AccentCyan) else Color.Black.copy(alpha = 0.5f)
        )
        .clip(shape)
        .background(brush = resolvedBackground)
        .border(
            width = 1.dp,
            brush = resolvedBorder,
            shape = shape
        )
}

/**
 * Bouncy press-scale modifier using Spring.DampingRatioMediumBouncy
 */
@Composable
fun Modifier.bouncyClickable(
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncyPress"
    )
    return this
        .scale(pressScale)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

/**
 * Universal Liquid Glass Container with fluid size animation
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    isFocused: Boolean = false,
    focusedScale: Float = 1.03f,
    surfaceColor: Color? = null,
    borderColor: Color? = null,
    focusedBorderColor: Color? = null,
    surfaceGradient: Brush = RadionColors.GlassSurfaceGradient,
    borderBrush: Brush = RadionColors.GlassBorderBrush,
    elevation: Dp = 12.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .liquidGlass(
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
 * Floating CircleShape Frosted Pill for Address Bar & Bottom Toolbar
 */
@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    isFocused: Boolean = false,
    elevation: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val baseModifier = modifier
        .animateContentSize(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
        .liquidGlass(
            shape = CircleShape,
            isFocused = isFocused,
            focusedScale = 1.02f,
            surfaceGradient = if (isFocused) RadionColors.GlassSurfaceActiveGradient else RadionColors.GlassSurfaceGradient,
            borderBrush = if (isFocused) RadionColors.GlassBorderFocusedBrush else RadionColors.GlassBorderBrush,
            elevation = elevation
        )

    val pillModifier = if (onClick != null) {
        baseModifier.bouncyClickable(onClick = onClick)
    } else {
        baseModifier
    }

    Box(
        modifier = pillModifier,
        content = content
    )
}

/**
 * Tactile Speed-Dial Card with Frosted Sheen, Soft Shadow & Bouncy Press
 */
@Composable
fun LiquidGlassCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFocused: Boolean = false,
    shape: Shape = RoundedCornerShape(24.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .liquidGlass(
                shape = shape,
                isFocused = isFocused,
                focusedScale = 1.05f,
                surfaceGradient = if (isFocused) RadionColors.GlassSurfaceHoverGradient else RadionColors.GlassSurfaceGradient,
                borderBrush = if (isFocused) RadionColors.GlassBorderFocusedBrush else RadionColors.GlassBorderBrush,
                elevation = 10.dp
            )
            .bouncyClickable(onClick = onClick),
        content = content
    )
}

/**
 * Ambient Slate Nebula Background with native Modifier.blur (Android 12+)
 * so floating frosted pills sit over soft, diffused light gradients.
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
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "nebulaDrift"
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.fillMaxSize().blur(48.dp)
    } else {
        Modifier.fillMaxSize()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RadionColors.SlateBackground)
    ) {
        Canvas(modifier = blurModifier) {
            val w = size.width
            val h = size.height

            val cyanCenter = Offset(
                x = w * (0.20f + 0.14f * drift),
                y = h * (0.15f + 0.08f * drift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x3338BDF8),
                        Color(0x1038BDF8),
                        Color.Transparent
                    ),
                    center = cyanCenter,
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = cyanCenter
            )

            val violetCenter = Offset(
                x = w * (0.84f - 0.14f * drift),
                y = h * (0.46f - 0.08f * drift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x2EA78BFA),
                        Color(0x10A78BFA),
                        Color.Transparent
                    ),
                    center = violetCenter,
                    radius = w * 0.70f
                ),
                radius = w * 0.70f,
                center = violetCenter
            )

            val bottomCenter = Offset(
                x = w * (0.30f + 0.16f * (1f - drift)),
                y = h * (0.86f - 0.05f * drift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x2234D399),
                        Color(0x0CF472B6),
                        Color.Transparent
                    ),
                    center = bottomCenter,
                    radius = w * 0.60f
                ),
                radius = w * 0.60f,
                center = bottomCenter
            )
        }
        content()
    }
}

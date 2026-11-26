package org.helium.tv.browser.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(24.dp),
    isFocused: Boolean = false,
    focusedScale: Float = 1.08f,
    surfaceColor: Color = RadionColors.GlassSurface,
    borderColor: Color = RadionColors.GlassBorder,
    focusedBorderColor: Color = RadionColors.GlassBorderFocused,
    elevation: Dp = 8.dp
): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1.0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f),
        label = "glassScale"
    )

    return this
        .scale(scale)
        .shadow(
            elevation = if (isFocused) elevation * 2 else elevation,
            shape = shape,
            ambientColor = Color.Black,
            spotColor = if (isFocused) focusedBorderColor else Color.Black
        )
        .clip(shape)
        .background(if (isFocused) RadionColors.GlassSurfaceHover else surfaceColor)
        .border(
            width = if (isFocused) 1.5.dp else 1.dp,
            color = if (isFocused) focusedBorderColor else borderColor,
            shape = shape
        )
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    isFocused: Boolean = false,
    focusedScale: Float = 1.05f,
    surfaceColor: Color = RadionColors.GlassSurface,
    borderColor: Color = RadionColors.GlassBorder,
    focusedBorderColor: Color = RadionColors.GlassBorderFocused,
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
            elevation = elevation
        ),
        content = content
    )
}

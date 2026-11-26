package org.helium.tv.browser.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.helium.tv.browser.ui.theme.RadionColors

@Composable
fun GlowingProgressBar(
    progress: Int,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    if (isLoading && progress in 1..99) {
        val animatedProgress by animateFloatAsState(
            targetValue = progress / 100f,
            label = "progress"
        )

        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(3.dp)
                    .shadow(elevation = 6.dp, spotColor = RadionColors.AccentCyan)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                RadionColors.AccentCyan,
                                RadionColors.AccentPurple,
                                RadionColors.AccentGreen
                            )
                        )
                    )
            )
        }
    }
}

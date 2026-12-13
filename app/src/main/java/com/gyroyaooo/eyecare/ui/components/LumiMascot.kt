package com.gyroyaooo.eyecare.ui.components

import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.animateValue
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gyroyaooo.eyecare.ui.theme.Emerald
import com.gyroyaooo.eyecare.ui.theme.EmeraldLight
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

enum class LumiState { DEFAULT, ACTIVE, RESTING }

/**
 * Animated Lumi mascot with breathing glow effect.
 * States match the app context: idle default, active during tasks, resting during breaks.
 */
@Composable
fun LumiMascot(
    state: LumiState,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    val strings = LocalStrings.current
    val infiniteTransition = rememberInfiniteTransition(label = "lumiBreath")
    val breath by infiniteTransition.animateValue(
        initialValue = 0.55f,
        targetValue = 1.0f,
        typeConverter = TwoWayConverter(
            convertToVector = { AnimationVector1D(it) },
            convertFromVector = { it.value }
        ),
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4000
                0.55f at 0
                1.0f at 2000
                1.0f at 2500
                0.55f at 4000
            },
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "breath"
    )

    val glow by infiniteTransition.animateValue(
        initialValue = 0.1f,
        targetValue = 0.35f,
        typeConverter = TwoWayConverter(
            convertToVector = { AnimationVector1D(it) },
            convertFromVector = { it.value }
        ),
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4000
                0.1f at 0
                0.35f at 2000
                0.35f at 2500
                0.1f at 4000
            },
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "glow"
    )

    val tint = when (state) {
        LumiState.ACTIVE -> Emerald
        LumiState.RESTING -> EmeraldLight
        LumiState.DEFAULT -> Emerald.copy(alpha = 0.7f)
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Outer glow ring
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Emerald.copy(alpha = glow),
                            Emerald.copy(alpha = 0.0f)
                        )
                    )
                )
        )
        // Inner circle with breathing alpha
        Box(
            modifier = Modifier
                .size(size * 0.6f)
                .clip(CircleShape)
                .alpha(breath * 0.4f)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            EmeraldLight.copy(alpha = 0.6f),
                            Emerald.copy(alpha = 0.1f)
                        )
                    )
                )
        )
        // Center icon
        Icon(
            imageVector = icon,
            contentDescription = strings.todayLumiCD,
            modifier = Modifier.size(size * 0.45f),
            tint = tint
        )
    }
}

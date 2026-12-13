package com.gyroyaooo.eyecare.ui.today.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.Emerald

@Composable
fun PointsAnimationOverlay(text: String?, onDismiss: () -> Unit) {
    AnimatedVisibility(
        visible = text != null,
        enter = fadeIn(animationSpec = tween(200)) + scaleIn(),
        exit = fadeOut(animationSpec = tween(300)) + scaleOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .shadow(8.dp, CardShape)
                    .clip(CardShape)
                    .background(Color.White.copy(alpha = 0.95f))
                    .padding(horizontal = 32.dp, vertical = 20.dp)
            ) {
                Text(
                    text.orEmpty(),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Emerald,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

package com.gyroyaooo.eyecare.ui.today.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.theme.Emerald
import com.gyroyaooo.eyecare.ui.theme.EmeraldLight
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.today.formatTime
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun RestOverlay(restSeconds: Long) {
    val strings = LocalStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(enabled = false) { },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(40.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                EmeraldLight.copy(alpha = 0.4f),
                                Emerald.copy(alpha = 0.1f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.LumiActive,
                    contentDescription = strings.todayLumiCD,
                    modifier = Modifier.size(40.dp),
                    tint = EmeraldLight
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                strings.todayGazeRest,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                strings.todayLookAway,
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                formatTime(restSeconds),
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldLight,
                letterSpacing = 4.sp
            )
        }
    }
}

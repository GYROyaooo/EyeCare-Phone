package com.gyroyaooo.eyecare.ui.today.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.data.HabitRiskLevel
import com.gyroyaooo.eyecare.ui.theme.AmberSurface
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.ChipShape
import com.gyroyaooo.eyecare.ui.theme.CoralSurface
import com.gyroyaooo.eyecare.ui.theme.DangerCoral
import com.gyroyaooo.eyecare.ui.theme.Emerald
import com.gyroyaooo.eyecare.ui.theme.EmeraldSurface
import com.gyroyaooo.eyecare.ui.theme.Gray400
import com.gyroyaooo.eyecare.ui.theme.Gray900
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.WarningAmber
import com.gyroyaooo.eyecare.ui.theme.riskIcon
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateRiskLevel

@Composable
fun AssessmentSection(riskLevel: HabitRiskLevel, onStart: () -> Unit) {
    val strings = LocalStrings.current
    val levelColor = when (riskLevel) {
        HabitRiskLevel.LOW -> Emerald
        HabitRiskLevel.MEDIUM -> WarningAmber
        HabitRiskLevel.HIGH -> DangerCoral
    }
    val levelBg = when (riskLevel) {
        HabitRiskLevel.LOW -> EmeraldSurface
        HabitRiskLevel.MEDIUM -> AmberSurface
        HabitRiskLevel.HIGH -> CoralSurface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable(onClick = onStart),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(IconContainerShape)
                    .background(levelBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = riskIcon(riskLevel),
                    contentDescription = translateRiskLevel(riskLevel, strings),
                    modifier = Modifier.size(16.dp),
                    tint = levelColor
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                strings.todayEyeRiskAssessment,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = Gray900,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(ChipShape)
                    .background(levelBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    translateRiskLevel(riskLevel, strings),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = levelColor
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = AppIcons.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Gray400
            )
        }
    }
}

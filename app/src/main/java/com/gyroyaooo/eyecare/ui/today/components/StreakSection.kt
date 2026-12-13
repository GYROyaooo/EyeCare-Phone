package com.gyroyaooo.eyecare.ui.today.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.Emerald
import com.gyroyaooo.eyecare.ui.theme.EmeraldDark
import com.gyroyaooo.eyecare.ui.theme.EmeraldSurface
import com.gyroyaooo.eyecare.ui.theme.Gray100
import com.gyroyaooo.eyecare.ui.theme.Gray200
import com.gyroyaooo.eyecare.ui.theme.Gray400
import com.gyroyaooo.eyecare.ui.theme.Gray500
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.theme.resolveIcon
import com.gyroyaooo.eyecare.ui.today.BadgeData
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateBadgeLabel

@Composable
fun StreakSection(
    streakDays: Int,
    isCheckedIn: Boolean,
    badges: List<BadgeData>,
    onCheckIn: () -> Unit
) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(
                elevation = 1.dp,
                shape = CardShape,
                ambientColor = Color.Black.copy(alpha = 0.02f),
                spotColor = Color.Black.copy(alpha = 0.03f)
            ),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(
                        "$streakDays",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = EmeraldDark
                    )
                    Text(
                        strings.todayDayStreak,
                        fontSize = 10.sp,
                        color = Gray500
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    badges.forEach { badge ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(SmallChipShape)
                                .background(
                                    if (badge.unlocked) EmeraldSurface
                                    else Gray100
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (badge.unlocked) {
                                Icon(
                                    imageVector = resolveIcon(badge.icon),
                                    contentDescription = translateBadgeLabel(badge.label, strings),
                                    modifier = Modifier.size(14.dp),
                                    tint = Emerald
                                )
                            } else {
                                Text(
                                    text = "·",
                                    fontSize = 10.sp,
                                    color = Gray400
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onCheckIn,
                enabled = !isCheckedIn,
                shape = SmallButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald,
                    disabledContainerColor = Gray200
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(28.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Text(
                    text = if (isCheckedIn) strings.todayCheckedIn else strings.todayCheckIn,
                    color = if (isCheckedIn) Gray500 else Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                )
            }
        }
    }
}

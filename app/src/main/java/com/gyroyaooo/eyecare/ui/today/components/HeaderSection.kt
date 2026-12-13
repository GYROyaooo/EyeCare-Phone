package com.gyroyaooo.eyecare.ui.today.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.gyroyaooo.eyecare.ui.theme.ChipShape
import com.gyroyaooo.eyecare.ui.theme.Emerald
import com.gyroyaooo.eyecare.ui.theme.EmeraldDark
import com.gyroyaooo.eyecare.ui.theme.EmeraldSurface
import com.gyroyaooo.eyecare.ui.theme.Gray500
import com.gyroyaooo.eyecare.ui.theme.Gray900
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.Teal
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun HeaderSection(screenTime: String, completionRate: String) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(SmallButtonShape)
                    .background(Brush.linearGradient(listOf(Emerald, Teal))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    strings.todayBrandE,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    strings.todayAppNameLabel,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = Gray900
                )
                Text(
                    strings.todayTitleLabel,
                    fontSize = 12.sp,
                    color = Gray500
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(ChipShape)
                    .background(EmeraldSurface)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AppIcons.LumiDefault,
                    contentDescription = strings.todayScreenTimeCD,
                    modifier = Modifier.size(14.dp),
                    tint = Emerald
                )
                Spacer(modifier = Modifier.width(5.dp))
                Column {
                    Text(
                        text = if (screenTime == "Grant needed") strings.todayGrantNeeded else screenTime,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark,
                        fontSize = 13.sp
                    )
                    Text(
                        text = strings.todayScreenTimeLabel,
                        fontSize = 9.sp,
                        color = Gray500
                    )
                }
            }
            Row(
                modifier = Modifier
                    .clip(ChipShape)
                    .background(EmeraldSurface)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = strings.todayCompletionCD,
                    modifier = Modifier.size(14.dp),
                    tint = Emerald
                )
                Spacer(modifier = Modifier.width(5.dp))
                Column {
                    Text(
                        text = completionRate,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark,
                        fontSize = 13.sp
                    )
                    Text(
                        text = strings.todayCompletedLabel,
                        fontSize = 9.sp,
                        color = Gray500
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Emerald)
            )
        }
    }
}

@Composable
fun StatChip(label: String, value: String) {
    Row(
        modifier = Modifier
            .clip(ChipShape)
            .background(EmeraldSurface)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            value,
            fontWeight = FontWeight.Bold,
            color = EmeraldDark,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            label,
            fontSize = 10.sp,
            color = Gray500
        )
    }
}

package com.gyroyaooo.eyecare.ui.today.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.data.HabitRiskLevel
import com.gyroyaooo.eyecare.ui.theme.BottomSheetShape
import com.gyroyaooo.eyecare.ui.theme.Emerald
import com.gyroyaooo.eyecare.ui.theme.EmeraldSurface
import com.gyroyaooo.eyecare.ui.theme.Gray50
import com.gyroyaooo.eyecare.ui.theme.Gray500
import com.gyroyaooo.eyecare.ui.theme.Gray700
import com.gyroyaooo.eyecare.ui.theme.Gray900
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateRiskLevel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DurationPickerBottomSheet(
    riskLevel: HabitRiskLevel,
    customDurationSeconds: Long?,
    onSelectPreset: (Long) -> Unit,
    onResetDefault: () -> Unit,
    onDismiss: () -> Unit
) {

    val strings = LocalStrings.current
    val presets = listOf(
        strings.todayPreset20Min to 1200L, strings.todayPreset30Min to 1800L, strings.todayPreset45Min to 2700L,
        strings.todayPreset60Min to 3600L, strings.todayPreset90Min to 5400L
    )
    val isCustom = customDurationSeconds != null
    val currentSeconds = customDurationSeconds ?: riskLevel.durationSeconds

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetShape,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                strings.todayFocusDuration,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Gray900
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                strings.todayChooseDuration,
                fontSize = 13.sp,
                color = Gray500
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(SmallChipShape)
                    .background(if (!isCustom) EmeraldSurface else Gray50)
                    .clickable(onClick = onResetDefault)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(SmallButtonShape)
                        .background(Emerald.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Emerald
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        strings.todayAutoRiskBased,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Gray900
                    )
                    Text(
                        "${translateRiskLevel(riskLevel, strings)} · ${riskLevel.durationSeconds / 60}${strings.todayMin}",
                        fontSize = 12.sp,
                        color = Gray500
                    )
                }
                if (!isCustom) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(IconContainerShape)
                            .background(Emerald),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Check,
                            contentDescription = strings.todaySelectedCD,
                            modifier = Modifier.size(14.dp),
                            tint = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                strings.todayPresetDurations,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Gray700
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { (label, seconds) ->
                            val isSelected = seconds == currentSeconds && isCustom
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(SmallChipShape)
                                    .background(
                                        if (isSelected) EmeraldSurface
                                        else Gray50
                                    )
                                    .clickable { onSelectPreset(seconds) }
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Emerald else Gray700
                                )
                            }
                        }
                        repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = SmallChipShape,
                colors = ButtonDefaults.buttonColors(containerColor = Emerald)
            ) {
                Text(strings.done, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

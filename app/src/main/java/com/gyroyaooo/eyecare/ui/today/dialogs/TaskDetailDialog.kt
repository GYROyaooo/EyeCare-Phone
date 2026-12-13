package com.gyroyaooo.eyecare.ui.today.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.DialogShape
import com.gyroyaooo.eyecare.ui.theme.Emerald
import com.gyroyaooo.eyecare.ui.theme.EmeraldDark
import com.gyroyaooo.eyecare.ui.theme.EmeraldSurface
import com.gyroyaooo.eyecare.ui.theme.Gray50
import com.gyroyaooo.eyecare.ui.theme.Gray500
import com.gyroyaooo.eyecare.ui.theme.Gray700
import com.gyroyaooo.eyecare.ui.theme.Gray900
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.resolveIcon
import com.gyroyaooo.eyecare.ui.today.TodayViewModel
import com.gyroyaooo.eyecare.ui.today.formatTime
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateTaskContent

@Composable
fun TaskDetailDialog(
    template: TodayViewModel.RandomTaskTemplate,
    timerSeconds: Long,
    isCompleted: Boolean,
    onStartTimer: () -> Unit,
    onComplete: () -> Unit,
    onClose: () -> Unit
) {

    val strings = LocalStrings.current
    val hasTimer = template.durationSeconds > 0
    val timerRunning = timerSeconds > 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(enabled = false) { },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = DialogShape,
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Icon(
                        imageVector = AppIcons.Close,
                        contentDescription = strings.settingsClose,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(onClick = onClose),
                        tint = Gray500
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CardShape)
                        .background(EmeraldSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = resolveIcon(template.icon),
                        contentDescription = template.title,
                        modifier = Modifier.size(32.dp),
                        tint = Emerald
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    translateTaskContent(template.title, strings),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gray900,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    translateTaskContent(template.subtitle, strings),
                    fontSize = 13.sp,
                    color = Gray500,
                    textAlign = TextAlign.Center
                )

                if (isCompleted) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(DialogShape)
                            .background(Emerald),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Check,
                            contentDescription = strings.todayCompleteCD,
                            modifier = Modifier.size(28.dp),
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        strings.todayCompleteExcl,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Emerald
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.todayPlus15Pts, fontSize = 14.sp, color = Gray500)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onClose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = SmallChipShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                    ) {
                        Text(strings.done, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else if (timerRunning) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        formatTime(timerSeconds),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Emerald,
                        letterSpacing = 3.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        strings.todayFollowInstructions,
                        fontSize = 13.sp,
                        color = Gray500
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = SmallChipShape,
                        colors = CardDefaults.cardColors(containerColor = Gray50)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                strings.todayHowToDo,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldDark
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                translateTaskContent(template.instructions, strings),
                                fontSize = 13.sp,
                                color = Gray700,
                                lineHeight = 20.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = SmallChipShape,
                        colors = CardDefaults.cardColors(containerColor = EmeraldSurface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                strings.todayWhyItMatters,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Emerald
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                translateTaskContent(template.instructions, strings),
                                fontSize = 12.sp,
                                color = EmeraldDark,
                                lineHeight = 18.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    if (hasTimer) {
                        Button(
                            onClick = onStartTimer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = SmallChipShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                        ) {
                            Text(
                                strings.todayStartSeconds.replace("{0}", template.durationSeconds.toString()),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Button(
                        onClick = onComplete,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = SmallChipShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasTimer) Gray50 else Emerald
                        )
                    ) {
                        Text(
                            if (hasTimer) strings.todaySkipTimerMarkDone else strings.todayMarkComplete,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (hasTimer) Gray700 else Color.White
                        )
                    }
                }
            }
        }
    }
}

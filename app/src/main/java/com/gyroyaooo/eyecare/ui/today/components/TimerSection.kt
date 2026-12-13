package com.gyroyaooo.eyecare.ui.today.components

import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateValue
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.data.HabitRiskLevel
import com.gyroyaooo.eyecare.ui.today.TimerPhase
import com.gyroyaooo.eyecare.ui.today.formatTime
import com.gyroyaooo.eyecare.ui.theme.ButtonShape
import com.gyroyaooo.eyecare.ui.theme.DialogShape
import com.gyroyaooo.eyecare.ui.theme.Emerald
import com.gyroyaooo.eyecare.ui.theme.EmeraldDark
import com.gyroyaooo.eyecare.ui.theme.EmeraldSurface
import com.gyroyaooo.eyecare.ui.theme.Gray50
import com.gyroyaooo.eyecare.ui.theme.Gray100
import com.gyroyaooo.eyecare.ui.theme.Gray400
import com.gyroyaooo.eyecare.ui.theme.Gray500
import com.gyroyaooo.eyecare.ui.theme.Gray700
import com.gyroyaooo.eyecare.ui.theme.Gray900
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.Teal
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateRiskLevel

@Composable
fun TimerSection(
    timerPhase: TimerPhase,
    remainingSeconds: Long,
    totalSeconds: Long,
    customDurationSeconds: Long?,
    riskLevel: HabitRiskLevel,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onCancel: () -> Unit,
    onSettingsClick: () -> Unit
) {

    val strings = LocalStrings.current
    val progressRatio = if (totalSeconds > 0) {
        ((totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progressRatio,
        animationSpec = tween(600)
    )
    val isCustom = customDurationSeconds != null
    val isRunning = timerPhase == TimerPhase.RUNNING

    val infiniteTransition = rememberInfiniteTransition(label = "lumiBreath")
    val lumiBreath by infiniteTransition.animateValue(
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
        label = "lumiGlow"
    )

    val lumiAlpha by infiniteTransition.animateValue(
        initialValue = 0.15f,
        targetValue = 0.45f,
        typeConverter = TwoWayConverter(
            convertToVector = { AnimationVector1D(it) },
            convertFromVector = { it.value }
        ),
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4000
                0.15f at 0
                0.45f at 2000
                0.45f at 2500
                0.15f at 4000
            },
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "lumiRing"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(
                elevation = 4.dp,
                shape = DialogShape,
                ambientColor = Emerald.copy(alpha = 0.05f),
                spotColor = Emerald.copy(alpha = 0.08f)
            ),
        shape = DialogShape,
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 12.dp.toPx()
                    val arcTL = Offset(strokeWidth / 2, strokeWidth / 2)
                    val arcSize = Size(
                        size.width - strokeWidth,
                        size.height - strokeWidth
                    )

                    drawArc(
                        color = Gray100,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = arcTL,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(Emerald, Teal, Emerald)
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = arcTL,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.alpha(0.95f)
                ) {
                    Text(
                        formatTime(remainingSeconds),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gray900,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        when (timerPhase) {
                            TimerPhase.IDLE -> strings.todayReady
                            TimerPhase.RUNNING -> strings.todayProtecting
                            TimerPhase.PAUSED -> strings.todayPausedPhase
                            TimerPhase.COMPLETED -> strings.todayTimesUp
                            TimerPhase.RESTING -> strings.todayRestingPhase
                        },
                        fontSize = 12.sp,
                        color = if (isRunning) Emerald else Gray400
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    when (timerPhase) {
                        TimerPhase.IDLE, TimerPhase.COMPLETED -> onStart()
                        TimerPhase.RUNNING -> onPause()
                        TimerPhase.PAUSED -> onStart()
                        TimerPhase.RESTING -> {}
                    }
                },
                modifier = Modifier
                    .width(180.dp)
                    .height(42.dp),
                shape = ButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 1.dp
                )
            ) {
                Text(
                    when (timerPhase) {
                        TimerPhase.IDLE, TimerPhase.COMPLETED -> strings.todayStartFocus
                        TimerPhase.RUNNING -> strings.todayPause
                        TimerPhase.PAUSED -> strings.todayResume
                        TimerPhase.RESTING -> strings.todayRestingLabel
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (timerPhase == TimerPhase.RUNNING || timerPhase == TimerPhase.PAUSED) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onCancel,
                    modifier = Modifier
                        .width(180.dp)
                        .height(36.dp),
                    shape = ButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Gray400
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    )
                ) {
                    Icon(
                        imageVector = AppIcons.Close,
                        contentDescription = strings.cancel,
                        modifier = Modifier.size(16.dp),
                        tint = Gray400
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        strings.todayCancelSession,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Gray400
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    if (isCustom) "${strings.todayCustomLabel}  ·  ${totalSeconds / 60} ${strings.todayMin}"
                    else "${translateRiskLevel(riskLevel, strings)}  ·  ${totalSeconds / 60} ${strings.todayMin}",
                    fontSize = 12.sp,
                    color = Gray400
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(IconContainerShape)
                        .background(
                            if (isCustom) EmeraldSurface else Gray100
                        )
                        .clickable(onClick = onSettingsClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Add,
                        contentDescription = strings.settingsTitle,
                        modifier = Modifier.size(16.dp),
                        tint = if (isCustom) Emerald else Gray500
                    )
                }
            }
        }
    }
}

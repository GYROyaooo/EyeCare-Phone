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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.gyroyaooo.eyecare.data.HabitRiskLevel
import com.gyroyaooo.eyecare.ui.theme.AmberSurface
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.CoralSurface
import com.gyroyaooo.eyecare.ui.theme.DangerCoral
import com.gyroyaooo.eyecare.ui.theme.DialogShape
import com.gyroyaooo.eyecare.ui.theme.Emerald
import com.gyroyaooo.eyecare.ui.theme.EmeraldDark
import com.gyroyaooo.eyecare.ui.theme.EmeraldSurface
import com.gyroyaooo.eyecare.ui.theme.Gray50
import com.gyroyaooo.eyecare.ui.theme.Gray100
import com.gyroyaooo.eyecare.ui.theme.Gray200
import com.gyroyaooo.eyecare.ui.theme.Gray400
import com.gyroyaooo.eyecare.ui.theme.Gray500
import com.gyroyaooo.eyecare.ui.theme.Gray700
import com.gyroyaooo.eyecare.ui.theme.Gray900
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.ProgressTrackShape
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.WarningAmber
import com.gyroyaooo.eyecare.ui.theme.riskIcon
import com.gyroyaooo.eyecare.ui.today.TodayViewModel
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateRiskLevel
import com.gyroyaooo.eyecare.ui.i18n.translateAssessmentRec
import com.gyroyaooo.eyecare.ui.i18n.translateAssessmentQuestion
import com.gyroyaooo.eyecare.ui.i18n.translateAssessmentOption

@Composable
fun AssessmentDialog(
    questions: List<TodayViewModel.AssessmentQuestionData>,
    currentIndex: Int,
    answers: Map<Int, Int>,
    result: TodayViewModel.AssessmentResultData?,
    onSelectAnswer: (Int) -> Unit,
    onPrevious: () -> Unit,
    onDismiss: () -> Unit
) {

    val strings = LocalStrings.current
    val question = questions.getOrNull(currentIndex)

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
                if (result != null) {
                    val levelColor = when (result.riskLevel) {
                        HabitRiskLevel.LOW -> Emerald
                        HabitRiskLevel.MEDIUM -> WarningAmber
                        HabitRiskLevel.HIGH -> DangerCoral
                    }
                    val levelBg = levelColor.copy(alpha = 0.08f)
                    val restMethod = when (result.riskLevel) {
                        HabitRiskLevel.LOW -> strings.todayRuleLow
                        HabitRiskLevel.MEDIUM -> strings.todayRuleMedium
                        HabitRiskLevel.HIGH -> strings.todayRuleHigh
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CardShape)
                            .background(levelBg)
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = riskIcon(result.riskLevel),
                                contentDescription = result.riskLevel.label,
                                modifier = Modifier.size(40.dp),
                                tint = levelColor
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                translateRiskLevel(result.riskLevel, strings),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = levelColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                strings.todayScorePts.replace("{0}", result.totalScore.toString()),
                                fontSize = 14.sp,
                                color = Gray500
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        translateAssessmentRec(result.recommendation, strings),
                        fontSize = 14.sp,
                        color = Gray700,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SmallChipShape)
                            .background(Gray50)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = AppIcons.LumiDefault,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Emerald
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            strings.todayFocusIntervalMin.replace("{0}", (result.riskLevel.durationSeconds / 60).toString()),
                            fontSize = 13.sp,
                            color = EmeraldDark,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SmallChipShape)
                            .background(EmeraldSurface)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = AppIcons.LumiDefault,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Emerald
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                strings.todayRecommendedRest,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Emerald
                            )
                            Text(
                                restMethod,
                                fontSize = 13.sp,
                                color = EmeraldDark,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = SmallChipShape,
                        colors = ButtonDefaults.buttonColors(containerColor = levelColor)
                    ) {
                        Text(strings.done, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else if (question != null) {
                    val savedAnswer = answers[question.id]

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${currentIndex + 1}/${questions.size}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Emerald
                        )
                        Icon(
                            imageVector = AppIcons.Close,
                            contentDescription = strings.settingsClose,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable(onClick = onDismiss),
                            tint = Gray400
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(ProgressTrackShape),
                        color = Emerald,
                        trackColor = Gray100
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        translateAssessmentQuestion(question.question, strings),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Gray900,
                        lineHeight = 24.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    question.options.forEachIndexed { index, option ->
                        val isSelected = savedAnswer == index
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(SmallChipShape)
                                .background(
                                    if (isSelected) EmeraldSurface else Gray50
                                )
                                .clickable { onSelectAnswer(index) }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(IconContainerShape)
                                    .background(
                                        if (isSelected) Emerald else Gray200
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = AppIcons.Check,
                                        contentDescription = strings.todaySelectedCD,
                                        modifier = Modifier.size(14.dp),
                                        tint = Color.White
                                    )
                                } else {
                                    Text(
                                        "${index + 1}",
                                        fontSize = 12.sp,
                                        color = Gray500,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                translateAssessmentOption(option, strings),
                                fontSize = 14.sp,
                                color = if (isSelected) EmeraldDark else Gray700
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    if (currentIndex > 0) {
                        Button(
                            onClick = onPrevious,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = SmallChipShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Gray50)
                        ) {
                            Icon(
                                imageVector = AppIcons.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Gray700
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                strings.todayPrevious,
                                fontSize = 14.sp,
                                color = Gray700,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

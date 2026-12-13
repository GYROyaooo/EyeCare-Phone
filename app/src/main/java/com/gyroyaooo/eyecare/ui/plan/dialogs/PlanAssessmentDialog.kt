package com.gyroyaooo.eyecare.ui.plan.dialogs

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
import androidx.compose.foundation.shape.CircleShape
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
import com.gyroyaooo.eyecare.ui.plan.AssessmentQuestion
import com.gyroyaooo.eyecare.ui.plan.PlanViewModel
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.ProgressTrackShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.riskIcon
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateRiskLevel
import com.gyroyaooo.eyecare.ui.i18n.translateAssessmentRec
import com.gyroyaooo.eyecare.ui.i18n.translateAssessmentQuestion
import com.gyroyaooo.eyecare.ui.i18n.translateAssessmentOption

private val Teal = Color(0xFF009688)
private val TealDark = Color(0xFF00796B)
private val SurfaceGray = Color(0xFFF8F8F8)
private val SurfaceGreen = Color(0xFFE8F5E9)

@Composable
fun PlanAssessmentDialog(
    questions: List<AssessmentQuestion>,
    currentIndex: Int,
    answers: Map<Int, Int>,
    result: PlanViewModel.AssessmentResultData?,
    onSelectAnswer: (Int) -> Unit,
    onPrevious: () -> Unit,
    onDismiss: () -> Unit
) {

    val strings = LocalStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (result != null) {
                    val levelColor = when (result.riskLevel) {
                        HabitRiskLevel.LOW -> Color(0xFF4CAF50)
                        HabitRiskLevel.MEDIUM -> Color(0xFFFF9800)
                        HabitRiskLevel.HIGH -> Color(0xFFF44336)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Icon(
                            imageVector = AppIcons.Close,
                            contentDescription = strings.settingsClose,
                            modifier = Modifier
                                .size(22.dp)
                                .clickable(onClick = onDismiss),
                            tint = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(CardShape)
                            .background(levelColor.copy(alpha = 0.08f))
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = riskIcon(result.riskLevel),
                                contentDescription = translateRiskLevel(result.riskLevel, strings),
                                modifier = Modifier.size(40.dp),
                                tint = levelColor
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                translateRiskLevel(result.riskLevel, strings),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = levelColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(strings.planScorePts.replace("{0}", result.totalScore.toString()), fontSize = 14.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                translateAssessmentRec(result.recommendation, strings),
                                fontSize = 13.sp,
                                color = Color.DarkGray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = IconContainerShape,
                        colors = ButtonDefaults.buttonColors(containerColor = levelColor)
                    ) {
                        Text(strings.done, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    val question = questions.getOrNull(currentIndex)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${currentIndex + 1}/${questions.size}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Teal)
                        Icon(
                            imageVector = AppIcons.Close,
                            contentDescription = strings.settingsClose,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable(onClick = onDismiss),
                            tint = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(ProgressTrackShape),
                        color = Teal,
                        trackColor = Color(0xFFE8E8E8)
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    if (question != null) {
                        Text(
                            translateAssessmentQuestion(question.question, strings),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1C1B1F),
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        val savedAnswer = answers[question.id]

                        question.options.forEachIndexed { index, option ->
                            val isSelected = savedAnswer == index
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(IconContainerShape)
                                    .background(if (isSelected) SurfaceGreen else SurfaceGray)
                                    .clickable { onSelectAnswer(index) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) Teal else Color(0xFFE0E0E0)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = AppIcons.Check,
                                            contentDescription = strings.planSelectedCD,
                                            modifier = Modifier.size(14.dp),
                                            tint = Color.White
                                        )
                                    } else {
                                        Text("${index + 1}", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    translateAssessmentOption(option, strings),
                                    fontSize = 13.sp,
                                    color = if (isSelected) TealDark else Color.DarkGray
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        if (currentIndex > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = onPrevious,
                                modifier = Modifier.fillMaxWidth().height(40.dp),
                                shape = SmallButtonShape,
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceGray)
                            ) {
                                Icon(
                                    imageVector = AppIcons.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.planPrevious, fontSize = 13.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

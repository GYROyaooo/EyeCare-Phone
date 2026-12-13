package com.gyroyaooo.eyecare.ui.plan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gyroyaooo.eyecare.data.HabitRiskLevel
import com.gyroyaooo.eyecare.data.SessionManager
import com.gyroyaooo.eyecare.ui.plan.components.PlanDetailScreen
import com.gyroyaooo.eyecare.ui.plan.dialogs.PlanDisclaimerDialog
import com.gyroyaooo.eyecare.ui.plan.dialogs.PlanAssessmentDialog
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateAssessmentConclusion
import com.gyroyaooo.eyecare.ui.i18n.translateRiskLevel
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.ButtonShape
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.ChipShape
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.theme.resolveIcon
import com.gyroyaooo.eyecare.ui.theme.riskIcon

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val Amber = Color(0xFFFFA726)
private val Red = Color(0xFFE53935)
private val TealLight = Color(0xFFE0F2F1)
private val SurfaceGray = Color(0xFFF8F8F8)
private val SurfaceGreen = Color(0xFFE8F5E9)
private val TealDark = Color(0xFF00796B)

private val RiskDonutColors = listOf(
    Color(0xFF5C6BC0),
    Color(0xFF26A69A),
    Color(0xFFFF7043),
    Color(0xFF78909C)
)

enum class PlanPage { HOME, DETAIL }

@Composable
fun PlanScreen(
    viewModel: PlanViewModel = viewModel(key = "plan-${SessionManager.getUserId()}"),
    onNavigateToRewards: () -> Unit = {}
) {
    var currentPage by remember { mutableStateOf(PlanPage.HOME) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.reloadFromRepository()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    when (currentPage) {
        PlanPage.HOME -> PlanHomeScreen(
            viewModel = viewModel,
            onNavigateToDetail = { currentPage = PlanPage.DETAIL }
        )
        PlanPage.DETAIL -> PlanDetailScreen(
            viewModel = viewModel,
            onBack = { currentPage = PlanPage.HOME },
            onNavigateToRewards = onNavigateToRewards
        )
    }
}

@Composable
private fun PlanHomeScreen(
    viewModel: PlanViewModel,
    onNavigateToDetail: () -> Unit
) {
    val riskLevel by viewModel.riskLevel.collectAsState()
    val riskLevelColor = when (riskLevel) {
        HabitRiskLevel.LOW -> Color(0xFF4CAF50)
        HabitRiskLevel.MEDIUM -> Color(0xFFFF9800)
        HabitRiskLevel.HIGH -> Color(0xFFF44336)
    }
    val strings = LocalStrings.current
    val streakDays by viewModel.streakDays.collectAsState()
    val habitAssessmentConclusion by viewModel.habitAssessmentConclusion.collectAsState()
    val riskDimensions by viewModel.riskDimensions.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF8FCF9),
                        Color(0xFFEDF4F0),
                        Color(0xFFE8F0EC)
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 0.dp)
    ) {
        Text(
            strings.planHabitAssessment,
            fontSize = 11.sp,
            color = Color.Gray,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 14.dp)
            ) {
                Text(
                    strings.planEyeCarePlan,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1B1F),
                    lineHeight = 34.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    strings.planPersonalizedProtection,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    translateAssessmentConclusion(habitAssessmentConclusion, strings),
                    fontSize = 13.sp,
                    color = Color.DarkGray,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.startAssessment() },
                    shape = IconContainerShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Teal
                    ),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text(strings.planReassess, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                }
            }

            Card(
                modifier = Modifier
                    .width(160.dp)
                    .clickable(onClick = onNavigateToDetail),
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(ChipShape)
                            .background(riskLevelColor.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            translateRiskLevel(riskLevel, strings),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = riskLevelColor
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    riskDimensions.take(3).forEach { dim ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(dim.name, fontSize = 9.sp, color = Color.DarkGray, modifier = Modifier.weight(1f))
                            LinearProgressIndicator(
                                progress = { dim.score.toFloat() / dim.maxScore },
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = riskLevelColor,
                                trackColor = Color(0xFFE8E8E8)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Box(
                        modifier = Modifier.size(62.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 5.dp.toPx()
                            drawArc(
                                color = Color(0xFFE8E8E8),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(listOf(Teal, Emerald)),
                                startAngle = -90f,
                                sweepAngle = 360f * (streakDays / 30f).coerceAtMost(1f),
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$streakDays", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Teal)
                            Text(strings.planDays, fontSize = 8.sp, color = Color.Gray)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.planConsecutiveCheckin, fontSize = 9.sp, color = Color.Gray, textAlign = TextAlign.Center, lineHeight = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = SurfaceGreen.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AppIcons.Tip,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = Teal
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        strings.planTodayTip,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TealDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        strings.planDefaultTip,
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        lineHeight = 19.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onNavigateToDetail,
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = SmallChipShape,
            colors = ButtonDefaults.buttonColors(containerColor = Teal)
        ) {
            Text(strings.planViewDetailed, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }

    val showAssessment by viewModel.showAssessment.collectAsState()
    val showDisclaimer by viewModel.showDisclaimer.collectAsState()
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsState()
    val answers by viewModel.answers.collectAsState()
    val assessmentResult by viewModel.assessmentResult.collectAsState()

    if (showDisclaimer) {
        PlanDisclaimerDialog(
            onAccept = viewModel::acceptDisclaimer,
            onDismiss = viewModel::dismissDisclaimer
        )
    }

    if (showAssessment) {
        PlanAssessmentDialog(
            questions = viewModel.assessmentQuestions,
            currentIndex = currentQuestionIndex,
            answers = answers,
            result = assessmentResult,
            onSelectAnswer = viewModel::selectAnswer,
            onPrevious = viewModel::previousQuestion,
            onDismiss = viewModel::dismissAssessment
        )
    }
}

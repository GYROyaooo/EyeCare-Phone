package com.gyroyaooo.eyecare.ui.report.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.report.Achievement
import com.gyroyaooo.eyecare.ui.report.AchievementStatus
import com.gyroyaooo.eyecare.ui.report.AnnualHabitPoint
import com.gyroyaooo.eyecare.ui.report.BehaviorData
import com.gyroyaooo.eyecare.ui.report.PeriodDetail
import com.gyroyaooo.eyecare.ui.report.ReportInsight
import com.gyroyaooo.eyecare.ui.report.RiskPoint
import com.gyroyaooo.eyecare.ui.report.YearSummary
import com.gyroyaooo.eyecare.ui.report.ChartCard
import com.gyroyaooo.eyecare.ui.report.InsightsCard
import com.gyroyaooo.eyecare.ui.report.SummaryMessageCard
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.ChipShape
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.ProgressTrackShape
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.resolveIcon
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateAchievementTitle
import com.gyroyaooo.eyecare.ui.i18n.translateAchievementDesc
import com.gyroyaooo.eyecare.ui.i18n.translateAchievementProgress
import com.gyroyaooo.eyecare.ui.i18n.translateReportMessage

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val Amber = Color(0xFFFFA726)
private val Red = Color(0xFFE53935)
private val ChartBlue = Color(0xFF2F80ED)
private val ChartGray = Color(0xFFB0BEC5)
private val SurfaceGray = Color(0xFFF8F8F8)
private val SurfacePositive = Color(0xFFE8F5E9)
private val SurfaceSuggestion = Color(0xFFF1F7FF)
private val TextPrimary = Color(0xFF1C1B1F)
private val PositiveColor = Emerald
private val RiskMedium = Amber
private val RiskHigh = Red
private val ScreenTimeColor = ChartBlue
private val CardBorder = Color(0xFFE7EEF3)
private val ReportCardBorder = 1.dp
private val ReportModuleGap = 24.dp

@Composable
fun YearDetailContent(
    detail: PeriodDetail,
    achievements: List<Achievement>,
    behaviorData: BehaviorData,
    yearlyRiskTrend: List<RiskPoint>,
    annualHabitPoints: List<AnnualHabitPoint>,
    yearSummary: YearSummary,
    insights: List<ReportInsight>,
    selectedYear: String
) {
    val strings = LocalStrings.current
    SummaryMessageCard(
        icon = AppIcons.Achievement,
        title = strings.yearSummary,
        message = translateReportMessage(detail.description, strings),
        color = Teal
    )

    Spacer(modifier = Modifier.height(ReportModuleGap))

    AnnualSnapshotCard(yearSummary)

    Spacer(modifier = Modifier.height(ReportModuleGap))

    AnnualTrendCard(annualHabitPoints, selectedYear)

    Spacer(modifier = Modifier.height(ReportModuleGap))

    AnnualAchievementsCard(achievements)

    Spacer(modifier = Modifier.height(ReportModuleGap))

    InsightsCard(title = strings.yearInsight, insights = insights)

    Spacer(modifier = Modifier.height(ReportModuleGap))

    SuggestionCard(
        title = strings.yearKeepBuilding,
        message = strings.yearKeepBuildingDesc
    )
}

@Composable
private fun YearlyTrackingCard(detail: PeriodDetail) {
    val strings = LocalStrings.current
    val days = detail.stats.firstOrNull()?.value ?: "--"
    val avgScreen = detail.stats.getOrNull(1)?.value ?: "--"
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(color = SurfaceGray, radius = size.minDimension / 2)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(days, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(strings.yearDaysLabel, fontSize = 12.sp, color = Color.Gray)
                }
            }
            Spacer(modifier = Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.yearYearlyTracking, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    if (detail.description.isNotBlank()) translateReportMessage(detail.description, strings) else strings.yearNoYearlyData,
                    fontSize = 14.sp, fontWeight = FontWeight.Medium, color = PositiveColor
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    strings.yearDailyAvgScreenTime.replace("{0}", avgScreen),
                    fontSize = 13.sp,
                    color = Color.DarkGray,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun AnnualSnapshotCard(summary: YearSummary) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(strings.yearAnnualSummary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(translateReportMessage(summary.summary, strings), fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AnnualSnapshotFact("achievement", strings.yearLowestScreenMo, summary.bestMonth, strings.yearLowestAvg, Emerald, Modifier.weight(1f))
                AnnualSnapshotFact("shield", strings.yearTimerBreaks, translateReportMessage(summary.riskChange, strings), strings.yearTimerBreaksDesc, Amber, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AnnualSnapshotFact("phone", strings.yearDailyAvg, summary.averageDailyScreenTime, strings.yearDailyAvgDesc, ChartBlue, Modifier.weight(1f))
                AnnualSnapshotFact("completed", strings.yearDaysWithBreaksShort, summary.daysWithBreaksPercent, strings.yearOfTrackedDays, Teal, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AnnualSnapshotFact(
    icon: String,
    title: String,
    value: String,
    helper: String,
    color: Color,
    modifier: Modifier
) {
    Column(
        modifier = modifier
            .height(126.dp)
            .clip(IconContainerShape)
            .background(SurfaceGray)
            .padding(12.dp)
    ) {
        Icon(
            imageVector = resolveIcon(icon),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = color
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, fontSize = 12.sp, color = Color.Gray, lineHeight = 16.sp)
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            value.ifBlank { "--" },
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            lineHeight = 26.sp
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            helper,
            fontSize = 12.sp,
            color = Color.DarkGray,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun AnnualTrendCard(data: List<AnnualHabitPoint>, selectedYear: String) {
    val strings = LocalStrings.current
    ChartCard(
        title = strings.yearHabitConcernIndex,
        subtitle = strings.yearHabitConcernSubtitle.replace("{0}", selectedYear)
    ) {
        AnnualEyeHealthTrendChart(
            data = data,
            modifier = Modifier.fillMaxWidth().height(320.dp)
        )
    }
}

@Composable
private fun AnnualEyeHealthTrendChart(data: List<AnnualHabitPoint>, modifier: Modifier) {
    val strings = LocalStrings.current
    val allMonths = listOf(
        strings.yearMonthJan, strings.yearMonthFeb, strings.yearMonthMar,
        strings.yearMonthApr, strings.yearMonthMay, strings.yearMonthJun,
        strings.yearMonthJul, strings.yearMonthAug, strings.yearMonthSep,
        strings.yearMonthOct, strings.yearMonthNov, strings.yearMonthDec
    )
    // concernIndex is already pre-calculated by the ViewModel using calculateHabitConcernIndex.
    // Null means no assessment data for that month.
    val validScores = data.mapNotNull { it.concernIndex }
    var tooltipIndex by remember { mutableIntStateOf(-1) }

    Column {
        Box(modifier = modifier.pointerInput(data) {
            detectTapGestures { offset ->
                val pad = 18.dp.toPx()
                val cw = size.width - pad * 2
                val step = cw / (allMonths.size - 1).coerceAtLeast(1)
                val idx = ((offset.x - pad + step / 2) / step).toInt().coerceIn(0, allMonths.lastIndex)
                tooltipIndex = if (idx < data.size && data[idx].concernIndex != null && tooltipIndex != idx) idx else -1
            }
        }) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pad = 18.dp.toPx()
                val cw = size.width - pad * 2
                val ch = size.height - 54.dp.toPx()
                val baseY = pad + ch

                val minScore = if (validScores.isNotEmpty()) {
                    ((validScores.minOrNull() ?: 60f) - 8f).coerceAtLeast(0f)
                } else 0f
                val maxScore = if (validScores.isNotEmpty()) {
                    ((validScores.maxOrNull() ?: 90f) + 8f).coerceAtMost(100f)
                } else 100f
                val range = (maxScore - minScore).coerceAtLeast(1f)

                repeat(3) { line ->
                    val y = pad + ch * line / 2f
                    drawLine(
                        color = ChartGray.copy(alpha = 0.18f),
                        start = Offset(pad, y),
                        end = Offset(pad + cw, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Draw lines only between consecutive valid months (no bridging across gaps)
                val validIndices = data.indices.filter { data[it].concernIndex != null }
                for (i in 0 until validIndices.lastIndex) {
                    val fromIdx = validIndices[i]
                    val toIdx = validIndices[i + 1]
                    // Only connect consecutive valid months (no gaps)
                    if (toIdx == fromIdx + 1) {
                        val fromScore = data[fromIdx].concernIndex!!
                        val toScore = data[toIdx].concernIndex!!
                        val x1 = pad + fromIdx * cw / (allMonths.size - 1)
                        val y1 = baseY - ((fromScore - minScore) / range) * ch
                        val x2 = pad + toIdx * cw / (allMonths.size - 1)
                        val y2 = baseY - ((toScore - minScore) / range) * ch
                        drawLine(
                            color = PositiveColor,
                            start = Offset(x1, y1),
                            end = Offset(x2, y2),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Draw data points
                data.forEachIndexed { index, point ->
                    val x = pad + index * cw / (allMonths.size - 1)
                    if (point.concernIndex != null) {
                        val score = point.concernIndex
                        val y = baseY - ((score - minScore) / range) * ch
                        val selected = index == tooltipIndex
                        drawCircle(color = PositiveColor.copy(alpha = if (selected) 0.24f else 0.12f), radius = if (selected) 10.dp.toPx() else 6.dp.toPx(), center = Offset(x, y))
                        drawCircle(color = PositiveColor, radius = 4.dp.toPx(), center = Offset(x, y))
                        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = Offset(x, y))
                    } else {
                        // No-data month: render as a hollow gray marker (gap)
                        drawCircle(color = ChartGray.copy(alpha = 0.35f), radius = 5.dp.toPx(), center = Offset(x, baseY - ch * 0.45f))
                        drawCircle(color = Color.White, radius = 3.dp.toPx(), center = Offset(x, baseY - ch * 0.45f))
                    }
                }
            }

            if (tooltipIndex >= 0 && tooltipIndex < data.size) {
                val point = data[tooltipIndex]
                val month = allMonths[tooltipIndex]
                val tooltipText = if (point.concernIndex != null) {
                    val score = point.concernIndex.toInt()
                    // Habit Concern classification for the internal routine index, not clinical.
                    val classification = when {
                        score >= 78 -> strings.chartLowRisk
                        score >= 68 -> strings.chartModerateRisk
                        else -> strings.chartHighRisk
                    }
                    "$month  ${strings.yearHabitIndex} $score  |  $classification"
                } else {
                    "$month  ${strings.yearNoAssessmentData}"
                }
                Box(modifier = Modifier.fillMaxSize().padding(top = 4.dp), contentAlignment = Alignment.TopCenter) {
                    Text(
                        tooltipText,
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .background(Color(0xFF333333), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            allMonths.forEachIndexed { index, month ->
                Text(month, fontSize = 10.sp, color = Color.Gray, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun MajorImprovementsCard(behaviorData: BehaviorData, longestStreakDays: Int) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = SurfacePositive.copy(alpha = 0.42f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(strings.yearMajorImprovements, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            ImprovementRow("achievement", strings.yearProtectionStreak.replace("{0}", longestStreakDays.toString()), strings.yearStrongestContinuous, PositiveColor)
            Spacer(modifier = Modifier.height(10.dp))
            ImprovementRow("shield", strings.yearNightUsagePercent.replace("{0}", behaviorData.nightUsagePercent), strings.yearNextLongTerm, RiskMedium)
        }
    }
}

@Composable
private fun ImprovementRow(icon: String, title: String, helper: String, color: Color) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(imageVector = resolveIcon(icon), contentDescription = null, modifier = Modifier.size(18.dp), tint = color)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, lineHeight = 18.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(helper, fontSize = 13.sp, color = Color.DarkGray, lineHeight = 19.sp)
        }
    }
}

@Composable
private fun AnnualAchievementsCard(achievements: List<Achievement>) {
    val strings = LocalStrings.current
    if (achievements.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
            border = BorderStroke(ReportCardBorder, CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.yearAchievements, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(strings.yearNoAchievementsYet, fontSize = 13.sp, color = Color.Gray)
            }
        }
        return
    }

    // Prefer an unlocked achievement for the primary card; fall back to highest-progress IN_PROGRESS.
    val primary = achievements.firstOrNull { it.status == AchievementStatus.UNLOCKED }
        ?: achievements.maxByOrNull { parseAchievementProgress(it.progress) }
        ?: achievements.first()
    val rest = achievements.filterNot { it == primary }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(strings.yearAchievements, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryAchievementCard(primary)
            if (rest.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                rest.chunked(2).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { achievement ->
                            AchievementCard(achievement, Modifier.weight(1f))
                        }
                        if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun PrimaryAchievementCard(achievement: Achievement) {
    val strings = LocalStrings.current
    val accentColor = when (achievement.status) {
        AchievementStatus.UNLOCKED -> Amber
        AchievementStatus.IN_PROGRESS -> ChartBlue
        AchievementStatus.LOCKED -> Color.Gray
    }
    val footer = when (achievement.status) {
        AchievementStatus.UNLOCKED -> {
            if (achievement.unlockedAt.isNotBlank()) strings.yearUnlockedDate.replace("{0}", achievement.unlockedAt)
            else strings.yearUnlocked
        }
        AchievementStatus.IN_PROGRESS -> translateAchievementProgress(achievement.progress, strings).ifBlank { strings.yearInProgress }
        AchievementStatus.LOCKED -> strings.yearLocked
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E6)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = resolveIcon(achievement.icon), contentDescription = achievement.title, modifier = Modifier.size(22.dp), tint = accentColor)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(translateAchievementTitle(achievement.title, strings), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Spacer(modifier = Modifier.height(3.dp))
                Text(translateAchievementDesc(achievement.description, strings), fontSize = 13.sp, color = Color.DarkGray, lineHeight = 18.sp)
            }
            Text(footer, fontSize = 11.sp, color = accentColor, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun SuggestionCard(title: String, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceSuggestion),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(imageVector = AppIcons.FlickerGuide, contentDescription = null, modifier = Modifier.size(18.dp), tint = ScreenTimeColor)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(message, fontSize = 13.sp, color = Color.DarkGray, lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun AchievementCard(achievement: Achievement, modifier: Modifier) {
    val strings = LocalStrings.current
    val color = when (achievement.status) {
        AchievementStatus.UNLOCKED -> Teal
        AchievementStatus.IN_PROGRESS -> Amber
        AchievementStatus.LOCKED -> Color.Gray
    }
    val opacity = if (achievement.status == AchievementStatus.LOCKED) 0.55f else 1f
    Card(
        modifier = modifier.height(122.dp).alpha(opacity),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceGray),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = resolveIcon(achievement.icon),
                contentDescription = achievement.title,
                modifier = Modifier.size(18.dp),
                tint = color
            )
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                translateAchievementTitle(achievement.title, strings),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 2,
                lineHeight = 17.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            val footer = when (achievement.status) {
                AchievementStatus.UNLOCKED -> strings.yearUnlockedDate.replace("{0}", achievement.unlockedAt.substringAfter("-").replace("-", "/"))
                AchievementStatus.IN_PROGRESS -> translateAchievementProgress(achievement.progress, strings).ifBlank { strings.yearInProgress }
                AchievementStatus.LOCKED -> strings.yearLocked
            }
            Text(footer, fontSize = 11.sp, color = color, fontWeight = FontWeight.Medium, maxLines = 2, lineHeight = 15.sp)
            if (achievement.status == AchievementStatus.IN_PROGRESS) {
                Spacer(modifier = Modifier.height(5.dp))
                LinearProgressIndicator(
                    progress = { parseAchievementProgress(achievement.progress) },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(ProgressTrackShape),
                    color = color,
                    trackColor = ChartGray.copy(alpha = 0.25f)
                )
            }
        }
    }
}

private fun parseAchievementProgress(progress: String): Float {
    val parts = progress.split("/")
    if (parts.size < 2) return 0f
    val current = parts[0].filter { it.isDigit() }.toFloatOrNull() ?: return 0f
    val total = parts[1].filter { it.isDigit() }.toFloatOrNull() ?: return 0f
    if (total <= 0f) return 0f
    return (current / total).coerceIn(0f, 1f)
}

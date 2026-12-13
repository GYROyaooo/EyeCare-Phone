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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.report.ChartCard
import com.gyroyaooo.eyecare.ui.report.DailyBar
import com.gyroyaooo.eyecare.ui.report.DayBreak
import com.gyroyaooo.eyecare.ui.report.InsightsCard
import com.gyroyaooo.eyecare.ui.report.MetricGrid
import com.gyroyaooo.eyecare.ui.report.PeriodDetail
import com.gyroyaooo.eyecare.ui.report.ReportInsight
import com.gyroyaooo.eyecare.ui.report.RiskPoint
import com.gyroyaooo.eyecare.ui.report.SummaryMessageCard
import com.gyroyaooo.eyecare.ui.report.WeekSummary
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateReportMessage
import com.gyroyaooo.eyecare.ui.i18n.translateDayName

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val Amber = Color(0xFFFFA726)
private val ChartGray = Color(0xFFB0BEC5)
private val TextPrimary = Color(0xFF1C1B1F)
private val PositiveColor = Emerald
private val CardBorder = Color(0xFFE7EEF3)
private val SurfaceSuggestion = Color(0xFFF1F7FF)
private val ReportCardBorder = 1.dp
private val ReportModuleGap = 24.dp
private val ReportChartHeight = 280.dp

@Composable
fun WeekDetailContent(
    detail: PeriodDetail,
    weeklyBars: List<DailyBar>,
    dailyBreaks: List<DayBreak>,
    riskTrend: List<RiskPoint>,
    weekSummary: WeekSummary,
    insights: List<ReportInsight>
) {
    val strings = LocalStrings.current
    SummaryMessageCard(
        icon = AppIcons.Report,
        title = strings.weekSummary,
        message = translateReportMessage(weekSummary.summary, strings),
        color = Teal
    )

    Spacer(modifier = Modifier.height(ReportModuleGap))

    MetricGrid(stats = detail.stats)

    Spacer(modifier = Modifier.height(ReportModuleGap))

    ChartCard(title = strings.weekScreenTimeChart, subtitle = strings.reportStatScreenTime) {
        InteractiveBarChart(
            bars = weeklyBars,
            modifier = Modifier.fillMaxWidth().height(ReportChartHeight),
            highlightLast = false
        )
    }

    Spacer(modifier = Modifier.height(ReportModuleGap))

    ChartCard(title = strings.weekDailyBreaks, subtitle = strings.reportBreaksCompleted) {
        BreakBarChart(
            breaks = dailyBreaks,
            modifier = Modifier.fillMaxWidth().height(ReportChartHeight)
        )
    }

    Spacer(modifier = Modifier.height(ReportModuleGap))

    ChartCard(title = strings.weekHabitConcernDist, subtitle = strings.weekHabitConcernDistSubtitle) {
        StackedAreaChart(
            data = riskTrend,
            modifier = Modifier.fillMaxWidth().height(ReportChartHeight)
        )
    }

    Spacer(modifier = Modifier.height(ReportModuleGap))

    WeeklyHighlightsCard(weekSummary)

    Spacer(modifier = Modifier.height(ReportModuleGap))

    InsightsCard(title = strings.weekInsight, insights = insights)

    Spacer(modifier = Modifier.height(ReportModuleGap))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceSuggestion),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = AppIcons.FlickerGuide,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Emerald
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                translateReportMessage(detail.description, strings),
                fontSize = 13.sp,
                color = Color.DarkGray,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun WeeklyHighlightsCard(summary: WeekSummary) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(strings.weekHighlights, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MiniFact(strings.weekLowestScreen, summary.lowestScreenDay, Emerald, Modifier.weight(1f))
                MiniFact(strings.weekHighestScreen, summary.highestScreenDay, Amber, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MiniFact(strings.weekAvgBreaks, translateReportMessage(summary.avgBreaksPerDay, strings), Teal, Modifier.weight(1f))
                MiniFact(strings.weekNightUsage, translateReportMessage(summary.nightUsageChange, strings), Amber, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MiniFact(title: String, value: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .height(96.dp)
            .clip(IconContainerShape)
            .background(color.copy(alpha = 0.09f))
            .padding(12.dp)
    ) {
        Text(title, fontSize = 12.sp, color = Color.Gray, lineHeight = 16.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            value.ifBlank { "--" },
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun BreakBarChart(breaks: List<DayBreak>, modifier: Modifier) {
    val strings = LocalStrings.current
    var tooltipIndex by remember { mutableIntStateOf(-1) }
    val maxVal = breaks.maxOfOrNull { it.count } ?: 0

    if (breaks.isEmpty() || maxVal <= 0) {
        EmptyChartState(message = strings.weekNoBreakData)
        return
    }

    Column {
        Box(modifier = modifier.pointerInput(breaks) {
            detectTapGestures { offset ->
                val barCount = breaks.size
                val gap = 12.dp.toPx()
                val totalGap = gap * (barCount + 1)
                val barWidth = (size.width - totalGap) / barCount
                val idx = ((offset.x - gap) / (barWidth + gap)).toInt().coerceIn(0, barCount - 1)
                tooltipIndex = if (tooltipIndex == idx) -1 else idx
            }
        }) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val barCount = breaks.size
                val gap = 12.dp.toPx()
                val totalGap = gap * (barCount + 1)
                val barWidth = (size.width - totalGap) / barCount
                val ch = size.height - 22.dp.toPx()
                val baseY = ch

                breaks.forEachIndexed { index, item ->
                    val barH = (item.count.toFloat() / (maxVal * 1.2f)) * ch
                    val x = gap + index * (barWidth + gap)

                    drawRoundRect(
                        color = PositiveColor.copy(alpha = 0.72f),
                        topLeft = Offset(x, baseY - barH),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }
            if (tooltipIndex >= 0 && tooltipIndex < breaks.size) {
                val item = breaks[tooltipIndex]
                Box(modifier = Modifier.fillMaxSize().padding(top = 2.dp), contentAlignment = Alignment.TopCenter) {
                    Text(
                        "${translateDayName(item.day, strings)}  ${item.count}${strings.reportBreakCountLabel}",
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .background(Color(0xFF333333), RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            breaks.forEach { item ->
                Text(translateDayName(item.day, strings), fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)
            }
        }
    }
}

package com.gyroyaooo.eyecare.ui.report.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.report.CalendarDay
import com.gyroyaooo.eyecare.ui.report.ChartCard
import com.gyroyaooo.eyecare.ui.report.InsightsCard
import com.gyroyaooo.eyecare.ui.report.MetricGrid
import com.gyroyaooo.eyecare.ui.report.MonthSummary
import com.gyroyaooo.eyecare.ui.report.PeriodDetail
import com.gyroyaooo.eyecare.ui.report.ReportInsight
import com.gyroyaooo.eyecare.ui.report.RiskPoint
import com.gyroyaooo.eyecare.ui.report.SummaryMessageCard
import com.gyroyaooo.eyecare.ui.report.TrendPoint
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateReportMessage
import com.gyroyaooo.eyecare.ui.i18n.translateReportTip

private val Teal = Color(0xFF009688)
private val TealDark = Color(0xFF00796B)
private val Emerald = Color(0xFF43A047)
private val Amber = Color(0xFFFFA726)
private val ChartBlue = Color(0xFF2F80ED)
private val TextPrimary = Color(0xFF1C1B1F)
private val ScreenTimeColor = ChartBlue
private val CardBorder = Color(0xFFE7EEF3)
private val SurfaceSuggestion = Color(0xFFF1F7FF)
private val ReportCardBorder = 1.dp
private val ReportModuleGap = 24.dp
private val ReportChartHeight = 280.dp

@Composable
fun MonthDetailContent(
    detail: PeriodDetail,
    monthlyTrend: List<TrendPoint>,
    riskTrend: List<RiskPoint>,
    calendar: List<CalendarDay>,
    tips: List<String>,
    monthSummary: MonthSummary,
    insights: List<ReportInsight>
) {
    val strings = LocalStrings.current
    SummaryMessageCard(
        icon = AppIcons.Plan,
        title = strings.monthSummary,
        message = translateReportMessage(monthSummary.summary, strings),
        color = Teal
    )

    Spacer(modifier = Modifier.height(ReportModuleGap))

    MetricGrid(stats = detail.stats)

    Spacer(modifier = Modifier.height(ReportModuleGap))

    ChartCard(title = strings.monthScreenTimeTrend, subtitle = strings.monthDailyScreenTime) {
        InteractiveLineChart(
            points = monthlyTrend,
            color = ScreenTimeColor,
            suffix = "h",
            modifier = Modifier.fillMaxWidth().height(ReportChartHeight)
        )
    }

    Spacer(modifier = Modifier.height(ReportModuleGap))

    ChartCard(title = strings.monthScreenTimeHeatmap, subtitle = strings.monthDailyUsageIntensity) {
        CalendarHeatmap(days = calendar)
    }

    Spacer(modifier = Modifier.height(ReportModuleGap))

    ChartCard(title = strings.monthHabitConcernWeekly, subtitle = strings.monthHabitConcernBreakdown) {
        StackedAreaChart(
            data = riskTrend,
            modifier = Modifier.fillMaxWidth().height(ReportChartHeight)
        )
    }

    Spacer(modifier = Modifier.height(ReportModuleGap))

    MonthlySummaryCard(monthSummary)

    Spacer(modifier = Modifier.height(ReportModuleGap))

    InsightsCard(title = strings.monthInsight, insights = insights)

    Spacer(modifier = Modifier.height(ReportModuleGap))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceSuggestion),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                strings.monthSuggestions,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = TealDark
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tips.take(3).forEach { tip ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier.width(16.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Text("•", fontSize = 13.sp, color = ScreenTimeColor, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            translateReportTip(tip, strings),
                            modifier = Modifier.weight(1f),
                            fontSize = 13.sp,
                            color = Color.DarkGray,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlySummaryCard(summary: MonthSummary) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(strings.monthVsLast, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            Text(translateReportMessage(summary.vsLastMonth, strings), fontSize = 13.sp, color = Emerald, lineHeight = 19.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(strings.monthMainImprovement, fontSize = 12.sp, color = Color.Gray)
            Text(translateReportMessage(summary.improvement, strings), fontSize = 13.sp, color = Color.DarkGray, lineHeight = 19.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(strings.monthMainConcern, fontSize = 12.sp, color = Color.Gray)
            Text(translateReportMessage(summary.mainRisk, strings), fontSize = 13.sp, color = Amber, lineHeight = 19.sp)
        }
    }
}

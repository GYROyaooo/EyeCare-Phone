package com.gyroyaooo.eyecare.ui.report.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.report.BehaviorData
import com.gyroyaooo.eyecare.ui.report.ChartCard
import com.gyroyaooo.eyecare.ui.report.DailyBar
import com.gyroyaooo.eyecare.ui.report.HabitOverview
import com.gyroyaooo.eyecare.ui.report.InsightsCard
import com.gyroyaooo.eyecare.ui.report.MetricGrid
import com.gyroyaooo.eyecare.ui.report.ReportInsight
import com.gyroyaooo.eyecare.ui.report.RiskPoint
import com.gyroyaooo.eyecare.ui.report.SummaryStat
import com.gyroyaooo.eyecare.ui.report.SummaryMessageCard
import com.gyroyaooo.eyecare.ui.report.TrendPoint
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateHabitStatus
import com.gyroyaooo.eyecare.ui.i18n.translateBehaviorAnalysis
import com.gyroyaooo.eyecare.ui.i18n.translateReportMessage
import com.gyroyaooo.eyecare.ui.i18n.translateNoDataLabel

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val Amber = Color(0xFFFFA726)
private val Red = Color(0xFFE53935)
private val ChartBlue = Color(0xFF2F80ED)
private val ChartGray = Color(0xFFB0BEC5)
private val TextPrimary = Color(0xFF1C1B1F)
private val PositiveColor = Emerald
private val RiskMedium = Amber
private val ScreenTimeColor = ChartBlue
private val SurfaceInsight = Color(0xFFFFF9E8)
private val CardBorder = Color(0xFFE7EEF3)
private val ReportCardBorder = 1.dp
private val ReportChartHeight = 280.dp

@Composable
fun OverallReport(
    overallSummary: String,
    healthOverview: HabitOverview,
    summaryStats: List<SummaryStat>,
    weeklyBars: List<DailyBar>,
    breakTrend: List<TrendPoint>,
    riskTrend: List<RiskPoint>,
    insights: List<ReportInsight>,
    behaviorData: BehaviorData
) {
    val strings = LocalStrings.current
    SummaryMessageCard(
        icon = AppIcons.Report,
        title = strings.overallSummary,
        message = translateReportMessage(overallSummary, strings),
        color = PositiveColor
    )

    Spacer(modifier = Modifier.height(16.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceInsight)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Text("📣", fontSize = 14.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                strings.reportHealthDisclaimer,
                fontSize = 11.sp,
                color = Color(0xFF666666),
                lineHeight = 16.sp
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    MetricGrid(stats = summaryStats)

    Spacer(modifier = Modifier.height(24.dp))

    HabitOverviewCard(overview = healthOverview)

    Spacer(modifier = Modifier.height(24.dp))

    ChartCard(title = strings.overallRecent7, subtitle = strings.overallDailyScreenTime) {
        InteractiveBarChart(
            bars = weeklyBars,
            modifier = Modifier.fillMaxWidth().height(ReportChartHeight),
            highlightLast = true
        )
    }

    Spacer(modifier = Modifier.height(24.dp))

    ChartCard(title = strings.overallEyeCareCompletion, subtitle = strings.overallBreakRate) {
        InteractiveLineChart(
            points = breakTrend,
            color = Emerald,
            suffix = "%",
            modifier = Modifier.fillMaxWidth().height(ReportChartHeight)
        )
    }

    Spacer(modifier = Modifier.height(24.dp))

    ChartCard(title = strings.overallHabitConcernTrend, subtitle = strings.overallHabitConcernDescDetail) {
        StackedAreaChart(
            data = riskTrend,
            modifier = Modifier.fillMaxWidth().height(ReportChartHeight)
        )
    }

    Spacer(modifier = Modifier.height(24.dp))

    InsightsCard(title = strings.overallInsight, insights = insights)

    Spacer(modifier = Modifier.height(24.dp))

    Text(
        strings.overallBehaviorAnalysis,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = TextPrimary
    )
    Spacer(modifier = Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BehaviorCard(
            title = strings.overallLongestUsage,
            value = behaviorData.longestUsage,
            vsLabel = strings.overallVsLastWeek,
            vsValue = behaviorData.longestVsLast,
            color = Red,
            modifier = Modifier.weight(1f)
        )
        BehaviorCard(
            title = strings.overallNightUsage,
            value = translateNoDataLabel(behaviorData.nightUsagePercent, strings),
            vsLabel = strings.overallVsLastWeek,
            vsValue = behaviorData.nightVsLast,
            color = Amber,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
private fun HabitOverviewCard(overview: HabitOverview) {
    val strings = LocalStrings.current
    val statusColor = when (overview.status) {
        "Consistent" -> Emerald
        "Building" -> Teal
        "Getting Started" -> Amber
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(translateHabitStatus(overview.title, strings), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        translateReportMessage(overview.summary, strings),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                Text(
                    translateHabitStatus(overview.status, strings),
                    fontSize = 12.sp,
                    color = statusColor,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(SmallChipShape)
                        .background(statusColor.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    overview.score.toString(),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.overallScore100, fontSize = 15.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 8.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(translateHabitStatus(overview.trend, strings), fontSize = 12.sp, color = statusColor, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(translateReportMessage(overview.summary, strings), fontSize = 13.sp, color = Color.DarkGray, lineHeight = 19.sp)
        }
    }
}

@Composable
private fun BehaviorCard(
    title: String,
    value: String,
    vsLabel: String,
    vsValue: String,
    color: Color,
    modifier: Modifier
) {
    Card(
        modifier = modifier,
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, fontSize = 12.sp, color = Color.Gray, lineHeight = 16.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text(vsLabel, fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Text(vsValue, fontSize = 11.sp, color = Emerald, fontWeight = FontWeight.Medium)
            }
        }
    }
}

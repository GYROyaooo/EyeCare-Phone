package com.gyroyaooo.eyecare.ui.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gyroyaooo.eyecare.data.SessionManager
import com.gyroyaooo.eyecare.ui.report.components.DayDetailContent
import com.gyroyaooo.eyecare.ui.report.components.MonthDetailContent
import com.gyroyaooo.eyecare.ui.report.components.OverallReport
import com.gyroyaooo.eyecare.ui.report.components.WeekDetailContent
import com.gyroyaooo.eyecare.ui.report.components.YearDetailContent
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateReportMessage
import com.gyroyaooo.eyecare.ui.i18n.translateStatLabel
import com.gyroyaooo.eyecare.ui.i18n.translateUnit
import com.gyroyaooo.eyecare.ui.i18n.translateNoDataLabel
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.ChipShape
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.ProgressTrackShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.theme.resolveIcon

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val Amber = Color(0xFFFFA726)
private val Red = Color(0xFFE53935)
private val ChartBlue = Color(0xFF2F80ED)
private val ChartGray = Color(0xFFB0BEC5)
private val TealLight = Color(0xFFE0F2F1)
private val SurfaceGray = Color(0xFFF8F8F8)
private val TextPrimary = Color(0xFF1C1B1F)
private val RiskMedium = Amber
private val PositiveColor = Emerald
private val ScreenTimeColor = ChartBlue
private val SurfaceSummary = Color(0xFFF0FAF6)
private val SurfaceWarning = Color(0xFFFFF3E0)
private val SurfaceInsight = Color(0xFFFFF9E8)
private val SurfaceAchievement = Color(0xFFEFF6FF)
private val SurfaceSuggestion = Color(0xFFF1F7FF)
private val CardBorder = Color(0xFFE7EEF3)
private val ReportCardBorder = 1.dp

private data class SummaryDisplay(
    val title: String,
    val period: String,
    val headline: String,
    val description: String,
    val highlights: List<SummaryHighlight>,
    val badge: String?
)

private data class SummaryHighlight(
    val value: String,
    val label: String,
    val color: Color
)

@Composable
fun ReportScreen(
    viewModel: ReportViewModel = viewModel(key = "report-${SessionManager.getUserId()}"),
    onGoToDashboard: () -> Unit = {}
) {
    ReportHomeScreen(viewModel = viewModel, onGoToDashboard = onGoToDashboard)
}

@Composable
private fun ReportHomeScreen(
    viewModel: ReportViewModel,
    onGoToDashboard: () -> Unit
) {
    val selectedPeriod by viewModel.selectedPeriod.collectAsState()
    val summaryStats by viewModel.summaryStats.collectAsState()
    val weeklyBars by viewModel.weeklyBars.collectAsState()
    val dailyBreaks by viewModel.dailyBreaks.collectAsState()
    val breakTrend by viewModel.breakTrend.collectAsState()
    val riskTrend by viewModel.riskTrend.collectAsState()
    val weeklyRiskDistribution by viewModel.weeklyRiskDistribution.collectAsState()
    val monthlyTrend by viewModel.monthlyTrend.collectAsState()
    val monthCalendar by viewModel.monthCalendar.collectAsState()
    val yearAchievements by viewModel.yearAchievements.collectAsState()
    val improvementTips by viewModel.improvementTips.collectAsState()
    val yearlyRiskTrend by viewModel.yearlyRiskTrend.collectAsState()
    val annualHabitPoints by viewModel.annualHabitPoints.collectAsState()
    val behaviorData by viewModel.behaviorData.collectAsState()
    val hasDayData by viewModel.hasDayData.collectAsState()
    val selectedDay by viewModel.selectedDay.collectAsState()
    val selectedWeek by viewModel.selectedWeek.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()
    val overallSummary = viewModel.getOverallSummary()
    val healthOverview = viewModel.getHabitOverview()
    val insights = viewModel.getInsights(selectedPeriod)
    val periodDetail = viewModel.getPeriodDetail()
    val timelineEvents = viewModel.getTimelineEvents()
    val weekSummary = viewModel.getWeekSummary()
    val monthSummary = viewModel.getMonthSummary()
    val yearSummary = viewModel.getYearSummary()
    val scrollState = rememberScrollState()
    val canGoPrevious = viewModel.canGoPrevious()
    val strings = LocalStrings.current
    val canGoNext = viewModel.canGoNext()

    LaunchedEffect(selectedPeriod) {
        scrollState.scrollTo(0)
    }

    val periods = listOf(
        ReportPeriod.OVERALL to strings.reportOverall,
        ReportPeriod.DAY to strings.reportDay,
        ReportPeriod.WEEK to strings.reportWeek,
        ReportPeriod.MONTH to strings.reportMonth,
        ReportPeriod.YEAR to strings.reportYear
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(WindowInsets.statusBars.asPaddingValues())
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .border(0.5.dp, ChartGray.copy(alpha = 0.24f), RoundedCornerShape(0.dp))
        ) {
            Text(strings.reportTitleLabel, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(10.dp))

            ReportPeriodTabs(
                periods = periods,
                selectedPeriod = selectedPeriod,
                onSelect = viewModel::selectPeriod
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {

        if (selectedPeriod != ReportPeriod.OVERALL) {
            val dateLabel = when (selectedPeriod) {
                ReportPeriod.DAY -> selectedDay
                ReportPeriod.WEEK -> selectedWeek
                ReportPeriod.MONTH -> selectedMonth
                ReportPeriod.YEAR -> selectedYear
                ReportPeriod.OVERALL -> ""
            }
            DatePickerRow(
                date = dateLabel,
                onPrevious = viewModel::previousDate,
                onNext = viewModel::nextDate,
                canPrevious = canGoPrevious,
                canNext = canGoNext
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        when (selectedPeriod) {
            ReportPeriod.OVERALL -> OverallReport(
                overallSummary = overallSummary,
                healthOverview = healthOverview,
                summaryStats = summaryStats,
                weeklyBars = weeklyBars,
                breakTrend = breakTrend,
                riskTrend = riskTrend,
                insights = insights,
                behaviorData = behaviorData
            )
            ReportPeriod.DAY -> DayDetailContent(periodDetail, hasDayData, timelineEvents, insights, onGoToDashboard)
            ReportPeriod.WEEK -> WeekDetailContent(periodDetail, weeklyBars, dailyBreaks, weeklyRiskDistribution, weekSummary, insights)
            ReportPeriod.MONTH -> MonthDetailContent(periodDetail, monthlyTrend, riskTrend, monthCalendar, improvementTips, monthSummary, insights)
            ReportPeriod.YEAR -> YearDetailContent(periodDetail, yearAchievements, behaviorData, yearlyRiskTrend, annualHabitPoints, yearSummary, insights, selectedYear)
        }

        Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun ReportPeriodTabs(
    periods: List<Pair<ReportPeriod, String>>,
    selectedPeriod: ReportPeriod,
    onSelect: (ReportPeriod) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(SurfaceGray)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        periods.forEach { (period, label) ->
            val selected = selectedPeriod == period
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(SmallChipShape)
                    .background(if (selected) TealLight else Color.Transparent)
                    .clickable { onSelect(period) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) Teal else Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun MetricGrid(stats: List<SummaryStat>) {
    val safeStats = stats.take(4)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            safeStats.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { stat -> StatTile(stat, Modifier.weight(1f)) }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StatTile(stat: SummaryStat, modifier: Modifier) {
    val strings = LocalStrings.current
    val accent = statAccentColor(stat)
    Card(
        modifier = modifier.height(106.dp),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceGray),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = resolveIcon(stat.icon),
                    contentDescription = stat.label,
                    modifier = Modifier.size(18.dp),
                    tint = accent
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    translateStatLabel(stat.label, strings),
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 13.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    stat.value.ifBlank { "--" },
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (stat.unit.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(translateUnit(stat.unit, strings), fontSize = 11.sp, color = Color.Gray)
                }
            }
            if (stat.change.isNotBlank()) {
                Spacer(modifier = Modifier.height(5.dp))
                Text(translateNoDataLabel(stat.change, strings), fontSize = 11.sp, color = accent, fontWeight = FontWeight.Medium)
            }
        }
    }
}

private fun statAccentColor(stat: SummaryStat): Color {
    val key = "${stat.label} ${stat.icon}".lowercase()
    return when {
        "screen" in key || "phone" in key -> ScreenTimeColor
        "break" in key || "completed" in key -> PositiveColor
        "risk" in key || "warning" in key -> RiskMedium
        else -> Teal
    }
}

@Composable
fun InsightsCard(title: String, insights: List<ReportInsight>) {
    val strings = LocalStrings.current
    val safeInsights = if (insights.isEmpty()) listOf(ReportInsight("Info", strings.reportNoDataInsightMsg)) else insights
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceInsight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                safeInsights.take(3).forEach { insight ->
                    val color = when (insight.type) {
                        "Summary" -> PositiveColor
                        "Activity" -> RiskMedium
                        "Tip" -> ScreenTimeColor
                        "Info" -> PositiveColor
                        "Screen Time" -> ScreenTimeColor
                        else -> Color.Gray
                    }
                    InsightRow(message = translateReportMessage(insight.message, strings), color = color)
                }
            }
        }
    }
}

@Composable
private fun InsightRow(message: String, color: Color) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier.width(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 7.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            message,
            modifier = Modifier.weight(1f),
            fontSize = 13.sp,
            color = Color.DarkGray,
            lineHeight = 20.sp
        )
    }
}

@Composable
fun ChartCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextPrimary)
            if (subtitle.isNotEmpty()) {
                Text(subtitle, fontSize = 12.sp, color = Color.Gray, lineHeight = 16.sp)
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun DatePickerRow(
    date: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    canPrevious: Boolean,
    canNext: Boolean
) {
    val strings = LocalStrings.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .clip(CardShape)
                .background(SurfaceGray)
                .border(ReportCardBorder, CardBorder, CardShape)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DateArrowButton(
                icon = AppIcons.ArrowBack,
                contentDescription = strings.reportPreviousCD,
                enabled = canPrevious,
                onClick = onPrevious
            )
            Text(
                date,
                modifier = Modifier.width(164.dp),
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            DateArrowButton(
                icon = AppIcons.ArrowForward,
                contentDescription = strings.reportNextCD,
                enabled = canNext,
                onClick = onNext
            )
        }
    }
}

@Composable
private fun DateArrowButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (enabled) Color.White else ChartGray.copy(alpha = 0.12f))
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.45f),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp),
            tint = if (enabled) Teal else Color.Gray
        )
    }
}

@Composable
fun SummaryMessageCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
    color: Color
) {
    val strings = LocalStrings.current
    val display = remember(title, message) { buildSummaryDisplay(title, message, strings) }
    ReportSummaryCard(display = display, icon = icon, tone = color)
}

@Composable
private fun ReportSummaryCard(
    display: SummaryDisplay,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tone: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 104.dp),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = summaryBackground(tone)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(72.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(tone.copy(alpha = 0.6f))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = tone
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        display.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.DarkGray,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        display.period,
                        fontSize = 11.sp,
                        color = tone,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(SmallChipShape)
                            .background(Color.White.copy(alpha = 0.72f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    display.headline,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    lineHeight = 23.sp
                )
                if (display.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        display.description,
                        fontSize = 13.sp,
                        color = Color.DarkGray,
                        lineHeight = 19.sp
                    )
                }
                if (display.highlights.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        display.highlights.take(3).forEach { highlight ->
                            SummaryHighlightChip(highlight, Modifier.weight(1f))
                        }
                    }
                }
                display.badge?.let { badge ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .clip(SmallChipShape)
                            .background(Color.White.copy(alpha = 0.72f))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = AppIcons.Achievement,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = Amber
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            badge,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryHighlightChip(highlight: SummaryHighlight, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(SmallChipShape)
            .background(Color.White.copy(alpha = 0.78f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            highlight.value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = highlight.color,
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            highlight.label,
            fontSize = 11.sp,
            color = Color.Gray,
            lineHeight = 14.sp
        )
    }
}

private fun summaryBackground(tone: Color): Color {
    return when (tone) {
        Amber, RiskMedium -> SurfaceWarning.copy(alpha = 0.42f)
        Red, Color(0xFFE53935) -> Color(0xFFFFF1F1)
        ChartBlue, ScreenTimeColor -> SurfaceSuggestion.copy(alpha = 0.72f)
        else -> SurfaceSummary
    }
}

private fun buildSummaryDisplay(title: String, message: String, strings: com.gyroyaooo.eyecare.ui.i18n.AppStrings): SummaryDisplay {
    val cleanMessage = message.ifBlank { strings.reportNoDataSummaryMsg }.trim()
    val reportPrefix = cleanMessage.substringBefore(":", missingDelimiterValue = "")
    val hasReportTitle = (reportPrefix.contains("Report", ignoreCase = true) || reportPrefix.contains(strings.reportTitleLabel, ignoreCase = true)) && reportPrefix.length in 8..60
    val body = if (hasReportTitle) cleanMessage.substringAfter(":").trim() else cleanMessage
    val sentences = body
        .split(Regex("(?<=[.!?])\\s+"))
        .map { it.trim().trimEnd('.') }
        .filter { it.isNotBlank() }

    val period = title.substringBefore(" ").ifBlank { strings.reportTitleLabel }
    val headline = cleanMessage.take(80)
    val description = if (sentences.size > 1) sentences.drop(1).joinToString(". ") + "." else ""

    val highlights = sentences.take(3).mapIndexed { _, s ->
        val parts = s.split(" ", limit = 3)
        SummaryHighlight(
            parts.getOrElse(0) { "--" },
            parts.getOrElse(1) { "" },
            PositiveColor
        )
    }

    return SummaryDisplay(
        title = if (hasReportTitle) strings.reportAnnualSummaryLabel else title,
        period = period,
        headline = headline,
        description = description,
        highlights = highlights,
        badge = null
    )
}


@Composable
private fun DayStatRow(stat: SummaryStat) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = resolveIcon(stat.icon),
                    contentDescription = stat.label,
                    modifier = Modifier.size(22.dp),
                    tint = Teal
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(translateStatLabel(stat.label, strings), fontSize = 14.sp, color = Color.DarkGray)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(stat.value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                if (stat.unit.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(translateUnit(stat.unit, strings), fontSize = 11.sp, color = Color.Gray)
                }
            }
        }
    }
}

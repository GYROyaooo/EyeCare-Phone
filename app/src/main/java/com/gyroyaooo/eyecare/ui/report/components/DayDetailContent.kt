package com.gyroyaooo.eyecare.ui.report.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.gyroyaooo.eyecare.ui.report.InsightsCard
import com.gyroyaooo.eyecare.ui.report.MetricGrid
import com.gyroyaooo.eyecare.ui.report.PeriodDetail
import com.gyroyaooo.eyecare.ui.report.ReportInsight
import com.gyroyaooo.eyecare.ui.report.SummaryMessageCard
import com.gyroyaooo.eyecare.ui.report.TimelineEvent
import com.gyroyaooo.eyecare.ui.report.TimelineStatus
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateReportMessage
import com.gyroyaooo.eyecare.ui.i18n.translateTimelineType
import com.gyroyaooo.eyecare.ui.i18n.translateNoDataLabel
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape

private val Emerald = Color(0xFF43A047)
private val Amber = Color(0xFFFFA726)
private val Red = Color(0xFFE53935)
private val ChartBlue = Color(0xFF2F80ED)
private val ChartGray = Color(0xFFB0BEC5)
private val SurfaceGray = Color(0xFFF8F8F8)
private val TextPrimary = Color(0xFF1C1B1F)
private val CardBorder = Color(0xFFE7EEF3)
private val ReportCardBorder = 1.dp
private val ReportModuleGap = 24.dp

@Composable
fun DayDetailContent(
    detail: PeriodDetail,
    hasData: Boolean,
    timelineEvents: List<TimelineEvent>,
    insights: List<ReportInsight>,
    onGoToDashboard: () -> Unit
) {
    val strings = LocalStrings.current
    if (!hasData) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
            border = BorderStroke(ReportCardBorder, CardBorder)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = AppIcons.EmptyState,
                    contentDescription = null,
                    modifier = Modifier.size(46.dp),
                    tint = ChartGray
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    strings.dayNoRecord,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    strings.dayNoRecordDesc,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    translateReportMessage(insights.firstOrNull()?.message ?: strings.dayNoInsightYet, strings),
                    fontSize = 13.sp,
                    color = Color.Gray,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clip(SmallChipShape)
                        .background(SurfaceGray)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onGoToDashboard,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688)),
                    shape = SmallButtonShape
                ) {
                    Text(strings.dayGoDashboard, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        return
    }

    SummaryMessageCard(
        icon = AppIcons.EyeMuscle,
        title = strings.daySummary,
        message = translateReportMessage(detail.description, strings),
        color = Emerald
    )

    Spacer(modifier = Modifier.height(ReportModuleGap))

    MetricGrid(stats = detail.stats)

    Spacer(modifier = Modifier.height(ReportModuleGap))

    TimelineCard(events = timelineEvents)

    Spacer(modifier = Modifier.height(ReportModuleGap))

    InsightsCard(title = strings.dayInsight, insights = insights)
}

@Composable
private fun TimelineCard(events: List<TimelineEvent>) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(ReportCardBorder, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(strings.dayTimeline, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            if (events.isEmpty()) {
                Text(strings.dayNoTimeline, fontSize = 12.sp, color = Color.Gray)
            } else {
                events.forEachIndexed { index, event ->
                    TimelineRow(event = event, isLast = index == events.lastIndex)
                }
            }
        }
    }
}

@Composable
private fun TimelineRow(event: TimelineEvent, isLast: Boolean) {
    val strings = LocalStrings.current
    val color = when (event.status) {
        TimelineStatus.COMPLETED -> Emerald
        TimelineStatus.NORMAL -> ChartBlue
        TimelineStatus.WARNING -> Amber
        TimelineStatus.RISK -> Red
    }
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
            if (!isLast) {
                Box(modifier = Modifier.width(1.dp).height(52.dp).background(ChartGray.copy(alpha = 0.35f)))
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f).padding(bottom = if (isLast) 0.dp else 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(event.time, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = color)
                Spacer(modifier = Modifier.width(8.dp))
                Text(translateTimelineType(event.type, strings), fontSize = 11.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(translateReportMessage(event.title, strings), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
            Spacer(modifier = Modifier.height(3.dp))
            Text(translateReportMessage(event.description, strings), fontSize = 12.sp, color = Color.Gray, lineHeight = 17.sp)
        }
    }
}

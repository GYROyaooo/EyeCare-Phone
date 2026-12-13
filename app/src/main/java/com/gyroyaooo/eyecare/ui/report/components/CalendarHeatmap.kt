package com.gyroyaooo.eyecare.ui.report.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.report.CalendarDay
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.AppStrings

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val Amber = Color(0xFFFFA726)
private val Red = Color(0xFFE53935)
private val TealLight = Color(0xFFE0F2F1)
private val SurfaceGray = Color(0xFFF8F8F8)
private val UntrackedGray = Color(0xFFE0E0E0)
private val TextPrimary = Color(0xFF1C1B1F)

@Composable
fun CalendarHeatmap(days: List<CalendarDay>) {
    val strings = LocalStrings.current
    val columns = 7
    // Active days are either tracked or have a non-empty date (placeholder cells are empty)
    val activeDays = days.filter { it.date.isNotEmpty() }
    val trackedDays = activeDays.filter { it.screenTimeTracked }
    val maxMillis = trackedDays.maxOfOrNull { it.screenTimeMillis } ?: 0L
    var selectedDay by remember { mutableStateOf<CalendarDay?>(null) }

    if (activeDays.isEmpty()) {
        EmptyChartState(message = strings.calNoCalendarData)
        return
    }

    if (trackedDays.isEmpty()) {
        // Month has days but none have tracked screen time — still render the grid
        // with untracked styling so dates align but values show strings.calNotTracked.
    }

    val rows = (days.size + columns - 1) / columns

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(strings.monShort, strings.tueShort, strings.wedShort, strings.thuShort, strings.friShort, strings.satShort, strings.sunShort).forEach { d ->
                Text(
                    d, fontSize = 11.sp, color = Color.Gray,
                    textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))

        for (row in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (col in 0 until columns) {
                    val idx = row * columns + col
                    if (idx < days.size) {
                        val day = days[idx]
                        if (day.date.isEmpty()) {
                            // Leading/trailing blank cell for calendar alignment
                            Spacer(modifier = Modifier.weight(1f).padding(3.dp).height(42.dp))
                        } else {
                            val intensity = if (maxMillis > 0 && day.screenTimeTracked) {
                                day.screenTimeMillis.toFloat() / maxMillis.toFloat()
                            } else 0f
                            val bgColor = when {
                                !day.screenTimeTracked -> UntrackedGray
                                intensity > 0.8f -> Red.copy(alpha = 0.42f)
                                intensity > 0.5f -> Amber.copy(alpha = 0.5f)
                                intensity > 0.2f -> Emerald.copy(alpha = 0.4f)
                                else -> SurfaceGray
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(3.dp)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (day.isToday) TealLight else bgColor)
                                    .clickable { selectedDay = if (selectedDay == day) null else day },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    day.date.takeLast(2),
                                    fontSize = 12.sp,
                                    color = if (day.isToday) Teal else Color.DarkGray,
                                    fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f).padding(3.dp).height(42.dp))
                    }
                }
            }
        }

        selectedDay?.let { day ->
            Spacer(modifier = Modifier.height(8.dp))
            val tooltipText = buildHeatmapTooltip(day, strings)
            Text(
                tooltipText,
                fontSize = 12.sp,
                color = TextPrimary,
                fontWeight = FontWeight.Medium,
                lineHeight = 17.sp,
                modifier = Modifier
                    .clip(SmallChipShape)
                    .background(SurfaceGray)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Legend: untracked → low → high
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.calNotTracked, fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp))
                    .background(UntrackedGray)
            )
            Box(
                modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp))
                    .background(Emerald.copy(alpha = 0.4f))
            )
            Box(
                modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp))
                    .background(Amber.copy(alpha = 0.5f))
            )
            Box(
                modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp))
                    .background(Red.copy(alpha = 0.6f))
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(strings.calHighScreenTime, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

private fun buildHeatmapTooltip(day: CalendarDay, strings: AppStrings): String {
    val screenTime = if (day.screenTimeTracked) {
        formatHeatmapMillis(day.screenTimeMillis, strings)
    } else {
        strings.calNotTracked
    }
    val habitConcern = when (day.habitConcernLevel) {
        com.gyroyaooo.eyecare.data.HabitRiskLevel.LOW -> strings.chartLowRisk
        com.gyroyaooo.eyecare.data.HabitRiskLevel.MEDIUM -> strings.chartModerateRisk
        com.gyroyaooo.eyecare.data.HabitRiskLevel.HIGH -> strings.chartHighRisk
        null -> strings.calNotAssessed
    }
    return "${day.date}  ${strings.calScreenTime}: $screenTime  |  " +
        "${strings.calTimerBreaksLabel}: ${day.timerBreaksCompleted}  |  " +
        "${strings.calGazeExercisesLabel}: ${day.gazeExercisesCompleted}  |  " +
        "${strings.calPlanTasks}: ${day.planTasksCompleted}  |  " +
        "${strings.calHabitConcern}: $habitConcern"
}

private fun formatHeatmapMillis(millis: Long, strings: AppStrings): String {
    if (millis <= 0L) return strings.cal0Min
    val totalMinutes = (millis / 60_000).toInt()
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return if (h > 0) "${h}${strings.timeHourShort} ${m}${strings.timeMinuteShort}" else "${m}${strings.timeMinuteShort}"
}

package com.gyroyaooo.eyecare.ui.report

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gyroyaooo.eyecare.data.EyeCareDataStore
import com.gyroyaooo.eyecare.data.EyeCareRepository
import com.gyroyaooo.eyecare.data.HabitRiskLevel
import com.gyroyaooo.eyecare.data.SessionManager
import com.gyroyaooo.eyecare.data.db.DailyRecordEntity
import com.gyroyaooo.eyecare.data.parseHabitRiskLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields

data class SummaryStat(
    val label: String,
    val value: String,
    val unit: String = "",
    val icon: String = "",
    val change: String = ""
)

data class DailyBar(
    val day: String,
    val hours: Float,
    val label: String
)

data class TrendPoint(
    val day: String,
    val value: Float,
    val label: String
)

data class RiskPoint(
    val label: String,
    val low: Float,
    val medium: Float,
    val high: Float
)

data class BehaviorData(
    val longestUsage: String,
    val nightUsagePercent: String,
    val analysis: String,
    val longestVsLast: String = "--",
    val nightVsLast: String = "--"
)

data class PeriodDetail(
    val title: String = "",
    val stats: List<SummaryStat> = emptyList(),
    val description: String = ""
)

data class DayBreak(
    val day: String,
    val count: Int
)

data class CalendarDay(
    val date: String,
    val screenTimeMillis: Long = 0L,
    val screenTimeTracked: Boolean = false,
    val timerBreaksCompleted: Int = 0,
    val gazeExercisesCompleted: Int = 0,
    val planTasksCompleted: Int = 0,
    val habitConcernLevel: HabitRiskLevel? = null,
    val isToday: Boolean = false
)

data class AnnualHabitPoint(
    val month: Int,
    val monthName: String,
    val concernIndex: Float?,
    val hasAssessmentData: Boolean,
    val validAssessmentDays: Int
)

data class Achievement(
    val icon: String,
    val title: String,
    val description: String,
    val unlockedAt: String,
    val status: AchievementStatus,
    val progress: String = ""
)

enum class ReportPeriod { OVERALL, DAY, WEEK, MONTH, YEAR }

enum class AchievementStatus { UNLOCKED, LOCKED, IN_PROGRESS }

enum class TimelineStatus { COMPLETED, NORMAL, WARNING, RISK }

/**
 * Habit Concern Index — internal routine metric, not a clinical or validated score.
 *
 * Weights: LOW=1.00, MODERATE=0.65, HIGH=0.25.
 * Result is a percentage in [25, 100] when records exist, or null when there are none.
 *
 * - All LOW   → 100  (lowest concern)
 * - All MOD   → 65
 * - All HIGH  → 25   (highest concern)
 * - Mixed     → weighted percentage between 25 and 100
 * - No data   → null
 */
fun calculateHabitConcernIndex(
    lowCount: Int,
    moderateCount: Int,
    highCount: Int
): Float? {
    val total = lowCount + moderateCount + highCount
    if (total == 0) return null
    return (lowCount * 1.00f + moderateCount * 0.65f + highCount * 0.25f) / total.toFloat() * 100f
}

data class HabitOverview(
    val title: String,
    val score: Int,
    val status: String,
    val trend: String,
    val summary: String
)

data class ReportInsight(
    val type: String,
    val message: String
)

data class TimelineEvent(
    val time: String,
    val type: String,
    val title: String,
    val description: String,
    val status: TimelineStatus
)

data class WeekSummary(
    val summary: String,
    val lowestScreenDay: String,
    val highestScreenDay: String,
    val avgBreaksPerDay: String,
    val nightUsageChange: String
)

data class MonthSummary(
    val summary: String,
    val vsLastMonth: String,
    val improvement: String,
    val mainRisk: String
)

data class YearSummary(
    val summary: String,
    val bestMonth: String,  // lowest average screen-time month
    val riskChange: String,
    val averageDailyScreenTime: String,
    val daysWithBreaksPercent: String
)

class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = EyeCareRepository(application)
    private val userId = SessionManager.requireUserId()
    private var allHistory = listOf<DailyRecordEntity>()
    private val today = LocalDate.now()
    private val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    private val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    private val isoWeekFields = WeekFields.ISO

    private fun formatIsoWeek(date: LocalDate): String {
        val weekYear = date.get(isoWeekFields.weekBasedYear())
        val weekNum = date.get(isoWeekFields.weekOfWeekBasedYear())
        return "${weekYear}-W%02d".format(weekNum)
    }

    private fun trackedScreenRecords(records: List<DailyRecordEntity>): List<DailyRecordEntity> {
        return records.filter { it.screenTimeTracked }
    }

    private fun riskCounts(records: List<DailyRecordEntity>): Triple<Int, Int, Int> {
        var low = 0
        var medium = 0
        var high = 0
        records.forEach { record ->
            when (parseHabitRiskLevel(record.riskLevel)) {
                HabitRiskLevel.LOW -> low += 1
                HabitRiskLevel.MEDIUM -> medium += 1
                HabitRiskLevel.HIGH -> high += 1
                null -> Unit
            }
        }
        return Triple(low, medium, high)
    }

    private fun recordsForDay(date: LocalDate): List<DailyRecordEntity> {
        return allHistory.filter { it.date == date.toString() }
    }

    private fun recordsForWeek(weekStart: LocalDate): List<DailyRecordEntity> {
        val weekEnd = weekStart.plusDays(6)
        return allHistory.filter { it.date in weekStart.toString()..weekEnd.toString() }
    }

    private fun recordsForMonth(month: YearMonth): List<DailyRecordEntity> {
        return allHistory.filter { it.date.startsWith(month.toString()) }
    }

    private fun recordsForYear(year: Int): List<DailyRecordEntity> {
        return allHistory.filter { it.date.startsWith(year.toString()) }
    }

    private val _selectedPeriod = MutableStateFlow(ReportPeriod.OVERALL)
    val selectedPeriod: StateFlow<ReportPeriod> = _selectedPeriod.asStateFlow()

    private val _summaryStats = MutableStateFlow(emptyList<SummaryStat>())
    val summaryStats: StateFlow<List<SummaryStat>> = _summaryStats.asStateFlow()

    private val _weeklyBars = MutableStateFlow(emptyList<DailyBar>())
    val weeklyBars: StateFlow<List<DailyBar>> = _weeklyBars.asStateFlow()

    private val _dailyBreaks = MutableStateFlow(emptyList<DayBreak>())
    val dailyBreaks: StateFlow<List<DayBreak>> = _dailyBreaks.asStateFlow()

    private val _breakTrend = MutableStateFlow(emptyList<TrendPoint>())
    val breakTrend: StateFlow<List<TrendPoint>> = _breakTrend.asStateFlow()

    private val _riskTrend = MutableStateFlow(emptyList<RiskPoint>())
    val riskTrend: StateFlow<List<RiskPoint>> = _riskTrend.asStateFlow()

    private val _weeklyRiskDistribution = MutableStateFlow(emptyList<RiskPoint>())
    val weeklyRiskDistribution: StateFlow<List<RiskPoint>> = _weeklyRiskDistribution.asStateFlow()

    private val _monthlyTrend = MutableStateFlow(emptyList<TrendPoint>())
    val monthlyTrend: StateFlow<List<TrendPoint>> = _monthlyTrend.asStateFlow()

    private val _yearlyRiskTrend = MutableStateFlow(emptyList<RiskPoint>())
    val yearlyRiskTrend: StateFlow<List<RiskPoint>> = _yearlyRiskTrend.asStateFlow()

    private val _behaviorData = MutableStateFlow(
        BehaviorData(longestUsage = "--", nightUsagePercent = "--", analysis = "")
    )
    val behaviorData: StateFlow<BehaviorData> = _behaviorData.asStateFlow()

    private val _monthCalendar = MutableStateFlow(emptyList<CalendarDay>())
    val monthCalendar: StateFlow<List<CalendarDay>> = _monthCalendar.asStateFlow()

    private var dayDates = listOf<String>()
    private var weekDates = listOf<String>()
    private var monthDates = listOf<String>()
    private var yearDates = listOf<String>()

    private val _selectedDay = MutableStateFlow("")
    val selectedDay: StateFlow<String> = _selectedDay.asStateFlow()
    private val _selectedWeek = MutableStateFlow("")
    val selectedWeek: StateFlow<String> = _selectedWeek.asStateFlow()
    private val _selectedMonth = MutableStateFlow("")
    val selectedMonth: StateFlow<String> = _selectedMonth.asStateFlow()
    private val _selectedYear = MutableStateFlow("")
    val selectedYear: StateFlow<String> = _selectedYear.asStateFlow()
    private val _hasDayData = MutableStateFlow(false)
    val hasDayData: StateFlow<Boolean> = _hasDayData.asStateFlow()

    private val _dayDetail = MutableStateFlow(PeriodDetail())
    val dayDetail: StateFlow<PeriodDetail> = _dayDetail.asStateFlow()
    private val _weekDetail = MutableStateFlow(PeriodDetail())
    val weekDetail: StateFlow<PeriodDetail> = _weekDetail.asStateFlow()
    private val _monthDetail = MutableStateFlow(PeriodDetail())
    val monthDetail: StateFlow<PeriodDetail> = _monthDetail.asStateFlow()
    private val _yearDetail = MutableStateFlow(PeriodDetail())
    val yearDetail: StateFlow<PeriodDetail> = _yearDetail.asStateFlow()

    private val _yearAchievements = MutableStateFlow(emptyList<Achievement>())
    val yearAchievements: StateFlow<List<Achievement>> = _yearAchievements.asStateFlow()
    private val _improvementTips = MutableStateFlow(emptyList<String>())
    val improvementTips: StateFlow<List<String>> = _improvementTips.asStateFlow()

    private var pointsBalance = 0
    private var totalEarned = 0
    private var totalRedeemed = 0

    init {
        EyeCareDataStore.initializeForUser(application, userId)
        viewModelScope.launch {
            combine(
                repository.observeDailyRecords(),
                repository.observeBalance(),
                repository.observeTotalEarned(),
                repository.observeTotalRedeemed()
            ) { entities, balance, earned, redeemed ->
                allHistory = entities
                pointsBalance = balance
                totalEarned = earned
                totalRedeemed = redeemed
                buildDateRanges()
                refreshAll()
            }.catch { e ->
                Log.e("ReportViewModel", "Report data flow error", e)
            }.collect { }
        }
    }

    fun refreshAll() {
        _summaryStats.value = buildSummaryStats()
        _weeklyBars.value = buildWeeklyBars()
        _dailyBreaks.value = buildDailyBreaks()
        _breakTrend.value = buildBreakTrend()
        _riskTrend.value = buildWeeklyRiskTrend()
        _weeklyRiskDistribution.value = buildWeeklyRiskDistribution()
        _monthlyTrend.value = buildMonthlyTrend()
        _monthCalendar.value = buildMonthCalendar()
        _yearlyRiskTrend.value = buildYearlyRiskTrend()
        _behaviorData.value = buildBehaviorData()
        _yearAchievements.value = buildAchievements()
        _improvementTips.value = buildImprovementTips(getRecordsForSelectedPeriod())

        _dayDetail.value = buildDayDetail()
        _weekDetail.value = buildWeekDetail()
        _monthDetail.value = buildMonthDetail()
        _yearDetail.value = buildYearDetail()

        _hasDayData.value = hasDataForDate(_selectedDay.value)
    }

    private fun buildDateRanges() {
        // Global navigation ranges are always derived from allHistory,
        // never from the currently selected period. This keeps older
        // months/years navigable even when the selected period is empty.
        if (allHistory.isEmpty()) {
            dayDates = listOf(today.toString())
            weekDates = listOf(formatIsoWeek(today))
            monthDates = listOf(today.format(DateTimeFormatter.ofPattern("yyyy-MM")))
            yearDates = listOf(today.year.toString())
        } else {
            val firstDate = LocalDate.parse(allHistory.first().date)
            val lastRecordedDate = LocalDate.parse(allHistory.last().date)
            val lastDate = maxOf(today, lastRecordedDate)
            dayDates = generateDateRange(firstDate, lastDate)
            weekDates = generateWeekRange(firstDate, today)
            monthDates = generateMonthRange(firstDate, today)
            yearDates = ((firstDate.year)..today.year).map { it.toString() }
        }

        val curDay = _selectedDay.value
        if (curDay.isEmpty() || curDay !in dayDates) {
            _selectedDay.value = dayDates.lastOrNull() ?: today.toString()
        }
        val curWeek = _selectedWeek.value
        if (curWeek.isEmpty() || curWeek !in weekDates) {
            _selectedWeek.value = weekDates.lastOrNull() ?: formatIsoWeek(today)
        }
        val curMonth = _selectedMonth.value
        if (curMonth.isEmpty() || curMonth !in monthDates) {
            _selectedMonth.value = monthDates.lastOrNull()
                ?: today.format(DateTimeFormatter.ofPattern("yyyy-MM"))
        }
        val curYear = _selectedYear.value
        if (curYear.isEmpty() || curYear !in yearDates) {
            _selectedYear.value = yearDates.lastOrNull() ?: today.year.toString()
        }
    }

    private fun generateDateRange(from: LocalDate, to: LocalDate): List<String> {
        if (from.isAfter(to)) return emptyList()
        val days = ChronoUnit.DAYS.between(from, to).toInt()
        return (0..days).map { from.plusDays(it.toLong()).toString() }
    }

    private fun generateWeekRange(from: LocalDate, to: LocalDate): List<String> {
        val weeks = mutableListOf<String>()
        var current = from
        val seen = mutableSetOf<String>()
        while (!current.isAfter(to)) {
            val weekStr = formatIsoWeek(current)
            if (seen.add(weekStr)) weeks.add(weekStr)
            current = current.plusWeeks(1)
        }
        return weeks
    }

    private fun generateMonthRange(from: LocalDate, to: LocalDate): List<String> {
        val months = mutableListOf<String>()
        var current = from.withDayOfMonth(1)
        while (!current.isAfter(to)) {
            months.add(current.format(DateTimeFormatter.ofPattern("yyyy-MM")))
            current = current.plusMonths(1)
        }
        return months
    }

    private fun buildSummaryStats(): List<SummaryStat> {
        val history = allHistory
        if (history.isEmpty()) return listOf(
            SummaryStat("Total Screen Time", "--", "", "phone", "No data yet"),
            SummaryStat("Timer Breaks", "--", "", "completed", "No data yet"),
            SummaryStat("Gaze Exercises", "--", "", "target", "No data yet"),
            SummaryStat("Current Balance", "$pointsBalance", "pts", "badge_star")
        )
        val tracked = trackedScreenRecords(history)
        val totalScreenMs = tracked.sumOf { it.screenTimeMillis }
        val timerBreaks = history.sumOf { it.timerBreaksCompleted }
        val gazeExercises = history.sumOf { it.gazeExercisesCompleted }
        val totalTasks = history.sumOf { it.planTasksCompleted }

        return listOf(
            SummaryStat("Total Screen Time", if (tracked.isEmpty()) "--" else formatMs(totalScreenMs), "", "phone"),
            SummaryStat("Timer Breaks", "$timerBreaks", "times", "completed"),
            SummaryStat("Gaze Exercises", "$gazeExercises", "times", "target"),
            SummaryStat("Current Balance", "$pointsBalance", "pts", "badge_star")
        )
    }

    private fun buildWeeklyBars(): List<DailyBar> {
        val dates = when (_selectedPeriod.value) {
            ReportPeriod.WEEK -> getSelectedWeekDates()
            else -> (6 downTo 0).map { today.minusDays(it.toLong()) }
        }
        return dates.map { date ->
            val dayName = dayNames[date.dayOfWeek.value - 1]
            val record = allHistory.find { it.date == date.toString() }
            val hours = if (record != null && record.screenTimeTracked) record.screenTimeMillis / 3_600_000f else 0f
            DailyBar(dayName, hours, if (record?.screenTimeTracked == true) formatHoursFloat(hours) else "Not tracked")
        }
    }

    private fun getSelectedWeekStart(): LocalDate {
        val weekStr = _selectedWeek.value
        if (weekStr.isEmpty()) return today.with(DayOfWeek.MONDAY)
        return try {
            val parts = weekStr.split("-W")
            val weekYear = parts[0].toInt()
            val weekNum = parts[1].toInt()
            LocalDate.of(weekYear, 1, 4)
                .with(isoWeekFields.weekBasedYear(), weekYear.toLong())
                .with(isoWeekFields.weekOfWeekBasedYear(), weekNum.toLong())
                .with(DayOfWeek.MONDAY)
        } catch (e: Exception) {
            Log.e("ReportViewModel", "Failed to parse week date", e)
            today.with(DayOfWeek.MONDAY)
        }
    }

    private fun getSelectedWeekDates(): List<LocalDate> {
        val weekStart = getSelectedWeekStart()
        return (0..6).map { weekStart.plusDays(it.toLong()) }
    }

    private fun buildDailyBreaks(): List<DayBreak> {
        val dates = when (_selectedPeriod.value) {
            ReportPeriod.WEEK -> getSelectedWeekDates()
            else -> (6 downTo 0).map { today.minusDays(it.toLong()) }
        }
        return dates.map { date ->
            val dayName = dayNames[date.dayOfWeek.value - 1]
            val record = allHistory.find { it.date == date.toString() }
            val breaks = record?.timerBreaksCompleted ?: 0
            DayBreak(dayName, breaks)
        }
    }

    private fun buildBreakTrend(): List<TrendPoint> {
        val dates = when (_selectedPeriod.value) {
            ReportPeriod.WEEK -> getSelectedWeekDates()
            else -> (6 downTo 0).map { today.minusDays(it.toLong()) }
        }
        return dates.map { date ->
            val dayName = dayNames[date.dayOfWeek.value - 1]
            val record = allHistory.find { it.date == date.toString() }
            val hasBreak = if (record != null && record.timerBreaksCompleted > 0) 100f else 0f
            TrendPoint(dayName, hasBreak, if (hasBreak > 0) "Yes" else "No")
        }
    }

    private fun buildWeeklyRiskTrend(): List<RiskPoint> {
        if (_selectedPeriod.value == ReportPeriod.MONTH) {
            return buildMonthlyRiskTrend()
        }
        val labels = mutableListOf<RiskPoint>()
        val referenceWeek = if (_selectedPeriod.value == ReportPeriod.WEEK) {
            getSelectedWeekStart()
        } else {
            today
        }
        for (w in 3 downTo 0) {
            val weekStart = referenceWeek.minusWeeks(w.toLong())
                .with(isoWeekFields.dayOfWeek(), 1L) // ISO Monday
            val weekEnd = weekStart.plusDays(6)
            val weekRecords = allHistory.filter { it.date in weekStart.toString()..weekEnd.toString() }
            val (lowCount, mediumCount, highCount) = riskCounts(weekRecords)
            val totalValid = lowCount + mediumCount + highCount
            if (totalValid == 0) {
                labels.add(RiskPoint("W${4 - w}", 0f, 0f, 0f))
                continue
            }
            labels.add(RiskPoint("W${4 - w}",
                (lowCount.toFloat() / totalValid * 100),
                (mediumCount.toFloat() / totalValid * 100),
                (highCount.toFloat() / totalValid * 100)))
        }
        return labels
    }

    private fun buildWeeklyRiskDistribution(): List<RiskPoint> {
        val dates = when (_selectedPeriod.value) {
            ReportPeriod.WEEK -> getSelectedWeekDates()
            else -> (6 downTo 0).map { today.minusDays(it.toLong()) }
        }
        return dates.map { date ->
            val dayName = dayNames[date.dayOfWeek.value - 1]
            val record = allHistory.find { it.date == date.toString() }
            when (parseHabitRiskLevel(record?.riskLevel)) {
                HabitRiskLevel.LOW -> RiskPoint(dayName, 100f, 0f, 0f)
                HabitRiskLevel.MEDIUM -> RiskPoint(dayName, 0f, 100f, 0f)
                HabitRiskLevel.HIGH -> RiskPoint(dayName, 0f, 0f, 100f)
                null -> RiskPoint(dayName, 0f, 0f, 0f)
            }
        }
    }

    private fun buildMonthlyRiskTrend(): List<RiskPoint> {
        val selected = try { YearMonth.parse(_selectedMonth.value) } catch (e: Exception) {
            Log.e("ReportViewModel", "Failed to parse selected month", e)
            return emptyList()
        }
        val segments = mutableListOf<Pair<LocalDate, LocalDate>>()
        var start = selected.atDay(1)
        val endOfMonth = selected.atEndOfMonth()
        while (!start.isAfter(endOfMonth)) {
            val end = minOf(start.with(DayOfWeek.SUNDAY), endOfMonth)
            segments.add(start to end)
            start = end.plusDays(1)
        }
        return segments.mapIndexed { index, (startDate, endDate) ->
            val records = allHistory.filter { it.date in startDate.toString()..endDate.toString() }
            val (low, medium, high) = riskCounts(records)
            val total = low + medium + high
            if (total == 0) {
                RiskPoint("W${index + 1}", 0f, 0f, 0f)
            } else {
                RiskPoint(
                    "W${index + 1}",
                    low.toFloat() / total * 100,
                    medium.toFloat() / total * 100,
                    high.toFloat() / total * 100
                )
            }
        }
    }

    private fun buildMonthlyTrend(): List<TrendPoint> {
        val monthStr = _selectedMonth.value
        if (monthStr.isEmpty()) return emptyList()
        val parts = monthStr.split("-")
        val year = parts[0].toIntOrNull() ?: return emptyList()
        val month = parts[1].toIntOrNull() ?: return emptyList()
        val monthStart = LocalDate.of(year, month, 1)
        val monthLen = monthStart.lengthOfMonth()
        val samples = listOf(1, 5, 10, 15, 20, 25, monthLen).distinct()
        return samples.filter { it <= monthLen }.map { day ->
            val date = monthStart.withDayOfMonth(day.coerceAtMost(monthLen))
            val record = allHistory.find { it.date == date.toString() }
            val hours = if (record != null && record.screenTimeTracked) record.screenTimeMillis / 3_600_000f else 0f
            TrendPoint(day.toString(), hours, if (record?.screenTimeTracked == true) formatHoursFloat(hours) else "Not tracked")
        }
    }

    private val _annualHabitPoints = MutableStateFlow(emptyList<AnnualHabitPoint>())
    val annualHabitPoints: StateFlow<List<AnnualHabitPoint>> = _annualHabitPoints.asStateFlow()

    private fun buildYearlyRiskTrend(): List<RiskPoint> {
        val yearStr = _selectedYear.value
        val year = yearStr.toIntOrNull() ?: today.year
        val points = mutableListOf<AnnualHabitPoint>()
        val trends = mutableListOf<RiskPoint>()
        for (m in 1..12) {
            val monthStart = LocalDate.of(year, m, 1)
            val monthEnd = monthStart.plusMonths(1).minusDays(1)
            val monthRecords = allHistory.filter {
                it.date in monthStart.toString()..monthEnd.toString()
            }
            val (low, med, high) = riskCounts(monthRecords)
            val totalValid = low + med + high
            val concernIndex = calculateHabitConcernIndex(low, med, high)
            if (concernIndex == null) {
                points.add(AnnualHabitPoint(m, monthNames[m - 1], null, false, 0))
                trends.add(RiskPoint(monthNames[m - 1], 0f, 0f, 0f))
            } else {
                points.add(AnnualHabitPoint(m, monthNames[m - 1], concernIndex, true, totalValid))
                trends.add(RiskPoint(monthNames[m - 1],
                    (low.toFloat() / totalValid * 100),
                    (med.toFloat() / totalValid * 100),
                    (high.toFloat() / totalValid * 100)))
            }
        }
        _annualHabitPoints.value = points
        return trends
    }

    private fun buildBehaviorData(): BehaviorData {
        val records = when (_selectedPeriod.value) {
            ReportPeriod.YEAR -> getRecordsForSelectedYear()
            ReportPeriod.MONTH -> getRecordsForSelectedMonth()
            ReportPeriod.WEEK -> getRecordsForSelectedWeek()
            else -> allHistory
        }
        if (records.isEmpty()) return BehaviorData("--", "--",
            "Start using EyeCare to build screen-habit insights.")
        val tracked = trackedScreenRecords(records)
        val highestDailyScreen = tracked.maxOfOrNull { it.screenTimeMillis } ?: 0L
        return BehaviorData(
            longestUsage = if (tracked.isEmpty()) "--" else formatMs(highestDailyScreen),
            nightUsagePercent = "Not tracked",
            analysis = if (tracked.size < 3) "Need more tracked days for meaningful analysis."
                else "Daily screen time is tracked from your usage data."
        )
    }

    private fun buildMonthCalendar(): List<CalendarDay> {
        val monthStr = _selectedMonth.value
        if (monthStr.isEmpty()) return emptyList()
        return try {
            val parts = monthStr.split("-")
            val year = parts[0].toInt()
            val month = parts[1].toInt()
            val monthStart = LocalDate.of(year, month, 1)
            val monthLength = monthStart.lengthOfMonth()
            // ISO weekday: Monday=1 … Sunday=7
            val leadingBlanks = monthStart.dayOfWeek.value - 1
            val days = mutableListOf<CalendarDay>()
            // Insert empty placeholder cells for days before the 1st
            repeat(leadingBlanks) {
                days.add(CalendarDay(date = "", isToday = false))
            }
            for (d in 1..monthLength) {
                val date = monthStart.withDayOfMonth(d)
                val record = allHistory.find { it.date == date.toString() }
                days.add(
                    CalendarDay(
                        date = date.toString(),
                        screenTimeMillis = record?.screenTimeMillis ?: 0L,
                        screenTimeTracked = record?.screenTimeTracked ?: false,
                        timerBreaksCompleted = record?.timerBreaksCompleted ?: 0,
                        gazeExercisesCompleted = record?.gazeExercisesCompleted ?: 0,
                        planTasksCompleted = record?.planTasksCompleted ?: 0,
                        habitConcernLevel = parseHabitRiskLevel(record?.riskLevel),
                        isToday = date == today
                    )
                )
            }
            days
        } catch (e: Exception) {
            Log.e("ReportViewModel", "Failed to build daily history", e)
            emptyList()
        }
    }

    private fun buildAchievements(): List<Achievement> {
        val year = _selectedYear.value.toIntOrNull() ?: today.year
        val yearRecords = recordsForYear(year)
        if (yearRecords.isEmpty()) return emptyList()
        val totalActiveDays = yearRecords.size
        val timerBreaks = yearRecords.sumOf { it.timerBreaksCompleted }
        val daysWithBreaks = yearRecords.count { it.timerBreaksCompleted > 0 }
        val trackedDays = trackedScreenRecords(yearRecords).size
        return listOf(
            Achievement("achievement", "Screen Tracker",
                "Tracked screen time for 7 consecutive days",
                "",
                if (trackedDays >= 7) AchievementStatus.UNLOCKED else AchievementStatus.IN_PROGRESS,
                "$trackedDays / 7 screen-time days"),
            Achievement("badge_super_star", "Consistent Breaker",
                "Completed timer breaks for 5 days in a row",
                "",
                if (daysWithBreaks >= 10) AchievementStatus.UNLOCKED else AchievementStatus.IN_PROGRESS,
                "$daysWithBreaks / 10 break days"),
            Achievement("chart", "Active Routine",
                "Completed a full 7-day eye care plan",
                "",
                if (totalActiveDays >= 7) AchievementStatus.UNLOCKED else AchievementStatus.IN_PROGRESS,
                "$totalActiveDays / 7 active days")
        )
    }

    private fun buildImprovementTips(
        records: List<DailyRecordEntity> = getRecordsForSelectedPeriod()
    ): List<String> {
        if (records.isEmpty()) return listOf(
            "Insufficient data for suggestions.",
            "Complete your first focus session to start tracking.",
            "Grant usage access permission to see screen time."
        )
        val tracked = trackedScreenRecords(records)
        return buildList {
            if (tracked.size >= 3) {
                val avgHours = tracked.map { it.screenTimeMillis }.average() / 3_600_000.0
                if (avgHours > 5.0) add("This period averages over 5 hours of screen time on tracked days.")
            }
            add("Take regular viewing breaks — look away from the screen every 20 minutes.")
            add("Consider reducing screen brightness in the evening for viewing comfort.")
            if (records.count { it.timerBreaksCompleted > 0 } < records.size / 2)
                add("Complete at least one timer break each day for better habit tracking.")
        }
    }

    private fun getRecordsForSelectedPeriod(): List<DailyRecordEntity> {
        return when (_selectedPeriod.value) {
            ReportPeriod.DAY -> runCatching {
                allHistory.filter { it.date == _selectedDay.value }
            }.getOrDefault(emptyList())
            ReportPeriod.WEEK -> getRecordsForSelectedWeek()
            ReportPeriod.MONTH -> getRecordsForSelectedMonth()
            ReportPeriod.YEAR -> getRecordsForSelectedYear()
            ReportPeriod.OVERALL -> allHistory
        }
    }

    private fun buildDayDetail(): PeriodDetail {
        val dayStr = _selectedDay.value
        if (dayStr.isEmpty()) return PeriodDetail("Daily Report", emptyList(),
            "No data for this day yet.")
        val record = allHistory.find { it.date == dayStr }
        if (record == null) return PeriodDetail(
            title = "Daily Report",
            stats = listOf(
                SummaryStat("Screen Time", "--", "", "phone"),
                SummaryStat("Timer Breaks", "--", "times", "completed"),
                SummaryStat("Gaze Exercises", "--", "times", "target"),
                SummaryStat("Points Earned", "--", "pts", "badge_star")
            ),
            description = "No eye care data recorded for $dayStr."
        )
        val hours = if (record.screenTimeTracked) record.screenTimeMillis / 3_600_000f else 0f
        return PeriodDetail(
            title = "Daily Report",
            stats = listOf(
                SummaryStat("Screen Time", if (record.screenTimeTracked) formatHoursFloat(hours) else "--", "", "phone"),
                SummaryStat("Timer Breaks", "${record.timerBreaksCompleted}", "times", "completed"),
                SummaryStat("Gaze Exercises", "${record.gazeExercisesCompleted}", "times", "target"),
                SummaryStat("Points Earned", "${record.pointsEarned}", "pts", "badge_star")
            ),
            description = "Daily habit activity on $dayStr"
        )
    }

    private fun buildWeekDetail(): PeriodDetail {
        val weekRecords = getRecordsForSelectedWeek()
        if (weekRecords.isEmpty()) return PeriodDetail("Weekly Report", emptyList(),
            "No data recorded for ${_selectedWeek.value}.")
        val tracked = trackedScreenRecords(weekRecords)
        val totalScreenMs = tracked.sumOf { it.screenTimeMillis }
        val timerBreaks = weekRecords.sumOf { it.timerBreaksCompleted }
        val gazeExercises = weekRecords.sumOf { it.gazeExercisesCompleted }
        val avgMs = if (tracked.isNotEmpty()) totalScreenMs / tracked.size else 0L
        return PeriodDetail(
            title = "Weekly Report",
            stats = listOf(
                SummaryStat("Weekly Screen Time", formatMs(totalScreenMs), "", "phone"),
                SummaryStat("Daily Average", formatMs(avgMs), "", "timer"),
                SummaryStat("Timer Breaks", "$timerBreaks", "times", "completed"),
                SummaryStat("Gaze Exercises", "$gazeExercises", "times", "target")
            ),
            description = "Screen time data for ${_selectedWeek.value}."
        )
    }

    private fun buildMonthDetail(): PeriodDetail {
        val records = getRecordsForSelectedMonth()
        if (records.isEmpty()) return PeriodDetail("Monthly Report", emptyList(),
            "No data recorded for ${_selectedMonth.value}.")
        val tracked = trackedScreenRecords(records)
        val totalScreenMs = tracked.sumOf { it.screenTimeMillis }
        val timerBreaks = records.sumOf { it.timerBreaksCompleted }
        val gazeExercises = records.sumOf { it.gazeExercisesCompleted }
        return PeriodDetail(
            title = "Monthly Report",
            stats = listOf(
                SummaryStat("Active Days", "${records.size}", "days", "achievement"),
                SummaryStat("Screen-Time Days", "${tracked.size}", "days", "phone"),
                SummaryStat("Timer Breaks", "$timerBreaks", "times", "completed"),
                SummaryStat("Gaze Exercises", "$gazeExercises", "times", "target")
            ),
            description = "${records.size} active days, ${tracked.size} with screen-time data."
        )
    }

    private fun getRecordsForSelectedYear(): List<DailyRecordEntity> {
        val yearStr = _selectedYear.value
        if (yearStr.isEmpty()) return emptyList()
        return try {
            allHistory.filter { it.date.startsWith(yearStr) }
        } catch (e: Exception) {
            Log.e("ReportViewModel", "Failed to filter records for year", e)
            emptyList()
        }
    }

    private fun buildYearDetail(): PeriodDetail {
        val records = getRecordsForSelectedYear()
        val yearStr = _selectedYear.value
        if (records.isEmpty()) return PeriodDetail("Annual Report", emptyList(),
            if (yearStr.isEmpty()) "No data recorded yet." else "No data recorded for $yearStr.")
        val tracked = trackedScreenRecords(records)
        val totalScreenMs = tracked.sumOf { it.screenTimeMillis }
        val timerBreaks = records.sumOf { it.timerBreaksCompleted }
        val gazeExercises = records.sumOf { it.gazeExercisesCompleted }
        val activeDays = records.size
        val screenTimeDays = tracked.size
        return PeriodDetail(
            title = "Annual Report",
            stats = listOf(
                SummaryStat("Active Days", "$activeDays", "days", "achievement"),
                SummaryStat("Screen-Time Days", "$screenTimeDays", "days", "phone"),
                SummaryStat("Daily Average",
                    if (tracked.isNotEmpty()) formatMs(totalScreenMs / tracked.size) else "--",
                    "", "timer"),
                SummaryStat("Timer Breaks", "$timerBreaks", "breaks", "completed")
            ),
            description = "$yearStr: $activeDays active days, $screenTimeDays with screen-time data."
        )
    }

    private fun getRecordsForSelectedWeek(): List<DailyRecordEntity> {
        val weekStr = _selectedWeek.value
        if (weekStr.isEmpty()) return emptyList()
        return try {
            val parts = weekStr.split("-W")
            val weekYear = parts[0].toInt()
            val weekNum = parts[1].toInt()
            // Build the Monday of that ISO week
            val weekStart = LocalDate.of(weekYear, 1, 4)
                .with(isoWeekFields.weekBasedYear(), weekYear.toLong())
                .with(isoWeekFields.weekOfWeekBasedYear(), weekNum.toLong())
                .with(DayOfWeek.MONDAY)
            val weekEnd = weekStart.plusDays(6)
            allHistory.filter { it.date in weekStart.toString()..weekEnd.toString() }
        } catch (e: Exception) {
            Log.e("ReportViewModel", "Failed to filter records for week", e)
            emptyList()
        }
    }

    private fun getRecordsForSelectedMonth(): List<DailyRecordEntity> {
        val monthStr = _selectedMonth.value
        if (monthStr.isEmpty()) return emptyList()
        return try {
            allHistory.filter { it.date.startsWith(monthStr) }
        } catch (e: Exception) {
            Log.e("ReportViewModel", "Failed to filter records for month", e)
            emptyList()
        }
    }

    private fun hasDataForDate(dateStr: String): Boolean {
        if (dateStr.isEmpty()) return false
        return allHistory.any { it.date == dateStr }
    }

    fun selectPeriod(period: ReportPeriod) {
        _selectedPeriod.value = period
        refreshAll()
    }

    fun canGoPrevious(): Boolean = currentDateIndex() > 0

    fun canGoNext(): Boolean {
        val values = currentDateValues()
        return currentDateIndex() < values.lastIndex
    }

    fun previousDate() {
        shiftSelectedDate(-1)
        refreshAll()
    }

    fun nextDate() {
        shiftSelectedDate(1)
        refreshAll()
    }

    private fun shiftSelectedDate(delta: Int) {
        when (_selectedPeriod.value) {
            ReportPeriod.DAY -> {
                _selectedDay.value = shifted(dayDates, _selectedDay.value, delta)
                _hasDayData.value = hasDataForDate(_selectedDay.value)
            }
            ReportPeriod.WEEK -> _selectedWeek.value = shifted(weekDates, _selectedWeek.value, delta)
            ReportPeriod.MONTH -> _selectedMonth.value = shifted(monthDates, _selectedMonth.value, delta)
            ReportPeriod.YEAR -> _selectedYear.value = shifted(yearDates, _selectedYear.value, delta)
            ReportPeriod.OVERALL -> Unit
        }
    }

    private fun refreshDetailsForCurrentPeriod() {
        when (_selectedPeriod.value) {
            ReportPeriod.DAY -> _dayDetail.value = buildDayDetail()
            ReportPeriod.WEEK -> _weekDetail.value = buildWeekDetail()
            ReportPeriod.MONTH -> _monthDetail.value = buildMonthDetail()
            ReportPeriod.YEAR -> _yearDetail.value = buildYearDetail()
            ReportPeriod.OVERALL -> {}
        }
    }

    private fun currentDateValues(): List<String> {
        return when (_selectedPeriod.value) {
            ReportPeriod.DAY -> dayDates
            ReportPeriod.WEEK -> weekDates
            ReportPeriod.MONTH -> monthDates
            ReportPeriod.YEAR -> yearDates
            ReportPeriod.OVERALL -> emptyList()
        }
    }

    private fun currentDateIndex(): Int {
        val values = currentDateValues()
        val current = when (_selectedPeriod.value) {
            ReportPeriod.DAY -> _selectedDay.value
            ReportPeriod.WEEK -> _selectedWeek.value
            ReportPeriod.MONTH -> _selectedMonth.value
            ReportPeriod.YEAR -> _selectedYear.value
            ReportPeriod.OVERALL -> ""
        }
        return values.indexOf(current).takeIf { it >= 0 } ?: 0
    }

    private fun shifted(values: List<String>, current: String, delta: Int): String {
        val idx = values.indexOf(current).takeIf { it >= 0 } ?: 0
        return values[(idx + delta).coerceIn(0, values.lastIndex)]
    }

    private fun formatHoursFloat(hours: Float): String {
        if (hours <= 0f || hours.isNaN()) return "0m"
        val totalMinutes = (hours * 60).toInt()
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return if (h > 0) "${h}h ${m}m" else "${m}m"
    }

    private fun formatMs(millis: Long): String {
        if (millis <= 0) return "0m"
        val totalMinutes = (millis / 60_000).toInt()
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return if (h > 0) "${h}h ${m}m" else "${m}m"
    }

    fun getPeriodDetail(): PeriodDetail {
        return when (_selectedPeriod.value) {
            ReportPeriod.DAY -> _dayDetail.value
            ReportPeriod.WEEK -> _weekDetail.value
            ReportPeriod.MONTH -> _monthDetail.value
            ReportPeriod.YEAR -> _yearDetail.value
            ReportPeriod.OVERALL -> _dayDetail.value
        }
    }

    fun getOverallSummary(): String {
        val history = allHistory
        if (history.isEmpty()) return "Start using EyeCare to build your screen-habit report."
        val activeDays = history.size
        val timerBreaks = history.sumOf { it.timerBreaksCompleted }
        return when {
            timerBreaks >= activeDays * 2 -> "Your screen-habit routine is very consistent — $timerBreaks breaks over $activeDays active days."
            timerBreaks >= activeDays -> "Your screen-habit routine is steady. Keep building the streak!"
            else -> "You're getting started — $activeDays active days of recording so far."
        }
    }

    fun getHabitOverview(): HabitOverview {
        val history = allHistory
        if (history.isEmpty()) return HabitOverview(
            "Routine Consistency", 0, "No Data",
            "Start tracking to see your score", "Complete your first focus session."
        )
        val activeDays = history.size
        val timerBreaks = history.sumOf { it.timerBreaksCompleted }
        val daysWithActivity = history.count { it.checkedIn || it.timerBreaksCompleted > 0
                || it.gazeExercisesCompleted > 0 || it.planTasksCompleted > 0 }
        val consistencyRate = if (activeDays > 0) (daysWithActivity * 100) / activeDays else 0
        val score = (30 + consistencyRate / 2 + activeDays.coerceAtMost(30)).coerceIn(0, 100)
        val status = when {
            score >= 80 -> "Consistent"
            score >= 60 -> "Building"
            else -> "Getting Started"
        }
        return HabitOverview("Routine Consistency", score, status,
            if (timerBreaks >= activeDays) "Regular breaks tracked" else "Try to complete daily breaks",
            "Based on $activeDays active days of screen-habit recording.")
    }

    fun getInsights(period: ReportPeriod): List<ReportInsight> {
        val history = allHistory
        if (history.isEmpty()) return listOf(
            ReportInsight("Info", "No data yet. Complete a focus session to start generating insights.")
        )
        val activeDays = history.size
        val timerBreaks = history.sumOf { it.timerBreaksCompleted }
        val gazeExercises = history.sumOf { it.gazeExercisesCompleted }
        return when (period) {
            ReportPeriod.OVERALL -> listOf(
                ReportInsight("Summary", "$activeDays active days of screen-habit data recorded."),
                ReportInsight("Activity", "$timerBreaks timer breaks and $gazeExercises gaze exercises completed."),
                ReportInsight("Tip", "Keep completing daily focus sessions to build your report.")
            )
            ReportPeriod.DAY -> {
                val rec = allHistory.find { it.date == _selectedDay.value }
                if (rec == null) listOf(ReportInsight("Info", "No data for this day."))
                else listOf(
                    ReportInsight("Screen Time", if (rec.screenTimeTracked) "${formatMs(rec.screenTimeMillis)} recorded." else "Screen time was not tracked for this day."),
                    ReportInsight("Activity",
                        "${rec.timerBreaksCompleted} timer breaks, ${rec.gazeExercisesCompleted} gaze exercises."),
                    ReportInsight("Tip", "Take regular breaks using the 20-20-20 rule.")
                )
            }
            ReportPeriod.WEEK -> {
                val weekRecords = getRecordsForSelectedWeek()
                if (weekRecords.isEmpty()) listOf(
                    ReportInsight("Info", "No data recorded for this week."),
                    ReportInsight("Tip", "Complete a focus session each day to build your weekly report.")
                ) else {
                    val breaks = weekRecords.sumOf { it.timerBreaksCompleted }
                    val daysWithData = weekRecords.count { it.screenTimeTracked || it.timerBreaksCompleted > 0 }
                    listOf(
                        ReportInsight("Summary", "${weekRecords.size} active days this week."),
                        ReportInsight("Activity", "$breaks timer breaks across $daysWithData active days."),
                        ReportInsight("Tip", "Aim for at least one break each day.")
                    )
                }
            }
            ReportPeriod.MONTH -> {
                val monthRecords = getRecordsForSelectedMonth()
                if (monthRecords.isEmpty()) listOf(
                    ReportInsight("Info", "No data recorded for this month."),
                    ReportInsight("Tip", "Use EyeCare daily to build monthly insights.")
                ) else {
                    val breaks = monthRecords.sumOf { it.timerBreaksCompleted }
                    val totalMs = trackedScreenRecords(monthRecords).sumOf { it.screenTimeMillis }
                    listOf(
                        ReportInsight("Summary", "${monthRecords.size} active days this month."),
                        ReportInsight("Activity", "$breaks timer breaks, ${formatMs(totalMs)} total screen time."),
                        ReportInsight("Tip", "Consistent daily use yields the best monthly insights.")
                    )
                }
            }
            ReportPeriod.YEAR -> {
                val yearRecords = getRecordsForSelectedYear()
                if (yearRecords.isEmpty()) listOf(
                    ReportInsight("Info", "No data recorded for ${_selectedYear.value}."),
                    ReportInsight("Tip", "Keep tracking daily to build yearly insights.")
                ) else {
                    val breaks = yearRecords.sumOf { it.timerBreaksCompleted }
                    listOf(
                        ReportInsight("Summary", "${yearRecords.size} active days in ${_selectedYear.value}."),
                        ReportInsight("Activity", "$breaks timer breaks across the year."),
                        ReportInsight("Tip", "Keep tracking daily for richer yearly insights.")
                    )
                }
            }
        }
    }

    fun getTimelineEvents(): List<TimelineEvent> {
        val dayStr = _selectedDay.value
        val rec = allHistory.find { it.date == dayStr } ?: return emptyList()
        val events = mutableListOf<TimelineEvent>()
        if (rec.screenTimeTracked) {
            events.add(TimelineEvent(rec.date, "Session",
                "Screen time: ${formatMs(rec.screenTimeMillis)}",
                "Daily screen usage recorded.", TimelineStatus.NORMAL))
        }
        if (rec.timerBreaksCompleted > 0) {
            events.add(TimelineEvent(rec.date, "Break",
                "${rec.timerBreaksCompleted} timer break(s)",
                "Timer-based breaks completed.", TimelineStatus.COMPLETED))
        }
        if (rec.gazeExercisesCompleted > 0) {
            events.add(TimelineEvent(rec.date, "Exercise",
                "${rec.gazeExercisesCompleted} gaze exercise(s)",
                "Gaze exercises completed.", TimelineStatus.COMPLETED))
        }
        if (rec.checkedIn) {
            events.add(TimelineEvent(rec.date, "Check-in",
                "Daily Check-in",
                "Earned points for daily check-in.", TimelineStatus.COMPLETED))
        }
        return events
    }

    fun getWeekSummary(): WeekSummary {
        val records = getRecordsForSelectedWeek()
        if (records.isEmpty()) return WeekSummary("No data for this week.", "--", "--", "--", "No night-use data")
        val tracked = trackedScreenRecords(records)
        val lowest = tracked.minByOrNull { it.screenTimeMillis }?.date ?: "--"
        val highest = tracked.maxByOrNull { it.screenTimeMillis }?.date ?: "--"
        val totalTimerBreaks = records.sumOf { it.timerBreaksCompleted }
        val daysWithBreaks = records.count { it.timerBreaksCompleted > 0 }
        return WeekSummary(
            summary = "${records.size} active days, $totalTimerBreaks timer breaks completed.",
            lowestScreenDay = lowest,
            highestScreenDay = highest,
            avgBreaksPerDay = if (records.isNotEmpty()) "%.1f /day".format(totalTimerBreaks.toFloat() / records.size) else "--",
            nightUsageChange = "Days with breaks: $daysWithBreaks/${records.size}"
        )
    }

    fun getMonthSummary(): MonthSummary {
        val records = getRecordsForSelectedMonth()
        if (records.isEmpty()) return MonthSummary("No data for this month.", "--", "--", "--")
        val totalTimerBreaks = records.sumOf { it.timerBreaksCompleted }
        val breakDays = records.count { it.timerBreaksCompleted > 0 || it.gazeExercisesCompleted > 0 }
        val tracked = trackedScreenRecords(records)
        return MonthSummary(
            summary = "${records.size} active days, ${formatMs(tracked.sumOf { it.screenTimeMillis })} total screen time.",
            vsLastMonth = "Activity on $breakDays of ${records.size} days.",
            improvement = "Timer breaks this month: $totalTimerBreaks.",
            mainRisk = if (records.any { parseHabitRiskLevel(it.riskLevel) == HabitRiskLevel.HIGH })
                "Some high habit-concern days detected." else "Keep maintaining your routine."
        )
    }

    fun getYearSummary(): YearSummary {
        val records = getRecordsForSelectedYear()
        val yearStr = _selectedYear.value
        if (records.isEmpty()) return YearSummary(
            if (yearStr.isEmpty()) "No yearly data yet." else "No data for $yearStr.",
            "--", "--", "--", "--"
        )
        val totalTimerBreaks = records.sumOf { it.timerBreaksCompleted }
        val tracked = trackedScreenRecords(records)
        val totalScreenMs = tracked.sumOf { it.screenTimeMillis }
        val activeDays = records.size

        val monthlyAvgs = tracked.groupBy { it.date.substring(0, 7) }
            .mapValues { (_, recs) -> recs.map { it.screenTimeMillis }.average() }
        val lowestMonthKey = monthlyAvgs.minByOrNull { it.value }?.key
        val lowestMonthName = if (lowestMonthKey != null) {
            val m = lowestMonthKey.substring(5, 7).toIntOrNull() ?: today.monthValue
            monthNames.getOrElse(m - 1) { lowestMonthKey }
        } else "--"

        val daysWithBreaks = records.count { it.timerBreaksCompleted > 0 }
        val breakDaysPercent = if (activeDays > 0) (daysWithBreaks * 100) / activeDays else 0

        return YearSummary(
            summary = "$yearStr: $activeDays active days with screen-habit data.",
            bestMonth = lowestMonthName,
            riskChange = "$totalTimerBreaks timer breaks completed.",
            averageDailyScreenTime = if (tracked.isNotEmpty()) formatMs(totalScreenMs / tracked.size) else "--",
            daysWithBreaksPercent = "$breakDaysPercent%"
        )
    }
}

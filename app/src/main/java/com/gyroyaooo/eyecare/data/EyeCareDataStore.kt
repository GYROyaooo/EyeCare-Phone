package com.gyroyaooo.eyecare.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

enum class DayState { COMPLETED, MISSED, PENDING, LOCKED }

data class CycleInfo(
    val cycleNumber: Int,
    val dayInCycle: Int,
    val startDate: LocalDate
)

object EyeCareDataStore {

    // Plan: Cycle & Check-in
    private const val KEY_CYCLE_START = "cycle_start_date"
    private const val KEY_CHECKINS = "cycle_checkins"
    private const val KEY_FULL_ATTENDANCE_AWARDED = "full_attendance_awarded"

    // Assessment (legacy migration reference only — Room is now source of truth)
    private const val KEY_RISK_SCORES = "risk_scores_json"
    private const val KEY_RISK_LEVEL = "risk_level"
    private const val KEY_ASSESSMENT_DONE = "assessment_completed"

    // Today: Streak & Check-in
    private const val KEY_STREAK_DAYS = "streak_days"
    private const val KEY_LONGEST_STREAK = "longest_streak"
    private const val KEY_TODAY_CHECKIN_DATE = "today_checkin_date"
    private const val KEY_LAST_CHECKIN_DATE = "last_checkin_date"

    // Today: Tasks progress
    private const val KEY_GAZE_COUNT = "gaze_count"
    private const val KEY_GAZE_DATE = "gaze_date"
    private const val KEY_RANDOM_TASK_DONE = "random_task_done"
    private const val KEY_RANDOM_TASK_DATE = "random_task_date"

    // Today: Timer
    private const val KEY_CUSTOM_DURATION = "custom_duration_seconds"

    // Premium: Cart
    private const val KEY_CART_JSON = "cart_json"

    // Premium: Invitation
    private const val KEY_INVITATION_REDEEMED = "invitation_redeemed"

    // Plan: 7-day plan cache
    private const val KEY_PLAN_JSON = "plan_json"
    private const val KEY_PLAN_CYCLE = "plan_cycle_number"
    private const val KEY_PLAN_SCHEMA_VERSION = "plan_schema_version"

    // Report: Daily history (legacy — Room is now source of truth)
    private const val KEY_DAILY_HISTORY_JSON = "daily_history_json"

    private const val PLAN_SCHEMA_VERSION = 2

    private lateinit var prefs: SharedPreferences
    private var contextRef: Context? = null
    private var currentUserId: String? = null
    private var initialized = false

    private val _cycleCheckInsFlow = MutableStateFlow<Set<Int>>(emptySet())
    val cycleCheckInsFlow: StateFlow<Set<Int>> = _cycleCheckInsFlow.asStateFlow()

    fun initialize(context: Context) {
        if (initialized) return
        initializeForUser(context, null)
    }

    fun initializeForUser(context: Context, userId: String?) {
        if (initialized && userId == currentUserId) return
        contextRef = context
        currentUserId = userId
        val prefsName = if (userId != null) "eyecare_prefs_$userId" else "eyecare_prefs"
        prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        reloadAllFlows()
        initialized = true
    }

    fun switchToUser(context: Context, userId: String) {
        if (userId == currentUserId) return
        currentUserId = userId
        val prefsName = "eyecare_prefs_$userId"
        prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        reloadAllFlows()
    }

    private fun reloadAllFlows() {
        _cycleCheckInsFlow.value = parseCheckIns(prefs.getString(KEY_CHECKINS, "") ?: "")
    }

    // =========================================================================
    // Points (legacy migration support only)
    // =========================================================================

    /** Read legacy balance for one-time Room migration. Returns 0 if already migrated. */
    fun getLegacyPointsBalance(): Int {
        ensureInit()
        if (prefs.getBoolean("points_migrated_to_room", false)) return 0
        return prefs.getInt("points_balance", 0)
    }

    fun markPointsMigrated() {
        ensureInit()
        prefs.edit().putBoolean("points_migrated_to_room", true).apply()
        prefs.edit().remove("points_balance").apply()
    }

    // =========================================================================
    // Plan: Cycle & Check-in
    // =========================================================================

    fun getOrCreateCycleStart(): LocalDate {
        ensureInit()
        val stored = prefs.getString(KEY_CYCLE_START, null)
        if (stored != null) return LocalDate.parse(stored)
        val today = LocalDate.now()
        prefs.edit().putString(KEY_CYCLE_START, today.toString()).apply()
        return today
    }

    fun getCurrentCycleInfo(): CycleInfo {
        val start = getOrCreateCycleStart()
        val today = LocalDate.now()
        var daysSince = java.time.temporal.ChronoUnit.DAYS.between(start, today)
        var cycleNumber = 1
        while (daysSince >= 7) { daysSince -= 7; cycleNumber++ }
        return CycleInfo(
            cycleNumber = cycleNumber,
            dayInCycle = (daysSince + 1).toInt().coerceIn(1, 7),
            startDate = start.plusDays((cycleNumber - 1) * 7L)
        )
    }

    fun checkInDayInCycle(day: Int): Boolean {
        ensureInit()
        val checkIns = _cycleCheckInsFlow.value.toMutableSet()
        if (checkIns.contains(day)) return false
        checkIns.add(day)
        _cycleCheckInsFlow.value = checkIns
        prefs.edit().putString(KEY_CHECKINS, checkIns.sorted().joinToString(",")).apply()
        return true
    }

    fun isDayCheckedIn(day: Int) = _cycleCheckInsFlow.value.contains(day)
    fun getAllCheckIns(): Set<Int> = _cycleCheckInsFlow.value

    fun getDayState(day: Int): DayState {
        val info = getCurrentCycleInfo()
        val today = info.dayInCycle
        val checkIns = getAllCheckIns()
        return when {
            day < today && day in checkIns -> DayState.COMPLETED
            day < today && day !in checkIns -> DayState.MISSED
            day == today && day in checkIns -> DayState.COMPLETED
            day == today && day !in checkIns -> DayState.PENDING
            day > today -> DayState.LOCKED
            else -> DayState.PENDING
        }
    }

    fun advanceCycleIfNeeded() {
        ensureInit()
        val start = getOrCreateCycleStart()
        val today = LocalDate.now()
        val daysSince = java.time.temporal.ChronoUnit.DAYS.between(start, today)
        val currentCycle = (daysSince / 7) + 1
        val savedCycle = prefs.getLong("last_cycle_number", 0L).toInt()

        if (currentCycle > savedCycle) {
            prefs.edit()
                .putLong("last_cycle_number", currentCycle.toLong())
                .putString(KEY_CHECKINS, "")
                .putBoolean(KEY_FULL_ATTENDANCE_AWARDED, false)
                .apply()
            _cycleCheckInsFlow.value = emptySet()
        }
    }

    fun isFullAttendanceAwarded(): Boolean { ensureInit(); return prefs.getBoolean(KEY_FULL_ATTENDANCE_AWARDED, false) }
    fun setFullAttendanceAwarded() { ensureInit(); prefs.edit().putBoolean(KEY_FULL_ATTENDANCE_AWARDED, true).apply() }

    fun wasPreviousCycleFullAttendance(): Boolean {
        ensureInit()
        val checked = parseCheckIns(prefs.getString(KEY_CHECKINS, "") ?: "")
        return checked.size == 7
    }

    // =========================================================================
    // Assessment (legacy migration reference — Room is source of truth)
    // =========================================================================

    fun saveAssessment(scores: Map<String, Int>, riskLevel: String) {
        ensureInit()
        val serialized = scores.entries.joinToString(",") { "${it.key}:${it.value}" }
        prefs.edit()
            .putString(KEY_RISK_SCORES, serialized)
            .putString(KEY_RISK_LEVEL, riskLevel)
            .putBoolean(KEY_ASSESSMENT_DONE, true)
            .apply()
    }

    fun getRiskScores(): Map<String, Int> {
        ensureInit()
        val serialized = prefs.getString(KEY_RISK_SCORES, null) ?: return emptyMap()
        return serialized.split(",").associate { pair ->
            val parts = pair.split(":")
            parts[0] to (parts.getOrNull(1)?.toIntOrNull() ?: 0)
        }
    }

    fun getRiskLevel(): String {
        ensureInit()
        return prefs.getString(KEY_RISK_LEVEL, "MEDIUM") ?: "MEDIUM"
    }

    fun isAssessmentCompleted(): Boolean {
        ensureInit()
        return prefs.getBoolean(KEY_ASSESSMENT_DONE, false)
    }

    fun saveRiskLevel(level: String) {
        ensureInit()
        prefs.edit().putString(KEY_RISK_LEVEL, level).apply()
    }

    // =========================================================================
    // Today: Streak & Check-in
    // =========================================================================

    fun getStreakDays(): Int { ensureInit(); return prefs.getInt(KEY_STREAK_DAYS, 0) }
    fun setStreakDays(days: Int) {
        ensureInit()
        val longest = prefs.getInt(KEY_LONGEST_STREAK, 0)
        prefs.edit()
            .putInt(KEY_STREAK_DAYS, days)
            .putInt(KEY_LONGEST_STREAK, maxOf(longest, days))
            .apply()
    }
    fun getLongestStreak(): Int { ensureInit(); return prefs.getInt(KEY_LONGEST_STREAK, 0) }
    fun getLastCheckInDate(): LocalDate? {
        ensureInit()
        val saved = prefs.getString(KEY_LAST_CHECKIN_DATE, null) ?: return null
        return try { LocalDate.parse(saved) } catch (_: Exception) { null }
    }
    fun setLastCheckInDate(date: LocalDate) {
        ensureInit()
        prefs.edit().putString(KEY_LAST_CHECKIN_DATE, date.toString()).apply()
    }
    fun isTodayCheckedIn(): Boolean {
        ensureInit()
        val saved = prefs.getString(KEY_TODAY_CHECKIN_DATE, null) ?: return false
        return saved == LocalDate.now().toString()
    }
    fun setTodayCheckedIn() {
        ensureInit()
        prefs.edit().putString(KEY_TODAY_CHECKIN_DATE, LocalDate.now().toString()).apply()
    }

    // =========================================================================
    // Today: Task progress
    // =========================================================================

    fun getGazeCount(): Int {
        ensureInit()
        val date = prefs.getString(KEY_GAZE_DATE, null) ?: return 0
        if (date != LocalDate.now().toString()) return 0
        return prefs.getInt(KEY_GAZE_COUNT, 0)
    }
    fun setGazeCount(count: Int) {
        ensureInit()
        prefs.edit()
            .putString(KEY_GAZE_DATE, LocalDate.now().toString())
            .putInt(KEY_GAZE_COUNT, count)
            .apply()
    }
    fun isRandomTaskDone(): Boolean {
        ensureInit()
        val date = prefs.getString(KEY_RANDOM_TASK_DATE, null) ?: return false
        if (date != LocalDate.now().toString()) return false
        return prefs.getBoolean(KEY_RANDOM_TASK_DONE, false)
    }
    fun setRandomTaskDone() {
        ensureInit()
        prefs.edit()
            .putString(KEY_RANDOM_TASK_DATE, LocalDate.now().toString())
            .putBoolean(KEY_RANDOM_TASK_DONE, true)
            .apply()
    }

    // =========================================================================
    // Today: Timer
    // =========================================================================

    fun getCustomDuration(): Long? {
        ensureInit()
        val value = prefs.getLong(KEY_CUSTOM_DURATION, -1L)
        return if (value <= 0) null else value
    }
    fun setCustomDuration(seconds: Long?) {
        ensureInit()
        if (seconds != null) {
            prefs.edit().putLong(KEY_CUSTOM_DURATION, seconds).apply()
        } else {
            prefs.edit().remove(KEY_CUSTOM_DURATION).apply()
        }
    }

    // =========================================================================
    // Premium: Cart
    // =========================================================================

    fun getCartJson(): String { ensureInit(); return prefs.getString(KEY_CART_JSON, "") ?: "" }
    fun setCartJson(json: String) { ensureInit(); prefs.edit().putString(KEY_CART_JSON, json).apply() }

    // =========================================================================
    // Premium: Invitation
    // =========================================================================

    fun isInvitationRedeemed(): Boolean { ensureInit(); return prefs.getBoolean(KEY_INVITATION_REDEEMED, false) }
    fun setInvitationRedeemed() { ensureInit(); prefs.edit().putBoolean(KEY_INVITATION_REDEEMED, true).apply() }

    // =========================================================================
    // Plan: 7-day plan cache (full persistence)
    // =========================================================================

    fun savePlan(plan: List<PlanDay>, cycleNumber: Int) {
        ensureInit()
        val arr = org.json.JSONArray()
        plan.forEach { day ->
            val obj = org.json.JSONObject()
            obj.put("day", day.day)
            obj.put("task", day.task)
            obj.put("completed", day.completed)
            obj.put("dimension", day.dimension)
            obj.put("difficulty", day.difficulty)
            obj.put("durationSeconds", day.durationSeconds)
            obj.put("pointsReward", day.pointsReward)
            obj.put("completionType", day.completionType)
            arr.put(obj)
        }
        prefs.edit()
            .putString(KEY_PLAN_JSON, arr.toString())
            .putInt(KEY_PLAN_CYCLE, cycleNumber)
            .putInt(KEY_PLAN_SCHEMA_VERSION, PLAN_SCHEMA_VERSION)
            .apply()
    }

    fun clearPlanCache() {
        ensureInit()
        prefs.edit()
            .remove(KEY_PLAN_JSON)
            .remove(KEY_PLAN_CYCLE)
            .remove(KEY_PLAN_SCHEMA_VERSION)
            .apply()
    }

    fun getPlan(): List<PlanDay> {
        ensureInit()
        val schemaVer = prefs.getInt(KEY_PLAN_SCHEMA_VERSION, 0)
        if (schemaVer < PLAN_SCHEMA_VERSION) return emptyList()

        val json = prefs.getString(KEY_PLAN_JSON, null) ?: return emptyList()
        return try {
            val arr = org.json.JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                PlanDay(
                    day = obj.getInt("day"),
                    task = obj.getString("task"),
                    completed = obj.optBoolean("completed", false),
                    dimension = obj.optString("dimension", ""),
                    difficulty = obj.optInt("difficulty", 1),
                    durationSeconds = obj.optInt("durationSeconds", 0),
                    pointsReward = obj.optInt("pointsReward", 15),
                    completionType = obj.optString("completionType", "manual")
                )
            }
        } catch (e: Exception) {
            Log.e("EyeCareDataStore", "Failed to parse plan JSON", e)
            emptyList()
        }
    }

    fun getPlanCycleNumber(): Int { ensureInit(); return prefs.getInt(KEY_PLAN_CYCLE, 0) }

    // =========================================================================
    // Legacy daily history (for migration to Room only)
    // =========================================================================

    fun hasLegacyDailyHistory(): Boolean {
        ensureInit()
        return prefs.contains(KEY_DAILY_HISTORY_JSON)
    }

    fun loadLegacyDailyHistory(): List<Map<String, Any>> {
        ensureInit()
        val json = prefs.getString(KEY_DAILY_HISTORY_JSON, null) ?: return emptyList()
        return try {
            val arr = org.json.JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                mapOf(
                    "date" to obj.getString("date"),
                    "screenTimeMillis" to obj.optLong("screenTimeMillis", 0L),
                    "gazeCount" to obj.optInt("gazeCount", 0),
                    "breaksCompleted" to obj.optInt("breaksCompleted", 0),
                    "points" to obj.optInt("points", 0),
                    "checkIn" to obj.optBoolean("checkIn", false),
                    "riskLevel" to obj.optString("riskLevel", "")
                )
            }
        } catch (e: Exception) {
            Log.e("EyeCareDataStore", "Failed to parse legacy daily history JSON", e)
            emptyList()
        }
    }

    // =========================================================================
    // Reset
    // =========================================================================

    fun clearAll() {
        ensureInit()
        prefs.edit().clear().apply()
        _cycleCheckInsFlow.value = emptySet()
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private fun parseCheckIns(serialized: String): Set<Int> {
        if (serialized.isBlank()) return emptySet()
        return serialized.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    private fun ensureInit() {
        if (!initialized) {
            throw IllegalStateException("EyeCareDataStore not initialized. Call initialize(context) first.")
        }
    }
}

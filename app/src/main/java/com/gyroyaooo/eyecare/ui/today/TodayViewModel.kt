package com.gyroyaooo.eyecare.ui.today

import android.app.Application
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gyroyaooo.eyecare.data.*
import com.gyroyaooo.eyecare.data.SessionManager
import com.gyroyaooo.eyecare.util.ScreenTimeTracker
import com.gyroyaooo.eyecare.util.TimerNotificationHelper
import com.gyroyaooo.eyecare.util.TimerScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class TimerPhase { IDLE, RUNNING, PAUSED, COMPLETED, RESTING }

enum class TaskType { PROGRESS, CHECKBOX, NAVIGATION }

data class TodayTask(
    val id: String,
    val icon: String,
    val title: String,
    val subtitle: String = "",
    val target: Int = 1,
    val current: Int = 0,
    val type: TaskType
)

data class BadgeData(
    val icon: String,
    val label: String,
    val threshold: Int,
    val unlocked: Boolean
)

const val DEFAULT_REST_SECONDS = 20L

class TodayViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val userId = SessionManager.requireUserId()
    private val timerPrefs = context.getSharedPreferences("eyecare_timer_state_$userId", Context.MODE_PRIVATE)
    private val repository = EyeCareRepository(application)

    private val _timerPhase = MutableStateFlow(TimerPhase.IDLE)
    val timerPhase: StateFlow<TimerPhase> = _timerPhase.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(0L)
    val remainingSeconds: StateFlow<Long> = _remainingSeconds.asStateFlow()

    private val _totalSeconds = MutableStateFlow(2700L)
    val totalSeconds: StateFlow<Long> = _totalSeconds.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    private val _riskLevel = MutableStateFlow(HabitRiskLevel.MEDIUM)
    val riskLevel: StateFlow<HabitRiskLevel> = _riskLevel.asStateFlow()

    private val _customDurationSeconds = MutableStateFlow<Long?>(null)
    val customDurationSeconds: StateFlow<Long?> = _customDurationSeconds.asStateFlow()

    private val _showDurationPicker = MutableStateFlow(false)
    val showDurationPicker: StateFlow<Boolean> = _showDurationPicker.asStateFlow()

    private val _screenTime = MutableStateFlow("--")
    val screenTime: StateFlow<String> = _screenTime.asStateFlow()

    private val _completionRate = MutableStateFlow("--")
    val completionRate: StateFlow<String> = _completionRate.asStateFlow()

    private val _hasUsagePermission = MutableStateFlow(false)
    val hasUsagePermission: StateFlow<Boolean> = _hasUsagePermission.asStateFlow()

    private val _streakDays = MutableStateFlow(0)
    val streakDays: StateFlow<Int> = _streakDays.asStateFlow()

    private val _isCheckedIn = MutableStateFlow(false)
    val isCheckedIn: StateFlow<Boolean> = _isCheckedIn.asStateFlow()

    private val _showCheckInAnimation = MutableStateFlow(false)
    val showCheckInAnimation: StateFlow<Boolean> = _showCheckInAnimation.asStateFlow()

    private val _badges = MutableStateFlow(
        listOf(
            BadgeData("badge_seed", "Day 1", threshold = 1, unlocked = false),
            BadgeData("badge_sprout", "Day 3", threshold = 3, unlocked = false),
            BadgeData("badge_tree", "Week", threshold = 7, unlocked = false),
            BadgeData("badge_star", "Day 15", threshold = 15, unlocked = false),
            BadgeData("badge_super_star", "Month", threshold = 30, unlocked = false)
        )
    )
    val badges: StateFlow<List<BadgeData>> = _badges.asStateFlow()

    data class RandomTaskTemplate(
        val icon: String,
        val title: String,
        val subtitle: String,
        val instructions: String,
        val durationSeconds: Int = 0
    )

    private val fallbackTemplates = listOf(
        RandomTaskTemplate("blink", "1-Min Blink Exercise", "Deep blinking 60s to refresh your eyes",
            "Follow the breathing ring on screen. Close eyes fully, squeeze, then open wide — once every 3-4 seconds. Complete the full 60-second session.",
            durationSeconds = 60),
        RandomTaskTemplate("night_detox", "Nighttime Digital Detox", "No screen 30 min before sleep",
            "Put away all screens 30 minutes before bed. Read a book, listen to music, or do light stretching instead.",
            durationSeconds = 0),
        RandomTaskTemplate("palm_heat", "30s Palm Warm Compress", "Warm palms over closed eyes",
            "Rub hands together until warm. Gently cup palms over closed eyes — do NOT press. Hold for 30 seconds.",
            durationSeconds = 30),
        RandomTaskTemplate("eye_stretch", "Eye Muscle Stretch", "Follow moving light with your eyes",
            "Keep head still — move only eyes. Look up, down, left, right, then trace two slow circles.",
            durationSeconds = 45),
        RandomTaskTemplate("natural_light", "Catch Natural Light", "10 min outdoor light exposure",
            "Go to a window or step outside. Let eyes see natural daylight for at least 10 minutes.",
            durationSeconds = 0),
        RandomTaskTemplate("lighting", "Optimize Screen Lighting", "Match brightness to ambient light",
            "Adjust screen brightness to match ambient lighting. Enable dark mode if available.",
            durationSeconds = 0),
        RandomTaskTemplate("distance", "Screen Distance Check", "Maintain proper viewing distance",
            "Hold phone at least 40 cm from eyes. Adjust posture to sit upright.",
            durationSeconds = 0)
    )

    private fun pickDailyRandomTask(): TodayTask {
        val plan = EyeCareDataStore.getPlan()
        if (plan.isNotEmpty()) {
            val dayInCycle = EyeCareDataStore.getCurrentCycleInfo().dayInCycle
            val todayPlan = plan.find { it.day == dayInCycle }
            if (todayPlan != null) {
                val template = buildTemplateFromPlanDay(todayPlan)
                val isCheckedIn = EyeCareDataStore.isDayCheckedIn(dayInCycle)
                return TodayTask("random", template.icon, todayPlan.task, template.subtitle,
                    target = 1, current = if (isCheckedIn) 1 else 0, type = TaskType.CHECKBOX)
            }
        }
        val dayOfYear = java.time.LocalDate.now().dayOfYear
        val template = fallbackTemplates[dayOfYear % fallbackTemplates.size]
        val randomDone = EyeCareDataStore.isRandomTaskDone()
        return TodayTask("random", template.icon, template.title, template.subtitle,
            target = 1, current = if (randomDone) 1 else 0, type = TaskType.CHECKBOX)
    }

    private fun buildTemplateFromPlanDay(planDay: com.gyroyaooo.eyecare.data.PlanDay): RandomTaskTemplate {
        val icon = when (planDay.dimension) {
            "Night Usage", "Night-time Use" -> "night_detox"
            "Continuous Reading", "Prolonged & Close Viewing" -> "blink"
            "Self-reported Discomfort" -> "palm_heat"
            "Display & Lighting Comfort" -> "distance"
            else -> "blink"
        }
        return RandomTaskTemplate(
            icon = icon,
            title = planDay.task,
            subtitle = planDay.dimension,
            instructions = planDay.task,
            durationSeconds = planDay.durationSeconds
        )
    }

    fun refreshTasks() {
        val tasks = _tasks.value.toMutableList()
        val gazeCount = EyeCareDataStore.getGazeCount()
        val gazeIdx = tasks.indexOfFirst { it.id == "1" }
        if (gazeIdx >= 0) tasks[gazeIdx] = tasks[gazeIdx].copy(current = gazeCount)
        val randomIdx = tasks.indexOfFirst { it.id == "random" }
        if (randomIdx >= 0) {
            tasks[randomIdx] = pickDailyRandomTask()
        }
        _tasks.value = tasks
        updateCompletionRate()
        refreshScreenTime()
    }

    fun getCurrentTaskTemplate(): RandomTaskTemplate {
        val plan = EyeCareDataStore.getPlan()
        if (plan.isNotEmpty()) {
            val dayInCycle = EyeCareDataStore.getCurrentCycleInfo().dayInCycle
            val todayPlan = plan.find { it.day == dayInCycle }
            if (todayPlan != null) return buildTemplateFromPlanDay(todayPlan)
        }
        val dayOfYear = java.time.LocalDate.now().dayOfYear
        return fallbackTemplates[dayOfYear % fallbackTemplates.size]
    }

    private val _tasks = MutableStateFlow<List<TodayTask>>(emptyList())
    val tasks: StateFlow<List<TodayTask>> = _tasks.asStateFlow()

    val assessmentQuestions = AssessmentScoring.questions.map { q ->
        AssessmentQuestionData(q.id, q.question, q.options)
    }

    data class AssessmentQuestionData(
        val id: Int,
        val question: String,
        val options: List<String>
    )

    private val _showAssessment = MutableStateFlow(false)
    val showAssessment: StateFlow<Boolean> = _showAssessment.asStateFlow()

    private val _showDisclaimer = MutableStateFlow(false)
    val showDisclaimer: StateFlow<Boolean> = _showDisclaimer.asStateFlow()

    private val _disclaimerAccepted = MutableStateFlow(false)
    val disclaimerAccepted: StateFlow<Boolean> = _disclaimerAccepted.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _answers = MutableStateFlow(mutableMapOf<Int, Int>())
    val answers: StateFlow<Map<Int, Int>> = _answers.asStateFlow()

    data class AssessmentResultData(
        val riskLevel: HabitRiskLevel,
        val totalScore: Int,
        val recommendation: String
    )

    private val _assessmentResult = MutableStateFlow<AssessmentResultData?>(null)
    val assessmentResult: StateFlow<AssessmentResultData?> = _assessmentResult.asStateFlow()

    private val _showTaskDetail = MutableStateFlow(false)
    val showTaskDetail: StateFlow<Boolean> = _showTaskDetail.asStateFlow()

    private val _taskDetailTemplate = MutableStateFlow<RandomTaskTemplate?>(null)
    val taskDetailTemplate: StateFlow<RandomTaskTemplate?> = _taskDetailTemplate.asStateFlow()

    private val _taskDetailCompleted = MutableStateFlow(false)
    val taskDetailCompleted: StateFlow<Boolean> = _taskDetailCompleted.asStateFlow()

    private val _taskTimerSeconds = MutableStateFlow(0L)
    val taskTimerSeconds: StateFlow<Long> = _taskTimerSeconds.asStateFlow()

    private var taskTimerJob: Job? = null

    fun openRandomTaskDetail() {
        val randomTask = _tasks.value.firstOrNull { it.id == "random" } ?: return
        if (randomTask.current >= randomTask.target) return
        val template = getCurrentTaskTemplate()
        _taskDetailTemplate.value = template
        _taskDetailCompleted.value = false
        _taskTimerSeconds.value = 0
        _showTaskDetail.value = true
    }

    fun startTaskTimer() {
        val template = _taskDetailTemplate.value ?: return
        if (template.durationSeconds <= 0) return
        taskTimerJob?.cancel()
        _taskTimerSeconds.value = template.durationSeconds.toLong()
        taskTimerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val current = _taskTimerSeconds.value - 1
                _taskTimerSeconds.value = current
                if (current <= 0) {
                    completeRandomTask()
                    taskTimerJob?.cancel()
                    return@launch
                }
            }
        }
    }

    fun completeRandomTask() {
        taskTimerJob?.cancel()
        viewModelScope.launch {
            val result = repository.completeTaskAndReward(
                taskId = "random",
                taskType = "plan_task",
                taskName = "random_task",
                points = 15,
                reason = "plan_task"
            )
            if (result is TaskCompletionResult.Success) {
                val current = _tasks.value.toMutableList()
                val idx = current.indexOfFirst { it.id == "random" }
                if (idx >= 0) {
                    current[idx] = current[idx].copy(current = 1)
                    _tasks.value = current
                    updateCompletionRate()
                }
                _taskDetailCompleted.value = true
                EyeCareDataStore.setRandomTaskDone()

                val plan = EyeCareDataStore.getPlan()
                if (plan.isNotEmpty()) {
                    val info = EyeCareDataStore.getCurrentCycleInfo()
                    val todayPlan = plan.find { it.day == info.dayInCycle }
                    if (todayPlan != null && EyeCareDataStore.getDayState(info.dayInCycle) == DayState.PENDING) {
                        EyeCareDataStore.checkInDayInCycle(info.dayInCycle)
                        repository.recordTaskCompletion(
                            taskType = "plan_task",
                            taskDescription = todayPlan.task,
                            pointsEarned = 0,
                            taskReference = "plan_day_${info.cycleNumber}_${info.dayInCycle}"
                        )
                    }
                }
                if (result.pointsAwarded > 0) {
                    triggerPointsAnimation("+${result.pointsAwarded} pts")
                }
            }
        }
    }

    fun closeTaskDetail() {
        taskTimerJob?.cancel()
        _showTaskDetail.value = false
        _taskDetailTemplate.value = null
    }

    fun startAssessment() {
        if (!_disclaimerAccepted.value) {
            _showDisclaimer.value = true
            return
        }
        beginAssessment()
    }

    fun acceptDisclaimer() {
        _disclaimerAccepted.value = true
        _showDisclaimer.value = false
        beginAssessment()
    }

    fun dismissDisclaimer() {
        _showDisclaimer.value = false
    }

    private fun beginAssessment() {
        _currentQuestionIndex.value = 0
        _answers.value = mutableMapOf()
        _assessmentResult.value = null
        _showAssessment.value = true
    }

    fun selectAnswer(score: Int) {
        val current = _currentQuestionIndex.value
        val questionId = assessmentQuestions[current].id
        val map = _answers.value.toMutableMap()
        map[questionId] = score
        _answers.value = map

        if (current < assessmentQuestions.size - 1) {
            _currentQuestionIndex.value = current + 1
        } else {
            completeAssessment()
        }
    }

    fun previousQuestion() {
        if (_currentQuestionIndex.value > 0) {
            _currentQuestionIndex.value = _currentQuestionIndex.value - 1
        }
    }

    private fun completeAssessment() {
        viewModelScope.launch {
            val completed = CompleteAssessmentUseCase(context, repository)(
                userId = SessionManager.requireUserId(),
                answers = _answers.value
            ).completed
            val level = completed.riskLevel
            val scores = completed.scores

            setRiskLevel(level)
            _assessmentResult.value = AssessmentResultData(level, scores.overallScore, completed.recommendation)
            refreshTasks()
        }
    }

    fun dismissAssessment() {
        _showAssessment.value = false
        _assessmentResult.value = null
    }

    // ── Timer (with persistence for process termination recovery) ──

    private val _showRest = MutableStateFlow(false)
    val showRest: StateFlow<Boolean> = _showRest.asStateFlow()

    private val _restSeconds = MutableStateFlow(DEFAULT_REST_SECONDS)
    val restSeconds: StateFlow<Long> = _restSeconds.asStateFlow()

    private val _timerSchedulingError = MutableStateFlow<String?>(null)
    val timerSchedulingError: StateFlow<String?> = _timerSchedulingError.asStateFlow()

    private val _pointsAnimation = MutableStateFlow<String?>(null)
    val pointsAnimation: StateFlow<String?> = _pointsAnimation.asStateFlow()

    @Volatile private var endTime: Long = 0L
    private var tickJob: Job? = null
    @Volatile private var restEndTime: Long = 0L
    private var restJob: Job? = null
    @Volatile private var restCancelled = false
    @Volatile private var savedRemainingSeconds: Long = 0L

    private suspend fun safeAddPoints(amount: Int, reason: String, referenceId: String): Int {
        return repository.awardPoints(amount, reason, referenceId)
    }

    private fun earnPoints(amount: Int, reason: String, referenceId: String) {
        viewModelScope.launch {
            val awarded = safeAddPoints(amount, reason, referenceId)
            if (awarded > 0) {
                triggerPointsAnimation("+$awarded pts")
                repository.upsertDailyRecord(
                    date = java.time.LocalDate.now().toString(),
                    pointsDelta = awarded
                )
            }
        }
    }

    private var screenTimeJob: Job? = null

    init {
        EyeCareDataStore.initializeForUser(context, userId)

        _streakDays.value = EyeCareDataStore.getStreakDays()
        _isCheckedIn.value = EyeCareDataStore.isTodayCheckedIn()
        _customDurationSeconds.value = EyeCareDataStore.getCustomDuration()

        viewModelScope.launch {
            AssessmentRepository.initialize(context, userId)
            AssessmentRepository.loadLatestAssessment()
            val latest = AssessmentRepository.latestAssessment.value
            if (latest != null) {
                _riskLevel.value = latest.riskLevel
            }
            // If no assessment exists, keep default MEDIUM risk level
            _totalSeconds.value = _customDurationSeconds.value ?: _riskLevel.value.durationSeconds
            _remainingSeconds.value = _totalSeconds.value
        }

        recoverTimerState()

        _tasks.value = listOf(
            TodayTask("1", "target", "Complete 3 gaze exercises", "Look 20 ft away for 20 seconds",
                target = 3, current = 0, type = TaskType.PROGRESS),
        ) + pickDailyRandomTask()

        refreshTasks()
        updateBadges()
        refreshScreenTime()

        // One-time migration of legacy points
        viewModelScope.launch {
            val legacyPoints = EyeCareDataStore.getLegacyPointsBalance()
            if (legacyPoints > 0) {
                repository.migrateLegacyPoints(userId, legacyPoints)
            }
        }
    }

    fun reloadAssessment() {
        viewModelScope.launch {
            AssessmentRepository.initialize(context, SessionManager.requireUserId())
            AssessmentRepository.loadLatestAssessment()
            val latest = AssessmentRepository.latestAssessment.value
            if (latest != null && _riskLevel.value != latest.riskLevel) {
                setRiskLevel(latest.riskLevel)
                refreshTasks()
            }
        }
    }

    private fun recoverTimerState() {
        val savedEndTime = timerPrefs.getLong("timer_end_time", 0L)
        val savedTotalSeconds = timerPrefs.getLong("timer_total_seconds", 0L)
        val savedStatus = timerPrefs.getString("timer_status", null)
        val savedRemaining = timerPrefs.getLong("timer_remaining_seconds", 0L)

        if (savedStatus != null) {
            when (savedStatus) {
                "RUNNING" -> {
                    if (savedEndTime > 0 && savedTotalSeconds > 0) {
                        val now = System.currentTimeMillis()
                        val remaining = ((savedEndTime - now) / 1000).coerceAtLeast(0)
                        if (remaining > 0) {
                            endTime = savedEndTime
                            _totalSeconds.value = savedTotalSeconds
                            _remainingSeconds.value = remaining
                            _progress.value = (1f - remaining.toFloat() / savedTotalSeconds.toFloat()).coerceIn(0f, 1f)
                            _timerPhase.value = TimerPhase.RUNNING
                            startTick()
                        } else {
                            clearTimerPersistence()
                            _remainingSeconds.value = _totalSeconds.value
                        }
                    } else {
                        clearTimerPersistence()
                        _remainingSeconds.value = _totalSeconds.value
                    }
                }
                "PAUSED" -> {
                    // Restore remaining seconds directly — do not calculate from endTime
                    val restored = if (savedRemaining > 0) savedRemaining
                    else ((savedEndTime - System.currentTimeMillis()) / 1000).coerceAtLeast(0)

                    _totalSeconds.value = if (savedTotalSeconds > 0) savedTotalSeconds else _totalSeconds.value
                    _remainingSeconds.value = restored.coerceAtLeast(0)
                    savedRemainingSeconds = _remainingSeconds.value
                    _progress.value = if (_totalSeconds.value > 0) {
                        (1f - _remainingSeconds.value.toFloat() / _totalSeconds.value.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    _timerPhase.value = TimerPhase.PAUSED
                }
                "EXPIRED" -> {
                    clearTimerPersistence()
                    _timerPhase.value = TimerPhase.COMPLETED
                    _remainingSeconds.value = _totalSeconds.value
                }
                else -> {
                    clearTimerPersistence()
                    _remainingSeconds.value = _totalSeconds.value
                }
            }
        } else {
            _remainingSeconds.value = _totalSeconds.value
        }
    }

    private fun persistTimerState(status: String) {
        val timerId = "timer_$userId"
        timerPrefs.edit()
            .putString("timer_owner_user_id", userId)
            .putString("timer_id", timerId)
            .putLong("timer_end_time", endTime)
            .putLong("timer_total_seconds", _totalSeconds.value)
            .putString("timer_status", status)
            .putLong("timer_remaining_seconds", _remainingSeconds.value)
            .apply()
    }

    private fun clearTimerPersistence() {
        timerPrefs.edit()
            .remove("timer_owner_user_id")
            .remove("timer_id")
            .remove("timer_end_time")
            .remove("timer_total_seconds")
            .remove("timer_status")
            .remove("timer_remaining_seconds")
            .apply()
    }

    fun refreshScreenTime() {
        val granted = ScreenTimeTracker.isPermissionGranted(context)
        _hasUsagePermission.value = granted
        if (granted) {
            val millis = ScreenTimeTracker.getTodayScreenTime(context)
            _screenTime.value = ScreenTimeTracker.formatScreenTime(millis)
            updateCompletionRate()
            // Persist screen time to DailyRecord
            viewModelScope.launch {
                repository.upsertDailyRecord(
                    date = java.time.LocalDate.now().toString(),
                    screenTimeMillis = millis,
                    screenTimeTracked = true
                )
            }
        } else {
            _screenTime.value = "Grant needed"
            updateCompletionRate()
        }
    }

    fun startScreenTimePolling() {
        if (screenTimeJob?.isActive == true) return
        screenTimeJob = viewModelScope.launch {
            while (isActive) {
                delay(60_000)
                val granted = ScreenTimeTracker.isPermissionGranted(context)
                _hasUsagePermission.value = granted
                if (granted) {
                    val updated = ScreenTimeTracker.getTodayScreenTime(context)
                    _screenTime.value = ScreenTimeTracker.formatScreenTime(updated)
                    updateCompletionRate()
                    repository.upsertDailyRecord(
                        date = java.time.LocalDate.now().toString(),
                        screenTimeMillis = updated,
                        screenTimeTracked = true
                    )
                }
            }
        }
    }

    fun stopScreenTimePolling() {
        screenTimeJob?.cancel()
        screenTimeJob = null
    }

    private fun updateCompletionRate() {
        val tasks = _tasks.value
        val completable = tasks.filter { it.type == TaskType.PROGRESS || it.type == TaskType.CHECKBOX }
        if (completable.isEmpty()) {
            _completionRate.value = "--"
            return
        }
        val completed = completable.count { it.current >= it.target }
        val percent = (completed * 100) / completable.size
        _completionRate.value = "$percent%"
    }

    fun openUsagePermissionSettings() {
        ScreenTimeTracker.openPermissionSettings(context)
    }

    fun startTimer() {
        val now = System.currentTimeMillis()
        when (_timerPhase.value) {
            TimerPhase.IDLE, TimerPhase.COMPLETED -> {
                endTime = now + _totalSeconds.value * 1000
                _remainingSeconds.value = _totalSeconds.value
            }
            TimerPhase.PAUSED -> {
                endTime = now + savedRemainingSeconds * 1000
            }
            else -> return
        }
        _timerPhase.value = TimerPhase.RUNNING
        persistTimerState("RUNNING")

        val scheduleResult = TimerScheduler.scheduleTimerEnd(context, endTime, "timer_$userId")
        when (scheduleResult) {
            is com.gyroyaooo.eyecare.util.TimerScheduleResult.ExactScheduled -> {
                _timerSchedulingError.value = null
            }
            is com.gyroyaooo.eyecare.util.TimerScheduleResult.InexactScheduled -> {
                _timerSchedulingError.value = null
            }
            is com.gyroyaooo.eyecare.util.TimerScheduleResult.Failed -> {
                _timerSchedulingError.value = "The timer is running in the app, but a background notification could not be scheduled. Enable alarms or notifications to receive reminders while EyeCare is closed."
            }
        }

        startTick()
    }

    fun pauseTimer() {
        savedRemainingSeconds = _remainingSeconds.value
        _timerPhase.value = TimerPhase.PAUSED
        tickJob?.cancel()
        TimerScheduler.cancelTimerEnd(context, "timer_$userId")
        persistTimerState("PAUSED")
    }

    private fun startTick() {
        tickJob?.cancel()
        tickJob = viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val remaining = ((endTime - now) / 1000).coerceAtLeast(0)
                _remainingSeconds.value = remaining
                _progress.value = if (_totalSeconds.value > 0) {
                    (1f - remaining.toFloat() / _totalSeconds.value.toFloat()).coerceIn(0f, 1f)
                } else 0f

                if (remaining <= 0) {
                    _timerPhase.value = TimerPhase.COMPLETED
                    clearTimerPersistence()
                    TimerScheduler.cancelTimerEnd(context, "timer_$userId")
                    TimerNotificationHelper.sendBreakNotification(context, userId, "timer_$userId")
                    tickJob?.cancel()
                    startRest()
                    return@launch
                }
                delay(500)
            }
        }
    }

    fun startRest() {
        if (_timerPhase.value == TimerPhase.RESTING && _showRest.value) return
        restCancelled = false
        _timerPhase.value = TimerPhase.RESTING
        _showRest.value = true
        _restSeconds.value = DEFAULT_REST_SECONDS
        restEndTime = System.currentTimeMillis() + DEFAULT_REST_SECONDS * 1000

        restJob?.cancel()
        restJob = viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val remaining = ((restEndTime - now) / 1000).coerceAtLeast(0)
                _restSeconds.value = remaining
                if (remaining <= 0) {
                    _showRest.value = false
                    completeRestAndAddPoints()
                    restJob?.cancel()
                    return@launch
                }
                delay(500)
            }
        }
    }

    private fun completeRestAndAddPoints() {
        if (restCancelled) return
        TimerScheduler.cancelTimerEnd(context, "timer_$userId")
        viewModelScope.launch {
            if (restCancelled) return@launch
            repository.upsertDailyRecord(
                date = java.time.LocalDate.now().toString(),
                timerBreaksDelta = 1
            )
        }
        completeGazeTraining()
        viewModelScope.launch {
            if (restCancelled) return@launch
            val restRefId = "rest_${java.time.LocalDate.now()}"
            val awarded = safeAddPoints(30, "rest_complete", restRefId)
            if (awarded > 0) {
                triggerPointsAnimation("+$awarded pts")
                repository.upsertDailyRecord(
                    date = java.time.LocalDate.now().toString(),
                    pointsDelta = awarded
                )
            }
        }
        resetTimer()
    }

    private fun completeGazeTraining() {
        if (restCancelled) return
        val current = _tasks.value.toMutableList()
        val idx = current.indexOfFirst { it.id == "1" }
        if (idx < 0) return
        val task = current[idx]
        if (task.current >= task.target) return
        val newCount = task.current + 1
        current[idx] = task.copy(current = newCount)
        _tasks.value = current
        updateCompletionRate()
        EyeCareDataStore.setGazeCount(newCount)
        viewModelScope.launch {
            if (restCancelled) return@launch
            repository.upsertDailyRecord(
                date = java.time.LocalDate.now().toString(),
                gazeExercisesDelta = 1
            )
        }
        viewModelScope.launch {
            if (restCancelled) return@launch
            val refId = "gaze_${java.time.LocalDate.now()}_$newCount"
            val awarded = safeAddPoints(20, "gaze_exercise", refId)
            if (awarded > 0) {
                triggerPointsAnimation("+$awarded pts")
                repository.upsertDailyRecord(
                    date = java.time.LocalDate.now().toString(),
                    pointsDelta = awarded
                )
            }
        }
    }

    fun cancelTimer() {
        restCancelled = true
        tickJob?.cancel()
        restJob?.cancel()
        _showRest.value = false
        _timerPhase.value = TimerPhase.IDLE
        _totalSeconds.value = _customDurationSeconds.value ?: _riskLevel.value.durationSeconds
        _remainingSeconds.value = _totalSeconds.value
        _progress.value = 0f
        savedRemainingSeconds = 0L
        _timerSchedulingError.value = null
        clearTimerPersistence()
        TimerScheduler.cancelTimerEnd(context, "timer_$userId")
    }

    private fun resetTimer() {
        _timerPhase.value = TimerPhase.IDLE
        _totalSeconds.value = _customDurationSeconds.value ?: _riskLevel.value.durationSeconds
        _remainingSeconds.value = _totalSeconds.value
        _progress.value = 0f
        savedRemainingSeconds = 0L
        clearTimerPersistence()
    }

    fun openDurationPicker() { _showDurationPicker.value = true }
    fun closeDurationPicker() { _showDurationPicker.value = false }

    fun setCustomDuration(seconds: Long) {
        _customDurationSeconds.value = seconds
        EyeCareDataStore.setCustomDuration(seconds)
        _showDurationPicker.value = false
        if (_timerPhase.value == TimerPhase.IDLE || _timerPhase.value == TimerPhase.COMPLETED) {
            resetTimer()
        }
    }

    fun resetToDefaultDuration() {
        _customDurationSeconds.value = null
        EyeCareDataStore.setCustomDuration(null)
        _showDurationPicker.value = false
        if (_timerPhase.value == TimerPhase.IDLE || _timerPhase.value == TimerPhase.COMPLETED) {
            resetTimer()
        }
    }

    fun checkIn() {
        if (_isCheckedIn.value) return
        _isCheckedIn.value = true
        _showCheckInAnimation.value = true

        val today = java.time.LocalDate.now()
        val lastCheckIn = EyeCareDataStore.getLastCheckInDate()
        val currentStreak = EyeCareDataStore.getStreakDays()

        val newStreak = if (lastCheckIn == null) {
            1
        } else if (lastCheckIn == today.minusDays(1)) {
            currentStreak + 1
        } else if (lastCheckIn == today) {
            currentStreak
        } else {
            1
        }
        _streakDays.value = newStreak

        EyeCareDataStore.setTodayCheckedIn()
        EyeCareDataStore.setStreakDays(newStreak)
        EyeCareDataStore.setLastCheckInDate(today)

        updateBadges()
        viewModelScope.launch {
            val refId = "checkin_${today}"
            val awarded = safeAddPoints(5, "daily_checkin", refId)
            if (awarded > 0) {
                triggerPointsAnimation("+$awarded pts")
            }
            repository.upsertDailyRecord(
                date = today.toString(),
                checkedIn = true,
                pointsDelta = awarded
            )
            delay(2000)
            _showCheckInAnimation.value = false
        }
    }

    private fun updateBadges() {
        val days = _streakDays.value
        _badges.value = _badges.value.map { it.copy(unlocked = days >= it.threshold) }
    }

    fun completeTask(taskId: String) {
        val current = _tasks.value.toMutableList()
        val index = current.indexOfFirst { it.id == taskId }
        if (index < 0) return
        val task = current[index]
        if (task.current >= task.target) return

        if (task.type == TaskType.PROGRESS) {
            _pointsAnimation.value = "Complete a focus session for this"
            return
        }

        if (task.type == TaskType.CHECKBOX) {
            viewModelScope.launch {
                val result = repository.completeTaskAndReward(
                    taskId = taskId,
                    taskType = "checkbox_task",
                    taskName = task.title,
                    points = 5,
                    reason = "task_complete"
                )
                if (result is TaskCompletionResult.Success) {
                    current[index] = task.copy(current = task.current + 1)
                    _tasks.value = current
                    updateCompletionRate()
                    if (result.pointsAwarded > 0) {
                        triggerPointsAnimation("+${result.pointsAwarded} pts")
                    }
                }
            }
        }
    }

    fun setRiskLevel(level: HabitRiskLevel) {
        _riskLevel.value = level
        EyeCareDataStore.saveRiskLevel(level.name)
        _totalSeconds.value = _customDurationSeconds.value ?: level.durationSeconds
        if (_timerPhase.value == TimerPhase.IDLE || _timerPhase.value == TimerPhase.COMPLETED) {
            resetTimer()
        }
    }

    private fun triggerPointsAnimation(text: String) {
        _pointsAnimation.value = text
        viewModelScope.launch {
            delay(1500)
            _pointsAnimation.value = null
        }
    }

    fun dismissPointsAnimation() { _pointsAnimation.value = null }

    fun openNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    override fun onCleared() {
        tickJob?.cancel()
        restJob?.cancel()
        screenTimeJob?.cancel()
        taskTimerJob?.cancel()
        super.onCleared()
    }
}

fun formatTime(seconds: Long): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}

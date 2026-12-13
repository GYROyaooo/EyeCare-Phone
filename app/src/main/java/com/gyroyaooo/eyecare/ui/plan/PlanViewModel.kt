package com.gyroyaooo.eyecare.ui.plan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.gyroyaooo.eyecare.data.*
import com.gyroyaooo.eyecare.data.SessionManager
import com.gyroyaooo.eyecare.ui.i18n.AppStrings
import com.gyroyaooo.eyecare.util.ScreenTimeTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

data class Recommendation(
    val id: String,
    val category: String,
    val icon: String,
    val title: String,
    val description: String,
    val fullContent: String = ""
)

data class KnowledgeArticle(
    val icon: String,
    val title: String,
    val description: String,
    val featured: Boolean = false,
    val fullContent: String = ""
)

data class AssessmentQuestion(
    val id: Int,
    val question: String,
    val options: List<String>
)

sealed class PlanToast {
    data class Complete(val points: Int) : PlanToast()
    data object AlreadyCompleted : PlanToast()
    data object Failure : PlanToast()

    fun toMessage(strings: AppStrings): String = when (this) {
        is Complete -> if (points > 0) strings.planToastCompletePts.replace("{0}", points.toString()) else strings.planToastComplete
        AlreadyCompleted -> strings.planToastAlreadyDone
        Failure -> strings.planToastFailed
    }
}

class PlanViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val repository = EyeCareRepository(application)
    private val userId = SessionManager.requireUserId()

    private val _riskLevel = MutableStateFlow(HabitRiskLevel.MEDIUM)
    val riskLevel: StateFlow<HabitRiskLevel> = _riskLevel.asStateFlow()

    private val _streakDays = MutableStateFlow(0)
    val streakDays: StateFlow<Int> = _streakDays.asStateFlow()

    private val _habitAssessmentConclusion = MutableStateFlow(
        "Keep up your healthy eye habits!"
    )
    val habitAssessmentConclusion: StateFlow<String> = _habitAssessmentConclusion.asStateFlow()

    private val _overallScore = MutableStateFlow(0)
    val overallScore: StateFlow<Int> = _overallScore.asStateFlow()

    private val _riskDimensions = MutableStateFlow(
        listOf(
            RiskDimension("Night-time Use", 0, 4, 0),
            RiskDimension("Prolonged & Close Viewing", 0, 8, 0),
            RiskDimension("Self-reported Discomfort", 0, 4, 0),
            RiskDimension("Display & Lighting Comfort", 0, 8, 0)
        )
    )
    val riskDimensions: StateFlow<List<RiskDimension>> = _riskDimensions.asStateFlow()

    private val _cycleInfo = MutableStateFlow(CycleInfo(1, 1, java.time.LocalDate.now()))
    val cycleInfo: StateFlow<CycleInfo> = _cycleInfo.asStateFlow()

    private val _sevenDayPlan = MutableStateFlow<List<PlanDay>>(emptyList())
    val sevenDayPlan: StateFlow<List<PlanDay>> = _sevenDayPlan.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Night Use")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val categories = listOf("Night Use", "Viewing Habits", "Discomfort", "Display Setup")

    private val _recommendations: MutableStateFlow<List<Recommendation>>
    val recommendations: StateFlow<List<Recommendation>>

    private val _knowledgeArticles: MutableStateFlow<List<KnowledgeArticle>>
    val knowledgeArticles: StateFlow<List<KnowledgeArticle>>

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

    private val _assessmentResult = MutableStateFlow<AssessmentResultData?>(null)
    val assessmentResult: StateFlow<AssessmentResultData?> = _assessmentResult.asStateFlow()

    data class AssessmentResultData(
        val riskLevel: HabitRiskLevel,
        val totalScore: Int,
        val recommendation: String
    )

    val assessmentQuestions: List<AssessmentQuestion> = AssessmentScoring.questions.map { q ->
        AssessmentQuestion(q.id, q.question, q.options)
    }

    private val _showDetailPopup = MutableStateFlow(false)
    val showDetailPopup: StateFlow<Boolean> = _showDetailPopup.asStateFlow()

    private val _detailTitle = MutableStateFlow("")
    val detailTitle: StateFlow<String> = _detailTitle.asStateFlow()

    private val _detailContent = MutableStateFlow("")
    val detailContent: StateFlow<String> = _detailContent.asStateFlow()

    private val _pointsToast = MutableStateFlow<PlanToast?>(null)
    val pointsToast: StateFlow<PlanToast?> = _pointsToast.asStateFlow()

    private val dimensionToCategory = mapOf(
        "Night-time Use" to "Night Use",
        "Prolonged & Close Viewing" to "Viewing Habits",
        "Self-reported Discomfort" to "Discomfort",
        "Display & Lighting Comfort" to "Display Setup"
    )

    init {
        EyeCareDataStore.initializeForUser(context, userId)
        EyeCareDataStore.advanceCycleIfNeeded()

        AssessmentRepository.initialize(context, userId)

        val info = EyeCareDataStore.getCurrentCycleInfo()
        _cycleInfo.value = info

        viewModelScope.launch {
            AssessmentRepository.loadLatestAssessment()
            val latest = AssessmentRepository.latestAssessment.value
            if (latest != null) {
                _riskLevel.value = latest.riskLevel
                _overallScore.value = latest.scores.overallScore
                _riskDimensions.value = latest.dimensions
                _habitAssessmentConclusion.value = latest.conclusion
            } else {
                // One-time legacy assessment migration from SharedPreferences to Room
                AssessmentRepository.migrateLegacyAssessmentIfNeeded(context, userId)
                AssessmentRepository.loadLatestAssessment()
                val migrated = AssessmentRepository.latestAssessment.value
                if (migrated != null) {
                    _riskLevel.value = migrated.riskLevel
                    _overallScore.value = migrated.scores.overallScore
                    _riskDimensions.value = migrated.dimensions
                    _habitAssessmentConclusion.value = migrated.conclusion
                } else {
                    _riskDimensions.value = defaultRiskDimensions()
                    _riskLevel.value = HabitRiskLevel.MEDIUM
                }
            }

            val cached = EyeCareDataStore.getPlan()
            val cachedCycle = EyeCareDataStore.getPlanCycleNumber()
            if (cached.isNotEmpty() && cachedCycle == info.cycleNumber) {
                _sevenDayPlan.value = cached
            } else {
                val screenMillis = if (ScreenTimeTracker.isPermissionGranted(context)) {
                    ScreenTimeTracker.getTodayScreenTime(context)
                } else 0L
                val dims = _riskDimensions.value
                val generated = TaskGenerator.generate(dims, screenMillis, info.cycleNumber)
                _sevenDayPlan.value = generated
                EyeCareDataStore.savePlan(generated, info.cycleNumber)
            }

            // Reconcile plan cache with Room: if Room contains TaskCompletion
            // records for this cycle that the cache does not reflect, repair the
            // cache so Room is authoritative.
            reconcilePlanCompletions(info)

            // One-time migration of legacy points
            val legacyPoints = EyeCareDataStore.getLegacyPointsBalance()
            if (legacyPoints > 0) {
                repository.migrateLegacyPoints(userId, legacyPoints)
            }
        }

        _streakDays.value = EyeCareDataStore.getStreakDays()

        _recommendations = MutableStateFlow(buildRecommendations())
        recommendations = _recommendations.asStateFlow()

        _knowledgeArticles = MutableStateFlow(buildKnowledgeArticles())
        knowledgeArticles = _knowledgeArticles.asStateFlow()

        selectDefaultCategory()
    }

    private fun defaultRiskDimensions(): List<RiskDimension> {
        return listOf(
            RiskDimension("Night-time Use", 0, 4, 0),
            RiskDimension("Prolonged & Close Viewing", 0, 8, 0),
            RiskDimension("Self-reported Discomfort", 0, 4, 0),
            RiskDimension("Display & Lighting Comfort", 0, 8, 0)
        )
    }

    private fun selectDefaultCategory() {
        val dims = _riskDimensions.value
        if (dims.isEmpty()) {
            _selectedCategory.value = "Display Setup"
            return
        }
        val maxDim = dims.maxByOrNull { it.percentage } ?: return
        _selectedCategory.value = dimensionToCategory[maxDim.name] ?: "Display Setup"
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

    fun dismissAssessment() {
        _showAssessment.value = false
        _assessmentResult.value = null
    }

    private fun completeAssessment() {
        viewModelScope.launch {
            val outcome = CompleteAssessmentUseCase(context, repository)(
                userId = userId,
                answers = _answers.value
            )
            val completed = outcome.completed
            val level = completed.riskLevel
            val scores = completed.scores
            val dims = completed.dimensions

            _riskLevel.value = level
            _overallScore.value = scores.overallScore
            _riskDimensions.value = dims
            _habitAssessmentConclusion.value = completed.conclusion

            _assessmentResult.value = AssessmentResultData(level, scores.overallScore, completed.recommendation)
            _sevenDayPlan.value = outcome.sevenDayPlan

            selectDefaultCategory()
        }
    }

    fun completePlanTask(day: Int) {
        val info = _cycleInfo.value
        val today = info.dayInCycle
        if (day != today) return

        val state = EyeCareDataStore.getDayState(day)
        if (state != DayState.PENDING) return

        viewModelScope.launch {
            val planDay = _sevenDayPlan.value.find { it.day == day }
            val points = planDay?.pointsReward?.coerceAtLeast(5) ?: 5
            val result = repository.completeTaskAndReward(
                taskId = "plan_day_${info.cycleNumber}_$day",
                taskType = "plan_task",
                taskName = "plan_day_$day",
                points = points,
                reason = "plan_task_complete"
            )
            when (result) {
                is TaskCompletionResult.Success -> {
                    EyeCareDataStore.checkInDayInCycle(day)
                    val totalAwarded = result.pointsAwarded

                    if (day == 7) {
                        val allCheckedIn = (1..6).all { EyeCareDataStore.isDayCheckedIn(it) }
                        if (allCheckedIn && !EyeCareDataStore.isFullAttendanceAwarded()) {
                            EyeCareDataStore.setFullAttendanceAwarded()
                            val bonusRefId = "full_attendance_${info.cycleNumber}"
                            val bonusAwarded = repository.awardPoints(20, "full_attendance", bonusRefId)
                            val total = totalAwarded + bonusAwarded
                            _pointsToast.value = if (total > 0) PlanToast.Complete(total) else PlanToast.Complete(0)
                            if (bonusAwarded > 0) {
                                repository.upsertDailyRecord(
                                    date = java.time.LocalDate.now().toString(),
                                    pointsDelta = bonusAwarded
                                )
                            }
                        } else {
                            _pointsToast.value = if (totalAwarded > 0) PlanToast.Complete(totalAwarded) else PlanToast.Complete(0)
                        }
                    } else {
                        _pointsToast.value = if (totalAwarded > 0) PlanToast.Complete(totalAwarded) else PlanToast.Complete(0)
                    }
                }
                is TaskCompletionResult.AlreadyCompleted -> {
                    // Room says already done; repair cache
                    EyeCareDataStore.checkInDayInCycle(day)
                    _pointsToast.value = PlanToast.AlreadyCompleted
                }
                is TaskCompletionResult.Failure -> {
                    // Notify user of failure but don't crash
                    _pointsToast.value = PlanToast.Failure
                }
            }
        }

        _sevenDayPlan.value = _sevenDayPlan.value.map {
            it.copy(completed = EyeCareDataStore.getDayState(it.day) == DayState.COMPLETED)
        }
        EyeCareDataStore.savePlan(_sevenDayPlan.value, info.cycleNumber)
    }

    fun getDayState(day: Int): DayState = EyeCareDataStore.getDayState(day)

    /**
     * Reconcile the SharedPreferences plan cache against Room TaskCompletion records.
     * Room is authoritative: if a task is recorded as completed in Room but the cache
     * says it is pending, the cache is repaired to mark that plan day as completed.
     */
    private suspend fun reconcilePlanCompletions(info: CycleInfo) {
        try {
            val plan = _sevenDayPlan.value
            if (plan.isEmpty()) return
            val startDate = info.startDate
            val endDate = startDate.plusDays(6)
            val completions = repository.getTaskCompletionsForRange(
                userId, startDate.toString(), endDate.toString()
            )
            var repaired = false
            val reconciled = plan.map { day ->
                val taskRef = "plan_day_${info.cycleNumber}_${day.day}"
                val isCompletedInRoom = completions.any {
                    it.taskReference == taskRef || it.taskReference.endsWith(":$taskRef")
                }
                if (isCompletedInRoom && !day.completed) {
                    // Room says completed but cache disagrees — repair cache
                    EyeCareDataStore.checkInDayInCycle(day.day)
                    repaired = true
                    day.copy(completed = true)
                } else {
                    day
                }
            }
            if (repaired) {
                _sevenDayPlan.value = reconciled
                EyeCareDataStore.savePlan(reconciled, info.cycleNumber)
            }
        } catch (e: Exception) {
            android.util.Log.e("PlanViewModel", "Reconciliation failed", e)
        }
    }

    fun selectCategory(category: String) { _selectedCategory.value = category }

    fun getFilteredRecommendations(): List<Recommendation> {
        val cat = _selectedCategory.value
        return _recommendations.value.filter { it.category == cat }
    }

    fun getPersonalizedKnowledge(): List<KnowledgeArticle> {
        val dims = _riskDimensions.value
        if (dims.isEmpty()) return _knowledgeArticles.value

        val maxDim = dims.maxByOrNull { it.percentage } ?: return _knowledgeArticles.value

        val articles = _knowledgeArticles.value.toMutableList()
        val priorityIdx = articles.indexOfFirst { article ->
            when (maxDim.name) {
                "Night-time Use" -> article.title.contains("Blue Light", ignoreCase = true) ||
                        article.title.contains("Strain", ignoreCase = true)
                "Prolonged & Close Viewing" -> article.title.contains("Habits", ignoreCase = true) ||
                        article.title.contains("Strain", ignoreCase = true)
                "Self-reported Discomfort" -> article.title.contains("Strain", ignoreCase = true) ||
                        article.title.contains("Nutrition", ignoreCase = true)
                "Display & Lighting Comfort" -> article.title.contains("Blue Light", ignoreCase = true) ||
                        article.title.contains("Nutrition", ignoreCase = true)
                else -> false
            }
        }

        if (priorityIdx > 0) {
            val priority = articles.removeAt(priorityIdx)
            return listOf(priority.copy(featured = true)) + articles.map { it.copy(featured = false) }
        }
        return articles
    }

    fun openDetailPopup(title: String, content: String) {
        _detailTitle.value = title
        _detailContent.value = content
        _showDetailPopup.value = true
    }

    fun closeDetailPopup() { _showDetailPopup.value = false }

    fun dismissPointsToast() { _pointsToast.value = null }

    fun reloadFromRepository() {
        viewModelScope.launch {
            AssessmentRepository.initialize(context, userId)
            AssessmentRepository.loadLatestAssessment()
            val latest = AssessmentRepository.latestAssessment.value
            if (latest != null && _riskLevel.value != latest.riskLevel) {
                _riskLevel.value = latest.riskLevel
                _overallScore.value = latest.scores.overallScore
                _riskDimensions.value = latest.dimensions
                _habitAssessmentConclusion.value = latest.conclusion
                selectDefaultCategory()
            }
        }
    }

    private fun buildRecommendations(): List<Recommendation> = listOf(
        Recommendation("1", "Night Use", "phone", "Night Mode Essential",
            "Enable night mode or blue light filter on all devices after sunset.",
            fullContent = "Blue light from screens suppresses melatonin, the hormone that regulates sleep. Exposure within 1–2 hours of bedtime can delay sleep onset and reduce sleep quality.\n\nSet your devices to automatically enable night mode (Night Shift on iOS, Night Light on Android) at sunset. For stronger protection, install a blue-light filter app and keep screen brightness below 30% in the evening.\n\nStudies show that consistent use of night mode before bed can significantly improve sleep quality and reduce next-day eye fatigue."),
        Recommendation("2", "Night Use", "night_detox", "Adjust Screen Settings",
            "Reduce blue light, lower brightness, and increase text size.",
            fullContent = "Fine-tuning your screen settings is one of the easiest ways to reduce daily eye strain. Three adjustments make the biggest difference:\n\n• Brightness: Match screen brightness to ambient light — never brighter than your surroundings.\n• Text size: Increase font size so you can read comfortably without squinting or leaning in.\n• Color temperature: Use warmer tones (lower color temperature) in the evening to reduce blue light exposure.\n\nThese small changes, applied consistently across all your devices, can reduce eye fatigue by up to 40% during prolonged screen sessions."),
        Recommendation("3", "Viewing Habits", "timer", "Follow the 20-20-20 Rule",
            "Every 20 minutes, look at something 20 feet away for 20 seconds.",
            fullContent = "The 20-20-20 rule is one of the most effective and widely recommended practices for preventing digital eye strain. When you stare at a screen, your eyes' focusing muscles remain locked in one position, leading to fatigue and discomfort.\n\nEvery 20 minutes, pause and look at an object at least 20 feet (6 meters) away for 20 seconds. This allows your ciliary muscles to relax and your blink rate to recover.\n\nSet a repeating timer or use the built-in EyeCare break reminders. After a full day of following this rule, most people report noticeably less eye fatigue and fewer headaches."),
        Recommendation("4", "Viewing Habits", "distance", "Maintain Proper Distance",
            "Keep your screen at arm's length, about 40-75 cm from your eyes.",
            fullContent = "Viewing distance directly affects how hard your eyes must work. Holding a phone too close forces your eyes to converge and accommodate more strongly, which can lead to eye strain, headaches, and in children, may contribute to myopia progression.\n\nThe ideal distance for phones is 40–75 cm (16–30 inches) — roughly arm's length. For desktop monitors, aim for 50–100 cm (20–40 inches).\n\nIf you find yourself leaning in, increase your font size. Position screens slightly below eye level (about 15–20 degrees) to reduce strain on both your eyes and neck."),
        Recommendation("5", "Discomfort", "blink", "Blink More Often",
            "Consciously blink every few seconds to keep your eyes lubricated.",
            fullContent = "People blink about 15–20 times per minute under normal conditions, but during screen use, the blink rate drops to as low as 5–7 times per minute. This leads to tear film instability, dry spots on the cornea, and that gritty, tired feeling in your eyes.\n\nPractice the 'blink break': every 5 minutes, blink slowly and deliberately 10 times. Each blink should be a full closure — upper lid meeting lower lid — to spread tears evenly across the eye surface.\n\nConscious blinking is a free, instant, and surprisingly effective way to combat screen-related dry eye symptoms."),
        Recommendation("6", "Discomfort", "palm_heat", "Use Artificial Tears",
            "Use preservative-free eye drops if you experience dryness.",
            fullContent = "Artificial tears supplement your natural tear film and provide immediate relief from dry, irritated eyes caused by prolonged screen use. However, choosing the right type is important.\n\n• Preservative-free: Best for frequent use (more than 4 times daily). Preservatives in multi-dose bottles can irritate the eye with repeated use.\n• Lipid-based drops: Helpful if your tears evaporate too quickly.\n• Avoid redness-relief drops: These constrict blood vessels but do not treat dryness and can cause rebound redness.\n\nApply drops before your eyes feel uncomfortable — prevention is more effective than treating established dryness."),
        Recommendation("7", "Display Setup", "desk_lamp", "Optimize Room Lighting",
            "Avoid screen glare from windows and overhead lights.",
            fullContent = "Poor room lighting is a major but often overlooked contributor to eye strain. Glare from windows or bright overhead lights forces your eyes to constantly adapt between bright and dark areas, causing fatigue.\n\n• Position screens perpendicular to windows, never directly in front of or behind them.\n• Use indirect or diffused lighting rather than direct overhead lights.\n• Maintain moderate ambient brightness — the room should be about half as bright as your screen.\n• Consider bias lighting behind monitors to reduce contrast strain.\n\nProper lighting setup can reduce eye strain as much as taking regular breaks."),
        Recommendation("8", "Display Setup", "lighting", "Take Regular Breaks",
            "Stand up and walk away from screens for at least 5 minutes every hour.",
            fullContent = "The human eye is not designed for hours of near-focus work. Taking regular breaks gives your focusing muscles a chance to relax and recharges your attention.\n\n• Micro-breaks (every 20 min): 20 seconds — look away, blink, stretch your neck.\n• Short breaks (every hour): 5 minutes — stand up, walk around, look out a window.\n• Long breaks (every 2–3 hours): 15–30 minutes — step outside, get natural light.\n\nResearch shows that workers who take regular short breaks report less eye strain, higher productivity, and fewer musculoskeletal complaints than those who power through long sessions.")
    )

    private fun buildKnowledgeArticles(): List<KnowledgeArticle> = listOf(
        KnowledgeArticle("display_tech", "Understanding Digital Eye Strain",
            "Learn what causes eye strain and how to prevent it.",
            featured = true,
            fullContent = "Digital eye strain (DES), also known as computer vision syndrome, affects an estimated 50–90% of people who use digital devices regularly. It is not a single condition but a collection of symptoms caused by prolonged screen use.\n\nCommon symptoms include dry or watery eyes, blurred vision, difficulty focusing, headaches, and neck or shoulder pain. These arise from a combination of factors: reduced blinking, sustained near-focus muscle effort, glare and reflections, poor posture, and exposure to blue light.\n\nPrevention strategies work best when combined: follow the 20-20-20 rule, maintain proper screen distance, ensure adequate ambient lighting, blink consciously, and take regular breaks. Eye exams are recommended at least annually for regular screen users. DES is preventable — consistent habits are the key."),
        KnowledgeArticle("rule_202020", "The Science of Blue Light",
            "How blue light affects your sleep and eye health.",
            fullContent = "Blue light is part of the visible light spectrum with short wavelengths (380–500 nm) and high energy. It is emitted naturally by the sun but also by digital screens, LED lighting, and fluorescent bulbs.\n\nDuring daylight hours, blue light is beneficial — it boosts alertness, improves mood, and helps regulate your circadian rhythm. However, excessive evening exposure from screens can suppress melatonin production, making it harder to fall asleep and reducing sleep quality.\n\nWhile blue light from screens does not cause permanent retinal damage at normal exposure levels, it does contribute to digital eye strain and sleep disruption. Practical steps include enabling night mode after sunset, using warm-toned screen settings, and ideally avoiding screens for 30–60 minutes before bed. Blue-light filtering glasses may provide additional comfort but are not a substitute for good screen habits."),
        KnowledgeArticle("evening_screen", "Building Healthy Screen Habits",
            "Practical tips for reducing screen-related eye strain.",
            fullContent = "Building healthy screen habits does not require drastic lifestyle changes. Small, consistent adjustments are more effective than occasional large efforts.\n\nStart with one or two changes: set a break reminder every 20 minutes, increase your font size by one level, or move your charger away from your bed to discourage late-night scrolling. Once those become automatic, add another habit.\n\nTrack your progress: note how your eyes feel at the end of each day. After a week of consistent breaks, most people notice less evening eye fatigue. After a month, many report fewer headaches and better sleep.\n\nConsistency matters more than perfection. A habit done 80% of the time is far better than one done 100% for a week and then abandoned."),
        KnowledgeArticle("eye_comfort", "Nutrition for Eye Health",
            "Foods that support healthy vision.",
            fullContent = "While no food can magically cure eye problems, a well-balanced diet rich in specific nutrients supports long-term eye health and may reduce the risk of age-related vision conditions.\n\n• Lutein and Zeaxanthin: Found in leafy greens (spinach, kale), eggs, and corn. These antioxidants accumulate in the retina and help filter harmful blue light.\n• Omega-3 fatty acids: Found in salmon, sardines, flaxseeds, and walnuts. Omega-3s support the tear film and may reduce dry eye symptoms.\n• Vitamin C: Found in citrus fruits, bell peppers, and strawberries. An antioxidant that supports blood vessels in the eye.\n• Vitamin E: Found in almonds, sunflower seeds, and avocados. Protects eye cells from oxidative damage.\n• Zinc: Found in beans, nuts, and whole grains. Helps vitamin A travel from the liver to the retina to produce melanin, a protective pigment.\n\nStaying well-hydrated is equally important — dehydration can worsen dry eye symptoms. Aim for a colorful plate and adequate water intake daily.")
    )
}

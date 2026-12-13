package com.gyroyaooo.eyecare.data

data class RiskDimension(
    val name: String,
    val score: Int,
    val maxScore: Int,
    val percentage: Int
)

data class PlanDay(
    val day: Int,
    val task: String,
    val completed: Boolean = false,
    val dimension: String = "",
    val difficulty: Int = 1,
    val durationSeconds: Int = 0,
    val pointsReward: Int = 15,
    val completionType: String = "manual" // "manual", "timer", "gaze"
)

object TaskGenerator {

    data class TaskTemplate(
        val dimension: String,
        val difficulty: Int,
        val description: String
    )

    private val taskPool: Map<String, Map<Int, List<String>>> = mapOf(
        "Night-time Use" to mapOf(
            1 to listOf(
                "Enable night mode 1 hour before bed",
                "Reduce screen brightness below 30% at night",
                "Use warm tone color filter after sunset",
                "Avoid using phone in complete darkness",
                "Set auto dark mode schedule 8PM-7AM"
            ),
            2 to listOf(
                "No screen for 30 min before sleep",
                "Use grayscale mode after 9 PM",
                "Switch to audio-only entertainment at night",
                "Keep phone outside bedroom overnight",
                "Measure and log nighttime screen hours"
            )
        ),
        "Prolonged & Close Viewing" to mapOf(
            1 to listOf(
                "Follow 20-20-20 rule every 20 min",
                "Blink consciously every 5 min while reading",
                "Take a 2-min micro-break every hour",
                "Adjust font size for comfortable reading",
                "Hold screen at least 40cm from eyes"
            ),
            2 to listOf(
                "Complete a 5-min eye relaxation exercise",
                "Try a full 30-min screen-free break",
                "Read a physical book instead of screen for 30 min",
                "Use text-to-speech for long articles",
                "Track and limit continuous reading to 45 min blocks"
            )
        ),
        "Self-reported Discomfort" to mapOf(
            1 to listOf(
                "Practice conscious blinking for 1 minute",
                "Close eyes and rest for 2 minutes",
                "Use warm compress on eyes for 3 minutes",
                "Adjust screen position to reduce glare",
                "Take a 5-minute screen-free break"
            ),
            2 to listOf(
                "Complete a full eye-relaxation routine (5 min)",
                "Monitor discomfort triggers throughout the day",
                "Do near-far focus shift exercise (3 min)",
                "Document any screen-related discomfort today",
                "Try a full 15-minute screen-free rest period"
            )
        ),
        "Display & Lighting Comfort" to mapOf(
            1 to listOf(
                "Match screen brightness to ambient light",
                "Clean your screen surface for clarity",
                "Adjust text size for comfortable reading",
                "Use landscape mode for wider text layout",
                "Position screen to avoid glare and reflections"
            ),
            2 to listOf(
                "Calibrate display color temperature to 6500K",
                "Use a matte screen protector to reduce glare",
                "Set up ergonomic desk lighting for screen work",
                "Switch to dark mode for all supported apps",
                "Take a photo of your setup and check for glare sources"
            )
        )
    )

    fun generate(
        riskDimensions: List<RiskDimension>,
        screenTimeMillis: Long,
        cycleNumber: Int
    ): List<PlanDay> {
        val dims = riskDimensions.ifEmpty {
            listOf(
                RiskDimension("Night-time Use", 10, 20, 25),
                RiskDimension("Prolonged & Close Viewing", 10, 20, 25),
                RiskDimension("Self-reported Discomfort", 10, 20, 25),
                RiskDimension("Display & Lighting Comfort", 10, 20, 25)
            )
        }

        val allocation = allocateDimensions(dims)
        val tasks = selectTasks(allocation, cycleNumber)

        val screenTimeHours = screenTimeMillis / 3_600_000.0
        val adjusted = microAdjust(tasks, dims, screenTimeHours)

        return assignedDays(adjusted, cycleNumber)
    }

    private fun allocateDimensions(dims: List<RiskDimension>): Map<String, Int> {
        val totalPct = dims.sumOf { it.percentage }.coerceAtLeast(1)
        val raw = dims.map { dim -> (dim.percentage.toDouble() / totalPct) * 7.0 }
        val intParts = raw.map { it.toInt() }
        val remainders = raw.mapIndexed { i, r -> r - intParts[i] }

        val allocated = intParts.toMutableList()
        var remaining = 7 - allocated.sum()

        val sortedIndices = remainders.withIndex()
            .sortedByDescending { it.value }
            .map { it.index }

        for (i in sortedIndices) {
            if (remaining <= 0) break
            if (allocated[i] < 4) {
                allocated[i]++
                remaining--
            }
        }
        while (remaining > 0) {
            val minIdx = allocated.indices.minByOrNull { allocated[it] } ?: 0
            allocated[minIdx]++
            remaining--
        }
        while (allocated.sum() > 7) {
            val maxIdx = allocated.indices.maxByOrNull { allocated[it] } ?: 0
            if (allocated[maxIdx] > 1) allocated[maxIdx]--
            else break
        }

        return dims.map { it.name }.zip(allocated).toMap()
    }

    private fun selectTasks(allocation: Map<String, Int>, cycleNumber: Int): MutableList<TaskTemplate> {
        val result = mutableListOf<TaskTemplate>()
        for ((dim, count) in allocation) {
            val basicPool = taskPool[dim]?.get(1) ?: continue
            val progressivePool = taskPool[dim]?.get(2) ?: continue

            val basicCount = if (count >= 4) 2 else minOf(count, 3).coerceAtMost(basicPool.size)
            val progressiveCount = (count - basicCount).coerceAtMost(progressivePool.size)

            for (i in 0 until basicCount) {
                val idx = (cycleNumber * 7 + i + dim.hashCode()) % basicPool.size
                result.add(TaskTemplate(dim, 1, basicPool[Math.abs(idx)]))
            }
            for (i in 0 until progressiveCount) {
                val idx = (cycleNumber * 13 + i + dim.hashCode()) % progressivePool.size
                result.add(TaskTemplate(dim, 2, progressivePool[Math.abs(idx)]))
            }
        }
        return result
    }

    private fun microAdjust(
        tasks: MutableList<TaskTemplate>,
        dims: List<RiskDimension>,
        screenTimeHours: Double
    ): List<TaskTemplate> {
        if (screenTimeHours > 6.0) {
            val highestDim = dims.maxByOrNull { it.percentage }?.name ?: return tasks
            val basicIdx = tasks.indexOfFirst { it.dimension == highestDim && it.difficulty == 1 }
            if (basicIdx >= 0) {
                val progressivePool = taskPool[highestDim]?.get(2) ?: return tasks
                val replacement = progressivePool.firstOrNull { t ->
                    tasks.none { it.description == t }
                } ?: progressivePool.first()
                tasks[basicIdx] = TaskTemplate(highestDim, 2, replacement)
            }
        } else if (screenTimeHours > 0 && screenTimeHours < 2.0) {
            val highestDim = dims.maxByOrNull { it.percentage }?.name ?: return tasks
            val progIdx = tasks.indexOfFirst { it.dimension == highestDim && it.difficulty == 2 }
            if (progIdx >= 0) {
                val basicPool = taskPool[highestDim]?.get(1) ?: return tasks
                val replacement = basicPool.firstOrNull { t ->
                    tasks.none { it.description == t }
                } ?: basicPool.first()
                tasks[progIdx] = TaskTemplate(highestDim, 1, replacement)
            }
        }
        return tasks
    }

    private fun assignedDays(templates: List<TaskTemplate>, cycleNumber: Int): List<PlanDay> {
        val basic = templates.filter { it.difficulty == 1 }.toMutableList()
        val progressive = templates.filter { it.difficulty == 2 }.toMutableList()

        val rng = java.util.Random(cycleNumber.toLong() * 31)
        basic.shuffle(rng)
        progressive.shuffle(rng)

        val result = mutableListOf<PlanDay>()

        val basicSlots = minOf(3, basic.size + progressive.size)
        for (day in 1..basicSlots) {
            val t = if (basic.isNotEmpty()) basic.removeAt(0) else progressive.removeAt(0)
            result.add(PlanDay(
                day = day,
                task = t.description,
                dimension = t.dimension,
                difficulty = t.difficulty,
                durationSeconds = if (t.difficulty == 2) 300 else 60,
                pointsReward = 15,
                completionType = "manual"
            ))
        }

        for (day in (basicSlots + 1)..7) {
            val pool = if (progressive.isNotEmpty()) progressive else basic
            val t = if (pool.isNotEmpty()) pool.removeAt(0) else basic.first()
            result.add(PlanDay(
                day = day,
                task = t.description,
                dimension = t.dimension,
                difficulty = t.difficulty,
                durationSeconds = if (t.difficulty == 2) 300 else 60,
                pointsReward = 15,
                completionType = "manual"
            ))
        }

        while (result.size > 7) result.removeAt(result.lastIndex)
        while (result.size < 7) {
            val nextDay = result.size + 1
            result.add(PlanDay(
                day = nextDay,
                task = "Practice the 20-20-20 rule today",
                dimension = "Prolonged & Close Viewing",
                difficulty = 1,
                durationSeconds = 20,
                pointsReward = 10,
                completionType = "timer"
            ))
        }

        return result.sortedBy { it.day }
    }
}

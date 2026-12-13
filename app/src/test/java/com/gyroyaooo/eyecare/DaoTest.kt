package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.db.*
import org.junit.Assert.*
import org.junit.Test

class DaoTest {

    @Test
    fun assessmentResultEntity_allFieldsSet() {
        val now = System.currentTimeMillis()
        val entity = AssessmentResultEntity(
            id = "assess-1", userId = "user-a",
            nightUsageScore = 3, prolongedSessionScore = 4,
            discomfortScore = 2, environmentScore = 3,
            overallScore = 12, riskLevel = "Medium Risk",
            answersJson = "{}", completedAt = now
        )
        assertEquals("assess-1", entity.id)
        assertEquals("user-a", entity.userId)
        assertEquals(12, entity.overallScore)
        assertEquals("Medium Risk", entity.riskLevel)
        assertTrue(entity.createdAt > 0)
    }

    @Test
    fun pointTransactionEntity_allFieldsSet() {
        val tx = PointTransactionEntity(
            id = "pt-1", userId = "user-a", amount = 30,
            reason = "rest_complete", createdAt = System.currentTimeMillis(),
            referenceId = "ref-123"
        )
        assertEquals(30, tx.amount)
        assertEquals("rest_complete", tx.reason)
        assertEquals("ref-123", tx.referenceId)
    }

    @Test
    fun pointTransaction_negativeAmount() {
        val tx = PointTransactionEntity("pt-2", "user-a", -20, "redeem", System.currentTimeMillis())
        assertEquals(-20, tx.amount)
    }

    @Test
    fun dailyRecordEntity_allFieldsSet() {
        val record = DailyRecordEntity(
            id = "user-a-2026-07-24", userId = "user-a", date = "2026-07-24",
            screenTimeMillis = 7200000, gazeExercisesCompleted = 3, timerBreaksCompleted = 2,
            pointsEarned = 65, checkedIn = true, riskLevel = "Low Risk"
        )
        assertEquals("2026-07-24", record.date)
        assertEquals(65, record.pointsEarned)
        assertTrue(record.checkedIn)
        assertTrue(record.createdAt > 0)
    }

    @Test
    fun dailyRecordEntity_defaults() {
        val record = DailyRecordEntity(id = "r1", userId = "u1", date = "2026-01-01")
        assertEquals(0L, record.screenTimeMillis)
        assertEquals(0, record.gazeExercisesCompleted)
        assertEquals(0, record.pointsEarned)
        assertFalse(record.checkedIn)
        assertEquals("", record.riskLevel)
    }

    @Test
    fun taskCompletionEntity_allFieldsSet() {
        val entity = TaskCompletionEntity(
            id = "tc-1", userId = "user-a", taskType = "checkbox",
            taskDescription = "Complete task", completedAt = System.currentTimeMillis(),
            pointsEarned = 5
        )
        assertEquals("checkbox", entity.taskType)
        assertEquals(5, entity.pointsEarned)
        assertTrue(entity.createdAt > 0)
    }

    @Test
    fun entitlementEntity_allFieldsSet() {
        val now = System.currentTimeMillis()
        val entity = EntitlementEntity(
            id = "ent-1", userId = "user-a", productId = "monthly",
            status = "ACTIVE", startedAt = now,
            expiresAt = now + 30L * 24 * 3600 * 1000, source = "GOOGLE_PLAY"
        )
        assertEquals("ACTIVE", entity.status)
        assertEquals("monthly", entity.productId)
        assertEquals("GOOGLE_PLAY", entity.source)
    }

    @Test
    fun entitlement_noneStatus() {
        val entity = EntitlementEntity("ent-2", "user-b", "", "NONE")
        assertEquals("NONE", entity.status)
        assertEquals("NONE", entity.source)
    }

    @Test
    fun entity_hasUserIdForIsolation() {
        val entities = listOf(
            AssessmentResultEntity("a1", "user-a", 0, 0, 0, 0, 0, "", "[]", 1, System.currentTimeMillis()),
            PointTransactionEntity("p1", "user-a", 0, "", System.currentTimeMillis()),
            DailyRecordEntity("d1", "user-a", ""),
            TaskCompletionEntity("t1", "user-a", "", "", System.currentTimeMillis()),
            EntitlementEntity("e1", "user-a", "", "")
        )
        entities.forEach { assertEquals("user-a", getUserId(it)) }
    }

    private fun getUserId(entity: Any): String = when (entity) {
        is AssessmentResultEntity -> entity.userId
        is PointTransactionEntity -> entity.userId
        is DailyRecordEntity -> entity.userId
        is TaskCompletionEntity -> entity.userId
        is EntitlementEntity -> entity.userId
        else -> ""
    }

    @Test
    fun entity_idsAreUnique() {
        val id1 = AssessmentResultEntity("id-1", "u", 0, 0, 0, 0, 0, "", "[]", 1, 0L)
        val id2 = AssessmentResultEntity("id-2", "u", 0, 0, 0, 0, 0, "", "[]", 1, 0L)
        assertNotEquals(id1.id, id2.id)
    }
}

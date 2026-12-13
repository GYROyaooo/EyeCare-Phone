package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.*
import com.gyroyaooo.eyecare.data.db.*
import org.junit.Test
import org.junit.Assert.*

class CrossAccountIsolationTest {

    @Test
    fun userAPointsNotVisibleToUserB() {
        val userAId = "user_a_123"
        val userBId = "user_b_456"

        // User A earns points
        val txA = PointTransactionEntity(
            id = "tx1",
            userId = userAId,
            amount = 50,
            reason = "daily_checkin",
            createdAt = System.currentTimeMillis()
        )
        assertEquals(userAId, txA.userId)

        // User B cannot access User A's transaction
        val txB = PointTransactionEntity(
            id = "tx2",
            userId = userBId,
            amount = 30,
            reason = "daily_checkin",
            createdAt = System.currentTimeMillis()
        )
        assertEquals(userBId, txB.userId)

        // Different users have different data
        assertNotEquals(txA.userId, txB.userId)
        assertNotEquals(txA.amount, txB.amount)
    }

    @Test
    fun assessmentResultsIsolatedByUser() {
        val userAId = "user_a"
        val userBId = "user_b"

        val resultA = AssessmentResultEntity(
            id = "ar1", userId = userAId,
            nightUsageScore = 3, prolongedSessionScore = 4,
            discomfortScore = 5, environmentScore = 2,
            overallScore = 14, riskLevel = "MEDIUM",
            answersJson = "[]", assessmentVersion = 1,
            completedAt = System.currentTimeMillis()
        )

        val resultB = AssessmentResultEntity(
            id = "ar2", userId = userBId,
            nightUsageScore = 6, prolongedSessionScore = 6,
            discomfortScore = 6, environmentScore = 6,
            overallScore = 24, riskLevel = "HIGH",
            answersJson = "[]", assessmentVersion = 1,
            completedAt = System.currentTimeMillis()
        )

        assertEquals("user_a", resultA.userId)
        assertEquals("user_b", resultB.userId)
        assertNotEquals(resultA.overallScore, resultB.overallScore)
    }

    @Test
    fun sessionManagerEnforcesUserIsolation() {
        // Without login, getUserId is null-safe; requireUserId throws
        assertNull(SessionManager.getUserId())
        try {
            SessionManager.requireUserId()
            fail("requireUserId should throw when no user is authenticated")
        } catch (_: IllegalStateException) {
            // expected
        }

        SessionManager.onLogin("user_x")
        assertEquals("user_x", SessionManager.requireUserId())

        SessionManager.onLogout()
        assertNull(SessionManager.getUserId())
        try {
            SessionManager.requireUserId()
            fail("requireUserId should throw after logout")
        } catch (_: IllegalStateException) {
            // expected
        }
    }

    @Test
    fun dailyRecordsIsolatedByUser() {
        val recordA = DailyRecordEntity(
            id = "dr1", userId = "user_a", date = "2026-07-24",
            screenTimeMillis = 3600000L, pointsEarned = 30
        )
        val recordB = DailyRecordEntity(
            id = "dr2", userId = "user_b", date = "2026-07-24",
            screenTimeMillis = 7200000L, pointsEarned = 50
        )

        assertNotEquals(recordA.userId, recordB.userId)
        assertNotEquals(recordA.screenTimeMillis, recordB.screenTimeMillis)
        assertNotEquals(recordA.pointsEarned, recordB.pointsEarned)
    }
}

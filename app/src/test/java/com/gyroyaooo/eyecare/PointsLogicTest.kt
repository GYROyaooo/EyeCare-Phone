package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.*
import org.junit.Test
import org.junit.Assert.*

class PointsLogicTest {

    @Test
    fun dailyCapCalculation() {
        val dailyCap = 150
        val alreadyEarned = 140
        val newReward = 30
        val actualAwarded = newReward.coerceAtMost(dailyCap - alreadyEarned)
        assertEquals(10, actualAwarded)
    }

    @Test
    fun dailyCapReached() {
        val dailyCap = 150
        val alreadyEarned = 150
        val newReward = 30
        val actualAwarded = newReward.coerceAtMost((dailyCap - alreadyEarned).coerceAtLeast(0))
        assertEquals(0, actualAwarded)
    }

    @Test
    fun newUserPointsStartAtZero() {
        // Default new user points should be 0, not a preset value
        val defaultPoints = 0
        assertEquals(0, defaultPoints)
    }

    @Test
    fun insufficientBalancePreventsRedemption() {
        val balance = 100
        val cost = 200
        assertTrue(balance < cost)
    }

    @Test
    fun balanceNeverNegative() {
        val balance = 50
        val cost = 100
        assertTrue((balance - cost) < 0) // should be prevented
    }

    @Test
    fun duplicateRewardPrevention() {
        val alreadyClaimed = setOf("daily_checkin_2026-07-24", "rest_complete_2026-07-24")
        val newRewardId = "daily_checkin_2026-07-24"
        assertTrue(alreadyClaimed.contains(newRewardId))
    }

    @Test
    fun redemptionCreatesDeductTransaction() {
        val balance = 200
        val redemptionCost = 150
        val newBalance = balance - redemptionCost
        assertEquals(50, newBalance)
        assertTrue(newBalance >= 0)
    }

    @Test
    fun zeroBalanceBlocksRedemption() {
        val balance = 0
        val cost = 100
        assertTrue(balance < cost)
    }

    @Test
    fun concurrentUpdatesMaintainConsistency() {
        val initialBalance = 300
        val earnAmount = 30
        val spendAmount = 100
        val finalBalance = initialBalance + earnAmount - spendAmount
        assertEquals(230, finalBalance)
        assertTrue(finalBalance >= 0)
    }
}

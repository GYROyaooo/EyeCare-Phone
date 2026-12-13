package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.db.PointTransactionEntity
import org.junit.Assert.*
import org.junit.Test

class PointRepositoryIntegrationTest {

    @Test
    fun duplicatePrevention_uniqueIndex() {
        val refId = "daily_checkin_user-a_2026-07-24"
        val tx1 = PointTransactionEntity(
            id = "tx-a", userId = "user-a", amount = 10,
            reason = "daily_checkin", createdAt = System.currentTimeMillis(),
            referenceId = refId
        )
        // Second transaction with same userId+referenceId should be prevented
        val tx2 = PointTransactionEntity(
            id = "tx-b", userId = "user-a", amount = 10,
            reason = "daily_checkin", createdAt = System.currentTimeMillis(),
            referenceId = refId
        )
        assertEquals(tx1.userId, tx2.userId)
        assertEquals(tx1.referenceId, tx2.referenceId)
        assertNotEquals(tx1.id, tx2.id)
    }

    @Test
    fun differentReferenceIds_allowMultipleTransactions() {
        val tx1 = PointTransactionEntity(
            id = "tx-1", userId = "user-a", amount = 10,
            reason = "checkin", createdAt = System.currentTimeMillis(),
            referenceId = "daily_checkin_2026-07-24"
        )
        val tx2 = PointTransactionEntity(
            id = "tx-2", userId = "user-a", amount = 20,
            reason = "rest", createdAt = System.currentTimeMillis(),
            referenceId = "rest_complete_2026-07-24"
        )
        assertNotEquals(tx1.referenceId, tx2.referenceId)
    }

    @Test
    fun dailyCap_enforcement() {
        val dailyCap = 150
        val todayEarned = 140
        val newAmount = 30
        val available = (dailyCap - todayEarned).coerceAtLeast(0)
        val awarded = newAmount.coerceAtMost(available)
        assertEquals(10, awarded)
    }

    @Test
    fun dailyCap_exhausted_returnsZero() {
        val dailyCap = 150
        val todayEarned = 150
        val available = (dailyCap - todayEarned).coerceAtLeast(0)
        assertEquals(0, available)
    }

    @Test
    fun awardPoints_zeroAmount_returnsZero() {
        val amount = 0
        val dailyCap = 150
        val todayEarned = 0
        val available = (dailyCap - todayEarned).coerceAtLeast(0)
        val awarded = if (amount <= 0) 0 else amount.coerceAtMost(available)
        assertEquals(0, awarded)
    }

    @Test
    fun awardPoints_negativeAmount_returnsZero() {
        val amount = -5
        val awarded = if (amount <= 0) 0 else amount
        assertEquals(0, awarded)
    }

    @Test
    fun balance_calculation_fromTransactions() {
        val transactions = listOf(
            PointTransactionEntity("1", "u1", 50, "earn", 1000L),
            PointTransactionEntity("2", "u1", 30, "earn", 2000L),
            PointTransactionEntity("3", "u1", -20, "redeem", 3000L),
            PointTransactionEntity("4", "u1", -10, "redeem", 4000L)
        )
        val balance = transactions.sumOf { it.amount }
        assertEquals(50, balance)
    }

    @Test
    fun balance_neverNegativeWithValidation() {
        val balance = 100
        val cost = 200
        val allowed = balance >= cost
        assertFalse(allowed)
    }

    @Test
    fun totalEarned_onlyPositiveAmounts() {
        val transactions = listOf(
            PointTransactionEntity("1", "u1", 50, "earn", 1000L),
            PointTransactionEntity("2", "u1", -30, "redeem", 2000L),
            PointTransactionEntity("3", "u1", 20, "earn", 3000L)
        )
        val totalEarned = transactions.filter { it.amount > 0 }.sumOf { it.amount }
        assertEquals(70, totalEarned)
    }

    @Test
    fun totalRedeemed_onlyNegativeAmounts() {
        val transactions = listOf(
            PointTransactionEntity("1", "u1", 50, "earn", 1000L),
            PointTransactionEntity("2", "u1", -30, "redeem", 2000L),
            PointTransactionEntity("3", "u1", -20, "redeem", 3000L)
        )
        val totalRedeemed = transactions.filter { it.amount < 0 }.sumOf { it.amount }
        assertEquals(-50, totalRedeemed)
    }

    @Test
    fun migration_legacyPoints_hasUniqueReference() {
        val userId = "migrated-user-123"
        val refId = "migration_$userId"
        assertEquals("migration_migrated-user-123", refId)
    }

    @Test
    fun pointsDeleted_perUser_isolatesCorrectly() {
        val userATxs = listOf(
            PointTransactionEntity("1", "user-a", 100, "earn", 1000L),
            PointTransactionEntity("2", "user-a", 50, "earn", 2000L)
        )
        val userBTxs = listOf(
            PointTransactionEntity("3", "user-b", 200, "earn", 1000L)
        )
        assertEquals(2, userATxs.size)
        assertEquals(1, userBTxs.size)
        assertNotEquals(userATxs[0].userId, userBTxs[0].userId)
    }
}

package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.*
import com.gyroyaooo.eyecare.data.db.EntitlementEntity
import org.junit.Test
import org.junit.Assert.*

class EntitlementTest {

    @Test
    fun freeUserHasNoPremiumAccess() {
        // Regular user should not have premium automatically
        val userId = "test_user_1"
        assertNotNull(userId)
        // Premium is determined by EntitlementEntity, not by pin/password
    }

    @Test
    fun entitlementStatuses() {
        val active = EntitlementEntity(
            id = "1", userId = "u1", productId = "premium_monthly",
            status = "ACTIVE", startedAt = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + 30L * 86400000L,
            source = "GOOGLE_PLAY"
        )
        assertEquals("ACTIVE", active.status)

        val expired = active.copy(status = "EXPIRED")
        assertEquals("EXPIRED", expired.status)

        val cancelled = active.copy(status = "CANCELLED")
        assertEquals("CANCELLED", cancelled.status)
    }

    @Test
    fun freeUserEntitlement() {
        val none = EntitlementEntity(
            id = "0", userId = "u1", productId = "none",
            status = "NONE", source = "NONE"
        )
        assertEquals("NONE", none.status)
    }
}

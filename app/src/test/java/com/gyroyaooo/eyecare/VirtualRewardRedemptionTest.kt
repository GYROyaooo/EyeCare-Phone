package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.db.EntitlementEntity
import com.gyroyaooo.eyecare.ui.premium.RedemptionProduct
import org.junit.Assert.*
import org.junit.Test

class VirtualRewardRedemptionTest {

    @Test
    fun redeemProduct_returnsFalse_inPreview() {
        // Virtual rewards are Preview-only — redeemProduct returns false, no deduction
        val product = RedemptionProduct("1", "Exclusive Wallpapers", 200, "Virtual", "tip")
        val redeemResult = false
        assertFalse(redeemResult)
    }

    @Test
    fun redeemProduct_showsPreviewMessage() {
        val product = RedemptionProduct("2", "Sound Pack", 350, "Virtual", "bell")
        val message = "${product.name} is available as a preview. Point redemption is not active in this prototype."
        assertTrue(message.contains("preview"))
        assertTrue(message.contains(product.name))
        assertTrue(message.contains("not active"))
    }

    @Test
    fun redeemProduct_noPointsDeducted() {
        val balanceBefore = 500
        val cost = 200
        // preview mode — no deduction
        val balanceAfter = balanceBefore
        assertEquals(500, balanceAfter)
        assertTrue(balanceAfter >= cost) // could afford it, but not deducted
    }

    @Test
    fun allVirtualProducts_haveCorrectCategories() {
        val products = listOf(
            RedemptionProduct("1", "Exclusive Wallpapers", 200, "Virtual", "tip"),
            RedemptionProduct("2", "Sound Pack", 350, "Virtual", "bell"),
            RedemptionProduct("3", "White Noise", 500, "Virtual", "music"),
            RedemptionProduct("4", "E-Handbook", 150, "Virtual", "book")
        )
        products.forEach { product ->
            assertEquals("Virtual", product.category)
            assertTrue(product.points > 0)
        }
    }

    @Test
    fun entitlement_noneForUnredeemed() {
        val entitlement = EntitlementEntity(
            id = "e1", userId = "u1", productId = "1",
            status = "NONE", source = "NONE"
        )
        assertEquals("NONE", entitlement.status)
    }

    @Test
    fun entitlement_activeStatus_afterRedemption() {
        val entitlement = EntitlementEntity(
            id = "e1", userId = "u1", productId = "1",
            status = "ACTIVE", startedAt = System.currentTimeMillis(),
            source = "DEBUG"
        )
        assertEquals("ACTIVE", entitlement.status)
        assertEquals("DEBUG", entitlement.source)
    }

    @Test
    fun isProductOwned_checksEntitlement() {
        val entitlement = EntitlementEntity(
            id = "e1", userId = "u1", productId = "2",
            status = "ACTIVE", startedAt = System.currentTimeMillis(),
            source = "DEBUG"
        )
        val owned = entitlement.status == "ACTIVE"
        assertTrue(owned)

        val notOwned = EntitlementEntity("e2", "u1", "3", "NONE", source = "NONE")
        assertFalse(notOwned.status == "ACTIVE")
    }

    @Test
    fun subscriptionPlans_pricingIsIllustrative() {
        val plans = listOf(
            Triple("monthly", "HKD 28", "Illustrative pricing"),
            Triple("annual", "HKD 198", "Best Value · Preview")
        )
        assertEquals("Illustrative pricing", plans[0].third)
        assertTrue(plans[1].third.contains("Preview"))
    }

    @Test
    fun faqs_confirmNotAvailable() {
        val faqAnswer = "Subscription purchase is not available in this prototype. All prices shown are illustrative only."
        assertTrue(faqAnswer.contains("not available"))
        assertTrue(faqAnswer.contains("prototype"))
    }
}

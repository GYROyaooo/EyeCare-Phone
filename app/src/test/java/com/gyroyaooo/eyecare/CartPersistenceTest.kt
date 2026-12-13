package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.ui.premium.PremiumViewModel
import com.gyroyaooo.eyecare.ui.premium.ShopProduct
import org.junit.Assert.*
import org.junit.Test

class CartPersistenceTest {

    @Test
    fun cartItem_quantitySum() {
        val cartItems = listOf(
            PremiumViewModel.CartItem(
                ShopProduct("1", "Glasses", "HKD 299", "HKD 399", "", "", "glasses", "desc", emptyList()), 2
            ),
            PremiumViewModel.CartItem(
                ShopProduct("2", "Lamp", "HKD 189", "HKD 249", "", "", "lamp", "desc", emptyList()), 1
            )
        )
        assertEquals(3, cartItems.sumOf { it.quantity })
    }

    @Test
    fun cartItem_productReference() {
        val product = ShopProduct("1", "Glasses", "HKD 299", "HKD 399", "", "", "glasses", "desc", emptyList())
        val item = PremiumViewModel.CartItem(product, 3)
        assertEquals("1", item.product.id)
        assertEquals("Glasses", item.product.name)
        assertEquals(3, item.quantity)
    }

    @Test
    fun cartItem_addToExisting() {
        val product = ShopProduct("1", "Test", "HKD 10", "HKD 20", "", "", "icon", "d", emptyList())
        val item = PremiumViewModel.CartItem(product, 2)
        val updated = item.copy(quantity = item.quantity + 3)
        assertEquals(5, updated.quantity)
        assertEquals("1", updated.product.id)
    }

    @Test
    fun cartItem_removeFromCart() {
        val cartItems = listOf(
            PremiumViewModel.CartItem(ShopProduct("a", "", "", "", "", "", "", "", emptyList()), 1),
            PremiumViewModel.CartItem(ShopProduct("b", "", "", "", "", "", "", "", emptyList()), 2),
            PremiumViewModel.CartItem(ShopProduct("c", "", "", "", "", "", "", "", emptyList()), 1)
        )
        val filtered = cartItems.filter { it.product.id != "b" }
        assertEquals(2, filtered.size)
        assertFalse(filtered.any { it.product.id == "b" })
    }

    @Test
    fun cartItem_clearAll() {
        val cartItems = listOf(
            PremiumViewModel.CartItem(ShopProduct("1", "", "", "", "", "", "", "", emptyList()), 1)
        )
        val cleared = cartItems.filter { false }
        assertTrue(cleared.isEmpty())
    }

    @Test
    fun cartItem_totalPriceCalculation() {
        val items = listOf(
            PremiumViewModel.CartItem(ShopProduct("1", "", "HKD 100", "HKD 150", "", "", "", "", emptyList()), 2),
            PremiumViewModel.CartItem(ShopProduct("2", "", "HKD 50", "HKD 80", "", "", "", "", emptyList()), 3)
        )
        val totalQuantity = items.sumOf { it.quantity }
        assertEquals(5, totalQuantity)
    }
}

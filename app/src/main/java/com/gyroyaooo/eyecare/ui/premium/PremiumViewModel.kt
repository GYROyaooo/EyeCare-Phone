package com.gyroyaooo.eyecare.ui.premium

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gyroyaooo.eyecare.data.EyeCareDataStore
import com.gyroyaooo.eyecare.data.EyeCareRepository
import com.gyroyaooo.eyecare.data.RedemptionResult
import com.gyroyaooo.eyecare.data.SessionManager
import com.gyroyaooo.eyecare.data.UserSessionCleanupService
import com.gyroyaooo.eyecare.data.UserManager
import com.gyroyaooo.eyecare.data.db.EntitlementEntity
import com.gyroyaooo.eyecare.ui.i18n.AppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UserInfo(
    val name: String,
    val membershipType: String,
    val isPremium: Boolean,
    val joinDate: String = ""
)

data class RedemptionProduct(
    val id: String,
    val name: String,
    val points: Int,
    val category: String,
    val imageLabel: String
)

data class RedemptionProductDetail(
    val description: String,
    val howToUse: String = "",
    val specifications: List<Pair<String, String>> = emptyList()
)

data class SubscriptionPlan(
    val id: String,
    val name: String,
    val price: String,
    val originalPrice: String,
    val period: String,
    val benefits: List<String>,
    val badge: String,
    val isRecommended: Boolean
)

data class ShopProduct(
    val id: String,
    val name: String,
    val price: String,
    val originalPrice: String,
    val rating: String,
    val sales: String,
    val imageLabel: String,
    val description: String,
    val specifications: List<Pair<String, String>>
)

data class PremiumBenefit(
    val icon: String,
    val label: String,
    val description: String = ""
)

data class PremiumFaq(
    val question: String,
    val answer: String
)

enum class PremiumPage {
    MEMBER_HOME, REDEMPTION, REDEMPTION_DETAIL, SUBSCRIPTION, SHOP_HOME, PRODUCT_DETAIL, CART
}

sealed class RedeemMessage {
    data object EnterCode : RedeemMessage()
    data object InvalidFormat : RedeemMessage()
    data object CantUseOwn : RedeemMessage()
    data object AlreadyRedeemed : RedeemMessage()
    data object CodeNotFound : RedeemMessage()
    data object CodeAccepted : RedeemMessage()
    data class ProductRedeemed(val name: String) : RedeemMessage()
    data class PreviewUnavailable(val name: String) : RedeemMessage()
    data object AlreadyOwn : RedeemMessage()
    data object NotEnoughPoints : RedeemMessage()
    data object RedemptionFailed : RedeemMessage()

    fun toMessage(strings: AppStrings): String = when (this) {
        EnterCode -> strings.premiumEnterCode
        InvalidFormat -> strings.premiumInvalidCode
        CantUseOwn -> strings.premiumCantUseOwn
        AlreadyRedeemed -> strings.premiumAlreadyRedeemed
        CodeNotFound -> strings.premiumCodeNotFound
        CodeAccepted -> strings.premiumCodeAccepted
        is ProductRedeemed -> strings.premiumProductRedeemed.replace("{0}", name)
        is PreviewUnavailable -> strings.premiumPreviewUnavailable.replace("{0}", name)
        AlreadyOwn -> strings.premiumAlreadyOwn
        NotEnoughPoints -> strings.premiumNotEnoughPoints
        RedemptionFailed -> strings.premiumRedemptionFailed
    }
}

class PremiumViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = EyeCareRepository(application)

    private val _userInfo = MutableStateFlow(loadUserInfo())
    val userInfo: StateFlow<UserInfo> = _userInfo.asStateFlow()

    private fun loadUserInfo(): UserInfo {
        val user = UserManager.currentUser.value
        return if (user != null) {
            UserInfo(
                name = user.name,
                membershipType = "Standard Member",
                isPremium = false,
                joinDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(user.createdAt))
            )
        } else {
            UserInfo("My Account", "Standard Member", false, "")
        }
    }

    fun logout() {
        val context = getApplication<Application>().applicationContext
        val uid = SessionManager.getUserId() ?: UserManager.getCurrentUserId()
        if (uid != null) {
            viewModelScope.launch {
                UserSessionCleanupService(context).logoutAndCleanupSession(uid)
            }
        } else {
            UserManager.clearCurrentUser()
            SessionManager.onLogout()
        }
    }

    private val _invitationCode = MutableStateFlow(UserManager.getCurrentInviteCode())
    val invitationCode: StateFlow<String> = _invitationCode.asStateFlow()

    private val _hasRedeemed = MutableStateFlow(false)
    val hasRedeemed: StateFlow<Boolean> = _hasRedeemed.asStateFlow()

    private val _pointsBalance = MutableStateFlow(0)
    val pointsBalance: StateFlow<Int> = _pointsBalance.asStateFlow()

    init {
        EyeCareDataStore.initializeForUser(getApplication(), SessionManager.requireUserId())
        _hasRedeemed.value = EyeCareDataStore.isInvitationRedeemed()
        viewModelScope.launch {
            _pointsBalance.value = repository.getPointsBalance()
        }
        viewModelScope.launch {
            val entitlements = repository.getActiveEntitlements()
            _ownedProductIds.value = entitlements.map { it.productId }.toSet()
            ownedProductIdsLoaded = true
        }
        loadCart()
    }

    fun refreshPoints() {
        viewModelScope.launch {
            _pointsBalance.value = repository.getPointsBalance()
        }
    }

    private val _redeemInput = MutableStateFlow("")
    val redeemInput: StateFlow<String> = _redeemInput.asStateFlow()

    private val _redeemMessage = MutableStateFlow<RedeemMessage?>(null)
    val redeemMessage: StateFlow<RedeemMessage?> = _redeemMessage.asStateFlow()

    private val _redeemSuccess = MutableStateFlow(false)
    val redeemSuccess: StateFlow<Boolean> = _redeemSuccess.asStateFlow()

    fun setRedeemInput(value: String) {
        _redeemInput.value = value.uppercase().take(8)
        _redeemMessage.value = null
    }

    fun redeemCode() {
        val code = _redeemInput.value.trim()
        if (code.isBlank()) {
            _redeemMessage.value = RedeemMessage.EnterCode
            return
        }
        if (code.length < 6) {
            _redeemMessage.value = RedeemMessage.InvalidFormat
            return
        }
        val myCode = UserManager.getCurrentInviteCode()
        if (code.equals(myCode, ignoreCase = true)) {
            _redeemMessage.value = RedeemMessage.CantUseOwn
            return
        }
        if (_hasRedeemed.value || EyeCareDataStore.isInvitationRedeemed()) {
            _hasRedeemed.value = true
            _redeemMessage.value = RedeemMessage.AlreadyRedeemed
            return
        }
        val referrer = UserManager.findUserByInviteCode(code)
        if (referrer == null) {
            _redeemMessage.value = RedeemMessage.CodeNotFound
            return
        }

        _hasRedeemed.value = true
        _redeemSuccess.value = true
        EyeCareDataStore.setInvitationRedeemed()
        _redeemMessage.value = RedeemMessage.CodeAccepted
        _redeemInput.value = ""
    }

    fun dismissRedeemMessage() {
        _redeemMessage.value = null
    }

    // ==================== Cart ====================

    data class CartItem(val product: ShopProduct, val quantity: Int)

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showSearch = MutableStateFlow(false)
    val showSearch: StateFlow<Boolean> = _showSearch.asStateFlow()

    private val _isGridLayout = MutableStateFlow(false)
    val isGridLayout: StateFlow<Boolean> = _isGridLayout.asStateFlow()

    fun addToCart(product: ShopProduct, quantity: Int) {
        val current = _cartItems.value.toMutableList()
        val existingIndex = current.indexOfFirst { it.product.id == product.id }
        if (existingIndex >= 0) {
            current[existingIndex] = current[existingIndex].copy(quantity = current[existingIndex].quantity + quantity)
        } else {
            current.add(CartItem(product, quantity))
        }
        _cartItems.value = current
        saveCart()
        updateCartCount()
    }

    fun removeFromCart(productId: String) {
        _cartItems.value = _cartItems.value.filter { it.product.id != productId }
        saveCart()
        updateCartCount()
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        saveCart()
        updateCartCount()
    }

    private fun saveCart() {
        val jsonArray = org.json.JSONArray()
        for (item in _cartItems.value) {
            val obj = org.json.JSONObject()
            obj.put("productId", item.product.id)
            obj.put("quantity", item.quantity)
            jsonArray.put(obj)
        }
        EyeCareDataStore.setCartJson(jsonArray.toString())
    }

    private fun loadCart() {
        val json = EyeCareDataStore.getCartJson()
        if (json.isBlank()) return
        try {
            val jsonArray = org.json.JSONArray(json)
            val items = mutableListOf<CartItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val productId = obj.getString("productId")
                val quantity = obj.getInt("quantity")
                val product = _shopProducts.value.find { it.id == productId }
                if (product != null) {
                    items.add(CartItem(product, quantity))
                }
            }
            _cartItems.value = items
            updateCartCount()
        } catch (e: Exception) {
            Log.e("PremiumViewModel", "Failed to load cart JSON", e)
        }
    }

    fun toggleLayout() { _isGridLayout.value = !_isGridLayout.value }
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun toggleSearch() {
        _showSearch.value = !_showSearch.value
        if (!_showSearch.value) _searchQuery.value = ""
    }

    fun getFilteredShopProducts(): List<ShopProduct> {
        val query = _searchQuery.value.trim().lowercase()
        return if (query.isEmpty()) _shopProducts.value
        else _shopProducts.value.filter { it.name.lowercase().contains(query) }
    }

    private val _showCopiedToast = MutableStateFlow(false)
    val showCopiedToast: StateFlow<Boolean> = _showCopiedToast.asStateFlow()

    fun copyInvitationCode(context: Context) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("invitation", _invitationCode.value))
    }

    fun onCopied() {
        _showCopiedToast.value = true
        viewModelScope.launch {
            delay(2000)
            _showCopiedToast.value = false
        }
    }

    private val _redemptionProducts = MutableStateFlow(
        listOf(
            RedemptionProduct("1", "Exclusive Eye Care Wallpapers", 200, "Virtual", "tip"),
            RedemptionProduct("2", "Custom Reminder Sound Pack", 350, "Virtual", "bell"),
            RedemptionProduct("3", "7-Day White Noise Collection", 500, "Virtual", "music"),
            RedemptionProduct("4", "Eye Care E-Handbook", 150, "Virtual", "book")
        )
    )
    val redemptionProducts: StateFlow<List<RedemptionProduct>> = _redemptionProducts.asStateFlow()

    private val _selectedRedemptionCategory = MutableStateFlow("All")
    val selectedRedemptionCategory: StateFlow<String> = _selectedRedemptionCategory.asStateFlow()

    fun getFilteredProducts(): List<RedemptionProduct> {
        val cat = _selectedRedemptionCategory.value
        return if (cat == "All") _redemptionProducts.value
        else _redemptionProducts.value.filter { it.category == cat }
    }

    fun selectRedemptionCategory(category: String) { _selectedRedemptionCategory.value = category }

    private val _selectedRedemptionProduct = MutableStateFlow<RedemptionProduct?>(null)
    val selectedRedemptionProduct: StateFlow<RedemptionProduct?> = _selectedRedemptionProduct.asStateFlow()

    fun selectRedemptionProduct(product: RedemptionProduct) {
        _selectedRedemptionProduct.value = product
    }

    fun getRedemptionProductDetail(productId: String): RedemptionProductDetail? = when (productId) {
        "1" -> RedemptionProductDetail("A curated collection of eye-care-themed wallpapers designed to reduce visual strain.", "Download and apply from the settings menu.")
        "2" -> RedemptionProductDetail("Custom reminder sound pack with gentle chimes and nature sounds.", "Select your preferred sound from Settings > Sound Picker after redemption.")
        "3" -> RedemptionProductDetail("A collection of white noise tracks to help you focus and relax.", "Access via the Plan screen after redemption. Plays in the background during break sessions.")
        "4" -> RedemptionProductDetail("A comprehensive e-handbook covering eye care tips, exercises, and best practices.", "Read directly in the app. Available offline after first download.")
        else -> null
    }

    private val _redeemProductSuccess = MutableStateFlow(false)
    val redeemProductSuccess: StateFlow<Boolean> = _redeemProductSuccess.asStateFlow()

    private val _ownedProductIds = MutableStateFlow<Set<String>>(emptySet())
    private var ownedProductIdsLoaded = false

    fun redeemProduct(product: RedemptionProduct) {
        viewModelScope.launch {
            val result = repository.redeemReward(product.id, product.points, previewOnly = false)
            when (result) {
                RedemptionResult.PreviewUnavailable -> {
                    _redeemMessage.value = RedeemMessage.PreviewUnavailable(product.name)
                }
                is RedemptionResult.Success -> {
                    _pointsBalance.value = repository.getPointsBalance()
                    _redeemMessage.value = RedeemMessage.ProductRedeemed(product.name)
                    _redeemProductSuccess.value = true
                    _ownedProductIds.value = _ownedProductIds.value + product.id
                }
                RedemptionResult.AlreadyOwned -> {
                    _redeemMessage.value = RedeemMessage.AlreadyOwn
                }
                RedemptionResult.InsufficientBalance -> {
                    _redeemMessage.value = RedeemMessage.NotEnoughPoints
                }
                is RedemptionResult.Failure -> {
                    _redeemMessage.value = RedeemMessage.RedemptionFailed
                }
            }
        }
    }

    fun clearRedeemProductSuccess() {
        _redeemProductSuccess.value = false
    }

    fun isProductOwned(productId: String): Boolean {
        return productId in _ownedProductIds.value
    }

    private val _showRedeemConfirm = MutableStateFlow(false)
    val showRedeemConfirm: StateFlow<Boolean> = _showRedeemConfirm.asStateFlow()

    fun showRedeemConfirmation() { _showRedeemConfirm.value = true }
    fun dismissRedeemConfirmation() { _showRedeemConfirm.value = false }

    private val _subscriptionPlans = MutableStateFlow(
        listOf(
            SubscriptionPlan("monthly", "Monthly Plan", "HKD 28", "HKD 38", "month",
                listOf("14-Day Custom Plan", "Monthly Deep Report", "Advanced Reminders"),
                "Illustrative pricing", false),
            SubscriptionPlan("annual", "Annual Plan", "HKD 198", "HKD 336", "year",
                listOf("14-Day Custom Plan", "Monthly Deep Report", "Advanced Reminders", "Report Export", "Custom Themes"),
                "Best Value · Preview", true)
        )
    )
    val subscriptionPlans: StateFlow<List<SubscriptionPlan>> = _subscriptionPlans.asStateFlow()

    private val _benefits = MutableStateFlow(
        listOf(
            PremiumBenefit("chart", "Monthly Deep Report", "Detailed charts and trend analysis in your monthly report"),
            PremiumBenefit("bell", "Custom Reminders", "Personalized reminder schedule based on your routine"),
            PremiumBenefit("badge_star", "Advanced Plan", "Adaptive 14-day habit plan based on assessment"),
            PremiumBenefit("tip", "Exclusive Themes", "Unlock premium color schemes and visual themes")
        )
    )
    val benefits: StateFlow<List<PremiumBenefit>> = _benefits.asStateFlow()

    private val _faqs = MutableStateFlow(
        listOf(
            PremiumFaq("What is Premium?", "Premium is a proposed plan that would unlock advanced features including custom plans, deep reports, and exclusive themes."),
            PremiumFaq("Is Premium available now?", "No. Subscription purchase is not available in this prototype. All prices shown are illustrative only."),
            PremiumFaq("What would Premium include?", "A proposed 14-day custom plan, monthly deep reports, advanced reminders, report export, and custom themes."),
            PremiumFaq("How would billing work?", "To be finalised before launch. Purchase functionality is not available in this prototype version.")
        )
    )
    val faqs: StateFlow<List<PremiumFaq>> = _faqs.asStateFlow()

    private val _shopProducts = MutableStateFlow(
        listOf(
            ShopProduct("1", "Premium Blue Light Glasses", "HKD 299", "HKD 399", "", "",
                "glasses", "High-quality blue light filtering glasses. Titanium alloy frame, only 23g.",
                listOf("Material" to "Titanium Alloy", "Lens" to "Blue Light Filter")),
            ShopProduct("2", "Portable Eye Care Lamp", "HKD 189", "HKD 249", "", "",
                "desk_lamp", "Adjustable LED desk lamp with eye-care mode.",
                listOf("Brightness" to "5 Levels", "Power" to "USB-C")),
            ShopProduct("3", "Cooling Eye Mask", "HKD 89", "HKD 129", "", "",
                "spa", "Medical-grade gel cooling eye mask, reusable.",
                listOf("Material" to "Medical Grade Gel", "Weight" to "180g"))
        )
    )
    val shopProducts: StateFlow<List<ShopProduct>> = _shopProducts.asStateFlow()

    private val _selectedProduct = MutableStateFlow<ShopProduct?>(null)
    val selectedProduct: StateFlow<ShopProduct?> = _selectedProduct.asStateFlow()

    fun selectProduct(product: ShopProduct) { _selectedProduct.value = product }

    private val _showSettings = MutableStateFlow(false)
    val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

    fun openSettings() { _showSettings.value = true }
    fun closeSettings() { _showSettings.value = false }

    private val _cartCount = MutableStateFlow(0)
    val cartCount: StateFlow<Int> = _cartCount.asStateFlow()

    fun updateCartCount() { _cartCount.value = _cartItems.value.sumOf { it.quantity } }
}

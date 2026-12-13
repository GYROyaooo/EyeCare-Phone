package com.gyroyaooo.eyecare.ui.premium

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gyroyaooo.eyecare.data.SessionManager
import com.gyroyaooo.eyecare.ui.premium.components.CartContent
import com.gyroyaooo.eyecare.ui.premium.components.MemberHomeContent
import com.gyroyaooo.eyecare.ui.premium.components.ProductDetailContent
import com.gyroyaooo.eyecare.ui.premium.components.RedemptionDetailContent
import com.gyroyaooo.eyecare.ui.premium.components.RedemptionMallContent
import com.gyroyaooo.eyecare.ui.premium.components.SettingsPanel
import com.gyroyaooo.eyecare.ui.premium.components.ShopHomeContent
import com.gyroyaooo.eyecare.ui.premium.components.SubscriptionContent
import com.gyroyaooo.eyecare.ui.settings.SettingsContent
import com.gyroyaooo.eyecare.ui.settings.SettingsRoute

@Composable
fun PremiumScreen(
    onLogout: () -> Unit = {},
    viewModel: PremiumViewModel = viewModel(key = "premium-${SessionManager.getUserId()}")
) {
    var currentPage by remember { mutableStateOf(PremiumPage.MEMBER_HOME) }
    val showSettings by viewModel.showSettings.collectAsState()
    var settingsDetailRoute by remember { mutableStateOf<SettingsRoute?>(null) }
    val settingsMainScrollState = rememberScrollState()

    fun openSettingsDetail(route: SettingsRoute) {
        if (settingsDetailRoute == route) return
        settingsDetailRoute = route
        viewModel.closeSettings()
    }

    fun returnToSettingsDrawer() {
        settingsDetailRoute = null
        viewModel.openSettings()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (currentPage) {
            PremiumPage.MEMBER_HOME -> MemberHomeContent(
                viewModel = viewModel,
                onNavigate = { currentPage = it },
                onOpenSettings = viewModel::openSettings
            )
            PremiumPage.REDEMPTION -> RedemptionMallContent(
                viewModel = viewModel,
                onBack = { currentPage = PremiumPage.MEMBER_HOME },
                onProductClick = { product ->
                    viewModel.selectRedemptionProduct(product)
                    currentPage = PremiumPage.REDEMPTION_DETAIL
                }
            )
            PremiumPage.REDEMPTION_DETAIL -> RedemptionDetailContent(
                viewModel = viewModel,
                onBack = { currentPage = PremiumPage.REDEMPTION }
            )
            PremiumPage.SUBSCRIPTION -> SubscriptionContent(
                viewModel = viewModel,
                onBack = { currentPage = PremiumPage.MEMBER_HOME }
            )
            PremiumPage.SHOP_HOME -> ShopHomeContent(
                viewModel = viewModel,
                onBack = { currentPage = PremiumPage.MEMBER_HOME },
                onProductClick = { product ->
                    viewModel.selectProduct(product)
                    currentPage = PremiumPage.PRODUCT_DETAIL
                },
                onNavigateToCart = { currentPage = PremiumPage.CART }
            )
            PremiumPage.PRODUCT_DETAIL -> ProductDetailContent(
                viewModel = viewModel,
                onBack = { currentPage = PremiumPage.SHOP_HOME }
            )
            PremiumPage.CART -> CartContent(
                viewModel = viewModel,
                onBack = { currentPage = PremiumPage.SHOP_HOME }
            )
        }

        if (showSettings) {
            SettingsPanel(
                viewModel = viewModel,
                mainScrollState = settingsMainScrollState,
                onOpenDetail = ::openSettingsDetail,
                onClose = viewModel::closeSettings,
                onLogout = onLogout
            )
        }

        settingsDetailRoute?.let { route ->
            val userInfo by viewModel.userInfo.collectAsState()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                SettingsContent(
                    userInfo = userInfo,
                    route = route,
                    showClose = false,
                    mainScrollState = settingsMainScrollState,
                    onClose = ::returnToSettingsDrawer,
                    onRouteChange = { next ->
                        if (next == SettingsRoute.MAIN) returnToSettingsDrawer() else settingsDetailRoute = next
                    },
                    onManageMembership = {
                        settingsDetailRoute = null
                        currentPage = PremiumPage.SUBSCRIPTION
                    },
                    onLogout = onLogout,
                    userId = com.gyroyaooo.eyecare.data.SessionManager.getUserId() ?: ""
                )
            }
        }
    }
}

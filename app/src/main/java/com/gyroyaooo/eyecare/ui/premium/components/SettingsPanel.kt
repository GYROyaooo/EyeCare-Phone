package com.gyroyaooo.eyecare.ui.premium.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gyroyaooo.eyecare.ui.premium.PremiumViewModel
import com.gyroyaooo.eyecare.ui.settings.SettingsContent
import com.gyroyaooo.eyecare.ui.settings.SettingsRoute

@Composable
fun SettingsPanel(
    viewModel: PremiumViewModel,
    mainScrollState: ScrollState,
    onOpenDetail: (SettingsRoute) -> Unit,
    onClose: () -> Unit,
    onLogout: () -> Unit = {}
) {
    val userInfo by viewModel.userInfo.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable(onClick = onClose)
        )

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.88f)
                .align(Alignment.CenterEnd)
                .clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                .background(Color.White)
        ) {
            SettingsContent(
                userInfo = userInfo,
                onClose = onClose,
                route = SettingsRoute.MAIN,
                mainScrollState = mainScrollState,
                onRouteChange = { route ->
                    if (route != SettingsRoute.MAIN) onOpenDetail(route)
                },
                onManageMembership = onClose,
                onLogout = onLogout,
                userId = com.gyroyaooo.eyecare.data.SessionManager.getUserId() ?: ""
            )
        }
    }
}

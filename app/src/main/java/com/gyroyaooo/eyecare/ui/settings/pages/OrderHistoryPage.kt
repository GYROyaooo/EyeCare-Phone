package com.gyroyaooo.eyecare.ui.settings.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.settings.EmptySettingsState
import com.gyroyaooo.eyecare.ui.settings.SimpleListPage
import com.gyroyaooo.eyecare.ui.settings.SettingsDivider
import com.gyroyaooo.eyecare.ui.settings.SettingsPrimaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsSecondaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsAccent
import com.gyroyaooo.eyecare.ui.settings.SettingsWarning
import com.gyroyaooo.eyecare.ui.settings.SettingsDanger
import com.gyroyaooo.eyecare.ui.settings.SettingsOrder
import com.gyroyaooo.eyecare.ui.settings.settingsOrders
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.AppStrings
import com.gyroyaooo.eyecare.ui.i18n.translateOrderName
import com.gyroyaooo.eyecare.ui.i18n.translateOrderItem
import com.gyroyaooo.eyecare.ui.i18n.translateOrderStatus
import com.gyroyaooo.eyecare.ui.i18n.translatePaymentStatus

@Composable
fun OrderHistoryPage() {

    val strings = LocalStrings.current
    var selectedOrder by remember { mutableStateOf<SettingsOrder?>(null) }
    selectedOrder?.let { order ->
        AlertDialog(
            onDismissRequest = { selectedOrder = null },
            title = { Text(translateOrderName(order.name, strings), fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OrderDetailLine(strings.orderHistoryOrderId, order.id)
                    OrderDetailLine(strings.orderHistoryDate, order.date)
                    OrderDetailLine(strings.orderHistoryAmount, order.amount)
                    OrderDetailLine(strings.orderHistoryStatus, translateOrderStatus(order.status, strings))
                    OrderDetailLine(strings.orderHistoryPayment, translatePaymentStatus(order.paymentStatus, strings))
                    OrderDetailLine(strings.orderHistoryItem, translateOrderItem(order.item, strings))
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedOrder = null }) { Text(strings.done) }
            }
        )
    }

    SimpleListPage(strings.orderHistoryPreview, strings.orderHistoryDemoNote) {
        if (settingsOrders.isEmpty()) {
            EmptySettingsState(strings.orderHistoryNoOrders, strings.orderHistoryNoRealOrders)
        } else {
            settingsOrders.forEach { order ->
                OrderRecord(order = order, onClick = { selectedOrder = order })
            }
        }
    }
}

@Composable
private fun OrderRecord(order: SettingsOrder, onClick: () -> Unit) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(translateOrderName(order.name, strings), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = SettingsPrimaryText)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                "${order.id} · ${order.date}",
                fontSize = 12.sp,
                color = SettingsSecondaryText,
                lineHeight = 17.sp
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(strings.badgeDemo, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = SettingsWarning,
                modifier = Modifier.clip(SmallChipShape).background(SettingsWarning.copy(alpha = 0.10f)).padding(horizontal = 6.dp, vertical = 2.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(order.amount, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SettingsPrimaryText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                translateOrderStatus(order.status, strings),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = orderStatusColor(order.status),
                modifier = Modifier
                    .clip(SmallChipShape)
                    .background(orderStatusColor(order.status).copy(alpha = 0.10f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
    HorizontalDivider(modifier = Modifier.padding(start = 14.dp), color = SettingsDivider)
}

@Composable
private fun OrderDetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, color = SettingsSecondaryText)
        Text(value, fontSize = 13.sp, color = SettingsPrimaryText, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun orderStatusColor(status: String): Color {
    val strings = LocalStrings.current
    return when (status) {
        strings.orderStatusCompleted -> SettingsAccent
        strings.orderStatusPending -> SettingsWarning
        strings.orderStatusRefunded -> Color(0xFF607D8B)
        strings.orderStatusCancelled -> SettingsDanger.copy(alpha = 0.78f)
        else -> SettingsSecondaryText
    }
}

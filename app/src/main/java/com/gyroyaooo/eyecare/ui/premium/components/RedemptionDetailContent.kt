package com.gyroyaooo.eyecare.ui.premium.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.premium.PremiumViewModel
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.ChipShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.resolveIcon
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateProductName
import com.gyroyaooo.eyecare.ui.i18n.translateRedemptionDesc
import com.gyroyaooo.eyecare.ui.i18n.translateRedemptionHowToUse

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val Red = Color(0xFFE53935)
private val GoldAccent = Color(0xFFFFC107)
private val SurfaceGray = Color(0xFFF8F8F8)
private val TealLight = Color(0xFFE0F2F1)

@Composable
fun RedemptionDetailContent(
    viewModel: PremiumViewModel,
    onBack: () -> Unit
) {

    val strings = LocalStrings.current
    val product by viewModel.selectedRedemptionProduct.collectAsState()
    val pointsBalance by viewModel.pointsBalance.collectAsState()
    val showRedeemConfirm by viewModel.showRedeemConfirm.collectAsState()
    val redeemProductSuccess by viewModel.redeemProductSuccess.collectAsState()
    val context = LocalContext.current

    if (product == null) {
        onBack()
        return
    }

    LaunchedEffect(redeemProductSuccess) {
        if (redeemProductSuccess) {
            Toast.makeText(context, strings.redemptionRedeemedToast, Toast.LENGTH_SHORT).show()
            viewModel.clearRedeemProductSuccess()
            onBack()
        }
    }

    val detail = viewModel.getRedemptionProductDetail(product!!.id)
    val canAfford = pointsBalance >= product!!.points

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.clickable(onClick = onBack),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AppIcons.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.Gray
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.settingsBack, fontSize = 13.sp, color = Color.Gray)
            }
            Text(strings.redemptionBreadcrumb, color = Color.LightGray, fontSize = 12.sp)
            Text(translateProductName(product!!.name, strings), color = Teal, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp).clip(CardShape).background(TealLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = resolveIcon(product!!.imageLabel),
                    contentDescription = translateProductName(product!!.name, strings),
                    modifier = Modifier.size(72.dp),
                    tint = Teal
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(translateProductName(product!!.name, strings), fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier.clip(ChipShape).background(TealLight).padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(product!!.category, fontSize = 11.sp, color = Teal, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(AppIcons.Star, contentDescription = null, modifier = Modifier.size(20.dp), tint = GoldAccent)
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.redemptionPointsFmt.replace("{0}", product!!.points.toString()), fontWeight = FontWeight.Bold, fontSize = 22.sp, color = if (canAfford) Emerald else Red)
                Spacer(modifier = Modifier.width(10.dp))
                Text(strings.redemptionBalanceLabel.replace("{0}", pointsBalance.toString()), fontSize = 12.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (detail != null) {
                Text(strings.redemptionDescription, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(translateRedemptionDesc(detail.description, strings), fontSize = 13.sp, color = Color.DarkGray, lineHeight = 20.sp)

                Spacer(modifier = Modifier.height(14.dp))

                if (detail.howToUse.isNotBlank()) {
                    Text(strings.redemptionHowToUse, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(translateRedemptionHowToUse(detail.howToUse, strings), fontSize = 13.sp, color = Color.DarkGray, lineHeight = 20.sp)
                    Spacer(modifier = Modifier.height(14.dp))
                }

                if (detail.specifications.isNotEmpty()) {
                    Text(strings.redemptionSpecs, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(shape = SmallButtonShape, colors = CardDefaults.cardColors(containerColor = SurfaceGray)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            detail.specifications.forEach { spec ->
                                val key = spec.first
                                val value = spec.second
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(key, fontSize = 12.sp, color = Color.Gray)
                                    Text(value, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { viewModel.showRedeemConfirmation() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = SmallButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canAfford) Emerald else Color.LightGray,
                    disabledContainerColor = Color.LightGray
                ),
                enabled = canAfford
            ) {
                Text(
                    if (canAfford) strings.redemptionRedeemNow else strings.redemptionInsufficient,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showRedeemConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissRedeemConfirmation() },
            title = { Text(strings.redemptionConfirmTitle, fontWeight = FontWeight.SemiBold, fontSize = 17.sp) },
            text = {
                Column {
                    Text(strings.redemptionConfirmTitle.replace("{0}", translateProductName(product!!.name, strings)), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(strings.redemptionConfirmCost.replace("{0}", product!!.points.toString()), fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.redemptionConfirmBalance.replace("{0}", (pointsBalance - product!!.points).toString()), fontSize = 13.sp, color = Color.Gray)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.redeemProduct(product!!)
                    viewModel.dismissRedeemConfirmation()
                }) {
                    Text(strings.redemptionConfirm, color = Emerald, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissRedeemConfirmation() }) {
                    Text(strings.cancel, color = Color.Gray)
                }
            }
        )
    }
}

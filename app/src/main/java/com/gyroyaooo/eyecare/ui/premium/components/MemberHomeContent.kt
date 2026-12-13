package com.gyroyaooo.eyecare.ui.premium.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.premium.PremiumPage
import com.gyroyaooo.eyecare.ui.premium.PremiumViewModel
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.ChipShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val GoldAccent = Color(0xFFFFC107)

@Composable
fun MemberHomeContent(
    viewModel: PremiumViewModel,
    onNavigate: (PremiumPage) -> Unit,
    onOpenSettings: () -> Unit
) {

    val strings = LocalStrings.current
    val userInfo by viewModel.userInfo.collectAsState()
    val pointsBalance by viewModel.pointsBalance.collectAsState()
    val invitationCode by viewModel.invitationCode.collectAsState()
    val showCopied by viewModel.showCopiedToast.collectAsState()
    val redeemInput by viewModel.redeemInput.collectAsState()
    val redeemMessage by viewModel.redeemMessage.collectAsState()
    val redeemSuccess by viewModel.redeemSuccess.collectAsState()
    val hasRedeemed by viewModel.hasRedeemed.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF8FCF9),
                        Color(0xFFEDF4F0),
                        Color(0xFFE8F0EC)
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Teal, Emerald))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        userInfo.name.take(1),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        userInfo.name,
                        color = Color(0xFF1C1B1F),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (userInfo.isPremium) Icon(
                            imageVector = AppIcons.Crown,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = GoldAccent
                        )
                        Text(
                            userInfo.membershipType,
                            color = if (userInfo.isPremium) GoldAccent else Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            Icon(
                imageVector = AppIcons.Settings,
                contentDescription = strings.settingsTitle,
                modifier = Modifier
                    .size(22.dp)
                    .clickable(onClick = onOpenSettings),
                tint = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(strings.premiumPointsBalance, color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$pointsBalance", color = Color(0xFF1C1B1F), fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Text(strings.premiumPts, color = Color.Gray, fontSize = 12.sp)
                }
                Button(
                    onClick = { onNavigate(PremiumPage.SUBSCRIPTION) },
                    shape = SmallButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(strings.premiumUpgrade, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EntranceCard(AppIcons.Star, strings.premiumRedemption, Modifier.weight(1f)) { onNavigate(PremiumPage.REDEMPTION) }
            EntranceCard(AppIcons.Crown, strings.premiumPremium, Modifier.weight(1f)) { onNavigate(PremiumPage.SUBSCRIPTION) }
            EntranceCard(AppIcons.Shopping, strings.premiumProducts, Modifier.weight(1f)) { onNavigate(PremiumPage.SHOP_HOME) }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(strings.premiumInviteEarn, color = Color(0xFF1C1B1F), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(strings.premiumInviteDesc, color = Color.Gray, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.premiumCode, color = Color.Gray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(invitationCode, color = Emerald, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Button(
                        onClick = {
                            viewModel.copyInvitationCode(context)
                            viewModel.onCopied()
                        },
                        shape = ChipShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Teal),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(if (showCopied) strings.premiumCopied else strings.premiumCopy, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(strings.premiumRedeemInvite, color = Color(0xFF1C1B1F), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(strings.premiumRedeemCodeDesc, color = Color.Gray, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(14.dp))

                if (hasRedeemed) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Emerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            strings.premiumAlreadyRedeemed,
                            color = Emerald,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = redeemInput,
                            onValueChange = { viewModel.setRedeemInput(it) },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text(strings.premiumRedeemInviteHint, fontSize = 13.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Emerald,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            ),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontSize = 14.sp,
                                letterSpacing = 2.sp
                            )
                        )
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = { viewModel.redeemCode() },
                            shape = ChipShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            enabled = redeemInput.isNotBlank()
                        ) {
                            Text(strings.premiumRedeem, fontSize = 12.sp)
                        }
                    }

                    redeemMessage?.let { msg ->
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = msg.toMessage(strings),
                            color = if (redeemSuccess) Emerald else Color(0xFFEF4444),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun EntranceCard(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable(onClick = onClick),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(28.dp), tint = GoldAccent)
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, color = Color.DarkGray, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}

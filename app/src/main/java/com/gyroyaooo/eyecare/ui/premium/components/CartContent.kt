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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.gyroyaooo.eyecare.ui.theme.Emerald
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.resolveIcon
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateProductName

private val Teal = Color(0xFF009688)
private val SurfaceGray = Color(0xFFF8F8F8)

@Composable
fun CartContent(
    viewModel: PremiumViewModel,
    onBack: () -> Unit
) {

    val strings = LocalStrings.current
    val cartItems by viewModel.cartItems.collectAsState()
    val context = LocalContext.current

    val isEmpty = cartItems.isEmpty()
    val totalPrice = cartItems.sumOf { parsePrice(it.product.price) * it.quantity }

    if (isEmpty) {
        Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AppIcons.ArrowBack,
                    contentDescription = strings.settingsBack,
                    modifier = Modifier.size(20.dp).clickable(onClick = onBack),
                    tint = Color.Gray
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.cartTitle, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1C1B1F))
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(AppIcons.Shopping, contentDescription = null, modifier = Modifier.size(56.dp), tint = Color.LightGray)
                Spacer(modifier = Modifier.height(12.dp))
                Text(strings.cartEmpty, fontSize = 15.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(strings.cartEmptyDesc, fontSize = 12.sp, color = Color.LightGray)
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AppIcons.ArrowBack,
                    contentDescription = strings.settingsBack,
                    modifier = Modifier.size(20.dp).clickable(onClick = onBack),
                    tint = Color.Gray
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.cartTitle, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1C1B1F))
            }
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
            ) {
                cartItems.forEach { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp),
                        shape = IconContainerShape,
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(56.dp).clip(SmallButtonShape).background(SurfaceGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = resolveIcon(item.product.imageLabel),
                                    contentDescription = translateProductName(item.product.name, strings),
                                    modifier = Modifier.size(24.dp),
                                    tint = Teal
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    translateProductName(item.product.name, strings),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(item.product.price, fontSize = 12.sp, color = Teal, fontWeight = FontWeight.Medium)
                            }
                            Text("x${item.quantity}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = strings.cartRemoveCD.replace("{0}", translateProductName(item.product.name, strings)),
                                modifier = Modifier.size(20.dp).clickable { viewModel.removeFromCart(item.product.id) },
                                tint = Color(0xFFBDBDBD)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFEEEEEE))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(strings.cartTotal, fontSize = 11.sp, color = Color.Gray)
                    Text(strings.cartTotalHKD.replace("{0}", "%.2f".format(totalPrice)), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1B1F))
                }
                Button(
                    onClick = { },
                    enabled = false,
                    shape = SmallButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald,
                        disabledContainerColor = Color.LightGray,
                        disabledContentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(strings.settingsComingSoon, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

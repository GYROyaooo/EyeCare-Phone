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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.premium.PremiumViewModel
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.resolveIcon
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateProductName
import com.gyroyaooo.eyecare.ui.i18n.translateShopProductDesc

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val SurfaceGray = Color(0xFFF8F8F8)

@Composable
fun ProductDetailContent(
    viewModel: PremiumViewModel,
    onBack: () -> Unit
) {

    val strings = LocalStrings.current
    val product by viewModel.selectedProduct.collectAsState()
    var quantity by remember { mutableStateOf(1) }
    var showAddedToast by remember { mutableStateOf(false) }
    var showBuyDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (product == null) {
        onBack()
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color.White).verticalScroll(rememberScrollState())
    ) {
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
            Text(strings.productBreadcrumb, color = Color.LightGray, fontSize = 12.sp)
            Text(translateProductName(product!!.name, strings), color = Teal, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(220.dp).clip(CardShape).background(SurfaceGray),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = resolveIcon(product!!.imageLabel),
                contentDescription = translateProductName(product!!.name, strings),
                modifier = Modifier.size(80.dp),
                tint = Teal
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(translateProductName(product!!.name, strings), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(translateShopProductDesc(product!!.description, strings), fontSize = 12.sp, color = Color.Gray, lineHeight = 18.sp)

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(strings.productPrice, fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.width(8.dp))
                Text(product!!.price, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Teal)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(strings.productOrig, fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.width(8.dp))
                Text(product!!.originalPrice, fontSize = 14.sp, color = Color.LightGray, textDecoration = TextDecoration.LineThrough)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(strings.shopRatingSales.replace("{0}", product!!.rating.toString()).replace("{1}", product!!.sales), fontSize = 12.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(12.dp))

            Text(strings.productSpecs, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Card(shape = SmallButtonShape, colors = CardDefaults.cardColors(containerColor = SurfaceGray)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    product!!.specifications.forEach { spec ->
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

            Spacer(modifier = Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(strings.productQtyShort, fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(SurfaceGray).clickable { if (quantity > 1) quantity-- },
                    contentAlignment = Alignment.Center
                ) { Text("−", fontSize = 16.sp) }
                Text(" $quantity ", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(SurfaceGray).clickable { quantity++ },
                    contentAlignment = Alignment.Center
                ) { Text("+", fontSize = 16.sp) }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        viewModel.addToCart(product!!, quantity)
                        showAddedToast = true
                    },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = SmallButtonShape
                ) { Text(strings.productAddToCart, fontSize = 13.sp) }
                Button(
                    onClick = { showBuyDialog = true },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = SmallButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                ) { Text(strings.productBuyNow, fontSize = 13.sp) }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    if (showAddedToast) {
        Toast.makeText(context, strings.productAddedToast, Toast.LENGTH_SHORT).show()
        showAddedToast = false
    }

    if (showBuyDialog) {
        AlertDialog(
            onDismissRequest = { showBuyDialog = false },
            title = { Text(strings.productConfirmOrder, fontWeight = FontWeight.SemiBold, fontSize = 17.sp) },
            text = {
                Column {
                    Text(translateProductName(product!!.name, strings), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(strings.productUnitPrice.replace("{0}", product!!.price), fontSize = 13.sp, color = Color.Gray)
                    Text(strings.productQuantity.replace("{0}", quantity.toString()), fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        strings.cartTotalHKD.replace("{0}", "%.2f".format(parsePrice(product!!.price) * quantity)),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Teal
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showBuyDialog = false }, enabled = false) {
                    Text(strings.settingsComingSoon, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBuyDialog = false }) {
                    Text(strings.cancel, color = Color.Gray)
                }
            }
        )
    }
}

internal fun parsePrice(priceString: String): Double {
    return priceString.replace(Regex("[^0-9.]"), "").toDoubleOrNull() ?: 0.0
}

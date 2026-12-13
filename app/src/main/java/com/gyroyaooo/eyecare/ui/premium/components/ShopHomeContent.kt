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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.premium.PremiumViewModel
import com.gyroyaooo.eyecare.ui.premium.ShopProduct
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.ChipShape
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.resolveIcon
import kotlinx.coroutines.launch
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateProductName

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val Red = Color(0xFFE53935)
private val SurfaceGray = Color(0xFFF8F8F8)

@Composable
fun ShopHomeContent(
    viewModel: PremiumViewModel,
    onBack: () -> Unit,
    onProductClick: (ShopProduct) -> Unit,
    onNavigateToCart: () -> Unit
) {

    val strings = LocalStrings.current
    val cartCount by viewModel.cartCount.collectAsState()
    val showSearch by viewModel.showSearch.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isGridLayout by viewModel.isGridLayout.collectAsState()
    val filteredProducts = viewModel.getFilteredShopProducts()

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var bestsellersY by remember { mutableStateOf(0f) }

    Column(
        modifier = Modifier.fillMaxSize().background(Color.White).verticalScroll(scrollState)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = AppIcons.ArrowBack,
                    contentDescription = strings.settingsBack,
                    modifier = Modifier.size(20.dp).clickable(onClick = onBack),
                    tint = Color.Gray
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.shopEyeCareShop, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1C1B1F))
                Text(strings.settingsPreview, fontSize = 9.sp, color = Color(0xFF795548),
                    modifier = Modifier.padding(start = 6.dp).background(Color(0xFFFFF8E1), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = AppIcons.ZoomIn,
                    contentDescription = strings.shopSearch,
                    modifier = Modifier.size(20.dp).clickable { viewModel.toggleSearch() },
                    tint = Color.Gray
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box {
                    Icon(
                        imageVector = AppIcons.Shopping,
                        contentDescription = strings.shopCart,
                        modifier = Modifier.size(20.dp).clickable(onClick = onNavigateToCart),
                        tint = Color.Gray
                    )
                    if (cartCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(start = 8.dp, bottom = 4.dp)
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(Red),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$cartCount", color = Color.White, fontSize = 8.sp)
                        }
                    }
                }
            }
        }

        if (showSearch) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(strings.shopSearchHint, fontSize = 13.sp) },
                    singleLine = true,
                    shape = SmallButtonShape,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = SurfaceGray,
                        unfocusedContainerColor = SurfaceGray,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = AppIcons.Close,
                    contentDescription = strings.shopCloseSearch,
                    modifier = Modifier.size(20.dp).clickable { viewModel.toggleSearch() },
                    tint = Color.Gray
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F0EB))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        strings.shopHeroTitle,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        strings.shopHeroSubtitle,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { coroutineScope.launch { scrollState.animateScrollTo(bestsellersY.toInt()) } },
                            shape = ChipShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) { Text(strings.shopShopNow, fontSize = 11.sp) }
                        OutlinedButton(
                            onClick = { viewModel.toggleLayout() },
                            shape = ChipShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) { Text(strings.shopCatalog, fontSize = 11.sp) }
                    }
                }
                Icon(
                    imageVector = AppIcons.Shopping,
                    contentDescription = null,
                    modifier = Modifier.size(52.dp),
                    tint = Color.White.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            strings.shopBestsellers,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            modifier = Modifier
                .padding(horizontal = 14.dp)
                .onGloballyPositioned { bestsellersY = it.positionInRoot().y }
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (isGridLayout) {
            val rows = filteredProducts.chunked(2)
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { product ->
                        Card(
                            modifier = Modifier.weight(1f).clickable { onProductClick(product) },
                            shape = IconContainerShape,
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(80.dp).clip(SmallButtonShape).background(SurfaceGray),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = resolveIcon(product.imageLabel),
                                        contentDescription = translateProductName(product.name, strings),
                                        modifier = Modifier.size(32.dp),
                                        tint = Teal
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    translateProductName(product.name, strings),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    product.description.take(40) + "...",
                                    fontSize = 9.sp,
                                    color = Color.Gray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(product.price, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Teal)
                                    Text(strings.shopRating.replace("{0}", product.rating.toString()), fontSize = 9.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        } else {
            filteredProducts.forEach { product ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                        .clickable { onProductClick(product) },
                    shape = IconContainerShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(64.dp).clip(SmallButtonShape).background(SurfaceGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = resolveIcon(product.imageLabel),
                                contentDescription = translateProductName(product.name, strings),
                                modifier = Modifier.size(28.dp),
                                tint = Teal
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(translateProductName(product.name, strings), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(
                                product.description.take(50) + "...",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(product.price, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Teal)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        product.originalPrice,
                                        fontSize = 11.sp,
                                        color = Color.LightGray,
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                }
                                Text(strings.shopRatingSales.replace("{0}", product.rating.toString()).replace("{1}", product.sales), fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

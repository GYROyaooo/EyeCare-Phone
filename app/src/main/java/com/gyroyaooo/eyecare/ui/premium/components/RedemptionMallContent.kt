package com.gyroyaooo.eyecare.ui.premium.components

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.premium.PremiumViewModel
import com.gyroyaooo.eyecare.ui.premium.RedemptionProduct
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.ChipShape
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.resolveIcon
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateProductName

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val Red = Color(0xFFE53935)
private val SurfaceGray = Color(0xFFF8F8F8)
private val TealLight = Color(0xFFE0F2F1)

@Composable
fun RedemptionMallContent(
    viewModel: PremiumViewModel,
    onBack: () -> Unit,
    onProductClick: (RedemptionProduct) -> Unit = {}
) {

    val strings = LocalStrings.current
    val pointsBalance by viewModel.pointsBalance.collectAsState()
    val selectedCategory by viewModel.selectedRedemptionCategory.collectAsState()
    val filteredProducts = viewModel.getFilteredProducts()
    val categories = listOf(strings.redemptionCategoryAll, strings.redemptionCategoryVirtual, strings.redemptionCategoryEyeProducts, strings.redemptionCategoryPrivileges)

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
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
                Text(strings.redemptionMall, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1C1B1F))
            Text(strings.settingsPreview, fontSize = 9.sp, color = Color(0xFF795548),
                modifier = Modifier.padding(start = 6.dp).background(Color(0xFFFFF8E1), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
            }
            Text(strings.redemptionMyPoints.replace("{0}", pointsBalance.toString()), fontSize = 12.sp, color = Teal, fontWeight = FontWeight.Medium)
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { viewModel.selectRedemptionCategory(cat) },
                    label = { Text(cat, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TealLight),
                    modifier = Modifier.height(30.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredProducts) { product ->
                val canAfford = pointsBalance >= product.points
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onProductClick(product) },
                    shape = IconContainerShape,
                    colors = CardDefaults.cardColors(containerColor = SurfaceGray)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(SmallButtonShape).background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = resolveIcon(product.imageLabel),
                                contentDescription = translateProductName(product.name, strings),
                                modifier = Modifier.size(24.dp),
                                tint = Teal
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            translateProductName(product.name, strings),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            strings.redemptionPointsFmt.replace("{0}", product.points.toString()),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canAfford) Emerald else Red
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(ChipShape)
                                .background(if (canAfford) Emerald else Color.LightGray)
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (canAfford) strings.redemptionRedeem else strings.redemptionNeedMore,
                                color = Color.White,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

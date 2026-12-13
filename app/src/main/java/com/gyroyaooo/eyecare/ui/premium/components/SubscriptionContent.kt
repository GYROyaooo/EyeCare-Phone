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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.gyroyaooo.eyecare.ui.i18n.translatePlanName
import com.gyroyaooo.eyecare.ui.i18n.translateBenefitLabel
import com.gyroyaooo.eyecare.ui.i18n.translateBenefitDesc
import com.gyroyaooo.eyecare.ui.i18n.translateFaqQuestion
import com.gyroyaooo.eyecare.ui.i18n.translateFaqAnswer

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val GoldAccent = Color(0xFFFFC107)
private val SurfaceGray = Color(0xFFF8F8F8)
private val TealLight = Color(0xFFE0F2F1)

@Composable
fun SubscriptionContent(
    viewModel: PremiumViewModel,
    onBack: () -> Unit
) {

    val strings = LocalStrings.current
    val plans by viewModel.subscriptionPlans.collectAsState()
    val benefits by viewModel.benefits.collectAsState()
    val faqs by viewModel.faqs.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().background(Color.White).verticalScroll(rememberScrollState())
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
                Text(strings.premiumPremium, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1C1B1F))
            }
            Text(strings.subMyBenefits, fontSize = 12.sp, color = Teal)
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2B34))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.subUnlockPro, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.premiumTagline, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, lineHeight = 16.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Icon(AppIcons.Crown, contentDescription = null, modifier = Modifier.size(40.dp), tint = GoldAccent)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            plans.forEach { plan ->
                Card(
                    modifier = Modifier.weight(1f),
                    shape = CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = if (plan.isRecommended) Color(0xFFF0FFEE) else SurfaceGray
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (plan.isRecommended) 3.dp else 1.dp
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (plan.badge.isNotEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Emerald).padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(translatePlanName(plan.badge, strings), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Text(translatePlanName(plan.name, strings), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(plan.price, color = Teal, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text(strings.premiumPerPeriod.replace("{0}", plan.period), fontSize = 11.sp, color = Color.Gray)
                        }
                        Text(plan.originalPrice, fontSize = 11.sp, color = Color.LightGray, textDecoration = TextDecoration.LineThrough)
                        Spacer(modifier = Modifier.height(10.dp))
                        plan.benefits.forEach { benefit ->
                            Text(strings.premiumBenefitCheck.replace("{0}", benefit), fontSize = 10.sp, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { },
                            enabled = false,
                            modifier = Modifier.fillMaxWidth(),
                            shape = SmallButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.LightGray,
                                disabledContainerColor = Color.LightGray,
                                disabledContentColor = Color.White
                            ),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text(strings.settingsComingSoon, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(strings.subCoreBenefits, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 14.dp))
        Spacer(modifier = Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxWidth().height(180.dp).padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(benefits) { benefit ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(TealLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = resolveIcon(benefit.icon),
                            contentDescription = benefit.label,
                            modifier = Modifier.size(18.dp),
                            tint = Teal
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        translateBenefitLabel(benefit.label, strings),
                        fontSize = 9.sp,
                        textAlign = TextAlign.Center,
                        color = Color.DarkGray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(strings.subFaq, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 14.dp))
        Spacer(modifier = Modifier.height(8.dp))

        faqs.forEach { faq ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 3.dp),
                shape = SmallButtonShape,
                colors = CardDefaults.cardColors(containerColor = SurfaceGray)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(translateFaqQuestion(faq.question, strings), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(translateFaqAnswer(faq.answer, strings), fontSize = 11.sp, color = Color.Gray, lineHeight = 16.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

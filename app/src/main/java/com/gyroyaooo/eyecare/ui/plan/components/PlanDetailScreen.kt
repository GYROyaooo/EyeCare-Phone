package com.gyroyaooo.eyecare.ui.plan.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.data.DayState
import com.gyroyaooo.eyecare.ui.plan.PlanViewModel
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.IconContainerShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.theme.AppIcons
import com.gyroyaooo.eyecare.ui.theme.resolveIcon
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateCategoryShort
import com.gyroyaooo.eyecare.ui.i18n.translateDimension
import com.gyroyaooo.eyecare.ui.i18n.translateRecTitle
import com.gyroyaooo.eyecare.ui.i18n.translateRecDesc
import com.gyroyaooo.eyecare.ui.i18n.translateArticleTitle
import com.gyroyaooo.eyecare.ui.i18n.translateArticleDesc
import com.gyroyaooo.eyecare.ui.i18n.translateArticleFull
import com.gyroyaooo.eyecare.ui.i18n.translatePlanTask

private val Teal = Color(0xFF009688)
private val Emerald = Color(0xFF43A047)
private val TealLight = Color(0xFFE0F2F1)
private val TealDark = Color(0xFF00796B)
private val SurfaceGray = Color(0xFFF8F8F8)
private val SurfaceGreen = Color(0xFFE8F5E9)

private val RiskDonutColors = listOf(
    Color(0xFF5C6BC0),
    Color(0xFF26A69A),
    Color(0xFFFF7043),
    Color(0xFF78909C)
)

@Composable
fun PlanDetailScreen(
    viewModel: PlanViewModel,
    onBack: () -> Unit,
    onNavigateToRewards: () -> Unit
) {

    val strings = LocalStrings.current
    val riskDimensions by viewModel.riskDimensions.collectAsState()
    val sevenDayPlan by viewModel.sevenDayPlan.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val cycleInfo by viewModel.cycleInfo.collectAsState()
    val pointsToast by viewModel.pointsToast.collectAsState()
    val showDetailPopup by viewModel.showDetailPopup.collectAsState()
    val detailTitle by viewModel.detailTitle.collectAsState()
    val detailContent by viewModel.detailContent.collectAsState()

    val knowledgeArticles = viewModel.getPersonalizedKnowledge()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFAFFFE))
                .verticalScroll(rememberScrollState())
        ) {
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
                        modifier = Modifier
                            .size(22.dp)
                            .clickable(onClick = onBack),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        strings.planHabitAssessment,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Color(0xFF1C1B1F)
                    )
                }
                Text(strings.planDetailMainContent, fontSize = 11.sp, color = Color.LightGray)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .padding(horizontal = 14.dp)
                    .background(Color(0xFFEEEEEE))
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            strings.planDetailRiskBreakdown,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = Color(0xFF1C1B1F)
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(110.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    var startAngle = -90f
                                    riskDimensions.forEachIndexed { index, dim ->
                                        val sweep = dim.percentage * 3.6f
                                        drawArc(
                                            color = RiskDonutColors[index % RiskDonutColors.size],
                                            startAngle = startAngle,
                                            sweepAngle = sweep,
                                            useCenter = false,
                                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Butt)
                                        )
                                        startAngle += sweep
                                    }
                                    drawArc(
                                        color = Color.White,
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Butt),
                                        topLeft = Offset(6.dp.toPx(), 6.dp.toPx()),
                                        size = Size(size.width - 12.dp.toPx(), size.height - 12.dp.toPx())
                                    )
                                }
                                Text(
                                    strings.planDetailRiskSources,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    color = Color.DarkGray,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                riskDimensions.forEachIndexed { index, dim ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(RiskDonutColors[index % RiskDonutColors.size])
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(translateDimension(dim.name, strings), fontSize = 12.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
                                            Text(
                                                "${dim.score}/${dim.maxScore} · ${dim.percentage}%",
                                                fontSize = 10.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                strings.planTitle,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = Color(0xFF1C1B1F)
                            )
                            Text(
                                strings.planDetailDayOf.replace("{0}", cycleInfo.dayInCycle.toString()),
                                fontSize = 12.sp,
                                color = Teal,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        sevenDayPlan.forEach { planDay ->
                            val dayState = viewModel.getDayState(planDay.day)
                            val isToday = dayState == DayState.PENDING
                            val isCompleted = dayState == DayState.COMPLETED
                            val isMissed = dayState == DayState.MISSED
                            val isLocked = dayState == DayState.LOCKED
                            val canClick = isToday && !isCompleted

                            val bgColor = when {
                                isCompleted -> SurfaceGreen.copy(alpha = 0.3f)
                                isMissed || isLocked -> Color.Transparent
                                isToday -> TealLight.copy(alpha = 0.35f)
                                else -> Color.Transparent
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(SmallButtonShape)
                                    .background(bgColor)
                                    .clickable(enabled = canClick) { viewModel.completePlanTask(planDay.day) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isCompleted -> Emerald
                                                isMissed || isLocked -> Color(0xFFD0D0D0)
                                                isToday -> Teal
                                                else -> Color(0xFFE8E8E8)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        isCompleted -> Icon(
                                            imageVector = AppIcons.Check,
                                            contentDescription = strings.done,
                                            modifier = Modifier.size(16.dp),
                                            tint = Color.White
                                        )
                                        isLocked -> Icon(
                                            imageVector = AppIcons.Lock,
                                            contentDescription = strings.yearLocked,
                                            modifier = Modifier.size(14.dp),
                                            tint = Color.White
                                        )
                                        else -> Text(
                                            "${planDay.day}",
                                            fontSize = 12.sp,
                                            color = if (isMissed) Color(0xFFB0B0B0) else Color.White,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    strings.planDetailDayLabel.replace("{0}", planDay.day.toString()),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = when {
                                        isCompleted -> Emerald.copy(alpha = 0.7f)
                                        isMissed || isLocked -> Color(0xFFB0B0B0)
                                        isToday -> Teal
                                        else -> Teal
                                    },
                                    modifier = Modifier.alpha(if (isMissed || isLocked) 0.5f else 1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    translatePlanTask(planDay.task, strings),
                                    fontSize = 12.sp,
                                    color = when {
                                        isCompleted -> Color.Gray.copy(alpha = 0.6f)
                                        isMissed || isLocked -> Color(0xFFC0C0C0)
                                        else -> Color.DarkGray
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .alpha(if (isMissed || isLocked) 0.5f else 1f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            strings.planDetailRecommended,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = Color(0xFF1C1B1F)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            viewModel.categories.forEach { cat ->
                                val displayLabel = translateCategoryShort(cat, strings)
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { viewModel.selectCategory(cat) },
                                    label = { Text(displayLabel, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TealLight,
                                        selectedLabelColor = Teal
                                    ),
                                    shape = CardShape,
                                    modifier = Modifier.height(32.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val filteredRecs = viewModel.getFilteredRecommendations()
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            filteredRecs.take(3).forEach { rec ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.openDetailPopup(
                                                rec.title,
                                                rec.fullContent.ifBlank { rec.description }
                                            )
                                        },
                                    shape = IconContainerShape,
                                    colors = CardDefaults.cardColors(containerColor = SurfaceGray),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = resolveIcon(rec.icon),
                                            contentDescription = translateRecTitle(rec.title, strings),
                                            modifier = Modifier.size(24.dp),
                                            tint = Teal
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                translateRecTitle(rec.title, strings),
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp,
                                                color = Color(0xFF1C1B1F)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                translateRecDesc(rec.description, strings),
                                                fontSize = 11.sp,
                                                color = Color.Gray,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            strings.planDetailEyeCareKnowledge,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = Color(0xFF1C1B1F)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        knowledgeArticles.firstOrNull { it.featured }?.let { article ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.openDetailPopup(
                                            article.title,
                                            article.fullContent.ifBlank { article.description }
                                        )
                                    },
                                shape = SmallChipShape,
                                colors = CardDefaults.cardColors(
                                    containerColor = TealLight.copy(alpha = 0.5f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Icon(
                                        imageVector = resolveIcon(article.icon),
                                        contentDescription = translateArticleTitle(article.title, strings),
                                        modifier = Modifier.size(32.dp),
                                        tint = TealDark
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        translateArticleTitle(article.title, strings),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = TealDark
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        translateArticleDesc(article.description, strings),
                                        fontSize = 12.sp,
                                        color = Color.DarkGray,
                                        lineHeight = 18.sp,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        knowledgeArticles.filter { !it.featured }.forEach { article ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                                    .clip(IconContainerShape)
                                    .background(SurfaceGray)
                                    .clickable {
                                        viewModel.openDetailPopup(
                                            article.title,
                                            article.fullContent.ifBlank { article.description }
                                        )
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = resolveIcon(article.icon),
                                    contentDescription = translateArticleTitle(article.title, strings),
                                    modifier = Modifier.size(24.dp),
                                    tint = Teal
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        translateArticleTitle(article.title, strings),
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        color = Color(0xFF1C1B1F)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        translateArticleDesc(article.description, strings),
                                        fontSize = 11.sp,
                                        color = Color.Gray,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2B34))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                strings.planDetailUpgradePremium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                strings.planDetailUpgradeSubtitle,
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = onNavigateToRewards,
                            shape = IconContainerShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(strings.planDetailViewMembership, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        val toast = pointsToast
        if (toast != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 80.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF333333).copy(alpha = 0.88f))
                        .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        toast.toMessage(strings),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = AppIcons.Close,
                        contentDescription = strings.settingsClose,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { viewModel.dismissPointsToast() },
                        tint = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }

        if (showDetailPopup) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable { viewModel.closeDetailPopup() },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clickable(enabled = false) {},
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                translateArticleTitle(translateRecTitle(detailTitle, strings), strings),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1B1F),
                                lineHeight = 24.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = AppIcons.Close,
                                contentDescription = strings.settingsClose,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clickable { viewModel.closeDetailPopup() },
                                tint = Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            translateArticleFull(translateRecDesc(detailContent, strings), strings),
                            fontSize = 14.sp,
                            color = Color.DarkGray,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = { viewModel.closeDetailPopup() },
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = SmallChipShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Teal)
                        ) {
                            Text(strings.planDetailGotIt, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

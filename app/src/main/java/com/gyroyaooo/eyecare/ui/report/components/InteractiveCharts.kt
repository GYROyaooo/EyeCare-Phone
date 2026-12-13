package com.gyroyaooo.eyecare.ui.report.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.report.DailyBar
import com.gyroyaooo.eyecare.ui.report.TrendPoint
import com.gyroyaooo.eyecare.ui.report.RiskPoint
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.translateDayName
import com.gyroyaooo.eyecare.ui.i18n.translateMonthName
import com.gyroyaooo.eyecare.ui.i18n.translateWeekLabel
import com.gyroyaooo.eyecare.ui.i18n.translateNoDataLabel

private val Teal = Color(0xFF009688)
private val Amber = Color(0xFFFFA726)
private val Red = Color(0xFFE53935)
private val ChartBlue = Color(0xFF2F80ED)
private val SurfaceGray = Color(0xFFF8F8F8)
private val RiskLow = Color(0xFF43A047)
private val RiskMedium = Amber
private val RiskHigh = Red
private val ScreenTimeColor = ChartBlue

@Composable
fun InteractiveBarChart(
    bars: List<DailyBar>,
    modifier: Modifier,
    highlightLast: Boolean = false
) {
    val strings = LocalStrings.current
    var tooltipIndex by remember { mutableIntStateOf(-1) }
    val maxVal = bars.maxOfOrNull { it.hours } ?: 0f

    if (bars.isEmpty() || maxVal <= 0f) {
        EmptyChartState(message = strings.chartNoScreenTime)
        return
    }

    Column {
        Box(modifier = modifier.pointerInput(bars) {
            detectTapGestures { offset ->
                val barCount = bars.size
                val gap = 14.dp.toPx()
                val totalGap = gap * (barCount + 1)
                val barW = (size.width - totalGap) / barCount
                val idx = ((offset.x - gap) / (barW + gap)).toInt().coerceIn(0, barCount - 1)
                tooltipIndex = if (tooltipIndex == idx) -1 else idx
            }
        }) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val barCount = bars.size
                val gap = 14.dp.toPx()
                val totalGap = gap * (barCount + 1)
                val barWidth = (size.width - totalGap) / barCount
                val chartHeight = size.height - 22.dp.toPx()
                val baseY = chartHeight

                bars.forEachIndexed { index, bar ->
                    val barH = (bar.hours / (maxVal * 1.15f)) * chartHeight
                    val x = gap + index * (barWidth + gap)
                    val isHighlight = highlightLast && index == bars.size - 1

                    drawRoundRect(
                        color = if (isHighlight) ScreenTimeColor else ScreenTimeColor.copy(alpha = 0.76f),
                        topLeft = Offset(x, baseY - barH),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }

                if (tooltipIndex >= 0 && tooltipIndex < bars.size) {
                    val bar = bars[tooltipIndex]
                    val barH = (bar.hours / (maxVal * 1.15f)) * chartHeight
                    val x = gap + tooltipIndex * (barWidth + gap)
                    val tooltipW = 100.dp.toPx()
                    val tooltipH = 28.dp.toPx()
                    val tx = (x + barWidth / 2 - tooltipW / 2).coerceIn(0f, size.width - tooltipW)
                    val ty = (baseY - barH - tooltipH - 8.dp.toPx()).coerceAtLeast(0f)

                    drawRoundRect(
                        color = Color(0xFF333333),
                        topLeft = Offset(tx, ty),
                        size = Size(tooltipW, tooltipH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }

            if (tooltipIndex >= 0 && tooltipIndex < bars.size) {
                val bar = bars[tooltipIndex]
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        "${translateDayName(bar.day, strings)}  ${translateNoDataLabel(bar.label, strings)}",
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .background(Color(0xFF333333), RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .padding(top = 4.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            bars.forEachIndexed { index, bar ->
                Text(
                    translateDayName(bar.day, strings),
                    fontSize = 11.sp,
                    color = if (highlightLast && index == bars.size - 1) Teal else Color.Gray,
                    fontWeight = if (highlightLast && index == bars.size - 1) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun InteractiveLineChart(
    points: List<TrendPoint>,
    color: Color,
    suffix: String,
    modifier: Modifier
) {
    val strings = LocalStrings.current
    var tooltipIndex by remember { mutableIntStateOf(-1) }

    if (points.isEmpty()) {
        EmptyChartState(message = strings.chartNoTrend)
        return
    }

    Column {
        Box(modifier = modifier.pointerInput(points) {
            detectTapGestures { offset ->
                val pad = 12.dp.toPx()
                val cw = size.width - pad * 2
                val step = cw / (points.size - 1).coerceAtLeast(1)
                val idx = ((offset.x - pad + step / 2) / step).toInt().coerceIn(0, points.size - 1)
                tooltipIndex = if (tooltipIndex == idx) -1 else idx
            }
        }) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (points.isEmpty()) return@Canvas
                val maxVal = points.maxOf { it.value }
                val minVal = points.minOf { it.value }
                val rawRange = (maxVal - minVal).coerceAtLeast(1f)
                val yPadding = rawRange * 0.18f
                val yMin = (minVal - yPadding).coerceAtLeast(0f)
                val yMax = maxVal + yPadding
                val range = (yMax - yMin).coerceAtLeast(1f)
                val pad = 12.dp.toPx()
                val cw = size.width - pad * 2
                val ch = size.height - pad * 2 - 30.dp.toPx()
                val dotR = 4.dp.toPx()

                val fillPath = Path()
                fillPath.moveTo(pad, pad + ch)

                points.forEachIndexed { index, point ->
                    val x = pad + index * cw / (points.size - 1).coerceAtLeast(1)
                    val y = pad + ch - ((point.value - yMin) / range) * ch
                    if (index == 0) fillPath.lineTo(x, y) else fillPath.lineTo(x, y)
                }
                fillPath.lineTo(pad + cw, pad + ch)
                fillPath.close()
                drawPath(fillPath, color = color.copy(alpha = 0.08f))

                val linePath = Path()
                points.forEachIndexed { index, point ->
                    val x = pad + index * cw / (points.size - 1).coerceAtLeast(1)
                    val y = pad + ch - ((point.value - yMin) / range) * ch
                    if (index == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
                }
                drawPath(linePath, color = color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

                points.forEachIndexed { index, point ->
                    val x = pad + index * cw / (points.size - 1).coerceAtLeast(1)
                    val y = pad + ch - ((point.value - yMin) / range) * ch
                    val isSelected = index == tooltipIndex
                    drawCircle(
                        color = if (isSelected) color else color,
                        radius = if (isSelected) dotR * 1.6f else dotR,
                        center = Offset(x, y)
                    )
                    drawCircle(color = Color.White, radius = dotR * 0.5f, center = Offset(x, y))
                }

                if (tooltipIndex >= 0 && tooltipIndex < points.size) {
                    val pt = points[tooltipIndex]
                    val x = pad + tooltipIndex * cw / (points.size - 1).coerceAtLeast(1)
                    val y = pad + ch - ((pt.value - yMin) / range) * ch
                    drawCircle(color = color.copy(alpha = 0.2f), radius = dotR * 2.5f, center = Offset(x, y))
                }
            }

            if (tooltipIndex >= 0 && tooltipIndex < points.size) {
                val pt = points[tooltipIndex]
                Box(
                    modifier = Modifier.fillMaxSize().padding(top = 2.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        "${translateDayName(pt.day, strings)}  ${translateNoDataLabel(pt.label, strings)}${if (pt.label.endsWith(suffix)) "" else suffix}",
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .background(Color(0xFF333333), RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            points.forEach { point ->
                Text(translateDayName(point.day, strings), fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun StackedAreaChart(data: List<RiskPoint>, modifier: Modifier) {
    val strings = LocalStrings.current
    var tooltipIndex by remember { mutableIntStateOf(-1) }
    if (data.isEmpty()) {
        EmptyChartState(message = strings.chartNoHabitConcern)
        return
    }
    Column {
        Box(modifier = modifier.pointerInput(data) {
            detectTapGestures { offset ->
                val pad = 12.dp.toPx()
                val gap = 8.dp.toPx()
                val barWidth = ((size.width - pad * 2 - gap * (data.size - 1)) / data.size).coerceAtLeast(4.dp.toPx())
                val idx = ((offset.x - pad) / (barWidth + gap)).toInt().coerceIn(0, data.size - 1)
                tooltipIndex = if (tooltipIndex == idx) -1 else idx
            }
        }) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (data.isEmpty()) return@Canvas
            val pad = 12.dp.toPx()
            val gap = 8.dp.toPx()
            val ch = size.height - pad * 2 - 8.dp.toPx()
            val barWidth = ((size.width - pad * 2 - gap * (data.size - 1)) / data.size).coerceAtLeast(4.dp.toPx())

            data.forEachIndexed { index, point ->
                val x = pad + index * (barWidth + gap)
                var yOff = 0f
                val segments = listOf(
                    point.high to RiskHigh.copy(alpha = 0.62f),
                    point.medium to RiskMedium.copy(alpha = 0.68f),
                    point.low to RiskLow.copy(alpha = 0.72f)
                )
                segments.forEach { (value, segColor) ->
                    val segH = (value / 100f) * ch
                    drawRoundRect(
                        color = segColor,
                        topLeft = Offset(x, pad + ch - yOff - segH),
                        size = Size(barWidth, segH),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                    yOff += segH
                }
            }
        }
            if (tooltipIndex >= 0 && tooltipIndex < data.size) {
                val point = data[tooltipIndex]
                Box(modifier = Modifier.fillMaxSize().padding(top = 2.dp), contentAlignment = Alignment.TopCenter) {
                    Text(
                        "${translateMonthName(point.label, strings)}  ${strings.chartLowShort} ${point.low.toInt()}% / ${strings.chartMedShort} ${point.medium.toInt()}% / ${strings.chartHighShort} ${point.high.toInt()}%",
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .background(Color(0xFF333333), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            listOf(strings.chartLowRisk to RiskLow, strings.chartModerateRisk to RiskMedium, strings.chartHighRisk to RiskHigh).forEach { (l, c) ->
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(c))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(l, fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            data.forEach { point ->
                Text(translateMonthName(translateWeekLabel(point.label, strings), strings), fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun EmptyChartState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(CardShape)
            .background(SurfaceGray),
        contentAlignment = Alignment.Center
    ) {
        Text(message, fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
    }
}

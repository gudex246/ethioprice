package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HistoricalPricePoint
import com.example.data.model.PaymentSystem
import com.example.ui.theme.PriceDownRed
import com.example.ui.theme.PriceUpGreen

@Composable
fun PriceChangeBadge(
    percent: Double,
    modifier: Modifier = Modifier
) {
    val isPositive = percent >= 0
    val color = if (isPositive) PriceUpGreen else PriceDownRed
    val bgColor = color.copy(alpha = 0.14f)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = if (isPositive) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "${if (isPositive) "+" else ""}${"%.1f".format(percent)}%",
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MiniSparklineChart(
    points: List<HistoricalPricePoint>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary
) {
    if (points.isEmpty()) return

    val prices = points.map { it.price }
    val minPrice = (prices.minOrNull() ?: 0.0) * 0.98
    val maxPrice = (prices.maxOrNull() ?: 1.0) * 1.02
    val priceRange = (maxPrice - minPrice).coerceAtLeast(1.0)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val width = size.width
            val height = size.height
            val stepX = width / (points.size - 1).coerceAtLeast(1)

            // Draw horizontal reference grid lines
            for (i in 1..3) {
                val y = height * (i / 4f)
                drawLine(
                    color = Color.Gray.copy(alpha = 0.18f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val strokePath = Path()
            val fillPath = Path()

            points.forEachIndexed { index, point ->
                val x = index * stepX
                val normalizedY = 1.0 - ((point.price - minPrice) / priceRange)
                val y = (normalizedY * height).toFloat()

                if (index == 0) {
                    strokePath.moveTo(x, y)
                    fillPath.moveTo(x, height)
                    fillPath.lineTo(x, y)
                } else {
                    val prevIndex = index - 1
                    val prevX = prevIndex * stepX
                    val prevNormY = 1.0 - ((points[prevIndex].price - minPrice) / priceRange)
                    val prevY = (prevNormY * height).toFloat()
                    val cX1 = (prevX + x) / 2
                    strokePath.cubicTo(cX1, prevY, cX1, y, x, y)
                    fillPath.cubicTo(cX1, prevY, cX1, y, x, y)
                }

                if (index == points.size - 1) {
                    fillPath.lineTo(x, height)
                    fillPath.close()
                }
            }

            // Draw gradient background area under the curve
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lineColor.copy(alpha = 0.28f),
                        lineColor.copy(alpha = 0.02f)
                    ),
                    startY = 0f,
                    endY = height
                )
            )

            // Draw primary stroke line
            drawPath(
                path = strokePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx())
            )

            // Draw circles on each data point
            points.forEachIndexed { index, point ->
                val x = index * stepX
                val normalizedY = 1.0 - ((point.price - minPrice) / priceRange)
                val y = (normalizedY * height).toFloat()

                drawCircle(
                    color = Color.White,
                    radius = 4.dp.toPx(),
                    center = Offset(x, y)
                )
                drawCircle(
                    color = lineColor,
                    radius = 2.5.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // X-Axis Labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun PaymentMethodsRow(
    acceptedPayments: String,
    modifier: Modifier = Modifier
) {
    val methods = acceptedPayments.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        methods.forEach { method ->
            val system = PaymentSystem.entries.find { it.shortTag.equals(method, ignoreCase = true) || it.name.contains(method, ignoreCase = true) }
            val color = system?.let { Color(it.colorHex) } ?: MaterialTheme.colorScheme.primary

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = color.copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.35f))
            ) {
                Text(
                    text = method,
                    color = color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

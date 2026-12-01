package com.risefit.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.risefit.app.R
import com.risefit.app.data.local.WeightLogEntity
import com.risefit.app.domain.engine.HealthCalculator
import com.risefit.app.ui.theme.RiseFitCardBorder
import com.risefit.app.ui.theme.RiseFitCoral
import com.risefit.app.ui.theme.RiseFitEmeraldDark
import com.risefit.app.ui.theme.RiseFitEmeraldLight
import com.risefit.app.ui.theme.RiseFitSurface
import com.risefit.app.ui.theme.RiseFitTealHeader
import com.risefit.app.ui.theme.RiseFitTextPrimary
import com.risefit.app.ui.theme.RiseFitTextSecondary

@Composable
fun RiseFitCard(
    modifier: Modifier = Modifier,
    containerColor: Color = RiseFitSurface,
    borderColor: Color = RiseFitCardBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun RiseFitCoralButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = RiseFitCoral,
            contentColor = Color.White
        )
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun RiseFitInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = RiseFitTextPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = if (placeholder.isNotEmpty()) {
                { Text(placeholder, color = RiseFitTextSecondary) }
            } else null,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = RiseFitSurface,
                unfocusedContainerColor = RiseFitSurface,
                focusedBorderColor = RiseFitEmeraldDark,
                unfocusedBorderColor = RiseFitCardBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun RiseFitBrandHeader(
    subtitle: String? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(RiseFitTealHeader)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(Color(0xFF039BE5), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_heart_ekg),
                    contentDescription = "RiseFit",
                    modifier = Modifier.size(20.dp),
                    colorFilter = ColorFilter.tint(Color.White)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "RiseFit",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun WeightTrendChart(
    logs: List<WeightLogEntity>,
    targetWeightKg: Float,
    modifier: Modifier = Modifier
) {
    if (logs.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(RiseFitEmeraldLight.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Belum ada data berat badan.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        return
    }

    val weights = logs.map { it.weightKg }
    val minVal = (minOf(weights.minOrNull() ?: targetWeightKg, targetWeightKg) - 1.5f)
    val maxVal = (maxOf(weights.maxOrNull() ?: targetWeightKg, targetWeightKg) + 1.5f)
    val range = (maxVal - minVal).coerceAtLeast(1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(RiseFitEmeraldLight.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val w = size.width
            val h = size.height
            val padX = 16.dp.toPx()
            val usableW = (w - 2 * padX).coerceAtLeast(1f)

            // Target weight dashed-like subtle reference line
            val targetY = h - ((targetWeightKg - minVal) / range) * h
            drawLine(
                color = RiseFitCoral.copy(alpha = 0.45f),
                start = Offset(0f, targetY),
                end = Offset(w, targetY),
                strokeWidth = 2.dp.toPx()
            )

            // Trend line
            val points = logs.mapIndexed { index, log ->
                val x = if (logs.size == 1) w / 2f else padX + (index.toFloat() / (logs.size - 1)) * usableW
                val y = h - ((log.weightKg - minVal) / range) * h
                Offset(x, y)
            }

            if (points.size > 1) {
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = RiseFitEmeraldDark,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            points.forEach { pt ->
                drawCircle(
                    color = Color.White,
                    radius = 6.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = RiseFitCoral,
                    radius = 4.dp.toPx(),
                    center = pt
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            logs.takeLast(5).forEach { log ->
                Text(
                    text = HealthCalculator.formatDecimal(log.weightKg),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RiseFitTextPrimary
                )
            }
        }
    }
}

package com.risefit.app.ui.screens.dashboard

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.risefit.app.domain.engine.HealthCalculator
import com.risefit.app.domain.model.FoodRecommendation
import com.risefit.app.domain.model.MealTime
import com.risefit.app.ui.components.RiseFitBrandHeader
import com.risefit.app.ui.components.RiseFitCard
import com.risefit.app.ui.components.RiseFitCoralButton
import com.risefit.app.ui.theme.RiseFitBackground
import com.risefit.app.ui.theme.RiseFitBlueDot
import com.risefit.app.ui.theme.RiseFitCardBorder
import com.risefit.app.ui.theme.RiseFitCoral
import com.risefit.app.ui.theme.RiseFitCoralLight
import com.risefit.app.ui.theme.RiseFitEmeraldDark
import com.risefit.app.ui.theme.RiseFitEmeraldLight
import com.risefit.app.ui.theme.RiseFitLavenderLight
import com.risefit.app.ui.theme.RiseFitTextPrimary
import com.risefit.app.ui.theme.RiseFitTextSecondary
import com.risefit.app.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToProgram: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val user = state.user

    if (user == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = RiseFitEmeraldDark)
        }
        return
    }

    val bmiStatus = HealthCalculator.getBmiStatus(state.bmi)
    val bmiText = HealthCalculator.formatDecimal(state.bmi)
    val currentWeightText = "${user.currentWeightKg.roundToInt()} kg"
    val targetWeightText = "${user.targetWeightKg.roundToInt()} kg"
    val remainingKg = abs(user.currentWeightKg - user.targetWeightKg).roundToInt()
    val monthlyDelta = state.progressAnalysis?.deltaKg ?: 0f
    val deltaText = "${HealthCalculator.formatDecimal(monthlyDelta)} kg bulan ini"
    val progressRatio = ((state.progressAnalysis?.progressPercent ?: 0) / 100f).coerceIn(0.05f, 1f)
    val initials = "${user.firstName.firstOrNull() ?: 'R'}${user.lastName.firstOrNull() ?: 'F'}".uppercase()
    val dateStr = SimpleDateFormat("EEEE, d MMMM", Locale("id", "ID")).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RiseFitBackground)
            .verticalScroll(rememberScrollState())
    ) {
        RiseFitBrandHeader(subtitle = "Dashboard • ${user.firstName} ${user.lastName}")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Greeting Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Halo, ${user.firstName}!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = RiseFitTextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$dateStr • tetap konsisten hari ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RiseFitTextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(RiseFitEmeraldLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        fontWeight = FontWeight.Bold,
                        color = RiseFitEmeraldDark,
                        fontSize = 15.sp
                    )
                }
            }

            // BMI & Current Weight Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RiseFitCard(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("BMI", style = MaterialTheme.typography.labelMedium)
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(RiseFitEmeraldDark, CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = bmiText,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = RiseFitTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = bmiStatus.label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RiseFitEmeraldDark
                    )
                }

                RiseFitCard(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Berat saat ini", style = MaterialTheme.typography.labelMedium)
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(RiseFitBlueDot, CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currentWeightText,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = RiseFitTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = deltaText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = RiseFitBlueDot
                    )
                }
            }

            // Target Weight Card
            RiseFitCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Target berat", style = MaterialTheme.typography.labelMedium)
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(RiseFitCoral, CircleShape)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = targetWeightText,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = RiseFitTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$remainingKg kg lagi",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RiseFitCoral
                )
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progressRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = RiseFitCoral,
                    trackColor = RiseFitCardBorder
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Target awal yang aman: $targetWeightText dalam 12–16 minggu.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Kondisi Tubuhmu (BMI Ring + Disclaimer)
            RiseFitCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kondisi tubuhmu", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = bmiStatus.badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = RiseFitEmeraldDark
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .background(Color.Transparent, CircleShape)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { 0.8f },
                            modifier = Modifier.size(108.dp),
                            color = RiseFitEmeraldDark,
                            trackColor = RiseFitCardBorder,
                            strokeWidth = 9.dp
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = bmiText,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = RiseFitTextPrimary
                            )
                            Text(
                                text = "BMI",
                                fontSize = 12.sp,
                                color = RiseFitTextSecondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = HealthCalculator.getBmiExplanation(state.bmi, user.heightCm, user.currentWeightKg),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RiseFitCoralLight, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "BMI hanyalah indikator awal, bukan diagnosis medis. Konsultasikan kondisi khusus dengan tenaga kesehatan.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = RiseFitTextPrimary
                    )
                }
            }

            // Dipilih untuk tujuanmu — Rekomendasi KBS makanan per waktu makan
            RiseFitCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dipilih untuk tujuanmu", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Lihat semua →",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RiseFitEmeraldDark,
                        modifier = Modifier.clickable { onNavigateToProgram() }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Kumpulkan rekomendasi makanan KBS dari semua waktu makan
                    val allFoodRecs = state.foodRecommendations.values.flatten().take(3)
                    if (allFoodRecs.isNotEmpty()) {
                        allFoodRecs.forEach { food ->
                            val bg = when (food.mealTime) {
                                MealTime.SARAPAN -> RiseFitEmeraldLight
                                MealTime.MAKAN_SIANG -> RiseFitEmeraldLight
                                MealTime.MAKAN_MALAM -> RiseFitEmeraldLight
                                MealTime.CAMILAN -> RiseFitLavenderLight
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(bg, RoundedCornerShape(12.dp))
                                    .clickable { onNavigateToProgram() }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = RiseFitEmeraldDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "${food.name} • ${food.caloriesKkal} kkal",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RiseFitTextPrimary
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Belum ada rekomendasi makanan. Selesaikan profil di menu Program.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RiseFitTextSecondary
                        )
                    }
                }
            }

            // Fokus hari ini
            RiseFitCard {
                Text("Fokus hari ini", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.dailyFocus.forEach { focus ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleDailyFocus(focus) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .background(
                                        if (focus.isCompleted) RiseFitEmeraldDark
                                        else if (focus.orderIndex == 1) RiseFitCoral
                                        else RiseFitEmeraldLight,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (focus.isCompleted) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${focus.orderIndex}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (focus.orderIndex == 1) Color.White else RiseFitEmeraldDark
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = focus.title,
                                style = MaterialTheme.typography.bodyLarge,
                                textDecoration = if (focus.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (focus.isCompleted) RiseFitTextSecondary else RiseFitTextPrimary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                RiseFitCoralButton(
                    text = "Lihat program",
                    onClick = onNavigateToProgram
                )
            }
        }
    }
}

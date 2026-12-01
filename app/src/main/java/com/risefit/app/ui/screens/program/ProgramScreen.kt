package com.risefit.app.ui.screens.program

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.risefit.app.domain.model.FoodRecommendation
import com.risefit.app.domain.model.MealTime
import com.risefit.app.domain.model.ProgramCategory
import com.risefit.app.domain.model.ProgramItem
import com.risefit.app.ui.components.RiseFitCard
import com.risefit.app.ui.theme.RiseFitBackground
import com.risefit.app.ui.theme.RiseFitCardBorder
import com.risefit.app.ui.theme.RiseFitEmeraldDark
import com.risefit.app.ui.theme.RiseFitEmeraldLight
import com.risefit.app.ui.theme.RiseFitLavenderLight
import com.risefit.app.ui.theme.RiseFitSurface
import com.risefit.app.ui.theme.RiseFitTextPrimary
import com.risefit.app.ui.theme.RiseFitTextSecondary
import com.risefit.app.ui.theme.RiseFitTextMuted
import com.risefit.app.ui.viewmodel.MainViewModel

@Composable
fun ProgramScreen(
    viewModel: MainViewModel,
    onOpenPoseDetection: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Semua") }

    val filteredItems = state.recommendations.filter { item ->
        val matchesSearch = item.title.contains(searchQuery, ignoreCase = true) ||
            item.description.contains(searchQuery, ignoreCase = true)
        val matchesCategory = when (selectedFilter) {
            "Makanan" -> item.category == ProgramCategory.MAKANAN
            "Olahraga" -> item.category == ProgramCategory.OLAHRAGA
            else -> true
        }
        matchesSearch && matchesCategory
    }

    val meals = filteredItems.filter { it.category == ProgramCategory.MAKANAN }
    val workouts = filteredItems.filter { it.category == ProgramCategory.OLAHRAGA }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RiseFitBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Program",
                style = MaterialTheme.typography.headlineLarge,
                color = RiseFitTextPrimary
            )

            // Rule Explanation Banner
            RiseFitCard {
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(RiseFitEmeraldLight, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QueryStats,
                            contentDescription = null,
                            tint = RiseFitEmeraldDark
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mengapa rekomendasi ini muncul?",
                            style = MaterialTheme.typography.titleMedium,
                            color = RiseFitTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.ruleExplanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = RiseFitTextSecondary
                        )
                    }
                }
            }

            // KBS Diet Strategy Card (IF-THEN inference result)
            state.dietStrategy?.let { strategy ->
                RiseFitCard(containerColor = RiseFitEmeraldLight.copy(alpha = 0.6f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(RiseFitEmeraldDark, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FitnessCenter,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Strategi Nutrisi (KBS)",
                                style = MaterialTheme.typography.titleMedium,
                                color = RiseFitEmeraldDark,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strategy.title,
                                style = MaterialTheme.typography.bodyLarge,
                                color = RiseFitTextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strategy.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = RiseFitTextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strategy.ruleText,
                                style = MaterialTheme.typography.bodySmall,
                                color = RiseFitTextMuted,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari program...", color = RiseFitTextSecondary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = RiseFitTextSecondary
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = RiseFitSurface,
                    unfocusedContainerColor = RiseFitSurface,
                    focusedBorderColor = RiseFitEmeraldDark,
                    unfocusedBorderColor = RiseFitCardBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Filter Chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Semua", "Makanan", "Olahraga").forEach { filter ->
                    val selected = selectedFilter == filter
                    Surface(
                        modifier = Modifier.clickable { selectedFilter = filter },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) RiseFitEmeraldDark else RiseFitSurface,
                        border = BorderStroke(1.dp, if (selected) RiseFitEmeraldDark else RiseFitCardBorder)
                    ) {
                        Text(
                            text = filter,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.White else RiseFitTextPrimary
                        )
                    }
                }
            }

            // ================= Makanan grouped by Meal Time =================
            Text(
                text = "Rekomendasi Makanan per Waktu Makan",
                style = MaterialTheme.typography.titleLarge,
                color = RiseFitTextPrimary
            )

            MealTime.entries.forEach { mealTime ->
                val foods = viewModel.getFoodRecommendationsFor(mealTime)
                    .filter { it.name.contains(searchQuery, ignoreCase = true) }

                if (foods.isNotEmpty()) {
                    FoodMealTimeSection(
                        mealTime = mealTime,
                        foods = foods,
                        onShuffle = { viewModel.shuffleFoods(mealTime) }
                    )
                }
            }

            // Olahraga Section
            if (workouts.isNotEmpty()) {
                SectionHeader("Olahraga yang realistis minggu ini")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(workouts, key = { it.id }) { workout ->
                        ProgramItemCard(item = workout)
                    }
                }
            }

            // Bottom Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 72.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onNavigateToProfile,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, RiseFitCardBorder)
                ) {
                    Text(
                        text = "Perbarui preferensi",
                        color = RiseFitTextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onOpenPoseDetection() }
                ) {
                    Text(
                        text = "Deteksi Olahraga",
                        fontWeight = FontWeight.Bold,
                        color = RiseFitTextPrimary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FloatingActionButton(
                        onClick = onOpenPoseDetection,
                        shape = CircleShape,
                        containerColor = RiseFitSurface,
                        contentColor = RiseFitTextPrimary,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Deteksi Olahraga"
                        )
                    }
                }
            }

            // Disclaimer
            RiseFitCard(containerColor = RiseFitSurface) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(RiseFitTextMuted.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = RiseFitTextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Disclaimer",
                            style = MaterialTheme.typography.labelMedium,
                            color = RiseFitTextMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Rekomendasi makanan ini bersifat panduan kebugaran umum yang dihasilkan oleh sistem aturan (Knowledge-Based System) dan bukan merupakan rencana diet medis. Konsultasikan dengan ahli gizi atau dokter sebelum melakukan perubahan pola makan yang signifikan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RiseFitTextSecondary,
                            maxLines = 3
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodMealTimeSection(
    mealTime: MealTime,
    foods: List<FoodRecommendation>,
    onShuffle: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = mealTime.label,
                style = MaterialTheme.typography.titleLarge,
                color = RiseFitTextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(onClick = onShuffle) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Acak ulang menu ${mealTime.label}",
                    tint = RiseFitEmeraldDark
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(foods, key = { it.id.toString() }) { food ->
                FoodMealCard(food = food)
            }
        }
    }
}

@Composable
private fun FoodMealCard(food: FoodRecommendation) {
    val categoryColor = when (food.mealTime) {
        MealTime.SARAPAN -> RiseFitEmeraldLight
        MealTime.MAKAN_SIANG -> RiseFitEmeraldLight
        MealTime.MAKAN_MALAM -> RiseFitEmeraldLight
        MealTime.CAMILAN -> RiseFitLavenderLight
    }

    RiseFitCard(modifier = Modifier.width(186.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(categoryColor, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Restaurant,
                contentDescription = food.name,
                tint = RiseFitEmeraldDark,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = food.name,
            style = MaterialTheme.typography.titleMedium,
            color = RiseFitTextPrimary,
            maxLines = 2,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${food.caloriesKkal} kkal • Protein ${food.proteinGram}g • ${food.macroProfile}",
            style = MaterialTheme.typography.bodyMedium,
            color = RiseFitTextSecondary,
            fontSize = 12.sp,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "COCOK ${food.matchScore}%",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = RiseFitEmeraldDark
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = food.explanation,
            style = MaterialTheme.typography.bodySmall,
            color = RiseFitTextMuted,
            fontSize = 11.sp,
            maxLines = 2
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = RiseFitTextPrimary
        )
        Text(
            text = "Lihat semua →",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = RiseFitEmeraldDark
        )
    }
}

@Composable
private fun ProgramItemCard(item: ProgramItem) {
    val isMeal = item.category == ProgramCategory.MAKANAN
    val categoryLabel = if (isMeal) "MAKANAN" else "OLAHRAGA"
    val iconBg = if (isMeal) RiseFitEmeraldLight else RiseFitLavenderLight

    RiseFitCard(
        modifier = Modifier.width(178.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .background(iconBg, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isMeal) Icons.Default.Restaurant else Icons.Default.FitnessCenter,
                contentDescription = item.title,
                tint = RiseFitEmeraldDark,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "$categoryLabel • COCOK ${item.matchPercent}%",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = RiseFitEmeraldDark
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            color = RiseFitTextPrimary,
            maxLines = 2
        )
        Spacer(modifier = Modifier.height(6.dp))
        val detailText = if (isMeal) {
            "${item.caloriesKkal} kkal • ${item.nutritionTag} • ${item.durationMinutes} menit"
        } else {
            "${item.durationMinutes} menit • ${item.intensityLabel}"
        }
        Text(
            text = detailText,
            style = MaterialTheme.typography.bodyMedium,
            color = RiseFitTextSecondary,
            fontSize = 12.sp
        )
    }
}

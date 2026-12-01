package com.risefit.app.ui.screens.auth

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.risefit.app.domain.model.GoalType
import com.risefit.app.ui.components.RiseFitCard
import com.risefit.app.ui.components.RiseFitCoralButton
import com.risefit.app.ui.components.RiseFitInputField
import com.risefit.app.ui.theme.RiseFitBackground
import com.risefit.app.ui.theme.RiseFitCardBorder
import com.risefit.app.ui.theme.RiseFitCoral
import com.risefit.app.ui.theme.RiseFitEmeraldDark
import com.risefit.app.ui.theme.RiseFitEmeraldLight
import com.risefit.app.ui.theme.RiseFitSurface
import com.risefit.app.ui.theme.RiseFitTextPrimary
import com.risefit.app.ui.theme.RiseFitTextSecondary
import com.risefit.app.ui.viewmodel.AuthViewModel
import kotlin.math.roundToInt

@Composable
fun BodyGoalSetupScreen(
    viewModel: AuthViewModel,
    onSetupComplete: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RiseFitBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Kenali tubuh dan tujuanmu",
            style = MaterialTheme.typography.headlineLarge,
            color = RiseFitTextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Data ini membantu Knowledge-Based System RiseFit menyusun rekomendasi makanan dan olahraga yang lebih relevan.",
            style = MaterialTheme.typography.bodyMedium,
            color = RiseFitTextSecondary
        )
        Spacer(modifier = Modifier.height(14.dp))

        LinearProgressIndicator(
            progress = { 0.72f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = RiseFitCoral,
            trackColor = RiseFitCardBorder
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Data kamu tersimpan aman dan dapat diperbarui kapan saja.",
            style = MaterialTheme.typography.labelMedium,
            color = RiseFitTextSecondary
        )
        Spacer(modifier = Modifier.height(16.dp))

        RiseFitCard {
            RiseFitInputField(
                label = "Umur",
                value = state.setupAge,
                onValueChange = viewModel::updateSetupAge,
                placeholder = "29",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Gender",
                style = MaterialTheme.typography.labelMedium,
                color = RiseFitTextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("Laki-laki", "Perempuan").forEach { gender ->
                    val selected = state.setupGender == gender
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.updateSetupGender(gender) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) RiseFitEmeraldLight else RiseFitSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) RiseFitEmeraldDark else RiseFitCardBorder
                        )
                    ) {
                        Box(modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp)) {
                            Text(
                                text = gender,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) RiseFitEmeraldDark else RiseFitTextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            RiseFitInputField(
                label = "Tinggi badan (cm)",
                value = state.setupHeightCm,
                onValueChange = viewModel::updateSetupHeight,
                placeholder = "174",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(12.dp))

            RiseFitInputField(
                label = "Berat badan saat ini (kg)",
                value = state.setupWeightKg,
                onValueChange = viewModel::updateSetupWeight,
                placeholder = "74",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Target awal yang aman: ${state.recommendedTargetKg.roundToInt()} kg dalam 12–16 minggu.",
                style = MaterialTheme.typography.bodyMedium,
                color = RiseFitTextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Tujuan tubuh",
                style = MaterialTheme.typography.labelMedium,
                color = RiseFitTextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            val goals = GoalType.entries
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (row in goals.chunked(2)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { goal ->
                            val selected = state.setupGoal == goal
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.updateSetupGoal(goal) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) RiseFitEmeraldLight else RiseFitSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) RiseFitEmeraldDark else RiseFitCardBorder
                                )
                            ) {
                                Text(
                                    text = goal.label,
                                    modifier = Modifier.padding(12.dp),
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) RiseFitEmeraldDark else RiseFitTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        RiseFitCoralButton(
            text = if (state.isLoading) "Menyimpan..." else "Simpan & lihat rekomendasi",
            onClick = { viewModel.completeOnboarding(onSetupComplete) },
            enabled = !state.isLoading
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Data ini akan membantu menyusun rekomendasi makanan dan olahraga yang lebih relevan.",
            style = MaterialTheme.typography.bodyMedium,
            color = RiseFitTextSecondary
        )
    }
}

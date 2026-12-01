package com.risefit.app.ui.screens.progress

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.risefit.app.data.local.WorkoutLogEntity
import com.risefit.app.domain.engine.HealthCalculator
import com.risefit.app.ui.components.RiseFitCard
import com.risefit.app.ui.components.RiseFitCoralButton
import com.risefit.app.ui.components.RiseFitInputField
import com.risefit.app.ui.components.WeightTrendChart
import com.risefit.app.ui.theme.RiseFitBackground
import com.risefit.app.ui.theme.RiseFitCardBorder
import com.risefit.app.ui.theme.RiseFitCoral
import com.risefit.app.ui.theme.RiseFitEmeraldDark
import com.risefit.app.ui.theme.RiseFitEmeraldLight
import com.risefit.app.ui.theme.RiseFitSurface
import com.risefit.app.ui.theme.RiseFitTextPrimary
import com.risefit.app.ui.theme.RiseFitTextSecondary
import com.risefit.app.ui.theme.RiseFitTextMuted
import com.risefit.app.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    val user = state.user ?: return
    val analysis = state.progressAnalysis

    var selectedTimeframe by remember { mutableStateOf("12 minggu terakhir") }
    var timeframeExpanded by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RiseFitBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Progress",
            style = MaterialTheme.typography.headlineLarge,
            color = RiseFitTextPrimary
        )

        // User summary pill
        RiseFitCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(RiseFitEmeraldLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonOutline,
                        contentDescription = null,
                        tint = RiseFitEmeraldDark
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "${user.firstName} ${user.lastName}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Menuju ${user.targetWeightKg.roundToInt()} kg",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Text(
            text = "Catat manual, lihat pola, dan evaluasi tanpa menghakimi diri.",
            style = MaterialTheme.typography.bodyMedium,
            color = RiseFitTextSecondary
        )

        // Filter & + Tambah progress
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { timeframeExpanded = true },
                    shape = RoundedCornerShape(24.dp),
                    color = RiseFitSurface,
                    border = BorderStroke(1.dp, RiseFitCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedTimeframe,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = RiseFitTextPrimary
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                }
                DropdownMenu(
                    expanded = timeframeExpanded,
                    onDismissRequest = { timeframeExpanded = false }
                ) {
                    listOf("4 minggu terakhir", "12 minggu terakhir", "Semua waktu").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                selectedTimeframe = option
                                timeframeExpanded = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RiseFitCoral),
                modifier = Modifier.height(46.dp)
            ) {
                Text(
                    text = "+ Tambah progress",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }

        // 2x2 Summary Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatGridCard(
                label = "Berat awal",
                value = "${HealthCalculator.formatDecimal(analysis?.initialWeight ?: user.initialWeightKg)} kg",
                modifier = Modifier.weight(1f)
            )
            StatGridCard(
                label = "Berat terbaru",
                value = "${HealthCalculator.formatDecimal(analysis?.latestWeight ?: user.currentWeightKg)} kg",
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val delta = analysis?.deltaKg ?: 0f
            StatGridCard(
                label = "Perubahan",
                value = "${HealthCalculator.formatDecimal(delta)} kg",
                modifier = Modifier.weight(1f)
            )
            StatGridCard(
                label = "Menuju target",
                value = "${analysis?.progressPercent ?: 0}%",
                modifier = Modifier.weight(1f)
            )
        }

        // Weight Trend Chart
        RiseFitCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tren berat badan", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Target ${user.targetWeightKg.roundToInt()} kg",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RiseFitCoral
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            WeightTrendChart(
                logs = state.weightLogs,
                targetWeightKg = user.targetWeightKg
            )
        }

        // Deteksi Gerakan Kamera (AI Pose Detection)
        RiseFitCard {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Deteksi Gerakan Kamera", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${state.workoutLogs.size} sesi",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RiseFitEmeraldDark
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (state.workoutLogs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                            .background(RiseFitSurface, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "📷",
                                fontSize = 48.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Belum ada deteksi gerakan",
                                style = MaterialTheme.typography.bodyMedium,
                                color = RiseFitTextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Buka menu Program → Deteksi Olahraga untuk mulai mencatat gerakan Anda.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RiseFitTextMuted,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                } else {
                    // Summary by exercise type
                    val exerciseSummary = state.workoutLogs.groupBy { it.exerciseName }
                        .map { (name, logs) ->
                            val totalReps = logs.sumOf { it.repsOrMinutes }
                            val lastLog = logs.maxByOrNull { it.dateMillis }
                            ExerciseProgressItem(
                                name = name,
                                totalReps = totalReps,
                                sessions = logs.size,
                                lastDate = lastLog?.dateMillis ?: 0
                            )
                        }
                        .sortedByDescending { it.totalReps }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        exerciseSummary.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(RiseFitEmeraldLight, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = exerciseIcon(item.name),
                                        fontSize = 18.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = RiseFitTextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${item.totalReps} rep • ${item.sessions} sesi • ${formatDate(item.lastDate)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RiseFitTextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = "${item.totalReps} rep",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RiseFitEmeraldDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (item != exerciseSummary.last()) {
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }
        }

        // Analisis minggu ini
        RiseFitCard {
            Text("Analisis minggu ini", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = analysis?.weeklyAnalysis ?: "Mulai catat berat dan latihan untuk melihat analisis.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Evaluasi berikutnya
        RiseFitCard {
            Text("Evaluasi berikutnya", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = analysis?.nextEvaluation ?: "",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Butuh semangat? Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = RiseFitCoral
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Butuh semangat?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Perubahan kecil yang konsisten akan terasa besar.",
                    color = Color.White.copy(alpha = 0.95f),
                    fontSize = 13.sp
                )
            }
        }
    }

    if (showAddDialog) {
        AddProgressDialog(
            defaultWeight = user.currentWeightKg,
            onDismiss = { showAddDialog = false },
            onSave = { dateMillis, dateLabel, weightKg, notes ->
                viewModel.addWeightProgress(dateMillis, dateLabel, weightKg, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun StatGridCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    RiseFitCard(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = RiseFitTextPrimary
        )
    }
}

@Composable
private fun AddProgressDialog(
    defaultWeight: Float,
    onDismiss: () -> Unit,
    onSave: (Long, String, Float, String) -> Unit
) {
    val todayLabel = remember {
        SimpleDateFormat("d MMMM yyyy", Locale("id", "ID")).format(Date())
    }
    var dateText by remember { mutableStateOf(todayLabel) }
    var weightText by remember { mutableStateOf(HealthCalculator.formatDecimal(defaultWeight).replace(",", ".")) }
    var notesText by remember { mutableStateOf("Energi lebih stabil, latihan 3× minggu ini.") }

    Dialog(onDismissRequest = onDismiss) {
        RiseFitCard {
            Text(
                text = "Catat progress hari ini",
                style = MaterialTheme.typography.headlineMedium,
                color = RiseFitTextPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))

            RiseFitInputField(
                label = "Tanggal",
                value = dateText,
                onValueChange = { dateText = it }
            )
            Spacer(modifier = Modifier.height(12.dp))

            RiseFitInputField(
                label = "Berat (kg)",
                value = weightText,
                onValueChange = { weightText = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Spacer(modifier = Modifier.height(12.dp))

            RiseFitInputField(
                label = "Catatan",
                value = notesText,
                onValueChange = { notesText = it },
                singleLine = false
            )
            Spacer(modifier = Modifier.height(18.dp))

            RiseFitCoralButton(
                text = "Simpan catatan",
                onClick = {
                    val parsedWeight = weightText.replace(",", ".").toFloatOrNull() ?: defaultWeight
                    onSave(System.currentTimeMillis(), dateText, parsedWeight, notesText)
                }
            )
        }
    }
}

/**
 * Model ringkas untuk menampilkan progres deteksi gerakan per jenis olahraga.
 */
private data class ExerciseProgressItem(
    val name: String,
    val totalReps: Int,
    val sessions: Int,
    val lastDate: Long
)

/**
 * Mengembalikan emoji ikon berdasarkan nama olahraga.
 */
private fun exerciseIcon(name: String): String {
    return when (name.lowercase()) {
        "squat jump" -> "🦘"
        "push-up" -> "💪"
        "jumping jack" -> "🤸"
        "sit-up" -> "🏋️"
        "lunge" -> "🦵"
        else -> "🏃"
    }
}

/**
 * Format tanggal dalam Bahasa Indonesia (contoh: 23 Sep 2026).
 */
private fun formatDate(millis: Long): String {
    return SimpleDateFormat("d MMM yyyy", Locale("id", "ID")).format(Date(millis))
}

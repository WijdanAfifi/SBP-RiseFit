package com.risefit.app.ui.screens.profile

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.risefit.app.domain.engine.HealthCalculator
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
import com.risefit.app.ui.theme.RiseFitTealButton
import com.risefit.app.ui.theme.RiseFitTextPrimary
import com.risefit.app.ui.theme.RiseFitTextSecondary
import com.risefit.app.ui.viewmodel.MainViewModel
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    onLoggedOut: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val user = state.user ?: return

    var fullName by remember(user) { mutableStateOf("${user.firstName} ${user.lastName}".trim()) }
    var email by remember(user) { mutableStateOf(user.email) }
    var age by remember(user) { mutableStateOf(user.age.toString()) }
    var gender by remember(user) { mutableStateOf(user.gender) }
    var heightCm by remember(user) { mutableStateOf(user.heightCm.roundToInt().toString()) }
    var currentWeight by remember(user) { mutableStateOf(user.currentWeightKg.roundToInt().toString()) }
    var targetWeight by remember(user) { mutableStateOf(user.targetWeightKg.roundToInt().toString()) }
    var goal by remember(user) { mutableStateOf(user.goal) }

    var genderExpanded by remember { mutableStateOf(false) }
    var goalExpanded by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var savedBanner by remember { mutableStateOf(false) }

    val totalLogs = state.weightLogs.size + state.workoutLogs.size
    val deltaKg = state.progressAnalysis?.deltaKg ?: 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RiseFitBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Profil & Pengaturan",
            style = MaterialTheme.typography.headlineLarge,
            color = RiseFitTextPrimary
        )
        Text(
            text = "Perbarui data agar rekomendasi tetap sesuai kondisimu.",
            style = MaterialTheme.typography.bodyMedium,
            color = RiseFitTextSecondary
        )

        // Profile Header Card
        RiseFitCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(RiseFitEmeraldLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonOutline,
                        contentDescription = null,
                        tint = RiseFitEmeraldDark,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "${user.firstName} ${user.lastName}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(text = user.email, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Menuju ${user.targetWeightKg.roundToInt()} kg",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RiseFitTextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RiseFitEmeraldLight
            ) {
                Text(
                    text = "Aktif sejak ${user.activeSinceLabel}",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RiseFitEmeraldDark
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileStatBox(value = "12", label = "minggu", modifier = Modifier.weight(1f))
                ProfileStatBox(
                    value = HealthCalculator.formatDecimal(deltaKg),
                    label = "kg",
                    modifier = Modifier.weight(1f)
                )
                ProfileStatBox(value = "$totalLogs", label = "catatan", modifier = Modifier.weight(1f))
            }
        }

        // Data pribadi
        RiseFitCard {
            Text("Data pribadi", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            RiseFitInputField(
                label = "Nama lengkap",
                value = fullName,
                onValueChange = { fullName = it }
            )
            Spacer(modifier = Modifier.height(10.dp))
            RiseFitInputField(
                label = "Email",
                value = email,
                onValueChange = { email = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RiseFitInputField(
                    label = "Umur",
                    value = age,
                    onValueChange = { age = it.filter { c -> c.isDigit() } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gender",
                        style = MaterialTheme.typography.labelMedium,
                        color = RiseFitTextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { genderExpanded = true },
                            shape = RoundedCornerShape(12.dp),
                            color = RiseFitSurface,
                            border = BorderStroke(1.dp, RiseFitCardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 15.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(gender, fontSize = 14.sp, color = RiseFitTextPrimary)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        }
                        DropdownMenu(
                            expanded = genderExpanded,
                            onDismissRequest = { genderExpanded = false }
                        ) {
                            listOf("Laki-laki", "Perempuan").forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        gender = item
                                        genderExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Data kebugaran & tujuan
        RiseFitCard {
            Text("Data kebugaran & tujuan", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            RiseFitInputField(
                label = "Tinggi badan (cm)",
                value = heightCm,
                onValueChange = { heightCm = it.filter { c -> c.isDigit() || c == '.' } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RiseFitInputField(
                    label = "Berat saat ini (kg)",
                    value = currentWeight,
                    onValueChange = { currentWeight = it.filter { c -> c.isDigit() || c == '.' } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                RiseFitInputField(
                    label = "Target berat (kg)",
                    value = targetWeight,
                    onValueChange = { targetWeight = it.filter { c -> c.isDigit() || c == '.' } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tujuan utama",
                style = MaterialTheme.typography.labelMedium,
                color = RiseFitTextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { goalExpanded = true },
                    shape = RoundedCornerShape(12.dp),
                    color = RiseFitSurface,
                    border = BorderStroke(1.dp, RiseFitCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(goal, fontSize = 14.sp, color = RiseFitTextPrimary)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                }
                DropdownMenu(
                    expanded = goalExpanded,
                    onDismissRequest = { goalExpanded = false }
                ) {
                    GoalType.entries.forEach { g ->
                        DropdownMenuItem(
                            text = { Text(g.label) },
                            onClick = {
                                goal = g.label
                                goalExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Perubahan data akan memperbarui aturan rekomendasi makanan dan olahraga berikutnya.",
                style = MaterialTheme.typography.bodyMedium
            )

            if (savedBanner) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Perubahan berhasil disimpan!",
                    color = RiseFitEmeraldDark,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            RiseFitCoralButton(
                text = "Simpan perubahan",
                onClick = {
                    viewModel.updateProfile(
                        fullName = fullName,
                        email = email,
                        age = age.toIntOrNull() ?: user.age,
                        gender = gender,
                        heightCm = heightCm.toFloatOrNull() ?: user.heightCm,
                        currentWeightKg = currentWeight.toFloatOrNull() ?: user.currentWeightKg,
                        targetWeightKg = targetWeight.toFloatOrNull() ?: user.targetWeightKg,
                        goal = goal
                    )
                    savedBanner = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    fullName = "${user.firstName} ${user.lastName}".trim()
                    age = user.age.toString()
                    gender = user.gender
                    heightCm = user.heightCm.roundToInt().toString()
                    currentWeight = user.currentWeightKg.roundToInt().toString()
                    targetWeight = user.targetWeightKg.roundToInt().toString()
                    goal = user.goal
                    savedBanner = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, RiseFitCardBorder)
            ) {
                Text("Batal", color = RiseFitTextPrimary, fontWeight = FontWeight.SemiBold)
            }
        }

        // Privasi data
        RiseFitCard {
            Text("Privasi data", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Kelola atau hapus data kesehatan dan riwayat progresmu.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Kelola data →",
                color = RiseFitCoral,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                modifier = Modifier.clickable { showClearDataDialog = true }
            )
        }

        // Keluar dari akun
        Button(
            onClick = { showLogoutDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE95D5D))
        ) {
            Text("Keluar dari akun", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }

    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            title = { Text("Hapus riwayat kesehatan?") },
            text = { Text("Semua catatan berat badan dan riwayat latihan akan dihapus dari perangkat ini.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearHealthHistory()
                    showClearDataDialog = false
                }) {
                    Text("Hapus", color = RiseFitCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showLogoutDialog) {
        Dialog(onDismissRequest = { showLogoutDialog = false }) {
            RiseFitCard {
                Text(
                    text = "Serius mau keluar?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = RiseFitTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            showLogoutDialog = false
                            viewModel.logout(onLoggedOut)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(23.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RiseFitCoral)
                    ) {
                        Text("Logout", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { showLogoutDialog = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(23.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RiseFitTealButton)
                    ) {
                        Text("Back", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = RiseFitBackground,
        border = BorderStroke(1.dp, RiseFitCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = RiseFitTextPrimary
            )
            Text(
                text = label,
                fontSize = 12.sp,
                color = RiseFitTextSecondary
            )
        }
    }
}

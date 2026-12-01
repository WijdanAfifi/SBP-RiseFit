package com.risefit.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.risefit.app.ui.components.RiseFitBrandHeader
import com.risefit.app.ui.components.RiseFitCoralButton
import com.risefit.app.ui.components.RiseFitInputField
import com.risefit.app.ui.theme.RiseFitBackground
import com.risefit.app.ui.theme.RiseFitCoral
import com.risefit.app.ui.theme.RiseFitEmeraldDark
import com.risefit.app.ui.theme.RiseFitTealHeader
import com.risefit.app.ui.theme.RiseFitTextPrimary
import com.risefit.app.ui.theme.RiseFitTextSecondary
import com.risefit.app.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RiseFitBackground)
            .verticalScroll(rememberScrollState())
    ) {
        RiseFitBrandHeader()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(RiseFitTealHeader)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "MULAI PERJALANANMU",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Lebih kuat, lebih sehat, satu langkah setiap hari.",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 30.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Rekomendasi personal yang realistis untuk pola makan, olahraga, dan progresmu.",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Selamat Datang Kembali",
                style = MaterialTheme.typography.headlineMedium,
                color = RiseFitTextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Masuk untuk melanjutkan progres sehatmu bersama RiseFit.",
                style = MaterialTheme.typography.bodyMedium,
                color = RiseFitTextSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))

            RiseFitInputField(
                label = "Email",
                value = state.loginEmail,
                onValueChange = viewModel::updateLoginEmail,
                placeholder = "jaskiaafifi@gmail.com",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            Spacer(modifier = Modifier.height(14.dp))

            RiseFitInputField(
                label = "Kata sandi",
                value = state.loginPassword,
                onValueChange = viewModel::updateLoginPassword,
                placeholder = "••••••••••",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation()
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { viewModel.updateRememberMe(!state.rememberMe) }
                ) {
                    Checkbox(
                        checked = state.rememberMe,
                        onCheckedChange = viewModel::updateRememberMe,
                        colors = CheckboxDefaults.colors(checkedColor = RiseFitEmeraldDark)
                    )
                    Text(
                        text = "Ingat saya",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RiseFitTextSecondary
                    )
                }

                Text(
                    text = "Lupa kata sandi?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RiseFitEmeraldDark,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable {
                        // Offline demo helper
                    }
                )
            }

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.errorMessage!!,
                    color = RiseFitCoral,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
            if (state.infoMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.infoMessage!!,
                    color = RiseFitEmeraldDark,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            RiseFitCoralButton(
                text = if (state.isLoading) "Memproses..." else "Masuk ke RiseFit",
                onClick = { viewModel.login(onLoginSuccess) },
                enabled = !state.isLoading
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Belum punya akun? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RiseFitTextSecondary
                )
                Text(
                    text = "Daftar sekarang",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RiseFitEmeraldDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        viewModel.clearMessages()
                        onNavigateToRegister()
                    }
                )
            }
        }
    }
}

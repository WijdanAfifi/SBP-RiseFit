package com.risefit.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.risefit.app.ui.components.RiseFitBrandHeader
import com.risefit.app.ui.components.RiseFitCoralButton
import com.risefit.app.ui.components.RiseFitInputField
import com.risefit.app.ui.theme.RiseFitBackground
import com.risefit.app.ui.theme.RiseFitCoral
import com.risefit.app.ui.theme.RiseFitEmeraldDark
import com.risefit.app.ui.theme.RiseFitTextPrimary
import com.risefit.app.ui.theme.RiseFitTextSecondary
import com.risefit.app.ui.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToSetup: () -> Unit,
    onBackToLogin: () -> Unit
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
                .padding(20.dp)
        ) {
            Text(
                text = "Buat Akun RiseFit",
                style = MaterialTheme.typography.headlineLarge,
                color = RiseFitTextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tak perlu sempurna. Mulai dari data sederhana, lalu tumbuh dengan ritmemu.",
                style = MaterialTheme.typography.bodyMedium,
                color = RiseFitTextSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))

            RiseFitInputField(
                label = "Nama Depan",
                value = state.regFirstName,
                onValueChange = viewModel::updateRegFirstName,
                placeholder = "Jaskia"
            )
            Spacer(modifier = Modifier.height(14.dp))

            RiseFitInputField(
                label = "Nama Belakang",
                value = state.regLastName,
                onValueChange = viewModel::updateRegLastName,
                placeholder = "Afifi"
            )
            Spacer(modifier = Modifier.height(14.dp))

            RiseFitInputField(
                label = "Email",
                value = state.regEmail,
                onValueChange = viewModel::updateRegEmail,
                placeholder = "jaskiaafifi@gmail.com",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            Spacer(modifier = Modifier.height(14.dp))

            RiseFitInputField(
                label = "Kata sandi",
                value = state.regPassword,
                onValueChange = viewModel::updateRegPassword,
                placeholder = "Minimal 6 karakter",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation()
            )

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = state.errorMessage!!,
                    color = RiseFitCoral,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            RiseFitCoralButton(
                text = "Buat Akun",
                onClick = { viewModel.validateRegistration(onNavigateToSetup) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row {
                Text(
                    text = "Sudah punya akun? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RiseFitTextSecondary
                )
                Text(
                    text = "Masuk",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RiseFitEmeraldDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onBackToLogin() }
                )
            }
        }
    }
}

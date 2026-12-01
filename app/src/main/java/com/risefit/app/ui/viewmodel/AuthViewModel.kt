package com.risefit.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.risefit.app.data.local.UserProfileEntity
import com.risefit.app.data.repository.RiseFitRepository
import com.risefit.app.domain.engine.HealthCalculator
import com.risefit.app.domain.model.GoalType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val loginEmail: String = "jaskiaafifi@gmail.com",
    val loginPassword: String = "risefit123",
    val rememberMe: Boolean = true,
    val regFirstName: String = "",
    val regLastName: String = "",
    val regEmail: String = "",
    val regPassword: String = "",
    val setupAge: String = "29",
    val setupGender: String = "Laki-laki",
    val setupHeightCm: String = "174",
    val setupWeightKg: String = "74",
    val setupGoal: GoalType = GoalType.LOSE_WEIGHT,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isLoading: Boolean = false
) {
    val recommendedTargetKg: Float
        get() {
            val h = setupHeightCm.toFloatOrNull() ?: 174f
            val w = setupWeightKg.toFloatOrNull() ?: 74f
            return HealthCalculator.recommendSafeTargetWeight(w, h, setupGoal)
        }
}

class AuthViewModel(private val repository: RiseFitRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun updateLoginEmail(value: String) = _uiState.update { it.copy(loginEmail = value, errorMessage = null) }
    fun updateLoginPassword(value: String) = _uiState.update { it.copy(loginPassword = value, errorMessage = null) }
    fun updateRememberMe(value: Boolean) = _uiState.update { it.copy(rememberMe = value) }

    fun updateRegFirstName(value: String) = _uiState.update { it.copy(regFirstName = value, errorMessage = null) }
    fun updateRegLastName(value: String) = _uiState.update { it.copy(regLastName = value, errorMessage = null) }
    fun updateRegEmail(value: String) = _uiState.update { it.copy(regEmail = value, errorMessage = null) }
    fun updateRegPassword(value: String) = _uiState.update { it.copy(regPassword = value, errorMessage = null) }

    fun updateSetupAge(value: String) = _uiState.update { it.copy(setupAge = value.filter { c -> c.isDigit() }) }
    fun updateSetupGender(value: String) = _uiState.update { it.copy(setupGender = value) }
    fun updateSetupHeight(value: String) = _uiState.update { it.copy(setupHeightCm = value.filter { c -> c.isDigit() || c == '.' }) }
    fun updateSetupWeight(value: String) = _uiState.update { it.copy(setupWeightKg = value.filter { c -> c.isDigit() || c == '.' }) }
    fun updateSetupGoal(value: GoalType) = _uiState.update { it.copy(setupGoal = value) }

    fun clearMessages() = _uiState.update { it.copy(errorMessage = null, infoMessage = null) }

    fun login(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.loginEmail.isBlank() || state.loginPassword.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email dan kata sandi wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.login(state.loginEmail, state.loginPassword, state.rememberMe)
            _uiState.update { it.copy(isLoading = false) }
            result.onSuccess {
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Gagal masuk.") }
            }
        }
    }

    fun validateRegistration(onValid: () -> Unit) {
        val state = _uiState.value
        if (state.regFirstName.isBlank() || state.regEmail.isBlank() || state.regPassword.length < 6) {
            _uiState.update { it.copy(errorMessage = "Lengkapi nama, email valid, dan kata sandi minimal 6 karakter.") }
            return
        }
        onValid()
    }

    fun completeOnboarding(onComplete: () -> Unit) {
        val state = _uiState.value
        val age = state.setupAge.toIntOrNull() ?: 25
        val height = state.setupHeightCm.toFloatOrNull() ?: 170f
        val weight = state.setupWeightKg.toFloatOrNull() ?: 65f
        val target = state.recommendedTargetKg

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val newUser = UserProfileEntity(
                email = state.regEmail.trim(),
                firstName = state.regFirstName.trim(),
                lastName = state.regLastName.trim(),
                passwordHash = state.regPassword,
                age = age,
                gender = state.setupGender,
                heightCm = height,
                currentWeightKg = weight,
                initialWeightKg = weight,
                targetWeightKg = target,
                goal = state.setupGoal.label
            )
            repository.registerAndSetupUser(newUser)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    loginEmail = newUser.email,
                    loginPassword = newUser.passwordHash,
                    infoMessage = "Akun berhasil dibuat! Silakan masuk."
                )
            }
            onComplete()
        }
    }

    class Factory(private val repository: RiseFitRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(repository) as T
        }
    }
}

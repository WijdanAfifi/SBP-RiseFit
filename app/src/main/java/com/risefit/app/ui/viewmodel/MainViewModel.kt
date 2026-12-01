package com.risefit.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.risefit.app.data.local.DailyFocusEntity
import com.risefit.app.data.local.FoodEntity
import com.risefit.app.data.local.UserProfileEntity
import com.risefit.app.data.local.WeightLogEntity
import com.risefit.app.data.local.WorkoutLogEntity
import com.risefit.app.data.repository.RiseFitRepository
import com.risefit.app.domain.engine.HealthCalculator
import com.risefit.app.domain.engine.KnowledgeBasedEngine
import com.risefit.app.domain.model.DietStrategy
import com.risefit.app.domain.model.FoodRecommendation
import com.risefit.app.domain.model.MealTime
import com.risefit.app.domain.model.ProgramItem
import com.risefit.app.domain.model.WeightTrendAnalysis
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val user: UserProfileEntity? = null,
    val bmi: Float = 0f,
    val weightLogs: List<WeightLogEntity> = emptyList(),
    val workoutLogs: List<WorkoutLogEntity> = emptyList(),
    val dailyFocus: List<DailyFocusEntity> = emptyList(),
    val recommendations: List<ProgramItem> = emptyList(),
    val ruleExplanation: String = "",
    val progressAnalysis: WeightTrendAnalysis? = null,
    // KBS Food Recommendations grouped by meal time.
    val foodRecommendations: Map<MealTime, List<FoodRecommendation>> = emptyMap(),
    val dietStrategy: DietStrategy? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(private val repository: RiseFitRepository) : ViewModel() {

    private val currentEmailFlow = MutableStateFlow("")

    // Cache makanan terbaru dari DB untuk digunakan saat shuffle.
    private var cachedAllFoods: List<FoodEntity> = emptyList()

    // Shuffled food recommendations per meal time (untuk tombol Acak Ulang Menu).
    private val _shuffledFoodRecommendations =
        MutableStateFlow<Map<MealTime, List<FoodRecommendation>>>(emptyMap())
    val shuffledFoodRecommendations: StateFlow<Map<MealTime, List<FoodRecommendation>>> =
        _shuffledFoodRecommendations.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAllFoods().collect { foods ->
                cachedAllFoods = foods
            }
        }
    }

    val uiState: StateFlow<MainUiState> = repository.sessionFlow
        .flatMapLatest { session ->
            val email = session.userEmail
            if (!session.isLoggedIn || email.isBlank()) {
                flowOf(MainUiState())
            } else {
                currentEmailFlow.value = email
                combine(
                    repository.observeUser(email),
                    repository.observeWeightLogs(email),
                    repository.observeWorkoutLogs(email),
                    repository.observeDailyFocus(email),
                    repository.observeAllFoods()
                ) { user, weights, workouts, focus, allFoods ->
                    if (user == null) {
                        MainUiState()
                    } else {
                        val bmi = HealthCalculator.calculateBmi(user.currentWeightKg, user.heightCm)
                        val recs = KnowledgeBasedEngine.getRecommendations(user)
                        val explanation = KnowledgeBasedEngine.buildRuleExplanation(user)
                        val analysis = HealthCalculator.analyzeProgress(user, weights, workouts)
                        val dietStrategy = KnowledgeBasedEngine.getDietStrategy(user)

                        // KBS Forward Chaining: dapatkan rekomendasi makanan untuk setiap waktu makan.
                        val foodRecs = MealTime.entries.associateWith { mealTime ->
                            KnowledgeBasedEngine.getFoodRecommendations(
                                user = user,
                                allFoods = allFoods,
                                mealTime = mealTime
                            )
                        }

                        MainUiState(
                            user = user,
                            bmi = bmi,
                            weightLogs = weights,
                            workoutLogs = workouts,
                            dailyFocus = focus,
                            recommendations = recs,
                            ruleExplanation = explanation,
                            progressAnalysis = analysis,
                            foodRecommendations = foodRecs,
                            dietStrategy = dietStrategy
                        )
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainUiState()
        )

    fun toggleDailyFocus(item: DailyFocusEntity) {
        viewModelScope.launch {
            repository.toggleDailyFocus(item.id, !item.isCompleted)
        }
    }

    fun addWeightProgress(dateMillis: Long, dateLabel: String, weightKg: Float, notes: String) {
        val email = uiState.value.user?.email ?: return
        viewModelScope.launch {
            repository.addWeightLog(email, dateMillis, dateLabel, weightKg, notes)
        }
    }

    fun saveAiWorkoutSession(exerciseName: String, reps: Int) {
        val email = uiState.value.user?.email ?: return
        if (reps <= 0) return
        viewModelScope.launch {
            repository.addWorkoutLog(email, exerciseName, reps, isAiDetected = true)
        }
    }

    /**
     * Dapatkan rekomendasi KBS untuk waktu makan tertentu. Prioritaskan hasil
     * shuffle jika ada, jika tidak gunakan hasil harian dari uiState.
     */
    fun getFoodRecommendationsFor(mealTime: MealTime): List<FoodRecommendation> {
        return shuffledFoodRecommendations.value[mealTime]
            ?: uiState.value.foodRecommendations[mealTime]
            ?: emptyList()
    }

    /**
     * Acak ulang (shuffle) menu untuk waktu makan tertentu sesuai aturan KBS
     * yang berlaku, menghasilkan variasi instan tanpa monoton.
     */
    fun shuffleFoods(mealTime: MealTime) {
        val user = uiState.value.user ?: return
        val shuffled = KnowledgeBasedEngine.shuffleFoodRecommendations(
            user = user,
            allFoods = cachedAllFoods,
            mealTime = mealTime
        )
        val current = _shuffledFoodRecommendations.value
        _shuffledFoodRecommendations.value = current + (mealTime to shuffled)
    }

    fun updateProfile(
        fullName: String,
        email: String,
        age: Int,
        gender: String,
        heightCm: Float,
        currentWeightKg: Float,
        targetWeightKg: Float,
        goal: String
    ) {
        val current = uiState.value.user ?: return
        val parts = fullName.trim().split(" ", limit = 2)
        val firstName = parts.getOrNull(0) ?: current.firstName
        val lastName = parts.getOrNull(1) ?: ""
        viewModelScope.launch {
            repository.updateUserProfile(
                current.copy(
                    firstName = firstName,
                    lastName = lastName,
                    age = age,
                    gender = gender,
                    heightCm = heightCm,
                    currentWeightKg = currentWeightKg,
                    targetWeightKg = targetWeightKg,
                    goal = goal
                )
            )
        }
    }

    fun clearHealthHistory() {
        val email = uiState.value.user?.email ?: return
        viewModelScope.launch {
            repository.clearHealthHistory(email)
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onLoggedOut()
        }
    }

    class Factory(private val repository: RiseFitRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}

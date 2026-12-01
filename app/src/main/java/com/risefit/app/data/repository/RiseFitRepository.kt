package com.risefit.app.data.repository

import com.risefit.app.data.local.DailyFocusDao
import com.risefit.app.data.local.DailyFocusEntity
import com.risefit.app.data.local.FoodDao
import com.risefit.app.data.local.FoodEntity
import com.risefit.app.data.local.RiseFitDatabase
import com.risefit.app.data.local.SessionPreferences
import com.risefit.app.data.local.SessionState
import com.risefit.app.data.local.UserProfileDao
import com.risefit.app.data.local.UserProfileEntity
import com.risefit.app.data.local.WeightLogDao
import com.risefit.app.data.local.WeightLogEntity
import com.risefit.app.data.local.WorkoutLogDao
import com.risefit.app.data.local.WorkoutLogEntity
import kotlinx.coroutines.flow.Flow

class RiseFitRepository(
    private val db: RiseFitDatabase,
    private val sessionPreferences: SessionPreferences
) {
    private val userDao: UserProfileDao = db.userProfileDao()
    private val weightDao: WeightLogDao = db.weightLogDao()
    private val workoutDao: WorkoutLogDao = db.workoutLogDao()
    private val focusDao: DailyFocusDao = db.dailyFocusDao()
    private val foodDao: FoodDao = db.foodDao()

    val sessionFlow: Flow<SessionState> = sessionPreferences.sessionFlow

    fun observeUser(email: String): Flow<UserProfileEntity?> = userDao.observeUser(email)

    fun observeWeightLogs(email: String): Flow<List<WeightLogEntity>> = weightDao.observeWeightLogs(email)

    fun observeWorkoutLogs(email: String): Flow<List<WorkoutLogEntity>> = workoutDao.observeWorkoutLogs(email)

    fun observeDailyFocus(email: String): Flow<List<DailyFocusEntity>> = focusDao.observeDailyFocus(email)

    fun observeAllFoods(): Flow<List<FoodEntity>> = foodDao.observeAllFoods()

    suspend fun getFoodsByGoalAndMealTime(mealTime: String, goal: String): List<FoodEntity> =
        foodDao.getFoodsByGoalAndMealTime(mealTime, "%$goal%")

    suspend fun getUserByEmail(email: String): UserProfileEntity? = userDao.getUserByEmail(email)

    suspend fun registerAndSetupUser(user: UserProfileEntity) {
        userDao.upsertUser(user)
        val now = System.currentTimeMillis()
        weightDao.insertWeightLog(
            WeightLogEntity(
                userEmail = user.email,
                dateMillis = now,
                dateLabel = "Hari ini",
                weightKg = user.currentWeightKg,
                notes = "Catatan berat awal"
            )
        )
        focusDao.clearForUser(user.email)
        focusDao.insertAll(
            listOf(
                DailyFocusEntity(userEmail = user.email, orderIndex = 1, title = "Jalan cepat 30 menit"),
                DailyFocusEntity(userEmail = user.email, orderIndex = 2, title = "Protein di tiap makan"),
                DailyFocusEntity(userEmail = user.email, orderIndex = 3, title = "Minum 8 gelas air")
            )
        )
    }

    suspend fun updateUserProfile(user: UserProfileEntity) {
        userDao.updateUser(user)
    }

    suspend fun login(email: String, password: String, rememberMe: Boolean): Result<UserProfileEntity> {
        val user = userDao.getUserByEmail(email.trim())
            ?: return Result.failure(IllegalArgumentException("Email belum terdaftar."))
        if (user.passwordHash != password) {
            return Result.failure(IllegalArgumentException("Kata sandi salah."))
        }
        sessionPreferences.saveLoginSession(user.email, rememberMe)
        return Result.success(user)
    }

    suspend fun logout() {
        sessionPreferences.clearSession()
    }

    suspend fun addWeightLog(email: String, dateMillis: Long, dateLabel: String, weightKg: Float, notes: String) {
        weightDao.insertWeightLog(
            WeightLogEntity(
                userEmail = email,
                dateMillis = dateMillis,
                dateLabel = dateLabel,
                weightKg = weightKg,
                notes = notes
            )
        )
        val user = userDao.getUserByEmail(email)
        if (user != null) {
            userDao.updateUser(user.copy(currentWeightKg = weightKg))
        }
    }

    suspend fun addWorkoutLog(email: String, exerciseName: String, repsOrMinutes: Int, isAiDetected: Boolean) {
        workoutDao.insertWorkoutLog(
            WorkoutLogEntity(
                userEmail = email,
                dateMillis = System.currentTimeMillis(),
                exerciseName = exerciseName,
                repsOrMinutes = repsOrMinutes,
                isAiDetected = isAiDetected
            )
        )
    }

    suspend fun toggleDailyFocus(id: Long, completed: Boolean) {
        focusDao.setCompleted(id, completed)
    }

    suspend fun clearHealthHistory(email: String) {
        weightDao.clearWeightLogs(email)
        workoutDao.clearWorkoutLogs(email)
    }
}

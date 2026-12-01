package com.risefit.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE email = :email LIMIT 1")
    fun observeUser(email: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserProfileEntity)

    @Update
    suspend fun updateUser(user: UserProfileEntity)

    @Delete
    suspend fun deleteUser(user: UserProfileEntity)
}

@Dao
interface WeightLogDao {
    @Query("SELECT * FROM weight_logs WHERE userEmail = :email ORDER BY dateMillis ASC")
    fun observeWeightLogs(email: String): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(log: WeightLogEntity)

    @Query("DELETE FROM weight_logs WHERE userEmail = :email")
    suspend fun clearWeightLogs(email: String)
}

@Dao
interface WorkoutLogDao {
    @Query("SELECT * FROM workout_logs WHERE userEmail = :email ORDER BY dateMillis DESC")
    fun observeWorkoutLogs(email: String): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity)

    @Query("DELETE FROM workout_logs WHERE userEmail = :email")
    suspend fun clearWorkoutLogs(email: String)
}

@Dao
interface DailyFocusDao {
    @Query("SELECT * FROM daily_focus_items WHERE userEmail = :email ORDER BY orderIndex ASC")
    fun observeDailyFocus(email: String): Flow<List<DailyFocusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DailyFocusEntity>)

    @Query("UPDATE daily_focus_items SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)

    @Query("DELETE FROM daily_focus_items WHERE userEmail = :email")
    suspend fun clearForUser(email: String)
}

/**
 * DAO untuk FoodEntity. Mendukung Forward Chaining filter berdasarkan
 * goal pengguna dan kategori waktu makan.
 */
@Dao
interface FoodDao {
    @Query("SELECT * FROM foods")
    fun observeAllFoods(): Flow<List<FoodEntity>>

    /**
     * Forward Chaining: filter makanan yang cocok dengan goal dan waktu makan.
     * Goal dicek dengan LIKE (dengan wildcard % di sisi pemanggil) karena satu
     * makanan boleh cocok untuk beberapa goal (disimpan koma-separated).
     */
    @Query(
        "SELECT * FROM foods " +
        "WHERE mealTime = :mealTime " +
        "AND goal LIKE :goal " +
        "ORDER BY caloriesKkal ASC"
    )
    suspend fun getFoodsByGoalAndMealTime(mealTime: String, goal: String): List<FoodEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(foods: List<FoodEntity>)

    @Query("DELETE FROM foods")
    suspend fun clearAllFoods()
}

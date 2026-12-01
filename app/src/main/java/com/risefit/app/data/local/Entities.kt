package com.risefit.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey
    val email: String,
    val firstName: String,
    val lastName: String,
    val passwordHash: String,
    val age: Int,
    val gender: String, // "Laki-laki" or "Perempuan"
    val heightCm: Float,
    val currentWeightKg: Float,
    val initialWeightKg: Float,
    val targetWeightKg: Float,
    val goal: String, // "Menurunkan berat badan", "Membentuk otot", "Menambah berat badan", "Menjaga berat badan"
    val activeSinceLabel: String = "Oktober 2026"
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userEmail: String,
    val dateMillis: Long,
    val dateLabel: String,
    val weightKg: Float,
    val notes: String
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userEmail: String,
    val dateMillis: Long,
    val exerciseName: String,
    val repsOrMinutes: Int,
    val isAiDetected: Boolean
)

@Entity(tableName = "daily_focus_items")
data class DailyFocusEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userEmail: String,
    val orderIndex: Int,
    val title: String,
    val isCompleted: Boolean = false
)

/**
 * Entitas rekomendasi makanan lokal Indonesia untuk fitur Knowledge-Based Food Recommendation.
 *
 * Atribut KBS:
 * - mealTime: kategori waktu makan (Sarapan / Makan Siang / Makan Malam / Camilan)
 * - goal: tujuan kebugaran yang cocok (Weight Loss / Muscle Gain / Maintain)
 * - macroProfile: profil makro utama (Tinggi Protein / Rendah Karbo / Seimbang)
 * - caloriesKkal / proteinGram: estimasi nutrisi per porsi
 * - ruleTag: tag aturan KBS yang memicu rekomendasi ini (digunakan explainable recommendation)
 */
@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val mealTime: String, // "Sarapan", "Makan Siang", "Makan Malam", "Camilan"
    val goal: String, // "Weight Loss", "Muscle Gain", "Maintain" (koma-separated jika multi)
    val macroProfile: String, // "Tinggi Protein", "Rendah Karbo", "Seimbang"
    val caloriesKkal: Int,
    val proteinGram: Int,
    val carbsGram: Int,
    val fatGram: Int,
    val description: String,
    val ruleTag: String // contoh: "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
)

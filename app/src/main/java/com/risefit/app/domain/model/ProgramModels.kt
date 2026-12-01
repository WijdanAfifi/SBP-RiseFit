package com.risefit.app.domain.model

enum class GoalType(val label: String) {
    LOSE_WEIGHT("Menurunkan berat badan"),
    BUILD_MUSCLE("Membentuk otot"),
    GAIN_WEIGHT("Menambah berat badan"),
    MAINTAIN("Menjaga berat badan");

    companion object {
        fun fromLabel(label: String): GoalType =
            entries.find { it.label.equals(label, ignoreCase = true) } ?: LOSE_WEIGHT
    }
}

enum class BmiStatus(val label: String, val badgeText: String) {
    UNDERWEIGHT("Underweight", "PERLU PERHATIAN"),
    NORMAL("Normal", "DALAM RENTANG SEHAT"),
    OVERWEIGHT("Overweight", "PERLU PENYESUAIAN"),
    OBESE("Obesitas", "PERLU PENDAMPINGAN")
}

enum class ProgramCategory {
    MAKANAN,
    OLAHRAGA
}

data class ProgramItem(
    val id: String,
    val title: String,
    val category: ProgramCategory,
    val matchPercent: Int,
    val caloriesKkal: Int? = null,
    val nutritionTag: String? = null,
    val durationMinutes: Int,
    val intensityLabel: String? = null,
    val description: String,
    val supportsAiCamera: Boolean = false
)

/**
 * Kategori waktu makan untuk rekomendasi makanan KBS.
 */
enum class MealTime(val label: String) {
    SARAPAN("Sarapan"),
    MAKAN_SIANG("Makan Siang"),
    MAKAN_MALAM("Makan Malam"),
    CAMILAN("Camilan");

    companion object {
        fun fromDbLabel(label: String): MealTime =
            entries.find { it.label.equals(label, ignoreCase = true) } ?: SARAPAN
    }
}

/**
 * Hasil inferensi IF-THEN strategi nutrisi dari Knowledge-Based Engine.
 * Contoh aturan: IF BMI = "Overweight" AND Goal = "Weight Loss"
 * THEN DietStrategy = "Defisit Kalori & Tinggi Serat".
 */
data class DietStrategy(
    val title: String,
    val description: String,
    val ruleText: String,
    val priority: Int
)

/**
 * Rekomendasi makanan tunggal yang dihasilkan oleh KBS Forward Chaining,
 * lengkap dengan alasan aturan (explainable recommendation).
 */
data class FoodRecommendation(
    val id: Long,
    val name: String,
    val mealTime: MealTime,
    val goal: String,
    val macroProfile: String,
    val caloriesKkal: Int,
    val proteinGram: Int,
    val carbsGram: Int,
    val fatGram: Int,
    val description: String,
    val ruleTag: String,
    /**
     * Alasan bahasa manusia kenapa menu ini muncul berdasarkan aturan KBS.
     */
    val explanation: String,
    /**
     * Skor kecocokan (0-100) untuk weighted random selection.
     */
    val matchScore: Int
)

data class WeightTrendAnalysis(
    val initialWeight: Float,
    val latestWeight: Float,
    val deltaKg: Float,
    val progressPercent: Int,
    val weeklyAnalysis: String,
    val nextEvaluation: String
)

package com.risefit.app.domain.engine

import com.risefit.app.data.local.UserProfileEntity
import com.risefit.app.data.local.WeightLogEntity
import com.risefit.app.data.local.WorkoutLogEntity
import com.risefit.app.domain.model.BmiStatus
import com.risefit.app.domain.model.GoalType
import com.risefit.app.domain.model.WeightTrendAnalysis
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

object HealthCalculator {

    fun calculateBmi(weightKg: Float, heightCm: Float): Float {
        if (heightCm <= 0f) return 0f
        val heightM = heightCm / 100f
        return weightKg / heightM.pow(2)
    }

    fun getBmiStatus(bmi: Float): BmiStatus = when {
        bmi < 18.5f -> BmiStatus.UNDERWEIGHT
        bmi < 25.0f -> BmiStatus.NORMAL
        bmi < 30.0f -> BmiStatus.OVERWEIGHT
        else -> BmiStatus.OBESE
    }

    fun getBmiExplanation(bmi: Float, heightCm: Float, weightKg: Float): String {
        val status = getBmiStatus(bmi)
        val h = heightCm.roundToInt()
        val w = weightKg.roundToInt()
        return when (status) {
            BmiStatus.NORMAL -> if (bmi >= 23.0f) {
                "Fondasi yang baik untuk mulai. Dengan tinggi $h cm dan berat $w kg, BMI kamu berada di batas atas rentang normal."
            } else {
                "Fondasi yang baik untuk mulai. Dengan tinggi $h cm dan berat $w kg, BMI kamu berada di rentang normal yang sehat."
            }
            BmiStatus.UNDERWEIGHT -> "Dengan tinggi $h cm dan berat $w kg, BMI kamu berada di bawah rentang normal. Fokus pada asupan nutrisi seimbang."
            BmiStatus.OVERWEIGHT -> "Dengan tinggi $h cm dan berat $w kg, BMI kamu sedikit di atas rentang normal. Penurunan bertahap akan sangat membantu."
            BmiStatus.OBESE -> "Dengan tinggi $h cm dan berat $w kg, BMI kamu berada di kategori obesitas. Mulai dengan aktivitas ringan yang konsisten."
        }
    }

    fun recommendSafeTargetWeight(currentWeightKg: Float, heightCm: Float, goal: GoalType): Float {
        val heightM = (heightCm / 100f).coerceAtLeast(1.2f)
        val idealMidWeight = 22.4f * heightM.pow(2)
        return when (goal) {
            GoalType.LOSE_WEIGHT -> {
                val maxSafeDrop = (currentWeightKg - 6f).coerceAtLeast(idealMidWeight)
                maxSafeDrop.roundToInt().toFloat()
            }
            GoalType.GAIN_WEIGHT -> (currentWeightKg + 5f).roundToInt().toFloat()
            GoalType.BUILD_MUSCLE -> (currentWeightKg + 2f).roundToInt().toFloat()
            GoalType.MAINTAIN -> currentWeightKg.roundToInt().toFloat()
        }
    }

    fun formatDecimal(value: Float): String {
        return String.format(Locale("id", "ID"), "%.1f", value)
    }

    fun analyzeProgress(
        user: UserProfileEntity,
        weightLogs: List<WeightLogEntity>,
        workoutLogs: List<WorkoutLogEntity>
    ): WeightTrendAnalysis {
        val initial = weightLogs.firstOrNull()?.weightKg ?: user.initialWeightKg
        val latest = weightLogs.lastOrNull()?.weightKg ?: user.currentWeightKg
        val delta = latest - initial

        val totalNeeded = abs(user.targetWeightKg - initial).coerceAtLeast(0.5f)
        val achieved = abs(latest - initial)
        val rawPercent = ((achieved / totalNeeded) * 100f).roundToInt().coerceIn(0, 100)

        val weeksSpan = (weightLogs.size - 1).coerceAtLeast(1)
        val weeklyRate = abs(delta) / weeksSpan.toFloat()
        val aiSessions = workoutLogs.count { it.isAiDetected }
        val totalWorkouts = workoutLogs.size

        val weeklyAnalysis = if (delta <= 0f) {
            "Berat turun rata-rata ${formatDecimal(weeklyRate)} kg per minggu—laju yang bertahap dan realistis. Tercatat $totalWorkouts sesi latihan ($aiSessions sesi via Deteksi AI)."
        } else {
            "Berat naik rata-rata ${formatDecimal(weeklyRate)} kg per minggu. Tercatat $totalWorkouts sesi latihan ($aiSessions sesi via Deteksi AI)."
        }

        val nextEvaluation = when (GoalType.fromLabel(user.goal)) {
            GoalType.LOSE_WEIGHT -> "Pertahankan porsi protein dan jadwalkan jalan ringan di hari tanpa latihan. Tinjau kembali target secara berkala."
            GoalType.BUILD_MUSCLE -> "Tingkatkan intensitas latihan kekuatan secara bertahap dan pastikan asupan protein tercukupi."
            GoalType.GAIN_WEIGHT -> "Tambahkan camilan bernutrisi padat kalori dan jaga konsistensi latihan beban."
            GoalType.MAINTAIN -> "Pertahankan ritme makan seimbang dan aktivitas fisik minimal 3× seminggu."
        }

        return WeightTrendAnalysis(
            initialWeight = initial,
            latestWeight = latest,
            deltaKg = delta,
            progressPercent = rawPercent,
            weeklyAnalysis = weeklyAnalysis,
            nextEvaluation = nextEvaluation
        )
    }
}

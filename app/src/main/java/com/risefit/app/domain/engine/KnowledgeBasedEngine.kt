package com.risefit.app.domain.engine

import com.risefit.app.data.local.FoodEntity
import com.risefit.app.data.local.UserProfileEntity
import com.risefit.app.domain.model.BmiStatus
import com.risefit.app.domain.model.DietStrategy
import com.risefit.app.domain.model.FoodRecommendation
import com.risefit.app.domain.model.GoalType
import com.risefit.app.domain.model.MealTime
import com.risefit.app.domain.model.ProgramCategory
import com.risefit.app.domain.model.ProgramItem
import kotlin.math.roundToInt
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * Knowledge-Based Recommendation Engine that scores meals and workouts
 * based on user's age, BMI, target weight, and primary goal.
 *
 * Extended with IF-THEN diet strategy rules and Forward Chaining food
 * selection (weighted random / daily rotation) so recommendations stay
 * variatif without monotony, complete with explainable recommendation
 * (alasan aturan kenapa menu muncul).
 */
object KnowledgeBasedEngine {

    // ========================================================================
    // Legacy ProgramItem recommendations (workout + generic meals) - preserved
    // ========================================================================

    fun buildRuleExplanation(user: UserProfileEntity): String {
        val bmi = HealthCalculator.calculateBmi(user.currentWeightKg, user.heightCm)
        val bmiFormatted = HealthCalculator.formatDecimal(bmi)
        val target = user.targetWeightKg.roundToInt()
        val goalAction = when (GoalType.fromLabel(user.goal)) {
            GoalType.LOSE_WEIGHT -> "tujuan turun ke $target kg"
            GoalType.BUILD_MUSCLE -> "tujuan membentuk otot menuju $target kg"
            GoalType.GAIN_WEIGHT -> "tujuan naik ke $target kg"
            GoalType.MAINTAIN -> "tujuan menjaga berat di $target kg"
        }
        return "Aturan sistem mempertimbangkan umur ${user.age} tahun, BMI $bmiFormatted, $goalAction, dan kebutuhan aktivitas sedang."
    }

    fun getRecommendations(user: UserProfileEntity): List<ProgramItem> {
        val bmi = HealthCalculator.calculateBmi(user.currentWeightKg, user.heightCm)
        val bmiStatus = HealthCalculator.getBmiStatus(bmi)
        val goal = GoalType.fromLabel(user.goal)

        val rawMeals = listOf(
            ProgramItem(
                id = "meal_chicken_bowl",
                title = "Bowl ayam panggang",
                category = ProgramCategory.MAKANAN,
                matchPercent = scoreMeal(goal, bmiStatus, baseScore = 96, isHighProtein = true, calories = 380),
                caloriesKkal = 380,
                nutritionTag = "tinggi protein",
                durationMinutes = 25,
                description = "Dada ayam panggang dengan nasi merah, brokoli, dan wortel."
            ),
            ProgramItem(
                id = "meal_yellow_fish",
                title = "Ikan bumbu kuning",
                category = ProgramCategory.MAKANAN,
                matchPercent = scoreMeal(goal, bmiStatus, baseScore = 93, isHighProtein = true, calories = 450),
                caloriesKkal = 450,
                nutritionTag = "tinggi protein",
                durationMinutes = 25,
                description = "Ikan segar kuah kuning rendah minyak dengan sayuran hijau."
            ),
            ProgramItem(
                id = "meal_oat_banana",
                title = "Oat pisang & yoghurt",
                category = ProgramCategory.MAKANAN,
                matchPercent = scoreMeal(goal, bmiStatus, baseScore = 90, isHighProtein = true, calories = 520),
                caloriesKkal = 520,
                nutritionTag = "tinggi protein",
                durationMinutes = 25,
                description = "Overnight oat dengan potongan pisang, beri, dan yoghurt Yunani."
            )
        )

        val rawWorkouts = listOf(
            ProgramItem(
                id = "workout_full_body",
                title = "Full body pemula",
                category = ProgramCategory.OLAHRAGA,
                matchPercent = scoreWorkout(goal, bmiStatus, user.age, baseScore = 96, intensity = "intensitas sedang"),
                durationMinutes = 25,
                intensityLabel = "intensitas sedang",
                description = "Latihan seluruh tubuh termasuk Squat Jump untuk membakar kalori.",
                supportsAiCamera = true
            ),
            ProgramItem(
                id = "workout_brisk_walk",
                title = "Jalan cepat interval",
                category = ProgramCategory.OLAHRAGA,
                matchPercent = scoreWorkout(goal, bmiStatus, user.age, baseScore = 93, intensity = "intensitas sedang"),
                durationMinutes = 35,
                intensityLabel = "intensitas sedang",
                description = "Kombinasi jalan cepat dan ritme santai untuk daya tahan jantung.",
                supportsAiCamera = false
            ),
            ProgramItem(
                id = "workout_mobility",
                title = "Mobility & core",
                category = ProgramCategory.OLAHRAGA,
                matchPercent = scoreWorkout(goal, bmiStatus, user.age, baseScore = 90, intensity = "intensitas sedang"),
                durationMinutes = 45,
                intensityLabel = "intensitas sedang",
                description = "Penguatan otot inti dan fleksibilitas sendi tanpa beban berlebih.",
                supportsAiCamera = true
            )
        )

        return (rawMeals + rawWorkouts).sortedByDescending { it.matchPercent }
    }

    private fun scoreMeal(
        goal: GoalType,
        bmiStatus: BmiStatus,
        baseScore: Int,
        isHighProtein: Boolean,
        calories: Int
    ): Int {
        var score = baseScore
        if (goal == GoalType.LOSE_WEIGHT && calories <= 450) score += 0
        if (goal == GoalType.GAIN_WEIGHT && calories >= 500) score += 4
        if (goal == GoalType.BUILD_MUSCLE && isHighProtein) score += 2
        if (bmiStatus == BmiStatus.OVERWEIGHT && calories > 500) score -= 3
        return score.coerceIn(75, 99)
    }

    private fun scoreWorkout(
        goal: GoalType,
        bmiStatus: BmiStatus,
        age: Int,
        baseScore: Int,
        intensity: String
    ): Int {
        var score = baseScore
        if (age > 45 && intensity.contains("tinggi", ignoreCase = true)) score -= 5
        if (goal == GoalType.LOSE_WEIGHT) score += 0
        if (bmiStatus == BmiStatus.OBESE && intensity.contains("sedang")) score -= 2
        return score.coerceIn(75, 99)
    }

    // ========================================================================
    // NEW: IF-THEN Diet Strategy (Knowledge-Based)
    // ========================================================================

    /**
     * Forward Chaining inference for diet strategy.
     *
     * Rules (IF-THEN):
     * 1. IF BMI = Overweight/Obesitas AND Goal = Weight Loss
     *    THEN DietStrategy = "Defisit Kalori & Tinggi Serat"
     * 2. IF BMI = Underweight AND Goal = Weight Loss / Maintain
     *    THEN DietStrategy = "Asupan Cukup & Nutrisi Padat"
     * 3. IF Goal = Muscle Gain (any BMI)
     *    THEN DietStrategy = "Surplus Kalori & Tinggi Protein"
     * 4. IF Goal = Maintain AND BMI = Normal
     *    THEN DietStrategy = "Pola Makan Seimbang & Nutrisi Lengkap"
     * 5. IF Goal = Gain Weight AND BMI = Underweight/Normal
     *    THEN DietStrategy = "Surplus Kalori Ringan & Frekuensi Makan Tambah"
     */
    fun getDietStrategy(user: UserProfileEntity): DietStrategy {
        val bmi = HealthCalculator.calculateBmi(user.currentWeightKg, user.heightCm)
        val bmiStatus = HealthCalculator.getBmiStatus(bmi)
        val goal = GoalType.fromLabel(user.goal)

        // Rule 1: Overweight/Obesitas + Weight Loss -> Defisit Kalori & Tinggi Serat
        if ((bmiStatus == BmiStatus.OVERWEIGHT || bmiStatus == BmiStatus.OBESE) &&
            goal == GoalType.LOSE_WEIGHT) {
            return DietStrategy(
                title = "Defisit Kalori & Tinggi Serat",
                description = "Kurangi porsi kalori secara bertahap dan prioritaskan sayur berserat tinggi serta protein tanpa lemak. Hindari gula tambah dan gorengan.",
                ruleText = "IF BMI = ${bmiStatus.label} AND Goal = ${goal.label} THEN DietStrategy = \"Defisit Kalori & Tinggi Serat\"",
                priority = 1
            )
        }

        // Rule 2: Underweight -> Asupan Cukup & Nutrisi Padat
        if (bmiStatus == BmiStatus.UNDERWEIGHT) {
            return DietStrategy(
                title = "Asupan Cukup & Nutrisi Padat",
                description = "Tambahkan porsi makanan bernutrisi padat (kacang-kacangan, alpukat, telur) dan jaga frekuensi makan 3-5 kali sehari.",
                ruleText = "IF BMI = ${bmiStatus.label} THEN DietStrategy = \"Asupan Cukup & Nutrisi Padat\"",
                priority = 2
            )
        }

        // Rule 3: Muscle Gain (any BMI) -> Surplus Kalori & Tinggi Protein
        if (goal == GoalType.BUILD_MUSCLE) {
            return DietStrategy(
                title = "Surplus Kalori & Tinggi Protein",
                description = "Tambahkan kalori 250-500 kkal di atas kebutuhan pemeliharaan dengan protein tinggi di setiap waktu makan untuk optimasi sintesis otot.",
                ruleText = "IF Goal = ${goal.label} THEN DietStrategy = \"Surplus Kalori & Tinggi Protein\"",
                priority = 3
            )
        }

        // Rule 4: Gain Weight -> Surplus Kalori Ringan & Frekuensi Makan Tambah
        if (goal == GoalType.GAIN_WEIGHT) {
            return DietStrategy(
                title = "Surplus Kalori Ringan & Frekuensi Makan Tambah",
                description = "Tambahkan 2 camilan bernutrisi padat per hari dan tingkatkan porsi nasi/karbo kompleks secara bertahap.",
                ruleText = "IF Goal = ${goal.label} THEN DietStrategy = \"Surplus Kalori Ringan & Frekuensi Makan Tambah\"",
                priority = 4
            )
        }

        // Rule 5 (default): Maintain / Normal -> Pola Makan Seimbang & Nutrisi Lengkap
        return DietStrategy(
            title = "Pola Makan Seimbang & Nutrisi Lengkap",
            description = "Pertahankan porsi makan seimbang dengan protein, karbo kompleks, dan sayur di setiap waktu makan. Jaga aktivitas fisik rutin.",
            ruleText = "IF BMI = ${bmiStatus.label} AND Goal = ${goal.label} THEN DietStrategy = \"Pola Makan Seimbang & Nutrisi Lengkap\"",
            priority = 5
        )
    }

    // ========================================================================
    // NEW: Forward Chaining Food Selection (weighted random / daily rotation)
    // ========================================================================

    private val random = Random(System.currentTimeMillis())

    /**
     * Forward Chaining: filter makanan dari database yang cocok dengan goal
     * dan waktu makan, lalu lakukan weighted random selection agar menu
     * bervariasi setiap hari (daily rotation). Sertakan explainable
     * recommendation (alasan aturan) untuk setiap hasil.
     *
     * @param user profil pengguna (digunakan untuk goal + BMI rule tag matching)
     * @param allFoods daftar semua makanan dari FoodDao
     * @param mealTime kategori waktu makan yang difilter
     * @param dailySeed seed untuk rotasi harian (default: tanggal hari ini)
     * @return daftar FoodRecommendation yang telah di-urutkan dan diberi penjelasan
     */
    fun getFoodRecommendations(
        user: UserProfileEntity,
        allFoods: List<FoodEntity>,
        mealTime: MealTime,
        dailySeed: Long = todaySeed()
    ): List<FoodRecommendation> {
        val goal = GoalType.fromLabel(user.goal)
        val bmi = HealthCalculator.calculateBmi(user.currentWeightKg, user.heightCm)
        val bmiStatus = HealthCalculator.getBmiStatus(bmi)
        val dietStrategy = getDietStrategy(user)

        // Forward Chaining filter: cocokkan mealTime dan goal.
        // Goal di FoodEntity disimpan sebagai string koma-separated (bahasa Inggris),
        // sedangkan user.goal adalah label bahasa Indonesia. Gunakan pemetaan agar cocok.
        val goalFilterValue = goalFilterValue(goal)
        val candidates = allFoods.filter { food ->
            food.mealTime.equals(mealTime.label, ignoreCase = true) &&
                food.goal.contains(goalFilterValue, ignoreCase = true)
        }

        if (candidates.isEmpty()) {
            return emptyList()
        }

        // Hitung matchScore per kandidat berdasarkan aturan KBS (nilai lebih tinggi = lebih cocok).
        val scored = candidates.map { food ->
            val score = computeFoodMatchScore(food, goal, bmiStatus, dietStrategy)
            val explanation = buildFoodExplanation(food, goal, bmiStatus, dietStrategy)
            FoodRecommendation(
                id = food.id,
                name = food.name,
                mealTime = mealTime,
                goal = food.goal,
                macroProfile = food.macroProfile,
                caloriesKkal = food.caloriesKkal,
                proteinGram = food.proteinGram,
                carbsGram = food.carbsGram,
                fatGram = food.fatGram,
                description = food.description,
                ruleTag = food.ruleTag,
                explanation = explanation,
                matchScore = score
            )
        }

        // Weighted random selection: pilih semua (diurutkan) agar UI bisa menampilkan
        // variasi, dan tanggalkan seed untuk rotasi harian konsisten.
        return weightedRandomShuffle(scored, dailySeed)
    }

    /**
     * Acak ulang (shuffle) daftar rekomendasi makanan untuk waktu makan tertentu
     * menggunakan seed baru agar variasi instan sesuai aturan KBS yang berlaku.
     */
    fun shuffleFoodRecommendations(
        user: UserProfileEntity,
        allFoods: List<FoodEntity>,
        mealTime: MealTime
    ): List<FoodRecommendation> {
        return getFoodRecommendations(user, allFoods, mealTime, dailySeed = System.currentTimeMillis())
    }

    // ------------------------------------------------------------------------
    // Internal helpers
    // ------------------------------------------------------------------------

    private fun computeFoodMatchScore(
        food: FoodEntity,
        goal: GoalType,
        bmiStatus: BmiStatus,
        dietStrategy: DietStrategy
    ): Int {
        var score = 80 // base

        // Macro profile alignment dengan diet strategy.
        when (dietStrategy.title) {
            "Defisit Kalori & Tinggi Serat" -> {
                if (food.macroProfile == "Rendah Karbo") score += 10
                if (food.caloriesKkal <= 400) score += 5
            }
            "Surplus Kalori & Tinggi Protein" -> {
                if (food.macroProfile == "Tinggi Protein") score += 10
                if (food.proteinGram >= 20) score += 5
            }
            "Pola Makan Seimbang & Nutrisi Lengkap" -> {
                if (food.macroProfile == "Seimbang") score += 8
            }
            "Asupan Cukup & Nutrisi Padat" -> {
                if (food.caloriesKkal >= 300) score += 8
            }
            "Surplus Kalori Ringan & Frekuensi Makan Tambah" -> {
                if (food.caloriesKkal >= 250) score += 6
            }
        }

        // BMI-specific adjustment.
        if (bmiStatus == BmiStatus.OVERWEIGHT && food.caloriesKkal > 500) score -= 5
        if (bmiStatus == BmiStatus.OBESE && food.caloriesKkal > 450) score -= 5
        if (bmiStatus == BmiStatus.UNDERWEIGHT && food.caloriesKkal < 200) score -= 5

        return score.coerceIn(60, 100)
    }

    private fun buildFoodExplanation(
        food: FoodEntity,
        goal: GoalType,
        bmiStatus: BmiStatus,
        dietStrategy: DietStrategy
    ): String {
        // Use ruleTag if available as the primary explainable reason.
        val ruleReason = when {
            food.ruleTag.isNotBlank() -> "Aturan KBS: ${food.ruleTag}."
            else -> "Cocok dengan tujuan ${goal.label}."
        }
        val macroNote = "${food.macroProfile} (${food.caloriesKkal} kkal, protein ${food.proteinGram} g)."
        return "$ruleReason $macroNote Strategi nutrisi: ${dietStrategy.title}."
    }

    /**
     * Weighted random shuffle menggunakan seed untuk hasil konsisten dalam
     * satu hari (daily rotation), namun bervariasi antar hari. Item dengan
     * matchScore lebih tinggi lebih banyak peluang muncul di posisi awal.
     */
    private fun weightedRandomShuffle(items: List<FoodRecommendation>, seed: Long): List<FoodRecommendation> {
        val rng = Random(seed)
        return items.sortedWith(
            compareByDescending<FoodRecommendation> { it.matchScore }
                .thenBy { rng.nextInt(Int.MAX_VALUE) }
        )
    }

    /**
     * Seed harian berdasarkan tanggal (UTC) agar semua pengguna mendapatkan
     * rotasi menu yang sama dalam satu hari, namun berbeda di hari berikutnya.
     */
    private fun todaySeed(): Long {
        val now = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        val dayKey = now.get(Calendar.YEAR) * 10000 +
            (now.get(Calendar.MONTH) + 1) * 100 +
            now.get(Calendar.DAY_OF_MONTH)
        return dayKey.toLong()
    }

    /**
     * Memetakan GoalType (label bahasa Indonesia dari user.goal) ke nilai goal
     * bahasa Inggris yang disimpan di FoodEntity, agar Forward Chaining filter
     * dapat mencocokkan makanan dengan tujuan pengguna.
     */
    private fun goalFilterValue(goal: GoalType): String {
        return when (goal) {
            GoalType.LOSE_WEIGHT -> "Weight Loss"
            GoalType.BUILD_MUSCLE -> "Muscle Gain"
            GoalType.GAIN_WEIGHT -> "Muscle Gain" // surplus kalori sama seperti muscle gain
            GoalType.MAINTAIN -> "Maintain"
        }
    }
}
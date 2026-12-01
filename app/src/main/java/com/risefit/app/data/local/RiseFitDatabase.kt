package com.risefit.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfileEntity::class,
        WeightLogEntity::class,
        WorkoutLogEntity::class,
        DailyFocusEntity::class,
        FoodEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class RiseFitDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun weightLogDao(): WeightLogDao
    abstract fun workoutLogDao(): WorkoutLogDao
    abstract fun dailyFocusDao(): DailyFocusDao
    abstract fun foodDao(): FoodDao

    companion object {
        @Volatile
        private var INSTANCE: RiseFitDatabase? = null

        // Migration dari versi 1 ke 2: menambahkan tabel foods tanpa menghapus data lama.
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS foods (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        mealTime TEXT NOT NULL,
                        goal TEXT NOT NULL,
                        macroProfile TEXT NOT NULL,
                        caloriesKkal INTEGER NOT NULL,
                        proteinGram INTEGER NOT NULL,
                        carbsGram INTEGER NOT NULL,
                        fatGram INTEGER NOT NULL,
                        description TEXT NOT NULL,
                        ruleTag TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        // Migration dari versi 2 ke 3: menambahkan variasi makanan baru (total 30+)
        // tanpa menghapus data yang sudah ada. Digunakan INSERT OR IGNORE agar
        // tidak duplikasi jika nama makanan sudah terdaftar.
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // ---------- SARAPAN (3 variasi baru) ----------
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Nasi merah ikan pindang & telur rebus', 'Sarapan', 'Weight Loss', 'Tinggi Protein', 310, 20, 32, 10, 'Nasi merah dengan ikan pindang rebus dan 1 butir telur rebus.', 'IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Oatmeal cokelat durian & kacang almond', 'Sarapan', 'Muscle Gain', 'Tinggi Protein', 390, 16, 38, 16, 'Oatmeal dengan bubuk cokelat hitam, potongan durian, dan segenggam kacang almond.', 'IF Muscle Gain THEN Surplus Kalori & Tinggi Protein')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Kentang rebus & ayam suwir', 'Sarapan', 'Maintain', 'Seimbang', 290, 14, 36, 8, 'Kentang rebus dengan suwiran ayam dan daun kemangi.', 'IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap')
                    """.trimIndent()
                )

                // ---------- MAKAN SIANG (3 variasi baru) ----------
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Nasi merah ayam rica & sayur kol', 'Makan Siang', 'Weight Loss', 'Rendah Karbo', 360, 24, 30, 11, 'Nasi merah dengan ayam rica pedas ringan dan sayur kol rebus.', 'IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Nasi merah daging rendang & kacang panjang', 'Makan Siang', 'Muscle Gain', 'Tinggi Protein', 470, 30, 44, 14, 'Nasi merah dengan daging rendang dan tumis kacang panjang.', 'IF Muscle Gain THEN Surplus Kalori & Tinggi Protein')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Pepes ikan & nasi merah', 'Makan Siang', 'Maintain', 'Seimbang', 410, 22, 42, 12, 'Ikan pepes dengan daun kemangi dan nasi merah 100 gram.', 'IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap')
                    """.trimIndent()
                )

                // ---------- MAKAN MALAM (3 variasi baru) ----------
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Sup ikan kakap & sayuran', 'Makan Malam', 'Weight Loss', 'Rendah Karbo', 250, 18, 16, 6, 'Sup bening ikan kakap dengan wortel, kol, dan daun bawang.', 'IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Nasi merah ayam goreng & urap sayur', 'Makan Malam', 'Muscle Gain', 'Seimbang', 430, 26, 40, 13, 'Nasi merah dengan ayam goreng tanpa kulit dan urap sayuran.', 'IF Muscle Gain THEN Surplus Kalori & Tinggi Protein')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Ikan tongkol bakar & nasi merah', 'Makan Malam', 'Maintain', 'Tinggi Protein', 370, 24, 38, 9, 'Ikan tongkol bakar dengan bumbu sederhana dan nasi merah.', 'IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap')
                    """.trimIndent()
                )

                // ---------- CAMILAN (3 variasi baru) ----------
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Yoghurt greek & granola madu', 'Camilan', 'Weight Loss', 'Tinggi Protein', 140, 12, 16, 4, 'Yoghurt greek tanpa gula dengan granola homemade dan madu sedikit.', 'IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Kacang edamame & wortel', 'Camilan', 'Muscle Gain', 'Tinggi Protein', 130, 11, 9, 5, 'Edamame rebus dengan irisan wortel dan sedikit garam.', 'IF Muscle Gain THEN Surplus Kalori & Tinggi Protein')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Smoothie alpukat & cokelat hitam', 'Camilan', 'Maintain', 'Seimbang', 170, 5, 20, 7, 'Smoothie alpukat, pisang, dan bubuk cokelat hitam tanpa gula tambah.', 'IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap')
                    """.trimIndent()
                )
            }
        }

        // Migration dari versi 3 ke 4: menambahkan lebih banyak variasi makanan
        // lokal Indonesia agar rekomendasi KBS semakin variatif dan tidak monoton.
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // ---------- SARAPAN (4 variasi baru) ----------
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Bubur kacang hijau & telur dadar', 'Sarapan', 'Weight Loss', 'Tinggi Protein', 290, 17, 35, 8, 'Bubur kacang hijau encer dengan telur dadar dan daun bawang.', 'IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Roti integral almond butter & pisang', 'Sarapan', 'Muscle Gain', 'Tinggi Protein', 400, 18, 40, 18, '2 lembar roti integral oles almond butter dengan potongan pisang.', 'IF Muscle Gain THEN Surplus Kalori & Tinggi Protein')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Nasi uduk beras merah & ayam suwir', 'Sarapan', 'Maintain', 'Seimbang', 330, 15, 42, 9, 'Nasi uduk beras merah dengan ayam suwir dan telur rebus.', 'IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Pancake oatmeal & madu', 'Sarapan', 'Maintain', 'Seimbang', 310, 12, 45, 7, 'Pancake dari oatmeal dengan madu dan buah beri.', 'IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap')
                    """.trimIndent()
                )

                // ---------- MAKAN SIANG (4 variasi baru) ----------
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Sayur lodeh tempe & nasi merah', 'Makan Siang', 'Weight Loss', 'Rendah Karbo', 340, 18, 32, 12, 'Sayur lodeh tempe dengan labu siam dan nasi merah.', 'IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Nasi merah ikan dori panggang & sayur', 'Makan Siang', 'Muscle Gain', 'Tinggi Protein', 460, 30, 48, 11, 'Nasi merah dengan ikan dori panggang dan tumis buncis wortel.', 'IF Muscle Gain THEN Surplus Kalori & Tinggi Protein')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Nasi kuning ayam & telur', 'Makan Siang', 'Maintain', 'Seimbang', 420, 21, 50, 10, 'Nasi kuning dengan ayam suwir dan telur rebus.', 'IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Mie goreng sayur & telur', 'Makan Siang', 'Maintain', 'Seimbang', 400, 16, 52, 12, 'Mie goreng dengan sawi, wortel, dan telur mata sapi.', 'IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap')
                    """.trimIndent()
                )

                // ---------- MAKAN MALAM (4 variasi baru) ----------
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Sup ikan tenggiri & sayuran', 'Makan Malam', 'Weight Loss', 'Rendah Karbo', 240, 19, 14, 5, 'Sup bening ikan tenggiri dengan wortel dan buncis.', 'IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Nasi merah daging sapi & brokoli', 'Makan Malam', 'Muscle Gain', 'Tinggi Protein', 450, 32, 42, 13, 'Nasi merah dengan daging sapi muda dan brokoli rebus.', 'IF Muscle Gain THEN Surplus Kalori & Tinggi Protein')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Ikan bakar & nasi merah', 'Makan Malam', 'Maintain', 'Seimbang', 390, 23, 40, 11, 'Ikan bakar bumbu sederhana dengan nasi merah.', 'IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Sayur asem tahu & nasi', 'Makan Malam', 'Maintain', 'Seimbang', 350, 15, 46, 8, 'Sayur asem tahu dan sayuran segar dengan nasi.', 'IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap')
                    """.trimIndent()
                )

                // ---------- CAMILAN (4 variasi baru) ----------
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Edamame & wortel rebus', 'Camilan', 'Weight Loss', 'Tinggi Protein', 120, 11, 10, 5, 'Edamame dan wortel rebus dengan sedikit garam.', 'IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Protein shake cokelat & whey', 'Camilan', 'Muscle Gain', 'Tinggi Protein', 250, 28, 18, 4, 'Whey protein cokelat dicampur susu rendah lemak.', 'IF Muscle Gain THEN Surplus Kalori & Tinggi Protein')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Buah naga & yoghurt', 'Camilan', 'Maintain', 'Seimbang', 130, 4, 22, 3, 'Potongan buah naga dengan yoghurt rendah lemak.', 'IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap')
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO foods (name, mealTime, goal, macroProfile, caloriesKkal, proteinGram, carbsGram, fatGram, description, ruleTag)
                    VALUES ('Kacang tanah goreng & jeruk', 'Camilan', 'Maintain', 'Seimbang', 160, 6, 14, 9, 'Segenggam kacang tanah goreng dengan jeruk.', 'IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap')
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): RiseFitDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RiseFitDatabase::class.java,
                    "risefit_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .addCallback(SeedDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    seedInitialData(database)
                }
            }
        }

        /**
         * Dipanggil saat database dibuka (onOpen). Selalu membersihkan dan
         * re-seed data demo untuk memastikan tidak ada duplikat entri
         * (misalnya DailyFocus yang muncul ganda).
         */
        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    seedInitialData(database)
                }
            }
        }
    }
}

suspend fun seedInitialData(db: RiseFitDatabase) {
    val demoEmail = "jaskiaafifi@gmail.com"

    // Hapus data seed lama untuk demo email agar tidak duplikasi
    // saat seeding dipanggil berulang kali (onCreate + onOpen).
    db.userProfileDao().getUserByEmail(demoEmail)?.let { db.userProfileDao().deleteUser(it) }
    db.weightLogDao().clearWeightLogs(demoEmail)
    db.workoutLogDao().clearWorkoutLogs(demoEmail)
    db.dailyFocusDao().clearForUser(demoEmail)
    db.foodDao().clearAllFoods()

    val demoUser = UserProfileEntity(
        email = demoEmail,
        firstName = "Jaskia",
        lastName = "Afifi",
        passwordHash = "risefit123",
        age = 29,
        gender = "Laki-laki",
        heightCm = 174f,
        currentWeightKg = 74.0f,
        initialWeightKg = 76.5f,
        targetWeightKg = 68.0f,
        goal = "Menurunkan berat badan",
        activeSinceLabel = "Oktober 2026"
    )
    db.userProfileDao().upsertUser(demoUser)

    val now = System.currentTimeMillis()
    val dayMs = 86_400_000L
    val weightLogs = listOf(
        WeightLogEntity(
            userEmail = demoEmail,
            dateMillis = now - 28 * dayMs,
            dateLabel = "26 Agustus 2026",
            weightKg = 76.5f,
            notes = "Minggu pertama mulai program"
        ),
        WeightLogEntity(
            userEmail = demoEmail,
            dateMillis = now - 21 * dayMs,
            dateLabel = "2 September 2026",
            weightKg = 75.8f,
            notes = "Mulai rutin jalan cepat"
        ),
        WeightLogEntity(
            userEmail = demoEmail,
            dateMillis = now - 14 * dayMs,
            dateLabel = "9 September 2026",
            weightKg = 75.2f,
            notes = "Porsi protein lebih terjaga"
        ),
        WeightLogEntity(
            userEmail = demoEmail,
            dateMillis = now - 7 * dayMs,
            dateLabel = "16 September 2026",
            weightKg = 74.7f,
            notes = "Latihan 2x minggu ini"
        ),
        WeightLogEntity(
            userEmail = demoEmail,
            dateMillis = now,
            dateLabel = "23 September 2026",
            weightKg = 74.0f,
            notes = "Energi lebih stabil, latihan 3× minggu ini."
        )
    )
    weightLogs.forEach { db.weightLogDao().insertWeightLog(it) }

    val workouts = listOf(
        WorkoutLogEntity(
            userEmail = demoEmail,
            dateMillis = now - 5 * dayMs,
            exerciseName = "Full body pemula",
            repsOrMinutes = 25,
            isAiDetected = false
        ),
        WorkoutLogEntity(
            userEmail = demoEmail,
            dateMillis = now - 3 * dayMs,
            exerciseName = "Jalan cepat interval",
            repsOrMinutes = 35,
            isAiDetected = false
        ),
        WorkoutLogEntity(
            userEmail = demoEmail,
            dateMillis = now - 1 * dayMs,
            exerciseName = "Squat Jump",
            repsOrMinutes = 12,
            isAiDetected = true
        )
    )
    workouts.forEach { db.workoutLogDao().insertWorkoutLog(it) }

    db.dailyFocusDao().insertAll(
        listOf(
            DailyFocusEntity(userEmail = demoEmail, orderIndex = 1, title = "Jalan cepat 30 menit", isCompleted = false),
            DailyFocusEntity(userEmail = demoEmail, orderIndex = 2, title = "Protein di tiap makan", isCompleted = false),
            DailyFocusEntity(userEmail = demoEmail, orderIndex = 3, title = "Minum 8 gelas air", isCompleted = false)
        )
    )

    // ==================== SEED MAKANAN LOKAL INDONESIA (46 variasi) ====================
    // Atribut: name, mealTime, goal, macroProfile, calories, protein, carbs, fat, description, ruleTag
    val foods = listOf(
        // ---------- SARAPAN (13 variasi) ----------
        FoodEntity(
            name = "Bubur ayam kampung (porsi kecil, tanpa koya)",
            mealTime = "Sarapan", goal = "Weight Loss", macroProfile = "Tinggi Protein",
            caloriesKkal = 280, proteinGram = 18, carbsGram = 38, fatGram = 7,
            description = "Bubur beras merah dengan suwiran ayam kampung, daun bawang, dan kecap manis sedikit.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Oatmeal pisang & telur rebus",
            mealTime = "Sarapan", goal = "Weight Loss", macroProfile = "Seimbang",
            caloriesKkal = 320, proteinGram = 14, carbsGram = 42, fatGram = 9,
            description = "Oatmeal dengan potongan pisang madu dan 1 butir telur rebus.",
            ruleTag = "IF Normal AND Weight Loss THEN Asupan Terkendali & Serat Cukup"
        ),
        FoodEntity(
            name = "Roti gandum oles albuket & telur pochét",
            mealTime = "Sarapan", goal = "Muscle Gain", macroProfile = "Tinggi Protein",
            caloriesKkal = 420, proteinGram = 22, carbsGram = 36, fatGram = 18,
            description = "2 lembar roti gandum, oles albuket, dan telur pochét di atasnya.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Nasi merah ikan tongkol & tumis kangkung",
            mealTime = "Sarapan", goal = "Muscle Gain", macroProfile = "Seimbang",
            caloriesKkal = 450, proteinGram = 26, carbsGram = 52, fatGram = 10,
            description = "Nasi merah dengan ikan tongkol suwir dan tumis kangkung bawang putih.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Smoothie bowl alpukat & granola",
            mealTime = "Sarapan", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 340, proteinGram = 10, carbsGram = 40, fatGram = 14,
            description = "Smoothie alpukat, pisang, dan granola homemade.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        FoodEntity(
            name = "Telur dadar sayur & roti gandum",
            mealTime = "Sarapan", goal = "Maintain", macroProfile = "Tinggi Protein",
            caloriesKkal = 300, proteinGram = 16, carbsGram = 30, fatGram = 11,
            description = "Telur dadar dengan wortel dan buncis, disertai 1 lembar roti gandum.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        // --- Baru (migration v3) ---
        FoodEntity(
            name = "Nasi merah ikan pindang & telur rebus",
            mealTime = "Sarapan", goal = "Weight Loss", macroProfile = "Tinggi Protein",
            caloriesKkal = 310, proteinGram = 20, carbsGram = 32, fatGram = 10,
            description = "Nasi merah dengan ikan pindang rebus dan 1 butir telur rebus.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Oatmeal cokelat durian & kacang almond",
            mealTime = "Sarapan", goal = "Muscle Gain", macroProfile = "Tinggi Protein",
            caloriesKkal = 390, proteinGram = 16, carbsGram = 38, fatGram = 16,
            description = "Oatmeal dengan bubuk cokelat hitam, potongan durian, dan segenggam kacang almond.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Kentang rebus & ayam suwir",
            mealTime = "Sarapan", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 290, proteinGram = 14, carbsGram = 36, fatGram = 8,
            description = "Kentang rebus dengan suwiran ayam dan daun kemangi.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        // --- Baru (migration v4) ---
        FoodEntity(
            name = "Bubur kacang hijau & telur dadar",
            mealTime = "Sarapan", goal = "Weight Loss", macroProfile = "Tinggi Protein",
            caloriesKkal = 290, proteinGram = 17, carbsGram = 35, fatGram = 8,
            description = "Bubur kacang hijau encer dengan telur dadar dan daun bawang.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Roti integral almond butter & pisang",
            mealTime = "Sarapan", goal = "Muscle Gain", macroProfile = "Tinggi Protein",
            caloriesKkal = 400, proteinGram = 18, carbsGram = 40, fatGram = 18,
            description = "2 lembar roti integral oles almond butter dengan potongan pisang.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Nasi uduk beras merah & ayam suwir",
            mealTime = "Sarapan", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 330, proteinGram = 15, carbsGram = 42, fatGram = 9,
            description = "Nasi uduk beras merah dengan ayam suwir dan telur rebus.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        FoodEntity(
            name = "Pancake oatmeal & madu",
            mealTime = "Sarapan", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 310, proteinGram = 12, carbsGram = 45, fatGram = 7,
            description = "Pancake dari oatmeal dengan madu dan buah beri.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),

        // ---------- MAKAN SIANG (13 variasi) ----------
        FoodEntity(
            name = "Nasi merah, ayam bakar & lalapan",
            mealTime = "Makan Siang", goal = "Weight Loss", macroProfile = "Tinggi Protein",
            caloriesKkal = 380, proteinGram = 28, carbsGram = 40, fatGram = 8,
            description = "Nasi merah 100 gram, ayam bakar tanpa kulit, dan lalapan mentimun.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Sayur sop ikan nila & nasi merah",
            mealTime = "Makan Siang", goal = "Weight Loss", macroProfile = "Rendah Karbo",
            caloriesKkal = 320, proteinGram = 22, carbsGram = 28, fatGram = 10,
            description = "Sayur bening ikan nila dengan wortel, kol, dan kentang sedikit.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Nasi merah ikan bumbu kuning & sayur",
            mealTime = "Makan Siang", goal = "Muscle Gain", macroProfile = "Tinggi Protein",
            caloriesKkal = 480, proteinGram = 32, carbsGram = 54, fatGram = 12,
            description = "Nasi merah dengan ikan bumbu kuning dan tumis buncis.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Gado-gado dengan tahu tempe",
            mealTime = "Makan Siang", goal = "Muscle Gain", macroProfile = "Seimbang",
            caloriesKkal = 440, proteinGram = 20, carbsGram = 48, fatGram = 16,
            description = "Sayuran rebus, tahu, tempe, dan kacang goreng dengan bumbu kacang.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Nasi putih ikan bakar & tumis bayam",
            mealTime = "Makan Siang", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 400, proteinGram = 24, carbsGram = 46, fatGram = 9,
            description = "Nasi putih 100 gram, ikan bakar, dan tumis bayam bawang merah.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        FoodEntity(
            name = "Nasi uduk ayam & telur",
            mealTime = "Makan Siang", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 410, proteinGram = 22, carbsGram = 50, fatGram = 11,
            description = "Nasi uduk dengan ayam suwir dan telur rebus.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        // --- Baru (migration v3) ---
        FoodEntity(
            name = "Nasi merah ayam rica & sayur kol",
            mealTime = "Makan Siang", goal = "Weight Loss", macroProfile = "Rendah Karbo",
            caloriesKkal = 360, proteinGram = 24, carbsGram = 30, fatGram = 11,
            description = "Nasi merah dengan ayam rica pedas ringan dan sayur kol rebus.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Nasi merah daging rendang & kacang panjang",
            mealTime = "Makan Siang", goal = "Muscle Gain", macroProfile = "Tinggi Protein",
            caloriesKkal = 470, proteinGram = 30, carbsGram = 44, fatGram = 14,
            description = "Nasi merah dengan daging rendang dan tumis kacang panjang.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Pepes ikan & nasi merah",
            mealTime = "Makan Siang", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 410, proteinGram = 22, carbsGram = 42, fatGram = 12,
            description = "Ikan pepes dengan daun kemangi dan nasi merah 100 gram.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        // --- Baru (migration v4) ---
        FoodEntity(
            name = "Sayur lodeh tempe & nasi merah",
            mealTime = "Makan Siang", goal = "Weight Loss", macroProfile = "Rendah Karbo",
            caloriesKkal = 340, proteinGram = 18, carbsGram = 32, fatGram = 12,
            description = "Sayur lodeh tempe dengan labu siam dan nasi merah.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Nasi merah ikan dori panggang & sayur",
            mealTime = "Makan Siang", goal = "Muscle Gain", macroProfile = "Tinggi Protein",
            caloriesKkal = 460, proteinGram = 30, carbsGram = 48, fatGram = 11,
            description = "Nasi merah dengan ikan dori panggang dan tumis buncis wortel.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Nasi kuning ayam & telur",
            mealTime = "Makan Siang", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 420, proteinGram = 21, carbsGram = 50, fatGram = 10,
            description = "Nasi kuning dengan ayam suwir dan telur rebus.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        FoodEntity(
            name = "Mie goreng sayur & telur",
            mealTime = "Makan Siang", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 400, proteinGram = 16, carbsGram = 52, fatGram = 12,
            description = "Mie goreng dengan sawi, wortel, dan telur mata sapi.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),

        // ---------- MAKAN MALAM (13 variasi) ----------
        FoodEntity(
            name = "Ikan salmon panggang & asparagus",
            mealTime = "Makan Malam", goal = "Weight Loss", macroProfile = "Rendah Karbo",
            caloriesKkal = 300, proteinGram = 26, carbsGram = 12, fatGram = 14,
            description = "Ikan salmon panggang dengan asparagus dan wortel rebus.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Sup ayam bening & wortel",
            mealTime = "Makan Malam", goal = "Weight Loss", macroProfile = "Tinggi Protein",
            caloriesKkal = 260, proteinGram = 20, carbsGram = 20, fatGram = 6,
            description = "Sup ayam bening dengan wortel, kol, dan daun bawang.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Nasi merah daging sapi muda & brokoli",
            mealTime = "Makan Malam", goal = "Muscle Gain", macroProfile = "Tinggi Protein",
            caloriesKkal = 460, proteinGram = 34, carbsGram = 44, fatGram = 12,
            description = "Nasi merah dengan daging sapi muda dan brokoli rebus.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Tempe goreng & tumis kacang panjang",
            mealTime = "Makan Malam", goal = "Muscle Gain", macroProfile = "Seimbang",
            caloriesKkal = 420, proteinGram = 24, carbsGram = 40, fatGram = 16,
            description = "Tempe goreng setengah matang dengan tumis kacang panjang.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Ikan tongkol suwir & nasi merah",
            mealTime = "Makan Malam", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 380, proteinGram = 22, carbsGram = 42, fatGram = 8,
            description = "Nasi merah dengan ikan tongkol suwir bumbu bali ringan.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        FoodEntity(
            name = "Sayur lodeh tempe & nasi",
            mealTime = "Makan Malam", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 360, proteinGram = 16, carbsGram = 48, fatGram = 10,
            description = "Sayur lodeh tempe dan labu siam dengan santan encer.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        // --- Baru (migration v3) ---
        FoodEntity(
            name = "Sup ikan kakap & sayuran",
            mealTime = "Makan Malam", goal = "Weight Loss", macroProfile = "Rendah Karbo",
            caloriesKkal = 250, proteinGram = 18, carbsGram = 16, fatGram = 6,
            description = "Sup bening ikan kakap dengan wortel, kol, dan daun bawang.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Nasi merah ayam goreng & urap sayur",
            mealTime = "Makan Malam", goal = "Muscle Gain", macroProfile = "Seimbang",
            caloriesKkal = 430, proteinGram = 26, carbsGram = 40, fatGram = 13,
            description = "Nasi merah dengan ayam goreng tanpa kulit dan urap sayuran.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Ikan tongkol bakar & nasi merah",
            mealTime = "Makan Malam", goal = "Maintain", macroProfile = "Tinggi Protein",
            caloriesKkal = 370, proteinGram = 24, carbsGram = 38, fatGram = 9,
            description = "Ikan tongkol bakar dengan bumbu sederhana dan nasi merah.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        // --- Baru (migration v4) ---
        FoodEntity(
            name = "Sup ikan tenggiri & sayuran",
            mealTime = "Makan Malam", goal = "Weight Loss", macroProfile = "Rendah Karbo",
            caloriesKkal = 240, proteinGram = 19, carbsGram = 14, fatGram = 5,
            description = "Sup bening ikan tenggiri dengan wortel dan buncis.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Nasi merah daging sapi & brokoli",
            mealTime = "Makan Malam", goal = "Muscle Gain", macroProfile = "Tinggi Protein",
            caloriesKkal = 450, proteinGram = 32, carbsGram = 42, fatGram = 13,
            description = "Nasi merah dengan daging sapi muda dan brokoli rebus.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Ikan bakar & nasi merah",
            mealTime = "Makan Malam", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 390, proteinGram = 23, carbsGram = 40, fatGram = 11,
            description = "Ikan bakar bumbu sederhana dengan nasi merah.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        FoodEntity(
            name = "Sayur asem tahu & nasi",
            mealTime = "Makan Malam", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 350, proteinGram = 15, carbsGram = 46, fatGram = 8,
            description = "Sayur asem tahu dan sayuran segar dengan nasi.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),

        // ---------- CAMILAN (13 variasi) ----------
        FoodEntity(
            name = "Salad buah & yoghurt rendah lemak",
            mealTime = "Camilan", goal = "Weight Loss", macroProfile = "Rendah Karbo",
            caloriesKkal = 120, proteinGram = 6, carbsGram = 18, fatGram = 2,
            description = "Salad buah papaya, melon, dan apel dengan yoghurt rendah lemak.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Edamame rebus",
            mealTime = "Camilan", goal = "Weight Loss", macroProfile = "Tinggi Protein",
            caloriesKkal = 110, proteinGram = 10, carbsGram = 8, fatGram = 4,
            description = "Edamame rebus dengan sedikit garam.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Protein shake pisang & whey",
            mealTime = "Camilan", goal = "Muscle Gain", macroProfile = "Tinggi Protein",
            caloriesKkal = 240, proteinGram = 26, carbsGram = 20, fatGram = 3,
            description = "Whey protein dicampur pisang dan susu rendah lemak.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Kacang almond & kurma",
            mealTime = "Camilan", goal = "Muscle Gain", macroProfile = "Tinggi Protein",
            caloriesKkal = 180, proteinGram = 6, carbsGram = 18, fatGram = 10,
            description = "Segenggam kacang almond dengan 2 buah kurma.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Buah buah-buahan segar",
            mealTime = "Camilan", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 90, proteinGram = 2, carbsGram = 22, fatGram = 1,
            description = "Campuran buah segar musiman.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        FoodEntity(
            name = "Telur rebus & roti gandum",
            mealTime = "Camilan", goal = "Maintain", macroProfile = "Tinggi Protein",
            caloriesKkal = 150, proteinGram = 10, carbsGram = 12, fatGram = 7,
            description = "1 butir telur rebus dan 1 lembar roti gandum panggang.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        // --- Baru (migration v3) ---
        FoodEntity(
            name = "Yoghurt greek & granola madu",
            mealTime = "Camilan", goal = "Weight Loss", macroProfile = "Tinggi Protein",
            caloriesKkal = 140, proteinGram = 12, carbsGram = 16, fatGram = 4,
            description = "Yoghurt greek tanpa gula dengan granola homemade dan madu sedikit.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Kacang edamame & wortel",
            mealTime = "Camilan", goal = "Muscle Gain", macroProfile = "Tinggi Protein",
            caloriesKkal = 130, proteinGram = 11, carbsGram = 9, fatGram = 5,
            description = "Edamame rebus dengan irisan wortel dan sedikit garam.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Smoothie alpukat & cokelat hitam",
            mealTime = "Camilan", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 170, proteinGram = 5, carbsGram = 20, fatGram = 7,
            description = "Smoothie alpukat, pisang, dan bubuk cokelat hitam tanpa gula tambah.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        // --- Baru (migration v4) ---
        FoodEntity(
            name = "Edamame & wortel rebus",
            mealTime = "Camilan", goal = "Weight Loss", macroProfile = "Tinggi Protein",
            caloriesKkal = 120, proteinGram = 11, carbsGram = 10, fatGram = 5,
            description = "Edamame dan wortel rebus dengan sedikit garam.",
            ruleTag = "IF Overweight AND Weight Loss THEN Defisit Kalori & Tinggi Serat"
        ),
        FoodEntity(
            name = "Protein shake cokelat & whey",
            mealTime = "Camilan", goal = "Muscle Gain", macroProfile = "Tinggi Protein",
            caloriesKkal = 250, proteinGram = 28, carbsGram = 18, fatGram = 4,
            description = "Whey protein cokelat dicampur susu rendah lemak.",
            ruleTag = "IF Muscle Gain THEN Surplus Kalori & Tinggi Protein"
        ),
        FoodEntity(
            name = "Buah naga & yoghurt",
            mealTime = "Camilan", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 130, proteinGram = 4, carbsGram = 22, fatGram = 3,
            description = "Potongan buah naga dengan yoghurt rendah lemak.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        ),
        FoodEntity(
            name = "Kacang tanah goreng & jeruk",
            mealTime = "Camilan", goal = "Maintain", macroProfile = "Seimbang",
            caloriesKkal = 160, proteinGram = 6, carbsGram = 14, fatGram = 9,
            description = "Segenggam kacang tanah goreng dengan jeruk.",
            ruleTag = "IF Maintain THEN Pola Makan Seimbang & Nutrisi Lengkap"
        )
    )
    foods.forEach { db.foodDao().insertAll(listOf(it)) }
}
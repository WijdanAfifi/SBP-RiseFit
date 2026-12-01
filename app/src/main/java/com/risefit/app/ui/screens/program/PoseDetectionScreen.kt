package com.risefit.app.ui.screens.program

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.risefit.app.camera.ExerciseType
import com.risefit.app.camera.PoseAnalyzer
import com.risefit.app.data.local.UserProfileEntity
import com.risefit.app.domain.engine.HealthCalculator
import com.risefit.app.domain.engine.KnowledgeBasedEngine
import com.risefit.app.domain.model.BmiStatus
import com.risefit.app.domain.model.GoalType
import com.risefit.app.ui.theme.RiseFitBackground
import com.risefit.app.ui.theme.RiseFitCardBorder
import com.risefit.app.ui.theme.RiseFitCoral
import com.risefit.app.ui.theme.RiseFitEmeraldDark
import com.risefit.app.ui.theme.RiseFitEmeraldLight
import com.risefit.app.ui.theme.RiseFitSurface
import com.risefit.app.ui.theme.RiseFitTextPrimary
import com.risefit.app.ui.theme.RiseFitTextSecondary
import com.risefit.app.ui.viewmodel.MainViewModel
import java.util.concurrent.Executors
import kotlin.math.roundToInt

@Composable
fun PoseDetectionScreen(
    viewModel: MainViewModel,
    onSaveRepsAndBack: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val user = viewModel.uiState.value.user

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Selected exercise type
    var selectedExercise by remember { mutableStateOf(ExerciseType.SQUAT_JUMP) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var repCount by remember { mutableIntStateOf(0) }
    var postureStatus by remember { mutableStateOf("Atur postur") }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val poseAnalyzer = remember {
        PoseAnalyzer(
            exerciseType = selectedExercise,
            onRepCountChanged = { repCount = it },
            onPostureStatusChanged = { postureStatus = it },
            onExerciseDetected = { exerciseName ->
                // Could add per-rep feedback here
            }
        )
    }

    // Reset counter when exercise changes
    LaunchedEffect(selectedExercise) {
        poseAnalyzer.resetCounter()
        repCount = 0
        postureStatus = "Atur postur"
    }

    DisposableEffect(Unit) {
        onDispose {
            poseAnalyzer.close()
            cameraExecutor.shutdown()
        }
    }

    // KBS Exercise Recommendations based on user profile
    val bmi = user?.let {
        HealthCalculator.calculateBmi(it.currentWeightKg, it.heightCm)
    } ?: 0f
    val bmiStatus = user?.let {
        HealthCalculator.getBmiStatus(bmi)
    } ?: BmiStatus.NORMAL
    val goal = user?.let {
        GoalType.fromLabel(it.goal)
    } ?: GoalType.LOSE_WEIGHT

    val exerciseRecommendations = remember {
        buildExerciseRecommendations(goal, bmiStatus)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RiseFitBackground)
    ) {
        // Exercise Recommendations Header (KBS-based)
        if (user != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                color = RiseFitEmeraldLight.copy(alpha = 0.6f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = RiseFitEmeraldDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Rekomendasi Gerakan (KBS)",
                            style = MaterialTheme.typography.titleSmall,
                            color = RiseFitEmeraldDark,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${exerciseRecommendations.first().title} • ${bmiStatus.label} ${goal.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RiseFitTextSecondary
                        )
                    }
                }
            }
        }

        // Camera Preview Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.0f)
                .background(Color(0xFF1A201D))
        ) {
            if (hasCameraPermission) {
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val imageAnalysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also {
                                    it.setAnalyzer(cameraExecutor, poseAnalyzer)
                                }
                            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    imageAnalysis
                                )
                            } catch (_: Exception) {
                                try {
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        imageAnalysis
                                    )
                                } catch (_: Exception) {
                                }
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Izin kamera diperlukan untuk Deteksi Olahraga.",
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }

            // Exercise Selection Dropdown
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                OutlinedButton(
                    onClick = { dropdownExpanded = !dropdownExpanded },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RiseFitCardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = RiseFitTextPrimary
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedExercise.icon,
                                fontSize = 20.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = selectedExercise.label,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = RiseFitTextPrimary
                            )
                        }
                        Text(
                            text = "▼",
                            fontSize = 20.sp,
                            color = RiseFitTextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                DropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ExerciseType.all().forEach { exercise ->
                        DropdownMenuItem(
                            onClick = {
                                selectedExercise = exercise
                                dropdownExpanded = false
                                poseAnalyzer.resetCounter()
                                repCount = 0
                                postureStatus = "Atur postur"
                            },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = exercise.icon,
                                        fontSize = 18.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = exercise.label,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = if (selectedExercise == exercise) RiseFitEmeraldDark else RiseFitTextPrimary
                                    )
                                }
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Stats Badges (di bawah dropdown)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = RiseFitSurface.copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = "Otomatis Hitung",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = RiseFitTextPrimary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = RiseFitSurface.copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = "${selectedExercise.label}: $repCount / ${selectedExercise.targetReps}",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = RiseFitEmeraldDark
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = RiseFitSurface.copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = "≈${(repCount * selectedExercise.caloriesPerRep).roundToInt()} kkal",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = RiseFitTextPrimary
                        )
                    }
                }
            }

            // Center Posture Alignment Circle
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(140.dp)
                    .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Atur postur",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }

            // Bottom Motion Guidance Overlay
            Text(
                text = postureStatus,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        // Bottom Sheet: Exercise Details & Instructions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.0f)
                .background(RiseFitSurface)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            val currentExercise = selectedExercise
            Text(
                text = "${currentExercise.icon} ${currentExercise.label}",
                style = MaterialTheme.typography.headlineMedium,
                color = RiseFitTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${currentExercise.difficulty} • Target ${currentExercise.targetReps} rep • ≈${(currentExercise.targetReps * currentExercise.caloriesPerRep).roundToInt()} kkal per set",
                style = MaterialTheme.typography.bodyMedium,
                color = RiseFitTextSecondary,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Arahan Gerakan",
                style = MaterialTheme.typography.titleMedium,
                color = RiseFitTextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            val steps = exerciseSteps(currentExercise)
            steps.forEach { step ->
                Text(
                    text = "• $step",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RiseFitTextSecondary,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // KBS Recommendation Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = RiseFitEmeraldLight.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Saran KBS untuk Anda",
                        style = MaterialTheme.typography.titleSmall,
                        color = RiseFitEmeraldDark,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = exerciseRecommendations.firstOrNull { it.exercise == currentExercise }
                            ?.description
                            ?: exerciseRecommendations.first().description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RiseFitTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (repCount > 0) {
                Button(
                    onClick = { onSaveRepsAndBack(repCount, currentExercise.label) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RiseFitCoral)
                ) {
                    Text(
                        text = "Simpan ${repCount} Rep ${currentExercise.label} ke Progress",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, RiseFitCardBorder)
            ) {
                Text(
                    text = "Kembali",
                    fontWeight = FontWeight.SemiBold,
                    color = RiseFitTextPrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Sistem akan menghitung secara otomatis pergerakan Anda. Harap mengikuti instruksi yang ada.",
                style = MaterialTheme.typography.labelMedium,
                color = RiseFitTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * KBS-based exercise recommendations based on user's goal and BMI status.
 */
private data class ExerciseRecommendation(
    val exercise: ExerciseType,
    val title: String,
    val description: String
)

private fun buildExerciseRecommendations(
    goal: GoalType,
    bmiStatus: BmiStatus
): List<ExerciseRecommendation> {
    return when {
        goal == GoalType.LOSE_WEIGHT && (bmiStatus == BmiStatus.OVERWEIGHT || bmiStatus == BmiStatus.OBESE) -> listOf(
            ExerciseRecommendation(
                exercise = ExerciseType.JUMPING_JACK,
                title = "Cardio Ringan untuk Pembakaran Lemak",
                description = "Jumping Jack meningkatkan detak jantung dan membakar kalori secara efektif untuk penurunan berat badan."
            ),
            ExerciseRecommendation(
                exercise = ExerciseType.SQUAT_JUMP,
                title = "Squat Jump untuk Intensitas Tinggi",
                description = "Squat Jump menggabungkan kekuatan otot kaki dengan cardio untuk pembakaran kalori maksimal."
            ),
            ExerciseRecommendation(
                exercise = ExerciseType.SIT_UP,
                title = "Sit-up untuk Otot Perut",
                description = "Sit-up melatih core dan mempererut perut, cocok untuk program penurunan berat badan."
            )
        )
        goal == GoalType.BUILD_MUSCLE -> listOf(
            ExerciseRecommendation(
                exercise = ExerciseType.PUSH_UP,
                title = "Push-up untuk Pembentukan Otot Atas Tubuh",
                description = "Push-up melatih dada, bahu, dan tricep untuk pertumbuhan otot bagian atas tubuh."
            ),
            ExerciseRecommendation(
                exercise = ExerciseType.LUNGE,
                title = "Lunge untuk Otot Kaki & Glutes",
                description = "Lunge melatih quadriceps, hamstrings, dan glutes untuk pembentukan otot kaki yang seimbang."
            ),
            ExerciseRecommendation(
                exercise = ExerciseType.SQUAT_JUMP,
                title = "Squat Jump untuk Kekuatan Kaki Eksplosif",
                description = "Squat Jump meningkatkan kekuatan dan daya ledot otot kaki untuk latihan otot."
            )
        )
        else -> listOf(
            ExerciseRecommendation(
                exercise = ExerciseType.SQUAT_JUMP,
                title = "Squat Jump untuk Kebugaran Umum",
                description = "Squat Jump adalah gerakan seimbang untuk menjaga kebugaran jantung dan otot kaki."
            ),
            ExerciseRecommendation(
                exercise = ExerciseType.JUMPING_JACK,
                title = "Jumping Jack untuk Pemanasan",
                description = "Jumping Jack cocok sebagai pemanasan sebelum latihan utama atau gerakan cardio ringan."
            ),
            ExerciseRecommendation(
                exercise = ExerciseType.SIT_UP,
                title = "Sit-up untuk Stabilitas Core",
                description = "Sit-up melatih otot perut untuk menjaga postur dan stabilitas tubuh."
            )
        )
    }
}

private fun exerciseSteps(exercise: ExerciseType): List<String> {
    return when (exercise) {
        ExerciseType.SQUAT_JUMP -> listOf(
            "Berdiri tegak dengan kaki terbuka selebar bahu.",
            "Tekuk lutut dan dorong bokong ke bawah seperti posisi hendak duduk.",
            "Angkat tubuh dan loncat dengan mendorong kaki dari lantai.",
            "Mendaratlah dengan posisi jongkok dan segera ulangi.",
            "Ulangi sebanyak 6–12 kali dalam satu sesi."
        )
        ExerciseType.PUSH_UP -> listOf(
            "Mulai dalam posisi plank dengan tangan selebar bahu.",
            "Tetap luruskan badan dari kepala hingga kaki.",
            "Turunkan tubuh dengan melututkan siku hingga dada mendekati lantai.",
            "Tekan kembali ke posisi awal dengan luruskan siku.",
            "Ulangi sebanyak 6–12 kali sesuai kemampuan."
        )
        ExerciseType.JUMPING_JACK -> listOf(
            "Berdiri tegak dengan kaki bersama dan tangan di sisi tubuh.",
            "Lompat sambil membuka kaki ke samping dan angkat tangan di atas kepala.",
            "Lompat kembali ke posisi awal dengan kaki bersama dan tangan turun.",
            "Pertahankan ritme yang konstan.",
            "Ulangi sebanyak 15–20 kali."
        )
        ExerciseType.SIT_UP -> listOf(
            "Barbar dengan lutut tegak dan kaki datar di lantai.",
            "Tangan di belakang kepala atau disilangkan di dada.",
            "Angkat tubuh atas ke arah lutut dengan mengeratkan otot perut.",
            "Turunkan perlahan ke posisi awal.",
            "Ulangi sebanyak 10–15 kali."
        )
        ExerciseType.LUNGE -> listOf(
            "Berdiri tegak dengan kaki bersama.",
            "Melangkah satu kaki ke depan dengan jarak yang nyaman.",
            "Tekuk kedua lutut hingga lutut belakang hampir menyentuh lantai.",
            "Dorong kembali ke posisi awal dan ganti kaki.",
            "Ulangi 8–10 kali per kaki."
        )
    }
}

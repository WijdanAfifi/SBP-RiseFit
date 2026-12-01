package com.risefit.app.camera

import android.annotation.SuppressLint
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import kotlin.math.abs
import kotlin.math.atan2

/**
 * Jenis olahraga yang didukung deteksi pose via kamera.
 */
enum class ExerciseType(
    val label: String,
    val icon: String,
    val caloriesPerRep: Float,
    val targetReps: Int,
    val difficulty: String
) {
    SQUAT_JUMP(
        label = "Squat Jump",
        icon = "🦘",
        caloriesPerRep = 0.12f,
        targetReps = 12,
        difficulty = "Pemula"
    ),
    PUSH_UP(
        label = "Push-up",
        icon = "💪",
        caloriesPerRep = 0.15f,
        targetReps = 10,
        difficulty = "Menengah"
    ),
    JUMPING_JACK(
        label = "Jumping Jack",
        icon = "🤸",
        caloriesPerRep = 0.08f,
        targetReps = 20,
        difficulty = "Pemula"
    ),
    SIT_UP(
        label = "Sit-up",
        icon = "🏋️",
        caloriesPerRep = 0.10f,
        targetReps = 15,
        difficulty = "Pemula"
    ),
    LUNGE(
        label = "Lunge",
        icon = "🦵",
        caloriesPerRep = 0.11f,
        targetReps = 10,
        difficulty = "Menengah"
    );

    companion object {
        fun all(): List<ExerciseType> = entries.toList()
    }
}

enum class SquatState {
    STANDING,
    SQUATTING
}

enum class PushUpState {
    UP,
    DOWN
}

enum class JumpingJackState {
    ARMS_DOWN,
    ARMS_UP
}

enum class SitUpState {
    LYING,
    SITTING
}

enum class LungeState {
    STANDING,
    LUNGING
}

class PoseAnalyzer(
    private val exerciseType: ExerciseType,
    private val onRepCountChanged: (Int) -> Unit,
    private val onPostureStatusChanged: (String) -> Unit,
    private val onExerciseDetected: (String) -> Unit = {}
) : ImageAnalysis.Analyzer {

    private val options = PoseDetectorOptions.Builder()
        .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
        .build()

    private val detector = PoseDetection.getClient(options)

    private var repCount = 0
    private var lastRepTimestamp = 0L

    // Exercise-specific states
    private var squatState = SquatState.STANDING
    private var pushUpState = PushUpState.UP
    private var jumpingJackState = JumpingJackState.ARMS_DOWN
    private var sitUpState = SitUpState.LYING
    private var lungeState = LungeState.STANDING

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        detector.process(inputImage)
            .addOnSuccessListener { pose ->
                processPose(pose)
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    private fun processPose(pose: Pose) {
        when (exerciseType) {
            ExerciseType.SQUAT_JUMP -> processSquatJump(pose)
            ExerciseType.PUSH_UP -> processPushUp(pose)
            ExerciseType.JUMPING_JACK -> processJumpingJack(pose)
            ExerciseType.SIT_UP -> processSitUp(pose)
            ExerciseType.LUNGE -> processLunge(pose)
        }
    }

    // ========================================================================
    // Squat Jump Detection (hip-knee-ankle angle)
    // ========================================================================
    private fun processSquatJump(pose: Pose) {
        val hip = pose.getPoseLandmark(PoseLandmark.LEFT_HIP)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_HIP)
        val knee = pose.getPoseLandmark(PoseLandmark.LEFT_KNEE)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_KNEE)
        val ankle = pose.getPoseLandmark(PoseLandmark.LEFT_ANKLE)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_ANKLE)

        if (hip == null || knee == null || ankle == null) {
            onPostureStatusChanged("Atur postur agar seluruh tubuh terlihat")
            return
        }

        val kneeAngle = calculateAngle(hip, knee, ankle)
        val now = System.currentTimeMillis()

        when (squatState) {
            SquatState.STANDING -> {
                if (kneeAngle < 115.0) {
                    squatState = SquatState.SQUATTING
                    onPostureStatusChanged("Posisi jongkok terdeteksi! Dorong & lompat")
                } else {
                    onPostureStatusChanged("Siap! Tekuk lutut seperti hendak duduk")
                }
            }
            SquatState.SQUATTING -> {
                if (kneeAngle > 155.0 && (now - lastRepTimestamp) > 600L) {
                    squatState = SquatState.STANDING
                    lastRepTimestamp = now
                    repCount += 1
                    onRepCountChanged(repCount)
                    onPostureStatusChanged("Bagus! Repetisi ke-$repCount tercatat")
                    onExerciseDetected("Squat Jump")
                }
            }
        }
    }

    // ========================================================================
    // Push-up Detection (shoulder-elbow-wrist angle + hip height)
    // ========================================================================
    private fun processPushUp(pose: Pose) {
        val shoulder = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER)
        val elbow = pose.getPoseLandmark(PoseLandmark.LEFT_ELBOW)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_ELBOW)
        val wrist = pose.getPoseLandmark(PoseLandmark.LEFT_WRIST)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST)
        val hip = pose.getPoseLandmark(PoseLandmark.LEFT_HIP)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_HIP)

        if (shoulder == null || elbow == null || wrist == null || hip == null) {
            onPostureStatusChanged("Atur postur agar badan lurus terlihat")
            return
        }

        val armAngle = calculateAngle(shoulder, elbow, wrist)
        val now = System.currentTimeMillis()

        // Push-up: body should be in plank position, elbows bend down
        when (pushUpState) {
            PushUpState.UP -> {
                if (armAngle < 110.0) {
                    pushUpState = PushUpState.DOWN
                    onPostureStatusChanged("Turun! Badan lurus, tekan ke bawah")
                } else {
                    onPostureStatusChanged("Siap! Posisi plank, luruskan badan")
                }
            }
            PushUpState.DOWN -> {
                if (armAngle > 150.0 && (now - lastRepTimestamp) > 600L) {
                    pushUpState = PushUpState.UP
                    lastRepTimestamp = now
                    repCount += 1
                    onRepCountChanged(repCount)
                    onPostureStatusChanged("Bagus! Repetisi ke-$repCount tercatat")
                    onExerciseDetected("Push-up")
                }
            }
        }
    }

    // ========================================================================
    // Jumping Jack Detection (wrist height + foot width)
    // ========================================================================
    private fun processJumpingJack(pose: Pose) {
        val leftWrist = pose.getPoseLandmark(PoseLandmark.LEFT_WRIST)
        val rightWrist = pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST)
        val leftShoulder = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER)
        val rightShoulder = pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER)
        val leftAnkle = pose.getPoseLandmark(PoseLandmark.LEFT_ANKLE)
        val rightAnkle = pose.getPoseLandmark(PoseLandmark.RIGHT_ANKLE)

        if (leftWrist == null || rightWrist == null || leftShoulder == null || rightShoulder == null ||
            leftAnkle == null || rightAnkle == null
        ) {
            onPostureStatusChanged("Atur postur agar seluruh tubuh terlihat")
            return
        }

        val now = System.currentTimeMillis()
        val wristsAboveShoulders =
            leftWrist.position.y < leftShoulder.position.y - 0.05 &&
                rightWrist.position.y < rightShoulder.position.y - 0.05
        val feetWide =
            abs(leftAnkle.position.x - rightAnkle.position.x) > 0.15

        when (jumpingJackState) {
            JumpingJackState.ARMS_DOWN -> {
                if (wristsAboveShoulders && feetWide) {
                    jumpingJackState = JumpingJackState.ARMS_UP
                    onPostureStatusChanged("Tangan atas! Kaki lebar")
                } else {
                    onPostureStatusChanged("Siap! Lompat, angkat tangan & lebar kaki")
                }
            }
            JumpingJackState.ARMS_UP -> {
                if (!wristsAboveShoulders && !feetWide && (now - lastRepTimestamp) > 600L) {
                    jumpingJackState = JumpingJackState.ARMS_DOWN
                    lastRepTimestamp = now
                    repCount += 1
                    onRepCountChanged(repCount)
                    onPostureStatusChanged("Bagus! Repetisi ke-$repCount tercatat")
                    onExerciseDetected("Jumping Jack")
                }
            }
        }
    }

    // ========================================================================
    // Sit-up Detection (torso angle: shoulder-hip-knee)
    // ========================================================================
    private fun processSitUp(pose: Pose) {
        val shoulder = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER)
        val hip = pose.getPoseLandmark(PoseLandmark.LEFT_HIP)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_HIP)
        val knee = pose.getPoseLandmark(PoseLandmark.LEFT_KNEE)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_KNEE)

        if (shoulder == null || hip == null || knee == null) {
            onPostureStatusChanged("Atur postur agar badan terlihat")
            return
        }

        val torsoAngle = calculateAngle(shoulder, hip, knee)
        val now = System.currentTimeMillis()

        when (sitUpState) {
            SitUpState.LYING -> {
                if (torsoAngle < 90.0) {
                    sitUpState = SitUpState.SITTING
                    onPostureStatusChanged("Duduk! Tekan dada ke lutut")
                } else {
                    onPostureStatusChanged("Siap! Posisi berbaring, lutut tegak")
                }
            }
            SitUpState.SITTING -> {
                if (torsoAngle > 130.0 && (now - lastRepTimestamp) > 600L) {
                    sitUpState = SitUpState.LYING
                    lastRepTimestamp = now
                    repCount += 1
                    onRepCountChanged(repCount)
                    onPostureStatusChanged("Bagus! Repetisi ke-$repCount tercatat")
                    onExerciseDetected("Sit-up")
                }
            }
        }
    }

    // ========================================================================
    // Lunge Detection (front knee angle + hip position)
    // ========================================================================
    private fun processLunge(pose: Pose) {
        val hip = pose.getPoseLandmark(PoseLandmark.LEFT_HIP)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_HIP)
        val knee = pose.getPoseLandmark(PoseLandmark.LEFT_KNEE)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_KNEE)
        val ankle = pose.getPoseLandmark(PoseLandmark.LEFT_ANKLE)
            ?: pose.getPoseLandmark(PoseLandmark.RIGHT_ANKLE)

        if (hip == null || knee == null || ankle == null) {
            onPostureStatusChanged("Atur postur agar kaki terlihat")
            return
        }

        val kneeAngle = calculateAngle(hip, knee, ankle)
        val now = System.currentTimeMillis()

        when (lungeState) {
            LungeState.STANDING -> {
                if (kneeAngle < 110.0) {
                    lungeState = LungeState.LUNGING
                    onPostureStatusChanged("Lutut melengkung! Tekuk satu kaki")
                } else {
                    onPostureStatusChanged("Siap! Tekuk lutut satu kaki ke depan")
                }
            }
            LungeState.LUNGING -> {
                if (kneeAngle > 150.0 && (now - lastRepTimestamp) > 600L) {
                    lungeState = LungeState.STANDING
                    lastRepTimestamp = now
                    repCount += 1
                    onRepCountChanged(repCount)
                    onPostureStatusChanged("Bagus! Repetisi ke-$repCount tercatat")
                    onExerciseDetected("Lunge")
                }
            }
        }
    }

    private fun calculateAngle(
        first: PoseLandmark,
        mid: PoseLandmark,
        last: PoseLandmark
    ): Double {
        val result = Math.toDegrees(
            atan2(
                (last.position.y - mid.position.y).toDouble(),
                (last.position.x - mid.position.x).toDouble()
            ) - atan2(
                (first.position.y - mid.position.y).toDouble(),
                (first.position.x - mid.position.x).toDouble()
            )
        )
        var angle = abs(result)
        if (angle > 180.0) {
            angle = 360.0 - angle
        }
        return angle
    }

    fun resetCounter() {
        repCount = 0
        squatState = SquatState.STANDING
        pushUpState = PushUpState.UP
        jumpingJackState = JumpingJackState.ARMS_DOWN
        sitUpState = SitUpState.LYING
        lungeState = LungeState.STANDING
        lastRepTimestamp = 0L
        onRepCountChanged(0)
        onPostureStatusChanged("Atur postur")
    }

    fun close() {
        detector.close()
    }
}
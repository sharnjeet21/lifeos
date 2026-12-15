package com.lifeos.ml.classifier

import android.content.Context
import android.util.Log
import com.lifeos.common.Result
import com.lifeos.domain.model.ActivityType
import com.lifeos.domain.model.ContextEvent
import com.lifeos.domain.model.ContextType
import java.time.Instant

/**
 * On-device context classifier using deterministic heuristic scoring.
 * Replaces the previous TFLite-based classifier (removed for 16KB page size compatibility).
 * Input: 50 timesteps x 6 features (accel x,y,z + gyro x,y,z)
 * Output: ContextType with confidence based on sensor statistics.
 */
class ContextClassifier(private val context: Context) {
    private val TAG = "ContextClassifier"
    private val OUTPUT_SIZE = ContextType.values().size

    companion object {
        const val SAMPLE_RATE_HZ = 20
        const val WINDOW_SIZE = 50
    }

    suspend fun initialize(): Result<Unit> {
        Log.i(TAG, "Heuristic context classifier initialized (no model required)")
        return Result.success(Unit)
    }

    fun classify(sensorWindow: Array<FloatArray>): Result<ContextEvent> = try {
        if (sensorWindow.isEmpty()) {
            Result.failure(IllegalStateException("Empty sensor window"))
        } else {
            // Compute statistics from the sensor window
            val accelMagnitudes: List<Double> = sensorWindow.map { row ->
                val ax = row.getOrElse(0) { 0f }
                val ay = row.getOrElse(1) { 0f }
                val az = row.getOrElse(2) { 0f }
                kotlin.math.sqrt((ax * ax + ay * ay + az * az).toDouble())
            }
            val gyroMagnitudes: List<Double> = sensorWindow.map { row ->
                val gx = row.getOrElse(3) { 0f }
                val gy = row.getOrElse(4) { 0f }
                val gz = row.getOrElse(5) { 0f }
                kotlin.math.sqrt((gx * gx + gy * gy + gz * gz).toDouble())
            }

            val meanAccel = accelMagnitudes.average()
            val stdAccel = computeStd(accelMagnitudes, meanAccel)
            val meanGyro = gyroMagnitudes.average()

            // Heuristic classification based on sensor statistics
            val contextType = classifyByHeuristics(meanAccel, stdAccel, meanGyro)
            val confidence = computeConfidence(meanAccel, stdAccel, meanGyro, contextType)

            val contextEvent = ContextEvent(
                id = System.currentTimeMillis(),
                timestamp = Instant.now(),
                contextType = contextType,
                confidence = confidence,
                activityType = ActivityType.UNKNOWN,
                activityConfidence = 0f
            )
            Result.success(contextEvent)
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to classify", e)
        Result.failure(e)
    }

    private fun classifyByHeuristics(meanAccel: Double, stdAccel: Double, meanGyro: Double): ContextType {
        // Gravity is ~9.8 m/s^2. If mean accel is close to gravity and variance is low -> SLEEPING
        val gravity = 9.8
        val accelDeviation = kotlin.math.abs(meanAccel - gravity)

        return when {
            // Very still (device on a table, etc.) - SLEEPING for stationary
            accelDeviation < 0.5 && stdAccel < 0.3 && meanGyro < 0.1 -> ContextType.SLEEPING
            // Walking: moderate accel variation, low gyro
            stdAccel in 0.5..2.5 && meanGyro < 0.5 -> ContextType.WALKING
            // Running: high accel variation
            stdAccel > 2.5 && meanAccel > gravity -> ContextType.RUNNING
            // In vehicle: moderate accel, higher gyro (turns, road vibration)
            meanGyro > 0.3 && accelDeviation < 2.0 -> ContextType.DRIVING
            // Fallback
            else -> ContextType.UNKNOWN
        }
    }

    private fun computeConfidence(meanAccel: Double, stdAccel: Double, meanGyro: Double, contextType: ContextType): Float {
        // Simple confidence based on how clearly the stats match the classification
        val baseConfidence = when (contextType) {
            ContextType.SLEEPING -> if (stdAccel < 0.3) 0.95f else 0.7f
            ContextType.WALKING -> if (stdAccel in 0.8..2.0) 0.85f else 0.6f
            ContextType.RUNNING -> if (stdAccel > 3.0) 0.9f else 0.65f
            ContextType.DRIVING -> if (meanGyro > 0.5) 0.8f else 0.55f
            else -> 0.3f
        }
        return baseConfidence.coerceIn(0f, 1f)
    }

    private fun computeStd(values: List<Double>, mean: Double): Double {
        if (values.isEmpty()) return 0.0
        val variance = values.map { (it - mean) * (it - mean) }.average()
        return kotlin.math.sqrt(variance)
    }

    fun close() {
        // No resources to release
    }
}

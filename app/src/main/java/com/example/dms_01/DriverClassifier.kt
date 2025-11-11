package com.example.dms_01

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.common.ops.NormalizeOp
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.io.IOException
import kotlin.math.min

/**
 * Optimized TensorFlow Lite image classifier for driver monitoring
 * Includes prediction smoothing and confidence thresholding
 */
class DriverClassifier(private val context: Context) {

    private var interpreter: Interpreter? = null
    private var inputImageWidth: Int = 0
    private var inputImageHeight: Int = 0
    private var modelInputSize: Int = 0

    // Prediction smoothing - increased for maximum stability
    private val predictionHistory = mutableListOf<Int>()
    private val maxHistorySize = 10 // Track last 10 predictions for ultra-stable detection
    private var lastPrediction: Recognition? = null
    private var lastStableLabel: String = "Focused" // Track last stable state
    private var consecutiveSleepingFrames = 0 // Count consecutive sleeping detections

    // Driver behavior labels - must match your TFLite model output order
    // Updated to 5 classes (removed "Eyes Closed")
    private val labels = listOf(
        "Focused",        // Index 0
        "Looking Left",   // Index 1
        "Looking Right",  // Index 2
        "Looking Down",   // Index 3
        "Sleeping"        // Index 4
    )

    companion object {
        private const val TAG = "DriverClassifier"
        private const val MODEL_NAME = "model_dms.tflite"
        private const val DEFAULT_IMAGE_SIZE = 224
        
        // ULTRA-STRICT confidence thresholds
        private const val CONFIDENCE_THRESHOLD = 0.65f // General threshold: 65%
        private const val SLEEPING_CONFIDENCE_THRESHOLD = 0.85f // VERY STRICT: 85% for Sleeping!
        private const val STATE_CHANGE_THRESHOLD = 0.70f // High threshold to change from stable state
        
        // Sleeping-specific strict requirements
        private const val SLEEPING_CONSECUTIVE_FRAMES_REQUIRED = 5 // Need 5 consecutive frames
        private const val SLEEPING_HISTORY_RATIO_REQUIRED = 0.70f // Need 70% of history to be sleeping
        
        private const val SMOOTHING_ENABLED = true
        private const val MIN_HISTORY_FOR_SMOOTHING = 5 // Need at least 5 predictions before smoothing
    }

    /**
     * Data class to hold classification results
     */
    data class Recognition(
        val label: String,
        val confidence: Float,
        val inferenceTime: Long,
        val allProbabilities: FloatArray? = null
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false
            other as Recognition
            if (label != other.label) return false
            if (confidence != other.confidence) return false
            if (inferenceTime != other.inferenceTime) return false
            return true
        }

        override fun hashCode(): Int {
            var result = label.hashCode()
            result = 31 * result + confidence.hashCode()
            result = 31 * result + inferenceTime.hashCode()
            return result
        }
    }

    /**
     * Initialize the TFLite interpreter with optimized settings
     */
    fun initialize(): Boolean {
        return try {
            val modelBuffer = FileUtil.loadMappedFile(context, MODEL_NAME)
            
            val options = Interpreter.Options().apply {
                setNumThreads(4) // Use 4 threads
                setUseNNAPI(false) // Disable NNAPI for stability
            }
            
            interpreter = Interpreter(modelBuffer, options)
            
            // Get input tensor dimensions
            val inputShape = interpreter?.getInputTensor(0)?.shape()
            inputShape?.let {
                modelInputSize = it[1]
                inputImageHeight = it[1]
                inputImageWidth = it[2]
            }
            
            Log.d(TAG, "✅ Model initialized successfully")
            Log.d(TAG, "📐 Input size: ${inputImageWidth}x${inputImageHeight}")
            Log.d(TAG, "🎯 Classes: ${labels.size}")
            true
        } catch (e: IOException) {
            Log.e(TAG, "❌ Error loading model: ${e.message}")
            false
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error initializing interpreter: ${e.message}")
            false
        }
    }

    /**
     * Classify with improved preprocessing and confidence filtering
     */
    fun classify(bitmap: Bitmap): Recognition? {
        if (interpreter == null) {
            Log.e(TAG, "Interpreter not initialized")
            return lastPrediction // Return last valid prediction
        }

        val startTime = System.currentTimeMillis()

        try {
            // Preprocess the image with better quality
            val tensorImage = preprocessImageOptimized(bitmap)
            
            // Prepare output buffer
            val outputShape = interpreter?.getOutputTensor(0)?.shape()
            val outputSize = outputShape?.get(1) ?: labels.size
            val outputBuffer = TensorBuffer.createFixedSize(intArrayOf(1, outputSize), DataType.FLOAT32)
            
            // Run inference
            interpreter?.run(tensorImage.buffer, outputBuffer.buffer.rewind())
            
            // Get probabilities
            val probabilities = outputBuffer.floatArray
            
            // Log all probabilities for debugging
            logProbabilities(probabilities)
            
            // Find the class with highest probability
            var maxIdx = 0
            var maxProb = probabilities[0]
            for (i in 1 until min(probabilities.size, labels.size)) {
                if (probabilities[i] > maxProb) {
                    maxProb = probabilities[i]
                    maxIdx = i
                }
            }
            
            val inferenceTime = System.currentTimeMillis() - startTime
            val predictedLabel = labels[maxIdx]
            
            // ULTRA-STRICT VALIDATION: Special handling for "Sleeping" to prevent false positives
            if (predictedLabel == "Sleeping") {
                // REQUIREMENT 1: Must have 85%+ confidence
                if (maxProb < SLEEPING_CONFIDENCE_THRESHOLD) {
                    Log.d(TAG, "🚫 Sleeping rejected: confidence ${String.format("%.1f", maxProb * 100)}% < ${String.format("%.1f", SLEEPING_CONFIDENCE_THRESHOLD * 100)}%")
                    consecutiveSleepingFrames = 0 // Reset counter
                    
                    // Return "Focused" instead
                    val focusedIdx = 0
                    predictionHistory.add(focusedIdx)
                    if (predictionHistory.size > maxHistorySize) {
                        predictionHistory.removeAt(0)
                    }
                    
                    val recognition = Recognition(
                        label = "Focused",
                        confidence = probabilities[focusedIdx],
                        inferenceTime = inferenceTime,
                        allProbabilities = probabilities
                    )
                    lastPrediction = recognition
                    lastStableLabel = "Focused"
                    return recognition
                }
                
                // REQUIREMENT 2: Must have 5 consecutive frames with 85%+ confidence
                consecutiveSleepingFrames++
                if (consecutiveSleepingFrames < SLEEPING_CONSECUTIVE_FRAMES_REQUIRED) {
                    Log.d(TAG, "⏳ Sleeping frame ${consecutiveSleepingFrames}/${SLEEPING_CONSECUTIVE_FRAMES_REQUIRED} - Building consistency...")
                    
                    // Still building consecutive frames - return "Focused"
                    val focusedIdx = 0
                    predictionHistory.add(focusedIdx)
                    if (predictionHistory.size > maxHistorySize) {
                        predictionHistory.removeAt(0)
                    }
                    
                    val recognition = Recognition(
                        label = "Focused",
                        confidence = probabilities[focusedIdx],
                        inferenceTime = inferenceTime,
                        allProbabilities = probabilities
                    )
                    lastPrediction = recognition
                    lastStableLabel = "Focused"
                    return recognition
                }
                
                // If we reach here, we have 5+ consecutive sleeping frames with 85%+ confidence
                Log.d(TAG, "✅ Sleeping confirmed: ${consecutiveSleepingFrames} consecutive frames at ${String.format("%.1f", maxProb * 100)}%")
            } else {
                // Not sleeping - reset consecutive counter
                if (consecutiveSleepingFrames > 0) {
                    Log.d(TAG, "🔄 Sleeping sequence broken at ${consecutiveSleepingFrames} frames")
                }
                consecutiveSleepingFrames = 0
            }
            
            // Apply general confidence threshold
            if (maxProb < CONFIDENCE_THRESHOLD) {
                Log.d(TAG, "⚠️ Low confidence (${String.format("%.1f", maxProb * 100)}%), keeping previous: $lastStableLabel")
                return lastPrediction // Return last valid prediction
            }
            
            // STATE CHANGE RESISTANCE: Require higher confidence to change from stable state
            if (lastStableLabel != predictedLabel && maxProb < STATE_CHANGE_THRESHOLD) {
                Log.d(TAG, "⚠️ State change confidence too low (${String.format("%.1f", maxProb * 100)}%), staying at: $lastStableLabel")
                return lastPrediction
            }
            
            // Apply temporal smoothing if enabled
            val finalIdx = if (SMOOTHING_ENABLED) {
                applySmoothingFilter(maxIdx, probabilities)
            } else {
                maxIdx
            }
            
            val finalLabel = labels[finalIdx]
            val finalConfidence = probabilities[finalIdx]
            
            // Update stable state
            lastStableLabel = finalLabel
            
            Log.d(TAG, "✅ ${finalLabel} (${String.format("%.1f", finalConfidence * 100)}%) in ${inferenceTime}ms")
            
            val recognition = Recognition(
                label = finalLabel,
                confidence = finalConfidence,
                inferenceTime = inferenceTime,
                allProbabilities = probabilities
            )
            
            lastPrediction = recognition
            return recognition
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error during classification: ${e.message}")
            e.printStackTrace()
            return lastPrediction
        }
    }

    /**
     * Optimized preprocessing specifically for Teachable Machine models
     */
    private fun preprocessImageOptimized(bitmap: Bitmap): TensorImage {
        // Teachable Machine uses [0, 1] normalization
        val imageProcessor = ImageProcessor.Builder()
            .add(ResizeOp(inputImageHeight, inputImageWidth, ResizeOp.ResizeMethod.BILINEAR))
            .add(NormalizeOp(0f, 255f)) // Normalize pixel values from [0, 255] to [0, 1]
            .build()

        var tensorImage = TensorImage(DataType.FLOAT32)
        tensorImage.load(bitmap)
        tensorImage = imageProcessor.process(tensorImage)
        
        return tensorImage
    }

    /**
     * Apply temporal smoothing with weighted voting and strict requirements
     */
    private fun applySmoothingFilter(currentPrediction: Int, probabilities: FloatArray): Int {
        predictionHistory.add(currentPrediction)
        
        // Keep only recent history
        if (predictionHistory.size > maxHistorySize) {
            predictionHistory.removeAt(0)
        }
        
        // Need more history before smoothing (stricter)
        if (predictionHistory.size < MIN_HISTORY_FOR_SMOOTHING) {
            Log.d(TAG, "📊 Building history (${predictionHistory.size}/$MIN_HISTORY_FOR_SMOOTHING)")
            return currentPrediction
        }
        
        // Count occurrences of each prediction
        val counts = IntArray(labels.size)
        for (pred in predictionHistory) {
            counts[pred]++
        }
        
        // Find the most voted prediction
        var maxCount = 0
        var smoothedIdx = currentPrediction
        for (i in counts.indices) {
            if (counts[i] > maxCount) {
                maxCount = counts[i]
                smoothedIdx = i
            }
        }
        
        // ULTRA-STRICT: If predicting "Sleeping", require it to appear in at least 70% of history
        if (smoothedIdx == 4) { // 4 is Sleeping index
            val sleepingRatio = counts[4].toFloat() / predictionHistory.size
            if (sleepingRatio < SLEEPING_HISTORY_RATIO_REQUIRED) {
                Log.d(TAG, "🚫 Sleeping rejected by smoothing: ${String.format("%.1f", sleepingRatio * 100)}% < ${String.format("%.1f", SLEEPING_HISTORY_RATIO_REQUIRED * 100)}%")
                // Return most common non-sleeping state
                var bestNonSleepingIdx = 0
                var bestNonSleepingCount = counts[0]
                for (i in 0 until 4) { // Check indices 0-3 (not Sleeping)
                    if (counts[i] > bestNonSleepingCount) {
                        bestNonSleepingCount = counts[i]
                        bestNonSleepingIdx = i
                    }
                }
                Log.d(TAG, "📊 Using ${labels[bestNonSleepingIdx]} instead (${bestNonSleepingCount}/${predictionHistory.size} votes)")
                return bestNonSleepingIdx
            } else {
                Log.d(TAG, "✅ Sleeping passed history check: ${String.format("%.1f", sleepingRatio * 100)}% ≥ ${String.format("%.1f", SLEEPING_HISTORY_RATIO_REQUIRED * 100)}%")
            }
        }
        
        // Require majority vote (more than 50% agreement)
        val majorityThreshold = predictionHistory.size / 2
        if (maxCount <= majorityThreshold) {
            // No clear majority - favor "Focused" or previous stable state
            val focusedCount = counts[0] // Focused is index 0
            if (focusedCount > 0) {
                Log.d(TAG, "📊 No majority, defaulting to Focused")
                return 0 // Return Focused
            }
        }
        
        Log.d(TAG, "📊 Smoothed: ${labels[smoothedIdx]} (${maxCount}/${predictionHistory.size} votes)")
        return smoothedIdx
    }

    /**
     * Log all probabilities for debugging
     */
    private fun logProbabilities(probabilities: FloatArray) {
        val probs = StringBuilder("Probabilities: ")
        for (i in probabilities.indices.take(labels.size)) {
            probs.append("${labels[i]}: ${String.format("%.1f", probabilities[i] * 100)}% | ")
        }
        Log.v(TAG, probs.toString())
    }

    /**
     * Get the status color based on the classification
     */
    fun getStatusColor(label: String): Int {
        return when (label) {
            "Focused" -> android.graphics.Color.parseColor("#4CAF50") // Green - Safe
            "Looking Left", "Looking Right", "Looking Down" -> 
                android.graphics.Color.parseColor("#FFC107") // Yellow - Warning
            "Sleeping" -> 
                android.graphics.Color.parseColor("#F44336") // Red - Danger
            else -> android.graphics.Color.WHITE
        }
    }

    /**
     * Reset prediction history (call when starting monitoring)
     */
    fun resetHistory() {
        predictionHistory.clear()
        lastPrediction = null
        lastStableLabel = "Focused" // Always start with Focused
        consecutiveSleepingFrames = 0 // Reset sleeping counter
        Log.d(TAG, "🔄 Prediction history reset - Starting fresh with 'Focused' (ultra-strict mode)")
    }

    /**
     * Release resources
     */
    fun close() {
        interpreter?.close()
        interpreter = null
        predictionHistory.clear()
        lastPrediction = null
        Log.d(TAG, "🔒 Classifier resources released")
    }

    /**
     * Check if model file exists in assets
     */
    fun isModelAvailable(): Boolean {
        return try {
            context.assets.open(MODEL_NAME).use { true }
        } catch (e: IOException) {
            false
        }
    }

    /**
     * Get current confidence threshold
     */
    fun getConfidenceThreshold(): Float = CONFIDENCE_THRESHOLD
}

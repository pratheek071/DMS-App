package com.example.dms_01.shared

/**
 * Core detection validation logic - shared between Android and iOS
 * Contains all the ultra-strict validation rules
 */
class DetectionValidator {
    
    private val predictionHistory = mutableListOf<Int>()
    private var consecutiveSleepingFrames = 0
    private var lastStableState = DriverState.FOCUSED
    private var lastRecognition: Recognition? = null
    
    /**
     * Validate and process a new detection result
     * Returns the final validated state
     */
    fun validateDetection(
        predictedIndex: Int,
        confidence: Float,
        probabilities: FloatArray,
        inferenceTime: Long
    ): Recognition {
        
        val predictedState = DriverState.fromIndex(predictedIndex)
        
        // ULTRA-STRICT VALIDATION: Special handling for "Sleeping"
        if (predictedState == DriverState.SLEEPING) {
            return validateSleepingState(confidence, probabilities, inferenceTime)
        } else {
            // Reset consecutive counter for non-sleeping states
            if (consecutiveSleepingFrames > 0) {
                println("🔄 Sleeping sequence broken at $consecutiveSleepingFrames frames")
            }
            consecutiveSleepingFrames = 0
        }
        
        // Apply general confidence threshold
        if (confidence < DetectionConfig.CONFIDENCE_THRESHOLD) {
            println("⚠️ Low confidence (${(confidence * 100).toInt()}%), keeping previous: ${lastStableState.displayName}")
            return lastRecognition ?: createRecognition(DriverState.FOCUSED, confidence, inferenceTime, probabilities)
        }
        
        // STATE CHANGE RESISTANCE: Require higher confidence to change from stable state
        if (lastStableState != predictedState && confidence < DetectionConfig.STATE_CHANGE_THRESHOLD) {
            println("⚠️ State change confidence too low (${(confidence * 100).toInt()}%), staying at: ${lastStableState.displayName}")
            return lastRecognition ?: createRecognition(DriverState.FOCUSED, confidence, inferenceTime, probabilities)
        }
        
        // Apply temporal smoothing
        val smoothedIndex = applySmoothingFilter(predictedIndex, probabilities)
        val finalState = DriverState.fromIndex(smoothedIndex)
        val finalConfidence = probabilities[smoothedIndex]
        
        // Update stable state
        lastStableState = finalState
        
        println("✅ ${finalState.displayName} (${(finalConfidence * 100).toInt()}%) in ${inferenceTime}ms")
        
        val recognition = createRecognition(finalState, finalConfidence, inferenceTime, probabilities)
        lastRecognition = recognition
        return recognition
    }
    
    /**
     * Special validation for sleeping state - ultra-strict requirements
     */
    private fun validateSleepingState(
        confidence: Float,
        probabilities: FloatArray,
        inferenceTime: Long
    ): Recognition {
        
        // REQUIREMENT 1: Must have 85%+ confidence
        if (confidence < DetectionConfig.SLEEPING_CONFIDENCE_THRESHOLD) {
            println("🚫 Sleeping rejected: confidence ${(confidence * 100).toInt()}% < ${(DetectionConfig.SLEEPING_CONFIDENCE_THRESHOLD * 100).toInt()}%")
            consecutiveSleepingFrames = 0
            
            // Return Focused instead
            val focusedRecognition = createRecognition(DriverState.FOCUSED, probabilities[0], inferenceTime, probabilities)
            lastRecognition = focusedRecognition
            lastStableState = DriverState.FOCUSED
            addToHistory(0)
            return focusedRecognition
        }
        
        // REQUIREMENT 2: Must have 5 consecutive frames with 85%+ confidence
        consecutiveSleepingFrames++
        if (consecutiveSleepingFrames < DetectionConfig.SLEEPING_CONSECUTIVE_FRAMES_REQUIRED) {
            println("⏳ Sleeping frame $consecutiveSleepingFrames/${DetectionConfig.SLEEPING_CONSECUTIVE_FRAMES_REQUIRED} - Building consistency...")
            
            // Still building - return Focused
            val focusedRecognition = createRecognition(DriverState.FOCUSED, probabilities[0], inferenceTime, probabilities)
            lastRecognition = focusedRecognition
            lastStableState = DriverState.FOCUSED
            addToHistory(0)
            return focusedRecognition
        }
        
        // If we reach here, we have 5+ consecutive sleeping frames with 85%+ confidence
        println("✅ Sleeping confirmed: $consecutiveSleepingFrames consecutive frames at ${(confidence * 100).toInt()}%")
        
        // Continue with normal validation
        addToHistory(4)  // Sleeping is index 4
        
        // Apply smoothing
        val smoothedIndex = applySmoothingFilter(4, probabilities)
        val finalState = DriverState.fromIndex(smoothedIndex)
        val finalConfidence = probabilities[smoothedIndex]
        
        lastStableState = finalState
        val recognition = createRecognition(finalState, finalConfidence, inferenceTime, probabilities)
        lastRecognition = recognition
        return recognition
    }
    
    /**
     * Apply temporal smoothing with weighted voting
     */
    private fun applySmoothingFilter(currentPrediction: Int, probabilities: FloatArray): Int {
        addToHistory(currentPrediction)
        
        // Need more history before smoothing
        if (predictionHistory.size < DetectionConfig.MIN_HISTORY_FOR_SMOOTHING) {
            println("📊 Building history (${predictionHistory.size}/${DetectionConfig.MIN_HISTORY_FOR_SMOOTHING})")
            return currentPrediction
        }
        
        // Count occurrences
        val counts = IntArray(5)  // 5 driver states
        for (pred in predictionHistory) {
            if (pred in 0..4) {
                counts[pred]++
            }
        }
        
        // Find most voted
        var maxCount = 0
        var smoothedIdx = currentPrediction
        for (i in counts.indices) {
            if (counts[i] > maxCount) {
                maxCount = counts[i]
                smoothedIdx = i
            }
        }
        
        // ULTRA-STRICT: If predicting "Sleeping", require 70% of history
        if (smoothedIdx == 4) {
            val sleepingRatio = counts[4].toFloat() / predictionHistory.size
            if (sleepingRatio < DetectionConfig.SLEEPING_HISTORY_RATIO_REQUIRED) {
                println("🚫 Sleeping rejected by smoothing: ${(sleepingRatio * 100).toInt()}% < ${(DetectionConfig.SLEEPING_HISTORY_RATIO_REQUIRED * 100).toInt()}%")
                
                // Return most common non-sleeping state
                var bestNonSleepingIdx = 0
                var bestNonSleepingCount = counts[0]
                for (i in 0 until 4) {
                    if (counts[i] > bestNonSleepingCount) {
                        bestNonSleepingCount = counts[i]
                        bestNonSleepingIdx = i
                    }
                }
                println("📊 Using ${DriverState.fromIndex(bestNonSleepingIdx).displayName} instead ($bestNonSleepingCount/${predictionHistory.size} votes)")
                return bestNonSleepingIdx
            } else {
                println("✅ Sleeping passed history check: ${(sleepingRatio * 100).toInt()}% ≥ ${(DetectionConfig.SLEEPING_HISTORY_RATIO_REQUIRED * 100).toInt()}%")
            }
        }
        
        // Require majority vote
        val majorityThreshold = predictionHistory.size / 2
        if (maxCount <= majorityThreshold) {
            val focusedCount = counts[0]
            if (focusedCount > 0) {
                println("📊 No majority, defaulting to Focused")
                return 0
            }
        }
        
        println("📊 Smoothed: ${DriverState.fromIndex(smoothedIdx).displayName} ($maxCount/${predictionHistory.size} votes)")
        return smoothedIdx
    }
    
    /**
     * Add prediction to history (with size limit)
     */
    private fun addToHistory(prediction: Int) {
        predictionHistory.add(prediction)
        if (predictionHistory.size > DetectionConfig.MAX_HISTORY_SIZE) {
            predictionHistory.removeAt(0)
        }
    }
    
    /**
     * Create Recognition object
     */
    private fun createRecognition(
        state: DriverState,
        confidence: Float,
        inferenceTime: Long,
        probabilities: FloatArray?
    ): Recognition {
        return Recognition(
            state = state,
            confidence = confidence,
            inferenceTime = inferenceTime,
            allProbabilities = probabilities
        )
    }
    
    /**
     * Reset all validation state
     */
    fun reset() {
        predictionHistory.clear()
        consecutiveSleepingFrames = 0
        lastStableState = DriverState.FOCUSED
        lastRecognition = null
        println("🔄 Detection validator reset - Starting fresh with 'Focused' (ultra-strict mode)")
    }
    
    /**
     * Get current stable state
     */
    fun getCurrentStableState(): DriverState = lastStableState
    
    /**
     * Get last recognition
     */
    fun getLastRecognition(): Recognition? = lastRecognition
}


package com.example.dms_01.shared

/**
 * Detection configuration - shared between Android and iOS
 * Contains all the ultra-strict thresholds and validation rules
 */
object DetectionConfig {
    // ULTRA-STRICT confidence thresholds
    const val CONFIDENCE_THRESHOLD = 0.65f  // General threshold: 65%
    const val SLEEPING_CONFIDENCE_THRESHOLD = 0.85f  // VERY STRICT: 85% for Sleeping!
    const val STATE_CHANGE_THRESHOLD = 0.70f  // High threshold to change from stable state
    
    // Sleeping-specific strict requirements
    const val SLEEPING_CONSECUTIVE_FRAMES_REQUIRED = 5  // Need 5 consecutive frames
    const val SLEEPING_HISTORY_RATIO_REQUIRED = 0.70f  // Need 70% of history to be sleeping
    
    // History tracking
    const val MAX_HISTORY_SIZE = 10  // Track last 10 predictions
    const val MIN_HISTORY_FOR_SMOOTHING = 5  // Need at least 5 predictions before smoothing
    
    // Alert timing (in milliseconds)
    const val ALERT_THRESHOLD_MS = 10000L  // 10 seconds - alarm starts
    const val CALL_THRESHOLD_MS = 20000L   // 20 seconds - auto-call triggers
    
    // Frame processing
    const val FRAME_PROCESSING_INTERVAL_MS = 100L  // Process frames every 100ms (10 FPS)
    
    // Alert states
    val ALERT_STATES = setOf(
        DriverState.LOOKING_LEFT,
        DriverState.LOOKING_RIGHT,
        DriverState.LOOKING_DOWN,
        DriverState.SLEEPING
    )
    
    // Critical states (trigger auto-call)
    val CRITICAL_STATES = setOf(
        DriverState.SLEEPING,
        DriverState.LOOKING_DOWN
    )
    
    /**
     * Get color code for driver state (as hex string for cross-platform compatibility)
     */
    fun getStateColor(state: DriverState): String {
        return when (state) {
            DriverState.FOCUSED -> "#4CAF50"  // Green - Safe
            DriverState.LOOKING_LEFT, DriverState.LOOKING_RIGHT, DriverState.LOOKING_DOWN ->
                "#FFC107"  // Yellow - Warning
            DriverState.SLEEPING -> "#F44336"  // Red - Danger
        }
    }
}



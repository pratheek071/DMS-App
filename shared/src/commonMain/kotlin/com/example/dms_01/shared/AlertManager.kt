package com.example.dms_01.shared

/**
 * Alert management logic - shared between Android and iOS
 * Handles timing for 10-second alarm and 20-second auto-call
 */
class AlertManager {
    
    private var currentState = DriverState.FOCUSED
    private var stateStartTime = 0L
    private var isAlertActive = false
    
    /**
     * Callback interface for alert events (to be implemented by platform-specific code)
     */
    interface AlertCallback {
        fun onAlarmTriggered(state: DriverState, duration: Long)
        fun onAlarmStopped()
        fun onEmergencyCallTriggered(state: DriverState, duration: Long)
    }
    
    /**
     * Check if alert conditions are met
     * Returns AlertAction indicating what action should be taken
     */
    fun checkAlertConditions(
        newState: DriverState,
        currentTimeMillis: Long,
        callThresholdSeconds: Int = 20
    ): AlertAction {
        
        // State changed - reset timer
        if (newState != currentState) {
            currentState = newState
            stateStartTime = currentTimeMillis
            
            // If returning to safe state, stop alert
            if (newState == DriverState.FOCUSED) {
                isAlertActive = false
                return AlertAction.STOP_ALARM
            }
            
            println("🔄 State changed to: ${newState.displayName}")
            return AlertAction.NONE
        }
        
        // State is same - check duration
        val stateDuration = currentTimeMillis - stateStartTime
        
        // Get call threshold
        val callThresholdMs = callThresholdSeconds * 1000L
        
        // CRITICAL: Check if auto-call should be triggered
        if (DetectionConfig.CRITICAL_STATES.contains(currentState) && stateDuration >= callThresholdMs) {
            println("🚨 EMERGENCY! Driver ${currentState.displayName} for ${stateDuration / 1000}s - Triggering auto-call")
            return AlertAction.TRIGGER_EMERGENCY_CALL(currentState, stateDuration)
        }
        
        // Check if we should trigger alert (10+ seconds)
        if (DetectionConfig.ALERT_STATES.contains(currentState) && !isAlertActive) {
            if (stateDuration >= DetectionConfig.ALERT_THRESHOLD_MS) {
                isAlertActive = true
                println("🚨 Alert triggered: ${currentState.displayName} for ${stateDuration / 1000}s")
                return AlertAction.TRIGGER_ALARM(currentState, stateDuration)
            }
        }
        
        // Continue alarm if already active
        if (isAlertActive && DetectionConfig.ALERT_STATES.contains(currentState)) {
            return AlertAction.CONTINUE_ALARM
        }
        
        return AlertAction.NONE
    }
    
    /**
     * Get current state duration in milliseconds
     */
    fun getCurrentStateDuration(currentTimeMillis: Long): Long {
        return currentTimeMillis - stateStartTime
    }
    
    /**
     * Get current state
     */
    fun getCurrentState(): DriverState = currentState
    
    /**
     * Check if alert is active
     */
    fun isAlertCurrentlyActive(): Boolean = isAlertActive
    
    /**
     * Reset alert manager state
     */
    fun reset() {
        currentState = DriverState.FOCUSED
        stateStartTime = 0L
        isAlertActive = false
        println("🔄 Alert manager reset")
    }
    
    /**
     * Force stop alert
     */
    fun forceStopAlert() {
        isAlertActive = false
    }
}

/**
 * Actions that alert manager can return
 */
sealed class AlertAction {
    object NONE : AlertAction()
    object STOP_ALARM : AlertAction()
    object CONTINUE_ALARM : AlertAction()
    data class TRIGGER_ALARM(val state: DriverState, val duration: Long) : AlertAction()
    data class TRIGGER_EMERGENCY_CALL(val state: DriverState, val duration: Long) : AlertAction()
}



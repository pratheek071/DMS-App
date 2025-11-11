package com.example.dms_01.shared

/**
 * Represents the driver's current state
 * This enum is shared between Android and iOS
 */
enum class DriverState(val displayName: String, val isCritical: Boolean, val isWarning: Boolean) {
    FOCUSED("Focused", isCritical = false, isWarning = false),
    LOOKING_LEFT("Looking Left", isCritical = false, isWarning = true),
    LOOKING_RIGHT("Looking Right", isCritical = false, isWarning = true),
    LOOKING_DOWN("Looking Down", isCritical = true, isWarning = true),
    SLEEPING("Sleeping", isCritical = true, isWarning = true);
    
    companion object {
        fun fromIndex(index: Int): DriverState {
            return when(index) {
                0 -> FOCUSED
                1 -> LOOKING_LEFT
                2 -> LOOKING_RIGHT
                3 -> LOOKING_DOWN
                4 -> SLEEPING
                else -> FOCUSED
            }
        }
        
        fun fromString(name: String): DriverState {
            return values().find { it.displayName == name } ?: FOCUSED
        }
    }
}



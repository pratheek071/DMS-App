package com.example.dms_01.shared

/**
 * Recognition result from ML model
 * Shared between Android and iOS
 */
data class Recognition(
    val state: DriverState,
    val confidence: Float,
    val inferenceTime: Long,
    val allProbabilities: FloatArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as Recognition

        if (state != other.state) return false
        if (confidence != other.confidence) return false
        if (inferenceTime != other.inferenceTime) return false
        if (allProbabilities != null) {
            if (other.allProbabilities == null) return false
            if (!allProbabilities.contentEquals(other.allProbabilities)) return false
        } else if (other.allProbabilities != null) return false

        return true
    }

    override fun hashCode(): Int {
        var result = state.hashCode()
        result = 31 * result + confidence.hashCode()
        result = 31 * result + inferenceTime.hashCode()
        result = 31 * result + (allProbabilities?.contentHashCode() ?: 0)
        return result
    }
}



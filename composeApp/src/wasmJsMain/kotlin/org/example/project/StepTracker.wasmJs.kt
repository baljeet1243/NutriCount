package org.example.project

// Web implementation - placeholder
actual class StepTracker {
    actual fun isAvailable(): Boolean = false
    
    actual fun getTodaySteps(onResult: (Int) -> Unit, onError: (String) -> Unit) {
        onError("Step tracking not available on web")
    }
    
    actual fun calculateCaloriesFromSteps(steps: Int, weightKg: Double): Int = 0
}

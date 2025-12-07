package org.example.project

// iOS implementation - placeholder for now
actual class StepTracker {
    actual fun isAvailable(): Boolean = false
    
    actual fun getTodaySteps(onResult: (Int) -> Unit, onError: (String) -> Unit) {
        onError("Step tracking not implemented for iOS yet")
    }
    
    actual fun calculateCaloriesFromSteps(steps: Int, weightKg: Double): Int = 0
}

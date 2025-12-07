package org.example.project

// Common interface for step tracking across platforms
expect class StepTracker {
    fun isAvailable(): Boolean
    fun getTodaySteps(onResult: (Int) -> Unit, onError: (String) -> Unit)
    fun calculateCaloriesFromSteps(steps: Int, weightKg: Double): Int
}

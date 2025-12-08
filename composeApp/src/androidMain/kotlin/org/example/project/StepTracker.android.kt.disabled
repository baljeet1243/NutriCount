package org.example.project

import android.content.Context
import com.samsung.android.sdk.healthdata.*
import java.util.*
import kotlin.math.roundToInt

actual class StepTracker(private val context: Context) {
    
    private var healthDataStore: HealthDataStore? = null
    private var isConnected = false
    
    actual fun isAvailable(): Boolean {
        return try {
            val healthDataService = HealthDataService()
            healthDataService.initialize(context)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    // Initialize Samsung Health connection
    fun connect(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val healthDataService = HealthDataService()
        
        try {
            healthDataService.initialize(context)
        } catch (e: Exception) {
            onError("Samsung Health not available: ${e.message}")
            return
        }
        
        // Request permissions
        val permissions = setOf(
            HealthPermission(HealthPermission.READ, HealthConstants.StepCount.HEALTH_DATA_TYPE)
        )
        
        val listener = object : HealthDataStore.ConnectionListener() {
            override fun onConnected() {
                isConnected = true
                healthDataStore?.let {
                    if (hasPermissions(it, permissions)) {
                        onSuccess()
                    } else {
                        requestPermissions(it, permissions, onSuccess, onError)
                    }
                }
            }
            
            override fun onConnectionFailed(error: HealthConnectionErrorResult) {
                onError("Connection failed: ${error.errorCode}")
            }
            
            override fun onDisconnected() {
                isConnected = false
                healthDataStore = null
            }
        }
        
        healthDataStore = HealthDataStore(context, listener)
        healthDataStore?.connectService()
    }
    
    private fun hasPermissions(store: HealthDataStore, permissions: Set<HealthPermission>): Boolean {
        val resolver = HealthPermissionManager(store)
        return try {
            val result = resolver.isPermissionAcquired(permissions)
            result.containsKey(HealthConstants.StepCount.HEALTH_DATA_TYPE) &&
                    result[HealthConstants.StepCount.HEALTH_DATA_TYPE] == true
        } catch (e: Exception) {
            false
        }
    }
    
    private fun requestPermissions(
        store: HealthDataStore,
        permissions: Set<HealthPermission>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val resolver = HealthPermissionManager(store)
            resolver.requestPermissions(permissions, context as android.app.Activity)
                .setResultListener { result ->
                    if (result.contains(HealthConstants.StepCount.HEALTH_DATA_TYPE)) {
                        onSuccess()
                    } else {
                        onError("Permission denied")
                    }
                }
        } catch (e: Exception) {
            onError("Permission request failed: ${e.message}")
        }
    }
    
    // Get today's step count
    actual fun getTodaySteps(onResult: (Int) -> Unit, onError: (String) -> Unit) {
        if (!isConnected) {
            connect(
                onSuccess = { getTodaySteps(onResult, onError) },
                onError = onError
            )
            return
        }
        
        healthDataStore?.let { store ->
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val startTime = calendar.timeInMillis
            
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val endTime = calendar.timeInMillis
            
            val request = HealthDataResolver.ReadRequest.Builder()
                .setDataType(HealthConstants.StepCount.HEALTH_DATA_TYPE)
                .setProperties(arrayOf(HealthConstants.StepCount.COUNT))
                .setLocalTimeRange(
                    HealthConstants.StepCount.START_TIME, HealthConstants.StepCount.TIME_OFFSET,
                    startTime, endTime
                )
                .build()
            
            try {
                val resolver = HealthDataResolver(store, null)
                resolver.read(request).setResultListener { result ->
                    var totalSteps = 0
                    try {
                        result.iterator().forEach { data ->
                            totalSteps += data.getInt(HealthConstants.StepCount.COUNT)
                        }
                        onResult(totalSteps)
                    } finally {
                        result.close()
                    }
                }
            } catch (e: Exception) {
                onError("Failed to read steps: ${e.message}")
            }
        } ?: onError("Health data store not connected")
    }
    
    // Calculate calories burned from steps
    // Formula: calories = steps * weight_kg * 0.0005 (more accurate with weight)
    actual fun calculateCaloriesFromSteps(steps: Int, weightKg: Double): Int {
        return (steps * weightKg * 0.0005).roundToInt()
    }
    
    fun disconnect() {
        healthDataStore?.disconnectService()
        healthDataStore = null
        isConnected = false
    }
}

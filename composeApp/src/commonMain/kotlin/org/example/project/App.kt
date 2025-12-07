package org.example.project

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    MaterialTheme {
        AppScaffold()
    }
}

@Composable
fun AppScaffold() {
    var showProfile by remember { mutableStateOf(false) }
    var profile by remember { mutableStateOf(UserProfile.empty()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NutriCount") },
                actions = {
                    IconButton(onClick = { showProfile = !showProfile }) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (showProfile) {
                ProfileScreen(profile = profile, onProfileSave = { profile = it; showProfile = false })
            } else {
                NutriCountScreen(profile = profile)
            }
        }
    }
}

@Composable
fun NutriCountScreen(profile: UserProfile = UserProfile.empty()) {
    // State Variables
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var isMale by remember { mutableStateOf(true) } // Simple Toggle
    var selectedActivity by remember { mutableStateOf(ActivityLevel.SEDENTARY) }
    var result by remember { mutableStateOf<NutriResult?>(null) }

    // Initialize from profile if present
    LaunchedEffect(profile) {
        if (profile.name.isNotBlank()) {
            weight = if (profile.weightKg > 0.0) profile.weightKg.toString() else weight
            height = if (profile.heightCm > 0.0) profile.heightCm.toString() else height
            age = if (profile.age > 0) profile.age.toString() else age
            isMale = profile.gender == Gender.MALE
            selectedActivity = profile.activity
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("NutriCount Calculator", style = MaterialTheme.typography.h4)

        // Inputs
        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it },
            label = { Text("Greutate (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedTextField(
            value = height,
            onValueChange = { height = it },
            label = { Text("Înălțime (cm)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedTextField(
            value = age,
            onValueChange = { age = it },
            label = { Text("Vârstă (ani)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        // Gender Switch
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Feminin")
            Switch(checked = isMale, onCheckedChange = { isMale = it })
            Text("Masculin")
        }

        // Activity Dropdown (Simplified as Buttons for now)
        Text("Nivel Activitate:", style = MaterialTheme.typography.subtitle1)
        ActivityLevel.values().forEach { level ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = (selectedActivity == level),
                    onClick = { selectedActivity = level }
                )
                Text(level.label)
            }
        }

        Button(
            onClick = {
                val w = weight.toDoubleOrNull()
                val h = height.toDoubleOrNull()
                val a = age.toIntOrNull()

                if (w != null && h != null && a != null) {
                    result = NutriCalculator.calculateNeeds(
                        weight = w,
                        height = h,
                        age = a,
                        gender = if (isMale) Gender.MALE else Gender.FEMALE,
                        activity = selectedActivity
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculează")
        }

        // Results Display
        result?.let { res ->
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Text("IMC: ${res.bmi.format(2)} (${res.bmiCategory})", style = MaterialTheme.typography.h6)

            Text("Necesar Energetic: ${res.dailyCalories.format(0)} kcal/zi",
                style = MaterialTheme.typography.h5,
                color = MaterialTheme.colors.primary
            )

            Text("Greutate Ideală: ${res.idealWeight.format(1)} kg")

            if (res.adjustedWeight != null) {
                Text("Greutate Adaptată (GA): ${res.adjustedWeight.format(1)} kg",
                    color = MaterialTheme.colors.secondary)
            }

            Spacer(modifier = Modifier.height(8.dp))
            res.messages.forEach { msg ->
                Text("• $msg", style = MaterialTheme.typography.body2)
            }
        }
    }
}

// Helper extension to format doubles
fun Double.format(digits: Int): String {
    val multiplier = when(digits) {
        0 -> 1.0
        1 -> 10.0
        2 -> 100.0
        else -> 1000.0
    }
    val rounded = kotlin.math.round(this * multiplier) / multiplier
    return rounded.toString()
}
package org.example.project

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview

data class UserProfile(
    val name: String,
    val age: Int,
    val heightCm: Double,
    val weightKg: Double,
    val gender: Gender,
    val activity: ActivityLevel,
    val targetCalories: Double
) {
    companion object {
        fun empty() = UserProfile("", 0, 0.0, 0.0, Gender.MALE, ActivityLevel.SEDENTARY, 2000.0)
    }
}

@Composable
fun ProfileScreen(profile: UserProfile, onProfileSave: (UserProfile) -> Unit) {
    var name by remember { mutableStateOf(profile.name) }
    var age by remember { mutableStateOf(if (profile.age > 0) profile.age.toString() else "") }
    var height by remember { mutableStateOf(if (profile.heightCm > 0.0) profile.heightCm.toString() else "") }
    var weight by remember { mutableStateOf(if (profile.weightKg > 0.0) profile.weightKg.toString() else "") }
    var gender by remember { mutableStateOf(profile.gender) }
    var activity by remember { mutableStateOf(profile.activity) }
    var target by remember { mutableStateOf(profile.targetCalories.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Profil Utilizator", style = MaterialTheme.typography.h5)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nume") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = age,
                onValueChange = { age = it.filter { ch -> ch.isDigit() } },
                label = { Text("Vârstă") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = height,
                onValueChange = { height = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Înălțime (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("Greutate (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Gen:")
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = gender == Gender.FEMALE, onClick = { gender = Gender.FEMALE })
            Text("Femeie")
            Spacer(modifier = Modifier.width(12.dp))
            RadioButton(selected = gender == Gender.MALE, onClick = { gender = Gender.MALE })
            Text("Bărbat")
        }

        Text("Nivel activitate:")
        Column {
            ActivityLevel.values().forEach { level ->
                Row(modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(value = activity == level, onValueChange = { if (it) activity = level }),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = activity == level, onClick = { activity = level })
                    Text(level.label)
                }
            }
        }

        OutlinedTextField(
            value = target,
            onValueChange = { target = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("Obiectiv calorii (kcal/zi)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = {
                // Cancel: simply call save with existing profile
                onProfileSave(profile)
            }, modifier = Modifier.weight(1f)) {
                Text("Anulează")
            }

            Button(onClick = {
                val a = age.toIntOrNull() ?: 0
                val h = height.toDoubleOrNull() ?: 0.0
                val w = weight.toDoubleOrNull() ?: 0.0
                val t = target.toDoubleOrNull() ?: 2000.0
                val newProfile = UserProfile(name.trim(), a, h, w, gender, activity, t)
                onProfileSave(newProfile)
            }, modifier = Modifier.weight(1f)) {
                Text("Salvează")
            }
        }
    }
}

@Preview
@Composable
fun ProfilePreview() {
    ProfileScreen(UserProfile.empty(), onProfileSave = {})
}

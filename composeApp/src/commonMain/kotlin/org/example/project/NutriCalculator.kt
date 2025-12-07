package org.example.project

import kotlin.math.pow

enum class Gender { MALE, FEMALE }

enum class ActivityLevel(val factor: Double, val label: String) {
    SEDENTARY(1.2, "Sedentar (Fără exercițiu)"),
    LIGHT(1.375, "Ușoară (Exercițiu ușor 1-3 zile/săptămână)"),
    MODERATE(1.55, "Moderată (Exercițiu moderat 3-5 zile/săptămână)"),
    ACTIVE(1.725, "Activă (Exercițiu intens 6-7 zile/săptămână)"),
    VERY_ACTIVE(1.9, "Foarte Activă (Exercițiu foarte intens zilnic)")
}

data class NutriResult(
    val bmi: Double,
    val bmiCategory: String,
    val dailyCalories: Double,
    val idealWeight: Double,
    val adjustedWeight: Double?, // Only if BMI > 30
    val messages: List<String>
)

object NutriCalculator {

    // PDF Source 2-4: BMI Calculation & Categories
    fun calculateBMI(weightKg: Double, heightCm: Double): Double {
        val heightM = heightCm / 100.0
        return weightKg / (heightM * heightM)
    }

    fun getBMICategory(bmi: Double): String {
        return when {
            bmi < 18.5 -> "Subponderal"
            bmi < 25.0 -> "Normoponderal"
            bmi < 30.0 -> "Supraponderal"
            bmi < 35.0 -> "Obezitate Grad 1"
            bmi < 40.0 -> "Obezitate Grad 2"
            else -> "Obezitate Grad 3"
        }
    }

    // PDF Source 14, 17, 18: Ideal Weight (Formula interpreted from notes)
    // Formula: 50 + 0.75 * (cm - 150) + (Age - 20) / 4
    // Note: Applying 0.9 factor for females as suggested by "0.9 la fete"
    fun calculateIdealWeight(heightCm: Double, age: Int, gender: Gender): Double {
        val base = 50 + 0.75 * (heightCm - 150) + (age - 20) / 4.0
        return if (gender == Gender.FEMALE) base * 0.9 else base
    }

    // PDF Source 15: Adjusted Weight (GA)
    // GA = Ideal + 0.25 * (Actual - Ideal)
    fun calculateAdjustedWeight(actualWeight: Double, idealWeight: Double): Double {
        return idealWeight + 0.25 * (actualWeight - idealWeight)
    }

    // PDF Source 5-7: Harris-Benedict RMR
    fun calculateRMR(weight: Double, heightCm: Double, age: Int, gender: Gender): Double {
        return if (gender == Gender.FEMALE) {
            655 + (9.5 * weight) + (1.8 * heightCm) - (4.7 * age)
        } else {
            66.5 + (13.7 * weight) + (5.0 * heightCm) - (6.8 * age)
        }
    }

    // Main Calculation Logic
    fun calculateNeeds(
        weight: Double,
        height: Double,
        age: Int,
        gender: Gender,
        activity: ActivityLevel
    ): NutriResult {
        val bmi = calculateBMI(weight, height)
        val bmiCat = getBMICategory(bmi)
        val idealWeight = calculateIdealWeight(height, age, gender)
        val messages = mutableListOf<String>()

        // PDF Source 11: If BMI > 30, use Adjusted Weight (GA) for RMR
        var weightForCalc = weight
        var adjustedWeight: Double? = null

        if (bmi >= 30) {
            val ga = calculateAdjustedWeight(weight, idealWeight)
            weightForCalc = ga
            adjustedWeight = ga
            messages.add("Calcul bazat pe Greutatea Adaptată (IMC > 30)")
        }

        // PDF Source 10: Final Formula = RMR * Activity * 1.1 (TEF?)
        val rmr = calculateRMR(weightForCalc, height, age, gender)
        val totalCalories = rmr * activity.factor * 1.1

        // PDF Source 22: Underweight Warning
        if (bmi < 18.5) {
            messages.add("Recomandare: Suplimentare 500-1000 kcal (consultă specialist!)")
        }

        // PDF Source 29-32: Macronutrients
        messages.add("Macros: 50% Carbo, 30% Lipide, 20% Proteine")

        return NutriResult(bmi, bmiCat, totalCalories, idealWeight, adjustedWeight, messages)
    }
}

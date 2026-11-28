package com.salman.health.shared.calc

/** Body Mass Index: weight(kg) / height(m)^2. */
object BmiCalculator {

    fun calculate(weightKg: Double, heightCm: Double): Double {
        require(weightKg > 0) { "weightKg must be > 0" }
        require(heightCm > 0) { "heightCm must be > 0" }
        val heightM = heightCm / 100.0
        return weightKg / (heightM * heightM)
    }

    fun category(bmi: Double): BmiCategory = when {
        bmi < 18.5 -> BmiCategory.UNDERWEIGHT
        bmi < 25.0 -> BmiCategory.NORMAL
        bmi < 30.0 -> BmiCategory.OVERWEIGHT
        else -> BmiCategory.OBESE
    }
}

enum class BmiCategory { UNDERWEIGHT, NORMAL, OVERWEIGHT, OBESE }

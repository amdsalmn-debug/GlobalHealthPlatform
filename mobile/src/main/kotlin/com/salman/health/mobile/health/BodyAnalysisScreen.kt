package com.salman.health.mobile.health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.salman.health.shared.calc.BmiCategory
import com.salman.health.shared.model.ActivityLevel
import com.salman.health.shared.model.Gender
import com.salman.health.shared.model.Goal

@Composable
fun BodyAnalysisScreen(viewModel: BodyAnalysisViewModel = hiltViewModel()) {
    val formState by viewModel.formState.collectAsState()
    val result = viewModel.computeResult()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Vücut ve Sağlık Analizi", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = formState.heightCm,
            onValueChange = viewModel::onHeightChange,
            label = { Text("Boy (cm)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = formState.weightKg,
            onValueChange = viewModel::onWeightChange,
            label = { Text("Kilo (kg)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = formState.ageYears,
            onValueChange = viewModel::onAgeChange,
            label = { Text("Yaş") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Text("Cinsiyet", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Gender.entries.forEach { gender ->
                FilterChip(
                    selected = formState.gender == gender,
                    onClick = { viewModel.onGenderChange(gender) },
                    label = { Text(if (gender == Gender.MALE) "Erkek" else "Kadın") },
                )
            }
        }

        Text("Aktivite Seviyesi", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActivityLevel.entries.forEach { level ->
                FilterChip(
                    selected = formState.activityLevel == level,
                    onClick = { viewModel.onActivityLevelChange(level) },
                    label = { Text(activityLevelLabel(level)) },
                )
            }
        }

        Text("Hedef", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Goal.entries.forEach { goal ->
                FilterChip(
                    selected = formState.goal == goal,
                    onClick = { viewModel.onGoalChange(goal) },
                    label = { Text(goalLabel(goal)) },
                )
            }
        }

        Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth()) {
            Text("Kaydet")
        }
        if (formState.saved) {
            Text("Profil kaydedildi.", color = MaterialTheme.colorScheme.primary)
        }

        result?.let { ResultCard(it) }
    }
}

@Composable
private fun ResultCard(result: BodyAnalysisResult) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Sonuçlar", style = MaterialTheme.typography.titleMedium)
            Text("BMI: ${"%.1f".format(result.bmi)} (${bmiCategoryLabel(result.bmiCategory)})")
            Text("BMR: ${result.bmr.toInt()} kcal/gün")
            Text("Bakım kalorisi (TDEE): ${result.maintenanceCalories.toInt()} kcal/gün")
            Text("Hedefe yönelik kalori: ${result.targetCalories.toInt()} kcal/gün")
            Text("Günlük su ihtiyacı: ${(result.dailyWaterMl / 1000).let { "%.1f".format(it) }} L")
        }
    }
}

private fun activityLevelLabel(level: ActivityLevel): String = when (level) {
    ActivityLevel.SEDENTARY -> "Hareketsiz"
    ActivityLevel.LIGHT -> "Az Hareketli"
    ActivityLevel.MODERATE -> "Orta"
    ActivityLevel.ACTIVE -> "Aktif"
    ActivityLevel.VERY_ACTIVE -> "Çok Aktif"
}

private fun goalLabel(goal: Goal): String = when (goal) {
    Goal.LOSE_WEIGHT -> "Kilo Ver"
    Goal.MAINTAIN -> "Koru"
    Goal.GAIN_MUSCLE -> "Kas Kazan"
}

private fun bmiCategoryLabel(categoryName: String): String = when (BmiCategory.valueOf(categoryName)) {
    BmiCategory.UNDERWEIGHT -> "Zayıf"
    BmiCategory.NORMAL -> "Normal"
    BmiCategory.OVERWEIGHT -> "Fazla Kilolu"
    BmiCategory.OBESE -> "Obez"
}

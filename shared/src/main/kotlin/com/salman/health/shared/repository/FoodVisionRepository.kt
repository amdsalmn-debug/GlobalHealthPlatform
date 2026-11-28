package com.salman.health.shared.repository

/** Result of analyzing a meal photo: one row per detected food/ingredient. */
data class FoodVisionAnalysis(
    val items: List<FoodVisionEntry>,
)

data class FoodVisionEntry(
    val name: String,
    val estimatedGrams: Double,
    val caloriesPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double,
    val sugarPer100g: Double,
    val sodiumMgPer100g: Double,
    val confidence: Double,
)

sealed interface FoodVisionResult {
    data class Success(val analysis: FoodVisionAnalysis) : FoodVisionResult
    data class NotConfigured(val message: String) : FoodVisionResult
    data class Error(val message: String) : FoodVisionResult
}

/** Abstraction over whichever Vision AI backend (Gemini Vision, OpenAI Vision, ...) is configured. */
interface FoodVisionRepository {
    suspend fun analyzePhoto(imageBytes: ByteArray): FoodVisionResult
}

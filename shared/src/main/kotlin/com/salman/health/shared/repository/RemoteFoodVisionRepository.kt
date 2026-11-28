package com.salman.health.shared.repository

import android.util.Base64
import com.salman.health.shared.network.foodvision.FoodVisionApi
import com.salman.health.shared.network.foodvision.FoodVisionConfig
import com.salman.health.shared.network.foodvision.FoodVisionRequest
import javax.inject.Inject

class RemoteFoodVisionRepository @Inject constructor(
    private val api: FoodVisionApi,
    private val config: FoodVisionConfig,
) : FoodVisionRepository {

    override suspend fun analyzePhoto(imageBytes: ByteArray): FoodVisionResult {
        if (!config.isConfigured) {
            return FoodVisionResult.NotConfigured(
                "AI yemek analizi backend'i yapılandırılmadı (FOOD_VISION_BASE_URL / API anahtarı eksik).",
            )
        }
        return try {
            val base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
            val response = api.analyzeMealPhoto(
                authorization = "Bearer ${config.backendApiKey}",
                request = FoodVisionRequest(imageBase64 = base64Image),
            )
            FoodVisionResult.Success(
                FoodVisionAnalysis(
                    items = response.items.map {
                        FoodVisionEntry(
                            name = it.name,
                            estimatedGrams = it.estimatedGrams,
                            caloriesPer100g = it.caloriesPer100g,
                            proteinPer100g = it.proteinPer100g,
                            carbsPer100g = it.carbsPer100g,
                            fatPer100g = it.fatPer100g,
                            fiberPer100g = it.fiberPer100g,
                            sugarPer100g = it.sugarPer100g,
                            sodiumMgPer100g = it.sodiumMgPer100g,
                            confidence = it.confidence,
                        )
                    },
                ),
            )
        } catch (e: Exception) {
            FoodVisionResult.Error(e.message ?: "Fotoğraf analiz edilemedi.")
        }
    }
}

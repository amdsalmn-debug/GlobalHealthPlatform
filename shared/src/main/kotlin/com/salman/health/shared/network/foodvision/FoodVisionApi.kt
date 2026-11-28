package com.salman.health.shared.network.foodvision

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Backend proxy contract for AI food-photo analysis. The app never calls Gemini Vision or
 * OpenAI Vision directly with an embedded key: it sends the photo to a configurable backend
 * endpoint (FOOD_VISION_BASE_URL), which holds the real provider key server-side and forwards
 * the request. Swapping Gemini <-> OpenAI only changes what runs behind that endpoint.
 */
interface FoodVisionApi {

    @POST("v1/analyze")
    suspend fun analyzeMealPhoto(
        @Header("Authorization") authorization: String,
        @Body request: FoodVisionRequest,
    ): FoodVisionResponse
}

data class FoodVisionRequest(
    /** Base64-encoded JPEG of the captured/selected meal photo. */
    val imageBase64: String,
)

data class FoodVisionResponse(
    val items: List<FoodVisionItem> = emptyList(),
)

data class FoodVisionItem(
    val name: String,
    val estimatedGrams: Double,
    val caloriesPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double = 0.0,
    val sugarPer100g: Double = 0.0,
    val sodiumMgPer100g: Double = 0.0,
    val confidence: Double = 0.0,
)

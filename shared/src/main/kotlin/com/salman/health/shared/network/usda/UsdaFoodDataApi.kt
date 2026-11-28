package com.salman.health.shared.network.usda

import retrofit2.http.GET
import retrofit2.http.Query

/** USDA FoodData Central: raw and processed food composition data maintained by the US Dept of Agriculture. */
interface UsdaFoodDataApi {

    @GET("fdc/v1/foods/search")
    suspend fun searchFoods(
        @Query("query") query: String,
        @Query("api_key") apiKey: String,
        @Query("pageSize") pageSize: Int = 20,
    ): UsdaSearchResponse

    companion object {
        const val BASE_URL = "https://api.nal.usda.gov/"
    }
}

data class UsdaSearchResponse(
    val foods: List<UsdaFood> = emptyList(),
    val totalHits: Int = 0,
)

data class UsdaFood(
    val fdcId: Long = 0,
    val description: String = "",
    val servingSize: Double? = null,
    val servingSizeUnit: String? = null,
    val foodNutrients: List<UsdaFoodNutrient> = emptyList(),
) {
    /** Resolves a nutrient's per-100g amount by its USDA nutrient number (e.g. "208" = Energy kcal). */
    fun nutrientValue(nutrientNumber: String): Double? =
        foodNutrients.firstOrNull { it.nutrientNumber == nutrientNumber }?.value

    companion object NutrientNumbers {
        const val ENERGY_KCAL = "208"
        const val PROTEIN = "203"
        const val CARBS = "205"
        const val FAT = "204"
        const val FIBER = "291"
        const val SUGAR = "269"
        const val SODIUM_MG = "307"
    }
}

data class UsdaFoodNutrient(
    val nutrientId: Long = 0,
    val nutrientName: String? = null,
    val nutrientNumber: String? = null,
    val unitName: String? = null,
    val value: Double? = null,
)

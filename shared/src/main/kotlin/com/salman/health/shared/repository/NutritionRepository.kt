package com.salman.health.shared.repository

import com.salman.health.shared.db.dao.FoodItemDao
import com.salman.health.shared.db.entity.FoodItemEntity
import com.salman.health.shared.network.openfoodfacts.OpenFoodFactsApi
import com.salman.health.shared.network.usda.UsdaFood
import com.salman.health.shared.network.usda.UsdaFoodDataApi
import javax.inject.Inject
import javax.inject.Named

/**
 * Looks up food composition across three sources, cheapest/most-specific first:
 * 1. The local Room cache (previously looked-up or AI-detected items).
 * 2. Open Food Facts by barcode (packaged products worldwide).
 * 3. USDA FoodData Central by name search (raw + processed foods, including non-barcoded ones).
 */
class NutritionRepository @Inject constructor(
    private val foodItemDao: FoodItemDao,
    private val openFoodFactsApi: OpenFoodFactsApi,
    private val usdaFoodDataApi: UsdaFoodDataApi,
    @Named("usdaApiKey") private val usdaApiKey: String,
) {

    suspend fun findByBarcode(barcode: String): FoodItemEntity? {
        foodItemDao.getByBarcode(barcode)?.let { return it }

        val response = runCatching { openFoodFactsApi.getProductByBarcode(barcode) }.getOrNull()
        val product = response?.product?.takeIf { response.status == 1 } ?: return null
        val nutriments = product.nutriments ?: return null

        val entity = FoodItemEntity(
            name = product.product_name?.takeIf { it.isNotBlank() } ?: "Bilinmeyen ürün",
            barcode = barcode,
            source = "OPEN_FOOD_FACTS",
            caloriesPer100g = nutriments.energy_kcal_100g ?: 0.0,
            proteinPer100g = nutriments.proteins_100g ?: 0.0,
            carbsPer100g = nutriments.carbohydrates_100g ?: 0.0,
            fatPer100g = nutriments.fat_100g ?: 0.0,
            fiberPer100g = nutriments.fiber_100g ?: 0.0,
            sugarPer100g = nutriments.sugars_100g ?: 0.0,
            sodiumMgPer100g = (nutriments.sodium_100g ?: 0.0) * 1000.0, // OFF reports sodium in g
        )
        val id = foodItemDao.insert(entity)
        return entity.copy(id = id)
    }

    suspend fun searchByName(query: String): List<FoodItemEntity> {
        val cached = foodItemDao.search(query)
        if (cached.isNotEmpty()) return cached

        val results = mutableListOf<FoodItemEntity>()

        runCatching { openFoodFactsApi.searchProducts(query) }.getOrNull()?.products?.forEach { product ->
            val nutriments = product.nutriments ?: return@forEach
            results += FoodItemEntity(
                name = product.product_name?.takeIf { it.isNotBlank() } ?: query,
                barcode = product.code,
                source = "OPEN_FOOD_FACTS",
                caloriesPer100g = nutriments.energy_kcal_100g ?: 0.0,
                proteinPer100g = nutriments.proteins_100g ?: 0.0,
                carbsPer100g = nutriments.carbohydrates_100g ?: 0.0,
                fatPer100g = nutriments.fat_100g ?: 0.0,
                fiberPer100g = nutriments.fiber_100g ?: 0.0,
                sugarPer100g = nutriments.sugars_100g ?: 0.0,
                sodiumMgPer100g = (nutriments.sodium_100g ?: 0.0) * 1000.0,
            )
        }

        if (usdaApiKey.isNotBlank()) {
            runCatching { usdaFoodDataApi.searchFoods(query = query, apiKey = usdaApiKey) }
                .getOrNull()?.foods?.forEach { food -> results += food.toFoodItemEntity() }
        }

        results.forEach { foodItemDao.insert(it) }
        return results
    }

    suspend fun saveAiDetectedItem(entry: FoodVisionEntry): Long =
        foodItemDao.insert(
            FoodItemEntity(
                name = entry.name,
                source = "AI_VISION",
                caloriesPer100g = entry.caloriesPer100g,
                proteinPer100g = entry.proteinPer100g,
                carbsPer100g = entry.carbsPer100g,
                fatPer100g = entry.fatPer100g,
                fiberPer100g = entry.fiberPer100g,
                sugarPer100g = entry.sugarPer100g,
                sodiumMgPer100g = entry.sodiumMgPer100g,
            ),
        )

    private fun UsdaFood.toFoodItemEntity(): FoodItemEntity {
        // USDA figures are per the food's reported serving, which for "branded" entries is
        // frequently 100g; for raw/generic entries treat the reported value as per-100g, the
        // common convention for their "foundation" and "sr_legacy" data types.
        return FoodItemEntity(
            name = description,
            source = "USDA",
            caloriesPer100g = nutrientValue(UsdaFood.ENERGY_KCAL) ?: 0.0,
            proteinPer100g = nutrientValue(UsdaFood.PROTEIN) ?: 0.0,
            carbsPer100g = nutrientValue(UsdaFood.CARBS) ?: 0.0,
            fatPer100g = nutrientValue(UsdaFood.FAT) ?: 0.0,
            fiberPer100g = nutrientValue(UsdaFood.FIBER) ?: 0.0,
            sugarPer100g = nutrientValue(UsdaFood.SUGAR) ?: 0.0,
            sodiumMgPer100g = nutrientValue(UsdaFood.SODIUM_MG) ?: 0.0,
        )
    }
}

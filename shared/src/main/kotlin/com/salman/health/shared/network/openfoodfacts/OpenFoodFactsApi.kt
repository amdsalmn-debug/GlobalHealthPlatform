package com.salman.health.shared.network.openfoodfacts

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Open Food Facts: free, barcode-indexed database of millions of packaged food products worldwide. */
interface OpenFoodFactsApi {

    @GET("api/v2/product/{barcode}.json")
    suspend fun getProductByBarcode(
        @Path("barcode") barcode: String,
        @Query("fields") fields: String = DEFAULT_FIELDS,
    ): OffProductResponse

    @GET("cgi/search.pl")
    suspend fun searchProducts(
        @Query("search_terms") query: String,
        @Query("search_simple") searchSimple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): OffSearchResponse

    companion object {
        const val BASE_URL = "https://world.openfoodfacts.org/"
        const val DEFAULT_FIELDS =
            "code,product_name,nutriments,serving_size,quantity,image_small_url"
    }
}

data class OffSearchResponse(
    val products: List<OffProduct> = emptyList(),
    val count: Int = 0,
)

data class OffProductResponse(
    val status: Int = 0,
    val product: OffProduct? = null,
)

data class OffProduct(
    val code: String? = null,
    val product_name: String? = null,
    val nutriments: OffNutriments? = null,
    val serving_size: String? = null,
    val quantity: String? = null,
    val image_small_url: String? = null,
)

/** Values are per-100g as returned by Open Food Facts' `_100g` suffixed fields. */
data class OffNutriments(
    // OFF's real JSON key uses a hyphen ("energy-kcal_100g"), which isn't a valid Kotlin
    // identifier, hence the explicit @Json mapping here.
    @Json(name = "energy-kcal_100g") val energy_kcal_100g: Double? = null,
    val proteins_100g: Double? = null,
    val carbohydrates_100g: Double? = null,
    val fat_100g: Double? = null,
    val fiber_100g: Double? = null,
    val sugars_100g: Double? = null,
    val sodium_100g: Double? = null,
)

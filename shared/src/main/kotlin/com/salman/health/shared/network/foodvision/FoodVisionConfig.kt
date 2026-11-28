package com.salman.health.shared.network.foodvision

/**
 * Supplied by the :mobile app (from BuildConfig, which in turn reads local.properties /
 * CI secrets) so the :shared module never hardcodes a backend URL or key.
 */
data class FoodVisionConfig(
    val baseUrl: String,
    val backendApiKey: String,
) {
    val isConfigured: Boolean get() = baseUrl.isNotBlank() && backendApiKey.isNotBlank()
}

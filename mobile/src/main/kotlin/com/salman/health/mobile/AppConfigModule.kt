package com.salman.health.mobile

import com.salman.health.shared.network.foodvision.FoodVisionConfig
import com.salman.health.shared.repository.FoodVisionRepository
import com.salman.health.shared.repository.RemoteFoodVisionRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

/** Wires BuildConfig-sourced secrets (never hardcoded in :shared) into the shared repositories. */
@Module
@InstallIn(SingletonComponent::class)
object AppConfigModule {

    @Provides
    @Singleton
    fun provideFoodVisionConfig(): FoodVisionConfig =
        FoodVisionConfig(
            baseUrl = BuildConfig.FOOD_VISION_BASE_URL,
            backendApiKey = BuildConfig.FOOD_VISION_API_KEY,
        )

    @Provides
    @Named("usdaApiKey")
    fun provideUsdaApiKey(): String = BuildConfig.USDA_API_KEY
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindsModule {

    @Binds
    abstract fun bindFoodVisionRepository(impl: RemoteFoodVisionRepository): FoodVisionRepository
}

package com.salman.health.shared.network

import com.salman.health.shared.network.foodvision.FoodVisionApi
import com.salman.health.shared.network.foodvision.FoodVisionConfig
import com.salman.health.shared.network.openfoodfacts.OpenFoodFactsApi
import com.salman.health.shared.network.usda.UsdaFoodDataApi
import com.salman.health.shared.network.weather.OpenMeteoApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @Named("openFoodFacts")
    fun provideOpenFoodFactsRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl(OpenFoodFactsApi.BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    @Provides
    @Singleton
    fun provideOpenFoodFactsApi(@Named("openFoodFacts") retrofit: Retrofit): OpenFoodFactsApi =
        retrofit.create(OpenFoodFactsApi::class.java)

    @Provides
    @Singleton
    @Named("usda")
    fun provideUsdaRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl(UsdaFoodDataApi.BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    @Provides
    @Singleton
    fun provideUsdaApi(@Named("usda") retrofit: Retrofit): UsdaFoodDataApi =
        retrofit.create(UsdaFoodDataApi::class.java)

    @Provides
    @Singleton
    @Named("foodVision")
    fun provideFoodVisionRetrofit(client: OkHttpClient, moshi: Moshi, config: FoodVisionConfig): Retrofit {
        val rawBaseUrl = config.baseUrl.ifBlank { "https://example.invalid/" }
        val normalizedBaseUrl = if (rawBaseUrl.endsWith("/")) rawBaseUrl else "$rawBaseUrl/"
        return Retrofit.Builder()
            .baseUrl(normalizedBaseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    fun provideFoodVisionApi(@Named("foodVision") retrofit: Retrofit): FoodVisionApi =
        retrofit.create(FoodVisionApi::class.java)

    @Provides
    @Singleton
    @Named("openMeteo")
    fun provideOpenMeteoRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl(OpenMeteoApi.BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    @Provides
    @Singleton
    fun provideOpenMeteoApi(@Named("openMeteo") retrofit: Retrofit): OpenMeteoApi =
        retrofit.create(OpenMeteoApi::class.java)
}

package com.example.simplecalorie.data.remote

import com.example.simplecalorie.data.local.FoodItemEntity
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.*
import java.util.concurrent.TimeUnit

interface OpenFoodFactsApi {

    @GET("api/v3.6/product/{barcode}.json?fields=code,product_name,product_name_de,brands,nutriments,serving_quantity")
    suspend fun getProductByBarcode(
        @Path("barcode") barcode: String
    ): OffSingleProductResponse

    @GET("cgi/search.pl?search_simple=1&action=process&json=1&page_size=25&fields=code,product_name,product_name_de,brands,nutriments,serving_quantity")
    suspend fun searchProducts(
        @Query("search_terms") query: String
    ): OffSearchResponse

    companion object {
        fun create(): OpenFoodFactsApi {
            val json = Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
                isLenient = true
            }

            val client = OkHttpClient.Builder()
                .connectTimeout(6, TimeUnit.SECONDS)
                .readTimeout(6, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("User-Agent", "SimpleCalorieAndroidApp/1.0 (test@test.de)")
                        .build()
                    chain.proceed(request)
                }
                .build()

            val contentType = "application/json".toMediaType()

            return Retrofit.Builder()
                .baseUrl("https://de.openfoodfacts.org/")
                .client(client)
                .addConverterFactory(json.asConverterFactory(contentType))
                .build()
                .create(OpenFoodFactsApi::class.java)
        }
    }
}

@Serializable
data class OffSingleProductResponse(
    @SerialName("status") val status: Int? = null,
    @SerialName("product") val product: OffProductDto? = null
)

@Serializable
data class OffSearchResponse(
    @SerialName("products") val products: List<OffProductDto>? = null
)

@Serializable
data class OffProductDto(
    @SerialName("code") val code: String? = null,
    @SerialName("product_name_de") val productNameDe: String? = null,
    @SerialName("product_name") val productName: String? = null,
    @SerialName("brands") val brands: String? = null,
    @SerialName("serving_quantity") val servingQuantity: Double? = null,
    @SerialName("nutriments") val nutriments: OffNutrimentsDto? = null
) {
    fun toEntity(): FoodItemEntity? {
        val displayName = (if (!productNameDe.isNullOrBlank()) productNameDe else productName)?.trim()
        if (displayName.isNullOrBlank()) return null

        val kcal = nutriments?.energyKcal100g
            ?: nutriments?.energyKj100g?.let { it / 4.184 }
            ?: 0.0

        return FoodItemEntity(
            id = code?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
            name = displayName,
            brand = brands?.split(",")?.firstOrNull()?.trim()?.takeIf { it.isNotBlank() },
            caloriesPer100g = kcal,
            proteinPer100g = nutriments?.proteins100g ?: 0.0,
            carbsPer100g = nutriments?.carbohydrates100g ?: 0.0,
            fatPer100g = nutriments?.fat100g ?: 0.0,
            fiberPer100g = nutriments?.fiber100g ?: 0.0,
            defaultServingGrams = servingQuantity?.takeIf { it in 5.0..1000.0 } ?: 100.0
        )
    }
}

@Serializable
data class OffNutrimentsDto(
    @SerialName("energy-kcal_100g") val energyKcal100g: Double? = null,
    @SerialName("energy-kj_100g") val energyKj100g: Double? = null,
    @SerialName("proteins_100g") val proteins100g: Double? = null,
    @SerialName("carbohydrates_100g") val carbohydrates100g: Double? = null,
    @SerialName("fat_100g") val fat100g: Double? = null,
    @SerialName("fiber_100g") val fiber100g: Double? = null
)

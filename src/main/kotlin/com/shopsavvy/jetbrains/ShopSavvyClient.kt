package com.shopsavvy.jetbrains

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

@Serializable
data class ProductDetails(
    val title: String,
    val shopsavvy: String,
    val brand: String? = null,
    val category: String? = null,
    val images: List<String>? = null,
    val barcode: String? = null,
    val amazon: String? = null,
    val model: String? = null
)

@Serializable
data class Offer(
    val id: String,
    val retailer: String? = null,
    val price: Double? = null,
    val currency: String? = null,
    val availability: String? = null,
    val condition: String? = null,
    @SerialName("URL")
    val url: String? = null
)

@Serializable
data class ProductWithOffers(
    val title: String,
    val shopsavvy: String,
    val brand: String? = null,
    val images: List<String>? = null,
    val offers: List<Offer> = emptyList()
)

@Serializable
data class SearchResponse(
    val success: Boolean,
    val data: List<ProductDetails> = emptyList()
)

@Serializable
data class OffersResponse(
    val success: Boolean,
    val data: List<ProductWithOffers> = emptyList()
)

class ShopSavvyClient(private val apiKey: String) {

    companion object {
        private const val BASE_URL = "https://api.shopsavvy.com/v1"
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    fun searchProducts(query: String): List<ProductDetails> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val request = Request.Builder()
            .url("$BASE_URL/products/search?q=$encoded")
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .header("User-Agent", "ShopSavvy-JetBrains-Plugin/1.0.0")
            .get()
            .build()

        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string() ?: return emptyList()
            if (!response.isSuccessful) throw RuntimeException("API error: ${response.code} $body")
            val result = json.decodeFromString<SearchResponse>(body)
            return result.data
        }
    }

    fun getOffers(identifier: String): List<ProductWithOffers> {
        val encoded = URLEncoder.encode(identifier, "UTF-8")
        val request = Request.Builder()
            .url("$BASE_URL/products/offers?ids=$encoded")
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .header("User-Agent", "ShopSavvy-JetBrains-Plugin/1.0.0")
            .get()
            .build()

        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string() ?: return emptyList()
            if (!response.isSuccessful) throw RuntimeException("API error: ${response.code} $body")
            val result = json.decodeFromString<OffersResponse>(body)
            return result.data
        }
    }
}

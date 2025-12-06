package com.example.bitora.data.api

import com.example.bitora.data.model.CryptoInfo
import com.example.bitora.data.model.CryptoPrice
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class CoinGeckoApi {
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val gson = Gson()
    
    private val baseUrl = "https://api.coingecko.com/api/v3"
    
    suspend fun getPrices(): Result<List<CryptoPrice>> = withContext(Dispatchers.IO) {
        try {
            val ids = CryptoPrice.SUPPORTED_CRYPTOS.joinToString(",") { it.id }
            val url = "$baseUrl/simple/price?ids=$ids&vs_currencies=eur"
            
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
            
            val response = client.newCall(request).execute()
            
            if (response.isSuccessful) {
                val body = response.body?.string() ?: return@withContext Result.failure(Exception("Empty response"))
                val type = object : TypeToken<Map<String, Map<String, Double>>>() {}.type
                val pricesMap: Map<String, Map<String, Double>> = gson.fromJson(body, type)
                
                val prices = CryptoPrice.SUPPORTED_CRYPTOS.mapNotNull { crypto ->
                    val eurPrice = pricesMap[crypto.id]?.get("eur")
                    if (eurPrice != null) {
                        CryptoPrice(
                            id = crypto.id,
                            name = crypto.name,
                            symbol = crypto.symbol,
                            priceEur = eurPrice
                        )
                    } else null
                }
                
                Result.success(prices)
            } else {
                Result.failure(Exception("API Error: ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}


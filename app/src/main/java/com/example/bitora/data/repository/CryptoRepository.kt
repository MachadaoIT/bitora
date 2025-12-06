package com.example.bitora.data.repository

import com.example.bitora.data.api.CoinGeckoApi
import com.example.bitora.data.model.CryptoPrice

class CryptoRepository {
    
    private val api = CoinGeckoApi()
    
    suspend fun getPrices(): Result<List<CryptoPrice>> {
        return api.getPrices()
    }
}


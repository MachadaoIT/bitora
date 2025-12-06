package com.example.bitora.data.model

data class CryptoPrice(
    val id: String,
    val name: String,
    val symbol: String,
    val priceEur: Double
) {
    companion object {
        val SUPPORTED_CRYPTOS = listOf(
            CryptoInfo("bitcoin", "Bitcoin", "BTC"),
            CryptoInfo("ethereum", "Ethereum", "ETH"),
            CryptoInfo("tether", "Tether", "USDT"),
            CryptoInfo("binancecoin", "BNB", "BNB"),
            CryptoInfo("ripple", "XRP", "XRP")
        )
    }
}

data class CryptoInfo(
    val id: String,
    val name: String,
    val symbol: String
)


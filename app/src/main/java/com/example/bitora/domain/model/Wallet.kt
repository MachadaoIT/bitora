package com.example.bitora.domain.model

data class Wallet(
    val bitcoin: Double = 0.0,
    val ethereum: Double = 0.0,
    val tether: Double = 0.0,
    val binancecoin: Double = 0.0,
    val ripple: Double = 0.0
) {
    fun getCryptoAmount(cryptoId: String): Double {
        return when (cryptoId) {
            "bitcoin" -> bitcoin
            "ethereum" -> ethereum
            "tether" -> tether
            "binancecoin" -> binancecoin
            "ripple" -> ripple
            else -> 0.0
        }
    }

    fun toMap(): Map<String, Double> {
        return mapOf(
            "bitcoin" to bitcoin,
            "ethereum" to ethereum,
            "tether" to tether,
            "binancecoin" to binancecoin,
            "ripple" to ripple
        )
    }

    companion object {
        fun fromMap(map: Map<String, Any>?): Wallet {
            if (map == null) return Wallet()
            return Wallet(
                bitcoin = (map["bitcoin"] as? Number)?.toDouble() ?: 0.0,
                ethereum = (map["ethereum"] as? Number)?.toDouble() ?: 0.0,
                tether = (map["tether"] as? Number)?.toDouble() ?: 0.0,
                binancecoin = (map["binancecoin"] as? Number)?.toDouble() ?: 0.0,
                ripple = (map["ripple"] as? Number)?.toDouble() ?: 0.0
            )
        }
    }
}


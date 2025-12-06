package com.example.bitora.domain.model

data class User(
    val uid: String = "",
    val email: String = "",
    val balance: Double = 0.0,
    val wallet: Wallet = Wallet()
)


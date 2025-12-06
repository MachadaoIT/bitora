package com.example.bitora.domain.model

import com.google.firebase.Timestamp

data class Transaction(
    val id: String = "",
    val type: TransactionType = TransactionType.DEPOSIT,
    val crypto: String? = null,
    val amount: Double = 0.0,
    val eurValue: Double = 0.0,
    val timestamp: Timestamp = Timestamp.now()
)

enum class TransactionType {
    DEPOSIT,
    BUY,
    SELL
}


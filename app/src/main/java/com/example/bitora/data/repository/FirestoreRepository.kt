package com.example.bitora.data.repository

import com.example.bitora.domain.model.Transaction
import com.example.bitora.domain.model.TransactionType
import com.example.bitora.domain.model.User
import com.example.bitora.domain.model.Wallet
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    
    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")
    
    suspend fun createUserProfile(uid: String, email: String, fcmToken: String?): Result<Unit> {
        return try {
            val userData = mutableMapOf<String, Any?>(
                "email" to email,
                "balance" to 0.0,
                "wallet" to Wallet().toMap(),
                "fcmToken" to fcmToken,
                "createdAt" to Timestamp.now()
            )
            usersCollection.document(uid).set(userData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateFcmToken(uid: String, fcmToken: String): Result<Unit> {
        return try {
            usersCollection.document(uid).update("fcmToken", fcmToken).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUserProfile(uid: String): Result<User> {
        return try {
            val document = usersCollection.document(uid).get().await()
            if (document.exists()) {
                val email = document.getString("email") ?: ""
                val balance = document.getDouble("balance") ?: 0.0
                val walletMap = document.get("wallet") as? Map<String, Any>
                val wallet = Wallet.fromMap(walletMap)
                
                Result.success(User(uid, email, balance, wallet))
            } else {
                Result.failure(Exception("User not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateBalance(uid: String, newBalance: Double): Result<Unit> {
        return try {
            usersCollection.document(uid).update("balance", newBalance).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateWallet(uid: String, wallet: Wallet): Result<Unit> {
        return try {
            usersCollection.document(uid).update("wallet", wallet.toMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun addTransaction(
        uid: String,
        type: TransactionType,
        crypto: String?,
        amount: Double,
        eurValue: Double
    ): Result<Unit> {
        return try {
            val transactionData = mapOf(
                "type" to type.name,
                "crypto" to crypto,
                "amount" to amount,
                "eurValue" to eurValue,
                "timestamp" to Timestamp.now()
            )
            usersCollection.document(uid)
                .collection("transactions")
                .add(transactionData)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getTransactions(uid: String): Result<List<Transaction>> {
        return try {
            val snapshot = usersCollection.document(uid)
                .collection("transactions")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val transactions = snapshot.documents.map { doc ->
                Transaction(
                    id = doc.id,
                    type = TransactionType.valueOf(doc.getString("type") ?: "DEPOSIT"),
                    crypto = doc.getString("crypto"),
                    amount = doc.getDouble("amount") ?: 0.0,
                    eurValue = doc.getDouble("eurValue") ?: 0.0,
                    timestamp = doc.getTimestamp("timestamp") ?: Timestamp.now()
                )
            }
            Result.success(transactions)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deposit(uid: String, amount: Double): Result<Unit> {
        return try {
            val user = getUserProfile(uid).getOrThrow()
            val newBalance = user.balance + amount
            updateBalance(uid, newBalance)
            addTransaction(uid, TransactionType.DEPOSIT, null, amount, amount)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun buyCrypto(uid: String, cryptoId: String, eurAmount: Double, cryptoAmount: Double): Result<Unit> {
        return try {
            val user = getUserProfile(uid).getOrThrow()
            
            if (user.balance < eurAmount) {
                return Result.failure(Exception("Saldo insuficiente"))
            }
            
            val newBalance = user.balance - eurAmount
            val currentCryptoAmount = user.wallet.getCryptoAmount(cryptoId)
            val newCryptoAmount = currentCryptoAmount + cryptoAmount
            
            val newWallet = when (cryptoId) {
                "bitcoin" -> user.wallet.copy(bitcoin = newCryptoAmount)
                "ethereum" -> user.wallet.copy(ethereum = newCryptoAmount)
                "tether" -> user.wallet.copy(tether = newCryptoAmount)
                "binancecoin" -> user.wallet.copy(binancecoin = newCryptoAmount)
                "ripple" -> user.wallet.copy(ripple = newCryptoAmount)
                else -> user.wallet
            }
            
            updateBalance(uid, newBalance)
            updateWallet(uid, newWallet)
            addTransaction(uid, TransactionType.BUY, cryptoId, cryptoAmount, eurAmount)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun sellCrypto(uid: String, cryptoId: String, eurAmount: Double, cryptoAmount: Double): Result<Unit> {
        return try {
            val user = getUserProfile(uid).getOrThrow()
            
            val currentCryptoAmount = user.wallet.getCryptoAmount(cryptoId)
            if (currentCryptoAmount < cryptoAmount) {
                return Result.failure(Exception("Quantidade insuficiente de $cryptoId"))
            }
            
            val newBalance = user.balance + eurAmount
            val newCryptoAmount = currentCryptoAmount - cryptoAmount
            
            val newWallet = when (cryptoId) {
                "bitcoin" -> user.wallet.copy(bitcoin = newCryptoAmount)
                "ethereum" -> user.wallet.copy(ethereum = newCryptoAmount)
                "tether" -> user.wallet.copy(tether = newCryptoAmount)
                "binancecoin" -> user.wallet.copy(binancecoin = newCryptoAmount)
                "ripple" -> user.wallet.copy(ripple = newCryptoAmount)
                else -> user.wallet
            }
            
            updateBalance(uid, newBalance)
            updateWallet(uid, newWallet)
            addTransaction(uid, TransactionType.SELL, cryptoId, cryptoAmount, eurAmount)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}


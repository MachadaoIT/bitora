package com.example.bitora.presentation.market

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bitora.data.model.CryptoPrice
import com.example.bitora.data.repository.AuthRepository
import com.example.bitora.data.repository.CryptoRepository
import com.example.bitora.data.repository.FirestoreRepository
import com.example.bitora.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MarketState(
    val isLoading: Boolean = true,
    val prices: List<CryptoPrice> = emptyList(),
    val user: User? = null,
    val error: String? = null,
    val successMessage: String? = null,
    val isProcessing: Boolean = false
)

class MarketViewModel : ViewModel() {
    
    private val authRepository = AuthRepository()
    private val cryptoRepository = CryptoRepository()
    private val firestoreRepository = FirestoreRepository()
    
    private val _state = MutableStateFlow(MarketState())
    val state: StateFlow<MarketState> = _state.asStateFlow()
    
    init {
        loadData()
    }
    
    fun loadData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            val uid = authRepository.currentUser?.uid
            if (uid == null) {
                _state.value = _state.value.copy(isLoading = false, error = "Utilizador não autenticado")
                return@launch
            }
            
            // Load user
            firestoreRepository.getUserProfile(uid)
                .onSuccess { user ->
                    _state.value = _state.value.copy(user = user)
                }
            
            // Load prices
            cryptoRepository.getPrices()
                .onSuccess { prices ->
                    _state.value = _state.value.copy(prices = prices, isLoading = false)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(isLoading = false, error = e.message)
                }
        }
    }
    
    fun buyCrypto(cryptoId: String, eurAmount: Double) {
        val price = _state.value.prices.find { it.id == cryptoId } ?: return
        val cryptoAmount = eurAmount / price.priceEur
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true, error = null, successMessage = null)
            
            val uid = authRepository.currentUser?.uid
            if (uid == null) {
                _state.value = _state.value.copy(isProcessing = false, error = "Utilizador não autenticado")
                return@launch
            }
            
            firestoreRepository.buyCrypto(uid, cryptoId, eurAmount, cryptoAmount)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isProcessing = false,
                        successMessage = "Compra realizada com sucesso!"
                    )
                    loadData()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isProcessing = false,
                        error = e.message ?: "Erro na compra"
                    )
                }
        }
    }
    
    fun sellCrypto(cryptoId: String, cryptoAmount: Double) {
        val price = _state.value.prices.find { it.id == cryptoId } ?: return
        val eurAmount = cryptoAmount * price.priceEur
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true, error = null, successMessage = null)
            
            val uid = authRepository.currentUser?.uid
            if (uid == null) {
                _state.value = _state.value.copy(isProcessing = false, error = "Utilizador não autenticado")
                return@launch
            }
            
            firestoreRepository.sellCrypto(uid, cryptoId, eurAmount, cryptoAmount)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isProcessing = false,
                        successMessage = "Venda realizada com sucesso!"
                    )
                    loadData()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isProcessing = false,
                        error = e.message ?: "Erro na venda"
                    )
                }
        }
    }
    
    fun clearMessages() {
        _state.value = _state.value.copy(error = null, successMessage = null)
    }
}


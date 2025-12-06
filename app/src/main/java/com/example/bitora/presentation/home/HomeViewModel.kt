package com.example.bitora.presentation.home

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

data class HomeState(
    val isLoading: Boolean = true,
    val user: User? = null,
    val prices: List<CryptoPrice> = emptyList(),
    val error: String? = null
)

class HomeViewModel : ViewModel() {
    
    private val authRepository = AuthRepository()
    private val firestoreRepository = FirestoreRepository()
    private val cryptoRepository = CryptoRepository()
    
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()
    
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
            
            // Load user profile
            firestoreRepository.getUserProfile(uid)
                .onSuccess { user ->
                    _state.value = _state.value.copy(user = user)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(error = e.message)
                }
            
            // Load crypto prices
            cryptoRepository.getPrices()
                .onSuccess { prices ->
                    _state.value = _state.value.copy(prices = prices, isLoading = false)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(isLoading = false, error = e.message)
                }
        }
    }
    
    fun calculateWalletValue(): Double {
        val user = _state.value.user ?: return 0.0
        val prices = _state.value.prices
        
        var total = 0.0
        prices.forEach { price ->
            val amount = user.wallet.getCryptoAmount(price.id)
            total += amount * price.priceEur
        }
        return total
    }
}


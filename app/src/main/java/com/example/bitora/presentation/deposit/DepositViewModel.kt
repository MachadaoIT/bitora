package com.example.bitora.presentation.deposit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bitora.data.repository.AuthRepository
import com.example.bitora.data.repository.FirestoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DepositState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class DepositViewModel : ViewModel() {
    
    private val authRepository = AuthRepository()
    private val firestoreRepository = FirestoreRepository()
    
    private val _state = MutableStateFlow(DepositState())
    val state: StateFlow<DepositState> = _state.asStateFlow()
    
    fun deposit(
        cardNumber: String,
        expiryDate: String,
        cvv: String,
        amount: String
    ) {
        // Validate card number (16 digits)
        val cleanCardNumber = cardNumber.replace(" ", "")
        if (cleanCardNumber.length != 16 || !cleanCardNumber.all { it.isDigit() }) {
            _state.value = _state.value.copy(error = "Número do cartão inválido (deve ter 16 dígitos)")
            return
        }
        
        // Validate expiry date (MM/YY)
        if (!expiryDate.matches(Regex("^(0[1-9]|1[0-2])/[0-9]{2}$"))) {
            _state.value = _state.value.copy(error = "Data de expiração inválida (formato: MM/AA)")
            return
        }
        
        // Validate CVV (3 digits)
        if (cvv.length != 3 || !cvv.all { it.isDigit() }) {
            _state.value = _state.value.copy(error = "CVV inválido (deve ter 3 dígitos)")
            return
        }
        
        // Validate amount
        val amountValue = amount.toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            _state.value = _state.value.copy(error = "Introduza um valor válido")
            return
        }
        
        if (amountValue > 10000) {
            _state.value = _state.value.copy(error = "O valor máximo por depósito é 10.000€")
            return
        }
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            val uid = authRepository.currentUser?.uid
            if (uid == null) {
                _state.value = _state.value.copy(isLoading = false, error = "Utilizador não autenticado")
                return@launch
            }
            
            firestoreRepository.deposit(uid, amountValue)
                .onSuccess {
                    _state.value = _state.value.copy(isLoading = false, success = true)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = e.message ?: "Erro no depósito"
                    )
                }
        }
    }
    
    fun resetState() {
        _state.value = DepositState()
    }
}


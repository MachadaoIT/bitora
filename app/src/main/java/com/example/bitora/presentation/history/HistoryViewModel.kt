package com.example.bitora.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bitora.data.repository.AuthRepository
import com.example.bitora.data.repository.FirestoreRepository
import com.example.bitora.domain.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HistoryState(
    val isLoading: Boolean = true,
    val transactions: List<Transaction> = emptyList(),
    val error: String? = null
)

class HistoryViewModel : ViewModel() {
    
    private val authRepository = AuthRepository()
    private val firestoreRepository = FirestoreRepository()
    
    private val _state = MutableStateFlow(HistoryState())
    val state: StateFlow<HistoryState> = _state.asStateFlow()
    
    init {
        loadTransactions()
    }
    
    fun loadTransactions() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            val uid = authRepository.currentUser?.uid
            if (uid == null) {
                _state.value = _state.value.copy(isLoading = false, error = "Utilizador não autenticado")
                return@launch
            }
            
            firestoreRepository.getTransactions(uid)
                .onSuccess { transactions ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        transactions = transactions
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = e.message ?: "Erro ao carregar histórico"
                    )
                }
        }
    }
}


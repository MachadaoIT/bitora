package com.example.bitora.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bitora.data.repository.AuthRepository
import com.example.bitora.data.repository.FirestoreRepository
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class AuthState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null
)

class AuthViewModel : ViewModel() {
    
    private val authRepository = AuthRepository()
    private val firestoreRepository = FirestoreRepository()
    
    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()
    
    init {
        _state.value = _state.value.copy(isLoggedIn = authRepository.isLoggedIn)
    }
    
    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = _state.value.copy(error = "Preencha todos os campos")
            return
        }
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            authRepository.login(email, password)
                .onSuccess { user ->
                    // Update FCM token on login
                    try {
                        val fcmToken = FirebaseMessaging.getInstance().token.await()
                        firestoreRepository.updateFcmToken(user.uid, fcmToken)
                    } catch (_: Exception) {
                        // Ignore FCM token errors on login
                    }
                    _state.value = _state.value.copy(isLoading = false, isLoggedIn = true)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = e.message ?: "Erro no login"
                    )
                }
        }
    }
    
    fun register(email: String, password: String, confirmPassword: String) {
        if (email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            _state.value = _state.value.copy(error = "Preencha todos os campos")
            return
        }
        
        if (password != confirmPassword) {
            _state.value = _state.value.copy(error = "As passwords não coincidem")
            return
        }
        
        if (password.length < 6) {
            _state.value = _state.value.copy(error = "A password deve ter pelo menos 6 caracteres")
            return
        }
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            authRepository.register(email, password)
                .onSuccess { user ->
                    // Get FCM token before creating user profile
                    val fcmToken = try {
                        FirebaseMessaging.getInstance().token.await()
                    } catch (_: Exception) {
                        null
                    }
                    
                    firestoreRepository.createUserProfile(user.uid, email, fcmToken)
                    _state.value = _state.value.copy(isLoading = false, isLoggedIn = true)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = e.message ?: "Erro no registo"
                    )
                }
        }
    }
    
    fun logout() {
        authRepository.logout()
        _state.value = AuthState(isLoggedIn = false)
    }
    
    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}

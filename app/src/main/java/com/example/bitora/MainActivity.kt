package com.example.bitora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.bitora.data.repository.AuthRepository
import com.example.bitora.presentation.navigation.NavGraph
import com.example.bitora.presentation.navigation.Screen
import com.example.bitora.ui.theme.BitoraTheme

class MainActivity : ComponentActivity() {
    
    private val authRepository = AuthRepository()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val startDestination = if (authRepository.isLoggedIn) {
            Screen.Main.route
        } else {
            Screen.Login.route
        }
        
        setContent {
            BitoraTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph(startDestination = startDestination)
                }
            }
        }
    }
}

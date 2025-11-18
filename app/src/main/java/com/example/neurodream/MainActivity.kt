package com.example.neurodream

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.neurodream.navigation.MainNavigation
import com.example.neurodream.ui.theme.NeurodreamTheme
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            // Inicializar Firebase explícitamente
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
            Log.d("MainActivity", "Firebase inicializado correctamente")
        } catch (e: Exception) {
            Log.e("MainActivity", "Error al inicializar Firebase: ${e.message}")
        }
        
        enableEdgeToEdge()
        setContent {
            NeurodreamTheme {
                MainNavigation()
            }
        }
    }
}
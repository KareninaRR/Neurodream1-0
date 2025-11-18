package com.example.neurodream.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.neurodream.ui.screens.*
import com.example.neurodream.ui.components.BottomNavigationBar
import com.example.neurodream.data.model.Recommendation
import com.example.neurodream.ui.viewmodel.AuthViewModel
import com.example.neurodream.ui.viewmodel.DashboardViewModel
import com.example.neurodream.ui.viewmodel.QuestionnaireViewModel
import com.example.neurodream.ui.viewmodel.SleepRecordViewModel
import androidx.compose.runtime.LaunchedEffect

/**
 * Navegación principal con pestañas inferiores
 */
@Composable
fun MainNavigation(
    navController: NavHostController = rememberNavController()
) {
    // ========================================
    // 🎯 MODO PRESENTACIÓN: BYPASS DE LOGIN
    // ========================================
    // ACTIVADO (true): App inicia directo en el dashboard, sin login
    // DESACTIVADO (false): App requiere login normal
    // 
    // Para DESACTIVAR después de la presentación:
    // Cambia 'true' a 'false' en la línea siguiente
    // ========================================
    val MODO_PRESENTACION = true
    
    // Crear un ViewModel compartido para toda la navegación
    val authViewModel = remember { AuthViewModel() }
    val authState by authViewModel.authState.collectAsState()
    
    val hasCompletedQuestionnaire by authViewModel.hasCompletedQuestionnaire.collectAsState()
    
    // Determinar pantalla de inicio
    val startDestination = if (MODO_PRESENTACION) {
        "main_tabs" // Modo presentación: directo al dashboard
    } else {
        // Modo normal: verificar autenticación
        when (authState) {
            is com.example.neurodream.ui.viewmodel.AuthState.Authenticated -> "main_tabs"
            else -> "login"
        }
    }
    
    // Navegación automática basada en estado de auth (solo en modo normal)
    if (!MODO_PRESENTACION) {
        LaunchedEffect(authState) {
            when (authState) {
                is com.example.neurodream.ui.viewmodel.AuthState.Unauthenticated -> {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
                is com.example.neurodream.ui.viewmodel.AuthState.Authenticated -> {
                    navController.navigate("main_tabs") {
                        popUpTo(0) { inclusive = true }
                    }
                }
                else -> {
                    // Estado de carga, no hacer nada
                }
            }
        }
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginClick = {
                    // La navegación se maneja automáticamente por el estado de autenticación
                },
                onRegisterClick = {
                    navController.navigate("register")
                },
                onForgotPasswordClick = {
                    navController.navigate("forgot_password")
                }
            )
        }
        
        composable("register") {
            RegisterWithQuestionnaireScreen(
                authViewModel = authViewModel,
                onRegistrationComplete = {
                    navController.navigate("main_tabs") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBackToLoginClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable("forgot_password") {
            ForgotPasswordScreen(
                authViewModel = authViewModel,
                onSendEmailClick = {
                    navController.popBackStack()
                },
                onBackToLoginClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable("home") {
            HomeScreen(
                authViewModel = authViewModel,
                onLogout = {
                    authViewModel.logout()
                }
            )
        }
        
        composable("questionnaire") {
            QuestionnaireScreen(
                authViewModel = authViewModel,
                onQuestionnaireCompleted = {
                    navController.navigate("main_tabs") {
                        popUpTo("questionnaire") { inclusive = true }
                    }
                }
            )
        }
        
        composable("main_tabs") {
            MainTabsScreen(
                authViewModel = authViewModel,
                navController = navController,
                modoPresentacion = MODO_PRESENTACION
            )
        }
        
        composable("sleep_record") {
            SleepRecordScreen(
                authViewModel = authViewModel,
                onRecordSaved = {
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

/**
 * Pantalla principal con pestañas inferiores
 */
@Composable
fun MainTabsScreen(
    authViewModel: AuthViewModel,
    navController: NavHostController,
    modoPresentacion: Boolean = false
) {
    var selectedTab by remember { mutableStateOf(0) }
    val dashboardViewModel = remember { DashboardViewModel() }
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Contenido de las pestañas
        when (selectedTab) {
            0 -> {
                // Dashboard Tab
                DashboardScreen(
                    authViewModel = authViewModel,
                    dashboardViewModel = dashboardViewModel,
                    onLogout = {
                        authViewModel.logout()
                    },
                    onAddSleepRecord = {
                        navController.navigate("sleep_record")
                    }
                )
            }
            1 -> {
                // Add Data Tab
                AddDataScreen(
                    onNavigateToSleepRecord = {
                        navController.navigate("sleep_record")
                    },
                    onNavigateToQuestionnaire = {
                        navController.navigate("questionnaire")
                    }
                )
            }
            2 -> {
                // Recommendations Tab
                RecommendationsScreen(
                    recommendations = emptyList<Recommendation>() // TODO: Obtener recomendaciones reales
                )
            }
            3 -> {
                // Profile Tab
                ProfileScreen(
                    userName = if (modoPresentacion) "Usuario Demo" else (authViewModel.currentUser.value?.name ?: "Usuario"),
                    userEmail = if (modoPresentacion) "demo@alumnos.udg.mx" else (authViewModel.currentUser.value?.email ?: "usuario@ejemplo.com"),
                    onLogout = {
                        if (!modoPresentacion) {
                            authViewModel.logout()
                        }
                        // En modo presentación, no hacer nada
                    },
                    onChangePhoto = {
                        // TODO: Implementar cambio de foto
                    }
                )
            }
        }
        
        // Barra de navegación inferior
        Box(
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            BottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    selectedTab = tab
                }
            )
        }
    }
}

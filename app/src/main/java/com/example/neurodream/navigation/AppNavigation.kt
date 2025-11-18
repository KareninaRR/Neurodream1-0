package com.example.neurodream.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.neurodream.ui.screens.ForgotPasswordScreen
import com.example.neurodream.ui.screens.HomeScreen
import com.example.neurodream.ui.screens.LoginScreen
import com.example.neurodream.ui.screens.RegisterScreen
import com.example.neurodream.ui.screens.QuestionnaireScreen
import com.example.neurodream.ui.screens.DashboardScreen
import com.example.neurodream.ui.screens.SleepRecordScreen
import com.example.neurodream.ui.viewmodel.AuthViewModel

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    // Crear un ViewModel compartido para toda la navegación
    val authViewModel = remember { AuthViewModel() }
    val authState by authViewModel.authState.collectAsState()
    
    // Determinar la pantalla de inicio basada en el estado de autenticación
    val hasCompletedQuestionnaire by authViewModel.hasCompletedQuestionnaire.collectAsState()
    val startDestination = when (authState) {
        is com.example.neurodream.ui.viewmodel.AuthState.Authenticated -> {
            when (hasCompletedQuestionnaire) {
                true -> "dashboard"
                false -> "questionnaire"
                null -> "home" // Estado de carga
            }
        }
        else -> "login"
    }
    
    // Manejar cambios de estado de autenticación
    LaunchedEffect(authState) {
        when (authState) {
            is com.example.neurodream.ui.viewmodel.AuthState.Unauthenticated -> {
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                }
            }
            is com.example.neurodream.ui.viewmodel.AuthState.Authenticated -> {
                when (hasCompletedQuestionnaire) {
                    true -> navController.navigate("dashboard") {
                        popUpTo(0) { inclusive = true }
                    }
                    false -> navController.navigate("questionnaire") {
                        popUpTo(0) { inclusive = true }
                    }
                    null -> navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            else -> {
                // Estado de carga, no hacer nada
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
                }
            )
        }
        
        composable("register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterClick = {
                    // La navegación se maneja automáticamente por el estado de autenticación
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
                    navController.navigate("dashboard") {
                        popUpTo("questionnaire") { inclusive = true }
                    }
                }
            )
        }
        
        composable("dashboard") {
            val dashboardViewModel = remember { com.example.neurodream.ui.viewmodel.DashboardViewModel() }
            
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

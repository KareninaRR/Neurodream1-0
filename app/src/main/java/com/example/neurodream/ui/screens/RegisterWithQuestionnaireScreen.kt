package com.example.neurodream.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.ui.theme.*
import com.example.neurodream.ui.viewmodel.AuthViewModel
import com.example.neurodream.ui.viewmodel.QuestionnaireViewModel

/**
 * Pantalla de registro que incluye el cuestionario como parte del proceso
 */
@Composable
fun RegisterWithQuestionnaireScreen(
    authViewModel: AuthViewModel,
    onRegistrationComplete: () -> Unit,
    onBackToLoginClick: () -> Unit
) {
    var currentStep by remember { mutableStateOf(0) } // 0: Registro, 1: Cuestionario
    val questionnaireViewModel = remember { QuestionnaireViewModel() }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        when (currentStep) {
            0 -> {
                // Paso 1: Registro
                RegisterStep(
                    authViewModel = authViewModel,
                    onRegisterSuccess = {
                        currentStep = 1 // Ir al cuestionario después del registro
                    },
                    onBackToLoginClick = onBackToLoginClick
                )
            }
            1 -> {
                // Paso 2: Cuestionario
                QuestionnaireStep(
                    questionnaireViewModel = questionnaireViewModel,
                    onQuestionnaireComplete = {
                        onRegistrationComplete()
                    }
                )
            }
        }
    }
}

@Composable
private fun RegisterStep(
    authViewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onBackToLoginClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Logo
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        color = AccentPurple,
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ND",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            Text(
                text = "Crear Cuenta",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            
            Text(
                text = "Paso 1 de 2: Información básica",
                fontSize = 14.sp,
                color = TextSecondary
            )
        }
        
        Spacer(modifier = Modifier.height(40.dp))
        
        // Formulario de registro
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre completo", color = TextHint, fontSize = 14.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPurple,
                        unfocusedBorderColor = BorderLight,
                        focusedLabelColor = AccentPurple,
                        unfocusedLabelColor = TextHint,
                        cursorColor = AccentPurple,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
            
            item {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo electrónico", color = TextHint, fontSize = 14.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPurple,
                        unfocusedBorderColor = BorderLight,
                        focusedLabelColor = AccentPurple,
                        unfocusedLabelColor = TextHint,
                        cursorColor = AccentPurple,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
            
            item {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña", color = TextHint, fontSize = 14.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        Text(
                            text = if (passwordVisible) "👁️" else "👁️‍🗨️",
                            fontSize = 16.sp,
                            modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPurple,
                        unfocusedBorderColor = BorderLight,
                        focusedLabelColor = AccentPurple,
                        unfocusedLabelColor = TextHint,
                        cursorColor = AccentPurple,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
            
            item {
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirmar contraseña", color = TextHint, fontSize = 14.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        Text(
                            text = if (confirmPasswordVisible) "👁️" else "👁️‍🗨️",
                            fontSize = 16.sp,
                            modifier = Modifier.clickable { confirmPasswordVisible = !confirmPasswordVisible }
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPurple,
                        unfocusedBorderColor = BorderLight,
                        focusedLabelColor = AccentPurple,
                        unfocusedLabelColor = TextHint,
                        cursorColor = AccentPurple,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Botón de registro
        Button(
            onClick = {
                if (password == confirmPassword) {
                    isLoading = true
                    authViewModel.registerWithEmail(email, password, name)
                } else {
                    errorMessage = "Las contraseñas no coinciden"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentPurple
            ),
            shape = RoundedCornerShape(12.dp),
            enabled = !isLoading && name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = "Crear Cuenta",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        
        // Manejar resultado del registro
        val authState by authViewModel.authState.collectAsState()
        val authErrorMessage by authViewModel.errorMessage.collectAsState()
        
        LaunchedEffect(authState) {
            when (authState) {
                is com.example.neurodream.ui.viewmodel.AuthState.Authenticated -> {
                    onRegisterSuccess()
                }
                else -> {}
            }
        }
        
        // Manejar errores
        LaunchedEffect(authErrorMessage) {
            if (authErrorMessage != null) {
                isLoading = false
                errorMessage = authErrorMessage
            }
        }
        
        // Mostrar error
        errorMessage?.let { error ->
            Text(
                text = error,
                color = ErrorRed,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Enlace para volver al login
        TextButton(
            onClick = onBackToLoginClick
        ) {
            Text(
                text = "¿Ya tienes cuenta? Inicia sesión",
                color = AccentPurple,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun QuestionnaireStep(
    questionnaireViewModel: QuestionnaireViewModel,
    onQuestionnaireComplete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Cuestionario de Sueño",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            
            Text(
                text = "Paso 2 de 2: Conoce tus hábitos de sueño",
                fontSize = 14.sp,
                color = TextSecondary
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Usar el cuestionario existente
        QuestionnaireScreen(
            authViewModel = AuthViewModel(), // No necesario para el cuestionario
            onQuestionnaireCompleted = onQuestionnaireComplete
        )
    }
}

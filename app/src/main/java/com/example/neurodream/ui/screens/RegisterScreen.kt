package com.example.neurodream.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.ui.theme.*
import com.example.neurodream.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterClick: () -> Unit = {},
    onBackToLoginClick: () -> Unit = {},
    authViewModel: AuthViewModel = AuthViewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var showValidationAlert by remember { mutableStateOf(false) }
    
    val isLoading by authViewModel.isLoading.collectAsState()
    val errorMessage by authViewModel.errorMessage.collectAsState()

    // Función para validar los campos
    fun validateFields(): Boolean {
        return email.isNotBlank() && 
               password.isNotBlank() && 
               confirmPassword.isNotBlank() && 
               name.isNotBlank() &&
               password == confirmPassword
    }

    // Función para manejar el click del botón de crear cuenta
    fun handleRegisterClick() {
        if (validateFields()) {
            authViewModel.registerWithEmail(email, password, name)
        } else {
            showValidationAlert = true
        }
    }
    
    // Observar cambios en el estado de autenticación
    LaunchedEffect(authViewModel.authState) {
        authViewModel.authState.collect { authState ->
            when (authState) {
                is com.example.neurodream.ui.viewmodel.AuthState.Authenticated -> {
                    // Solo navegar si no estamos cargando
                    if (!isLoading) {
                        onRegisterClick()
                    }
                }
                else -> { /* No hacer nada */ }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Título
            Text(
                text = "CREAR\nCUENTA",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Campo de nombre
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = "Nombre",
                    color = TextLight,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = {
                        Text(
                            text = "Tu nombre completo",
                            color = TextSecondary
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark,
                        focusedBorderColor = BorderLight,
                        unfocusedBorderColor = BorderLight,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        cursorColor = AccentPurple
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            // Campo de email
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = "Correo",
                    color = TextLight,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = {
                        Text(
                            text = "Tu@correo.com",
                            color = TextSecondary
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark,
                        focusedBorderColor = BorderLight,
                        unfocusedBorderColor = BorderLight,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        cursorColor = AccentPurple
                    ),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
            }

            // Campo de contraseña
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = "Contraseña",
                    color = TextLight,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = {
                        Text(
                            text = "••••••••",
                            color = TextSecondary
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark,
                        focusedBorderColor = BorderLight,
                        unfocusedBorderColor = BorderLight,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        cursorColor = AccentPurple
                    ),
                    shape = RoundedCornerShape(8.dp),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        TextButton(onClick = { passwordVisible = !passwordVisible }) {
                            Text(
                                text = if (passwordVisible) "Hide" else "Show",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                )
            }

            // Campo de confirmar contraseña
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "Confirmar Contraseña",
                    color = TextLight,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    placeholder = {
                        Text(
                            text = "••••••••",
                            color = TextSecondary
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark,
                        focusedBorderColor = BorderLight,
                        unfocusedBorderColor = BorderLight,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        cursorColor = AccentPurple
                    ),
                    shape = RoundedCornerShape(8.dp),
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        TextButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Text(
                                text = if (confirmPasswordVisible) "Hide" else "Show",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                )
            }

            // Botón Crear Cuenta
            OutlinedButton(
                onClick = { handleRegisterClick() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (isLoading) TextSecondary else TextLight
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, AccentPurple),
                shape = RoundedCornerShape(8.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = AccentPurple,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Creando cuenta...",
                            fontSize = 16.sp,
                            color = TextSecondary
                        )
                    }
                } else {
                    Text(
                        text = "Crear",
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Enlace de regreso al login
            TextButton(
                onClick = onBackToLoginClick
            ) {
                Text(
                    text = "¿Ya tienes cuenta? Iniciar sesión",
                    color = AccentPurple,
                    fontSize = 14.sp
                )
            }
        }
    }

    // Diálogo de validación
    if (showValidationAlert) {
        AlertDialog(
            onDismissRequest = { showValidationAlert = false },
            title = {
                Text(
                    text = "Datos requeridos",
                    color = TextLight,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Por favor, completa todos los campos y asegúrate de que las contraseñas coincidan.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showValidationAlert = false }
                ) {
                    Text(
                        text = "Entendido",
                        color = AccentPurple,
                        fontSize = 14.sp
                    )
                }
            },
            containerColor = SurfaceDark,
            titleContentColor = TextLight,
            textContentColor = TextSecondary
        )
    }
    
    // Diálogo de error
    errorMessage?.let { error ->
        AlertDialog(
            onDismissRequest = { authViewModel.clearError() },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚠️",
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            error.contains("email", ignoreCase = true) && error.contains("ya existe", ignoreCase = true) -> "Email Ya Registrado"
                            error.contains("email", ignoreCase = true) && error.contains("válido", ignoreCase = true) -> "Email Inválido"
                            error.contains("contraseña", ignoreCase = true) && error.contains("débil", ignoreCase = true) -> "Contraseña Débil"
                            error.contains("conexión", ignoreCase = true) -> "Error de Conexión"
                            else -> "Error de Registro"
                        },
                        color = TextLight,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Text(
                    text = error,
                    color = TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { authViewModel.clearError() }
                ) {
                    Text(
                        text = "Entendido",
                        color = AccentPurple,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            containerColor = SurfaceDark,
            titleContentColor = TextLight,
            textContentColor = TextSecondary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    NeurodreamTheme {
        RegisterScreen()
    }
}

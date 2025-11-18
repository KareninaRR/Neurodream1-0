 package com.example.neurodream.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.ui.theme.*
import com.example.neurodream.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    onSendEmailClick: () -> Unit = {},
    onBackToLoginClick: () -> Unit = {},
    authViewModel: AuthViewModel = AuthViewModel()
) {
    var email by remember { mutableStateOf("") }
    var showValidationAlert by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    
    val isLoading by authViewModel.isLoading.collectAsState()
    val errorMessage by authViewModel.errorMessage.collectAsState()

    // Función para validar el campo de email
    fun validateFields(): Boolean {
        return email.isNotBlank()
    }

    // Función para manejar el click del botón de enviar
    fun handleSendEmailClick() {
        if (validateFields()) {
            authViewModel.resetPassword(email)
        } else {
            showValidationAlert = true
        }
    }
    
    // Observar cambios en el estado de carga para mostrar éxito
    LaunchedEffect(isLoading, errorMessage) {
        if (!isLoading && errorMessage == null && email.isNotBlank()) {
            showSuccessDialog = true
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
                text = "RECUPERAR\nCONTRASEÑA",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Descripción
            Text(
                text = "Ingresa tu correo electrónico y te enviaremos un enlace para restablecer tu contraseña.",
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Campo de email
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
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

            // Botón Enviar
            OutlinedButton(
                onClick = { handleSendEmailClick() },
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
                            text = "Enviando...",
                            fontSize = 16.sp,
                            color = TextSecondary
                        )
                    }
                } else {
                    Text(
                        text = "Enviar",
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
                    text = "¿Recordaste tu contraseña? Iniciar sesión",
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
                    text = "Por favor, ingresa tu correo electrónico para continuar.",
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
    
    // Diálogo de éxito
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { 
                showSuccessDialog = false
                onSendEmailClick()
            },
            title = {
                Text(
                    text = "Email Enviado",
                    color = TextLight,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Se ha enviado un enlace de recuperación a tu correo electrónico. Revisa tu bandeja de entrada.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { 
                        showSuccessDialog = false
                        onSendEmailClick()
                    }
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
                            error.contains("email", ignoreCase = true) && error.contains("no existe", ignoreCase = true) -> "Email No Encontrado"
                            error.contains("email", ignoreCase = true) && error.contains("válido", ignoreCase = true) -> "Email Inválido"
                            error.contains("conexión", ignoreCase = true) -> "Error de Conexión"
                            else -> "Error de Recuperación"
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
fun ForgotPasswordScreenPreview() {
    NeurodreamTheme {
        ForgotPasswordScreen()
    }
}

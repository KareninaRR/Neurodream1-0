package com.example.neurodream.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.neurodream.data.model.User
import com.example.neurodream.data.repository.AuthRepository
import com.example.neurodream.data.repository.QuestionnaireRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val authRepository = AuthRepository()
    private val questionnaireRepository = QuestionnaireRepository()
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _hasCompletedQuestionnaire = MutableStateFlow<Boolean?>(null)
    val hasCompletedQuestionnaire: StateFlow<Boolean?> = _hasCompletedQuestionnaire.asStateFlow()
    
    init {
        // MODO DEMO: Usuario autenticado automáticamente
        _authState.value = AuthState.Authenticated
        _hasCompletedQuestionnaire.value = true
        
        // Crear usuario demo
        _currentUser.value = User(
            id = "demo_user",
            email = "demo@neurodream.com",
            name = "Usuario Demo",
            profileImageUrl = null,
            createdAt = System.currentTimeMillis(),
            lastLoginAt = System.currentTimeMillis()
        )
        
        Log.d("AuthViewModel", "MODO DEMO: Usuario autenticado automáticamente")
        
        // Deshabilitado para modo demo
        // viewModelScope.launch {
        //     try {
        //         checkAuthState()
        //     } catch (e: Exception) {
        //         Log.e("AuthViewModel", "Error en inicialización: ${e.message}")
        //         _authState.value = AuthState.Unauthenticated
        //     }
        // }
    }
    
    private fun checkAuthState() {
        viewModelScope.launch {
            try {
                Log.d("AuthViewModel", "Verificando estado de autenticación...")
                
                if (authRepository.isUserAuthenticated()) {
                    Log.d("AuthViewModel", "Usuario autenticado, obteniendo datos...")
                    val userResult = authRepository.getCurrentUserFromFirestore()
                    userResult.fold(
                        onSuccess = { user ->
                            _currentUser.value = user
                            if (user != null) {
                                Log.d("AuthViewModel", "Usuario encontrado: ${user.name}")
                                // Verificar si el usuario completó el cuestionario
                                checkQuestionnaireStatus(user.id)
                            } else {
                                Log.w("AuthViewModel", "Usuario nulo, redirigiendo a login")
                                _authState.value = AuthState.Unauthenticated
                            }
                        },
                        onFailure = { error ->
                            Log.e("AuthViewModel", "Error al obtener usuario: ${error.message}")
                            _authState.value = AuthState.Unauthenticated
                        }
                    )
                } else {
                    Log.d("AuthViewModel", "Usuario no autenticado")
                    _authState.value = AuthState.Unauthenticated
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error en checkAuthState: ${e.message}")
                _authState.value = AuthState.Unauthenticated
            }
        }
    }
    
    private fun checkQuestionnaireStatus(userId: String) {
        viewModelScope.launch {
            try {
                Log.d("AuthViewModel", "Verificando estado del cuestionario para usuario: $userId")
                val result = questionnaireRepository.hasCompletedQuestionnaire(userId)
                result.fold(
                    onSuccess = { completed ->
                        Log.d("AuthViewModel", "Estado del cuestionario: $completed")
                        _hasCompletedQuestionnaire.value = completed
                        _authState.value = AuthState.Authenticated
                    },
                    onFailure = { error ->
                        Log.e("AuthViewModel", "Error al verificar cuestionario: ${error.message}")
                        // En caso de error, asumir que no completó el cuestionario
                        _hasCompletedQuestionnaire.value = false
                        _authState.value = AuthState.Authenticated
                    }
                )
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error en checkQuestionnaireStatus: ${e.message}")
                // En caso de error, asumir que no completó el cuestionario
                _hasCompletedQuestionnaire.value = false
                _authState.value = AuthState.Authenticated
            }
        }
    }
    
    fun registerWithEmail(email: String, password: String, name: String) {
        viewModelScope.launch {
            try {
                Log.d("AuthViewModel", "Iniciando registro para: $email")
                _isLoading.value = true
                _errorMessage.value = null
                
                val result = authRepository.registerWithEmail(email, password, name)
                result.fold(
                    onSuccess = { user ->
                        Log.d("AuthViewModel", "Registro exitoso para: ${user.name}")
                        _currentUser.value = user
                        // Nuevo usuario, no tiene cuestionario completado
                        _hasCompletedQuestionnaire.value = false
                        _authState.value = AuthState.Authenticated
                        Log.d("AuthViewModel", "Estado de autenticación actualizado a Authenticated")
                    },
                    onFailure = { exception ->
                        Log.e("AuthViewModel", "Error en registro: ${exception.message}", exception)
                        _errorMessage.value = translateFirebaseError(exception, "register")
                        _authState.value = AuthState.Unauthenticated
                    }
                )
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error inesperado en registro: ${e.message}", e)
                _errorMessage.value = "Error inesperado: ${e.message}"
                _authState.value = AuthState.Unauthenticated
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun loginWithEmail(email: String, password: String) {
        viewModelScope.launch {
            try {
                Log.d("AuthViewModel", "Iniciando login para: $email")
                _isLoading.value = true
                _errorMessage.value = null
                
                val result = authRepository.loginWithEmail(email, password)
                result.fold(
                    onSuccess = { user ->
                        Log.d("AuthViewModel", "Login exitoso para: ${user?.name}")
                        _currentUser.value = user
                        // Establecer estado autenticado INMEDIATAMENTE después del login exitoso
                        if (user != null) {
                            Log.d("AuthViewModel", "Usuario no nulo, estableciendo estado autenticado...")
                            // Establecer como autenticado primero para que la navegación funcione
                            _authState.value = AuthState.Authenticated
                            // Luego verificar cuestionario en segundo plano (no bloquea el login)
                            Log.d("AuthViewModel", "Verificando cuestionario en segundo plano...")
                            checkQuestionnaireStatus(user.id)
                        } else {
                            Log.w("AuthViewModel", "Usuario nulo después del login")
                            _authState.value = AuthState.Unauthenticated
                            _errorMessage.value = "Error: No se pudo obtener la información del usuario"
                        }
                    },
                    onFailure = { exception ->
                        Log.e("AuthViewModel", "=== ERROR EN LOGIN ===")
                        Log.e("AuthViewModel", "Mensaje: ${exception.message}")
                        Log.e("AuthViewModel", "Tipo: ${exception.javaClass.simpleName}")
                        Log.e("AuthViewModel", "Causa: ${exception.cause?.message}")
                        
                        if (exception is com.google.firebase.auth.FirebaseAuthException) {
                            Log.e("AuthViewModel", "Código de error Firebase: ${exception.errorCode}")
                            Log.e("AuthViewModel", "Mensaje localizado: ${exception.localizedMessage}")
                        }
                        
                        // Log completo del stack trace
                        exception.printStackTrace()
                        
                        val translatedError = translateFirebaseError(exception, "login")
                        Log.e("AuthViewModel", "Error traducido: $translatedError")
                        
                        _errorMessage.value = translatedError
                        _authState.value = AuthState.Unauthenticated
                    }
                )
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error inesperado en login: ${e.message}", e)
                _errorMessage.value = "Error inesperado: ${e.message}"
                _authState.value = AuthState.Unauthenticated
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun loginWithGoogle(idToken: String) {
        viewModelScope.launch {
            try {
                Log.d("AuthViewModel", "Iniciando login con Google")
                _isLoading.value = true
                _errorMessage.value = null
                
                val result = authRepository.loginWithGoogle(idToken)
                result.fold(
                    onSuccess = { user ->
                        Log.d("AuthViewModel", "Login con Google exitoso para: ${user.name}")
                        _currentUser.value = user
                        // Establecer como autenticado INMEDIATAMENTE
                        _authState.value = AuthState.Authenticated
                        // Verificar cuestionario en segundo plano
                        if (user != null) {
                            checkQuestionnaireStatus(user.id)
                        }
                    },
                    onFailure = { exception ->
                        Log.e("AuthViewModel", "Error en login con Google: ${exception.message}", exception)
                        _errorMessage.value = exception.message ?: "Error al autenticar con Google"
                        _authState.value = AuthState.Unauthenticated
                    }
                )
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error inesperado en login con Google: ${e.message}", e)
                _errorMessage.value = "Error inesperado: ${e.message}"
                _authState.value = AuthState.Unauthenticated
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun resetPassword(email: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                
                val result = authRepository.resetPassword(email)
                result.fold(
                    onSuccess = {
                        // Éxito - se manejará en la UI
                    },
                    onFailure = { exception ->
                        _errorMessage.value = translateFirebaseError(exception, "reset")
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = "Error inesperado: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                
                val result = authRepository.logout()
                result.fold(
                    onSuccess = {
                        _currentUser.value = null
                        _authState.value = AuthState.Unauthenticated
                    },
                    onFailure = { exception ->
                        _errorMessage.value = exception.message ?: "Error al cerrar sesión"
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = "Error inesperado: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Marcar cuestionario como completado
     */
    fun markQuestionnaireCompleted() {
        _hasCompletedQuestionnaire.value = true
    }
    
    // Función auxiliar para traducir mensajes de error de Firebase
    private fun translateFirebaseError(exception: Throwable, context: String = "login"): String {
        val message = exception.message ?: ""
        
        // Log del error completo para diagnóstico
        Log.d("AuthViewModel", "Traduciendo error: mensaje='$message', tipo=${exception.javaClass.simpleName}")
        
        // Si es una excepción de Firebase Auth, usar el código de error
        if (exception is com.google.firebase.auth.FirebaseAuthException) {
            val errorCode = exception.errorCode
            Log.d("AuthViewModel", "Código de error Firebase: $errorCode")
            
            return when (errorCode) {
                "ERROR_WRONG_PASSWORD",
                "ERROR_INVALID_CREDENTIAL" -> {
                    "La contraseña es incorrecta, inténtalo de nuevo"
                }
                "ERROR_USER_NOT_FOUND" -> {
                    "No existe una cuenta con este email. Verifica tu email o crea una nueva cuenta."
                }
                "ERROR_USER_DISABLED" -> {
                    "Esta cuenta ha sido deshabilitada. Contacta al soporte."
                }
                "ERROR_TOO_MANY_REQUESTS" -> {
                    "Demasiados intentos fallidos. Espera unos minutos antes de intentar nuevamente."
                }
                "ERROR_NETWORK_REQUEST_FAILED",
                "ERROR_INTERNAL_ERROR" -> {
                    "Error de conexión. Verifica tu conexión a internet e intenta nuevamente."
                }
                "ERROR_INVALID_EMAIL" -> {
                    "El formato del email no es válido. Verifica tu email e intenta nuevamente."
                }
                "ERROR_EMAIL_ALREADY_IN_USE" -> {
                    if (context == "register") {
                        "Ya existe una cuenta con este email. Intenta iniciar sesión o usa otro email."
                    } else {
                        "Ya existe una cuenta con este email."
                    }
                }
                "ERROR_WEAK_PASSWORD" -> {
                    "La contraseña es muy débil. Usa al menos 6 caracteres."
                }
                "ERROR_OPERATION_NOT_ALLOWED" -> {
                    "Esta operación no está permitida. Verifica la configuración de Firebase."
                }
                else -> {
                    Log.w("AuthViewModel", "Código de error no reconocido: $errorCode")
                    // Continuar con el análisis del mensaje
                    translateFromMessage(message, context)
                }
            }
        }
        
        // Si no es FirebaseAuthException, analizar el mensaje
        return translateFromMessage(message, context)
    }
    
    private fun translateFromMessage(message: String, context: String): String {
        return when {
            // Errores de credenciales incorrectas (el mensaje específico que reportaste)
            message.contains("The supplied auth credential is incorrect", ignoreCase = true) ||
            message.contains("supplied auth credential is incorrect", ignoreCase = true) ||
            message.contains("auth credential is incorrect", ignoreCase = true) ||
            message.contains("credential is incorrect", ignoreCase = true) ||
            message.contains("wrong-password", ignoreCase = true) ||
            message.contains("wrong password", ignoreCase = true) ||
            message.contains("invalid-credential", ignoreCase = true) ||
            message.contains("invalid credential", ignoreCase = true) ||
            message.contains("malformed", ignoreCase = true) ||
            message.contains("expired", ignoreCase = true) -> {
                "La contraseña es incorrecta, inténtalo de nuevo"
            }
            
            // Errores de usuario no encontrado
            message.contains("user-not-found", ignoreCase = true) ||
            message.contains("user not found", ignoreCase = true) ||
            message.contains("There is no user record", ignoreCase = true) -> {
                "No existe una cuenta con este email. Verifica tu email o crea una nueva cuenta."
            }
            
            // Errores de email ya en uso (solo para registro)
            context == "register" && (
                message.contains("email-already-in-use", ignoreCase = true) ||
                message.contains("email already in use", ignoreCase = true) ||
                message.contains("The email address is already in use", ignoreCase = true)
            ) -> {
                "Ya existe una cuenta con este email. Intenta iniciar sesión o usa otro email."
            }
            
            // Errores de contraseña débil (solo para registro)
            context == "register" && (
                message.contains("weak-password", ignoreCase = true) ||
                message.contains("weak password", ignoreCase = true)
            ) -> {
                "La contraseña es muy débil. Usa al menos 6 caracteres."
            }
            
            // Errores de email inválido
            message.contains("invalid-email", ignoreCase = true) ||
            message.contains("invalid email", ignoreCase = true) ||
            message.contains("The email address is badly formatted", ignoreCase = true) -> {
                "El formato del email no es válido. Verifica tu email e intenta nuevamente."
            }
            
            // Errores de demasiados intentos
            message.contains("too-many-requests", ignoreCase = true) ||
            message.contains("too many requests", ignoreCase = true) -> {
                "Demasiados intentos fallidos. Espera unos minutos antes de intentar nuevamente."
            }
            
            // Errores de red
            message.contains("network", ignoreCase = true) ||
            message.contains("NetworkError", ignoreCase = true) ||
            message.contains("connection", ignoreCase = true) -> {
                "Error de conexión. Verifica tu conexión a internet e intenta nuevamente."
            }
            
            // Errores de permisos
            message.contains("permission", ignoreCase = true) ||
            message.contains("Permission denied", ignoreCase = true) -> {
                "Error de permisos. Verifica las reglas de Firestore en Firebase Console."
            }
            
            // Mensaje por defecto según el contexto
            else -> {
                Log.w("AuthViewModel", "Error no reconocido: $message")
                // Si el mensaje no está vacío, mostrar el mensaje original para ayudar al diagnóstico
                if (message.isNotBlank()) {
                    "Error: $message"
                } else {
                    when (context) {
                        "register" -> "Error al registrar usuario. Intenta nuevamente."
                        "reset" -> "Error al enviar email de recuperación. Intenta nuevamente."
                        else -> "Error al iniciar sesión. Intenta nuevamente."
                    }
                }
            }
        }
    }
}

sealed class AuthState {
    object Loading : AuthState()
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
}

package com.example.neurodream.data.repository

import com.example.neurodream.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    
    // Estado actual del usuario
    val currentUser: FirebaseUser?
        get() = auth.currentUser
    
    // Verificar si el usuario está autenticado
    fun isUserAuthenticated(): Boolean = currentUser != null
    
    // Registro con email y contraseña
    suspend fun registerWithEmail(email: String, password: String, name: String): Result<User> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user
            if (firebaseUser == null) {
                return Result.failure(Exception("Error al crear usuario: Usuario nulo"))
            }
            
            // Crear perfil de usuario en Firestore
            // No incluir el campo 'id' al guardar porque @DocumentId se asigna automáticamente
            val createdAt = System.currentTimeMillis()
            val lastLoginAt = System.currentTimeMillis()
            val userData = hashMapOf(
                "email" to email,
                "name" to name,
                "createdAt" to createdAt,
                "lastLoginAt" to lastLoginAt
            )
            
            android.util.Log.d("AuthRepository", "Guardando usuario en Firestore: $userData")
            firestore.collection("users")
                .document(firebaseUser.uid)
                .set(userData)
                .await()
            android.util.Log.d("AuthRepository", "Usuario guardado exitosamente en Firestore")
            
            // Crear objeto User con el ID para retornarlo
            val user = User(
                id = firebaseUser.uid,
                email = email,
                name = name,
                createdAt = userData["createdAt"] as Long,
                lastLoginAt = userData["lastLoginAt"] as Long
            )
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Login con email y contraseña
    suspend fun loginWithEmail(email: String, password: String): Result<User> {
        return try {
            android.util.Log.d("AuthRepository", "Iniciando login para: $email")
            
            // Intentar autenticación con Firebase Auth
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user 
            
            if (firebaseUser == null) {
                android.util.Log.e("AuthRepository", "Error: firebaseUser es nulo después de autenticación")
                return Result.failure(Exception("Error al iniciar sesión: Usuario nulo"))
            }
            
            android.util.Log.d("AuthRepository", "Usuario autenticado en Firebase Auth: ${firebaseUser.uid}")
            
            // Obtener datos del usuario desde Firestore
            val userDoc = try {
                firestore.collection("users")
                    .document(firebaseUser.uid)
                    .get()
                    .await()
            } catch (e: Exception) {
                android.util.Log.e("AuthRepository", "Error al obtener documento de Firestore: ${e.message}", e)
                // Si hay error de permisos o red, intentar crear el documento
                if (e.message?.contains("permission", ignoreCase = true) == true) {
                    return Result.failure(Exception("Error de permisos: Verifica las reglas de Firestore"))
                }
                if (e.message?.contains("network", ignoreCase = true) == true) {
                    return Result.failure(Exception("Error de conexión: Verifica tu conexión a internet"))
                }
                throw e
            }
            
            if (userDoc.exists()) {
                android.util.Log.d("AuthRepository", "Documento encontrado en Firestore")
                
                // Convertir documento a User, el @DocumentId asignará automáticamente el ID del documento
                val user = try {
                    userDoc.toObject(User::class.java)
                } catch (e: Exception) {
                    android.util.Log.e("AuthRepository", "Error al convertir documento a User: ${e.message}", e)
                    null
                }
                
                if (user == null) {
                    // Si falla la conversión, crear un User manualmente desde los datos del documento
                    val data = userDoc.data
                    android.util.Log.d("AuthRepository", "Creando User manualmente desde datos: $data")
                    val manualUser = User(
                        id = firebaseUser.uid,
                        email = data?.get("email") as? String ?: firebaseUser.email ?: "",
                        name = data?.get("name") as? String ?: firebaseUser.displayName ?: "Usuario",
                        profileImageUrl = data?.get("profileImageUrl") as? String ?: firebaseUser.photoUrl?.toString(),
                        createdAt = (data?.get("createdAt") as? Number)?.toLong() ?: System.currentTimeMillis(),
                        lastLoginAt = System.currentTimeMillis()
                    )
                    
                    // Actualizar último login
                    try {
                        firestore.collection("users")
                            .document(firebaseUser.uid)
                            .update("lastLoginAt", System.currentTimeMillis())
                            .await()
                    } catch (e: Exception) {
                        android.util.Log.w("AuthRepository", "Error al actualizar lastLoginAt: ${e.message}")
                    }
                    
                    android.util.Log.d("AuthRepository", "Login exitoso con usuario manual")
                    Result.success(manualUser)
                } else {
                    // Actualizar último login
                    try {
                        firestore.collection("users")
                            .document(firebaseUser.uid)
                            .update("lastLoginAt", System.currentTimeMillis())
                            .await()
                    } catch (e: Exception) {
                        android.util.Log.w("AuthRepository", "Error al actualizar lastLoginAt: ${e.message}")
                    }
                    
                    android.util.Log.d("AuthRepository", "Login exitoso con usuario de Firestore")
                    Result.success(user)
                }
            } else {
                // El usuario está autenticado en Firebase Auth pero no existe en Firestore
                // Crear el documento automáticamente con la información disponible
                android.util.Log.w("AuthRepository", "Usuario no encontrado en Firestore, creando documento automáticamente")
                
                val userData = hashMapOf(
                    "email" to (firebaseUser.email ?: email),
                    "name" to (firebaseUser.displayName ?: "Usuario"),
                    "profileImageUrl" to (firebaseUser.photoUrl?.toString()),
                    "createdAt" to System.currentTimeMillis(),
                    "lastLoginAt" to System.currentTimeMillis()
                )
                
                try {
                    firestore.collection("users")
                        .document(firebaseUser.uid)
                        .set(userData)
                        .await()
                    
                    android.util.Log.d("AuthRepository", "Documento creado exitosamente en Firestore")
                    
                    val newUser = User(
                        id = firebaseUser.uid,
                        email = userData["email"] as String,
                        name = userData["name"] as String,
                        profileImageUrl = userData["profileImageUrl"] as? String,
                        createdAt = userData["createdAt"] as Long,
                        lastLoginAt = userData["lastLoginAt"] as Long
                    )
                    
                    android.util.Log.d("AuthRepository", "Login exitoso con usuario recién creado")
                    Result.success(newUser)
                } catch (e: Exception) {
                    android.util.Log.e("AuthRepository", "Error al crear documento en Firestore: ${e.message}", e)
                    // Aún así, permitir el login con información básica
                    val fallbackUser = User(
                        id = firebaseUser.uid,
                        email = firebaseUser.email ?: email,
                        name = firebaseUser.displayName ?: "Usuario",
                        profileImageUrl = firebaseUser.photoUrl?.toString(),
                        createdAt = System.currentTimeMillis(),
                        lastLoginAt = System.currentTimeMillis()
                    )
                    Result.success(fallbackUser)
                }
            }
        } catch (e: com.google.firebase.auth.FirebaseAuthException) {
            android.util.Log.e("AuthRepository", "Error de autenticación Firebase: ${e.errorCode} - ${e.message}", e)
            android.util.Log.e("AuthRepository", "Detalles del error Firebase:")
            android.util.Log.e("AuthRepository", "  - Error Code: ${e.errorCode}")
            android.util.Log.e("AuthRepository", "  - Message: ${e.message}")
            android.util.Log.e("AuthRepository", "  - Localized Message: ${e.localizedMessage}")
            Result.failure(e)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Error general en login: ${e.message}", e)
            android.util.Log.e("AuthRepository", "Tipo de excepción: ${e.javaClass.simpleName}")
            android.util.Log.e("AuthRepository", "Stack trace:", e)
            Result.failure(e)
        }
    }
    
    // Login con Google
    suspend fun loginWithGoogle(idToken: String): Result<User> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = auth.signInWithCredential(credential).await()
            val firebaseUser = authResult.user ?: throw Exception("Error al autenticar con Google")
            
            // Verificar si el usuario ya existe en Firestore
            val userDoc = firestore.collection("users")
                .document(firebaseUser.uid)
                .get()
                .await()
            
            val user = if (userDoc.exists()) {
                // Usuario existente, actualizar último login
                val existingUser = userDoc.toObject(User::class.java)
                if (existingUser == null) {
                    // Si falla la conversión, crear un User manualmente desde los datos del documento
                    val data = userDoc.data
                    val manualUser = User(
                        id = firebaseUser.uid,
                        email = data?.get("email") as? String ?: "",
                        name = data?.get("name") as? String ?: "",
                        profileImageUrl = data?.get("profileImageUrl") as? String,
                        createdAt = (data?.get("createdAt") as? Number)?.toLong() ?: System.currentTimeMillis(),
                        lastLoginAt = (data?.get("lastLoginAt") as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                    
                    firestore.collection("users")
                        .document(firebaseUser.uid)
                        .update("lastLoginAt", System.currentTimeMillis())
                        .await()
                    
                    manualUser
                } else {
                    firestore.collection("users")
                        .document(firebaseUser.uid)
                        .update("lastLoginAt", System.currentTimeMillis())
                        .await()
                    
                    existingUser
                }
            } else {
                // Nuevo usuario, crear perfil
                // No incluir el campo 'id' al guardar porque @DocumentId se asigna automáticamente
                val userData = hashMapOf(
                    "email" to (firebaseUser.email ?: ""),
                    "name" to (firebaseUser.displayName ?: ""),
                    "profileImageUrl" to (firebaseUser.photoUrl?.toString()),
                    "createdAt" to System.currentTimeMillis(),
                    "lastLoginAt" to System.currentTimeMillis()
                )
                
                firestore.collection("users")
                    .document(firebaseUser.uid)
                    .set(userData)
                    .await()
                
                // Crear objeto User con el ID para retornarlo
                val newUser = User(
                    id = firebaseUser.uid,
                    email = userData["email"] as String,
                    name = userData["name"] as String,
                    profileImageUrl = userData["profileImageUrl"] as? String,
                    createdAt = userData["createdAt"] as Long,
                    lastLoginAt = userData["lastLoginAt"] as Long
                )
                
                newUser
            }
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Recuperar contraseña
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Cerrar sesión
    suspend fun logout(): Result<Unit> {
        return try {
            auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Obtener usuario actual desde Firestore
    suspend fun getCurrentUserFromFirestore(): Result<User?> {
        return try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val userDoc = firestore.collection("users")
                    .document(currentUser.uid)
                    .get()
                    .await()
                
                if (userDoc.exists()) {
                    val user = userDoc.toObject(User::class.java)
                    if (user == null) {
                        // Si falla la conversión, crear un User manualmente desde los datos del documento
                        val data = userDoc.data
                        val manualUser = User(
                            id = currentUser.uid,
                            email = data?.get("email") as? String ?: "",
                            name = data?.get("name") as? String ?: "",
                            profileImageUrl = data?.get("profileImageUrl") as? String,
                            createdAt = (data?.get("createdAt") as? Number)?.toLong() ?: System.currentTimeMillis(),
                            lastLoginAt = (data?.get("lastLoginAt") as? Number)?.toLong() ?: System.currentTimeMillis()
                        )
                        Result.success(manualUser)
                    } else {
                        Result.success(user)
                    }
                } else {
                    Result.success(null)
                }
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

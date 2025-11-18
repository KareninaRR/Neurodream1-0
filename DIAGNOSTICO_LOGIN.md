# 🔍 Guía de Diagnóstico - Problema de Login

## 🐛 Problema Actual
El login muestra el mensaje genérico "Error al iniciar sesión. Intenta nuevamente." sin indicar la causa específica.

## ✅ Mejoras Implementadas

### 1. **Logging Detallado**
Ahora el sistema registra información completa sobre cada error:
- Tipo de excepción
- Código de error de Firebase (si aplica)
- Mensaje completo del error
- Stack trace completo

### 2. **Detección Mejorada de Errores**
- Usa códigos de error de Firebase (`ERROR_WRONG_PASSWORD`, `ERROR_USER_NOT_FOUND`, etc.)
- Analiza mensajes de error en múltiples formatos
- Detecta errores de red, permisos, y credenciales

### 3. **Mensajes Específicos**
Ahora se mostrarán mensajes más específicos como:
- "La contraseña es incorrecta, inténtalo de nuevo"
- "No existe una cuenta con este email..."
- "Error de conexión..."
- "Error de permisos..."

## 📋 Pasos para Diagnosticar

### Paso 1: Ver los Logs en Android Studio

1. **Abre Android Studio**
2. **Abre Logcat** (View > Tool Windows > Logcat)
3. **Filtra los logs:**
   ```
   tag:AuthViewModel | tag:AuthRepository
   ```
4. **Intenta iniciar sesión** con las credenciales que fallan
5. **Revisa los logs** que aparecen, especialmente:
   - `"Error en login: [mensaje]"`
   - `"Tipo de excepción: [tipo]"`
   - `"Código de error Firebase: [código]"`
   - `"Traduciendo error: mensaje='[mensaje]', tipo=[tipo]"`
   - `"Error al obtener documento de Firestore: [mensaje]"`

### Paso 2: Identificar el Error Específico

Busca en los logs uno de estos patrones:

#### A. Error de Autenticación Firebase
```
Error en login: [mensaje]
Tipo de excepción: FirebaseAuthException
Código de error Firebase: ERROR_WRONG_PASSWORD
```
**Solución:** Las credenciales son incorrectas.

#### B. Error de Firestore (Permisos)
```
Error al obtener documento de Firestore: Permission denied
```
**Solución:** Verifica las reglas de Firestore en Firebase Console.

#### C. Error de Firestore (Usuario no existe)
```
Usuario no encontrado en Firestore, creando documento automáticamente
```
**Solución:** El sistema ahora crea el documento automáticamente, debería funcionar.

#### D. Error de Red
```
Error de conexión: [mensaje]
```
**Solución:** Verifica tu conexión a internet.

#### E. Error de Firebase no inicializado
```
Error al inicializar Firebase: [mensaje]
```
**Solución:** Verifica que `google-services.json` esté correctamente configurado.

### Paso 3: Verificar Configuración de Firebase

#### A. Verificar google-services.json
- Archivo debe estar en: `app/google-services.json`
- Debe tener el package name correcto: `com.example.neurodream`
- Debe tener la API key y project ID correctos

#### B. Verificar Reglas de Firestore
En Firebase Console > Firestore Database > Rules:
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

#### C. Verificar Authentication
En Firebase Console > Authentication > Sign-in method:
- ✅ Email/Password debe estar habilitado
- ✅ Verifica que el usuario existe en Authentication > Users

### Paso 4: Probar con Credenciales Conocidas

1. **Verifica en Firebase Console** que el usuario existe:
   - Firebase Console > Authentication > Users
   - Busca el email: `laestafa323@gmail.com`
   - Verifica que el usuario esté activo

2. **Verifica en Firestore** que el documento existe:
   - Firebase Console > Firestore Database > Data
   - Busca la colección `users`
   - Busca el documento con el UID del usuario

3. **Si el usuario no existe en Firestore:**
   - El sistema ahora creará el documento automáticamente
   - Deberías ver en los logs: "Usuario no encontrado en Firestore, creando documento automáticamente"

## 🔧 Soluciones Comunes

### Problema 1: "Error al iniciar sesión. Intenta nuevamente." (genérico)
**Causa:** El error no está siendo reconocido por el sistema de traducción.

**Solución:**
1. Revisa los logs para ver el error exacto
2. Comparte el log completo con el mensaje de error
3. El sistema ahora tiene mejor detección, pero puede haber casos nuevos

### Problema 2: Usuario autenticado pero no puede acceder
**Causa:** El documento no existe en Firestore pero el usuario está en Firebase Auth.

**Solución:**
- El sistema ahora crea el documento automáticamente
- Si falla la creación, aún permite el login con información básica

### Problema 3: Error de permisos
**Causa:** Las reglas de Firestore están bloqueando el acceso.

**Solución:**
1. Ve a Firebase Console > Firestore Database > Rules
2. Asegúrate de que las reglas permitan lectura/escritura para usuarios autenticados
3. Usa las reglas sugeridas arriba

### Problema 4: Error de conexión
**Causa:** Problemas de red o Firebase no accesible.

**Solución:**
1. Verifica tu conexión a internet
2. Verifica que Firebase esté funcionando: https://status.firebase.google.com/
3. Intenta reiniciar la aplicación

## 📝 Información a Compartir para Más Ayuda

Si el problema persiste, comparte esta información:

1. **Logs completos** de Logcat (filtrados por `AuthViewModel` o `AuthRepository`)
2. **Screenshot** del error mostrado en la app
3. **Configuración de Firebase:**
   - ¿El usuario existe en Authentication?
   - ¿El documento existe en Firestore?
   - ¿Las reglas de Firestore están configuradas?
4. **Pasos para reproducir:**
   - Email usado
   - ¿La contraseña es correcta?
   - ¿Funciona en otra rama?

## 🎯 Próximos Pasos

1. **Ejecuta la app** con los cambios implementados
2. **Revisa los logs** en Logcat cuando intentes iniciar sesión
3. **Comparte los logs** si el problema persiste para identificar el error exacto
4. **Verifica** que el usuario existe en Firebase Console



# 🔐 Configuración de Google Sign-In - Solo @alumnos.udg.mx

## ✅ Cambios Implementados

### 1. **Autenticación Solo con Google**
- ✅ Eliminada autenticación con email/contraseña
- ✅ Solo Google Sign-In disponible
- ✅ Validación automática de dominio `@alumnos.udg.mx`

### 2. **Validación de Dominio**
- ✅ El sistema valida automáticamente que el email termine en `@alumnos.udg.mx`
- ✅ Si el email no es válido, se cierra la sesión inmediatamente
- ✅ Se muestra un mensaje de error claro

### 3. **Pantalla de Login Simplificada**
- ✅ Solo muestra botón de Google Sign-In
- ✅ Mensaje claro sobre el dominio requerido
- ✅ Interfaz moderna y limpia

## 📋 Pasos para Configurar Firebase

### 1. **Configurar Google Sign-In en Firebase Console**

1. **Ve a Firebase Console:** https://console.firebase.google.com/
2. **Selecciona tu proyecto:** `neurodream-a4787`
3. **Ve a Authentication > Sign-in method**
4. **Habilita Google:**
   - Haz clic en "Google"
   - Activa el toggle
   - Ingresa el **Email de soporte del proyecto** (tu email)
   - Guarda los cambios

### 2. **Obtener el Web Client ID**

El Web Client ID es necesario para que Google Sign-In funcione correctamente.

**Opción A: Desde Firebase Console (Recomendado)**
1. Ve a **Firebase Console > Project Settings > General**
2. Desplázate hasta **Your apps**
3. Si tienes una app web, copia el **Web Client ID**
4. Si no tienes una app web, necesitas crear una:
   - Ve a **Project Settings > General**
   - Haz clic en **"Add app" > Web** (ícono `</>`)
   - Registra la app (puede ser cualquier nombre)
   - Copia el **Web Client ID** que aparece

**Opción B: Desde Google Cloud Console**
1. Ve a: https://console.cloud.google.com/
2. Selecciona el proyecto: `neurodream-a4787`
3. Ve a **APIs & Services > Credentials**
4. Busca **OAuth 2.0 Client IDs**
5. Copia el **Client ID** de tipo "Web application"

### 3. **Configurar el Web Client ID en el Código**

Una vez que tengas el Web Client ID, actualiza el archivo `LoginScreen.kt`:

```kotlin
// Reemplaza esta línea en LoginScreen.kt (línea ~61):
.requestIdToken("716286765543-XXXXX.apps.googleusercontent.com") // Reemplazar con tu Web Client ID

// Con tu Web Client ID real:
.requestIdToken("TU_WEB_CLIENT_ID_AQUI.apps.googleusercontent.com")
```

### 4. **Configurar SHA-1 para Debug (Opcional pero Recomendado)**

Para que Google Sign-In funcione en modo debug, necesitas agregar el SHA-1:

1. **Obtener SHA-1:**
   ```bash
   # En Windows (PowerShell):
   cd C:\Users\carlo\.android
   keytool -list -v -keystore debug.keystore -alias androiddebugkey -storepass android -keypass android
   
   # O en Android Studio:
   # Gradle > Tasks > android > signingReport
   ```

2. **Agregar SHA-1 en Firebase:**
   - Firebase Console > Project Settings > General
   - Desplázate hasta tu app Android
   - Haz clic en "Add fingerprint"
   - Pega el SHA-1
   - Guarda

3. **Descargar el nuevo google-services.json:**
   - Firebase Console > Project Settings > General
   - Desplázate hasta tu app Android
   - Haz clic en "google-services.json" para descargar
   - Reemplaza el archivo en `app/google-services.json`

## 🔧 Verificación de la Configuración

### 1. **Verificar que Google Sign-In esté habilitado:**
- Firebase Console > Authentication > Sign-in method
- Google debe estar **Habilitado** (verde)

### 2. **Verificar el dominio permitido:**
El código ya valida automáticamente que el email termine en `@alumnos.udg.mx`. 
Si alguien intenta iniciar sesión con otro dominio, verá el error:
```
"Solo se permiten cuentas con dominio @alumnos.udg.mx"
```

### 3. **Probar la Autenticación:**
1. Compila y ejecuta la app
2. Haz clic en "Continuar con Google"
3. Selecciona una cuenta con dominio `@alumnos.udg.mx`
4. Deberías poder iniciar sesión correctamente

## 🐛 Solución de Problemas

### Error: "Error al obtener el token de Google"
**Causa:** El Web Client ID no está configurado correctamente.

**Solución:**
1. Verifica que hayas copiado el Web Client ID correcto
2. Actualiza `LoginScreen.kt` con el Web Client ID real
3. Recompila la app

### Error: "Solo se permiten cuentas con dominio @alumnos.udg.mx"
**Causa:** Estás intentando iniciar sesión con una cuenta que no termina en `@alumnos.udg.mx`.

**Solución:** Usa una cuenta de Google con dominio `@alumnos.udg.mx`.

### Error: "Error al iniciar sesión con Google: 10"
**Causa:** El SHA-1 no está configurado en Firebase.

**Solución:**
1. Obtén el SHA-1 de tu keystore
2. Agrégalo en Firebase Console
3. Descarga el nuevo `google-services.json`
4. Recompila la app

### Error: "Google Sign-In no está habilitado"
**Causa:** Google Sign-In no está habilitado en Firebase Console.

**Solución:**
1. Ve a Firebase Console > Authentication > Sign-in method
2. Habilita Google
3. Guarda los cambios

## 📝 Notas Importantes

1. **Solo cuentas @alumnos.udg.mx:** El sistema valida automáticamente el dominio. No se pueden usar otras cuentas de Google.

2. **Eliminación de email/contraseña:** Las funciones de registro y login con email/contraseña ya no están disponibles. Solo Google Sign-In funciona.

3. **Primera vez:** La primera vez que un usuario inicia sesión, se crea automáticamente su perfil en Firestore.

4. **Web Client ID:** Es crítico tener el Web Client ID correcto. Sin él, Google Sign-In no funcionará.

## 🎯 Próximos Pasos

1. ✅ Obtener el Web Client ID de Firebase Console
2. ✅ Actualizar `LoginScreen.kt` con el Web Client ID
3. ✅ Configurar SHA-1 (opcional pero recomendado)
4. ✅ Probar la autenticación con una cuenta `@alumnos.udg.mx`
5. ✅ Verificar que cuentas con otros dominios sean rechazadas



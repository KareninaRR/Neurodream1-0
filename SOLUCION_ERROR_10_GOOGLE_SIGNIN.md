# 🔧 Solución al Error 10 de Google Sign-In

## 🐛 Problema
Error: "Error al iniciar sesión con Google: 10"

El código de error **10** significa `DEVELOPER_ERROR` y ocurre cuando:
1. ❌ El SHA-1 no está registrado en Firebase
2. ❌ El Web Client ID no está configurado correctamente
3. ❌ El google-services.json no tiene la configuración de OAuth

## ✅ Solución Paso a Paso

### **Paso 1: Obtener el SHA-1**

Necesitas obtener el SHA-1 de tu keystore de debug. Hay dos formas:

#### **Opción A: Desde Android Studio (Más Fácil)**

1. Abre Android Studio
2. Ve a la pestaña **Gradle** (lado derecho)
3. Navega a: `Neurodream > app > Tasks > android`
4. Haz doble clic en **`signingReport`**
5. En la consola, busca el SHA-1, debería verse algo así:
   ```
   SHA1: A1:B2:C3:D4:E5:F6:...
   ```
6. **Copia el SHA-1 completo**

#### **Opción B: Desde la Terminal (Windows)**

```powershell
cd C:\Users\carlo\.android
keytool -list -v -keystore debug.keystore -alias androiddebugkey -storepass android -keypass android
```

Busca la línea que dice `SHA1:` y copia el valor.

### **Paso 2: Agregar SHA-1 en Firebase Console**

1. Ve a: https://console.firebase.google.com/
2. Selecciona tu proyecto: **neurodream-a4787**
3. Ve a **Project Settings** (ícono de engranaje)
4. Desplázate hasta **Your apps**
5. Haz clic en tu app Android
6. Haz clic en **"Add fingerprint"**
7. Pega el SHA-1 que copiaste
8. Haz clic en **"Save"**

### **Paso 3: Crear App Web en Firebase (Para obtener Web Client ID)**

1. En **Firebase Console > Project Settings**
2. Desplázate hasta **Your apps**
3. Haz clic en **"Add app"** > Selecciona **Web** (ícono `</>`)
4. **App nickname:** `Neurodream Web` (cualquier nombre)
5. **No necesitas** marcar "Also set up Firebase Hosting"
6. Haz clic en **"Register app"**
7. **IMPORTANTE:** Copia el **Web Client ID** que aparece
   - Formato: `XXXXX-XXXXX.apps.googleusercontent.com`
   - Ejemplo: `716286765543-abc123def456.apps.googleusercontent.com`
8. Haz clic en **"Continue to console"** (no necesitas el código que aparece)

### **Paso 4: Habilitar Google Sign-In en Firebase**

1. Ve a **Firebase Console > Authentication > Sign-in method**
2. Haz clic en **Google**
3. Activa el toggle **"Enable"**
4. Ingresa tu **Email de soporte del proyecto**
5. Haz clic en **"Save"**

### **Paso 5: Actualizar el Código con el Web Client ID**

1. Abre el archivo: `app/src/main/java/com/example/neurodream/ui/screens/LoginScreen.kt`
2. Busca la línea ~55 que dice:
   ```kotlin
   "716286765543-XXXXX.apps.googleusercontent.com"
   ```
3. Reemplázala con tu **Web Client ID real** que copiaste en el Paso 3:
   ```kotlin
   "TU_WEB_CLIENT_ID_AQUI.apps.googleusercontent.com"
   ```

### **Paso 6: Descargar el nuevo google-services.json**

Después de agregar el SHA-1, Firebase genera un nuevo `google-services.json`:

1. Ve a **Firebase Console > Project Settings**
2. Desplázate hasta tu app Android
3. Haz clic en **"google-services.json"** para descargarlo
4. Reemplaza el archivo en: `app/google-services.json`

### **Paso 7: Recompilar la App**

1. En Android Studio: **File > Sync Project with Gradle Files**
2. **Build > Clean Project**
3. **Build > Rebuild Project**
4. **Run > Run 'app'**

## ✅ Verificación

Después de seguir estos pasos:

1. ✅ El SHA-1 está registrado en Firebase
2. ✅ El Web Client ID está configurado en el código
3. ✅ Google Sign-In está habilitado en Firebase
4. ✅ El nuevo google-services.json está en el proyecto

**El error 10 debería desaparecer y Google Sign-In debería funcionar correctamente.**

## 🎯 Si Aún Tienes Problemas

### Verifica que:
- ✅ El SHA-1 que agregaste es el correcto (de debug.keystore)
- ✅ El Web Client ID está correctamente copiado (sin espacios)
- ✅ Google Sign-In está habilitado en Firebase Console
- ✅ El google-services.json está actualizado
- ✅ La app fue recompilada después de los cambios

### Logs Útiles:
Revisa Logcat en Android Studio para ver mensajes más detallados sobre el error.



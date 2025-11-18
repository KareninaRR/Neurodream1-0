# 🔍 Guía de Diagnóstico - Problema de Login

## 🐛 Problema Actual
No puedes iniciar sesión aunque los datos sean correctos. El mensaje genérico "Error al iniciar sesión. Intenta nuevamente." no ayuda a identificar el problema.

## ✅ Mejoras Implementadas

He mejorado el sistema de logging para que puedas ver exactamente qué está fallando. Ahora el sistema registra:

1. **Mensaje completo del error**
2. **Tipo de excepción**
3. **Código de error de Firebase** (si aplica)
4. **Stack trace completo**

## 📋 Pasos para Diagnosticar el Problema

### **Paso 1: Ver los Logs en Android Studio**

1. **Abre Android Studio**
2. **Abre Logcat** (View > Tool Windows > Logcat o presiona `Alt + 6`)
3. **Filtra los logs:**
   ```
   tag:AuthViewModel | tag:AuthRepository
   ```
   
   O busca específicamente:
   ```
   ERROR EN LOGIN
   ```

4. **Intenta iniciar sesión** con tus credenciales
5. **Revisa los logs** que aparecen, especialmente los que empiezan con:
   - `"=== ERROR EN LOGIN ==="`
   - `"Mensaje: ..."`
   - `"Código de error Firebase: ..."`
   - `"Error traducido: ..."`

### **Paso 2: Identificar el Error Específico**

Busca en los logs uno de estos patrones:

#### **A. Error de Contraseña Incorrecta**
```
Código de error Firebase: ERROR_WRONG_PASSWORD
```
**Solución:** La contraseña es incorrecta. Verifica que estés usando la contraseña correcta.

#### **B. Error de Usuario No Encontrado**
```
Código de error Firebase: ERROR_USER_NOT_FOUND
```
**Solución:** El usuario no existe en Firebase Auth. Necesitas crear la cuenta primero.

#### **C. Error de Firestore (Permisos)**
```
Error al obtener documento de Firestore: Permission denied
```
**Solución:** Verifica las reglas de Firestore (ver más abajo).

#### **D. Error de Firestore (Usuario no existe)**
```
Usuario no encontrado en Firestore, creando documento automáticamente
```
**Solución:** El sistema debería crear el documento automáticamente. Si falla, verifica permisos.

#### **E. Error de Red**
```
Error de conexión: [mensaje]
```
**Solución:** Verifica tu conexión a internet.

#### **F. Error Desconocido**
Si ves un mensaje que no está en la lista, **copia el mensaje completo** y compártelo.

## 🔧 Soluciones Comunes

### **Problema 1: Usuario No Existe**

**Síntoma:** Error "No existe una cuenta con este email"

**Solución:**
1. Ve a Firebase Console > Authentication > Users
2. Verifica que tu email esté ahí: `carlos.vaca5527@alumnos.udg.mx`
3. Si no existe, crea el usuario:
   - Haz clic en "Add user"
   - Email: `carlos.vaca5527@alumnos.udg.mx`
   - Contraseña: (la que quieras usar)
   - Guarda
4. Luego intenta iniciar sesión con esa contraseña

### **Problema 2: Contraseña Incorrecta**

**Síntoma:** Error "La contraseña es incorrecta"

**Solución:**
1. Verifica que estés usando la contraseña correcta
2. Si no recuerdas la contraseña:
   - Usa "¿Olvidaste tu contraseña?" en la app
   - O restablece la contraseña desde Firebase Console

### **Problema 3: Error de Permisos de Firestore**

**Síntoma:** Error "Error de permisos. Verifica las reglas de Firestore"

**Solución:**
1. Ve a Firebase Console > Firestore Database > Rules
2. Asegúrate de que las reglas sean:
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /users/{userId} {
         allow read: if request.auth != null;
         allow create: if request.auth != null && request.auth.uid == userId;
         allow update: if request.auth != null && request.auth.uid == userId;
       }
     }
   }
   ```
3. Haz clic en "Publish"

### **Problema 4: Email/Password No Habilitado**

**Síntoma:** Error "Esta operación no está permitida"

**Solución:**
1. Ve a Firebase Console > Authentication > Sign-in method
2. Verifica que **Email/Password** esté habilitado (toggle verde)
3. Si no está habilitado, actívalo y guarda

### **Problema 5: Error de Conexión**

**Síntoma:** Error "Error de conexión"

**Solución:**
1. Verifica tu conexión a internet
2. Verifica que Firebase esté funcionando: https://status.firebase.google.com/
3. Intenta reiniciar la app

## 📝 Información Necesaria para Más Ayuda

Si el problema persiste después de revisar los logs, comparte:

1. **Logs completos de Logcat** (filtrados por `AuthViewModel` o `AuthRepository`)
   - Especialmente los que dicen "=== ERROR EN LOGIN ==="
   
2. **Screenshot** del error mostrado en la app

3. **Configuración de Firebase:**
   - ¿El usuario existe en Authentication > Users?
   - ¿Email/Password está habilitado?
   - ¿Las reglas de Firestore están configuradas?
   - ¿El documento existe en Firestore > users?

4. **Datos que estás usando:**
   - Email (puedes ocultar parte si prefieres)
   - ¿La contraseña es correcta?
   - ¿Funcionaba antes?

## 🎯 Próximos Pasos

1. ✅ **Ejecuta la app** con los cambios implementados
2. ✅ **Abre Logcat** y filtra por `AuthViewModel`
3. ✅ **Intenta iniciar sesión** y revisa los logs
4. ✅ **Comparte los logs** si el problema persiste para identificar el error exacto

## 💡 Tip Pro

Si no ves los logs en Logcat:
1. Asegúrate de que el dispositivo/emulador esté seleccionado en el dropdown
2. Verifica que el nivel de log esté en "Verbose" o "Error"
3. Limpia los logs anteriores (botón "Clear" en Logcat)
4. Intenta iniciar sesión de nuevo



# 🔧 Solución al Error de Permisos de Firestore

## 🐛 Problema
Error: "Error de permisos. Verifica las reglas de Firestore en Firebase Console."

Este error ocurre cuando intentas crear una cuenta y las reglas de Firestore no permiten que el usuario autenticado escriba en la colección `users`.

## ✅ Solución Rápida

### **Paso 1: Ir a Firebase Console**

1. Ve a: https://console.firebase.google.com/
2. Selecciona tu proyecto: **neurodream-a4787**
3. Ve a **Firestore Database**
4. Haz clic en la pestaña **"Rules"** (Reglas)

### **Paso 2: Configurar las Reglas de Firestore**

Reemplaza las reglas actuales con estas:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Reglas para la colección de usuarios
    match /users/{userId} {
      // Permitir lectura si el usuario está autenticado
      allow read: if request.auth != null;
      
      // Permitir escritura (crear/actualizar) si:
      // 1. El usuario está autenticado
      // 2. El userId del documento coincide con el UID del usuario autenticado
      // 3. O si el documento no existe (para permitir creación durante registro)
      allow create: if request.auth != null && request.auth.uid == userId;
      allow update: if request.auth != null && request.auth.uid == userId;
      allow delete: if request.auth != null && request.auth.uid == userId;
    }
    
    // Si tienes otras colecciones, agrega reglas similares
    // Por ejemplo, para cuestionarios:
    match /questionnaires/{questionnaireId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### **Paso 3: Publicar las Reglas**

1. Haz clic en **"Publish"** (Publicar)
2. Espera a que se confirmen los cambios
3. Deberías ver un mensaje de éxito

### **Paso 4: Probar de Nuevo**

1. Vuelve a la app
2. Intenta crear una cuenta nuevamente
3. Debería funcionar correctamente ahora

## 🔍 Verificación

### **Verificar que las Reglas se Aplicaron:**

1. Ve a **Firestore Database > Rules**
2. Verifica que las reglas que copiaste estén ahí
3. Debe decir **"Published"** en la parte superior

### **Verificar que el Usuario se Creó:**

1. Ve a **Firestore Database > Data**
2. Deberías ver la colección `users`
3. Deberías ver un documento con el UID del usuario que acabas de crear
4. El documento debe tener los campos: `email`, `name`, `createdAt`, `lastLoginAt`

## 🛡️ Reglas Más Permisivas (Solo para Desarrollo)

Si las reglas anteriores no funcionan, puedes usar estas reglas más permisivas **SOLO PARA DESARROLLO**:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // PERMITIR TODO PARA USUARIOS AUTENTICADOS (SOLO DESARROLLO)
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

**⚠️ IMPORTANTE:** Estas reglas son muy permisivas y solo deben usarse durante el desarrollo. Para producción, usa las reglas más específicas del Paso 2.

## 📝 Explicación de las Reglas

### **Reglas Específicas (Recomendadas):**

```javascript
match /users/{userId} {
  allow read: if request.auth != null;
  allow create: if request.auth != null && request.auth.uid == userId;
  allow update: if request.auth != null && request.auth.uid == userId;
}
```

**Significado:**
- `allow read`: Cualquier usuario autenticado puede leer documentos en `users`
- `allow create`: Solo puede crear un documento si el `userId` del documento coincide con su propio `uid`
- `allow update`: Solo puede actualizar su propio documento (donde `userId == uid`)

### **Por qué Funciona:**

Durante el registro:
1. Firebase Auth crea el usuario y le asigna un `uid`
2. El código intenta crear un documento en Firestore con `document(firebaseUser.uid).set(...)`
3. Las reglas verifican que `request.auth.uid == userId` (donde `userId` es `firebaseUser.uid`)
4. Como coinciden, se permite la creación ✅

## 🐛 Si Aún Tienes Problemas

### **1. Verificar que Authentication esté Habilitado**
- Firebase Console > Authentication > Sign-in method
- Asegúrate de que **Email/Password** esté habilitado

### **2. Verificar que Firestore esté Creado**
- Firebase Console > Firestore Database
- Debe estar creada la base de datos
- No debe estar en modo "bloqueado"

### **3. Verificar los Logs**
- Revisa Logcat en Android Studio
- Busca mensajes que contengan "Permission denied" o "Firestore"
- Esto te dará más detalles sobre el error específico

### **4. Limpiar y Recompilar**
```bash
# En Android Studio:
1. Build > Clean Project
2. Build > Rebuild Project
3. Run > Run 'app'
```

## ✅ Checklist

- [ ] Reglas de Firestore configuradas correctamente
- [ ] Reglas publicadas (estado "Published")
- [ ] Authentication > Email/Password habilitado
- [ ] Firestore Database creada
- [ ] App recompilada después de los cambios
- [ ] Intento de registro funciona

## 🎯 Resultado Esperado

Después de configurar las reglas correctamente:
- ✅ El registro debería funcionar sin errores
- ✅ El usuario debería aparecer en Authentication > Users
- ✅ Los datos del usuario deberían aparecer en Firestore > users
- ✅ El usuario debería poder iniciar sesión después



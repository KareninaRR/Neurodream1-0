# 🔥 Instrucciones para Configurar Firebase

## 📋 Pasos para Configurar Firebase

### 1. Crear Proyecto en Firebase Console
1. Ir a: https://console.firebase.google.com/
2. Hacer clic en "Crear un proyecto"
3. Nombre del proyecto: `neurodream`
4. Desactivar Google Analytics (opcional)
5. Crear proyecto

### 2. Agregar App Android
1. En el proyecto creado, hacer clic en el ícono de Android
2. **Package name:** `com.example.neurodream`
3. **App nickname:** `Neurodream Android`
4. **SHA-1:** (dejar vacío por ahora)
5. Registrar app

### 3. Descargar google-services.json
1. Descargar el archivo `google-services.json`
2. Colocar el archivo en: `app/google-services.json`
3. **IMPORTANTE:** Reemplazar el archivo placeholder

### 4. Configurar Authentication
1. Ir a: `Authentication > Sign-in method`
2. Habilitar **Email/Password**
3. Habilitar **Google** (opcional)

### 5. Configurar Firestore Database
1. Ir a: `Firestore Database`
2. Crear base de datos
3. Seleccionar modo de prueba
4. Elegir ubicación (us-central1 recomendado)

## 📊 Cómo Ver las Tablas/Colecciones

### Ver Usuarios Registrados
```
Firebase Console > Authentication > Users
```
- Lista de usuarios
- Email, UID, fecha de creación
- Estado de verificación

### Ver Datos en Firestore
```
Firebase Console > Firestore Database > Data
```

**Estructura de datos:**
```
📁 neurodream (proyecto)
└── 📁 users (colección)
    ├── 📄 [user_id_1] (documento)
    │   ├── id: "abc123"
    │   ├── email: "usuario@ejemplo.com"
    │   ├── name: "Juan Pérez"
    │   ├── profileImageUrl: null
    │   ├── createdAt: 1703123456789
    │   └── lastLoginAt: 1703123456789
    └── 📄 [user_id_2] (documento)
        ├── id: "def456"
        ├── email: "maria@ejemplo.com"
        ├── name: "María García"
        └── ...
```

## 🔧 Configuración de Reglas de Firestore

### Reglas Básicas (Desarrollo)
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### Reglas Más Específicas (Producción)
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

## 🚀 Probar la Aplicación

### 1. Sincronizar Proyecto
```bash
# En Android Studio:
1. File > Sync Project with Gradle Files
2. Build > Clean Project
3. Build > Rebuild Project
```

### 2. Ejecutar Aplicación
```bash
1. Conectar dispositivo o emulador
2. Run > Run 'app'
3. Probar registro de usuario
4. Verificar en Firebase Console
```

## 📱 Funcionalidades Disponibles

### ✅ Autenticación
- Registro con email/contraseña
- Login con email/contraseña
- Recuperación de contraseña
- Logout
- Persistencia de sesión

### ✅ Base de Datos
- Almacenamiento en Firestore
- Actualización de último login
- Gestión de perfiles

### ✅ UI/UX
- Validaciones de formularios
- Estados de carga
- Manejo de errores
- Navegación fluida

## 🔍 Verificar Configuración

### En Firebase Console:
1. **Authentication > Users** - Ver usuarios registrados
2. **Firestore Database > Data** - Ver colección `users`
3. **Project Settings** - Verificar configuración de app

### En la Aplicación:
1. Registrar nuevo usuario
2. Hacer login
3. Verificar navegación a pantalla principal
4. Probar logout

## 🆘 Solución de Problemas

### Error: "google-services.json not found"
- Verificar que el archivo esté en `app/google-services.json`
- Sincronizar proyecto con Gradle

### Error: "Firebase not initialized"
- Verificar que el plugin de Google Services esté aplicado
- Limpiar y reconstruir proyecto

### Error: "Permission denied"
- Verificar reglas de Firestore
- Asegurar que el usuario esté autenticado

## 📞 Soporte

Si tienes problemas:
1. Verificar logs en Android Studio
2. Revisar Firebase Console
3. Consultar documentación oficial de Firebase

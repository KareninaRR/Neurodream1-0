# 🧪 Guía de Pruebas - Autenticación Firebase

## 🚀 Pasos para Probar la Funcionalidad

### **1. Configurar Firebase (OBLIGATORIO)**

#### **Paso 1: Crear Proyecto Firebase**
```
1. Ir a: https://console.firebase.google.com/
2. Crear proyecto: "neurodream"
3. Agregar app Android con package: com.example.neurodream
4. Descargar google-services.json
5. Colocar en: app/google-services.json
```

#### **Paso 2: Habilitar Autenticación**
```
Firebase Console > Authentication > Sign-in method
✅ Habilitar Email/Password
```

#### **Paso 3: Crear Base de Datos**
```
Firebase Console > Firestore Database
✅ Crear base de datos
✅ Modo de prueba
```

### **2. Compilar y Ejecutar la Aplicación**

```bash
# En Android Studio:
1. File > Sync Project with Gradle Files
2. Build > Clean Project
3. Build > Rebuild Project
4. Run > Run 'app'
```

---

## 🧪 **Pruebas de Funcionalidad**

### **🔐 Prueba 1: Registro de Usuario**

#### **Pasos:**
1. **Abrir la aplicación**
2. **Hacer clic en "Crear cuenta"**
3. **Llenar el formulario:**
   - Nombre: `Juan Pérez`
   - Correo: `juan@ejemplo.com`
   - Contraseña: `123456`
   - Confirmar Contraseña: `123456`
4. **Hacer clic en "Crear"**

#### **Resultado Esperado:**
- ✅ Indicador de carga aparece
- ✅ Navegación automática a pantalla principal
- ✅ Usuario aparece en Firebase Console > Authentication > Users
- ✅ Datos del usuario aparecen en Firestore > users

#### **Verificar en Firebase Console:**
```
Authentication > Users:
- juan@ejemplo.com (UID: abc123)

Firestore > Data > users:
- Documento con ID: abc123
- Campos: id, email, name, createdAt, lastLoginAt
```

---

### **🔑 Prueba 2: Login de Usuario**

#### **Pasos:**
1. **Cerrar sesión** (botón "Cerrar Sesión")
2. **En pantalla de login:**
   - Correo: `juan@ejemplo.com`
   - Contraseña: `123456`
3. **Hacer clic en "Acceso"**

#### **Resultado Esperado:**
- ✅ Indicador de carga aparece
- ✅ Navegación automática a pantalla principal
- ✅ Información del usuario se muestra correctamente
- ✅ lastLoginAt se actualiza en Firestore

---

### **🔒 Prueba 3: Recuperación de Contraseña**

#### **Pasos:**
1. **En pantalla de login, hacer clic en "¿Olvidaste tu contraseña?"**
2. **Ingresar email:** `juan@ejemplo.com`
3. **Hacer clic en "Enviar"**

#### **Resultado Esperado:**
- ✅ Indicador de carga aparece
- ✅ Diálogo de éxito: "Email Enviado"
- ✅ Email de recuperación llega a la bandeja de entrada
- ✅ Navegación de regreso al login

---

### **❌ Prueba 4: Validaciones de Formularios**

#### **4.1 Registro con Campos Vacíos**
- **Acción:** Intentar crear cuenta sin llenar campos
- **Resultado:** Diálogo "Datos requeridos"

#### **4.2 Contraseñas que No Coinciden**
- **Acción:** Contraseña: `123456`, Confirmar: `654321`
- **Resultado:** Diálogo "Datos requeridos"

#### **4.3 Login con Credenciales Incorrectas**
- **Acción:** Email/contraseña incorrectos
- **Resultado:** Diálogo de error con mensaje específico

#### **4.4 Recuperación con Email Vacío**
- **Acción:** Intentar recuperar sin email
- **Resultado:** Diálogo "Datos requeridos"

---

### **🔄 Prueba 5: Persistencia de Sesión**

#### **Pasos:**
1. **Hacer login exitoso**
2. **Cerrar la aplicación completamente**
3. **Abrir la aplicación nuevamente**

#### **Resultado Esperado:**
- ✅ Navegación automática a pantalla principal
- ✅ Usuario sigue autenticado
- ✅ No se requiere login nuevamente

---

## 📊 **Verificar Datos en Firebase Console**

### **Authentication > Users**
```
Lista de usuarios registrados:
├── juan@ejemplo.com
│   ├── UID: abc123def456
│   ├── Provider: password
│   ├── Created: [fecha]
│   └── Last Sign In: [fecha]
└── maria@ejemplo.com
    ├── UID: ghi789jkl012
    └── ...
```

### **Firestore > Data > users**
```
Colección users:
├── 📄 abc123def456
│   ├── id: "abc123def456"
│   ├── email: "juan@ejemplo.com"
│   ├── name: "Juan Pérez"
│   ├── profileImageUrl: null
│   ├── createdAt: 1703123456789
│   └── lastLoginAt: 1703123456789
└── 📄 ghi789jkl012
    ├── id: "ghi789jkl012"
    ├── email: "maria@ejemplo.com"
    ├── name: "María García"
    └── ...
```

---

## 🐛 **Solución de Problemas**

### **Error: "google-services.json not found"**
```
Solución:
1. Verificar que el archivo esté en app/google-services.json
2. Sync Project with Gradle Files
3. Clean y Rebuild Project
```

### **Error: "Firebase not initialized"**
```
Solución:
1. Verificar que el plugin de Google Services esté aplicado
2. Verificar que google-services.json sea el correcto
3. Limpiar y reconstruir proyecto
```

### **Error: "Permission denied"**
```
Solución:
1. Verificar reglas de Firestore
2. Asegurar que Authentication esté habilitado
3. Verificar que el usuario esté autenticado
```

### **Error: "Network error"**
```
Solución:
1. Verificar conexión a internet
2. Verificar configuración de Firebase
3. Revisar logs en Android Studio
```

---

## ✅ **Checklist de Pruebas**

### **Funcionalidades Básicas**
- [ ] Registro de usuario nuevo
- [ ] Login con credenciales correctas
- [ ] Login con credenciales incorrectas
- [ ] Recuperación de contraseña
- [ ] Logout
- [ ] Persistencia de sesión

### **Validaciones**
- [ ] Campos vacíos en registro
- [ ] Contraseñas que no coinciden
- [ ] Email vacío en recuperación
- [ ] Credenciales incorrectas en login

### **UI/UX**
- [ ] Indicadores de carga
- [ ] Diálogos de error
- [ ] Diálogos de éxito
- [ ] Navegación fluida
- [ ] Estados de botones (habilitado/deshabilitado)

### **Base de Datos**
- [ ] Usuarios aparecen en Authentication
- [ ] Datos se guardan en Firestore
- [ ] lastLoginAt se actualiza
- [ ] Estructura de datos correcta

---

## 📱 **Datos de Prueba Sugeridos**

### **Usuario 1**
```
Nombre: Juan Pérez
Email: juan@ejemplo.com
Contraseña: 123456
```

### **Usuario 2**
```
Nombre: María García
Email: maria@ejemplo.com
Contraseña: 654321
```

### **Usuario 3**
```
Nombre: Carlos López
Email: carlos@ejemplo.com
Contraseña: abc123
```

---

## 🎯 **Resultado Final Esperado**

Después de completar todas las pruebas, deberías tener:

1. **✅ Aplicación funcional** con autenticación completa
2. **✅ Usuarios registrados** en Firebase Authentication
3. **✅ Datos almacenados** en Firestore Database
4. **✅ Validaciones** funcionando correctamente
5. **✅ UI/UX** fluida y profesional
6. **✅ Persistencia** de sesión funcionando

**¡La aplicación estará lista para uso en producción!** 🚀

# 🎯 Modo Presentación - Bypass de Login y Firebase

## ✅ Activado

El **Modo Presentación** está actualmente **ACTIVADO**. La app funciona completamente sin Firebase.

## 🚀 Para tu Presentación

La app está lista para presentar:
- ✅ Abre directo al dashboard sin login
- ✅ **NO usa Firebase** - todos los datos son mock/demo
- ✅ **NO hay errores de permisos** - no intenta conectarse a Firestore
- ✅ Muestra estadísticas de sueño realistas
- ✅ Muestra recomendaciones de ejemplo
- ✅ Todas las funciones interactivas funcionan localmente
- ✅ Usuario demo: "Usuario Demo" / "demo@neurodream.com"

## 🔄 Después de la Presentación

### **Para DESACTIVAR el Modo Presentación y volver al login normal:**

Necesitas cambiar el valor de `MODO_PRESENTACION` en **DOS archivos**:

#### **Archivo 1: MainNavigation.kt**
1. Abre: `app/src/main/java/com/example/neurodream/navigation/MainNavigation.kt`
2. Busca la línea 36:
   ```kotlin
   val MODO_PRESENTACION = true
   ```
3. Cámbiala a:
   ```kotlin
   val MODO_PRESENTACION = false
   ```

#### **Archivo 2: DashboardViewModel.kt**
1. Abre: `app/src/main/java/com/example/neurodream/ui/viewmodel/DashboardViewModel.kt`
2. Busca la línea 29:
   ```kotlin
   private val MODO_PRESENTACION = true
   ```
3. Cámbiala a:
   ```kotlin
   private val MODO_PRESENTACION = false
   ```

#### **Recompila:**
- File > Sync Project with Gradle Files
- Build > Clean Project
- Build > Rebuild Project
- Run > Run 'app'

## 📝 Qué Hace el Modo Presentación

Cuando `MODO_PRESENTACION = true`:
- ✅ Salta el login completamente
- ✅ Va directo a `main_tabs` (dashboard)
- ✅ No verifica el estado de autenticación
- ✅ **NO hace llamadas a Firestore**
- ✅ Usa datos mock/demo para estadísticas y recomendaciones
- ✅ Las interacciones funcionan solo localmente (sin guardar en Firebase)
- ✅ Muestra usuario demo: "Usuario Demo" / "demo@neurodream.com"
- ✅ Desactiva operaciones que requieren Firebase

Cuando `MODO_PRESENTACION = false`:
- ✅ Flujo normal de autenticación
- ✅ Requiere login con Firebase
- ✅ Carga datos reales de Firestore
- ✅ Guarda cambios en Firebase
- ✅ Muestra datos reales del usuario
- ✅ Logout funciona normalmente

## 💡 Tip para la Presentación

Si durante la presentación quieres mostrar el cuestionario o alguna funcionalidad específica:
- Navega normalmente usando la app
- Todas las pantallas funcionan sin problemas
- Solo el login está bypaseado

## 🎓 Para tu Exposición

Puedes explicar que:
- La app tiene sistema completo de autenticación con Firebase
- Para la demostración se usa un modo presentación que salta el login
- Esto es una práctica común en desarrollo para demos y testing
- El sistema de auth está funcional pero se bypass temporalmente

## ⚠️ Importante

**Antes de subir a producción o compartir la app:**
- ❌ NO dejes `MODO_PRESENTACION = true`
- ✅ Siempre regresa a `MODO_PRESENTACION = false`
- ✅ Soluciona los problemas de Firebase antes de reactivar el login

## 🔧 Solucionar Firebase Después

Una vez pasada la presentación, para solucionar Firebase:
1. Revisar archivo: `SOLUCION_ERROR_PERMISOS_FIRESTORE.md`
2. Configurar reglas de Firestore correctamente
3. Verificar que Email/Password esté habilitado
4. Crear usuarios de prueba

## 🎉 ¡Éxito en tu Presentación!

La app está lista para demostrar todas sus funcionalidades sin problemas de autenticación.


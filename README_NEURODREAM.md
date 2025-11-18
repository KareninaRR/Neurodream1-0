# Neurodream - App de Seguimiento del Sueño para Estudiantes

## 📱 Descripción

Neurodream es una aplicación móvil desarrollada en Android con Jetpack Compose que ayuda a los estudiantes universitarios a mejorar sus hábitos de sueño mediante el seguimiento, análisis y recomendaciones personalizadas.

## 🏗️ Arquitectura

El proyecto sigue las mejores prácticas de desarrollo Android con:

- **Arquitectura MVVM** (Model-View-ViewModel)
- **Jetpack Compose** para la UI
- **Firebase Authentication** para autenticación
- **Firestore** para base de datos
- **Coroutines** para operaciones asíncronas
- **WorkManager** para notificaciones programadas

## 🚀 Funcionalidades Implementadas

### 🔐 Autenticación
- Registro e inicio de sesión con email y contraseña
- Verificación automática del cuestionario inicial
- Redirección inteligente basada en el estado del usuario

### 📝 Cuestionario Inicial (5 Bloques)
1. **Datos Contextuales**: Edad, carrera, materias por semana, trabajo
2. **Hábitos de Sueño**: Horas promedio, hora de dormir/despertar
3. **Actividad Física**: Deportes, tipo y duración
4. **Calidad Percibida**: Escala 1-5, despertares nocturnos
5. **Estilo de Vida**: Tiempo de pantallas, cafeína, actividades previas

### 📊 Dashboard Principal
- Estadísticas de sueño (horas promedio, calidad, consistencia)
- Recomendaciones personalizadas basadas en datos
- Selector de período (semana, mes, año)
- Sección preparada para evolución futura

### 📅 Registros Diarios
- Formulario completo para datos diarios de sueño
- Hora real de dormir/despertar
- Calidad percibida del sueño
- Actividad física realizada
- Consumo de cafeína
- Notas adicionales

### 🤖 Sistema de Recomendaciones
- Motor de reglas heurísticas
- Análisis de patrones de sueño
- Recomendaciones por categorías:
  - Horario de sueño
  - Reducción de cafeína
  - Tiempo de pantallas
  - Actividad física
  - Rutina nocturna
  - Calidad del sueño

### 📤 Exportación de Datos
- Formato JSON para análisis en Google Colab
- Variables convertidas a escalas numéricas
- Datos preparados para procesamiento de IA

### 🔔 Notificaciones Inteligentes
- Recordatorios de hora de dormir
- Alertas de calidad de sueño baja
- Notificaciones de nuevas recomendaciones
- Programación automática basada en horarios del usuario

## 📁 Estructura del Proyecto

```
app/src/main/java/com/example/neurodream/
├── data/
│   ├── model/                    # Modelos de datos
│   │   ├── User.kt
│   │   ├── Questionnaire.kt
│   │   └── SleepRecord.kt
│   └── repository/              # Repositorios de datos
│       ├── AuthRepository.kt
│       ├── QuestionnaireRepository.kt
│       └── RecommendationRepository.kt
├── ui/
│   ├── components/              # Componentes reutilizables
│   │   ├── QuestionnaireBlock1.kt
│   │   ├── SleepStatisticsCard.kt
│   │   └── RecommendationCard.kt
│   ├── screens/                # Pantallas principales
│   │   ├── LoginScreen.kt
│   │   ├── QuestionnaireScreen.kt
│   │   ├── DashboardScreen.kt
│   │   └── SleepRecordScreen.kt
│   ├── viewmodel/              # ViewModels
│   │   ├── AuthViewModel.kt
│   │   ├── QuestionnaireViewModel.kt
│   │   ├── SleepRecordViewModel.kt
│   │   └── DashboardViewModel.kt
│   └── theme/                  # Tema de la aplicación
├── navigation/                 # Navegación
│   └── AppNavigation.kt
├── notifications/              # Sistema de notificaciones
│   ├── NotificationService.kt
│   ├── NotificationWorker.kt
│   └── NotificationScheduler.kt
└── MainActivity.kt
```

## 🛠️ Configuración del Proyecto

### Dependencias Principales
```kotlin
// Firebase
implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
implementation("com.google.firebase:firebase-auth-ktx")
implementation("com.google.firebase:firebase-firestore-ktx")
implementation("com.google.firebase:firebase-messaging-ktx")

// Jetpack Compose
implementation("androidx.compose.material3:material3")
implementation("androidx.navigation:navigation-compose")

// WorkManager para notificaciones
implementation("androidx.work:work-runtime-ktx:2.9.0")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
```

### Permisos Requeridos
```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
```

## 🔄 Flujo de la Aplicación

1. **Inicio**: Usuario inicia sesión o se registra
2. **Verificación**: Sistema verifica si completó el cuestionario
3. **Cuestionario**: Si no lo completó, redirige al cuestionario (5 bloques)
4. **Dashboard**: Muestra estadísticas y recomendaciones
5. **Registros**: Usuario puede agregar registros diarios
6. **Notificaciones**: Sistema envía recordatorios automáticos

## 📊 Modelo de Datos

### Estructura en Firestore
```
users/{uid}/
├── questionnaire/initial/       # Cuestionario inicial
├── registros/{fecha}/          # Registros diarios
└── recommendations/             # Recomendaciones
```

### Variables para Análisis
- **Escalas ordinales** → números (1-5)
- **Rangos de tiempo** → valores promedio
- **Actividades múltiples** → binarias (1 = sí, 0 = no)

## 🎯 Próximas Mejoras

- [ ] Integración con IA para análisis avanzado
- [ ] Gráficos de evolución del sueño
- [ ] Integración con wearables
- [ ] Modo offline
- [ ] Exportación a CSV
- [ ] Análisis de tendencias
- [ ] Gamificación

## 🧪 Testing

El proyecto está preparado para:
- Pruebas unitarias de ViewModels
- Pruebas de integración con Firebase
- Pruebas de UI con Compose Testing

## 📱 Compatibilidad

- **Android**: API 26+ (Android 8.0+)
- **Target SDK**: 36 (Android 14)
- **Compile SDK**: 36

## 🚀 Instalación

1. Clonar el repositorio
2. Abrir en Android Studio
3. Configurar Firebase (agregar `google-services.json`)
4. Sincronizar dependencias
5. Ejecutar en dispositivo/emulador

## 📄 Licencia

Este proyecto está desarrollado como parte de un sistema de seguimiento del sueño para estudiantes universitarios.










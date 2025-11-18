package com.example.neurodream.data.model

import com.google.firebase.firestore.DocumentId

/**
 * Modelo de datos para el cuestionario inicial del usuario
 * Se guarda en users/{uid}/questionnaire en Firestore
 */
data class Questionnaire(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val completedAt: Long = System.currentTimeMillis(),
    
    // Datos contextuales
    val age: Int = 0,
    val career: String = "",
    val subjectsPerWeek: Int = 0,
    val worksWhileStudying: Boolean = false,
    
    // Hábitos de sueño
    val averageSleepHours: Double = 0.0,
    val bedtime: String = "", // Formato HH:mm
    val wakeTime: String = "", // Formato HH:mm
    
    // Actividad física
    val practicesSports: Boolean = false,
    val sportType: String = "",
    val sportHoursPerWeek: Double = 0.0,
    
    // Calidad percibida
    val sleepQuality: Int = 0, // Escala 1-5 (Muy mala=1, Muy buena=5)
    val nightAwakenings: Int = 0,
    
    // Estilo de vida
    val screenTimeBeforeBed: Int = 0, // Minutos
    val caffeineBeforeBed: Boolean = false,
    val activitiesBeforeBed: List<String> = emptyList() // estudio, redes, leer, ejercicio, series
)



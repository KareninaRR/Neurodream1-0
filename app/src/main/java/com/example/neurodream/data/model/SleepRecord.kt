package com.example.neurodream.data.model

import com.google.firebase.firestore.DocumentId

/**
 * Modelo para representar un registro diario de sueño
 */
data class SleepRecord(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val date: String = "", // Formato: yyyy-MM-dd
    val actualBedtime: String = "", // Hora real de dormir (HH:mm)
    val actualWakeTime: String = "", // Hora real de despertar (HH:mm)
    val sleepQuality: Int = 0, // Calidad del sueño (1-5)
    val physicalActivity: Boolean = false, // Si hizo actividad física
    val physicalActivityType: String = "", // Tipo de actividad
    val physicalActivityDuration: Int = 0, // Duración en minutos
    val caffeineConsumption: Boolean = false, // Si consumió cafeína
    val caffeineAmount: Int = 0, // Cantidad de cafeína
    val notes: String = "", // Notas adicionales
    val recordedAt: Long = System.currentTimeMillis() // Timestamp de registro
) {
    /**
     * Calcular duración del sueño en horas
     */
    fun calculateSleepDuration(): Double {
        if (actualBedtime.isBlank() || actualWakeTime.isBlank()) {
            return 0.0
        }
        
        val bedtime = parseTime(actualBedtime)
        val wakeTime = parseTime(actualWakeTime)
        
        return if (wakeTime > bedtime) {
            (wakeTime - bedtime) / 60.0
        } else {
            ((24 * 60) - bedtime + wakeTime) / 60.0
        }
    }
    
    /**
     * Obtener calidad del sueño como texto
     */
    fun getSleepQualityText(): String {
        return when (sleepQuality) {
            1 -> "Muy mala"
            2 -> "Mala"
            3 -> "Regular"
            4 -> "Buena"
            5 -> "Muy buena"
            else -> "No especificada"
        }
    }
    
    /**
     * Verificar si el registro está completo
     */
    fun isComplete(): Boolean {
        return actualBedtime.isNotBlank() && 
               actualWakeTime.isNotBlank() && 
               sleepQuality > 0
    }
    
    fun parseTime(timeString: String): Int {
        val parts = timeString.split(":")
        return if (parts.size == 2) {
            parts[0].toInt() * 60 + parts[1].toInt()
        } else 0
    }
}

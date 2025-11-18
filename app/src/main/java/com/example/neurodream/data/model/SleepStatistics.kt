package com.example.neurodream.data.model

/**
 * Modelo para representar estadísticas de sueño del usuario
 */
data class SleepStatistics(
    val userId: String = "",
    val period: String = "week", // week, month, year
    val averageSleepHours: Double = 0.0, // Promedio de horas de sueño
    val averageBedtime: String = "00:00", // Hora promedio de dormir
    val averageWakeTime: String = "00:00", // Hora promedio de despertar
    val averageSleepQuality: Double = 0.0, // Calidad promedio del sueño (1-5)
    val totalRecords: Int = 0, // Total de registros
    val consistencyScore: Double = 0.0, // Puntuación de consistencia (0-100)
    val bestSleepDay: String = "", // Mejor día de sueño
    val worstSleepDay: String = "", // Peor día de sueño
    val totalSleepHours: Double = 0.0, // Total de horas dormidas en el período
    val sleepEfficiency: Double = 0.0, // Eficiencia del sueño
    val lastUpdated: Long = System.currentTimeMillis()
) {
    /**
     * Obtener descripción del período
     */
    fun getPeriodDescription(): String {
        return when (period) {
            "week" -> "Última semana"
            "month" -> "Último mes"
            "year" -> "Último año"
            else -> "Período seleccionado"
        }
    }
    
    /**
     * Obtener color para la calidad del sueño
     */
    fun getSleepQualityColor(): String {
        return when {
            averageSleepQuality >= 4.0 -> "#4CAF50" // Verde
            averageSleepQuality >= 3.0 -> "#FF9800" // Naranja
            else -> "#F44336" // Rojo
        }
    }
    
    /**
     * Obtener emoji para la calidad del sueño
     */
    fun getSleepQualityEmoji(): String {
        return when {
            averageSleepQuality >= 4.0 -> "😴"
            averageSleepQuality >= 3.0 -> "😐"
            else -> "😵"
        }
    }
    
    /**
     * Obtener texto de evaluación del sueño
     */
    fun getSleepEvaluation(): String {
        return when {
            averageSleepHours >= 8.0 && averageSleepQuality >= 4.0 -> "Excelente"
            averageSleepHours >= 7.0 && averageSleepQuality >= 3.0 -> "Bueno"
            averageSleepHours >= 6.0 -> "Regular"
            else -> "Necesita mejorar"
        }
    }
    
    /**
     * Obtener recomendación basada en estadísticas
     */
    fun getRecommendation(): String {
        return when {
            averageSleepHours < 6.0 -> "Intenta dormir más horas"
            averageSleepHours > 9.0 -> "Considera reducir las horas de sueño"
            averageSleepQuality < 3.0 -> "Mejora la calidad de tu sueño"
            consistencyScore < 50.0 -> "Mantén horarios más consistentes"
            else -> "¡Buen trabajo! Mantén tus hábitos"
        }
    }
}








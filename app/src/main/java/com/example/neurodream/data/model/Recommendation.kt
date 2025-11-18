package com.example.neurodream.data.model

/**
 * Modelo para representar una recomendación personalizada
 */
data class Recommendation(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "", // sleep_schedule, caffeine, exercise, etc.
    val priority: Int = 1, // 1 = baja, 2 = media, 3 = alta
    val isRead: Boolean = false,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
) {
    /**
     * Obtener emoji para la categoría
     */
    fun getCategoryEmoji(): String {
        return when (category) {
            "sleep_schedule" -> "⏰"
            "caffeine" -> "☕"
            "exercise" -> "🏃‍♂️"
            "screen_time" -> "📱"
            "bedtime_routine" -> "🛁"
            "sleep_quality" -> "😴"
            else -> "💡"
        }
    }
    
    /**
     * Obtener color para la prioridad
     */
    fun getPriorityColor(): String {
        return when (priority) {
            3 -> "#F44336" // Rojo - Alta
            2 -> "#FF9800" // Naranja - Media
            1 -> "#4CAF50" // Verde - Baja
            else -> "#9E9E9E" // Gris - Sin prioridad
        }
    }
    
    /**
     * Obtener texto de prioridad
     */
    fun getPriorityText(): String {
        return when (priority) {
            3 -> "Alta"
            2 -> "Media"
            1 -> "Baja"
            else -> "Sin prioridad"
        }
    }
    
    /**
     * Obtener estado del texto
     */
    fun getStatusText(): String {
        return when {
            isCompleted -> "Completada"
            isRead -> "Leída"
            else -> "Nueva"
        }
    }
}








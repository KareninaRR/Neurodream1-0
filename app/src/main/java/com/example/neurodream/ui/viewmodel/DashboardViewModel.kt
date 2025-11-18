package com.example.neurodream.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.neurodream.data.model.Recommendation
import com.example.neurodream.data.model.SleepStatistics
import com.example.neurodream.data.repository.QuestionnaireRepository
import com.example.neurodream.data.repository.RecommendationRepository
import com.example.neurodream.notifications.NotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para el dashboard principal
 */
class DashboardViewModel : ViewModel() {
    private val questionnaireRepository = QuestionnaireRepository()
    private val recommendationRepository = RecommendationRepository()
    private var notificationScheduler: NotificationScheduler? = null
    
    // ========================================
    // 🎯 MODO PRESENTACIÓN
    // ========================================
    // Cambiar a 'false' para usar datos reales de Firestore
    // ========================================
    private val MODO_PRESENTACION = true
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _statistics = MutableStateFlow<SleepStatistics?>(null)
    val statistics: StateFlow<SleepStatistics?> = _statistics.asStateFlow()
    
    private val _recommendations = MutableStateFlow<List<Recommendation>>(emptyList())
    val recommendations: StateFlow<List<Recommendation>> = _recommendations.asStateFlow()
    
    
    private val _selectedPeriod = MutableStateFlow("week")
    val selectedPeriod: StateFlow<String> = _selectedPeriod.asStateFlow()
    
    init {
        if (MODO_PRESENTACION) {
            // Cargar datos mock para la presentación
            loadMockData()
        }
    }
    
    /**
     * Cargar datos del dashboard
     */
    fun loadDashboardData(userId: String, period: String = "week", context: android.content.Context? = null) {
        if (MODO_PRESENTACION) {
            // En modo presentación, usar datos mock
            Log.d("DashboardViewModel", "MODO PRESENTACIÓN: Usando datos mock")
            _selectedPeriod.value = period
            loadMockData()
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            _selectedPeriod.value = period
            _errorMessage.value = null // Limpiar errores anteriores
            
            try {
                Log.d("DashboardViewModel", "Cargando datos del dashboard para usuario: $userId")
                
                // Cargar estadísticas
                loadStatistics(userId, period)
                
                // Cargar recomendaciones
                loadRecommendations(userId)
                
                // Configurar notificaciones si se proporciona el contexto
                context?.let { ctx ->
                    setupNotifications(userId, ctx)
                }
                
                Log.d("DashboardViewModel", "Datos del dashboard cargados exitosamente")
                
            } catch (e: Exception) {
                Log.e("DashboardViewModel", "Error al cargar datos del dashboard: ${e.message}")
                _errorMessage.value = "Error al cargar dashboard: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Cargar datos mock para modo presentación
     */
    private fun loadMockData() {
        // Estadísticas de sueño mock
        _statistics.value = SleepStatistics(
            userId = "demo_user",
            period = _selectedPeriod.value,
            averageSleepHours = 7.5,
            averageBedtime = "23:00",
            averageWakeTime = "06:30",
            averageSleepQuality = 4.2,
            totalRecords = 30,
            consistencyScore = 85.0,
            bestSleepDay = "Lunes",
            worstSleepDay = "Viernes",
            totalSleepHours = 225.0, // 7.5h x 30 días
            sleepEfficiency = 90.0,
            lastUpdated = System.currentTimeMillis()
        )
        
        // Recomendaciones mock
        _recommendations.value = listOf(
            Recommendation(
                id = "mock_1",
                userId = "demo_user",
                title = "Mantén una rutina de sueño",
                description = "Intenta acostarte y levantarte a la misma hora todos los días",
                category = "Rutina",
                priority = 5,
                isRead = false,
                createdAt = System.currentTimeMillis()
            ),
            Recommendation(
                id = "mock_2",
                userId = "demo_user",
                title = "Evita pantallas antes de dormir",
                description = "La luz azul de las pantallas puede afectar tu sueño",
                category = "Hábitos",
                priority = 4,
                isRead = false,
                createdAt = System.currentTimeMillis()
            ),
            Recommendation(
                id = "mock_3",
                userId = "demo_user",
                title = "Optimiza tu ambiente",
                description = "Mantén tu habitación oscura, fresca y silenciosa",
                category = "Ambiente",
                priority = 3,
                isRead = false,
                createdAt = System.currentTimeMillis()
            )
        )
        
        Log.d("DashboardViewModel", "Datos mock cargados exitosamente")
    }
    
    /**
     * Cargar estadísticas de sueño
     */
    private suspend fun loadStatistics(userId: String, period: String) {
        try {
            Log.d("DashboardViewModel", "Cargando estadísticas para período: $period")
            val result = questionnaireRepository.calculateSleepStatistics(userId, period)
            result.fold(
                onSuccess = { stats ->
                    Log.d("DashboardViewModel", "Estadísticas cargadas: $stats")
                    _statistics.value = stats
                },
                onFailure = { error ->
                    Log.e("DashboardViewModel", "Error al cargar estadísticas: ${error.message}")
                    _errorMessage.value = "Error al cargar estadísticas: ${error.message}"
                }
            )
        } catch (e: Exception) {
            Log.e("DashboardViewModel", "Error inesperado: ${e.message}")
            _errorMessage.value = "Error inesperado: ${e.message}"
        }
    }
    
    /**
     * Cargar recomendaciones del usuario
     */
    private suspend fun loadRecommendations(userId: String) {
        try {
            val result = recommendationRepository.getUserRecommendations(userId)
            result.fold(
                onSuccess = { recs ->
                    _recommendations.value = recs
                },
                onFailure = { error ->
                    _errorMessage.value = "Error al cargar recomendaciones: ${error.message}"
                }
            )
        } catch (e: Exception) {
            _errorMessage.value = "Error inesperado: ${e.message}"
        }
    }
    
    
    /**
     * Cambiar período de visualización
     */
    fun changePeriod(userId: String, period: String) {
        _selectedPeriod.value = period
        if (MODO_PRESENTACION) {
            // En modo presentación, solo actualizar el período sin cargar datos
            Log.d("DashboardViewModel", "MODO PRESENTACIÓN: Cambiando período a $period")
        } else {
            loadDashboardData(userId, period)
        }
    }
    
    /**
     * Refrescar datos del dashboard
     */
    fun refreshDashboard(userId: String) {
        if (MODO_PRESENTACION) {
            // En modo presentación, no hacer nada
            Log.d("DashboardViewModel", "MODO PRESENTACIÓN: Refresh deshabilitado")
        } else {
            loadDashboardData(userId, _selectedPeriod.value)
        }
    }
    
    /**
     * Marcar recomendación como leída
     */
    fun markRecommendationAsRead(userId: String, recommendationId: String) {
        if (MODO_PRESENTACION) {
            // En modo presentación, actualizar localmente sin guardar en Firestore
            Log.d("DashboardViewModel", "MODO PRESENTACIÓN: Marcando recomendación como leída localmente")
            val updatedRecs = _recommendations.value.map { rec ->
                if (rec.id == recommendationId) {
                    rec.copy(isRead = true)
                } else {
                    rec
                }
            }
            _recommendations.value = updatedRecs
            return
        }
        
        viewModelScope.launch {
            try {
                val result = recommendationRepository.markRecommendationAsRead(userId, recommendationId)
                result.fold(
                    onSuccess = {
                        // Recargar recomendaciones
                        loadRecommendations(userId)
                    },
                    onFailure = { error ->
                        _errorMessage.value = "Error al marcar recomendación: ${error.message}"
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = "Error inesperado: ${e.message}"
            }
        }
    }
    
    /**
     * Eliminar recomendación
     */
    fun deleteRecommendation(userId: String, recommendationId: String) {
        if (MODO_PRESENTACION) {
            // En modo presentación, eliminar localmente sin tocar Firestore
            Log.d("DashboardViewModel", "MODO PRESENTACIÓN: Eliminando recomendación localmente")
            val updatedRecs = _recommendations.value.filter { it.id != recommendationId }
            _recommendations.value = updatedRecs
            return
        }
        
        viewModelScope.launch {
            try {
                val result = recommendationRepository.deleteRecommendation(userId, recommendationId)
                result.fold(
                    onSuccess = {
                        // Recargar recomendaciones
                        loadRecommendations(userId)
                    },
                    onFailure = { error ->
                        _errorMessage.value = "Error al eliminar recomendación: ${error.message}"
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = "Error inesperado: ${e.message}"
            }
        }
    }
    
    /**
     * Exportar datos del usuario
     */
    fun exportUserData(userId: String) {
        if (MODO_PRESENTACION) {
            // En modo presentación, simular exportación
            Log.d("DashboardViewModel", "MODO PRESENTACIÓN: Exportación simulada")
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = questionnaireRepository.exportDataForAnalysis(userId)
                result.fold(
                    onSuccess = { jsonData ->
                        // Aquí podrías implementar la descarga del archivo
                        println("Datos exportados: $jsonData")
                        _errorMessage.value = null
                    },
                    onFailure = { error ->
                        _errorMessage.value = "Error al exportar datos: ${error.message}"
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = "Error inesperado: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Obtener recomendaciones no leídas
     */
    fun getUnreadRecommendations(): List<Recommendation> {
        return _recommendations.value.filter { !it.isRead }
    }
    
    /**
     * Obtener recomendaciones por prioridad
     */
    fun getRecommendationsByPriority(): List<Recommendation> {
        return _recommendations.value.sortedByDescending { it.priority }
    }
    
    /**
     * Configurar notificaciones para el usuario
     */
    private suspend fun setupNotifications(userId: String, context: android.content.Context) {
        try {
            notificationScheduler = NotificationScheduler(context)
            
            // Obtener cuestionario para conocer la hora de dormir
            val questionnaireResult = questionnaireRepository.getQuestionnaire(userId)
            questionnaireResult.fold(
                onSuccess = { questionnaire ->
                    questionnaire?.let { q ->
                        if (q.bedtime.isNotBlank()) {
                            notificationScheduler?.scheduleAllNotifications(userId, q.bedtime)
                        }
                    }
                },
                onFailure = { /* Error silencioso */ }
            )
        } catch (e: Exception) {
            // Error silencioso para notificaciones
        }
    }
    
    /**
     * Limpiar mensaje de error
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Obtener texto descriptivo para el período seleccionado
     */
    fun getPeriodDescription(): String {
        return when (_selectedPeriod.value) {
            "week" -> "Última semana"
            "month" -> "Último mes"
            "year" -> "Último año"
            else -> "Período seleccionado"
        }
    }
    
    /**
     * Obtener color para la calidad del sueño
     */
    fun getSleepQualityColor(quality: Double): String {
        return when {
            quality >= 4.0 -> "#4CAF50" // Verde
            quality >= 3.0 -> "#FF9800" // Naranja
            else -> "#F44336" // Rojo
        }
    }
    
    /**
     * Obtener emoji para la calidad del sueño
     */
    fun getSleepQualityEmoji(quality: Double): String {
        return when {
            quality >= 4.0 -> "😴"
            quality >= 3.0 -> "😐"
            else -> "😵"
        }
    }
}

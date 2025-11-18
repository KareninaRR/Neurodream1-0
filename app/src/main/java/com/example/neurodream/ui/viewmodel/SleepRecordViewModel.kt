package com.example.neurodream.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.neurodream.data.model.SleepRecord
import com.example.neurodream.data.model.SleepStatistics
import com.example.neurodream.data.repository.QuestionnaireRepository
import com.example.neurodream.data.repository.RecommendationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * ViewModel para manejar registros de sueño y estadísticas
 */
class SleepRecordViewModel : ViewModel() {
    private val questionnaireRepository = QuestionnaireRepository()
    private val recommendationRepository = RecommendationRepository()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _currentRecord = MutableStateFlow(SleepRecord())
    val currentRecord: StateFlow<SleepRecord> = _currentRecord.asStateFlow()
    
    private val _recentRecords = MutableStateFlow<List<SleepRecord>>(emptyList())
    val recentRecords: StateFlow<List<SleepRecord>> = _recentRecords.asStateFlow()
    
    private val _statistics = MutableStateFlow<SleepStatistics?>(null)
    val statistics: StateFlow<SleepStatistics?> = _statistics.asStateFlow()
    
    private val _recordSaved = MutableStateFlow(false)
    val recordSaved: StateFlow<Boolean> = _recordSaved.asStateFlow()
    
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    /**
     * Cargar registros recientes del usuario
     */
    fun loadRecentRecords(userId: String, days: Int = 7) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = questionnaireRepository.getRecentSleepRecords(userId, days)
                result.fold(
                    onSuccess = { records ->
                        _recentRecords.value = records
                        _errorMessage.value = null
                    },
                    onFailure = { error ->
                        _errorMessage.value = "Error al cargar registros: ${error.message}"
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
     * Cargar estadísticas del usuario
     */
    fun loadStatistics(userId: String, period: String = "week") {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = questionnaireRepository.calculateSleepStatistics(userId, period)
                result.fold(
                    onSuccess = { stats ->
                        _statistics.value = stats
                        _errorMessage.value = null
                    },
                    onFailure = { error ->
                        _errorMessage.value = "Error al calcular estadísticas: ${error.message}"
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
     * Actualizar datos del registro actual
     */
    fun updateBedtime(bedtime: String) {
        _currentRecord.value = _currentRecord.value.copy(actualBedtime = bedtime)
    }
    
    fun updateWakeTime(wakeTime: String) {
        _currentRecord.value = _currentRecord.value.copy(actualWakeTime = wakeTime)
    }
    
    fun updateSleepQuality(quality: Int) {
        _currentRecord.value = _currentRecord.value.copy(sleepQuality = quality)
    }
    
    fun updatePhysicalActivity(
        hasActivity: Boolean,
        activityType: String = "",
        duration: Int = 0
    ) {
        _currentRecord.value = _currentRecord.value.copy(
            physicalActivity = hasActivity,
            physicalActivityType = activityType,
            physicalActivityDuration = duration
        )
    }
    
    fun updateCaffeineConsumption(
        hasCaffeine: Boolean,
        amount: Int = 0
    ) {
        _currentRecord.value = _currentRecord.value.copy(
            caffeineConsumption = hasCaffeine,
            caffeineAmount = amount
        )
    }
    
    fun updateNotes(notes: String) {
        _currentRecord.value = _currentRecord.value.copy(notes = notes)
    }
    
    /**
     * Guardar registro de sueño
     */
    fun saveSleepRecord(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val recordWithDate = _currentRecord.value.copy(
                    date = dateFormat.format(Date())
                )
                
                val result = questionnaireRepository.saveSleepRecord(userId, recordWithDate)
                result.fold(
                    onSuccess = {
                        _recordSaved.value = true
                        _errorMessage.value = null
                        // Recargar registros recientes
                        loadRecentRecords(userId)
                        // Generar recomendaciones basadas en el nuevo registro
                        generateRecommendations(userId)
                    },
                    onFailure = { error ->
                        _errorMessage.value = "Error al guardar registro: ${error.message}"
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
     * Cargar registro existente para edición
     */
    fun loadRecordForDate(userId: String, date: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = questionnaireRepository.getSleepRecord(userId, date)
                result.fold(
                    onSuccess = { record ->
                        _currentRecord.value = record ?: SleepRecord()
                        _errorMessage.value = null
                    },
                    onFailure = { error ->
                        _errorMessage.value = "Error al cargar registro: ${error.message}"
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
     * Generar recomendaciones basadas en los registros
     */
    private fun generateRecommendations(userId: String) {
        viewModelScope.launch {
            try {
                val records = _recentRecords.value
                if (records.isNotEmpty()) {
                    recommendationRepository.generateRecommendations(userId, records)
                }
            } catch (e: Exception) {
                // Error silencioso para recomendaciones
                println("Error generando recomendaciones: ${e.message}")
            }
        }
    }
    
    /**
     * Exportar datos para análisis
     */
    fun exportData(userId: String) {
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
     * Validar si el registro actual está completo
     */
    fun isRecordValid(): Boolean {
        val record = _currentRecord.value
        return record.actualBedtime.isNotBlank() &&
               record.actualWakeTime.isNotBlank() &&
               record.sleepQuality > 0
    }
    
    /**
     * Calcular duración del sueño
     */
    fun calculateSleepDuration(): Double {
        val record = _currentRecord.value
        if (record.actualBedtime.isBlank() || record.actualWakeTime.isBlank()) {
            return 0.0
        }
        
        val bedtime = parseTime(record.actualBedtime)
        val wakeTime = parseTime(record.actualWakeTime)
        
        return if (wakeTime > bedtime) {
            (wakeTime - bedtime) / 60.0
        } else {
            ((24 * 60) - bedtime + wakeTime) / 60.0
        }
    }
    
    /**
     * Reiniciar registro actual
     */
    fun resetCurrentRecord() {
        _currentRecord.value = SleepRecord()
        _recordSaved.value = false
        _errorMessage.value = null
    }
    
    /**
     * Limpiar mensaje de error
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    private fun parseTime(timeString: String): Int {
        val parts = timeString.split(":")
        return if (parts.size == 2) {
            parts[0].toInt() * 60 + parts[1].toInt()
        } else 0
    }
}


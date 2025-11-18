package com.example.neurodream.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.neurodream.data.model.Questionnaire
import com.example.neurodream.data.repository.QuestionnaireRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para manejar el cuestionario inicial
 */
class QuestionnaireViewModel : ViewModel() {
    private val questionnaireRepository = QuestionnaireRepository()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _questionnaireSaved = MutableStateFlow(false)
    val questionnaireSaved: StateFlow<Boolean> = _questionnaireSaved.asStateFlow()
    
    // Estado del cuestionario actual
    private val _currentQuestionnaire = MutableStateFlow(Questionnaire())
    val currentQuestionnaire: StateFlow<Questionnaire> = _currentQuestionnaire.asStateFlow()
    
    // Estado de los bloques del cuestionario
    private val _currentBlock = MutableStateFlow(0)
    val currentBlock: StateFlow<Int> = _currentBlock.asStateFlow()
    
    private val _totalBlocks = MutableStateFlow(5) // 5 bloques del cuestionario
    val totalBlocks: StateFlow<Int> = _totalBlocks.asStateFlow()
    
    /**
     * Verificar si el usuario ya completó el cuestionario
     */
    fun checkQuestionnaireStatus(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = questionnaireRepository.hasCompletedQuestionnaire(userId)
                result.fold(
                    onSuccess = { completed ->
                        _questionnaireSaved.value = completed
                    },
                    onFailure = { error ->
                        _errorMessage.value = "Error al verificar cuestionario: ${error.message}"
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
     * Actualizar datos contextuales (Bloque 1)
     */
    fun updateContextualData(
        age: Int,
        career: String,
        subjectsPerWeek: Int,
        worksWhileStudying: Boolean
    ) {
        _currentQuestionnaire.value = _currentQuestionnaire.value.copy(
            age = age,
            career = career,
            subjectsPerWeek = subjectsPerWeek,
            worksWhileStudying = worksWhileStudying
        )
    }
    
    /**
     * Actualizar hábitos de sueño (Bloque 2)
     */
    fun updateSleepHabits(
        averageSleepHours: Double,
        bedtime: String,
        wakeTime: String
    ) {
        _currentQuestionnaire.value = _currentQuestionnaire.value.copy(
            averageSleepHours = averageSleepHours,
            bedtime = bedtime,
            wakeTime = wakeTime
        )
    }
    
    /**
     * Actualizar actividad física (Bloque 3)
     */
    fun updatePhysicalActivity(
        practicesSports: Boolean,
        sportType: String,
        sportHoursPerWeek: Double
    ) {
        _currentQuestionnaire.value = _currentQuestionnaire.value.copy(
            practicesSports = practicesSports,
            sportType = sportType,
            sportHoursPerWeek = sportHoursPerWeek
        )
    }
    
    /**
     * Actualizar calidad percibida (Bloque 4)
     */
    fun updateSleepQuality(
        sleepQuality: Int,
        nightAwakenings: Int
    ) {
        _currentQuestionnaire.value = _currentQuestionnaire.value.copy(
            sleepQuality = sleepQuality,
            nightAwakenings = nightAwakenings
        )
    }
    
    /**
     * Actualizar estilo de vida (Bloque 5)
     */
    fun updateLifestyle(
        screenTimeBeforeBed: Int,
        caffeineBeforeBed: Boolean,
        activitiesBeforeBed: List<String>
    ) {
        _currentQuestionnaire.value = _currentQuestionnaire.value.copy(
            screenTimeBeforeBed = screenTimeBeforeBed,
            caffeineBeforeBed = caffeineBeforeBed,
            activitiesBeforeBed = activitiesBeforeBed
        )
    }
    
    /**
     * Navegar al siguiente bloque
     */
    fun nextBlock() {
        if (_currentBlock.value < _totalBlocks.value - 1) {
            _currentBlock.value++
        }
    }
    
    /**
     * Navegar al bloque anterior
     */
    fun previousBlock() {
        if (_currentBlock.value > 0) {
            _currentBlock.value--
        }
    }
    
    /**
     * Guardar cuestionario completo
     */
    fun saveQuestionnaire(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = questionnaireRepository.saveQuestionnaire(userId, _currentQuestionnaire.value)
                result.fold(
                    onSuccess = {
                        _questionnaireSaved.value = true
                        _errorMessage.value = null
                    },
                    onFailure = { error ->
                        _errorMessage.value = "Error al guardar cuestionario: ${error.message}"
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
     * Limpiar mensaje de error
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Reiniciar cuestionario
     */
    fun resetQuestionnaire() {
        _currentQuestionnaire.value = Questionnaire()
        _currentBlock.value = 0
        _questionnaireSaved.value = false
        _errorMessage.value = null
    }
    
    /**
     * Validar si el bloque actual está completo
     */
    fun isCurrentBlockValid(): Boolean {
        return when (_currentBlock.value) {
            0 -> { // Datos contextuales
                _currentQuestionnaire.value.age > 0 &&
                _currentQuestionnaire.value.career.isNotBlank() &&
                _currentQuestionnaire.value.subjectsPerWeek > 0
            }
            1 -> { // Hábitos de sueño
                _currentQuestionnaire.value.averageSleepHours > 0 &&
                _currentQuestionnaire.value.bedtime.isNotBlank() &&
                _currentQuestionnaire.value.wakeTime.isNotBlank()
            }
            2 -> { // Actividad física
                true // Este bloque es opcional
            }
            3 -> { // Calidad percibida
                _currentQuestionnaire.value.sleepQuality > 0
            }
            4 -> { // Estilo de vida
                _currentQuestionnaire.value.activitiesBeforeBed.isNotEmpty()
            }
            else -> false
        }
    }
}


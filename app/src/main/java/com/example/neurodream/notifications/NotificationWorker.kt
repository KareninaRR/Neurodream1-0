package com.example.neurodream.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.neurodream.data.repository.QuestionnaireRepository
import com.example.neurodream.data.repository.RecommendationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Worker para programar notificaciones automáticas
 */
class NotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    private val questionnaireRepository = QuestionnaireRepository()
    private val recommendationRepository = RecommendationRepository()
    private val notificationService = NotificationService(context)
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val userId = inputData.getString("userId")
            val notificationType = inputData.getString("notificationType")
            
            if (userId == null || notificationType == null) {
                return@withContext Result.failure()
            }
            
            when (notificationType) {
                "bedtime_reminder" -> {
                    handleBedtimeReminder(userId)
                }
                "sleep_quality_check" -> {
                    handleSleepQualityCheck(userId)
                }
                "recommendation_check" -> {
                    handleRecommendationCheck(userId)
                }
            }
            
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
    
    private suspend fun handleBedtimeReminder(userId: String) {
        // Obtener cuestionario del usuario para conocer su hora de dormir
        val questionnaireResult = questionnaireRepository.getQuestionnaire(userId)
        questionnaireResult.fold(
            onSuccess = { questionnaire ->
                questionnaire?.let { q ->
                    if (q.bedtime.isNotBlank()) {
                        notificationService.showBedtimeReminder(q.bedtime)
                    }
                }
            },
            onFailure = { /* Error silencioso */ }
        )
    }
    
    private suspend fun handleSleepQualityCheck(userId: String) {
        // Obtener registros recientes para verificar calidad del sueño
        val recordsResult = questionnaireRepository.getRecentSleepRecords(userId, 7)
        recordsResult.fold(
            onSuccess = { records ->
                if (records.size >= 3) {
                    val lowQualityDays = records.take(3).count { it.sleepQuality <= 2 }
                    if (lowQualityDays >= 3) {
                        notificationService.showSleepQualityAlert(lowQualityDays)
                    }
                }
            },
            onFailure = { /* Error silencioso */ }
        )
    }
    
    private suspend fun handleRecommendationCheck(userId: String) {
        // Verificar si hay nuevas recomendaciones
        val recommendationsResult = recommendationRepository.getUserRecommendations(userId)
        recommendationsResult.fold(
            onSuccess = { recommendations ->
                val unreadRecommendations = recommendations.filter { !it.isRead }
                if (unreadRecommendations.isNotEmpty()) {
                    val latestRecommendation = unreadRecommendations.first()
                    notificationService.showNewRecommendation(
                        latestRecommendation.title,
                        latestRecommendation.description
                    )
                }
            },
            onFailure = { /* Error silencioso */ }
        )
    }
}

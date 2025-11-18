package com.example.neurodream.notifications

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

/**
 * Programador de notificaciones automáticas
 */
class NotificationScheduler(private val context: Context) {
    
    private val workManager = WorkManager.getInstance(context)
    
    /**
     * Programar recordatorio de hora de dormir
     */
    fun scheduleBedtimeReminder(userId: String, bedtime: String) {
        // Cancelar recordatorios existentes
        workManager.cancelUniqueWork("bedtime_reminder_$userId")
        
        // Calcular tiempo hasta la hora de dormir
        val bedtimeHour = bedtime.split(":")[0].toIntOrNull() ?: 23
        val bedtimeMinute = bedtime.split(":")[1].toIntOrNull() ?: 0
        
        val now = System.currentTimeMillis()
        val bedtimeToday = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, bedtimeHour)
            set(java.util.Calendar.MINUTE, bedtimeMinute)
            set(java.util.Calendar.SECOND, 0)
        }
        
        val delay = if (bedtimeToday.timeInMillis > now) {
            bedtimeToday.timeInMillis - now
        } else {
            // Si ya pasó la hora de hoy, programar para mañana
            bedtimeToday.add(java.util.Calendar.DAY_OF_YEAR, 1)
            bedtimeToday.timeInMillis - now
        }
        
        val bedtimeReminderRequest = OneTimeWorkRequest.Builder(NotificationWorker::class.java)
            .setInputData(
                Data.Builder()
                    .putString("userId", userId)
                    .putString("notificationType", "bedtime_reminder")
                    .build()
            )
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        
        workManager.enqueueUniqueWork(
            "bedtime_reminder_$userId",
            ExistingWorkPolicy.REPLACE,
            bedtimeReminderRequest
        )
    }
    
    /**
     * Programar verificación diaria de calidad del sueño
     */
    fun scheduleSleepQualityCheck(userId: String) {
        // Cancelar verificaciones existentes
        workManager.cancelUniqueWork("sleep_quality_check_$userId")
        
        val sleepQualityCheckRequest = PeriodicWorkRequest.Builder(
            NotificationWorker::class.java,
            1, TimeUnit.DAYS
        )
            .setInputData(
                Data.Builder()
                    .putString("userId", userId)
                    .putString("notificationType", "sleep_quality_check")
                    .build()
            )
            .setInitialDelay(1, TimeUnit.HOURS) // Empezar en 1 hora
            .build()
        
        workManager.enqueueUniquePeriodicWork(
            "sleep_quality_check_$userId",
            ExistingPeriodicWorkPolicy.REPLACE,
            sleepQualityCheckRequest
        )
    }
    
    /**
     * Programar verificación de recomendaciones
     */
    fun scheduleRecommendationCheck(userId: String) {
        // Cancelar verificaciones existentes
        workManager.cancelUniqueWork("recommendation_check_$userId")
        
        val recommendationCheckRequest = PeriodicWorkRequest.Builder(
            NotificationWorker::class.java,
            1, TimeUnit.DAYS
        )
            .setInputData(
                Data.Builder()
                    .putString("userId", userId)
                    .putString("notificationType", "recommendation_check")
                    .build()
            )
            .setInitialDelay(2, TimeUnit.HOURS) // Empezar en 2 horas
            .build()
        
        workManager.enqueueUniquePeriodicWork(
            "recommendation_check_$userId",
            ExistingPeriodicWorkPolicy.REPLACE,
            recommendationCheckRequest
        )
    }
    
    /**
     * Programar todas las notificaciones para un usuario
     */
    fun scheduleAllNotifications(userId: String, bedtime: String) {
        scheduleBedtimeReminder(userId, bedtime)
        scheduleSleepQualityCheck(userId)
        scheduleRecommendationCheck(userId)
    }
    
    /**
     * Cancelar todas las notificaciones de un usuario
     */
    fun cancelAllNotifications(userId: String) {
        workManager.cancelUniqueWork("bedtime_reminder_$userId")
        workManager.cancelUniqueWork("sleep_quality_check_$userId")
        workManager.cancelUniqueWork("recommendation_check_$userId")
    }
    
    /**
     * Cancelar todas las notificaciones
     */
    fun cancelAllNotifications() {
        workManager.cancelAllWork()
    }
}
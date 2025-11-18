package com.example.neurodream.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.neurodream.MainActivity
import com.example.neurodream.R

/**
 * Servicio para manejar notificaciones locales
 */
class NotificationService(private val context: Context) {
    
    companion object {
        const val CHANNEL_ID = "neurodream_notifications"
        const val CHANNEL_NAME = "Neurodream Notificaciones"
        const val CHANNEL_DESCRIPTION = "Notificaciones para recordatorios de sueño y recomendaciones"
        
        const val BEDTIME_REMINDER_ID = 1001
        const val SLEEP_QUALITY_ALERT_ID = 1002
        const val RECOMMENDATION_ID = 1003
    }
    
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    init {
        createNotificationChannel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }
            
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    /**
     * Mostrar notificación de recordatorio de hora de dormir
     */
    fun showBedtimeReminder(bedtime: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            BEDTIME_REMINDER_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("🌙 Hora de dormir")
            .setContentText("Es hora de prepararte para dormir. Tu horario habitual es a las $bedtime")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(BEDTIME_REMINDER_ID, notification)
    }
    
    /**
     * Mostrar alerta de calidad de sueño baja
     */
    fun showSleepQualityAlert(days: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            SLEEP_QUALITY_ALERT_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("⚠️ Calidad de sueño baja")
            .setContentText("Tu calidad de sueño ha sido baja durante $days días seguidos. Revisa tus hábitos.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(SLEEP_QUALITY_ALERT_ID, notification)
    }
    
    /**
     * Mostrar nueva recomendación
     */
    fun showNewRecommendation(title: String, description: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            RECOMMENDATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("💡 Nueva recomendación")
            .setContentText(title)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("$title\n\n$description"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(RECOMMENDATION_ID, notification)
    }
    
    /**
     * Cancelar todas las notificaciones
     */
    fun cancelAllNotifications() {
        notificationManager.cancelAll()
    }
    
    /**
     * Cancelar notificación específica
     */
    fun cancelNotification(notificationId: Int) {
        notificationManager.cancel(notificationId)
    }
}










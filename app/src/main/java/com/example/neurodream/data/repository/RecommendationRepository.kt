package com.example.neurodream.data.repository

import com.example.neurodream.data.model.Recommendation
import com.example.neurodream.data.model.SleepRecord
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.*

/**
 * Repositorio para manejar recomendaciones personalizadas
 */
class RecommendationRepository {
    private val firestore = FirebaseFirestore.getInstance()
    
    /**
     * Generar recomendaciones basadas en los registros de sueño
     */
    suspend fun generateRecommendations(userId: String, records: List<SleepRecord>): Result<Unit> {
        return try {
            val recommendations = mutableListOf<Recommendation>()
            
            if (records.isNotEmpty()) {
                val avgSleepHours = records.map { it.calculateSleepDuration() }.average()
                val avgQuality = records.map { it.sleepQuality.toDouble() }.average()
                val avgBedtime = calculateAverageBedtime(records)
                val caffeineRecords = records.count { it.caffeineConsumption }
                val exerciseRecords = records.count { it.physicalActivity }
                
                // Recomendación sobre horas de sueño
                if (avgSleepHours < 6.0) {
                    recommendations.add(
                        Recommendation(
                            id = UUID.randomUUID().toString(),
                            userId = userId,
                            title = "Dormir más horas",
                            description = "Tu promedio de sueño es de ${String.format("%.1f", avgSleepHours)} horas. Intenta dormir al menos 7-8 horas por noche.",
                            category = "sleep_schedule",
                            priority = 3
                        )
                    )
                } else if (avgSleepHours > 9.0) {
                    recommendations.add(
                        Recommendation(
                            id = UUID.randomUUID().toString(),
                            userId = userId,
                            title = "Optimizar horas de sueño",
                            description = "Duermes ${String.format("%.1f", avgSleepHours)} horas en promedio. Considera si necesitas tantas horas.",
                            category = "sleep_schedule",
                            priority = 2
                        )
                    )
                }
                
                // Recomendación sobre calidad del sueño
                if (avgQuality < 3.0) {
                    recommendations.add(
                        Recommendation(
                            id = UUID.randomUUID().toString(),
                            userId = userId,
                            title = "Mejorar calidad del sueño",
                            description = "Tu calidad de sueño es baja. Considera mejorar tu rutina nocturna y ambiente de sueño.",
                            category = "sleep_quality",
                            priority = 3
                        )
                    )
                }
                
                // Recomendación sobre cafeína
                val caffeinePercentage = (caffeineRecords.toDouble() / records.size) * 100
                if (caffeinePercentage > 70) {
                    recommendations.add(
                        Recommendation(
                            id = UUID.randomUUID().toString(),
                            userId = userId,
                            title = "Reducir consumo de cafeína",
                            description = "Consumes cafeína el ${caffeinePercentage.toInt()}% de los días. Considera reducir su consumo, especialmente por la tarde.",
                            category = "caffeine",
                            priority = 2
                        )
                    )
                }
                
                // Recomendación sobre ejercicio
                val exercisePercentage = (exerciseRecords.toDouble() / records.size) * 100
                if (exercisePercentage < 30) {
                    recommendations.add(
                        Recommendation(
                            id = UUID.randomUUID().toString(),
                            userId = userId,
                            title = "Aumentar actividad física",
                            description = "Solo haces ejercicio el ${exercisePercentage.toInt()}% de los días. El ejercicio regular mejora la calidad del sueño.",
                            category = "exercise",
                            priority = 2
                        )
                    )
                }
                
                // Recomendación sobre horarios
                if (avgBedtime > 24 * 60) { // Después de medianoche
                    recommendations.add(
                        Recommendation(
                            id = UUID.randomUUID().toString(),
                            userId = userId,
                            title = "Acostarse más temprano",
                            description = "Tu hora promedio de dormir es tarde. Intenta acostarte antes de medianoche para un mejor descanso.",
                            category = "sleep_schedule",
                            priority = 2
                        )
                    )
                }
            }
            
            // Guardar recomendaciones
            for (recommendation in recommendations) {
                firestore.collection("users")
                    .document(userId)
                    .collection("recommendations")
                    .document(recommendation.id)
                    .set(recommendation)
                    .await()
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Obtener recomendaciones del usuario
     */
    suspend fun getUserRecommendations(userId: String): Result<List<Recommendation>> {
        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("recommendations")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val recommendations = snapshot.documents.mapNotNull { document ->
                document.toObject(Recommendation::class.java)
            }
            
            Result.success(recommendations)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Marcar recomendación como leída
     */
    suspend fun markRecommendationAsRead(userId: String, recommendationId: String): Result<Unit> {
        return try {
            firestore.collection("users")
                .document(userId)
                .collection("recommendations")
                .document(recommendationId)
                .update("isRead", true)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Eliminar recomendación
     */
    suspend fun deleteRecommendation(userId: String, recommendationId: String): Result<Unit> {
        return try {
            firestore.collection("users")
                .document(userId)
                .collection("recommendations")
                .document(recommendationId)
                .delete()
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Marcar recomendación como completada
     */
    suspend fun markRecommendationAsCompleted(userId: String, recommendationId: String): Result<Unit> {
        return try {
        firestore.collection("users")
                .document(userId)
            .collection("recommendations")
                .document(recommendationId)
                .update(
                    "isCompleted", true,
                    "completedAt", System.currentTimeMillis()
                )
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun calculateAverageBedtime(records: List<SleepRecord>): Int {
        if (records.isEmpty()) return 0
        
        val bedtimes = records.mapNotNull { record ->
            record.parseTime(record.actualBedtime)
        }
        
        return if (bedtimes.isNotEmpty()) {
            bedtimes.sum() / bedtimes.size
        } else 0
    }
    
}
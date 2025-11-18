package com.example.neurodream.data.repository

import com.example.neurodream.data.model.Questionnaire
import com.example.neurodream.data.model.SleepRecord
import com.example.neurodream.data.model.SleepStatistics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

/**
 * Repositorio para manejar operaciones relacionadas con cuestionarios y registros de sueño
 */
class QuestionnaireRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    /**
     * Guardar cuestionario inicial del usuario
     */
    suspend fun saveQuestionnaire(userId: String, questionnaire: Questionnaire): Result<Unit> {
        return try {
            val questionnaireWithId = questionnaire.copy(
                id = UUID.randomUUID().toString(),
                userId = userId
            )
            
            firestore.collection("users")
                .document(userId)
                .collection("questionnaire")
                .document("initial")
                .set(questionnaireWithId)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Verificar si el usuario ya completó el cuestionario inicial
     */
    suspend fun hasCompletedQuestionnaire(userId: String): Result<Boolean> {
        return try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("questionnaire")
                .document("initial")
                .get()
                .await()
            
            Result.success(document.exists())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Obtener cuestionario del usuario
     */
    suspend fun getQuestionnaire(userId: String): Result<Questionnaire?> {
        return try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("questionnaire")
                .document("initial")
                .get()
                .await()
            
            if (document.exists()) {
                val questionnaire = document.toObject(Questionnaire::class.java)
                Result.success(questionnaire)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Guardar registro diario de sueño
     */
    suspend fun saveSleepRecord(userId: String, sleepRecord: SleepRecord): Result<Unit> {
        return try {
            val recordWithId = sleepRecord.copy(
                id = UUID.randomUUID().toString(),
                userId = userId,
                date = dateFormat.format(Date()),
                recordedAt = System.currentTimeMillis()
            )
            
            // Usar el ID único como documento, no la fecha
            firestore.collection("users")
                .document(userId)
                .collection("registros")
                .document(recordWithId.id)
                .set(recordWithId)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Obtener registro de sueño por fecha
     */
    suspend fun getSleepRecord(userId: String, date: String): Result<SleepRecord?> {
        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("registros")
                .whereEqualTo("date", date)
                .orderBy("recordedAt", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .await()
            
            if (!snapshot.isEmpty) {
                val record = snapshot.documents.first().toObject(SleepRecord::class.java)
                Result.success(record)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Obtener todos los registros de sueño del usuario
     */
    suspend fun getAllSleepRecords(userId: String): Result<List<SleepRecord>> {
        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("registros")
                .orderBy("recordedAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val records = snapshot.documents.mapNotNull { document ->
                document.toObject(SleepRecord::class.java)
            }
            
            Result.success(records)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Obtener registros de sueño de los últimos N días
     */
    suspend fun getRecentSleepRecords(userId: String, days: Int): Result<List<SleepRecord>> {
        return try {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -days)
            val startDate = calendar.timeInMillis
            
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("registros")
                .orderBy("recordedAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val records = snapshot.documents.mapNotNull { document ->
                document.toObject(SleepRecord::class.java)
            }
            
            // Filtrar por fecha en el cliente
            val filteredRecords = records
                .filter { record -> record.recordedAt >= startDate }
                .sortedByDescending { it.recordedAt }
            
            Result.success(filteredRecords)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Calcular estadísticas de sueño
     */
    suspend fun calculateSleepStatistics(userId: String, period: String): Result<SleepStatistics> {
        return try {
            val recordsResult = when (period) {
                "week" -> getRecentSleepRecords(userId, 7)
                "month" -> getRecentSleepRecords(userId, 30)
                "year" -> getRecentSleepRecords(userId, 365)
                else -> getRecentSleepRecords(userId, 7)
            }
            
            recordsResult.fold(
                onSuccess = { records ->
                    if (records.isEmpty()) {
                        Result.success(SleepStatistics(userId = userId, period = period))
                    } else {
                        val avgSleepHours = calculateAverageSleepHours(records)
                        val avgBedtime = calculateAverageBedtime(records)
                        val avgWakeTime = calculateAverageWakeTime(records)
                        val avgQuality = records.map { it.sleepQuality }.average()
                        val consistency = calculateConsistencyScore(records)
                        
                        val statistics = SleepStatistics(
                            userId = userId,
                            period = period,
                            averageSleepHours = avgSleepHours,
                            averageBedtime = avgBedtime,
                            averageWakeTime = avgWakeTime,
                            averageSleepQuality = avgQuality,
                            totalRecords = records.size,
                            consistencyScore = consistency
                        )
                        
                        Result.success(statistics)
                    }
                },
                onFailure = { Result.failure(it) }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Exportar datos en formato JSON para análisis
     */
    suspend fun exportDataForAnalysis(userId: String): Result<String> {
        return try {
            val questionnaireResult = getQuestionnaire(userId)
            val recordsResult = getAllSleepRecords(userId)
            
            val questionnaire = questionnaireResult.getOrNull()
            val records = recordsResult.getOrNull() ?: emptyList()
            
            val exportData = mapOf(
                "questionnaire" to questionnaire,
                "sleepRecords" to records,
                "exportDate" to System.currentTimeMillis(),
                "totalRecords" to records.size
            )
            
            // Convertir a JSON (simplificado)
            val json = buildString {
                appendLine("{")
                appendLine("  \"questionnaire\": ${questionnaire?.let { "present" } ?: "null"},")
                appendLine("  \"sleepRecords\": [")
                records.forEachIndexed { index, record ->
                    appendLine("    {")
                    appendLine("      \"date\": \"${record.date}\",")
                    appendLine("      \"bedtime\": \"${record.actualBedtime}\",")
                    appendLine("      \"wakeTime\": \"${record.actualWakeTime}\",")
                    appendLine("      \"quality\": ${record.sleepQuality},")
                    appendLine("      \"physicalActivity\": ${record.physicalActivity},")
                    appendLine("      \"caffeineConsumption\": ${record.caffeineConsumption}")
                    appendLine("    }${if (index < records.size - 1) "," else ""}")
                }
                appendLine("  ],")
                appendLine("  \"exportDate\": ${System.currentTimeMillis()},")
                appendLine("  \"totalRecords\": ${records.size}")
                appendLine("}")
            }
            
            Result.success(json)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Métodos auxiliares para cálculos
    private fun calculateAverageSleepHours(records: List<SleepRecord>): Double {
        if (records.isEmpty()) return 0.0
        
        val totalHours = records.sumOf { record ->
            val bedtime = parseTime(record.actualBedtime)
            val wakeTime = parseTime(record.actualWakeTime)
            calculateSleepDuration(bedtime, wakeTime)
        }
        
        return totalHours / records.size
    }
    
    private fun calculateAverageBedtime(records: List<SleepRecord>): String {
        if (records.isEmpty()) return "00:00"
        
        val bedtimes = records.map { parseTime(it.actualBedtime) }
        val avgMinutes = bedtimes.sum() / bedtimes.size
        return formatTime(avgMinutes)
    }
    
    private fun calculateAverageWakeTime(records: List<SleepRecord>): String {
        if (records.isEmpty()) return "00:00"
        
        val wakeTimes = records.map { parseTime(it.actualWakeTime) }
        val avgMinutes = wakeTimes.sum() / wakeTimes.size
        return formatTime(avgMinutes)
    }
    
    private fun calculateConsistencyScore(records: List<SleepRecord>): Double {
        if (records.size < 2) return 100.0
        
        val bedtimes = records.map { parseTime(it.actualBedtime) }
        val wakeTimes = records.map { parseTime(it.actualWakeTime) }
        
        val bedtimeVariance = calculateVariance(bedtimes)
        val wakeTimeVariance = calculateVariance(wakeTimes)
        
        // Score basado en consistencia (menor varianza = mayor score)
        val maxVariance = 120.0 // 2 horas de varianza máxima
        val bedtimeScore = maxOf(0.0, 100.0 - (bedtimeVariance / maxVariance) * 100.0)
        val wakeTimeScore = maxOf(0.0, 100.0 - (wakeTimeVariance / maxVariance) * 100.0)
        
        return (bedtimeScore + wakeTimeScore) / 2.0
    }
    
    private fun parseTime(timeString: String): Int {
        val parts = timeString.split(":")
        return if (parts.size == 2) {
            parts[0].toInt() * 60 + parts[1].toInt()
        } else 0
    }
    
    private fun formatTime(minutes: Int): String {
        val hours = minutes / 60
        val mins = minutes % 60
        return String.format("%02d:%02d", hours, mins)
    }
    
    private fun calculateSleepDuration(bedtimeMinutes: Int, wakeTimeMinutes: Int): Double {
        val duration = if (wakeTimeMinutes > bedtimeMinutes) {
            wakeTimeMinutes - bedtimeMinutes
        } else {
            (24 * 60) - bedtimeMinutes + wakeTimeMinutes
        }
        return duration / 60.0
    }
    
    private fun calculateVariance(values: List<Int>): Double {
        if (values.isEmpty()) return 0.0
        
        val mean = values.average()
        val variance = values.map { (it - mean) * (it - mean) }.average()
        return variance
    }
}

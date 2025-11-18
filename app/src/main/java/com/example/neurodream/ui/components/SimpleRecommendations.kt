package com.example.neurodream.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.ui.theme.*

/**
 * Componente para mostrar recomendaciones simples basadas en datos del usuario
 */
@Composable
fun SimpleRecommendations(
    averageSleepHours: Double,
    averageQuality: Double,
    totalRecords: Int,
    modifier: Modifier = Modifier
) {
    val recommendations = generateRecommendations(averageSleepHours, averageQuality, totalRecords)
    
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "💡 Recomendaciones para ti",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                
                if (recommendations.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AccentPurple.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${recommendations.size}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentPurple,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (recommendations.isEmpty()) {
                // Estado vacío
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎯",
                        fontSize = 48.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "¡Excelente trabajo!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentPurple,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Tus hábitos de sueño están en buen estado",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Lista de recomendaciones
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recommendations) { recommendation ->
                        RecommendationCard(recommendation = recommendation)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendationCard(
    recommendation: SimpleRecommendation
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when (recommendation.priority) {
                RecommendationPriority.HIGH -> Color(0xFFFF6B6B).copy(alpha = 0.1f)
                RecommendationPriority.MEDIUM -> Color(0xFFFFA726).copy(alpha = 0.1f)
                RecommendationPriority.LOW -> AccentPurple.copy(alpha = 0.1f)
            }
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono según prioridad
            Text(
                text = getPriorityIcon(recommendation.priority),
                fontSize = 24.sp
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Contenido
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = recommendation.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = recommendation.description,
                    fontSize = 14.sp,
                    color = TextSecondary,
                    lineHeight = 20.sp
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Badge de prioridad
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = when (recommendation.priority) {
                            RecommendationPriority.HIGH -> Color(0xFFFF6B6B)
                            RecommendationPriority.MEDIUM -> Color(0xFFFFA726)
                            RecommendationPriority.LOW -> AccentPurple
                        }
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = getPriorityText(recommendation.priority),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Genera recomendaciones basadas en los datos del usuario
 */
private fun generateRecommendations(
    averageSleepHours: Double,
    averageQuality: Double,
    totalRecords: Int
): List<SimpleRecommendation> {
    val recommendations = mutableListOf<SimpleRecommendation>()
    
    // Recomendaciones basadas en horas de sueño
    if (averageSleepHours < 6) {
        recommendations.add(
            SimpleRecommendation(
                title = "Necesitas dormir más",
                description = "Duermes menos de 6 horas en promedio. Intenta acostarte más temprano o despertar más tarde para alcanzar las 7-8 horas recomendadas.",
                priority = RecommendationPriority.HIGH
            )
        )
    } else if (averageSleepHours < 7) {
        recommendations.add(
            SimpleRecommendation(
                title = "Acércate al objetivo",
                description = "Estás cerca del objetivo de 7 horas. Intenta agregar 30 minutos más de sueño cada noche.",
                priority = RecommendationPriority.MEDIUM
            )
        )
    }
    
    // Recomendaciones basadas en calidad
    if (averageQuality < 3) {
        recommendations.add(
            SimpleRecommendation(
                title = "Mejora la calidad de tu sueño",
                description = "Tu calidad de sueño es baja. Evita pantallas 1 hora antes de dormir, mantén la habitación fresca y oscura.",
                priority = RecommendationPriority.HIGH
            )
        )
    } else if (averageQuality < 4) {
        recommendations.add(
            SimpleRecommendation(
                title = "Rutina pre-sueño",
                description = "Crea una rutina relajante antes de dormir: leer, meditar o escuchar música tranquila.",
                priority = RecommendationPriority.MEDIUM
            )
        )
    }
    
    // Recomendaciones basadas en consistencia
    if (totalRecords < 7) {
        recommendations.add(
            SimpleRecommendation(
                title = "Registra más días",
                description = "Para obtener recomendaciones más precisas, registra al menos una semana completa de sueño.",
                priority = RecommendationPriority.LOW
            )
        )
    }
    
    // Recomendaciones generales si todo está bien
    if (averageSleepHours >= 7 && averageQuality >= 4 && totalRecords >= 7) {
        recommendations.add(
            SimpleRecommendation(
                title = "¡Mantén tus buenos hábitos!",
                description = "Tus hábitos de sueño son excelentes. Continúa con tu rutina actual y considera ayudar a otros a mejorar su sueño.",
                priority = RecommendationPriority.LOW
            )
        )
    }
    
    return recommendations.sortedBy { it.priority.ordinal }
}

private fun getPriorityIcon(priority: RecommendationPriority): String {
    return when (priority) {
        RecommendationPriority.HIGH -> "🚨"
        RecommendationPriority.MEDIUM -> "⚠️"
        RecommendationPriority.LOW -> "💡"
    }
}

private fun getPriorityText(priority: RecommendationPriority): String {
    return when (priority) {
        RecommendationPriority.HIGH -> "Alta prioridad"
        RecommendationPriority.MEDIUM -> "Media prioridad"
        RecommendationPriority.LOW -> "Baja prioridad"
    }
}

/**
 * Data classes para recomendaciones
 */
data class SimpleRecommendation(
    val title: String,
    val description: String,
    val priority: RecommendationPriority
)

enum class RecommendationPriority {
    HIGH,
    MEDIUM,
    LOW
}


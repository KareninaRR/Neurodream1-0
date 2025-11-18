package com.example.neurodream.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.data.model.SleepStatistics
import com.example.neurodream.ui.theme.*

/**
 * Componente para mostrar el medidor de calidad de sueño
 */
@Composable
fun SleepQualityMeter(
    statistics: SleepStatistics
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "⭐ Medidor de Calidad",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            
            if (statistics.totalRecords > 0) {
                // Medidor visual
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Emoji de calidad
                    Text(
                        text = statistics.getSleepQualityEmoji(),
                        fontSize = 48.sp
                    )
                    
                    // Información de calidad
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = String.format("%.1f", statistics.averageSleepQuality),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextLight
                        )
                        
                        Text(
                            text = "de 5.0",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }
                    
                    // Evaluación
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = statistics.getSleepEvaluation(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextLight
                        )
                        
                        Text(
                            text = "Calidad promedio",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
                
                // Barra de progreso
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Muy mala",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                        
                        Text(
                            text = "Muy buena",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                    
                    LinearProgressIndicator(
                        progress = (statistics.averageSleepQuality / 5.0).toFloat(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = androidx.compose.ui.graphics.Color(
                            android.graphics.Color.parseColor(statistics.getSleepQualityColor())
                        ),
                        trackColor = BorderLight
                    )
                }
                
                // Recomendación
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = BackgroundDark.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "💡 ${statistics.getRecommendation()}",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                // Estado vacío
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "❓",
                        fontSize = 48.sp
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Sin datos suficientes",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                    
                    Text(
                        text = "Agrega más registros para ver tu calidad de sueño",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
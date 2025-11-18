package com.example.neurodream.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.data.model.SleepStatistics
import com.example.neurodream.ui.theme.*

/**
 * Componente para mostrar estadísticas de sueño
 */
@Composable
fun SleepStatisticsCard(
    statistics: SleepStatistics,
    onAddRecord: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📊 Estadísticas de Sueño",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                
                Button(
                    onClick = onAddRecord,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentPurple,
                        contentColor = TextLight
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "+ Agregar",
                        fontSize = 12.sp
                    )
                }
            }
            
            if (statistics.totalRecords > 0) {
                // Estadísticas principales
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Horas promedio
                    StatisticItem(
                        title = "Horas Promedio",
                        value = String.format("%.1f", statistics.averageSleepHours),
                        unit = "h",
                        color = AccentPurple,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Calidad promedio
                    StatisticItem(
                        title = "Calidad",
                        value = String.format("%.1f", statistics.averageSleepQuality),
                        unit = "/5",
                        color = Color(
                            android.graphics.Color.parseColor(statistics.getSleepQualityColor())
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Consistencia
                    StatisticItem(
                        title = "Consistencia",
                        value = String.format("%.0f", statistics.consistencyScore),
                        unit = "%",
                        color = Color(
                            android.graphics.Color.parseColor(
                                if (statistics.consistencyScore >= 70) "#4CAF50" else "#FF9800"
                            )
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // Información adicional
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Hora de dormir
                    InfoItem(
                        title = "Hora de Dormir",
                        value = statistics.averageBedtime,
                        icon = "🌙",
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Hora de despertar
                    InfoItem(
                        title = "Hora de Despertar",
                        value = statistics.averageWakeTime,
                        icon = "☀️",
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // Evaluación del sueño
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = BackgroundDark.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = statistics.getSleepQualityEmoji(),
                            fontSize = 32.sp
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = statistics.getSleepEvaluation(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextLight
                        )
                        
                        Text(
                            text = statistics.getRecommendation(),
                            fontSize = 12.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                
                // Total de registros
                Text(
                    text = "Total de registros: ${statistics.totalRecords}",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                // Estado vacío
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "😴",
                        fontSize = 48.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "No hay registros de sueño",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    
                    Text(
                        text = "Agrega tu primer registro para ver estadísticas",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun StatisticItem(
    title: String,
    value: String,
    unit: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            color = TextSecondary
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Row(
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            
            Text(
                text = unit,
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(start = 2.dp)
            )
        }
    }
}

@Composable
private fun InfoItem(
    title: String,
    value: String,
    icon: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = icon,
            fontSize = 20.sp
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = title,
            fontSize = 10.sp,
            color = TextSecondary
        )
        
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextLight
        )
    }
}
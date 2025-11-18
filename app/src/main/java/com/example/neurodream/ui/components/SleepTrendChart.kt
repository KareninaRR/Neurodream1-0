package com.example.neurodream.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
 * Componente simple para mostrar tendencias de sueño
 * (Versión simplificada sin librerías externas para MVP)
 */
@Composable
fun SleepTrendChart(
    sleepData: List<SleepDataPoint>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header
            Text(
                text = "📈 Tendencias de Sueño",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (sleepData.isEmpty()) {
                // Estado vacío
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "📊",
                        fontSize = 48.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No hay datos suficientes",
                        fontSize = 16.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Registra más días de sueño para ver tendencias",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Gráfico simple con barras
                SimpleBarChart(
                    data = sleepData,
                    modifier = Modifier.height(200.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Estadísticas rápidas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatisticItem(
                        label = "Promedio",
                        value = String.format("%.1f", sleepData.map { it.sleepHours }.average()),
                        unit = "h"
                    )
                    StatisticItem(
                        label = "Mejor día",
                        value = sleepData.maxByOrNull { it.sleepHours }?.sleepHours?.let { 
                            String.format("%.1f", it) 
                        } ?: "0",
                        unit = "h"
                    )
                    StatisticItem(
                        label = "Días registrados",
                        value = sleepData.size.toString(),
                        unit = ""
                    )
                }
            }
        }
    }
}

@Composable
private fun SimpleBarChart(
    data: List<SleepDataPoint>,
    modifier: Modifier = Modifier
) {
    val maxSleep = data.maxOfOrNull { it.sleepHours } ?: 8.0
    val minSleep = data.minOfOrNull { it.sleepHours } ?: 0.0
    
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Eje Y (horas)
        Text(
            text = "Horas de sueño",
            fontSize = 12.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Gráfico de barras
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            data.takeLast(7).forEach { dataPoint ->
                val barHeight = if (maxSleep > minSleep) {
                    ((dataPoint.sleepHours - minSleep) / (maxSleep - minSleep)) * 100
                } else {
                    50.0
                }
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    // Barra
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height((barHeight).dp)
                            .background(
                                color = if (dataPoint.sleepHours >= 7) AccentPurple else Color(0xFFFF6B6B),
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Valor
                    Text(
                        text = String.format("%.1f", dataPoint.sleepHours),
                        fontSize = 10.sp,
                        color = TextLight,
                        textAlign = TextAlign.Center
                    )
                    
                    // Fecha (solo día)
                    Text(
                        text = dataPoint.date.split("-").last(),
                        fontSize = 8.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        
        // Línea de referencia (7 horas)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(AccentPurple.copy(alpha = 0.5f))
        )
        Text(
            text = "Objetivo: 7 horas",
            fontSize = 10.sp,
            color = AccentPurple,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun StatisticItem(
    label: String,
    value: String,
    unit: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = AccentPurple
        )
        if (unit.isNotEmpty()) {
            Text(
                text = unit,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Data class para puntos de datos del sueño
 */
data class SleepDataPoint(
    val date: String,
    val sleepHours: Double,
    val quality: Int
)


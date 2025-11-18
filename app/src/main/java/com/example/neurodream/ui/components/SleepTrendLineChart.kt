package com.example.neurodream.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.ui.theme.*
import com.example.neurodream.data.model.SleepDataPoint

/**
 * Gráfico de líneas para tendencias de sueño
 */
@Composable
fun SleepTrendLineChart(
    modifier: Modifier = Modifier,
    dataPoints: List<SleepDataPoint>
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Tendencia de Sueño",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            
            // Simulación de gráfico de líneas con barras
            SleepTrendVisualization(
                dataPoints = dataPoints,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )
            
            // Leyenda
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LegendItem(
                    color = AccentPurple,
                    label = "Calidad de Sueño"
                )
                LegendItem(
                    color = TextSecondary,
                    label = "Duración"
                )
            }
        }
    }
}

@Composable
private fun SleepTrendVisualization(
    dataPoints: List<SleepDataPoint>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = BackgroundDark,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(16.dp)
    ) {
        // Simulación de líneas de tendencia
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            dataPoints.forEachIndexed { index, point ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    // Línea de calidad de sueño
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height((point.quality * 0.8f).dp)
                            .background(
                                color = AccentPurple,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                    
                    // Línea de duración
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height((point.duration * 0.6f).dp)
                            .background(
                                color = TextSecondary,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = point.label,
                        fontSize = 8.sp,
                        color = TextHint
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color = color, shape = RoundedCornerShape(2.dp))
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary
        )
    }
}


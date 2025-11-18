package com.example.neurodream.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import com.example.neurodream.data.model.SleepQualityData

/**
 * Gráfico circular para calidad de sueño
 */
@Composable
fun SleepQualityPieChart(
    modifier: Modifier = Modifier,
    qualityData: SleepQualityData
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
                text = "Calidad de Sueño",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gráfico circular simulado
                SleepQualityCircle(
                    quality = qualityData.overallQuality,
                    modifier = Modifier.size(120.dp)
                )
                
                // Información detallada
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QualityItem(
                        label = "Excelente",
                        percentage = qualityData.excellent,
                        color = SuccessGreen
                    )
                    QualityItem(
                        label = "Bueno",
                        percentage = qualityData.good,
                        color = AccentPurple
                    )
                    QualityItem(
                        label = "Regular",
                        percentage = qualityData.fair,
                        color = WarningOrange
                    )
                    QualityItem(
                        label = "Malo",
                        percentage = qualityData.poor,
                        color = ErrorRed
                    )
                }
            }
        }
    }
}

@Composable
private fun SleepQualityCircle(
    quality: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Círculo de fondo
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = BorderLight,
                    shape = CircleShape
                )
        )
        
        // Círculo de progreso
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = getQualityColor(quality),
                    shape = CircleShape
                )
        )
        
        // Texto central
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${(quality * 10).toInt()}",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "de 10",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun QualityItem(
    label: String,
    percentage: Float,
    color: Color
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
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "${percentage.toInt()}%",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = TextLight
        )
    }
}

private fun getQualityColor(quality: Float): Color {
    return when {
        quality >= 0.8f -> SuccessGreen
        quality >= 0.6f -> AccentPurple
        quality >= 0.4f -> WarningOrange
        else -> ErrorRed
    }
}


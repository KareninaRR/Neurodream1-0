package com.example.neurodream.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.ui.theme.*
import com.example.neurodream.data.model.Recommendation
import com.example.neurodream.ui.components.RecommendationCard

/**
 * Pantalla de recomendaciones de sueño
 */
@Composable
fun RecommendationsScreen(
    recommendations: List<Recommendation> = emptyList()
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(bottom = 80.dp) // Espacio para la barra de navegación inferior
        ) {
            // Header con onomatopeya
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "💤",
                    fontSize = 32.sp
                )
                Column {
                    Text(
                        text = "Recomendaciones",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    Text(
                        text = "Consejos personalizados para tu sueño",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (recommendations.isEmpty()) {
                    // Estado vacío
                    item {
                        EmptyRecommendationsState()
                    }
                } else {
                    // Lista de recomendaciones
                    items(recommendations.size) { index ->
                        RecommendationCard(
                            recommendation = recommendations[index],
                            onMarkAsRead = { /* TODO: Implementar */ },
                            onDelete = { /* TODO: Implementar */ }
                        )
                    }
                }
                
                // Recomendaciones de ejemplo
                item {
                    RecommendationExampleCard(
                        title = "💡 Mejora tu rutina de sueño",
                        description = "Intenta acostarte y levantarte a la misma hora todos los días",
                        priority = "Alta"
                    )
                }
                
                item {
                    RecommendationExampleCard(
                        title = "🌙 Crea un ambiente relajante",
                        description = "Mantén tu habitación fresca, oscura y silenciosa",
                        priority = "Media"
                    )
                }
                
                item {
                    RecommendationExampleCard(
                        title = "📱 Evita pantallas antes de dormir",
                        description = "No uses dispositivos electrónicos 1 hora antes de acostarte",
                        priority = "Alta"
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyRecommendationsState() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "💤",
                fontSize = 48.sp
            )
            Text(
                text = "No hay recomendaciones aún",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight
            )
            Text(
                text = "Registra algunos datos de sueño para recibir consejos personalizados",
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun RecommendationExampleCard(
    title: String,
    description: String,
    priority: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Box(
                    modifier = Modifier
                        .background(
                            color = when (priority) {
                                "Alta" -> ErrorRed
                                "Media" -> WarningOrange
                                else -> SuccessGreen
                            },
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = priority,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
            
            Text(
                text = description,
                fontSize = 14.sp,
                color = TextSecondary
            )
        }
    }
}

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.data.model.Recommendation
import com.example.neurodream.ui.theme.*

/**
 * Componente para mostrar una recomendación
 */
@Composable
fun RecommendationCard(
    recommendation: Recommendation,
    onMarkAsRead: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (recommendation.isRead) SurfaceCard else AccentPurple.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header con prioridad
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = recommendation.getCategoryEmoji(),
                        fontSize = 20.sp
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = recommendation.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                }
                
                // Badge de prioridad
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(
                            android.graphics.Color.parseColor(recommendation.getPriorityColor())
                        )
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = recommendation.getPriorityText(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            // Descripción
            Text(
                text = recommendation.description,
                fontSize = 14.sp,
                color = TextSecondary,
                lineHeight = 20.sp
            )
            
            // Footer con acciones
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Estado
                Text(
                    text = recommendation.getStatusText(),
                    fontSize = 12.sp,
                    color = Color(
                        android.graphics.Color.parseColor(
                            if (recommendation.isCompleted) "#4CAF50" 
                            else if (recommendation.isRead) "#FF9800" 
                            else "#2196F3"
                        )
                    )
                )
                
                // Botones de acción
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!recommendation.isRead) {
                        TextButton(
                            onClick = { onMarkAsRead(recommendation.id) }
                        ) {
                            Text(
                                text = "Marcar como leída",
                                fontSize = 12.sp,
                                color = AccentPurple
                            )
                        }
                    }
                    
                    IconButton(
                        onClick = { onDelete(recommendation.id) }
                    ) {
                        Text(
                            text = "🗑️",
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
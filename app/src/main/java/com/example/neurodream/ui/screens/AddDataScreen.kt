package com.example.neurodream.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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

/**
 * Pantalla para agregar datos de sueño
 */
@Composable
fun AddDataScreen(
    onNavigateToSleepRecord: () -> Unit,
    onNavigateToQuestionnaire: () -> Unit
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
            // Header
            Text(
                text = "Agregar Datos",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight,
                modifier = Modifier.padding(top = 16.dp, bottom = 32.dp)
            )
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Registro de sueño
                item {
                    AddDataCard(
                        title = "Registro de Sueño",
                        description = "Registra tu sueño de hoy",
                        icon = "😴",
                        onClick = onNavigateToSleepRecord
                    )
                }
                
                // Cuestionario
                item {
                    AddDataCard(
                        title = "Cuestionario",
                        description = "Completa el cuestionario de sueño",
                        icon = "📋",
                        onClick = onNavigateToQuestionnaire
                    )
                }
                
                // Análisis de sueño
                item {
                    AddDataCard(
                        title = "Análisis de Sueño",
                        description = "Analiza patrones de sueño",
                        icon = "📊",
                        onClick = { /* TODO: Implementar análisis */ }
                    )
                }
                
                // Notas personales
                item {
                    AddDataCard(
                        title = "Notas Personales",
                        description = "Agrega notas sobre tu sueño",
                        icon = "📝",
                        onClick = { /* TODO: Implementar notas */ }
                    )
                }
            }
        }
    }
}

@Composable
private fun AddDataCard(
    title: String,
    description: String,
    icon: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Icono
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        color = AccentPurple,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = icon,
                    fontSize = 24.sp
                )
            }
            
            // Contenido
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
            
            // Flecha
            Text(
                text = "→",
                fontSize = 20.sp,
                color = AccentPurple
            )
        }
    }
}

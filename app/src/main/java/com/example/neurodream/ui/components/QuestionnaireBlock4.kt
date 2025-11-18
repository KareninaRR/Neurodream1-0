package com.example.neurodream.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.ui.theme.*
import com.example.neurodream.ui.viewmodel.QuestionnaireViewModel

/**
 * Bloque 4: Calidad percibida del sueño
 */
@Composable
fun QuestionnaireBlock4(
    questionnaireViewModel: QuestionnaireViewModel,
    onValidationChange: (Boolean) -> Unit = {}
) {
    var sleepQuality by remember { mutableStateOf(0) }
    var nightAwakenings by remember { mutableStateOf("") }
    
    // Actualizar ViewModel cuando cambien los valores
    LaunchedEffect(sleepQuality, nightAwakenings) {
        questionnaireViewModel.updateSleepQuality(
            sleepQuality = sleepQuality,
            nightAwakenings = nightAwakenings.toIntOrNull() ?: 0
        )
    }
    
    // Validación local
    val isFormValid = sleepQuality > 0
    
    // Notificar cambios de validación
    LaunchedEffect(isFormValid) {
        onValidationChange(isFormValid)
    }
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "⭐ Calidad Percibida del Sueño",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextLight
        )
        
        Text(
            text = "Evalúa tu experiencia actual con el sueño",
            fontSize = 14.sp,
            color = TextSecondary
        )
        
        // Indicador de validación
        if (isFormValid) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AccentPurple.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "✓",
                        fontSize = 16.sp,
                        color = AccentPurple
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Formulario completo",
                        fontSize = 14.sp,
                        color = AccentPurple,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        
        // Calidad general del sueño
        Column {
            Text(
                text = "¿Cómo calificarías la calidad general de tu sueño?",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Escala de calidad del sueño
            val qualityOptions = listOf(
                "Muy mala" to 1,
                "Mala" to 2,
                "Regular" to 3,
                "Buena" to 4,
                "Muy buena" to 5
            )
            
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                qualityOptions.forEach { (label, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = sleepQuality == value,
                                onClick = { sleepQuality = value }
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = sleepQuality == value,
                            onClick = { sleepQuality = value },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = AccentPurple,
                                unselectedColor = BorderLight
                            )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = label,
                            color = TextLight,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
        
        // Número de despertares nocturnos
        Column {
            Text(
                text = "¿Cuántas veces te despiertas durante la noche?",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = nightAwakenings,
                onValueChange = { nightAwakenings = it },
                placeholder = {
                    Text(
                        text = "Ej: 2",
                        color = TextSecondary
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BackgroundDark,
                    unfocusedContainerColor = BackgroundDark,
                    focusedBorderColor = AccentPurple,
                    unfocusedBorderColor = BorderLight,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight,
                    cursorColor = AccentPurple
                ),
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            
            Text(
                text = "Incluye despertares por cualquier motivo (baño, ruido, etc.)",
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        
        // Información sobre calidad del sueño
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = AccentPurple.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = "💡 Factores que afectan la calidad del sueño",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentPurple
                )
                
                Text(
                    text = "• Estrés y ansiedad\n• Consumo de cafeína\n• Uso de dispositivos antes de dormir\n• Ambiente de la habitación\n• Rutina antes de dormir",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

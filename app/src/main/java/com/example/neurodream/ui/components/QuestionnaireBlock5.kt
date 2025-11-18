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
 * Bloque 5: Estilo de vida
 */
@Composable
fun QuestionnaireBlock5(
    questionnaireViewModel: QuestionnaireViewModel,
    onValidationChange: (Boolean) -> Unit = {}
) {
    var screenTimeBeforeBed by remember { mutableStateOf("") }
    var caffeineBeforeBed by remember { mutableStateOf(false) }
    var selectedActivities by remember { mutableStateOf(setOf<String>()) }
    
    val activities = listOf(
        "Estudio" to "study",
        "Redes sociales" to "social_media",
        "Leer" to "reading",
        "Ejercicio" to "exercise",
        "Series/Películas" to "entertainment"
    )
    
    // Actualizar ViewModel cuando cambien los valores
    LaunchedEffect(screenTimeBeforeBed, caffeineBeforeBed, selectedActivities) {
        questionnaireViewModel.updateLifestyle(
            screenTimeBeforeBed = screenTimeBeforeBed.toIntOrNull() ?: 0,
            caffeineBeforeBed = caffeineBeforeBed,
            activitiesBeforeBed = selectedActivities.toList()
        )
    }
    
    // Validación local
    val isFormValid = selectedActivities.isNotEmpty()
    
    // Notificar cambios de validación
    LaunchedEffect(isFormValid) {
        onValidationChange(isFormValid)
    }
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "🌙 Estilo de Vida",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextLight
        )
        
        Text(
            text = "Conoce tus hábitos antes de dormir para mejorar tu descanso",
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
        
        // Tiempo frente a pantallas
        Column {
            Text(
                text = "¿Cuántos minutos usas pantallas antes de dormir?",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = screenTimeBeforeBed,
                onValueChange = { screenTimeBeforeBed = it },
                placeholder = {
                    Text(
                        text = "Ej: 30",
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
                text = "Incluye teléfono, computadora, tablet, TV, etc.",
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        
        // Consumo de cafeína
        Column {
            Text(
                text = "¿Consumes cafeína antes de dormir?",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .selectable(
                            selected = caffeineBeforeBed,
                            onClick = { caffeineBeforeBed = true }
                        )
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = caffeineBeforeBed,
                        onClick = { caffeineBeforeBed = true },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = AccentPurple,
                            unselectedColor = BorderLight
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sí",
                        color = TextLight,
                        fontSize = 14.sp
                    )
                }
                
                Row(
                    modifier = Modifier
                        .selectable(
                            selected = !caffeineBeforeBed,
                            onClick = { caffeineBeforeBed = false }
                        )
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = !caffeineBeforeBed,
                        onClick = { caffeineBeforeBed = false },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = AccentPurple,
                            unselectedColor = BorderLight
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "No",
                        color = TextLight,
                        fontSize = 14.sp
                    )
                }
            }
        }
        
        // Actividades antes de dormir
        Column {
            Text(
                text = "¿Qué actividades realizas antes de dormir? (Puedes seleccionar varias)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activities.forEach { (label, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = selectedActivities.contains(value),
                                onClick = {
                                    selectedActivities = if (selectedActivities.contains(value)) {
                                        selectedActivities - value
                                    } else {
                                        selectedActivities + value
                                    }
                                }
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedActivities.contains(value),
                            onCheckedChange = { isChecked ->
                                selectedActivities = if (isChecked) {
                                    selectedActivities + value
                                } else {
                                    selectedActivities - value
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = AccentPurple,
                                uncheckedColor = BorderLight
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
        
        // Información final
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = AccentPurple.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = "🎯 Próximos pasos",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentPurple
                )
                
                Text(
                    text = "Con esta información podremos:",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
                
                Text(
                    text = "• Crear recomendaciones personalizadas\n• Identificar patrones de sueño\n• Sugerir mejoras en tu rutina",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

package com.example.neurodream.ui.components

import androidx.compose.foundation.layout.*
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
 * Bloque 2: Hábitos de sueño
 */
@Composable
fun QuestionnaireBlock2(
    questionnaireViewModel: QuestionnaireViewModel,
    onValidationChange: (Boolean) -> Unit = {}
) {
    var averageSleepHours by remember { mutableStateOf("") }
    var bedtime by remember { mutableStateOf("") }
    var wakeTime by remember { mutableStateOf("") }
    
    // Actualizar ViewModel cuando cambien los valores
    LaunchedEffect(averageSleepHours, bedtime, wakeTime) {
        questionnaireViewModel.updateSleepHabits(
            averageSleepHours = averageSleepHours.toDoubleOrNull() ?: 0.0,
            bedtime = bedtime,
            wakeTime = wakeTime
        )
    }
    
    // Validación local
    val isFormValid = averageSleepHours.toDoubleOrNull() ?: 0.0 > 0 &&
                     bedtime.isNotBlank() &&
                     wakeTime.isNotBlank()
    
    // Notificar cambios de validación
    LaunchedEffect(isFormValid) {
        onValidationChange(isFormValid)
    }
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "😴 Hábitos de Sueño",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextLight
        )
        
        Text(
            text = "Cuéntanos sobre tus patrones de sueño actuales",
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
        
        // Horas promedio de sueño
        Column {
            Text(
                text = "Horas promedio de sueño por noche",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = averageSleepHours,
                onValueChange = { averageSleepHours = it },
                placeholder = {
                    Text(
                        text = "Ej: 7.5",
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
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        }
        
        // Hora de acostarse
        Column {
            Text(
                text = "Hora habitual de acostarse",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = bedtime,
                onValueChange = { bedtime = it },
                placeholder = {
                    Text(
                        text = "Ej: 23:30",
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
                shape = RoundedCornerShape(8.dp)
            )
            
            Text(
                text = "Formato: HH:MM (24 horas)",
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        
        // Hora de despertar
        Column {
            Text(
                text = "Hora habitual de despertar",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = wakeTime,
                onValueChange = { wakeTime = it },
                placeholder = {
                    Text(
                        text = "Ej: 07:00",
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
                shape = RoundedCornerShape(8.dp)
            )
            
            Text(
                text = "Formato: HH:MM (24 horas)",
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        
        // Información adicional
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = AccentPurple.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = "💡 Consejo",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentPurple
                )
                
                Text(
                    text = "Los adultos necesitan entre 7-9 horas de sueño por noche para un descanso óptimo.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

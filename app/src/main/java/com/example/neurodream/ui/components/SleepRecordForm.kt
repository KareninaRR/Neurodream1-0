package com.example.neurodream.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Formulario para registrar datos diarios de sueño
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepRecordForm(
    onSave: (SleepRecordData) -> Unit,
    onCancel: () -> Unit = {}
) {
    var bedtime by remember { mutableStateOf("") }
    var wakeTime by remember { mutableStateOf("") }
    var sleepQuality by remember { mutableStateOf(5) }
    var notes by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    
    // Validación del formulario
    val isFormValid = bedtime.isNotBlank() && 
                     wakeTime.isNotBlank() && 
                     sleepQuality > 0
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            Text(
                text = "😴 Registrar Sueño",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            
            Text(
                text = "Registra tu sueño de hoy para mantener un seguimiento preciso",
                fontSize = 14.sp,
                color = TextSecondary
            )
            
            // Selector de fecha
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AccentPurple.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "📅 Fecha",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextLight
                        )
                        Text(
                            text = selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentPurple
                        )
                    }
                    
                    Button(
                        onClick = { showDatePicker = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentPurple,
                            contentColor = TextLight
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cambiar")
                    }
                }
            }
            
            // Hora de dormir
            Column {
                Text(
                    text = "¿A qué hora te acostaste?",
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
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            
            // Hora de despertar
            Column {
                Text(
                    text = "¿A qué hora te despertaste?",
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
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            
            // Calidad del sueño
            Column {
                Text(
                    text = "¿Cómo calificarías la calidad de tu sueño?",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextLight,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    (1..5).forEach { rating ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            RadioButton(
                                selected = sleepQuality == rating,
                                onClick = { sleepQuality = rating },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = AccentPurple,
                                    unselectedColor = BorderLight
                                )
                            )
                            Text(
                                text = getQualityText(rating),
                                fontSize = 12.sp,
                                color = if (sleepQuality == rating) AccentPurple else TextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
            
            // Notas adicionales
            Column {
                Text(
                    text = "Notas adicionales (opcional)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextLight,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = {
                        Text(
                            text = "Ej: Tomé café tarde, hice ejercicio...",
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
                    minLines = 3,
                    maxLines = 5
                )
            }
            
            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = TextLight
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Cancelar")
                }
                
                Button(
                    onClick = {
                        if (isFormValid) {
                            val sleepRecord = SleepRecordData(
                                date = selectedDate.toString(),
                                bedtime = bedtime,
                                wakeTime = wakeTime,
                                sleepQuality = sleepQuality,
                                notes = notes,
                                sleepHours = calculateSleepHours(bedtime, wakeTime)
                            )
                            onSave(sleepRecord)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFormValid) AccentPurple else BorderLight,
                        contentColor = TextLight
                    ),
                    shape = RoundedCornerShape(8.dp),
                    enabled = isFormValid
                ) {
                    Text(
                        text = if (isFormValid) "Guardar" else "Completa los campos",
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

/**
 * Función auxiliar para obtener texto de calidad
 */
private fun getQualityText(rating: Int): String {
    return when (rating) {
        1 -> "Muy mala"
        2 -> "Mala"
        3 -> "Regular"
        4 -> "Buena"
        5 -> "Excelente"
        else -> ""
    }
}

/**
 * Función para calcular horas de sueño
 */
private fun calculateSleepHours(bedtime: String, wakeTime: String): Double {
    if (bedtime.isBlank() || wakeTime.isBlank()) return 0.0
    
    return try {
        val bedtimeParts = bedtime.split(":")
        val wakeTimeParts = wakeTime.split(":")
        
        val bedtimeMinutes = bedtimeParts[0].toInt() * 60 + bedtimeParts[1].toInt()
        val wakeTimeMinutes = wakeTimeParts[0].toInt() * 60 + wakeTimeParts[1].toInt()
        
        val diffMinutes = if (wakeTimeMinutes >= bedtimeMinutes) {
            wakeTimeMinutes - bedtimeMinutes
        } else {
            (24 * 60) - bedtimeMinutes + wakeTimeMinutes
        }
        
        diffMinutes / 60.0
    } catch (e: Exception) {
        0.0
    }
}

/**
 * Data class para los datos del registro de sueño
 */
data class SleepRecordData(
    val date: String,
    val bedtime: String,
    val wakeTime: String,
    val sleepQuality: Int,
    val notes: String,
    val sleepHours: Double
)


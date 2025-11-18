package com.example.neurodream.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.ui.theme.*
import com.example.neurodream.ui.viewmodel.QuestionnaireViewModel

@Composable
fun QuestionnaireBlock3(
    questionnaireViewModel: QuestionnaireViewModel
) {
    var sleepTime by remember { mutableStateOf("") }
    var wakeTime by remember { mutableStateOf("") }
    var sleepQuality by remember { mutableStateOf(5) }
    var hasSleepProblems by remember { mutableStateOf(false) }
    
    LaunchedEffect(sleepTime, wakeTime, sleepQuality, hasSleepProblems) {
        val sleepHours = if (sleepTime.isNotBlank() && wakeTime.isNotBlank()) {
            try {
                val sleepParts = sleepTime.split(":")
                val wakeParts = wakeTime.split(":")
                val sleepMinutes = sleepParts[0].toInt() * 60 + sleepParts[1].toInt()
                val wakeMinutes = wakeParts[0].toInt() * 60 + wakeParts[1].toInt()
                val diffMinutes = if (wakeMinutes >= sleepMinutes) {
                    wakeMinutes - sleepMinutes
                } else {
                    (24 * 60) - sleepMinutes + wakeMinutes
                }
                diffMinutes / 60.0
            } catch (e: Exception) {
                0.0
            }
        } else {
            0.0
        }
        
        questionnaireViewModel.updateSleepHabits(
            averageSleepHours = sleepHours,
            bedtime = sleepTime,
            wakeTime = wakeTime
        )
        
        questionnaireViewModel.updateSleepQuality(
            sleepQuality = sleepQuality,
            nightAwakenings = if (hasSleepProblems) 2 else 0
        )
    }
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "😴 Hábitos de Sueño Actuales",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextLight
        )
        
        Text(
            text = "Cuéntanos sobre tus hábitos actuales de sueño",
            fontSize = 14.sp,
            color = TextSecondary
        )
        
        Column {
            Text(
                text = "¿A qué hora sueles dormirte?",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = sleepTime,
                onValueChange = { sleepTime = it },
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
        }
        
        Column {
            Text(
                text = "¿A qué hora sueles despertarte?",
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
        }
        
        Column {
            Text(
                text = "¿Cómo calificarías tu calidad de sueño actual?",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                (1..10).forEach { rating ->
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
                            text = "$rating",
                            fontSize = 12.sp,
                            color = if (sleepQuality == rating) AccentPurple else TextSecondary
                        )
                    }
                }
            }
        }
        
        Column {
            Text(
                text = "¿Tienes problemas para dormir?",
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
                            selected = hasSleepProblems,
                            onClick = { hasSleepProblems = true }
                        )
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = hasSleepProblems,
                        onClick = { hasSleepProblems = true },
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
                            selected = !hasSleepProblems,
                            onClick = { hasSleepProblems = false }
                        )
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = !hasSleepProblems,
                        onClick = { hasSleepProblems = false },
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
    }
}
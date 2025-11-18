package com.example.neurodream.ui.screens

import androidx.compose.foundation.background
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
import com.example.neurodream.ui.viewmodel.AuthViewModel
import com.example.neurodream.ui.viewmodel.SleepRecordViewModel

/**
 * Pantalla para registrar datos de sueño diarios
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepRecordScreen(
    authViewModel: AuthViewModel,
    onRecordSaved: () -> Unit,
    onBack: () -> Unit
) {
    val sleepRecordViewModel = remember { SleepRecordViewModel() }
    val currentUser by authViewModel.currentUser.collectAsState()
    val currentRecord by sleepRecordViewModel.currentRecord.collectAsState()
    val isLoading by sleepRecordViewModel.isLoading.collectAsState()
    val recordSaved by sleepRecordViewModel.recordSaved.collectAsState()
    val errorMessage by sleepRecordViewModel.errorMessage.collectAsState()
    
    // Variables locales para el formulario
    var bedtime by remember { mutableStateOf("") }
    var wakeTime by remember { mutableStateOf("") }
    var sleepQuality by remember { mutableStateOf(0) }
    var hasPhysicalActivity by remember { mutableStateOf(false) }
    var physicalActivityType by remember { mutableStateOf("") }
    var physicalActivityDuration by remember { mutableStateOf("") }
    var hasCaffeine by remember { mutableStateOf(false) }
    var caffeineAmount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    
    // Actualizar ViewModel cuando cambien los valores
    LaunchedEffect(bedtime, wakeTime, sleepQuality, hasPhysicalActivity, physicalActivityType, physicalActivityDuration, hasCaffeine, caffeineAmount, notes) {
        sleepRecordViewModel.updateBedtime(bedtime)
        sleepRecordViewModel.updateWakeTime(wakeTime)
        sleepRecordViewModel.updateSleepQuality(sleepQuality)
        sleepRecordViewModel.updatePhysicalActivity(hasPhysicalActivity, physicalActivityType, physicalActivityDuration.toIntOrNull() ?: 0)
        sleepRecordViewModel.updateCaffeineConsumption(hasCaffeine, caffeineAmount.toIntOrNull() ?: 0)
        sleepRecordViewModel.updateNotes(notes)
    }
    
    // Verificar si el registro fue guardado
    LaunchedEffect(recordSaved) {
        if (recordSaved) {
            onRecordSaved()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "😴 Registro de Sueño",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                
                OutlinedButton(
                    onClick = onBack,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = TextLight
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Cancelar")
                }
            }
            
            // Formulario
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Horarios de sueño
                    Text(
                        text = "⏰ Horarios de Sueño",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Hora de dormir
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hora de dormir",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextLight,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            
                            OutlinedTextField(
                                value = bedtime,
                                onValueChange = { bedtime = it },
                                placeholder = {
                                    Text(
                                        text = "23:30",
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
                        
                        // Hora de despertar
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hora de despertar",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextLight,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            
                            OutlinedTextField(
                                value = wakeTime,
                                onValueChange = { wakeTime = it },
                                placeholder = {
                                    Text(
                                        text = "07:00",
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
                    }
                    
                    // Calidad del sueño
                    Text(
                        text = "⭐ Calidad del Sueño",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    
                    Text(
                        text = "¿Cómo calificarías la calidad de tu sueño?",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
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
                    
                    // Actividad física
                    Text(
                        text = "🏃‍♂️ Actividad Física",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .selectable(
                                    selected = hasPhysicalActivity,
                                    onClick = { hasPhysicalActivity = true }
                                )
                                .weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = hasPhysicalActivity,
                                onClick = { hasPhysicalActivity = true },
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
                                    selected = !hasPhysicalActivity,
                                    onClick = { hasPhysicalActivity = false }
                                )
                                .weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = !hasPhysicalActivity,
                                onClick = { hasPhysicalActivity = false },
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
                    
                    if (hasPhysicalActivity) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tipo de actividad",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextLight,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                
                                OutlinedTextField(
                                    value = physicalActivityType,
                                    onValueChange = { physicalActivityType = it },
                                    placeholder = {
                                        Text(
                                            text = "Ej: Correr",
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
                            
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Duración (min)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextLight,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                
                                OutlinedTextField(
                                    value = physicalActivityDuration,
                                    onValueChange = { physicalActivityDuration = it },
                                    placeholder = {
                                        Text(
                                            text = "30",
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
                        }
                    }
                    
                    // Consumo de cafeína
                    Text(
                        text = "☕ Consumo de Cafeína",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .selectable(
                                    selected = hasCaffeine,
                                    onClick = { hasCaffeine = true }
                                )
                                .weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = hasCaffeine,
                                onClick = { hasCaffeine = true },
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
                                    selected = !hasCaffeine,
                                    onClick = { hasCaffeine = false }
                                )
                                .weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = !hasCaffeine,
                                onClick = { hasCaffeine = false },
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
                    
                    if (hasCaffeine) {
                        Column {
                            Text(
                                text = "Cantidad (tazas o mg)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextLight,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            
                            OutlinedTextField(
                                value = caffeineAmount,
                                onValueChange = { caffeineAmount = it },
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
                        }
                    }
                    
                    // Notas adicionales
                    Text(
                        text = "📝 Notas Adicionales",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = {
                            Text(
                                text = "Cualquier observación sobre tu sueño...",
                                color = TextSecondary
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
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
            }
            
            // Botón de guardar
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = {
                    currentUser?.let { user ->
                        sleepRecordViewModel.saveSleepRecord(user.id)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentPurple,
                    contentColor = TextLight
                ),
                shape = RoundedCornerShape(8.dp),
                enabled = !isLoading && sleepRecordViewModel.isRecordValid()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = TextLight,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Guardar Registro",
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
    
    // Diálogo de error
    errorMessage?.let { error ->
        AlertDialog(
            onDismissRequest = { sleepRecordViewModel.clearError() },
            title = {
                Text(
                    text = "Error",
                    color = TextLight,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = error,
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { sleepRecordViewModel.clearError() }
                ) {
                    Text(
                        text = "Entendido",
                        color = AccentPurple,
                        fontSize = 14.sp
                    )
                }
            },
            containerColor = SurfaceDark,
            titleContentColor = TextLight,
            textContentColor = TextSecondary
        )
    }
}



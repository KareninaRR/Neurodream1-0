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
 * Bloque 1: Datos contextuales
 */
@Composable
fun QuestionnaireBlock1(
    questionnaireViewModel: QuestionnaireViewModel,
    onValidationChange: (Boolean) -> Unit = {}
) {
    var age by remember { mutableStateOf("") }
    var career by remember { mutableStateOf("") }
    var subjectsPerWeek by remember { mutableStateOf("") }
    var worksWhileStudying by remember { mutableStateOf(false) }
    
    // Actualizar ViewModel cuando cambien los valores
    LaunchedEffect(age, career, subjectsPerWeek, worksWhileStudying) {
        questionnaireViewModel.updateContextualData(
            age = age.toIntOrNull() ?: 0,
            career = career,
            subjectsPerWeek = subjectsPerWeek.toIntOrNull() ?: 0,
            worksWhileStudying = worksWhileStudying
        )
    }
    
    // Validación local para mostrar feedback visual
    val isFormValid = age.toIntOrNull() ?: 0 > 0 && 
                     career.isNotBlank() && 
                     subjectsPerWeek.toIntOrNull() ?: 0 > 0
    
    // Notificar cambios de validación
    LaunchedEffect(isFormValid) {
        onValidationChange(isFormValid)
    }
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "📚 Datos Contextuales",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextLight
        )
        
        Text(
            text = "Ayúdanos a conocerte mejor para personalizar tu experiencia",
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
        
        // Edad
        Column {
            Text(
                text = "Edad",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                placeholder = {
                    Text(
                        text = "Ej: 22",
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
        
        // Carrera
        Column {
            Text(
                text = "Carrera que estudias",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = career,
                onValueChange = { career = it },
                placeholder = {
                    Text(
                        text = "Ej: Ingeniería en Sistemas",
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
        
        // Número de materias por semana
        Column {
            Text(
                text = "Número de materias por semana",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextLight,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = subjectsPerWeek,
                onValueChange = { subjectsPerWeek = it },
                placeholder = {
                    Text(
                        text = "Ej: 5",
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
        
        // ¿Trabajas además de estudiar?
        Column {
            Text(
                text = "¿Trabajas además de estudiar?",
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
                            selected = worksWhileStudying,
                            onClick = { worksWhileStudying = true }
                        )
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = worksWhileStudying,
                        onClick = { worksWhileStudying = true },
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
                            selected = !worksWhileStudying,
                            onClick = { worksWhileStudying = false }
                        )
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = !worksWhileStudying,
                        onClick = { worksWhileStudying = false },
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

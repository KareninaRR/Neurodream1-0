package com.example.neurodream.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.ui.theme.*
import com.example.neurodream.ui.viewmodel.AuthViewModel
import com.example.neurodream.ui.viewmodel.QuestionnaireViewModel
import com.example.neurodream.ui.components.QuestionnaireBlock1
import com.example.neurodream.ui.components.QuestionnaireBlock2
import com.example.neurodream.ui.components.QuestionnaireBlock3
import com.example.neurodream.ui.components.QuestionnaireBlock4
import com.example.neurodream.ui.components.QuestionnaireBlock5

/**
 * Pantalla del cuestionario inicial dividida en bloques
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionnaireScreen(
    authViewModel: AuthViewModel,
    onQuestionnaireCompleted: () -> Unit
) {
    val questionnaireViewModel = remember { QuestionnaireViewModel() }
    val currentUser by authViewModel.currentUser.collectAsState()
    val currentBlock by questionnaireViewModel.currentBlock.collectAsState()
    val totalBlocks by questionnaireViewModel.totalBlocks.collectAsState()
    val isLoading by questionnaireViewModel.isLoading.collectAsState()
    val questionnaireSaved by questionnaireViewModel.questionnaireSaved.collectAsState()
    val errorMessage by questionnaireViewModel.errorMessage.collectAsState()
    
    // Estados locales para validación de cada bloque
    var isBlock1Valid by remember { mutableStateOf(false) }
    var isBlock2Valid by remember { mutableStateOf(false) }
    var isBlock3Valid by remember { mutableStateOf(true) } // Siempre válido
    var isBlock4Valid by remember { mutableStateOf(false) }
    var isBlock5Valid by remember { mutableStateOf(false) }
    
    // Función para obtener si el bloque actual es válido
    fun isCurrentBlockValidLocal(): Boolean {
        return when (currentBlock) {
            0 -> isBlock1Valid
            1 -> isBlock2Valid
            2 -> isBlock3Valid
            3 -> isBlock4Valid
            4 -> isBlock5Valid
            else -> false
        }
    }
    
    // Verificar si el cuestionario fue completado
    LaunchedEffect(questionnaireSaved) {
        if (questionnaireSaved && currentUser != null) {
            authViewModel.markQuestionnaireCompleted()
            onQuestionnaireCompleted()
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
            // Header con progreso
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Cuestionario Inicial",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Barra de progreso
                    LinearProgressIndicator(
                        progress = (currentBlock + 1).toFloat() / totalBlocks.toFloat(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = AccentPurple,
                        trackColor = BorderLight
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Bloque ${currentBlock + 1} de $totalBlocks",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
            
            // Contenido del cuestionario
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
                        .verticalScroll(rememberScrollState())
                ) {
                    when (currentBlock) {
                        0 -> QuestionnaireBlock1(
                            questionnaireViewModel = questionnaireViewModel,
                            onValidationChange = { isValid -> isBlock1Valid = isValid }
                        )
                        1 -> QuestionnaireBlock2(
                            questionnaireViewModel = questionnaireViewModel,
                            onValidationChange = { isValid -> isBlock2Valid = isValid }
                        )
                        2 -> QuestionnaireBlock3(questionnaireViewModel)
                        3 -> QuestionnaireBlock4(
                            questionnaireViewModel = questionnaireViewModel,
                            onValidationChange = { isValid -> isBlock4Valid = isValid }
                        )
                        4 -> QuestionnaireBlock5(
                            questionnaireViewModel = questionnaireViewModel,
                            onValidationChange = { isValid -> isBlock5Valid = isValid }
                        )
                    }
                }
            }
            
            // Botones de navegación
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Botón anterior
                if (currentBlock > 0) {
                    OutlinedButton(
                        onClick = { questionnaireViewModel.previousBlock() },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = TextLight
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Anterior")
                    }
                } else {
                    Spacer(modifier = Modifier.width(100.dp))
                }
                
                // Botón siguiente/completar
                Button(
                    onClick = {
                        if (currentBlock < totalBlocks - 1) {
                            questionnaireViewModel.nextBlock()
                        } else {
                            // Completar cuestionario
                            currentUser?.let { user ->
                                questionnaireViewModel.saveQuestionnaire(user.id)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentPurple,
                        contentColor = TextLight
                    ),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isLoading && isCurrentBlockValidLocal()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = TextLight,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (currentBlock < totalBlocks - 1) "Siguiente" else "Completar",
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
    
    // Diálogo de error
    errorMessage?.let { error ->
        AlertDialog(
            onDismissRequest = { questionnaireViewModel.clearError() },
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
                    onClick = { questionnaireViewModel.clearError() }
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

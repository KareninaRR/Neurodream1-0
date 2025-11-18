package com.example.neurodream.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.data.model.Recommendation
import com.example.neurodream.data.model.SleepStatistics
import com.example.neurodream.data.model.SleepMetric
import com.example.neurodream.data.model.SleepStage
import com.example.neurodream.data.model.SleepQualityData
import com.example.neurodream.data.model.SleepDataPoint
import com.example.neurodream.ui.theme.*
import com.example.neurodream.ui.viewmodel.AuthViewModel
import com.example.neurodream.ui.viewmodel.DashboardViewModel
import com.example.neurodream.ui.components.SleepStatisticsCard
import com.example.neurodream.ui.components.RecommendationCard
import com.example.neurodream.ui.components.PeriodSelector
import com.example.neurodream.ui.components.SleepQualityMeter
import com.example.neurodream.ui.components.SleepMetricsBarChart
import com.example.neurodream.ui.components.SleepStagesDonutChart
import com.example.neurodream.ui.components.SleepTrendLineChart
import com.example.neurodream.ui.components.SleepQualityPieChart

/**
 * Pantalla principal del dashboard
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    onLogout: () -> Unit,
    onAddSleepRecord: () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val isLoading by dashboardViewModel.isLoading.collectAsState()
    val statistics by dashboardViewModel.statistics.collectAsState()
    val recommendations by dashboardViewModel.recommendations.collectAsState()
    val selectedPeriod by dashboardViewModel.selectedPeriod.collectAsState()
    val errorMessage by dashboardViewModel.errorMessage.collectAsState()
    
    // Estado para el diálogo de confirmación
    var showLogoutDialog by remember { mutableStateOf(false) }
    
    // Cargar datos cuando se monta la pantalla
    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            dashboardViewModel.loadDashboardData(user.id, selectedPeriod)
        }
    }
    
    // Recargar datos cuando cambie el período
    LaunchedEffect(selectedPeriod) {
        currentUser?.let { user ->
            dashboardViewModel.loadDashboardData(user.id, selectedPeriod)
        }
    }
    
    // Refrescar datos cuando se regrese al dashboard
    LaunchedEffect(Unit) {
        currentUser?.let { user ->
            dashboardViewModel.refreshDashboard(user.id)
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
                .padding(horizontal = 24.dp)
                .padding(bottom = 80.dp) // Espacio para la barra de navegación inferior
        ) {
            // Espaciado superior para evitar la barra de notificaciones
            Spacer(modifier = Modifier.height(16.dp))
            
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "¡Hola, ${currentUser?.name ?: "Usuario"}!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    Text(
                        text = "Tu resumen de sueño",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Selector de período
                item {
                    PeriodSelector(
                        selectedPeriod = selectedPeriod,
                        onPeriodSelected = { period ->
                            currentUser?.let { user ->
                                dashboardViewModel.changePeriod(user.id, period)
                            }
                        }
                    )
                }
                
                // Estadísticas de sueño
                item {
                    statistics?.let { stats ->
                        SleepStatisticsCard(
                            statistics = stats,
                            onAddRecord = onAddSleepRecord
                        )
                    }
                }
                
                // Medidor de calidad de sueño
                item {
                    statistics?.let { stats ->
                        SleepQualityMeter(statistics = stats)
                    }
                }
                
                // Gráfico de métricas de sueño
                item {
                    SleepMetricsBarChart(
                        metrics = listOf(
                            SleepMetric("Tiempo Total", 7.5f, 10f, AccentPurple),
                            SleepMetric("Sueño Profundo", 2.0f, 3f, SuccessGreen),
                            SleepMetric("Sueño REM", 1.5f, 2f, AccentPurpleLight),
                            SleepMetric("Sueño Ligero", 4.0f, 5f, TextSecondary),
                            SleepMetric("Despertares", 0.5f, 1f, WarningOrange),
                            SleepMetric("Eficiencia", 8.5f, 10f, SuccessGreen)
                        )
                    )
                }
                
                // Gráfico de etapas de sueño
                item {
                    SleepStagesDonutChart(
                        stages = listOf(
                            SleepStage("Profundo", 2.0f, 25f, SuccessGreen),
                            SleepStage("REM", 1.5f, 20f, AccentPurple),
                            SleepStage("Ligero", 4.0f, 55f, TextSecondary)
                        )
                    )
                }
                
                // Gráfico de calidad de sueño
                item {
                    SleepQualityPieChart(
                        qualityData = SleepQualityData(
                            overallQuality = 0.75f,
                            excellent = 30f,
                            good = 45f,
                            fair = 20f,
                            poor = 5f
                        )
                    )
                }
                
                // Gráfico de tendencias
                item {
                    SleepTrendLineChart(
                        dataPoints = listOf(
                            SleepDataPoint("Lun", 8.5f, 7.5f),
                            SleepDataPoint("Mar", 7.0f, 6.5f),
                            SleepDataPoint("Mié", 9.0f, 8.0f),
                            SleepDataPoint("Jue", 6.5f, 6.0f),
                            SleepDataPoint("Vie", 8.0f, 7.0f),
                            SleepDataPoint("Sáb", 9.5f, 9.0f),
                            SleepDataPoint("Dom", 8.0f, 7.5f)
                        )
                    )
                }
                
                // Recomendaciones
                if (recommendations.isNotEmpty()) {
                    item {
                        Text(
                            text = "Recomendaciones",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextLight,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    
                    items(recommendations) { recommendation ->
                        RecommendationCard(
                            recommendation = recommendation,
                            onMarkAsRead = { id ->
                                currentUser?.let { user ->
                                    dashboardViewModel.markRecommendationAsRead(user.id, id)
                                }
                            },
                            onDelete = { id ->
                                // TODO: Implementar eliminación
                            }
                        )
                    }
                }
            }
        }
        
        // Indicador de carga
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = AccentPurple,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
        
        // Diálogo de error
        errorMessage?.let { error ->
            AlertDialog(
                onDismissRequest = { dashboardViewModel.clearError() },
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
                        onClick = { dashboardViewModel.clearError() }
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
        
        // Diálogo de confirmación para cerrar sesión
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = {
                    Text(
                        text = "Cerrar Sesión",
                        color = TextLight,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "¿Estás seguro de que quieres cerrar sesión?",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showLogoutDialog = false
                            onLogout()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ErrorRed
                        )
                    ) {
                        Text(
                            text = "Sí, Cerrar Sesión",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showLogoutDialog = false }
                    ) {
                        Text(
                            text = "Cancelar",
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
}
package com.example.neurodream.data.model

import androidx.compose.ui.graphics.Color

/**
 * Datos para gráficos de métricas de sueño
 */
data class SleepMetric(
    val label: String,
    val value: Float,
    val maxValue: Float,
    val color: Color
)

/**
 * Datos para gráficos de etapas de sueño
 */
data class SleepStage(
    val name: String,
    val duration: Float,
    val percentage: Float,
    val color: Color
)

/**
 * Datos para gráficos de calidad de sueño
 */
data class SleepQualityData(
    val overallQuality: Float, // 0-1
    val excellent: Float,
    val good: Float,
    val fair: Float,
    val poor: Float
)

/**
 * Datos para gráficos de tendencias
 */
data class SleepDataPoint(
    val label: String,
    val quality: Float, // 0-10
    val duration: Float // horas
)








package com.example.neurodream.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neurodream.ui.theme.*

/**
 * Barra de navegación inferior personalizada
 */
@Composable
fun BottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dashboard Tab
            BottomNavItem(
                icon = "📊",
                label = "Dashboard",
                isSelected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )
            
            // Add Data Tab
            BottomNavItem(
                icon = "➕",
                label = "Agregar",
                isSelected = selectedTab == 1,
                onClick = { onTabSelected(1) }
            )
            
            // Recommendations Tab
            BottomNavItem(
                icon = "💤",
                label = "Consejos",
                isSelected = selectedTab == 2,
                onClick = { onTabSelected(2) }
            )
            
            // Profile Tab
            BottomNavItem(
                icon = "⚙️",
                label = "Perfil",
                isSelected = selectedTab == 3,
                onClick = { onTabSelected(3) }
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: String,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        // Icono
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = if (isSelected) AccentPurple else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = icon,
                fontSize = 20.sp,
                color = if (isSelected) Color.White else TextSecondary
            )
        }
        
        // Etiqueta
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) AccentPurple else TextSecondary
        )
    }
}

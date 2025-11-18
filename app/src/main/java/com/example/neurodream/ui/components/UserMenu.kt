package com.example.neurodream.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
 * Componente para el menú del usuario
 */
@Composable
fun UserMenu(
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    
    Box {
        // Botón del menú
        IconButton(
            onClick = { showMenu = !showMenu }
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = AccentPurple,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "👤",
                    fontSize = 20.sp
                )
            }
        }
        
        // Menú desplegable
        if (showMenu) {
            Card(
                modifier = Modifier
                    .width(200.dp)
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MenuItem(
                        icon = "👤",
                        text = "Mi Perfil",
                        onClick = {
                            onProfileClick()
                            showMenu = false
                        }
                    )
                    
                    HorizontalDivider(
                        color = BorderLight,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    
                    MenuItem(
                        icon = "🚪",
                        text = "Cerrar Sesión",
                        onClick = {
                            onLogoutClick()
                            showMenu = false
                        },
                        isDestructive = true
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuItem(
    icon: String,
    text: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = icon,
                fontSize = 16.sp
            )
            
            Text(
                text = text,
                fontSize = 14.sp,
                color = if (isDestructive) 
                    Color(android.graphics.Color.parseColor("#F44336"))
                else TextLight
            )
        }
    }
}
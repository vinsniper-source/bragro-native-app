package com.bragro.mobile.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.bragro.mobile.data.ThemeMode
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp

/** Botão claro/escuro/automático do cabeçalho -- réplica de ThemeToggle
 * (theme-toggle.tsx): cada toque avança pro próximo modo do ciclo
 * Automático -> Claro -> Escuro -> Automático, ícone muda conforme o modo
 * atual (Monitor/Sol/Lua no site -> BrightnessAuto/LightMode/DarkMode aqui). */
@Composable
fun ThemeToggle() {
    val context = LocalContext.current
    val mode by ThemeController.mode.collectAsState()
    val (icon, label) = when (mode) {
        ThemeMode.AUTO -> Icons.Outlined.BrightnessAuto to "Automático"
        ThemeMode.LIGHT -> Icons.Outlined.LightMode to "Claro"
        ThemeMode.DARK -> Icons.Outlined.DarkMode to "Escuro"
    }
    IconButton(onClick = { ThemeController.cycle(context) }) {
        com.bragro.mobile.ui.domain.IconeNegrito(icon, contentDescription = "Tema: $label", tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp) // v283 negrito; v275
    }
}

package com.bragro.mobile.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * v281 (mockup v342) -- regra das janelas do app: margem IGUAL nos quatro
 * lados (18 dp em cima, embaixo e nas laterais). Mesmos parâmetros do
 * AlertDialog do Material 3, então as telas só trocam o import.
 */
@Composable
fun JanelaApp(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(24.dp),
    containerColor: Color = AlertDialogDefaults.containerColor,
    iconContentColor: Color = AlertDialogDefaults.iconContentColor,
    titleContentColor: Color = AlertDialogDefaults.titleContentColor,
    textContentColor: Color = AlertDialogDefaults.textContentColor,
    tonalElevation: Dp = AlertDialogDefaults.TonalElevation,
    properties: DialogProperties = DialogProperties(),
) {
    // v590 (mockup aprovado) -- a janela sobe de baixo, na largura toda; título na faixa da cor da categoria.
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(dismissOnBackPress = properties.dismissOnBackPress, dismissOnClickOutside = false, securePolicy = properties.securePolicy, usePlatformDefaultWidth = false),
    ) {
        OcultarBarraNaJanela() // v580 -- a janela também esconde a barra do Android
        val c = cores()
        val semToque = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
        Box(
            Modifier.fillMaxSize().clickable(interactionSource = semToque, indication = null) { if (properties.dismissOnClickOutside) onDismissRequest() },
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                modifier = modifier.widthIn(min = 280.dp, max = 640.dp).fillMaxWidth().padding(top = 28.dp)
                    // toque dentro da janela não fecha
                    .clickable(interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) {},
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = containerColor,
                tonalElevation = tonalElevation,
            ) {
                Column {
                    if (title != null) Box(Modifier.fillMaxWidth().background(c.principal).padding(horizontal = 18.dp, vertical = 15.dp)) {
                        NoBlocoPrincipal(c) { ProvideTextStyle(MaterialTheme.typography.titleLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) { title() } }
                    }
                    Column(Modifier.weight(1f, fill = false).padding(start = 14.dp, end = 14.dp, top = 15.dp, bottom = 18.dp)) {
                        if (icon != null) CompositionLocalProvider(LocalContentColor provides iconContentColor) {
                            Box(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp)) { icon() }
                        }
                        if (text != null) CompositionLocalProvider(LocalContentColor provides textContentColor) {
                            ProvideTextStyle(MaterialTheme.typography.bodyMedium) { Box(Modifier.fillMaxWidth().weight(1f, fill = false)) { text() } }
                        }
                        // Botões (quando ainda existem) à direita; vazio não ocupa espaço.
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), verticalAlignment = Alignment.CenterVertically) {
                            if (dismissButton != null) dismissButton()
                            confirmButton()
                        }
                    }
                }
            }
        }
    }
}

/** v580 (mockup aprovado) -- cada janela do Android controla a barra de status por conta própria: sem
 * isto, abrir uma janela do app traria a barra de volta por cima do cabeçalho. */
@Composable
fun OcultarBarraNaJanela() {
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.LaunchedEffect(view) {
        val janela = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window ?: return@LaunchedEffect
        androidx.core.view.WindowInsetsControllerCompat(janela, janela.decorView).let { c ->
            c.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            c.hide(androidx.core.view.WindowInsetsCompat.Type.statusBars())
        }
    }
}

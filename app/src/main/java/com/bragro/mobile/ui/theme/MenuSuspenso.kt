package com.bragro.mobile.ui.theme

import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.window.PopupProperties

/** Cor do bloco (Card) em volta, junto com a View onde ele foi desenhado --
 * assim uma janela aberta de dentro de um bloco não herda a cor dele. */
val LocalCorMenu = compositionLocalOf<Pair<android.view.View, Color>?> { null }

/**
 * v1.6.16/v1.6.17 (mockups v119 e v120) -- lista suspensa na cor de onde
 * abre: dentro de um bloco, na cor do bloco; dentro de uma janela, na cor da
 * janela; fora disso, na cor do fundo da tela.
 */
@Composable
fun MenuSuspenso(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    properties: PopupProperties = PopupProperties(focusable = true),
    // v1.6.29 (mockup v132e) -- cor fixa (menus da barra/cabeçalho: branco no
    // claro, preto no escuro); null = regra de sempre (cor de onde abre).
    corFixa: androidx.compose.ui.graphics.Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val view = LocalView.current
    val bloco = LocalCorMenu.current?.takeIf { it.first === view }?.second
    val cor = corFixa ?: bloco ?: if (view is DialogWindowProvider) cs.surfaceContainerHigh else cs.background
    MaterialTheme(colorScheme = cs.copy(surfaceContainer = cor), shapes = MaterialTheme.shapes.copy(extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(10.dp))) {
        androidx.compose.material3.DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            // v197 -- a cor vai direto no fundo da lista (o container do
            // DropdownMenu continuava cinza em alguns aparelhos).
            modifier = modifier.background(cor),
            offset = offset,
            properties = properties,
            content = content,
        )
    }
}

/** v1.6.29 (mockup v132e) -- menus da barra de baixo e do cabeçalho: branco no modo claro, preto no escuro. */
@Composable
fun corMenuBarra(): androidx.compose.ui.graphics.Color =
    // v194 -- no claro, branco gelo (cor da barra inferior).
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) androidx.compose.ui.graphics.Color.Black else MaterialTheme.colorScheme.background


/**
 * v580 (regra geral, tela 40) -- item de lista suspensa: linha simples com divisória fina
 * (menos no primeiro); o escolhido fica verde com ✓. A lista tem só o bloco de fora.
 */
@Composable
fun DropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
    selecionado: Boolean = false,
    contentPadding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp),
) {
    var comLinha by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    androidx.compose.material3.DropdownMenuItem(
        text = {
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides if (selecionado) cs.primary else androidx.compose.material3.LocalContentColor.current) {
                androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = if (selecionado) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium)) { text() }
            }
        },
        onClick = onClick,
        modifier = modifier
            .onPlaced { comLinha = (it.positionInParent().y) > 1f }
            .drawBehind { if (comLinha) drawLine(cs.outlineVariant, androidx.compose.ui.geometry.Offset(12.dp.toPx(), 0f), androidx.compose.ui.geometry.Offset(size.width - 12.dp.toPx(), 0f), 1.dp.toPx()) },
        leadingIcon = leadingIcon,
        trailingIcon = if (selecionado) ({ com.bragro.mobile.ui.domain.IconeNegrito(androidx.compose.material.icons.Icons.Outlined.CheckCircle, contentDescription = "Escolhida", tint = cs.primary, size = 17.dp) }) else trailingIcon,
        enabled = enabled,
        contentPadding = contentPadding,
    )
}

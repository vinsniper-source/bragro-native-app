package com.bragro.mobile.ui.theme

import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
    // v587 (mockup aprovado, item 15) -- toda lista na cor do bloco (branca no claro, azul bem escuro no escuro).
    val cor = blocoCor()
    MaterialTheme(colorScheme = cs.copy(surfaceContainer = cor), shapes = MaterialTheme.shapes.copy(extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(18.dp))) {
        androidx.compose.material3.DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            // v197 -- a cor vai direto no fundo da lista (o container do
            // DropdownMenu continuava cinza em alguns aparelhos).
            modifier = modifier.background(cor).border(2.dp, cores().quadro, androidx.compose.foundation.shape.RoundedCornerShape(18.dp)),
            offset = offset,
            properties = properties,
            content = content,
        )
    }
}

/** v1.6.29 (mockup v132e) -- menus da barra de baixo e do cabeçalho: branco no modo claro, preto no escuro. */
@Composable
fun corMenuBarra(): androidx.compose.ui.graphics.Color =
    blocoCor() // v587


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
    // v591 (mockup aprovado, item 6) -- linha alta, desenho num quadrado e a escolhida cheia de amarelo com ✓.
    val cs = MaterialTheme.colorScheme
    val c = cores()
    val letra = if (selecionado) LetraAmarelo else cs.onSurface
    androidx.compose.material3.DropdownMenuItem(
        text = {
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides letra) {
                androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, color = letra)) { text() }
            }
        },
        onClick = onClick,
        modifier = modifier
            .padding(horizontal = 6.dp, vertical = 1.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(13.dp))
            .then(if (selecionado) Modifier.background(AmareloAtencao) else Modifier),
        leadingIcon = leadingIcon?.let { ic -> {
            androidx.compose.foundation.layout.Box(
                Modifier.size(34.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(11.dp)).background(if (selecionado) LetraAmarelo.copy(alpha = 0.13f) else c.quadro),
                contentAlignment = androidx.compose.ui.Alignment.Center,
            ) { androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides if (selecionado) LetraAmarelo else c.texto) { ic() } }
        } },
        trailingIcon = if (selecionado) ({ com.bragro.mobile.ui.domain.IconeNegrito(androidx.compose.material.icons.Icons.Outlined.CheckCircle, contentDescription = "Escolhida", tint = LetraAmarelo, size = 20.dp) }) else trailingIcon,
        enabled = enabled,
        contentPadding = if (leadingIcon != null) androidx.compose.foundation.layout.PaddingValues(start = 7.dp, end = 10.dp) else contentPadding,
    )
}

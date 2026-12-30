package com.bragro.mobile.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentEnforcement
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * v582 (mockup aprovado, itens 4 e 9) -- REGRA GERAL do topo: seta, título e ícones
 * alinhados na mesma linha e com a mesma altura, em todas as telas. Substitui a barra do
 * Material; ninguém mais soma espaço por fora para "descer" o título.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopoBarra(
    title: @Composable () -> Unit,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    // v590 (mockup aprovado) -- título na cor da categoria.
    val c = cores()
    NoBlocoPrincipal(c) { Surface(color = c.principal, contentColor = c.texto, shape = androidx.compose.foundation.shape.RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)) {
        // 8dp em cima: respiro da câmera frontal (a barra de status fica escondida).
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(top = 8.dp).height(56.dp).padding(start = 6.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalMinimumInteractiveComponentEnforcement provides false) {
                navigationIcon()
                Spacer(Modifier.width(6.dp))
                Box(Modifier.weight(1f).padding(end = 6.dp), contentAlignment = Alignment.CenterStart) {
                    ProvideTextStyle(MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) { title() }
                }
                Row(verticalAlignment = Alignment.CenterVertically) { actions() }
            }
        }
    } }
}

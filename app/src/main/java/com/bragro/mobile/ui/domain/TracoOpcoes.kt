package com.bragro.mobile.ui.domain

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bragro.mobile.ui.i18n.Text

/**
 * v271 (site v314/v315/v316) -- alternar sem botão: fonte verde e um traço
 * embaixo de cada opção; a escolhida fica com o traço verde e grosso.
 * Opções alinhadas à esquerda.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun TracoOpcoes(opcoes: List<Pair<String, String>>, selecionado: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier, estilo: androidx.compose.ui.text.TextStyle? = null) {
    // v491 (regra geral do app, plataforma v539/v540) -- opções com traço embaixo viram BLOCOS:
    // escolhida em verde apagado, as outras brancas com sombra suave, até a margem, sem traço entre elas.
    @Suppress("UNUSED_VARIABLE") val semUso = estilo
    OpcoesPadrao(
        opcoes.map { OpcaoPadrao(it.first, it.second) },
        selecionado,
        modifier = modifier,
        umaLinha = opcoes.size in 2..3,
        empilhar = false,
        onSelect = onSelect,
    )
}

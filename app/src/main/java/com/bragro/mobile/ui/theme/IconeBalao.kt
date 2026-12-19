package com.bragro.mobile.ui.theme

import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.draw.shadow

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup

/**
 * v490 (lote17 #2, mockup aprovado) -- tocar num ícone de estado (⚠ / ✓ / ✕) abre um balão com
 * a informação: o que falta e o que deixa de funcionar, ou que está tudo certo. Toque de novo
 * (ou fora) fecha. Mesmo padrão do Painel do dono, para o app inteiro.
 */
@Composable
fun IconeBalao(info: String?, modifier: Modifier = Modifier, conteudo: @Composable () -> Unit) {
    if (info.isNullOrBlank()) { Box(modifier) { conteudo() }; return }
    var aberto by remember { mutableStateOf(false) }
    Box(modifier.clickable { aberto = !aberto }) {
        conteudo()
        if (aberto) Popup(alignment = Alignment.TopStart, offset = IntOffset(0, 64), onDismissRequest = { aberto = false }) {
            val (fundoB, textoB) = balaoCores()
            Text(
                info,
                color = textoB,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.widthIn(max = 260.dp)
                    .shadow(4.dp, RoundedCornerShape(8.dp)).background(fundoB, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
    }
}


/** v491 (plataforma v542) -- balões de todo o app: no claro fundo branco e letra preta;
 * no escuro o contrário (fundo preto e letra branca). Retorna (fundo, texto). */
@Composable
fun balaoCores(): Pair<Color, Color> {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (dark) Color(0xFF0B0C0B) to Color.White else Color.White to Color(0xFF111111)
}

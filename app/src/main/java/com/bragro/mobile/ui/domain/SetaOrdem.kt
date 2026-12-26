package com.bragro.mobile.ui.domain

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/*
 * v582 (mockup aprovado, item 11) -- REGRA GERAL da ordem: uma setinha só por tela, na margem
 * direita (fora do bloco), com a ponta na altura da borda de cima do primeiro bloco.
 * ↓ = do mais novo para o mais antigo (ou Z-A); ↑ = o contrário (ou A-Z).
 */

/** Ordem escolhida em cada módulo (fica guardada no aparelho). true = ↓. */
@Composable
fun rememberOrdem(chave: String, padrao: Boolean = false): MutableState<Boolean> {
    val prefs = LocalContext.current.getSharedPreferences("bragro_ordem", android.content.Context.MODE_PRIVATE)
    val estado = remember(chave) { mutableStateOf(prefs.getBoolean(chave, padrao)) }
    return remember(chave) {
        object : MutableState<Boolean> {
            override var value: Boolean
                get() = estado.value
                set(v) { estado.value = v; prefs.edit().putBoolean(chave, v).apply() }
            override fun component1() = value
            override fun component2(): (Boolean) -> Unit = { value = it }
        }
    }
}

/** Chame logo ANTES do primeiro bloco, dentro do mesmo item da lista: não ocupa altura. */
@Composable
fun SetaOrdem(desc: Boolean, abaixo: Boolean = false, onTrocar: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(0.dp)) {
        Box(
            Modifier.align(Alignment.TopEnd)
                .wrapContentSize(Alignment.TopEnd, unbounded = true)
                .offset(x = 18.dp, y = if (abaixo) 13.dp else (-3).dp) // abaixo = fim do item de cima (16 dp entre os dois)
                .requiredSize(width = 18.dp, height = 40.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onTrocar),
            contentAlignment = Alignment.TopCenter,
        ) {
            IconeNegrito(
                if (desc) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                contentDescription = if (desc) "Ordem: do mais novo para o mais antigo. Tocar inverte." else "Ordem: do mais antigo para o mais novo. Tocar inverte.",
                tint = MaterialTheme.colorScheme.onSurface,
                size = 16.dp,
            )
        }
    }
}

/** Bloco da lista com a seta, quando ele é o primeiro. */
@Composable
fun ComSeta(primeiro: Boolean, ordem: MutableState<Boolean>, conteudo: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Column(Modifier.fillMaxWidth()) {
        if (primeiro) SetaOrdem(ordem.value) { ordem.value = !ordem.value }
        conteudo()
    }
}

/** "Talhão 3" antes de "Talhão 10": números comparados como número. */
fun chaveNatural(s: String?): String = Regex("\\d+").replace(normalizarTexto(s.orEmpty())) { it.value.padStart(8, '0') }

/** Lista em ordem de nome (A-Z) ou ao contrário. */
fun <T> List<T>.porNome(desc: Boolean, nome: (T) -> String?): List<T> = sortedBy { chaveNatural(nome(it)) }.let { if (desc) it.reversed() else it }
/** Lista por data ISO: ↓ do mais novo para o mais antigo. */
fun <T> List<T>.porData(desc: Boolean, data: (T) -> String?): List<T> = sortedBy { data(it).orEmpty() }.let { if (desc) it.reversed() else it }

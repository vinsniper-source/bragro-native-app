package com.bragro.mobile.ui.domain

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * v467 (mockup v496 aprovado) -- barra de ações do app: um bloco de categoria por linha,
 * ocupando a metade esquerda; ao tocar, a lista do bloco abre na metade direita, ao lado
 * dele (sem empurrar os outros blocos). O ＋ e o Copiar continuam no cabeçalho do módulo.
 * Dentro da lista, LabeledIconButton/ModuleIconButton viram linhas (ícone + nome).
 */
val LocalModoLista = compositionLocalOf { false }
val LocalFecharLista = compositionLocalOf<() -> Unit> { {} }

private val ALTURA_BLOCO = 38.dp // v469 (mockup v498, item 4) -- blocos mais baixos
private val ESPACO_BLOCO = 8.dp

private fun iconeCategoria(titulo: String): ImageVector = when (titulo.lowercase()) {
    "dados" -> Icons.Outlined.Storage
    "operações", "operacoes", "ferramentas" -> Icons.Outlined.Build
    "arquivos" -> Icons.Outlined.Folder
    "filtros", "consultar" -> Icons.Outlined.FilterAlt
    "visão", "visao" -> Icons.Outlined.Visibility
    "exibir" -> Icons.Outlined.DesktopWindows
    else -> Icons.Outlined.Apps
}

@Composable
fun BarraCategoriasLista(
    titulos: List<String>,
    modifier: Modifier = Modifier,
    avisos: List<Int> = emptyList(),
    /** v469 (mockup v498, item 5) -- true: aviso de pendência (laranja); false: informação (verde). */
    avisoLaranja: Boolean = false,
    conteudo: @Composable (Int) -> Unit,
) {
    var aberta by remember { mutableStateOf<Int?>(null) }
    val verde = MaterialTheme.colorScheme.primary
    val texto = MaterialTheme.colorScheme.onSurface
    val borda = MaterialTheme.colorScheme.outlineVariant
    val fundo = MaterialTheme.colorScheme.surface
    val forma = RoundedCornerShape(8.dp)
    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(0.5f).padding(end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(ESPACO_BLOCO),
        ) {
            titulos.forEachIndexed { i, t ->
                val on = aberta == i
                val n = avisos.getOrNull(i) ?: 0
                // v469 (mockup v498, item 5) -- com aviso, o bloco inteiro fica na cor do aviso.
                val corAviso = if (n > 0) (if (avisoLaranja) corAtencao() else verde) else null
                val cor = corAviso ?: if (on) verde else texto
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ALTURA_BLOCO)
                        .clip(forma)
                        .background(fundo)
                        .border(1.dp, corAviso ?: if (on) verde else borda, forma)
                        .clickable { aberta = if (on) null else i },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(iconeCategoria(t), contentDescription = null, tint = cor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(t, color = cor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    // contador ao lado do nome, só o número (sem bolinha)
                    if (n > 0) Text(" $n", color = cor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        val i = aberta
        if (i != null && i in titulos.indices) {
            Column(modifier = Modifier.align(Alignment.TopEnd).fillMaxWidth(0.5f).padding(start = 4.dp)) {
                Spacer(Modifier.height((ALTURA_BLOCO + ESPACO_BLOCO) * i))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .background(fundo)
                        .border(1.dp, borda, RoundedCornerShape(10.dp))
                        .padding(4.dp),
                ) {
                    CompositionLocalProvider(LocalModoLista provides true, LocalFecharLista provides { aberta = null }) {
                        conteudo(i)
                    }
                }
            }
        }
    }
}

/** Linha da lista (ícone + nome) usada pelos botões quando estão dentro de [BarraCategoriasLista]. */
@Composable
fun ItemLista(icon: ImageVector, label: String, badge: Int = 0, onClick: () -> Unit) {
    val fechar = LocalFecharLista.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable { fechar(); onClick() }
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        if (badge > 0) Text("$badge", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
    }
}

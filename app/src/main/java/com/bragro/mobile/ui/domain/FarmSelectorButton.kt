package com.bragro.mobile.ui.domain

import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.heightIn

import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.DropdownMenu
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bragro.mobile.data.local.FarmEntity
import com.bragro.mobile.data.repo.ConfigRepository

/**
 * Botao de filtro global de fazenda -- equivalente ao FarmSelector do site
 * (cabecalho), ver comentario completo em FarmSelection.kt. Reutilizado no
 * topo de Inicio e de cada tela de modulo. So aparece quando ha pelo menos
 * uma fazenda cadastrada (senao nao ha o que filtrar).
 *
 * asPill=true -- pedido do usuário ("substitua os ícones fazenda, safra e
 * cultura por esses filtros da plataforma"): visual tipo "chip" com o VALOR
 * atual escrito por extenso ("Todas as fazendas"/nome da fazenda) + seta,
 * igual ao FarmSelector do cabeçalho web (topbar.tsx) -- em vez do ícone +
 * rótulo fixo "Fazenda" (showLabel=true, mantido intacto pra quem ainda usa
 * esse visual, ex. TopAppBar de outros módulos). onChanged é chamado depois
 * de escolher uma fazenda -- quem usa a pill (Início) passa aqui o callback
 * que refaz o fetch do Canvas já filtrado (ver HomeViewModel.onFiltroGlobalChanged).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FarmSelectorButton(showLabel: Boolean = false, asPill: Boolean = false, emBloco: Boolean = false, onChanged: () -> Unit = {}) {
    val context = LocalContext.current
    // Reativo (Flow/collectAsState), nao mais LaunchedEffect(Unit) + fetch
    // unico -- BUG real corrigido (pedido do usuario: "as listas suspensas
    // de todo app continuam desatualizadas, ainda ha fazendas que ja
    // exclui"): a leitura unica so pegava o que o Room tinha NAQUELE
    // instante e nunca mais recarregava sozinha, mesmo com o bootstrap em
    // segundo plano atualizando a tabela pouco depois. Ver comentario
    // completo em Daos.kt (FarmDao.observeAll).
    val farms by remember { ConfigRepository(context).observeFarms() }.collectAsState(initial = emptyList())
    var menuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { FarmSelection.load(context) }

    if (farms.isEmpty()) return

    val selected = FarmSelection.selected.value

    // LocationOn (pino de mapa), nao um icone de trator -- "Frota" ja usa
    // trator no menu/bottom nav (pedido do usuario: "troque o icone fazenda
    // por um mais relevante"); pino de local combina melhor com "escolher
    // uma fazenda", sem confundir com o modulo de frota.
    // Verde sempre -- pedido do usuario ("nos modulos coloque a cor verde no
    // icone fazenda"): antes so ficava verde (primary) com uma fazenda
    // filtrada selecionada; em "Todas as fazendas" (selected == null) caia
    // pra LocalContentColor (neutro), o que deixava o icone sem cor de
    // destaque na maior parte do tempo (estado padrao, sem filtro).
    if (emBloco) {
        BlocoFiltro(selected?.let { exibirTexto(it, true) } ?: "Fazendas", selected != null) { menuOpen = true }
    } else if (asPill) {
        Row(
            modifier = Modifier
                // widthIn(max=...) -- pedido do usuário ("limite a tela, não
                // deixe nenhum caractere passar do limite da tela"): sem
                // limite, um nome de fazenda longo media a Text no tamanho
                // intrínseco (1 linha) e empurrava a pill inteira pra fora
                // da tela em vez de truncar com "...". Aumentado de 160dp
                // pra 200dp e padding/fonte maiores -- pedido do usuário
                // ("acrescente tamanho do campo fazenda da lista suspensa da
                // página principal do app"): só este pill (Início), não o
                // de Safra/Cultura (GlobalFieldSelectorButton.kt).
                .widthIn(max = 200.dp)
                .clip(RoundedCornerShape(999.dp))
                // Preenchimento em vez de borda -- pedido do usuário ("tire
                // todas as bordas de todo app"); sem fundo a pill ficaria sem
                // nenhum contorno visível (mesmo erro já corrigido antes nos
                // Cards, ver AppCard.kt).
                // v272 (site v320) -- filtros sem contorno nem fundo.
                .clickable { menuOpen = true }
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // v281 (mockup v343) -- só "Fazendas", sem setinha.
            val corTracoFiltro = MaterialTheme.colorScheme.primary
            Text(
                selected?.let { com.bragro.mobile.ui.domain.exibirTexto(it, true) } ?: "Fazendas", // v399
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                modifier = Modifier.weight(1f, fill = false).drawBehind { if (selected != null) { val y = size.height + 3.dp.toPx(); drawLine(corTracoFiltro, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 2.dp.toPx()) } } /* v287 (mockup v365) -- traço verde; v427 -- só com escolha */.basicMarquee(),
            )
        }
    } else if (LocalModoLista.current) {
        // v468 (mockup v497, item 10) -- na lista da barra de categorias: ícone + nome.
        Row(
            // v478 (mockup 8) -- mesma coluna de ícone e mesmo recuo das outras linhas da lista (ItemLista).
            modifier = Modifier.fillMaxWidth().clickable { menuOpen = true }.heightIn(min = 30.dp).padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = if (selected != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.width(6.dp))
            Text("Fazenda", color = if (selected != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    } else if (showLabel) {
        Column(
            modifier = Modifier.clickable { menuOpen = true }.padding(horizontal = 6.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // v42 -- mesma regra do bloco Ações: ícone sempre na cor padrão;
            // com fazenda escolhida, só o rótulo fica em tom apagado.
            Icon(Icons.Outlined.LocationOn, contentDescription = "Filtrar por fazenda: ${selected ?: "todas"}", tint = MaterialTheme.colorScheme.onSurface)
            // v275 (mockup v330) -- só o ícone, sem o rótulo "Fazenda".
        }
    } else {
        IconButton(onClick = { menuOpen = true }) {
            Icon(Icons.Outlined.LocationOn, contentDescription = "Filtrar por fazenda: ${selected ?: "todas"}", tint = MaterialTheme.colorScheme.onSurface)
        }
    }
    com.bragro.mobile.ui.theme.MenuSuspenso(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
        BasicText(
            text = "Filtrar por fazenda",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium),
        )
        HorizontalDivider()
        DropdownMenuItem(
            text = { Text("Todas as fazendas", fontWeight = if (selected == null) FontWeight.Bold else FontWeight.Normal) },
            onClick = { FarmSelection.choose(context, null); menuOpen = false; onChanged() },
        )
        HorizontalDivider()
        farms.forEach { farm ->
            DropdownMenuItem(
                // maxLines/ellipsis -- achado de auditoria (nome de fazenda
                // pode ser bem mais longo que "Todas as fazendas" acima, sem
                // proteção nenhuma contra quebra de linha no menu).
                text = {
                    Text(
                        exibirTexto(farm.name, true),
                        fontWeight = if (selected == farm.name) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                onClick = { FarmSelection.choose(context, farm.name); menuOpen = false; onChanged() },
            )
        }
    }
}

/** v589 (mockup aprovado) -- filtro do Início num bloco interno, nome no centro; escolhido fica verde. */
@Composable
internal fun BlocoFiltro(texto: String, escolhido: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(9.dp)
    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxWidth().then(com.bragro.mobile.ui.theme.haloBloco(forma)).clip(forma).background(com.bragro.mobile.ui.theme.corDoNivel(1))
            .clickable { onClick() }.heightIn(min = 44.dp).padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(texto, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = if (escolhido) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
    }
}

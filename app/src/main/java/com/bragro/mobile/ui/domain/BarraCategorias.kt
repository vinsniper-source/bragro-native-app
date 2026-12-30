package com.bragro.mobile.ui.domain

import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.AddCircleOutline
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
import androidx.compose.foundation.layout.heightIn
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
import com.bragro.mobile.ui.theme.IconeForte as Icon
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
/** v478 (mockup 11) -- botão que abre o próprio menu (Período, Colunas, Filtros): não fecha a lista ao tocar. */
val LocalNaoFecharLista = compositionLocalOf { false }
/** v478 (mockup 6) -- lista aberta de um bloco com aviso laranja: item ativo e contador em laranja. */
val LocalListaLaranja = compositionLocalOf { false }
/** v488 (mockup aprovado, item 3) -- tom do aviso da categoria aberta (0 verde, 1 amarelo, 2 laranja). */
val LocalListaTom = compositionLocalOf<Int?> { null }

/** v488 -- cor do aviso: 0 verde (em dia), 1 amarelo (atenção), 2 laranja (desvio/erro). */
@Composable
fun corTomAviso(tom: Int): androidx.compose.ui.graphics.Color = when (tom) {
    2 -> corAtencao()
    1 -> com.bragro.mobile.ui.theme.corTomCampo(1).first
    else -> MaterialTheme.colorScheme.primary
}

private val ALTURA_BLOCO = 48.dp // v491 (plataforma v540) -- mesma altura do bloco de ícones // v469 (mockup v498, item 4) -- blocos mais baixos
@Suppress("unused") private val ESPACO_BLOCO = 10.dp // v481 (mockup aprovado) -- 12 dp entre os blocos de categorias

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
    /** v488 (mockup aprovado, item 3) -- tom por categoria (0 verde, 1 amarelo, 2 laranja); null = padrão. */
    tons: List<Int?> = emptyList(),
    /** v591 -- botão amarelo "Lançar" no fim da linha. */
    onLancar: (() -> Unit)? = null,
    conteudo: @Composable (Int) -> Unit,
) {
    var aberta by remember { mutableStateOf<Int?>(null) }
    // v591 (mockup aprovado, barra B) -- cada grupo é um quadrado com o desenho (segurar mostra o nome) e o Lançar
    // em amarelo; a lista abre embaixo, na largura toda.
    val c = com.bragro.mobile.ui.theme.cores()
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            titulos.forEachIndexed { i, t ->
                val on = aberta == i
                val n = avisos.getOrNull(i) ?: 0
                val cor = if (on) com.bragro.mobile.ui.theme.LetraAmarelo else c.texto
                Row(
                    modifier = (if (onLancar != null) Modifier.width(if (n > 0) 66.dp else 48.dp) else Modifier.weight(1f)).height(ALTURA_BLOCO).clip(RoundedCornerShape(15.dp))
                        .background(if (on) com.bragro.mobile.ui.theme.AmareloAtencao else c.principal)
                        .clickable(onClickLabel = t) { aberta = if (on) null else i }.padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(iconeCategoria(t), contentDescription = t, tint = cor, modifier = Modifier.size(20.dp))
                    if (onLancar == null) { Spacer(Modifier.width(6.dp)); Text(t, color = cor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    if (n > 0) Text(" $n", color = if (on) cor else if (c.escuro) androidx.compose.ui.graphics.Color(0xFFFFD978) else androidx.compose.ui.graphics.Color(0xFF8F3F05), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold)
                }
            }
            if (onLancar != null) Row(
                Modifier.weight(1f).height(ALTURA_BLOCO).clip(RoundedCornerShape(15.dp)).background(com.bragro.mobile.ui.theme.AmareloAtencao).clickable { onLancar() },
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(androidx.compose.material.icons.Icons.Outlined.AddCircleOutline, contentDescription = null, tint = com.bragro.mobile.ui.theme.LetraAmarelo, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                com.bragro.mobile.ui.i18n.Text("Lançar", color = com.bragro.mobile.ui.theme.LetraAmarelo, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.ExtraBold)
            }
        }
        val i = aberta
        if (i != null && i in titulos.indices) {
            Spacer(Modifier.height(6.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.apoio).border(2.dp, c.principal, RoundedCornerShape(18.dp)).padding(7.dp)) {
                val temAviso = (avisos.getOrNull(i) ?: 0) > 0
                val tomAberta = if (temAviso) (tons.getOrNull(i) ?: if (avisoLaranja) 2 else 0) else null
                Text(titulos[i], style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(start = 6.dp, top = 2.dp, bottom = 4.dp))
                CompositionLocalProvider(LocalModoLista provides true, LocalFecharLista provides { aberta = null }, LocalListaLaranja provides (tomAberta == 2), LocalListaTom provides tomAberta) { conteudo(i) }
            }
        }
    }
}

/** v591 -- visões à mostra, 3 por linha; a escolhida cheia. */
@Composable
fun AbasVisao(itens: List<Pair<String, String>>, escolhida: String, onEscolher: (String) -> Unit) {
    val c = com.bragro.mobile.ui.theme.cores()
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.apoio).padding(4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        itens.chunked(3).forEach { linha ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                linha.forEach { (id, nome) ->
                    val on = id == escolhida
                    Box(Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(12.dp)).then(if (on) Modifier.background(c.principal) else Modifier).clickable { onEscolher(id) }.padding(horizontal = 3.dp), contentAlignment = Alignment.Center) {
                        com.bragro.mobile.ui.i18n.Text(nome, color = if (on) c.texto else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 2)
                    }
                }
                repeat(3 - linha.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Linha da lista (ícone + nome) usada pelos botões quando estão dentro de [BarraCategoriasLista]. */
@Composable
fun ItemLista(icon: ImageVector, label: String, badge: Int = 0, active: Boolean = false, onClick: () -> Unit) {
    val fecharLista = LocalFecharLista.current
    val manter = LocalNaoFecharLista.current
    val fechar: () -> Unit = { if (!manter) fecharLista() }
    // v470 (mockup v499, item 2) -- item escolhido fica verde; tocar de novo volta à cor do texto.
    var marcado by androidx.compose.runtime.saveable.rememberSaveable(label) { mutableStateOf(false) }
    val ligado = active || marcado
    // v488 (mockup aprovado, item 3) -- na lista, o item com aviso fica com ícone, nome e contador
    // na cor da categoria; sem aviso, cor normal.
    val tom = LocalListaTom.current
    val corTom = tom?.let { corTomAviso(it) }
    val corLigado = corTom ?: MaterialTheme.colorScheme.primary
    val cor = when {
        ligado -> com.bragro.mobile.ui.theme.LetraAmarelo
        badge > 0 && corTom != null -> corTom
        else -> MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .then(if (ligado) Modifier.background(com.bragro.mobile.ui.theme.AmareloAtencao) else Modifier)
            .clickable {
                fechar()
                when {
                    manter -> onClick() // abre o menu sempre (o estado ativo vem do filtro)
                    active -> onClick() // estado controlado pela tela (ex.: Registros aberto/fechado)
                    marcado -> marcado = false
                    else -> { marcado = true; onClick() }
                }
            }
            .heightIn(min = 46.dp)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // v591 (mockup aprovado, item 6) -- desenho num quadrado, nome maior e a escolhida em amarelo com ✓.
        val cc = com.bragro.mobile.ui.theme.cores()
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(if (ligado) com.bragro.mobile.ui.theme.LetraAmarelo.copy(alpha = 0.13f) else cc.quadro), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = if (ligado) com.bragro.mobile.ui.theme.LetraAmarelo else cc.texto, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(label, color = cor, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = androidx.compose.ui.unit.TextUnit(18f, androidx.compose.ui.unit.TextUnitType.Sp), platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)), fontWeight = FontWeight.SemiBold, maxLines = 2, modifier = Modifier.weight(1f))
        if (badge > 0) Text("$badge", color = if (ligado) cor else corLigado, fontWeight = FontWeight.ExtraBold)
        if (ligado) { Spacer(Modifier.width(6.dp)); Icon(androidx.compose.material.icons.Icons.Outlined.CheckCircle, contentDescription = "Ligado", tint = cor, modifier = Modifier.size(20.dp)) }
    }
}

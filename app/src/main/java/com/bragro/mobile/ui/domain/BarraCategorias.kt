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
private val ESPACO_BLOCO = 10.dp // v481 (mockup aprovado) -- 12 dp entre os blocos de categorias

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
    conteudo: @Composable (Int) -> Unit,
) {
    var aberta by remember { mutableStateOf<Int?>(null) }
    val verde = MaterialTheme.colorScheme.primary
    val texto = MaterialTheme.colorScheme.onSurface
    // v474 (mockup aprovado) -- sem borda cinza; bloco no tom da plataforma com sombra suave no claro.
    val borda = androidx.compose.ui.graphics.Color.Transparent
    val fundo = com.bragro.mobile.ui.theme.blocoCor()
    val forma = RoundedCornerShape(8.dp)
    // v470 (mockup v500 aprovado) -- os blocos numa linha só, com a mesma largura; a lista abre
    // logo abaixo do bloco tocado, com a largura dele. Com aviso, só a borda e o número mudam de cor.
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ESPACO_BLOCO)) {
            titulos.forEachIndexed { i, t ->
                val on = aberta == i
                val n = avisos.getOrNull(i) ?: 0
                // v488 (mockup aprovado, item 3) -- todas as categorias com aviso no mesmo formato
                // (borda, ícone, nome e contador); só a cor muda conforme o aviso.
                val tomI = tons.getOrNull(i) ?: if (avisoLaranja) 2 else 0
                val corAviso = if (n > 0) corTomAviso(tomI) else null
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(ALTURA_BLOCO)
                        .then(com.bragro.mobile.ui.theme.haloBloco(forma, if (on) 0 else if (n > 0) tomI else -1)) // v580 -- aviso muda a cor do próprio contorno (um só) // v492 -- relevo 3D (verde na aberta)
                        .clip(forma)
                        .background(if (on) com.bragro.mobile.ui.theme.corEscolhido().second else fundo) // v491 -- aberta em verde apagado
                        .clickable { aberta = if (on) null else i }
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // v478 (mockup 6) -- com aviso laranja, ícone, nome e contador ficam laranja.
                    val corTexto = corAviso ?: if (on) com.bragro.mobile.ui.theme.corEscolhido().first else texto
                    Icon(iconeCategoria(t), contentDescription = null, tint = corTexto, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(t, color = corTexto, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    // contador ao lado do nome, só o número (sem bolinha), na cor do aviso
                    if (n > 0) Text(" $n", color = corAviso ?: verde, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        val i = aberta
        if (i != null && i in titulos.indices) {
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ESPACO_BLOCO)) {
                titulos.indices.forEach { j ->
                    Box(Modifier.weight(1f)) {
                        if (j == i) Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(com.bragro.mobile.ui.theme.haloBloco(RoundedCornerShape(10.dp))) // v478 (mockup 13) -- lista suspensa com o mesmo halo discreto
                                .clip(RoundedCornerShape(10.dp))
                                .background(fundo)
                                .border(1.dp, borda, RoundedCornerShape(10.dp))
                                .padding(2.dp),
                        ) {
                            val temAviso = (avisos.getOrNull(i) ?: 0) > 0
                            val tomAberta = if (temAviso) (tons.getOrNull(i) ?: if (avisoLaranja) 2 else 0) else null
                            CompositionLocalProvider(LocalModoLista provides true, LocalFecharLista provides { aberta = null }, LocalListaLaranja provides (tomAberta == 2), LocalListaTom provides tomAberta) {
                                conteudo(i)
                            }
                        }
                    }
                }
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
        badge > 0 && corTom != null -> corTom
        ligado -> corLigado
        else -> MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable {
                fechar()
                when {
                    manter -> onClick() // abre o menu sempre (o estado ativo vem do filtro)
                    active -> onClick() // estado controlado pela tela (ex.: Registros aberto/fechado)
                    marcado -> marcado = false
                    else -> { marcado = true; onClick() }
                }
            }
            .heightIn(min = 34.dp) // v471 (mockup v502, c) -- ícone e nome na mesma altura
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = cor, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(9.dp)) // v580 -- mais respiro entre o ícone e o nome
        Text(label, color = cor, style = MaterialTheme.typography.bodySmall.copy(lineHeight = androidx.compose.ui.unit.TextUnit(14f, androidx.compose.ui.unit.TextUnitType.Sp), platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)), fontWeight = if (ligado) FontWeight.SemiBold else null, maxLines = 2, modifier = Modifier.weight(1f))
        if (badge > 0) Text("$badge", color = corLigado, fontWeight = FontWeight.ExtraBold)
    }
}

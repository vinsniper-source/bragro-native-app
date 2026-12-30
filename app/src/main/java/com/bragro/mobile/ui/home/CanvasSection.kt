package com.bragro.mobile.ui.home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material3.CardDefaults
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.outlined.Close
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bragro.mobile.data.model.CanvasFazendaCardData
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.BrBlue
import com.bragro.mobile.ui.theme.BrGreen
import com.bragro.mobile.ui.theme.BrYellow
import java.text.NumberFormat
import java.util.Locale

// Réplica mobile do "Canvas da fazenda" (ver components/canvas/canvas-view.tsx
// no site) -- pedido do usuário ("implemente nessa sequência no app
// nativo... a mesma sequência da plataforma"): cada fazenda é um círculo
// (tamanho pela área, cor pelo status de desvio custo planejado x
// realizado); tocar numa mostra o "fluxo" de custo por categoria como barra
// empilhada, igual ao site.

// Virou @Composable (não mais função pura) -- pedido do usuário ("coloque
// as cores das fontes preto/branco modo claro/escuro"): "ok" usava BrGreen
// cru como cor de TEXTO (nome da fazenda dentro do círculo), que fica com
// contraste muito baixo no modo Escuro (verde escuro sobre fundo quase-
// preto). MaterialTheme.colorScheme.primary já resolve certo pros dois
// temas (ver Theme.kt).
@Composable
private fun statusColor(status: String): Color = when (status) {
    "ok" -> MaterialTheme.colorScheme.primary
    "alerta" -> BrYellow
    "risco" -> com.bragro.mobile.ui.theme.BrOrange
    else -> MaterialTheme.colorScheme.onSurface // "semdado" (v589 -- sem cinza)
}

private fun statusLabel(status: String): String = when (status) {
    "ok" -> "Dentro do planejado"
    "alerta" -> "Atenção: custo se afastando do planejado"
    "risco" -> "Fora do planejado"
    else -> "Sem lançamentos nesta safra"
}

private val ESTAGIO_LABEL: Map<String, String> = mapOf(
    "plantio" to "Plantio",
    "vegetativo" to "Vegetativo",
    "colheita" to "Colheita",
    "indefinido" to "Sem operação de safra na janela",
)

private val JANELAS_CANVAS = listOf(30, 60, 90, 180)

/** Estágio da safra + seletor de janela (30/60/90/180d) + sugestão
 * adaptativa, unidos num card só -- pedido do usuário ("junte estagio e
 * sugestao num bloco só, sem repetir a fase"), mesmo ajuste feito no site
 * (ver dashboard/page.tsx). Antes eram 2 blocos separados e a sugestão
 * repetia o nome da fase que já aparecia no rótulo de estágio (ex.: rótulo
 * "Vegetativo" + sugestão "Fase vegetativa: bom momento..."). Cada metade
 * ainda liga/desliga pelo próprio toggle de permissão (mostrarEstagio/
 * mostrarSugestao) -- só o Card em volta é compartilhado quando os dois
 * estão ligados. "Ver por operação" (link pro módulo de Operações
 * agrupadas) não tem equivalente no app ainda -- omitido em vez de virar
 * um link quebrado. */
@Composable
fun EstagioSugestaoCard(
    estagio: String,
    mostrarEstagio: Boolean,
    janelaAtual: Int,
    onJanelaChange: (Int) -> Unit,
    mostrarSugestao: Boolean,
    onOpenDomain: (String) -> Unit,
) {
    val sugestao = if (mostrarSugestao) ESTAGIO_SUGESTAO[estagio] else null
    if (!mostrarEstagio && sugestao == null) return
    Card(modifier = Modifier.fillMaxWidth()) {
        Column {
            if (mostrarEstagio) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Estágio da safra na janela: ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(ESTAGIO_LABEL[estagio] ?: estagio, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        JANELAS_CANVAS.forEach { dias ->
                            val ativo = dias == janelaAtual
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (ativo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { onJanelaChange(dias) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    "${dias}d",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = if (ativo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            if (sugestao != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { m -> if (sugestao.domainId != null) m.clickable { onOpenDomain(sugestao.domainId) } else m }
                        .padding(horizontal = 12.dp, vertical = if (mostrarEstagio) 8.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(sugestao.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(sugestao.texto, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    if (sugestao.domainId != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(com.bragro.mobile.ui.domain.exibirTexto(sugestao.label), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

private fun tendenciaSeta(t: String?): String? = when (t) {
    "melhorando" -> "↓"
    "piorando" -> "↑"
    "estavel" -> null // seta só aparece pra desvios não-estáveis, igual ao site
    else -> null
}

private val BREAKDOWN_COLORS = CORES_CATEGORIA // v586

private val moneyFmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
private fun formatMoney(v: Double): String = com.bragro.mobile.ui.i18n.MoedaApp.formatar(v)

// Texto do rótulo abaixo da área do círculo quando areaFiltroHa != null --
// espelho exato de labelFiltro() em canvas-view.tsx (site), mesmo pedido do
// usuário: primeiro anotou "CULTURA" na screenshot do Dashboard ao lado do
// texto "da safra selecionada" (fix: refletir qual filtro está ativo), e
// depois pediu explicitamente "onde está escrito dentro do círculo 'da
// cultura selecionada' troque pelo nome da cultura, no caso sorgo" -- agora
// mostra o valor de fato selecionado (ex.: "Sorgo"), não uma frase genérica.
private fun labelFiltro(safra: String?, cultura: String?): String = when {
    !safra.isNullOrBlank() && !cultura.isNullOrBlank() -> "$safra · $cultura"
    !safra.isNullOrBlank() -> safra
    !cultura.isNullOrBlank() -> cultura
    else -> ""
}

/** Fileira de círculos (um por fazenda), rolável horizontalmente -- o site
 * usa flex-wrap centralizado; num celular estreito, rolagem horizontal cabe
 * melhor que quebrar linha (círculos ficariam pequenos demais). Tocar num
 * círculo seleciona a fazenda (mesmo clique do site, abre o card de detalhe
 * logo abaixo). */
// Deep link do Google Earth Web pro ponto da fazenda -- mesmo padrão já
// usado em FieldviewScreen.kt (câmera a ~1000m de altitude, olhando reto
// pra baixo). Sem lat/lon cadastrada (fazenda ainda sem localização em
// Base de Dados), cai pra busca por texto do nome da fazenda.
private fun googleEarthUrl(lat: Double?, lon: Double?, fallbackQuery: String): String =
    if (lat != null && lon != null) "https://earth.google.com/web/@$lat,$lon,1000a,1000d,35y,0h,0t,0r"
    else "https://earth.google.com/web/search/${Uri.encode(fallbackQuery)}"

// Foto de satélite estática via Esri World Imagery -- endpoint público
// "export" da ArcGIS Online, SEM chave de API (ao contrário de Google
// Static Maps/Mapbox, descartados de propósito no projeto todo por
// exigirem cadastro/cobrança -- ver comentário do osmdroid em
// build.gradle.kts). delta=0.006 graus (~650m) dá um recorte que mostra a
// fazenda com contexto ao redor, sem zoom excessivo nem de menos.
internal fun esriSatelliteUrl(lat: Double, lon: Double, delta: Double = 0.006): String {
    // Proxy do site (Mapbox, chave só no servidor) -- sem Esri.
    return "${com.bragro.mobile.BuildConfig.API_BASE_URL}/api/public/satellite?lat=$lat&lng=$lon"
}

/** v590 (mockup aprovado) -- Custos num bloco só: total, categorias em cascata e o custo por hectare separado, no pé. */
@Composable
fun CustosCorpo(fazenda: CanvasFazendaCardData) {
    val custos = custosDe(fazenda)
    val cs = com.bragro.mobile.ui.domain.exibirTexto(listOfNotNull(fazenda.nome, fazenda.culturaAtual, fazenda.safraAtual).joinToString(" · "))
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(cs, fontSize = 13.5.sp, lineHeight = 17.sp)
        Text("Total lançado no Financeiro", fontSize = 15.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold)
        NumeroInicio(formatMoney(custos.sumOf { it.valor }), 33f)
        if (fazenda.tendencia != null) Text(
            when (fazenda.tendencia) { "melhorando" -> "Aproximando do planejado"; "piorando" -> "Afastando do planejado"; else -> "Estável em relação ao período anterior" },
            fontSize = 13.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold, color = if (fazenda.tendencia == "piorando") corNumeroInicio() else MaterialTheme.colorScheme.onSurface,
        )
    }
    if (custos.isNotEmpty()) Cascata(custos.map { it.categoria to it.valor }) else Text("Sem custos lançados nesse período.", fontSize = 14.sp)
    androidx.compose.material3.HorizontalDivider(color = com.bragro.mobile.ui.theme.cores().quadro)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Custo médio por hectare nas operações de safra", fontSize = 14.5.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        NumeroInicio(fazenda.custoHaMedio?.let { formatMoney(it) } ?: "—", 22f)
    }
}

/** v590 -- Vendas: uma parte ao lado da outra, com a barra da participação. */
@Composable
fun VendasCorpo(itens: List<Pair<String, Double>>) {
    val total = itens.sumOf { it.second }.takeIf { it > 0 } ?: 1.0
    val cor = corBarraVendas()
    itens.chunked(2).forEach { par ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            par.forEach { (n, v) ->
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(com.bragro.mobile.ui.domain.exibirTexto(n), fontSize = 15.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold)
                    NumeroInicio(formatMoney(v), 22f)
                    BarraParte((v / total).toFloat(), cor = cor)
                }
            }
        }
    }
}

@Composable
private fun PecaValor(icone: ImageVector, nome: String, direita: String?, valor: String, tamanho: Float, modifier: Modifier = Modifier, rodape: String? = null, barra: (@Composable () -> Unit)? = null) {
    val c = com.bragro.mobile.ui.theme.cores()
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.principal).padding(horizontal = 12.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            com.bragro.mobile.ui.domain.QuadroIcone(icone, 34)
            Text(nome, fontSize = 14.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (direita != null) Text(direita, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        NumeroInicio(valor, tamanho)
        if (rodape != null) Text(rodape, fontSize = 13.sp, lineHeight = 17.sp)
        barra?.invoke()
    }
}

private fun pctTexto(p: Double) = if (p in 0.0001..0.99) "<1%" else "${Math.round(p)}%"

/** v591 (mockup aprovado, item 12) -- Custos aberto: total, cada categoria e o custo por hectare, cada um no seu bloco. */
@Composable
fun CustosAbertos(fazenda: CanvasFazendaCardData, onFechar: () -> Unit) = NoBlocoInicio("custos") {
    val custos = custosDe(fazenda).sortedByDescending { it.valor }
    val total = custos.sumOf { it.valor }
    val base = total.takeIf { it > 0 } ?: 1.0
    val deOnde = com.bragro.mobile.ui.domain.exibirTexto(listOfNotNull(fazenda.nome, fazenda.culturaAtual, fazenda.safraAtual).joinToString(" · "))
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PecaValor(com.bragro.mobile.ui.theme.TracoCampo.Wallet, "Custos", null, formatMoney(total), 28f, Modifier.clip(RoundedCornerShape(18.dp)).clickable(onClickLabel = "Fechar") { onFechar() }, rodape = if (custos.isEmpty()) "Sem custos lançados nesse período." else "Total lançado no Financeiro · $deOnde")
        var antes = 0.0
        custos.forEach { b ->
            val ini = antes / base
            antes += b.valor
            PecaValor(iconeDaCategoria(b.categoria), com.bragro.mobile.ui.domain.exibirTexto(b.categoria), pctTexto(b.valor / base * 100), formatMoney(b.valor), 21f) { BarraParte((b.valor / base).toFloat(), inicio = ini.toFloat()) }
        }
        PecaValor(com.bragro.mobile.ui.theme.TracoCampo.Ruler, "Custo médio por hectare nas operações de safra", null, fazenda.custoHaMedio?.let { formatMoney(it) } ?: "—", 21f,
            rodape = when (fazenda.tendencia) { "melhorando" -> "Aproximando do planejado"; "piorando" -> "Afastando do planejado"; "estavel" -> "Estável em relação ao período anterior"; else -> null })
    }
}

/** v591 -- Vendas aberto: um bloco para cada venda. */
@Composable
fun VendasAbertas(itens: List<Pair<String, Double>>, onFechar: () -> Unit) = NoBlocoInicio("vendas") {
    val base = itens.sumOf { it.second }.takeIf { it > 0 } ?: 1.0
    val cor = corBarraVendas()
    Column(Modifier.fillMaxWidth().clickable(interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null, onClickLabel = "Fechar") { onFechar() }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        itens.forEach { (n, v) -> PecaValor(iconeDaCategoria(n), com.bragro.mobile.ui.domain.exibirTexto(n), if (itens.size > 1) pctTexto(v / base * 100) + " do total" else null, formatMoney(v), 26f) { BarraParte((v / base).toFloat(), cor = cor) } }
    }
}

@Composable
internal fun corBarraVendas(): Color = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color.White else Color(0xFF14602A)

/**
 * v590 (mockup aprovado) -- Fazendas sem filtros: tocar na área mostra só aquela fazenda; "Ver todas as fazendas"
 * volta; tocar em "Soja 26/27" filtra por aquela cultura e safra.
 */
@Composable
fun FazendasCorpo(
    fazendas: List<CanvasFazendaCardData>, escolhida: String?, areaTotal: Double, totalFazendas: Int,
    safra: String?, cultura: String?, onEscolher: (String?) -> Unit, onCultura: (cultura: String?, safra: String?) -> Unit,
) {
    val lista = if (escolhida != null) fazendas.filter { it.nome == escolhida }.ifEmpty { fazendas } else fazendas
    fun ha(v: Double) = NumberFormat.getNumberInstance(Locale("pt", "BR")).apply { maximumFractionDigits = 1 }.format(v)
    fun areaDe(f: CanvasFazendaCardData) = f.areaFiltroHa ?: f.areaHa
    val soma = lista.sumOf { areaDe(it) }
    val todas = maxOf(if (escolhida == null) soma else areaTotal, lista.sumOf { it.areaHa }).takeIf { it > 0 } ?: 1.0
    val c = com.bragro.mobile.ui.theme.cores()
    val amarelo = com.bragro.mobile.ui.theme.AmareloAtencao
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        NumeroInicio(ha(soma), 40f)
        Text(" ha", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(if (escolhida != null) com.bragro.mobile.ui.domain.exibirTexto(escolhida, true) else if (lista.size == 1) "1 fazenda" else "${lista.size} fazendas", fontSize = 15.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
            Text(if (escolhida != null) "escolhida" else "todas escolhidas", fontSize = 13.5.sp, lineHeight = 17.sp)
        }
    }
    if (escolhida != null) {
        com.bragro.mobile.ui.login.BotaoGrande("Ver todas as fazendas", com.bragro.mobile.ui.theme.TracoCampo.MapIcon, Modifier.fillMaxWidth(), principal = true) { onEscolher(null) }
    } else if (lista.size > 1) Text("Toque na área para ver só aquela fazenda", fontSize = 14.sp, lineHeight = 18.sp)
    if (safra != null || cultura != null) Row(
        Modifier.clip(RoundedCornerShape(12.dp)).background(amarelo).clickable(onClickLabel = "Tirar o filtro") { onCultura(null, null) }.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        val l = com.bragro.mobile.ui.theme.LetraAmarelo
        Text(com.bragro.mobile.ui.domain.exibirTexto(listOfNotNull(cultura, safra).joinToString(" ")), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = l)
        com.bragro.mobile.ui.domain.IconeNegrito(androidx.compose.material.icons.Icons.Outlined.Close, contentDescription = "Tirar o filtro", tint = l, size = 16.dp)
    }
    if (lista.isEmpty()) Text("Nenhuma fazenda ativa cadastrada ainda.", fontSize = 14.sp)
    val fundo = if (c.escuro) c.apoio else Color.White.copy(alpha = 0.62f)
    // v591 (mockup aprovado, item 11) -- quanto mais fazendas, menores os quadros: até 4 com foto grande, de 5 a 8
    // dois por linha, mais que isso três por linha.
    if (escolhida == null && lista.size > 4) {
        val porLinha = if (lista.size > 8) 3 else 2
        lista.chunked(porLinha).forEach { linha ->
            Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                linha.forEach { f ->
                    val foto = if (f.latitude != null && f.longitude != null) esriSatelliteUrl(f.latitude, f.longitude) else null
                    val alt = if (porLinha == 3) 42.dp else 64.dp
                    Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(14.dp)).background(fundo).clickable(onClickLabel = "Ver só esta fazenda") { onEscolher(f.nome) }) {
                        if (foto != null) AsyncImage(model = foto, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(alt).background(c.quadro))
                        else Box(Modifier.fillMaxWidth().height(alt).background(c.quadro), contentAlignment = Alignment.Center) { com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.theme.TracoCampo.MapIcon, contentDescription = null, tint = c.texto, size = 20.dp) }
                        Column(Modifier.padding(horizontal = 8.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(com.bragro.mobile.ui.domain.exibirTexto(f.nome, true), fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold)
                            NumeroInicio(ha(areaDe(f)) + " ha", if (porLinha == 3) 15f else 18f)
                            Text("${Math.round(areaDe(f) / todas * 100)}% da área", fontSize = 12.sp, lineHeight = 15.sp)
                        }
                    }
                }
                repeat(porLinha - linha.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    } else lista.forEach { f ->
        val foto = if (f.latitude != null && f.longitude != null) esriSatelliteUrl(f.latitude, f.longitude) else null
        val pct = areaDe(f) / todas
        val pilula: @Composable () -> Unit = {
            val rot = listOfNotNull(f.culturaAtual, f.safraAtual).joinToString(" ")
            if (rot.isNotBlank()) Row(
                Modifier.clip(RoundedCornerShape(10.dp)).background(if (c.escuro) c.quadro else c.principal).clickable(onClickLabel = "Filtrar por $rot") { onCultura(f.culturaAtual, f.safraAtual) }.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.theme.TracoCampo.Sprout, contentDescription = null, tint = c.texto, size = 15.dp)
                Text(com.bragro.mobile.ui.domain.exibirTexto(rot), fontSize = 13.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        val semFoto: @Composable (Modifier) -> Unit = { m ->
            Box(m.background(c.quadro), contentAlignment = Alignment.Center) { com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.theme.TracoCampo.MapIcon, contentDescription = null, tint = c.texto, size = 26.dp) }
        }
        val situacao: @Composable () -> Unit = {
            if (f.status == "alerta" || f.status == "risco") Text(statusLabel(f.status), fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold, color = corNumeroInicio())
        }
        if (escolhida != null) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(fundo).border(3.dp, amarelo, RoundedCornerShape(18.dp))) {
            if (foto != null) AsyncImage(model = foto, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(158.dp)) else semFoto(Modifier.fillMaxWidth().height(110.dp))
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(com.bragro.mobile.ui.domain.exibirTexto(f.nome, true), fontSize = 17.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    pilula()
                }
                BarraParte(pct.toFloat())
                Text("${Math.round(pct * 100)}% da área total de ${ha(todas)} ha", fontSize = 13.5.sp)
                situacao()
            }
        } else Row(
            Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min).heightIn(min = 76.dp).clip(RoundedCornerShape(16.dp)).background(fundo)
                .then(if (totalFazendas > 1) Modifier.clickable(onClickLabel = "Ver só esta fazenda") { onEscolher(f.nome) } else Modifier),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (foto != null) Box(Modifier.width(84.dp).fillMaxHeight().background(c.quadro)) { AsyncImage(model = foto, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize()) } else semFoto(Modifier.width(84.dp).fillMaxHeight())
            Column(Modifier.weight(1f).padding(horizontal = 11.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(com.bragro.mobile.ui.domain.exibirTexto(f.nome, true), fontSize = 15.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
                pilula()
                situacao()
            }
            Column(Modifier.padding(end = 12.dp), horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.Bottom) { NumeroInicio(ha(areaDe(f)), 23f); Text(" ha", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 3.dp)) }
                Text("${Math.round(pct * 100)}% da área", fontSize = 13.sp, lineHeight = 16.sp)
            }
        }
    }
}

internal fun custosDe(f: CanvasFazendaCardData) = f.breakdown.filter { it.grupo == "custo" }
internal fun vendasDe(f: CanvasFazendaCardData) = f.breakdown.filter { it.grupo != "custo" }

/** "VENDA DE SAFRA" -> "SAFRA" (o bloco já se chama Vendas). */
internal fun nomeDaVenda(categoria: String) = categoria.replace(Regex("^venda(s)? (de |da |do )?", RegexOption.IGNORE_CASE), "")

private data class Sugestao(val texto: String, val domainId: String?, val label: String, val icon: ImageVector)

// Texto sem repetir o nome da fase -- pedido do usuário ("junte estagio e
// sugestao num bloco só, sem repetir a fase"), mesmo critério do site (ver
// ESTAGIO_SUGESTAO em dashboard/page.tsx). "indefinido" saiu do mapa -- sem
// operação de safra lançada, a dica seria só mais uma repetição do próprio
// rótulo de estágio (ver EstagioSugestaoCard acima), sem nenhuma ação nova.
private val ESTAGIO_SUGESTAO: Map<String, Sugestao> = mapOf(
    "plantio" to Sugestao("Registre cada operação ao plantar.", "safra", "Ir para Safra", com.bragro.mobile.ui.domain.IconesVazados.Grass),
    "vegetativo" to Sugestao("Hora de monitorar pragas e receituários.", "pragas", "Ir para Pragas", com.bragro.mobile.ui.domain.IconesVazados.BugReport),
    "colheita" to Sugestao("Registre romaneios e a produtividade realizada.", "colheita", "Ir para Colheita", com.bragro.mobile.ui.domain.IconesVazados.Trigo),
)

/** R$ 00.000,00 -- v17. */
private fun fmtBrlCanvas(v: Double): String =
    com.bragro.mobile.ui.i18n.MoedaApp.formatar(v).replace('\u00A0', ' ')


/** v474 (mockup aprovado) -- "cartão" sem fundo, borda nem sombra: só agrupa o
 *  conteúdo dentro do bloco de fora (evita a caixa clara com sombra dupla). */
@Composable
private fun CartaoPlano(contentColor: Color = Color.Unspecified, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    val cor = if (contentColor == Color.Unspecified) androidx.compose.material3.LocalContentColor.current else contentColor
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides cor) {
        androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

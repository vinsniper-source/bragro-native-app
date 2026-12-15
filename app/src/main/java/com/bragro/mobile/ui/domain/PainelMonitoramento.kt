package com.bragro.mobile.ui.domain

import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.i18n.Idioma
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bragro.mobile.data.model.ColumnConfig
import com.bragro.mobile.ui.theme.BrOrange
import java.text.NumberFormat
import java.util.Locale

/*
 * Painel de monitoramento + faixas "PAINEL / AÇÕES / REGISTROS" -- espelho
 * da plataforma (module-panel.tsx / module-panel.ts / acoes-bloco.tsx),
 * adaptado ao celular: indicadores em 2 colunas, barras uma embaixo da
 * outra, faixa com título preto/branco, linha e setinha no mesmo tom (sem
 * fundo verde), borda verde contornando o bloco inteiro. Nada vermelho:
 * fora da meta = laranja, dentro = verde.
 */

data class PainelKpi(
    val label: String,
    val valor: Double,
    val formato: String, // "moeda" | "numero" | "pct"
    val unidade: String? = null,
    val sub: String,
    val destino: String,
    val tom: String? = null, // "acima" (laranja) | "abaixo" (verde)
    /** Filtro aplicado na lista ao tocar no indicador (coluna -> valor). Vazio = só mostra os registros. */
    val filtro: Map<String, String> = emptyMap(),
)

data class PainelBarra(
    val label: String,
    val pct: Double,
    val detalhe: String,
    /** Participação (não é progresso) -- barra cinza, sem escala laranja→verde. */
    val neutra: Boolean = false,
)

data class PainelModulo(
    val titulo: String,
    val subtitulo: String,
    val kpis: List<PainelKpi>,
    val barras: List<PainelBarra>,
)

private val MEDIDA_PREFERIDA = mapOf(
    "safra" to "realizado",
    "romaneios" to "valorFreteR",
    "frota" to "total",
    "estoque" to "entrada",
    "colheita" to "colhida",
    "financeiro" to "liquido", // v1.6.25 -- soma das parcelas, não o bruto repetido
)
val STATUS_CONCLUIDO = setOf(
    "PAGO", "RECEBIDO", "FINALIZADO", "CONCLUIDO", "CONCLUÍDO", "ENTREGUE", "ATENDIDO", "OK", "APROVADO",
    "CONFERIDO", "CONTROLADO", "RETIRADO", "FATURADO", "VALIDO", "VÁLIDO", "EM DIA",
)
private val RECEITA_OPS = setOf("VENDA", "RECEBIMENTO", "RESGATE", "ESTORNO", "DEVOLUÇÃO", "DEVOLUCAO")

fun painelNum(v: String?): Double {
    if (v.isNullOrBlank()) return 0.0
    return v.trim().toDoubleOrNull() ?: v.trim().replace(".", "").replace(",", ".").toDoubleOrNull() ?: 0.0
}

private fun pctDe(a: Double, b: Double): Double = if (b > 0) Math.round(a / b * 1000) / 10.0 else 0.0

private fun topo(rows: List<Map<String, String?>>, key: String, medida: String?): Pair<String, Double>? {
    val m = LinkedHashMap<String, Double>()
    for (r in rows) {
        val k = r[key]?.trim().orEmpty()
        if (k.isEmpty()) continue
        m[k] = (m[k] ?: 0.0) + (if (medida != null) painelNum(r[medida]) else 1.0)
    }
    return m.maxByOrNull { it.value }?.toPair()
}

private fun plural(n: Int, s: String, p: String = s + "s") = if (n == 1) "$n $s" else "$n $p"

/** Mesma lógica de getPainelModulo (plataforma), calculada aqui com os registros já carregados. */
fun calcularPainelModulo(
    domainId: String,
    label: String,
    columns: List<ColumnConfig>,
    records: List<Map<String, String?>>,
    /** Registros com algo a corrigir (Conferencia.kt). Quando informado,
     * "Pendentes" passa a ser a conferência de cadastro (v11), não status. */
    pendentesConferencia: Int? = null,
): PainelModulo? {
    // Sem registros: o painel aparece mesmo assim, zerado (padrão v7 --
    // todo módulo abre com Painel + Ações).
    if (records.isEmpty()) return PainelModulo(
        titulo = label,
        subtitulo = "nenhum registro ainda",
        kpis = listOf(PainelKpi("Registros", 0.0, "numero", null, "no total", "Registros")) +
            (columns.firstOrNull { !it.computed && it.type == "number" && it.money }?.let { listOf(PainelKpi(it.label, 0.0, "moeda", null, "no total", "Registros")) } ?: emptyList()) +
            (if (columns.any { it.key == "status" }) listOf(PainelKpi("Pendentes", 0.0, "numero", null, "nenhum", "Registros")) else emptyList()),
        barras = emptyList(),
    )
    val tem = { k: String -> columns.any { it.key == k } }
    val medidaKey = MEDIDA_PREFERIDA[domainId]?.takeIf { tem(it) }
        ?: columns.firstOrNull { !it.computed && it.type == "number" && it.money }?.key
    val medidaCol = medidaKey?.let { k -> columns.firstOrNull { it.key == k } }
    val localKey = when {
        tem("local") -> "local"
        tem("fazenda") -> "fazenda"
        else -> null
    }

    // Clima: chuva e temperatura (mesmo painel da tela Clima da plataforma).
    if (domainId == "clima" && tem("chuvaMm")) {
        val chuva = records.sumOf { painelNum(it["chuvaMm"]) }
        val dias = records.count { painelNum(it["chuvaMm"]) > 0 }
        val maxs = records.mapNotNull { it["tempMaxC"]?.toDoubleOrNull() }
        val mins = records.mapNotNull { it["tempMinC"]?.toDoubleOrNull() }
        val fazKey = if (tem("fazenda")) "fazenda" else localKey
        val topFaz = fazKey?.let { topo(records, it, "chuvaMm") }
        return PainelModulo(
            titulo = label,
            subtitulo = plural(records.size, "registro"),
            kpis = listOf(
                PainelKpi("Chuva acumulada", Math.round(chuva).toDouble(), "numero", "mm", "todos os registros", "Registros"),
                PainelKpi("Dias com chuva", dias.toDouble(), "numero", null, "de ${records.size} registros", "Registros"),
                PainelKpi("Temp. máxima", maxs.maxOrNull() ?: 0.0, "numero", "°C", "maior registrada", "Registros"),
                PainelKpi("Temp. mínima", mins.minOrNull() ?: 0.0, "numero", "°C", "menor registrada", "Registros"),
            ),
            barras = listOfNotNull(
                PainelBarra("Dias com chuva", pctDe(dias.toDouble(), records.size.toDouble()), "$dias/${records.size}", neutra = true),
                topFaz?.let { PainelBarra("Chuva · ${it.first}", pctDe(it.second, chuva), "${Math.round(it.second)} mm do total", neutra = true) },
            ),
        )
    }

    // Safra atual = a que concentra os registros (empate: a mais recente).
    val safraAtual = if (tem("safra")) {
        records.mapNotNull { it["safra"]?.takeIf { s -> s.isNotBlank() } }
            .groupingBy { it }.eachCount().entries
            .sortedWith(compareBy<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .lastOrNull()?.key
    } else null
    val daSafra = if (safraAtual != null) records.filter { it["safra"] == safraAtual } else records
    val filtroSafra = if (safraAtual != null) mapOf("safra" to safraAtual) else emptyMap()
    val sufixoSafra = if (safraAtual != null) " · Safra $safraAtual" else ""
    val titulo = if (safraAtual != null) {
        if (label.uppercase() == "SAFRA") "Safra $safraAtual" else "$label · Safra $safraAtual"
    } else label
    val fazendas = localKey?.let { k -> daSafra.mapNotNull { it[k]?.takeIf { s -> s.isNotBlank() } }.toSet().size } ?: 0

    if (domainId == "financeiro") {
        // Datas ISO (aaaa-mm-dd) comparadas como texto -- sem java.time (minSdk 24).
        val iso = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = java.util.Calendar.getInstance()
        val hoje = iso.format(cal.time)
        cal.add(java.util.Calendar.DAY_OF_YEAR, 30)
        val em30 = iso.format(cal.time)
        fun isReceita(r: Map<String, String?>) = r["operacao"].orEmpty().uppercase() in RECEITA_OPS
        fun valor(r: Map<String, String?>) = painelNum(r["liquido"]?.takeIf { it.isNotBlank() } ?: r["bruto"]) // v1.6.25 -- parcela conta pelo valor dela
        fun pago(r: Map<String, String?>) = !r["dataPgto"].isNullOrBlank() || r["status"].orEmpty().uppercase() == "PAGO"
        fun vcto(r: Map<String, String?>) = r["vcto"]?.take(10)?.takeIf { it.length == 10 }
        val despesas = daSafra.filterNot(::isReceita)
        val receitas = daSafra.filter(::isReceita)
        val totalDesp = despesas.sumOf(::valor)
        val pagas = despesas.filter(::pago)
        val valorPago = pagas.sumOf(::valor)
        val abertas = records.filter { !isReceita(it) && !pago(it) }
        val aVencer = abertas.filter { val d = vcto(it); d != null && d >= hoje && d <= em30 }
        val vencidas = abertas.filter { val d = vcto(it); d != null && d < hoje }
        val totalRec = receitas.sumOf(::valor)
        return PainelModulo(
            titulo = titulo,
            subtitulo = "${plural(fazendas, "fazenda")} · ${plural(despesas.size, "despesa")} · ${plural(receitas.size, "receita")}",
            kpis = listOf(
                PainelKpi("Despesa da safra", totalDesp, "moeda", null, plural(despesas.size, "registro"), "Registros$sufixoSafra", filtro = filtroSafra),
                PainelKpi("Pago", valorPago, "moeda", null, "${fmtPct(pctDe(valorPago, totalDesp))} da despesa", "Já pago/recebido", filtro = filtroSafra),
                PainelKpi("A vencer (30 dias)", aVencer.sumOf(::valor), "moeda", null, plural(aVencer.size, "parcela"), "Contas a pagar"),
                PainelKpi(
                    "Vencidas", vencidas.size.toDouble(), "numero", null,
                    if (vencidas.isEmpty()) "nenhuma" else fmtMoeda(vencidas.sumOf(::valor)),
                    "Contas a pagar", tom = if (vencidas.isNotEmpty()) "acima" else null,
                ),
                PainelKpi("Receita da safra", totalRec, "moeda", null, plural(receitas.size, "registro"), "Contas a receber", filtro = filtroSafra),
            ),
            barras = listOf(
                PainelBarra("Despesas pagas", pctDe(pagas.size.toDouble(), despesas.size.toDouble()), "${pagas.size}/${despesas.size}"),
            ),
        )
    }

    val unidade = if (medidaCol != null && !medidaCol.money) (if (medidaKey == "colhida") "kg" else "") else null
    val total = medidaKey?.let { k -> daSafra.sumOf { painelNum(it[k]) } } ?: 0.0
    val topFaz = localKey?.let { topo(daSafra, it, medidaKey) }
    val topCat = if (tem("categoria")) topo(daSafra, "categoria", medidaKey) else null
    val comStatus = tem("status")
    val concluidos = if (comStatus) daSafra.count { it["status"].orEmpty().uppercase() in STATUS_CONCLUIDO } else 0
    val pendRows = if (comStatus) daSafra.filter { !it["status"].isNullOrBlank() && it["status"]!!.uppercase() !in STATUS_CONCLUIDO } else emptyList()

    val kpis = mutableListOf(
        PainelKpi("Registros", daSafra.size.toDouble(), "numero", null, safraAtual?.let { "safra $it" } ?: "no total", "Registros$sufixoSafra", filtro = filtroSafra),
    )
    if (medidaKey != null && medidaCol != null) {
        kpis += PainelKpi(medidaCol.label, total, if (medidaCol.money) "moeda" else "numero", unidade, if (fazendas > 0) plural(fazendas, "fazenda") else safraAtual?.let { "safra $it" } ?: "no total", "Registros$sufixoSafra", filtro = filtroSafra)
    }
    if (topFaz != null && localKey != null) {
        kpis += PainelKpi(
            topFaz.first, topFaz.second, if (medidaCol?.money == true) "moeda" else "numero",
            if (medidaKey != null) unidade else "lanç.",
            if (total > 0 && medidaKey != null) "${Math.round(pctDe(topFaz.second, total))}% do total" else "fazenda com mais",
            "Ver registros da fazenda",
            filtro = filtroSafra + (localKey to topFaz.first),
        )
    }
    if (topCat != null) {
        kpis += PainelKpi(
            topCat.first, topCat.second, if (medidaCol?.money == true) "moeda" else "numero",
            if (medidaKey != null) unidade else "lanç.", "categoria com mais", "Ver registros da categoria",
            filtro = filtroSafra + ("categoria" to topCat.first),
        )
    }
    if (pendentesConferencia != null) {
        kpis.add(
            minOf(2, kpis.size),
            PainelKpi(
                "Pendentes", pendentesConferencia.toDouble(), "numero", null,
                if (pendentesConferencia > 0) "a corrigir" else "cadastro ok", "Conferir cadastro",
                tom = if (pendentesConferencia > 0) "acima" else null,
            ),
        )
    } else if (comStatus) {
        val topPend = topo(pendRows, "status", null)
        kpis += PainelKpi(
            "Pendentes", pendRows.size.toDouble(), "numero", null,
            if (pendRows.isNotEmpty()) (topPend?.first?.lowercase() ?: "não concluídos") else "tudo concluído",
            topPend?.let { "Ver ${it.first.lowercase()}" } ?: "Registros$sufixoSafra",
            tom = if (pendRows.isNotEmpty()) "acima" else null,
            filtro = filtroSafra + (topPend?.let { mapOf("status" to it.first) } ?: emptyMap()),
        )
    }
    val barras = mutableListOf<PainelBarra>()
    if (comStatus && daSafra.isNotEmpty()) {
        barras += PainelBarra("Concluídos", pctDe(concluidos.toDouble(), daSafra.size.toDouble()), "$concluidos/${daSafra.size}")
    }
    // Participação da fazenda vai no complemento do cartão da fazenda.
    return PainelModulo(
        titulo = titulo,
        subtitulo = listOfNotNull(if (fazendas > 0) plural(fazendas, "fazenda") else null, plural(daSafra.size, "registro")).joinToString(" · "),
        kpis = kpis.take(6),
        barras = barras.take(2),
    )
}

/** Fatia filtrada mostrada como barra extra quando um indicador abriu um filtro. */
fun barraFiltroAtivo(records: List<Map<String, String?>>, filtro: Map<String, String>): PainelBarra? {
    val extras = filtro.filterKeys { it != "safra" }.filterValues { it.isNotBlank() }
    if (extras.isEmpty() || records.isEmpty()) return null
    val base = filtro["safra"]?.let { s -> records.filter { it["safra"] == s } } ?: records
    if (base.isEmpty()) return null
    val fat = base.filter { r -> extras.all { (k, v) -> r[k].orEmpty().equals(v, ignoreCase = true) } }
    return PainelBarra("Filtro ativo: ${extras.values.joinToString(" · ")}", pctDe(fat.size.toDouble(), base.size.toDouble()), "${fat.size}/${base.size}", neutra = true)
}

// Moeda sempre R$ 00.000,00 (pedido do usuário, app e plataforma).
private val moedaFmt: NumberFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR")).apply { minimumFractionDigits = 2; maximumFractionDigits = 2 }
fun fmtMoeda(v: Double): String = com.bragro.mobile.ui.i18n.MoedaApp.formatar(v) // v1.6.13 -- moeda de exibição
fun fmtPct(v: Double): String = "${NumberFormat.getNumberInstance(Locale("pt", "BR")).apply { maximumFractionDigits = 1 }.format(v)}%"
/** Número curto pros cartões (R$ 2,42 mi / R$ 846 mil), igual à plataforma. */
fun abrev(v0: Double, moeda: Boolean): String {
    // v1.6.13 -- valores em dinheiro na moeda de exibição escolhida.
    val m = com.bragro.mobile.ui.i18n.MoedaApp
    val conv = if (moeda && m.codigo != "BRL") m.converter(v0, "BRL", m.codigo) else null
    val v = conv ?: v0
    val a = Math.abs(v)
    val pre = if (!moeda) "" else if (conv != null) (if (m.codigo == "USD") "U\$D " else "ARS ") else "R$ "
    val sinal = if (v < 0) "-" else ""
    fun nf(x: Double, d: Int) = NumberFormat.getNumberInstance(Locale("pt", "BR")).apply { maximumFractionDigits = d }.format(x)
    return when {
        a >= 1_000_000 -> "$sinal$pre${nf(a / 1_000_000, 2)} mi"
        a >= 10_000 -> "$sinal$pre${nf(a / 1_000, 0)} mil"
        moeda -> fmtMoeda(v0)
        else -> nf(v, 1)
    }
}
fun fmtKpi(k: PainelKpi): String = when (k.formato) {
    "moeda" -> fmtMoeda(k.valor)
    "pct" -> fmtPct(k.valor)
    else -> NumberFormat.getNumberInstance(Locale("pt", "BR")).apply { maximumFractionDigits = 1 }.format(k.valor) +
        (if (!k.unidade.isNullOrBlank()) " ${k.unidade}" else "")
}

/** Valor do cartão sempre numa linha só: a fonte diminui até caber (o
 * cartão tem só 3 linhas -- rótulo, valor e complemento). */
@Composable
fun ValorUmaLinha(texto: String, cor: Color, maxSp: Float = 14.5f, minSp: Float = 9f) {
    var tamanho by androidx.compose.runtime.remember(texto) { mutableStateOf(maxSp) }
    var pronto by androidx.compose.runtime.remember(texto) { mutableStateOf(false) }
    Text(
        texto,
        fontSize = tamanho.sp,
        fontWeight = FontWeight.Bold,
        color = cor,
        maxLines = 1,
        softWrap = false,
        letterSpacing = (-0.2).sp,
        modifier = Modifier.drawWithContent { if (pronto) drawContent() },
        onTextLayout = { r ->
            if (r.hasVisualOverflow && tamanho > minSp) tamanho = (tamanho - 0.5f).coerceAtLeast(minSp) else pronto = true
        },
    )
}

/** Verde (bom) / laranja (atenção) -- nada vermelho. */
@Composable
fun corSucesso(): Color = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0xFF6FBF7F) else Color(0xFF2E7D32)

@Composable
fun corAtencao(): Color = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0xFFE5A35A) else BrOrange

/** Cor da barra conforme o progresso (corProgresso da plataforma): até 33% laranja, até 66% âmbar, até 99% verde-claro, 100% verde. */
@Composable
fun corProgressoBarra(pct: Double): Color = when {
    pct > 100 -> corAtencao()
    pct >= 100 -> progressGreen()
    pct >= 67 -> Color(0xFF7CB342)
    pct >= 34 -> Color(0xFFF2B33D)
    else -> corAtencao()
}

/** Fundo verde-claro dos indicadores (kpi-verde). */
@Composable
fun kpiVerdeFundo(): Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f).compositeOver(MaterialTheme.colorScheme.surface)

/**
 * Bloco Ações -- v10 "abas encaixadas": uma caixa só, borda cinza fina e
 * cantos de 12dp (iguais aos cartões); as abas (AbasEncaixadas) ficam no
 * topo e os ícones soltos e centralizados embaixo. Sem borda verde e sem
 * setinha (Ações fica sempre à mostra).
 */
@Composable
fun BlocoComFaixa(
    titulo: String,
    modifier: Modifier = Modifier,
    inicialAberto: Boolean = true,
    content: @Composable () -> Unit,
) {
    // v1.6.9 (mockup v110b, item 2) -- só a borda de cima; sem laterais nem embaixo.
    Box(
        modifier = modifier
            .fillMaxWidth(), // v273 (mockup v328) -- sem borda de cima.
    ) {
        androidx.compose.runtime.CompositionLocalProvider(LocalAcoesEncaixadas provides true) { content() }
    }
}

/**
 * Abas Dados/Operações/Arquivos encaixadas no topo do bloco Ações (v10 A):
 * faixa cinza clara, divisórias finas; a aba ativa fica branca com texto
 * verde e sublinhado verde. Aba com aviso (badge) ganha o amarelo de sempre.
 */
@Composable
fun AbasEncaixadas(titulos: List<String>, selecionada: Int, avisos: List<Int> = emptyList(), onSelect: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val amarelo = if (cs.background.luminance() < 0.5f) com.bragro.mobile.ui.theme.BrYellow else Color(0xFFB8860B)
    // v1.6.9 (mockup v110b, item 2) -- sem faixa nem moldura: traços
    // verticais curtos e centralizados entre as abas; a aba ativa fica em
    // verde negrito; linha horizontal centralizada (sem encostar nas
    // laterais) separa as abas dos ícones.
    // v1.6.15 (mockup v116c) -- abas sem negrito e com a mesma cor; a
    // selecionada fica com a letra apagada e a linha verde embaixo. Embaixo
    // de cada aba, uma linha fina centralizada (cinza; verde na selecionada).
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            titulos.forEachIndexed { i, t ->
                if (i > 0) Box(Modifier.width(1.dp).height(16.dp).background(cs.primary.copy(alpha = 0.35f))) // v445/v446 -- bordas em verde apagado
                val ativa = i == selecionada
                val aviso = (avisos.getOrNull(i) ?: 0) > 0
                Box(
                    modifier = Modifier.weight(1f).height(36.dp).clickable { onSelect(i) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        // v1.6.16 (mockup v119) -- abas em maiúsculo e negrito.
                        Idioma.tr(t) /* v222 -- sem caixa alta */, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Normal, // v267 (mockup v265) -- abas sem negrito, mesma cor
                        // v1.6.23 (mockup v128b, item 3) -- amarelo só na barra; a letra
                        // segue a regra normal (selecionada apagada).
                        color = if (ativa) cs.onSurface.copy(alpha = 0.38f) else cs.onSurface,
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth()) {
            titulos.forEachIndexed { i, _ ->
                if (i > 0) Spacer(Modifier.width(1.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    val ativa = i == selecionada
                    val avisoBarra = (avisos.getOrNull(i) ?: 0) > 0
                    Box(
                        Modifier.fillMaxWidth(0.76f).height(if (ativa || avisoBarra) 2.dp else 1.dp)
                            .background(if (avisoBarra) amarelo else if (ativa) cs.primary else cs.primary.copy(alpha = 0.35f)), // v446 -- verde apagado; a escolhida em verde, mais grossa
                    )
                }
            }
        }
    }
}

/** Setinha de recolher/expandir (fim da linha), mesmo desenho da plataforma. */
@Composable
fun SetaRecolher(aberto: Boolean, modifier: Modifier = Modifier, onToggle: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier.size(26.dp).clickable { onToggle() },
        contentAlignment = Alignment.Center,
    ) {
        CantoL(aberto)
    }
}

/** Linha "TÍTULO ——— v" usada dentro do BlocoComFaixa. */
@Composable
fun FaixaTitulo(titulo: String, aberto: Boolean, extra: String? = null, onToggle: () -> Unit) {
    val fg = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onToggle() }.padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(Idioma.tr(titulo), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = fg)
        if (extra != null) Text(extra, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Box(Modifier.weight(1f).height(1.5.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)))
        CantoL(aberto, Modifier.align(Alignment.Bottom))
    }
}

/** Divisória "REGISTROS  n ——— v" (sem borda de bloco), igual à plataforma. */
@Composable
fun CabecalhoLancamentos(total: Int, aberto: Boolean, extra: String? = null, titulo: String = "Registros", rotulo: String? = null, manter: Boolean = false, onToggle: () -> Unit) {
    // v23 -- divisórias removidas de todo o app (título, traço e L). As
    // listas aparecem já abertas abaixo do bloco Ações; onde existe o botão
    // Registros, é ele que abre/fecha. `manter = true` só no cartão de
    // cada operação (Operações), onde o nome é o título do cartão.
    if (!manter) return
    val fg = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onToggle() }.padding(horizontal = 2.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(Idioma.tr(titulo), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = fg)
        Text(
            rotulo ?: (NumberFormat.getIntegerInstance(Locale("pt", "BR")).format(total) + (extra?.let { " · $it" } ?: "")),
            fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Painel de monitoramento -- mockup v5: sem faixa de título; linha de
 * identificação com a setinha de recolher no fim; até 6 cartões, 3 por
 * linha, cada um com 3 linhas (rótulo, número, complemento). As barras
 * viram cartões com barrinha.
 */
const val MONITORAMENTO_DESLIGADO = true

@Composable
fun PainelMonitoramento(
    painel: PainelModulo,
    modifier: Modifier = Modifier,
    kpiAtivo: String? = null,
    onKpi: ((PainelKpi) -> Unit)? = null,
) {
    // v21 -- bloco de Monitoramento removido de todo o app (pedido do
    // usuário: as informações já existem nos módulos próprios).
    if (MONITORAMENTO_DESLIGADO) return
    var aberto by rememberSaveable(painel.titulo) { mutableStateOf(false) }
    val cartoes: List<Any> = (painel.kpis.take(2) + painel.barras + painel.kpis.drop(2)).take(6)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(0.75.dp, androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { aberto = !aberto }.padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) { Icon(com.bragro.mobile.ui.domain.IconesVazados.Agriculture, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) }
            Column(modifier = Modifier.weight(1f)) {
                Text(Idioma.tr(painel.titulo), fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(painel.subtitulo, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SetaRecolher(aberto) { aberto = !aberto }
        }
        if (aberto && cartoes.isNotEmpty()) {
            Column(modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                cartoes.chunked(3).forEach { linha ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        linha.forEach { c ->
                            when (c) {
                                is PainelKpi -> KpiTile(c, ativo = kpiAtivo == c.label, onClick = onKpi?.let { f -> { f(c) } }, modifier = Modifier.weight(1f))
                                is PainelBarra -> BarraTile(c, modifier = Modifier.weight(1f))
                            }
                        }
                        repeat(3 - linha.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

/** Barra virou cartão (v15): nome à esquerda, quantidade/detalhe com a
 * barrinha no meio, percentual à direita. Borda cinza. */
@Composable
fun BarraTile(b: PainelBarra, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(kpiVerdeFundo())
            .border(1.dp, androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Text(com.bragro.mobile.ui.domain.exibirTexto(b.label), fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth())
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(b.detalhe, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
            val fracao = (b.pct / 100.0).coerceIn(0.02, 1.0).toFloat()
            Box(Modifier.width(34.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))) {
                Box(Modifier.fillMaxWidth(fracao).height(5.dp).background(if (b.neutra) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f) else corProgressoBarra(b.pct)))
            }
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Text(fmtPct(b.pct), fontSize = 14.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Cartão do painel (v15): nome à esquerda, quantidade/complemento no meio,
 * valor à direita. Borda cinza (o cartão ativo fica com borda verde). */
@Composable
fun KpiTile(k: PainelKpi, ativo: Boolean = false, onClick: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val cor = when (k.tom) {
        "acima" -> corAtencao()
        "abaixo" -> corSucesso()
        else -> MaterialTheme.colorScheme.onSurface
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(kpiVerdeFundo())
            .border(if (ativo) 2.dp else 1.dp, if (ativo) primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
            .let { if (onClick != null) it.clickable { onClick() } else it }
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Text(com.bragro.mobile.ui.domain.exibirTexto(k.label), fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth())
        Text(k.sub, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth())
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { ValorUmaLinha(fmtKpi(k), cor) }
    }
}

@Composable
fun BarraPainel(b: PainelBarra) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        RotuloValor(
            rotulo = b.label,
            valor = "${b.detalhe} · ${fmtPct(b.pct)}",
            estiloRotulo = androidx.compose.ui.text.TextStyle(fontSize = 12.sp),
            estiloValor = androidx.compose.ui.text.TextStyle(fontSize = 12.sp),
        )
        val fracao = (b.pct / 100.0).coerceIn(0.01, 1.0).toFloat()
        Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))) {
            Box(
                Modifier.fillMaxWidth(fracao).height(8.dp).clip(RoundedCornerShape(4.dp))
                    .background(if (b.neutra) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f) else corProgressoBarra(b.pct)),
            )
        }
    }
}

/*
 * Cards unificados por atividade (chaveAtividade da plataforma): registros
 * com a mesma chave viram um cartão de grupo com os totais; tocando nele os
 * registros aparecem logo abaixo, cada um com editar/excluir.
 * Financeiro e Pedidos têm agrupamento próprio e ficam de fora aqui.
 */
fun chaveAtividade(domainId: String, r: Map<String, String?>): String? {
    fun k(vararg p: String?): String? {
        val partes = p.map { it?.trim()?.uppercase().orEmpty() }
        return if (partes.all { it.isEmpty() }) null else partes.joinToString("|")
    }
    fun ou(a: String?, b: String?) = if (!a.isNullOrBlank()) a else b
    return when (domainId) {
        // v1.6.21 (mockup v126b) -- um bloco por FAZENDA; fases dentro.
        "safra" -> k(r["local"])
        "colheita" -> k(r["cultura"], r["local"], r["safra"])
        "frota" -> k(r["frota"])
        "estoque" -> k(r["categoria"])
        // v1.6.21 -- entrada no silo (sem contrato/comprador) agrupa pelo silo.
        "romaneios" -> k(ou(r["noContrato"], r["compradorDestino"])) ?: r["armazemDestino"]?.takeIf { it.isNotBlank() }?.let { k("ENTRADA", it) }
        "pecuaria" -> k(r["operacao"])
        "caixainterno", "controleinterno", "inventario" -> k(r["categoria"])
        "clima", "pragas" -> k(r["fazenda"], r["talhao"])
        "pastagem" -> k(r["local"], r["piquete"])
        "cotacoesfornecedores" -> k(r["categoria"], r["item"])
        "maodeobra" -> k(ou(r["categoriaAtividade"], r["tarefa"]))
        "contratos" -> k(ou(r["tipo"], r["categoria"]))
        "receituarios" -> k(r["produto"])
        // v1.6.19 (mockup v123) -- um bloco por pedido.
        "pedidos" -> k(r["noPedido"])
        // v1.6.27 (mockup v131b) -- um bloco por categoria, parcelas dentro (igual à plataforma).
        "financeiro" -> if (r["origem"] == "nfe") null else k(r["categoria"])
        else -> null
    }
}

/** Título legível da chave ("PLANTIO|SOJA" -> "Plantio · Soja"). */
fun tituloChave(chave: String): String = chave.split("|").filter { it.isNotBlank() }
    .joinToString(" · ") { s -> tituloProprio(s) }

// v1.6.4 (mockup v105, item 3) -- mesma regra da plataforma (tituloProprio em card-spec.ts):
// inicial maiúscula, siglas inteiras (CCB, CPR, NF...), códigos com número como estão e "de/da/do" minúsculas.
private val SIGLAS_APP = setOf("CCB", "CPR", "NF", "NFE", "ITR", "DRE", "EPI", "ADM", "CNH", "ASO", "RH", "CT", "CTE", "PIX", "TED", "DOC", "NPK", "KCL", "MAP", "SSP", "CAR", "CCIR", "SIGEF", "INSS", "FGTS", "IRRF", "ICMS", "IPI", "PIS", "COFINS", "CNPJ", "CPF", "PJ", "PF", "MG", "SP", "GO", "MT", "MS", "PR", "BA", "TO", "RS", "SC", "UN", "KG", "LT", "TON", "HA", "PPR", "PLR", "EUA")
private val MINUSC_APP = setOf("de", "da", "do", "das", "dos", "e", "em", "na", "no", "para", "por", "a", "o", "com")
fun tituloProprio(v: String?): String {
    val s = v?.trim().orEmpty()
    if (s.isEmpty()) return ""
    var i = 0
    return Regex("[A-Za-zÀ-ÿ0-9.]+").replace(s) { m ->
        val w = m.value
        val pos = i++
        val up = w.uppercase()
        when {
            w.any { it.isDigit() } || up.removeSuffix(".") in SIGLAS_APP -> up
            pos > 0 && w.lowercase() in MINUSC_APP -> w.lowercase()
            else -> w.lowercase().replaceFirstChar { it.uppercase() }
        }
    }
}

/** Medida somada no cartão de grupo (mesma do painel). */
fun medidaDoModulo(domainId: String, columns: List<ColumnConfig>): ColumnConfig? {
    val pref = MEDIDA_PREFERIDA[domainId]
    return columns.firstOrNull { it.key == pref }
        ?: columns.firstOrNull { !it.computed && it.type == "number" && it.money }
}

@Composable
fun CartaoGrupo(
    titulo: String,
    qtd: Int,
    onde: String?,
    total: String?,
    totalRotulo: String?,
    aberto: Boolean,
    onToggle: () -> Unit,
    // v1.6.1 (mockup v102, item 2) -- "N PENDENTES" clicável e totais do bloco.
    pendentes: Int = 0,
    soPendentes: Boolean = false,
    onPendentes: (() -> Unit)? = null,
    numeros: List<Pair<String, String>> = emptyList(),
    // v1.6.3 (mockup v104, item 5) -- etiqueta de situação (texto, "ok"/"pend"/"neutro").
    selo: Pair<String, String>? = null,
    // v1.6.18 (mockup v122) -- Safra: "N O.S. · M itens" no lugar de "N lançamentos".
    qtdOs: Int? = null,
    // v1.6.19 (mockup v123) -- texto pronto no lugar de "N lançamentos" (Pedidos).
    rotuloQtd: String? = null,
    // v1.6.27 (mockup v131/v131b) -- conteúdo do bloco aberto DENTRO do mesmo
    // cartão (fases da Safra, parcelas do Financeiro), como na plataforma.
    conteudo: (@Composable () -> Unit)? = null,
) {
    val primary = MaterialTheme.colorScheme.primary
    com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onToggle() }) {
    Column {
    // v1.6.5 (mockup v106, item 8) -- bloco homogêneo: título na largura
    // toda, embaixo local + etiqueta, e por último uma faixa de números em
    // células iguais (Lançamentos, total do módulo e os demais números).
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp)) { // v260 -- margem 16dp (regra geral)
        // v1.6.22 (mockup v127b) -- 1ª linha: título (uma linha) + situação à
        // direita; 2ª: local/safra · período · contagem; 3ª: valor principal.
        Row(verticalAlignment = Alignment.Top) {
            Text(titulo, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (pendentes > 0 && onPendentes != null) {
                Text(
                    "$pendentes pendente${if (pendentes > 1) "s" else ""}", // v289 (mockup v378) -- sem maiúsculas
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = corAtencao(),
                    maxLines = 1,
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(corAtencao().copy(alpha = if (soPendentes) 0.28f else 0.14f))
                        .clickable { onPendentes() }
                        .padding(horizontal = 7.dp, vertical = 1.dp),
                )
            } else if (selo != null) {
                val cor = when (selo.second) { "ok" -> primary; "pend" -> corAtencao(); else -> MaterialTheme.colorScheme.onSurfaceVariant }
                Text(
                    exibirTexto(selo.first), // v289 (mockup v378)
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = cor,
                    maxLines = 1,
                    softWrap = false, // v1.6.24 -- selo sempre numa linha
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
        }
        val contagem = rotuloQtd ?: if (qtdOs != null) "$qtdOs O.S. · $qtd ${if (qtd == 1) "item" else "itens"}" else "$qtd ${if (qtd == 1) "lançamento" else "lançamentos"}"
        Text(
            listOfNotNull(onde?.takeIf { it.isNotBlank() }, contagem).joinToString(" · "),
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 3.dp),
        )
        if (total != null) {
            Row(Modifier.fillMaxWidth().padding(top = 5.dp), verticalAlignment = Alignment.Bottom) {
                Text(totalRotulo.orEmpty(), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, modifier = Modifier.weight(1f))
                Text(kgCurtoApp(total), fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
        if (aberto && numeros.isNotEmpty()) {
            val linha = MaterialTheme.colorScheme.outlineVariant
            HorizontalDivider(Modifier.padding(top = 8.dp, bottom = 6.dp), color = linha)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                numeros.chunked(3).forEach { fila ->
                    Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min)) {
                        fila.forEachIndexed { i, (l, v) ->
                            if (i > 0) Box(Modifier.width(1.dp).fillMaxHeight().background(linha))
                            Column(Modifier.weight(1f).padding(start = if (i > 0) 7.dp else 0.dp, end = 4.dp)) {
                                Text(l, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                ValorUmaLinha(kgCurtoApp(v), MaterialTheme.colorScheme.onSurface, maxSp = 13.5f, minSp = 9f)
                            }
                        }
                        repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
    // v1.6.23 (mockup v128b, itens 4/6/10) -- sem rodapé: tocar no bloco abre e fecha.
    if (soPendentes) {
        Row(
            Modifier.fillMaxWidth().background(corAtencao().copy(alpha = 0.10f)).padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Mostrando só os $pendentes pendente${if (pendentes > 1) "s" else ""}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = corAtencao())
            Text("Ver todos", fontSize = 11.5.sp, color = primary, modifier = Modifier.clickable { onPendentes?.invoke() })
        }
    }
    if (aberto && conteudo != null) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        conteudo()
    }
    }
    }
}

private val STATUS_PEND_APP = setOf("ATRASADO", "VENCIDO", "PENDENTE", "EM ABERTO", "REPOR", "ANDAMENTO", "PARCIAL", "A VENCER", "ABERTO", "EM CONTROLE", "SALDO NEGATIVO")
/** Mesmo critério de tomDoStatus (card-spec.ts) para "pendente". */
fun statusPendente(v: String?): Boolean = v?.trim()?.uppercase() in STATUS_PEND_APP

/** v1.6.1 (mockup v102, item 2) -- totais do bloco da Colheita (mesmos da plataforma). */
fun numerosGrupoColheita(rows: List<Map<String, String?>>): List<Pair<String, String>> {
    val nf = java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 1 }
    fun soma(k: String) = rows.sumOf { painelNum(it[k]) }
    fun media(k: String): Double? = rows.mapNotNull { it[k]?.replace(",", ".")?.toDoubleOrNull() }.takeIf { it.isNotEmpty() }?.average()
    val ha = rows.mapNotNull { r -> r["talhao"]?.let { t -> t to painelNum(r["hectare"]) } }.distinctBy { it.first }.sumOf { it.second }
        .takeIf { it > 0 } ?: soma("hectare")
    val kg = soma("colhida"); val plan = soma("qtd"); val quebra = soma("naoColhida"); val liq = soma("pesoLiq")
    val um = media("umidade"); val imp = media("impureza")
    val fin = rows.count { it["status"]?.trim()?.uppercase() == "FINALIZADO" }
    return listOf(
        // v1.6.4 -- os 3 primeiros aparecem com o bloco fechado.
        "Área" to "${nf.format(ha)} ha",
        "Produtividade" to if (ha > 0) "${nf.format(kg / 60 / ha)} sc/ha" else "—",
        "% colhido" to if (plan > 0) "${nf.format(kg / plan * 100)}%" else "—",
        // v1.6.22 (mockup v127b) -- em t e numa linha só.
        "Planejado" to if (plan > 0) "${nf.format(plan / 1000)} t" else "—",
        "Peso líquido" to if (liq > 0) "${nf.format(liq / 1000)} t" else "—",
        "Quebra" to if (quebra != 0.0) "${nf.format(-quebra / 1000)} t" else "—",
        "Umidade" to (um?.let { "${nf.format(it)}%" } ?: "—"),
        "Impureza" to (imp?.let { "${nf.format(it)}%" } ?: "—"),
        "Finalizados" to "$fin de ${rows.size}",
    )
}

/**
 * Barras horizontais com o nome de cada item à esquerda (um embaixo do
 * outro) e o valor à direita -- "Saldo por item" do Controle de Insumos
 * (pedido do usuário: nome do item na vertical, do lado esquerdo da barra).
 */
@Composable
fun BarrasHorizontais(itens: List<Pair<String, Double>>, formatar: (Double) -> String) {
    val max = itens.maxOfOrNull { kotlin.math.abs(it.second) }?.takeIf { it > 0 } ?: 1.0
    val primary = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        itens.forEach { (nome, v) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(exibirTexto(nome, true), fontSize = 11.5.sp, maxLines = 2, lineHeight = 14.sp, modifier = Modifier.width(120.dp)) // v469 (mockup v498, item 8) -- sem caixa alta e sem "…"
                Box(Modifier.weight(1f).height(12.dp)) {
                    val fr = (kotlin.math.abs(v) / max).coerceIn(0.02, 1.0).toFloat()
                    Box(Modifier.fillMaxWidth(fr).height(12.dp).clip(RoundedCornerShape(3.dp)).background(if (v < 0) corAtencao() else primary))
                }
                Text(formatar(v), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

/**
 * Ações em grupos com legenda (CONSULTAR / FERRAMENTAS / EXIBIR / LANÇAR),
 * como a barra da plataforma -- cada grupo divide a largura igualmente,
 * separado por um fio; ícones centralizados.
 */
@Composable
fun LinhaGruposAcoes(grupos: List<Pair<String, @Composable () -> Unit>>) {
    val linha = MaterialTheme.colorScheme.outlineVariant
    Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min)) {
        grupos.forEachIndexed { i, (titulo, conteudo) ->
            if (i > 0) Box(Modifier.width(1.dp).fillMaxHeight().background(linha))
            Column(Modifier.weight(1f).padding(top = 6.dp, bottom = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(Idioma.tr(titulo), fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) { conteudo() }
            }
        }
    }
}

/**
 * Ações em abas Dados / Operações / Arquivos (v14) -- mesmo padrão dos
 * módulos de registro, para as telas próprias (Drone, Pivôs, Talhões e
 * Mapas, Prescrição, NF-e, Silos, Reconciliação). Ícones de cada aba em
 * células iguais e centralizadas.
 */
@Composable
fun AcoesEmAbas(
    dados: @Composable () -> Unit,
    operacoes: @Composable () -> Unit,
    arquivos: @Composable () -> Unit,
    /** v20 -- contagem de avisos por aba (Dados, Operações, Arquivos): aba
     * com aviso fica com nome e traço amarelos. */
    avisos: List<Int> = emptyList(),
    titulos: List<String> = listOf("Dados", "Operações", "Arquivos"),
) {
    // v468 (mockup v497, item 1) -- abas viram os blocos (um por linha na metade; lista ao lado).
    BlocoComFaixa("Ações") {
        BarraCategoriasLista(titulos, avisos = avisos, avisoLaranja = true) { aba ->
            when (aba) {
                0 -> dados()
                1 -> operacoes()
                else -> arquivos()
            }
        }
    }
}

/** Ícones da aba Arquivos: Excel e Imprimir/PDF a partir de uma tabela simples. */
@Composable
fun ArquivosTabela(titulo: String, headers: List<String>, nuvem: Boolean = false, linhas: () -> List<List<String>>) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // v19 -- "Imprimir/PDF" desmembrado; ordem Imprimir · PDF · Excel · Nuvem.
    LabeledIconButton(
        icon = com.bragro.mobile.ui.domain.IconesVazados.Print,
        label = "Imprimir",
        onClick = { com.bragro.mobile.ui.print.HtmlPrinter.printSimpleTable(context, titulo, headers, linhas()) },
    )
    LabeledIconButton(
        icon = com.bragro.mobile.ui.domain.IconesVazados.PictureAsPdf,
        label = "PDF",
        onClick = { com.bragro.mobile.ui.print.HtmlPrinter.exportSimpleTablePdf(context, titulo, headers, linhas()) },
    )
    LabeledIconButton(
        icon = androidx.compose.material.icons.Icons.Outlined.GridOn,
        label = "Excel",
        onClick = {
            val nome = titulo.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-') + ".xlsx"
            com.bragro.mobile.ui.util.shareBinaryFile(context, com.bragro.mobile.data.export.XlsxWriter.buildXlsx(headers, linhas()), nome)
        },
    )
    if (nuvem) NuvemButton()
}

/** v19 -- botão Nuvem (estado da sincronização) usado nos blocos Ações. */
@Composable
fun NuvemButton() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val online = com.bragro.mobile.data.NetworkStatus.isOnline(context)
    LabeledIconButton(
        icon = if (online) androidx.compose.material.icons.Icons.Outlined.Cloud else androidx.compose.material.icons.Icons.Outlined.CloudOff,
        label = "Nuvem",
        onClick = {
            val msg = if (!com.bragro.mobile.data.NetworkStatus.isOnline(context)) com.bragro.mobile.data.NetworkStatus.failureMessage(context) else "Conectado. Dados sincronizados com o servidor."
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
        },
    )
}

/** v19 -- faixa "Ações" simples (sem abas) para telas de formulário, QR e
 * Simulador: recebe os botões que antes ficavam no cabeçalho. */
@Composable
fun AcoesFaixa(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
        BlocoComFaixa("Ações") {
            EqualWidthBlockRow(modifier = Modifier.fillMaxWidth()) { content() }
        }
    }
}

/** v20 -- ícones sem rótulo alinhados à direita, no topo dos formulários
 * (Copiar último etc.), no lugar da faixa Ações. */
@Composable
fun AcoesIcones(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(LocalSomenteIcone provides true) { content() }
    }
}

/**
 * v1.6.3 (mockup v104, item 5) -- etiqueta do bloco, igual à plataforma
 * (grupoSpec/seloSemStatus em card-spec.ts): pelo Status; nos módulos sem
 * Status, pela situação própria (frete, orçamento, seguro, melhor proposta, geada).
 */
fun seloGrupo(domainId: String, rows: List<Map<String, String?>>): Pair<String, String>? {
    fun up(v: String?) = java.text.Normalizer.normalize(v.orEmpty().trim().uppercase(), java.text.Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")
    val comStatus = rows.filter { !it["status"].isNullOrBlank() }
    if (comStatus.isNotEmpty()) {
        val pend = rows.count { statusPendente(it["status"]) }
        return if (pend > 0) "$pend PENDENTE${if (pend > 1) "S" else ""}" to "pend"
        else (if (domainId == "financeiro") "QUITADO" else "FINALIZADO") to "ok"
    }
    fun contar(k: String, re: Regex) = rows.count { re.containsMatchIn(up(it[k])) }
    return when (domainId) {
        "romaneios" -> {
            val p = contar("statusFrete", Regex("PENDENTE|ABERTO|ATRASADO|A PAGAR"))
            if (p > 0) "$p FRETE${if (p > 1) "S" else ""} PENDENTE${if (p > 1) "S" else ""}" to "pend"
            else rows.mapNotNull { it["statusFrete"]?.takeIf { s -> s.isNotBlank() } }.distinct().let { st ->
                if (st.isEmpty()) null else (if (st.size == 1) com.bragro.mobile.ui.domain.exibirTexto(st[0]) else "Fretes em dia") to "ok"
            }
        }
        "planejamentosafra" -> when {
            contar("statusOrcamento", Regex("ACIMA|ESTOUR")) > 0 -> "ACIMA DO ORÇADO" to "pend"
            contar("statusOrcamento", Regex("DENTRO|ABAIXO")) > 0 -> "DENTRO DO ORÇAMENTO" to "ok"
            else -> null
        }
        "inventario" -> {
            val v = contar("statusSeguro", Regex("^VENCIDO"))
            when {
                v > 0 -> (if (v > 1) "$v SEGUROS VENCIDOS" else "SEGURO VENCIDO") to "pend"
                contar("statusSeguro", Regex("PROX")) > 0 -> "SEGURO PRÓX VENC" to "pend"
                contar("statusSeguro", Regex("VALIDO|EM DIA")) > 0 -> "SEGURO VÁLIDO" to "ok"
                else -> null
            }
        }
        "cotacoesfornecedores" -> rows.firstOrNull { up(it["melhorOpcao"]) in setOf("SIM", "TRUE") }?.get("fornecedor")
            ?.takeIf { it.isNotBlank() }?.let { "Melhor: ${com.bragro.mobile.ui.domain.exibirTexto(it, true)}" to "ok" }
        "clima" -> {
            val hoje = System.currentTimeMillis() / 86_400_000L
            val geada = rows.any { r ->
                val d = r["data"]?.take(10)?.split("-")?.mapNotNull { it.toIntOrNull() }
                val dia = if (d != null && d.size == 3) java.util.GregorianCalendar(java.util.TimeZone.getTimeZone("UTC")).apply { clear(); set(d[0], d[1] - 1, d[2]) }.timeInMillis / 86_400_000L else null
                dia != null && hoje - dia <= 3 && (r["tempMinC"]?.replace(",", ".")?.toDoubleOrNull() ?: 99.0) <= 3.0
            }
            (if (geada) "RISCO DE GEADA" else "SEM ALERTA") to (if (geada) "pend" else "ok")
        }
        else -> null
    }
}


/** v1.6.18 (mockup v122) -- uma O.S. de Safra dentro do bloco da operação. */
data class OsDaOperacao(val chave: String, val titulo: String, val sub: String, val total: Double, val itens: List<Map<String, String?>>)

private fun dataIsoMillis(v: String?): Long? = v?.takeIf { it.length >= 10 }?.let {
    runCatching { java.time.LocalDate.parse(it.substring(0, 10)).toEpochDay() * 86_400_000L }.getOrNull()
}
private fun ddMm(ms: Long): String {
    val d = java.time.LocalDate.ofEpochDay(ms / 86_400_000L)
    return "%02d/%02d".format(d.dayOfMonth, d.monthValue)
}

/** Agrupa os itens de um bloco de Safra por O.S. (mesmo nº + fazenda). */
fun agruparPorOs(rows: List<Map<String, String?>>): List<OsDaOperacao> {
    val nf = java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 2 }
    return rows.groupBy { "${it["os"]?.trim().orEmpty().ifBlank { "—" }}|${it["local"].orEmpty()}" }
        .map { (chave, itens) ->
            val r0 = itens.first()
            val ini = itens.mapNotNull { dataIsoMillis(it["dataInicio"]) }.minOrNull()
            val fim = itens.mapNotNull { dataIsoMillis(it["dataFim"]) ?: dataIsoMillis(it["dataInicio"]) }.maxOrNull()
            val dias = if (ini != null && fim != null) ((fim - ini) / 86_400_000L).toInt() + 1 else null
            val ha = painelNum(r0["hectare"]).takeIf { it > 0 } ?: painelNum(r0["areaTotal"])
            val os = r0["os"]?.trim().orEmpty()
            val periodo = when {
                ini == null -> ""
                fim != null && fim != ini -> "${ddMm(ini)} a ${ddMm(fim)}"
                else -> ddMm(ini)
            }
            OsDaOperacao(
                chave = chave,
                titulo = listOf(if (os.isNotBlank()) "O.S. $os" else "Sem O.S.", r0["local"].orEmpty()).filter { it.isNotBlank() }.joinToString(" · "),
                sub = listOfNotNull(periodo.takeIf { it.isNotBlank() }, dias?.let { "$it ${if (it == 1) "dia" else "dias"}" }, ha.takeIf { it > 0 }?.let { "${nf.format(it)} ha" }).joinToString(" · "),
                total = itens.sumOf { painelNum(it["realizado"]) },
                itens = itens,
            ) to (ini ?: Long.MAX_VALUE)
        }
        .sortedBy { it.second }
        .map { it.first }
}

/** Linha de item dentro da O.S.: "ITEM · 300 LT". */
fun itemDaOs(r: Map<String, String?>): String {
    val nf = java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 2 }
    val qtd = r["qtd"]?.replace(",", ".")?.toDoubleOrNull()?.let { nf.format(it) }
    return listOf(com.bragro.mobile.ui.domain.exibirTexto(r["item"].orEmpty(), true).ifBlank { "Sem item" }, listOfNotNull(qtd, r["unidade"]?.takeIf { it.isNotBlank() }).joinToString(" ")).filter { it.isNotBlank() }.joinToString(" · ")
}

@Composable
fun CartaoOs(os: OsDaOperacao, onEdit: () -> Unit, onDelete: () -> Unit, onVerItem: (Map<String, String?>) -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 6.dp)) { // v478 (mockup 10) -- 12 dp entre os blocos
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(com.bragro.mobile.ui.domain.exibirTexto(os.titulo), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (os.sub.isNotBlank()) Text(os.sub, fontSize = 11.5.sp, color = muted)
                }
                Text(fmtMoeda(os.total), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                androidx.compose.material3.IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                    androidx.compose.material3.Icon(Icons.Outlined.Edit, contentDescription = "Editar O.S.", modifier = Modifier.size(16.dp))
                }
                androidx.compose.material3.IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                    androidx.compose.material3.Icon(Icons.Outlined.Delete, contentDescription = "Excluir O.S.", tint = corAtencao(), modifier = Modifier.size(16.dp))
                }
            }
            val linha = MaterialTheme.colorScheme.outlineVariant
            os.itens.forEach { it ->
                Row(
                    Modifier.fillMaxWidth().padding(top = 3.dp).height(androidx.compose.foundation.layout.IntrinsicSize.Min).clickable { onVerItem(it) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(2.dp).fillMaxHeight().background(linha))
                    Text(itemDaOs(it), fontSize = 11.5.sp, color = muted, modifier = Modifier.weight(1f).padding(start = 8.dp))
                    val v = painelNum(it["realizado"])
                    if (v != 0.0) Text(fmtMoeda(v), fontSize = 11.5.sp, color = muted)
                }
            }
        }
    }
}


/** v1.6.19 (mockup v123) -- resumo do pedido: itens (pedida/entregue/saldo/
 * status) e os lançamentos (pedido completo e remessas). */
data class ItemPedidoResumo(val item: String, val unidade: String, val pedida: Double, val entregue: Double) {
    val saldo: Double get() = Math.round((pedida - entregue) * 100) / 100.0
    val status: String get() = if (entregue >= pedida && pedida > 0) "ATENDIDO" else if (entregue > 0) "PARCIAL" else "PENDENTE"
}
data class LancPedido(val chave: String, val completo: Boolean, val titulo: String, val sub: String, val linhas: List<Map<String, String?>>)
data class FasePedido(val fase: String, val entregas: List<LancPedido>, val periodo: String, val total: String)
data class ResumoPedido(val chave: String, val itens: List<ItemPedidoResumo>, val lancamentos: List<LancPedido>) {
    val remessas: Int get() = lancamentos.count { !it.completo }
    /** v1.6.20 (mockup v125) -- entregas agrupadas por Fase. */
    val fases: List<FasePedido> get() {
        val nf = java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 2 }
        return lancamentos.filter { !it.completo }.groupBy { it.linhas.firstOrNull()?.get("fase")?.trim().orEmpty().ifBlank { "SEM FASE" } }
            .map { (fase, ent) ->
                val tot = LinkedHashMap<String, Pair<Double, String>>()
                ent.forEach { e -> e.linhas.forEach { r ->
                    val k = r["item"]?.uppercase().orEmpty()
                    val a = tot[k] ?: (0.0 to r["unidade"].orEmpty())
                    tot[k] = (a.first + painelNum(r["qtdEntregue"])) to a.second
                } }
                fun dd(l: LancPedido) = l.linhas.firstOrNull()?.get("dataEntrega")?.take(10)?.let { d -> if (d.length == 10) "${d.substring(8, 10)}/${d.substring(5, 7)}" else "" }.orEmpty()
                val d1 = ent.firstOrNull()?.let(::dd).orEmpty(); val d2 = ent.lastOrNull()?.let(::dd).orEmpty()
                FasePedido(fase, ent, if (d1.isNotBlank() && d2.isNotBlank() && d1 != d2) "$d1 a $d2" else d1,
                    tot.entries.joinToString(" · ") { (k, v) -> "$k ${nf.format(v.first)} ${v.second}".trim() })
            }
    }
}

fun resumoPedido(chave: String, rows: List<Map<String, String?>>): ResumoPedido {
    val itens = LinkedHashMap<String, ItemPedidoResumo>()
    rows.forEach { r ->
        val k = r["item"]?.uppercase()?.trim().orEmpty()
        if (k.isBlank()) return@forEach
        val a = itens[k] ?: ItemPedidoResumo(k, r["unidade"].orEmpty(), 0.0, 0.0)
        itens[k] = a.copy(pedida = maxOf(a.pedida, painelNum(r["qtdPedida"])), entregue = a.entregue + painelNum(r["qtdEntregue"]), unidade = a.unidade.ifBlank { r["unidade"].orEmpty() })
    }
    val lanc = rows.groupBy { "${it["nf"].orEmpty()}|${it["dataEntrega"]?.take(10).orEmpty()}" }.map { (k, linhas) ->
        val r0 = linhas.first()
        val completo = linhas.any { painelNum(it["qtdPedida"]) > 0 }
        val data = r0["dataEntrega"]?.take(10)?.let { d -> if (d.length == 10) "${d.substring(8, 10)}/${d.substring(5, 7)}" else "" }.orEmpty()
        LancPedido(
            chave = k,
            completo = completo,
            titulo = listOf(data, r0["nf"]?.takeIf { it.isNotBlank() } ?: if (completo) "Pedido completo" else "Remessa").filter { it.isNotBlank() }.joinToString(" · "),
            sub = if (completo) "${linhas.size} itens (só quantidade pedida)" + (r0["local"]?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: "") else listOf(r0["local"].orEmpty(), "${linhas.size} ${if (linhas.size == 1) "item" else "itens"}").filter { it.isNotBlank() }.joinToString(" · "),
            linhas = linhas,
        ) to (r0["dataEntrega"].orEmpty())
    }.sortedWith(compareBy({ !it.first.completo }, { it.second })).map { it.first }
    return ResumoPedido(chave, itens.values.toList(), lanc)
}

@Composable
fun CartaoResumoPedido(res: ResumoPedido, onEdit: (String) -> Unit, onDelete: (LancPedido) -> Unit, onVer: (String) -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val nf = java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 2 }
    com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 6.dp)) { // v478 (mockup 10) -- 12 dp entre os blocos
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
            // v1.6.21 (mockup v126) -- fase aberta: o quadro mostra só os produtos dela.
            var faseAberta by androidx.compose.runtime.saveable.rememberSaveable(res.chave) { mutableStateOf<String?>(null) }
            val daFase = faseAberta?.let { fa -> res.fases.firstOrNull { it.fase == fa }?.entregas?.flatMap { e -> e.linhas.map { it["item"]?.uppercase().orEmpty() } }?.toSet() }
            val itensVis = if (daFase != null) res.itens.filter { it.item in daFase } else res.itens
            if (faseAberta != null) {
                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)).padding(horizontal = 6.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Mostrando: ${exibirTexto(faseAberta.orEmpty())} · ${itensVis.size} de ${res.itens.size} itens", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("ver todos", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { faseAberta = null })
                }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("Item" to 2.2f, "Pedida" to 1.2f, "Entregue" to 1f, "Saldo" to 0.9f).forEach { (t, w) ->
                    // v486 (mockup aprovado, item 9) -- números e títulos das colunas à direita.
                    Text(t, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = muted, modifier = Modifier.weight(w), textAlign = if (t == "Item") androidx.compose.ui.text.style.TextAlign.Start else androidx.compose.ui.text.style.TextAlign.End)
                }
            }
            itensVis.forEach { it ->
                Row(Modifier.fillMaxWidth().padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(2.2f)) {
                        Text(exibirTexto(it.item, true), fontSize = 11.5.sp)
                        val cor = if (it.status == "ATENDIDO") MaterialTheme.colorScheme.primary else corAtencao()
                        Text(exibirTexto(it.status), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = cor)
                    }
                    Text("${nf.format(it.pedida)} ${it.unidade}", fontSize = 11.5.sp, modifier = Modifier.weight(1.2f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    Text(nf.format(it.entregue), fontSize = 11.5.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    Text(nf.format(it.saldo), fontSize = 11.5.sp, modifier = Modifier.weight(0.9f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                }
            }
            @Composable
            fun linhaLanc(l: LancPedido, comItens: Boolean) {
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).clickable { l.linhas.firstOrNull()?.get("id")?.let(onVer) }) {
                        Text(exibirTexto(l.titulo), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(exibirTexto(l.sub), fontSize = 11.sp, color = muted)
                    }
                    androidx.compose.material3.IconButton(onClick = { l.linhas.firstOrNull()?.get("id")?.let(onEdit) }, modifier = Modifier.size(30.dp)) {
                        androidx.compose.material3.Icon(Icons.Outlined.Edit, contentDescription = "Editar", modifier = Modifier.size(16.dp))
                    }
                    androidx.compose.material3.IconButton(onClick = { onDelete(l) }, modifier = Modifier.size(30.dp)) {
                        androidx.compose.material3.Icon(Icons.Outlined.Delete, contentDescription = "Excluir", tint = corAtencao(), modifier = Modifier.size(16.dp))
                    }
                }
                if (comItens) l.linhas.forEach { r ->
                    Text("${com.bragro.mobile.ui.domain.exibirTexto(r["item"].orEmpty(), true)} · ${nf.format(painelNum(r["qtdEntregue"]))} ${r["unidade"].orEmpty()}", fontSize = 11.sp, color = muted, modifier = Modifier.padding(start = 8.dp))
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant)
            Text("Pedido completo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = muted)
            res.lancamentos.filter { it.completo }.forEach { linhaLanc(it, false) }
            // v1.6.20 (mockup v125) -- entregas por fase; só uma fase aberta por vez.
            if (res.fases.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant)
                Text("Entregas por fase", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = muted)
            }
            res.fases.forEach { f ->
                val aberta = faseAberta == f.fase
                Column(Modifier.fillMaxWidth().clickable { faseAberta = if (aberta) null else f.fase }.padding(vertical = 5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            androidx.compose.ui.text.buildAnnotatedString {
                                pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)); append(exibirTexto(f.fase)); pop()
                                append(" · ${f.entregas.size} ${if (f.entregas.size == 1) "entrega" else "entregas"}${if (f.periodo.isNotBlank()) " · ${f.periodo}" else ""}")
                            },
                            fontSize = 12.sp, modifier = Modifier.weight(1f),
                        )
                        // v1.6.24 -- sem setinha na fase.
                    }
                    Text("Total da fase: ${exibirTexto(f.total, true)}", fontSize = 11.sp, color = muted)
                }
                if (aberta) Column(Modifier.padding(start = 10.dp)) { f.entregas.forEach { linhaLanc(it, true) } }
            }
        }
    }
}


/** v1.6.21 (mockup v126b) -- Safra: bloco da fazenda com as fases dentro. */
data class FaseSafra(val fase: String, val titulo: String, val os: List<OsDaOperacao>, val total: Double, val periodo: String)
data class FasesDaFazenda(val chave: String, val fases: List<FaseSafra>)

fun agruparFasesSafra(rows: List<Map<String, String?>>): List<FaseSafra> =
    rows.groupBy { it["operacao"]?.trim()?.uppercase().orEmpty().ifBlank { "SEM OPERAÇÃO" } }.map { (fase, itens) ->
        val os = agruparPorOs(itens)
        val ini = itens.mapNotNull { it["dataInicio"]?.take(10)?.takeIf { d -> d.length == 10 } }.minOrNull()
        val fim = itens.mapNotNull { (it["dataFim"] ?: it["dataInicio"])?.take(10)?.takeIf { d -> d.length == 10 } }.maxOrNull()
        fun dm(d: String) = "${d.substring(8, 10)}/${d.substring(5, 7)}"
        FaseSafra(
            fase = fase,
            titulo = tituloProprio(fase),
            os = os,
            total = itens.sumOf { painelNum(it["realizado"]) },
            periodo = when { ini == null -> ""; fim != null && fim != ini -> "${dm(ini)} a ${dm(fim)}"; else -> dm(ini) },
        ) to (ini ?: "9999")
    }.sortedBy { it.second }.map { it.first }

@Composable
fun CartaoFasesSafra(dados: FasesDaFazenda, onEdit: (String) -> Unit, onDelete: (OsDaOperacao) -> Unit, onVer: (String) -> Unit) {
    // v1.6.27 (mockup v131) -- fases como LINHAS dentro do bloco da fazenda
    // (não mais cartões soltos); tocou na fase, abre as O.S. dela.
    var aberta by androidx.compose.runtime.saveable.rememberSaveable(dados.chave) { mutableStateOf<String?>(null) }
    // v478 (mockups 10 e 12) -- cada fase é um bloco (mesma cor e halo), recolhido, sem setinha (toque abre);
    // 10 dp entre as fases e 12 dp entre as O.S.
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        dados.fases.forEach { f ->
            val estaAberta = aberta == f.fase
            com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth()
                        .clickable { aberta = if (estaAberta) null else f.fase }
                        .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        androidx.compose.ui.text.buildAnnotatedString {
                            pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)); append(f.titulo); pop()
                            val oss = if (f.os.size == 1) f.os[0].titulo.substringBefore(" · ") else "${f.os.size} O.S."
                            append(" · $oss${if (f.periodo.isNotBlank()) " · ${f.periodo}" else ""} · ${fmtMoeda(f.total)}")
                        },
                        fontSize = 12.5.sp, modifier = Modifier.weight(1f),
                    )
                }
                if (estaAberta) Column(Modifier.padding(start = 10.dp, end = 10.dp, bottom = 6.dp)) {
                    f.os.forEach { os ->
                        CartaoOs(os = os, onEdit = { os.itens.firstOrNull()?.get("id")?.let(onEdit) }, onDelete = { onDelete(os) }, onVerItem = { r -> r["id"]?.let(onVer) })
                    }
                }
            }
        }
    }
}


/** v1.6.22 (mockup v127b) -- "752.277 kg" vira "752,3 t" (número grande em kg). */
fun kgCurtoApp(v: String): String {
    val m = Regex("""^(-?[\d.]+(?:,\d+)?) kg$""").find(v.trim()) ?: return v
    val kg = m.groupValues[1].replace(".", "").replace(",", ".").toDoubleOrNull() ?: return v
    if (kotlin.math.abs(kg) < 10000) return v
    return "%,.1f t".format(java.util.Locale("pt", "BR"), kg / 1000)
}

/** v1.6.27 (mockup v131b) -- números do bloco do Financeiro (igual à plataforma). */
fun numerosGrupoFinanceiro(rows: List<Map<String, String?>>): List<Pair<String, String>> {
    val receita = rows.firstOrNull()?.get("operacao").orEmpty().uppercase() in RECEITA_OPS
    fun quitado(r: Map<String, String?>) = !r["dataPgto"].isNullOrBlank() || !r["dataReceb"].isNullOrBlank()
    val hoje = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
    val prox = rows.filter { !quitado(it) }.mapNotNull { it["vcto"]?.take(10)?.takeIf { d -> d.length == 10 && d >= hoje } }.minOrNull()
    val entidades = rows.mapNotNull { it["entidade"]?.trim()?.takeIf { e -> e.isNotEmpty() } }.distinct().size
    return listOf(
        (if (receita) "Recebidos" else "Pagos") to "${rows.count(::quitado)}/${rows.size}",
        "Próx. vencimento" to (prox?.let { "${it.substring(8, 10)}/${it.substring(5, 7)}/${it.substring(0, 4)}" } ?: "—"),
        "Entidades" to (if (entidades > 0) entidades.toString() else "—"),
    )
}

/** v1.6.27 (mockup v131b) -- linhas do bloco do Financeiro: uma por parcela,
 *  com o valor DELA (líquido), o vencimento e o lápis de editar. */
@Composable
fun LinhasParcelasFinanceiro(rows: List<Map<String, String?>>, onVer: (String) -> Unit, onEdit: (String) -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth()) {
        rows.sortedWith(compareBy({ it["vcto"].orEmpty() }, { it["data"].orEmpty() })).forEachIndexed { i, r ->
            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Row(
                Modifier.fillMaxWidth().clickable { r["id"]?.let(onVer) }.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    val parcela = r["parcelaS"]?.takeIf { it.isNotBlank() && it != "1/1" }?.let { " · parcela $it" } ?: ""
                    Text(exibirTexto(listOfNotNull(r["entidade"]?.takeIf { it.isNotBlank() }, r["subcategoria"]?.takeIf { it.isNotBlank() }?.lowercase()?.replaceFirstChar { it.uppercase() }).joinToString(" · ")) + parcela, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    val pago = r["dataPgto"] ?: r["dataReceb"]
                    val d = (pago ?: r["vcto"])?.take(10)?.let { if (it.length == 10) "${it.substring(8, 10)}/${it.substring(5, 7)}/${it.substring(0, 4)}" else it }
                    Text(listOfNotNull(r["local"]?.takeIf { it.isNotBlank() }?.let { exibirTexto(it) }, d?.let { if (pago != null) "pago $it" else "vence $it" }).joinToString(" · "), fontSize = 11.5.sp, color = muted)
                }
                val v = painelNum(r["liquido"]?.takeIf { it.isNotBlank() } ?: r["bruto"])
                Text(fmtMoeda(v), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"))
                androidx.compose.material3.IconButton(onClick = { r["id"]?.let(onEdit) }, modifier = Modifier.size(34.dp)) {
                    androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Outlined.Edit, contentDescription = "Editar", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}


package com.bragro.mobile.ui.domain

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Print
import com.bragro.mobile.ui.theme.Card
import androidx.compose.material3.CircularProgressIndicator
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.model.GenericChartData
import com.bragro.mobile.data.model.ModuleChartsResponse
import com.bragro.mobile.data.repo.ChartsRepository
import com.bragro.mobile.ui.print.HtmlPrinter
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

// Réplica mobile do bloco "Gráficos" (ModuleChartsPanel) -- colapsável,
// fechado por padrão, só busca dados quando o usuário abre (mesmo critério
// de performance do site: "o custo só existe se o usuário realmente
// clicar"). Aparece em QUALQUER módulo -- alguns simplesmente não têm
// nenhum gráfico extra (cobrancas/nfse, por exemplo) e mostram "nenhum
// gráfico disponível", igual ao site.
class ModuleChartsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ChartsRepository(app)
    var data = mutableStateOf<ModuleChartsResponse?>(null)
        private set
    var loading = mutableStateOf(false)
        private set
    var loaded = mutableStateOf(false)
        private set

    private var chave: String? = null

    /** v491 (plataforma v542) -- [sub] = categoria aberta: gráficos próprios dela. */
    fun load(domainId: String, sub: String? = null) {
        val k = "$domainId|${sub.orEmpty()}"
        if (k != chave) { chave = k; loaded.value = false; data.value = null }
        if (loaded.value || loading.value) return
        loading.value = true
        viewModelScope.launch {
            data.value = repo.fetch(domainId, sub = sub)
            loading.value = false
            loaded.value = true
        }
    }
}

@Composable
fun ModuleChartsCard(domainId: String, viewModel: ModuleChartsViewModel = viewModel(), showHeader: Boolean = true, sub: String? = null) {
    // Quando chamado sem cabeçalho (showHeader = false), quem controla se
    // este bloco aparece ou não é a fileira de ícones do módulo
    // (ModuleIconRow) -- então já nasce "aberto", sem precisar de um
    // segundo toque no cabeçalho pra revelar o conteúdo.
    var open by remember { mutableStateOf(!showHeader) }
    LaunchedEffect(open, sub) { if (open) viewModel.load(domainId, sub) }

    val data by viewModel.data
    val loading by viewModel.loading
    val loaded by viewModel.loaded

    // Sem Card "por fora" envolvendo o painel inteiro -- pedido do usuário
    // ("em gráficos retire a borda externa que abrange todos os blocos de
    // gráficos... aplique esse padrão em todos os gráficos do app nativo"):
    // cada gráfico já é seu próprio Card (GenericChartBlock/BarChartBlock/
    // TableChartBlock abaixo), então essa borda de fora só duplicava a
    // borda (card dentro de card), mesmo critério já usado em Dados/
    // Operações/Arquivos (ver FinanceiroCategoryBlock).
    Column(modifier = Modifier.fillMaxWidth()) {
            if (showHeader) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(com.bragro.mobile.ui.domain.IconeGraficos, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    Text("Gráficos", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    com.bragro.mobile.ui.domain.CantoL(open)
                }
            }
            if (open) {
                val context = LocalContext.current
                val generic = data?.generic
                val extras = data?.extras.orEmpty().mapNotNull { parseChartSpec(it) }
                // Cards ocupando a largura CHEIA -- pedido do usuário
                // ("expanda lateralmente cada bloco"): antes dividiam a
                // linha com uma coluna de ícones Imprimir/PDF compartilhada
                // do lado de fora (48dp fixos "roubados" de largura); agora
                // cada card tem seus próprios ícones lá dentro (ver
                // ChartPrintActions abaixo), então não sobra mais nenhuma
                // coluna externa disputando espaço -- cada bloco cresce até
                // o limite da tela.
                Column(
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Eficiência de Frota (L/h por máquina) mora dentro
                    // deste mesmo bloco colapsável -- pedido do usuário
                    // ("esconda o gráfico eficiência de frota dentro do
                    // bloco gráficos"), em vez de um card próprio sempre
                    // visível na lista. Ganha seu próprio bloco também.
                    if (domainId == "frota") FleetEfficiencyCard()
                    when {
                        loading && !loaded -> Text("Carregando gráficos...", style = MaterialTheme.typography.bodySmall)
                        data == null -> Text("Sem conexão. Tente de novo.", style = MaterialTheme.typography.bodySmall)
                        else -> {
                            if (generic == null && extras.isEmpty() && domainId != "frota") {
                                Text("Sem gráficos neste módulo.", style = MaterialTheme.typography.bodySmall)
                            }
                            // Ícones Imprimir/PDF individuais por bloco, no
                            // canto superior direito -- pedido do usuário
                            // ("dentro do bloco coloque os ícones imprimir e
                            // pdf no canto superior direito lateral, faça
                            // isso individualmente em cada bloco"): cada
                            // Card exporta só o SEU próprio gráfico (não mais
                            // todos juntos de uma vez).
                            if (generic != null && generic.data.isNotEmpty()) {
                                BlocoGrafico(
                                    titulo = generic.title,
                                    onPrint = { HtmlPrinter.printCharts(context, "${rotuloModulo(domainId)} · ${generic.title}", listOf(genericToPrintData(generic))) },
                                    onPdf = { HtmlPrinter.exportChartsPdfDirect(context, "${rotuloModulo(domainId)} · ${generic.title}", listOf(genericToPrintData(generic))) },
                                ) { GenericChartBlock(generic) }
                            }
                            extras.forEach { spec ->
                                val title = when (spec) { is ChartSpec.Bar -> spec.title; is ChartSpec.Table -> spec.title }
                                BlocoGrafico(
                                    titulo = title,
                                    onPrint = { HtmlPrinter.printCharts(context, "${rotuloModulo(domainId)} · $title", listOf(specToPrintData(spec))) },
                                    onPdf = { HtmlPrinter.exportChartsPdfDirect(context, "${rotuloModulo(domainId)} · $title", listOf(specToPrintData(spec))) },
                                ) {
                                    when (spec) {
                                        is ChartSpec.Bar -> BarChartBlock(spec)
                                        is ChartSpec.Table -> TableChartBlock(spec)
                                    }
                                }
                            }
                        }
                    }
                }
            }
    }
}

// Ícones Imprimir/PDF dentro de cada bloco individual -- pedido do usuário
// (ver comentário no Card acima). Botões pequenos (32dp/18dp) pra não pesar
// visualmente em cima do título do gráfico logo abaixo.
@Composable
private fun ChartPrintActions(onPrint: () -> Unit, onPdf: () -> Unit) {
    // v46 -- Imprimir e PDF num bloco só, com divisória no meio.
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
        com.bragro.mobile.ui.domain.PrintPdfSegmentedButton(onPrint = onPrint, onPdf = onPdf, rotulos = false, compacto = true)
    }
}

/** Converte UM gráfico (genérico ou extra) pra tabela simples de
 * título+linhas, usada pelos ícones Imprimir/PDF de cada bloco -- os dados
 * são os mesmos exibidos na tela. Além da tabela, gráficos do tipo "bar"
 * também preenchem barCategories/barSeries -- bug real reportado pelo
 * usuário ("gráficos não aparecem na pré-visualização da impressora, apenas
 * tabela, e também não aparecem em PDF"): antes SÓ existia a tabela aqui,
 * nunca a barra/gráfico visual em si (diferente do site, que imprime o
 * próprio DOM do gráfico via window.print() -- ver printable-chart-card.tsx).
 * HtmlPrinter usa esses dois campos pra desenhar a mesma barra que aparece
 * na tela (SimpleBarChart) tanto no HTML de impressão quanto no PDF direto.
 * ChartSpec.Table fica de fora (barCategories vazio) -- não é um gráfico de
 * barras na tela também, TableChartBlock já é só uma lista de campos. */
// v63 -- nome do módulo no título do PDF/impressão (antes saía o id, ex.: "estoque").
private val ROTULOS_MODULO = mapOf(
    "financeiro" to "Financeiro", "pedidos" to "Pedidos", "estoque" to "Estoque", "safra" to "Atividades",
    "planejamentosafra" to "Planejamento de Safra", "colheita" to "Colheita", "romaneios" to "Romaneios",
    "cotacoesfornecedores" to "Cotações de preços", "contratos" to "Contratos", "inventario" to "Inventário",
    "frota" to "Frota", "rh" to "RH", "receituarios" to "Receituários", "pragas" to "Pragas",
    "controleinterno" to "Controle Interno", "clima" to "Clima", "caixainterno" to "Caixa Interno",
    "cobrancas" to "Cobranças", "nfse" to "NFS-e", "pecuaria" to "Pecuária", "pastagem" to "Pastagem",
    "maodeobra" to "Mão de Obra e Familiar", "pivos" to "Pivôs de Irrigação", "silos" to "Silos",
)
private fun rotuloModulo(domainId: String): String =
    ROTULOS_MODULO[domainId] ?: domainId.replaceFirstChar { it.uppercase() }

/** v63 -- número no formato brasileiro (73.276 · 1.234,5); dinheiro com R$.
 * Gráfico com "(R$)" no nome também é dinheiro. */
private fun valorBr(v: Double, money: Boolean): String =
    if (money) formatChartValue(v, true)
    else if (v == kotlin.math.floor(v)) java.text.NumberFormat.getIntegerInstance(java.util.Locale("pt", "BR")).format(v.toLong())
    else java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 2 }.format(v)

private fun ehDinheiro(money: Boolean, titulo: String): Boolean = money || titulo.contains("(R$)") || titulo.contains("R$/")

private fun genericToPrintData(generic: GenericChartData): HtmlPrinter.ChartPrintData {
    val money = ehDinheiro(generic.isMoney, generic.title)
    return HtmlPrinter.ChartPrintData(
        title = generic.title,
        headers = listOf("Item", if (money) "Valor (R$)" else "Quantidade"),
        rows = generic.data.map { listOf(it.name, valorBr(it.value, money)) },
        barCategories = generic.data.map { it.name },
        barSeries = listOf("Valor" to generic.data.map { it.value }),
        isMoney = money,
    )
}

private fun specToPrintData(spec: ChartSpec): HtmlPrinter.ChartPrintData = when (spec) {
    is ChartSpec.Bar -> HtmlPrinter.ChartPrintData(
        title = spec.title,
        headers = listOf("Categoria") + spec.series.map { it.second },
        rows = spec.categories.mapIndexed { i, cat ->
            listOf(cat) + spec.series.map { (_, _, values) -> valorBr(values.getOrElse(i) { 0.0 }, ehDinheiro(spec.money, spec.title)) }
        },
        barCategories = spec.categories,
        barSeries = spec.series.map { (_, label, values) -> label to values },
        isMoney = ehDinheiro(spec.money, spec.title),
    )
    is ChartSpec.Table -> HtmlPrinter.ChartPrintData(
        title = spec.title,
        headers = spec.columns.map { it.second },
        rows = spec.rows.map { row -> spec.columns.map { (_, label, _) -> row[label] ?: "—" } },
    )
}

@Composable
private fun GenericChartBlock(data: GenericChartData) {
    Column {
        Text(com.bragro.mobile.ui.domain.exibirTexto(data.title), fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 6.dp))
        SimpleBarChart(
            categories = data.data.map { it.name },
            series = listOf(BarSeries("valor", data.data.map { it.value }, defaultSeriesColor(0))),
            isMoney = ehDinheiro(data.isMoney, data.title),
        )
    }
}

@Composable
private fun BarChartBlock(spec: ChartSpec.Bar) {
    Column {
        TituloGraficoComDica(spec.title, spec.description, modifier = Modifier.padding(bottom = 6.dp))
        SimpleBarChart(
            categories = spec.categories,
            series = spec.series.mapIndexed { i, (_, label, values) -> BarSeries(label, values, defaultSeriesColor(i)) },
            isMoney = ehDinheiro(spec.money, spec.title),
        )
    }
}

@Composable
private fun TableChartBlock(spec: ChartSpec.Table) {
    Column {
        TituloGraficoComDica(spec.title, spec.description, modifier = Modifier.padding(bottom = 6.dp))
        spec.rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                spec.columns.forEach { (_, label, value) ->
                    Text("$label: ${row[label] ?: "—"}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

// -- Parsing de ExtraChartSpec (JSON bruto -> sealed class Kotlin) --

sealed class ChartSpec {
    data class Bar(
        val title: String,
        val description: String,
        val money: Boolean,
        val categories: List<String>,
        /** Triple(key, label, values) por série, values alinhado com categories. */
        val series: List<Triple<String, String, List<Double>>>,
    ) : ChartSpec()

    data class Table(
        val title: String,
        val description: String,
        /** Triple(key, label, money) por coluna. */
        val columns: List<Triple<String, String, Boolean>>,
        /** Cada linha: label da coluna -> valor já formatado como String. */
        val rows: List<Map<String, String>>,
    ) : ChartSpec()
}

private fun parseChartSpec(obj: JsonObject): ChartSpec? {
    val kind = obj["kind"]?.jsonPrimitive?.contentOrNull ?: return null
    val title = obj["title"]?.jsonPrimitive?.contentOrNull ?: return null
    val description = obj["description"]?.jsonPrimitive?.contentOrNull ?: ""
    val dataRows = obj["data"]?.jsonArray.orEmpty().mapNotNull { it as? JsonObject }

    return when (kind) {
        "bar" -> {
            val dataKey = obj["dataKey"]?.jsonPrimitive?.contentOrNull ?: return null
            val money = obj["money"]?.jsonPrimitive?.booleanOrNull ?: false
            val seriesSpecs = obj["series"]?.jsonArray.orEmpty().mapNotNull { s ->
                val sObj = s as? JsonObject ?: return@mapNotNull null
                val key = sObj["key"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                val label = sObj["label"]?.jsonPrimitive?.contentOrNull ?: key
                key to label
            }
            val categories = dataRows.map { it[dataKey]?.jsonPrimitive?.contentOrNull ?: "—" }
            val series = seriesSpecs.map { (key, label) ->
                Triple(key, label, dataRows.map { it[key]?.jsonPrimitive?.doubleOrNull ?: 0.0 })
            }
            ChartSpec.Bar(title, description, money, categories, series)
        }
        "table" -> {
            val columnSpecs = obj["columns"]?.jsonArray.orEmpty().mapNotNull { c ->
                val cObj = c as? JsonObject ?: return@mapNotNull null
                val key = cObj["key"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                val label = cObj["label"]?.jsonPrimitive?.contentOrNull ?: key
                val money = cObj["money"]?.jsonPrimitive?.booleanOrNull ?: false
                Triple(key, label, money)
            }
            val rows = dataRows.map { row ->
                columnSpecs.associate { (key, label, money) ->
                    val raw = row[key]?.jsonPrimitive?.contentOrNull
                    val display = if (raw == null) "—" else if (money) formatChartValue(raw.toDoubleOrNull() ?: 0.0, true) else raw
                    label to display
                }
            }
            ChartSpec.Table(title, description, columnSpecs, rows)
        }
        else -> null
    }
}

/** v271 (site v315, item 3) -- frase do gráfico no ⓘ ao lado do título; se
 * for igual ao título, some. */
@androidx.compose.runtime.Composable
fun TituloGraficoComDica(titulo: String, descricao: String, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    fun norm(t: String) = java.text.Normalizer.normalize(t.lowercase(), java.text.Normalizer.Form.NFD).replace(Regex("[\\u0300-\\u036f]"), "").replace(Regex("[^a-z0-9]+"), " ").trim()
    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, modifier = modifier) {
        if (titulo.isNotBlank()) com.bragro.mobile.ui.i18n.Text(titulo, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
        if (descricao.isNotBlank() && norm(descricao) != norm(titulo)) {
            androidx.compose.foundation.layout.Spacer(androidx.compose.ui.Modifier.width(6.dp))
            com.bragro.mobile.ui.theme.DicaInfo(descricao)
        }
    }
}

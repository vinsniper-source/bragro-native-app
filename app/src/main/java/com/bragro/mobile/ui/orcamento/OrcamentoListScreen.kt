package com.bragro.mobile.ui.orcamento

import com.bragro.mobile.ui.domain.porData
import androidx.compose.material.icons.outlined.FilterAltOff
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.RequestQuote
import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowDown
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowUp
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.ViewAgenda
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.OutlinedButton
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.TextButton
import com.bragro.mobile.ui.theme.TopoBarra as TopAppBar
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.model.ColumnConfig
import com.bragro.mobile.data.model.OrcamentoData
import com.bragro.mobile.data.repo.OrcamentoRepository
import com.bragro.mobile.data.export.XlsxWriter
import com.bragro.mobile.ui.domain.ColumnsPickerButton
import com.bragro.mobile.ui.domain.LabeledIconButton
import com.bragro.mobile.ui.domain.ModuleBlockSpec
import com.bragro.mobile.ui.domain.ModuleCategoryTabs
import com.bragro.mobile.ui.domain.ModuleIconButton
import com.bragro.mobile.ui.domain.ModuleIconItem
import com.bragro.mobile.ui.domain.PeriodoCategoria
import com.bragro.mobile.ui.domain.BarSeries
import com.bragro.mobile.ui.domain.SimpleBarChart
import com.bragro.mobile.ui.domain.genericPeriodoRange
import com.bragro.mobile.ui.domain.isoDateOnly
import com.bragro.mobile.ui.domain.isoDateToBr
import com.bragro.mobile.ui.print.HtmlPrinter
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import com.bragro.mobile.ui.util.shareBinaryFile
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Lista/histórico de Orçamentos (Task #710, achado de auditoria de paridade
 * site-vs-native: só existia a tela "Novo Orçamento" -- OrcamentoScreen.kt --
 * o usuário conseguia lançar (inclusive via OCR) mas não via/filtrava/
 * conferia orçamentos antigos pelo app, só pelo site, ver orcamento-client.tsx).
 * Reaproveita OrcamentoRepository.listar() (já existia, usado só por
 * "Copiar último registro" dentro do form) e o mesmo padrão de
 * filtro/período/alternância Tabela-Bloco/impressão do resto do app (ver
 * DomainListScreen.kt) -- só que numa tela própria, já que Orçamentos não é
 * um domínio genérico do registry (tabela própria Orcamento/OrcamentoItem).
 *
 * Sem cache offline de propósito, mesmo critério do resto do módulo (ver
 * OrcamentoRepository.kt): recarrega do servidor sempre que a tela abre.
 *
 * "Fornecedor" não aparece como coluna/filtro aqui -- o payload de
 * listOrcamentosAction() (site) só devolve fornecedorId (FK crua, sem
 * include do Partner), e não existe hoje nenhum endpoint mobile que resolva
 * esse id pro nome (o dropdown de Fornecedor do form usa texto livre da
 * categoria "entidades_financeiro", não os ids de Partner já gravados). Sem
 * essa peça de infraestrutura, mostrar um ID cru seria pior que omitir.
 */
class OrcamentoListViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = OrcamentoRepository(app)

    var orcamentos = mutableStateOf<List<OrcamentoData>>(emptyList())
        private set
    var carregando = mutableStateOf(true)
        private set
    var erro = mutableStateOf<String?>(null)
        private set

    init { carregar() }

    fun carregar() {
        carregando.value = true
        erro.value = null
        viewModelScope.launch {
            val resposta = repository.listar()
            carregando.value = false
            if (resposta == null || !resposta.ok) {
                erro.value = resposta?.error ?: "Sem conexão. Tente de novo."
                return@launch
            }
            orcamentos.value = resposta.orcamentos ?: emptyList()
        }
    }
}

private val STATUS_FILTRO_OPTIONS = listOf("PENDENTE_NF" to "Pendente NF", "FATURADO" to "Faturado")

// "Orçamentos, force aparecer os outros ícones de dados, operações e
// arquivos" -- pedido do usuário (imagem 3): faltavam Gráficos/Colunas/
// Recolher no bloco Dados, únicos 3 dos 5 ícones padrão (Gráficos/Filtros/
// Colunas/Recolher/Tabela) que essa tela -- por ter form próprio fora do
// motor genérico DomainListScreen.kt -- nunca tinha ganho. ColumnsPickerButton
// é o MESMO componente usado pelos módulos genéricos, só que aqui com uma
// lista fixa de colunas (Orçamentos não tem ColumnConfig de verdade, é
// OrcamentoData/OrcamentoItem com tabela própria).
private val ORCAMENTO_COLUMNS = listOf(
    ColumnConfig(key = "data", label = "Data", type = "date"),
    ColumnConfig(key = "numero", label = "Nº Orçamento", type = "text"),
    ColumnConfig(key = "requisicao", label = "Requisição", type = "text"),
    ColumnConfig(key = "autorizado", label = "Autorizado por", type = "text"),
    ColumnConfig(key = "itens", label = "Itens", type = "number"),
    ColumnConfig(key = "total", label = "Total", type = "number"),
    ColumnConfig(key = "status", label = "Status", type = "text"),
)

private fun formatoMoeda(valor: Double): String =
    com.bragro.mobile.ui.i18n.MoedaApp.formatar(valor)

private fun totalOrcamento(o: OrcamentoData): Double = o.itens.sumOf { it.quantidade * it.valorUnitario }

private fun formatQtdSimples(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString().replace(".", ",")

// Mesmo padrão de dropdown por texto usado no form (OrcamentoScreen.kt) --
// cópia file-private, sem conflito de nome (top-level "private" em Kotlin é
// visível só dentro do próprio arquivo).
@Composable
private fun StringDropdown(
    label: String,
    value: String?,
    options: List<String>,
    placeholder: String,
    allowEmpty: Boolean = false,
    onSelect: (String?) -> Unit,
) {
    SearchableDropdownField(
        value = value ?: "",
        label = label,
        options = remember(options) { options.map { it to it } },
        onSelect = { picked -> onSelect(picked.ifEmpty { null }) },
        placeholder = placeholder,
        emptyOptionLabel = if (allowEmpty) " " else null,
    )
}

@Composable
private fun OrcamentoStatusBadge(status: String) {
    val faturado = status == "FATURADO"
    if (faturado) com.bragro.mobile.ui.domain.SeloIcone("Faturado", "ok")
    else com.bragro.mobile.ui.theme.IconeBalao("Pendente NF") { com.bragro.mobile.ui.domain.IconeStatus(1, descricao = "Pendente NF") }
}

@Composable
private fun OrcamentoCard(o: OrcamentoData, expanded: Boolean = true, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            com.bragro.mobile.ui.domain.TituloBloco(o.numeroOrcamento?.let { "Orçamento $it" } ?: "Orçamento sem número") { OrcamentoStatusBadge(o.status) }
            com.bragro.mobile.ui.domain.LinhaValor(isoDateToBr(isoDateOnly(o.data)), formatoMoeda(totalOrcamento(o)), tamanho = 14.5f)
            if (!expanded) return@Column
            com.bragro.mobile.ui.domain.BlocoInterno(espaco = 5.dp) {
                if (!o.requisicao.isNullOrBlank()) com.bragro.mobile.ui.domain.LinhaValor("Requisição", o.requisicao)
                if (!o.autorizadoPorNome.isNullOrBlank()) com.bragro.mobile.ui.domain.LinhaValor("Autorizado por", o.autorizadoPorNome)
                com.bragro.mobile.ui.domain.LinhaValor("Itens", o.itens.size.toString())
            }
        }
    }
}

@Composable
private fun TableCell(text: String, width: Dp, bold: Boolean = false) {
    Text(
        text,
        modifier = Modifier.width(width).padding(horizontal = 4.dp),
        style = MaterialTheme.typography.bodySmall,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    )
}

// Vista "Tabela" -- linhas mais compactas que os cards de bloco, mesmo par de
// alternância (ícone+rótulo Tabela/Bloco) já usado no resto do app (ver
// DomainListScreen.kt). Rolagem em 2 eixos (fillMaxSize horizontal + vertical
// dentro) porque as 7 colunas não cabem na largura de um aparelho -- lista já
// vem limitada a 200 registros do servidor (listOrcamentosAction), então não
// compensa a complexidade de um LazyColumn com ScrollState horizontal
// compartilhado só pra esse volume.
@Composable
private fun OrcamentoTable(orcamentos: List<OrcamentoData>, visibleKeys: Set<String> = ORCAMENTO_COLUMNS.map { it.key }.toSet(), onClick: (OrcamentoData) -> Unit) {
    Box(modifier = Modifier.fillMaxSize().horizontalScroll(rememberScrollState())) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) {
            Row(modifier = Modifier.padding(vertical = 6.dp)) {
                if (visibleKeys.contains("data")) TableCell("Data", 84.dp, bold = true)
                if (visibleKeys.contains("numero")) TableCell("Nº Orçamento", 110.dp, bold = true)
                if (visibleKeys.contains("requisicao")) TableCell("Requisição", 100.dp, bold = true)
                if (visibleKeys.contains("autorizado")) TableCell("Autorizado por", 130.dp, bold = true)
                if (visibleKeys.contains("itens")) TableCell("Itens", 50.dp, bold = true)
                if (visibleKeys.contains("total")) TableCell("Total", 110.dp, bold = true)
                if (visibleKeys.contains("status")) TableCell("Status", 110.dp, bold = true)
            }
            HorizontalDivider()
            orcamentos.forEach { o ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onClick(o) }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (visibleKeys.contains("data")) TableCell(isoDateToBr(isoDateOnly(o.data)), 84.dp)
                    if (visibleKeys.contains("numero")) TableCell(o.numeroOrcamento ?: "—", 110.dp)
                    if (visibleKeys.contains("requisicao")) TableCell(o.requisicao ?: "—", 100.dp)
                    if (visibleKeys.contains("autorizado")) TableCell(o.autorizadoPorNome ?: "—", 130.dp)
                    if (visibleKeys.contains("itens")) TableCell(o.itens.size.toString(), 50.dp)
                    if (visibleKeys.contains("total")) TableCell(formatoMoeda(totalOrcamento(o)), 110.dp)
                    if (visibleKeys.contains("status")) Box(modifier = Modifier.width(110.dp)) { OrcamentoStatusBadge(o.status) }
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun OrcamentoViewDialog(o: OrcamentoData, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { com.bragro.mobile.ui.domain.TituloJanela(o.numeroOrcamento?.let { "Orçamento $it" } ?: "Orçamento", onFechar = onDismiss) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                com.bragro.mobile.ui.domain.BlocoInterno(espaco = 6.dp) {
                    com.bragro.mobile.ui.domain.LinhaValor("Data", isoDateToBr(isoDateOnly(o.data)))
                    if (!o.requisicao.isNullOrBlank()) com.bragro.mobile.ui.domain.LinhaValor("Requisição", o.requisicao)
                    if (!o.autorizadoPorNome.isNullOrBlank()) com.bragro.mobile.ui.domain.LinhaValor("Autorizado por", o.autorizadoPorNome)
                    com.bragro.mobile.ui.domain.LinhaValor("Status", if (o.status == "FATURADO") "Faturado" else "Pendente NF")
                }
                o.itens.forEach { item ->
                    com.bragro.mobile.ui.domain.BlocoInterno(espaco = 4.dp) {
                        com.bragro.mobile.ui.domain.LinhaValor(com.bragro.mobile.ui.domain.exibirTexto(item.item), formatoMoeda(item.quantidade * item.valorUnitario), tamanho = 13.5f)
                        Text("${formatQtdSimples(item.quantidade)}${if (!item.unidade.isNullOrBlank()) " ${item.unidade.lowercase()}" else ""} x ${formatoMoeda(item.valorUnitario)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                com.bragro.mobile.ui.domain.LinhaValor("Total", formatoMoeda(totalOrcamento(o)), tamanho = 15f)
                if (!o.observacoes.isNullOrBlank()) Text(o.observacoes, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun FiltroDialog(statusAtual: String?, onDismiss: () -> Unit, onAplicar: (String?) -> Unit) {
    var status by remember { mutableStateOf(statusAtual) }
    AlertDialog(
        onDismissRequest = onDismiss,
        // v278 (mockup v337) -- ✓ aplicar e ✕ cancelar na linha do título.
        modifier = Modifier.fillMaxWidth(0.88f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        title = { com.bragro.mobile.ui.domain.TituloJanela("Filtros", onFechar = onDismiss) { com.bragro.mobile.ui.domain.SalvarIcone(onClick = { onAplicar(status) }, descricao = "Aplicar") } },
        text = {
            StringDropdown(
                label = "Status",
                value = STATUS_FILTRO_OPTIONS.firstOrNull { it.first == status }?.second,
                options = STATUS_FILTRO_OPTIONS.map { it.second },
                placeholder = "Todos",
                allowEmpty = true,
                onSelect = { picked -> status = STATUS_FILTRO_OPTIONS.firstOrNull { it.second == picked }?.first },
            )
        },
        confirmButton = {},
    )
}

// Mesmas categorias rápidas do Período do site (PERIODOS em
// orcamento-client.tsx), calculadas em cima de genericPeriodoRange
// (ui/domain/PeriodoFilters.kt) -- reaproveitado em vez de duplicar a lógica
// de janela de datas.
private val PERIODO_RAPIDO = listOf(
    PeriodoCategoria.DIARIO to "Hoje",
    PeriodoCategoria.SEMANAL to "7 dias",
    PeriodoCategoria.QUINZENAL to "15 dias",
    PeriodoCategoria.MENSAL to "Este mês",
    PeriodoCategoria.TRIMESTRAL to "3 meses",
    PeriodoCategoria.ANUAL to "1 ano",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PeriodoDialog(from: String, to: String, onDismiss: () -> Unit, onAplicar: (String, String) -> Unit) {
    // v285 (mockup v359 item 14) -- datas no formato brasileiro na tela.
    var deInput by remember { mutableStateOf(com.bragro.mobile.ui.domain.isoDateToBr(from)) }
    var ateInput by remember { mutableStateOf(com.bragro.mobile.ui.domain.isoDateToBr(to)) }
    var escolhido by remember { mutableStateOf<PeriodoCategoria?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        // v278 (mockup v337) -- ⌫ limpar, ✓ aplicar e ✕ na linha do título;
        // atalhos em texto com traço verde só no escolhido; aviso no ⓘ.
        modifier = Modifier.fillMaxWidth(0.88f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        title = {
            com.bragro.mobile.ui.domain.TituloJanela("Período", onFechar = onDismiss, dica = "Filtra pela data do orçamento.") {
                androidx.compose.material3.IconButton(onClick = { onAplicar("", "") }) {
                    com.bragro.mobile.ui.domain.IconeNegrito(androidx.compose.material.icons.Icons.Outlined.FilterAltOff, contentDescription = "Limpar filtro", tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp) // v280 (mockup v339) -- sem dois X na linha
                }
                com.bragro.mobile.ui.domain.SalvarIcone(onClick = { onAplicar(com.bragro.mobile.ui.domain.brDateToIso(deInput.trim()), com.bragro.mobile.ui.domain.brDateToIso(ateInput.trim())) }, descricao = "Aplicar")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PERIODO_RAPIDO.forEach { (categoria, label) ->
                        Column(
                            modifier = Modifier.width(androidx.compose.foundation.layout.IntrinsicSize.Max).clickable {
                                val (f, t) = genericPeriodoRange(categoria)
                                deInput = com.bragro.mobile.ui.domain.isoDateToBr(f)
                                ateInput = com.bragro.mobile.ui.domain.isoDateToBr(t)
                                escolhido = categoria
                            },
                        ) {
                            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            HorizontalDivider(thickness = 1.5.dp, color = if (escolhido == categoria) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent)
                        }
                    }
                }
                OutlinedTextField(
                    value = deInput,
                    onValueChange = { deInput = it },
                    label = { Text("De") },
                    placeholder = { Text("dd/mm/aaaa") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = ateInput,
                    onValueChange = { ateInput = it },
                    label = { Text("Até") },
                    placeholder = { Text("dd/mm/aaaa") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
            }
        },
        confirmButton = {},
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrcamentoListScreen(onBack: () -> Unit, onNovo: () -> Unit, viewModel: OrcamentoListViewModel = viewModel()) {
    val ordem = com.bragro.mobile.ui.domain.rememberOrdem("orcamentos", padrao = true) // v582
    val orcamentos by viewModel.orcamentos
    val carregando by viewModel.carregando
    val erro by viewModel.erro
    val context = LocalContext.current

    var statusFiltro by remember { mutableStateOf<String?>(null) }
    var dateFrom by remember { mutableStateOf("") }
    var dateTo by remember { mutableStateOf("") }
    var tableView by remember { mutableStateOf(false) }
    var showFiltroDialog by remember { mutableStateOf(false) }
    var showPeriodoDialog by remember { mutableStateOf(false) }
    var viewingOrcamento by remember { mutableStateOf<OrcamentoData?>(null) }
    // 3 ícones que faltavam no bloco Dados -- pedido do usuário ("force
    // aparecer os outros ícones de dados, operações e arquivos"): Gráficos
    // (barra Pendente NF x Faturado), Colunas (ColumnsPickerButton, mesmo
    // componente dos módulos genéricos) e Recolher (esconde o miolo dos
    // cards, não afeta a vista Tabela que já tem suas próprias colunas).
    var showCharts by remember { mutableStateOf(false) }
    var cardsExpanded by remember { mutableStateOf(true) }
    var visibleColumnKeys by remember { mutableStateOf(ORCAMENTO_COLUMNS.map { it.key }.toSet()) }

    val filtered = remember(orcamentos, statusFiltro, dateFrom, dateTo) {
        orcamentos.filter { o ->
            if (statusFiltro != null && o.status != statusFiltro) return@filter false
            val dia = isoDateOnly(o.data).take(10)
            if (dateFrom.isNotBlank() && dia < dateFrom) return@filter false
            if (dateTo.isNotBlank() && dia > dateTo) return@filter false
            true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Column {
                        com.bragro.mobile.ui.domain.BackNavButton()
                    }
                },
                title = { androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                    // v21 -- ícone verde do módulo ao lado do título.
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
                        // v274 (mockup v329) -- sem ícone ao lado do título.

                    Column {
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text("Orçamentos", maxLines = 1, overflow = TextOverflow.Clip, color = MaterialTheme.colorScheme.onSurface)
                            com.bragro.mobile.ui.theme.DicaInfo("Pendente NF aguarda a nota mãe para conciliação.") // v275 (mockup v330)
                        }
                    }
                
                    }
                } },
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    // v274 (mockup v329) -- novo orçamento: ícone com "+" na linha do título.
                    Column {
                        com.bragro.mobile.ui.domain.BotaoTopo(onClick = onNovo) { // v468 -- "+" sem recorte
                            androidx.compose.foundation.layout.Box {
                                com.bragro.mobile.ui.domain.IconeNegrito(androidx.compose.material.icons.Icons.Outlined.RequestQuote, contentDescription = "Novo orçamento", tint = MaterialTheme.colorScheme.primary, size = 22.dp) // v460 (mockup v469) -- verde
                                Text("+", fontSize = 13.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd).offset(x = 8.dp, y = (-9).dp))
                            }
                        }
                    }
                    Column {
                        /* v275 (mockup v331) -- sem casinha na página inicial do módulo */
                    }
                } },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Barra oval (pill) Dados/Operações/Arquivos -- mesmo padrão
            // ModuleCategoryTabs usado em Cotações/Receituários/Safra etc.
            // (DomainListScreen.kt), em vez do antigo par de Text+
            // EqualWidthBlockRow empilhados -- pedido do usuário ("replique
            // a imagem 5 com dados, operações e arquivos" em Orçamentos,
            // que tem tela própria fora do motor genérico DomainListScreen,
            // por isso ModuleBlockSpec/ModuleCategoryTabs tiveram o
            // `private` removido lá pra serem reaproveitados aqui). Agora
            // com Arquivos (Excel/PDF), que antes faltava.
            val dadosBlock = ModuleBlockSpec("Dados", vertical = false, badgeCount = if (statusFiltro != null) 1 else 0) {
                // Ordem igual à do motor genérico (DomainListScreen.kt):
                // Gráficos / Filtros / Colunas / Recolher / Tabela -- faltavam
                // 3 desses aqui porque Orçamentos tem tela própria, fora do
                // motor genérico ("force aparecer os outros ícones de dados").
                ModuleIconButton(
                    ModuleIconItem("charts", com.bragro.mobile.ui.domain.IconeGraficos, "Gráficos", active = showCharts),
                ) { showCharts = !showCharts }
                ModuleIconButton(
                    ModuleIconItem("filtros", com.bragro.mobile.ui.domain.IconesVazados.FilterAlt, "Filtros", active = statusFiltro != null, badgeCount = if (statusFiltro != null) 1 else 0),
                ) { showFiltroDialog = true }
                ColumnsPickerButton(ORCAMENTO_COLUMNS, visibleColumnKeys) { visibleColumnKeys = it }
                LabeledIconButton(
                    icon = com.bragro.mobile.ui.domain.IconesVazados.ViewList,
                    label = "Registros",
                    active = cardsExpanded,
                    onClick = { cardsExpanded = !cardsExpanded },
                )
                LabeledIconButton(
                    icon = if (tableView) Icons.Outlined.ViewAgenda else com.bragro.mobile.ui.domain.IconesVazados.TableChart,
                    label = if (tableView) "Bloco" else "Tabela",
                    onClick = { tableView = !tableView },
                )
            }
            val operacoesBlock = ModuleBlockSpec("Operações", vertical = false) {
                LabeledIconButton(icon = Icons.Outlined.Refresh, label = "Atualizar", loading = carregando, onClick = { viewModel.carregar() })
                ModuleIconButton(
                    ModuleIconItem("periodo", Icons.Outlined.CalendarMonth, "Período", active = dateFrom.isNotBlank() || dateTo.isNotBlank()),
                ) { showPeriodoDialog = true }
                com.bragro.mobile.ui.domain.NuvemButton() // label = "Nuvem"
            }
            val arquivosBlock = ModuleBlockSpec("Arquivos", vertical = false) {
                // v215 -- Imprimir/PDF/Excel num só "Exportar" com lista.
                com.bragro.mobile.ui.domain.ExportarMenu {
                LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconesVazados.Print, label = "Imprimir", onClick = { run {
val headers = listOf("Data", "Nº Orçamento", "Requisição", "Autorizado por", "Itens", "Total", "Status")
                                val rows = filtered.map { o ->
                                    listOf(
                                        isoDateToBr(isoDateOnly(o.data)),
                                        o.numeroOrcamento ?: "",
                                        o.requisicao ?: "",
                                        o.autorizadoPorNome ?: "",
                                        o.itens.size.toString(),
                                        formatoMoeda(totalOrcamento(o)),
                                        if (o.status == "FATURADO") "Faturado" else "Pendente NF",
                                    )
                                }
                                HtmlPrinter.printSimpleTable(context, "Orçamentos", headers, rows) } })
                val headers = listOf("Data", "Nº Orçamento", "Requisição", "Autorizado por", "Itens", "Total", "Status")
                val rows = filtered.map { o ->
                    listOf(
                        isoDateToBr(isoDateOnly(o.data)),
                        o.numeroOrcamento ?: "",
                        o.requisicao ?: "",
                        o.autorizadoPorNome ?: "",
                        o.itens.size.toString(),
                        formatoMoeda(totalOrcamento(o)),
                        if (o.status == "FATURADO") "Faturado" else "Pendente NF",
                    )
                }
                LabeledIconButton(
                    icon = Icons.Outlined.GridOn,
                    label = "Excel",
                    onClick = {
                        val fileName = "orcamentos-${SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())}.xlsx"
                        shareBinaryFile(context, XlsxWriter.buildXlsx(headers, rows), fileName)
                    },
                )
                LabeledIconButton(
                    icon = com.bragro.mobile.ui.domain.IconesVazados.PictureAsPdf,
                    label = "PDF",
                    onClick = { HtmlPrinter.printSimpleTable(context, "Orçamentos", headers, rows) },
                )
                }
            }
            // Painel de monitoramento (mesmo da plataforma), antes de Ações.
            run {
                val pendentesNf = orcamentos.count { it.status != "FATURADO" }
                val autorizados = orcamentos.count { !it.autorizadoPorNome.isNullOrBlank() }
                com.bragro.mobile.ui.domain.PainelMonitoramento(
                    com.bragro.mobile.ui.domain.PainelModulo(
                        titulo = "Orçamentos",
                        subtitulo = "${orcamentos.size} orçamento(s) · $pendentesNf aguardando NF",
                        kpis = listOf(
                            com.bragro.mobile.ui.domain.PainelKpi("Orçamentos", orcamentos.size.toDouble(), "numero", null, "no total", "Registros"),
                            com.bragro.mobile.ui.domain.PainelKpi("Valor orçado", orcamentos.sumOf { totalOrcamento(it) }, "moeda", null, "soma dos itens", "Registros"),
                            com.bragro.mobile.ui.domain.PainelKpi("Pendente NF", pendentesNf.toDouble(), "numero", null, "aguardam a nota mãe", "Registros"),
                            com.bragro.mobile.ui.domain.PainelKpi("Autorizados", autorizados.toDouble(), "numero", null, "de ${orcamentos.size}", "Registros"),
                        ),
                        barras = if (orcamentos.isEmpty()) emptyList() else listOf(
                            com.bragro.mobile.ui.domain.PainelBarra("Faturados", Math.round((orcamentos.size - pendentesNf) * 100.0 / orcamentos.size).toDouble(), "${orcamentos.size - pendentesNf}/${orcamentos.size}"),
                        ),
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            com.bragro.mobile.ui.domain.BlocoComFaixa("Ações", modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 4.dp)) {
                ModuleCategoryTabs(listOf(dadosBlock, operacoesBlock, arquivosBlock), modifier = Modifier.fillMaxWidth())
            }
            // v275 (mockup v330) -- aviso foi para o ⓘ do título.
            if (erro != null) {
                Text(erro ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 12.dp))
            }
            if (showCharts && filtered.isNotEmpty()) {
                // Gráfico simples Pendente NF x Faturado -- mesmo componente
                // SimpleBarChart usado em todos os outros módulos.
                val totalPendente = filtered.filter { it.status != "FATURADO" }.sumOf { totalOrcamento(it) }
                val totalFaturado = filtered.filter { it.status == "FATURADO" }.sumOf { totalOrcamento(it) }
                com.bragro.mobile.ui.domain.BlocoGraficoBarras(
                    titulo = "Orçamentos: Pendente NF x Faturado",
                    categorias = listOf("Pendente NF", "Faturado"),
                    series = listOf("Total (R$)" to listOf(totalPendente, totalFaturado)),
                    isMoney = true,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                ) {
                    SimpleBarChart(
                        categories = listOf("Pendente NF", "Faturado"),
                        series = listOf(
                            BarSeries("Total (R$)", listOf(totalPendente, totalFaturado), MaterialTheme.colorScheme.primary),
                        ),
                        isMoney = true,
                    )
                }
            }
            val emOrdem = filtered.porData(ordem.value) { it.data }
            when {
                carregando && orcamentos.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
                erro != null && orcamentos.isEmpty() -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        OutlinedButton(onClick = { viewModel.carregar() }) { Text("Tentar novamente") }
                    }
                }
                filtered.isEmpty() -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (orcamentos.isEmpty()) "Nenhum orçamento lançado ainda." else "Nenhum orçamento encontrado para esse filtro.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                tableView -> {
                    Box(Modifier.fillMaxSize()) { OrcamentoTable(emOrdem, visibleKeys = visibleColumnKeys) { viewingOrcamento = it }
                        Box(Modifier.padding(end = 18.dp)) { com.bragro.mobile.ui.domain.SetaOrdem(ordem.value) { ordem.value = !ordem.value } } }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 26.dp), /* v469 -- margens padrão */
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(emOrdem, key = { it.id }) { o ->
                            com.bragro.mobile.ui.domain.ComSeta(o.id == emOrdem.first().id, ordem) { OrcamentoCard(o, expanded = cardsExpanded) { viewingOrcamento = o } }
                        }
                    }
                }
            }
        }
    }

    if (showFiltroDialog) {
        FiltroDialog(
            statusAtual = statusFiltro,
            onDismiss = { showFiltroDialog = false },
            onAplicar = { statusFiltro = it; showFiltroDialog = false },
        )
    }
    if (showPeriodoDialog) {
        PeriodoDialog(
            from = dateFrom,
            to = dateTo,
            onDismiss = { showPeriodoDialog = false },
            onAplicar = { f, t -> dateFrom = f; dateTo = t; showPeriodoDialog = false },
        )
    }
    val viewing = viewingOrcamento
    if (viewing != null) {
        OrcamentoViewDialog(viewing) { viewingOrcamento = null }
    }
}

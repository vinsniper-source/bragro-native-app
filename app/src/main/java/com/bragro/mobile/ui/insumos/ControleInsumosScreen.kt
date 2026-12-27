package com.bragro.mobile.ui.insumos

import com.bragro.mobile.ui.domain.porNome
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.CheckCircle
import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowDown
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowUp
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.WarningAmber
import com.bragro.mobile.ui.theme.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.TopoBarra as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.NetworkStatus
import com.bragro.mobile.data.model.ColumnConfig
import com.bragro.mobile.data.model.ControleInsumosResponse
import com.bragro.mobile.data.model.DomainConfig
import com.bragro.mobile.data.model.InsumoItemSituacaoData
import com.bragro.mobile.data.model.InsumoSaldoData
import com.bragro.mobile.data.model.InsumosRamoItemData
import com.bragro.mobile.data.repo.ControleInsumosRepository
import com.bragro.mobile.ui.domain.BarSeries
import com.bragro.mobile.ui.domain.EqualWidthBlockRow
import com.bragro.mobile.ui.domain.FarmSelectorButton
import com.bragro.mobile.ui.domain.LabeledIconButton
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.FilterAltOff
import androidx.compose.material.icons.outlined.FilterAlt
import com.bragro.mobile.ui.domain.SimpleBarChart
import com.bragro.mobile.ui.domain.exportXlsx
import com.bragro.mobile.ui.print.HtmlPrinter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

// Painel "Controle de Insumos" (gap encontrado na auditoria módulo-a-módulo
// contra o site, pedido do usuário "implemente tudo que falta ainda para o
// app native da plataforma") -- SOMENTE-LEITURA, réplica de
// src/app/(app)/controle-de-insumos/page.tsx: situação consolidada por item
// (Pedido → Entrega → Estoque → Aplicação, agrupada por Safra/Frota/ADM),
// itens críticos com previsão de ruptura, árvore de Controle Interno
// (EPI/uniforme/ferramenta) e saldo top-10 (gráfico). Via
// /api/mobile/controle-insumos, que reaproveita as MESMAS funções de
// lib/services/insumos-arvore.ts que o site usa -- nada recalculado em
// Kotlin.
class ControleInsumosViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = ControleInsumosRepository(app)

    var data = mutableStateOf<ControleInsumosResponse?>(null)
        private set
    var loading = mutableStateOf(false)
        private set
    var offline = mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            repository.observeCached().collectLatest { entity ->
                if (entity != null) data.value = repository.parse(entity)
            }
        }
        refresh()
    }

    fun refresh() {
        if (loading.value) return
        loading.value = true
        viewModelScope.launch {
            val ok = repository.refresh(null)
            offline.value = !ok
            loading.value = false
        }
    }
}

private val PT_BR = Locale("pt", "BR")
private fun fmtNum(v: Double): String = NumberFormat.getNumberInstance(PT_BR).apply { maximumFractionDigits = 2 }.format(v)

private val CATEGORIA_LABEL = mapOf("SAFRA" to "Safra", "FROTA" to "Frota", "ADM" to "ADM")
private val CATEGORIAS_ORDEM = listOf("SAFRA", "FROTA", "ADM")

// Espelho local de STATUS_VARIANT (insumos-situacao-client.tsx/
// insumos-arvore-client.tsx no site) -- duplicado em vez de estender o
// dicionário genérico STATUS_TONE (StatusStyle.kt, usado por ~18 módulos)
// porque CRITICO/FALTA/EM_USO/EM_TRANSITO só existem neste painel, mesmo
// critério que o site já usa (esses componentes têm seu PRÓPRIO
// STATUS_VARIANT local, não o sistema genérico de badge por texto).
private enum class InsumoTone { GOOD, WARN, BAD, NEUTRAL }

private val INSUMO_STATUS_LABEL = mapOf(
    "OK" to "OK", "ATENCAO" to "Atenção", "CRITICO" to "Crítico",
    "FALTA" to "Falta", "EM_USO" to "Em uso", "EM_TRANSITO" to "Em trânsito",
)
private val INSUMO_STATUS_TONE = mapOf(
    "OK" to InsumoTone.GOOD, "ATENCAO" to InsumoTone.WARN, "CRITICO" to InsumoTone.BAD,
    "FALTA" to InsumoTone.BAD, "EM_USO" to InsumoTone.WARN, "EM_TRANSITO" to InsumoTone.NEUTRAL,
)

@Composable
private fun StatusPill(status: String) {
    // v580 -- situação só como ícone (segurar mostra o nome)
    val nome = INSUMO_STATUS_LABEL[status] ?: status
    val (icone, cor) = when (INSUMO_STATUS_TONE[status] ?: InsumoTone.NEUTRAL) {
        InsumoTone.GOOD -> Icons.Outlined.CheckCircle to MaterialTheme.colorScheme.primary
        InsumoTone.WARN -> com.bragro.mobile.ui.domain.IconesVazados.RadioButtonChecked to Color(0xFFB8860B)
        InsumoTone.BAD -> Icons.Outlined.WarningAmber to com.bragro.mobile.ui.domain.corAtencao()
        InsumoTone.NEUTRAL -> Icons.Outlined.LocalShipping to MaterialTheme.colorScheme.onSurfaceVariant
    }
    com.bragro.mobile.ui.theme.IconeBalao(nome) { com.bragro.mobile.ui.domain.IconeNegrito(icone, contentDescription = nome, tint = cor, size = 17.dp) }
}

private val INSUMOS_EXPORT_COLUMNS = listOf(
    ColumnConfig(key = "item", label = "Item", type = "text"),
    ColumnConfig(key = "categoria", label = "Categoria", type = "text"),
    ColumnConfig(key = "unidade", label = "Un", type = "text"),
    ColumnConfig(key = "qtdPedida", label = "Pedida", type = "number"),
    ColumnConfig(key = "entregue", label = "Entregue", type = "number"),
    ColumnConfig(key = "aReceber", label = "A receber", type = "number"),
    ColumnConfig(key = "emEstoque", label = "Em estoque", type = "number"),
    ColumnConfig(key = "totalAplicado", label = "Aplicado", type = "number"),
    ColumnConfig(key = "percentualAplicado", label = "% Aplicado", type = "text"),
    ColumnConfig(key = "status", label = "Status", type = "text"),
)

private fun insumosExportConfig(): DomainConfig = DomainConfig(id = "controle-insumos", label = "Controle de Insumos", columns = INSUMOS_EXPORT_COLUMNS)

private fun insumosExportRecords(data: ControleInsumosResponse): List<Map<String, String?>> {
    val itens = CATEGORIAS_ORDEM.flatMap { data.situacaoConsolidada?.porCategoria?.get(it).orEmpty() }
    return itens.map {
        mapOf(
            "item" to it.item,
            "categoria" to (CATEGORIA_LABEL[it.categoria] ?: it.categoria),
            "unidade" to (it.unidade ?: ""),
            "qtdPedida" to it.qtdPedida.toString(),
            "entregue" to it.entregue.toString(),
            "aReceber" to it.aReceber.toString(),
            "emEstoque" to it.emEstoque.toString(),
            "totalAplicado" to it.totalAplicado.toString(),
            "percentualAplicado" to (it.percentualAplicado?.let { p -> "${fmtNum(p)}%" } ?: "—"),
            "status" to (INSUMO_STATUS_LABEL[it.status] ?: it.status),
        )
    }
}

@Composable
private fun InsumoItemRow(i: InsumoItemSituacaoData) {
    com.bragro.mobile.ui.domain.BlocoInterno {
        com.bragro.mobile.ui.domain.TituloBloco(com.bragro.mobile.ui.domain.exibirTexto(i.item), tamanho = 14f) { StatusPill(i.status) }
        com.bragro.mobile.ui.domain.GradeValores(
            listOf(
                "Pedida" to "${fmtNum(i.qtdPedida)}${i.unidade?.let { " $it" } ?: ""}",
                "Entregue" to fmtNum(i.entregue),
                "A receber" to fmtNum(i.aReceber),
                "Em estoque" to fmtNum(i.emEstoque),
                "Aplicado" to fmtNum(i.totalAplicado),
                "% aplicado" to (i.percentualAplicado?.let { "${fmtNum(it)}%" } ?: "—"),
            ),
            colunas = 3, centro = true,
        ) { n, v ->
            // v582 -- negativo laranja; entregue verde.
            if (v.startsWith("-")) com.bragro.mobile.ui.domain.corAtencao() else if (n == "Entregue" && i.entregue > 0) MaterialTheme.colorScheme.primary else Color.Unspecified
        }
    }
}

@Composable
private fun CategoriaBlock(categoria: String, itens: List<InsumoItemSituacaoData>, aberto: Boolean, onToggle: () -> Unit) {
    val emFalta = itens.any { it.status == "FALTA" }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        com.bragro.mobile.ui.domain.TituloBloco(CATEGORIA_LABEL[categoria] ?: categoria, Modifier.clickable(onClick = onToggle)) {
            if (emFalta) StatusPill("FALTA")
            Text("${itens.size} ${if (itens.size == 1) "item" else "itens"}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
        if (aberto) itens.forEach { InsumoItemRow(it) }
    }
}

@Composable
private fun ItemCriticoCard(i: InsumoSaldoData, onPedidoRapido: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            com.bragro.mobile.ui.domain.TituloBloco(com.bragro.mobile.ui.domain.exibirTexto(i.item)) {
                StatusPill(i.status)
                androidx.compose.material3.IconButton(onClick = onPedidoRapido, modifier = Modifier.size(32.dp)) {
                    com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.ShoppingCart, contentDescription = "Pedir", tint = MaterialTheme.colorScheme.primary, size = 18.dp)
                }
            }
            com.bragro.mobile.ui.domain.BlocoInterno {
                com.bragro.mobile.ui.domain.GradeValores(
                    listOf(
                        "Saldo" to fmtNum(i.saldo), "Mínimo" to fmtNum(i.minimo),
                        "Ruptura" to when (val d = i.diasRestantes) { null -> "sem consumo"; 0 -> "hoje"; 1 -> "1 dia"; else -> "$d dias" },
                    ),
                    colunas = 3, centro = true,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RamoNode(item: InsumosRamoItemData, depth: Int) {
    Row(modifier = Modifier.padding(start = (depth * 16).dp, top = 3.dp, bottom = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            item.label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (depth == 0) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier.weight(1f).basicMarquee(),
        )
        if (item.status != null && item.status != "OK") {
            StatusPill(item.status)
            Spacer(modifier = Modifier.size(6.dp))
        }
        Text(
            "${fmtNum(item.qtd)}${item.unidade?.let { " $it" } ?: ""}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
        )
    }
    item.filhos?.forEach { filho -> RamoNode(filho, depth + 1) }
}

private data class InsumosBlockSpec(val title: String, val content: @Composable () -> Unit)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun InsumosCategoryTabs(blocks: List<InsumosBlockSpec>, modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf(0) }
    val safeSelected = selected.coerceIn(0, blocks.size - 1)
    // v467 (mockup v496 aprovado) -- um bloco por linha na metade; a lista abre ao lado.
    com.bragro.mobile.ui.domain.BarraCategoriasLista(blocks.map { it.title }, modifier) { i -> blocks[i].content() }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ControleInsumosScreen(onBack: () -> Unit, onPedidoRapido: (String) -> Unit, viewModel: ControleInsumosViewModel = viewModel()) {
    val data by viewModel.data
    val loading by viewModel.loading
    val offline by viewModel.offline
    val context = LocalContext.current
    val ordem = com.bragro.mobile.ui.domain.rememberOrdem("controleinsumos") // v582
    var categoriaAberta by remember { mutableStateOf<String?>("SAFRA") }
    var fCat by remember { mutableStateOf<String?>(null) }
    var fSit by remember { mutableStateOf<String?>(null) }
    var fEst by remember { mutableStateOf<String?>(null) }
    var menuAberto by remember { mutableStateOf<String?>(null) }
    var saldoAberto by remember { mutableStateOf(false) }
    var listaAberta by remember { mutableStateOf(true) } // v471 (mockup v502, a) -- registros já aparecem
    var controleInternoAberto by remember { mutableStateOf(false) }
    var criticosAbertos by remember { mutableStateOf(false) }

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

                    Column {
                        Text("Controle de Insumos", color = MaterialTheme.colorScheme.onSurface, maxLines = 1, softWrap = false) // v582 -- nome inteiro
                    }
                
                    }
                } },
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    Column {
                        com.bragro.mobile.ui.domain.AtalhoTopo(com.bragro.mobile.ui.domain.IconesVazados.ViewList, "Itens", cor = MaterialTheme.colorScheme.primary, ativo = listaAberta) { listaAberta = !listaAberta }
                        /* v275 (mockup v331) -- sem casinha na página inicial do módulo */
                    }
                } },
            )
        },
    ) { padding ->
        val d = data
        val temDados = d?.situacaoConsolidada != null
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 26.dp), /* v469 -- margens padrão */
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Painel de monitoramento (mesmo da plataforma), antes de Ações.
            val sc = d?.situacaoConsolidada
            if (sc != null) {
                if (!com.bragro.mobile.ui.domain.MONITORAMENTO_DESLIGADO) item(key = "painel") {
                    val itens = sc.porCategoria.values.flatten()
                    val nomes = itens.map { it.item.trim().uppercase() }.toSet()
                    val total = nomes.size + d.itensCriticos.count { it.item.trim().uppercase() !in nomes }
                    val falta = itens.count { it.status == "FALTA" }
                    val transito = itens.count { it.status == "EM_TRANSITO" }
                    val criticos = d.itensCriticos.count { it.status == "CRITICO" }
                    val atencao = d.itensCriticos.count { it.status == "ATENCAO" }
                    fun pct(a: Int) = if (total > 0) Math.round(a * 100.0 / total).toDouble() else 0.0
                    com.bragro.mobile.ui.domain.PainelMonitoramento(
                        com.bragro.mobile.ui.domain.PainelModulo(
                            titulo = "Controle de insumos",
                            subtitulo = "$total itens · " + listOf("SAFRA" to "Safra", "FROTA" to "Frota", "ADM" to "ADM").joinToString(" · ") { (k, l) -> "$l ${sc.porCategoria[k]?.size ?: 0}" },
                            kpis = listOf(
                                com.bragro.mobile.ui.domain.PainelKpi("Itens monitorados", total.toDouble(), "numero", null, "pedido → estoque → uso", "Itens"),
                                com.bragro.mobile.ui.domain.PainelKpi("Em falta", falta.toDouble(), "numero", null, "sem saldo para o uso", "Itens", tom = if (falta > 0) "acima" else null),
                                com.bragro.mobile.ui.domain.PainelKpi("Em trânsito", transito.toDouble(), "numero", null, "pedidos a receber", "Itens"),
                                com.bragro.mobile.ui.domain.PainelKpi("Abaixo do mínimo", criticos.toDouble(), "numero", null, "$atencao em atenção", "Itens", tom = if (criticos > 0) "acima" else null),
                            ),
                            barras = listOf(
                                com.bragro.mobile.ui.domain.PainelBarra("Sem falta", pct(total - falta), "${total - falta}/$total"),
                                com.bragro.mobile.ui.domain.PainelBarra("Acima do mínimo", pct(total - d.itensCriticos.size), "${total - d.itensCriticos.size}/$total"),
                            ),
                        ),
                    )
                }
            }
            item(key = "insumos-icon-row") {
                @Composable
                fun filtro(chave: String, rotulo: String, icone: androidx.compose.ui.graphics.vector.ImageVector, valor: String?, opcoes: List<Pair<String, String>>, set: (String?) -> Unit) {
                    Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                        LabeledIconButton(
                            icon = icone,
                            label = valor?.let { v -> opcoes.firstOrNull { it.first == v }?.second } ?: rotulo,
                            active = valor != null,
                            onClick = { menuAberto = chave },
                        )
                        com.bragro.mobile.ui.theme.MenuSuspenso(expanded = menuAberto == chave, onDismissRequest = { menuAberto = null }) {
                            com.bragro.mobile.ui.theme.DropdownMenuItem(text = { Text("Todos") }, onClick = { set(null); menuAberto = null })
                            opcoes.forEach { (v, l) ->
                                com.bragro.mobile.ui.theme.DropdownMenuItem(selecionado = v == valor, text = { Text(com.bragro.mobile.ui.domain.exibirTexto(l)) }, onClick = { set(v); menuAberto = null; listaAberta = true })
                            }
                        }
                    }
                }
                val dadosBlock = InsumosBlockSpec("Dados") {
                    filtro("cat", "Categoria", com.bragro.mobile.ui.domain.IconesVazados.FilterAlt, fCat, listOf("SAFRA" to "Safra", "FROTA" to "Frota", "ADM" to "ADM")) { fCat = it }
                    filtro("sit", "Situação", com.bragro.mobile.ui.domain.IconesVazados.RadioButtonChecked, fSit, listOf("FALTA" to "Falta", "EM_USO" to "Em uso", "EM_TRANSITO" to "Em trânsito", "OK" to "OK")) { fSit = it }
                    filtro("est", "Estoque", Icons.Outlined.Inventory2, fEst, listOf("CRITICO" to "Crítico", "ATENCAO" to "Atenção", "OK" to "OK")) { fEst = it }
                    LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconeGraficos, label = "Saldo", active = saldoAberto, onClick = { saldoAberto = !saldoAberto })
                    LabeledIconButton(icon = Icons.Outlined.WarningAmber, label = "Mínimo", active = criticosAbertos, onClick = { criticosAbertos = !criticosAbertos })
                    if (d?.arvoreControleInterno?.isNotEmpty() == true) {
                        LabeledIconButton(icon = Icons.Outlined.HealthAndSafety, label = "EPI", onClick = { controleInternoAberto = true })
                    }
                    if (fCat != null || fSit != null || fEst != null) {
                        LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconesVazados.FilterAltOff, label = "Limpar", onClick = { fCat = null; fSit = null; fEst = null })
                    }
                }
                val operacoesBlock = InsumosBlockSpec("Operações") {
                    LabeledIconButton(icon = Icons.Outlined.Refresh, label = "Atualizar", loading = loading, onClick = { viewModel.refresh() })
                    com.bragro.mobile.ui.domain.NuvemButton() // label = "Nuvem"
                }
                val arquivosBlock = InsumosBlockSpec("Arquivos") {
                    // v215 -- Imprimir/PDF/Excel num só "Exportar" com lista.
                    com.bragro.mobile.ui.domain.ExportarMenu {
                    if (temDados) {
                        LabeledIconButton(
                            icon = Icons.Outlined.GridOn,
                            label = "Excel",
                            onClick = { exportXlsx(context, "controle-de-insumos", INSUMOS_EXPORT_COLUMNS, insumosExportRecords(d!!)) },
                        )
                        LabeledIconButton(
                            icon = com.bragro.mobile.ui.domain.IconesVazados.PictureAsPdf,
                            label = "PDF",
                            onClick = { HtmlPrinter.exportPdfDirect(context, insumosExportConfig(), insumosExportRecords(d!!)) },
                        )
                        LabeledIconButton(
                            icon = com.bragro.mobile.ui.domain.IconesVazados.Print,
                            label = "Imprimir",
                            onClick = { HtmlPrinter.printList(context, insumosExportConfig(), insumosExportRecords(d!!)) },
                        )
                    }
                    }
                }
                com.bragro.mobile.ui.domain.BlocoComFaixa("Ações") {
                    InsumosCategoryTabs(listOf(dadosBlock, operacoesBlock, arquivosBlock), modifier = Modifier.fillMaxWidth())
                }
                if (d != null && (listaAberta || criticosAbertos || saldoAberto)) com.bragro.mobile.ui.domain.SetaOrdem(ordem.value, abaixo = true) { ordem.value = !ordem.value }
            }
            if (offline) {
                item { Text(NetworkStatus.failureMessage(context), style = MaterialTheme.typography.bodySmall) }
            }
            if (d == null) {
                item { Text(if (loading) "Carregando..." else "Sem dados. Conecte e atualize.") }
            } else {
                val sit = d.situacaoConsolidada
                val estoquePorItem = d.itensCriticos.associate { it.item.trim().uppercase() to it.status }
                fun passaEstoque(nome: String): Boolean {
                    val st = estoquePorItem[nome.trim().uppercase()] ?: "OK"
                    return fEst == null || st == fEst
                }
                val categorias = CATEGORIAS_ORDEM.filter { fCat == null || it == fCat }.associateWith { cat ->
                    sit?.porCategoria?.get(cat).orEmpty().filter { (fSit == null || it.status == fSit) && passaEstoque(it.item) }.porNome(ordem.value) { it.item }
                }
                val criticosFiltrados = d.itensCriticos.filter { fEst == null || it.status == fEst }.porNome(ordem.value) { it.item }
                val totalLista = categorias.values.sumOf { it.size }
                if (d.saldoTop10.isNotEmpty()) {
                    if (false && saldoAberto) /* v580 -- título já saiu daqui; item vazio só somava espaço */ item(key = "saldo-header") {
                        com.bragro.mobile.ui.domain.CabecalhoLancamentos(total = d.saldoTop10.size, aberto = saldoAberto, titulo = "Saldo por item", rotulo = "top ${d.saldoTop10.size}") { saldoAberto = !saldoAberto }
                    }
                    if (saldoAberto) item(key = "saldo") {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                com.bragro.mobile.ui.domain.BarrasHorizontais(d.saldoTop10.map { it.item to it.saldo }) { fmtNum(it) }
                            }
                        }
                    }
                }
                if (false && listaAberta) /* v580 -- título já saiu daqui; item vazio só somava espaço */ item(key = "itens-header") {
                    com.bragro.mobile.ui.domain.CabecalhoLancamentos(
                        total = totalLista,
                        aberto = listaAberta,
                        titulo = "Itens",
                        extra = if (fCat != null || fSit != null || fEst != null) "filtrado" else null,
                    ) { listaAberta = !listaAberta }
                }
                if (listaAberta) {
                    if (totalLista == 0) item {
                        Text("Nenhum item com esses filtros.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 8.dp))
                    }
                    categorias.forEach { (cat, itens) ->
                        if (itens.isNotEmpty()) item(key = "cat-$cat") {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp)) {
                                    CategoriaBlock(
                                        categoria = cat,
                                        itens = itens,
                                        aberto = categoriaAberta == cat,
                                        onToggle = { categoriaAberta = if (categoriaAberta == cat) null else cat },
                                    )
                                }
                            }
                        }
                    }
                }
                if (criticosFiltrados.isNotEmpty()) {
                    if (false && criticosAbertos) /* v580 -- título já saiu daqui; item vazio só somava espaço */ item(key = "criticos-header") {
                        com.bragro.mobile.ui.domain.CabecalhoLancamentos(total = criticosFiltrados.size, aberto = criticosAbertos, titulo = "Abaixo do mínimo") { criticosAbertos = !criticosAbertos }
                    }
                    if (criticosAbertos) items(criticosFiltrados, key = { "crit-" + it.item }) { i ->
                        ItemCriticoCard(i, onPedidoRapido = { onPedidoRapido(i.item) })
                    }
                }
            }
        }
    }
    if (controleInternoAberto && data?.arvoreControleInterno?.isNotEmpty() == true) {
        com.bragro.mobile.ui.theme.JanelaApp(
            onDismissRequest = { controleInternoAberto = false },
            modifier = Modifier.fillMaxWidth(0.88f),
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            title = { com.bragro.mobile.ui.domain.TituloJanela("Controle interno", onFechar = { controleInternoAberto = false }, dica = "EPI, uniforme e ferramenta. Consumo por categoria, sem fazenda/talhão.") },
            text = {
                Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) {
                    data!!.arvoreControleInterno.forEach { ramo -> RamoNode(ramo, 0) }
                }
            },
            confirmButton = {},
        )
    }
}

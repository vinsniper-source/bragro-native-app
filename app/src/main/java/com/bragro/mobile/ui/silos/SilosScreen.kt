package com.bragro.mobile.ui.silos

import androidx.compose.material.icons.outlined.FilterAlt

import androidx.compose.material.icons.outlined.CheckCircle

import androidx.compose.material.icons.outlined.Save
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.outlined.Warehouse
import androidx.compose.material.icons.outlined.Refresh
import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Opacity
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.model.FarmLookupData
import com.bragro.mobile.data.model.SiloData
import com.bragro.mobile.data.model.SiloEstoquePontoData
import com.bragro.mobile.data.model.SiloLeituraData
import com.bragro.mobile.data.repo.SilosRepository
import com.bragro.mobile.ui.domain.BarSeries
import com.bragro.mobile.ui.domain.ModuleProviderIntegrationCard
import com.bragro.mobile.ui.domain.SimpleBarChart
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

// Silos cilíndricos (armazenagem de grãos) -- 15a exceção de schema.
// Cadastro de silos + leituras (nível/temperatura/umidade) lançadas
// manualmente; a credencial do provedor de sensores fica no card de
// integração (domainId "estoque", módulo SILO_ARMAZENAGEM). Só a "API
// genérica" tem teste real de conexão; demais provedores ficam Pendente.

private val PRODUTOS = listOf("Soja", "Milho", "Sorgo", "Trigo", "Feijão", "Outro")
private val FABRICANTES = listOf("Kepler Weber", "Silos Chapecó", "Pedrotti", "Fockink", "Cimbria", "Outro")

private fun statusLabel(status: String?): String = when (status) {
    "CRITICO" -> "Crítico"
    "ALERTA" -> "Atenção"
    "VAZIO" -> "Vazio"
    "OK" -> "Normal"
    else -> "Sem dados"
}

private fun todayBr(): String = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(java.util.Date())
private fun brDateToIsoOrNull(br: String): String? {
    val m = Regex("^(\\d{2})/(\\d{2})/(\\d{4})$").find(br.trim()) ?: return null
    val (d, mo, y) = m.destructured
    return "$y-$mo-$d"
}

class SilosViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SilosRepository(app)

    var silos = mutableStateOf<List<SiloData>>(emptyList())
        private set
    var farms = mutableStateOf<List<FarmLookupData>>(emptyList())
        private set
    var estoque = mutableStateOf<List<SiloEstoquePontoData>>(emptyList())
        private set
    var filtroSiloId = mutableStateOf("")
        private set
    var leituras = mutableStateOf<List<SiloLeituraData>>(emptyList())
        private set
    var leiturasLoading = mutableStateOf(false)
        private set
    var loading = mutableStateOf(false)
        private set
    var busy = mutableStateOf(false)
        private set
    var errorMessage = mutableStateOf<String?>(null)
        private set

    /** Filtro do gráfico de estoque por silo ("" = todos). */
    fun setFiltro(siloId: String) {
        filtroSiloId.value = siloId
        viewModelScope.launch { estoque.value = repo.estoque(siloId.takeIf { it.isNotBlank() }).estoque ?: emptyList() }
    }

    /** Histórico de leituras (últimos 60 dias) de um silo. */
    /** v1.6.4 -- exclui uma leitura (Histórico). */
    fun excluirLeitura(siloId: String, leituraId: String) {
        viewModelScope.launch {
            if (com.bragro.mobile.data.repo.PivosRepository(getApplication()).excluirLeitura(false, leituraId)) {
                carregarLeituras(siloId)
                recarregar()
            }
        }
    }

    fun carregarLeituras(siloId: String) {
        leituras.value = emptyList()
        leiturasLoading.value = true
        viewModelScope.launch {
            leituras.value = repo.listarLeituras(siloId).leituras ?: emptyList()
            leiturasLoading.value = false
        }
    }

    fun load() {
        loading.value = true
        viewModelScope.launch {
            val r = repo.listar()
            silos.value = r.silos ?: emptyList()
            errorMessage.value = if (r.ok) null else r.error
            farms.value = repo.listarFazendas().farms ?: emptyList()
            estoque.value = repo.estoque().estoque ?: emptyList()
            loading.value = false
        }
    }

    private suspend fun recarregar() {
        silos.value = repo.listar().silos ?: silos.value
        estoque.value = repo.estoque(filtroSiloId.value.takeIf { it.isNotBlank() }).estoque ?: estoque.value
    }

    /** Leitura rápida direto do card (controle deslizante/atalhos): mantém a
     * última temperatura/umidade conhecidas e usa o instante atual. */
    fun leituraRapida(silo: SiloData, nivelPct: Double) {
        busy.value = true
        errorMessage.value = null
        viewModelScope.launch {
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            fmt.timeZone = java.util.TimeZone.getTimeZone("UTC")
            val r = repo.lancarLeitura(silo.id, nivelPct, silo.temperaturaAtualC, silo.umidadeAtualPct, fmt.format(java.util.Date()))
            busy.value = false
            if (r.ok) recarregar() else errorMessage.value = r.error ?: "Falha ao salvar leitura."
        }
    }

    fun salvar(
        id: String?, nome: String, produto: String, fabricante: String, farmId: String,
        capacidade: String, diametro: String, altura: String, externalId: String,
        nivelCritico: String, lembreteDias: String,
        onDone: (Boolean) -> Unit,
    ) {
        busy.value = true
        errorMessage.value = null
        viewModelScope.launch {
            val r = repo.salvar(
                id, nome, produto.takeIf { it.isNotBlank() }, fabricante.takeIf { it.isNotBlank() },
                farmId.takeIf { it.isNotBlank() }, capacidade.replace(',', '.').toDoubleOrNull(),
                diametro.replace(',', '.').toDoubleOrNull(), altura.replace(',', '.').toDoubleOrNull(),
                externalId.takeIf { it.isNotBlank() },
                nivelCritico.replace(',', '.').toDoubleOrNull(), lembreteDias.trim().toIntOrNull(),
            )
            busy.value = false
            if (r.ok) {
                recarregar()
                onDone(true)
            } else {
                errorMessage.value = r.error ?: "Falha ao salvar silo."
                onDone(false)
            }
        }
    }

    fun arquivar(id: String) {
        viewModelScope.launch {
            repo.arquivar(id)
            recarregar()
        }
    }

    fun lancarLeitura(siloId: String, nivel: String, temp: String, umid: String, dataBr: String, onDone: (Boolean) -> Unit) {
        val iso = brDateToIsoOrNull(dataBr)
        val n = nivel.replace(',', '.').toDoubleOrNull()
        if (iso == null || n == null || n < 0 || n > 100) {
            errorMessage.value = "Data ou nível inválido (0 a 100%)."
            onDone(false)
            return
        }
        busy.value = true
        errorMessage.value = null
        viewModelScope.launch {
            val r = repo.lancarLeitura(
                siloId, n, temp.replace(',', '.').toDoubleOrNull(), umid.replace(',', '.').toDoubleOrNull(),
                "${iso}T00:00:00.000Z",
            )
            busy.value = false
            if (r.ok) {
                recarregar()
                onDone(true)
            } else {
                errorMessage.value = r.error ?: "Falha ao lançar leitura."
                onDone(false)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SilosScreen(onBack: () -> Unit, onAbrirRomaneio: (String) -> Unit = {}, viewModel: SilosViewModel = viewModel()) {
    LaunchedEffect(Unit) { viewModel.load() }
    val silosTodos by viewModel.silos
    val farmSel = com.bragro.mobile.ui.domain.FarmSelection.selected.value
    val farms by viewModel.farms
    // v14: só a fazenda escolhida no topo.
    val silos = remember(silosTodos, farms, farmSel) {
        // v1.6.4 (mockup v105, item 7) -- fazenda do topo que não existe mais: mostra todos.
        val existe = farmSel != null && farms.any { com.bragro.mobile.ui.domain.normalizarTexto(it.name) == com.bragro.mobile.ui.domain.normalizarTexto(farmSel) }
        if (farmSel == null || (farms.isNotEmpty() && !existe)) silosTodos else silosTodos.filter { x -> farms.firstOrNull { it.id == x.farmId }?.name?.let { com.bragro.mobile.ui.domain.normalizarTexto(it) } == com.bragro.mobile.ui.domain.normalizarTexto(farmSel) }
    }
    val estoque by viewModel.estoque
    val loading by viewModel.loading
    val busy by viewModel.busy
    val error by viewModel.errorMessage
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<SiloData?>(null) }
    var leituraSilo by remember { mutableStateOf<SiloData?>(null) }
    var historicoSilo by remember { mutableStateOf<SiloData?>(null) }
    var estoqueAberto by remember { mutableStateOf(true) } // v273 (mockup v328) -- estoque já aberto
    var silosAbertos by remember { mutableStateOf(true) } // v458 (mockup v460) -- blocos já abertos
    var prestadoraAberta by remember { mutableStateOf(false) }
    val filtroSilo by viewModel.filtroSiloId
    val leituras by viewModel.leituras
    val leiturasLoading by viewModel.leiturasLoading

    Scaffold(
        // v215 -- adicionar no botão verde (antes ficava em Operações).
        // v275 (mockup v330) -- sem botão verde: "+" na linha do título.
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        com.bragro.mobile.ui.domain.BackNavButton()
                    }
                },
                title = { androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                    // v21 -- ícone verde do módulo ao lado do título.
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {

                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        // v275 (mockup v330) -- avisos (nível crítico / leitura pendente) no ⓘ.
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text("Silos", color = MaterialTheme.colorScheme.onSurface)
                            val avisos = silos.filter { it.nivelCritico }.map { "Nível crítico: ${com.bragro.mobile.ui.domain.exibirTexto(it.nome, true)} em ${(it.estimadoPct ?: it.nivelAtualPct ?: 0.0).toInt()}%." } +
                                silos.filter { it.leituraAtrasada }.map { "Leitura pendente: ${com.bragro.mobile.ui.domain.exibirTexto(it.nome, true)}" + (it.diasSemLeitura?.let { d -> " há $d dias." } ?: ".") }
                            if (avisos.isNotEmpty()) com.bragro.mobile.ui.theme.DicaInfo(avisos.joinToString(" "), nivel = 2) // v280 -- aviso importante em laranja
                        }
                    }
                
                    }
                } },
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    // v468 (mockup v497, itens 6/7) -- ⚡ da prestadora (acesso automático) no topo dos Silos.
                    androidx.compose.foundation.layout.Column { androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp)); androidx.compose.material3.IconButton(onClick = { prestadoraAberta = true }, modifier = Modifier.size(40.dp)) { com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.domain.IconesVazados.OfflineBolt, contentDescription = "Acesso automático (prestadora)", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp) } }
                    androidx.compose.foundation.layout.Column { androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp)); com.bragro.mobile.ui.domain.NovoIconeTopo(com.bragro.mobile.ui.domain.IconesVazados.Storage, "Novo silo", onClick = { editing = null; showForm = true }) }
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        /* v275 (mockup v331) -- sem casinha na página inicial do módulo */
                    } } },
            )
        },
        // Botão flutuante removido -- "+ Silo" fica em Ações (padrão v7).
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 28.dp), // v469 -- margens padrão
            contentPadding = PaddingValues(top = 8.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (error != null && !showForm && leituraSilo == null) {
                item(key = "erro") {
                    Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
            item(key = "painel") {
                val capTotal = silos.sumOf { it.capacidadeT ?: 0.0 }
                val armazenado = silos.sumOf { (it.capacidadeT ?: 0.0) * ((it.estimadoPct ?: it.nivelAtualPct ?: 0.0) / 100.0) }
                val emAlerta = silos.count { it.status == "ALERTA" || it.status == "CRITICO" }
                val criticos = silos.count { it.nivelCritico }
                val pendentes = silos.count { it.leituraAtrasada }
                val produtos = silos.mapNotNull { it.produto?.lowercase()?.takeIf { p -> p.isNotBlank() } }.toSet().joinToString(", ").ifBlank { "—" }
                com.bragro.mobile.ui.domain.PainelMonitoramento(
                    com.bragro.mobile.ui.domain.PainelModulo(
                        titulo = "Silos · armazenagem",
                        subtitulo = "${silos.size} silo(s) · ${silos.mapNotNull { it.farmId }.toSet().size} fazenda(s)",
                        kpis = listOf(
                            com.bragro.mobile.ui.domain.PainelKpi("Silos ativos", silos.size.toDouble(), "numero", null, produtos, "Silos"),
                            com.bragro.mobile.ui.domain.PainelKpi("Armazenado", Math.round(armazenado).toDouble(), "numero", "t", "de ${Math.round(capTotal)} t", "Estoque"),
                            com.bragro.mobile.ui.domain.PainelKpi("Atenção/crítico", emAlerta.toDouble(), "numero", null, if (criticos > 0) "$criticos abaixo do limite" else "nenhum crítico", "Silos", tom = if (emAlerta > 0) "acima" else null),
                            com.bragro.mobile.ui.domain.PainelKpi("Leitura pendente", pendentes.toDouble(), "numero", null, "lembrete", "Silos", tom = if (pendentes > 0) "acima" else null),
                        ),
                        barras = if (capTotal > 0) listOf(com.bragro.mobile.ui.domain.PainelBarra("Ocupação", Math.round(armazenado / capTotal * 100).toDouble(), "${Math.round(armazenado)}/${Math.round(capTotal)} t", neutra = true)) else emptyList(),
                    ),
                    onKpi = { _ -> },
                )
            }
            item(key = "acoes") {
                com.bragro.mobile.ui.domain.AcoesEmAbas(
                    dados = {
                        com.bragro.mobile.ui.domain.LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconeGraficos, label = "Estoque", active = estoqueAberto, onClick = { estoqueAberto = !estoqueAberto })
                        com.bragro.mobile.ui.domain.LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconesVazados.ViewList, label = "Silos", active = silosAbertos, onClick = { silosAbertos = !silosAbertos })
                    },
                    operacoes = {
                        com.bragro.mobile.ui.domain.LabeledIconButton(icon = Icons.Outlined.Refresh, label = "Atualizar", loading = loading, onClick = { viewModel.load() })
                        // v488 (mockup aprovado) -- Prestadora fica só no ⚡ do topo.
                        com.bragro.mobile.ui.domain.NuvemButton()
                    },
                    arquivos = {
                        com.bragro.mobile.ui.domain.ExportarMenu {
                        com.bragro.mobile.ui.domain.ArquivosTabela("Silos", listOf("Silo", "Fazenda", "Produto", "Capacidade (t)", "Nível (%)", "Temperatura (°C)", "Umidade (%)", "Status")) {
                            silos.map { x -> listOf(x.nome, farms.firstOrNull { it.id == x.farmId }?.name.orEmpty(), x.produto.orEmpty(), x.capacidadeT?.toString().orEmpty(), (x.estimadoPct ?: x.nivelAtualPct)?.toInt()?.toString().orEmpty(), x.temperaturaAtualC?.toString().orEmpty(), x.umidadeAtualPct?.toString().orEmpty(), statusLabel(x.status)) }
                        }
                        }
                    },
                )
            }
            if (estoqueAberto) item(key = "estoque-header") {
                com.bragro.mobile.ui.domain.CabecalhoLancamentos(total = 0, aberto = estoqueAberto, titulo = "Estoque por silo", rotulo = "30 dias") { estoqueAberto = !estoqueAberto }
            }
            if (estoqueAberto) item(key = "estoque") {
                com.bragro.mobile.ui.domain.BlocoGraficoBarras(
                    titulo = "Estoque armazenado (t, 30 dias)",
                    categorias = estoque.map { com.bragro.mobile.ui.domain.diaMesBr(it.data) },
                    series = listOf("Armazenado (t)" to estoque.map { it.quantidadeT }),
                    isMoney = false,
                    modifier = Modifier.padding(bottom = 12.dp),
                ) {
                    Column {
                        // v488 (mockup aprovado, item 11) -- sem o título repetido (o bloco já tem).
                        SearchableDropdownField(
                            value = filtroSilo,
                            label = "Silo",
                            options = silos.map { it.id to it.nome },
                            onSelect = { viewModel.setFiltro(it) },
                            emptyOptionLabel = "Todos os silos",
                        )
                        Spacer(Modifier.height(8.dp))
                        if (estoque.isEmpty()) {
                            Text("Sem leituras com capacidade no período.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            // v53 -- gráfico de área, igual à plataforma.
                            com.bragro.mobile.ui.domain.GraficoArea(
                                categorias = estoque.map { com.bragro.mobile.ui.domain.diaMesBr(it.data) },
                                valores = estoque.map { it.quantidadeT },
                                cor = MaterialTheme.colorScheme.primary,
                                unidade = "t",
                            )
                        }
                    }
                }
            }
            if (silosAbertos) item(key = "silos-header") {
                com.bragro.mobile.ui.domain.CabecalhoLancamentos(total = silos.size, aberto = silosAbertos, titulo = "Silos") { silosAbertos = !silosAbertos }
            }
            if (silosAbertos) {
                // v275 -- avisos foram para o ⓘ do título e para o próprio silo.
            }
            if (silosAbertos) when {
                loading -> item(key = "loading") {
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(modifier = Modifier.padding(top = 24.dp))
                    }
                }
                silos.isEmpty() -> {
                    item(key = "vazio") {
                        Text("Nenhum silo. Toque para adicionar.", modifier = Modifier.padding(vertical = 12.dp))
                    }
                    item(key = "exemplo") {
                        // Card de exemplo (fictício, sem ação) -- mostra o layout antes do primeiro cadastro.
                        Column(Modifier.alpha(0.6f)) {
                            Text("Exemplo", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            SiloCard(
                                silo = SiloData(
                                    id = "exemplo", nome = "Silo 01 — Exemplo", produto = "Soja", capacidadeT = 1000.0,
                                    nivelAtualPct = 62.0, temperaturaAtualC = 24.5, umidadeAtualPct = 13.2,
                                    status = "OK",
                                ),
                                farmNome = "Fazenda exemplo",
                                onEdit = {}, onLeitura = {}, onHistorico = {}, onArchive = {}, onSalvarRapido = {}, busy = true,
                            )
                        }
                    }
                }
                else -> items(silos, key = { it.id }) { silo ->
                    SiloCard(
                        silo = silo,
                        farmNome = farms.firstOrNull { it.id == silo.farmId }?.name,
                        onEdit = { editing = silo; showForm = true },
                        onLeitura = { leituraSilo = silo },
                        onHistorico = { historicoSilo = silo; viewModel.carregarLeituras(silo.id) },
                        onArchive = { viewModel.arquivar(silo.id) },
                        onSalvarRapido = { pct -> viewModel.leituraRapida(silo, pct) },
                        busy = busy,
                        onAbrirRomaneio = onAbrirRomaneio,
                    )
                }
            }
        }
    }

    if (prestadoraAberta) {
        com.bragro.mobile.ui.theme.JanelaApp(
            onDismissRequest = { prestadoraAberta = false },
            modifier = Modifier.fillMaxWidth(0.88f),
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            // v278 (mockup v337) -- título com ⓘ e ícones à direita (no próprio card).
            text = { androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.domain.LocalJanelaIntegracao provides com.bragro.mobile.ui.domain.JanelaIntegracao("Prestadora") { prestadoraAberta = false }) { Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) { ModuleProviderIntegrationCard(domainId = "estoque") } } },
            confirmButton = {},
        )
    }

    if (showForm) {
        SiloFormDialog(
            farms = farms, initial = editing, busy = busy, error = error,
            onDismiss = { showForm = false },
            onSubmit = { nome, produto, fab, farmId, cap, diam, alt, ext, crit, lemb ->
                viewModel.salvar(editing?.id, nome, produto, fab, farmId, cap, diam, alt, ext, crit, lemb) { ok -> if (ok) showForm = false }
            },
        )
    }

    leituraSilo?.let { silo ->
        LeituraDialog(
            siloNome = silo.nome, busy = busy, error = error,
            onDismiss = { leituraSilo = null },
            onSubmit = { nivel, temp, umid, dataBr ->
                viewModel.lancarLeitura(silo.id, nivel, temp, umid, dataBr) { ok -> if (ok) leituraSilo = null }
            },
        )
    }

    historicoSilo?.let { silo ->
        HistoricoLeiturasDialog(silo.nome, leituras, leiturasLoading, onExcluir = { id -> viewModel.excluirLeitura(silo.id, id) }) { historicoSilo = null }
    }
}

@Composable
private fun KpiBox(titulo: String, valor: String, modifier: Modifier = Modifier, destaque: Boolean = false) {
    Card(modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                valor,
                style = MaterialTheme.typography.titleMedium,
                color = if (destaque) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun HistoricoLeiturasDialog(siloNome: String, leituras: List<SiloLeituraData>, loading: Boolean, onExcluir: (String) -> Unit = {}, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { com.bragro.mobile.ui.domain.TituloJanela("Histórico", onFechar = onDismiss) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                when {
                    loading -> CircularProgressIndicator(modifier = Modifier.padding(12.dp))
                    leituras.isEmpty() -> Text("Nenhuma leitura nos últimos 60 dias.", style = MaterialTheme.typography.bodySmall)
                    else -> leituras.forEach { l ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${l.recordedAt.take(10).split("-").reversed().joinToString("/")} · ${l.nivelPct.toInt()}%" +
                                    (l.quantidadeT?.let { " · ${"%.1f".format(Locale("pt", "BR"), it)} t" } ?: "") +
                                    (l.temperaturaC?.let { " · $it °C" } ?: "") +
                                    (l.umidadePct?.let { " · $it %" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { onExcluir(l.id) }) {
                                com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Delete, contentDescription = "Excluir leitura", tint = com.bragro.mobile.ui.domain.corAtencao(), size = 18.dp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun AlertaBanner(texto: String, critico: Boolean) {
    // v1.6.23 (mockup v128) -- sem vermelho/rosa: aviso em laranja.
    val bg = com.bragro.mobile.ui.domain.corAtencao().copy(alpha = if (critico) 0.24f else 0.14f)
    val fg = MaterialTheme.colorScheme.onSurface
    Text(
        texto,
        style = MaterialTheme.typography.bodySmall,
        color = fg,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .background(bg, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

@Composable
private fun SiloCard(
    silo: SiloData,
    farmNome: String?,
    onEdit: () -> Unit,
    onLeitura: () -> Unit,
    onHistorico: () -> Unit,
    onArchive: () -> Unit,
    onSalvarRapido: (Double) -> Unit,
    busy: Boolean,
    onAbrirRomaneio: (String) -> Unit = {},
) {
    val base = (silo.estimadoPct ?: silo.nivelAtualPct ?: 0.0).toInt().toFloat()
    var pct by remember(base) { mutableStateOf(base) }
    val dirty = pct != base
    val estimado = silo.estimadoT != null
    val critico = pct > 0f && pct <= silo.nivelCriticoLimitePct
    // v41 -- o cartão do silo entra recolhido: nome, fazenda e quanto tem.
    // Toque em qualquer ponto abre o resto.
    var aberto by androidx.compose.runtime.saveable.rememberSaveable(silo.id) { mutableStateOf(true) } // v458 -- aberto; só Romaneios fecha
    com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            // v273 (mockup v328) -- padrão da plataforma: ícones na linha do
            // título, à direita (✓ verde, leitura, histórico, editar, lixeira
            // laranja); sem fundo colorido; data completa.
            val cs = MaterialTheme.colorScheme
            val laranja = com.bragro.mobile.ui.domain.corAtencao()
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    com.bragro.mobile.ui.domain.exibirTexto(silo.nome, true), // v275 (mockup v330) -- só o nome no título
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                )
                // v289 (mockup v376b) -- os botões desceram para baixo de 25/50/75/Cheio.
            }
            // v275 (mockup v330) -- bloco igual à plataforma: fazenda embaixo do
            // nome, anel com o % e as toneladas ao lado.
            val toneladas = silo.capacidadeT?.let { it * pct / 100.0 }
            Text(
                buildAnnotatedString {
                    append(farmNome?.let { com.bragro.mobile.ui.domain.exibirTexto(it, true) } ?: "Sem fazenda vinculada")
                    // v289 (mockup v376b) -- fazenda, marca e capacidade numa linha só.
                    silo.fabricante?.takeIf { it.isNotBlank() }?.let { append(" · " + com.bragro.mobile.ui.domain.exibirTexto(it, true)) }
                    silo.capacidadeT?.let { append(" · ${it.toInt()} t") }
                    if (silo.leituraAtrasada) {
                        append(" · ")
                        withStyle(SpanStyle(color = laranja)) { append("leitura pendente") }
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                    androidx.compose.material3.CircularProgressIndicator(
                        progress = { (pct / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxSize(),
                        color = if (critico || silo.status == "CRITICO") laranja else cs.primary,
                        trackColor = cs.outlineVariant,
                        strokeWidth = 5.dp,
                    )
                    Text("${pct.toInt()}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                // v289 (mockup v376b) -- dados em duas colunas: nome à esquerda, valor à direita.
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    @Composable
                    fun linha(nome: String, valor: String, negrito: Boolean = true, cor: androidx.compose.ui.graphics.Color = cs.onSurface) {
                        Row(Modifier.fillMaxWidth()) {
                            Text(nome, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
                            Text(valor, style = MaterialTheme.typography.bodySmall, fontWeight = if (negrito) FontWeight.Bold else null, color = cor)
                        }
                    }
                    silo.produto?.takeIf { it.isNotBlank() }?.let { linha("Grão", com.bragro.mobile.ui.domain.exibirTexto(it)) }
                    if (toneladas != null) linha("Estoque", "%.1f t".format(Locale("pt", "BR"), toneladas))
                    silo.capacidadeT?.let { linha("Capacidade", "${it.toInt()} t") }
                    silo.ultimaLeituraEm?.let {
                        Spacer(Modifier.height(6.dp)) // v399 (mockup aprovado) -- "Estimado em" um pouco afastado
                        linha(
                            if (estimado) "Estimado em" else if (silo.status == "CRITICO") "Crítico em" else "Leitura em",
                            com.bragro.mobile.ui.domain.diaMesBr(it),
                            negrito = false,
                            cor = if (silo.status == "CRITICO") laranja else cs.onSurface,
                        )
                    }
                }
            }
            if (aberto) {
            // v294 (mockup v395) -- 25/50/75/Cheio acima da barra; botões embaixo da barra.
            // v399 (mockup aprovado) -- botões de % menores, com mais espaço acima.
            Row(Modifier.fillMaxWidth().padding(top = 8.dp, start = 8.dp, end = 8.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(25f to "25%", 50f to "50%", 75f to "75%", 100f to "Cheio").forEach { (v, label) ->
                    OutlinedButton(border = null, onClick = { pct = v }, contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp), modifier = Modifier.weight(1f).height(28.dp)) {
                        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp))
                    }
                }
            }
            Slider(
                value = pct,
                onValueChange = { pct = it.toInt().toFloat() },
                valueRange = 0f..100f,
                modifier = Modifier.fillMaxWidth(),
            )
            // v289 (mockup v376b) -- botões espalhados por igual (v294: logo abaixo da barra).
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                @Composable
                fun icone(img: androidx.compose.ui.graphics.vector.ImageVector, nome: String, cor: androidx.compose.ui.graphics.Color, habilitado: Boolean = !busy, acao: () -> Unit) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.IconButton(onClick = acao, enabled = habilitado, modifier = Modifier.size(40.dp)) {
                            com.bragro.mobile.ui.domain.IconeNegrito(img, contentDescription = nome, tint = if (habilitado) cor else cor.copy(alpha = 0.35f), size = 22.dp)
                        }
                    }
                }
                icone(if (estimado && !dirty) Icons.Outlined.CheckCircle else com.bragro.mobile.ui.domain.IconesVazados.Salvar, if (estimado && !dirty) "Confirmar" else "Salvar", cs.primary, habilitado = !busy && (dirty || silo.leituraAtrasada || estimado)) { onSalvarRapido(pct.toDouble()) }
                icone(Icons.Outlined.Thermostat, "Lançar leitura", cs.onSurface, acao = onLeitura)
                icone(Icons.Outlined.History, "Histórico", cs.onSurface, acao = onHistorico)
                icone(Icons.Outlined.Edit, "Editar", cs.onSurface, acao = onEdit)
                icone(Icons.Outlined.Delete, "Arquivar", laranja, acao = onArchive)
            }
            if (estimado && silo.movimentos.isNotEmpty()) {
                // v294 (mockup v395) -- romaneios começam fechados; tocar no título abre/fecha.
                // v491 (plataforma v542) -- romaneios já abertos; título em negrito e filtro ⏷ à direita
                // (todos → entrada → saída). Tocar no título abre/fecha.
                var romAberto by androidx.compose.runtime.saveable.rememberSaveable(silo.id) { androidx.compose.runtime.mutableStateOf(true) }
                var romTipo by androidx.compose.runtime.saveable.rememberSaveable(silo.id) { androidx.compose.runtime.mutableStateOf("todos") }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Romaneios desde a última leitura (${silo.movimentos.size})") }
                            withStyle(SpanStyle(color = cs.onSurfaceVariant)) { append(" · base + ${"%.1f".format(Locale("pt", "BR"), silo.movimentos.sumOf { it.toneladas })} t") }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(1f).clickable { romAberto = !romAberto },
                    )
                    val rotFiltro = when (romTipo) { "entrada" -> "Só entradas"; "saida" -> "Só saídas"; else -> "Todos" }
                    com.bragro.mobile.ui.theme.IconeBalao(null) {
                        androidx.compose.material3.IconButton(onClick = { romAberto = true; romTipo = when (romTipo) { "todos" -> "entrada"; "entrada" -> "saida"; else -> "todos" } }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.FilterAlt, contentDescription = "Filtrar romaneios: $rotFiltro", tint = if (romTipo == "todos") cs.onSurface else cs.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                    if (romTipo != "todos") Text(if (romTipo == "entrada") "entrada" else "saída", style = MaterialTheme.typography.labelSmall, color = cs.primary)
                }
                if (romAberto) {
                var verTodos by androidx.compose.runtime.saveable.rememberSaveable(silo.id) { androidx.compose.runtime.mutableStateOf(false) }
                // v1.6.23 (mockup v128c, item 1) -- colunas alinhadas; tocar abre o romaneio.
                val nf1 = java.text.NumberFormat.getNumberInstance(Locale("pt", "BR")).apply { minimumFractionDigits = 1; maximumFractionDigits = 1 }
                // v1.6.24 (mockup v129, item 3) -- setinha no título Data; desempate pelo número.
                var romAsc by androidx.compose.runtime.saveable.rememberSaveable(silo.id) { androidx.compose.runtime.mutableStateOf(false) }
                Row(Modifier.fillMaxWidth().padding(top = 2.dp)) {
                    listOf("Nº" to 0.8f, "Tipo" to 1f, "Toneladas" to 1.1f, "Data" to 1.3f).forEachIndexed { i, (t, w) ->
                        Text(
                            if (i == 3) "$t ${if (romAsc) "↑" else "↓"}" else t,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (i == 3) FontWeight.Bold else null,
                            color = if (i == 3) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = if (i >= 2) androidx.compose.ui.text.style.TextAlign.End else null,
                            maxLines = 1, softWrap = false,
                            modifier = Modifier.weight(w).then(if (i == 3) Modifier.clickable { romAsc = !romAsc } else Modifier),
                        )
                    }
                }
                val cmpRom = compareBy<com.bragro.mobile.data.model.SiloMovimentoData> { it.data.take(10) }
                val filtrados = when (romTipo) { "entrada" -> silo.movimentos.filter { it.toneladas >= 0 }; "saida" -> silo.movimentos.filter { it.toneladas < 0 }; else -> silo.movimentos }
                val ordenados = if (romAsc) filtrados.sortedWith(cmpRom) else filtrados.sortedWith(cmpRom.reversed())
                (if (verTodos) ordenados else ordenados.take(5)).forEach { m ->
                    val estilo = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum")
                    Row(Modifier.fillMaxWidth().clickable { onAbrirRomaneio(m.romaneioId) }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(m.noRomaneio, style = estilo, maxLines = 1, modifier = Modifier.weight(0.8f))
                        Text(if (m.toneladas < 0) "saída" else "entrada", style = estilo, modifier = Modifier.weight(1f))
                        Text(
                            (if (m.toneladas < 0) "−" else "+") + nf1.format(kotlin.math.abs(m.toneladas)) + " t",
                            style = estilo,
                            color = if (m.toneladas < 0) com.bragro.mobile.ui.domain.corAtencao() else MaterialTheme.colorScheme.primary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.End,
                            maxLines = 1, softWrap = false,
                            modifier = Modifier.weight(1.1f),
                        )
                        Text(com.bragro.mobile.ui.domain.diaMesBr(m.data), style = estilo, textAlign = androidx.compose.ui.text.style.TextAlign.End, maxLines = 1, softWrap = false, modifier = Modifier.weight(1.3f))
                    }
                }
                if (ordenados.size > 5) Text(
                    if (verTodos) "Ver menos" else "Ver todos (${ordenados.size})",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable { verTodos = !verTodos }.padding(vertical = 6.dp),
                )
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Thermostat, contentDescription = null, modifier = Modifier.height(14.dp))
                    Text(" ${silo.temperaturaAtualC?.let { "${"%,.1f".format(java.util.Locale("pt", "BR"), it)} °C" } ?: "—"}", style = MaterialTheme.typography.labelSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(com.bragro.mobile.ui.domain.IconesVazados.Opacity, contentDescription = null, modifier = Modifier.height(14.dp))
                    Text(" ${silo.umidadeAtualPct?.let { "${"%,.1f".format(java.util.Locale("pt", "BR"), it)}%" } ?: "—"}", style = MaterialTheme.typography.labelSmall)
                }
            }
            Text(
                // v1.6.4 (mockup v105, item 7) -- "Manual" como na plataforma.
                "Manual · " + (silo.ultimaLeituraEm?.let { "última leitura ${it.take(10).split("-").reversed().joinToString("/")}" } ?: "nenhuma leitura ainda"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            }
        }
        // v273 -- rodapé de botões com nome saiu: os ícones estão na linha do título.
        // v460 (mockup v469) -- sem a setinha no canto do cartão.
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SiloFormDialog(
    farms: List<FarmLookupData>,
    initial: SiloData?,
    busy: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSubmit: (nome: String, produto: String, fabricante: String, farmId: String, capacidade: String, diametro: String, altura: String, externalId: String, nivelCritico: String, lembreteDias: String) -> Unit,
) {
    var nivelCritico by remember { mutableStateOf(initial?.nivelCriticoPct?.toString() ?: "") }
    var lembreteDias by remember { mutableStateOf(initial?.lembreteLeituraDias?.toString() ?: "") }
    var nome by remember { mutableStateOf(initial?.nome ?: "") }
    var produto by remember { mutableStateOf(initial?.produto ?: PRODUTOS[0]) }
    var fabricante by remember { mutableStateOf(initial?.fabricante ?: "") }
    var farmId by remember { mutableStateOf(initial?.farmId ?: "") }
    var capacidade by remember { mutableStateOf(initial?.capacidadeT?.toString() ?: "") }
    var diametro by remember { mutableStateOf(initial?.diametroM?.toString() ?: "") }
    var altura by remember { mutableStateOf(initial?.alturaM?.toString() ?: "") }
    var externalId by remember { mutableStateOf(initial?.externalId ?: "") }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { com.bragro.mobile.ui.domain.TituloJanela(if (initial != null) "Editar silo" else "Novo silo", onFechar = onDismiss, fecharEnabled = !busy) { com.bragro.mobile.ui.domain.SalvarIcone(enabled = !busy && nome.isNotBlank(), loading = busy, descricao = "Salvar", onClick = { onSubmit(nome, produto, fabricante, farmId, capacidade, diametro, altura, externalId, nivelCritico, lembreteDias) }) } },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome *") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
                SearchableDropdownField(value = produto, label = "Produto", options = PRODUTOS.map { it to it }, onSelect = { produto = it }, emptyOptionLabel = null)
                SearchableDropdownField(value = fabricante, label = "Fabricante", options = FABRICANTES.map { it to it }, onSelect = { fabricante = it }, emptyOptionLabel = "Não informado")
                SearchableDropdownField(value = farmId, label = "Fazenda", options = farms.map { it.id to it.name }, onSelect = { farmId = it }, emptyOptionLabel = "Sem fazenda")
                OutlinedTextField(
                    value = capacidade, onValueChange = { capacidade = it }, label = { Text("Capacidade (t)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = diametro, onValueChange = { diametro = it }, label = { Text("Diâmetro (m)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = altura, onValueChange = { altura = it }, label = { Text("Altura (m)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = nivelCritico, onValueChange = { nivelCritico = it }, label = { Text("Alerta crítico abaixo de (%) — padrão 15") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = lembreteDias, onValueChange = { lembreteDias = it }, label = { Text("Lembrar leitura a cada (dias) — padrão 7") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                OutlinedTextField(value = externalId, onValueChange = { externalId = it }, label = { Text("ID externo (sensor/provedor)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {},
        
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeituraDialog(
    siloNome: String,
    busy: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSubmit: (nivel: String, temp: String, umid: String, dataBr: String) -> Unit,
) {
    var nivel by remember { mutableStateOf("") }
    var temp by remember { mutableStateOf("") }
    var umid by remember { mutableStateOf("") }
    var dataBr by remember { mutableStateOf(todayBr()) }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { com.bragro.mobile.ui.domain.TituloJanela("Leitura", onFechar = onDismiss, fecharEnabled = !busy) { com.bragro.mobile.ui.domain.SalvarIcone(enabled = !busy && nivel.isNotBlank(), loading = busy, descricao = "Lançar", onClick = { onSubmit(nivel, temp, umid, dataBr) }) } },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nivel, onValueChange = { nivel = it }, label = { Text("Nível (%) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = temp, onValueChange = { temp = it }, label = { Text("Temperatura (°C)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = umid, onValueChange = { umid = it }, label = { Text("Umidade (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = dataBr, onValueChange = { dataBr = it }, label = { Text("Data *") }, placeholder = { Text("DD/MM/AAAA") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {},
        
    )
}

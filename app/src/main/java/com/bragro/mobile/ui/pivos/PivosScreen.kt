package com.bragro.mobile.ui.pivos

import com.bragro.mobile.ui.domain.porNome
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.RotateLeft
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.FilterAlt
import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.padding
import com.bragro.mobile.ui.util.LazyColumn
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import com.bragro.mobile.ui.util.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Opacity
import androidx.compose.material.icons.outlined.Power
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.WaterDrop
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import androidx.compose.material3.Badge
import com.bragro.mobile.ui.theme.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.zIndex
import androidx.compose.material3.FloatingActionButton
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.size
import com.bragro.mobile.ui.theme.OutlinedButton
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TextButton
import com.bragro.mobile.ui.theme.TopoBarra as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.model.BalancoHidricoPontoData
import com.bragro.mobile.data.model.FarmLookupData
import com.bragro.mobile.data.model.PivoData
import com.bragro.mobile.data.model.PivoTelemetriaLogData
import com.bragro.mobile.ui.domain.ModuleChartsCard
import com.bragro.mobile.data.repo.PivosRepository
import com.bragro.mobile.ui.domain.BarSeries
import com.bragro.mobile.ui.domain.ModuleProviderIntegrationCard
import com.bragro.mobile.ui.domain.SimpleBarChart
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

// Pivôs de Irrigação (Lindsay FieldNET/Valley 365-AgSense/Reinke ReinCloud)
// -- pedido do usuário com documentação técnica completa de integração
// OAuth2. Mesmo scaffolding dos demais módulos com fabricante externo
// (Frota/Romaneio/Pecuária): cadastro, telemetria e "controle" 100%
// funcionais via registro manual; sincronização automática real fica
// stub (ver ModuleProviderIntegrationCard, domainId "pivos") até alguma
// marca aprovar parceria de desenvolvedor.

private val STATUS_OPTIONS = listOf("RUNNING_WATER" to "Irrigando", "RUNNING_DRY" to "Girando (sem água)", "STOPPED" to "Parado", "OFFLINE" to "Offline")
private val SENTIDO_OPTIONS = listOf("CLOCKWISE" to "Horário", "COUNTER_CLOCKWISE" to "Anti-horário")
private val MARCAS = listOf("Lindsay FieldNET", "Valley 365/AgSense", "Reinke ReinCloud")

// v492 (regra geral, sem azul) -- balanço hídrico em verde, amarelo e laranja.
private val COR_LAMINA = androidx.compose.ui.graphics.Color(0xFF2F6F4F)
private val COR_CHUVA = androidx.compose.ui.graphics.Color(0xFFD6A81E)
private val COR_CHUVA_CLIMA = androidx.compose.ui.graphics.Color(0xFFE67E22)

private fun statusLabel(status: String?): String = STATUS_OPTIONS.firstOrNull { it.first == status }?.second ?: "Offline"
private fun todayBr(): String = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(java.util.Date())
private fun brDateToIsoOrNull(br: String): String? {
    val m = Regex("^(\\d{2})/(\\d{2})/(\\d{4})$").find(br.trim()) ?: return null
    val (d, mo, y) = m.destructured
    return "$y-$mo-$d"
}

class PivosViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = PivosRepository(app)

    var pivos = mutableStateOf<List<PivoData>>(emptyList())
        private set
    var farms = mutableStateOf<List<FarmLookupData>>(emptyList())
        private set
    var balanco = mutableStateOf<List<BalancoHidricoPontoData>>(emptyList())
        private set
    var historico = mutableStateOf<List<PivoTelemetriaLogData>>(emptyList())
        private set
    var historicoLoading = mutableStateOf(false)
        private set
    var loading = mutableStateOf(false)
        private set
    var busy = mutableStateOf(false)
        private set
    var errorMessage = mutableStateOf<String?>(null)
        private set

    fun load() {
        loading.value = true
        viewModelScope.launch {
            pivos.value = repo.listar()?.pivos ?: emptyList()
            farms.value = repo.listarFazendas()
            balanco.value = repo.balancoHidrico()?.balanco ?: emptyList()
            loading.value = false
        }
    }

    /** Histórico de telemetria (últimos 60 dias) de um pivô. */
    fun carregarHistorico(pivoId: String) {
        historico.value = emptyList()
        historicoLoading.value = true
        viewModelScope.launch {
            historico.value = repo.listarTelemetria(pivoId, 60)?.logs ?: emptyList()
            historicoLoading.value = false
        }
    }

    fun refreshBalanco(pivoId: String?) {
        viewModelScope.launch { balanco.value = repo.balancoHidrico(pivoId)?.balanco ?: emptyList() }
    }

    fun salvar(id: String?, nome: String, marca: String, farmId: String?, raioM: String, latitude: String, longitude: String, onDone: (Boolean) -> Unit) {
        busy.value = true
        errorMessage.value = null
        viewModelScope.launch {
            val result = repo.salvar(id, nome, marca, farmId?.takeIf { it.isNotBlank() }, raioM.replace(',', '.').toDoubleOrNull(), latitude.replace(',', '.').toDoubleOrNull(), longitude.replace(',', '.').toDoubleOrNull())
            busy.value = false
            if (result?.ok == true) {
                pivos.value = repo.listar()?.pivos ?: pivos.value
                onDone(true)
            } else {
                errorMessage.value = result?.error ?: "Falha ao salvar pivô."
                onDone(false)
            }
        }
    }

    fun arquivar(id: String) {
        viewModelScope.launch {
            repo.arquivar(id)
            pivos.value = repo.listar()?.pivos ?: pivos.value
        }
    }

    /** Painel de "controle" -- SEM comando real pro equipamento (não há
     * parceria com nenhum fabricante ainda). Só registra o estado
     * desejado, igual a um registro manual. */
    fun registrarControle(id: String, status: String, lamina: String, sentido: String, onDone: (Boolean) -> Unit) {
        busy.value = true
        viewModelScope.launch {
            val result = repo.registrarControle(id, status, lamina.toDoubleOrNull(), sentido)
            busy.value = false
            if (result?.ok == true) {
                pivos.value = repo.listar()?.pivos ?: pivos.value
                onDone(true)
            } else {
                errorMessage.value = result?.error ?: "Falha ao registrar o comando."
                onDone(false)
            }
        }
    }

    /** Ligar com um toque (mesmo registro de estado desejado do painel Controle). */
    fun ligar(pivo: PivoData) {
        busy.value = true
        viewModelScope.launch {
            val result = repo.registrarControle(pivo.id, "RUNNING_WATER", null, null)
            busy.value = false
            if (result?.ok == true) pivos.value = repo.listar()?.pivos ?: pivos.value
            else errorMessage.value = result?.error ?: "Falha ao ligar o pivô."
        }
    }

    /** Desligar + lâmina aplicada (atalhos 5/10/15/20 mm) já lançada no balanço hídrico. */
    fun desligar(pivo: PivoData, laminaMm: Double, horas: Double?, onDone: (Boolean) -> Unit) {
        busy.value = true
        viewModelScope.launch {
            val result = repo.registrarControle(pivo.id, "STOPPED", null, null)
            if (result?.ok == true && laminaMm > 0) {
                val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
                fmt.timeZone = java.util.TimeZone.getTimeZone("UTC")
                repo.lancarTelemetria(pivo.id, laminaMm, 0.0, horas, fmt.format(java.util.Date()))
            }
            busy.value = false
            if (result?.ok == true) {
                pivos.value = repo.listar()?.pivos ?: pivos.value
                refreshBalanco(null)
                onDone(true)
            } else {
                errorMessage.value = result?.error ?: "Falha ao desligar o pivô."
                onDone(false)
            }
        }
    }

    /** v1.6.4 (mockup v105, item 7) -- leitura manual completa, igual à plataforma. */
    fun lancarLeitura(pivo: PivoData, dataBr: String, status: String, sentido: String, angulo: String, lamina: String, pressao: String, horas: String, chuva: String, onDone: (Boolean) -> Unit) {
        fun d(v: String) = v.trim().replace(",", ".").takeIf { it.isNotEmpty() }?.toDoubleOrNull()
        val iso = brDateToIsoOrNull(dataBr)
        if (iso == null) { errorMessage.value = "Data inválida."; onDone(false); return }
        busy.value = true
        viewModelScope.launch {
            val r = repo.registrarControle(pivo.id, status, d(lamina), sentido, d(angulo), d(pressao))
            var ok = r?.ok == true
            if (ok && ((d(lamina) ?: 0.0) > 0 || (d(chuva) ?: 0.0) > 0 || d(horas) != null)) {
                val agora = SimpleDateFormat("HH:mm:ss", Locale.US).apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }.format(java.util.Date())
                ok = repo.lancarTelemetria(pivo.id, d(lamina) ?: 0.0, d(chuva) ?: 0.0, d(horas), "${iso}T$agora.000Z")?.ok == true
            }
            busy.value = false
            if (ok) {
                pivos.value = repo.listar()?.pivos ?: pivos.value
                refreshBalanco(null)
                onDone(true)
            } else {
                errorMessage.value = r?.error ?: "Falha ao lançar a leitura."
                onDone(false)
            }
        }
    }

    fun excluirLeitura(pivoId: String, logId: String) {
        viewModelScope.launch {
            if (repo.excluirLeitura(true, logId)) {
                carregarHistorico(pivoId)
                pivos.value = repo.listar()?.pivos ?: pivos.value
                refreshBalanco(null)
            } else errorMessage.value = "Não foi possível excluir a leitura."
        }
    }

    fun lancarTelemetria(pivoId: String, waterAppliedMm: String, rainGaugeMm: String, dataBr: String, onDone: (Boolean) -> Unit) {
        val iso = brDateToIsoOrNull(dataBr)
        val lamina = waterAppliedMm.toDoubleOrNull()
        if (iso == null || lamina == null) {
            errorMessage.value = "Data ou lâmina inválida."
            onDone(false)
            return
        }
        busy.value = true
        viewModelScope.launch {
            val result = repo.lancarTelemetria(pivoId, lamina, rainGaugeMm.toDoubleOrNull() ?: 0.0, null, "${iso}T00:00:00.000Z")
            busy.value = false
            if (result?.ok == true) {
                pivos.value = repo.listar()?.pivos ?: pivos.value
                refreshBalanco(null)
                onDone(true)
            } else {
                errorMessage.value = result?.error ?: "Falha ao lançar telemetria."
                onDone(false)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PivosScreen(onBack: () -> Unit, viewModel: PivosViewModel = viewModel()) {
    LaunchedEffect(Unit) { viewModel.load() }
    val pivosTodos by viewModel.pivos
    val farmSel = com.bragro.mobile.ui.domain.FarmSelection.selected.value
    val farms by viewModel.farms
    // v14: só a fazenda escolhida no topo.
    val ordem = com.bragro.mobile.ui.domain.rememberOrdem("pivos") // v582
    val pivos = remember(pivosTodos, farms, farmSel, ordem.value) {
        run {
        // v1.6.8 (mockup v109b) -- nunca esconde pivôs da conta: pivô cuja
        // fazenda não está no cadastro guardado no celular entra na lista, e
        // se o filtro deixaria a lista vazia, mostra todos.
        if (farmSel == null) pivosTodos else {
            val alvo = com.bragro.mobile.ui.domain.normalizarTexto(farmSel)
            val filtrados = pivosTodos.filter { x ->
                val nome = farms.firstOrNull { it.id == x.farmId }?.name
                nome == null || com.bragro.mobile.ui.domain.normalizarTexto(nome) == alvo
            }
            filtrados.ifEmpty { pivosTodos }
        }
        }.porNome(ordem.value) { it.nome }
    }
    // v53 -- só os últimos 30 dias de verdade: nada depois de hoje.
    val balancoBruto by viewModel.balanco
    val hojeIso = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
    val balanco = remember(balancoBruto, hojeIso) { balancoBruto.filter { it.data.take(10) <= hojeIso }.takeLast(30) }
    val loading by viewModel.loading
    val busy by viewModel.busy
    val error by viewModel.errorMessage
    var showNovo by remember { mutableStateOf(false) }
    var balancoOpen by remember { mutableStateOf(true) } // v1.6.8 -- só Pivôs e Balanço, já abertos
    var graficosOpen by remember { mutableStateOf(false) }
    var pivosOpen by remember { mutableStateOf(true) } // v44: abre na lista, igual à plataforma (Visão: Pivôs)
    var prestadoraAberta by remember { mutableStateOf(false) }
    var filtroPivo by remember { mutableStateOf<String?>(null) }
    var filtroMenu by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<PivoData?>(null) }
    var telemetriaPivo by remember { mutableStateOf<PivoData?>(null) }
    var controlePivo by remember { mutableStateOf<PivoData?>(null) }
    var desligarPivo by remember { mutableStateOf<PivoData?>(null) }
    var historicoPivo by remember { mutableStateOf<PivoData?>(null) }
    val historico by viewModel.historico
    val historicoLoading by viewModel.historicoLoading

    Scaffold(
        // v215 -- adicionar no botão verde (antes ficava em Operações).
        // v275 (mockup v330) -- sem botão verde: "+" na linha do título.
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
                        androidx.compose.foundation.layout.Column { androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text("Pivôs de Irrigação", color = MaterialTheme.colorScheme.onSurface)
                        }
com.bragro.mobile.ui.theme.DicaTexto("Cadastre e lance manualmente.", linhas = 2) }
                    }
                
                    }
                } },
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    // v488 (mockup aprovado, item 14) -- Fabricante (acesso automático) no topo, como em Silos.
                    androidx.compose.foundation.layout.Column { androidx.compose.material3.IconButton(onClick = { prestadoraAberta = true }, modifier = Modifier.size(40.dp)) { com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.domain.IconesVazados.OfflineBolt, contentDescription = "Acesso automático (fabricante)", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp) } }
                    androidx.compose.foundation.layout.Column { com.bragro.mobile.ui.domain.NovoIconeTopo(Icons.Outlined.WaterDrop, "Novo pivô", onClick = { editing = null; showNovo = true }) }
                    Column {
                        /* v275 (mockup v331) -- sem casinha na página inicial do módulo */
                    } } },
            )
        },
        // v1.6.10 -- bloco Ações de volta (padrão do app); + Pivô fica em Operações.
    ) { padding ->
        // v1.6.8 -- puxar a tela para baixo atualiza (substitui o botão Atualizar).
        val puxar = androidx.compose.material3.pulltorefresh.rememberPullToRefreshState()
        if (puxar.isRefreshing) LaunchedEffect(Unit) { viewModel.load() }
        LaunchedEffect(loading) { if (!loading && puxar.isRefreshing) puxar.endRefresh() }
        Box(Modifier.fillMaxSize().padding(padding).nestedScroll(puxar.nestedScrollConnection)) {
        androidx.compose.material3.pulltorefresh.PullToRefreshContainer(state = puxar, modifier = Modifier.align(Alignment.TopCenter).zIndex(1f))
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp), // v469 -- margens padrão
            contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp), // v469 -- mais espaço entre os blocos
        ) {
            item(key = "acoes") {
                    // v14: abas Dados / Operações / Arquivos, iguais aos outros módulos.
                    com.bragro.mobile.ui.domain.AcoesEmAbas(
                        dados = {
                            // v1.6.10 -- só Pivôs e Balanço no Dados (pedido do usuário).
                            com.bragro.mobile.ui.domain.LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconesVazados.ViewList, label = "Pivôs", active = pivosOpen, onClick = { pivosOpen = !pivosOpen })
                            com.bragro.mobile.ui.domain.LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconesVazados.Opacity, label = "Balanço", active = balancoOpen, onClick = { balancoOpen = !balancoOpen })
                        },
                        operacoes = {
                            com.bragro.mobile.ui.domain.LabeledIconButton(icon = Icons.Outlined.Refresh, label = "Atualizar", loading = loading, onClick = { viewModel.load() })
                            // v488 (mockup aprovado) -- Fabricante subiu para o ⚡ do topo.
                            com.bragro.mobile.ui.domain.SincronizarButton()
                        },
                        arquivos = {
                            com.bragro.mobile.ui.domain.ExportarMenu {
                            com.bragro.mobile.ui.domain.ArquivosTabela("Pivôs de Irrigação", listOf("Pivô", "Fazenda", "Marca", "Status", "Ângulo", "Lâmina (mm)", "Pressão (psi)", "Raio (m)")) {
                                pivos.map { p ->
                                    listOf(p.nome, farms.firstOrNull { it.id == p.farmId }?.name.orEmpty(), p.marca, statusLabel(p.status), p.anguloAtual?.toInt()?.toString().orEmpty(), p.laminaAtualMm?.toString().orEmpty(), p.pressaoPsi?.toInt()?.toString().orEmpty(), p.raioM?.toInt()?.toString().orEmpty())
                                }
                            }
                            }
                        },
                    )
            }
            when {
                !pivosOpen -> {}
                loading -> item(key = "loading") {
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(modifier = Modifier.padding(top = 24.dp))
                    }
                }
                pivos.isEmpty() -> {
                    item(key = "vazio") {
                        Text("Nenhum pivô. Toque para adicionar.", modifier = Modifier.padding(vertical = 12.dp))
                    }
                    item(key = "exemplo") {
                        // Card de exemplo (fictício, sem ação) -- mostra o layout antes do primeiro cadastro.
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PivoCard(
                                pivo = PivoData(
                                    id = "exemplo", nome = "Pivô 01", marca = MARCAS[0], status = "RUNNING_WATER",
                                    anguloAtual = 142.0, laminaAtualMm = 8.0, pressaoPsi = 38.0,
                                ),
                                farmNome = "Fazenda exemplo",
                                onEdit = {}, onTelemetria = {}, onHistorico = {}, onControle = {}, onArchive = {},
                                onLigar = {}, onDesligar = {}, busy = true,
                            )
                            Text("Exemplo. Some ao cadastrar o primeiro pivô.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                else -> items(pivos, key = { it.id }) { pivo ->
                    com.bragro.mobile.ui.domain.ComSeta(pivo.id == pivos.first().id, ordem) { PivoCard(
                        pivo = pivo,
                        farmNome = farms.firstOrNull { it.id == pivo.farmId }?.name,
                        onEdit = { editing = pivo; showNovo = true },
                        onTelemetria = { telemetriaPivo = pivo },
                        onHistorico = { historicoPivo = pivo; viewModel.carregarHistorico(pivo.id) },
                        onControle = { controlePivo = pivo },
                        onArchive = { viewModel.arquivar(pivo.id) },
                        onLigar = { viewModel.ligar(pivo) },
                        onDesligar = { desligarPivo = pivo },
                        busy = busy,
                    ) }
                }
            }
            // Balanço Hídrico -- lâmina aplicada + chuva (pluviômetro) por dia.
            if (balancoOpen) item(key = "balanco") {
                com.bragro.mobile.ui.domain.BlocoGraficoBarras(
                    titulo = "Balanço hídrico (30 dias)",
                    categorias = balanco.map { com.bragro.mobile.ui.domain.diaMesBr(it.data) },
                    series = listOf("Lâmina aplicada" to balanco.map { it.laminaMm }, "Chuva (pluviômetro)" to balanco.map { it.chuvaMm }, "Chuva (módulo Clima, automática)" to balanco.map { it.chuvaClimaMm }, "Total (oferta de água)" to balanco.map { it.laminaMm + it.chuvaMm + it.chuvaClimaMm }),
                    isMoney = false,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        // v44 -- igual à plataforma: título com o recorte, barras
                        // por fonte de água, linha do total e a nota explicativa.
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("Balanço hídrico · últimos 30 dias", style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            Spacer(Modifier.size(6.dp))
                            Text(pivos.firstOrNull { it.id == filtroPivo }?.nome ?: "todos os pivôs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (balanco.isEmpty()) {
                            Text("Sem registros de telemetria no período.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            SimpleBarChart(
                                categories = balanco.map { com.bragro.mobile.ui.domain.diaMesBr(it.data) },
                                series = listOf(
                                    BarSeries("Lâmina aplicada", balanco.map { it.laminaMm }, COR_LAMINA),
                                    BarSeries("Chuva (pluviômetro)", balanco.map { it.chuvaMm }, COR_CHUVA),
                                    BarSeries("Chuva (módulo Clima, automática)", balanco.map { it.chuvaClimaMm }, COR_CHUVA_CLIMA),
                                ),
                                isMoney = false,
                                barsHeight = 170.dp,
                                linha = BarSeries("Total (oferta de água)", balanco.map { it.laminaMm + it.chuvaMm + it.chuvaClimaMm }, MaterialTheme.colorScheme.onSurface),
                            )
                        }
                        Text(
                            "Lâmina + chuva por dia. Não calcula a necessidade.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        }
    }

    if (graficosOpen) {
        com.bragro.mobile.ui.theme.JanelaApp(
            onDismissRequest = { graficosOpen = false },
            modifier = Modifier.fillMaxWidth(0.96f),
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            title = { com.bragro.mobile.ui.domain.TituloJanela("Gráficos", onFechar = { graficosOpen = false }) },
            text = { Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) { ModuleChartsCard(domainId = "pivos", showHeader = false) } },
            confirmButton = {},
        )
    }
    if (prestadoraAberta) {
        com.bragro.mobile.ui.theme.JanelaApp(
            onDismissRequest = { prestadoraAberta = false },
            modifier = Modifier.fillMaxWidth(0.88f),
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            // v278 (mockup v337) -- título com ⓘ e ícones à direita (no próprio card).
            text = { androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.domain.LocalJanelaIntegracao provides com.bragro.mobile.ui.domain.JanelaIntegracao("Sincronização") { prestadoraAberta = false }) { Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) { ModuleProviderIntegrationCard(domainId = "pivos") } } },
            confirmButton = {},
        )
    }

    if (showNovo) {
        NovoPivoDialog(
            farms = farms,
            initial = editing,
            busy = busy,
            error = error,
            onDismiss = { showNovo = false },
            onSubmit = { nome, marca, farmId, raioM, lat, lon ->
                viewModel.salvar(editing?.id, nome, marca, farmId, raioM, lat, lon) { ok -> if (ok) showNovo = false }
            },
        )
    }

    telemetriaPivo?.let { pivo ->
        LeituraPivoDialog(
            pivo = pivo,
            busy = busy,
            onDismiss = { telemetriaPivo = null },
            onSubmit = { dataBr, status, sentido, angulo, lamina, pressao, horas, chuva ->
                viewModel.lancarLeitura(pivo, dataBr, status, sentido, angulo, lamina, pressao, horas, chuva) { ok -> if (ok) telemetriaPivo = null }
            },
        )
    }

    historicoPivo?.let { pivo ->
        HistoricoTelemetriaDialog(pivo.nome, historico, historicoLoading, onExcluir = { logId -> viewModel.excluirLeitura(pivo.id, logId) }) { historicoPivo = null }
    }

    controlePivo?.let { pivo ->
        ControleDialog(
            pivo = pivo,
            busy = busy,
            error = error,
            onDismiss = { controlePivo = null },
            onSubmit = { status, lamina, sentido ->
                viewModel.registrarControle(pivo.id, status, lamina, sentido) { ok -> if (ok) controlePivo = null }
            },
        )
    }
}

@Composable
private fun HistoricoTelemetriaDialog(pivoNome: String, logs: List<PivoTelemetriaLogData>, loading: Boolean, onExcluir: (String) -> Unit = {}, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { com.bragro.mobile.ui.domain.TituloJanela("Histórico", onFechar = onDismiss) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                when {
                    loading -> CircularProgressIndicator(modifier = Modifier.padding(12.dp))
                    logs.isEmpty() -> Text("Nenhuma telemetria nos últimos 60 dias.", style = MaterialTheme.typography.bodySmall)
                    else -> logs.forEach { l ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${dataHoraBr(l.recordedAt)} · lâmina ${l.waterAppliedMm} mm · chuva ${l.rainGaugeMm} mm" +
                                    (l.operatingHours?.let { " · $it h" } ?: ""),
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
private fun PivoCard(
    pivo: PivoData,
    farmNome: String?,
    onEdit: () -> Unit,
    onTelemetria: () -> Unit,
    onHistorico: () -> Unit,
    onControle: () -> Unit,
    onArchive: () -> Unit,
    onLigar: () -> Unit,
    onDesligar: () -> Unit,
    busy: Boolean,
) {
    // v591 (mockup aprovado, item 3, igual à plataforma) -- o pivô desenhado: braço no ângulo da última leitura e a
    // parte pintada mostrando por onde já passou.
    val c = com.bragro.mobile.ui.theme.cores()
    val ligado = pivo.status == "RUNNING_WATER" || pivo.status == "RUNNING_DRY"
    val ang = (pivo.anguloAtual ?: 0.0).coerceIn(0.0, 360.0).toFloat()
    val forma = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
    com.bragro.mobile.ui.theme.NoBlocoPrincipal(c) {
        Column(Modifier.fillMaxWidth().clip(forma).background(c.principal).padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                com.bragro.mobile.ui.domain.QuadroIcone(com.bragro.mobile.ui.theme.TracoCampo.Droplets, 36)
                Column(Modifier.weight(1f)) {
                    Text(com.bragro.mobile.ui.domain.exibirTexto(pivo.nome, true), fontSize = 16.sp, lineHeight = 20.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold)
                    Text(listOfNotNull(farmNome?.let { com.bragro.mobile.ui.domain.exibirTexto(it, true) }, pivo.marca).joinToString(" · "), fontSize = 12.5.sp, lineHeight = 16.sp)
                }
            }
            Row {
                when (pivo.status) {
                    "RUNNING_WATER" -> com.bragro.mobile.ui.domain.Etiqueta("Irrigando", 0)
                    "RUNNING_DRY" -> com.bragro.mobile.ui.domain.Etiqueta("Andando sem água", 1)
                    "STOPPED" -> com.bragro.mobile.ui.domain.Etiqueta("Parado", 3)
                    else -> com.bragro.mobile.ui.domain.Etiqueta("Sem sinal", 3)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                androidx.compose.foundation.Canvas(Modifier.size(112.dp)) {
                    val centro = center
                    val r = size.minDimension / 2f
                    drawCircle(c.quadro, r)
                    val dentro = r * 0.89f
                    drawCircle(c.apoio, dentro)
                    val topo = androidx.compose.ui.geometry.Offset(centro.x - dentro, centro.y - dentro)
                    val tam = androidx.compose.ui.geometry.Size(dentro * 2, dentro * 2)
                    if (pivo.anguloAtual != null) drawArc(androidx.compose.ui.graphics.Color(0xFF2A8FD0).copy(alpha = 0.5f), -90f, ang, true, topLeft = topo, size = tam)
                    listOf(0.33f, 0.66f).forEach { k -> drawCircle(c.quadro, dentro * k, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx())) }
                    if (pivo.anguloAtual != null) {
                        val a = Math.toRadians((ang - 90f).toDouble())
                        fun ponto(k: Float) = androidx.compose.ui.geometry.Offset(centro.x + (dentro * k * Math.cos(a)).toFloat(), centro.y + (dentro * k * Math.sin(a)).toFloat())
                        drawLine(c.texto, centro, ponto(1f), 3.dp.toPx(), androidx.compose.ui.graphics.StrokeCap.Round)
                        listOf(0.33f, 0.66f, 1f).forEach { k -> drawCircle(c.texto, 2.8.dp.toPx(), ponto(k)) }
                    }
                    drawCircle(c.texto, 5.dp.toPx())
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(pivo.anguloAtual?.let { "${it.toInt()}°" } ?: "—", fontSize = 28.sp, lineHeight = 32.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold)
                    SENTIDO_OPTIONS.firstOrNull { it.first == pivo.sentido }?.second?.let { Text(it.lowercase(), fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) }
                    pivo.raioM?.let {
                        Text("raio ${it.toInt()} m", fontSize = 13.sp)
                        Text("cobre " + "%.1f ha".format(Locale("pt", "BR"), Math.PI * it * it / 10000), fontSize = 13.sp)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "Lâmina" to (pivo.laminaAtualMm?.let { "%.1f mm".format(Locale("pt", "BR"), it) } ?: "—"),
                    "Pressão" to (pivo.pressaoPsi?.let { "${it.toInt()} psi" } ?: "—"),
                ).forEach { (n, v) ->
                    val letra = if (c.escuro) androidx.compose.ui.graphics.Color.White else c.texto
                    Column(Modifier.weight(1f).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(c.apoio).padding(horizontal = 11.dp, vertical = 7.dp)) {
                        Text(n, fontSize = 12.sp, color = letra)
                        Text(v, fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold, color = letra)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                com.bragro.mobile.ui.login.BotaoGrande(if (ligado) "Desligar" else "Ligar", if (ligado) com.bragro.mobile.ui.domain.IconesVazados.StopCircle else com.bragro.mobile.ui.domain.IconesVazados.PlayCircle, Modifier.weight(1f), principal = true) { if (!busy) { if (ligado) onDesligar() else onLigar() } }
                com.bragro.mobile.ui.login.BotaoGrande("Lançar lâmina", Icons.Outlined.AddCircleOutline, Modifier.weight(1f), fundo = c.quadro, cor = c.texto) { if (!busy) onTelemetria() }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text((pivo.ultimaSincronizacaoEm ?: pivo.ultimaLeituraEm)?.let { (if (pivo.ultimaSincronizacaoEm != null) "Lido em " else "Lançado em ") + dataHoraBr(it) } ?: "Sem leitura", fontSize = 12.5.sp, lineHeight = 16.sp, modifier = Modifier.weight(1f))
                @Composable
                fun botao(img: androidx.compose.ui.graphics.vector.ImageVector, nome: String, acao: () -> Unit) {
                    IconButton(onClick = acao, enabled = !busy, modifier = Modifier.size(40.dp)) { com.bragro.mobile.ui.domain.IconeNegrito(img, contentDescription = nome, tint = c.texto, size = 20.dp) }
                }
                botao(Icons.Outlined.History, "Histórico", onHistorico)
                botao(Icons.Outlined.Edit, "Editar", onEdit)
                botao(Icons.Outlined.Archive, "Arquivar", onArchive)
            }
        }
    }
}

@Composable
private fun DesligarDialog(
    pivoNome: String,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (laminaMm: Double, horas: Double?) -> Unit,
) {
    var lamina by remember { mutableStateOf("") }
    var horas by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { com.bragro.mobile.ui.domain.TituloJanela("Desligar", onFechar = onDismiss, fecharEnabled = !busy) { com.bragro.mobile.ui.domain.SalvarIcone(enabled = !busy, loading = busy, descricao = "Desligar", onClick = { onSubmit(lamina.replace(',', '.').toDoubleOrNull() ?: 0.0, horas.replace(',', '.').toDoubleOrNull()) }) } },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Lâmina aplicada nesta irrigação (mm)", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("5", "10", "15", "20").forEach { v ->
                        OutlinedButton(onClick = { lamina = v }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)) {
                            Text("$v mm", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                OutlinedTextField(
                    value = lamina, onValueChange = { lamina = it }, label = { Text("Digitar o valor (mm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = horas, onValueChange = { horas = it }, label = { Text("Horas de operação (opcional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
            }
        },
        confirmButton = {},
        
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NovoPivoDialog(
    farms: List<FarmLookupData>,
    initial: PivoData?,
    busy: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSubmit: (nome: String, marca: String, farmId: String?, raioM: String, latitude: String, longitude: String) -> Unit,
) {
    var nome by remember { mutableStateOf(initial?.nome ?: "") }
    var marca by remember { mutableStateOf(initial?.marca ?: MARCAS[0]) }
    var farmId by remember { mutableStateOf(initial?.farmId ?: "") }
    var raioM by remember { mutableStateOf(initial?.raioM?.toString() ?: "") }
    var latitude by remember { mutableStateOf(initial?.latitude?.toString() ?: "") }
    var longitude by remember { mutableStateOf(initial?.longitude?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { com.bragro.mobile.ui.domain.TituloJanela("Pivô", onFechar = onDismiss, fecharEnabled = !busy, divisoria = true) { com.bragro.mobile.ui.domain.SalvarIcone(enabled = nome.isNotBlank(), loading = busy, onClick = { onSubmit(nome, marca, farmId.takeIf { it.isNotBlank() }, raioM, latitude, longitude) }) } },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome *") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
                SearchableDropdownField(value = marca, label = "Marca / fabricante", options = MARCAS.map { it to it }, onSelect = { marca = it }, onCreate = { marca = it }, emptyOptionLabel = null)
                SearchableDropdownField(
                    value = farmId, label = "Fazenda",
                    options = farms.map { it.id to it.name },
                    onSelect = { farmId = it },
                    emptyOptionLabel = "Sem fazenda",
                )
                OutlinedTextField(
                    value = raioM, onValueChange = { raioM = it }, label = { Text("Raio irrigado (m)") },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = latitude, onValueChange = { latitude = it }, label = { Text("Latitude") },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = longitude, onValueChange = { longitude = it }, label = { Text("Longitude") },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {},
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TelemetriaDialog(
    pivoNome: String,
    busy: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSubmit: (waterAppliedMm: String, rainGaugeMm: String, dataBr: String) -> Unit,
) {
    var water by remember { mutableStateOf("") }
    var rain by remember { mutableStateOf("0") }
    var dataBr by remember { mutableStateOf(todayBr()) }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { com.bragro.mobile.ui.domain.TituloJanela("Telemetria", onFechar = onDismiss, fecharEnabled = !busy) { com.bragro.mobile.ui.domain.SalvarIcone(enabled = water.isNotBlank(), loading = busy, descricao = "Lançar", onClick = { onSubmit(water, rain, dataBr) }) } },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = water, onValueChange = { water = it }, label = { Text("Lâmina aplicada (mm) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = rain, onValueChange = { rain = it }, label = { Text("Chuva no pluviômetro (mm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ControleDialog(
    pivo: PivoData,
    busy: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSubmit: (status: String, laminaAtualMm: String, sentido: String) -> Unit,
) {
    var status by remember { mutableStateOf(pivo.status ?: "STOPPED") }
    var lamina by remember { mutableStateOf(pivo.laminaAtualMm?.toString() ?: "") }
    var sentido by remember { mutableStateOf(pivo.sentido ?: SENTIDO_OPTIONS[0].first) }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { com.bragro.mobile.ui.domain.TituloJanela("Controle", onFechar = onDismiss, fecharEnabled = !busy) { com.bragro.mobile.ui.domain.SalvarIcone(enabled = !busy, loading = busy, descricao = "Registrar", onClick = { onSubmit(status, lamina, sentido) }) } },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Só registra. Não liga o pivô.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SearchableDropdownField(value = status, label = "Status (ligar/desligar)", options = STATUS_OPTIONS, onSelect = { status = it }, emptyOptionLabel = null)
                OutlinedTextField(
                    value = lamina, onValueChange = { lamina = it }, label = { Text("Lâmina desejada (mm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors(),
                )
                SearchableDropdownField(value = sentido, label = "Sentido de rotação", options = SENTIDO_OPTIONS, onSelect = { sentido = it }, emptyOptionLabel = null)
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {},
        
    )
}

@Composable
private fun SecaoCabecalho(titulo: String, aberto: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onToggle() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(titulo, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        com.bragro.mobile.ui.domain.CantoL(aberto, borda = false)
    }
}

/** ISO (2026-10-16T18:42:00Z) -> 16/10/2026 15:42 (horário de Brasília) -- v17. */
private fun dataHoraBr(iso: String): String = runCatching {
    val inst = java.time.Instant.parse(iso)
    java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm").withZone(java.time.ZoneId.of("America/Sao_Paulo")).format(inst)
}.getOrElse {
    val d = iso.take(10).split("-")
    if (d.size == 3) "${d[2]}/${d[1]}/${d[0]}" + (iso.drop(11).take(5).takeIf { it.length == 5 }?.let { " $it" } ?: "") else iso
}

/** v1.6.4 (mockup v105, item 7) -- uma janela só para a leitura do pivô (igual à plataforma). */
@Composable
private fun LeituraPivoDialog(
    pivo: PivoData,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (dataBr: String, status: String, sentido: String, angulo: String, lamina: String, pressao: String, horas: String, chuva: String) -> Unit,
) {
    var dataBr by remember { mutableStateOf(todayBr()) }
    var status by remember { mutableStateOf(pivo.status ?: "STOPPED") }
    var sentido by remember { mutableStateOf(pivo.sentido ?: SENTIDO_OPTIONS[0].first) }
    var angulo by remember { mutableStateOf(pivo.anguloAtual?.toInt()?.toString().orEmpty()) }
    var pressao by remember { mutableStateOf(pivo.pressaoPsi?.toInt()?.toString().orEmpty()) }
    var lamina by remember { mutableStateOf("") }
    var horas by remember { mutableStateOf("") }
    var chuva by remember { mutableStateOf("0") }
    @Composable
    fun campo(v: String, set: (String) -> Unit, rotulo: String, mod: Modifier) =
        com.bragro.mobile.ui.theme.LinhaTextField(v, set, label = { Text(rotulo) }, singleLine = true, modifier = mod,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal))
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { com.bragro.mobile.ui.domain.TituloJanela("Lançar leitura", onFechar = onDismiss, dica = "A lâmina e a chuva entram no Balanço hídrico.") { com.bragro.mobile.ui.domain.SalvarIcone(loading = busy, onClick = { onSubmit(dataBr, status, sentido, angulo, lamina, pressao, horas, chuva) }) } },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // v285 (mockup v359b item 8) -- um campo por linha; opções sem fundo
                // colorido (texto com traço verde na escolhida); a frase virou ⓘ.
                com.bragro.mobile.ui.theme.LinhaTextField(dataBr, { dataBr = it }, label = { Text("Data") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Situação", style = MaterialTheme.typography.labelMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                com.bragro.mobile.ui.domain.TracoOpcoes(STATUS_OPTIONS, status, { status = it })
                Text("Sentido", style = MaterialTheme.typography.labelMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                com.bragro.mobile.ui.domain.TracoOpcoes(SENTIDO_OPTIONS, sentido, { sentido = it })
                campo(angulo, { angulo = it }, "Posição (°)", Modifier.fillMaxWidth())
                campo(lamina, { lamina = it }, "Lâmina (mm)", Modifier.fillMaxWidth())
                campo(pressao, { pressao = it }, "Pressão (psi)", Modifier.fillMaxWidth())
                campo(horas, { horas = it }, "Horas ligado", Modifier.fillMaxWidth())
                campo(chuva, { chuva = it }, "Chuva no pluviômetro (mm)", Modifier.fillMaxWidth())
            }
        },
        confirmButton = {},
    )
}

package com.bragro.mobile.ui.domain

import androidx.compose.material.icons.outlined.DirectionsBoat
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.ViewList
import android.app.Application
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import com.bragro.mobile.ui.util.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.FlowRow
import com.bragro.mobile.ui.util.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.PlaylistRemove
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowDown
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowUp
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.DeviceThermostat
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Warning
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import com.bragro.mobile.ui.theme.Button
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.OutlinedButton
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TextButton
import com.bragro.mobile.ui.theme.TopoBarra as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.NetworkStatus
import com.bragro.mobile.data.model.AuditEntry
import com.bragro.mobile.data.model.DomainConfig
import com.bragro.mobile.data.model.WeatherResponse
import com.bragro.mobile.data.repo.AuditInfoRepository
import com.bragro.mobile.data.repo.ConfigRepository
import com.bragro.mobile.data.repo.ModuleActionsRepository
import com.bragro.mobile.data.repo.RecordRepository
import com.bragro.mobile.data.repo.WeatherRepository
import com.bragro.mobile.ui.print.HtmlPrinter
import com.bragro.mobile.ui.theme.BrGreen
import com.bragro.mobile.ui.theme.BrYellow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.booleanOrNull

class DomainListViewModel(app: Application) : AndroidViewModel(app) {
    private val configRepository = ConfigRepository(app)
    private val recordRepository = RecordRepository(app)
    private val weatherRepository = WeatherRepository()
    private val auditInfoRepository = AuditInfoRepository(app)
    // "Emitir NFS-e" (varredura de auditoria, pedido do usuário "implemente
    // tudo") -- só usado quando domainId == "nfse" (ver botão por linha mais
    // abaixo). Reaproveita o mesmo endpoint genérico de module-actions já
    // usado por Recalcular Vencimentos/Área e Eficiência de Frota.
    private val moduleActionsRepository = ModuleActionsRepository(app)

    var config = mutableStateOf<DomainConfig?>(null)
        private set
    var records = mutableStateOf<List<Map<String, String?>>>(emptyList())
        private set
    var refreshing = mutableStateOf(false)
        private set
    // Fase 3: o ViewModel ja tinha "refreshing", mas nada na tela mostrava
    // isso nem deixava o usuario puxar pra atualizar manualmente -- so
    // atualizava sozinho ao abrir a tela. "offline" segue o mesmo padrao
    // ja usado em Dashboard/DRE/Analises (true quando o ultimo refresh
    // falhou, pra avisar que a lista pode estar desatualizada).
    var offline = mutableStateOf(false)
        private set
    // Bloco de KPIs do Clima (pedido do usuário, réplica de
    // src/app/(app)/clima/clima-card.tsx: previsão completa de 6 dias, não
    // só o "agora" resumido que já existe no mini card do Início) -- só
    // busca quando o domínio aberto é "clima", mesma rota pública
    // /api/mobile/weather do WeatherRepository do Início.
    var weather = mutableStateOf<WeatherResponse?>(null)
        private set

    // Alerta de janela de pulverização -- pedido do usuário (gap analysis).
    // Reaproveita moduleActionsRepository (action "spray-alert" ->
    // getAlertaPulverizacaoAction() no servidor, mesma coordenada
    // resolveFarmCoords do site) -- JsonObject bruto, parseado direto no
    // Composable do card (SprayAlertCard) igual ao padrão de "clima-hoje"
    // em DomainFormScreen.kt.
    var sprayAlert = mutableStateOf<kotlinx.serialization.json.JsonObject?>(null)
    // v81 -- graus-dia e chuva desde o plantio (módulo Clima).
    var grausDia = mutableStateOf<kotlinx.serialization.json.JsonObject?>(null)
        private set

    // "Editado por" + data/hora dentro do card (pedido do usuário, ver
    // AuditInfoRepository.kt) -- mapa recordId -> última edição, buscado
    // em UM lote sempre que a lista de registros muda (não um request por
    // card). Sem cache no Room de propósito, mesmo critério do bloco
    // Gráficos: só importa com a tela aberta e online.
    var auditInfo = mutableStateOf<Map<String, AuditEntry>>(emptyMap())
        private set

    // Filtro "Pendentes de revisão" (espelho do site): ids importados por
    // CSV/NF-e/extrato ainda não abertos por um usuário.
    var pendingReviewIds = mutableStateOf<Set<String>>(emptySet())
        private set

    fun loadAuditInfo(domainId: String, recordIds: List<String>) {
        viewModelScope.launch {
            val info = auditInfoRepository.fetch(domainId, recordIds)
            auditInfo.value = info
            // Task #124 (deteccao de conflito de sync) -- alem de exibir
            // "Editado por" (ja fazia isso), agora tambem grava esse mesmo
            // "createdAt" (timestamp ISO de RecordLastEdit.updatedAt no
            // servidor) como RecordEntity.expectedVersion de cada
            // lancamento -- e o que RecordRepository.updateRecord() manda
            // de volta em SyncRequest.expectedVersion quando o usuario
            // editar esse registro, pro backend detectar se outro
            // aparelho editou antes dele (409 CONFLICT).
            info.forEach { (recordId, entry) ->
                recordRepository.updateExpectedVersion(domainId, recordId, entry.createdAt)
            }
        }
    }

    // Listas suspensas + fazendas pra conferência de cadastro (Pendentes, v11).
    var lookupsConferencia = mutableStateOf<Map<String, List<com.bragro.mobile.data.local.LookupEntity>>>(emptyMap())
    var fazendasConferencia = mutableStateOf<List<com.bragro.mobile.data.local.FarmEntity>>(emptyList())
    // v97 -- "CULTURA|SAFRA" com romaneio (checagem "sem romaneio" do Financeiro).
    var romaneiosConferencia = mutableStateOf<Set<String>?>(null)

    fun load(domainId: String) {
        viewModelScope.launch {
            config.value = configRepository.domainConfig(domainId)
            config.value?.let { cfg ->
                val cats = cfg.columns.flatMap { c -> listOfNotNull(c.lookupCategory) + c.lookupCategoryByValue?.values.orEmpty() }.toSet()
                lookupsConferencia.value = cats.associateWith { configRepository.lookupsByCategory(it) }
                fazendasConferencia.value = configRepository.farms()
            }
            if (domainId == "financeiro") {
                // Só confere "sem romaneio" se o app já tem os romaneios guardados.
                val roms = kotlinx.coroutines.withTimeoutOrNull(2_000) { recordRepository.observeRecords("romaneios").first() }.orEmpty()
                romaneiosConferencia.value = roms
                    .mapNotNull { r -> val c = r["cultura"]; val sf = r["safra"]; if (c.isNullOrBlank() || sf.isNullOrBlank()) null else "${normalizarTexto(c)}|${normalizarTexto(sf)}" }
                    .toSet()
                    .takeIf { it.isNotEmpty() }
            }
            recordRepository.observeRecords(domainId).collectLatest { records.value = it }
        }
        viewModelScope.launch {
            recordRepository.observePendingReviewIds(domainId).collectLatest { pendingReviewIds.value = it }
        }
        if (domainId == "clima") {
            viewModelScope.launch {
                // v89 -- mesma coordenada do clima do Início (fazenda
                // selecionada), lida do último Início salvo.
                val h = kotlinx.coroutines.withTimeoutOrNull(2_000) {
                    com.bragro.mobile.data.repo.HomeRepository(getApplication()).observeCached().first()
                }
                weather.value = weatherRepository.fetch(h?.climaLat, h?.climaLon)
            }
            viewModelScope.launch { sprayAlert.value = moduleActionsRepository.run("spray-alert") }
            viewModelScope.launch { grausDia.value = moduleActionsRepository.run("graus-dia") }
        }
        refresh(domainId)
    }

    /** Aplica as sugestões da conferência (troca o texto pelo valor exato da
     * lista) regravando o registro inteiro, igual a uma edição comum. */
    fun aplicarCorrecoes(domainId: String, correcoes: List<Triple<String, String, String>>) {
        val cfg = config.value ?: return
        viewModelScope.launch {
            for ((id, grupo) in correcoes.groupBy { it.first }) {
                val atual = records.value.firstOrNull { it["id"] == id } ?: continue
                val campos = cfg.columns.filter { !it.computed }.associate { c ->
                    val raw = atual[c.key].orEmpty()
                    c.key to (if (c.type == "date") isoDateOnly(raw) else raw)
                }.toMutableMap()
                grupo.forEach { (_, campo, valor) -> campos[campo] = valor }
                recordRepository.updateRecord(domainId, id, campos)
            }
        }
    }

    fun refresh(domainId: String) {
        refreshing.value = true
        viewModelScope.launch {
            val ok = recordRepository.refreshFromServer(domainId)
            offline.value = !ok
            refreshing.value = false
        }
    }

    // Ícone Excluir por registro -- pedido do usuário. `records` já é
    // observado via Flow (observeRecords, em load()), então a lista na tela
    // atualiza sozinha depois que o Room reflete a exclusão local -- não
    // precisa recarregar nada manualmente aqui.
    fun deleteRecord(domainId: String, recordId: String) {
        viewModelScope.launch { recordRepository.deleteRecord(domainId, recordId) }
    }

    // "Emitir NFS-e" -- réplica mobile de onEmitirNfse() em data-table.tsx
    // (site). "nfseBusyId" é o id sendo emitido agora (só ele fica
    // desabilitado -- mesmo critério de "emitirNfseIdBusy" no site: não
    // trava a lista inteira por causa de UMA nota em emissão).
    // "nfseResult" guarda a mensagem de retorno (sucesso ou erro) pra
    // mostrar num diálogo simples; refresh() só é chamado quando deu certo,
    // pra não sobrescrever um registro que o usuário ainda não viu o erro.
    var nfseBusyId = mutableStateOf<String?>(null)
        private set
    var nfseResult = mutableStateOf<Pair<String, Boolean>?>(null)
        private set

    fun emitirNfse(id: String) {
        nfseBusyId.value = id
        viewModelScope.launch {
            val (ok, mensagem) = moduleActionsRepository.emitirNfse(id)
            nfseBusyId.value = null
            nfseResult.value = mensagem to ok
            if (ok) refresh("nfse")
        }
    }

    fun clearNfseResult() {
        nfseResult.value = null
    }
}

/** Uma unica tela de lista serve TODOS os 16 modulos -- guiada pelo
 * DomainConfig (mesma ideia do motor generico do site, ver
 * components/domain/data-table.tsx). */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun DomainListScreen(
    domainId: String,
    onBack: () -> Unit,
    onNewRecord: () -> Unit,
    onEditRecord: (String) -> Unit,
    // Antes era um item separado no dropdown "Módulos" (Romaneio Rápido) --
    // pedido do usuário ("coloque romaneio rápido como um botão dentro de
    // romaneio, unifique"): agora é um 2º FAB só no módulo Romaneios, mesmo
    // padrão do "Abastecimento rápido" da Frota logo abaixo. Nulo em
    // qualquer outro domínio.
    onOpenRomaneioQuick: (() -> Unit)? = null,
    onOpenPassaporte: (() -> Unit)? = null, // v583 -- Passaporte da carga (Romaneios)
    // Mesmo padrão acima, pro "Diagnóstico por Foto" de Pragas (Task #601,
    // paridade com quick-praga-foto-button.tsx do site) -- 2º FAB só no
    // módulo Pragas. Nulo em qualquer outro domínio.
    onOpenPragaFoto: (() -> Unit)? = null,
    // Mesmo padrão acima, pra "Gerar QR Codes" de Frota (Task #602, paridade
    // com frota-qr-codes-button.tsx do site) -- 3º FAB só no módulo Frota.
    // Nulo em qualquer outro domínio.
    onOpenFrotaQr: (() -> Unit)? = null,
    // Mesmo padrão acima, pro "QR Code de Rastreabilidade" de Colheita
    // (Task #773, paridade com RastreabilidadeQrButton do site) -- FAB só
    // no módulo Colheita. Nulo em qualquer outro domínio.
    onOpenColheitaQr: (() -> Unit)? = null,
    onOpenReconciliacaoEstoque: (() -> Unit)? = null,
    // Cobranças/NFS-e unificados (ver BottomNavBar.kt/BRAgroNavHost.kt):
    // quando não-nulo, mostra um alternador no topo da lista pra trocar de
    // domínio sem passar pelo menu -- pedido do usuário ("no módulo
    // cobranças e nfse unifique e me um só módulo"). Continuam sendo 2
    // domínios/telas distintas no servidor; só a navegação fica unificada.
    linkedDomains: List<Pair<String, String>>? = null,
    onSwitchDomain: ((String) -> Unit)? = null,
    // v442 -- permissões do usuário (submódulos que pode ver).
    allowedModules: Set<String> = emptySet(),
    viewModel: DomainListViewModel = viewModel(),
) {
    LaunchedEffect(domainId) { viewModel.load(domainId) }
    // v442 (mockup v442b aprovado) -- submódulo: mesma tabela, só os campos dele.
    val subsDoModulo = remember(domainId, allowedModules) { Submodulos.permitidos(domainId, allowedModules) }
    val subAtual = Submodulos.atual[domainId]?.let { id -> subsDoModulo.firstOrNull { it.id == id } } ?: subsDoModulo.firstOrNull()
    val configBase by viewModel.config
    val recordsTodos by viewModel.records
    val config = remember(configBase, subAtual) { configBase?.let { Submodulos.aplicar(it, subAtual) } }
    val records = remember(recordsTodos, subAtual) { subAtual?.filtro?.let { f -> recordsTodos.filter(f) } ?: recordsTodos }
    var escolhendoSub by remember { mutableStateOf(false) }
    val escolhaSub = subAtual?.escolher
    // v471 (mockup v503) -- no RH, "＋ Novo colaborador" volta para Colaboradores e abre o cadastro completo.
    // v487 (mockup aprovado, item 4) -- vale para todas as escolhas (bem, romaneio, saída...): volta ao
    // primeiro submódulo e abre o cadastro.
    val novoNaEscolha: (() -> Unit)? = if (escolhaSub != null && subsDoModulo.isNotEmpty()) ({
        escolhendoSub = false
        subsDoModulo.firstOrNull()?.let { Submodulos.atual[domainId] = it.id }
        onNewRecord()
    }) else null
    // v591 -- a mesma ação do ＋ de cima e do botão "Lançar" da barra.
    val lancarNovo: () -> Unit = {
        val sub = subAtual
        when {
            sub?.escolher != null -> escolhendoSub = true
            sub?.preset != null -> {
                val hoje = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                val dataKey = configBase?.columns?.firstOrNull { it.type == "date" }?.key
                CopiaParaNovo.guardar(domainId, sub.preset + (if (dataKey != null) mapOf(dataKey to hoje) else emptyMap()))
                onNewRecord()
            }
            else -> onNewRecord()
        }
    }
    if (escolhendoSub && escolhaSub != null) EscolherRegistroSub(escolhaSub, records, onFechar = { escolhendoSub = false }, onNovo = novoNaEscolha) { id ->
        escolhendoSub = false
        onEditRecord(id)
    }
    val refreshing by viewModel.refreshing
    val offline by viewModel.offline
    val weather by viewModel.weather
    val sprayAlert by viewModel.sprayAlert
    val grausDia by viewModel.grausDia
    val auditInfo by viewModel.auditInfo
    val pendingReviewIds by viewModel.pendingReviewIds
    var pendingOnly by remember(domainId) { mutableStateOf(false) }
    val nfseBusyId by viewModel.nfseBusyId
    val nfseResult by viewModel.nfseResult
    val context = LocalContext.current

    // "Editado por" (ver comentário no ViewModel) -- busca em lote sempre
    // que a lista de ids muda (nova sincronização, filtro não afeta pois
    // usa "records" cru, não "filteredRecords"). LaunchedEffect só refaz a
    // chamada quando a lista de ids muda de verdade (List tem equals
    // estrutural), então não fica martelando a rede a cada recomposição.
    val recordIds = remember(records) { records.mapNotNull { it["id"] } }
    LaunchedEffect(domainId, recordIds) { viewModel.loadAuditInfo(domainId, recordIds) }
    // Abastecimento rápido (Frota): FAB extra que abre um Dialog com só o
    // essencial preenchido -- espelho de quick-abastecimento-button.tsx.
    var showQuickAbastecimento by remember { mutableStateOf(false) }
    // v452 (mockup v453 aprovado, item 4) -- Custo por talhão (Safra).
    var showCustoTalhao by remember { mutableStateOf(false) }
    var certificadoNfse by remember { mutableStateOf(false) }
    if (certificadoNfse) com.bragro.mobile.ui.nfe.CertificadoJanela(onFechar = { certificadoNfse = false })
    // Card "Acesso automático via prestadora de serviço" (bomba/balança):
    // outro FAB extra, mesmo padrão -- pedido do usuário ("coloque o botão
    // bomba/balança acima do botão +"), ver ModuleProviderIntegrationCard.kt.
    var showIntegracaoDialog by remember { mutableStateOf(false) }

    // Período genérico (espelho de genericPeriodoRange em data-table.tsx):
    // janela de data pra trás sobre a 1ª coluna de data do domínio -- só
    // aparece quando o domínio tem alguma coluna "date" (Financeiro tem seu
    // próprio Período com regras de vencimento, ver FinanceiroScreen.kt).
    var periodo by remember(domainId) { mutableStateOf<PeriodoCategoria?>(null) }
    var intervalFrom by remember(domainId) { mutableStateOf("") }
    var intervalTo by remember(domainId) { mutableStateOf("") }
    val dateCol = config?.columns?.firstOrNull { it.type == "date" && !it.computed }
    // Filtros de coluna (Local/Categoria/Safra etc.) -- espelho de
    // filterableSelectCols em data-table.tsx, pedido do usuário ("consolide
    // todos os filtros de cada módulo num bloco Filtros só, com ícone").
    // Opções vêm dos próprios registros já carregados (não do catálogo de
    // Base de Dados inteiro) -- só mostra valor que realmente aparece na
    // lista, suficiente pra filtrar e evita outra chamada de rede aqui.
    val filterableSelectCols = config?.columns?.filter {
        it.type == "select" && !it.computed && (it.lookupCategory != null || !it.staticOptions.isNullOrEmpty())
    } ?: emptyList()
    val columnFilters = remember(domainId) { mutableStateMapOf<String, String>() }

    // Filtro "de passagem" vindo de outra tela (ex.: "Pedido rápido" em
    // Controle de Insumos) -- ver PendingDomainFilter.kt. Consumido (lido e
    // limpo) UMA vez ao montar esta tela pra este domainId -- réplica do
    // que o site faz de verdade em "/m/pedidos?item=X" (abre a lista já
    // filtrada, não um formulário pré-preenchido).
    LaunchedEffect(domainId) {
        PendingDomainFilter.consume(domainId)?.let { (key, value) -> columnFilters[key] = value }
    }

    // Filtro global de fazenda (ver FarmSelection.kt, equivalente ao
    // FarmSelector do cabecalho do site) -- quando ha uma fazenda escolhida
    // e este dominio e "farm-linked", pre-preenche o filtro de
    // Local/Fazenda deste modulo com ela, reaproveitando o MESMO
    // columnFilters usado pelos filtros manuais logo acima. O usuario ainda
    // pode trocar o filtro so nesta tela pelo dropdown de Filtros normal;
    // ao voltar e reabrir o modulo (ou trocar a selecao global), volta a
    // refletir a fazenda escolhida no cabecalho.
    LaunchedEffect(Unit) { FarmSelection.load(context) }
    val globalFarmField = remember(domainId) { FarmSelection.farmFieldFor(domainId) }
    val globalFarmSelected = FarmSelection.selected.value
    LaunchedEffect(domainId, globalFarmField, globalFarmSelected) {
        if (globalFarmField != null) {
            if (globalFarmSelected != null) columnFilters[globalFarmField] = globalFarmSelected else columnFilters.remove(globalFarmField)
        }
    }

    // Filtros globais de Safra/Cultura (ver GlobalFieldSelection.kt) --
    // mesmo mecanismo do filtro global de fazenda acima, só que aqui a
    // coluna filtrada tem sempre a mesma key ("safra"/"cultura"), então em
    // vez de outra lista de domínios hardcoded, só verifica se o próprio
    // módulo tem essa coluna -- pedido do usuário ("crie mais dois ícones
    // globais safra e cultura").
    LaunchedEffect(Unit) { SafraSelection.load(context); CulturaSelection.load(context) }
    val hasSafraField = remember(domainId, config) { config?.columns?.any { it.key == "safra" && !it.computed } == true }
    val hasCulturaField = remember(domainId, config) { config?.columns?.any { it.key == "cultura" && !it.computed } == true }
    val globalSafraSelected = SafraSelection.selected.value
    val globalCulturaSelected = CulturaSelection.selected.value
    LaunchedEffect(domainId, hasSafraField, globalSafraSelected) {
        if (hasSafraField) {
            if (globalSafraSelected != null) columnFilters["safra"] = globalSafraSelected else columnFilters.remove("safra")
        }
    }
    LaunchedEffect(domainId, hasCulturaField, globalCulturaSelected) {
        if (hasCulturaField) {
            if (globalCulturaSelected != null) columnFilters["cultura"] = globalCulturaSelected else columnFilters.remove("cultura")
        }
    }

    // Recolher/expandir todos os REGISTROS de uma vez -- pedido do usuário
    // ("a setinha só mexe nos cards de registro, sem abrir/fechar Filtros,
    // Gráficos, Calculadoras"; "os cards não ocultam" -- antes esse estado só
    // trocava entre resumo/completo, nunca escondia a lista de fato).
    // `allExpanded = false` esconde a lista inteira de registros (tela
    // limpa); `true` mostra todos de novo, cada card começando no resumo.
    // Começa fechado -- pedido do usuário ("ao clicar no módulo a tela
    // deverá estar vazia").
    var allExpanded by remember(domainId) { mutableStateOf(true) } // v470 (mockup v499, item 2) -- Registros já vem aberto
    // Alterna vista Coluna (cards, padrão) / Tabela (grade real, colunas
    // fixas, rolagem horizontal) -- pedido do usuário (achado de auditoria:
    // "insira tambem o icone e rótulo tabela intercalando com coluna, no
    // mesmo modelo de expandir e recolher no mesmo botao"): um único botão
    // alterna ícone+rótulo igual ao Expandir/Recolher, em vez de dois
    // botões separados. Ver [RecordTableView] (RecordTable.kt).
    var tableView by remember(domainId) { mutableStateOf(false) }
    // Rolagem horizontal compartilhada entre cabeçalho e todas as linhas da
    // tabela -- pedido do usuário ("mesma medida entre eles"): um único
    // ScrollState lido por todo mundo mantém colunas alinhadas ao arrastar.
    val tableHScroll = remember(domainId) { androidx.compose.foundation.ScrollState(0) }
    val cardOverrides = remember(domainId) { mutableStateMapOf<String, Boolean>() }
    // Confirmação antes de excluir um registro (ícone Excluir, pedido do
    // usuário) -- guarda o id do registro aguardando confirmação; null =
    // nenhum diálogo aberto.
    var recordPendingDelete by remember(domainId) { mutableStateOf<String?>(null) }
    var osPendingDelete by remember(domainId) { mutableStateOf<OsDaOperacao?>(null) }
    var lancPedidoPendingDelete by remember(domainId) { mutableStateOf<LancPedido?>(null) }
    // v56 -- cobrança cujo Pix (QR + copia e cola) está aberto.
    var pixCobrancaId by remember(domainId) { mutableStateOf<String?>(null) }
    // v1.6.0 (mockup v101, item 13) -- botão Pix na barra Ações (chave Pix).
    var pixConfigAberto by remember(domainId) { mutableStateOf(false) }
    // v1.6.1 (mockup v102, item 4) -- prioridade das cotações (preço x prazo).
    var prioridadeRecarga by remember(domainId) { mutableStateOf(0) }
    var prioridadeAberta by remember(domainId) { mutableStateOf(false) }
    // "Ver" ganhou ação própria, separada da setinha de expandir -- pedido
    // do usuário ("a setinha será individual pra cada bloco... setinha
    // acima do ícone ver, depois editar e por último excluir"): guarda o id
    // do registro aberto no diálogo de leitura; null = nenhum diálogo.
    var recordBeingViewed by remember(domainId) { mutableStateOf<String?>(null) }
    // Bloco "Filtros" -- colapsável só pela própria setinha (ModuleIconButton
    // "filtros"), independente da seta de recolher/expandir registros
    // acima (que não deve abrir/fechar Filtros, Gráficos ou Calculadoras).
    var filtrosOverride by remember(domainId) { mutableStateOf(false) }
    val filtrosExpanded = filtrosOverride

    // Estado de quais blocos "compatíveis com ícone" (Gráficos,
    // Calculadoras, Clima, Estoque por Fazenda, Recalcular Área) estão
    // abertos -- pedido do usuário ("reduza os blocos que são compatíveis a
    // ícones"). Tudo começa fechado; tocar o ícone na fileira revela o
    // bloco correspondente.
    val expandedBlocks = remember(domainId) { mutableStateMapOf<String, Boolean>() }
    // Painel de monitoramento (espelho da plataforma): indicador tocado fica
    // destacado e aplica o filtro dele na lista; Gráficos abrem numa janela.
    var kpiAtivo by remember(domainId) { mutableStateOf<String?>(null) }
    var conferenciaAberta by remember(domainId) { mutableStateOf(false) }
    var kpiFiltroAtivo by remember(domainId) { mutableStateOf<Map<String, String>>(emptyMap()) }
    val gruposAbertos = remember(domainId) { mutableStateMapOf<String, Boolean>() }
    // v1.6.1 (mockup v102, item 2) -- blocos mostrando só os pendentes.
    val gruposSoPend = remember(domainId) { mutableStateMapOf<String, Boolean>() }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val lancTail = remember { intArrayOf(0) }
    // Título FIXO com o nome do setor/módulo -- pedido do usuário ("agora
    // que os ícones estão tendo rótulos, pode deixar fixo o nome do setor
    // ao invés de alterar para parecer o nome do ícone no título"): antes
    // o título trocava pro nome do bloco aberto (ex.: "Gráficos"), mas
    // agora que cada ícone já mostra seu próprio rótulo embaixo, não
    // precisa mais repetir esse nome no título -- reverte pro nome do
    // módulo sempre.

    // Botão "Colunas" (espelho do site) -- null = ainda não customizado pelo
    // usuário, mostra todas as colunas não ocultas (comportamento de sempre).
    var customVisibleKeys by remember(domainId) { mutableStateOf<Set<String>?>(null) }
    val allNonHiddenKeys = config?.columns?.filter { !it.hideInTable }?.map { it.key }?.toSet().orEmpty()
    val visibleKeys = customVisibleKeys ?: allNonHiddenKeys
    // Só conta pendentes que ainda existem na lista carregada (mesmo critério
    // do site, que cruza com registros vivos).
    val pendingVisibleCount = remember(records, pendingReviewIds) { records.count { it["id"] in pendingReviewIds } }
    // v21 -- "Registros": lista suspensa com os tipos de registro do
    // módulo (campo Operação/Tipo/Status), montada a partir dos próprios
    // registros -- tipo novo entra sozinho.
    val tipoKey = remember(config) { listOf("operacao", "tipo", "tipoMovimento", "tipoLancamento", "status").firstOrNull { k -> config?.columns?.any { it.key == k } == true } }
    var tipoLanc by remember(domainId) { mutableStateOf<String?>(null) }
    var lancMenu by remember { mutableStateOf(false) }
    // v1.6.21 (mockup v126b) -- ordem pela data do módulo, CRESCENTE por
    // padrão; a setinha ao lado de "DATA" troca para decrescente.
    var dataDesc by com.bragro.mobile.ui.domain.rememberOrdem(domainId) // v582 -- guardada por módulo
    val filteredRecords = remember(records, periodo, intervalFrom, intervalTo, dateCol, columnFilters.toMap(), pendingOnly, pendingReviewIds, tipoLanc, tipoKey, dataDesc) {
        var result = records
        if (pendingOnly) result = result.filter { it["id"] in pendingReviewIds }
        if (tipoKey != null && tipoLanc != null) result = result.filter { it[tipoKey] == tipoLanc }
        if (dateCol != null) {
            if (periodo != null) {
                val (from, to) = genericPeriodoRange(periodo!!)
                result = filterByDateInterval(result, dateCol.key, from, to)
            }
            if (intervalFrom.isNotBlank() || intervalTo.isNotBlank()) {
                result = filterByDateInterval(result, dateCol.key, intervalFrom, intervalTo)
            }
        }
        columnFilters.forEach { (key, value) ->
            if (value.isNotBlank()) result = result.filter { it[key] == value }
        }
        // v582 -- RH por nome e Planejamento por cultura/fazenda (A-Z); os demais pela data do módulo.
        val kData = if (domainId == "rh" || domainId == "planejamentosafra") null else dateCol?.key
        if (kData == null) {
            val chaves = if (domainId == "rh") listOf("colaborador") else if (domainId == "planejamentosafra") listOf("cultura", "local", "safra")
                else listOfNotNull(config?.columns?.firstOrNull { !it.computed && !it.hideInTable }?.key)
            val cmpNome = compareBy<Map<String, String?>> { reg -> chaves.joinToString("|") { reg[it].orEmpty().trim().lowercase() } }
            result = if (dataDesc) result.sortedWith(cmpNome.reversed()) else result.sortedWith(cmpNome)
        }
        if (kData != null) {
            val cmp = compareBy<Map<String, String?>>({ it[kData].orEmpty().take(10) }, { it["criadoEm"].orEmpty() })
            result = if (dataDesc) result.sortedWith(cmp.reversed()) else result.sortedWith(cmp)
        }
        result
    }

    val lancamentosBtn: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center) {
            // v470 -- na lista da barra, não fecha ao tocar (o menu de tipos abre ao lado).
            androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.domain.LocalFecharLista provides {}) {
            LabeledIconButton(
                icon = com.bragro.mobile.ui.domain.IconesVazados.ViewList,
                label = "Registros", // v471 (mockup v501) -- o tipo escolhido fica marcado no menu
                active = allExpanded,
                onClick = { if (allExpanded) { allExpanded = false; cardOverrides.clear() } else lancMenu = true },
            )
            }
            com.bragro.mobile.ui.theme.MenuSuspenso(expanded = lancMenu, onDismissRequest = { lancMenu = false }) {
                fun ultima(lista: List<Map<String, String?>>): String {
                    val k = dateCol?.key ?: return ""
                    val d = lista.mapNotNull { it[k]?.take(10) }.maxOrNull() ?: return ""
                    val p = d.split("-"); return if (p.size == 3) " · último ${p[2]}/${p[1]}" else ""
                }
                DropdownMenuItem(
                    text = { Text("Todos (${records.size}${ultima(records)})", fontWeight = if (tipoLanc == null) FontWeight.Bold else null) },
                    onClick = { tipoLanc = null; lancMenu = false; allExpanded = true; cardOverrides.clear() },
                )
                if (tipoKey != null) {
                    records.groupBy { it[tipoKey]?.trim().orEmpty() }.filterKeys { it.isNotBlank() }.toSortedMap().forEach { (t, lista) ->
                        DropdownMenuItem(
                            text = { Text("$t (${lista.size}${ultima(lista)})", fontWeight = if (tipoLanc == t) FontWeight.Bold else null) },
                            onClick = { tipoLanc = t; lancMenu = false; allExpanded = true; cardOverrides.clear() },
                        )
                    }
                }
            }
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
                // Título desce uma linha (mesmo ajuste do Financeiro) e
                // alterna: sem nenhum ícone/bloco aberto mostra o nome do
                // módulo; com um bloco aberto mostra SÓ o nome dele, sem
                // repetir o nome do módulo junto -- pedido do usuário.
                // Setinha de recolher/expandir removida do título -- pedido
                // do usuário ("retire essa seta de recolher ao lado do
                // título"); ela mora só na fileira de ícones abaixo agora.
                title = { androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                    // v21 -- ícone verde do módulo ao lado do título.
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
                        // v274 (mockup v329) -- sem ícone ao lado do título.

                    Column {
                        // maxLines/ellipsis defensivo -- pedido do usuário
                        // ("adapte ao tamanho da fonte sem cortes e dentro
                        // do limite da tela"): nomes de bloco dinâmicos
                        // longos (ex.: "Transferências entre Fazendas") sem
                        // isso podiam quebrar linha e cortar embaixo, já
                        // que a AppBar tem altura fixa.
                        // v1.6.4 (mockup v105, item 9) -- uma linha só: a fonte diminui até caber.
                        // v580 (mockup aprovado, telas 9, 14, 18, 20 e 21 a 28) -- o NOME do módulo fica no título e os
                        // dois botões descem para a tela; "Módulo · Tipo" vira título + subtítulo.
                        com.bragro.mobile.ui.domain.TituloDuplo(
                            if (subsDoModulo.size == 2) (configBase?.label ?: domainId).replace(Regex("\\s*\\(.*\\)$"), "") else config?.label ?: domainId,
                            maxSp = 20f,
                        )
                    }
                
                    }
                } },
                // A seta de voltar ganha o mesmo espaçador do título -- pedido
                // do usuário ("a seta [voltar] tinha que ficar na mesma altura
                // do título"): sem isso ela fica mais alta, na altura ORIGINAL
                // da AppBar, enquanto o título desceu uma linha.
                // Nuvem/Imprimir promovidos pro canto superior direito, sem
                // rótulo, na mesma linha do título -- pedido do usuário
                // ("coloque em todos os módulos os ícones imprimir e nuvem
                // do lado direito canto superior na mesma linha do título do
                // topo... retire o bloco e os rótulos dos dois"). Saem de
                // TODOS os blocos/fileiras abaixo (Registros/Distribuição/
                // Nuvem-Imprimir-Cobranças e a fileira única dos demais
                // módulos) -- essa é agora a ÚNICA cópia dos dois em todo o
                // módulo genérico. Além do filtro global de fazenda, que já
                // morava aqui.
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    // v274 (mockup v329) -- regra geral: os atalhos do módulo e o
                    // ícone do módulo com "+" (novo lançamento) na linha do título.
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            @Composable
                            fun atalhoArea() = com.bragro.mobile.ui.domain.AtalhoTopo(Icons.Outlined.Autorenew, "Recalcular área", ativo = expandedBlocks["recalcular-area"] == true, girando = com.bragro.mobile.ui.domain.AcaoEmAndamento.ativo.value) { expandedBlocks["recalcular-area"] = expandedBlocks["recalcular-area"] != true; scope.launch { listState.animateScrollToItem(0) } }
                        @Composable
                        fun atalhoCalcular() = com.bragro.mobile.ui.domain.AtalhoTopo(Icons.Outlined.Calculate, "Calcular", ativo = expandedBlocks["calculators"] == true) { expandedBlocks["calculators"] = expandedBlocks["calculators"] != true; scope.launch { listState.animateScrollToItem(0) } }
                        @Composable
                        fun atalho(img: androidx.compose.ui.graphics.vector.ImageVector, nome: String, acao: () -> Unit) {
                                IconButton(onClick = acao, modifier = Modifier.size(40.dp)) {
                                    IconeNegrito(img, contentDescription = nome, tint = MaterialTheme.colorScheme.onSurface, size = 22.dp) // v284 topo em negrito
                                }
                            }
                            when (domainId) {
                                "frota" -> {
                            atalhoArea() // v580
                                    // v460 (mockup v469 aprovado) -- só os ícones da opção escolhida:
                                    // Ordens de Serviço = ⚡; Uso e Revisões = abastecimento e QR das máquinas.
                                    val subFrota = subAtual?.id
                                    if (subFrota == "uso") {
                                        atalho(Icons.Outlined.LocalGasStation, "Abastecimento rápido") { showQuickAbastecimento = true }
                                        if (onOpenFrotaQr != null) atalho(com.bragro.mobile.ui.domain.IconesVazados.QrCode, "Gerar QR Codes das máquinas", onOpenFrotaQr)
                                    } else {
                                        atalho(com.bragro.mobile.ui.domain.IconesVazados.OfflineBolt, "Acesso automático (bomba de combustível)") { showIntegracaoDialog = true }
                                    }
                                }
                                // v580 -- Área e Calcular saíram da lista Operações e subiram para cá.
                        "safra" -> { atalhoArea(); atalhoCalcular(); atalho(Icons.Outlined.Landscape, "Custo por talhão") { showCustoTalhao = true } }
                                // v488 (mockup aprovado, item 6) -- certificado digital do NFS-e no topo.
                                "nfse" -> {
                                    atalho(Icons.Outlined.QrCode2, "Pix") { pixConfigAberto = true } // v582 (item 16) -- subiu da lista Operações
                                    atalho(Icons.Outlined.VerifiedUser, "Certificado digital") { certificadoNfse = true }
                                }
                                "cobrancas" -> atalho(Icons.Outlined.QrCode2, "Pix") { pixConfigAberto = true }
                                // v486 (mockup aprovado, item 1) -- Prioridade (peso da melhor proposta) vale para
                                // todas as cotações: ícone ao lado do título, fora do novo registro.
                                "cotacoesfornecedores" -> PrioridadeCotacaoAtalho(prioridadeRecarga) { prioridadeAberta = true } // v580 -- com o peso do preço
                                "romaneios" -> {
                                    if (onOpenPassaporte != null && subAtual?.id?.contains("frete") != true) atalho(androidx.compose.material.icons.Icons.Outlined.DirectionsBoat, "Passaporte da carga", onOpenPassaporte)
                                    if (onOpenRomaneioQuick != null) {
                                        // v470 (mockup v499, item 5) -- só os ícones da opção escolhida (em Fretes não há balança).
                                        if (subAtual?.id?.contains("frete") != true) atalho(Icons.Outlined.MonitorWeight, "Romaneio rápido (balança)", onOpenRomaneioQuick)
                                        atalho(com.bragro.mobile.ui.domain.IconesVazados.OfflineBolt, "Acesso automático (balança)") { showIntegracaoDialog = true }
                                    }
                                    // v492 (plataforma v528, pendência 1) -- % recalcular descontos, antes do ＋.
                                    RecalcularDescontosApp(onFeito = { viewModel.refresh(domainId) })
                                }
                                "pragas" -> if (onOpenPragaFoto != null) {
                                    // v286 (mockup v362b) -- inseto com a estrela de 4 pontas elevada (IA).
                                    com.bragro.mobile.ui.domain.BotaoTopo(onClick = onOpenPragaFoto) { // v468 -- estrela inteira, sem recorte
                                        Box {
                                            IconeNegrito(com.bragro.mobile.ui.domain.IconesVazados.BugReport, contentDescription = "Diagnóstico por foto (IA)", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
                                            EstrelaIA(Modifier.align(Alignment.TopEnd).offset(x = 7.dp, y = (-7).dp))
                                        }
                                    }
                                }
                                // v491 (plataforma v536) -- prestadora (balança/RFID) só em Rebanho e Peso e Confino.
                                "pecuaria" -> if ((Submodulos.atual["pecuaria"] ?: "rebanho") in setOf("rebanho", "pesagens")) atalho(com.bragro.mobile.ui.domain.IconesVazados.OfflineBolt, "Acesso automático (balança/RFID Bluetooth)") { showIntegracaoDialog = true }
                                // v473 (mockup aprovado) -- RH: 👁 pede a senha para mostrar os dados sensíveis.
                                // v491 (plataforma v539) -- o cadeado do RH saiu da barra: fica só dentro do registro.
                                "rh" -> {}
                                "colheita" -> { atalhoCalcular(); if (onOpenColheitaQr != null) atalho(com.bragro.mobile.ui.domain.IconesVazados.QrCode, "QR Code de Rastreabilidade", onOpenColheitaQr) }
                        // v580 -- Ajustar Físico x Fiscal saiu da lista Operações.
                        "estoque" -> onOpenReconciliacaoEstoque?.let { abrir -> atalho(com.bragro.mobile.ui.domain.IconeAjustarFisicoFiscal, "Ajustar Físico x Fiscal", abrir) }
                                // v468 (mockup v497, item 6) -- Estoque sem ⚡ e sem Físico x Fiscal no topo
                                // (o ⚡ é dos Silos; o Físico x Fiscal foi para a lista de Operações).
                                else -> {}
                            }
                            // v444 (mockup v444b aprovado) -- ícone do submódulo com ＋: lançamento novo (já com a
                            // operação na Pecuária) ou, onde o lançamento já existe, escolher o registro.
                            // v471 (mockup v503) -- onde o lançamento já existe (escolher o registro), lápis verde
                            // em vez do ＋; com um registro só, abre direto o formulário dele.
                            if (subAtual?.escolher != null) com.bragro.mobile.ui.domain.BotaoTopo(onClick = {
                                val unico = records.singleOrNull()?.get("id")
                                if (unico != null) onEditRecord(unico) else escolhendoSub = true
                            }, descricao = "Novo lançamento") {
                                // v478 (mockup 7) -- ícone do submódulo com o "+" elevado (igual a Colaboradores):
                                // escolhe o colaborador e preenche os dados dele nesta aba.
                                com.bragro.mobile.ui.domain.NovoModuloIconeConteudo(domainId, subAtual?.icone)
                            } else
                            com.bragro.mobile.ui.domain.NovoModuloIcone(domainId, icone = subAtual?.icone, onClick = lancarNovo)
                        }
                    }
                    Column {
                        /* v275 (mockup v331) -- sem casinha na página inicial do módulo */
                    }
                } },
            )
        },
        // v274 (mockup v329) -- sem botão flutuante: o novo lançamento e os
        // atalhos do módulo ficam na linha do título, à direita.
    ) { padding ->
        val cfg = config
        if (cfg == null) {
            Column(modifier = Modifier.fillMaxSize().padding(padding), verticalArrangement = Arrangement.Center) {
                Text("Carregando...", modifier = Modifier.padding(24.dp))
            }
            return@Scaffold
        }
        // Conferência de cadastro (Pendentes, v11): registros com campo
        // vazio, fora da lista, grafia diferente ou números que não batem.
        val lookupsConf by viewModel.lookupsConferencia
        val fazConf by viewModel.fazendasConferencia
        val romConf by viewModel.romaneiosConferencia
        // Só a fazenda escolhida no topo (v14) -- painel e conferência.
        val recordsFaz = remember(records, globalFarmField, globalFarmSelected) { FarmSelection.filtrar(records, globalFarmField) }
        // v99 -- Estoque: 1º lançamento de cada item (saldo inicial repetido).
        val primeiroDoItem = remember(records, domainId) {
            if (domainId != "estoque") null
            // v1.6.3 (mockup v104) -- 1º lançamento do item QUE TEM saldo inicial.
            else records.filter { !it["item"].isNullOrBlank() && it["id"] != null && (it["inicial"]?.replace(",", ".")?.toDoubleOrNull() ?: 0.0) != 0.0 }
                .sortedWith(compareBy({ it["data"].orEmpty().take(10) }, { it["criadoEm"].orEmpty() }))
                .groupBy { normalizarTexto(it["item"]!!) }
                .mapValues { it.value.first()["id"]!! }
        }
        val problemasConf = remember(recordsFaz, lookupsConf, fazConf, romConf, primeiroDoItem, cfg) {
            recordsFaz.mapNotNull { r -> val p = conferirRegistro(cfg, r, lookupsConf, fazConf, romConf, primeiroDoItem); val id = r["id"]; if (p.isEmpty() || id == null) null else id to p }.toMap()
        }
        // Divisor tracejado entre registros do MESMO Nº Pedido+Item, só em
        // Pedidos -- espelho de pedidoItemBoundary (data-table.tsx). Os
        // registros já chegam ordenados por criadoEmMillis DESC (mesmo
        // critério do site: noPedido/item/criadoEm), então checar o
        // (noPedido,item) do próximo registro na lista já visível basta.
        val isPedidos = domainId == "pedidos"
        // Agrupar registros de Financeiro vindos de NF-e (origem == "nfe")
        // com o mesmo origemId num único bloco -- espelho de
        // financeiroGroupKeyCol/financeiroGroups em data-table.tsx (site,
        // linhas 1359-1375/2378-2440). DIFERENTE do agrupamento de Safra que
        // foi desfeito (ver comentário acima, "if (allExpanded)"): aqui é só
        // pra Financeiro + origem nfe, nunca mexe em Safra. Registros sem
        // origem nfe ou com origemId único (não repetido) continuam soltos,
        // um card cada, como hoje.
        val financeiroGroups: Map<String, List<Int>> = remember(filteredRecords, domainId) {
            if (domainId != "financeiro") {
                emptyMap()
            } else {
                val byOrigemId = mutableMapOf<String, MutableList<Int>>()
                filteredRecords.forEachIndexed { idx, r ->
                    val origemId = r["origemId"]
                    if (r["origem"] == "nfe" && !origemId.isNullOrBlank()) {
                        byOrigemId.getOrPut(origemId) { mutableListOf() }.add(idx)
                    }
                }
                byOrigemId.filterValues { it.size > 1 }
            }
        }
        // Índices que já foram cobertos pelo card do grupo (todos menos o
        // primeiro de cada grupo) -- pulados no loop principal, mesma lógica
        // de "hidden indexes" do site (financeiroGroupIndexes).
        val financeiroHiddenIndexes: Set<Int> = remember(financeiroGroups) {
            financeiroGroups.values.flatMap { it.drop(1) }.toSet()
        }
        // Índice inicial de cada grupo -> lista completa de índices do grupo.
        val financeiroGroupByStartIndex: Map<Int, List<Int>> = remember(financeiroGroups) {
            financeiroGroups.values.associateBy { it.first() }
        }
        // v580 -- um lançamento (solto = bloco; dentro do grupo = bloco interno).
        val registro: @Composable (Map<String, String?>, Boolean) -> Unit = { record, interno ->
            val recordId = record["id"]
            CartaoRegistro(
                domainId = domainId,
                record = record,
                colunas = cfg.columns.filter { !it.hideInTable && visibleKeys.contains(it.key) && !record[it.key].isNullOrBlank() },
                interno = interno,
                aberto = false,
                onAbrir = { recordBeingViewed = recordId }, // v590 -- toque abre a janela do registro
                editado = auditInfo[recordId]?.let { formatAuditEntry(it) },
            ) {
                if (domainId == "nfse" && record["status"] != "EMITIDA" && recordId != null) {
                    IconButton(onClick = { viewModel.emitirNfse(recordId) }, enabled = nfseBusyId == null, modifier = Modifier.size(30.dp)) {
                        if (nfseBusyId == recordId) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        else IconeNegrito(Icons.Outlined.Send, contentDescription = "Emitir NFS-e", tint = MaterialTheme.colorScheme.primary, size = 17.dp)
                    }
                }
                // v66 (mockup v61, item 11) -- Pix da cobrança.
                if (domainId == "cobrancas" && recordId != null) {
                    IconButton(onClick = { pixCobrancaId = recordId }, modifier = Modifier.size(30.dp)) {
                        IconeNegrito(androidx.compose.material.icons.Icons.Outlined.QrCode2, contentDescription = "Pix da cobrança", tint = MaterialTheme.colorScheme.onSurface, size = 17.dp)
                    }
                }
            }
        }
        // v585 -- a calculadora entra no topo da lista: ao abrir, a tela volta para ela.
        val calcAberta = expandedBlocks["calculators"] == true
        LaunchedEffect(calcAberta) { if (calcAberta) listState.animateScrollToItem(0) }
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(18.dp, padding.calculateTopPadding() + 16.dp, 18.dp, 80.dp) /* v469 -- margens padrão; v486 -- mais espaço do título até a barra de categorias */,
            // Sem isso os blocos (Gráficos, Calculadoras, Recalcular Área,
            // Período, cards de registro) ficavam grudados um no outro --
            // pedido do usuário ("em todos módulos gráficos vem primeiro
            // coloque um espaço entre os blocos").
            verticalArrangement = Arrangement.spacedBy(16.dp) /* v580 -- 16 dp entre todos os blocos */,
        ) {
            // Alternador Cobranças/NFS-e -- fica ACIMA até de Gráficos de
            // propósito (é navegação de tela, não conteúdo do módulo). Virou
            // ícone (em vez de botão com texto) dentro de um bloco com borda
            // fina -- pedido do usuário ("transforme os botões [...] em
            // ícones sem mexer na estrutura dos blocos, coloque uma borda
            // fina em volta do bloco"). Toque no ícone já alterna o título
            // pro nome do outro módulo, então dispensa o rótulo escrito.
            // v442 (mockup v442b aprovado) -- submódulos do módulo, com traço no escolhido.
            // v580 (mockup aprovado) -- pares (Pecuária | Pastagem, Cobranças | NFS-e, Estoque | Embalagens...) abaixo do título.
            if (linkedDomains != null && onSwitchDomain != null) item(key = "par-modulos") {
                com.bragro.mobile.ui.domain.OpcoesPadrao(
                    linkedDomains.map { (id, rot) -> com.bragro.mobile.ui.domain.OpcaoPadrao(id, rot, com.bragro.mobile.ui.home.domainIcon(id)) },
                    domainId,
                    onSelect = { if (it != domainId) onSwitchDomain(it) },
                )
            } else if (subsDoModulo.size == 2 && subAtual != null) item(key = "par-submodulos") {
                com.bragro.mobile.ui.domain.OpcoesPadrao(subsDoModulo.map { com.bragro.mobile.ui.domain.OpcaoPadrao(it.id, it.label, it.icone) }, subAtual.id, onSelect = { Submodulos.atual[domainId] = it })
            }
            if (subsDoModulo.size > 2 && subAtual != null) { // v488 (mockup aprovado, item 1) -- mais de 2: abaixo do título
                item(key = "submodulos") {
                    SubmodulosAbas(subsDoModulo, subAtual.id) { Submodulos.atual[domainId] = it }
                }
            }
            if (false && linkedDomains != null && onSwitchDomain != null) { // v280 -- foi para o título
                item(key = "linked-domain-switch") {
                    // Ganhou o título "Faturamento" acima do alternador
                    // NFSe/Cobranças (mesmo padrão de bloco com título dos
                    // outros módulos) e um bloco individual de Nuvem do lado,
                    // na mesma linha -- pedido do usuário ("coloque o nome da
                    // categoria de faturamento... e na mesma linha coloque o
                    // ícone nuvem em um bloco individual").
                    // Nuvem/Imprimir saíram daqui -- promovidos pro canto
                    // superior direito da TopAppBar (ver actions do Scaffold
                    // acima), sem rótulo, junto com os demais módulos --
                    // pedido do usuário ("coloque os ícones nuvem e imprimir
                    // no canto superior direito... retire o bloco e os
                    // rótulos dos dois"). Faturamento volta a ocupar a linha
                    // inteira sozinho.
                    // Título "Faturamento" FORA do bloco/Card -- pedido do
                    // usuário ("em cobrança deixe a palavra faturamento fora
                    // do bloco"): mesmo estilo que ModuleCategoryBlock usava
                    // pro título (titleSmall, negrito), só que desenhado
                    // manualmente aqui em vez de vir de dentro do Card. Os
                    // dois (título + Card) precisam estar dentro de um
                    // Column -- sem isso, dois composables "soltos" dentro de
                    // um item() de LazyColumn se sobrepõem em vez de
                    // empilhar.
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Faturamento",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                        )
                        // Bloco externo -- pedido do usuário ("coloque um
                        // bloco externo na categoria faturamento no módulo
                        // cobranças"), mesmo tratamento (Card com fundo verde
                        // translúcido) já aplicado em Gestão Financeira
                        // (FinanceiroScreen.kt) -- só ESTE bloco
                        // (Faturamento), não ModuleCategoryBlock como um todo
                        // (que os demais ~14 módulos também usam, sem Card
                        // externo por pedido anterior).
                        // Fundo verde ESCURO sólido (era translúcido, texto
                        // escuro em cima de fundo claro) + fonte branca --
                        // pedido do usuário ("troque a cor do bloco cobranças
                        // e nfe, coloque o fundo verde escuro e a fonte
                        // branca").
                        // v40 -- fundo neutro nos dois modos: a opção escolhida
                        // é que fica verde (ícone e rótulo), como já acontecia
                        // no modo escuro. Antes o verde cheio no modo claro
                        // apagava a diferença entre as duas.
                        // v215 (mockup aprovado) -- fundo verde e fonte branca; a opção
                        // escolhida fica branca cheia, a outra branca suave.
                        // v272 (site v314) -- Cobranças | NFS-e como traço verde, sem fundo.
                        com.bragro.mobile.ui.domain.TracoOpcoes(
                            opcoes = linkedDomains,
                            selecionado = domainId,
                            onSelect = { if (it != domainId) onSwitchDomain(it) },
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                        )
                    }
                }
            }
            // Blocos "compatíveis com ícone" (Gráficos, Calculadoras, Clima,
            // Estoque por Fazenda, Recalcular Área, Filtros, Período) agora
            // moram numa fileira só de ícones logo abaixo do título do
            // módulo, em vez de cada um ocupar uma linha inteira só pro
            // próprio cabeçalho -- pedido do usuário ("reduza os blocos que
            // são compatíveis a ícones, distribua numa linha só abaixo do
            // título"). Tocar um ícone revela o conteúdo do bloco
            // correspondente logo abaixo desta fileira (Gráficos continua
            // sendo o primeiro conteúdo a aparecer, mesma regra de sempre);
            // toque longo mostra o nome do ícone.
            val showCalc = domainId == "safra" || domainId == "colheita" || domainId == "financeiro"
            val showClima = domainId == "clima"
            val showEstoqueFazenda = domainId == "estoque"
            val showRecalcularArea = domainId == "safra" || domainId == "frota"
            // Sempre true agora -- pedido do usuário ("force todos os
            // ícones aparecerem"): antes o ícone Filtros sumia inteiro nos
            // módulos sem nenhuma coluna filtrável (filterableSelectCols
            // vazio); agora aparece sempre (o painel só fica sem opções pra
            // marcar nesse caso, mas o ícone continua visível/consistente
            // entre módulos).
            val showFiltros = true
            val activeFilterCountGeneric = columnFilters.values.count { it.isNotBlank() }
            // Layout em blocos (Dados/Registros/Operações/Arquivos/
            // Distribuição), igual ao Financeiro -- pedido do usuário
            // ("aplique esse padrão nos módulos: romaneios, pragas,
            // receituarios, pedidos, contratos, caixa interno, inventário,
            // rh, controle interno"). Os outros módulos continuam com a
            // fileira única de ícones (sem blocos), inalterada.
            val useCategorizedBlocks = domainId in CATEGORIZED_BLOCK_DOMAINS
            // Safra/Clima/Planejamento Safra/Colheita/Frota: mesmo esqueleto
            // de blocos do padrão genérico acima, mas cada um com seu
            // próprio conjunto de ícones por bloco -- personalização
            // confirmada por imagem pra cada módulo (ver PER_MODULE_BLOCK_DOMAINS
            // abaixo).
            val useCustomBlocks = domainId in PER_MODULE_BLOCK_DOMAINS
            // Painel de monitoramento -- mesmo cálculo da plataforma
            // (module-panel.ts) com os registros já carregados; tocar num
            // indicador filtra a lista e rola até os registros.
            val painelBase = calcularPainelModulo(domainId, cfg.label, cfg.columns, recordsFaz, pendentesConferencia = problemasConf.size)
                ?.let { p -> if (globalFarmField != null && globalFarmSelected != null) p.copy(subtitulo = "⌂ ${FarmSelection.rotuloCurto()} · ${p.subtitulo}") else p }
            // v473 (mockup aprovado) -- Pecuária: bloco Pastos e currais no topo.
            if (domainId == "pecuaria") item(key = "pastos") { com.bragro.mobile.ui.domain.PastosCurraisBloco() }
            if (painelBase != null && !MONITORAMENTO_DESLIGADO) {
                item(key = "painel") {
                    val extra = barraFiltroAtivo(records, kpiFiltroAtivo)
                    val painel = if (extra != null) painelBase.copy(barras = (listOf(extra) + painelBase.barras).take(2)) else painelBase
                    PainelMonitoramento(
                        painel = painel,
                        kpiAtivo = kpiAtivo,
                        onKpi = onKpi@{ k ->
                            if (k.destino == "Conferir cadastro") { conferenciaAberta = !conferenciaAberta; return@onKpi }
                            // Desfaz o filtro do indicador anterior, sem mexer
                            // na fazenda/safra escolhidas no topo do app.
                            kpiFiltroAtivo.forEach { (key, v) ->
                                val global = (key == "safra" && globalSafraSelected == v) || (key == globalFarmField && globalFarmSelected == v)
                                if (!global) columnFilters.remove(key)
                            }
                            if (kpiAtivo == k.label) {
                                kpiAtivo = null
                                kpiFiltroAtivo = emptyMap()
                            } else {
                                kpiAtivo = k.label
                                kpiFiltroAtivo = k.filtro
                                k.filtro.forEach { (key, value) -> if (cfg.columns.any { it.key == key }) columnFilters[key] = value }
                                allExpanded = true
                                scope.launch {
                                    kotlinx.coroutines.delay(150)
                                    val alvo = listState.layoutInfo.totalItemsCount - lancTail[0] - 1
                                    if (alvo >= 0) listState.animateScrollToItem(alvo)
                                }
                            }
                        },
                    )
                }
            }
            if (conferenciaAberta) item(key = "conferencia") {
                ConferenciaCard(
                    records = recordsFaz,
                    problemas = problemasConf,
                    onAplicar = { lista -> viewModel.aplicarCorrecoes(domainId, lista) },
                    onAbrir = { id -> onEditRecord(id) },
                    onFechar = { conferenciaAberta = false },
                )
            }
            item(key = "module-icon-row") { BlocoComFaixa("Ações") { Column(modifier = Modifier.fillMaxWidth()) {
                // Revisar: linha própria na aba Operações, filtra os registros
                // importados ainda não conferidos (abrir um registro o confirma).
                val revisarFooter: (@Composable () -> Unit)? = {
                    LabeledIconButton(
                        icon = Icons.Outlined.FactCheck,
                        // v486 (mockup aprovado, item 3) -- sem o destaque verde: a fonte fica na cor normal
                        // e o nome vira "Revisando" enquanto o filtro dos não conferidos está ligado.
                        label = if (pendingOnly) "Revisando" else "Revisar",
                        active = false,
                        badgeCount = pendingVisibleCount,
                        onClick = { pendingOnly = !pendingOnly },
                    )
                }
                if (useCategorizedBlocks) {
                    val dadosBlock = ModuleBlockSpec("Dados", vertical = false, badgeCount = if (showFiltros) activeFilterCountGeneric else 0) {
                        ModuleIconButton(
                            ModuleIconItem("charts", com.bragro.mobile.ui.domain.IconeGraficos, "Gráficos", active = expandedBlocks["charts"] == true),
                        ) { expandedBlocks["charts"] = expandedBlocks["charts"] != true }
                        if (showFiltros) {
                            ModuleIconButton(
                                ModuleIconItem("filtros", com.bragro.mobile.ui.domain.IconesVazados.FilterAlt, "Filtros", active = filtrosExpanded, badgeCount = activeFilterCountGeneric),
                            ) { filtrosOverride = !filtrosExpanded }
                        }
                        ColumnsPickerButton(
                            allColumns = cfg.columns.filter { !it.hideInTable },
                            visibleKeys = visibleKeys,
                            onChange = { customVisibleKeys = it },
                        )
                        if (true) { // sempre visível -- pedido do usuário ("force todos os ícones aparecerem")
                            lancamentosBtn()
                            // Tabela/Coluna -- mesmo botão único alternando
                            // ícone+rótulo do Expandir/Recolher acima (achado
                            // de auditoria, pedido do usuário).
                            LabeledIconButton(
                            // v273 -- volta o ícone único alternando Bloco/Tabela.
                            icon = if (tableView) Icons.Outlined.ViewAgenda else com.bragro.mobile.ui.domain.IconesVazados.TableChart,
                            label = if (tableView) "Bloco" else "Tabela",
                            onClick = { tableView = !tableView },
                        )
                        }
                    }
                    val operacoesBlock = ModuleBlockSpec("Operações", vertical = false, badgeCount = pendingVisibleCount, footer = revisarFooter) {
                        LabeledIconButton(
                            icon = Icons.Outlined.Refresh,
                            label = "Atualizar",
                            loading = refreshing,
                            onClick = { viewModel.refresh(domainId) },
                        )
                        if (dateCol != null) {
                            GenericPeriodoDropdown(
                                periodo = periodo,
                                intervalFrom = intervalFrom,
                                intervalTo = intervalTo,
                                dateLabel = dateCol.label,
                                onPeriodo = { periodo = it; if (it != null) { intervalFrom = ""; intervalTo = "" } },
                                onInterval = { from, to -> intervalFrom = from; intervalTo = to; if (from.isNotBlank() || to.isNotBlank()) periodo = null },
                            )
                        }
                        // v486 (mockup aprovado, item 1) -- Prioridade saiu daqui: virou ícone ao lado do título.
                        com.bragro.mobile.ui.domain.SincronizarButton()
                    }
                    // Ícones compactos (36dp, mesma referência do
                    // ModuleIconButton) -- pedido do usuário ("coloque os
                    // blocos da linha 2 todos na horizontal e com limite de
                    // altura"): 2 IconButton no tamanho padrão (48dp) não
                    // cabiam lado a lado na largura do bloco Arquivos e
                    // quebravam pra 2 linhas, esticando a fileira inteira.
                    val arquivosBlock = ModuleBlockSpec("Arquivos", vertical = false) {
                        // v215 -- Imprimir/PDF/Excel num só "Exportar" com lista.
                        com.bragro.mobile.ui.domain.ExportarMenu {
                        LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconesVazados.Print, label = "Imprimir", onClick = { if (config != null) HtmlPrinter.printList(context, config!!, filteredRecords, visibleKeys) })
                        if (true) { // sempre visível -- pedido do usuário ("force todos os ícones aparecerem")
                            LabeledIconButton(
                                icon = Icons.Outlined.GridOn,
                                label = "Excel",
                                onClick = {
                                    exportXlsx(context, cfg.label, cfg.columns.filter { !it.hideInTable && visibleKeys.contains(it.key) }, filteredRecords)
                                },
                            )
                            LabeledIconButton(
                                icon = com.bragro.mobile.ui.domain.IconesVazados.PictureAsPdf,
                                label = "PDF",
                                onClick = {
                                    HtmlPrinter.exportPdfDirect(context, cfg, filteredRecords, visibleKeys)
                                },
                            )
                        }
                        }
                    }
                    // Nuvem/Imprimir e os blocos únicos que só existiam pra
                    // eles (Registros/Distribuição) saíram daqui -- pedido do
                    // usuário. Dados/Operações/Arquivos viraram uma barra
                    // oval (pill) que alterna entre categorias, mostrando só
                    // os ícones da categoria selecionada -- pedido do
                    // usuário ("use esse padrão com essa barra oval
                    // alternando entre as categorias, mostre apenas os
                    // ícones de cada categoria").
                    ModuleCategoryTabs(listOf(dadosBlock, operacoesBlock, arquivosBlock), modifier = Modifier.fillMaxWidth(), onLancar = lancarNovo)
                } else if (useCustomBlocks) {
                    // Dados: igual pros 5 módulos -- gráfico, filtro, coluna,
                    // expandir/recolher (mesmo bloco Dados do padrão genérico).
                    val dadosBlock = ModuleBlockSpec("Dados", vertical = false, badgeCount = if (showFiltros) activeFilterCountGeneric else 0) {
                        ModuleIconButton(
                            ModuleIconItem("charts", com.bragro.mobile.ui.domain.IconeGraficos, "Gráficos", active = expandedBlocks["charts"] == true),
                        ) { expandedBlocks["charts"] = expandedBlocks["charts"] != true }
                        if (showFiltros) {
                            ModuleIconButton(
                                ModuleIconItem("filtros", com.bragro.mobile.ui.domain.IconesVazados.FilterAlt, "Filtros", active = filtrosExpanded, badgeCount = activeFilterCountGeneric),
                            ) { filtrosOverride = !filtrosExpanded }
                        }
                        ColumnsPickerButton(
                            allColumns = cfg.columns.filter { !it.hideInTable },
                            visibleKeys = visibleKeys,
                            onChange = { customVisibleKeys = it },
                        )
                        if (true) { // sempre visível -- pedido do usuário ("force todos os ícones aparecerem")
                            lancamentosBtn()
                            // Tabela/Coluna -- mesmo botão único alternando
                            // ícone+rótulo do Expandir/Recolher acima (achado
                            // de auditoria, pedido do usuário).
                            LabeledIconButton(
                            // v273 -- volta o ícone único alternando Bloco/Tabela.
                            icon = if (tableView) Icons.Outlined.ViewAgenda else com.bragro.mobile.ui.domain.IconesVazados.TableChart,
                            label = if (tableView) "Bloco" else "Tabela",
                            onClick = { tableView = !tableView },
                        )
                        }
                        // Transferências entra dentro de Dados (5º ícone) em
                        // vez de bloco individual -- pedido do usuário ("no
                        // módulo estoque em dados transfira o ícone
                        // transferência e expanda o bloco de 4 para 5
                        // ícones, e deixe nuvem na mesma linha").
                        if (domainId == "estoque") {
                            ModuleIconButton(
                                ModuleIconItem("estoque-fazenda", Icons.Outlined.CompareArrows, "Giro", active = expandedBlocks["estoque-fazenda"] == true),
                            ) { expandedBlocks["estoque-fazenda"] = expandedBlocks["estoque-fazenda"] != true }
                        }
                        // Previsão do tempo entra dentro de Dados também --
                        // era um bloco individual próprio (climaBlock),
                        // removido junto com os demais blocos de ícone único
                        // (pedido do usuário: "retire os blocos únicos dos
                        // blocos individuais").
                        if (domainId == "clima") {
                            ModuleIconButton(
                                ModuleIconItem("clima-weather", Icons.Outlined.WbSunny, "Previsão", active = expandedBlocks["clima-weather"] == true),
                            ) { expandedBlocks["clima-weather"] = expandedBlocks["clima-weather"] != true }
                            // Alerta de janela de pulverização -- pedido do
                            // usuário (gap analysis). Mesmo padrão de bloco
                            // colapsável do "Previsão" acima.
                            ModuleIconButton(
                                ModuleIconItem("clima-spray", Icons.Outlined.Air, "Pulverizar", active = expandedBlocks["clima-spray"] == true),
                            ) { expandedBlocks["clima-spray"] = expandedBlocks["clima-spray"] != true }
                            ModuleIconButton(
                                ModuleIconItem("clima-gdd", androidx.compose.material.icons.Icons.Outlined.DeviceThermostat, "Graus", active = expandedBlocks["clima-gdd"] == true),
                            ) { expandedBlocks["clima-gdd"] = expandedBlocks["clima-gdd"] != true }
                        }
                        // Bomba de combustível saiu daqui e virou um FAB
                        // próprio (acima do botão +) -- pedido do usuário
                        // ("coloque o botão bomba acima do botão +... exclua
                        // os botoes bomba e balança [do bloco Dados]"), ver
                        // Column de FloatingActionButton mais abaixo.
                    }
                    // Operações: varia por módulo -- Safra (recalcular área +
                    // atualizar + período + calculadora), Clima/Planejamento
                    // Safra (só atualizar + período), Colheita (atualizar +
                    // período + calculadora), Frota (atualizar + período +
                    // recalcular área) -- personalização confirmada por
                    // imagem, módulo por módulo.
                    val operacoesBlock = ModuleBlockSpec("Operações", vertical = false, badgeCount = pendingVisibleCount, footer = revisarFooter) {
                        LabeledIconButton(
                            icon = Icons.Outlined.Refresh,
                            label = "Atualizar",
                            loading = refreshing,
                            onClick = { viewModel.refresh(domainId) },
                        )
                        if (dateCol != null) {
                            GenericPeriodoDropdown(
                                periodo = periodo,
                                intervalFrom = intervalFrom,
                                intervalTo = intervalTo,
                                dateLabel = dateCol.label,
                                onPeriodo = { periodo = it; if (it != null) { intervalFrom = ""; intervalTo = "" } },
                                onInterval = { from, to -> intervalFrom = from; intervalTo = to; if (from.isNotBlank() || to.isNotBlank()) periodo = null },
                            )
                        }
                        com.bragro.mobile.ui.domain.SincronizarButton()
                    }
                    // Mesmo ajuste de tamanho do bloco genérico acima --
                    // pedido do usuário ("coloque os blocos da linha 2
                    // todos na horizontal e com limite de altura").
                    val arquivosBlock = ModuleBlockSpec("Arquivos", vertical = false) {
                        // v215 -- Imprimir/PDF/Excel num só "Exportar" com lista.
                        com.bragro.mobile.ui.domain.ExportarMenu {
                        LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconesVazados.Print, label = "Imprimir", onClick = { if (config != null) HtmlPrinter.printList(context, config!!, filteredRecords, visibleKeys) })
                        if (true) { // sempre visível -- pedido do usuário ("force todos os ícones aparecerem")
                            LabeledIconButton(
                                icon = Icons.Outlined.GridOn,
                                label = "Excel",
                                onClick = {
                                    exportXlsx(context, cfg.label, cfg.columns.filter { !it.hideInTable && visibleKeys.contains(it.key) }, filteredRecords)
                                },
                            )
                            LabeledIconButton(
                                icon = com.bragro.mobile.ui.domain.IconesVazados.PictureAsPdf,
                                label = "PDF",
                                onClick = {
                                    HtmlPrinter.exportPdfDirect(context, cfg, filteredRecords, visibleKeys)
                                },
                            )
                        }
                        }
                    }
                    // Nuvem/Imprimir e todo o esqueleto de Row/weight
                    // específico por módulo (clima/estoque/safra/demais)
                    // saíram daqui -- pedido do usuário. Dados/Operações/
                    // Arquivos viraram a mesma barra oval alternando
                    // categorias usada no grupo de blocos genérico acima.
                    ModuleCategoryTabs(listOf(dadosBlock, operacoesBlock, arquivosBlock), modifier = Modifier.fillMaxWidth(), onLancar = lancarNovo)
                } else if (linkedDomains != null && (domainId == "cobrancas" || domainId == "nfse")) {
                    // Cobranças/NFS-e: linha 2 do módulo em blocos Dados/
                    // Operações/Arquivos (Faturamento+Nuvem+Imprimir já
                    // ficam na linha 1, ver item "linked-domain-switch"
                    // acima) -- pedido do usuário ("crie a categoria dados
                    // e coloque... gráfico, filtros, expandir e colunas...
                    // bloco operações... atualizar e período... bloco
                    // arquivos... csv e pdf").
                    val dadosBlockCobrancas = ModuleBlockSpec("Dados", vertical = false, badgeCount = if (showFiltros) activeFilterCountGeneric else 0) {
                        ModuleIconButton(
                            ModuleIconItem("charts", com.bragro.mobile.ui.domain.IconeGraficos, "Gráficos", active = expandedBlocks["charts"] == true),
                        ) { expandedBlocks["charts"] = expandedBlocks["charts"] != true }
                        if (showFiltros) {
                            ModuleIconButton(
                                ModuleIconItem("filtros", com.bragro.mobile.ui.domain.IconesVazados.FilterAlt, "Filtros", active = filtrosExpanded, badgeCount = activeFilterCountGeneric),
                            ) { filtrosOverride = !filtrosExpanded }
                        }
                        if (true) { // sempre visível -- pedido do usuário ("force todos os ícones aparecerem")
                            lancamentosBtn()
                            // Tabela/Coluna -- mesmo botão único alternando
                            // ícone+rótulo do Expandir/Recolher acima (achado
                            // de auditoria, pedido do usuário).
                            LabeledIconButton(
                            // v273 -- volta o ícone único alternando Bloco/Tabela.
                            icon = if (tableView) Icons.Outlined.ViewAgenda else com.bragro.mobile.ui.domain.IconesVazados.TableChart,
                            label = if (tableView) "Bloco" else "Tabela",
                            onClick = { tableView = !tableView },
                        )
                        }
                        ColumnsPickerButton(
                            allColumns = cfg.columns.filter { !it.hideInTable },
                            visibleKeys = visibleKeys,
                            onChange = { customVisibleKeys = it },
                        )
                    }
                    // vertical = false (era true) -- pedido do usuário
                    // reverteu ("os ícones estão mal distribuídos, estão na
                    // vertical, volte para a horizontal").
                    val operacoesBlockCobrancas = ModuleBlockSpec("Operações", vertical = false, badgeCount = pendingVisibleCount, footer = revisarFooter) {
                        LabeledIconButton(
                            icon = Icons.Outlined.Refresh,
                            label = "Atualizar",
                            loading = refreshing,
                            onClick = { viewModel.refresh(domainId) },
                        )
                        // v488 -- certificado do NFS-e foi para o topo (ver atalhos do título).
                        if (dateCol != null) {
                            GenericPeriodoDropdown(
                                periodo = periodo,
                                intervalFrom = intervalFrom,
                                intervalTo = intervalTo,
                                dateLabel = dateCol.label,
                                onPeriodo = { periodo = it; if (it != null) { intervalFrom = ""; intervalTo = "" } },
                                onInterval = { from, to -> intervalFrom = from; intervalTo = to; if (from.isNotBlank() || to.isNotBlank()) periodo = null },
                            )
                        }
                        com.bragro.mobile.ui.domain.SincronizarButton()
                    }
                    val arquivosBlockCobrancas = ModuleBlockSpec("Arquivos", vertical = false) {
                        // v215 -- Imprimir/PDF/Excel num só "Exportar" com lista.
                        com.bragro.mobile.ui.domain.ExportarMenu {
                        LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconesVazados.Print, label = "Imprimir", onClick = { if (config != null) HtmlPrinter.printList(context, config!!, filteredRecords, visibleKeys) })
                        if (true) { // sempre visível -- pedido do usuário ("force todos os ícones aparecerem")
                            LabeledIconButton(
                                icon = Icons.Outlined.GridOn,
                                label = "Excel",
                                onClick = { exportXlsx(context, cfg.label, cfg.columns.filter { !it.hideInTable && visibleKeys.contains(it.key) }, filteredRecords) },
                            )
                            LabeledIconButton(
                                icon = com.bragro.mobile.ui.domain.IconesVazados.PictureAsPdf,
                                label = "PDF",
                                onClick = { HtmlPrinter.exportPdfDirect(context, cfg, filteredRecords, visibleKeys) },
                            )
                        }
                        }
                    }
                    // Mesma barra oval alternando categorias -- pedido do
                    // usuário.
                    ModuleCategoryTabs(listOf(dadosBlockCobrancas, operacoesBlockCobrancas, arquivosBlockCobrancas), modifier = Modifier.fillMaxWidth(), onLancar = lancarNovo)
                    // Certificado digital da organização (mesmo do NF-e/Livro
                    // Caixa) -- Task #405, só na aba NFS-e.
                    // v438 (mockup aprovado) -- NFS-e: bloco do certificado saiu; virou ícone em Operações.
                } else {
                // EqualWidthBlockRow (ui/domain/ModuleIconRow.kt) -- mesmo
                // ajuste aplicado nos blocos Dados/Operações/Arquivos dos
                // outros módulos: largura igual, borda vertical entre
                // blocos, gerador de caracteres se o rótulo não couber.
                EqualWidthBlockRow(modifier = Modifier.fillMaxWidth()) {
                    ModuleIconButton(
                        ModuleIconItem("charts", com.bragro.mobile.ui.domain.IconeGraficos, "Gráficos", active = expandedBlocks["charts"] == true),
                    ) { expandedBlocks["charts"] = expandedBlocks["charts"] != true }
                    if (showCalc) {
                        ModuleIconButton(
                            ModuleIconItem("calculators", Icons.Outlined.Calculate, "Calcular", active = expandedBlocks["calculators"] == true),
                        ) { expandedBlocks["calculators"] = expandedBlocks["calculators"] != true }
                    }
                    if (showClima) {
                        ModuleIconButton(
                            ModuleIconItem("clima-weather", Icons.Outlined.WbSunny, "Previsão", active = expandedBlocks["clima-weather"] == true),
                        ) { expandedBlocks["clima-weather"] = expandedBlocks["clima-weather"] != true }
                        ModuleIconButton(
                            ModuleIconItem("clima-spray", Icons.Outlined.Air, "Pulverizar", active = expandedBlocks["clima-spray"] == true),
                        ) { expandedBlocks["clima-spray"] = expandedBlocks["clima-spray"] != true }
                        ModuleIconButton(
                            ModuleIconItem("clima-gdd", androidx.compose.material.icons.Icons.Outlined.DeviceThermostat, "Graus", active = expandedBlocks["clima-gdd"] == true),
                        ) { expandedBlocks["clima-gdd"] = expandedBlocks["clima-gdd"] != true }
                    }
                    if (showEstoqueFazenda) {
                        ModuleIconButton(
                            ModuleIconItem("estoque-fazenda", Icons.Outlined.CompareArrows, "Giro", active = expandedBlocks["estoque-fazenda"] == true),
                        ) { expandedBlocks["estoque-fazenda"] = expandedBlocks["estoque-fazenda"] != true }
                    }
                    if (showRecalcularArea) {
                        // Icone diferente do "Atualizar" da AppBar (Refresh)
                        // -- mesmo icone pra acoes diferentes na mesma tela
                        // confundia, pedido do usuario ("substitua icones
                        // que estejam iguais mas com funcoes diferentes").
                        ModuleIconButton(
                            ModuleIconItem("recalcular-area", Icons.Outlined.Autorenew, "Área"),
                        ) { expandedBlocks["recalcular-area"] = expandedBlocks["recalcular-area"] != true }
                    }
                    if (showFiltros) {
                        ModuleIconButton(
                            ModuleIconItem("filtros", com.bragro.mobile.ui.domain.IconesVazados.FilterAlt, "Filtros", active = filtrosExpanded, badgeCount = activeFilterCountGeneric),
                        ) { filtrosOverride = !filtrosExpanded }
                    }
                    if (domainId == "cobrancas") {
                        // v1.6.0 (mockup v101, item 13) -- Pix na barra Ações, igual à plataforma.
                    }
                    if (dateCol != null) {
                        GenericPeriodoDropdown(
                            periodo = periodo,
                            intervalFrom = intervalFrom,
                            intervalTo = intervalTo,
                            dateLabel = dateCol.label,
                            onPeriodo = { periodo = it; if (it != null) { intervalFrom = ""; intervalTo = "" } },
                            onInterval = { from, to -> intervalFrom = from; intervalTo = to; if (from.isNotBlank() || to.isNotBlank()) periodo = null },
                        )
                    }
                    // A partir daqui: ícones que antes moravam na AppBar
                    // (Atualizar/Recolher-Expandir/Colunas/Exportar) --
                    // pedido do usuário ("os ícones que estavam do lado do
                    // título, saltando uma linha, insira-os no bloco"; "os
                    // ícones que couberem no mesmo bloco unifique os
                    // blocos"). Mesmo comportamento de antes, só mudou de
                    // lugar.
                    LabeledIconButton(
                        icon = Icons.Outlined.Refresh,
                        label = "Atualizar",
                        loading = refreshing,
                        onClick = { viewModel.refresh(domainId) },
                    )
                    if (true) { // sempre visível -- pedido do usuário ("force todos os ícones aparecerem")
                        // Só mexe nos cards de registro -- não fecha Filtros
                        // nem os outros blocos (Gráficos/Calculadoras/etc.),
                        // pedido do usuário.
                        lancamentosBtn()
                    }
                    if (true) {
                        LabeledIconButton(
                            // v273 -- volta o ícone único alternando Bloco/Tabela.
                            icon = if (tableView) Icons.Outlined.ViewAgenda else com.bragro.mobile.ui.domain.IconesVazados.TableChart,
                            label = if (tableView) "Bloco" else "Tabela",
                            onClick = { tableView = !tableView },
                        )
                    }
                    ColumnsPickerButton(
                        allColumns = cfg.columns.filter { !it.hideInTable },
                        visibleKeys = visibleKeys,
                        onChange = { customVisibleKeys = it },
                    )
                    if (true) {
                        com.bragro.mobile.ui.domain.ExportarMenu { // sempre visível -- pedido do usuário ("force todos os ícones aparecerem")
                        // Ícones separados (mesmo padrão do Financeiro) em vez
                        // de um menu único -- pedido do usuário ("implemente
                        // nos módulos que não tiverem... csv, pdf, imprimir,
                        // compartilhar, nuvem").
                        LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconesVazados.Print, label = "Imprimir", onClick = { if (config != null) HtmlPrinter.printList(context, config!!, filteredRecords, visibleKeys) })
                        LabeledIconButton(
                            icon = Icons.Outlined.GridOn,
                            label = "Excel",
                            onClick = { exportXlsx(context, cfg.label, cfg.columns.filter { !it.hideInTable && visibleKeys.contains(it.key) }, filteredRecords) },
                        )
                        LabeledIconButton(
                            icon = com.bragro.mobile.ui.domain.IconesVazados.PictureAsPdf,
                            label = "PDF",
                            onClick = { HtmlPrinter.exportPdfDirect(context, cfg, filteredRecords, visibleKeys) },
                        )
                        com.bragro.mobile.ui.domain.SincronizarButton()
                        // Ícone Compartilhar (txt) removido -- pedido do
                        // usuário ("exclua o ícone de compartilhar em txt...
                        // em todos os outros [módulos]").
                        }
                    }
                    // Nuvem e Imprimir saíram daqui -- agora só na TopAppBar
                    // (ver actions do Scaffold acima), pedido do usuário.
                }
                }
            } } }
            // Gráficos: abrem numa janela (igual à plataforma), em vez de
            // empurrar a lista pra baixo.
            if (showCalc && expandedBlocks["calculators"] == true) {
                item(key = "calculators") { CalculatorsCard(domainId, showHeader = false, onFechar = { expandedBlocks["calculators"] = false }) }
            }
            if (showClima && expandedBlocks["clima-weather"] == true) {
                item(key = "clima-weather") { ClimaForecastCard(weather, showHeader = false) }
            }
            if (showClima && expandedBlocks["clima-spray"] == true) {
                item(key = "clima-spray") { SprayAlertCard(sprayAlert, showHeader = false) }
            }
            if (showClima && expandedBlocks["clima-gdd"] == true) {
                item(key = "clima-gdd") { GrausDiaCard(grausDia) }
            }
            if (showEstoqueFazenda && expandedBlocks["estoque-fazenda"] == true) {
                item(key = "estoque-fazenda") { TransferenciasFazendaCard(showHeader = false) }
            }
            if (showRecalcularArea && expandedBlocks["recalcular-area"] == true) {
                item(key = "recalcular-area") { RecalcularAreaButton(domainId, showHeader = false) }
            }
            // Card "Acesso automático via prestadora de serviço" pra bomba
            // de combustível (Frota) e balança (Romaneios) -- saiu daqui
            // (ícone dentro do bloco Dados) e virou um diálogo aberto por um
            // FAB próprio, acima do botão + (ver showIntegracaoDialog mais
            // abaixo e o floatingActionButton do Scaffold) -- pedido do
            // usuário.
            // Bloco "Filtros" -- conteúdo (só os dropdowns de coluna) some
            // se abre pelo ícone da fileira acima, sem cabeçalho próprio
            // (o ícone já cumpre esse papel agora).
            if (showFiltros && filtrosExpanded) {
                item(key = "filtros") {
                    // v279 (mockup v338 item 12) -- menos margem por fora e por dentro.
                    // v281 (mockup v343) -- largura da lista "Colunas", encostado à direita.
                    // v478 (mockup 13) -- bloco único na largura toda, com título "Filtros", quantos estão
                    // ativos; tocar no título recolhe (sem setinha); campos em bloco preenchido, um embaixo do outro.
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Row(Modifier.fillMaxWidth().clickable { filtrosOverride = false }.padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(com.bragro.mobile.ui.domain.IconesVazados.FilterAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Filtros", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                val ativos = columnFilters.values.count { it.isNotBlank() }
                                if (ativos > 0) Text(if (ativos == 1) "1 ativo" else "$ativos ativos", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            // 3 colunas por linha -- pedido do usuário
                            // ("os filtros coloquem em tres colunas dentro
                            // do mesmo bloco"); quebra pra linha de baixo
                            // se sobrar filtro.
                            // v263 (mockup v262 aprovado) -- um filtro por linha,
                            // lista suspensa na vertical (padrão das bordas).
                            filterableSelectCols.forEach { col ->
                                val options = remember(records, col.key) {
                                    records.mapNotNull { it[col.key] }.filter { it.isNotBlank() }.distinct().sorted()
                                }
                                ColumnFilterRow(
                                    col = col,
                                    options = options,
                                    selected = columnFilters[col.key] ?: "",
                                    onSelect = { columnFilters[col.key] = it },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }
            if (offline) {
                item(key = "offline-banner") {
                    Text(
                        NetworkStatus.failureMessage(context),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }
            lancTail[0] = when {
                filteredRecords.isEmpty() -> 1
                !allExpanded -> 0
                tableView && cfg.columns.any { !it.hideInTable && visibleKeys.contains(it.key) } -> filteredRecords.size + 1
                else -> filteredRecords.size
            }
            if (filteredRecords.isEmpty()) {
                // v273 (mockup v328) -- sem o aviso "Nenhum lançamento"; só o período vazio avisa.
                if (records.isNotEmpty()) item(key = "empty") {
                    // v1.6.59 (site v286) -- tela vazia com um convite só: "+" e uma frase.
                    val vazio = records.isEmpty()
                    Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (vazio) Icon(Icons.Outlined.AddCircleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        Text(if (vazio) "Nenhum lançamento ainda" else "Nenhum registro neste período", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
                        if (vazio) Text("Toque no + para lançar o primeiro.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else if (allExpanded) {
                // Agrupamento visual de Safra (Safra+Cultura+Local+Operação
                // no mesmo bloco) foi implementado e DESFEITO a pedido do
                // usuário na mesma sessão -- volta a ser uma lista plana,
                // cada registro seu próprio card, igual aos demais módulos.
                // Vista Tabela -- pedido do usuário (achado de auditoria:
                // "insira tambem o icone e rótulo tabela intercalando com
                // coluna"): colunas FIXAS (mesmas pra toda linha, não varia
                // por registro como o resumo do card) pra cabeçalho e linhas
                // ficarem sempre alinhados -- mesmo critério de
                // ColumnsPickerButton/exportXlsx (visibleKeys).
                val tableColumns = cfg.columns.filter { !it.hideInTable && visibleKeys.contains(it.key) }
                if (tableView && tableColumns.isNotEmpty()) {
                    item(key = "table-header") {
                        SetaOrdem(dataDesc) { dataDesc = !dataDesc }
                        RecordTableHeader(tableColumns, tableHScroll)
                    }
                }
                // Cards unificados por atividade (chaveAtividade da
                // plataforma) -- só na vista Bloco; Tabela segue linha a linha.
                // v1.6.19 (mockup v123) -- Pedidos também em bloco (um por pedido).
                val agrupar = !tableView // v1.6.27 (mockup v131b) -- Financeiro também agrupa (por categoria)
                val chaves = if (agrupar) filteredRecords.map { chaveAtividade(domainId, it) } else emptyList()
                val listaCards = if (agrupar && chaves.any { it != null }) {
                    val ordem = LinkedHashMap<String, MutableList<Int>>()
                    chaves.forEachIndexed { i, c -> ordem.getOrPut(c ?: "\u0000$i") { mutableListOf() }.add(i) }
                    ordem.values.flatten().map { filteredRecords[it] }
                } else filteredRecords
                val chavesFull = if (agrupar) listaCards.map { chaveAtividade(domainId, it) } else emptyList()
                val tamanhoGrupo = chavesFull.filterNotNull().groupingBy { it }.eachCount()
                // Grupo fechado = só o 1º registro entra na lista (desenha o
                // cartão do grupo); assim não sobram itens vazios com espaço.
                val listaVisivel = if (!agrupar) listaCards else listaCards.filterIndexed { i, _ ->
                    val c = chavesFull[i]
                    c == null || i == 0 || chavesFull[i - 1] != c
                }
                val chavesCards = if (agrupar) listaVisivel.map { chaveAtividade(domainId, it) } else emptyList()
                val medidaGrupo = medidaDoModulo(domainId, cfg.columns)
                // Cartão do grupo vira um item próprio da lista (antes ficava
                // num Column com "return" de dentro -- isso corrompia a
                // composição do Compose e derrubava o app: crash
                // ArrayIndexOutOfBoundsException na 1.3.55).
                val entradas: List<Any> = buildList {
                    listaVisivel.forEachIndexed { i, _ ->
                        val c = chavesCards.getOrNull(i)
                        val q = c?.let { tamanhoGrupo[it] } ?: 0
                        // v1.6.0 (mockup v101, itens 3-5 e 11) -- lançamento sozinho na categoria também vira bloco.
                        if (c != null && q >= 1 && (i == 0 || chavesCards[i - 1] != c)) {
                            add(Pair(c, q))
                        }
                        // v580 -- o que é do grupo abre DENTRO do bloco dele (blocos internos); aqui só o que não tem grupo.
                        if (c == null) add(i)
                    }
                }
                lancTail[0] = entradas.size + if (tableView && tableColumns.isNotEmpty()) 1 else 0
                itemsIndexed(entradas, key = { _, e -> if (e is Pair<*, *>) "grupo:${e.first}" else listaVisivel[e as Int].let { it["id"] ?: it.hashCode().toString() } }) { posEntrada, entrada ->
                    if (posEntrada == 0 && !(tableView && tableColumns.isNotEmpty())) SetaOrdem(dataDesc) { dataDesc = !dataDesc } // v582
                    if (entrada is Pair<*, *>) {
                        val chaveGrupo = entrada.first as String
                        val qtdGrupo = entrada.second as Int
                        val abertoGrupo = gruposAbertos[chaveGrupo] == true
                        val doGrupo = listaCards.filterIndexed { i, _ -> chavesFull[i] == chaveGrupo }
                        val onde = listOf("local", "fazenda", "talhao").firstNotNullOfOrNull { k ->
                            doGrupo.mapNotNull { it[k]?.takeIf { v -> v.isNotBlank() } }.distinct().takeIf { it.isNotEmpty() }
                        }?.let { l -> l.take(2).joinToString(", ") { exibirTexto(it, true) } + if (l.size > 2) " +${l.size - 2}" else "" }
                        val total = medidaGrupo?.let { m ->
                            val soma = doGrupo.sumOf { painelNum(it[m.key]) }
                            if (soma == 0.0) null else if (m.money) fmtMoeda(soma) else java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 1 }.format(soma)
                        }
                        val pendGrupo = doGrupo.count { statusPendente(it["status"]) }
                        CartaoGrupo(
                            titulo = exibirSegmentos(tituloChave(chaveGrupo)),
                            qtd = qtdGrupo,
                            onde = onde,
                            // v584 (mockup aprovado) -- Pragas: quantas já foram controladas.
                            total = if (domainId == "clima") "${doGrupo.count { painelNum(it["chuvaMm"]) > 0 }} de ${doGrupo.size}" else if (domainId == "pragas") "${doGrupo.count { it["status"]?.trim()?.uppercase()?.startsWith("CONTROLAD") == true }} de ${doGrupo.size}" else total,
                            totalRotulo = if (domainId == "clima") "Dias com chuva" else if (domainId == "pragas") "Controladas" else medidaGrupo?.label,
                            aberto = abertoGrupo,
                            onToggle = { gruposAbertos[chaveGrupo] = !abertoGrupo; if (abertoGrupo) gruposSoPend.remove(chaveGrupo) },
                            pendentes = pendGrupo,
                            soPendentes = abertoGrupo && gruposSoPend[chaveGrupo] == true,
                            onPendentes = {
                                val ligar = !(abertoGrupo && gruposSoPend[chaveGrupo] == true)
                                gruposSoPend[chaveGrupo] = ligar
                                if (ligar) gruposAbertos[chaveGrupo] = true
                            },
                            // v1.6.4 (mockup v105, item 11) -- fechado: só os 3 números principais.
                            numeros = if (domainId == "colheita") numerosGrupoColheita(doGrupo).let { if (abertoGrupo) it else it.take(3) } else if (domainId == "financeiro") numerosGrupoFinanceiro(doGrupo) else emptyList(),
                            selo = seloGrupo(domainId, doGrupo),
                            qtdOs = null,
                            dados = if (domainId == "safra") listOf(
                                "Fases" to "${doGrupo.map { it["operacao"]?.trim()?.uppercase().orEmpty() }.distinct().size}",
                                "Ordens de serviço" to "${doGrupo.map { "${it["os"]?.trim().orEmpty()}|${it["local"].orEmpty()}" }.distinct().size}",
                                "Itens" to "${doGrupo.size}",
                            ) else if (domainId == "pedidos") resumoPedido(chaveGrupo, doGrupo).let { r -> listOf("Itens" to "${r.itens.size}", "Fases" to "${r.fases.size}", "Entregas" to "${r.remessas}") } else null,
                            rotuloQtd = if (domainId == "safra") run {
                                val nF = doGrupo.map { it["operacao"]?.trim()?.uppercase().orEmpty() }.distinct().size
                                val nO = doGrupo.map { "${it["os"]?.trim().orEmpty()}|${it["local"].orEmpty()}" }.distinct().size
                                "$nF ${if (nF == 1) "fase" else "fases"} · $nO O.S. · ${doGrupo.size} ${if (doGrupo.size == 1) "item" else "itens"}"
                            } else if (domainId == "pedidos") resumoPedido(chaveGrupo, doGrupo).let { r -> "${r.itens.size} itens · ${r.fases.size} ${if (r.fases.size == 1) "fase" else "fases"} · ${r.remessas} ${if (r.remessas == 1) "entrega" else "entregas"}" } else null,
                            conteudo = when {
                                domainId == "safra" && gruposSoPend[chaveGrupo] != true -> { ->
                                    CartaoFasesSafra(
                                        dados = FasesDaFazenda(chaveGrupo, agruparFasesSafra(doGrupo)),
                                        onEdit = { onEditRecord(it) },
                                        onDelete = { os -> osPendingDelete = os },
                                        onVer = { recordBeingViewed = it },
                                    )
                                }
                                domainId == "pedidos" && gruposSoPend[chaveGrupo] != true -> { ->
                                    CartaoResumoPedido(
                                        res = resumoPedido(chaveGrupo, doGrupo),
                                        onEdit = { onEditRecord(it) },
                                        onDelete = { l -> lancPedidoPendingDelete = l },
                                        onVer = { recordBeingViewed = it },
                                    )
                                }
                                domainId == "financeiro" && gruposSoPend[chaveGrupo] != true -> { ->
                                    LinhasParcelasFinanceiro(doGrupo, onVer = { recordBeingViewed = it }, onEdit = { onEditRecord(it) })
                                }
                                else -> { ->
                                    // v580 (mockup aprovado) -- cada lançamento é um bloco interno; 20 por vez para a tela não pesar.
                                    val doBloco = if (gruposSoPend[chaveGrupo] == true) doGrupo.filter { statusPendente(it["status"]) } else doGrupo
                                    var limite by androidx.compose.runtime.saveable.rememberSaveable(chaveGrupo) { mutableStateOf(20) }
                                    doBloco.take(limite).forEach { r -> androidx.compose.runtime.key(r["id"] ?: r.hashCode()) { registro(r, true) } }
                                    if (doBloco.size > limite) com.bragro.mobile.ui.domain.BotaoBloco("Ver mais ${doBloco.size - limite}", null, destaque = false) { limite += 20 }
                                }
                            },
                        )
                        return@itemsIndexed
                    }
                    val idx = entrada as Int
                    val record = listaVisivel[idx]
                    val recordId = record["id"]
                    if (tableView && tableColumns.isNotEmpty()) {
                        // Linha da tabela -- mesmas 3 ações do card (Ver/
                        // Editar/Excluir), só que em ícones compactos no
                        // final da linha em vez de coluna própria à direita
                        // (ver RecordTable.kt).
                        RecordTableRow(
                            columns = tableColumns,
                            record = record,
                            domainId = domainId,
                            hScroll = tableHScroll,
                            onView = { recordBeingViewed = recordId },
                            onEdit = { if (recordId != null) onEditRecord(recordId) },
                            onDelete = { recordId?.let { viewModel.deleteRecord(domainId, it) } },
                        )
                        return@itemsIndexed
                    }
                    // Vista Bloco -- registros de NF-e (origem == "nfe") que
                    // fazem parte de um grupo (mesmo origemId, >1 fazenda)
                    // viram UM card único aqui; os demais índices do mesmo
                    // grupo são pulados (já cobertos pelo card do 1º índice).
                    // Vista Tabela continua linha-a-linha, sem agrupar (não
                    // mexida acima).
                    val fIdx = if (domainId == "financeiro") filteredRecords.indexOf(listaVisivel[idx]) else idx
                    if (domainId == "financeiro" && fIdx in financeiroHiddenIndexes) {
                        return@itemsIndexed
                    }
                    val financeiroGroupIndexes = if (domainId == "financeiro") financeiroGroupByStartIndex[fIdx] else null
                    if (financeiroGroupIndexes != null) {
                        FinanceiroNfeGroupCard(
                            groupRecords = financeiroGroupIndexes.map { filteredRecords[it] },
                            onEditRecord = onEditRecord,
                            onDeleteRequest = { idToDelete -> idToDelete?.let { viewModel.deleteRecord(domainId, it) } },
                        )
                        return@itemsIndexed
                    }
                    // Coluna de ícones (recolher/expandir, emitir NFS-e,
                    // editar, excluir) em PILHA VERTICAL no canto superior
                    // direito do card -- pedido do usuário ("ícones
                    // seta/editar/excluir em coluna vertical, igual
                    // Romaneios/Financeiro"), mesmo padrão já usado em
                    // FinanceiroScreen.kt. Antes era uma faixa horizontal
                    // no topo do card com HorizontalDivider separando do
                    // conteúdo; agora os ícones ficam ao lado dos campos,
                    // empilhados verticalmente à direita.
                    registro(record, false)
                }
            }
        }
    }

    pixCobrancaId?.let { id -> PixCobrancaDialog(cobrancaId = id, onDismiss = { pixCobrancaId = null }) }
    if (pixConfigAberto) PixConfigDialog(onDismiss = { pixConfigAberto = false })
    if (prioridadeAberta) PrioridadeCotacaoDialog(onDismiss = { prioridadeAberta = false }, onSalvo = { prioridadeRecarga++; viewModel.refresh(domainId) })
    // Confirmação antes de excluir -- ação destrutiva, pedido implícito de
    // segurança (excluir não pode ser desfeito depois de sincronizar).
    lancPedidoPendingDelete?.let { l ->
        ConfirmarJanela(
            titulo = "Excluir ${l.titulo}?",
            texto = "Exclui ${l.linhas.size} itens e as entradas no Estoque.",
            onConfirmar = {
                l.linhas.mapNotNull { it["id"] }.forEach { viewModel.deleteRecord(domainId, it) }
                lancPedidoPendingDelete = null
            },
            onCancelar = { lancPedidoPendingDelete = null },
        )
    }
    osPendingDelete?.let { os ->
        ConfirmarJanela(
            titulo = "Excluir ${os.titulo}?",
            texto = "Exclui ${os.itens.size} itens e devolve ao Estoque.",
            onConfirmar = {
                os.itens.mapNotNull { it["id"] }.forEach { viewModel.deleteRecord(domainId, it) }
                osPendingDelete = null
            },
            onCancelar = { osPendingDelete = null },
        )
    }
    if (recordPendingDelete != null) {
        ConfirmarJanela(
            titulo = "Excluir registro?",
            texto = "Essa ação não pode ser desfeita.",
            onConfirmar = {
                viewModel.deleteRecord(domainId, recordPendingDelete!!)
                recordPendingDelete = null
            },
            onCancelar = { recordPendingDelete = null },
        )
    }
    // Resultado de "Emitir NFS-e" -- pode ser sucesso (AUTORIZADA), "ainda
    // processando" (a prefeitura não respondeu na hora) ou erro de
    // validação (ex.: falta Valor/prestador não configurado); os 3 casos
    // chegam aqui como uma mensagem simples, mesmo texto que o site mostra
    // no toast (ver onEmitirNfse em data-table.tsx).
    nfseResult?.let { (mensagem, ok) ->
        AlertDialog(
            onDismissRequest = { viewModel.clearNfseResult() },
            title = { Text(if (ok) "NFS-e" else "Erro ao emitir NFS-e") },
            text = { Text(mensagem) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearNfseResult() }) { Text("OK") }
            },
        )
    }
    if (showCustoTalhao) CustoTalhaoDialog(onDismiss = { showCustoTalhao = false })

    // Diálogo de leitura do ícone "Ver" -- pedido do usuário (ver ação
    // 22.: 4 ícones separados no card). Mostra TODOS os campos preenchidos
    // do registro, só leitura, sem precisar expandir o card na lista.
    if (recordBeingViewed != null) {
        // `cfg` (a val local não-nula) só existe dentro do lambda do
        // Scaffold, e este diálogo fica fora dele -- usa `config` (o State
        // nullable, visível na função inteira) direto, com fallback.
        val viewedConfig = config
        val viewedRecord = records.firstOrNull { it["id"] == recordBeingViewed }
        // v491 (plataforma v543/v544) -- Histórico e Ver mais viram ícones na linha do título.
        var verHistorico by remember(recordBeingViewed) { mutableStateOf(false) }
        var verTudoView by remember(recordBeingViewed) { mutableStateOf(false) }
        val camposViewTotal = if (viewedRecord == null || viewedConfig == null || domainId == "rh") 0
            else viewedConfig.columns.count { it.type != "textarea" && !viewedRecord[it.key].isNullOrBlank() }
        val ocultosView = (camposViewTotal - LIMITE_VIEW).coerceAtLeast(0)
        AlertDialog(
            onDismissRequest = { recordBeingViewed = null },
            // v580 (mockup aprovado, telas 10 e 53) -- só os ícones, alinhados e do mesmo tamanho; contador = número verde sem fundo.
            title = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // v591 (mockup aprovado, item 1) -- desenho num quadrado, título grande e o módulo embaixo.
                if (viewedRecord != null) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    QuadroIcone(iconeDoLancamento(viewedConfig?.label ?: domainId), 44)
                    Column(Modifier.weight(1f)) {
                        Text(tituloDoRegistro(domainId, viewedRecord).first, fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.ExtraBold)
                        Text(listOfNotNull(viewedConfig?.label, viewedRecord["operacao"]?.takeIf { it.isNotBlank() }?.let { exibirTexto(it) }).joinToString(" · "), fontSize = 13.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    val corIc = MaterialTheme.colorScheme.onSurface
                    @Composable
                    fun icone(img: androidx.compose.ui.graphics.vector.ImageVector, nome: String, cor: Color = corIc, acao: () -> Unit) {
                        IconButton(onClick = acao, modifier = Modifier.size(38.dp)) { IconeNegrito(img, contentDescription = nome, tint = cor, size = 21.dp) }
                    }
                    val colStatus = viewedConfig?.columns?.firstOrNull { isStatusLikeColumn(it.key) && !viewedRecord?.get(it.key).isNullOrBlank() }
                    if (viewedRecord != null && colStatus != null) {
                        val txt = displayValueFor(colStatus.key, viewedRecord[colStatus.key].orEmpty(), colStatus.type)
                        val tom = when (statusTone(txt)) { Tone.GOOD -> 0; Tone.WARN -> 1; Tone.BAD -> 2; null -> 3 }
                        val icSt = when (tom) { 0 -> Icons.Outlined.CheckCircle; 1 -> Icons.Outlined.Schedule; 2 -> Icons.Outlined.WarningAmber; else -> Icons.Outlined.Info }
                        com.bragro.mobile.ui.theme.IconeBalao("${colStatus.label}: ${exibirTexto(txt)}", Modifier.size(38.dp)) {
                            Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) { IconeNegrito(icSt, contentDescription = txt, tint = corStatus(tom), size = 21.dp) }
                        }
                    }
                    if (viewedRecord?.get("id")?.startsWith("local") == false) icone(Icons.Outlined.History, "Histórico", if (verHistorico) MaterialTheme.colorScheme.primary else corIc) { verHistorico = !verHistorico }
                    if (ocultosView > 0) Box {
                        icone(if (verTudoView) Icons.Outlined.PlaylistRemove else Icons.Outlined.PlaylistAdd, if (verTudoView) "Ver menos" else "Ver mais", if (verTudoView) MaterialTheme.colorScheme.primary else corIc) { verTudoView = !verTudoView }
                        if (!verTudoView) Text("$ocultosView", fontSize = 11.sp, lineHeight = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp))
                    }
                    // v469 (mockup v498, item 5) / v471 (mockup v502) -- ficha do RH em papel ou PDF.
                    if (viewedRecord != null && domainId == "rh") {
                        val colsFicha = viewedConfig?.columns.orEmpty()
                        val nomeFicha = "Ficha RH - " + exibirTexto(viewedRecord["colaborador"].orEmpty(), true)
                        icone(com.bragro.mobile.ui.domain.IconesVazados.Print, "Imprimir") { com.bragro.mobile.ui.print.HtmlPrinter.printHtml(context, nomeFicha, fichaRhHtml(viewedRecord, colsFicha), landscape = true) }
                        icone(com.bragro.mobile.ui.domain.IconesVazados.PictureAsPdf, "PDF") { com.bragro.mobile.ui.print.HtmlPrinter.printHtmlComoPdf(context, nomeFicha, fichaRhHtml(viewedRecord, colsFicha), landscape = true) }
                    }
                    icone(Icons.Outlined.Close, "Fechar") { recordBeingViewed = null }
                }
            } },
            text = {
                if (viewedRecord == null || viewedConfig == null) {
                    Text("Registro não encontrado.")
                } else {
                    Column(
                        modifier = Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // v271 (mockup v322) -- RH: ficha do colaborador com a foto.
                        if (domainId == "rh") viewedRecord["id"]?.let { rid ->
                            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                                FotoColaborador(rid, editavel = true)
                                Column(modifier = Modifier.padding(start = 14.dp).weight(1f)) {
                                    Text(viewedRecord["colaborador"].orEmpty(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(listOfNotNull(viewedRecord["funcao"]?.takeIf { it.isNotBlank() }, viewedRecord["status"]?.takeIf { it.isNotBlank() }).joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        // v1.6.1 (mockup v102, item 3) -- mesmo padrão do Editar: seções e
                        // automáticos no lugar deles, com "auto".
                        val ordem = viewedConfig.columns.filter { it.type != "textarea" }
                        // v1.6.23 (mockup v128c, item 4) -- todos os campos preenchidos (inclusive os
                        // que não aparecem na tabela), em duas colunas.
                        // v438 (mockup aprovado) -- RH: ficha organizada no lugar da lista de campos.
                        if (domainId == "rh") FichaRhConteudo(viewedRecord, viewedConfig.columns)
                        val visiveis = if (domainId == "rh") emptyList() else ordem.filter { !viewedRecord[it.key].isNullOrBlank() }.let { if (verTudoView) it else it.take(LIMITE_VIEW) }
                        fun secaoDe(c: com.bragro.mobile.data.model.ColumnConfig): String {
                            if (!c.computed) return secaoDoCampo(c.key, domainId)
                            val i = ordem.indexOf(c)
                            val ant = ordem.subList(0, maxOf(i, 0)).lastOrNull { !it.computed }
                            val dep = ordem.drop(i + 1).firstOrNull { !it.computed }
                            return (ant ?: dep)?.let { secaoDoCampo(it.key, domainId) } ?: "outros"
                        }
                        // v586 (mockup aprovado, item 4) -- dois por linha.
                        // v591 (mockup aprovado, item 1) -- campos em seções com faixa e o botão "Mostrar mais".
                        (SECOES_FORM.map { it.id to it.titulo } + ("outros" to "Mais dados")).forEach { (id, nomeSec) ->
                            val doGrupo = visiveis.filter { secaoDe(it) == id }
                            if (doGrupo.isNotEmpty()) BlocoSecao(nomeSec, "${doGrupo.size} ${if (doGrupo.size == 1) "campo" else "campos"}") { Box(Modifier.padding(bottom = 9.dp)) { CamposVerBlocos(doGrupo, viewedRecord, domainId) } }
                        }
                        if (ocultosView > 0) com.bragro.mobile.ui.login.BotaoGrande(if (verTudoView) "Mostrar menos" else "Mostrar mais $ocultosView ${if (ocultosView == 1) "campo" else "campos"}", Icons.Outlined.Visibility, Modifier.fillMaxWidth(), fundo = com.bragro.mobile.ui.theme.cores().principal, cor = com.bragro.mobile.ui.theme.cores().texto) { verTudoView = !verTudoView }
                        viewedConfig.columns.filter { it.type == "textarea" && !viewedRecord[it.key].isNullOrBlank() }.forEach { col ->
                            CampoVer(col, viewedRecord, domainId, Modifier.fillMaxWidth())
                        }
                        // v452 (mockups v449/v453 aprovados) -- 🕘 Histórico: quem, quando e o que mudou.
                        // v452 (mockup v453 aprovado, item 4) -- rastreabilidade do lote no Romaneio.
                        if (domainId == "romaneios") viewedRecord["id"]?.takeIf { !it.startsWith("local") }?.let { rid -> RastreioLoteBloco(rid) }
                        viewedRecord["id"]?.takeIf { !it.startsWith("local") }?.let { rid -> if (verHistorico) HistoricoLancamento(domainId, rid) }
                        // v1.6.23 (mockup v128c, item 4) -- Safra/Pedidos: todos os itens da
                        // mesma O.S. / do mesmo lançamento do pedido, com os totais.
                        if (domainId == "safra" || domainId == "pedidos") {
                            val dia = { r: Map<String, String?> -> (r["dataEntrega"] ?: "").take(10) }
                            val irmaos = if (domainId == "safra") records.filter { it["os"] == viewedRecord["os"] && it["local"] == viewedRecord["local"] && !viewedRecord["os"].isNullOrBlank() }
                            else records.filter { it["noPedido"] == viewedRecord["noPedido"] && it["nf"] == viewedRecord["nf"] && dia(it) == dia(viewedRecord) && !viewedRecord["noPedido"].isNullOrBlank() }
                            if (irmaos.isNotEmpty()) {
                                val nf = java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 2 }
                                val moeda = java.text.NumberFormat.getCurrencyInstance(java.util.Locale("pt", "BR"))
                                fun d(k: String, r: Map<String, String?>) = r[k]?.toDoubleOrNull()
                                TituloBloco((if (domainId == "safra") "Itens da O.S. (${irmaos.size})" else "Itens deste lançamento (${irmaos.size})"), Modifier.padding(top = 4.dp), tamanho = 13.5f)
                                irmaos.forEach { r ->
                                    val un = r["unidade"].orEmpty()
                                    val qtd = d(if (domainId == "safra") "qtd" else "qtdPedida", r)
                                    BlocoInterno(espaco = 8.dp) {
                                        if (domainId == "safra") {
                                            TituloBloco(exibirTexto(r["item"] ?: "—", true), tamanho = 13.5f) { d("realizado", r)?.let { Text(moeda.format(it), fontSize = 13.sp, fontWeight = FontWeight.Bold) } }
                                            GradeValores(listOfNotNull(
                                                qtd?.let { "Quantidade" to "${nf.format(it)} $un" },
                                                d("vazaoDose", r)?.takeIf { it > 0 }?.let { "Dose" to "${nf.format(it)} $un/ha" },
                                                d("unitario", r)?.takeIf { it > 0 }?.let { "Preço por $un" to moeda.format(it) },
                                            ))
                                        } else {
                                            TituloBloco(exibirTexto(r["item"] ?: "—", true), tamanho = 13.5f) { Text(qtd?.let { "${nf.format(it)} $un" } ?: "—", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                                            d("qtdEntregue", r)?.let { GradeValores(listOf("Entregue" to "${nf.format(it)} $un")) }
                                        }
                                    }
                                }
                                if (domainId == "safra") {
                                    val total = irmaos.sumOf { d("realizado", it) ?: 0.0 }
                                    val ha = d("hectare", viewedRecord)
                                    GradeValores(listOf("Realizado" to moeda.format(total), "Custo/ha" to (if (ha != null && ha > 0) moeda.format(total / ha) else "—")), emBlocos = true, espaco = 10.dp)
                                }
                            }
                        }
                        auditInfo[recordBeingViewed]?.let { entry ->
                            Text(
                                formatAuditEntry(entry),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (viewedRecord != null) BotoesRegistro(
                    onEditar = { val id = recordBeingViewed; recordBeingViewed = null; id?.let { onEditRecord(it) } },
                    onDuplicar = { CopiaParaNovo.guardar(domainId, viewedRecord); recordBeingViewed = null; onNewRecord() },
                    onExcluir = { recordPendingDelete = recordBeingViewed; recordBeingViewed = null },
                )
            },
        )
    }

    if (expandedBlocks["charts"] == true) {
        // v491 (plataforma v542) -- cada categoria (submódulo) com os seus gráficos.
        val subGraf = Submodulos.doModulo(domainId)?.let { subs -> subs.firstOrNull { it.id == Submodulos.atual[domainId] } ?: subs.firstOrNull() }
        AlertDialog(
            onDismissRequest = { expandedBlocks["charts"] = false },
            modifier = Modifier.fillMaxWidth(0.96f),
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            title = { com.bragro.mobile.ui.domain.TituloJanela("Gráficos · ${subGraf?.label ?: config?.label ?: domainId}", onFechar = { expandedBlocks["charts"] = false }) }, // v276 (mockup v333) -- ✕ no título
            text = {
                Column(modifier = Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) {
                    ModuleChartsCard(domainId, showHeader = false, sub = subGraf?.id)
                }
            },
            confirmButton = {},
        )
    }

    if (showQuickAbastecimento) {
        QuickAbastecimentoDialog(
            onDismiss = { showQuickAbastecimento = false },
            onSaved = {
                showQuickAbastecimento = false
                viewModel.refresh(domainId)
            },
        )
    }

    // Card "Acesso automático via prestadora de serviço" (bomba/balança) --
    // aberto pelo FAB próprio (ver floatingActionButton acima), não mais
    // por um ícone dentro do bloco Dados -- pedido do usuário. Mesmo
    // ModuleProviderIntegrationCard.kt de antes, só que agora dentro de um
    // AlertDialog dedicado (já abre expandido -- initiallyOpen = true --
    // já que o usuário tocou num botão especificamente pra ver isto).
    if (showIntegracaoDialog && (domainId == "frota" || domainId == "romaneios" || domainId == "pecuaria" || domainId == "estoque")) {
        AlertDialog(
            onDismissRequest = { showIntegracaoDialog = false },
            // Largura fixa + usePlatformDefaultWidth=false -- bug real
            // reportado pelo usuário (screenshot): o texto "Acesso automático
            // via prestadora de serviço" quebrava quase palavra por palavra
            // em várias linhas, em vez de ficar numa linha só/2 linhas
            // normais. Causa: por padrão o AlertDialog do Material3 mede seu
            // conteúdo com IntrinsicSize.Min pra decidir a largura do
          // diálogo -- e a largura mínima intrínseca de um Row com um Text
            // com weight(1f) é praticamente a palavra mais larga sozinha
            // (bug conhecido do Compose Material3 com Row+weight dentro de
            // AlertDialog). Fixando a largura do diálogo em si (em vez de
            // deixar o Compose calcular a "mínima"), o Row interno passa a
            // ser medido com a largura real disponível e o texto volta a
            // quebrar normalmente, como parágrafo.
            modifier = Modifier.fillMaxWidth(0.88f),
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            // v278 (mockup v337) -- título com ⓘ e ícones (⟳ ✓ ✕) à direita.
            text = {
                val tituloInt = if (domainId == "frota") "Bomba" else if (domainId == "pecuaria") "Balança" else if (domainId == "estoque") "Silos" else "Balança"
                androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.domain.LocalJanelaIntegracao provides com.bragro.mobile.ui.domain.JanelaIntegracao(tituloInt) { showIntegracaoDialog = false }) {
                    Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) { ModuleProviderIntegrationCard(domainId) }
                }
            },
            confirmButton = {},
        )
    }
}

// Módulos que usam o layout em blocos (Dados/Registros/Operações/Arquivos/
// Distribuição), igual ao Financeiro -- pedido do usuário. Os demais
// módulos continuam com a fileira única de ícones (ver useCategorizedBlocks
// acima).
private val CATEGORIZED_BLOCK_DOMAINS = setOf(
    "romaneios", "pragas", "receituarios", "pedidos", "contratos",
    "caixainterno", "inventario", "rh", "controleinterno",
    // Pedido do usuário ("cotações fornecedores deixar o layout do módulo
    // igual por exemplo o de pedidos") -- antes caía no layout padrão (fora
    // de CATEGORIZED_BLOCK_DOMAINS/PER_MODULE_BLOCK_DOMAINS), agora usa o
    // mesmo bloco Dados/Operações/Arquivos de Pedidos.
    "cotacoesfornecedores",
    // Pecuária/Pastagem caíam no layout padrão (fora de
    // CATEGORIZED_BLOCK_DOMAINS/PER_MODULE_BLOCK_DOMAINS) -- fileira única
    // com 9 ícones truncando o rótulo (ex.: "Gráfic", "Períoc", "Atuali").
    // Pedido do usuário ("coloque o mesmo padrão dos outros módulos na app
    // native") -- mesmo bloco Dados/Operações/Arquivos genérico de
    // Romaneios/Pragas/etc. acima.
    "pecuaria", "pastagem",
    // Mão de Obra e Familiar caia no layout padrao (fora de
    // CATEGORIZED_BLOCK_DOMAINS/PER_MODULE_BLOCK_DOMAINS) -- fileira unica
    // de ate 8 icones (Periodo/Filtros/Atualizar/Expandir/Tabela/Colunas/
    // Excel/PDF) todos espremidos em celulas de mesma largura na MESMA
    // linha (EqualWidthBlockRow nao quebra linha) -- rotulos cortados/
    // ilegiveis. Pedido do usuario ("coloque o padrao das outras abas
    // lancamentos") -- mesmo bloco Dados/Operacoes/Arquivos genericos
    // acima, que distribui esses icones em ate 3 linhas por categoria.
    "maodeobra",
)

// Safra/Clima/Planejamento Safra/Colheita/Frota: mesmo layout em blocos
// acima, mas com conjunto de ícones próprio por módulo (personalização
// confirmada por imagem, módulo por módulo -- ver ramo useCustomBlocks em
// "module-icon-row").
private val PER_MODULE_BLOCK_DOMAINS = setOf(
    "safra", "clima", "planejamentosafra", "colheita", "frota", "estoque",
)

// Espelho de FinBlockSpec/FinanceiroCategoryBlock (FinanceiroScreen.kt) --
// mesmo padrão de bloco com título + Card (fileira horizontal ou coluna
// vertical de ícones), reaproveitado aqui pros módulos genéricos listados
// acima. Duplicado (em vez de compartilhado) pra não arriscar mexer no
// Financeiro, que já está funcionando, só pra extrair código comum.
// Sem `private` -- reaproveitado fora deste arquivo (OrcamentoListScreen.kt,
// pacote ui.orcamento) pra replicar o mesmo padrão de barra oval
// Dados/Operações/Arquivos (pedido do usuário: "replique a imagem 5 com
// dados, operações e arquivos" em Orçamentos, que tem sua própria tela
// dedicada em vez de usar o motor genérico DomainListScreen).
data class ModuleBlockSpec(
    val title: String,
    val vertical: Boolean,
    // Notificação na aba: >0 pinta o fundo de amarelo e mostra a contagem.
    val badgeCount: Int = 0,
    // Linha extra (largura inteira) abaixo dos ícones quando a aba está ativa.
    val footer: (@Composable () -> Unit)? = null,
    val content: @Composable () -> Unit,
)

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ModuleCategoryBlock(spec: ModuleBlockSpec, modifier: Modifier = Modifier, fillHeight: Boolean = false) {
    Column(modifier = modifier) {
        // Título sempre existe (mesmo vazio) pra reservar a mesma altura em
        // todo bloco da linha -- ver comentário equivalente em
        // FinanceiroCategoryBlock (bug corrigido: esconder o Text por
        // completo quando vazio desalinhava os blocos de 1 ícone).
        Text(
            spec.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
        )
        if (spec.vertical) {
            // Sem Card "por fora" -- pedido do usuário ("retire as bordas
            // das categorias que tiverem um bloco dentro do outro, retire a
            // borda externa"): cada ícone dentro (ModuleIconButton/
            // LabeledIconButton) já é seu próprio Card com borda, então o
            // Card externo só duplicava a borda (bloco dentro de bloco).
            // Mesmo ajuste já feito no ramo `else` abaixo (não-vertical).
            Column(
                modifier = Modifier.fillMaxWidth().let { if (fillHeight) it.weight(1f) else it }.padding(8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            ) { spec.content() }
        } else {
            // EqualWidthBlockRow (ModuleIconRow.kt) -- achado de auditoria:
            // ícones viram células de mesma largura, bloco único com borda
            // vertical entre elas, numa linha só (ellipsis se não couber).
            // Antes era FlowRow (Cards soltos, largura própria, quebrava
            // linha se não coubesse tudo). Cada ícone continua sendo seu
            // próprio ModuleIconButton/LabeledIconButton por dentro -- essa
            // troca vale pros 14 módulos que usam CATEGORIZED_BLOCK_DOMAINS/
            // PER_MODULE_BLOCK_DOMAINS de uma vez só.
            EqualWidthBlockRow(
                modifier = Modifier.let { if (fillHeight) it.weight(1f) else it },
            ) { spec.content() }
        }
    }
}

// Alternador de categorias em barra oval (pill), mostrando só os ícones da
// categoria selecionada -- pedido do usuário ("use esse padrão com essa
// barra oval alternando entre as categorias, mostre apenas os ícones de
// cada categoria"), a partir do print do módulo Safra onde as 3 categorias
// (Dados/Operações/Arquivos) apareciam empilhadas com todos os ícones
// juntos de uma vez. Substitui o Column de N ModuleCategoryBlock nos 3
// pontos que usam esse padrão (blocos genéricos, blocos por módulo em
// PER_MODULE_BLOCK_DOMAINS, e Cobranças/NFS-e).
// Sem `private` pelo mesmo motivo de ModuleBlockSpec acima.
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun ModuleCategoryTabs(blocks: List<ModuleBlockSpec>, modifier: Modifier = Modifier, onLancar: (() -> Unit)? = null) {
    var selected by remember { mutableStateOf(0) }
    // Trava o índice dentro dos limites -- essa mesma instância do
    // Composable é reaproveitada ao trocar de módulo (ex.: Cobranças <->
    // NFS-e), então o número de blocos pode variar entre recomposições.
    val safeSelected = selected.coerceIn(0, blocks.size - 1)
    // v467 (mockup v496 aprovado) -- um bloco por linha na metade; a lista abre ao lado.
    com.bragro.mobile.ui.domain.BarraCategoriasLista(blocks.map { it.title }, modifier, avisos = blocks.map { it.badgeCount }, tons = blocks.map { if (it.title == "Operações") 1 else 0 } /* v490 (lote14 #3) -- Operações = pendências (amarelo); Dados = filtros (verde) */, onLancar = onLancar) { i -> blocks[i].content(); blocks[i].footer?.invoke() }
}

// "Editado por" + data/hora (pedido do usuário) -- sem `private` porque
// FinanceiroScreen.kt (mesmo pacote) tem seu próprio card de registro e
// reaproveita esta função em vez de duplicá-la. `createdAt` chega em ISO
// 8601 UTC (Prisma DateTime.toISOString()); exibido convertido pro fuso do
// aparelho, formato dd/MM HH:mm (mesmo padrão de formatUpdatedAt no Início).
fun formatAuditEntry(entry: com.bragro.mobile.data.model.AuditEntry): String {
    val parser = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
        timeZone = java.util.TimeZone.getTimeZone("UTC")
    }
    val display = java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale("pt", "BR"))
    val whenText = try { display.format(parser.parse(entry.createdAt)!!) } catch (e: Exception) { entry.createdAt }
    return "Editado em " + whenText.replaceFirst(" ", " às ") // v580 -- quem editou aparece no Histórico (relógio)
}

// Uma linha de campo dentro do card de registro -- mesmo critério
// genérico já usado (StatusBadge pra colunas "status-like", texto simples
// pro resto), com maxLines/ellipsis porque agora divide espaço em 2 colunas
// quando expandido (sem isso, um valor longo espremia o layout).
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun RecordFieldLine(
    col: com.bragro.mobile.data.model.ColumnConfig,
    value: String,
    record: Map<String, String?> = emptyMap(),
    domainId: String = "",
) {
    // Espelho de progressCellInfo()/ProgressCell em data-table.tsx (site) --
    // pedido do usuário ("sim" pra replicar as 5 barras novas no app
    // nativo). Checado ANTES de isStatusLikeColumn pra não perder nenhum
    // caso -- nenhuma das colunas com barra (colhido/entregue/areaRealizada/
    // custoRealizado/valorPago/proxRevisao) é status-like, então na prática
    // nunca colidem, mas a ordem segue a mesma do site por consistência.
    val progress = if (domainId.isNotEmpty()) domainProgressCellInfo(domainId, col.key, record) else null
    if (progress != null) {
        DomainProgressCell(col.label, progress)
    } else if (isStatusLikeColumn(col.key)) {
        val rot = rotuloEtiqueta(col.key, col.label)
        if (rot != null) {
            // v1.6.5 (mockup v106, item 1) -- se a etiqueta não couber ao lado
            // do rótulo, desce para a linha de baixo (nunca é cortada).
            androidx.compose.foundation.layout.FlowRow(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("$rot: ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.CenterVertically))
                StatusBadge(value)
            }
        } else StatusBadge(value)
    } else if (domainId == "financeiro" && col.key == "operacao") {
        // Pill colorido pro campo "Operacao" (COMPRA/VENDA/PAGAMENTO...) --
        // mesmo tratamento visual ja aplicado ao Bruto/Liquido, agora tambem
        // destacando a propria operacao com fundo (pedido do usuario:
        // "destacar as operacoes com fundos coloridos... procure onde mais
        // e relevante"), espelhando OperacaoCell no site.
        OperacaoBadge(value, isReceitaOp(record["operacao"]))
    } else if (domainId == "cotacoesfornecedores" && col.key == "avaliacao") {
        CotacaoAvaliacaoBadge(value)
    } else if (domainId == "cotacoesfornecedores" && col.key == "melhorOpcao") {
        CotacaoMelhorOpcaoBadge(value)
    } else if (domainId == "inventario" && col.key == "estado") {
        // Badge colorido pro estado de conservação do Ativo (BOM/REGULAR/
        // RUIM) -- achado do usuário ("inventário, badges coloridos"): esse
        // campo aparecia como texto simples sem cor/fundo, mesmo critério
        // visual do StatusBadge genérico (a chave "estado" não bate no regex
        // isStatusLikeColumn, então precisa desse caso especial, igual
        // Cotações/Financeiro acima).
        StatusBadge(value)
    } else if (domainId == "caixainterno" && col.key == "conferido") {
        // Badge colorido pro checkbox "Conferido" -- pedido do usuário
        // (imagem 2: "caixa interno colocar badges coloridos"). A chave
        // "conferido" não bate no regex isStatusLikeColumn (só "confere"
        // exato), então sem esse caso especial o campo caía no texto
        // simples "Conferido: Sim/Não" em negrito, sem nenhuma cor. O campo
        // "status" (OK/SALDO NEGATIVO) desse mesmo módulo já ganha o pill
        // colorido automaticamente via StatusBadge (a chave contém
        // "status"), então só faltava este. Reaproveita o mesmo
        // pill verde/neutro Sim-Não já usado em Cotações ("Melhor Opção").
        CotacaoMelhorOpcaoBadge(value)
    } else if (domainId == "financeiro" && (col.key == "bruto" || col.key == "liquido")) {
        RecordFieldPlain(col, value, record, domainId)
    } else if (isVencidoCampo(col.key, record[col.key], record["status"])) {
        RecordFieldPlain(col, value, record, domainId)
    } else if (col.type == "checkbox" || col.money || col.type == "select" || col.type == "number") {
        // Destaque genérico por tipo de campo (padrão aprovado "imagem 2").
        // Se nenhuma regra casar, cai no texto simples de sempre.
        val displayValue = if (col.money) formatMoneyValue(value) else displayValueLista(col.key, value, col.type)
        // v39 -- mesma regra dos demais campos: valor ao lado do rótulo se
        // couber inteiro, senão na linha de baixo a partir da margem.
        RotuloValorSlot(
            rotulo = col.label,
            modifier = Modifier.padding(vertical = 2.dp),
            estiloRotulo = MaterialTheme.typography.bodySmall,
        ) {
            val drawn = FieldHighlight(col.key, col.type, col.money, displayValue, value)
            if (!drawn) Text(semQuebra(displayValue), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
    } else {
        RecordFieldPlain(col, value, record, domainId)
    }
}

@Composable
private fun RecordFieldPlain(
    col: com.bragro.mobile.data.model.ColumnConfig,
    value: String,
    record: Map<String, String?>,
    domainId: String,
) {
    run {
        val displayValue = if (col.money) formatMoneyValue(value) else displayValueLista(col.key, value, col.type)
        // Verde (receita) / laranja-âmbar (despesa) só nas colunas Bruto/
        // Liquido do Financeiro -- pedido do usuário sobre a cor da fonte dos
        // valores (mesmo critério de FinanceiroFieldLine/RecordTable).
        val moneyColor = if (isVencidoCampo(col.key, record[col.key], record["status"])) {
            MaterialTheme.colorScheme.error
        } else null
        // Negrito só no valor preenchido, cabeçalho fica normal/mais claro --
        // pedido do usuário ("coloque ou o cabeçalho ou o campo preenchido em
        // negrito"), assim a linha não fica toda em negrito nem toda plana.
        RotuloValorLinha(
            rotulo = col.label,
            valor = semQuebra(displayValue),
            modifier = Modifier.padding(vertical = 2.dp),
            corValor = moneyColor ?: Color.Unspecified,
        )
    }
}

// Card único pra um GRUPO de registros Financeiro vindos da MESMA NF-e
// (mesmo origemId, rateado em >1 fazenda) -- espelho de financeiroGroups em
// data-table.tsx (site, linhas 1359-1375/2378-2440): cabeçalho com Doc/NF +
// Entidade + Data + Categoria (do 1º registro do grupo) + badge "{N}
// fazendas · {total}", e dentro, uma sub-linha por fazenda com local +
// itensNf formatado + valor bruto + botões editar/excluir individuais (cada
// fazenda continua sendo seu próprio record, editável/excluível
// separadamente -- só a APRESENTAÇÃO é agrupada).
@Composable
private fun FinanceiroNfeGroupCard(
    groupRecords: List<Map<String, String?>>,
    onEditRecord: (String) -> Unit,
    onDeleteRequest: (String?) -> Unit,
) {
    val first = groupRecords.first()
    val totalBruto = groupRecords.sumOf { it["bruto"]?.toDoubleOrNull() ?: 0.0 }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TituloBloco("Doc/NF ${first["docNf"].takeUnless { it.isNullOrBlank() } ?: "—"}")
            GradeValores(listOfNotNull(
                first["entidade"]?.takeIf { it.isNotBlank() }?.let { "Fornecedor / cliente" to exibirTexto(it, true) },
                first["data"]?.let { displayValueFor("data", it, "date") }?.takeIf { it.isNotBlank() }?.let { "Data" to it },
                first["categoria"]?.takeIf { it.isNotBlank() }?.let { "Categoria" to exibirTexto(it) },
                "Fazendas" to "${groupRecords.size}",
                "Total" to formatMoneyValue(totalBruto.toString()),
            ), cor = { n, _ -> if (n == "Total") corStatus(0) else androidx.compose.ui.graphics.Color.Unspecified })
            groupRecords.forEach { rec ->
                val recId = rec["id"]
                BlocoInterno(espaco = 5.dp) {
                    TituloBloco(rec["local"].takeUnless { it.isNullOrBlank() }?.let { exibirTexto(it, true) } ?: "—", tamanho = 13.5f) {
                        EditarExcluir(onEditar = { if (recId != null) onEditRecord(recId) }, onExcluir = { onDeleteRequest(recId) })
                    }
                    GradeValores(listOfNotNull("Valor" to formatMoneyValue(rec["bruto"] ?: "0"), rec["itensNf"]?.takeIf { it.isNotBlank() }?.let { "Itens" to formatItensNf(it) }))
                }
            }
        }
    }
}

// Localização fixa (mesmas coordenadas de src/app/(app)/clima/page.tsx) --
// ainda não existe latitude/longitude por fazenda no banco, então mostrar a
// localização real das coordenadas é mais honesto do que atribuir a uma
// fazenda escolhida ao acaso (mesmo motivo do comentário lá no site).
private const val CLIMA_REGIAO_PADRAO = "Tupaciguara/MG"

/** Bloco de KPIs do Clima -- réplica nativa e completa de
 * src/app/(app)/clima/clima-card.tsx: card colapsável (fechado por padrão)
 * com o "agora" (ícone + temperatura atual) e a previsão dos próximos 6 dias
 * (ícone, máx/mín, chuva prevista em mm) -- bem mais completo que o mini
 * card "Clima (agora)" do Início, que só mostra o resumo do dia atual. */
@Composable
private fun ClimaForecastCard(weather: WeatherResponse?, showHeader: Boolean = true) {
    // Sem cabeçalho, quem controla a visibilidade é a fileira de ícones do
    // módulo (ModuleIconRow) -- já nasce aberto.
    var open by remember { mutableStateOf(!showHeader) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (showHeader) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.WbSunny, contentDescription = null, tint = corStatus(1), modifier = Modifier.padding(end = 8.dp))
                    Text(
                        "Clima — $CLIMA_REGIAO_PADRAO",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    com.bragro.mobile.ui.domain.CantoL(open, onClick = { open = !open })
                }
            }
            if (open) {
                val clima = weather?.weather
                if (clima == null) {
                    Text(
                        "Previsão indisponível agora.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
                        Text(clima.currentIcon, style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.width(10.dp))
                        Text("${clima.currentTempC.toInt()}°C", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Text("agora", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (clima.forecast.isNotEmpty()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            clima.forecast.take(6).forEach { day ->
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(weekdayShortBr(day.date), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(day.icon, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 2.dp))
                                    Text("${day.maxC.toInt()}°/${day.minC.toInt()}°", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                    Text("${day.precipMm.toInt()}mm", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Card "Janela de Pulverização" -- pedido do usuário (gap analysis, eixo
 * Campo/Precisão), réplica de src/app/(app)/clima/spray-alert-card.tsx.
 * `alerta` é o JsonObject bruto devolvido por getAlertaPulverizacaoAction()
 * (action "spray-alert" via ModuleActionsRepository) -- parseado aqui
 * direto, sem um data class dedicado (mesmo critério usado nos outros
 * consumidores de ModuleActionsRepository.run() neste arquivo). */
/** v81 (mockup v81 aprovado) -- graus-dia e chuva desde o plantio, por
 * talhão (mesma função da plataforma: lib/services/graus-dia.ts). */
@Composable
private fun GrausDiaCard(dados: kotlinx.serialization.json.JsonObject?) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val laranja = corAtencao()
    fun kotlinx.serialization.json.JsonObject.txt(k: String) = (this[k] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNullSafe()
    fun dm(d: String?) = if (d != null && d.length >= 10) "${d.substring(8, 10)}/${d.substring(5, 7)}" else "—"
    val linhas = (dados?.get("linhas") as? kotlinx.serialization.json.JsonArray)?.mapNotNull { it as? kotlinx.serialization.json.JsonObject }.orEmpty()
    Card(modifier = Modifier.fillMaxWidth()) { // v488 (item 11) -- padrão do dashboard, sem a moldura extra
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(androidx.compose.material.icons.Icons.Outlined.DeviceThermostat, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Graus-dia e chuva desde o plantio", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            }
            Text("Soma térmica acumulada desde o plantio (graus-dia) — não é temperatura.", style = MaterialTheme.typography.labelSmall, color = muted)
            if (dados == null) Text("Carregando…", style = MaterialTheme.typography.bodySmall, color = muted)
            else if (linhas.isEmpty()) Text("Nenhum plantio nos últimos 300 dias.", style = MaterialTheme.typography.bodySmall, color = muted)
            linhas.forEach { l ->
                HorizontalDivider()
                val cultura = l.txt("cultura").orEmpty().lowercase().replaceFirstChar { it.uppercase() }
                val diasDado = l.txt("diasComDado")?.toIntOrNull() ?: 0
                val inicio = l.txt("inicioDados")
                val plantio = l.txt("plantio")
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text("Talhão ${exibirTexto(l.txt("talhao").orEmpty())} · ${exibirTexto(cultura)}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("plantio ${dm(plantio)} · ${l.txt("diasDesdePlantio") ?: "—"} dias · base ${l.txt("tBase") ?: "—"} °C", style = MaterialTheme.typography.labelSmall, color = muted)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(if (diasDado > 0) "${l.txt("grausDia")} °C-dia" else "—", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "chuva ${l.txt("chuvaMm") ?: "0"} mm · " + if (l.txt("chuvaFonte") == "pluviometro") "pluviômetro" else "estimada",
                            style = MaterialTheme.typography.labelSmall,
                            color = muted,
                        )
                    }
                }
                if (diasDado == 0) Text("sem histórico ainda", style = MaterialTheme.typography.labelSmall, color = laranja)
                else if (inicio != null && plantio != null && inicio > plantio) Text("desde ${dm(inicio)} (início do registro)", style = MaterialTheme.typography.labelSmall, color = laranja)
            }
        }
    }
}

private fun kotlinx.serialization.json.JsonPrimitive.contentOrNullSafe(): String? = if (this is kotlinx.serialization.json.JsonNull) null else content

@Composable
private fun SprayAlertCard(alerta: kotlinx.serialization.json.JsonObject?, showHeader: Boolean = true) {
    var open by remember { mutableStateOf(!showHeader) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (showHeader) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Air, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    Text("Janela de Pulverização", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    com.bragro.mobile.ui.domain.CantoL(open, onClick = { open = !open })
                }
            }
            if (open) {
                if (alerta == null) {
                    Text(
                        "Não foi possível carregar o alerta agora.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                } else {
                    fun str(key: String) = (alerta[key] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull
                    fun bool(key: String) = (alerta[key] as? kotlinx.serialization.json.JsonPrimitive)?.booleanOrNull
                    val favoravelAgora = bool("favoravelAgora") == true
                    val motivoAgora = str("motivoAgora")
                    val proximaJanela = alerta["proximaJanela"] as? kotlinx.serialization.json.JsonObject
                    val horas = (alerta["horas"] as? kotlinx.serialization.json.JsonArray).orEmpty()

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 10.dp)) {
                        com.bragro.mobile.ui.theme.IconeBalao(if (favoravelAgora) "Vento, chuva e temperatura dentro do limite para pulverizar agora." else "Fora do limite para pulverizar agora" + (motivoAgora?.let { ": $it" } ?: "."), Modifier.padding(end = 6.dp)) {
                            Icon(
                                if (favoravelAgora) Icons.Outlined.CheckCircle else Icons.Outlined.Warning,
                                contentDescription = null,
                                tint = if (favoravelAgora) MaterialTheme.colorScheme.primary else com.bragro.mobile.ui.domain.corAtencao(),
                            )
                        }
                        Text(
                            if (favoravelAgora) "Favorável agora" else "Desfavorável agora",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (!favoravelAgora && motivoAgora != null) {
                        Text("Motivo: $motivoAgora", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                    }
                    if (!favoravelAgora) {
                        val inicio = proximaJanela?.get("inicio")?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull }
                        val fim = proximaJanela?.get("fim")?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull }
                        Text(
                            if (inicio != null && fim != null) "Próxima janela favorável: $inicio às $fim" else "Nenhuma janela favorável em 24h.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    if (horas.isNotEmpty()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            horas.take(12).forEach { h ->
                                val obj = h as? kotlinx.serialization.json.JsonObject
                                val hFavoravel = (obj?.get("favoravel") as? kotlinx.serialization.json.JsonPrimitive)?.booleanOrNull == true
                                val hora = (obj?.get("hora") as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull ?: ""
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            if (hFavoravel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                            shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
                                        )
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(hora.take(2), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary)
                                }
                            }
                        }
                    }
                    Text(
                        "Vento 3–10 km/h, umidade ≥55%, ≤30°C, sem chuva. Não substitui a bula.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
            }
        }
    }
}

// Réplica de fmtWeekdayShortUTC (lib/date-fmt.ts) -- parseia "yyyy-MM-dd" em
// UTC (mesma data em qualquer fuso do aparelho) e formata como abreviação de
// dia da semana em português.
private fun weekdayShortBr(isoDate: String): String {
    return try {
        val parser = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        parser.timeZone = java.util.TimeZone.getTimeZone("UTC")
        val date = parser.parse(isoDate) ?: return isoDate
        val fmt = java.text.SimpleDateFormat("EEE", java.util.Locale("pt", "BR"))
        fmt.timeZone = java.util.TimeZone.getTimeZone("UTC")
        fmt.format(date).removeSuffix(".").replaceFirstChar { it.uppercase() }
    } catch (e: Exception) {
        isoDate
    }
}

/** Espelho genérico do dropdown Período do Financeiro (ver PeriodoDropdown em
 * FinanceiroScreen.kt), aplicado aos demais ~17 módulos: 9 categorias (inclui
 * "Diário") como janela de data PARA TRÁS a partir de hoje + intervalo
 * manual, sobre a 1ª coluna de data do domínio -- mesmo critério de
 * genericPeriodoRange (data-table.tsx). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GenericPeriodoDropdown(
    periodo: PeriodoCategoria?,
    intervalFrom: String,
    intervalTo: String,
    dateLabel: String,
    onPeriodo: (PeriodoCategoria?) -> Unit,
    onInterval: (String, String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    // v285 (mockup v359 item 14) -- datas no formato brasileiro na tela; o filtro segue em AAAA-MM-DD.
    var fromText by remember(intervalFrom) { mutableStateOf(com.bragro.mobile.ui.domain.isoDateToBr(intervalFrom)) }
    var toText by remember(intervalTo) { mutableStateOf(com.bragro.mobile.ui.domain.isoDateToBr(intervalTo)) }
    val hasFilter = periodo != null || intervalFrom.isNotBlank() || intervalTo.isNotBlank()

    // Ganhou rótulo "Período" -- varredura geral pedida pelo usuário
    // ("alguns ícones não receberam rótulos como colunas e períodos,
    // filtros"). Estado ativo continua visível pela cor preenchida.
    // contentAlignment = Center -- BUG real de auditoria ("ainda há ícones
    // que não estão centralizados"): mesmo fix de PeriodoDropdown/
    // BancoDropdown (FinanceiroScreen.kt) e ColumnsPickerButton
    // (ColumnsAndExport.kt) -- Box sem alinhamento explícito jogava o
    // conteúdo pro canto superior-esquerdo em vez do centro da célula.
    Box(contentAlignment = Alignment.Center) {
        // v478 (mockup 11) -- a lista da barra fica aberta para o menu aparecer.
        androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.domain.LocalNaoFecharLista provides true) { LabeledIconButton(
            icon = Icons.Outlined.CalendarMonth,
            label = "Período",
            active = hasFilter,
            // Sem tint proprio -- herda o padrao onSurface (preto/branco) do
            // LabeledIconButton, pedido do usuario ("tire o fundo verde de
            // todos os blocos individuais... coloque fontes e icones
            // branco/preto"). O tint=primary fixo de antes foi removido.
            onClick = { expanded = true },
        ) }
        com.bragro.mobile.ui.theme.MenuSuspenso(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("Todos os períodos") }, onClick = { onPeriodo(null); expanded = false })
            HorizontalDivider()
            PeriodoCategoria.values().forEach { cat ->
                DropdownMenuItem(
                    text = { Text(com.bragro.mobile.ui.domain.exibirTexto(cat.label), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    onClick = { onPeriodo(cat); expanded = false },
                )
            }
            HorizontalDivider()
            // v278 (mockup v335) -- "Aplicar intervalo" vira ✓ verde na linha do intervalo.
            Row(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Ou por intervalo de datas ($dateLabel)",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(1f),
                )
                com.bragro.mobile.ui.domain.SalvarIcone(onClick = { onInterval(com.bragro.mobile.ui.domain.brDateToIso(fromText.trim()), com.bragro.mobile.ui.domain.brDateToIso(toText.trim())); expanded = false }, descricao = "Aplicar intervalo")
            }
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                OutlinedTextField(
                    value = fromText,
                    onValueChange = { fromText = it },
                    label = { Text("De") },
                    placeholder = { Text("dd/mm/aaaa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = toText,
                    onValueChange = { toText = it },
                    label = { Text("Até") },
                    placeholder = { Text("dd/mm/aaaa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
            }
        }
    }
}

/** Uma linha do bloco "Filtros" -- um dropdown de coluna (Local/Categoria/
 * Safra etc.), espelho do <Select> por coluna do site (filterableSelectCols
 * em data-table.tsx). Opções vêm dos valores distintos já presentes nos
 * registros carregados (sem chamada de rede extra). */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ColumnFilterRow(
    col: com.bragro.mobile.data.model.ColumnConfig,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // v263 (mockup v262) -- lista suspensa no padrão dos campos (nome em
    // cima, linha embaixo com o cantinho à direita).
    com.bragro.mobile.ui.theme.SearchableDropdownField(
        value = selected,
        label = col.label,
        options = remember(options) { options.map { it to it } },
        onSelect = onSelect,
        modifier = modifier.padding(bottom = 8.dp),
        placeholder = "Todos",
        emptyOptionLabel = "Todos",
    )
}

/** Ícone de cada módulo "linkado" (Cobranças/NFS-e) no alternador -- só
 * esses dois ids existem hoje (ver BRAgroNavHost.kt), cada um com um ícone
 * bem distinto do outro pra não confundir. */
private fun linkedDomainIcon(domainId: String) = when (domainId) {
    "cobrancas" -> Icons.Outlined.Receipt
    "nfse" -> Icons.Outlined.Description
    else -> Icons.Outlined.Description
}

private val PRIORIDADES_COTACAO = listOf(
    Triple("preco", "Só preço", "Ganha a proposta mais barata."),
    Triple("preco60", "Preço (60/40)", "Preço pesa 60% e prazo 40% (padrão)."),
    Triple("equilibrado", "Equilibrado (50/50)", "Preço e prazo pesam igual."),
    Triple("prazo60", "Prazo (60/40)", "Prazo pesa 60% e preço 40%."),
    Triple("prazo", "Só prazo", "Ganha quem entrega mais rápido."),
)

/** v1.6.1 (mockup v102, item 4) -- mesma escolha da plataforma (botão Prioridade). */
@Composable
fun PrioridadeCotacaoDialog(onDismiss: () -> Unit, onSalvo: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var atual by remember { mutableStateOf<String?>(null) }
    var salvando by remember { mutableStateOf<String?>(null) }
    val primaria = MaterialTheme.colorScheme.primary
    LaunchedEffect(Unit) {
        val r = com.bragro.mobile.data.repo.ModuleActionsRepository(context).run("cotacao-prioridade")
        atual = (r?.get("prioridade") as? kotlinx.serialization.json.JsonPrimitive)?.content ?: "preco60"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        // v285 (mockup v359 item 15) -- "Fechar" virou ✕ no topo; frase no ⓘ; a atual sem fundo, com traço verde.
        title = { TituloJanela("Prioridade", onFechar = onDismiss, dica = "Escolha o que pesa mais na melhor proposta.") },
        text = {
            // v580 (mockup aprovado, tela 38) -- blocos iguais aos da plataforma; o escolhido em verde claro com ✓.
            Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PRIORIDADES_COTACAO.forEach { (v, l, d) ->
                    val sel = atual == v
                    val forma = RoundedCornerShape(10.dp)
                    val (corT, fundo) = if (sel) com.bragro.mobile.ui.theme.corEscolhido() else MaterialTheme.colorScheme.onSurface to com.bragro.mobile.ui.theme.blocoCor()
                    Row(
                        Modifier.fillMaxWidth().then(com.bragro.mobile.ui.theme.haloBloco(forma, if (sel) 0 else -1)).clip(forma).background(fundo)
                            .clickable(enabled = salvando == null) {
                                salvando = v
                                scope.launch {
                                    val r = com.bragro.mobile.data.repo.ModuleActionsRepository(context).run("cotacao-prioridade", item = v)
                                    salvando = null
                                    if (r != null) {
                                        atual = v
                                        android.widget.Toast.makeText(context, "Prioridade salva. Cotações recalculadas.", android.widget.Toast.LENGTH_SHORT).show()
                                        onSalvo()
                                    }
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(l, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = corT)
                            Text(d, fontSize = 12.5.sp, color = if (sel) corT else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (salvando == v) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        else if (sel) IconeNegrito(Icons.Outlined.CheckCircle, contentDescription = "Escolhida", tint = corT, size = 20.dp)
                    }
                }
            }
        },
        confirmButton = {},
    )
}

/** v580 (tela 39) -- peso do preço na prioridade escolhida (o número verde do ícone). */
private fun pesoPrioridade(v: String?): String = when (v) { "preco" -> "100"; "preco60" -> "60"; "equilibrado" -> "50"; "prazo60" -> "40"; "prazo" -> "0"; else -> "" }

/** v580 (tela 39) -- ícone Prioridade com o peso do preço em verde ao lado (sem fundo). */
@Composable
fun PrioridadeCotacaoAtalho(recarga: Int = 0, onValor: (String?) -> Unit = {}, onClick: () -> Unit) {
    val context = LocalContext.current.applicationContext
    var atual by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(recarga) {
        val r = com.bragro.mobile.data.repo.ModuleActionsRepository(context).run("cotacao-prioridade")
        atual = (r?.get("prioridade") as? kotlinx.serialization.json.JsonPrimitive)?.content ?: atual
        onValor(atual)
    }
    Row(Modifier.heightIn(min = 40.dp).clickable { onClick() }.padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconeNegrito(Icons.Outlined.Tune, contentDescription = "Prioridade da melhor proposta", tint = MaterialTheme.colorScheme.onSurface, size = 21.dp)
        val p = pesoPrioridade(atual)
        if (p.isNotEmpty()) Text(p, fontSize = 11.sp, lineHeight = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false, modifier = Modifier.padding(bottom = 14.dp))
    }
}

private fun conteudoNulo(domainId: String) = domainId != "financeiro"


/** v452 (mockups v449/v453 aprovados) -- 🕘 Histórico do lançamento (janela "Ver"). */
/** v491 -- limite de campos da janela Ver antes do "Ver mais" (igual à plataforma). */
private const val LIMITE_VIEW = 15

@Composable
private fun HistoricoLancamento(domainId: String, recordId: String) {
    val context = LocalContext.current
    // v491 (plataforma v544) -- abre pelo ícone 🕘 da linha do título; aqui só a lista.
    val aberto = true
    var itens by remember(recordId) { mutableStateOf<List<com.bragro.mobile.data.model.HistoricoItem>?>(null) }
    var carregou by remember(recordId) { mutableStateOf(false) }
    LaunchedEffect(aberto) {
        if (aberto && !carregou) {
            itens = com.bragro.mobile.data.repo.AuditInfoRepository(context).historico(domainId, recordId)
            carregou = true
        }
    }
    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Text(
            "Histórico",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 4.dp),
        )
        if (aberto) {
            val lista = itens
            when {
                !carregou -> Text("Carregando…", style = MaterialTheme.typography.bodySmall)
                lista == null -> Text("Sem conexão para ver o histórico.", style = MaterialTheme.typography.bodySmall)
                lista.isEmpty() -> Text("Sem alterações registradas.", style = MaterialTheme.typography.bodySmall)
                else -> lista.forEach { h ->
                    val quando = runCatching {
                        val iso = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US).apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
                        java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale("pt", "BR")).format(iso.parse(h.em.take(19))!!)
                    }.getOrDefault(h.em.take(10))
                    val mud = h.mudancas.joinToString(" · ") { "${it.campo} ${it.antes} → ${it.depois}" }
                    Text(
                        "$quando · ${h.quem} · ${h.acao}" + if (mud.isNotBlank()) " — $mud" else "",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 3.dp),
                    )
                }
            }
        }
    }
}

/** v580 -- título do bloco de um lançamento, por módulo (e os campos que ele já mostra). */
private fun tituloDoRegistro(domainId: String, r: Map<String, String?>): Pair<String, Set<String>> {
    fun v(k: String) = r[k]?.trim()?.takeIf { it.isNotBlank() }
    fun data(k: String) = v(k)?.let { isoDateToBr(isoDateOnly(it)) }
    fun de(vararg ks: String): Pair<String, Set<String>>? = ks.firstNotNullOfOrNull { k -> v(k)?.let { exibirTexto(it, true) to setOf(k) } }
    val achado: Pair<String, Set<String>>? = when (domainId) {
        "romaneios" -> v("noRomaneio")?.let { "Romaneio $it" to setOf("noRomaneio") }
        "colheita" -> de("talhao") ?: data("dataInicio")?.let { i -> data("dataFim")?.takeIf { it != i }?.let { "$i a $it" to setOf("dataInicio", "dataFim") } ?: (i to setOf("dataInicio")) }
        "pedidos" -> de("item")
        "safra" -> v("os")?.let { "O.S. $it" to setOf("os") } ?: de("item", "operacao")
        "estoque", "controleinterno" -> de("item", "categoria")
        "planejamentosafra" -> de("local")
        "cotacoesfornecedores" -> de("fornecedor", "item")
        "contratos" -> de("descricao", "contraparte", "tipo")
        "inventario" -> de("descricao", "tipo", "categoria")
        "frota" -> v("os")?.let { o -> ("O.S. $o" + (v("frota")?.let { " · " + exibirTexto(it, true) } ?: "")) to setOf("os", "frota") } ?: de("frota", "operacao")
        "rh" -> de("colaborador")
        "receituarios" -> de("produto")
        "pragas" -> de("alvo")
        "caixainterno" -> de("historico", "categoria")
        "cobrancas" -> de("descricao", "cliente")
        "nfse" -> de("descricaoServico", "tomador")
        "pecuaria" -> de("identificacao", "lote", "operacao")
        "pastagem" -> de("piquete", "local")
        "maodeobra" -> de("pessoa", "tarefa")
        "financeiro" -> de("entidade", "categoria")
        else -> null
    }
    return achado ?: data("data")?.let { it to setOf("data") } ?: ("Lançamento" to emptySet())
}

private val UNIDADE_NO_NOME = Regex("\\s*\\(([^)]*)\\)$")
private val UNIDADES = mapOf("kg" to "kg", "ha" to "ha", "%" to "%", "sc" to "sc", "sc/ha" to "sc/ha", "ton" to "t", "t" to "t", "toneladas" to "t", "sacas" to "sc", "km" to "km", "mm" to "mm", "m" to "m", "°c" to "°C", "km/h" to "km/h", "dias" to "dias", "l" to "L", "h" to "h")

/** Nome do campo sem a unidade; a unidade vai para junto do valor (Peso bruto = 61.235 kg). */
private val LIQUIDOS = mapOf("liquidoKg" to "Líquido (kg)", "liquidoSc" to "Líquido (sacas)", "liquidoTon" to "Líquido (toneladas)")
private fun nomeEUnidade(col: com.bragro.mobile.data.model.ColumnConfig): Pair<String, String?> {
    val m = UNIDADE_NO_NOME.find(col.label) ?: return col.label to null
    val u = m.groupValues[1].trim().lowercase()
    val nome = col.label.substring(0, m.range.first)
    if (u == "r$") return nome to null
    // v586 -- "Líquido" existe em kg, sacas e toneladas: o nome diz qual é.
    LIQUIDOS[col.key]?.let { n -> UNIDADES[u]?.let { un -> return n to un } }
    val un = UNIDADES[u] ?: return col.label to null
    return if (col.type == "number") nome to un else col.label to null
}

private fun textoDoCampo(col: com.bragro.mobile.data.model.ColumnConfig, v: String, un: String?): String =
    (if (col.money) formatMoneyValue(v) else displayValueLista(col.key, v, col.type)) + (if (un != null) (if (un == "%") "%" else " $un") else "")

/** v585 (regra geral, item 8) -- cor que depende do lançamento, não só do nome do campo. */
private fun tomDoCampo(col: com.bragro.mobile.data.model.ColumnConfig, record: Map<String, String?>, domainId: String): Int? {
    val v = record[col.key].orEmpty()
    if (v.isBlank()) return null
    if (domainId == "clima" && col.key == "umidade") return tomDaUmidadeDoAr(v)
    if (col.key in setOf("saldo", "saldoFinal", "saldoPedido")) return when (statusTone(record["status"].orEmpty())) { Tone.GOOD -> 0; Tone.WARN -> 1; Tone.BAD -> 2; null -> null }
    return null
}

/** v585 -- situação dos módulos sem coluna de status. */
private fun situacaoSemStatus(domainId: String, r: Map<String, String?>): Pair<String, Int>? {
    fun n(k: String) = r[k]?.replace(",", ".")?.toDoubleOrNull()
    fun de(k: String, prefixo: String = ""): Pair<String, Int>? = r[k]?.trim()?.takeIf { it.isNotEmpty() }?.let { t ->
        val limpo = exibirTexto(t).let { if (it.equals("Prox venc", ignoreCase = true)) "Vence em breve" else it }
        (prefixo + if (prefixo.isEmpty()) limpo else limpo.replaceFirstChar { it.lowercase() }) to (when (statusTone(t)) { Tone.GOOD -> 0; Tone.WARN -> 1; Tone.BAD -> 2; null -> 3 })
    }
    return when (domainId) {
        "clima" -> situacaoDoClima(n("tempMinC"), n("tempMaxC"))
        "romaneios" -> de("statusFrete").let { if (it != null && !it.first.contains("frete", ignoreCase = true)) "Frete " + it.first.replaceFirstChar { c -> c.lowercase() } to it.second else it }
        "planejamentosafra" -> de("statusOrcamento")
        "inventario" -> de("statusSeguro", "Seguro ")
        "cotacoesfornecedores" -> if (r["melhorOpcao"]?.trim()?.uppercase() in setOf("SIM", "TRUE")) "Melhor opção" to 0 else null
        else -> null
    }
}

/** v580 -- um campo: nome pequeno em cima, valor em negrito embaixo; situação em ícone (tocar mostra o texto). */
/** v587 (paleta aprovada) -- cor do bloco de cada informação, pela situação ou pelo valor. */
@Composable
private fun tomDaCelula(col: com.bragro.mobile.data.model.ColumnConfig, record: Map<String, String?>, domainId: String, destaque: Boolean): Int {
    val v = record[col.key].orEmpty()
    if (isStatusLikeColumn(col.key) || (domainId == "inventario" && col.key == "estado"))
        return when (statusTone(displayValueFor(col.key, v, col.type))) { Tone.GOOD -> 0; Tone.WARN -> 1; Tone.BAD -> 2; null -> -1 }
    if (isVencidoCampo(col.key, v, record["status"])) return 2
    if (prazoResolvido(col.key, record["status"])) return -1
    tomDoCampo(col, record, domainId)?.let { return it }
    if (destaque) return 0
    val (nome, un) = nomeEUnidade(col)
    return tomDaCor(corDoValor(nome, textoDoCampo(col, v, un))) ?: -1
}

@Composable
private fun CampoRegistro(col: com.bragro.mobile.data.model.ColumnConfig, record: Map<String, String?>, domainId: String, modifier: Modifier = Modifier, destaque: Boolean = false) {
    val v = record[col.key].orEmpty()
    val (nome, un) = nomeEUnidade(col)
    val status = isStatusLikeColumn(col.key) || (domainId == "inventario" && col.key == "estado")
    val melhor = domainId == "cotacoesfornecedores" && (col.key == "avaliacao" || col.key == "melhorOpcao")
    if (status || melhor) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp), horizontalAlignment = Alignment.End) { // v588 -- valor à direita
            Text(rotuloEtiqueta(col.key, nome) ?: nome, modifier = Modifier.fillMaxWidth(), fontSize = 11.5.sp, lineHeight = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (melhor) { if (col.key == "avaliacao") CotacaoAvaliacaoBadge(v) else CotacaoMelhorOpcaoBadge(v) }
            else StatusPalavra(displayValueFor(col.key, v, col.type))
        }
        return
    }
    val texto = textoDoCampo(col, v, un)
    NomeValor(nome, texto, modifier, if (isVencidoCampo(col.key, v, record["status"])) corAtencao() else if (prazoResolvido(col.key, record["status"])) MaterialTheme.colorScheme.onSurface else tomDoCampo(col, record, domainId)?.let { corStatus(it) } ?: if (destaque) corStatus(0) else Color.Unspecified)
}

/** v584 (mockup aprovado, item 5) -- situação = ícone + palavra na cor dela; no título muito comprido fica só o ícone (tocar mostra o nome). */
@Composable
private fun StatusPalavra(texto: String, ocupado: Int = 0) {
    val limpo = exibirTexto(texto.replace(Regex("[⚠\uFE0F]"), "").trim()).let { if (it.equals("Prox venc", ignoreCase = true)) "Vence em breve" else it }
    if (limpo.isBlank() || limpo == "—" || ocupado + limpo.length > 28) { StatusSoIcone(texto); return }
    val tom = when (statusTone(texto)) { Tone.GOOD -> 0; Tone.WARN -> 1; Tone.BAD -> 2; null -> 3 }
    Etiqueta(limpo, tom) // v590 -- etiqueta cheia
}

@Composable
private fun StatusSoIcone(texto: String) {
    val limpo = exibirTexto(texto.replace(Regex("[⚠\uFE0F]"), "").trim())
    val tom = when (statusTone(texto)) { Tone.GOOD -> 0; Tone.WARN -> 1; Tone.BAD -> 2; null -> 3 }
    com.bragro.mobile.ui.theme.IconeBalao(limpo) { IconeStatus(tom, size = 18.dp, descricao = limpo) }
}

/** v580 (mockup aprovado, telas 14, 18, 46, 48 e 50) -- lançamento: título, situação e campos em duas colunas. v590 -- tocar
 * abre a janela do registro, onde ficam Editar, Duplicar e Excluir. */
@Composable
private fun CartaoRegistro(
    domainId: String,
    record: Map<String, String?>,
    colunas: List<com.bragro.mobile.data.model.ColumnConfig>,
    interno: Boolean,
    aberto: Boolean,
    onAbrir: () -> Unit,
    editado: String?,
    extras: @Composable () -> Unit = {},
) {
    val (titulo, usados) = remember(record, domainId) { tituloDoRegistro(domainId, record) }
    val planejamento = domainId == "planejamentosafra"
    val colStatus = colunas.firstOrNull { it.key == "status" }
    val chaveMedida = if (interno) null else medidaDoModulo(domainId, colunas)?.key?.takeIf { it !in usados && painelNum(record[it]) != 0.0 }
    val campos = colunas.filter { it.key != chaveMedida && it.key !in usados && it !== colStatus && !(planejamento && it.key in setOf("variacaoCusto", "statusOrcamento")) }
    // v590 (mockup aprovado) -- o valor principal desce para a faixa colorida.
    val medida = if (interno) null else medidaDoModulo(domainId, colunas)?.takeIf { it.key !in usados && painelNum(record[it.key]) != 0.0 }
    val mostrar = if (aberto) campos else campos.take(4)
    val barras = mostrar.filter { domainProgressCellInfo(domainId, it.key, record) != null }
    val longos = mostrar.filter { it !in barras && (it.type == "textarea" || record[it.key].orEmpty().length > 26) }
    val curtos = mostrar.filter { it !in barras && it !in longos }
    val corpo: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (domainId == "rh") record["id"]?.let { FotoColaborador(it, mini = true) }
            TituloBloco(titulo, Modifier.weight(1f), tamanho = if (interno) 14f else 15f) {
                if (colStatus != null) StatusPalavra(displayValueFor("status", record["status"].orEmpty(), colStatus.type), ocupado = titulo.length)
                extras()
                if (colStatus == null) situacaoSemStatus(domainId, record)?.takeIf { titulo.length + it.first.length < 30 }?.let { (t, tom) ->
                    if (tom == 3) SeloIcone(t, "neutro") else SituacaoTexto(t, tom, if (tom == 0) Icons.Outlined.CheckCircle else if (tom == 1) Icons.Outlined.Schedule else Icons.Outlined.WarningAmber)
                }
            }
        }
        // v586 (mockup aprovado, item 1, regra geral) -- cada dado no seu bloco, também dentro de outro bloco.
        curtos.chunked(2).forEach { par ->
            Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                par.forEach { c ->
                    Box(Modifier.weight(1f)) { BlocoInterno(modifier = Modifier.fillMaxHeight(), recuo = 10.dp, tom = tomDaCelula(c, record, domainId, false)) { CampoRegistro(c, record, domainId, Modifier.fillMaxWidth(), false) } }
                }
            }
        }
        longos.forEach { c -> BlocoInterno(recuo = 10.dp, tom = tomDaCelula(c, record, domainId, false)) { CampoRegistro(c, record, domainId, Modifier.fillMaxWidth()) } }
        val orcamento = if (planejamento && aberto) record["statusOrcamento"]?.takeIf { it.isNotBlank() } else null
        if (barras.isNotEmpty() || orcamento != null) {
            val conteudoBarras: @Composable () -> Unit = {
                barras.forEach { c -> DomainProgressCell(c.label, domainProgressCellInfo(domainId, c.key, record)!!) }
                if (orcamento != null) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Orçamento", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    StatusPalavra(orcamento)
                    record["variacaoCusto"]?.takeIf { it.isNotBlank() }?.let { Text(displayValueFor("variacaoCusto", it, null), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = corStatus(if (statusTone(orcamento) == Tone.GOOD) 0 else 2)) }
                }
            }
            BlocoInterno { conteudoBarras() }
        }
        if (aberto && editado != null) Text(editado, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (interno) BlocoInterno(onClick = onAbrir, conteudo = corpo)
    else Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().clickable(onClickLabel = "Abrir registro") { onAbrir() }.padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = corpo)
        if (medida != null) FaixaValor(medida.label.replace(Regex("\\s*\\(R\\$\\)"), ""), displayValueFor(medida.key, record[medida.key].orEmpty(), medida.type).let { if (medida.money) formatMoneyValue(record[medida.key].orEmpty()) else it }, atencao = colStatus != null && statusPendente(record["status"]), onClick = onAbrir)
    }
}

/** v580 (telas 10 e 53) -- um campo da janela de detalhe: bloco interno; automático = verde com o raio. */
@Composable
private fun CampoVer(col: com.bragro.mobile.data.model.ColumnConfig, record: Map<String, String?>, domainId: String, modifier: Modifier = Modifier) {
    val progresso = domainProgressCellInfo(domainId, col.key, record)
    if (progresso != null) { BlocoInterno(modifier, recuo = 10.dp, tom = -1) { DomainProgressCell(col.label, progresso) }; return }
    if (!col.computed) { BlocoInterno(modifier, recuo = 10.dp, tom = tomDaCelula(col, record, domainId, false)) { CampoRegistro(col, record, domainId, Modifier.fillMaxWidth()) }; return }
    val forma = RoundedCornerShape(9.dp)
    Row(
        modifier.then(com.bragro.mobile.ui.theme.haloBloco(forma)).background(com.bragro.mobile.ui.theme.corDoNivel(maxOf(1, com.bragro.mobile.ui.theme.LocalNivelBloco.current)), forma).padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CampoRegistro(col, record, domainId, Modifier.weight(1f))
        com.bragro.mobile.ui.theme.IconeBalao("Calculado automaticamente") { IconeNegrito(Icons.Outlined.Bolt, contentDescription = "Automático", tint = MaterialTheme.colorScheme.primary, size = 15.dp) }
    }
}

/** v580 -- campos da janela de detalhe em blocos internos: 2 por linha; texto longo na linha inteira. */
@Composable
fun CamposVerBlocos(campos: List<com.bragro.mobile.data.model.ColumnConfig>, record: Map<String, String?>, domainId: String) {
    val linhas = mutableListOf<List<com.bragro.mobile.data.model.ColumnConfig>>()
    var pendente: com.bragro.mobile.data.model.ColumnConfig? = null
    campos.forEach { c ->
        val p = pendente
        if ((record[c.key]?.length ?: 0) > 22) linhas.add(listOf(c))
        else if (p == null) pendente = c
        else { linhas.add(listOf(p, c)); pendente = null }
    }
    pendente?.let { linhas.add(listOf(it)) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        linhas.forEach { par ->
            Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                par.forEach { col -> CampoVer(col, record, domainId, Modifier.weight(1f).fillMaxHeight()) }
            }
        }
    }
}

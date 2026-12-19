package com.bragro.mobile.ui.drone

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowDown
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowUp
import androidx.compose.material.icons.outlined.Refresh
import android.app.Application
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FlightTakeoff
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import androidx.compose.material3.Button
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.local.LookupEntity
import com.bragro.mobile.data.model.DroneRecordDto
import com.bragro.mobile.data.model.ProviderIntegrationDto
import com.bragro.mobile.data.repo.ConfigRepository
import com.bragro.mobile.data.repo.DroneRepository
import com.bragro.mobile.data.repo.DroneUploadRepository
import com.bragro.mobile.data.repo.IntegrationModule
import com.bragro.mobile.data.repo.ProviderIntegrationRepository
import com.bragro.mobile.ui.domain.IntegrationBusy
import com.bragro.mobile.ui.domain.ProviderIntegrationCard
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

// Tipos de captura (mesmo enum DroneCaptureType do Prisma) com rótulo
// amigável em pt-BR -- o servidor só aceita as chaves em MAIÚSCULO. Ordem
// alfabética pelo rótulo (pedido do usuário: "coloque todas as listas
// suspensas em ordem alfabética") -- mesma ordem de chaves usada no site
// (ver TIPOS_CAPTURA em drone/page.tsx).
private val TIPOS_CAPTURA = listOf(
    "APLICACAO_PULVERIZACAO" to "Aplicação/pulverização",
    "FOTO_AEREA" to "Foto aérea",
    "MAPEAMENTO_ORTOMOSAICO" to "Mapeamento ortomosaico",
    "NDVI_MULTIESPECTRAL" to "NDVI multiespectral",
    "OUTRO" to "Outro",
    "VIDEO" to "Vídeo",
)

private fun todayBr(): String = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(java.util.Date())

private fun brDateToIsoOrNull(br: String): String? {
    val m = Regex("^(\\d{2})/(\\d{2})/(\\d{4})$").find(br.trim()) ?: return null
    val (d, mo, y) = m.destructured
    return "$y-$mo-$d"
}

class DroneViewModel(app: Application) : AndroidViewModel(app) {
    private val configRepository = ConfigRepository(app)
    private val droneRepository = DroneRepository(app)
    private val uploadRepository = DroneUploadRepository(app)
    // Card "Acesso automático via prestadora de serviço" (Task #341/#54) --
    // ver ProviderIntegrationRepository.kt/ProviderIntegrationCard.kt.
    private val integrationRepository = ProviderIntegrationRepository(app, IntegrationModule.DRONE)

    var records = mutableStateOf<List<DroneRecordDto>>(emptyList())
        private set
    var loading = mutableStateOf(false)
        private set
    var talhoes = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var saving = mutableStateOf(false)
        private set
    var errorMessage = mutableStateOf<String?>(null)
        private set
    var integration = mutableStateOf<ProviderIntegrationDto?>(null)
        private set
    var integrationBusy = mutableStateOf<IntegrationBusy?>(null)
        private set
    var integrationMessage = mutableStateOf<String?>(null)
        private set

    fun load() {
        loading.value = true
        viewModelScope.launch {
            talhoes.value = configRepository.lookupsByCategory("talhoes")
            records.value = droneRepository.list()
            loading.value = false
        }
        viewModelScope.launch { integration.value = integrationRepository.get() }
    }

    fun saveIntegration(provedor: String, apiKey: String) {
        integrationBusy.value = IntegrationBusy.SALVANDO
        integrationMessage.value = null
        viewModelScope.launch {
            val ok = integrationRepository.save(provedor, apiKey)
            integrationMessage.value = if (ok) "Credencial salva." else "Falha ao salvar. Confira a conexão."
            if (ok) integration.value = integrationRepository.get()
            integrationBusy.value = null
        }
    }

    fun disconnectIntegration() {
        integrationBusy.value = IntegrationBusy.DESCONECTANDO
        integrationMessage.value = null
        viewModelScope.launch {
            val ok = integrationRepository.disconnect()
            if (ok) {
                integration.value = integrationRepository.get()
                integrationMessage.value = "Integração desconectada."
            } else {
                integrationMessage.value = "Falha ao desconectar. Confira a conexão."
            }
            integrationBusy.value = null
        }
    }

    fun syncIntegration() {
        integrationBusy.value = IntegrationBusy.SINCRONIZANDO
        integrationMessage.value = null
        viewModelScope.launch {
            val result = integrationRepository.sync()
            integrationMessage.value = result.mensagem
            integration.value = integrationRepository.get()
            integrationBusy.value = null
        }
    }

    fun submit(
        dataBr: String, talhao: String?, tipoCaptura: String, piloto: String?,
        altitude: String, areaCoberta: String, observacoes: String?,
        fileBytes: ByteArray, fileName: String, mimeType: String,
        onDone: (Boolean) -> Unit,
    ) {
        val iso = brDateToIsoOrNull(dataBr)
        if (iso == null) {
            errorMessage.value = "Data inválida. Use DD/MM/AAAA."
            onDone(false)
            return
        }
        saving.value = true
        errorMessage.value = null
        viewModelScope.launch {
            val uploaded = uploadRepository.upload(fileBytes, fileName, mimeType, talhao)
            if (uploaded == null) {
                saving.value = false
                errorMessage.value = "Falha ao subir o arquivo. Confira a conexão."
                onDone(false)
                return@launch
            }
            val result = droneRepository.create(
                data = "${iso}T00:00:00.000Z",
                talhao = talhao,
                tipoCaptura = tipoCaptura,
                piloto = piloto?.takeIf { it.isNotBlank() },
                altitude = altitude.toDoubleOrNull(),
                areaCoberta = areaCoberta.toDoubleOrNull(),
                observacoes = observacoes?.takeIf { it.isNotBlank() },
                storagePath = uploaded.storagePath,
                publicUrl = uploaded.publicUrl,
                fileSizeBytes = uploaded.fileSizeBytes,
            )
            saving.value = false
            result.onSuccess {
                records.value = listOf(it) + records.value
                onDone(true)
            }.onFailure {
                errorMessage.value = it.message ?: "Falha ao salvar registro."
                onDone(false)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DroneScreen(onBack: () -> Unit, viewModel: DroneViewModel = viewModel()) {
    LaunchedEffect(Unit) { viewModel.load() }
    val records by viewModel.records
    val loading by viewModel.loading
    val talhoes by viewModel.talhoes
    val saving by viewModel.saving
    val error by viewModel.errorMessage
    val integration by viewModel.integration
    val integrationBusy by viewModel.integrationBusy
    val integrationMessage by viewModel.integrationMessage
    var showNovo by remember { mutableStateOf(false) }
    var showPrestadora by remember { mutableStateOf(false) }
    var tipoFiltro by remember { mutableStateOf<String?>(null) }
    var tipoMenu by remember { mutableStateOf(false) }
    var lancAberto by remember { mutableStateOf(true) } // v471 (mockup v502, a) -- registros já aparecem
    val context = LocalContext.current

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
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text("Drone", color = MaterialTheme.colorScheme.onSurface)
                            com.bragro.mobile.ui.theme.DicaInfo("Voos e capturas, até 50 MB.") // v275 (mockup v330)
                        }
                    }
                
                    }
                } },
                // Ícone de nuvem (armazenamento) -- faltava neste módulo,
                // achado de auditoria ("veja se há algum módulo ainda sem a
                // nuvem"). Mesmo padrão simples usado em Operações.
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    androidx.compose.foundation.layout.Column { androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp)); com.bragro.mobile.ui.domain.NovoIconeTopo(com.bragro.mobile.ui.domain.IconesVazados.FlightTakeoff, "Novo voo", onClick = { showNovo = true }) }
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        /* v275 (mockup v331) -- sem casinha na página inicial do módulo */
                    }
                } },
            )
        },
        // Botão flutuante removido (pedido do usuário) -- "+ Voo" fica em Ações.
    ) { padding ->
        // Padrão da plataforma: Painel de monitoramento + Ações (Tipo,
        // Prestadora, + Voo) + REGISTROS em cards. A prestadora abre numa
        // janela (antes ocupava o topo da tela).
        val filtrados = if (tipoFiltro == null) records else records.filter { it.tipoCaptura == tipoFiltro }
        val area = records.sumOf { it.areaCoberta ?: 0.0 }
        val porTipo = records.groupingBy { it.tipoCaptura }.eachCount()
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(28.dp, 4.dp, 28.dp, 80.dp) /* v469 -- margens padrão */,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            run {
                item(key = "painel") {
                    val fotosVideos = (porTipo["FOTO_AEREA"] ?: 0) + (porTipo["VIDEO"] ?: 0)
                    com.bragro.mobile.ui.domain.PainelMonitoramento(
                        com.bragro.mobile.ui.domain.PainelModulo(
                            titulo = "Drone",
                            subtitulo = "${records.size} voo(s) · ${records.mapNotNull { it.talhao?.takeIf { t -> t.isNotBlank() } }.toSet().size} talhão(ões)",
                            kpis = listOf(
                                com.bragro.mobile.ui.domain.PainelKpi("Voos", records.size.toDouble(), "numero", null, "registrados", "Registros"),
                                com.bragro.mobile.ui.domain.PainelKpi("Área coberta", area, "numero", "ha", "soma dos voos", "Registros"),
                                com.bragro.mobile.ui.domain.PainelKpi("NDVI", (porTipo["NDVI_MULTIESPECTRAL"] ?: 0).toDouble(), "numero", null, "multiespectral", "Ver NDVI"),
                                com.bragro.mobile.ui.domain.PainelKpi("Ortomosaicos", (porTipo["MAPEAMENTO_ORTOMOSAICO"] ?: 0).toDouble(), "numero", null, "mapeamentos", "Ver ortomosaicos"),
                                com.bragro.mobile.ui.domain.PainelKpi("Fotos e vídeos", fotosVideos.toDouble(), "numero", null, "capturas", "Registros"),
                            ),
                            barras = emptyList(),
                        ),
                        kpiAtivo = when (tipoFiltro) {
                            "NDVI_MULTIESPECTRAL" -> "NDVI"
                            "MAPEAMENTO_ORTOMOSAICO" -> "Ortomosaicos"
                            else -> null
                        },
                        onKpi = { k ->
                            tipoFiltro = when (k.label) {
                                "NDVI" -> if (tipoFiltro == "NDVI_MULTIESPECTRAL") null else "NDVI_MULTIESPECTRAL"
                                "Ortomosaicos" -> if (tipoFiltro == "MAPEAMENTO_ORTOMOSAICO") null else "MAPEAMENTO_ORTOMOSAICO"
                                else -> null
                            }
                            lancAberto = true
                        },
                    )
                }
            }
            item(key = "acoes") {
                // v14: abas Dados / Operações / Arquivos, iguais aos outros módulos.
                com.bragro.mobile.ui.domain.AcoesEmAbas(
                    dados = {
                        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                            com.bragro.mobile.ui.domain.LabeledIconButton(
                                icon = com.bragro.mobile.ui.domain.IconesVazados.FilterAlt,
                                label = tipoFiltro?.let { t -> TIPOS_CAPTURA.firstOrNull { it.first == t }?.second } ?: "Tipo",
                                active = tipoFiltro != null,
                                onClick = { tipoMenu = true },
                            )
                            com.bragro.mobile.ui.theme.MenuSuspenso(expanded = tipoMenu, onDismissRequest = { tipoMenu = false }) {
                                androidx.compose.material3.DropdownMenuItem(text = { Text("Todos os tipos") }, onClick = { tipoFiltro = null; tipoMenu = false })
                                TIPOS_CAPTURA.forEach { (v, rotulo) ->
                                    androidx.compose.material3.DropdownMenuItem(text = { Text(com.bragro.mobile.ui.domain.exibirTexto(rotulo)) }, onClick = { tipoFiltro = v; tipoMenu = false; lancAberto = true })
                                }
                            }
                        }
                        com.bragro.mobile.ui.domain.LabeledIconButton(
                            icon = com.bragro.mobile.ui.domain.IconesVazados.ViewList,
                            label = "Registros",
                            active = lancAberto,
                            onClick = { lancAberto = !lancAberto },
                        )
                    },
                    operacoes = {
                        com.bragro.mobile.ui.domain.LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconesVazados.OfflineBolt, label = "Prestadora", active = integration != null, onClick = { showPrestadora = true })
                        com.bragro.mobile.ui.domain.LabeledIconButton(icon = Icons.Outlined.Refresh, label = "Atualizar", loading = loading, onClick = { viewModel.load() })
                        com.bragro.mobile.ui.domain.NuvemButton()
                    },
                    arquivos = {
                        com.bragro.mobile.ui.domain.ExportarMenu {
                        com.bragro.mobile.ui.domain.ArquivosTabela("Drone", listOf("Data", "Talhão", "Tipo", "Piloto", "Altitude (m)", "Área (ha)", "Observações")) {
                            filtrados.map { r ->
                                listOf(
                                    com.bragro.mobile.ui.domain.isoDateToBr(r.data.take(10)), r.talhao.orEmpty(),
                                    TIPOS_CAPTURA.firstOrNull { it.first == r.tipoCaptura }?.second ?: r.tipoCaptura,
                                    r.piloto.orEmpty(), r.altitude?.toString().orEmpty(), r.areaCoberta?.toString().orEmpty(), r.observacoes.orEmpty(),
                                )
                            }
                        }
                        }
                    },
                )
            }
            item(key = "lanc-header") {
                com.bragro.mobile.ui.domain.CabecalhoLancamentos(
                    total = filtrados.size,
                    aberto = lancAberto,
                    extra = if (filtrados.size != records.size) "de ${records.size}" else null,
                ) { lancAberto = !lancAberto }
            }
            when {
                loading -> item { CircularProgressIndicator(modifier = Modifier.padding(top = 24.dp)) }
                records.isEmpty() -> {} // v278 (mockup v337) -- sem texto de lista vazia
                lancAberto -> items(filtrados, key = { it.id }) { record -> DroneRecordCard(record) }
            }
        }
    }

    if (showPrestadora) {
        com.bragro.mobile.ui.theme.JanelaApp(
            onDismissRequest = { showPrestadora = false },
            modifier = Modifier.fillMaxWidth(0.88f),
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            // v278 (mockup v337) -- regra das janelas (ícones no título, ⓘ).
            text = {
                androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.domain.LocalJanelaIntegracao provides com.bragro.mobile.ui.domain.JanelaIntegracao("Prestadora") { showPrestadora = false }) {
                Column(modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                    ProviderIntegrationCard(
                        providers = listOf("DJI Cloud", "DJI Terra", "Outro", "Pix4Dfields", "XAG One"),
                        descricao = "Lançamento manual. Automático depende do fabricante.",
                        integration = integration,
                        busy = integrationBusy,
                        syncMessage = integrationMessage,
                        onSave = { provedor, apiKey -> viewModel.saveIntegration(provedor, apiKey) },
                        onDisconnect = { viewModel.disconnectIntegration() },
                        onSync = { viewModel.syncIntegration() },
                    )
                }
                }
            },
            confirmButton = {},
        )
    }

    if (showNovo) {
        NovoDroneRegistroDialog(
            talhoes = talhoes,
            saving = saving,
            error = error,
            // "Copiar último registro" (Task #197) -- pedido do usuário
            // ("novo registro que não tiver o ícone copiar último
            // registro coloque"): Drone tinha sua própria dialog (não
            // passa pela DomainFormScreen.kt genérica, que já tinha o
            // ícone), então ficou de fora do rollout anterior (Task #130).
            // Copia só os campos de texto -- o arquivo (foto/vídeo) precisa
            // ser escolhido de novo a cada registro, não dá pra "copiar".
            ultimoRegistro = records.firstOrNull(),
            onDismiss = { showNovo = false },
            onSubmit = { dataBr, talhao, tipo, piloto, altitude, area, obs, bytes, name, mime ->
                viewModel.submit(dataBr, talhao, tipo, piloto, altitude, area, obs, bytes, name, mime) { ok ->
                    if (ok) showNovo = false
                }
            },
        )
    }
}

@Composable
private fun DroneRecordCard(record: DroneRecordDto) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            val tipoLabel = TIPOS_CAPTURA.firstOrNull { it.first == record.tipoCaptura }?.second ?: record.tipoCaptura
            // Ícone + título -- achado real da re-auditoria (usuário: "faltam
            // os ícones nos dois módulos"): diferente de FieldView (que já
            // tinha ícone+label em TalhaoStatusList/MaquinaStatusList/
            // BoundariesList), este card do Drone era só texto solto, sem
            // NENHUM ícone -- a auditoria anterior tinha checado só o FAB/
            // botão de anexo e concluído (errado) que o módulo já estava OK.
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(com.bragro.mobile.ui.domain.IconesVazados.FlightTakeoff, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 8.dp))
                Text(tipoLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                // v140 -- registro vindo da DJI (FlightHub 2 ou SmartFarm).
                if (record.storagePath.startsWith("flighthub:") || record.storagePath.startsWith("smartfarm:")) {
                    androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)) {
                        Text("DJI", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
            }
            Text(isoDateOnlyDrone(record.data), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            record.talhao?.let { Text("Talhão: ${com.bragro.mobile.ui.domain.exibirTexto(it, true)}", style = MaterialTheme.typography.bodySmall) }
            record.piloto?.let { Text("Piloto: ${com.bragro.mobile.ui.domain.exibirTexto(it, true)}", style = MaterialTheme.typography.bodySmall) }
            record.altitude?.let { Text("Altitude: ${"%,.1f".format(java.util.Locale("pt", "BR"), it)} m", style = MaterialTheme.typography.bodySmall) }
            record.areaCoberta?.let { Text("Área coberta: ${"%,.2f".format(java.util.Locale("pt", "BR"), it)} ha", style = MaterialTheme.typography.bodySmall) }
            record.observacoes?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            // "Abrir arquivo" (igual ao card da plataforma).
            record.publicUrl?.takeIf { it.isNotBlank() }?.let { url ->
                val ctx = LocalContext.current
                androidx.compose.material3.TextButton(
                    onClick = { runCatching { ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))) } },
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                    Text("Abrir arquivo")
                }
            }
        }
    }
}

private fun isoDateOnlyDrone(iso: String): String {
    val datePart = iso.take(10)
    val m = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$").find(datePart) ?: return datePart
    val (y, mo, d) = m.destructured
    return "$d/$mo/$y"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NovoDroneRegistroDialog(
    talhoes: List<LookupEntity>,
    saving: Boolean,
    error: String?,
    ultimoRegistro: DroneRecordDto?,
    onDismiss: () -> Unit,
    onSubmit: (dataBr: String, talhao: String?, tipo: String, piloto: String?, altitude: String, area: String, obs: String?, bytes: ByteArray, name: String, mime: String) -> Unit,
) {
    val context = LocalContext.current
    var dataBr by remember { mutableStateOf(todayBr()) }
    var talhao by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf(TIPOS_CAPTURA[0].first) }
    var piloto by remember { mutableStateOf("") }
    var altitude by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var obs by remember { mutableStateOf("") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedName by remember { mutableStateOf<String?>(null) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            pickedUri = uri
            pickedName = context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && c.moveToFirst()) c.getString(idx) else null
            } ?: uri.lastPathSegment
        }
    }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // v275 (mockup v330) -- título numa linha; anexo, ✓ e ✕ na primeira linha.
                com.bragro.mobile.ui.domain.NovoLancamentoIcone() // v281 -- "Novo" vira o ícone
                Text("Novo · Voo", modifier = Modifier.weight(1f), maxLines = 1, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                IconButton(onClick = { filePicker.launch(arrayOf("image/*", "video/*")) }) {
                    com.bragro.mobile.ui.domain.IconeNegrito( // v285 (mockup v359 item 9) -- negrito
                        Icons.Outlined.AttachFile,
                        contentDescription = pickedName ?: "Selecionar arquivo *",
                        tint = if (pickedUri != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        size = 22.dp,
                    )
                }
                // "Copiar último registro" -- pedido do usuário. Copia só
                // os campos de texto (Talhão/Tipo/Piloto/Altitude/Área/
                // Obs); o arquivo em si precisa ser escolhido de novo.
                if (ultimoRegistro != null) {
                    IconButton(onClick = {
                        talhao = ultimoRegistro.talhao ?: ""
                        tipo = ultimoRegistro.tipoCaptura
                        piloto = ultimoRegistro.piloto ?: ""
                        altitude = ultimoRegistro.altitude?.toString() ?: ""
                        area = ultimoRegistro.areaCoberta?.toString() ?: ""
                        obs = ultimoRegistro.observacoes ?: ""
                    }) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copiar último registro", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
                // v1.6.59 -- ✓ e ✕ na linha do título.
                com.bragro.mobile.ui.domain.SalvarIcone(
                    enabled = pickedUri != null && tipo.isNotBlank(),
                    loading = saving,
                    onClick = salvarDrone@{
                        val uri = pickedUri ?: return@salvarDrone
                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@salvarDrone
                        val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
                        onSubmit(dataBr, talhao.takeIf { it.isNotBlank() }, tipo, piloto, altitude, area, obs, bytes, pickedName ?: "arquivo", mime)
                    },
                )
                com.bragro.mobile.ui.domain.FecharIcone(onDismiss, enabled = !saving)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // v220 (mockup aprovado) -- clipe do arquivo na altura da palavra "Data".
                androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = dataBr, onValueChange = { dataBr = it },
                        label = { Text("Data *") },
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        colors = appFieldColors(),
                    )
                }
                if (pickedName != null) Text(pickedName!!, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                DroneLookupDropdown("Talhão", talhoes, talhao) { talhao = it }
                DroneStaticDropdown("Tipo de captura *", TIPOS_CAPTURA, tipo) { tipo = it }
                OutlinedTextField(value = piloto, onValueChange = { piloto = it }, label = { Text("Piloto") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
                OutlinedTextField(
                    value = altitude, onValueChange = { altitude = it }, label = { Text("Altitude (m)") },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = area, onValueChange = { area = it }, label = { Text("Área coberta (ha)") },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                OutlinedTextField(value = obs, onValueChange = { obs = it }, label = { Text("Observações") }, minLines = 2, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun DroneLookupDropdown(label: String, options: List<LookupEntity>, value: String, onChange: (String) -> Unit) {
    SearchableDropdownField(
        value = value,
        label = label,
        options = remember(options) { options.map { it.value to it.label } },
        onSelect = onChange,
        emptyOptionLabel = "(nenhum)",
    )
}

@Composable
private fun DroneStaticDropdown(label: String, options: List<Pair<String, String>>, value: String, onChange: (String) -> Unit) {
    SearchableDropdownField(
        value = value,
        label = label,
        options = options,
        onSelect = onChange,
        emptyOptionLabel = null,
    )
}

package com.bragro.mobile.ui.fieldview

import com.bragro.mobile.ui.domain.porNome
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.outlined.SatelliteAlt
import androidx.compose.foundation.layout.size
import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import com.bragro.mobile.ui.util.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import com.bragro.mobile.ui.util.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.EditLocationAlt
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.outlined.Pentagon
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.UploadFile
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import com.bragro.mobile.ui.theme.Button
import androidx.compose.material3.CircularProgressIndicator
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.OutlinedButton
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TextButton
import com.bragro.mobile.ui.theme.TopoBarra as TopAppBar
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.AppLog
import com.bragro.mobile.data.kml.ParsedPolygon
import com.bragro.mobile.data.kml.parseKmlOrKmz
import com.bragro.mobile.data.kml.polygonAreaHectares
import com.bragro.mobile.data.kml.polygonToGeoJson
import com.bragro.mobile.data.local.FarmEntity
import com.bragro.mobile.data.model.FieldBoundaryDto
import com.bragro.mobile.data.model.FieldviewResponse
import com.bragro.mobile.data.model.ProviderIntegrationDto
import com.bragro.mobile.data.repo.ConfigRepository
import com.bragro.mobile.data.repo.FieldviewRepository
import com.bragro.mobile.data.repo.IntegrationModule
import com.bragro.mobile.data.repo.ProviderIntegrationRepository
import com.bragro.mobile.ui.domain.IntegrationBusy
import com.bragro.mobile.ui.domain.ProviderIntegrationCard
import com.bragro.mobile.ui.domain.StatusBadge
import com.bragro.mobile.ui.domain.displayValueFor
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Polygon as OsmPolygon

// FieldView (Task #107/#110) -- talhões (com área calculada a partir do
// KML/KMZ importado), status de Safra por talhão e status de Frota por
// máquina, mapa nativo (osmdroid) e importação nativa de KML/KMZ direto
// no aparelho (ver data/kml/KmlParser.kt), sem depender mais do site.
/** v80 -- imagem NDVI de um talhão para sobrepor no mapa. */
data class CamadaNdvi(val id: String, val imagem: android.graphics.Bitmap, val sul: Double, val oeste: Double, val norte: Double, val leste: Double, val data: String)

class FieldviewViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = FieldviewRepository(app)
    private val configRepository = ConfigRepository(app)
    // Card "Acesso automático via prestadora de serviço" (Task #341/#54) --
    // ver ProviderIntegrationRepository.kt/ProviderIntegrationCard.kt.
    private val integrationRepository = ProviderIntegrationRepository(app, IntegrationModule.FIELDVIEW)
    // NDVI via satélite (Task #653, gap analysis eixo BI) -- mesmo card,
    // segundo provedor (imagens de satélite em vez de prestadora de
    // FieldView), ver fieldview-client.tsx no site (segundo
    // ProviderIntegrationCard da tela).
    private val ndviIntegrationRepository = ProviderIntegrationRepository(app, IntegrationModule.SATELITE_NDVI)

    var data = mutableStateOf<FieldviewResponse?>(null)
        private set
    var loading = mutableStateOf(false)
        private set
    var importing = mutableStateOf(false)
        private set
    var importError = mutableStateOf<String?>(null)
        private set
    // Lista de fazendas do cadastro (mesma fonte já usada em NfeImportScreen,
    // ver ConfigRepository.farms()/bootstrap) -- alimenta o dropdown opcional
    // "Fazenda (opcional)" do diálogo de import de KML/KMZ.
    var farms = mutableStateOf<List<FarmEntity>>(emptyList())
        private set
    var integration = mutableStateOf<ProviderIntegrationDto?>(null)
        private set
    var integrationBusy = mutableStateOf<IntegrationBusy?>(null)
        private set
    var integrationMessage = mutableStateOf<String?>(null)
        private set
    var ndviIntegration = mutableStateOf<ProviderIntegrationDto?>(null)
        private set
    var ndviIntegrationBusy = mutableStateOf<IntegrationBusy?>(null)
        private set
    var ndviIntegrationMessage = mutableStateOf<String?>(null)
        private set

    // v80 -- NDVI próprio por talhão (null = calculando) e camadas no mapa.
    var ndvi = mutableStateOf<Map<String, com.bragro.mobile.data.model.NdviTalhaoDto?>>(emptyMap())
        private set
    var camadasNdvi = mutableStateOf<List<CamadaNdvi>>(emptyList())
        private set
    var mostrarNdvi = mutableStateOf(false)
    private var ndviJob: kotlinx.coroutines.Job? = null

    /** Calcula um talhão de cada vez (cada um lê imagens de satélite). */
    fun calcularNdvi(ids: List<String>) {
        if (ndviJob?.isActive == true) return
        ndviJob = viewModelScope.launch {
            for (id in ids) {
                if (ndvi.value[id] != null) continue
                ndvi.value = ndvi.value + (id to null)
                val r = repository.ndvi(id)
                ndvi.value = ndvi.value + (id to r)
            }
        }
    }

    fun verNdviNoMapa(id: String, r: com.bragro.mobile.data.model.NdviResultadoDto): Boolean {
        val png = r.png ?: return false
        val lim = r.limites?.takeIf { it.size == 2 && it.all { p -> p.size == 2 } } ?: return false
        val bytes = runCatching { android.util.Base64.decode(png, android.util.Base64.DEFAULT) }.getOrNull() ?: return false
        val bmp = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return false
        val camada = CamadaNdvi(id, bmp, sul = lim[0][0], oeste = lim[0][1], norte = lim[1][0], leste = lim[1][1], data = r.cena.data)
        camadasNdvi.value = camadasNdvi.value.filter { it.id != id } + camada
        mostrarNdvi.value = true
        return true
    }

    fun load() {
        loading.value = true
        viewModelScope.launch {
            data.value = repository.fetch()
            loading.value = false
        }
        viewModelScope.launch { farms.value = configRepository.farms() }
        viewModelScope.launch { integration.value = integrationRepository.get() }
        viewModelScope.launch { ndviIntegration.value = ndviIntegrationRepository.get() }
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

    fun saveNdviIntegration(provedor: String, apiKey: String) {
        ndviIntegrationBusy.value = IntegrationBusy.SALVANDO
        ndviIntegrationMessage.value = null
        viewModelScope.launch {
            val ok = ndviIntegrationRepository.save(provedor, apiKey)
            ndviIntegrationMessage.value = if (ok) "Credencial salva." else "Falha ao salvar. Confira a conexão."
            if (ok) ndviIntegration.value = ndviIntegrationRepository.get()
            ndviIntegrationBusy.value = null
        }
    }

    fun disconnectNdviIntegration() {
        ndviIntegrationBusy.value = IntegrationBusy.DESCONECTANDO
        ndviIntegrationMessage.value = null
        viewModelScope.launch {
            val ok = ndviIntegrationRepository.disconnect()
            if (ok) {
                ndviIntegration.value = ndviIntegrationRepository.get()
                ndviIntegrationMessage.value = "Integração desconectada."
            } else {
                ndviIntegrationMessage.value = "Falha ao desconectar. Confira a conexão."
            }
            ndviIntegrationBusy.value = null
        }
    }

    fun syncNdviIntegration() {
        ndviIntegrationBusy.value = IntegrationBusy.SINCRONIZANDO
        ndviIntegrationMessage.value = null
        viewModelScope.launch {
            val result = ndviIntegrationRepository.sync()
            ndviIntegrationMessage.value = result.mensagem
            ndviIntegration.value = ndviIntegrationRepository.get()
            ndviIntegrationBusy.value = null
        }
    }

    /** Importa um talhão parseado de um KML/KMZ -- converte pra GeoJSON e
     * calcula a área aproximada localmente (KmlParser.kt), manda pro
     * servidor (upsert por [orgId, talhao]) e recarrega a lista em caso
     * de sucesso. [farmId] (opcional) vincula o talhão importado a uma
     * fazenda do cadastro (ver dropdown em ImportBoundaryDialog) -- null/
     * vazio quando o usuário não escolhe nenhuma, mesmo comportamento
     * opcional do backend. */
    fun importBoundary(talhao: String, polygon: ParsedPolygon, farmId: String?, onDone: (Boolean) -> Unit) {
        importing.value = true
        importError.value = null
        viewModelScope.launch {
            val geojson = polygonToGeoJson(polygon)
            val areaHa = polygonAreaHectares(polygon.points)
            val ok = repository.importBoundary(talhao, polygon.name, geojson, areaHa, farmId?.takeIf { it.isNotBlank() })
            if (ok) {
                data.value = repository.fetch()
            } else {
                importError.value = "Falha ao importar o contorno. Confira a conexão."
            }
            importing.value = false
            onDone(ok)
        }
    }

    /** Registro MANUAL de talhão, sem KML/KMZ nenhum -- pedido do usuário
     * ("fieldview não tem a opção de lançar manualmente só automaticamente...
     * insira o botão + em talhões, máquinas e fazendas/kml"). Reaproveita o
     * MESMO endpoint/upsert de importBoundary acima, só que com um GeoJSON
     * vazio (GeometryCollection sem geometrias) em vez do polígono parseado
     * do arquivo -- o mapa (osmdroid) simplesmente não desenha contorno
     * nenhum pra esse talhão, sem quebrar nada (ver MapPolygonsView abaixo,
     * que já ignora silenciosamente uma geometria sem coordenadas). */
    fun manualBoundary(talhao: String, nome: String?, farmId: String?, onDone: (Boolean) -> Unit) {
        importing.value = true
        importError.value = null
        viewModelScope.launch {
            val emptyGeoJson = kotlinx.serialization.json.buildJsonObject {
                put("type", kotlinx.serialization.json.JsonPrimitive("GeometryCollection"))
                put("geometries", kotlinx.serialization.json.buildJsonArray {})
            }
            val ok = repository.importBoundary(talhao, nome, emptyGeoJson, null, farmId?.takeIf { it.isNotBlank() })
            if (ok) {
                data.value = repository.fetch()
            } else {
                importError.value = "Falha ao lançar o talhão. Confira a conexão."
            }
            importing.value = false
            onDone(ok)
        }
    }
}

// "fazendaId" adicionado -- bug real reportado pelo usuário (screenshot):
// mostrava o cuid cru da fazenda ("cmrphel3k000njx04ml1uqa7j") junto com
// "local" (que já é o NOME amigável da mesma fazenda, ex.: "FAZ. SÃO
// PEDRO") -- puro ruído redundante, nenhum ganho em mostrar os dois.
private val IGNORED_KEYS = setOf("id", "orgId", "criadoEm", "editadoEm", "updatedAt", "fazendaId")

// Datas cruas (Safra/Frota) chegam como ISO completo com fuso
// ("2026-08-05T00:00:00.000Z") -- outro bug real reportado ("está com fuso
// horário"): esta tela não tem um ColumnConfig por trás pra saber QUAL
// campo é data (diferente do formulário genérico), então detecta pelo
// FORMATO do valor em vez do nome da chave -- qualquer valor que comece com
// "AAAA-MM-DDT" é tratado como data e formatado em DD/MM/AAAA (mesmo
// displayValueFor colType="date" já usado no resto do app), sem o "T...Z"
// cru vazando pra tela.
private val ISO_DATETIME_PREFIX = Regex("^\\d{4}-\\d{2}-\\d{2}T")

// Rótulos em português pra cada chave crua (Safra/Frota) -- bug real
// encontrado (usuário: "corrigir as palavras inglês para o português"):
// RawRecordFields mostrava a chave JSON crua ("os", "kmOdometro",
// "custoPorKm"...) como rótulo, em vez do label em português já usado pelo
// mesmo campo no domínio genérico (ver registry.ts, domínios "frota" e
// "safra"). Mesmo texto exato dos rótulos de lá, pra não inventar
// terminologia nova.
private val RAW_FIELD_LABELS: Map<String, String> = mapOf(
    "os" to "O.S.",
    "data" to "Data",
    "entrada" to "Entrada",
    "proxRevisao" to "Próxima Revisão",
    "horasDesdeRevisao" to "Horas desde a revisão",
    "saida" to "Saída",
    "cultura" to "Cultura",
    "safra" to "Safra",
    "local" to "Local",
    "areaTotal" to "Área Total (ha)",
    "talhao" to "Talhão",
    "colaborador" to "Colaborador",
    "responsavel" to "Responsável",
    "funcao" to "Função",
    "frota" to "Frota/Equipamento",
    "oficina" to "Oficina",
    "operacao" to "Operação",
    "sistema" to "Sistema",
    "kmOdometro" to "Km/Odômetro",
    "horimetro" to "Horímetro",
    "total" to "Total (R$)",
    "custoPorKm" to "Custo por Km (R$)",
    "custoPorHora" to "Custo por Hora (R$)",
    "revisaoVencida" to "Revisão Vencida",
    "acumFrota" to "Acumulado (R$)",
    "emEstoque" to "Em Estoque",
    "alertaEstoque" to "Alerta Estoque",
    "dias" to "Dias",
    "status" to "Status",
    // v18 -- demais chaves que apareciam cruas no card do talhão.
    "dataInicio" to "Data início",
    "dataFim" to "Data fim",
    "hectare" to "Hectare",
    "categoria" to "Categoria",
    "subcategoriaVariedade" to "Subcategoria",
    "subcategoria" to "Subcategoria",
    "item" to "Item",
    "unidade" to "Unidade",
    "qtd" to "Quantidade",
    "unitario" to "Unitário",
    "produtividadeScTon" to "Produtividade (sc/t)",
    "observacoes" to "Observações",
    "vazaoDose" to "Vazão/Dose",
    "planejado" to "Planejado",
    "realizado" to "Realizado",
    "custoScTon" to "Custo sc/t",
    "custoHa" to "Custo/ha",
    "variacao" to "Variação",
    "desvio" to "Desvio",
    "fornecedor" to "Fornecedor",
    "valor" to "Valor",
)

// v18 -- chaves em R$ (R$ 00.000,00) e chaves numéricas (1.234,5).
private val RAW_MONEY_KEYS = setOf("unitario", "planejado", "realizado", "custoScTon", "custoHa", "variacao", "total", "custoPorKm", "custoPorHora", "acumFrota", "valor")
private val RAW_NUMBER_KEYS = setOf("hectare", "qtd", "produtividadeScTon", "vazaoDose", "areaTotal", "kmOdometro", "horimetro", "dias")
private val RAW_LONG_KEYS = setOf("observacoes", "obs", "descricao")

// Campos checkbox cujo valor cru vem "true"/"false" -- precisam de
// colType="checkbox" em displayValueFor pra virar "Sim"/"Não" em vez do
// literal cru (outro bug real: "revisaoVencida: false" aparecia na tela).
private val RAW_CHECKBOX_KEYS = setOf("revisaoVencida", "emEstoque", "alertaEstoque")

/** Mostra os campos primitivos de um registro cru (Safra/Frota), exceto
 * campos técnicos. v18 -- duas colunas; rótulo em cinza com o valor logo na
 * frente, quebrando em quantas linhas precisar (nada cortado); textos longos
 * ocupam a largura toda; R$ 00.000,00 e números no padrão brasileiro. */
@Composable
private fun RawRecordFields(obj: JsonObject, ocultar: Set<String> = emptySet()) {
    val ptBr = java.util.Locale("pt", "BR")
    val itens = obj.entries
        .filter { (k, v) -> k !in IGNORED_KEYS && (v as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull?.isNotBlank() == true }
        .map { (k, v) ->
            val raw = v.jsonPrimitive.contentOrNull ?: ""
            val label = RAW_FIELD_LABELS[k] ?: k.replaceFirstChar { it.uppercase() }
            val n = raw.toDoubleOrNull()
            val valor = when {
                k == "status" -> raw
                k in RAW_MONEY_KEYS && n != null -> com.bragro.mobile.ui.i18n.MoedaApp.formatar(n)
                k == "hectare" || k == "areaTotal" -> if (n != null) "${java.text.NumberFormat.getNumberInstance(ptBr).format(n)} ha" else raw
                k in RAW_NUMBER_KEYS && n != null -> java.text.NumberFormat.getNumberInstance(ptBr).format(n)
                else -> displayValueFor(k, raw, when {
                    k in RAW_CHECKBOX_KEYS -> "checkbox"
                    ISO_DATETIME_PREFIX.containsMatchIn(raw) -> "date"
                    else -> "text"
                })
            }
            Triple(k, label, valor)
        }
    // v1.6.5 (mockup v106, item 5) -- mesmo modelo dos blocos: rótulo cinza,
    // valor em negrito, duas colunas sem buracos; campos zerados e os que já
    // estão no título do bloco (ocultar) não aparecem.
    val visiveis = itens.filter { (k, _, v) ->
        k !in ocultar && !(k in RAW_ZERO_OCULTO && (v.filter { it.isDigit() }.trimStart('0').isEmpty()))
    }
    // v587 (mockup aprovado, item 10) -- cada informação no seu bloco.
    com.bragro.mobile.ui.domain.GradeValores(
        visiveis.map { (_, label, valor) -> label to valor },
        cor = { nome, v ->
            when {
                nome == RAW_FIELD_LABELS["status"] || nome == "Status" -> when (com.bragro.mobile.ui.domain.statusTone(v)) {
                    com.bragro.mobile.ui.domain.Tone.GOOD -> com.bragro.mobile.ui.domain.corStatus(0)
                    com.bragro.mobile.ui.domain.Tone.WARN -> com.bragro.mobile.ui.domain.corStatus(1)
                    com.bragro.mobile.ui.domain.Tone.BAD -> com.bragro.mobile.ui.domain.corStatus(2)
                    null -> MaterialTheme.colorScheme.onSurface
                }
                nome == RAW_FIELD_LABELS["realizado"] -> com.bragro.mobile.ui.domain.corStatus(0)
                else -> com.bragro.mobile.ui.domain.corDoValor(nome, v).let { if (it == androidx.compose.ui.graphics.Color.Unspecified) MaterialTheme.colorScheme.onSurface else it }
            }
        },
    )
}

/** v1.6.5 -- campos que somem do bloco quando estão zerados. */
private val RAW_ZERO_OCULTO = setOf("kmOdometro", "horimetro", "custoPorKm", "custoPorHora", "horasDesdeRevisao", "dias", "acumFrota")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldviewScreen(onBack: () -> Unit, onNavigateToFrota: () -> Unit = {}, onOpenPrescricao: () -> Unit = {}, viewModel: FieldviewViewModel = viewModel()) {
    val ordem = com.bragro.mobile.ui.domain.rememberOrdem("fieldview") // v582
    val context = LocalContext.current
    LaunchedEffect(Unit) { viewModel.load() }
    // osmdroid exige um user agent nao-vazio (senao os servidores de tile
    // do OSM podem rejeitar a requisicao) e se beneficia de um diretorio
    // de cache proprio -- configuracao unica, feita aqui (roda de novo a
    // cada entrada na tela, mas e idempotente/barata).
    LaunchedEffect(Unit) {
        Configuration.getInstance().apply {
            userAgentValue = "BRAgro/${com.bragro.mobile.BuildConfig.VERSION_NAME} (${context.packageName})"
            osmdroidBasePath = context.cacheDir
        }
    }
    val data by viewModel.data
    val loading by viewModel.loading
    val importing by viewModel.importing
    val importError by viewModel.importError
    val farms by viewModel.farms
    val integration by viewModel.integration
    val integrationBusy by viewModel.integrationBusy
    val integrationMessage by viewModel.integrationMessage
    val ndviIntegration by viewModel.ndviIntegration
    val ndviIntegrationBusy by viewModel.ndviIntegrationBusy
    val ndviIntegrationMessage by viewModel.ndviIntegrationMessage
    val ndviTalhoes by viewModel.ndvi
    val camadasNdvi by viewModel.camadasNdvi
    val mostrarNdvi by viewModel.mostrarNdvi
    val contaSateliteAberta = true // v470 (mockup v500, item 1) -- a conta própria já abre direto (sem o ⚡ no topo)
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Talhões", "Máquinas", "Fazendas/KML")
    var pendingPolygons by remember { mutableStateOf<List<ParsedPolygon>>(emptyList()) }
    var pendingIndex by remember { mutableStateOf(0) }
    // Diálogo de registro MANUAL de talhão (sem KML/KMZ) -- pedido do
    // usuário. Aberto pelo botão "+" nas abas Talhões e Fazendas/KML.
    var manualDialogOpen by remember { mutableStateOf(false) }
    // v40 -- a lista de talhões só aparece depois de tocar no ícone Talhões.
    var listaAberta by remember { mutableStateOf(true) } // v471 (mockup v502, a) -- registros já aparecem
    var prestadoraAberta by remember { mutableIntStateOf(0) }

    val kmlPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val parsed = parseKmlOrKmz(context, uri)
            if (parsed.isNotEmpty()) {
                pendingPolygons = parsed
                pendingIndex = 0
            }
        }
    }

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
                        Text("Talhões e Mapas", maxLines = 1, fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                
                    }
                } },
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    Column {
                        androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                            com.bragro.mobile.ui.domain.AtalhoTopo(com.bragro.mobile.ui.domain.IconesVazados.OfflineBolt, "Prestadora", cor = if (integration != null) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Unspecified) { prestadoraAberta = 1 }
                            com.bragro.mobile.ui.domain.AtalhoTopo(Icons.Outlined.SatelliteAlt, "NDVI", cor = if (camadasNdvi.isNotEmpty()) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Unspecified) { prestadoraAberta = 2 }
                        }
                    }
                    androidx.compose.foundation.layout.Column { com.bragro.mobile.ui.domain.NovoIconeTopo(Icons.Outlined.EditLocationAlt, "Novo talhão", onClick = { manualDialogOpen = true }) }
                    // v18 -- ícone de Prescrição saiu do cabeçalho; fica só
                    // em Arquivos > Prescrição (mesmo ícone).
                    Column {
                        /* v275 (mockup v331) -- sem casinha na página inicial do módulo */
                    }
                } },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Padrão v7: Painel de monitoramento + Ações; o resto (prestadora,
            // NDVI, abas) virou ícone em Ações ou janela.
            val talhoes = data?.talhaoStatus.orEmpty()
            val boundaries = data?.boundaries.orEmpty()
            fun cultura(o: JsonObject) = (o["cultura"] as? kotlinx.serialization.json.JsonPrimitive)?.content.orEmpty().uppercase()
            val comContorno = boundaries.count { b -> b.geojson != null && b.geojson.toString() !in setOf("{}", "null") }
            com.bragro.mobile.ui.domain.PainelMonitoramento(
                com.bragro.mobile.ui.domain.PainelModulo(
                    titulo = "Talhões e Mapas",
                    subtitulo = "${talhoes.size} talhões · ${farms.size} fazendas",
                    kpis = listOf(
                        com.bragro.mobile.ui.domain.PainelKpi("Talhões", talhoes.size.toDouble(), "numero", null, "com registros", "Talhões"),
                        com.bragro.mobile.ui.domain.PainelKpi("Com contorno", comContorno.toDouble(), "numero", null, "aparecem no mapa", "Mapa"),
                        com.bragro.mobile.ui.domain.PainelKpi("Soja", talhoes.count { cultura(it).contains("SOJA") }.toDouble(), "numero", null, "talhões", "Talhões"),
                        com.bragro.mobile.ui.domain.PainelKpi("Cana", talhoes.count { cultura(it).contains("CANA") }.toDouble(), "numero", null, "talhões", "Talhões"),
                        com.bragro.mobile.ui.domain.PainelKpi("Máquinas", data?.maquinaStatus.orEmpty().size.toDouble(), "numero", null, "com registros", "Máquinas"),
                    ),
                    barras = emptyList(),
                ),
                onKpi = { k -> tab = when (k.destino) { "Máquinas" -> 1; "Mapa" -> 2; else -> 0 }; listaAberta = true },
            )
            // v14: abas Dados / Operações / Arquivos, iguais aos outros módulos.
            com.bragro.mobile.ui.domain.AcoesEmAbas(
                dados = {
                    val tabIcons = listOf(Icons.Outlined.Eco, Icons.Outlined.DirectionsCar, Icons.Outlined.Map)
                    tabs.forEachIndexed { i, label ->
                        com.bragro.mobile.ui.domain.LabeledIconButton(icon = tabIcons[i], label = if (i == 2) "Mapa/KML" else label, active = tab == i && listaAberta, onClick = { if (tab == i && listaAberta) listaAberta = false else { tab = i; listaAberta = true } })
                    }
                },
                operacoes = {
                    com.bragro.mobile.ui.domain.LabeledIconButton(
                        icon = Icons.Outlined.UploadFile, label = "KML/KMZ", loading = importing,
                        onClick = { kmlPicker.launch(arrayOf("application/vnd.google-earth.kml+xml", "application/vnd.google-earth.kmz", "application/octet-stream", "*/*")) },
                    )
                },
                arquivos = {
                    com.bragro.mobile.ui.domain.ExportarMenu {
                    com.bragro.mobile.ui.domain.LabeledIconButton(icon = Icons.Outlined.Map, label = "Prescrição", onClick = onOpenPrescricao)
                    com.bragro.mobile.ui.domain.ArquivosTabela("Talhões e Mapas", listOf("Talhão", "Nome", "Área (ha)")) {
                        boundaries.map { b -> listOf(b.talhao, b.nome.orEmpty(), b.areaHaCalc?.let { "%,.2f".format(java.util.Locale("pt", "BR"), it) }.orEmpty()) }
                    }
                    }
                },
            )
            com.bragro.mobile.ui.domain.CabecalhoLancamentos(
                total = when (tab) { 0 -> talhoes.size; 1 -> data?.maquinaStatus.orEmpty().size; else -> boundaries.size },
                aberto = listaAberta,
                titulo = tabs[tab],
            ) { listaAberta = !listaAberta }
            if (listaAberta) Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                loading -> Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(modifier = Modifier.padding(top = 24.dp))
                }
                data == null -> Text("Sem conexão. Não foi possível carregar.", modifier = Modifier.padding(16.dp))
                else -> when (tab) {
                    0 -> TalhaoStatusList(data!!.talhaoStatus.porNome(ordem.value) { (it["talhao"] as? kotlinx.serialization.json.JsonPrimitive)?.content }, ordem)
                    1 -> MaquinaStatusList(data!!.maquinaStatus.porNome(ordem.value) { ((it["maquina"] ?: it["frota"] ?: it["veiculo"]) as? kotlinx.serialization.json.JsonPrimitive)?.content }, ordem)
                    // v486 (mockup aprovado, item 5) -- o mapa de desenho foi para Fazendas: aqui ficam o
                    // lançamento manual e a lista. O mapa só aparece para ver a camada do NDVI.
                    else -> if (mostrarNdvi && camadasNdvi.isNotEmpty()) FazendasKmlTab(
                        boundaries = data!!.boundaries,
                        farms = farms,
                        camadasNdvi = camadasNdvi,
                        mostrarNdvi = mostrarNdvi,
                        onMostrarNdvi = { viewModel.mostrarNdvi.value = it },
                        onPolygonDrawn = { poly -> pendingPolygons = listOf(poly); pendingIndex = 0 },
                    ) else BoundariesList(data!!.boundaries.porNome(ordem.value) { it.talhao }, modifier = Modifier.fillMaxSize(), ordem = ordem)
                }
            }
            }
        }
    }

    if (prestadoraAberta != 0) {
        com.bragro.mobile.ui.theme.JanelaApp(
            onDismissRequest = { prestadoraAberta = 0 },
            modifier = Modifier.fillMaxWidth(0.88f),
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            // v278 (mockups v335/v337) -- regra das janelas: ícones na linha do
            // título (⚡ conta de satélite, ✕), textos no ⓘ.
            title = { if (prestadoraAberta != 1) {
                com.bragro.mobile.ui.domain.TituloJanela(
                    "NDVI",
                    onFechar = { prestadoraAberta = 0 },
                    dica = "Mapa: satélite Esri. NDVI: Sentinel-2 (10 m, a cada ~5 dias)." + (if (data?.boundaries.isNullOrEmpty()) "\nNenhum talhão cadastrado ainda." else ""),
                )
            } },
            text = {
                androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.domain.LocalJanelaIntegracao provides com.bragro.mobile.ui.domain.JanelaIntegracao(if (prestadoraAberta == 1) "Prestadora" else null, if (prestadoraAberta == 1) ({ prestadoraAberta = 0 }) else null)) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) {
                    if (prestadoraAberta == 1) ProviderIntegrationCard(
                        providers = listOf("Climate FieldView", "John Deere Operations Center", "Trimble Ag Software"),
                        titulo = "Acesso automático via prestadora (talhões/KML)",
                        descricao = "Talhões por KML/KMZ. Automático depende do fabricante.",
                        integration = integration,
                        busy = integrationBusy,
                        syncMessage = integrationMessage,
                        onSave = { provedor, apiKey -> viewModel.saveIntegration(provedor, apiKey) },
                        onDisconnect = { viewModel.disconnectIntegration() },
                        onSync = { viewModel.syncIntegration() },
                    ) else {
                        // v80 (mockup v80 aprovado) -- NDVI próprio de cada talhão.
                        val bs = data?.boundaries.orEmpty()
                        LaunchedEffect(bs.map { it.id }) {
                            viewModel.calcularNdvi(bs.filter { temContorno(it) }.map { it.id })
                        }
                        NdviLista(
                            boundaries = bs,
                            culturaDoTalhao = { t ->
                                data?.talhaoStatus.orEmpty().firstOrNull { (it["talhao"] as? kotlinx.serialization.json.JsonPrimitive)?.content == t }
                                    ?.let { (it["cultura"] as? kotlinx.serialization.json.JsonPrimitive)?.content }
                            },
                            estados = ndviTalhoes,
                            onVerNoMapa = { id, r ->
                                if (viewModel.verNdviNoMapa(id, r)) {
                                    prestadoraAberta = 0
                                    tab = 2
                                    listaAberta = true
                                }
                            },
                        )
                        if (contaSateliteAberta) androidx.compose.foundation.layout.Spacer(Modifier.height(10.dp)) // v470 -- sem a borda fina
                        if (contaSateliteAberta) ProviderIntegrationCard(
                        providers = listOf("Sentinel Hub", "Planet", "EOS Data Analytics"),
                        titulo = "Conta própria de satélite",
                        descricao = "NDVI já incluso. Assinatura própria: Sentinel Hub (CLIENT_ID|CLIENT_SECRET) ou Planet (chave).",
                        integration = ndviIntegration,
                        busy = ndviIntegrationBusy,
                        syncMessage = ndviIntegrationMessage,
                        onSave = { provedor, apiKey -> viewModel.saveNdviIntegration(provedor, apiKey) },
                        onDisconnect = { viewModel.disconnectNdviIntegration() },
                        onSync = { viewModel.syncNdviIntegration() },
                    )
                    }
                }
                }
            },
            confirmButton = {},
        )
    }

    if (manualDialogOpen) {
        ManualBoundaryDialog(
            saving = importing,
            error = importError,
            farms = farms,
            onDismiss = { manualDialogOpen = false },
            onConfirm = { talhao, nome, farmId ->
                viewModel.manualBoundary(talhao, nome, farmId) { ok ->
                    if (ok) manualDialogOpen = false
                }
            },
        )
    }

    val currentPolygon = pendingPolygons.getOrNull(pendingIndex)
    if (currentPolygon != null) {
        ImportBoundaryDialog(
            polygon = currentPolygon,
            index = pendingIndex,
            total = pendingPolygons.size,
            saving = importing,
            error = importError,
            farms = farms,
            onDismiss = { pendingPolygons = emptyList(); pendingIndex = 0 },
            onConfirm = { talhao, farmId ->
                viewModel.importBoundary(talhao, currentPolygon, farmId) { ok ->
                    if (ok) {
                        if (pendingIndex + 1 < pendingPolygons.size) {
                            pendingIndex += 1
                        } else {
                            pendingPolygons = emptyList()
                            pendingIndex = 0
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun TalhaoStatusList(rows: List<JsonObject>, ordem: androidx.compose.runtime.MutableState<Boolean>) {
    if (rows.isEmpty()) {
        Text("Nenhum registro de Safra com talhão preenchido ainda.", modifier = Modifier.padding(16.dp))
        return
    }
    LazyColumn(contentPadding = PaddingValues(top = 16.dp, bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items(rows.size) { i ->
            if (i == 0) com.bragro.mobile.ui.domain.SetaOrdem(ordem.value) { ordem.value = !ordem.value }
            // Setinha de recolher/expandir -- pedido do usuário ("na imagem
            // 3 coloque setinha nos blocos"): mesmo padrão ExpandLess/
            // ExpandMore já usado nos cards de registro (DomainListScreen.kt),
            // que faltava nestes 2 blocos (Talhão/Máquina).
            var open by remember { mutableStateOf(false) }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Ícone + rótulo -- pedido do usuário ("acho que todo o
                    // fieldview... não tem sequer ícones... e outros tantos
                    // ícones"): esta aba era a única das 3 (Talhões/
                    // Máquinas/Fazendas-KML) sem NENHUM ícone no card, só
                    // texto solto (RawRecordFields), diferente do padrão
                    // ícone+label já usado nas outras 2 abas e no resto do
                    // app.
                    Row(
                        Modifier.fillMaxWidth().clickable { open = !open },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Eco, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 8.dp))
                        val tit = run {
                            val o = rows[i]
                            fun c(k: String) = (o[k] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
                            listOfNotNull(c("talhao")?.let { "Talhão $it" } ?: "Talhão", c("os")?.let { "O.S. $it" }).joinToString(" · ")
                        }
                        Text(tit, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        (rows[i]["status"] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }?.let { StatusBadge(it); Spacer(Modifier.width(6.dp)) }
                        com.bragro.mobile.ui.domain.CantoL(open)
                    }
                    if (open) { Spacer(Modifier.height(10.dp)); RawRecordFields(rows[i], ocultar = setOf("status", "talhao", "os")) }
                }
            }
        }
    }
}

@Composable
private fun MaquinaStatusList(rows: List<JsonObject>, ordem: androidx.compose.runtime.MutableState<Boolean>) {
    if (rows.isEmpty()) {
        Text("Nenhum registro de Frota ainda.", modifier = Modifier.padding(16.dp))
        return
    }
    LazyColumn(contentPadding = PaddingValues(top = 16.dp, bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items(rows.size) { i ->
            if (i == 0) com.bragro.mobile.ui.domain.SetaOrdem(ordem.value) { ordem.value = !ordem.value }
            // proxRevisao vencida -- achado da auditoria de paridade (Task
            // #201, pedido do usuário "insira tudo que falta no fieldview
            // da plataforma no app native"): o site calcula `vencida =
            // proxRevisao < now` e mostra um badge vermelho/verde
            // (fieldview-client.tsx); o app só mostrava a data crua, sem
            // nenhuma indicação visual de atraso.
            val proxRevisaoIso = rows[i]["proxRevisao"]?.jsonPrimitive?.contentOrNull
            val vencida = proxRevisaoIso?.let { isDatePast(it) } ?: false
            // Setinha de recolher/expandir -- pedido do usuário ("na imagem
            // 3 coloque setinha nos blocos"): mesmo padrão ExpandLess/
            // ExpandMore já usado nos cards de registro (DomainListScreen.kt),
            // que faltava neste bloco (Máquina não tinha nenhuma).
            var open by remember { mutableStateOf(false) }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Ícone SEM rótulo -- achado da auditoria (usuário:
                    // "outros tantos ícones"): o ícone do carro ficava
                    // sozinho, sem nenhum texto ao lado explicando o que
                    // representa (diferente do padrão ícone+label do resto
                    // do app, ex.: BoundariesList abaixo já tem Map + nome).
                    Row(
                        Modifier.fillMaxWidth().clickable { open = !open },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.DirectionsCar, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 8.dp))
                        // v1.6.5 (mockup v106, item 5) -- título = a máquina; embaixo O.S. · operação · data.
                        val r = rows[i]
                        fun cpo(k: String) = r[k]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                        Column(Modifier.weight(1f)) {
                            Text(cpo("frota") ?: "Máquina", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            val sub = listOfNotNull(
                                cpo("os")?.let { "O.S. $it" },
                                cpo("operacao"),
                                (cpo("saida") ?: cpo("data") ?: cpo("entrada"))?.let { displayValueFor("data", it, "date") },
                            ).joinToString(" · ")
                            if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!proxRevisaoIso.isNullOrBlank()) {
                            com.bragro.mobile.ui.domain.SeloIcone(if (vencida) "Revisão vencida" else "Revisão em dia", if (vencida) "pend" else "ok")
                        }
                        com.bragro.mobile.ui.domain.CantoL(open)
                    }
                    if (open) { Spacer(Modifier.height(10.dp)); RawRecordFields(rows[i], ocultar = setOf("frota", "os", "operacao")) }
                }
            }
        }
    }
}

/** true se a data (ISO, "yyyy-MM-dd..." ou completa com hora) já passou --
 * mesmo critério do site (`vencida = proxRevisao < now`, fieldview-client.tsx). */
private fun isDatePast(iso: String): Boolean {
    val datePart = iso.take(10)
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val d = sdf.parse(datePart) ?: return false
        d.time < System.currentTimeMillis()
    } catch (e: Exception) {
        false
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BoundariesList(boundaries: List<FieldBoundaryDto>, modifier: Modifier = Modifier, ordem: androidx.compose.runtime.MutableState<Boolean>) {
    if (boundaries.isEmpty()) {
        Text("Nenhum talhão. Desenhe no mapa ou importe KML/KMZ.", modifier = modifier.padding(16.dp))
        return
    }
    LazyColumn(modifier = modifier, contentPadding = PaddingValues(top = 16.dp, bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items(boundaries, key = { it.id }) { b ->
            if (b.id == boundaries.first().id) com.bragro.mobile.ui.domain.SetaOrdem(ordem.value) { ordem.value = !ordem.value }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    // Row sem largura definida + Text sem maxLines/overflow --
                    // pedido do usuário ("limite a tela, não deixe nenhum
                    // caractere passar do limite da tela"): um nome de
                    // talhão/KML longo crescia o Row inteiro além da borda
                    // do Card em vez de truncar.
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                        Text(
                            b.nome ?: b.talhao,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    com.bragro.mobile.ui.domain.GradeValores(listOfNotNull("Talhão" to b.talhao, b.areaHaCalc?.let { "Área" to "$it ha" }))
                }
            }
        }
    }
}

/** Aba "Fazendas/KML" -- botão de importação nativa de KML/KMZ, links
 * "Abrir no Google Maps/Earth" POR FAZENDA (auditoria de paridade, Task
 * #226 -- mesmo recurso do site em fieldview-client.tsx, faltava só aqui no
 * app), mapa (osmdroid) com o contorno de todos os talhões já importados, e
 * a lista resumo (mesma BoundariesList de sempre) embaixo. */
@Composable
private fun FazendasKmlTab(
    boundaries: List<FieldBoundaryDto>,
    farms: List<FarmEntity>,
    camadasNdvi: List<CamadaNdvi> = emptyList(),
    mostrarNdvi: Boolean = false,
    onMostrarNdvi: (Boolean) -> Unit = {},
    onPolygonDrawn: (ParsedPolygon) -> Unit = {},
    // v1.6.6 (mockup v107b) -- dentro do bloco do Canvas (Início): sem a lista
    // de talhões e sem ocupar a tela toda (fica dentro de uma lista rolável).
    embutido: Boolean = false,
) {
    // Desenho direto no mapa (paridade com a ferramenta de polígono do site,
    // Task #832): toque no mapa adiciona vértices; "Concluir" entrega o
    // polígono pro mesmo diálogo de confirmação do KML (nome + fazenda).
    var drawing by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf<List<GeoPoint>>(emptyList()) }
    // v438 (mockup aprovado) -- talhão salvo em edição (o ✓ regrava com o mesmo nome).
    var editando by remember { mutableStateOf<FieldBoundaryDto?>(null) }
    Column(modifier = if (embutido) Modifier.fillMaxWidth() else Modifier.fillMaxSize()) {
        Text(AJUDA_DESENHO, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        // v1.6.5 (mockup v106b, item 7) -- a fileira Maps/Earth/Desenhar e a
        // barra de pontos saíram: tudo fica dentro do mapa (BoundariesMap).
        if (camadasNdvi.isNotEmpty()) {
            // v80 -- Ruas / NDVI (mockup v80).
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.End) {
                val dataUnica = camadasNdvi.singleOrNull()?.data?.let { "${it.substring(8, 10)}/${it.substring(5, 7)}" }.orEmpty()
                listOf(false to "Satélite", true to "NDVI $dataUnica".trim()).forEach { (valor, rotulo) ->
                    val ativo = mostrarNdvi == valor
                    Text(
                        rotulo,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (ativo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                            .background(if (ativo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onMostrarNdvi(valor) }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
            }
        }
        val ctxMapa = androidx.compose.ui.platform.LocalContext.current.applicationContext
        var centroFazendas by remember { mutableStateOf<GeoPoint?>(null) }
        var destinoCoord by remember { mutableStateOf<Pair<GeoPoint, String>?>(null) }
        LaunchedEffect(Unit) {
            val r = com.bragro.mobile.data.repo.ModuleActionsRepository(ctxMapa).run("fazendas-coord")
            val lista = (r?.get("fazendas") as? kotlinx.serialization.json.JsonArray).orEmpty().mapNotNull { e ->
                val o = e as? kotlinx.serialization.json.JsonObject ?: return@mapNotNull null
                val lat = (o["latitude"] as? kotlinx.serialization.json.JsonPrimitive)?.content?.toDoubleOrNull()
                val lon = (o["longitude"] as? kotlinx.serialization.json.JsonPrimitive)?.content?.toDoubleOrNull()
                if (lat != null && lon != null) {
                    if (destinoCoord == null) destinoCoord = GeoPoint(lat, lon) to ((o["name"] as? kotlinx.serialization.json.JsonPrimitive)?.content ?: "Fazenda")
                    GeoPoint(lat, lon)
                } else null
            }
            if (lista.isNotEmpty()) centroFazendas = GeoPoint(lista.map { it.latitude }.average(), lista.map { it.longitude }.average())
        }
        BoundariesMap(
            boundaries, drawing = drawing, draft = draft, onTap = { draft = draft + it },
            camadasNdvi = if (mostrarNdvi) camadasNdvi else emptyList(),
            centroFazendas = centroFazendas,
            onDesenhar = { drawing = true; draft = emptyList(); editando = null },
            onDesfazer = { draft = draft.dropLast(1) },
            onCancelar = { drawing = false; draft = emptyList(); editando = null },
            onMoverPonto = { i, pt -> if (i in draft.indices) draft = draft.toMutableList().also { it[i] = pt } },
            onInserirPonto = { i, pt -> if (i in 0..draft.size) draft = draft.toMutableList().also { it.add(i, pt) } },
            onEditarTalhao = { b ->
                val pts = geoJsonPolygonToGeoPoints(b.geojson)
                val semFechar = if (pts.size > 3 && pts.first().latitude == pts.last().latitude && pts.first().longitude == pts.last().longitude) pts.dropLast(1) else pts
                if (semFechar.size >= 3) { editando = b; draft = semFechar; drawing = true }
            },
            onConcluir = {
                onPolygonDrawn(ParsedPolygon(editando?.talhao, draft.map { it.latitude to it.longitude }))
                drawing = false
                draft = emptyList()
                editando = null
            },
            destino = destinoCoord ?: farms.firstNotNullOfOrNull { f -> farmCentroid(boundaries, f.id)?.let { it to f.name } },
        )
        if (mostrarNdvi && camadasNdvi.isNotEmpty()) LegendaNdvi()
        if (!embutido) BoundariesList(boundaries, modifier = Modifier.weight(1f), ordem = com.bragro.mobile.ui.domain.rememberOrdem("fieldview"))
    }
}

/** v1.6.6 (mockup v107b) -- texto de ajuda acima do mapa (igual à plataforma). */
const val AJUDA_DESENHO = "Toque no polígono (à direita) e marque os cantos. Ao fechar, escolha nome e fazenda."

/**
 * v1.6.6 (mockup v107b) -- o mesmo mapa da tela Talhões e Mapas dentro do
 * bloco do Canvas (Início): Importar KML, desenho com Desfazer/Cancelar/
 * Concluir e a mesma janela de salvar, com a fazenda do bloco já escolhida.
 */
@Composable
fun MapaTalhoesEmbutido(fazendaPadraoId: String?, importar: Int = 0, onImportarAberto: () -> Unit = {}, viewModel: FieldviewViewModel = viewModel()) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        Configuration.getInstance().apply {
            userAgentValue = "BRAgro/${com.bragro.mobile.BuildConfig.VERSION_NAME} (${context.packageName})"
            osmdroidBasePath = context.cacheDir
        }
        viewModel.load()
    }
    val data by viewModel.data
    val farms by viewModel.farms
    val importing by viewModel.importing
    val importError by viewModel.importError
    var pendentes by remember { mutableStateOf<List<ParsedPolygon>>(emptyList()) }
    var indice by remember { mutableStateOf(0) }
    val kmlPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val parsed = parseKmlOrKmz(context, uri)
            if (parsed.isNotEmpty()) { pendentes = parsed; indice = 0 }
        }
    }
    LaunchedEffect(importar) { if (importar > 0) { kmlPicker.launch(arrayOf("*/*")); onImportarAberto() } }
    Column(Modifier.fillMaxWidth()) {
        // v582 -- Importar e Mapa ficam no topo da tela (sem repetir aqui dentro).
        val d = data
        if (d == null) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp).align(Alignment.CenterHorizontally))
        } else {
            FazendasKmlTab(
                boundaries = d.boundaries,
                farms = farms,
                onPolygonDrawn = { poly -> pendentes = listOf(poly); indice = 0 },
                embutido = true,
            )
        }
    }
    val atual = pendentes.getOrNull(indice)
    if (atual != null) {
        ImportBoundaryDialog(
            polygon = atual,
            index = indice,
            total = pendentes.size,
            saving = importing,
            error = importError,
            farms = farms,
            onDismiss = { pendentes = emptyList(); indice = 0 },
            onConfirm = { talhao, farmId ->
                viewModel.importBoundary(talhao, atual, farmId) { ok ->
                    if (ok) {
                        if (indice + 1 < pendentes.size) indice += 1 else { pendentes = emptyList(); indice = 0 }
                    }
                }
            },
            farmIdPadrao = fazendaPadraoId,
        )
    }
}

/** Centroide aproximado do PRIMEIRO talhão com geometria de verdade
 * vinculado a uma fazenda (mesmo critério do site, ver geometryCentroid()/
 * googleMapsUrl() em lib/geo.ts) -- reaproveita geoJsonPolygonToGeoPoints já
 * usado pra desenhar o overlay do mapa, só que tirando a média dos pontos em
 * vez de desenhar. */
private fun farmCentroid(boundaries: List<FieldBoundaryDto>, farmId: String): GeoPoint? {
    for (b in boundaries) {
        if (b.farmId != farmId) continue
        val points = geoJsonPolygonToGeoPoints(b.geojson)
        if (points.isNotEmpty()) {
            val lat = points.sumOf { it.latitude } / points.size
            val lon = points.sumOf { it.longitude } / points.size
            return GeoPoint(lat, lon)
        }
    }
    return null
}

/** Mesma URL do Google Maps montada em lib/geo.ts (googleMapsUrl) --
 * coordenada exata quando o centroide existe, ou uma busca pelo nome como
 * alternativa (fazenda ainda sem talhão georreferenciado). */
private fun googleMapsUrl(point: GeoPoint?, fallbackQuery: String): String =
    if (point != null) "https://www.google.com/maps?q=${point.latitude},${point.longitude}"
    else "https://www.google.com/maps/search/?api=1&query=${Uri.encode(fallbackQuery)}"

/** Espelho de googleEarthUrl() em lib/geo.ts -- pedido do usuário ("link o
 * maps do app native ao google earth"). "1000a,1000d" = câmera a ~1000m de
 * altitude olhando reto pra baixo, zoom suficiente pra enxergar o talhão
 * inteiro sem o usuário precisar reajustar. */
private fun googleEarthUrl(point: GeoPoint?, fallbackQuery: String): String =
    if (point != null) "https://earth.google.com/web/@${point.latitude},${point.longitude},1000a,1000d,35y,0h,0t,0r"
    else "https://earth.google.com/web/search/${Uri.encode(fallbackQuery)}"

/** Mapa nativo (osmdroid, MAPNIK -- OpenStreetMap, sem chave de API)
 * mostrando o contorno de cada talhão já importado. Sem overlays.clear()
 * + re-adicionar tudo a cada "update" seria mais eficiente diffar, mas a
 * lista de talhões de uma organização é pequena (poucas dezenas no
 * máximo) -- não vale a complexidade. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BoundariesMap(
    boundaries: List<FieldBoundaryDto>,
    drawing: Boolean = false,
    draft: List<GeoPoint> = emptyList(),
    onTap: (GeoPoint) -> Unit = {},
    camadasNdvi: List<CamadaNdvi> = emptyList(),
    // v1.6.4 (mockup v105, item 8) -- abre nas fazendas com coordenada e botão Desenhar talhão.
    centroFazendas: GeoPoint? = null,
    onDesenhar: (() -> Unit)? = null,
    // v1.6.5 (mockup v106b, item 7) -- barra de desenho e rota dentro do mapa.
    onDesfazer: () -> Unit = {},
    onCancelar: () -> Unit = {},
    onConcluir: () -> Unit = {},
    destino: Pair<GeoPoint, String>? = null,
    onMoverPonto: (Int, GeoPoint) -> Unit = { _, _ -> },
    // v438 (mockup aprovado) -- tocar num talhão salvo entra em "editar contorno"; arrastar a
    // bolinha do meio de um lado cria um ponto novo (redimensiona).
    onEditarTalhao: ((FieldBoundaryDto) -> Unit)? = null,
    onInserirPonto: (Int, GeoPoint) -> Unit = { _, _ -> },
) {
    val strokeColor = MaterialTheme.colorScheme.primary.toArgb()
    val contexto = LocalContext.current
    var rota by remember { mutableStateOf<RotaEstado?>(null) }
    @Suppress("MissingPermission", "DEPRECATION")
    fun pegarPosicao() {
        rota = RotaEstado(null)
        val lm = contexto.getSystemService(android.content.Context.LOCATION_SERVICE) as? android.location.LocationManager
        if (lm == null) { rota = RotaEstado(null, "Localização indisponível neste aparelho."); return }
        try {
            val provs = listOf(android.location.LocationManager.GPS_PROVIDER, android.location.LocationManager.NETWORK_PROVIDER).filter { lm.isProviderEnabled(it) }
            if (provs.isEmpty()) { rota = RotaEstado(null, "Ligue a localização do celular."); return }
            val ultima = provs.mapNotNull { lm.getLastKnownLocation(it) }.maxByOrNull { it.time }
            if (ultima != null) rota = RotaEstado(GeoPoint(ultima.latitude, ultima.longitude))
            lm.requestSingleUpdate(provs.first(), object : android.location.LocationListener {
                override fun onLocationChanged(l: android.location.Location) { if (rota != null) rota = RotaEstado(GeoPoint(l.latitude, l.longitude)) }
                @Deprecated("") override fun onStatusChanged(p: String?, s: Int, e: android.os.Bundle?) {}
                override fun onProviderEnabled(p: String) {}
                override fun onProviderDisabled(p: String) {}
            }, android.os.Looper.getMainLooper())
        } catch (e: Exception) {
            rota = RotaEstado(null, "Não foi possível obter sua localização.")
        }
    }
    val permissaoLocal = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) pegarPosicao() else rota = RotaEstado(null, "Permita o acesso à localização para ver a rota.")
    }
    val onTapState = androidx.compose.runtime.rememberUpdatedState(onTap)
    val onConcluirState = androidx.compose.runtime.rememberUpdatedState(onConcluir)
    val onMoverState = androidx.compose.runtime.rememberUpdatedState(onMoverPonto)
    val onInserirState = androidx.compose.runtime.rememberUpdatedState(onInserirPonto)
    val onEditarState = androidx.compose.runtime.rememberUpdatedState(onEditarTalhao)
    val drawingState = androidx.compose.runtime.rememberUpdatedState(drawing)
    // v44 -- mapa estável: altura fixa, recortado no próprio quadro (não
    // cobre mais os ícones), sem repetir o mundo nem "soltar" para fora,
    // overlays só refeitos quando o conteúdo muda (acabou o piscar) e o
    // zoom do usuário é respeitado (só centraliza uma vez).
    var mapaRef by remember { mutableStateOf<MapView?>(null) }
    // [0] = assinatura do conteúdo desenhado, [1] = já centralizou
    val estadoMapa = remember { arrayOfNulls<Any>(2) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(300.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .border(1.dp, androidx.compose.ui.graphics.Color.Transparent, androidx.compose.foundation.shape.RoundedCornerShape(12.dp)),
    ) {
    AndroidView(
        modifier = Modifier.matchParentSize().clipToBounds(),
        factory = { ctx ->
            MapView(ctx).apply {
                // v491 (plataforma v542) -- mapa comum; satélite só no cadastro de Fazendas.
                setTileSource(MapaBRAgro.fonte)
                MapaBRAgro.credito(this)
                setMultiTouchControls(true)
                zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)
                isHorizontalMapRepetitionEnabled = false
                isVerticalMapRepetitionEnabled = false
                setScrollableAreaLimitLatitude(MapView.getTileSystem().maxLatitude, MapView.getTileSystem().minLatitude, 0)
                minZoomLevel = 3.0
                maxZoomLevel = 19.0
                isTilesScaledToDpi = true
                clipToOutline = true
                // A tela rola na vertical: enquanto o dedo está no mapa, o
                // gesto é do mapa (arrastar/pinçar), não da página.
                setOnTouchListener { v, e ->
                    v.parent?.requestDisallowInterceptTouchEvent(e.action != android.view.MotionEvent.ACTION_UP && e.action != android.view.MotionEvent.ACTION_CANCEL)
                    false
                }
                overlays.add(
                    org.osmdroid.views.overlay.MapEventsOverlay(object : org.osmdroid.events.MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                            if (!drawingState.value || p == null) return false
                            onTapState.value(GeoPoint(p.latitude, p.longitude))
                            return true
                        }
                        override fun longPressHelper(p: GeoPoint?): Boolean = false
                    }),
                )
                controller.setZoom(4.0)
                controller.setCenter(GeoPoint(-15.0, -55.0))
                mapaRef = this
            }
        },
        update = { mv ->
            val assinatura = listOf(boundaries.map { it.id }, draft.toList(), strokeColor, camadasNdvi.map { it.id + it.data }, centroFazendas, rota?.de)
            if (estadoMapa[0] == assinatura) return@AndroidView
            estadoMapa[0] = assinatura
            // mantém os overlays fixos (nomes do satélite + eventos de toque) e refaz só os polígonos
            // v1.6.7 (mockup v108, item 1) -- antes removia do fim da lista e
            // levava junto a camada de toques (ela ficava depois do crédito),
            // e tocar no mapa para desenhar não fazia nada.
            mv.overlays.removeAll { it !is org.osmdroid.views.overlay.TilesOverlay && it !is org.osmdroid.views.overlay.MapEventsOverlay }
            val allPoints = mutableListOf<GeoPoint>()
            // v80 -- camada NDVI (por baixo dos contornos).
            camadasNdvi.forEach { c ->
                mv.overlays.add(
                    org.osmdroid.views.overlay.GroundOverlay().apply {
                        setImage(c.imagem)
                        setPosition(GeoPoint(c.norte, c.oeste), GeoPoint(c.sul, c.leste))
                    },
                )
            }
            boundaries.forEach { boundary ->
                val points = geoJsonPolygonToGeoPoints(boundary.geojson)
                if (points.size >= 3) {
                    val polygon = OsmPolygon(mv)
                    polygon.setPoints(points)
                    polygon.setStrokeColor(strokeColor)
                    polygon.setStrokeWidth(3f)
                    polygon.setFillColor(if (camadasNdvi.isNotEmpty()) 0 else (strokeColor and 0x00FFFFFF) or 0x33000000)
                    // v1.6.23 -- sem balão vazio; enquanto desenha, o toque passa para o mapa.
                    polygon.setInfoWindow(null)
                    polygon.setOnClickListener { _, _, _ ->
                        if (drawingState.value) false
                        else { onEditarState.value?.invoke(boundary); true } // v438 -- editar contorno
                    }
                    mv.overlays.add(polygon)
                    allPoints.addAll(points)
                }
            }
            if (draft.isNotEmpty()) {
                val d = OsmPolygon(mv)
                d.setPoints(if (draft.size >= 3) draft + draft.first() else draft)
                d.setStrokeColor(0xFFE65100.toInt())
                d.setStrokeWidth(4f)
                d.setFillColor(if (draft.size >= 3) 0x33E65100 else 0)
                // v1.6.23 (mockup v128c, item 5) -- sem o balão branco vazio e
                // sem "engolir" o toque: tocar dentro do desenho marca ponto.
                d.setInfoWindow(null)
                d.setOnClickListener { _, _, _ -> false }
                mv.overlays.add(d)
                // Quadradinho em cada canto (como na plataforma); o 1º canto
                // é maior e laranja -- tocar nele fecha o polígono.
                val dens = mv.context.resources.displayMetrics.density
                fun quadrado(ladoDp: Float, fundo: Int, borda: Int): android.graphics.drawable.Drawable {
                    val lado = (ladoDp * dens).toInt()
                    return android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                        setColor(fundo)
                        setStroke((2 * dens).toInt(), borda)
                        setSize(lado, lado)
                    }
                }
                // v1.6.24 (mockup v129, item 7) -- cantos arrastáveis (segure e
                // arraste): a linha acompanha o dedo.
                val pontosVivos = draft.toMutableList()
                // v438 (mockup aprovado) -- pontos maiores (bolinhas) que arrastam com um toque, sem segurar.
                fun bolinha(ladoDp: Float, fundo: Int, borda: Int, tracejada: Boolean = false): android.graphics.drawable.Drawable {
                    val lado = (ladoDp * dens).toInt()
                    return android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.OVAL
                        setColor(fundo)
                        if (tracejada) setStroke((2 * dens).toInt(), borda, 4 * dens, 3 * dens) else setStroke((3 * dens).toInt(), borda)
                        setSize(lado, lado)
                    }
                }
                // Bolinha no meio de cada lado: arrastar cria um ponto novo ali.
                if (draft.size >= 3) {
                    draft.indices.forEach { i ->
                        val a = draft[i]; val b = draft[(i + 1) % draft.size]
                        mv.overlays.add(MarcadorDeToque(mv).apply {
                            position = GeoPoint((a.latitude + b.latitude) / 2, (a.longitude + b.longitude) / 2)
                            setAnchor(org.osmdroid.views.overlay.Marker.ANCHOR_CENTER, org.osmdroid.views.overlay.Marker.ANCHOR_CENTER)
                            icon = bolinha(16f, 0xAAFFFFFF.toInt(), android.graphics.Color.WHITE, tracejada = true)
                            setInfoWindow(null)
                            isDraggable = true
                            setDragOffset(0f)
                            setOnMarkerDragListener(object : org.osmdroid.views.overlay.Marker.OnMarkerDragListener {
                                override fun onMarkerDragStart(m: org.osmdroid.views.overlay.Marker) {}
                                override fun onMarkerDrag(m: org.osmdroid.views.overlay.Marker) {
                                    val vivos = pontosVivos.toMutableList().also { it.add(i + 1, m.position) }
                                    d.setPoints(vivos + vivos.first())
                                    mv.invalidate()
                                }
                                override fun onMarkerDragEnd(m: org.osmdroid.views.overlay.Marker) { onInserirState.value(i + 1, m.position) }
                            })
                        })
                    }
                }
                draft.forEachIndexed { i, pt ->
                    mv.overlays.add(MarcadorDeToque(mv).apply {
                        position = pt
                        setAnchor(org.osmdroid.views.overlay.Marker.ANCHOR_CENTER, org.osmdroid.views.overlay.Marker.ANCHOR_CENTER)
                        icon = if (i == 0) bolinha(26f, 0xFFE65100.toInt(), android.graphics.Color.WHITE) else bolinha(22f, android.graphics.Color.WHITE, 0xFF2F6B4A.toInt())
                        setInfoWindow(null)
                        isDraggable = true
                        setDragOffset(0f)
                        setOnMarkerDragListener(object : org.osmdroid.views.overlay.Marker.OnMarkerDragListener {
                            override fun onMarkerDragStart(m: org.osmdroid.views.overlay.Marker) {}
                            override fun onMarkerDrag(m: org.osmdroid.views.overlay.Marker) {
                                pontosVivos[i] = m.position
                                d.setPoints(if (pontosVivos.size >= 3) pontosVivos + pontosVivos.first() else pontosVivos.toList())
                                mv.invalidate()
                            }
                            override fun onMarkerDragEnd(m: org.osmdroid.views.overlay.Marker) { onMoverState.value(i, m.position) }
                        })
                        setOnMarkerClickListener { _, _ ->
                            if (i == 0 && draft.size >= 3) onConcluirState.value()
                            true
                        }
                    })
                }
            }
            // v1.6.24 (mockup v129, item 7) -- depois do 1º ponto o mapa fica
            // parado (não arrasta sem querer); o zoom + / − continua.
            if (drawing && draft.isNotEmpty()) mv.setScrollableAreaLimitDouble(mv.boundingBox)
            else mv.setScrollableAreaLimitDouble(null)
            // v1.6.5 -- rota: linha tracejada até a fazenda e o ponto "você".
            val de = rota?.de
            if (de != null && destino != null) {
                mv.overlays.add(org.osmdroid.views.overlay.Polyline(mv).apply {
                    setPoints(listOf(de, destino.first))
                    outlinePaint.color = android.graphics.Color.WHITE
                    outlinePaint.strokeWidth = 7f
                    outlinePaint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(22f, 16f), 0f)
                })
                mv.overlays.add(OsmPolygon(mv).apply {
                    setPoints(OsmPolygon.pointsAsCircle(de, 40.0))
                    setFillColor(strokeColor)
                    setStrokeColor(android.graphics.Color.WHITE)
                    setStrokeWidth(5f)
                })
                mv.zoomToBoundingBox(org.osmdroid.util.BoundingBox.fromGeoPoints(listOf(de, destino.first)).increaseByScale(1.4f), false)
                estadoMapa[1] = true
            }
            MapaBRAgro.credito(mv)
            if (camadasNdvi.isNotEmpty()) {
                val c = camadasNdvi.last()
                mv.controller.setZoom(15.0)
                mv.controller.setCenter(GeoPoint((c.norte + c.sul) / 2, (c.leste + c.oeste) / 2))
                estadoMapa[1] = true
            }
            // Centraliza nos talhões UMA vez; depois o zoom é do usuário.
            if (estadoMapa[1] != true && allPoints.isNotEmpty()) {
                estadoMapa[1] = true
                mv.controller.setZoom(14.0)
                mv.controller.setCenter(allPoints.first())
            } else if (estadoMapa[1] != true && centroFazendas != null) {
                estadoMapa[1] = true
                mv.controller.setZoom(14.0)
                mv.controller.setCenter(centroFazendas)
            }
            mv.invalidate()
        },
        onRelease = { mapView -> mapView.onDetach() },
    )
        // v1.6.5 (mockup v106b, item 7) -- só ícones, na vertical, no canto
        // direito: + e − (zoom), polígono (desenhar talhão) e rota.
        Column(
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            @Composable
            fun botao(ativo: Boolean, descricao: String, onClick: () -> Unit, conteudo: @Composable () -> Unit) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                        .background(if (ativo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                        .border(1.dp, androidx.compose.ui.graphics.Color.Transparent, androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                        .combinedClickable(
                            onClick = onClick,
                            onLongClick = { android.widget.Toast.makeText(contexto, descricao, android.widget.Toast.LENGTH_SHORT).show() },
                        ),
                    contentAlignment = Alignment.Center,
                ) { conteudo() }
            }
            listOf("+" to true, "−" to false).forEach { (rotulo, mais) ->
                botao(false, if (mais) "Aproximar" else "Afastar", { mapaRef?.let { if (mais) it.controller.zoomIn() else it.controller.zoomOut() } }) {
                    Text(rotulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            if (onDesenhar != null) {
                botao(drawing, "Desenhar talhão", { if (drawing) onCancelar() else { rota = null; onDesenhar() } }) {
                    Icon(Icons.Outlined.Pentagon, contentDescription = "Desenhar talhão", modifier = Modifier.size(19.dp), tint = if (drawing) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                }
            }
            botao(rota != null, "Rota até a fazenda", {
                if (rota != null) rota = null
                else if (destino == null) rota = RotaEstado(null, "Cadastre a lat/long da fazenda em Base de Dados.")
                else if (androidx.core.content.ContextCompat.checkSelfPermission(contexto, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) pegarPosicao()
                else permissaoLocal.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
            }) {
                Icon(Icons.Outlined.NearMe, contentDescription = "Rota até a fazenda", modifier = Modifier.size(19.dp), tint = if (rota != null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
            }
        }
        if (drawing) {
            Text(
                "Toque para marcar os cantos (mín. 3). Arraste para ajustar; toque no 1º para fechar.",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 8.dp, top = 8.dp, end = 52.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${draft.size} pontos", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = onDesfazer, enabled = draft.isNotEmpty()) { Text("Desfazer") }
                TextButton(onClick = onCancelar) { Text("Cancelar") }
                Button(enabled = draft.size >= 3, onClick = onConcluir, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)) { Text("Concluir") }
            }
        } else rota?.let { r ->
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val de = r.de
                if (r.erro != null || de == null || destino == null) {
                    Text(r.erro ?: "Buscando sua localização…", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                } else {
                    val km = de.distanceToAsDouble(destino.first) / 1000.0
                    Column(Modifier.weight(1f)) {
                        Text(
                            androidx.compose.ui.text.buildAnnotatedString {
                                pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold))
                                append(java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 1 }.format(km) + " km")
                                pop()
                                append(" em linha reta · " + rumoTexto(de.bearingTo(destino.first)))
                            },
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text("até ${destino.second}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = {
                            val url = "https://www.google.com/maps/dir/?api=1&origin=${de.latitude},${de.longitude}&destination=${destino.first.latitude},${destino.first.longitude}"
                            contexto.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                    ) { Text("Navegar") }
                }
                Text("✕", modifier = Modifier.padding(start = 8.dp).clickable { rota = null }, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** v1.6.5 -- rota dentro do mapa: posição atual (ou erro). */
private data class RotaEstado(val de: GeoPoint?, val erro: String? = null)

private fun rumoTexto(graus: Double): String {
    val nomes = listOf("Norte", "Nordeste", "Leste", "Sudeste", "Sul", "Sudoeste", "Oeste", "Noroeste")
    return nomes[(((graus % 360 + 360) % 360 + 22.5) / 45).toInt() % 8]
}


/** Converte o GeoJSON Polygon cru salvo em FieldBoundaryDto.geojson
 * (coordenadas em ordem lon,lat, padrão GeoJSON) pra uma lista de
 * GeoPoint (lat,lon, ordem que o osmdroid espera) -- so o anel externo
 * (coordinates[0]), mesmo recorte do KmlParser. Qualquer formato
 * inesperado (nulo, não é objeto, sem "coordinates" etc.) devolve lista
 * vazia em vez de derrubar a tela. */
private fun geoJsonPolygonToGeoPoints(geojson: JsonElement?): List<GeoPoint> {
    if (geojson == null) return emptyList()
    return try {
        val coordinates = geojson.jsonObject["coordinates"]?.jsonArray ?: return emptyList()
        val outerRing = coordinates.firstOrNull()?.jsonArray ?: return emptyList()
        outerRing.mapNotNull { coordPair ->
            val pair = coordPair.jsonArray
            if (pair.size < 2) return@mapNotNull null
            val lon = pair[0].jsonPrimitive.doubleOrNull ?: return@mapNotNull null
            val lat = pair[1].jsonPrimitive.doubleOrNull ?: return@mapNotNull null
            GeoPoint(lat, lon)
        }
    } catch (e: Exception) {
        AppLog.e("FieldviewScreen", "Falha ao converter GeoJSON de contorno de talhão pra pontos do mapa", e)
        emptyList()
    }
}

/** Confirmação de nome do talhão antes de salvar (a chave única de
 * negócio, ver comentário em FieldviewImportRequest/Models.kt) -- pré-
 * preenchida com o <name> do Placemark do KML/KMZ, se houver. Quando o
 * KML tem mais de um polígono, mostra "(i/total)" no título e a tela
 * avança pro próximo automaticamente após salvar (ver onConfirm em
 * FieldviewScreen). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ImportBoundaryDialog(
    polygon: ParsedPolygon,
    index: Int,
    total: Int,
    saving: Boolean,
    error: String?,
    farms: List<FarmEntity>,
    onDismiss: () -> Unit,
    onConfirm: (talhao: String, farmId: String?) -> Unit,
    farmIdPadrao: String? = null,
) {
    var talhao by remember(polygon) { mutableStateOf(polygon.name ?: "") }
    // Vínculo opcional com o cadastro de Fazendas (Task farmId em
    // /api/mobile/fieldview, action=import_boundary) -- null enquanto
    // nenhuma fazenda é escolhida, mesmo comportamento opcional do backend.
    var selectedFarm by remember(polygon) { mutableStateOf<FarmEntity?>(farms.firstOrNull { it.id == farmIdPadrao }) }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { com.bragro.mobile.ui.domain.TituloJanela(if (total > 1) "Importar talhão (${index + 1}/$total)" else "Importar talhão", onFechar = onDismiss, fecharEnabled = !saving) { com.bragro.mobile.ui.domain.SalvarIcone(enabled = talhao.isNotBlank() && (farms.isEmpty() || selectedFarm != null) /* v486 (item 5) -- fazenda obrigatória */, loading = saving, onClick = { onConfirm(talhao.trim(), selectedFarm?.id) }) } },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    // v486 (mockup aprovado, item 5) -- a área sai sozinha do contorno; a fazenda é obrigatória.
                    "Contorno com ${polygon.points.size} pontos · ${"%,.1f".format(java.util.Locale("pt", "BR"), polygonAreaHectares(polygon.points))} ha. Escolha a fazenda e confirme o talhão.",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    value = talhao, onValueChange = { talhao = it },
                    label = { Text("Talhão *") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                // Dropdown opcional -- mesma lista de fazendas já cacheada
                // pelo bootstrap (ConfigRepository.farms(), reaproveitada de
                // NfeImportScreen). Vazio (null) é uma opção explícita
                // ("Nenhuma"), já que o vínculo é opcional no backend.
                OptionalFarmDropdown(
                    farms = farms,
                    selected = selectedFarm,
                    onSelect = { selectedFarm = it },
                )
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {},
    )
}

/** Diálogo de registro MANUAL de talhão (sem KML/KMZ) -- pedido do
 * usuário. Mesmo layout do ImportBoundaryDialog acima, só que sem o passo
 * de escolher um arquivo/polígono: o usuário digita o número/nome do talhão
 * direto, e o servidor cria o registro com um GeoJSON vazio (ver
 * FieldviewViewModel.manualBoundary). O contorno pode ser importado depois,
 * a qualquer momento, sem perder o vínculo (upsert por [orgId, talhao]). */
@Composable
private fun ManualBoundaryDialog(
    saving: Boolean,
    error: String?,
    farms: List<FarmEntity>,
    onDismiss: () -> Unit,
    onConfirm: (talhao: String, nome: String?, farmId: String?) -> Unit,
) {
    var talhao by remember { mutableStateOf("") }
    var nome by remember { mutableStateOf("") }
    var selectedFarm by remember { mutableStateOf<FarmEntity?>(null) }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { com.bragro.mobile.ui.domain.TituloJanela("Lançar talhão", onFechar = onDismiss, fecharEnabled = !saving, dica = "Cria o talhão na hora. O contorno pode vir depois.") /* v486 (mockup aprovado, item 4) -- título curto com ⓘ */ { com.bragro.mobile.ui.domain.SalvarIcone(enabled = talhao.isNotBlank() && (farms.isEmpty() || selectedFarm != null), loading = saving, onClick = { onConfirm(talhao.trim(), nome.trim().ifBlank { null }, selectedFarm?.id) }) } },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = talhao, onValueChange = { talhao = it },
                    label = { Text("Talhão (número/nome) *") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = nome, onValueChange = { nome = it },
                    label = { Text("Nome (opcional)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                OptionalFarmDropdown(
                    farms = farms,
                    selected = selectedFarm,
                    onSelect = { selectedFarm = it },
                )
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {},
    )
}

/** Dropdown "Fazenda (opcional)" do diálogo de import de KML/KMZ -- mesmo
 * padrão visual do FarmDropdown de NfeImportScreen.kt (ExposedDropdownMenuBox
 * com OutlinedTextField somente-leitura), só que com uma opção extra
 * "Nenhuma" pra limpar a seleção (o vínculo com fazenda é opcional aqui,
 * diferente do NF-e, onde a fazenda de destino é obrigatória). */
@Composable
private fun OptionalFarmDropdown(farms: List<FarmEntity>, selected: FarmEntity?, onSelect: (FarmEntity?) -> Unit) {
    SearchableDropdownField(
        value = selected?.id ?: "",
        label = "Fazenda (opcional)",
        options = remember(farms) { farms.map { it.id to it.name } },
        onSelect = { id -> onSelect(farms.firstOrNull { it.id == id }) },
        emptyOptionLabel = "Nenhuma",
    )
}


// ---------------------------------------------------------------------------
// v80 -- NDVI próprio (mockup v80 aprovado)
// ---------------------------------------------------------------------------

private val CORES_NDVI = listOf(
    androidx.compose.ui.graphics.Color(0xFFA67C52) to "Solo/palha <0,2",
    androidx.compose.ui.graphics.Color(0xFFD9822B) to "Baixo 0,2–0,4",
    androidx.compose.ui.graphics.Color(0xFFE8C448) to "Médio 0,4–0,6",
    androidx.compose.ui.graphics.Color(0xFF6EAA50) to "Bom 0,6–0,8",
    androidx.compose.ui.graphics.Color(0xFF24683E) to "Muito alto >0,8",
)
private val CURTO_NDVI = listOf("solo", "baixo", "médio", "bom", "muito alto")

private fun temContorno(b: FieldBoundaryDto): Boolean = geoJsonPolygonToGeoPoints(b.geojson).size >= 3

@Composable
private fun NdviLista(
    boundaries: List<FieldBoundaryDto>,
    culturaDoTalhao: (String) -> String?,
    estados: Map<String, com.bragro.mobile.data.model.NdviTalhaoDto?>,
    onVerNoMapa: (String, com.bragro.mobile.data.model.NdviResultadoDto) -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val verde = MaterialTheme.colorScheme.primary
    val laranja = com.bragro.mobile.ui.domain.corAtencao()
    val br = java.util.Locale("pt", "BR")
    fun n2(v: Double) = String.format(br, "%.2f", v)
    fun dataBr(d: String) = if (d.length >= 10) "${d.substring(8, 10)}/${d.substring(5, 7)}" else d
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // v278 (mockup v335) -- avisos foram para o ⓘ do título da janela.
        boundaries.forEach { b ->
            val cultura = culturaDoTalhao(b.talhao)
            val titulo = "Talhão ${b.talhao}" + (cultura?.let { " · ${com.bragro.mobile.ui.domain.exibirTexto(it)}" } ?: "")
            // v587 (mockup aprovado, item 6) -- cada talhão num bloco.
            if (!temContorno(b)) {
                com.bragro.mobile.ui.domain.BlocoInterno(tom = -1, espaco = 3.dp) {
                    com.bragro.mobile.ui.domain.TituloBloco(titulo, tamanho = 14f) { com.bragro.mobile.ui.domain.SituacaoTexto("Falta o mapa", 1) }
                    Text("Importe o KML ou desenhe para calcular.", style = MaterialTheme.typography.labelSmall, color = muted)
                }
                return@forEach
            }
            val st = estados[b.id]
            val a = st?.atual
            when {
                st == null -> com.bragro.mobile.ui.domain.BlocoInterno(tom = -1) {
                    com.bragro.mobile.ui.domain.TituloBloco(titulo, tamanho = 14f) { Text("calculando…", style = MaterialTheme.typography.labelSmall, color = muted) }
                }
                a == null -> com.bragro.mobile.ui.domain.BlocoInterno(tom = -1, espaco = 3.dp) {
                    com.bragro.mobile.ui.domain.TituloBloco(titulo, tamanho = 14f)
                    Text(st.erro ?: "Não foi possível calcular agora.", style = MaterialTheme.typography.labelSmall, color = laranja)
                }
                else -> com.bragro.mobile.ui.domain.BlocoInterno {
                    val fx = when { a.media < 0.2 -> 0; a.media < 0.4 -> 1; a.media < 0.6 -> 2; a.media < 0.8 -> 3; else -> 4 }
                    Row(verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            // v486 (mockup aprovado, item 17) -- "Ver no mapa" vira o ícone 🗺 à direita do título.
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(titulo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f, fill = false))
                                if (a.png != null && a.limites != null) {
                                    androidx.compose.material3.IconButton(onClick = { onVerNoMapa(b.id, a) }, modifier = Modifier.size(32.dp)) {
                                        Icon(androidx.compose.material.icons.Icons.Outlined.Map, contentDescription = "Ver no mapa", tint = verde, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                            Text("imagem de ${dataBr(a.cena.data)} · ${a.validoPct}% sem nuvem", style = MaterialTheme.typography.labelSmall, color = muted)
                            st.anterior?.let { ant ->
                                val dif = a.media - ant.media
                                val (txt, cor) = when {
                                    dif > 0.01 -> "↑ +${n2(dif)} melhorando" to verde
                                    dif < -0.01 -> "↓ −${n2(-dif)} piorando" to laranja
                                    else -> "estável" to muted
                                }
                                Row {
                                    Text("Antes (${dataBr(ant.data)}): ${n2(ant.media)} · ", style = MaterialTheme.typography.labelSmall, color = muted)
                                    Text(txt, style = MaterialTheme.typography.labelSmall, color = cor, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(n2(a.media), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                            Text(
                                CURTO_NDVI[fx],
                                style = MaterialTheme.typography.labelSmall,
                                color = if (fx >= 3) verde else if (fx == 2) muted else laranja,
                                fontWeight = if (fx <= 1) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(24.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(9.dp)), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        a.faixasPct.forEachIndexed { i, p ->
                            if (p > 0) Box(Modifier.weight(p.toFloat()).fillMaxHeight().background(CORES_NDVI.getOrNull(i)?.first ?: muted))
                        }
                    }
                    // v591 (mockup aprovado, item 4) -- legenda com a cor e só as faixas que existem.
                    @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        a.faixasPct.forEachIndexed { i, p ->
                            if (p > 0) Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(12.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(4.dp)).background(CORES_NDVI.getOrNull(i)?.first ?: muted))
                                Spacer(Modifier.width(5.dp))
                                Text(CURTO_NDVI.getOrElse(i) { "" }.replaceFirstChar { it.uppercase() } + " $p%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendaNdvi() {
    @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
    androidx.compose.foundation.layout.FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        (CORES_NDVI + (androidx.compose.ui.graphics.Color(0xFFC8C8C8) to "Nuvem")).forEach { (cor, rotulo) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(2.dp)).background(cor))
                Spacer(Modifier.width(3.dp))
                Text(rotulo, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
    Text(
        "Contém dados Copernicus Sentinel modificados.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp),
    )
}


/** v438 (mockup aprovado) -- ponto do contorno que começa a arrastar no PRIMEIRO toque (o Marker
 * do osmdroid só arrasta depois de um toque longo, e por isso "não arrastava"). */
private class MarcadorDeToque(mv: org.osmdroid.views.MapView) : org.osmdroid.views.overlay.Marker(mv) {
    override fun onTouchEvent(event: android.view.MotionEvent, mapView: org.osmdroid.views.MapView): Boolean {
        if (event.action == android.view.MotionEvent.ACTION_DOWN && isDraggable && hitTest(event, mapView)) {
            onLongPress(event, mapView)
            return true
        }
        return super.onTouchEvent(event, mapView)
    }
}

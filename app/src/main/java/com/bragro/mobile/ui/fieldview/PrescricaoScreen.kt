package com.bragro.mobile.ui.fieldview

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import com.bragro.mobile.ui.domain.porData
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowDown
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowUp
import androidx.compose.material.icons.outlined.Refresh
import android.app.Application
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.bragro.mobile.ui.util.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.basicMarquee
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material.icons.outlined.Info
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.TopoBarra as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.NetworkStatus
import com.bragro.mobile.data.model.PrescricaoData
import com.bragro.mobile.data.repo.PrescricaoRepository
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.print.HtmlPrinter
import com.bragro.mobile.ui.util.shareBinaryFile
import com.bragro.mobile.ui.util.shareTextFile
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Polygon as OsmPolygon
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** "Prescrição / Taxa Variável" (Task #604/#608) -- busca em
 * /api/mobile/prescricao os registros salvos (savePrescricaoAction já
 * resolveu taxaMedia/Min/Max e gravou o geojson) e desenha as zonas
 * coloridas por taxa. Mapa via osmdroid (mesmo padrão de BoundariesMap em
 * FieldviewScreen.kt), sem WebView/Leaflet -- cada FEATURE do
 * FeatureCollection vira um polígono colorido pela taxa (fórmula HSL
 * idêntica a corPorTaxa() do site, ver prescricao-map-view.tsx).
 *
 * A partir da v1.2.85 (Task #651, pedido do usuário "crie no native como
 * foi criado na plataforma") o FAB "+" abre PrescricaoNovoScreen, que
 * também cria prescrições -- só a partir de ISO-XML importado no aparelho
 * (ver IsoXmlVraParser.kt); importação de SHP continua exclusiva do site.
 *
 * A EXPORTAÇÃO de SHP e ISO-XML (Task #898, pedido do usuário "dê paridade
 * ao SHP no app nativo") passou a existir aqui também -- diferente da
 * importação, exportar não precisa decodificar o formato binário no
 * aparelho: o SERVIDOR gera os bytes (exportarShpAction/
 * exportarIsoXmlAction, prescricao/actions.ts, mesma lib @mapbox/shp-write
 * usada pelo site, só rodando em Node) e devolve pronto; o app só
 * decodifica/grava/compartilha (shareBinaryFile/shareTextFile).
 */
class PrescricaoViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = PrescricaoRepository(app)

    var carregando = mutableStateOf(true)
        private set
    var erro = mutableStateOf<String?>(null)
        private set
    var prescricoes = mutableStateOf<List<PrescricaoData>>(emptyList())
        private set
    // Ícone Nuvem no cabeçalho (mesmo padrão de DomainListScreen/offline) --
    // true quando o último fetch falhou, pra avisar que a lista pode estar
    // desatualizada/vazia por falta de conexão, não por não ter dado cadastrado.
    var offline = mutableStateOf(false)
        private set
    // Id da prescrição com uma exportação em andamento (SHP ou ISO-XML) --
    // desabilita os 2 botões daquele card enquanto a chamada ao servidor
    // não volta, mesmo critério de pendingAction em outras telas.
    var exportandoId = mutableStateOf<String?>(null)
        private set

    init {
        carregar()
    }

    /** Exportar SHP (Task #898) -- onResult recebe os bytes do .zip já
     * decodificados + nome do arquivo, ou null+mensagem em caso de falha.
     * Quem chamar (PrescricaoScreen) é responsável por shareBinaryFile. */
    fun exportarShp(id: String, onResult: (ByteArray?, String?, String) -> Unit) {
        exportandoId.value = id
        viewModelScope.launch {
            val resultado = repository.exportarShp(id)
            exportandoId.value = null
            if (resultado == null || !resultado.ok || resultado.base64.isNullOrBlank()) {
                onResult(null, resultado?.error ?: "Sem conexão. Não foi possível exportar agora.", "")
                return@launch
            }
            try {
                val bytes = android.util.Base64.decode(resultado.base64, android.util.Base64.DEFAULT)
                onResult(bytes, null, resultado.filename ?: "prescricao.zip")
            } catch (e: Exception) {
                onResult(null, "Falha ao processar o arquivo recebido.", "")
            }
        }
    }

    /** Exportar ISO-XML (TASKDATA.XML) -- devolve o texto já pronto (sem
     * base64, ver exportarIsoXmlAction no servidor). */
    fun exportarIsoXml(id: String, onResult: (String?, String?, String) -> Unit) {
        exportandoId.value = id
        viewModelScope.launch {
            val resultado = repository.exportarIsoXml(id)
            exportandoId.value = null
            if (resultado == null || !resultado.ok || resultado.xml.isNullOrBlank()) {
                onResult(null, resultado?.error ?: "Sem conexão. Não foi possível exportar agora.", "")
                return@launch
            }
            onResult(resultado.xml, null, resultado.filename ?: "TASKDATA.xml")
        }
    }

    /** Reaproveitada tanto no carregamento inicial quanto ao voltar da tela
     * "Nova Prescrição" (Task #651) -- sem cache no Room aqui, então sem
     * isso a prescrição recém-criada só apareceria depois de fechar e
     * reabrir o módulo. */
    fun carregar() {
        viewModelScope.launch {
            val resultado = repository.fetch()
            carregando.value = false
            offline.value = resultado == null
            if (resultado == null) {
                erro.value = "Sem conexão. Tente de novo."
                return@launch
            }
            erro.value = null
            prescricoes.value = resultado.prescricoes
        }
    }
}

/** Mesma fórmula de corPorTaxa() do site (prescricao-map-view.tsx): gradiente
 * HSL contínuo verde (hue 120) -> vermelho (hue 0) conforme a posição
 * relativa da taxa entre min e max do conjunto. Sem valor/faixa uniforme
 * (max<=min) cai no cinza neutro (slate-400), igual ao site. */
private fun corPorTaxa(taxa: Double?, minTaxa: Double, maxTaxa: Double): Int {
    if (taxa == null || !taxa.isFinite() || maxTaxa <= minTaxa) return android.graphics.Color.parseColor("#94a3b8")
    val t = max(0.0, min(1.0, (taxa - minTaxa) / (maxTaxa - minTaxa)))
    // v587 (mockup aprovado, item 11) -- três cores, as mesmas da legenda: pouco, médio e muito.
    return android.graphics.Color.parseColor(if (t < 1.0 / 3) "#7FC78F" else if (t < 2.0 / 3) "#EBD35C" else "#E8995A")
}

/** Cada Feature do FeatureCollection vira um polígono (anel externo,
 * coordinates[0], mesmo recorte de geoJsonPolygonToGeoPoints em
 * FieldviewScreen.kt) + a taxa (properties.taxa) pra colorir. */
private fun parseFeatures(geojson: JsonElement?): List<Pair<List<GeoPoint>, Double?>> {
    if (geojson == null) return emptyList()
    return try {
        val features = geojson.jsonObject["features"]?.jsonArray ?: return emptyList()
        features.mapNotNull { feature ->
            val geometry = feature.jsonObject["geometry"] ?: return@mapNotNull null
            val coordinates = geometry.jsonObject["coordinates"]?.jsonArray ?: return@mapNotNull null
            val outerRing = coordinates.firstOrNull()?.jsonArray ?: return@mapNotNull null
            val points = outerRing.mapNotNull { coordPair ->
                val pair = coordPair.jsonArray
                if (pair.size < 2) return@mapNotNull null
                val lon = pair[0].jsonPrimitive.doubleOrNull ?: return@mapNotNull null
                val lat = pair[1].jsonPrimitive.doubleOrNull ?: return@mapNotNull null
                GeoPoint(lat, lon)
            }
            val taxa = feature.jsonObject["properties"]?.jsonObject?.get("taxa")?.jsonPrimitive?.doubleOrNull
            if (points.size >= 3) points to taxa else null
        }
    } catch (e: Exception) {
        emptyList()
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PrescricaoScreen(onBack: () -> Unit, onNovo: () -> Unit = {}, viewModel: PrescricaoViewModel = viewModel()) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        Configuration.getInstance().apply {
            userAgentValue = "BRAgro/${com.bragro.mobile.BuildConfig.VERSION_NAME} (${context.packageName})"
            osmdroidBasePath = context.cacheDir
        }
    }
    // Recarrega ao voltar da tela "Nova Prescrição" (Task #651) -- o
    // ViewModel sobrevive na pilha de navegação, então sem isso a
    // prescrição recém-criada só apareceria depois de fechar/reabrir o
    // módulo (sem cache no Room aqui pra atualizar sozinho).
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) viewModel.carregar()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val carregando by viewModel.carregando
    val erro by viewModel.erro
    val prescricoesTodas by viewModel.prescricoes
    val ordem = com.bragro.mobile.ui.domain.rememberOrdem("prescricao", padrao = true) // v582
    val prescricoes = remember(prescricoesTodas, ordem.value) { prescricoesTodas.porData(ordem.value) { it.criadoEm } }
    val offline by viewModel.offline
    val exportandoId by viewModel.exportandoId
    var expandidoId by remember { mutableStateOf<String?>(null) }
    var erroExportacao by remember { mutableStateOf<String?>(null) }
    var lancAberto by remember { mutableStateOf(true) } // v471 (mockup v502, a) -- registros já aparecem
    val imprimir: () -> Unit = {
        val headers = listOf("Nome", "Produto", "Safra", "Cultura", "Talhão", "Taxa mín.", "Taxa média", "Taxa máx.")
        val rows = prescricoes.map {
            listOf(
                it.nome, it.produto ?: "", it.safra ?: "", it.cultura ?: "", it.talhao ?: "",
                it.taxaMin?.let { v -> "%,.2f".format(java.util.Locale("pt", "BR"), v) } ?: "",
                it.taxaMedia?.let { v -> "%,.2f".format(java.util.Locale("pt", "BR"), v) } ?: "",
                it.taxaMax?.let { v -> "%,.2f".format(java.util.Locale("pt", "BR"), v) } ?: "",
            )
        }
        HtmlPrinter.printSimpleTable(context, "Prescrição / Taxa Variável", headers, rows)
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
                // Título desce uma linha, mesmo ajuste já aplicado nos
                // demais módulos (DomainListScreen/FinanceiroScreen) --
                // pedido do usuário ("abaixe o título do módulo e deixe na
                // mesma altura dos modulos mais antigos").
                title = { androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                    // v21 -- ícone verde do módulo ao lado do título.
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {

                    androidx.compose.foundation.layout.Column { androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Prescrição / Taxa Variável", maxLines = 1, softWrap = false, overflow = TextOverflow.Clip, fontSize = 16.5.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
com.bragro.mobile.ui.theme.DicaTexto("Quanto aplicar em cada parte do talhão. O ícone de baixar leva o mapa à máquina.", linhas = 2) }
                
                    }
                } },
                // Ícones Imprimir + Nuvem na mesma altura do título -- pedido
                // do usuário ("inclua o icone e nuvem e impressoora na mesma
                // altura do título nesses módulos"), mesmo padrão dos demais
                // módulos (ver DomainListScreen.kt).
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    androidx.compose.foundation.layout.Column { com.bragro.mobile.ui.domain.NovoIconeTopo(Icons.Outlined.Map, "Nova prescrição", onClick = onNovo) } /* v283 (mockup v355) -- ícone de prescrição com + elevado */
                    Column {
                        /* v275 (mockup v331) -- sem casinha na página inicial do módulo */
                    }
                } },
            )
        },
        // Botão flutuante removido -- "+ Nova" fica no bloco Ações (padrão v7).
    ) { padding ->
        if (carregando) {
            Column(modifier = Modifier.fillMaxSize().padding(padding), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        if (erro != null) {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(erro ?: "", style = MaterialTheme.typography.bodyMedium)
            }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 26.dp), /* v469 -- margens padrão */
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!com.bragro.mobile.ui.domain.MONITORAMENTO_DESLIGADO) item(key = "painel") {
                com.bragro.mobile.ui.domain.PainelMonitoramento(
                    com.bragro.mobile.ui.domain.PainelModulo(
                        titulo = "Prescrição / Taxa variável",
                        subtitulo = "${prescricoes.size} prescrição(ões) salvas",
                        kpis = listOf(
                            com.bragro.mobile.ui.domain.PainelKpi("Prescrições", prescricoes.size.toDouble(), "numero", null, "mapas salvos", "Registros"),
                            com.bragro.mobile.ui.domain.PainelKpi("Produtos", prescricoes.mapNotNull { it.produto?.takeIf { s -> s.isNotBlank() } }.toSet().size.toDouble(), "numero", null, "diferentes", "Registros"),
                            com.bragro.mobile.ui.domain.PainelKpi("Em SHP", prescricoes.count { it.origemTipo == "SHP" }.toDouble(), "numero", null, "importadas de .zip", "Registros"),
                            com.bragro.mobile.ui.domain.PainelKpi("Em ISO-XML", prescricoes.count { it.origemTipo == "ISO_XML" }.toDouble(), "numero", null, "TASKDATA.XML", "Registros"),
                        ),
                        barras = emptyList(),
                    ),
                    onKpi = { lancAberto = true },
                )
            }
            item(key = "acoes") {
                com.bragro.mobile.ui.domain.AcoesEmAbas(
                    dados = {
                        com.bragro.mobile.ui.domain.LabeledIconButton(
                            icon = com.bragro.mobile.ui.domain.IconesVazados.ViewList,
                            label = "Registros",
                            active = lancAberto,
                            onClick = { lancAberto = !lancAberto },
                        )
                    },
                    operacoes = {
                        com.bragro.mobile.ui.domain.LabeledIconButton(icon = Icons.Outlined.Refresh, label = "Atualizar", onClick = { viewModel.carregar() })
                        com.bragro.mobile.ui.domain.SincronizarButton()
                    },
                    arquivos = {
                        com.bragro.mobile.ui.domain.ExportarMenu {
                        com.bragro.mobile.ui.domain.ArquivosTabela("Prescrição / Taxa Variável", listOf("Nome", "Produto", "Safra", "Cultura", "Talhão", "Taxa mín.", "Taxa média", "Taxa máx.")) {
                            prescricoes.map {
                                listOf(
                                    it.nome, it.produto ?: "", it.safra ?: "", it.cultura ?: "", it.talhao ?: "",
                                    it.taxaMin?.let { v -> "%,.2f".format(java.util.Locale("pt", "BR"), v) } ?: "",
                                    it.taxaMedia?.let { v -> "%,.2f".format(java.util.Locale("pt", "BR"), v) } ?: "",
                                    it.taxaMax?.let { v -> "%,.2f".format(java.util.Locale("pt", "BR"), v) } ?: "",
                                )
                            }
                        }
                        }
                    },
                )
            }
            if (false) /* v580 -- título já saiu daqui; item vazio só somava espaço */ item(key = "lanc-header") {
                com.bragro.mobile.ui.domain.CabecalhoLancamentos(total = prescricoes.size, aberto = lancAberto, titulo = "Prescrições") { lancAberto = !lancAberto }
            }
            // v278 (mockup v337) -- sem texto de lista vazia.
            if (lancAberto) items(prescricoes, key = { it.id }) { p ->
                com.bragro.mobile.ui.domain.ComSeta(p.id == prescricoes.first().id, ordem) { PrescricaoCard(
                    p = p,
                    expandido = (expandidoId ?: prescricoes.first().id) == p.id, // o primeiro já vem com o mapa aberto
                    onToggle = { expandidoId = if ((expandidoId ?: prescricoes.first().id) == p.id) "" else p.id },
                    exportando = exportandoId == p.id,
                    onExportarShp = {
                        viewModel.exportarShp(p.id) { bytes, erroMsg, filename ->
                            if (bytes != null) shareBinaryFile(context, bytes, filename, "application/zip")
                            else erroExportacao = erroMsg
                        }
                    },
                    onExportarIsoXml = {
                        viewModel.exportarIsoXml(p.id) { xml, erroMsg, filename ->
                            if (xml != null) shareTextFile(context, filename, "application/xml", xml)
                            else erroExportacao = erroMsg
                        }
                    },
                ) }
            }
        }
    }

    if (erroExportacao != null) {
        com.bragro.mobile.ui.theme.JanelaApp(
            onDismissRequest = { erroExportacao = null },
            title = { Text("Não foi possível exportar") },
            text = { Text(erroExportacao ?: "") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { erroExportacao = null }) { Text("Ok") }
            },
        )
    }
}

@Composable
private fun PrescricaoCard(
    p: PrescricaoData,
    expandido: Boolean,
    onToggle: () -> Unit,
    exportando: Boolean = false,
    onExportarShp: () -> Unit = {},
    onExportarIsoXml: () -> Unit = {},
) {
    // v582 (mockup aprovado, item 12) -- redesenho: baixar na linha do título, dados em blocos
    // internos, mapa com a taxa escrita e legenda, e mínima/média/máxima coloridas.
    val br = java.util.Locale("pt", "BR")
    var menuBaixar by remember { mutableStateOf(false) }
    fun curto(v: Double?): String = when {
        v == null -> "—"
        kotlin.math.abs(v) >= 1_000_000 -> "%,.1f mi".format(br, v / 1_000_000)
        kotlin.math.abs(v) >= 10_000 -> "%,.0f mil".format(br, v / 1_000)
        v % 1.0 == 0.0 -> "%,.0f".format(br, v)
        else -> "%,.1f".format(br, v)
    }
    val un = p.unidadeTaxa?.trim().orEmpty()
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            com.bragro.mobile.ui.domain.TituloBloco(com.bragro.mobile.ui.domain.exibirTexto(p.nome), Modifier.clickable { onToggle() }) {
                if (exportando) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else androidx.compose.foundation.layout.Box {
                    androidx.compose.material3.IconButton(onClick = { menuBaixar = true }, modifier = Modifier.size(32.dp)) {
                        com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Download, contentDescription = "Baixar para a máquina", tint = MaterialTheme.colorScheme.onSurface, size = 19.dp)
                    }
                    com.bragro.mobile.ui.theme.MenuSuspenso(expanded = menuBaixar, onDismissRequest = { menuBaixar = false }) {
                        com.bragro.mobile.ui.theme.DropdownMenuItem(text = { Text("Arquivo SHP") }, onClick = { menuBaixar = false; onExportarShp() })
                        com.bragro.mobile.ui.theme.DropdownMenuItem(text = { Text("Arquivo ISO-XML") }, onClick = { menuBaixar = false; onExportarIsoXml() })
                    }
                }
            }
            val dados = listOf("Produto" to p.produto, "Safra" to p.safra, "Cultura" to p.cultura).mapNotNull { (n, v) -> v?.takeIf { it.isNotBlank() }?.let { n to com.bragro.mobile.ui.domain.exibirTexto(it) } }
            if (dados.isNotEmpty()) com.bragro.mobile.ui.domain.GradeValores(dados, colunas = 3, emBlocos = true)
            if (expandido) {
                com.bragro.mobile.ui.domain.TituloBloco("Quanto aplicar em cada parte", tamanho = 14f)
                PrescricaoMap(p)
                val taxas = remember(p.id) { parseFeatures(p.geojson).mapNotNull { it.second } }
                val menor = p.taxaMin ?: taxas.minOrNull() ?: 0.0; val maior = p.taxaMax ?: taxas.maxOrNull() ?: 0.0
                fun parte(v: Double) = if (maior <= menor) 0 else ((v - menor) / (maior - menor)).let { if (it < 1.0 / 3) 0 else if (it < 2.0 / 3) 1 else 2 }
                Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Pouco", "Médio", "Muito").forEachIndexed { k, r ->
                        val grupo = taxas.filter { parte(it) == k }
                        androidx.compose.foundation.layout.Box(Modifier.weight(1f)) { com.bragro.mobile.ui.domain.BlocoInterno(Modifier.fillMaxHeight(), recuo = 9.dp, espaco = 2.dp, tom = -1) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                androidx.compose.foundation.layout.Box(Modifier.size(12.dp).background(androidx.compose.ui.graphics.Color(corPorTaxa(k / 2.0, 0.0, 1.0)), androidx.compose.foundation.shape.RoundedCornerShape(3.dp)))
                                Text(r, fontSize = 13.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            }
                            Text(if (grupo.isEmpty()) "—" else if (grupo.min() == grupo.max()) "${curto(grupo.min())} $un" else "${curto(grupo.min())} a ${curto(grupo.max())} $un", fontSize = 12.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } }
                    }
                }
            }
            com.bragro.mobile.ui.domain.GradeValores(
                listOf("Mínima" to curto(p.taxaMin), "Média" to curto(p.taxaMedia), "Máxima" to curto(p.taxaMax)),
                colunas = 3, emBlocos = true,
            ) { n, _ -> when (n) { "Mínima" -> MaterialTheme.colorScheme.primary; "Máxima" -> com.bragro.mobile.ui.domain.corAtencao(); else -> androidx.compose.ui.graphics.Color.Unspecified } }
            Text("Cada quadrado é uma parte do talhão. O número é a dose da máquina naquele lugar.", fontSize = 12.5.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Mapa nativo (osmdroid, MAPNIK) das zonas de uma prescrição -- um polígono
 * por Feature, colorido pela taxa (gradiente verde->vermelho, mesma fórmula
 * do site). Sem overlay de contorno grosso: fillAlpha mais alto que
 * BoundariesMap (aqui a COR é a informação, não só o contorno). */
@Composable
private fun PrescricaoMap(p: PrescricaoData) {
    val zonas = remember(p.id) { parseFeatures(p.geojson) }
    val minTaxa = p.taxaMin ?: zonas.mapNotNull { it.second }.minOrNull() ?: 0.0
    val maxTaxa = p.taxaMax ?: zonas.mapNotNull { it.second }.maxOrNull() ?: 0.0
    if (zonas.isEmpty()) {
        Text("Sem zonas geográficas nesta prescrição.", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(8.dp))
        return
    }
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(230.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp)),
        factory = { ctx ->
            MapView(ctx).apply {
                // v491 (plataforma v542) -- mapa comum (satélite só no cadastro de Fazendas).
                setTileSource(MapaBRAgro.fonte)
                setMultiTouchControls(true)
                controller.setZoom(15.0)
            }
        },
        update = { mv ->
            mv.overlays.clear()
            val allPoints = mutableListOf<GeoPoint>()
            zonas.forEach { (points, taxa) ->
                val cor = corPorTaxa(taxa, minTaxa, maxTaxa)
                val polygon = OsmPolygon(mv)
                polygon.setPoints(points)
                polygon.setStrokeColor(android.graphics.Color.parseColor("#1e293b"))
                polygon.setStrokeWidth(2f)
                // fillOpacity 0.55 do site -- 0.55*255 ~= 140 (0x8C).
                // 0x8C000000 excede Int.MAX_VALUE como literal (Kotlin o
                // trata como Long) -- .toInt() reinterpreta os mesmos 32
                // bits como Int (com sinal), igual Java faria implicitamente.
                polygon.setFillColor((cor and 0x00FFFFFF) or 0xD9000000.toInt())
                mv.overlays.add(polygon)
                // v582 -- a taxa escrita no meio de cada parte.
                if (taxa != null && points.isNotEmpty() && zonas.size <= 40) mv.overlays.add(object : org.osmdroid.views.overlay.Overlay() {
                    private val centro = GeoPoint(points.map { it.latitude }.average(), points.map { it.longitude }.average())
                    private val tinta = android.graphics.Paint().apply { isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER; textSize = 13f * mv.resources.displayMetrics.scaledDensity; isFakeBoldText = true; color = android.graphics.Color.parseColor("#1E293B") }
                    private val tintaUn = android.graphics.Paint(tinta).apply { textSize = 10f * mv.resources.displayMetrics.scaledDensity; isFakeBoldText = false }
                    private val ponto = android.graphics.Point()
                    override fun draw(c: android.graphics.Canvas, m: MapView, sombra: Boolean) {
                        if (sombra) return
                        m.projection.toPixels(centro, ponto)
                        c.drawText(if (taxa >= 10_000) "%,.0f mil".format(java.util.Locale("pt", "BR"), taxa / 1000) else "%,.0f".format(java.util.Locale("pt", "BR"), taxa), ponto.x.toFloat(), ponto.y.toFloat(), tinta)
                        // v587 -- a unidade embaixo do número, quando o quadrado aparece grande o bastante.
                        val unidade = p.unidadeTaxa?.trim().orEmpty()
                        if (unidade.isNotBlank() && zonas.size <= 24) c.drawText(unidade, ponto.x.toFloat(), ponto.y + tintaUn.textSize * 1.25f, tintaUn)
                    }
                })
                allPoints.addAll(points)
            }
            if (allPoints.size > 2) mv.post { runCatching { mv.zoomToBoundingBox(org.osmdroid.util.BoundingBox.fromGeoPoints(allPoints), false, 30) } } // v582 -- o talhão inteiro à vista
            MapaBRAgro.credito(mv)
            mv.invalidate()
        },
        onRelease = { mapView -> mapView.onDetach() },
    )
}

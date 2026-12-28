package com.bragro.mobile.ui.domain

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.bragro.mobile.data.repo.ExtrasRepository
import com.bragro.mobile.ui.home.CaixaAviso
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.JanelaApp
import com.bragro.mobile.ui.theme.LinhaTextField
import com.bragro.mobile.ui.theme.OutlinedButton
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.TopoBarra
import com.bragro.mobile.ui.theme.appFieldColors
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/* v583 (mockup aprovado) -- Passaporte da carga: de onde veio a carga e as provas para o comprador.
 * Tudo é montado no servidor (o mesmo da plataforma); aqui só mostra e completa o que falta. */

private fun JsonElement?.t(): String = (this as? JsonPrimitive)?.takeIf { it !is JsonNull }?.contentOrNull.orEmpty()
private fun JsonObject.lista(k: String): List<JsonObject> = (this[k] as? JsonArray)?.mapNotNull { it as? JsonObject }.orEmpty()
private fun JsonObject.sim(k: String) = this[k].t() == "true"
private fun kg(v: String): String = v.toDoubleOrNull()?.takeIf { it > 0 }?.let { java.text.NumberFormat.getIntegerInstance(java.util.Locale("pt", "BR")).format(Math.round(it)) + " kg" } ?: "—"
private fun grau(v: String): String = v.toDoubleOrNull()?.let { "%.6f".format(java.util.Locale("pt", "BR"), it) } ?: "—"

/** Contorno dos talhões, encaixado no quadro sem deformar. */
@Composable
private fun MapaCarga(p: JsonObject) {
    val talhoes = remember(p) {
        p.lista("talhoes").mapNotNull { t ->
            val aneis = (t["aneis"] as? JsonArray).orEmpty().map { a -> (a as? JsonArray).orEmpty().mapNotNull { pt -> (pt as? JsonArray)?.let { x -> x.getOrNull(0).t().toDoubleOrNull()?.let { lon -> x.getOrNull(1).t().toDoubleOrNull()?.let { lat -> lon to lat } } } } }.filter { it.size >= 3 }
            if (aneis.isEmpty()) null else t["nome"].t() to aneis
        }
    }
    val verde = MaterialTheme.colorScheme.primary
    val texto = MaterialTheme.colorScheme.onSurface.toArgb()
    val forma = RoundedCornerShape(10.dp)
    if (talhoes.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(90.dp).clip(forma).background(verde.copy(alpha = 0.10f)), contentAlignment = Alignment.Center) {
            Text("Área ainda não desenhada no mapa", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    Canvas(Modifier.fillMaxWidth().height(165.dp).clip(forma).background(verde.copy(alpha = 0.10f)).semantics { contentDescription = "Desenho da área: ${talhoes.joinToString { it.first }}" }) {
        val pontos = talhoes.flatMap { it.second.flatten() }
        val x0 = pontos.minOf { it.first }; val x1 = pontos.maxOf { it.first }; val y0 = pontos.minOf { it.second }; val y1 = pontos.maxOf { it.second }
        val cx = (x0 + x1) / 2; val cy = (y0 + y1) / 2
        val k = Math.cos(Math.toRadians(cy))
        val folga = 18.dp.toPx()
        val escala = minOf((size.width - 2 * folga) / maxOf(1e-9, (x1 - x0) * k), (size.height - 2 * folga) / maxOf(1e-9, y1 - y0))
        fun pt(q: Pair<Double, Double>) = Offset((size.width / 2 + (q.first - cx) * k * escala).toFloat(), (size.height / 2 - (q.second - cy) * escala).toFloat())
        val tinta = android.graphics.Paint().apply { color = texto; textSize = 14.sp.toPx(); textAlign = android.graphics.Paint.Align.CENTER; isAntiAlias = true; typeface = android.graphics.Typeface.DEFAULT_BOLD }
        talhoes.forEach { (nome, aneis) ->
            aneis.forEach { anel ->
                val caminho = Path().apply { anel.forEachIndexed { i, q -> pt(q).let { if (i == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } }; close() }
                drawPath(caminho, verde.copy(alpha = 0.28f))
                drawPath(caminho, verde, style = Stroke(2.5.dp.toPx()))
            }
            val ps = aneis.flatten().map { pt(it) }
            drawContext.canvas.nativeCanvas.drawText(nome, (ps.minOf { it.x } + ps.maxOf { it.x }) / 2, (ps.minOf { it.y } + ps.maxOf { it.y }) / 2 + 5.dp.toPx(), tinta)
        }
    }
}

private fun qrBitmap(texto: String): Bitmap {
    val n = 420
    val m = QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, n, n)
    val px = IntArray(n * n) { i -> if (m[i % n, i / n]) android.graphics.Color.BLACK else android.graphics.Color.WHITE }
    return Bitmap.createBitmap(px, n, n, Bitmap.Config.RGB_565)
}

@Composable
private fun LinhaAcao(icone: ImageVector, texto: String, onClick: () -> Unit) {
    HorizontalDivider()
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconeNegrito(icone, contentDescription = null, tint = MaterialTheme.colorScheme.primary, size = 20.dp)
        Text(texto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

private const val PROVA_MAX = 3 * 1024 * 1024

/** Abre uma carga: mapa, o que falta e o envio para o comprador. */
@Composable
fun PassaporteJanela(romaneioId: String, onFechar: () -> Unit, onMudou: () -> Unit = {}) {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    val scope = rememberCoroutineScope()
    var dados by remember(romaneioId) { mutableStateOf<JsonObject?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    var versao by remember { mutableStateOf(0) }
    var trocando by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(romaneioId, versao) {
        // v587 (mockup aprovado, item 5) -- abre com o que já estava guardado e atualiza por trás.
        if (dados == null) dados = withContext(Dispatchers.IO) { com.bragro.mobile.data.CacheTela.ler(context, "passaporte_$romaneioId") } as? JsonObject
        repo.run("passaporte_ver", id = romaneioId).onSuccess { dados = it as? JsonObject; erro = null; withContext(Dispatchers.IO) { com.bragro.mobile.data.CacheTela.guardar(context, "passaporte_$romaneioId", it) } }.onFailure { erro = it.message ?: "Não foi possível abrir esta carga." }
    }
    fun aviso(t: String) = android.widget.Toast.makeText(context, t, android.widget.Toast.LENGTH_LONG).show()
    fun gravar(acao: suspend () -> Result<JsonElement?>) {
        ocupado = true
        scope.launch {
            acao().onSuccess { aviso(it.t().ifBlank { "Salvo." }); trocando = null; versao++; onMudou() }.onFailure { aviso(it.message ?: "Não foi possível salvar.") }
            ocupado = false
        }
    }
    fun arquivo(formato: String) {
        ocupado = true
        scope.launch {
            repo.run("passaporte_arquivo", id = romaneioId, campo = formato).onSuccess {
                val o = it as? JsonObject
                com.bragro.mobile.ui.util.shareBinaryFile(context, Base64.decode(o?.get("base64").t(), Base64.DEFAULT), o?.get("nome").t().ifBlank { "passaporte.pdf" }, if (formato == "pdf") "application/pdf" else "application/geo+json")
            }.onFailure { aviso(it.message ?: "Não foi possível gerar o arquivo.") }
            ocupado = false
        }
    }
    val p = dados?.get("passaporte") as? JsonObject
    val endereco = dados?.get("endereco").t()
    val fazenda = p?.get("fazenda") as? JsonObject
    val itens = p?.lista("itens").orEmpty()
    val faltam = itens.count { !it.sim("ok") }
    fun enviar() {
        if (endereco.isBlank()) { aviso(if (faltam == 1) "Complete o item que falta para enviar." else "Complete os $faltam itens que faltam para enviar."); return }
        val envio = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "Passaporte da carga · Romaneio ${p?.get("romaneio").t()}\n$endereco") }
        context.startActivity(Intent.createChooser(envio, "Enviar para o comprador"))
    }
    val escolherProva = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        val id = fazenda?.get("id").t()
        if (uri != null && id.isNotBlank()) gravar {
            val (nome, bytes) = withContext(Dispatchers.IO) {
                val cr = context.contentResolver
                val n = runCatching { cr.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0) else null } }.getOrNull()
                (n ?: "comprovante") to runCatching { cr.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
            }
            when {
                bytes == null -> Result.failure(IllegalStateException("Não consegui ler o arquivo."))
                bytes.size > PROVA_MAX -> Result.failure(IllegalStateException("O arquivo precisa ter até 3 MB."))
                else -> repo.run("passaporte_prova", campo = id, value = Base64.encodeToString(bytes, Base64.NO_WRAP), itens = listOf(mapOf("nome" to nome)))
            }
        }
    }

    JanelaApp(
        onDismissRequest = onFechar,
        modifier = Modifier.fillMaxWidth(0.94f),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
            TituloJanela("Passaporte da carga", onFechar = onFechar, dica = "Junta as provas da carga para o comprador. Quem confirma a regra europeia é o exportador.") {
                if (ocupado) CircularProgressIndicator(Modifier.padding(horizontal = 12.dp).size(20.dp), strokeWidth = 2.dp)
                else if (p != null) IconButton(onClick = { enviar() }) { IconeNegrito(Icons.Outlined.Share, contentDescription = "Enviar para o comprador", tint = if (endereco.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f) else MaterialTheme.colorScheme.primary, size = 23.dp) }
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (p == null) { if (erro != null) Text(erro!!, fontSize = 14.sp) else CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally).padding(24.dp).size(24.dp), strokeWidth = 2.dp) }
                else {
                    TituloBloco(listOf("Romaneio ${p["romaneio"].t()}", p["cultura"].t()).filter { it.isNotBlank() }.joinToString(" · ")) { SituacaoTexto(if (faltam == 0) "Completo" else if (faltam == 1) "Falta 1" else "Faltam $faltam", if (faltam == 0) 0 else 1) }
                    MapaCarga(p)
                    GradeValores(listOf("Fazenda" to fazenda?.get("nome").t().ifBlank { "—" }, "Safra" to p["safra"].t().ifBlank { "—" }, "Latitude" to grau(p["latitude"].t()), "Longitude" to grau(p["longitude"].t())), emBlocos = true, espaco = 10.dp, cor = { _, _ -> MaterialTheme.colorScheme.onSurface })
                    if (endereco.isNotBlank()) {
                        val qr by produceState<Bitmap?>(null, endereco) { value = withContext(Dispatchers.Default) { qrBitmap(endereco) } }
                        BlocoInterno {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                qr?.let { Image(it.asImageBitmap(), contentDescription = "Código para ler com o celular", modifier = Modifier.size(190.dp).clip(RoundedCornerShape(8.dp)).background(Color.White)) }
                                Text("Quem lê vê só esta carga", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Preço e outras fazendas não aparecem.", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Column {
                        TituloBloco("O que o comprador pede", Modifier.padding(bottom = 8.dp)) { Text("${p["prontos"].t()} de ${itens.size} prontos", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        itens.forEach { i ->
                            val id = i["id"].t(); val ok = i.sim("ok")
                            val aqui = id == "comprador" || id == "car" || id == "prova"
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(i["titulo"].t(), fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(i["detalhe"].t(), fontSize = 12.5.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (ok && aqui) IconButton(onClick = { trocando = if (trocando == id) null else id }, modifier = Modifier.size(36.dp)) { IconeNegrito(Icons.Outlined.Edit, contentDescription = "Trocar ${i["titulo"].t()}", tint = MaterialTheme.colorScheme.onSurface, size = 17.dp) }
                                SituacaoTexto(if (ok) "Pronto" else "Falta", if (ok) 0 else 1)
                            }
                            if (aqui && (!ok || trocando == id)) Box(Modifier.padding(bottom = 10.dp)) {
                                when {
                                    id == "comprador" -> SearchableDropdownField(
                                        value = "", label = "Comprador", options = (dados?.get("compradores") as? JsonArray).orEmpty().map { it.t() }.map { it to exibirTexto(it) },
                                        onSelect = { v -> if (v.isNotBlank() && !ocupado) gravar { repo.run("passaporte_comprador", id = romaneioId, value = v) } }, placeholder = "Escolher o comprador", emptyOptionLabel = null,
                                    )
                                    fazenda == null -> Text("Informe a fazenda no romaneio primeiro.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    id == "car" -> {
                                        var car by remember(versao) { mutableStateOf("") }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            LinhaTextField(value = car, onValueChange = { car = it.uppercase() }, label = { Text("Número do CAR") }, placeholder = { Text("GO-5200000-...") }, singleLine = true, colors = appFieldColors(), modifier = Modifier.weight(1f))
                                            SalvarIcone(onClick = { gravar { repo.run("passaporte_car", campo = fazenda["id"].t(), value = car) } }, enabled = car.isNotBlank() && !ocupado)
                                        }
                                    }
                                    else -> OutlinedButton(onClick = { escolherProva.launch(arrayOf("application/pdf", "image/jpeg", "image/png")) }, enabled = !ocupado, modifier = Modifier.fillMaxWidth()) { Text("Escolher o arquivo (PDF ou foto, até 3 MB)") }
                                }
                            }
                        }
                    }
                    Column {
                        TituloBloco("Arquivos", Modifier.padding(bottom = 8.dp))
                        LinhaAcao(Icons.Outlined.Description, "Documento em PDF") { if (!ocupado) arquivo("pdf") }
                        LinhaAcao(Icons.Outlined.Map, "Desenho da área (arquivo GeoJSON)") { if (!ocupado) arquivo("geojson") }
                        if (endereco.isNotBlank()) LinhaAcao(IconesVazados.Link, "Copiar o endereço (vale por 1 ano)") {
                            context.getSystemService(android.content.ClipboardManager::class.java)?.setPrimaryClip(android.content.ClipData.newPlainText("Passaporte da carga", endereco))
                            aviso("Endereço copiado.")
                        }
                    }
                    CaixaAviso("lembrete", Icons.Outlined.WarningAmber, "O passaporte junta as provas. Quem confirma a regra europeia é o exportador.", forte = false)
                }
            }
        },
        confirmButton = {},
    )
}

/** Lista das cargas, com quantos itens estão prontos. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassaporteScreen() {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    fun emLista(e: JsonElement?) = (e as? JsonArray)?.mapNotNull { x -> x as? JsonObject }
    var cargas by remember { mutableStateOf(emLista(com.bragro.mobile.data.CacheTela.ler(context, "passaporte_lista"))) }
    var erro by remember { mutableStateOf<String?>(null) }
    var versao by remember { mutableStateOf(0) }
    var aberta by remember { mutableStateOf<String?>(null) }
    var soFalta by remember { mutableStateOf(false) }
    val ordem = rememberOrdem("passaporte", padrao = true)
    LaunchedEffect(versao) {
        repo.run("passaporte_lista").onSuccess { cargas = emLista(it).orEmpty(); erro = null; withContext(Dispatchers.IO) { com.bragro.mobile.data.CacheTela.guardar(context, "passaporte_lista", it) } }.onFailure { erro = it.message ?: "Sem conexão." }
    }
    Scaffold(
        topBar = {
            TopoBarra(
                navigationIcon = { BackNavButton() },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Passaporte da carga", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        com.bragro.mobile.ui.theme.DicaInfo("CAR e comprovante da área são cadastrados uma vez por fazenda e valem para todas as cargas dela.")
                    }
                },
            )
        },
    ) { margem ->
        fun incompleta(c: JsonObject) = (c["prontos"].t().toIntOrNull() ?: 0) < (c["total"].t().toIntOrNull() ?: 7)
        val lista = cargas?.filter { !soFalta || incompleta(it) }?.porData(ordem.value) { it["dataIso"].t() }
        LazyColumn(Modifier.fillMaxSize().padding(margem), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // v587 (mockup aprovado, item 4) -- o ícone do topo virou dois botões com a quantidade.
            if (!cargas.isNullOrEmpty()) item {
                OpcoesPadrao(
                    listOf(OpcaoPadrao("todas", "Todas · ${cargas!!.size}"), OpcaoPadrao("falta", "Só o que falta · ${cargas!!.count { incompleta(it) }}")),
                    selecionada = if (soFalta) "falta" else "todas",
                ) { soFalta = it == "falta" }
            }
            when {
                lista == null -> item { if (erro != null) Text(erro!!, fontSize = 14.sp) else Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp) } }
                lista.isEmpty() -> item { Text(if (cargas.isNullOrEmpty()) "Nenhum romaneio lançado." else "Todas as cargas estão completas.", fontSize = 14.sp) }
                else -> items(lista, key = { it["id"].t() }) { c -> ComSeta(c === lista.first(), ordem) {
                    val prontos = c["prontos"].t().toIntOrNull() ?: 0; val total = c["total"].t().toIntOrNull() ?: 7; val falta = total - prontos
                    Card(Modifier.fillMaxWidth().clickable { aberta = c["id"].t() }) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            TituloBloco("Romaneio ${c["romaneio"].t()}") { SituacaoTexto(if (falta == 0) "Completo" else if (falta == 1) "Falta 1" else "Faltam $falta", if (falta == 0) 0 else 1) }
                            val corProntos = corStatus(if (falta == 0) 0 else 1)
                            // Cultura, fazenda e talhões vêm separados do servidor novo; do antigo vêm juntos em "subtitulo".
                            val separado = c.containsKey("cultura")
                            GradeValores(listOfNotNull(
                                if (separado) "Cultura" to c["cultura"].t().ifBlank { "—" } else "Carga" to c["subtitulo"].t().ifBlank { "—" },
                                if (separado) "Fazenda" to c["fazenda"].t().ifBlank { "—" } else null,
                                "Peso" to kg(c["pesoKg"].t()), "Placa" to c["placa"].t().ifBlank { "—" }, "Saída" to c["data"].t(), "Prontos" to "$prontos de $total",
                                if (separado && c["talhoes"].t().isNotBlank()) "Talhões" to c["talhoes"].t() else null,
                            ), emBlocos = true, espaco = 10.dp, cor = { n, _ -> if (n == "Prontos") corProntos else if (n == "Peso") corStatus(0) else MaterialTheme.colorScheme.onSurface })
                        }
                    }
                } }
            }
        }
    }
    aberta?.let { id -> PassaporteJanela(id, onFechar = { aberta = null }, onMudou = { versao++ }) }
}

package com.bragro.mobile.ui.admin

import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Login
import kotlinx.serialization.json.doubleOrNull
import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import com.bragro.mobile.ui.theme.TopoBarra as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material.icons.outlined.Check
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.repo.SecurityRepository
import com.bragro.mobile.ui.i18n.Text
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** v134 -- Painel do dono no app (mesmos números do /admin do site), só
 * para o dono da plataforma (ehDonoDaPlataforma no servidor). */
class PainelDonoViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SecurityRepository(app)
    var dados = mutableStateOf<JsonObject?>(null)
        private set
    var carregando = mutableStateOf(false)
        private set
    var erro = mutableStateOf<String?>(null)
        private set

    fun carregar() {
        carregando.value = true
        viewModelScope.launch {
            val r = repo.run("admin_panel")
            carregando.value = false
            r.onSuccess { dados.value = it?.jsonObject; erro.value = null }.onFailure { erro.value = it.message }
        }
    }

    // v452 (mockup aprovado, D) -- prorrogar/ativar em 1 toque.
    var ocupado = mutableStateOf<String?>(null)
        private set
    fun prorrogar(orgId: String, dias: Int) = acao(orgId) { repo.run("admin_prorrogar", orgId = orgId, dias = dias) }
    fun ativar(orgId: String) = acao(orgId) { repo.run("admin_ativar", orgId = orgId) }
    private fun acao(orgId: String, f: suspend () -> Result<kotlinx.serialization.json.JsonElement?>) {
        ocupado.value = orgId
        viewModelScope.launch {
            f().onFailure { erro.value = it.message }
            ocupado.value = null
            carregar()
        }
    }

    // v452 (mockup aprovado, A) -- link de teste personalizado.
    var linkTeste = mutableStateOf<String?>(null)
        private set
    fun novoTeste(cliente: String, dias: Int, validade: Int) {
        viewModelScope.launch {
            repo.run("admin_novo_teste", cliente = cliente, dias = dias, validadeDias = validade)
                .onSuccess { linkTeste.value = it?.jsonObject?.get("link")?.jsonPrimitive?.contentOrNull }
                .onFailure { erro.value = it.message }
        }
    }
}

// v587 -- cores da paleta aprovada.
private val Laranja: Color @Composable get() = com.bragro.mobile.ui.domain.corStatus(2)
private val Amarelo: Color @Composable get() = com.bragro.mobile.ui.domain.corStatus(1)

/** v283 -- ok = verde, warn = amarelo, bad = laranja (sem vermelho). */
@Composable
private fun corTom(tom: String): Color = when (tom.lowercase()) {
    "ok", "green", "verde" -> MaterialTheme.colorScheme.primary
    "warn", "warning", "yellow", "amarelo" -> Amarelo
    "bad", "over", "danger", "red", "erro", "critical" -> Laranja
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun tamanho(b: Double): String = when {
    b >= 1024.0 * 1024 * 1024 -> "%.1f GB".format(b / (1024.0 * 1024 * 1024))
    b >= 1024.0 * 1024 -> "%.0f MB".format(b / (1024.0 * 1024))
    b >= 1024.0 -> "%.0f KB".format(b / 1024.0)
    else -> "%.0f B".format(b)
}

@Composable
private fun Selo(texto: String, ligado: Boolean, info: String = texto) {
    SeloIcone(texto, if (ligado) MaterialTheme.colorScheme.primary else Laranja, ligado, info)
}

/** v292 (mockup v386) -- rótulos viram ícones: ✔ verde = tudo certo, ⚠ laranja/amarelo =
 * precisa atenção. Contagens (9/9, 2/5) ficam ao lado; o texto vai na descrição do ícone. */
@Composable
private fun SeloIcone(texto: String, cor: Color, ok: Boolean, info: String = texto) {
    val num = Regex("\\d+\\s*/\\s*\\d+").find(texto)?.value?.replace(" ", "")
    // v488 (mockup aprovado, item 2) -- tocar no ícone abre um balão com a informação.
    var balao by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    if (balao) androidx.compose.ui.window.Popup(
        alignment = Alignment.TopEnd,
        offset = androidx.compose.ui.unit.IntOffset(0, 60),
        onDismissRequest = { balao = false },
    ) {
        Text(
            info.ifBlank { if (ok) "Tudo certo." else "Precisa de atenção." },
            color = com.bragro.mobile.ui.theme.balaoCores().second,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.widthIn(max = 260.dp)
                .background(com.bragro.mobile.ui.theme.balaoCores().first, androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
        )
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { balao = !balao }) {
        com.bragro.mobile.ui.theme.IconeForte(
            if (ok) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber,
            contentDescription = texto,
            tint = cor,
            modifier = Modifier.size(18.dp),
        )
        if (num != null) {
            Spacer(Modifier.width(4.dp))
            Text(num, color = cor, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Bloco(titulo: String, direita: (@Composable () -> Unit)? = null, jaAberto: Boolean = false, conteudo: @Composable () -> Unit) {
    com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth()) {
        // v275 (mockup v330) -- margem interna: nada encostado na borda.
        // v289 (mockup v377) -- todo bloco começa recolhido: título e resumo à direita; tocar abre/fecha.
        var aberto by androidx.compose.runtime.saveable.rememberSaveable(titulo.substringBefore(" (")) { androidx.compose.runtime.mutableStateOf(jaAberto) }
        androidx.compose.foundation.layout.Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { aberto = !aberto }.padding(vertical = 2.dp)) {
                Text(titulo, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                direita?.invoke()
                Spacer(Modifier.width(8.dp))
                com.bragro.mobile.ui.domain.CantoL(aberto)
            }
            if (aberto) {
                Spacer(Modifier.height(6.dp))
                conteudo()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PainelDonoScreen(onBack: () -> Unit, viewModel: PainelDonoViewModel = viewModel()) {
    // v473 (mockup aprovado, igual à plataforma v486/v505) -- pede a senha do
    // dono para entrar; vale por 2 horas enquanto o app estiver aberto.
    var liberado by remember { mutableStateOf(PainelLiberacao.valido()) }
    if (!liberado) {
        EntrarPainelApp(onBack = onBack, onLiberado = { liberado = true })
        return
    }
    PainelDonoConteudo(onBack, viewModel)
}

private object PainelLiberacao {
    @Volatile var ate: Long = 0L
    fun valido() = System.currentTimeMillis() < ate
}

@Composable
private fun EntrarPainelApp(onBack: () -> Unit, onLiberado: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val repo = remember { com.bragro.mobile.data.repo.ExtrasRepository(context) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var senha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    fun entrar() {
        if (senha.isBlank() || busy) return
        busy = true
        scope.launch {
            repo.run("painel_entrar", senha = senha)
                .onSuccess { r ->
                    val o = r as? kotlinx.serialization.json.JsonObject
                    val ok = (o?.get("ok") as? kotlinx.serialization.json.JsonPrimitive)?.content == "true"
                    if (ok) {
                        val ms = (o?.get("validadeMs") as? kotlinx.serialization.json.JsonPrimitive)?.content?.toLongOrNull() ?: 7_200_000L
                        PainelLiberacao.ate = System.currentTimeMillis() + ms
                        onLiberado()
                    } else erro = (o?.get("erro") as? kotlinx.serialization.json.JsonPrimitive)?.content ?: "Senha incorreta."
                }
                .onFailure { erro = it.message ?: "Não foi possível conferir a senha." }
            busy = false
        }
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center) {
        com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Painel do dono", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    androidx.compose.material3.IconButton(onClick = onBack) {
                        com.bragro.mobile.ui.theme.IconeForte(androidx.compose.material.icons.Icons.Outlined.ChevronLeft, contentDescription = "Voltar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    androidx.compose.material3.IconButton(onClick = { entrar() }, enabled = !busy && senha.isNotBlank()) {
                        if (busy) androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        else com.bragro.mobile.ui.theme.IconeForte(androidx.compose.material.icons.Icons.Outlined.Login, contentDescription = "Entrar", tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Text("Confirme sua senha para entrar.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                androidx.compose.material3.OutlinedTextField(
                    value = senha, onValueChange = { senha = it }, singleLine = true, label = { Text("Senha") },
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                )
                erro?.let { Text(it, color = com.bragro.mobile.ui.domain.corAtencao()) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PainelDonoConteudo(onBack: () -> Unit, viewModel: PainelDonoViewModel) {
    LaunchedEffect(Unit) { viewModel.carregar() }
    val d by viewModel.dados
    val carregando by viewModel.carregando
    val erro by viewModel.erro

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Column {
                        com.bragro.mobile.ui.domain.BackNavButton()
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Column {
                            Text("Painel do dono", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (carregando && d == null) item { CircularProgressIndicator() }
            if (erro != null) item { Text(erro!!, color = Laranja) }
            val dados = d ?: return@LazyColumn
            fun s(k: String) = dados[k]?.jsonPrimitive?.contentOrNull
            fun n(k: String) = dados[k]?.jsonPrimitive?.intOrNull ?: 0
            val bancoNoAr = dados["bancoNoAr"]?.jsonPrimitive?.booleanOrNull == true
            item {
                Bloco("Versão no ar", direita = { Selo("no ar", true) }, jaAberto = true) {
                    // v587 (mockup aprovado, item 3) -- versão e código numa linha só.
                    com.bragro.mobile.ui.domain.BlocoInterno(recuo = 10.dp, tom = -1) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(s("versaoMensagem")?.lineSequence()?.firstOrNull()?.trim()?.ifBlank { null } ?: "BRAgro", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text(s("versao") ?: "—", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                }
            }
            item {
                Bloco("Resumo", direita = { Text("${n("clientesEmTeste")} em teste", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }, jaAberto = true) {
                    val backup = s("ultimoBackup")?.let { com.bragro.mobile.ui.seguranca.formatIsoPublico(it) } ?: "—"
                    val bytes = dados["bancoBytes"]?.jsonPrimitive?.doubleOrNull
                    com.bragro.mobile.ui.domain.GradeValores(
                        listOf(
                            "Clientes pagantes" to n("clientesPagantes").toString(), "Em teste" to n("clientesEmTeste").toString(),
                            "Faturas em aberto" to n("faturasEmAberto").toString(), "Pendências" to n("pendencias").toString(),
                            "Banco" to if (bancoNoAr) "No ar" else "Fora do ar", "Robôs (7 dias)" to n("robos7Dias").toString(),
                            "Tamanho do banco" to (bytes?.let { tamanho(it) } ?: "—"), "Backups guardados" to n("backupsGuardados").toString(),
                            "Último backup" to backup,
                        ),
                        cor = { nome, v ->
                            when (nome) {
                                "Banco" -> com.bragro.mobile.ui.domain.corStatus(if (bancoNoAr) 0 else 2)
                                "Faturas em aberto", "Pendências" -> com.bragro.mobile.ui.domain.corStatus(if (v == "0") 0 else 2)
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        },
                    )
                }
            }
            fun lista(k: String) = (dados[k] as? kotlinx.serialization.json.JsonArray) ?: kotlinx.serialization.json.JsonArray(emptyList())
            fun JsonObject.t(k: String) = this[k]?.jsonPrimitive?.contentOrNull ?: ""
            val verificacoes = lista("verificacoes")
            if (verificacoes.isNotEmpty()) item {
                val ok = verificacoes.count { it.jsonObject.t("tom") == "ok" }
                Bloco("Verificações automáticas", direita = { Selo("$ok/${verificacoes.size}", ok == verificacoes.size) }) {
                    verificacoes.forEachIndexed { i, el ->
                        val o = el.jsonObject
                        if (i > 0) HorizontalDivider()
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(o.t("nome"), style = MaterialTheme.typography.bodyMedium)
                                if (o.t("detalhe").isNotBlank()) Text(o.t("detalhe"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            SeloIcone(o.t("rotulo"), corTom(o.t("tom")), o.t("tom").lowercase() in setOf("ok", "green", "verde")) // v292
                        }
                    }
                }
            }
            val limites = lista("limites")
            if (limites.isNotEmpty()) item {
                Bloco("Limites de uso") {
                    limites.forEachIndexed { i, el ->
                        val o = el.jsonObject
                        if (i > 0) HorizontalDivider()
                        val usado = o["usado"]?.jsonPrimitive?.doubleOrNull
                        val limite = o["limite"]?.jsonPrimitive?.doubleOrNull
                        val un = o.t("unidade").let { if (it == "count") "" else it }
                        fun fmt(v: Double?) = when {
                            v == null -> "—"
                            un.equals("bytes", true) || un.equals("B", true) -> tamanho(v)
                            v == Math.floor(v) -> "%,.0f".format(java.util.Locale("pt", "BR"), v) + if (un.isNotBlank()) " $un" else ""
                            else -> "%,.1f".format(java.util.Locale("pt", "BR"), v) + if (un.isNotBlank()) " $un" else ""
                        }
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(o.t("rotulo"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${fmt(usado)} / ${fmt(limite)}", style = MaterialTheme.typography.labelSmall, color = corTom(o.t("nivel")))
                            }
                            if (usado != null && limite != null && limite > 0) {
                                androidx.compose.material3.LinearProgressIndicator(
                                    progress = { (usado / limite).toFloat().coerceIn(0f, 1f) },
                                    color = corTom(o.t("nivel")),
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
            val integracoes = dados["integracoes"]?.jsonArray ?: kotlinx.serialization.json.JsonArray(emptyList())
            item {
                val ligadas = integracoes.count { it.jsonObject["ligado"]?.jsonPrimitive?.booleanOrNull == true }
                Bloco("Integrações do sistema", direita = { Selo("$ligadas/${integracoes.size} ligadas", ligadas == integracoes.size) }) {
                    integracoes.forEachIndexed { i, el ->
                        val o = el.jsonObject
                        if (i > 0) HorizontalDivider()
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(o["rotulo"]?.jsonPrimitive?.contentOrNull ?: "", style = MaterialTheme.typography.bodyMedium)
                                Text(o["detalhe"]?.jsonPrimitive?.contentOrNull ?: "", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            val st = o["status"]?.jsonPrimitive?.contentOrNull ?: ""
                            val lig = o["ligado"]?.jsonPrimitive?.booleanOrNull == true
                            Selo(st, lig, info = (if (lig) "Ligado. " else "Falta configurar: ") + listOf(st, o["detalhe"]?.jsonPrimitive?.contentOrNull.orEmpty()).filter { it.isNotBlank() }.joinToString(" — "))
                        }
                    }
                }
            }
            val eventos = lista("eventos")
            item {
                Bloco("Eventos de segurança (${eventos.size})") {
                    if (eventos.isEmpty()) Text("Nenhum evento.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    eventos.forEachIndexed { i, el ->
                        val o = el.jsonObject
                        if (i > 0) HorizontalDivider()
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(o.t("tipo"), style = MaterialTheme.typography.bodyMedium)
                                if (o.t("detalhe").isNotBlank()) Text(o.t("detalhe"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            Text(com.bragro.mobile.ui.seguranca.formatIsoPublico(o.t("quando")), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            val erros = lista("erros")
            item {
                Bloco("Ocorrências / erros (${erros.size})", direita = { if (erros.isEmpty()) Selo("nenhum", true) }) {
                    erros.forEachIndexed { i, el ->
                        val o = el.jsonObject
                        if (i > 0) HorizontalDivider()
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Text(o.t("mensagem"), style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            val vezes = o["n"]?.jsonPrimitive?.intOrNull ?: 1
                            Text(
                                listOf(o.t("origem"), o.t("local"), "${vezes}×", com.bragro.mobile.ui.seguranca.formatIsoPublico(o.t("ultimo"))).filter { it.isNotBlank() }.joinToString(" · "),
                                style = MaterialTheme.typography.labelSmall,
                                color = Laranja,
                                maxLines = 2, overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            val app = dados["appAndroid"] as? JsonObject
            item {
                Bloco("App Android", direita = { Text(app?.t("versao")?.ifBlank { null } ?: "—", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }) {
                    if (app == null) Text("Nenhuma versão publicada.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    else com.bragro.mobile.ui.domain.GradeValores(listOf(
                        "Versão" to app.t("versao").ifBlank { "—" },
                        "Tamanho" to (app["tamanhoBytes"]?.jsonPrimitive?.doubleOrNull?.let { tamanho(it) } ?: "—"),
                        "Publicado" to com.bragro.mobile.ui.seguranca.formatIsoPublico(app.t("publicadoEm")),
                    ))
                }
            }
            val clientes = dados["clientes"]?.jsonArray ?: kotlinx.serialization.json.JsonArray(emptyList())
            // v452 (mockup aprovado, A) -- Novo teste: link personalizado com os dias escolhidos.
            item {
                var cliente by remember { mutableStateOf("") }
                var dias by remember { mutableStateOf("30") }
                var validade by remember { mutableStateOf("7") }
                // v477 (mockup aprovado) -- "Gerar link" vira a corrente verde vazada à direita do título.
                Bloco("Novo teste", direita = {
                    androidx.compose.material3.IconButton(
                        onClick = { viewModel.novoTeste(cliente.trim(), dias.toIntOrNull() ?: 30, validade.toIntOrNull() ?: 7) },
                        enabled = cliente.isNotBlank(),
                    ) {
                        com.bragro.mobile.ui.theme.IconeForte(com.bragro.mobile.ui.domain.IconesVazados.Link, contentDescription = "Gerar link", tint = if (cliente.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    }
                }) {
                    val link by viewModel.linkTeste
                    val ctx = androidx.compose.ui.platform.LocalContext.current
                    com.bragro.mobile.ui.theme.LinhaTextField(value = cliente, onValueChange = { cliente = it }, label = { Text("Cliente") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    // v458 -- um campo por linha.
                    com.bragro.mobile.ui.theme.LinhaTextField(value = dias, onValueChange = { dias = it.filter(Char::isDigit).take(3) }, label = { Text("Dias de teste") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    com.bragro.mobile.ui.theme.LinhaTextField(value = validade, onValueChange = { validade = it.filter(Char::isDigit).take(2) }, label = { Text("Link vale (dias)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (link != null) {
                        Text(link!!, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                        com.bragro.mobile.ui.theme.OutlinedButton(
                            onClick = {
                                val envio = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(android.content.Intent.EXTRA_TEXT, "Olá! Teste o BRAgro grátis por ${dias} dias: $link")
                                }
                                ctx.startActivity(android.content.Intent.createChooser(envio, "Enviar link de teste"))
                            },
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        ) { Text("Enviar (WhatsApp, e-mail...)") }
                    }
                }
            }
            item {
                Bloco("Clientes (${clientes.size})") {
                    clientes.forEachIndexed { i, el ->
                        val o = el.jsonObject
                        if (i > 0) HorizontalDivider()
                        val abertas = o["faturasEmAberto"]?.jsonPrimitive?.intOrNull ?: 0
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Text(o["nome"]?.jsonPrimitive?.contentOrNull ?: "", modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                (o["situacao"]?.jsonPrimitive?.contentOrNull ?: "") + if (abertas > 0) " · $abertas em aberto" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (abertas > 0) Laranja else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        // v452 (mockup aprovado, D) -- prorrogar o teste ou ativar o plano.
                        val orgId = o["id"]?.jsonPrimitive?.contentOrNull
                        if (orgId != null && o["emTeste"]?.jsonPrimitive?.booleanOrNull == true) {
                            val ocupado by viewModel.ocupado
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                                com.bragro.mobile.ui.theme.OutlinedButton(onClick = { viewModel.prorrogar(orgId, 7) }, enabled = ocupado == null, modifier = Modifier.weight(1f)) { Text("+7 dias") }
                                com.bragro.mobile.ui.theme.OutlinedButton(onClick = { viewModel.prorrogar(orgId, 15) }, enabled = ocupado == null, modifier = Modifier.weight(1f)) { Text("+15 dias") }
                                androidx.compose.material3.IconButton(onClick = { viewModel.ativar(orgId) }, enabled = ocupado == null) {
                                    com.bragro.mobile.ui.theme.IconeForte(androidx.compose.material.icons.Icons.Outlined.CheckCircle, contentDescription = "Ativar plano", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

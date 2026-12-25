package com.bragro.mobile.ui.settings

import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Box
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Switch
import androidx.compose.material.icons.outlined.Settings
import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.PhoneIphone
import androidx.compose.material.icons.outlined.MenuBook
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.OutlinedButton
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.repo.SettingsRepository
import com.bragro.mobile.ui.util.openInCustomTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SettingsRepository(app)

    var data = mutableStateOf<JsonObject?>(null)
        private set
    var loading = mutableStateOf(false)
        private set
    var saving = mutableStateOf(false)
        private set
    var errorMessage = mutableStateOf<String?>(null)
        private set

    fun load() {
        loading.value = true
        viewModelScope.launch {
            val result = repo.run("get")
            loading.value = false
            result.onSuccess { data.value = it?.jsonObject }.onFailure { errorMessage.value = it.message }
        }
    }

    fun saveOrg(name: String, toleranciaPct: Double, onDone: (Boolean) -> Unit) {
        saving.value = true
        viewModelScope.launch {
            val result = repo.run("update_org", name = name, toleranciaPct = toleranciaPct)
            saving.value = false
            result.onSuccess { load(); onDone(true) }.onFailure { errorMessage.value = it.message; onDone(false) }
        }
    }

    fun saveNotifications(
        telegramBotToken: String, telegramChatId: String,
        whatsappPhoneId: String, whatsappToken: String, whatsappTo: String,
        channelPush: Boolean, channelTelegram: Boolean, channelWhatsapp: Boolean,
        frotaManutencao: Boolean, romaneioDiario: Boolean, estoqueMinimo: Boolean,
        clima: Boolean,
        onDone: (Boolean) -> Unit,
    ) {
        saving.value = true
        viewModelScope.launch {
            val result = repo.run(
                "update_notifications",
                notifTelegramBotToken = telegramBotToken, notifTelegramChatId = telegramChatId,
                notifWhatsappPhoneId = whatsappPhoneId, notifWhatsappToken = whatsappToken, notifWhatsappTo = whatsappTo,
                notifChannelPush = channelPush, notifChannelTelegram = channelTelegram, notifChannelWhatsapp = channelWhatsapp,
                notifFrotaManutencao = frotaManutencao, notifRomaneioDiario = romaneioDiario, notifEstoqueMinimo = estoqueMinimo,
                notifClima = clima,
            )
            saving.value = false
            result.onSuccess { load(); onDone(true) }.onFailure { errorMessage.value = it.message; onDone(false) }
        }
    }

    fun sendTest(channel: String, onResult: (String?, Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repo.run("send_test", channel = channel)
            result.onSuccess {
                val obj = it?.jsonObject
                onResult(obj?.get("mensagem")?.jsonPrimitive?.contentOrNull, obj?.get("ok")?.jsonPrimitive?.booleanOrNull ?: false)
            }.onFailure { onResult(it.message, false) }
        }
    }

    fun billingCheckout(plano: String, onUrl: (String?) -> Unit) {
        viewModelScope.launch {
            val result = repo.run("billing_checkout", plano = plano)
            result.onSuccess { onUrl(it?.jsonObject?.get("url")?.jsonPrimitive?.contentOrNull) }
                .onFailure { errorMessage.value = it.message; onUrl(null) }
        }
    }

    fun billingPortal(onUrl: (String?) -> Unit) {
        viewModelScope.launch {
            val result = repo.run("billing_portal")
            result.onSuccess { onUrl(it?.jsonObject?.get("url")?.jsonPrimitive?.contentOrNull) }
                .onFailure { errorMessage.value = it.message; onUrl(null) }
        }
    }
}

// Réplica 100% nativa de Configurações (src/app/(app)/configuracoes/) --
// pedido explícito e repetido do usuário ("não use nada para redirecionar,
// quero ele fixo nesse app"). As 2 únicas exceções que ABREM o navegador
// são os botões de Assinatura (Stripe Checkout/Portal): páginas de
// pagamento hospedadas são inerentemente web por exigência do próprio
// Stripe (PCI compliance) -- não dá pra reimplementar isso nativamente sem
// reconstruir um checkout de cartão do zero. Todo o resto (Organização,
// Notificações) é tela nativa de verdade.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = viewModel()) {
    LaunchedEffect(Unit) { viewModel.load() }
    val data by viewModel.data
    val loading by viewModel.loading
    val saving by viewModel.saving
    val error by viewModel.errorMessage
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        com.bragro.mobile.ui.domain.BackNavButton()
                    }
                },
                // Seta+título uma linha abaixo + fonte verde -- mesmo padrão
                // já usado nos módulos (DomainListScreen/DomainFormScreen),
                // agora replicado aqui e em todos os títulos do app (pedido
                // do usuário: "rebaixe a seta e o título... troque a cor por
                // verde... em todos os títulos do mobile").
                title = { androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                    // v21 -- ícone verde do módulo ao lado do título.
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {

                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Configurações", color = MaterialTheme.colorScheme.onSurface)
                    }
                
                    }
                } },
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) { Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        // v1.6.14 (mockup v115, item 3) -- País/idioma/moeda só no login.
                        /* v275 (mockup v331) -- sem casinha na página inicial do módulo */
                    } } },
            )
        },
    ) { padding ->
        val org = data?.get("org")?.jsonObject
        if (loading && data == null) {
            Column(modifier = Modifier.fillMaxSize().padding(padding), verticalArrangement = Arrangement.Center) {
                Text("Carregando...", modifier = Modifier.padding(24.dp))
            }
            return@Scaffold
        }
        // v273 (mockup v328) -- em Configurações os campos de conta/login preenchem da esquerda.
        androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.theme.LocalValorEsquerda provides true) {
        LazyColumn(
            contentPadding = PaddingValues(18.dp, padding.calculateTopPadding() + 4.dp, 18.dp, 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (error != null) {
                item(key = "error") { Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 4.dp)) }
            }
            // "Aplicativo mobile" (Android + iOS) -- pedido do usuário
            // ("configurações: coloque os blocos android e ios como está na
            // plataforma"): mesmos 2 blocos que já existiam no site
            // (src/app/(app)/configuracoes/configuracoes-client.tsx),
            // replicados aqui de verdade (não é redirecionamento), mesmo
            // padrão das outras seções desta tela.
            // v417 (mockup aprovado) -- Ajuda: abre o guia da plataforma (precisa estar logado no navegador).
            item(key = "ajuda") {
                var guiaAberto by remember { mutableStateOf(false) }
                androidx.compose.foundation.layout.Row(
                    // v478 (mockup 2) -- ícone de livro; o guia abre dentro do app (sem novo login no navegador).
                    modifier = Modifier.fillMaxWidth().clickable { guiaAberto = true }.padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Text("Ajuda · Guia de uso", style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = { guiaAberto = true }) {
                        Icon(Icons.Outlined.MenuBook, contentDescription = "Guia de uso", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                    }
                }
                if (guiaAberto) GuiaUsoDialog(onFechar = { guiaAberto = false })
            }
            // v450 (mockup aprovado, 1A) -- Modo campo: alto contraste e toques grandes.
            item(key = "modo-campo") {
                val campo by com.bragro.mobile.ui.theme.ModoCampo.ativo.collectAsState()
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Modo campo", style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        Text("Fundo preto, letra branca grande e botões maiores (sol e luva).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    // v486 (mockup aprovado, item 13) -- ☀ no lugar da chave: verde = ligado.
                    IconButton(onClick = { com.bragro.mobile.ui.theme.ModoCampo.definir(context, !campo) }) {
                        Icon(Icons.Outlined.WbSunny, contentDescription = if (campo) "Modo campo ligado" else "Modo campo desligado", tint = if (campo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.size(22.dp))
                    }
                }
            }
            // v452 (mockup v453 aprovado, item 4) -- alertas no celular por usuário.
            item(key = "alertas-celular") { com.bragro.mobile.ui.domain.AlertasCelularBloco() }
            item(key = "seguranca-app") { SegurancaAppCard() }
            // v478 (mockup 2) -- um bloco só "Aplicativo mobile" com dois ícones (Android e iPhone/iPad).
            item(key = "app-mobile") {
                var qual by remember { mutableStateOf<String?>(null) }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text("Aplicativo mobile", style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, modifier = Modifier.weight(1f))
                            IconButton(onClick = { qual = if (qual == "android") null else "android" }) {
                                com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.domain.IconesVazados.Android, contentDescription = "Android", tint = if (qual == "android") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, size = 22.dp)
                            }
                            IconButton(onClick = { qual = if (qual == "ios") null else "ios" }) {
                                com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.domain.IconesVazados.Celular, contentDescription = "iPhone/iPad", tint = if (qual == "ios") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, size = 22.dp)
                            }
                        }
                        androidx.compose.runtime.CompositionLocalProvider(LocalSemMoldura provides true) {
                            when (qual) {
                                "android" -> AppMobileAndroidCard(data?.get("appRelease")?.jsonObject)
                                "ios" -> AppMobileIosCard()
                            }
                        }
                    }
                }
            }
            item(key = "org") { OrgCard(org, saving) { name, tolerancia, onDone -> viewModel.saveOrg(name, tolerancia, onDone) } }
            item(key = "assinatura") {
                AssinaturaCard(
                    org = org,
                    stripeAtivo = data?.get("stripeAtivo")?.jsonPrimitive?.booleanOrNull ?: false,
                    onCheckout = { plano -> viewModel.billingCheckout(plano) { url -> if (url != null) openInCustomTab(context, url) } },
                    onPortal = { viewModel.billingPortal { url -> if (url != null) openInCustomTab(context, url) } },
                )
            }
            item(key = "notificacoes") {
                NotificacoesCard(
                    org = org,
                    saving = saving,
                    onSave = { t1, t2, w1, w2, w3, cp, ct, cw, fm, rd, em, cl, onDone ->
                        viewModel.saveNotifications(t1, t2, w1, w2, w3, cp, ct, cw, fm, rd, em, cl, onDone)
                    },
                    onSendTest = { channel, onResult -> viewModel.sendTest(channel, onResult) },
                )
            }
        }
        }
    }
}

private val LocalSemMoldura = androidx.compose.runtime.compositionLocalOf { false }

@Composable
private fun CollapsibleCard(title: String, icon: (@Composable () -> Unit)? = null, initiallyOpen: Boolean = false, acoes: (@Composable () -> Unit)? = null, content: @Composable () -> Unit) {
    // v478 (mockup 2) -- dentro do bloco "Aplicativo mobile": só o conteúdo, sem bloco próprio.
    if (LocalSemMoldura.current) {
        Column(Modifier.fillMaxWidth().padding(top = 10.dp)) {
            if (acoes != null) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { acoes() }
            content()
        }
        return
    }
    var open by remember { mutableStateOf(initiallyOpen) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { open = !open },
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                icon?.invoke()
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = if (icon != null) 8.dp else 0.dp))
                // v273 (mockup v328) -- botões com nome viram ícones na linha do título.
                if (open && acoes != null) acoes()
                com.bragro.mobile.ui.domain.CantoL(open)
            }
            if (open) {
                Column(modifier = Modifier.padding(top = 12.dp)) { content() }
            }
        }
    }
}

// Réplica do card "Aplicativo mobile (Android)" do site -- mesma fonte de
// dados (prisma.appRelease, ver /api/mobile/settings -> getConfigDataFor),
// já incluída na resposta de "get" que este ViewModel já carrega. Fechado
// por padrão (initiallyOpen = false), mesmo padrão das demais seções.
@Composable
private fun AppMobileAndroidCard(appRelease: JsonObject?) {
    val context = LocalContext.current
    // Download nativo (DownloadManager) em vez de abrir o link num Custom
    // Tab -- corrige bug real ("o download vai até o final mas não aparece
    // a mensagem concluído, fica em looping infinito, às vezes dá certo na
    // segunda vez às vezes não"): dentro de um Custom Tab o download roda
    // inteiro no processo do navegador e o app nunca fica sabendo quando
    // termina. Ver ApkInstaller.kt pro porquê completo.
    //
    // rememberSaveable (não só remember) -- 2º bug real encontrado (usuário
    // relatou o MESMO sintoma de novo mesmo com o fix acima): este card é
    // um item de LazyColumn (ver "app-android" em SettingsScreen.kt), então
    // se ele sair da janela visível/composta da lista (rolar a tela) e
    // voltar, o Compose descarta e recria a composição -- com `remember`
    // simples isso zera "downloading"/"downloadId" e desregistra o
    // BroadcastReceiver (DisposableEffect) SEM avisar o usuário; quando o
    // download termina de verdade, a instância nova nem sabe que existia um
    // download em andamento (downloadId perdido), então o toast/instalador
    // nunca dispara e o botão só volta pra "Baixar" silenciosamente na
    // próxima recomposição -- exatamente "não passa a mensagem de
    // concluído". rememberSaveable sobrevive a essa recriação (mesmo
    // mecanismo usado pra rotação de tela), então o downloadId certo
    // continua disponível pro receiver comparar quando o download realmente
    // terminar, não importa quantas vezes o item saia/volte da tela.
    var downloading by rememberSaveable { mutableStateOf(false) }
    var downloadId by rememberSaveable { mutableStateOf<Long?>(null) }
    // finalizarDownload -- extraído pra fora do BroadcastReceiver porque
    // agora tem DOIS caminhos que podem detectar a conclusão (ver
    // LaunchedEffect(downloadId) abaixo): o broadcast (mais rápido, quando
    // funciona) e o polling de segurança (sempre funciona, mesmo se o
    // broadcast se perder).
    fun finalizarDownload(downloadManager: android.app.DownloadManager, finishedId: Long) {
        if (finishedId == -1L || finishedId != downloadId) return
        downloading = false
        downloadId = null
        android.widget.Toast.makeText(context, "Download concluído. Abrindo instalador...", android.widget.Toast.LENGTH_SHORT).show()
        com.bragro.mobile.ui.util.openApkInstaller(context, downloadManager, finishedId)
    }
    androidx.compose.runtime.DisposableEffect(Unit) {
        val downloadManager = context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(ctx: android.content.Context, intent: android.content.Intent) {
                val finishedId = intent.getLongExtra(android.app.DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
                finalizarDownload(downloadManager, finishedId)
            }
        }
        androidx.core.content.ContextCompat.registerReceiver(
            context,
            receiver,
            android.content.IntentFilter(android.app.DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose { context.unregisterReceiver(receiver) }
    }
    // 3º bug real encontrado (usuário relatou de novo, MESMO com o fix de
    // rememberSaveable acima): "mesmo com o download concluído não aparece a
    // mensagem concluído". Causa: o BroadcastReceiver dinâmico (acima) só
    // recebe o aviso enquanto o PROCESSO do app está vivo -- se o Android
    // matar o processo em segundo plano durante o download (bem comum: apk
    // grande, usuário troca de app), ou se o sistema atrasar a entrega do
    // broadcast (Doze/economia de bateria), a conclusão passa em branco: o
    // DownloadManager termina de verdade e mostra a notificação DELE, mas o
    // app nunca fica sabendo -- fica preso em "Baixando..." pra sempre, com
    // downloadId certo salvo (rememberSaveable) mas sem ninguém pra avisar
    // que já pode limpar o estado. Resolvido com um polling de segurança:
    // enquanto downloading=true, consulta o status REAL do downloadId no
    // DownloadManager a cada 1,5s (não depende de broadcast nenhum) -- assim
    // que STATUS_SUCCESSFUL aparece, finaliza igual ao receiver. Cobre
    // inclusive o caso de reabrir o app depois que o download já tinha
    // terminado com o app fechado.
    LaunchedEffect(downloadId) {
        val id = downloadId ?: return@LaunchedEffect
        val downloadManager = context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
        while (downloadId == id) {
            val cursor = downloadManager.query(android.app.DownloadManager.Query().setFilterById(id))
            cursor.use {
                if (it.moveToFirst()) {
                    val statusIdx = it.getColumnIndex(android.app.DownloadManager.COLUMN_STATUS)
                    if (statusIdx >= 0) {
                        when (it.getInt(statusIdx)) {
                            android.app.DownloadManager.STATUS_SUCCESSFUL -> {
                                finalizarDownload(downloadManager, id)
                                return@LaunchedEffect
                            }
                            android.app.DownloadManager.STATUS_FAILED -> {
                                downloading = false
                                downloadId = null
                                android.widget.Toast.makeText(context, "Falha no download. Toque em Baixar.", android.widget.Toast.LENGTH_LONG).show()
                                return@LaunchedEffect
                            }
                        }
                    }
                } else {
                    // Registro sumiu do DownloadManager (ex.: usuário limpou
                    // "Downloads" do sistema manualmente) -- não fica preso
                    // pra sempre esperando algo que não existe mais.
                    downloading = false
                    downloadId = null
                    return@LaunchedEffect
                }
            }
            delay(1_500)
        }
    }
    CollapsibleCard("Aplicativo mobile (Android)", icon = { Icon(Icons.Outlined.Smartphone, contentDescription = null) }) {
        // Versão REALMENTE instalada neste aparelho (BuildConfig.VERSION_NAME,
        // gravada em tempo de compilação) -- bug de confusão real do usuário:
        // ele reportou "a versão está 1.2.68" (conferido aqui nesta tela) e um
        // bug de logo continuava aparecendo mesmo depois do fix já estar no
        // código-fonte. O texto "Versão X" mais abaixo sempre foi o registro
        // do SERVIDOR (appRelease.versao -- a versão mais recente DISPONÍVEL
        // PRA BAIXAR/instalar), nunca leu o app de fato instalado no
        // aparelho; como não existia NENHUM uso de BuildConfig.VERSION_NAME
        // em lugar nenhum do app até agora, não tinha como o usuário
        // confirmar de verdade qual build estava rodando -- ele só via esse
        // card e achava (razoavelmente) que era prova do app instalado.
        // Provável causa raiz de "continua na mesma" mesmo em "1.2.68": o
        // usuário instalou um APK antigo por engano (cache do Downloads,
        // build errado etc.) enquanto o servidor já mostrava a versão nova.
        // Esta linha é a única fonte confiável, e o aviso abaixo compara com
        // appRelease.versao pra deixar óbvio quando estão diferentes.
        val instalada = com.bragro.mobile.BuildConfig.VERSION_NAME
        val versaoServidor = appRelease?.get("versao")?.jsonPrimitive?.contentOrNull
        Text(
            "Versão instalada neste aparelho: $instalada",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        )
        if (!versaoServidor.isNullOrBlank() && versaoServidor != instalada) {
            Text(
                // v420 -- instalar POR CIMA (mesma assinatura): desinstalar apagaria os lançamentos ainda não enviados.
                "Versão $versaoServidor disponível. Baixe abaixo e instale por cima — não precisa desinstalar, seus dados continuam.",
                style = MaterialTheme.typography.labelSmall,
                color = com.bragro.mobile.ui.domain.corAtencao(),
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        if (appRelease == null) {
            Text("Nenhuma versão publicada ainda.", style = MaterialTheme.typography.bodySmall)
        } else {
            val versao = appRelease["versao"]?.jsonPrimitive?.contentOrNull ?: "?"
            val publicadoEm = appRelease["publicadoEm"]?.jsonPrimitive?.contentOrNull
            val notas = appRelease["notas"]?.jsonPrimitive?.contentOrNull
            val apkUrl = appRelease["apkUrl"]?.jsonPrimitive?.contentOrNull
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    // Pedido do usuario ("alem da data que foi publicado o
                    // apk tambem a hora") -- publicadoEm chega como ISO
                    // (ex.: "2026-09-16T17:37:33.055Z"), mesmo campo
                    // DateTime completo do site (schema.prisma). "HH:mm"
                    // fica nos caracteres 11-16 da string ISO -- mesmo
                    // criterio de string-slice ja usado aqui pra data
                    // (sem SimpleDateFormat), sem conversao de fuso (igual
                    // o comportamento anterior so-data).
                    Text(
                        "Versão $versao" + (publicadoEm?.let {
                            // Converte UTC -> America/Sao_Paulo (fuso de Brasilia).
                            val sp = runCatching {
                                java.time.OffsetDateTime.parse(it)
                                    .atZoneSameInstant(java.time.ZoneId.of("America/Sao_Paulo"))
                                    .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm"))
                            }.getOrNull()
                            if (sp != null) " — publicada em $sp" else ""
                        } ?: ""),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (!notas.isNullOrBlank()) {
                        Text(notas, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
                    }
                    Text(
                        if (downloading) "Baixando. Você será avisado ao terminar." else "Toque em baixar (pode pedir \"fontes desconhecidas\").",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                if (!apkUrl.isNullOrBlank()) {
                    // v273 (mockup v328) -- Baixar vira ícone.
                    androidx.compose.material3.IconButton(
                        onClick = {
                            if (!downloading) {
                                downloading = true
                                downloadId = com.bragro.mobile.ui.util.enqueueApkDownload(context, apkUrl, versao)
                            }
                        },
                        enabled = !downloading,
                        modifier = Modifier.padding(start = 8.dp),
                    ) {
                        if (downloading) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        else com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Download, contentDescription = "Baixar", tint = MaterialTheme.colorScheme.primary, size = 22.dp) // v284 (mockup v356 item 5) -- verde e negrito
                    }
                }
            }
        }
    }
}

// Réplica do card "Aplicativo mobile (iPhone/iPad)" do site -- iOS não
// permite instalar um .apk (isso é coisa de Android); a única forma sem
// custo e sem Mac/conta de desenvolvedor Apple é o PWA via Safari
// ("Adicionar à Tela de Início"). Mesmo texto/passo a passo do site.
/** v72b -- segurança do app neste celular (cada usuário escolhe). */
@Composable
private fun SegurancaAppCard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val S = com.bragro.mobile.ui.seguranca.SegurancaPrefs
    val protegido = remember { com.bragro.mobile.ui.seguranca.AppLock.aparelhoProtegido(context) }
    var bloqueio by remember { mutableStateOf(S.bloqueioAtivo(context)) }
    var minutos by remember { mutableStateOf(S.minutos(context)) }
    var prints by remember { mutableStateOf(S.esconderPrints(context)) }
    var menu by remember { mutableStateOf(false) }
    CollapsibleCard("Segurança do app", icon = { Icon(Icons.Outlined.Lock, contentDescription = null) }) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("Digital ou rosto ao abrir", style = MaterialTheme.typography.bodyMedium)
                Text(
                    if (protegido) "Também aceita a senha do celular." else "Cadastre senha ou digital no celular.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // v488 (mockup aprovado, item 1) -- chave vira ícone vazado: verde = ligado, cinza = desligado.
            IconeAlternar(Icons.Outlined.Fingerprint, ligado = bloqueio && protegido, enabled = protegido, descricao = "Digital ou rosto ao abrir") { bloqueio = !bloqueio; S.setBloqueioAtivo(context, bloqueio) }
        }
        if (bloqueio && protegido) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text("Pedir de novo após", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Box {
                    TextButton(onClick = { menu = true }) { Text("$minutos min", fontWeight = FontWeight.Bold) }
                    com.bragro.mobile.ui.theme.MenuSuspenso(expanded = menu, onDismissRequest = { menu = false }) {
                        listOf(1, 5, 15, 30, 60).forEach { m ->
                            DropdownMenuItem(text = { Text("$m min") }, onClick = { minutos = m; S.setMinutos(context, m); menu = false })
                        }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Esconder Financeiro e Pix em prints", style = MaterialTheme.typography.bodyMedium)
                Text("Tela preta em prints e apps recentes.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconeAlternar(Icons.Outlined.VisibilityOff, ligado = prints, descricao = "Esconder Financeiro e Pix em prints") { prints = !prints; S.setEsconderPrints(context, prints) }
        }
        Text(
            "Sessão criptografada, sem backup. Aparelhos e 2 etapas: no site, em Meus dados.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

/** v488 (mockup aprovado, item 1) -- ícone vazado no lugar da chave liga/desliga. */
@Composable
private fun IconeAlternar(icone: androidx.compose.ui.graphics.vector.ImageVector, ligado: Boolean, enabled: Boolean = true, descricao: String, onToggle: () -> Unit) {
    IconButton(onClick = onToggle, enabled = enabled) {
        Icon(
            icone,
            contentDescription = "$descricao: ${if (ligado) "ligado" else "desligado"}",
            tint = if (ligado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 0.6f else 0.3f),
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun AppMobileIosCard() {
    CollapsibleCard("Aplicativo mobile (iPhone/iPad)", icon = { Icon(Icons.Outlined.Smartphone, contentDescription = null) }) {
        Text(
            "No iPhone, instale pelo Safari:",
            style = MaterialTheme.typography.bodySmall,
        )
        Column(modifier = Modifier.padding(top = 8.dp)) {
            listOf(
                "Abra no Safari (outros navegadores não mostram a opção).",
                "Toque em Compartilhar, na barra inferior.",
                "Toque em \"Adicionar à Tela de Início\".",
                "Toque em Adicionar. Vira um app, com uso offline.",
            ).forEachIndexed { i, step ->
                Row(modifier = Modifier.padding(top = if (i == 0) 0.dp else 6.dp)) {
                    Text("${i + 1}.", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, modifier = Modifier.padding(end = 6.dp))
                    Text(step, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun OrgCard(org: JsonObject?, saving: Boolean, onSave: (String, Double, (Boolean) -> Unit) -> Unit) {
    var name by remember(org) { mutableStateOf(org?.get("name")?.jsonPrimitive?.contentOrNull ?: "") }
    var tolerancia by remember(org) { mutableStateOf((org?.get("toleranciaPct")?.jsonPrimitive?.doubleOrNull ?: 5.0).toString()) }

    CollapsibleCard("Organização", acoes = {
        com.bragro.mobile.ui.domain.SalvarIcone(onClick = { onSave(name, tolerancia.toDoubleOrNull() ?: 5.0) { } }, enabled = !saving, loading = saving)
    }) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome") }, modifier = Modifier.fillMaxWidth(), singleLine = true, colors = appFieldColors())
        OutlinedTextField(
            value = tolerancia,
            onValueChange = { tolerancia = it },
            label = { Text("Tolerância (%) para alertas de desvio") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            singleLine = true,
            colors = appFieldColors(),
        )
    }
}

@Composable
private fun AssinaturaCard(org: JsonObject?, stripeAtivo: Boolean, onCheckout: (String) -> Unit, onPortal: () -> Unit) {
    val planTier = org?.get("planTier")?.jsonPrimitive?.contentOrNull ?: "TRIAL"
    val subscriptionStatus = org?.get("subscriptionStatus")?.jsonPrimitive?.contentOrNull
    val hasStripeCustomer = !org?.get("stripeCustomerId")?.jsonPrimitive?.contentOrNull.isNullOrBlank()

    CollapsibleCard("Assinatura") {
        Text(
            "Plano atual: $planTier" + (subscriptionStatus?.let { " · status Stripe: $it" } ?: ""),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (stripeAtivo) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 12.dp)) {
                listOf("STARTER", "PRO", "ENTERPRISE").forEach { plano ->
                    com.bragro.mobile.ui.domain.BotaoBloco("Assinar $plano", null, destaque = false) { onCheckout(plano) }
                }
            }
            if (hasStripeCustomer) {
                com.bragro.mobile.ui.domain.BotaoBloco("Gerenciar assinatura", null, Modifier.padding(top = 12.dp)) { onPortal() }
            }
            Text(
                "Abre a página de pagamento no navegador.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        } else {
            Text(
                "Faturas lançadas pelo suporte.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun NotificacoesCard(
    org: JsonObject?,
    saving: Boolean,
    onSave: (String, String, String, String, String, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, (Boolean) -> Unit) -> Unit,
    onSendTest: (String, (String?, Boolean) -> Unit) -> Unit,
) {
    fun str(key: String) = org?.get(key)?.jsonPrimitive?.contentOrNull ?: ""
    fun bool(key: String, default: Boolean) = org?.get(key)?.jsonPrimitive?.booleanOrNull ?: default

    var telegramBotToken by remember(org) { mutableStateOf(str("notifTelegramBotToken")) }
    var telegramChatId by remember(org) { mutableStateOf(str("notifTelegramChatId")) }
    var whatsappPhoneId by remember(org) { mutableStateOf(str("notifWhatsappPhoneId")) }
    var whatsappToken by remember(org) { mutableStateOf(str("notifWhatsappToken")) }
    var whatsappTo by remember(org) { mutableStateOf(str("notifWhatsappTo")) }
    var channelPush by remember(org) { mutableStateOf(bool("notifChannelPush", true)) }
    var channelTelegram by remember(org) { mutableStateOf(bool("notifChannelTelegram", false)) }
    var channelWhatsapp by remember(org) { mutableStateOf(bool("notifChannelWhatsapp", false)) }
    var frotaManutencao by remember(org) { mutableStateOf(bool("notifFrotaManutencao", true)) }
    var romaneioDiario by remember(org) { mutableStateOf(bool("notifRomaneioDiario", true)) }
    var estoqueMinimo by remember(org) { mutableStateOf(bool("notifEstoqueMinimo", true)) }
    // v98 -- avisos do clima da fazenda (INMET, geada, pulverização amanhã).
    var clima by remember(org) { mutableStateOf(bool("notifClima", true)) }
    var testingChannel by remember { mutableStateOf<String?>(null) }
    var testResult by remember { mutableStateOf<String?>(null) }

    CollapsibleCard("Notificações", acoes = {
        com.bragro.mobile.ui.domain.SalvarIcone(
            onClick = {
                onSave(
                    telegramBotToken, telegramChatId, whatsappPhoneId, whatsappToken, whatsappTo,
                    channelPush, channelTelegram, channelWhatsapp, frotaManutencao, romaneioDiario, estoqueMinimo, clima,
                ) { }
            },
            enabled = !saving, loading = saving,
        )
    }) {
        Text(
            "Frota, romaneios do dia e estoque mínimo. Telegram e WhatsApp opcionais.",
            style = MaterialTheme.typography.bodySmall,
        )

        // v580 (mockup aprovado, telas 30 e 31) -- marcações num bloco interno; Telegram (azul) e WhatsApp cada um no seu.
        Column(modifier = Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            com.bragro.mobile.ui.domain.BlocoInterno(espaco = 4.dp) {
                CheckboxRow("Manutenção de frota", frotaManutencao) { frotaManutencao = it }
                CheckboxRow("Fechamento diário de Romaneios", romaneioDiario) { romaneioDiario = it }
                CheckboxRow("Itens de Estoque abaixo do mínimo", estoqueMinimo) { estoqueMinimo = it }
                CheckboxRow("Clima (INMET, geada e pulverização)", clima) { clima = it }
                CheckboxRow("Sino no app", channelPush) { channelPush = it }
            }
            val azul = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0xFF5BB8EC) else Color(0xFF1C86C4)
            com.bragro.mobile.ui.domain.BlocoInterno(espaco = 16.dp) {
                CheckboxRow("Telegram", channelTelegram, cor = azul, icone = Icons.Outlined.Send) { channelTelegram = it }
                OutlinedTextField(
                    value = telegramBotToken, onValueChange = { telegramBotToken = it },
                    label = { Text("Bot Token") }, visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(), singleLine = true, colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = telegramChatId, onValueChange = { telegramChatId = it },
                    label = { Text("Chat ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true, colors = appFieldColors(),
                )
                com.bragro.mobile.ui.domain.BotaoBloco(if (testingChannel == "telegram") "Enviando..." else "Enviar teste (Telegram)", Icons.Outlined.Send, enabled = testingChannel == null, destaque = false, cor = azul) {
                    testingChannel = "telegram"; onSendTest("telegram") { msg, _ -> testingChannel = null; testResult = msg }
                }
            }
            com.bragro.mobile.ui.domain.BlocoInterno(espaco = 16.dp) {
                CheckboxRow("WhatsApp", channelWhatsapp) { channelWhatsapp = it }
                OutlinedTextField(
                    value = whatsappPhoneId, onValueChange = { whatsappPhoneId = it },
                    label = { Text("Phone Number ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true, colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = whatsappToken, onValueChange = { whatsappToken = it },
                    label = { Text("Token de acesso") }, visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(), singleLine = true, colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = whatsappTo, onValueChange = { whatsappTo = it },
                    label = { Text("Número de destino") }, placeholder = { Text("5511999999999") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, colors = appFieldColors(),
                )
                com.bragro.mobile.ui.domain.BotaoBloco(if (testingChannel == "whatsapp") "Enviando..." else "Enviar teste (WhatsApp)", Icons.Outlined.Send, enabled = testingChannel == null, destaque = false, cor = MaterialTheme.colorScheme.primary) {
                    testingChannel = "whatsapp"; onSendTest("whatsapp") { msg, _ -> testingChannel = null; testResult = msg }
                }
            }
        }

        if (testResult != null) {
            Text(testResult!!, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
        }

    }
}

@Composable
private fun CheckboxRow(label: String, checked: Boolean, cor: Color = Color.Unspecified, icone: androidx.compose.ui.graphics.vector.ImageVector? = null, onCheckedChange: (Boolean) -> Unit) {
    val c = if (cor == Color.Unspecified) MaterialTheme.colorScheme.onSurface else cor
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 34.dp).clickable { onCheckedChange(!checked) }) {
        com.bragro.mobile.ui.domain.IconeNegrito(
            if (checked) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked, contentDescription = if (checked) "Ligado" else "Desligado",
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, size = 19.dp,
        )
        Text(label, style = MaterialTheme.typography.bodyMedium, color = c, fontWeight = if (cor == Color.Unspecified) null else androidx.compose.ui.text.font.FontWeight.SemiBold, modifier = Modifier.weight(1f))
        if (icone != null) com.bragro.mobile.ui.domain.IconeNegrito(icone, contentDescription = null, tint = c, size = 16.dp)
    }
}

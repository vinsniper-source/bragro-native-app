package com.bragro.mobile.ui.home

import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.SouthEast
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.CheckCircle

import androidx.compose.material.icons.outlined.Save
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import com.bragro.mobile.ui.domain.IconeNegrito
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ElectricBolt
import kotlin.math.roundToInt
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.VerticalAlignBottom
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.outlined.CalendarToday
import com.bragro.mobile.ui.domain.IconesVazados

import android.app.Application
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.VerticalAlignTop
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.outlined.Height
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DragIndicator
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.PlainTooltip
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.PlaylistAddCheck
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WbSunny
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.DropdownMenu
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.bragro.mobile.R
import com.bragro.mobile.data.local.AppDatabase
import com.bragro.mobile.data.local.PendingSyncEntity
import com.bragro.mobile.data.local.SessionEntity
import com.bragro.mobile.data.model.AlertData
import com.bragro.mobile.data.model.ActivityEventData
import com.bragro.mobile.data.model.HomeData
import com.bragro.mobile.data.model.NoticeData
import com.bragro.mobile.data.model.NotificationItemData
import com.bragro.mobile.data.model.WeatherResponse
import com.bragro.mobile.data.repo.AuthRepository
import com.bragro.mobile.data.repo.AvatarUploadRepository
import com.bragro.mobile.data.repo.BackupRepository
import com.bragro.mobile.data.repo.ConfigRepository
import com.bragro.mobile.data.repo.LogoUploadRepository
import com.bragro.mobile.data.repo.HomeRepository
import com.bragro.mobile.data.repo.NoticesRepository
import com.bragro.mobile.data.repo.NotificationsRepository
import com.bragro.mobile.data.repo.RecordRepository
import com.bragro.mobile.data.repo.WeatherRepository
import com.bragro.mobile.ui.domain.CulturaSelection
import com.bragro.mobile.ui.domain.CulturaSelectorButton
import com.bragro.mobile.ui.domain.FarmSelection
import com.bragro.mobile.ui.domain.FarmSelectorButton
import com.bragro.mobile.ui.domain.SafraSelection
import com.bragro.mobile.ui.domain.SafraSelectorButton
import com.bragro.mobile.ui.theme.BrBlue
import com.bragro.mobile.ui.theme.BrGreen
import com.bragro.mobile.ui.theme.BrOrange
import com.bragro.mobile.ui.theme.BrYellow
import com.bragro.mobile.ui.theme.ThemeToggle
import com.bragro.mobile.ui.util.saveToDownloads
import com.bragro.mobile.ui.util.shareTextFile
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Réplica mobile da tela "Início" da plataforma web (pedido do usuário:
// "quero o mesmo padrão da plataforma... réplica completa de toda a
// plataforma só que com visual mobile") -- mesma ordem de blocos de
// src/app/(app)/dashboard/page.tsx: saudação, Mural de Avisos, Central de
// Alertas + Monitor de atividade, KPIs, Clima/Câmbio/Cotações (3 cards
// separados) e Destaques. Dados vêm de /api/mobile/home (ver HomeRepository)
// + /api/mobile/weather. A extinta tela de atalhos "Dashboard" (DRE/
// Análises/NF-e/Romaneio Rápido) foi removida -- esse conteúdo agora mora
// nos dropdowns de setor da barra inferior (ver ui/nav/BottomNavBar.kt).
class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val homeRepository = HomeRepository(app)
    private val weatherRepository = WeatherRepository()
    private val recordRepository = RecordRepository(app)

    // v452 (mockups v449/v453 aprovados) -- resolver conflitos de sincronização.
    suspend fun diferencasConflito(p: PendingSyncEntity) = runCatching { recordRepository.diferencasConflito(p) }.getOrDefault(emptyList())
    fun manterMeuNoConflito(id: Long) { viewModelScope.launch { runCatching { recordRepository.manterMeuNoConflito(id) } } }
    fun usarDoServidorNoConflito(p: PendingSyncEntity) { viewModelScope.launch { runCatching { recordRepository.usarDoServidorNoConflito(p) } } }
    private val authRepository = AuthRepository(app)
    private val notificationsRepository = NotificationsRepository(app)
    private val backupRepository = BackupRepository(app)
    private val noticesRepository = NoticesRepository(app)
    private val logoUploadRepository = LogoUploadRepository(app)
    private val avatarUploadRepository = AvatarUploadRepository(app)
    private val configRepository = ConfigRepository(app)
    private val db = AppDatabase.get(app)

    var home = mutableStateOf<HomeData?>(null)
        private set
    // Janela do Canvas (30/60/90/180 dias) -- pedido do usuário ("implemente
    // nessa sequência no app nativo"), mesmo seletor do dashboard web. Fica
    // aqui (não é um filtro global persistido tipo Fazenda/Safra/Cultura)
    // porque só afeta o Canvas desta tela, igual ao site (query param
    // "janela", não cookie).
    var janela = mutableStateOf(60)
        private set
    var weather = mutableStateOf<WeatherResponse?>(null)
        private set
    var pendingCount = mutableStateOf(0)
        private set
    // Lista completa (não só a contagem) -- pedido do usuário ("poderia
    // saber ao clicar na frase quais são os registros"), pro banner do
    // Início abrir um diálogo com o detalhe de cada pendência.
    var pendingItems = mutableStateOf<List<PendingSyncEntity>>(emptyList())
        private set
    var loading = mutableStateOf(false)
        private set
    var syncing = mutableStateOf(false)
        private set
    var session = mutableStateOf<SessionEntity?>(null)
        private set
    var notifications = mutableStateOf<List<NotificationItemData>>(emptyList())
        private set
    var unreadCount = mutableStateOf(0)
        private set
    var uploadingLogo = mutableStateOf(false)
        private set
    var uploadingAvatar = mutableStateOf(false)
        private set
    // Timestamp do último fetch AO VIVO (não do cache offline) -- pedido do
    // usuário ("implemente também em destaques atualização: data e hora").
    var lastUpdatedAt = mutableStateOf<Long?>(null)
        private set
    // v85 -- "Sua média" das Cotações Grãos (null quando o usuário não vê o Financeiro).
    var suaMedia = mutableStateOf<kotlinx.serialization.json.JsonObject?>(null)
        private set
    var suaMediaCarregada = mutableStateOf(false)
        private set
    // v87 -- histórico de cotações (soja/milho/sorgo/dolar -> {inicio, pontos}).
    var historicoCotacoes = mutableStateOf<kotlinx.serialization.json.JsonObject?>(null)
        private set
    // v97 -- custo por saca do DRE (soja/milho/sorgo -> {safra, custoPorSc, custoPorHa, sacas}).
    var custoSaca = mutableStateOf<kotlinx.serialization.json.JsonObject?>(null)
        private set
    private val moduleActionsRepository = com.bragro.mobile.data.repo.ModuleActionsRepository(app)

    init {
        viewModelScope.launch { recordRepository.observePendingCount().collectLatest { pendingCount.value = it } }
        viewModelScope.launch { recordRepository.observePending().collectLatest { pendingItems.value = it } }
        viewModelScope.launch { db.sessionDao().observe().collectLatest { session.value = it } }
        // Mostra o último retrato salvo assim que a tela abre (mesmo antes
        // da 1ª resposta de rede) -- é o que faz o Início aparecer offline
        // em vez de "Sem dados ainda" (pedido do usuário: "quanto ao
        // dashboard é possível colocá-lo para aparecer offline?"). Quando a
        // rede responde, refresh() abaixo sobrescreve com o dado ao vivo.
        viewModelScope.launch { homeRepository.observeCached().collectLatest { cached -> if (cached != null) home.value = cached } }
        refresh()
    }

    // context: precisa carregar FarmSelection/SafraSelection/CulturaSelection
    // (SharedPreferences) antes de ler `.selected.value` -- mesmo padrão já
    // usado em DomainListScreen.kt (LaunchedEffect(Unit) { FarmSelection.load(context) }).
    fun refresh(context: android.content.Context? = null) {
        if (loading.value) return
        loading.value = true
        if (context != null) {
            FarmSelection.load(context)
            SafraSelection.load(context)
            CulturaSelection.load(context)
        }
        viewModelScope.launch {
            val fetched = homeRepository.fetch(
                janela = janela.value,
                safra = SafraSelection.selected.value,
                cultura = CulturaSelection.selected.value,
                fazendaSelecionada = FarmSelection.selected.value,
            )
            if (fetched != null) {
                home.value = fetched
                lastUpdatedAt.value = System.currentTimeMillis()
            }
            loading.value = false
            // v89 -- clima do Início na coordenada da fazenda selecionada
            // (vem do /api/mobile/home, mesma regra do site); sem rede,
            // usa a do último Início salvo.
            val h = fetched ?: home.value
            weather.value = weatherRepository.fetch(h?.climaLat, h?.climaLon)
        }
        viewModelScope.launch {
            // v87 -- "Sua média" + histórico de cotações num pedido só.
            val r = moduleActionsRepository.run("cotacoes-extra")
            historicoCotacoes.value = r?.get("historico") as? kotlinx.serialization.json.JsonObject
            custoSaca.value = r?.get("custo") as? kotlinx.serialization.json.JsonObject
            val media = r?.get("media")
            suaMedia.value = media as? kotlinx.serialization.json.JsonObject
            // Sem acesso ao Financeiro o servidor manda media = null: aí o bloco não aparece.
            if (r != null) suaMediaCarregada.value = media is kotlinx.serialization.json.JsonObject
        }
        // Listas suspensas/módulos/fazendas -- pedido do usuário ("atualiza
        // todas as listas suspensas de todos os módulos... faça para que
        // quando apagar desapareça também das listas suspensas
        // automaticamente"): antes só recarregava esse cache no login ou
        // tocando manualmente em "Sincronizar agora" (ver syncNow acima).
        // Agora acontece sozinho toda vez que o Início carrega (silencioso,
        // em paralelo, sem travar a tela -- os dados em cache continuam
        // aparecendo na hora, offline-first) -- assim uma exclusão feita em
        // Base de Dados (site ou app) some dos dropdowns na próxima vez que
        // o usuário abrir o app, sem precisar de nenhum passo manual.
        viewModelScope.launch {
            val s = db.sessionDao().get()
            if (s != null) configRepository.bootstrapAndCacheConfig(s.accessToken, s.refreshToken)
        }
    }

    /** Troca a janela do Canvas (30/60/90/180d) e refaz o fetch já com o
     * novo período -- mesmo efeito do clique nos links "30d/60d/90d/180d" do
     * site (dashboard/page.tsx), só que sem navegação (o app não tem URL). */
    fun setJanela(context: android.content.Context, dias: Int) {
        janela.value = dias
        refresh(context)
    }

    /** Chamado pelos seletores de fazenda/safra/cultura (FarmSelection/
     * SafraSelection/CulturaSelection) ao trocar a escolha -- refaz o fetch
     * do Canvas já filtrado pela nova seleção, mesmo efeito de trocar o
     * FarmSelector no cabeçalho do site (router.refresh()). */
    fun onFiltroGlobalChanged(context: android.content.Context) {
        refresh(context)
    }

    // BUG real corrigido -- pedido do usuário ("listas suspensas
    // desatualizadas... tem valores que apaguei na base de dados mas
    // continua aparecendo"; "o modulo cotações não apareceu"; "a logo do
    // cliente não aparece"): "Sincronizar agora" só chamava
    // recordRepository.syncAll() (fila de REGISTROS offline pendentes) --
    // NUNCA reexecutava o bootstrap (configRepository.bootstrapAndCacheConfig),
    // que é quem baixa e recacheia no Room a lista de módulos, as listas
    // suspensas e as fazendas. bootstrapAndCacheConfig só rodava mesmo no
    // LOGIN (ver AuthRepository.login) -- ou seja, não existia NENHUM jeito
    // de atualizar esse cache sem sair e entrar de novo na conta. Agora
    // "Sincronizar agora" recarrega os dois: os registros pendentes E a
    // configuração/listas suspensas/fazendas, usando o token já salvo na
    // sessão (sem pedir senha de novo).
    fun syncNow() {
        if (syncing.value) return
        syncing.value = true
        viewModelScope.launch {
            recordRepository.syncAll()
            val s = db.sessionDao().get()
            if (s != null) configRepository.bootstrapAndCacheConfig(s.accessToken, s.refreshToken)
            syncing.value = false
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onDone()
        }
    }

    fun loadNotifications() {
        viewModelScope.launch {
            val result = notificationsRepository.run("list")?.jsonObject ?: return@launch
            val items = result["items"]?.jsonArray.orEmpty().mapNotNull { it as? JsonObject }.map { o ->
                NotificationItemData(
                    id = o["id"]?.jsonPrimitive?.contentOrNull ?: "",
                    tipo = o["tipo"]?.jsonPrimitive?.contentOrNull ?: "info",
                    titulo = o["titulo"]?.jsonPrimitive?.contentOrNull ?: "",
                    mensagem = o["mensagem"]?.jsonPrimitive?.contentOrNull ?: "",
                    link = o["link"]?.jsonPrimitive?.contentOrNull,
                    lida = o["lida"]?.jsonPrimitive?.booleanOrNull ?: false,
                    criadaEm = o["criadaEm"]?.jsonPrimitive?.contentOrNull ?: "",
                )
            }
            notifications.value = items
            unreadCount.value = result["naoLidas"]?.jsonPrimitive?.intOrNull ?: 0
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            notificationsRepository.run("mark-all-read")
            loadNotifications()
        }
    }

    // Antes só abria o menu "Compartilhar" -- se o usuário fechasse sem
    // escolher nada, nada era realmente salvo no aparelho (pedido do
    // usuário: "o ícone nuvem... não está registando armazenamento").
    // Agora GRAVA de verdade na pasta Downloads primeiro (saveToDownloads),
    // e só then abre o compartilhar como opção extra -- onResult reporta se
    // a gravação em Downloads deu certo, pra tela mostrar um aviso.
    fun downloadBackup(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val backup = backupRepository.fetch()
            if (backup == null) {
                onResult(false)
                return@launch
            }
            val fileName = "sistema-agro-backup-${SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())}.json"
            val app = getApplication<Application>()
            val saved = saveToDownloads(app, fileName, "application/json", backup.toString())
            shareTextFile(app, fileName, "application/json", backup.toString())
            onResult(saved)
        }
    }

    fun addNotice(titulo: String, mensagem: String, expiraEm: String?, fixado: Boolean, moduloId: String?, tipo: String?, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = noticesRepository.create(titulo, mensagem, expiraEm, fixado, moduloId, tipo)
            if (ok) refresh()
            onDone(ok)
        }
    }

    fun deleteNotice(id: String) {
        viewModelScope.launch {
            noticesRepository.delete(id)
            refresh()
        }
    }

    // Upload nativo da logo da organização direto pelo app -- pedido do
    // usuário ("quando clicar em adicionar a logo, coloque quando clicar a
    // adicionar a logo por lá mesmo"), substituindo o Toast que só
    // orientava a ir pro site. MESMO limite de 2MB do site
    // (topbar.tsx/LOGO_MAX_SIZE).
    fun uploadLogo(context: android.content.Context, uri: android.net.Uri, onResult: (String?) -> Unit) {
        if (uploadingLogo.value) return
        uploadingLogo.value = true
        viewModelScope.launch {
            val result = runCatching {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(uri) ?: "image/jpeg"
                val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Não foi possível ler a imagem selecionada.")
                if (bytes.size > 2 * 1024 * 1024) throw IllegalStateException("Imagem maior que 2MB.")
                val ext = when (mimeType) {
                    "image/png" -> "png"
                    "image/svg+xml" -> "svg"
                    "image/webp" -> "webp"
                    else -> "jpg"
                }
                logoUploadRepository.uploadLogo(bytes, mimeType, ext).getOrThrow()
            }
            uploadingLogo.value = false
            onResult(result.getOrNull())
            if (result.isFailure) {
                val msg = result.exceptionOrNull()?.message ?: "Falha ao enviar a logo."
                android.widget.Toast.makeText(getApplication(), msg, android.widget.Toast.LENGTH_LONG).show()
            } else {
                android.widget.Toast.makeText(getApplication(), "Logo atualizada.", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Upload nativo da foto de perfil -- pedido do usuário ("coloque também
    // no ícone usuário a opção de inserir foto"), mesma mecânica do upload
    // de logo (mesmo limite de 2MB), só que qualquer usuário pode trocar a
    // própria foto (sem checagem de OWNER/ADMIN).
    fun uploadAvatar(context: android.content.Context, uri: android.net.Uri, onResult: (String?) -> Unit) {
        if (uploadingAvatar.value) return
        uploadingAvatar.value = true
        viewModelScope.launch {
            val result = runCatching {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(uri) ?: "image/jpeg"
                val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Não foi possível ler a imagem selecionada.")
                if (bytes.size > 2 * 1024 * 1024) throw IllegalStateException("Imagem maior que 2MB.")
                val ext = when (mimeType) {
                    "image/png" -> "png"
                    "image/webp" -> "webp"
                    else -> "jpg"
                }
                avatarUploadRepository.uploadAvatar(bytes, mimeType, ext).getOrThrow()
            }
            uploadingAvatar.value = false
            onResult(result.getOrNull())
            if (result.isFailure) {
                val msg = result.exceptionOrNull()?.message ?: "Falha ao enviar a foto."
                android.widget.Toast.makeText(getApplication(), msg, android.widget.Toast.LENGTH_LONG).show()
            } else {
                android.widget.Toast.makeText(getApplication(), "Foto de perfil atualizada.", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }
}

// Controle fino dos blocos da Início por membro -- pedido do usuário ("crie
// em acessos uma categoria da aba início para escolher o que cada
// responsável terá acesso no app... site e app nativo juntos"). allowedWidgets
// vem de /api/mobile/home (ver HomeData em Models.kt); null = backend antigo
// ou ninguém restringiu nada (mostra tudo, mesmo critério do backend).
private fun HomeData?.hasWidget(id: String): Boolean {
    val allowed = this?.allowedWidgets
    return allowed == null || allowed.contains(id)
}

// minimum/maximumFractionDigits explícitos -- pedido do usuário ("no bloco
// kpi financeiro tem que aparecer... o duas casas ,00 depois da vírgula"),
// garante ",00" mesmo em valores redondos independente do locale/ICU do
// aparelho (antes dependia só do padrão do NumberFormat de moeda).
private fun formatMoneyBrl(value: Double): String = com.bragro.mobile.ui.i18n.MoedaApp.formatar(value) // v1.6.13 -- moeda de exibição

// So o numero, sem o prefixo "R$" -- usado no KPI Cotações Grãos (ver
// CotacoesCard) pra separar o "R$" num Text de largura fixa proprio,
// alinhado igual em Soja/Milho/Sorgo. Antes o "R$" fazia parte da MESMA
// string formatada (formatMoneyBrl) right-aligned num box só -- como Soja
// tem 3 digitos inteiros (137) e Milho/Sorgo só 2 (57/46), o texto de
// Milho/Sorgo era mais curto e, alinhado à direita, o "R$" delas acabava
// mais deslocado que o de Soja. Sem mexer no valor/formatação em si, só
// isolando o prefixo numa coluna própria.
private fun formatMoneyNumberOnly(value: Double): String =
    NumberFormat.getNumberInstance(Locale("pt", "BR")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }.format(value)

// Subtítulo do KPI "Fazendas cadastradas" -- soma da área (ha) de todas as
// fazendas do cadastro (mesmo campo areaTotalHa retornado por
// /api/mobile/home e /api/mobile/dashboard). Sem casas decimais forçadas
// (diferente de formatMoneyBrl) porque hectare não é moeda -- "1.234,5 ha"
// e "1.234 ha" são igualmente válidos, então usa no máximo 1 casa decimal.
private fun formatAreaHa(value: Double): String =
    NumberFormat.getNumberInstance(Locale("pt", "BR")).apply {
        maximumFractionDigits = 1
    }.format(value) + " ha"

// Variação percentual do câmbio (Dólar/Euro) -- pedido do usuário ("kpi
// câmbio, na linha dólar e na linha euro adicione ícone de variação e
// porcentagem"), mesmo formato usado no card de Cotações Grãos do site
// (TrendingUp/TrendingDown + "x,xx%").
private fun formatVariacaoPct(value: Double): String {
    val sign = if (value >= 0) "+" else ""
    return "$sign${String.format(Locale("pt", "BR"), "%.2f", value)}%"
}

private fun todayLongBrazil(): String {
    val fmt = SimpleDateFormat("EEEE, dd 'de' MMMM 'de' yyyy", Locale("pt", "BR"))
    return fmt.format(Date()).replaceFirstChar { it.uppercase() }
}

// Converte o "at"/"criadaEm" ISO (formato de Date.toISOString() do
// site/Prisma, sempre UTC) pra HH:mm no fuso do aparelho -- mesmo efeito de
// toLocaleTimeString("pt-BR") usado em realtime-monitor.tsx.
// Acrescenta dia/mês, não só hora -- pedido do usuário ("acrescente no
// monitor também dia/mês").
private fun formatEventTime(iso: String): String = try {
    val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
    parser.timeZone = TimeZone.getTimeZone("UTC")
    val date = parser.parse(iso)
    if (date == null) "" else SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(date) // v275 -- data completa
} catch (e: Exception) {
    ""
}

private fun isAdminRole(role: String?): Boolean = role == "OWNER" || role == "ADMIN"

// Mesmas cores suaves da bandeira do Brasil usadas no Mural de Avisos do
// site (NOTICE_TONE em bulletin-board-client.tsx), ciclando por aviso.
// Antes uma lista fixa (BrGreen, BrYellow, BrBlue) calculada fora de
// contexto @Composable -- pedido do usuário ("coloque as cores das fontes
// preto/branco modo claro/escuro"): BrGreen e BrBlue crus não mudavam entre
// temas e ficavam com contraste baixo no Escuro (ver Theme.kt). Virou
// função @Composable pra poder usar MaterialTheme.colorScheme.primary/
// tertiary (que JÁ resolvem certo pros dois temas), mantendo só o amarelo
// (BrYellow) fixo -- ele tem contraste bom nos dois casos.
@Composable
private fun noticeTones() = listOf(MaterialTheme.colorScheme.primary, BrYellow, MaterialTheme.colorScheme.tertiary)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onOpenDomain: (String) -> Unit,
    onLoggedOut: () -> Unit,
    // "Importar KML desta fazenda" -- FieldView tem tela própria (fora do
    // mecanismo genérico onOpenDomain/domainList), ver BRAgroNavHost.kt.
    onOpenFieldview: () -> Unit = {},
    // Ícones "Configurações"/"Base de Dados" do cabeçalho (ver bloco
    // showConfiguracoesIcon/showBaseDeDadosIcon mais abaixo) -- réplica do
    // Topbar do site: pedido do usuário ("no cabeçalho... sempre no
    // cabeçalho"). "Mais opções"/itens do dropdown navegam pras mesmas telas
    // nativas já usadas pelo menu "Módulos" da barra inferior (ver
    // BRAgroNavHost.kt).
    onOpenSettings: () -> Unit = {},
    onOpenBaseDeDados: () -> Unit = {},
    // "Acessos" (Segurança e Acessos) -- alimenta o novo ícone "Módulos" do
    // cabeçalho (ver bloco mais abaixo, exclusivo de OWNER/ADMIN). Mesma rota
    // já usada pelo antigo menu "Módulos" da barra inferior (BottomNavBar.kt).
    onOpenSeguranca: () -> Unit = {},
    // v134 -- "Painel do dono" (só o dono da plataforma).
    onOpenPainelDono: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(),
) {
    // v318 (mockup v318 aprovado, igual ao site) -- Clima e Cotações Grãos
    // começam recolhidos; tocar abre os dois, tocar de novo recolhe.
    var blocosAbertos by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    // v288 (mockup v372) -- reorganizar os blocos da Início; ordem salva no aparelho.
    val prefsOrdem = androidx.compose.ui.platform.LocalContext.current.getSharedPreferences("bragro_inicio", android.content.Context.MODE_PRIVATE)
    var reorganizando by remember { mutableStateOf(false) }
    var ordemInicio by remember { mutableStateOf(prefsOrdem.getString("ordem", "").orEmpty().split(",").filter { it.isNotBlank() }) }
    // v290 (mockup v379) -- seleção (toque longo), largura (meia/inteira) e altura de cada bloco.
    var selecionados by remember { mutableStateOf(setOf<String>()) }
    // v293 (mockup v388) -- Início livre: largura (inteira, ½, ⅓, ¼, ⅔), altura, espaço acima e
    // blocos tirados (✕). Tudo salvo no aparelho.
    fun lerMapa(chave: String): Map<String, Int> =
        prefsOrdem.getString(chave, "").orEmpty().split(";").mapNotNull { p -> p.split(":").takeIf { it.size == 2 }?.let { it[0] to (it[1].toIntOrNull() ?: 0) } }.toMap()
    var larguras by remember {
        mutableStateOf(lerMapa("larguras").ifEmpty { prefsOrdem.getString("meia", "").orEmpty().split(",").filter { it.isNotBlank() }.associateWith { 1 } })
    }
    var alturas by remember { mutableStateOf(lerMapa("alturas")) }
    var espacos by remember { mutableStateOf(lerMapa("espacos")) }
    var ocultos by remember { mutableStateOf(prefsOrdem.getString("ocultos", "").orEmpty().split(",").filter { it.isNotBlank() }.toSet()) }
    // v399 (mockup aprovado) -- logo sozinha na 1ª linha (posição e tamanho pelo dedo), ícones do
    // cabeçalho na linha de baixo (ordem pelo dedo), Alertas/Avisos/Monitor viram ícones.
    var logoPos by remember { mutableStateOf(prefsOrdem.getInt("logoPos", 0)) }
    var logoAlt by remember { mutableStateOf(prefsOrdem.getFloat("logoAlt", 40f)) }
    var ordemIcones by remember { mutableStateOf(prefsOrdem.getString("icones", "").orEmpty().split(",").filter { it.isNotBlank() }) }
    var atalhoAberto by remember { mutableStateOf<String?>(null) }
    // v400 (mockup aprovado) -- ajuste fino de tudo o que se move: largura (fração) e altura (dp) livres,
    // espaço acima (dp), deslocamento lateral (dp) e tamanho dos ícones do cabeçalho.
    fun lerMapaF(chave: String): Map<String, Float> =
        prefsOrdem.getString(chave, "").orEmpty().split(";").mapNotNull { p -> p.split(":").takeIf { it.size == 2 }?.let { a -> a[1].toFloatOrNull()?.let { v -> a[0] to v } } }.toMap()
    fun salvarMapaF(chave: String, m: Map<String, Float>) = prefsOrdem.edit().putString(chave, m.entries.joinToString(";") { "${it.key}:${it.value}" }).apply()
    var largF by remember { mutableStateOf(lerMapaF("largF")) }
    var altDp by remember { mutableStateOf(lerMapaF("altDp")) }
    var espAcima by remember { mutableStateOf(lerMapaF("espAcima")) }
    var desloc by remember { mutableStateOf(lerMapaF("desloc")) }
    var icEsc by remember { mutableStateOf(lerMapaF("icEsc")) }
    // v423 (mockup aprovado) -- layout salvo na CONTA: outro celular ou novo login trazem o mesmo layout.
    val ctxLayout = androidx.compose.ui.platform.LocalContext.current
    val layoutConta = remember { com.bragro.mobile.data.repo.LayoutContaRepository(ctxLayout.applicationContext) }
    val escopoLayout = androidx.compose.runtime.rememberCoroutineScope()
    var confirmarRestaurar by remember { mutableStateOf(false) }
    fun recarregarDasPrefs() {
        ordemInicio = prefsOrdem.getString("ordem", "").orEmpty().split(",").filter { it.isNotBlank() }
        larguras = lerMapa("larguras").ifEmpty { prefsOrdem.getString("meia", "").orEmpty().split(",").filter { it.isNotBlank() }.associateWith { 1 } }
        alturas = lerMapa("alturas"); espacos = lerMapa("espacos")
        ocultos = prefsOrdem.getString("ocultos", "").orEmpty().split(",").filter { it.isNotBlank() }.toSet()
        logoPos = prefsOrdem.getInt("logoPos", 0); logoAlt = prefsOrdem.getFloat("logoAlt", 40f)
        ordemIcones = prefsOrdem.getString("icones", "").orEmpty().split(",").filter { it.isNotBlank() }
        largF = lerMapaF("largF"); altDp = lerMapaF("altDp"); espAcima = lerMapaF("espAcima"); desloc = lerMapaF("desloc"); icEsc = lerMapaF("icEsc")
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val daConta = layoutConta.baixar()
        val local = layoutConta.local()
        // v440 -- layout do celular é de um login só: outro usuário neste celular não herda nem copia.
        val email = layoutConta.emailAtual()
        val meu = email != null && layoutConta.donoLocal() == email
        if (daConta != null && email != null) layoutConta.marcarDono(email)
        if (daConta != null && daConta.isNotEmpty()) {
            if (daConta != local) { layoutConta.aplicarLocal(daConta); recarregarDasPrefs() }
        } else if (daConta != null && local.isNotEmpty()) {
            if (meu) layoutConta.enviar(local) // primeira vez: sobe o layout que já estava neste celular
            else { layoutConta.aplicarLocal(emptyMap()); recarregarDasPrefs() } // era de outro login: volta ao padrão
        }
    }
    fun salvarNaConta() {
        escopoLayout.launch {
            layoutConta.emailAtual()?.let { layoutConta.marcarDono(it) }
            val ok = layoutConta.enviar(layoutConta.local())
            android.widget.Toast.makeText(ctxLayout, if (ok) "Layout salvo na sua conta" else "Salvo só neste celular (sem conexão)", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    val posicoes = remember { HashMap<String, androidx.compose.ui.geometry.Rect>() }
    var larguraLista by remember { mutableStateOf(1f) }
    var arrastando by remember { mutableStateOf<String?>(null) }
    var arrasteOffset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    val densidade = androidx.compose.ui.platform.LocalDensity.current.density
    val home by viewModel.home
    val weather by viewModel.weather
    // v1.6.13 (mockup v114) -- guarda a cotação do dia para "Exibir valores em" (U$D/ARS).
    val ctxMoeda = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.LaunchedEffect(weather?.fx) {
        weather?.fx?.let { com.bragro.mobile.ui.i18n.MoedaApp.atualizarTaxas(ctxMoeda, it.usdBrl, it.arsBrl) }
    }
    val pending by viewModel.pendingCount
    val pendingItems by viewModel.pendingItems
    var pendingDialogOpen by remember { mutableStateOf(false) }
    val loading by viewModel.loading
    val session by viewModel.session
    val notifications by viewModel.notifications
    val unreadCount by viewModel.unreadCount

    val canManage = isAdminRole(session?.role)
    var userMenuOpen by remember { mutableStateOf(false) }
    var notificationsOpen by remember { mutableStateOf(false) }

    // Onboarding leve (Task #296/#344, auditoria 2026-08-28) -- tour de 3
    // telas mostrado só na primeira vez que a Início abre depois do login
    // (ver OnboardingStore.kt pro porquê de não replicar aqui o wizard de
    // criar organização do site: quem entra pelo app já tem conta pronta).
    val onboardingContext = LocalContext.current
    var showOnboardingTour by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val store = com.bragro.mobile.data.OnboardingStore(onboardingContext)
        if (!store.tourSeen()) showOnboardingTour = true
    }
    val uploadingLogo by viewModel.uploadingLogo
    val uploadingAvatar by viewModel.uploadingAvatar
    val logoScreenContext = LocalContext.current
    val janelaCanvas by viewModel.janela

    // Fazenda selecionada no Canvas (círculos) -- réplica do
    // useState(fazendas[0]?.id ?? null) do site (canvas-view.tsx). Chave no
    // remember = a própria lista de fazendas do Canvas: assim que os dados
    // (re)carregam (troca de filtro global, refresh etc.) e a fazenda
    // selecionada não existe mais na nova lista, cai de volta pra primeira
    // -- evita ficar "presa" numa seleção que sumiu do resultado filtrado.
    val canvasFazendas = home?.canvas?.fazendas
    var selecionadaFazendaId by remember(canvasFazendas) {
        mutableStateOf(canvasFazendas?.firstOrNull()?.id)
    }
    // v1.6.6 (mockup v107b) -- mapa de Talhões dentro do bloco do Canvas.
    var mapaCanvasAberto by remember { mutableStateOf(false) }

    // Refaz o fetch já com os filtros globais (Fazenda/Safra/Cultura)
    // carregados do SharedPreferences -- o refresh() do init{} do ViewModel
    // roda antes da Compose ter um Context pra ler essas seleções, então
    // esse primeiro carregamento pode vir sem filtro; este LaunchedEffect
    // corrige na sequência, assim que a tela monta (mesmo efeito de
    // FarmSelection.load(context) já usado em DomainListScreen.kt).
    LaunchedEffect(Unit) { viewModel.refresh(logoScreenContext) }

    // Upload nativo da logo: abre o seletor de imagens do aparelho direto
    // (sem passar pelo site) -- pedido do usuário ("coloque quando clicar
    // adicionar a logo por lá mesmo").
    val logoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) viewModel.uploadLogo(logoScreenContext, uri) { }
    }
    // Upload nativo da foto de perfil -- pedido do usuário ("coloque também
    // no ícone usuário a opção de inserir foto").
    val avatarPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) viewModel.uploadAvatar(logoScreenContext, uri) { }
    }

    Scaffold(
        topBar = {
            // Início tem regra diferente do resto do app: aqui a logo (e não
            // um título em texto) que salta uma linha, e os ícones saltam
            // junto, ficando todos na MESMA linha da logo -- pedido do
            // usuário ("a logo também deverá saltar uma linha para colocá-
            // la, os ícones saltam uma linha e ficam na mesma linha da
            // logo"). Sem TopAppBar vazia acima (ocupava uma linha em
            // branco) e sem bloco/preenchimento em volta -- pedido do
            // usuário ("suba uma linha junto com a logo e os ícones...
            // retire o bloco e o preenchimento e coloque um traço da mesma
            // tonalidade do modo claro/escuro embaixo e acima"); statusBar
            // ainda respeitada via statusBarsPadding, só sem a altura extra
            // do Material3 TopAppBar vazio.
            Column { // v580 -- barra do Android escondida: nada reservado para ela
                // v273 (mockup v328) -- cabeçalho uma linha mais baixo.
                androidx.compose.foundation.layout.Spacer(Modifier.height(10.dp)) // v580 -- logo e ícones sobem
                // v287 (mockup v365) -- sem a linha do topo.
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    // Item (c) do usuário ("suba uma linha se colapsar a logo e
                    // os ícones do cabeçalho"): setores/papéis com mais ícones
                    // no cabeçalho (dono: Backup+Notificações+Tema+Conta+logo
                    // do cliente) podiam ficar espremidos numa única linha
                    // apertada contra a logo em telas estreitas -- só o
                    // horizontalScroll do cluster (ver headerTrailingContent
                    // abaixo) não bastava porque não dá nenhum indício visual
                    // de que dá pra rolar, parecendo "colapsado". Agora
                    // medimos a largura disponível (BoxWithConstraints) e, se
                    // a estimativa de logo+ícones não cabe inteira numa linha
                    // só, os ícones saltam pra uma 2ª linha própria (ainda
                    // alinhados à direita), com a logo sozinha na 1ª -- pedido
                    // anterior do usuário era sempre manter os dois na mesma
                    // linha quando cabem, então isso fica condicional em vez
                    // de forçado sempre.
                    // canManage agora conta 2 (Backup + o novo ícone "Módulos"
                    // abaixo), não mais 1 -- ver bloco "Ícone 'Módulos'" logo
                    // adiante.
                    val optionalIconCount = (if (canManage) 1 else 0) + // v454 -- Backup foi para o menu da Conta
                        (if (home?.showConfiguracoesIcon == true) 1 else 0) +
                        (if (home?.showBaseDeDadosIcon == true) 1 else 0) +
                        2 // v454 -- 🔔 central + 📅 (tema foi para o menu da Conta)
                    // v274 (mockup v329) -- ícones compactos (40 dp) e logo menor: nada cortado.
                    // v275 (mockup v330) -- logo um pouco maior, na altura dos ícones.
                    val estimatedIconsWidth = (optionalIconCount * 40).dp + 40.dp + 40.dp + 10.dp
                    val estimatedLogoWidth = 124.dp + 18.dp
                    val headerFits = estimatedLogoWidth + estimatedIconsWidth <= maxWidth

                    // Ícones opcionais + Conta + logo do cliente extraídos
                    // numa lambda só pra poder ser posicionados OU do lado da
                    // logo (cabe numa linha) OU numa 2ª linha própria (não
                    // cabe), sem duplicar nenhum ícone/estado/dropdown.
                    val headerTrailingContent: @Composable () -> Unit = {
                        // v399 -- cada ícone é registrado com uma chave e desenhado na ordem salva.
                        val icones = mutableListOf<Pair<String, @Composable () -> Unit>>()
                        fun ic(k: String, c: @Composable () -> Unit) { icones += k to c }
                    // Cluster de ícones OPCIONAIS (Backup/Configurações/Base de
                    // Dados/Notificações/Tema) -- rolagem horizontal, mas
                    // agora dentro de weight(1f, fill=false): ocupa só o
                    // espaço que sobra entre a logo e o bloco FIXO (Conta +
                    // logo do cliente) à direita, que saiu de dentro desta Row
                    // (ver mais abaixo) -- BUG REAL reportado pelo usuário com
                    // print ("o local pra logo do cliente não aparece, force
                    // e reposicione pra aparecer em todos os setores"): antes
                    // a logo/placeholder do cliente vivia como ÚLTIMO item
                    // AQUI DENTRO da mesma Row rolável; em setores com vários
                    // ícones habilitados (Backup + Configurações + Base de
                    // Dados + Notificações + Tema) a soma das larguras já
                    // passava da tela sem ela, empurrando a logo do cliente
                    // pra fora da área visível -- sem nenhum indício de que
                    // dava pra rolar até lá, ela nunca aparecia de verdade
                    // (exatamente o "não aparece" relatado). Retirando Conta +
                    // logo do cliente de dentro do bloco rolável (agora fixos,
                    // ver abaixo), os dois ficam SEMPRE visíveis, e só os
                    // ícones opcionais rolam quando não cabem. Arrangement.End
                    // mantém o mesmo respiro visual de antes (que vinha do
                    // Spacer(weight(1f)) removido daqui) entre a logo BRAgro e
                    // o cluster.
                    // Ícone "Início" removido -- pedido do usuário ("retire a
                    // casinha"), era decorativo (onClick vazio, já estamos
                    // nesta tela).
                    // v454 (mockup v456 aprovado) -- Backup foi para o menu da Conta.
                    // Ícone "Módulos" -- consolida Configurações + Base de
                    // Dados + Acessos num só ícone no cabeçalho, exclusivo de
                    // OWNER/ADMIN (pedido do usuário: "coloque o botão inteiro
                    // módulos em cabeçalho e dentro dele leve os módulos
                    // configurações, dados e acessos... aplique isso em owner
                    // e admin"). Antes essas 3 telas só eram alcançadas pelo
                    // menu "Módulos" no FIM da barra inferior (ver
                    // BottomNavBar.kt) -- esse ícone assume esse papel aqui,
                    // e o botão "Módulos" da barra inferior deixa de aparecer
                    // pra dono/admin (menuSistemaLinks em BottomNavBar.kt),
                    // abrindo a última vaga da barra pra "Pecuária" no lugar
                    // dele.
                    if (canManage) ic("modulos") {
                        var modulosMenuOpen by remember { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { modulosMenuOpen = true }) {
                                com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.GridView, contentDescription = "Módulos", tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp) /* v281 -- negrito */
                            }
                            com.bragro.mobile.ui.theme.MenuSuspenso(expanded = modulosMenuOpen, onDismissRequest = { modulosMenuOpen = false }, corFixa = com.bragro.mobile.ui.theme.corMenuBarra()) {
                                DropdownMenuItem(
                                    text = { Text("Configurações") },
                                    leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                                    onClick = { modulosMenuOpen = false; onOpenSettings() },
                                )
                                DropdownMenuItem(
                                    text = { Text("Base de Dados") },
                                    leadingIcon = { Icon(IconesVazados.Storage, contentDescription = null) },
                                    onClick = { modulosMenuOpen = false; onOpenBaseDeDados() },
                                )
                                DropdownMenuItem(
                                    text = { Text("Acessos") },
                                    leadingIcon = { Icon(Icons.Outlined.Security, contentDescription = null) },
                                    onClick = { modulosMenuOpen = false; onOpenSeguranca() },
                                )
                                if (home?.donoPlataforma == true) {
                                    DropdownMenuItem(
                                        text = { Text("Painel do dono") },
                                        leadingIcon = { Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null) },
                                        onClick = { modulosMenuOpen = false; onOpenPainelDono() },
                                    )
                                }
                            }
                        }
                    }
                    // Ícone "Configurações" -- réplica do ConfiguracoesMenu do
                    // site (ver topbar.tsx/configuracoes-menu.tsx): dropdown
                    // enxuto com só "Baixar para Android"/"Instalar no
                    // iPhone/iPad" + link "Mais opções" pra tela completa.
                    // Pedido do usuário ("no cabeçalho ao clicar em
                    // configurações aparecer apenas as opções baixar pelo
                    // android e ios... sempre no cabeçalho"): mostrado sempre
                    // que o backend libera (showConfiguracoesIcon já exclui o
                    // OWNER/ADMIN, que agora acessam a tela completa pelo
                    // ícone "Módulos" logo acima).
                    // Lupa global removida (pedido do usuário, v7).
                    if (home?.showConfiguracoesIcon == true) ic("config") {
                        var configMenuOpen by remember { mutableStateOf(false) }
                        var iosStepsOpen by remember { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { configMenuOpen = true }) {
                                com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Settings, contentDescription = "Configurações", tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp) /* v281 -- negrito */
                            }
                            com.bragro.mobile.ui.theme.MenuSuspenso(expanded = configMenuOpen, onDismissRequest = { configMenuOpen = false }, corFixa = com.bragro.mobile.ui.theme.corMenuBarra()) {
                                val apkUrl = home?.apkUrl
                                val apkVersao = home?.apkVersao
                                if (!apkUrl.isNullOrBlank()) {
                                    DropdownMenuItem(
                                        text = { Text("Baixar para Android" + (apkVersao?.let { " (v$it)" } ?: "")) },
                                        leadingIcon = { Icon(Icons.Outlined.Download, contentDescription = null) },
                                        onClick = {
                                            configMenuOpen = false
                                            com.bragro.mobile.ui.util.enqueueApkDownload(logoScreenContext, apkUrl, apkVersao ?: "?")
                                            android.widget.Toast.makeText(logoScreenContext, "Baixando. Você será avisado ao terminar.", android.widget.Toast.LENGTH_SHORT).show()
                                        },
                                    )
                                } else {
                                    DropdownMenuItem(text = { Text("Nenhuma versão Android publicada") }, onClick = {}, enabled = false)
                                }
                                DropdownMenuItem(
                                    text = { Text("Instalar no iPhone/iPad") },
                                    onClick = { configMenuOpen = false; iosStepsOpen = true },
                                )
                                // "Mais opções" removido -- pedido do usuário
                                // (mockup 3: "em configurações exclua o
                                // módulo da lista suspensa mais opções").
                                // Dropdown fica só com as 2 opções de
                                // instalação; a tela completa de
                                // Configurações continua acessível pelo dono/
                                // admin via o ícone "Módulos" do cabeçalho.
                            }
                        }
                        if (iosStepsOpen) {
                            AlertDialog(
                                onDismissRequest = { iosStepsOpen = false },
                                title = { Text("Instalar no iPhone/iPad") },
                                text = {
                                    // Mesmo texto/passo a passo do card equivalente em
                                    // SettingsScreen.kt (AppMobileIosCard) e do site
                                    // (configuracoes-menu.tsx) -- iOS não permite
                                    // instalar um .apk, só via PWA pelo Safari.
                                    Column {
                                        Text(
                                            "No iPhone, instale pelo Safari:",
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                        listOf(
                                            "Abra no Safari.",
                                            "Toque em Compartilhar, na barra inferior.",
                                            "Toque em \"Adicionar à Tela de Início\".",
                                            "Toque em Adicionar.",
                                        ).forEachIndexed { i, step ->
                                            Row(modifier = Modifier.padding(top = 6.dp)) {
                                                Text("${i + 1}.", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, modifier = Modifier.padding(end = 6.dp))
                                                Text(step, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                },
                                confirmButton = { TextButton(onClick = { iosStepsOpen = false }) { Text("Entendi") } },
                            )
                        }
                    }
                    // Ícone "Base de Dados" -- réplica do BaseDeDadosMenu do
                    // site (base-de-dados-menu.tsx): dropdown com as
                    // categorias já cadastradas, agrupadas por setor e
                    // filtradas pelos módulos que esta conta enxerga (Task
                    // #514, ver baseDeDadosCategorias em api/mobile/home).
                    // Pedido do usuário ("na base de dados aparecer somente o
                    // que usar [no setor]"). Sem âncora/rolagem até a
                    // categoria (diferente do site, que rola até #cat-X) --
                    // simplificação: cada item só abre a tela de Base de
                    // Dados, que já mostra tudo liberado pra essa conta.
                    if (home?.showBaseDeDadosIcon == true) ic("db") {
                        var dbMenuOpen by remember { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { dbMenuOpen = true }) {
                                com.bragro.mobile.ui.domain.IconeNegrito(IconesVazados.Storage, contentDescription = "Base de Dados", tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp) /* v281 -- negrito */
                            }
                            com.bragro.mobile.ui.theme.MenuSuspenso(expanded = dbMenuOpen, onDismissRequest = { dbMenuOpen = false }, corFixa = com.bragro.mobile.ui.theme.corMenuBarra()) {
                                val grupos = home?.baseDeDadosCategorias.orEmpty()
                                if (grupos.isEmpty()) {
                                    DropdownMenuItem(text = { Text("Nenhuma categoria cadastrada ainda") }, onClick = {}, enabled = false)
                                } else {
                                    grupos.forEach { grupo ->
                                        Text(
                                            grupo.label /* v273 -- sem caixa alta */,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                        )
                                        // v1.6.28 (mockup v132b, item 3) -- só as listas que preenchem
                                        // os campos do setor, nome legível + campo; sem "Ver tudo".
                                        grupo.categories.forEach { cat ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(grupo.rotulos[cat] ?: cat.lowercase().replaceFirstChar { c -> c.uppercase() }, modifier = Modifier.weight(1f, fill = false))
                                                            grupo.campos[cat]?.let { Text("  $it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                                        }
                                                        grupo.filhos[cat]?.takeIf { it.isNotEmpty() }?.let { f ->
                                                            Text(f.joinToString(" · ") { grupo.rotulos[it] ?: it }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                        }
                                                    }
                                                },
                                                onClick = { dbMenuOpen = false; com.bragro.mobile.ui.basededados.BaseDeDadosFoco.categoria = cat; onOpenBaseDeDados() },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // v454 (mockup v456 aprovado) -- 🔔 central: Notificações, Alertas, Mural e
                    // Monitor juntos; o número é a soma.
                    ic("notif") {
                    var centralAberta by remember { mutableStateOf(false) }
                    val nAlertas = if (home?.hasWidget("inicio.alertas") == true) home?.alerts?.size ?: 0 else 0
                    val nMural = if (home?.hasWidget("inicio.mural") == true) home?.notices?.size ?: 0 else 0
                    val nMonitor = if (home?.hasWidget("inicio.monitor") == true) home?.recentActivity?.size ?: 0 else 0
                    val totalCentral = unreadCount + nAlertas + nMural + nMonitor
                    Box {
                    Box(Modifier.heightIn(min = 40.dp).clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { centralAberta = true; viewModel.loadNotifications() }, contentAlignment = Alignment.Center) {
                        // v580 (mockup aprovado, tela 55) -- sino SIMPLES (o "tocando" virava um borrão em negrito) e o
                        // número verde ao lado, com espaço só dele: não encosta no ícone vizinho nem é cortado.
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            com.bragro.mobile.ui.domain.IconeNegrito(
                                Icons.Outlined.NotificationsNone,
                                contentDescription = if (totalCentral > 0) "Avisos: $totalCentral" else "Avisos",
                                tint = androidx.compose.material3.LocalContentColor.current,
                                size = 22.dp,
                            )
                            if (totalCentral > 0) Text(
                                if (totalCentral > 99) "99+" else totalCentral.toString(),
                                fontSize = 11.sp, lineHeight = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                                maxLines = 1, softWrap = false,
                                modifier = Modifier.padding(bottom = 14.dp),
                            )
                        }
                    }
                    com.bragro.mobile.ui.theme.MenuSuspenso(expanded = centralAberta, onDismissRequest = { centralAberta = false }, corFixa = com.bragro.mobile.ui.theme.corMenuBarra()) {
                        @Composable
                        fun itemCentral(icone: androidx.compose.ui.graphics.vector.ImageVector, rotulo: String, n: Int, acao: () -> Unit) {
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(rotulo, modifier = Modifier.weight(1f).padding(end = 14.dp))
                                        if (n > 0) Text("$n", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                },
                                leadingIcon = { Icon(icone, contentDescription = null) },
                                onClick = { centralAberta = false; acao() },
                            )
                        }
                        itemCentral(Icons.Outlined.NotificationsNone, "Notificações", unreadCount) { notificationsOpen = true }
                        if (home?.hasWidget("inicio.alertas") == true) itemCentral(Icons.Outlined.WarningAmber, "Alertas", nAlertas) { atalhoAberto = "alertas" }
                        if (home?.hasWidget("inicio.mural") == true) itemCentral(Icons.Outlined.Campaign, "Mural", nMural) { atalhoAberto = "mural" }
                        if (home?.hasWidget("inicio.monitor") == true) itemCentral(IconesVazados.OfflineBolt, "Monitor", nMonitor) { atalhoAberto = "monitor" }
                    }
                    }
                    } // fecha ic("notif")
                    // v399 (mockup aprovado) -- Alertas, Avisos e Monitor saem do corpo e viram ícones; a data vira 📅.
                    ic("data") {
                        // v437 (mockup aprovado) -- abre o mesmo calendário dos campos de data dos
                        // formulários (verde do app), em hoje, só para consultar.
                        var calendarioAberto by remember { mutableStateOf(false) }
                        IconButton(onClick = { calendarioAberto = true }) {
                            FolhaData(androidx.compose.material3.LocalContentColor.current) // v402 (mockup aprovado)
                        }
                        if (calendarioAberto) {
                            val hojeMs = java.time.LocalDate.now(java.time.ZoneId.of("America/Sao_Paulo")).atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
                            val estado = androidx.compose.material3.rememberDatePickerState(initialSelectedDateMillis = hojeMs)
                            androidx.compose.material3.DatePickerDialog(
                                onDismissRequest = { calendarioAberto = false },
                                confirmButton = { androidx.compose.material3.TextButton(onClick = { calendarioAberto = false }) { Text("Fechar") } },
                            ) {
                                com.bragro.mobile.ui.theme.OcultarBarraNaJanela() // v581
                                androidx.compose.material3.DatePicker(
                                    state = estado,
                                    title = { Text("Hoje", modifier = Modifier.padding(start = 24.dp, top = 16.dp)) },
                                    colors = com.bragro.mobile.ui.theme.appDatePickerColors(),
                                )
                            }
                        }
                    }
                    // Tema num botão só, sempre visível (fora da rolagem):
                    // cada toque alterna Automático -> Claro -> Escuro.
                    // v454 (mockup v456 aprovado) -- Tema foi para o menu da Conta.
                    // Conta -- SEMPRE visível, fora da área rolável (ver
                    // comentário no Row rolável acima).
                    ic("conta") {
                    Box {
                        IconButton(onClick = { userMenuOpen = true }, enabled = !uploadingAvatar) {
                            val avatarUrl = session?.avatarUrl
                            if (uploadingAvatar) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                            } else if (!avatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = avatarUrl,
                                    contentDescription = "Conta",
                                    modifier = Modifier.size(28.dp).clip(CircleShape),
                                )
                            } else {
                                com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.AccountCircle, contentDescription = "Conta", tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp) /* v281 -- negrito */
                            }
                        }
                        com.bragro.mobile.ui.theme.MenuSuspenso(expanded = userMenuOpen, onDismissRequest = { userMenuOpen = false }, corFixa = com.bragro.mobile.ui.theme.corMenuBarra()) {
                            // Trocar foto direto pelo app -- pedido do
                            // usuário ("coloque também no ícone usuário a
                            // opção de inserir foto").
                            DropdownMenuItem(
                                text = { Text("Alterar foto") },
                                leadingIcon = { Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null) },
                                onClick = { userMenuOpen = false; avatarPickerLauncher.launch("image/*") },
                            )
                            DropdownMenuItem(
                                text = { Text("Sincronizar agora") },
                                leadingIcon = { Icon(Icons.Outlined.CloudSync, contentDescription = null) },
                                onClick = { userMenuOpen = false; viewModel.syncNow(); viewModel.refresh() },
                            )
                            // v454 (mockup v456 aprovado) -- o que saiu do cabeçalho fica aqui.
                            run {
                                val modoTema by com.bragro.mobile.ui.theme.ThemeController.mode.collectAsState()
                                val (iconeTema, rotuloTema) = when (modoTema) {
                                    com.bragro.mobile.data.ThemeMode.AUTO -> Icons.Outlined.BrightnessAuto to "Automático"
                                    com.bragro.mobile.data.ThemeMode.LIGHT -> Icons.Outlined.LightMode to "Claro"
                                    com.bragro.mobile.data.ThemeMode.DARK -> Icons.Outlined.DarkMode to "Escuro"
                                }
                                DropdownMenuItem(
                                    text = { Text("Tema: $rotuloTema") },
                                    leadingIcon = { Icon(iconeTema, contentDescription = null) },
                                    onClick = { com.bragro.mobile.ui.theme.ThemeController.cycle(logoScreenContext) },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Personalizar Início") },
                                leadingIcon = { Icon(Icons.Outlined.DragIndicator, contentDescription = null) },
                                onClick = { userMenuOpen = false; reorganizando = true; selecionados = emptySet() },
                            )
                            if (canManage) DropdownMenuItem(
                                text = { Text("Backup completo") },
                                leadingIcon = { Icon(Icons.Outlined.Backup, contentDescription = null) },
                                onClick = {
                                    userMenuOpen = false
                                    viewModel.downloadBackup { saved ->
                                        val msg = if (saved) "Backup salvo em Downloads" else "Não foi possível salvar o backup"
                                        android.widget.Toast.makeText(logoScreenContext, msg, android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                },
                            )
                            DropdownMenuItem(
                                // v474 (mockup aprovado) -- Sair em laranja.
                                text = { Text("Sair", color = com.bragro.mobile.ui.domain.corAtencao(), fontWeight = FontWeight.SemiBold) },
                                leadingIcon = { Icon(Icons.Outlined.Logout, contentDescription = null, tint = com.bragro.mobile.ui.domain.corAtencao()) },
                                onClick = { userMenuOpen = false; viewModel.logout(onLoggedOut) },
                            )
                        }
                    }
                    } // fecha ic("conta")
                    // Lugar reservado pra logo da organização (canto superior
                    // direito) -- SEMPRE visível agora, fora da área rolável
                    // (ver comentário no Row rolável acima). Cada organização
                    // pode ter uma (orgLogoUrl). Sem logo cadastrada, quem é
                    // OWNER/ADMIN (isAdmin, ver topbar.tsx) vê um botão "+"
                    // convidando a cadastrar uma -- upload é feito DIRETO
                    // aqui pelo app agora (pedido do usuário: "quando clicar
                    // em adicionar a logo, coloque quando clicar a adicionar
                    // a logo por lá mesmo"), sem redirecionar pro site. Com
                    // logo já cadastrada, tocar nela também permite trocar
                    // (só pra quem pode gerenciar).
                    ic("logocliente") {
                    val orgLogoUrl = session?.orgLogoUrl
                    // Modifier de clique extraído (era duplicado nos 2 ramos
                    // abaixo, com ou sem logo cadastrada) -- só quem pode
                    // gerenciar a organização consegue tocar pra trocar/
                    // cadastrar a logo.
                    val logoClickModifier = if (canManage) {
                        Modifier.clickable(enabled = !uploadingLogo) { logoPickerLauncher.launch("image/*") }
                    } else {
                        Modifier
                    }
                    if (!orgLogoUrl.isNullOrBlank()) {
                        Box(
                            modifier = Modifier.size(48.dp).then(logoClickModifier),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (uploadingLogo) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                            } else {
                                AsyncImage(
                                    model = orgLogoUrl,
                                    contentDescription = "Logo da organização",
                                    modifier = Modifier.size(28.dp).clip(RoundedCornerShape(4.dp)),
                                )
                            }
                        }
                    } else {
                        // Placeholder SEMPRE visível -- pedido do usuário
                        // ("o local para colocar a logo do cliente não
                        // aparece, force e reposicione para aparecer"):
                        // antes, quem não podia gerenciar (canManage=false)
                        // e não tinha logo cadastrada caía num Box vazio
                        // (sem ícone, sem borda), ficando literalmente
                        // invisível no cabeçalho -- exatamente o bug
                        // relatado. Agora todo mundo vê um círculo com
                        // borda (mesma cor dos outros ícones do TopAppBar)
                        // marcando o lugar reservado da logo; só quem pode
                        // gerenciar (canManage) consegue tocar pra
                        // cadastrar uma.
                        Box(
                            modifier = Modifier.size(48.dp).then(logoClickModifier),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (uploadingLogo) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                // v23 -- sem o círculo; mesmo tamanho dos outros ícones do cabeçalho.
                                com.bragro.mobile.ui.domain.IconeNegrito(
                                    Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = "Adicionar logo da empresa",
                                    tint = androidx.compose.material3.LocalContentColor.current,
                                    size = 24.dp, // v284 (mockup v357) -- negrito
                                )
                            }
                        }
                    }
                    } // fecha ic("logocliente")
                    // Ordem salva; chave nova entra na posição padrão.
                    val chavesIc = icones.map { it.first }.filter { "ic.$it" !in ocultos }
                    val ordemIc = ordemIcones.filter { it in chavesIc }.toMutableList().also { base ->
                        chavesIc.forEachIndexed { i, k -> if (k !in base) base.add(i.coerceAtMost(base.size), k) }
                        // v454 (mockup v456 aprovado) -- logo da empresa sempre a primeira da margem direita.
                        if (base.remove("logocliente")) base.add("logocliente")
                    }.toList()
                    // v400 -- ícone selecionado (toque no modo ⠿): barrinha ◀ ▶ ⤒ ⤓ ✕ embaixo e alça de tamanho.
                    val selIc = if (reorganizando) selecionados.firstOrNull { it.startsWith("ic.") }?.removePrefix("ic.") else null
                    fun moverIcone(k: String, d: Int) {
                        val nova = ordemIc.toMutableList()
                        val i = nova.indexOf(k)
                        val j = i + d
                        if (i < 0 || j !in nova.indices) return
                        nova[i] = nova[j]; nova[j] = k
                        ordemIcones = nova
                        prefsOrdem.edit().putString("icones", nova.joinToString(",")).apply()
                    }
                    Column(Modifier.fillMaxWidth().padding(top = (espAcima["icones"] ?: 0f).coerceAtLeast(0f).dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        ordemIc.forEach { k ->
                            androidx.compose.runtime.key(k) {
                                var dx by remember { mutableStateOf(0f) }
                                var larg by remember { mutableStateOf(1) }
                                val selEste = selIc == k
                                val esc = icEsc[k] ?: 1f
                                // v580 -- a célula do sino cresce com o número (1, 2 ou 3 casas).
                                val nSino = if (k != "notif") 0 else unreadCount + (if (home?.hasWidget("inicio.alertas") == true) home?.alerts?.size ?: 0 else 0) +
                                    (if (home?.hasWidget("inicio.mural") == true) home?.notices?.size ?: 0 else 0) + (if (home?.hasWidget("inicio.monitor") == true) home?.recentActivity?.size ?: 0 else 0)
                                Box(
                                    Modifier.weight(if (nSino == 0) 1f else if (nSino < 10) 1.2f else if (nSino < 100) 1.45f else 1.7f)
                                        .onSizeChanged { larg = it.width.coerceAtLeast(1) }
                                        .zIndex(if (dx != 0f) 1f else 0f)
                                        .graphicsLayer { translationX = dx }
                                        .then(if (reorganizando) Modifier.padding(1.dp).border(if (selEste) 2.dp else 1.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (selEste) 1f else 0.45f), RoundedCornerShape(8.dp)) else Modifier),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(Modifier.graphicsLayer(scaleX = esc, scaleY = esc)) { icones.first { it.first == k }.second() }
                                    if (reorganizando) {
                                        Box(
                                            Modifier.matchParentSize()
                                                .pointerInput(k) {
                                                    detectTapGestures(onTap = { selecionados = if ("ic.$k" in selecionados) emptySet() else setOf("ic.$k") })
                                                }
                                                .pointerInput(k, ordemIc) {
                                                    detectDragGestures(
                                                        onDragEnd = {
                                                            val passo = (dx / larg).roundToInt()
                                                            if (passo != 0) {
                                                                val nova = ordemIc.toMutableList()
                                                                val i = nova.indexOf(k)
                                                                nova.removeAt(i)
                                                                nova.add((i + passo).coerceIn(0, nova.size), k)
                                                                ordemIcones = nova
                                                                prefsOrdem.edit().putString("icones", nova.joinToString(",")).apply()
                                                            }
                                                            dx = 0f
                                                        },
                                                        onDragCancel = { dx = 0f },
                                                    ) { ch, d -> ch.consume(); dx += d.x }
                                                },
                                        )
                                        if (selEste) Box(
                                            Modifier.align(Alignment.BottomEnd).size(10.dp)
                                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(2.dp))
                                                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                                                .pointerInput(k) {
                                                    detectDragGestures(onDragEnd = { salvarMapaF("icEsc", icEsc) }) { ch, d ->
                                                        ch.consume()
                                                        icEsc = icEsc + (k to ((icEsc[k] ?: 1f) + (d.x + d.y) / (80f * density)).coerceIn(0.6f, 1.6f))
                                                    }
                                                },
                                        )
                                    }
                                }
                            }
                        }
                        // ⠿ fixo no fim: toque liga/termina; no modo reorganizar, segurar o ✓ restaura tudo.
                        // v454 (mockup v456 aprovado) -- fora do modo reorganizar o ⠿ fica no menu da Conta
                        // ("Personalizar Início"); aqui só aparece o ✓ para salvar.
                        if (reorganizando) Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Box(
                                Modifier.size(40.dp).combinedClickable(
                                    onClick = { if (reorganizando) salvarNaConta(); reorganizando = !reorganizando; selecionados = emptySet() },
                                    onLongClick = {
                                        if (reorganizando) confirmarRestaurar = true
                                    },
                                ),
                                contentAlignment = Alignment.Center,
                            ) {
                                com.bragro.mobile.ui.domain.IconeNegrito(
                                    if (reorganizando) com.bragro.mobile.ui.domain.IconesVazados.Salvar else Icons.Outlined.DragIndicator,
                                    contentDescription = if (reorganizando) "Salvar" else "Reorganizar",
                                    tint = if (reorganizando) MaterialTheme.colorScheme.primary else androidx.compose.material3.LocalContentColor.current,
                                    size = 24.dp,
                                )
                            }
                        }
                    }
                    // v423 (mockup aprovado) -- ↺ Restaurar padrão (com confirmação) e ✓ Salvar, com nome.
                    if (reorganizando) {
                        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                            Row(Modifier.clickable { confirmarRestaurar = true }.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(" Restaurar padrão", style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(Modifier.clickable { salvarNaConta(); reorganizando = false; selecionados = emptySet() }.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text(" Salvar", style = MaterialTheme.typography.bodyMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    if (confirmarRestaurar) {
                        AlertDialog(
                            onDismissRequest = { confirmarRestaurar = false },
                            // v492 (pendência 3) -- ✓ verde e ✕ na linha do título.
                            title = {
                                com.bragro.mobile.ui.domain.TituloJanela("Voltar ao layout padrão?", onFechar = { confirmarRestaurar = false }, divisoria = true) {
                                    androidx.compose.material3.IconButton(onClick = {
                                    confirmarRestaurar = false
                                    run {
                                        run {
                                            ordemInicio = emptyList(); larguras = emptyMap(); alturas = emptyMap(); espacos = emptyMap(); ocultos = emptySet(); selecionados = emptySet()
                                            ordemIcones = emptyList(); logoPos = 0; logoAlt = 40f
                                            largF = emptyMap(); altDp = emptyMap(); espAcima = emptyMap(); desloc = emptyMap(); icEsc = emptyMap()
                                            prefsOrdem.edit().remove("ordem").remove("meia").remove("larguras").remove("alturas").remove("espacos").remove("ocultos").remove("icones").remove("logoPos").remove("logoAlt")
                                                .remove("largF").remove("altDp").remove("espAcima").remove("desloc").remove("icEsc").apply()
                                            android.widget.Toast.makeText(logoScreenContext, "Início restaurado", android.widget.Toast.LENGTH_SHORT).show()
                                            escopoLayout.launch { layoutConta.enviar(null) } // v423 -- volta ao padrão na conta também
                                        }
                                    }
                                    }) { com.bragro.mobile.ui.domain.IconeNegrito(androidx.compose.material.icons.Icons.Outlined.CheckCircle, contentDescription = "Restaurar", tint = MaterialTheme.colorScheme.primary, size = 22.dp) }
                                }
                            },
                            text = { Text("Blocos, espaços e ícones do cabeçalho voltam como vieram. Vale para esta conta em qualquer celular.", style = MaterialTheme.typography.bodySmall) },
                            confirmButton = {},
                        )
                    }
                    if (selIc != null) {
                        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.Center) {
                            BarraAjuste(
                                listOf(
                                    Triple(Icons.Outlined.ChevronLeft, "Para a esquerda", { moverIcone(selIc, -1) }),
                                    Triple(Icons.Outlined.ChevronRight, "Para a direita", { moverIcone(selIc, 1) }),
                                    Triple(Icons.Outlined.VerticalAlignTop, "Menos espaço acima", { espAcima = espAcima + ("icones" to ((espAcima["icones"] ?: 0f) - 2f).coerceAtLeast(0f)); salvarMapaF("espAcima", espAcima) }),
                                    Triple(Icons.Outlined.VerticalAlignBottom, "Mais espaço acima", { espAcima = espAcima + ("icones" to (espAcima["icones"] ?: 0f) + 2f); salvarMapaF("espAcima", espAcima) }),
                                    Triple(Icons.Outlined.Close, "Tirar", {
                                        ocultos = ocultos + "ic.$selIc"; selecionados = emptySet()
                                        prefsOrdem.edit().putString("ocultos", ocultos.joinToString(",")).apply()
                                    }),
                                ),
                            )
                        }
                    }
                    } // fecha Column dos ícones
                    } // fecha lambda headerTrailingContent

                    // v399 (mockup aprovado) -- logo sozinha na 1ª linha, ícones na linha de baixo, com espaço.
                    // v400 (mockup aprovado) -- tocar na logo (modo ⠿) mostra as alças de tamanho e a barrinha
                    // ▲▼ (espaço acima) ◀▶ (2 dp para o lado) ⤒⤓ (espaço até os ícones).
                    val larguraCab = with(androidx.compose.ui.platform.LocalDensity.current) { maxWidth.toPx() }
                    Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 10.dp, top = (4f + (espAcima["logo"] ?: 0f)).coerceAtLeast(0f).dp, bottom = 0.dp)) { // v436 -- bottom 6 → 0
                        var ldx by remember { mutableStateOf(0f) }
                        val selLogo = reorganizando && "logo" in selecionados
                        // v435 (mockup aprovado) -- slogan ao lado da logo, em até 2 linhas (a letra diminui
                        // sozinha até caber), sem "BRAgro —"; a linha do slogan embaixo dos ícones saiu.
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .offset(x = (desloc["logo.x"] ?: 0f).dp)
                                    .graphicsLayer { translationX = ldx }
                                    .then(
                                        if (reorganizando) Modifier
                                            .border(if (selLogo) 2.dp else 1.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (selLogo) 1f else 0.45f), MaterialTheme.shapes.small)
                                            .pointerInput("logo") { detectTapGestures(onTap = { selecionados = if ("logo" in selecionados) emptySet() else setOf("logo") }) }
                                            .pointerInput(logoPos) {
                                                detectDragGestures(
                                                    onDragEnd = {
                                                        val passo = (ldx / (larguraCab / 3f)).roundToInt()
                                                        if (passo != 0) {
                                                            logoPos = (logoPos + passo).coerceIn(0, 2)
                                                            prefsOrdem.edit().putInt("logoPos", logoPos).apply()
                                                        }
                                                        ldx = 0f
                                                    },
                                                    onDragCancel = { ldx = 0f },
                                                ) { ch, d -> ch.consume(); ldx += d.x }
                                            }
                                        else Modifier,
                                    ),
                            ) {
                                com.bragro.mobile.ui.login.MarcaBRAgro(modifier = Modifier.padding(6.dp).height(logoAlt.dp).widthIn(max = (logoAlt * 3.4f).dp))
                                if (selLogo) AlcasAjuste(
                                    onDelta = { dw, dh -> logoAlt = (logoAlt + (dh + dw / 3.4f) / densidade).coerceIn(20f, 96f) },
                                    onFim = { prefsOrdem.edit().putFloat("logoAlt", logoAlt).apply() },
                                )
                            }
                            // v455 (mockup v458) -- ícones na mesma linha da logo; o slogan desce para baixo.
                            Box(Modifier.weight(1f).padding(start = 8.dp)) {
                                androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalMinimumInteractiveComponentEnforcement provides false) { headerTrailingContent() }
                            }
                        }
                        if (selLogo) {
                            fun somar(chave: String, d: Float, min: Float) {
                                espAcima = espAcima + (chave to ((espAcima[chave] ?: 0f) + d).coerceAtLeast(min))
                                salvarMapaF("espAcima", espAcima)
                            }
                            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.Center) {
                                BarraAjuste(
                                    listOf(
                                        Triple(Icons.Outlined.KeyboardArrowUp, "Subir", { somar("logo", -2f, -4f) }),
                                        Triple(Icons.Outlined.KeyboardArrowDown, "Descer", { somar("logo", 2f, -4f) }),
                                        Triple(Icons.Outlined.ChevronLeft, "Para a esquerda", { desloc = desloc + ("logo.x" to (desloc["logo.x"] ?: 0f) - 2f); salvarMapaF("desloc", desloc) }),
                                        Triple(Icons.Outlined.ChevronRight, "Para a direita", { desloc = desloc + ("logo.x" to (desloc["logo.x"] ?: 0f) + 2f); salvarMapaF("desloc", desloc) }),
                                        Triple(Icons.Outlined.VerticalAlignTop, "Menos espaço até o slogan", { somar("logo.abaixo", -2f, -12f) }),
                                        Triple(Icons.Outlined.VerticalAlignBottom, "Mais espaço até o slogan", { somar("logo.abaixo", 2f, -12f) }),
                                    ),
                                )
                            }
                        }
                        Spacer(Modifier.height((4f + (espAcima["logo.abaixo"] ?: 0f)).coerceAtLeast(0f).dp))
                        // v455 (mockup v458) -- slogan inteiro abaixo da logo e dos ícones, na cor do texto (sem verde).
                        Text(
                            "Conectando a força da nossa terra, carregando o Brasil no coração.",
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            fontStyle = FontStyle.Italic,
                            // v458 (mockup v460 aprovado) -- verde médio (nem apagado nem forte).
                            color = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) androidx.compose.ui.graphics.Color(0xFF8FBF9A) else androidx.compose.ui.graphics.Color(0xFF4A7D58),
                            modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 8.dp, bottom = 4.dp),
                        )
                    }
                } // fecha BoxWithConstraints. Nota histórica: este fechamento
                // (que antes fechava a "Row externa" logo + cluster num único
                // Row) ficou faltando desde a v1.2.60 (bug real, nunca pego
                // por build nenhum até agora) -- só a Row interna de rolagem
                // horizontal estava sendo fechada.
                // Fazenda/Safra/Cultura saíram daqui -- pedido do usuário
                // ("transfira para baixo do slogan os ícones fazenda, safra
                // cultura"): agora ficam dentro do item "greeting" da
                // LazyColumn, logo abaixo do slogan ("Conectando a força da
                // nossa terra..."), ver mais abaixo neste arquivo. Sem essa
                // linha aqui, o divisor volta a ficar colado na logo.
                // Filete decorativo com gradiente verde->amarelo->azul (cores
                // da bandeira do Brasil) separando o cabeçalho da saudação --
                // mockup aprovado pelo usuário, réplica do
                // bg-gradient-to-r from-primary via-brazil-yellow to-brazil-blue
                // do topbar.tsx (site Next.js). Logo/ícones do cabeçalho
                // acima permanecem com o mesmo tamanho de sempre -- a causa
                // raiz do respiro desigual (vão grande acima, colado abaixo)
                // já foi corrigida na raiz logo acima (Image com
                // alignment=BottomCenter + Row com verticalAlignment=Bottom,
                // ancorando o pixel visível da logo/ícones na base da caixa
                // de 150dp, sem precisar de nenhum offset chutado aqui).
                // Com isso, só falta um respiro FIXO e IGUAL dos dois lados
                // do filete -- 8dp acima e 8dp abaixo, nada de offset.
                // Pedido do usuário ("suba duas linhas o logo/ícones, solte
                // uma linha, coloque o filete, solte outra linha, e a frase
                // de boas vindas"): logo já subiu (altura da caixa reduzida
                // de 150dp pra 80dp acima, eliminando o vão morto) -- aqui
                // ficam os dois respiros de "uma linha" (16dp, igual à altura
                // de uma linha de texto comum) antes e depois do filete.
                // v281 (mockup v343) -- sem a linha abaixo do cabeçalho; o Início sobe.
                // v436 (mockup aprovado) -- Início sobe uma linha: sem o espaço extra abaixo do cabeçalho.
            }
        },
    ) { padding ->
    androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.domain.LocalIconeNegrito provides true) { // v286 (mockup v362 item 5) -- ícones dos blocos em negrito
        val data = home

        if (notificationsOpen) {
            NotificationsDialog(
                items = notifications,
                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                onDismiss = { notificationsOpen = false },
            )
        }

        // v399 -- Alertas, Avisos e Monitor (ícones do cabeçalho) abrem aqui.
        val atalho = atalhoAberto
        if (atalho != null && data != null) {
            HomeAtalhoDialog(data, atalho, onDismiss = { atalhoAberto = null }, canManage = canManage, viewModel = viewModel, onOpenDomain = { id -> atalhoAberto = null; onOpenDomain(id) })
        }

        if (pendingDialogOpen) {
            PendingSyncDialog(items = pendingItems, onDismiss = { pendingDialogOpen = false }, viewModel = viewModel)
        }

        if (showOnboardingTour) {
            OnboardingTourDialog(
                onFinish = {
                    showOnboardingTour = false
                    viewModel.viewModelScope.launch {
                        com.bragro.mobile.data.OnboardingStore(onboardingContext).markTourSeen()
                    }
                },
            )
        }

        val kpisLista = data?.let { kpisVisiveis(it) } ?: emptyList()
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).onSizeChanged { larguraLista = (it.width - 36 * densidade).coerceAtLeast(1f) },
            // Topo reduzido de 6dp pra 2dp -- pedido do usuário ("diminua a
            // distância consideravelmente de 'olá bom dia' para a logo"):
            // "Olá, bem-vindo" sobe bem mais perto da linha divisória/logo
            // acima. Ajudou também remover a linha de fazenda/safra/cultura
            // que antes ficava entre a logo e essa linha (ver comentário no
            // Row do TopAppBar acima) -- já reduziu boa parte da distância
            // sozinho, essa mudança aqui é o resto.
            // v488 (lote14 #14) -- com um bloco selecionado no modo ⠿ a tela não rola: o dedo é das alças.
            userScrollEnabled = !(reorganizando && selecionados.isNotEmpty()),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 0.dp, bottom = 12.dp), // v274 (mockup v329) -- margem um pouco maior
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // v436 -- o item "greeting" só existe quando tem algo a mostrar (carregando ou pendências);
            // vazio ele ainda somava o espaçamento da lista e empurrava o Início para baixo.
            if (data == null || pending > 0) item(key = "greeting") {
                // Desloca só este bloco (saudação + linhas abaixo) um pouco
                // pra cima, mais perto do cabeçalho -- pedido do usuário
                // ("aproxime a saudação da logo/cabeçalho, sem alterar
                // tamanho da logo nem os ícones"). contentPadding do
                // LazyColumn acima já estava em top=0.dp (mínimo possível
                // sem ficar negativo), então o ajuste fica aqui, via
                // offset negativo aplicado SÓ a este item -- não toca em
                // nenhum modifier do Row/Column do cabeçalho (logo+ícones)
                // no topBar do Scaffold, lá acima.
                //
                // Esse -8dp foi calibrado ANTES de existir o filete
                // decorativo (commit c5a65a3, depois deste aqui). Com o
                // filete somando +3dp de altura ao cabeçalho e o -8dp ainda
                // puxando a saudação pra cima com a mesma força de antes, o
                // resultado reportado pelo usuário é a saudação ficando
                // praticamente colada no filete (quase 0dp de respiro),
                // enquanto o espaço ANTES do filete (ver offset condicional
                // no Box do filete, acima) ficava bem maior. Reduzindo pra
                // 0.dp aqui, deixamos o espaçamento natural do LazyColumn
                // aparecer abaixo do filete, pra ficar parecido com o
                // respiro deixado acima dele.
                Column(modifier = Modifier.offset(y = 0.dp)) {
                    // v320 (mockup v320b aprovado) -- no lugar do "Olá, bem-vindo de
                    // volta": o slogan com BRAgro no início e a data pequena.
                    // v284 (mockup v357b) -- slogan sem "BRAgro —", até a margem; o dia
                    // da semana e a data ficam à direita, na última linha do slogan.
                    // v289 (mockup v378) -- data (e o ⠿) à direita, uma linha acima do slogan;
                    // o slogan volta a começar com "BRAgro —".
                    // v396b (mockup aprovado) -- data+slogan, botões do setor e Alertas/Monitor/Avisos viraram
                    // blocos móveis (ver bloco("saudacao") etc. abaixo). Aqui ficam só os avisos de sincronização,
                    // e o ⠿ quando a data foi tirada do Início.
                    if (data == null) {
                    Text(
                        "BRAgro — Conectando a força da nossa terra, carregando o Brasil no coração.",
                        style = MaterialTheme.typography.titleSmall, // v274 (mockup v329) -- fonte menor
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    )
                    }
                    // v453 (mockup v454 aprovado) -- faixa dos dados de exemplo.
                    if (home?.exemploAtivo == true) {
                        val ctxExemplo = androidx.compose.ui.platform.LocalContext.current
                        val escopoExemplo = androidx.compose.runtime.rememberCoroutineScope()
                        var confirmarExemplo by remember { mutableStateOf(false) }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                .border(1.dp, androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("EXEMPLO", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = com.bragro.mobile.ui.domain.corAtencao())
                            Text(if (confirmarExemplo) "  Apagar só os dados de exemplo?" else "  Dados de demonstração ativos", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            if (home?.podeApagarExemplo == true) {
                                if (confirmarExemplo) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                                        escopoExemplo.launch {
                                            com.bragro.mobile.data.repo.ExtrasRepository(ctxExemplo).run("apagar_exemplo")
                                            viewModel.refresh(ctxExemplo)
                                        }
                                        confirmarExemplo = false
                                    }.padding(horizontal = 6.dp)) { // v581 -- ✓ no círculo
                                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Text(" Sim", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Text("Não", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable { confirmarExemplo = false })
                                } else {
                                    Text("🗑 Apagar", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { confirmarExemplo = true })
                                }
                            }
                        }
                    }
                    // v452 (mockups v449/v453 aprovados) -- aviso de versão nova do app.
                    LaunchedEffect(home?.apkVersao, home?.apkUrl) { com.bragro.mobile.ui.theme.AtualizacaoApp.informarApk(home?.apkVersao, home?.apkUrl) }
                    val apkNovo by com.bragro.mobile.ui.theme.AtualizacaoApp.apk.collectAsState()
                    if (apkNovo != null && com.bragro.mobile.ui.theme.AtualizacaoApp.temNova()) {
                        val ctxAtualiza = androidx.compose.ui.platform.LocalContext.current
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                                .clickable {
                                    com.bragro.mobile.ui.util.enqueueApkDownload(ctxAtualiza, apkNovo!!.second, apkNovo!!.first)
                                    android.widget.Toast.makeText(ctxAtualiza, "Baixando. Você será avisado ao terminar.", android.widget.Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("⬆ Versão ${apkNovo!!.first} disponível", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("Atualizar", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    if (pending > 0) {
                        // Virou um banner destacado (ícone + fundo tonal em
                        // âmbar) em vez de texto simples -- pedido do
                        // usuário (apontou esse aviso numa captura de tela
                        // como algo que precisa chamar mais atenção).
                        // Clicável agora -- pedido do usuário ("poderia
                        // saber ao clicar na frase quais são os
                        // registros"): abre um diálogo com o módulo, tipo
                        // de operação e horário de cada pendência na fila.
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .then(com.bragro.mobile.ui.theme.blocoColorido3d(2, RoundedCornerShape(8.dp))) // v492 -- Proposta A em relevo
                                .clickable { pendingDialogOpen = true }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.CloudSync, contentDescription = null, tint = BrOrange, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "$pending registro(s) aguardando conexão. Toque para ver.",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = BrOrange,
                            )
                        }
                        // Task #124 (conflito de sync) -- item(ns) da fila
                        // que o backend recusou com 409 CONFLICT (outro
                        // aparelho editou o MESMO registro antes deste
                        // sincronizar) NÃO entram mais no retry automático
                        // (ver RecordRepository.syncAll/hasPending) -- sem
                        // este segundo aviso, o problema ficaria invisível
                        // pro usuário (o registro simplesmente nunca
                        // sincronizaria, sem explicação nenhuma na tela).
                        // Cor de erro (mais forte que o âmbar de "pendente
                        // normal" acima) porque isso não se resolve só
                        // esperando conexão -- precisa de uma ação do
                        // usuário.
                        if (pendingItems.any { it.conflictMessage != null }) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(8.dp))
                                    .clickable { pendingDialogOpen = true }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Alterado em outro aparelho. Abra e confira antes de salvar.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }
                }
            }

            if (data == null) {
                item(key = "empty") {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (loading) "Carregando..." else "Sem dados ainda. Conecte-se à internet e atualize.",
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
                return@LazyColumn
            }

            // Sequência do Canvas (site) portada pro app -- pedido do
            // usuário ("implemente nessa sequencia no app nativo depois de
            // mural de avisos pra cima implemente nesta sequencia da
            // plataforama"): filtros (agora em pill, ver FarmSelectorButton/
            // GlobalFieldSelectorButton) → círculos das fazendas → card de
            // detalhe (Custo médio/ha) → estágio da safra/janela → captura
            // rápida → sugestão adaptativa, TODOS antes do Mural de Avisos,
            // na mesma ordem do dashboard web (page.tsx).
            // Cada bloco da Início abaixo agora pode ser ligado/desligado
            // por membro (pedido do usuário, ver Segurança e Acessos no
            // site -- vale pros dois, site e app) -- data.hasWidget() lê
            // allowedWidgets vindo de /api/mobile/home; null (backend
            // antigo ou ninguém restringiu nada) = mostra tudo.
            // v288 (mockup v372) -- os blocos abaixo são coletados e emitidos na
            // ordem escolhida pelo usuário (modo reorganizar, ícone ⠿ na linha da data).
            val blocos = mutableListOf<Pair<String, @Composable androidx.compose.foundation.lazy.LazyItemScope.() -> Unit>>()
            fun bloco(key: String, conteudo: @Composable androidx.compose.foundation.lazy.LazyItemScope.() -> Unit) { blocos += key to conteudo }
            // v396b (mockup aprovado) -- logo, data+slogan, botões do setor e Alertas/Monitor/Avisos também
            // são blocos (só os ícones do cabeçalho ficam fixos). A logo fica no cabeçalho enquanto for o
            // 1º bloco; ao descer, vira um bloco do Início.
            // v435 -- bloco "saudacao" (slogan) removido: o slogan está ao lado da logo.
            if (com.bragro.mobile.ui.nav.BotoesSetor.itens.value.isNotEmpty()) {
            bloco("setor") {
                    val botoesSetor = com.bragro.mobile.ui.nav.BotoesSetor.itens.value
                    if (botoesSetor.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        ) {
                            botoesSetor.forEach { b ->
                                androidx.compose.material3.Surface(
                                    onClick = b.onClick,
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                                    color = com.bragro.mobile.ui.theme.blocoCor(),
                                    shadowElevation = com.bragro.mobile.ui.theme.sombraBloco(),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.Transparent),
                                    modifier = (if (botoesSetor.size == 1) Modifier.width(170.dp) else Modifier.weight(1f)).then(com.bragro.mobile.ui.theme.haloBloco(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        com.bragro.mobile.ui.domain.IconeNegrito(b.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 18.dp)
                                        Spacer(Modifier.width(6.dp))
                                        Text(com.bragro.mobile.ui.domain.exibirTexto(b.label), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
            }
            }
            // v290 (mockup v379) -- filtros, canvas e custos num bloco só.
            if (data.hasWidget("inicio.filtros") || data.hasWidget("inicio.canvas")) {
            bloco("canvas") {
                com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth()) {
                androidx.compose.runtime.CompositionLocalProvider(LocalCanvasSemBorda provides true) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (data.hasWidget("inicio.filtros")) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FarmSelectorButton(asPill = true, onChanged = { viewModel.onFiltroGlobalChanged(logoScreenContext) })
                        SafraSelectorButton(asPill = true, onChanged = { viewModel.onFiltroGlobalChanged(logoScreenContext) })
                        CulturaSelectorButton(asPill = true, onChanged = { viewModel.onFiltroGlobalChanged(logoScreenContext) })
                        // v428 (mockup aprovado) -- aviso dos filtros no ⓘ.
                        com.bragro.mobile.ui.theme.DicaInfo("Escolha Fazenda, Safra e Cultura para ver o detalhe de uma fazenda. Sem isso, a barra mostra o total do que está filtrado.")
                    }
                }
                val canvas = if (data.hasWidget("inicio.canvas")) data.canvas else null
                if (canvas != null) {
                    CanvasCirclesRow(
                        fazendas = canvas.fazendas,
                        selectedId = selecionadaFazendaId,
                        onSelect = { id ->
                            selecionadaFazendaId = id
                            // v427 (mockup aprovado) -- tocar no círculo escolhe a fazenda no filtro.
                            canvas.fazendas.find { it.id == id }?.let { f ->
                                if (FarmSelection.selected.value != f.nome) {
                                    FarmSelection.choose(logoScreenContext, f.nome)
                                    viewModel.onFiltroGlobalChanged(logoScreenContext)
                                }
                            }
                        },
                        safra = SafraSelection.selected.value,
                        cultura = CulturaSelection.selected.value,
                        onAbrirMapa = {}, // v292 (mockup v385) -- sem mapa dos talhões no Início (fica no cadastro de fazendas)
                    )
                    val fazendaSelecionada = canvas.fazendas.find { it.id == selecionadaFazendaId }
                    // v428 (mockup aprovado) -- barra de custos sempre no bloco: com Fazenda, Safra e
                    // Cultura escolhidas mostra a fazenda; sem isso, o total do que está filtrado.
                    val fazSel = FarmSelection.selected.value
                    val safSel = SafraSelection.selected.value
                    val culSel = CulturaSelection.selected.value
                    val resumoCusto = if (fazSel != null && safSel != null && culSel != null && fazendaSelecionada != null) fazendaSelecionada
                    else canvas.fazendas.firstOrNull()?.let { primeira ->
                        val porCat = linkedMapOf<String, Double>()
                        var soma = 0.0
                        var area = 0.0
                        canvas.fazendas.forEach { f ->
                            f.breakdown.forEach { b -> porCat[b.categoria] = (porCat[b.categoria] ?: 0.0) + b.valor }
                            val a = f.areaFiltroHa ?: f.areaHa
                            if (f.custoHaMedio != null && a > 0) { soma += f.custoHaMedio * a; area += a }
                        }
                        primeira.copy(
                            nome = fazSel ?: "Todas as fazendas",
                            culturaAtual = if (safSel == null && culSel == null) "todas as safras e culturas" else (culSel ?: "todas as culturas"),
                            safraAtual = if (safSel == null && culSel == null) null else (safSel ?: "todas as safras"),
                            custoHaMedio = if (area > 0) soma / area else null,
                            breakdown = porCat.map { (c, v) -> com.bragro.mobile.data.model.CanvasBreakdownItemData(c, v) },
                            tendencia = null,
                        )
                    }
                    if (resumoCusto != null) {
                        androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        CanvasDetailCard(resumoCusto)
                    }
                }
                }
                }
                }
            }
            }
            // Bloco "Estagio da safra + Sugestao" REMOVIDO da Início --
            // pedido do usuario ("não é necessário o bloco no dashboard do
            // estágio e pragas na plataforma e no app native"): mesma
            // remocao ja feita no site (dashboard/page.tsx) -- a sugestao da
            // fase "vegetativo" apontava pra Pragas, e nem esse card nem o
            // de Estagio sao necessarios na Início nos dois lados agora.
            // EstagioSugestaoCard (CanvasSection.kt) fica sem uso aqui --
            // nao apagado do arquivo pra nao arriscar quebrar outro call
            // site sem confirmar, mas pode ser removido numa faxina futura
            // se ninguem mais chamar.

            // Mural/Alertas/Monitor viraram atalhos em pílula abaixo do slogan
            // (ver HomeShortcutsRow) -- pedido do usuário.
            // Revertido -- pedido do usuário ("os kpis estão dentro do
            // monitor em tempo real, volte eles para a posição original"):
            // dentro do Monitor os cards ficavam espremidos (Card dentro de
            // Card, menos largura disponível) e os rótulos cortavam
            // ("Itens no e...", "Operaç...", "Colabor..."). Volta a ser
            // seção própria, largura cheia.
            // v1.6.59 (site v295) -- Início sem indicadores/Destaques.
            // Indicador "barra segmentada por categoria" por setor -- réplica do
            // dashboard web (dashboard-breakdown.ts/category-breakdown-card.tsx),
            // pedido do usuário ("replique o que ainda falta da plataforma no
            // native"). Cada card só aparece quando o widget está liberado E o
            // backend retornou dados pro setor (não null -- setor sem nenhum
            // registro na janela de 30 dias).
            // v288 (mockup v369 aprovado) -- os KPIs marcados em "Personalizar
            // Início" voltam pro Início (o KpiGrid existia mas não era chamado).
            if (data.allowedWidgets?.any { it.startsWith("inicio.kpi.") } ?: true) {
                // v396b -- cada KPI é um bloco (selecionável sozinho).
                kpisLista.forEach { (id, kpi) -> bloco(id) { KpiMini(kpi, modifier = Modifier.fillMaxWidth()) } }
            }
            data.breakdowns?.financeiro?.let { b ->
                if (data.hasWidget("inicio.breakdown.financeiro")) {
                    bloco("breakdown-financeiro") { CategoryBreakdownCard(titulo = "Financeiro", data = b) }
                }
            }
            data.breakdowns?.estoque?.let { b ->
                if (data.hasWidget("inicio.breakdown.estoque")) {
                    bloco("breakdown-estoque") { CategoryBreakdownCard(titulo = "Estoque", data = b) }
                }
            }
            data.breakdowns?.rh?.let { b ->
                if (data.hasWidget("inicio.breakdown.rh")) {
                    bloco("breakdown-rh") { CategoryBreakdownCard(titulo = "RH", data = b) }
                }
            }
            // "breakdown-safra" REMOVIDO -- bug real reportado pelo usuário com
            // print (setor Safra, Início): esse card (Custo médio/ha por
            // CULTURA) duplicava informação já mostrada pelo CanvasDetailCard
            // logo acima (Custo médio/ha da fazenda selecionada, com barra por
            // CATEGORIA -- Custeio/Insumos/Defensivos), e quando só existe 1
            // cultura na janela filtrada (caso comum, ver print) o card de
            // Safra virava uma barra única sem nenhuma quebra útil -- menos
            // informação que o Canvas, que sempre mostra a quebra completa
            // por categoria. Único setor com essa sobreposição (Financeiro/
            // Estoque/RH/Frota não têm equivalente no Canvas), então só este
            // card saiu -- os outros 4 continuam normalmente.
            data.breakdowns?.frota?.let { b ->
                if (data.hasWidget("inicio.breakdown.frota")) {
                    bloco("breakdown-frota") { CategoryBreakdownCard(titulo = "Frota", data = b) }
                }
            }
            // Clima virou linha PRÓPRIA, sozinho -- bug real reportado pelo
            // usuário ("a previsão de clima semanal fica apenas um kpi
            // inteiro na linha?"): antes Clima dividia a linha 1/3 (ou 1/2)
            // com Câmbio/Destaques (ver histórico abaixo), o que fazia
            // sentido quando ClimaCard só mostrava "agora" (ícone+°C+máx/mín,
            // cabe fácil num terço da tela) -- mas depois a previsão de 5
            // dias foi adicionada (dia+ícone+máx/mín por coluna, ver
            // ClimaCard abaixo) e 5 colunas espremidas num terço da largura
            // da tela viravam texto quebrado/ilegível (exatamente o
            // "32°/18°33/22°" grudado que apareceu num print anterior).
            // Câmbio e Destaques continuam dividindo uma linha entre si
            // (mesma lógica de antes, só sem o Clima no meio).
            //
            // Comentário antigo (contexto histórico, mesma linha 3-way):
            // pedido do usuário com print ("recolha o kpi de câmbio pela
            // metade, suba o kpi destaques para o lado do kpi câmbio"):
            // antes Destaques ficava numa linha própria ao lado de
            // "Fazendas cadastradas", e Câmbio sozinho ocupava a linha
            // inteira quando Clima não aparecia (setor sem "inicio.clima",
            // ex. Financeiro). weight(1f) em cada um reparte a linha em
            // partes iguais entre só os que aparecerem, sem sobrar vão
            // vazio (mesmo critério do site, dashboard/page.tsx auto-fit).
            val clima = weather?.weather
            val fx = weather?.fx
            val showClima = data.hasWidget("inicio.clima") && clima != null
            val showCambio = data.hasWidget("inicio.cambio") && fx != null
            val showDestaques = data.hasWidget("inicio.destaques")
            if (showClima) {
                // v139 -- fazenda sem localização: avisa de onde é a previsão.
                data.climaSemLocalizacao?.let { sem ->
                    bloco("clima-aviso") {
                        val laranja = androidx.compose.ui.graphics.Color(0xFFD9822B)
                        androidx.compose.material3.Surface(
                            onClick = onOpenBaseDeDados,
                            color = laranja.copy(alpha = 0.12f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                if (sem == "todas") "Fazendas sem localização: previsão de Tupaciguara/MG. Toque para definir."
                                else "$sem sem localização: previsão de ${data.climaLocal ?: "Tupaciguara/MG"}. Toque para definir.",
                                color = laranja,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
                bloco("clima") {
                    // v286 (mockup v362 item 5) -- Clima sempre minimalista, como na plataforma.
                    ClimaResumo(clima!!, onClick = { blocosAbertos = !blocosAbertos }, aberto = blocosAbertos)
                }
            }
            // v1.6.59 (site v295) -- Grãos logo depois do Clima; Câmbio e Pecuária em seguida.
            if (!com.bragro.mobile.ui.i18n.Idioma.argentina && data.hasWidget("inicio.cotacoes")) {
            bloco("cotacoes") {
                weather?.commodities?.let { if (!blocosAbertos) CotacoesResumo(it, onClick = { blocosAbertos = true }) else CotacoesCard(it, onRefresh = { viewModel.refresh() }, modifier = Modifier.fillMaxWidth().clickable { blocosAbertos = false }, suaMedia = viewModel.suaMedia.value, mostrarSuaMedia = viewModel.suaMediaCarregada.value, historico = viewModel.historicoCotacoes.value, custoSaca = viewModel.custoSaca.value) }
            }
            }
            // Câmbio ocupa a largura inteira (até a margem); Destaques virou a
            // estrela amarela na linha da saudação (ver item "greeting").
            if (showCambio) {
                bloco("cambio") {
                    CambioCard(fx!!, onRefresh = { viewModel.refresh() }, modifier = Modifier.fillMaxWidth())
                }
            }
            // Pais = Argentina: dolar oficial/blue/MEP/CCL (ver Idioma.pais).
            val dolarAr = weather?.dolarAr.orEmpty()
            if (com.bragro.mobile.ui.i18n.Idioma.argentina && dolarAr.isNotEmpty() && data.hasWidget("inicio.cambio")) {
                bloco("dolar-ar") { DolarArgentinaCard(dolarAr) }
            }
            val mercadoAr = weather?.mercadoAr.orEmpty()
            if (com.bragro.mobile.ui.i18n.Idioma.argentina && mercadoAr.isNotEmpty() && data.hasWidget("inicio.cambio")) {
                bloco("mercado-ar") { MercadoArgentinaCard(mercadoAr) }
            }
            // Fazendas cadastradas -- pedido do usuário ("desabilite o kpi
            // total fazendas, deixe habilitado apenas no setor safra"): não
            // tem toggle próprio em Acessos (nunca teve, ver comentário
            // antigo removido daqui), então usamos "inicio.kpi.safra" -- só
            // fica no set de widgets liberados pra quem tem safra/colheita/
            // planejamentosafra (ver MODULE_TO_INICIO_KPI, lib/permissions.
            // ts) -- como proxy do setor Safra, sem precisar de um id novo.
            // Cotações Grãos agora ocupa a linha inteira, até o limite da
            // tela -- pedido do usuário ("expanda kpi cotações grãos até o
            // limite da tela"), separado de Destaques (que foi pro lado de
            // Fazendas cadastradas acima).
            // Pais = Argentina: o card "Mercado de granos y hacienda" (BCR/MAG)
            // substitui as cotacoes brasileiras (Grao Direto / CEPEA).
            // Cotações Pecuária (Boi Gordo/CEPEA) -- pedido do usuário
            // ("habilitar API tudo que for relacionado a pecuária, igual foi
            // feito em cotações de grãos, crie bloco separado"). Bloco
            // próprio, com o mesmo padrão visual/toggle de Cotações Grãos
            // acima, mas alimentado por weather?.livestock (CEPEA/ESALQ) em
            // vez de weather?.commodities (Grão Direto).
            if (!com.bragro.mobile.ui.i18n.Idioma.argentina && data.hasWidget("inicio.cotacoespecuaria")) {
            bloco("cotacoespecuaria") {
                weather?.livestock?.let { CotacoesPecuariaCard(it, onRefresh = { viewModel.refresh() }, modifier = Modifier.fillMaxWidth()) }
            }
            }
            val chaves = blocos.map { it.first }.filter { it !in ocultos }
            // v396b -- bloco novo (sem lugar salvo) entra na posição natural, não no fim.
            val ordenadas = ordemInicio.filter { it in chaves }.toMutableList().also { base ->
                chaves.forEachIndexed { i, k -> if (k !in base) base.add(i.coerceAtMost(base.size), k) }
            }.toList()
            fun idxLarg(k: String) = larguras[k] ?: if (k.startsWith("inicio.kpi.")) 1 else 0 // KPI começa em ½
            val fracoes = listOf(1f, 0.5f, 1f / 3f, 0.25f, 2f / 3f) // inteira, ½, ⅓, ¼, ⅔
            fun salvarMapa(chave: String, m: Map<String, Int>) = prefsOrdem.edit().putString(chave, m.entries.joinToString(";") { "${it.key}:${it.value}" }).apply()
            // v399 (mockup aprovado) -- sem a barra de setas: tudo pelo dedo (segurar e arrastar move,
            // quadradinho verde muda largura/altura, ✕ tira, ✓ conclui e segurar o ✓ restaura).
            fun gravarOrdem(nova: List<String>) {
                ordemInicio = nova
                prefsOrdem.edit().putString("ordem", nova.joinToString(",")).apply()
            }
            fun soltar(k: String) {
                val r = posicoes[k] ?: return
                val c = r.center + arrasteOffset
                val alvo = posicoes.entries.firstOrNull { it.key != k && it.key in ordenadas && it.value.contains(c) } ?: return
                val nova = ordenadas.toMutableList()
                nova.remove(k)
                val i = nova.indexOf(alvo.key)
                val depois = c.y > alvo.value.center.y + alvo.value.height / 4 || (kotlin.math.abs(c.y - alvo.value.center.y) <= alvo.value.height / 4 && c.x > alvo.value.center.x)
                nova.add(if (depois) i + 1 else i, k)
                gravarOrdem(nova)
            }
            // v400 (mockup aprovado) -- largura (fração) e altura (dp) livres, espaço acima (dp) e
            // deslocamento lateral fino (dp).
            fun fracDe(k: String) = largF[k] ?: fracoes[idxLarg(k).coerceIn(0, fracoes.lastIndex)]
            fun altDe(k: String): Float? = altDp[k] ?: when (alturas[k] ?: 0) { 1 -> 70f; 2 -> 110f; 3 -> 170f; 4 -> 260f; else -> null }
            fun espDe(k: String) = espAcima[k] ?: when (espacos[k] ?: 0) { 1 -> 8f; 2 -> 16f; 3 -> 32f; else -> 0f }
            fun ajustar(k: String, dw: Float, dh: Float) {
                val r = posicoes[k] ?: return
                if (dw != 0f) largF = largF + (k to (fracDe(k) + dw / larguraLista).coerceIn(0.15f, 1f))
                if (dh != 0f) altDp = altDp + (k to ((altDe(k) ?: (r.height / densidade)) + dh / densidade).coerceIn(36f, 640f))
            }
            fun moverOrdem(k: String, d: Int) {
                val nova = ordenadas.toMutableList()
                val i = nova.indexOf(k)
                val j = i + d
                if (i < 0 || j !in nova.indices) return
                nova[i] = nova[j]; nova[j] = k
                gravarOrdem(nova)
            }
            // Blocos lado a lado enquanto couberem na largura (soma das frações ≤ 1).
            val linhas = mutableListOf<List<String>>()
            run {
                var atual = mutableListOf<String>()
                var soma = 0f
                for (k in ordenadas) {
                    val f = fracDe(k)
                    if (atual.isNotEmpty() && soma + f > 1.001f) { linhas += atual; atual = mutableListOf(); soma = 0f }
                    atual += k; soma += f
                }
                if (atual.isNotEmpty()) linhas += atual
            }
            linhas.forEach { linha ->
                item(key = linha.joinToString("+")) {
                    val escopo = this
                    val espacoDp = linha.maxOf { espDe(it) }.dp
                    val selAqui = if (reorganizando) linha.firstOrNull { it in selecionados } else null
                    Column(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(top = espacoDp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        var somaLinha = 0f
                        linha.forEach { k ->
                            val conteudo = blocos.first { it.first == k }.second
                            val sel = k in selecionados
                            val fr = fracDe(k)
                            somaLinha += fr
                            val alturaDp = altDe(k)?.dp
                            Box(
                                Modifier
                                    .weight(fr)
                                    .offset(x = (desloc["$k.x"] ?: 0f).dp)
                                    .onGloballyPositioned { posicoes[k] = it.boundsInRoot() }
                                    .zIndex(if (arrastando == k) 1f else 0f)
                                    .graphicsLayer {
                                        if (arrastando == k) { translationX = arrasteOffset.x; translationY = arrasteOffset.y; alpha = 0.9f }
                                    }
                                    .then(if (alturaDp != null) Modifier.height(alturaDp) else Modifier),
                            ) {
                                Box(if (alturaDp != null) Modifier.fillMaxSize().clip(MaterialTheme.shapes.medium).verticalScroll(rememberScrollState()) else Modifier) { conteudo(escopo) }
                                // v488 (lote14 #14) -- borda da seleção por cima do conteúdo, inteira nos 4 lados.
                                if (sel) Box(Modifier.matchParentSize().border(2.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium))
                                if (reorganizando) {
                                    // No modo reorganizar o bloco não reage a toques: toque longo seleciona,
                                    // toque soma/tira da seleção (ou seleciona só ele quando nada está selecionado).
                                    Box(
                                        Modifier.matchParentSize()
                                            .pointerInput(k) {
                                                detectTapGestures(onTap = { selecionados = if (k in selecionados) selecionados - k else setOf(k) })
                                            }
                                            .pointerInput(k, ordenadas) {
                                                detectDragGesturesAfterLongPress(
                                                    onDragStart = { arrastando = k; arrasteOffset = androidx.compose.ui.geometry.Offset.Zero },
                                                    onDragEnd = { soltar(k); arrastando = null; arrasteOffset = androidx.compose.ui.geometry.Offset.Zero },
                                                    onDragCancel = { arrastando = null; arrasteOffset = androidx.compose.ui.geometry.Offset.Zero },
                                                ) { ch, d -> ch.consume(); arrasteOffset += d }
                                            },
                                    )
                                    // v400 -- alças em todos os lados e cantos: tamanho contínuo (1 dp).
                                    if (sel) AlcasAjuste(
                                        onDelta = { dw, dh -> ajustar(k, dw, dh) },
                                        onFim = { salvarMapaF("largF", largF); salvarMapaF("altDp", altDp) },
                                    )
                                    // v293 (mockup v388) -- ✕ laranja tira o bloco do Início (↺ restaurar traz de volta).
                                    if (sel) androidx.compose.material3.Surface(
                                        onClick = {
                                            ocultos = ocultos + k
                                            selecionados = selecionados - k
                                            prefsOrdem.edit().putString("ocultos", ocultos.joinToString(",")).apply()
                                        },
                                        shape = androidx.compose.foundation.shape.CircleShape,
                                        color = com.bragro.mobile.ui.domain.corAtencao(),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 20.dp).size(22.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Outlined.Close, contentDescription = "Tirar do Início", tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                        if (somaLinha < 0.999f) Spacer(Modifier.weight(1f - somaLinha))
                    }
                    // v400 (mockup aprovado) -- barrinha só embaixo do bloco tocado.
                    if (selAqui != null) {
                        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.Center) {
                            BarraAjuste(
                                listOf(
                                    Triple(Icons.Outlined.KeyboardArrowUp, "Subir (troca com o de cima)", { moverOrdem(selAqui, -1) }),
                                    Triple(Icons.Outlined.KeyboardArrowDown, "Descer (troca com o de baixo)", { moverOrdem(selAqui, 1) }),
                                    Triple(Icons.Outlined.ChevronLeft, "2 dp para a esquerda", { desloc = desloc + ("$selAqui.x" to (desloc["$selAqui.x"] ?: 0f) - 2f); salvarMapaF("desloc", desloc) }),
                                    Triple(Icons.Outlined.ChevronRight, "2 dp para a direita", { desloc = desloc + ("$selAqui.x" to (desloc["$selAqui.x"] ?: 0f) + 2f); salvarMapaF("desloc", desloc) }),
                                    Triple(Icons.Outlined.VerticalAlignTop, "Menos espaço acima", { espAcima = espAcima + (selAqui to (espDe(selAqui) - 2f).coerceAtLeast(0f)); salvarMapaF("espAcima", espAcima) }),
                                    Triple(Icons.Outlined.VerticalAlignBottom, "Mais espaço acima", { espAcima = espAcima + (selAqui to espDe(selAqui) + 2f); salvarMapaF("espAcima", espAcima) }),
                                ),
                            )
                        }
                    }
                    } // fecha Column da linha
                }
            }
        }
        }
}
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NotificationsDialog(items: List<NotificationItemData>, onMarkAllRead: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        // v275 (mockup v330) -- "Marcar todas como lidas" e "Fechar" viram ícones na linha do título.
        title = {
            com.bragro.mobile.ui.domain.TituloJanela("Notificações", onFechar = onDismiss) {
                if (items.isNotEmpty()) androidx.compose.material3.IconButton(onClick = { onMarkAllRead() }) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = "Marcar todas como lidas", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            }
        },
        text = {
            if (items.isEmpty()) {
                Text("Nenhuma notificação ainda.", style = MaterialTheme.typography.bodySmall)
            } else {
                Column(
                    modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items.forEach { n ->
                        Column {
                            // v51 -- sem letreiro: título inteiro, quebrando
                            // linha; o código do tipo vira uma etiqueta legível.
                            Text(
                                com.bragro.mobile.ui.domain.exibirTexto(n.titulo),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (!n.lida) FontWeight.Bold else FontWeight.Normal,
                            )
                            Text(
                                tipoNotificacaoLegivel(n.tipo),
                                style = MaterialTheme.typography.labelSmall,
                                color = com.bragro.mobile.ui.domain.corAtencao(),
                                modifier = Modifier.padding(vertical = 2.dp),
                            )
                            Text(com.bragro.mobile.ui.domain.exibirTexto(n.mensagem), style = MaterialTheme.typography.bodySmall)
                            Text(formatEventTime(n.criadaEm), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        },
        confirmButton = {},
    )
}

// Nome amigável de cada módulo pro diálogo de pendências -- mesma lista de
// domainId usada em toda a base (ver DomainVisuals.kt), só que aqui como
// rótulo pra exibição, não pra ícone/agrupamento.
private val PENDING_SYNC_DOMAIN_LABELS: Map<String, String> = mapOf(
    "financeiro" to "Financeiro",
    "safra" to "Atividades",
    "planejamentosafra" to "Planejamento de Safra",
    "colheita" to "Colheita",
    "romaneios" to "Romaneios",
    "receituarios" to "Receituários",
    "pragas" to "Pragas",
    "clima" to "Clima",
    "estoque" to "Estoque",
    "inventario" to "Inventário",
    "frota" to "Frota",
    "controleinterno" to "Controle Interno",
    "rh" to "RH",
    "pedidos" to "Pedidos",
    "contratos" to "Contratos",
    "caixainterno" to "Caixa Interno",
    "cobrancas" to "Cobranças",
    "nfse" to "NFS-e",
)

/** "kind" salvo em PendingSyncEntity ("create"/"update"/"delete") -> texto
 * legível na lista de pendências. */
private fun pendingSyncKindLabel(kind: String): String = when (kind) {
    "create" -> "Novo registro"
    "update" -> "Edição"
    "delete" -> "Exclusão"
    else -> kind
}

/** Diálogo do banner "N registro(s) aguardando conexão" -- pedido do
 * usuário ("poderia saber ao clicar na frase quais são os registros"):
 * lista cada item da fila local (PendingSyncEntity) com módulo, tipo de
 * operação, horário em que foi salvo offline e o motivo do último erro de
 * sincronização, se já tentou e falhou (ultimoErro, preenchido pelo
 * RecordRepository.trySyncOne). Sem isso, o usuário só via um número sem
 * explicação de por quê ainda está pendente. */
@Composable
private fun PendingSyncDialog(items: List<PendingSyncEntity>, onDismiss: () -> Unit, viewModel: HomeViewModel) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registros aguardando sincronizar") },
        text = {
            if (items.isEmpty()) {
                Text("Nenhum registro pendente.", style = MaterialTheme.typography.bodySmall)
            } else {
                Column(
                    modifier = Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        "Salvos no aparelho, não enviados. Motivo em cada um.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    items.forEach { item ->
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    PENDING_SYNC_DOMAIN_LABELS[item.domainId] ?: item.domainId,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("· ${pendingSyncKindLabel(item.kind)}", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(formatUpdatedAt(item.criadoEmMillis), style = MaterialTheme.typography.labelSmall)
                            if (item.ultimoErro != null) {
                                Text(
                                    "Erro: ${item.ultimoErro}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                            // Task #124 (conflito de sync) -- distinto de
                            // ultimoErro acima: este item PAROU de ser
                            // tentado automaticamente (ver
                            // RecordRepository.syncAll/hasPending), só
                            // resolve com o usuário abrindo o registro no
                            // módulo e decidindo o que fazer.
                            if (item.conflictMessage != null) {
                                Text(
                                    "Outra pessoa alterou este lançamento enquanto você estava sem internet.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                // v452 (mockups v449/v453 aprovados) -- campo a campo e a escolha.
                                ConflitoResolver(item, viewModel)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } },
    )
}

/** v452 (mockups v449/v453 aprovados) -- conflito de sincronização: mostra o
 * que está diferente (celular × servidor) e deixa escolher. */
@Composable
private fun ConflitoResolver(item: PendingSyncEntity, viewModel: HomeViewModel) {
    var difs by remember(item.id) { mutableStateOf<List<Triple<String, String, String>>?>(null) }
    var ocupado by remember(item.id) { mutableStateOf(false) }
    LaunchedEffect(item.id) { difs = viewModel.diferencasConflito(item) }
    Column(modifier = Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        val d = difs
        if (d == null) {
            Text("Conferindo diferenças…", style = MaterialTheme.typography.labelSmall)
        } else if (d.isNotEmpty()) {
            Row { Text("Campo", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text("Celular", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text("Servidor", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)) }
            d.take(8).forEach { (campo, meu, srv) ->
                Row {
                    Text(campo, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                    Text(meu.ifBlank { "—" }, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                    Text(srv.ifBlank { "—" }, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
            com.bragro.mobile.ui.theme.OutlinedButton(enabled = !ocupado, onClick = { ocupado = true; viewModel.manterMeuNoConflito(item.id) }) { Text("Manter o meu") }
            com.bragro.mobile.ui.theme.OutlinedButton(enabled = !ocupado, onClick = { ocupado = true; viewModel.usarDoServidorNoConflito(item) }) { Text("Usar o do servidor") }
        }
    }
}

@Composable
private fun BulletinBoardCard(notices: List<NoticeData>, canManage: Boolean, allowedModules: List<String>, viewModel: HomeViewModel, startExpanded: Boolean = false, onFechar: (() -> Unit)? = null) {
    var showAddDialog by remember { mutableStateOf(false) }
    // Fechado por padrão -- pedido do usuário ("os blocos mural, alertas e
    // monitor tem que aparecer fechados"), expande só ao tocar na setinha.
    var expanded by remember { mutableStateOf(startExpanded) }

    if (showAddDialog) {
        AddNoticeDialog(
            canManage = canManage,
            allowedModules = allowedModules,
            onDismiss = { showAddDialog = false },
            onSave = { titulo, mensagem, expiraEm, fixado, moduloId, tipo ->
                viewModel.addNotice(titulo, mensagem, expiraEm, fixado, moduloId, tipo) { showAddDialog = false }
            },
        )
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                // Ícone estilo KPI (badge circular colorido) no cabeçalho --
                // pedido do usuário ("coloque um ícone como nos kpis abaixo
                // nos blocos mural de avisos central de alertas").
                IconeJanela(Icons.Outlined.Campaign) // v436 (mockup aprovado)
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    CollapsibleHeader("Mural de Avisos (${notices.size})", expanded, naJanela = onFechar != null) { expanded = !expanded }
                }
                // Botão de adicionar aviso/lembrete -- o app antes não tinha
                // NENHUM jeito de publicar (só o site tinha), pedido
                // explícito do usuário. Antes só OWNER/ADMIN via este botão;
                // pedido do usuário ("o usuario podera criar lembretes...
                // tambem publicar no mural de avisos para os usuarios dentro
                // do setor"): agora qualquer usuário abre o diálogo, só muda
                // o que aparece dentro dele (ver AddNoticeDialog). Tamanho
                // fixo em 28.dp (mesmo do botão excluir aviso) -- pedido do
                // usuário ("altura do bloco mural igual ao bloco central de
                // alertas"): sem isso, o IconButton padrão (48.dp de área de
                // toque) deixava o cabeçalho do Mural mais alto que o de
                // Alertas (que não tem esse botão extra).
                IconButton(onClick = { showAddDialog = true }, modifier = Modifier.size(32.dp)) {
                    com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.AddCircleOutline, contentDescription = "Adicionar aviso ou lembrete", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
                }
                // v438 (mockup aprovado) -- ✕ no canto superior direito, ao lado do título.
                if (onFechar != null) { Spacer(Modifier.width(10.dp)); FecharJanelaCompacto(onFechar) } // v439
            }
            if (!expanded) Text(if (notices.isEmpty()) "Nenhum aviso." else "${notices.size} ${if (notices.size == 1) "aviso" else "avisos"} · último: ${notices.first().titulo}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            if (expanded) {
                if (notices.isEmpty()) {
                    Text("Nenhum aviso publicado.", style = MaterialTheme.typography.bodySmall)
                } else {
                    // Pedido do usuario ("havera o mural geral de divulgacao e o
                    // individual para anotacoes do setor, todos no mesmo bloco")
                    // -- mesma divisao "Geral"/"Do meu setor" do site
                    // (bulletin-board-client.tsx), usando o campo "geral" que a
                    // API mobile ja calcula (true = moduloId nulo). "Lembretes"
                    // (tipo="lembrete") vira uma 3a secao a parte -- pedido
                    // seguinte do usuario ("o mural vai servir para cada setor
                    // como tambem lembretes"), independente de geral/setor.
                    val avisos = notices.filter { it.tipo != "lembrete" }
                    val lembretes = notices.filter { it.tipo == "lembrete" }
                    val geral = avisos.filter { it.geral }
                    val doSetor = avisos.filter { !it.geral }
                    val tones = noticeTones()
                    if (lembretes.isNotEmpty()) {
                        Text("Lembretes (só você vê)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        lembretes.forEachIndexed { i, n -> NoticeRowItem(n, tones[i % tones.size]) { viewModel.deleteNotice(n.id) } }
                    }
                    if (geral.isNotEmpty()) {
                        if (lembretes.isNotEmpty()) Spacer(Modifier.height(4.dp))
                        Text("Geral", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        geral.forEachIndexed { i, n -> NoticeRowItem(n, tones[i % tones.size]) { viewModel.deleteNotice(n.id) } }
                    }
                    if (doSetor.isNotEmpty()) {
                        if (lembretes.isNotEmpty() || geral.isNotEmpty()) Spacer(Modifier.height(4.dp))
                        Text("Do meu setor", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        doSetor.forEachIndexed { i, n -> NoticeRowItem(n, tones[i % tones.size]) { viewModel.deleteNotice(n.id) } }
                    }
                }
            }
        }
    }
}

// 1 linha de aviso -- extraida do corpo do card pra ser reaproveitada nas
// duas secoes (Geral / Do meu setor) sem duplicar o Row/Column, mesmo
// criterio do NoticeRow do site (bulletin-board-client.tsx).
@Composable
private fun NoticeRowItem(n: NoticeData, tone: Color, onDelete: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (n.tipo == "lembrete") {
                    Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(end = 4.dp).size(16.dp))
                }
                if (n.fixado) {
                    Icon(Icons.Outlined.PushPin, contentDescription = null, tint = BrYellow, modifier = Modifier.padding(end = 4.dp))
                }
                Text(com.bragro.mobile.ui.domain.exibirTexto(n.titulo), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = tone)
            }
            Text(com.bragro.mobile.ui.domain.exibirTexto(n.mensagem), style = MaterialTheme.typography.bodySmall)
        }
        // Antes era canManage (só OWNER/ADMIN); agora vem pronto do servidor
        // (n.podeExcluir = dono do registro OU quem administra) -- pedido do
        // usuario: cada um so apaga o que publicou.
        if (n.podeExcluir) {
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.Close, contentDescription = "Excluir aviso", modifier = Modifier.size(16.dp))
            }
        }
    }
}

// Catalogo pra popular o dropdown "Setor" do dialogo de novo aviso -- mesmos
// ids/rotulos de MODULES em lib/modules.ts (site), filtrados igual
// getVisibleWorkModules(["*"]) (exclui section "sistema", navHidden e
// parentId): os ids PRECISAM bater com o site pra hasModuleAccess()
// funcionar igual dos dois lados (ver bulletin-board.tsx/route.ts). Sem
// "Geral" aqui -- essa opção é a entrada fixa no topo do menu (moduloId
// null), adicionada separadamente em AddNoticeDialog.
private val NOTICE_SETOR_OPTIONS = listOf(
    "dre" to "DRE / Custo por ha e sc",
    "livrocaixa" to "Livro Caixa Produtor Rural",
    "analises" to "Análises cruzadas",
    "pedidos" to "Pedidos",
    "cotacoesfornecedores" to "Cotações de preços",
    "orcamentos" to "Orçamentos",
    "contratos" to "Contratos",
    "caixainterno" to "Caixa Interno",
    "nfe" to "NF-e",
    "pagamentos" to "Cobranças e NFS-e",
    "safra" to "Atividades",
    "operacoes" to "Operações",
    "planejamentosafra" to "Planejamento de Safra",
    "colheita" to "Colheita",
    "romaneios" to "Romaneios",
    "pragas" to "Pragas",
    "receituarios" to "Receituários",
    "clima" to "Clima",
    "fieldview" to "Talhões e Mapas",
    "drone" to "Drone",
    "estoque" to "Estoque",
    "controledeinsumos" to "Controle de Insumos",
    "frota" to "Frota",
    "controleinterno" to "Controle Interno",
    "inventario" to "Inventário (Ativos)",
    "rh" to "RH",
)

// "" ou "*" em allowedModules libera tudo (OWNER/ADMIN); qualquer outro
// papel so ve os proprios modulos -- mesmo criterio de hasModuleAccess() no
// site (lib/permissions.ts), replicado aqui pq o app nao tem esse helper
// compartilhado ainda.
private fun hasModuleAccessLocal(allowed: List<String>, moduleId: String): Boolean =
    allowed.contains("*") || allowed.contains(moduleId)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddNoticeDialog(
    canManage: Boolean,
    allowedModules: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, String, String?, Boolean, String?, String?) -> Unit,
) {
    var titulo by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf("") }
    var expiraEm by remember { mutableStateOf("") }
    var fixado by remember { mutableStateOf(false) }
    // Dropdown unico "Tipo e alcance" -- pedido do usuario ("o usuario
    // podera criar lembretes no mural como postiches... tambem publicar no
    // mural de avisos para os usuarios dentro do setor... crie campo com
    // lista suspensa para escolher se e lembrete, aviso, local, geral"):
    // "lembrete" (individual/privado, qualquer usuario), "setor:<id>" (aviso
    // do proprio setor, qualquer usuario QUE TENHA ACESSO aquele modulo) ou
    // "geral" (aviso pra empresa toda, exclusivo de quem administra).
    // Mesma ideia do <select> unico do site (bulletin-board-client.tsx).
    val setorOptions = remember(allowedModules) { NOTICE_SETOR_OPTIONS.filter { (id, _) -> hasModuleAccessLocal(allowedModules, id) } }
    var escopo by remember { mutableStateOf(if (canManage) "geral" else "lembrete") }
    val tipo = if (escopo == "lembrete") "lembrete" else "aviso"
    val moduloId = if (escopo.startsWith("setor:")) escopo.removePrefix("setor:") else null
    val escopoLabel = when {
        escopo == "lembrete" -> "Lembrete (só eu vejo)"
        escopo == "geral" -> "Aviso geral (toda a empresa)"
        else -> "Aviso — " + (setorOptions.firstOrNull { "setor:${it.first}" == escopo }?.second ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            // v281 (mockup v343) -- ícone novo no título; Salvar/Cancelar viram ✓ e ✕ na linha do título.
            com.bragro.mobile.ui.domain.TituloJanela(if (tipo == "lembrete") "Novo · Lembrete" else "Novo · Aviso", onFechar = onDismiss) {
                com.bragro.mobile.ui.domain.SalvarIcone(
                    enabled = titulo.isNotBlank() && mensagem.isNotBlank(),
                    onClick = { onSave(titulo.trim(), mensagem.trim(), expiraEm.trim().ifBlank { null }, fixado, moduloId, tipo) },
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Título") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
                OutlinedTextField(value = mensagem, onValueChange = { mensagem = it }, label = { Text("Mensagem") }, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
                run {
                    val escopoOptions = remember(setorOptions, canManage) {
                        listOf("lembrete" to "Lembrete (só eu vejo)") +
                            (if (canManage) listOf("geral" to "Aviso geral (toda a empresa)") else emptyList()) +
                            setorOptions.map { (id, label) -> "setor:$id" to "Aviso — $label" }
                    }
                    SearchableDropdownField(
                        value = escopoLabel,
                        label = "Tipo e alcance",
                        options = escopoOptions,
                        onSelect = { escopo = it },
                        modifier = Modifier.fillMaxWidth(),
                        emptyOptionLabel = null,
                    )
                }
                OutlinedTextField(
                    value = expiraEm,
                    onValueChange = { expiraEm = it },
                    label = { Text("Expira em (AAAA-MM-DD, opcional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    com.bragro.mobile.ui.domain.VistoCheck(checked = fixado, onCheckedChange = { fixado = it })
                    Text("Fixar no topo")
                }
            }
        },
        confirmButton = {},
    )
}

// Atalhos em pílula (Destaques / Alertas / Monitor / Avisos) numa linha só,
// abaixo do slogan. Sem itens = verde; com itens = amarelo + contagem.
// Cada pílula abre o conteúdo num diálogo (reaproveita os cards antigos).
@Composable
private fun HomeShortcutsRow(
    data: HomeData,
    showDestaques: Boolean,
    destaquesAberto: Boolean,
    onDestaquesChange: (Boolean) -> Unit,
    canManage: Boolean,
    viewModel: HomeViewModel,
    onOpenDomain: (String) -> Unit,
) {
    val showAlertas = data.hasWidget("inicio.alertas")
    val showMonitor = data.hasWidget("inicio.monitor")
    val showMural = data.hasWidget("inicio.mural")
    // v450 (mockup aprovado, 1B) -- ⚡ Rápido: lançamento com só o essencial.
    val modsRapido = remember(data.allowedModules) {
        val m = data.allowedModules
        com.bragro.mobile.ui.domain.TAREFAS_RAPIDAS.map { it.dominio }
            .filter { d -> "*" in m || d in m || m.any { it.startsWith("$d.") } }.toSet()
    }
    val showRapido = com.bragro.mobile.ui.domain.TAREFAS_RAPIDAS.any { it.dominio in modsRapido }
    if (!showDestaques && !showAlertas && !showMonitor && !showMural && !showRapido) return
    var open by remember { mutableStateOf<String?>(null) }

    // v20 (opção A) -- faixa de ícones em partes iguais, igual ao bloco
    // Ações: ícone + rótulo, contador laranja sem fundo.
    Box(
        // v273 (mockup v328) -- sem a borda externa.
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    ) {
        // v64 -- uma moldura só (a do Box) e divisórias curtas no meio.
        com.bragro.mobile.ui.domain.EqualWidthBlockRow(modifier = Modifier.fillMaxWidth(), divisoriasCurtas = true) {
            if (showDestaques) com.bragro.mobile.ui.domain.LabeledIconButton(realce = true, icon = Icons.Outlined.StarOutline, label = "Destaques", onClick = { onDestaquesChange(true) })
            if (showAlertas) com.bragro.mobile.ui.domain.LabeledIconButton(realce = true, icon = Icons.Outlined.WarningAmber, label = "Alertas", badgeCount = data.alerts.size, onClick = { open = "alertas" })
            if (showMonitor) com.bragro.mobile.ui.domain.LabeledIconButton(realce = true, icon = IconesVazados.OfflineBolt, label = "Monitor", badgeCount = data.recentActivity.size, onClick = { open = "monitor" })
            if (showMural) com.bragro.mobile.ui.domain.LabeledIconButton(realce = true, icon = Icons.Outlined.Campaign, label = "Avisos", badgeCount = data.notices.size, onClick = { open = "mural" })
            if (showRapido) com.bragro.mobile.ui.domain.LabeledIconButton(realce = true, icon = Icons.Outlined.ElectricBolt, label = "Rápido", onClick = { open = "rapido" })
        }
    }

    if (open == "rapido") {
        com.bragro.mobile.ui.domain.LancamentoRapidoDialog(
            modulosPermitidos = modsRapido,
            onDismiss = { open = null },
            onSaved = { viewModel.refresh() },
        )
        return
    }

    val which = if (destaquesAberto) "destaques" else open
    if (which != null) {
        // v17 -- Monitor abre na largura toda (margem a margem) para caber
        // tudo sem cortar; os demais seguem com a largura padrão.
        val largo = which == "monitor"
        AlertDialog(
            modifier = if (largo) Modifier.fillMaxWidth().padding(horizontal = 12.dp) else Modifier,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = !largo),
            onDismissRequest = { if (destaquesAberto) onDestaquesChange(false) else open = null },
            confirmButton = {
                TextButton(onClick = { if (destaquesAberto) onDestaquesChange(false) else open = null }) { Text("Fechar") }
            },
            text = {
                Column(modifier = Modifier.heightIn(max = if (largo) 620.dp else 480.dp).verticalScroll(rememberScrollState())) {
                    when (which) {
                        "destaques" -> DestaquesCard(data, viewModel.lastUpdatedAt.value, modifier = Modifier.fillMaxWidth())
                        "alertas" -> AlertsCard(data.alerts, { id -> open = null; onOpenDomain(id) }, startExpanded = true)
                        "monitor" -> ActivityMonitorCard(data.recentActivity, { id -> open = null; onOpenDomain(id) }, startExpanded = true)
                        "mural" -> BulletinBoardCard(data.notices, canManage, data.allowedModules, viewModel, startExpanded = true)
                    }
                }
            },
        )
    }
}

/** v402 (mockup aprovado) -- folhinha de calendário: dia da semana em cima, número embaixo.
 * Muda sozinha à meia-noite (confere a cada minuto). */
@Composable
private fun FolhaData(cor: Color) {
    var hoje by remember { mutableStateOf(java.time.LocalDate.now(java.time.ZoneId.of("America/Sao_Paulo"))) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(60_000)
            hoje = java.time.LocalDate.now(java.time.ZoneId.of("America/Sao_Paulo"))
        }
    }
    val dia = hoje.format(java.time.format.DateTimeFormatter.ofPattern("EEE", java.util.Locale("pt", "BR"))).replace(".", "").take(3).uppercase()
    val fundo = MaterialTheme.colorScheme.background
    Column(
        Modifier.size(width = 22.dp, height = 24.dp).border(2.dp, cor, RoundedCornerShape(4.dp)).clip(RoundedCornerShape(4.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().height(8.dp).background(cor), contentAlignment = Alignment.Center) {
            Text(dia, color = fundo, fontSize = 6.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 6.sp, maxLines = 1)
        }
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            Text(hoje.dayOfMonth.toString(), color = cor, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 11.sp, maxLines = 1)
        }
    }
}

/** v400 (mockup aprovado) -- barrinha de ajuste fino; segurar o botão repete a ação. */
@Composable
private fun BarraAjuste(itens: List<Triple<androidx.compose.ui.graphics.vector.ImageVector, String, () -> Unit>>) {
    val escopo = rememberCoroutineScope()
    Row(
        Modifier
            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(10.dp))
            .border(1.dp, androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(10.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        itens.forEach { (icone, nome, acao) ->
            val atual by rememberUpdatedState(acao)
            val tirar = nome == "Tirar"
            Box(
                Modifier.size(32.dp)
                    .border(1.dp, androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(8.dp))
                    .pointerInput(nome) {
                        detectTapGestures(onPress = {
                            val job = escopo.launch {
                                atual()
                                if (!tirar) {
                                    kotlinx.coroutines.delay(400)
                                    while (true) { atual(); kotlinx.coroutines.delay(70) }
                                }
                            }
                            tryAwaitRelease()
                            job.cancel()
                        })
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(icone, contentDescription = nome, tint = if (tirar) com.bragro.mobile.ui.domain.corAtencao() else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/** v400 -- 8 alças (cantos e meio dos lados): puxar muda largura/altura por aquele lado. */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.AlcasAjuste(onDelta: (Float, Float) -> Unit, onFim: () -> Unit) {
    val cor = MaterialTheme.colorScheme.primary
    val fundo = MaterialTheme.colorScheme.background
    val delta by rememberUpdatedState(onDelta)
    val fim by rememberUpdatedState(onFim)
    for (ax in -1..1) for (ay in -1..1) {
        if (ax == 0 || ay == 0) continue // v488 -- só os 4 cantos
        val al = when {
            ax < 0 && ay < 0 -> Alignment.TopStart
            ax == 0 && ay < 0 -> Alignment.TopCenter
            ax > 0 && ay < 0 -> Alignment.TopEnd
            ax < 0 && ay == 0 -> Alignment.CenterStart
            ax > 0 && ay == 0 -> Alignment.CenterEnd
            ax < 0 -> Alignment.BottomStart
            ax == 0 -> Alignment.BottomCenter
            else -> Alignment.BottomEnd
        }
        // v488 (lote14 #14) -- alvo de toque de 32dp (antes 14dp: o dedo errava e a tela rolava).
        Box(
            Modifier.align(al).size(32.dp)
                .pointerInput(ax, ay) {
                    detectDragGestures(onDragEnd = { fim() }, onDragCancel = { fim() }) { ch, d -> ch.consume(); delta(ax * d.x, ay * d.y) }
                },
            contentAlignment = al,
        ) {
            Box(
                Modifier.size(12.dp)
                    .background(fundo, RoundedCornerShape(2.dp))
                    .border(2.dp, cor, RoundedCornerShape(2.dp)),
            )
        }
    }
}

/** v399 -- ícone do cabeçalho com o número (bolinha verde), igual ao sino. */
@Composable
private fun IconeComContagem(icon: androidx.compose.ui.graphics.vector.ImageVector, nome: String, n: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        BadgedBox(badge = { if (n > 0) Badge(modifier = Modifier.offset(x = 10.dp, y = (-8).dp) /* v469 -- afastado do ícone */, containerColor = Color.Transparent, contentColor = MaterialTheme.colorScheme.primary) { Text(n.toString(), fontSize = 11.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold) } /* v468 -- só o número */ }) {
            com.bragro.mobile.ui.domain.IconeNegrito(icon, contentDescription = nome, tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp)
        }
    }
}

/** v399 -- janela de Alertas / Avisos / Monitor (antes abria pela faixa de atalhos). */
@Composable
private fun HomeAtalhoDialog(data: HomeData, which: String, onDismiss: () -> Unit, canManage: Boolean, viewModel: HomeViewModel, onOpenDomain: (String) -> Unit) {
    val largo = which == "monitor"
    AlertDialog(
        modifier = if (largo) Modifier.fillMaxWidth().padding(horizontal = 12.dp) else Modifier,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = !largo),
        onDismissRequest = onDismiss,
        confirmButton = {}, // v438 (mockup aprovado) -- sem "Fechar" embaixo: ✕ ao lado do título
        text = {
            Column(modifier = Modifier.heightIn(max = if (largo) 620.dp else 480.dp).verticalScroll(rememberScrollState())) {
                when (which) {
                    "alertas" -> AlertsCard(data.alerts, onOpenDomain, startExpanded = true, onFechar = onDismiss)
                    "monitor" -> ActivityMonitorCard(data.recentActivity, onOpenDomain, startExpanded = true, onFechar = onDismiss)
                    "mural" -> BulletinBoardCard(data.notices, canManage, data.allowedModules, viewModel, startExpanded = true, onFechar = onDismiss)
                }
            }
        },
    )
}

@Composable
private fun HomeShortcutPill(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, count: Int, modifier: Modifier, onClick: () -> Unit) {
    val alert = count > 0 && label != "Destaques"
    val container = if (alert) BrYellow.copy(alpha = 0.30f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    val content = if (alert) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .border(BorderStroke(1.dp, com.bragro.mobile.ui.theme.cardBorderColor()), RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = if (alert) BrOrange else content, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(3.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (alert) FontWeight.Bold else FontWeight.Medium,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Clip,
        )
        if (alert) {
            Spacer(Modifier.width(4.dp))
            // Bolinha com cores invertidas: fundo escuro, número âmbar.
            Box(
                modifier = Modifier.size(18.dp).clip(CircleShape).background(Color(0xFF412402)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "$count",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.Bold,
                    color = BrYellow,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                )
            }
        }
    }
}

@Composable
private fun CollapsibleHeader(title: String, expanded: Boolean, naJanela: Boolean = false, onToggle: () -> Unit) {
    // v439 (mockup aprovado) -- na janela: sem setinha (já abre aberta) e título numa linha só.
    Row(
        modifier = Modifier.fillMaxWidth().then(if (naJanela) Modifier else Modifier.clickable { onToggle() }),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = if (naJanela) 1 else Int.MAX_VALUE, overflow = TextOverflow.Ellipsis)
        if (!naJanela) com.bragro.mobile.ui.domain.CantoL(expanded)
    }
}

/** v439 (mockup aprovado) -- ✕ compacto (32 dp, igual ao ＋ do Mural) na linha do título da janela. */
@Composable
private fun FecharJanelaCompacto(onFechar: () -> Unit) {
    IconButton(onClick = onFechar, modifier = Modifier.size(32.dp)) {
        com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Close, contentDescription = "Fechar", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
    }
}

// Badge circular colorido -- pedido do usuário ("tire todas as bordas de
// todo app"), que reverte a fase anterior (só contorno, sem preenchimento).
// Volta a ter fundo translúcido na própria cor do ícone (mesmo tom de antes
// da fase de "só borda") pra não ficar sem NENHUM contorno visível --
// mesmo critério aplicado em AppCard.kt (Cards) e nas pills de seletor
// (FarmSelectorButton.kt/GlobalFieldSelectorButton.kt).
@Composable
private fun SectionBadgeIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, size: androidx.compose.ui.unit.Dp = 28.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(size * 0.55f))
    }
}

/** v436 (mockup aprovado) -- ícone do título das janelas Alertas/Avisos/Monitor: o mesmo do
 * cabeçalho, sem círculo de fundo, 24 dp, em negrito e na cor do texto. */
@Composable
private fun IconeJanela(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.domain.LocalIconeNegrito provides true) {
        com.bragro.mobile.ui.domain.IconeNegrito(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
    }
}

@Composable
private fun AlertsCard(alerts: List<AlertData>, onOpenDomain: (String) -> Unit, startExpanded: Boolean = false, onFechar: (() -> Unit)? = null) {
    // Fechado por padrão -- pedido do usuário ("os blocos mural, alertas e
    // monitor tem que aparecer fechados").
    var expanded by remember { mutableStateOf(startExpanded) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconeJanela(Icons.Outlined.WarningAmber) // v436 (mockup aprovado)
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    CollapsibleHeader("Central de Alertas (${alerts.size})", expanded, naJanela = onFechar != null) { expanded = !expanded }
                }
                if (onFechar != null) { Spacer(Modifier.width(10.dp)); FecharJanelaCompacto(onFechar) } // v439
            }
            // v473 (mockup aprovado, igual à plataforma v493/v494) -- recolhido mostra só o resumo.
            if (!expanded) Text(if (alerts.isEmpty()) "Tudo em dia." else alerts.groupBy { it.tipo }.entries.joinToString(" · ") { (t, l) -> "${t.replaceFirstChar { c -> c.uppercase() }} ${l.size}" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            if (expanded) {
                if (alerts.isEmpty()) {
                    Text("Nenhum alerta no momento. Tudo em dia.", style = MaterialTheme.typography.bodySmall)
                } else {
                    alerts.forEach { a ->
                        val domainId = a.href.removePrefix("/m/")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .then(if (domainId.isNotBlank()) Modifier.clickable { onOpenDomain(alvoComRegistro(domainId, idDoAlerta(a.id))) } else Modifier),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = if (a.severidade == "alta") MaterialTheme.colorScheme.error else BrYellow,
                                modifier = Modifier.padding(top = 2.dp, end = 8.dp),
                            )
                            // fillMaxWidth() -> weight(1f) -- pedido do usuário
                            // ("limite a tela, não deixe nenhum caractere
                            // passar do limite da tela"): fillMaxWidth() aqui
                            // (2º filho do Row, depois do Icon de largura
                            // fixa) tentava ocupar a largura TOTAL do Row
                            // além do espaço já usado pelo ícone, estourando
                            // a borda direita da tela quando título/descrição
                            // era longo. weight(1f) faz a Column dividir só o
                            // espaço que sobra depois do ícone.
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    com.bragro.mobile.ui.domain.exibirTexto(a.titulo),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    com.bragro.mobile.ui.domain.exibirTexto(a.descricao),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Réplica da RealtimeMonitor do site (realtime-monitor.tsx): lá cada evento
// é UMA linha só ("tabela — tipo" à esquerda, hora à direita, sem quebrar).
// Aqui juntamos "detail" (operação/item) e "type" (criado/atualizado) na
// MESMA linha em vez de empilhar em 2 -- pedido do usuário ("aplique a
// mesma lógica no monitor do app mobile e coloque toda descrição de um item
// em uma linha só").
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ActivityMonitorCard(events: List<ActivityEventData>, onOpenDomain: (String) -> Unit, startExpanded: Boolean = false, onFechar: (() -> Unit)? = null) {
    // Fechado por padrão -- pedido do usuário ("os blocos mural, alertas e
    // monitor tem que aparecer fechados").
    var expanded by remember { mutableStateOf(startExpanded) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconeJanela(IconesVazados.OfflineBolt) // v436 (mockup aprovado)
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    // Contagem no título -- mesmo padrão da Central de
                    // Alertas ("(N)"), pedido do usuário ("coloque a
                    // quantidade do item").
                    CollapsibleHeader("Monitor em tempo real (${events.size})", expanded, naJanela = onFechar != null) { expanded = !expanded }
                }
                if (onFechar != null) { Spacer(Modifier.width(10.dp)); FecharJanelaCompacto(onFechar) } // v439
            }
            if (!expanded) Text(if (events.isEmpty()) "Sem atividade ainda." else "${events.size} ${if (events.size == 1) "lançamento" else "lançamentos"} · último: ${events.first().tableLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            if (expanded) {
                if (events.isEmpty()) {
                    Text("Aguardando atividade da equipe...", style = MaterialTheme.typography.bodySmall)
                } else {
                    events.forEach { e ->
                        Row(
                            // Clicavel -- leva pro modulo de origem do
                            // evento (e.table ja e o mesmo id de rota
                            // usado em onOpenDomain, ver ACTIVITY_TABLE_
                            // LABEL/home/route.ts no backend), mesmo
                            // padrao ja usado na Central de Alertas
                            // (AlertsCard acima) -- pedido do usuario
                            // ("quando trocar em alguma movimentação ser
                            // direcionado para a tela correspondente").
                            modifier = Modifier.fillMaxWidth().clickable { onOpenDomain(alvoComRegistro(e.table, e.id.removePrefix("${e.table}-").takeIf { it != e.id })) }.padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            // Reordenado -- pedido do usuário: "tipo, item e
                            // quantidade, status". "Tipo" aqui é o campo
                            // `operacao` (tipo de registro/operação, ex.:
                            // "VENDA"/"COMPRA") -- é o que faz sentido
                            // semântico de "tipo" no contexto do monitor, e
                            // não o `type` (criado/atualizado), que é uma
                            // flag interna de origem do evento (INSERT/
                            // UPDATE). `tableLabel` (setor) continua como
                            // prefixo, dando o contexto de qual módulo é.
                            // `type` foi empurrado pra depois do status em
                            // vez de removido, pra não perder a informação
                            // de criado/atualizado (fica com menos destaque,
                            // no fim da linha) -- MESMO critério aplicado em
                            // paralelo no site (ver realtime-monitor.tsx),
                            // pra manter a ordem consistente nas duas
                            // plataformas. Cada pedaço só entra se a tabela
                            // daquele evento realmente tiver o campo.
                            // v16 -- nome à esquerda (fazenda embaixo),
                            // Quantidade no meio, Qualidade à direita e a
                            // hora embaixo da qualidade.
                            Column(modifier = Modifier.weight(1.5f).padding(end = 6.dp)) {
                                Text(
                                    com.bragro.mobile.ui.domain.exibirTexto(buildString {
                                        append(e.tableLabel)
                                        if (!e.operacao.isNullOrBlank()) append(" · ${e.operacao}")
                                        if (!e.item.isNullOrBlank()) append(" · ${e.item}")
                                    }),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                )
                                val sub = com.bragro.mobile.ui.domain.exibirTexto(listOfNotNull(e.local, e.status, e.type).filter { it.isNotBlank() }.joinToString(" · "))
                                if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                e.qtde ?: "—",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.weight(0.9f),
                            )
                            Column(modifier = Modifier.weight(1.1f), horizontalAlignment = Alignment.End) {
                                val q = e.qualidade
                                if (q == null) {
                                    Text("—", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                } else {
                                    val cor = when (q.tom) {
                                        "ok" -> MaterialTheme.colorScheme.primary
                                        "aviso" -> androidx.compose.ui.graphics.Color(0xFFC2611F)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                    Text(q.texto, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = cor, textAlign = androidx.compose.ui.text.style.TextAlign.End)
                                }
                                Text(formatEventTime(e.at), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Distingue "quantidade" (contagem simples: itens, operações,
// colaboradores) de "valor" (quantia em R$) -- pedido do usuário ("nos kpis
// coloque os valores a direita, as quantidades no meio e os textos nomes a
// esquerda"), mesmo padrão de alinhamento adotado em todo o app (ver
// DomainListScreen.kt).
private enum class KpiKind { QUANTIDADE, VALOR }
private data class Kpi(
    val label: String,
    val value: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color,
    val kind: KpiKind,
    // Legenda menor, numa 2ª linha, abaixo do nome -- pedido do usuário
    // ("ainda não há a descrição dentro do kpi"): antes só existia o
    // "label" (nome do KPI), sem nenhum texto explicativo separado.
    val description: String? = null,
)

// Sempre 2 KPIs por linha, nunca 3 -- pedido do usuário ("kpis pequenos
// dividem a mesma linha em 2, nunca em 3... nos kpis com poucas informações
// coloque dois na mesma linha, qualquer coisa coloque como letreiro").
// Versão anterior forçava um KPI sozinho numa linha cheia sempre que o
// RÓTULO passava de 18 caracteres (LONG_LABEL_THRESHOLD) -- isso fazia os 3
// KPIs de Frota ("Veículos em manutenção", "Custo da frota (mês)",
// "Veículos cadastrados", todos >18 chars) ficarem cada um sozinho numa
// linha inteira mesmo tendo VALORES curtos ("3", "R$ 0,00", "3"), o oposto
// do que o usuário queria. Essa proteção por comprimento do rótulo ficou
// redundante desde que o rótulo (e o valor) do KpiCard passaram a usar
// `basicMarquee()` (Task #351/#361): um rótulo comprido demais pra coluna
// de meia largura já rola sozinho como letreiro, nunca corta nem estoura a
// altura do card -- não há mais motivo pra reservar a linha inteira por
// causa do tamanho do texto. `chunked(2)` deixa o último KPI ímpar sozinho
// (weight(1f) único filho da Row ocupa a largura toda), que é o único caso
// em que "3 por linha" nunca acontece nem sobra vão vazio.
private fun groupKpisAdaptively(kpis: List<Kpi>): List<List<Kpi>> = kpis.chunked(2)

// Redesenho pedido pelo usuário ("melhore o visual dos kpis, não precisa
// ser padronizado a largura apenas altura, deixe mais homogêneo... deixe o
// visual mais limpo... esquerda texto, centro quantidades e direita
// valores... deixe espaço entre as linhas"): antes a altura só era igualada
// DENTRO da mesma fileira (IntrinsicSize.Min por Row), então a 1ª fileira
// podia ficar com altura diferente da 2ª -- agora `minLines = 2` no rótulo
// reserva o mesmo espaço em TODOS os cards, de qualquer fileira. O rótulo
// (texto) fica ancorado à esquerda, a coluna do meio mostra a quantidade (se
// aplicável) e a da direita mostra o valor em R$ (se aplicável) -- cada KPI
// só preenche a coluna que faz sentido pra ele, mas as 3 zonas ficam sempre
// na mesma posição em todo card.
@Composable
private fun KpiGrid(data: HomeData) {
    // Réplica do dashboard web (dashboard/page.tsx, array `stats`) -- pedido
    // do usuário ("replique o que ainda falta da plataforma no native...
    // compare plataforma com app"): o site já tinha evoluído de 4 pra 16
    // KPIs individuais (2º/3º/4º KPI por setor, Task #499-#502), cada um com
    // seu próprio id "inicio.kpi.*" -- este grid só mostrava os 4 originais,
    // sempre juntos, atrás de um único id "inicio.kpis" (ver hasWidget no
    // item() que chama este composable). Agora cada KPI checa o PRÓPRIO id
    // (`hasWidget`), igual ao `visibleStats` do site -- Frota, que nem
    // aparecia aqui, ganha os 4 dela também.
    val kpis = kpisVisiveis(data).map { it.second }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Agrupamento adaptativo (1 ou 2 por linha) -- pedido do usuário
        // ("no app tem que existir um ou dois kpis por linha... quando tiver
        // muita informação um kpi por linha, pouca informação dois kpis por
        // linha"): antes SEMPRE agrupava de 2 em 2 (`chunked(2)`), então um
        // rótulo comprido (ex.: "Colaboradores ativos", "Veículos em
        // manutenção", "Registros de safra (mês)") saía cortado na metade
        // da largura do card. `groupKpisAdaptively` reserva a linha INTEIRA
        // só pro KPI de rótulo longo, e continua parear os de rótulo curto
        // 2 a 2 -- ver função abaixo.
        groupKpisAdaptively(kpis).forEach { row ->
            // IntrinsicSize.Min + fillMaxHeight -- pedido do usuário
            // ("alinhe qualquer bloco... que não tiver a mesma altura ao
            // bloco do lado"): sem isso, se um KPI tivesse descrição maior
            // que o vizinho na mesma fileira, os 2 cards ficavam com
            // alturas diferentes.
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { kpi -> KpiMini(kpi, modifier = Modifier.weight(1f).fillMaxHeight()) }
                // Linha com 1 KPI só (rótulo longo, ou último da lista sem
                // par): o card sozinho (já com weight(1f), único filho da
                // Row) ocupa a largura inteira, sem vão vazio do lado
                // (pedido anterior do usuário: "distribua os kpis
                // colapsados").
            }
        }
        // "Fazendas cadastradas" saiu daqui -- pedido do usuário ("desabilite
        // o kpi total fazendas, deixe habilitado apenas no setor safra"):
        // agora mora no item "fazendas" (ver HomeScreen abaixo), linha cheia
        // própria, só renderizada quando "inicio.kpi.safra" está liberado
        // (proxy do setor Safra), em vez de sempre dentro deste grid.
    }
}

/** v396b -- KPIs liberados, cada um com o seu id (vira um bloco próprio no Início). */
@Composable
private fun kpisVisiveis(data: HomeData): List<Pair<String, Kpi>> {
    val allKpis = listOf(
        // Cores dos ícones Safra/Financeiro invertidas -- pedido do usuário
        // ("inverta as cores dos ícones dos kpis safra e financeiro").
        "inicio.kpi.financeiro" to Kpi(
            "Em aberto (financeiro)", // v292 (mockup v385) -- igual à plataforma, valor curto
            valorCurtoBrl(data.saldoFinanceiroAberto),
            Icons.Outlined.AccountBalanceWallet,
            // BrBlue (fixo) -> colorScheme.tertiary (adapta por tema) --
            // pedido do usuário ("coloque as cores das fontes preto/branco
            // modo claro/escuro"): BrBlue cru tinha baixo contraste no modo
            // Escuro (ver Theme.kt/BrBlueTertiaryDark).
            MaterialTheme.colorScheme.tertiary,
            KpiKind.VALOR,
            description = "Saldo em aberto (a receber − a pagar)",
        ),
        "inicio.kpi.financeiro.vencendo" to Kpi(
            "Contas vencendo",
            data.financeiroVencendoCount.toString(),
            Icons.Outlined.Schedule,
            MaterialTheme.colorScheme.tertiary,
            KpiKind.QUANTIDADE,
            description = "Vencimento nos próximos 7 dias",
        ),
        "inicio.kpi.financeiro.lancamentos" to Kpi(
            "Registros (mês)",
            data.financeiroLancamentosMes.toString(),
            Icons.Outlined.Receipt,
            MaterialTheme.colorScheme.tertiary,
            KpiKind.QUANTIDADE,
            description = "Registros financeiros no mês corrente",
        ),
        "inicio.kpi.estoque" to Kpi(
            "Itens no estoque",
            data.itensEstoque.toString(),
            Icons.Outlined.Inventory2,
            BrYellow,
            KpiKind.QUANTIDADE,
            description = "Total de itens cadastrados no estoque",
        ),
        "inicio.kpi.estoque.critico" to Kpi(
            "Abaixo do mínimo",
            data.estoqueCriticoCount.toString(),
            Icons.Outlined.WarningAmber,
            BrYellow,
            KpiKind.QUANTIDADE,
            description = "Itens com saldo abaixo do mínimo",
        ),
        "inicio.kpi.estoque.movimentacoes" to Kpi(
            "Movimentações (mês)",
            data.estoqueMovimentacoesMes.toString(),
            Icons.Outlined.SwapHoriz,
            BrYellow,
            KpiKind.QUANTIDADE,
            description = "Movimentações de estoque no mês corrente",
        ),
        "inicio.kpi.rh" to Kpi(
            "Colaboradores ativos",
            data.colaboradoresAtivos.toString(),
            Icons.Outlined.Groups,
            MaterialTheme.colorScheme.primary,
            KpiKind.QUANTIDADE,
            description = "Total cadastrado no módulo RH",
        ),
        "inicio.kpi.rh.pendencias" to Kpi(
            "Pendências de RH",
            data.rhPendenciasCount.toString(),
            Icons.Outlined.Assignment,
            MaterialTheme.colorScheme.primary,
            KpiKind.QUANTIDADE,
            description = "ASO, CNH ou férias pendentes",
        ),
        "inicio.kpi.rh.admissoes" to Kpi(
            "Admissões (mês)",
            data.rhAdmissoesMes.toString(),
            Icons.Outlined.PersonAdd,
            MaterialTheme.colorScheme.primary,
            KpiKind.QUANTIDADE,
            description = "Colaboradores admitidos no mês corrente",
        ),
        "inicio.kpi.frota" to Kpi(
            "Veículos em manutenção",
            data.frotaEmManutencao.toString(),
            Icons.Outlined.DirectionsCar,
            BrOrange,
            KpiKind.QUANTIDADE,
            description = "Veículos/máquinas em manutenção",
        ),
        "inicio.kpi.frota.custo" to Kpi(
            "Custo da frota (mês)",
            formatMoneyBrl(data.frotaCustoMes),
            Icons.Outlined.AttachMoney,
            BrOrange,
            KpiKind.VALOR,
            description = "Custo total lançado no mês corrente",
        ),
        "inicio.kpi.frota.veiculos" to Kpi(
            "Veículos cadastrados",
            data.frotaVeiculosDistintos.toString(),
            Icons.Outlined.Inventory,
            BrOrange,
            KpiKind.QUANTIDADE,
            description = "Veículos/máquinas distintos já lançados",
        ),
        "inicio.kpi.frota.os" to Kpi(
            "O.S. abertas (mês)",
            data.frotaOsMes.toString(),
            Icons.Outlined.Build,
            BrOrange,
            KpiKind.QUANTIDADE,
            description = "Ordens de serviço abertas no mês corrente",
        ),
        "inicio.kpi.safra" to Kpi(
            "Operações de safra",
            data.safrasAtivas.toString(),
            Icons.Outlined.Eco,
            MaterialTheme.colorScheme.primary,
            KpiKind.QUANTIDADE,
            description = "Registros de safra em andamento",
        ),
        "inicio.kpi.safra.lancamentos" to Kpi(
            "Registros de safra (mês)",
            data.safraLancamentosMes.toString(),
            Icons.Outlined.PlaylistAddCheck,
            MaterialTheme.colorScheme.primary,
            KpiKind.QUANTIDADE,
            description = "Registros de safra no mês corrente",
        ),
        "inicio.kpi.safra.colheitas" to Kpi(
            "Colheitas (mês)",
            data.safraColheitasMes.toString(),
            IconesVazados.Agriculture,
            MaterialTheme.colorScheme.primary,
            KpiKind.QUANTIDADE,
            description = "Colheitas iniciadas no mês corrente",
        ),
        // KPIs de Pecuária (novo, pedido do usuário "crie kpis para
        // pecuária") -- réplica do dashboard web (ver dashboard/page.tsx,
        // ids "inicio.kpi.pecuaria*"), mesmo critério dos demais setores:
        // antes o módulo não tinha nenhum KPI próprio aqui.
        "inicio.kpi.pecuaria" to Kpi(
            "Animais cadastrados",
            data.pecuariaAnimaisDistintos.toString(),
            com.bragro.mobile.ui.domain.IconePecuaria,
            BrGreen,
            KpiKind.QUANTIDADE,
            description = "Animais distintos já lançados no plantel",
        ),
        "inicio.kpi.pecuaria.leite" to Kpi(
            "Produção de leite (mês)",
            "${data.pecuariaLeiteMesLitros.toInt()} L",
            Icons.Outlined.LocalDrink,
            BrGreen,
            KpiKind.QUANTIDADE,
            description = "Litros de leite das ordenhas no mês corrente",
        ),
        "inicio.kpi.pecuaria.mortes" to Kpi(
            "Mortes registradas (mês)",
            data.pecuariaMortesMes.toString(),
            Icons.Outlined.ReportProblem,
            BrGreen,
            KpiKind.QUANTIDADE,
            description = "Mortes registradas no mês corrente",
        ),
    )
    return allKpis.filter { (id, _) -> data.hasWidget(id) }
}

// 5º KPI -- espelha numeroFazendas/areaTotalHa, novos campos de
// /api/mobile/home e /api/mobile/dashboard (contagem de fazendas do
// cadastro + soma da área em hectares). Mesmo padrão visual dos outros 4
// (ícone com borda colorida, quantidade em destaque, legenda menor abaixo do
// nome) -- aqui a legenda mostra a área total em vez de um texto fixo, já
// que é a métrica-irmã da contagem de fazendas. Extraído de dentro de
// KpiGrid pra ser renderizado só no setor Safra (ver item "fazendas" em
// HomeScreen), em vez de sempre dentro do grid.
private fun fazendasKpi(data: HomeData): Kpi = Kpi(
    "Fazendas cadastradas",
    data.numeroFazendas.toString(),
    Icons.Outlined.Map,
    BrOrange,
    KpiKind.QUANTIDADE,
    description = "Área total: ${formatAreaHa(data.areaTotalHa)}",
)

// Corpo visual de um card de KPI -- extraído de dentro do loop de KpiGrid
// pra poder ser reaproveitado tanto nas 2 colunas do grid (Financeiro/
// Estoque/Safra/RH) quanto no card "Fazendas cadastradas" em largura cheia,
// fora do grid (ver comentário em KpiGrid).
// `fillHeight` -- pedido do usuário ("kpi financeiro alinhar o valor à linha
// do kpi estoque"): dentro da fileira de 2 colunas (KpiGrid, Row com
// IntrinsicSize.Min), os 2 cards já tinham a MESMA altura total -- mas
// quando a descrição de um KPI quebrava em mais linhas que a do vizinho
// (ex.: "Saldo em aberto (a receber − a pagar)" de Financeiro vs. "Total de
// itens cadastrados no estoque" de Estoque), o valor ficava mais embaixo num
// card que no outro, já que ele vinha logo depois da descrição no fluxo
// normal -- a altura "sobrando" da equalização ficava invisível no final do
// card mais curto, em vez de empurrar o valor pra baixo igual. Com
// `fillHeight = true` (só usado pelos 4 KPIs da fileira 2x2, que têm altura
// garantida pelo IntrinsicSize.Min do Row pai), o cabeçalho (ícone+
// label+descrição) vira `weight(1f)` dentro de uma Column com
// `fillMaxHeight()`, empurrando o valor pro rodapé do card -- agora sempre
// na MESMA linha em todo card da fileira, não importa quantas linhas a
// descrição ocupou. `kpiFazendas` (linha cheia, fora do grid, sem altura
// garantida por nenhum vizinho) continua com `fillHeight = false` (padrão) --
// aplicar `fillMaxHeight()` ali, sem um Row pai com IntrinsicSize.Min pra
// dar uma altura de verdade, quebraria o layout (altura infinita).
// v288 (mockup v369) -- KPI minimalista: nome à esquerda, número à direita,
// borda fina, fundo da tela.
/** v292 (mockup v385) -- valor curto como na plataforma: R$ 3,46 mi / R$ 12,5 mil. */
private fun valorCurtoBrl(v: Double): String {
    val br = java.util.Locale("pt", "BR")
    val a = kotlin.math.abs(v)
    return when {
        a >= 1_000_000 -> "R$ " + String.format(br, "%.2f", v / 1_000_000) + " mi"
        a >= 10_000 -> "R$ " + String.format(br, "%.1f", v / 1_000) + " mil"
        else -> formatMoneyBrl(v)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KpiMini(kpi: Kpi, modifier: Modifier = Modifier) {
    androidx.compose.material3.Surface(
        modifier = modifier.then(com.bragro.mobile.ui.theme.haloBloco(MaterialTheme.shapes.medium)),
        shape = MaterialTheme.shapes.medium,
        // v474 (mockup aprovado) -- indicador dentro de um bloco, no tom da plataforma.
        color = com.bragro.mobile.ui.theme.blocoCor(),
        shadowElevation = com.bragro.mobile.ui.theme.sombraBloco(),
        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.Transparent),
    ) {
        // v427 (mockup aprovado) -- todos os KPIs com a MESMA altura: nome (até 2 linhas)
        // em cima, com o ícone em negrito, e o número embaixo à direita, numa linha própria.
        // v580 (mockup aprovado, tela 41) -- uma linha: ícone, nome e o número à direita
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            com.bragro.mobile.ui.domain.IconeNegrito(kpi.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 19.dp)
            Text(com.bragro.mobile.ui.domain.exibirTexto(kpi.label), fontSize = 13.5.sp, maxLines = 2, modifier = Modifier.weight(1f))
            Text(kpi.value, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KpiCard(kpi: Kpi, modifier: Modifier = Modifier, fillHeight: Boolean = false) {
    // Reestruturado -- pedido do usuário ("resolva de uma vez por todas o
    // porque o kpi financeiro não consegue puxar as ,00"): a caixa do valor
    // (`widthIn(min=4dp)`, sem largura máxima) ficava competindo por espaço
    // com a Column(weight(1f)) do rótulo NA MESMA Row -- quando o valor era
    // longo (ex.: "R$ 1.164.566,00"), ele "roubava" toda a largura solta,
    // sobrando quase nada pro rótulo, que então quebrava em muitas linhas
    // (sem maxLines) e explodia a altura mínima da Row inteira (height =
    // IntrinsicSize.Min), estufando o card vazio -- exatamente o bug visto
    // no card do Financeiro. Agora o valor/quantidade fica numa linha
    // PRÓPRIA, com a largura TOTAL do card, sem nenhum vizinho disputando
    // espaço -- nunca mais é cortado nem força a altura de ninguém.
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp).fillMaxWidth().let { if (fillHeight) it.fillMaxHeight() else it }) {
            Row(verticalAlignment = Alignment.Top, modifier = Modifier.let { if (fillHeight) it.weight(1f) else it }) {
                // Fundo translúcido em vez de contorno -- pedido do usuário
                // ("tire todas as bordas de todo app"), mesmo critério de
                // SectionBadgeIcon acima.
                // v22 -- sem o círculo colorido atrás; ícone um pouco maior.
                // v75 -- todos os KPIs no verde do BRAgro (antes uma cor por módulo).
                com.bragro.mobile.ui.domain.IconeNegrito(kpi.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, size = 22.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        kpi.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.basicMarquee(),
                    )
                    // Sem maxLines/ellipsis -- pedido do usuário ("aumente a
                    // altura pra caber todas as informações sem cortar"): a
                    // descrição quebra em quantas linhas precisar, e o Card
                    // cresce junto.
                    if (kpi.description != null) {
                        Text(
                            kpi.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            // Valor/quantidade em linha própria, largura cheia do card --
            // nunca mais compete por espaço com o rótulo, então nunca mais
            // corta o "R$" nem as casas decimais.
            Text(
                kpi.value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                modifier = Modifier.fillMaxWidth().basicMarquee(),
            )
        }
    }
}

// Clima, Câmbio e Cotações viviam num único card (WeatherCambioCard) --
// pedido do usuário ("clima câmbio e cotações estão dentro do mesmo bloco,
// desmembre-os"), agora 3 cards separados, mesma divisão de
// src/app/(app)/dashboard/page.tsx no site (Clima / Câmbio / Cotações
// agrícolas / Destaques, cada um seu próprio <Card>).
// Cabeçalho com badge de ícone + título, mesmo padrão em Clima/Câmbio/
// Cotações/Destaques -- pedido do usuário ("coloque ícones em clima, câmbio,
// cotações agrícolas e destaques").
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MiniCardHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, titleStyle: androidx.compose.ui.text.TextStyle) {
    // v23 -- sem o círculo colorido; ícone de contorno fino do mesmo
    // tamanho e na mesma altura do KPI Financeiro.
    Row(verticalAlignment = Alignment.CenterVertically) {
        // v75 -- ícones dos blocos no verde do BRAgro.
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(10.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Clip, modifier = Modifier.basicMarquee())
    }
}

// Ícone de atualizar removido -- pedido do usuário ("não vejo ele girar
// quando aperto, se não girar, pode retirar o ícone e a palavra agora dos
// kpis"): o ícone nunca teve nenhuma animação de rotação (só disparava
// viewModel.refresh() em silêncio, sem feedback visual nenhum), então some
// daqui (e "(agora)"/"(ago...)" sai do título de Clima/Câmbio abaixo).
// `onRefresh` fica sem uso aqui de propósito -- as 3 chamadas (ClimaCard/
// CambioCard/CotacoesCard) continuam recebendo o parâmetro sem precisar
// mudar a assinatura delas nem os pontos onde são chamadas.
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MiniCardHeaderWithRefresh(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    titleStyle: androidx.compose.ui.text.TextStyle,
    onRefresh: () -> Unit,
    acoes: (@Composable () -> Unit)? = null,
    fonte: String? = null, // v292 (mockup v385) -- fonte/atualização pequena à direita, como na plataforma
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        // v275 (mockup v330) -- ícone na cor do texto; ações do bloco como
        // ícones na mesma linha do título, à direita.
        com.bragro.mobile.ui.domain.IconeNegrito(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 20.dp) // v286 -- negrito
        Spacer(Modifier.width(10.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Clip, modifier = Modifier.weight(1f).basicMarquee())
        if (fonte != null) Text(fonte, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, modifier = Modifier.padding(start = 6.dp))
        acoes?.invoke()
    }
}

// v318 (mockup v318) -- Clima recolhido: agora, alerta, 4 dias e pulverização.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClimaResumo(clima: com.bragro.mobile.data.model.WeatherData, onClick: () -> Unit, aberto: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    val laranja = androidx.compose.ui.graphics.Color(0xFFD97706)
    val br = java.util.Locale("pt", "BR")
    androidx.compose.material3.Card(onClick = onClick, modifier = Modifier.fillMaxWidth().then(com.bragro.mobile.ui.theme.haloBloco(MaterialTheme.shapes.medium)), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = com.bragro.mobile.ui.theme.blocoCor()), elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = com.bragro.mobile.ui.theme.sombraBloco()), border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.Transparent)) { // v275 (mockup v330) -- bloco recolhido com borda
        // v285 (mockup v359b) -- Clima minimalista: título e aviso numa linha, temperatura
        // e resumo noutra, 4 dias sem ícones e pulverização.
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Cloud, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 20.dp) // v292 (mockup v385)
                Spacer(Modifier.width(10.dp))
                Text("Clima", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                clima.agro?.alertas?.firstOrNull()?.let { a ->
                    Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = laranja, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${a.titulo.lowercase(br)} até ${a.fim.substringAfter(' ', a.fim)}", color = laranja, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) { // v294 (mockup v393)
                Text("${Math.round(clima.currentTempC)}°", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                Text(
                    listOfNotNull(
                        clima.condicao,
                        "${Math.round(clima.todayMaxC)}°/${Math.round(clima.todayMinC)}°",
                        "${String.format(br, "%.1f", clima.todayPrecipMm)} mm",
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            // v287 (mockup v365) -- aberto: indicadores principais e 6 dias com a chuva.
            if (aberto) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        "Umidade" to (clima.umidade?.let { "${Math.round(it)}%" } ?: "—"),
                        "Vento" to (clima.ventoKmH?.let { "${Math.round(it)} km/h" } ?: "—"),
                        "Delta T" to (clima.agro?.deltaT?.let { String.format(br, "%.1f", it) } ?: "—"),
                    ).forEach { (rot, v) ->
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(rot, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                            Text(v, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.6f))
            Row(modifier = Modifier.fillMaxWidth()) {
                clima.forecast.drop(1).take(if (aberto) 6 else 4).forEach { d ->
                    val dia = runCatching { java.time.LocalDate.parse(d.date).format(java.time.format.DateTimeFormatter.ofPattern("EEE", br)).replace(".", "") }.getOrDefault("")
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(dia, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        Text("${Math.round(d.maxC)}/${Math.round(d.minC)}°", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 1)
                        if (aberto) Text("${Math.round(d.precipMm)} mm", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                }
            }
            clima.spray?.let { sp ->
                Text(buildAnnotatedString {
                    append("Pulverização ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = if (sp.favoravelAgora) cs.primary else laranja)) { append(if (sp.favoravelAgora) "favorável" else "desfavorável") }
                }, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// v318 (mockup v318) -- Cotações Grãos recolhido: só preço e variação.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CotacoesResumo(com: com.bragro.mobile.data.model.CommodityQuotesData, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val laranja = androidx.compose.ui.graphics.Color(0xFFD97706)
    val br = java.util.Locale("pt", "BR")
    androidx.compose.material3.Card(onClick = onClick, modifier = Modifier.fillMaxWidth().then(haloBlocoTema()), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = blocoCorTema()), elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = sombraBlocoTema()), border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.Transparent)) { // v275 (mockup v330) -- bloco recolhido com borda
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // v292 (mockup v385) -- padrão da plataforma: ícone + título, fonte à direita, dados uma linha abaixo.
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                IconeNegrito(IconesVazados.Trigo, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 20.dp)
                Spacer(Modifier.width(10.dp))
                Text("Cotações Grãos", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Grão Direto · semanal", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = cs.onSurfaceVariant, maxLines = 1)
            }
            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                listOf("Soja" to com.soja, "Milho" to com.milho, "Sorgo" to com.sorgo).forEachIndexed { n, (rot, d) ->
                    if (n > 0) Box(Modifier.fillMaxHeight().width(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { // v294 (mockup v393) -- centralizado
                        Text(rot, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        Text(if (d != null) "R$ " + String.format(br, "%.2f", d.valor) else "—", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        if (d != null) SetaVariacao(d.variacaoPct)
                    }
                }
            }
        }
    }
}

// v75 -- ícone de linha (verde) no lugar do emoji da Open-Meteo.
private fun iconeClima(emoji: String?): androidx.compose.ui.graphics.vector.ImageVector = when (emoji) {
    "☀️" -> Icons.Outlined.WbSunny
    "🌤️", "⛅" -> Icons.Outlined.FilterDrama
    "☁️" -> Icons.Outlined.Cloud
    "🌫️" -> Icons.Outlined.Dehaze
    "🌦️", "🌧️" -> Icons.Outlined.Umbrella
    "🌨️" -> Icons.Outlined.AcUnit
    "⛈️" -> Icons.Outlined.Thunderstorm
    "🌙" -> Icons.Outlined.NightsStay
    else -> Icons.Outlined.DeviceThermostat
}

@Composable
private fun ClimaCard(clima: com.bragro.mobile.data.model.WeatherData, onRefresh: () -> Unit = {}, modifier: Modifier = Modifier.fillMaxWidth()) {
    // v75 (mockup v75b aprovado) -- ícones verdes no lugar dos emojis;
    // 12 indicadores na horizontal (nome à esquerda, valor à direita) em 3
    // colunas de mesma largura separadas por linha fina; previsão de 6 dias
    // com ícone maior; pulverização numa linha própria com o status.
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val verde = MaterialTheme.colorScheme.primary
    val linha = MaterialTheme.colorScheme.outlineVariant
    val br = Locale("pt", "BR")
    fun n(v: Double?, dec: Int = 0): String? = v?.let { String.format(br, "%.${dec}f", it) }
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            MiniCardHeaderWithRefresh("Clima", Icons.Outlined.WbSunny, verde, MaterialTheme.typography.titleMedium, onRefresh)
            // v80 (mockup v80 aprovado) -- alerta oficial do INMET que cobre a
            // fazenda; tocar abre os riscos e o que fazer.
            clima.agro?.alertas?.takeIf { it.isNotEmpty() }?.let { AlertaInmetAviso(it) }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(iconeClima(clima.currentIcon), contentDescription = null, tint = verde, modifier = Modifier.size(36.dp))
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("${clima.currentTempC.roundToInt()}°C", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    val sub = listOfNotNull(clima.condicao, clima.sensacaoC?.let { "sensação ${it.roundToInt()}°" }).joinToString(" · ")
                    if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.labelSmall, color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        androidx.compose.ui.text.buildAnnotatedString {
                            pushStyle(androidx.compose.ui.text.SpanStyle(color = muted)); append("Máx "); pop()
                            pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)); append("${clima.todayMaxC.roundToInt()}°"); pop()
                            pushStyle(androidx.compose.ui.text.SpanStyle(color = muted)); append(" · Mín "); pop()
                            pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)); append("${clima.todayMinC.roundToInt()}°"); pop()
                        },
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = verde, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(
                            "${n(clima.todayPrecipMm, 1)} mm" + (clima.todayPrecipProb?.let { " · ${it.roundToInt()}%" } ?: ""),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            // v76g -- igual à plataforma: só ícones (nome ao tocar e segurar),
            // 6 colunas alinhadas com a previsão; conteúdo centralizado em cada
            // divisória; divisórias verticais curtas.
            val uv = clima.uvMax?.let { u ->
                "${u.roundToInt()} " + when { u < 3 -> "baixo"; u < 6 -> "mod."; u < 11 -> "alto"; else -> "extr." }
            }
            val itens: List<Triple<androidx.compose.ui.graphics.vector.ImageVector, String, String?>> = listOf(
                Triple(Icons.Outlined.WaterDrop, "Umidade", n(clima.umidade)?.let { "$it%" }),
                Triple(Icons.Outlined.Air, "Vento", clima.ventoKmH?.let { "${it.roundToInt()}" + (clima.dirVento?.let { d -> " $d" } ?: "") }),
                Triple(Icons.Outlined.Storm, "Rajadas (estimadas)", n(clima.rajadasKmH)),
                Triple(Icons.Outlined.Cloud, "Nuvens", n(clima.nuvensPct)?.let { "$it%" }),
                Triple(Icons.Outlined.DeviceThermostat, "Orvalho", n(clima.orvalhoC)?.let { "$it°" }),
                Triple(Icons.Outlined.Speed, "Pressão", n(clima.pressaoHpa)),
                Triple(Icons.Outlined.LightMode, "UV", uv),
                Triple(Icons.Outlined.Visibility, "Visibilidade", n(clima.visibilidadeKm)?.let { "$it km" }),
                Triple(Icons.Outlined.Eco, "ET0", n(clima.et0Mm, 1)?.let { "${it}mm" }),
                Triple(Icons.Outlined.HourglassEmpty, "Sol (horas)", n(clima.insolacaoH, 1)?.let { "${it}h" }),
                Triple(Icons.Outlined.WbTwilight, "Nascer do sol", clima.nascerSol),
                Triple(Icons.Outlined.NightsStay, "Pôr do sol", clima.porSol),
            )
            if (itens.any { it.third != null }) {
                HorizontalDivider(color = linha)
                Column {
                    itens.chunked(6).forEach { seis ->
                        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                            seis.forEachIndexed { ci, (icone, rot, valor) ->
                                if (ci > 0) VerticalDivider(color = linha, modifier = Modifier.fillMaxHeight(0.5f))
                                // Tocar e segurar mostra o nome do indicador.
                                Box(modifier = Modifier.weight(1f)) {
                                    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
                                    androidx.compose.material3.TooltipBox(
                                        positionProvider = androidx.compose.material3.TooltipDefaults.rememberPlainTooltipPositionProvider(),
                                        tooltip = { PlainTooltip(containerColor = com.bragro.mobile.ui.theme.balaoCores().first, contentColor = com.bragro.mobile.ui.theme.balaoCores().second) { Text("$rot: ${valor ?: "—"}") } },
                                        state = androidx.compose.material3.rememberTooltipState(),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 1.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(icone, contentDescription = rot, tint = verde, modifier = Modifier.size(12.dp))
                                            Spacer(Modifier.width(2.dp))
                                            Text(valor ?: "—", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = TextOverflow.Clip)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (clima.forecast.isNotEmpty()) {
                // v76g -- 6 dias nas mesmas colunas: nuvem + dia, temperatura,
                // chuva e chance, tudo alinhado à esquerda.
                HorizontalDivider(color = linha)
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                    clima.forecast.take(6).forEachIndexed { i, d ->
                        if (i > 0) VerticalDivider(color = linha, modifier = Modifier.fillMaxHeight(0.6f))
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 1.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            val dia = runCatching {
                                val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(d.date)
                                SimpleDateFormat("EEE", br).format(parsed!!).replace(".", "").replaceFirstChar { it.uppercase() }
                            }.getOrDefault("—")
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(iconeClima(d.icon), contentDescription = null, tint = verde, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(2.dp))
                                Text(dia, fontSize = 10.sp, color = muted, maxLines = 1, softWrap = false)
                            }
                            Text("${d.maxC.roundToInt()}/${d.minC.roundToInt()}°", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            Text(
                                "${d.precipMm.roundToInt()}mm" + (d.precipProb?.let { " ${it.roundToInt()}%" } ?: ""),
                                fontSize = 9.5.sp,
                                color = muted,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
            clima.agro?.let { AgroLinha(it, linha) }
            clima.spray?.let { sp ->
                HorizontalDivider(color = linha)
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Sanitizer, contentDescription = null, tint = verde, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pulverização", style = MaterialTheme.typography.labelMedium)
                    val (txt, cor) = if (sp.favoravelAgora) "favorável" to verde else "desfavorável" to com.bragro.mobile.ui.domain.corAtencao()
                    // v80 -- motivo curto (ex.: "Delta T alto (9,4)") + próxima janela.
                    val detalhe = if (sp.favoravelAgora) "" else listOfNotNull(
                        sp.motivoAgora?.substringBefore(" — "),
                        sp.proximaJanela?.let { j -> "janela ${j.inicio.take(2)}–${j.fim.take(2)}h" },
                    ).joinToString(" · ")
                    Text(
                        "$detalhe  ",
                        style = MaterialTheme.typography.labelSmall,
                        color = muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        txt,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = cor,
                        modifier = Modifier,
                    )
                }
            }
        }
    }
}

/** v80 -- aviso do INMET no topo do bloco Clima (mockup v80). */
@Composable
private fun AlertaInmetAviso(alertas: List<com.bragro.mobile.data.model.AlertaInmet>) {
    val laranja = com.bragro.mobile.ui.domain.corAtencao()
    var aberto by remember { mutableStateOf(false) }
    val a = alertas.first()
    fun quando(t: String): String {
        if (t.length < 16) return t
        val hoje = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
        val amanha = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date(System.currentTimeMillis() + 86_400_000L))
        val d = t.take(10)
        val dia = when (d) {
            hoje -> "hoje"
            amanha -> "amanhã"
            else -> runCatching { SimpleDateFormat("EEE", Locale("pt", "BR")).format(SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(d)!!).replace(".", "") }.getOrDefault(d)
        }
        return "$dia ${t.substring(11, 16)}"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(com.bragro.mobile.ui.theme.blocoColorido3d(2)) // v492 -- Proposta A em relevo
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(9.dp))
            .clickable { aberto = true }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = laranja, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "INMET · ${a.titulo} · ${a.severidade}" + if (alertas.size > 1) "  +${alertas.size - 1}" else "",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${quando(a.inicio)} até ${quando(a.fim)}" + (a.riscos.firstOrNull()?.substringBefore(".")?.let { " · ${it.lowercase()}" } ?: ""),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text("ver", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = laranja)
    }
    if (aberto) {
        AlertDialog(
            onDismissRequest = { aberto = false },
            confirmButton = {},
            title = { com.bragro.mobile.ui.domain.TituloJanela("Alerta do INMET", onFechar = { aberto = false }) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    alertas.forEach { x ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${x.titulo} · ${x.severidade}", fontWeight = FontWeight.Bold)
                            Text("${quando(x.inicio)} até ${quando(x.fim)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (x.riscos.isNotEmpty()) Text("Riscos: " + x.riscos.joinToString(" "), style = MaterialTheme.typography.bodySmall)
                            if (x.instrucoes.isNotEmpty()) {
                                Text("O que fazer:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                x.instrucoes.forEach { Text("• ${it.trim()}", style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                }
            },
        )
    }
}

/** v80 -- Delta T, geada, molhamento foliar e balanço hídrico (calculados
 * pelo servidor do BRAgro), em 4 colunas -- igual à plataforma. Tocar e
 * segurar mostra a explicação. */
@Composable
private fun AgroLinha(g: com.bragro.mobile.data.model.ClimaAgro, linha: androidx.compose.ui.graphics.Color) {
    val verde = MaterialTheme.colorScheme.primary
    val laranja = com.bragro.mobile.ui.domain.corAtencao()
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val br = Locale("pt", "BR")
    fun dia(d: String?): String = d?.let {
        runCatching { SimpleDateFormat("EEE", br).format(SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(it)!!).replace(".", "") }.getOrDefault("")
    } ?: ""
    val dt = mapOf("bom" to ("bom" to true), "baixo" to ("baixo" to false), "alto" to ("alto" to false), "nao_aplicar" to ("não aplicar" to false))
    val geada = mapOf("nenhum" to ("sem risco" to true), "atencao" to ("atenção" to false), "risco" to ("risco" to false), "forte" to ("geada forte" to false))
    val molh = mapOf("baixo" to ("risco baixo" to true), "medio" to ("risco médio" to false), "alto" to ("risco alto" to false))
    val saldo = g.balanco.saldoMm.roundToInt()
    data class Cel(val rot: String, val dica: String, val valor: String, val sub: String, val ok: Boolean?)
    val celulas = listOf(
        Cel("Delta T", "2 a 8 = bom; abaixo deriva; acima evapora",
            g.deltaT?.let { String.format(br, "%.1f", it) } ?: "—", dt[g.deltaTNivel]?.first ?: "", dt[g.deltaTNivel]?.second),
        Cel("Geada · 7 dias", "Menor temperatura prevista nos próximos 7 dias",
            g.geada.minC?.let { "${it.roundToInt()}° ${dia(g.geada.dia)}".trim() } ?: "—", geada[g.geada.nivel]?.first ?: "", geada[g.geada.nivel]?.second),
        Cel("Molhamento · 24 h", "Folha molhada (≥90%, 15–28 °C): 6 h = risco médio; 10 h = alto",
            "${g.molhamento.horasFavoraveis} h", molh[g.molhamento.risco]?.first ?: "", molh[g.molhamento.risco]?.second),
        Cel("Balanço · 7 dias", "Chuva − ET0. Negativo = falta de água",
            (if (saldo > 0) "+" else if (saldo < 0) "−" else "") + "${kotlin.math.abs(saldo)} mm",
            "${g.balanco.chuvaMm.roundToInt()} chuva · ${g.balanco.et0Mm.roundToInt()} ET0", null),
    )
    HorizontalDivider(color = linha)
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
        celulas.forEachIndexed { i, c ->
            if (i > 0) VerticalDivider(color = linha, modifier = Modifier.fillMaxHeight(0.6f))
            Box(modifier = Modifier.weight(1f)) {
                @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
                androidx.compose.material3.TooltipBox(
                    positionProvider = androidx.compose.material3.TooltipDefaults.rememberPlainTooltipPositionProvider(),
                    tooltip = { PlainTooltip(containerColor = com.bragro.mobile.ui.theme.balaoCores().first, contentColor = com.bragro.mobile.ui.theme.balaoCores().second) { Text("${c.rot}: ${c.dica}") } },
                    state = androidx.compose.material3.rememberTooltipState(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 1.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(c.rot, fontSize = 9.5.sp, color = muted, maxLines = 1, softWrap = false)
                        Text(c.valor, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        Text(
                            c.sub,
                            fontSize = 9.5.sp,
                            color = when (c.ok) { null -> muted; true -> verde; false -> laranja },
                            fontWeight = if (c.ok == false) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CambioCard(fx: com.bragro.mobile.data.model.FxRatesData, onRefresh: () -> Unit = {}, modifier: Modifier = Modifier.fillMaxWidth()) {
    var conversorAberto by remember { mutableStateOf(false) }
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            MiniCardHeaderWithRefresh("Câmbio", Icons.Outlined.CurrencyExchange, MaterialTheme.colorScheme.primary, MaterialTheme.typography.titleMedium, onRefresh, fonte = "Tempo real", acoes = {
                // v275 (mockup v330) -- "Conversor" vira ícone na linha do título.
                IconButton(onClick = { conversorAberto = !conversorAberto }, modifier = Modifier.size(32.dp)) {
                    Icon(if (conversorAberto) Icons.Outlined.Close else Icons.Outlined.SwapHoriz, contentDescription = if (conversorAberto) "Fechar conversor" else "Conversor BRL / US\$ / ARS", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                }
            })
            // Ícone de variação (alta/baixa) + porcentagem do dia ao lado do
            // valor -- pedido do usuário ("na linha dólar e na linha euro
            // adicione ícone de variação e porcentagem"), mesmo padrão já
            // usado nas cotações agrícolas do site (TrendingUp/TrendingDown
            // + "x,xx%"). Some sozinho quando a fonte não informa variação
            // (fallback exchangerate-api.com).
            // Rótulo com largura fixa + algarismos tabulares (tnum) no valor
            // -- pedido do usuário ("alinhe o R$ e alinhe as casas
            // decimais... é assim que quer a distribuição dos valores"):
            // com largura fixa no rótulo, o "R$" de todas as linhas começa
            // no mesmo X; com tnum, cada dígito ocupa a mesma largura, então
            // a vírgula/casas decimais também ficam alinhadas quando os
            // valores são empilhados. Mesmo padrão usado em CotacoesCard
            // logo abaixo, pra alinhar entre os dois KPIs também.
            val ars = fx.arsBrl?.takeIf { it > 0 }
            fun cruz(a: Double?, b: Double?): Double? = if (a != null && b != null) ((1 + a / 100) / (1 + b / 100) - 1) * 100 else null
            // Argentina: Dolar/Euro/Real em ARS; Brasil: Dolar/Euro/Peso em R$.
            val itens: List<Triple<String, String, Double?>> = if (com.bragro.mobile.ui.i18n.Idioma.argentina) listOf(
                Triple("Dólar:", if (ars != null && fx.usdBrl != null) comCodigo(fx.usdBrl / ars, "ARS", 2) else "—", cruz(fx.usdVariacaoPct, fx.arsVariacaoPct)),
                Triple("Euro:", if (ars != null && fx.eurBrl != null) comCodigo(fx.eurBrl / ars, "ARS", 2) else "—", cruz(fx.eurVariacaoPct, fx.arsVariacaoPct)),
                Triple("Real:", if (ars != null) comCodigo(1 / ars, "ARS", 2) else "—", fx.arsVariacaoPct?.let { -it }),
            ) else listOf(
                Triple("Dólar:", fx.usdBrl?.let { formatMoneyBrl(it) } ?: "—", fx.usdVariacaoPct),
                Triple("Euro:", fx.eurBrl?.let { formatMoneyBrl(it) } ?: "—", fx.eurVariacaoPct),
                Triple("Peso arg.", fx.arsBrl?.let { String.format(java.util.Locale("pt", "BR"), "R$ %.4f", it) } ?: "—", fx.arsVariacaoPct),
            )
            // Colunas de peso igual com separadores finos; valor em 1 linha.
            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.Top) {
                itens.forEachIndexed { i, (rotulo, valor, variacao) ->
                    if (i > 0) {
                        Box(
                            Modifier
                                .fillMaxHeight()
                                .width(1.dp)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(rotulo.removeSuffix(":"), style = MaterialTheme.typography.labelMedium, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            valor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        )
                        if (variacao != null) {
                            SetaVariacao(variacao)
                        }
                    }
                }
            }
            if (com.bragro.mobile.ui.i18n.Idioma.argentina) {
                Text("Valores em ARS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            CambioConversor(fx, conversorAberto)
            // Periodicidade + fonte -- pedido do usuário. Valor real do
            // backend (getFxRates em quotes.ts): revalidate 900s = 15 min,
            // AwesomeAPI (com fallback pra exchangerate-api.com só se a
            // AwesomeAPI falhar).
            // v83 -- desde a v80 o dólar e o euro vêm da PTAX do Banco Central.
            // v292 (mockup v385) -- a fonte foi para a linha do título.
        }
    }
}

/** Nomenclatura exibida: R$ / U$D / ARS (codigo antes do valor). */
private fun comCodigo(valor: Double, moeda: String, casas: Int = 2): String {
    val locale = when (moeda) { "BRL" -> java.util.Locale("pt", "BR"); "USD" -> java.util.Locale.US; else -> java.util.Locale("es", "AR") }
    val nf = java.text.NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = casas
        maximumFractionDigits = casas
    }
    val prefixo = when (moeda) { "BRL" -> "R\$"; "USD" -> "U\$D"; else -> "ARS" }
    return "$prefixo ${nf.format(valor)}"
}

@Composable
private fun DolarArgentinaCard(lista: List<com.bragro.mobile.data.model.DolarArData>) {
    val fmt = object { fun format(v: Double) = comCodigo(v, "ARS", 0) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Dólar Argentina", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            // 4 colunas iguais (Oficial, Blue, MEP, CCL), Compra/Venta empilhadas.
            val num = { v: Double? -> v?.let { java.text.NumberFormat.getNumberInstance(java.util.Locale("es", "AR")).apply { maximumFractionDigits = 0 }.format(it) } ?: "—" }
            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                lista.take(4).forEachIndexed { i, d ->
                    if (i > 0) {
                        Box(
                            Modifier
                                .fillMaxHeight()
                                .width(1.dp)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(com.bragro.mobile.ui.domain.exibirTexto(d.nome), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Compra", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(num(d.compra), fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"))
                        Text("Venta", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(num(d.venda), fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"))
                    }
                }
            }
            Text("Valores em ARS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "Compra / Venta · dolarapi.com",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MercadoArgentinaCard(lista: List<com.bragro.mobile.data.model.MercadoArData>) {
    val fmt = object { fun format(v: Double) = comCodigo(v, "ARS", 0) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Mercado de granos y hacienda", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            lista.forEach { q ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(q.nome + " (" + q.unidade + ")", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        fmt.format(q.valor) + if (q.stale) " ·último" else "",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    )
                }
            }
            Text(
                "BCR · MAG Cañuelas",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// Conversor R$ <-> US$ <-> AR$ com a cotacao ao vivo do proprio card Cambio
// (mesma logica do CurrencyMenu no site).
@Composable
private fun CambioConversor(fx: com.bragro.mobile.data.model.FxRatesData, aberto: Boolean) {
    var valor by remember { mutableStateOf("100") }
    var de by remember { mutableStateOf("BRL") }
    if (!aberto) return
    // BRL por 1 unidade de cada moeda.
    fun brlPer(c: String): Double? = when (c) {
        "BRL" -> 1.0
        "USD" -> fx.usdBrl
        else -> fx.arsBrl
    }
    val num = valor.replace(",", ".").toDoubleOrNull()
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = valor,
            onValueChange = { valor = it },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f),
            colors = appFieldColors(),
        )
        listOf("BRL", "USD", "ARS").forEach { c ->
            TextButton(onClick = { de = c }) {
                Text(if (c == "USD") "U\$D" else c, fontWeight = if (de == c) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
    listOf("BRL", "USD", "ARS").filter { it != de }.forEach { alvo ->
        val f = brlPer(de)
        val t = brlPer(alvo)
        val res = if (num != null && f != null && t != null && t > 0) num * f / t else null
        Row {
            Text((if (alvo == "USD") "U\$D" else alvo) + ":", modifier = Modifier.width(52.dp))
            Text(
                res?.let { comCodigo(it, alvo) } ?: "—",
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/** v580 (mockup aprovado, tela 41) -- seta igual à plataforma: ↗ verde subiu, ↘ laranja desceu. */
@Composable
private fun SetaVariacao(pct: Double) {
    val subiu = pct >= 0
    val cor = if (subiu) MaterialTheme.colorScheme.primary else com.bragro.mobile.ui.domain.corAtencao()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        com.bragro.mobile.ui.domain.IconeNegrito(if (subiu) Icons.Outlined.NorthEast else Icons.Outlined.SouthEast, contentDescription = if (subiu) "Subiu" else "Desceu", tint = cor, size = 13.dp)
        Text((if (subiu) "" else "−") + String.format(java.util.Locale("pt", "BR"), "%.2f", kotlin.math.abs(pct)) + "%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = cor, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun FxVariacaoTag(pct: Double?) {
    if (pct == null) return
    val positive = pct >= 0
    val color = if (positive) MaterialTheme.colorScheme.primary else com.bragro.mobile.ui.domain.corAtencao()
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 6.dp)) {
        Icon(
            if (positive) Icons.Outlined.TrendingUp else Icons.Outlined.TrendingDown,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp),
        )
        Text(formatVariacaoPct(pct), style = MaterialTheme.typography.labelSmall, color = color)
    }
}

/** v85 (mockup v85 aprovado) -- "Sua média": preço médio que a fazenda
 * recebeu (vendas do Financeiro ÷ sacas dos Romaneios, mesma função da
 * plataforma: lib/services/sua-media.ts). Verde acima da cotação, laranja abaixo. */
/** v97 (mockup v97 aprovado) -- custo por saca da safra (mesmo número do
 * DRE da plataforma: lib/services/custo-saca.ts) e a margem da cotação. */
@Composable
private fun CustoGrao(k: kotlinx.serialization.json.JsonObject?, cotacao: Double) {
    if (k == null) return
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    fun txt(c: String) = (k[c] as? kotlinx.serialization.json.JsonPrimitive)?.let { if (it.isString) it.content else it.toString() }
    val safra = txt("safra").orEmpty()
    val porSc = txt("custoPorSc")?.toDoubleOrNull()
    val porHa = txt("custoPorHa")?.toDoubleOrNull()
    if (porSc == null && porHa == null) return
    Column(modifier = Modifier.padding(top = 4.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(3.dp))
        if (porSc == null) {
            Text("Custo · $safra", style = MaterialTheme.typography.labelSmall, color = muted, maxLines = 1)
            Text("R$ ${java.text.NumberFormat.getIntegerInstance(java.util.Locale("pt", "BR")).format(porHa!!.toLong())}/ha", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text("sem colheita lançada", style = MaterialTheme.typography.labelSmall, color = muted, maxLines = 1)
            return@Column
        }
        Text("Custo · $safra (DRE)", style = MaterialTheme.typography.labelSmall, color = muted, maxLines = 1)
        Text("R$ ${formatMoneyNumberOnly(porSc)}/sc", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.SemiBold, maxLines = 1)
        if (cotacao > 0) {
            val mg = Math.round((cotacao - porSc) / porSc * 1000) / 10.0
            Text(
                "margem " + (if (mg >= 0) "+" else "−") + String.format(java.util.Locale("pt", "BR"), "%.1f", kotlin.math.abs(mg)) + "%",
                style = MaterialTheme.typography.labelSmall,
                color = if (mg >= 0) MaterialTheme.colorScheme.primary else corAtencaoHome(),
                maxLines = 1,
            )
            Text(
                if (cotacao >= porSc) "sobra R$ ${formatMoneyNumberOnly(cotacao - porSc)}/sc hoje" else "cotação abaixo do custo",
                style = MaterialTheme.typography.labelSmall,
                color = muted,
                maxLines = 2,
            )
        }
    }
}

// v90 -- dentro do CotacoesCard o parâmetro "com" esconde o pacote "com.",
// então a cor de atenção vem por aqui.
@Composable
private fun corAtencaoHome() = com.bragro.mobile.ui.domain.corAtencao()

@Composable
private fun SuaMediaGrao(m: kotlinx.serialization.json.JsonObject?, cotacao: Double) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    fun txt(k: String) = (m?.get(k) as? kotlinx.serialization.json.JsonPrimitive)?.let { if (it.isString) it.content else it.toString() }
    Column(modifier = Modifier.padding(top = 4.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(3.dp))
        val media = txt("mediaRsSc")?.toDoubleOrNull()
        if (m == null || media == null) {
            Text("Sua média", style = MaterialTheme.typography.labelSmall, color = muted)
            Text("—", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = muted)
            Text("sem vendas lançadas", style = MaterialTheme.typography.labelSmall, color = muted)
            return@Column
        }
        Text("Sua média · ${txt("safra").orEmpty()}", style = MaterialTheme.typography.labelSmall, color = muted, maxLines = 1)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("R$ ${formatMoneyNumberOnly(media)}", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.SemiBold, maxLines = 1)
            if (cotacao > 0) {
                val dif = Math.round((media - cotacao) / cotacao * 1000) / 10.0
                val cor = if (dif >= 0) MaterialTheme.colorScheme.primary else com.bragro.mobile.ui.domain.corAtencao()
                Text(
                    " " + (if (dif >= 0) "+" else "−") + String.format(java.util.Locale("pt", "BR"), "%.1f", kotlin.math.abs(dif)) + "%",
                    style = MaterialTheme.typography.labelSmall,
                    color = cor,
                    maxLines = 1,
                )
            }
        }
        val sacas = txt("sacas")?.toDoubleOrNull()?.toLong() ?: 0L
        Text("${java.text.NumberFormat.getIntegerInstance(java.util.Locale("pt", "BR")).format(sacas)} sc vendidas", style = MaterialTheme.typography.labelSmall, color = muted, maxLines = 1)
    }
}

// Cotações e Destaques agora replicam o MESMO layout/tamanho de fonte do
// Câmbio -- pedido do usuário ("use o layout de câmbio para aplicar nos kpis
// cotações e destaques pulando uma linha, alternando com negrito e sem
// negrito"): título titleMedium, padding 16dp, uma Row por item com o rótulo
// sem negrito seguido do valor em negrito, cada um na sua própria linha.
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CotacoesCard(com: com.bragro.mobile.data.model.CommodityQuotesData, onRefresh: () -> Unit = {}, modifier: Modifier = Modifier.fillMaxWidth(), suaMedia: kotlinx.serialization.json.JsonObject? = null, mostrarSuaMedia: Boolean = false, historico: kotlinx.serialization.json.JsonObject? = null, custoSaca: kotlinx.serialization.json.JsonObject? = null) {
    var serieAberta by remember { mutableStateOf<String?>(null) }
    serieAberta?.let { inicial -> HistoricoCotacoesDialog(historico, suaMedia, inicial) { serieAberta = null } }
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // Renomeado -- pedido do usuário ("altere o kpi cotações
            // agrícolas para cotações grãos").
            // v286 (mockup v362 item 5) -- o histórico virou ícone ↺ no topo do bloco.
            MiniCardHeaderWithRefresh("Cotações Grãos", IconesVazados.Trigo, MaterialTheme.colorScheme.primary, MaterialTheme.typography.titleMedium, onRefresh, acoes = {
                if (historico != null) IconButton(onClick = { serieAberta = "soja" }, modifier = Modifier.size(32.dp)) {
                    IconeNegrito(Icons.Outlined.History, contentDescription = "Ver histórico", tint = MaterialTheme.colorScheme.onSurface, size = 20.dp)
                }
            })
            val itens = listOfNotNull(com.soja, com.milho, com.sorgo)
            // v85 -- chave de cada coluna para achar a "Sua média" do grão.
            val chaves = listOfNotNull(com.soja?.let { "soja" }, com.milho?.let { "milho" }, com.sorgo?.let { "sorgo" })
            // Quantidade (unidade "sc" = saca) + variação/porcentagem do dia
            // ao lado do preço -- pedido do usuário ("insira a quantidade de
            // cada sc, os ícones de variações e a porcentagem"), mesmo
            // padrão já usado no Câmbio (FxVariacaoTag). Cabe numa linha só
            // agora que o card ocupa a largura inteira da tela (deixou de
            // dividir a linha com Destaques -- ver item "cotacoes" acima).
            // Distribuição melhor aproveitando a largura cheia do card --
            // pedido do usuário ("distribuir melhor as informações dentro
            // do bloco"): antes tudo ficava espremido à esquerda (nome +
            // preço + variação em sequência); agora o nome fica fixo à
            // esquerda e preço/variação vão para a ponta direita da linha,
            // usando o espaço extra que sobrou desde que o card passou a
            // ocupar a tela inteira (Task #68).
            // Row simples (rótulo + valor colados à esquerda), igual ao
            // Câmbio -- pedido do usuário ("alinhe o R$ do kpi cotações
            // grãos e câmbio na mesma altura"): o SpaceBetween anterior
            // empurrava o valor pra ponta direita do card, começando em X
            // diferente do "R$" de Dólar/Euro no Câmbio (que ficam colados
            // logo depois do rótulo). Voltando ao padrão inline dos dois,
            // o "R$" começa no mesmo ponto horizontal nos dois cards.
            // Reformulado -- pedido do usuário (layout exato: "Soja:    R$
            // 137,88 / 60kg / sacas", com variação+% em TODAS as linhas).
            // Antes o valor e a unidade ficavam num Text só, sem largura
            // fixa -- em nomes mais longos ("Milho:", "Sorgo:") o texto
            // ficava mais comprido que o de Soja e empurrava o ícone de
            // variação pra fora da largura do card (cortado/invisível,
            // dava a impressão de "faltar" variação em alguns itens).
            // Agora: rótulo com largura fixa (cabe "Milho:"/"Sorgo:" sem
            // quebrar), valor em R$ com largura fixa + alinhado à direita
            // (tnum já alinha os dígitos, mas números com 2 ou 3 casas
            // antes da vírgula agora também alinham entre si pela unidade),
            // e a unidade/variação com weight(fill=false) -- absorve o
            // texto "/60kg/sacas" truncando com "..." só se precisar, sem
            // nunca empurrar o ícone de variação (que é medido primeiro,
            // com prioridade, e sempre cabe).
            // Reescrito pra ser IDÊNTICO ao card do site (dashboard/page.tsx,
            // grid-cols-3 divide-x) -- pedido do usuário ("coloque o kpi
            // cotações grãos como está na plataforma sem abreviar nada").
            // A versão anterior (linhas horizontais Soja/Milho/Sorgo com
            // "/60kg/sacas" abreviado) foi trocada por 3 colunas verticais
            // lado a lado, cada uma com: ícone+rótulo, preço em R$ (sem
            // nenhuma unidade abreviada do lado -- o site não mostra
            // "/60kg/sacas" nesse card), variação%, e a praça de referência
            // POR EXTENSO (sem cortar/abreviar o nome da região), exatamente
            // como o site renderiza cada commodity.
            Row(modifier = Modifier.fillMaxWidth()) {
                itens.forEachIndexed { index, q ->
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .padding(vertical = 2.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                                .fillMaxHeight(),
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = if (index > 0) 8.dp else 0.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, // v294 (mockup v393)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                Icons.Outlined.Eco,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                q.nome,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                                modifier = Modifier.basicMarquee(),
                            )
                        }
                        Text(
                            "R$ ${formatMoneyNumberOnly(q.valor)}",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            modifier = Modifier.basicMarquee(),
                        )
                        val positivo = q.variacaoPct >= 0
                        val corVariacao = if (positivo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(
                                if (positivo) Icons.Outlined.TrendingUp else Icons.Outlined.TrendingDown,
                                contentDescription = null,
                                tint = corVariacao,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                formatVariacaoPct(q.variacaoPct),
                                style = MaterialTheme.typography.labelSmall,
                                color = corVariacao,
                            )
                        }
                        // Praça de referência por extenso, sem abreviar --
                        // mesmo campo "praca" que o site exibe (Grão Direto).
                        // v90 (mockup v90) -- igual à plataforma: Grão Direto há
                        // mais de 15 dias sem atualizar este grão -> aviso laranja
                        // no lugar da praça, pra ninguém tomar o preço antigo por atual.
                        val corAtencaoGraos = corAtencaoHome()
                        val parada = q.atualizadoEm?.let { d ->
                            Regex("""^(\d{2})/(\d{2})/(\d{4})$""").find(d)?.groupValues?.let { g ->
                                val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
                                cal.clear()
                                cal.set(g[3].toInt(), g[2].toInt() - 1, g[1].toInt())
                                val dias = (System.currentTimeMillis() - cal.timeInMillis) / 86_400_000.0
                                if (dias > 15) "${g[1]}/${g[2]}" else null
                            }
                        }
                        if (parada != null) {
                            Text(
                                "sem atualização desde $parada",
                                style = MaterialTheme.typography.labelSmall,
                                color = corAtencaoGraos,
                                maxLines = 2,
                            )
                        }
                        // v1.6.14 (mockup v115, item 2) -- a praça saiu daqui (ficava cortada) e foi para o rodapé.
                        // v87 -- linha dos últimos 12 meses (toque abre o histórico).
                        // v286 (mockup v362 item 5) -- sem o gráfico pequeno (minimalista); o histórico abre pelo ↺.
                        if (mostrarSuaMedia) SuaMediaGrao(suaMedia?.get(chaves.getOrNull(index) ?: "") as? kotlinx.serialization.json.JsonObject, q.valor)
                        // v97 -- ponto de equilíbrio (custo por saca do DRE x cotação).
                        CustoGrao(custoSaca?.get(chaves.getOrNull(index) ?: "") as? kotlinx.serialization.json.JsonObject, q.valor)
                    }
                }
            }
            // Fonte -- pedido do usuário ("a fonte por exemplo cotações é o
            // Grão Direto"). Valor real do backend (getCommodityQuotes em
            // quotes.ts): só Grão Direto, lido 1x por semana
            // (GRAO_DIRETO_REVALIDATE); usa a data que a própria fonte
            // informou quando disponível, em vez de "agora". "Atualizado
            // semanalmente" removido -- pedido do usuário ("retire a
            // palavra atualizado semanalmente, suba uma linha do bloco"):
            // a frase toda nao cabia numa linha so e empurrava o card pra
            // 2 linhas de legenda, deixando Cotações mais alto que
            // Destaques (mesmo com o fillMaxHeight/IntrinsicSize.Min do Row
            // que envolve os dois, ver item "cotacoes-destaques" -- o
            // conteudo interno que sobrava). Com a legenda cabendo numa
            // linha so, os dois cards voltam a ficar com a mesma altura de
            // conteudo.
            val dataFonte = itens.firstNotNullOfOrNull { it.atualizadoEm }
            Text(
                listOfNotNull("Fonte: Grão Direto", itens.map { it.praca }.firstOrNull { it.isNotBlank() }).joinToString(" · ") + (if (dataFonte != null) " ($dataFonte)" else ""),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// Cotações Pecuária (Boi Gordo/Bezerro/Leite -- CEPEA) -- bloco separado de
// Cotações Grãos, pedido do usuário. Ampliado pra 3 indicadores (mesmo
// layout de 3 colunas com divisor vertical do CotacoesCard acima) depois
// que o usuário reportou que só tinha Boi Gordo ("nao tem tantas
// informacoes, apenas boi gordo") -- ver LivestockQuotesData em
// quotes.ts/Models.kt.
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CotacoesPecuariaCard(livestock: com.bragro.mobile.data.model.LivestockQuotesData, onRefresh: () -> Unit = {}, modifier: Modifier = Modifier.fillMaxWidth()) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            MiniCardHeaderWithRefresh("Cotações Pecuária", com.bragro.mobile.ui.domain.IconePecuaria, MaterialTheme.colorScheme.primary, MaterialTheme.typography.titleMedium, onRefresh, fonte = "CEPEA/ESALQ")
            Spacer(Modifier.height(6.dp)) // v292 -- dados uma linha abaixo do título
            val itens = listOfNotNull(livestock.boiGordo, livestock.bezerro, livestock.leite)
            // Estado vazio -- bug relatado pelo usuario ("cotacoes pecuaria
            // esta incompleto"): se os 3 indicadores vierem null (scraping
            // CEPEA falhou e nao havia fallback no Redis), o card so
            // mostrava cabecalho + "Fonte: CEPEA/ESALQ" sem nenhum aviso.
            if (itens.isEmpty()) {
                Text(
                    "Cotações indisponíveis no momento",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                itens.forEachIndexed { index, q ->
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .padding(vertical = 2.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                                .fillMaxHeight(),
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = if (index > 0) 8.dp else 0.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, // v294 (mockup v393)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                com.bragro.mobile.ui.domain.IconePecuaria,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                q.nome,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                                modifier = Modifier.basicMarquee(),
                            )
                        }
                        Text(
                            "R$ ${formatMoneyNumberOnly(q.valor)}",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            modifier = Modifier.basicMarquee(),
                        )
                        // stale -- indicador visual quando o backend usou o
                        // fallback do Redis (scraping CEPEA falhou) e o valor
                        // pode estar desatualizado.
                        if (q.stale) {
                            Text(
                                "(desatualizado)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                            )
                        }
                        val positivo = q.variacaoPct >= 0
                        val corVariacao = if (positivo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(
                                if (positivo) Icons.Outlined.TrendingUp else Icons.Outlined.TrendingDown,
                                contentDescription = null,
                                tint = corVariacao,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                formatVariacaoPct(q.variacaoPct),
                                style = MaterialTheme.typography.labelSmall,
                                color = corVariacao,
                            )
                        }
                        Text(
                            q.unidade,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier.basicMarquee(),
                        )
                    }
                }
            }
            // v292 (mockup v385) -- a fonte foi para a linha do título.
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DestaquesCard(data: HomeData, updatedAtMillis: Long?, modifier: Modifier = Modifier.fillMaxWidth()) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            MiniCardHeader("Destaques", Icons.Outlined.StarOutline, BrYellow, MaterialTheme.typography.titleMedium)
            // Destaques por SETOR -- réplica de destaqueCandidates (site,
            // dashboard/page.tsx) -- bug real reportado pelo usuário com
            // print (setor Financeiro): este card mostrava sempre "Cultura
            // líder"/"Pedidos em atraso" fixos, mesmo pra quem só tem
            // Frota/RH/Financeiro liberado, sem nenhuma relação com o
            // próprio trabalho ("insira algo relacionado ao setor não só no
            // financeiro mas nos outros também, pegue os exemplos da
            // plataforma"). destaquesVisiveis() abaixo nunca retorna lista
            // vazia (pedido do usuário: "nunca deixe um espaço em branco").
            destaquesVisiveis(data).forEach { (label, valor) ->
                Row {
                    Text("$label: ")
                    Text(valor, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Clip, modifier = Modifier.basicMarquee())
                }
            }
            // v453 (mockup v454 aprovado) -- custo por talhão da safra.
            data.custoTalhao?.let { c ->
                var verCusto by remember { mutableStateOf(false) }
                val fmt = java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 0 }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row { Text("Custo/ha · Safra ${c.safra}: "); Text("${fmt.format(c.mediaPorHa)} R$/ha", fontWeight = FontWeight.Bold) }
                Row { Text("Talhão mais caro: "); Text("${c.maisCaro.talhao} · ${fmt.format(c.maisCaro.porHa)}", fontWeight = FontWeight.Bold, color = com.bragro.mobile.ui.domain.corAtencao()) }
                Row { Text("Talhão mais barato: "); Text("${c.maisBarato.talhao} · ${fmt.format(c.maisBarato.porHa)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                c.equilibrioScHa?.let { Row { Text("Ponto de equilíbrio: "); Text("${"%.1f".format(java.util.Locale("pt", "BR"), it)} sc/ha", fontWeight = FontWeight.Bold) } }
                Text("Ver custo por talhão", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { verCusto = true }.padding(vertical = 4.dp))
                if (verCusto) com.bragro.mobile.ui.domain.CustoTalhaoDialog(onDismiss = { verCusto = false })
            }
            // Data/hora da última busca ao vivo -- pedido do usuário
            // ("implemente também em destaques atualização: data e hora").
            if (updatedAtMillis != null) {
                Text(
                    "Atualizado em ${formatUpdatedAt(updatedAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

private data class DestaqueCandidate(val id: String, val label: String, val value: String, val moduleIds: List<String>)

/** Réplica exata do critério de destaqueCandidates/destaquesVisiveis em
 * dashboard/page.tsx (site): OWNER/ADMIN ("*" em allowedModules) sempre vê
 * o par original (Cultura líder + Pedidos em atraso -- visão geral da
 * organização inteira faz sentido pra quem administra tudo); os demais
 * papéis veem até 2 destaques que correspondem de verdade aos módulos que
 * tem acesso. Sem esse critério aqui no app (só existia no site até agora),
 * quem só trabalha com Frota/RH/Financeiro via destaques de Safra/Pedidos
 * sem nenhuma relação com o próprio setor. */
private fun destaquesVisiveis(data: HomeData): List<Pair<String, String>> {
    val candidates = listOf(
        DestaqueCandidate("cultura", "Cultura líder", data.culturaLider ?: "—", listOf("safra", "colheita", "planejamentosafra")),
        DestaqueCandidate("pedidos", "Pedidos em atraso", data.pedidosAtrasados.toString(), listOf("pedidos")),
        DestaqueCandidate(
            "frota", "Próxima revisão",
            data.frotaProximaRevisao?.let { "${it.frota} — ${it.dias ?: "?"} dia(s)" } ?: "—",
            listOf("frota"),
        ),
        DestaqueCandidate(
            "financeiro", "Maior conta em aberto",
            data.financeiroMaiorConta?.let { "${it.categoria} — ${formatMoneyBrl(it.bruto)}" } ?: "—",
            listOf("financeiro", "dre", "pagamentos"),
        ),
        DestaqueCandidate("rh", "Aniversariante do mês", data.rhAniversarianteDoMes ?: "—", listOf("rh")),
    )
    val allowed = data.allowedModules
    val parPadrao = candidates.filter { it.id == "cultura" || it.id == "pedidos" }
    val visiveis = if (allowed.contains("*")) {
        parPadrao
    } else {
        candidates.filter { c -> c.moduleIds.any { allowed.contains(it) } }.take(2)
    }
    // "nunca deixar espaço em branco" -- pedido do usuário: se por acaso
    // nenhum candidato bater com os módulos liberados (papel muito
    // restrito, allowedModules ainda não chegou do backend, etc.), cai pro
    // mesmo par padrão em vez de mostrar o card sem nenhuma linha.
    return (visiveis.ifEmpty { parPadrao }).map { it.label to it.value }
}

private fun formatUpdatedAt(millis: Long): String =
    SimpleDateFormat("dd/MM HH:mm", Locale("pt", "BR")).format(Date(millis))


// v44 -- Alertas e Monitor abrem o módulo JÁ no registro que gerou o aviso.
// O destino segue como "dominio" ou "dominio#idDoRegistro" (ver
// BRAgroNavHost, onOpenDomain), sem mudar a assinatura dos callbacks.
private val PREFIXOS_ALERTA = listOf("financeiro-vencendo-", "financeiro-", "estoque-", "contrato-", "cobranca-", "rh-", "inventario-")

/** id do alerta ("financeiro-vencendo-<id>", "estoque-<id>"...) -> id do registro. */
private fun idDoAlerta(id: String): String? = PREFIXOS_ALERTA.firstOrNull { id.startsWith(it) }?.let { id.removePrefix(it) }?.takeIf { it.isNotBlank() }

private fun alvoComRegistro(domainId: String, recordId: String?): String = if (recordId.isNullOrBlank()) domainId else "$domainId#$recordId"

/** v51 -- código do tipo de notificação (ESTOQUE_MINIMO...) em texto legível. */
private fun tipoNotificacaoLegivel(tipo: String): String = when (tipo) {
    "ESTOQUE_MINIMO" -> "Estoque mínimo"
    "FROTA_MANUTENCAO" -> "Manutenção da frota"
    "ROMANEIO_DIARIO" -> "Romaneio diário"
    "ENTRADA" -> "Entrada"
    "FORNECEDOR" -> "Fornecedor"
    else -> tipo.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
}


// v474 -- atalhos para funções que têm "com" como nome de parâmetro (CotacoesResumo).
@Composable
private fun blocoCorTema() = com.bragro.mobile.ui.theme.blocoCor()
// v479 -- halo do bloco (o parâmetro "com" do CotacoesResumo esconde o pacote com.bragro).
@Composable
private fun haloBlocoTema(): Modifier = com.bragro.mobile.ui.theme.haloBloco(MaterialTheme.shapes.medium)
@Composable
private fun sombraBlocoTema() = com.bragro.mobile.ui.theme.sombraBloco()

package com.bragro.mobile.ui.pragas

import androidx.compose.foundation.layout.Box
import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Button
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.AppLog
import com.bragro.mobile.data.local.LookupEntity
import com.bragro.mobile.data.repo.ConfigRepository
import com.bragro.mobile.data.repo.PragaIaRepository
import com.bragro.mobile.data.repo.PragaUploadRepository
import com.bragro.mobile.data.repo.RecordRepository
import com.bragro.mobile.data.repo.SaveResult
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

// Paridade com o site (Task #601, quick-praga-foto-button.tsx): "Diagnóstico
// por Foto" pro módulo Pragas. Mesmo espirito de tela/ViewModel de
// RomaneioQuickScreen.kt (câmera+compressão+upload), só que em vez de OCR
// local (ML Kit), a leitura é uma IA de VISÃO no servidor (Claude, mesma
// ANTHROPIC_API_KEY do OCR de Romaneio/Orçamento -- ver PragaIaRepository e
// lib/services/pragas-ia.ts) -- por isso precisa de conexão pra funcionar,
// diferente do OCR de Romaneio. O diagnóstico é só uma AJUDA de triagem: o
// campo real "Alvo (praga/doença)" continua sendo escolhido pelo usuário no
// dropdown, nunca preenchido sozinho pela IA.
class PragaFotoViewModel(app: Application) : AndroidViewModel(app) {
    private val configRepository = ConfigRepository(app)
    private val recordRepository = RecordRepository(app)
    private val uploadRepository = PragaUploadRepository(app)
    private val iaRepository = PragaIaRepository(app)

    var fazendas = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var safras = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var alvos = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var colaboradores = mutableStateOf<List<LookupEntity>>(emptyList())
        private set

    var fazenda = mutableStateOf<String?>(null)
        private set
    var safra = mutableStateOf<String?>(null)
        private set
    var alvo = mutableStateOf<String?>(null)
        private set
    var responsavel = mutableStateOf<String?>(null)
        private set
    var observacoes = mutableStateOf("")
        private set

    var fotoUrl = mutableStateOf<String?>(null)
        private set
    var diagnosticoTexto = mutableStateOf<String?>(null)
        private set
    var diagnosticoStatus = mutableStateOf<String?>(null)
        private set
    var mensagemFoto = mutableStateOf<String?>(null)
        private set
    var enviandoFoto = mutableStateOf(false)
        private set
    var saving = mutableStateOf(false)
        private set
    var resultMessage = mutableStateOf<String?>(null)
        private set
    var savedOk = mutableStateOf(false)
        private set
    var copiando = mutableStateOf(false)
        private set

    // GPS na captura de pragas -- pedido do usuário (gap analysis, eixo
    // Campo/Precisão), 10ª exceção de schema (Praga.latitude/longitude).
    // Capturado best-effort (LocationManager nativo, getLastKnownLocation)
    // no mesmo instante da foto -- se a permissão for negada ou não houver
    // fix recente, segue sem coordenada, sem bloquear o registro.
    var latitude = mutableStateOf<Double?>(null)
        private set
    var longitude = mutableStateOf<Double?>(null)
        private set
    // v451 (mockup aprovado, item 3) -- talhão onde o GPS caiu (KML/KMZ cadastrado).
    var talhaoGps = mutableStateOf<String?>(null)
        private set

    private fun buscarTalhaoGps(context: Context) {
        val lat = latitude.value ?: return
        val lng = longitude.value ?: return
        viewModelScope.launch {
            val talhoes = com.bragro.mobile.data.repo.FieldviewRepository(context.applicationContext).fetch()?.boundaries ?: return@launch
            talhaoGps.value = com.bragro.mobile.ui.util.FotoGps.talhaoDoPonto(talhoes, lat, lng)?.talhao
        }
    }

    fun capturarLocalizacao(context: Context) {
        try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager ?: return
            for (provider in listOf(android.location.LocationManager.GPS_PROVIDER, android.location.LocationManager.NETWORK_PROVIDER)) {
                if (!lm.isProviderEnabled(provider)) continue
                val loc = lm.getLastKnownLocation(provider) ?: continue
                latitude.value = loc.latitude
                longitude.value = loc.longitude
                return
            }
        } catch (e: SecurityException) {
            // Permissão negada -- segue sem coordenada, comportamento normal.
        } catch (e: Exception) {
            AppLog.e("PragaFotoScreen", "Falha ao capturar localização da ocorrência", e)
        }
    }

    init {
        viewModelScope.launch {
            fazendas.value = configRepository.lookupsByCategory("locais")
            safras.value = configRepository.lookupsByCategory("safras")
            alvos.value = configRepository.lookupsByCategory("pragas_alvo")
            colaboradores.value = configRepository.lookupsByCategory("colaboradores")
        }
    }

    fun setFazenda(v: String) { fazenda.value = v }
    fun setSafra(v: String) { safra.value = v }
    fun setAlvo(v: String) { alvo.value = v }
    fun setResponsavel(v: String) { responsavel.value = v }
    fun setObservacoes(v: String) { observacoes.value = v }

    /** Ícone "Copiar" no topo (gap encontrado em auditoria de paridade,
     * pedido do usuário) -- mesmo padrão de RomaneioQuickScreen.kt: só copia
     * Alvo/Fazenda/Safra/Responsável do último monitoramento, já que essas
     * costumam se repetir. Foto e diagnóstico da IA nunca são copiados --
     * cada ocorrência precisa da própria foto tirada na hora. */
    fun preencherComUltimo() {
        viewModelScope.launch {
            copiando.value = true
            val last = recordRepository.mostRecent("pragas")
            copiando.value = false
            if (last == null) {
                mensagemFoto.value = "Nenhum monitoramento lançado ainda para copiar."
                return@launch
            }
            last["alvo"]?.let { alvo.value = it }
            last["fazenda"]?.let { fazenda.value = it }
            last["safra"]?.let { safra.value = it }
            last["responsavel"]?.let { responsavel.value = it }
        }
    }

    fun onPhotoCancelled() {
        mensagemFoto.value = "Nenhuma foto. Tire a foto ou escolha o Alvo."
    }

    fun onCameraLaunchFailed() {
        mensagemFoto.value = "Câmera indisponível. Escolha o Alvo."
    }

    /** Mesma sequência de RomaneioQuickViewModel.onPhotoTaken: comprime,
     * sobe pro Storage e SÓ ENTÃO chama a IA (precisa da URL pública já
     * publicada pro servidor conseguir baixar a foto e mandar pro modelo de
     * visão). Nunca bloqueia o registro se qualquer etapa falhar. */
    fun onPhotoTaken(context: Context, uri: Uri) {
        enviandoFoto.value = true
        mensagemFoto.value = null
        diagnosticoTexto.value = null
        diagnosticoStatus.value = null
        capturarLocalizacao(context)
        viewModelScope.launch {
            val bytes = compressPhoto(context, uri)
            if (bytes == null) {
                enviandoFoto.value = false
                mensagemFoto.value = "Falha na foto. Tente de novo ou escolha o Alvo."
                return@launch
            }
            buscarTalhaoGps(context)
            // v451 -- data, hora e posição gravadas dentro da foto.
            val url = uploadRepository.uploadFoto(com.bragro.mobile.ui.util.FotoGps.comGps(context, bytes, latitude.value, longitude.value))
            if (url == null) {
                enviandoFoto.value = false
                mensagemFoto.value = "Sem conexão. Escolha o Alvo."
                return@launch
            }
            fotoUrl.value = url

            val resultado = iaRepository.diagnosticar(url)
            enviandoFoto.value = false
            if (resultado == null) {
                mensagemFoto.value = "Sem conexão para o diagnóstico. Escolha o Alvo."
                return@launch
            }
            diagnosticoStatus.value = resultado.status
            if (resultado.ok && resultado.diagnostico != null) {
                diagnosticoTexto.value = resultado.diagnostico
            } else {
                mensagemFoto.value = resultado.mensagem ?: resultado.error ?: "Falha no diagnóstico automático."
            }
        }
    }

    /** Mesma ideia de comprimirFoto() do site/RomaneioQuickScreen.kt:
     * redimensiona pro maior lado não passar de 1600px e reexporta em JPEG
     * qualidade 0.75 -- suficiente pra IA de visão analisar sem gastar
     * banda/dados no campo. */
    private fun compressPhoto(context: Context, uri: Uri): ByteArray? {
        return try {
            val original = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
            val rotated = applyExifRotation(context, uri, original)
            val maxLado = 1600
            val escala = minOf(1f, maxLado.toFloat() / maxOf(rotated.width, rotated.height))
            val largura = (rotated.width * escala).toInt().coerceAtLeast(1)
            val altura = (rotated.height * escala).toInt().coerceAtLeast(1)
            val redimensionada = Bitmap.createScaledBitmap(rotated, largura, altura, true)
            val out = ByteArrayOutputStream()
            redimensionada.compress(Bitmap.CompressFormat.JPEG, 75, out)
            out.toByteArray()
        } catch (e: Exception) {
            AppLog.e("PragaFotoScreen", "Falha ao comprimir/redimensionar foto da praga antes do upload", e)
            null
        }
    }

    private fun applyExifRotation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        return try {
            val exif = context.contentResolver.openInputStream(uri)?.use { ExifInterface(it) } ?: return bitmap
            val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees == 0f) return bitmap
            val matrix = Matrix().apply { postRotate(degrees) }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            AppLog.e("PragaFotoScreen", "Falha ao ler EXIF/rotacionar foto da praga -- mantendo bitmap original", e)
            bitmap
        }
    }

    fun submit() {
        if (alvo.value.isNullOrBlank()) {
            resultMessage.value = "Escolha o Alvo (praga/doença) antes de lançar."
            return
        }
        saving.value = true
        resultMessage.value = null
        viewModelScope.launch {
            val hoje = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
            val fields = mutableMapOf(
                "data" to hoje,
                "alvo" to (alvo.value ?: ""),
            )
            safra.value?.let { fields["safra"] = it }
            fazenda.value?.let { fields["fazenda"] = it }
            responsavel.value?.let { fields["responsavel"] = it }
            if (observacoes.value.isNotBlank()) fields["observacoes"] = observacoes.value
            fotoUrl.value?.let { fields["fotoUrl"] = it }
            diagnosticoTexto.value?.let { fields["diagnosticoIa"] = it }
            diagnosticoStatus.value?.let { fields["diagnosticoStatus"] = it }
            latitude.value?.let { fields["latitude"] = it.toString() }
            longitude.value?.let { fields["longitude"] = it.toString() }
            talhaoGps.value?.let { fields["talhao"] = it }

            when (val result = recordRepository.createRecord("pragas", fields)) {
                is SaveResult.SavedOnline -> {
                    resultMessage.value = "Ocorrência de praga/doença lançada."
                    savedOk.value = true
                }
                is SaveResult.SavedOffline -> {
                    resultMessage.value = "Salvo no aparelho. Envia com internet."
                    savedOk.value = true
                }
                is SaveResult.Failure -> {
                    resultMessage.value = result.message
                }
            }
            saving.value = false
        }
    }

    fun reset() {
        fazenda.value = null
        safra.value = null
        alvo.value = null
        responsavel.value = null
        observacoes.value = ""
        fotoUrl.value = null
        diagnosticoTexto.value = null
        diagnosticoStatus.value = null
        mensagemFoto.value = null
        resultMessage.value = null
        savedOk.value = false
        latitude.value = null
        longitude.value = null
        talhaoGps.value = null
    }
}

@Composable
private fun LookupDropdown(label: String, value: String?, options: List<LookupEntity>, onSelect: (String) -> Unit) {
    SearchableDropdownField(
        value = value ?: "",
        label = label,
        options = remember(options) { options.map { it.value to it.label } },
        onSelect = onSelect,
        placeholder = "Selecione",
        emptyOptionLabel = null,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PragaFotoScreen(onBack: () -> Unit, viewModel: PragaFotoViewModel = viewModel()) {
    val context = LocalContext.current
    val fazenda by viewModel.fazenda
    val safra by viewModel.safra
    val alvo by viewModel.alvo
    val responsavel by viewModel.responsavel
    val observacoes by viewModel.observacoes
    val fazendas by viewModel.fazendas
    val safras by viewModel.safras
    val alvos by viewModel.alvos
    val colaboradores by viewModel.colaboradores
    val fotoUrl by viewModel.fotoUrl
    val diagnosticoTexto by viewModel.diagnosticoTexto
    val mensagemFoto by viewModel.mensagemFoto
    val enviandoFoto by viewModel.enviandoFoto
    val saving by viewModel.saving
    val resultMessage by viewModel.resultMessage
    val savedOk by viewModel.savedOk
    val copiando by viewModel.copiando
    val latitude by viewModel.latitude
    val longitude by viewModel.longitude

    // Pede a permissão de localização assim que a tela abre (best-effort --
    // se o usuário negar, capturarLocalizacao() no ViewModel simplesmente
    // não preenche nada, sem bloquear o fluxo). Pedido do usuário (gap
    // analysis: "GPS na captura de pragas").
    val locationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        locationPermissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
    }

    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = pendingPhotoUri
        if (success && uri != null) {
            viewModel.onPhotoTaken(context, uri)
        } else if (!success) {
            viewModel.onPhotoCancelled()
        }
    }

    fun launchCamera() {
        // "Continuo sem acesso... há como forçar a abertura" (3ª reclamação):
        // confere ANTES se existe algum app no aparelho capaz de responder ao
        // Intent de captura -- em aparelho/ROM sem nenhum app de câmera
        // (emulador sem câmera configurada, por exemplo) o launch() falhava
        // em silêncio, sintoma idêntico a "não abre nada".
        if (!com.bragro.mobile.ui.domain.temAppDeCameraDisponivel(context)) {
            com.bragro.mobile.ui.domain.avisarSemAppDeCamera(context)
            viewModel.onCameraLaunchFailed()
            return
        }
        try {
            val file = File(File(context.cacheDir, "pragas").apply { mkdirs() }, "praga_${System.currentTimeMillis()}.jpg")
            // createNewFile() ANTES de gerar o Uri -- mesma incompatibilidade
            // de fabricante (Xiaomi/MIUI, Samsung) documentada em
            // RomaneioQuickScreen.kt.
            file.createNewFile()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            pendingPhotoUri = uri
            takePicture.launch(uri)
        } catch (e: Exception) {
            AppLog.e("PragaFotoScreen", "Falha ao abrir a câmera pra foto de diagnóstico de praga", e)
            viewModel.onCameraLaunchFailed()
        }
    }
    // Ícone de câmera não abria em alguns aparelhos -- o app nunca pedia a
    // permissão CAMERA em tempo de execução, e vários apps de câmera de
    // fabricante (Xiaomi/MIUI, Samsung) recusam SILENCIOSAMENTE o Intent
    // implícito quando ela não está concedida. Pede a permissão antes.
    // "Continuo sem acesso a câmera e leitor QR" (2ª reclamação -- a correção
    // anterior só avisava, não resolvia): uma vez que o Android nega CAMERA
    // permanentemente, `shouldShowRequestPermissionRationale` vira false e
    // pedir de novo não mostra diálogo nenhum. Detecta e oferece Configurações.
    var cameraPermanentementeNegada by remember { mutableStateOf(false) }
    // "há como forçar a abertura" (3ª reclamação) -- detecta a negação
    // permanente já na ABERTURA da tela, em vez de só depois de um 1º toque
    // morto no botão (ver isCameraPermanentementeNegada, CameraPermissionUtils.kt).
    androidx.compose.runtime.LaunchedEffect(Unit) {
        cameraPermanentementeNegada = com.bragro.mobile.ui.domain.isCameraPermanentementeNegada(context)
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
        if (concedida) {
            cameraPermanentementeNegada = false
            launchCamera()
        } else {
            val activity = context as? android.app.Activity
            cameraPermanentementeNegada = activity != null &&
                !androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
            viewModel.onCameraLaunchFailed()
        }
    }
    fun launchCameraComPermissao() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            cameraPermanentementeNegada = false
            launchCamera()
        } else if (cameraPermanentementeNegada) {
            com.bragro.mobile.ui.domain.openAppSettings(context)
        } else {
            com.bragro.mobile.ui.domain.marcarCameraPermissaoJaPedida(context)
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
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
                        // v274 (mockup v329) -- sem ícone ao lado do título.

                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text("Diagnóstico", color = MaterialTheme.colorScheme.onSurface) // v284 (mockup v356 item 12)
                            com.bragro.mobile.ui.theme.DicaInfo("Fotografe e confirme o Alvo.") // v285 (mockup v359 item 10) -- ⓘ ao lado do título
                        }
                    }
                
                    }
                } },
                // Ícone Copiar no canto superior direito -- gap encontrado em
                // auditoria de paridade, mesmo padrão de RomaneioQuickScreen.kt.
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    // v283 (mockup v355 item 12) -- ⓘ, câmera e copiar na linha do título.
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            androidx.compose.material3.IconButton(onClick = { launchCameraComPermissao() }, enabled = !enviandoFoto, modifier = Modifier.size(40.dp)) {
                                if (enviandoFoto) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                else com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.domain.IconeFotoIA, contentDescription = if (fotoUrl != null) "Trocar foto" else "Tirar foto da praga/doença", tint = MaterialTheme.colorScheme.onSurface, size = 24.dp)
                            }
                            androidx.compose.material3.IconButton(onClick = { if (!copiando) viewModel.preencherComUltimo() }, modifier = Modifier.size(40.dp)) {
                                if (copiando) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                else com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.ContentCopy, contentDescription = "Copiar último", tint = MaterialTheme.colorScheme.onSurface, size = 24.dp)
                            }
                        }
                    }
                    com.bragro.mobile.ui.domain.SalvarTopo(onClick = { viewModel.submit() }, enabled = !savedOk, loading = saving, descricao = "Lançar")
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        com.bragro.mobile.ui.domain.HomeNavButton()
                    }
                } },
            )
        },
    ) { padding0 ->
        // v19 -- ícones do cabeçalho movidos para a faixa Ações.
        Column(Modifier.fillMaxSize().padding(padding0)) {
            val padding = PaddingValues(0.dp)
            Box(Modifier.fillMaxWidth().weight(1f)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp), // v219 -- margens nas janelas
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (mensagemFoto != null) {
                        Text(mensagemFoto ?: "", style = MaterialTheme.typography.labelSmall)
                    }
                    if (cameraPermanentementeNegada) {
                        Text(
                            "Câmera bloqueada. Toque abaixo para liberar.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        TextButton(onClick = { com.bragro.mobile.ui.domain.openAppSettings(context) }) {
                            Text("Abrir Configurações do app")
                        }
                    }
                    if (latitude != null && longitude != null) {
                        Text(
                            "📍 Localização capturada (${"%.5f".format(latitude)}, ${"%.5f".format(longitude)})",
                            style = MaterialTheme.typography.labelSmall,
                        )
                        val talhaoGps by viewModel.talhaoGps
                        if (talhaoGps != null) {
                            Text(
                                "Talhão pelo GPS: $talhaoGps ✓",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
            if (diagnosticoTexto != null) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Diagnóstico da IA", style = MaterialTheme.typography.labelLarge)
                            Text(diagnosticoTexto ?: "", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Só triagem. Confira e escolha o Alvo.",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
            item {
                LookupDropdown("Alvo (praga/doença) *", alvo, alvos) { viewModel.setAlvo(it) }
            }
            item {
                LookupDropdown("Fazenda (opcional)", fazenda, fazendas) { viewModel.setFazenda(it) }
            }
            item {
                LookupDropdown("Safra (opcional)", safra, safras) { viewModel.setSafra(it) }
            }
            item {
                LookupDropdown("Responsável (opcional)", responsavel, colaboradores) { viewModel.setResponsavel(it) }
            }
            item {
                OutlinedTextField(
                    value = observacoes,
                    onValueChange = { viewModel.setObservacoes(it) },
                    label = { Text("Observações (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
            }
            if (resultMessage != null) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(resultMessage ?: "")
                            if (savedOk) {
                                Button(onClick = { viewModel.reset() }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                                    Text("Lançar outra ocorrência")
                                }
                            }
                        }
                    }
                }
            }
            // v1.6.59 -- botão do final virou ✓ na linha do título.
        }
    }
        }
    }
}

package com.bragro.mobile.ui.romaneio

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ContentCopy
import com.bragro.mobile.ui.theme.Button
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.material3.CircularProgressIndicator
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import com.bragro.mobile.data.repo.RecordRepository
import com.bragro.mobile.data.repo.RomaneioUploadRepository
import com.bragro.mobile.data.repo.SaveResult
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

// Fase 2 do app nativo (Task #42): "Romaneio rapido" -- mesmo espirito do
// componente QuickRomaneioButton do site (components/domain/
// quick-romaneio-button.tsx): so o essencial (numero, peso bruto, tara) pra
// lancar direto na balanca; os campos calculados (liquido, desconto por
// umidade/impureza, sacas, tonelada) saem sozinhos no SERVIDOR
// (computeRomaneioFields, ver lib/services/romaneios.ts) quando o
// lancamento sincroniza -- nao recalculados aqui. A foto do ticket sobe pro
// MESMO bucket do Supabase Storage que o site ja usa (RomaneioUploadRepository).
// A diferenca em relacao ao site: o site tem a ESTRUTURA de OCR pronta mas
// nenhum provedor configurado (sempre "NAO_CONFIGURADO"); aqui a leitura
// roda de verdade, 100% no aparelho, via ML Kit (RomaneioOcrParser) -- sem
// custo de servidor e funcionando ate offline (o unico passo que precisa de
// rede e o upload da foto/lancamento em si).
class RomaneioQuickViewModel(app: Application) : AndroidViewModel(app) {
    private val configRepository = ConfigRepository(app)
    private val recordRepository = RecordRepository(app)
    private val uploadRepository = RomaneioUploadRepository(app)

    var frotas = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var colaboradores = mutableStateOf<List<LookupEntity>>(emptyList())
        private set

    var noRomaneio = mutableStateOf("")
        private set
    var pesoBrutoKg = mutableStateOf("")
        private set
    var taraKg = mutableStateOf("")
        private set
    var umidade = mutableStateOf("")
        private set
    var impureza = mutableStateOf("")
        private set
    var frotaVeiculo = mutableStateOf<String?>(null)
        private set
    var responsavel = mutableStateOf<String?>(null)
        private set
    var fotoTicketUrl = mutableStateOf<String?>(null)
        private set
    var ocrMensagem = mutableStateOf<String?>(null)
        private set
    var uploadingFoto = mutableStateOf(false)
        private set
    var saving = mutableStateOf(false)
        private set
    var resultMessage = mutableStateOf<String?>(null)
        private set
    var savedOk = mutableStateOf(false)
        private set
    var copiando = mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            frotas.value = configRepository.lookupsByCategory("frotas")
            colaboradores.value = configRepository.lookupsByCategory("colaboradores")
        }
    }

    fun setNoRomaneio(v: String) { noRomaneio.value = v }
    fun setPesoBruto(v: String) { pesoBrutoKg.value = v }
    fun setTara(v: String) { taraKg.value = v }
    fun setUmidade(v: String) { umidade.value = v }
    fun setImpureza(v: String) { impureza.value = v }
    fun setFrota(v: String) { frotaVeiculo.value = v }
    fun setResponsavel(v: String) { responsavel.value = v }

    /** Usuario cancelou a foto ou o aparelho nao tem app de Camera
     * disponivel -- a foto e so opcional, entao isso nunca bloqueia o
     * lancamento, so avisa o motivo em vez de nao acontecer nada visivel. */
    fun onPhotoCancelled() {
        ocrMensagem.value = "Nenhuma foto. Lance sem foto ou tente de novo."
    }

    /** Chamado pela tela quando launchCamera() falha ao abrir a câmera
     * (ActivityNotFoundException/SecurityException etc. -- ver comentário
     * completo em launchCamera() abaixo). */
    fun onCameraLaunchFailed() {
        ocrMensagem.value = "Câmera indisponível. Lance sem foto."
    }

    /** Chamado depois que a foto ja foi tirada e salva no Uri temporario
     * (content://...fileprovider): roda o OCR local (ML Kit) pra
     * pre-preencher os campos, comprime a imagem e sobe pro Storage. Nunca
     * bloqueia o lancamento se qualquer uma dessas etapas falhar. */
    fun onPhotoTaken(context: Context, uri: Uri) {
        uploadingFoto.value = true
        ocrMensagem.value = null
        viewModelScope.launch {
            val camposLidos = runOcr(context, uri)
            if (camposLidos.isNotEmpty()) {
                camposLidos["pesoBrutoKg"]?.let { pesoBrutoKg.value = it }
                camposLidos["taraKg"]?.let { taraKg.value = it }
                camposLidos["umidade"]?.let { umidade.value = it }
                camposLidos["impureza"]?.let { impureza.value = it }
                camposLidos["noRomaneio"]?.let { if (noRomaneio.value.isBlank()) noRomaneio.value = it }
                ocrMensagem.value = "Pré-preenchido. Confira antes de lançar."
            } else {
                ocrMensagem.value = "Não deu para ler o ticket. Preencha à mão."
            }

            val bytes = compressPhoto(context, uri)
            if (bytes != null) {
                // v451 (mockup aprovado, item 3) -- data, hora e posição gravadas na foto do ticket.
                val pos = com.bragro.mobile.ui.util.FotoGps.posicao(context)
                val url = uploadRepository.uploadTicketPhoto(com.bragro.mobile.ui.util.FotoGps.comGps(context, bytes, pos?.latitude, pos?.longitude))
                if (url != null) {
                    fotoTicketUrl.value = url
                } else if (ocrMensagem.value?.startsWith("Campos") != true) {
                    ocrMensagem.value = "Sem conexão: segue sem foto."
                }
            }
            uploadingFoto.value = false
        }
    }

    private suspend fun runOcr(context: Context, uri: Uri): Map<String, String> {
        return try {
            val image = InputImage.fromFilePath(context, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            val result = recognizer.process(image).await()
            RomaneioOcrParser.parse(result.text)
        } catch (e: Exception) {
            AppLog.e("RomaneioQuickScreen", "Falha ao rodar OCR (ML Kit) na foto do ticket do Romaneio Rápido", e)
            emptyMap()
        }
    }

    /** Mesma ideia de comprimirFoto() no site (quick-romaneio-button.tsx):
     * redimensiona pro maior lado nao passar de 1600px e reexporta em JPEG
     * qualidade 0.75 -- a foto so precisa ser legivel o bastante pra
     * conferencia/OCR, nao pra imprimir em alta resolucao, e a conexao no
     * campo costuma ser fraca. */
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
            AppLog.e("RomaneioQuickScreen", "Falha ao comprimir/redimensionar foto do ticket antes do upload", e)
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
            AppLog.e("RomaneioQuickScreen", "Falha ao ler EXIF/rotacionar foto do ticket -- mantendo bitmap original", e)
            bitmap
        }
    }

    fun submit() {
        if (noRomaneio.value.isBlank() || pesoBrutoKg.value.isBlank() || taraKg.value.isBlank()) {
            resultMessage.value = "Preencha Nº Romaneio, Peso Bruto e Tara."
            return
        }
        saving.value = true
        resultMessage.value = null
        viewModelScope.launch {
            val hoje = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
            val fields = mutableMapOf(
                "data" to hoje,
                "noRomaneio" to noRomaneio.value,
                "pesoBrutoKg" to pesoBrutoKg.value,
                "taraKg" to taraKg.value,
            )
            if (umidade.value.isNotBlank()) fields["umidade"] = umidade.value
            if (impureza.value.isNotBlank()) fields["impureza"] = impureza.value
            frotaVeiculo.value?.let { fields["frotaVeiculo"] = it }
            responsavel.value?.let { fields["responsavel"] = it }
            fotoTicketUrl.value?.let {
                fields["fotoTicketUrl"] = it
                // Ao contrario do site (sempre "NAO_CONFIGURADO"), aqui a
                // leitura de fato rodou no aparelho -- "OK" quando algum
                // campo saiu do OCR, "SEM_LEITURA" quando so a foto ficou
                // salva pra conferencia manual (mesmo texto livre do site,
                // so que refletindo o que realmente aconteceu).
                fields["ocrStatus"] = if (ocrMensagem.value?.startsWith("Campos") == true) "OK" else "SEM_LEITURA"
            }

            when (val result = recordRepository.createRecord("romaneios", fields)) {
                is SaveResult.SavedOnline -> {
                    resultMessage.value = "Romaneio lançado."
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

    /** Ícone "Copiar" no topo (pedido do usuário, mesmo padrão já usado em
     * Cotações/Pedidos -- ver preencherComUltimo em CotacaoMultiItemScreen.kt):
     * traz Frota/Veículo, Responsável, Umidade e Impureza do último romaneio
     * lançado, já que essas costumam se repetir de carga em carga na mesma
     * rota/dia. Nº Romaneio, Peso Bruto e Tara ficam de fora de propósito --
     * são específicos de cada carga e não devem ser copiados (evita
     * duplicar um número de romaneio ou levar um peso errado adiante). */
    fun preencherComUltimo() {
        viewModelScope.launch {
            copiando.value = true
            val last = recordRepository.mostRecent("romaneios")
            copiando.value = false
            if (last == null) {
                resultMessage.value = "Nenhum romaneio lançado ainda para copiar."
                return@launch
            }
            last["frotaVeiculo"]?.let { frotaVeiculo.value = it }
            last["responsavel"]?.let { responsavel.value = it }
            last["umidade"]?.let { umidade.value = it }
            last["impureza"]?.let { impureza.value = it }
            resultMessage.value = null
        }
    }

    fun reset() {
        noRomaneio.value = ""
        pesoBrutoKg.value = ""
        taraKg.value = ""
        umidade.value = ""
        impureza.value = ""
        frotaVeiculo.value = null
        responsavel.value = null
        fotoTicketUrl.value = null
        ocrMensagem.value = null
        resultMessage.value = null
        savedOk.value = false
    }
}

@Composable
private fun LookupDropdown(label: String, value: String?, options: List<LookupEntity>, onSelect: (String) -> Unit) {
    SearchableDropdownField(
        value = value ?: "",
        label = label,
        options = remember(options) { options.map { it.value to it.label } },
        onSelect = onSelect,
        placeholder = "Selecione (opcional)",
        emptyOptionLabel = null,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RomaneioQuickScreen(onBack: () -> Unit, viewModel: RomaneioQuickViewModel = viewModel()) {
    val context = LocalContext.current
    val noRomaneio by viewModel.noRomaneio
    val pesoBrutoKg by viewModel.pesoBrutoKg
    val taraKg by viewModel.taraKg
    val umidade by viewModel.umidade
    val impureza by viewModel.impureza
    val frotaVeiculo by viewModel.frotaVeiculo
    val responsavel by viewModel.responsavel
    val frotas by viewModel.frotas
    val colaboradores by viewModel.colaboradores
    val fotoTicketUrl by viewModel.fotoTicketUrl
    val ocrMensagem by viewModel.ocrMensagem
    val uploadingFoto by viewModel.uploadingFoto
    val saving by viewModel.saving
    val resultMessage by viewModel.resultMessage
    val savedOk by viewModel.savedOk
    val copiando by viewModel.copiando

    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = pendingPhotoUri
        if (success && uri != null) {
            viewModel.onPhotoTaken(context, uri)
        } else if (!success) {
            // Fase 3: antes ficava mudo quando o usuario cancelava a foto ou
            // o aparelho nao tinha app de Camera -- agora avisa, em vez de
            // parecer que travou.
            viewModel.onPhotoCancelled()
        }
    }

    fun launchCamera() {
        // "Continuo sem acesso... há como forçar a abertura" (3ª reclamação):
        // confere ANTES se existe algum app no aparelho capaz de responder ao
        // Intent de captura -- sem isso o launch() falhava em silêncio em
        // aparelho/ROM sem nenhum app de câmera, sintoma idêntico a "não abre
        // nada" (ver temAppDeCameraDisponivel, CameraPermissionUtils.kt).
        if (!com.bragro.mobile.ui.domain.temAppDeCameraDisponivel(context)) {
            com.bragro.mobile.ui.domain.avisarSemAppDeCamera(context)
            viewModel.onCameraLaunchFailed()
            return
        }
        try {
            val file = File(File(context.cacheDir, "romaneio").apply { mkdirs() }, "ticket_${System.currentTimeMillis()}.jpg")
            // createNewFile() ANTES de gerar o Uri -- alguns apps de Camera
            // de fabricante (Xiaomi/MIUI, Samsung) falham em abrir/travam se
            // o arquivo de destino ainda nao existir fisicamente no disco,
            // mesmo com a pasta ja criada. Criar o arquivo vazio primeiro
            // evita essa incompatibilidade sem custo nenhum (o app de
            // Camera sobrescreve o conteudo normalmente).
            file.createNewFile()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            pendingPhotoUri = uri
            takePicture.launch(uri)
        } catch (e: Exception) {
            // Bug relatado pelo usuario: "botao de tirar foto nao abre a
            // camera, o app fecha". Sem esse try/catch, qualquer falha aqui
            // (ActivityNotFoundException se nenhum app de Camera resolver o
            // Intent, SecurityException de permissao do FileProvider, etc.)
            // derrubava o app inteiro. Agora so avisa e deixa lancar sem
            // foto -- mesmo espirito de onPhotoCancelled() acima (a foto e
            // sempre opcional).
            AppLog.e("RomaneioQuickScreen", "Falha ao abrir a camera pra foto do ticket do Romaneio Rapido", e)
            viewModel.onCameraLaunchFailed()
        }
    }
    // Bug relatado pelo usuario ("câmera não abre pra tirar foto do
    // ticket"): o app nunca pedia a permissão CAMERA em tempo de execução, e
    // vários apps de câmera de fabricante (Xiaomi/MIUI, Samsung) recusam
    // SILENCIOSAMENTE o Intent implícito quando ela não está concedida (sem
    // erro, sem crash -- só não acontece nada ao tocar no botão, o que
    // parece "não abre"). Pede a permissão antes de abrir a câmera.
    // "Continuo sem acesso a câmera e leitor QR" (2ª reclamação -- a correção
    // anterior só avisava, não resolvia): uma vez que o Android nega CAMERA
    // permanentemente, `shouldShowRequestPermissionRationale` vira false e
    // pedir de novo não mostra diálogo nenhum. Detecta e oferece Configurações.
    var cameraPermanentementeNegada by remember { mutableStateOf(false) }
    // "há como forçar a abertura" (3ª reclamação) -- detecta a negação
    // permanente já na ABERTURA da tela, em vez de só depois de um 1º toque
    // morto no botão.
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
                        // v285 (mockup v359 item 11) -- a frase virou ⓘ ao lado do título.
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text("Romaneio rápido", color = MaterialTheme.colorScheme.onSurface, maxLines = 1, softWrap = false, fontSize = androidx.compose.ui.unit.TextUnit(19f, androidx.compose.ui.unit.TextUnitType.Sp)) // v470 (mockup v499, item 3) -- numa linha só
                            com.bragro.mobile.ui.theme.DicaInfo("Data e cálculos saem sozinhos.")
                        }
                    }
                
                    }
                } },
                // Ícone Copiar no canto superior direito -- pedido do
                // usuário, mesmo padrão de "copiar último registro" já
                // aplicado em Cotações/Pedidos (ver preencherComUltimo
                // acima no ViewModel).
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    // v285 (mockup v359 item 11) -- câmera e copiar subiram para a linha do topo.
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            androidx.compose.material3.IconButton(onClick = { if (!uploadingFoto) launchCameraComPermissao() }, modifier = Modifier.size(40.dp)) {
                                if (uploadingFoto) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                else com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.domain.IconeFotoIA, contentDescription = if (fotoTicketUrl != null) "Trocar foto do ticket" else "Tirar foto do ticket (opcional)", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
                            }
                            androidx.compose.material3.IconButton(onClick = { if (!copiando) viewModel.preencherComUltimo() }, modifier = Modifier.size(40.dp)) {
                                if (copiando) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                else com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.ContentCopy, contentDescription = "Copiar último", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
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
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp), // v470 -- margens maiores
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (ocrMensagem != null) {
                        Text(ocrMensagem ?: "", style = MaterialTheme.typography.labelSmall)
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
                }
            }
            item {
                OutlinedTextField(
                    value = noRomaneio,
                    onValueChange = { viewModel.setNoRomaneio(it) },
                    label = { Text("Nº Romaneio *") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pesoBrutoKg,
                        onValueChange = { viewModel.setPesoBruto(it) },
                        label = { Text("Peso Bruto (kg) *") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = appFieldColors(),
                    )
                    OutlinedTextField(
                        value = taraKg,
                        onValueChange = { viewModel.setTara(it) },
                        label = { Text("Tara (kg) *") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = appFieldColors(),
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = umidade,
                        onValueChange = { viewModel.setUmidade(it) },
                        label = { Text("Umidade (%)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = appFieldColors(),
                    )
                    OutlinedTextField(
                        value = impureza,
                        onValueChange = { viewModel.setImpureza(it) },
                        label = { Text("Impureza (%)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = appFieldColors(),
                    )
                }
            }
            item {
                LookupDropdown("Frota/Veículo (opcional)", frotaVeiculo, frotas) { viewModel.setFrota(it) }
            }
            item {
                LookupDropdown("Responsável (opcional)", responsavel, colaboradores) { viewModel.setResponsavel(it) }
            }
            if (resultMessage != null) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(resultMessage ?: "")
                            if (savedOk) {
                                Button(onClick = { viewModel.reset() }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                                    Text("Lançar outro romaneio")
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

package com.bragro.mobile.ui.domain

import androidx.compose.material.icons.outlined.Settings
import androidx.compose.foundation.verticalScroll
import android.app.Application
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.QrCodeScanner
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import com.bragro.mobile.ui.theme.Button
import androidx.compose.material3.CircularProgressIndicator
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TextButton
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.AppLog
import com.bragro.mobile.data.local.LookupEntity
import com.bragro.mobile.data.repo.ConfigRepository
import com.bragro.mobile.data.repo.FrotaRegistradasRepository
import com.bragro.mobile.data.repo.RecordRepository
import com.bragro.mobile.data.repo.SaveResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ITENS_COMBUSTIVEL = listOf("DIESEL S10", "DIESEL S500", "ETANOL", "GASOLINA", "ARLA 32")

class QuickAbastecimentoViewModel(app: Application) : AndroidViewModel(app) {
    private val configRepository = ConfigRepository(app)
    private val recordRepository = RecordRepository(app)
    private val frotaRegistradasRepository = FrotaRegistradasRepository(app)

    var frotas = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    // Nomes de frota REALMENTE registrados (pelo menos um registro em
    // FrotaRegistro) -- usado SÓ pra validar o QR escaneado (pedido do
    // usuário: "aceitar apenas dados para o qr que venha da base de
    // dados"), consistente com o mesmo filtro aplicado na geração dos QR
    // Codes (FrotaQrScreen.kt). O dropdown "Máquina/Frota" continua com o
    // catálogo completo (frotas acima) -- só a checagem do QR fica mais
    // restrita. null = ainda não carregou/falhou -> cai pro catálogo
    // completo (frotas.value) como fallback, nunca bloqueia o uso offline.
    private var frotasRegistradas: List<String>? = null
    var locais = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var colaboradores = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var saving = mutableStateOf(false)
        private set
    var qrMensagem = mutableStateOf<String?>(null)
        private set
    var lendoQr = mutableStateOf(false)
        private set

    var frota by mutableStateOf("")
    var item by mutableStateOf(ITENS_COMBUSTIVEL[0])
    var local by mutableStateOf("")
    var qtd by mutableStateOf("")
    var unitario by mutableStateOf("")
    var horimetro by mutableStateOf("")
    var responsavel by mutableStateOf("")
    // v491 (plataforma v536, item 11) -- Data, Unidade e Operação já vêm preenchidas (verde);
    // ao mudar, viram campo comum (cinza).
    var dataBr by mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(Date()))
    var unidade by mutableStateOf("LT")
    var operacao by mutableStateOf("ABASTECIMENTO")

    fun loadLookups() {
        viewModelScope.launch {
            frotas.value = configRepository.lookupsByCategory("frotas")
            locais.value = configRepository.lookupsByCategory("locais")
            colaboradores.value = configRepository.lookupsByCategory("colaboradores")
            frotasRegistradas = frotaRegistradasRepository.fetch()
        }
    }

    /** "Copiar último abastecimento" -- mesmo critério do site (só entre
     * registros de Frota com operacao=ABASTECIMENTO), calculado sobre os
     * registros já sincronizados no aparelho (Room), sem endpoint novo. */
    fun copyFromLastAbastecimento(onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            // Pega só o retrato ATUAL da lista (o app já sincronizou Frota
            // ao abrir a tela) -- first() encerra a coleta assim que o Room
            // devolve a primeira lista, em vez de ficar observando pra sempre.
            val records = recordRepository.observeRecords("frota").first()
            val match = records.firstOrNull { it["operacao"]?.trim()?.equals("ABASTECIMENTO", ignoreCase = true) == true }
            if (match != null) {
                frota = match["frota"] ?: frota
                item = match["item"] ?: item
                local = match["local"] ?: local
                qtd = match["qtd"] ?: qtd
                unitario = match["unitario"] ?: unitario
                horimetro = match["horimetro"] ?: horimetro
                responsavel = match["colaborador"] ?: responsavel
            }
            onDone(match != null)
        }
    }

    /** QR Code no abastecimento (Task #602) -- lê o payload "BRAGRO:FROTA:<valor>"
     * de uma FOTO (mesmo padrão "foto, não câmera ao vivo" já usado no app
     * pra Romaneio/Pragas) com o leitor próprio (LeitorQr, ZXing), e casa contra a lista
     * REAL de frotas cadastradas (parseFrotaQrPayload) -- nunca aceita um
     * valor não reconhecido. */
    fun onQrPhotoTaken(context: Context, uri: Uri) {
        lendoQr.value = true
        qrMensagem.value = null
        viewModelScope.launch {
            try {
                val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                if (bitmap == null) {
                    qrMensagem.value = "Não foi possível ler a foto do QR Code."
                    return@launch
                }
                // v78 -- leitor próprio (ZXing), fora da thread principal.
                val texto = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { LeitorQr.lerDaFoto(bitmap) }
                if (texto == null) {
                    qrMensagem.value = "Nenhum QR na foto. Tente com mais luz."
                    return@launch
                }
                aplicarTextoQrLido(texto)
            } catch (e: Exception) {
                AppLog.e("QuickAbastecimentoDialog", "Falha ao ler QR Code do abastecimento", e)
                qrMensagem.value = "Falha ao ler o QR. Tente de novo ou escolha na lista."
            } finally {
                lendoQr.value = false
            }
        }
    }

    /** "Colocar a condição de acessar o QR nativo do celular, pq existem
     * celulares mais antigos que o QR code é separado da câmera" -- quando o
     * leitor NATIVO do aparelho (câmera ao vivo, via Intent de scan) já
     * devolve o texto pronto, sem precisar passar pelo fluxo de foto+ML Kit.
     * Reaproveita a MESMA validação contra as frotas registradas usada em
     * [onQrPhotoTaken], só pulando a etapa de decodificar bitmap. */
    fun onQrTextoLidoExterno(texto: String?) {
        if (texto.isNullOrBlank()) {
            qrMensagem.value = "Nenhum QR lido. Tente de novo ou escolha na lista."
            return
        }
        lendoQr.value = true
        qrMensagem.value = null
        viewModelScope.launch {
            try {
                aplicarTextoQrLido(texto)
            } finally {
                lendoQr.value = false
            }
        }
    }

    /** v78 -- leitor ao vivo próprio: só confere se o QR é de uma frota
     * cadastrada (mesma regra de [aplicarTextoQrLido]), sem aplicar ainda. */
    fun identificarFrotaQr(texto: String): String? {
        val registradas = frotasRegistradas
        val valoresValidos = if (registradas.isNullOrEmpty()) frotas.value.map { it.value } else registradas
        return parseFrotaQrPayload(texto, valoresValidos)
    }

    fun aplicarFrotaQr(match: String) {
        frota = match
        qrMensagem.value = null
        lendoQr.value = false
    }

    private fun aplicarTextoQrLido(texto: String) {
        // Pedido do usuário: "aceitar apenas dados para o qr que
        // venha da base de dados" -- restringe a validação do QR às
        // frotas REALMENTE registradas (pelo menos um registro),
        // não ao catálogo genérico inteiro. Sem registros ainda
        // (fazenda nova) ou sem conseguir buscar (offline), cai de
        // volta pro catálogo completo -- nunca trava o uso.
        val registradas = frotasRegistradas
        val valoresValidos = if (registradas.isNullOrEmpty()) frotas.value.map { it.value } else registradas
        val match = parseFrotaQrPayload(texto, valoresValidos)
        if (match != null) {
            frota = match
            qrMensagem.value = null
        } else {
            qrMensagem.value = "QR lido, mas sem máquina cadastrada."
        }
    }

    // Bug real encontrado (usuário: "sem acesso a câmera e QR code"): quando
    // a permissão CAMERA era negada (ou a câmera falhava ao abrir), essa
    // função só zerava o spinner sem dizer nada -- parecia que o app
    // simplesmente não tinha acesso, sem explicação nem alternativa.
    /** v83 -- sem permissão de câmera não dá para ler o QR. */
    fun onPermissaoCameraNegada() {
        lendoQr.value = false
        qrMensagem.value = "Permita a câmera ou escolha na lista."
    }

    fun onQrPhotoCancelled() {
        lendoQr.value = false
        qrMensagem.value = "Nenhuma foto. Tente de novo ou escolha na lista."
    }

    fun submit(onDone: (SaveResult) -> Unit) {
        if (frota.isBlank() || qtd.isBlank()) return
        saving.value = true
        val hoje = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val fields = buildMap {
            put("entrada", brDateToIso(dataBr.trim()).takeIf { Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(it) } ?: hoje)
            put("frota", frota)
            put("operacao", operacao.trim().ifBlank { "ABASTECIMENTO" })
            put("item", item)
            put("unidade", unidade.trim().ifBlank { "LT" })
            put("qtd", qtd)
            if (unitario.isNotBlank()) put("unitario", unitario)
            if (horimetro.isNotBlank()) put("horimetro", horimetro)
            if (local.isNotBlank()) put("local", local)
            if (responsavel.isNotBlank()) put("colaborador", responsavel)
        }
        viewModelScope.launch {
            val result = recordRepository.createRecord("frota", fields)
            saving.value = false
            onDone(result)
        }
    }
}

/** Réplica de QuickAbastecimentoButton (Dialog) -- registro rápido de
 * combustível em Frota, 2-3 toques (data/unidade/operação já vêm prontos). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAbastecimentoDialog(onDismiss: () -> Unit, onSaved: () -> Unit, viewModel: QuickAbastecimentoViewModel = viewModel()) {
    LaunchedEffect(Unit) { viewModel.loadLookups() }
    val context = LocalContext.current
    val frotas by viewModel.frotas
    val locais by viewModel.locais
    val colaboradores by viewModel.colaboradores
    val saving by viewModel.saving
    val qrMensagem by viewModel.qrMensagem
    val lendoQr by viewModel.lendoQr
    var copyMessage by remember { mutableStateOf<String?>(null) }

    var pendingQrUri by remember { mutableStateOf<Uri?>(null) }
    val takeQrPicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = pendingQrUri
        if (success && uri != null) {
            viewModel.onQrPhotoTaken(context, uri)
        } else {
            viewModel.onQrPhotoCancelled()
        }
    }
    fun launchQrCamera() {
        // "Continuo sem acesso... há como forçar a abertura" (3ª reclamação):
        // confere ANTES se existe algum app no aparelho capaz de responder ao
        // Intent de captura -- sem isso o launch() falhava em silêncio em
        // aparelho/ROM sem nenhum app de câmera.
        if (!temAppDeCameraDisponivel(context)) {
            avisarSemAppDeCamera(context)
            viewModel.onQrPhotoCancelled()
            return
        }
        try {
            val file = File(File(context.cacheDir, "frota_qr").apply { mkdirs() }, "qr_${System.currentTimeMillis()}.jpg")
            // createNewFile() antes do Uri -- mesma incompatibilidade de
            // fabricante (Xiaomi/MIUI, Samsung) documentada em RomaneioQuickScreen.kt.
            file.createNewFile()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            pendingQrUri = uri
            takeQrPicture.launch(uri)
        } catch (e: Exception) {
            AppLog.e("QuickAbastecimentoDialog", "Falha ao abrir a câmera pra ler o QR Code da frota", e)
            viewModel.onQrPhotoCancelled()
        }
    }
    // Ícone de câmera/QR não abria em alguns aparelhos -- o app nunca pedia
    // a permissão CAMERA em tempo de execução, e vários apps de câmera de
    // fabricante (Xiaomi/MIUI, Samsung) recusam SILENCIOSAMENTE o Intent
    // implícito quando ela não está concedida (sem erro nenhum, só não
    // acontece nada ao tocar). Pede a permissão antes de abrir a câmera;
    // só chama launchQrCamera() depois de concedida.
    // "Continuo sem acesso a câmera e leitor QR" (2ª reclamação -- a correção
    // anterior só avisava, não resolvia): uma vez que o Android nega a
    // permissão CAMERA permanentemente, `shouldShowRequestPermissionRationale`
    // vira false e pedir de novo não mostra diálogo nenhum. Detecta esse
    // estado e manda direto pra Configurações do app.
    var cameraPermanentementeNegada by remember { mutableStateOf(false) }
    // "há como forçar a abertura" (3ª reclamação) -- detecta a negação
    // permanente já na ABERTURA do diálogo, em vez de só depois de um 1º
    // toque morto no botão.
    androidx.compose.runtime.LaunchedEffect(Unit) {
        cameraPermanentementeNegada = isCameraPermanentementeNegada(context)
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
        if (concedida) {
            cameraPermanentementeNegada = false
            launchQrCamera()
        } else {
            val activity = context as? android.app.Activity
            cameraPermanentementeNegada = activity != null &&
                !androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
            viewModel.onQrPhotoCancelled()
        }
    }
    fun launchQrCameraComPermissao() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            cameraPermanentementeNegada = false
            launchQrCamera()
        } else if (cameraPermanentementeNegada) {
            openAppSettings(context)
        } else {
            marcarCameraPermissaoJaPedida(context)
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // v78 -- leitor de QR AO VIVO próprio do BRAgro (LeitorQrCamera.kt,
    // mockup v78 aprovado), no lugar da tela pronta do Google Play Services
    // (GmsBarcodeScanning). Usa a mesma permissão CAMERA do botão de foto.
    var mostrarLeitorAoVivo by remember { mutableStateOf(false) }
    val permissaoLeitorAoVivo = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
        if (concedida) {
            cameraPermanentementeNegada = false
            mostrarLeitorAoVivo = true
        } else {
            val activity = context as? android.app.Activity
            cameraPermanentementeNegada = activity != null &&
                !androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
            viewModel.onPermissaoCameraNegada()
        }
    }
    fun launchQrExterno() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            mostrarLeitorAoVivo = true
        } else if (cameraPermanentementeNegada) {
            openAppSettings(context)
        } else {
            marcarCameraPermissaoJaPedida(context)
            permissaoLeitorAoVivo.launch(Manifest.permission.CAMERA)
        }
    }
    if (mostrarLeitorAoVivo) {
        LeitorQrCameraDialog(
            onLerDeFoto = { mostrarLeitorAoVivo = false; launchQrCamera() },
            identificar = { texto -> viewModel.identificarFrotaQr(texto) },
            onConfirmado = { frota ->
                viewModel.aplicarFrotaQr(frota)
                mostrarLeitorAoVivo = false
            },
            onFechar = { mostrarLeitorAoVivo = false },
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        // v278 (mockup v335) -- janela: QR, ⧉ copiar último, ✓ lançar e ✕ na
        // linha do título; avisos no ⓘ.
        modifier = Modifier.fillMaxWidth(0.88f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        title = {
            // v488 (mockup aprovado, item 5) -- ✕ no canto mais alto; título "Abastecimento" inteiro.
            run {
            com.bragro.mobile.ui.domain.TituloJanela(
                "Frota · Abastecimento", // v580 -- módulo em cima, tipo embaixo, tudo numa linha
                onFechar = onDismiss,
                dica = "Data, unidade e operação vêm prontas.\nO QR é lido direto pela câmera.",
            ) {
                androidx.compose.material3.IconButton(onClick = { launchQrExterno() }, enabled = !lendoQr) {
                    if (lendoQr) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    else com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.CenterFocusWeak, contentDescription = "Ler QR Code da máquina", tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp)
                }
                androidx.compose.material3.IconButton(onClick = {
                    viewModel.copyFromLastAbastecimento { found ->
                        copyMessage = if (found) "Preenchido com o último abastecimento. Confira." else "Nenhum abastecimento lançado ainda para copiar."
                    }
                }) {
                    com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.ContentCopy, contentDescription = "Copiar último abastecimento", tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp)
                }
                com.bragro.mobile.ui.domain.SalvarIcone(
                    onClick = { viewModel.submit { onSaved() } },
                    enabled = viewModel.frota.isNotBlank() && viewModel.qtd.isNotBlank(),
                    loading = saving,
                    descricao = "Lançar",
                )
            }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) {
                if (copyMessage != null) Text(copyMessage!!, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                CampoPronto("Data", viewModel.dataBr) { viewModel.dataBr = it }
                CampoPronto("Unidade", viewModel.unidade, "L") { viewModel.unidade = it }
                CampoPronto("Operação", viewModel.operacao, "Abastecimento") { viewModel.operacao = it }
                LookupDropdown("Máquina/Frota *", frotas, viewModel.frota) { viewModel.frota = it }
                if (qrMensagem != null) Text(qrMensagem ?: "", style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                if (cameraPermanentementeNegada) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(
                            "Câmera bloqueada.",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = com.bragro.mobile.ui.domain.corAtencao(),
                            modifier = Modifier.weight(1f),
                        )
                        androidx.compose.material3.IconButton(onClick = { openAppSettings(context) }) {
                            com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Settings, contentDescription = "Abrir configurações do app", tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp)
                        }
                    }
                }
                LookupDropdown("Combustível", ITENS_COMBUSTIVEL.map { LookupEntity(category = "combustivel", value = it, label = it, order = 0) }, viewModel.item) { viewModel.item = it }
                OutlinedTextField(
                    value = viewModel.qtd,
                    onValueChange = { viewModel.qtd = it },
                    label = { Text("Litros *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = viewModel.unitario,
                    onValueChange = { viewModel.unitario = it },
                    label = { Text("R$/litro") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = viewModel.horimetro,
                    onValueChange = { viewModel.horimetro = it },
                    label = { Text("Horímetro") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                LookupDropdown("Talhão/Fazenda (opcional)", locais, viewModel.local) { viewModel.local = it }
                LookupDropdown("Responsável (opcional)", colaboradores, viewModel.responsavel) { viewModel.responsavel = it }
            }
        },
        confirmButton = {},
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LookupDropdown(label: String, options: List<LookupEntity>, value: String, onChange: (String) -> Unit) {
    SearchableDropdownField(
        value = options.firstOrNull { it.value == value }?.label ?: value,
        label = label,
        options = remember(options) { options.map { it.label to it.label } },
        onSelect = { picked -> options.firstOrNull { it.label == picked }?.let { onChange(it.value) } },
        modifier = Modifier.fillMaxWidth(),
        emptyOptionLabel = null,
    )
}


/** v491 (plataforma v536, item 11) -- campo que já vem preenchido: verde com ✓ até a pessoa
 * mudar o valor; depois vira campo comum (cinza), um por linha. */
@Composable
private fun CampoPronto(nome: String, valor: String, mostrar: String? = null, onChange: (String) -> Unit) {
    val inicial = remember { valor }
    val pronto = valor == inicial
    val cs = androidx.compose.material3.MaterialTheme.colorScheme
    val corTexto = if (pronto) com.bragro.mobile.ui.theme.corTomCampo(0).first else cs.onSurface
    com.bragro.mobile.ui.theme.NomeAoLado(nome) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 38.dp)
                .then(com.bragro.mobile.ui.theme.campo3d(tomPedido = if (pronto) 0 else -1)) // v492 -- relevo
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.text.BasicTextField(
                value = if (pronto) mostrar ?: valor else valor, // v580 -- mostra "L"/"Abastecimento"; grava o código de sempre
                onValueChange = { onChange(if (mostrar != null && it == mostrar) inicial else it) },
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, color = corTexto, textAlign = if (com.bragro.mobile.ui.theme.valorADireita(if (pronto) mostrar ?: valor else valor)) androidx.compose.ui.text.style.TextAlign.End else androidx.compose.ui.text.style.TextAlign.Start),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(cs.primary),
                modifier = Modifier.weight(1f),
            )
            if (pronto) {
                androidx.compose.foundation.layout.Spacer(Modifier.width(6.dp))
                IconeStatus(0, size = 17.dp)
            }
        }
    }
}

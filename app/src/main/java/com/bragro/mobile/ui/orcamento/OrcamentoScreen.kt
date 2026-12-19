package com.bragro.mobile.ui.orcamento

import androidx.compose.material.icons.outlined.RequestQuote
import android.Manifest
import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import com.bragro.mobile.ui.domain.openAppSettings
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.AppLog
import com.bragro.mobile.data.local.FarmEntity
import com.bragro.mobile.data.local.LookupEntity
import com.bragro.mobile.data.model.OrcamentoItemData
import com.bragro.mobile.data.repo.ConfigRepository
import com.bragro.mobile.data.repo.OrcamentoRepository
import com.bragro.mobile.data.repo.OrcamentoUploadRepository
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

// Módulo de Orçamento (OCR + conciliação com nota mãe) -- ver
// handoff-ocr-orcamento.md. Tela "Novo Orçamento" com 3 blocos (pedido do
// usuário): cabeçalho (com 2 pontos de captura de foto -- requisição e
// comprovante/orçamento), itens repetíveis, status/observações. Os DOIS
// pontos de foto chamam OCR SEPARADOS de propósito (ocr_requisicao só lê
// cabeçalho, ocr_itens só lê a lista de itens) -- evita o bug de item
// duplicado que o handoff pede pra evitar. Mesmo padrão de tela/ViewModel já
// usado em RomaneioQuickScreen.kt (câmera+compressão+upload+OCR) e
// PedidoMultiItemScreen.kt (itens repetíveis em blocos individuais).

class OrcamentoLinha {
    var item by mutableStateOf("")
    var unidade by mutableStateOf("")
    var quantidade by mutableStateOf("")
    var valorUnitario by mutableStateOf("")
    var fazendaId by mutableStateOf<String?>(null)
    var equipamentoTalhao by mutableStateOf("")
    var statusEntrega by mutableStateOf("RETIRADO")
}

private val STATUS_ENTREGA_OPTIONS = listOf("RETIRADO", "PENDENTE", "PARCIAL")

private fun parseDecimal(s: String): Double =
    s.trim().replace(".", "").replace(",", ".").toDoubleOrNull()
        ?: s.trim().toDoubleOrNull()
        ?: 0.0

/** Remove acentos/caixa pra comparar nome de fazenda lido pelo OCR contra o
 * cadastro real -- mesmo critério (best-effort, nunca bloqueia) de
 * resolverFazendaId() no servidor (orcamento-ocr.ts), só que aqui client-side
 * pra já vir com o dropdown de Fazenda pré-selecionado quando bater. */
private fun normalizar(s: String): String =
    java.text.Normalizer.normalize(s.trim().lowercase(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}"), "")

private fun encontrarFazendaPorNome(farms: List<FarmEntity>, nomeLido: String?): String? {
    if (nomeLido.isNullOrBlank()) return null
    val alvo = normalizar(nomeLido)
    return farms.firstOrNull { normalizar(it.name) == alvo }?.id
        ?: farms.firstOrNull { normalizar(it.name).contains(alvo) || alvo.contains(normalizar(it.name)) }?.id
}

class OrcamentoViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = OrcamentoRepository(app)
    private val uploadRepository = OrcamentoUploadRepository(app)
    private val configRepository = ConfigRepository(app)

    var fornecedoresOptions = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var unidadesOptions = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var farms = mutableStateOf<List<FarmEntity>>(emptyList())
        private set

    var data by mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.US).format(java.util.Date()))
    var requisicao by mutableStateOf("")
    var autorizadoPorNome by mutableStateOf("")
    var fornecedorNome by mutableStateOf<String?>(null)
    var numeroOrcamento by mutableStateOf("")
    var observacoes by mutableStateOf("")

    var fotoRequisicaoUrl = mutableStateOf<String?>(null)
        private set
    var fotoComprovanteUrl = mutableStateOf<String?>(null)
        private set
    var uploadingRequisicao = mutableStateOf(false)
        private set
    var uploadingComprovante = mutableStateOf(false)
        private set
    var ocrMensagemRequisicao = mutableStateOf<String?>(null)
        private set
    var ocrMensagemItens = mutableStateOf<String?>(null)
        private set

    val linhas = mutableStateListOf(OrcamentoLinha())

    var pending = mutableStateOf(false)
        private set
    var errorMessage = mutableStateOf<String?>(null)
        private set
    var successMessage = mutableStateOf<String?>(null)
        private set
    var copiando = mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            // "entidades_financeiro" -- mesma categoria usada como
            // Fornecedor em Cotações/Pedidos (ver findOrCreatePartnerId em
            // actions.ts): texto livre que vira/reaproveita um Partner no
            // servidor, não obriga cadastro formal antes de lançar.
            fornecedoresOptions.value = configRepository.lookupsByCategory("entidades_financeiro").sortedBy { it.label }
            unidadesOptions.value = configRepository.lookupsByCategory("unidades").sortedBy { it.label }
            farms.value = configRepository.farms()
        }
    }

    fun addLinha() {
        linhas.add(OrcamentoLinha())
    }

    /** v219 (mockup aprovado) -- copiar o último item cria o próximo. */
    fun copiarLinha() {
        val o = linhas.lastOrNull() ?: return addLinha()
        linhas.add(OrcamentoLinha().apply {
            item = o.item; unidade = o.unidade; quantidade = o.quantidade; valorUnitario = o.valorUnitario
            fazendaId = o.fazendaId; equipamentoTalhao = o.equipamentoTalhao; statusEntrega = o.statusEntrega
        })
    }

    /** v471 (mockup v502, item 8) -- ＋ no título do bloco: item vazio logo abaixo (mesma fazenda). */
    fun inserirLinha(i: Int) {
        val f = linhas.getOrNull(i)?.fazendaId
        linhas.add((i + 1).coerceAtMost(linhas.size), OrcamentoLinha().apply { if (f != null) fazendaId = f })
    }

    fun removeLinha(i: Int) {
        if (linhas.size > 1) linhas.removeAt(i)
    }

    private fun linhasValidas() = linhas.filter { it.item.isNotBlank() && it.quantidade.isNotBlank() }

    fun podeSalvar(): Boolean = data.isNotBlank() && linhasValidas().isNotEmpty()

    /** Foto da REQUISIÇÃO -- lê só número da requisição + quem autorizou
     * (ver handoff-ocr-orcamento.md: 2 endpoints de OCR separados de
     * propósito, evita duplicar item na leitura automática). */
    fun onFotoRequisicaoTaken(context: Context, uri: Uri) {
        uploadingRequisicao.value = true
        ocrMensagemRequisicao.value = null
        viewModelScope.launch {
            val bytes = compressPhoto(context, uri)
            if (bytes == null) {
                uploadingRequisicao.value = false
                ocrMensagemRequisicao.value = "Falha na foto. Tente de novo."
                return@launch
            }
            val url = uploadRepository.uploadFoto(bytes, "requisicao")
            if (url == null) {
                uploadingRequisicao.value = false
                ocrMensagemRequisicao.value = "Sem conexão. Foto não enviada."
                return@launch
            }
            fotoRequisicaoUrl.value = url
            val resultado = repository.lerRequisicao(url)
            uploadingRequisicao.value = false
            if (resultado?.ok == true && resultado.campos != null) {
                resultado.campos.requisicao?.let { if (it.isNotBlank()) requisicao = it }
                resultado.campos.autorizadoPorNomeLido?.let { if (it.isNotBlank()) autorizadoPorNome = it }
                ocrMensagemRequisicao.value = "Pré-preenchido. Confira antes de lançar."
            } else {
                ocrMensagemRequisicao.value = "Não deu para ler a foto. Preencha à mão."
            }
        }
    }

    /** Foto do COMPROVANTE/ORÇAMENTO -- lê só a lista de itens. */
    fun onFotoComprovanteTaken(context: Context, uri: Uri) {
        uploadingComprovante.value = true
        ocrMensagemItens.value = null
        viewModelScope.launch {
            val bytes = compressPhoto(context, uri)
            if (bytes == null) {
                uploadingComprovante.value = false
                ocrMensagemItens.value = "Falha na foto. Tente de novo."
                return@launch
            }
            val url = uploadRepository.uploadFoto(bytes, "comprovante")
            if (url == null) {
                uploadingComprovante.value = false
                ocrMensagemItens.value = "Sem conexão. Foto não enviada."
                return@launch
            }
            fotoComprovanteUrl.value = url
            val resultado = repository.lerItens(url)
            uploadingComprovante.value = false
            val itensLidos = resultado?.itens
            if (resultado?.ok == true && !itensLidos.isNullOrEmpty()) {
                linhas.clear()
                itensLidos.forEach { lido ->
                    val linha = OrcamentoLinha()
                    linha.item = lido.item
                    linha.unidade = lido.unidade ?: ""
                    linha.quantidade = lido.quantidade?.let { formatQtd(it) } ?: ""
                    linha.valorUnitario = lido.valorUnitario?.let { formatQtd(it) } ?: ""
                    linha.fazendaId = lido.fazendaIdSugerido ?: encontrarFazendaPorNome(farms.value, lido.fazendaNomeLido)
                    linhas.add(linha)
                }
                ocrMensagemItens.value = "${itensLidos.size} item(ns) lido(s). Confira."
            } else {
                ocrMensagemItens.value = "Não deu para ler os itens. Preencha à mão."
            }
        }
    }

    private fun formatQtd(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString().replace(".", ",")

    private suspend fun compressPhoto(context: Context, uri: Uri): ByteArray? {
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
            AppLog.e("OrcamentoScreen", "Falha ao comprimir/redimensionar foto do orçamento", e)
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
            AppLog.e("OrcamentoScreen", "Falha ao ler EXIF/rotacionar foto do orçamento -- mantendo bitmap original", e)
            bitmap
        }
    }

    // Bug real encontrado (usuário: "sem acesso a câmera e QR code"): esta
    // função só reatribuía a mensagem a si mesma (no-op) -- quando a
    // permissão CAMERA era negada ou a câmera falhava ao abrir, NADA
    // acontecia na tela, parecendo que o app "não tem acesso" sem explicar
    // o motivo nem oferecer alternativa. Agora avisa e deixa claro que dá
    // pra lançar sem foto, mesmo padrão de Romaneio/Pragas.
    fun onPhotoCancelled() {
        ocrMensagemRequisicao.value = "Nenhuma foto. Lance sem foto ou tente de novo."
    }

    /** "Copiar último registro" -- busca o último Orçamento lançado no
     * servidor (sem cache offline de propósito, ver comentário em
     * OrcamentoRepository.kt) e preenche o cabeçalho + a primeira linha de
     * item, mesmo padrão de preencherComUltimo() em PedidoMultiItemScreen.kt. */
    fun preencherComUltimo() {
        viewModelScope.launch {
            copiando.value = true
            val resposta = repository.listar()
            copiando.value = false
            val last = resposta?.orcamentos?.firstOrNull()
            if (last == null) {
                errorMessage.value = "Nenhum orçamento lançado ainda para copiar."
                return@launch
            }
            last.autorizadoPorNome?.let { autorizadoPorNome = it }
            val primeiroItem = last.itens.firstOrNull()
            if (primeiroItem != null) {
                val linha = OrcamentoLinha()
                linha.item = primeiroItem.item
                linha.unidade = primeiroItem.unidade ?: ""
                linha.quantidade = formatQtd(primeiroItem.quantidade)
                linha.valorUnitario = formatQtd(primeiroItem.valorUnitario)
                linha.fazendaId = primeiroItem.fazendaId
                linha.equipamentoTalhao = primeiroItem.equipamentoTalhao ?: ""
                linha.statusEntrega = primeiroItem.statusEntrega ?: "RETIRADO"
                linhas.clear()
                linhas.add(linha)
            }
            successMessage.value = null
            errorMessage.value = null
        }
    }

    fun reset() {
        data = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(java.util.Date())
        requisicao = ""; autorizadoPorNome = ""; fornecedorNome = null
        numeroOrcamento = ""; observacoes = ""
        fotoRequisicaoUrl.value = null; fotoComprovanteUrl.value = null
        ocrMensagemRequisicao.value = null; ocrMensagemItens.value = null
        linhas.clear(); linhas.add(OrcamentoLinha())
        successMessage.value = null
        errorMessage.value = null
    }

    fun submit() {
        if (!podeSalvar()) return
        val validas = linhasValidas()
        pending.value = true
        errorMessage.value = null
        viewModelScope.launch {
            val resultado = repository.criar(
                data = brDateToIso(data),
                compradorId = null,
                fornecedorId = null,
                fornecedorNome = fornecedorNome,
                numeroOrcamento = numeroOrcamento.trim().ifBlank { null },
                requisicao = requisicao.trim().ifBlank { null },
                autorizadoPorId = null,
                autorizadoPorNome = autorizadoPorNome.trim().ifBlank { null },
                fotoRequisicaoUrl = fotoRequisicaoUrl.value,
                fotoComprovanteUrl = fotoComprovanteUrl.value,
                observacoes = observacoes.trim().ifBlank { null },
                origemId = null,
                itens = validas.map {
                    OrcamentoItemData(
                        item = it.item,
                        unidade = it.unidade.ifBlank { null },
                        quantidade = parseDecimal(it.quantidade),
                        valorUnitario = parseDecimal(it.valorUnitario),
                        fazendaId = it.fazendaId,
                        equipamentoTalhao = it.equipamentoTalhao.ifBlank { null },
                        statusEntrega = it.statusEntrega,
                    )
                },
            )
            pending.value = false
            if (resultado == null || !resultado.ok) {
                errorMessage.value = resultado?.error ?: "Erro ao lançar o orçamento."
                return@launch
            }
            successMessage.value = "${resultado.itens ?: validas.size} item(ns) lançado(s)."
        }
    }
}

private fun brDateToIso(br: String): String {
    val m = Regex("^(\\d{2})/(\\d{2})/(\\d{4})$").find(br.trim())
        ?: return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
    val (d, mo, y) = m.destructured
    return "$y-$mo-$d"
}

@Composable
private fun StringDropdown(
    label: String,
    value: String?,
    options: List<String>,
    placeholder: String,
    allowEmpty: Boolean = false,
    onSelect: (String?) -> Unit,
) {
    SearchableDropdownField(
        value = value ?: "",
        label = label,
        options = remember(options) { options.map { it to it } },
        onSelect = { picked -> onSelect(picked.ifEmpty { null }) },
        placeholder = placeholder,
        emptyOptionLabel = if (allowEmpty) " " else null,
    )
}

// Bloco individual por campo dentro de cada item -- mesmo critério de
// PedidoMultiItemScreen.kt/CotacaoMultiItemScreen.kt (scrim onSurface 0.12f,
// contraste com qualquer fundo por trás).
@Composable
private fun ItemFieldBlock(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    com.bragro.mobile.ui.theme.StandardFieldBlock(modifier = modifier, content = content)
}

@Composable
private fun OrcamentoLinhaCard(
    linha: OrcamentoLinha,
    unidadesOptions: List<LookupEntity>,
    farms: List<FarmEntity>,
    showRemove: Boolean,
    onRemove: () -> Unit,
    numero: Int = 1,
    onAdd: () -> Unit = {},
) {
    // Mesmo fundo dos outros campos (v9): cartão branco com borda fina, sem o
    // fundo cinza mais escuro do bloco de itens.
    com.bragro.mobile.ui.theme.FormBlockCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { // v281 (mockup v342) -- 14 dp dentro do bloco
            // v471 (mockup v502, item 8) -- título do bloco com ＋ verde e a lixeira ao lado.
            androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Item $numero", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onAdd, modifier = Modifier.size(36.dp)) {
                    com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Add, contentDescription = "Adicionar item", tint = MaterialTheme.colorScheme.primary, size = 22.dp)
                }
                if (showRemove) IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Remover item", tint = com.bragro.mobile.ui.domain.corAtencao(), modifier = Modifier.size(20.dp))
                }
            }
            ItemFieldBlock {
                OutlinedTextField(
                    value = linha.item,
                    onValueChange = { linha.item = it },
                    label = { Text("Item *") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
            }
            // v219 -- um campo por linha.
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ItemFieldBlock(modifier = Modifier.fillMaxWidth()) {
                    StringDropdown(
                        label = "Unidade",
                        value = unidadesOptions.firstOrNull { it.value == linha.unidade }?.label ?: linha.unidade.ifBlank { null },
                        options = unidadesOptions.map { it.label },
                        placeholder = "",
                        allowEmpty = true,
                        onSelect = { picked -> linha.unidade = unidadesOptions.firstOrNull { it.label == picked }?.value ?: picked.orEmpty() },
                    )
                }
                ItemFieldBlock(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = linha.quantidade,
                        onValueChange = { linha.quantidade = it },
                        label = { Text("Quantidade *") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = appFieldColors(),
                    )
                }
            }
            ItemFieldBlock {
                OutlinedTextField(
                    value = linha.valorUnitario,
                    onValueChange = { linha.valorUnitario = it },
                    label = { Text("Valor unitário") },
                        textStyle = androidx.compose.material3.LocalTextStyle.current.copy(textAlign = androidx.compose.ui.text.style.TextAlign.End),
                    placeholder = { Text("0,00") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
            }
            ItemFieldBlock {
                StringDropdown(
                    label = "Fazenda",
                    value = farms.firstOrNull { it.id == linha.fazendaId }?.name,
                    options = farms.map { it.name },
                    placeholder = "",
                    allowEmpty = true,
                    onSelect = { picked -> linha.fazendaId = farms.firstOrNull { it.name == picked }?.id },
                )
            }
            ItemFieldBlock {
                OutlinedTextField(
                    value = linha.equipamentoTalhao,
                    onValueChange = { linha.equipamentoTalhao = it },
                    label = { Text("Equipamento/Talhão") },
                    
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
            }
            ItemFieldBlock {
                StringDropdown(
                    label = "Status de entrega",
                    value = linha.statusEntrega,
                    options = STATUS_ENTREGA_OPTIONS,
                    placeholder = "Selecione",
                    onSelect = { picked -> linha.statusEntrega = picked ?: "RETIRADO" },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrcamentoScreen(onBack: () -> Unit, viewModel: OrcamentoViewModel = viewModel()) {
    val context = LocalContext.current
    val fornecedoresOptions by viewModel.fornecedoresOptions
    val unidadesOptions by viewModel.unidadesOptions
    val farms by viewModel.farms
    val fotoRequisicaoUrl by viewModel.fotoRequisicaoUrl
    val fotoComprovanteUrl by viewModel.fotoComprovanteUrl
    val uploadingRequisicao by viewModel.uploadingRequisicao
    val uploadingComprovante by viewModel.uploadingComprovante
    val ocrMensagemRequisicao by viewModel.ocrMensagemRequisicao
    val ocrMensagemItens by viewModel.ocrMensagemItens
    val pending by viewModel.pending
    val errorMessage by viewModel.errorMessage
    val successMessage by viewModel.successMessage
    val copiando by viewModel.copiando

    // 2 pontos de captura de foto (requisição / comprovante) -- cada um com
    // seu próprio Uri pendente e seu próprio launcher, mesmo padrão de
    // FileProvider+createNewFile() de RomaneioQuickScreen.kt (evita a
    // incompatibilidade com apps de Câmera de fabricante Xiaomi/Samsung).
    var pendingRequisicaoUri by remember { mutableStateOf<Uri?>(null) }
    val takeRequisicaoPicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = pendingRequisicaoUri
        if (success && uri != null) viewModel.onFotoRequisicaoTaken(context, uri)
        else if (!success) viewModel.onPhotoCancelled()
    }
    var pendingComprovanteUri by remember { mutableStateOf<Uri?>(null) }
    val takeComprovantePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = pendingComprovanteUri
        if (success && uri != null) viewModel.onFotoComprovanteTaken(context, uri)
        else if (!success) viewModel.onPhotoCancelled()
    }

    fun launchCamera(prefixo: String, setPending: (Uri) -> Unit, launcher: androidx.activity.result.ActivityResultLauncher<Uri>) {
        // "Continuo sem acesso... há como forçar a abertura" (3ª reclamação):
        // confere ANTES se existe algum app no aparelho capaz de responder ao
        // Intent de captura -- sem isso o launch() falhava em silêncio em
        // aparelho/ROM sem nenhum app de câmera.
        if (!com.bragro.mobile.ui.domain.temAppDeCameraDisponivel(context)) {
            com.bragro.mobile.ui.domain.avisarSemAppDeCamera(context)
            viewModel.onPhotoCancelled()
            return
        }
        try {
            val file = File(File(context.cacheDir, "orcamento").apply { mkdirs() }, "${prefixo}_${System.currentTimeMillis()}.jpg")
            file.createNewFile()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            setPending(uri)
            launcher.launch(uri)
        } catch (e: Exception) {
            AppLog.e("OrcamentoScreen", "Falha ao abrir a câmera pra foto do orçamento ($prefixo)", e)
            viewModel.onPhotoCancelled()
        }
    }
    // Ícone de câmera não abria em alguns aparelhos -- o app nunca pedia a
    // permissão CAMERA em tempo de execução, e vários apps de câmera de
    // fabricante (Xiaomi/MIUI, Samsung) recusam SILENCIOSAMENTE o Intent
    // implícito quando ela não está concedida. Guarda a chamada pendente
    // (prefixo/setPending/launcher) e só executa depois de concedida.
    var pendingCameraCall by remember { mutableStateOf<(() -> Unit)?>(null) }
    // "Continuo sem acesso a câmera e leitor QR" (2ª reclamação do usuário --
    // a correção anterior só mostrava uma mensagem, mas não resolvia nada):
    // depois que o Android nega a permissão CAMERA permanentemente (usuário
    // negou 2x, ou negou antes dessa permissão existir no manifest),
    // `shouldShowRequestPermissionRationale` vira false e o app NUNCA MAIS
    // consegue mostrar o diálogo do sistema -- só reabrindo o pedido não
    // adianta. Detecta esse estado e oferece o atalho pra Configurações do
    // app, único jeito de reverter.
    var cameraPermanentementeNegada by remember { mutableStateOf(false) }
    // "há como forçar a abertura" (3ª reclamação) -- detecta a negação
    // permanente já na ABERTURA da tela, em vez de só depois de um 1º toque
    // morto no botão.
    androidx.compose.runtime.LaunchedEffect(Unit) {
        cameraPermanentementeNegada = com.bragro.mobile.ui.domain.isCameraPermanentementeNegada(context)
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
        val call = pendingCameraCall
        pendingCameraCall = null
        if (concedida && call != null) {
            cameraPermanentementeNegada = false
            call()
        } else if (!concedida) {
            val activity = context as? Activity
            cameraPermanentementeNegada = activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
            viewModel.onPhotoCancelled()
        }
    }
    fun launchCameraComPermissao(prefixo: String, setPending: (Uri) -> Unit, launcher: androidx.activity.result.ActivityResultLauncher<Uri>) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            cameraPermanentementeNegada = false
            launchCamera(prefixo, setPending, launcher)
        } else if (cameraPermanentementeNegada) {
            // Já sabemos que está permanentemente negada -- pedir de novo
            // não mostra diálogo nenhum, então manda direto pra Configurações.
            openAppSettings(context)
        } else {
            com.bragro.mobile.ui.domain.marcarCameraPermissaoJaPedida(context)
            pendingCameraCall = { launchCamera(prefixo, setPending, launcher) }
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                // v275 (mockup v330/v331) -- padrão do Novo: título curto + ⓘ;
                // copiar, ícone com "+", ✓, ✕ (volta ao módulo) e ⌂ na linha do título.
                title = { androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                    Column(Modifier.padding(start = 20.dp)) {
                        Spacer(modifier = Modifier.height(16.dp))
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            // v280 (mockup v339 item 6) -- ícone novo e tracinho antes do título.
                            com.bragro.mobile.ui.domain.NovoLancamentoIcone()
                            Text("Novo · Orçamento", color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                            com.bragro.mobile.ui.theme.DicaInfo("Pendente até a nota ser conciliada no Financeiro.")
                        }
                    }
                } },
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    // v438 (mockup aprovado) -- a foto IA do comprovante saiu daqui e foi para o título "Itens".
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        androidx.compose.material3.IconButton(onClick = { if (!copiando) viewModel.preencherComUltimo() }) {
                            if (copiando) androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            else com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.ContentCopy, contentDescription = "Copiar último", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
                        }
                    }
                    // v276 (mockup v333) -- sem o ícone com "+" no formulário.
                    com.bragro.mobile.ui.domain.SalvarTopo(onClick = { viewModel.submit() }, enabled = successMessage == null && viewModel.podeSalvar(), loading = pending, descricao = "Lançar orçamento")
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        com.bragro.mobile.ui.domain.FecharIcone(onClick = onBack)
                    }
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
            // v275 -- câmera foi para a linha da Data e o copiar para a linha do título.
            val padding = PaddingValues(0.dp)
            Box(Modifier.fillMaxWidth().weight(1f)) {
        if (successMessage != null) {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Orçamento lançado com sucesso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(successMessage ?: "", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Button(onClick = { viewModel.reset() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Lançar outro orçamento")
                }
                // Fecha o ciclo registro -> lista (Task #710, auditoria de
                // paridade site-vs-native): antes só existia "Lançar outro"
                // (ficava na mesma tela); agora que existe uma tela de lista
                // de verdade (OrcamentoListScreen.kt, aberta antes deste
                // form pelo FAB "+"), este botão devolve pra ela em vez de
                // depender só da seta Voltar do topo.
                OutlinedButton(border = null, onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Voltar para a lista")
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 44.dp, vertical = 12.dp), // v281 (mockup v342) -- margem dos formulários
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (errorMessage != null) {
                item { Text(errorMessage ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
            // Bloco 1: cabeçalho.
            item {
                // v275 (mockup v330) -- câmera (foto da requisição) na linha da Data.
                // v280 (mockup v339 item 9) -- câmera na linha do nome "Data", à direita.
                Column {
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Data *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        androidx.compose.material3.IconButton(onClick = { if (!uploadingRequisicao) launchCameraComPermissao("requisicao", { uri -> pendingRequisicaoUri = uri }, takeRequisicaoPicture) }, modifier = Modifier.size(32.dp)) {
                            if (uploadingRequisicao) androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            else androidx.compose.material3.Icon(com.bragro.mobile.ui.domain.IconeFotoIA, contentDescription = if (fotoRequisicaoUrl != null) "Trocar foto da requisição" else "Foto da requisição (lê automaticamente)", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
                        }
                    }
                    OutlinedTextField(
                        value = viewModel.data,
                        onValueChange = { viewModel.data = it },
                        label = null,
                        placeholder = { Text("DD/MM/AAAA") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = appFieldColors(),
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = viewModel.requisicao,
                    onValueChange = { viewModel.requisicao = it },
                    label = { Text("Requisição") },
                    placeholder = { Text("Nº da requisição") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (ocrMensagemRequisicao != null) {
                        Text(ocrMensagemRequisicao ?: "", style = MaterialTheme.typography.labelSmall)
                    }
                    if (cameraPermanentementeNegada) {
                        Text(
                            "Câmera bloqueada. Toque abaixo para liberar.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        TextButton(onClick = { openAppSettings(context) }) {
                            Text("Abrir Configurações do app")
                        }
                    }
                }
            }
            item {
                StringDropdown(
                    label = "Fornecedor",
                    value = viewModel.fornecedorNome,
                    options = fornecedoresOptions.map { it.label },
                    placeholder = "",
                    allowEmpty = true,
                    onSelect = { picked -> viewModel.fornecedorNome = picked },
                )
            }
            item {
                OutlinedTextField(
                    value = viewModel.numeroOrcamento,
                    onValueChange = { viewModel.numeroOrcamento = it },
                    label = { Text("Nº do orçamento") },
                    
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
            }
            // v438 (mockup aprovado) -- mesma ordem da plataforma: Data, Requisição, Fornecedor, Nº do orçamento, Autorizado por, Observações e, por último, os Itens.
            item {
                OutlinedTextField(
                    value = viewModel.autorizadoPorNome,
                    onValueChange = { viewModel.autorizadoPorNome = it },
                    label = { Text("Autorizado por") },
                    placeholder = { Text("Nome de quem autorizou") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
            }
            item {
                OutlinedTextField(
                    value = viewModel.observacoes,
                    onValueChange = { viewModel.observacoes = it },
                    label = { Text("Observações") },
                    
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (ocrMensagemItens != null) {
                        Text(ocrMensagemItens ?: "", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            item { androidx.compose.foundation.layout.Spacer(Modifier.height(10.dp)) } // v469 -- sem a borda fina
            // Bloco 2: itens.
            // v219 (mockup aprovado) -- foto do comprovante e Copiar item na linha do título.
            item {
                androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text("Itens *", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    // v438 (mockup aprovado) -- foto IA do comprovante/orçamento (lê os itens) na linha do título "Itens".
                    androidx.compose.material3.IconButton(onClick = { launchCameraComPermissao("comprovante", { uri -> pendingComprovanteUri = uri }, takeComprovantePicture) }, enabled = !uploadingComprovante) {
                        if (uploadingComprovante) androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        else androidx.compose.material3.Icon(com.bragro.mobile.ui.domain.IconeFotoIA, contentDescription = if (fotoComprovanteUrl != null) "Trocar foto do comprovante/orçamento" else "Foto do comprovante/orçamento (lê os itens)", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
                    }
                    // v471 (mockup v502, item 8) -- o ＋ foi para o título de cada bloco de item.
                }
            }
            items(viewModel.linhas.size) { i ->
                OrcamentoLinhaCard(
                    linha = viewModel.linhas[i],
                    unidadesOptions = unidadesOptions,
                    farms = farms,
                    showRemove = viewModel.linhas.size > 1,
                    onRemove = { viewModel.removeLinha(i) },
                    numero = i + 1,
                    onAdd = { viewModel.inserirLinha(i) },
                )
            }
            // v1.6.59 -- botão do final virou ✓ na linha do título.
        }
    }
        }
    }
}

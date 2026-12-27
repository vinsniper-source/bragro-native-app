package com.bragro.mobile.ui.nfe

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.outlined.UploadFile
import android.app.Application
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import com.bragro.mobile.ui.theme.Button
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.material3.CircularProgressIndicator
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.OutlinedButton
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.TopoBarra as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.AppLog
import com.bragro.mobile.data.local.FarmEntity
import com.bragro.mobile.data.model.NfeImportedInvoiceData
import com.bragro.mobile.data.model.NfeItemData
import com.bragro.mobile.data.model.NfePreviewData
import com.bragro.mobile.data.model.OcrFotoNota
import com.bragro.mobile.data.model.OcrFotoNotaItem
import com.bragro.mobile.data.repo.OcrFotoRepository
import com.bragro.mobile.data.repo.ConfigRepository
import com.bragro.mobile.data.repo.NfeImportRepository
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.NumberFormat
import java.util.Locale

// Fase 2 do app nativo (Task #40): importacao de XML de NF-e -- o usuario
// escolhe o arquivo XML pelo seletor nativo do Android (Storage Access
// Framework, sem pedir nenhuma permissao de armazenamento em tempo de
// execucao), o app le como texto puro (igual a file.text() no navegador) e
// manda pra /api/mobile/nfe-preview / /api/mobile/nfe-import -- que
// reaproveitam DIRETO previewXmlAction()/confirmXmlImportAction() do site
// (mesmo parser fast-xml-parser, mesma classificacao de categoria de
// Estoque, mesmo motor de rateio do Financeiro). Nenhuma logica de negocio
// de NF-e duplicada em Kotlin.
class NfeImportViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = NfeImportRepository(app)
    private val configRepository = ConfigRepository(app)

    var fileName = mutableStateOf<String?>(null)
        private set
    var xmlRaw = mutableStateOf<String?>(null)
        private set
    var preview = mutableStateOf<NfePreviewData?>(null)
        private set
    var farms = mutableStateOf<List<FarmEntity>>(emptyList())
        private set
    var selectedFarm = mutableStateOf<String?>(null)
        private set
    var loadingPreview = mutableStateOf(false)
        private set
    var importing = mutableStateOf(false)
        private set
    var errorMessage = mutableStateOf<String?>(null)
        private set
    var importedInvoice = mutableStateOf<NfeImportedInvoiceData?>(null)
        private set

    // v583 (mockup aprovado) -- conferência da nota recebida: item do Estoque de cada linha.
    var daReceita = mutableStateOf(false)
        private set
    var itensEstoque = mutableStateOf<List<String>>(emptyList())
        private set
    val itemEscolhido = androidx.compose.runtime.mutableStateMapOf<Int, String>()
    var pedidosBaixados = mutableStateOf(0)
        private set

    init {
        viewModelScope.launch {
            farms.value = configRepository.farms()
            itensEstoque.value = runCatching { configRepository.lookupsByCategory("itens_estoque").map { it.value } }.getOrDefault(emptyList())
        }
        // v583 -- nota achada na Receita: já abre na conferência.
        NotaParaConferir.pegar()?.let { (xml, fazenda) ->
            daReceita.value = true
            selectedFarm.value = fazenda
            fileName.value = "Nota da Receita"
            xmlRaw.value = xml
            loadPreview(xml)
        }
    }

    fun setSelectedFarm(value: String) {
        selectedFarm.value = value
    }

    /** Le o arquivo escolhido pelo usuario como texto (mesmo formato que o
     * site espera de file.text() no navegador) e ja dispara a
     * pre-visualizacao. */
    fun onFileSelected(uri: Uri) {
        notaPapel = null
        errorMessage.value = null
        preview.value = null
        importedInvoice.value = null
        viewModelScope.launch {
            val text = try {
                withContentResolver { resolver ->
                    resolver.openInputStream(uri)?.use { stream ->
                        BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
                    }
                }
            } catch (e: Exception) {
                AppLog.e("NfeImportScreen", "Falha ao ler arquivo XML de NF-e selecionado", e)
                null
            }
            if (text.isNullOrBlank()) {
                errorMessage.value = "Não foi possível ler o arquivo selecionado."
                return@launch
            }
            fileName.value = queryDisplayName(uri)
            xmlRaw.value = text
            loadPreview(text)
        }
    }

    private fun loadPreview(xml: String) {
        loadingPreview.value = true
        viewModelScope.launch {
            when (val result = repository.preview(xml)) {
                is NfeImportRepository.Result.Success -> {
                    preview.value = result.data
                    itemEscolhido.clear()
                    result.data.items.forEachIndexed { i, it -> it.itemEstoque?.let { v -> itemEscolhido[i] = v } }
                    // Sugere a primeira fazenda cadastrada como destino
                    // padrao -- o usuario ainda pode trocar antes de
                    // confirmar.
                    if (selectedFarm.value == null) {
                        selectedFarm.value = farms.value.firstOrNull()?.name
                    }
                }
                is NfeImportRepository.Result.Error -> errorMessage.value = result.message
            }
            loadingPreview.value = false
        }
    }

    // Nota em PAPEL lida por foto (IA) -- paridade com o site (Task #892/#894).
    // Quando preenchida, a confirmação usa /api/mobile/ocr-foto (mesma
    // confirmFotoNfImportAction do site) em vez do XML.
    private var notaPapel: OcrFotoNota? = null

    suspend fun lerNotaPapel(fotoUrl: String): String? {
        errorMessage.value = null
        importedInvoice.value = null
        val r = OcrFotoRepository(getApplication()).lerNotaPapel(fotoUrl)
        val p = r.preview
        if (!r.ok || p == null) return r.mensagem ?: r.error ?: "Não consegui ler a nota."
        notaPapel = OcrFotoNota(
            numero = p.numero, serie = p.serie, dataEmissao = p.dataEmissao,
            emitenteNome = p.emitenteNome, emitenteDocumento = p.emitenteDocumento, valorTotal = p.valorTotal,
            items = p.items.map { OcrFotoNotaItem(it.descricao, it.quantidade, it.unidade, it.valorUnitario, it.valorTotal) },
        )
        xmlRaw.value = null
        fileName.value = "Nota em papel (foto)"
        preview.value = p
        if (selectedFarm.value == null) selectedFarm.value = farms.value.firstOrNull()?.name
        return r.mensagem
    }

    fun confirmImport() {
        val xml = xmlRaw.value
        val nota = notaPapel
        if (xml == null && nota == null) return
        val fazenda = selectedFarm.value
        if (fazenda.isNullOrBlank()) {
            errorMessage.value = "Escolha a fazenda de destino."
            return
        }
        importing.value = true
        errorMessage.value = null
        viewModelScope.launch {
            if (nota != null) {
                val r = OcrFotoRepository(getApplication()).confirmarNotaPapel(nota, fazenda)
                if (r.ok && r.invoice != null) importedInvoice.value = r.invoice
                else errorMessage.value = r.error ?: r.mensagem ?: "Não foi possível importar a nota."
                importing.value = false
                return@launch
            }
            when (val result = repository.confirmImport(xml!!, fazenda, preview.value?.items?.indices?.map { itemEscolhido[it].orEmpty() }, daReceita.value.takeIf { it }) { pedidosBaixados.value = it }) {
                is NfeImportRepository.Result.Success -> importedInvoice.value = result.data
                is NfeImportRepository.Result.Error -> errorMessage.value = result.message
            }
            importing.value = false
        }
    }

    /** Limpa tudo pra importar outro arquivo (depois de um sucesso ou pra
     * tentar de novo depois de um erro). */
    fun reset() {
        notaPapel = null
        daReceita.value = false
        itemEscolhido.clear()
        pedidosBaixados.value = 0
        fileName.value = null
        xmlRaw.value = null
        preview.value = null
        errorMessage.value = null
        importedInvoice.value = null
    }

    private suspend fun <T> withContentResolver(block: (android.content.ContentResolver) -> T): T {
        return block(getApplication<Application>().contentResolver)
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            getApplication<Application>().contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        } catch (e: Exception) {
            AppLog.e("NfeImportScreen", "Falha ao consultar nome de exibição do arquivo XML de NF-e selecionado", e)
            null
        }
    }
}

private fun formatMoneyBrl(value: Double): String =
    com.bragro.mobile.ui.i18n.MoedaApp.formatar(value)

@Composable
private fun FarmDropdown(value: String?, options: List<String>, onSelect: (String) -> Unit) {
    SearchableDropdownField(
        value = value ?: "",
        label = "Fazenda de destino",
        options = remember(options) { options.map { it to it } },
        onSelect = onSelect,
        placeholder = "Selecione a fazenda",
        emptyOptionLabel = null,
    )
}

@Composable
private fun NfeItemRow(item: NfeItemData) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(com.bragro.mobile.ui.domain.exibirTexto(item.descricao), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth()) {
            Text("${item.quantidade} ${item.unidade} x ${formatMoneyBrl(item.valorUnitario)}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            Text(formatMoneyBrl(item.valorTotal), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        if (!item.categoriaSugerida.isNullOrBlank()) {
            Text("Categoria sugerida (Estoque): ${item.categoriaSugerida}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NfeImportScreen(onBack: () -> Unit, viewModel: NfeImportViewModel = viewModel()) {
    val fileName by viewModel.fileName
    val preview by viewModel.preview
    val farms by viewModel.farms
    val selectedFarm by viewModel.selectedFarm
    val loadingPreview by viewModel.loadingPreview
    val importing by viewModel.importing
    val errorMessage by viewModel.errorMessage
    val importedInvoice by viewModel.importedInvoice

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) viewModel.onFileSelected(uri)
    }

    Scaffold(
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
                        Text(if (viewModel.daReceita.value) "Conferir nota" else "Importar NF-e (XML)", color = MaterialTheme.colorScheme.onSurface)
                    }
                
                    }
                } },
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) { Column {
                        /* v582 -- sem casinha no topo */
                    } } },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 26.dp), /* v469 -- margens padrão */
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!viewModel.daReceita.value) item {
                Text(
                    "Escolha o XML da nota (o da SEFAZ).",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (!viewModel.daReceita.value) item {
                OutlinedButton(onClick = { filePicker.launch("*/*") }, modifier = Modifier.fillMaxWidth()) {
                    Text(fileName ?: "Selecionar arquivo XML")
                }
            }
            // Nota em papel (sem XML) -- IA lê a foto e monta a mesma
            // pré-visualização; nada é gravado até confirmar (paridade site).
            if (!viewModel.daReceita.value) item {
                // v584 (mockup aprovado, item 8) -- nome à esquerda e a câmera na mesma linha.
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Ler nota em papel por foto", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    com.bragro.mobile.ui.domain.OcrFotoButton(label = "Ler nota em papel por foto", modifier = Modifier.weight(1f)) { url ->
                        viewModel.lerNotaPapel(url)
                    }
                }
            }

            if (importedInvoice != null) {
                val inv = importedInvoice!!
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Nota importada com sucesso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row { Text("Número: "); Text(inv.numero, fontWeight = FontWeight.Bold) }
                            if (!inv.emitenteNome.isNullOrBlank()) Row { Text("Emitente: "); Text(inv.emitenteNome, fontWeight = FontWeight.Bold) }
                            if (inv.valorTotal != null) Row { Text("Valor total: "); Text(formatMoneyBrl(inv.valorTotal), fontWeight = FontWeight.Bold) }
                            Text(
                                if (!viewModel.daReceita.value) "Estoque e Financeiro já gerados."
                                else "Entrou no Financeiro e no Estoque. " + when (viewModel.pedidosBaixados.value) { 0 -> "Nenhum pedido em aberto deste fornecedor."; 1 -> "1 pedido baixado."; else -> "${viewModel.pedidosBaixados.value} pedidos baixados." },
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Button(onClick = { if (viewModel.daReceita.value) onBack() else viewModel.reset() }, modifier = Modifier.fillMaxWidth()) {
                                Text(if (viewModel.daReceita.value) "Voltar às notas" else "Importar outro arquivo")
                            }
                        }
                    }
                }
            } else {
                if (errorMessage != null) {
                    item {
                        Text(errorMessage ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (loadingPreview) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp))
                            Text("Lendo o XML...")
                        }
                    }
                }
                if (preview != null) {
                    val p = preview!!
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Pré-visualização", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Row { Text("Número/Série: "); Text("${p.numero}/${p.serie}", fontWeight = FontWeight.Bold) }
                                if (!p.chaveAcesso.isNullOrBlank()) Row { Text("Chave de acesso: "); Text(p.chaveAcesso, style = MaterialTheme.typography.labelSmall) }
                                Row { Text("Emitente: "); Text(p.emitenteNome, fontWeight = FontWeight.Bold) }
                                Row { Text("Valor total: "); Text(formatMoneyBrl(p.valorTotal), fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Itens (${p.items.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                                p.items.forEachIndexed { idx, item ->
                                    NfeItemRow(item)
                                    if (viewModel.xmlRaw.value != null) {
                                        val escolhido = viewModel.itemEscolhido[idx].orEmpty()
                                        com.bragro.mobile.ui.domain.SituacaoTexto(if (escolhido.isNotBlank()) "No estoque" else "Escolher item", if (escolhido.isNotBlank()) 0 else 1)
                                        if (item.itemEstoque == null) SearchableDropdownField(
                                            value = escolhido, label = "Item do estoque",
                                            options = viewModel.itensEstoque.value.map { it to com.bragro.mobile.ui.domain.exibirTexto(it) },
                                            onSelect = { v -> if (v.isBlank()) viewModel.itemEscolhido.remove(idx) else viewModel.itemEscolhido[idx] = v },
                                            placeholder = "Usar o nome da nota", emptyOptionLabel = "Usar o nome da nota",
                                        )
                                    }
                                    if (idx < p.items.size - 1) HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                                }
                            }
                        }
                    }
                    item {
                        FarmDropdown(selectedFarm, farms.map { it.name }) { viewModel.setSelectedFarm(it) }
                    }
                    if (viewModel.daReceita.value) item { EntraEmBloco() }
                    item {
                        Button(
                            onClick = { viewModel.confirmImport() },
                            enabled = !importing && !selectedFarm.isNullOrBlank(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (importing) CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                            else Text(if (viewModel.daReceita.value) "Salvar" else "Confirmar importação")
                        }
                    }
                    item {
                        Text(
                            "Cria nota, Estoque e Financeiro. Confira os itens.",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }
}

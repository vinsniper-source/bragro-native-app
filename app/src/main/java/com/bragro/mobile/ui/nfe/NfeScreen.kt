package com.bragro.mobile.ui.nfe

import com.bragro.mobile.ui.domain.porData
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.CallMade
import androidx.compose.material.icons.outlined.CallReceived
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowDown
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowUp
import androidx.compose.material.icons.outlined.Refresh
import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.Description
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.ViewList
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import com.bragro.mobile.ui.theme.Button
import androidx.compose.material3.CircularProgressIndicator
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.OutlinedButton
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TextButton
import com.bragro.mobile.ui.theme.TopoBarra as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.model.InvoiceData
import com.bragro.mobile.data.repo.NfeRepository
import com.bragro.mobile.ui.domain.isoDateOnly
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import com.bragro.mobile.ui.util.shareBinaryFile
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

/** Módulo NF-e (Task #628, ausente por completo no app até aqui, réplica de
 * nfe-client.tsx do site). Escopo v1 do app (pedido do usuário): listar
 * notas, lançar manual (numero/serie/tipo/emitenteNome/valorTotal/
 * dataEmissao -- mesmo subconjunto de createManualInvoiceAction), emitir
 * (SAIDA) junto à SEFAZ e excluir. Importação de XML e edição de nota
 * continuam site-only (mesmo critério de "visualizador simplificado" já
 * usado em Prescrição/Dossiê nesta rodada). Sem cache offline de propósito
 * (mesmo critério de OrcamentoRepository/ReconciliacaoEstoqueRepository).
 */
class NfeViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = NfeRepository(app)

    var carregando = mutableStateOf(true)
        private set
    var erro = mutableStateOf<String?>(null)
        private set
    var invoices = mutableStateOf<List<InvoiceData>>(emptyList())
        private set

    var pendingAction = mutableStateOf<String?>(null)
        private set

    init { carregar(); carregarForm() }

    fun carregar() {
        carregando.value = true
        erro.value = null
        viewModelScope.launch {
            val resposta = repository.listar()
            carregando.value = false
            if (resposta == null || !resposta.ok) {
                erro.value = resposta?.error ?: "Sem conexão. Tente de novo."
                return@launch
            }
            invoices.value = resposta.invoices ?: emptyList()
        }
    }

    fun criar(
        numero: String,
        serie: String?,
        tipo: String,
        emitenteNome: String,
        valorTotal: Double,
        dataEmissao: String?,
        onDone: (String?) -> Unit,
    ) {
        pendingAction.value = "create"
        viewModelScope.launch {
            val resultado = repository.criar(numero, serie, tipo, emitenteNome, valorTotal, dataEmissao)
            pendingAction.value = null
            if (resultado == null || !resultado.ok) {
                onDone(resultado?.error ?: "Erro ao lançar a nota fiscal.")
                return@launch
            }
            onDone(null)
            carregar()
        }
    }

    fun excluir(invoiceId: String, onDone: (String?) -> Unit) {
        pendingAction.value = "delete:$invoiceId"
        viewModelScope.launch {
            val resultado = repository.excluir(invoiceId)
            pendingAction.value = null
            if (resultado == null || !resultado.ok) {
                onDone(resultado?.error ?: "Erro ao excluir a nota fiscal.")
                return@launch
            }
            onDone(null)
            carregar()
        }
    }

    fun emitir(invoiceId: String, onDone: (String?, Boolean) -> Unit) {
        pendingAction.value = "emitir:$invoiceId"
        viewModelScope.launch {
            val resultado = repository.emitir(invoiceId)
            pendingAction.value = null
            if (resultado == null) {
                onDone("Sem conexão. Tente novamente.", false)
                return@launch
            }
            onDone(resultado.mensagem ?: resultado.error, resultado.ok)
            carregar()
        }
    }

    // v139 -- emissão nativa pelo app.
    var formNativo = mutableStateOf<kotlinx.serialization.json.JsonObject?>(null)
        private set

    fun carregarForm() {
        viewModelScope.launch { repository.acao("form").onSuccess { formNativo.value = it } }
    }

    // v583 (mockup aprovado) -- imposto de 2027 e notas recebidas da Receita.
    var recebidas = mutableStateOf<kotlinx.serialization.json.JsonObject?>(null)
        private set
    var erroRecebidas = mutableStateOf<String?>(null)
        private set

    fun carregarRecebidas() {
        viewModelScope.launch {
            repository.acao("recebidas").fold({ recebidas.value = it.obj("recebidas"); erroRecebidas.value = null }, { erroRecebidas.value = it.message })
        }
    }

    fun buscarRecebidas(onDone: (String?) -> Unit) {
        pendingAction.value = "buscarRecebidas"
        viewModelScope.launch {
            val r = repository.acao("recebidas_buscar", demorada = true)
            pendingAction.value = null
            r.fold({ recebidas.value = it.obj("recebidas"); erroRecebidas.value = null; onDone(it.obj("busca")?.get("mensagem").txt()) }, { onDone(it.message) })
        }
    }

    /** Baixa o XML inteiro (e avisa a Receita que a fazenda viu a nota) para conferir. */
    fun abrirRecebida(id: String, onAberta: () -> Unit, onErro: (String?) -> Unit) = notaRecebida("recebida_abrir", id, onErro) {
        NotaParaConferir.xml = it["xml"].txt()
        NotaParaConferir.fazenda = it["fazendaSugerida"].txt().ifBlank { null }
        onAberta()
    }

    fun recusarRecebida(id: String, onDone: (String?) -> Unit) = notaRecebida("recebida_recusar", id, onDone) { onDone(it["mensagem"].txt()); carregarRecebidas() }

    private fun notaRecebida(acao: String, id: String, onErro: (String?) -> Unit, onOk: (kotlinx.serialization.json.JsonObject) -> Unit) {
        pendingAction.value = "recebida:$id"
        viewModelScope.launch {
            val r = repository.acao(acao, mapOf("notaId" to kotlinx.serialization.json.JsonPrimitive(id)), demorada = true)
            pendingAction.value = null
            r.fold(onOk) { onErro(it.message) }
        }
    }

    fun salvarImposto(escolha: String, cnpj: String?, onDone: (String?) -> Unit) {
        pendingAction.value = "imposto"
        viewModelScope.launch {
            val r = repository.acao("imposto_salvar", buildMap {
                put("escolha", kotlinx.serialization.json.JsonPrimitive(escolha))
                if (cnpj != null) put("cnpj", kotlinx.serialization.json.JsonPrimitive(cnpj))
            })
            pendingAction.value = null
            r.fold({ carregarForm(); onDone(null) }, { onDone(it.message) })
        }
    }

    fun buscarCep(cep: String, onDone: (kotlinx.serialization.json.JsonObject?) -> Unit) {
        viewModelScope.launch {
            onDone(repository.acao("cep", mapOf("cep" to kotlinx.serialization.json.JsonPrimitive(cep))).getOrNull()?.obj("endereco"))
        }
    }

    fun emitirSaida(nota: kotlinx.serialization.json.JsonObject, emitir: Boolean, onDone: (String?, Boolean) -> Unit) {
        pendingAction.value = "emitirSaida"
        viewModelScope.launch {
            val r = repository.acao("emitir_saida", mapOf("nota" to nota, "emitir" to kotlinx.serialization.json.JsonPrimitive(emitir)))
            pendingAction.value = null
            r.fold({ onDone(it["mensagem"].txt().ifBlank { "Nota salva." }, true) }, { onDone(it.message, false) })
            carregar()
        }
    }

    /** DANFE (pdf), XML (xml), carta de correção (cce) ou cancelamento (cancelar). */
    fun acaoNota(acao: String, invoiceId: String, texto: String? = null, onDone: (Result<kotlinx.serialization.json.JsonObject>) -> Unit) {
        pendingAction.value = "$acao:$invoiceId"
        viewModelScope.launch {
            val extra = buildMap<String, kotlinx.serialization.json.JsonElement> {
                put("invoiceId", kotlinx.serialization.json.JsonPrimitive(invoiceId))
                if (texto != null) put("texto", kotlinx.serialization.json.JsonPrimitive(texto))
            }
            val r = repository.acao(acao, extra)
            pendingAction.value = null
            onDone(r)
            if (r.isSuccess && (acao == "cce" || acao == "cancelar")) carregar()
        }
    }

    // "Repositório de XML" (Task #655/#644) -- baixa o .zip com o XML de
    // cada NF-e (recebidas e enviadas) do período informado e devolve os
    // bytes já decodificados pra quem chamou compartilhar/salvar
    // (shareBinaryFile, ver NfeScreen abaixo). Mesmo critério de
    // pendingAction dos outros métodos, com uma chave fixa própria ("
    // downloadLote") já que não é por nota.
    fun baixarXmlLote(inicio: String?, fim: String?, onDone: (ByteArray?, String?) -> Unit) {
        pendingAction.value = "downloadLote"
        viewModelScope.launch {
            val resultado = repository.baixarLote(inicio, fim)
            pendingAction.value = null
            if (resultado == null || !resultado.ok || resultado.base64.isNullOrBlank()) {
                onDone(null, resultado?.error ?: "Sem conexão. Tente de novo.")
                return@launch
            }
            try {
                val bytes = android.util.Base64.decode(resultado.base64, android.util.Base64.DEFAULT)
                onDone(bytes, null)
            } catch (e: Exception) {
                onDone(null, "Falha ao processar o arquivo recebido.")
            }
        }
    }
}

private fun formatoMoeda(valor: Double): String =
    com.bragro.mobile.ui.i18n.MoedaApp.formatar(valor)

/** Inverso de parseValor() (ver NovaNotaDialog abaixo) -- usado só pra
 * pré-preencher o campo "Valor total" a partir de um Double vindo do
 * servidor (ex.: "Copiar última nota"). parseValor() remove "." (separador
 * de milhar) e troca "," por "." antes de converter, então o campo NUNCA
 * pode conter um "." aqui (senão um valor como 1234.56 viraria "123456" ao
 * ser reaberto/reenviado) -- por isso a vírgula decimal sem separador de
 * milhar, mesmo com valores grandes. */
private fun valorParaCampo(v: Double): String {
    val texto = if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()
    return texto.replace(".", ",")
}

private val TIPO_OPTIONS = listOf("ENTRADA", "SAIDA")

/** Alternância Linhas/Blocos (achado de auditoria: paridade com o toggle
 * "mobileView" de nfe-client.tsx, site) -- BLOCOS é o card completo já
 * existente (InvoiceCard); LINHAS é uma versão compacta de uma linha só
 * (InvoiceRow, abaixo), útil pra escanear muitas notas de uma vez. Começa em
 * BLOCOS, mesmo padrão default do site. */
private enum class NfeViewMode { BLOCOS, LINHAS }

@Composable
private fun StringDropdown(label: String, value: String, options: List<String>, onSelect: (String) -> Unit) {
    SearchableDropdownField(
        value = value,
        label = label,
        options = remember(options) { options.map { it to it } },
        onSelect = onSelect,
        emptyOptionLabel = null,
    )
}

@Composable
private fun statusCor(inv: InvoiceData) = when {
    inv.statusSefaz == "AUTORIZADA" -> MaterialTheme.colorScheme.primary
    inv.statusSefaz == "REJEITADA" || inv.statusSefaz == "ERRO" -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
private fun InvoiceCard(
    inv: InvoiceData,
    pendingAction: String?,
    onEmitir: () -> Unit,
    onExcluir: () -> Unit,
    onAbrir: (() -> Unit)? = null,
) {
    val emitindo = pendingAction == "emitir:${inv.id}"
    val excluindo = pendingAction == "delete:${inv.id}"
    Card(modifier = Modifier.fillMaxWidth().then(if (onAbrir != null) Modifier.clickable(onClick = onAbrir) else Modifier)) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // v580 -- mesma ordem dos outros blocos: nome e valor em cima; dados e situação em ícones embaixo.
            com.bragro.mobile.ui.domain.TituloBloco("Número ${inv.numero}${inv.serie?.takeIf { it.isNotBlank() }?.let { " · série $it" } ?: ""}") {
                Text(formatoMoeda(inv.valorTotal), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            if (!inv.erroSefaz.isNullOrBlank()) Text(inv.erroSefaz, style = MaterialTheme.typography.labelSmall, color = com.bragro.mobile.ui.domain.corAtencao())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(inv.emitenteNome ?: inv.destinatarioNome ?: "-", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f, fill = false).padding(end = 6.dp))
                // v491 (plataforma v539) -- tipo em texto neutro e a situação em ícone (toque mostra o nome).
                Text(com.bragro.mobile.ui.domain.exibirTexto(inv.tipo ?: "ENTRADA"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val situacao = if (!inv.statusSefaz.isNullOrBlank()) inv.statusSefaz else inv.status
                val tomSit = when (com.bragro.mobile.ui.domain.statusTone(situacao.orEmpty())) {
                    com.bragro.mobile.ui.domain.Tone.GOOD -> 0; com.bragro.mobile.ui.domain.Tone.WARN -> 1; com.bragro.mobile.ui.domain.Tone.BAD -> 2; null -> 3
                }
                // v584 (mockup aprovado, item 5) -- situação com ícone e palavra na cor dela.
                Row(Modifier.padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    com.bragro.mobile.ui.domain.IconeStatus(tomSit, size = 18.dp, descricao = situacao)
                    Text(com.bragro.mobile.ui.domain.exibirTexto(situacao.orEmpty()), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = com.bragro.mobile.ui.domain.corStatus(tomSit), maxLines = 1)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Emitir só faz sentido pra SAIDA ainda não autorizada -- mesmo
                    // critério de emitirNotaFiscalAction/nfe-client.tsx no site.
                    if (inv.tipo == "SAIDA" && inv.statusSefaz != "AUTORIZADA") {
                        IconButton(onClick = onEmitir, enabled = !emitindo) {
                            if (emitindo) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            else Icon(Icons.Outlined.Send, contentDescription = "Emitir junto à SEFAZ", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    IconButton(onClick = onExcluir, enabled = !excluindo) {
                        if (excluindo) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Outlined.Delete, contentDescription = "Excluir nota", tint = com.bragro.mobile.ui.domain.corAtencao())
                    }
                }
            }
        }
    }
}

/** Versão compacta (uma linha) de InvoiceCard acima, pra vista "Linhas"
 * (achado de auditoria: paridade com a tabela/linhas do site, ver
 * mobileView em nfe-client.tsx). Mesmas ações (Emitir/Excluir), só que sem
 * os blocos internos de status/erro SEFAZ (ficam só no card completo) --
 * o objetivo aqui é caber mais notas na tela pra escanear rápido. */
@Composable
private fun InvoiceRow(
    inv: InvoiceData,
    pendingAction: String?,
    onEmitir: () -> Unit,
    onExcluir: () -> Unit,
    onAbrir: (() -> Unit)? = null,
) {
    val emitindo = pendingAction == "emitir:${inv.id}"
    val excluindo = pendingAction == "delete:${inv.id}"
    Row(
        modifier = Modifier.fillMaxWidth().then(if (onAbrir != null) Modifier.clickable(onClick = onAbrir) else Modifier).padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Nº ${com.bragro.mobile.ui.domain.exibirTexto(inv.numero)}${inv.serie?.takeIf { it.isNotBlank() }?.let { " / $it" } ?: ""}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                (inv.emitenteNome ?: inv.destinatarioNome)?.let { com.bragro.mobile.ui.domain.exibirTexto(it) } ?: "-", // v286 -- sem caixa alta
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Text(
            formatoMoeda(inv.valorTotal),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (inv.tipo == "SAIDA" && inv.statusSefaz != "AUTORIZADA") {
                IconButton(onClick = onEmitir, enabled = !emitindo, modifier = Modifier.size(36.dp)) {
                    if (emitindo) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Outlined.Send, contentDescription = "Emitir junto à SEFAZ", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                }
            }
            IconButton(onClick = onExcluir, enabled = !excluindo, modifier = Modifier.size(36.dp)) {
                if (excluindo) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                else Icon(Icons.Outlined.Delete, contentDescription = "Excluir nota", tint = com.bragro.mobile.ui.domain.corAtencao(), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NovaNotaDialog(
    pending: Boolean,
    initial: InvoiceData? = null,
    ultima: InvoiceData? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String?, String, String, Double, String?) -> Unit,
) {
    // "Copiar última nota" (achado de auditoria, paridade com
    // openDuplicateManual()/nfe-client.tsx no site) -- reabre este MESMO
    // diálogo de "Nova NF-e", só que pré-preenchido com os campos da nota
    // mais recente (numero/dataEmissao inclusive, igual ao site: o usuário
    // ainda ajusta o que for preciso antes de salvar, nunca sobrescreve a
    // nota copiada).
    var numero by remember { mutableStateOf(initial?.numero ?: "") }
    var serie by remember { mutableStateOf(initial?.serie ?: "") }
    var tipo by remember { mutableStateOf(initial?.tipo?.takeIf { it in TIPO_OPTIONS } ?: "ENTRADA") }
    var emitenteNome by remember { mutableStateOf(initial?.emitenteNome ?: "") }
    var valorTotal by remember { mutableStateOf(initial?.let { valorParaCampo(it.valorTotal) } ?: "") }
    var dataEmissao by remember { mutableStateOf(initial?.dataEmissao?.let { isoDateOnly(it) } ?: "") }

    // v263 (mockup v262 aprovado) -- Copiar sai do bloco Ações e fica aqui,
    // na linha do aviso: preenche com a última nota.
    fun copiarUltima() {
        val u = ultima ?: return
        numero = u.numero ?: ""
        serie = u.serie ?: ""
        tipo = u.tipo?.takeIf { it in TIPO_OPTIONS } ?: "ENTRADA"
        emitenteNome = u.emitenteNome ?: ""
        valorTotal = valorParaCampo(u.valorTotal)
        dataEmissao = u.dataEmissao?.let { isoDateOnly(it) } ?: ""
    }

    fun parseValor(s: String): Double =
        s.trim().replace(".", "").replace(",", ".").toDoubleOrNull() ?: s.trim().toDoubleOrNull() ?: 0.0

    val podeSalvar = numero.isNotBlank() && emitenteNome.isNotBlank() && valorTotal.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        // v279 (mockup v338 item 6) -- ícone novo – NF-e ⓘ; ⧉ ✓ ✕ na linha do título.
        modifier = Modifier.fillMaxWidth(0.88f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        title = {
            androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                androidx.compose.foundation.layout.Box(Modifier.weight(1f)) {
                    com.bragro.mobile.ui.domain.TituloJanela(
                        "Nova · NF-e",
                        onFechar = onDismiss,
                        fecharEnabled = !pending,
                        dica = if (initial != null) "Copiada da última nota. Confira os dados." else "Lançamento manual. Preencha os dados da nota.",
                    ) {
                        androidx.compose.material3.IconButton(onClick = { copiarUltima() }, enabled = ultima != null) {
                            com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.ContentCopy, contentDescription = "Copiar última nota", tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp)
                        }
                        com.bragro.mobile.ui.domain.SalvarIcone(
                            onClick = { onConfirm(numero, serie.ifBlank { null }, tipo, emitenteNome, parseValor(valorTotal), dataEmissao.ifBlank { null }) },
                            enabled = podeSalvar,
                            loading = pending,
                            descricao = "Lançar",
                        )
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) {
                OutlinedTextField(value = numero, onValueChange = { numero = it }, label = { Text("Número *") }, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
                OutlinedTextField(value = serie, onValueChange = { serie = it }, label = { Text("Série") }, placeholder = { Text("Opcional") }, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
                StringDropdown(label = "Tipo", value = tipo, options = TIPO_OPTIONS, onSelect = { tipo = it })
                OutlinedTextField(value = emitenteNome, onValueChange = { emitenteNome = it }, label = { Text("Emitente *") }, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
                OutlinedTextField(value = valorTotal, onValueChange = { valorTotal = it }, label = { Text("Valor total *") }, placeholder = { Text("0,00") }, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
                OutlinedTextField(value = dataEmissao, onValueChange = { dataEmissao = it }, label = { Text("Data de emissão") }, placeholder = { Text("AAAA-MM-DD, opcional") }, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
            }
        },
        confirmButton = {},
    )
}

// "Repositório de XML" (Task #655/#644) -- diálogo de filtro por período
// (De/Até, ambos opcionais) antes de baixar o .zip com todos os XMLs no
// intervalo -- mesmo par de campos do site (nfe-client.tsx, "Baixar XMLs
// (lote)"), formato AAAA-MM-DD (mesmo critério de dataEmissao acima).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BaixarXmlLoteDialog(pending: Boolean, onDismiss: () -> Unit, onConfirm: (String?, String?) -> Unit) {
    var inicio by remember { mutableStateOf("") }
    var fim by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Baixar XMLs (lote)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Baixa um .zip com os XMLs. Datas em branco = todas.",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(value = inicio, onValueChange = { inicio = it }, label = { Text("De") }, placeholder = { Text("AAAA-MM-DD, opcional") }, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
                OutlinedTextField(value = fim, onValueChange = { fim = it }, label = { Text("Até") }, placeholder = { Text("AAAA-MM-DD, opcional") }, modifier = Modifier.fillMaxWidth(), colors = appFieldColors())
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(inicio.ifBlank { null }, fim.ifBlank { null }) }, enabled = !pending) {
                if (pending) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Baixar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !pending) { Text("Cancelar") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NfeScreen(onBack: () -> Unit, onConferir: () -> Unit = {}, viewModel: NfeViewModel = viewModel()) {
    val ordem = com.bragro.mobile.ui.domain.rememberOrdem("nfe", padrao = true) // v582
    val carregando by viewModel.carregando
    val erro by viewModel.erro
    val invoices by viewModel.invoices
    val pendingAction by viewModel.pendingAction

    var showNovaNota by remember { mutableStateOf(false) }
    // "Copiar última nota" (achado de auditoria, paridade com
    // duplicateSource/nfe-client.tsx) -- guarda a nota de origem quando o
    // diálogo é aberto pelo ícone Copiar (em vez do FAB "+"); null = diálogo
    // abre em branco, igual antes.
    var copiaOrigem by remember { mutableStateOf<InvoiceData?>(null) }
    // Alternância Linhas/Blocos (achado de auditoria, paridade com
    // mobileView/nfe-client.tsx) -- ver NfeViewMode acima.
    var viewMode by remember { mutableStateOf(NfeViewMode.BLOCOS) }
    var dialogErro by remember { mutableStateOf<String?>(null) }
    var confirmarExclusao by remember { mutableStateOf<InvoiceData?>(null) }
    var mensagemEmissao by remember { mutableStateOf<String?>(null) }
    // "Repositório de XML" (Task #655/#644) -- estado do diálogo De/Até e
    // mensagem de erro própria (sucesso não precisa de mensagem: o próprio
    // menu "Compartilhar" já confirma visualmente que o .zip foi gerado).
    var showXmlLote by remember { mutableStateOf(false) }
    var showCertificado by remember { mutableStateOf(false) }
    var lancAberto by remember { mutableStateOf(true) } // v471 (mockup v502, a) -- registros já aparecem
    var erroXmlLote by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    // v139 -- emissão nativa.
    val formNativo by viewModel.formNativo
    var showEmitir by remember { mutableStateOf(false) }
    var notaNativa by remember { mutableStateOf<InvoiceData?>(null) }
    fun abrirSeNativa(inv: InvoiceData): (() -> Unit)? =
        if (inv.provedorSefaz == "nativo" && (inv.statusSefaz == "AUTORIZADA" || inv.statusSefaz == "CANCELADA")) ({ notaNativa = inv }) else null

    // v583 (mockup aprovado) -- Emitidas x Recebidas.
    val recebidas by viewModel.recebidas
    val erroRecebidas by viewModel.erroRecebidas
    var abaEscolhida by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(-1) }
    // 0 = emitidas, 1 = recebidas; abre em Emitidas quando a fazenda já emite.
    val aba = if (abaEscolhida >= 0) abaEscolhida else if (invoices.any { it.tipo == "SAIDA" }) 0 else 1
    val ordemRecebidas = com.bragro.mobile.ui.domain.rememberOrdem("nfe-recebidas", padrao = true)
    var showImposto by remember { mutableStateOf(false) }
    var erroImposto by remember { mutableStateOf<String?>(null) }
    var recusar by remember { mutableStateOf<kotlinx.serialization.json.JsonObject?>(null) }
    // Roda também na volta da conferência: a nota lançada muda de situação.
    androidx.compose.runtime.LaunchedEffect(aba) { if (aba == 1) viewModel.carregarRecebidas() }

    Scaffold(
        // v215 -- adicionar no botão verde (antes ficava em Operações).
        // v275 (mockup v330) -- sem botão verde: "+" na linha do título.
        topBar = {
            TopAppBar(
                navigationIcon = { com.bragro.mobile.ui.domain.BackNavButton() },
                title = { androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                    // v21 -- ícone verde do módulo ao lado do título.
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
 Text("NF-e", color = MaterialTheme.colorScheme.onSurface) 
                    }
                } },
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    androidx.compose.foundation.layout.Column { /* v478 -- ícones na altura do título (sem o recuo de 16 dp) */ androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                if (formNativo?.get("nativo").txt() == "true") {
                    com.bragro.mobile.ui.domain.NovoIconeTopo(Icons.Outlined.Description, "Emitir NF-e", onClick = { showEmitir = true }, mais = false)
                }
                // v583 -- imposto de 2027 (laranja enquanto falta escolher) e busca na Receita.
                formNativo?.let { f ->
                    val falta = f["crt"].txt() == "3" && f["impostoNovo"].txt().isBlank()
                    com.bragro.mobile.ui.domain.AtalhoTopo(Icons.Outlined.Percent, "Imposto de 2027", cor = if (falta) com.bragro.mobile.ui.domain.corAtencao() else androidx.compose.ui.graphics.Color.Unspecified) { erroImposto = null; showImposto = true }
                }
                com.bragro.mobile.ui.domain.AtalhoTopo(Icons.Outlined.Refresh, "Buscar agora na Receita", girando = pendingAction == "buscarRecebidas") {
                    if (pendingAction == null) { abaEscolhida = 1; viewModel.buscarRecebidas { mensagemEmissao = it } }
                }
                // v488 (mockup aprovado, item 6) -- certificado no topo.
                androidx.compose.material3.IconButton(onClick = { showCertificado = true }) {
                    com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.VerifiedUser, contentDescription = "Certificado digital", tint = MaterialTheme.colorScheme.primary, size = 22.dp)
                }
                com.bragro.mobile.ui.domain.NovoIconeTopo(Icons.Outlined.Receipt, "Nova nota", onClick = { copiaOrigem = null; showNovaNota = true })
            } } /* v275 (mockup v331) -- sem casinha na página inicial do módulo */ } },
            )
        },
        // Ícones do topo e botão flutuante foram para o bloco Ações (padrão v7).
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (mensagemEmissao != null) {
                Surface(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(mensagemEmissao ?: "", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        TextButton(onClick = { mensagemEmissao = null }) { Text("Ok") }
                    }
                }
            }
            if (carregando) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (erro != null) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(erro ?: "", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { viewModel.carregar() }) { Text("Tentar novamente") }
                }
            } else {
                val totalValor = invoices.sumOf { it.valorTotal }
                val nEntrada = invoices.count { (it.tipo ?: "ENTRADA").uppercase() == "ENTRADA" }
                val nSaida = invoices.size - nEntrada
                val nAutorizadas = invoices.count { it.statusSefaz.orEmpty().uppercase().contains("AUTORIZ") }
                val ultimaNota = invoices.firstOrNull()
                val listaRecebidas = recebidas.arr("notas").porData(ordemRecebidas.value) { it["dataEmissao"].txt() }
                // A nota lançada que já aparece no bloco da Receita não se repete embaixo.
                val chaves = listaRecebidas.map { it["chave"].txt() }.toSet()
                val notas = invoices.filter { if (aba == 0) it.tipo == "SAIDA" else it.tipo != "SAIDA" && it.chaveAcesso !in chaves }.porData(ordem.value) { it.dataEmissao }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 26.dp), /* v469 -- margens padrão */
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (!com.bragro.mobile.ui.domain.MONITORAMENTO_DESLIGADO) item(key = "painel") {
                        com.bragro.mobile.ui.domain.PainelMonitoramento(
                            com.bragro.mobile.ui.domain.PainelModulo(
                                titulo = "NF-e",
                                subtitulo = "${invoices.size} notas · ${formatoMoeda(totalValor)}",
                                kpis = listOf(
                                    com.bragro.mobile.ui.domain.PainelKpi("Notas", invoices.size.toDouble(), "numero", null, "registradas", "Registros"),
                                    com.bragro.mobile.ui.domain.PainelKpi("Valor total", totalValor, "moeda", null, "soma das notas", "Registros"),
                                    com.bragro.mobile.ui.domain.PainelKpi("Entradas", nEntrada.toDouble(), "numero", null, "compras", "Registros"),
                                    com.bragro.mobile.ui.domain.PainelKpi("Saídas", nSaida.toDouble(), "numero", null, "$nAutorizadas autorizadas", "Registros"),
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
                                    icon = if (viewMode == NfeViewMode.BLOCOS) com.bragro.mobile.ui.domain.IconesVazados.ViewList else Icons.Outlined.ViewAgenda,
                                    label = if (viewMode == NfeViewMode.BLOCOS) "Linhas" else "Blocos",
                                    onClick = { viewMode = if (viewMode == NfeViewMode.BLOCOS) NfeViewMode.LINHAS else NfeViewMode.BLOCOS; lancAberto = true },
                                )
                                com.bragro.mobile.ui.domain.LabeledIconButton(
                                    icon = com.bragro.mobile.ui.domain.IconesVazados.ViewList,
                                    label = "Registros",
                                    active = lancAberto,
                                    onClick = { lancAberto = !lancAberto },
                                )
                            },
                            operacoes = {
                                com.bragro.mobile.ui.domain.LabeledIconButton(icon = Icons.Outlined.Refresh, label = "Atualizar", onClick = { viewModel.carregar() })
                            },
                            arquivos = {
                                com.bragro.mobile.ui.domain.ExportarMenu {
                                com.bragro.mobile.ui.domain.LabeledIconButton(icon = Icons.Outlined.FolderZip, label = "XML lote", onClick = { showXmlLote = true })
                                com.bragro.mobile.ui.domain.ArquivosTabela("NF-e", listOf("Número", "Série", "Tipo", "Emitente", "Valor", "Emissão", "Status")) {
                                    invoices.map { listOf(it.numero, it.serie.orEmpty(), it.tipo.orEmpty(), it.emitenteNome.orEmpty(), formatoMoeda(it.valorTotal), it.dataEmissao?.take(10)?.let { d -> com.bragro.mobile.ui.domain.isoDateToBr(d) }.orEmpty(), it.statusSefaz ?: it.status) }
                                }
                                }
                            },
                        )
                    }
                    if (false) /* v580 -- título já saiu daqui; item vazio só somava espaço */ item(key = "lanc-header") {
                        com.bragro.mobile.ui.domain.CabecalhoLancamentos(total = invoices.size, aberto = lancAberto, titulo = "Notas") { lancAberto = !lancAberto }
                    }
                    item(key = "abas583") {
                        com.bragro.mobile.ui.domain.AbasBloco(listOf(Icons.Outlined.CallMade to "Emitidas", Icons.Outlined.CallReceived to "Recebidas"), aba) { abaEscolhida = it }
                    }
                    if (aba == 1) {
                        val r = recebidas
                        item(key = "busca583") {
                            if (r != null) BuscaAutomaticaBloco(r) { showCertificado = true }
                            else Text(erroRecebidas ?: "Carregando as notas recebidas…", style = MaterialTheme.typography.bodyMedium)
                        }
                        items(listaRecebidas, key = { "rec" + it["id"].txt() }) { n -> com.bragro.mobile.ui.domain.ComSeta(n === listaRecebidas.first(), ordemRecebidas) {
                            val id = n["id"].txt()
                            NotaRecebidaCard(
                                n, ocupada = pendingAction == "recebida:$id",
                                onConferir = { if (pendingAction == null) viewModel.abrirRecebida(id, onAberta = onConferir) { dialogErro = it } },
                                onRecusar = { recusar = n },
                            )
                        } }
                    }
                    if (notas.isEmpty() && (aba == 0 || listaRecebidas.isEmpty())) item {
                        Text(if (aba == 0) "Nenhuma nota emitida." else "Nenhuma nota lançada ainda.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 16.dp))
                    }
                    if (lancAberto) items(notas, key = { it.id }) { inv -> com.bragro.mobile.ui.domain.ComSeta(inv.id == notas.first().id, ordem) {
                        if (viewMode == NfeViewMode.BLOCOS) {
                            InvoiceCard(
                                inv = inv,
                                pendingAction = pendingAction,
                                onEmitir = { viewModel.emitir(inv.id) { mensagem, _ -> mensagemEmissao = mensagem } },
                                onExcluir = { confirmarExclusao = inv },
                                onAbrir = abrirSeNativa(inv),
                            )
                        } else {
                            Column {
                                InvoiceRow(
                                    inv = inv,
                                    pendingAction = pendingAction,
                                    onEmitir = { viewModel.emitir(inv.id) { mensagem, _ -> mensagemEmissao = mensagem } },
                                    onExcluir = { confirmarExclusao = inv },
                                    onAbrir = abrirSeNativa(inv),
                                )
                                HorizontalDivider()
                            }
                        }
                    } }
                }
            }
        }
    }

    recusar?.let { n ->
        NaoReconhecoJanela(n["numero"].txt(), onCancelar = { recusar = null }, onConfirmar = {
            recusar = null
            viewModel.recusarRecebida(n["id"].txt()) { mensagemEmissao = it }
        })
    }
    val formImposto = formNativo
    if (showImposto && formImposto != null) ImpostoNovoJanela(
        formImposto, salvando = pendingAction == "imposto", erro = erroImposto, onFechar = { showImposto = false },
        onSalvar = { escolha, cnpj -> viewModel.salvarImposto(escolha, cnpj) { e -> if (e == null) { showImposto = false; mensagemEmissao = "Imposto de 2027 salvo." } else erroImposto = e } },
    )

    if (showCertificado) com.bragro.mobile.ui.nfe.CertificadoJanela(onFechar = { showCertificado = false })

    if (showNovaNota) {
        NovaNotaDialog(
            pending = pendingAction == "create",
            initial = copiaOrigem,
            ultima = invoices.firstOrNull(),
            onDismiss = { if (pendingAction != "create") { showNovaNota = false; copiaOrigem = null } },
            onConfirm = { numero, serie, tipo, emitenteNome, valorTotal, dataEmissao ->
                viewModel.criar(numero, serie, tipo, emitenteNome, valorTotal, dataEmissao) { erroMsg ->
                    if (erroMsg == null) { showNovaNota = false; copiaOrigem = null } else dialogErro = erroMsg
                }
            },
        )
    }

    if (dialogErro != null) {
        AlertDialog(
            onDismissRequest = { dialogErro = null },
            title = { Text("Não foi possível concluir") },
            text = { Text(dialogErro ?: "") },
            confirmButton = { TextButton(onClick = { dialogErro = null }) { Text("Ok") } },
        )
    }

    if (showXmlLote) {
        BaixarXmlLoteDialog(
            pending = pendingAction == "downloadLote",
            onDismiss = { if (pendingAction != "downloadLote") showXmlLote = false },
            onConfirm = { inicio, fim ->
                viewModel.baixarXmlLote(inicio, fim) { bytes, erro ->
                    if (bytes != null) {
                        showXmlLote = false
                        shareBinaryFile(context, bytes, "NFe-XMLs-lote.zip", "application/zip")
                    } else {
                        erroXmlLote = erro
                    }
                }
            },
        )
    }

    if (erroXmlLote != null) {
        AlertDialog(
            onDismissRequest = { erroXmlLote = null },
            title = { Text("Não foi possível baixar") },
            text = { Text(erroXmlLote ?: "") },
            confirmButton = { TextButton(onClick = { erroXmlLote = null }) { Text("Ok") } },
        )
    }

    val paraExcluir = confirmarExclusao
    if (paraExcluir != null) {
        com.bragro.mobile.ui.domain.ConfirmarJanela(
            titulo = "Excluir nota fiscal?",
            texto = "Nº ${paraExcluir.numero}. Estoque e Financeiro ficam.",
            onConfirmar = {
                viewModel.excluir(paraExcluir.id) { erroMsg -> dialogErro = erroMsg }
                confirmarExclusao = null
            },
            onCancelar = { confirmarExclusao = null },
        )
    }

    val form = formNativo
    if (showEmitir && form != null) {
        EmitirNfeAppDialog(
            form = form,
            pending = pendingAction == "emitirSaida",
            onDismiss = { showEmitir = false },
            onBuscarCep = { cep, cb -> viewModel.buscarCep(cep, cb) },
            onSalvar = { nota, emitir ->
                viewModel.emitirSaida(nota, emitir) { msg, ok ->
                    if (ok) { showEmitir = false; mensagemEmissao = msg } else dialogErro = msg
                }
            },
        )
    }

    val nativa = notaNativa
    if (nativa != null) {
        AcoesNotaNativaDialog(
            inv = nativa,
            pending = pendingAction?.endsWith(":${nativa.id}") == true,
            onDismiss = { notaNativa = null },
            onDanfe = {
                viewModel.acaoNota("pdf", nativa.id) { r ->
                    r.fold({
                        val bytes = android.util.Base64.decode(it["base64"].txt(), android.util.Base64.DEFAULT)
                        shareBinaryFile(context, bytes, "${nativa.chaveAcesso ?: nativa.numero}.pdf", "application/pdf")
                    }, { dialogErro = it.message })
                }
            },
            onXml = {
                viewModel.acaoNota("xml", nativa.id) { r ->
                    r.fold({ com.bragro.mobile.ui.util.shareTextFile(context, it["nome"].txt().ifBlank { "nota.xml" }, "application/xml", it["xml"].txt()) }, { dialogErro = it.message })
                }
            },
            onTexto = { acao, texto ->
                viewModel.acaoNota(acao, nativa.id, texto) { r ->
                    r.fold({ notaNativa = null; mensagemEmissao = it["mensagem"].txt().ifBlank { "Feito." } }, { dialogErro = it.message })
                }
            },
        )
    }
}

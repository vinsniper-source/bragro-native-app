package com.bragro.mobile.ui.cotacoes

import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.PersonAddAlt
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Timer
import android.app.Application
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import com.bragro.mobile.ui.theme.Button
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.OutlinedButton
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.serialization.json.contentOrNull
import com.bragro.mobile.data.local.LookupEntity
import com.bragro.mobile.data.model.CotacaoComparacaoPropostaData
import com.bragro.mobile.data.model.CotacaoPrecoMedioResponse
import com.bragro.mobile.data.repo.ConfigRepository
import com.bragro.mobile.data.repo.CotacaoMultiItemRepository
import com.bragro.mobile.data.repo.RecordRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Cotações de Fornecedores -- réplica da tela web (cotacao-multi-item-button.tsx).
// Esta tela vira o ÚNICO caminho pra CRIAR uma Cotação no app (editar
// continua na tela genérica de 1 item, DomainFormScreen.kt -- ver
// BRAgroNavHost.kt).
//
// Task #472 (pedido do usuário: "unifique fornecedores e itens em uma só
// página e exclua os botões, adicionar campo de comparação de lógica de
// média de preços"): os dois modos que existiam antes ("Vários itens" = 1
// fornecedor + N itens, e "Comparar fornecedores" = 1 item + N fornecedores,
// task #404) viraram UM só formulário -- "múltiplos itens, cada um com
// múltiplos fornecedores" é um superconjunto dos dois (1 fornecedor + N
// itens = N grupos de 1 proposta cada; 1 item + N fornecedores = 1 grupo de
// N propostas), então o alternador de modo saiu, sem perder nenhum caso de
// uso. Cada grupo agora também mostra o PREÇO MÉDIO HISTÓRICO daquele item
// (média de todas as cotações já lançadas antes desta submissão, ver
// /api/mobile/cotacao-preco-medio) com um indicador de quanto cada proposta
// está acima/abaixo dessa média. Continua chamando DIRETO
// createCotacaoComparacaoAction() no servidor via /api/mobile/cotacao-
// comparacao (1 chamada por grupo) -- nenhuma lógica de negócio duplicada em
// Kotlin (Índice de Vantagem/Avaliação recalculados só no servidor).

// Uma proposta de fornecedor dentro de um grupo (item).
class PropostaLinha {
    var fornecedor by mutableStateOf("")
    var precoUnitario by mutableStateOf("")
    var prazoEntregaDias by mutableStateOf("")
    var condicaoPagamento by mutableStateOf<String?>(null)
    var validadeProposta by mutableStateOf("")
}

// Um "grupo" = 1 item (categoria+item+quantidade+unidade) com sua própria
// lista de propostas de fornecedor -- mesmo raciocínio do site (ver
// cotacao-multi-item-button.tsx). Cobre os dois casos de uso antigos: 1
// fornecedor cotando vários itens (cada item = 1 grupo com 1 proposta) e
// vários fornecedores cotando o MESMO item (1 grupo com N propostas).
class GrupoLinha {
    var categoria by mutableStateOf("")
    var item by mutableStateOf("")
    var quantidade by mutableStateOf("")
    var unidade by mutableStateOf("")
    val propostas = mutableStateListOf(PropostaLinha())
}

private fun hojeIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
private fun hojeBr(): String = com.bragro.mobile.ui.domain.isoDateToBr(hojeIso())

private fun parseDecimal(s: String): Double =
    s.trim().replace("R$", "").replace(" ", "").let { t ->
        // Com vírgula: formato BR ("1.250,50"). Sem vírgula: ponto é decimal ("12.50").
        if (t.contains(",")) t.replace(".", "").replace(",", ".").toDoubleOrNull()
        else t.toDoubleOrNull()
    } ?: 0.0

private fun millisToBrDate(millis: Long): String {
    val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    cal.timeInMillis = millis
    val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
    val mo = cal.get(java.util.Calendar.MONTH) + 1
    val y = cal.get(java.util.Calendar.YEAR)
    return "%02d/%02d/%04d".format(d, mo, y)
}

private fun brDateToMillisOrNull(br: String): Long? {
    val m = Regex("^(\\d{2})/(\\d{2})/(\\d{4})$").find(br.trim()) ?: return null
    val (d, mo, y) = m.destructured
    val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    cal.clear()
    cal.set(y.toInt(), mo.toInt() - 1, d.toInt())
    return cal.timeInMillis
}

/** Chave do cache de preço médio histórico -- mesma convenção do site. */
private fun historicoKey(categoria: String, item: String) = "${categoria.trim()}||${item.trim()}"

private fun isoParaBr(iso: String): String {
    val partes = iso.take(10).split("-")
    return if (partes.size == 3) "${partes[2]}/${partes[1]}/${partes[0]}" else iso
}

class CotacaoMultiItemViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = CotacaoMultiItemRepository(app)
    private val configRepository = ConfigRepository(app)
    private val recordRepository = RecordRepository(app)

    var categoriasOptions = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var itensOptions = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var unidadesOptions = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var formasPgtoOptions = mutableStateOf<List<LookupEntity>>(emptyList())
        private set
    var entidadesOptions = mutableStateOf<List<LookupEntity>>(emptyList())
        private set

    var data by mutableStateOf(hojeBr())
    var observacoes by mutableStateOf("")
    val grupos = mutableStateListOf(GrupoLinha())

    // Preço médio histórico por item (task #472), cacheado por
    // "categoria||item" pra não repetir a mesma chamada de rede enquanto o
    // usuário edita outros campos do mesmo grupo. Valor null na resposta
    // (ok=false, ex. sem conexão) é tratado como "sem histórico disponível
    // agora", não como erro bloqueante do formulário.
    val historico = mutableStateMapOf<String, CotacaoPrecoMedioResponse?>()
    // Set comum (nao precisa ser observavel pelo Compose -- so evita
    // disparar 2 chamadas de rede pro mesmo item, nunca eh lido por
    // nenhum @Composable).
    private val historicoLoading = mutableSetOf<String>()

    fun buscarHistoricoSeNecessario(categoria: String, item: String) {
        val cat = categoria.trim()
        val it = item.trim()
        if (cat.isEmpty() || it.isEmpty()) return
        val key = historicoKey(cat, it)
        if (historico.containsKey(key) || historicoLoading.contains(key)) return
        historicoLoading.add(key)
        viewModelScope.launch {
            historico[key] = repository.precoMedioHistorico(cat, it)
            historicoLoading.remove(key)
        }
    }

    var pending = mutableStateOf(false)
        private set
    var errorMessage = mutableStateOf<String?>(null)
        private set
    var successMessage = mutableStateOf<String?>(null)
        private set

    /** "+Criar" (Task #869) -- mesmo motor quick-create-lookup usado em
     * Prescrição/Pedidos, aplicado às 5 listas suspensas deste formulário
     * (categoria/item/unidade/forma de pagamento/fornecedor). */
    fun quickCreateLookupOption(category: String, rawValue: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            val result = com.bragro.mobile.data.repo.ModuleActionsRepository(getApplication()).run(
                "quick-create-lookup", domainId = "cotacoesfornecedores", category = category, rawValue = rawValue,
            )
            val value = (result?.get("value") as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull
            if (!value.isNullOrBlank()) {
                fun merge(current: List<LookupEntity>) =
                    if (current.any { it.value == value }) current
                    else (current + LookupEntity(category, value, value, current.size)).sortedBy { it.label }
                when (category) {
                    "categorias_cotacao" -> categoriasOptions.value = merge(categoriasOptions.value)
                    "itens_estoque" -> itensOptions.value = merge(itensOptions.value)
                    "unidades" -> unidadesOptions.value = merge(unidadesOptions.value)
                    "formas_pgto" -> formasPgtoOptions.value = merge(formasPgtoOptions.value)
                    "entidades_financeiro" -> entidadesOptions.value = merge(entidadesOptions.value)
                }
                onDone(value)
            } else {
                onDone(null)
            }
        }
    }

    // v439 (mockup aprovado) -- itens primeiro, depois fornecedores: o fornecedor j é a proposta j
    // de TODOS os itens (mesmo fornecedor/prazo/pagamento/validade; preço por item).
    // v580 -- já abre com dois fornecedores (igual à plataforma); mais, só pelo ícone.
    var nFornecedores by mutableStateOf(2)
        private set
    private fun novaProposta(j: Int) = PropostaLinha().also { n ->
        grupos.firstOrNull()?.propostas?.getOrNull(j)?.let { o ->
            n.fornecedor = o.fornecedor; n.prazoEntregaDias = o.prazoEntregaDias
            n.condicaoPagamento = o.condicaoPagamento; n.validadeProposta = o.validadeProposta
        }
    }
    fun syncPropostas() {
        grupos.forEach { g -> while (g.propostas.size < nFornecedores) g.propostas.add(novaProposta(g.propostas.size)) }
    }
    fun qtdDe(g: GrupoLinha): Double = parseDecimal(g.quantidade).takeIf { it > 0 } ?: 1.0
    fun totalDe(j: Int): Double = grupos.sumOf { g -> (g.propostas.getOrNull(j)?.let { parseDecimal(it.precoUnitario) } ?: 0.0) * qtdDe(g) }
    fun fornecedorDe(j: Int): PropostaLinha? = grupos.firstOrNull()?.propostas?.getOrNull(j)
    fun setFornecedor(j: Int, v: String) {
        syncPropostas(); grupos.forEach { it.propostas[j].fornecedor = v }
    }
    fun setPrazo(j: Int, v: String) { syncPropostas(); grupos.forEach { it.propostas[j].prazoEntregaDias = v } }
    fun setPagamento(j: Int, v: String?) { syncPropostas(); grupos.forEach { it.propostas[j].condicaoPagamento = v } }
    fun setValidade(j: Int, v: String) { syncPropostas(); grupos.forEach { it.propostas[j].validadeProposta = v } }
    /** v460 (mockup v469) -- ＋ no título do bloco Fornecedor. */
    fun addFornecedor() { nFornecedores++; syncPropostas() }

    fun removeFornecedor(j: Int) {
        if (nFornecedores <= 1) return
        grupos.forEach { g -> if (j < g.propostas.size && g.propostas.size > 1) g.propostas.removeAt(j) }
        nFornecedores--
    }

    fun addGrupo() {
        val g = GrupoLinha(); g.propostas.clear()
        grupos.add(g); syncPropostas()
    }

    fun removeGrupo(gi: Int) {
        if (grupos.size > 1) grupos.removeAt(gi)
    }

    fun addProposta(gi: Int) {
        grupos[gi].propostas.add(PropostaLinha())
    }

    // v438 (mockup aprovado) -- blocos em sequência: escolheu o fornecedor da ÚLTIMA proposta do
    // item -> já abre a próxima proposta; escolheu o item do ÚLTIMO bloco -> já abre o próximo item.
    // Blocos vazios no fim não são salvos (ver gruposValidos / propostasValidas).


    // v292 (mockup v384c) -- ⧉ copiar item (com as propostas) e ⧉ copiar proposta.
    private fun PropostaLinha.copia() = PropostaLinha().also {
        it.fornecedor = fornecedor; it.precoUnitario = precoUnitario; it.prazoEntregaDias = prazoEntregaDias
        it.condicaoPagamento = condicaoPagamento; it.validadeProposta = validadeProposta
    }
    fun copiarGrupo(gi: Int) {
        val o = grupos[gi]
        val n = GrupoLinha().also { it.categoria = o.categoria; it.item = o.item; it.quantidade = o.quantidade; it.unidade = o.unidade }
        n.propostas.clear()
        o.propostas.forEach { n.propostas.add(it.copia()) }
        grupos.add(gi + 1, n)
    }
    fun copiarProposta(gi: Int, pi: Int) {
        val ps = grupos[gi].propostas
        ps.add(pi + 1, ps[pi].copia())
    }

    /** "Preencher com foto": lê a proposta do fornecedor e preenche o
     * primeiro item/proposta (ou o primeiro ainda vazio). Só pré-preenche. */
    suspend fun aplicarOcrFoto(fotoUrl: String): String? {
        val r = com.bragro.mobile.data.repo.OcrFotoRepository(getApplication()).lerGenerico("cotacoesfornecedores", fotoUrl)
        val c = r.campos
        if (!r.ok || c.isNullOrEmpty()) return r.mensagem ?: r.error ?: "Não consegui ler nenhum campo desta foto."
        fun v(k: String) = c[k]?.takeIf { it.isNotBlank() }
        val g = grupos.firstOrNull { it.item.isBlank() } ?: GrupoLinha().also { grupos.add(it); syncPropostas() }
        v("data")?.let { data = com.bragro.mobile.ui.domain.isoDateToBr(com.bragro.mobile.ui.domain.isoDateOnly(it)) }
        v("categoria")?.let { g.categoria = it }
        v("item")?.let { g.item = it }
        v("quantidade")?.let { g.quantidade = it }
        v("unidade")?.let { g.unidade = it }
        val p = g.propostas.first()
        v("fornecedor")?.let { p.fornecedor = it }
        v("precoUnitario")?.let { p.precoUnitario = it }
        v("prazoEntregaDias")?.let { p.prazoEntregaDias = it }
        v("condicaoPagamento")?.let { p.condicaoPagamento = it }
        v("validadeProposta")?.let { p.validadeProposta = com.bragro.mobile.ui.domain.isoDateToBr(com.bragro.mobile.ui.domain.isoDateOnly(it)) }
        v("observacoes")?.let { observacoes = it }
        return r.mensagem ?: "${c.size} campo(s) lido(s). Confira."
    }

    fun removeProposta(gi: Int, pi: Int) {
        val propostas = grupos[gi].propostas
        if (propostas.size > 1) propostas.removeAt(pi)
    }

    private fun GrupoLinha.propostasValidas() = propostas.filter { it.fornecedor.isNotBlank() && parseDecimal(it.precoUnitario) > 0.0 }

    private fun gruposValidos() = grupos.filter { it.categoria.isNotBlank() && it.item.isNotBlank() && it.propostasValidas().isNotEmpty() }

    fun totalPropostasValidas(): Int = gruposValidos().sumOf { it.propostasValidas().size }

    fun podeSalvar(): Boolean = data.isNotBlank() && gruposValidos().isNotEmpty()

    init {
        syncPropostas()
        viewModelScope.launch {
            categoriasOptions.value = configRepository.lookupsByCategory("categorias_cotacao").sortedBy { it.label }
            itensOptions.value = configRepository.lookupsByCategory("itens_estoque").sortedBy { it.label }
            unidadesOptions.value = configRepository.lookupsByCategory("unidades").sortedBy { it.label }
            formasPgtoOptions.value = configRepository.lookupsByCategory("formas_pgto").sortedBy { it.label }
            entidadesOptions.value = configRepository.lookupsByCategory("entidades_financeiro").sortedBy { it.label }
        }
    }

    fun reset() {
        data = hojeBr()
        observacoes = ""
        grupos.clear(); grupos.add(GrupoLinha()); nFornecedores = 2; syncPropostas()
        historico.clear()
        successMessage.value = null
        errorMessage.value = null
    }

    fun submit() {
        if (!podeSalvar()) return
        val validos = gruposValidos()
        pending.value = true
        errorMessage.value = null
        viewModelScope.launch {
            var total = 0
            var erro: String? = null
            var offline = false
            for (g in validos) {
                val resultado = repository.criarComparacao(
                    data = com.bragro.mobile.ui.domain.brDateToIso(data),
                    categoria = g.categoria,
                    item = g.item,
                    quantidade = g.quantidade.takeIf { it.isNotBlank() }?.let { parseDecimal(it) },
                    unidade = g.unidade.ifBlank { null },
                    observacoes = observacoes.trim().ifBlank { null },
                    propostas = g.propostasValidas().map {
                        CotacaoComparacaoPropostaData(
                            fornecedor = it.fornecedor.trim(),
                            precoUnitario = parseDecimal(it.precoUnitario),
                            prazoEntregaDias = it.prazoEntregaDias.takeIf { v -> v.isNotBlank() }?.let { v -> parseDecimal(v) },
                            condicaoPagamento = it.condicaoPagamento,
                            validadeProposta = it.validadeProposta.takeIf { v -> v.isNotBlank() }?.let { v -> com.bragro.mobile.ui.domain.brDateToIso(v) },
                        )
                    },
                )
                if (resultado == null || !resultado.ok) {
                    erro = resultado?.error ?: "Erro ao lançar a cotação."
                    break
                }
                if (resultado.savedOffline) offline = true
                total += resultado.count ?: g.propostasValidas().size
            }
            pending.value = false
            if (erro != null) {
                errorMessage.value = erro
                return@launch
            }
            successMessage.value = if (offline) {
                "$total proposta(s) salva(s). Envia quando houver internet."
            } else if (validos.size > 1) {
                "$total proposta(s) lançada(s) em ${validos.size} itens."
            } else {
                "$total proposta(s) lançada(s)."
            }
        }
    }
}

/** Texto do preço médio histórico do item (task #472) -- mesmo texto do
 * site, adaptado. hist == null pode significar "ainda carregando" OU "a
 * chamada falhou" (repository.precoMedioHistorico devolve null em qualquer
 * falha de rede); nos dois casos mostramos "Calculando..." em vez de tentar
 * distinguir, já que uma nova tentativa acontece sozinha na próxima
 * recomposição com a mesma chave (ela não fica marcada como já buscada). */
private fun historicoTexto(hist: CotacaoPrecoMedioResponse?): String {
    if (hist == null) return "Calculando preço médio histórico..."
    if (!hist.ok || hist.amostras == null || hist.amostras == 0) return "Sem cotações anteriores."
    val media = hist.mediaPreco ?: return "Sem cotações anteriores."
    val plural = hist.amostras > 1
    val dataTxt = hist.ultimaData?.let { ", última em ${isoParaBr(it)}" } ?: ""
    return "Preço médio histórico: R$ ${"%.2f".format(media)} (${hist.amostras} cotação${if (plural) "ões" else ""} anterior${if (plural) "es" else ""}$dataTxt)"
}

/** v580 (mockup aprovado, tela 29) -- célula sem rótulo: o nome do campo aparece dentro dela enquanto está vazia. */
@Composable
private fun Celula(nome: String, valor: String, modifier: Modifier = Modifier, icone: androidx.compose.ui.graphics.vector.ImageVector? = null, onIcone: (() -> Unit)? = null, numero: Boolean = false, onChange: (String) -> Unit) {
    CelulaCompacta {
        OutlinedTextField(
            value = valor, onValueChange = onChange, modifier = modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text(nome, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = icone?.let { i -> { com.bragro.mobile.ui.domain.IconeNegrito(i, contentDescription = nome, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 14.dp, modifier = if (onIcone != null) Modifier.clickable { onIcone() } else Modifier) } },
            keyboardOptions = if (numero) androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal) else androidx.compose.foundation.text.KeyboardOptions.Default,
            colors = appFieldColors(),
        )
    }
}

@Composable
private fun CelulaCompacta(conteudo: @Composable () -> Unit) {
    androidx.compose.runtime.CompositionLocalProvider(
        com.bragro.mobile.ui.theme.LocalNomeAoLado provides true,
        com.bragro.mobile.ui.theme.LocalCampoCompacto provides true,
        content = conteudo,
    )
}

@Composable
private fun CelulaLista(nome: String, valor: String, opcoes: List<LookupEntity>, modifier: Modifier = Modifier, icone: androidx.compose.ui.graphics.vector.ImageVector? = null, vazio: Boolean = false, onCriar: (String) -> Unit, onEscolher: (String) -> Unit) {
    CelulaCompacta {
        SearchableDropdownField(
            value = valor,
            label = nome,
            options = remember(opcoes) { opcoes.map { it.value to it.label } },
            onSelect = onEscolher,
            modifier = modifier,
            placeholder = nome,
            emptyOptionLabel = if (vazio) " " else null,
            onCreate = onCriar,
            leadingIcon = icone?.let { i -> { com.bragro.mobile.ui.domain.IconeNegrito(i, contentDescription = nome, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 14.dp) } },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EscolherData(atual: String, onFechar: () -> Unit, onEscolher: (String) -> Unit) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = brDateToMillisOrNull(atual) ?: System.currentTimeMillis())
    DatePickerDialog(
        onDismissRequest = onFechar,
        confirmButton = { TextButton(onClick = { pickerState.selectedDateMillis?.let { onEscolher(millisToBrDate(it)) }; onFechar() }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onFechar) { Text("Cancelar") } },
    ) {
        com.bragro.mobile.ui.theme.OcultarBarraNaJanela() // v581
        DatePicker(state = pickerState, colors = com.bragro.mobile.ui.theme.appDatePickerColors())
    }
}

private fun brl(v: Double): String = java.text.NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(v).replace('\u00A0', ' ')

/** Mesma conta do site: índice preço/prazo conforme a Prioridade; menor índice ganha. -1 = sem comparação ainda. */
private fun melhorFornecedor(vm: CotacaoMultiItemViewModel, prioridade: String?): Int {
    val (pPreco, pPrazo) = when (prioridade) { "preco" -> 1.0 to 0.0; "equilibrado" -> 0.5 to 0.5; "prazo60" -> 0.4 to 0.6; "prazo" -> 0.0 to 1.0; else -> 0.6 to 0.4 }
    val ativos = (0 until vm.nFornecedores).map { Triple(it, vm.totalDe(it), parseDecimal(vm.fornecedorDe(it)?.prazoEntregaDias.orEmpty())) }.filter { it.second > 0 }
    if (ativos.size < 2) return -1
    val mediaT = ativos.sumOf { it.second } / ativos.size
    val prazos = ativos.map { it.third }.filter { it > 0 }
    val mediaP = if (prazos.isEmpty()) 0.0 else prazos.average()
    return ativos.minByOrNull { (_, t, p) -> (if (mediaT > 0) t / mediaT else 1.0) * pPreco + (if (mediaP > 0 && p > 0) p / mediaP else 1.0) * pPrazo }!!.first
}

/** Bloco de um fornecedor: nome + lixeira, Prazo | Pagto. | Validade e o total à direita. O melhor fica verde. */
@Composable
private fun FornecedorCard(
    j: Int,
    melhor: Boolean,
    entidadesOptions: List<LookupEntity>,
    formasPgtoOptions: List<LookupEntity>,
    viewModel: CotacaoMultiItemViewModel,
) {
    val base = viewModel.fornecedorDe(j) ?: return
    var escolherData by remember { mutableStateOf(false) }
    val forma = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    val fundo = if (melhor) androidx.compose.ui.graphics.lerp(com.bragro.mobile.ui.theme.blocoCor(), com.bragro.mobile.ui.theme.corEscolhido().second, 0.6f) else com.bragro.mobile.ui.theme.blocoCor()
    Column(
        Modifier.fillMaxWidth().then(com.bragro.mobile.ui.theme.haloBloco(forma, if (melhor) 0 else -1)).background(fundo, forma).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CelulaLista("Fornecedor", base.fornecedor, entidadesOptions, Modifier.weight(1f), onCriar = { raw -> viewModel.quickCreateLookupOption("entidades_financeiro", raw) { value -> value?.let { viewModel.setFornecedor(j, it) } } }) { viewModel.setFornecedor(j, it) }
            if (melhor) com.bragro.mobile.ui.domain.SeloIcone("Melhor proposta", "ok")
            if (viewModel.nFornecedores > 1) IconButton(onClick = { viewModel.removeFornecedor(j) }, modifier = Modifier.size(32.dp)) {
                com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Delete, contentDescription = "Remover fornecedor", tint = com.bragro.mobile.ui.domain.corAtencao(), size = 18.dp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Celula("Prazo", base.prazoEntregaDias, Modifier.weight(1f), Icons.Outlined.Timer, numero = true) { viewModel.setPrazo(j, it) }
            CelulaLista("Pagto.", base.condicaoPagamento.orEmpty(), formasPgtoOptions, Modifier.weight(1f), Icons.Outlined.CreditCard, vazio = true, onCriar = { raw -> viewModel.quickCreateLookupOption("formas_pgto", raw) { value -> value?.let { viewModel.setPagamento(j, it) } } }) { viewModel.setPagamento(j, it.ifBlank { null }) }
            Celula("Validade", base.validadeProposta, Modifier.weight(1.25f), Icons.Outlined.CalendarMonth, onIcone = { escolherData = true }) { viewModel.setValidade(j, it) }
        }
        Text(brl(viewModel.totalDe(j)), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = if (melhor) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, textAlign = androidx.compose.ui.text.style.TextAlign.End, modifier = Modifier.fillMaxWidth())
    }
    if (escolherData) EscolherData(base.validadeProposta, { escolherData = false }) { viewModel.setValidade(j, it) }
}

/** Um item da cotação: nome + lixeira, Categoria | Qtd | Un. e uma linha de preço por fornecedor. */
@Composable
private fun GrupoCard(
    grupo: GrupoLinha,
    categoriasOptions: List<LookupEntity>,
    itensOptions: List<LookupEntity>,
    unidadesOptions: List<LookupEntity>,
    entidadesOptions: List<LookupEntity>,
    viewModel: CotacaoMultiItemViewModel,
    onRemoveGrupo: (() -> Unit)?,
) {
    LaunchedEffect(grupo.categoria, grupo.item) { viewModel.buscarHistoricoSeNecessario(grupo.categoria, grupo.item) }
    val temItem = grupo.categoria.isNotBlank() && grupo.item.isNotBlank()
    val hist = if (temItem) viewModel.historico[historicoKey(grupo.categoria, grupo.item)] else null
    com.bragro.mobile.ui.domain.BlocoInterno(espaco = 11.dp) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CelulaLista("Item", grupo.item, itensOptions, Modifier.weight(1f), onCriar = { raw -> viewModel.quickCreateLookupOption("itens_estoque", raw) { value -> value?.let { grupo.item = it } } }) { grupo.item = it }
            if (onRemoveGrupo != null) IconButton(onClick = onRemoveGrupo, modifier = Modifier.size(32.dp)) {
                com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Delete, contentDescription = "Remover item", tint = com.bragro.mobile.ui.domain.corAtencao(), size = 18.dp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            CelulaLista("Categoria", grupo.categoria, categoriasOptions, Modifier.weight(1.3f), onCriar = { raw -> viewModel.quickCreateLookupOption("categorias_cotacao", raw) { value -> value?.let { grupo.categoria = it } } }) { grupo.categoria = it }
            Celula("Qtd", grupo.quantidade, Modifier.weight(1f), numero = true) { grupo.quantidade = it }
            CelulaLista("Un.", grupo.unidade, unidadesOptions, Modifier.weight(0.9f), vazio = true, onCriar = { raw -> viewModel.quickCreateLookupOption("unidades", raw) { value -> value?.let { grupo.unidade = it } } }) { grupo.unidade = it }
        }
        val precos = (0 until viewModel.nFornecedores).map { grupo.propostas.getOrNull(it)?.let { p -> parseDecimal(p.precoUnitario) } ?: 0.0 }
        val comPreco = precos.filter { it > 0 }
        val menor = if (comPreco.size > 1) comPreco.min() else null
        repeat(viewModel.nFornecedores) { j ->
            val p = grupo.propostas.getOrNull(j) ?: return@repeat
            val nome = entidadesOptions.firstOrNull { it.value == p.fornecedor }?.label ?: p.fornecedor
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (nome.isBlank()) "Fornecedor ${j + 1}" else com.bragro.mobile.ui.domain.exibirTexto(nome, true), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                androidx.compose.foundation.layout.Box(Modifier.width(84.dp)) { Celula("0,00", p.precoUnitario, numero = true) { p.precoUnitario = it } }
                Text(
                    if (precos[j] > 0) brl(precos[j] * viewModel.qtdDe(grupo)) else "—", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
                    color = if (menor != null && precos[j] == menor) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End, modifier = Modifier.widthIn(min = 70.dp),
                )
            }
        }
        if (temItem) Text(historicoTexto(hist), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CotacaoMultiItemScreen(onBack: () -> Unit, viewModel: CotacaoMultiItemViewModel = viewModel()) {
    val categoriasOptions by viewModel.categoriasOptions
    val itensOptions by viewModel.itensOptions
    val unidadesOptions by viewModel.unidadesOptions
    val formasPgtoOptions by viewModel.formasPgtoOptions
    val entidadesOptions by viewModel.entidadesOptions
    val pending by viewModel.pending
    val errorMessage by viewModel.errorMessage
    val successMessage by viewModel.successMessage
    var prioridade by remember { mutableStateOf<String?>(null) }
    var prioridadeAberta by remember { mutableStateOf(false) }
    var recargaPrio by remember { mutableStateOf(0) }
    if (prioridadeAberta) com.bragro.mobile.ui.domain.PrioridadeCotacaoDialog(onDismiss = { prioridadeAberta = false }) { recargaPrio++ }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                },
                title = { androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                    // v21 -- ícone verde do módulo ao lado do título.
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
                        // v274 (mockup v329) -- sem ícone ao lado do título.

                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        com.bragro.mobile.ui.domain.TituloDuplo("Novo · Cotações", maxSp = 19f) // v580
                    }
                
                    }
                } },
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) { /* v276 (mockup v333) -- sem o ícone com "+" no formulário */ // v274 (mockup v329)
                    // v458 (mockup v460 aprovado) -- câmera na mesma linha dos outros ícones.
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        com.bragro.mobile.ui.domain.PrioridadeCotacaoAtalho(recargaPrio, onValor = { prioridade = it }) { prioridadeAberta = true }
                    }
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        com.bragro.mobile.ui.domain.OcrFotoButton(label = "Preencher com foto da proposta", somenteIcone = true) { url -> viewModel.aplicarOcrFoto(url) }
                    }
                    com.bragro.mobile.ui.domain.SalvarTopo(onClick = { viewModel.submit() }, enabled = successMessage == null && viewModel.podeSalvar(), loading = pending, descricao = "Lançar propostas")
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        val dispFechar = androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
                        com.bragro.mobile.ui.domain.FecharIcone(onClick = { dispFechar?.onBackPressed() })
                        }
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))
                            com.bragro.mobile.ui.domain.HomeNavButton() // v275 (mockup v331) -- ✕ volta ao módulo, ⌂ vai ao Início
                    } } },
            )
        },
    ) { padding ->
        if (successMessage != null) {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Cotação lançada com sucesso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(successMessage ?: "", style = MaterialTheme.typography.bodySmall)
                    }
                }
                com.bragro.mobile.ui.domain.BotaoBloco("Lançar outra cotação", null) { viewModel.reset() }
            }
            return@Scaffold
        }

        val melhor = melhorFornecedor(viewModel, prioridade)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (errorMessage != null) {
                item { Text(errorMessage ?: "", color = com.bragro.mobile.ui.domain.corAtencao(), style = MaterialTheme.typography.bodySmall) }
            }
            item {
                var showPicker by remember { mutableStateOf(false) }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Celula("Data", viewModel.data, Modifier.weight(1f), Icons.Outlined.CalendarMonth, onIcone = { showPicker = true }) { viewModel.data = it }
                    Celula("Observações", viewModel.observacoes, Modifier.weight(1f)) { viewModel.observacoes = it }
                }
                if (showPicker) EscolherData(viewModel.data, { showPicker = false }) { viewModel.data = it }
            }
            item {
                com.bragro.mobile.ui.domain.TituloBloco("Fornecedores", tamanho = 14f) {
                    IconButton(onClick = { viewModel.addFornecedor() }, modifier = Modifier.size(32.dp)) {
                        com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.PersonAddAlt, contentDescription = "Adicionar fornecedor", tint = MaterialTheme.colorScheme.primary, size = 20.dp)
                    }
                }
            }
            items(viewModel.nFornecedores) { j -> FornecedorCard(j, melhor == j, entidadesOptions, formasPgtoOptions, viewModel) }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        viewModel.grupos.forEachIndexed { gi, g ->
                            GrupoCard(g, categoriasOptions, itensOptions, unidadesOptions, entidadesOptions, viewModel, onRemoveGrupo = if (viewModel.grupos.size > 1) ({ viewModel.removeGrupo(gi) }) else null)
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            IconButton(onClick = { viewModel.addGrupo() }, modifier = Modifier.size(34.dp)) {
                                com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.AddCircleOutline, contentDescription = "Adicionar item", tint = MaterialTheme.colorScheme.primary, size = 22.dp)
                            }
                            val totais = (0 until viewModel.nFornecedores).map { viewModel.totalDe(it) }
                            Text(brl(if (melhor >= 0) totais[melhor] else totais.firstOrNull { it > 0 } ?: 0.0), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (melhor >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

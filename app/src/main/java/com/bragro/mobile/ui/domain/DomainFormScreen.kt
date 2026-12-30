package com.bragro.mobile.ui.domain

import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Lock

import androidx.compose.material.icons.outlined.Save
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Check
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import com.bragro.mobile.ui.util.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.WaterDrop
import com.bragro.mobile.ui.theme.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TextButton
import com.bragro.mobile.ui.theme.TopoBarra as TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.layoutId
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.local.LookupEntity
import com.bragro.mobile.data.model.ColumnConfig
import com.bragro.mobile.data.model.DomainConfig
import com.bragro.mobile.data.repo.ConfigRepository
import com.bragro.mobile.data.repo.ModuleActionsRepository
import com.bragro.mobile.data.repo.RecordRepository
import com.bragro.mobile.data.repo.SaveResult
import com.bragro.mobile.ui.theme.BrGreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive

/** v64 -- valor reservado da linha "Mostrar todas (N)" das listas dependentes. */
const val OPCAO_TODAS = "__todas__"

class DomainFormViewModel(app: Application) : AndroidViewModel(app) {
    private val configRepository = ConfigRepository(app)
    private val recordRepository = RecordRepository(app)

    var config = mutableStateOf<DomainConfig?>(null)
        private set
    var lookupsByCategory = mutableStateOf<Map<String, List<LookupEntity>>>(emptyMap())
        private set
    var saving = mutableStateOf(false)
        private set
    var errorMessage = mutableStateOf<String?>(null)
        private set
    var offlineNotice = mutableStateOf<String?>(null)
        private set
    // "Copiar último registro" (Task #51/#77) -- só faz sentido ao CRIAR
    // (recordId == null); guarda o registro mais recente do módulo pra poder
    // pré-preencher o formulário com um toque, mesmo mecanismo genérico do
    // site (data-table.tsx), sem exceção por domínio.
    var lastRecord = mutableStateOf<Map<String, String?>?>(null)
        private set
    // Campos calculados pelo servidor (rateio, vencimento, líquido, status
    // etc.) -- só leitura, NUNCA entram em `fields` (que é o que vai no
    // corpo do save()), mesmo critério do site (record-form.tsx): aparecem
    // na tela pra consulta, "—" até o primeiro Salvar num registro novo,
    // mas quem preenche de verdade é o service layer do servidor. Pedido do
    // usuário: "coloque todos os campos até os que são calculados
    // automaticamente na ordem correta da operação em todos os módulos".
    var computedValues = mutableStateOf<Map<String, String>>(emptyMap())
        private set
    // v57 -- prévia dos campos automáticos (servidor, mesma conta do salvar).
    var previa = mutableStateOf<Map<String, String>>(emptyMap())
        private set
    var previaDicas = mutableStateOf<Map<String, String>>(emptyMap())
        private set
    var previaFalta = mutableStateOf<String?>(null)
        private set

    // Fazendas reais (cache local, ver ConfigRepository.farms()) -- pedido
    // do usuário ("em pragas o campo fazenda... deixar apenas fazendas e
    // excluir as que já não existem mais" / "em clima adicione na lista
    // suspensa apenas as fazendas habilitadas"). O campo "fazenda" (só
    // existe em Pragas e Clima, ver registry.ts) usava lookupCategory
    // "locais" -- uma lista de texto livre digitada manualmente em Base de
    // Dados, sem NENHUMA relação com o cadastro real de fazendas, então
    // nunca refletia exclusão/desativação. /api/mobile/bootstrap já filtra
    // `ativo: true` ao montar essa lista (ver route.ts), então usar farms
    // aqui resolve os dois pedidos de uma vez, sempre em dia sozinho.
    var farms = mutableStateOf<List<com.bragro.mobile.data.local.FarmEntity>>(emptyList())
        private set

    val fields = mutableStateMapOf<String, String>()

    /** Vários itens no mesmo registro/O.S. (padrão Safra da plataforma,
     * MULTI_ITEM em record-form.tsx): o 1º item usa os campos normais; cada
     * linha extra vira um registro com o mesmo cabeçalho ao salvar. */
    val itensExtras = androidx.compose.runtime.mutableStateListOf<androidx.compose.runtime.snapshots.SnapshotStateMap<String, String>>()
    fun addItemExtra() { itensExtras.add(mutableStateMapOf()) }
    /** v460 (mockup v469) -- ＋ no título de cada item: novo item logo abaixo dele. */
    fun inserirItemExtra(pos: Int) { itensExtras.add(pos.coerceIn(0, itensExtras.size), mutableStateMapOf()) }
    // v1.6.22 (mockup v127) -- ⧉ Copiar: duplica o item (principal ou extra) logo abaixo, sem o id gravado.
    fun copiarItemExtra(i: Int) {
        if (i !in itensExtras.indices) return
        val m = mutableStateMapOf<String, String>()
        itensExtras[i].forEach { (k, v) -> if (k != ID_EXTRA) m[k] = v }
        itensExtras.add(i + 1, m)
    }
    fun copiarItemPrincipal(chaves: List<String>) {
        val m = mutableStateMapOf<String, String>()
        chaves.forEach { k -> fields[k]?.takeIf { it.isNotBlank() }?.let { m[k] = it } }
        itensExtras.add(0, m)
    }
    // v1.6.18 (mockup v122) -- itens já gravados da mesma O.S. (editar) e os removidos.
    val itensRemovidos = mutableListOf<String>()
    fun removeItemExtra(i: Int) {
        if (i in itensExtras.indices) {
            itensExtras[i][ID_EXTRA]?.takeIf { it.isNotBlank() }?.let { itensRemovidos.add(it) }
            itensExtras.removeAt(i)
        }
    }

    // Guarda domainId/recordId da carga atual -- preview de O.S. (ver
    // refreshOsPreview()) precisa deles fora de load() pra poder ser
    // rechamado quando o usuário troca a fazenda (setField("local")),
    // mesmo comportamento reativo do site (useEffect [localValue] em
    // record-form.tsx).
    private var currentDomainId: String? = null
    private var currentRecordId: String? = null

    /** Exposto pra "+Criar" (FormField "select" branch) saber pra qual
     * domainId mandar quickCreateLookupItemAction -- currentDomainId em si
     * continua privado (setado só por load()), esta é só a leitura pública. */
    val domainId: String? get() = currentDomainId
    // v99 -- registro em edição (null = novo).
    val recordIdAtual: String? get() = currentRecordId

    /** Mescla um item recém-criado via "+Criar" na categoria correspondente
     * de lookupsByCategory -- feedback imediato na lista sem precisar
     * recarregar o formulário inteiro, mesmo padrão do "extraLookupOptions"
     * do site (record-form.tsx). Ordena por nome, sem duplicar se por algum
     * motivo o valor já estiver na lista (ex.: reaproveitou um existente). */
    fun addQuickCreatedLookup(category: String, value: String) {
        val current = lookupsByCategory.value[category].orEmpty()
        if (current.any { it.value == value }) return
        val updated = (current + LookupEntity(category, value, value, current.size)).sortedBy { it.label }.let { l -> if (category == "periodos_pagamento") l.sortedBy { ParcelasCalc.ordemPeriodo(it.value) } else l }
        lookupsByCategory.value = lookupsByCategory.value + (category to updated)
    }

    /** "+Criar" dentro do dropdown de um campo select -- paridade nativa do
     * onCreateOption do site (searchable-select.tsx). Chama a MESMA Server
     * Action via o endpoint genérico de ações (quick-create-lookup ->
     * quickCreateLookupItemAction, mesmo motor de dedup fuzzy/CAIXA ALTA/
     * acentos obrigatórios de sempre), mescla o resultado em
     * lookupsByCategory pra feedback imediato e já seleciona o valor
     * criado no campo. onDone recebe o valor final (criado ou reaproveitado)
     * pra quem chamou atualizar o texto exibido no campo. */
    fun quickCreateLookupOption(category: String, rawValue: String, onDone: (String?) -> Unit) {
        val domainId = currentDomainId ?: return onDone(null)
        viewModelScope.launch {
            val result = ModuleActionsRepository(getApplication()).run(
                "quick-create-lookup", domainId = domainId, category = category, rawValue = rawValue,
                categoria = fields["categoria"]?.takeIf { it.isNotBlank() },
                subcategoria = (fields["subcategoria"] ?: fields["subcategoriaVariedade"])?.takeIf { it.isNotBlank() },
            )
            val value = (result?.get("value") as? JsonPrimitive)?.contentOrNull
            if (!value.isNullOrBlank()) {
                addQuickCreatedLookup(category, value)
                onDone(value)
            } else {
                onDone(null)
            }
        }
    }

    // v64 -- sugestões das listas dependentes e campos com "Mostrar todas".
    var sugestoes = mutableStateOf<Map<String, Map<String, Map<String, List<String>>>>>(emptyMap())
        private set
    var mostrarTodas = mutableStateOf<Set<String>>(emptySet())
        private set

    fun liberarTodas(key: String) {
        mostrarTodas.value = mostrarTodas.value + key
    }

    /** v491 (plataforma v539) -- RH: depois de 🔑/🔓/🔒 dentro do registro, busca de novo do
     * servidor (com ou sem os dados protegidos) e recarrega o formulário. */
    fun recarregarDoServidor(domainId: String, recordId: String?) {
        viewModelScope.launch {
            runCatching { recordRepository.refreshFromServer(domainId) }
            load(domainId, recordId)
        }
    }

    fun load(domainId: String, recordId: String?) {
        currentDomainId = domainId
        currentRecordId = recordId
        viewModelScope.launch {
            val cfg = configRepository.domainConfig(domainId) ?: return@launch
            config.value = cfg
            if (cfg.columns.any { it.sugeridoPor.isNotEmpty() }) {
                launch {
                    com.bragro.mobile.data.repo.SugestoesRepository(getApplication()).carregar(domainId)?.let { sugestoes.value = it }
                }
            }

            // Categorias de TODO campo: as diretas (lookupCategory) e, pra
            // campos dependentes (dependsOn + lookupCategoryByValue, ver
            // ColumnConfig em Models.kt), todas as categorias que o mapa
            // pode escolher -- pré-carrega tudo de uma vez (mesmo se o
            // usuário ainda não escolheu o campo do qual depende).
            val categories = (
                cfg.columns.mapNotNull { it.lookupCategory } +
                    cfg.columns.flatMap { it.lookupCategoryByValue?.values.orEmpty() }
                ).distinct()
            val loaded = mutableMapOf<String, List<LookupEntity>>()
            for (cat in categories) loaded[cat] = configRepository.lookupsByCategory(cat)
            lookupsByCategory.value = loaded

            // Só busca se o domínio realmente tem um campo "fazenda" (Pragas/
            // Clima) -- evita a query à toa nos outros 14 módulos.
            // v419 -- Financeiro também (Várias fazendas, rateio pela área).
            if (cfg.columns.any { it.key == "fazenda" } || domainId == "financeiro") {
                farms.value = configRepository.farms()
            }

            fields.clear()
            val existing = recordId?.let { recordRepository.getRecord(domainId, it) }
            val computed = mutableMapOf<String, String>()
            for (col in cfg.columns) {
                // Checkbox num registro NOVO (existing == null) nasce com
                // col.defaultChecked, não "" -- pedido do usuário ("erro 400
                // no offline-sync mobile"): "" era serializado e mandado pro
                // servidor como valor real do campo (em vez de a chave ficar
                // ausente, como um <input type=checkbox> desmarcado faria no
                // HTML), o que virava `null` num Boolean NOT NULL do Prisma
                // e derrubava a sincronização com 400 (ver parseFormData em
                // actions.ts, fix irmão deste). Mesma lógica do
                // defaultChecked:true do site (record-form.tsx).
                val raw = existing?.get(col.key)
                    ?: if (col.type == "checkbox") col.defaultChecked.toString() else ""
                if (col.computed) {
                    computed[col.key] = raw
                    continue
                }
                // Datas chegam do servidor como timestamp ISO completo
                // ("2026-08-05T00:00:00.000Z") -- mostrar isso cru no campo
                // de edição é o que o usuário reportou primeiro como "as
                // datas estão incorretas junto com elas tem fuso horário", e
                // depois como "as datas estão com padrão americano" (mesmo
                // corte, só que AAAA-MM-DD ainda lê como ano-mês-dia, fora
                // do costume brasileiro). Mostra em DD/MM/AAAA no campo; a
                // conversão de volta pra ISO só acontece em save().
                fields[col.key] = when {
                    // Novo registro de Financeiro: campo "Data" já nasce
                    // com hoje, igual ao site (record-form.tsx, domain.id
                    // === "financeiro" && !initial) -- usuário tinha que
                    // digitar a data toda vez que abria "Novo Registro".
                    col.type == "date" && existing == null && domainId == "financeiro" && col.key == "data" ->
                        millisToBrDate(System.currentTimeMillis())
                    col.type == "date" -> isoDateToBr(isoDateOnly(raw))
                    else -> raw
                }
                if (col.key == "kmOdometro" || col.key == "horimetro" || col.key == "entidade") camposOriginais[col.key] = raw
            }
            computedValues.value = computed
            ajusteOriginal = numeroBr(fields["ajuste"])

            lastRecord.value = if (recordId == null) recordRepository.mostRecent(domainId) else null

            // v1.6.59 (site v302) -- "Copiar para um novo lançamento" na
            // janela Ver: o novo registro já abre com os dados do copiado.
            if (recordId == null) CopiaParaNovo.pegar(domainId)?.let { origem ->
                for (col in cfg.columns) {
                    if (col.computed) continue
                    if (!origem.containsKey(col.key)) continue // v444 -- preset do submódulo só preenche o que traz
                    val raw = origem[col.key] ?: ""
                    fields[col.key] = if (col.type == "date") isoDateToBr(isoDateOnly(raw)) else raw
                }
            }

            // v1.6.18 (mockup v122) -- editar uma O.S. de Safra traz os
            // demais itens dela (mesmo nº, fazenda, operação e safra).
            if (recordId != null && existing != null && domainId in OS_EDITA_ITENS && itensExtras.isEmpty()) {
                val m = MULTI_ITEM_FORM[domainId]
                val os = if (domainId == "pedidos") existing["noPedido"]?.trim().orEmpty() else existing["os"]?.trim().orEmpty()
                if (m != null && os.isNotBlank()) {
                    val irmaos = recordRepository.recordsOnce(domainId).filter {
                        if (domainId == "pedidos") {
                            // v1.6.19 -- mesmo lançamento = mesmo Nº, NF e Data Entrega.
                            it["id"] != recordId && it["noPedido"]?.trim() == os && it["nf"].orEmpty() == existing["nf"].orEmpty() &&
                                it["dataEntrega"]?.take(10).orEmpty() == existing["dataEntrega"]?.take(10).orEmpty()
                        } else {
                            it["id"] != recordId && it["os"]?.trim() == os && it["local"] == existing["local"] &&
                                it["operacao"] == existing["operacao"] && it["safra"] == existing["safra"]
                        }
                    }
                    itensRemovidos.clear()
                    irmaos.forEach { r ->
                        val mapa = mutableStateMapOf<String, String>()
                        (m.sel.map { it.first } + m.inp.map { it.first }).forEach { c -> mapa[c] = r[c].orEmpty() }
                        mapa[ID_EXTRA] = r["id"].orEmpty()
                        itensExtras.add(mapa)
                    }
                }
            }

            // Preview do próximo número de O.S. num registro NOVO (pedido
            // do usuário: "aplique tambem no app o que foi aplicado na
            // plataforma do preenchimento automático da O.S. posterior") --
            // mesmo critério do site (record-form.tsx): só dispara se o
            // domínio de fato tem a coluna "os" (evita chamada à toa nos
            // ~13 módulos que não usam O.S.; o servidor também confere
            // OS_AUTO_DOMAINS, mas checar aqui evita a requisição inteira).
            // Coroutine separada pra não atrasar a exibição do formulário
            // enquanto o preview ainda não voltou.
            if (recordId == null && cfg.columns.any { it.key == "os" }) {
                refreshOsPreview(overwrite = false)
            }
        }
    }

    /** Recalcula o preview do próximo número de O.S., agora considerando a
     * fazenda atual do campo "local" (pedido do usuário: "uma sequência de
     * O.S. por fazenda") -- mesma Server Action do site (previewNextOsAction),
     * chamada tanto na carga inicial (load()) quanto de novo sempre que o
     * usuário troca a fazenda (setField("local")), pra manter paridade com o
     * comportamento reativo do site (useEffect [localValue] + key={osPreview}
     * em record-form.tsx, que troca o número exibido a cada troca de
     * fazenda). "overwrite=false" (carga inicial) só preenche se "os" ainda
     * estiver vazio; "overwrite=true" (troca de fazenda) sempre substitui,
     * igual o remount por key do site. */
    private fun refreshOsPreview(overwrite: Boolean) {
        val domainId = currentDomainId ?: return
        if (currentRecordId != null) return
        val cfg = config.value ?: return
        if (cfg.columns.none { it.key == "os" }) return
        viewModelScope.launch {
            val preview = ModuleActionsRepository(getApplication()).run(
                "preview-next-os", domainId = domainId, local = fields["local"],
            )
            val os = (preview?.get("os") as? JsonPrimitive)?.contentOrNull
            if (!os.isNullOrBlank() && (overwrite || fields["os"].isNullOrBlank())) {
                fields["os"] = os
            }
        }
    }

    /** "Preencher com foto" -- paridade com o botão do site (Task
     * #889-893, generic-ocr.ts). Lê a foto no servidor e pré-preenche os campos
     * que a IA conseguiu ler; o usuário confere antes de salvar (nada é
     * gravado sozinho). Devolve a mensagem de status pro botão mostrar. */
    suspend fun aplicarOcrFoto(fotoUrl: String): String? {
        val domainId = currentDomainId ?: return null
        val r = com.bragro.mobile.data.repo.OcrFotoRepository(getApplication()).lerGenerico(domainId, fotoUrl)
        val campos = r.campos
        if (!r.ok || campos.isNullOrEmpty()) return r.mensagem ?: r.error ?: "Não consegui ler nenhum campo desta foto."
        val cols = config.value?.columns.orEmpty().associateBy { it.key }
        for ((k, v) in campos) {
            val col = cols[k] ?: continue
            if (col.computed || v.isBlank()) continue
            fields[k] = if (col.type == "date") isoDateToBr(isoDateOnly(v)) else v
            if (k in missingFields.value) missingFields.value = missingFields.value - k
        }
        return r.mensagem ?: "${campos.size} campo(s) lido(s). Confira."
    }

    /** v57 -- pede ao servidor o resultado dos campos automáticos com o que
     * já está preenchido (nada é gravado). Sem internet, mantém o último. */
    fun calcularPrevia(domainId: String, recordId: String?) {
        val cfg = config.value ?: return
        if (cfg.columns.none { it.computed }) return
        val dateKeys = cfg.columns.filter { it.type == "date" }.map { it.key }.toSet()
        val hiddenKeys = cfg.columns.filter { it.visibleWhenField != null && !isVisible(it) }.map { it.key }.toSet()
        val snapshot = fields.toMap()
            .filterKeys { it !in hiddenKeys }
            .mapValues { (k, v) -> if (k in dateKeys) brDateToIso(v) else v }
        viewModelScope.launch {
            val r = com.bragro.mobile.data.repo.PreviaCalculadosRepository(getApplication()).calcular(domainId, recordId, snapshot) ?: return@launch
            if (r.ok) {
                previa.value = r.valores
                previaDicas.value = r.dicas
                previaFalta.value = null
            } else {
                previa.value = emptyMap()
                previaFalta.value = r.falta
            }
        }
    }

    fun setField(key: String, value: String) {
        fields[key] = value
        // v64 -- trocou o campo-pai: as listas que dependem dele voltam a filtrar.
        config.value?.columns?.filter { key in it.sugeridoPor }?.map { it.key }?.let { filhos ->
            if (filhos.isNotEmpty()) mostrarTodas.value = mostrarTodas.value - filhos.toSet()
        }
        // Campos que dependem deste (dependsOn, ver ColumnConfig em
        // Models.kt) têm a seleção atual limpa -- ela pode não existir mais
        // na lista filtrada pra o novo valor (mesmo comportamento do site,
        // ver handleSelectChange em record-form.tsx). Ex.: trocar a
        // Categoria do Controle Interno (EPI/MATERIAL DE LIMPEZA/MATERIAL
        // DE ESCRITÓRIO) esvazia o Item já escolhido.
        val dependents = config.value?.columns?.filter { it.dependsOn == key }.orEmpty()
        for (dep in dependents) {
            if (fields[dep.key]?.isNotEmpty() == true) fields[dep.key] = ""
        }
        // Some o aviso vermelho desse campo específico assim que o usuário
        // começa a corrigir -- sem isso ficava marcado até o próximo Salvar.
        if (value.isNotBlank() && key in missingFields.value) {
            missingFields.value = missingFields.value - key
        }
        // Troca de fazenda ("local") num registro novo: recalcula o
        // próximo número de O.S. NA SEQUÊNCIA DAQUELA FAZENDA (ver
        // refreshOsPreview() acima).
        if (key == "local") {
            refreshOsPreview(overwrite = true)
        }
    }

    /** Categoria de lookup efetiva pra um campo -- se o campo tem dependsOn
     * + lookupCategoryByValue (ver ColumnConfig em Models.kt), usa o valor
     * atual do campo do qual ele depende pra escolher qual lista mostrar
     * (cai em lookupCategory normal se esse campo ainda não tem valor, ou o
     * valor não está no mapa). Mesma lógica de effectiveLookupCategory em
     * record-form.tsx (site). */
    fun effectiveLookupCategory(col: ColumnConfig): String? {
        val dependsOn = col.dependsOn
        val byValue = col.lookupCategoryByValue
        if (dependsOn != null && byValue != null) {
            val depVal = fields[dependsOn]
            if (!depVal.isNullOrBlank()) {
                byValue[depVal]?.let { return it }
            }
        }
        return col.lookupCategory
    }

    /** Esconde/exibe campo conforme o valor atual de outro campo (ex.:
     * "Operação" em Pecuária) -- ver visibleWhenField/visibleWhenValues em
     * ColumnConfig (Models.kt) e isFieldVisible equivalente em
     * record-form.tsx (site). Sem essas duas props no campo, sempre visível
     * (comportamento de sempre, preservado). */
    /** Papel do usuário logado -- só usado pela Camada 2 abaixo
     * (visibleWhenRoles/visibleWhenAll), setado pela tela (ver
     * DomainFormScreen composable) a partir da sessão local. Sem isso
     * setado (null), a Camada 2 nunca ativa -- mesmo comportamento seguro
     * de antes desta função existir. */
    var currentRole: String? = null

    // v1.6.1 (mockup v102, item 1) -- Frota: km ou horímetro conforme o veículo.
    var leituraFrota by androidx.compose.runtime.mutableStateOf<kotlinx.serialization.json.JsonObject?>(null)
    // Valores de Km/Horímetro como vieram do registro (edição) -- para não esconder um campo já preenchido.
    val camposOriginais = mutableMapOf<String, String?>()
    // v1.6.1 (mockup v102, item 5) -- Estoque: data do 1º lançamento do item (Inicial bloqueado).
    var inicialJaLancadoEm by androidx.compose.runtime.mutableStateOf<String?>(null)

    fun medidaFrota(): String? = (leituraFrota?.get("medida") as? kotlinx.serialization.json.JsonPrimitive)
        ?.takeIf { it.isString }?.content

    // v271 (site v314, item 4/5) -- operação de banco no Financeiro: o Ajuste
    // vira "Juros", a Entidade some (se ainda não tiver) e há a opção de
    // lançar os juros num lançamento separado.
    fun opBanco(): Boolean = domainId == "financeiro" &&
        Regex("EMPR[ÉE]STIMO|FINANCIAMENTO|APLICA[ÇC][ÃA]O|RESGATE|JUROS|TARIFA").containsMatchIn((fields["operacao"] ?: "").uppercase())
    var jurosSeparado by mutableStateOf(false)
    // v404 (mockup aprovado) -- plano das parcelas (vencimento, fazenda e juros de cada uma), em JSON.
    var planoParcelas by mutableStateOf<String?>(null)
    // v419 -- "Várias fazendas" sem itens: nomes das fazendas do rateio pela área (JSON).
    var rateioFazendas by mutableStateOf<String?>(null)
    // v420 -- Juros / desconto que a parcela tinha ao abrir (para a baixa com "Valor pago").
    var ajusteOriginal by mutableStateOf(0.0)

    fun isVisible(col: ColumnConfig): Boolean {
        // v442 (mockup v442b aprovado) -- submódulo: só os campos dele (os outros continuam gravados).
        domainId?.let { d -> Submodulos.MAPA[d]?.let { subs ->
            val sub = subs.firstOrNull { it.id == Submodulos.atual[d] } ?: subs.first()
            if (col.key !in sub.campos) return false
        } }
        if (col.key == "entidade" && opBanco() && camposOriginais["entidade"].isNullOrBlank()) return false
        // v232 -- lista que não se aplica à Operação/Categoria escolhida some.
        if (col.type == "select" && sugestaoVazia(col)) return false
        // v204 (mockup aprovado) -- Atividades: Produtividade e Custo/sc-ton só na
        // COLHEITA (também somem com a Operação ainda vazia), igual à plataforma.
        if (domainId == "safra" && (col.key == "produtividadeScTon" || col.key == "custoScTon") && fields["operacao"] != "COLHEITA") return false
        // v1.6.3 (mockup v104, item 3) -- só a medida do veículo; implemento sem medidor não mostra nenhuma.
        if (domainId == "frota") {
            val grupos = when (medidaFrota()) {
                "km" -> listOf(listOf("horimetro", "custoPorHora"))
                "horas" -> listOf(listOf("kmOdometro", "custoPorKm"))
                "nenhum" -> listOf(listOf("horimetro", "custoPorHora"), listOf("kmOdometro", "custoPorKm"))
                else -> emptyList()
            }
            for (g in grupos) {
                val vazio = (camposOriginais[g[0]] ?: fields[g[0]]).let { it.isNullOrBlank() || it.replace(",", ".").toDoubleOrNull() == 0.0 }
                if (col.key in g && vazio) return false
            }
        }
        // Camada 1 (legado, vale pra TODOS os papéis) -- mesmo critério de
        // sempre, preservado.
        val triggerField = col.visibleWhenField
        val allowed = col.visibleWhenValues
        if (triggerField != null && allowed != null) {
            val current = fields[triggerField]
            // Sem o campo-gatilho ainda escolhido (ex.: "Operação" em
            // branco), mostra TODOS os campos -- mesmo fix do site
            // (record-form.tsx): esconder tudo até escolher a Operação
            // fazia a maioria dos campos de Pecuária "desaparecer" (pedido
            // do usuário reportando o bug). Filtra só depois que o gatilho
            // já tem um valor definido.
            if (!current.isNullOrBlank() && !allowed.contains(current)) return false
        }
        // Camada 2 -- espelha isFieldVisible() de record-form.tsx (site).
        // Quando visibleWhenRoles está presente, só entra em jogo pro(s)
        // papel(is) listado(s) (ex.: Contratos/Estoque, exclusivos de
        // AGRICULTURA_FAMILIAR). Quando está AUSENTE (só visibleWhenAll),
        // vale pra QUALQUER papel logado (ex.: gates de Espécie da
        // Pecuária/Pastagem). Todas as condições em visibleWhenAll precisam
        // bater (AND); campo-gatilho ainda sem valor conta como visível
        // (mesmo critério "não esconder tudo de uma vez" da Camada 1).
        val allRules = col.visibleWhenAll
        if (allRules != null && (col.visibleWhenRoles == null || (currentRole != null && col.visibleWhenRoles.contains(currentRole)))) {
            for (rule in allRules) {
                val v = fields[rule.field]
                if (!v.isNullOrBlank() && !rule.values.contains(v)) return false
            }
        }
        return true
    }

    /** Opções pro campo "select" -- caso especial pro campo "fazenda"
     * (Pragas/Clima): usa a lista real de fazendas ATIVAS (farms, ver acima)
     * em vez do lookupCategory "locais" (texto livre, nunca sincronizado com
     * exclusão/desativação de fazenda). Qualquer outro campo select continua
     * usando lookups normalmente (inclusive "local", usado por outros
     * módulos, que fica como estava -- só "fazenda" muda). */
    fun optionsFor(col: ColumnConfig, lookups: Map<String, List<LookupEntity>>): List<LookupEntity>? {
        if (col.key == "fazenda") {
            return farms.value.sortedBy { it.name }.map { LookupEntity("locais", it.name, it.name, 0) }
        }
        val todas = effectiveLookupCategory(col)?.let { lookups[it] } ?: return null
        if (col.key == "periodo") return todas.sortedBy { ParcelasCalc.ordemPeriodo(it.value) } // v587 -- À vista, 30 dias, 60 dias… Mensal 1x, 2x…
        return filtrarSugeridas(col, todas)
    }

    private fun normSug(s: String): String =
        java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").trim().uppercase()

    /** v232 (v229/v230) -- mesma regra do site (record-form.tsx): com o
     * campo-pai escolhido, a tabela padrão manda e a lista mostra só o que
     * combina (sem "Mostrar todas"). Lista vazia = campo não se aplica (some).
     * `valor` permite usar os valores de um item extra (Item 2, 3...). */
    private fun listaSugerida(col: ColumnConfig, valor: (String) -> String?): Set<String>? {
        if (col.sugeridoPor.isEmpty()) return null
        val porPai = sugestoes.value[col.key] ?: return null
        var permitidas: MutableSet<String>? = null
        for (pai in col.sugeridoPor) {
            val vp = valor(pai)?.takeIf { it.isNotBlank() } ?: continue
            val lista = porPai[pai]?.get(normSug(vp)) ?: continue
            val set = permitidas ?: mutableSetOf<String>().also { permitidas = it }
            lista.forEach { set.add(normSug(it)) }
        }
        return permitidas
    }

    fun sugestaoVazia(col: ColumnConfig, valor: (String) -> String? = { fields[it] }): Boolean =
        listaSugerida(col, valor)?.isEmpty() == true

    fun filtrarSugeridas(col: ColumnConfig, todas: List<LookupEntity>, valor: (String) -> String? = { fields[it] }): List<LookupEntity> {
        val permitidas = listaSugerida(col, valor) ?: return todas
        if (permitidas.isEmpty()) return emptyList()
        val atual = valor(col.key)
        val filtradas = todas.filter { normSug(it.value) in permitidas || it.value == atual }
        return filtradas.ifEmpty { todas }
    }

    /** Preenche todos os campos (exceto computados) com os valores do
     * registro mais recente do módulo -- o usuário ainda pode editar
     * qualquer campo antes de salvar, igual ao site. */
    fun copyFromLastRecord() {
        val last = lastRecord.value ?: return
        val cfg = config.value ?: return
        for (col in cfg.columns) {
            if (col.computed) continue
            val raw = last[col.key] ?: ""
            fields[col.key] = if (col.type == "date") isoDateToBr(isoDateOnly(raw)) else raw
        }
    }

    var climaHojeBusy = mutableStateOf(false)
        private set

    /** "Preencher com o clima de hoje" (só domínio "clima") -- paridade
     * nativa do botão do site (onPreencherClimaHoje, data-table.tsx).
     * Busca chuva/temperatura/vento/umidade de hoje via Open-Meteo (mesmo
     * endpoint genérico /api/mobile/module-actions, action "clima-hoje" ->
     * getClimaHojeAction() no servidor -- nenhuma lógica de clima duplicada
     * aqui) e preenche os campos do formulário; o usuário ainda ajusta
     * fazenda/talhão e confere antes de salvar, igual ao "Copiar último
     * registro" acima -- nada é gravado sozinho. */
    fun preencherClimaHoje() {
        climaHojeBusy.value = true
        errorMessage.value = null
        viewModelScope.launch {
            val result = ModuleActionsRepository(getApplication()).run("clima-hoje")
            climaHojeBusy.value = false
            if (result == null) {
                errorMessage.value = "Clima indisponível. Tente de novo."
                return@launch
            }
            fun str(key: String): String? = (result[key] as? JsonPrimitive)?.contentOrNull
            str("data")?.let { fields["data"] = isoDateToBr(isoDateOnly(it)) }
            str("chuvaMm")?.let { fields["chuvaMm"] = it }
            str("tempMinC")?.let { fields["tempMinC"] = it }
            str("tempMaxC")?.let { fields["tempMaxC"] = it }
            str("umidade")?.let { fields["umidade"] = it }
            str("ventoKmH")?.let { fields["ventoKmH"] = it }
            str("dirVento")?.let { fields["dirVento"] = it }
            str("insolacaoH")?.let { fields["insolacaoH"] = it }
            str("condicao")?.let { fields["condicao"] = it }
            str("observacoes")?.let { fields["observacoes"] = it }
        }
    }

    // Campos com o rótulo faltando -- exibido junto do campo em vermelho
    // depois de uma tentativa de salvar sem preenchê-lo (pedido do usuário:
    // "coloque uma condição para salvar o registro, todos os campos
    // [obrigatórios] terão que ser preenchidos", confirmado como válido em
    // TODOS os módulos, não só Receituários/Cobranças). Servidor já rejeita
    // isso via Zod (registry.ts `required: true`), mas sem aviso nenhum na
    // tela -- o usuário só via um erro genérico depois de tentar salvar.
    var missingFields = mutableStateOf<Set<String>>(emptySet())
        private set

    /** Valida os campos `required: true` (não computados) antes de tentar
     * salvar -- mesma regra já usada pelo servidor (registry.ts), só que
     * aqui bloqueia ANTES de gastar uma chamada de rede/gravação offline.
     * Retorna a lista de rótulos faltando (vazia = pode salvar). */
    private fun validateRequired(): List<String> {
        val cfg = config.value ?: return emptyList()
        val missing = cfg.columns.filter { !it.computed && it.required && isVisible(it) && fields[it.key].isNullOrBlank() }
        missingFields.value = missing.map { it.key }.toSet()
        return missing.map { it.label }
    }

    fun save(domainId: String, recordId: String?, onDone: () -> Unit) {
        val missingLabels = validateRequired()
        if (missingLabels.isNotEmpty()) {
            errorMessage.value = "Obrigatórios: ${missingLabels.joinToString(", ")}."
            return
        }
        saving.value = true
        errorMessage.value = null
        offlineNotice.value = null
        viewModelScope.launch {
            // Campos de data são exibidos/digitados em DD/MM/AAAA (pedido do
            // usuário) mas o servidor espera AAAA-MM-DD -- converte só aqui,
            // na hora de montar o corpo, sem afetar o que está na tela.
            val dateKeys = config.value?.columns?.filter { it.type == "date" }?.map { it.key }?.toSet().orEmpty()
            // Campo escondido no momento (visibleWhenField/visibleWhenValues,
            // ver isVisible() acima) não é enviado -- mesmo comportamento do
            // site (o input nem existe no FormData quando o campo está
            // oculto). Evita reenviar valor antigo/irrelevante de quando o
            // usuário tinha escolhido outra Operação antes de trocar.
            val hiddenKeys = config.value?.columns
                ?.filter { it.visibleWhenField != null && !isVisible(it) }
                ?.map { it.key }?.toSet().orEmpty()
            val snapshot = fields
                .filterKeys { it !in hiddenKeys }
                .mapValues { (key, value) -> if (key in dateKeys) brDateToIso(value) else value }
            val multi = MULTI_ITEM_FORM[domainId]
            val extrasValidos = if ((recordId == null || domainId in OS_EDITA_ITENS) && multi != null) itensExtras.filter { x -> !x[multi.chaveItem].isNullOrBlank() }.map { it.toMap() } else emptyList()
            if (extrasValidos.isNotEmpty() && multi?.chave != null && snapshot[multi.chave].isNullOrBlank()) {
                saving.value = false
                errorMessage.value = "Nº do pedido (une os itens)."
                return@launch
            }
            // v271 (site v314) -- "Lançar os juros em separado": o principal sai
            // sem os juros e um 2º lançamento, em "Juros e encargos", leva o valor.
            val jurosTxt = snapshot["ajuste"].orEmpty()
            val jurosNum = jurosTxt.let { t -> (if (t.contains(",")) t.replace(".", "").replace(",", ".") else t).toDoubleOrNull() } ?: 0.0
            val separarJuros = recordId == null && opBanco() && jurosSeparado && jurosNum > 0
            val principal0 = if (separarJuros) snapshot + ("ajuste" to "0") else snapshot
            val principal1 = planoParcelas?.takeIf { recordId == null && domainId == "financeiro" }?.let { principal0 + ("planoParcelas" to it) } ?: principal0
            val principal = rateioFazendas?.takeIf { recordId == null && domainId == "financeiro" }?.let { principal1 + ("rateioFazendas" to it) } ?: principal1
            var result = if (recordId == null) recordRepository.createRecord(domainId, principal) else recordRepository.updateRecord(domainId, recordId, snapshot)
            if (separarJuros && result !is SaveResult.Failure) {
                val juros = (snapshot - setOf("subcategoria", "periodo")) + mapOf("categoria" to "JUROS E ENCARGOS", "operacao" to "DESPESA", "bruto" to jurosTxt, "ajuste" to "0")
                val rj = recordRepository.createRecord(domainId, juros)
                if (rj is SaveResult.Failure) result = rj
            }
            // Itens extras: mesmo cabeçalho (O.S./pedido, fazenda, datas...),
            // só os campos do item trocados -- cada um vira um registro.
            if (result !is SaveResult.Failure && multi != null) {
                for (x in extrasValidos) {
                    val linha = snapshot.toMutableMap()
                    for (campo in multi.sel.map { it.first } + multi.inp.map { it.first }) {
                        val v = x[campo]
                        if (!v.isNullOrBlank()) linha[campo] = v else linha.remove(campo)
                    }
                    val idExtra = x[ID_EXTRA]?.takeIf { it.isNotBlank() }
                    val r = if (idExtra != null) recordRepository.updateRecord(domainId, idExtra, linha) else recordRepository.createRecord(domainId, linha)
                    if (r is SaveResult.Failure) { result = r; break }
                    if (r is SaveResult.SavedOffline) result = r
                }
                if (result !is SaveResult.Failure && recordId != null) {
                    itensRemovidos.forEach { recordRepository.deleteRecord(domainId, it) }
                    itensRemovidos.clear()
                }
                if (result !is SaveResult.Failure) itensExtras.clear()
            }
            saving.value = false
            when (result) {
                is SaveResult.SavedOnline -> onDone()
                is SaveResult.SavedOffline -> {
                    offlineNotice.value = "Salvo no aparelho. Envia com internet."
                    onDone()
                }
                is SaveResult.Failure -> errorMessage.value = result.message
            }
        }
    }
}

/** Formulario generico -- UMA tela cobre os 16 modulos, montada a partir do
 * DomainConfig (mesmo principio do site, ver components/domain/record-form.tsx).
 * Os campos "computed" (calculados pelo servidor -- rateio, vencimento,
 * numeracao de O.S. etc.) nao aparecem aqui: so existem depois da
 * sincronizacao, quando o servidor devolve o registro definitivo. */
/** Vários itens por registro -- espelho de MULTI_ITEM (record-form.tsx)
 * da plataforma, estendido a Frota e Cotações (pedido do usuário: "pedidos,
 * cotações, controle interno, frota, safra... como está o padrão na
 * plataforma módulo safra"). sel = listas, inp = números. */
/** v1.6.18 (mockup v122) -- módulos em que EDITAR abre a O.S. inteira. */
val OS_EDITA_ITENS = setOf("safra", "pedidos")
/** Chave interna (não vai ao servidor) com o id do item já gravado. */
const val ID_EXTRA = "__id"

data class MultiItemCfg(
    val sel: List<Pair<String, String>>,
    val inp: List<Pair<String, String>>,
    val total: Pair<String, String>? = null,
    val chave: String? = null,
    val rotulo: String = "Adicionar item nesta O.S.",
) {
    val chaveItem: String get() = sel.firstOrNull { it.first == "item" }?.first ?: sel.first().first
}

/** v16 -- módulos com a seção Itens inteira invertida (espelho de
 * ITENS_INVERTIDOS em record-form.tsx). */
// v416 -- sem "financeiro": lá Categoria/Subcategoria/Doc-NF são campos comuns, na sequência (igual à plataforma).
val ITENS_INVERTIDOS = OrdemCampos.ITENS_COMO_BLOCO

val MULTI_ITEM_FORM: Map<String, MultiItemCfg> = mapOf(
    "safra" to MultiItemCfg(
        sel = listOf("categoria" to "Categoria", "subcategoriaVariedade" to "Subcategoria", "item" to "Item/Insumo", "unidade" to "Unidade"),
        inp = listOf("vazaoDose" to "Dose/ha", "qtd" to "Quantidade", "unitario" to "Unitário (R$)"),
        total = "qtd" to "unitario",
    ),
    "pedidos" to MultiItemCfg(
        sel = listOf("categoria" to "Categoria", "item" to "Item", "unidade" to "Unidade"),
        inp = listOf("qtdPedida" to "Qtd pedida", "qtdEntregue" to "Qtd entregue"),
        chave = "noPedido",
        rotulo = "Adicionar item neste pedido",
    ),
    "controleinterno" to MultiItemCfg(
        sel = listOf("categoria" to "Categoria", "item" to "Item", "unidade" to "Unidade", "tamanho" to "Tamanho"),
        inp = listOf("entrada" to "Entrada", "saida" to "Saída"),
    ),
    "frota" to MultiItemCfg(
        sel = listOf("item" to "Item / peça", "unidade" to "Unidade"),
        inp = listOf("qtd" to "Qtd", "unitario" to "Unitário (R$)"),
        total = "qtd" to "unitario",
    ),
    "cotacoesfornecedores" to MultiItemCfg(
        sel = listOf("categoria" to "Categoria", "item" to "Item", "fornecedor" to "Fornecedor", "unidade" to "Unidade"),
        inp = listOf("quantidade" to "Quantidade", "precoUnitario" to "Preço unitário (R$)"),
        total = "quantidade" to "precoUnitario",
        rotulo = "Adicionar item nesta cotação",
    ),
)

/** Seções do formulário -- mesmas da plataforma (SECOES_FORM). */
internal data class SecaoForm(val id: String, val titulo: String, val sub: String, val teste: (String) -> Boolean)
internal val SECOES_FORM = listOf(
    SecaoForm("quando", "Quando", "número e datas") { k -> k == "os" || Regex("^data|vencimento|competencia|^hora|^periodo$|^parcelas?$|^dias$", RegexOption.IGNORE_CASE).containsMatchIn(k) },
    SecaoForm("onde", "Onde", "safra, fazenda e área") { k -> Regex("^(safra|cultura|local|talhao|hectare|area|fazenda|setor|pivo|silo|lote|destino|origem)", RegexOption.IGNORE_CASE).containsMatchIn(k) },
    SecaoForm("quem", "O quê e quem", "atividade e pessoas") { k -> Regex("^(operacao|responsavel|funcao|frota|colaborador|motorista|operador|entidade|fornecedor|cliente|comprador|maquina|placa|tipo)", RegexOption.IGNORE_CASE).containsMatchIn(k) },
    SecaoForm("itens", "Itens", "produto e quantidades") { k -> Regex("^(categoria|subcategoria|item|insumo|produto|unidade|qtd|quantidade|unitario|vazao|dose|colhida|peso|umidade|impureza|variedade|docnf|nf)", RegexOption.IGNORE_CASE).containsMatchIn(k) },
    SecaoForm("valores", "Valores", "orçamento e pagamento") { k -> Regex("^(realizado|planejado|produtividade|bruto|liquido|ajuste|valor|preco|custo|juros|desconto|banco|formapgto|rateio|despesa|incluir)", RegexOption.IGNORE_CASE).containsMatchIn(k) },
)
private val ITENS_POR_DOMINIO = mapOf("controleinterno" to setOf("ca", "tamanho", "validade", "entrada", "saida", "devolucao"))
private val QUANDO_POR_DOMINIO = mapOf("pedidos" to setOf("noPedido"))
// v57 -- Caixa Interno: Entrada/Saída (e Saldo/Status automáticos) em Valores.
private val VALORES_POR_DOMINIO = mapOf("caixainterno" to setOf("entrada", "saida"))
internal fun secaoDoCampo(k: String, domainId: String): String =
    if (ITENS_POR_DOMINIO[domainId]?.contains(k) == true) "itens"
    else if (QUANDO_POR_DOMINIO[domainId]?.contains(k) == true) "quando"
    else if (VALORES_POR_DOMINIO[domainId]?.contains(k) == true) "valores"
    else SECOES_FORM.firstOrNull { it.teste(k) }?.id ?: "outros"

/** Domínios com `ocrFoto` em registry.ts (site) -- botão "Preencher com foto
 * (IA)" no formulário. Mantém em sincronia com o registry do site. */
private val OCR_FOTO_DOMAINS = setOf(
    "estoque", "cotacoesfornecedores", "contratos", "inventario",
    "frota", "rh", "receituarios", "pecuaria",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DomainFormScreen(
    domainId: String,
    recordId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    // Papel do usuário logado -- pedido pela Camada 2 de campos dinâmicos
    // (visibleWhenRoles/visibleWhenAll, task #774), paridade com o `role`
    // que o site repassa em record-form.tsx. Opcional/nulo por padrão:
    // quem ainda não passa isso (nenhuma tela precisava até agora) continua
    // com o comportamento de sempre -- só ativa a Camada 2 quando setado.
    role: String? = null,
    viewModel: DomainFormViewModel = viewModel(),
) {
    LaunchedEffect(domainId, recordId) { viewModel.load(domainId, recordId) }
    LaunchedEffect(role) { viewModel.currentRole = role }
    val config by viewModel.config
    val lookups by viewModel.lookupsByCategory
    val saving by viewModel.saving
    val error by viewModel.errorMessage
    val offlineNotice by viewModel.offlineNotice
    val lastRecord by viewModel.lastRecord
    val computedValues by viewModel.computedValues
    val missingFields by viewModel.missingFields
    val previa by viewModel.previa
    val previaDicas by viewModel.previaDicas
    // v57 -- prévia dos automáticos ~0,5 s depois de parar de digitar.
    LaunchedEffect(domainId, recordId) {
        @OptIn(kotlinx.coroutines.FlowPreview::class)
        androidx.compose.runtime.snapshotFlow { viewModel.fields.toMap() }
            .distinctUntilChanged()
            .debounce(500)
            .collect { campos -> if (campos.values.any { it.isNotBlank() }) viewModel.calcularPrevia(domainId, recordId) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                // v273 (mockup v328) -- sem seta e sem ícone ao lado do título:
                // nome do módulo + ⓘ (aviso); à direita o ícone do módulo com
                // "+" elevado, ✓ verde e ✕.
                title = { androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                    // v274 (mockup v329) -- título alinhado com a margem dos campos.
                    Column(Modifier.padding(start = 4.dp)) { // v281 (mockup v343) -- título mais à esquerda
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            // v580 (mockup aprovado) -- só o ícone (folha = novo, lápis = editar), sem a palavra; quando há um tipo
                            // dentro do módulo ele vira o subtítulo (RH / Benefícios).
                            val subForm = Submodulos.doModulo(domainId)?.let { subs -> subs.firstOrNull { it.id == Submodulos.atual[domainId] } ?: subs.firstOrNull() }?.label
                            com.bragro.mobile.ui.domain.TituloDuplo(
                                (if (recordId == null) "Novo · " else "Editar · ") +
                                    (config?.label?.let { com.bragro.mobile.ui.domain.exibirTexto(it).replace(Regex("\\s*\\(.*\\)$"), "") } ?: "Registro") +
                                    (subForm?.let { " · $it" } ?: ""),
                                maxSp = 26f, folha = false, // v588 -- título do tamanho da imagem aprovada
                                dica = config?.notice?.takeIf { it.isNotBlank() },
                            )
                        }
                    }
                } },
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    // v1.6.59 (site v302/v305) -- Salvar vira ✓ verde na
                    // linha do título (único ícone verde).
                    // v277 (mockup v334) -- clima, foto e copiar último na linha do título (todos os módulos).
                    // v278 (mockup v335) -- ⧉ do título = copiar último lançamento em
                    // todos os módulos (o copiar item fica no bloco do item); a
                    // câmera fica na linha do 1º campo (Data).
                    if (recordId == null) Column {
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            if (domainId == "clima") {
                                val climaHojeBusy by viewModel.climaHojeBusy
                                IconButton(onClick = { if (!climaHojeBusy) viewModel.preencherClimaHoje() }) {
                                    if (climaHojeBusy) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    else com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.WaterDrop, contentDescription = "Preencher com clima de hoje", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
                                }
                            }
                            // v280 (mockup v339 itens 11-20) -- câmera na linha do título.
                            if (domainId in OCR_FOTO_DOMAINS) OcrFotoButton(somenteIcone = true) { url -> viewModel.aplicarOcrFoto(url) }
                            IconButton(onClick = { if (lastRecord != null) viewModel.copyFromLastRecord() }) {
                                com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.ContentCopy, contentDescription = "Copiar último lançamento", tint = if (lastRecord != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), size = 22.dp)
                            }
                        }
                    }
                    // v491 (plataforma v539) -- RH: 🔑 / 🔓 só dentro do registro (saíram da barra).
                    if (domainId == "rh") Column {
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            com.bragro.mobile.ui.domain.CadeadoRhApp(onMudou = { viewModel.recarregarDoServidor(domainId, recordId) })
                        }
                    }
                    // v278 (mockup v335) -- copiar item voltou para o bloco do item.
                    // v276 (mockup v333) -- o ícone com "+" fica só na página inicial do módulo.
                    if (config != null) Column {
                        val nExtrasTopo = MULTI_ITEM_FORM[domainId]?.let { m -> viewModel.itensExtras.count { !it[m.chaveItem].isNullOrBlank() } } ?: 0
                        IconButton(onClick = { if (!saving) viewModel.save(domainId, recordId, onSaved) }) {
                            if (saving) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            else com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.domain.IconesVazados.Salvar, contentDescription = if (recordId == null && nExtrasTopo > 0) "Salvar (${nExtrasTopo + 1} itens)" else "Salvar", tint = MaterialTheme.colorScheme.primary, size = 26.dp)
                        }
                    }
                    Column {
                        val dispatcherFechar = androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            com.bragro.mobile.ui.domain.DivisoriaCurta() // v491 -- divisória curta antes do ✕
                            com.bragro.mobile.ui.domain.FecharIcone(onClick = { dispatcherFechar?.onBackPressed() })
                        }
                        }
                        Column {
                            /* v582 -- sem casinha no topo */ // v275 (mockup v331) -- ✕ volta ao módulo, ⌂ vai ao Início
                    }
                } },
            )
        },
    ) { padding0 ->
        // v19 -- ícones do cabeçalho movidos para a faixa Ações.
        Column(Modifier.fillMaxSize().padding(padding0)) {
            val padding = PaddingValues(0.dp)
            Box(Modifier.fillMaxWidth().weight(1f)) {
        val cfg = config
        if (cfg == null) {
            Column(modifier = Modifier.fillMaxSize().padding(padding), verticalArrangement = Arrangement.Center) {
                Text("Carregando...", modifier = Modifier.padding(24.dp))
            }
            return@Scaffold
        }

        ColunaFormulario( // v588 -- campos no tamanho da imagem aprovada
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                // v162 (mockup aprovado) -- mais margem nas laterais.
                .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            // v260 (mockups v255/v259 aprovados) -- foto/Copiar/Clima saem do
            // nome do 1º campo e vão para a linha do aviso (à direita); se não
            // couber, descem para a linha de baixo. Sem aviso, ficam numa linha
            // própria acima do 1º campo.
            val acoesTopo: @Composable () -> Unit = {
                if (domainId == "clima") {
                    val climaHojeBusy by viewModel.climaHojeBusy
                    IconButton(onClick = { if (!climaHojeBusy) viewModel.preencherClimaHoje() }, modifier = Modifier.size(32.dp)) {
                        if (climaHojeBusy) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        else com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.WaterDrop, contentDescription = "Preencher com clima de hoje", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
                    }
                }
                if (domainId in OCR_FOTO_DOMAINS) {
                    OcrFotoButton(somenteIcone = true) { url -> viewModel.aplicarOcrFoto(url) }
                }
                if (domainId !in MULTI_ITEM_FORM) IconButton(onClick = { if (lastRecord != null) viewModel.copyFromLastRecord() }, modifier = Modifier.size(40.dp)) {
                    com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.ContentCopy, contentDescription = "Copiar último registro", tint = if (lastRecord != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), size = 22.dp)
                }
            }
            val temAcoesTopo = recordId == null && (domainId == "clima" || domainId in OCR_FOTO_DOMAINS || domainId !in MULTI_ITEM_FORM)
            // v277 (mockup v334) -- clima/foto/copiar subiram para a linha do título.
            if (false && temAcoesTopo) acoesTopo()

            // Avisos da nuvem/copiar e de campos calculados REMOVIDOS daqui --
            // pedido do usuário ("retire os avisos da nuvem copiar e dos
            // campos calculados automaticamente"): o rótulo "(calculado
            // automaticamente)" que já aparece acima de cada campo calculado
            // (ver ComputedFieldDisplay abaixo) já deixa isso claro sem
            // precisar de um parágrafo extra repetindo a mesma informação; o
            // ícone de copiar (TopAppBar) também não precisa mais de legenda
            // -- é auto-explicativo (ícone de copiar + tooltip/contentDescription
            // "Copiar último registro").

            // "Preencher com foto" -- só em registro NOVO dos módulos
            // que declaram `ocrFoto` no registry.ts do site (paridade).
            // v221 (mockup aprovado) -- a foto agora fica na linha do nome do
            // primeiro campo, junto do Copiar (ver acoesTopo abaixo).

            // Mostra TODAS as colunas na ordem natural do domínio (mesma
            // ordem de cfg.columns, que já reflete a ordem da operação em
            // registry.ts) -- pedido do usuário ("coloque todos os campos
            // até os que são calculados automaticamente na ordem correta da
            // operação em todos os módulos"). Os computed viram uma caixa
            // somente-leitura em vez de um campo editável.
            // Formulário em seções (padrão da plataforma): Quando / Onde /
            // O quê e quem / Itens / Valores / Outros; calculados num bloco
            // "Calculado" no fim; vários itens na seção Itens.
            if (domainId == "frota") {
                val frotaSel = viewModel.fields["frota"].orEmpty().trim()
                val ctxApp = androidx.compose.ui.platform.LocalContext.current.applicationContext
                LaunchedEffect(frotaSel) {
                    if (frotaSel.isBlank()) { viewModel.leituraFrota = null; return@LaunchedEffect }
                    kotlinx.coroutines.delay(300)
                    val r = com.bragro.mobile.data.repo.ModuleActionsRepository(ctxApp).run("ultima-leitura-frota", item = frotaSel, id = viewModel.recordIdAtual)
                    viewModel.leituraFrota = r?.get("leitura") as? kotlinx.serialization.json.JsonObject
                    // v1.6.3 -- lançamento novo: o campo atual já vem com a última leitura.
                    if (viewModel.recordIdAtual == null) {
                        val l = viewModel.leituraFrota
                        fun v(k: String) = (l?.get(k) as? kotlinx.serialization.json.JsonPrimitive)?.takeIf { !it.isString && it.content != "null" }?.content?.toDoubleOrNull()
                        val nf = java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 1; isGroupingUsed = false }
                        v("km")?.let { if (viewModel.fields["kmOdometro"].isNullOrBlank() || viewModel.fields["kmOdometro"] == "0") viewModel.setField("kmOdometro", nf.format(it)) }
                        v("horas")?.let { if (viewModel.fields["horimetro"].isNullOrBlank() || viewModel.fields["horimetro"] == "0") viewModel.setField("horimetro", nf.format(it)) }
                    }
                }
            }
            if (domainId == "estoque") {
                val itemSel = viewModel.fields["item"].orEmpty().trim()
                val dataSel = viewModel.fields["data"].orEmpty()
                val ctxApp = androidx.compose.ui.platform.LocalContext.current.applicationContext
                LaunchedEffect(itemSel, dataSel) {
                    if (itemSel.isBlank()) { viewModel.inicialJaLancadoEm = null; return@LaunchedEffect }
                    kotlinx.coroutines.delay(400)
                    val iso = brDateToIso(dataSel)
                    val r = com.bragro.mobile.data.repo.ModuleActionsRepository(ctxApp).run("inicial-ja-lancado", item = itemSel, id = viewModel.recordIdAtual, category = iso)
                    val ant = r?.get("anterior") as? kotlinx.serialization.json.JsonObject
                    viewModel.inicialJaLancadoEm = (ant?.get("data") as? kotlinx.serialization.json.JsonPrimitive)?.takeIf { it.isString }?.content
                    if (viewModel.inicialJaLancadoEm != null) viewModel.setField("inicial", "0")
                }
            }
            val visiveis = cfg.columns.filter { viewModel.isVisible(it) }
            // v252 (mockup v251 aprovado) -- formulário com mais de 10 campos:
            // ficam à vista os 8 primeiros, os obrigatórios, os da seção Itens e
            // os já preenchidos; o resto vai para "Ver mais". Editando com algum
            // desses preenchido, abre tudo. Os valores ficam no ViewModel.
            var verMais by remember(recordId) { mutableStateOf(false) }
            // v57 -- automáticos na seção do campo de onde vêm (o campo
            // editável anterior na ordem do módulo), logo depois dele; sem
            // bloco "Calculado" separado. Mesma regra da plataforma.
            // v411 -- no lançamento novo do Financeiro, Juros / desconto fica só no bloco Parcelas.
            val camposForm = visiveis.filter { it.type != "textarea" && !(domainId == "financeiro" && recordId == null && it.key == "ajuste") }
            val textos = visiveis.filter { !it.computed && it.type == "textarea" }
            // v416 -- regra em OrdemCampos.kt (testada em OrdemCamposTest.kt).
            fun secaoDe(c: ColumnConfig): String = OrdemCampos.secaoDe(cfg.columns, c, domainId)
            // v412 -- mesma regra da plataforma (record-form.tsx): os candidatos ao
            // "Ver mais" saem da ordem do cadastro; num registro novo nada conta como
            // preenchido (os automáticos já vêm com valor e não podem segurar o campo).
            val ocultosBase: Set<String> = OrdemCampos.ocultosBase(visiveis, domainId, registroNovo = recordId == null) { c ->
                if (c.computed) !computedValues[c.key].isNullOrBlank() else !viewModel.fields[c.key].isNullOrBlank()
            }
            // v205 (mockup aprovado) -- Atividades: o Item 1 fica com os mesmos campos
            // e a mesma ordem do Item 2; Custo/ha, Status, Produtividade e Custo/sc-ton
            // vão para o Resumo da O.S., abaixo de todos os itens.
            val ehSafra = domainId == "safra"
            val resumoKeys = listOf("custoHa", "status", "produtividadeScTon", "custoScTon")
            val ordemItem = listOf("categoria", "subcategoriaVariedade", "item", "unidade", "vazaoDose", "qtd", "unitario", "realizado", "emEstoque")
            val resumoCols = if (ehSafra) resumoKeys.mapNotNull { k -> camposForm.firstOrNull { it.key == k } } else emptyList()
            val grupos = (SECOES_FORM.map { Triple(it.id, it.titulo, it.sub) } + Triple("outros", "Mais dados", ""))
                .map { g ->
                    var cs = camposForm.filter { secaoDe(it) == g.first }
                    if (ehSafra) {
                        cs = cs.filter { it.key !in resumoKeys }
                        if (g.first == "itens") cs = cs.sortedBy { c -> ordemItem.indexOf(c.key).let { if (it < 0) 99 else it } }
                    }
                    g to cs
                }
                .filter { it.second.isNotEmpty() }
            val multi = if (recordId == null || domainId in OS_EDITA_ITENS) MULTI_ITEM_FORM[domainId] else null
            val itensBloco = OrdemCampos.itensSaoBloco(domainId, multi != null)
            fun ehBloco(id: String) = id == "itens" && itensBloco
            // v210 (mockup aprovado) -- regra geral dos módulos com vários itens
            // (Pedidos, Frota, Controle Interno...): o Item 1 fica só com os campos
            // do item (os mesmos do Item 2, na mesma ordem); os demais campos da
            // seção Itens descem para baixo de todos os itens, sem título nem linhas.
            val chavesItem = multi?.let { m -> (m.sel + m.inp).map { it.first } } ?: emptyList()
            val resumoGeral = mutableListOf<ColumnConfig>()
            // v458 (mockup v460 aprovado) -- os campos do item vão sempre para o bloco Item 1,
            // mesmo quando o cadastro os coloca em outra seção (Frota mostrava o Item 1 vazio).
            val temGrupoItens = grupos.any { it.first.first == "itens" }
            val gruposAjust = (if (multi != null && !ehSafra) grupos.map { (g, cs) ->
                if (g.first != "itens") g to (if (temGrupoItens) cs.filter { it.key !in chavesItem } else cs) else {
                    val doItem = (cs + cfg.columns.filter { it.key in chavesItem && it !in cs && it.type != "textarea" } /* v469 (mockup v498, item 6) -- campos do item sempre no Item 1, mesmo ocultos pela regra de exibição */).filter { c -> c.key in chavesItem || (multi.total != null && c.computed && com.bragro.mobile.ui.i18n.Idioma.tr(c.label).startsWith("Total", ignoreCase = true)) }
                    resumoGeral += cs.filter { it !in doItem }
                    g to doItem.sortedBy { c -> chavesItem.indexOf(c.key).let { if (it < 0) 99 else it } }
                }
            } else grupos).let { gs ->
                // v273 (mockup v328) -- bloco Item por último; v416 -- só quando os itens
                // são um bloco (módulos com vários itens), igual à plataforma.
                if (itensBloco) gs.sortedBy { if (it.first.first == "itens") 1 else 0 } else gs
            }
            // v412 -- igual à plataforma: a grade tem 5 campos por linha e a última
            // linha é completada, na ordem da tela, com os primeiros campos do "Ver
            // mais" (assim Período fica junto de Parcela/Vencimento/Mês-Ano, sem cortar
            // as referências). Mesma sequência que aparece no computador.
            val ocultosVerMais: Set<String> = OrdemCampos.completarLinha(
                ocultosBase,
                gruposAjust.filter { !ehBloco(it.first.first) }.flatMap { it.second }.map { it.key },
            )
            // v221 (mockup aprovado) -- Clima de hoje, foto e Copiar último ficam na
            // linha do nome do primeiro campo, à direita (o formulário sobe).
            val primeiroCampoKey = if (recordId == null) gruposAjust.firstOrNull()?.second?.firstOrNull { !it.computed && it.type != "checkbox" }?.key else null
            // v274 (mockup v329) -- bloco Item (e os itens adicionados) no fim dos campos.
            val desenharGrupo: @Composable (Triple<String, String, String>, List<ColumnConfig>) -> Unit = { g, campos ->
                // v20 -- Clima de hoje / Copiar último como ícones sem rótulo
                // no canto direito da primeira seção (QUANDO). v221: só quando não
                // há um primeiro campo com nome para recebê-los.
                SecaoFormHeader(g.second, g.third) {
                    if (false && recordId == null && primeiroCampoKey == null && g == gruposAjust.first().first) {
                        if (domainId == "clima") {
                            val climaHojeBusy by viewModel.climaHojeBusy
                            IconButton(onClick = { if (!climaHojeBusy) viewModel.preencherClimaHoje() }, modifier = Modifier.size(32.dp)) {
                                if (climaHojeBusy) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                else com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.WaterDrop, contentDescription = "Preencher com clima de hoje", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
                            }
                        }
                        // v196 -- sem copiar último registro nos módulos com vários itens (já há o copiar item).
                        if (domainId !in MULTI_ITEM_FORM) IconButton(onClick = { if (lastRecord != null) viewModel.copyFromLastRecord() }, modifier = Modifier.size(32.dp)) {
                            com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.ContentCopy, contentDescription = "Copiar último registro", tint = if (lastRecord != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), size = 22.dp)
                        }
                    }
                }
                // v16 -- seção "Itens" inteira (1º item + extras) com cores
                // invertidas: bloco branco, campos em cinza claro.
                val camposDaSecao: @Composable () -> Unit = {
                campos.forEach { col ->
                    if (!verMais && col.key in ocultosVerMais) return@forEach
                    androidx.compose.runtime.key(col.key) { Column(Modifier.layoutId(if (campoLargo(col, viewModel.optionsFor(col, lookups).orEmpty().maxOfOrNull { it.label.length } ?: 0, domainId, recordId != null)) "largo" else "meio")) campo@{
                    if (col.computed) {
                        val optionLabels = col.lookupCategory?.let { cat -> lookups[cat]?.associate { it.value to it.label } } ?: emptyMap()
                        val temPrevia = previa.containsKey(col.key)
                        val raw = if (temPrevia) previa[col.key] ?: "" else computedValues[col.key] ?: ""
                        val dica = if (temPrevia) previaDicas[col.key] else null
                        ComputedFieldDisplay(col = if (ehSafra && col.key == "realizado") col.copy(label = "Total") else col, raw = raw, optionLabels = optionLabels, dica = dica)
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                        return@campo
                    }
                    // v481 (mockup aprovado) -- editar parcela do Financeiro: juros ou desconto com + | −.
                    if (recordId != null && domainId == "financeiro" && col.key == "ajuste") {
                        JurosParcelaEdicao(viewModel)
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                        return@campo
                    }
                    // v491 (plataforma v539) -- RH: dado protegido (oculto) = cadeado à esquerda e os
                    // pontinhos preenchendo pela direita; para ver, 🔑 na linha do título.
                    if (viewModel.fields[col.key]?.contains("•") == true) {
                        com.bragro.mobile.ui.theme.NomeAoLado(com.bragro.mobile.ui.i18n.Idioma.tr(col.label).replace(Regex("\\s*\\(R\\$\\)"), ""), col.required) {
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = com.bragro.mobile.ui.theme.medidaCampo().altura).then(com.bragro.mobile.ui.theme.campo3d()).padding(horizontal = com.bragro.mobile.ui.theme.medidaCampo().margem, vertical = 7.dp), // v492 -- relevo
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Outlined.Lock, contentDescription = "Protegido", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.weight(1f))
                                Text("••••••", letterSpacing = 2.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                        return@campo
                    }
                    // v143 -- "nome ______" na mesma linha (checkbox fica como está).
                    if (col.type == "checkbox") {
                        FormField(col = col, options = viewModel.optionsFor(col, lookups), viewModel = viewModel, isMissing = col.key in missingFields)
                    } else {
                        com.bragro.mobile.ui.theme.NomeAoLado(if (col.key == "ajuste" && viewModel.opBanco()) "Juros" else com.bragro.mobile.ui.i18n.Idioma.tr(col.label).replace(Regex("\\s*\\(R\\$\\)"), ""), col.required, acoes = null, dica = col.hint) { // v280 (mockup v339) -- câmera subiu para a linha do título
                            FormField(col = col, options = viewModel.optionsFor(col, lookups), viewModel = viewModel, isMissing = col.key in missingFields)
                        }
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                    // v420 (mockup aprovado) -- baixa com "Valor pago": atraso/antecipação vão para o Juros / desconto da parcela.
                    if (recordId != null && domainId == "financeiro" && col.key == campoBaixaApp(viewModel.fields["operacao"].orEmpty()) && !computedValues["vcto"].isNullOrBlank()) {
                        BaixaValorPagoApp(viewModel, campoData = col.key, vctoIso = isoDateOnly(computedValues["vcto"].orEmpty()), valorParcela = r2(numeroBr(computedValues["liquido"]) - viewModel.ajusteOriginal))
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                    }
                    // v271 (site v314) -- opção de lançar os juros em separado.
                    if (recordId == null && col.key == "ajuste" && viewModel.opBanco()) {
                        MarcaLinha("Lançar juros em separado", viewModel.jurosSeparado, { viewModel.jurosSeparado = it }, Modifier.padding(bottom = ESPACO_CAMPOS)) // v585
                    }
                    // v410 -- o bloco "Lançar nota com itens e parcelas" foi para o fim do formulário.
                    } }
                }
                }
                // v289 (mockup v375) -- formulário de um item só (Contratos, Inventário,
                // Financeiro, Clima...): sem a caixa em volta; a caixa fica só nos
                // módulos com vários itens (Item 1 + itens extras).
                val comCaixa = multi != null || ehSafra
                if (g.first == "itens" && comCaixa && domainId in ITENS_INVERTIDOS) {
                    // v194 -- bloco Itens com mais recuo (16 dp); os campos de fora
                    // recuam o mesmo tanto, para todas as linhas terminarem no mesmo ponto.
                    // v197/v198 (mockups aprovados) -- recuo igual dos quatro lados (26 dp)
                    // e o copiar item só como ícone no canto superior direito do bloco.
                    // v281 (mockup v343) -- bloco 30 dp por fora e 14 dp por dentro: campos alinhados com os de fora.
                    com.bragro.mobile.ui.theme.FormBlockCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) /* v458 -- margem externa menor */ {
                        Box(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp)) {
                                if (ehSafra || multi != null) {
                                    // v278 (mockup v335) -- ⧉ copiar item à direita do título do bloco.
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Text("Item 1", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        // v460 (mockup v469 aprovado) -- ＋ verde ao lado do título (novo item logo abaixo).
                                        if (multi != null) IconButton(onClick = { viewModel.inserirItemExtra(0) }, modifier = Modifier.size(36.dp)) {
                                            com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.AddCircleOutline, contentDescription = "Adicionar item", tint = MaterialTheme.colorScheme.primary, size = 22.dp)
                                        }
                                    }
                                    androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 10.dp))
                                }
                                camposDaSecao()
                            }
                            // v274 (mockup v329) -- copiar item foi para a linha do título.
                        }
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 10.dp))
                } else if (g.first == "itens" && comCaixa) {
                    // v286 (mockup v362 item 4) -- bloco com borda em volta de tudo do Item.
                    com.bragro.mobile.ui.theme.FormBlockCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) /* v458 -- margem externa menor */ {
                        Column(Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 4.dp)) {
                            // v278 (mockup v335) -- bloco do item com ⧉ copiar item à direita.
                            if (multi != null) Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text("Item 1", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                IconButton(onClick = { viewModel.inserirItemExtra(0) }, modifier = Modifier.size(36.dp)) {
                                            com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.AddCircleOutline, contentDescription = "Adicionar item", tint = MaterialTheme.colorScheme.primary, size = 22.dp)
                                        }
                            }
                            camposDaSecao()
                            // v488 (mockup aprovado, item 4) -- o 1º item também mostra o Total (qtd × unitário),
                            // igual aos itens seguintes.
                            val tot = multi?.total
                            if (tot != null && cfg.columns.none { it.computed && com.bragro.mobile.ui.i18n.Idioma.tr(it.label).startsWith("Total", ignoreCase = true) }) {
                                val t1 = numItemBr(viewModel.fields[tot.first]) * numItemBr(viewModel.fields[tot.second])
                                com.bragro.mobile.ui.theme.CampoAutoLinha("Total (R$)", if (t1 > 0) java.text.NumberFormat.getCurrencyInstance(java.util.Locale("pt", "BR")).format(t1) else "")
                                androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                            }
                        }
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 10.dp))
                } else {
                    // v590 (mockup aprovado) -- cada grupo num bloco com faixa de título e a conta dos campos.
                    val nVis = campos.count { verMais || it.key !in ocultosVerMais }
                    if (nVis > 0) BlocoSecao(g.second, if (nVis == 1) "1 campo" else "$nVis campos") { GradeCampos { camposDaSecao() } }
                }
                if (g.first == "itens" && multi != null) {
                    ItensExtrasSection(domainId, multi, cfg.columns, lookups, viewModel)
                    // v488 (mockup aprovado, item 4) -- Total da O.S. (soma de todos os itens) no fim.
                    val tot = multi.total
                    if (tot != null && viewModel.itensExtras.isNotEmpty()) {
                        val soma = numItemBr(viewModel.fields[tot.first]) * numItemBr(viewModel.fields[tot.second]) +
                            viewModel.itensExtras.sumOf { x -> numItemBr(x[tot.first]) * numItemBr(x[tot.second]) }
                        Column(Modifier.padding(horizontal = RECUO_CAMPOS).padding(top = 8.dp)) {
                            com.bragro.mobile.ui.theme.CampoAutoLinha(if (domainId == "frota" || domainId == "safra") "Total da O.S." else "Total dos itens", if (soma > 0) java.text.NumberFormat.getCurrencyInstance(java.util.Locale("pt", "BR")).format(soma) else "")
                        }
                    }
                    // v460 (mockup v469 aprovado) -- o ＋ Item entre os blocos saiu: ＋ no título de cada item.
                    // v274 -- resumo geral sobe para antes do bloco Item.
                }
            }
            val obrig = camposForm.filter { it.required && !it.computed && it.type != "checkbox" }
            ProgressoObrigatorios(obrig.count { !viewModel.fields[it.key].isNullOrBlank() }, obrig.size)
            gruposAjust.filter { !ehBloco(it.first.first) }.forEach { (g, campos) -> desenharGrupo(g, campos) }
            if (multi != null && !ehSafra) {
                    if (resumoGeral.isNotEmpty()) {
                    Column(Modifier.padding(horizontal = RECUO_CAMPOS).padding(top = 18.dp)) {
                        resumoGeral.forEach { col ->
                            if (col.computed) {
                                val optionLabels = col.lookupCategory?.let { cat -> lookups[cat]?.associate { it.value to it.label } } ?: emptyMap()
                                val temPrevia = previa.containsKey(col.key)
                                val raw = if (temPrevia) previa[col.key] ?: "" else computedValues[col.key] ?: ""
                                ComputedFieldDisplay(col = col, raw = raw, optionLabels = optionLabels, dica = if (temPrevia) previaDicas[col.key] else null)
                            } else if (col.type == "checkbox") {
                                FormField(col = col, options = null, viewModel = viewModel) // v585
                            } else {
                                com.bragro.mobile.ui.theme.NomeAoLado(com.bragro.mobile.ui.i18n.Idioma.tr(col.label).replace(Regex("\\s*\\(R\\$\\)"), ""), col.required, dica = col.hint) {
                                    FormField(col = col, options = viewModel.optionsFor(col, lookups), viewModel = viewModel, isMissing = col.key in missingFields)
                                }
                            }
                            androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                        }
                    }
                }
            }
            if (ehSafra && resumoCols.isNotEmpty()) {
                // v205 -- Resumo da O.S. (soma dos itens), calculado na tela.
                fun numBr(v: String?): Double {
                    val t = v.orEmpty().trim()
                    return (if (t.contains(',')) t.replace(".", "").replace(",", ".") else t).toDoubleOrNull() ?: 0.0
                }
                val brl = java.text.NumberFormat.getCurrencyInstance(java.util.Locale("pt", "BR"))
                val totalOS = numBr(viewModel.fields["qtd"]) * numBr(viewModel.fields["unitario"]) +
                    viewModel.itensExtras.sumOf { numBr(it["qtd"]) * numBr(it["unitario"]) }
                val ha = numBr(viewModel.fields["hectare"])
                val custoHaOS = if (ha > 0 && totalOS > 0) totalOS / ha else 0.0
                val prod = numBr(viewModel.fields["produtividadeScTon"])
                val custoScOS = if (custoHaOS > 0 && prod > 0) custoHaOS / prod else 0.0
                // v210 (mockup aprovado) -- sem o título "Resumo da O.S." e sem as linhas.
                Column(Modifier.padding(horizontal = RECUO_CAMPOS).padding(top = 18.dp)) {
                    com.bragro.mobile.ui.theme.CampoAutoLinha("Total da O.S. (R$)", if (totalOS > 0) brl.format(totalOS) else "")
                    androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                    if (resumoCols.any { it.key == "custoHa" }) {
                        com.bragro.mobile.ui.theme.CampoAutoLinha("Custo/ha (R$)", if (custoHaOS > 0) brl.format(custoHaOS) else "")
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                    }
                    resumoCols.firstOrNull { it.key == "status" }?.let { col ->
                        val raw = if (previa.containsKey(col.key)) previa[col.key] ?: "" else computedValues[col.key] ?: ""
                        ComputedFieldDisplay(col = col, raw = raw, optionLabels = emptyMap(), dica = null)
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                    }
                    resumoCols.firstOrNull { it.key == "produtividadeScTon" }?.let { col ->
                        com.bragro.mobile.ui.theme.NomeAoLado(com.bragro.mobile.ui.i18n.Idioma.tr(col.label).replace(Regex("\\s*\\(R\\$\\)"), ""), col.required, dica = col.hint) {
                            FormField(col = col, options = viewModel.optionsFor(col, lookups), viewModel = viewModel, isMissing = col.key in missingFields)
                        }
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                    }
                    if (resumoCols.any { it.key == "custoScTon" }) {
                        com.bragro.mobile.ui.theme.CampoAutoLinha("Custo/sc-ton", if (custoScOS > 0) brl.format(custoScOS) else "")
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                    }
                }
            }
            textos.forEach { col ->
                if (!verMais && col.key in ocultosVerMais) return@forEach
                FormField(col = col, options = viewModel.optionsFor(col, lookups), viewModel = viewModel, isMissing = col.key in missingFields)
                androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 10.dp))
            }
            // v411 -- regra da plataforma: primeiro todos os campos (com o "Ver mais"),
            // e só no final os blocos internos (itens, Itens e parcelas).
            if (ocultosVerMais.isNotEmpty()) {
                Row(
                    modifier = Modifier.clickable { verMais = !verMais }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (verMais) {
                        Text("Ver menos ‹", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    } else {
                        Text("Ver mais", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            "${ocultosVerMais.size}",
                            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                            modifier = Modifier,
                        )
                    }
                }
            }
            gruposAjust.filter { ehBloco(it.first.first) }.forEach { (g, campos) -> desenharGrupo(g, campos) }

            // v410 (mockup v405 aprovado) -- itens e parcelas num bloco só, no FIM do
            // formulário (regra: blocos internos ficam no final).
            if (recordId == null && domainId == "financeiro") {
                val colLocal = viewModel.config.value?.columns.orEmpty().firstOrNull { it.key == "local" }
                val locais = colLocal?.let { viewModel.optionsFor(it, lookups) }.orEmpty().map { it.value }
                val notaVm: FinanceiroItensInlineViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 10.dp))
                FinanceiroItensInlineSection(
                    docNf = viewModel.fields["docNf"] ?: "",
                    data = viewModel.fields["data"] ?: "",
                    local = viewModel.fields["local"] ?: "",
                    entidade = viewModel.fields["entidade"] ?: "",
                    safra = viewModel.fields["safra"] ?: "",
                    cultura = viewModel.fields["cultura"] ?: "",
                    setor = viewModel.fields["setor"] ?: "",
                    banco = viewModel.fields["banco"] ?: "",
                    formaPgto = viewModel.fields["formaPgto"] ?: "",
                    periodo = viewModel.fields["periodo"] ?: "",
                    bruto = viewModel.fields["bruto"] ?: "",
                    onDone = onSaved,
                    viewModel = notaVm,
                    locais = locais,
                    plano = viewModel.planoParcelas,
                    ajuste = viewModel.fields["ajuste"] ?: "",
                ) {
                    val comItens = notaVm.linhasValidas().isNotEmpty()
                    PlanoParcelasSecao(viewModel, locais, porItem = notaVm.porItem, onPorItem = { notaVm.porItem = it }, comItens = comItens, totalItens = if (comItens && notaVm.comValor()) notaVm.total(viewModel.fields["bruto"] ?: "") else null, fazendasItens = if (comItens) notaVm.porFazenda(viewModel.fields["local"] ?: "", viewModel.fields["bruto"] ?: "") else emptyMap())
                }
            }

            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }
            if (offlineNotice != null) {
                Text(offlineNotice!!, color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(top = 8.dp))
            }

            // v1.6.59 -- botão Salvar do final virou ✓ na linha do título.
            androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 16.dp))
        }
    }
        }
    }
}

// Mascara de moeda ao digitar (pedido do usuario: "coloque auto
// preenchimento nos valores moeda... ponto na milhar e as ,00
// automaticamente") -- réplica exata da mesma lógica em money-input.tsx no
// site (formatBrMoneyInput/moneyRawToDisplay/toRawNumberString), pra
// digitar "970000" no app dar "970.000,00" igual no site.

/** So digitos (+ 1 "-" opcional na frente e 1 "," opcional) -- ponto de
 * milhar automatico. NAO completa ",00" aqui (ver finalizeMoneyMask abaixo)
 * -- bug real reportado pelo usuário ("não consigo preencher nenhum campo
 * do app... quando clico em outro campo"): completar ",00" a CADA tecla
 * fazia o valor exibido crescer com um ",00" fantasma que o usuário nunca
 * digitou; como o campo é recomposto a partir desse valor formatado, o
 * cursor sempre ficava reposicionado no fim de uma string maior do que o
 * que foi realmente digitado, e a tecla seguinte caía dentro da parte
 * decimal fantasma (sempre truncada em 2 dígitos) em vez de continuar a
 * parte inteira -- dava a impressão de campo travado em 1 caractere. Sem
 * completar ",00" durante a digitação, o fim da string sempre coincide com
 * o que o usuário realmente digitou. Ex. enquanto digita: "1" -> "1",
 * "1234" -> "1.234", "123,5" -> "123,5". */
private fun formatMoneyMask(raw: String): String {
    val negative = raw.trim().startsWith("-")
    val cleaned = raw.filter { it.isDigit() || it == ',' }
    val firstComma = cleaned.indexOf(',')
    val intPartRaw = if (firstComma == -1) cleaned else cleaned.substring(0, firstComma)
    // No maximo 2 casas decimais, exatamente as que o usuario ja digitou --
    // SEM completar com "00" aqui (isso so acontece no blur, ver
    // finalizeMoneyMask).
    val decPartRaw = if (firstComma == -1) "" else cleaned.substring(firstComma + 1).replace(",", "").take(2)
    val intDigits = intPartRaw.replaceFirst(Regex("^0+(?=\\d)"), "")
    if (intDigits.isEmpty() && decPartRaw.isEmpty() && firstComma == -1) return ""
    val intFormatted = groupThousands(intDigits.ifEmpty { "0" })
    if (firstComma == -1) return "${if (negative) "-" else ""}$intFormatted"
    return "${if (negative) "-" else ""}$intFormatted,$decPartRaw"
}

/** Completa a formatação quando o campo perde o foco: garante ",00" (ou
 * completa "1,5" -> "1,50") -- mesma aparência final de sempre
 * ("970.000,00"), só que aplicada ao SAIR do campo em vez de a cada tecla
 * (ver comentário acima em formatMoneyMask sobre por que isso quebrava a
 * digitação). Réplica de finalizeBrMoneyInput em money-input.tsx (site). */
private fun finalizeMoneyMask(display: String): String {
    if (display.isEmpty()) return ""
    val negative = display.startsWith("-")
    val unsigned = if (negative) display.substring(1) else display
    val parts = unsigned.split(",")
    val intFormatted = parts.getOrElse(0) { "" }.ifEmpty { "0" }
    val decFormatted = (parts.getOrElse(1) { "" } + "00").take(2)
    return "${if (negative) "-" else ""}$intFormatted,$decFormatted"
}

/** "-970.000,00" -> "-970000.00" -- mesmo formato numerico cru que o campo
 * sempre guardou em viewModel.fields (o servidor faz Number(raw)/
 * toDoubleOrNull nisso, sem mudanca nenhuma). */
private fun moneyDisplayToRaw(display: String): String {
    if (display.isEmpty()) return ""
    val negative = display.startsWith("-")
    val unsigned = if (negative) display.substring(1) else display
    val parts = unsigned.split(",")
    val intDigits = parts[0].replace(".", "").ifEmpty { "0" }
    val decPart = parts.getOrElse(1) { "00" }
    return "${if (negative) "-" else ""}$intDigits.$decPart"
}

/** "970000.00" (valor cru guardado no campo) -> "970.000,00" (exibicao) --
 * usado tanto pro valor inicial ao editar quanto a cada keystroke (o campo
 * e 100% controlado pelo valor cru, nunca guarda o texto formatado). */
private fun moneyRawToDisplay(raw: String): String {
    val n = raw.toDoubleOrNull() ?: return ""
    val negative = n < 0
    val cents = Math.round(kotlin.math.abs(n) * 100)
    val intPart = (cents / 100).toString()
    val decPart = (cents % 100).toString().padStart(2, '0')
    return "${if (negative) "-" else ""}${groupThousands(intPart)},$decPart"
}

/** v422 -- máscara de dinheiro para outros arquivos (itens da nota). */
internal fun mascaraReais(t: String): String = formatMoneyMask(t)
internal fun fecharReais(t: String): String = finalizeMoneyMask(t)

/** v422 -- campo de dinheiro dos blocos internos: "R$" na frente, milhar enquanto digita
 * e ",00" ao sair do campo (mesma máscara dos campos do formulário). */
@Composable
internal fun CampoReais(valor: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, negativo: Boolean = false, rotuloAcess: String = "Valor em reais", sinal: Int = 0) {
    // v478 (mockup 9) -- campo em bloco preenchido; com sinal: −1 = desconto ("−" e valor em verde),
    // +1 = juros ("+" e valor em laranja). Ao sair do campo completa ",00" sozinho.
    var foco by remember { mutableStateOf(false) }
    val med = com.bragro.mobile.ui.theme.medidaCampo()
    val (corSinal, fundoSinal) = when (sinal) {
        -1 -> com.bragro.mobile.ui.theme.corTomCampo(0)
        1 -> com.bragro.mobile.ui.theme.corTomCampo(2)
        else -> MaterialTheme.colorScheme.onSurface to com.bragro.mobile.ui.theme.fundoCampo(foco)
    }
    androidx.compose.foundation.text.BasicTextField(
        value = valor,
        onValueChange = { t -> onChange(formatMoneyMask(if (negativo) t else t.replace("-", ""))) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = corSinal, fontSize = med.valor.sp, fontWeight = if (sinal != 0) FontWeight.SemiBold else null, textAlign = androidx.compose.ui.text.style.TextAlign.End),
        modifier = modifier
            .semantics { contentDescription = rotuloAcess }
            .onFocusChanged { foco = it.isFocused; if (!it.isFocused && valor.isNotEmpty()) onChange(finalizeMoneyMask(valor)) }
            .heightIn(min = med.altura)
            .then(com.bragro.mobile.ui.theme.campo3d(tomPedido = when (sinal) { -1 -> 0; 1 -> 2; else -> -1 }, foco = foco))
            .padding(horizontal = med.margem, vertical = 7.dp),
        decorationBox = { inner ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (sinal != 0) Text(if (sinal < 0) "− " else "+ ", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = corSinal)
                Text("R$ ", style = MaterialTheme.typography.labelSmall, color = if (sinal != 0) corSinal else MaterialTheme.colorScheme.onSurfaceVariant)
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    if (valor.isEmpty()) Text("0,00", fontSize = med.valor.sp, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                    inner()
                }
            }
        },
    )
}

private fun groupThousands(digits: String): String =
    digits.reversed().chunked(3).joinToString(".").reversed()

// col.label de toda coluna "money" JÁ vem com "(R$)" embutido (ver
// lib/domains/registry.ts no site, ex.: "Valor (R$)", "Bruto (R$)") --
// completar de novo aqui era a causa do "há 2 (R$) (R$)" relatado pelo
// usuário. Só o "*" de obrigatório é acrescentado.
/** v143 (opção B) -- espaço entre as linhas de campos. */
private val ESPACO_CAMPOS
    @Composable get() = if (com.bragro.mobile.ui.theme.LocalEscalaCampo.current >= 1f) 34.dp else 24.dp // v588

/** v588 (mockup aprovado) -- coluna da tela de formulário: campos grandes, como na imagem. */
@Composable
private fun ColunaFormulario(modifier: Modifier, conteudo: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) =
    androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.theme.LocalEscalaCampo provides 1f) { Column(modifier = modifier, content = conteudo) }

/** v197 -- recuo dos campos fora do bloco Itens (26 dp do bloco + 1 dp da borda). */
private val RECUO_CAMPOS = 24.dp // v281 (mockup v343) -- formulário com 44 dp de margem lateral

private fun fieldLabel(col: ColumnConfig): String = col.label + if (col.required) " *" else ""

// "Itens (automático)" (itensNf) -- bug real reportado pelo usuário: o campo
// computado mostrava o JSON cru (ex.: [{"unidade":"SC","descricao":"SEM.
// SOJA M64","quantidade":20,"valorTotal":6200}]) em vez de formatado.
// Réplica de fmtValue() no site (data-table.tsx linhas 68-87): monta
// "{descricao} ({quantidade} {unidade}) {valorFormatado}" por item, juntando
// com "; ". Mesmo padrão de parse de JsonArray/JsonObject usado em
// EstoqueFazendaExtras.kt. Fallback seguro: qualquer erro de parse retorna o
// raw original (nunca quebra a tela).
// Não-private -- reutilizada em DomainListScreen.kt (agrupamento de
// registros NF-e no Financeiro), mesmo pacote (ui.domain).
internal fun formatItensNf(raw: String): String {
    return try {
        val el = kotlinx.serialization.json.Json.parseToJsonElement(raw)
        val arr = el as? kotlinx.serialization.json.JsonArray
        if (arr == null || arr.isEmpty()) return "—"
        arr.mapNotNull { it as? kotlinx.serialization.json.JsonObject }
            .joinToString("; ") { obj ->
                val descricao = obj["descricao"]?.jsonPrimitive?.contentOrNull
                val quantidade = obj["quantidade"]?.jsonPrimitive?.contentOrNull
                val unidade = obj["unidade"]?.jsonPrimitive?.contentOrNull
                val valorTotal = obj["valorTotal"]?.jsonPrimitive?.doubleOrNull
                val valorFormatado = valorTotal?.let { formatMoneyValue(it.toString()) }
                val qtdUnidade = listOfNotNull(quantidade, unidade).joinToString(" ").takeIf { it.isNotBlank() }
                buildString {
                    append(descricao ?: "")
                    if (qtdUnidade != null) append(" ($qtdUnidade)")
                    if (valorFormatado != null) append(" $valorFormatado")
                }.trim()
            }
    } catch (e: Exception) {
        raw
    }
}

// Réplica de fmtComputed() em record-form.tsx: "—" enquanto vazio (registro
// novo, ainda sem passar pelo servidor), money formatado com formatMoneyValue
// (mesma função usada em toda a lista), select mapeado pro rótulo amigável
// via lookup, itensNf formatado (linhas legíveis em vez de JSON cru), e o
// resto pelo displayValueFor genérico (datas/números).
private fun computedDisplayValue(col: ColumnConfig, raw: String, optionLabels: Map<String, String>): String {
    if (raw.isBlank()) return "—"
    if (col.money) return formatMoneyValue(raw)
    if (col.type == "select") return optionLabels[raw] ?: raw
    if (col.key == "itensNf" || (raw.trim().startsWith("[") && col.key.contains("itens", ignoreCase = true))) {
        // v272 (site v314, item 1) -- itens numa linha só: "16 itens · R$ total".
        return try {
            val arr = kotlinx.serialization.json.Json.parseToJsonElement(raw) as? kotlinx.serialization.json.JsonArray
            if (arr == null || arr.isEmpty()) "—" else {
                val total = arr.mapNotNull { (it as? kotlinx.serialization.json.JsonObject)?.get("valorTotal")?.jsonPrimitive?.doubleOrNull }.sum()
                "${arr.size} ${if (arr.size == 1) "item" else "itens"}" + (if (total > 0) " · ${formatMoneyValue(total.toString())}" else "")
            }
        } catch (e: Exception) { formatItensNf(raw) }
    }
    return displayValueFor(col.key, raw, col.type)
}

// Campo calculado (rateio, vencimento, líquido, status, numeração de O.S.
// etc.) -- caixa cinza somente-leitura, NUNCA um input, mesmo tratamento
// visual do site (record-form.tsx: "bg-muted/40" + rótulo "(calculado)").
@Composable
private fun ComputedFieldDisplay(col: ColumnConfig, raw: String, optionLabels: Map<String, String>, dica: String? = null) {
    // v143 (mockup aprovado, opção B) -- "nome ......... AUTO": nome em
    // cinza, linha pontilhada e AUTO na ponta, sem caixa.
    Column(modifier = Modifier.fillMaxWidth()) {
        // v281 (mockup v343 item K) -- automáticos sem maiúsculas (ex.: "REPOR" -> "Repor").
        val valorAuto = computedDisplayValue(col, raw, optionLabels).let { v -> if (v.any { it.isLetter() } && v == v.uppercase()) com.bragro.mobile.ui.domain.exibirTexto(v) else v }
        // v478 (mockup 4) -- status (e os "dias para") pintados de verde, amarelo ou laranja.
        val tom = when {
            Regex("status|^acaoRh$", RegexOption.IGNORE_CASE).containsMatchIn(col.key) -> when (statusTone(raw)) { Tone.WARN -> 1; Tone.BAD -> 2; else -> 0 }
            col.key.startsWith("diasP") -> raw.replace(",", ".").toDoubleOrNull()?.let { d -> if (d < 0) 2 else if (d <= 30) 1 else 0 } ?: 0
            else -> 0
        }
        com.bragro.mobile.ui.theme.CampoAutoLinha(com.bragro.mobile.ui.i18n.Idioma.tr(col.label).replace(Regex("\\s*\\(R\\$\\)"), ""), valorAuto, tom)
        // Dica útil da prévia (ex.: "saldo anterior R$ 9.680,00").
        if (!dica.isNullOrBlank()) {
            Text(dica, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

// Tonalidade de verde da marca (mesma da barra inferior de navegação)
// explícita em TODOS os campos de registro -- pedido do usuário ("aplique
// a tonalidade de verde da barra inferior de botões em todos os campos de
// registros"). Usa `colorScheme.primary` (não mais o BrGreen fixo) --
// pedido do usuário ("no modo claro e escuro siga a cor da barra inferior
// para as listas suspensas dos módulos e dos campos"): BrGreen é uma
// constante única (0xFF2F6F4F) que não muda com o tema, enquanto a barra
// inferior (NavigationBar, ver BottomNavBar.kt) usa colorScheme.primary, que
// É diferente por tema (BrGreenPrimaryLight/BrGreenPrimaryDark, ver
// Theme.kt) -- com BrGreen fixo, o campo ficava com um verde ligeiramente
// diferente do da barra inferior no modo escuro. colorScheme.primary garante
// que os dois sempre batem, em qualquer tema.
// Preenchido com a MESMA cor dos blocos (Cards) + sem borda -- pedido do
// usuário ("preeencha os campos da mesma cor dos blocos e rretire as
// bordas odss campos"). Antes o campo tinha fundo transparente (só a
// borda demarcava onde clicar) -- agora container = colorScheme.surface,
// o mesmo token que os Cards usam (ver AppCard.kt/Theme.kt), então campo e
// bloco ficam visualmente no mesmo tom. Bordas (focada e não-focada) viram
// transparentes nos dois estados -- quem demarca o campo agora é só o
// preenchimento, igual um bloco.
@Composable
private fun greenFieldColors() = com.bragro.mobile.ui.theme.appFieldColors()

// Mesmas cores de sempre, só com a borda/rótulo em vermelho quando o campo
// está na lista de "faltando" depois de uma tentativa de Salvar (pedido do
// usuário: validação de obrigatório em todos os módulos) -- também some o
// cursor e ícones da cor de erro, senão fica um vermelho só na borda e o
// resto verde, inconsistente.
// Borda vermelha PRESERVADA de propósito aqui (diferente de greenFieldColors
// acima) -- não é decoração, é o único sinal visual de "campo obrigatório
// faltando" depois de uma tentativa de Salvar. Container também preenchido
// com a cor dos blocos (mesmo critério do campo normal), só a borda que
// continua vermelha em vez de transparente.
@Composable
private fun errorFieldColors() = OutlinedTextFieldDefaults.colors(
    unfocusedBorderColor = MaterialTheme.colorScheme.error,
    focusedBorderColor = MaterialTheme.colorScheme.error,
    focusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
    unfocusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
    unfocusedLabelColor = MaterialTheme.colorScheme.error,
    focusedLabelColor = MaterialTheme.colorScheme.error,
    cursorColor = MaterialTheme.colorScheme.error,
    focusedTrailingIconColor = MaterialTheme.colorScheme.error,
    unfocusedTrailingIconColor = MaterialTheme.colorScheme.error,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormField(col: ColumnConfig, options: List<LookupEntity>?, viewModel: DomainFormViewModel, isMissing: Boolean = false) {
    val value = viewModel.fields[col.key] ?: ""
    val fieldColors = if (isMissing) errorFieldColors() else greenFieldColors()

    when (col.type) {
        "checkbox" -> {
            MarcaLinha(col.label + if (col.required) " *" else "", value == "true", { viewModel.setField(col.key, it.toString()) }, dica = col.hint) // v585
        }
        "select" -> {
            // Combobox pesquisavel -- pedido do usuario ("quando clicar no
            // campo apareça o teclado para facilitar a busca... são todos os
            // campos que possuem lista suspensa de todos os módulos"). Antes
            // o campo era "readOnly = true" (só abria a lista pra rolar e
            // tocar, sem teclado nenhum) -- inútil pra listas longas como
            // Local/Entidade/Categoria com dezenas de itens. Agora o campo é
            // editável de verdade: digitar abre o teclado E filtra a lista
            // (igual ao SearchableSelect novo em record-form.tsx no site).
            var expanded by remember { mutableStateOf(false) }
            // v275 (mockup v330) -- listas suspensas em minúsculas (só a exibição).
            val optionLabels = options?.associate { it.value to exibirTexto(it.label) } ?: emptyMap()
            val staticOpts = col.staticOptions
            // (valor, rotulo) na mesma ordem que já vinha (staticOpts
            // preserva ordem própria do domínio; options já chega ordenado
            // alfabeticamente do Room -- ver LookupDao.byCategory).
            val allOptions: List<Pair<String, String>> = staticOpts?.map { it to exibirTexto(it) }
                ?: options?.map { it.value to exibirTexto(it.label) }
                ?: emptyList()
            var query by remember(value) { mutableStateOf(optionLabels[value] ?: exibirTexto(value)) }
            // v1.6.23 -- ao abrir mostra tudo; filtra só depois de digitar.
            var digitou by remember(value) { mutableStateOf(false) }
            val filtered = remember(query, allOptions, digitou) {
                val q = query.trim()
                if (q.isEmpty() || !digitou) allOptions else allOptions.filter { it.first == OPCAO_TODAS || it.second.contains(q, ignoreCase = true) }
            }
            // "+Criar" -- paridade nativa do pedido do usuário ("em todas as
            // listas suspensas da plataforma coloque a opção criar na
            // segunda posição... abasteça automaticamente o banco de dados,
            // com CAIXA ALTA e acentos obrigatórios"), mesmo gate do site
            // (searchable-select.tsx: só campos com lookupCategory de
            // verdade, não staticOptions fixos; exige >=2 letras digitadas;
            // some se já existe uma opção idêntica, ignorando maiúscula/
            // minúscula). A normalização em si (CAIXA ALTA + acentos
            // preservados) acontece no servidor (toCanonicalUpper), não aqui.
            val creatableCategory = if (staticOpts == null) viewModel.effectiveLookupCategory(col) else null
            val trimmedQuery = query.trim()
            val canCreate = creatableCategory != null &&
                trimmedQuery.length >= 2 &&
                allOptions.none { it.second.equals(trimmedQuery, ignoreCase = true) }
            var creating by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it; if (it) digitou = false }) {
                // v175 -- lista sem setinha: linha com a dobra na ponta direita.
                androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.theme.LocalCampoLista provides true) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { typed -> query = typed; digitou = true; expanded = true },
                    label = { Text(fieldLabel(col)) },
                    // autoCorrect = false -- pedido do usuário ("digito letras
                    // pra frente mas não consigo apagar com o cursor"): em
                    // alguns teclados (Gboard/Samsung Keyboard) com correção
                    // automática ligada, apagar o fim de uma palavra que bate
                    // com uma sugestão do dicionário faz o próprio teclado
                    // reinserir os caracteres apagados (efeito de
                    // "autocorreção reversa") -- dá exatamente a impressão de
                    // "backspace não funciona". Não é comportamento do app,
                    // mas desligar autoCorrect no campo evita o teclado brigar
                    // com a edição.
                    keyboardOptions = KeyboardOptions(autoCorrect = false),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    colors = fieldColors,
                )
                }
                // DropdownMenu (não ExposedDropdownMenu) + exposedDropdownSize()
                // -- ExposedDropdownMenu do material3 1.2.1 NÃO expõe
                // `properties` (só apareceu em versões mais novas), então o
                // fix precisou trocar pro DropdownMenu "cru" com o modifier
                // exposedDropdownSize() (replica a largura do campo âncora,
                // mesmo efeito visual do ExposedDropdownMenu) pra poder
                // passar properties = PopupProperties(focusable = false).
                // Causa raiz do bug reportado ("coloco o cursor no fim pra
                // apagar e ele não se move, mas letra por letra vai sendo
                // excluída no teclado"): o Popup por trás é FOCUSABLE por
                // padrão, e como a lista filtrada muda a cada tecla (o popup
                // é recomposto a cada letra digitada), em certos aparelhos
                // isso disputa foco/conexão de IME com o campo de texto -- a
                // edição acontece por baixo, mas o campo não repinta o
                // cursor. O campo de Data nunca teve esse problema porque não
                // usa nenhum popup desse tipo.
                com.bragro.mobile.ui.theme.MenuSuspenso(
                    expanded = expanded,
                    modifier = Modifier.exposedDropdownSize(),
                    properties = androidx.compose.ui.window.PopupProperties(focusable = false),
                    onDismissRequest = {
                        expanded = false
                        // Fechou sem escolher nada novo -- volta o texto pro
                        // que realmente está selecionado (senão um texto
                        // digitado e não confirmado ficaria "preso" no campo).
                        query = optionLabels[value] ?: value
                    },
                ) {
                    DropdownMenuItem(text = { Text("(vazio)") }, onClick = {
                        // try/catch -- pedido do usuário ("quando clico vazio
                        // o app é fechado totalmente"): qualquer exceção aqui
                        // (ex.: efeito colateral de um campo dependente
                        // configurado de forma inesperada no servidor) agora
                        // vira um aviso na tela em vez de derrubar o app
                        // inteiro, e vai pro Crashlytics pra diagnóstico.
                        try {
                            viewModel.setField(col.key, "")
                            query = ""
                        } catch (e: Exception) {
                            com.bragro.mobile.data.AppLog.e("DomainFormScreen", "Erro ao esvaziar campo ${col.key}", e)
                            viewModel.errorMessage.value = "Falha ao limpar. Tente de novo."
                        }
                        expanded = false
                    })
                    // "+Criar" na 2ª posição -- mesmo lugar do site
                    // (SearchableSelect: logo após "—"). Ao confirmar, chama
                    // o servidor (quickCreateLookupItemAction) e só então
                    // seleciona o valor -- nunca otimista, pra não ficar
                    // fora de sincronia se o servidor reaproveitar um valor
                    // existente diferente do texto digitado.
                    if (canCreate) {
                        DropdownMenuItem(
                            text = { Text(if (creating) "Cadastrando..." else "Criar \"$trimmedQuery\"", color = MaterialTheme.colorScheme.primary) },
                            enabled = !creating,
                            leadingIcon = { IconeNegrito(Icons.Outlined.AddCircleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, size = 18.dp) },
                            onClick = {
                                creating = true
                                viewModel.quickCreateLookupOption(creatableCategory!!, trimmedQuery) { created ->
                                    creating = false
                                    if (created != null) {
                                        viewModel.setField(col.key, created)
                                        query = created
                                    }
                                    expanded = false
                                }
                            },
                        )
                    }
                    if (filtered.isEmpty()) {
                        DropdownMenuItem(text = { Text("Nenhum resultado", color = MaterialTheme.colorScheme.onSurfaceVariant) }, onClick = {}, enabled = false)
                    }
                    for ((optValue, optLabel) in filtered) {
                        if (optValue == OPCAO_TODAS) {
                            DropdownMenuItem(text = { Text(com.bragro.mobile.ui.domain.exibirTexto(optLabel), fontWeight = FontWeight.Bold) }, onClick = {
                                viewModel.liberarTodas(col.key)
                            })
                            continue
                        }
                        DropdownMenuItem(selecionado = optValue == value, text = { Text(com.bragro.mobile.ui.domain.exibirTexto(optLabel)) }, onClick = {
                            try {
                                viewModel.setField(col.key, optValue)
                                query = optLabel
                            } catch (e: Exception) {
                                com.bragro.mobile.data.AppLog.e("DomainFormScreen", "Erro ao selecionar valor em ${col.key}", e)
                                viewModel.errorMessage.value = "Falha ao selecionar. Tente de novo."
                            }
                            expanded = false
                        })
                    }
                }
            }
        }
        "number" -> {
            if (col.money) {
                // Mascara de milhar/centavos automatica (pedido do usuario:
                // "970000" -> "970.000,00" enquanto digita, mesma mascara
                // do site -- ver money-input.tsx). "viewModel.fields"
                // continua guardando o numero cru ("970000.00", igual
                // antes), so a EXIBICAO e formatada -- o parser do servidor
                // no Number(raw)/toDoubleOrNull nao precisou mudar.
                //
                // Estado local "display" (em vez de recalcular sempre via
                // moneyRawToDisplay(value)) -- bug real reportado pelo
                // usuário ("não consigo preencher nenhum campo... quando
                // clico em outro campo"): recalcular a exibição a partir do
                // valor cru a cada tecla sempre reintroduzia ",00" (2 casas
                // fixas), mesmo depois de tirar o auto-preenchimento de
                // formatMoneyMask -- o valor cru sempre carrega centavos
                // (".00" por padrão). Com estado local, o campo mostra
                // exatamente o que foi digitado enquanto o usuário digita, e
                // só sincroniza com o valor cru (útil ao ABRIR um registro
                // existente, carregado de forma assíncrona) enquanto o
                // campo não está com foco -- padrão "uncontrolled enquanto
                // focado, sincronizado quando não".
                var focused by remember { mutableStateOf(false) }
                var display by remember { mutableStateOf(moneyRawToDisplay(value)) }
                LaunchedEffect(value, focused) {
                    if (!focused) display = moneyRawToDisplay(value)
                }
                OutlinedTextField(
                    value = display,
                    onValueChange = { typed ->
                        val formatted = formatMoneyMask(typed)
                        display = formatted
                        viewModel.setField(col.key, moneyDisplayToRaw(formatted))
                    },
                    label = { Text(fieldLabel(col)) },
                    // v252 (mockup v251) -- R$ só aparece com valor digitado.
                    // v260 (mockup v255, item 10) -- e colado no número, à direita.
                    visualTransformation = RsColadoTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth().onFocusChanged { state ->
                        val wasFocused = focused
                        focused = state.isFocused
                        if (wasFocused && !state.isFocused) {
                            // Perdeu o foco -- completa ",00"/casas decimais
                            // faltando (ver finalizeMoneyMask acima).
                            val finalized = finalizeMoneyMask(display)
                            display = finalized
                            viewModel.setField(col.key, moneyDisplayToRaw(finalized))
                        }
                    },
                    singleLine = true,
                    colors = fieldColors,
                )
            } else {
                // BUG real encontrado (Sentry SISTEMA-AGRO-BRA-3, "Hectare
                // (ha): valor numérico inválido", POST /api/offline-sync,
                // domainId "safra"): KeyboardType.Decimal mostra a tecla ","
                // em teclado numérico de aparelho com locale pt-BR (não "."),
                // e este campo (diferente do "money" acima, que já passa por
                // moneyDisplayToRaw) guardava o texto digitado cru -- "45,5"
                // virava Number("45,5") = NaN no servidor, rejeitado pelo
                // Zod. Afeta qualquer campo number não-money com casas
                // decimais (Hectare, Qtd, Produtividade, Vazão/Dose): o
                // usuário só via "erro 400" genérico ao sincronizar depois
                // de digitar um valor quebrado. Troca "," por "." a cada
                // tecla -- campo continua 100% controlado por um único valor
                // (sem exibição/valor cru separados como no money), então o
                // que aparece na tela já é o que vai pro servidor.
                OutlinedTextField(
                    value = value,
                    onValueChange = { viewModel.setField(col.key, it.replace(",", ".")) },
                    label = { Text(fieldLabel(col)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors,
                )
            }
        }
        "date" -> {
            // Ícone de calendário dentro do campo -- pedido do usuário ("o
            // ícone copiar em campos de data... coloque ao lado dentro do
            // campo um calendário para aplicar a data"): antes só dava pra
            // digitar a data na mão (DD/MM/AAAA), sem nenhum seletor.
            var showPicker by remember { mutableStateOf(false) }
            OutlinedTextField(
                value = value,
                onValueChange = { viewModel.setField(col.key, it) },
                label = { Text(fieldLabel(col)) },
                // v201 -- sem "DD/MM/AAAA" (só a linha e o calendário).
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = fieldColors,
                trailingIcon = {
                    // Cor verde -- pedido do usuário ("nos campos que houver
                    // calendário altere o ícone para cor verde").
                    IconButton(onClick = { showPicker = true }) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = "Escolher data", tint = MaterialTheme.colorScheme.primary) // v460 (mockup v470) -- calendário verde
                    }
                },
            )
            if (showPicker) com.bragro.mobile.ui.domain.CalendarioApp(value, onFechar = { showPicker = false }, onEscolher = { viewModel.setField(col.key, it) }, nome = fieldLabel(col).removeSuffix(" *"))
        }
        "textarea" -> {
            OutlinedTextField(
                value = value,
                onValueChange = { viewModel.setField(col.key, it) },
                label = { Text(fieldLabel(col)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                colors = fieldColors,
            )
        }
        else -> {
            OutlinedTextField(
                value = value,
                onValueChange = { viewModel.setField(col.key, it) },
                label = { Text(fieldLabel(col)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = fieldColors,
            )
        }
    }
    if (isMissing) {
        Text("Campo obrigatório", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
    }
    // v310 -- com o nome ao lado, a ajuda vira ⓘ (DicaInfo) junto do nome.
    if (col.hint != null && col.type != "checkbox" && !com.bragro.mobile.ui.theme.LocalNomeAoLado.current) {
        Text(col.hint, style = MaterialTheme.typography.bodySmall)
    }
    // v85 -- aviso do Agrofit (registro no MAPA) embaixo do item.
    col.agrofit?.let { AgrofitAviso(it, viewModel.fields[col.key], viewModel.fields) }
    // v86 -- guia de pragas embaixo do Alvo.
    col.guiaPraga?.let { GuiaPraga(cultura = viewModel.fields[it.culturaField], alvo = viewModel.fields[col.key]) }
    // v1.6.1 (mockup v102, item 5) -- Estoque: Inicial só no 1º lançamento do item.
    if (viewModel.domainId == "estoque" && col.key == "inicial") {
        viewModel.inicialJaLancadoEm?.let { d ->
            Text(
                "🔒 Saldo inicial já lançado em ${d.split("-").reversed().joinToString("/")}. Edite aquele lançamento.",
                style = MaterialTheme.typography.bodySmall,
                color = corAtencao(),
            )
        }
    }
    // v99 -- Frota: última leitura do veículo embaixo de Km/Odômetro e Horímetro.
    if (viewModel.domainId == "frota" && (col.key == "kmOdometro" || col.key == "horimetro")) {
        LeituraFrotaAuto(viewModel, if (col.key == "kmOdometro") "km" else "horas")
    }
}

// Conversão pro DatePicker (Material3) -- ele trabalha em epoch millis UTC,
// o campo trabalha em texto "DD/MM/AAAA". Calendar com fuso UTC explícito
// (nunca o fuso do aparelho) pra não "voltar um dia" -- mesmo cuidado já
// documentado em isoDateToBr/brDateToIso (StatusStyle.kt).
private fun millisToBrDate(millis: Long): String {
    val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    cal.timeInMillis = millis
    val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
    val mo = cal.get(java.util.Calendar.MONTH) + 1
    val y = cal.get(java.util.Calendar.YEAR)
    return "%02d/%02d/%04d".format(d, mo, y)
}


/** Cabeçalho de seção do formulário (QUANDO · número e datas). */
@Composable
private fun SecaoFormHeader(titulo: String, sub: String, acoes: @Composable () -> Unit = {}) {
    // v183 (mockup aprovado) -- sem títulos de seção (como na plataforma):
    // os campos seguem direto; ficam só os ícones de ação (Copiar último /
    // Clima de hoje) no canto direito, acima do primeiro campo.
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
        acoes()
    }
}

/** v590 -- campo que ocupa a linha toda: texto comprido, marcação, listas de nomes grandes e a baixa da parcela. */
private fun campoLargo(c: ColumnConfig, maiorOpcao: Int, domainId: String, editando: Boolean): Boolean =
    c.type == "textarea" || c.type == "checkbox" || maiorOpcao > 20 || c.label.length > 24 ||
        Regex("^(descricao|nome|observ|endereco|email|chave)", RegexOption.IGNORE_CASE).containsMatchIn(c.key) ||
        (editando && domainId == "financeiro" && (c.key == "ajuste" || c.key.startsWith("data", true)))

/** v590 (mockup aprovado) -- campos dois a dois; em tela estreita ou letra grande, um por linha. */
@Composable
private fun GradeCampos(conteudo: @Composable () -> Unit) {
    val umaColuna = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.2f || androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 340
    androidx.compose.ui.layout.Layout(content = conteudo, modifier = Modifier.fillMaxWidth()) { medidos, c ->
        val vao = 10.dp.roundToPx()
        val meia = (c.maxWidth - vao) / 2
        val largos = medidos.map { umaColuna || it.layoutId != "meio" }
        val pecas = medidos.mapIndexed { i, m -> (if (largos[i]) c.maxWidth else meia).let { w -> m.measure(androidx.compose.ui.unit.Constraints(minWidth = w, maxWidth = w)) } }
        val pos = ArrayList<androidx.compose.ui.unit.IntOffset>(pecas.size)
        var y = 0; var alt = 0; var segunda = false
        pecas.forEachIndexed { i, p ->
            if (largos[i]) {
                if (segunda) { y += alt; segunda = false }
                pos += androidx.compose.ui.unit.IntOffset(0, y); y += p.height; alt = 0
            } else if (segunda) {
                pos += androidx.compose.ui.unit.IntOffset(meia + vao, y); y += maxOf(alt, p.height); alt = 0; segunda = false
            } else { pos += androidx.compose.ui.unit.IntOffset(0, y); alt = p.height; segunda = true }
        }
        if (segunda) y += alt
        layout(c.maxWidth, y) { pecas.forEachIndexed { i, p -> p.placeRelative(pos[i]) } }
    }
}

/** v590 (mockup aprovado) -- bloco do formulário: faixa na cor da categoria e os campos embaixo. */
@Composable
internal fun BlocoSecao(titulo: String, direita: String, conteudo: @Composable () -> Unit) {
    val c = com.bragro.mobile.ui.theme.cores()
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(20.dp)).background(c.apoio)) {
        Row(Modifier.fillMaxWidth().background(c.principal).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(titulo, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = c.texto, modifier = Modifier.weight(1f))
            Text(direita, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.texto)
        }
        Column(Modifier.fillMaxWidth().padding(start = 13.dp, end = 13.dp, top = 13.dp, bottom = 4.dp)) { conteudo() }
    }
}

/** v590 -- "Campos obrigatórios · 2 de 5" com a barra. */
@Composable
internal fun ProgressoObrigatorios(feitos: Int, total: Int) {
    if (total <= 0) return
    val c = com.bragro.mobile.ui.theme.cores()
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(20.dp)).background(c.principal).padding(horizontal = 14.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row { Text("Campos obrigatórios", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = c.texto, modifier = Modifier.weight(1f)); Text("$feitos de $total", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = c.texto) }
        Box(Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)).background(if (c.escuro) androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.3f) else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.62f))) {
            Box(Modifier.fillMaxWidth(feitos.toFloat() / total).height(9.dp).clip(RoundedCornerShape(5.dp)).background(if (c.escuro) com.bragro.mobile.ui.theme.AmareloAtencao else androidx.compose.ui.graphics.Color(0xFFB97A00)))
        }
    }
}

/** Linhas de itens extras + "Adicionar item nesta O.S." (padrão Safra). */
@Composable
private fun ItensExtrasSection(
    domainId: String,
    multi: MultiItemCfg,
    columns: List<ColumnConfig>,
    lookups: Map<String, List<LookupEntity>>,
    viewModel: DomainFormViewModel,
) {
    val porChave = columns.associateBy { it.key }
    val sel = multi.sel.filter { porChave.containsKey(it.first) }
    val inp = multi.inp.filter { porChave.containsKey(it.first) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // v1.6.22 (mockup v127) -- ⧉ Copiar o item principal para uma nova linha.
        // v198 -- o copiar item fica dentro do bloco Itens (canto superior
        // direito); aqui só sobra quando o módulo não tem o bloco.
        // v274 (mockup v329) -- copiar item fica na linha do título.
        viewModel.itensExtras.forEachIndexed { i, x ->
            com.bragro.mobile.ui.theme.FormBlockCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) /* v458 -- margem externa menor */ { // v281 -- 30 dp por fora
                // v199 (mockup aprovado) -- itens repetidos no mesmo padrão do
                // primeiro: um campo por linha, nome em cima, listas com o
                // cantinho, traço do automático no centro e recuo de 26 dp.
                Column(modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 6.dp)) { // v458 -- 10 dp por dentro
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Item ${i + 2}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.inserirItemExtra(i + 1) }, modifier = Modifier.size(36.dp)) {
                                            com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.AddCircleOutline, contentDescription = "Adicionar item", tint = MaterialTheme.colorScheme.primary, size = 22.dp)
                                        }
                        IconButton(onClick = { viewModel.removeItemExtra(i) }, modifier = Modifier.size(36.dp)) {
                            com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Delete, contentDescription = "Remover item", tint = com.bragro.mobile.ui.domain.corAtencao(), size = 22.dp)
                        }
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 10.dp))
                    // v232 -- itens extras filtram pela Operação/Categoria/Subcategoria, igual ao Item 1.
                    val valorItem: (String) -> String? = { key -> x[key]?.takeIf { it.isNotBlank() } ?: viewModel.fields[key] }
                    sel.filter { (k, _) -> !viewModel.sugestaoVazia(porChave.getValue(k), valorItem) }.forEach { (k, rotulo) ->
                        val c = porChave.getValue(k)
                        val cat = c.dependsOn?.let { d -> c.lookupCategoryByValue?.get(x[d] ?: "") } ?: c.lookupCategory
                        val opts = (c.staticOptions?.map { it to it } ?: viewModel.filtrarSugeridas(c, lookups[cat].orEmpty(), valorItem).map { it.value to it.label })
                            .sortedBy { it.second.lowercase() }
                        com.bragro.mobile.ui.theme.NomeAoLado(rotulo) {
                            androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.theme.LocalCampoLista provides true) {
                                com.bragro.mobile.ui.theme.SearchableDropdownField(
                                    value = x[k] ?: "",
                                    label = rotulo,
                                    options = opts,
                                    onSelect = { v ->
                                        x[k] = v
                                        columns.filter { it.dependsOn == k }.forEach { dep -> if (!x[dep.key].isNullOrEmpty()) x[dep.key] = "" }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    dense = true,
                                )
                            }
                        }
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                    }
                    inp.forEach { (k, rotulo) ->
                        val nome = when (rotulo) { "Qtd" -> "Quantidade"; "Unitário" -> "Unitário (R$)"; else -> rotulo }
                        com.bragro.mobile.ui.theme.NomeAoLado(nome) {
                            OutlinedTextField(
                                value = x[k] ?: "",
                                onValueChange = { v ->
                                    x[k] = v.replace(',', '.').filter { ch -> ch.isDigit() || ch == '.' }
                                    // v1.6.22 -- Safra: Qtd sugerida = Dose/ha × Hectare da O.S.
                                    if (domainId == "safra" && k == "vazaoDose") {
                                        val d = x[k]?.toDoubleOrNull()
                                        val hs = viewModel.fields["hectare"].orEmpty()
                                        val ha = (if (hs.contains(',')) hs.replace(".", "").replace(",", ".") else hs).toDoubleOrNull()
                                        if (d != null && ha != null && ha > 0) x["qtd"] = "%.2f".format(java.util.Locale.US, d * ha).trimEnd('0').trimEnd('.')
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                    }
                    multi.total?.let { (a, b) ->
                        val t = (x[a]?.toDoubleOrNull() ?: 0.0) * (x[b]?.toDoubleOrNull() ?: 0.0)
                        com.bragro.mobile.ui.theme.CampoAutoLinha("Total (R$)", if (t > 0) java.text.NumberFormat.getCurrencyInstance(java.util.Locale("pt", "BR")).format(t) else "")
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                    }
                    if (domainId == "safra") {
                        // v205 -- Em Estoque em cada item (sai do Estoque quando tem item + quantidade).
                        com.bragro.mobile.ui.theme.CampoAutoLinha("Em Estoque", if (!x["item"].isNullOrBlank() && (x["qtd"]?.toDoubleOrNull() ?: 0.0) > 0) "Sim" else "")
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = ESPACO_CAMPOS))
                    }
                    // v1.6.24 -- consulta do MAPA (Agrofit) também em cada item adicionado.
                    porChave["item"]?.agrofit?.let { cfg -> AgrofitAviso(cfg, x["item"], viewModel.fields + x) }
                }
            }
        }
        // v194 (mockup aprovado) -- sem "Adicionar item nesta O.S.": o
        // copiar item já cria o item novo (igual à plataforma, v193).
        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 6.dp))
    }
}

/** v99 (mockup v99, item 1) -- "Última leitura deste veículo", igual à plataforma
 * (components/domain/ultima-leitura-frota.tsx); o custo por km/hora usa a diferença. */
/** v1.6.1 (mockup v102, item 1) -- "Última leitura" e "Rodado" (automáticos) embaixo de Km e Horímetro. */
@Composable
private fun LeituraFrotaAuto(viewModel: DomainFormViewModel, tipo: String) {
    val l = viewModel.leituraFrota
    fun txt(k: String) = (l?.get(k) as? kotlinx.serialization.json.JsonPrimitive)?.let { if (it.isString) it.content else it.toString() }?.takeIf { it != "null" }
    if (viewModel.fields["frota"].isNullOrBlank()) return
    val nfmt = java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 1 }
    val ultima = txt(if (tipo == "km") "km" else "horas")?.toDoubleOrNull()
    val quando = txt(if (tipo == "km") "data" else "dataHoras")?.let { if (it.length >= 10) " · ${it.substring(8, 10)}/${it.substring(5, 7)}" else "" }.orEmpty()
    val os = if (tipo == "km") txt("os")?.let { " · O.S. $it" }.orEmpty() else ""
    val atual = viewModel.fields[if (tipo == "km") "kmOdometro" else "horimetro"]?.replace(".", "")?.replace(",", ".")?.toDoubleOrNull()
    val diff = if (ultima != null && atual != null && atual > 0) atual - ultima else null
    val un = if (tipo == "km") "km" else "h"
    // v491 (plataforma v536/v537) -- um campo por linha, automáticos em verde com ✓ (laranja se a leitura for menor).
    Column(Modifier.fillMaxWidth().padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        com.bragro.mobile.ui.theme.CampoAutoLinha(if (tipo == "km") "Última leitura (km)" else "Último horímetro", if (ultima != null) "${nfmt.format(ultima)} $un$quando$os" else "primeira leitura")
        com.bragro.mobile.ui.theme.CampoAutoLinha(
            if (tipo == "km") "Km rodados" else "Horas trabalhadas",
            when {
                diff == null -> ""
                diff < 0 -> "menor que a última — confira"
                else -> "${nfmt.format(diff)} $un"
            },
            if (diff != null && diff < 0) 2 else 0,
        )
    }
}

/** v260 (mockup v255, item 10) -- "R$ " colado no número (à direita), só
 *  quando há valor; o texto editado continua sendo só o número. */
private val RsColadoTransformation = androidx.compose.ui.text.input.VisualTransformation { t ->
    if (t.text.isEmpty()) androidx.compose.ui.text.input.TransformedText(t, androidx.compose.ui.text.input.OffsetMapping.Identity)
    else androidx.compose.ui.text.input.TransformedText(
        androidx.compose.ui.text.AnnotatedString("R$ ") + t,
        object : androidx.compose.ui.text.input.OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = offset + 3
            override fun transformedToOriginal(offset: Int): Int = (offset - 3).coerceIn(0, t.text.length)
        },
    )
}

/** v275 (mockup v330) -- título grande: fica a parte relevante, sem cortar. */
internal fun tituloCurto(t: String): String {
    if (t.length <= 14) return t
    val semPrefixo = Regex("^(controle|monitoramento|gestão|cadastro|registro|lançamento)s? de ", RegexOption.IGNORE_CASE).replace(t, "")
        .replaceFirstChar { it.titlecase() }
    if (semPrefixo.length <= 14) return semPrefixo
    // v283 (mockup v355 item 4) -- "Mão" sozinho não diz nada: fica "Mão de obra".
    if (semPrefixo.startsWith("Mão de obra", ignoreCase = true)) return "Mão de obra"
    return semPrefixo.split(" ", " / ", "/").first().trim()
}


// v404 (mockup aprovado) -- Financeiro: bloco "Parcelas" (Período com 2+ parcelas).
// Juros / ajuste: Igual, Proporcional, Só na 1ª, Só na última (negativo = desconto).
// Fazenda: mesma em todas ou por parcela. Vencimento editável por parcela.
// v414 -- as contas ficam em ParcelasCalc.kt (testadas em ParcelasCalcTest.kt).
private fun periodoParcelas(p: String): Pair<Int, Int> = ParcelasCalc.periodoParcelas(p)
private fun numeroBr(t: String?): Double = ParcelasCalc.numeroBr(t)
private fun r2(v: Double) = ParcelasCalc.r2(v)
private fun distribuirAjusteApp(total: Double, n: Int, modo: String): List<Double> = ParcelasCalc.distribuirAjuste(total, n, modo)
private fun ehFazendaApp(l: String) = ParcelasCalc.ehFazenda(l)

/** v404/v405/v411 (mockups aprovados) -- Parcelas no fim do formulário, dentro de
 * "Itens e parcelas". O Juros / desconto mora só aqui (+ Juros / − Desconto e o
 * valor, sem sinal) e alimenta toda a operação (grava em fields["ajuste"]). */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun PlanoParcelasSecao(viewModel: DomainFormViewModel, locais: List<String>, porItem: Boolean = false, onPorItem: (Boolean) -> Unit = {}, comItens: Boolean = false, totalItens: Double? = null, fazendasItens: Map<String, Double> = emptyMap()) {
    val (_, n) = periodoParcelas(viewModel.fields["periodo"].orEmpty())
    val semJuros = viewModel.opBanco() && viewModel.jurosSeparado
    // v481 -- começa no sinal do que já estava salvo (desconto continua desconto).
    var sinal by remember { mutableStateOf(if (numeroBr(viewModel.fields["ajuste"]) < 0) -1 else 1) }
    var jurosTxt by remember { mutableStateOf(numeroBr(viewModel.fields["ajuste"]).let { if (it == 0.0) "" else java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { minimumFractionDigits = 2; maximumFractionDigits = 2 }.format(kotlin.math.abs(it)) }) }
    var modo by remember { mutableStateOf("igual") }
    // v481 (mockup aprovado) -- juros/desconto de CADA parcela: valor (sem sinal) e o sinal
    // de cada uma (+ juros / − desconto). O valor do topo + Igual/Proporcional só preenche
    // as parcelas (atalho); depois qualquer parcela pode ser ajustada à mão.
    val jurosP = remember { mutableStateMapOf<Int, String>() }
    val sinalP = remember { mutableStateMapOf<Int, Int>() }
    val fmt2 = remember { java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { minimumFractionDigits = 2; maximumFractionDigits = 2 } }
    androidx.compose.runtime.LaunchedEffect(jurosTxt, sinal, modo, n) {
        if (n > 1 && modo != "contrato") {
            distribuirAjusteApp(r2(sinal * kotlin.math.abs(numeroBr(jurosTxt))), n, modo).forEachIndexed { i, v ->
                jurosP[i] = if (v == 0.0) "" else fmt2.format(kotlin.math.abs(v))
                sinalP[i] = if (v < 0) -1 else 1
            }
        }
    }
    fun ajusteDa(i: Int) = r2((sinalP[i] ?: 1) * kotlin.math.abs(numeroBr(jurosP[i])))
    val jurosTotal = if (n > 1) r2((0 until n).sumOf { ajusteDa(it) }) else r2(sinal * kotlin.math.abs(numeroBr(jurosTxt)))
    androidx.compose.runtime.SideEffect { viewModel.fields["ajuste"] = if (jurosTotal == 0.0) "" else String.format(java.util.Locale.US, "%.2f", jurosTotal) }
    val bruto = totalItens ?: numeroBr(viewModel.fields["bruto"])
    val ajusteParcelas = if (semJuros) 0.0 else jurosTotal
    val fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val base = runCatching { java.time.LocalDate.parse(viewModel.fields["data"].orEmpty(), fmt) }.getOrNull() ?: java.time.LocalDate.now()
    val localPadrao = viewModel.fields["local"].orEmpty()
    // v419 (mockup aprovado) -- Fazenda: Mesma em todas / Por parcela / Várias fazendas (pela área).
    var fazModo by remember { mutableStateOf("mesma") }
    val porParcela = fazModo == "parcela"
    val farmsArea = viewModel.farms.value.filter { it.areaHa > 0 }
    val escolhidas = remember { androidx.compose.runtime.mutableStateListOf<String>() }
    var escolhidasIniciadas by remember { mutableStateOf(false) }
    if (fazModo == "varias" && !escolhidasIniciadas && farmsArea.isNotEmpty()) {
        escolhidas.clear(); escolhidas.addAll(farmsArea.map { it.name }); escolhidasIniciadas = true
    }
    val varias = !comItens && fazModo == "varias"
    val rateio = if (varias) escolhidas.mapNotNull { n -> farmsArea.firstOrNull { it.name == n } } else emptyList()
    androidx.compose.runtime.SideEffect {
        viewModel.rateioFazendas = if (varias && rateio.isNotEmpty()) org.json.JSONArray(rateio.map { it.name }).toString() else null
    }
    val vctos = remember { mutableStateMapOf<Int, String>() }
    val locaisP = remember { mutableStateMapOf<Int, String>() }
    // v420 (mockup aprovado) -- "Valores do contrato": valor e juros de cada parcela como no contrato do banco.
    val contrato = modo == "contrato" && n > 1
    val valoresTxt = remember { mutableStateMapOf<Int, String>() }
    val valorPadrao = r2(bruto / n)
    val valores = (0 until n).map { i -> if (contrato && valoresTxt[i] != null) numeroBr(valoresTxt[i]) else valorPadrao }
    val ajustes = if (n > 1) (0 until n).map { i -> if (semJuros) 0.0 else ajusteDa(i) } else distribuirAjusteApp(ajusteParcelas, n, modo)
    val difContrato = if (contrato) ParcelasCalc.diferencaContrato(bruto, valores) else 0.0
    val vencCalc = ParcelasCalc.vencimentosDoPeriodo(base, viewModel.fields["periodo"].orEmpty())
    val diasPeriodo = ParcelasCalc.diasDoPeriodo(viewModel.fields["periodo"].orEmpty())
    val nomeAvista = if (diasPeriodo > 0) "$diasPeriodo dias" else "À vista"
    val linhas = (0 until n).map { i ->
        val calc = vencCalc[i]
        Triple(vctos[i] ?: calc.format(fmt), if (porParcela && !comItens) (locaisP[i] ?: localPadrao) else "", ajustes[i])
    }
    val json = if (n < 2) null else org.json.JSONArray().apply {
        linhas.forEachIndexed { i, (v, l, a) ->
            put(org.json.JSONObject().apply {
                if (vctos[i] != null) runCatching { java.time.LocalDate.parse(v, fmt).toString() }.getOrNull()?.let { put("vcto", it) }
                if (l.isNotBlank()) put("local", l)
                put("ajuste", a)
                if (contrato) put("valor", valores[i])
            })
        }
    }.toString()
    androidx.compose.runtime.SideEffect { viewModel.planoParcelas = json }
    // Divisão por fazenda: itens (valor de cada fazenda) ou Várias fazendas (área).
    val fazPrevia: Map<String, Double> = if (comItens) fazendasItens else rateio.associate { it.name to it.areaHa }
    val totalFaz = fazPrevia.values.sum()
    val mostrarFaz = totalFaz > 0 && (if (comItens) fazendasItens.size > 1 || fazendasItens.keys.any { !ehFazendaApp(it) } else varias)
    fun pct(v: Double) = String.format(java.util.Locale("pt", "BR"), "%.2f%%", v / (if (totalFaz > 0) totalFaz else 1.0) * 100)
    val br = java.util.Locale("pt", "BR")
    fun brl(v: Double) = java.text.NumberFormat.getCurrencyInstance(br).format(v)
    val borda = MaterialTheme.colorScheme.outlineVariant
    val verde = MaterialTheme.colorScheme.primary
    @Composable
    fun opcao(rotulo: String, on: Boolean, onClick: () -> Unit) {
        Text(
            rotulo,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(horizontal = 2.dp, vertical = 4.dp)
                .drawBehindLinha(if (on) verde else androidx.compose.ui.graphics.Color.Transparent),
        )
    }
    @Composable
    fun rotulo(t: String, dica: String) {
        androidx.compose.foundation.layout.Column { Row(verticalAlignment = Alignment.CenterVertically) {
            Text(t, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold) // v482 -- títulos no mesmo tamanho (14)
        }
com.bragro.mobile.ui.theme.DicaTexto(dica) }
    }
    // Dentro do bloco "Itens e parcelas": sem caixa própria, uma linha fina separando.
    // v469 (mockup v498, itens 2/7) -- sem a borda fina; mais espaço entre o total e os títulos.
    androidx.compose.foundation.layout.Spacer(Modifier.height(14.dp))
    // v476 (mockup aprovado, igual à plataforma v510) -- títulos e opções centralizados.
    // v482 (mockup aprovado) -- 12 dp entre o título e os botões; 28 dp entre um grupo e outro.
    // v483 (mockup aprovado) -- tudo alinhado à esquerda; à vista recolhido num resumo (opção B).
    var abrirJuros by remember { mutableStateOf(jurosTxt.isNotBlank()) }
    // v488 (mockup A1 aprovado) -- Pagamento e Fazendas em dois blocos com anel fino, cada um com
    // uma escolha só: Sem ajuste | + Juros | − Desc. (e o valor) e Uma | Por item | Por parcela | Pela área.
    val anel = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)).padding(12.dp)
    Column(Modifier.fillMaxWidth().padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.Start) {
        Column(anel, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            androidx.compose.foundation.layout.Column { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Pagamento", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                val v0 = linhas.firstOrNull()
                Text(
                    if (n > 1) "Parcelado · ${n}x" else "$nomeAvista · ${brl(r2((valores.firstOrNull() ?: 0.0) + (v0?.third ?: 0.0)))}",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
com.bragro.mobile.ui.theme.DicaTexto((if (n > 1) "Parcelas ($n): o Período escolhido divide a operação em $n parcelas. " else "À vista = pagamento numa parcela só. Para parcelar, escolha o Período (ex.: Mensal 3x). ") +
                        "+ Juros soma e − Desconto abate: digite só o valor." +
                        (if (n > 1) " Igual, Pelo prazo ou Do contrato espalham esse valor pelas parcelas; depois dá para mudar o de qualquer parcela." else "")) }
            if (!contrato) {
                com.bragro.mobile.ui.domain.OpcoesPadrao(
                    listOf(com.bragro.mobile.ui.domain.OpcaoPadrao("s", "Sem ajuste"), com.bragro.mobile.ui.domain.OpcaoPadrao("j", "+ Juros"), com.bragro.mobile.ui.domain.OpcaoPadrao("d", "− Desc.")),
                    if (!abrirJuros) "s" else if (sinal == -1) "d" else "j", laranja = setOf("j"), umaLinha = true,
                ) { id -> if (id == "s") { abrirJuros = false; jurosTxt = "" } else { abrirJuros = true; sinal = if (id == "d") -1 else 1 } }
                if (abrirJuros) CampoReais(jurosTxt, { jurosTxt = it }, Modifier.fillMaxWidth(), rotuloAcess = "Valor do juros ou desconto", sinal = if (sinal == -1) -1 else 1)
            }
            if (viewModel.opBanco() && (n > 1 || abrirJuros)) {
                MarcaLinha("Lançar juros em separado", viewModel.jurosSeparado, { viewModel.jurosSeparado = it }, dica = "Cria um lançamento à parte na categoria \"Juros e encargos\" com o valor dos juros (mesma data, fazenda, banco e documento). As parcelas ficam só com o valor principal.") // v585
            }
            if (n > 1) {
                rotulo("Distribuir", "Igual: o mesmo valor em cada parcela (compra parcelada). Pelo prazo: a parcela mais distante paga mais (custeio, Finame, financiamentos). Do contrato: digite o valor e o juros de cada parcela como estão no contrato do banco.")
                com.bragro.mobile.ui.domain.OpcoesPadrao(listOf(com.bragro.mobile.ui.domain.OpcaoPadrao("igual", "Igual"), com.bragro.mobile.ui.domain.OpcaoPadrao("prazo", "Pelo prazo"), com.bragro.mobile.ui.domain.OpcaoPadrao("contrato", "Do contrato")), modo, umaLinha = true) { modo = it }
            }
        }
        val fazSel = if (porItem) "item" else if (comItens && fazModo == "varias") "mesma" else fazModo
        Column(anel, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rotulo("Fazendas", "Uma: usa o Local do lançamento. Por item: cada item escolhe a sua. Por parcela: cada parcela escolhe a sua. Pela área: o valor é dividido entre as fazendas escolhidas pela área (ha); entra no DRE como custo direto delas.")
            com.bragro.mobile.ui.domain.OpcoesPadrao(
                listOfNotNull(
                    com.bragro.mobile.ui.domain.OpcaoPadrao("mesma", "Uma"),
                    if (locais.isNotEmpty()) com.bragro.mobile.ui.domain.OpcaoPadrao("item", "Por item") else null,
                    if (!comItens && n > 1) com.bragro.mobile.ui.domain.OpcaoPadrao("parcela", "Por parcela") else null,
                    if (!comItens) com.bragro.mobile.ui.domain.OpcaoPadrao("varias", "Pela área") else null,
                ),
                fazSel,
                umaLinha = true,
            ) { id -> onPorItem(id == "item"); fazModo = if (id == "item") "mesma" else id }
            if (fazSel == "mesma") {
                val (corF, _) = com.bragro.mobile.ui.theme.corTomCampo(0)
                Row(
                    Modifier.fillMaxWidth().height(40.dp).then(com.bragro.mobile.ui.theme.campo3d(tomPedido = 0)).padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.theme.LocalRotuloCampo provides true) { Text("Fazenda", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = corF) }
                    Spacer(Modifier.weight(1f))
                    Text(com.bragro.mobile.ui.domain.exibirTexto(localPadrao, true), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            if (fazSel == "item") Text("Cada item escolhe a sua fazenda, no bloco do item.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (fazSel == "parcela") Text("Cada parcela escolhe a sua fazenda, na lista abaixo.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (varias) {
            Column(Modifier.fillMaxWidth().border(1.dp, androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                androidx.compose.foundation.layout.Column { Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Fazendas do rateio", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("pela área (ha)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
com.bragro.mobile.ui.theme.DicaTexto("Já vêm todas as fazendas ativas; tire as que não entram. O % é calculado sozinho pela área (ha) do cadastro.") }
                if (farmsArea.isEmpty()) Text("Nenhuma fazenda com área cadastrada no módulo Fazendas.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                // v484 (mockup aprovado) -- o rateio soma o juros (ou abate o desconto) de cada fazenda pela
                // mesma área; a última fecha o arredondamento (igual ao servidor).
                val areaR = rateio.sumOf { it.areaHa }.let { if (it > 0) it else 1.0 }
                var accV = 0.0
                var accA = 0.0
                val partesR = rateio.mapIndexed { ri, f ->
                    val ult = ri == rateio.size - 1
                    val k = f.areaHa / areaR
                    val pv = if (ult) r2(bruto - accV) else r2(bruto * k)
                    val pa = if (ult) r2(ajusteParcelas - accA) else r2(ajusteParcelas * k)
                    accV = r2(accV + pv); accA = r2(accA + pa)
                    pv to pa
                }
                val (corJ, _) = com.bragro.mobile.ui.theme.corTomCampo(if (ajusteParcelas > 0) 2 else 0)
                rateio.forEachIndexed { ri, f ->
                    val (pv, pa) = partesR[ri]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(com.bragro.mobile.ui.domain.exibirTexto(f.name, true), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            Row {
                                Text("${pct(f.areaHa)} · ${brl(pv)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (pa != 0.0) Text(" ${if (pa > 0) "+" else "−"}${fmt2.format(kotlin.math.abs(pa))}", style = MaterialTheme.typography.labelSmall, color = corJ)
                            }
                            Text(brl(r2(pv + pa)), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { escolhidas.remove(f.name) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Tirar do rateio", tint = com.bragro.mobile.ui.domain.corAtencao(), modifier = Modifier.size(16.dp))
                        }
                    }
                }
                val fora = farmsArea.filter { it.name !in escolhidas }
                if (fora.isNotEmpty()) {
                    var abrir by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { abrir = true }, modifier = Modifier.size(34.dp)) { IconeNegrito(Icons.Outlined.AddCircleOutline, contentDescription = "Adicionar fazenda ao rateio", tint = MaterialTheme.colorScheme.primary, size = 20.dp) }
                        com.bragro.mobile.ui.theme.MenuSuspenso(expanded = abrir, onDismissRequest = { abrir = false }) {
                            fora.forEach { f ->
                                com.bragro.mobile.ui.theme.DropdownMenuItem(text = { Text(com.bragro.mobile.ui.domain.exibirTexto(f.name, true)) }, onClick = { escolhidas.add(f.name); abrir = false })
                            }
                        }
                    }
                }
            }
        }
        if (n > 1 || varias) linhas.forEachIndexed { i, (v, l, a) -> // v483 -- à vista: a linha 1/1 já está no resumo
            // v585 (mockup aprovado, item 10) -- cada parcela é um bloco, com o nome e o ícone em cima de cada campo.
            com.bragro.mobile.ui.domain.BlocoInterno(modifier = Modifier.padding(top = 10.dp), espaco = 12.dp) {
                com.bragro.mobile.ui.domain.TituloBloco(if (n > 1) "Parcela ${i + 1} de $n" else nomeAvista, tamanho = 14f) {
                    Text(brl(r2(valores[i] + a)), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                if (n > 1) {
                    var escolher by remember { mutableStateOf(false) }
                    com.bragro.mobile.ui.theme.NomeAoLado("Vencimento") {
                        OutlinedTextField(
                            value = v, onValueChange = { novo -> vctos[i] = novo }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                IconButton(onClick = { escolher = true }) { Icon(Icons.Outlined.CalendarMonth, contentDescription = "Escolher data", tint = MaterialTheme.colorScheme.primary) }
                            },
                        )
                    }
                    if (escolher) CalendarioApp(v, onFechar = { escolher = false }, onEscolher = { vctos[i] = it }, nome = "Vencimento")
                } else LinhaValor("Vencimento", v)
                if (contrato) com.bragro.mobile.ui.theme.NomeAoLado("Valor") {
                    CampoReais(valoresTxt[i] ?: java.text.NumberFormat.getNumberInstance(br).apply { minimumFractionDigits = 2; maximumFractionDigits = 2 }.format(valorPadrao), { valoresTxt[i] = it }, Modifier.fillMaxWidth(), rotuloAcess = "Valor da parcela ${i + 1}")
                }
                // v481 (mockup aprovado) -- juros ou desconto DESTA parcela: + | − e o valor.
                if (n > 1 && !semJuros) com.bragro.mobile.ui.theme.NomeAoLado("Juros ou desconto") {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        SinalMini(sinalP[i] ?: 1) { sinalP[i] = it }
                        Spacer(Modifier.width(8.dp))
                        CampoReais(jurosP[i] ?: "", { jurosP[i] = it }, Modifier.weight(1f), rotuloAcess = "Juros ou desconto da parcela ${i + 1}", sinal = if ((sinalP[i] ?: 1) < 0) -1 else 1)
                    }
                }
                if (mostrarFaz && varias && i > 0) {
                    Text("↳ mesma divisão (${fazPrevia.values.joinToString(" · ") { pct(it) }})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else if (mostrarFaz) {
                    ParcelasCalc.previaPorFazenda(valores[i] + a, fazPrevia).forEach { (faz, liqFaz) ->
                        val direto = ehFazendaApp(faz)
                        Row(Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("↳ ${com.bragro.mobile.ui.domain.exibirTexto(faz, true)} ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(if (direto) "direto" else "indireto", style = MaterialTheme.typography.labelSmall, color = if (direto) verde else com.bragro.mobile.ui.domain.corAtencao())
                            Spacer(Modifier.weight(1f))
                            Text(brl(liqFaz), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (porParcela && !comItens) {
                    var aberto by remember { mutableStateOf(false) }
                    Box(Modifier.padding(top = 4.dp)) {
                        Text(
                            if (l.isBlank()) "Fazenda —" else com.bragro.mobile.ui.domain.exibirTexto(l, true),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (l.isNotBlank() && l != localPadrao) com.bragro.mobile.ui.domain.corAtencao() else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.clickable { aberto = true }.drawBehindLinha(borda).padding(end = 18.dp),
                        )
                        com.bragro.mobile.ui.theme.MenuSuspenso(expanded = aberto, onDismissRequest = { aberto = false }) {
                            // v422 -- por parcela só entram fazendas (sítio, rancho...): rateio direto.
                            locais.filter { ehFazendaApp(it) }.forEach { f ->
                                com.bragro.mobile.ui.theme.DropdownMenuItem(text = { Text(com.bragro.mobile.ui.domain.exibirTexto(f, true)) }, onClick = { locaisP[i] = f; aberto = false })
                            }
                        }
                    }
                }
            }
        }
        if (n > 1) Row(Modifier.fillMaxWidth()) {
            Text(if (contrato) "Total do contrato" else "Total", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(brl(r2((if (contrato) valores.sum() else bruto) + ajusteParcelas)), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        // v422 -- itens x Bruto: aponta a diferença (pode ser erro de digitação).
        val brutoDigitado = numeroBr(viewModel.fields["bruto"])
        if (comItens && totalItens != null && brutoDigitado > 0 && kotlin.math.abs(totalItens - brutoDigitado) >= 0.01) {
            Text(
                "Os itens somam ${brl(totalItens)} e o Bruto está ${brl(brutoDigitado)}: diferença de ${brl(r2(kotlin.math.abs(totalItens - brutoDigitado)))}. Confira a digitação.",
                style = MaterialTheme.typography.labelSmall, color = com.bragro.mobile.ui.domain.corAtencao(),
            )
        }
        if (contrato && difContrato != 0.0) {
            Text(
                "A soma das parcelas (${brl(r2(valores.sum()))}) " + (if (difContrato > 0) "passa o Bruto em ${brl(difContrato)}" else "fica ${brl(-difContrato)} abaixo do Bruto") + " (${brl(bruto)}).",
                style = MaterialTheme.typography.labelSmall, color = com.bragro.mobile.ui.domain.corAtencao(),
            )
        }
        if (mostrarFaz && fazendasItens.keys.any { !ehFazendaApp(it) }) {
            Text("Indireto: o valor é dividido entre todas as fazendas ativas pela área (ha).", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (semJuros && jurosTotal != 0.0) {
            Text("+ lançamento à parte em Juros e encargos: ${brl(jurosTotal)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** v483 (mockup aprovado, opção B) -- atalho do à vista recolhido ("± Juros ou desconto", "Várias fazendas"). */
@Composable
private fun AtalhoAvista(texto: String, tom: Int? = null, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val forma = RoundedCornerShape(8.dp)
    val cores = if (tom != null) com.bragro.mobile.ui.theme.corTomCampo(tom) else null
    Box(
        modifier.fillMaxWidth().height(38.dp).clip(forma).background(cores?.second ?: com.bragro.mobile.ui.theme.blocoCor(), forma).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(texto, style = MaterialTheme.typography.bodySmall, maxLines = 1, fontWeight = if (tom != null) FontWeight.Bold else FontWeight.SemiBold, color = cores?.first ?: MaterialTheme.colorScheme.onSurface)
    }
}

/** v481 (mockup aprovado) -- "+ | −" pequeno de cada parcela (laranja = juros, verde = desconto),
 * com a barrinha vertical entre os dois blocos. */
@Composable
private fun SinalMini(sinal: Int, onChange: (Int) -> Unit) {
    val forma = RoundedCornerShape(7.dp)
    Row(verticalAlignment = Alignment.CenterVertically) {
        listOf(1, -1).forEachIndexed { k, s ->
            if (k == 1) Box(Modifier.padding(horizontal = 5.dp).width(1.5.dp).height(20.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)))
            val ativo = sinal == s
            val (cor, fundo) = when {
                ativo && s > 0 -> com.bragro.mobile.ui.theme.corTomOpaco(2)
                ativo -> com.bragro.mobile.ui.theme.corEscolhido()
                else -> MaterialTheme.colorScheme.onSurface to com.bragro.mobile.ui.theme.blocoCor()
            }
            Box(
                Modifier.width(40.dp).height(34.dp).then(com.bragro.mobile.ui.theme.haloBloco(forma, if (!ativo) -1 else if (s > 0) 2 else 0)).clip(forma).background(fundo, forma).clickable { onChange(s) },
                contentAlignment = Alignment.Center,
            ) { Text(if (s > 0) "+" else "−", color = cor, fontWeight = FontWeight.Bold) }
        }
    }
}

/** v481 (mockup aprovado) -- editar uma parcela já lançada: o juros ou desconto dela volta
 * com o sinal e o valor salvos e pode ser trocado; parcela já paga fica travada. */
@Composable
private fun JurosParcelaEdicao(viewModel: DomainFormViewModel) {
    val campoBaixa = campoBaixaApp(viewModel.fields["operacao"].orEmpty())
    val pago = remember { !viewModel.fields[campoBaixa].isNullOrBlank() }
    val inicial = remember { numeroBr(viewModel.fields["ajuste"]) }
    val fmt2 = remember { java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { minimumFractionDigits = 2; maximumFractionDigits = 2 } }
    var sinal by remember { mutableStateOf(if (inicial < 0) -1 else 1) }
    var txt by remember { mutableStateOf(if (inicial == 0.0) "" else fmt2.format(kotlin.math.abs(inicial))) }
    fun gravar() {
        val v = r2(sinal * kotlin.math.abs(numeroBr(txt)))
        viewModel.fields["ajuste"] = if (v == 0.0) "" else String.format(java.util.Locale.US, "%.2f", v)
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        androidx.compose.foundation.layout.Column { Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Esta parcela", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            val salvo = if (inicial == 0.0) "sem juros" else "salvo: ${if (inicial > 0) "+" else "−"}${fmt2.format(kotlin.math.abs(inicial))}"
            Text(if (pago) "$salvo · pago" else salvo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
com.bragro.mobile.ui.theme.DicaTexto("+ Juros soma e − Desconto abate no valor desta parcela. Parcela já paga fica travada para não mudar o que já saiu do caixa.") }
        if (pago) {
            val (cor, _) = if (inicial == 0.0) MaterialTheme.colorScheme.onSurfaceVariant to com.bragro.mobile.ui.theme.fundoCampo(false) else com.bragro.mobile.ui.theme.corTomCampo(if (inicial > 0) 2 else 0)
            Row(Modifier.fillMaxWidth().heightIn(min = 38.dp).then(com.bragro.mobile.ui.theme.campo3d(tomPedido = if (inicial == 0.0) -1 else if (inicial > 0) 2 else 0)).padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (inicial < 0) "− R$" else if (inicial > 0) "+ R$" else "R$", color = cor, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(fmt2.format(kotlin.math.abs(inicial)), color = cor)
            }
        } else {
            com.bragro.mobile.ui.domain.OpcoesPadrao(listOf(com.bragro.mobile.ui.domain.OpcaoPadrao("j", "+ Juros"), com.bragro.mobile.ui.domain.OpcaoPadrao("d", "− Desconto")), if (sinal == -1) "d" else "j", laranja = setOf("j")) { sinal = if (it == "d") -1 else 1; gravar() }
            CampoReais(txt, { txt = it; gravar() }, Modifier.fillMaxWidth(), rotuloAcess = "Juros ou desconto desta parcela", sinal = if (sinal == -1) -1 else 1)
        }
    }
}

/** v420 -- campo onde aparece o "Valor pago": Recebimento nas receitas, Pagamento nas despesas. */
private fun campoBaixaApp(operacao: String): String =
    if (Regex("^(VENDA|RECEBIMENTO|RESGATE|ESTORNO|DEVOLU[ÇC][ÃA]O)").containsMatchIn(operacao.uppercase())) "dataReceb" else "dataPgto"

/** v420 (mockup aprovado) -- "Valor pago" na baixa: a diferença para o valor da parcela vai
 * sozinha para o Juros / desconto (fields["ajuste"]); mostra os dias de atraso ou de antecipação. */
@Composable
private fun BaixaValorPagoApp(viewModel: DomainFormViewModel, campoData: String, vctoIso: String, valorParcela: Double) {
    var txt by remember { mutableStateOf("") }
    val br = java.util.Locale("pt", "BR")
    fun brl(v: Double) = java.text.NumberFormat.getCurrencyInstance(br).format(v)
    val vcto = runCatching { java.time.LocalDate.parse(vctoIso) }.getOrNull()
    val pago = runCatching { java.time.LocalDate.parse(brDateToIso(viewModel.fields[campoData].orEmpty())) }.getOrNull()
    val dias = if (vcto != null && pago != null) ParcelasCalc.diasDoPagamento(vcto, pago) else null
    val ajuste = if (txt.isNotBlank()) ParcelasCalc.ajusteDaBaixa(valorParcela, numeroBr(txt)) else null
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        androidx.compose.foundation.layout.Column { Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.theme.LocalRotuloCampo provides true) { Text("Valor pago", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold) }
        }
com.bragro.mobile.ui.theme.DicaTexto("Digite o valor realmente pago. Se passou do vencimento e pagou a mais, a diferença é o excedente (juros/multa); se pagou antes e a menos, é desconto. Vai sozinha para o Juros / desconto desta parcela.") }
        // v486 (mockup aprovado, item 15) -- campo inteiro, igual aos outros (antes era curto ao lado do rótulo).
        CampoReais(txt, { novo ->
            txt = novo
            if (txt.isNotBlank()) viewModel.fields["ajuste"] = String.format(java.util.Locale.US, "%.2f", ParcelasCalc.ajusteDaBaixa(valorParcela, numeroBr(txt)))
        }, Modifier.fillMaxWidth(), rotuloAcess = "Valor pago")
        Text("Valor da parcela: ${brl(valorParcela)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val partes = buildList {
            when {
                dias == null -> {}
                dias > 0 -> add("Atraso: $dias ${if (dias == 1) "dia" else "dias"}")
                dias < 0 -> add("Antecipado: ${-dias} ${if (dias == -1) "dia" else "dias"}")
                else -> add("Pago no dia")
            }
            if (ajuste != null && ajuste != 0.0) add((if (ajuste > 0) "Excedente (juros/multa): + " else "Desconto: − ") + brl(kotlin.math.abs(ajuste)))
        }
        if (partes.isNotEmpty()) Text(partes.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = if (ajuste != null && ajuste != 0.0) com.bragro.mobile.ui.domain.corAtencao() else MaterialTheme.colorScheme.onSurface)
    }
}

private fun Modifier.drawBehindLinha(cor: androidx.compose.ui.graphics.Color): Modifier = this.then(
    Modifier.drawBehind {
        val y = size.height
        drawLine(cor, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1.5.dp.toPx())
    },
)


/** v488 -- número de campo do item (aceita "1.234,5" e "1234.5"). */
internal fun numItemBr(v: String?): Double {
    val t = v?.trim().orEmpty()
    if (t.isEmpty()) return 0.0
    return (if (t.contains(',')) t.replace(".", "").replace(",", ".") else t).toDoubleOrNull() ?: 0.0
}

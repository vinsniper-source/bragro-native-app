package com.bragro.mobile.ui.domain

import androidx.compose.foundation.background

import androidx.compose.ui.draw.clip

import androidx.compose.foundation.layout.heightIn

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material3.HorizontalDivider
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.local.LookupEntity
import com.bragro.mobile.data.model.ColumnConfig
import com.bragro.mobile.data.repo.ConfigRepository
import com.bragro.mobile.data.repo.RecordRepository
import com.bragro.mobile.data.repo.SaveResult
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** v450 (mockup aprovado, item 1B) -- Lançamento rápido: só os campos
 * essenciais; o resto (data, fazenda, safra, operador...) vem do último
 * lançamento do mesmo tipo. Obrigatórios que ficarem vazios aparecem
 * também. O registro pode ser completado depois no módulo. */
data class TarefaRapida(
    val id: String,
    val rotulo: String,
    val icone: ImageVector,
    val dominio: String,
    val dataKey: String,
    val campos: List<String>,
    val fixos: Map<String, String> = emptyMap(),
    val padroes: Map<String, String> = emptyMap(),
    val herdar: List<String> = emptyList(),
    val opcoes: Map<String, List<String>> = emptyMap(),
    val eUltimo: (Map<String, String?>) -> Boolean = { true },
)

private val SAFRA_APLICACAO = setOf(
    "PULVERIZAÇÃO", "DESSECAÇÃO", "DESSECAÇÃO PRÉ", "DESSECAÇÃO PÓS", "APLICAÇÃO FOLIAR", "CONTROLE DE PRAGAS",
    "TRATAMENTO", "TRAT. SEMENTES", "REBOLEIRA", "TRATOS CULTURAIS",
)

private fun op(r: Map<String, String?>) = r["operacao"]?.trim()?.uppercase().orEmpty()

val TAREFAS_RAPIDAS = listOf(
    TarefaRapida(
        "abastecimento", "Abastecimento", Icons.Outlined.LocalGasStation, "frota", "entrada",
        campos = listOf("frota", "qtd", "horimetro"),
        fixos = mapOf("operacao" to "ABASTECIMENTO", "unidade" to "LT"),
        padroes = mapOf("item" to "DIESEL S10"),
        herdar = listOf("item", "local", "colaborador", "safra", "cultura"),
        eUltimo = { op(it) == "ABASTECIMENTO" },
    ),
    TarefaRapida(
        "horas", "Horas de máquina", Icons.Outlined.Agriculture, "frota", "entrada",
        campos = listOf("frota", "horimetro", "colaborador"),
        herdar = listOf("local", "talhao", "safra", "cultura"),
        eUltimo = { op(it).isEmpty() && !it["horimetro"].isNullOrBlank() },
    ),
    TarefaRapida(
        "aplicacao", "Aplicação no talhão", Icons.Outlined.Grass, "safra", "dataInicio",
        campos = listOf("talhao", "item", "qtd", "vazaoDose"),
        padroes = mapOf("operacao" to "PULVERIZAÇÃO"),
        herdar = listOf("safra", "cultura", "local", "operacao", "categoria", "unidade", "responsavel", "funcao", "frota"),
        eUltimo = { op(it) in SAFRA_APLICACAO },
    ),
    TarefaRapida(
        "romaneio", "Romaneio (balança)", Icons.Outlined.Scale, "romaneios", "data",
        campos = listOf("noRomaneio", "pesoBrutoKg", "taraKg"),
        herdar = listOf("local", "safra", "cultura", "noContrato", "compradorDestino", "armazemDestino", "transportador", "motorista", "placa", "frotaVeiculo", "responsavel"),
    ),
    TarefaRapida(
        "pesagem", "Pesagem / ordenha", Icons.Outlined.Pets, "pecuaria", "data",
        campos = listOf("operacao", "identificacao", "pesoKg", "producaoLeiteLitros"),
        padroes = mapOf("operacao" to "PESAGEM"),
        herdar = listOf("operacao", "especie", "local", "lote", "piquete", "categoria", "responsavel", "turnoOrdenha"),
        opcoes = mapOf("operacao" to listOf("PESAGEM", "ORDENHA")),
        eUltimo = { op(it) == "PESAGEM" || op(it) == "ORDENHA" },
    ),
)

class LancamentoRapidoViewModel(app: Application) : AndroidViewModel(app) {
    private val config = ConfigRepository(app)
    private val records = RecordRepository(app)

    var colunas = mutableStateOf<List<ColumnConfig>>(emptyList())
        private set
    val valores = mutableStateMapOf<String, String>()
    val lookups = mutableStateMapOf<String, List<LookupEntity>>()
    var herdado = mutableStateOf<Map<String, String>>(emptyMap())
        private set
    var temUltimo = mutableStateOf(false)
        private set
    var salvando = mutableStateOf(false)
        private set
    var carregado = mutableStateOf(false)
        private set

    fun carregar(t: TarefaRapida) {
        viewModelScope.launch {
            val cfg = config.domainConfig(t.dominio)
            colunas.value = cfg?.columns ?: emptyList()
            val ultimo = records.observeRecords(t.dominio).first().firstOrNull(t.eUltimo)
            temUltimo.value = ultimo != null
            val h = LinkedHashMap<String, String>()
            h.putAll(t.padroes)
            if (ultimo != null) t.herdar.forEach { k -> ultimo[k]?.takeIf { it.isNotBlank() }?.let { h[k] = it } }
            herdado.value = h
            valores.clear()
            t.campos.forEach { k -> h[k]?.let { valores[k] = it } }
            colunas.value.filter { it.type == "select" }.forEach { carregarLookup(it) }
            carregado.value = true
        }
    }

    fun categoria(c: ColumnConfig): String? =
        c.dependsOn?.let { d -> (valores[d] ?: herdado.value[d])?.let { v -> c.lookupCategoryByValue?.get(v) } } ?: c.lookupCategory

    fun carregarLookup(c: ColumnConfig) {
        val cat = categoria(c) ?: return
        if (lookups.containsKey(cat)) return
        viewModelScope.launch { lookups[cat] = config.lookupsByCategory(cat) }
    }

    /** Campos que aparecem: os essenciais + obrigatórios sem valor herdado. */
    fun visiveis(t: TarefaRapida): List<ColumnConfig> {
        val porKey = colunas.value.associateBy { it.key }
        val atual = { k: String -> valores[k] ?: herdado.value[k] ?: t.fixos[k] }
        val base = t.campos.mapNotNull { porKey[it] }
        val faltando = colunas.value.filter {
            it.required && !it.computed && it.key != t.dataKey && it.key !in t.campos && atual(it.key).isNullOrBlank()
        }
        return (base + faltando).filter { c ->
            val f = c.visibleWhenField ?: return@filter true
            val v = atual(f) ?: return@filter false
            c.visibleWhenValues?.contains(v) ?: true
        }
    }

    fun podeSalvar(t: TarefaRapida): Boolean =
        visiveis(t).filter { it.required || it.key in t.campos.take(1) }.all { !valores[it.key].isNullOrBlank() }

    fun salvar(t: TarefaRapida, onDone: (SaveResult) -> Unit) {
        salvando.value = true
        val hoje = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val visiveisKeys = visiveis(t).map { it.key }.toSet()
        val campos = LinkedHashMap<String, String>()
        campos[t.dataKey] = hoje
        campos.putAll(herdado.value)
        campos.putAll(t.fixos)
        valores.forEach { (k, v) -> if (v.isNotBlank() && (k in visiveisKeys || k !in t.campos)) campos[k] = v }
        // Campo condicional escondido (ex.: peso numa ordenha) não vai.
        t.campos.filter { it !in visiveisKeys }.forEach { campos.remove(it) }
        viewModelScope.launch {
            val r = records.createRecord(t.dominio, campos)
            salvando.value = false
            onDone(r)
        }
    }
}

/** Escolha da tarefa (⚡ Rápido, no Início). */
@Composable
fun LancamentoRapidoDialog(modulosPermitidos: Set<String>, onDismiss: () -> Unit, onSaved: (String) -> Unit) {
    val tarefas = remember(modulosPermitidos) { TAREFAS_RAPIDAS.filter { it.dominio in modulosPermitidos } }
    var escolhida by remember { mutableStateOf<TarefaRapida?>(null) }
    val t = escolhida
    if (t != null) {
        TarefaRapidaDialog(t, onDismiss = { escolhida = null }, onSaved = { onSaved(t.dominio); onDismiss() })
        return
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { TituloJanela("Rápido", onFechar = onDismiss, dica = "Só o essencial. O resto vem do último lançamento e pode ser completado depois.") },
        text = {
            // v492 (plataforma v539, pendência 5) -- "Lançar — escolha": cada opção num bloco em relevo,
            // um por linha na largura toda, sem traços; a janela fica do tamanho das opções.
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 4.dp)) {
                tarefas.forEach { tr ->
                    val forma = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .then(com.bragro.mobile.ui.theme.haloBloco(forma))
                            .clip(forma)
                            .background(com.bragro.mobile.ui.theme.blocoCor(), forma)
                            .clickable { escolhida = tr }.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(tr.icone, contentDescription = null)
                        Text(tr.rotulo, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text("${if (tr.id == "pesagem") 3 else tr.campos.size} campos", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (tarefas.isEmpty()) Text("Sem módulos liberados para lançamento rápido.")
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun TarefaRapidaDialog(t: TarefaRapida, onDismiss: () -> Unit, onSaved: () -> Unit, vm: LancamentoRapidoViewModel = viewModel(key = "rapido-${t.id}")) {
    LaunchedEffect(t.id) { vm.carregar(t) }
    val salvando by vm.salvando
    val carregado by vm.carregado
    var erro by remember { mutableStateOf<String?>(null) }
    val herdado by vm.herdado
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(0.88f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        title = {
            TituloJanela(t.rotulo, onFechar = onDismiss, dica = "Data de hoje. Fazenda, safra e operador vêm do último lançamento.") {
                SalvarIcone(
                    onClick = {
                        vm.salvar(t) { r ->
                            if (r is SaveResult.Failure) erro = r.message else onSaved()
                        }
                    },
                    enabled = carregado && vm.podeSalvar(t),
                    loading = salvando,
                    descricao = "Lançar",
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) {
                if (erro != null) Text(erro!!, color = corAtencao(), style = MaterialTheme.typography.bodySmall)
                vm.visiveis(t).forEach { c -> CampoRapido(t, c, vm) }
                val resumo = herdado.filterKeys { it !in t.campos }.values.filter { it.isNotBlank() }.take(4)
                if (resumo.isNotEmpty()) {
                    Text("Vem do último: " + resumo.joinToString(" · "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun CampoRapido(t: TarefaRapida, c: ColumnConfig, vm: LancamentoRapidoViewModel) {
    val obrig = if (c.required || c.key == t.campos.first()) " *" else ""
    val valor = vm.valores[c.key] ?: ""
    val estaticas = t.opcoes[c.key] ?: c.staticOptions
    if (c.type == "select" || estaticas != null) {
        val lista: List<Pair<String, String>> = if (estaticas != null) {
            estaticas.map { it to it }
        } else {
            val cat = vm.categoria(c)
            LaunchedEffect(cat) { vm.carregarLookup(c) }
            (cat?.let { vm.lookups[it] } ?: emptyList()).map { it.value to it.label }
        }
        SearchableDropdownField(
            value = lista.firstOrNull { it.first == valor }?.second ?: valor,
            label = c.label + obrig,
            options = lista.map { it.second to it.second },
            onSelect = { picked -> vm.valores[c.key] = lista.firstOrNull { it.second == picked }?.first ?: picked },
            modifier = Modifier.fillMaxWidth(),
            emptyOptionLabel = null,
        )
    } else {
        OutlinedTextField(
            value = valor,
            onValueChange = { vm.valores[c.key] = it },
            label = { Text(c.label + obrig) },
            keyboardOptions = KeyboardOptions(keyboardType = if (c.type == "number") KeyboardType.Decimal else KeyboardType.Text),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = appFieldColors(),
        )
    }
}

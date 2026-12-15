package com.bragro.mobile.ui.domain

import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Work
import android.util.Base64
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bragro.mobile.data.repo.ExtrasRepository
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/* v452 (mockup v453 aprovado, itens 4 e 5) -- no app o que entrou na v451 só
 * na plataforma: custo por talhão (Safra), rastreabilidade do lote (ficha do
 * Romaneio), pacote do contador (DRE), alertas no celular (Configurações) e
 * o 👁 dos dados sensíveis (ficha do RH). Mesmos cálculos do servidor. */

private fun JsonObject.s(k: String) = this[k]?.jsonPrimitive?.contentOrNull
private fun JsonObject.d(k: String) = this[k]?.jsonPrimitive?.doubleOrNull ?: 0.0
private fun moeda(v: Double) = java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 0 }.format(v)
private fun reais(v: Double) = java.text.NumberFormat.getCurrencyInstance(java.util.Locale("pt", "BR")).format(v)

@Composable
fun CustoTalhaoDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    var dados by remember { mutableStateOf<JsonObject?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }
    var safra by remember { mutableStateOf<String?>(null) }
    var cultura by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(safra, cultura) {
        repo.run("custo_talhao", safra = safra, cultura = cultura)
            .onSuccess { dados = it?.jsonObject; erro = null }
            .onFailure { erro = it.message }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(0.94f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        title = { TituloJanela("Custo por talhão", onFechar = onDismiss, dica = "Insumos (Safra), máquina (Frota) e mão de obra. Laranja = acima da média.") },
        text = {
            Column(modifier = Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (erro != null) Text(erro!!, color = corAtencao(), style = MaterialTheme.typography.bodySmall)
                val d = dados
                if (d == null && erro == null) Text("Calculando…", style = MaterialTheme.typography.bodySmall)
                if (d != null) {
                    val safras = d["safras"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty()
                    val culturas = d["culturas"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty()
                    if (safras.isNotEmpty()) {
                        SearchableDropdownFieldCompat("Safra", d.s("safra") ?: "", safras) { safra = it; cultura = null }
                    }
                    if (culturas.size > 1) {
                        SearchableDropdownFieldCompat("Cultura", d.s("cultura") ?: "Todas", listOf("Todas") + culturas) { cultura = if (it == "Todas") null else it }
                    }
                    val linhas = d["linhas"]?.jsonArray.orEmpty()
                    if (linhas.isEmpty()) Text("Nenhum lançamento com talhão nesta safra.", style = MaterialTheme.typography.bodySmall)
                    linhas.forEach { el ->
                        val l = el.jsonObject
                        val acima = l["acimaDaMedia"]?.jsonPrimitive?.booleanOrNull == true
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text("${l.s("talhao")} · ${moeda(l.d("ha"))} ha", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("Insumos ${moeda(l.d("insumos"))} · Máquina ${moeda(l.d("maquina"))} · M.O. ${moeda(l.d("maoDeObra"))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(if (l.d("ha") > 0) "${moeda(l.d("porHa"))} R$/ha" else "—", fontWeight = FontWeight.Bold, color = if (acima) corAtencao() else MaterialTheme.colorScheme.onSurface)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    if (linhas.isNotEmpty()) {
                        Text("Média ${moeda(d.d("mediaPorHa"))} R$/ha · Total ${reais(d.d("custoTotal"))}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        d["custoPorSaca"]?.jsonPrimitive?.doubleOrNull?.let { Text("Custo por saca ${reais(it)}", style = MaterialTheme.typography.bodySmall) }
                        d["equilibrioScHa"]?.jsonPrimitive?.doubleOrNull?.let { Text("Ponto de equilíbrio ${"%.1f".format(it)} sc/ha", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun SearchableDropdownFieldCompat(rotulo: String, valor: String, opcoes: List<String>, onSelect: (String) -> Unit) {
    com.bragro.mobile.ui.theme.SearchableDropdownField(
        value = valor,
        label = rotulo,
        options = opcoes.map { it to it },
        onSelect = onSelect,
        modifier = Modifier.fillMaxWidth(),
        emptyOptionLabel = null,
    )
}

/** Abre um PDF que veio em base64 (compartilhar / abrir com o leitor). */
private fun abrirPdf(context: android.content.Context, resultado: JsonObject?) {
    val b64 = resultado?.s("base64") ?: return
    val nome = resultado.s("nome") ?: "bragro.pdf"
    com.bragro.mobile.ui.util.shareBinaryFile(context, Base64.decode(b64, Base64.DEFAULT), nome.replace(Regex("[^\\w.-]"), "-"), "application/pdf")
}

/** Rastreabilidade do lote na ficha do Romaneio. */
@Composable
fun RastreioLoteBloco(romaneioId: String) {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    val scope = rememberCoroutineScope()
    var r by remember(romaneioId) { mutableStateOf<JsonObject?>(null) }
    var carregou by remember(romaneioId) { mutableStateOf(false) }
    var gerando by remember { mutableStateOf(false) }
    LaunchedEffect(romaneioId) {
        r = repo.run("rastreio", id = romaneioId).getOrNull()?.let { runCatching { it.jsonObject }.getOrNull() }
        carregou = true
    }
    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text("Rastreabilidade do lote", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val x = r
        if (!carregou) Text("Rastreando…", style = MaterialTheme.typography.bodySmall)
        else if (x == null) Text("Sem conexão para rastrear agora.", style = MaterialTheme.typography.bodySmall)
        else {
            val colheitas = x["colheitas"]?.jsonArray.orEmpty().map { it.jsonObject }
            val talhoes = colheitas.mapNotNull { it.s("talhao") }.distinct()
            val aplic = x["aplicacoes"]?.jsonArray.orEmpty().map { it.jsonObject }
            val itens = aplic.mapNotNull { it.s("item") }.distinct()
            val carencias = x["carencias"]?.jsonArray.orEmpty()
            val ok = x["carenciaOk"]?.jsonPrimitive?.booleanOrNull != false
            val destino = x["destino"]?.jsonObject
            Text("⬅ " + (if (talhoes.isNotEmpty()) "Talhão ${talhoes.joinToString(", ")}" else "Talhão não informado na colheita") + (colheitas.lastOrNull()?.s("data")?.let { " · colheita $it" } ?: ""), style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⬅ Aplicações: ${aplic.size}" + if (itens.isNotEmpty()) " (${itens.take(4).joinToString(", ")})" else "", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                if (carencias.isNotEmpty()) Text(if (ok) "carência ✓" else "carência não cumprida", style = MaterialTheme.typography.labelSmall, color = if (ok) MaterialTheme.colorScheme.primary else corAtencao())
            }
            x["sementes"]?.jsonArray?.firstOrNull()?.jsonObject?.let { s ->
                Text("⬅ Semente: " + listOfNotNull(s.s("item"), s.s("variedade")?.let { "cultivar $it" }).joinToString(" · "), style = MaterialTheme.typography.bodySmall)
            }
            Text("➡ Comprador: ${destino?.s("comprador") ?: "—"}" + (destino?.s("contrato")?.let { " · contrato $it" } ?: ""), style = MaterialTheme.typography.bodySmall)
            OutlinedButton(border = null, 
                enabled = !gerando,
                onClick = {
                    gerando = true
                    scope.launch {
                        repo.run("rastreio_pdf", id = romaneioId).onSuccess { abrirPdf(context, it?.jsonObject) }
                        gerando = false
                    }
                },
            ) { Text(if (gerando) "Gerando…" else "⤓ PDF do lote") }
        }
    }
}

/** Pacote do contador e do banco (PDF) -- DRE. */
@Composable
fun PacoteContadorBotao(safra: String?) {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    val scope = rememberCoroutineScope()
    var gerando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }
    Column {
        OutlinedButton(border = null, 
            enabled = !gerando,
            onClick = {
                gerando = true
                erro = null
                scope.launch {
                    repo.run("pacote_pdf", safra = safra).onSuccess { abrirPdf(context, it?.jsonObject) }.onFailure { erro = it.message }
                    gerando = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (gerando) "Gerando pacote…" else "⤓ Pacote do contador (PDF)") }
        if (erro != null) Text(erro!!, style = MaterialTheme.typography.labelSmall, color = corAtencao())
    }
}

/** v458 (mockup v460 aprovado) -- na DRE o PDF virou o ícone "Contador": gera o pacote completo. */
@Composable
fun PacoteContadorIcone(safra: String?) {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    val scope = rememberCoroutineScope()
    var gerando by remember { mutableStateOf(false) }
    LabeledIconButton(
        icon = androidx.compose.material.icons.Icons.Outlined.Work,
        label = "Contador",
        loading = gerando,
        onClick = {
            gerando = true
            scope.launch {
                repo.run("pacote_pdf", safra = safra)
                    .onSuccess { abrirPdf(context, it?.jsonObject) }
                    .onFailure { android.widget.Toast.makeText(context, it.message ?: "Não foi possível gerar o pacote.", android.widget.Toast.LENGTH_LONG).show() }
                gerando = false
            }
        },
    )
}

/** Alertas no celular (Configurações) -- cada usuário liga/desliga cada tipo. */
@Composable
fun AlertasCelularBloco() {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    val scope = rememberCoroutineScope()
    var prefs by remember { mutableStateOf<List<Triple<String, String, Boolean>>?>(null) }
    LaunchedEffect(Unit) {
        prefs = repo.run("alertas_get").getOrNull()?.let { el ->
            runCatching { el.jsonArray.map { val o = it.jsonObject; Triple(o.s("id") ?: "", o.s("rotulo") ?: "", o["ligado"]?.jsonPrimitive?.booleanOrNull != false) } }.getOrNull()
        }
    }
    val lista = prefs ?: return
    if (lista.isEmpty()) return
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp)) {
        Text("Alertas no celular", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text("Só chegam os dos módulos e fazendas que você acessa.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        lista.forEach { (id, rotulo, ligado) ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Text(rotulo, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                // v486 (mockup aprovado, item 13) -- a chave vira ícone simples: sino verde = ligado,
                // sino cortado cinza = desligado. Toque alterna.
                androidx.compose.material3.IconButton(onClick = {
                    val v = !ligado
                    prefs = lista.map { if (it.first == id) Triple(id, rotulo, v) else it }
                    scope.launch { repo.run("alertas_set", id = id, ligado = v) }
                }) {
                    androidx.compose.material3.Icon(
                        if (ligado) androidx.compose.material.icons.Icons.Outlined.Notifications else androidx.compose.material.icons.Icons.Outlined.NotificationsOff,
                        contentDescription = if (ligado) "$rotulo: ligado" else "$rotulo: desligado",
                        tint = if (ligado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

/** 👁 -- mostra o valor sem máscara (só quem tem permissão; fica no histórico). */
@Composable
fun RevelarSensivel(domainId: String, recordId: String, campo: String, valorMascarado: String, estilo: androidx.compose.ui.text.TextStyle) {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    val scope = rememberCoroutineScope()
    var valor by remember(recordId, campo) { mutableStateOf<String?>(null) }
    var msg by remember { mutableStateOf<String?>(null) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(valor ?: valorMascarado, style = estilo)
        if (valor == null && valorMascarado.contains("•")) {
            Text(
                " 👁",
                style = estilo,
                modifier = Modifier.clickable {
                    scope.launch {
                        repo.run("revelar", domainId = domainId, id = recordId, campo = campo)
                            .onSuccess { v -> valor = v?.jsonObject?.s("valor") ?: valorMascarado }
                            .onFailure { msg = "Sem permissão" }
                    }
                },
            )
        }
        if (msg != null) Text(" $msg", style = MaterialTheme.typography.labelSmall, color = corAtencao())
    }
}

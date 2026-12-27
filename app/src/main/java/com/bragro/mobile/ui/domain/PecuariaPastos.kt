package com.bragro.mobile.ui.domain

import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.outlined.AddCircleOutline
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Fence
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bragro.mobile.data.repo.ExtrasRepository
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/* v473 (mockup aprovado, igual à plataforma v495/v496) -- Pecuária: bloco
 * "Pastos e currais" (cabeças por piquete, custos, manejos a vencer, peso
 * médio e prenhez) e o cadastro de piquetes e currais, que abre sozinho na
 * primeira entrada sem nenhum cadastrado (dá para pular). */

private fun JsonObject.txt(k: String) = this[k]?.jsonPrimitive?.contentOrNull
private fun JsonObject.num(k: String) = this[k]?.jsonPrimitive?.doubleOrNull
private fun br(v: Double, casas: Int = 0) = java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = casas; minimumFractionDigits = 0 }.format(v)
private fun reais(v: Double) = java.text.NumberFormat.getCurrencyInstance(java.util.Locale("pt", "BR")).format(v)

@Composable
fun PastosCurraisBloco() {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    var dados by remember { mutableStateOf<JsonObject?>(null) }
    var cadastroAberto by remember { mutableStateOf(false) }
    var recarga by remember { mutableStateOf(0) }
    LaunchedEffect(recarga) {
        repo.run("pastos").onSuccess { r ->
            val d = r?.jsonObject
            dados = d
            // v582 -- o cadastro não abre mais sozinho: fica no ícone da cerca e no login.
        }
    }
    val d = dados
    com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pastos e currais", fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = { cadastroAberto = true }, modifier = Modifier.size(30.dp)) {
                    IconeNegrito(Icons.Outlined.Fence /* v487 (item 2) -- cerca no lugar do lápis */, contentDescription = "Cadastro de piquetes e currais", tint = MaterialTheme.colorScheme.primary, size = 20.dp)
                }
            }
            if (d == null) {
                Text("Carregando…", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                val pastos = d["pastos"]?.jsonArray.orEmpty()
                if (pastos.isEmpty()) Text("Nenhum piquete ou curral cadastrado.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                pastos.take(8).forEach { el ->
                    val p = el.jsonObject
                    BlocoInterno(espaco = 2.dp) {
                        LinhaValor(p.txt("nome") ?: "—", "${br(p.num("cabecas") ?: 0.0)} cab.", tamanho = 13.5f)
                        p.txt("detalhe")?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                    }
                }
                val custos = d["custos"]?.jsonArray.orEmpty().map { it.jsonObject }
                val totalCusto = custos.sumOf { it.num("valor") ?: 0.0 }
                if (totalCusto > 0) {
                    Text("Custos · ${reais(totalCusto)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))) {
                        custos.forEachIndexed { i, c ->
                            val v = (c.num("valor") ?: 0.0)
                            if (v > 0) Box(Modifier.weight((v / totalCusto).toFloat()).fillMaxHeight().background(MaterialTheme.colorScheme.primary.copy(alpha = 1f - i * 0.22f)))
                        }
                    }
                    Text(custos.filter { (it.num("valor") ?: 0.0) > 0 }.joinToString(" · ") { "${it.txt("rotulo")} ${reais(it.num("valor") ?: 0.0)}" }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val manejos = d["manejos"]?.jsonArray.orEmpty()
                LinhaValor("Manejos nos próximos 30 dias", "${manejos.size}")
                manejos.take(3).forEach { m -> Text(m.jsonObject.txt("texto") ?: "", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                GradeValores(listOf("Peso médio" to (d.num("pesoMedio")?.let { "${br(it)} kg" } ?: "—"), "Prenhez" to "${br(d.num("prenhes") ?: 0.0)} cab."), colunas = 2, emBlocos = true, espaco = 10.dp)
            }
        }
    }
    if (cadastroAberto) PiquetesDialog(onFechar = { mudou ->
        cadastroAberto = false
        if (mudou) recarga++
    })
}

private class PiqueteEdit(nome: String = "", tipo: String = "PIQUETE", areaHa: String = "", capacidade: String = "", forrageira: String = "", val original: String? = null, fazenda: String = "", local: String = "") {
    // v491 (plataforma) -- fazenda e localização guardadas (antes o app apagava ao salvar).
    var fazenda by mutableStateOf(fazenda)
    var lat by mutableStateOf(local.split(",").getOrNull(0)?.trim().orEmpty())
    var lng by mutableStateOf(local.split(",").getOrNull(1)?.trim().orEmpty())
    var nome by mutableStateOf(nome)
    var tipo by mutableStateOf(tipo)
    var areaHa by mutableStateOf(areaHa)
    var capacidade by mutableStateOf(capacidade)
    var forrageira by mutableStateOf(forrageira)
}

@Composable
fun PiquetesDialog(onFechar: (mudou: Boolean) -> Unit) {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    val scope = rememberCoroutineScope()
    val itens = remember { mutableStateListOf<PiqueteEdit>() }
    var carregado by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }
    var mudou by remember { mutableStateOf(false) }
    var fazendas by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(Unit) {
        repo.run("piquetes_listar").onSuccess { r ->
            fazendas = r?.jsonObject?.get("fazendas")?.jsonArray.orEmpty().mapNotNull { it.jsonPrimitive.contentOrNull }
            r?.jsonObject?.get("itens")?.jsonArray.orEmpty().forEach { el ->
                val o = el.jsonObject
                val dd = o["dados"]?.jsonObject
                fun n(k: String) = dd?.get(k)?.jsonPrimitive?.doubleOrNull?.let { br(it, 2) } ?: ""
                itens.add(PiqueteEdit(o.txt("label") ?: "", dd?.txt("tipo") ?: "PIQUETE", n("areaHa"), n("capacidade"), dd?.txt("forrageira") ?: "", original = o.txt("value"), fazenda = dd?.txt("fazenda") ?: "", local = dd?.txt("local") ?: ""))
            }
            if (itens.isEmpty()) itens.add(PiqueteEdit())
            carregado = true
        }.onFailure { erro = it.message; carregado = true }
    }
    fun salvar() {
        if (busy) return
        busy = true
        scope.launch {
            val lista = itens.filter { it.nome.isNotBlank() }.map {
                mapOf("nome" to it.nome, "tipo" to it.tipo, "areaHa" to it.areaHa, "capacidade" to it.capacidade, "fazenda" to it.fazenda, "forrageira" to it.forrageira, "local" to (if (it.lat.isNotBlank() && it.lng.isNotBlank()) "${it.lat.replace(",", ".")}, ${it.lng.replace(",", ".")}" else ""))
            }
            repo.run("piquetes_salvar", itens = lista)
                .onSuccess { onFechar(true) }
                .onFailure { erro = it.message ?: "Não foi possível salvar." }
            busy = false
        }
    }
    AlertDialog(
        onDismissRequest = { onFechar(mudou) },
        modifier = Modifier.fillMaxWidth(0.94f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        title = {
            TituloJanela("Piquetes e currais", onFechar = { onFechar(mudou) }, dica = "Cada piquete ou curral vira opção nos lançamentos da Pecuária.") {
                IconButton(onClick = { itens.add(PiqueteEdit()) }) { IconeNegrito(Icons.Outlined.AddCircleOutline, contentDescription = "Adicionar", tint = MaterialTheme.colorScheme.primary, size = 22.dp) }
                IconButton(onClick = { salvar() }, enabled = !busy) { IconeNegrito(com.bragro.mobile.ui.domain.IconesVazados.Salvar, contentDescription = "Salvar", tint = MaterialTheme.colorScheme.primary, size = 22.dp) }
            }
        },
        text = {
            Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (!carregado) Text("Carregando…", style = MaterialTheme.typography.bodySmall)
                erro?.let { Text(it, color = corAtencao(), style = MaterialTheme.typography.bodySmall) }
                itens.forEachIndexed { i, p ->
                    com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // v488 (mockup aprovado, item 9) -- Piquete | Curral em blocos padrão.
                                Box(Modifier.weight(1f)) {
                                    OpcoesPadrao(listOf(OpcaoPadrao("PIQUETE", "Piquete"), OpcaoPadrao("CURRAL", "Curral")), p.tipo, onSelect = { p.tipo = it })
                                }
                                IconButton(onClick = {
                                    val orig = p.original
                                    itens.removeAt(i)
                                    if (orig != null) scope.launch { repo.run("piquetes_excluir", value = orig).onSuccess { mudou = true } }
                                }) { IconeNegrito(Icons.Outlined.Delete, contentDescription = "Excluir", tint = corAtencao(), size = 20.dp) }
                            }
                            CamposPiquete(p, fazendas) { erro = it }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun CamposPiquete(p: PiqueteEdit, fazendas: List<String>, onAviso: (String) -> Unit) {
    // v488 (mockup aprovado, item 9) -- campos no padrão (rótulo em cima, campo-bloco),
    // cada rótulo numa linha só.
    com.bragro.mobile.ui.theme.NomeAoLado("Nome") { OutlinedTextField(value = p.nome, onValueChange = { p.nome = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f)) { com.bragro.mobile.ui.theme.NomeAoLado("Área (ha)") { OutlinedTextField(value = p.areaHa, onValueChange = { p.areaHa = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) } }
        Column(Modifier.weight(1f)) { com.bragro.mobile.ui.theme.NomeAoLado("Capacidade") { OutlinedTextField(value = p.capacidade, onValueChange = { p.capacidade = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) } }
    }
    // v582 -- fazenda do piquete, igual à plataforma.
    if (fazendas.isNotEmpty()) com.bragro.mobile.ui.theme.SearchableDropdownField(
        value = p.fazenda, label = "Fazenda", options = fazendas.map { it to exibirTexto(it, true) }, onSelect = { p.fazenda = it }, modifier = Modifier.fillMaxWidth(), emptyOptionLabel = "(nenhuma)",
    )
    if (p.tipo == "PIQUETE") com.bragro.mobile.ui.theme.NomeAoLado("Forrageira") { OutlinedTextField(value = p.forrageira, onValueChange = { p.forrageira = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
    // v491 (plataforma) -- Latitude e Longitude separadas; o alfinete preenche as duas.
    com.bragro.mobile.ui.theme.NomeAoLado("Localização", acoes = {
        com.bragro.mobile.ui.basededados.LocalizacaoBotoes(onLocal = { v ->
            val partes = v.split(",")
            p.lat = partes.getOrNull(0)?.trim().orEmpty()
            p.lng = partes.getOrNull(1)?.trim().orEmpty()
        }, onAviso = { onAviso(it) })
    }) {}
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f)) { com.bragro.mobile.ui.theme.NomeAoLado("Latitude") { OutlinedTextField(value = p.lat, onValueChange = { p.lat = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) } }
        Column(Modifier.weight(1f)) { com.bragro.mobile.ui.theme.NomeAoLado("Longitude") { OutlinedTextField(value = p.lng, onValueChange = { p.lng = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) } }
    }
}

private fun linhaParaSalvar(it: PiqueteEdit) = mapOf(
    "nome" to it.nome, "tipo" to it.tipo, "areaHa" to it.areaHa, "capacidade" to it.capacidade, "fazenda" to it.fazenda, "forrageira" to it.forrageira,
    "local" to (if (it.lat.isNotBlank() && it.lng.isNotBlank()) "${it.lat.replace(",", ".")}, ${it.lng.replace(",", ".")}" else ""),
)

/** v582 (mockup aprovado) -- "Cadastre seus piquetes e currais", aberto pelo ícone Pecuária do login.
 *  Igual ao cadastro de fazendas: lista em cima, novo embaixo, e só o ícone de voltar ao login. */
@Composable
fun PecuariaCadastroScreen(onSair: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    val scope = rememberCoroutineScope()
    val salvos = remember { mutableStateListOf<PiqueteEdit>() }
    val novos = remember { mutableStateListOf(PiqueteEdit()) }
    var fazendas by remember { mutableStateOf<List<String>>(emptyList()) }
    var carregando by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var recarga by remember { mutableStateOf(0) }
    LaunchedEffect(recarga) {
        repo.run("piquetes_listar").onSuccess { r ->
            fazendas = r?.jsonObject?.get("fazendas")?.jsonArray.orEmpty().mapNotNull { it.jsonPrimitive.contentOrNull }
            salvos.clear()
            r?.jsonObject?.get("itens")?.jsonArray.orEmpty().forEach { el ->
                val o = el.jsonObject
                val dd = o["dados"]?.jsonObject
                fun n(k: String) = dd?.get(k)?.jsonPrimitive?.doubleOrNull?.let { br(it, 2) } ?: ""
                salvos.add(PiqueteEdit(o.txt("label") ?: "", dd?.txt("tipo") ?: "PIQUETE", n("areaHa"), n("capacidade"), dd?.txt("forrageira") ?: "", original = o.txt("value"), fazenda = dd?.txt("fazenda") ?: "", local = dd?.txt("local") ?: ""))
            }
        }.onFailure { aviso = it.message }
        carregando = false
    }
    androidx.compose.material3.Scaffold(
        topBar = {
            com.bragro.mobile.ui.theme.TopoBarra(
                title = { com.bragro.mobile.ui.login.MarcaBRAgro(modifier = Modifier.height(34.dp)) },
                actions = { IconesTopo(this) { AtalhoTopo(Icons.AutoMirrored.Outlined.Login, "Voltar ao login") { onSair() } } },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Cadastre seus piquetes e currais", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                com.bragro.mobile.ui.theme.DicaInfo("Os nomes viram a lista de Piquete/Local nos lançamentos da Pecuária.")
            }
            aviso?.let { Text(it, color = corAtencao(), style = MaterialTheme.typography.bodySmall) }
            if (carregando) Text("Carregando…", style = MaterialTheme.typography.bodySmall)
            salvos.toList().forEach { p ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(exibirTexto(p.nome, true), fontWeight = FontWeight.Bold)
                        Text(
                            listOfNotNull(
                                exibirTexto(p.tipo), p.areaHa.takeIf { it.isNotBlank() }?.let { "$it ha" }, p.capacidade.takeIf { it.isNotBlank() }?.let { "$it cab" },
                                p.fazenda.takeIf { it.isNotBlank() }?.let { exibirTexto(it, true) }, p.forrageira.takeIf { it.isNotBlank() }?.let { exibirTexto(it) },
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ExcluirInline(onConfirm = { val v = p.original; if (v != null) scope.launch { repo.run("piquetes_excluir", value = v).onSuccess { recarga++ }.onFailure { aviso = it.message } } }, tamanhoBotao = 36.dp)
                }
                LinhaFina()
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TituloDuplo("Novo · Piquete ou curral", modifier = Modifier.weight(1f))
                IconButton(onClick = { novos.add(PiqueteEdit()) }) { IconeNegrito(Icons.Outlined.AddCircleOutline, contentDescription = "Adicionar outro", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp) }
                IconButton(enabled = !busy, onClick = {
                    val lista = novos.filter { it.nome.isNotBlank() }
                    if (lista.isEmpty()) aviso = "Preencha o nome."
                    else {
                        busy = true
                        scope.launch {
                            repo.run("piquetes_salvar", itens = lista.map { linhaParaSalvar(it) })
                                .onSuccess { aviso = null; novos.clear(); novos.add(PiqueteEdit()); recarga++ }
                                .onFailure { aviso = it.message ?: "Não foi possível salvar." }
                            busy = false
                        }
                    }
                }) { IconeNegrito(IconesVazados.Salvar, contentDescription = "Salvar", tint = MaterialTheme.colorScheme.primary, size = 22.dp) }
            }
            novos.forEachIndexed { i, p ->
                if (i > 0) LinhaFina()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { OpcoesPadrao(listOf(OpcaoPadrao("PIQUETE", "Piquete"), OpcaoPadrao("CURRAL", "Curral")), p.tipo, onSelect = { p.tipo = it }) }
                    if (i > 0) IconButton(onClick = { novos.removeAt(i) }) { IconeNegrito(Icons.Outlined.Delete, contentDescription = "Tirar", tint = corAtencao(), size = 20.dp) }
                }
                CamposPiquete(p, fazendas) { aviso = it }
            }
        }
    }
}

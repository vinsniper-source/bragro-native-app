package com.bragro.mobile.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

/**
 * v478 (mockup 2) -- Guia de uso dentro do app. Antes o "Guia de uso ›" abria a
 * página /ajuda no navegador, que pedia login de novo e não abria. Agora o texto
 * vem de /api/mobile/extras (action "ajuda", só os módulos liberados) e aparece aqui.
 */
@Composable
fun GuiaUsoDialog(onFechar: () -> Unit) {
    val context = LocalContext.current
    var secoes by remember { mutableStateOf<JsonArray?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }
    val abertas = remember { mutableStateMapOf<Int, Boolean>() }
    LaunchedEffect(Unit) {
        com.bragro.mobile.data.repo.ExtrasRepository(context).run("ajuda")
            .onSuccess { r -> secoes = (r as? JsonObject)?.get("secoes") as? JsonArray ?: JsonArray(emptyList()) }
            .onFailure { erro = it.message ?: "Sem conexão." }
    }
    AlertDialog(
        onDismissRequest = onFechar,
        confirmButton = {},
        title = { com.bragro.mobile.ui.domain.TituloJanela("Guia de uso", onFechar = onFechar) },
        text = {
            val lista = secoes
            when {
                erro != null -> Text(erro!!, color = MaterialTheme.colorScheme.onSurfaceVariant)
                lista == null -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { CircularProgressIndicator(Modifier.size(28.dp)) }
                else -> LazyColumn(Modifier.fillMaxWidth().heightIn(max = 560.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 3.dp, bottom = 9.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) /* v580 -- folga em cima e embaixo: blocos inteiros */ {
                    items(lista.size) { i ->
                        val sec = lista[i] as? JsonObject ?: return@items
                        val titulo = sec["titulo"]?.jsonPrimitive?.contentOrNull.orEmpty()
                        val aberta = abertas[i] == true
                        com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth().clickable { abertas[i] = !aberta }.padding(horizontal = 14.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(titulo, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                }
                                if (aberta) (sec["blocos"] as? JsonArray)?.forEach { b -> BlocoGuia(b as? JsonObject ?: return@forEach) }
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun BlocoGuia(b: JsonObject) {
    val tipo = b["tipo"]?.jsonPrimitive?.contentOrNull
    val texto = b["texto"]?.jsonPrimitive?.contentOrNull.orEmpty()
    when (tipo) {
        "sub" -> Text(negrito(texto), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
        "lista" -> {
            val ordenada = b["ordenada"]?.jsonPrimitive?.contentOrNull == "true"
            (b["itens"] as? JsonArray)?.forEachIndexed { n, it ->
                Text(negrito((if (ordenada) "${n + 1}. " else "• ") + (it.jsonPrimitive.contentOrNull.orEmpty())), style = MaterialTheme.typography.bodySmall)
            }
        }
        "tabela" -> (b["linhas"] as? JsonArray)?.forEach { l ->
            val cel = ((l as? JsonObject)?.get("celulas") as? JsonArray)?.map { it.jsonPrimitive.contentOrNull.orEmpty() }.orEmpty()
            if (cel.isNotEmpty()) Text(negrito("**${cel.first()}:** " + cel.drop(1).joinToString(" · ")), style = MaterialTheme.typography.bodySmall)
        }
        else -> Text(negrito(texto), style = MaterialTheme.typography.bodySmall)
    }
}

/** "**texto**" vira negrito (mesma marcação do guia da plataforma). */
private fun negrito(t: String): AnnotatedString = buildAnnotatedString {
    t.split("**").forEachIndexed { i, parte -> if (i % 2 == 1) withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(parte) } else append(parte) }
}

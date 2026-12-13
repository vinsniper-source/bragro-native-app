package com.bragro.mobile.ui.theme

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bragro.mobile.ui.i18n.Text
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** v452 (mockup aprovado, C) -- período de teste encerrado: o servidor responde
 * 402 "TESTE_ENCERRADO" com o contato do comercial e o app mostra esta tela
 * (antes parecia erro de conexão). */
object TesteEncerrado {
    data class Contato(val mensagem: String, val whatsapp: String?, val email: String?)

    private val _estado = MutableStateFlow<Contato?>(null)
    val estado: StateFlow<Contato?> = _estado.asStateFlow()

    /** Lê o corpo de erro do servidor; devolve true se for teste encerrado. */
    fun deResposta(codigo: Int, corpo: String?): Boolean {
        if (codigo != 402 || corpo.isNullOrBlank()) return false
        return try {
            val o = Json.parseToJsonElement(corpo).jsonObject
            if (o["error"]?.jsonPrimitive?.contentOrNull != "TESTE_ENCERRADO") return false
            _estado.value = Contato(
                mensagem = o["mensagem"]?.jsonPrimitive?.contentOrNull ?: "Período de teste encerrado.",
                whatsapp = o["whatsapp"]?.jsonPrimitive?.contentOrNull,
                email = o["email"]?.jsonPrimitive?.contentOrNull,
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    fun limpar() {
        _estado.value = null
    }
}

@Composable
fun TesteEncerradoTela() {
    val estado by TesteEncerrado.estado.collectAsState()
    val c = estado ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("⏳", style = MaterialTheme.typography.displaySmall)
            Text("Período de teste encerrado", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("Seus dados estão guardados. Ative um plano para continuar de onde parou.", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (c.whatsapp != null) {
                Button(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(c.whatsapp))) } }, modifier = Modifier.fillMaxWidth()) {
                    Text("WhatsApp do comercial")
                }
            }
            if (c.email != null) {
                OutlinedButton(border = null, onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${c.email}"))) } }, modifier = Modifier.fillMaxWidth()) {
                    Text(c.email)
                }
            }
            OutlinedButton(border = null, 
                onClick = {
                    scope.launch {
                        runCatching { com.bragro.mobile.data.repo.AuthRepository(context).logout() }
                        TesteEncerrado.limpar()
                        val i = context.packageManager.getLaunchIntentForPackage(context.packageName)
                        if (i != null) {
                            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            context.startActivity(i)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Sair") }
        }
    }
}

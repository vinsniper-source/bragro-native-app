package com.bragro.mobile.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bragro.mobile.BuildConfig
import com.bragro.mobile.ui.i18n.Text
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** v452 (mockups v449/v453 aprovados) -- aviso de versão nova e, quando o
 * servidor exigir (versão mínima / 426 no envio), a tela "Atualize o BRAgro".
 * Os lançamentos do celular ficam guardados e sobem depois de atualizar. */
object AtualizacaoApp {
    private val _exigida = MutableStateFlow(false)
    val exigida: StateFlow<Boolean> = _exigida.asStateFlow()
    private val _apk = MutableStateFlow<Pair<String, String>?>(null) // versão, url
    val apk: StateFlow<Pair<String, String>?> = _apk.asStateFlow()

    fun exigir() { _exigida.value = true }

    /** Versão mínima vinda do bootstrap (versionCode). */
    fun conferirMinima(versaoMinima: Int?) {
        if (versaoMinima != null && versaoMinima > BuildConfig.VERSION_CODE) _exigida.value = true
    }

    fun informarApk(versao: String?, url: String?) {
        if (!versao.isNullOrBlank() && !url.isNullOrBlank()) _apk.value = versao to url
    }

    /** Há APK publicado mais novo que este app? (versionName numérico, ex.: "452"). */
    fun temNova(): Boolean {
        val v = _apk.value?.first?.trim()?.toIntOrNull() ?: return false
        val atual = BuildConfig.VERSION_NAME.trim().toIntOrNull() ?: return false
        return v > atual
    }
}

@Composable
fun AtualizacaoExigidaTela() {
    val exigida by AtualizacaoApp.exigida.collectAsState()
    val apk by AtualizacaoApp.apk.collectAsState()
    if (!exigida) return
    val context = LocalContext.current
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("⬆", style = MaterialTheme.typography.displaySmall)
            Text("Atualize o BRAgro", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(
                "Esta versão (${BuildConfig.VERSION_NAME}) não é mais compatível com o sistema. Seus lançamentos feitos no celular estão guardados e sobem assim que você atualizar.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val a = apk
            if (a != null) {
                Button(onClick = { com.bragro.mobile.ui.util.enqueueApkDownload(context, a.second, a.first) }, modifier = Modifier.fillMaxWidth()) {
                    Text("⤓ Baixar versão ${a.first}")
                }
            } else {
                Text("Baixe a versão nova em Configurações › Aplicativo.", style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            }
        }
    }
}

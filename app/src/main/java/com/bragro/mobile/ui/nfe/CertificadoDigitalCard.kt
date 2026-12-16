package com.bragro.mobile.ui.nfe

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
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
import com.bragro.mobile.data.model.CertificadoDigitalData
import com.bragro.mobile.data.repo.CertificadoDigitalRepository
import com.bragro.mobile.ui.domain.brDateToIso
import com.bragro.mobile.ui.domain.isoDateToBr
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import kotlinx.coroutines.launch

/**
 * Certificado digital (A1/A3) da organização -- paridade com o card de
 * NF-e/NFS-e do site (Task #405). É o MESMO certificado do Livro Caixa (1 por
 * organização); só metadado (tipo/emissor/validade), o .pfx nunca sobe.
 * Recolhido por padrão pra não ocupar a tela de NF-e.
 */
@Composable
fun CertificadoDigitalCard(modifier: Modifier = Modifier, abertoExterno: androidx.compose.runtime.MutableState<Boolean>? = null) {
    val context = LocalContext.current
    val repo = remember { CertificadoDigitalRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()
    // v278 (mockup v335/v337) -- na janela, o ✎ fica na linha do título dela.
    val abertoState = abertoExterno ?: remember { mutableStateOf(false) }
    var aberto by abertoState
    var carregado by remember { mutableStateOf(false) }
    var tipo by remember { mutableStateOf("") }
    var emissor by remember { mutableStateOf("") }
    var validade by remember { mutableStateOf("") }
    var salvando by remember { mutableStateOf(false) }
    var mensagem by remember { mutableStateOf<String?>(null) }
    // v490 (lote14 #6, mockup aprovado) -- A1: arquivo .pfx/.p12 + senha, guardados cifrados no servidor.
    var arquivoNome by remember { mutableStateOf<String?>(null) }
    var arquivoBytes by remember { mutableStateOf<ByteArray?>(null) }
    var senha by remember { mutableStateOf("") }
    val escolherArquivo = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val cr = context.contentResolver
            val bytes = runCatching { cr.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
            if (bytes == null || bytes.size > 45_000) {
                mensagem = if (bytes == null) "Não consegui ler o arquivo." else "Arquivo grande demais para um certificado A1."
            } else {
                arquivoBytes = bytes
                arquivoNome = runCatching {
                    cr.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
                }.getOrNull() ?: "certificado.pfx"
                if (tipo.isBlank()) tipo = "A1"
            }
        }
    }

    LaunchedEffect(aberto) {
        if (aberto && !carregado) {
            val cfg = repo.fetch()
            if (cfg != null) {
                tipo = cfg.certificadoDigitalTipo.orEmpty()
                emissor = cfg.certificadoDigitalEmissor.orEmpty()
                validade = isoDateToBr(cfg.certificadoDigitalValidade.orEmpty())
                carregado = true
            } else {
                mensagem = "Falha ao carregar o certificado. Confira a conexão."
            }
        }
    }

    val salvarCert: () -> Unit = {
                        salvando = true
                        mensagem = null
                        val bytes = arquivoBytes
                        if (bytes != null) scope.launch {
                            val (cfg, erro) = repo.enviarA1(bytes, senha)
                            salvando = false
                            if (cfg != null) {
                                tipo = cfg.certificadoDigitalTipo.orEmpty()
                                emissor = cfg.certificadoDigitalEmissor.orEmpty()
                                validade = isoDateToBr(cfg.certificadoDigitalValidade.orEmpty())
                                arquivoBytes = null; senha = ""
                                mensagem = "Certificado salvo (cifrado), válido até $validade."
                            } else mensagem = erro
                        } else scope.launch {
                            val saved = repo.save(
                                CertificadoDigitalData(
                                    certificadoDigitalTipo = tipo,
                                    certificadoDigitalEmissor = emissor.trim(),
                                    certificadoDigitalValidade = brDateToIso(validade).trim(),
                                ),
                            )
                            salvando = false
                            if (saved != null) {
                                tipo = saved.certificadoDigitalTipo.orEmpty()
                                emissor = saved.certificadoDigitalEmissor.orEmpty()
                                validade = isoDateToBr(saved.certificadoDigitalValidade.orEmpty())
                                mensagem = "Certificado salvo."
                            } else {
                                mensagem = "Falha ao salvar. Confira a data (DD/MM/AAAA)."
                            }
                        }
                    }
    Surface(
        color = if (abertoExterno != null) androidx.compose.ui.graphics.Color.Transparent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(if (abertoExterno != null) 0.dp else 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (abertoExterno == null) Text("Certificado digital (NF-e / NFS-e)", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                else androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                if (aberto) com.bragro.mobile.ui.domain.SalvarIcone(onClick = salvarCert, loading = salvando)
                if (abertoExterno == null) androidx.compose.material3.IconButton(onClick = { aberto = !aberto }) {
                }
            }
            if (aberto) {
                SearchableDropdownField(
                    value = tipo,
                    label = "Tipo",
                    options = listOf("" to "Não informado", "A1" to "A1 (arquivo)", "A3" to "A3 (token/cartão)"),
                    onSelect = { tipo = it },
                    emptyOptionLabel = null,
                )
                if (tipo != "A3") {
                    // Arquivo (.pfx ou .p12) em bloco, com "Escolher" à direita.
                    val (corA, fundoA) = com.bragro.mobile.ui.theme.corTomCampo(0)
                    Row(
                        Modifier.fillMaxWidth().background(com.bragro.mobile.ui.theme.fundoCampo(false), androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Arquivo (.pfx ou .p12)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(arquivoNome ?: if (tipo == "A1" && validade.isNotBlank()) "Já enviado" else "Nenhum arquivo", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                        TextButton(
                            onClick = { escolherArquivo.launch(arrayOf("application/x-pkcs12", "application/octet-stream", "*/*")) },
                            modifier = Modifier.background(fundoA, androidx.compose.foundation.shape.RoundedCornerShape(8.dp)),
                        ) { Text("Escolher", color = corA, fontWeight = FontWeight.Bold) }
                    }
                    OutlinedTextField(
                        value = senha,
                        onValueChange = { senha = it },
                        label = { Text("Senha do certificado") },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        colors = appFieldColors(),
                    )
                }
                if (tipo == "A3") OutlinedTextField(
                    value = emissor,
                    onValueChange = { emissor = it },
                    label = { Text("Emissor (AC)") },
                    placeholder = { Text("Ex.: Serasa, Certisign") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = validade,
                    onValueChange = { validade = it },
                    readOnly = tipo != "A3", // v490 -- no A1 a validade sai do próprio certificado
                    label = { Text("Validade (DD/MM/AAAA)") },
                    placeholder = { Text("DD/MM/AAAA") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                Text(
                    if (tipo == "A3") "A3 fica no token/cartão: aqui só controla o vencimento." else "O arquivo e a senha ficam cifrados no servidor; a validade e o emissor saem do próprio certificado.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                // v1.6.59 -- Salvar virou ✓ na linha do título.
                if (mensagem != null) {
                    Text(mensagem ?: "", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/** v488 (mockup aprovado, item 6) -- o certificado sobe para o topo (ícone de escudo) e sai da
 * lista suspensa; a janela já abre com o cadastro (antes vinha só o título, porque o botão de
 * abrir ficou sem ícone e não tinha como cadastrar). Usado no NF-e e no NFS-e. */
@androidx.compose.runtime.Composable
fun CertificadoIconeTopo() {
    var aberto by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.material3.IconButton(onClick = { aberto = true }) {
        androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Outlined.VerifiedUser, contentDescription = "Certificado digital", tint = MaterialTheme.colorScheme.primary)
    }
    if (aberto) CertificadoJanela(onFechar = { aberto = false })
}

@androidx.compose.runtime.Composable
fun CertificadoJanela(onFechar: () -> Unit) {
    val certAberto = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
    com.bragro.mobile.ui.theme.JanelaApp(
        onDismissRequest = onFechar,
        modifier = androidx.compose.ui.Modifier.fillMaxWidth(0.88f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        title = {
            com.bragro.mobile.ui.domain.TituloJanela(
                "Certificado digital",
                onFechar = onFechar,
                dica = "O mesmo certificado vale para NF-e, NFS-e e Livro Caixa. A1: envie o arquivo .pfx/.p12 e a senha (ficam cifrados no servidor; a validade sai do próprio certificado). A3: só tipo, emissor e validade, para avisar antes de vencer.",
            )
        },
        text = {
            androidx.compose.foundation.layout.Column(modifier = androidx.compose.ui.Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                CertificadoDigitalCard(abertoExterno = certAberto)
            }
        },
        confirmButton = {},
    )
}

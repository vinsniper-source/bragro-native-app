package com.bragro.mobile.ui.nfe

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.foundation.background
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import com.bragro.mobile.ui.theme.Button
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

/** v584 -- o que a janela precisa para desenhar o Salvar no título. */
class AcaoSalvarCertificado {
    val salvar = mutableStateOf<(() -> Unit)?>(null)
    val salvando = mutableStateOf(false)
}

/**
 * Certificado digital (A1/A3) da organização -- paridade com o card de
 * NF-e/NFS-e do site (Task #405). É o MESMO certificado do Livro Caixa (1 por
 * organização); só metadado (tipo/emissor/validade), o .pfx nunca sobe.
 * Recolhido por padrão pra não ocupar a tela de NF-e.
 */
@Composable
fun CertificadoDigitalCard(
    modifier: Modifier = Modifier,
    abertoExterno: androidx.compose.runtime.MutableState<Boolean>? = null,
    // v584 -- na janela, o Salvar fica na linha do título dela: a janela guarda a ação aqui.
    acaoSalvar: AcaoSalvarCertificado? = null,
) {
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
    var verSenha by remember { mutableStateOf(false) }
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
    val salvarAtual by androidx.compose.runtime.rememberUpdatedState(salvarCert)
    LaunchedEffect(acaoSalvar) { acaoSalvar?.salvar?.value = { salvarAtual() } }
    LaunchedEffect(acaoSalvar, salvando) { acaoSalvar?.salvando?.value = salvando }
    Surface(
        color = if (abertoExterno != null) androidx.compose.ui.graphics.Color.Transparent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(if (abertoExterno != null) 0.dp else 12.dp), verticalArrangement = Arrangement.spacedBy(if (acaoSalvar != null) 14.dp else 8.dp)) {
            if (acaoSalvar == null) Row(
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
                    // v584 (mockup aprovado, item 1) -- nome em cima; dentro do campo, a pasta com lupa abre a escolha.
                    val abrirEscolha = { escolherArquivo.launch(arrayOf("application/x-pkcs12", "application/octet-stream", "*/*")) }
                    com.bragro.mobile.ui.theme.NomeAoLado("Arquivo (.pfx ou .p12)") {
                        Row(
                            Modifier.fillMaxWidth().then(com.bragro.mobile.ui.theme.campo3d()).clickable(onClickLabel = "Escolher arquivo", onClick = abrirEscolha).heightIn(min = 38.dp).padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.theme.TracoCampo.FileKey, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 18.dp)
                            Text(
                                arquivoNome ?: if (tipo == "A1" && validade.isNotBlank()) "Já enviado" else "Nenhum arquivo",
                                style = MaterialTheme.typography.bodyMedium, fontWeight = if (arquivoNome != null) FontWeight.SemiBold else null,
                                color = if (arquivoNome != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.End, modifier = Modifier.weight(1f),
                            )
                            com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.theme.TracoCampo.FolderSearch, contentDescription = "Escolher arquivo", tint = MaterialTheme.colorScheme.primary, size = 22.dp)
                        }
                    }
                    OutlinedTextField(
                        value = senha,
                        onValueChange = { senha = it },
                        label = { Text("Senha do certificado") },
                        singleLine = true,
                        visualTransformation = if (verSenha) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        trailingIcon = {
                            androidx.compose.material3.IconButton(onClick = { verSenha = !verSenha }) {
                                com.bragro.mobile.ui.domain.IconeNegrito(if (verSenha) androidx.compose.material.icons.Icons.Outlined.VisibilityOff else androidx.compose.material.icons.Icons.Outlined.Visibility, contentDescription = if (verSenha) "Ocultar senha" else "Ver senha", tint = MaterialTheme.colorScheme.primary, size = 18.dp)
                            }
                        },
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
                    label = { Text("Validade") },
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
        com.bragro.mobile.ui.domain.IconeNegrito(androidx.compose.material.icons.Icons.Outlined.VerifiedUser, contentDescription = "Certificado digital", tint = MaterialTheme.colorScheme.primary, size = 22.dp)
    }
    if (aberto) CertificadoJanela(onFechar = { aberto = false })
}

@androidx.compose.runtime.Composable
fun CertificadoJanela(onFechar: () -> Unit) {
    val acao = androidx.compose.runtime.remember { AcaoSalvarCertificado() }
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
                divisoria = true,
            ) { com.bragro.mobile.ui.domain.SalvarIcone(onClick = { acao.salvar.value?.invoke() }, loading = acao.salvando.value) }
        },
        text = {
            androidx.compose.foundation.layout.Column(modifier = androidx.compose.ui.Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) {
                CertificadoDigitalCard(abertoExterno = certAberto, acaoSalvar = acao)
            }
        },
        confirmButton = {},
    )
}

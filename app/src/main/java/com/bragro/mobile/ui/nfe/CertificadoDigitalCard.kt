package com.bragro.mobile.ui.nfe

import androidx.compose.foundation.verticalScroll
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
                        scope.launch {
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
                Text("Certificado digital (NF-e / NFS-e)", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                if (aberto) com.bragro.mobile.ui.domain.SalvarIcone(onClick = salvarCert, loading = salvando)
                if (abertoExterno == null) androidx.compose.material3.IconButton(onClick = { aberto = !aberto }) {
                    androidx.compose.material3.Icon(if (aberto) androidx.compose.material.icons.Icons.Outlined.ExpandLess else androidx.compose.material.icons.Icons.Outlined.Edit, contentDescription = if (aberto) "Recolher" else "Editar")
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
                OutlinedTextField(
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
                    label = { Text("Validade (DD/MM/AAAA)") },
                    placeholder = { Text("DD/MM/AAAA") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
                Text(
                    "Só controla o vencimento.",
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

/** v438 (mockup aprovado) -- NFS-e: ícone "Certificado" na categoria Operações; abre o
 * certificado numa janela (o bloco fixo na tela saiu). Mesma janela do NF-e. */
@androidx.compose.runtime.Composable
fun CertificadoIconeJanela() {
    var aberto by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    com.bragro.mobile.ui.domain.LabeledIconButton(icon = androidx.compose.material.icons.Icons.Outlined.VerifiedUser, label = "Certificado", onClick = { aberto = true })
    if (aberto) {
        val certAberto = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
        com.bragro.mobile.ui.theme.JanelaApp(
            onDismissRequest = { aberto = false },
            modifier = androidx.compose.ui.Modifier.fillMaxWidth(0.88f),
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            title = {
                com.bragro.mobile.ui.domain.TituloJanela("Certificado", onFechar = { aberto = false }) {
                    androidx.compose.material3.IconButton(onClick = { certAberto.value = !certAberto.value }) {
                        androidx.compose.material3.Icon(if (certAberto.value) androidx.compose.material.icons.Icons.Outlined.ExpandLess else androidx.compose.material.icons.Icons.Outlined.Edit, contentDescription = if (certAberto.value) "Recolher" else "Editar")
                    }
                }
            },
            text = {
                androidx.compose.foundation.layout.Column(modifier = androidx.compose.ui.Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                    CertificadoDigitalCard(abertoExterno = certAberto)
                }
            },
            confirmButton = {},
        )
    }
}

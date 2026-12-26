package com.bragro.mobile.ui.nfe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.bragro.mobile.ui.domain.BlocoInterno
import com.bragro.mobile.ui.domain.CampoAutomatico
import com.bragro.mobile.ui.domain.GradeValores
import com.bragro.mobile.ui.domain.IconeNegrito
import com.bragro.mobile.ui.domain.LinhaValor
import com.bragro.mobile.ui.domain.OpcaoBloco
import com.bragro.mobile.ui.domain.SalvarIcone
import com.bragro.mobile.ui.domain.SituacaoTexto
import com.bragro.mobile.ui.domain.TituloBloco
import com.bragro.mobile.ui.domain.TituloJanela
import com.bragro.mobile.ui.domain.corAtencao
import com.bragro.mobile.ui.domain.exibirTexto
import com.bragro.mobile.ui.home.CaixaAviso
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.Button
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.JanelaApp
import com.bragro.mobile.ui.theme.LinhaTextField
import com.bragro.mobile.ui.theme.appFieldColors
import kotlinx.serialization.json.JsonObject

/* v583 (mockup aprovado) -- Imposto de 2027 e notas achadas na Receita. As regras ficam no servidor
 * (mesmo motor da plataforma); aqui só a tela. */

/** Nota da Receita aberta para conferir: a tela de importação lê daqui (o XML não cabe na rota). */
object NotaParaConferir {
    var xml: String? = null
    var fazenda: String? = null
    fun pegar(): Pair<String, String?>? = xml?.let { x -> (x to fazenda).also { xml = null; fazenda = null } }
}

private fun valorCaractere(c: Char) = c.code - 48
private fun dv(base: String): Int {
    var soma = 0; var peso = 2
    for (c in base.reversed()) { soma += valorCaractere(c) * peso; peso = if (peso == 9) 2 else peso + 1 }
    val r = soma % 11
    return if (r < 2) 0 else 11 - r
}
internal fun limparDoc(v: String) = v.uppercase().filter { it in '0'..'9' || it in 'A'..'Z' }
/** CNPJ novo: 12 letras ou números e 2 dígitos verificadores. */
internal fun cnpjValido(v: String): Boolean {
    val d = limparDoc(v)
    if (!Regex("[0-9A-Z]{12}\\d{2}").matches(d) || d.toSet().size == 1) return false
    val d1 = dv(d.take(12))
    return d.takeLast(2) == "$d1${dv(d.take(12) + d1)}"
}
internal fun formatarCnpj(v: String): String = limparDoc(v).let { if (it.length == 14) "${it.substring(0, 2)}.${it.substring(2, 5)}.${it.substring(5, 8)}/${it.substring(8, 12)}-${it.substring(12)}" else it }

private fun pct(v: String) = "${v.replace(".", ",").removeSuffix(",0")}%"

@Composable
internal fun ImpostoNovoJanela(form: JsonObject, salvando: Boolean, erro: String?, onFechar: () -> Unit, onSalvar: (escolha: String, cnpj: String?) -> Unit) {
    var escolha by remember { mutableStateOf(form["impostoNovo"].txt()) }
    var cnpj by remember { mutableStateOf(form["documento"].txt().let { if (limparDoc(it).length == 14) formatarCnpj(it) else "" }) }
    val paga = escolha == "paga" || escolha == "opcao"
    val limpo = limparDoc(cnpj)
    val valido = cnpjValido(limpo)
    val de2027 = form.obj("de2027")
    JanelaApp(
        onDismissRequest = { if (!salvando) onFechar() },
        modifier = Modifier.fillMaxWidth(0.92f),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
            TituloJanela("Imposto de 2027", onFechar = onFechar, fecharEnabled = !salvando, dica = "IBS e CBS começam a valer em 01/01/2027. Escolha uma vez; a nota usa sozinha.") {
                SalvarIcone(onClick = { onSalvar(escolha, if (paga && limpo.isNotEmpty()) limpo else null) }, enabled = escolha.isNotBlank() && (!paga || limpo.isEmpty() || valido), loading = salvando)
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TituloBloco("Quanto a fazenda vende por ano?")
                    OpcaoBloco("Até R$ 3,6 milhões", "Não paga o imposto novo", escolha == "nao_paga") { escolha = "nao_paga" }
                    OpcaoBloco("Mais de R$ 3,6 milhões", "Paga IBS e CBS", escolha == "paga") { escolha = "paga" }
                    OpcaoBloco("Até R$ 3,6 milhões, mas quero pagar", "Escolha feita com o contador", escolha == "opcao") { escolha = "opcao" }
                }
                if (escolha == "nao_paga") Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TituloBloco("O que vai na nota")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CampoAutomatico("Código", "410", Modifier.weight(1f))
                        CampoAutomatico("Classificação", "410014", Modifier.weight(1f))
                    }
                    CampoAutomatico("CBS e IBS", "Sem valor na nota", Modifier.fillMaxWidth())
                }
                if (paga) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TituloBloco("CNPJ da fazenda") { if (limpo.isNotEmpty()) SituacaoTexto(if (valido) "Válido" else "Confira", if (valido) 0 else 2, if (valido) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber) }
                        LinhaTextField(
                            value = cnpj, onValueChange = { cnpj = if (limparDoc(it).length == 14) formatarCnpj(it) else it.uppercase().take(18) },
                            label = { Text("CNPJ") }, placeholder = { Text("12.ABC.345/01DE-35") }, singleLine = true, colors = appFieldColors(), modifier = Modifier.fillMaxWidth(),
                        )
                        Text("O CNPJ novo pode ter letras. Em branco, mantém o documento do emitente.", fontSize = 12.5.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TituloBloco("Imposto da soja") { Text("desde 01/01/2027", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CampoAutomatico("CBS", pct(de2027?.get("aliquotaCbs").txt()), Modifier.weight(1f))
                            CampoAutomatico("Redução", "60%", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CampoAutomatico("IBS do estado", pct(de2027?.get("aliquotaIbsUf").txt()), Modifier.weight(1f))
                            CampoAutomatico("IBS da cidade", pct(de2027?.get("aliquotaIbsMun").txt()), Modifier.weight(1f))
                        }
                    }
                }
                CaixaAviso("lembrete", Icons.Outlined.WarningAmber, "Confirme com o seu contador antes da primeira nota de 2027.", forte = false)
                if (erro != null) Text(erro, fontSize = 13.sp, color = corAtencao())
            }
        },
        confirmButton = {},
    )
}

/** Bloco de cima da aba Recebidas: busca ligada, desligada ou sem certificado. */
@Composable
internal fun BuscaAutomaticaBloco(r: JsonObject, onCertificado: () -> Unit) {
    val certificado = r["certificado"].txt() == "true"
    val ligada = r["ligada"].txt() == "true"
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TituloBloco("Busca automática") { SituacaoTexto(if (ligada) "Ligada" else "Desligada", if (ligada) 0 else 2, if (ligada) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber) }
                if (!certificado) {
                    Text(r["motivo"].txt(), fontSize = 13.5.sp, lineHeight = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = onCertificado, modifier = Modifier.fillMaxWidth()) { Text("Enviar certificado") }
                } else {
                    r["ultimaBusca"].txt().takeIf { it.isNotBlank() }?.let { LinhaValor("Última busca", horaBrasilia(it)) }
                    LinhaValor("Para conferir", r.arr("notas").count { it["status"].txt() == "CONFERIR" }.toString())
                    if (!ligada) Text("Toque em Buscar agora (no topo) para ligar. Depois ela busca sozinha todo dia de manhã.", fontSize = 13.sp, lineHeight = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    r["mensagem"].txt().takeIf { it.isNotBlank() }?.let { Text(it, fontSize = 13.sp, lineHeight = 17.sp, color = corAtencao()) }
                }
            }
        }
        if (!certificado) CaixaAviso("monitor", Icons.Outlined.Lock, "O arquivo e a senha ficam guardados com proteção. Ninguém consegue baixar de volta.", forte = false)
    }
}

internal fun horaBrasilia(iso: String): String = runCatching {
    val z = java.time.Instant.parse(iso).atZone(java.time.ZoneId.of("America/Sao_Paulo"))
    val hora = "%02d:%02d".format(z.hour, z.minute)
    if (z.toLocalDate() == java.time.LocalDate.now(java.time.ZoneId.of("America/Sao_Paulo"))) "Hoje, $hora" else "%02d/%02d/%d, $hora".format(z.dayOfMonth, z.monthValue, z.year)
}.getOrDefault(iso.take(10))

@Composable
internal fun NotaRecebidaCard(n: JsonObject, ocupada: Boolean, onConferir: () -> Unit, onRecusar: () -> Unit) {
    val status = n["status"].txt()
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TituloBloco(exibirTexto(n["emitenteNome"].txt())) {
                when (status) {
                    "LANCADA" -> SituacaoTexto("Lançada", 0)
                    "NAO_RECONHECIDA" -> SituacaoTexto("Não reconhecida", 2, Icons.Outlined.Block)
                    "CANCELADA" -> SituacaoTexto("Cancelada", 2, Icons.Outlined.Cancel)
                    else -> SituacaoTexto("Conferir", 1, Icons.Outlined.Schedule)
                }
            }
            Text("NF ${n["numero"].txt()}" + n["fazenda"].txt().takeIf { it.isNotBlank() }?.let { " · ${exibirTexto(it)}" }.orEmpty(), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            GradeValores(
                listOf(
                    "Valor" to com.bragro.mobile.ui.i18n.MoedaApp.formatar(n["valor"].txt().toDoubleOrNull() ?: 0.0),
                    "Emissão" to (n["dataEmissao"].txt().takeIf { it.isNotBlank() }?.let { com.bragro.mobile.ui.domain.isoDateToBr(it.take(10)) } ?: "—"),
                ),
                emBlocos = true, espaco = 10.dp,
            )
            if (status == "CONFERIR") Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                if (ocupada) CircularProgressIndicator(Modifier.padding(11.dp).size(20.dp), strokeWidth = 2.dp)
                else {
                    IconButton(onClick = onRecusar) { IconeNegrito(Icons.Outlined.Block, contentDescription = "Não reconheço esta compra", tint = corAtencao(), size = 21.dp) }
                    IconButton(onClick = onConferir) { IconeNegrito(Icons.Outlined.FactCheck, contentDescription = "Conferir e lançar", tint = MaterialTheme.colorScheme.primary, size = 21.dp) }
                }
            }
        }
    }
}

/** Confirmação com o ícone de recusar (não é lixeira: nada é apagado). */
@Composable
internal fun NaoReconhecoJanela(numero: String, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    JanelaApp(
        onDismissRequest = onCancelar,
        title = {
            TituloJanela("Não reconhece a nota $numero?", onFechar = onCancelar, divisoria = true) {
                IconButton(onClick = onConfirmar) { IconeNegrito(Icons.Outlined.Block, contentDescription = "Avisar a Receita", tint = corAtencao(), size = 24.dp) }
            }
        },
        text = { Text("A Receita e o fornecedor ficam sabendo que a fazenda não fez esta compra. Vai com o seu certificado e não tem como apagar.", fontSize = 14.sp, lineHeight = 19.sp) },
        confirmButton = {},
    )
}

/** "Ao salvar, entra em": Financeiro, Estoque e Pedidos. */
@Composable
internal fun EntraEmBloco() {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TituloBloco("Ao salvar, entra em")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    com.bragro.mobile.ui.domain.IconesVazados.AccountBalance to "Financeiro",
                    com.bragro.mobile.ui.domain.IconesVazados.Storage to "Estoque",
                    Icons.Outlined.FactCheck to "Pedidos",
                ).forEach { (icone, nome) ->
                    BlocoInterno(Modifier.weight(1f), recuo = 6.dp, espaco = 5.dp) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            IconeNegrito(icone, contentDescription = null, tint = MaterialTheme.colorScheme.primary, size = 20.dp)
                            Text(nome, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
            Text("Em Pedidos, baixa o saldo dos pedidos em aberto deste fornecedor, com o mesmo item e a mesma unidade.", fontSize = 12.5.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

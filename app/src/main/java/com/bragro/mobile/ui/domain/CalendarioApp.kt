package com.bragro.mobile.ui.domain

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import com.bragro.mobile.ui.util.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.JanelaApp
import com.bragro.mobile.ui.theme.LinhaTextField
import com.bragro.mobile.ui.theme.TracoCampo
import java.time.LocalDate
import java.time.YearMonth

private val MESES_CAL = listOf("Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho", "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro")
private val DIAS_CAL = listOf("dom", "seg", "ter", "qua", "qui", "sex", "sáb")

/** "dd/mm/aaaa" (ou só os 8 números) -> data; inválida = null. */
fun lerDataBr(texto: String): LocalDate? {
    val n = texto.filter { it.isDigit() }
    if (n.length != 8) return null
    return runCatching { LocalDate.of(n.substring(4).toInt(), n.substring(2, 4).toInt(), n.substring(0, 2).toInt()) }.getOrNull()
}

fun dataBr(d: LocalDate): String = "%02d/%02d/%04d".format(d.dayOfMonth, d.monthValue, d.year)

@Composable
private fun IconeAcao(icone: ImageVector, nome: String, cor: Color, onClick: () -> Unit) {
    Box(Modifier.size(40.dp).clip(CircleShape).clickable(onClickLabel = nome, onClick = onClick), contentAlignment = Alignment.Center) {
        IconeNegrito(icone, contentDescription = nome, tint = cor, size = 24.dp)
    }
}

/**
 * v584 (mockup aprovado, item 7) -- o único calendário do app: ações em ícones na linha do título,
 * ← → para trocar o mês e o dia escolhido só com o contorno verde (sem fundo).
 * onEscolher == null = calendário do cabeçalho (só consulta).
 */
@Composable
fun CalendarioApp(valor: String, onFechar: () -> Unit, onEscolher: ((String) -> Unit)? = null, nome: String = "Data") {
    val hoje = remember { LocalDate.now(java.time.ZoneId.of("America/Sao_Paulo")) }
    var dia by remember { mutableStateOf(lerDataBr(valor) ?: hoje) }
    var mes by remember { mutableStateOf(YearMonth.from(dia)) }
    var digitando by remember { mutableStateOf(false) }
    var texto by remember { mutableStateOf("") }
    val cs = MaterialTheme.colorScheme
    fun ir(d: LocalDate) { dia = d; mes = YearMonth.from(d) }
    fun usar() {
        if (digitando && texto.isNotBlank()) { val d = lerDataBr(texto) ?: return; ir(d) }
        onEscolher?.invoke(dataBr(dia)); onFechar()
    }
    JanelaApp(
        onDismissRequest = onFechar,
        title = {
            val corT = com.bragro.mobile.ui.theme.cores().texto
            Row(verticalAlignment = Alignment.CenterVertically) {
                // v591 (mockup aprovado, item 14) -- o dia bem grande na faixa.
                Text("%02d".format(dia.dayOfMonth), fontSize = 38.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.5).sp)
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    val semana = listOf("segunda-feira", "terça-feira", "quarta-feira", "quinta-feira", "sexta-feira", "sábado", "domingo")[dia.dayOfWeek.value - 1]
                    Text(if (onEscolher == null) semana else nome, fontSize = 15.sp, lineHeight = 18.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2)
                    Text("${MESES_CAL[dia.monthValue - 1].lowercase()} de ${dia.year}", fontSize = 12.5.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                IconeAcao(TracoCampo.CalendarCheck, "Hoje", corT) { digitando = false; ir(hoje) }
                IconeAcao(Icons.Outlined.Edit, "Digitar a data", if (digitando) com.bragro.mobile.ui.theme.AmareloAtencao else corT) { texto = ""; digitando = !digitando }
                if (onEscolher != null) IconeAcao(Icons.Outlined.CheckCircle, "Usar esta data", corT) { usar() }
                IconeAcao(Icons.Outlined.Close, "Fechar", corT, onFechar)
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (digitando) {
                    val errada = texto.count { it.isDigit() } == 8 && lerDataBr(texto) == null
                    LinhaTextField(
                        value = texto,
                        onValueChange = { t ->
                            // As barras entram sozinhas: 26122026 vira 26/12/2026.
                            val n = t.filter { it.isDigit() }.take(8)
                            texto = if (t.length < texto.length) t else buildString { n.forEachIndexed { i, c -> if (i == 2 || i == 4) append('/'); append(c) } }
                            lerDataBr(texto)?.let { ir(it) }
                        },
                        label = { Text("Dia, mês e ano") },
                        singleLine = true, isError = errada,
                        supportingText = if (errada) ({ Text("Essa data não existe.") }) else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (onEscolher != null) usar() else digitando = false }),
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    )
                }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${MESES_CAL[mes.monthValue - 1]} de ${mes.year}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = cs.onSurface, modifier = Modifier.weight(1f))
                    IconeAcao(TracoCampo.ArrowLeft, "Mês anterior", cs.onSurface) { mes = mes.minusMonths(1) }
                    IconeAcao(TracoCampo.ArrowRight, "Próximo mês", cs.onSurface) { mes = mes.plusMonths(1) }
                }
                Row(Modifier.fillMaxWidth().height(32.dp), verticalAlignment = Alignment.CenterVertically) {
                    DIAS_CAL.forEach { d -> Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { androidx.compose.material3.Text(d, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = cs.onSurface) } }
                }
                // Domingo primeiro: DayOfWeek vai de 1 (segunda) a 7 (domingo).
                val vazios = mes.atDay(1).dayOfWeek.value % 7
                val total = mes.lengthOfMonth()
                for (semana in 0 until (vazios + total + 6) / 7) Row(Modifier.fillMaxWidth()) {
                    for (coluna in 0 until 7) {
                        val n = semana * 7 + coluna - vazios + 1
                        Box(Modifier.weight(1f).height(40.dp), contentAlignment = Alignment.Center) {
                            if (n in 1..total) {
                                val d = mes.atDay(n)
                                val escolhido = d == dia
                                val ehHoje = d == hoje
                                val cc = com.bragro.mobile.ui.theme.cores()
                                val forma = androidx.compose.foundation.shape.RoundedCornerShape(11.dp)
                                Box(
                                    Modifier.fillMaxWidth().height(37.dp).padding(horizontal = 2.dp).clip(forma)
                                        .background(if (escolhido) com.bragro.mobile.ui.theme.AmareloAtencao else cc.apoio)
                                        .then(if (ehHoje && !escolhido) Modifier.border(2.dp, com.bragro.mobile.ui.theme.AmareloAtencao, forma) else Modifier)
                                        .clickable(onClickLabel = dataBr(d)) { dia = d; digitando = false },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    androidx.compose.material3.Text("$n", fontSize = 14.sp, maxLines = 1, fontWeight = FontWeight.Bold, color = if (escolhido) com.bragro.mobile.ui.theme.LetraAmarelo else cs.onSurface)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
    )
}

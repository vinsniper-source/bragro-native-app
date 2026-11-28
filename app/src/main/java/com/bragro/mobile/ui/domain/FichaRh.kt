package com.bragro.mobile.ui.domain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bragro.mobile.data.model.ColumnConfig

/** v438 (mockup aprovado) -- ficha do colaborador do RH: identificação, vencimentos com status,
 * remuneração, descontos e líquido, benefícios e pagamento. Mesma ficha da plataforma. */
@Composable
fun FichaRhConteudo(r: Map<String, String?>, columns: List<ColumnConfig>) {
    val br = java.util.Locale("pt", "BR")
    fun num(k: String): Double = r[k]?.toDoubleOrNull() ?: 0.0
    fun brl(v: Double) = java.text.NumberFormat.getCurrencyInstance(br).format(v)
    fun rotulo(k: String) = (columns.firstOrNull { it.key == k }?.label ?: k).replace(Regex("\\s*\\(R\\$\\)"), "")
    fun data(k: String) = r[k]?.takeIf { it.isNotBlank() }?.let { isoDateToBr(isoDateOnly(it)) }
    val atencao = corAtencao()
    val ok = corSucesso()

    @Composable
    fun secao(t: String) = Text(t, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))

    @Composable
    fun linha(rotulo: String, valor: String, cor: Color = MaterialTheme.colorScheme.onSurface, forte: Boolean = false) {
        Row(Modifier.fillMaxWidth().padding(vertical = 1.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(rotulo, style = MaterialTheme.typography.bodySmall, fontWeight = if (forte) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f))
            Text(valor, style = MaterialTheme.typography.bodySmall, fontWeight = if (forte) FontWeight.Bold else FontWeight.SemiBold, color = cor, textAlign = TextAlign.End)
        }
    }
    fun corStatus(s: String?): Color = when {
        s == null -> Color.Unspecified
        Regex("VENCID|REGULARIZAR|A CONCEDER|PROX", RegexOption.IGNORE_CASE).containsMatchIn(s) -> atencao
        else -> ok
    }

    Column(Modifier.fillMaxWidth()) {
        secao("Identificação")
        data("nascimento")?.let { linha("Nascimento", it + (r["idade"]?.toDoubleOrNull()?.let { i -> " (${i.toInt()} anos)" } ?: "")) }
        data("admissao")?.let { linha("Admissão", it + (r["tempoCasaAnos"]?.toDoubleOrNull()?.let { t -> " (${"%.1f".format(br, t)} anos)" } ?: "")) }
        r["telefone"]?.takeIf { it.isNotBlank() }?.let { linha("Telefone", it) }

        secao("Vencimentos")
        listOf(Triple("Férias", "statusFerias", "vencFerias"), Triple("ASO", "statusAso", "vencAso"), Triple("CNH" + (r["catCnh"]?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""), "cnhStatus", "vencCnh")).forEach { (nome, st, venc) ->
            val s = r[st]?.takeIf { it.isNotBlank() }
            if (s != null || data(venc) != null) linha(nome, listOfNotNull(s?.let { exibirTexto(it) }, data(venc)).joinToString(" · "), corStatus(s))
        }

        secao("Remuneração")
        linha("Salário", brl(num("salario")))
        listOf("hExtras", "insalubridade", "periculosidade", "plr", "gratificacao", "adicionalNoturno", "adicTempoServico", "auxilioFuneral", "salarioFamilia", "ajudaDeCustoDiarias")
            .filter { num(it) != 0.0 }.forEach { linha(rotulo(it), brl(num(it))) }
        linha("Remuneração total", brl(num("remunTotal")), forte = true)

        secao("Descontos")
        val vt = if (num("valeTransporte") > 0) minOf(num("salario") * 0.06, num("valeTransporte")) else 0.0
        listOf("inss", "irrf", "pensaoAlimenticia", "contribSindicalAssist", "danosMultas").filter { num(it) != 0.0 }.forEach { linha(rotulo(it), brl(num(it))) }
        if (vt > 0) linha("Vale-transporte (6%)", brl(vt))
        if (num("descontoBeneficios") != 0.0) linha(rotulo("descontoBeneficios"), brl(num("descontoBeneficios")))
        if (num("adiantamento") != 0.0) linha(rotulo("adiantamento"), brl(num("adiantamento")))
        HorizontalDivider(Modifier.padding(vertical = 2.dp))
        linha("Líquido a pagar", brl(num("liquidoAPagar")), ok, forte = true)

        val beneficios = listOf("valeAlimentacao", "planoDeSaude", "planoOdontologico", "seguroDeVida", "valeTransporte", "abastecimento", "gympass", "fgts").filter { num(it) != 0.0 }
        if (beneficios.isNotEmpty()) {
            secao("Benefícios (pagos pela fazenda)")
            beneficios.forEach { linha(if (it == "fgts") "FGTS (depósito)" else rotulo(it), brl(num(it))) }
        }

        val pg = listOf("banco" to "Banco", "agConta" to "Ag/Conta", "pix" to "Pix").filter { !r[it.first].isNullOrBlank() }
        if (pg.isNotEmpty()) {
            secao("Pagamento")
            pg.forEach { (k, n) -> linha(n, if (k == "banco") exibirTexto(r[k]!!, true) else r[k]!!) }
        }
    }
}

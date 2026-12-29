package com.bragro.mobile.ui.domain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.sp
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

/** Linha da ficha: tom 0 = normal, 1 = atenção (laranja), 2 = ok (verde). */
data class LinhaFicha(val rotulo: String, val valor: String, val tom: Int = 0, val forte: Boolean = false, val divisor: Boolean = false, /** v452 -- campo sensível (👁). */ val campo: String? = null)

/** v438 (mockup aprovado) -- ficha do colaborador do RH: identificação, vencimentos com status,
 * remuneração, descontos e líquido, benefícios e pagamento. Mesma ficha da plataforma.
 * v441 -- os dados saem daqui para a tela e para a impressão/PDF (mesmo conteúdo). */
fun fichaRhSecoes(r: Map<String, String?>, columns: List<ColumnConfig>): List<Pair<String, List<LinhaFicha>>> {
    val br = java.util.Locale("pt", "BR")
    fun num(k: String): Double = r[k]?.toDoubleOrNull() ?: 0.0
    fun brl(v: Double) = java.text.NumberFormat.getCurrencyInstance(br).format(v)
    fun rotulo(k: String) = (columns.firstOrNull { it.key == k }?.label ?: k).replace(Regex("\\s*\\(R\\$\\)"), "")
    fun data(k: String) = r[k]?.takeIf { it.isNotBlank() }?.let { isoDateToBr(isoDateOnly(it)) }
    fun tomStatus(s: String?): Int = when {
        s == null -> 0
        Regex("VENCID|REGULARIZAR|A CONCEDER|PROX", RegexOption.IGNORE_CASE).containsMatchIn(s) -> 1
        else -> 2
    }
    val out = mutableListOf<Pair<String, List<LinhaFicha>>>()
    out += "Identificação" to buildList {
        data("nascimento")?.let { add(LinhaFicha("Nascimento", it + (r["idade"]?.toDoubleOrNull()?.let { i -> " (${i.toInt()} anos)" } ?: ""))) }
        data("admissao")?.let { add(LinhaFicha("Admissão", it + (r["tempoCasaAnos"]?.toDoubleOrNull()?.let { t -> " (${"%.1f".format(br, t)} anos)" } ?: ""))) }
        // v452 (mockup v453 aprovado, item 5) -- CPF mascarado; 👁 para quem tem permissão.
        r["cpf"]?.takeIf { it.isNotBlank() }?.let { add(LinhaFicha("CPF", it, campo = "cpf")) }
        r["telefone"]?.takeIf { it.isNotBlank() }?.let { add(LinhaFicha("Telefone", it)) }
    }
    out += "Vencimentos" to buildList {
        listOf(Triple("Férias", "statusFerias", "vencFerias"), Triple("ASO", "statusAso", "vencAso"), Triple("CNH" + (r["catCnh"]?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""), "cnhStatus", "vencCnh")).forEach { (nome, st, venc) ->
            val s = r[st]?.takeIf { it.isNotBlank() }
            if (s != null || data(venc) != null) add(LinhaFicha(nome, listOfNotNull(s?.let { exibirTexto(it) }, data(venc)).joinToString(" · "), tomStatus(s)))
        }
    }
    out += "Remuneração" to buildList {
        add(LinhaFicha("Salário", brl(num("salario"))))
        listOf("hExtras", "insalubridade", "periculosidade", "plr", "gratificacao", "adicionalNoturno", "adicTempoServico", "auxilioFuneral", "salarioFamilia", "ajudaDeCustoDiarias")
            .filter { num(it) != 0.0 }.forEach { add(LinhaFicha(rotulo(it), brl(num(it)))) }
        add(LinhaFicha("Remuneração total", brl(num("remunTotal")), forte = true))
    }
    out += "Descontos" to buildList {
        val vt = if (num("valeTransporte") > 0) minOf(num("salario") * 0.06, num("valeTransporte")) else 0.0
        listOf("inss", "irrf", "pensaoAlimenticia", "contribSindicalAssist", "danosMultas").filter { num(it) != 0.0 }.forEach { add(LinhaFicha(rotulo(it), brl(num(it)))) }
        if (vt > 0) add(LinhaFicha("Vale-transporte (6%)", brl(vt)))
        if (num("descontoBeneficios") != 0.0) add(LinhaFicha(rotulo("descontoBeneficios"), brl(num("descontoBeneficios"))))
        if (num("adiantamento") != 0.0) add(LinhaFicha(rotulo("adiantamento"), brl(num("adiantamento"))))
        add(LinhaFicha("Líquido a pagar", brl(num("liquidoAPagar")), 2, forte = true, divisor = true))
    }
    val beneficios = listOf("valeAlimentacao", "planoDeSaude", "planoOdontologico", "seguroDeVida", "valeTransporte", "abastecimento", "gympass", "fgts").filter { num(it) != 0.0 }
    if (beneficios.isNotEmpty()) out += "Benefícios (pagos pela fazenda)" to beneficios.map { LinhaFicha(if (it == "fgts") "FGTS (depósito)" else rotulo(it), brl(num(it))) }
    val pg = listOf("banco" to "Banco", "agConta" to "Ag/Conta", "pix" to "Pix").filter { !r[it.first].isNullOrBlank() }
    if (pg.isNotEmpty()) out += "Pagamento" to pg.map { (k, n) -> LinhaFicha(n, if (k == "banco") exibirTexto(r[k]!!, true) else r[k]!!, campo = if (k == "banco") null else k) }
    return out
}

@Composable
fun FichaRhConteudo(r: Map<String, String?>, columns: List<ColumnConfig>) {
    val atencao = corAtencao()
    val ok = corSucesso()
    Column(Modifier.fillMaxWidth()) {
        fichaRhSecoes(r, columns).forEach { (titulo, linhas) ->
            if (titulo == "Vencimentos" || linhas.isNotEmpty()) Text(titulo, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            // v586 (mockup aprovado, item 1) -- cada informação no seu bloco, duas por linha.
            linhas.chunked(2).forEach { par ->
                Row(Modifier.fillMaxWidth().padding(top = 8.dp).height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    par.forEach { l ->
                        val cor = when (l.tom) { 1 -> atencao; 2 -> ok; else -> MaterialTheme.colorScheme.onSurface }
                        androidx.compose.foundation.layout.Box(Modifier.weight(1f)) {
                            BlocoInterno(modifier = Modifier.fillMaxHeight(), recuo = 10.dp, espaco = 2.dp, tom = when (l.tom) { 1 -> 1; 2 -> 0; else -> -1 }) {
                                Text(l.rotulo, fontSize = 11.5.sp, lineHeight = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                val rid = r["id"]
                                if (l.campo != null && rid != null) RevelarSensivel("rh", rid, l.campo, l.valor, MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = cor))
                                else Text(l.valor, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, color = cor)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** v441 -- ficha em HTML para imprimir / salvar PDF (folha deitada, 3 colunas como na plataforma). */
fun fichaRhHtml(r: Map<String, String?>, columns: List<ColumnConfig>): String {
    fun esc(t: String) = t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    val secoes = fichaRhSecoes(r, columns).filter { it.second.isNotEmpty() }
    val colunas = listOf(
        secoes.filter { it.first in setOf("Identificação", "Vencimentos") },
        secoes.filter { it.first in setOf("Remuneração", "Descontos") },
        secoes.filter { it.first !in setOf("Identificação", "Vencimentos", "Remuneração", "Descontos") },
    )
    val corpo = colunas.joinToString("") { col ->
        "<div class='col'>" + col.joinToString("") { (t, ls) ->
            "<h3>${esc(t)}</h3>" + ls.joinToString("") { l ->
                val cls = listOfNotNull(if (l.forte) "forte" else null, if (l.divisor) "div" else null).joinToString(" ")
                val cor = when (l.tom) { 1 -> " style='color:#c96a12'"; 2 -> " style='color:#2f6f4f'"; else -> "" }
                "<div class='l $cls'><span>${esc(l.rotulo)}</span><b$cor>${esc(l.valor)}</b></div>"
            }
        } + "</div>"
    }
    val nome = exibirTexto(r["colaborador"].orEmpty(), true)
    val sub = listOfNotNull(r["funcao"]?.takeIf { it.isNotBlank() }?.let { exibirTexto(it) }, r["status"]?.takeIf { it.isNotBlank() }?.let { exibirTexto(it) }).joinToString(" · ")
    return """<!DOCTYPE html><html lang="pt-BR"><head><meta charset="utf-8"><title>Ficha RH - ${esc(nome)}</title><style>
      @page { size: landscape; margin: 12mm; }
      body { font-family: Arial, Helvetica, sans-serif; color: #111; margin: 0; }
      h1 { font-size: 20px; margin: 0 0 2px; } .sub { font-size: 12px; color: #555; margin-bottom: 14px; padding-bottom: 10px; border-bottom: 1px solid #ddd; }
      .grade { display: flex; gap: 32px; } .col { flex: 1; min-width: 0; }
      h3 { font-size: 12.5px; margin: 12px 0 4px; } .l { display: flex; justify-content: space-between; gap: 10px; font-size: 12px; padding: 2px 0; }
      .l b { font-weight: 600; text-align: right; } .forte, .forte b { font-weight: 700; } .div { border-top: 1px solid #ccc; margin-top: 4px; padding-top: 4px; }
      .rod { margin-top: 18px; font-size: 10px; color: #1E293B; }
    </style></head><body><h1>${esc(nome)}</h1><div class="sub">${esc(sub)}</div><div class="grade">$corpo</div>
    <div class="rod">BRAgro — gerado em ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale("pt", "BR")).format(java.util.Date())}</div></body></html>"""
}

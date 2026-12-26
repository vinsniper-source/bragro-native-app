package com.bragro.mobile.ui.domain

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Info
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import java.text.NumberFormat
import java.util.Locale

// Espelho de STATUS_LIKE_KEY / STATUS_TONE / statusTone() / ORIGEM_LABELS em
// data-table.tsx -- é um mecanismo 100% genérico (por TEXTO do valor, não por
// domainId), então funciona igual nos ~18 módulos sem exceção: qualquer
// coluna cujo nome bate com esse padrão vira um "badge" colorido em vez de
// texto simples, e qualquer valor reconhecido no dicionário abaixo ganha a
// cor correspondente (verde/amarelo/vermelho), igual ao site.
private val STATUS_LIKE_KEY = Regex("status|^acaoRh$|^confere$|^conferenNf$|^desvio$", RegexOption.IGNORE_CASE)

// Nao mais "private" -- reaproveitado por progressCellInfo/DomainProgressBar
// abaixo (mesmo pacote com.bragro.mobile.ui.domain, chamado de
// DomainListScreen.kt) pra colorir a barra de progresso com o mesmo criterio
// visual (verde/amarelo/vermelho) que StatusBadge ja usa pra badges de texto.
enum class Tone { GOOD, WARN, BAD }

private val STATUS_TONE: Map<String, Tone> = mapOf(
    "OK" to Tone.GOOD, "ATIVO" to Tone.GOOD, "EM DIA" to Tone.GOOD, "ATENDIDO" to Tone.GOOD, "PAGO" to Tone.GOOD,
    "RECEBIDO" to Tone.GOOD, "CONTROLADO" to Tone.GOOD, "DENTRO" to Tone.GOOD, "FINALIZADO" to Tone.GOOD, "VITALICIO" to Tone.GOOD,
    "LIBERADO" to Tone.GOOD,
    // "ENTREGUE" -- status de item (Romaneios/Controle Interno) sem cor
    // ainda (achado do usuário: "romaneios/controle interno, badges
    // coloridos" -- aparecia como texto simples sem fundo/cor).
    "ENTREGUE" to Tone.GOOD,
    // "APLICADO" -- status de Receituários (aplicação já realizada) --
    // mesmo motivo (achado do usuário: "receituários... falta destacar cor
    // fonte e fundo de palavras").
    "APLICADO" to Tone.GOOD,
    // "VALIDO" -- status de item de Controle Interno (EPI/documento ainda
    // dentro da validade) -- faltava no mapa, caía em texto simples sem cor
    // (achado do usuário: "controle interno... falta destacar cor fonte e
    // fundo de palavras").
    "VALIDO" to Tone.GOOD,
    "ANDAMENTO" to Tone.WARN, "PENDENTE" to Tone.WARN, "PARCIAL" to Tone.WARN, "PROX VENC" to Tone.WARN,
    "ATENCAO" to Tone.WARN, "EM ABERTO" to Tone.WARN, "ABERTO" to Tone.WARN, "MONITORANDO" to Tone.WARN, "EM CONTROLE" to Tone.WARN, "REAVALIAR" to Tone.WARN,
    "SEM ASO" to Tone.WARN, "SEM CNH" to Tone.WARN, "SEM SEGURO" to Tone.WARN, "SEM VENCIMENTO" to Tone.WARN, "SEM FRETE" to Tone.WARN,
    "AGUARDANDO APLICAÇÃO" to Tone.WARN, "EM CARÊNCIA" to Tone.WARN,
    // "REPOR" -- Controle Interno (item de EPI/estoque interno abaixo do
    // mínimo, precisa repor) -- mesmo motivo acima.
    "REPOR" to Tone.WARN,
    // "A CONCEDER" -- status de férias do RH (ainda não venceu, mas precisa
    // ser agendada) -- mesmo motivo acima, faltava no mapa.
    "A CONCEDER" to Tone.WARN,
    "ATRASADO" to Tone.BAD, "VENCIDO" to Tone.BAD, "REGULARIZAR" to Tone.BAD, "ACIMA" to Tone.BAD,
    "DESLIGADO" to Tone.BAD, "AFASTADO" to Tone.BAD, "CANCELADO" to Tone.BAD,
    // "SALDO NEGATIVO" -- Caixa Interno (saldo do dia ficou negativo) e
    // "VENCIDAS" -- férias do RH vencidas -- mesmo achado do usuário (badges
    // coloridos faltando em Caixa Interno/Controle Interno).
    "SALDO NEGATIVO" to Tone.BAD, "VENCIDAS" to Tone.BAD,
    // "BOM"/"REGULAR"/"RUIM" -- estado de conservação do Inventário (Ativos)
    // -- achado do usuário ("inventário, badges coloridos").
    "BOM" to Tone.GOOD, "REGULAR" to Tone.WARN, "RUIM" to Tone.BAD,
    // Origem do registro em Estoque (ver ORIGEM_LABELS abaixo) -- badge
    // verde só pra indicar "isto chegou sozinho de outro módulo".
    "PEDIDO" to Tone.GOOD, "FROTA" to Tone.GOOD, "SAFRA" to Tone.GOOD, "CONTROLE INTERNO" to Tone.GOOD,
    "NF-E" to Tone.GOOD, "EXTRATO BANCÁRIO" to Tone.GOOD, "SINCRONIZAÇÃO" to Tone.GOOD,
)

/** Traduz o código técnico gravado em EstoqueMovimento.origem (id do módulo
 * de origem, ex.: "frota") pro rótulo que o usuário reconhece -- mesmo mapa
 * de ORIGEM_LABELS em data-table.tsx. Um registro digitado manualmente em
 * Estoque não tem origem (fica "—"). */
private val ORIGEM_LABELS: Map<String, String> = mapOf(
    "manual" to "Manual",
    "pedidos" to "Pedido",
    "frota" to "Frota",
    "safra" to "Atividades",
    "controleinterno" to "Controle Interno",
    "nfe" to "NF-e",
    "bankimport" to "Extrato Bancário",
    "estoque_sync" to "Sincronização",
)

fun isStatusLikeColumn(key: String): Boolean = STATUS_LIKE_KEY.containsMatchIn(key)

private val ISO_DATE_PREFIX = Regex("^(\\d{4})-(\\d{2})-(\\d{2})")

/** Extrai só "AAAA-MM-DD" de um valor de data que pode chegar do servidor
 * como timestamp ISO completo com fuso ("2026-08-05T00:00:00.000Z") --
 * usado no formulário de edição (DomainFormScreen.kt), que antes mostrava
 * esse timestamp cru no campo (pedido do usuário: "as datas estão
 * incorretas junto com elas tem fuso horário"). Mesmo motivo do
 * displayValueFor() acima: extrai o prefixo direto da string, sem passar
 * por java.util.Date/fuso, pra nunca "voltar um dia". */
fun isoDateOnly(raw: String): String = ISO_DATE_PREFIX.find(raw)?.value ?: raw

private val BR_DATE = Regex("^(\\d{2})/(\\d{2})/(\\d{4})$")

/** Converte "AAAA-MM-DD" (formato que o servidor manda/espera) pro formato
 * brasileiro "DD/MM/AAAA" -- pedido do usuário ("dentro do botão de
 * adicionar novo registro as datas estão com padrão americano"): o campo
 * de data do formulário mostrava/pedia AAAA-MM-DD, que embora seja ISO (não
 * literalmente o padrão americano MM/DD/AAAA) tem a ordem ano-mês-dia que o
 * usuário não reconhece como o formato usado no Brasil. Devolve o texto
 * original se não bater no padrão esperado (nunca quebra em cima de um
 * valor vazio/inesperado). */
fun isoDateToBr(iso: String): String {
    if (iso.isBlank()) return iso
    val m = ISO_DATE_PREFIX.find(iso) ?: return iso
    val (y, mo, d) = m.destructured
    return "$d/$mo/$y"
}

/** Inverso de isoDateToBr() -- usado só na hora de montar o corpo enviado
 * pro servidor (save()), nunca durante a digitação (evita brigar com o
 * usuário no meio de uma data parcialmente digitada). Devolve o texto
 * original se ainda não estiver completo/no formato DD/MM/AAAA (o servidor
 * já validava e rejeitava datas malformadas antes disso existir, então não
 * piora nada deixar passar como está). */
fun brDateToIso(br: String): String {
    val m = BR_DATE.find(br.trim()) ?: return br
    val (d, mo, y) = m.destructured
    return "$y-$mo-$d"
}

/** Espelho de fmtValue() em data-table.tsx: colunas "origem" viram rótulo
 * amigável, colunas "date" viram dd/MM/yyyy (extraído direto da string ISO
 * -- sem passar por java.util.Date/fuso-horário, pra nunca "voltar um dia"
 * dependendo do fuso do aparelho, mesmo motivo do site usar getters UTC em
 * vez de toLocaleDateString) e colunas "number" (não-money) ganham o
 * separador de milhar/decimal pt-BR. "colType" só chega quando o chamador
 * tem o ColumnConfig à mão (StatusBadge não tem -- por isso é opcional e
 * default null, sem alterar esse outro uso). */
fun displayValueFor(key: String, rawValue: String, colType: String? = null): String {
    // v1.6.7 (mockup v108, item 7) -- ano sem ponto de milhar (2021, não 2.021).
    if (key.startsWith("ano", ignoreCase = true) && rawValue.trim().removeSuffix(".0").toIntOrNull()?.let { it in 1900..2200 } == true) {
        return rawValue.trim().removeSuffix(".0")
    }
    if (key == "origem") {
        ORIGEM_LABELS[rawValue.lowercase()]?.let { return it }
    }
    // v487 (mockup aprovado) -- tempo de casa em anos e meses ("12 anos e 2 meses"), em vez de 12,19.
    // v488 (mockup aprovado, item 12) -- variação de custo com sinal e "%".
    if (key == "variacaoCusto") {
        rawValue.replace(",", ".").toDoubleOrNull()?.let { v ->
            return (if (v > 0) "+" else if (v < 0) "−" else "") + NumberFormat.getNumberInstance(PT_BR_MONEY).apply { maximumFractionDigits = 1 }.format(kotlin.math.abs(v)) + "%"
        }
    }
    if (key == "tempoCasaAnos") {
        rawValue.replace(",", ".").toDoubleOrNull()?.let { t ->
            val meses = Math.round(t * 12).toInt()
            val a = meses / 12
            val m = meses % 12
            val ta = if (a == 1) "1 ano" else "$a anos"
            val tm = if (m == 1) "1 mês" else "$m meses"
            return when { a == 0 -> tm; m == 0 -> ta; else -> "$ta e $tm" }
        }
    }
    // "Conciliado"/"Pendente" em vez do literal true/false -- pedido do
    // usuário ("troque as palavras true e false no campo conciliar por
    // conciliado e pendente respectivamente"). Só o campo "conciliar"
    // (Financeiro, checkbox computado) -- outros checkboxes do app
    // continuam mostrando o valor cru/Sim-Não deles normalmente, essa troca
    // é só pro rótulo específico desse campo.
    if (key == "conciliar") {
        return if (rawValue == "true") "Conciliado" else "Pendente"
    }
    // Fallback GENÉRICO pra qualquer outro checkbox (Despesa Fixa, Entra na
    // Declaração, Devolução Emb. INPEV, Motorista Terceirizado, Melhor
    // Opção, Em Estoque etc.) -- bug real encontrado (usuário: "onde houver
    // ou true substitua o nome pelo que o campo corresponde"): apesar do
    // comentário antigo acima dizer que "outros checkboxes... continuam
    // mostrando Sim/Não normalmente", não existia NENHUM código fazendo essa
    // troca -- RecordFieldLine (DomainListScreen.kt) e o resto do app
    // chamavam displayValueFor pra TODO campo, inclusive checkbox, que caía
    // direto no "return rawValue" no fim da função e mostrava o literal
    // "true"/"false". Mesmo comportamento genérico que o site já tinha
    // (fmtValue/fmtComputed em data-table.tsx/record-form.tsx: "typeof v ===
    // boolean ? Sim : Não").
    if (colType == "checkbox") {
        return if (rawValue == "true") "Sim" else "Não"
    }
    if (colType == "date") {
        ISO_DATE_PREFIX.find(rawValue)?.let { m ->
            val (y, mo, d) = m.destructured
            return "$d/$mo/$y"
        }
    }
    if (colType == "number") {
        rawValue.toDoubleOrNull()?.let { n ->
            return NumberFormat.getNumberInstance(PT_BR_MONEY).apply { maximumFractionDigits = 2 }.format(n)
        }
    }
    // v1.6.59 (site v293/v294) -- MAIÚSCULO só na exibição vira iniciais
    // maiúsculas; status continua cru (StatusBadge compara o texto).
    if (STATUS_LIKE_KEY.containsMatchIn(key)) return rawValue
    return exibirTexto(rawValue, ehCampoProprio(key))
}

private val PT_BR_MONEY = Locale("pt", "BR")

/** Formata um valor monetário sincronizado (sempre chega como número puro do
 * servidor, ex.: "1234.56") como "R$ 1.234,56" -- usada em TODOS os lugares
 * que mostram uma coluna "money" (evita cada tela reinventar a formatação
 * na mão, que era a causa do "R$" aparecer duas vezes quando o valor bruto
 * já vinha com algum "R$"/espaço embutido). Também tolera valores digitados
 * com vírgula ou já contendo "R$" -- limpa tudo antes de reformatar do zero,
 * então nunca duplica o símbolo, não importa a origem do texto. */
fun formatMoneyValue(rawValue: String): String {
    val stripped = rawValue.replace("R$", "", ignoreCase = true).trim()
    // O servidor manda Decimal.toString() puro (ex.: "1234.56", ponto como
    // decimal, SEM separador de milhar) -- só quando o texto já tem vírgula
    // (alguem digitou/colou no formato pt-BR, ex.: "1.234,56") é que o ponto
    // vira separador de milhar a remover; sem vírgula, o ponto já É o
    // decimal e não pode ser removido (senão "1234.56" viraria "123456").
    val normalized = if (stripped.contains(",")) stripped.replace(".", "").replace(",", ".") else stripped
    val n = normalized.toDoubleOrNull()
    return if (n == null) rawValue else com.bragro.mobile.ui.i18n.MoedaApp.formatar(n)
}

private val VENC_KEY = Regex("^(vcto|vencimento|prazo|dataVencimento)", RegexOption.IGNORE_CASE)
private val PAGO_RE = Regex("PAG|RECEB|CONCLU|FINALIZ|ENTREGUE|CANCEL|OK", RegexOption.IGNORE_CASE)

/** v584 -- conta paga/concluída: a data que já passou não é problema, então fica sem cor. */
fun prazoResolvido(key: String, status: String?): Boolean = VENC_KEY.containsMatchIn(key) && status != null && PAGO_RE.containsMatchIn(status)

/** Vencimento ja passado em lancamento nao concluido -> fonte vermelha
 * (espelha overdueDateClass em data-table.tsx). So destaca o relevante. */
fun isVencidoCampo(key: String, value: String?, status: String?): Boolean {
    if (!VENC_KEY.containsMatchIn(key) || value.isNullOrBlank()) return false
    if (status != null && PAGO_RE.containsMatchIn(status)) return false
    val ms = isoDateMillis(value) ?: return false
    val hoje = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis
    return ms < hoje
}

fun statusTone(raw: String): Tone? {
    val v = raw.trim().uppercase()
    if (v.isEmpty() || v == "—") return null
    STATUS_TONE[v]?.let { return it }
    if (v.startsWith("⚠") || v.contains("VERIFICAR")) return Tone.BAD
    return statusToneHeuristic(v)
}

private val BAD_RE = Regex("(ATRAS|VENCID|CANCEL|NEGAT|RUIM|ERRO|FALH|REJEIT|BLOQUE|INATIV|PERDID|DEVEND|INADIMPL|EXCED|ACIMA|DESLIG|AFASTAD|RECUS|NEGAD|FALT)")
private val WARN_RE = Regex("(PEND|ANDAMENT|ABERTO|AGUARD|PARCIAL|ANALISE|ANÁLISE|REPOR|ATEN|MONITOR|REAVAL|SEM |PROX|PRÓX|CARÊNC|CARENC|BAIXO|REGULAR|RASCUNHO|PLANEJ|EM )")

/** Valor fora do dicionario: classifica por palavra-chave e, se nada bater,
 * cai em GOOD (nunca deixa um status sem fundo/cor). Espelha o site. */
private fun statusToneHeuristic(v: String): Tone = when {
    BAD_RE.containsMatchIn(v) -> Tone.BAD
    WARN_RE.containsMatchIn(v) -> Tone.WARN
    else -> Tone.GOOD
}

/** Pill colorido (verde/amarelo/vermelho) pra colunas "status-like" -- mesmo
 * critério visual do StatusCell do site. Cai em texto simples (sem pill)
 * quando o valor não é reconhecido, exatamente como no site. */
@Composable
fun StatusBadge(rawValue: String) {
    val displayValue = displayValueFor("status", rawValue)
    val tone = statusTone(displayValue)
    if (tone == null) {
        Text(displayValue, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        return
    }
    val (bg, fg) = when (tone) {
        Tone.GOOD -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) to MaterialTheme.colorScheme.primary
        // Antes fixo (Color(0xFFF2C037) alpha 0.20 / Color(0xFF8A6D00)) --
        // pedido do usuário ("coloque as cores das fontes preto/branco modo
        // claro/escuro"): esse par não mudava entre temas, e no Escuro o
        // amarelo em 20% de alpha sobre o fundo quase-preto produzia um tom
        // amarronzado onde o texto marrom-escuro ficava com contraste
        // baixo. secondaryContainer/onSecondaryContainer já são o par
        // "amarelo suave" do Material3 CORRETO por tema (claro: bg claro/fg
        // escuro; escuro: bg oliva/fg amarelo claro, ver Theme.kt).
        Tone.WARN -> MaterialTheme.colorScheme.secondaryContainer to corStatus(1)
        Tone.BAD -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f) to corStatus(2)
    }
    // v1.6.5 (mockup v106, item 1) -- o ⚠️ colorido vira um triângulo de
    // traço fino na mesma cor do texto (ícone minimalista).
    val aviso = AVISO_RE.containsMatchIn(displayValue)
    // v1.6.7 (mockup v108, item 7) -- sem abreviação na etiqueta.
    val texto = (if (aviso) displayValue.replace(AVISO_RE, "") else displayValue).let { if (it.trim().equals("PROX VENC", ignoreCase = true)) "VENCE EM BREVE" else it }.replace("ORCAMENT", "ORÇAMENT")
    // v1.6.59 (site v291) -- só a palavra colorida, sem círculo/fundo,
    // numa linha, com só a 1ª letra maiúscula.
    androidx.compose.foundation.layout.Row(
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        // v491 (plataforma v536) -- status vira ícone: verde ok, amarelo pendente,
        // laranja atenção (nunca vermelho/azul), seguido da palavra na mesma cor.
        IconeStatus(when (tone) { Tone.GOOD -> 0; Tone.WARN -> 1; Tone.BAD -> 2 }, Modifier.padding(end = 4.dp), 14.dp)
        // v1.6.9 (mockup v110, item 1) -- nunca corta: se não couber, a
        // letra diminui até a etiqueta caber inteira numa linha.
        val base = MaterialTheme.typography.labelMedium
        val escala = androidx.compose.runtime.remember(texto) { androidx.compose.runtime.mutableFloatStateOf(1f) }
        Text(
            texto.trim().lowercase(Locale("pt", "BR")).replaceFirstChar { it.titlecase(Locale("pt", "BR")) }.replace(Regex("\\bnf\\b", RegexOption.IGNORE_CASE), "NF"),
            style = base.copy(fontSize = base.fontSize * escala.floatValue, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
            color = fg,
            maxLines = 1,
            softWrap = false,
            onTextLayout = { r -> if (r.didOverflowWidth && escala.floatValue > 0.6f) escala.floatValue = escala.floatValue * 0.9f },
        )
    }
}

private val AVISO_RE = Regex("^\\s*⚠\uFE0F?\\s*")

/** v1.6.4 (mockup v105, item 4) -- nome curto da etiqueta (RH: Férias/ASO/CNH/Ação RH). */
fun rotuloEtiqueta(key: String, label: String): String? = when (key) {
    "status" -> null
    "statusFerias" -> "Férias"
    "statusAso" -> "ASO"
    "cnhStatus" -> "CNH"
    "acaoRh" -> "Ação RH"
    else -> label.replace(Regex("^Status\\s+(d[aeo]s?\\s+)?", RegexOption.IGNORE_CASE), "").replace(Regex("\\s*\\(.*\\)$"), "").ifBlank { null }
}

// Destaque genérico por TIPO de campo (espelho de highlightFor/HighlightCell em
// data-table.tsx, padrão aprovado "imagem 2"): azul = categoria/tipo/fazenda...,
// verde = totais/preço, âmbar = prazo, verde/vermelho = índice. Retorna true
// se desenhou; false deixa o chamador usar o texto simples de sempre.
private val INFO_KEY_RE = Regex("^(categoria|tipo|operacao|fazenda|cultura|local|safra|especie|grupo|setor|talhao|finalidade|destino|cultivar|variedade)", RegexOption.IGNORE_CASE)
private val TOTAL_KEY_RE = Regex("total|bruto|liquido", RegexOption.IGNORE_CASE)
private val PRAZO_KEY_RE = Regex("^prazo(Entrega)?(Dias)?$", RegexOption.IGNORE_CASE)

@Composable
fun FieldHighlight(
    key: String,
    type: String,
    money: Boolean,
    displayValue: String,
    rawValue: String,
): Boolean {
    if (displayValue.isBlank() || displayValue == "—") return false
    val cs = MaterialTheme.colorScheme
    val good = cs.primary.copy(alpha = 0.15f) to cs.primary
    // v99 -- Local/Operação/Cultura/Safra em cor normal (azul parecia link), igual ao site.
    val info = cs.onSurface.copy(alpha = 0.08f) to cs.onSurface
    val warn = cs.secondaryContainer to cs.onSecondaryContainer
    val bad = cs.error.copy(alpha = 0.15f) to cs.error
    val neutral = cs.onSurface.copy(alpha = 0.08f) to cs.onSurfaceVariant

    if (type == "checkbox") {
        val sim = rawValue == "true" || rawValue.equals("Sim", ignoreCase = true)
        val (bg, fg) = if (sim) good else neutral
        FieldPill(if (sim) "Sim" else "Não", bg, fg)
        return true
    }
    if (key.startsWith("indice", ignoreCase = true)) {
        val n = rawValue.replace(",", ".").toDoubleOrNull() ?: return false
        val (_, fg) = if (n <= 1.0) good else warn
        FieldPill(displayValue, bg = Color.Transparent, fg = fg)
        return true
    }
    if (money) {
        if (TOTAL_KEY_RE.containsMatchIn(key)) {
            Text(
                displayValue,
                style = MaterialTheme.typography.bodySmall,
                color = good.second,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            )
        } else {
            Text(displayValue, style = MaterialTheme.typography.bodySmall, color = good.second, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        }
        return true
    }
    if (PRAZO_KEY_RE.matches(key) && type == "number") {
        val (bg, fg) = warn
        FieldPill("$displayValue dias", bg, fg)
        return true
    }
    if (type == "select" && INFO_KEY_RE.containsMatchIn(key)) {
        val (bg, fg) = info
        FieldPill(displayValue, bg, fg)
        return true
    }
    return false
}

@Composable
@Suppress("UNUSED_PARAMETER")
private fun FieldPill(text: String, bg: Color, fg: Color) {
    // Só o destaque mais relevante (valor total) tem fundo; os demais ficam só
    // com a cor da fonte (pedido do usuário).
    Text(
        semQuebra(text),
        style = MaterialTheme.typography.bodySmall,
        color = fg,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
    )
}

/** Pill colorido pro campo "Operação" do Financeiro (COMPRA/VENDA/PAGAMENTO
 * etc.) -- mesmo criterio de isReceitaOp ja usado pra colorir Bruto/Liquido
 * (ver FinanceiroViewLogic.kt), so que aqui destaca a propria Operacao com um
 * fundo, nao so o numero. Espelha OperacaoCell em data-table.tsx (site).
 * Pedido do usuario: "destacar as operacoes com fundos coloridos... procure
 * onde mais e relevante". */
@Composable
fun OperacaoBadge(value: String, isReceita: Boolean) {
    if (value.isBlank() || value == "—") {
        Text(value, style = MaterialTheme.typography.bodyMedium)
        return
    }
    // Neutro (preto/branco) -- pedido do usuário: "fontes preto e branco,
    // apenas os status com cores".
    // v1.6.59 (site v290) -- sem fundo colorido.
    val fg = MaterialTheme.colorScheme.onSurface
    Text(
        exibirTexto(value),
        style = MaterialTheme.typography.labelMedium,
        color = fg,
    )
}

/** Pill colorido pro campo "Avaliação" de Cotações de Fornecedores -- pedido
 * do usuário ("imagem 1 ... não há fontes coloridas e fundo nos blocos",
 * esclarecido depois: "Badges de Avaliação/Melhor Opção"). O valor real vem
 * de recomputeCotacaoGroup (cotacoes.ts, site): "MELHOR CUSTO-BENEFÍCIO" ou
 * "Única cotação" pra proposta vencedora do grupo (verde), "+X% vs. melhor
 * opção" pras demais (âmbar, só indica "não é a mais vantajosa", não um
 * erro). Cai em texto simples pra valor vazio/não reconhecido. */
@Composable
fun CotacaoAvaliacaoBadge(rawValue: String) {
    if (rawValue.isBlank() || rawValue == "—") {
        Text(rawValue, style = MaterialTheme.typography.bodyMedium)
        return
    }
    // v99 -- "MENOR PREÇO · R$ 3,00 mais barato (−21%) · entrega 30 dias mais lenta":
    // etiqueta verde + detalhe; demais propostas em laranja só com o detalhe.
    val partes = rawValue.split(" · ")
    val etiqueta = partes.first().takeIf { Regex("^(MELHOR CUSTO|MENOR PREÇO|Única cotação)", RegexOption.IGNORE_CASE).containsMatchIn(it) }
    if (etiqueta != null) {
        val verde = MaterialTheme.colorScheme.primary
        androidx.compose.foundation.layout.Column {
            Text(
                etiqueta, style = MaterialTheme.typography.labelSmall, color = verde, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                // v275 -- sem fundo colorido.
            )
            val detalhe = if (etiqueta.startsWith("MELHOR", ignoreCase = true)) "preço + prazo de entrega" else partes.drop(1).joinToString(" · ")
            if (detalhe.isNotBlank()) Text(detalhe, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    val tone = Tone.BAD
    val (bg, fg) = when (tone) {
        Tone.GOOD -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) to MaterialTheme.colorScheme.primary
        Tone.WARN -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        Tone.BAD -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f) to MaterialTheme.colorScheme.error
    }
    FieldPill(rawValue, bg, fg)
}

/** Pill colorido pro campo "Melhor Opção" (checkbox) de Cotações de
 * Fornecedores -- mesmo pedido do usuário acima. "Sim" (a proposta vencedora
 * do grupo) em verde, "Não" em âmbar (não é a melhor, mas não é um erro). */
@Composable
fun CotacaoMelhorOpcaoBadge(rawValue: String) {
    val isSim = rawValue == "true" || rawValue.equals("Sim", ignoreCase = true)
    val (bg, fg) = if (isSim) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) to MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f) to MaterialTheme.colorScheme.onSurfaceVariant
    }
    FieldPill(if (isSim) "Sim" else "Não", bg, fg)
}

// Espelho de progressCellInfo() em data-table.tsx (site) -- pedido do
// usuario ("a barra de progresso deve ser aplicada em modulos que envolvem
// metas, limites, etapas continuas ou consumo de recursos", depois "sim"
// pra replicar no app nativo). Mesmo criterio: dominio+coluna especificos,
// tudo calculado em cima de campos que ja chegam do servidor (colhido/
// entregue/areaRealizada/areaPlanejada/custoRealizado/custoOrcado/valorR/
// valorPago/entrada/proxRevisao) -- NENHUM calculo novo/duplicado, so
// leitura + razao simples, exatamente como no site.
enum class BarTone { GOOD, WARN, BAD, NEUTRAL }

data class DomainProgressInfo(val value: Double, val barTone: BarTone, val label: String? = null)

private fun toneToBar(tone: Tone?): BarTone = when (tone) {
    Tone.GOOD -> BarTone.GOOD
    Tone.WARN -> BarTone.WARN
    Tone.BAD -> BarTone.BAD
    null -> BarTone.NEUTRAL
}

// Mesmo criterio ja usado no bloco "% do orcado ja gasto" de Analises
// (site, analises-client.tsx) -- Custo Orcado (Planejamento de Safra),
// Contratos (Valor Pago) e Frota (dias ate a proxima revisao) reaproveitam
// este mesmo threshold.
private fun budgetBarTone(pct: Double): BarTone = when {
    pct >= 100 -> BarTone.BAD
    pct >= 80 -> BarTone.WARN
    else -> BarTone.GOOD
}

// Mesmo criterio ja usado na barra de Area Total x Parcial de Operacoes
// (OperacoesScreen.kt) -- reaproveitado aqui pra Area Realizada x Planejada.
private fun areaBarTone(pct: Double): BarTone = when {
    pct > 100 -> BarTone.BAD
    pct >= 90 -> BarTone.WARN
    else -> BarTone.NEUTRAL
}

private fun fmtNum1(v: Double): String =
    NumberFormat.getNumberInstance(PT_BR_MONEY).apply { maximumFractionDigits = 2 }.format(v)

/** Extrai millis (UTC, meia-noite) de uma data ISO -- mesmo prefixo usado em
 * ISO_DATE_PREFIX/isoDateOnly acima, so que convertido pra epoch millis (pra
 * calcular "dias desde a Entrada" da barra de revisao de Frota). */
private fun isoDateMillis(raw: String): Long? {
    val m = ISO_DATE_PREFIX.find(raw) ?: return null
    val (y, mo, d) = m.destructured
    val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    cal.clear()
    cal.set(y.toInt(), mo.toInt() - 1, d.toInt())
    return cal.timeInMillis
}

/** Retorna os dados pra renderizar uma barra de progresso neste campo
 * (dominio+coluna especificos), ou null quando esta celula nao e uma delas
 * (RecordFieldLine continua com a renderizacao normal, sem mudanca nenhuma).
 * "record" e o Map<String, String?> cru que ja chega do servidor (mesmo
 * formato usado no resto do app, ver DomainListViewModel.records). */
fun domainProgressCellInfo(domainId: String, key: String, record: Map<String, String?>): DomainProgressInfo? {
    fun num(k: String): Double? = record[k]?.toDoubleOrNull()

    if (domainId == "colheita" && key == "colhido") {
        val value = num("colhido") ?: return null
        // v486 (mockup aprovado, item 16) -- acima do planejado em verde, abaixo em laranja; a barra
        // para em 100% e o rótulo mostra quanto passou ou faltou (kg).
        val dif = (num("colhida") ?: 0.0) - (num("qtd") ?: 0.0)
        val kg = NumberFormat.getNumberInstance(PT_BR_MONEY).apply { maximumFractionDigits = 0 }.format(kotlin.math.abs(dif))
        val rotulo = "${Math.round(value)}%" + when {
            num("qtd") == null || dif == 0.0 -> ""
            dif > 0 -> " · +$kg acima do planejado"
            else -> " · −$kg abaixo do planejado"
        }
        return DomainProgressInfo(value, if (value >= 100) BarTone.GOOD else BarTone.BAD, label = rotulo)
    }
    if (domainId == "pedidos" && key == "entregue") {
        val value = num("entregue") ?: return null
        return DomainProgressInfo(value, toneToBar(statusTone(record["status"] ?: "")))
    }
    if (domainId == "planejamentosafra" && key == "areaRealizada") {
        val planejada = num("areaPlanejada")
        if (planejada == null || planejada == 0.0) return null
        val realizada = num("areaRealizada") ?: 0.0
        val value = (realizada / planejada) * 100
        // v488 (mockup aprovado, item 12) -- verde até 100%, laranja acima.
        return DomainProgressInfo(value, if (value <= 100.0001) BarTone.GOOD else BarTone.BAD, label = "${fmtNum1(realizada)}/${fmtNum1(planejada)} ha · ${Math.round(value)}%")
    }
    if (domainId == "planejamentosafra" && key == "custoRealizado") {
        val orcado = num("custoOrcado")
        if (orcado == null || orcado == 0.0) return null
        val realizado = num("custoRealizado") ?: 0.0
        val value = (realizado / orcado) * 100
        // v470 (mockup v499, item 4) -- mostra o valor em R$ e o % do orçado (antes só o %).
        val brl = com.bragro.mobile.ui.i18n.MoedaApp.formatar(realizado)
        // v488 (mockup aprovado, item 12) -- verde até 100% do orçado, laranja acima (antes 100% já ficava laranja).
        return DomainProgressInfo(value, if (value <= 100.0001) BarTone.GOOD else BarTone.BAD, label = "$brl · ${Math.round(value)}% do orçado")
    }
    if (domainId == "contratos" && key == "valorPago") {
        val total = num("valorR")
        if (total == null || total == 0.0) return null
        val pago = num("valorPago") ?: 0.0
        val value = (pago / total) * 100
        // v1.6.4 (mockup v105, item 3) -- mostra o valor em R$ junto da %.
        val brl = com.bragro.mobile.ui.i18n.MoedaApp.formatar(pago)
        return DomainProgressInfo(value, budgetBarTone(value), label = "$brl · ${Math.round(value)}%")
    }
    if (domainId == "frota" && key == "proxRevisao") {
        val entradaRaw = record["entrada"] ?: return null
        val entradaMs = isoDateMillis(entradaRaw) ?: return null
        val dias = (System.currentTimeMillis() - entradaMs) / 86400000.0
        val value = (dias / 180.0) * 100
        // Mantem a data da proxima revisao visivel no label (mesmo motivo do
        // site: a barra so acrescenta "quanto da janela ja passou", nao
        // deveria fazer a data sumir da celula). "faltam Nd"/"atrasada Nd"
        // acrescentado a pedido do usuario ("coloque na barra de progresso
        // quantos dias faltam para proxima revisao") -- mesmo calculo do
        // site (data-table.tsx), contando a partir de HOJE ate proxRevisao.
        val proxRevisaoRaw = record["proxRevisao"]
        val proxRevisaoMs = proxRevisaoRaw?.let { isoDateMillis(it) }
        val label = proxRevisaoRaw?.let {
            val dataFmt = isoDateToBr(isoDateOnly(it))
            val diasRestantes = proxRevisaoMs?.let { ms -> Math.round((ms - System.currentTimeMillis()) / 86400000.0) }
            if (diasRestantes != null) {
                val restante = if (diasRestantes >= 0) "faltam ${diasRestantes}d" else "atrasada ${-diasRestantes}d"
                "$dataFmt — $restante"
            } else dataFmt
        }
        return DomainProgressInfo(value, budgetBarTone(value), label = label)
    }
    return null
}

/** Barra de progresso dentro de um card de registro (RecordFieldLine) --
 * mesmo "Rótulo: valor" das outras linhas, so que com uma barrinha embaixo
 * em vez de so texto. Cores seguem BarTone (GOOD=primary, WARN=tertiary,
 * BAD=error, NEUTRAL=secondary), mesmo padrao ja usado em
 * OperacaoProgressBar/AreaProgressBar (OperacoesScreen.kt). */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DomainProgressCell(colLabel: String, info: DomainProgressInfo) {
    val fracao = (info.value / 100.0).coerceIn(0.0, 1.0).toFloat()
    val cor = when (info.barTone) {
        BarTone.GOOD -> progressGreen()
        // v1.6.5 (mockup v106b, item 4) -- sem azul: verde / amarelo / laranja.
        BarTone.WARN -> MaterialTheme.colorScheme.secondary
        BarTone.BAD -> corAtencao() // v486 -- laranja (regra: laranja no lugar de vermelho)
        BarTone.NEUTRAL -> progressGreen()
    }
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        // v580 (mockup aprovado) -- nome à esquerda e valor colorido à direita, na margem.
        LinhaValor(colLabel.replace(Regex("\\s*\\(.*\\)$"), ""), info.label ?: "${Math.round(info.value)}%", cor = cor, tamanho = 12.5f)
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(3.dp)),
        ) {
            Box(modifier = Modifier.fillMaxWidth(fracao).height(5.dp).background(cor, RoundedCornerShape(3.dp)))
        }
    }
}


/** Verde das barras de progresso -- no modo escuro usa um verde mais fechado
 * (0xFF2F6B4A), pedido do usuário ("troque a tonalidade do verde no modo
 * escuro da barra de progresso"). Espelha .dark .progress-fill (globals.css). */
@Composable
fun progressGreen(): androidx.compose.ui.graphics.Color {
    val cs = MaterialTheme.colorScheme
    return if (cs.background.luminance() < 0.5f) androidx.compose.ui.graphics.Color(0xFF2F6B4A) else cs.primary
}


/** v491 (plataforma v536) -- cor de status do app: 0 verde (ok/automático), 1 amarelo
 * (pendente/atenção leve), 2 laranja (falta/atenção), outro = neutro (preto/branco). */
@Composable
fun corStatus(tom: Int): Color {
    val cs = MaterialTheme.colorScheme
    val dark = cs.background.luminance() < 0.5f
    return when (tom) {
        0 -> cs.primary
        1 -> if (dark) Color(0xFFE2C35A) else Color(0xFFB8860B)
        2 -> if (dark) Color(0xFFF0A05A) else Color(0xFFD9822B)
        else -> cs.onSurface
    }
}

/** v491 (plataforma v536) -- ícone de status: ✓ em círculo verde, relógio amarelo,
 * triângulo laranja; outro tom = círculo-info neutro. */
@Composable
fun IconeStatus(tom: Int, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 18.dp, descricao: String? = null) {
    val icone = when (tom) {
        0 -> androidx.compose.material.icons.Icons.Outlined.CheckCircle
        1 -> androidx.compose.material.icons.Icons.Outlined.Schedule
        2 -> androidx.compose.material.icons.Icons.Outlined.WarningAmber
        else -> androidx.compose.material.icons.Icons.Outlined.Info
    }
    com.bragro.mobile.ui.theme.IconeForte(icone, contentDescription = descricao, tint = corStatus(tom), modifier = modifier.size(size))
}

package com.bragro.mobile.ui.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/*
 * v584 (mockup aprovado, item 5, regra geral) -- cor do valor em todos os blocos e janelas
 * (nunca nas listas suspensas): 0 verde = certo, 1 amarelo = atenção, 2 laranja = problema,
 * null = sem cor. Sem Compose aqui, para poder testar (TomDoValorTest.kt).
 */

private val PALAVRAS_OK = Regex("^(finalizad|conclu|pag[oa]$|pag[oa] |recebid|quitad|ativ[oa]$|v[aá]lid|vital[ií]ci|registrad|atendid|entregue|em dia|ok$|conferid|autorizad|emitid|lucro|dentro|em pastejo|irrigando|melhor|aprovad|sim$|controlad|liberad|aplicad|concedid|em estoque|conciliad|apto$)", RegexOption.IGNORE_CASE)
private val PALAVRAS_LEMBRETE = Regex("^(sem leitura|leitura pendente|pendente|aguardando|em aberto|abert[oa]$|a pagar|a receber|a vencer|a conceder|vence |vencendo|em car[eê]ncia|repor|reavaliar|em andamento|andamento|em controle|monitorando|programad|parcial|sem frete|sem nota|sem cnh|sem aso|sem data|prox|próx)", RegexOption.IGNORE_CASE)
private val PALAVRAS_ATENCAO = Regex("^(vencid|atrasad|falta|cr[ií]tic|cancelad|preju[ií]zo|acima|abaixo do m[ií]nimo|estour|sem seguro|parad[oa]|rejeitad|negativ|saldo negativo|no n[ií]vel de controle|aplicar)", RegexOption.IGNORE_CASE)
private val NOMES_DESTAQUE = Regex("^(gmd|ganho|taxa de lota|consumo|colhid|[aá]rea|entregue|l[ií]quido|peso l[ií]quido|produtiv|lota[cç]|valor( total)?( \\(r\\$\\))?$|total( geral)?$)", RegexOption.IGNORE_CASE)
private val NOMES_PRAZO = Regex("^(venc|vence|validade|reavalia|prazo de entrega)", RegexOption.IGNORE_CASE)
private val NOMES_DIAS = Regex("^dias para ", RegexOption.IGNORE_CASE)
private val DATA_BR = Regex("^(\\d{2})/(\\d{2})/(\\d{4})$")
private val DATA_ISO = Regex("^(\\d{4})-(\\d{2})-(\\d{2})")

private fun dataDoValor(v: String): LocalDate? = runCatching {
    DATA_BR.find(v)?.destructured?.let { (d, m, a) -> LocalDate.of(a.toInt(), m.toInt(), d.toInt()) }
        ?: DATA_ISO.find(v)?.destructured?.let { (a, m, d) -> LocalDate.of(a.toInt(), m.toInt(), d.toInt()) }
}.getOrNull()

/** "R$ 1.234,50", "33 °C" ou "9,2 km/h" -> número; texto sem número na frente = null. */
internal fun numeroDoValor(v: String): Double? {
    val t = Regex("^(?:R\\$ ?)?([-−]?[\\d.]*\\d(?:,\\d+)?)(?:[^\\d]*)$").find(v.replace('\u00A0', ' ').trim())?.groupValues?.get(1) ?: return null
    val limpo = t.replace('−', '-')
    // Com vírgula, o ponto é de milhar; sem vírgula, "1.234" também é milhar e "33.5" é decimal.
    return (if (limpo.contains(',') || Regex("^-?\\d{1,3}(\\.\\d{3})+$").matches(limpo)) limpo.replace(".", "").replace(',', '.') else limpo).toDoubleOrNull()
}

/** v585 -- umidade do ar (Clima): abaixo de 30% não se aplica defensivo. */
fun tomDaUmidadeDoAr(valor: String): Int? = numeroDoValor(valor)?.let { if (it < 30) 2 else if (it <= 50) 1 else 0 }

private val SEM_DESTAQUE = Regex("^(lan[cç]amentos|o\\.s|n[uú]mero|n[ºo°]|safra|idade|lote|placa|doc|telefone|cpf|cnpj|ano|parcela|m[eê]s|talh|ponto|c[oó]digo|ag/|pix|ca$|km|hor[ií]m|entidades|latitude|longitude|tamanho)", RegexOption.IGNORE_CASE)

/** v585 (regra geral) -- bloco em que nenhum valor ganhou cor: o primeiro número que importa fica verde. */
fun indiceDestaque(pares: List<Pair<String, String>>): Int {
    if (pares.any { (n, v) -> tomDoValor(n, v) != null }) return -1
    return pares.indexOfFirst { (n, v) -> !SEM_DESTAQUE.containsMatchIn(n.trim()) && dataDoValor(v.trim()) == null && (numeroDoValor(v) ?: 0.0) > 0 }
}

/** v585 -- situação do dia (Clima não tem coluna de status): texto e tom. */
fun situacaoDoClima(tempMin: Double?, tempMax: Double?): Pair<String, Int>? = when {
    tempMin == null && tempMax == null -> null
    tempMin != null && tempMin <= 3 -> "Risco de geada" to 2
    tempMax != null && tempMax >= 33 -> "Calor forte" to 2
    tempMax != null && tempMax > 30 -> "Quente" to 1
    else -> "Normal" to 0
}

private fun tomDosDias(dias: Long): Int = if (dias < 0) 2 else if (dias <= 30) 1 else 0

fun tomDoValor(nome: String, valor: String, hoje: LocalDate = LocalDate.now()): Int? {
    val n = nome.trim()
    val v = valor.trim()
    if (v.isEmpty() || v == "—" || v == "--" || v == "-") return null
    if (NOMES_PRAZO.containsMatchIn(n)) dataDoValor(v)?.let { return tomDosDias(ChronoUnit.DAYS.between(hoje, it)) }
    if (NOMES_DIAS.containsMatchIn(n)) v.substringBefore(" ").toLongOrNull()?.let { return tomDosDias(it) }
    if (Regex("^[-−](R\\$)? ?\\d.*").matches(v)) return 2
    if (Regex("press[aã]o|infesta", RegexOption.IGNORE_CASE).containsMatchIn(n)) when {
        Regex("^(muito )?alt[ao]|sever|cr[ií]tic", RegexOption.IGNORE_CASE).containsMatchIn(v) -> return 2
        Regex("^m[eé]di[ao]|moderad", RegexOption.IGNORE_CASE).containsMatchIn(v) -> return 1
        Regex("^(muito )?baix[ao]|aus[eê]n|nenhum", RegexOption.IGNORE_CASE).containsMatchIn(v) -> return 0
    }
    if (Regex("^% ?dano|^dano( \\(%\\))?$", RegexOption.IGNORE_CASE).containsMatchIn(n)) v.removeSuffix("%").trim().replace(",", ".").toDoubleOrNull()?.let { return if (it >= 10) 2 else if (it >= 5) 1 else 0 }
    if (Regex("^n[ií]vel de controle", RegexOption.IGNORE_CASE).containsMatchIn(n)) return if (v.startsWith("abaixo", ignoreCase = true)) 0 else if (Regex("^(no |acima|ating)", RegexOption.IGNORE_CASE).containsMatchIn(v)) 2 else 1
    if (Regex("^a[cç][aã]o", RegexOption.IGNORE_CASE).containsMatchIn(n)) when {
        Regex("monitorar|reavaliar|acompanhar|programar", RegexOption.IGNORE_CASE).containsMatchIn(v) -> return 1
        Regex("^(nenhuma|sem a[cç][aã]o|n[aã]o )", RegexOption.IGNORE_CASE).containsMatchIn(v) -> return 0
    }
    // v585 (mockup aprovado, item 8) -- clima, grão, entradas e saídas.
    if (Regex("^dias com chuva", RegexOption.IGNORE_CASE).containsMatchIn(n)) return if (v.startsWith("0 ")) 1 else 0
    if (dataDoValor(v) == null) {
        val num = numeroDoValor(v)
        if (num != null) {
            if (Regex("^temperatura m[aáeé](x|d)", RegexOption.IGNORE_CASE).containsMatchIn(n)) return if (num >= 33) 2 else if (num > 30) 1 else 0
            if (Regex("^temperatura m[ií]n", RegexOption.IGNORE_CASE).containsMatchIn(n)) return if (num <= 3) 2 else if (num <= 8) 1 else 0
            if (Regex("^vento", RegexOption.IGNORE_CASE).containsMatchIn(n)) return if (num > 15) 2 else if (num > 10) 1 else 0
            if (Regex("^chuva", RegexOption.IGNORE_CASE).containsMatchIn(n)) return if (num > 0) 0 else 1
            // Umidade do grão (até 30%); a do ar vem por tomDoClima, que sabe que é clima.
            if (Regex("^umidade", RegexOption.IGNORE_CASE).containsMatchIn(n) && num <= 30) return if (num > 18) 2 else if (num > 14) 1 else 0
            if (Regex("^impureza", RegexOption.IGNORE_CASE).containsMatchIn(n)) return if (num > 3) 2 else if (num > 1) 1 else 0
            if (Regex("^entradas?$", RegexOption.IGNORE_CASE).containsMatchIn(n) && num > 0) return 0
            if (Regex("^(sa[ií]das?|n[aã]o colhida.*|quebra)$", RegexOption.IGNORE_CASE).containsMatchIn(n)) return if (num > 0) 2 else null
        }
    }
    if (Regex("^condi[cç][aã]o$", RegexOption.IGNORE_CASE).containsMatchIn(n)) {
        if (Regex("tempestade|granizo|geada", RegexOption.IGNORE_CASE).containsMatchIn(v)) return 2
        if (Regex("ensolarad|limpo|sol", RegexOption.IGNORE_CASE).containsMatchIn(v)) return 0
    }
    // "Controladas: 1 de 1" -- tudo pronto = verde, faltando = amarelo.
    if (Regex("^(controlad|finalizad|conclu|entregue|pag[oa]s|recebid|atendid|conferid)", RegexOption.IGNORE_CASE).containsMatchIn(n)) Regex("^(\\d+)(?: de |/)(\\d+)$").find(v)?.let { return if (it.groupValues[1] == it.groupValues[2]) 0 else 1 }
    return when {
        PALAVRAS_ATENCAO.containsMatchIn(v) -> 2
        PALAVRAS_LEMBRETE.containsMatchIn(v) -> 1
        PALAVRAS_OK.containsMatchIn(v) -> 0
        NOMES_DESTAQUE.containsMatchIn(n) && v.first().let { it.isDigit() || it == 'R' } && v.any { it in '1'..'9' } -> 0
        else -> null
    }
}

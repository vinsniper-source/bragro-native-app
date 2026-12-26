package com.bragro.mobile.ui.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/*
 * v584 (mockup aprovado, item 5, regra geral) -- cor do valor em todos os blocos e janelas
 * (nunca nas listas suspensas): 0 verde = certo, 1 amarelo = atenção, 2 laranja = problema,
 * null = sem cor. Sem Compose aqui, para poder testar (TomDoValorTest.kt).
 */

private val PALAVRAS_OK = Regex("^(finalizad|conclu|pag[oa]$|pag[oa] |recebid|quitad|ativ[oa]$|v[aá]lid|vital[ií]ci|registrad|atendid|entregue|em dia|ok$|conferid|autorizad|emitid|lucro|dentro|em pastejo|irrigando|melhor|aprovad|sim$|controlad|liberad|aplicad|concedid|em estoque|conciliad|apto$)", RegexOption.IGNORE_CASE)
private val PALAVRAS_LEMBRETE = Regex("^(pendente|aguardando|em aberto|abert[oa]$|a pagar|a receber|a vencer|a conceder|vence |vencendo|em car[eê]ncia|repor|reavaliar|em andamento|andamento|em controle|monitorando|programad|parcial|sem frete|sem nota|sem cnh|sem aso|sem data|prox|próx)", RegexOption.IGNORE_CASE)
private val PALAVRAS_ATENCAO = Regex("^(vencid|atrasad|falta|cr[ií]tic|cancelad|preju[ií]zo|acima|abaixo do m[ií]nimo|estour|sem seguro|parad[oa]|rejeitad|negativ|saldo negativo|no n[ií]vel de controle|aplicar)", RegexOption.IGNORE_CASE)
private val NOMES_DESTAQUE = Regex("^(colhid|[aá]rea|entregue|l[ií]quido|peso l[ií]quido|produtiv|lota[cç]|valor( total)?( \\(r\\$\\))?$|total( geral)?$)", RegexOption.IGNORE_CASE)
private val NOMES_PRAZO = Regex("^(venc|vence|validade|reavalia|prazo de entrega)", RegexOption.IGNORE_CASE)
private val NOMES_DIAS = Regex("^dias para ", RegexOption.IGNORE_CASE)
private val DATA_BR = Regex("^(\\d{2})/(\\d{2})/(\\d{4})$")
private val DATA_ISO = Regex("^(\\d{4})-(\\d{2})-(\\d{2})")

private fun dataDoValor(v: String): LocalDate? = runCatching {
    DATA_BR.find(v)?.destructured?.let { (d, m, a) -> LocalDate.of(a.toInt(), m.toInt(), d.toInt()) }
        ?: DATA_ISO.find(v)?.destructured?.let { (a, m, d) -> LocalDate.of(a.toInt(), m.toInt(), d.toInt()) }
}.getOrNull()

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

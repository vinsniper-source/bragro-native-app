package com.bragro.mobile.ui.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

/** v584 -- cores dos valores: 0 verde, 1 amarelo, 2 laranja, null sem cor. */
class TomDoValorTest {
    private val hoje = LocalDate.of(2026, 12, 26)
    private fun t(tom: Int?, nome: String, valor: String) = assertEquals("$nome = $valor", tom, tomDoValor(nome, valor, hoje))

    @Test fun pragas() {
        t(1, "Pressão/Infestação", "Média"); t(2, "Pressão/Infestação", "Alta"); t(0, "Pressão/Infestação", "Baixa")
        t(2, "% Dano", "12"); t(1, "% Dano", "6,5"); t(0, "% Dano", "2%")
        t(2, "Nível de Controle", "No nível de controle"); t(0, "Nível de Controle", "Abaixo do nível")
        t(2, "Ação Recomendada", "Aplicar controle"); t(1, "Ação Recomendada", "Monitorar")
        t(1, "Reavaliação", "Sem data"); t(0, "Reavaliação", "20/02/2027"); t(2, "Reavaliação", "01/12/2026")
        t(0, "Controladas", "1 de 1"); t(1, "Finalizados", "2 de 5"); t(1, "Pagos", "1/3"); t(0, "Recebidos", "3/3")
        t(0, "Status", "Controlado"); t(1, "Status", "Monitorando")
    }

    @Test fun vencimentos() {
        t(2, "Vencimento da CNH", "25/12/2026"); t(1, "Vencimento do ASO", "26/12/2026"); t(1, "Validade", "25/01/2027"); t(0, "Validade", "2027-06-01")
        t(2, "Dias para as Férias", "-3"); t(1, "Dias para o ASO", "12"); t(0, "Dias para a CNH", "300 dias")
        t(1, "Status Férias", "A conceder"); t(1, "Status CNH", "Sem CNH"); t(1, "Situação", "Vence em breve"); t(2, "Situação", "Vencido")
        t(null, "Data", "01/01/2020"); t(null, "Validade", "31/02/2026")
    }

    @Test fun valores() {
        t(null, "Valor", "R$ 15.300,00"); t(null, "Total", "R$ 11.907,00"); t(null, "Área", "63 ha"); t(0, "GMD", "0,9 kg"); t(null, "Valor", "R$ 0,00"); t(2, "Valor", "-R$ 10,00"); t(2, "Saldo", "−12 kg")
        t(null, "Valor unitário", "R$ 5,00"); t(null, "Tomador", "Coamo"); t(null, "Item", "Média tensão"); t(null, "Status", "—"); t(null, "Obs", "")
        t(2, "Custo", "Acima do orçado"); t(null, "Categoria", "Pagamentos")
    }

    @Test fun clima() {
        t(2, "Temperatura Máxima", "33 °C"); t(1, "Temperatura Máxima", "32,9 °C"); t(0, "Temperatura Máxima", "29,9 °C"); t(0, "Temperatura Mínima", "19,7 °C"); t(2, "Temperatura Mínima", "2 °C")
        t(0, "Vento", "9,2 km/h"); t(1, "Vento", "12 km/h"); t(2, "Vento", "18 km/h"); t(1, "Chuva", "0 mm"); t(0, "Chuva", "6,4 mm"); t(0, "Condição", "Ensolarado")
        t(0, "Dias com chuva", "9 de 21"); t(1, "Dias com chuva", "0 de 5")
        assertEquals(0, tomDaUmidadeDoAr("68%")); assertEquals(1, tomDaUmidadeDoAr("45%")); assertEquals(2, tomDaUmidadeDoAr("25%"))
        assertEquals("Calor forte" to 2, situacaoDoClima(19.7, 33.0)); assertEquals("Quente" to 1, situacaoDoClima(19.1, 32.9)); assertEquals("Normal" to 0, situacaoDoClima(21.9, 29.9)); assertEquals(null, situacaoDoClima(null, null))
    }

    @Test fun graoECaixa() {
        t(1, "Umidade", "15,8%"); t(0, "Umidade", "13%"); t(2, "Impureza", "4%"); t(0, "Entrada", "R$ 1.200,00"); t(2, "Saída", "R$ 380,00"); t(null, "Entrada", "23/12/2026"); t(null, "Saída", "R$ 0,00")
        assertEquals(1234.5, numeroDoValor("R$ 1.234,50")!!, 0.0); assertEquals(1234.0, numeroDoValor("1.234 kg")!!, 0.0); assertEquals(33.5, numeroDoValor("33.5")!!, 0.0); assertEquals(null, numeroDoValor("Coamo"))
        listOf("Custo por hectare", "Realizado", "Orçado", "Preço por L").forEach { assertEquals(it, true, semVerde(it)) }; assertEquals(false, semVerde("Saldo da conta"))
    }
}

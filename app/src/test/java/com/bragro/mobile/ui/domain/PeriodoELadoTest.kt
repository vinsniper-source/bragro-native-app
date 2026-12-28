package com.bragro.mobile.ui.domain

import com.bragro.mobile.ui.basededados.novoNome
import com.bragro.mobile.ui.theme.textoCorrido
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v587 -- período em dias, ordem da lista e o lado de cada valor. */
class PeriodoELadoTest {
    @Test fun periodoEmDias() {
        assertEquals(0 to 1, ParcelasCalc.periodoParcelas("60 DIAS"))
        assertEquals(30, ParcelasCalc.diasDoPeriodo("30 dias"))
        assertEquals(0, ParcelasCalc.diasDoPeriodo("MENSAL 3X"))
        // 28/12/2026 + 30 = 27/01/2027 (quarta); + 60 = 26/02/2027 (sexta); + 90 = 28/03/2027 (domingo) -> segunda 29
        val base = LocalDate.of(2026, 12, 28)
        assertEquals(listOf(LocalDate.of(2027, 1, 27)), ParcelasCalc.vencimentosDoPeriodo(base, "30 DIAS"))
        assertEquals(listOf(LocalDate.of(2027, 2, 26)), ParcelasCalc.vencimentosDoPeriodo(base, "60 DIAS"))
        assertEquals(listOf(LocalDate.of(2027, 3, 29)), ParcelasCalc.vencimentosDoPeriodo(base, "90 DIAS"))
        assertEquals(ParcelasCalc.vencimentos(base, 1, 3), ParcelasCalc.vencimentosDoPeriodo(base, "MENSAL 3X"))
        assertEquals(listOf(base), ParcelasCalc.vencimentosDoPeriodo(base, "À VISTA"))
    }

    @Test fun ordemDaLista() {
        val certa = listOf("À VISTA", "30 DIAS", "60 DIAS", "180 DIAS", "MENSAL 1X", "MENSAL 2X", "MENSAL 10X", "MENSAL 360X", "BIMESTRAL 1X", "TRIMESTRAL 4X", "QUADRIMESTRAL 1X", "SEMESTRAL 2X", "ANUAL 1X", "ANUAL 10X", "SAFRA 1X", "COMBINADO")
        assertEquals(certa, certa.sorted().sortedBy { ParcelasCalc.ordemPeriodo(it) })
    }

    @Test fun ladoDoValor() { // v588 -- campo sempre à direita; só texto corrido à esquerda
        listOf("Observações", "Observação", "Obs", "Diagnóstico", "Informações", "Descrição", "Anotações", "Mensagem", "Motivo").forEach { assertTrue(it, textoCorrido(it)) }
        listOf("Data", "Condição", "Fornecedor", "Temperatura Média (°C)", "Direção Vento", "Total", "CPF", "Objeto", null).forEach { assertFalse("$it", textoCorrido(it)) }
    }

    @Test fun nomeDoCampoNovo() {
        val n = ::novoNome
        assertEquals("Nova cultura", n("Culturas")); assertEquals("Novo local", n("Locais")); assertEquals("Nova operação", n("Operações de estoque"))
        assertEquals("Novo item", n("Itens")); assertEquals("Nova categoria", n("Categorias")); assertEquals("Novo setor", n("Setores"))
    }
}

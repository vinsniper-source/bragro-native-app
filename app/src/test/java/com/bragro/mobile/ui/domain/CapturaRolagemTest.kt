package com.bragro.mobile.ui.domain

import com.bragro.mobile.ui.util.alvoDaRolagem
import com.bragro.mobile.ui.util.linhasNovas
import com.bragro.mobile.ui.util.trechoVisivel
import org.junit.Assert.assertEquals
import org.junit.Test

/** v588 -- print de tela inteira: simula o Android pedindo a tela em pedaços até o conteúdo acabar. */
class CapturaRolagemTest {
    private fun capturar(conteudo: Int, vista: Int, pedaco: Int, inicio: Int = 0): IntRange {
        var rolado = 0f
        var fim = 0; var comeco = 0
        fun pedir(topo: Int): Pair<Int, Int> {
            val alvo = alvoDaRolagem(topo, topo + pedaco, rolado, vista)
            // a tela só rola até onde existe conteúdo
            rolado = alvo.coerceIn(-inicio.toFloat(), (conteudo - vista - inicio).toFloat())
            val (a, b) = trechoVisivel(topo, topo + pedaco, rolado, vista)
            return (a + rolado.toInt()) to (b + rolado.toInt())
        }
        while (true) { val (a, b) = pedir(fim); if (a >= b) break; assertEquals(fim, a); fim = b }
        while (true) { val (a, b) = pedir(comeco - pedaco); if (a >= b) break; assertEquals(comeco, b); comeco = a }
        return comeco..fim
    }

    @Test fun pegaTudoSemBuracoNemRepeticao() = assertEquals(0..5000, capturar(5000, 2000, 700))
    @Test fun comecandoNoMeioPegaParaCimaEParaBaixo() = assertEquals(-900..4100, capturar(5000, 2000, 700, inicio = 900))
    @Test fun naoRolaQuandoJaEstaAVista() = assertEquals(300f, alvoDaRolagem(300, 900, 300f, 2000), 0f)

    /** v589 -- "Salvar tela inteira": os pedaços somam o conteúdo todo, sem repetir nem faltar. */
    private fun salvar(conteudo: Int, vista: Int): Int {
        var rolado = 0; var altura = vista
        while (true) { val r = minOf(vista, conteudo - vista - rolado); if (r < 1) return altura; val n = linhasNovas(r.toFloat(), vista, altura); if (n <= 0) return altura; altura += n; rolado += r }
    }
    @Test fun telaInteiraSomaOConteudo() { assertEquals(5230, salvar(5230, 1700)); assertEquals(1700, salvar(1700, 1700)) }
    @Test fun telaMuitoCompridaParaNoLimite() = assertEquals(16_000, salvar(40_000, 1700))
}

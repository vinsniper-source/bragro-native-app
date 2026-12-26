package com.bragro.mobile.ui.domain

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.material3.CardDefaults
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

// Réplica das calculadoras de apoio de agronomic-calculators.tsx -- pura
// ferramenta de cálculo (não grava nada no banco), por isso é 100% Kotlin
// local, sem endpoint novo nenhum. Mesmas fórmulas, mesmos rótulos/unidades.

/** Campo numérico com estado próprio -- espelho de useField() no site
 * (aceita vírgula OU ponto decimal). null quando vazio/inválido. */
@Composable
fun rememberCalcField(): CalcFieldState = remember { CalcFieldState() }

class CalcFieldState {
    var text by mutableStateOf("")
    val n: Double?
        get() {
            if (text.isBlank()) return null
            val v = text.replace(",", ".").toDoubleOrNull()
            return if (v != null && v.isFinite()) v else null
        }
}

private val PT_BR = Locale("pt", "BR")

fun fmtCalc(n: Double?, decimals: Int = 2): String {
    if (n == null || !n.isFinite()) return "—"
    val nf = NumberFormat.getNumberInstance(PT_BR)
    nf.maximumFractionDigits = decimals
    nf.minimumFractionDigits = 0
    return nf.format(n)
}

fun fmtCalcBrl(n: Double?): String {
    if (n == null || !n.isFinite()) return "—"
    return NumberFormat.getCurrencyInstance(PT_BR).format(n)
}

@Composable
fun CalcNumField(label: String, unit: String? = null, field: CalcFieldState) {
    // v491 (plataforma v545) -- nome em cima e o campo embaixo, um por linha (igual ao formulário).
    com.bragro.mobile.ui.theme.NomeAoLado(if (unit != null) "$label ($unit)" else label) {
        OutlinedTextField(
            value = field.text,
            onValueChange = { field.text = it },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = appFieldColors(),
        )
    }
}

// Preenchimento igual ao dos campos manuais ao lado (CalcNumField, agora
// sem borda e preenchido via appFieldColors() -- ver AppCard.kt), sem borda
// -- mantém a paridade entre campo manual e resultado calculado que já
// existia (Task #199), só trocando "borda" por "preenchimento" como critério
// de contraste, igual o resto do app depois do pedido "retire as bordas dos
// campos".
// v237 (mockup v236 aprovado) -- calculado = linha pontilhada verde da regra
// geral (CampoAutoLinha); vazio fica vazio, sem o traço.
@Composable
fun CalcResultField(label: String, unit: String? = null, value: String) {
    com.bragro.mobile.ui.theme.CampoAutoLinha(if (unit != null) "$label ($unit)" else label, value)
}

/** Card individual de UMA calculadora, com título+ícone (emoji, igual ao
 * site) no topo e os campos empilhados embaixo. */
@Composable
fun CalcCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, content: @Composable () -> Unit) {
    // Sem borda externa (pedido do usuário, mesmo ajuste do CalcCard em
    // agronomic-calculators.tsx no site) -- o Card padrão do tema
    // (ui/theme/AppCard.kt) sempre desenha uma borda verde fina, sobrescrita
    // aqui só nesta calculadora.
    // Fundo verde translúcido -- pedido do usuário ("em calculadoras deixe o
    // fundo verde e os campos brancos como está no restante do app"): antes
    // usava o Card padrão (colorScheme.surface, neutro/esbranquiçado), igual
    // qualquer outro bloco -- sem se destacar como os blocos de categoria em
    // outros módulos. Mesmo tom (colorScheme.primary a 15% de opacidade) já
    // usado no bloco externo de Gestão Financeira (FinanceiroScreen.kt) e
    // Cobranças -- os campos continuam brancos por dentro (CalcNumField usa
    // appFieldColors(), CalcResultField usa colorScheme.surface), então o
    // contraste "campo branco sobre bloco verde" fica igual ao resto do app.
    // v42 -- ícone de traço no lugar da figura colorida; a calculadora entra
    // recolhida (mostrando só o nome, levemente apagada) e o toque em qualquer
    // ponto do bloco abre e fecha.
    // v237 (mockup v236 aprovado) -- volta ao padrão: campos empilhados e
    // sempre visíveis (sem recolher), com mais margem e espaço entre campos.
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp), // v283 (mockup v355) -- ~24 dp por fora
        colors = CardDefaults.cardColors(containerColor = com.bragro.mobile.ui.theme.formBlockColor()),
    ) {
        Column(
            modifier = Modifier.padding(18.dp), // v283 (mockup v355) -- 18 dp por dentro
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // v239 (mockup aprovado) -- ícone e título em verde, com mais espaço até os campos.
            Row(modifier = Modifier.padding(bottom = 2.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // v491 (plataforma v539/v545) -- cada calculadora com o seu ícone, título na cor do texto.
                com.bragro.mobile.ui.domain.IconeNegrito(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 20.dp)
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            }
            content()
        }
    }
}

private val CALC_TITLES = mapOf(
    "safra" to "Calculadoras agronômicas",
    "colheita" to "Calculadoras agronômicas",
    "financeiro" to "Calculadoras financeiras",
)

/** Espelho de AgronomicCalculators({domainId, compact}) -- bloco recolhível
 * (fechado por padrão), só aparece nos 3 domínios que têm calculadora no
 * site (safra/colheita/financeiro); em qualquer outro módulo não renderiza
 * nada, igual ao "return null" do componente web. */
@Composable
fun CalculatorsCard(domainId: String, showHeader: Boolean = true) {
    val title = CALC_TITLES[domainId] ?: return
    // Sem cabeçalho, quem controla a visibilidade é a fileira de ícones do
    // módulo (ModuleIconRow) -- já nasce aberto.
    var open by remember { mutableStateOf(!showHeader) }

    // Sem Card "por fora" -- pedido do usuário ("dentro de calculadoras
    // financeiro e agronômicas, separe cada tipo de cálculo em um bloco
    // individual ao invés de um bloco único abrangendo todas"): cada
    // calculadora já é seu próprio CalcCard (ver SafraCalculators/
    // ColheitaCalculators/FinanceiroCalculators, todas usam CalcCard acima),
    // então essa borda de fora só agrupava tudo visualmente num único bloco
    // grande por cima dos blocos individuais -- mesmo critério já aplicado
    // em ModuleChartsCard/FinanceiroCategoryBlock.
    Column(modifier = Modifier.fillMaxWidth()) {
            if (showHeader) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { open = !open }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Calculate, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    com.bragro.mobile.ui.domain.CantoL(open)
                }
            }
            if (open) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    // v491 (plataforma v539) -- ícone da calculadora no título do bloco.
                    if (!showHeader) Row(Modifier.padding(start = 12.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
                        Text(" Calculadoras", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                    when (domainId) {
                        "safra" -> SafraCalculators()
                        "colheita" -> ColheitaCalculators()
                        "financeiro" -> FinanceiroCalculators()
                    }
                }
            }
    }
}

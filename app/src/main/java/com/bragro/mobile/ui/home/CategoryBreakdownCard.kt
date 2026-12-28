package com.bragro.mobile.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bragro.mobile.data.model.HomeBreakdownData
import com.bragro.mobile.ui.theme.BrBlue
import com.bragro.mobile.ui.theme.BrGreen
import com.bragro.mobile.ui.theme.BrYellow
import com.bragro.mobile.ui.theme.Card
import java.text.NumberFormat
import java.util.Locale

// Réplica mobile do indicador "barra segmentada por categoria" do dashboard
// web (ver dashboard-breakdown.ts/category-breakdown-card.tsx) -- pedido do
// usuário ("replique o que ainda falta da plataforma no native"). Mesmo
// visual/critério do bloco Custo médio/ha do Canvas (CanvasDetailCard em
// CanvasSection.kt): cores POSICIONAIS (por ordem de valor, não por nome de
// categoria), top-3 + "Outros" já vem pronto do backend. Arquivo próprio
// (em vez de dentro de HomeScreen.kt/CanvasSection.kt) porque as duas
// funções auxiliares dessas telas (formatMoneyBrl/BREAKDOWN_COLORS) são
// `private` a nível de arquivo -- Kotlin não deixa reaproveitar entre
// arquivos mesmo no mesmo pacote.
/** v588 (mockup aprovado) -- uma cor por categoria, sem verde nos custos. */
internal val CORES_CATEGORIA = listOf(Color(0xFF3B7DD8), Color(0xFFD9812B), Color(0xFFEDBE3A), Color(0xFF7A6BB5), Color(0xFF8A6A3B), Color(0xFF8B949E), Color(0xFFC2688F), Color(0xFF5B7A99), Color(0xFFB59A2E), Color(0xFFA8583A))
private val CATEGORY_BREAKDOWN_COLORS = CORES_CATEGORIA

/** v586 (mockup aprovado) -- cada categoria num bloco interno, duas por linha; a que sobra usa a linha toda. */
@Composable
internal fun BlocosCategorias(itens: List<Pair<String, Double>>, modifier: Modifier = Modifier, bolinha: Boolean = true) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        itens.withIndex().chunked(2).forEach { par ->
            Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                par.forEach { (i, item) ->
                    Box(Modifier.weight(1f)) {
                        com.bragro.mobile.ui.domain.BlocoInterno(modifier = Modifier.fillMaxHeight(), recuo = 10.dp, espaco = 3.dp, tom = -1) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (bolinha) Box(Modifier.size(9.dp).clip(CircleShape).background(CORES_CATEGORIA[i % CORES_CATEGORIA.size]))
                                if (bolinha) Spacer(Modifier.width(7.dp))
                                Text(com.bragro.mobile.ui.domain.exibirTexto(item.first), fontSize = 12.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(valorCurto(item.second), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.align(Alignment.End))
                        }
                    }
                }
            }
        }
    }
}

private val moneyFmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR")).apply {
    minimumFractionDigits = 2
    maximumFractionDigits = 2
}
private fun formatMoneyCategoryCard(v: Double): String = com.bragro.mobile.ui.i18n.MoedaApp.formatar(v)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryBreakdownCard(titulo: String, data: HomeBreakdownData, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(titulo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Column(horizontalAlignment = Alignment.End) {
                    Text(data.valorLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        data.valor?.let { formatMoneyCategoryCard(it) } ?: "—",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (data.items.isNotEmpty()) {
                val total = data.items.sumOf { it.valor }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                ) {
                    data.items.forEachIndexed { i, b ->
                        val pct = if (total > 0) (b.valor / total).toFloat() else 0f
                        if (pct > 0f) {
                            Box(
                                modifier = Modifier
                                    .weight(pct)
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .background(CATEGORY_BREAKDOWN_COLORS[i % CATEGORY_BREAKDOWN_COLORS.size]),
                            )
                        }
                    }
                }
                BlocosCategorias(data.items.map { it.categoria to it.valor }, Modifier.padding(top = 12.dp))
            } else {
                Text(
                    "Sem registros nos últimos 30 dias.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

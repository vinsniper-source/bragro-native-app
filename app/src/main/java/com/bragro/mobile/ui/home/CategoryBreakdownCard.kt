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
                            Text(formatMoneyCategoryCard(item.second), fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.End))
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

/** v589 (mockup aprovado) -- fechado mostra o total e a barra; tocar abre as categorias. */
@Composable
fun CategoryBreakdownCard(titulo: String, icone: androidx.compose.ui.graphics.vector.ImageVector, data: HomeBreakdownData, aberto: Boolean, onAlternar: () -> Unit) {
    val total = data.valor?.let { formatMoneyCategoryCard(it) } ?: "—"
    BlocoInicio(titulo, icone, aberto, onAlternar, resumo = {
        TextoResumo("${data.valorLabel}: $total")
        if (data.items.isNotEmpty()) BarraCores(data.items.map { it.valor }, Modifier.padding(top = 3.dp))
    }) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(data.valorLabel, fontSize = 13.sp)
            Text(total, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        if (data.items.isNotEmpty()) {
            BarraCores(data.items.map { it.valor })
            BlocosCategorias(data.items.map { it.categoria to it.valor })
        } else Text("Sem registros nos últimos 30 dias.", fontSize = 13.sp)
    }
}

/** Barra fina dividida pelas cores das categorias. */
@Composable
internal fun BarraCores(valores: List<Double>, modifier: Modifier = Modifier) {
    val total = valores.sum()
    Row(modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50)), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        valores.forEachIndexed { i, v ->
            val pct = if (total > 0) (v / total).toFloat() else 0f
            if (pct > 0f) Box(Modifier.weight(pct.coerceAtLeast(0.02f)).height(9.dp).background(CORES_CATEGORIA[i % CORES_CATEGORIA.size]))
        }
    }
}

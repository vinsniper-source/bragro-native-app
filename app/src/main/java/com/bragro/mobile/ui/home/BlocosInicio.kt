package com.bragro.mobile.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bragro.mobile.ui.domain.BlocoInterno
import com.bragro.mobile.ui.domain.IconeNegrito
import com.bragro.mobile.ui.domain.corAtencao
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.LocalInsideCard
import com.bragro.mobile.ui.theme.LocalNivelBloco
import com.bragro.mobile.ui.theme.LocalPaletaInicio
import com.bragro.mobile.ui.theme.blocoCor
import com.bragro.mobile.ui.theme.haloBloco

/*
 * v589 (mockup aprovado) -- blocos do Início: fechados com um resumo, sem setinha; tocar abre e tocar no
 * título fecha. Fechado = o bloco inteiro verde; aberto = fundo da tela e o verde só nos blocos internos.
 */

/** true quando o bloco divide a linha com outro: estica para ficar da mesma altura. */
val LocalEsticarBloco = compositionLocalOf { false }

/** Laranja/amarelo dos números e quedas no Início. */
@Composable
fun corNumeroInicio(): Color = LocalPaletaInicio.current?.numero ?: corAtencao()

@Composable
fun BlocoInicio(
    titulo: String,
    icone: ImageVector,
    aberto: Boolean,
    /** null = bloco que fica sempre aberto. */
    onAlternar: (() -> Unit)?,
    fotos: List<String> = emptyList(),
    direita: @Composable RowScope.() -> Unit = {},
    resumo: @Composable ColumnScope.() -> Unit = {},
    corpo: @Composable ColumnScope.() -> Unit,
) {
    val forma = MaterialTheme.shapes.medium
    val p = LocalPaletaInicio.current
    val fundo = if (p == null) blocoCor() else if (aberto) p.fora else p.verde
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(
            Modifier.fillMaxWidth()
                .then(if (LocalEsticarBloco.current) Modifier.fillMaxHeight() else Modifier)
                .then(haloBloco(forma)).clip(forma).background(fundo),
        ) {
            Row(
                Modifier.fillMaxWidth()
                    .then(if (onAlternar != null) Modifier.semantics { stateDescription = if (aberto) "Aberto" else "Fechado" }.clickable(onClickLabel = if (aberto) "Fechar" else "Abrir") { onAlternar() } else Modifier)
                    .heightIn(min = 58.dp).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (fotos.isNotEmpty()) Row {
                    fotos.take(3).forEachIndexed { i, u ->
                        AsyncImage(
                            model = u, contentDescription = null, contentScale = ContentScale.Crop,
                            modifier = Modifier.offset(x = (-12 * i).dp).size(34.dp).clip(CircleShape).background(fundo).border(1.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape),
                        )
                    }
                } else IconeNegrito(icone, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
                Column(Modifier.weight(1f).then(if (fotos.size > 1) Modifier.offset(x = (-12 * (fotos.size.coerceAtMost(3) - 1)).dp) else Modifier), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(Modifier.fillMaxWidth().heightIn(min = 22.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(titulo, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        direita()
                    }
                    if (!aberto) resumo()
                }
            }
            if (aberto) CompositionLocalProvider(LocalInsideCard provides true, LocalNivelBloco provides 1) {
                Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 15.dp), verticalArrangement = Arrangement.spacedBy(11.dp), content = corpo)
            }
        }
    }
}

/** Linha de resumo do bloco fechado. */
@Composable
fun TextoResumo(texto: String) = Text(texto, fontSize = 13.sp, lineHeight = 19.sp)

/** Resumo de cotações: nome, preço e a variação entre parênteses, na cor dela. */
@Composable
fun ResumoCotacoes(itens: List<Triple<String, String, Double?>>) {
    val subiu = MaterialTheme.colorScheme.primary
    val caiu = corNumeroInicio()
    val texto: AnnotatedString = buildAnnotatedString {
        itens.forEachIndexed { i, (nome, valor, pct) ->
            if (i > 0) append(" · ")
            append("$nome $valor".replace(' ', '\u00A0'))
            if (pct != null) {
                append(" ")
                withStyle(SpanStyle(color = if (pct >= 0) subiu else caiu)) { append("(" + pctComSinal(pct) + ")") }
            }
        }
    }
    androidx.compose.material3.Text(texto, fontSize = 13.sp, lineHeight = 19.sp)
}

/** +0,99% / −1,20% */
fun pctComSinal(pct: Double): String = (if (pct >= 0) "+" else "−") + String.format(java.util.Locale("pt", "BR"), "%.2f", kotlin.math.abs(pct)) + "%"

/** Fonte da informação, no pé do bloco, à direita. */
@Composable
fun PeBlocoInicio(texto: String) = Text(texto, fontSize = 12.sp, lineHeight = 16.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())

/** Aviso curto ao lado do título (ex.: pulverização). */
@Composable
fun EtiquetaInicio(texto: String, icone: ImageVector, atencao: Boolean) {
    val cor = if (atencao) corNumeroInicio() else MaterialTheme.colorScheme.primary
    val fundo = LocalPaletaInicio.current?.let { if (atencao) it.aviso else it.verde } ?: Color.Transparent
    Row(Modifier.clip(RoundedCornerShape(5.dp)).background(fundo).padding(horizontal = 7.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconeNegrito(icone, contentDescription = null, tint = cor, size = 13.dp)
        Text(texto, fontSize = 12.sp, lineHeight = 16.sp, color = cor, maxLines = 1, softWrap = false)
    }
}

data class IndicadorRapido(val nome: String, val valor: String, val icone: ImageVector, val onAbrir: (() -> Unit)?)

/** Indicadores Rápidos: dois por linha, em blocos do mesmo tamanho; tocar leva ao setor. */
@Composable
fun IndicadoresRapidos(itens: List<IndicadorRapido>) {
    BlocoInicio("Indicadores Rápidos", com.bragro.mobile.ui.theme.TracoCampo.Gauge, aberto = true, onAlternar = null) {
        itens.chunked(2).forEach { par ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                par.forEach { k ->
                    val forma = RoundedCornerShape(9.dp)
                    Row(
                        Modifier.weight(1f).fillMaxHeight().then(haloBloco(forma)).clip(forma).background(com.bragro.mobile.ui.theme.corDoNivel(1))
                            .then(if (k.onAbrir != null) Modifier.clickable(onClickLabel = "Abrir") { k.onAbrir.invoke() } else Modifier)
                            .heightIn(min = 46.dp).padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        IconeNegrito(k.icone, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 15.dp)
                        Text(k.nome, fontSize = 12.sp, lineHeight = 15.sp, modifier = Modifier.weight(1f))
                        androidx.compose.material3.Text(k.valor, fontSize = 12.5.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, color = corNumeroInicio(), maxLines = 1, softWrap = false)
                    }
                }
                if (par.size == 1 && itens.size > 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Um dia da previsão num bloco interno, todos do mesmo tamanho. */
@Composable
fun BlocoDia(dia: String, temperatura: String, chuva: String, modifier: Modifier = Modifier) {
    Box(modifier) {
        BlocoInterno(modifier = Modifier.fillMaxHeight(), espaco = 2.dp, recuo = 2.dp) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(dia, fontSize = 12.sp, lineHeight = 15.sp, maxLines = 1)
                Text(temperatura, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                Text(chuva, fontSize = 11.5.sp, lineHeight = 15.sp, maxLines = 1, softWrap = false)
            }
        }
    }
}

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
import com.bragro.mobile.ui.theme.AmareloAtencao
import com.bragro.mobile.ui.theme.CoresCategoria
import com.bragro.mobile.ui.theme.NoBlocoPrincipal
import com.bragro.mobile.ui.theme.PaletaInicio
import com.bragro.mobile.ui.theme.TemaCategoria
import com.bragro.mobile.ui.theme.cores
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.em

/*
 * v589 (mockup aprovado) -- blocos do Início: fechados com um resumo, sem setinha; tocar abre e tocar no
 * título fecha. Fechado = o bloco inteiro verde; aberto = fundo da tela e o verde só nos blocos internos.
 */

/** true quando o bloco divide a linha com outro: estica para ficar da mesma altura. */
val LocalEsticarBloco = compositionLocalOf { false }

/** Laranja/amarelo dos números e quedas no Início. */
@Composable
fun corNumeroInicio(): Color = LocalPaletaInicio.current?.numero ?: corAtencao()

/** v590 -- cores de dentro de um bloco do Início, pela categoria dele. */
@Composable
fun paletaDaCategoria(c: CoresCategoria): PaletaInicio {
    val clima = c.texto == com.bragro.mobile.ui.theme.LetraAmarelo
    return PaletaInicio(
        fora = c.principal,
        verde = if (clima) c.quadro else if (c.forte == Color(0xFF0D3B20)) (if (c.escuro) Color(0xFF1E5C38) else Color(0xFFF1FAF3)) else if (c.escuro) lerp(c.principal, Color.White, 0.12f) else lerp(c.principal, Color.White, 0.5f),
        fio = Color.Transparent, base = Color.Transparent,
        numero = if (clima) c.texto else if (c.escuro) Color(0xFFFFD978) else Color(0xFF8A3D00),
        aviso = if (c.escuro) Color(0xFF221700) else Color.White.copy(alpha = 0.75f),
    )
}

/** Verde de "subiu", legível em cima da cor do bloco. */
@Composable
fun corSubiu(): Color = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0xFF8CF5AC) else Color(0xFF14602A)

/** Pinta tudo o que está dentro com as cores da categoria do bloco. */
@Composable
fun NoBlocoInicio(categoria: String, conteudo: @Composable () -> Unit) = TemaCategoria(categoria) {
    val c = cores()
    NoBlocoPrincipal(c) { CompositionLocalProvider(LocalPaletaInicio provides paletaDaCategoria(c), LocalInsideCard provides true, LocalNivelBloco provides 1, content = conteudo) }
}

/**
 * v590 (mockup aprovado) -- peça do mosaico do Início. Fechada: retângulo arredondado na cor da categoria, com o
 * número grande; tocar abre. Aberta: a largura toda, com o conteúdo; tocar no título fecha.
 */
@Composable
fun BlocoInicio(
    titulo: String,
    icone: ImageVector,
    aberto: Boolean,
    /** null = bloco que fica sempre aberto. */
    onAlternar: (() -> Unit)?,
    categoria: String = "campo",
    /** Foto no alto do bloco fechado. */
    foto: String? = null,
    tituloFechado: String = titulo,
    direita: @Composable RowScope.() -> Unit = {},
    resumo: @Composable ColumnScope.() -> Unit = {},
    corpo: @Composable ColumnScope.() -> Unit,
) = NoBlocoInicio(categoria) {
    val c = cores()
    val forma = RoundedCornerShape(if (aberto) 24.dp else 22.dp)
    val toque = if (onAlternar != null) Modifier.semantics { stateDescription = if (aberto) "Aberto" else "Fechado" }.clickable(onClickLabel = if (aberto) "Fechar" else "Abrir") { onAlternar() } else Modifier
    if (!aberto) Column(
        Modifier.fillMaxWidth().then(if (LocalEsticarBloco.current) Modifier.fillMaxHeight() else Modifier).heightIn(min = 108.dp).clip(forma).background(c.principal).then(toque),
    ) {
        if (foto != null) AsyncImage(model = foto, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(84.dp).background(c.quadro))
        Column(Modifier.fillMaxWidth().weight(1f, fill = LocalEsticarBloco.current).padding(horizontal = 13.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                if (foto == null) IconeNegrito(icone, contentDescription = null, tint = c.texto, size = 20.dp)
                Text(tituloFechado, fontSize = 15.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
            }
            if (LocalEsticarBloco.current) Spacer(Modifier.weight(1f))
            resumo()
        }
    } else Column(Modifier.fillMaxWidth().clip(forma).background(c.principal)) {
        Row(
            Modifier.fillMaxWidth().then(toque).heightIn(min = 54.dp).padding(start = 15.dp, end = 15.dp, top = 13.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            IconeNegrito(icone, contentDescription = null, tint = c.texto, size = 22.dp)
            Text(titulo, fontSize = 17.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            direita()
        }
        Column(Modifier.fillMaxWidth().padding(start = 15.dp, end = 15.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(11.dp), content = corpo)
    }
}

/** Número grande: a letra diminui sozinha até caber na largura. */
@Composable
fun NumeroInicio(texto: String, tamanho: Float, modifier: Modifier = Modifier, cor: Color = Color.Unspecified, alinhar: TextAlign = TextAlign.Start) {
    var t by remember(texto, tamanho) { mutableStateOf(tamanho) }
    androidx.compose.material3.Text(
        texto.replace(' ', '\u00A0'), modifier, fontSize = t.sp, lineHeight = (t * 1.12f).sp, letterSpacing = (-0.03f).em, fontWeight = FontWeight.ExtraBold, color = if (cor == Color.Unspecified) LocalContentColor.current else cor,
        maxLines = 1, softWrap = false, textAlign = alinhar, onTextLayout = { if (it.hasVisualOverflow && t > 11f) t *= 0.93f },
    )
}

/** Barra de proporção: [inicio] e [parte] de 0 a 1 (nos custos, cada barra começa onde a anterior terminou). */
@Composable
fun BarraParte(parte: Float, modifier: Modifier = Modifier, inicio: Float = 0f, cor: Color = AmareloAtencao, altura: Float = 8f) {
    val trilho = cores().quadro
    Box(
        modifier.fillMaxWidth().height(altura.dp).clip(RoundedCornerShape(50)).drawBehind {
            drawRect(trilho)
            val w = (size.width * parte.coerceIn(0f, 1f)).coerceAtLeast(if (parte > 0f) size.height else 0f)
            val x = (size.width * inicio.coerceIn(0f, 1f)).coerceAtMost(size.width - w)
            drawRoundRect(cor, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Size(w, size.height), androidx.compose.ui.geometry.CornerRadius(size.height / 2))
        },
    )
}

/** Cotação do bloco fechado: preço e variação. */
@Composable
fun CotacaoFechada(valor: String, pct: Double?) {
    NumeroInicio(valor, 21f)
    if (pct != null) VariacaoCor(pct)
}

/** Linha de resumo do bloco fechado. */
@Composable
fun TextoResumo(texto: String) = Text(texto, fontSize = 13.sp, lineHeight = 19.sp)

/** Resumo de cotações: nome, preço e a variação entre parênteses, na cor dela. */
@Composable
fun ResumoCotacoes(itens: List<Triple<String, String, Double?>>) {
    val subiu = corSubiu()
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
    val cor = if (atencao) corNumeroInicio() else corSubiu()
    val fundo = LocalPaletaInicio.current?.aviso ?: Color.Transparent
    Row(Modifier.clip(RoundedCornerShape(9.dp)).background(fundo).padding(horizontal = 7.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconeNegrito(icone, contentDescription = null, tint = cor, size = 13.dp)
        Text(texto, fontSize = 12.sp, lineHeight = 16.sp, color = cor, maxLines = 1, softWrap = false)
    }
}

data class IndicadorRapido(val id: String, val nome: String, val valor: String, val icone: ImageVector, val categoria: String, val onAbrir: (() -> Unit)?)

/** v590 (mockup aprovado) -- indicadores em peças de tamanhos variados, cada uma na cor da sua categoria; tocar leva ao setor. */
@Composable
fun IndicadoresRapidos(itens: List<IndicadorRapido>) {
    fun de(id: String) = itens.firstOrNull { it.id == "inicio.kpi.$id" }
    val aberto = de("financeiro"); val vencendo = de("financeiro.vencendo")
    val equipe = de("rh"); val pendencias = de("rh.pendencias")
    val oficina = de("frota"); val minimo = de("estoque.critico")
    val usados = buildSet { listOf(aberto, vencendo.takeIf { aberto != null }, equipe, pendencias.takeIf { equipe != null }, oficina, minimo).forEach { if (it != null) add(it.id) } }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (aberto != null || oficina != null) LinhaMosaico {
            aberto?.let { k ->
                PecaIndicador(k, Modifier.weight(0.7f)) {
                    TituloPeca(k.icone, "Em aberto")
                    Spacer(Modifier.weight(1f))
                    NumeroInicio(k.valor, 29f)
                    vencendo?.let { v ->
                        val n = v.valor.toIntOrNull() ?: 0
                        Text(if (n == 0) "Nenhuma conta vencendo" else if (n == 1) "1 conta vencendo" else "$n contas vencendo", fontSize = 13.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold, color = if (n > 0) corNumeroInicio() else Color.Unspecified)
                    }
                }
            }
            oficina?.let { PecaPequena(it, "em manutenção", Modifier.weight(if (aberto != null) 0.3f else 1f)) }
        }
        if (minimo != null || equipe != null) LinhaMosaico {
            minimo?.let { PecaPequena(it, "abaixo do mínimo", Modifier.weight(if (equipe != null) 0.3f else 1f)) }
            equipe?.let { k ->
                PecaIndicador(k, Modifier.weight(0.7f)) {
                    TituloPeca(k.icone, "Equipe")
                    Spacer(Modifier.weight(1f))
                    Row(Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) { NumeroInicio(k.valor, 27f); Text(if (k.valor == "1") "colaborador" else "colaboradores", fontSize = 13.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold) }
                        pendencias?.let { p ->
                            val cor = if (p.valor != "0") corNumeroInicio() else LocalContentColor.current
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) { NumeroInicio(p.valor, 27f, cor = cor); Text(if (p.valor == "1") "pendência" else "pendências", fontSize = 13.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold, color = cor) }
                        }
                    }
                }
            }
        }
        itens.filter { it.id !in usados }.chunked(2).forEach { par ->
            LinhaMosaico {
                par.forEach { k ->
                    PecaIndicador(k, Modifier.weight(1f)) {
                        TituloPeca(k.icone, k.nome)
                        Spacer(Modifier.weight(1f))
                        NumeroInicio(k.valor, 24f)
                    }
                }
            }
        }
    }
}

@Composable
private fun LinhaMosaico(conteudo: @Composable RowScope.() -> Unit) = Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp), content = conteudo)

@Composable
private fun TituloPeca(icone: ImageVector, titulo: String) = Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    IconeNegrito(icone, contentDescription = null, tint = LocalContentColor.current, size = 20.dp)
    Text(titulo, fontSize = 15.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun PecaIndicador(k: IndicadorRapido, modifier: Modifier, conteudo: @Composable ColumnScope.() -> Unit) = Box(modifier.fillMaxHeight()) {
    NoBlocoInicio(k.categoria) {
        Column(
            Modifier.fillMaxSize().heightIn(min = 104.dp).clip(RoundedCornerShape(22.dp)).background(cores().principal)
                .then(if (k.onAbrir != null) Modifier.clickable(onClickLabel = "Abrir") { k.onAbrir.invoke() } else Modifier).padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp), content = conteudo,
        )
    }
}

/** Peça estreita: ícone e número em cima, nome embaixo. */
@Composable
private fun PecaPequena(k: IndicadorRapido, nome: String, modifier: Modifier) = PecaIndicador(k, modifier) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconeNegrito(k.icone, contentDescription = null, tint = LocalContentColor.current, size = 20.dp)
        NumeroInicio(k.valor, 27f, Modifier.weight(1f), alinhar = TextAlign.End)
    }
    Spacer(Modifier.weight(1f))
    Text(nome, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold)
}

/** Categoria (cor) de um indicador. */
fun categoriaDoIndicador(id: String): String = when {
    "financeiro" in id -> "financeiro"
    "estoque" in id -> "estoque"
    ".rh" in id -> "pessoas"
    "frota" in id -> "frota"
    "pecuaria" in id -> "pecuaria"
    else -> "campo"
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

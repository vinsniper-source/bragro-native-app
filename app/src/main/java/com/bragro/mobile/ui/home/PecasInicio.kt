package com.bragro.mobile.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.VerticalAlignBottom
import androidx.compose.material.icons.outlined.VerticalAlignTop
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bragro.mobile.ui.domain.IconeNegrito
import com.bragro.mobile.ui.domain.corAtencao

/*
 * v582 (mockup aprovado) -- peças do Início: caixas coloridas dos avisos (mesmas cores da
 * plataforma), colunas de cotação em blocos internos e o painel para ajustar um bloco.
 */

/** Cores dos avisos, iguais às da plataforma (fundo, letra/ícone). */
@Composable
fun corAviso(tipo: String): Pair<Color, Color> {
    // v587 (paleta aprovada) -- alerta laranja, mural azul, clima verde, lembrete amarelo.
    return com.bragro.mobile.ui.theme.paletaTom(when (tipo) { "alerta" -> 2; "mural" -> 3; "monitor", "clima" -> 0; else -> 1 }).let { it.fundo to it.texto }
}

/** Caixa colorida de um aviso: ícone, título, texto e hora. */
@Composable
fun CaixaAviso(
    tipo: String,
    icone: ImageVector,
    titulo: String,
    texto: String? = null,
    rodape: String? = null,
    forte: Boolean = true,
    onClick: (() -> Unit)? = null,
    direita: (@Composable () -> Unit)? = null,
) {
    val (fundo, cor) = corAviso(tipo)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(fundo)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        IconeNegrito(icone, contentDescription = null, tint = cor, size = 19.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(titulo, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = if (forte) FontWeight.Bold else FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            if (!texto.isNullOrBlank()) Text(texto, fontSize = 13.sp, lineHeight = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!rodape.isNullOrBlank()) Text(rodape, fontSize = 12.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        direita?.invoke()
    }
}

/** Uma coluna de cotação (grão ou moeda) num bloco interno: nome, preço e variação. */
@Composable
fun BlocoCotacao(nome: String, valor: String, variacao: Double?, modifier: Modifier = Modifier, extra: (@Composable () -> Unit)? = null) {
    Box(modifier) {
        com.bragro.mobile.ui.domain.BlocoInterno(modifier = Modifier.fillMaxHeight(), espaco = 2.dp, recuo = 4.dp) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(nome, fontSize = 13.sp, lineHeight = 16.sp, maxLines = 2, textAlign = TextAlign.Center)
                Text(valor, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                if (variacao != null) VariacaoCor(variacao) else Text("estável", fontSize = 11.5.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                extra?.invoke()
            }
        }
    }
}

@Composable
fun VariacaoCor(pct: Double, casas: Int = 2, comSeta: Boolean = true) {
    val subiu = pct >= 0
    val cor = if (subiu) MaterialTheme.colorScheme.primary else corNumeroInicio()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (comSeta) IconeNegrito(if (subiu) Icons.Outlined.TrendingUp else Icons.Outlined.TrendingDown, contentDescription = if (subiu) "Subiu" else "Desceu", tint = cor, size = 14.dp)
        Text((if (subiu) "+" else "−") + String.format(java.util.Locale("pt", "BR"), "%.${casas}f", kotlin.math.abs(pct)) + "%", fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold, color = cor, maxLines = 1, softWrap = false)
    }
}

/** "Sua média" compacta dentro da coluna do grão. */
@Composable
fun MediaCompacta(media: Double?, cotacao: Double, formatar: (Double) -> String) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 3.dp))
    Text("Sua média", fontSize = 11.5.sp, lineHeight = 14.sp, color = muted, maxLines = 1)
    if (media == null) {
        Text("sem vendas", fontSize = 12.5.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        return
    }
    Text(formatar(media), fontSize = 12.5.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
    if (cotacao > 0) VariacaoCor((media - cotacao) / cotacao * 100, casas = 1, comSeta = false)
}

/** Número curto: 2,19 mi · 199,4 mil · 850,00 */
fun valorCurto(v: Double): String {
    val br = java.util.Locale("pt", "BR")
    val a = kotlin.math.abs(v)
    return when {
        a >= 1_000_000 -> String.format(br, "%.2f", v / 1_000_000) + " mi"
        a >= 10_000 -> String.format(br, "%.1f", v / 1_000) + " mil"
        else -> String.format(br, "%,.2f", v)
    }
}

/** Painel de baixo do modo "Personalizar": tamanho e lugar do bloco escolhido, em botões. */
@Composable
fun PainelAjusteBloco(
    nome: String,
    fracao: Float,
    altura: Int, // 0 baixa, 1 média (natural), 2 alta, -1 livre
    onFracao: (Float) -> Unit,
    onAltura: (Int) -> Unit,
    /** false = bloco que abre e fecha: a altura é a do conteúdo. */
    comAltura: Boolean = true,
    onMover: (String) -> Unit, // sobe, desce, esquerda, direita, comeco, fim
    onEsconder: () -> Unit,
    onFechar: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Surface(color = com.bragro.mobile.ui.theme.blocoCor(), shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp), shadowElevation = 12.dp, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(nome, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
                IconButton(onClick = onEsconder, modifier = Modifier.size(40.dp)) { IconeNegrito(Icons.Outlined.VisibilityOff, contentDescription = "Esconder este bloco", tint = corAtencao(), size = 22.dp) }
                IconButton(onClick = onFechar, modifier = Modifier.size(40.dp)) { IconeNegrito(Icons.Outlined.Close, contentDescription = "Fechar o ajuste", tint = cs.onSurface, size = 22.dp) }
            }
            Text("Largura", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("¼" to 0.25f, "⅓" to 1f / 3f, "½" to 0.5f, "⅔" to 2f / 3f, "Toda" to 1f).forEach { (r, f) ->
                    BotaoEscolha(r, kotlin.math.abs(fracao - f) < 0.02f, Modifier.weight(1f)) { onFracao(f) }
                }
            }
            if (comAltura) Text("Altura", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            if (comAltura) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("Baixa", "Média", "Alta").forEachIndexed { i, r -> BotaoEscolha(r, altura == i, Modifier.weight(1f)) { onAltura(i) } }
            }
            Text("Posição", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf(
                    Triple(Icons.Outlined.ArrowUpward, "Subir", "sobe"),
                    Triple(Icons.Outlined.ArrowDownward, "Descer", "desce"),
                    Triple(com.bragro.mobile.ui.domain.IconesVazados.SetaEsquerda, "Para a esquerda", "esquerda"),
                    Triple(com.bragro.mobile.ui.domain.IconesVazados.SetaDireita, "Para a direita", "direita"),
                    Triple(Icons.Outlined.VerticalAlignTop, "Para o começo", "comeco"),
                    Triple(Icons.Outlined.VerticalAlignBottom, "Para o fim", "fim"),
                ).forEach { (ic, n, a) ->
                    IconButton(onClick = { onMover(a) }, modifier = Modifier.size(48.dp)) { IconeNegrito(ic, contentDescription = n, tint = cs.onSurface, size = 23.dp) }
                }
            }
        }
    }
}

@Composable
private fun BotaoEscolha(texto: String, ligado: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val forma = RoundedCornerShape(10.dp)
    val (corT, fundo) = if (ligado) com.bragro.mobile.ui.theme.corEscolhido() else MaterialTheme.colorScheme.onSurface to com.bragro.mobile.ui.theme.blocoCor()
    Box(
        modifier.heightIn(min = 44.dp).then(com.bragro.mobile.ui.theme.haloBloco(forma, if (ligado) 0 else -1)).clip(forma).background(fundo).clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) { Text(texto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = corT, textAlign = TextAlign.Center) }
}

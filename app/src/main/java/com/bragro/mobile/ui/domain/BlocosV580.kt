package com.bragro.mobile.ui.domain

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * v580 (mockup de 55 telas aprovado) -- peças comuns das telas novas:
 * bloco 3D dentro de bloco 3D (um contorno só em cada), nome em cima do valor,
 * nome à esquerda e valor à direita, e atalhos do cabeçalho.
 */

/** Bloco interno em relevo (dentro de outro bloco). */
@Composable
fun BlocoInterno(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, espaco: Dp = 8.dp, recuo: Dp = 12.dp, tom: Int? = null, conteudo: @Composable ColumnScope.() -> Unit) {
    androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.theme.LocalInsideCard provides true, com.bragro.mobile.ui.theme.LocalTomBloco provides tom) {
        com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth().then(modifier), shape = RoundedCornerShape(14.dp)) {
            Column(
                Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable { onClick() } else Modifier).padding(horizontal = recuo, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(espaco),
                content = conteudo,
            )
        }
    }
}

/** v582/v584 (regra geral) -- cor automática do valor: verde certo, amarelo atenção, laranja problema.
 * As regras moram em TomDoValor.kt. Sem regra = cor do texto. */
@Composable
fun corDoValor(nome: String, valor: String): Color = tomDoValor(nome, valor)?.let { corStatus(it) } ?: Color.Unspecified

/** v587 -- tom (0 verde, 1 amarelo, 2 laranja) da cor de um valor, para pintar o bloco dele. */
@Composable
fun tomDaCor(cor: Color): Int? = when (cor) { Color.Unspecified -> null; corStatus(0) -> 0; corStatus(1) -> 1; corStatus(2) -> 2; else -> null }

/** Nome pequeno em cima, valor em negrito embaixo. */
@Composable
fun NomeValor(nome: String, valor: String, modifier: Modifier = Modifier, cor: Color = Color.Unspecified, centro: Boolean = false) {
    // v588 (regra geral) -- valor sempre à direita; só observações e textos corridos à esquerda. O nome nunca é cortado.
    val direita = !centro && !com.bragro.mobile.ui.theme.textoCorrido(nome)
    // v588 -- custo nunca em verde.
    val corV = cor.takeOrElse { corDoValor(nome, valor) }.let { if (semVerde(nome) && it == corStatus(0)) Color.Unspecified else it }
    Column(modifier, horizontalAlignment = if (centro) Alignment.CenterHorizontally else Alignment.Start, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        com.bragro.mobile.ui.i18n.Text(nome, fontSize = 11.5.sp, lineHeight = 14.sp, color = if (tomDaCor(corV) != null) corV else MaterialTheme.colorScheme.onSurfaceVariant, textAlign = if (centro) TextAlign.Center else TextAlign.Start)
        Text(semQuebra(valor), modifier = Modifier.fillMaxWidth(), fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, color = corV.takeOrElse { MaterialTheme.colorScheme.onSurface }, textAlign = if (centro) TextAlign.Center else if (direita) TextAlign.End else TextAlign.Start)
    }
}

/** Nome à esquerda, valor em negrito à direita (na margem). */
@Composable
fun LinhaValor(nome: String, valor: String, modifier: Modifier = Modifier, cor: Color = Color.Unspecified, tamanho: Float = 13f, peso: FontWeight = FontWeight.Bold) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        com.bragro.mobile.ui.i18n.Text(nome, fontSize = tamanho.sp, lineHeight = (tamanho * 1.3f).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(semQuebra(valor), fontSize = tamanho.sp, fontWeight = peso, color = cor.takeOrElse { corDoValor(nome, valor).takeOrElse { MaterialTheme.colorScheme.onSurface } }, textAlign = TextAlign.End, maxLines = 1, softWrap = false)
    }
}

/** Título do bloco (negrito) com o que vier à direita (ícones ou valor). */
@Composable
fun TituloBloco(titulo: String, modifier: Modifier = Modifier, tamanho: Float = 15f, direita: @Composable RowScope.() -> Unit = {}) {
    Row(modifier.fillMaxWidth().heightIn(min = 22.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(titulo, fontSize = tamanho.sp, lineHeight = (tamanho * 1.25f).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        direita()
    }
}

/** Pares nome/valor em [colunas] colunas; em blocos internos quando [emBlocos]. */
@Composable
fun GradeValores(pares: List<Pair<String, String>>, colunas: Int = 2, emBlocos: Boolean = true, centro: Boolean = false, espaco: Dp = 8.dp, cor: @Composable (String, String) -> Color = { _, _ -> Color.Unspecified }) {
    Column(verticalArrangement = Arrangement.spacedBy(if (emBlocos) 10.dp else 8.dp)) {
        // v586 (mockup aprovado, item 1) -- valor comprido usa a linha toda; o que sobra sozinho também.
        val linhas = if (colunas != 2) pares.withIndex().chunked(colunas) else buildList {
            var solto: IndexedValue<Pair<String, String>>? = null
            pares.withIndex().forEach { p ->
                val ant = solto
                if (p.value.second.length > 24) add(listOf(p)) else if (ant == null) solto = p else { add(listOf(ant, p)); solto = null }
            }
            solto?.let { add(listOf(it)) }
        }
        linhas.forEach { linha ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(espaco)) {
                linha.forEach { (_, par) ->
                    val (n, v) = par
                    val corV = cor(n, v).takeOrElse { corDoValor(n, v) }
                    if (emBlocos) Box(Modifier.weight(1f)) {
                        BlocoInterno(modifier = Modifier.fillMaxHeight(), recuo = 9.dp, tom = tomDaCor(corV) ?: -1) { NomeValor(n, v, Modifier.fillMaxWidth(), corV, centro) }
                    } else NomeValor(n, v, Modifier.weight(1f), corV, centro)
                }
            }
        }
    }
}

/** v586 -- um item em bloco próprio: nome e quantidade à esquerda, valor à direita. */
@Composable
fun BlocoLinha(titulo: String, detalhe: String?, valor: String, cor: Color = Color.Unspecified, onClick: (() -> Unit)? = null) {
    BlocoInterno(onClick = onClick, recuo = 10.dp, tom = tomDaCor(cor) ?: -1) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(titulo, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                if (!detalhe.isNullOrBlank()) Text(detalhe, fontSize = 12.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (valor.isNotBlank()) Text(valor, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = cor.takeOrElse { MaterialTheme.colorScheme.onSurface }, maxLines = 1, softWrap = false)
        }
    }
}

/** Lápis e lixeira laranja, na linha do título do bloco. */
@Composable
fun EditarExcluir(onEditar: (() -> Unit)?, onExcluir: (() -> Unit)?, confirmarNaLinha: Boolean = true) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (onEditar != null) androidx.compose.material3.IconButton(onClick = onEditar, modifier = Modifier.size(30.dp)) {
            IconeNegrito(Icons.Outlined.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.onSurface, size = 16.dp)
        }
        if (onExcluir != null) {
            if (confirmarNaLinha) ExcluirInline(onConfirm = onExcluir, tamanhoBotao = 30.dp)
            else androidx.compose.material3.IconButton(onClick = onExcluir, modifier = Modifier.size(30.dp)) {
                IconeNegrito(Icons.Outlined.Delete, contentDescription = "Excluir", tint = corAtencao(), size = 16.dp)
            }
        }
    }
}

/** v590 (mockup aprovado) -- botões grandes no pé da janela do registro. */
@Composable
fun BotoesRegistro(onEditar: () -> Unit, onDuplicar: () -> Unit, onExcluir: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        com.bragro.mobile.ui.login.BotaoGrande("Editar", Icons.Outlined.Edit, Modifier.fillMaxWidth(), principal = true, onClick = onEditar)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            com.bragro.mobile.ui.login.BotaoGrande("Duplicar", Icons.Outlined.ContentCopy, Modifier.weight(1f), fundo = com.bragro.mobile.ui.theme.cores().principal, cor = com.bragro.mobile.ui.theme.cores().texto, onClick = onDuplicar)
            com.bragro.mobile.ui.login.BotaoGrande("Excluir", Icons.Outlined.Delete, Modifier.weight(1f), fundo = com.bragro.mobile.ui.theme.LaranjaExcluir, cor = com.bragro.mobile.ui.theme.LetraLaranja, onClick = onExcluir)
        }
    }
}

/** Selo do grupo como ÍCONE (tocar mostra o texto num balão). */
@Composable
fun SeloIcone(texto: String, tom: String) {
    val limpo = exibirTexto(texto)
    val frete = texto.contains("FRETE", ignoreCase = true)
    val cor = when (tom) { "ok" -> MaterialTheme.colorScheme.primary; "pend" -> corAtencao(); else -> MaterialTheme.colorScheme.onSurfaceVariant }
    com.bragro.mobile.ui.theme.IconeBalao(limpo, Modifier.padding(start = 2.dp)) {
        if (frete) IconeNegrito(Icons.Outlined.LocalShipping, contentDescription = limpo, tint = if (texto.contains("SEM", ignoreCase = true)) MaterialTheme.colorScheme.onSurfaceVariant else cor, size = 18.dp)
        else IconeStatus(if (tom == "ok") 0 else if (tom == "pend") 2 else 3, size = 18.dp, descricao = limpo)
    }
}

/** Atalho do cabeçalho: só o ícone; segurar mostra o nome no balão. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun AtalhoTopo(icone: ImageVector, nome: String, cor: Color = Color.Unspecified, ativo: Boolean = false, girando: Boolean = false, aviso: String? = null, onAvisoFechar: () -> Unit = {}, onClick: () -> Unit) {
    var balao by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    Box(
        Modifier.size(40.dp).clip(RoundedCornerShape(9.dp))
            // v582 (mockup aprovado) -- sem fundo verde: ligado, o próprio ícone fica verde.
            .combinedClickable(onClick = onClick, onLongClick = { balao = true }),
        contentAlignment = Alignment.Center,
    ) {
        BalaoNomeIcone(nome, balao, abaixo = true) { balao = false }
        if (aviso != null) BalaoNomeIcone(aviso, true, abaixo = true) { onAvisoFechar() }
        Box(Modifier.girar(girando)) {
            IconeNegrito(icone, contentDescription = nome, tint = if (ativo) MaterialTheme.colorScheme.primary else if (cor == Color.Unspecified) MaterialTheme.colorScheme.onSurface else cor, size = 21.dp)
        }
    }
}

/** ⊕ pequeno elevado sobre um ícone (todo "+" do app é ⊕). */
@Composable
fun MaisElevado(modifier: Modifier = Modifier) {
    Box(modifier.background(MaterialTheme.colorScheme.background, CircleShape)) {
        IconeNegrito(Icons.Outlined.AddCircleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, size = 12.dp)
    }
}

/** Botão em bloco 3D verde claro (ícone + nome centralizados). */
@Composable
fun BotaoBloco(texto: String, icone: ImageVector?, modifier: Modifier = Modifier, enabled: Boolean = true, destaque: Boolean = true, cor: Color = Color.Unspecified, azul: Boolean = false, onClick: () -> Unit) {
    val forma = RoundedCornerShape(14.dp)
    val (corT, fundo) = if (azul) com.bragro.mobile.ui.theme.paletaTom(3).let { it.texto to it.fundo } else if (destaque) com.bragro.mobile.ui.theme.corEscolhido() else MaterialTheme.colorScheme.onSurface to com.bragro.mobile.ui.theme.blocoCor()
    val c = (if (cor == Color.Unspecified) corT else cor).copy(alpha = if (enabled) 1f else 0.5f)
    Row(
        modifier.fillMaxWidth().heightIn(min = 50.dp).then(com.bragro.mobile.ui.theme.haloBloco(forma, if (azul) 3 else if (destaque) 0 else -1)).clip(forma).background(fundo)
            .clickable(enabled = enabled) { onClick() }.padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        if (icone != null) { IconeNegrito(icone, contentDescription = null, tint = c, size = 17.dp); Spacer(Modifier.width(8.dp)) }
        com.bragro.mobile.ui.i18n.Text(texto, color = c, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
    }
}

/** Linha fina que separa partes dentro do mesmo bloco. */
@Composable
fun LinhaFina(modifier: Modifier = Modifier) = androidx.compose.material3.HorizontalDivider(modifier, color = MaterialTheme.colorScheme.outlineVariant)

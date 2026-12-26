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
fun BlocoInterno(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, espaco: Dp = 8.dp, recuo: Dp = 12.dp, conteudo: @Composable ColumnScope.() -> Unit) {
    androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.theme.LocalInsideCard provides true) {
        com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth().then(modifier), shape = RoundedCornerShape(9.dp)) {
            Column(
                Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable { onClick() } else Modifier).padding(horizontal = recuo, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(espaco),
                content = conteudo,
            )
        }
    }
}

private val PALAVRAS_OK = Regex("^(finalizad|conclu|pag[oa]$|pag[oa] |recebid|quitad|ativ[oa]$|v[aá]lid|registrad|atendid|entregue|em dia|ok$|conferid|autorizad|emitid|lucro|dentro|em pastejo|irrigando|melhor|aprovad|sim$)", RegexOption.IGNORE_CASE)
private val PALAVRAS_LEMBRETE = Regex("^(pendente|aguardando|em aberto|abert[oa]$|a pagar|a receber|a vencer|em car[eê]ncia|repor|reavaliar|em andamento|andamento|parcial|sem frete|sem nota|prox)", RegexOption.IGNORE_CASE)
private val PALAVRAS_ATENCAO = Regex("^(vencid|atrasad|falta|cr[ií]tic|cancelad|preju[ií]zo|acima|estour|sem seguro|parad[oa]|rejeitad|negativ)", RegexOption.IGNORE_CASE)
private val NOMES_DESTAQUE = Regex("^(colhid|[aá]rea|entregue|l[ií]quido|peso l[ií]quido|produtiv|lota[cç])", RegexOption.IGNORE_CASE)

/** v582 (regra geral, item 10) -- cor automática do valor: situação (verde, amarelo ou laranja),
 * número negativo em laranja e o número principal do bloco em verde. Sem regra = cor do texto. */
@Composable
fun corDoValor(nome: String, valor: String): Color {
    val v = valor.trim()
    return when {
        v.isEmpty() || v == "—" || v == "--" -> Color.Unspecified
        Regex("^[-−](R\\$)? ?\\d.*").matches(v) -> corAtencao()
        PALAVRAS_ATENCAO.containsMatchIn(v) -> corStatus(2)
        PALAVRAS_LEMBRETE.containsMatchIn(v) -> corStatus(1)
        PALAVRAS_OK.containsMatchIn(v) -> MaterialTheme.colorScheme.primary
        NOMES_DESTAQUE.containsMatchIn(nome.trim()) && v.firstOrNull()?.let { it.isDigit() || it == 'R' } == true && !v.startsWith("0 ") && v != "0" -> MaterialTheme.colorScheme.primary
        else -> Color.Unspecified
    }
}

/** Nome pequeno em cima, valor em negrito embaixo. */
@Composable
fun NomeValor(nome: String, valor: String, modifier: Modifier = Modifier, cor: Color = Color.Unspecified, centro: Boolean = false) {
    Column(modifier, horizontalAlignment = if (centro) Alignment.CenterHorizontally else Alignment.Start, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        com.bragro.mobile.ui.i18n.Text(nome, fontSize = 11.5.sp, lineHeight = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(semQuebra(valor), fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, color = cor.takeOrElse { corDoValor(nome, valor).takeOrElse { MaterialTheme.colorScheme.onSurface } }, textAlign = if (centro) TextAlign.Center else TextAlign.Start)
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
fun GradeValores(pares: List<Pair<String, String>>, colunas: Int = 2, emBlocos: Boolean = false, centro: Boolean = false, espaco: Dp = 8.dp, cor: @Composable (String, String) -> Color = { _, _ -> Color.Unspecified }) {
    Column(verticalArrangement = Arrangement.spacedBy(if (emBlocos) 10.dp else 8.dp)) {
        pares.chunked(colunas).forEach { linha ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(espaco)) {
                linha.forEach { (n, v) ->
                    if (emBlocos) Box(Modifier.weight(1f)) {
                        BlocoInterno(modifier = Modifier.fillMaxHeight(), recuo = 9.dp) { NomeValor(n, v, Modifier.fillMaxWidth(), cor(n, v), centro) }
                    } else NomeValor(n, v, Modifier.weight(1f), cor(n, v), centro)
                }
                repeat(colunas - linha.size) { Spacer(Modifier.weight(1f)) }
            }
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
fun BotaoBloco(texto: String, icone: ImageVector?, modifier: Modifier = Modifier, enabled: Boolean = true, destaque: Boolean = true, cor: Color = Color.Unspecified, onClick: () -> Unit) {
    val forma = RoundedCornerShape(10.dp)
    val (corT, fundo) = if (destaque) com.bragro.mobile.ui.theme.corEscolhido() else MaterialTheme.colorScheme.onSurface to com.bragro.mobile.ui.theme.blocoCor()
    val c = (if (cor == Color.Unspecified) corT else cor).copy(alpha = if (enabled) 1f else 0.5f)
    Row(
        modifier.fillMaxWidth().heightIn(min = 44.dp).then(com.bragro.mobile.ui.theme.haloBloco(forma, if (destaque) 0 else -1)).clip(forma).background(fundo)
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

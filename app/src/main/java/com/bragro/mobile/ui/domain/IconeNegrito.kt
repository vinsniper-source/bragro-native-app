package com.bragro.mobile.ui.domain

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.outlined.RadioButtonUnchecked

import androidx.compose.material.icons.outlined.CheckCircle

import androidx.compose.material.icons.outlined.Save
import androidx.compose.ui.graphics.vector.path
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription

/**
 * v22 -- ícone de contorno com traço mais grosso ("negrito" minimalista):
 * o mesmo desenho repetido com deslocamentos de fração de dp engrossa o
 * traço sem preencher o ícone.
 */
/** v23 -- false no corpo do Início: lá os ícones ficam no traço fino. */
val LocalIconeNegrito = androidx.compose.runtime.compositionLocalOf { true }

@Composable
fun IconeNegrito(icon: ImageVector, contentDescription: String?, tint: Color, size: Dp, modifier: Modifier = Modifier) {
    // v460 (mockup v470 aprovado) -- no cabeçalho dos módulos os ícones crescem para o tamanho do Início.
    // v584 (mockup aprovado, item 8) -- no topo todos têm o MESMO tamanho; a câmera com a estrela de IA ocupa
    // menos da caixa, então cresce um pouco para parecer igual aos vizinhos.
    val sz = tamanhoIcone(icon, if (LocalEscalaIconeTopo.current > 1f && size >= 21.dp) 26.dp else size * LocalEscalaIconeTopo.current)
    // v582 (mockup aprovado) -- todo ícone do app é vazado e em negrito, com o desenho da plataforma.
    Icon(icon, contentDescription = contentDescription, tint = tint, modifier = modifier.size(sz))
}

/** v584 -- ajuste ótico: a câmera de IA desenha em 18 dos 24 pontos da caixa. */
fun tamanhoIcone(icon: ImageVector, size: Dp): Dp = if (icon.name.endsWith("FotoIA")) size * 1.125f else size

/** v460 (mockup v470 aprovado) -- escala dos ícones do cabeçalho dos módulos (1 = normal). */
val LocalEscalaIconeTopo = androidx.compose.runtime.compositionLocalOf { 1f }

/** v460 -- envolve os ícones do cabeçalho (actions) para ficarem do tamanho dos do Início. */
@Composable
fun IconesTopo(escopo: androidx.compose.foundation.layout.RowScope, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    androidx.compose.runtime.CompositionLocalProvider(LocalEscalaIconeTopo provides 1.2f) { escopo.content() }
}

/** v1.6.59 (site v302/v305) -- Salvar/Lançar como ✓ verde negrito (único
 * ícone verde). */
@Composable
fun SalvarIcone(onClick: () -> Unit, enabled: Boolean = true, loading: Boolean = false, descricao: String = "Salvar") {
    androidx.compose.material3.IconButton(onClick = onClick, enabled = enabled && !loading) {
        if (loading) androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        else IconeNegrito(
            // v473 (mockup aprovado, igual à plataforma v502) -- salvar = disquete;
            // o ✓ fica só para confirmar/aplicar/enviar.
            if (Regex("^(confirmar|aplicar|transferir|enviar|ok|concluir|emitir|publicar)", RegexOption.IGNORE_CASE).containsMatchIn(descricao))
                androidx.compose.material.icons.Icons.Outlined.CheckCircle else com.bragro.mobile.ui.domain.IconesVazados.Salvar,
            contentDescription = descricao,
            // v272 (site v315, itens 7 e 10) -- sempre no verde da plataforma.
            tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
            size = 26.dp,
        )
    }
}

/** ✕ fechar na cor do texto (substitui o botão Cancelar). */
@Composable
fun FecharIcone(onClick: () -> Unit, enabled: Boolean = true) {
    androidx.compose.material3.IconButton(onClick = onClick, enabled = enabled) {
        IconeNegrito(
            androidx.compose.material.icons.Icons.Outlined.Close,
            contentDescription = "Fechar",
            tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
            size = 22.dp,
        )
    }
}

/** v580 (mockup aprovado, regra geral) -- partes do título: "Novo · Módulo · Tipo" / "Editar · Módulo · Tipo"
 * viram ícone + módulo (título) + tipo (subtítulo). modo: 0 = nenhum, 1 = novo, 2 = editar. */
data class PartesTitulo(val modo: Int, val titulo: String, val sub: String?)

fun partesTitulo(t: String): PartesTitulo {
    val novo = Regex("^Nov[oa]( ·)? ", RegexOption.IGNORE_CASE)
    val editar = Regex("^Editar( ·)? ", RegexOption.IGNORE_CASE)
    val modo = if (novo.containsMatchIn(t)) 1 else if (editar.containsMatchIn(t)) 2 else 0
    val resto = t.replaceFirst(novo, "").replaceFirst(editar, "").trim().replaceFirstChar { it.uppercase() }
    val corte = resto.indexOf(" · ")
    val titulo = if (corte > 0) resto.substring(0, corte) else resto
    val sub = if (corte > 0) resto.substring(corte + 3).trim().replaceFirstChar { it.uppercase() } else null
    return PartesTitulo(modo, titulo, sub?.takeIf { it.isNotBlank() && !it.equals(titulo, ignoreCase = true) })
}

/** v580 -- ícone (novo/lápis) + título em negrito + subtítulo embaixo, quando houver um tipo dentro do módulo. */
@Composable
fun TituloDuplo(texto: String, modifier: Modifier = Modifier, maxSp: Float = 17f, dica: String? = null, folha: Boolean = true) {
    val p = partesTitulo(texto)
    val cor = androidx.compose.material3.MaterialTheme.colorScheme
    androidx.compose.foundation.layout.Row(modifier = modifier, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        if (p.modo == 1 && folha) NovoLancamentoIcone()
        if (p.modo == 2) {
            IconeNegrito(androidx.compose.material.icons.Icons.Outlined.Edit, contentDescription = "Editar", tint = cor.onSurface, size = 20.dp)
            androidx.compose.foundation.layout.Spacer(Modifier.size(8.dp))
        }
        androidx.compose.foundation.layout.Column(Modifier.weight(1f, fill = false)) {
            androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                androidx.compose.foundation.layout.Box(Modifier.weight(1f, fill = false)) { TituloAjustado(p.titulo, cor.onSurface, maxSp) }
                if (!dica.isNullOrBlank()) com.bragro.mobile.ui.theme.DicaInfo(dica)
            }
            if (p.sub != null) androidx.compose.material3.Text(
                p.sub, fontSize = 12.5.sp, lineHeight = 15.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                color = cor.onSurfaceVariant, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
    }
}

/** v580 -- título numa linha só: a letra diminui até caber (não corta a palavra). */
@Composable
private fun TituloAjustado(texto: String, cor: Color, maxSp: Float) {
    var tam by androidx.compose.runtime.remember(texto) { androidx.compose.runtime.mutableStateOf(maxSp) }
    androidx.compose.material3.Text(
        texto, color = cor, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = tam.sp, lineHeight = (tam * 1.2f).sp,
        maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        onTextLayout = { r -> if (r.hasVisualOverflow && tam > 12f) tam -= 0.5f },
    )
}

/** Título de janela com as ações (✓ e ✕) na mesma linha, à direita. */
@Composable
fun TituloJanela(titulo: String, onFechar: (() -> Unit)? = null, fecharEnabled: Boolean = true, dica: String? = null, divisoria: Boolean = false, acoes: @Composable () -> Unit = {}) {
    // v273 (mockup v328) -- título numa linha só, ⓘ quando há mensagem e os
    // ícones na mesma linha, à direita.
    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        androidx.compose.foundation.layout.Row(modifier = Modifier.weight(1f), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            // v580 (mockup aprovado) -- só o ícone (novo/lápis), sem a palavra; "Módulo · Tipo" vira título + subtítulo.
            TituloDuplo(titulo, modifier = Modifier.weight(1f, fill = false))
            if (!dica.isNullOrBlank()) com.bragro.mobile.ui.theme.DicaInfo(dica)
        }
        androidx.compose.runtime.CompositionLocalProvider(LocalIconeNegrito provides true) {
            acoes()
            // v491 (plataforma v536) -- divisória curta só antes do ✕.
            if (divisoria && onFechar != null) DivisoriaCurta()
            if (onFechar != null) FecharIcone(onFechar, fecharEnabled)
        }
    }
}

/** Na barra do topo (TopAppBar): ✓ verde alinhado com a seta/título. */
@Composable
fun SalvarTopo(onClick: () -> Unit, enabled: Boolean = true, loading: Boolean = false, descricao: String = "Salvar") {
    // v585 (mockup aprovado, itens 7 e 10) -- sem o espaço de 16 dp que descia o Salvar em 5 telas.
    SalvarIcone(onClick, enabled, loading, descricao)
}

/** v1.6.59 (site v289, item 15) -- excluir confirma na própria linha: a
 * lixeira vira "Excluir? Sim  Não" no mesmo lugar, sem janela por cima.
 * Volta sozinha depois de alguns segundos. */
@Composable
fun ExcluirInline(onConfirm: () -> Unit, tamanhoBotao: Dp = 28.dp, tamanhoIcone: Dp = 16.dp) {
    var confirmando by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    if (!confirmando) {
        androidx.compose.material3.IconButton(onClick = { confirmando = true }, modifier = Modifier.size(tamanhoBotao)) {
            Icon(androidx.compose.material.icons.Icons.Outlined.Delete, contentDescription = "Excluir registro", modifier = Modifier.size(tamanhoIcone), tint = corAtencao())
        }
        return
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(6000)
        confirmando = false
    }
    val laranja = corAtencao()
    androidx.compose.foundation.layout.Row(
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(horizontal = 4.dp),
    ) {
        val estilo = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
        androidx.compose.material3.Text("Excluir?", style = estilo, color = laranja)
        androidx.compose.material3.Text(
            "Sim", style = estilo, color = laranja,
            modifier = Modifier.clickable { confirmando = false; onConfirm() }.padding(vertical = 6.dp),
        )
        androidx.compose.material3.Text(
            "Não", style = estilo, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clickable { confirmando = false }.padding(vertical = 6.dp),
        )
    }
}

/**
 * v274 (mockup v329) -- ícone do módulo com um "+" elevado: novo lançamento.
 * Fica na linha do título (lista e formulário), na cor do texto.
 */
@Composable
fun NovoModuloIcone(domainId: String, onClick: (() -> Unit)? = null, icone: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    // v445 (mockup aprovado) -- adicionar em verde (claro/escuro); v444 -- submódulo usa o ícone próprio.
    val conteudo: @Composable () -> Unit = { NovoModuloIconeConteudo(domainId, icone) }
    // v468 (mockup v497, itens 1/11) -- sem o recorte redondo do IconButton (o "+" elevado aparecia cortado).
    if (onClick != null) BotaoTopo(onClick = onClick, descricao = "Novo lançamento") { conteudo() }
    else androidx.compose.foundation.layout.Box(Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) { conteudo() }
}


/** v478 -- desenho do ícone do módulo com o "+" elevado (sem o botão em volta). */
@Composable
fun NovoModuloIconeConteudo(domainId: String, icone: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    val verde = androidx.compose.material3.MaterialTheme.colorScheme.primary
    androidx.compose.foundation.layout.Box {
        IconeNegrito(icone ?: com.bragro.mobile.ui.home.domainIcon(domainId), contentDescription = null, tint = verde, size = 22.dp)
        MaisElevado(Modifier.align(androidx.compose.ui.Alignment.TopEnd).offset(x = 7.dp, y = (-6).dp)) // v580 -- todo "+" é ⊕
    }
}

/** v278 (mockups v335 itens 9 e 15) -- caixinha de marcar sem quadrado e sem
 * fundo: só o ✓, cinza desmarcado e verde marcado. `colors` é ignorado (fica
 * só pra trocar Checkbox(...) por VistoCheck(...) sem mexer nos argumentos). */
@Composable
fun VistoCheck(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") colors: Any? = null,
) {
    val cor = if (checked) androidx.compose.material3.MaterialTheme.colorScheme.primary
        else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    val icone: @Composable () -> Unit = {
        // v469 (mockup v498, item 10) -- ✓ em negrito para destacar.
        // v491 (plataforma v537) -- bolinha vazia desmarcado, bolinha com ✓ vazado marcado.
        IconeNegrito(if (checked) androidx.compose.material.icons.Icons.Outlined.CheckCircle else androidx.compose.material.icons.Icons.Outlined.RadioButtonUnchecked, contentDescription = if (checked) "Marcado" else "Desmarcado", tint = cor, size = 22.dp)
    }
    if (onCheckedChange != null) {
        androidx.compose.material3.IconButton(onClick = { onCheckedChange(!checked) }, enabled = enabled, modifier = modifier) { icone() }
    } else {
        androidx.compose.foundation.layout.Box(modifier = modifier.size(40.dp), contentAlignment = androidx.compose.ui.Alignment.Center) { icone() }
    }
}


/** v278 (mockup v336) -- ícone "novo lançamento": V vazado com seta na ponta.
 * Fica antes do título dos formulários de novo lançamento (não é botão). */
private fun androidx.compose.ui.graphics.vector.ImageVector.Builder.traco(corpo: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
    path(
        fill = null,
        stroke = androidx.compose.ui.graphics.SolidColor(androidx.compose.ui.graphics.Color.Black),
        strokeLineWidth = com.bragro.mobile.ui.theme.TRACO_FORTE,
        strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round,
        strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round,
        pathBuilder = corpo,
    )
}

val NovoLancamentoVetor: androidx.compose.ui.graphics.vector.ImageVector by lazy {
    androidx.compose.ui.graphics.vector.ImageVector.Builder(
        name = com.bragro.mobile.ui.theme.PREFIXO_FORTE + "NovoLancamento", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
    ).apply {
        // v279 (mockup v338) -- folha com a dobra no canto e o traço (imagem 8).
        traco { moveTo(4f, 3f); lineTo(15f, 3f); lineTo(20f, 8f); lineTo(20f, 21f); lineTo(4f, 21f); close() }
        traco { moveTo(15f, 3f); lineTo(15f, 8f); lineTo(20f, 8f) }
        // v281 (mockup v343) -- sem o traço diagonal: folha com dobra, como o do Word.
    }.build()
}

@Composable
fun NovoLancamentoIcone(modifier: Modifier = Modifier) {
    // v279 (mockup v338) -- ícone, tracinho e o título.
    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, modifier = modifier) {
        // v284 (mockup v356 itens 3/4) -- ícone e hífen em negrito, como o título.
        IconeNegrito(NovoLancamentoVetor, contentDescription = "Novo lançamento", tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface, size = 22.dp)
        // v491 (plataforma v542) -- sem o hífen: o título já traz "Novo · Módulo".
        androidx.compose.foundation.layout.Spacer(Modifier.size(6.dp))
    }
}

/** v468 (mockup v497, itens 1/11) -- botão do cabeçalho sem recorte: o "+" ou a estrela
 * elevados por cima do ícone aparecem inteiros. */
@Composable
fun BotaoTopo(onClick: () -> Unit, descricao: String? = null, conteudo: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(40.dp) // v582 -- mesma altura dos outros ícones do topo
            .clickable(
                interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = androidx.compose.material.ripple.rememberRipple(bounded = false, radius = 20.dp),
                onClick = onClick,
            )
            .then(if (descricao != null) Modifier.semantics { contentDescription = descricao } else Modifier),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) { conteudo() }
}

/** v286 (mockup v362b) -- estrela de 4 pontas (marca de IA), elevada sobre um ícone. */
@Composable
fun EstrelaIA(modifier: Modifier = Modifier, tamanho: Dp = 10.dp, cor: Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface) {
    androidx.compose.foundation.Canvas(modifier = modifier.size(tamanho)) {
        val w = size.width; val h = size.height; val cx = w / 2f; val cy = h / 2f; val k = 0.16f
        val p = androidx.compose.ui.graphics.Path().apply {
            moveTo(cx, 0f)
            quadraticBezierTo(cx + w * k, cy - h * k, w, cy)
            quadraticBezierTo(cx + w * k, cy + h * k, cx, h)
            quadraticBezierTo(cx - w * k, cy + h * k, 0f, cy)
            quadraticBezierTo(cx - w * k, cy - h * k, cx, 0f)
            close()
        }
        drawPath(p, cor)
    }
}


/** v491 (plataforma v536) -- divisória vertical curta (só dentro do bloco de ícones e antes do ✕). */
@Composable
fun DivisoriaCurta() {
    androidx.compose.foundation.layout.Box(
        Modifier.padding(horizontal = 4.dp).size(width = 1.dp, height = 20.dp)
            .background(androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)),
    )
}

/** v491 (plataforma v543) -- janela de confirmação com ícones na linha do título: lixeira
 * laranja (excluir) ou bolinha com ✓ verde (confirmar), divisória curta e ✕ cancela. */
@Composable
fun ConfirmarJanela(
    titulo: String,
    texto: String?,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    excluir: Boolean = true,
    enabled: Boolean = true,
) {
    com.bragro.mobile.ui.theme.JanelaApp(
        onDismissRequest = onCancelar,
        title = { TituloJanela(titulo, onFechar = onCancelar) },
        text = { if (texto != null) androidx.compose.material3.Text(texto) },
        // v590 (mockup aprovado) -- botões grandes, com o nome da ação.
        confirmButton = {
            androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                com.bragro.mobile.ui.login.BotaoGrande("Cancelar", null, Modifier.weight(1f), fundo = com.bragro.mobile.ui.theme.cores().principal, cor = com.bragro.mobile.ui.theme.cores().texto, onClick = onCancelar)
                if (excluir) com.bragro.mobile.ui.login.BotaoGrande("Excluir", androidx.compose.material.icons.Icons.Outlined.Delete, Modifier.weight(1f), enabled = enabled, fundo = com.bragro.mobile.ui.theme.LaranjaExcluir, cor = com.bragro.mobile.ui.theme.LetraLaranja, onClick = onConfirmar)
                else com.bragro.mobile.ui.login.BotaoGrande("Confirmar", androidx.compose.material.icons.Icons.Outlined.CheckCircle, Modifier.weight(1f), enabled = enabled, principal = true, onClick = onConfirmar)
            }
        },
    )
}

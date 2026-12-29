package com.bragro.mobile.ui.theme

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.getValue
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.background
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** v143 (mockup aprovado, opção B) -- regra geral do app: campo como linha
 * ("nome ______"), sem caixa. Todas as telas importam esta função com o
 * nome `OutlinedTextField` (mesmos parâmetros do Material 3), então trocar
 * aqui troca o app inteiro. Por baixo é o `TextField` do Material 3, que já
 * desenha só a linha embaixo; fundo transparente, linha cinza e verde no
 * foco (cores de [appFieldColors]). */

/** Cor da linha embaixo do campo (mesma da plataforma, --linha-campo). */
@Composable
fun linhaCampoColor(): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0xFF2A3340) else Color(0xFFE2E8F0)

/** v588 (mockup aprovado) -- tamanho dos campos: tela de formulário no tamanho da imagem; dentro de
 * bloco ou janela, um pouco menor para caber. */
internal const val ESCALA_BLOCO = 0.8f
val LocalEscalaCampo = compositionLocalOf { ESCALA_BLOCO }
data class MedidaCampo(val rotulo: Float, val valor: Float, val altura: androidx.compose.ui.unit.Dp, val canto: androidx.compose.ui.unit.Dp, val margem: androidx.compose.ui.unit.Dp, val espaco: androidx.compose.ui.unit.Dp)
@Composable
fun medidaCampo(): MedidaCampo = when {
    LocalCampoCompacto.current -> MedidaCampo(11.5f, 13f, 38.dp, 7.dp, 8.dp, 3.dp)
    LocalEscalaCampo.current >= 1f -> MedidaCampo(18.5f, 20f, 58.dp, 11.dp, 16.dp, 9.dp)
    else -> MedidaCampo(14f, 16f, 46.dp, 9.dp, 12.dp, 6.dp)
}

/** v588 -- cor do nome do campo (dentro de grupo colorido segue a cor do grupo). */
@Composable
fun corRotulo(): Color = MaterialTheme.colorScheme.let { cs ->
    if (LocalTomCampo.current >= 0) cs.onSurfaceVariant
    else if (cs.background == Color(0xFF000000)) Color(0xFFF1F5F9) else if (cs.background == Color(0xFFFFFFFF)) Color(0xFF1E293B) else cs.onSurfaceVariant
}

/** v588 (regra geral do usuário) -- todo campo à direita; só texto corrido (observações, diagnóstico,
 * informações, descrição...) à esquerda. */
internal fun textoCorrido(nome: String?): Boolean = nome != null && TEXTO_CORRIDO.containsMatchIn(nome.trim())
private val TEXTO_CORRIDO = Regex("^(observa|obs\\b|diagn[oó]stic|informa[cç]|descri[cç]|anota|coment|mensagem|motivo|justific|recomenda|orienta|hist[oó]rico|detalhe|parecer|relato)", RegexOption.IGNORE_CASE)

/** v588 -- nome do campo que está sendo desenhado (para saber o lado do valor). */
val LocalNomeCampo = compositionLocalOf<String?> { null }
/** v588 -- o Text do rótulo escreve aqui o nome que mostrou. */
val LocalNomeLido = compositionLocalOf<androidx.compose.runtime.MutableState<String?>?> { null }

/** true = o nome do campo já está escrito ao lado (formulários de registro),
 * então o campo não repete o rótulo dentro dele. */
val LocalNomeAoLado = compositionLocalOf { false }
/** v216 -- telas que mantêm o campo antigo (rótulo dentro), ex.: login. */
val LocalCampoClassico = compositionLocalOf { false }

/** v175 (mockup aprovado) -- true = campo com lista: sem setinha; a linha vai
 * até a ponta e ganha uma pequena dobra vertical na ponta direita. */
val LocalCampoLista = compositionLocalOf { false }

/** v580 -- célula pequena (cotação): letra 13 e ícone menor, para caberem três por linha. */
val LocalCampoCompacto = compositionLocalOf { false }

/** Espaço da coluna de ícones (calendário): 6 dp + 28 dp. Campos sem ícone
 * reservam o mesmo espaço, então todas as linhas terminam no mesmo ponto. */
private val COLUNA_ICONE = 34.dp

private val SEM_CANTO: Shape = RoundedCornerShape(0.dp)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun LinhaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    shape: Shape = SEM_CANTO,
    colors: TextFieldColors = appFieldColors(),
) {
    if (label != null && !LocalNomeAoLado.current && !LocalCampoClassico.current) {
        // v216 (mockup aprovado) -- regra geral também nas janelas: nome
        // pequeno em cima, linha embaixo e conteúdo à direita (o rótulo sai
        // de dentro do campo, então nada fica cortado por ícone).
        val med = medidaCampo()
        val lido = remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
        Column(modifier, verticalArrangement = Arrangement.spacedBy(med.espaco)) {
            androidx.compose.material3.ProvideTextStyle(TextStyle(fontSize = med.rotulo.sp, fontWeight = FontWeight.Medium, color = corRotulo())) { CompositionLocalProvider(LocalRotuloCampo provides true, LocalNomeLido provides lido) { label() } }
            CompositionLocalProvider(LocalNomeAoLado provides true, LocalNomeCampo provides (lido.value ?: LocalNomeCampo.current)) {
                LinhaTextField(
                    value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(), enabled = enabled, readOnly = readOnly,
                    textStyle = textStyle, label = null, placeholder = null /* v219 -- sem textos de exemplo */, leadingIcon = leadingIcon, trailingIcon = trailingIcon,
                    prefix = prefix, suffix = suffix, supportingText = supportingText, isError = isError, visualTransformation = visualTransformation,
                    keyboardOptions = keyboardOptions, keyboardActions = keyboardActions, singleLine = singleLine, maxLines = maxLines, minLines = minLines,
                    interactionSource = interactionSource, shape = shape, colors = colors,
                )
            }
        }
        return
    }
    if (LocalNomeAoLado.current) {
        // v147 (opção A) -- dentro do formulário: linha colada no texto.
        // v588 (regra geral) -- campo sempre à direita; só observações e textos corridos à esquerda.
        val esquerda = LocalValorEsquerda.current || textoCorrido(LocalNomeCampo.current) || (!singleLine && minLines > 1)
        CompositionLocalProvider(LocalValorEsquerda provides esquerda) {
        val st = textStyle.merge(TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = medidaCampo().valor.sp, textAlign = if (esquerda) androidx.compose.ui.text.style.TextAlign.Start else androidx.compose.ui.text.style.TextAlign.End)) // v273 (mockup v328) -- valor à direita; Configurações (contas/login) à esquerda
        BasicTextField(
            value = value, onValueChange = onValueChange, modifier = modifier.fillMaxWidth(), enabled = enabled, readOnly = readOnly,
            textStyle = st, cursorBrush = SolidColor(MaterialTheme.colorScheme.primary), visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions, keyboardActions = keyboardActions, singleLine = singleLine, maxLines = maxLines, minLines = minLines,
            interactionSource = interactionSource,
            decorationBox = { inner ->
                // v159 (mockup aprovado) -- decoração própria: setinha/calendário
                // pequenos em cima da linha (o padrão do Material reserva 48 dp
                // para o ícone e empurrava a linha para longe do nome).
                DecoracaoLinha(value.isEmpty(), inner, placeholder, leadingIcon, trailingIcon, prefix, suffix, supportingText, isError, enabled, interactionSource, numero(keyboardOptions, trailingIcon))
            },
        )
        }
        return
    }
    TextField(
        value = value, onValueChange = onValueChange, modifier = modifier, enabled = enabled, readOnly = readOnly,
        textStyle = textStyle, label = if (LocalNomeAoLado.current) null else label, placeholder = placeholder,
        leadingIcon = leadingIcon, trailingIcon = trailingIcon, prefix = prefix, suffix = suffix,
        supportingText = supportingText, isError = isError, visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions, keyboardActions = keyboardActions, singleLine = singleLine,
        maxLines = maxLines, minLines = minLines, interactionSource = interactionSource, shape = SEM_CANTO, colors = colors,
    )
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun LinhaTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    shape: Shape = SEM_CANTO,
    colors: TextFieldColors = appFieldColors(),
) {
    if (label != null && !LocalNomeAoLado.current && !LocalCampoClassico.current) {
        // v216 (mockup aprovado) -- regra geral também nas janelas: nome
        // pequeno em cima, linha embaixo e conteúdo à direita (o rótulo sai
        // de dentro do campo, então nada fica cortado por ícone).
        val med = medidaCampo()
        val lido = remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
        Column(modifier, verticalArrangement = Arrangement.spacedBy(med.espaco)) {
            androidx.compose.material3.ProvideTextStyle(TextStyle(fontSize = med.rotulo.sp, fontWeight = FontWeight.Medium, color = corRotulo())) { CompositionLocalProvider(LocalRotuloCampo provides true, LocalNomeLido provides lido) { label() } }
            CompositionLocalProvider(LocalNomeAoLado provides true, LocalNomeCampo provides (lido.value ?: LocalNomeCampo.current)) {
                LinhaTextField(
                    value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(), enabled = enabled, readOnly = readOnly,
                    textStyle = textStyle, label = null, placeholder = null /* v219 -- sem textos de exemplo */, leadingIcon = leadingIcon, trailingIcon = trailingIcon,
                    prefix = prefix, suffix = suffix, supportingText = supportingText, isError = isError, visualTransformation = visualTransformation,
                    keyboardOptions = keyboardOptions, keyboardActions = keyboardActions, singleLine = singleLine, maxLines = maxLines, minLines = minLines,
                    interactionSource = interactionSource, shape = shape, colors = colors,
                )
            }
        }
        return
    }
    if (LocalNomeAoLado.current) {
        // v147 (opção A) -- dentro do formulário: linha colada no texto.
        // v588 (regra geral) -- campo sempre à direita; só observações e textos corridos à esquerda.
        val esquerda = LocalValorEsquerda.current || textoCorrido(LocalNomeCampo.current) || (!singleLine && minLines > 1)
        CompositionLocalProvider(LocalValorEsquerda provides esquerda) {
        val st = textStyle.merge(TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = medidaCampo().valor.sp, textAlign = if (esquerda) androidx.compose.ui.text.style.TextAlign.Start else androidx.compose.ui.text.style.TextAlign.End)) // v273 (mockup v328) -- valor à direita; Configurações (contas/login) à esquerda
        BasicTextField(
            value = value, onValueChange = onValueChange, modifier = modifier.fillMaxWidth(), enabled = enabled, readOnly = readOnly,
            textStyle = st, cursorBrush = SolidColor(MaterialTheme.colorScheme.primary), visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions, keyboardActions = keyboardActions, singleLine = singleLine, maxLines = maxLines, minLines = minLines,
            interactionSource = interactionSource,
            decorationBox = { inner ->
                // v159 (mockup aprovado) -- decoração própria: setinha/calendário
                // pequenos em cima da linha (o padrão do Material reserva 48 dp
                // para o ícone e empurrava a linha para longe do nome).
                DecoracaoLinha(value.text.isEmpty(), inner, placeholder, leadingIcon, trailingIcon, prefix, suffix, supportingText, isError, enabled, interactionSource, numero(keyboardOptions, trailingIcon))
            },
        )
        }
        return
    }
    TextField(
        value = value, onValueChange = onValueChange, modifier = modifier, enabled = enabled, readOnly = readOnly,
        textStyle = textStyle, label = if (LocalNomeAoLado.current) null else label, placeholder = placeholder,
        leadingIcon = leadingIcon, trailingIcon = trailingIcon, prefix = prefix, suffix = suffix,
        supportingText = supportingText, isError = isError, visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions, keyboardActions = keyboardActions, singleLine = singleLine,
        maxLines = maxLines, minLines = minLines, interactionSource = interactionSource, shape = SEM_CANTO, colors = colors,
    )
}

/** Campo numérico sem ícone (teclado de número): valor alinhado à direita. */
private fun numero(k: KeyboardOptions, trailingIcon: (@Composable () -> Unit)?): Boolean =
    trailingIcon == null && (k.keyboardType == androidx.compose.ui.text.input.KeyboardType.Number ||
        k.keyboardType == androidx.compose.ui.text.input.KeyboardType.Decimal)

/** Formulário de registro. v175 (mockup aprovado, padrão E da plataforma):
 * nome pequeno em cima e a linha embaixo, largura toda (o nome continua
 * fora do campo, sem repetir o rótulo dentro). */
@Composable
fun NomeAoLado(nome: String, obrigatorio: Boolean = false, acoes: (@Composable () -> Unit)? = null, dica: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val med = medidaCampo()
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(med.espaco)) {
        // v221 (mockup aprovado) -- ícones (foto, copiar...) na linha do nome do
        // primeiro campo, à direita, sem ocupar uma linha própria.
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            CompositionLocalProvider(LocalRotuloCampo provides true) { com.bragro.mobile.ui.i18n.Text(
                nome + if (obrigatorio) " *" else "",
                fontSize = med.rotulo.sp, lineHeight = (med.rotulo * 1.25f).sp, fontWeight = FontWeight.Medium, color = corRotulo(),
            ) }
            if (!dica.isNullOrBlank()) DicaInfo(dica)
            androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
            if (acoes != null) Row(Modifier.height(28.dp), verticalAlignment = Alignment.CenterVertically) { acoes() }
        }
        CompositionLocalProvider(LocalNomeAoLado provides true, LocalNomeCampo provides nome) {
            Column(Modifier.fillMaxWidth()) { content() }
        }
    }
}

/** Campo automático: nome em cinza, linha pontilhada e AUTO na ponta. */
/** v273 (mockup v328) -- valor do campo à esquerda (Configurações › contas/login). */
val LocalValorEsquerda = compositionLocalOf { false }

@Composable
fun CampoAutoLinha(nome: String, valor: String, tom: Int = 0) {
    // v476 (mockup aprovado, igual à plataforma v510) -- campo automático vira um
    // bloco no verde apagado (o dos itens selecionados); não dá para digitar.
    // v478 (mockups 1 e 4) -- sem a etiqueta AUTO, valor à direita como nos outros
    // campos; campos de status ganham a cor do status: 0 verde, 1 amarelo, 2 laranja.
    val (texto, _) = corTomCampo(tom)
    val med = medidaCampo()
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(med.espaco)) {
        // v588 (mockup aprovado) -- alerta laranja: bolinha cheia antes do nome, como na imagem.
        if (tom >= 2) Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size((med.rotulo * 1.05f).dp).background(Color(0xFFF98B2E), androidx.compose.foundation.shape.CircleShape))
            androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
            com.bragro.mobile.ui.i18n.Text(nome, fontSize = med.rotulo.sp, lineHeight = (med.rotulo * 1.25f).sp, fontWeight = FontWeight.Medium, color = texto)
        } else CompositionLocalProvider(LocalRotuloCampo provides true) { com.bragro.mobile.ui.i18n.Text(nome, fontSize = med.rotulo.sp, lineHeight = (med.rotulo * 1.25f).sp, fontWeight = FontWeight.Medium, color = texto) }
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = med.altura)
                .then(campo3d(tomPedido = tom.coerceIn(0, 2))) // v492 -- relevo verde/amarelo/laranja
                .padding(horizontal = med.margem, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            // v491 (plataforma v537) -- sem o traço quando vazio; ícone do tom na ponta
            // (✓ verde automático, relógio amarelo, triângulo laranja).
            Text(
                if (valor.isBlank() || valor == "—") "" else valor,
                fontSize = med.valor.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Normal, color = texto,
                maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                textAlign = if (textoCorrido(nome)) androidx.compose.ui.text.style.TextAlign.Start else androidx.compose.ui.text.style.TextAlign.End, modifier = Modifier.weight(1f),
            )
            if (tom <= 0) { // v588 -- visto só no automático certo; amarelo e laranja já têm o ícone no nome
                androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                com.bragro.mobile.ui.domain.IconeStatus(0, size = (med.valor + 2).dp)
            }
        }
    }
}

/** v478 (mockup 4) -- cor do texto e do fundo de um campo automático pelo tom:
 * 0 verde apagado, 1 amarelo, 2 laranja (claro e escuro). */
@Composable
fun corTomCampo(tom: Int): Pair<Color, Color> {
    return paletaTom(tom.coerceIn(0, 3)).let { it.texto to it.fundo } // v587 -- paleta aprovada
}

/** v478 (mockup aprovado) -- fundo do campo preenchido (igual ao --campo da plataforma):
 * 5% do texto sobre o bloco no claro, 8% no escuro; no foco, verde apagado. */
@Composable
fun fundoCampo(foco: Boolean): Color {
    val neutro = paletaTom(-1).fundo
    return if (foco) androidx.compose.ui.graphics.lerp(neutro, paletaTom(0).fundo, 0.6f) else neutro
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun DecoracaoLinha(
    vazio: Boolean,
    inner: @Composable () -> Unit,
    placeholder: @Composable (() -> Unit)?,
    leadingIcon: @Composable (() -> Unit)?,
    trailingIcon: @Composable (() -> Unit)?,
    prefix: @Composable (() -> Unit)?,
    suffix: @Composable (() -> Unit)?,
    supportingText: @Composable (() -> Unit)?,
    isError: Boolean,
    enabled: Boolean,
    interactionSource: MutableInteractionSource,
    numero: Boolean = false,
) {
    val lista = LocalCampoLista.current
    val foco by interactionSource.collectIsFocusedAsState()
    val cs = MaterialTheme.colorScheme
    val linha = linhaCampoColor()
    val cor = when {
        isError -> cs.error
        foco -> cs.primary
        !enabled -> linha.copy(alpha = 0.5f)
        else -> linha
    }
    val med = medidaCampo()
    // Ícone ocupa 22 dp na altura (desenha por cima; o toque continua de 48 dp).
    @Composable
    fun Icone(c: @Composable () -> Unit) {
        CompositionLocalProvider(
            androidx.compose.material3.LocalMinimumInteractiveComponentEnforcement provides false,
            androidx.compose.material3.LocalContentColor provides cs.primary,
        ) {
            Box(Modifier.width(if (LocalCampoCompacto.current) 16.dp else 28.dp).height(22.dp).wrapContentSize(unbounded = true), contentAlignment = Alignment.Center) { c() }
        }
    }
    Column {
        // v163 (mockup aprovado) -- a linha termina antes da setinha/calendário:
        // o ícone fica ao lado, 6 dp afastado e um pouco acima, sem linha embaixo.
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // v478 (mockup aprovado, igual à plataforma) -- campo vira bloco preenchido
            // (sem linha embaixo); no foco o fundo fica verde apagado, erro em laranja.
            Row(
                Modifier
                    .weight(1f)
                    .heightIn(min = med.altura)
                    // v492 (plataforma v548, Proposta B) -- campo em relevo: fio + base de 3 dp, luz em cima.
                    .then(campo3d(tomPedido = if (isError) 2 else -1, foco = foco, enabled = enabled))
                    .padding(start = med.margem, end = if (trailingIcon != null && !lista) 8.dp else med.margem, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (leadingIcon != null) Icone(leadingIcon)
                if (prefix != null) prefix()
                Box(Modifier.weight(1f).heightIn(min = 22.dp), contentAlignment = if (LocalValorEsquerda.current) Alignment.CenterStart else Alignment.CenterEnd) { // v289 (mockup v375) -- Configurações: valor à esquerda
                    if (vazio && placeholder != null) {
                        CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides cs.onSurfaceVariant.copy(alpha = 0.7f)) {
                            androidx.compose.material3.ProvideTextStyle(TextStyle(fontSize = medidaCampo().valor.sp, color = cs.onSurfaceVariant.copy(alpha = 0.7f))) { placeholder() }
                        }
                    }
                    inner()
                }
                if (suffix != null) suffix()
                // v218 (mockup aprovado) -- calendário (e outros ícones) de volta
                // para dentro da linha, na ponta direita.
                if (trailingIcon != null && !lista) {
                    Box(Modifier.offset(y = (-1).dp)) { Icone(trailingIcon) }
                } else if (isError) {
                    // v491 (plataforma v536) -- campo faltando: fundo laranja claro + triângulo.
                    com.bragro.mobile.ui.domain.IconeStatus(2, size = 17.dp)
                }
            }
            // v197 (mockup aprovado) -- sem ícone, a linha ocupa a largura toda
            // (não reserva mais a coluna do calendário).
        }
        if (supportingText != null) {
            androidx.compose.material3.ProvideTextStyle(MaterialTheme.typography.labelSmall) {
                Box(Modifier.padding(top = 2.dp)) { supportingText() }
            }
        }
    }
}


/** v216 -- campo do login: mantém o rótulo dentro (fora da regra geral). */
@Composable
fun LinhaTextFieldClassico(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    textStyle: TextStyle = LocalTextStyle.current,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = false,
    colors: TextFieldColors = appFieldColors(),
) {
    CompositionLocalProvider(LocalCampoClassico provides true) {
        LinhaTextField(
            value = value, onValueChange = onValueChange, modifier = modifier, label = label, trailingIcon = trailingIcon, leadingIcon = leadingIcon, textStyle = textStyle,
            visualTransformation = visualTransformation, keyboardOptions = keyboardOptions, singleLine = singleLine, colors = colors,
        )
    }
}

/** v310 (mockup v310 aprovado) -- texto de ajuda do campo vira uma bolinha ⓘ
 * ao lado do nome; tocar abre um balão com a cor de fundo da tela. */
@Composable
fun DicaInfo(texto: String, nivel: Int = 0) {
    // v280 (mockup v339 item 15) -- aviso importante: ⓘ laranja (nivel 2, atenção)
    // ou amarelo (nivel 1, lembrete); aviso comum segue cinza.
    var aberto by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    val corI = when (nivel) {
        2 -> com.bragro.mobile.ui.domain.corAtencao()
        1 -> androidx.compose.ui.graphics.Color(0xFFCA8A04)
        else -> cs.onSurfaceVariant
    }
    Box {
        // v284 (mockup v356 itens 3/4) -- ⓘ em negrito, como o resto do topo.
        com.bragro.mobile.ui.domain.IconeNegrito(
            androidx.compose.material.icons.Icons.Outlined.Info,
            contentDescription = texto,
            tint = corI,
            size = 15.dp,
            modifier = Modifier
                .padding(start = 5.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { aberto = !aberto },
        )
        if (aberto) {
            androidx.compose.ui.window.Popup(
                alignment = Alignment.TopStart,
                offset = androidx.compose.ui.unit.IntOffset(0, 48),
                onDismissRequest = { aberto = false },
                properties = androidx.compose.ui.window.PopupProperties(focusable = true),
            ) {
                androidx.compose.material3.Surface(
                    color = balaoCores().first,
                    contentColor = corI, // v582 -- a letra segue a cor da bolinha
                    shape = RoundedCornerShape(7.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, corI),
                    shadowElevation = 6.dp,
                    modifier = Modifier.widthIn(max = 260.dp),
                ) {
                    Text(texto, fontSize = 13.sp, color = corI, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                }
            }
        }
    }
}

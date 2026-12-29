package com.bragro.mobile.ui.theme

import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.graphics.drawOutline

import androidx.compose.ui.graphics.drawscope.translate

import androidx.compose.ui.draw.drawBehind

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bragro.mobile.ui.domain.cantoBorda

/** SEM borda em TODO Card do app -- pedido do usuário ("tire todas as
 * bordas de todo app"), que reverte a fase anterior deste arquivo (borda
 * verde fina por padrão). Vários call sites (Início, calculadoras) já
 * vinham sobrescrevendo a borda pra Transparent manualmente; blocos de
 * ícone/rótulo (ModuleIconButton/LabeledIconButton em ModuleIconRow.kt) e
 * cards de outros módulos (ex.: ModuloCard em ModulosScreen.kt) NÃO
 * sobrescreviam e continuavam com a borda verde antiga -- esse era o "faltou
 * alguns módulos que não retiraram as bordas" relatado pelo usuário. Como
 * TODO Card do app passa por aqui (mesmo padrão de import-swap descrito
 * antes), zerar o default de uma vez só resolve pra tudo, sem precisar
 * caçar call site por call site. Mesmo critério do site (globals.css:
 * `--border: transparent`).
 *
 * cardBorderColor() fica só como referência caso o usuário peça borda de
 * volta em algum ponto específico no futuro -- nenhum call site usa mais.
 */
@Composable
fun cardBorderColor(): androidx.compose.ui.graphics.Color {
    // v503 (mockup aprovado) -- sem borda em todo o app, igual à plataforma.
    return Color.Transparent
}

/** Borda fina (0,5dp) verde adaptável claro/escuro -- volta a pedido do
 * usuário (mockup aprovado), espelhando --border do site. */
@Composable
fun thinGreenBorder(): BorderStroke = BorderStroke(1.dp, cardBorderColor())

/** Sombra verde (cor primária do app) em vez da sombra cinza padrão do
 * Material -- pedido do usuário ("aplique o verde de fundo nas sombras dos
 * campos não só nesse módulo mas em todos que esteja na mesma situação").
 * Nasceu como `greenCardShadow()` isolado em CotacaoMultiItemScreen.kt
 * (pedido anterior, só naquela tela: "troque a sombra do bloco pelo verde
 * da imagem"), mas como ESTE arquivo já é o Card compartilhado por TODO o
 * app (todo call site importa `com.bragro.mobile.ui.theme.Card` em vez do
 * Material3 puro -- ver comentário histórico abaixo), aplicar aqui uma vez
 * resolve pra todos os módulos de uma vez só, sem precisar caçar Card por
 * Card. A elevation real do Material3 Card fica sempre 0.dp (elevation do
 * parâmetro é ignorada de propósito) pra não desenhar duas sombras
 * empilhadas (cinza padrão + verde), mesma razão documentada no local de
 * origem. */
@Composable
private fun greenShadow(shape: Shape): Modifier {
    // v503 (mockup aprovado) -- sem borda: no claro o bloco se separa por uma
    // sombra suave (igual à plataforma); no escuro, pelo tom (ver blocoCor()).
    // v478 (mockup aprovado) -- halo bem discreto em volta de toda a borda, claro e escuro.
    return haloBloco(shape, LocalTomBloco.current?.takeIf { it > 0 } ?: -1)
}

/** v478 (mockup aprovado, igual à plataforma v512) -- sombra discreta em volta de
 * TODA a borda do bloco (não só embaixo), nos dois modos. Desenhada à mão (camadas
 * finas que vão sumindo), então funciona em qualquer Android e nunca aparece por
 * baixo de um bloco translúcido. */
@Composable
fun haloBloco(shape: Shape, tom: Int = -1): Modifier {
    // v492 (plataforma v548, mockup blocos3d aprovado) -- todos os blocos em RELEVO (3D): fio fino
    // em volta, base mais escura embaixo (externo 4 dp, interno 3 dp) e uma sombra curta.
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val dentro = LocalInsideCard.current
    val sombra = if (dark) Color.Black else Color(0xFF0F172A)
    // v588 (mockup aprovado) -- blocos sem verde: borda e base cinza; aviso amarelo/laranja mantém a cor.
    val ini = LocalPaletaInicio.current // v589 -- no Início o contorno e a base são verdes
    val fio = if (tom >= 0) paletaTom(tom).borda else if (ini != null) ini.fio else if (dark) Color(0xFF262B33) else Color(0xFFE2E8F0)
    val base = if (tom >= 0) paletaTom(tom).borda else if (ini != null) ini.base else if (dark) Color(0xFF2C333D) else Color(0xFFDCE3EC)
    val baseDp = if (dentro) 2.dp else 3.dp
    val passo = if (dark) 0.16f else 0.02f
    return Modifier.drawBehind {
        val bh = baseDp.toPx()
        // sombra curta (anéis que vão sumindo, puxados para baixo)
        for (i in 3 downTo 1) {
            val d = i * 1.5f * density
            translate(-d, -d + bh) {
                val o = shape.createOutline(androidx.compose.ui.geometry.Size(size.width + 2 * d, size.height + 2 * d), layoutDirection, this)
                drawOutline(o, sombra.copy(alpha = passo))
            }
        }
        // v493 (plataforma v551, regra geral) -- sombra curta também na borda de CIMA.
        for (i in 2 downTo 1) {
            val d = i * 1.1f * density
            translate(-d * 0.5f, -d) {
                val o = shape.createOutline(androidx.compose.ui.geometry.Size(size.width + d, size.height), layoutDirection, this)
                drawOutline(o, sombra.copy(alpha = passo * 1.4f))
            }
        }
        // base mais escura (aparece só embaixo, o fundo do bloco cobre o resto)
        drawOutline(shape.createOutline(androidx.compose.ui.geometry.Size(size.width, size.height + bh), layoutDirection, this), base)
        // fio fino em volta (metade fica para fora do fundo do bloco = 1 dp visível)
        drawOutline(shape.createOutline(size, layoutDirection, this), fio, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
    }
}

/** v580 (mockup aprovado, tons da plataforma) -- botão/opção escolhida: verde claro OPACO, para a
 * base do relevo não aparecer por trás e escurecer o bloco. Retorna (texto, fundo). */
@Composable
fun corEscolhido(): Pair<Color, Color> {
    // v588 (mockup aprovado) -- bloco não tem mais fundo verde: a escolha aparece na letra e no contorno.
    return paletaTom(0).texto to blocoCor()
}

/** v580 -- tom do aviso (0 verde, 1 amarelo, 2 laranja) com fundo OPACO, para blocos em relevo. */
@Composable
fun corTomOpaco(tom: Int): Pair<Color, Color> {
    val (texto, fundo) = corTomCampo(tom)
    return texto to androidx.compose.ui.graphics.lerp(blocoCor(), fundo.copy(alpha = 1f), fundo.alpha)
}

/** v492 (plataforma v548, Proposta B) -- campo em relevo: fio + base de 3 dp na cor do tom
 * (0 verde automático, 1 amarelo atenção, 2 laranja faltando, outro = normal), fundo com luz
 * em cima e sombra curta. [foco] = contorno verde. Já inclui o fundo do campo. */
@Composable
fun campo3d(tomPedido: Int = -1, foco: Boolean = false, enabled: Boolean = true, shape: Shape = androidx.compose.foundation.shape.RoundedCornerShape(medidaCampo().canto)): Modifier {
    val grupo = LocalTomCampo.current
    val tom = if (grupo >= 0 && tomPedido < 1) grupo else tomPedido
    val cs = MaterialTheme.colorScheme
    val dark = cs.background.luminance() < 0.5f
    val (fio, base, topo, fundo) = when {
        foco -> listOf(cs.primary, androidx.compose.ui.graphics.lerp(cs.primary, Color.Black, 0.25f), if (grupo >= 0) paletaTom(grupo).fundo else fundoCampo(true), if (grupo >= 0) paletaTom(grupo).fundo else fundoCampo(true))
        // v587 (paleta aprovada) -- fundo liso e borda de 1 dp na cor do tom.
        else -> paletaTom(tom).let { p -> listOf(p.borda, if (tom >= 0) p.borda else if (dark) Color(0xFF3A4657) else Color(0xFFCBD5E1), p.fundo, p.fundo) }
    }
    val sombra = if (dark) Color.Black.copy(alpha = 0.35f) else Color(0xFF142819).copy(alpha = 0.06f)
    val a = if (enabled) 1f else 0.6f
    val luz = Color.White.copy(alpha = if (dark) 0.09f else 0.9f) // v588 -- brilho fino em cima
    return Modifier
        .drawBehind {
            val bh = 3.dp.toPx()
            for (i in 2 downTo 1) {
                val d = i * 1.2f * density
                translate(-d, -d + bh) {
                    drawOutline(shape.createOutline(androidx.compose.ui.geometry.Size(size.width + 2 * d, size.height + 2 * d), layoutDirection, this), sombra)
                }
            }
            // v493 (plataforma v551) -- sombra também na borda de cima.
            translate(0f, -1.2f * density) {
                drawOutline(shape.createOutline(size, layoutDirection, this), sombra.copy(alpha = if (dark) 0.45f else 0.10f))
            }
            drawOutline(shape.createOutline(androidx.compose.ui.geometry.Size(size.width, size.height + bh), layoutDirection, this), base.copy(alpha = a))
        }
        .border(1.dp, fio.copy(alpha = a), shape)
        .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(topo.copy(alpha = a), fundo.copy(alpha = a))), shape)
        .drawBehind {
            val y = 1.5.dp.toPx(); val m = 8.dp.toPx()
            if (size.width > 2 * m) drawLine(luz, androidx.compose.ui.geometry.Offset(m, y), androidx.compose.ui.geometry.Offset(size.width - m, y), 1.dp.toPx())
        }
}

/** Bloco/campo padrão do app (referência: card "Acesso automático via
 * prestadora de serviço" do Drone): borda verde fina, preenchimento claro e
 * só uma sombra leve -- sem camada cinza por trás. Substitui os scrims
 * onSurface a 12% dos ItemFieldBlock/FieldBlock/CalcCard. */
@Composable
fun StandardFieldBlock(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    // Modelo único: o próprio campo (appFieldColors) é o bloco -- borda
    // finíssima + fundo claro. Este wrapper não desenha mais nada por trás.
    androidx.compose.foundation.layout.Box(modifier = modifier) { content() }
}

/** true dentro de StandardFieldBlock: o campo interno fica sem borda/preenchimento
 * próprios (o bloco já é a única camada visível -- sem "dupla camada"). */
val LocalInStandardBlock = androidx.compose.runtime.compositionLocalOf { false }

/** Cor do bloco que CONTÉM campos (ex.: "Itens do pedido") -- mais escura
 * que o campo, nos dois modos, pra o campo (appFieldColors) se destacar
 * dentro do bloco, igual aos campos soltos sobre o fundo verde da tela.
 * Claro: verde um pouco mais escuro que o fundo; escuro: bem mais escuro. */
@Composable
fun formBlockColor(): Color {
    val bg = MaterialTheme.colorScheme.background
    val dark = bg.luminance() < 0.5f
    // v194 -- no claro, bloco interno na mesma cor (branco gelo); a borda separa.
    // v287 (mockup v365) -- blocos com o fundo da tela (preto/branco), sem tom próprio.
    // v588 (mockup aprovado) -- bloco interno um tom diferente do de fora; o mais interno volta à cor do bloco.
    return corDoNivel(maxOf(1, LocalNivelBloco.current))
}

/** v588 -- quantos blocos existem em volta deste (0 = direto na tela). */
val LocalNivelBloco = androidx.compose.runtime.compositionLocalOf { 0 }

/** v588 (mockup aprovado) -- cor do bloco pela profundidade, sem verde: fora, dentro, mais dentro. */
@Composable
fun corDoNivel(nivel: Int): Color {
    LocalPaletaInicio.current?.let { return if (nivel == 0) it.fora else it.verde }
    val bg = MaterialTheme.colorScheme.background
    if (nivel % 2 == 0) return blocoCor()
    return when (bg) { Color(0xFF000000) -> Color(0xFF12151A); Color(0xFFFFFFFF) -> Color(0xFFF8FAFC); else -> blocoCor() }
}

/** true dentro do bloco de itens / bloco de campos (v15): o bloco fica com
 * a cor do campo (surface) e os campos com a cor do fundo da tela --
 * padrão tirado do Financeiro, valendo pra todo o app. */
val LocalBlocoItens = androidx.compose.runtime.compositionLocalOf { false }

/** Fundo dos campos dentro do bloco de itens (cor do fundo da tela). */
@Composable
fun campoNoBlocoColor(): Color {
    return paletaTom(-1).fundo
}

/** v491 (plataforma v536, Proposta A) -- blocos coloridos: tom bem claro do status
 * (0 verde, 1 amarelo, 2 laranja, outro = neutro) + fio na cor do tom. Retorna (fundo, fio). */
@Composable
fun blocoColorido(tom: Int): Pair<Color, Color> {
    // v588 -- sem fundo verde nos blocos: o tom 0 (certo) fica neutro.
    return if (tom == 0 || tom < 0) corDoNivel(maxOf(1, LocalNivelBloco.current)) to (if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0xFF262B33) else Color(0xFFE2E8F0))
    else paletaTom(tom).let { it.fundo to it.borda }
}

/** Card de bloco com campos dentro (itens de Pedido/Cotação/Orçamento etc.). */
@Composable
fun FormBlockCard(
    modifier: Modifier = Modifier,
    /** false = cores originais (bloco cinza claro, campos brancos) -- v17,
     * pedido do usuário para Cotações. */
    invertido: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = if (invertido) MaterialTheme.colorScheme.surface else campoNoBlocoColor()),
        // v468 (mockup v497, itens 2/3/5/12) -- mais recuo dentro dos blocos.
        content = { androidx.compose.runtime.CompositionLocalProvider(LocalBlocoItens provides invertido) { androidx.compose.foundation.layout.Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) { content() } } },
    )
}

@Composable
fun Card(
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.shape,
    colors: CardColors? = null,
    elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke = thinGreenBorder(),
    content: @Composable ColumnScope.() -> Unit,
) {
    // Card dentro de Card (bloco interno) = tom mais escuro, pra campos e
    // blocos de dentro se destacarem (padrão claro/escuro aprovado).
    val inside = LocalInsideCard.current
    // v587 -- célula (tom definido) usa a cor da paleta; bloco comum, a cor do bloco.
    val tomBloco = LocalTomBloco.current
    val resolved = colors ?: if (tomBloco != null && tomBloco > 0) CardDefaults.cardColors(containerColor = paletaTom(tomBloco).fundo) else if (inside) CardDefaults.cardColors(containerColor = formBlockColor()) else CardDefaults.cardColors(containerColor = blocoCor())
    val cantoHost = androidx.compose.runtime.remember { com.bragro.mobile.ui.domain.CantoHost() }
    androidx.compose.material3.Card(
        modifier = modifier.then(greenShadow(shape)).cantoBorda(cantoHost) /* v580 -- o relevo fica COLADO no bloco (antes contornava também o espaço em volta: borda dupla/tripla) */,
        shape = shape,
        colors = resolved,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = border,
        content = {
            // v1.6.16 (mockup v119) -- lista suspensa aberta dentro do bloco usa a cor do bloco.
            val viewMenu = androidx.compose.ui.platform.LocalView.current
            androidx.compose.runtime.CompositionLocalProvider(LocalInsideCard provides true, LocalNivelBloco provides maxOf(LocalNivelBloco.current, if (inside) 1 else 0) + 1, LocalEscalaCampo provides ESCALA_BLOCO, LocalTomBloco provides null, com.bragro.mobile.ui.domain.LocalCantoHost provides cantoHost, LocalCorMenu provides (viewMenu to resolved.containerColor)) { content() }
        },
    )
}

/** true dentro do conteúdo de um Card (ver Card acima). */
/** v587 -- tom dos campos de um grupo (3 = azul do Telegram). */
val LocalTomCampo = androidx.compose.runtime.compositionLocalOf { -1 }

/** v587 (mockup aprovado, item 1) -- tudo o que está dentro fica azul: rótulos, campos e botões. */
@Composable
fun GrupoAzul(conteudo: @Composable () -> Unit) {
    val azul = paletaTom(3).texto
    MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(primary = azul, onSurface = azul, onSurfaceVariant = azul)) {
        androidx.compose.runtime.CompositionLocalProvider(LocalTomCampo provides 3, androidx.compose.material3.LocalContentColor provides azul, content = conteudo)
    }
}

/** v587 -- tom da célula: null = bloco comum; -1 cinza da tabela; 0 verde, 1 amarelo, 2 laranja, 3 azul. */
val LocalTomBloco = androidx.compose.runtime.compositionLocalOf<Int?> { null }

val LocalInsideCard = androidx.compose.runtime.compositionLocalOf { false }

@Composable
fun Card(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CardDefaults.shape,
    colors: CardColors? = null,
    elevation: CardElevation = CardDefaults.elevatedCardElevation(),
    border: BorderStroke = thinGreenBorder(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val inside = LocalInsideCard.current
    // v587 -- célula (tom definido) usa a cor da paleta; bloco comum, a cor do bloco.
    val tomBloco = LocalTomBloco.current
    val resolved = colors ?: if (tomBloco != null && tomBloco > 0) CardDefaults.cardColors(containerColor = paletaTom(tomBloco).fundo) else if (inside) CardDefaults.cardColors(containerColor = formBlockColor()) else CardDefaults.cardColors(containerColor = blocoCor())
    val cantoHost = androidx.compose.runtime.remember { com.bragro.mobile.ui.domain.CantoHost() }
    androidx.compose.material3.Card(
        onClick = onClick,
        modifier = modifier.then(greenShadow(shape)).cantoBorda(cantoHost) /* v580 -- o relevo fica COLADO no bloco (antes contornava também o espaço em volta: borda dupla/tripla) */,
        enabled = enabled,
        shape = shape,
        colors = resolved,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = border,
        content = {
            // v1.6.16 (mockup v119) -- lista suspensa aberta dentro do bloco usa a cor do bloco.
            val viewMenu = androidx.compose.ui.platform.LocalView.current
            androidx.compose.runtime.CompositionLocalProvider(LocalInsideCard provides true, LocalNivelBloco provides maxOf(LocalNivelBloco.current, if (inside) 1 else 0) + 1, LocalEscalaCampo provides ESCALA_BLOCO, LocalTomBloco provides null, com.bragro.mobile.ui.domain.LocalCantoHost provides cantoHost, LocalCorMenu provides (viewMenu to resolved.containerColor)) { content() }
        },
    )
}

/** Cores compartilhadas de OutlinedTextField pro app inteiro fora do motor
 * genérico (DomainFormScreen.kt já tem sua própria versão, greenFieldColors)
 * -- pedido do usuário ("preeencha os campos da mesma cor dos blocos e
 * rretire as bordas odss campos"), estendido às telas de vários itens
 * (Pedido/Cotação/Nota) que montam seus próprios OutlinedTextField em vez de
 * usar o motor genérico. Container = colorScheme.surface (mesmo tom dos
 * Cards, ver Theme.kt) e borda transparente nos dois estados -- quem
 * demarca o campo agora é só o preenchimento, igual um bloco. */
@Composable
fun appFieldColors(): TextFieldColors {
    // v143 -- campo como linha: sem fundo, linha cinza embaixo, verde no foco.
    val linha = linhaCampoColor()
    return OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = linha,
    disabledBorderColor = linha.copy(alpha = 0.5f),
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    disabledContainerColor = Color.Transparent,
    errorContainerColor = Color.Transparent,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
    )
}

/** Dropdown pesquisável e EDITÁVEL, compartilhado por todo o app -- pedido
 * real do usuário ("todos os campos com lista suspensa... quando seleciono
 * o nome e preciso trocar não consigo excluir no cursor, e quando clico
 * vazio o app é fechado totalmente"). A causa raiz: dezenas de telas
 * (BaseDeDadosScreen, FinanceiroItensInline, CotacaoMultiItemScreen,
 * DreScreen, AnalisesScreen, OrcamentoScreen, NfeScreen, LivroCaixaScreen,
 * FieldviewScreen, PragaFotoScreen, RomaneioQuickScreen, DroneScreen,
 * ProviderIntegrationCard, DossieScreen, SegurancaScreen, PrescricaoNovoScreen,
 * QuickAbastecimentoDialog, PedidoMultiItemScreen, NfeImportScreen,
 * EstoqueFazendaExtras, HomeScreen, OrcamentoListScreen) montavam seu próprio
 * `ExposedDropdownMenuBox` com `readOnly = true` e `onValueChange = {}` --
 * backspace não tem efeito nenhum nesse estado (dá a impressão de "não
 * consigo apagar"). O único select do app que já era editável de verdade é o
 * branch "select" de DomainFormScreen.kt (task #26) -- esta função é
 * exatamente aquele mesmo padrão, já comprovado seguro (filtro nunca indexa
 * lista vazia, "(vazio)" limpa sem crashar, fecha sem match reverte pro
 * valor selecionado), extraído pra cá pra ser reusado por todas as telas
 * acima em vez de cada uma reimplementar (e errar) o próprio dropdown.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchableDropdownField(
    value: String,
    label: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    // Rótulo do item que limpa a seleção -- null = não mostrar essa opção
    // (telas onde o campo é obrigatório e não faz sentido "esvaziar").
    emptyOptionLabel: String? = "(nenhuma)",
    dense: Boolean = false,
    // "+Criar" -- bug/gap real encontrado (usuário: "lista suspensa
    // prescrição inserir criar ou em qualquer outro que ainda não tenha"):
    // este componente era usado por Prescrição e outras telas mais simples,
    // mas só o select "cru" de DomainFormScreen.kt tinha a opção +Criar
    // (implementação própria, duplicada). Null = não oferece (comportamento
    // de sempre, sem quebrar nenhum uso existente) -- quem passar essa
    // lambda decide como criar o item (normalmente via
    // ModuleActionsRepository "quick-create-lookup", mesmo endpoint do
    // select genérico) e deve chamar onSelect() com o valor final.
    onCreate: ((String) -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
) {
    // Rótulos traduzidos (espanhol): o valor (first) segue o original, só a
    // exibição (second) passa por Idioma.tr.
    val idiomaAtual = com.bragro.mobile.ui.i18n.Idioma.codigo
    val opts = remember(options, idiomaAtual) { options.map { it.first to com.bragro.mobile.ui.domain.exibirTexto(com.bragro.mobile.ui.i18n.Idioma.tr(it.second)) } } // v275 (mockup v330) -- listas em minúsculas
    val optionLabels = remember(opts) { opts.associate { it.first to it.second } }
    var expanded by remember { mutableStateOf(false) }
    var query by remember(value, opts) { mutableStateOf(optionLabels[value] ?: com.bragro.mobile.ui.domain.exibirTexto(com.bragro.mobile.ui.i18n.Idioma.tr(value))) }
    // v1.6.23 (mockup v128c, item 6) -- ao abrir, mostra TODAS as opções;
    // só filtra depois que a pessoa digita (antes filtrava pelo texto já
    // escolhido e sobrava uma opção só).
    var digitou by remember(value, opts) { mutableStateOf(false) }
    val filtered = remember(query, opts, digitou) {
        val q = query.trim()
        if (q.isEmpty() || !digitou) opts else opts.filter { it.second.contains(q, ignoreCase = true) }
    }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it; if (it) digitou = false }, modifier = modifier) {
        // v219 (mockup aprovado) -- regra geral das listas: sem setinha, com o cantinho.
        androidx.compose.runtime.CompositionLocalProvider(LocalCampoLista provides true) {
        OutlinedTextField(
            value = query,
            onValueChange = { typed -> query = typed; digitou = true; expanded = true },
            label = { Text(label, style = if (dense) MaterialTheme.typography.labelSmall else LocalTextStyle.current, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            placeholder = placeholder?.let { p -> { Text(p) } },
            textStyle = if (dense) MaterialTheme.typography.bodySmall else LocalTextStyle.current,
            // autoCorrect = false -- mesmo motivo do select genérico em
            // DomainFormScreen.kt: evita o teclado (Gboard/Samsung Keyboard)
            // reinserir caracteres apagados por autocorreção, o que dava a
            // falsa impressão de "backspace não funciona".
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(autoCorrect = false),
            leadingIcon = leadingIcon,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            colors = appFieldColors(),
        )
        }
        // DropdownMenu (não ExposedDropdownMenu) + exposedDropdownSize() --
        // ExposedDropdownMenu do material3 1.2.1 NÃO expõe `properties` (só
        // em versões mais novas), então precisou trocar pro DropdownMenu
        // "cru" com exposedDropdownSize() (replica a largura do campo
        // âncora) pra poder passar properties = PopupProperties(focusable =
        // false) -- mesmo fix e mesmo motivo do select genérico em
        // DomainFormScreen.kt (ver comentário lá).
        com.bragro.mobile.ui.theme.MenuSuspenso(
            expanded = expanded,
            modifier = if (LocalCampoCompacto.current) Modifier.widthIn(min = 210.dp, max = 320.dp) else Modifier.exposedDropdownSize(),
            properties = androidx.compose.ui.window.PopupProperties(focusable = false),
            onDismissRequest = {
                expanded = false
                // Fechou sem escolher nada novo -- volta o texto pro que
                // realmente está selecionado (senão um texto digitado e não
                // confirmado ficaria "preso" no campo).
                query = optionLabels[value] ?: com.bragro.mobile.ui.i18n.Idioma.tr(value)
            },
        ) {
            if (emptyOptionLabel != null) {
                DropdownMenuItem(text = { Text(emptyOptionLabel) }, onClick = {
                    // try/catch -- mesmo fix do select genérico (evita
                    // fechar o app inteiro se onSelect("") lançar por algum
                    // efeito colateral inesperado do chamador).
                    try {
                        onSelect("")
                        query = ""
                    } catch (e: Exception) {
                        com.bragro.mobile.data.AppLog.e("SearchableDropdownField", "Erro ao esvaziar campo \"$label\"", e)
                    }
                    expanded = false
                })
            }
            // "+Criar \"...\"" -- só aparece quando o texto digitado não bate
            // EXATO (ignorando maiúsculas) com nenhuma opção já existente,
            // mesmo critério do select genérico (DomainFormScreen.kt) e do
            // site (searchable-select.tsx).
            val trimmedQuery = query.trim()
            val queryMatchesExisting = trimmedQuery.isNotBlank() && opts.any { it.second.equals(trimmedQuery, ignoreCase = true) }
            if (onCreate != null && trimmedQuery.isNotBlank() && !queryMatchesExisting) {
                DropdownMenuItem(
                    text = { Text("Criar \"$trimmedQuery\"", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                    onClick = {
                        try {
                            onCreate(trimmedQuery)
                        } catch (e: Exception) {
                            com.bragro.mobile.data.AppLog.e("SearchableDropdownField", "Erro ao criar item \"$trimmedQuery\" em \"$label\"", e)
                        }
                        expanded = false
                    },
                )
            }
            if (filtered.isEmpty()) {
                DropdownMenuItem(text = { Text("Nenhum resultado", color = MaterialTheme.colorScheme.onSurfaceVariant) }, onClick = {}, enabled = false)
            }
            for ((optValue, optLabel) in filtered) {
                DropdownMenuItem(selecionado = optValue == value, text = { Text(com.bragro.mobile.ui.domain.exibirTexto(optLabel)) }, onClick = {
                    try {
                        onSelect(optValue)
                        query = optLabel
                    } catch (e: Exception) {
                        com.bragro.mobile.data.AppLog.e("SearchableDropdownField", "Erro ao selecionar valor em \"$label\"", e)
                    }
                    expanded = false
                })
            }
        }
    }
}

/** Cores do calendario (DatePicker/DatePickerDialog) no verde do app, claro/escuro. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun appDatePickerColors() = androidx.compose.material3.DatePickerDefaults.colors(
    containerColor = MaterialTheme.colorScheme.surface,
    titleContentColor = MaterialTheme.colorScheme.primary,
    headlineContentColor = MaterialTheme.colorScheme.onSurface,
    weekdayContentColor = MaterialTheme.colorScheme.primary,
    subheadContentColor = MaterialTheme.colorScheme.primary,
    selectedDayContainerColor = MaterialTheme.colorScheme.primary,
    selectedDayContentColor = MaterialTheme.colorScheme.onPrimary,
    todayContentColor = MaterialTheme.colorScheme.primary,
    todayDateBorderColor = MaterialTheme.colorScheme.primary,
    selectedYearContainerColor = MaterialTheme.colorScheme.primary,
    selectedYearContentColor = MaterialTheme.colorScheme.onPrimary,
    currentYearContentColor = MaterialTheme.colorScheme.primary,
)



/** v503 -- cor do bloco: no claro igual ao fundo (separa pela sombra); no
 *  escuro um tom acima do fundo, como os blocos da plataforma. */
@Composable
fun blocoCor(): Color {
    LocalPaletaInicio.current?.let { return it.fora }
    val bg = MaterialTheme.colorScheme.background
    // v474 (mockup aprovado) -- mesmo tom de bloco da plataforma: escuro #161917, claro = fundo gelo.
    // v491 (plataforma v536, Proposta A) -- no claro os blocos são BRANCOS sobre o fundo
    // gelo (mesma tonalidade dos blocos de insight), separados por sombra suave.
    return if (bg.luminance() < 0.5f) (if (bg == Color(0xFF000000)) Color(0xFF0B0D10) else MaterialTheme.colorScheme.surface) else if (bg == Color(0xFFFFFFFF)) Color.White else bg
}

/** v474 -- sombra dos blocos: suave no claro, nenhuma no escuro (o tom separa). */
@Composable
fun sombraBloco(): androidx.compose.ui.unit.Dp =
    0.dp // v478 -- a separação agora é o halo (haloBloco), igual nos dois modos

/** v492 (plataforma v548) -- bloco colorido (Proposta A) em relevo: fundo bem claro do tom,
 * fio no tom e base de 3 dp mais forte no tom. tom: 0 verde, 1 amarelo, 2 laranja. */
@Composable
fun blocoColorido3d(tom: Int, shape: Shape = RoundedCornerShape(9.dp)): Modifier {
    val (fundo, fio) = blocoColorido(tom)
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val base = fio.copy(alpha = if (dark) 0.6f else 0.55f)
    return Modifier
        .drawBehind {
            drawOutline(shape.createOutline(androidx.compose.ui.geometry.Size(size.width, size.height + 3.dp.toPx()), layoutDirection, this), base)
        }
        .border(1.dp, fio, shape)
        .background(androidx.compose.ui.graphics.lerp(fundo, Color.White, if (dark) 0f else 0.3f), shape)
}

/** v589 (mockup aprovado) -- cores dos blocos do Início: por fora o fundo da tela e o verde (quase branco no
 * claro, quase preto no escuro) só nos blocos internos -- ou no próprio bloco, quando ele está fechado. */
data class PaletaInicio(val fora: Color, val verde: Color, val fio: Color, val base: Color, val numero: Color, val aviso: Color)
private val INICIO_CLARO = PaletaInicio(Color(0xFFFFFFFF), Color(0xFFF8FDFA), Color(0xFFDDEEE3), Color(0xFFD0E6D8), Color(0xFFA35C00), Color(0xFFFFF1D6))
private val INICIO_ESCURO = PaletaInicio(Color(0xFF000000), Color(0xFF020C06), Color(0xFF112B1B), Color(0xFF143120), Color(0xFFFFC94D), Color(0xFF3A2408))

/** Preenchida só dentro dos blocos do Início. */
val LocalPaletaInicio = androidx.compose.runtime.compositionLocalOf<PaletaInicio?> { null }

/** Paleta do Início no tema atual (null no tema da Argentina, que tem as cores dela). */
@Composable
fun paletaInicio(): PaletaInicio? = when (MaterialTheme.colorScheme.background) {
    Color(0xFF000000) -> INICIO_ESCURO
    Color(0xFFFFFFFF) -> INICIO_CLARO
    else -> null
}

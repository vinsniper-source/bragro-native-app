package com.bragro.mobile.ui.domain

import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.ui.unit.sp

import androidx.compose.foundation.layout.Box

import com.bragro.mobile.ui.theme.BrYellow
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.foundation.layout.offset

/** v20 -- dentro de [AcoesIcones] os botões aparecem só com o ícone. */
val LocalSomenteIcone = androidx.compose.runtime.compositionLocalOf { false }


/**
 * Um item da fileira de ícones do módulo -- pedido do usuário ("reduza os
 * blocos que são compatíveis a ícones, distribua numa linha só abaixo do
 * título do módulo, cabem até uns 9"). Cada bloco que antes ocupava uma
 * linha inteira só pra mostrar seu próprio cabeçalho (ícone + título + seta
 * de expandir) agora vira UM ícone aqui; tocar abre/fecha o conteúdo do
 * bloco correspondente logo abaixo desta fileira.
 */
data class ModuleIconItem(
    val key: String,
    val icon: ImageVector,
    val label: String,
    val active: Boolean = false,
    val badgeCount: Int = 0,
    val alert: Boolean = false,
)

/**
 * Um ícone individual da fileira. O nome do bloco não aparece mais num
 * Toast ao tocar -- pedido do usuário ("retire aquele blazinho") -- em vez
 * disso, o título do módulo (na barra do topo) alterna pro nome do bloco
 * enquanto ele estiver aberto (ver DomainListScreen.kt). Exposto separado
 * de [ModuleIconRow] pra poder ser misturado com outros controles (ex.: o
 * dropdown de Período) na mesma fileira, quando a tela precisa montar a
 * linha na mão em vez de usar a lista genérica.
 */
// Altura fixa (ícone 22dp + rótulo labelSmall) -- pedido do usuário
// ("coloque rótulos nos ícones... alinhe também a altura de todos os
// ícones, tem alguns que não estão na mesma altura"). Antes era só um
// BadgedBox de 40dp com o ícone, sem nenhum texto visível (o `label` só
// virava contentDescription, pra leitor de tela). Agora ícone+rótulo
// formam uma coluna com largura própria (não é mais uma caixa fixa de
// 40dp) -- se o texto não couber no espaço do bloco, o bloco é quem
// alarga (ver os `weight()` dos Row que os contêm em DomainListScreen.kt/
// FinanceiroScreen.kt), não o ícone que encolhe.
private val MODULE_ICON_SIZE = 18.dp

// Fundo dos blocos de ícone = surface (sem preenchimento verde) -- ver
// BottomNavBar.kt. Ícone/rótulo em preto/branco (onSurface, adapta sozinho
// ao tema claro/escuro) -- pedido do usuário ("coloque fontes e ícones
// branco/preto e tire o fundo verde de todos os blocos individuais do app
// native"): reverte o esquema anterior (fundo = surface, ícone/rótulo =
// primary/verde) pro ícone/rótulo também deixarem de ser verdes. Como TODOS
// os blocos individuais (Dados/Operações/Arquivos, Filtros, Período,
// Gráficos, Calculadoras, Imprimir, Nuvem, Copiar etc., em todos os
// módulos) passam por ModuleIconButton/LabeledIconButton, essa única
// mudança já vale pra "todos os blocos individuais" de uma vez.
private val MODULE_ICON_FG: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface

// Borda um pouco mais ESCURA que o fundo do bloco (em vez de outlineVariant,
// que num tema escuro fica quase idêntico ao fundo -- pedido do usuário
// (achado de auditoria: "os icones não estão centralizados e sem aborda
// vertical para separar, coloque a borda um pouco mais escura do que a cor
// do retangulo"): mistura 18% de preto na própria cor do bloco em vez de
// usar um tom fixo do tema, então a borda SEMPRE contrasta com o fundo dela
// mesma, no claro e no escuro. Usado tanto pela borda externa quanto pelas
// divisórias verticais do EqualWidthBlockRow, e reaproveitado pelas células
// da vista Tabela (ver RecordTable.kt, mesmo pacote).
fun darkerBorderColor(base: Color, amount: Float = 0.18f): Color = lerp(base, Color.Black, amount)

// Cada ícone virou seu próprio bloco (Card individual) -- pedido do usuário
// ("em todos os módulos, por categorias: dados, operações, arquivos torne-os
// blocos com ícones individuais"), mesmo tratamento já aplicado à seleção de
// visão do Financeiro (Todos/Pagar/Receber/...). Como TODOS os blocos
// Dados/Operações/Arquivos (genéricos em DomainListScreen.kt e os próprios do
// Financeiro em FinanceiroScreen.kt) montam seu conteúdo chamando este
// composable, a mudança aqui já vale pra "todos os módulos" de uma vez, sem
// precisar editar bloco por bloco.
// SEM Card próprio -- pedido do usuário (achado de auditoria: "os blocos
// icones e rotulos continuam desconfigurados... não foi aplicado a forma de
// retângulo com divisão em bordas verticais"): antes cada ícone tinha seu
// PRÓPRIO Card (cantos arredondados + fundo), dentro do retângulo já
// arredondado/bordado do [EqualWidthBlockRow] -- um Card dentro de outro,
// then cada célula ainda parecia um "chip" flutuante separado em vez de uma
// fatia lisa de UM retângulo único. Agora o "bloco" é só o container
// [EqualWidthBlockRow] (fundo + borda leve + divisórias verticais); cada
// ícone aqui dentro é só conteúdo (ícone+rótulo) clicável, sem fundo/forma
// próprios.
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ModuleIconButton(
    item: ModuleIconItem,
    // Override opcional -- usado pelo bloco Faturamento (Cobranças/NFS-e)
    // pra fonte branca sobre fundo verde escuro (pedido do usuário: "coloque
    // o fundo verde escuro e a fonte branca"), sem mudar o MODULE_ICON_FG
    // padrão (preto/branco automático) usado por todos os outros ~14 módulos.
    contentColor: Color? = null,
    onClick: () -> Unit,
) {
    // Liga/desliga: ativo = fundo verde cheio + ícone/rótulo brancos; tocar de
    // novo volta ao padrão (pedido do usuário). contentColor explícito (bloco
    // Faturamento) é respeitado só quando inativo.
    // v40/v41 -- ícone sempre neutro; o sinal de ligado é o rótulo apagado.
    // v467 (mockup v496) -- dentro da lista da barra de categorias: linha ícone + nome.
    if (LocalModoLista.current) { ItemLista(item.icon, item.label, item.badgeCount, active = item.active, onClick = onClick); return }
    val fg = contentColor ?: MODULE_ICON_FG
    var balaoMi by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    Column(
        modifier = Modifier
            .widthIn(min = 42.dp)
            // v273 -- só ícone; toque longo mostra o nome num balão.
            .combinedClickable(onClick = onClick, onLongClick = { balaoMi = true })
            .padding(horizontal = 1.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BalaoNomeIcone(item.label, balaoMi) { balaoMi = false }
        BadgedBox(badge = { if (item.badgeCount > 0) BadgeContagem(item.badgeCount, verde = true) }) {
            // v44 -- ícone de recálculo gira enquanto a ação roda.
            val girando = item.key.startsWith("recalcular") && AcaoEmAndamento.ativo.value
            Box(Modifier.girar(girando)) { IconeNegrito(item.icon, contentDescription = null, tint = if (item.active) fg.copy(alpha = 0.35f) else fg /* v438 -- selecionado fica apagado */, size = MODULE_ICON_SIZE) }
        }
        // v458 (mockup v460 aprovado) -- nome de volta embaixo do ícone em todas as barras de ações.
        if (!LocalSomenteIcone.current) Text(
            item.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (item.active) androidx.compose.ui.text.font.FontWeight.Medium else androidx.compose.ui.text.font.FontWeight.Normal,
            color = if (item.active) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f) else fg,
            // v40 -- sem letreiro: o rótulo fica fixo e quebra em duas
            // linhas quando não cabe numa.
            // v41 -- uma linha só, no mesmo tamanho dos demais rótulos.
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

/**
 * Mesmo padrão de ícone+rótulo do [ModuleIconButton], mas pra ações que não
 * usam [ModuleIconItem] (Atualizar, Armazenamento, Exportar CSV/PDF,
 * Imprimir etc.) -- essas eram só `IconButton { Icon(...) }` sem nenhum
 * texto visível, espalhadas em vários blocos de DomainListScreen.kt/
 * FinanceiroScreen.kt. Ícone sempre [MODULE_ICON_SIZE] e rótulo sempre na
 * mesma posição (embaixo) pra ficar com a MESMA altura do [ModuleIconButton]
 * -- pedido do usuário ("alinhe também a altura de todos os ícones").
 * `loading = true` troca o ícone por um spinner do mesmo tamanho (usado no
 * ícone Atualizar enquanto `refreshing` está true).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LabeledIconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // Preto/branco (onSurface) por padrão -- evita que a maioria dos
    // botões do app fique verde por default quando não recebe um tint
    // explícito.
    tint: Color = MaterialTheme.colorScheme.onSurface,
    loading: Boolean = false,
    active: Boolean = false,
    badgeCount: Int = 0,
    alert: Boolean = false,
    showLabel: Boolean = true,
    // v23 -- atalhos do Início (Destaques/Alertas/Monitor/Avisos): com
    // pendência, ícone e rótulo ficam na cor normal; só a borda do
    // retângulo fica amarela e a contagem vira um círculo verde.
    realce: Boolean = false,
) {
    // v215 (mockup aprovado) -- dentro de ExportarMenu: Imprimir/PDF/Excel
    // viram itens da lista "Exportar"; os outros botões continuam fora.
    val modoExportar = LocalModoExportar.current
    if (modoExportar != 0) {
        val ehExportacao = label in ROTULOS_EXPORTAR
        if (modoExportar == 1 && ehExportacao) return
        if (modoExportar == 2) {
            if (!ehExportacao) return
            val fechar = LocalFecharExportar.current
            com.bragro.mobile.ui.theme.DropdownMenuItem(
                text = { Text(label) },
                leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                onClick = { fechar(); onClick() },
            )
            return
        }
    }
    // v467 (mockup v496) -- dentro da lista da barra de categorias: linha ícone + nome.
    if (LocalModoLista.current) { ItemLista(icon, label, badgeCount, active = active, onClick = onClick); return }
    // v22 -- todo botão de Ações muda de cor ao ser tocado e só volta no
    // segundo toque. Botões de ação única (Imprimir, PDF, Excel, Atualizar,
    // Nuvem...) ficam marcados depois do toque; o segundo toque só desmarca,
    // sem repetir a ação. Botões liga/desliga (active controlado por quem
    // chama) seguem o próprio estado.
    val marcadoState = androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    var marcado by marcadoState
    androidx.compose.runtime.LaunchedEffect(active) { if (active) marcado = false }
    val ligado = if (realce) active else active || marcado
    val realcado = realce && (alert || badgeCount > 0)
    // v40 -- bloco Ações sempre neutro: o ícone nunca fica verde.
    // v438 (mockup aprovado) -- selecionado/ligado: o ÍCONE fica apagado (os rótulos saíram na
    // v273, então só o rótulo apagado não mostrava nada); o 2º toque volta à cor normal.
    val fg = if (ligado && !realce) tint.copy(alpha = 0.35f) else tint
    var balaoLi by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    Column(
        modifier = modifier
            .widthIn(min = 42.dp)
            // v64 -- sem moldura própria: o bloco do Início tem uma só por fora.
            .then(if (realcado) Modifier.padding(2.dp) else Modifier)
            // v273 -- toque longo mostra o nome do ícone num balão.
            .combinedClickable(enabled = !loading, onLongClick = { balaoLi = true }) {
                when {
                    realce || active -> onClick()
                    marcado -> marcado = false
                    else -> { marcado = true; onClick() }
                }
            }
            .padding(horizontal = 1.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BalaoNomeIcone(label, balaoLi) { balaoLi = false }
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(MODULE_ICON_SIZE), strokeWidth = 2.dp)
        } else if (badgeCount > 0) {
            BadgedBox(
                badge = { BadgeContagem(badgeCount, verde = true) },
            ) {
                IconeNegrito(icon, contentDescription = null, tint = fg, size = MODULE_ICON_SIZE)
            }
        } else {
            IconeNegrito(icon, contentDescription = null, tint = fg, size = MODULE_ICON_SIZE)
        }
        // v273 -- rótulos saem (só ícone); fica só nos atalhos do Início (realce).
        // v445 (mockup aprovado) -- rótulos de volta embaixo dos ícones da barra de ações.
        if (showLabel && !LocalSomenteIcone.current) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (ligado) androidx.compose.ui.text.font.FontWeight.Medium else androidx.compose.ui.text.font.FontWeight.Normal,
                // Botão alternado ativo: nome em tom apagado (mesmo padrão
                // do modo escuro, agora nos dois modos).
                color = if (ligado) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f) else fg,
                // v41 -- uma linha só, no mesmo tamanho dos demais rótulos.
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

/**
 * Fileira compacta e distribuída dos ícones de um módulo. Usa FlowRow em vez
 * de Row simples pra, se não couberem todos numa linha só num aparelho mais
 * estreito, quebrar pra uma segunda linha em vez de espremer os ícones a
 * ponto de ficarem difíceis de tocar.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModuleIconRow(items: List<ModuleIconItem>, onClick: (String) -> Unit) {
    if (items.isEmpty()) return
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items.forEach { item -> ModuleIconButton(item) { onClick(item.key) } }
    }
}

/**
 * Fileira de blocos INTEIROS: mesma largura entre si, nunca quebra pra uma
 * 2ª linha (rótulo que não couber vira "..." em vez de empurrar o bloco pra
 * baixo), dentro de um contorno único com uma borda vertical fina separando
 * cada célula -- pedido do usuário (achado de auditoria: "nos blocos
 * individuais de dentro dos módulos das categorias dados, operações e
 * arquivos, crie bloco inteiro separados por bordas na vertical na mesma
 * linha, com as mesmas medidas entre eles, se algum rótulo não couber
 * coloque como gerador de caracteres"). Usado por ModuleCategoryBlock/
 * ModuleCategoryTabs (DomainListScreen.kt) e FinanceiroCategoryBlock/
 * FinanceiroCategoryTabs (FinanceiroScreen.kt) -- os ÚNICOS 4 pontos que
 * renderizam o conteúdo horizontal de Dados/Operações/Arquivos (e blocos
 * equivalentes) em TODOS os módulos, então trocar só ali (de FlowRow pra
 * este composable) já vale pro app inteiro, sem precisar editar bloco por
 * bloco em cada módulo.
 *
 * Não é um SegmentedButtonRow do Material3 (mesmo efeito visual: células
 * iguais + borda entre elas) porque aqui dentro nem todo item é uma escolha
 * única/exclusiva -- tem ação pura (Imprimir, Atualizar, Exportar) misturada
 * com toggle (Gráficos, Filtros) e até dropdown (Banco, Colunas Visíveis),
 * então não cabe a semântica de "selected" do SegmentedButton.
 *
 * Layout customizado (em vez de Row + weight por item) porque o número real
 * de células só é conhecido depois de compor o conteúdo -- vários ícones são
 * condicionais (ex.: "Gráficos" some quando isQuickView), então cada bloco
 * tem uma contagem diferente e variável; este Layout mede quantos filhos
 * realmente vieram e divide a largura igualmente entre eles.
 */
private val formaBlocoIcones = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)

@Composable
fun EqualWidthBlockRow(modifier: Modifier = Modifier, drawBackground: Boolean = true, divisoriasCurtas: Boolean = false, content: @Composable () -> Unit) {
    // Retângulo reto (SEM cantos arredondados) com fundo preenchido -- pedido
    // do usuário (achado de auditoria: "retire as bordas redondas e torne um
    // retângulo com borda bem leve na tonalidade do retângulo inteiro").
    // Fundo = surface (mesmo tom neutro que cada ícone tinha individualmente
    // antes) -- precisa de fundo AQUI agora porque ModuleIconButton/
    // LabeledIconButton deixaram de ter Card/fundo próprios (ver comentário
    // lá) -- sem isso o conteúdo ficaria "boiando" sem nenhum contorno
    // visível de bloco. Borda = outlineVariant (já era o tom mais leve
    // disponível no Material3 -- "na tonalidade do retângulo inteiro" quer
    // dizer sutil/próxima do fundo, não um contraste forte).
    // "drawBackground=false" -- caso do bloco Faturamento (Cobranças), que já
    // vive dentro de um Card com fundo verde translúcido próprio (pedido
    // anterior do usuário): sem essa opção, o fundo opaco "surface" daqui
    // cobriria o verde do Card pai. Continua desenhando borda/divisórias
    // normalmente, só pula o preenchimento de fundo.
    // Dentro do bloco Ações (v10 "abas encaixadas") os ícones ficam soltos,
    // sem fundo, borda nem divisórias -- só centralizados em células iguais.
    val solto = LocalAcoesEncaixadas.current
    val blockBg = MaterialTheme.colorScheme.background // v287 (mockup v365) -- fundo da tela, sem cinza
    // v69 -- no tema escuro escurecer um fundo quase preto deixava a linha
    // invisível: clareia em vez de escurecer quando o fundo é escuro.
    val dividerColor = if (blockBg.luminance() < 0.5f) androidx.compose.ui.graphics.lerp(blockBg, Color.White, 0.28f) else darkerBorderColor(blockBg)
    // Contagem de células só é conhecida durante a medição (measurables.size
    // abaixo) -- guardada aqui pra o drawBehind (fase de desenho, que roda
    // DEPOIS da medição desse mesmo nó, no mesmo frame) saber onde
    // desenhar as bordas verticais entre as células.
    val itemCount = remember { mutableIntStateOf(0) }
    Layout(
        content = content,
        modifier = modifier
            .fillMaxWidth()
            // v492 (plataforma v540/v548, pendência 4) -- bloco de ícones no formato das categorias:
            // branco, cantos arredondados, relevo 3D e divisórias curtas por dentro.
            .then(if (drawBackground && !solto) com.bragro.mobile.ui.theme.haloBloco(formaBlocoIcones).background(com.bragro.mobile.ui.theme.blocoCor(), formaBlocoIcones) else Modifier)
            // v64 -- divisoriasCurtas: sem borda própria (quem usa já tem a
            // moldura por fora) e linhas curtas centralizadas entre os itens.
            .then(if (solto || divisoriasCurtas) Modifier else Modifier.border(1.dp, androidx.compose.ui.graphics.Color.Transparent)) // v474 -- sem borda cinza
            .drawBehind {
                if (solto) return@drawBehind
                val n = itemCount.intValue
                if (n > 1) {
                    val itemWidthPx = size.width / n
                    val strokeWidthPx = 1.dp.toPx()
                    for (i in 1 until n) {
                        val x = itemWidthPx * i
                        // v492 -- sempre a divisória curta (sem linha de ponta a ponta).
                        drawLine(dividerColor, Offset(x, size.height * 0.28f), Offset(x, size.height * 0.72f), strokeWidth = strokeWidthPx)
                    }
                }
            },
    ) { measurables, constraints ->
        if (measurables.isEmpty()) {
            itemCount.intValue = 0
            return@Layout layout(constraints.minWidth, 0) {}
        }
        val totalWidth = constraints.maxWidth
        // v215 (mockup aprovado) -- com muitos ícones (ex.: Dados do Clima) as
        // células ficavam estreitas demais e os rótulos se embolavam; agora
        // quebra em linhas equilibradas (ex.: 8 -> 2 x 4), sempre com células
        // de largura igual e espaços iguais.
        val minCelula = 52.dp.roundToPx()
        val porLinhaMax = (totalWidth / minCelula).coerceAtLeast(1)
        val linhas = (measurables.size + porLinhaMax - 1) / porLinhaMax
        val porLinha = (measurables.size + linhas - 1) / linhas
        itemCount.intValue = if (linhas == 1) measurables.size else 0
        val itemWidth = totalWidth / porLinha
        val itemConstraints = Constraints(minWidth = itemWidth, maxWidth = itemWidth, minHeight = 0, maxHeight = Constraints.Infinity)
        val placeables = measurables.map { it.measure(itemConstraints) }
        val alturaLinha = placeables.maxOf { it.height }
        val height = alturaLinha * linhas
        layout(totalWidth, height) {
            // Centralizado nos dois eixos -- BUG real de auditoria
            // encontrado ("os icones não estão centralizados"): o item já
            // recebia Constraints(minWidth=maxWidth=itemWidth), então em
            // teoria devia preencher a célula sozinho, mas alguns filhos
            // (ex.: BancoDropdown/ColumnsPickerButton, que não são só
            // ModuleIconButton/LabeledIconButton) medem mais estreito que
            // isso -- antes cada placeable ia pro CANTO ESQUERDO da sua
            // célula (x = índice * itemWidth), sobrando o espaço vazio
            // inteiro à direita. Agora X também centraliza o placeable
            // dentro da largura da própria célula, igual já acontecia com Y.
            placeables.forEachIndexed { index, placeable ->
                val linha = index / porLinha
                val col = index % porLinha
                // última linha incompleta fica centralizada
                val naLinha = if (linha == linhas - 1) measurables.size - linha * porLinha else porLinha
                val desloc = (totalWidth - naLinha * itemWidth) / 2
                val cellX = desloc + col * itemWidth
                val x = cellX + (itemWidth - placeable.width) / 2
                val y = linha * alturaLinha + (alturaLinha - placeable.height) / 2
                placeable.placeRelative(x, y)
            }
        }
    }
}


/** true dentro do bloco Ações -- ver BlocoComFaixa/EqualWidthBlockRow. */
val LocalAcoesEncaixadas = androidx.compose.runtime.staticCompositionLocalOf { false }


/** v18 -- contador sem fundo: número em laranja com contorno fino. */
@Composable
fun BadgeContagem(n: Int, verde: Boolean = false) {
    val cor = if (verde) MaterialTheme.colorScheme.primary else corAtencao()
    Box(
        modifier = Modifier
            // v468 (mockup v497, item 4) -- sem a bolinha verde de fundo: só o número.
            .then(if (verde) Modifier.widthIn(min = 16.dp) else Modifier.border(1.dp, cor, androidx.compose.foundation.shape.RoundedCornerShape(50)))
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("$n", color = cor, fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold, lineHeight = 12.sp)
    }
}


/** v44 -- sinal global "há uma ação de recálculo rodando" (ver
 * ModuleActionButtonViewModel): faz o ícone da fileira girar. */
object AcaoEmAndamento {
    val ativo = androidx.compose.runtime.mutableStateOf(false)
}

/** Gira o conteúdo continuamente enquanto `ativo`. */
@Composable
fun Modifier.girar(ativo: Boolean): Modifier {
    if (!ativo) return this
    val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "girar")
    val graus by t.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(900, easing = androidx.compose.animation.core.LinearEasing)),
        label = "graus",
    )
    return this.graphicsLayer { rotationZ = graus }
}


/** v215 -- 0 = normal; 1 = conteúdo fora da lista Exportar; 2 = dentro da lista. */
val LocalModoExportar = androidx.compose.runtime.compositionLocalOf { 0 }
val LocalFecharExportar = androidx.compose.runtime.compositionLocalOf<() -> Unit> { {} }
private val ROTULOS_EXPORTAR = setOf("Imprimir", "PDF", "Excel", "LCDPR")

/**
 * v215 (mockup aprovado) -- Imprimir, PDF e Excel do bloco Arquivos num só
 * ícone "Exportar" com lista suspensa. O conteúdo é o mesmo de antes: os
 * botões de exportação viram itens da lista e os demais (Extrato, XML...)
 * continuam como ícones ao lado.
 */
@Composable
fun ExportarMenu(content: @Composable () -> Unit) {
    // v260 (mockup v255, item 4) -- no app volta a desmembrar: Imprimir,
    // Excel e PDF aparecem como ícones separados (a plataforma segue "Exportar").
    if (true) { content(); return }
    var aberto by remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.CompositionLocalProvider(LocalModoExportar provides 1) { content() }
    // v219 -- conteúdo centralizado na célula (antes ficava encostado à esquerda).
    Box(contentAlignment = Alignment.Center) {
        LabeledIconButton(icon = Icons.Outlined.FileDownload, label = "Exportar", onClick = { aberto = true })
        androidx.compose.material3.DropdownMenu(
            expanded = aberto,
            onDismissRequest = { aberto = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface),
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                LocalModoExportar provides 2,
                LocalFecharExportar provides { aberto = false },
            ) { content() }
        }
    }
}


/**
 * v215 (mockup aprovado) -- adicionar sai do bloco Operações e vira o botão
 * verde no canto inferior direito, com o ícone de cada módulo.
 */
@Composable
fun BotaoAdicionar(icon: ImageVector, descricao: String, onClick: () -> Unit, principal: Boolean = true) {
    androidx.compose.material3.FloatingActionButton(
        onClick = onClick,
        containerColor = if (principal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
        contentColor = if (principal) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Icon(icon, contentDescription = descricao)
    }
}

/**
 * v273 -- balão com o nome do ícone (toque longo). Fundo da página, fonte
 * preta/branca, uma linha só; some sozinho.
 */
@Composable
fun BalaoNomeIcone(texto: String, visivel: Boolean, abaixo: Boolean = false, onFechar: () -> Unit) {
    if (!visivel) return
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1600)
        onFechar()
    }
    androidx.compose.ui.window.Popup(
        alignment = Alignment.TopCenter,
        offset = if (abaixo) androidx.compose.ui.unit.IntOffset(0, with(androidx.compose.ui.platform.LocalDensity.current) { 46.dp.roundToPx() }) else androidx.compose.ui.unit.IntOffset(0, -96), // v580 -- no cabeçalho o balão abre embaixo do ícone
        onDismissRequest = onFechar,
    ) {
        val (fundoB, textoB) = com.bragro.mobile.ui.theme.balaoCores()
        Box(
            modifier = Modifier
                .padding(4.dp)
                .then(com.bragro.mobile.ui.theme.haloBloco(androidx.compose.foundation.shape.RoundedCornerShape(8.dp), 0))
                .background(fundoB, androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
        ) {
            Text(
                texto,
                style = MaterialTheme.typography.labelMedium,
                color = textoB,
                maxLines = 2,
            )
        }
    }
}

/**
 * v275 (mockup v330) -- substitui o botão verde flutuante: ícone do módulo
 * com "+" elevado na linha do título, na cor do texto.
 */
@Composable
fun NovoIconeTopo(icon: ImageVector, descricao: String, onClick: () -> Unit, mais: Boolean = true) {
    // v468 (mockup v497, itens 1/7/11) -- verde e sem recorte (o "+" aparece inteiro).
    val verde = MaterialTheme.colorScheme.primary
    BotaoTopo(onClick = onClick) {
        Box {
            com.bragro.mobile.ui.domain.IconeNegrito(icon, contentDescription = descricao, tint = verde, size = 22.dp) // v283 -- negrito
            if (mais && icon != Icons.Outlined.AddCircleOutline) MaisElevado(Modifier.align(Alignment.TopEnd).offset(x = 7.dp, y = (-6).dp)) // v580 -- ⊕
        }
    }
}

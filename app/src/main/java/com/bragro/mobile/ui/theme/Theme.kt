package com.bragro.mobile.ui.theme

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import com.bragro.mobile.data.ThemeMode
import com.bragro.mobile.data.ThemeStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

// Paleta com as cores da bandeira do Brasil, mesmo espirito visual do site
// (ver Task #62/#70 no historico do projeto) -- verde como cor principal.
// Nao-privadas (usadas tambem em ui/home/DomainVisuals.kt pra colorir cada
// secao de modulos igual ao agrupamento do site -- ver sidebar-nav.tsx).
// BrGreen (cor de categoria, sem relação com claro/escuro) continua igual.
val BrGreen = Color(0xFF2F6F4F)

// Verde da barra do bloco Ações (mockup v35): botões "+" e bloco de fazendas do Início,
// igual nos modos claro e escuro.
val VerdeBarra = Color(0xFF166534) // v587 -- paleta aprovada
val BrYellow = Color(0xFFF2C037)
// v491 (plataforma v536) -- sem azul no app: o antigo azul de apoio vira o laranja de atenção
// (cores de status só verde, amarelo, laranja e preto/branco).
val BrBlue = Color(0xFFD9822B)
// Quarta cor de apoio (fora da bandeira) so pra diferenciar a 4a secao
// ("Pessoas") das outras 3, que ja usam verde/amarelo/azul.
val BrOrange = Color(0xFFD9822B)

// Duas paletas de verde -- uma por tema -- pedido do usuário ("o ideal é
// trabalhar com duas variáveis de verde diferentes... uma paleta mais
// suave e luminosa para o Dark Mode e uma mais densa e contrastante para
// o Light Mode"). No claro, verde mais escuro/saturado (tom esmeralda
// fechado) pra não perder contraste sob luz ambiente forte; no escuro,
// verde mais suave/acinzentado (evita o efeito de "vibração" que um verde
// muito saturado causa em cima de fundo quase-preto).
val BrGreenPrimaryLight = Color(0xFF1B4D33)
val BrGreenPrimaryDark = Color(0xFF6FA98C)

// Mesmo problema do verde (ver acima), agora pro azul (BrBlue) -- pedido do
// usuário ("coloque as cores das fontes preto/branco modo claro/escuro"):
// `tertiary` usava BrBlue cru (#1E4B8A) nos DOIS temas, e esse azul escuro
// praticamente some em cima do fundo quase-preto do Escuro (baixíssimo
// contraste). Igual ao par Light/Dark do verde, uma versão mais clara só
// pro tema escuro -- qualquer `Text`/`Icon` que usava BrBlue direto (não
// MaterialTheme.colorScheme.tertiary) foi trocado pra usar o token do tema,
// que agora resolve certo nos dois casos.
val BrBlueTertiaryDark = Color(0xFFE5A35A) // v491 -- laranja no lugar do azul

// Antes só `primary/secondary/tertiary` eram definidos -- lightColorScheme()/
// darkColorScheme() NÃO derivam os outros ~20 tokens (surface, surfaceVariant,
// primaryContainer, outline etc.) a partir deles; o resto ficava no roxo
// neutro padrão do Material3, sem nenhum verde -- exatamente o que o usuário
// notou ("a tonalidade do verde... não foi aplicado nos blocos cinzas, kpis
// e botão +"). Definindo esses tokens manualmente (mistura simples de
// BrGreen com branco/preto, já que não temos a lib material-color-utilities
// pra gerar a paleta tonal de verdade) pra todo Card/FAB/superfície do app
// carregar o mesmo tom de verde da barra inferior, em vez do roxo genérico.
// Revertido -- pedido do usuário ("volte a letra preta e branca no modo
// escuro/claro"): a troca fundo<->texto de uma rodada anterior ficou
// ilegível nos testes, então letra/ícone voltam ao padrão convencional
// (claro = letra escura, escuro = letra clara).
//
// Textura única por tema -- pedido do usuário ("a textura do app será
// apenas uma em cada módulo, uma textura branca / parecida com preta e
// todas as bordas finas contornadas com verde", depois refinado pra "use
// as cores off white e cinza chumbo", depois "coloque a textura do modo
// escuro quase preto"). `background` e `surface`/`surfaceVariant` usam A
// MESMA cor plana -- off-white no claro, quase preto no escuro. Os
// blocos deixam de ter um tom de verde próprio; quem separa um bloco do
// fundo é só a borda fina verde (ver AppCard.kt/cardBorderColor, que usa
// MaterialTheme.colorScheme.primary = BrGreen).
// Paleta igual à da plataforma (pedido do usuário: "aplique o mesmo fundo da
// plataforma no app"): fundo F5F7F6/0E100F, cartões brancos/161917, bordas
// cinza, verde da marca 006F23/40A35C.
/** v587 (paleta aprovada) -- fundo, borda e texto de cada tom, no claro e no escuro.
 * -1 = campo normal; 0 = verde (certo); 1 = amarelo (atenção); 2 = laranja (alerta); 3 = azul (Telegram). */
data class TomPaleta(val fundo: Color, val borda: Color, val texto: Color)
private val TONS_CLARO = mapOf(
    -1 to TomPaleta(Color(0xFFF1F5F9), Color(0xFFE2E8F0), Color(0xFF1E293B)),
    0 to TomPaleta(Color(0xFFF0FDF4), Color(0xFFBBF7D0), Color(0xFF166534)),
    1 to TomPaleta(Color(0xFFFEFCE8), Color(0xFFFEF08A), Color(0xFF854D0E)),
    2 to TomPaleta(Color(0xFFFFF7ED), Color(0xFFFED7AA), Color(0xFF9A3412)),
    3 to TomPaleta(Color(0xFFEFF6FF), Color(0xFFBFDBFE), Color(0xFF1E40AF)),
)
private val TONS_ESCURO = mapOf(
    -1 to TomPaleta(Color(0xFF10151D), Color(0xFF2A3340), Color(0xFFF1F5F9)) /* v588 -- cinza bem mais escuro */,
    0 to TomPaleta(Color(0xFF052E16), Color(0xFF166534), Color(0xFF4ADE80)),
    1 to TomPaleta(Color(0xFF422006), Color(0xFF854D0E), Color(0xFFFACC15)),
    2 to TomPaleta(Color(0xFF431407), Color(0xFF9A3412), Color(0xFFFB923C)),
    3 to TomPaleta(Color(0xFF172554), Color(0xFF1E40AF), Color(0xFF93C5FD)),
)
@Composable
fun paletaTom(tom: Int): TomPaleta {
    val mapa = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) TONS_ESCURO else TONS_CLARO
    return mapa[tom] ?: mapa.getValue(-1)
}

private val LightColors = lightColorScheme(
    // Nada vermelho no app (pedido do usuário): "erro"/excluir/vencido em laranja.
    error = Color(0xFF9A3412),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFF7ED),
    onErrorContainer = Color(0xFF9A3412),
    // Verde mais escuro/saturado no claro -- pedido do usuário ("aumente o
    // contraste... use um verde mais profundo, tom folha/esmeralda
    // fechado"), em vez do BrGreen puro (mais claro, perdia contraste no
    // fundo off-white sob luz forte).
    // v43 -- um verde só no app, o mesmo do botão "+": VerdeBarra.
    primary = VerdeBarra,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF0FDF4),
    onPrimaryContainer = Color(0xFF166534),
    secondary = BrYellow,
    secondaryContainer = Color(0xFFFEFCE8),
    onSecondaryContainer = Color(0xFF854D0E),
    tertiary = BrBlue,
    // Fundo verde bem mais perceptível -- pedido do usuário ("deixe o tom
    // bem mais forte/perceptível, puxando mais pro verde... a cor da barra
    // inferior seja verde também"). primary=BrGreenPrimaryLight misturado a
    // 22% sobre o branco quase puro do site -- verde-sálvia claramente
    // visível. A barra inferior usa esta MESMA cor (ver BottomNavBar.kt,
    // containerColor = colorScheme.background, não mais .surface).
    // v1.6.16 (mockup v118c, opção K) -- fundo cinza limpo #FAFAFA, sem tom verde.
    background = Color(0xFFFFFFFF),
    // "surface" (cor dos Cards -- AppCard.kt/CardDefaults.cardColors() usam
    // este token, não "background") virou uma cor DIFERENTE do fundo --
    // pedido do usuário ("os blocos não tem contorno e não se destacam por
    // a cor ser a mesma"): antes eu tinha igualado surface=background pra
    // bater com a barra inferior, só que isso também apagou a diferença
    // Card vs fundo da tela (sem borda E sem contraste de cor, o bloco
    // sumia visualmente). Agora surface é um tom bem mais claro/branco
    // (só 6% de verde) -- os Cards ficam claramente mais claros que o
    // fundo verde da página, sem precisar trazer a borda de volta.
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF1F5F9),
    // Janelas (AlertDialog), menus suspensos e campos usam estes tokens --
    // sem defini-los ficavam no cinza/roxo padrão do Material3.
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    // v1.6.16 (mockup v119) -- listas suspensas na cor de onde abrem: fora
    // de bloco, na cor do fundo; dentro de um Card, o Card troca para a cor dele.
    surfaceContainer = Color(0xFFFFFFFF),
    // Janelas (AlertDialog/DatePicker): verde-acinzentado claro, um degrau
    // abaixo do campo (EFF1EE) -- campos se destacam dentro da janela,
    // igual ao Abastecimento rápido aprovado.
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFF1F5F9),
    surfaceDim = Color(0xFFF1F5F9),
    surfaceBright = Color(0xFFFFFFFF),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    // v587 (paleta aprovada) -- texto principal e rótulos/ícones.
    onBackground = Color(0xFF1E293B),
    onSurface = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF1E293B), // v589 (regra geral) -- sem letra cinza
)

private val DarkColors = darkColorScheme(
    // Nada vermelho no app (pedido do usuário): "erro"/excluir/vencido em laranja.
    error = Color(0xFFFB923C),
    onError = Color(0xFF431407),
    errorContainer = Color(0xFF431407),
    onErrorContainer = Color(0xFFFB923C),
    // Verde mais suave/acinzentado no escuro -- pedido do usuário
    // ("reduza a saturação... prefira tons de verde mais pastel,
    // acinzentados... sem poluir a tela"), em vez do BrGreen puro (mais
    // saturado, "vibrava" em cima do fundo quase-preto).
    // v43 -- mesmo verde do modo claro (o da barra de categorias).
    // v582 (item 7) -- verde claro da plataforma no escuro (--primary-texto): o escuro sumia no fundo.
    primary = Color(0xFF4ADE80),
    onPrimary = Color(0xFF052E16),
    primaryContainer = Color(0xFF052E16),
    onPrimaryContainer = Color(0xFF4ADE80),
    secondary = BrYellow,
    secondaryContainer = Color(0xFF422006),
    onSecondaryContainer = Color(0xFFFACC15),
    tertiary = BrBlueTertiaryDark,
    // Mesmo raciocínio do LightColors acima (ver comentário lá) -- 22% de
    // BrGreenPrimaryDark sobre o grafite quase-preto do site (0xFF16100B),
    // um verde musgo escuro nitidamente visível.
    background = Color(0xFF000000),
    // Cards mais CLAROS que o fundo (convenção Material de elevação no
    // escuro: quem "flutua" por cima fica mais claro, não mais escuro) --
    // mesmo motivo do LightColors acima, pra não ficarem invisíveis sem
    // borda e com a cor igual ao fundo.
    surface = Color(0xFF0B0D10),
    surfaceVariant = Color(0xFF12151A),
    // Janelas (AlertDialog), menus suspensos e campos usam estes tokens --
    // sem defini-los ficavam no cinza/roxo padrão do Material3.
    surfaceContainerLowest = Color(0xFF0B0D10),
    surfaceContainerLow = Color(0xFF0B0D10),
    surfaceContainer = Color(0xFF0B0D10),
    // Janelas: verde-musgo mais claro que o campo (3E4A3F) -- padrão do
    // Abastecimento rápido no escuro.
    surfaceContainerHigh = Color(0xFF0B0D10),
    surfaceContainerHighest = Color(0xFF12151A),
    surfaceDim = Color(0xFF000000),
    surfaceBright = Color(0xFF12151A),
    outline = Color(0xFF3A4657),
    outlineVariant = Color(0xFF262B33),
    // v587 (paleta aprovada) -- texto principal e rótulos/ícones.
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFFF1F5F9), // v589 (regra geral) -- sem letra cinza
)

// Tema Argentina (País = Argentina em Configurações): celeste e branco da
// bandeira + amarelo "Sol de Mayo" nos acentos. Mesma estrutura de tokens do
// tema verde, claro e escuro.
val ArCeleste = Color(0xFF74ACDF)
val ArSol = Color(0xFFF6B40E)

private val ArLightColors = lightColorScheme(
    // Nada vermelho no app (pedido do usuário): "erro"/excluir/vencido em laranja.
    error = Color(0xFFC2611F),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFBE3CF),
    onErrorContainer = Color(0xFF5A2A00),
    primary = Color(0xFF1F5F99),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E6F7),
    onPrimaryContainer = Color(0xFF0B2A47),
    secondary = ArSol,
    secondaryContainer = Color(0xFFFCEFCD),
    onSecondaryContainer = Color(0xFF4D3C00),
    tertiary = ArCeleste,
    background = Color(0xFFD6E8F7),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF1F7FC),
    // Janelas (AlertDialog), menus suspensos e campos usam estes tokens --
    // sem defini-los ficavam no cinza/roxo padrão do Material3.
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFFFFFFF),
    surfaceBright = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C1B1F),
    onSurfaceVariant = Color(0xFF1C1B1F),
    outline = ArCeleste,
    outlineVariant = Color(0xFFBBD6EE),
)

private val ArDarkColors = darkColorScheme(
    // Nada vermelho no app (pedido do usuário): "erro"/excluir/vencido em laranja.
    error = Color(0xFFE5A35A),
    onError = Color(0xFF3A1D00),
    errorContainer = Color(0xFF5A3A1C),
    onErrorContainer = Color(0xFFFFDDB8),
    primary = Color(0xFF8DBDE8),
    onPrimary = Color(0xFF0A2238),
    primaryContainer = Color(0xFF1F3F5C),
    onPrimaryContainer = Color(0xFFD3E6F7),
    secondary = ArSol,
    secondaryContainer = Color(0xFF5E4F26),
    onSecondaryContainer = Color(0xFFF4DFA5),
    tertiary = ArCeleste,
    background = Color(0xFF16273A),
    surface = Color(0xFF223850),
    surfaceVariant = Color(0xFF223850),
    // Janelas (AlertDialog), menus suspensos e campos usam estes tokens --
    // sem defini-los ficavam no cinza/roxo padrão do Material3.
    surfaceContainerLowest = Color(0xFF223850),
    surfaceContainerLow = Color(0xFF223850),
    surfaceContainer = Color(0xFF223850),
    surfaceContainerHigh = Color(0xFF223850),
    surfaceContainerHighest = Color(0xFF223850),
    surfaceDim = Color(0xFF223850),
    surfaceBright = Color(0xFF223850),
    onSurface = Color(0xFFE6E1E5),
    onSurfaceVariant = Color(0xFFE6E1E5),
    outline = Color(0xFF5E86AD),
    outlineVariant = Color(0xFF2E4A66),
)

// Variantes de verde por tema -- mantidas prontas caso precise de um tom
// diferente do BrGreen puro em algum lugar específico (ex.: botão +,
// ícones de destaque). A borda dos Cards usa BrGreen direto (ver
// AppCard.kt).
val BrGreenLight = Color(0xFF8FE0B5)
val BrGreenDark = Color(0xFF0C2317)

/** É "noite" (18h-6h) -- mesmo critério de isNightTime() em
 * theme-toggle.tsx, usado no modo Automático em conjunto com a preferência
 * de tema escuro do próprio Android. */
private fun isNightTimeNow(): Boolean {
    val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return h >= 18 || h < 6
}

/** Estado do tema compartilhado pelo app inteiro -- espelho do hook
 * useState + localStorage("sa-theme") de theme-toggle.tsx, só que
 * persistido via DataStore (ThemeStore) por não existir localStorage no
 * Android. Um objeto (não uma classe) porque só existe uma Activity/tela
 * de conteúdo no app, então não há necessidade de mais de uma instância. */
object ThemeController {
    private val _mode = MutableStateFlow(ThemeMode.AUTO)
    val mode: StateFlow<ThemeMode> = _mode.asStateFlow()

    private var loaded = false
    private val scope: CoroutineScope = MainScope()

    fun ensureLoaded(context: Context) {
        if (loaded) return
        loaded = true
        scope.launch(Dispatchers.IO) {
            _mode.value = ThemeStore(context.applicationContext).current()
        }
    }

    /** Avança Automático -> Claro -> Escuro -> Automático (mesmo ciclo de
     * CYCLE em theme-toggle.tsx) e persiste a escolha. */
    fun cycle(context: Context) {
        val next = when (_mode.value) {
            ThemeMode.AUTO -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.AUTO
        }
        _mode.value = next
        scope.launch(Dispatchers.IO) { ThemeStore(context.applicationContext).save(next) }
    }
}

@Composable
fun BRAgroTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { ThemeController.ensureLoaded(context) }
    val mode by ThemeController.mode.collectAsState()
    LaunchedEffect(Unit) { ModoCampo.carregar(context) }
    val campo by ModoCampo.ativo.collectAsState()

    // No modo Automático, o site reavalia "é noite?" a cada 15 minutos
    // (setInterval) pra trocar de claro pra escuro sozinho ao anoitecer, sem
    // precisar reabrir o app -- réplica aqui com um contador que força
    // recomposição no mesmo intervalo, só enquanto o modo for AUTO.
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(mode) {
        if (mode != ThemeMode.AUTO) return@LaunchedEffect
        while (true) {
            delay(15 * 60 * 1000L)
            tick++
        }
    }

    // BUG investigado (usuário: "modo automático não está identificando se é
    // dia ou noite no mobile"): o `|| systemDark` abaixo replicava
    // computeAutoDark() do site (isNightTime() || prefersDarkDevice()) ao pé
    // da letra, mas no navegador `prefers-color-scheme` é um sinal de
    // ambiente (o SO raramente fica travado num dos dois valores pra
    // sempre). No Android é o oposto: a enorme maioria dos usuários deixa o
    // tema do sistema fixo em Claro OU Escuro nas Configurações (sem
    // "agendar por horário do dia") -- ou seja, `isSystemInDarkTheme()`
    // normalmente devolve SEMPRE o mesmo valor, dia e noite. Como o OR faz
    // `dark` virar `true` sempre que QUALQUER lado for `true`, num aparelho
    // com tema do sistema fixado em Escuro o app nunca saía do escuro (nem
    // às 10h da manhã), e num aparelho fixado em Claro o horário noturno só
    // vencia depois das 18h -- em ambos os casos dava a impressão de que o
    // "Automático" simplesmente não olhava pro relógio. Fix: no modo
    // Automático o critério de dia/noite passa a ser SÓ o horário do
    // aparelho (isNightTimeNow(), faixa 6h-18h = dia), sem depender do
    // toggle de tema do sistema -- quem quiser o tema sempre-escuro
    // independente da hora já tem a opção manual "Escuro" no próprio ciclo
    // do botão (Automático -> Claro -> Escuro).
    val dark = when (mode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.AUTO -> {
            @Suppress("UNUSED_EXPRESSION") tick
            isNightTimeNow()
        }
    }
    val ar = com.bragro.mobile.ui.i18n.Idioma.argentina
    val colors = when {
        campo -> ModoCampo.cores
        ar && dark -> ArDarkColors
        ar -> ArLightColors
        dark -> DarkColors
        else -> LightColors
    }
    // Fonte Geist em todo o app -- pedido do usuario ("implemente a fonte
    // Geist no app"), ver ui/theme/Type.kt (AppTypography/GeistFontFamily).
    // surfaceTint = a própria surface: o Material 3 (1.2.1) pinta janelas
    // (AlertDialog), menus suspensos e o DatePicker misturando a cor
    // primária (verde) por cima da surface conforme a elevação -- era o
    // "fundo verde das listas suspensas e janelas". Agora ficam brancas
    // (escuro: cinza-grafite), iguais à plataforma.
    MaterialTheme(colorScheme = colors.copy(surfaceTint = colors.surface), typography = AppTypography) {
        androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier) {
            if (campo) {
                // v450 -- Modo campo: tudo maior (toque ~64 dp) e letra maior.
                val d = androidx.compose.ui.platform.LocalDensity.current
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(
                        d.density * ModoCampo.ESCALA_TOQUE, d.fontScale * ModoCampo.ESCALA_LETRA,
                    ),
                ) { content() }
            } else content()
            // v452 (mockup aprovado, C) -- tela de teste encerrado por cima de tudo.
            TesteEncerradoTela()
            // v452 (mockups v449/v453 aprovados) -- versão exigida pelo servidor.
            AtualizacaoExigidaTela()
            if (ar) {
                // Filete da bandeira (celeste / branco / celeste) no topo, com
                // fio amarelo embaixo -- mesmo detalhe do site.
                androidx.compose.foundation.layout.Column(
                    modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxWidth().height(1.5.dp).background(ArCeleste),
                    )
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxWidth().height(1.5.dp).background(Color.White),
                    )
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxWidth().height(1.5.dp).background(ArCeleste),
                    )
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxWidth().height(1.dp).background(ArSol),
                    )
                }
            }
        }
    }
}

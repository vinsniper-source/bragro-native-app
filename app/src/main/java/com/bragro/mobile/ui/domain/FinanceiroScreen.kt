package com.bragro.mobile.ui.domain

import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import android.app.Application
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CallMade
import androidx.compose.material.icons.outlined.CallReceived
import androidx.compose.material.icons.outlined.CallSplit
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowDown
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowUp
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.ViewList
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import com.bragro.mobile.ui.theme.Button
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TextButton
import com.bragro.mobile.ui.theme.TopoBarra as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.NetworkStatus
import com.bragro.mobile.data.local.LookupEntity
import com.bragro.mobile.data.repo.ConfigRepository
import com.bragro.mobile.ui.print.HtmlPrinter
import kotlinx.coroutines.launch

// Réplica mobile do agrupamento de Financeiro em src/app/(app)/m/[domain]/page.tsx
// + data-table.tsx: seletor de visão (Todos/Pagar/Receber/Conciliado/Fluxo de
// Caixa/Rateio Direto/Rateio Indireto), círculo de conciliar, vencimento em
// negrito, dropdown Período (8 categorias + intervalo manual, ver
// PeriodoFilters.kt) e dropdown Banco (só em Conciliado). Tudo calculado em
// memória sobre os registros já sincronizados (Room) -- funciona offline,
// igual ao resto do app, sem nenhum endpoint novo.
/** Só carrega a lista de bancos cadastrados (categoria "bancos" dos lookups
 * já sincronizados) -- usada pelo dropdown Banco, visível só na visão
 * Conciliado. Mesma fonte que já alimenta os dropdowns de Frota/Local/
 * Colaborador em QuickAbastecimentoDialog.kt. */
class FinanceiroFiltersViewModel(app: Application) : AndroidViewModel(app) {
    private val configRepository = ConfigRepository(app)
    var bancos = mutableStateOf<List<LookupEntity>>(emptyList())
        private set

    fun load() {
        viewModelScope.launch {
            bancos.value = configRepository.lookupsByCategory("bancos").sortedBy { it.label }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun FinanceiroScreen(
    onBack: () -> Unit,
    onNewRecord: () -> Unit,
    onEditRecord: (String) -> Unit,
    onOpenBankImport: () -> Unit,
    // Antes era um item separado no dropdown "Módulos" (Importar NF-e) --
    // pedido do usuário ("no módulo financeiro crie um botão importar xml e
    // unifique esses dois módulos"): agora vive DENTRO do Financeiro, ao
    // lado do Extrato bancário.
    onOpenNfeImport: () -> Unit,
    // "Nota com itens" (Task #156) saiu do Financeiro -- agora é um ícone
    // dentro do formulário "Novo Registro" (ver DomainFormScreen.kt/
    // onOpenNotaMultiItem), pedido do usuário ("em novo registro coloque
    // nota com itens e exclua de arquivos").
    // "Gestão Financeira" virou uma ENTRADA PRÓPRIA na lista suspensa do
    // botão Financeiro (BottomNavBar.kt), separada de "Registros" -- pedido
    // do usuário ("na barra inferior do botão financeiro insira, na lista
    // suspensa, um módulo chamado gestão financeira... agora o módulo
    // registro será só ele"). Continua sendo a MESMA tela/ViewModel
    // (mesmos registros de Financeiro, mesmo bloco Dados/Operações/Arquivos)
    // -- só muda qual seletor de visão aparece e em qual visão a tela abre,
    // ver `view`/Row do seletor abaixo.
    startInGestao: Boolean = false,
    viewModel: DomainListViewModel = viewModel(),
    filtersViewModel: FinanceiroFiltersViewModel = viewModel(),
) {
    // v72b -- opção "Esconder Financeiro e Pix em prints".
    com.bragro.mobile.ui.seguranca.ProtegerDePrints()
    LaunchedEffect(Unit) {
        viewModel.load("financeiro")
        filtersViewModel.load()
    }
    val config by viewModel.config
    val allRecords by viewModel.records
    val refreshing by viewModel.refreshing
    val offline by viewModel.offline
    val auditInfo by viewModel.auditInfo
    val context = LocalContext.current
    val bancoOptions by filtersViewModel.bancos

    // "Editado por" (ver DomainListScreen.kt) -- mesmo critério de lote por
    // lista de ids, reaproveitando o mesmo ViewModel/endpoint do módulo
    // genérico (Financeiro usa "domainId" = "financeiro" em audit_logs
    // também, já que passa pelo MESMO motor de CRUD em actions.ts).
    val recordIdsForAudit = remember(allRecords) { allRecords.mapNotNull { it["id"] } }
    LaunchedEffect(recordIdsForAudit) { viewModel.loadAuditInfo("financeiro", recordIdsForAudit) }

    // Abre já na 1ª visão de Gestão Financeira (Contas a Pagar) quando vem
    // da entrada "Gestão Financeira" da lista suspensa; abre em Registros
    // (TODOS) quando vem da entrada "Registros" normal -- ver comentário
    // de `startInGestao` acima.
    var view by remember { mutableStateOf(FinanceiroVistaPendente.consumir() ?: if (startInGestao) FinanceiroView.PAGAR else FinanceiroView.TODOS) }
    val isQuickView = view != FinanceiroView.TODOS

    // Período (8 categorias, ver PeriodoFilters.kt) + Intervalo manual +
    // Banco (só em Conciliado) -- espelho do dropdown "Período"/"Banco" do
    // site, filtrando em memória sobre os registros já sincronizados.
    var periodo by remember { mutableStateOf<PeriodoCategoria?>(null) }
    var intervalFrom by remember { mutableStateOf("") }
    var intervalTo by remember { mutableStateOf("") }
    var banco by remember { mutableStateOf<String?>(null) }
    val dateKey = if (view == FinanceiroView.PAGAR || view == FinanceiroView.RECEBER) "vcto" else "data"

    // Recolher/expandir todos os registros de uma vez -- pedido do usuário
    // ("os cards não ocultam"). ANTES esse estado só trocava o card entre
    // "resumo" (6 campos) e "completo" (todos os campos) -- ele nunca
    // escondia o card de fato, por isso parecia não funcionar. Agora
    // `allExpanded = false` esconde a lista inteira (tela limpa) e
    // `allExpanded = true` mostra todos os cards de novo, cada um começando
    // no modo resumo (o nível de detalhe de cada card continua sendo
    // controlado card a card por `cardOverrides`, sem depender mais deste
    // estado). Começa fechado -- pedido do usuário ("ao clicar no módulo a
    // tela deverá estar vazia").
    var allExpanded by remember { mutableStateOf(true) } // v470 -- Registros já vem aberto
    // Alterna vista Coluna (cards, padrão) / Tabela (grade real) -- mesmo
    // botão único (ícone+rótulo) do módulo genérico, ver RecordTable.kt e
    // o comentário completo em DomainListScreen.kt.
    var tableView by remember { mutableStateOf(false) }
    var dataDescFin by com.bragro.mobile.ui.domain.rememberOrdem("financeiro") // v582
    val tableHScroll = remember { androidx.compose.foundation.ScrollState(0) }
    val cardOverrides = remember { mutableStateMapOf<String, Boolean>() }
    // Confirmação antes de excluir -- mesmo padrão do módulo genérico
    // (DomainListScreen.kt), pedido do usuário ("implemente em todos os
    // blocos de registros os ícones ver, editar e excluir... como foi
    // aplicado em safra").
    var recordPendingDelete by remember { mutableStateOf<String?>(null) }
    // "Ver" com diálogo de leitura próprio, separado da setinha de
    // expandir -- mesmo ajuste do módulo genérico (DomainListScreen.kt).
    var recordBeingViewed by remember { mutableStateOf<String?>(null) }

    // Blocos "compatíveis com ícone" (Gráficos, Calculadoras, Recalcular
    // Vencimentos, Filtros) consolidados numa fileira só, mesmo padrão do
    // módulo genérico (DomainListScreen.kt) -- pedido do usuário ("reduza os
    // blocos que são compatíveis a ícones, distribua numa linha só").
    val expandedBlocks = remember { mutableStateMapOf<String, Boolean>() }
    // Título FIXO (nome do setor) -- pedido do usuário ("agora que os
    // ícones estão tendo rótulos, pode deixar fixo o nome do setor ao
    // invés de alterar para parecer o nome do ícone no título"): removido
    // o subtítulo que ecoava o nome do bloco aberto (ex.: "Gráficos"),
    // já que cada ícone agora mostra seu próprio rótulo embaixo.

    // Revisar (igual à plataforma): filtra os registros importados
    // (CSV/NF-e/extrato) ainda não conferidos; abrir um registro o confirma.
    val pendingReviewIds by viewModel.pendingReviewIds
    var pendingOnly by remember { mutableStateOf(false) }
    val pendingVisibleCount = remember(allRecords, pendingReviewIds) { allRecords.count { it["id"] in pendingReviewIds } }

    val filtered = remember(allRecords, view, periodo, intervalFrom, intervalTo, banco, pendingOnly, pendingReviewIds) {
        var result = filterByFinanceiroView(allRecords, view)
        result = filterByFinanceiroPeriodo(result, periodo, view)
        result = filterByDateInterval(result, dateKey, intervalFrom, intervalTo)
        if (view == FinanceiroView.CONCILIADO && !banco.isNullOrBlank()) {
            result = result.filter { it["banco"] == banco }
        }
        if (pendingOnly) result = result.filter { it["id"] in pendingReviewIds }
        result
    }
    val presetKeys = FINANCEIRO_VIEW_COLUMN_KEYS[view]
    val fluxoRows = remember(filtered, view) {
        if (view == FinanceiroView.FLUXO) computeFluxoRows(filtered.sortedBy { it["vcto"] ?: "" }) else null
    }

    // Agrupar registros vindos da MESMA NF-e (origem == "nfe" +
    // mesmo origemId, rateado em >1 fazenda) num único card -- mesma
    // lógica de financeiroGroups já existente (mas órfã, sem efeito)
    // em DomainListScreen.kt (~linhas 696-718/1390-1401): aqui é o
    // lugar certo, já que o domínio "financeiro" é roteado
    // exclusivamente pra este arquivo (ver BRAgroNavHost.kt).
    // Registros sem origem nfe ou com origemId não repetido continuam
    // soltos, um card cada, como sempre foi. Declarado aqui (contexto
    // @Composable válido) em vez de dentro do corpo do LazyColumn
    // (LazyListScope.() -> Unit não é @Composable).
    val financeiroGroups: Map<String, List<Int>> = remember(filtered) {
        val byOrigemId = mutableMapOf<String, MutableList<Int>>()
        filtered.forEachIndexed { idx, r ->
            val origemId = r["origemId"]
            if (r["origem"] == "nfe" && !origemId.isNullOrBlank()) {
                byOrigemId.getOrPut(origemId) { mutableListOf() }.add(idx)
            }
        }
        byOrigemId.filterValues { it.size > 1 }
    }
    val financeiroHiddenIndexes: Set<Int> = remember(financeiroGroups) {
        financeiroGroups.values.flatMap { it.drop(1) }.toSet()
    }
    val financeiroGroupByStartIndex: Map<Int, List<Int>> = remember(financeiroGroups) {
        financeiroGroups.values.associateBy { it.first() }
    }

    // Colunas do preset da visão atual (Pagar/Receber/Conciliado têm um
    // subconjunto fixo, ver FINANCEIRO_VIEW_COLUMN_KEYS) -- é sobre ESSE
    // conjunto que o botão "Colunas" (pedido do usuário) deixa escolher um
    // subconjunto ainda menor, tanto pra tela quanto pro CSV/PDF exportado.
    val viewColumns = remember(config, view) {
        val c = config
        if (c == null) emptyList() else presetKeys?.mapNotNull { key -> c.columns.find { it.key == key } } ?: c.columns.filter { !it.hideInTable }
    }
    var customColumnKeys by remember(view) { mutableStateOf<Set<String>?>(null) }
    val effectiveColumns = customColumnKeys?.let { keys -> viewColumns.filter { keys.contains(it.key) } } ?: viewColumns

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Column {
                        com.bragro.mobile.ui.domain.BackNavButton()
                    }
                },
                // "Pule uma linha para aparecer o nome de cada ícone quando
                // clicado" -- "Financeiro" (ou "Financeiro — visão") continua
                // sempre na 1ª linha; o nome do bloco aberto (Gráficos,
                // Calculadoras, Recalcular Vencimentos) aparece numa 2ª
                // linha, menor, só enquanto ele estiver aberto.
                title = { androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                    // v21 -- ícone verde do módulo ao lado do título.
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
                        // v274 (mockup v329) -- sem ícone ao lado do título.

                    // "Registros" (era "Financeiro") só aparece com Todos
                    // selecionado; ao clicar em outro ícone da Gestão
                    // Financeira, o nome da visão substitui a palavra por
                    // completo (não mais "Financeiro — X") -- pedido do
                    // usuário. Renomeado de "Financeiro" pra "Registros"
                    // -- pedido do usuário ("altere o nome do título do
                    // topo de financeiro para registros"): agora que
                    // "Gestão Financeira" é uma entrada própria na lista
                    // suspensa (ver `startInGestao`), esta tela só é aberta
                    // pela entrada "Registros", então o título devia
                    // dizer isso, não mais o nome genérico do setor.
                    // Título desce uma linha de fato -- mesmo padrão do
                    // Início: 1ª linha em branco, texto na linha de baixo.
                    // Setinha de recolher/expandir removida daqui -- pedido do
                    // usuário ("retire essa seta de recolher ao lado do
                    // título"); ela mora só dentro do bloco Dados agora.
                    Column {
                        // maxLines/ellipsis defensivo -- pedido do usuário
                        // ("adapte ao tamanho da fonte sem cortes e dentro
                        // do limite da tela").
                        Text(if (isQuickView) view.label else "Registros", maxLines = 2, overflow = TextOverflow.Clip, color = MaterialTheme.colorScheme.onSurface)
                    }
                
                    }
                } },
                // A seta de voltar ganha o mesmo espaçador de cima do título
                // -- pedido do usuário ("a seta [voltar] tinha que ficar na
                // mesma altura do título"): sem isso ela fica centralizada
                // na altura ORIGINAL da AppBar, mais alta que o título, que
                // desceu uma linha.
                // Nuvem/Imprimir promovidos pro canto superior direito, na
                // mesma linha do título -- pedido do usuário ("coloque em
                // todos os módulos os ícones imprimir e nuvem do lado
                // direito canto superior na mesma linha do título do
                // topo"). Saem dos blocos Registros/Distribuição (que agora
                // desaparecem -- ver Dados/Operações abaixo, que passam a
                // ocupar a linha inteira sozinhos). Mesmo Spacer de 16dp do
                // título/seta de voltar, pra ficarem alinhados na mesma
                // altura.
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    // v488 (mockup aprovado, item 11) -- Vencimento (recalcular) sobe para o topo.
                    // v580 (mockup aprovado, telas 1 e 17) -- Calcular e Recalcular vencimentos no topo; o aviso
                    // aparece no balão do próprio ícone (a faixa "Recalc. vcto" saiu).
                    if (!isQuickView) Column {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            AtalhoTopo(Icons.Outlined.Calculate, "Calcular", ativo = expandedBlocks["calculators"] == true) { expandedBlocks["calculators"] = expandedBlocks["calculators"] != true }
                            val vmVcto: ModuleActionButtonViewModel = viewModel(key = "recalc-vcto")
                            val rodando by vmVcto.running
                            val aviso by vmVcto.resultMessage
                            var mostrar by remember { mutableStateOf(false) }
                            LaunchedEffect(aviso, rodando) { if (!rodando && aviso != null) mostrar = true }
                            AtalhoTopo(
                                Icons.Outlined.EventRepeat, "Recalcular vencimentos", cor = MaterialTheme.colorScheme.primary, girando = rodando,
                                aviso = if (mostrar) aviso else null, onAvisoFechar = { mostrar = false },
                            ) { if (!rodando) { mostrar = false; vmVcto.run("recalcular-vencimentos", "Vencimentos recalculados") } }
                        }
                    }
                    // v274 (mockup v329) -- novo lançamento: ícone do módulo com "+" na linha do título.
                    if (!isQuickView) Column {
                        com.bragro.mobile.ui.domain.NovoModuloIcone("financeiro", onClick = onNewRecord)
                    }
                    Column {
                        /* v275 (mockup v331) -- sem casinha na página inicial do módulo */
                    }
                } },
            )
        },
        floatingActionButton = {}, // v274 -- sem botão flutuante
    ) { padding ->
        val cfg = config
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Seletor de visão REORGANIZADO -- pedido do usuário ("crie um
            // módulo Gestão Financeira, na lista suspensa do botão
            // Financeiro, e realoque Contas a Pagar/Receber, Fluxo,
            // Conciliado, Rateio Direto e Indireto... deixe apenas o módulo
            // Registros sozinho"): as antigas 2 fileiras de 7 segmentos
            // (Todos/Pagar/Receber/Conciliado/Fluxo/RateioDireto/
            // RateioIndireto, ver histórico abaixo) ocupavam permanentemente
            // 2 linhas inteiras de tela só pra alternar de visão. Agora só
            // "Registros" (era "Todos", ver FinanceiroView.TODOS) fica
            // como botão direto, sozinho -- as outras 6 visões especializadas
            // (status/analíticas) viram itens de uma lista suspensa única
            // "Gestão Financeira" (FinanceiroGestaoDropdownButton abaixo),
            // que ocupa a MESMA linha, reduzindo o seletor de 2 linhas pra
            // 1. Ícones Imprimir/Nuvem continuam no TopAppBar (ver actions
            // acima), já no canto superior direito, mesma linha do título,
            // mesma altura dos demais módulos -- nenhuma mudança necessária
            // ali.
            //
            // HISTÓRICO (mantido pra contexto): o layout anterior evoluiu de
            // um FlowRow de 7 chips soltos (SpaceEvenly, quebra imprevisível)
            // pra 2 fileiras de SegmentedButtonRow com título "Gestão
            // Financeira" fixo acima (achado de auditoria: "crie bloco
            // inteiro separados por bordas na vertical, com as mesmas
            // medidas... terão que ficar em duas linhas"). O nome "Gestão
            // Financeira" migrou desse título pro botão-dropdown atual.
            // Seletor de visão agora depende de QUAL ENTRADA da lista
            // suspensa abriu esta tela (ver `startInGestao` acima) -- pedido
            // do usuário ("agora o módulo registro será só ele"): o módulo
            // "Registros" não mostra mais o dropdown "Gestão Financeira"
            // ao lado (ele virou exclusivo da entrada "Gestão Financeira"),
            // e vice-versa -- cada entrada da lista suspensa mostra só o
            // controle que faz sentido pra ela, em vez dos dois lado a lado
            // sempre.
            // Bloco "Registros" (SingleChoiceSegmentedButtonRow com um
            // único botão sempre selecionado, sem função nenhuma além de
            // repetir a palavra) removido -- pedido do usuário ("exclua o
            // bloco com a palavra registros"): o título do topo já diz
            // "Registros" agora (ver TopAppBar acima), então esse botão
            // era só um texto duplicado ocupando uma linha inteira. Na
            // entrada "Gestão Financeira" (`startInGestao`) o dropdown
            // continua normalmente, só que agora sozinho na linha (sem
            // dividir espaço com o botão morto ao lado).
            // v585 (mockup aprovado, itens 2 e 7) -- os botões Dados/Operações/Arquivos rolam junto com a lista,
            // com o mesmo espaço (16 dp) dos outros módulos. Antes ficavam presos em cima e a lista vinha colada.
            val cabecalhoLista: @Composable () -> Unit = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (startInGestao) {
                // v458 (mockup v461 aprovado) -- a lista verde virou as 6 visões soltas, 2 por linha.
                com.bragro.mobile.ui.domain.OpcoesPadrao(
                    FINANCEIRO_VIEW_GESTAO.map { com.bragro.mobile.ui.domain.OpcaoPadrao(it.name, it.label, financeiroViewIcon(it)) },
                    view.name,
                    modifier = Modifier.fillMaxWidth(),
                ) { id -> view = FinanceiroView.valueOf(id) }
            }


            // Bloco 2 desmembrado em 5 categorias -- pedido do usuário
            // ("desmembre todo bloco 2 segmentando esses blocos"). Recolher
            // tudo agora só fecha os blocos de Gráficos/Calculadoras/
            // Recalcular Vencimentos que estiverem abertos -- pedido do
            // usuário ("a única função será recolher todos os blocos
            // abertos completamente"), não afeta mais os cards de
            // registro (cada um já tem sua própria setinha).
            // Dados virou o bloco largo do topo (horizontal) -- pedido do
            // usuário no desenho mais recente -- e ganhou o filtro (Banco)
            // que estava em Operações e tinha ficado faltando aqui.
            val dadosBlock =
                FinBlockSpec("Dados", MaterialTheme.typography.titleSmall, vertical = false, badgeCount = if (banco != null) 1 else 0) {
                    if (!isQuickView) {
                        ModuleIconButton(
                            ModuleIconItem("charts", com.bragro.mobile.ui.domain.IconeGraficos, "Gráficos", active = expandedBlocks["charts"] == true),
                        ) { expandedBlocks["charts"] = expandedBlocks["charts"] != true }
                    }
                    // Sem guard de view -- pedido do usuário ("quando o
                    // ícone todos tiver selecionado, tem que aparecer todos
                    // os ícones do bloco"): o Filtro (Banco) agora sempre
                    // aparece em Dados, não só na visão Conciliado.
                    BancoDropdown(banco = banco, options = bancoOptions, onSelect = { banco = it })
                    // Botão "Colunas" removido das 6 visões de Gestão
                    // Financeira (Contas a Receber/Pagar, Fluxo de Caixa,
                    // Rateio Direto/Indireto, Conciliado) -- pedido do
                    // usuário ("retire o botão ícone de colunas... e
                    // redistribua os botões com o mesmo tamanho"). Essas
                    // visões já têm colunas fixas (FINANCEIRO_VIEW_COLUMN_KEYS),
                    // então o seletor só faz sentido em "Todos" (!isQuickView).
                    // EqualWidthBlockRow já redistribui os botões restantes
                    // automaticamente.
                    if (cfg != null && !isQuickView) {
                        ColumnsPickerButton(
                            allColumns = viewColumns,
                            visibleKeys = customColumnKeys ?: viewColumns.map { it.key }.toSet(),
                            onChange = { customColumnKeys = it },
                        )
                    }
                    // Função única, esclarecida pelo usuário: só expande/
                    // recolhe os CARDS DE REGISTRO (não Gráficos/
                    // Calculadoras/Recalcular Vencimentos/Período/nenhum
                    // outro ícone). Mesma ação da setinha ao lado do título
                    // (ver TopAppBar acima) -- pedido do usuário, os dois
                    // controlam o mesmo estado.
                    // Sempre visível -- pedido do usuário ("force todos os
                    // ícones aparecerem").
                    LabeledIconButton(
                        icon = com.bragro.mobile.ui.domain.IconesVazados.ViewList,
                        label = "Registros",
                        active = allExpanded,
                        onClick = { allExpanded = !allExpanded; cardOverrides.clear() },
                    )
                    // Tabela/Coluna -- mesmo botão único do módulo genérico
                    // (achado de auditoria, pedido do usuário: "coloque em
                    // todos os módulos").
                    LabeledIconButton(
                            // v273 -- volta o ícone único alternando Bloco/Tabela.
                            icon = if (tableView) Icons.Outlined.ViewAgenda else com.bragro.mobile.ui.domain.IconesVazados.TableChart,
                            label = if (tableView) "Bloco" else "Tabela",
                            onClick = { tableView = !tableView },
                        )
                }
            val operacoesBlock =
                FinBlockSpec("Operações", MaterialTheme.typography.titleSmall, vertical = false, badgeCount = pendingVisibleCount) {
                    PeriodoDropdown(
                        periodo = periodo,
                        view = view,
                        intervalFrom = intervalFrom,
                        intervalTo = intervalTo,
                        onPeriodo = { periodo = it; if (it != null) { intervalFrom = ""; intervalTo = "" } },
                        onInterval = { from, to -> intervalFrom = from; intervalTo = to; if (from.isNotBlank() || to.isNotBlank()) periodo = null },
                    )
                    LabeledIconButton(
                        icon = Icons.Outlined.Refresh,
                        label = "Atualizar",
                        loading = refreshing,
                        onClick = { viewModel.refresh("financeiro") },
                    )
                    LabeledIconButton(
                        icon = Icons.Outlined.FactCheck,
                        // v486 (mockup aprovado, item 3) -- sem o destaque verde: a fonte fica na cor normal
                        // e o nome vira "Revisando" enquanto o filtro dos não conferidos está ligado.
                        label = if (pendingOnly) "Revisando" else "Revisar",
                        active = false,
                        badgeCount = pendingVisibleCount,
                        onClick = { pendingOnly = !pendingOnly },
                    )
                    com.bragro.mobile.ui.domain.NuvemButton() // label = "Nuvem"
                }
            val arquivosBlock =
                FinBlockSpec("Arquivos", MaterialTheme.typography.titleSmall, vertical = false) {
                    // v215 -- Imprimir/PDF/Excel num só "Exportar" com lista.
                    com.bragro.mobile.ui.domain.ExportarMenu {
                    LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconesVazados.Print, label = "Imprimir", onClick = { if (config != null) HtmlPrinter.printList(context, config!!, filtered, effectiveColumns.map { it.key }.toSet()) })
                    if (!isQuickView) {
                        LabeledIconButton(icon = Icons.Outlined.Upload, label = "Extrato", onClick = onOpenBankImport)
                        LabeledIconButton(icon = Icons.Outlined.Description, label = "XML", onClick = onOpenNfeImport)
                        // "Nota c/ itens" saiu daqui -- pedido do usuário
                        // ("em novo registro coloque nota com itens e
                        // exclua de arquivos"): agora é um ícone no topo do
                        // formulário "Novo Registro" (DomainFormScreen.kt),
                        // ao lado do ícone "Copiar último registro".
                    }
                    // Sem mais "&& filtered.isNotEmpty()" -- pedido do
                    // usuário ("force todos os ícones aparecerem").
                    if (cfg != null) {
                        // Ícone trocado pra planilha/tabela -- pedido do
                        // usuário ("use os ícones da demonstração...
                        // ficaram mais intuitivos"), em vez de um download
                        // genérico.
                        LabeledIconButton(
                            icon = Icons.Outlined.GridOn,
                            label = "Excel",
                            onClick = { exportXlsx(context, "financeiro-${view.name.lowercase()}", effectiveColumns, filtered) },
                        )
                        // Ícone próprio pra PDF -- antes chamava a mesma
                        // função do "Imprimir" (HtmlPrinter.printList, abre o
                        // diálogo de impressão do sistema), então os dois
                        // ícones faziam exatamente a mesma coisa. Agora gera
                        // o PDF direto e abre no leitor instalado (Adobe ou
                        // similar) -- pedido do usuário.
                        LabeledIconButton(
                            icon = com.bragro.mobile.ui.domain.IconesVazados.PictureAsPdf,
                            label = "PDF",
                            onClick = { HtmlPrinter.exportPdfDirect(context, cfg, filtered, effectiveColumns.map { it.key }.toSet()) },
                        )
                    }
                    }
                }
            // Nuvem e Imprimir saíram daqui -- foram promovidos pro canto
            // superior direito da TopAppBar, ao lado do título (ver Scaffold
            // acima) -- pedido do usuário. Dados/Operações/Arquivos viraram
            // uma barra oval (pill) que alterna entre categorias, mostrando
            // só os ícones da categoria selecionada -- pedido do usuário
            // ("use esse padrão com essa barra oval alternando entre as
            // categorias, mostre apenas os ícones de cada categoria"), mesmo
            // padrão aplicado nos demais módulos (DomainListScreen.kt/
            // ModuleCategoryTabs).
            // Ordem da plataforma: primeiro o Painel de monitoramento (só na
            // visão Registros; cada cartão abre a visão certa), depois Ações.
            if (!isQuickView && cfg != null) {
                val farmSel = FarmSelection.selected.value
                val painelFin = remember(allRecords, cfg, farmSel) {
                    calcularPainelModulo("financeiro", "Financeiro", cfg.columns, FarmSelection.filtrar(allRecords, "local"))
                        ?.let { p -> if (farmSel != null) p.copy(subtitulo = "⌂ ${FarmSelection.rotuloCurto()} · ${p.subtitulo}") else p }
                }
                if (painelFin != null) {
                    PainelMonitoramento(
                        painelFin,
                        modifier = Modifier.fillMaxWidth(),
                        onKpi = { k ->
                            when (k.destino) {
                                "Contas a pagar" -> view = FinanceiroView.PAGAR
                                "Contas a receber" -> view = FinanceiroView.RECEBER
                                "Já pago/recebido" -> view = FinanceiroView.CONCILIADO
                                else -> allExpanded = true
                            }
                        },
                    )
                }
            }
            BlocoComFaixa("Ações") {
                FinanceiroCategoryTabs(
                    listOf(dadosBlock, operacoesBlock, arquivosBlock),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            }
            }

            when {
                cfg == null -> {
                    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp)) {
                        cabecalhoLista()
                        Text("Carregando...", modifier = Modifier.padding(24.dp))
                    }
                }
                filtered.isEmpty() -> {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        cabecalhoLista()
                        if (!isQuickView && expandedBlocks["calculators"] == true) CalculatorsCard("financeiro", showHeader = false, onFechar = { expandedBlocks["calculators"] = false })
                        if (offline) {
                            Text(
                                "Sem conexão. Não deu para checar o servidor.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 24.dp),
                            )
                        }
                        Text("Nenhum registro nesta visão.", modifier = Modifier.padding(24.dp))
                    }
                }
                else -> {
                    val avisoOffline: @Composable () -> Unit = {
                        if (offline) Text(NetworkStatus.failureMessage(context), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                    }
                    val fRows = fluxoRows
                    if (fRows != null) {
                        LazyColumn(
                            contentPadding = PaddingValues(18.dp, 16.dp, 18.dp, 80.dp) /* v469 -- margens padrão */,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            item(key = "barra") { cabecalhoLista(); avisoOffline() }
                            // v36 -- registros sempre ocultos até tocar em Registros.
                            if (allExpanded) {
                                val fOrd = if (dataDescFin) fRows.asReversed() else fRows
                                itemsIndexed(fOrd, key = { _, it -> it.original["id"] ?: it.hashCode().toString() }) { pos, row ->
                                    if (pos == 0) SetaOrdem(dataDescFin) { dataDescFin = !dataDescFin }
                                    FluxoCard(row, onClick = { row.original["id"]?.let(onEditRecord) })
                                }
                            } else {
                                item(key = "fluxo-oculto") {
                                    Text(
                                        "Toque em Registros para exibir.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    } else {
                        val cols = effectiveColumns
                        // v585 -- abrir a calculadora volta a lista ao começo: ela entra no topo, e com a lista
                        // rolada ficava fora da tela ("a calculadora não aparece").
                        val estadoLista = androidx.compose.foundation.lazy.rememberLazyListState()
                        val calcAberta = expandedBlocks["calculators"] == true
                        LaunchedEffect(calcAberta) { if (calcAberta) estadoLista.animateScrollToItem(0) }
                        LazyColumn(
                            contentPadding = PaddingValues(18.dp, 16.dp, 18.dp, 80.dp) /* v469 -- margens padrão */,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            state = estadoLista,
                        ) {
                            item(key = "barra") { cabecalhoLista(); avisoOffline() }
                            // Gráficos/Calculadoras/Recalcular Vencimentos só
                            // aparecem na visão "Todos" -- mesmo critério do
                            // site ("visão rápida... sem Gráficos/
                            // Calculadoras/Recalcular Vencimentos") -- e só
                            // quando o ícone correspondente na fileira acima
                            // está aberto (ver Card com FlowRow acima).
                            // financeiroGroups / financeiroHiddenIndexes /
                            // financeiroGroupByStartIndex: declarados acima, antes do
                            // LazyColumn (precisam de contexto @Composable pro remember;
                            // disponíveis aqui por closure).
                            // v44 -- bug: os ícones Calculadoras e Recalc. vcto
                            // ligavam o estado, mas nenhum bloco era desenhado.
                            if (!isQuickView && expandedBlocks["calculators"] == true) {
                                item(key = "calculators") { CalculatorsCard("financeiro", showHeader = false, onFechar = { expandedBlocks["calculators"] = false }) }
                            }
                            if (false) /* v580 -- título já saiu daqui; item vazio só somava espaço */ item(key = "lanc-header") {
                                CabecalhoLancamentos(
                                    total = filtered.size,
                                    aberto = allExpanded,
                                    titulo = if (isQuickView) view.label else "Registros",
                                ) { allExpanded = !allExpanded; cardOverrides.clear() }
                            }
                            if (allExpanded) {
                            if (tableView && cols.isNotEmpty()) {
                                item(key = "table-header") {
                                    SetaOrdem(dataDescFin) { dataDescFin = !dataDescFin }
                                    RecordTableHeader(cols, tableHScroll)
                                }
                            }
                            if (tableView && cols.isNotEmpty()) {
                            // v1.6.28 (mockup v132, item 4) -- setinha só na tabela, ao lado de Data.
                            val ordenados = (if (dataDescFin) filtered.sortedByDescending { it["data"].orEmpty().take(10) } else filtered.sortedBy { it["data"].orEmpty().take(10) })
                            itemsIndexed(ordenados, key = { _, it -> it["id"] ?: it.hashCode().toString() }) { idx, record ->
                                val recordId = record["id"]
                                if (tableView && cols.isNotEmpty()) {
                                    RecordTableRow(
                                        columns = cols,
                                        record = record,
                                        domainId = "financeiro",
                                        hScroll = tableHScroll,
                                        onView = { recordBeingViewed = recordId },
                                        onEdit = { if (recordId != null) onEditRecord(recordId) },
                                        onDelete = { recordId?.let { viewModel.deleteRecord("financeiro", it) } },
                                    )
                                    return@itemsIndexed
                                }
                                // Vista Tabela continua linha-a-linha, sem agrupar (já
                                // retornou acima). Vista Bloco: registros que fazem parte de
                                // um grupo NF-e viram UM card único no primeiro índice do
                                // grupo; os demais índices do mesmo grupo são pulados.
                                if (idx in financeiroHiddenIndexes) {
                                    return@itemsIndexed
                                }
                                val groupIndexes = financeiroGroupByStartIndex[idx]
                                if (groupIndexes != null) {
                                    FinanceiroNfeGroupCard(
                                        groupRecords = groupIndexes.map { filtered[it] },
                                        onEditRecord = onEditRecord,
                                        onDeleteRequest = { idToDelete -> idToDelete?.let { viewModel.deleteRecord("financeiro", it) } },
                                    )
                                    return@itemsIndexed
                                }
                                // Mostra TODAS as colunas (não só as 6
                                // primeiras) -- mesmo pedido do usuário já
                                // aplicado ao módulo genérico
                                // (DomainListScreen.kt): "mostre o bloco
                                // completo... com todas as informações dos
                                // registros", em 2 colunas quando expandido.
                                val allCols = cols.filter { it.key == "conciliar" || !record[it.key].isNullOrBlank() }
                                val summaryCols = allCols.take(6)
                                val hasMore = allCols.size > summaryCols.size
                                // Nível de detalhe do card (resumo x completo) é
                                // só o controle individual do próprio card agora --
                                // sempre começa no resumo, independente do estado
                                // de recolher/expandir tudo (que só mostra/esconde
                                // a lista inteira, ver comentário acima).
                                val expanded = cardOverrides[recordId ?: ""] ?: false
                                val colsToShow = if (expanded) allCols else summaryCols
                                // Sem onClick no Card -- Ver/Editar/Excluir
                                // substituem o toque no bloco inteiro, mesmo
                                // padrão aplicado no módulo genérico.
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.weight(1f).padding(12.dp)) {
                                            if (expanded) {
                                                CamposDuasColunas(
                                                    itens = colsToShow,
                                                    texto = { col -> "${col.label}: " + (record[col.key] ?: "").let { v -> if (col.money) formatMoneyValue(v) else displayValueFor(col.key, v, col.type) } },
                                                ) { col -> FinanceiroFieldLine(col, record[col.key], record["operacao"]) }
                                            } else {
                                                colsToShow.forEach { col -> FinanceiroFieldLine(col, record[col.key], record["operacao"]) }
                                            }
                                            auditInfo[recordId]?.let { entry ->
                                                Text(
                                                    formatAuditEntry(entry),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(top = 6.dp),
                                                )
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                            verticalArrangement = Arrangement.spacedBy(0.dp),
                                        ) {
                                            // Setinha (expandir/recolher aqui no card) separada de Ver
                                            // (diálogo de leitura completo) -- pedido do usuário, mesmo
                                            // ajuste do módulo genérico (DomainListScreen.kt).
                                            if (hasMore) {
                                                com.bragro.mobile.ui.domain.CantoL(expanded, onClick = { cardOverrides[recordId ?: ""] = !expanded })
                                            }
                                            // "Ver" removido da vista de BLOCO -- pedido do usuário
                                            // ("retire todos os icones ver dos blocos de todos os
                                            // módulos do app native"), mesmo ajuste já feito no
                                            // módulo genérico (DomainListScreen.kt): aqui tinha
                                            // ficado órfão, único "Ver" de bloco restante no app
                                            // (continua existindo na vista Tabela, ver RecordTable.kt,
                                            // que o usuário pediu pra manter).
                                            IconButton(onClick = { if (recordId != null) onEditRecord(recordId) }, modifier = Modifier.size(28.dp)) {
                                                Icon(Icons.Outlined.Edit, contentDescription = "Editar registro", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                                            }
                                            ExcluirInline(onConfirm = { recordId?.let { viewModel.deleteRecord("financeiro", it) } })
                                        }
                                    }
                                }
                            }
                            } else {
                            // v1.6.28 (mockup v131b/v132, item 6) -- Vista Bloco: um bloco
                            // por categoria, fechado, com as parcelas dentro (valor de cada
                            // uma, vencimento e lápis), igual à plataforma. Notas de NF-e
                            // com várias fazendas continuam no cartão da nota.
                            val nfeIdx = financeiroGroupByStartIndex.values.flatten().toSet()
                            // v582 (mockup aprovado) -- a setinha ordena as notas e as categorias pela data.
                            val notasOrd = financeiroGroupByStartIndex.toList().let { l ->
                                fun d(i: List<Int>) = i.maxOfOrNull { filtered[it]["data"].orEmpty().take(10) }.orEmpty()
                                if (dataDescFin) l.sortedByDescending { d(it.second) } else l.sortedBy { d(it.second) }
                            }
                            notasOrd.forEachIndexed { pos, (start, idxs) ->
                                item(key = "nfe:$start") {
                                    if (pos == 0) SetaOrdem(dataDescFin) { dataDescFin = !dataDescFin }
                                    FinanceiroNfeGroupCard(
                                        groupRecords = idxs.map { filtered[it] },
                                        onEditRecord = onEditRecord,
                                        onDeleteRequest = { idToDelete -> idToDelete?.let { viewModel.deleteRecord("financeiro", it) } },
                                    )
                                }
                            }
                            val gruposCat = filtered.filterIndexed { i, _ -> i !in nfeIdx }
                                .groupBy { r -> r["categoria"]?.trim()?.uppercase()?.takeIf { it.isNotEmpty() } ?: "SEM CATEGORIA" }
                                .toList().let { l ->
                                    fun ini(r: List<Map<String, String?>>) = r.minOfOrNull { it["data"].orEmpty().take(10) }.orEmpty()
                                    fun fim(r: List<Map<String, String?>>) = r.maxOfOrNull { it["data"].orEmpty().take(10) }.orEmpty()
                                    if (dataDescFin) l.sortedByDescending { fim(it.second) } else l.sortedBy { ini(it.second) }
                                }
                            gruposCat.forEachIndexed { pos, (cat, rows) ->
                                item(key = "fgrp:$cat") {
                                    if (pos == 0 && notasOrd.isEmpty()) SetaOrdem(dataDescFin) { dataDescFin = !dataDescFin }
                                    var abertoCat by androidx.compose.runtime.saveable.rememberSaveable(cat) { mutableStateOf(false) }
                                    val locais = rows.mapNotNull { it["local"]?.takeIf { l -> l.isNotBlank() } }.distinct()
                                    val safras = rows.mapNotNull { it["safra"]?.takeIf { l -> l.isNotBlank() } }.distinct()
                                    val onde = listOfNotNull(
                                        if (locais.size == 1) locais[0] else if (locais.size > 1) "${locais.size} fazendas" else null,
                                        if (safras.size == 1) "Safra ${safras[0]}" else null,
                                    ).joinToString(" · ")
                                    val total = rows.sumOf { com.bragro.mobile.ui.domain.painelNum(it["liquido"]?.takeIf { v -> v.isNotBlank() } ?: it["bruto"]) }
                                    val hojeIso = java.time.LocalDate.now().toString()
                                    fun aberta(r: Map<String, String?>) = r["dataPgto"].isNullOrBlank() && r["dataReceb"].isNullOrBlank()
                                    val vencidas = rows.count { aberta(it) && it["vcto"].orEmpty().take(10).let { d -> d.length == 10 && d < hojeIso } }
                                    val receita = com.bragro.mobile.ui.domain.numerosGrupoFinanceiro(rows).first().first == "Recebidos"
                                    val pend = rows.count { it["dataPgto"].isNullOrBlank() && it["dataReceb"].isNullOrBlank() }
                                    com.bragro.mobile.ui.domain.CartaoGrupo(
                                        titulo = cat.lowercase().replaceFirstChar { it.uppercase() },
                                        qtd = rows.size,
                                        onde = onde,
                                        total = java.text.NumberFormat.getCurrencyInstance(java.util.Locale("pt", "BR")).format(total),
                                        totalRotulo = "Total",
                                        aberto = abertoCat,
                                        onToggle = { abertoCat = !abertoCat },
                                        // v585 (mockup aprovado, item 8) -- situação em palavra; "Pagos 1 de 3" no lugar de "Lançamentos".
                                        selo = if (vencidas > 0) "$vencidas vencido${if (vencidas > 1) "s" else ""}" to "pend" else if (pend > 0) "$pend pendente${if (pend > 1) "s" else ""}" to "lemb" else "Quitado" to "ok",
                                        contagemTexto = (if (receita) "Recebidos" else "Pagos") to "${rows.size - pend} de ${rows.size}",
                                        totalTom = if (vencidas > 0) 2 else if (receita) 0 else 3,
                                        numeros = com.bragro.mobile.ui.domain.numerosGrupoFinanceiro(rows).drop(1),
                                        conteudo = {
                                            com.bragro.mobile.ui.domain.LinhasParcelasFinanceiro(rows, onVer = { recordBeingViewed = it }, onEdit = { onEditRecord(it) })
                                        },
                                    )
                                }
                            }
                            }
                            }
                        }
                    }
                }
            }
        }
    }

    // Gráficos abrem numa janela (padrão da plataforma).
    if (!isQuickView && expandedBlocks["charts"] == true) {
        AlertDialog(
            onDismissRequest = { expandedBlocks["charts"] = false },
            modifier = Modifier.fillMaxWidth(0.96f),
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            title = { com.bragro.mobile.ui.domain.TituloJanela("Gráficos · Financeiro", onFechar = { expandedBlocks["charts"] = false }) }, // v276 (mockup v333) -- ✕ no título
            text = {
                Column(modifier = Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) {
                    ModuleChartsCard("financeiro", showHeader = false)
                }
            },
            confirmButton = {},
        )
    }

    if (recordPendingDelete != null) {
        ConfirmarJanela(
            titulo = "Excluir registro?",
            texto = "Essa ação não pode ser desfeita.",
            onConfirmar = {
                viewModel.deleteRecord("financeiro", recordPendingDelete!!)
                recordPendingDelete = null
            },
            onCancelar = { recordPendingDelete = null },
        )
    }
    // Diálogo de leitura do ícone "Ver" -- mesmo padrão do módulo genérico
    // (DomainListScreen.kt): mostra TODOS os campos preenchidos do
    // registro, só leitura.
    if (recordBeingViewed != null) {
        val viewedRecord = filtered.firstOrNull { it["id"] == recordBeingViewed }
        AlertDialog(
            onDismissRequest = { recordBeingViewed = null },
            title = { TituloJanela(if (isQuickView) view.label else "Registros", onFechar = { recordBeingViewed = null }) {
                    // v1.6.59 (site v302) -- Copiar para um novo lançamento, ✕ fechar.
                    if (viewedRecord != null) IconButton(onClick = {
                        CopiaParaNovo.guardar("financeiro", viewedRecord)
                        recordBeingViewed = null
                        onNewRecord()
                    }) { IconeNegrito(Icons.Outlined.ContentCopy, contentDescription = "Copiar para um novo lançamento", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp) }
                } },
            text = {
                if (viewedRecord == null) {
                    Text("Registro não encontrado.")
                } else {
                    Column(
                        modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()).padding(top = 2.dp, bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        // v580 -- cada campo num bloco interno, 2 por linha (igual às outras janelas de detalhe).
                    CamposVerBlocos(effectiveColumns.filter { it.key != "conciliar" && !viewedRecord[it.key].isNullOrBlank() }, viewedRecord, "financeiro")
                    auditInfo[recordBeingViewed]?.let { entry ->
                            Text(
                                formatAuditEntry(entry),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {},
        )
    }
}

// Uma linha de campo dentro do card de registro do Financeiro -- trata o
// caso especial "conciliar" (bolinha) + status-like (pill) + o negrito de
// isFinanceiroBoldColumn, mesmo critério de antes, só que reaproveitado em
// 1 ou 2 colunas.
// "operacao" (do mesmo registro) só é usado pra decidir a cor de Bruto/
// Liquido -- verde quando a Operação é uma entrada (receita, isReceitaOp),
// laranja-âmbar quando é saída (despesa). Não afeta nenhuma outra coluna.
@Composable
private fun FinanceiroFieldLine(col: com.bragro.mobile.data.model.ColumnConfig, value: String?, operacao: String? = null) {
    when {
        col.key == "conciliar" -> {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                ConciliarDot(value == "true")
                Text(" ${col.label}", style = MaterialTheme.typography.bodySmall)
            }
        }
        value.isNullOrBlank() -> {}
        isStatusLikeColumn(col.key) -> StatusBadge(value)
        else -> {
            val displayValue = if (col.money) {
                formatMoneyValue(value)
            } else if (col.key == "itensNf" || (value.trim().startsWith("[") && col.key.contains("itens", ignoreCase = true))) {
                formatItensNf(value)
            } else {
                displayValueLista(col.key, value, col.type)
            }
            // Mesmo critério do módulo genérico: negrito só no valor
            // preenchido, cabeçalho normal -- "vcto" (isFinanceiroBoldColumn)
            // ganha um destaque extra de cor, sem dobrar o negrito na linha.
            // Bruto/Liquido (valores de receita/despesa) ganham prioridade
            // sobre o negrito azul do vcto -- pedido do usuário sobre a cor
            // da fonte dos valores.
            val moneyColor: Color? = null
            RotuloValorLinha(
                rotulo = col.label,
                valor = semQuebra(displayValue),
                modifier = Modifier.padding(vertical = 2.dp),
                corValor = moneyColor ?: Color.Unspecified,
            )
        }
    }
}

// Card único pra um GRUPO de registros vindos da MESMA NF-e (mesmo
// origemId, rateado em >1 fazenda) -- réplica adaptada de
// FinanceiroNfeGroupCard em DomainListScreen.kt (~linha 1842), que ficava
// órfã lá (o domínio "financeiro" nunca passa por aquele arquivo). Segue o
// mesmo padrão visual de Card/Column/Row já usado nos cards individuais
// deste arquivo: cabeçalho com Doc/NF + Entidade + Data + Categoria, badge
// "{N} fazendas · {total}", e uma sub-linha por fazenda com local + itensNf
// formatado (formatItensNf) + valor bruto + ícones editar/excluir
// individuais -- cada fazenda continua sendo seu próprio registro,
// editável/excluível separadamente; só a apresentação é agrupada.
@Composable
private fun FinanceiroNfeGroupCard(
    groupRecords: List<Map<String, String?>>,
    onEditRecord: (String) -> Unit,
    onDeleteRequest: (String?) -> Unit,
) {
    val first = groupRecords.first()
    val totalBruto = groupRecords.sumOf { it["bruto"]?.toDoubleOrNull() ?: 0.0 }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TituloBloco("Doc/NF ${first["docNf"].takeUnless { it.isNullOrBlank() } ?: "—"}")
            Text(
                listOfNotNull(
                    first["entidade"]?.takeIf { it.isNotBlank() }?.let { exibirTexto(it, true) },
                    first["data"]?.let { displayValueFor("data", it, "date") }?.takeIf { it.isNotBlank() },
                    first["categoria"]?.takeIf { it.isNotBlank() }?.let { exibirTexto(it) },
                ).joinToString(" · "),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LinhaValor("${groupRecords.size} fazendas", formatMoneyValue(totalBruto.toString()), tamanho = 14.5f)
            groupRecords.forEach { rec ->
                val recId = rec["id"]
                BlocoInterno(espaco = 5.dp) {
                    TituloBloco(rec["local"].takeUnless { it.isNullOrBlank() }?.let { exibirTexto(it, true) } ?: "—", tamanho = 13.5f) {
                        EditarExcluir(onEditar = { if (recId != null) onEditRecord(recId) }, onExcluir = { onDeleteRequest(recId) })
                    }
                    LinhaValor("Valor", formatMoneyValue(rec["bruto"] ?: "0"))
                    rec["itensNf"]?.takeIf { it.isNotBlank() }?.let { itens ->
                        Text(formatItensNf(itens), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

/** Espelho de ConciliarDot (data-table.tsx): círculo preenchido (verde) se
 * conciliado, só contorno se pendente. */
@Composable
private fun ConciliarDot(conciliado: Boolean) {
    val borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
    Box(
        modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(if (conciliado) MaterialTheme.colorScheme.primary else Color.Transparent)
            .border(1.dp, borderColor, CircleShape),
    )
}

// As 6 visões especializadas agrupadas no dropdown "Gestão Financeira" --
// pedido do usuário ("crie um módulo Gestão Financeira... e realoque Contas
// a Pagar/Receber, Fluxo, Conciliado, Rateio Direto e Indireto"). TODOS
// ("Registros") fica de fora de propósito -- vira o botão sozinho ao lado
// (ver call site acima), não faz parte deste grupo.
private val FINANCEIRO_VIEW_GESTAO = listOf(
    FinanceiroView.PAGAR,
    FinanceiroView.RECEBER,
    FinanceiroView.CONCILIADO,
    FinanceiroView.FLUXO,
    FinanceiroView.RATEIO_DIRETO,
    FinanceiroView.RATEIO_INDIRETO,
)

// Botão-dropdown "Gestão Financeira" -- substitui a antiga 2ª fileira de
// SegmentedButton (Pagar/Receber/Conciliado/Fluxo/RateioDireto/
// RateioIndireto, ver histórico no call site acima). Mesmo visual de
// destaque do antigo seletor (BrGreen sólido + branco quando uma dessas 6
// visões está ativa, neutro quando não) -- só que agora como lista suspensa
// (DropdownMenu, mesmo componente já usado em PeriodoDropdown/BancoDropdown
// nesta mesma tela) em vez de ocupar uma linha inteira sempre visível. O
// rótulo do botão mostra o nome da visão ativa quando é uma destas 6, ou
// "Gestão Financeira" quando nenhuma está selecionada (visão atual é
// Registros ou nenhuma ainda escolhida deste grupo).
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun FinanceiroGestaoDropdownButton(view: FinanceiroView, onSelect: (FinanceiroView) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    val ativo = view in FINANCEIRO_VIEW_GESTAO
    Box(modifier = modifier) {
        com.bragro.mobile.ui.theme.OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            destaque = ativo,
        ) {
            Icon(if (ativo) financeiroViewIcon(view) else Icons.Outlined.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                if (ativo) view.label else "Gestão Financeira",
                maxLines = 2,
                overflow = TextOverflow.Clip,
                modifier = Modifier.weight(1f),
            )
        }
        // Fundo verde (mesma cor do botão quando a conta/visão está
        // selecionada) -- pedido do usuário ("coloque a cor do fundo da
        // lista suspensa de Financeiro na cor da conta selecionada, verde").
        // Item ativo ganha destaque (verde mais escuro) dentro da lista;
        // ícone/texto brancos em toda a lista pra manter contraste sobre o
        // fundo verde.
        com.bragro.mobile.ui.theme.MenuSuspenso(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            // material3 1.2.1 (versao real do projeto) nao tem o parametro
            // containerColor em DropdownMenu (só chegou na 1.3.0) -- por
            // isso o fundo verde é aplicado envolvendo os itens num Column
            // próprio em vez de via parametro, que não existe nessa versão.
            Column(modifier = Modifier.background(com.bragro.mobile.ui.theme.BrGreen)) {
                FINANCEIRO_VIEW_GESTAO.forEach { v ->
                    DropdownMenuItem(
                        text = { Text(com.bragro.mobile.ui.domain.exibirTexto(v.label), maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color.White) },
                        leadingIcon = { Icon(financeiroViewIcon(v), contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White) },
                        modifier = if (v == view) Modifier.background(Color.Black.copy(alpha = 0.15f)) else Modifier,
                        onClick = { onSelect(v); expanded = false },
                    )
                }
            }
        }
    }
}

// Bloco 2 desmembrado em 5 categorias -- pedido do usuário ("desmembre todo
// bloco 2 segmentando esses blocos"): cada categoria vira um Card próprio
// com título acima (proporcional ao tamanho/quantidade de ícones do bloco)
// e o conteúdo em fileira (horizontal) ou coluna (vertical, só o bloco
// "Dados"). Posições seguem o esboço do usuário (ver dadosBlock/
// operacoesBlock/arquivosBlock/armazenamentoBlock/distribuicaoBlock, mais
// abaixo, dentro de FinanceiroScreen).
private data class FinBlockSpec(
    val title: String,
    val titleStyle: androidx.compose.ui.text.TextStyle,
    val vertical: Boolean,
    val badgeCount: Int = 0,
    val content: @Composable () -> Unit,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FinanceiroCategoryBlock(spec: FinBlockSpec, modifier: Modifier = Modifier, fillHeight: Boolean = false) {
    Column(modifier = modifier) {
        // BUG corrigido: quando o título ficava vazio, eu escondia o Text
        // por completo (if isNotEmpty) -- só que isso também removia o
        // ESPAÇO que o título ocupava, fazendo os blocos de 1 ícone
        // (Registros/Distribuição, sem título) ficarem mais altos que os
        // vizinhos com título (Dados/Operações), já que sobrava toda a
        // altura da linha pro Card sem nada "comendo" espaço em cima. Agora
        // o Text sempre existe (reserva a mesma altura em todo bloco da
        // linha) -- só o CONTEÚDO fica vazio quando spec.title é "".
        Text(
            spec.title,
            style = spec.titleStyle,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
        )
        if (spec.vertical) {
            // Centralizado (horizontal e vertical) -- pedido do usuário
            // ("centralize o ícone da impressora"); fillMaxHeight aqui
            // pra sobrar espaço de verdade pro Arrangement.Center atuar.
            // BUG corrigido: antes o Card sempre forçava fillMaxHeight(), o
            // que quebra a medição quando dois blocos ficam EMPILHADOS dentro
            // de uma Column sem altura própria (caso de Operações+Arquivos),
            // dentro de uma Row medida por IntrinsicSize.Min -- um bloco
            // "roubava" a altura do outro. Agora só usa `weight(1f)` quando o
            // chamador pede explicitamente via `fillHeight`.
            // Sem Card "por fora" -- pedido do usuário ("retire as bordas
            // das categorias que tiverem um bloco dentro do outro, retire a
            // borda externa"): cada ícone dentro já é seu próprio Card com
            // borda (ModuleIconButton/LabeledIconButton), então o Card
            // externo só duplicava a borda.
            Column(
                modifier = Modifier.fillMaxWidth().let { if (fillHeight) it.weight(1f) else it }.padding(8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            ) { spec.content() }
        } else {
            // Sem Card "por fora" envolvendo tudo -- pedido do usuário ("em
            // todos os módulos, por categorias: dados, operações, arquivos
            // torne-os blocos com ícones individuais e redistribua de forma
            // que preencha toda a linha"): cada ícone já é seu próprio Card
            // (ver ModuleIconButton/LabeledIconButton em ModuleIconRow.kt),
            // então envolver tudo de novo aqui só duplicava a borda (card
            // dentro de card). SpaceEvenly distribui os cards individuais
            // pra ocupar a largura inteira da linha, mesmo padrão já usado
            // no seletor de visão "Gestão Financeira".
            // weight(1f) condicional preservado aqui (migrado do Card antigo)
            // -- é o que faz Dados/Operações combinarem em altura com
            // Nuvem/Imprimir ao lado, dentro da Row com IntrinsicSize.Min.
            // EqualWidthBlockRow (ModuleIconRow.kt) -- achado de auditoria:
            // ícones viram células de mesma largura, bloco único com borda
            // vertical entre elas, numa linha só (ellipsis se não couber),
            // em vez do FlowRow de Cards soltos de largura própria.
            EqualWidthBlockRow(
                modifier = Modifier.let { if (fillHeight) it.weight(1f) else it },
            ) { spec.content() }
        }
    }
}

// Barra oval (pill) alternando entre categorias (Dados/Operações/Arquivos),
// mostrando só os ícones da categoria selecionada -- pedido do usuário. Ver
// ModuleCategoryTabs (DomainListScreen.kt) pro mesmo padrão nos demais
// módulos; duplicado aqui (em vez de compartilhado) pelo mesmo motivo de
// FinanceiroCategoryBlock/ModuleCategoryBlock -- evitar mexer em código
// compartilhado entre os dois arquivos.
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun FinanceiroCategoryTabs(blocks: List<FinBlockSpec>, modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf(0) }
    val safeSelected = selected.coerceIn(0, blocks.size - 1)
    // v467 (mockup v496 aprovado) -- um bloco por linha na metade; a lista abre ao lado.
    com.bragro.mobile.ui.domain.BarraCategoriasLista(blocks.map { it.title }, modifier, avisos = blocks.map { it.badgeCount }, tons = blocks.map { if (it.title == "Operações") 1 else 0 } /* v490 (lote14 #3) -- Operações = pendências (amarelo); Dados = filtros (verde) */) { i -> blocks[i].content() }
}

// shareFinanceiroResumo (ícone Compartilhar em txt) removido -- pedido do
// usuário ("exclua o ícone de compartilhar em txt, não só nesse módulo mas
// como em todos os outros").

/** Botão-dropdown "Período" -- 9 categorias de recorrência/vencimento
 * (inclui "Diário", adicionado em paralelo no site) + um intervalo de datas
 * manual (De/Até), espelho do dropdown Período do site (data-table.tsx). Em
 * Contas a Pagar/Receber as categorias viram janela de Vencimento; nas
 * demais visões casam pelo campo "Periodo" do registro. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PeriodoDropdown(
    periodo: PeriodoCategoria?,
    view: FinanceiroView,
    intervalFrom: String,
    intervalTo: String,
    onPeriodo: (PeriodoCategoria?) -> Unit,
    onInterval: (String, String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    // v285 (mockup v359 item 14) -- datas no formato brasileiro na tela; o filtro segue em AAAA-MM-DD.
    var fromText by remember(intervalFrom) { mutableStateOf(com.bragro.mobile.ui.domain.isoDateToBr(intervalFrom)) }
    var toText by remember(intervalTo) { mutableStateOf(com.bragro.mobile.ui.domain.isoDateToBr(intervalTo)) }
    val hasFilter = periodo != null || intervalFrom.isNotBlank() || intervalTo.isNotBlank()

    // Ganhou rótulo "Período" -- varredura geral pedida pelo usuário
    // ("alguns ícones não receberam rótulos como colunas e períodos,
    // filtros"). contentAlignment = Center -- BUG real de auditoria
    // ("ainda há ícones que não estão centralizados"): sem isso o Box
    // "âncora" do DropdownMenu posicionava o LabeledIconButton no canto
    // superior-esquerdo em vez de centralizado dentro da célula de
    // EqualWidthBlockRow.
    Box(contentAlignment = Alignment.Center) {
        // v478 (mockup 11) -- a lista da barra fica aberta para o menu aparecer.
        androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.domain.LocalNaoFecharLista provides true) { LabeledIconButton(
            icon = Icons.Outlined.CalendarMonth,
            label = "Período",
            active = hasFilter,
            // Sem tint proprio -- herda onSurface (preto/branco), pedido do
            // usuario ("tire o fundo verde de todos os blocos individuais").
            onClick = { expanded = true },
        ) }
        com.bragro.mobile.ui.theme.MenuSuspenso(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("Todos os períodos") }, onClick = { onPeriodo(null); expanded = false })
            HorizontalDivider()
            Text(
                if (view == FinanceiroView.PAGAR || view == FinanceiroView.RECEBER) "Filtrar por vencimento" else "Filtrar por recorrência",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
            PeriodoCategoria.values().forEach { cat ->
                DropdownMenuItem(
                    text = { Text(com.bragro.mobile.ui.domain.exibirTexto(cat.label), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    onClick = { onPeriodo(cat); expanded = false },
                )
            }
            HorizontalDivider()
            // v278 (mockup v335) -- "Aplicar intervalo" vira ✓ verde na linha do intervalo.
            Row(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Ou por datas (${if (view == FinanceiroView.PAGAR || view == FinanceiroView.RECEBER) "Vencimento" else "Data"})",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(1f),
                )
                com.bragro.mobile.ui.domain.SalvarIcone(onClick = { onInterval(com.bragro.mobile.ui.domain.brDateToIso(fromText.trim()), com.bragro.mobile.ui.domain.brDateToIso(toText.trim())); expanded = false }, descricao = "Aplicar intervalo")
            }
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                OutlinedTextField(
                    value = fromText,
                    onValueChange = { fromText = it },
                    label = { Text("De") },
                    placeholder = { Text("dd/mm/aaaa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    colors = appFieldColors(),
                )
                OutlinedTextField(
                    value = toText,
                    onValueChange = { toText = it },
                    label = { Text("Até") },
                    placeholder = { Text("dd/mm/aaaa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = appFieldColors(),
                )
            }
        }
    }
}

/** Botão-dropdown "Filtros" (Banco) -- só na visão Conciliado, mesma lista de
 * bancos cadastrados (lookups categoria "bancos") usada no formulário de
 * registro. Ícone de filtro em vez do específico de banco -- pedido do
 * usuário ("consolide todos os filtros de coluna num bloco Filtros, só
 * ícone"), mesmo critério do site (data-table.tsx). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BancoDropdown(banco: String?, options: List<LookupEntity>, onSelect: (String?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val hasFilter = !banco.isNullOrBlank()

    // contentAlignment = Center -- mesmo fix de PeriodoDropdown acima.
    Box(contentAlignment = Alignment.Center) {
        // v478 (mockup 11) -- a lista da barra fica aberta para o menu aparecer.
        androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.domain.LocalNaoFecharLista provides true) { LabeledIconButton(
            icon = com.bragro.mobile.ui.domain.IconesVazados.FilterAlt,
            label = "Filtros",
            active = hasFilter,
            // Sem tint proprio -- herda onSurface (preto/branco), pedido do
            // usuario ("tire o fundo verde de todos os blocos individuais").
            onClick = { expanded = true },
        ) }
        com.bragro.mobile.ui.theme.MenuSuspenso(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("Todos os bancos") }, onClick = { onSelect(null); expanded = false })
            HorizontalDivider()
            Text("Filtrar por banco", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
            options.forEach { opt ->
                // maxLines/ellipsis -- achado de auditoria: nome de banco
                // cadastrado pelo usuário pode ser mais longo que "Todos os
                // bancos".
                DropdownMenuItem(
                    text = { Text(com.bragro.mobile.ui.domain.exibirTexto(opt.label), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    onClick = { onSelect(opt.value); expanded = false },
                )
            }
        }
    }
}

/** Ícone de cada visão do Financeiro no seletor -- pedido do usuário
 * ("transforme os botões [...] em ícones"), um bem diferente do outro pra
 * não confundir (setas opostas pra Pagar/Receber, check pra Conciliado,
 * tendência pra Fluxo de Caixa, split/árvore pros dois Rateios). */
// Pagar/Receber trocados de ArrowUpward/ArrowDownward pra CallMade/
// CallReceived -- pedido do usuário ("substitua os ícones de a pagar e
// receber, não está intuitivo"): setas simples de cima/baixo confundiam
// (pareciam ordenação, não fluxo de caixa); CallMade/CallReceived (seta
// saindo/entrando de um canto) é o par clássico de "saída"/"entrada" de
// dinheiro, bem mais claro.
private fun financeiroViewIcon(v: FinanceiroView) = when (v) {
    FinanceiroView.TODOS -> com.bragro.mobile.ui.domain.IconesVazados.ViewList
    FinanceiroView.PAGAR -> Icons.Outlined.CallMade
    FinanceiroView.RECEBER -> Icons.Outlined.CallReceived
    FinanceiroView.CONCILIADO -> Icons.Outlined.CheckCircle
    FinanceiroView.FLUXO -> Icons.Outlined.TrendingUp
    FinanceiroView.RATEIO_DIRETO -> Icons.Outlined.CallSplit
    FinanceiroView.RATEIO_INDIRETO -> Icons.Outlined.AccountTree
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FluxoCard(row: FluxoRow, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "${row.original["entidade"] ?: "—"} — ${row.original["categoria"] ?: "—"}",
                fontWeight = FontWeight.Medium,
            )
            Text("Data movimento: ${row.dataMovimento?.let { displayValueFor("data", it, "date") } ?: "—"}", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Verde (receita) / laranja-âmbar (despesa) -- pedido do
                // usuário ("trocarmos a cor da fonte dos valores de receita e
                // despesa? -> Verde (receita) / Laranja ou âmbar (despesa)").
                // "Entrada" já era colorScheme.primary (verde, adapta tema);
                // "Saída" trocou de colorScheme.error (vermelho) pra BrOrange.
                if (row.entrada > 0) Text("Entrada: ${formatMoneyValue(row.entrada.toString())}")
                if (row.saida > 0) Text("Saída: ${formatMoneyValue(row.saida.toString())}")
            }
            Text("Saldo acumulado: ${formatMoneyValue(row.saldoAcumulado.toString())}", fontWeight = FontWeight.Bold)
        }
    }
}

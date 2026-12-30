package com.bragro.mobile.ui.nav

import androidx.activity.compose.BackHandler
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.bragro.mobile.data.local.AppDatabase
import com.bragro.mobile.data.repo.AuthRepository
import com.bragro.mobile.ui.analises.AnalisesScreen
import com.bragro.mobile.ui.basededados.BaseDeDadosScreen
import com.bragro.mobile.ui.csvimport.CsvImportScreen
import com.bragro.mobile.ui.dre.DreScreen
import com.bragro.mobile.ui.livrocaixa.LivroCaixaScreen
import com.bragro.mobile.ui.drone.DroneScreen
import com.bragro.mobile.ui.fieldview.FieldviewScreen
import com.bragro.mobile.ui.domain.BankImportScreen
import com.bragro.mobile.ui.domain.DomainFormScreen
import com.bragro.mobile.ui.domain.DomainListScreen
import com.bragro.mobile.ui.domain.FinanceiroScreen
import com.bragro.mobile.ui.home.HomeScreen
import com.bragro.mobile.ui.login.LoginScreen
import com.bragro.mobile.ui.insumos.ControleInsumosScreen
import com.bragro.mobile.ui.nfe.NfeImportScreen
import com.bragro.mobile.ui.pedidos.PedidoMultiItemScreen
import com.bragro.mobile.ui.cotacoes.CotacaoMultiItemScreen
import com.bragro.mobile.ui.operacoes.OperacoesScreen
import com.bragro.mobile.ui.romaneio.RomaneioQuickScreen
import com.bragro.mobile.ui.pragas.PragaFotoScreen
import com.bragro.mobile.ui.domain.ColheitaQrScreen
import com.bragro.mobile.ui.domain.FrotaQrScreen
import com.bragro.mobile.ui.estoque.ReconciliacaoEstoqueScreen
import com.bragro.mobile.ui.fieldview.PrescricaoScreen
import com.bragro.mobile.ui.fieldview.PrescricaoNovoScreen
import com.bragro.mobile.ui.dossie.DossieScreen
import com.bragro.mobile.ui.simulador.SimuladorScreen
import com.bragro.mobile.ui.orcamento.OrcamentoScreen
import com.bragro.mobile.ui.orcamento.OrcamentoListScreen
import com.bragro.mobile.ui.nfe.NfeScreen
import com.bragro.mobile.ui.seguranca.SegurancaScreen
import com.bragro.mobile.ui.settings.SettingsScreen
// Pivôs de Irrigação (Lindsay FieldNET/Valley 365-AgSense/Reinke ReinCloud) --
// pedido do usuário com documentação técnica de integração OAuth2. Mesmo
// scaffolding dos demais módulos com fabricante externo (Frota/Romaneio/
// Pecuária): cadastro/telemetria/"controle" manuais, sync real fica stub.
import com.bragro.mobile.ui.pivos.PivosScreen
import com.bragro.mobile.ui.silos.SilosScreen

private object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val DRE = "dre"
    const val ANALISES = "analises"
    const val LIVRO_CAIXA = "livro_caixa"
    const val DRONE = "drone"
    const val FIELDVIEW = "fieldview"
    const val NFE_IMPORT = "nfe_import"
    const val CONTROLE_INSUMOS = "controle_insumos"
    const val OPERACOES = "operacoes"
    const val ROMANEIO_QUICK = "romaneio_quick"
    // v583 -- Passaporte da carga.
    const val PASSAPORTE = "passaporte"
    const val PRAGA_FOTO = "praga_foto"
    const val FROTA_QR = "frota_qr"
    const val COLHEITA_QR = "colheita_qr"
    const val RECONCILIACAO_ESTOQUE = "reconciliacao_estoque"
    const val PRESCRICAO = "prescricao"
    const val PRESCRICAO_NOVO = "prescricao_novo"
    const val DOSSIE = "dossie"
    const val SIMULADOR = "simulador"
    // Pivôs de Irrigação (Task #904-909) -- entrada própria na barra, mesmo
    // critério de Prescrição/Reconciliação abaixo.
    const val PIVOS = "pivos"
    const val SILOS = "silos"
    // NF-e -- módulo novo (Task #628, ausente por completo no app até aqui).
    // Não confundir com NFE_IMPORT acima (import de XML dentro de
    // Financeiro, feature diferente e pré-existente).
    const val NFE = "nfe"
    // Orçamentos -- lista/histórico (Task #710, auditoria de paridade
    // site-vs-native: só existia o form de registro, sem tela pra ver/
    // filtrar/conferir orçamentos já lançados). ORCAMENTO_LISTA vira o
    // destino do botão "Orçamentos" na barra inferior; ORCAMENTO_NOVO
    // continua sendo o form (agora aberto pelo FAB "+" dentro da lista).
    const val ORCAMENTO_LISTA = "orcamento_lista"
    const val ORCAMENTO_NOVO = "orcamento_novo"
    const val BANK_IMPORT = "bank_import"
    const val SETTINGS = "settings"
    const val BASE_DE_DADOS = "base_de_dados"
    // v326 -- tela Fazendas logo após o login (casinha leva ao Início).
    const val FAZENDAS = "fazendas"
    // v582 -- cadastro de piquetes e currais aberto pelo login.
    const val PECUARIA_CADASTRO = "pecuaria_cadastro"
    const val CSV_IMPORT = "csv_import"
    const val SEGURANCA = "seguranca"
    const val PAINEL_DONO = "painel_dono"
    const val DOMAIN_LIST = "domain/{domainId}"
    const val DOMAIN_FORM_NEW = "domain/{domainId}/new"
    const val DOMAIN_FORM_EDIT = "domain/{domainId}/edit/{recordId}"

    fun domainList(domainId: String) = "domain/$domainId"
    fun domainFormNew(domainId: String) = "domain/$domainId/new"
    fun domainFormEdit(domainId: String, recordId: String) = "domain/$domainId/edit/$recordId"
}

// Telas "principais" (acessadas pela barra inferior -- ver
// ui/nav/BottomNavBar.kt): Início e a lista de qualquer domínio -- cada aba
// da barra agora abre um dropdown com as atividades do setor (pedido do
// usuário), em vez de navegar pra uma tela "Módulos" própria (removida daqui
// -- ver BottomNavBar.kt). Telas mais "de fluxo" (formulário, DRE, Análises,
// importação de NF-e, romaneio, login) ficam sem a barra, mesmo critério já
// usado nelas de ter seu próprio botão "Voltar".
// Barra inferior SEMPRE por cima -- pedido do usuário ("sobrepor a barra
// inferior sempre"): aparece em todas as telas (formulários, DRE, Simulador
// etc.), só some no login e enquanto a rota ainda não foi resolvida.
private fun showsBottomBar(route: String?): Boolean =
    // v23 -- barra inferior só no Início; telas internas têm seta e casinha.
    route == Routes.HOME

@Composable
fun BRAgroNavHost() {
    val navController = rememberNavController()
    // Botão "casinha" do cabeçalho dos módulos: volta direto para a Início.
    com.bragro.mobile.ui.domain.HomeNavigator.goHome = {
        navController.navigate(Routes.HOME) {
            popUpTo(Routes.HOME)
            launchSingleTop = true
        }
    }
    val context = LocalContext.current
    var startDestination by remember { mutableStateOf<String?>(null) }

    // Decide a tela inicial olhando so o Room (funciona 100% offline -- nao
    // depende de nenhuma chamada de rede pra saber se o usuario ja logou
    // antes neste aparelho).
    LaunchedEffect(Unit) {
        // v582 (regra aprovada) -- só entra no Início quem toca em Entrar: se o app foi fechado no
        // meio do cadastro aberto pelo login, volta para o login.
        val prefs = context.getSharedPreferences("bragro_prefs", android.content.Context.MODE_PRIVATE)
        if (prefs.getBoolean("cadastro_pelo_login", false)) {
            runCatching { AuthRepository(context).logout() }
            prefs.edit().putBoolean("cadastro_pelo_login", false).commit()
        }
        val loggedIn = AuthRepository(context).isLoggedIn()
        startDestination = if (loggedIn) Routes.HOME else Routes.LOGIN
    }

    val start = startDestination ?: return

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentDomainId = if (currentRoute == Routes.DOMAIN_LIST) navBackStackEntry?.arguments?.getString("domainId") else null

    // Delegação de acesso por funcionário (pedido do usuário: "delegar
    // funções pra funcionários, o que eles terão acesso ou não") -- lê a
    // sessão do Room de forma reativa (mesmo padrão de HomeScreen.kt) pra
    // saber quais módulos o usuário logado pode ver, e repassa pra
    // BRAgroBottomBar filtrar a barra inferior (ver isAllowed() em
    // BottomNavBar.kt). "*" = OWNER/ADMIN, vê tudo -- ver allowedModuleIds()
    // em lib/permissions.ts no site, que já calcula essa lista no bootstrap.
    val db = remember { AppDatabase.get(context) }
    val session by db.sessionDao().observe().collectAsState(initial = null)
    val allowedModules = remember(session?.allowedModulesCsv) {
        session?.allowedModulesCsv
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            ?: emptySet()
    }

    Scaffold(
        // Cada tela (Início, lista de módulo etc.) já tem seu próprio
        // Scaffold com TopAppBar, que já reserva o espaço da barra de
        // status sozinho -- sem isso aqui o Scaffold "de fora" reservava
        // esse espaço TAMBÉM (contentWindowInsets padrão cobre os 4 lados),
        // dobrando o respiro no topo e "descendo" o cabeçalho (reportado
        // pelo usuário: "eleve o cabeçalho"). A barra inferior continua
        // recuada da barra de navegação sozinha (NavigationBar já cuida
        // disso por conta própria).
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showsBottomBar(currentRoute)) {
                BRAgroBottomBar(
                    currentDomainId = currentDomainId,
                    allowedModules = allowedModules,
                    // isOwner controla onde Configuracoes/Base de Dados aparecem
                    // (icone no cabecalho vs menu "Módulos") -- estendido de "so
                    // OWNER" pra "OWNER ou ADMIN" (pedido do usuario: "implemente
                    // o cabecalho do owner em admin... volte os modulos completos
                    // Dados e Configuracoes pra seus locais de origem"), mesmo
                    // criterio ja usado no site (layout.tsx/api/mobile/home).
                    isOwner = session?.role == "OWNER" || session?.role == "ADMIN",
                    // ADMIN tambem recebe "*" em allowedModules (mesmo criterio
                    // do site, allowedModuleIds() em lib/permissions.ts) --
                    // pedido do usuario ("replique a barra inferior [do dono]
                    // para a conta admin"): sem isso, ADMIN caia no BOTTOM_TABS
                    // achatado (pensado pra setor limitado) com TODOS os ~20+
                    // modulos liberados, virando uma fileira de abas cortadas/
                    // ilegiveis.
                    useGroupedTabs = session?.role == "OWNER" || session?.role == "ADMIN",
                    onNavigateDomain = { domainId ->
                        navController.navigate(Routes.domainList(domainId)) {
                            popUpTo(Routes.HOME)
                            launchSingleTop = true
                        }
                    },
                    onOpenDre = { navController.navigate(Routes.DRE) },
                    onOpenAnalises = { navController.navigate(Routes.ANALISES) },
                    onOpenLivroCaixa = { navController.navigate(Routes.LIVRO_CAIXA) },
                    onOpenDrone = { navController.navigate(Routes.DRONE) },
                    onOpenFieldview = { navController.navigate(Routes.FIELDVIEW) },
                    onOpenControleInsumos = { navController.navigate(Routes.CONTROLE_INSUMOS) },
                    onOpenOperacoes = { navController.navigate(Routes.OPERACOES) },
                    // Abre a LISTA primeiro agora (Task #710) -- o form de
                    // registro (ORCAMENTO_NOVO) continua existindo, só que
                    // acessado pelo FAB "+" dentro da lista.
                    onOpenOrcamento = { navController.navigate(Routes.ORCAMENTO_LISTA) },
                    // Dossiê Bancário e Simulador "E se?" (Task #599/#600,
                    // paridade nativa #615/#616) -- mesmo critério de
                    // SectorTarget.Special dos outros itens acima.
                    onOpenDossie = { navController.navigate(Routes.DOSSIE) },
                    onOpenSimulador = { navController.navigate(Routes.SIMULADOR) },
                    // Prescrição e Reconciliação já tinham rota/tela prontas
                    // (usadas antes só por um FAB/ícone dentro de FieldView/
                    // Estoque) -- entrada própria na barra agora reaproveita
                    // a MESMA rota, sem tela nova. NF-e é rota nova (Task
                    // #628).
                    onOpenPrescricao = { navController.navigate(Routes.PRESCRICAO) },
                    onOpenReconciliacaoEstoque = { navController.navigate(Routes.RECONCILIACAO_ESTOQUE) },
                    onOpenNfe = { navController.navigate(Routes.NFE) },
                    // Pivôs de Irrigação -- mesma rota/tela reaproveitada por
                    // qualquer entrada da barra (sem tela duplicada).
                    onOpenPivos = { navController.navigate(Routes.PIVOS) },
                    onOpenSilos = { navController.navigate(Routes.SILOS) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenBaseDeDados = { navController.navigate(Routes.BASE_DE_DADOS) },
                    onOpenSeguranca = { navController.navigate(Routes.SEGURANCA) },
                )
            }
        },
    ) { outerPadding ->
        // v590 (mockup aprovado) -- cada tela com a cor da sua categoria.
        val rotaBase = currentRoute.orEmpty()
        val categoria = com.bragro.mobile.ui.theme.categoriaDoModulo(if (rotaBase.startsWith("domain/")) navBackStackEntry?.arguments?.getString("domainId").orEmpty() else rotaBase)
        com.bragro.mobile.ui.theme.TemaCategoria(categoria) { NavHost(
            navController = navController,
            startDestination = start,
            modifier = Modifier.padding(outerPadding),
        ) {
        composable(Routes.LOGIN) {
            val escopo = androidx.compose.runtime.rememberCoroutineScope()
            LoginScreen(
                // v279 (mockup v338 item 10) -- Login vai direto ao Início; o
                // cadastro só abre pelos atalhos "Fazendas" e "Pecuária" do login.
                onLoggedIn = { navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } } },
                onCadastro = { destino, negar ->
                    escopo.launch {
                        val s = db.sessionDao().get()
                        val mods = s?.allowedModulesCsv.orEmpty().split(",").map { it.trim() }.toSet()
                        val pode = if (destino == "pecuaria") "*" in mods || "pecuaria" in mods || "pastagem" in mods
                            else s?.role == "OWNER" || s?.role == "ADMIN"
                        if (!pode) {
                            runCatching { AuthRepository(context).logout() }
                            negar()
                        } else {
                            context.getSharedPreferences("bragro_prefs", android.content.Context.MODE_PRIVATE).edit().putBoolean("cadastro_pelo_login", true).commit()
                            navController.navigate(if (destino == "pecuaria") Routes.PECUARIA_CADASTRO else Routes.FAZENDAS) { popUpTo(Routes.LOGIN) { inclusive = true } }
                        }
                    }
                },
            )
        }
        // v582 (regra aprovada) -- Fazendas e Pecuária sempre voltam ao login (sai da sessão).
        val sairParaLogin: (kotlinx.coroutines.CoroutineScope) -> Unit = { escopo ->
            escopo.launch {
                runCatching { AuthRepository(context).logout() }
                context.getSharedPreferences("bragro_prefs", android.content.Context.MODE_PRIVATE).edit().putBoolean("cadastro_pelo_login", false).commit()
                navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
            }
        }
        composable(Routes.FAZENDAS) {
            val escopo = androidx.compose.runtime.rememberCoroutineScope()
            BackHandler { sairParaLogin(escopo) }
            BaseDeDadosScreen(onBack = { sairParaLogin(escopo) }, modoFazendas = true)
        }
        composable(Routes.PECUARIA_CADASTRO) {
            val escopo = androidx.compose.runtime.rememberCoroutineScope()
            BackHandler { sairParaLogin(escopo) }
            com.bragro.mobile.ui.domain.PecuariaCadastroScreen(onSair = { sairParaLogin(escopo) })
        }
        composable(Routes.HOME) {
            HomeScreen(
                // v44 -- "dominio#idDoRegistro" (Alertas/Monitor) abre o
                // módulo e, por cima dele, o registro; Voltar cai na lista.
                onOpenDomain = { alvo ->
                    val domainId = alvo.substringBefore('#').substringBefore('?')
                    val recordId = alvo.substringAfter('#', "")
                    // v584 -- indicadores do Início: "rh?vencimentos" já abre no submódulo; "financeiro?pagar" em Contas a pagar.
                    val parte = alvo.substringBefore('#').substringAfter('?', "")
                    if (domainId == "financeiro") com.bragro.mobile.ui.domain.FinanceiroVistaPendente.valor = if (parte == "pagar") com.bragro.mobile.ui.domain.FinanceiroView.PAGAR else null
                    else if (parte.isNotBlank()) com.bragro.mobile.ui.domain.Submodulos.atual[domainId] = parte
                    navController.navigate(if (domainId == "controleinsumos") Routes.CONTROLE_INSUMOS else Routes.domainList(domainId))
                    if (recordId.isNotBlank()) navController.navigate(Routes.domainFormEdit(domainId, recordId))
                },
                onLoggedOut = { navController.navigate(Routes.LOGIN) { popUpTo(Routes.HOME) { inclusive = true } } },
                // "Importar KML desta fazenda" (linha de filtros do Canvas) --
                // pedido do usuário ("implemente nessa sequência no app
                // nativo"): FieldView tem tela própria (não é um domainId
                // genérico), mesma rota que o botão "FieldView" da barra
                // inferior já usa (onOpenFieldview acima).
                onOpenFieldview = { navController.navigate(Routes.FIELDVIEW) },
                // Ícones Configurações/Base de Dados do cabeçalho (ver
                // showConfiguracoesIcon/showBaseDeDadosIcon em HomeScreen.kt)
                // -- mesmas rotas já usadas pelo menu "Módulos" da barra
                // inferior logo abaixo (onOpenSettings/onOpenBaseDeDados).
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenBaseDeDados = { navController.navigate(Routes.BASE_DE_DADOS) },
                // Ícone "Módulos" do cabeçalho (OWNER/ADMIN) -- mesma rota já
                // usada pelo antigo menu "Módulos" da barra inferior logo
                // abaixo (onOpenSeguranca).
                onOpenSeguranca = { navController.navigate(Routes.SEGURANCA) },
                onOpenPainelDono = { navController.navigate(Routes.PAINEL_DONO) },
            )
        }
        composable(Routes.DRE) {
            DreScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.ANALISES) {
            AnalisesScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.LIVRO_CAIXA) {
            LivroCaixaScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.DRONE) {
            DroneScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.FIELDVIEW) {
            FieldviewScreen(
                onBack = { navController.popBackStack() },
                // Atalho manual (botão + na aba Máquinas) -- pedido do
                // usuário: em vez de duplicar o formulário completo de Frota
                // dentro do FieldView (que só mostra um RESUMO automático
                // dela), leva direto pro registro novo de Frota.
                onNavigateToFrota = { navController.navigate(Routes.domainFormNew("frota")) },
                onOpenPrescricao = { navController.navigate(Routes.PRESCRICAO) },
            )
        }
        composable(Routes.PRESCRICAO) {
            PrescricaoScreen(
                onBack = { navController.popBackStack() },
                onNovo = { navController.navigate(Routes.PRESCRICAO_NOVO) },
            )
        }
        // Nova Prescrição (Task #651) -- pedido do usuário ("crie no native
        // como foi criado na plataforma"): antes só o site criava.
        composable(Routes.PRESCRICAO_NOVO) {
            PrescricaoNovoScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.NFE_IMPORT) {
            NfeImportScreen(onBack = { navController.popBackStack() })
        }
        // Rota NOTA_MULTI_ITEM removida -- pedido do usuário (achado de
        // auditoria: "não foi inserido no native como está na plataforma o
        // módulo registros, está faltando adicionar itens na sequência
        // dos campos, como está em plataforma"): a tela separada
        // (NotaMultiItemScreen.kt) já estava desatualizada em relação ao
        // site havia várias rodadas (campos duplicados, "Valor unitário"
        // por item que o site já tinha removido) e não tinha mais nenhum
        // gatilho na UI desde a v1.2.24. Substituída por
        // FinanceiroItensInlineSection, embutida direto na sequência de
        // campos do Novo Registro (ver DomainFormScreen.kt).
        composable(Routes.CONTROLE_INSUMOS) {
            ControleInsumosScreen(
                onBack = { navController.popBackStack() },
                // "Pedido rápido" -- corrigido pra replicar o que o site
                // realmente faz em "/m/pedidos?item=X" (ver
                // PendingDomainFilter.kt pro porquê): abre a LISTA de
                // Pedidos já filtrada por esse item, não um formulário em
                // branco. com.bragro.mobile.ui.domain.PendingDomainFilter
                // guarda o item "de passagem" -- DomainListScreen consome no
                // onMount quando domainId == "pedidos".
                onPedidoRapido = { item ->
                    com.bragro.mobile.ui.domain.PendingDomainFilter.set("pedidos", "item", item)
                    navController.navigate(Routes.domainList("pedidos")) {
                        popUpTo(Routes.HOME)
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(Routes.OPERACOES) {
            OperacoesScreen(
                onBack = { navController.popBackStack() },
                // Icone de editar por linha (Safra/Financeiro) navega direto
                // pro registro especifico -- pedido do usuario ("preciso que
                // abra a janela para editar e salvar, aplique tambem essas
                // opcoes no native app"). Reaproveita a MESMA rota que
                // "Copiar ultimo lancamento" ja usa (domain/{domainId}/edit/
                // {recordId}), so que chegando aqui a partir do card de
                // Operacao em vez do link generico "Ver em Safra" (removido).
                onEditRecord = { domainId, recordId ->
                    navController.navigate(Routes.domainFormEdit(domainId, recordId))
                },
            )
        }
        composable(Routes.PASSAPORTE) {
            com.bragro.mobile.ui.domain.PassaporteScreen()
        }
        composable(Routes.ROMANEIO_QUICK) {
            RomaneioQuickScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.PRAGA_FOTO) {
            PragaFotoScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.FROTA_QR) {
            FrotaQrScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.COLHEITA_QR) {
            ColheitaQrScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.RECONCILIACAO_ESTOQUE) {
            ReconciliacaoEstoqueScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.PIVOS) {
            PivosScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SILOS) {
            SilosScreen(onBack = { navController.popBackStack() }, onAbrirRomaneio = { id -> navController.navigate(Routes.domainFormEdit("romaneios", id)) })
        }
        composable(Routes.ORCAMENTO_LISTA) {
            OrcamentoListScreen(
                onBack = { navController.popBackStack() },
                onNovo = { navController.navigate(Routes.ORCAMENTO_NOVO) },
            )
        }
        composable(Routes.ORCAMENTO_NOVO) {
            // onBack aqui volta pra ORCAMENTO_LISTA (topo da pilha logo
            // abaixo, ver composable acima) -- fecha o ciclo pedido (Task
            // #710): tanto a seta Voltar quanto o botão "Voltar para a
            // lista" no aviso de sucesso (ver OrcamentoScreen.kt) usam este
            // mesmo callback.
            OrcamentoScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.DOSSIE) {
            DossieScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SIMULADOR) {
            SimuladorScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.NFE) {
            NfeScreen(onBack = { navController.popBackStack() }, onConferir = { navController.navigate(Routes.NFE_IMPORT) })
        }
        composable(Routes.BANK_IMPORT) {
            BankImportScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.BASE_DE_DADOS) {
            BaseDeDadosScreen(
                onBack = { navController.popBackStack() },
                // Migração de Dados (CSV) só pra OWNER/ADMIN (mesmo critério do
                // site e do servidor, que também recusa outros papéis).
                onOpenCsvImport = if (session?.role == "OWNER" || session?.role == "ADMIN") {
                    { navController.navigate(Routes.CSV_IMPORT) }
                } else null,
            )
        }
        composable(Routes.CSV_IMPORT) {
            CsvImportScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.PAINEL_DONO) {
            com.bragro.mobile.ui.admin.PainelDonoScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SEGURANCA) {
            SegurancaScreen(onBack = { navController.popBackStack() })
        }
        composable(
            Routes.DOMAIN_LIST,
            arguments = listOf(navArgument("domainId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val domainId = backStackEntry.arguments?.getString("domainId") ?: return@composable
            // Financeiro ganhou uma tela própria (visões Pagar/Receber/
            // Conciliado/Fluxo/Rateio, ver FinanceiroScreen.kt) -- réplica do
            // tratamento especial que só esse domínio recebe em
            // src/app/(app)/m/[domain]/page.tsx no site. Os outros ~17
            // módulos continuam na tela genérica.
            // "gestaofinanceira" -- entrada PRÓPRIA na lista suspensa do
            // botão Financeiro (ver BottomNavBar.kt), pedido do usuário
            // ("na barra inferior do botão financeiro insira, na lista
            // suspensa, um módulo chamado gestão financeira"). Não é um
            // domínio de verdade (não existe FinanceiroRecord filtrado por
            // "gestaofinanceira" no servidor) -- é a MESMA tela/dados de
            // "financeiro", só abrindo direto na visão "Contas a Pagar" com
            // o dropdown "Gestão Financeira" no lugar do botão "Registros"
            // (ver startInGestao em FinanceiroScreen.kt). "Novo Registro"
            // (onNewRecord/onEditRecord) continua indo pro domínio real
            // "financeiro" -- essas 6 visões são só leitura (isQuickView).
            if (domainId == "financeiro" || domainId == "gestaofinanceira") {
                FinanceiroScreen(
                    onBack = { navController.popBackStack() },
                    onNewRecord = { navController.navigate(Routes.domainFormNew("financeiro")) },
                    onEditRecord = { recordId -> navController.navigate(Routes.domainFormEdit("financeiro", recordId)) },
                    onOpenBankImport = { navController.navigate(Routes.BANK_IMPORT) },
                    onOpenNfeImport = { navController.navigate(Routes.NFE_IMPORT) },
                    startInGestao = domainId == "gestaofinanceira",
                )
            } else {
                DomainListScreen(
                    domainId = domainId,
                    allowedModules = allowedModules, // v442 -- submódulos permitidos
                    onBack = { navController.popBackStack() },
                    onNewRecord = { navController.navigate(Routes.domainFormNew(domainId)) },
                    onEditRecord = { recordId -> navController.navigate(Routes.domainFormEdit(domainId, recordId)) },
                    onOpenRomaneioQuick = if (domainId == "romaneios") {
                        { navController.navigate(Routes.ROMANEIO_QUICK) }
                    } else null,
                    onOpenPassaporte = if (domainId == "romaneios") {
                        { navController.navigate(Routes.PASSAPORTE) }
                    } else null,
                    onOpenPragaFoto = if (domainId == "pragas") {
                        { navController.navigate(Routes.PRAGA_FOTO) }
                    } else null,
                    onOpenFrotaQr = if (domainId == "frota") {
                        { navController.navigate(Routes.FROTA_QR) }
                    } else null,
                    onOpenColheitaQr = if (domainId == "colheita") {
                        { navController.navigate(Routes.COLHEITA_QR) }
                    } else null,
                    onOpenReconciliacaoEstoque = if (domainId == "estoque") {
                        { navController.navigate(Routes.RECONCILIACAO_ESTOQUE) }
                    } else null,
                    // Cobranças e NFS-e unificados numa única entrada do
                    // menu (ver BottomNavBar.kt) -- pedido do usuário
                    // ("unifique e me um só módulo"): esta tela genérica
                    // ganha um alternador pra trocar entre os 2 domínios
                    // sem passar pelo menu de novo.
                    linkedDomains = if (domainId == "cobrancas" || domainId == "nfse") {
                        listOf("cobrancas" to "Cobranças", "nfse" to "NFS-e")
                    } else if (domainId == "pecuaria" || domainId == "pastagem") {
                        // v473 (mockup aprovado) -- abas Pecuária | Pastagem com o traço verde, como na plataforma.
                        listOf("pecuaria" to "Pecuária", "pastagem" to "Pastagem")
                    } else null,
                    onSwitchDomain = if (domainId == "cobrancas" || domainId == "nfse" || domainId == "pecuaria" || domainId == "pastagem") {
                        { target ->
                            navController.navigate(Routes.domainList(target)) {
                                popUpTo(Routes.HOME)
                                launchSingleTop = true
                            }
                        }
                    } else null,
                )
            }
        }
        composable(
            Routes.DOMAIN_FORM_NEW,
            arguments = listOf(navArgument("domainId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val domainId = backStackEntry.arguments?.getString("domainId") ?: return@composable
            // "Novo modelo" de Pedidos/Cotações (vários itens no mesmo
            // registro) -- pedido do usuário ("insira o novo modelo dos
            // modulos cotaçoes e pedidos no app native"), réplica de
            // data-table.tsx no site: pra CRIAR um registro novo nesses 2
            // domínios, a tela de vários itens substitui COMPLETAMENTE o
            // formulário genérico de 1 item só (igual no site, onde
            // PedidoMultiItemForm/CotacaoMultiItemForm tomam o lugar de
            // RecordForm quando "!editing"). Editar um registro já existente
            // (DOMAIN_FORM_EDIT, abaixo) continua na tela genérica -- "vários
            // itens de uma vez" só faz sentido ao criar.
            when (domainId) {
                // v292 (mockup v384c) -- Cotações: formulário igual ao da plataforma
                // (itens com propostas de vários fornecedores).
                "cotacoesfornecedores" -> CotacaoMultiItemScreen(onBack = { navController.popBackStack() })
                // Pedidos e Cotações agora usam o formulário em seções com
                // "Adicionar item" (mesmo padrão do módulo Safra da
                // plataforma, ver MULTI_ITEM_FORM em DomainFormScreen.kt).
                else -> DomainFormScreen(
                    domainId = domainId,
                    recordId = null,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    // Papel do usuário -- pedido pela Camada 2 de campos
                    // dinâmicos (visibleWhenRoles/visibleWhenAll, task
                    // #774), mesma sessão já usada acima (isOwner/
                    // useGroupedTabs).
                    role = session?.role,
                )
            }
        }
        composable(
            Routes.DOMAIN_FORM_EDIT,
            arguments = listOf(
                navArgument("domainId") { type = NavType.StringType },
                navArgument("recordId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val domainId = backStackEntry.arguments?.getString("domainId") ?: return@composable
            val recordId = backStackEntry.arguments?.getString("recordId") ?: return@composable
            DomainFormScreen(
                domainId = domainId,
                recordId = recordId,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                role = session?.role,
            )
        }
        } }
    }
}

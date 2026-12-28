package com.bragro.mobile.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

// Espelho em Kotlin de src/lib/domains/types.ts (site Next.js) -- os campos
// batem 1:1 com o JSON que /api/mobile/config devolve, que por sua vez e
// so a serializacao do MESMO registry.ts que o site usa. Nao reescrevemos a
// LISTA de modulos/campos aqui (isso ficaria desatualizado sozinho) -- so o
// formato pra conseguir ler o que a rota manda.

@Serializable
data class ColumnConfig(
    val key: String,
    val label: String,
    val type: String, // "text" | "number" | "date" | "select" | "checkbox" | "textarea"
    val required: Boolean = false,
    val computed: Boolean = false,
    val money: Boolean = false,
    val lookupCategory: String? = null,
    // Torna a lista de opcoes deste campo dependente do valor atual de outro
    // campo (irmao, mesmo dominio) -- ver comentario equivalente em
    // types.ts (ColumnConfig). `dependsOn` e a `key` do campo irmao;
    // `lookupCategoryByValue` mapeia o valor bruto desse campo irmao pra
    // qual lookupCategory usar neste campo (cai em `lookupCategory` normal
    // se o irmao nao tem valor ainda ou o valor nao esta no mapa).
    val dependsOn: String? = null,
    val lookupCategoryByValue: Map<String, String>? = null,
    // v64 -- espelha sugeridoPor de types.ts: campos-pai cujo valor filtra
    // primeiro as opções deste campo (tabela padrão + histórico da org).
    val sugeridoPor: List<String> = emptyList(),
    val staticOptions: List<String>? = null,
    val hideInTable: Boolean = false,
    val hint: String? = null,
    // Espelha defaultChecked de types.ts -- pedido do usuário ("erro 400 no
    // offline-sync mobile"): campos checkbox com defaultChecked=true (ex.:
    // "incluirDeclaracao" do Financeiro/Livro Caixa) devem nascer marcados
    // num registro NOVO, igual ao formulário web (record-form.tsx). Sem
    // isso o app não tinha como saber e sempre nascia desmarcado (ver
    // DomainFormScreen.kt).
    val defaultChecked: Boolean = false,
    // Espelha visibleWhenField/visibleWhenValues de types.ts -- esconde este
    // campo do formulario a menos que o campo irmao `visibleWhenField`
    // (ex.: "operacao" em Pecuária) tenha um dos valores de
    // `visibleWhenValues` no momento (ver DomainFormViewModel.isVisible()
    // em DomainFormScreen.kt). Sem essas duas props o campo aparece sempre
    // (comportamento de sempre, preservado).
    val visibleWhenField: String? = null,
    val visibleWhenValues: List<String>? = null,
    // Segunda camada de campos dinâmicos -- espelha visibleWhenRoles/
    // visibleWhenAll de types.ts (site). Faltavam aqui (task #774, achado
    // na varredura de paridade): como o Json do app usa
    // ignoreUnknownKeys=true, o app nunca quebrava recebendo esses campos,
    // mas também nunca os aplicava -- resultado: no Kotlin, campos de
    // Pecuária/Pastagem/Contratos/Estoque que o site só mostra pra
    // determinada Espécie/Categoria/papel apareciam SEMPRE, gerando um
    // formulário com dropdowns/gates errados pra Espécie escolhida (raiz
    // mais provável do "trava/comporta estranho ao clicar em campo de
    // Pecuária/Pastagem" reportado). Ver isVisible() em DomainFormScreen.kt
    // pra a aplicação real, espelhando isFieldVisible() de record-form.tsx.
    val visibleWhenRoles: List<String>? = null,
    val visibleWhenAll: List<VisibleWhenAllRule>? = null,
    // v85 -- aviso do Agrofit (registro no MAPA) embaixo do campo de item.
    val agrofit: AgrofitConfig? = null,
    // v86 -- guia de pragas embaixo do campo Alvo.
    val guiaPraga: GuiaPragaConfig? = null,
)

@Serializable
data class GuiaPragaConfig(val culturaField: String)

@Serializable
data class AgrofitConfig(
    val culturaField: String? = null,
    val quando: VisibleWhenAllRule? = null,
)

/** v85 -- resposta de /api/public/agrofit (lib/services/agrofit.ts). */
@Serializable
data class AgrofitProduto(
    val marca: String = "",
    val registro: String = "",
    val classe: String = "",
    val ingrediente: String = "",
    val toxicologica: String = "",
    val ambiental: String = "",
    val organico: Boolean = false,
    val situacao: String = "",
    val culturas: List<String> = emptyList(),
)

@Serializable
data class AgrofitConsulta(
    val ok: Boolean = false,
    val encontrado: Boolean = false,
    val produto: AgrofitProduto? = null,
    val registradoNaCultura: Boolean? = null,
    val cultura: String? = null,
    val alvos: List<String>? = null,
)

@Serializable
data class VisibleWhenAllRule(
    val field: String,
    val values: List<String>,
)

@Serializable
data class DomainConfig(
    val id: String,
    val label: String,
    val columns: List<ColumnConfig>,
    val notice: String? = null,
)

@Serializable
data class ConfigResponse(
    val ok: Boolean,
    val domains: List<DomainConfig> = emptyList(),
    val error: String? = null,
)

@Serializable
data class SessionInfo(
    val userId: String,
    val email: String,
    val orgId: String,
    val orgName: String,
    val orgLogoUrl: String? = null,
    val avatarUrl: String? = null,
    val role: String,
    val allowedModules: List<String>,
    val planTier: String,
)

@Serializable
data class LookupItem(val category: String, val value: String, val label: String, val order: Int = 0)

@Serializable
// "id" default "" -- hoje /api/mobile/bootstrap ainda NÃO devolve o id real
// da Farm (só name/areaHa, ver bootstrap/route.ts), então esse campo chega
// vazio na prática; deixado aqui pronto pra quando o backend passar a
// mandar (ignoreUnknownKeys já cobre o caso de o campo não vir na resposta).
data class FarmItem(val name: String, val areaHa: Double, val id: String = "")

@Serializable
data class BootstrapResponse(
    val ok: Boolean,
    val session: SessionInfo? = null,
    val lookups: List<LookupItem> = emptyList(),
    val farms: List<FarmItem> = emptyList(),
    val error: String? = null,
    // v452 -- versão mínima exigida pelo servidor (versionCode).
    val versaoMinimaApp: Int? = null,
)

@Serializable
data class BootstrapRequest(val accessToken: String, val refreshToken: String)

// Fase 2 (Task #31): KPIs do Início -- ver GET/POST /api/mobile/dashboard no
// site (src/app/api/mobile/dashboard/route.ts), que reaproveita a MESMA
// funcao getDashboardStats() (lib/services/dashboard.ts) usada pela pagina
// /dashboard do site. Mesmo shape de CachedDashboard (session-cache.ts) --
// o "retrato" de KPIs que o app Capacitor/WebView ja usa no modo offline
// dele, pra manter um unico contrato entre os dois esforcos de app mobile.
@Serializable
data class DashboardRequest(val accessToken: String, val refreshToken: String)

@Serializable
data class DashboardData(
    val orgName: String,
    val saldoFinanceiroAberto: Double,
    val itensEstoque: Int,
    val safrasAtivas: Int,
    val colaboradoresAtivos: Int,
    val culturaLider: String? = null,
    val pedidosAtrasados: Int,
    val alertsCount: Int,
)

@Serializable
data class DashboardResponse(
    val ok: Boolean,
    val dashboard: DashboardData? = null,
    val error: String? = null,
)

// Réplica mobile da tela "Início" do site (src/app/(app)/dashboard/page.tsx),
// pedida pelo usuario ("mesmo padrao da plataforma, réplica completa") -- ver
// POST /api/mobile/home no site (src/app/api/mobile/home/route.ts), que
// reaproveita getDashboardStats() (KPIs + Central de Alertas) e
// listNoticesForOrg() (Mural de Avisos) -- as MESMAS funcoes que a pagina web
// usa. "recentActivity" é a única peça sem equivalente 1:1: no site é um
// websocket do Supabase Realtime (ver realtime-monitor.tsx); aqui é um
// retrato das ultimas alteracoes nas mesmas 6 tabelas, atualizado a cada
// refresh -- ver comentario completo no route.ts.
@Serializable
data class HomeRequest(
    val accessToken: String,
    val refreshToken: String,
    // Filtros do Canvas -- pedido do usuário ("implemente nessa sequência
    // no app nativo... substitua os ícones fazenda, safra e cultura por
    // esses filtros da plataforma"), mesmos parâmetros que o dashboard web
    // manda via searchParams (ver dashboard/page.tsx). janela default 60
    // (mesmo default do site). fazendaSelecionada é o NOME (não id) da
    // fazenda escolhida no filtro global (FarmSelection).
    val janela: Int = 60,
    val safra: String? = null,
    val cultura: String? = null,
    val fazendaSelecionada: String? = null,
)

@Serializable
data class CanvasBreakdownItemData(val categoria: String, val valor: Double, /** v588 -- "custo", "venda" ou "entrada" (devolução, resgate). */ val tipo: String? = null) {
    val grupo: String get() = tipo ?: if (categoria.trim().startsWith("venda", ignoreCase = true)) "venda" else "custo"
}

@Serializable
data class CanvasFazendaCardData(
    val id: String,
    val nome: String,
    val areaHa: Double,
    // Área de fato coberta pelos registros de Safra que batem no filtro
    // de safra/cultura selecionado -- espelho exato de areaFiltroHa em
    // lib/services/canvas.ts (site). null = sem filtro de safra/cultura
    // ativo (ou sem registro com hectare preenchido ainda), o círculo cai
    // de volta pra areaHa (área cadastral da fazenda inteira).
    val areaFiltroHa: Double? = null,
    val status: String, // "ok" | "alerta" | "risco" | "semdado"
    val variacaoMedia: Double? = null,
    val culturaAtual: String? = null,
    // Safra/ano-safra atual (ex.: "24/25", "SAFRINHA 26") -- espelho exato
    // de safraAtual em lib/services/canvas.ts (site). Pedido do usuário: "o
    // primeiro bloco do native não tem a mesma configuração da plataforma,
    // insira também nas informações a safra".
    val safraAtual: String? = null,
    val custoHaMedio: Double? = null,
    val breakdown: List<CanvasBreakdownItemData> = emptyList(),
    val tendencia: String? = null, // "melhorando" | "piorando" | "estavel" | null
    // Localização real (6ª exceção de schema, ver MEMORY.md) -- pro círculo
    // único (fazenda selecionada) mostrar foto de satélite de fundo e o
    // clique abrir o Google Earth naquele ponto, em vez do antigo botão
    // "Importar KML" -- pedido do usuário. null = fazenda ainda sem
    // latitude/longitude cadastrada em Base de Dados (círculo cai de volta
    // pro preenchimento de cor simples, ver CanvasCirclesRow em
    // CanvasSection.kt).
    val latitude: Double? = null,
    val longitude: Double? = null,
)

@Serializable
data class CanvasSectionData(
    val estagio: String, // "plantio" | "vegetativo" | "colheita" | "indefinido"
    val fazendas: List<CanvasFazendaCardData> = emptyList(),
)

@Serializable
data class AlertData(
    val id: String,
    val tipo: String,
    val severidade: String, // "alta" | "media"
    val titulo: String,
    val descricao: String,
    val href: String,
)

@Serializable
data class NoticeData(
    val id: String,
    val titulo: String,
    val mensagem: String,
    val fixado: Boolean,
    val expiraEm: String? = null,
    // Pedido do usuario ("no mural de avisos havera o mural geral de
    // divulgacao e o individual para anotacoes do setor, todos no mesmo
    // bloco"): default true (nao false) pra nao quebrar cache offline salvo
    // antes deste campo existir -- linhas antigas cacheadas eram todas
    // avisos "geral" mesmo (unico tipo que existia), entao o default certo
    // aqui e true, mesmo criterio dos outros defaults desta classe.
    val geral: Boolean = true,
    // Pedido do usuario ("o mural de avisos vai servir para cada setor como
    // tambem lembretes"): "aviso" (default, cache antigo sem este campo cai
    // aqui) ou "lembrete" -- ver 3a secao "Lembretes" em HomeScreen.kt.
    val tipo: String = "aviso",
    // Calculado no servidor (nao manda email/criadoPor cru pro app) --
    // pedido do usuario ("o usuario podera criar lembretes... tambem
    // publicar no mural de avisos para os usuarios dentro do setor"): cada
    // um so apaga o que e seu, quem administra apaga qualquer coisa. Default
    // false (nao true) pra cache antigo sem este campo NAO mostrar o botao
    // excluir em item de outra pessoa antes do primeiro refresh.
    val podeExcluir: Boolean = false,
)

@Serializable
data class ActivityEventData(
    val id: String,
    val table: String,
    val tableLabel: String,
    // Operação/Item/Status do evento -- ver ACTIVITY_OPERACAO_FIELD/
    // ACTIVITY_ITEM_FIELD/ACTIVITY_STATUS_FIELD em home/route.ts. Nem toda
    // tabela tem os 3 campos (ex.: Romaneios não tem operacao nem status),
    // por isso todos são opcionais -- pedido do usuário ("monitor coloque
    // nessa sequência: setor, operação, tipo, item, quantidade, status,
    // horas").
    val operacao: String? = null,
    val item: String? = null,
    val status: String? = null,
    // Quantidade representativa do evento (ex.: "12 SC", "450 kg"). Nem
    // toda tabela tem uma quantidade natural (ex.: Financeiro), por isso é
    // opcional.
    val qtde: String? = null,
    val type: String, // "criado" | "atualizado"
    val at: String,
    // v16 -- fazenda/talhão/placa (linha de baixo) e Qualidade (umidade e
    // impureza em Colheita/Romaneios; conferência do cadastro nos demais).
    val local: String? = null,
    val qualidade: QualidadeEventoData? = null,
)

@Serializable
data class QualidadeEventoData(
    val texto: String,
    val tom: String = "neutro", // "ok" | "aviso" | "neutro"
)

@Serializable
data class HomeData(
    val orgName: String,
    // v89 -- coordenada do clima do Início (fazenda selecionada; mesma regra do site).
    val climaLat: Double? = null,
    val climaLon: Double? = null,
    // v139 -- fazenda escolhida sem localização (aviso no clima).
    val climaSemLocalizacao: String? = null,
    val climaLocal: String? = null,
    val saldoFinanceiroAberto: Double,
    val itensEstoque: Int,
    val safrasAtivas: Int,
    val colaboradoresAtivos: Int,
    val culturaLider: String? = null,
    val pedidosAtrasados: Int,
    // Novos contadores do Início (KPI "Fazendas cadastradas") -- espelham
    // numeroFazendas/areaTotalHa retornados por /api/mobile/home e
    // /api/mobile/dashboard (ver getDashboardStats no backend). Default 0
    // evita quebrar a leitura do cache offline salvo antes desses campos
    // existirem.
    val numeroFazendas: Int = 0,
    val areaTotalHa: Double = 0.0,
    val alerts: List<AlertData> = emptyList(),
    val notices: List<NoticeData> = emptyList(),
    val recentActivity: List<ActivityEventData> = emptyList(),
    // Canvas da fazenda + listas dos seletores de Safra/Cultura -- pedido do
    // usuário ("implemente nessa sequência no app nativo... substitua os
    // ícones fazenda, safra e cultura por esses filtros da plataforma").
    // Default null/vazio não quebra a leitura do cache offline salvo antes
    // desses campos existirem (mesmo motivo do default 0 em numeroFazendas
    // acima).
    val canvas: CanvasSectionData? = null,
    val safrasDisponiveis: List<String> = emptyList(),
    val culturasDisponiveis: List<String> = emptyList(),
    // Blocos da Início liberados pra este membro -- pedido do usuário
    // ("crie em acessos uma categoria da aba início... site e app nativo
    // juntos"), ver allowedInicioWidgets no backend (lib/permissions.ts).
    // Default null (não lista vazia!) distingue "backend antigo que ainda
    // não manda esse campo" (cache offline salvo antes dele existir) de
    // "admin restringiu e não sobrou nenhum bloco" -- null = mostra tudo
    // (mesmo critério do backend), lista vazia de verdade = esconde tudo.
    val allowedWidgets: List<String>? = null,
    // Indicador "barra segmentada por categoria" por setor -- pedido do
    // usuário ("replique o que ainda falta da plataforma no native"),
    // mesmo formato do getDashboardBreakdowns() do backend (ver
    // dashboard-breakdown.ts). null quando o backend antigo ainda não manda
    // esse campo (cache offline); cada chave dentro pode ser null quando o
    // setor não teve registro nenhum na janela.
    val breakdowns: HomeBreakdownsData? = null,
    // 2º/3º/4º KPI por setor -- ja existiam no dashboard web (Task
    // #499-#502) mas nunca tinham sido replicados no app nativo (pedido do
    // usuario: "replique o que ainda falta da plataforma no native...
    // compare plataforma com app"). Mesmos campos que getDashboardStats() ja
    // calculava e /api/mobile/home so nao repassava. Default 0 evita quebrar
    // a leitura do cache offline salvo antes desses campos existirem (mesmo
    // criterio de numeroFazendas acima).
    val frotaEmManutencao: Int = 0,
    val frotaCustoMes: Double = 0.0,
    val frotaVeiculosDistintos: Int = 0,
    val frotaOsMes: Int = 0,
    val financeiroVencendoCount: Int = 0,
    val financeiroLancamentosMes: Int = 0,
    val estoqueCriticoCount: Int = 0,
    val estoqueMovimentacoesMes: Int = 0,
    val rhPendenciasCount: Int = 0,
    val rhAdmissoesMes: Int = 0,
    val safraLancamentosMes: Int = 0,
    val safraColheitasMes: Int = 0,
    // KPIs de Pecuária (novo, pedido do usuário "crie kpis para pecuária") --
    // mesmo critério dos demais campos acima: espelha pecuariaAnimaisDistintos/
    // pecuariaLeiteMesLitros/pecuariaMortesMes de getDashboardStats() no
    // backend (lib/services/dashboard.ts). Default 0 não quebra a leitura do
    // cache offline salvo antes desses campos existirem.
    val pecuariaAnimaisDistintos: Int = 0,
    val pecuariaLeiteMesLitros: Double = 0.0,
    val pecuariaMortesMes: Int = 0,
    // Icones "Configurações"/"Base de Dados" do cabeçalho -- réplica do
    // Topbar do site (ConfiguracoesMenu/BaseDeDadosMenu, ver topbar.tsx):
    // pedido do usuário ("no cabeçalho ao clicar em configurações aparecer
    // apenas as opções baixar pelo android e ios e na base de dados aparecer
    // somente o que usar [no setor]... sempre no cabeçalho"). Default false/
    // vazio não quebra o cache offline salvo antes desses campos existirem.
    val showConfiguracoesIcon: Boolean = false,
    // v134 -- "Painel do dono" no menu Módulos (só o dono da plataforma).
    val donoPlataforma: Boolean = false,
    val showBaseDeDadosIcon: Boolean = false,
    val apkUrl: String? = null,
    val apkVersao: String? = null,
    val baseDeDadosCategorias: List<HomeBaseDeDadosSectorGroup> = emptyList(),
    // Módulos liberados pra esta conta (["*"] pra OWNER/ADMIN) -- pedido do
    // usuário (destaques por setor, ver DestaquesCard/HomeScreen.kt e
    // comentário em HomeFinanceiroMaiorContaData abaixo): precisa do MESMO
    // dado que o site usa (ctx.allowedModules) pra escolher os mesmos
    // destaques, sem duplicar essa regra com resultado divergente.
    val allowedModules: List<String> = emptyList(),
    // Destaques por SETOR (Task #497, réplica do site -- ver
    // destaqueCandidates em dashboard/page.tsx) -- bug real reportado pelo
    // usuário com print (DestaquesCard mostrava sempre "Cultura líder"/
    // "Pedidos em atraso" fixos, mesmo pra quem só tem Frota/RH/Financeiro
    // liberado). Cada campo é null quando não há dado pro setor.
    val frotaProximaRevisao: HomeFrotaProximaRevisaoData? = null,
    val financeiroMaiorConta: HomeFinanceiroMaiorContaData? = null,
    val rhAniversarianteDoMes: String? = null,
    // v453 (mockup v454 aprovado) -- destaque do custo por talhão (Safra).
    val custoTalhao: CustoTalhaoDestaque? = null,
    // v453 (mockup v454 aprovado) -- dados de exemplo ativos.
    val exemploAtivo: Boolean = false,
    val podeApagarExemplo: Boolean = false,
)

@Serializable
data class HomeFrotaProximaRevisaoData(val frota: String, val dias: Int? = null)

@Serializable
data class HomeFinanceiroMaiorContaData(val categoria: String, val bruto: Double)

// Grupo de categorias de Base de Dados por setor -- alimenta o dropdown do
// ícone "Base de Dados" no cabeçalho (mesmo shape de BaseDeDadosSectorGroup
// no site, ver base-de-dados-menu.tsx), já filtrado pelo backend pros
// setores que esta conta enxerga (Task #514).
@Serializable
data class HomeBaseDeDadosSectorGroup(
    val sector: String,
    val label: String,
    val categories: List<String> = emptyList(),
    // v1.6.28 (mockup v132b) -- nome legível, campo onde aparece e variações.
    val rotulos: Map<String, String> = emptyMap(),
    val campos: Map<String, String> = emptyMap(),
    val filhos: Map<String, List<String>> = emptyMap(),
)

@Serializable
data class HomeBreakdownItemData(val categoria: String, val valor: Double)

@Serializable
data class HomeBreakdownData(
    val valorLabel: String,
    val valor: Double? = null,
    val items: List<HomeBreakdownItemData> = emptyList(),
)

@Serializable
data class HomeBreakdownsData(
    val financeiro: HomeBreakdownData? = null,
    val estoque: HomeBreakdownData? = null,
    val rh: HomeBreakdownData? = null,
    val safra: HomeBreakdownData? = null,
    val frota: HomeBreakdownData? = null,
)

@Serializable
data class HomeResponse(
    val ok: Boolean,
    val home: HomeData? = null,
    val error: String? = null,
)

// Réplica mobile do bloco "Gráficos" (ver ModuleChartsPanel/
// module-extra-charts.ts) -- POST /api/mobile/module-charts no site. "extras"
// fica como JSON bruto (kind "bar" | "table", formatos diferentes por
// domínio) e é interpretado em ChartModels.kt, mesmo motivo de
// AnalisesResponse.analises (JsonObject) acima: um domínio novo com um
// formato de gráfico novo não quebra a serialização aqui.
@Serializable
data class ModuleChartsRequest(val accessToken: String, val refreshToken: String, val domainId: String, val safra: String? = null, val sub: String? = null) // v491 -- gráficos da categoria

@Serializable
data class GenericChartPoint(val name: String, val value: Double)

@Serializable
data class GenericChartData(
    val title: String,
    val isMoney: Boolean,
    val data: List<GenericChartPoint> = emptyList(),
    val safrasDisponiveis: List<String> = emptyList(),
)

@Serializable
data class ModuleChartsResponse(
    val ok: Boolean,
    val generic: GenericChartData? = null,
    val extras: List<JsonObject> = emptyList(),
    val error: String? = null,
)

// Réplica mobile dos botões "Recalcular Vencimentos" (Financeiro),
// "Recalcular Área" (Safra/Frota) e do gráfico "Eficiência de Frota" -- POST
// /api/mobile/module-actions no site. "result" varia por action (recalcular
// devolve um resumo de quantos registros mudaram; fleet-efficiency devolve
// {mediaGeral, maquinas[]}) -- fica como JsonObject bruto, interpretado só
// onde faz sentido (ver FleetEfficiencyCard.kt).
@Serializable
data class ModuleActionRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    // Campos extras só usados pelas actions "estoque-transferir"/
    // "estoque-devolver"/"estoque-saida"/"estoque-ajuste" (Controle de
    // Estoque por Fazenda) -- pedido do usuário ("como faço pra fazer esse
    // controle interligando com a tabela estoque"... "precisamos tambem
    // colocar saída/devolução e... ajuste manual"). Ficam null/omitidos nas
    // demais actions.
    val item: String? = null,
    val unidade: String? = null,
    val quantidade: Double? = null,
    val fazendaOrigemId: String? = null,
    val fazendaDestinoId: String? = null,
    val transferenciaEntradaId: String? = null,
    // "estoque-saida"/"estoque-ajuste" reaproveitam fazendaOrigemId como a
    // fazenda única desses dois (rótulo "Origem" no app). "tipo" só existe
    // no ajuste ("ENTRADA" | "SAIDA"); "motivo" é obrigatório no ajuste e
    // opcional na saída. Nulos por padrão -- não quebram nenhuma action
    // antiga que não os envia (compatibilidade com o backend já em
    // produção, que ignora campos extras que não usa).
    val motivo: String? = null,
    val tipo: String? = null,
    // Só usado por "emitir-nfse" (varredura de auditoria, pedido do usuário
    // "implemente tudo") -- id do registro Nfse a emitir. Réplica mobile do
    // botão "Emitir NFS-e" da tabela genérica do site (data-table.tsx,
    // domain.id === "nfse").
    val id: String? = null,
    // v1.6.25 -- quick-create-lookup: Categoria/Subcategoria do lançamento (item novo na lista certa).
    val categoria: String? = null,
    val subcategoria: String? = null,
    // Só usado por "preview-next-os" -- qual domínio (safra/frota/
    // controleinterno) pedir o próximo número de O.S. (previewNextOsAction,
    // mesma Server Action do site).
    val domainId: String? = null,
    // Também só usado por "preview-next-os" -- valor do campo Local/Fazenda
    // já escolhido no formulário, pra calcular o próximo número NA
    // SEQUÊNCIA DAQUELA FAZENDA (pedido do usuário: "uma sequência por
    // fazenda"), mesmo parâmetro que o site manda (record-form.tsx).
    val local: String? = null,
    // Só usados por "quick-create-lookup" -- categoria do lookup e o texto
    // digitado no dropdown, paridade nativa do "+Criar" do site
    // (searchable-select.tsx -> onCreateOption). Mesmo motor de dedup fuzzy/
    // CAIXA ALTA/acentos obrigatórios do servidor (quickCreateLookupItemAction),
    // nenhuma lógica nova aqui.
    val category: String? = null,
    val rawValue: String? = null,
)

@Serializable
data class ModuleActionResponse(
    val ok: Boolean,
    val result: JsonObject? = null,
    val error: String? = null,
)

// Réplica mobile do sino de notificações (topbar), do botão "Backup" e do
// mural de avisos com adição/remoção -- POST /api/mobile/notifications,
// /api/mobile/backup e /api/mobile/notices no site. "result"/"backup" ficam
// como JsonElement bruto (às vezes é um objeto, às vezes uma lista, conforme
// a action) igual ao ModuleActionResponse acima, interpretado só na tela.
@Serializable
data class NotificationItemData(
    val id: String,
    val tipo: String,
    val titulo: String,
    val mensagem: String,
    val link: String? = null,
    val lida: Boolean,
    val criadaEm: String,
)

@Serializable
data class NotificationsRequest(val accessToken: String, val refreshToken: String, val action: String)

@Serializable
data class NotificationsResponse(val ok: Boolean, val result: JsonElement? = null, val error: String? = null)

@Serializable
data class BackupRequest(val accessToken: String, val refreshToken: String)

@Serializable
data class BackupResponse(val ok: Boolean, val backup: JsonElement? = null, val error: String? = null)

// "Ponte" pro botão Módulos (Configurações/Base de Dados/Acessos) abrir o
// navegador do aparelho já autenticado -- ver BridgeRepository.kt e
// /api/mobile/bridge-code + /api/mobile/bridge no backend.
@Serializable
data class BridgeCodeRequest(val accessToken: String, val refreshToken: String)

@Serializable
data class BridgeCodeResponse(val ok: Boolean, val code: String? = null, val error: String? = null)

// Persistir a URL da logo apos o upload direto pro Storage (ver
// LogoUploadRepository.kt) -- pedido do usuario ("quando clicar em
// adicionar a logo, coloque quando clicar a adicionar a logo por la
// memo"), equivalente mobile de updateLogoAction no site.
@Serializable
data class UpdateLogoRequest(val accessToken: String, val refreshToken: String, val logoUrl: String)

@Serializable
data class UpdateLogoResponse(val ok: Boolean, val error: String? = null)

// Mesma ideia da logo, só que pra foto de perfil do usuário -- pedido do
// usuário ("coloque também no ícone usuário a opção de inserir foto").
@Serializable
data class UpdateAvatarRequest(val accessToken: String, val refreshToken: String, val avatarUrl: String)

@Serializable
data class UpdateAvatarResponse(val ok: Boolean, val error: String? = null)

@Serializable
data class NoticesRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val id: String? = null,
    val titulo: String? = null,
    val mensagem: String? = null,
    val expiraEm: String? = null,
    val fixado: Boolean? = null,
    // "" ou null = Geral; id de modulo (ver ModuleDef.id no site) restringe
    // o aviso a quem tem acesso aquele setor.
    val moduloId: String? = null,
    // "aviso" (default no servidor se null/vazio) ou "lembrete".
    val tipo: String? = null,
)

@Serializable
data class NoticesResponse(val ok: Boolean, val result: JsonElement? = null, val error: String? = null)

// As 3 telas administrativas nativas (Configurações/Base de Dados/Acessos,
// Task #148) -- pedido explícito e repetido do usuário ("não use nada para
// redirecionar, quero ele fixo nesse app"), substituindo o auth-bridge/
// Custom Tabs. Mesmo padrão de "action" genérico de NoticesRequest/
// NotificationsRequest: um request/response por tela, o `result` chega como
// JsonElement cru e cada ViewModel re-parseia como JsonObject/JsonArray
// (mesmo critério de AnalisesScreen.kt), evitando modelar ~15 DTOs
// tipados só pra telas de administração usadas raramente.
@Serializable
data class SettingsRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val name: String? = null,
    val toleranciaPct: Double? = null,
    val notifTelegramBotToken: String? = null,
    val notifTelegramChatId: String? = null,
    val notifWhatsappPhoneId: String? = null,
    val notifWhatsappToken: String? = null,
    val notifWhatsappTo: String? = null,
    val notifChannelPush: Boolean? = null,
    val notifChannelTelegram: Boolean? = null,
    val notifChannelWhatsapp: Boolean? = null,
    val notifFrotaManutencao: Boolean? = null,
    val notifRomaneioDiario: Boolean? = null,
    val notifEstoqueMinimo: Boolean? = null,
    val channel: String? = null,
    val plano: String? = null,
    // v98 -- avisos do clima da fazenda.
    val notifClima: Boolean? = null,
)

@Serializable
data class SettingsResponse(val ok: Boolean, val result: JsonElement? = null, val error: String? = null)

@Serializable
data class BaseDeDadosRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val category: String? = null,
    val value: String? = null,
    val id: String? = null,
    val ativo: Boolean? = null,
    val name: String? = null,
    val areaHa: Double? = null,
    // Cultura (safra principal/verão) que ocupa a Área Total -- 8ª exceção
    // de schema (ver MEMORY.md), opcional. Mesmo padrão: omitido = não mexe.
    val cultura: String? = null,
    // Área "safrinha" -- exceção de schema autorizada (ver MEMORY.md),
    // opcional. null = campo omitido do JSON (encodeDefaults=false), então
    // o backend não mexe no valor já salvo (ver route.ts "areaSafrinhaData").
    val areaSafrinhaHa: Double? = null,
    // Área safrinha POR CULTURA (5ª exceção de schema, ver MEMORY.md,
    // atualizada no mega-lote de "Milho/Sorgo fixos" pra 2 slots LIVRES:
    // cultura escolhida via dropdown + área cada) -- mesmo padrão de
    // areaSafrinhaHa acima (omitido = não mexe).
    val areaSafrinhaCultura1: String? = null,
    val areaSafrinhaCultura1Ha: Double? = null,
    val areaSafrinhaCultura2: String? = null,
    val areaSafrinhaCultura2Ha: Double? = null,
    // Localização real (6ª exceção de schema, ver MEMORY.md) -- mesmo
    // padrão partial-update: omitido = não mexe. Usada por
    // resolveFarmCoords() (lib/services/weather.ts, site) pra trocar o
    // fallback fixo de clima (Tupaciguara/MG) pela localização real.
    val latitude: Double? = null,
    val longitude: Double? = null,
    // Situação da terra / regime de posse (9ª exceção de schema, ver
    // MEMORY.md) -- mesmo padrão partial-update: omitido = não mexe.
    val situacaoTerra: String? = null,
    // Foto anexada ao valor de lista suspensa (13ª exceção de schema, ver
    // MEMORY.md) -- só exposta na UI pra categorias "visuais" (itens_estoque,
    // frotas, marcas, racas_pecuaria, oficinas, locais), mesmo padrão
    // partial-update: omitido (explicitNulls=false em NetworkModule.json) =
    // não mexe no fotoUrl já salvo; presente + string = define.
    val fotoUrl: String? = null,
    // v271 (mockup v323b) -- localização da Cultura 1 e da Cultura 2.
    val latitudeCultura1: Double? = null,
    val longitudeCultura1: Double? = null,
    val latitudeCultura2: Double? = null,
    val longitudeCultura2: Double? = null,
)

@Serializable
data class BaseDeDadosResponse(val ok: Boolean, val result: JsonElement? = null, val error: String? = null)

@Serializable
data class SecurityRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val email: String? = null,
    val role: String? = null,
    val modulosPermitidos: List<String>? = null,
    val membershipId: String? = null,
    val ativo: Boolean? = null,
    // "update_my_inicio_widgets" -- self-service, lista de ids "inicio.*" que
    // o próprio usuário logado quer ver na Início (ver comentário no case
    // correspondente em api/mobile/security/route.ts).
    val inicioWidgets: List<String>? = null,
    // v134 -- "Criar com senha provisória" (modo = "senha") e "set_password".
    val modo: String? = null,
    val senha: String? = null,
    // v452 (mockup aprovado, A/D) -- teste dos clientes no Painel do dono.
    val orgId: String? = null,
    val dias: Int? = null,
    val cliente: String? = null,
    val validadeDias: Int? = null,
)

@Serializable
data class SecurityResponse(val ok: Boolean, val result: JsonElement? = null, val error: String? = null)

// Fase 2 (Task #32/#33): DRE consolidado + arvore de custos -- ver POST
// /api/mobile/dre no site (src/app/api/mobile/dre/route.ts), que so
// serializa o retorno de getDreConsolidado() + getDreArvoresPorFazendas()
// (lib/services/dre.ts) -- MESMO calculo de rateio/custo por ha/sc/arvore
// que a pagina /dre do site usa, nada refeito em Kotlin. Nao inclui a
// composicao por categoria (grafico de pizza da pagina web).
@Serializable
data class DreRequest(
    val accessToken: String,
    val refreshToken: String,
    val safra: String? = null,
    val cultura: String? = null,
)

@Serializable
data class DreFazendaData(
    val farmId: String,
    val farmName: String,
    val areaHa: Double,
    val custoTotal: Double,
    val custoPorHa: Double,
    val receitaTotal: Double,
    val margem: Double,
    val margemPorHa: Double,
    val totalSacas: Double? = null,
    val custoPorSc: Double? = null,
    // Custo por tonelada -- gap de paridade com o site (Task #639/#620):
    // dre.ts já calculava totalTon/custoPorTon há um tempo (útil pra
    // Cana-de-Açúcar, que fecha em toneladas em vez de sacas de 60kg), mas
    // o modelo Kotlin nunca ganhou os campos correspondentes.
    val totalTon: Double? = null,
    val custoPorTon: Double? = null,
)

@Serializable
data class DreNaoAlocado(val custoTotal: Double, val receitaTotal: Double)

@Serializable
data class DreTotais(
    val areaHa: Double,
    val custoTotal: Double,
    val custoPorHa: Double,
    val receitaTotal: Double,
    val margem: Double,
    val totalSacas: Double,
    val custoPorSc: Double? = null,
    val totalTon: Double = 0.0,
    val custoPorTon: Double? = null,
)

// Espelho de DreRamoItem (lib/services/dre.ts) -- recursivo (cada no pode
// ter "filhos", ex.: Safra -> talhao -> item de insumo). "status" so vem
// preenchido nos nos de talhao (dentro do ramo "Safra"): "ACIMA" (estourou
// orcamento) ou "DENTRO".
@Serializable
data class DreRamoItemData(
    val label: String,
    val valor: Double,
    val filhos: List<DreRamoItemData>? = null,
    val status: String? = null,
)

/** Espelho do retorno de getDreComposicaoPorCategoria (dre.ts) -- custo
 * total (todas as fazendas juntas) por categoria de lancamento, ja
 * ordenado do maior pro menor valor. */
@Serializable
data class DreCategoriaData(val categoria: String, val valor: Double)

// Espelho de IndicadoresPecuaria (services/pecuaria.ts) -- Painel de
// Indicadores Zootecnicos (Custo por Arroba, GMD, Taxa de Prenhez,
// Produtividade @/ha/ano) pedido do usuario ("Painel de Indicadores e DRE
// Agro"). null quando a org nao tem lancamento de Pecuaria/Pastagem/Custo
// no periodo (ver getDreConsolidado, dre.ts).
@Serializable
data class DreIndicadoresPecuariaData(
    val periodoDias: Int,
    val taxaPrenhezPct: Double? = null,
    val totalExamesDg: Int = 0,
    val gmdMedioKgDia: Double? = null,
    val totalArrobasGanhas: Double? = null,
    val areaPastagemHa: Double? = null,
    val produtividadeArrobaHaAno: Double? = null,
    val custoTotalPecuariaR: Double = 0.0,
    val custoPorArroba: Double? = null,
    // Confinamento intensivo e Leite (10a excecao de schema -- "implemente
    // tudo"). Espelha os mesmos campos novos de IndicadoresPecuaria
    // (services/pecuaria.ts).
    val conversaoAlimentarMedia: Double? = null,
    val custoDiarioConfinamentoMedioR: Double? = null,
    val producaoLeiteTotalLitros: Double? = null,
    val producaoMediaLitrosOrdenha: Double? = null,
    val teorGorduraMedioPct: Double? = null,
    val teorProteinaMedioPct: Double? = null,
    val ccsMedia: Double? = null,
)

@Serializable
data class DreData(
    val safrasDisponiveis: List<String> = emptyList(),
    val culturasDisponiveis: List<String> = emptyList(),
    val porFazenda: List<DreFazendaData> = emptyList(),
    val naoAlocado: DreNaoAlocado,
    val totais: DreTotais,
    /** Chave = farmId (ver DreFazendaData.farmId) -- arvore de custos
     * (Financeiro por categoria, Frota por maquina, Safra por talhao/item)
     * de cada fazenda, exibida ao expandir o card dela na tela. */
    val arvores: Map<String, List<DreRamoItemData>> = emptyMap(),
    val composicaoPorCategoria: List<DreCategoriaData> = emptyList(),
    val indicadoresPecuaria: DreIndicadoresPecuariaData? = null,
)

@Serializable
data class DreResponse(
    val ok: Boolean,
    val dre: DreData? = null,
    val error: String? = null,
)

// Ajustar Físico x Fiscal de Estoque (Task #603/#607) -- espelho de
// ReconciliacaoEstoqueItem/ReconciliacaoEstoqueResult
// (lib/services/reconciliacao-estoque.ts). Rota de LEITURA pura (sem
// input do usuário) -- ver /api/mobile/reconciliacao-estoque/route.ts, que
// só chama getReconciliacaoEstoque(orgId) e devolve os campos no nível raiz
// do JSON (não aninhado numa chave "dados").
@Serializable
data class ReconciliacaoEstoqueRequest(
    val accessToken: String,
    val refreshToken: String,
)

@Serializable
data class ReconciliacaoOrigemData(val origem: String, val liquido: Double)

@Serializable
data class ReconciliacaoEstoqueItemData(
    val item: String,
    val categoria: String? = null,
    val unidade: String? = null,
    val saldoFiscal: Double,
    val saldoFisico: Double,
    val diferenca: Double,
    val origensNaoFiscais: List<ReconciliacaoOrigemData> = emptyList(),
)

@Serializable
data class ReconciliacaoEstoqueResponse(
    val ok: Boolean,
    val geradoEm: String? = null,
    val itens: List<ReconciliacaoEstoqueItemData> = emptyList(),
    val totalItensComDivergencia: Int = 0,
    val error: String? = null,
)

// QR Code de Rastreabilidade de Colheita (Task #773) -- espelho de
// listLotesParaQr/RastreabilidadeQrButton (lib/services/colheita.ts,
// rastreabilidade-qr.ts). Rota de LEITURA pura (sem input do usuário) -- ver
// /api/mobile/colheita-lotes-qr/route.ts. O payload do QR em si é montado
// aqui no app (ColheitaQr.kt, mesmo formato "BRAGRO:LOTE:..." do site), só
// os dados de cada lote vêm do servidor.
@Serializable
data class ColheitaLotesQrRequest(
    val accessToken: String,
    val refreshToken: String,
)

@Serializable
data class LoteQrData(
    val id: String,
    val cultura: String,
    val safra: String,
    val local: String,
    val dataFim: String? = null,
    val colhida: Double? = null,
    val label: String,
)

@Serializable
data class ColheitaLotesQrResponse(
    val ok: Boolean,
    val lotes: List<LoteQrData> = emptyList(),
    val error: String? = null,
)

// Nomes de frota REALMENTE usados em algum registro (FrotaRegistro),
// diferente do catálogo genérico inteiro de Base de Dados > Frotas --
// usado pela tela "QR Codes das máquinas" (FrotaQrScreen.kt) pra não gerar
// QR de equipamento que a fazenda não tem (ver frota-qr-codes-button.tsx no
// site pro mesmo fix, e /api/mobile/frota-registradas no servidor).
// 1.4.9 -- faltava @Serializable: o app não conseguia montar o pedido
// ("Unable to create @Body converter", registro de erros próprio).
@Serializable
data class FrotasRegistradasRequest(
    val accessToken: String,
    val refreshToken: String,
)

@Serializable
data class FrotasRegistradasResponse(
    val ok: Boolean,
    val frotas: List<String> = emptyList(),
    val error: String? = null,
)

// Livro Caixa do Produtor Rural (Task #58) -- ver POST /api/mobile/livro-caixa
// no site (src/app/api/mobile/livro-caixa/route.ts), que so serializa o
// retorno de getLivroCaixaData() (lib/services/livro-caixa.ts) -- MESMO
// motor de classificacao (regime de caixa, entrada/saida, resumo por conta
// e por mes) que a pagina /livro-caixa do site usa, nada refeito em Kotlin.
@Serializable
data class LivroCaixaRequest(
    val accessToken: String,
    val refreshToken: String,
    val ano: Int? = null,
    val saldoInicial: Double? = null,
    val banco: String? = null,
    // imovel -- pedido do usuario ("implemente tudo que falta ainda para o
    // app native da plataforma"): filtro por imovel rural (COD_IMOVEL do
    // LCDPR), ja existia no site (livro-caixa-client.tsx) e no motor
    // (getLivroCaixaData) mas faltava na rota/modelo mobile.
    val imovel: String? = null,
)

@Serializable
data class LivroCaixaLancamentoData(
    val id: String,
    val data: String,
    val historico: String,
    val operacao: String,
    val tipoDocumento: String? = null,
    val banco: String? = null,
    // imovel -- COD_IMOVEL do LCDPR (nome da fazenda vinculada, com
    // fallback pro campo texto "local"). Faltava no modelo mobile (gap
    // real, ver relatorio de auditoria).
    val imovel: String = "",
    val entrada: Double,
    val saida: Double,
    val saldo: Double,
)

@Serializable
data class LivroCaixaMesData(
    val mes: String,
    val label: String,
    val entradas: Double,
    val saidas: Double,
    val saldoFinal: Double,
)

@Serializable
data class LivroCaixaContaResumoData(
    val banco: String,
    val quantidade: Int,
    val entradas: Double,
    val saidas: Double,
    val saldo: Double,
)

// Resumo por imovel -- mesmo criterio do resumo por conta, agrupado pelo
// imovel rural. Espelha LivroCaixaImovelResumo em livro-caixa.ts (site).
@Serializable
data class LivroCaixaImovelResumoData(
    val imovel: String,
    val quantidade: Int,
    val entradas: Double,
    val saidas: Double,
    val saldo: Double,
)

@Serializable
data class LivroCaixaData(
    val ano: Int,
    val saldoInicial: Double,
    val bancoFiltro: String? = null,
    val imovelFiltro: String? = null,
    val lancamentos: List<LivroCaixaLancamentoData> = emptyList(),
    val porMes: List<LivroCaixaMesData> = emptyList(),
    val contas: List<LivroCaixaContaResumoData> = emptyList(),
    val imoveis: List<LivroCaixaImovelResumoData> = emptyList(),
    val totalEntradas: Double,
    val totalSaidas: Double,
    val saldoFinal: Double,
)

@Serializable
data class LivroCaixaResponse(
    val ok: Boolean,
    val resultado: LivroCaixaData? = null,
    val error: String? = null,
)

// Config Produtor Rural / IRPF (Organization.cnpj/cpfProdutorRural/
// inscricaoEstadualProdutor/certificadoDigitalRef/contaIrpfPadrao) -- pedido
// do usuario ("implemente tudo que falta ainda para o app native da
// plataforma"): esse card ja existia no site (produtor-rural-card.tsx) e no
// schema (excecao ja autorizada, ver memoria "Livro Caixa schema
// exception"), mas nao tinha rota nem modelo mobile ainda -- gap real.
@Serializable
data class ProdutorRuralConfigData(
    val cnpj: String = "",
    val cpfProdutorRural: String = "",
    val inscricaoEstadualProdutor: String = "",
    // Certificado digital estruturado (tipo/emissor/validade) -- espelha a
    // mudanca feita no site (produtor-rural-card.tsx): antes um unico texto
    // livre (certificadoDigitalRef), agora com validade de verdade pra
    // calcular status de vencimento. certificadoDigitalValidade em
    // "yyyy-MM-dd" (mesmo formato usado nos outros campos de data da rota
    // /api/mobile/*).
    val certificadoDigitalTipo: String = "",
    val certificadoDigitalEmissor: String = "",
    val certificadoDigitalValidade: String = "",
    val contaIrpfPadrao: String = "",
)

@Serializable
data class ProdutorRuralRequest(
    val accessToken: String,
    val refreshToken: String,
    val save: ProdutorRuralConfigData? = null,
)

@Serializable
data class ProdutorRuralResponse(
    val ok: Boolean,
    val config: ProdutorRuralConfigData? = null,
    val error: String? = null,
)

// Nota digitada manualmente com mais de um item no mesmo registro -- gap
// encontrado na auditoria módulo-a-módulo (Financeiro, botão "Lançar nota
// com itens", ver nota-multi-item-button.tsx no site). Chama DIRETO
// criarNotaComItensAction() via /api/mobile/nota-multi-item (mesmo motor de
// baixa em Estoque + geração de Financeiro que o XML já usa).
//
// "valorUnitario" por item SAIU -- pedido do usuário no site (sétima
// rodada, ver comentário em nota-multi-item-button.tsx): a nota inteira
// usa só 1 total ("bruto" em NotaMultiItemRequest abaixo), distribuído por
// item proporcional à quantidade só no servidor. /api/mobile/nota-multi-item
// ainda aceita o payload ANTIGO (item.valorUnitario) de APKs já instalados
// -- não quebra quem não atualizou -- mas esta tela (embutida no Novo
// Registro, ver FinanceiroItensInlineSection em DomainFormScreen.kt) já
// manda o payload NOVO.
@Serializable
data class NotaMultiItemItemData(
    val descricao: String = "",
    val quantidade: Double = 0.0,
    val unidade: String? = null,
    // v410 (mockup v405) -- fazenda e valor de cada item.
    val fazenda: String? = null,
    val valor: Double? = null,
)

/** v410 -- uma parcela do bloco unificado (vencimento ISO, fazenda, juros/desconto). */
@Serializable
data class PlanoParcelaData(
    val vcto: String? = null,
    val local: String? = null,
    val ajuste: Double? = null,
    val valor: Double? = null, // v420 -- valor da parcela como no contrato do banco
)

@Serializable
data class NotaMultiItemRequest(
    val accessToken: String,
    val refreshToken: String,
    val numero: String,
    val serie: String? = null,
    val emitenteNome: String,
    val dataEmissao: String? = null,
    val fazendaDestino: String,
    // Campos "unificados" com o formulário genérico (mesmo critério do
    // site, ver "Quinta rodada" em nota-multi-item-button.tsx) -- lidos AO
    // VIVO do DomainFormScreen.kt em vez de duplicar campo próprio nesta
    // tela.
    val periodo: String? = null,
    val safra: String? = null,
    val cultura: String? = null,
    val setor: String? = null,
    val banco: String? = null,
    val formaPgto: String? = null,
    // Total da nota inteira (substituiu valorUnitario por item, ver
    // comentário acima de NotaMultiItemItemData).
    val bruto: Double,
    val itens: List<NotaMultiItemItemData>,
    val plano: List<PlanoParcelaData>? = null,
    val ajuste: Double? = null, // v411 -- juros (+) / desconto (−) da operação
    // Chave de idempotencia (UUID gerado no app, igual em todo reenvio da
    // fila offline) -- o servidor devolve o resultado ja guardado em vez de
    // lancar de novo. Ver MultiItemOutbox.kt / lib/idempotency.ts.
    val clientRequestId: String? = null,
)

@Serializable
data class NotaMultiItemResponse(
    val ok: Boolean,
    val invoiceId: String? = null,
    val itensCount: Int? = null,
    val valorTotal: Double? = null,
    val error: String? = null,
    // true = sem conexão: ficou na fila do aparelho (MultiItemOutbox) e será
    // lançado sozinho quando a internet voltar. Nunca vem do servidor.
    val savedOffline: Boolean = false,
)

// Pedidos/Cotações: "novo modelo" de vários itens no mesmo registro --
// pedido do usuário ("insira o novo modelo dos modulos cotaçoes e pedidos no
// app native"), réplica de pedido-multi-item-button.tsx/
// cotacao-multi-item-button.tsx no site (tasks #234/#235). Mesmo critério do
// NotaMultiItem* acima: chama DIRETO createPedidoMultiItemAction()/
// createCotacaoMultiItemAction() via /api/mobile/pedido-multi-item e
// /api/mobile/cotacao-multi-item -- nenhuma lógica de negócio duplicada em
// Kotlin (Saldo/%/Status cumulativos, baixa em Estoque, Índice de Vantagem
// continuam calculados só no servidor).
@Serializable
data class PedidoMultiItemItemData(
    val categoria: String? = null,
    val item: String = "",
    val unidade: String? = null,
    val qtdPedida: Double = 0.0,
    val qtdEntregue: Double? = null,
)

@Serializable
data class PedidoMultiItemRequest(
    val accessToken: String,
    val refreshToken: String,
    val noPedido: String,
    val setor: String? = null,
    val fornecedor: String? = null,
    val safra: String? = null,
    val cultura: String? = null,
    val dataEntrega: String? = null,
    val nf: String? = null,
    val itens: List<PedidoMultiItemItemData>,
    val clientRequestId: String? = null,
)

@Serializable
data class PedidoMultiItemResponse(
    val ok: Boolean,
    val count: Int? = null,
    val error: String? = null,
    val savedOffline: Boolean = false,
)

// Módulo de Orçamento (OCR + conciliação com nota mãe) -- ver
// handoff-ocr-orcamento.md. Todas as ações passam por UMA rota só
// (/api/mobile/orcamento) com "action" no corpo, mesmo padrão de
// GetModuleIntegrationRequest/etc. em Api.kt -- chama DIRETO
// createOrcamentoAction()/extrairRequisicaoOcrAction()/etc. no servidor,
// nenhuma lógica de negócio duplicada em Kotlin.
@Serializable
data class OrcamentoItemData(
    val item: String = "",
    val unidade: String? = null,
    val quantidade: Double = 0.0,
    val valorUnitario: Double = 0.0,
    val fazendaId: String? = null,
    val fazendaNome: String? = null,
    val equipamentoTalhao: String? = null,
    val statusEntrega: String? = null,
)

@Serializable
data class OrcamentoData(
    val id: String,
    val data: String,
    val compradorId: String? = null,
    val fornecedorId: String? = null,
    val numeroOrcamento: String? = null,
    val requisicao: String? = null,
    val autorizadoPorId: String? = null,
    val autorizadoPorNome: String? = null,
    val fotoRequisicaoUrl: String? = null,
    val fotoComprovanteUrl: String? = null,
    val status: String = "PENDENTE_NF",
    val invoiceId: String? = null,
    val ajuste: Double? = null,
    val observacoes: String? = null,
    val origem: String = "MANUAL",
    val itens: List<OrcamentoItemData> = emptyList(),
)

@Serializable
data class OrcamentoListRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String = "list",
    val status: String? = null,
)

@Serializable
data class OrcamentoListResponse(
    val ok: Boolean,
    val orcamentos: List<OrcamentoData>? = null,
    val error: String? = null,
)

@Serializable
data class OrcamentoCreateRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String = "create",
    val data: String,
    val compradorId: String? = null,
    val fornecedorId: String? = null,
    val fornecedorNome: String? = null,
    val numeroOrcamento: String? = null,
    val requisicao: String? = null,
    val autorizadoPorId: String? = null,
    val autorizadoPorNome: String? = null,
    val fotoRequisicaoUrl: String? = null,
    val fotoComprovanteUrl: String? = null,
    val observacoes: String? = null,
    val origem: String = "OCR_APP",
    val origemId: String? = null,
    val itens: List<OrcamentoItemData>,
)

@Serializable
data class OrcamentoCreateResponse(
    val ok: Boolean,
    val id: String? = null,
    val duplicado: Boolean? = null,
    val itens: Int? = null,
    val error: String? = null,
)

@Serializable
data class OrcamentoOcrRequisicaoRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String = "ocr_requisicao",
    val fotoUrl: String,
)

@Serializable
data class OrcamentoOcrRequisicaoCampos(
    val requisicao: String? = null,
    val autorizadoPorNomeLido: String? = null,
    val autorizadoPorId: String? = null,
)

@Serializable
data class OrcamentoOcrRequisicaoResponse(
    val ok: Boolean,
    val status: String? = null,
    val mensagem: String? = null,
    val campos: OrcamentoOcrRequisicaoCampos? = null,
    val error: String? = null,
)

@Serializable
data class OrcamentoOcrItensRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String = "ocr_itens",
    val fotoUrl: String,
)

@Serializable
data class OrcamentoOcrItemLido(
    val item: String = "",
    val unidade: String? = null,
    val quantidade: Double? = null,
    val valorUnitario: Double? = null,
    val fazendaIdSugerido: String? = null,
    val fazendaNomeLido: String? = null,
)

@Serializable
data class OrcamentoOcrItensResponse(
    val ok: Boolean,
    val status: String? = null,
    val mensagem: String? = null,
    val itens: List<OrcamentoOcrItemLido>? = null,
    val error: String? = null,
)

// Módulo NF-e (Task #628, ausente por completo no app até aqui) -- mesmo
// padrão de Orçamento acima: UMA rota só (/api/mobile/nfe) com "action" no
// corpo, chamando DIRETO listInvoices()/createManualInvoiceAction()/
// deleteInvoiceAction()/emitirNotaFiscalAction() no servidor. Escopo v1 do
// app (pedido do usuário): listar, lançar manual, emitir e excluir --
// importação de XML e edição continuam site-only (mesmo critério usado em
// Prescrição/Dossiê, "visualizador simplificado" no app).
@Serializable
data class InvoiceData(
    val id: String,
    val numero: String,
    val serie: String? = null,
    val tipo: String? = null,
    val emitenteNome: String? = null,
    val destinatarioNome: String? = null,
    val valorTotal: Double = 0.0,
    val status: String = "REGISTRADA",
    val origin: String = "MANUAL",
    val statusSefaz: String? = null,
    val protocoloAutorizacao: String? = null,
    val danfeUrl: String? = null,
    val erroSefaz: String? = null,
    val dataEmissao: String? = null,
    val criadoEm: String? = null,
    val itensCount: Int = 0,
    // v139 -- emissão nativa (DANFE, XML, carta, cancelar no app).
    val provedorSefaz: String? = null,
    val chaveAcesso: String? = null,
    val modelo: String? = null,
)

// "action" SEM valor padrão de propósito nas 5 requests abaixo (mesmo
// critério de PrescricaoFarmsRequest, ver comentário lá): o Json global do
// app usa encodeDefaults=false (padrão do próprio kotlinx.serialization,
// ver NetworkModule.kt), que OMITE do corpo da requisição qualquer campo
// cujo valor bata com o default declarado na classe -- um "action" com
// default nunca chegaria no servidor (o dispatcher de /api/mobile/nfe
// sempre veria "action" ausente e devolveria 400 "Campos obrigatórios
// ausentes"). Bug real corrigido nesta rodada (Task #655) -- cada call site
// em NfeRepository.kt agora passa "action" explicitamente.
@Serializable
data class NfeListRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
)

@Serializable
data class NfeListResponse(
    val ok: Boolean,
    val invoices: List<InvoiceData>? = null,
    val error: String? = null,
)

@Serializable
data class NfeCreateRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val numero: String,
    val serie: String? = null,
    val tipo: String = "ENTRADA",
    val emitenteNome: String,
    val valorTotal: Double,
    val dataEmissao: String? = null,
)

@Serializable
data class NfeCreateResponse(
    val ok: Boolean,
    val error: String? = null,
)

@Serializable
data class NfeDeleteRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val invoiceId: String,
)

@Serializable
data class NfeDeleteResponse(
    val ok: Boolean,
    val error: String? = null,
)

@Serializable
data class NfeEmitirRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val invoiceId: String,
)

@Serializable
data class NfeEmitirResponse(
    val ok: Boolean,
    val status: String? = null,
    val protocolo: String? = null,
    val danfeUrl: String? = null,
    val mensagem: String? = null,
    val error: String? = null,
)

// "Repositório de XML" -- baixar em lote (recebidas e enviadas) o XML de
// cada NF-e num .zip só (Task #655/#644, réplica mobile do botão "Baixar
// XMLs (lote)" de nfe-client.tsx, já usado pelo papel CONTADOR no site).
// [inicio]/[fim] em "yyyy-MM-dd", ambos opcionais (sem filtro = todas as
// notas com XML). [base64] é o .zip inteiro codificado -- decodificado em
// ByteArray e compartilhado via shareBinaryFile (ver ui/util/FileShare.kt),
// mesmo padrão do .xlsx de ColumnsAndExport.kt.
@Serializable
data class NfeDownloadLoteRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val inicio: String? = null,
    val fim: String? = null,
)

@Serializable
data class NfeDownloadLoteResponse(
    val ok: Boolean,
    val base64: String? = null,
    val count: Int? = null,
    val error: String? = null,
)

// Leitura automática (OCR) do Romaneio Rápido via servidor (Claude vision,
// mesmo motor do site desde a Task #155) -- ver handoff-ocr-orcamento.md,
// item 1.4. Complementa o RomaneioOcrParser.kt local (ML Kit, no aparelho,
// sem custo de servidor) -- este endpoint fica disponível como leitura
// mais robusta, chamado à parte (não substitui o parser local por padrão).
@Serializable
data class RomaneioOcrCampos(
    val pesoBrutoKg: Double? = null,
    val taraKg: Double? = null,
    val umidade: Double? = null,
    val impureza: Double? = null,
)

@Serializable
data class RomaneioOcrRequest(
    val accessToken: String,
    val refreshToken: String,
    val fotoUrl: String,
)

@Serializable
data class RomaneioOcrResponse(
    val ok: Boolean,
    val status: String? = null,
    val mensagem: String? = null,
    val campos: RomaneioOcrCampos? = null,
    val error: String? = null,
)

// IA de diagnóstico de pragas por foto -- paridade com o site (Task #601,
// ver lib/services/pragas-ia.ts e quick-praga-foto-button.tsx). Mesmo
// espírito do RomaneioOcrRequest/Response acima: aqui não tem "campos"
// estruturados pra pré-preencher, só um texto curto de diagnóstico pro
// usuário conferir antes de escolher o "Alvo (praga/doença)" de verdade.
@Serializable
data class PragaIaRequest(
    val accessToken: String,
    val refreshToken: String,
    val fotoUrl: String,
)

@Serializable
data class PragaIaResponse(
    val ok: Boolean,
    val status: String? = null,
    val mensagem: String? = null,
    val diagnostico: String? = null,
    val error: String? = null,
)

// "Preencher com foto" genérico (site Task #889-895) -- ver rota
// /api/mobile/ocr-foto. Uma única request/response atende os 4 usos
// (generico, fazenda, nota_papel, nota_papel_confirmar).
@Serializable
data class OcrFotoNotaItem(
    val descricao: String,
    val quantidade: Double,
    val unidade: String,
    val valorUnitario: Double,
    val valorTotal: Double,
)

@Serializable
data class OcrFotoNota(
    val numero: String,
    val serie: String? = null,
    val dataEmissao: String? = null,
    val emitenteNome: String? = null,
    val emitenteDocumento: String? = null,
    val valorTotal: Double,
    val items: List<OcrFotoNotaItem>,
)

@Serializable
data class OcrFotoRequest(
    val accessToken: String,
    val refreshToken: String,
    val tipo: String,
    val domainId: String? = null,
    val fotoUrl: String? = null,
    val nota: OcrFotoNota? = null,
    val fazendaDestino: String? = null,
    val categoriaFinanceiro: String? = null,
    val itemCategorias: List<String>? = null,
)

@Serializable
data class OcrFotoFazenda(
    val name: String? = null,
    val areaHa: Double? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

@Serializable
data class OcrFotoResponse(
    val ok: Boolean,
    val status: String? = null,
    val mensagem: String? = null,
    val campos: Map<String, String>? = null,
    val fazenda: OcrFotoFazenda? = null,
    val preview: NfePreviewData? = null,
    val invoice: NfeImportedInvoiceData? = null,
    val error: String? = null,
)

// Certificado digital da organização (A1/A3 -- só metadado). Mesmos nomes de
// campo da rota api/mobile/certificado-digital. Validade em yyyy-mm-dd.
@Serializable
data class CertificadoDigitalData(
    val certificadoDigitalTipo: String? = null,
    val certificadoDigitalEmissor: String? = null,
    val certificadoDigitalValidade: String? = null,
)

@Serializable
data class CertificadoDigitalRequest(
    val accessToken: String,
    val refreshToken: String,
    val save: CertificadoDigitalData? = null,
    /** v490 (lote14 #6) -- certificado A1 (.pfx/.p12 em base64) + senha; o servidor guarda cifrado. */
    val pfx: CertificadoPfx? = null,
)

@Serializable
data class CertificadoPfx(val b64: String, val senha: String)

@Serializable
data class CertificadoDigitalResponse(
    val ok: Boolean,
    val config: CertificadoDigitalData? = null,
    val error: String? = null,
)

@Serializable
data class CotacaoMultiItemItemData(
    val categoria: String = "",
    val item: String = "",
    val quantidade: Double? = null,
    val unidade: String? = null,
    val precoUnitario: Double = 0.0,
    val prazoEntregaDias: Double? = null,
)

@Serializable
data class CotacaoMultiItemRequest(
    val accessToken: String,
    val refreshToken: String,
    val data: String,
    val fornecedor: String,
    val condicaoPagamento: String? = null,
    val validadeProposta: String? = null,
    val observacoes: String? = null,
    val itens: List<CotacaoMultiItemItemData>,
    val clientRequestId: String? = null,
)

@Serializable
data class CotacaoMultiItemResponse(
    val ok: Boolean,
    val count: Int? = null,
    val error: String? = null,
    val savedOffline: Boolean = false,
)

// Inverso do multi-item acima -- pedido do usuário ("Cotações Fornecedores:
// múltiplos fornecedores por operação", task #404): 1 item (categoria/item/
// data/quantidade/unidade comuns), N propostas de fornecedores diferentes
// na mesma submissão. Ver comentário completo em cotacao-multi-item-button.tsx
// (site) e createCotacaoComparacaoAction() (lib/domains/actions.ts) -- chama
// /api/mobile/cotacao-comparacao, que chama DIRETO essa Server Action.
@Serializable
data class CotacaoComparacaoPropostaData(
    val fornecedor: String = "",
    val precoUnitario: Double = 0.0,
    val prazoEntregaDias: Double? = null,
    val condicaoPagamento: String? = null,
    val validadeProposta: String? = null,
)

@Serializable
data class CotacaoComparacaoRequest(
    val accessToken: String,
    val refreshToken: String,
    val data: String,
    val categoria: String,
    val item: String,
    val quantidade: Double? = null,
    val unidade: String? = null,
    val observacoes: String? = null,
    val propostas: List<CotacaoComparacaoPropostaData>,
    val clientRequestId: String? = null,
)

@Serializable
data class CotacaoComparacaoResponse(
    val ok: Boolean,
    val count: Int? = null,
    val error: String? = null,
    val savedOffline: Boolean = false,
)

// Preço médio histórico de um item (task #472, pedido do usuário: "unifique
// fornecedores e itens em uma só página... adicionar campo de comparação de
// lógica de média de preços") -- chama /api/mobile/cotacao-preco-medio, que
// chama DIRETO getPrecoMedioHistoricoAction() no servidor (mesma média que o
// site calcula, sobre CotacaoFornecedor.precoUnitario já lançados).
@Serializable
data class CotacaoPrecoMedioRequest(
    val accessToken: String,
    val refreshToken: String,
    val categoria: String,
    val item: String,
)

@Serializable
data class CotacaoPrecoMedioResponse(
    val ok: Boolean,
    val mediaPreco: Double? = null,
    val amostras: Int? = null,
    val ultimaData: String? = null,
    val error: String? = null,
)

// Painel "Controle de Insumos" (gap encontrado na auditoria módulo-a-módulo
// contra o site, pedido do usuário "implemente tudo que falta ainda para o
// app native da plataforma") -- painel SOMENTE-LEITURA, ver
// /api/mobile/controle-insumos (route.ts), que so serializa o retorno das
// MESMAS funções que src/app/(app)/controle-de-insumos/page.tsx usa
// (lib/services/insumos-arvore.ts). Espelha InsumoSaldo/InsumoItemSituacao/
// InsumosSituacaoConsolidada/InsumosRamoItem.
@Serializable
data class InsumoSaldoData(
    val item: String,
    val saldo: Double,
    val minimo: Double,
    val status: String, // "OK" | "ATENCAO" | "CRITICO"
    val consumoMedioDiario: Double,
    val diasRestantes: Int? = null,
)

@Serializable
data class InsumoItemSituacaoData(
    val item: String,
    val categoria: String, // "SAFRA" | "FROTA" | "ADM"
    val unidade: String? = null,
    val qtdPedida: Double,
    val entregue: Double,
    val aReceber: Double,
    val emEstoque: Double,
    val aplicadoSafra: Double,
    val aplicadoFrota: Double,
    val aplicadoAdm: Double,
    val totalAplicado: Double,
    val percentualAplicado: Double? = null,
    val status: String, // "FALTA" | "EM_USO" | "EM_TRANSITO" | "OK"
)

@Serializable
data class InsumosSituacaoConsolidadaData(
    val itensUnicos: Int,
    val totalPedido: Double,
    val totalEmEstoque: Double,
    val totalAplicado: Double,
    val itensAtencao: Int,
    val porCategoria: Map<String, List<InsumoItemSituacaoData>> = emptyMap(),
)

// Recursivo (cada nó pode ter "filhos", ex.: Categoria -> item), mesmo
// padrão de DreRamoItemData.
@Serializable
data class InsumosRamoItemData(
    val label: String,
    val qtd: Double,
    val unidade: String? = null,
    val filhos: List<InsumosRamoItemData>? = null,
    val status: String? = null,
)

@Serializable
data class InsumoSaldoTopData(val item: String, val saldo: Double)

@Serializable
data class ControleInsumosRequest(
    val accessToken: String,
    val refreshToken: String,
    val safra: String? = null,
)

@Serializable
data class ControleInsumosResponse(
    val ok: Boolean,
    val situacaoConsolidada: InsumosSituacaoConsolidadaData? = null,
    val itensCriticos: List<InsumoSaldoData> = emptyList(),
    val arvoreControleInterno: List<InsumosRamoItemData> = emptyList(),
    val saldoTop10: List<InsumoSaldoTopData> = emptyList(),
    val error: String? = null,
)

// Visão "Operação" agrupada (gap encontrado na auditoria módulo-a-módulo
// contra o site, pedido do usuário "implemente tudo que falta ainda para o
// app native da plataforma") -- ver /api/mobile/operacoes (route.ts), que só
// serializa o retorno de getOperacoes() (lib/services/operacoes.ts). Espelha
// OperacaoTimelineItem/OperacaoEstoqueItem/OperacaoFinanceiroItem/
// OperacaoAgrupada.
@Serializable
data class OperacaoTimelineItemData(
    val id: String,
    val data: String,
    val operacao: String,
    val responsavel: String? = null,
    val os: String? = null,
    // Bloco por fazenda (filtros + cartões lado a lado) -- tudo calculado no
    // servidor (getOperacoes). Defaults pra continuar lendo respostas antigas.
    val tipo: String = "safra",
    val grupo: String = "",
    val situacao: String = "ANDAMENTO",
    val dataFim: String? = null,
    val talhao: String? = null,
    val hectare: Double? = null,
    val pctFazenda: Double? = null,
    val item: String? = null,
    val qtd: Double? = null,
    val unidade: String? = null,
    val dosePorHa: Double? = null,
    val realizado: Double = 0.0,
    val planejado: Double = 0.0,
    val custoHa: Double? = null,
    val variacaoPct: Double? = null,
    val produtividade: Double? = null,
    val producao: Double? = null,
    val unidadeProducao: String? = null,
    val funcao: String? = null,
    val frota: String? = null,
)

@Serializable
data class OperacaoTalhaoData(
    val talhao: String,
    val hectare: Double,
)

@Serializable
data class OperacaoEstoqueItemData(
    val item: String,
    val qtd: Double,
    val unidade: String? = null,
)

@Serializable
data class OperacaoFinanceiroItemData(
    val id: String,
    val data: String,
    val categoria: String,
    val subcategoria: String? = null,
    val entidade: String? = null,
    val valor: Double,
)

@Serializable
data class OperacaoAgrupadaData(
    val chave: String,
    val safra: String,
    val cultura: String,
    val local: String,
    val hectare: Double? = null,
    // Área TOTAL da fazenda (Local) desta operação / % ocupado -- pedido do
    // usuário ("em safra modulo operações crie uma barra de progresso da
    // area total com a areas parcial"). Já vem calculado do servidor
    // (getOperacoes, services/operacoes.ts, mesmo lookup de Farm.areaHa por
    // normalizeName usado em computeSafraFields) -- nunca recalcular aqui.
    // null quando o "local" não bate com nenhuma fazenda cadastrada.
    val areaTotal: Double? = null,
    val areaPct: Int? = null,
    val estagio: String, // "plantio" | "vegetativo" | "colheita" | "indefinido"
    val dataInicio: String,
    val dataFim: String? = null,
    // Progresso OPERACIONAL (O.S. concluídas/totais), não mais tempo
    // decorrido -- varredura de auditoria, pedido do usuário ("a
    // porcentagem está em 650%... a barra continua contando o tempo
    // decorrido mesmo após a conclusão das tarefas"). Já vem calculado do
    // servidor (getOperacoes, services/operacoes.ts) -- nunca recalcular
    // aqui, réplica exata do mesmo raciocínio de "nenhuma lógica de
    // negócio duplicada em Kotlin" usado no resto do app.
    val osTotal: Int = 0,
    val osConcluidas: Int = 0,
    val progressoPct: Int = 0,
    val concluida: Boolean = false,
    val atrasada: Boolean = false,
    val realizadoTotal: Double,
    val planejadoTotal: Double,
    val variacaoMedia: Double? = null,
    val custoHaFazenda: Double? = null,
    val talhoes: List<OperacaoTalhaoData> = emptyList(),
    val timeline: List<OperacaoTimelineItemData> = emptyList(),
    val financeiroTotal: Double,
    val financeiroDetalhe: List<OperacaoFinanceiroItemData> = emptyList(),
    val estoqueConsumido: List<OperacaoEstoqueItemData> = emptyList(),
)

@Serializable
data class OperacoesRequest(
    val accessToken: String,
    val refreshToken: String,
    val janela: Int? = null,
)

@Serializable
data class OperacoesResponse(
    val ok: Boolean,
    val operacoes: List<OperacaoAgrupadaData> = emptyList(),
    // IDs de registros de Safra pendentes de revisão (importados) -- botão Revisar.
    val pendingIds: List<String> = emptyList(),
    val error: String? = null,
)

// Fase 2 (Task #35): Clima/Cambio/Cotacoes ao vivo -- ver GET
// /api/mobile/weather no site (src/app/api/mobile/weather/route.ts), que
// so serializa getWeather()/getFxRates()/getCommodityQuotes()
// (lib/services/weather.ts, quotes.ts). Rota publica, sem token (dado nao
// e especifico de organizacao) -- unica das rotas /api/mobile/* sem
// accessToken/refreshToken no corpo.
@Serializable
data class WeatherForecastDay(val date: String, val maxC: Double, val minC: Double, val icon: String, val precipMm: Double, val precipProb: Double? = null)

@Serializable
data class WeatherData(
    val currentTempC: Double,
    val currentIcon: String,
    val todayMaxC: Double,
    val todayMinC: Double,
    val todayPrecipMm: Double,
    val forecast: List<WeatherForecastDay> = emptyList(),
    // v69 -- mesmas informações do bloco Clima da plataforma (weather.ts).
    val condicao: String? = null,
    val sensacaoC: Double? = null,
    val todayPrecipProb: Double? = null,
    val umidade: Double? = null,
    val ventoKmH: Double? = null,
    val dirVento: String? = null,
    val rajadasKmH: Double? = null,
    val nuvensPct: Double? = null,
    val orvalhoC: Double? = null,
    val pressaoHpa: Double? = null,
    val uvMax: Double? = null,
    val visibilidadeKm: Double? = null,
    val et0Mm: Double? = null,
    val insolacaoH: Double? = null,
    val nascerSol: String? = null,
    val porSol: String? = null,
    val spray: SprayResumo? = null,
    // v80 -- informações calculadas pelo BRAgro e alertas do INMET (clima-agro.ts).
    val agro: ClimaAgro? = null,
)

@Serializable
data class RiscoGeada(val nivel: String = "nenhum", val dia: String? = null, val minC: Double? = null)

@Serializable
data class Molhamento(val horas: Int = 0, val horasFavoraveis: Int = 0, val risco: String = "baixo")

@Serializable
data class BalancoHidrico(val chuvaMm: Double = 0.0, val et0Mm: Double = 0.0, val saldoMm: Double = 0.0)

@Serializable
data class AlertaInmet(
    val titulo: String = "Alerta",
    val severidade: String = "",
    val nivel: Int = 1,
    val inicio: String = "",
    val fim: String = "",
    val riscos: List<String> = emptyList(),
    val instrucoes: List<String> = emptyList(),
)

@Serializable
data class ClimaAgro(
    val deltaT: Double? = null,
    val deltaTNivel: String? = null,
    val geada: RiscoGeada = RiscoGeada(),
    val molhamento: Molhamento = Molhamento(),
    val balanco: BalancoHidrico = BalancoHidrico(),
    val alertas: List<AlertaInmet> = emptyList(),
)

@Serializable
data class JanelaHoras(val inicio: String, val fim: String)

@Serializable
data class SprayResumo(val favoravelAgora: Boolean = false, val motivoAgora: String? = null, val proximaJanela: JanelaHoras? = null)

// usdVariacaoPct/eurVariacaoPct -- pedido do usuário ("kpi câmbio, na linha
// dólar e na linha euro adicione ícone de variação e porcentagem"), mesmo
// campo que já existia só pras cotações agrícolas (variacaoPct em
// CommodityQuoteData abaixo). null quando a fonte não informa variação (ex.:
// fallback exchangerate-api.com, usado só se a AwesomeAPI cair de vez).
@Serializable
data class FxRatesData(
    val usdBrl: Double? = null,
    val eurBrl: Double? = null,
    val arsBrl: Double? = null,
    val usdVariacaoPct: Double? = null,
    val eurVariacaoPct: Double? = null,
    val arsVariacaoPct: Double? = null,
)

@Serializable
data class CommodityQuoteData(
    val nome: String,
    val unidade: String,
    val praca: String,
    val valor: Double,
    val variacaoPct: Double,
    val atualizadoEm: String? = null,
)

@Serializable
data class CommodityQuotesData(
    val soja: CommodityQuoteData? = null,
    val milho: CommodityQuoteData? = null,
    val sorgo: CommodityQuoteData? = null,
)

// Cotacoes de Pecuaria (Boi Gordo/CEPEA) -- pedido do usuario ("igual foi
// feito em cotações de grãos, crie bloco separado"). Mesmo padrao de
// CommodityQuoteData/CommodityQuotesData acima, so que com "fonte" (CEPEA/
// ESALQ) em vez de "praca" (regiao do Grao Direto).
@Serializable
data class LivestockQuoteData(
    val nome: String,
    val unidade: String,
    val fonte: String,
    val valor: Double,
    val variacaoPct: Double,
    val atualizadoEm: String? = null,
    // stale -- backend (quotes.ts) agora tenta fallback via Redis quando o
    // scraping CEPEA falha; quando usa esse fallback marca o quote com este
    // campo (valor pode estar desatualizado). Default false p/ compat com
    // respostas antigas do backend que nao mandam o campo.
    val stale: Boolean = false,
)

@Serializable
data class LivestockQuotesData(
    val boiGordo: LivestockQuoteData? = null,
    // Bezerro e Leite -- pedido do usuario apos o bloco ir ao ar so com Boi
    // Gordo ("nao tem tantas informacoes, apenas boi gordo").
    val bezerro: LivestockQuoteData? = null,
    val leite: LivestockQuoteData? = null,
)

@Serializable
data class WeatherResponse(
    val ok: Boolean,
    val weather: WeatherData? = null,
    val fx: FxRatesData? = null,
    val commodities: CommodityQuotesData? = null,
    val livestock: LivestockQuotesData? = null,
    val dolarAr: List<DolarArData> = emptyList(),
    val mercadoAr: List<MercadoArData> = emptyList(),
    val error: String? = null,
)

// Graos (BCR Pizarra, ARS/t) e hacienda (MAG Canuelas, ARS/kg) -- ver
// getMercadoArgentina em quotes.ts. Exibido so quando o pais = Argentina.
@Serializable
data class MercadoArData(
    val nome: String = "",
    val unidade: String = "",
    val fonte: String = "",
    val valor: Double = 0.0,
    val stale: Boolean = false,
)

// Dolar na Argentina (oficial/blue/MEP/CCL), em AR$ -- ver getDolarArgentina
// em quotes.ts. Exibido so quando o pais = Argentina (Configuracoes > Pais).
@Serializable
data class DolarArData(
    val casa: String = "",
    val nome: String = "",
    val compra: Double? = null,
    val venda: Double? = null,
)

// Fase 2 (Task #36): Analises cruzadas entre modulos -- ver POST
// /api/mobile/analises no site (src/app/api/mobile/analises/route.ts), que
// so serializa getAnalisesCruzadas() (lib/services/analises.ts, 15
// cruzamentos: Planejado x Realizado x Pago, Custo/ha por fonte, Pedido x
// Recebimento, Clima x Produtividade etc.). "analises" fica como JsonObject
// bruto (mesmo motivo de RecordsResponse.records abaixo: 15 formatos
// diferentes de linha, um por analise) -- AnalisesScreen.kt renderiza cada
// chave do objeto de forma generica (lista de cards com os campos brutos)
// em vez de modelar 15 data classes que uma analise nova deixaria
// desatualizadas.
@Serializable
data class AnalisesRequest(
    val accessToken: String,
    val refreshToken: String,
    val safra: String? = null,
    // Filtro de Cultura ao lado do de Safra -- pedido do usuário ("análises
    // coloque filtro cultura"), mesmo padrão já usado no DRE.
    val cultura: String? = null,
)

@Serializable
data class AnalisesResponse(
    val ok: Boolean,
    val analises: JsonObject? = null,
    val safrasDisponiveis: List<String> = emptyList(),
    val culturasDisponiveis: List<String> = emptyList(),
    val error: String? = null,
)

// Fase 2 (Task #40): Importacao de XML de NF-e -- ver POST
// /api/mobile/nfe-preview e /api/mobile/nfe-import no site
// (src/app/api/mobile/nfe-{preview,import}/route.ts), que chamam DIRETO
// previewXmlAction()/confirmXmlImportAction() (src/app/(app)/nfe/actions.ts)
// -- as MESMAS Server Actions que a tela web usa (parser fast-xml-parser,
// classificacao automatica de categoria de Estoque, geracao de
// Estoque/Financeiro com rateio). O app so le o arquivo XML escolhido pelo
// usuario (Storage Access Framework) como texto puro e manda pra ca --
// nenhum parsing de NF-e nem calculo de rateio refeito em Kotlin.
@Serializable
data class NfeItemData(
    val descricao: String,
    val quantidade: Double,
    val unidade: String,
    val valorUnitario: Double,
    val valorTotal: Double,
    val categoriaSugerida: String? = null,
    /** v583 -- item já cadastrado no Estoque com este nome. */
    val itemEstoque: String? = null,
)

@Serializable
data class NfePreviewData(
    val chaveAcesso: String? = null,
    val numero: String,
    val serie: String,
    val dataEmissao: String? = null,
    val emitenteNome: String,
    val emitenteDocumento: String,
    val destinatarioNome: String,
    val valorTotal: Double,
    val items: List<NfeItemData> = emptyList(),
)

@Serializable
data class NfePreviewRequest(val accessToken: String, val refreshToken: String, val xmlRaw: String)

@Serializable
data class NfePreviewResponse(val ok: Boolean, val preview: NfePreviewData? = null, val error: String? = null)

@Serializable
data class NfeImportRequest(val accessToken: String, val refreshToken: String, val xmlRaw: String, val fazendaDestino: String, val itemDescricoes: List<String>? = null, val baixarPedidos: Boolean? = null)

/** So os campos que a tela de confirmacao precisa mostrar -- a rota devolve
 * a Invoice inteira (com itens aninhados etc.), mas ignoreUnknownKeys=true
 * (ver NetworkModule) descarta o resto sem erro. */
@Serializable
data class NfeImportedInvoiceData(
    val id: String,
    val numero: String,
    val serie: String? = null,
    val emitenteNome: String? = null,
    val valorTotal: Double? = null,
)

@Serializable
data class NfeImportResponse(val ok: Boolean, val invoice: NfeImportedInvoiceData? = null, val error: String? = null, val pedidosBaixados: Int = 0)

@Serializable
// v449 -- "since": só o que mudou no servidor desde a última sincronização deste módulo.
data class RecordsRequest(val accessToken: String, val refreshToken: String, val domainId: String, val since: String? = null)

// Cada registro que a rota devolve tem colunas diferentes conforme o modulo
// (ver ColumnConfig acima) e tipos mistos (string/numero/booleano/data) --
// JsonObject guarda o JSON bruto de cada registro sem precisar de um schema
// fixo aqui; RecordRepository.kt converte campo a campo pro tipo certo na
// hora de gravar no Room (fieldsJson) usando o ColumnConfig do modulo pra
// saber como formatar cada um (ver toFieldsJson()).
@Serializable
data class RecordsResponse(
    val ok: Boolean,
    val records: List<JsonObject> = emptyList(),
    // Ids "Pendentes de revisão" (importados por CSV/NF-e/extrato e ainda não
    // abertos por um usuário) -- mesma regra do filtro do site.
    val pendingIds: List<String> = emptyList(),
    val error: String? = null,
    // v449 -- sincronização incremental: excluídos (por id), se a resposta é só a
    // diferença ("incremental") e a hora do servidor para a próxima vez.
    val deletedIds: List<String> = emptyList(),
    val incremental: Boolean = false,
    val serverTime: String? = null,
)

// Réplica mobile do módulo Drone (ver /api/mobile/drone/route.ts e
// src/app/(app)/drone/actions.ts no site) -- schema fixo (não passa pelo
// DomainConfig genérico porque Drone não é um domínio do registry.ts, é
// uma tabela própria com upload de arquivo).
@Serializable
data class DroneRecordDto(
    val id: String,
    val data: String,
    val talhao: String? = null,
    val tipoCaptura: String,
    val piloto: String? = null,
    val altitude: Double? = null,
    val areaCoberta: Double? = null,
    val observacoes: String? = null,
    val storagePath: String,
    val publicUrl: String? = null,
    val fileSizeBytes: Long? = null,
    val criadoEm: String,
)

@Serializable
data class DroneListRequest(val accessToken: String, val refreshToken: String, val action: String = "list")

@Serializable
data class DroneListResponse(val ok: Boolean, val records: List<DroneRecordDto> = emptyList(), val error: String? = null)

@Serializable
data class DroneCreateRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String = "create",
    val data: String,
    val talhao: String? = null,
    val tipoCaptura: String,
    val piloto: String? = null,
    val altitude: Double? = null,
    val areaCoberta: Double? = null,
    val observacoes: String? = null,
    val storagePath: String,
    val publicUrl: String,
    val fileSizeBytes: Long,
)

@Serializable
data class DroneCreateResponse(val ok: Boolean, val record: DroneRecordDto? = null, val error: String? = null)

// Réplica mobile do módulo FieldView -- talhões (com boundary/área
// calculada), status de safra/frota por talhão/máquina, e agora (Task
// #110) o mapa nativo (osmdroid) + importação nativa de KML/KMZ, sem
// depender mais do site pra nenhuma das duas coisas. "geojson" chega cru
// (JsonElement, mesmo critério de outros campos heterogêneos deste
// arquivo) porque é sempre um objeto GeoJSON Polygon padrão
// ({"type":"Polygon","coordinates":[[[lon,lat],...]]}) e a tela só precisa
// reconverter pra GeoPoint pro overlay do mapa, não faz sentido modelar
// uma data class Polygon/MultiPolygon aqui. Nullable com default null pra
// não quebrar a deserialização de respostas antigas (versão anterior do
// backend não mandava esse campo).
@Serializable
data class FieldBoundaryDto(
    val id: String,
    val talhao: String,
    val nome: String? = null,
    val areaHaCalc: Double? = null,
    val geojson: JsonElement? = null,
    // O backend (findMany sem select em /api/mobile/fieldview) já mandava
    // esse campo há tempos -- só nunca tinha sido declarado aqui (era
    // silenciosamente ignorado na deserialização). Precisa dele agora pra
    // montar os links "Abrir no Google Maps/Earth" POR FAZENDA (auditoria de
    // paridade, Task #226: o site já casa FieldBoundary.farmId com Farm.id
    // pra centralizar o mapa no talhão certo de cada fazenda).
    val farmId: String? = null,
)

// Prescrição / Taxa Variável -- VISUALIZADOR simples (Task #604/#608):
// decisão do usuário foi o app nativo só EXIBIR as zonas já calculadas e
// salvas pelo site (savePrescricaoAction em prescricao/actions.ts resolve
// taxaMedia/Min/Max e grava o geojson), sem gerar SHP/ISO-XML no aparelho
// (parsing de shapefile é bem mais pesado em Kotlin do que a lib shpjs do
// navegador). "geojson" é um FeatureCollection cru (mesmo critério de
// FieldBoundaryDto.geojson acima) -- cada Feature.properties tem "taxa"
// (Double), usado pra colorir o polígono no mapa (ver PrescricaoScreen.kt).
@Serializable
data class PrescricaoRequest(val accessToken: String, val refreshToken: String)

@Serializable
data class PrescricaoData(
    val id: String,
    val nome: String,
    val produto: String? = null,
    val unidadeTaxa: String? = null,
    val safra: String? = null,
    val cultura: String? = null,
    val talhao: String? = null,
    val taxaMedia: Double? = null,
    val taxaMin: Double? = null,
    val taxaMax: Double? = null,
    val geojson: JsonElement? = null,
    val origemTipo: String? = null,
    val criadoEm: String? = null,
)

@Serializable
data class PrescricaoResponse(
    val ok: Boolean,
    val prescricoes: List<PrescricaoData> = emptyList(),
    val error: String? = null,
)

// Criação de Prescrição no app nativo (a partir da v1.2.85, pedido do
// usuário "crie no native como foi criado na plataforma") -- mesmo
// endpoint /api/mobile/prescricao, agora um dispatcher por "action" (ver
// route.ts): "farms" lista as fazendas pro dropdown opcional de vínculo,
// "salvar" cria a prescrição chamando savePrescricaoAction no servidor
// (mesmo cálculo de taxaMedia/Min/Max do site, nenhuma duplicação em
// Kotlin). Import de arquivo só ISO-XML aqui (ver IsoXmlVraParser.kt) --
// SHP continua exclusivo do site (ver comentário em route.ts).
// IMPORTANTE: "action"/"type"/"origemTipo" abaixo NÃO têm valor padrão de
// propósito (mesmo quando o app sempre manda o mesmo valor) -- o Json global
// do app usa encodeDefaults=false (ver NetworkModule.kt), que OMITE do JSON
// qualquer campo cujo valor bata com o default declarado na classe. Um
// default aqui faria esses campos discriminadores nunca chegarem no
// servidor (a rota cairia sempre no branch "list", ou o zod do site
// rejeitaria "type" ausente) -- por isso viram parâmetros obrigatórios, e
// cada call site (PrescricaoRepository.kt/PrescricaoNovoScreen.kt) passa o
// valor explicitamente.
@Serializable
data class PrescricaoFarmsRequest(val accessToken: String, val refreshToken: String, val action: String)

@Serializable
data class PrescricaoFarmDto(val id: String, val name: String)

@Serializable
data class PrescricaoFarmsResponse(
    val ok: Boolean,
    val farms: List<PrescricaoFarmDto> = emptyList(),
    val error: String? = null,
)

@Serializable
data class PrescricaoFeatureInput(
    val type: String,
    val geometry: JsonElement,
    val properties: JsonElement? = null,
)

@Serializable
data class PrescricaoSalvarRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val nome: String,
    val produto: String? = null,
    val unidadeTaxa: String? = null,
    val safra: String? = null,
    val cultura: String? = null,
    val talhao: String? = null,
    val farmId: String? = null,
    val origemTipo: String,
    val origemArquivo: String? = null,
    val features: List<PrescricaoFeatureInput>,
)

@Serializable
data class PrescricaoSalvarResponse(val ok: Boolean, val id: String? = null, val error: String? = null)

// Exportar SHP/ISO-XML a partir do app (Task #898) -- paridade com os 2
// botões já existentes no site (onExportarShp/onExportarIsoXml,
// prescricao-client.tsx). O app não tem shp-write em Kotlin, então os bytes
// do .zip (SHP) são gerados no SERVIDOR (exportarShpAction, mesma lib
// @mapbox/shp-write rodando em Node) e devolvidos em base64 -- mesmo padrão
// de NfeDownloadLoteResponse. O ISO-XML vem como texto puro (xml), já que é
// só texto (buildIsoXmlDeZonas, geo-vra.ts), sem precisar de base64.
@Serializable
data class PrescricaoExportarRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val id: String,
)

@Serializable
data class PrescricaoExportarShpResponse(
    val ok: Boolean,
    val base64: String? = null,
    val filename: String? = null,
    val error: String? = null,
)

@Serializable
data class PrescricaoExportarIsoXmlResponse(
    val ok: Boolean,
    val xml: String? = null,
    val filename: String? = null,
    val error: String? = null,
)

// Dossiê Bancário (Task #599/#615) -- espelho de DossieData
// (lib/services/dossie.ts). Rota de LEITURA pura (só "ano" como input) --
// ver /api/mobile/dossie/route.ts, que só chama getDossieData(orgId, ano) e
// devolve os campos no nível raiz do JSON. Modelos aqui são um SUBCONJUNTO
// enxuto dos campos de DreResultado/LivroCaixaResult (só o que
// dossie-client.tsx de fato exibe) -- ignoreUnknownKeys (Json global do
// app) descarta o resto sem erro.
@Serializable
data class DossieRequest(
    val accessToken: String,
    val refreshToken: String,
    val ano: Int? = null,
)

@Serializable
data class DossieDreFazendaData(
    val farmId: String,
    val farmName: String,
    val areaHa: Double,
    val custoTotal: Double,
    val receitaTotal: Double,
    val margem: Double,
)

@Serializable
data class DossieDreTotaisData(
    val areaHa: Double,
    val receitaTotal: Double,
    val custoTotal: Double,
    val margem: Double,
    val custoPorHa: Double,
)

@Serializable
data class DossieDreData(
    val totais: DossieDreTotaisData,
    val porFazenda: List<DossieDreFazendaData> = emptyList(),
)

@Serializable
data class DossieLivroCaixaData(
    val totalEntradas: Double,
    val totalSaidas: Double,
    val saldoFinal: Double,
)

@Serializable
data class DossieContratoData(
    val id: String,
    val descricao: String,
    val categoria: String? = null,
    val tipo: String? = null,
    val contraparte: String? = null,
    val valorR: Double,
    val vencimento: String? = null,
    val status: String? = null,
)

@Serializable
data class DossiePatrimonioItemData(
    val id: String,
    val descricao: String,
    val categoria: String? = null,
    val valorContabil: Double,
)

@Serializable
data class DossiePatrimonioResumoData(
    val totalItens: Int,
    val valorAquisicaoTotal: Double,
    val valorContabilTotal: Double,
    val deprecAcumTotal: Double,
    val principais: List<DossiePatrimonioItemData> = emptyList(),
)

@Serializable
data class DossieResponse(
    val ok: Boolean,
    val ano: Int? = null,
    val geradoEm: String? = null,
    val dre: DossieDreData? = null,
    val livroCaixa: DossieLivroCaixaData? = null,
    val contratosAtivos: List<DossieContratoData> = emptyList(),
    val contratosValorTotal: Double = 0.0,
    val patrimonio: DossiePatrimonioResumoData? = null,
    val error: String? = null,
)

// Simulador de Cenários "E se?" (Task #600/#616) -- espelho de
// SimuladorBase (lib/services/simulador.ts). A rota só devolve os números
// BASE uma vez -- todo o recálculo "e se" (produtividadeProjetada,
// precoProjetado, receitaProjetada, custoProjetado, margens) acontece 100%
// no cliente (Kotlin), replicando a fórmula EXATA de
// simulador-client.tsx (useMemo), sem round-trip nenhum por slider/input
// alterado -- mesmo critério que o site já usa.
@Serializable
data class SimuladorRequest(val accessToken: String, val refreshToken: String)

@Serializable
data class SimuladorBaseData(
    val areaHa: Double,
    val custoBaseTotal: Double,
    val receitaBaseTotal: Double,
    val totalSacasBase: Double? = null,
    val produtividadeBaseScHa: Double? = null,
    val precoBaseRs: Double? = null,
    val precoBaseCultura: String? = null,
    val cambioBaseUsdBrl: Double? = null,
)

@Serializable
data class SimuladorResponse(
    val ok: Boolean,
    val base: SimuladorBaseData? = null,
    val error: String? = null,
)

@Serializable
data class FieldviewRequest(val accessToken: String, val refreshToken: String)

// v80 -- NDVI próprio do talhão (mesma rota, "action" = "ndvi").
@Serializable
data class FieldviewNdviRequest(val accessToken: String, val refreshToken: String, val boundaryId: String, val action: String = "ndvi")

@Serializable
data class NdviCenaDto(val id: String = "", val data: String = "", val nuvemPct: Double? = null)

@Serializable
data class NdviResultadoDto(
    val cena: NdviCenaDto = NdviCenaDto(),
    val media: Double = 0.0,
    val p10: Double? = null,
    val p90: Double? = null,
    val faixasPct: List<Int> = emptyList(),
    val validoPct: Int = 0,
    val png: String? = null,
    val limites: List<List<Double>>? = null,
)

@Serializable
data class NdviAnteriorDto(val data: String, val media: Double)

@Serializable
data class NdviTalhaoDto(
    val atual: NdviResultadoDto? = null,
    val anterior: NdviAnteriorDto? = null,
    val credito: String? = null,
    val erro: String? = null,
)

@Serializable
data class FieldviewNdviResponse(val ok: Boolean = false, val ndvi: NdviTalhaoDto? = null, val error: String? = null)

@Serializable
data class FieldviewResponse(
    val ok: Boolean,
    val boundaries: List<FieldBoundaryDto> = emptyList(),
    val talhaoStatus: List<JsonObject> = emptyList(),
    val maquinaStatus: List<JsonObject> = emptyList(),
    val error: String? = null,
)

// Importação nativa de KML/KMZ (Task #110) -- mesma rota
// /api/mobile/fieldview, só que com "action" = "import_boundary" (o campo
// "action" é omitido/ausente nas chamadas antigas de FieldviewRequest
// acima, que o backend continua tratando como o fluxo só-leitura de
// sempre). "talhao" é a chave única de negócio (mesma convenção
// talhao-por-nome usada em SafraRegistro/FrotaRegistro, ver FieldBoundary
// no schema.prisma -- upsert por [orgId, talhao]).
@Serializable
data class FieldviewImportRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String = "import_boundary",
    val talhao: String,
    val nome: String? = null,
    val geojson: JsonElement,
    val areaHaCalc: Double? = null,
    // Vínculo opcional com o cadastro de Fazendas (Farm) -- mesmo campo novo
    // aceito pelo backend em /api/mobile/fieldview (action=import_boundary),
    // que reaproveita o fluxo web equivalente (fieldview/actions.ts). Null/
    // ausente = não vincula a nenhuma fazenda (comportamento de sempre).
    val farmId: String? = null,
)

@Serializable
data class FieldviewImportResponse(
    val ok: Boolean,
    val boundary: FieldBoundaryDto? = null,
    val error: String? = null,
)

// Card "Acesso automático via prestadora de serviço" (Task #341/#54) --
// réplica mobile do ProviderIntegrationCard do site (ver
// components/domain/provider-integration-card.tsx e
// lib/services/provider-integration.ts). Mesmas 4 ações novas em
// /api/mobile/fieldview E /api/mobile/drone (o módulo é implícito na URL,
// não vai no corpo) -- por isso um único conjunto de request/response serve
// os dois, ver métodos *GetIntegration/*SaveIntegration/etc. em Api.kt e
// ProviderIntegrationRepository.kt.
@Serializable
data class ProviderIntegrationDto(
    val provedor: String? = null,
    val apiKeyConfigurado: Boolean = false,
    // "DESCONECTADO" | "CONECTADO" | "ERRO" -- mesmo enum de status do site.
    val status: String = "DESCONECTADO",
    // Derivada no servidor: "NAO_CONECTADO" | "PENDENTE" | "CONECTADO" |
    // "ERRO_CREDENCIAL" (ver provider-integration.ts). Null em servidor antigo.
    val situacao: String? = null,
    val ultimaSincronizacaoEm: String? = null,
)

@Serializable
data class GetProviderIntegrationRequest(
    val accessToken: String, val refreshToken: String, val action: String = "get_integration",
)

@Serializable
data class GetProviderIntegrationResponse(
    val ok: Boolean, val integration: ProviderIntegrationDto? = null, val error: String? = null,
)

@Serializable
data class SaveProviderIntegrationRequest(
    val accessToken: String, val refreshToken: String, val action: String = "save_integration",
    val provedor: String, val apiKey: String,
)

@Serializable
data class SaveProviderIntegrationResponse(val ok: Boolean, val error: String? = null, val mensagem: String? = null)

@Serializable
data class DisconnectProviderIntegrationRequest(
    val accessToken: String, val refreshToken: String, val action: String = "disconnect_integration",
)

@Serializable
data class DisconnectProviderIntegrationResponse(val ok: Boolean, val error: String? = null)

@Serializable
data class SyncProviderIntegrationRequest(
    val accessToken: String, val refreshToken: String, val action: String = "sync_integration",
)

// "ok" aqui reflete o resultado da sincronização em si (hoje sempre false --
// ver comentário de topo em provider-integration.ts: depende de aprovação
// de parceiro do fabricante), não sucesso HTTP -- diferente das outras
// respostas acima. "mensagem" é sempre preenchida pelo backend para exibir
// ao usuário (sucesso ou stub explicando o motivo).
@Serializable
data class SyncProviderIntegrationResponse(
    val ok: Boolean, val mensagem: String? = null, val error: String? = null,
)

// Mesmo card "Acesso automático via prestadora de serviço", agora pra bomba
// de combustível (Frota) e balança (Romaneios/Colheita) -- pedido do
// usuário ("api para bomba de combustivel implemente e api implementado
// tambem para balanca"), aprovado como scaffolding tipo FieldView/Drone.
// Diferente do bloco acima (endpoint dedicado por módulo, ex.:
// /api/mobile/drone), Frota/Romaneios já são módulos genéricos -- então usam
// UMA rota só (/api/mobile/module-integration), com "modulo" indicando qual
// dos dois (ver IntegrationModule no schema.prisma e MODULE_TO_DOMAIN em
// module-integration/route.ts). Reaproveita os MESMOS Response acima
// (GetProviderIntegrationResponse etc., já genéricos), só os Request mudam
// (precisam do campo "modulo" extra).
@Serializable
data class GetModuleIntegrationRequest(
    val accessToken: String, val refreshToken: String, val modulo: String, val action: String = "get_integration",
)

@Serializable
data class SaveModuleIntegrationRequest(
    val accessToken: String, val refreshToken: String, val modulo: String, val action: String = "save_integration",
    val provedor: String, val apiKey: String,
)

@Serializable
data class DisconnectModuleIntegrationRequest(
    val accessToken: String, val refreshToken: String, val modulo: String, val action: String = "disconnect_integration",
)

@Serializable
data class SyncModuleIntegrationRequest(
    val accessToken: String, val refreshToken: String, val modulo: String, val action: String = "sync_integration",
)

// "Editado por" no card de cada registro (pedido do usuário: "editado
// por + data/hora dentro do card, via histórico de alterações") -- devolve
// só a última edição de cada recordId pedido, num único lote por tela de
// lista (ver /api/mobile/audit-info/route.ts).
@Serializable
data class AuditInfoRequest(
    val accessToken: String,
    val refreshToken: String,
    val domainId: String,
    val recordIds: List<String>,
    // v452 -- 🕘 histórico completo de um lançamento.
    val historicoId: String? = null,
)

@Serializable
data class HistoricoMudanca(val campo: String, val antes: String, val depois: String)

@Serializable
data class HistoricoItem(val em: String, val quem: String, val acao: String, val mudancas: List<HistoricoMudanca> = emptyList())

@Serializable
data class AuditEntry(val userEmail: String, val createdAt: String, val action: String)

@Serializable
data class AuditInfoResponse(
    val ok: Boolean,
    val info: Map<String, AuditEntry> = emptyMap(),
    val error: String? = null,
    val historico: List<HistoricoItem> = emptyList(),
)

@Serializable
data class SyncRequest(
    val accessToken: String,
    val refreshToken: String,
    val domainId: String,
    val kind: String, // "create" | "update"
    val recordId: String? = null,
    val fields: Map<String, String>,
    // Task #124 (deteccao de conflito de sync) -- timestamp ISO da ULTIMA
    // edicao conhecida deste registro (RecordEntity.expectedVersion, que
    // por sua vez vem de RecordLastEdit.updatedAt via /api/mobile/audit-info,
    // ver AuditInfoRepository). O backend (/api/offline-sync, ja ajustado)
    // compara com o updatedAt ATUAL de RecordLastEdit: se bater, aplica o
    // update normalmente; se NAO bater (outro aparelho editou o mesmo
    // registro nesse meio tempo), responde 409 com code="CONFLICT" em vez
    // de sobrescrever. Nullable/default null e de proposito fail-open --
    // um "update" sem esse campo (kind="create"/"delete", ou um registro
    // que nunca teve "editado por" carregado na tela) e aplicado sem
    // nenhuma verificacao extra, exatamente como antes desta task.
    val expectedVersion: String? = null,
)

@Serializable
data class SyncResponse(
    val ok: Boolean,
    val error: String? = null,
    // Preenchidos pelo backend SO na resposta 409 (ver comentario em
    // expectedVersion acima) -- na pratica, como o HTTP status nao e 2xx
    // nesse caso, o Retrofit entrega esse corpo em Response.errorBody(),
    // nao em Response.body() (ver RecordRepository.trySyncOne/
    // parseSyncErrorBody); esses 2 campos ficam aqui tambem so por
    // completude/documentacao do contrato, e como rede de seguranca caso
    // o backend um dia responda 200 com ok=false+code (fail-open, nao
    // quebra nada se isso nunca acontecer).
    val code: String? = null,
    val message: String? = null,
)

// -- Supabase Auth REST (login direto, sem passar pelo site) --

@Serializable
data class SupabaseLoginRequest(val email: String, val password: String)

@Serializable
data class SupabaseLoginResponse(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("error_description") val errorDescription: String? = null,
    val msg: String? = null,
)

// -- Extrato bancário (aba "Extrato" dentro de Financeiro, ver
// bank-import-panel.tsx) -- o parsing do CSV roda no aparelho
// (BankImportParser.kt); o servidor só cobre dedup + gravação. --

@Serializable
data class BankImportRowDto(val data: String, val descricao: String, val valor: Double)

@Serializable
data class BankImportSignaturesRequest(val accessToken: String, val refreshToken: String, val action: String = "signatures", val banco: String)

@Serializable
data class BankImportSignaturesResponse(val ok: Boolean, val signatures: List<String> = emptyList(), val error: String? = null)

@Serializable
data class BankImportConfirmRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String = "confirm",
    val banco: String,
    val rows: List<BankImportRowDto>,
)

@Serializable
data class BankImportConfirmResponse(val ok: Boolean, val imported: Int = 0, val error: String? = null)

// -- Migração de Dados (CSV de outra plataforma) -- réplica de
// base-de-dados/importar/import-client.tsx. O parsing e a gravação rodam no
// servidor (/api/mobile/csv-import, mesmas Server Actions do site); o app só
// manda o texto do CSV e o mapeamento coluna -> campo. "action" SEM valor
// padrão de propósito: o Json do NetworkModule não usa encodeDefaults, então
// um default nunca iria no corpo. --

@Serializable
data class CsvImportRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String, // "list_options" | "analyze" | "run"
    val domainId: String? = null,
    val csvText: String? = null,
    val platformId: String? = null,
    val mapping: Map<String, String>? = null, // coluna do CSV -> field key (só colunas mapeadas)
)

@Serializable
data class CsvImportDomainOption(val id: String, val label: String)

@Serializable
data class CsvImportPlatformOption(val id: String, val label: String, val hint: String = "")

@Serializable
data class CsvImportOptionsResponse(
    val ok: Boolean,
    val domains: List<CsvImportDomainOption> = emptyList(),
    val platforms: List<CsvImportPlatformOption> = emptyList(),
    val error: String? = null,
)

@Serializable
data class CsvImportField(
    val key: String,
    val label: String,
    val type: String = "text",
    val required: Boolean = false,
)

@Serializable
data class CsvImportAnalyzeResponse(
    val ok: Boolean,
    val columns: List<String> = emptyList(),
    val sampleRows: List<Map<String, String>> = emptyList(),
    val totalRows: Int = 0,
    val fields: List<CsvImportField> = emptyList(),
    val suggestedMapping: Map<String, String?> = emptyMap(),
    val error: String? = null,
)

@Serializable
data class CsvImportRowError(val row: Int, val message: String)

@Serializable
data class CsvImportRunResponse(
    val ok: Boolean,
    val criados: Int = 0,
    val lookupsReaproveitados: Int = 0,
    val lookupsNovos: Int = 0,
    val erros: List<CsvImportRowError> = emptyList(),
    val error: String? = null,
)

// Pivôs de Irrigação (Lindsay FieldNET/Valley 365-AgSense/Reinke ReinCloud)
// -- pedido do usuário com documentação técnica completa de integração
// OAuth2. Mesmo scaffolding dos demais módulos com integração de
// fabricante (Frota/Romaneio/Pecuária): cadastro/telemetria/controle 100%
// funcionais via registro manual; sincronização automática real fica
// stub até alguma marca aprovar parceria de desenvolvedor (ver
// lib/services/pivos.ts e provider-integration.ts no site). UMA rota só
// (/api/mobile/pivos), "action" no corpo decide o que roda no servidor --
// mesmo padrão do módulo Orçamento acima.
@Serializable
data class PivoData(
    val id: String,
    val nome: String,
    val marca: String,
    val farmId: String? = null,
    val externalId: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val raioM: Double? = null,
    val status: String? = null,
    val anguloAtual: Double? = null,
    val sentido: String? = null,
    val laminaAtualMm: Double? = null,
    val pressaoPsi: Double? = null,
    val ultimaSincronizacaoEm: String? = null,
    // v1.6.4 -- data da última leitura lançada (rodapé "Manual · última leitura").
    val ultimaLeituraEm: String? = null,
)

@Serializable
data class PivoTelemetriaLogData(
    val id: String,
    val pivoId: String,
    val waterAppliedMm: Double = 0.0,
    val rainGaugeMm: Double = 0.0,
    val operatingHours: Double? = null,
    val recordedAt: String,
)

@Serializable
data class BalancoHidricoPontoData(
    val data: String,
    val laminaMm: Double,
    val chuvaMm: Double,
    val chuvaClimaMm: Double = 0.0, // chuva vinda automaticamente do módulo Clima
    val totalMm: Double,
)

@Serializable
data class PivoListRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String = "list",
    val farmId: String? = null,
)

@Serializable
data class PivoListResponse(val ok: Boolean, val pivos: List<PivoData>? = null, val error: String? = null)

@Serializable
data class PivoFarmsResponse(val ok: Boolean, val farms: List<FarmLookupData>? = null, val error: String? = null)

@Serializable
data class FarmLookupData(val id: String, val name: String)

@Serializable
data class PivoSaveRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String, // "create" | "update"
    val id: String? = null,
    val nome: String,
    val marca: String,
    val farmId: String? = null,
    val externalId: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val raioM: Double? = null,
    val status: String? = null,
    val anguloAtual: Double? = null,
    val sentido: String? = null,
    val laminaAtualMm: Double? = null,
    val pressaoPsi: Double? = null,
)

@Serializable
data class PivoSaveResponse(val ok: Boolean, val pivo: PivoData? = null, val error: String? = null)

@Serializable
data class PivoArchiveRequest(val accessToken: String, val refreshToken: String, val action: String = "archive", val id: String)

@Serializable
data class PivoControleRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String = "controle",
    val id: String,
    val status: String,
    val laminaAtualMm: Double? = null,
    val sentido: String? = null,
    // v1.6.4 (mockup v105, item 7) -- leitura manual completa.
    val anguloAtual: Double? = null,
    val pressaoPsi: Double? = null,
)

/** v1.6.4 -- exclui uma leitura (pivô: logId · silo: leituraId). */
@Serializable
data class LeituraDeleteRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val logId: String? = null,
    val leituraId: String? = null,
)

@Serializable
data class PivoTelemetriaListRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String = "list_telemetria",
    val pivoId: String,
    val dias: Int = 30,
)

@Serializable
data class PivoTelemetriaListResponse(val ok: Boolean, val logs: List<PivoTelemetriaLogData>? = null, val error: String? = null)

@Serializable
data class PivoTelemetriaCreateRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String = "create_telemetria",
    val pivoId: String,
    val waterAppliedMm: Double,
    val rainGaugeMm: Double,
    val operatingHours: Double? = null,
    val recordedAt: String,
)

@Serializable
data class PivoBalancoHidricoRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String = "balanco_hidrico",
    val pivoId: String? = null,
    val dias: Int = 30,
)

@Serializable
data class PivoBalancoHidricoResponse(val ok: Boolean, val balanco: List<BalancoHidricoPontoData>? = null, val error: String? = null)

@Serializable
data class PivoGenericResponse(val ok: Boolean, val pivo: PivoData? = null, val error: String? = null)

// Silos cilíndricos (armazenagem de grãos) -- 15a exceção de schema. UMA rota
// (/api/mobile/silos), "action" no corpo decide o que roda no servidor
// (list, list_farms, create, update, archive, list_leituras, create_leitura,
// estoque) -- mesmo padrão de Pivôs. Request/Response únicos com campos
// opcionais pra manter o transporte enxuto.
@Serializable
data class SiloData(
    val id: String,
    val nome: String,
    val farmId: String? = null,
    val produto: String? = null,
    val capacidadeT: Double? = null,
    val diametroM: Double? = null,
    val alturaM: Double? = null,
    val fabricante: String? = null,
    val externalId: String? = null,
    val nivelAtualPct: Double? = null,
    val temperaturaAtualC: Double? = null,
    val umidadeAtualPct: Double? = null,
    val ultimaLeituraEm: String? = null,
    val status: String? = null, // OK | ALERTA | CRITICO | VAZIO | SEM_DADOS
    val nivelCriticoPct: Double? = null,
    val lembreteLeituraDias: Int? = null,
    val nivelCritico: Boolean = false,
    val nivelCriticoLimitePct: Double = 15.0,
    val lembreteDias: Int = 7,
    val diasSemLeitura: Int? = null,
    val leituraAtrasada: Boolean = false,
    val estimadoT: Double? = null,
    val estimadoPct: Double? = null,
    val movimentos: List<SiloMovimentoData> = emptyList(),
)

@Serializable
data class SiloMovimentoData(
    val romaneioId: String,
    val noRomaneio: String = "",
    val data: String = "",
    val toneladas: Double = 0.0,
    val editadoPor: String? = null,
    val editadoEm: String? = null,
)

@Serializable
data class SiloLeituraData(
    val id: String,
    val siloId: String,
    val nivelPct: Double = 0.0,
    val temperaturaC: Double? = null,
    val umidadePct: Double? = null,
    val quantidadeT: Double? = null,
    val recordedAt: String,
)

@Serializable
data class SiloEstoquePontoData(val data: String, val quantidadeT: Double)

@Serializable
data class SiloRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val id: String? = null,
    val siloId: String? = null,
    val farmId: String? = null,
    val nome: String? = null,
    val produto: String? = null,
    val capacidadeT: Double? = null,
    val diametroM: Double? = null,
    val alturaM: Double? = null,
    val fabricante: String? = null,
    val externalId: String? = null,
    val nivelPct: Double? = null,
    val temperaturaC: Double? = null,
    val umidadePct: Double? = null,
    val recordedAt: String? = null,
    val dias: Int? = null,
    val nivelCriticoPct: Double? = null,
    val lembreteLeituraDias: Int? = null,
)

@Serializable
data class SiloResponse(
    val ok: Boolean,
    val silos: List<SiloData>? = null,
    val silo: SiloData? = null,
    val farms: List<FarmLookupData>? = null,
    val leituras: List<SiloLeituraData>? = null,
    val estoque: List<SiloEstoquePontoData>? = null,
    val error: String? = null,
)


/** v453 (mockup v454 aprovado) -- destaque do custo por talhão no Início. */
@Serializable
data class TalhaoCusto(val talhao: String, val porHa: Double)

@Serializable
data class CustoTalhaoDestaque(
    val safra: String,
    val mediaPorHa: Double,
    val maisCaro: TalhaoCusto,
    val maisBarato: TalhaoCusto,
    val equilibrioScHa: Double? = null,
)

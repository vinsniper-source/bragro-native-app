package com.bragro.mobile.ui.nav

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material.icons.outlined.RequestPage
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Domain
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Warehouse
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.DropdownMenu
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bragro.mobile.ui.home.domainIcon

// Preto/branco (onSurface) em vez de verde -- pedido do usuário ("vc não
// alterou a cor dos botoes da barra inferiro para branco/preto"), mesmo
// critério já aplicado aos blocos individuais (MODULE_ICON_FG em
// ModuleIconRow.kt) e à lista suspensa desta mesma barra. Reverte o esquema
// anterior (ícone/rótulo = primary/verde). A pílula de fundo do item
// selecionado também deixa de ser verde (onSurface bem translúcido) -- só a
// opacidade menor no item não-selecionado continua distinguindo do
// selecionado.
private val BottomNavColors: androidx.compose.material3.NavigationBarItemColors
    @Composable
    get() = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onSurface,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
        indicatorColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
        // v64 -- ícone e rótulo na mesma cor do texto da lista suspensa
        // (onSurface: preto no claro, branco no escuro), sem o cinza.
        unselectedIconColor = MaterialTheme.colorScheme.onSurface,
        unselectedTextColor = MaterialTheme.colorScheme.onSurface,
    )

// Pedido do usuário: "os botões inferiores devem aparecer uma lista
// suspensa quando apertar de todas as operações e atividades de cada setor
// correspondente" -- cada aba deixa de navegar direto pra UM domínio e passa
// a abrir um menu com TODAS as atividades daquele setor (mesmo agrupamento
// de DomainVisuals.kt/modules.ts), inclusive as que antes só apareciam nos
// atalhos da extinta tela "Dashboard" (DRE/Análises/NF-e/Romaneio Rápido,
// ver SectorTarget.Special abaixo) -- o ícone de Dashboard não existe mais.
// "category" agrupa os itens DENTRO do dropdown de um setor -- pedido do
// usuário ("distribua esses módulos por categoria", sobre o dropdown de 11
// itens da aba Safra, que até então era uma lista só, sem nenhuma divisão).
// null (padrão) = sem cabeçalho, mesmo comportamento de antes -- só a aba
// Safra recebe categoria por enquanto (as demais abas com dropdown,
// Financeiro/RH, continuam de fora até um pedido explícito de estendê-las).
private sealed class SectorTarget {
    data class Domain(val domainId: String, val label: String, val category: String? = null) : SectorTarget()

    /** Telas que não são um domínio genérico (DRE/Análises/NF-e/Romaneio
     * Rápido) -- viviam na extinta tela "Dashboard" (atalhos), redistribuídas
     * aqui pro setor a que pertencem (mesmo critério de agrupamento de
     * lib/modules.ts no site: DRE/Análises/NF-e são "financeiro"; Romaneio
     * Rápido é "campo", junto de Romaneios). */
    data class Special(val routeKey: String, val label: String, val category: String? = null) : SectorTarget()
}

// "directDomainId" != null => aba de acesso direto (toque único já navega
// pro domínio, sem dropdown) -- pedido do usuário ("botão frota acesso
// direto, retire as listas suspensas" / "botão estoque... deixe botão
// direto"). Nesses casos "items" fica vazio e não é usado.
private data class BottomTab(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val items: List<SectorTarget> = emptyList(),
    val directDomainId: String? = null,
)

// Antigas abas "Safra"/"Financeiro"/"RH" (cada uma com dropdown agrupado por
// "category") foram ACHATADAS em abas de nível superior -- pedido do
// usuário, mockup por mockup: "não são 5 botões, são 4: registros,
// relatórios, compras, faturamento" / "são 4 botões produção, sanidade,
// monitoramento e painéis" / "são 2 botões RH e Controle Interno". Cada
// antiga CATEGORIA (ou item solto, no caso de RH) virou sua própria
// BottomTab -- por isso nenhum SectorTarget abaixo usa mais "category"
// (fica null/default): o dropdown de cada aba agora é sempre uma lista
// plana (ver renderTabs/RenderTab mais abaixo, que decide entre dropdown e
// acesso direto com base em quantos itens sobram após o filtro de
// permissão).
private val BOTTOM_TABS = listOf(
    // Ex-categoria "Produção" (dentro da antiga aba Safra).
    // "Painéis" (visões cruzadas: Controle de Insumos/Operações) foi
    // absorvida como categoria DENTRO de Produção -- pedido do usuário
    // (comparação de 2 logins: "reduza a barra inferior em 6 módulos... o
    // que não couber, coloque no módulo correspondente"; Agricultura
    // Familiar chegava a 9 abas cortadas). Cada item ganha "category" pra
    // aparecer com cabeçalho de acordeão no dropdown (mesma UI já usada em
    // OWNER_BOTTOM_TABS), então Produção deixa de ser lista plana.
    BottomTab(
        "producao", "Produção", com.bragro.mobile.ui.domain.IconesVazados.Agriculture,
        items = listOf(
            SectorTarget.Domain("safra", "Atividades", category = "Produção"),
            SectorTarget.Domain("planejamentosafra", "Planejamento de Safra", category = "Produção"),
            SectorTarget.Domain("colheita", "Colheita", category = "Produção"),
            // "Romaneio rápido" virou um 2º FAB dentro do próprio módulo
            // Romaneios (ver DomainListScreen.kt), pedido do usuário
            // ("coloque romaneio rápido como um botão dentro de romaneio,
            // unifique").
            SectorTarget.Domain("romaneios", "Romaneios", category = "Produção"),
            // Pecuária (Task #685-692) -- domínio genérico igual aos demais
            // acima (mesmo motor DomainListScreen/DomainFormScreen, API
            // mobile já 100% genérica), entra em Produção por ser atividade
            // de campo do dia a dia (mesmo critério do site, section
            // "campo").
            SectorTarget.Domain("pecuaria", "Pecuária", category = "Produção"),
            // Pastagem (Módulo de Suplementação e Pastagem, gap analysis do
            // usuário) -- mesmo critério de Pecuária acima: domínio genérico
            // de campo, entra em Produção.
            SectorTarget.Domain("pastagem", "Pastagem", category = "Produção"),
            // Ex-aba "Painéis" (ver comentário acima do BottomTab) --
            // absorvida aqui como 2ª categoria do dropdown.
            SectorTarget.Special("operacoes", "Operações", category = "Painéis"),
        ),
    ),
    // Ex-categoria "Sanidade": pragas/doenças e o receituário que as trata.
    BottomTab(
        "sanidade", "Sanidade", com.bragro.mobile.ui.domain.IconesVazados.BugReport,
        items = listOf(
            SectorTarget.Domain("pragas", "Pragas"),
            SectorTarget.Domain("receituarios", "Receituários"),
        ),
    ),
    // Ex-categoria "Monitoramento": dados de campo captados por fonte
    // externa (clima, imagens de drone, mapa/talhões).
    BottomTab(
        "monitoramento", "Monitoramento", Icons.Outlined.WbSunny,
        items = listOf(
            SectorTarget.Domain("clima", "Clima"),
            // Réplica completa do site (Task #106/#107) -- não são domínio
            // genérico (DomainConfig), rotas próprias.
            SectorTarget.Special("drone", "Drone"),
            SectorTarget.Special("fieldview", "Talhões e Mapas"),
            // Prescrição/Taxa Variável -- ganha entrada própria (pedido do
            // usuário), antes só um ícone dentro de FieldView. Mesma tela/
            // rota (Routes.PRESCRICAO), sem lógica duplicada.
            SectorTarget.Special("prescricao", "Prescrição / Taxa Variável"),
            // Pivôs de Irrigação (Lindsay FieldNET/Valley 365-AgSense/Reinke
            // ReinCloud, Task #904-909) -- telemetria de campo captada de
            // fonte externa, mesmo critério de Drone/FieldView/Prescrição
            // acima.
            SectorTarget.Special("pivos", "Pivôs de Irrigação"),
        ),
    ),
    // Acesso direto -- pedido do usuário ("botão frota acesso direto, retire
    // as listas suspensas").
    BottomTab("frota", "Frota", Icons.Outlined.DirectionsCar, directDomainId = "frota"),
    // Ex-categorias "Registros" + "Relatórios" + "Compras" (antigas abas
    // próprias da aba Financeiro) fundidas numa aba só -- pedido do usuário
    // (mesmo motivo do merge de Produção/Painéis acima: reduzir a barra de 9
    // pra 6 abas). Cada item ganha "category" pra manter o mesmo agrupamento
    // visual de antes dentro do dropdown (acordeão, mesma UI de
    // OWNER_BOTTOM_TABS).
    BottomTab(
        "financeiro", "Financeiro", Icons.Outlined.Receipt,
        items = listOf(
            SectorTarget.Domain("financeiro", "Registros", category = "Registros"),
            // Entrada PRÓPRIA -- pedido do usuário ("na barra inferior do
            // botão financeiro insira, na lista suspensa, um módulo chamado
            // gestão financeira"). Abre a mesma tela do Financeiro já na
            // visão "Contas a Pagar" (ver domainId == "gestaofinanceira" em
            // BRAgroNavHost.kt + startInGestao em FinanceiroScreen.kt).
            // "gestaofinanceira" não é um domínio de verdade separado.
            SectorTarget.Domain("gestaofinanceira", "Gestão Financeira", category = "Registros"),
            SectorTarget.Special("dre", "DRE", category = "Relatórios"),
            SectorTarget.Special("analises", "Análises cruzadas", category = "Relatórios"),
            // Livro Caixa do Produtor Rural (Task #58).
            SectorTarget.Special("livrocaixa", "Livro Caixa", category = "Relatórios"),
            // Dossiê Bancário e Simulador "E se?" (Task #599/#600, paridade
            // nativa #615/#616) -- mesmo critério dos itens acima.
            SectorTarget.Special("dossie", "Dossiê Bancário", category = "Relatórios"),
            SectorTarget.Special("simulador", "Simulador \"E se?\"", category = "Relatórios"),
            SectorTarget.Domain("pedidos", "Pedidos", category = "Compras"),
            // Existia como domínio completo (colunas, cálculo automático de
            // Índice de Vantagem etc.) mas nunca tinha entrado numa lista
            // suspensa da barra inferior -- pedido do usuário ("ainda não
            // foi implementado o módulo cotações fornecedores").
            SectorTarget.Domain("cotacoesfornecedores", "Cotações de preços", category = "Compras"),
            SectorTarget.Domain("contratos", "Contratos", category = "Compras"),
            // Módulo de Orçamento (OCR + conciliação com nota mãe) -- ver
            // handoff-ocr-orcamento.md. Tela própria (não é um domínio
            // genérico, tabela nova Orcamento/OrcamentoItem), mesmo critério
            // de Romaneio Rápido/DRE/Análises (SectorTarget.Special).
            SectorTarget.Special("orcamentos", "Orçamentos", category = "Compras"),
        ),
    ),
    // Ex-categoria "Faturamento": movimento de caixa/cobrança -- mesmo
    // termo já usado no site pro bloco externo de Cobranças (Task #218).
    BottomTab(
        "faturamento", "Faturamento", Icons.Outlined.Payments,
        items = listOf(
            SectorTarget.Domain("caixainterno", "Caixa Interno"),
            // Cobranças e NFS-e unificados numa única entrada -- pedido do
            // usuário ("no módulo cobranças e nfse unifique e me um só
            // módulo").
            SectorTarget.Domain("cobrancas", "Cobranças / NFS-e"),
            // NF-e -- módulo ausente por completo no app até aqui (pedido do
            // usuário, Task #628). No site é categoria "financeiro"
            // (lib/modules.ts), mesmo grupo de DRE/Análises; aqui entra em
            // Faturamento, ao lado de Cobranças/NFS-e (mesmo espírito de
            // emissão de documento fiscal).
            SectorTarget.Special("nfe", "NF-e"),
            // Inventário (ex-categoria "Patrimônio") -- pedido do usuário
            // foi só 4 botões em Financeiro ("registros, relatóros,
            // compras, faturamento", sem "patrimônio"). Sem uma nova
            // categoria própria, Inventário entra aqui por afinidade
            // (ativo/patrimonial, mesmo espírito de Caixa Interno) -- ainda
            // não confirmado explicitamente com o usuário; fácil de mover
            // se ele pedir outro lugar.
            SectorTarget.Domain("inventario", "Inventário"),
        ),
    ),
    // Deixava de ser acesso direto -- pedido do usuário ("botão estoque
    // retire a lista suspensa") original ainda vale como PADRÃO (1 item só
    // continua Direct via RenderTab, ver comentário logo abaixo), mas agora
    // Ajustar Físico x Fiscal ganha entrada própria aqui (pedido do
    // usuário), então a aba passa a ter 2 itens quando ambos liberados --
    // mesmo critério de "Painéis" (RenderTab.Direct quando sobra 1 só).
    BottomTab(
        "estoque", "Estoque", Icons.Outlined.Inventory2,
        items = listOf(
            SectorTarget.Domain("estoque", "Estoque"),
            SectorTarget.Special("reconciliacaoestoque", "Ajustar Físico x Fiscal"),
            SectorTarget.Special("silos", "Silos"),
        ),
    ),
    // Ex-aba "RH" (2 itens soltos, sem category) -- virou 2 abas de acesso
    // direto de nível superior, pedido do usuário ("são 2 botões RH e
    // Controle Interno").
    // Deixa de ser acesso direto quando "Mão de Obra e Familiar" (Task #752,
    // gap analysis Agricultura Familiar) também está liberado pro setor --
    // mesma seção "pessoas" do site (lib/modules.ts), mesmo critério de
    // Estoque acima (2 itens -> dropdown; 1 item só -> RenderTab.Direct).
    BottomTab(
        "rh", "RH", Icons.Outlined.People,
        items = listOf(
            SectorTarget.Domain("rh", "RH"),
            SectorTarget.Domain("maodeobra", "Mão de Obra e Familiar"),
        ),
    ),
    BottomTab("controleinterno", "Controle Interno", Icons.Outlined.Security, directDomainId = "controleinterno"),
)

// Barra do DONO/OWNER: 6 botões fixos (Safra, Financeiro, Frota, Estoque, RH,
// Pecuária) -- a 6ª vaga era ocupada pelo menu "Módulos" (Configurações/Base
// de Dados/Acessos); esses 3 agora vivem num ícone próprio no CABEÇALHO da
// Início (ver bloco "Ícone 'Módulos'" em HomeScreen.kt), então a vaga na
// barra inferior abriu pra "Pecuária" (pedido do usuário: "troque o botão
// pecuária na barra inferior no lugar de módulos"). Pedido original do
// usuário (mockup: "coloque os seguintes botões..." +
// depois "vc retirou as listas suspensas dos botões... crie um mockup
// mostrando as listas suspensas abertas"). Ao contrário de BOTTOM_TABS (que
// ACHATA cada categoria em aba própria, pensado pra contas de setor
// limitado), aqui Safra e Financeiro voltam a ser UM botão só com dropdown
// agrupado por categoria (mesma UI de categoria/acordeão de CATEGORY_ICONS,
// reaproveitada -- ela ficava "morta" desde o achatamento). Estoque e RH
// viram dropdown de 2 itens sem categoria (Estoque+Controle de Insumos /
// RH+Controle Interno) -- igual ao mockup, sem cabeçalho de categoria por
// terem só 2 itens. Frota continua acesso direto (não fazia parte do pedido
// de reverter as listas suspensas). "Controle de Insumos" aparece tanto aqui
// (dentro de Estoque) quanto dentro de Safra > Painéis -- é o mesmo item,
// dois pontos de entrada de propósito (pedido explícito do mockup).
private val OWNER_BOTTOM_TABS = listOf(
    BottomTab(
        "safra", "Safra", com.bragro.mobile.ui.domain.IconesVazados.Agriculture,
        items = listOf(
            SectorTarget.Domain("safra", "Atividades", category = "Produção"),
            SectorTarget.Domain("planejamentosafra", "Planejamento de Safra", category = "Produção"),
            SectorTarget.Domain("colheita", "Colheita", category = "Produção"),
            SectorTarget.Domain("romaneios", "Romaneios", category = "Produção"),
            SectorTarget.Domain("pragas", "Pragas", category = "Sanidade"),
            SectorTarget.Domain("receituarios", "Receituários", category = "Sanidade"),
            SectorTarget.Domain("clima", "Clima", category = "Monitoramento"),
            SectorTarget.Special("drone", "Drone", category = "Monitoramento"),
            SectorTarget.Special("fieldview", "Talhões e Mapas", category = "Monitoramento"),
            SectorTarget.Special("prescricao", "Prescrição / Taxa Variável", category = "Monitoramento"),
            // Pivôs de Irrigação (Task #904-909) -- mesmo critério de
            // Drone/FieldView/Prescrição acima.
            SectorTarget.Special("pivos", "Pivôs de Irrigação", category = "Monitoramento"),
            SectorTarget.Special("operacoes", "Operações", category = "Painéis"),
        ),
    ),
    BottomTab(
        "financeiro", "Financeiro", Icons.Outlined.Receipt,
        items = listOf(
            SectorTarget.Domain("financeiro", "Registros", category = "Registros"),
            SectorTarget.Domain("gestaofinanceira", "Gestão Financeira", category = "Registros"),
            SectorTarget.Special("dre", "DRE", category = "Relatórios"),
            SectorTarget.Special("analises", "Análises cruzadas", category = "Relatórios"),
            SectorTarget.Special("livrocaixa", "Livro Caixa", category = "Relatórios"),
            SectorTarget.Special("dossie", "Dossiê Bancário", category = "Relatórios"),
            SectorTarget.Special("simulador", "Simulador \"E se?\"", category = "Relatórios"),
            SectorTarget.Domain("pedidos", "Pedidos", category = "Compras"),
            SectorTarget.Domain("cotacoesfornecedores", "Cotações de preços", category = "Compras"),
            SectorTarget.Domain("contratos", "Contratos", category = "Compras"),
            // Ver comentário completo em BOTTOM_TABS acima.
            SectorTarget.Special("orcamentos", "Orçamentos", category = "Compras"),
            SectorTarget.Domain("caixainterno", "Caixa Interno", category = "Faturamento"),
            SectorTarget.Domain("cobrancas", "Cobranças / NFS-e", category = "Faturamento"),
            SectorTarget.Special("nfe", "NF-e", category = "Faturamento"),
            SectorTarget.Domain("inventario", "Inventário", category = "Faturamento"),
        ),
    ),
    BottomTab("frota", "Frota", Icons.Outlined.DirectionsCar, directDomainId = "frota"),
    BottomTab(
        "estoque", "Estoque", Icons.Outlined.Inventory2,
        items = listOf(
            SectorTarget.Domain("estoque", "Estoque"),
            SectorTarget.Special("controleinsumos", "Controle de Insumos"),
            SectorTarget.Special("reconciliacaoestoque", "Ajustar Físico x Fiscal"),
            SectorTarget.Special("silos", "Silos"),
        ),
    ),
    BottomTab(
        "rh", "RH", Icons.Outlined.People,
        items = listOf(
            SectorTarget.Domain("rh", "RH"),
            SectorTarget.Domain("controleinterno", "Controle Interno"),
            // Mão de Obra e Familiar (Task #752) -- mesma seção "pessoas" do
            // site (lib/modules.ts), ausente até aqui na barra do dono.
            SectorTarget.Domain("maodeobra", "Mão de Obra e Familiar"),
        ),
    ),
    // Acesso direto -- ocupa a vaga que era do menu "Módulos" (ver comentário
    // no topo de OWNER_BOTTOM_TABS). Mesmo critério de "Frota" acima (domínio
    // genérico simples, sem dropdown).
    BottomTab(
        "pecuaria", "Pecuária", com.bragro.mobile.ui.domain.IconePecuaria,
        items = listOf(
            // v478 (mockup 3) -- abre direto: Pastagem já está dentro de Pecuária (abas e bloco Pastos).
            SectorTarget.Domain("pecuaria", "Pecuária"),
        ),
    ),
)

/** As 3 telas administrativas (Configurações/Base de Dados/Acessos) agora são
 * 100% nativas (Task #148) -- pedido explícito e repetido do usuário ("não
 * use nada para redirecionar, quero ele fixo nesse app"). Antes abriam via
 * BridgeRepository/Custom Tabs no navegador do aparelho; substituído por
 * navegação direta pras novas rotas Compose (ver SettingsScreen.kt/
 * BaseDeDadosScreen.kt/SegurancaScreen.kt e Routes em BRAgroNavHost.kt).
 * Cada item com seu próprio ícone (antes os 3 usavam o mesmo ícone de
 * engrenagem) -- pedido do usuário ("altere os ícones... coloque os ícones
 * correspondentes a cada setor"). */
// Ícone por categoria dentro do dropdown de setor -- pedido do usuário
// ("coloque as categorias com botões... com rótulos e ícones"): antes só
// tinha o chevron de expandir/recolher, sem nenhum ícone próprio por
// categoria. Reaproveita ícones JÁ usados em outro lugar do app (nunca um
// nome novo/não testado) -- mesmo critério de DomainVisuals.kt, pra não
// arriscar um "Unresolved reference" num nome de ícone que não existe na
// versão do material-icons-extended instalada (bug real já visto no
// projeto, ver CategoryBreakdownCard.kt). Categoria sem entrada aqui cai no
// ícone da própria aba (tabIcon), sem quebrar nada.
private val CATEGORY_ICONS: Map<String, ImageVector> = mapOf(
    // v1.6.23 (mockup v128c, item 8) -- grupos com ícone próprio, diferente
    // de qualquer módulo de dentro deles.
    // Safra
    "Produção" to Icons.Outlined.Spa,
    "Sanidade" to Icons.Outlined.HealthAndSafety,
    "Monitoramento" to Icons.Outlined.Sensors,
    "Painéis" to Icons.Outlined.Dashboard,
    // Financeiro
    "Registros" to Icons.Outlined.FolderOpen,
    "Relatórios" to Icons.Outlined.Summarize,
    "Compras" to Icons.Outlined.LocalMall,
    "Faturamento" to Icons.Outlined.PointOfSale,
    "Patrimônio" to Icons.Outlined.Domain,
)

private data class SistemaLink(val path: String, val label: String, val icon: ImageVector)

private val SISTEMA_LINKS = listOf(
    SistemaLink("configuracoes", "Configurações", Icons.Outlined.Settings),
    SistemaLink("base-de-dados", "Base de Dados", com.bragro.mobile.ui.domain.IconesVazados.Storage),
    SistemaLink("seguranca", "Acessos", Icons.Outlined.Security),
)

// Delegação de acesso por funcionário (pedido do usuário: "delegar funções
// pra funcionários, o que eles terão acesso ou não") -- o servidor já
// calcula e manda pro app, no bootstrap, a lista de módulos liberados pro
// usuário logado (SessionEntity.allowedModulesCsv, ver ConfigRepository.kt
// e allowedModuleIds() em lib/permissions.ts no site). "*" = OWNER/ADMIN,
// vê tudo. Essa função só TRADUZ o id usado aqui no app pro id de permissão
// equivalente no site -- a maioria é 1:1 (mesmo texto), só estes 4 casos
// divergem (o app nomeia a tela de um jeito, o site controla a permissão
// por outro id, ou a tela nem existe separada no site e usa a permissão de
// outra):
// - "controleinsumos" (rota do app) -> "controledeinsumos" (id no site)
// - "cobrancas" -> "pagamentos" (Cobranças e NFS-e são uma permissão só)
// - "gestaofinanceira" -> "financeiro" (mesma tela do Financeiro, view diferente)
// - "operacoes" -> "safra" (Operações usa a mesma permissão de Safra, sem dado próprio)
private fun permissionIdFor(nativeId: String): String = when (nativeId) {
    "controleinsumos" -> "controledeinsumos"
    "cobrancas" -> "pagamentos"
    "gestaofinanceira" -> "financeiro"
    "operacoes" -> "safra"
    "base-de-dados" -> "basededados"
    // Módulo de Orçamento usa a permissão de Financeiro (PERMISSION_ALIAS no
    // site) -- não ganhou toggle próprio em Acessos, ver
    // handoff-ocr-orcamento.md/actions.ts requireModule("orcamentos").
    "orcamentos" -> "financeiro"
    // Dossiê Bancário e Simulador "E se?" -- mesmo critério de "orcamentos"
    // acima: PERMISSION_ALIAS pra "financeiro" no site (lib/permissions.ts),
    // sem toggle próprio em Acessos.
    "dossie" -> "financeiro"
    "simulador" -> "financeiro"
    // Ajustar Físico x Fiscal e Prescrição/Taxa Variável -- pedido do
    // usuário pra virarem entradas próprias na barra (antes só um FAB/ícone
    // dentro de Estoque/FieldView). PERMISSION_ALIAS no site (lib/
    // permissions.ts) já resolve "reconciliacaoestoque"->"estoque" e
    // "prescricao"->"fieldview" -- sem este mapeamento aqui, o item ficaria
    // escondido pra QUALQUER conta não-dono (isAllowed() nunca bateria com
    // um id que o servidor nunca manda).
    "reconciliacaoestoque" -> "estoque"
    "prescricao" -> "fieldview"
    // "nfe" já é uma permissão própria de verdade no site (lib/
    // permissions.ts, não está no PERMISSION_ALIAS) -- nativeId bate com o
    // id do servidor sem precisar de mapeamento, cai no else abaixo.
    else -> nativeId
}

private fun isAllowed(allowedModules: Set<String>, nativeId: String): Boolean =
    allowedModules.contains("*") || allowedModules.contains(permissionIdFor(nativeId)) ||
        // v442 -- quem só tem alguns submódulos ("rh.folha") também vê o módulo.
        (com.bragro.mobile.ui.domain.Submodulos.MAPA.containsKey(nativeId) && allowedModules.any { it.startsWith("$nativeId.") })

// Resolução de cada aba pra renderização -- pedido do usuário (mockup do
// setor Estoque): quando uma aba-grupo (Produção/Sanidade/Monitoramento/
// Painéis/Registros/Relatórios/Compras/Faturamento) sobra com um único
// item visível depois do filtro de permissão (ex.: conta só com
// "controledeinsumos", sem "safra" -- a aba Painéis teria só "Controle de
// Insumos"), ela vira acesso direto com o ÍCONE/RÓTULO DO PRÓPRIO ITEM (não
// da categoria) -- sem dropdown de 1 linha só. Com 2+ itens, continua
// dropdown normal (ícone/rótulo da aba). "domainId" só é preenchido quando o
// item é um SectorTarget.Domain (usado pra destacar a aba selecionada);
// Special (DRE, Drone etc.) fica null, mesmo critério de antes.
private sealed class RenderTab {
    data class Direct(val id: String, val label: String, val icon: ImageVector, val domainId: String?, val onClick: () -> Unit) : RenderTab()
    data class Group(val tab: BottomTab) : RenderTab()
}

/** v293 (mockup v387c) -- setor com poucos módulos (até 3, ex.: Frota; Pecuária + Pastagem):
 * a barra de baixo some e os módulos viram botões com nome logo abaixo do slogan
 * (HomeScreen lê esta lista). */
data class BotaoSetor(val label: String, val icon: ImageVector, val domainId: String?, val onClick: () -> Unit)
object BotoesSetor { val itens = androidx.compose.runtime.mutableStateOf<List<BotaoSetor>>(emptyList()) }

@Composable
fun BRAgroBottomBar(
    currentDomainId: String?,
    // Módulos liberados pro usuário logado -- ver comentário de
    // permissionIdFor() acima. Vazio = nenhum módulo liberado (não deveria
    // acontecer em uso normal -- todo papel tem pelo menos "dashboard"),
    // mostra só a Início e mais nada.
    allowedModules: Set<String>,
    // Dono OU admin da organização -- mesma checagem do site (ver
    // layout.tsx: "isOwnerOrAdmin = role === OWNER || role === ADMIN",
    // estendida de "só OWNER" pra incluir ADMIN a pedido do usuário:
    // "implemente o cabeçalho do owner em admin... volte os módulos
    // completos... pra seus locais de origem"). Configurações/Base de Dados
    // viraram ícone no CABEÇALHO da Início pra quem NÃO é dono/admin (ver
    // showConfiguracoesIcon/showBaseDeDadosIcon em HomeScreen.kt, réplica do
    // ConfiguracoesMenu/BaseDeDadosMenu do site). Dono e admin agora TAMBÉM
    // acessam essas 2 telas + Acessos por um ícone de CABEÇALHO próprio (o
    // novo "Módulos" em HomeScreen.kt, exclusivo de canManage) -- não mais
    // pelo menu "Módulos" da barra inferior, que passa a ficar reservado só
    // pra "Acessos" de contas que não são dono/admin (ver menuSistemaLinks
    // abaixo).
    isOwner: Boolean,
    // Fonte da barra (OWNER_BOTTOM_TABS agrupado vs BOTTOM_TABS achatado) --
    // pedido do usuario ("replique a barra inferior [do dono] pra conta
    // admin"): ADMIN tambem recebe "*" em allowedModules igual OWNER (ver
    // allowedModuleIds() no site), entao precisa do MESMO tratamento
    // agrupado, senao os ~20+ modulos liberados viram uma fileira de abas
    // cortadas. Parametro separado de isOwner (que continua controlando so
    // onde Configuracoes/Base de Dados aparecem) -- default = isOwner pra
    // nao quebrar nenhuma outra chamada existente que ainda nao passe isso.
    useGroupedTabs: Boolean = isOwner,
    onNavigateDomain: (String) -> Unit,
    onOpenDre: () -> Unit,
    onOpenAnalises: () -> Unit,
    onOpenLivroCaixa: () -> Unit,
    onOpenDrone: () -> Unit,
    onOpenFieldview: () -> Unit,
    onOpenControleInsumos: () -> Unit,
    onOpenOperacoes: () -> Unit,
    onOpenOrcamento: () -> Unit,
    // Dossiê Bancário e Simulador "E se?" (Task #599/#600, paridade nativa
    // #615/#616) -- mesmo critério de onOpenDre/onOpenAnalises acima.
    onOpenDossie: () -> Unit,
    onOpenSimulador: () -> Unit,
    // Prescrição/Taxa Variável e Ajustar Físico x Fiscal ganham
    // entrada própria na barra (pedido do usuário) -- mesma tela/rota que
    // já existia como ícone/FAB dentro de FieldView/Estoque, sem duplicar
    // lógica; NF-e é módulo novo (Task #628, ausente por completo antes).
    onOpenPrescricao: () -> Unit,
    onOpenReconciliacaoEstoque: () -> Unit,
    onOpenNfe: () -> Unit,
    // Pivôs de Irrigação (Task #904-909) -- mesmo critério de
    // onOpenPrescricao/onOpenReconciliacaoEstoque acima.
    onOpenPivos: () -> Unit,
    onOpenSilos: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenBaseDeDados: () -> Unit,
    onOpenSeguranca: () -> Unit,
) {
    var openTabId by remember { mutableStateOf<String?>(null) }
    // Categoria expandida dentro do dropdown de setor aberto -- pedido do
    // usuário ("na barra inferior coloque os títulos como botões e dentro
    // dos botões as listas suspensas correspondente a cada categoria de
    // títulos"): cada "category" (Produção/Sanidade/... em Safra,
    // Registros/Relatórios/... em Financeiro) virou um botão clicável que
    // abre/fecha SÓ os itens dela (acordeão), em vez de aparecer tudo
    // sempre expandido com um texto de cabeçalho fixo. Só 1 categoria aberta
    // por vez (accordion simples) -- reseta pra fechada sempre que um setor
    // diferente é aberto (ver onClick do NavigationBarItem abaixo).
    var expandedCategory by remember { mutableStateOf<String?>(null) }
    // Cada aba só mostra os itens que o usuário tem acesso -- some a aba
    // inteira se sobrar zero itens (ou se o domínio de acesso direto,
    // Frota/Estoque, não estiver liberado). Recalculado a cada mudança de
    // allowedModules (ex.: dono reconfigurou o acesso e o app resincronizou).
    // Fonte da barra: dono e admin usam OWNER_BOTTOM_TABS (6 botões fixos,
    // Safra/Financeiro com dropdown agrupado por categoria) -- demais contas
    // continuam com BOTTOM_TABS achatado (pensado pra setor limitado).
    val sourceTabs = if (useGroupedTabs) OWNER_BOTTOM_TABS else BOTTOM_TABS
    val visibleTabs = remember(allowedModules, useGroupedTabs) {
        sourceTabs.mapNotNull { tab ->
            if (tab.directDomainId != null) {
                if (isAllowed(allowedModules, tab.directDomainId)) tab else null
            } else {
                val visibleItems = tab.items.filter { item ->
                    val id = when (item) {
                        is SectorTarget.Domain -> item.domainId
                        is SectorTarget.Special -> item.routeKey
                    }
                    isAllowed(allowedModules, id)
                }
                if (visibleItems.isEmpty()) null else tab.copy(items = visibleItems)
            }
        }
    }
    val visibleSistemaLinks = remember(allowedModules) {
        SISTEMA_LINKS.filter { isAllowed(allowedModules, it.path) }
    }
    // Dono/admin: os 3 links (Configurações/Base de Dados/Acessos) saem
    // TOTALMENTE do menu "Módulos" da barra inferior -- agora vivem no novo
    // ícone "Módulos" do CABEÇALHO da Início (ver HomeScreen.kt), pedido do
    // usuário ("coloque o botão inteiro módulos em cabeçalho... aplique isso
    // em owner e admin"). Lista vazia aqui faz o botão "Módulos" da barra
    // inferior sumir por completo pra essas contas (ver "if (menuSistemaLinks
    // .isNotEmpty())" mais abaixo), abrindo espaço pra "Pecuária" em
    // OWNER_BOTTOM_TABS. Demais contas (sem ícone de cabeçalho) continuam só
    // com "Acessos" aqui, como sempre foi.
    val menuSistemaLinks = remember(visibleSistemaLinks, isOwner) {
        if (isOwner) emptyList() else visibleSistemaLinks.filter { it.path == "seguranca" }
    }

    fun openSector(target: SectorTarget) {
        openTabId = null
        when (target) {
            is SectorTarget.Domain -> onNavigateDomain(target.domainId)
            is SectorTarget.Special -> when (target.routeKey) {
                "dre" -> onOpenDre()
                "analises" -> onOpenAnalises()
                "livrocaixa" -> onOpenLivroCaixa()
                "drone" -> onOpenDrone()
                "fieldview" -> onOpenFieldview()
                "controleinsumos" -> onOpenControleInsumos()
                "operacoes" -> onOpenOperacoes()
                "orcamentos" -> onOpenOrcamento()
                "dossie" -> onOpenDossie()
                "simulador" -> onOpenSimulador()
                "prescricao" -> onOpenPrescricao()
                "reconciliacaoestoque" -> onOpenReconciliacaoEstoque()
                "nfe" -> onOpenNfe()
                "pivos" -> onOpenPivos()
                "silos" -> onOpenSilos()
            }
        }
    }

    // Ver comentário completo em RenderTab (topo do arquivo). Resolve cada
    // BottomTab visível em Direct (toque único navega) ou Group (dropdown).
    // Pra dono/admin, os itens de Safra/Financeiro/Estoque/RH em
    // OWNER_BOTTOM_TABS nunca sobram com 1 item só (dono/admin sempre tem
    // "*"), então caem sempre em Group (dropdown) -- exatamente o pedido do
    // usuário de trazer de volta as listas suspensas nesses 4 botões, sem
    // precisar de nenhum caminho especial aqui.
    val renderTabs = remember(visibleTabs) {
        visibleTabs.map { tab ->
            when {
                tab.directDomainId != null ->
                    RenderTab.Direct(tab.id, tab.label, tab.icon, tab.directDomainId) { onNavigateDomain(tab.directDomainId) }
                tab.items.size == 1 -> {
                    val item = tab.items[0]
                    val domainId = (item as? SectorTarget.Domain)?.domainId
                    RenderTab.Direct(tab.id, sectorItemLabel(item), sectorItemIcon(item, tab.icon), domainId) { openSector(item) }
                }
                else -> RenderTab.Group(tab)
            }
        }
    }
    // Com 1-2 botões sobrando (setor bem enxuto -- ex.: só Frota, ou só RH +
    // Controle Interno), ícone e rótulo ficam lado a lado (HorizontalNavChip)
    // em vez de empilhados -- pedido do usuário em 3 mockups seguidos ("como
    // tem mais espaço coloque ícone e rótulo na mesma linha"). Com 3+ (o
    // padrão de antes), continua ícone-em-cima-do-rótulo via NavigationBarItem
    // normal -- layout compacto de sempre, sem essa mudança.
    val totalButtons = renderTabs.size
    // v293 (mockup v387c) -- poucos módulos: botões com nome abaixo do slogan, sem barra embaixo.
    val planos = renderTabs.flatMap { rt ->
        when (rt) {
            is RenderTab.Direct -> listOf(BotaoSetor(rt.label, rt.icon, rt.domainId, rt.onClick))
            is RenderTab.Group -> rt.tab.items.map { item ->
                BotaoSetor(sectorItemLabel(item), sectorItemIcon(item, rt.tab.icon), (item as? SectorTarget.Domain)?.domainId) { openSector(item) }
            }
        }
    }
    val poucos = !isOwner && planos.isNotEmpty() && planos.size <= 3
    androidx.compose.runtime.SideEffect { BotoesSetor.itens.value = if (poucos) planos else emptyList() }
    if (poucos) return

    // containerColor = "background" (não mais "surface") -- pedido do
    // usuário ("a cor da barra inferior seja verde também"). "surface"
    // passou a ser a cor dos Cards (ver Theme.kt, comentário no
    // LightColors/DarkColors: precisou virar um tom DIFERENTE do fundo pra
    // os blocos se destacarem sem borda), então a barra inferior teria
    // herdado essa cor mais clara/neutra dos Cards por engano se
    // continuasse presa a "surface". "background" é o verde forte de
    // verdade (o mesmo da tela toda) -- tonalElevation em 0.dp continua
    // zerado, sem somar nenhuma camada extra por cima.
    NavigationBar(containerColor = MaterialTheme.colorScheme.background, tonalElevation = 0.dp) {
        renderTabs.forEach { rt ->
            when (rt) {
                // Acesso direto (aba directDomainId de sempre -- Frota/
                // Estoque/RH/Controle Interno -- OU aba-grupo colapsada por
                // sobrar 1 item só, ver RenderTab acima).
                is RenderTab.Direct -> {
                    val selected = rt.domainId != null && rt.domainId == currentDomainId
                    if (totalButtons <= 2) {
                        // Ícone + rótulo na mesma linha, pedido do usuário em
                        // 3 mockups seguidos ("como tem mais espaço coloque
                        // ícone e rótulo na mesma linha"). 1 botão só (ex.:
                        // Frota sozinha) fica CENTRALIZADO em vez de esticado
                        // full-width feito o NavigationBarItem padrão faria;
                        // com 2 (ex.: RH + Controle Interno, ou Estoque +
                        // Controle de Insumos), cada um ocupa metade via
                        // weight(1f), igual às demais abas.
                        if (totalButtons == 1) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                HorizontalNavChip(icon = rt.icon, label = rt.label, selected = selected, onClick = rt.onClick)
                            }
                        } else {
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                HorizontalNavChip(icon = rt.icon, label = rt.label, selected = selected, onClick = rt.onClick)
                            }
                        }
                    } else {
                        // 3+ botões: layout compacto de sempre (ícone em
                        // cima do rótulo), sem essa mudança.
                        Box(modifier = Modifier.weight(1f)) {
                            this@NavigationBar.NavigationBarItem(
                                selected = selected,
                                onClick = rt.onClick,
                                icon = { com.bragro.mobile.ui.domain.IconeNegrito(rt.icon, contentDescription = rt.label, tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp) } /* v281 -- negrito */,
                                label = { Text(com.bragro.mobile.ui.domain.exibirTexto(rt.label), fontSize = 11.5.sp, lineHeight = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }, // v590 (mockup aprovado) -- nome embaixo do ícone
                                colors = BottomNavColors,
                            )
                        }
                    }
                }
                // Aba-grupo com 2+ itens visíveis -- dropdown normal.
                is RenderTab.Group -> {
                    val tab = rt.tab
                    val selected = tab.items.any { it is SectorTarget.Domain && it.domainId == currentDomainId }
                    // NavigationBarItem só existe como extensão de RowScope (o
                    // escopo que NavigationBar { } dá pro seu conteúdo) -- o Box
                    // aqui dentro (âncora do DropdownMenu) cria um escopo novo
                    // (BoxScope) que esconde esse receiver implícito, por isso o
                    // "this@NavigationBar." explícito abaixo. E o próprio
                    // NavigationBarItem aplica ".weight(1f)" NELE MESMO, internamente
                    // -- como agora ele é neto do Row (não filho direto, por causa
                    // do Box no meio), esse weight interno é ignorado e a aba fica
                    // "encolhida" (só a 1ª aba parecia sobrar espaço pra aparecer
                    // inteira). Corrige pondo o weight(1f) direto no Box, que
                    // continua sendo filho direto do Row.
                    Box(modifier = Modifier.weight(1f)) {
                        this@NavigationBar.NavigationBarItem(
                            selected = selected,
                            onClick = {
                                // Fecha se já estava aberto (toque de novo no
                                // mesmo botão), senão abre este e reseta o
                                // acordeão de categoria (ver comentário acima).
                                openTabId = if (openTabId == tab.id) null else tab.id
                                expandedCategory = null
                            },
                            icon = { com.bragro.mobile.ui.domain.IconeNegrito(tab.icon, contentDescription = tab.label, tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp) } /* v281 -- negrito */,
                            // maxLines/softWrap + labelSmall: rótulos como
                            // "Financeiro" quebravam em 2 linhas ou saíam cortados
                            // com o tamanho padrão -- pedido do usuário ("realoque
                            // os espaços pra escrever a palavra Financeiro completa
                            // em uma linha").
                            label = { Text(com.bragro.mobile.ui.domain.exibirTexto(tab.label), fontSize = 11.5.sp, lineHeight = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }, // v590 (mockup aprovado) -- nome embaixo do ícone
                            colors = BottomNavColors,
                        )
                        // Fundo do menu suspenso = MESMO verde forte da barra
                        // inferior/fundo do app -- pedido do usuário ("coloque
                        // nas listas suspensas... o mesmo verde do app"). O
                        // DropdownMenu do Material3 1.2.1 não expõe um parâmetro
                        // de cor direto (arriscado assumir uma API não conferida
                        // -- ver lição do bug ExposedDropdownMenu), então em vez
                        // disso sobrescrevemos "colorScheme.surface" (a cor que
                        // ele lê por dentro) só dentro deste escopo, via
                        // MaterialTheme(colorScheme = ...) -- API estável desde
                        // sempre no Material3, sem risco de incompatibilidade.
                        MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(surface = MaterialTheme.colorScheme.background, surfaceContainer = MaterialTheme.colorScheme.background, surfaceTint = androidx.compose.ui.graphics.Color.Transparent)) {
                        com.bragro.mobile.ui.theme.MenuSuspenso(expanded = openTabId == tab.id, onDismissRequest = { openTabId = null }, corFixa = com.bragro.mobile.ui.theme.corMenuBarra()) {
                            // Cada aba-grupo agora É a antiga categoria (ver
                            // comentário no topo de BOTTOM_TABS) -- os itens não
                            // carregam mais "category" nenhuma, então "groups"
                            // abaixo sempre produz um único grupo (category ==
                            // null) e cai direto na lista plana. O agrupamento
                            // por "category"/acordeão continua existindo pra não
                            // arriscar mexer no que já funciona, só que inerte
                            // por enquanto (nenhuma aba usa "category" hoje).
                            val groups = mutableListOf<Pair<String?, MutableList<SectorTarget>>>()
                            tab.items.forEach { item ->
                                val category = when (item) {
                                    is SectorTarget.Domain -> item.category
                                    is SectorTarget.Special -> item.category
                                }
                                val lastGroup = groups.lastOrNull()
                                if (lastGroup != null && lastGroup.first == category) lastGroup.second.add(item)
                                else groups.add(category to mutableListOf(item))
                            }
                            groups.forEachIndexed { index, (category, items) ->
                                if (category == null) {
                                    items.forEach { item -> SectorMenuItem(item, tab.icon, onClick = { openSector(item) }) }
                                } else {
                                    // v1.6.29 (mockup v132e) -- categorias como linhas do mesmo
                                    // cartão (sem bloco cinza próprio), separadas só por uma borda
                                    // na cor do fundo da barra de botões de baixo.
                                    if (index > 0) {
                                        androidx.compose.material3.HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
                                    }
                                    val expanded = expandedCategory == category
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { expandedCategory = if (expanded) null else category }
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                    ) {
                                        com.bragro.mobile.ui.domain.IconeNegrito(CATEGORY_ICONS[category] ?: tab.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 20.dp)
                                        androidx.compose.foundation.layout.Spacer(Modifier.width(12.dp))
                                        Text(
                                            category /* v273 -- sem caixa alta */,
                                            style = TAMANHO_MENU,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (expanded) {
                                        items.forEach { item -> SectorMenuItem(item, tab.icon, onClick = { openSector(item) }) }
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
        // Aba "Módulos" -- pro dono/admin agora fica sempre vazia (Configu-
        // rações/Base de Dados/Acessos migraram pro ícone de CABEÇALHO, ver
        // menuSistemaLinks acima), então o botão inteiro some da barra
        // inferior pra essas contas, sobrando o lugar pra "Pecuária" em
        // OWNER_BOTTOM_TABS. Demais contas continuam vendo aqui só "Acessos"
        // (quando tiverem a permissão) -- mesmo critério de filtragem das
        // demais abas: sobrar zero itens some o botão inteiro.
        if (menuSistemaLinks.isNotEmpty()) {
        Box(modifier = Modifier.weight(1f)) {
            this@NavigationBar.NavigationBarItem(
                selected = false,
                onClick = { openTabId = if (openTabId == "sistema") null else "sistema" },
                icon = { Icon(Icons.Outlined.GridView, contentDescription = "Módulos", modifier = Modifier.size(22.dp)) },
                label = { Text("Módulos", fontSize = 11.5.sp, lineHeight = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }, // v590 (mockup aprovado) -- nome embaixo do ícone
                colors = BottomNavColors,
            )
            // Mesmo critério do dropdown de setor acima: sobrescreve `surface`
            // com `background` pra pegar o verde forte, já que o container
            // padrão do DropdownMenu (Material3 1.2.1) lê `surface`, que
            // agora é o tom mais claro dos Cards (ver Theme.kt).
            MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(surface = MaterialTheme.colorScheme.background, surfaceContainer = MaterialTheme.colorScheme.background, surfaceTint = androidx.compose.ui.graphics.Color.Transparent)) {
            com.bragro.mobile.ui.theme.MenuSuspenso(expanded = openTabId == "sistema", onDismissRequest = { openTabId = null }, corFixa = com.bragro.mobile.ui.theme.corMenuBarra()) {
                menuSistemaLinks.forEach { link ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                link.label,
                                style = TAMANHO_MENU,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = { Icon(link.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) },
                        onClick = {
                            openTabId = null
                            when (link.path) {
                                "configuracoes" -> onOpenSettings()
                                "base-de-dados" -> onOpenBaseDeDados()
                                "seguranca" -> onOpenSeguranca()
                            }
                        },
                    )
                }
            }
            }
        }
        }
    }
}

// Botão de acesso direto com ícone e rótulo NA MESMA LINHA -- pedido do
// usuário em 3 mockups seguidos, sobre setores com pouca coisa na barra
// ("como tem mais espaço coloque ícone e rótulo na mesma linha"): usado só
// quando sobram 1-2 botões no total (ver totalButtons/RenderTab.Direct
// acima), nunca no caso normal de 3+ abas (que continua NavigationBarItem
// padrão, ícone em cima do rótulo). Reaproveita o mesmo esquema de cor
// preto/branco (onSurface) + pílula de fundo translúcida quando selecionado
// já usado no botão de categoria do dropdown (Row com .background(...,
// RoundedCornerShape) alguns parágrafos abaixo).
@Composable
private fun HorizontalNavChip(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val color = MaterialTheme.colorScheme.onSurface // v589 -- sem cinza
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(
                MaterialTheme.colorScheme.onSurface.copy(alpha = if (selected) 0.12f else 0f),
                RoundedCornerShape(10.dp),
            )
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(22.dp)) // v275 -- só ícone
    }
}

// Rótulo/ícone de um item de setor -- extraído pra ser reaproveitado tanto
// pelo SectorMenuItem (dentro de um dropdown) quanto pela resolução de
// RenderTab.Direct (quando uma aba-grupo sobra com um único item visível
// após o filtro de permissão, ver comentário em RenderTab mais abaixo).
private fun sectorItemLabel(item: SectorTarget): String = when (item) {
    is SectorTarget.Domain -> item.label
    is SectorTarget.Special -> item.label
}

private fun sectorItemIcon(item: SectorTarget, fallback: ImageVector): ImageVector = when (item) {
    is SectorTarget.Domain -> domainIcon(item.domainId)
    // Antes cada "Special" caía no ícone da aba pai (fallback) -- DRE e
    // Análises cruzadas ficavam iguais entre si e iguais ao item
    // "Financeiro"/"Registros" -- pedido do usuário ("troque icone dre
    // e icone analises cruzadas").
    is SectorTarget.Special -> when (item.routeKey) {
        "dre" -> Icons.Outlined.RequestQuote
        "analises" -> Icons.Outlined.CompareArrows
        "livrocaixa" -> Icons.AutoMirrored.Outlined.MenuBook
        "drone" -> com.bragro.mobile.ui.domain.IconesVazados.FlightTakeoff
        "fieldview" -> Icons.Outlined.Map
        "controleinsumos" -> Icons.Outlined.AccountTree
        "operacoes" -> Icons.Outlined.Timeline
        // Câmera -- reforça a leitura automática (OCR) que abre a tela, ver
        // handoff-ocr-orcamento.md.
        "orcamentos" -> Icons.Outlined.CameraAlt
        // Dossiê Bancário / Simulador "E se?" (Task #599/#600/#615/#616).
        "dossie" -> com.bragro.mobile.ui.domain.IconesVazados.AccountBalance
        "simulador" -> Icons.Outlined.Tune
        // Prescrição/Reconciliação (antes só ícone/FAB dentro de FieldView/
        // Estoque) e NF-e (módulo novo) -- mesmo critério de ícone próprio
        // já usado pelos itens acima.
        "prescricao" -> Icons.Outlined.GpsFixed
        "reconciliacaoestoque" -> com.bragro.mobile.ui.domain.IconeAjustarFisicoFiscal
        "nfe" -> Icons.Outlined.RequestPage
        // Pivôs de Irrigação (Task #904-909) -- mesmo critério acima.
        "pivos" -> Icons.Outlined.WaterDrop
        "silos" -> com.bragro.mobile.ui.domain.IconesVazados.Storage
        else -> fallback
    }
}

// Item de um dropdown de setor (rótulo + ícone) -- extraído do corpo de
// BRAgroBottomBar pra ser reaproveitado tanto por itens SEM categoria quanto
// pelos itens DENTRO de uma categoria expandida (ver comentário no botão de
// categoria acima). Mesmo cálculo de rótulo/ícone que já existia inline
// antes da reestruturação em acordeão.
/** v587 -- letra e ícone (20 dp) iguais em toda a lista de baixo: categorias e itens. */
private val TAMANHO_MENU = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)

@Composable
private fun SectorMenuItem(item: SectorTarget, tabIcon: ImageVector, onClick: () -> Unit) {
    val label = sectorItemLabel(item)
    val icon = sectorItemIcon(item, tabIcon)
    // Preto/branco (onSurface) em vez de verde -- pedido do usuário ("na
    // barra inferior dos botões, lista suspensa fontes módulos
    // preto/branco"), mesmo critério já aplicado aos blocos individuais
    // (MODULE_ICON_FG em ModuleIconRow.kt).
    DropdownMenuItem(
        // maxLines/ellipsis -- achado de auditoria: nomes de módulo mais
        // longos (ex. "Cotações de preços", "Planejamento de Safra")
        // sem proteção nenhuma contra quebra de linha dentro do menu
        // suspenso.
        text = {
            Text(
                label,
                style = TAMANHO_MENU, // v587 (mockup aprovado, item 13) -- mesma letra em todas as linhas
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingIcon = { com.bragro.mobile.ui.domain.IconeNegrito(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 20.dp) },
        onClick = onClick,
        // Indentação leve -- pedido do usuário ("dentro dos botões as
        // listas suspensas"): reforça visualmente que este item pertence à
        // categoria/botão logo acima, quando chamado de dentro de um bloco
        // expandido (itens sem categoria, ex. RH, ficam sem indent extra
        // porque o padding padrão do DropdownMenuItem já é o mesmo usado
        // antes da reestruturação).
        modifier = Modifier.padding(start = 8.dp),
    )
}

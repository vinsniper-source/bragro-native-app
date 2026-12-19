package com.bragro.mobile.ui.seguranca

import androidx.compose.material.icons.outlined.Edit

import androidx.compose.material.icons.outlined.Delete

import androidx.compose.material.icons.outlined.AddCircleOutline

import androidx.compose.material.icons.outlined.Key
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.outlined.Lock
import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Settings
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.repo.SecurityRepository
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

// CONTADOR -- pedido do usuario (gap analysis), 10ª exceção de schema.
// AGRICULTURA_FAMILIAR -- pedido do usuario ("crie um setor de agricultura
// familiar"), 11ª exceção de schema (ver ROLE_MODULES em lib/permissions.ts
// no site). Paridade: mesma lista de papeis de seguranca-client.tsx.
private val ROLES = listOf("ADMIN", "AGRONOMO", "FINANCEIRO", "CONTADOR", "AGRICULTURA_FAMILIAR", "RH", "OPERADOR", "CUSTOM")
private val MODULES = listOf(
    "financeiro" to "Financeiro", "pedidos" to "Pedidos", "cotacoesfornecedores" to "Cotações de preços", "estoque" to "Estoque",
    "safra" to "Atividades", "planejamentosafra" to "Planejamento de Safra", "colheita" to "Colheita",
    "romaneios" to "Romaneios", "contratos" to "Contratos", "inventario" to "Inventário (Ativos)",
    // Labels encurtados -- pedido do usuário (retirar "Recursos Humanos",
    // "e Doenças", "(EPI)", "(registro manual)", "(Serviços)").
    "frota" to "Frota", "rh" to "RH", "receituarios" to "Receituários",
    "pragas" to "Pragas", "controleinterno" to "Controle Interno",
    "clima" to "Clima", "caixainterno" to "Caixa Interno",
    "cobrancas" to "Cobranças", "nfse" to "NFS-e",
    // Adicionados junto com o papel AGRICULTURA_FAMILIAR -- faltavam na
    // checklist manual de módulos do app nativo (gap de paridade: existem no
    // site desde Pecuária/Pastagem/DRE/Livro Caixa, mas nunca tinham sido
    // adicionados aqui). Sem eles, um ADMIN usando o app não conseguia
    // marcar/desmarcar esses módulos manualmente pra nenhum membro.
    "pecuaria" to "Pecuária", "pastagem" to "Pastagem", "controledeinsumos" to "Controle de Insumos",
    "dre" to "DRE", "livrocaixa" to "Livro Caixa",
    // Pivôs de Irrigação (Task #904-909) -- permissão própria de verdade no
    // site (lib/permissions.ts), mesmo critério de pecuaria/dre/livrocaixa
    // acima (sem PERMISSION_ALIAS).
    "pivos" to "Pivôs de Irrigação",
    "silos" to "Silos",
)

// Paridade com o site (seguranca-client.tsx/INICIO_WIDGETS em
// lib/permissions.ts) -- BUG real de paridade encontrado (usuário: "há
// ainda campos que não estão selecionados, estão em bloco único"): o site
// já tinha essa categoria "Início (blocos do painel)" com um Checkbox
// PRÓPRIO por bloco (Filtros, Canvas, Estágio, Mural, Alertas, Monitor,
// Insights, KPIs, Clima, Câmbio, Cotações, Destaques -- ids "inicio.*",
// mesmo array modulosPermitidos, sem coluna nova no banco), mas o app só
// listava os módulos de topo -- os blocos da Início ficavam de fora da
// tela de Acessos por completo, sem nenhuma forma de restringir bloco a
// bloco pra um papel customizado. Mesmos ids/rótulos do site.
private val INICIO_WIDGETS = listOf(
    "inicio.filtros" to "Filtros (fazenda/safra/cultura) + Importar KML",
    "inicio.canvas" to "Fazendas (círculos do Canvas)",
    "inicio.estagio" to "Estágio da safra / janela",
    "inicio.sugestao" to "Sugestão adaptativa",
    "inicio.mural" to "Mural de Avisos",
    "inicio.alertas" to "Central de Alertas",
    "inicio.monitor" to "Monitor em tempo real",
    "inicio.insights" to "Insights proativos",
    // Antes 1 toggle só ("inicio.kpis"); site evoluiu pra 16 KPIs
    // individuais (2º/3º/4º por setor, Task #499-#502) -- pedido do usuário
    // ("replique o que ainda falta da plataforma no native... compare
    // plataforma com app"). "inicio.kpis" virou um id derivado
    // automaticamente no backend (so pra retrocompatibilidade), nao aparece
    // mais aqui -- mesmo criterio do checklist do site (ver comentario em
    // lib/permissions.ts, INICIO_WIDGETS).
    "inicio.kpi.financeiro" to "KPI: Em aberto (Financeiro)",
    "inicio.kpi.financeiro.vencendo" to "KPI: Contas vencendo em 7 dias",
    "inicio.kpi.financeiro.lancamentos" to "KPI: Registros financeiros no mês",
    "inicio.kpi.estoque" to "KPI: Itens no estoque",
    "inicio.kpi.estoque.critico" to "KPI: Itens abaixo do mínimo",
    "inicio.kpi.estoque.movimentacoes" to "KPI: Movimentações de estoque no mês",
    "inicio.kpi.rh" to "KPI: Colaboradores ativos",
    "inicio.kpi.rh.pendencias" to "KPI: Pendências de RH",
    "inicio.kpi.rh.admissoes" to "KPI: Admissões no mês",
    "inicio.kpi.frota" to "KPI: Veículos em manutenção (Frota)",
    "inicio.kpi.frota.custo" to "KPI: Custo da frota no mês",
    "inicio.kpi.frota.veiculos" to "KPI: Veículos/máquinas cadastrados",
    "inicio.kpi.frota.os" to "KPI: O.S. abertas no mês",
    "inicio.kpi.safra" to "KPI: Safras ativas",
    "inicio.kpi.safra.lancamentos" to "KPI: Registros de safra no mês",
    "inicio.kpi.safra.colheitas" to "KPI: Colheitas no mês",
    // KPIs de Pecuária (novo, pedido do usuário "crie kpis para pecuária") --
    // mesmo critério dos demais setores acima, ver comentário em
    // lib/permissions.ts (INICIO_WIDGETS) e HomeScreen.kt (KpiGrid).
    "inicio.kpi.pecuaria" to "KPI: Animais cadastrados (Pecuária)",
    "inicio.kpi.pecuaria.leite" to "KPI: Produção de leite no mês",
    "inicio.kpi.pecuaria.mortes" to "KPI: Mortes registradas no mês",
    "inicio.clima" to "Clima",
    "inicio.cambio" to "Câmbio (Dólar/Euro)",
    "inicio.cotacoes" to "Cotações agrícolas (Grão Direto)",
    "inicio.cotacoespecuaria" to "Cotações pecuária (CEPEA)",
    "inicio.destaques" to "Destaques",
    "inicio.destaque.custotalhao" to "Destaque: custo por talhão",
    // Indicador "barra segmentada por categoria" por setor -- adicionados no
    // site em lib/permissions.ts (Task #516/#519, "replique o que ainda
    // falta da plataforma no native"). Mesmos ids/rótulos.
    "inicio.breakdown.financeiro" to "Indicador: Gastos por categoria (Financeiro)",
    "inicio.breakdown.estoque" to "Indicador: Gastos por categoria (Estoque)",
    "inicio.breakdown.rh" to "Indicador: Gastos por categoria (RH)",
    "inicio.breakdown.safra" to "Indicador: Gastos por categoria (Safra)",
    "inicio.breakdown.frota" to "Indicador: Gastos por categoria (Frota)",
)

class SegurancaViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SecurityRepository(app)

    var data = mutableStateOf<JsonObject?>(null)
        private set
    var loading = mutableStateOf(false)
        private set
    var busy = mutableStateOf(false)
        private set
    var errorMessage = mutableStateOf<String?>(null)
        private set

    fun load() {
        loading.value = true
        viewModelScope.launch {
            val result = repo.run("get")
            loading.value = false
            result.onSuccess {
                data.value = it?.jsonObject
                // v452 (mockup v453 aprovado, item 5) -- fazendas para "Fazendas que pode ver".
                fazendasAcessos.value = it?.jsonObject?.get("fazendas")?.let { f ->
                    runCatching { (f as kotlinx.serialization.json.JsonArray).map { el -> val o = el.jsonObject; (o["id"]?.jsonPrimitive?.contentOrNull ?: "") to (o["name"]?.jsonPrimitive?.contentOrNull ?: "") } }.getOrNull()
                }.orEmpty()
            }.onFailure { errorMessage.value = it.message }
        }
    }

    fun invite(email: String, role: String, modulos: List<String>, modo: String, senha: String, onDone: (Boolean, String?) -> Unit) {
        busy.value = true
        viewModelScope.launch {
            val result = repo.run("invite", email = email, role = role, modulosPermitidos = modulos, modo = modo, senha = senha.ifEmpty { null })
            busy.value = false
            result.onSuccess { load(); onDone(true, null) }.onFailure { onDone(false, it.message) }
        }
    }

    // v134 -- administrador define uma senha nova para um membro.
    fun definirSenha(id: String, senha: String, onDone: (Boolean, String?) -> Unit) {
        busy.value = true
        viewModelScope.launch {
            val result = repo.run("set_password", membershipId = id, senha = senha)
            busy.value = false
            result.onSuccess { onDone(true, null) }.onFailure { onDone(false, it.message) }
        }
    }

    fun toggleMembership(id: String, ativo: Boolean) {
        busy.value = true
        viewModelScope.launch {
            val result = repo.run("toggle_membership", membershipId = id, ativo = ativo)
            busy.value = false
            result.onSuccess { load() }.onFailure { errorMessage.value = it.message }
        }
    }

    fun updateModules(id: String, role: String, modulos: List<String>) {
        busy.value = true
        viewModelScope.launch {
            val result = repo.run("update_membership_modules", membershipId = id, role = role, modulosPermitidos = modulos)
            busy.value = false
            result.onSuccess { load() }.onFailure { errorMessage.value = it.message }
        }
    }

    // Réplica mobile do "Personalizar Início" self-service (site: ícone na
    // própria linha do OWNER em seguranca-client.tsx, ver comentário em
    // update_my_inicio_widgets no api/mobile/security/route.ts). Self-
    // service de verdade: SEMPRE edita o próprio membership do usuário
    // logado (o backend usa getAuthContext(), não o membershipId enviado).
    fun updateMyInicioWidgets(widgets: List<String>, onDone: (Boolean, String?) -> Unit) {
        busy.value = true
        viewModelScope.launch {
            val result = repo.run("update_my_inicio_widgets", inicioWidgets = widgets)
            busy.value = false
            result.onSuccess { load(); onDone(true, null) }.onFailure { onDone(false, it.message) }
        }
    }
}

// Réplica 100% nativa de Acessos/Segurança (src/app/(app)/seguranca/) --
// mesmo pedido do usuário de tela fixa no app, sem redirecionar pro site.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SegurancaScreen(onBack: () -> Unit, viewModel: SegurancaViewModel = viewModel()) {
    LaunchedEffect(Unit) { viewModel.load() }
    val data by viewModel.data
    val loading by viewModel.loading
    val busy by viewModel.busy
    val error by viewModel.errorMessage

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        com.bragro.mobile.ui.domain.BackNavButton()
                    }
                },
                // Seta+título uma linha abaixo + fonte verde -- padrão global
                // (pedido do usuário, ver comentário em SettingsScreen.kt).
                title = { androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                    // v21 -- ícone verde do módulo ao lado do título.
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {

                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Acessos", color = MaterialTheme.colorScheme.onSurface, maxLines = 1) // v275 -- título curto
                    }
                
                    }
                } },
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) { Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        /* v275 (mockup v331) -- sem casinha na página inicial do módulo */
                        // v275 (mockup v330) -- "Novo usuário" vira ícone na linha do título.
                        com.bragro.mobile.ui.domain.NovoIconeTopo(androidx.compose.material.icons.Icons.Outlined.PersonAdd, "Novo usuário", onClick = { NovoUsuarioPedido.aberto = true }, mais = false)
                    } } },
            )
        },
    ) { padding ->
        if (loading && data == null) {
            Column(modifier = Modifier.fillMaxSize().padding(padding), verticalArrangement = Arrangement.Center) {
                Text("Carregando...", modifier = Modifier.padding(24.dp))
            }
            return@Scaffold
        }
        val memberships = data?.get("memberships")?.jsonArray
        val logs = data?.get("logs")?.jsonArray
        val devices = data?.get("devices")?.jsonArray
        val auditLogs = data?.get("auditLogs")?.jsonArray
        // Self-service "Personalizar Início" do próprio OWNER -- ver
        // comentário em cima de updateMyInicioWidgets() e no
        // api/mobile/security/route.ts (case "get").
        val currentUserId = data?.get("currentUserId")?.jsonPrimitive?.contentOrNull
        val currentInicioWidgets = data?.get("currentInicioWidgets")?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull } ?: emptyList()

        LazyColumn(
            contentPadding = PaddingValues(12.dp, padding.calculateTopPadding() + 4.dp, 12.dp, 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (error != null) {
                item(key = "error") { Text(error!!, color = MaterialTheme.colorScheme.error) }
            }
            item(key = "equipe") {
                EquipeCard(
                    memberships = memberships,
                    busy = busy,
                    currentUserId = currentUserId,
                    currentInicioWidgets = currentInicioWidgets,
                    onInvite = { email, role, modulos, modo, senha, onDone -> viewModel.invite(email, role, modulos, modo, senha, onDone) },
                    onDefinirSenha = { id, senha, onDone -> viewModel.definirSenha(id, senha, onDone) },
                    onToggle = { id, ativo -> viewModel.toggleMembership(id, ativo) },
                    onUpdateModules = { id, role, modulos -> viewModel.updateModules(id, role, modulos) },
                    onUpdateMyInicioWidgets = { widgets, onDone -> viewModel.updateMyInicioWidgets(widgets, onDone) },
                )
            }
            item(key = "acessos") { AccessLogsCard(logs) }
            item(key = "dispositivos") { DevicesCard(devices) }
            item(key = "auditoria") { AuditLogsCard(auditLogs) }
        }
    }
}


@Composable
private fun CollapsibleCard(title: String, initiallyOpen: Boolean = false, content: @Composable () -> Unit) {
    var open by remember { mutableStateOf(initiallyOpen) }
    com.bragro.mobile.ui.theme.FormBlockCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { open = !open },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                com.bragro.mobile.ui.domain.CantoL(open)
            }
            if (open) Column(modifier = Modifier.padding(top = 12.dp)) { content() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoleDropdown(selected: String, onSelect: (String) -> Unit) {
    SearchableDropdownField(
        value = selected,
        label = "Papel",
        options = remember { ROLES.map { it to it } },
        onSelect = onSelect,
        emptyOptionLabel = null,
    )
}

/** v452 (mockup v453 aprovado, item 5) -- fazendas da organização (id, nome). */
private val fazendasAcessos = androidx.compose.runtime.mutableStateOf<List<Pair<String, String>>>(emptyList())

@Composable
private fun ModulesChecklist(selected: List<String>, onChange: (List<String>) -> Unit) {
    Column {
        // v452 (mockup v453 aprovado, item 5) -- mesmas caixas da plataforma (v450).
        val fazendas by fazendasAcessos
        if (fazendas.isNotEmpty()) {
            Text(
                "Fazendas que pode ver (nenhuma marcada = todas)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 2.dp),
            )
            fazendas.forEach { (id, nome) -> ModuleToggleRow("fazenda:$id", nome, selected, onChange) }
        }
        Text(
            "Dados sensíveis",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
        )
        ModuleToggleRow("dados.sensiveis", "Ver CPF, conta bancária e Pix sem máscara", selected, onChange)
        Text(
            "Módulos",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
        )
        MODULES.forEach { (id, label) ->
            ModuleToggleRow(id, label, selected, onChange)
        }
        // Categoria "Início (blocos do painel)" -- ver comentário completo
        // acima de INICIO_WIDGETS. Mesmo padrão visual do site: um Switch
        // PRÓPRIO por bloco, em vez de um único toggle cobrindo a Início
        // inteira -- é exatamente essa granularidade que faltava aqui.
        Text(
            "Início (blocos do painel)",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
        )
        INICIO_WIDGETS.forEach { (id, label) ->
            ModuleToggleRow(id, label, selected, onChange)
        }
    }
}

// Réplica mobile do PersonalizarInicioMenu.tsx (site) -- diálogo self-service
// pro próprio OWNER escolher quais blocos da Início ele vê, reaproveitando a
// mesma lista INICIO_WIDGETS já usada no checklist de módulos de outros
// membros (mesmos ids/rótulos, mesma granularidade por bloco).
@Composable
private fun PersonalizarInicioDialog(
    initialWidgets: List<String>,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit,
) {
    var selected by remember { mutableStateOf(initialWidgets) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { com.bragro.mobile.ui.domain.TituloJanela("Personalizar Início", onFechar = onDismiss, fecharEnabled = !busy) { com.bragro.mobile.ui.domain.SalvarIcone(loading = busy, onClick = { onSave(selected) }) } },
        text = {
            Column {
                Text(
                    "Escolha os blocos do seu Início.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                // v51 -- a lista rola dentro da janela (antes ficava travada e
                // escondia os 8 últimos itens: RH, Frota e Safra).
                Column(
                    modifier = Modifier
                        .heightIn(max = 380.dp)
                        .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                ) {
                    INICIO_WIDGETS.forEach { (id, label) ->
                        ModuleToggleRow(id, label, selected) { selected = it }
                    }
                }
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun ModuleToggleRow(id: String, label: String, selected: List<String>, onChange: (List<String>) -> Unit) {
    val checked = selected.contains(id)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 1.dp)) {
        com.bragro.mobile.ui.domain.VistoCheck(
            checked = checked,
            onCheckedChange = { on -> onChange(if (on) selected + id else selected - id) },
        ) // v292 -- visto no lugar da chavinha
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun EquipeCard(
    memberships: kotlinx.serialization.json.JsonArray?,
    busy: Boolean,
    currentUserId: String?,
    currentInicioWidgets: List<String>,
    onInvite: (String, String, List<String>, String, String, (Boolean, String?) -> Unit) -> Unit,
    onDefinirSenha: (String, String, (Boolean, String?) -> Unit) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onUpdateModules: (String, String, List<String>) -> Unit,
    onUpdateMyInicioWidgets: (List<String>, (Boolean, String?) -> Unit) -> Unit,
) {
    var inviteEmail by remember { mutableStateOf("") }
    var inviteRole by remember { mutableStateOf("OPERADOR") }
    var inviteModules by remember { mutableStateOf(listOf<String>()) }
    var inviteError by remember { mutableStateOf<String?>(null) }
    var showInviteForm by remember { mutableStateOf(false) }
    if (NovoUsuarioPedido.aberto) { showInviteForm = true; NovoUsuarioPedido.aberto = false }
    var showPersonalizarInicio by remember { mutableStateOf(false) }
    // v134 -- "Criar com senha provisória" (padrão) ou convite por email.
    var inviteModo by remember { mutableStateOf("senha") }
    var inviteSenha by remember { mutableStateOf("") }
    var senhaPara by remember { mutableStateOf<Pair<String, String>?>(null) }
    val ctxToast = androidx.compose.ui.platform.LocalContext.current

    senhaPara?.let { (mid, memail) ->
        NovaSenhaDialog(
            email = memail,
            busy = busy,
            onDismiss = { senhaPara = null },
            onSave = { senha, setErro ->
                onDefinirSenha(mid, senha) { ok, err ->
                    if (ok) {
                        senhaPara = null
                        android.widget.Toast.makeText(ctxToast, "Senha definida. Troca no próximo login.", android.widget.Toast.LENGTH_LONG).show()
                    } else setErro(err ?: "Não foi possível definir a senha.")
                }
            },
        )
    }

    if (showPersonalizarInicio) {
        PersonalizarInicioDialog(
            initialWidgets = currentInicioWidgets,
            busy = busy,
            onDismiss = { showPersonalizarInicio = false },
            onSave = { widgets ->
                onUpdateMyInicioWidgets(widgets) { ok, _ -> if (ok) showPersonalizarInicio = false }
            },
        )
    }

    CollapsibleCard("Equipe (${memberships?.size ?: 0})", initiallyOpen = true) {
        memberships?.forEach { el ->
            val m = el.jsonObject
            val id = m["id"]?.jsonPrimitive?.contentOrNull ?: return@forEach
            // v51 -- key(id): cada linha fica presa ao próprio membro. Antes,
            // membros criados no mesmo instante voltavam do servidor em ordem
            // diferente a cada recarga e o toque caía no interruptor de outro
            // membro (ex.: desligar Frota desligava RH).
            androidx.compose.runtime.key(id) {
            val user = m["user"]?.jsonObject
            val email = user?.get("email")?.jsonPrimitive?.contentOrNull ?: ""
            val fullName = user?.get("fullName")?.jsonPrimitive?.contentOrNull
            val role = m["role"]?.jsonPrimitive?.contentOrNull ?: "OPERADOR"
            val ativo = m["ativo"]?.jsonPrimitive?.booleanOrNull ?: true
            val modulos = m["modulosPermitidos"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull } ?: emptyList()
            val membershipUserId = m["userId"]?.jsonPrimitive?.contentOrNull
            // Paridade com o site (seguranca-client.tsx: `m.role !== "OWNER"`
            // guarda o EditMemberDialog genérico): a própria linha do OWNER
            // não usa o form genérico de papel/módulos (não faz sentido
            // trocar o próprio papel de OWNER), só o ícone "Personalizar
            // Início" self-service abaixo -- ver comentário completo em
            // update_my_inicio_widgets (api/mobile/security/route.ts).
            val isOwnOwnerRow = role == "OWNER" && membershipUserId != null && membershipUserId == currentUserId
            var expanded by remember(id) { mutableStateOf(false) }
            var editRole by remember(id) { mutableStateOf(role) }
            var editModules by remember(id) { mutableStateOf(modulos) }

            com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = if (isOwnOwnerRow) Modifier else Modifier.clickable { expanded = !expanded },
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(fullName ?: email, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        // v473 (igual à plataforma v484) -- nome do papel personalizado ("papel:<nome>").
                        val papelNome = modulos.firstOrNull { it.startsWith("papel:") }?.removePrefix("papel:")?.takeIf { it.isNotBlank() }
                        Text("$email · ${papelNome ?: role.lowercase().replace("_", " ")}", style = MaterialTheme.typography.labelSmall) // v275 -- minúsculas
                    }
                    // Bug real encontrado 2026-08-17: este switch nao tinha a
                    // mesma trava do site (seguranca-client.tsx:
                    // "disabled={m.role === 'OWNER'}") -- um toque aqui
                    // desativou o proprio OWNER (unico membro da org) e o
                    // trancou de fora com "conta sem organizacao ativa".
                    // Guard tambem reforcado no servidor (actions.ts e
                    // api/mobile/security/route.ts) pra nao depender so do
                    // client.
                    // 2º bug real encontrado (usuário: "este botão de
                    // selecionar está ativo? parece que ele tá apagado"): o
                    // OWNER (único membro) É ativo (ativo=true, checked=true
                    // por padrão do backend), mas como o switch fica
                    // desabilitado pro próprio OWNER (trava acima), o
                    // Material3 aplicava as cores PADRÃO de "desabilitado"
                    // (cinza bem apagado, com a mesma opacidade baixa pra
                    // ligado OU desligado) -- um switch ativo e um inativo
                    // ficavam visualmente idênticos quando travados, dando a
                    // impressão de estar quebrado/apagado mesmo estando
                    // ligado de verdade. Cores explícitas pro estado
                    // desabilitado+ligado (verde da marca, só um pouco mais
                    // claro que o habilitado) resolvem -- o OWNER continua
                    // vendo claramente "isto está ativo", só não pode
                    // desativar a si mesmo.
                    // v292 (mockup v386) -- a chavinha virou visto: ✓ verde = ativo, ✓ cinza = desativado.
                    com.bragro.mobile.ui.domain.VistoCheck(
                        checked = ativo,
                        onCheckedChange = { onToggle(id, it) },
                        enabled = !busy && role != "OWNER",
                    )
                    if (isOwnOwnerRow) {
                        // v292 (mockup v386) -- chave e engrenagem saíram da linha do dono.
                    } else {
                        com.bragro.mobile.ui.domain.CantoL(expanded, onClick = { expanded = !expanded })
                    }
                }
                if (expanded && !isOwnOwnerRow) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        RoleDropdown(selected = editRole) { editRole = it }
                        Text("Módulos liberados", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 8.dp))
                        ModulesChecklist(selected = editModules) { editModules = it }
                        Row(modifier = Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(onClick = { onUpdateModules(id, editRole, editModules) }, enabled = !busy) {
                                Text("Salvar permissões")
                            }
                            if (role != "OWNER") {
                                Spacer(Modifier.width(8.dp))
                                androidx.compose.material3.OutlinedButton(border = null, onClick = { senhaPara = id to email }, enabled = !busy) { Text("Definir nova senha") }
                            }
                        }
                    }
                }
            } // key(id)
            }
        }

        Spacer(Modifier.height(8.dp))
        if (!showInviteForm) {
            // v275 -- o botão "Novo usuário" foi para a linha do título.
        } else {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                OutlinedTextField(value = inviteEmail, onValueChange = { inviteEmail = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true, colors = appFieldColors())
                RoleDropdown(selected = inviteRole) { inviteRole = it }
                Text("Como entregar o acesso", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 8.dp))
                listOf(
                    Triple("senha", "Criar com senha provisória", "Você define a senha; a pessoa troca no 1º login."),
                    Triple("convite", "Enviar convite por email", "A pessoa cria a senha pelo link (email real)."),
                ).forEach { (mid, titulo, dica) ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth().clickable { inviteModo = mid }.padding(vertical = 4.dp),
                    ) {
                        androidx.compose.material3.RadioButton(selected = inviteModo == mid, onClick = { inviteModo = mid })
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            Text(titulo, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(dica, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (inviteModo == "senha") {
                    OutlinedTextField(
                        value = inviteSenha, onValueChange = { inviteSenha = it }, label = { Text("Senha provisória") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true, colors = appFieldColors(),
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    )
                }
                Text("Módulos liberados", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 8.dp))
                ModulesChecklist(selected = inviteModules) { inviteModules = it }
                if (inviteError != null) Text(inviteError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                Row(modifier = Modifier.padding(top = 8.dp)) {
                    Button(
                        onClick = {
                            onInvite(inviteEmail.trim(), inviteRole, inviteModules, inviteModo, inviteSenha) { ok, err ->
                                if (ok) { showInviteForm = false; inviteEmail = ""; inviteSenha = ""; inviteModules = emptyList(); inviteError = null } else inviteError = err
                            }
                        },
                        enabled = !busy && inviteEmail.contains("@") && (inviteModo != "senha" || inviteSenha.length >= 8),
                    ) { Text(if (inviteModo == "senha") "Criar acesso" else "Enviar convite") }
                    Spacer(Modifier.width(8.dp))
                    androidx.compose.material3.OutlinedButton(border = null, onClick = { showInviteForm = false }) { Text("Cancelar") }
                }
            }
        }
        if (busy) CircularProgressIndicator(modifier = Modifier.padding(top = 8.dp))
    }
}

/** v134 -- administrador define uma senha nova para um membro. */
@Composable
private fun NovaSenhaDialog(email: String, busy: Boolean, onDismiss: () -> Unit, onSave: (String, (String) -> Unit) -> Unit) {
    var senha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { com.bragro.mobile.ui.domain.TituloJanela("Nova senha de $email", onFechar = onDismiss) { com.bragro.mobile.ui.domain.SalvarIcone(enabled = senha.length >= 8, loading = busy, onClick = { onSave(senha) { erro = it } }) } },
        text = {
            Column {
                OutlinedTextField(
                    value = senha, onValueChange = { senha = it; erro = null }, label = { Text("Senha provisória") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, colors = appFieldColors(),
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                )
                Text("Mín. 8 caracteres. Troca no próximo login.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (erro != null) Text(erro!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun AccessLogsCard(logs: kotlinx.serialization.json.JsonArray?) {
    CollapsibleCard("Últimos acessos (${logs?.size ?: 0})") {
        logs?.take(50)?.forEach { el ->
            val l = el.jsonObject
            val email = l["email"]?.jsonPrimitive?.contentOrNull ?: ""
            val success = l["success"]?.jsonPrimitive?.booleanOrNull ?: true
            val reason = l["reason"]?.jsonPrimitive?.contentOrNull
            val createdAt = l["createdAt"]?.jsonPrimitive?.contentOrNull
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                com.bragro.mobile.ui.theme.IconeBalao(if (success) "Acesso liberado." else "Acesso negado" + (reason?.let { ": $it" } ?: "."), Modifier.padding(end = 8.dp)) {
                    Icon(
                        if (success) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
                        contentDescription = null,
                        tint = if (success) MaterialTheme.colorScheme.primary else com.bragro.mobile.ui.domain.corAtencao(),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(email, style = MaterialTheme.typography.bodySmall)
                    Text(reason ?: formatIso(createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(formatIso(createdAt), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun DevicesCard(devices: kotlinx.serialization.json.JsonArray?) {
    CollapsibleCard("Dispositivos (${devices?.size ?: 0})") {
        devices?.forEach { el ->
            val d = el.jsonObject
            val deviceId = d["deviceId"]?.jsonPrimitive?.contentOrNull ?: ""
            val userAgent = d["userAgent"]?.jsonPrimitive?.contentOrNull ?: ""
            val lastSeenAt = d["lastSeenAt"]?.jsonPrimitive?.contentOrNull
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                // v1.6.14 (mockup v115, item 5) -- nome fácil do aparelho; o código técnico fica pequeno embaixo.
                Text(nomeAparelho(userAgent), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Text("$deviceId · $userAgent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Text("Visto pela última vez: ${formatIso(lastSeenAt)}", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun AuditLogsCard(auditLogs: kotlinx.serialization.json.JsonArray?) {
    CollapsibleCard("Histórico de alterações (${auditLogs?.size ?: 0})") {
        auditLogs?.take(100)?.forEach { el ->
            val a = el.jsonObject
            val userEmail = a["userEmail"]?.jsonPrimitive?.contentOrNull ?: ""
            val action = a["action"]?.jsonPrimitive?.contentOrNull ?: ""
            val domainId = a["domainId"]?.jsonPrimitive?.contentOrNull ?: ""
            val createdAt = a["createdAt"]?.jsonPrimitive?.contentOrNull
            // v491 (plataforma v535/v539) -- ação em ícone (＋ verde, lápis amarelo, lixeira laranja),
            // módulo com o nome em português ("Outros cadastros" quando não há tradução).
            Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                val (icAcao, corAcao, rotAcao) = when (action.uppercase()) {
                    "INSERT", "CREATE" -> Triple(androidx.compose.material.icons.Icons.Outlined.AddCircleOutline, com.bragro.mobile.ui.domain.corStatus(0), "Criou")
                    "DELETE" -> Triple(androidx.compose.material.icons.Icons.Outlined.Delete, com.bragro.mobile.ui.domain.corStatus(2), "Excluiu")
                    else -> Triple(androidx.compose.material.icons.Icons.Outlined.Edit, com.bragro.mobile.ui.domain.corStatus(1), "Alterou")
                }
                com.bragro.mobile.ui.theme.IconeBalao(rotAcao) {
                    androidx.compose.material3.Icon(icAcao, contentDescription = rotAcao, tint = corAcao, modifier = Modifier.padding(end = 8.dp).size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(nomeModuloHistorico(domainId), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(userEmail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(formatIso(createdAt), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

/** v134 -- usado pelo Painel do dono (ui/admin). */
fun formatIsoPublico(iso: String?): String = formatIso(iso)

private fun formatIso(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return try {
        val parser = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US)
        parser.timeZone = java.util.TimeZone.getTimeZone("UTC")
        val date = parser.parse(iso) ?: return iso
        val fmt = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale("pt", "BR"))
        fmt.format(date)
    } catch (e: Exception) {
        iso
    }
}

/** v1.6.14 -- traduz o "user agent" para um nome que a pessoa reconhece. */
private fun nomeAparelho(ua: String): String {
    val u = ua.lowercase()
    return when {
        u.startsWith("okhttp") || u.startsWith("bragro") -> "App BRAgro · Android"
        u.contains("iphone") || u.contains("ipad") -> "iPhone/iPad · navegador"
        u.contains("android") -> "Celular · Android · navegador"
        u.contains("windows") -> "Computador · Windows · " + when { u.contains("edg/") -> "Edge"; u.contains("firefox") -> "Firefox"; u.contains("chrome") -> "Chrome"; else -> "navegador" }
        u.contains("mac os") -> "Computador · Mac · " + when { u.contains("chrome") -> "Chrome"; u.contains("firefox") -> "Firefox"; else -> "Safari" }
        u.contains("linux") -> "Computador · Linux · navegador"
        ua.isBlank() -> "Aparelho desconhecido"
        else -> "Outro aparelho"
    }
}

/** v275 -- ponte entre o ícone "Novo usuário" do título e o formulário da equipe. */
private object NovoUsuarioPedido {
    var aberto by androidx.compose.runtime.mutableStateOf(false)
}


/** v491 (plataforma v535) -- nome em português do módulo/cadastro no Histórico. */
private val NOMES_HISTORICO = mapOf(
    "financeiro" to "Financeiro", "pedidos" to "Pedidos", "estoque" to "Estoque", "safra" to "Atividades",
    "planejamentosafra" to "Planejamento de Safra", "colheita" to "Colheita", "romaneios" to "Romaneios",
    "cotacoesfornecedores" to "Cotações de Fornecedores", "contratos" to "Contratos", "inventario" to "Inventário (Ativos)",
    "frota" to "Frota", "rh" to "RH", "receituarios" to "Receituários", "pragas" to "Pragas",
    "controleinterno" to "Controle Interno", "clima" to "Clima", "caixainterno" to "Caixa Interno",
    "cobrancas" to "Cobranças", "nfse" to "NFS-e", "pecuaria" to "Pecuária", "pastagem" to "Pastagem",
    "maodeobra" to "Mão de Obra", "pivos" to "Pivôs de Irrigação", "silos" to "Silos",
    "organization" to "Organização", "platformInvoice" to "Fatura da plataforma", "appRelease" to "Versão do app", "profile" to "Perfil",
    "membership" to "Acesso de membro", "accessLog" to "Acessos", "auditLog" to "Histórico", "recordLastEdit" to "Última edição",
    "notification" to "Notificação", "device" to "Aparelho", "farm" to "Fazenda", "lookupOption" to "Base de Dados (listas)",
    "lookupOptionExclusion" to "Base de Dados (itens removidos)", "notice" to "Aviso", "financeiroRecord" to "Financeiro", "pedido" to "Pedidos",
    "estoqueMovimento" to "Estoque", "safraRegistro" to "Atividades (Safra)", "romaneio" to "Romaneios", "cotacaoFornecedor" to "Cotações de Fornecedores",
    "contrato" to "Contratos", "inventarioItem" to "Inventário (Ativos)", "frotaRegistro" to "Frota", "rhColaborador" to "RH",
    "receituario" to "Receituários", "praga" to "Pragas", "climaRegistro" to "Clima", "caixaInternoRegistro" to "Caixa Interno",
    "pecuariaRegistro" to "Pecuária", "pastagemRegistro" to "Pastagem", "maoDeObraRegistro" to "Mão de Obra", "partner" to "Parceiro",
    "invoice" to "Nota fiscal", "invoiceItem" to "Item da nota fiscal", "orcamento" to "Orçamentos", "orcamentoItem" to "Item do orçamento",
    "cobranca" to "Cobranças", "droneRecord" to "Drone", "fieldBoundary" to "Contorno de talhão",
    "prescricaoTaxaVariavel" to "Prescrição / Taxa Variável", "providerIntegration" to "Prestadora", "pivo" to "Pivôs de Irrigação",
    "pivoTelemetriaLog" to "Leitura do pivô", "silo" to "Silos", "siloLeitura" to "Leitura do silo", "cotacaoCache" to "Cotações de mercado",
    "limiteAcesso" to "Limite de acesso", "securityEvent" to "Evento de segurança", "erroRegistro" to "Erro registrado",
    "climaDiario" to "Clima diário", "pushSubscription" to "Notificação no navegador", "user" to "Usuário", "invite" to "Convite",
    "certificado" to "Certificado digital", "lcdpr" to "Dados do produtor rural",
)

private fun nomeModuloHistorico(id: String): String =
    NOMES_HISTORICO[id] ?: NOMES_HISTORICO[id.replaceFirstChar { it.lowercase() }] ?: "Outros cadastros"

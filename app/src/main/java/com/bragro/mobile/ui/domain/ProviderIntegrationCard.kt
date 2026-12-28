package com.bragro.mobile.ui.domain

import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sync
import com.bragro.mobile.ui.theme.Button
import androidx.compose.material3.CircularProgressIndicator
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.size
import com.bragro.mobile.ui.theme.OutlinedButton
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.Surface
import com.bragro.mobile.ui.i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bragro.mobile.data.model.ProviderIntegrationDto
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors

/** "Ocupado com" -- espelha o `busy` (union "salvar"|"sync"|"desconectar"|
 * null) do ProviderIntegrationCard do site, só que tipado em vez de String
 * solta (evita erro de digitação, já que este enum só circula dentro do
 * Compose, nunca vai pra rede -- diferente do "action" do corpo HTTP). */
enum class IntegrationBusy { SALVANDO, SINCRONIZANDO, DESCONECTANDO }

/** Card "Acesso automático via prestadora de serviço" (Task #341/#54) --
 * réplica mobile do ProviderIntegrationCard do site (ver
 * components/domain/provider-integration-card.tsx), reaproveitando a mesma
 * UX: colapsável e fechado por padrão, dropdown de provedor + campo de
 * senha/token, botões Salvar/Desconectar, e "Testar sincronização" quando
 * já conectado (mesmo aviso de que a sincronização automática em si ainda
 * depende de aprovação de parceiro do fabricante -- ver mensagem que volta
 * em [onSync]). Compartilhado entre FieldviewScreen e DroneScreen: só muda
 * a lista de provedores e a descrição por módulo (ver chamadas em cada
 * tela). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ProviderIntegrationCard(
    providers: List<String>,
    descricao: String,
    // Título do card -- pedido do usuário ("coloque um titulo no bloco pra
    // diferenciar um do outro pq parece que está em duplicidade até abrir o
    // bloco"): FieldviewScreen.kt usa este card 2x seguidas (prestadora de
    // KML/máquinas e NDVI via satélite) com título idêntico antes disso,
    // só distinguíveis depois de expandir. Default mantém o texto genérico
    // original pras demais telas que não passam este parâmetro.
    titulo: String = "Acesso automático via prestadora de serviço",
    integration: ProviderIntegrationDto?,
    busy: IntegrationBusy?,
    syncMessage: String?,
    onSave: (provedor: String, apiKey: String) -> Unit,
    onDisconnect: () -> Unit,
    onSync: () -> Unit,
    modifier: Modifier = Modifier,
    // true quando o card é o ÚNICO conteúdo de um diálogo dedicado (ex.:
    // FAB "Bomba"/"Balança" em Frota/Romaneios, ver DomainListScreen.kt) --
    // não faz sentido abrir fechado se o usuário já tocou num botão
    // especificamente pra ver isto. FieldView/Drone não passam este
    // parâmetro (continuam fechados por padrão, mesmo comportamento de
    // sempre).
    initiallyOpen: Boolean = false,
    // false quando quem chama já envolve o card num container (ex.: o
    // AlertDialog de Bomba/Balança, ver ModuleProviderIntegrationCard.kt)
    // que tem seu próprio botão "Fechar" -- pedido do usuário ("tem dois
    // botões fechar"): antes o card SEMPRE desenhava seu "Fechar" interno
    // quando aberto, então dentro daquele AlertDialog apareciam dois
    // (o interno + o do AlertDialog). FieldView/Drone (embutidos direto na
    // tela, sem diálogo próprio) continuam com o padrão `true`.
    showCloseButton: Boolean = true,
) {
    // v278 (mockup v337) -- dentro de janela: título com ⓘ e ícones à direita.
    val janela = LocalJanelaIntegracao.current
    if (janela != null) {
        ConteudoJanelaIntegracao(janela, providers, descricao, titulo, integration, busy, syncMessage, onSave, onDisconnect, onSync)
        return
    }
    var open by remember { mutableStateOf(initiallyOpen) }
    var expanded by remember { mutableStateOf(false) }
    var provedor by remember(integration?.provedor) { mutableStateOf(integration?.provedor ?: "") }
    var apiKey by remember { mutableStateOf("") }
    // "conectado" = há credencial salva (inclui Pendente e Erro de credencial,
    // pra Testar conexão/Desconectar continuarem acessíveis).
    val conectado = integration?.status == "CONECTADO" || integration?.status == "ERRO"
    val situacao = integration?.situacao ?: when (integration?.status) {
        "CONECTADO" -> "CONECTADO"
        "ERRO" -> "ERRO_CREDENCIAL"
        else -> "NAO_CONECTADO"
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // Linha 1: só o título -- pedido do usuário ("a frase acesso
            // automático via prestadora de serviços" isolada). Agora tem a
            // largura TODA do card pra si (nada mais dividindo espaço),
            // então o basicMarquee() só entra em ação em telas realmente
            // estreitas -- mesmo bug de weight(1f) espremido já corrigido
            // antes (task #338), agora resolvido de raiz em vez de só
            // mitigado.
            Row(verticalAlignment = Alignment.Top) {
                Icon(com.bragro.mobile.ui.domain.IconesVazados.OfflineBolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 8.dp, top = 2.dp))
                // Sem letreiro e sem limite de linha aqui -- pedido do
                // usuário ("todas as frases estão incompletas, não use
                // letreiro, pode usar mais de uma linha mas complete toda a
                // linha"). basicMarquee()+maxLines=1 cortava a frase em telas
                // estreitas; agora ela simplesmente quebra em 2 linhas
                // normais quando não cabe numa só, sem perder texto.
                Text(
                    titulo,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
            }
            // Linha 2: status ("Não conectado"/"Conectado") ao lado da
            // setinha de recolher -- pedido do usuário. É esta linha
            // inteira que abre/fecha o card (clicável), não só a setinha.
            Row(
                modifier = Modifier.fillMaxWidth().clickable { open = !open },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (conectado) {
                    // Selo de status: Conectado (validado) / Pendente (salvo,
                    // ainda não validado) / Erro de credencial (recusado).
                    val (rotulo, corFundo, icone) = when (situacao) {
                        "CONECTADO" -> Triple("Conectado", MaterialTheme.colorScheme.primaryContainer, Icons.Outlined.CheckCircle)
                        "ERRO_CREDENCIAL" -> Triple("Erro de credencial", MaterialTheme.colorScheme.errorContainer, Icons.Outlined.Error)
                        else -> Triple("Pendente", MaterialTheme.colorScheme.tertiaryContainer, Icons.Outlined.Schedule)
                    }
                    Surface(
                        color = corFundo,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(icone, contentDescription = null, modifier = Modifier.height(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("$rotulo · ${integration?.provedor ?: ""}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                } else {
                    Text("Não conectado", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.weight(1f))
                IconButtonToggle(open) { open = !open }
            }
        }
        if (open) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Resumo das informações -- pedido do usuário ("abaixo
                // resuma as informações"): descrição de UMA linha só,
                // repassada por cada tela (FieldView/Drone/Frota/
                // Romaneios), já encurtada desde a varredura da task #398.
                // Sem maxLines/ellipsis aqui também -- mesmo pedido acima,
                // o resumo estava sendo cortado no meio da frase.
                Text(descricao, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                // Provedor, API Key, Salvar e Fechar agora EMPILHADOS (cada
                // um em sua própria linha, não mais lado a lado) -- pedido
                // do usuário ("abaixo coloque provedor... abaixo coloque
                // api key... abaixo coloque salvar... mais abaixo coloque
                // fechar"). Cada campo continua no seu FieldBlock individual
                // (task #438), só que agora ocupando a largura toda.
                FieldBlock(modifier = Modifier.fillMaxWidth()) {
                    SearchableDropdownField(
                        value = provedor,
                        label = "Provedor",
                        options = remember(providers) { providers.map { it to it } },
                        onSelect = { provedor = it }, onCreate = { provedor = it }, placeholder = "Escolher ou digitar a marca",
                        modifier = Modifier.fillMaxWidth(),
                        emptyOptionLabel = null,
                    )
                }

                FieldBlock(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = apiKey, onValueChange = { apiKey = it },
                        // v263 (mockup v262) -- cadeado ao lado da palavra Token.
                        label = { Row(verticalAlignment = Alignment.CenterVertically) { Text("API Key / Token"); Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 6.dp).size(14.dp)) } },
                        placeholder = { Text(if (integration?.apiKeyConfigurado == true) "•••• (salvo)" else "Cole a credencial") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = appFieldColors(),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // v263 (mockup v262) -- Salvar (verde) à direita.
                    // "Testar conexão" sempre visível ao lado de Salvar: com
                    // token digitado salva (o servidor testa ao salvar); sem
                    // token, testa a credencial já salva.
                    val digitado = provedor.isNotBlank() && apiKey.isNotBlank()
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        enabled = busy == null && (digitado || conectado),
                        onClick = { if (digitado) { onSave(provedor, apiKey.trim()); apiKey = "" } else onSync() },
                    ) {
                        if (busy == IntegrationBusy.SINCRONIZANDO || busy == IntegrationBusy.SALVANDO) {
                            CircularProgressIndicator(modifier = Modifier.height(16.dp))
                        } else {
                            Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.padding(end = 4.dp).size(16.dp))
                        }
                        Text("Testar conexão", maxLines = 1, softWrap = false, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        enabled = busy == null && provedor.isNotBlank() && apiKey.isNotBlank(),
                        onClick = { onSave(provedor, apiKey.trim()); apiKey = "" },
                    ) {
                        if (busy == IntegrationBusy.SALVANDO) CircularProgressIndicator(modifier = Modifier.height(18.dp)) else Text("Salvar")
                    }
                }
                if (conectado) {
                    OutlinedButton(enabled = busy == null, onClick = onDisconnect) {
                        if (busy == IntegrationBusy.DESCONECTANDO) CircularProgressIndicator(modifier = Modifier.height(18.dp)) else Text("Desconectar")
                    }
                }

                if (conectado) {
                    // Nota permanente (não só depois de clicar "Testar
                    // sincronização") -- pedido do usuário via auditoria
                    // ("deixar claro na UI que sync depende de parceria
                    // externa"): o site já mostra isso uma vez, num toast,
                    // logo após salvar a credencial (ver savedDescription em
                    // provider-integration-card.tsx) -- mas um toast some da
                    // tela; o app não tinha NENHUM aviso proativo, só a
                    // mensagem reativa (syncMessage) depois de tentar (que
                    // sempre falha, já que é um stub aguardando aprovação de
                    // parceiro -- ver comentário completo em
                    // provider-integration.ts). Com o texto fixo aqui, quem
                    // reabre a tela mais tarde (sem ter visto o toast) já
                    // entende que "conectado" não significa "sincronizando
                    // automaticamente" ainda.
                    // Aviso resumido -- pedido do usuário ("resuma os
                    // avisos"). O comportamento (sync automática ainda
                    // depende de aprovação de parceiro) continua o mesmo.
                    Text(
                        "Pendente = depende do fabricante.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        integration?.ultimaSincronizacaoEm?.let { "Última sincronização: ${formatIsoDateTime(it)}" }
                            ?: "Ainda não validada pelo provedor.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                syncMessage?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // Botão Fechar -- pedido do usuário ("mais abaixo coloque
                // fechar"): último elemento do card aberto, faz a mesma
                // coisa que tocar na setinha/linha de status (recolhe o
                // card), só que como ação explícita no fim do fluxo em vez
                // de só a setinha lá em cima. Só aparece quando
                // `showCloseButton` é true -- quando o card já está dentro
                // de um AlertDialog com seu próprio "Fechar" (Bomba/
                // Balança, ver ModuleProviderIntegrationCard.kt), esse
                // botão interno duplicava o do diálogo ("tem dois botões
                // fechar", pedido do usuário).
                if (showCloseButton) {
                    OutlinedButton(onClick = { open = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("Fechar")
                    }
                }
            }
        }
    }
}

/** v278 (mockup v337) -- regra das janelas: quem abre o card numa janela
 * fornece o título e o ✕; os botões viram ícones na linha do título e os
 * textos explicativos vão para o ⓘ. Com titulo nulo o card fica embutido
 * (ex.: conta de satélite dentro da janela do NDVI): linha própria com os
 * ícones, sem ✕. */
data class JanelaIntegracao(val titulo: String?, val onFechar: (() -> Unit)?)
val LocalJanelaIntegracao = androidx.compose.runtime.compositionLocalOf<JanelaIntegracao?> { null }

@Composable
private fun ConteudoJanelaIntegracao(
    janela: JanelaIntegracao,
    providers: List<String>,
    descricao: String,
    tituloCard: String,
    integration: ProviderIntegrationDto?,
    busy: IntegrationBusy?,
    syncMessage: String?,
    onSave: (provedor: String, apiKey: String) -> Unit,
    onDisconnect: () -> Unit,
    onSync: () -> Unit,
) {
    var provedor by remember(integration?.provedor) { mutableStateOf(integration?.provedor ?: "") }
    var apiKey by remember { mutableStateOf("") }
    val conectado = integration?.status == "CONECTADO" || integration?.status == "ERRO"
    val situacao = integration?.situacao ?: when (integration?.status) {
        "CONECTADO" -> "CONECTADO"
        "ERRO" -> "ERRO_CREDENCIAL"
        else -> "NAO_CONECTADO"
    }
    val digitado = provedor.isNotBlank() && apiKey.isNotBlank()
    val dica = if (conectado) "$descricao\nPendente = depende do fabricante." else descricao
    val acoes: @Composable () -> Unit = {
        androidx.compose.material3.IconButton(
            enabled = busy == null && (digitado || conectado),
            onClick = { if (digitado) { onSave(provedor, apiKey.trim()); apiKey = "" } else onSync() },
        ) {
            if (busy == IntegrationBusy.SINCRONIZANDO) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else com.bragro.mobile.ui.domain.IconeNegrito(Icons.Outlined.Sync, contentDescription = "Testar conexão", tint = androidx.compose.material3.LocalContentColor.current, size = 22.dp)
        }
        com.bragro.mobile.ui.domain.SalvarIcone(
            onClick = { onSave(provedor, apiKey.trim()); apiKey = "" },
            enabled = busy == null && digitado,
            loading = busy == IntegrationBusy.SALVANDO,
        )
        if (conectado) androidx.compose.material3.IconButton(enabled = busy == null, onClick = onDisconnect) {
            if (busy == IntegrationBusy.DESCONECTANDO) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else Icon(Icons.Outlined.LinkOff, contentDescription = "Desconectar", tint = com.bragro.mobile.ui.domain.corAtencao())
        }
    }
    // v587 (mockup aprovado, item 6) -- sem título próprio (Conta própria de satélite), tudo fica num bloco só.
    val envolver: @Composable (@Composable () -> Unit) -> Unit = { dentro -> if (janela.titulo == null) BlocoInterno(espaco = 16.dp) { dentro() } else Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) { dentro() } }
    envolver {
        if (janela.titulo != null) {
            androidx.compose.material3.ProvideTextStyle(MaterialTheme.typography.headlineSmall) {
                com.bragro.mobile.ui.domain.TituloJanela(janela.titulo, onFechar = janela.onFechar, dica = dica, acoes = acoes)
            }
        }
        // v580 (mockup aprovado, tela 16) -- situação da prestadora num bloco interno, com a nuvem à direita
        val (rotulo, cor) = when {
            !conectado -> "Não conectado" to com.bragro.mobile.ui.domain.corAtencao()
            situacao == "CONECTADO" -> "Conectado · ${integration?.provedor ?: ""}" to MaterialTheme.colorScheme.primary
            situacao == "ERRO_CREDENCIAL" -> "Erro de credencial · ${integration?.provedor ?: ""}" to com.bragro.mobile.ui.domain.corAtencao()
            else -> "Pendente · ${integration?.provedor ?: ""}" to MaterialTheme.colorScheme.onSurfaceVariant
        }
        val situacaoBloco: @Composable (@Composable () -> Unit) -> Unit = { dentro -> if (janela.titulo == null) Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { dentro() } else BlocoInterno(espaco = 4.dp) { dentro() } }
        situacaoBloco {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                IconeNegrito(IconesVazados.OfflineBolt, contentDescription = null, tint = cor, size = 18.dp)
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (janela.titulo != null) "Prestadora de serviço" else tituloCard, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f, fill = false))
                    if (janela.titulo == null) com.bragro.mobile.ui.theme.DicaInfo(dica)
                }
                if (janela.titulo == null) acoes()
                com.bragro.mobile.ui.theme.IconeBalao(rotulo) { IconeNegrito(if (conectado) Icons.Outlined.Cloud else Icons.Outlined.CloudOff, contentDescription = rotulo, tint = cor, size = 18.dp) }
            }
            Text(rotulo, style = MaterialTheme.typography.labelMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, color = cor)
        }
        SearchableDropdownField(
            value = provedor,
            label = "Provedor",
            options = remember(providers) { providers.map { it to it } },
            onSelect = { provedor = it }, onCreate = { provedor = it }, placeholder = "Escolher ou digitar a marca",
            modifier = Modifier.fillMaxWidth(),
            emptyOptionLabel = null,
        )
        OutlinedTextField(
            value = apiKey, onValueChange = { apiKey = it },
            label = { Row(verticalAlignment = Alignment.CenterVertically) { Text("API Key / Token"); Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 6.dp).size(14.dp)) } },
            placeholder = { Text(if (integration?.apiKeyConfigurado == true) "•••• (salvo)" else "Cole a credencial") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = appFieldColors(),
        )
        if (conectado) Text(
            integration?.ultimaSincronizacaoEm?.let { "Última sincronização: ${formatIsoDateTime(it)}" } ?: "Ainda não validada pelo provedor.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        syncMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun IconButtonToggle(open: Boolean, onClick: () -> Unit) {
    com.bragro.mobile.ui.domain.CantoL(open, onClick = onClick)
}

/** Bloco individual pra separar campos dentro do card de integração --
 * pedido do usuário ("crie blocos individuais separando dentro do bloco
 * inteiro"). Usa um tom (onSurface em scrim, não mais surfaceVariant) em
 * vez de borda, respeitando a regra do app de não ter bordas em lugar
 * nenhum (tasks anteriores "tire todas as bordas de todo app").
 * surfaceVariant -> onSurface.copy(alpha=0.12f): usuário reportou que o
 * bloco de Provedor/API Key (Drone/FieldView) continuava sem nenhuma
 * separação visível mesmo após reinstalar o app do zero -- surfaceVariant
 * calhava de ser igual/muito próximo do container do Card por trás,
 * exatamente o mesmo bug de raiz já corrigido em CotacaoMultiItemScreen.kt/
 * PedidoMultiItemScreen.kt/FinanceiroItensInline.kt (scrim sempre cria
 * contraste, não importa o fundo). */
@Composable
private fun FieldBlock(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    com.bragro.mobile.ui.theme.StandardFieldBlock(modifier = modifier, content = content)
}

/** "AAAA-MM-DDTHH:mm:ss..." (ISO, mesmo formato que Prisma/Next.js mandam)
 * -> "DD/MM/AAAA HH:mm", mesmo padrão pt-BR do resto do app (ver
 * isoDateOnlyDrone em DroneScreen.kt). String crua se o formato vier
 * inesperado, em vez de derrubar a tela. */
private fun formatIsoDateTime(iso: String): String {
    val m = Regex("^(\\d{4})-(\\d{2})-(\\d{2})T(\\d{2}):(\\d{2})").find(iso) ?: return iso
    val (y, mo, d, h, min) = m.destructured
    return "$d/$mo/$y $h:$min"
}

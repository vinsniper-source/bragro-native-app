package com.bragro.mobile.ui.analises

import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.automirrored.outlined.ViewList
import android.app.Application
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowDown
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowUp
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.GridOn
import com.bragro.mobile.ui.theme.Card
import com.bragro.mobile.ui.theme.SearchableDropdownField
import com.bragro.mobile.ui.theme.appFieldColors
import androidx.compose.material3.CircularProgressIndicator
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import com.bragro.mobile.ui.theme.TopoBarra as TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bragro.mobile.data.NetworkStatus
import com.bragro.mobile.data.model.ColumnConfig
import com.bragro.mobile.data.model.DomainConfig
import com.bragro.mobile.data.repo.AnalisesRepository
import com.bragro.mobile.ui.domain.BarSeries
import com.bragro.mobile.ui.domain.EqualWidthBlockRow
import com.bragro.mobile.ui.domain.FarmSelectorButton
import com.bragro.mobile.ui.domain.LabeledIconButton
import com.bragro.mobile.ui.domain.SimpleBarChart
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.outlined.BarChart
import com.bragro.mobile.ui.domain.defaultSeriesColor
import com.bragro.mobile.ui.domain.RecordTableHeader
import com.bragro.mobile.ui.domain.RecordTableRow
import com.bragro.mobile.ui.domain.exportXlsx
import com.bragro.mobile.ui.print.HtmlPrinter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

// Fase 2 do app nativo (Task #36): Analises cruzadas entre modulos,
// espelhando src/app/(app)/analises/analises-client.tsx no site (15
// cruzamentos: Planejado x Realizado x Pago, Custo/ha por fonte, Pedido x
// Recebimento, Consumo de Estoque, Clima x Produtividade, Pragas x
// Produtividade, Folha x Custo, Eficiencia de maquina etc.) -- via
// /api/mobile/analises, que reaproveita a MESMA getAnalisesCruzadas() do
// site. Renderizacao GENERICA (cada chave do JSON vira uma secao de
// cards com os campos brutos) em vez de modelar 15 formatos de linha
// diferentes em Kotlin -- mesmo principio do motor generico de
// lista/formulario ja usado nos 16 modulos (DomainListScreen/
// DomainFormScreen, guiados por DomainConfig em vez de 16 telas escritas
// a mao).
class AnalisesViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = AnalisesRepository(app)

    var analises = mutableStateOf<JsonObject?>(null)
        private set
    var safrasDisponiveis = mutableStateOf<List<String>>(emptyList())
        private set
    // Filtro de Cultura ao lado do de Safra -- pedido do usuário ("análises
    // coloque filtro cultura, dividindo a mesma linha com o filtro safra"),
    // mesmo padrão já usado no DRE (DreScreen.kt).
    var culturasDisponiveis = mutableStateOf<List<String>>(emptyList())
        private set
    var loading = mutableStateOf(false)
        private set
    var offline = mutableStateOf(false)
        private set
    var safra = mutableStateOf<String?>(null)
        private set
    var cultura = mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            repository.observeCached().collectLatest { entity ->
                if (entity != null) {
                    analises.value = repository.parse(entity)
                    safrasDisponiveis.value = repository.safras(entity)
                    culturasDisponiveis.value = repository.culturas(entity)
                }
            }
        }
        refresh()
    }

    fun setSafra(value: String?) {
        safra.value = value
        refresh()
    }

    fun setCultura(value: String?) {
        cultura.value = value
        refresh()
    }

    fun refresh() {
        if (loading.value) return
        loading.value = true
        viewModelScope.launch {
            val ok = repository.refresh(safra.value, cultura.value)
            offline.value = !ok
            loading.value = false
        }
    }
}

// Palavras que a quebra automática de camelCase (tituloSecao/tituloCampo
// abaixo) não consegue acertar sozinha -- ou porque a chave original em
// inglês/abreviação vira uma palavra errada em português ("Vs" == "versus",
// nunca deveria aparecer na tela -- pedido do usuário: "ainda há palavras
// em inglês"), ou porque o nome do campo em camelCase não carrega acento
// nenhum ("areaHa" não tem como virar "Área" sozinho -- pedido do usuário:
// "corrija toda a ortografia"). Comparação por palavra INTEIRA (não
// "contains"), já quebrada pelo regex abaixo, pra não bagunçar palavras que
// só COMEÇAM parecido (ex.: não trocar "Vspoderia" se existisse).
// Segunda varredura (pedido do usuário: "ainda há erros de ortografia ç,
// ainda falta moeda e porcentagem, ainda há palavras em inglês" -- os
// problemas PERSISTIAM mesmo após a 1ª rodada de TOKEN_FIXES, ver comentário
// original abaixo): mapeamento ampliado depois de conferir TODO campo
// retornado por getAnalisesCruzadas (lib/services/analises.ts) um por um.
// Achados novos: "farmName"/"noContrato" (campos em inglês/abreviação
// ambígua), "funcao"/"lancamentos*"/"talhao"/"ultimo"/"atras"/"eficiencia"/
// "maquina" (sem cedilha/acento -- a chave original em camelCase nunca teve
// esses caracteres, então a quebra automática sozinha nunca ia acertar),
// "chuvaTotalMm"/"volumeTransportadoTon" (unidades em maiúscula, mesmo
// padrão já corrigido pra "Ha"->"ha"/"Km"->"km"), e "diasPVenc"/
// "diasPVencer"/"valorR" (abreviações cruas tipo "P" e "R" que sobram da
// quebra de camelCase sem virar palavra nenhuma).
private val TOKEN_FIXES = mapOf(
    "Vs" to "x", "Ha" to "ha", "Area" to "Área", "Rh" to "RH", "Nf" to "NF",
    "Os" to "O.S.", "Pct" to "%", "Km" to "km", "Cnpj" to "CNPJ", "Cpf" to "CPF",
    "Cif" to "CIF", "Fob" to "FOB", "Kg" to "kg", "Ph" to "pH",
    "Farm" to "Fazenda", "Name" to "Nome", "Mm" to "mm", "Ton" to "ton",
    "Talhao" to "Talhão", "Funcao" to "Função", "Lancamentos" to "Registros",
    "Ultimo" to "Último", "Atras" to "Atrás", "No" to "Nº",
    "PVenc" to "para vencer", "PVencer" to "para vencer",
    "Eficiencia" to "Eficiência", "Maquina" to "Máquina",
    // Terceira varredura (pedido do usuário: "corrigir Ç", screenshot com
    // "Orcado" em Planejado x Realizado) -- mesma causa das rodadas
    // anteriores: a chave em camelCase (orcado, descricao, ocorrenciasPraga,
    // conciliacaoCaixaVsFinanceiro) nunca teve cedilha/til pra começo, então
    // a quebra automática sozinha não tinha como acertar. Conferido campo a
    // campo de novo contra getAnalisesCruzadas (lib/services/analises.ts)
    // pra não sobrar nenhum.
    "Orcado" to "Orçado", "Descricao" to "Descrição",
    "Ocorrencias" to "Ocorrências", "Conciliacao" to "Conciliação",
    // "R" sozinho (de "valorR", que a quebra de camelCase isola como
    // palavra própria já que não tem letra minúscula depois pra continuar
    // juntando) não vira palavra nenhuma em português -- descartado (ver
    // filtro de vazios em tituloSecao() abaixo) em vez de aparecer cru.
    "R" to "",
)

/** Rotulo de secao/campo mais legivel: "planejadoVsRealizado" -> "Planejado
 * x Realizado" (nao mais "Planejado Vs Realizado" -- "Vs" e a abreviacao em
 * INGLES de "versus", corrigido pra "x" via TOKEN_FIXES acima, mesmo
 * criterio usado pelas legendas do grafico no site, ver analises-client.tsx
 * "Planejado x Realizado"). So cosmetico -- nao muda a chave usada para nada
 * alem de exibicao. */
/** v580 -- nomes prontos das seções e dos campos (o resto continua montado pela chave). */
private val TITULOS_PRONTOS = mapOf(
    "planejadoVsRealizado" to "Planejado x Realizado",
    "custoHaPorFonte" to "Custo por hectare, por fonte",
    "realizadoSafra" to "Realizado Safra",
    "pagoFinanceiro" to "Pago Financeiro",
    "pagoEfetivo" to "Pago efetivo",
    "areaHa" to "Área",
    "financeiroDiretoHa" to "Financeiro direto/ha",
    "financeiroIndiretoHa" to "Financeiro indireto/ha",
    "frotaHa" to "Frota/ha",
    "safraHa" to "Safra/ha",
    "arrendamentoHa" to "Arrendamento/ha",
)

private fun tituloSecao(chave: String): String {
    TITULOS_PRONTOS[chave]?.let { return it }
    val comEspacos = chave.replace(Regex("([a-z0-9])([A-Z])"), "$1 $2")
    val palavras = comEspacos.split(" ").map { palavra ->
        val capitalizada = palavra.replaceFirstChar { it.uppercase() }
        TOKEN_FIXES[capitalizada] ?: capitalizada
    }
    // Filtra tokens que viraram vazio (ex.: "R" de "valorR", ver TOKEN_FIXES)
    // -- sem isso sobrava espaço duplo ("Valor  Contrato") ou espaço solto
    // no fim/começo do título.
    return palavras.filter { it.isNotBlank() }.joinToString(" ")
}

// Campos monetários conhecidos do backend (getAnalisesCruzadas, ver
// lib/services/analises.ts no site) -- comparação por "contains" pra pegar
// variações (custoHa, custoHaTotal, custoFonte, custoFazenda, etc.) sem
// precisar listar toda combinação. Pedido do usuário ("em análises coloque
// a moeda"): o renderizador genérico (ObjetoCard) só imprimia o número cru,
// sem "R$", diferente do site que já formata esses mesmos campos como
// moeda (ver analises-client.tsx).
// "margem" (margemPorSaca) e "conciliado" (conciliadoFinanceiro,
// saldoCaixaInterno já cai em "saldo") entraram na varredura -- pedido do
// usuário ("ainda falta moeda"): eram os 2 campos monetários de
// getAnalisesCruzadas (lib/services/analises.ts) que nenhuma palavra-chave
// da lista cobria, então continuavam imprimindo o número cru sem "R$".
private val CAMPOS_MOEDA = setOf(
    "valor", "custo", "gasto", "receita", "despesa", "bruto", "liquido",
    "preco", "pago", "orcado", "rateado", "saldo", "folhamensal", "base",
    "margem", "conciliado", "realizado", // v285 -- Realizado safra em R$
    // Custo por hectare de CustoHaFonteItem (bloco "Custo Ha Por Fonte") --
    // pedido do usuário ("ainda falta moeda"): esses 5 campos SÃO valores em
    // R$/ha, mas o nome não carrega nenhuma das palavras-chave acima
    // ("financeiroDiretoHa", não "custoFinanceiroHa"), então continuavam
    // imprimindo o número cru. Nome completo em minúsculo (não só
    // "financeiro"/"frota" soltos) pra não capturar por engano campos de
    // CONTAGEM que também têm essas palavras (ex.: "lancamentosFrota",
    // "lancamentosSafra" -- esses são quantidade de registros, não R$).
    "financeirodiretoha", "financeiroindiretoha", "frotaha", "safraha",
    "arrendamentoha",
)

private fun formatarMoedaBr(numero: Double): String =
    "R$ " + String.format(java.util.Locale("pt", "BR"), "%,.2f", numero)

/** Espelho de tituloSecao() só que pra nomes de CAMPO em vez de SEÇÃO --
 * pedido do usuário ("corrija toda a ortografia do módulo, há palavras que
 * são maiúsculas estão minúsculas e vice-versa"): antes o card genérico
 * (ObjetoCard) imprimia a chave crua do JSON ("custoHaTotal",
 * "percentualFolha") direto na tela; agora todo nome de campo passa por
 * aqui e sai formatado de forma consistente ("Custo Ha Total"), em vez de
 * uma mistura de camelCase cru com o resto da tela em Title Case normal. */
private fun tituloCampo(campo: String): String = tituloSecao(campo)

/** @param campo nome do campo no JSON -- usado só pra decidir formatação
 * (moeda/porcentagem), nunca alterado nem exibido por essa função. */
private fun valorParaTexto(campo: String, el: JsonElement): String = when (el) {
    is JsonNull -> "—"
    is JsonArray -> "${el.size} item(ns)"
    is JsonObject -> "${el.size} campo(s)"
    is JsonPrimitive -> {
        val texto = el.content
        if (texto.isBlank()) {
            "—"
        } else if (texto == "true" || texto == "false") {
            // Booleano cru ("pago", "ativo" etc. -- ver getAnalisesCruzadas
            // em lib/services/analises.ts) virando literalmente "true"/
            // "false" na tela -- pedido do usuário ("procure as palavras
            // true e false e substitua pelo nome que ela refere"). Análises
            // renderiza o JSON de forma genérica (ObjetoCard) e não passava
            // por nenhuma tradução Sim/Não, diferente do restante do app
            // (ver colType == "checkbox" em StatusStyle.kt).
            if (texto == "true") "Sim" else "Não"
        } else {
            val numero = texto.toDoubleOrNull()
            val campoMin = campo.lowercase()
            when {
                // "porcentagem" -- pedido do usuário: campos percentuais
                // (percentualFolha etc.) só mostravam o número cru (ex.:
                // "35.5"), sem "%", diferente do site (ver
                // analises-client.tsx: "...percentualFolha.toLocaleString
                // ("pt-BR")}%").
                numero != null && (campoMin.contains("percentual") || campoMin.contains("pct")) ->
                    "${String.format(java.util.Locale("pt", "BR"), "%.1f", numero)}%"
                numero != null && CAMPOS_MOEDA.any { campoMin.contains(it) } -> formatarMoedaBr(numero)
                numero != null && campoMin.startsWith("area") -> String.format(java.util.Locale("pt", "BR"), "%,.0f ha", numero)
                    numero != null && texto.contains('.') -> java.text.NumberFormat.getNumberInstance(java.util.Locale("pt", "BR")).apply { maximumFractionDigits = 2 }.format(numero)
                    numero != null -> texto
                else -> com.bragro.mobile.ui.domain.exibirTexto(texto) // v285 (mockup v359 item 3) -- sem caixa alta
            }
        }
    }
    else -> "—"
}

// Exportação CSV/PDF/Imprimir -- pedido do usuário ("construir CSV/PDF/
// Imprimir também" pra DRE/Análises). Análises não tem uma tabela única
// (é um JSON genérico com 15 cruzamentos diferentes, cada um com campos
// próprios -- ver comentário da AnalisesViewModel), então em vez de
// modelar 15 formatos de exportação diferentes, a exportação também é
// GENÉRICA: uma tabela "longa" (Seção / Item / Campo / Valor), uma linha
// por campo de cada card já mostrado na tela (mesmo texto de
// valorParaTexto usado no ObjetoCard) -- mesmo princípio da renderização.
private val ANALISES_EXPORT_COLUMNS = listOf(
    ColumnConfig(key = "secao", label = "Seção", type = "text"),
    ColumnConfig(key = "item", label = "Item", type = "text"),
    ColumnConfig(key = "campo", label = "Campo", type = "text"),
    ColumnConfig(key = "valor", label = "Valor", type = "text"),
)

private fun analisesExportConfig(): DomainConfig = DomainConfig(id = "analises", label = "Análises cruzadas", columns = ANALISES_EXPORT_COLUMNS)

private fun analisesExportRecords(data: JsonObject): List<Map<String, String?>> {
    val linhas = mutableListOf<Map<String, String?>>()
    data.entries.forEach { (chave, valor) ->
        val secao = tituloSecao(chave)
        when (valor) {
            is JsonArray -> valor.forEachIndexed { indice, item ->
                if (item is JsonObject) {
                    item.entries.forEach { (campo, v) ->
                        linhas.add(mapOf("secao" to secao, "item" to (indice + 1).toString(), "campo" to tituloCampo(campo), "valor" to valorParaTexto(campo, v)))
                    }
                }
            }
            is JsonObject -> valor.entries.forEach { (campo, v) ->
                linhas.add(mapOf("secao" to secao, "item" to "", "campo" to tituloCampo(campo), "valor" to valorParaTexto(campo, v)))
            }
            else -> linhas.add(mapOf("secao" to secao, "item" to "", "campo" to "", "valor" to valorParaTexto(chave, valor)))
        }
    }
    return linhas
}

// Espelho de ModuleBlockSpec/ModuleCategoryBlock (DomainListScreen.kt) --
// mesmo padrão de bloco com título + Card, duplicado aqui em vez de
// compartilhado pra não arriscar mexer nos módulos que já estão
// funcionando (mesma decisão já tomada nos outros arquivos).
private data class AnalisesBlockSpec(
    val title: String,
    val vertical: Boolean,
    val content: @Composable () -> Unit,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnalisesCategoryBlock(spec: AnalisesBlockSpec, modifier: Modifier = Modifier, fillHeight: Boolean = false) {
    Column(modifier = modifier) {
        Text(
            spec.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
        )
        Card(modifier = Modifier.fillMaxWidth().let { if (fillHeight) it.weight(1f) else it }) {
            if (spec.vertical) {
                Column(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(8.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) { spec.content() }
            } else {
                // EqualWidthBlockRow (ui/domain/ModuleIconRow.kt) -- achado
                // de auditoria: células de mesma largura, borda vertical
                // entre elas, numa linha só (ellipsis se não couber).
                EqualWidthBlockRow(modifier = Modifier.padding(8.dp)) { spec.content() }
            }
        }
    }
}

// Barra oval (pill) alternando entre categorias (Dados/Operações/Arquivos),
// mostrando só os ícones da categoria selecionada -- mesmo padrão de
// ModuleCategoryTabs (DomainListScreen.kt)/DreCategoryTabs (DreScreen.kt),
// duplicado aqui pelo mesmo motivo de AnalisesCategoryBlock (evitar mexer
// em código compartilhado entre os módulos).
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun AnalisesCategoryTabs(blocks: List<AnalisesBlockSpec>, modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf(0) }
    val safeSelected = selected.coerceIn(0, blocks.size - 1)
    // v467 (mockup v496 aprovado) -- um bloco por linha na metade; a lista abre ao lado.
    com.bragro.mobile.ui.domain.BarraCategoriasLista(blocks.map { it.title }, modifier) { i -> blocks[i].content() }
}

/** Campos que servem de nome do bloco interno, na ordem de preferência. */
private val CAMPOS_NOME = listOf("label", "farmName", "noContrato", "item", "origem", "setor", "frota", "local", "talhao", "colaborador", "nome", "categoria", "fazenda")

@Composable
private fun ObjetoCard(obj: JsonObject) {
    val nome = CAMPOS_NOME.firstOrNull { c -> (obj[c] as? JsonPrimitive)?.content?.isNotBlank() == true && obj[c] !is JsonNull }
    // v584 (mockup aprovado, item 5) -- comparado com o orçado: laranja acima, verde dentro.
    val orcado = obj.numOf("orcado")
    val comparados = setOf("realizado", "pago", "pagoFinanceiro", "pagoEfetivo")
    val gasto = comparados.maxOf { obj.numOf(it) }
    com.bragro.mobile.ui.domain.BlocoInterno(espaco = 8.dp) {
        if (nome != null) com.bragro.mobile.ui.domain.TituloBloco(com.bragro.mobile.ui.domain.exibirTexto(obj.strOf(nome), nome == "farmName"), tamanho = 13.5f) {
            if (orcado > 0 && gasto > 0) com.bragro.mobile.ui.domain.SituacaoTexto(if (gasto > orcado) "Acima do orçado" else "Dentro do orçado", if (gasto > orcado) 2 else 0, if (gasto > orcado) Icons.Outlined.WarningAmber else Icons.Outlined.CheckCircle)
        }
        val campos = obj.entries.filter { it.key != nome }.map { (c, v) -> c to v }
        val cores = if (orcado > 0) campos.filter { (c, _) -> c in comparados && obj.numOf(c) > 0 }.associate { (c, _) -> tituloCampo(c) to com.bragro.mobile.ui.domain.corStatus(if (obj.numOf(c) > orcado) 2 else 0) } else emptyMap()
        com.bragro.mobile.ui.domain.GradeValores(campos.map { (c, v) -> tituloCampo(c) to valorParaTexto(c, v) }, cor = { n, _ -> cores[n] ?: androidx.compose.ui.graphics.Color.Unspecified })
    }
}

@Composable
private fun SecaoAnalise(chave: String, valor: JsonElement) {
    // v580 (mockup aprovado, tela 4) -- um contorno só, itens em blocos internos; tocar no título recolhe.
    var aberto by androidx.compose.runtime.saveable.rememberSaveable(chave) { mutableStateOf(true) }
    com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            com.bragro.mobile.ui.domain.TituloBloco(tituloSecao(chave), Modifier.clickable { aberto = !aberto })
            if (aberto) when (valor) {
                is JsonArray -> {
                    if (valor.isEmpty()) Text("Sem dados.", style = MaterialTheme.typography.bodySmall)
                    else valor.forEach { item -> if (item is JsonObject) ObjetoCard(item) }
                }
                is JsonObject -> ObjetoCard(valor)
                else -> com.bragro.mobile.ui.domain.LinhaValor(tituloSecao(chave), valorParaTexto(chave, valor))
            }
        }
    }
}

// ---------------------------------------------------------------------
// Gráficos comparativos (Task #621, gap de auditoria): o app só mostrava
// os 15 cruzamentos de getAnalisesCruzadas() como cards de texto cru
// (JSON genérico, ver SecaoAnalise/ObjetoCard acima) -- o site
// (analises-client.tsx) sempre teve 13 gráficos de barra reais,
// organizados em 4 abas (Financeiro/Estoque & Operação/Agronômico/
// Pessoas). Réplica aqui com SimpleBarChart (mesma réplica leve de
// gráfico, sem lib nova, já usada em DreScreen e nos módulos) --
// ADITIVO: os cards de texto cru continuam existindo embaixo, isso só
// acrescenta a visualização que faltava. SimpleBarChart não suporta
// barra empilhada (stackId) nem eixo duplo (ComposedChart) -- os 3
// gráficos que usavam essas features no site (Custo/ha por Fazenda e RH
// x Atividade de campo = empilhados; Chuva/Praga x Produtividade = eixo
// duplo) aparecem aqui como séries lado a lado, mesma aproximação já
// aceita nos outros módulos que usam este componente.

private fun JsonObject.strOf(key: String): String {
    val el = this[key]
    if (el == null || el is JsonNull) return ""
    return (el as? JsonPrimitive)?.content ?: ""
}

private fun JsonObject.numOf(key: String): Double {
    val el = this[key]
    if (el == null || el is JsonNull) return 0.0
    return (el as? JsonPrimitive)?.content?.toDoubleOrNull() ?: 0.0
}

private fun JsonObject.numOrNullOf(key: String): Double? {
    val el = this[key]
    if (el == null || el is JsonNull) return null
    return (el as? JsonPrimitive)?.content?.toDoubleOrNull()
}

private fun JsonObject.arrOf(key: String): List<JsonObject> =
    (this[key] as? JsonArray)?.mapNotNull { it as? JsonObject } ?: emptyList()

/** Uma série pronta pra SimpleBarChart a partir de uma lista de linhas
 * (cada linha é um JsonObject do cruzamento) + a chave do campo. */
private fun serieDe(items: List<JsonObject>, label: String, key: String, cor: androidx.compose.ui.graphics.Color): BarSeries =
    BarSeries(label = label, values = items.map { it.numOf(key) }, color = cor)

@Composable
private fun MiniChart(titulo: String, descricao: String, items: List<JsonObject>, labelKey: String, series: List<BarSeries>, isMoney: Boolean) {
    com.bragro.mobile.ui.domain.BlocoGraficoBarras(
        titulo = titulo.ifBlank { descricao.take(40) },
        categorias = items.map { it.strOf(labelKey) },
        series = series.map { it.label to it.values },
        isMoney = isMoney,
    ) {
    Column(modifier = Modifier.fillMaxWidth()) {
        com.bragro.mobile.ui.domain.TituloGraficoComDica(titulo, descricao)
        Spacer(modifier = Modifier.height(6.dp))
        if (items.isEmpty()) {
            Text("Sem dados para este cruzamento.", style = MaterialTheme.typography.bodySmall)
        } else {
            SimpleBarChart(categories = items.map { it.strOf(labelKey) }, series = series, isMoney = isMoney)
        }
    }
    }
}

private data class CustoHaRow(
    val farmName: String,
    val financeiroDiretoHa: Double,
    val financeiroIndiretoHa: Double,
    val frotaHa: Double,
    val safraHa: Double,
    val arrendamentoHa: Double,
)

private fun custoHaRows(items: List<JsonObject>): List<CustoHaRow> = items.map {
    CustoHaRow(
        farmName = it.strOf("farmName"),
        financeiroDiretoHa = it.numOf("financeiroDiretoHa"),
        financeiroIndiretoHa = it.numOf("financeiroIndiretoHa"),
        frotaHa = it.numOf("frotaHa"),
        safraHa = it.numOf("safraHa"),
        arrendamentoHa = it.numOf("arrendamentoHa"),
    )
}

private enum class AnalisesAba(val titulo: String) {
    FINANCEIRO("Financeiro"), ESTOQUE("Estoque & Operação"), AGRONOMICO("Agronômico"), PESSOAS("Pessoas"),
}

/** Bloco "Gráficos" -- colapsável, fechado por padrão (mesmo padrão do
 * GraficosBlock do site e do resto da plataforma), com abas internas
 * espelhando as 4 do site. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun AnalisesGraficosBlock(data: JsonObject, naJanela: Boolean = false) {
    // naJanela: aberto pela barra Ações (Exibir > Gráficos), igual à plataforma.
    var open by remember { mutableStateOf(naJanela) }
    var aba by remember { mutableStateOf(AnalisesAba.FINANCEIRO) }
    // Alternar Custo/ha <-> Custo/saca no gráfico "Custo/ha por Fazenda" --
    // mesmo botão do site (UnidadeToggleButton), usando a Produtividade
    // média (sc/ha) já calculada em climaVsProdutividade (aba Agronômico).
    var unidadeCusto by remember { mutableStateOf("ha") }

    val planejadoVsRealizado = data.arrOf("planejadoVsRealizado")
    val custoHaPorFonte = custoHaRows(data.arrOf("custoHaPorFonte"))
    val contratoVsTransporte = data.arrOf("contratoVsTransporte")
    val margemPorSaca = data.arrOf("margemPorSaca")
    val margemPorTon = margemPorSaca.filter { it.numOrNullOf("custoPorTon") != null || it.numOrNullOf("receitaPorTon") != null }
    val conciliacaoCaixaVsFinanceiro = data.arrOf("conciliacaoCaixaVsFinanceiro")
    val pedidoVsRecebimento = data.arrOf("pedidoVsRecebimento")
    val consumoEstoquePorOrigem = data.arrOf("consumoEstoquePorOrigem")
    val itemConsumoVsSaldo = data.arrOf("itemConsumoVsSaldo")
    val eficienciaMaquina = data.arrOf("eficienciaMaquinaPorHectare").filter { it.numOrNullOf("custoPorHectare") != null }
    val climaVsProdutividade = data.arrOf("climaVsProdutividade")
    val pragaVsProdutividade = data.arrOf("pragaVsProdutividade")
    val rhVsAtividadeCampo = data.arrOf("rhVsAtividadeCampo")

    val produtividadePorFazenda = remember(climaVsProdutividade) {
        val m = mutableMapOf<String, Double>()
        climaVsProdutividade.forEach { c ->
            val prod = c.numOrNullOf("produtividadeMedia")
            if (prod != null && prod > 0) m[c.strOf("local").trim().lowercase()] = prod
        }
        m
    }
    val custoHaExibido = if (unidadeCusto == "ha") custoHaPorFonte else custoHaPorFonte.mapNotNull { f ->
        val prod = produtividadePorFazenda[f.farmName.trim().lowercase()] ?: return@mapNotNull null
        f.copy(
            financeiroDiretoHa = f.financeiroDiretoHa / prod,
            financeiroIndiretoHa = f.financeiroIndiretoHa / prod,
            frotaHa = f.frotaHa / prod,
            safraHa = f.safraHa / prod,
            arrendamentoHa = f.arrendamentoHa / prod,
        )
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column {
            if (!naJanela) Row(
                modifier = Modifier.fillMaxWidth().clickable { open = !open }.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Gráficos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                com.bragro.mobile.ui.domain.CantoL(open)
            }
            if (open) {
                Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
                    // v43 -- duas linhas com dois botões em cada: o nome de cada
                    // aba cabe inteiro, sem corte e sem letreiro.
                    // v272 (site v314) -- abas como traço verde.
                    com.bragro.mobile.ui.domain.TracoOpcoes(
                        opcoes = AnalisesAba.entries.map { it.name to it.titulo },
                        selecionado = aba.name,
                        onSelect = { n -> aba = AnalisesAba.valueOf(n) },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    when (aba) {
                        AnalisesAba.FINANCEIRO -> {
                            MiniChart(
                                "Planejado x Realizado x Pago",
                                "Orçado x Realizado x Pago.",
                                planejadoVsRealizado, "label",
                                listOf(
                                    serieDe(planejadoVsRealizado, "Orçado", "orcado", defaultSeriesColor(0)),
                                    serieDe(planejadoVsRealizado, "Realizado (Safra)", "realizadoSafra", defaultSeriesColor(1)),
                                    serieDe(planejadoVsRealizado, "Pago (Financeiro)", "pagoFinanceiro", defaultSeriesColor(2)),
                                ),
                                isMoney = true,
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            // v62 -- recolhido como os outros gráficos (abre ao tocar).
                            com.bragro.mobile.ui.domain.BlocoGraficoBarras(
                                titulo = "Custo por hectare, por fonte",
                                categorias = custoHaExibido.map { it.farmName },
                                series = listOf(
                                    "Financeiro direto" to custoHaExibido.map { it.financeiroDiretoHa },
                                    "Financeiro indireto" to custoHaExibido.map { it.financeiroIndiretoHa },
                                    "Frota" to custoHaExibido.map { it.frotaHa },
                                    "Safra" to custoHaExibido.map { it.safraHa },
                                    "Arrendamento" to custoHaExibido.map { it.arrendamentoHa },
                                ),
                                isMoney = true,
                            ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                com.bragro.mobile.ui.domain.TituloGraficoComDica("Custo por hectare, por fonte", "Origem do custo/ha por fazenda. Soma maior que o DRE, que só conta o Financeiro.")
                                Spacer(modifier = Modifier.height(4.dp))
                                // v271 (site v315/v316) -- traço verde, opções à esquerda.
                                com.bragro.mobile.ui.domain.TracoOpcoes(
                                    opcoes = listOf("ha" to "Por hectare (ha)", "sc" to "Por saca (sc)"),
                                    selecionado = unidadeCusto,
                                    onSelect = { unidadeCusto = it },
                                    modifier = Modifier.padding(bottom = 6.dp),
                                )
                                if (custoHaExibido.isEmpty()) {
                                    Text("Sem dados para este cruzamento.", style = MaterialTheme.typography.bodySmall)
                                } else {
                                    SimpleBarChart(
                                        categories = custoHaExibido.map { it.farmName },
                                        series = listOf(
                                            BarSeries("Financeiro direto", custoHaExibido.map { it.financeiroDiretoHa }, defaultSeriesColor(0)),
                                            BarSeries("Financeiro indireto", custoHaExibido.map { it.financeiroIndiretoHa }, defaultSeriesColor(1)),
                                            BarSeries("Frota", custoHaExibido.map { it.frotaHa }, defaultSeriesColor(2)),
                                            BarSeries("Safra", custoHaExibido.map { it.safraHa }, defaultSeriesColor(0)),
                                            BarSeries("Arrendamento", custoHaExibido.map { it.arrendamentoHa }, defaultSeriesColor(1)),
                                        ),
                                        isMoney = true,
                                    )
                                }
                            }
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            MiniChart(
                                "Contrato x Volume Transportado",
                                "Contratado x transportado, por contrato.",
                                contratoVsTransporte, "noContrato",
                                listOf(
                                    serieDe(contratoVsTransporte, "Volume contratado", "volumeContratado", defaultSeriesColor(0)),
                                    serieDe(contratoVsTransporte, "Transportado (ton)", "volumeTransportadoTon", defaultSeriesColor(1)),
                                ),
                                isMoney = false,
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            MiniChart(
                                "Margem por saca",
                                "Custo/saca x Receita/saca.",
                                margemPorSaca, "label",
                                listOf(
                                    serieDe(margemPorSaca, "Custo/saca", "custoPorSaca", defaultSeriesColor(2)),
                                    serieDe(margemPorSaca, "Receita/saca", "receitaPorSaca", defaultSeriesColor(0)),
                                    serieDe(margemPorSaca, "Margem/saca", "margemPorSaca", defaultSeriesColor(1)),
                                ),
                                isMoney = true,
                            )
                            if (margemPorTon.isNotEmpty()) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                                MiniChart(
                                    "Margem por tonelada",
                                    "Custo/ton x Receita/ton.",
                                    margemPorTon, "label",
                                    listOf(
                                        serieDe(margemPorTon, "Custo/ton", "custoPorTon", defaultSeriesColor(2)),
                                        serieDe(margemPorTon, "Receita/ton", "receitaPorTon", defaultSeriesColor(0)),
                                        serieDe(margemPorTon, "Margem/ton", "margemPorTon", defaultSeriesColor(1)),
                                    ),
                                    isMoney = true,
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            MiniChart(
                                "Conciliação: Caixa Interno x Financeiro",
                                "Caixa Interno x Financeiro conciliado.",
                                conciliacaoCaixaVsFinanceiro, "setor",
                                listOf(
                                    serieDe(conciliacaoCaixaVsFinanceiro, "Saldo Caixa Interno", "saldoCaixaInterno", defaultSeriesColor(1)),
                                    serieDe(conciliacaoCaixaVsFinanceiro, "Conciliado (Financeiro)", "conciliadoFinanceiro", defaultSeriesColor(0)),
                                ),
                                isMoney = true,
                            )
                        }
                        AnalisesAba.ESTOQUE -> {
                            MiniChart(
                                "Pedido x Recebimento em Estoque",
                                "Pedido/entregue x entrada em Estoque.",
                                pedidoVsRecebimento, "item",
                                listOf(
                                    serieDe(pedidoVsRecebimento, "Qtd Pedida", "qtdPedida", defaultSeriesColor(0)),
                                    serieDe(pedidoVsRecebimento, "Qtd Entregue", "qtdEntregue", defaultSeriesColor(1)),
                                    serieDe(pedidoVsRecebimento, "Entrada real (Estoque)", "entradaEstoque", defaultSeriesColor(2)),
                                ),
                                isMoney = false,
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            MiniChart(
                                "Consumo de Estoque por origem",
                                "Quem mais tira do estoque.",
                                consumoEstoquePorOrigem, "origem",
                                listOf(serieDe(consumoEstoquePorOrigem, "Quantidade consumida", "qtd", defaultSeriesColor(0))),
                                isMoney = false,
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            MiniChart(
                                "Item mais consumido x Saldo restante",
                                "Mais consumidos x saldo em Estoque.",
                                itemConsumoVsSaldo, "item",
                                listOf(
                                    serieDe(itemConsumoVsSaldo, "Consumido", "consumido", defaultSeriesColor(2)),
                                    serieDe(itemConsumoVsSaldo, "Saldo atual", "saldoAtual", defaultSeriesColor(1)),
                                ),
                                isMoney = false,
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            MiniChart(
                                "Eficiência de máquina (R$/ha)",
                                "Custo da máquina por hectare.",
                                eficienciaMaquina, "frota",
                                listOf(serieDe(eficienciaMaquina, "Custo/ha", "custoPorHectare", defaultSeriesColor(0))),
                                isMoney = true,
                            )
                        }
                        AnalisesAba.AGRONOMICO -> {
                            MiniChart(
                                "Chuva x Produtividade",
                                "Chuva (mm) x produtividade (sc/ha).",
                                climaVsProdutividade, "local",
                                listOf(
                                    serieDe(climaVsProdutividade, "Chuva (mm)", "chuvaTotalMm", defaultSeriesColor(2)),
                                    serieDe(climaVsProdutividade, "Produtividade (sc/ha)", "produtividadeMedia", defaultSeriesColor(1)),
                                ),
                                isMoney = false,
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            MiniChart(
                                "Ocorrências de Praga x Produtividade",
                                "Ocorrências de praga x produtividade, por talhão.",
                                pragaVsProdutividade, "talhao",
                                listOf(
                                    serieDe(pragaVsProdutividade, "Ocorrências de praga", "ocorrenciasPraga", defaultSeriesColor(0)),
                                    serieDe(pragaVsProdutividade, "Produtividade (sc/ha)", "produtividadeMedia", defaultSeriesColor(1)),
                                ),
                                isMoney = false,
                            )
                        }
                        AnalisesAba.PESSOAS -> {
                            MiniChart(
                                "RH x Atividade de campo",
                                "Colaboradores x registros com o mesmo nome.",
                                rhVsAtividadeCampo, "colaborador",
                                listOf(
                                    serieDe(rhVsAtividadeCampo, "Safra", "lancamentosSafra", defaultSeriesColor(1)),
                                    serieDe(rhVsAtividadeCampo, "Frota", "lancamentosFrota", defaultSeriesColor(2)),
                                    serieDe(rhVsAtividadeCampo, "Controle Interno", "lancamentosControleInterno", defaultSeriesColor(0)),
                                ),
                                isMoney = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterDropdown(label: String, value: String?, options: List<String>, onSelect: (String?) -> Unit) {
    SearchableDropdownField(
        value = value ?: "",
        label = label,
        options = remember(options) { listOf("" to "Todas") + options.map { it to it } },
        onSelect = { picked -> onSelect(picked.ifEmpty { null }) },
        emptyOptionLabel = null,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalisesScreen(onBack: () -> Unit, viewModel: AnalisesViewModel = viewModel()) {
    val ordem = com.bragro.mobile.ui.domain.rememberOrdem("analises") // v582
    val analises by viewModel.analises
    val safrasDisponiveis by viewModel.safrasDisponiveis
    val culturasDisponiveis by viewModel.culturasDisponiveis
    val loading by viewModel.loading
    val offline by viewModel.offline
    val safra by viewModel.safra
    val cultura by viewModel.cultura
    val context = LocalContext.current
    // Filtros Safra/Cultura viram ícone (Filtro), mesmo padrão dos outros
    // módulos -- pedido do usuário ("dre, análises... transforme os
    // filtros em ícone").
    var filtrosOpen by remember { mutableStateOf(false) }
    // Recolher/expandir as seções de análise de uma vez -- pedido do usuário
    // ("insira o ícone recolher/expandir os blocos em dre e análises"),
    // mesmo padrão do allExpanded já usado nas listas de registros
    // (DomainListScreen/FinanceiroScreen) e agora também no DRE. Começa
    // FECHADO -- pedido do usuário ("sempre aparecer a tela vazia, só
    // expandir quando clicar no ícone").
    var contentExpanded by remember { mutableStateOf(true) } // v471 (mockup v502, a) -- registros já aparecem
    var graficosOpen by remember { mutableStateOf(false) }
    // Tabela/Coluna -- mesmo botão único (achado de auditoria, pedido do
    // usuário: "coloque em todos os módulos"). Análises não tem um registro
    // único por trás (é um JSON genérico com 15 cruzamentos diferentes), a
    // tabela reaproveita a mesma exportação "longa" (Seção/Item/Campo/
    // Valor) já usada em Excel/PDF/Imprimir, sem coluna de ações.
    var tableView by remember { mutableStateOf(false) }
    val tableHScroll = remember { androidx.compose.foundation.ScrollState(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Column {
                        com.bragro.mobile.ui.domain.BackNavButton()
                    }
                },
                title = { androidx.compose.material3.ProvideTextStyle(androidx.compose.material3.LocalTextStyle.current.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                    // v21 -- ícone verde do módulo ao lado do título.
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {

                    Column {
                        Text("Análises cruzadas", color = MaterialTheme.colorScheme.onSurface)
                    }
                
                    }
                } },
                // Nuvem/Imprimir no canto superior direito -- mesmo padrão
                // já aplicado em todos os outros módulos (inclusive DRE
                // acima), pedido do usuário ("aplique o mesmo padrão... da
                // aba registros").
                actions = { com.bragro.mobile.ui.domain.IconesTopo(this) {
                    Column {
                        /* v275 (mockup v331) -- sem casinha na página inicial do módulo */
                    }
                } },
            )
        },
    ) { padding ->
        val data = analises
        val temRegistros = data != null && data.entries.isNotEmpty()
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 26.dp), /* v469 -- margens padrão */
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!com.bragro.mobile.ui.domain.MONITORAMENTO_DESLIGADO && data != null) item(key = "painel") {
                val pvr = data.arrOf("planejadoVsRealizado")
                val orcado = pvr.sumOf { it.numOf("orcado") }
                val realizado = pvr.sumOf { it.numOf("realizadoSafra") }
                val pago = pvr.sumOf { it.numOf("pagoFinanceiro") }
                val margens = data.arrOf("margemPorSaca").mapNotNull { it.numOrNullOf("margemPorSaca") }
                val prods = data.arrOf("climaVsProdutividade").mapNotNull { it.numOrNullOf("produtividadeMedia")?.takeIf { v -> v > 0 } }
                val pctReal = if (orcado > 0) Math.round(realizado / orcado * 1000) / 10.0 else 0.0
                com.bragro.mobile.ui.domain.PainelMonitoramento(
                    com.bragro.mobile.ui.domain.PainelModulo(
                        titulo = "Análises cruzadas" + (safra?.let { " · Safra $it" } ?: ""),
                        subtitulo = "${data.entries.size} cruzamentos" + (cultura?.let { " · $it" } ?: ""),
                        kpis = listOf(
                            com.bragro.mobile.ui.domain.PainelKpi("Orçado", orcado, "moeda", null, "planejamento", "Gráficos"),
                            com.bragro.mobile.ui.domain.PainelKpi("Realizado", realizado, "moeda", null, "safra", "Gráficos", tom = if (orcado > 0 && realizado > orcado) "acima" else null),
                            com.bragro.mobile.ui.domain.PainelKpi("Pago", pago, "moeda", null, "financeiro", "Gráficos", tom = if (orcado > 0 && pago > 0) (if (pago > orcado) "acima" else "abaixo") else null),
                            com.bragro.mobile.ui.domain.PainelKpi("Margem/saca", if (margens.isEmpty()) 0.0 else margens.average(), "moeda", null, "média", "Gráficos"),
                            com.bragro.mobile.ui.domain.PainelKpi("Produtividade", if (prods.isEmpty()) 0.0 else Math.round(prods.average() * 10) / 10.0, "numero", "sc/ha", "média", "Gráficos"),
                        ),
                        barras = listOf(com.bragro.mobile.ui.domain.PainelBarra("Realizado x orçado", pctReal, "do orçado")),
                    ),
                    onKpi = { graficosOpen = true },
                )
            }
            item(key = "analises-icon-row") { com.bragro.mobile.ui.domain.BlocoComFaixa("Ações") { Column(modifier = Modifier.fillMaxWidth()) {
                val dadosBlock = AnalisesBlockSpec("Dados", vertical = false) {
                    // Gráficos saíram do meio da tela -- agora abrem numa
                    // janela por aqui (padrão da plataforma).
                    if (temRegistros) {
                        LabeledIconButton(
                            icon = com.bragro.mobile.ui.domain.IconeGraficos,
                            label = "Gráficos",
                            onClick = { graficosOpen = true },
                        )
                    }
                    LabeledIconButton(
                        icon = com.bragro.mobile.ui.domain.IconesVazados.FilterAlt,
                        label = "Filtros",
                        // Sem tint proprio -- herda onSurface (preto/branco),
                        // pedido do usuario ("tire o fundo verde de todos os
                        // blocos individuais").
                        onClick = { filtrosOpen = !filtrosOpen },
                    )
                    // Ícone de recolher/expandir movido pra dentro de Dados,
                    // junto do Filtro -- mesmo ajuste do DRE (DreScreen.kt),
                    // pedido do usuário ("no módulo análises aplique
                    // exatamente o que aplicou em dre").
                    if (temRegistros) {
                        LabeledIconButton(
                            icon = com.bragro.mobile.ui.domain.IconesVazados.ViewList,
                            label = "Registros",
                            active = contentExpanded,
                            onClick = { contentExpanded = !contentExpanded },
                        )
                        LabeledIconButton(
                            // v273 -- volta o ícone único alternando Bloco/Tabela.
                            icon = if (tableView) Icons.Outlined.ViewAgenda else com.bragro.mobile.ui.domain.IconesVazados.TableChart,
                            label = if (tableView) "Bloco" else "Tabela",
                            onClick = { tableView = !tableView },
                        )
                    }
                }
                val operacoesBlock = AnalisesBlockSpec("Operações", vertical = false) {
                    LabeledIconButton(
                        icon = Icons.Outlined.Refresh,
                        label = "Atualizar",
                        loading = loading,
                        onClick = { viewModel.refresh() },
                    )
                    com.bragro.mobile.ui.domain.SincronizarButton()
                }
                val arquivosBlock = AnalisesBlockSpec("Arquivos", vertical = false) {
                    // v215 -- Imprimir/PDF/Excel num só "Exportar" com lista.
                    com.bragro.mobile.ui.domain.ExportarMenu {
                    LabeledIconButton(icon = com.bragro.mobile.ui.domain.IconesVazados.Print, label = "Imprimir", onClick = { if (analises != null && analises!!.entries.isNotEmpty()) HtmlPrinter.printList(context, analisesExportConfig(), analisesExportRecords(analises!!)) })
                    if (temRegistros) {
                        LabeledIconButton(
                            icon = Icons.Outlined.GridOn,
                            label = "Excel",
                            onClick = { exportXlsx(context, "Análises cruzadas", ANALISES_EXPORT_COLUMNS, analisesExportRecords(data!!)) },
                        )
                        LabeledIconButton(
                            icon = com.bragro.mobile.ui.domain.IconesVazados.PictureAsPdf,
                            label = "PDF",
                            onClick = { HtmlPrinter.exportPdfDirect(context, analisesExportConfig(), analisesExportRecords(data!!)) },
                        )
                    }
                    }
                }
                // Nuvem/Imprimir saíram daqui -- foram promovidos pro canto
                // superior direito da TopAppBar (ver Scaffold acima), mesmo
                // padrão já usado em todos os outros módulos (inclusive
                // DRE). Dados/Operações/Arquivos viraram uma barra oval
                // (pill) que alterna entre categorias -- pedido do usuário
                // ("aplique o mesmo padrão... da aba registros com a
                // barra oval e as categorias os ícones no topo").
                AnalisesCategoryTabs(listOf(dadosBlock, operacoesBlock, arquivosBlock), modifier = Modifier.fillMaxWidth())
            } } }
            if (filtrosOpen) {
                item {
                    // Cultura ao lado de Safra, mesma linha, blocos separados --
                    // pedido do usuário ("análises coloque filtro cultura,
                    // dividindo a mesma linha com o filtro safra, blocos
                    // separados"), mesmo padrão do DRE (DreScreen.kt).
                    com.bragro.mobile.ui.theme.Card(modifier = Modifier.fillMaxWidth()) { // v478 (mockup 13) -- filtros num bloco só, largura toda // v283 (mockup v355) -- bloco estreito à direita
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterDropdown("Safra", safra, safrasDisponiveis) { viewModel.setSafra(it) }
                        FilterDropdown("Cultura", cultura, culturasDisponiveis) { viewModel.setCultura(it) }
                    }
                    }
                }
            }
            if (offline) {
                item {
                    Text(
                        NetworkStatus.failureMessage(context),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            if (data == null) {
                item {
                    Text(if (loading) "Carregando..." else "Sem dados. Conecte e atualize.")
                }
            } else if (tableView) {
                item(key = "table-header") { Column { com.bragro.mobile.ui.domain.SetaOrdem(ordem.value) { ordem.value = !ordem.value }; RecordTableHeader(ANALISES_EXPORT_COLUMNS, tableHScroll, showActions = false) } }
                val linhas = analisesExportRecords(data).let { if (ordem.value) it.reversed() else it }
                items(linhas.size, key = { linhas[it].hashCode() }) { i ->
                    RecordTableRow(columns = ANALISES_EXPORT_COLUMNS, record = linhas[i], domainId = "", hScroll = tableHScroll)
                }
            } else {
                if (false) /* v580 -- título já saiu daqui; item vazio só somava espaço */ item(key = "lanc-header") {
                    com.bragro.mobile.ui.domain.CabecalhoLancamentos(
                        total = data.entries.size,
                        aberto = contentExpanded,
                        titulo = "Indicadores",
                    ) { contentExpanded = !contentExpanded }
                }
                if (contentExpanded) data.entries.toList().let { if (ordem.value) it.reversed() else it }.forEachIndexed { index, (chave, valor) ->
                    item(key = chave) { com.bragro.mobile.ui.domain.ComSeta(index == 0, ordem) { SecaoAnalise(chave, valor) } }
                }
            }
        }
        if (graficosOpen && data != null) {
            com.bragro.mobile.ui.theme.JanelaApp(
                onDismissRequest = { graficosOpen = false },
                modifier = Modifier.fillMaxWidth(0.96f),
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
                title = { com.bragro.mobile.ui.domain.TituloJanela("Gráficos · Análises cruzadas", onFechar = { graficosOpen = false }) }, // v276 (mockup v333) -- ✕ no título
                text = {
                    Column(modifier = Modifier.heightIn(max = 600.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(top = 2.dp, bottom = 8.dp)) {
                        AnalisesGraficosBlock(data, naJanela = true)
                    }
                },
                confirmButton = {},
            )
        }
    }
}

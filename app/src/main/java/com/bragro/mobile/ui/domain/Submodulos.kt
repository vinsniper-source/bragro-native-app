package com.bragro.mobile.ui.domain

import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bragro.mobile.data.model.DomainConfig

/** v444 -- sem lançamento novo: o ＋ pede para escolher o registro. */
data class EscolhaSub(val titulo: String, val campo: String, val sec: String? = null, val pendente: String? = null)

/** v442/v444 (mockups v442b e v444b aprovados) -- módulos desmembrados sem mexer no banco: cada
 * submódulo é a MESMA tabela, mostrando e editando só os seus campos. Espelho de
 * src/lib/domains/submodulos.ts da plataforma. */
data class SubmoduloApp(
    val id: String,
    val label: String,
    val icone: ImageVector,
    val campos: List<String>,
    val novo: Boolean = false,
    val filtro: ((Map<String, String?>) -> Boolean)? = null,
    val preset: Map<String, String>? = null,
    val escolher: EscolhaSub? = null,
)

object Submodulos {
    val MAPA: Map<String, List<SubmoduloApp>> = mapOf(
        "rh" to listOf(
            SubmoduloApp("colaboradores", "Colaboradores", Icons.Outlined.ContactPage, listOf("colaborador", "nascimento", "idade", "cpf", "funcao", "status", "admissao", "salario", "telefone", "emergencia", "endereco", "email", "banco", "agConta", "pix"), novo = true, filtro = null, preset = null, escolher = null),
            SubmoduloApp("vencimentos", "Vencimentos", Icons.Outlined.CalendarMonth /* v478 -- calendário com + elevado */, listOf("colaborador", "funcao", "admissao", "tempoCasaAnos", "inicioAquisitivo", "vencFerias", "diasPFerias", "statusFerias", "vencAso", "statusAso", "diasPAso", "catCnh", "vencCnh", "cnhStatus", "diasPCnh", "acaoRh"), novo = false, filtro = null, preset = null, escolher = EscolhaSub("colaborador", "colaborador", "funcao", null)),
            SubmoduloApp("folha", "Folha", Icons.Outlined.ReceiptLong, listOf("colaborador", "funcao", "salario", "hExtras", "adicionalNoturno", "insalubridade", "periculosidade", "adicTempoServico", "plr", "gratificacao", "auxilioFuneral", "salarioFamilia", "ajudaDeCustoDiarias", "remunTotal", "inss", "irrf", "pensaoAlimenticia", "contribSindicalAssist", "danosMultas", "adiantamento", "descontoBeneficios", "liquidoAPagar"), novo = false, filtro = null, preset = null, escolher = EscolhaSub("colaborador", "colaborador", "funcao", null)),
            SubmoduloApp("beneficios", "Benefícios", Icons.Outlined.CardGiftcard, listOf("colaborador", "funcao", "valeAlimentacao", "planoDeSaude", "planoOdontologico", "seguroDeVida", "valeTransporte", "abastecimento", "gympass", "fgts"), novo = false, filtro = null, preset = null, escolher = EscolhaSub("colaborador", "colaborador", "funcao", null)),
        ),
        "pecuaria" to listOf(
            SubmoduloApp("rebanho", "Rebanho", Icons.Outlined.Pets, listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "brincoEletronicoRfid", "nomeRegistroAnimal", "grauSangue", "raca", "sexo", "dataNascimento", "idadeMeses", "identificacaoPai", "identificacaoMatrizMae", "escoreTemperamento"), novo = true, filtro = null, preset = null, escolher = null),
            SubmoduloApp("pesagens", "Peso e Confino", Icons.Outlined.FitnessCenter, listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "pesoKg", "pesoAnteriorKg", "diasDesdeUltimaPesagem", "gmdKgDia", "dataEntradaConfinamento", "dietaFornecida", "consumoMateriaSecaKgDia", "custoDietaDiaR", "diasConfinamento", "conversaoAlimentarKgKg", "escoreTemperamento"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() in setOf("PESAGEM", "CONFINAMENTO") }, preset = mapOf("operacao" to "PESAGEM"), escolher = null),
            SubmoduloApp("leite", "Leite", Icons.Outlined.LocalCafe, listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "turnoOrdenha", "producaoLeiteLitros", "teorGorduraPct", "teorProteinaPct", "ccsMilCel"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() in setOf("ORDENHA") }, preset = mapOf("operacao" to "ORDENHA"), escolher = null),
            SubmoduloApp("sanidade", "Sanidade", Icons.Outlined.Vaccines, listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "tipoManejoSanitario", "produtoAplicado", "doseAplicada", "viaAplicacao", "loteFabricacaoMedicamento", "validadeMedicamento", "periodoCarenciaDias", "tipoSuplementacaoRacao", "consumoMedioDiarioKg"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() in setOf("MANEJO SANITÁRIO") }, preset = mapOf("operacao" to "MANEJO SANITÁRIO"), escolher = null),
            SubmoduloApp("reproducao", "Reprodução", Icons.Outlined.Biotech, listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "statusReprodutivo", "dataCobertura", "touroSemenUtilizado", "inseminadorResponsavel", "escoreCondicaoCorporal", "tipoExameDiagnostico", "statusDiagnosticoGestacao", "dataPrevistaParto", "identificacaoPai", "identificacaoMatrizMae"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() in setOf("REPRODUÇÃO") }, preset = mapOf("operacao" to "REPRODUÇÃO"), escolher = null),
            SubmoduloApp("movimentacoes", "Movimentações", Icons.Outlined.Shuffle, listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "dataNascimento", "pesoKg", "origemMovimentacao", "entidade", "quantidadeCabecas", "valorUnitarioR", "valorTotalR", "causaMorteMotivoDescarte"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() in setOf("MOVIMENTAÇÃO", "NASCIMENTO") }, preset = mapOf("operacao" to "MOVIMENTAÇÃO"), escolher = null),
            // v471 (mockup v502, item 4) -- "Outras criações" desmembrada: Aves (ovos) e Outras criações (mel, peixes).
            SubmoduloApp("aves", "Aves", Icons.Outlined.Egg, listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "producaoOvosUnidades"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() == "COLETA DE OVOS" }, preset = mapOf("operacao" to "COLETA DE OVOS"), escolher = null),
            SubmoduloApp("outras", "Outras criações", Icons.Outlined.Spa, listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "producaoMelKg", "manejoApicola", "manejoAquicola"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() == "COLETA DE MEL" }, preset = mapOf("operacao" to "COLETA DE MEL"), escolher = null),
        ),
        "romaneios" to listOf(
            SubmoduloApp("romaneios", "Romaneios", Icons.Outlined.Article, listOf("data", "responsavel", "local", "safra", "cultura", "noContrato", "compradorDestino", "noRomaneio", "transportador", "motorista", "placa", "frotaVeiculo", "pesoBrutoKg", "taraKg", "liquidoKg", "umidade", "impureza", "descontoKg", "liqComercialKg", "liquidoSc", "liquidoTon", "armazemDestino", "siloOrigem", "dataEntrega", "fotoTicketUrl", "ocrStatus"), novo = true, filtro = null, preset = null, escolher = null),
            SubmoduloApp("fretes", "Fretes", Icons.Outlined.Route, listOf("data", "noRomaneio", "compradorDestino", "liqComercialKg", "liquidoTon", "tipoFrete", "modalidade", "transportadoraCnpj", "motoristaTerceirizado", "motorista", "placa", "cte", "distanciaKm", "tarifaRTon", "valorFreteR", "vctoFrete", "pgtoFrete", "statusFrete"), novo = false, filtro = null, preset = null, escolher = EscolhaSub("romaneio", "noRomaneio", "compradorDestino", "valorFreteR")),
        ),
        "frota" to listOf(
            SubmoduloApp("os", "O.S." /* v488 -- sem corte */, Icons.Outlined.Handyman, listOf("os", "entrada", "saida", "dias", "frota", "placa", "oficina", "operacao", "sistema", "item", "unidade", "qtd", "unitario", "total", "emEstoque", "alertaEstoque", "status", "colaborador", "funcao", "local", "safra", "cultura"), novo = true, filtro = null, preset = null, escolher = null),
            SubmoduloApp("uso", "Uso e revisão", Icons.Outlined.ModeOfTravel, listOf("entrada", "frota", "placa", "colaborador", "local", "talhao", "areaTotal", "kmOdometro", "horimetro", "proxRevisao", "horasDesdeRevisao", "revisaoVencida", "custoPorKm", "custoPorHora", "acumFrota"), novo = true, filtro = null, preset = null, escolher = null),
        ),
        "estoque" to listOf(
            SubmoduloApp("estoque", "Estoque", Icons.Outlined.AllInbox, listOf("data", "responsavel", "local", "safra", "cultura", "fornecedor", "setor", "numero", "categoria", "item", "unidade", "inicial", "entrada", "saida", "minimo", "saldoFinal", "tmMarca", "noSerie", "lote", "fabricacao", "validade", "origem", "status"), novo = true, filtro = null, preset = null, escolher = null),
            SubmoduloApp("embalagens", "Embalagens", Icons.Outlined.Recycling, listOf("data", "local", "categoria", "item", "lote", "unidade", "saida", "devolucaoEmbInpev", "comprovInpev"), novo = false, filtro = { r -> (r["saida"]?.replace(",", ".")?.toDoubleOrNull() ?: 0.0) > 0 }, preset = null, escolher = EscolhaSub("saída de defensivo", "item", "data", "devolucaoEmbInpev")),
        ),
        "inventario" to listOf(
            SubmoduloApp("bens", "Bens", Icons.Outlined.Sell, listOf("dataCadastro", "local", "categoria", "tipo", "descricao", "marca", "modelo", "noPatrimonio", "noSerieChassi", "renavam", "crlv", "anoFabric", "estado", "area", "dataAquisicao", "idadeAnos", "valorAquisicao", "vidaUtilAnos", "deprecAnual", "anosRestantes", "deprecAcum", "depreciadoPct", "valorContabil"), novo = true, filtro = null, preset = null, escolher = null),
            SubmoduloApp("seguros", "Seguros", Icons.Outlined.GppGood, listOf("descricao", "noPatrimonio", "local", "seguradora", "vencSeguro", "diasPSeguro", "statusSeguro", "garantiaAte"), novo = false, filtro = null, preset = null, escolher = EscolhaSub("bem", "descricao", "noPatrimonio", null)),
        ),
    )

    /** Submódulo escolhido em cada módulo (a lista guarda; o formulário lê para esconder os outros campos). */
    val atual = mutableStateMapOf<String, String>()

    fun doModulo(domainId: String): List<SubmoduloApp>? = MAPA[domainId]

    /** Submódulos que o usuário pode ver (módulo inteiro = todos). */
    fun permitidos(domainId: String, allowed: Set<String>): List<SubmoduloApp> {
        val todos = MAPA[domainId].orEmpty()
        if (allowed.isEmpty() || "*" in allowed || domainId in allowed) return todos
        return todos.filter { "$domainId.${it.id}" in allowed }
    }

    fun aplicar(cfg: DomainConfig, sub: SubmoduloApp?): DomainConfig {
        if (sub == null) return cfg
        val campos = sub.campos.toSet()
        val label = if (sub.label == cfg.label) cfg.label else "${cfg.label.replace(Regex("\\s*\\(.*\\)$"), "")} · ${sub.label}"
        return cfg.copy(label = label, columns = cfg.columns.map { if (it.key in campos) it else it.copy(hideInTable = true) })
    }
}

/** v458 (mockup v461 aprovado) -- PADRÃO do app para opções de escolha (submódulos, visões,
 * pares do formulário): 2 por linha, ícone + nome à esquerda do traço de cada uma, borda
 * vertical fina centralizada entre as duas da linha; traço verde mais grosso na escolhida. */
data class OpcaoPadrao(val id: String, val label: String, val icone: ImageVector? = null)

@Composable
fun OpcoesPadrao(opcoes: List<OpcaoPadrao>, selecionada: String?, modifier: Modifier = Modifier, marcadas: Set<String>? = null, laranja: Set<String> = emptySet(), empilhar: Boolean = false, umaLinha: Boolean = false, onSelect: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    // v480 (mockup aprovado) -- cada opção vira um BLOCO de botão (sem traço embaixo):
    // escolhida em verde apagado (laranja nas de [laranja], ex.: + Juros), as outras no
    // cinza dos campos; a barrinha vertical continua separando as duas da linha.
    val divisoria = cs.primary.copy(alpha = 0.35f)
    val forma = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
    Column(modifier.fillMaxWidth().padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { // v580 -- mais espaço entre as linhas
        // v483 (mockup aprovado) -- empilhar: uma opção por linha, todas da mesma largura (celular).
        // v490 (mockup A1) -- umaLinha: todas as opções na mesma linha (ex.: Sem ajuste | + Juros | − Desc.).
        val porLinha = if (empilhar) 1 else if (umaLinha) opcoes.size.coerceAtLeast(1) else 2
        opcoes.chunked(porLinha).forEach { linha ->
            // v491 (plataforma v542) -- sem divisória vertical entre os blocos; só o espaço.
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (i in 0 until porLinha) {
                    val o = linha.getOrNull(i)
                    if (o == null) { androidx.compose.foundation.layout.Spacer(Modifier.weight(1f)); continue }
                    val ativo = marcadas?.contains(o.id) ?: (o.id == selecionada)
                    val (corTexto, fundo) = when {
                        ativo && o.id in laranja -> com.bragro.mobile.ui.theme.corTomOpaco(2)
                        ativo -> com.bragro.mobile.ui.theme.corEscolhido() // v580 -- mesmo tom da plataforma
                        // v491 (plataforma v540, regra do app: abas com traço viram blocos) -- não
                        // escolhida = bloco branco com sombra suave; escolhida = verde apagado.
                        else -> cs.onSurface to com.bragro.mobile.ui.theme.blocoCor()
                    }
                    // v492 -- relevo 3D (verde na escolhida).
                    Row(
                        Modifier.weight(1f).heightIn(min = 46.dp).then(com.bragro.mobile.ui.theme.haloBloco(forma, if (!ativo) -1 else if (o.id in laranja) 2 else 0)).clip(forma).background(fundo, forma).clickable { onSelect(o.id) }.padding(horizontal = if (porLinha > 2) 4.dp else 8.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
                    ) {
                        if (o.icone != null) {
                            IconeNegrito(o.icone, contentDescription = null, tint = corTexto, size = 16.dp)
                            androidx.compose.foundation.layout.Spacer(Modifier.width(5.dp))
                        }
                        // v488 (mockup aprovado, item 4) -- nunca corta a palavra: se não couber, a letra diminui.
                        val base = MaterialTheme.typography.bodySmall.fontSize.value.takeIf { !it.isNaN() } ?: 13f
                        var tam by androidx.compose.runtime.remember(o.label) { androidx.compose.runtime.mutableStateOf(base) }
                        Text(
                            o.label, color = corTexto, maxLines = 1, softWrap = false,
                            fontWeight = if (ativo) FontWeight.Bold else FontWeight.Normal,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = androidx.compose.ui.unit.TextUnit(tam, androidx.compose.ui.unit.TextUnitType.Sp),
                            onTextLayout = { r -> if (r.hasVisualOverflow && tam > 9f) tam -= 0.5f },
                        )
                    }
                }
            }
        }
    }
}

/** v444 -- alternador dos submódulos; v458 -- usa o padrão [OpcoesPadrao]. */
@Composable
fun SubmodulosAbas(subs: List<SubmoduloApp>, selecionado: String, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        androidx.compose.foundation.layout.Spacer(Modifier.height(10.dp)) // v460 -- espaço entre o título e as opções
        OpcoesPadrao(subs.map { OpcaoPadrao(it.id, it.label, it.icone) }, selecionado, onSelect = onSelect)
        androidx.compose.foundation.layout.Spacer(Modifier.height(18.dp)) // v460 -- espaço até a barra de ações
    }
}

/** v444 (mockup v444 aprovado) -- ＋ dos submódulos em que o lançamento já existe: escolhe o
 * colaborador / romaneio / saída / bem (pendentes primeiro) e abre o formulário dele. */
@Composable
fun EscolherRegistroSub(escolha: EscolhaSub, registros: List<Map<String, String?>>, onFechar: () -> Unit, onNovo: (() -> Unit)? = null, onEscolher: (String) -> Unit) {
    var busca by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    fun vazio(v: String?) = v.isNullOrBlank() || v == "false" || v.replace(",", ".").toDoubleOrNull() == 0.0
    fun fmt(v: String?): String = when {
        v.isNullOrBlank() -> ""
        Regex("^\\d{4}-\\d{2}-\\d{2}").containsMatchIn(v) -> isoDateToBr(isoDateOnly(v))
        else -> exibirTexto(v, true) // v471 (mockup v502, e) -- nomes próprios em caixa normal
    }
    val q = busca.trim().lowercase()
    val lista = registros
        .filter { r -> q.isEmpty() || "${r[escolha.campo].orEmpty()} ${escolha.sec?.let { r[it] }.orEmpty()}".lowercase().contains(q) }
        .sortedBy { r -> if (escolha.pendente != null && !vazio(r[escolha.pendente])) 1 else 0 }
    com.bragro.mobile.ui.theme.JanelaApp(
        onDismissRequest = onFechar,
        confirmButton = {},
        // v486 (mockup aprovado, item 12) -- sem título: a busca sobe para a primeira linha, com o ✕ ao lado.
        title = {
            androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                if (registros.size > 8) androidx.compose.foundation.text.BasicTextField(
                    value = busca, onValueChange = { busca = it }, singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f),
                    decorationBox = { campo ->
                        androidx.compose.foundation.layout.Row(
                            Modifier.fillMaxWidth().height(40.dp).then(com.bragro.mobile.ui.theme.campo3d()).padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconeNegrito(Icons.Outlined.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 16.dp)
                            androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                            Box(Modifier.weight(1f)) {
                                if (busca.isEmpty()) Text("Buscar ${escolha.titulo}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                campo()
                            }
                        }
                    },
                ) else if (registros.isEmpty()) {
                    // v472 -- lista vazia: diz o que falta em vez de "Escolha o registro".
                    Text("Nenhum ${escolha.titulo} cadastrado", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                } else Text(escolha.titulo.replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                // v580 (mockup aprovado, telas 6/33) -- ⊕ cadastra um novo, na mesma linha da busca.
                if (onNovo != null) androidx.compose.material3.IconButton(onClick = onNovo) {
                    IconeNegrito(Icons.Outlined.AddCircleOutline, contentDescription = "Cadastrar ${escolha.titulo}", tint = MaterialTheme.colorScheme.primary, size = 22.dp)
                }
                FecharIcone(onFechar)
            }
        },
        text = {
            Column {
                androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxWidth().heightIn(max = 380.dp)) {
                    items(lista.size) { i ->
                    // v580 -- linhas simples com divisória fina (sem bloco dentro da lista).
                    if (i > 0) androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        val r = lista[i]
                        // v478 (mockup 7) -- para não confundir colaboradores parecidos: iniciais, nome,
                        // função e data de admissão. O registro escolhido é o MESMO do cadastro
                        // (mesmo id), então Vencimentos, Folha e Benefícios ficam presos ao colaborador.
                        val nome = fmt(r[escolha.campo]).ifBlank { "—" }.let { if (escolha.titulo.contains("romaneio", true) && it.firstOrNull()?.isDigit() == true) "Romaneio $it" else it }
                        val iniciais = nome.split(" ").filter { it.isNotBlank() && it.first().isLetter() }.let { p -> (p.firstOrNull()?.take(1).orEmpty() + (if (p.size > 1) p.last().take(1) else "")).uppercase() }
                        Row(
                            Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).clickable { r["id"]?.let(onEscolher) }.padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (escolha.titulo == "colaborador") {
                                Box(
                                    Modifier.size(36.dp).border(2.dp, MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.CircleShape) /* v584 -- só o contorno */,
                                    contentAlignment = Alignment.Center,
                                ) { Text(iniciais.ifBlank { "?" }, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium) }
                                androidx.compose.foundation.layout.Spacer(Modifier.width(10.dp))
                            }
                            Column(Modifier.weight(1f)) {
                                Text(nome, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                val extra = listOfNotNull(
                                    escolha.sec?.let { fmt(r[it]) }?.takeIf { it.isNotBlank() },
                                    r["admissao"]?.takeIf { escolha.titulo == "colaborador" && it.isNotBlank() }?.let { "admissão ${fmt(it)}" },
                                ).joinToString(" · ")
                                if (extra.isNotBlank()) Text(extra, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                                if (escolha.pendente != null && vazio(r[escolha.pendente])) com.bragro.mobile.ui.theme.IconeBalao("Pendente") { IconeStatus(1, size = 17.dp, descricao = "Pendente") }
                        }
                    }
                }
                if (lista.isEmpty() && registros.isNotEmpty()) Text("Nada encontrado.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                if (registros.isEmpty() && onNovo != null) {
                    // v487 (mockup aprovado, item 4) -- botão-bloco para cadastrar o primeiro.
                    Text("Cadastre primeiro o ${escolha.titulo}; depois é só escolher aqui.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    BotaoBloco("Cadastrar ${escolha.titulo}", Icons.Outlined.AddCircleOutline, Modifier.padding(top = 12.dp)) { onNovo() }
                }
                // v471 (mockup v503) -- "＋ Novo colaborador" no fim da lista (abre o cadastro completo).
            }
        },
    )
}


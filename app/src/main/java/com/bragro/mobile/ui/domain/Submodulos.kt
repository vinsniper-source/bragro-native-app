package com.bragro.mobile.ui.domain

import androidx.compose.runtime.mutableStateMapOf
import com.bragro.mobile.data.model.DomainConfig

/** v442 (mockup v442b aprovado) -- módulos desmembrados sem mexer no banco: cada
 * submódulo é a MESMA tabela, mostrando e editando só os seus campos. Espelho de
 * src/lib/domains/submodulos.ts da plataforma. */
data class SubmoduloApp(
    val id: String,
    val label: String,
    val campos: List<String>,
    val novo: Boolean = false,
    val filtro: ((Map<String, String?>) -> Boolean)? = null,
)

object Submodulos {
    val MAPA: Map<String, List<SubmoduloApp>> = mapOf(
        "rh" to listOf(
            SubmoduloApp("colaboradores", "Colaboradores", listOf("colaborador", "nascimento", "idade", "cpf", "funcao", "status", "admissao", "salario", "telefone", "emergencia", "endereco", "email", "banco", "agConta", "pix"), novo = true, filtro = null),
            SubmoduloApp("vencimentos", "Vencimentos", listOf("colaborador", "funcao", "admissao", "tempoCasaAnos", "inicioAquisitivo", "vencFerias", "diasPFerias", "statusFerias", "vencAso", "statusAso", "diasPAso", "catCnh", "vencCnh", "cnhStatus", "diasPCnh", "acaoRh"), novo = false, filtro = null),
            SubmoduloApp("folha", "Folha", listOf("colaborador", "funcao", "salario", "hExtras", "adicionalNoturno", "insalubridade", "periculosidade", "adicTempoServico", "plr", "gratificacao", "auxilioFuneral", "salarioFamilia", "ajudaDeCustoDiarias", "remunTotal", "inss", "irrf", "pensaoAlimenticia", "contribSindicalAssist", "danosMultas", "adiantamento", "descontoBeneficios", "liquidoAPagar"), novo = false, filtro = null),
            SubmoduloApp("beneficios", "Benefícios", listOf("colaborador", "funcao", "valeAlimentacao", "planoDeSaude", "planoOdontologico", "seguroDeVida", "valeTransporte", "abastecimento", "gympass", "fgts"), novo = false, filtro = null),
        ),
        "pecuaria" to listOf(
            SubmoduloApp("rebanho", "Rebanho", listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "brincoEletronicoRfid", "nomeRegistroAnimal", "grauSangue", "raca", "sexo", "dataNascimento", "idadeMeses", "identificacaoPai", "identificacaoMatrizMae", "escoreTemperamento"), novo = true, filtro = null),
            SubmoduloApp("pesagens", "Pesagens e Confinamento", listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "pesoKg", "pesoAnteriorKg", "diasDesdeUltimaPesagem", "gmdKgDia", "dataEntradaConfinamento", "dietaFornecida", "consumoMateriaSecaKgDia", "custoDietaDiaR", "diasConfinamento", "conversaoAlimentarKgKg", "escoreTemperamento"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() in setOf("PESAGEM", "CONFINAMENTO") }),
            SubmoduloApp("leite", "Leite", listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "turnoOrdenha", "producaoLeiteLitros", "teorGorduraPct", "teorProteinaPct", "ccsMilCel"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() in setOf("ORDENHA") }),
            SubmoduloApp("sanidade", "Sanidade", listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "tipoManejoSanitario", "produtoAplicado", "doseAplicada", "viaAplicacao", "loteFabricacaoMedicamento", "validadeMedicamento", "periodoCarenciaDias", "tipoSuplementacaoRacao", "consumoMedioDiarioKg"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() in setOf("MANEJO SANITÁRIO") }),
            SubmoduloApp("reproducao", "Reprodução", listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "statusReprodutivo", "dataCobertura", "touroSemenUtilizado", "inseminadorResponsavel", "escoreCondicaoCorporal", "tipoExameDiagnostico", "statusDiagnosticoGestacao", "dataPrevistaParto", "identificacaoPai", "identificacaoMatrizMae"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() in setOf("REPRODUÇÃO") }),
            SubmoduloApp("movimentacoes", "Movimentações", listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "dataNascimento", "pesoKg", "origemMovimentacao", "entidade", "quantidadeCabecas", "valorUnitarioR", "valorTotalR", "causaMorteMotivoDescarte"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() in setOf("MOVIMENTAÇÃO", "NASCIMENTO") }),
            SubmoduloApp("outras", "Outras criações", listOf("os", "data", "especie", "operacao", "identificacao", "lote", "categoria", "local", "piquete", "responsavel", "observacoes", "status", "producaoOvosUnidades", "producaoMelKg", "manejoApicola", "manejoAquicola"), novo = true, filtro = { r -> (r["operacao"] ?: "").uppercase() in setOf("COLETA DE OVOS", "COLETA DE MEL") }),
        ),
        "romaneios" to listOf(
            SubmoduloApp("romaneios", "Romaneios", listOf("data", "responsavel", "local", "safra", "cultura", "noContrato", "compradorDestino", "noRomaneio", "transportador", "motorista", "placa", "frotaVeiculo", "pesoBrutoKg", "taraKg", "liquidoKg", "umidade", "impureza", "descontoKg", "liqComercialKg", "liquidoSc", "liquidoTon", "armazemDestino", "siloOrigem", "dataEntrega", "fotoTicketUrl", "ocrStatus"), novo = true, filtro = null),
            SubmoduloApp("fretes", "Fretes", listOf("data", "noRomaneio", "compradorDestino", "liqComercialKg", "liquidoTon", "tipoFrete", "modalidade", "transportadoraCnpj", "motoristaTerceirizado", "motorista", "placa", "cte", "distanciaKm", "tarifaRTon", "valorFreteR", "vctoFrete", "pgtoFrete", "statusFrete"), novo = false, filtro = null),
        ),
        "frota" to listOf(
            SubmoduloApp("os", "Ordens de Serviço", listOf("os", "entrada", "saida", "dias", "frota", "placa", "oficina", "operacao", "sistema", "item", "unidade", "qtd", "unitario", "total", "emEstoque", "alertaEstoque", "status", "colaborador", "funcao", "local", "safra", "cultura"), novo = true, filtro = null),
            SubmoduloApp("uso", "Uso e Revisões", listOf("entrada", "frota", "placa", "colaborador", "local", "talhao", "areaTotal", "kmOdometro", "horimetro", "proxRevisao", "horasDesdeRevisao", "revisaoVencida", "custoPorKm", "custoPorHora", "acumFrota"), novo = false, filtro = null),
        ),
        "estoque" to listOf(
            SubmoduloApp("estoque", "Estoque", listOf("data", "responsavel", "local", "safra", "cultura", "fornecedor", "setor", "numero", "categoria", "item", "unidade", "inicial", "entrada", "saida", "minimo", "saldoFinal", "tmMarca", "noSerie", "lote", "fabricacao", "validade", "origem", "status"), novo = true, filtro = null),
            SubmoduloApp("embalagens", "Embalagens (INPEV)", listOf("data", "local", "categoria", "item", "lote", "unidade", "saida", "devolucaoEmbInpev", "comprovInpev"), novo = false, filtro = { r -> (r["saida"]?.replace(",", ".")?.toDoubleOrNull() ?: 0.0) > 0 }),
        ),
        "inventario" to listOf(
            SubmoduloApp("bens", "Bens", listOf("dataCadastro", "local", "categoria", "tipo", "descricao", "marca", "modelo", "noPatrimonio", "noSerieChassi", "renavam", "crlv", "anoFabric", "estado", "area", "dataAquisicao", "idadeAnos", "valorAquisicao", "vidaUtilAnos", "deprecAnual", "anosRestantes", "deprecAcum", "depreciadoPct", "valorContabil"), novo = true, filtro = null),
            SubmoduloApp("seguros", "Seguros e Garantias", listOf("descricao", "noPatrimonio", "local", "seguradora", "vencSeguro", "diasPSeguro", "statusSeguro", "garantiaAte"), novo = false, filtro = null),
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

    fun escolhido(domainId: String, allowed: Set<String> = emptySet()): SubmoduloApp? {
        val lista = permitidos(domainId, allowed)
        return lista.firstOrNull { it.id == atual[domainId] } ?: lista.firstOrNull()
    }

    fun aplicar(cfg: DomainConfig, sub: SubmoduloApp?): DomainConfig {
        if (sub == null) return cfg
        val campos = sub.campos.toSet()
        val label = if (sub.label == cfg.label) cfg.label else "${cfg.label.replace(Regex("\\s*\\(.*\\)$"), "")} · ${sub.label}"
        return cfg.copy(label = label, columns = cfg.columns.map { if (it.key in campos) it else it.copy(hideInTable = true) })
    }
}

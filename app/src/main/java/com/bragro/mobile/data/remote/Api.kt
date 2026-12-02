package com.bragro.mobile.data.remote

import com.bragro.mobile.data.model.AnalisesRequest
import com.bragro.mobile.data.model.AnalisesResponse
import com.bragro.mobile.data.model.AuditInfoRequest
import com.bragro.mobile.data.model.AuditInfoResponse
import com.bragro.mobile.data.model.BackupRequest
import com.bragro.mobile.data.model.BackupResponse
import com.bragro.mobile.data.model.BankImportConfirmRequest
import com.bragro.mobile.data.model.BankImportConfirmResponse
import com.bragro.mobile.data.model.BankImportSignaturesRequest
import com.bragro.mobile.data.model.BankImportSignaturesResponse
import com.bragro.mobile.data.model.CsvImportAnalyzeResponse
import com.bragro.mobile.data.model.CsvImportOptionsResponse
import com.bragro.mobile.data.model.CsvImportRequest
import com.bragro.mobile.data.model.CsvImportRunResponse
import com.bragro.mobile.data.model.BaseDeDadosRequest
import com.bragro.mobile.data.model.BaseDeDadosResponse
import com.bragro.mobile.data.model.BootstrapRequest
import com.bragro.mobile.data.model.BridgeCodeRequest
import com.bragro.mobile.data.model.BridgeCodeResponse
import com.bragro.mobile.data.model.BootstrapResponse
import com.bragro.mobile.data.model.ColheitaLotesQrRequest
import com.bragro.mobile.data.model.ColheitaLotesQrResponse
import com.bragro.mobile.data.model.ConfigResponse
import com.bragro.mobile.data.model.ControleInsumosRequest
import com.bragro.mobile.data.model.ControleInsumosResponse
import com.bragro.mobile.data.model.DashboardRequest
import com.bragro.mobile.data.model.DashboardResponse
import com.bragro.mobile.data.model.DossieRequest
import com.bragro.mobile.data.model.DossieResponse
import com.bragro.mobile.data.model.DreRequest
import com.bragro.mobile.data.model.DreResponse
import com.bragro.mobile.data.model.DroneCreateRequest
import com.bragro.mobile.data.model.DroneCreateResponse
import com.bragro.mobile.data.model.DroneListRequest
import com.bragro.mobile.data.model.DroneListResponse
import com.bragro.mobile.data.model.FrotasRegistradasRequest
import com.bragro.mobile.data.model.FrotasRegistradasResponse
import com.bragro.mobile.data.model.FieldviewImportRequest
import com.bragro.mobile.data.model.FieldviewNdviRequest
import com.bragro.mobile.data.model.FieldviewNdviResponse
import com.bragro.mobile.data.model.FieldviewImportResponse
import com.bragro.mobile.data.model.FieldviewRequest
import com.bragro.mobile.data.model.FieldviewResponse
import com.bragro.mobile.data.model.HomeRequest
import com.bragro.mobile.data.model.HomeResponse
import com.bragro.mobile.data.model.LivroCaixaRequest
import com.bragro.mobile.data.model.LivroCaixaResponse
import com.bragro.mobile.data.model.ProdutorRuralRequest
import com.bragro.mobile.data.model.ProdutorRuralResponse
import com.bragro.mobile.data.model.ReconciliacaoEstoqueRequest
import com.bragro.mobile.data.model.ReconciliacaoEstoqueResponse
import com.bragro.mobile.data.model.PrescricaoRequest
import com.bragro.mobile.data.model.PrescricaoResponse
import com.bragro.mobile.data.model.PrescricaoFarmsRequest
import com.bragro.mobile.data.model.PrescricaoFarmsResponse
import com.bragro.mobile.data.model.PrescricaoSalvarRequest
import com.bragro.mobile.data.model.PrescricaoSalvarResponse
import com.bragro.mobile.data.model.PrescricaoExportarRequest
import com.bragro.mobile.data.model.PrescricaoExportarShpResponse
import com.bragro.mobile.data.model.PrescricaoExportarIsoXmlResponse
import com.bragro.mobile.data.model.SimuladorRequest
import com.bragro.mobile.data.model.SimuladorResponse
import com.bragro.mobile.data.model.ModuleActionRequest
import com.bragro.mobile.data.model.ModuleActionResponse
import com.bragro.mobile.data.model.ModuleChartsRequest
import com.bragro.mobile.data.model.ModuleChartsResponse
import com.bragro.mobile.data.model.NfeImportRequest
import com.bragro.mobile.data.model.NfeImportResponse
import com.bragro.mobile.data.model.NfePreviewRequest
import com.bragro.mobile.data.model.NfePreviewResponse
import com.bragro.mobile.data.model.NoticesRequest
import com.bragro.mobile.data.model.NoticesResponse
import com.bragro.mobile.data.model.NotaMultiItemRequest
import com.bragro.mobile.data.model.NotaMultiItemResponse
import com.bragro.mobile.data.model.PedidoMultiItemRequest
import com.bragro.mobile.data.model.PedidoMultiItemResponse
import com.bragro.mobile.data.model.CotacaoMultiItemRequest
import com.bragro.mobile.data.model.CotacaoMultiItemResponse
import com.bragro.mobile.data.model.CotacaoComparacaoRequest
import com.bragro.mobile.data.model.CotacaoComparacaoResponse
import com.bragro.mobile.data.model.CotacaoPrecoMedioRequest
import com.bragro.mobile.data.model.CotacaoPrecoMedioResponse
import com.bragro.mobile.data.model.OrcamentoListRequest
import com.bragro.mobile.data.model.OrcamentoListResponse
import com.bragro.mobile.data.model.OrcamentoCreateRequest
import com.bragro.mobile.data.model.OrcamentoCreateResponse
import com.bragro.mobile.data.model.OrcamentoOcrRequisicaoRequest
import com.bragro.mobile.data.model.OrcamentoOcrRequisicaoResponse
import com.bragro.mobile.data.model.OrcamentoOcrItensRequest
import com.bragro.mobile.data.model.NfeListRequest
import com.bragro.mobile.data.model.NfeListResponse
import com.bragro.mobile.data.model.NfeCreateRequest
import com.bragro.mobile.data.model.NfeCreateResponse
import com.bragro.mobile.data.model.NfeDeleteRequest
import com.bragro.mobile.data.model.NfeDeleteResponse
import com.bragro.mobile.data.model.NfeEmitirRequest
import com.bragro.mobile.data.model.NfeEmitirResponse
import com.bragro.mobile.data.model.NfeDownloadLoteRequest
import com.bragro.mobile.data.model.NfeDownloadLoteResponse
import com.bragro.mobile.data.model.OrcamentoOcrItensResponse
import com.bragro.mobile.data.model.SiloRequest
import com.bragro.mobile.data.model.SiloResponse
import com.bragro.mobile.data.model.PivoListRequest
import com.bragro.mobile.data.model.PivoListResponse
import com.bragro.mobile.data.model.PivoFarmsResponse
import com.bragro.mobile.data.model.PivoSaveRequest
import com.bragro.mobile.data.model.PivoSaveResponse
import com.bragro.mobile.data.model.PivoArchiveRequest
import com.bragro.mobile.data.model.PivoControleRequest
import com.bragro.mobile.data.model.PivoGenericResponse
import com.bragro.mobile.data.model.PivoTelemetriaListRequest
import com.bragro.mobile.data.model.PivoTelemetriaListResponse
import com.bragro.mobile.data.model.PivoTelemetriaCreateRequest
import com.bragro.mobile.data.model.PivoBalancoHidricoRequest
import com.bragro.mobile.data.model.PivoBalancoHidricoResponse
import com.bragro.mobile.data.model.RomaneioOcrRequest
import com.bragro.mobile.data.model.RomaneioOcrResponse
import com.bragro.mobile.data.model.PragaIaRequest
import com.bragro.mobile.data.model.PragaIaResponse
import com.bragro.mobile.data.model.OperacoesRequest
import com.bragro.mobile.data.model.OperacoesResponse
import com.bragro.mobile.data.model.NotificationsRequest
import com.bragro.mobile.data.model.NotificationsResponse
import com.bragro.mobile.data.model.GetProviderIntegrationRequest
import com.bragro.mobile.data.model.GetProviderIntegrationResponse
import com.bragro.mobile.data.model.SaveProviderIntegrationRequest
import com.bragro.mobile.data.model.SaveProviderIntegrationResponse
import com.bragro.mobile.data.model.DisconnectProviderIntegrationRequest
import com.bragro.mobile.data.model.DisconnectProviderIntegrationResponse
import com.bragro.mobile.data.model.SyncProviderIntegrationRequest
import com.bragro.mobile.data.model.SyncProviderIntegrationResponse
import com.bragro.mobile.data.model.GetModuleIntegrationRequest
import com.bragro.mobile.data.model.SaveModuleIntegrationRequest
import com.bragro.mobile.data.model.DisconnectModuleIntegrationRequest
import com.bragro.mobile.data.model.SyncModuleIntegrationRequest
import com.bragro.mobile.data.model.RecordsRequest
import com.bragro.mobile.data.model.RecordsResponse
import com.bragro.mobile.data.model.SecurityRequest
import com.bragro.mobile.data.model.SecurityResponse
import com.bragro.mobile.data.model.SettingsRequest
import com.bragro.mobile.data.model.SettingsResponse
import com.bragro.mobile.data.model.SupabaseLoginRequest
import com.bragro.mobile.data.model.SupabaseLoginResponse
import com.bragro.mobile.data.model.SyncRequest
import com.bragro.mobile.data.model.SyncResponse
import com.bragro.mobile.data.model.UpdateAvatarRequest
import com.bragro.mobile.data.model.UpdateAvatarResponse
import com.bragro.mobile.data.model.UpdateLogoRequest
import com.bragro.mobile.data.model.UpdateLogoResponse
import com.bragro.mobile.data.model.WeatherResponse
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Login direto no Supabase Auth (REST) -- o app NAO passa pelo site pra
 * autenticar, so pra tudo que e dado de negocio (bootstrap/registros/sync).
 * Mesmo mecanismo que qualquer app mobile oficial do Supabase usa. */
interface SupabaseAuthApi {
    @POST("auth/v1/token")
    suspend fun login(
        @Query("grant_type") grantType: String,
        @Header("apikey") apiKey: String,
        @Body body: SupabaseLoginRequest,
    ): Response<SupabaseLoginResponse>

    // v72b -- verificação em 2 etapas (fatores TOTP do Supabase Auth).
    @GET("auth/v1/user")
    suspend fun user(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
    ): Response<kotlinx.serialization.json.JsonObject>

    // v139 -- troca da senha provisória (PUT /auth/v1/user).
    @retrofit2.http.PUT("auth/v1/user")
    suspend fun updateUser(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Body body: kotlinx.serialization.json.JsonObject,
    ): Response<kotlinx.serialization.json.JsonObject>

    @POST("auth/v1/factors/{id}/challenge")
    suspend fun mfaChallenge(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @retrofit2.http.Path("id") factorId: String,
        @Body body: Map<String, String> = emptyMap(),
    ): Response<kotlinx.serialization.json.JsonObject>

    @POST("auth/v1/factors/{id}/verify")
    suspend fun mfaVerify(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @retrofit2.http.Path("id") factorId: String,
        @Body body: Map<String, String>,
    ): Response<SupabaseLoginResponse>

    @POST("auth/v1/token")
    suspend fun refresh(
        @Query("grant_type") grantType: String,
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>,
    ): Response<SupabaseLoginResponse>
}

/** Rotas /api/mobile (varias) do site publicado (Next.js) -- ver
 * src/app/api/mobile/{config,bootstrap,records}/route.ts e
 * src/app/api/offline-sync/route.ts no repositorio do site. Reaproveitam
 * 100% da validacao/calculos/RLS ja existentes; este app nao duplica
 * nenhuma regra de negocio. */
interface MobileApi {
    @GET("api/mobile/config")
    suspend fun config(): Response<ConfigResponse>

    @POST("api/mobile/bootstrap")
    suspend fun bootstrap(@Body body: BootstrapRequest): Response<BootstrapResponse>

    @POST("api/mobile/dashboard")
    suspend fun dashboard(@Body body: DashboardRequest): Response<DashboardResponse>

    @POST("api/mobile/home")
    suspend fun home(@Body body: HomeRequest): Response<HomeResponse>

    @POST("api/mobile/module-charts")
    suspend fun moduleCharts(@Body body: ModuleChartsRequest): Response<ModuleChartsResponse>

    @POST("api/mobile/module-actions")
    suspend fun moduleActions(@Body body: ModuleActionRequest): Response<ModuleActionResponse>

    @POST("api/mobile/bank-import")
    suspend fun bankImportSignatures(@Body body: BankImportSignaturesRequest): Response<BankImportSignaturesResponse>

    @POST("api/mobile/bank-import")
    suspend fun bankImportConfirm(@Body body: BankImportConfirmRequest): Response<BankImportConfirmResponse>

    // Migração de Dados (CSV de outra plataforma) -- 1 rota, 3 actions, 3 formas de resposta.
    @POST("api/mobile/csv-import")
    suspend fun csvImportOptions(@Body body: CsvImportRequest): Response<CsvImportOptionsResponse>

    @POST("api/mobile/csv-import")
    suspend fun csvImportAnalyze(@Body body: CsvImportRequest): Response<CsvImportAnalyzeResponse>

    @POST("api/mobile/csv-import")
    suspend fun csvImportRun(@Body body: CsvImportRequest): Response<CsvImportRunResponse>

    @POST("api/mobile/dre")
    suspend fun dre(@Body body: DreRequest): Response<DreResponse>

    // Ajustar Físico x Fiscal de Estoque (Task #603/#607) -- leitura
    // pura, sem input do usuário.
    @POST("api/mobile/reconciliacao-estoque")
    suspend fun reconciliacaoEstoque(@Body body: ReconciliacaoEstoqueRequest): Response<ReconciliacaoEstoqueResponse>

    // QR Code de Rastreabilidade de Colheita (Task #773) -- leitura dos
    // últimos lotes (registros de Colheita já colhidos) pra gerar o QR.
    @POST("api/mobile/colheita-lotes-qr")
    suspend fun colheitaLotesQr(@Body body: ColheitaLotesQrRequest): Response<ColheitaLotesQrResponse>

    // Nomes de frota com pelo menos um registro real -- usado pra limitar
    // "QR Codes das máquinas" (FrotaQrScreen.kt) ao que a fazenda de fato usa,
    // em vez do catálogo genérico inteiro de Base de Dados > Frotas.
    @POST("api/mobile/frota-registradas")
    suspend fun frotasRegistradas(@Body body: FrotasRegistradasRequest): Response<FrotasRegistradasResponse>

    // Prescrição / Taxa Variável (Task #604/#608) -- leitura das prescrições
    // salvas. A partir da v1.2.85 (pedido do usuário, "crie no native como
    // foi criado na plataforma") a rota também aceita "action":"farms" e
    // "action":"salvar" (ver PrescricaoScreen.kt/PrescricaoNovoScreen.kt) --
    // continua o mesmo endpoint (dispatcher por "action" no servidor).
    @POST("api/mobile/prescricao")
    suspend fun prescricao(@Body body: PrescricaoRequest): Response<PrescricaoResponse>

    @POST("api/mobile/prescricao")
    suspend fun prescricaoFarms(@Body body: PrescricaoFarmsRequest): Response<PrescricaoFarmsResponse>

    @POST("api/mobile/prescricao")
    suspend fun prescricaoSalvar(@Body body: PrescricaoSalvarRequest): Response<PrescricaoSalvarResponse>

    // Exportar SHP/ISO-XML a partir do app (Task #898, paridade com o site)
    // -- mesmo endpoint, action "exportarShp"/"exportarIsoXml".
    @POST("api/mobile/prescricao")
    suspend fun prescricaoExportarShp(@Body body: PrescricaoExportarRequest): Response<PrescricaoExportarShpResponse>

    @POST("api/mobile/prescricao")
    suspend fun prescricaoExportarIsoXml(@Body body: PrescricaoExportarRequest): Response<PrescricaoExportarIsoXmlResponse>

    // Dossiê Bancário (Task #599/#615) -- relatório consolidado (DRE +
    // Livro Caixa + Contratos + Patrimônio), leitura pura, só recebe "ano".
    @POST("api/mobile/dossie")
    suspend fun dossie(@Body body: DossieRequest): Response<DossieResponse>

    // Simulador de Cenários "E se?" (Task #600/#616) -- devolve só a base
    // real UMA vez; todo o recálculo "e se" acontece no cliente (Kotlin),
    // igual o site já faz (useMemo em simulador-client.tsx).
    @POST("api/mobile/simulador")
    suspend fun simulador(@Body body: SimuladorRequest): Response<SimuladorResponse>

    // Painel "Controle de Insumos" (gap encontrado na auditoria módulo-a-
    // módulo, pedido do usuario "implemente tudo que falta ainda para o app
    // native da plataforma").
    @POST("api/mobile/controle-insumos")
    suspend fun controleInsumos(@Body body: ControleInsumosRequest): Response<ControleInsumosResponse>

    @POST("api/mobile/livro-caixa")
    suspend fun livroCaixa(@Body body: LivroCaixaRequest): Response<LivroCaixaResponse>

    // Produtor Rural / IRPF (config da Organization) -- pedido do usuario
    // ("implemente tudo que falta ainda para o app native da plataforma").
    @POST("api/mobile/produtor-rural")
    suspend fun produtorRural(@Body body: ProdutorRuralRequest): Response<ProdutorRuralResponse>

    // Financeiro: "Lançar nota com itens" (multi-item) -- pedido do usuario
    // ("implemente tudo que falta ainda para o app native da plataforma").
    @POST("api/mobile/nota-multi-item")
    suspend fun notaMultiItem(@Body body: NotaMultiItemRequest): Response<NotaMultiItemResponse>

    // Pedidos/Cotações: "novo modelo" de vários itens (pedido do usuario
    // "insira o novo modelo dos modulos cotaçoes e pedidos no app native"),
    // mesmo padrao do notaMultiItem acima.
    @POST("api/mobile/pedido-multi-item")
    suspend fun pedidoMultiItem(@Body body: PedidoMultiItemRequest): Response<PedidoMultiItemResponse>

    @POST("api/mobile/cotacao-multi-item")
    suspend fun cotacaoMultiItem(@Body body: CotacaoMultiItemRequest): Response<CotacaoMultiItemResponse>

    // Módulo de Orçamento (OCR + conciliação) -- ver handoff-ocr-orcamento.md.
    // UMA rota só (/api/mobile/orcamento), "action" no corpo decide o que
    // roda no servidor -- mesmo padrão de module-integration acima.
    @POST("api/mobile/orcamento")
    suspend fun orcamentoList(@Body body: OrcamentoListRequest): Response<OrcamentoListResponse>

    @POST("api/mobile/orcamento")
    suspend fun orcamentoCreate(@Body body: OrcamentoCreateRequest): Response<OrcamentoCreateResponse>

    @POST("api/mobile/orcamento")
    suspend fun orcamentoOcrRequisicao(@Body body: OrcamentoOcrRequisicaoRequest): Response<OrcamentoOcrRequisicaoResponse>

    @POST("api/mobile/orcamento")
    suspend fun orcamentoOcrItens(@Body body: OrcamentoOcrItensRequest): Response<OrcamentoOcrItensResponse>

    // Módulo Pivôs de Irrigação -- mesmo padrão de Orçamento acima: UMA
    // rota só (/api/mobile/pivos), "action" no corpo decide o que roda no
    // servidor. Ver lib/services/pivos.ts no site.
    @POST("api/mobile/pivos")
    suspend fun pivoList(@Body body: PivoListRequest): Response<PivoListResponse>

    // v1.6.4 -- excluir leitura (Histórico de pivôs e silos).
    @POST("api/mobile/pivos")
    suspend fun pivoDeleteLeitura(@Body body: com.bragro.mobile.data.model.LeituraDeleteRequest): Response<PivoGenericResponse>

    @POST("api/mobile/silos")
    suspend fun siloDeleteLeitura(@Body body: com.bragro.mobile.data.model.LeituraDeleteRequest): Response<PivoGenericResponse>

    @POST("api/mobile/pivos")
    suspend fun pivoListFarms(@Body body: PivoListRequest): Response<PivoFarmsResponse>

    @POST("api/mobile/pivos")
    suspend fun pivoSave(@Body body: PivoSaveRequest): Response<PivoSaveResponse>

    @POST("api/mobile/pivos")
    suspend fun pivoArchive(@Body body: PivoArchiveRequest): Response<PivoGenericResponse>

    @POST("api/mobile/pivos")
    suspend fun pivoControle(@Body body: PivoControleRequest): Response<PivoGenericResponse>

    @POST("api/mobile/pivos")
    suspend fun pivoListTelemetria(@Body body: PivoTelemetriaListRequest): Response<PivoTelemetriaListResponse>

    @POST("api/mobile/pivos")
    suspend fun pivoCreateTelemetria(@Body body: PivoTelemetriaCreateRequest): Response<PivoGenericResponse>

    @POST("api/mobile/pivos")
    suspend fun pivoBalancoHidrico(@Body body: PivoBalancoHidricoRequest): Response<PivoBalancoHidricoResponse>

    // Silos cilíndricos (15a exceção de schema) -- rota única, "action" no corpo.
    @POST("api/mobile/silos")
    suspend fun siloAction(@Body body: SiloRequest): Response<SiloResponse>

    // Módulo NF-e (Task #628, ausente por completo no app até aqui) -- mesmo
    // padrão de módulo de Orçamento acima: UMA rota só (/api/mobile/nfe),
    // "action" no corpo decide o que roda no servidor.
    @POST("api/mobile/nfe")
    suspend fun nfeList(@Body body: NfeListRequest): Response<NfeListResponse>

    @POST("api/mobile/nfe")
    suspend fun nfeCreate(@Body body: NfeCreateRequest): Response<NfeCreateResponse>

    @POST("api/mobile/nfe")
    suspend fun nfeDelete(@Body body: NfeDeleteRequest): Response<NfeDeleteResponse>

    @POST("api/mobile/nfe")
    suspend fun nfeEmitir(@Body body: NfeEmitirRequest): Response<NfeEmitirResponse>

    // "Repositório de XML" (Task #655/#644) -- baixar em lote o XML das
    // notas recebidas/enviadas (mesma rota /api/mobile/nfe, action
    // "downloadLote", ver downloadXmlLoteAction no site).
    // v139 -- ações da emissão nativa (form, emitir_saida, cancelar, cce, pdf, xml, cep).
    @POST("api/mobile/nfe")
    suspend fun nfeAcao(@Body body: kotlinx.serialization.json.JsonObject): Response<kotlinx.serialization.json.JsonObject>

    @POST("api/mobile/nfe")
    suspend fun nfeDownloadLote(@Body body: NfeDownloadLoteRequest): Response<NfeDownloadLoteResponse>

    // Leitura automática (OCR) do Romaneio Rápido via servidor -- ver
    // comentário em RomaneioOcrRequest/Response (Models.kt).
    @POST("api/mobile/romaneio-ocr")
    suspend fun romaneioOcr(@Body body: RomaneioOcrRequest): Response<RomaneioOcrResponse>

    // IA de diagnóstico de pragas por foto -- ver comentário em
    // PragaIaRequest/Response (Models.kt).
    @POST("api/mobile/pragas-ia")
    suspend fun pragaIa(@Body body: PragaIaRequest): Response<PragaIaResponse>

    // "Preencher com foto" genérico -- ver OcrFotoRequest (Models.kt).
    @POST("api/mobile/ocr-foto")
    suspend fun ocrFoto(@Body body: com.bragro.mobile.data.model.OcrFotoRequest): Response<com.bragro.mobile.data.model.OcrFotoResponse>

    // v72b -- último acesso deste aparelho / desconectado remotamente.
    @POST("api/mobile/aparelho")
    suspend fun aparelho(@Body body: com.bragro.mobile.data.repo.AparelhoRequest): Response<com.bragro.mobile.data.repo.AparelhoResponse>

    // v64 -- listas que dependem do campo anterior.
    @POST("api/mobile/sugestoes")
    suspend fun sugestoes(@Body body: com.bragro.mobile.data.repo.SugestoesRequest): Response<com.bragro.mobile.data.repo.SugestoesResponse>

    // v57 -- prévia dos campos automáticos do formulário.
    @POST("api/mobile/preview-computed")
    suspend fun previewComputed(@Body body: com.bragro.mobile.data.repo.PreviaCalculadosRequest): Response<com.bragro.mobile.data.repo.PreviaCalculadosResponse>

    // v56 -- Pix da cobrança (QR + copia e cola), ver ui/domain/PixCobranca.kt.
    @POST("api/mobile/pix")
    suspend fun pix(@Body body: com.bragro.mobile.ui.domain.PixRequest): Response<com.bragro.mobile.ui.domain.PixResponse>

    @POST("api/mobile/certificado-digital")
    suspend fun certificadoDigital(@Body body: com.bragro.mobile.data.model.CertificadoDigitalRequest): Response<com.bragro.mobile.data.model.CertificadoDigitalResponse>

    // Inverso do multi-item acima -- pedido do usuario ("Cotações
    // Fornecedores: múltiplos fornecedores por operação", task #404): 1
    // item, N propostas de fornecedores diferentes na mesma submissão.
    @POST("api/mobile/cotacao-comparacao")
    suspend fun cotacaoComparacao(@Body body: CotacaoComparacaoRequest): Response<CotacaoComparacaoResponse>

    // Preço médio histórico de um item (task #472) -- ver comentário completo
    // em Models.kt (CotacaoPrecoMedioRequest/Response).
    @POST("api/mobile/cotacao-preco-medio")
    suspend fun cotacaoPrecoMedio(@Body body: CotacaoPrecoMedioRequest): Response<CotacaoPrecoMedioResponse>

    // Visão "Operação" agrupada (gap encontrado na auditoria módulo-a-módulo,
    // pedido do usuario "implemente tudo que falta ainda para o app native
    // da plataforma").
    @POST("api/mobile/operacoes")
    suspend fun operacoes(@Body body: OperacoesRequest): Response<OperacoesResponse>

    @POST("api/mobile/analises")
    suspend fun analises(@Body body: AnalisesRequest): Response<AnalisesResponse>

    @POST("api/mobile/records")
    suspend fun records(@Body body: RecordsRequest): Response<RecordsResponse>

    @POST("api/mobile/audit-info")
    suspend fun auditInfo(@Body body: AuditInfoRequest): Response<AuditInfoResponse>

    @POST("api/mobile/drone")
    suspend fun droneList(@Body body: DroneListRequest): Response<DroneListResponse>

    @POST("api/mobile/drone")
    suspend fun droneCreate(@Body body: DroneCreateRequest): Response<DroneCreateResponse>

    @POST("api/mobile/fieldview")
    suspend fun fieldview(@Body body: FieldviewRequest): Response<FieldviewResponse>

    // Mesma URL de fieldview() acima, corpo/resposta diferentes (o
    // Retrofit resolve pelo tipo do parametro no ponto de chamada, nao pela
    // URL -- o backend distingue os dois fluxos pelo campo "action" dentro
    // do JSON, ver comentario em FieldviewImportRequest/Models.kt).
    @POST("api/mobile/fieldview")
    suspend fun importFieldBoundary(@Body body: FieldviewImportRequest): Response<FieldviewImportResponse>

    // v80 -- NDVI próprio do talhão (mesma URL, "action" = "ndvi").
    @POST("api/mobile/fieldview")
    suspend fun fieldviewNdvi(@Body body: FieldviewNdviRequest): Response<FieldviewNdviResponse>

    // Card "Acesso automático via prestadora de serviço" (Task #341/#54) --
    // 4 ações novas na mesma rota /api/mobile/fieldview, distinguidas pelo
    // "action" dentro do corpo (mesma convenção de importFieldBoundary()
    // acima). Ver ProviderIntegrationRepository.kt.
    @POST("api/mobile/fieldview")
    suspend fun fieldviewGetIntegration(@Body body: GetProviderIntegrationRequest): Response<GetProviderIntegrationResponse>

    @POST("api/mobile/fieldview")
    suspend fun fieldviewSaveIntegration(@Body body: SaveProviderIntegrationRequest): Response<SaveProviderIntegrationResponse>

    @POST("api/mobile/fieldview")
    suspend fun fieldviewDisconnectIntegration(@Body body: DisconnectProviderIntegrationRequest): Response<DisconnectProviderIntegrationResponse>

    @POST("api/mobile/fieldview")
    suspend fun fieldviewSyncIntegration(@Body body: SyncProviderIntegrationRequest): Response<SyncProviderIntegrationResponse>

    // Mesmas 4 ações, agora na rota /api/mobile/drone -- mesmo corpo/
    // resposta (o módulo é implícito na URL, ver comentário em Models.kt).
    @POST("api/mobile/drone")
    suspend fun droneGetIntegration(@Body body: GetProviderIntegrationRequest): Response<GetProviderIntegrationResponse>

    @POST("api/mobile/drone")
    suspend fun droneSaveIntegration(@Body body: SaveProviderIntegrationRequest): Response<SaveProviderIntegrationResponse>

    @POST("api/mobile/drone")
    suspend fun droneDisconnectIntegration(@Body body: DisconnectProviderIntegrationRequest): Response<DisconnectProviderIntegrationResponse>

    @POST("api/mobile/drone")
    suspend fun droneSyncIntegration(@Body body: SyncProviderIntegrationRequest): Response<SyncProviderIntegrationResponse>

    // Mesmo card, agora pra bomba de combustível (Frota) e balança
    // (Romaneios) -- diferente de FieldView/Drone (endpoint dedicado por
    // módulo), esses dois já são módulos genéricos, então usam UMA rota só
    // (/api/mobile/module-integration) com "modulo" no corpo (ver
    // GetModuleIntegrationRequest/etc. em Models.kt e MODULE_TO_DOMAIN em
    // module-integration/route.ts no site).
    @POST("api/mobile/module-integration")
    suspend fun moduleGetIntegration(@Body body: GetModuleIntegrationRequest): Response<GetProviderIntegrationResponse>

    @POST("api/mobile/module-integration")
    suspend fun moduleSaveIntegration(@Body body: SaveModuleIntegrationRequest): Response<SaveProviderIntegrationResponse>

    @POST("api/mobile/module-integration")
    suspend fun moduleDisconnectIntegration(@Body body: DisconnectModuleIntegrationRequest): Response<DisconnectProviderIntegrationResponse>

    @POST("api/mobile/module-integration")
    suspend fun moduleSyncIntegration(@Body body: SyncModuleIntegrationRequest): Response<SyncProviderIntegrationResponse>

    @POST("api/mobile/nfe-preview")
    suspend fun nfePreview(@Body body: NfePreviewRequest): Response<NfePreviewResponse>

    @POST("api/mobile/nfe-import")
    suspend fun nfeImport(@Body body: NfeImportRequest): Response<NfeImportResponse>

    @POST("api/mobile/notifications")
    suspend fun notifications(@Body body: NotificationsRequest): Response<NotificationsResponse>

    @POST("api/mobile/backup")
    suspend fun backup(@Body body: BackupRequest): Response<BackupResponse>

    @POST("api/mobile/notices")
    suspend fun notices(@Body body: NoticesRequest): Response<NoticesResponse>

    // 3 telas administrativas nativas (Task #148) -- ver comentário em
    // Models.kt (SettingsRequest) pra contexto completo.
    @POST("api/mobile/settings")
    suspend fun settings(@Body body: SettingsRequest): Response<SettingsResponse>

    // v423 -- layout do Início salvo na conta (action "get" / "save").
    @POST("api/mobile/layout")
    suspend fun layoutConta(@Body body: kotlinx.serialization.json.JsonObject): Response<kotlinx.serialization.json.JsonObject>

    @POST("api/mobile/base-de-dados")
    suspend fun baseDeDados(@Body body: BaseDeDadosRequest): Response<BaseDeDadosResponse>

    @POST("api/mobile/security")
    suspend fun security(@Body body: SecurityRequest): Response<SecurityResponse>

    // v452 (mockup v453 aprovado, itens 4 e 5) -- custo por talhão, rastreio, pacote do contador, alertas, 👁.
    @POST("api/mobile/extras")
    suspend fun extras(@Body body: com.bragro.mobile.data.repo.ExtrasRequest): Response<com.bragro.mobile.data.repo.ExtrasResponse>

    @POST("api/mobile/bridge-code")
    suspend fun bridgeCode(@Body body: BridgeCodeRequest): Response<BridgeCodeResponse>

    // Persiste a URL da logo da organizacao apos o upload direto pro Storage
    // (ver LogoUploadRepository.kt) -- equivalente mobile de updateLogoAction
    // em configuracoes/actions.ts (mesma exigencia de OWNER/ADMIN no servidor).
    @POST("api/mobile/update-logo")
    suspend fun updateLogo(@Body body: UpdateLogoRequest): Response<UpdateLogoResponse>

    // Persiste a URL da foto de perfil apos o upload direto pro Storage
    // (ver AvatarUploadRepository.kt) -- equivalente mobile de
    // updateAvatarAction em configuracoes/actions.ts.
    @POST("api/mobile/update-avatar")
    suspend fun updateAvatar(@Body body: UpdateAvatarRequest): Response<UpdateAvatarResponse>

    // Rota publica, sem token (ver comentario em WeatherResponse/route.ts).
    @GET("api/mobile/weather")
    suspend fun weather(
        // v89 -- coordenada da fazenda (null = padrão do servidor).
        @retrofit2.http.Query("lat") lat: Double? = null,
        @retrofit2.http.Query("lon") lon: Double? = null,
    ): Response<WeatherResponse>

    // v85 -- aviso do Agrofit nos formulários (rota pública, dado aberto do MAPA).
    @GET("api/public/agrofit")
    suspend fun agrofit(
        @retrofit2.http.Query("produto") produto: String,
        @retrofit2.http.Query("cultura") cultura: String,
    ): Response<com.bragro.mobile.data.model.AgrofitConsulta>

    @POST("api/offline-sync")
    suspend fun sync(@Body body: SyncRequest): Response<SyncResponse>
}

/** Supabase Storage REST direto (Fase 2, Task #42) -- mesmo bucket/politica
 * de RLS que o site ja usa pra foto de ticket de romaneio (ver
 * components/domain/quick-romaneio-button.tsx e
 * prisma/sql/04-storage-romaneios.sql: escrita restrita a organizacao do
 * usuario logado, leitura publica). O app nativo sobe a foto DIRETO pro
 * Storage (com o access_token da propria sessao, sem passar por nenhuma
 * rota /api/mobile) exatamente como o navegador faz via supabase-js --
 * nao ha logica de negocio aqui, so transporte de arquivo. */
interface SupabaseStorageApi {
    @POST("storage/v1/object/{bucket}/{path}")
    suspend fun upload(
        @Path("bucket") bucket: String,
        @Path(value = "path", encoded = true) path: String,
        @Header("Authorization") authorization: String,
        @Header("apikey") apiKey: String,
        @Header("Content-Type") contentType: String,
        @Header("x-upsert") upsert: String = "false",
        @Body body: RequestBody,
    ): Response<Unit>
}

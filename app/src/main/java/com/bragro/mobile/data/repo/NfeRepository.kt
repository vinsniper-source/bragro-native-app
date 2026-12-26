package com.bragro.mobile.data.repo

import android.content.Context
import com.bragro.mobile.data.AppLog
import com.bragro.mobile.data.TokenStore
import com.bragro.mobile.data.model.NfeCreateRequest
import com.bragro.mobile.data.model.NfeCreateResponse
import com.bragro.mobile.data.model.NfeDeleteRequest
import com.bragro.mobile.data.model.NfeDeleteResponse
import com.bragro.mobile.data.model.NfeEmitirRequest
import com.bragro.mobile.data.model.NfeEmitirResponse
import com.bragro.mobile.data.model.NfeListRequest
import com.bragro.mobile.data.model.NfeListResponse
import com.bragro.mobile.data.model.NfeDownloadLoteRequest
import com.bragro.mobile.data.model.NfeDownloadLoteResponse
import com.bragro.mobile.data.remote.NetworkModule

/** Módulo NF-e (Task #628, ausente por completo no app até aqui). Chama
 * /api/mobile/nfe (dispatcher por "action"), que chama DIRETO
 * listInvoices()/createManualInvoiceAction()/deleteInvoiceAction()/
 * emitirNotaFiscalAction() no servidor -- mesmo motor que o site usa,
 * nenhuma lógica de negócio duplicada aqui. Sem cache offline de propósito
 * (mesmo critério de OrcamentoRepository): lista de notas fiscais + emissão
 * junto à SEFAZ são sempre dado ao vivo, não uma tela offline-first. */
class NfeRepository(context: Context) {
    private val tokenStore = TokenStore(context)

    suspend fun listar(): NfeListResponse? {
        val tokens = tokenStore.current() ?: return null
        var (accessToken, refreshToken) = tokens
        return try {
            // "action" explícito (Task #655 -- bug real corrigido, ver
            // comentário em NfeListRequest/Models.kt): o Json global do app
            // omite campos cujo valor bata com o default declarado, então
            // "action" NUNCA pode ter default nestes DTOs.
            fun buildRequest() = NfeListRequest(accessToken = accessToken, refreshToken = refreshToken, action = "list")
            var response = NetworkModule.mobileApi.nfeList(buildRequest())
            if (response.code() == 401) {
                val newAccess = TokenRefresher.refreshAccessToken(tokenStore, refreshToken)
                if (newAccess != null) {
                    accessToken = newAccess
                    response = NetworkModule.mobileApi.nfeList(buildRequest())
                }
            }
            response.body() ?: NfeListResponse(ok = false, error = "Falha ao listar notas fiscais.")
        } catch (e: Exception) {
            AppLog.e("NfeRepository", "Falha ao listar notas fiscais", e)
            NfeListResponse(ok = false, error = "Sem conexão. Tente novamente.")
        }
    }

    suspend fun criar(
        numero: String,
        serie: String?,
        tipo: String,
        emitenteNome: String,
        valorTotal: Double,
        dataEmissao: String?,
    ): NfeCreateResponse? {
        val tokens = tokenStore.current() ?: return null
        var (accessToken, refreshToken) = tokens
        return try {
            fun buildRequest() = NfeCreateRequest(
                accessToken = accessToken,
                refreshToken = refreshToken,
                action = "create",
                numero = numero,
                serie = serie,
                tipo = tipo,
                emitenteNome = emitenteNome,
                valorTotal = valorTotal,
                dataEmissao = dataEmissao,
            )
            var response = NetworkModule.mobileApi.nfeCreate(buildRequest())
            if (response.code() == 401) {
                val newAccess = TokenRefresher.refreshAccessToken(tokenStore, refreshToken)
                if (newAccess != null) {
                    accessToken = newAccess
                    response = NetworkModule.mobileApi.nfeCreate(buildRequest())
                }
            }
            response.body() ?: NfeCreateResponse(ok = false, error = "Falha ao lançar a nota fiscal.")
        } catch (e: Exception) {
            AppLog.e("NfeRepository", "Falha ao lançar nota fiscal", e)
            NfeCreateResponse(ok = false, error = "Sem conexão. Tente novamente.")
        }
    }

    suspend fun excluir(invoiceId: String): NfeDeleteResponse? {
        val tokens = tokenStore.current() ?: return null
        var (accessToken, refreshToken) = tokens
        return try {
            fun buildRequest() = NfeDeleteRequest(accessToken = accessToken, refreshToken = refreshToken, action = "delete", invoiceId = invoiceId)
            var response = NetworkModule.mobileApi.nfeDelete(buildRequest())
            if (response.code() == 401) {
                val newAccess = TokenRefresher.refreshAccessToken(tokenStore, refreshToken)
                if (newAccess != null) {
                    accessToken = newAccess
                    response = NetworkModule.mobileApi.nfeDelete(buildRequest())
                }
            }
            response.body() ?: NfeDeleteResponse(ok = false, error = "Falha ao excluir a nota fiscal.")
        } catch (e: Exception) {
            AppLog.e("NfeRepository", "Falha ao excluir nota fiscal", e)
            NfeDeleteResponse(ok = false, error = "Sem conexão. Tente novamente.")
        }
    }

    suspend fun emitir(invoiceId: String): NfeEmitirResponse? {
        val tokens = tokenStore.current() ?: return null
        var (accessToken, refreshToken) = tokens
        return try {
            fun buildRequest() = NfeEmitirRequest(accessToken = accessToken, refreshToken = refreshToken, action = "emitir", invoiceId = invoiceId)
            var response = NetworkModule.mobileApi.nfeEmitir(buildRequest())
            if (response.code() == 401) {
                val newAccess = TokenRefresher.refreshAccessToken(tokenStore, refreshToken)
                if (newAccess != null) {
                    accessToken = newAccess
                    response = NetworkModule.mobileApi.nfeEmitir(buildRequest())
                }
            }
            response.body() ?: NfeEmitirResponse(ok = false, error = "Falha ao emitir a nota fiscal.")
        } catch (e: Exception) {
            AppLog.e("NfeRepository", "Falha ao emitir nota fiscal", e)
            NfeEmitirResponse(ok = false, error = "Sem conexão. Tente novamente.")
        }
    }

    /** "Repositório de XML" (Task #655/#644) -- baixa o .zip com o XML de
     * cada NF-e (recebidas e enviadas, autorizada ou só importada) do
     * período informado, igual ao botão "Baixar XMLs (lote)" do site. [zip]
     * base64 já vem pronto do servidor (JSZip em memória) -- decodificação e
     * gravação/compartilhamento ficam a cargo de quem chamar (ver
     * NfeScreen.kt, shareBinaryFile). */
    suspend fun baixarLote(inicio: String?, fim: String?): NfeDownloadLoteResponse? {
        val tokens = tokenStore.current() ?: return null
        var (accessToken, refreshToken) = tokens
        return try {
            fun buildRequest() = NfeDownloadLoteRequest(accessToken = accessToken, refreshToken = refreshToken, action = "downloadLote", inicio = inicio, fim = fim)
            var response = NetworkModule.mobileApi.nfeDownloadLote(buildRequest())
            if (response.code() == 401) {
                val newAccess = TokenRefresher.refreshAccessToken(tokenStore, refreshToken)
                if (newAccess != null) {
                    accessToken = newAccess
                    response = NetworkModule.mobileApi.nfeDownloadLote(buildRequest())
                }
            }
            response.body() ?: NfeDownloadLoteResponse(ok = false, error = "Falha ao baixar os XMLs.")
        } catch (e: Exception) {
            AppLog.e("NfeRepository", "Falha ao baixar XMLs em lote", e)
            NfeDownloadLoteResponse(ok = false, error = "Sem conexão. Tente novamente.")
        }
    }

    /** v139 -- ação genérica da emissão nativa. `extra` vai junto no corpo. */
    suspend fun acao(action: String, extra: Map<String, kotlinx.serialization.json.JsonElement> = emptyMap(), demorada: Boolean = false): Result<kotlinx.serialization.json.JsonObject> {
        val tokens = tokenStore.current() ?: return Result.failure(IllegalStateException("Sessão expirada. Entre novamente."))
        var (accessToken, refreshToken) = tokens
        return try {
            fun corpo() = kotlinx.serialization.json.JsonObject(
                mapOf(
                    "accessToken" to kotlinx.serialization.json.JsonPrimitive(accessToken),
                    "refreshToken" to kotlinx.serialization.json.JsonPrimitive(refreshToken),
                    "action" to kotlinx.serialization.json.JsonPrimitive(action),
                ) + extra,
            )
            // v583 -- a busca na Receita pode levar até 45 s.
            val api = if (demorada) NetworkModule.mobileApiLongo else NetworkModule.mobileApi
            var r = api.nfeAcao(corpo())
            if (r.code() == 401) {
                TokenRefresher.refreshAccessToken(tokenStore, refreshToken)?.let { accessToken = it; r = api.nfeAcao(corpo()) }
            }
            val body = r.body() ?: r.errorBody()?.string()?.let { runCatching { kotlinx.serialization.json.Json.parseToJsonElement(it) as kotlinx.serialization.json.JsonObject }.getOrNull() }
            val ok = (body?.get("ok") as? kotlinx.serialization.json.JsonPrimitive)?.content == "true"
            if (ok && body != null) Result.success(body)
            else Result.failure(IllegalStateException((body?.get("error") as? kotlinx.serialization.json.JsonPrimitive)?.content ?: "Falha na operação."))
        } catch (e: Exception) {
            AppLog.e("NfeRepository", "Falha na ação $action", e)
            Result.failure(IllegalStateException("Sem conexão. Tente novamente."))
        }
    }
}

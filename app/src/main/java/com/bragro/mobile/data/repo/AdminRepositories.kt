package com.bragro.mobile.data.repo

import android.content.Context
import com.bragro.mobile.data.AppLog
import com.bragro.mobile.data.TokenStore
import com.bragro.mobile.data.model.BaseDeDadosRequest
import com.bragro.mobile.data.model.SecurityRequest
import com.bragro.mobile.data.model.SettingsRequest
import com.bragro.mobile.data.remote.NetworkModule
import kotlinx.serialization.json.JsonElement

/** As 3 telas administrativas nativas (Configurações/Base de Dados/Acessos,
 * Task #148) -- pedido explícito e repetido do usuário ("não use nada para
 * redirecionar, quero ele fixo nesse app"), substituindo o antigo
 * BridgeRepository (Custom Tabs abrindo o site). MESMO padrão genérico de
 * "action" + retry em 401 já usado por NotificationsRepository/
 * NoticesRepository -- resultado cru (JsonElement), cada tela re-parseia
 * como JsonObject/JsonArray. Sem cache no Room de propósito: são telas de
 * administração usadas raramente, cujo valor real está sempre em mostrar o
 * estado mais recente do servidor (mesmo critério do Mural/Alertas/Monitor
 * no Início). */
class SettingsRepository(context: Context) {
    private val tokenStore = TokenStore(context)

    suspend fun run(
        action: String,
        name: String? = null,
        toleranciaPct: Double? = null,
        notifTelegramBotToken: String? = null,
        notifTelegramChatId: String? = null,
        notifWhatsappPhoneId: String? = null,
        notifWhatsappToken: String? = null,
        notifWhatsappTo: String? = null,
        notifChannelPush: Boolean? = null,
        notifChannelTelegram: Boolean? = null,
        notifChannelWhatsapp: Boolean? = null,
        notifFrotaManutencao: Boolean? = null,
        notifRomaneioDiario: Boolean? = null,
        notifEstoqueMinimo: Boolean? = null,
        channel: String? = null,
        plano: String? = null,
        notifClima: Boolean? = null,
    ): Result<JsonElement?> {
        val tokens = tokenStore.current() ?: return Result.failure(IllegalStateException("Sessão expirada. Entre novamente."))
        var (accessToken, refreshToken) = tokens
        fun body() = SettingsRequest(
            accessToken, refreshToken, action, name, toleranciaPct,
            notifTelegramBotToken, notifTelegramChatId, notifWhatsappPhoneId, notifWhatsappToken, notifWhatsappTo,
            notifChannelPush, notifChannelTelegram, notifChannelWhatsapp,
            notifFrotaManutencao, notifRomaneioDiario, notifEstoqueMinimo,
            channel, plano, notifClima = notifClima,
        )
        return try {
            var response = NetworkModule.mobileApi.settings(body())
            if (response.code() == 401) {
                val newAccess = TokenRefresher.refreshAccessToken(tokenStore, refreshToken)
                if (newAccess != null) {
                    accessToken = newAccess
                    response = NetworkModule.mobileApi.settings(body())
                }
            }
            val resp = response.body()
            if (!response.isSuccessful || resp?.ok != true) Result.failure(IllegalStateException(resp?.error ?: "Falha na operação."))
            else Result.success(resp.result)
        } catch (e: Exception) {
            AppLog.e("SettingsRepository", "Falha ao executar ação '$action' em Configurações", e)
            Result.failure(e)
        }
    }
}

class BaseDeDadosRepository(context: Context) {
    private val tokenStore = TokenStore(context)

    suspend fun run(
        action: String,
        category: String? = null,
        value: String? = null,
        id: String? = null,
        ativo: Boolean? = null,
        name: String? = null,
        areaHa: Double? = null,
        cultura: String? = null,
        areaSafrinhaHa: Double? = null,
        areaSafrinhaCultura1: String? = null,
        areaSafrinhaCultura1Ha: Double? = null,
        areaSafrinhaCultura2: String? = null,
        areaSafrinhaCultura2Ha: Double? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        // Situação da terra / regime de posse (9ª exceção de schema, ver
        // MEMORY.md) -- mesmo padrão partial-update das demais.
        situacaoTerra: String? = null,
        // Foto anexada ao valor de lista suspensa (13ª exceção de schema,
        // ver MEMORY.md) -- só usado em add_lookup, omitido = não mexe.
        fotoUrl: String? = null,
        localCulturas: List<Double?>? = null,
    ): Result<JsonElement?> {
        val tokens = tokenStore.current() ?: return Result.failure(IllegalStateException("Sessão expirada. Entre novamente."))
        var (accessToken, refreshToken) = tokens
        fun body() = BaseDeDadosRequest(accessToken, refreshToken, action, category, value, id, ativo, name, areaHa, cultura, areaSafrinhaHa, areaSafrinhaCultura1, areaSafrinhaCultura1Ha, areaSafrinhaCultura2, areaSafrinhaCultura2Ha, latitude, longitude, situacaoTerra, fotoUrl,
            latitudeCultura1 = localCulturas?.getOrNull(0), longitudeCultura1 = localCulturas?.getOrNull(1),
            latitudeCultura2 = localCulturas?.getOrNull(2), longitudeCultura2 = localCulturas?.getOrNull(3))
        return try {
            var response = NetworkModule.mobileApi.baseDeDados(body())
            if (response.code() == 401) {
                val newAccess = TokenRefresher.refreshAccessToken(tokenStore, refreshToken)
                if (newAccess != null) {
                    accessToken = newAccess
                    response = NetworkModule.mobileApi.baseDeDados(body())
                }
            }
            val resp = response.body()
            if (!response.isSuccessful || resp?.ok != true) Result.failure(IllegalStateException(resp?.error ?: "Falha na operação."))
            else Result.success(resp.result)
        } catch (e: Exception) {
            AppLog.e("BaseDeDadosRepository", "Falha ao executar ação '$action' em Base de Dados", e)
            Result.failure(e)
        }
    }
}

class SecurityRepository(context: Context) {
    private val tokenStore = TokenStore(context)

    suspend fun run(
        action: String,
        email: String? = null,
        role: String? = null,
        modulosPermitidos: List<String>? = null,
        membershipId: String? = null,
        ativo: Boolean? = null,
        inicioWidgets: List<String>? = null,
        modo: String? = null,
        senha: String? = null,
        orgId: String? = null,
        dias: Int? = null,
        cliente: String? = null,
        validadeDias: Int? = null,
    ): Result<JsonElement?> {
        val tokens = tokenStore.current() ?: return Result.failure(IllegalStateException("Sessão expirada. Entre novamente."))
        var (accessToken, refreshToken) = tokens
        fun body() = SecurityRequest(accessToken, refreshToken, action, email, role, modulosPermitidos, membershipId, ativo, inicioWidgets, modo, senha, orgId, dias, cliente, validadeDias)
        return try {
            var response = NetworkModule.mobileApi.security(body())
            if (response.code() == 401) {
                val newAccess = TokenRefresher.refreshAccessToken(tokenStore, refreshToken)
                if (newAccess != null) {
                    accessToken = newAccess
                    response = NetworkModule.mobileApi.security(body())
                }
            }
            val resp = response.body()
            if (!response.isSuccessful || resp?.ok != true) Result.failure(IllegalStateException(resp?.error ?: "Falha na operação."))
            else Result.success(resp.result)
        } catch (e: Exception) {
            AppLog.e("SecurityRepository", "Falha ao executar ação '$action' em Acessos/Segurança", e)
            Result.failure(e)
        }
    }
}

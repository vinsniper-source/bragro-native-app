package com.bragro.mobile.data.repo

import android.content.Context
import com.bragro.mobile.data.AppLog
import com.bragro.mobile.data.TokenStore
import com.bragro.mobile.data.remote.NetworkModule
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ExtrasRequest(
    val accessToken: String,
    val refreshToken: String,
    val action: String,
    val safra: String? = null,
    val cultura: String? = null,
    val id: String? = null,
    val domainId: String? = null,
    val campo: String? = null,
    val ligado: Boolean? = null,
    // v473 -- senha (RH/Painel do dono), piquete a excluir e lista de piquetes a salvar.
    val senha: String? = null,
    val value: String? = null,
    val itens: List<Map<String, String>>? = null,
    // v491 -- RH: 🔓 deixar sem senha (30 dias), igual à plataforma.
    val semSenha: Boolean? = null,
)

@Serializable
data class ExtrasResponse(val ok: Boolean, val result: JsonElement? = null, val error: String? = null)

/** v452 (mockup v453 aprovado, itens 4 e 5) -- /api/mobile/extras. */
class ExtrasRepository(context: Context) {
    private val tokenStore = TokenStore(context)

    suspend fun run(
        action: String,
        safra: String? = null,
        cultura: String? = null,
        id: String? = null,
        domainId: String? = null,
        campo: String? = null,
        ligado: Boolean? = null,
        senha: String? = null,
        value: String? = null,
        itens: List<Map<String, String>>? = null,
        semSenha: Boolean? = null,
    ): Result<JsonElement?> {
        val tokens = tokenStore.current() ?: return Result.failure(IllegalStateException("Sessão expirada. Entre novamente."))
        var (accessToken, refreshToken) = tokens
        fun body() = ExtrasRequest(accessToken, refreshToken, action, safra, cultura, id, domainId, campo, ligado, senha, value, itens, semSenha)
        return try {
            var response = NetworkModule.mobileApi.extras(body())
            if (response.code() == 401) {
                val novo = TokenRefresher.refreshAccessToken(tokenStore, refreshToken)
                if (novo != null) {
                    accessToken = novo
                    response = NetworkModule.mobileApi.extras(body())
                }
            }
            val r = response.body()
            if (!response.isSuccessful || r?.ok != true) Result.failure(IllegalStateException(r?.error ?: "Sem conexão ou sem acesso."))
            else Result.success(r.result)
        } catch (e: Exception) {
            AppLog.e("ExtrasRepository", "Falha em '$action'", e)
            Result.failure(e)
        }
    }
}

package com.bragro.mobile.data

import android.content.Context

/** v473 (mockup aprovado) -- dados sensíveis do RH liberados por 10 minutos
 *  depois da senha da conta. O token (assinado pelo servidor) vai no
 *  cabeçalho X-Bragro-Rh de toda chamada.
 *  v492 (pendência 2) -- o "deixar sem senha" (30 dias) fica guardado no celular
 *  e volta quando o app abre de novo; os 10 minutos continuam só na memória. */
object RhLiberacao {
    private const val ARQ = "bragro_rh"
    private const val K_TOKEN = "token"
    private const val K_ATE = "ate"
    private const val UMA_HORA = 60 * 60_000L
    private var prefs: android.content.SharedPreferences? = null

    @Volatile var token: String? = null
        private set
    @Volatile var ate: Long = 0L
        private set

    /** Chamado no início do app: recupera a liberação longa, se ainda valer. */
    fun init(context: Context) {
        val p = context.applicationContext.getSharedPreferences(ARQ, Context.MODE_PRIVATE)
        prefs = p
        val t = p.getString(K_TOKEN, null)
        val a = p.getLong(K_ATE, 0L)
        if (t != null && a > System.currentTimeMillis()) { token = t; ate = a }
        else p.edit().clear().apply()
    }

    fun liberar(novo: String, validadeMs: Long) {
        token = novo
        ate = System.currentTimeMillis() + validadeMs
        if (validadeMs > UMA_HORA) prefs?.edit()?.putString(K_TOKEN, novo)?.putLong(K_ATE, ate)?.apply()
        else prefs?.edit()?.clear()?.apply()
    }

    fun limpar() {
        token = null
        ate = 0L
        prefs?.edit()?.clear()?.apply()
    }

    fun restanteMs(): Long = (ate - System.currentTimeMillis()).coerceAtLeast(0L)

    fun tokenValido(): String? = if (restanteMs() > 0) token else null
}

package com.bragro.mobile.data

/** v473 (mockup aprovado) -- dados sensíveis do RH liberados por 10 minutos
 *  depois da senha da conta. O token (assinado pelo servidor) vai no
 *  cabeçalho X-Bragro-Rh de toda chamada; fica só na memória do app. */
object RhLiberacao {
    @Volatile var token: String? = null
        private set
    @Volatile var ate: Long = 0L
        private set

    fun liberar(novo: String, validadeMs: Long) {
        token = novo
        ate = System.currentTimeMillis() + validadeMs
    }

    fun limpar() {
        token = null
        ate = 0L
    }

    fun restanteMs(): Long = (ate - System.currentTimeMillis()).coerceAtLeast(0L)

    fun tokenValido(): String? = if (restanteMs() > 0) token else null
}

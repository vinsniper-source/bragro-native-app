package com.bragro.mobile.data

import android.content.Context
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/** v587 (mockup aprovado, itens 4 e 5) -- guarda a última resposta de uma tela no aparelho para ela
 * abrir direto, sem "Juntando os dados…". Fica só na área do app e some ao sair da conta. */
object CacheTela {
    private fun pasta(c: Context) = File(c.cacheDir, "telas")
    private fun arquivo(c: Context, chave: String) = File(pasta(c), chave.replace(Regex("[^A-Za-z0-9_-]"), "_") + ".json")

    fun ler(c: Context, chave: String): JsonElement? = runCatching { arquivo(c, chave).takeIf { it.exists() }?.readText()?.let { Json.parseToJsonElement(it) } }.getOrNull()

    fun guardar(c: Context, chave: String, valor: JsonElement?) {
        runCatching { if (valor != null) { pasta(c).mkdirs(); arquivo(c, chave).writeText(valor.toString()) } }
    }

    fun limpar(c: Context) { runCatching { pasta(c).deleteRecursively() } }
}

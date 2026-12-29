package com.bragro.mobile.ui.util

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.PixelCopy
import android.view.View
import androidx.annotation.RequiresApi
import com.bragro.mobile.data.AppLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.roundToInt

/*
 * v589 (mockup aprovado) -- "Salvar tela inteira": rola a tela sozinha do começo ao fim, junta os pedaços numa
 * imagem só e grava nos Downloads. Não depende do print do celular: vale para qualquer marca, do Android 7 em diante.
 */

/** Altura máxima da imagem (em pontos), para não faltar memória no aparelho. */
private const val ALTURA_MAXIMA = 16_000

/** Quantas linhas novas entram a cada pedaço, sem passar do máximo. */
internal fun linhasNovas(rolou: Float, alturaVista: Int, jaTem: Int, maximo: Int = ALTURA_MAXIMA): Int =
    rolou.roundToInt().coerceIn(0, alturaVista).coerceAtMost((maximo - jaTem).coerceAtLeast(0))

private tailrec fun Context.atividade(): Activity? = when (this) { is Activity -> this; is ContextWrapper -> baseContext.atividade(); else -> null }

/** Devolve (deu certo, mensagem para mostrar). */
suspend fun salvarTelaInteira(view: View): Pair<Boolean, String> {
    val pedacos = mutableListOf<Bitmap>()
    var estadoRolado: androidx.compose.foundation.gestures.ScrollableState? = null
    var voltar = 0f
    try {
        delay(450) // o menu termina de fechar
        val (estado, area) = maiorAreaRolavel(view) ?: return false to "Esta tela não tem o que salvar."
        estadoRolado = estado
        // Vai ao começo, guardando onde a pessoa estava.
        while (true) { val d = estado.dispatchRawDelta(-area.height().toFloat()); if (d == 0f) break; voltar -= d }
        delay(350)
        val topoBarra = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) @Suppress("DEPRECATION") (view.rootWindowInsets?.systemWindowInsetTop ?: 0) else 0
        val largura = view.width
        val primeira = fotografar(view, Rect(0, topoBarra.coerceAtMost(area.top), largura, area.bottom)) ?: return false to "Não deu para salvar a tela."
        pedacos += primeira
        var altura = primeira.height
        var cortou = false
        while (true) {
            val rolou = estado.dispatchRawDelta(area.height().toFloat())
            if (rolou < 1f) break
            voltar += rolou
            delay(280) // a tela se arruma e as fotos aparecem
            val novas = linhasNovas(rolou, area.height(), altura)
            if (novas <= 0) { cortou = true; break }
            val fim = area.bottom
            val inicio = fim - rolou.roundToInt().coerceIn(1, area.height())
            pedacos += fotografar(view, Rect(0, inicio, largura, inicio + novas)) ?: return false to "Não deu para salvar a tela."
            altura += novas
        }
        val nome = "BRAgro-tela-${SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.US).format(Date())}.png"
        val ok = withContext(Dispatchers.IO) {
            val inteira = Bitmap.createBitmap(largura, altura, Bitmap.Config.ARGB_8888)
            val tela = Canvas(inteira)
            var y = 0f
            pedacos.forEach { p -> tela.drawBitmap(p, 0f, y, null); y += p.height; p.recycle() }
            gravarImagem(view.context, nome, inteira).also { inteira.recycle() }
        }
        return ok to when { !ok -> "Não deu para gravar a imagem."; cortou -> "Imagem salva em Downloads (a tela é muito comprida: o fim ficou de fora)."; else -> "Imagem salva em Downloads" }
    } catch (e: OutOfMemoryError) {
        return false to "Faltou memória no celular para montar a imagem."
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        AppLog.e("TelaInteira", "Falha ao salvar a tela inteira", e)
        return false to "Não deu para salvar a tela."
    } finally {
        // Devolve a tela para onde a pessoa estava.
        if (voltar != 0f) estadoRolado?.dispatchRawDelta(-voltar)
    }
}

private suspend fun fotografar(view: View, r: Rect): Bitmap? {
    if (r.width() <= 0 || r.height() <= 0) return null
    val bmp = Bitmap.createBitmap(r.width(), r.height(), Bitmap.Config.ARGB_8888)
    val janela = view.context.atividade()?.window
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && janela != null) {
        val lugar = IntArray(2).also { view.getLocationInWindow(it) }
        val naJanela = Rect(r).apply { offset(lugar[0], lugar[1]) }
        if (CopiaApi26.copiar(janela, naJanela, bmp)) return bmp
    }
    // Android 7: desenha a própria tela na imagem.
    val tela = Canvas(bmp)
    tela.translate(-r.left.toFloat(), -r.top.toFloat())
    view.draw(tela)
    return bmp
}

/** Separado para o Android antigo nunca carregar classes que ele não tem. */
@RequiresApi(Build.VERSION_CODES.O)
private object CopiaApi26 {
    suspend fun copiar(janela: android.view.Window, r: Rect, bmp: Bitmap): Boolean = suspendCancellableCoroutine { c ->
        try {
            PixelCopy.request(janela, r, bmp, { res -> if (c.isActive) c.resume(res == PixelCopy.SUCCESS) }, Handler(Looper.getMainLooper()))
        } catch (_: IllegalArgumentException) {
            if (c.isActive) c.resume(false)
        }
    }
}

private fun gravarImagem(context: Context, nome: String, bmp: Bitmap): Boolean = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val valores = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, nome)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores)
        uri != null && context.contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) } == true
    } else {
        @Suppress("DEPRECATION")
        val pasta = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).apply { mkdirs() }
        // Android 7 a 9: sem a permissão de gravar na pasta pública, abre o "Compartilhar" para a pessoa guardar onde quiser.
        try {
            File(pasta, nome).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        } catch (_: java.io.IOException) {
            val bytes = java.io.ByteArrayOutputStream().also { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
            shareBinaryFile(context, bytes, nome, "image/png")
            true
        }
    }
} catch (e: Exception) {
    AppLog.e("TelaInteira", "Falha ao gravar '$nome'", e)
    false
}

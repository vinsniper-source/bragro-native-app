package com.bragro.mobile.ui.util

import android.graphics.Rect as RectAndroid
import android.os.Build
import android.os.CancellationSignal
import android.view.ScrollCaptureCallback
import android.view.ScrollCaptureSession
import android.view.View
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import java.util.WeakHashMap
import java.util.function.Consumer
import kotlin.math.roundToInt
import androidx.compose.foundation.lazy.LazyColumn as LazyColumnOriginal
import androidx.compose.foundation.verticalScroll as verticalScrollOriginal

/*
 * v588 -- print de tela inteira ("Capturar mais" / expandir a tela para baixo).
 *
 * O Android 12+ só mostra essa opção quando o app diz qual parte da tela rola. A versão do Compose
 * usada aqui (1.6) ainda não faz isso sozinha. Este arquivo faz: LazyColumn e verticalScroll daqui
 * têm os mesmos nomes e parâmetros dos originais e só acrescentam o aviso; as telas trocam apenas o
 * import. Tela com FLAG_SECURE (esconder prints) continua bloqueada pelo próprio Android.
 */

/** Uma área que rola: o estado da rolagem e onde ela está na tela. */
private class AreaRolavel(val estado: ScrollableState) {
    var lugar: LayoutCoordinates? = null

    fun retangulo(): RectAndroid? {
        val l = lugar?.takeIf { it.isAttached } ?: return null
        val b = l.boundsInRoot()
        return RectAndroid(b.left.roundToInt(), b.top.roundToInt(), b.right.roundToInt(), b.bottom.roundToInt())
            .takeIf { it.width() > 0 && it.height() > 0 }
    }
}

/** Áreas de cada janela (a tela principal e cada janela aberta por cima têm a sua). */
private val areasPorJanela = WeakHashMap<View, MutableList<AreaRolavel>>()

private fun Modifier.avisaRolagem(estado: ScrollableState): Modifier =
    composed {
        val view = LocalView.current
        val area = remember(estado) { AreaRolavel(estado) }
        DisposableEffect(view, area) {
            val lista = areasPorJanela.getOrPut(view) { mutableListOf() }
            lista.add(area)
            if (lista.size == 1 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) CapturaApi31.ligar(view, lista)
            onDispose {
                lista.remove(area)
                if (lista.isEmpty()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) CapturaApi31.desligar(view)
                    areasPorJanela.remove(view)
                }
            }
        }
        onGloballyPositioned { area.lugar = it }
    }

/** v589 -- a maior área que rola na janela, para o "Salvar tela inteira" (todas as versões do Android). */
internal fun maiorAreaRolavel(view: View): Pair<ScrollableState, RectAndroid>? =
    areasPorJanela[view].orEmpty().mapNotNull { a -> a.retangulo()?.let { a.estado to it } }
        .maxByOrNull { (_, r) -> r.width().toLong() * r.height() }

/** Separado para o Android antigo nunca carregar classes que ele não tem. */
@RequiresApi(Build.VERSION_CODES.S)
private object CapturaApi31 {
    fun ligar(view: View, areas: List<AreaRolavel>) = view.setScrollCaptureCallback(Captura(view, areas))
    fun desligar(view: View) = view.setScrollCaptureCallback(null)
}

/** Quanto rolar (em px, a partir do ponto onde a captura começou) para o trecho pedido ficar à vista. */
internal fun alvoDaRolagem(topo: Int, base: Int, atual: Float, alturaVista: Int): Float = when {
    topo >= atual && base <= atual + alturaVista -> atual
    topo < atual -> topo.toFloat()
    else -> (base - alturaVista).toFloat()
}

/** O trecho pedido, em posição dentro da área visível, já cortado no que realmente apareceu. */
internal fun trechoVisivel(topo: Int, base: Int, atual: Float, alturaVista: Int): Pair<Int, Int> =
    (topo - atual).roundToInt().coerceIn(0, alturaVista) to (base - atual).roundToInt().coerceIn(0, alturaVista)

@RequiresApi(Build.VERSION_CODES.S)
private class Captura(private val view: View, private val areas: List<AreaRolavel>) : ScrollCaptureCallback {
    private var area: AreaRolavel? = null
    private var limites = RectAndroid()
    private var rolado = 0f

    /** A maior área que ainda tem conteúdo escondido. */
    private fun escolher(): AreaRolavel? = areas
        .filter { it.estado.canScrollForward || it.estado.canScrollBackward }
        .maxByOrNull { a -> a.retangulo()?.let { it.width().toLong() * it.height() } ?: 0L }

    override fun onScrollCaptureSearch(signal: CancellationSignal, onReady: Consumer<RectAndroid>) {
        area = escolher()
        limites = area?.retangulo() ?: RectAndroid()
        onReady.accept(RectAndroid(limites)) // vazio = "não há o que expandir"
    }

    override fun onScrollCaptureStart(session: ScrollCaptureSession, signal: CancellationSignal, onReady: Runnable) {
        rolado = 0f
        onReady.run()
    }

    override fun onScrollCaptureImageRequest(
        session: ScrollCaptureSession,
        signal: CancellationSignal,
        captureArea: RectAndroid,
        onComplete: Consumer<RectAndroid>,
    ) {
        val a = area
        if (a == null || limites.isEmpty) { onComplete.accept(RectAndroid()); return }
        val altura = limites.height()
        val alvo = alvoDaRolagem(captureArea.top, captureArea.bottom, rolado, altura)
        if (alvo != rolado) rolado += a.estado.dispatchRawDelta(alvo - rolado)
        // Dois quadros: no primeiro a tela se arruma na nova posição, no segundo ela já está pronta.
        view.postOnAnimation {
            view.postOnAnimation {
                onComplete.accept(if (signal.isCanceled) RectAndroid() else desenhar(session, captureArea, altura))
            }
        }
    }

    private fun desenhar(session: ScrollCaptureSession, pedido: RectAndroid, altura: Int): RectAndroid {
        val (topo, base) = trechoVisivel(pedido.top, pedido.bottom, rolado, altura)
        if (topo >= base) return RectAndroid() // acabou o conteúdo
        return try {
            val tela = session.surface.lockHardwareCanvas()
            try {
                tela.translate(-(pedido.left + limites.left).toFloat(), -(topo + limites.top).toFloat())
                view.rootView.background?.let { tela.drawColor(corDoFundo(it)) }
                view.draw(tela)
            } finally {
                session.surface.unlockCanvasAndPost(tela)
            }
            val desvio = rolado.roundToInt()
            RectAndroid(pedido.left, topo + desvio, pedido.right, base + desvio)
        } catch (_: Exception) {
            RectAndroid()
        }
    }

    private fun corDoFundo(d: android.graphics.drawable.Drawable): Int =
        (d as? android.graphics.drawable.ColorDrawable)?.color ?: android.graphics.Color.TRANSPARENT

    override fun onScrollCaptureEnd(onReady: Runnable) {
        // Devolve a tela para onde o usuário estava.
        area?.let { if (rolado != 0f) it.estado.dispatchRawDelta(-rolado) }
        rolado = 0f
        area = null
        onReady.run()
    }
}

/** Igual ao verticalScroll do Compose, avisando o Android que esta área rola. */
fun Modifier.verticalScroll(
    state: ScrollState,
    enabled: Boolean = true,
    flingBehavior: FlingBehavior? = null,
    reverseScrolling: Boolean = false,
): Modifier = this.avisaRolagem(state).verticalScrollOriginal(state, enabled, flingBehavior, reverseScrolling)

/** Igual à LazyColumn do Compose, avisando o Android que esta área rola. */
@Composable
fun LazyColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical = if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    flingBehavior: FlingBehavior = ScrollableDefaults.flingBehavior(),
    userScrollEnabled: Boolean = true,
    content: LazyListScope.() -> Unit,
) = LazyColumnOriginal(
    modifier = modifier.avisaRolagem(state),
    state = state,
    contentPadding = contentPadding,
    reverseLayout = reverseLayout,
    verticalArrangement = verticalArrangement,
    horizontalAlignment = horizontalAlignment,
    flingBehavior = flingBehavior,
    userScrollEnabled = userScrollEnabled,
    content = content,
)

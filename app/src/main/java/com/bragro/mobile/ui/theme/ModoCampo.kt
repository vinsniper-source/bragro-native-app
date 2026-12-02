package com.bragro.mobile.ui.theme

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** v450 (mockup aprovado, item 1A) -- Modo campo: alto contraste para sol
 * forte (fundo preto, letra branca), letra e toques maiores (luva).
 * Liga em Configurações; vale só neste celular. */
object ModoCampo {
    private const val PREFS = "bragro_modo_campo"
    private const val KEY = "ativo"
    private val _ativo = MutableStateFlow(false)
    val ativo: StateFlow<Boolean> = _ativo.asStateFlow()
    private var carregado = false

    fun carregar(context: Context) {
        if (carregado) return
        carregado = true
        _ativo.value = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY, false)
    }

    fun definir(context: Context, valor: Boolean) {
        _ativo.value = valor
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY, valor).apply()
    }

    /** Escala aplicada ao LocalDensity: 48 dp viram ~62 dp (alvo de 64 dp do mockup). */
    const val ESCALA_TOQUE = 1.3f
    /** Escala extra só da letra. */
    const val ESCALA_LETRA = 1.1f

    val cores: ColorScheme = darkColorScheme(
        primary = Color(0xFF7FE0A0),
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF1F3A2A),
        onPrimaryContainer = Color.White,
        secondary = Color(0xFFFFD54F),
        onSecondary = Color.Black,
        tertiary = Color(0xFF9CC8FF),
        error = Color(0xFFFFA040),
        onError = Color.Black,
        errorContainer = Color(0xFF4A2A00),
        onErrorContainer = Color.White,
        background = Color.Black,
        onBackground = Color.White,
        surface = Color.Black,
        onSurface = Color.White,
        surfaceVariant = Color.Black,
        onSurfaceVariant = Color(0xFFE6E6E6),
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color.Black,
        surfaceContainer = Color.Black,
        surfaceContainerHigh = Color(0xFF111111),
        surfaceContainerHighest = Color(0xFF111111),
        surfaceDim = Color.Black,
        surfaceBright = Color(0xFF111111),
        outline = Color.White,
        outlineVariant = Color(0xFFBDBDBD),
    )
}

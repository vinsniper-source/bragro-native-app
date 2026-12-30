package com.bragro.mobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * v590 (mockup "visual novo completo" aprovado, igual à plataforma) -- cada tela usa a cor da sua categoria.
 * Escuro: cor forte sobre o fundo preto. Claro (opção 1, "cores claras"): a versão clara da mesma cor, com
 * letra escura. Sem relevo e sem contorno: quem separa os blocos é a cor.
 */
data class CoresCategoria(
    /** Bloco principal (título, número grande, faixa do valor) e a letra em cima dele. */
    val principal: Color, val texto: Color,
    /** Quadradinho do ícone e trilho de barra. */
    val quadro: Color,
    /** Bloco de apoio e registro. */
    val apoio: Color,
    /** Campo de preencher. */
    val poco: Color,
    /** Tom mais fundo (gráfico, cabeçalho de tabela). */
    val fundo: Color,
    /** Botão em cima do bloco principal. */
    val botao: Color,
    val linha: Color,
    /** A cor forte da categoria, igual nos dois modos. */
    val forte: Color,
    val escuro: Boolean,
)

private class Base(val forte: Long, val claro: Long, val quadroEscuro: Long, val quadroClaro: Long)
private val BASES = mapOf(
    "financeiro" to Base(0xFF0E5468, 0xFFBFE2EC, 0xFF0E5468, 0xFFA5D3E0),
    "campo" to Base(0xFF0D3B20, 0xFFBFE5C8, 0xFF1B7F3F, 0xFFA8E0B6),
    "pecuaria" to Base(0xFF8C6A1E, 0xFFF0DDAA, 0xFF8C6A1E, 0xFFE6CC85),
    "estoque" to Base(0xFF6B4527, 0xFFEBD3B8, 0xFF7A4F2C, 0xFFDDBF9E),
    "frota" to Base(0xFF24503A, 0xFFCFE6D8, 0xFF2F6B4D, 0xFFB6D8C3),
    "pessoas" to Base(0xFF2A66A8, 0xFFC6DCF7, 0xFF2A66A8, 0xFFAFCDF0),
    "sistema" to Base(0xFF3F4E6B, 0xFFD3DAE8, 0xFF4A5A78, 0xFFBCC7DB),
    // Só no Início:
    "custos" to Base(0xFF2B3038, 0xFFDCE2EA, 0xFF4A525E, 0xFFB7C0CC),
    "vendas" to Base(0xFF1B7F3F, 0xFFA8E0B6, 0xFF156B34, 0xFF95D6A6),
    "cambio" to Base(0xFF1F3F6B, 0xFFCDDBF3, 0xFF2F5486, 0xFFB4C8EA),
)
private val LETRA = Color(0xFF13271B)
val AmareloAtencao = Color(0xFFFFC94D)
val LetraAmarelo = Color(0xFF221700)
val LaranjaExcluir = Color(0xFFE9781C)
val LetraLaranja = Color(0xFF1E0E00)

fun coresDaCategoria(id: String, escuro: Boolean): CoresCategoria {
    if (id == "clima") return if (escuro) CoresCategoria(AmareloAtencao, LetraAmarelo, Color(0xFFF0B52E), Color(0xFFF0B52E), Color(0xFFF0B52E), Color(0xFFF0B52E), LetraAmarelo.copy(alpha = 0.14f), Color(0xFFC79424), AmareloAtencao, true)
    else CoresCategoria(Color(0xFFFFD465), LetraAmarelo, Color(0xFFFFE6A3), Color(0xFFFFE6A3), Color(0xFFFFE6A3), Color(0xFFFFE6A3), Color.White.copy(alpha = 0.5f), Color(0xFFC79424), AmareloAtencao, false)
    val b = BASES[id] ?: BASES.getValue("campo")
    val f = Color(b.forte)
    return if (escuro) CoresCategoria(
        principal = f, texto = Color.White, quadro = Color(b.quadroEscuro), apoio = lerp(Color.Black, f, 0.32f), poco = lerp(Color.Black, f, 0.62f),
        fundo = lerp(Color.Black, f, 0.62f), botao = Color.Black.copy(alpha = 0.24f), linha = lerp(Color.White, f, 0.72f), forte = f, escuro = true,
    ) else CoresCategoria(
        principal = Color(b.claro), texto = LETRA, quadro = Color(b.quadroClaro), apoio = lerp(Color.White, f, 0.15f), poco = Color.White,
        fundo = lerp(Color(b.claro), f, 0.14f), botao = Color.White.copy(alpha = 0.6f), linha = lerp(Color.White, f, 0.26f), forte = f, escuro = false,
    )
}

val LocalCategoria = compositionLocalOf { "campo" }

/** Cores da categoria em volta (ou de [id]). */
@Composable
fun cores(id: String = LocalCategoria.current): CoresCategoria = coresDaCategoria(id, MaterialTheme.colorScheme.background.luminance() < 0.5f)

/** Campo automático: verde (letra, fundo). */
@Composable
fun corAutomatico(): Pair<Color, Color> = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color.White to Color(0xFF1B7F3F) else LETRA to Color(0xFFA8E0B6)

/** Aplica a cor da categoria em tudo o que está dentro (blocos, campos, listas e janelas). */
@Composable
fun TemaCategoria(id: String, conteudo: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val c = cores(id)
    val letra = if (c.escuro) Color.White else LETRA
    val novo = cs.copy(
        primary = if (c.escuro) Color(0xFF8CF5AC) else Color(0xFF14602A), onPrimary = if (c.escuro) Color(0xFF0D3B20) else Color.White,
        primaryContainer = c.quadro, onPrimaryContainer = letra, secondaryContainer = c.quadro, onSecondaryContainer = letra,
        surface = c.apoio, surfaceTint = c.apoio, surfaceVariant = c.poco, surfaceBright = c.poco, surfaceContainerLowest = c.apoio, surfaceContainerLow = c.apoio, surfaceContainer = c.apoio,
        surfaceContainerHigh = cs.background, surfaceContainerHighest = c.poco,
        outline = c.linha, outlineVariant = lerp(c.apoio, c.linha, 0.45f),
        onBackground = letra, onSurface = letra, onSurfaceVariant = letra,
        error = if (c.escuro) Color(0xFFFF9F55) else Color(0xFFA04606),
    )
    CompositionLocalProvider(LocalCategoria provides id) { MaterialTheme(colorScheme = novo, content = conteudo) }
}

/** Dentro do bloco principal: letra e ícones na cor que combina com ele. */
@Composable
fun NoBlocoPrincipal(c: CoresCategoria = cores(), conteudo: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    MaterialTheme(colorScheme = cs.copy(onSurface = c.texto, onSurfaceVariant = c.texto, onBackground = c.texto, primary = c.texto, outlineVariant = c.linha)) {
        CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides c.texto, content = conteudo)
    }
}

/** Categoria de um módulo (mesma divisão do menu da plataforma). */
fun categoriaDoModulo(id: String): String = when (id) {
    "safra", "operacoes", "colheita", "romaneios", "pragas", "receituarios", "clima", "fieldview", "pivos", "drone", "prescricao", "prescricao_novo", "planejamentosafra",
    "romaneio_quick", "praga_foto", "colheita_qr", "passaporte", "login", "home", "fazendas" -> "campo"
    "pecuaria", "pastagem", "pecuaria_cadastro" -> "pecuaria"
    "estoque", "silos", "controleinsumos", "controle_insumos", "reconciliacao_estoque" -> "estoque"
    "frota", "frota_qr" -> "frota"
    "rh", "maodeobra", "controleinterno" -> "pessoas"
    "settings", "seguranca", "base_de_dados", "csv_import", "painel_dono" -> "sistema"
    else -> "financeiro"
}

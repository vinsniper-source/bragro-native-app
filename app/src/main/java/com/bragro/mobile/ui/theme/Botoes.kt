package com.bragro.mobile.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * v580 (regra geral) -- os botões com texto são blocos em relevo (3D), como as opções:
 * o principal em verde claro, o secundário branco. Substituem os do Material no app todo.
 */
@Composable
private fun BotaoRelevo(onClick: () -> Unit, modifier: Modifier, enabled: Boolean, principal: Boolean, corTexto: Color, contentPadding: PaddingValues, content: @Composable RowScope.() -> Unit) {
    val forma = RoundedCornerShape(15.dp)
    val (texto, fundo) = if (principal) LetraAmarelo to AmareloAtencao else MaterialTheme.colorScheme.onSurface to cores().poco
    val cor = (if (corTexto == Color.Unspecified) texto else corTexto).let { if (enabled) it else it.copy(alpha = 0.5f) }
    CompositionLocalProvider(LocalContentColor provides cor) {
        ProvideTextStyle(MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = cor)) {
            Row(
                modifier.then(haloBloco(forma, if (principal) 0 else -1)).clip(forma).background(fundo).clickable(enabled = enabled, onClick = onClick)
                    .heightIn(min = 48.dp).padding(contentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

private val RECUO = PaddingValues(horizontal = 14.dp, vertical = 8.dp)

@Composable
fun Button(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, contentPadding: PaddingValues = RECUO, content: @Composable RowScope.() -> Unit) =
    BotaoRelevo(onClick, modifier, enabled, true, Color.Unspecified, contentPadding, content)

@Composable
fun OutlinedButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, corTexto: Color = Color.Unspecified, destaque: Boolean = false, contentPadding: PaddingValues = RECUO, content: @Composable RowScope.() -> Unit) =
    BotaoRelevo(onClick, modifier, enabled, destaque, corTexto, contentPadding, content)

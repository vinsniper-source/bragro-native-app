package com.bragro.mobile.ui.domain

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.DicaInfo
import com.bragro.mobile.ui.theme.LocalRotuloCampo
import com.bragro.mobile.ui.theme.campo3d

/** Nomes que não cabiam em uma linha. */
private val NOMES_CURTOS = mapOf(
    "Recalcular automaticamente pela cotação" to "Recalcular pela cotação do dia",
    "Despesa Fixa (repete todo mês)" to "Despesa fixa todo mês",
    "Entra na Declaração / Livro Caixa" to "Entra no Livro Caixa",
    "Devolução de Embalagens (INPEV)" to "Devolução de embalagens",
)

/** v585 (mockup aprovado, itens 6 e 9, regra geral) -- campo de marcar: ícone, nome e bolinha na mesma
 * linha, dentro de um bloco; tocar em qualquer ponto marca ou desmarca. */
@Composable
fun MarcaLinha(nome: String, marcado: Boolean, onMudar: (Boolean) -> Unit, modifier: Modifier = Modifier, dica: String? = null) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().then(campo3d(tomPedido = if (marcado) 0 else -1)).clickable(role = Role.Checkbox, onClickLabel = if (marcado) "Desmarcar" else "Marcar") { onMudar(!marcado) }
            .heightIn(min = 46.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            CompositionLocalProvider(LocalRotuloCampo provides true) {
                Text(NOMES_CURTOS[nome] ?: nome, modifier = Modifier.weight(1f, fill = false), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (marcado) cs.primary else cs.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (!dica.isNullOrBlank()) DicaInfo(dica)
        }
        IconeNegrito(
            if (marcado) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = if (marcado) "Marcado" else "Desmarcado", tint = if (marcado) cs.primary else cs.onSurfaceVariant, size = 22.dp,
        )
    }
}

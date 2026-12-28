package com.bragro.mobile.ui.domain

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.campo3d

/* v583 (mockup aprovado) -- peças das telas de imposto, notas recebidas e Passaporte da carga. */

/** Situação: ícone + palavra colorida. tom 0 verde, 1 amarelo, 2 laranja. */
@Composable
fun SituacaoTexto(texto: String, tom: Int, icone: ImageVector = if (tom == 0) Icons.Outlined.CheckCircle else Icons.Outlined.Schedule) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        IconeNegrito(icone, contentDescription = null, tint = corStatus(tom), size = 18.dp)
        Text(texto, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = corStatus(tom), maxLines = 1, softWrap = false)
    }
}

/** Opção em bloco 3D com ✓ no círculo quando escolhida. */
@Composable
fun OpcaoBloco(titulo: String, sub: String, escolhida: Boolean, onClick: () -> Unit) {
    val verde = MaterialTheme.colorScheme.primary
    Row(
        Modifier.fillMaxWidth().then(campo3d(tomPedido = if (escolhida) 0 else -1)).clickable(role = Role.RadioButton, onClick = onClick).heightIn(min = 56.dp).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(titulo, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, color = if (escolhida) verde else MaterialTheme.colorScheme.onSurface)
            Text(sub, fontSize = 12.5.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconeNegrito(if (escolhida) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked, contentDescription = if (escolhida) "Escolhida" else "Não escolhida", tint = if (escolhida) verde else MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
    }
}

/** Valor que o BRAgro preenche sozinho: verde com ⚡. */
@Composable
fun CampoAutomatico(nome: String, valor: String, modifier: Modifier = Modifier) {
    val verde = MaterialTheme.colorScheme.primary
    Row(modifier.then(campo3d(tomPedido = 0)).padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            androidx.compose.runtime.CompositionLocalProvider(com.bragro.mobile.ui.theme.LocalRotuloCampo provides true) { Text(nome, fontSize = 11.5.sp, lineHeight = 14.sp, color = verde, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            Text(valor, fontSize = 14.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold, color = verde)
        }
        IconeNegrito(Icons.Outlined.Bolt, contentDescription = "Automático", tint = verde, size = 16.dp)
    }
}

/** Abas em bloco 3D (a escolhida em verde). */
@Composable
fun AbasBloco(abas: List<Pair<ImageVector, String>>, escolhida: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        abas.forEachIndexed { i, (icone, nome) ->
            val cor = if (i == escolhida) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            Row(
                Modifier.weight(1f).then(campo3d(tomPedido = if (i == escolhida) 0 else -1)).clickable(role = Role.Tab) { onSelect(i) }.heightIn(min = 44.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
            ) {
                IconeNegrito(icone, contentDescription = null, tint = cor, size = 18.dp)
                Text(nome, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = cor, maxLines = 1)
            }
        }
    }
}

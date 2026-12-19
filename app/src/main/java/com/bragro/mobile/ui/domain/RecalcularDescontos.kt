package com.bragro.mobile.ui.domain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Discount
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bragro.mobile.data.repo.ExtrasRepository
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import kotlinx.coroutines.launch
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** v492 (plataforma v452/v528, pendência 1) -- Romaneios: % Recalcular descontos (umidade e
 * impureza) dos romaneios e colheitas já lançados com a regra nova. Primeiro mostra quantos
 * mudam; só grava no ✓. Só dono/administrador (o servidor confere). */
@Composable
fun RecalcularDescontosApp(onFeito: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    val scope = rememberCoroutineScope()
    var aberto by remember { mutableStateOf(false) }
    var estado by remember { mutableStateOf("carregando") } // carregando | pronto | aplicando | feito | erro
    var romaneios by remember { mutableStateOf(0) }
    var totalRom by remember { mutableStateOf(0) }
    var colheitas by remember { mutableStateOf(0) }
    var totalCol by remember { mutableStateOf(0) }
    var kgAMais by remember { mutableStateOf(0) }
    var mensagem by remember { mutableStateOf<String?>(null) }

    BotaoTopo(onClick = { aberto = true }, descricao = "Recalcular descontos (umidade e impureza)") {
        IconeNegrito(Icons.Outlined.Discount, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
    }
    if (!aberto) return
    LaunchedEffect(Unit) {
        estado = "carregando"; mensagem = null
        repo.run("romaneio_recalc_previa")
            .onSuccess { r ->
                val o = r?.jsonObject
                romaneios = o?.get("romaneios")?.jsonPrimitive?.intOrNull ?: 0
                totalRom = o?.get("totalRomaneios")?.jsonPrimitive?.intOrNull ?: 0
                colheitas = o?.get("colheitas")?.jsonPrimitive?.intOrNull ?: 0
                totalCol = o?.get("totalColheitas")?.jsonPrimitive?.intOrNull ?: 0
                kgAMais = o?.get("kgComercialAMais")?.jsonPrimitive?.intOrNull ?: 0
                estado = "pronto"
            }
            .onFailure { estado = "erro" }
    }
    val nada = romaneios == 0 && colheitas == 0
    AlertDialog(
        onDismissRequest = { aberto = false },
        title = {
            TituloJanela("Recalcular descontos", onFechar = { aberto = false }, divisoria = true, dica = "Regra nova: desconta só o que passa de 14% de umidade e 1% de impureza; tonelada vira sacas (t × 1000 ÷ 60).") {
                if (estado == "pronto" && !nada) IconButton(onClick = {
                    estado = "aplicando"
                    scope.launch {
                        repo.run("romaneio_recalc_aplicar")
                            .onSuccess { r ->
                                val o = r?.jsonObject
                                val nr = o?.get("romaneios")?.jsonPrimitive?.intOrNull ?: 0
                                val nc = o?.get("colheitas")?.jsonPrimitive?.intOrNull ?: 0
                                mensagem = "$nr romaneio(s) e $nc colheita(s) recalculados."
                                estado = "feito"
                                onFeito()
                            }
                            .onFailure { mensagem = it.message ?: "Não foi possível recalcular agora."; estado = "erro" }
                    }
                }) {
                    IconeNegrito(Icons.Outlined.CheckCircle, contentDescription = "Recalcular", tint = MaterialTheme.colorScheme.primary, size = 22.dp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                when (estado) {
                    "carregando" -> Text("Conferindo lançamentos…", style = MaterialTheme.typography.bodySmall)
                    "aplicando" -> Text("Recalculando…", style = MaterialTheme.typography.bodySmall)
                    "erro" -> Text(mensagem ?: "Não foi possível conferir agora. Só o dono ou administrador pode recalcular.", color = corAtencao(), style = MaterialTheme.typography.bodySmall)
                    else -> {
                        Text("Romaneios que mudam: $romaneios de $totalRom", fontWeight = FontWeight.SemiBold)
                        Text("Colheitas que mudam: $colheitas de $totalCol", fontWeight = FontWeight.SemiBold)
                        if (kgAMais != 0) Text("Peso comercial dos romaneios: ${if (kgAMais > 0) "+" else ""}${"%,d".format(java.util.Locale("pt", "BR"), kgAMais)} kg no total.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (nada && estado == "pronto") Text("Nada a recalcular: tudo já segue a regra nova.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        if (mensagem != null) Text(mensagem!!, color = MaterialTheme.colorScheme.primary)
                        Text("Cada alteração fica no histórico do lançamento.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = {},
    )
}

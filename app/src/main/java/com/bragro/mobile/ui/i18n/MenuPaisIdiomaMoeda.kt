package com.bragro.mobile.ui.i18n

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import com.bragro.mobile.ui.theme.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import com.bragro.mobile.ui.theme.IconeForte as Icon
import androidx.compose.material3.MaterialTheme
import com.bragro.mobile.ui.theme.LinhaTextField as OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.outlined.Close
import androidx.compose.ui.unit.sp

/**
 * v1.6.13 (mockup v114) -- menu País · Idioma · Exibir valores em · Conversor,
 * igual ao da plataforma (components/layout/currency-menu.tsx). Usado no
 * login e em Configurações.
 */
@Composable
fun MenuPaisIdiomaMoeda(modifier: Modifier = Modifier) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var aberto by remember { mutableStateOf(false) }
    val idioma = Idioma
    val moeda = MoedaApp
    // v590 (mockup aprovado) -- vira janela, com botões grandes e o conversor embaixo.
    Box(modifier) { com.bragro.mobile.ui.login.AtalhoLogin(com.bragro.mobile.ui.domain.IconeMoedas, moeda.sigla, "financeiro", "País, idioma e moeda") { aberto = true } }
    if (aberto) com.bragro.mobile.ui.theme.TemaCategoria("financeiro") {
        com.bragro.mobile.ui.theme.JanelaApp(
            onDismissRequest = { aberto = false },
            confirmButton = {},
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    com.bragro.mobile.ui.domain.IconeNegrito(com.bragro.mobile.ui.domain.IconeMoedas, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, size = 22.dp)
                    Text("País, idioma e moeda", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    com.bragro.mobile.ui.domain.IconeNegrito(androidx.compose.material.icons.Icons.Outlined.Close, contentDescription = "Fechar", tint = MaterialTheme.colorScheme.onSurface, size = 22.dp, modifier = Modifier.clickable { aberto = false })
                }
            },
            text = {
                Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    @Composable
                    fun titulo(t: String) = Text(t, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                    @Composable
                    fun opcoes(itens: List<Pair<String, String>>, atual: String, escolher: (String) -> Unit) = Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itens.forEach { (cod, nome) -> com.bragro.mobile.ui.login.BotaoEscolha(nome, atual == cod, Modifier.weight(1f)) { if (atual != cod) escolher(cod) } }
                    }
                    titulo("País")
                    opcoes(listOf("BR" to "Brasil", "AR" to "Argentina"), idioma.pais) { idioma.definirPais(ctx, it) }
                    titulo("Idioma")
                    opcoes(listOf("pt" to "Português (Brasil)", "es" to "Español"), idioma.codigo) { idioma.definir(ctx, it) }
                    titulo(if (idioma.espanhol) "Mostrar valores en" else "Exibir valores em")
                    opcoes(listOf("BRL" to "Real (R$)", "USD" to "Dólar (U\$D)", "ARS" to "Peso (ARS)"), moeda.codigo) { moeda.definir(ctx, it) }
                    titulo("Conversor")
                    var valor by remember { mutableStateOf("1000") }
                    var de by remember { mutableStateOf("BRL") }
                    OutlinedTextField(
                        label = { Text("Valor") },
                        value = valor, onValueChange = { valor = it }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    opcoes(listOf("BRL" to "BRL", "USD" to "U\$D", "ARS" to "ARS"), de) { de = it }
                    val n = valor.replace(".", "").replace(",", ".").toDoubleOrNull()
                    com.bragro.mobile.ui.domain.GradeValores(listOf("BRL", "USD", "ARS").filter { it != de }.map { c -> (if (c == "USD") "U\$D" else c) to (n?.let { moeda.converter(it, de, c) }?.let { moeda.comCodigo(it, c) } ?: "—") })
                    if (moeda.usdBrl == null) Text("Cotação disponível depois de abrir o Início.", fontSize = 13.sp)
                }
            },
        )
    }
}

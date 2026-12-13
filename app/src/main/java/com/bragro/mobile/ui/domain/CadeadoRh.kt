package com.bragro.mobile.ui.domain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.bragro.mobile.data.RhLiberacao
import com.bragro.mobile.data.repo.ExtrasRepository
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.JanelaApp as AlertDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

/** v473 (mockup aprovado, igual à plataforma v502) -- 👁 na linha do título do
 *  RH: pede a senha da conta e mostra CPF, folha, banco e contato por 10
 *  minutos; o 👁 riscado oculta de novo na hora. Sem a senha, o servidor
 *  devolve esses campos como •••••• e mantém o valor salvo ao editar. */
@Composable
fun CadeadoRhApp(onMudou: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { ExtrasRepository(context) }
    val scope = rememberCoroutineScope()
    var pode by remember { mutableStateOf(false) }
    var restante by remember { mutableStateOf(RhLiberacao.restanteMs()) }
    var aberto by remember { mutableStateOf(false) }
    var senha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        repo.run("rh_status").onSuccess { pode = it?.jsonObject?.get("pode")?.jsonPrimitive?.booleanOrNull == true }
    }
    // Quando os 10 minutos acabam, oculta e recarrega a lista.
    LaunchedEffect(restante) {
        if (restante > 0) {
            delay(restante + 500)
            RhLiberacao.limpar()
            restante = 0L
            onMudou()
        }
    }
    if (!pode) return
    val liberado = restante > 0
    BotaoTopo(onClick = {
        if (liberado) { RhLiberacao.limpar(); restante = 0L; onMudou() }
        else { senha = ""; erro = null; aberto = true }
    }, descricao = if (liberado) "Ocultar dados sensíveis" else "Mostrar dados sensíveis") {
        IconeNegrito(if (liberado) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.primary, size = 22.dp)
    }
    if (aberto) {
        fun liberar() {
            if (senha.isBlank() || busy) return
            busy = true
            scope.launch {
                repo.run("rh_liberar", senha = senha)
                    .onSuccess { r ->
                        val o = r?.jsonObject
                        val token = o?.get("token")?.jsonPrimitive?.contentOrNull
                        if (o?.get("ok")?.jsonPrimitive?.booleanOrNull == true && token != null) {
                            RhLiberacao.liberar(token, o["validadeMs"]?.jsonPrimitive?.longOrNull ?: 600_000L)
                            restante = RhLiberacao.restanteMs()
                            aberto = false
                            onMudou()
                        } else erro = o?.get("erro")?.jsonPrimitive?.contentOrNull ?: "Senha incorreta."
                    }
                    .onFailure { erro = it.message ?: "Não foi possível conferir a senha." }
                busy = false
            }
        }
        AlertDialog(
            onDismissRequest = { aberto = false },
            title = {
                TituloJanela("Confirme sua senha", onFechar = { aberto = false }) {
                    IconButton(onClick = { liberar() }, enabled = !busy && senha.isNotBlank()) {
                        IconeNegrito(Icons.Outlined.LockOpen, contentDescription = "Liberar", tint = MaterialTheme.colorScheme.primary, size = 22.dp)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Digite a senha da sua conta para ver e editar CPF, salário, folha, dados bancários e contato. Fica liberado por 10 minutos.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = senha,
                        onValueChange = { senha = it },
                        singleLine = true,
                        label = { Text("Senha") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    erro?.let { Text(it, color = corAtencao(), style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {},
        )
    }
}

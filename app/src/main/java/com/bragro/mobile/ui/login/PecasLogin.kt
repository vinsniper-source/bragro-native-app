package com.bragro.mobile.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bragro.mobile.ui.domain.IconeNegrito
import com.bragro.mobile.ui.i18n.Text
import com.bragro.mobile.ui.theme.AmareloAtencao
import com.bragro.mobile.ui.theme.LetraAmarelo
import com.bragro.mobile.ui.theme.cores

/** v590 (mockup aprovado) -- atalho do login: bloco colorido com o nome embaixo. */
@Composable
fun AtalhoLogin(icone: ImageVector, nome: String, categoria: String, descricao: String = nome, onClick: () -> Unit) {
    val c = cores(categoria)
    Column(
        Modifier.widthIn(min = 62.dp).clip(RoundedCornerShape(14.dp)).clickable(onClickLabel = descricao) { onClick() }.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(c.quadro), contentAlignment = Alignment.Center) {
            IconeNegrito(icone, contentDescription = descricao, tint = c.texto, size = 23.dp)
        }
        Text(nome, fontSize = 12.5.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
    }
}

/** v590 -- botão grande com ícone e nome (amarelo = principal). */
@Composable
fun BotaoGrande(texto: String, icone: ImageVector?, modifier: Modifier = Modifier, principal: Boolean = false, enabled: Boolean = true, carregando: Boolean = false, fundo: androidx.compose.ui.graphics.Color? = null, cor: androidx.compose.ui.graphics.Color? = null, onClick: () -> Unit) {
    val c = cores()
    val corT = cor ?: if (principal) LetraAmarelo else MaterialTheme.colorScheme.onSurface
    Row(
        modifier.heightIn(min = 56.dp).clip(RoundedCornerShape(16.dp)).background(fundo ?: if (principal) AmareloAtencao else c.apoio).clickable(enabled = enabled && !carregando) { onClick() }.padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        if (carregando) CircularProgressIndicator(Modifier.size(20.dp), color = corT, strokeWidth = 2.5.dp)
        else if (icone != null) IconeNegrito(icone, contentDescription = null, tint = corT, size = 20.dp)
        Text(texto, fontSize = 15.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, color = corT, textAlign = TextAlign.Center)
    }
}

/** v590 -- opção de escolher: cheia e com ✓ quando é a atual. */
@Composable
fun BotaoEscolha(texto: String, escolhido: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = cores()
    val cor = if (escolhido) c.texto else MaterialTheme.colorScheme.onSurface
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp)).background(if (escolhido) c.principal else c.apoio).clickable { onClick() }.padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        if (escolhido) IconeNegrito(Icons.Outlined.CheckCircle, contentDescription = null, tint = cor, size = 17.dp)
        Text(texto, fontSize = 14.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold, color = cor, textAlign = TextAlign.Center)
    }
}

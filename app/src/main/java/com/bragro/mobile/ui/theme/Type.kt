package com.bragro.mobile.ui.theme

import com.bragro.mobile.R
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

// v588 (mockup aprovado) -- fonte Inter, a mesma da imagem aprovada e da plataforma. Os arquivos vão
// DENTRO do app (res/font, licença SIL Open Font 1.1, The Inter Project): abre igual sem internet.
val FonteApp = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

// Aplica a fonte em TODOS os estilos do Typography padrao do Material3
// (Typography() sem argumentos ja tem os tamanhos/pesos corretos pra cada
// papel -- displayLarge, titleMedium, bodySmall etc. -- so a fontFamily
// muda). Mais simples e menos propenso a erro do que redeclarar cada
// TextStyle na mao.
private val defaultTypography = Typography()
val AppTypography = Typography(
    displayLarge = defaultTypography.displayLarge.copy(fontFamily = FonteApp),
    displayMedium = defaultTypography.displayMedium.copy(fontFamily = FonteApp),
    displaySmall = defaultTypography.displaySmall.copy(fontFamily = FonteApp),
    headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = FonteApp),
    headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = FonteApp),
    headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = FonteApp),
    titleLarge = defaultTypography.titleLarge.copy(fontFamily = FonteApp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold), // v284 -- título do topo sempre em negrito
    titleMedium = defaultTypography.titleMedium.copy(fontFamily = FonteApp),
    titleSmall = defaultTypography.titleSmall.copy(fontFamily = FonteApp),
    bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = FonteApp),
    bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = FonteApp),
    bodySmall = defaultTypography.bodySmall.copy(fontFamily = FonteApp),
    labelLarge = defaultTypography.labelLarge.copy(fontFamily = FonteApp),
    labelMedium = defaultTypography.labelMedium.copy(fontFamily = FonteApp),
    labelSmall = defaultTypography.labelSmall.copy(fontFamily = FonteApp),
)

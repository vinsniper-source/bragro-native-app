package com.bragro.mobile.ui.login

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * v590 (mockup aprovado, igual à plataforma) -- logo no estilo novo, em desenho (nítida em qualquer tamanho):
 * letra grossa verde no claro e branca no escuro, e o losango simplificado no lugar do "o". Argentina: ARGro,
 * com o losango nas cores da bandeira.
 */
@Composable
fun MarcaBRAgro(modifier: Modifier = Modifier) {
    val argentina = com.bragro.mobile.ui.i18n.Idioma.argentina
    val cor = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color.White else Color(0xFF0D3B20)
    val letras = remember(argentina) { PathParser().parsePathString(if (argentina) LETRAS_AR else LETRAS_BR).toPath() }
    val largura = if (argentina) 328f else 373f
    val nome = if (argentina) "ARGro" else "BRAgro"
    Canvas(modifier.aspectRatio(largura / 97f, matchHeightConstraintsFirst = true).semantics { contentDescription = nome }) {
        val e = size.height / 97f
        scale(e, e, Offset.Zero) {
            translate(if (argentina) 0f else -5f, -8f) {
                drawPath(letras, cor)
                translate(if (argentina) 233f else 283f, 6f) { scale(1.02f, 1.02f, Offset.Zero) { losango(argentina) } }
            }
        }
    }
}

private fun losangoContorno(): Path {
    // quadrado de 68 com cantos de 15, girado 45 graus em volta do centro (50, 50)
    val p = Path().apply { addRoundRect(RoundRect(16f, 16f, 84f, 84f, CornerRadius(15f, 15f))) }
    val m = androidx.compose.ui.graphics.Matrix().apply { translate(50f, 50f); rotateZ(45f); translate(-50f, -50f) }
    p.transform(m)
    return p
}

private fun DrawScope.losango(argentina: Boolean) = clipPath(losangoContorno()) {
    if (argentina) {
        drawRect(Color(0xFF74ACDF), Offset.Zero, Size(100f, 100f))
        drawRect(Color.White, Offset(0f, 33f), Size(100f, 34f))
        drawCircle(Color(0xFFF6B40E), 13f, Offset(50f, 50f))
    } else {
        drawRect(Color(0xFF2A66A8), Offset.Zero, Size(100f, 100f))
        drawCircle(Color(0xFFFFC94D), 19f, Offset(50f, 45f))
        drawPath(Path().apply { moveTo(-2f, 62f); cubicTo(22f, 44f, 78f, 44f, 102f, 62f); lineTo(102f, 104f); lineTo(-2f, 104f); close() }, Color(0xFF1B7F3F))
        val linhas = Path().apply {
            moveTo(50f, 57f); lineTo(50f, 104f)
            moveTo(36f, 59f); cubicTo(31f, 72f, 24f, 86f, 12f, 102f)
            moveTo(64f, 59f); cubicTo(69f, 72f, 76f, 86f, 88f, 102f)
        }
        drawPath(linhas, Color(0xFFA6E3B4), style = Stroke(5.5f, cap = StrokeCap.Round))
    }
}

// Letras em desenho (Inter ExtraBold), as mesmas da plataforma.
private const val LETRAS_BR = "M5.7 84V11.2H35.8Q44 11.2 49.5 13.6Q55 15.9 57.7 20.1Q60.5 24.2 60.5 29.7Q60.5 33.8 58.8 37.1Q57 40.4 54 42.5Q50.9 44.6 46.9 45.4V46.2Q51.3 46.4 55.1 48.5Q58.8 50.7 61.1 54.6Q63.3 58.4 63.3 63.7Q63.3 69.5 60.4 74.1Q57.4 78.7 51.8 81.4Q46.2 84 38.1 84ZM22.9 70.1H34Q39.8 70.1 42.6 67.8Q45.4 65.6 45.4 61.7Q45.4 58.9 44 56.8Q42.7 54.7 40.2 53.6Q37.8 52.4 34.4 52.4H22.9ZM22.9 41.2H32.9Q35.8 41.2 38.1 40.3Q40.3 39.3 41.6 37.4Q42.9 35.6 42.9 33Q42.9 29.3 40.3 27.2Q37.7 25 33.2 25H22.9Z M66.6 84V11.2H96.4Q104.6 11.2 110.6 14.2Q116.5 17.1 119.7 22.6Q122.9 28 122.9 35.4Q122.9 42.9 119.7 48.2Q116.4 53.5 110.3 56.2Q104.3 59 95.9 59H76.9V45.3H92.8Q96.8 45.3 99.6 44.3Q102.3 43.2 103.7 41Q105.1 38.8 105.1 35.4Q105.1 32 103.7 29.7Q102.3 27.5 99.6 26.4Q96.8 25.2 92.7 25.2H83.8V84ZM106.6 84 88.8 50.8H107.3L125.5 84Z M124 84 148.2 11.2H171.3L196.3 84H177L166.9 52.2Q164.4 44.3 162.2 35.3Q159.9 26.4 157.6 16.7H161.5Q159.3 26.4 157.2 35.4Q155.2 44.3 152.8 52.2L143.1 84ZM140.5 68.5V55.4H179.8V68.5Z M223.9 105.6Q216.7 105.6 211.4 103.8Q206.1 102 202.8 98.8Q199.5 95.5 198.5 91.3L213.3 88.2Q213.8 89.7 215.1 91Q216.5 92.2 218.6 93Q220.8 93.7 223.8 93.7Q229 93.7 231.8 91.4Q234.6 89 234.6 84.1V74.5H233.3Q232.3 76.9 230.4 78.9Q228.5 80.9 225.5 82.1Q222.6 83.3 218.5 83.3Q212.5 83.3 207.5 80.5Q202.6 77.7 199.6 71.8Q196.6 65.9 196.6 56.7Q196.6 47.1 199.7 40.9Q202.8 34.7 207.8 31.7Q212.7 28.7 218.5 28.7Q222.8 28.7 225.9 30.2Q229 31.7 231 34Q233.1 36.3 234.1 38.8H234.6V29.4H251.4V82.8Q251.4 90.3 247.9 95.4Q244.4 100.5 238.2 103Q232 105.6 223.9 105.6ZM224.3 70.8Q227.6 70.8 229.9 69.1Q232.2 67.4 233.4 64.2Q234.6 61.1 234.6 56.6Q234.6 52.2 233.4 48.9Q232.2 45.6 229.9 43.8Q227.6 42 224.3 42Q221.1 42 218.8 43.9Q216.5 45.7 215.3 49Q214.1 52.2 214.1 56.6Q214.1 61 215.3 64.2Q216.5 67.4 218.8 69.1Q221.1 70.8 224.3 70.8Z M257.2 84V29.4H273.7V39.4H274.3Q275.7 34 279.1 31.3Q282.5 28.7 287 28.7Q288.2 28.7 289.5 28.9Q290.8 29 291.9 29.3V44.1Q290.7 43.7 288.7 43.5Q286.7 43.3 285.1 43.3Q282 43.3 279.5 44.7Q277 46 275.6 48.5Q274.2 50.9 274.2 54.2V84Z"
private const val LETRAS_AR = "M2.3 84 26.6 11.2H49.6L74.7 84H55.3L45.2 52.2Q42.8 44.3 40.5 35.3Q38.2 26.4 36 16.7H39.8Q37.6 26.4 35.5 35.4Q33.5 44.3 31.2 52.2L21.5 84ZM18.8 68.5V55.4H58.2V68.5Z M77.1 84V11.2H106.9Q115.1 11.2 121.1 14.2Q127 17.1 130.2 22.6Q133.4 28 133.4 35.4Q133.4 42.9 130.2 48.2Q126.9 53.5 120.8 56.2Q114.8 59 106.4 59H87.4V45.3H103.3Q107.3 45.3 110.1 44.3Q112.8 43.2 114.2 41Q115.6 38.8 115.6 35.4Q115.6 32 114.2 29.7Q112.8 27.5 110 26.4Q107.3 25.2 103.2 25.2H94.3V84ZM117.1 84 99.3 50.8H117.8L136 84Z M171.1 85Q160.7 85 152.9 80.5Q145 75.9 140.6 67.6Q136.2 59.2 136.2 47.7Q136.2 35.8 140.8 27.5Q145.5 19.1 153.3 14.7Q161.2 10.3 170.9 10.3Q177.2 10.3 182.6 12.1Q188 13.9 192.2 17.2Q196.4 20.5 199 25Q201.6 29.6 202.3 35H184.9Q184.3 32.7 183.1 30.9Q181.9 29.2 180.1 27.9Q178.4 26.7 176.1 26Q173.9 25.4 171.2 25.4Q165.9 25.4 162 28Q158.1 30.6 155.9 35.5Q153.8 40.5 153.8 47.5Q153.8 54.6 155.9 59.6Q158 64.6 161.9 67.2Q165.7 69.9 171.2 69.9Q176.1 69.9 179.5 68.2Q183 66.6 184.7 63.6Q186.5 60.6 186.5 56.6L189.7 57H171.9V44.3H203.1V53.9Q203.1 63.6 199 70.6Q194.9 77.6 187.7 81.3Q180.4 85 171.1 85Z M207.5 84V29.4H224.1V39.4H224.6Q226.1 34 229.5 31.3Q232.9 28.7 237.4 28.7Q238.6 28.7 239.9 28.9Q241.2 29 242.2 29.3V44.1Q241 43.7 239 43.5Q237.1 43.3 235.5 43.3Q232.4 43.3 229.9 44.7Q227.4 46 226 48.5Q224.6 50.9 224.6 54.2V84Z"

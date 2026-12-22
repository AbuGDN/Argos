package com.abugdn.wid.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

// Visual "sala de situação + vidro": painéis translúcidos de cantos arredondados sobre o fundo com brilhos
// (ArgosBackdrop, no Theme.kt), rótulos e números em Plus Jakarta. Borrão de verdade só onde há imagem atrás: mapa e fotos.

/** Cantos dos cartões. */
val CardShape = RoundedCornerShape(20.dp)


/** Rótulo de painel: Plus Jakarta, maiúsculo, espaçado ("SIRENES", "PRINCIPAL DO DIA"). */
@Composable
fun salaLabel() = MaterialTheme.typography.labelSmall.copy(
    fontFamily = ArgosTitle,
    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
    letterSpacing = 1.4.sp,
)

/** Números de painel (contagens, índice): Plus Jakarta com algarismos de largura fixa, para não pular ao mudar. */
val Numbers = androidx.compose.ui.text.TextStyle(fontFamily = ArgosTitle, fontFeatureSettings = "tnum")

/** Borda de vidro: mais clara em cima, some embaixo, como luz batendo na quina. */
private val GlassEdge = Brush.verticalGradient(listOf(Color(0x47FFFFFF), Color(0x0DFFFFFF)))

/** Luz na diagonal atravessando o cartão, por baixo da cor translúcida dele. */
private val GlassSheen = Brush.linearGradient(listOf(Color(0x24FFFFFF), Color(0x08FFFFFF), Color(0x12FFFFFF)))

/** Moldura dos cartões: reflexo e borda de vidro no tema escuro padrão; fio fino nos outros temas. */
@Composable
fun Modifier.salaFrame(shape: Shape = CardShape): Modifier =
    if (LocalGlassUi.current) this.background(GlassSheen, shape).border(1.dp, GlassEdge, shape)
    else this.border(1.dp, MaterialTheme.colorScheme.outline, shape)

/** Hora em UTC ("21:04Z"), o relógio comum de quem acompanha vários fusos. */
fun utcNow(): String = java.time.LocalTime.now(java.time.ZoneOffset.UTC).let { "%02d:%02dZ".format(it.hour, it.minute) }

/** Vidro com borrão (quem desenha o fundo marca com `haze(state)`): Android 12+; antes, fundo translúcido. */
@Composable
fun Modifier.glass(
    state: HazeState,
    shape: Shape = RoundedCornerShape(20.dp),
    tint: Float = 0.40f,
    base: Color = Ink,
): Modifier {
    val style = remember(tint, base) {
        HazeStyle(
            backgroundColor = base,
            tint = HazeTint(Color(0xFF0A0810).copy(alpha = tint)),
            blurRadius = 22.dp,
            noiseFactor = 0.06f,
            fallbackTint = HazeTint(Color(0xFF0A0810).copy(alpha = 0.82f)),
        )
    }
    return this.clip(shape).hazeChild(state, style).border(1.dp, GlassEdge, shape)
}

/**
 * Ícone com volume, no estilo do vidro: o desenho em degradê (claro em cima, cor embaixo) dentro de uma
 * pastilha translúcida com brilho no alto e borda de vidro. Usado nos títulos de cartão (IconText badge).
 */
@Composable
fun GlassIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, size: androidx.compose.ui.unit.Dp) {
    val tile = size * 1.7f
    val shape = RoundedCornerShape(tile * 0.32f)
    androidx.compose.foundation.layout.Box(
        Modifier.size(tile).clip(shape)
            .background(Brush.linearGradient(listOf(tint.copy(alpha = 0.38f), tint.copy(alpha = 0.10f))))
            .drawWithContent {
                drawContent()
                // Brilho de vidro na metade de cima.
                drawOval(
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent), endY = this.size.height * 0.55f),
                    topLeft = androidx.compose.ui.geometry.Offset(-this.size.width * 0.15f, -this.size.height * 0.35f),
                    size = androidx.compose.ui.geometry.Size(this.size.width * 1.3f, this.size.height * 0.85f),
                )
            }
            .border(1.dp, GlassEdge, shape),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        val painter = androidx.compose.ui.graphics.vector.rememberVectorPainter(icon)
        // No tema claro o brilho branco apagava o desenho: fica só a cor.
        val onLight = MaterialTheme.colorScheme.background.luminance() > 0.5f && !LocalGlassUi.current
        val light = if (onLight) tint else Color.White.copy(alpha = 0.95f)
        androidx.compose.foundation.Image(
            painter,
            contentDescription = null,
            modifier = Modifier.size(size)
                .graphicsLayer(compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    drawRect(Brush.verticalGradient(listOf(light, tint)), blendMode = androidx.compose.ui.graphics.BlendMode.SrcIn)
                },
        )
    }
}

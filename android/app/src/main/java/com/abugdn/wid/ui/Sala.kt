package com.abugdn.wid.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

// Visual "sala de situação + vidro": painéis translúcidos de cantos arredondados sobre o fundo com brilhos
// (ArgosBackdrop, no Theme.kt), rótulos e números em mono. Borrão de verdade só onde há imagem atrás: mapa e fotos.

/** Cantos dos cartões. */
val CardShape = RoundedCornerShape(20.dp)

val Mono = ArgosMono

/** Rótulo de painel: mono, maiúsculo, espaçado ("SIRENES", "PRINCIPAL DO DIA"). */
@Composable
fun salaLabel() = MaterialTheme.typography.labelSmall.copy(fontFamily = Mono, letterSpacing = 1.2.sp)

/** Borda de vidro: mais clara em cima, some embaixo, como luz batendo na quina. */
private val GlassEdge = Brush.verticalGradient(listOf(Color(0x47FFFFFF), Color(0x0DFFFFFF)))

/** Moldura dos cartões: borda de vidro no tema escuro padrão; fio fino nos outros temas. */
@Composable
fun Modifier.salaFrame(shape: Shape = CardShape): Modifier =
    if (LocalGlassUi.current) this.border(1.dp, GlassEdge, shape)
    else this.border(1.dp, MaterialTheme.colorScheme.outline, shape)

/** Hora em UTC ("21:04Z"), o relógio comum de quem acompanha vários fusos. */
fun utcNow(): String = java.time.LocalTime.now(java.time.ZoneOffset.UTC).let { "%02d:%02dZ".format(it.hour, it.minute) }

/** Vidro com borrão (quem desenha o fundo marca com `haze(state)`): Android 12+; antes, fundo translúcido. */
@Composable
fun Modifier.glass(state: HazeState, shape: Shape = RoundedCornerShape(20.dp)): Modifier {
    val style = remember {
        HazeStyle(
            backgroundColor = Ink,
            tint = HazeTint(Color(0xFF0A0810).copy(alpha = 0.40f)),
            blurRadius = 22.dp,
            noiseFactor = 0.06f,
            fallbackTint = HazeTint(Color(0xFF0A0810).copy(alpha = 0.82f)),
        )
    }
    return this.clip(shape).hazeChild(state, style).border(1.dp, GlassEdge, shape)
}

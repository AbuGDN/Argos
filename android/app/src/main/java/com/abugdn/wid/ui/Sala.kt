package com.abugdn.wid.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

// Visual "sala de situação": cantos quase retos, moldura de 1 px, rótulos em fonte mono com
// espaçamento largo, números grandes em mono. Vidro (borrão) só onde há imagem atrás: mapa e fotos.

/** Cantos dos cartões: quase retos, de painel de instrumento. */
val SalaShape = RoundedCornerShape(4.dp)

val Mono = FontFamily.Monospace

/** Rótulo de painel: mono, maiúsculo, espaçado ("SIRENES", "PRINCIPAL DO DIA"). */
@Composable
fun salaLabel() = MaterialTheme.typography.labelSmall.copy(fontFamily = Mono, letterSpacing = 1.2.sp)

/** Moldura fina dos cartões; em alerta ela já pulsa pelo [breathingBorder]. */
@Composable
fun Modifier.salaFrame(shape: Shape = SalaShape): Modifier =
    this.border(1.dp, MaterialTheme.colorScheme.outline, shape)

/** Hora em UTC ("21:04Z"), o relógio comum de quem acompanha vários fusos. */
fun utcNow(): String = java.time.LocalTime.now(java.time.ZoneOffset.UTC).let { "%02d:%02dZ".format(it.hour, it.minute) }

/** Vidro escuro (quem desenha o fundo marca com `haze(state)`): borra o que está atrás (Android 12+) e, nos mais antigos, vira um fundo translúcido. */
@Composable
fun Modifier.glass(state: HazeState, shape: Shape = RoundedCornerShape(10.dp)): Modifier {
    val style = remember {
        HazeStyle(
            backgroundColor = Ink,
            tint = HazeTint(Ink.copy(alpha = 0.45f)),
            blurRadius = 18.dp,
            noiseFactor = 0.08f,
            fallbackTint = HazeTint(Ink.copy(alpha = 0.82f)),
        )
    }
    return this.clip(shape).hazeChild(state, style).border(1.dp, Bone.copy(alpha = 0.16f), shape)
}

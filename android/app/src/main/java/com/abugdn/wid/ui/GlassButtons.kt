package com.abugdn.wid.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Botões do tema de vidro: translúcidos e com volume (luz no alto, sombra embaixo, afundam ao toque).
// Nos temas AMOLED e claro cada um cai no componente normal do Material. Botão novo no app: use estes.

/**
 * Volume de vidro: sombra macia embaixo, corpo translúcido, reflexo na metade de cima e quina iluminada.
 * Tudo em drawWithCache (sem borrão nem elevation): a elevation apareceria escura através do vidro.
 */
fun Modifier.glassVolume(shape: Shape, strong: Boolean = false): Modifier = drawWithCache {
    val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
    val body = Brush.verticalGradient(
        if (strong) listOf(Accent.copy(alpha = 0.62f), AccentDeep.copy(alpha = 0.58f))
        else listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.05f)),
    )
    val gloss = Brush.verticalGradient(
        0f to Color.White.copy(alpha = if (strong) 0.34f else 0.24f),
        0.48f to Color.White.copy(alpha = 0.04f),
        0.5f to Color.Transparent,
    )
    val depth = Brush.verticalGradient(0.55f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.26f))
    val edge = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.60f),
        0.5f to Color.White.copy(alpha = 0.12f),
        1f to Color.White.copy(alpha = 0.22f),
    )
    val line = Stroke(2.dp.toPx()) // metade de fora é cortada: sobra 1 dp
    val soft = listOf(2.dp.toPx(), 5.dp.toPx(), 8.dp.toPx()).map { Stroke(it) }
    val drop = 2.dp.toPx()
    onDrawBehind {
        // Só do lado de fora: através do vidro não se vê a própria sombra.
        clipPath(path, ClipOp.Difference) {
            translate(top = drop) { soft.forEach { drawPath(path, Color.Black.copy(alpha = 0.16f), style = it) } }
        }
        drawPath(path, body)
        drawPath(path, depth)
        drawPath(path, gloss)
        clipPath(path) { drawPath(path, edge, style = line) }
    }
}

/** Afunda um pouco enquanto o dedo está em cima. */
@Composable
private fun Modifier.sinkOnPress(source: MutableInteractionSource): Modifier {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, label = "toque")
    return graphicsLayer { scaleX = scale; scaleY = scale }
}

private val Pill = RoundedCornerShape(50)

/** Chip de filtro ou de ação; [selected] acende em roxo. */
@Composable
fun GlassChip(
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    if (!LocalGlassUi.current) {
        FilterChip(selected, onClick, label, modifier, leadingIcon = leadingIcon, trailingIcon = trailingIcon)
        return
    }
    val source = remember { MutableInteractionSource() }
    Box(
        modifier.minimumInteractiveComponentSize().sinkOnPress(source).glassVolume(Pill, strong = selected).clip(Pill)
            .clickable(source, androidx.compose.material3.ripple(), role = Role.Button, onClick = onClick)
            .semantics { this.selected = selected },
    ) {
        Row(
            Modifier.defaultMinSize(minHeight = 34.dp).padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { GlassContent(MaterialTheme.typography.labelLarge) { leadingIcon?.invoke(); label(); trailingIcon?.invoke() } }
    }
}

/** Botão com texto. [primary] = a ação principal da tela, em roxo. */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    if (!LocalGlassUi.current) {
        if (primary) Button(onClick, modifier, enabled, content = content) else OutlinedButton(onClick, modifier, enabled, content = content)
        return
    }
    val source = remember { MutableInteractionSource() }
    Row(
        modifier.minimumInteractiveComponentSize().sinkOnPress(source).alpha(if (enabled) 1f else 0.45f)
            .glassVolume(Pill, strong = primary).clip(Pill)
            .clickable(source, androidx.compose.material3.ripple(), enabled, role = Role.Button, onClick = onClick)
            .defaultMinSize(minWidth = 58.dp, minHeight = 42.dp).padding(horizontal = 22.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) { GlassContent(MaterialTheme.typography.labelLarge) { content() } }
}

/** Botão redondo só com ícone (voltar, buscar, ajustes…). Área de toque de 48 dp, disco de 40. */
@Composable
fun GlassIconButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (!LocalGlassUi.current) {
        IconButton(onClick, modifier, content = content)
        return
    }
    val source = remember { MutableInteractionSource() }
    Box(
        modifier.minimumInteractiveComponentSize().sinkOnPress(source).size(40.dp).glassVolume(CircleShape).clip(CircleShape)
            .clickable(source, androidx.compose.material3.ripple(), role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { GlassContent(MaterialTheme.typography.labelLarge, content) }
}

@Composable
private fun GlassContent(style: androidx.compose.ui.text.TextStyle, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalContentColor provides Bone) { ProvideTextStyle(style, content) }
}

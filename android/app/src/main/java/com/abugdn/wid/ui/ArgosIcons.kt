package com.abugdn.wid.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified

// Emoji usado como ícone (no começo de título de cartão, botão, chip ou ferramenta) vira um ícone de
// desenho na cor do texto: emoji muda de desenho de um celular para outro e brigava com a paleta.
// Os desenhos ficam em ArgosIconPaths.kt (gerado). Emoji sem desenho continua aparecendo como emoji.

private val iconCache = HashMap<String, ImageVector>()

/** Ícone do emoji (sem o seletor de variação U+FE0F), ou null se não houver desenho. */
fun emojiIcon(emoji: String): ImageVector? {
    val key = emoji.replace("️", "")
    // Símbolos de texto que já têm desenho na interface.
    if (key == "ℹ") return Ph.Info
    if (key == "★" || key == "⭐") return Ph.Star
    iconCache[key]?.let { return it }
    val d = EMOJI_ICON_PATHS[key] ?: return null
    return duotone(key, EMOJI_ICON_BACK[key], d).also { iconCache[key] = it }
}

/**
 * Ícone do Phosphor duotone (caixa 0 0 256 256): a camada de trás translúcida, o contorno inteiro. O tint
 * do Icon pinta as duas e mantém a transparência, então o "vidro" de dentro acompanha a cor do ícone.
 */
private fun duotone(name: String, back: String?, front: String): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 256f, 256f).apply {
        if (!back.isNullOrEmpty()) addPath(addPathNodes(back), fill = SolidColor(Color.Black), fillAlpha = 0.32f)
        addPath(addPathNodes(front), fill = SolidColor(Color.Black))
    }.build()

private fun ui(key: String): ImageVector = duotone(key, UI_ICON_BACK[key], UI_ICON_PATHS.getValue(key))

/** Ícones da interface (barras, voltar, fechar...), no mesmo Phosphor duotone dos cartões. */
object Ph {
    val ArrowBack by lazy { ui("ArrowBack") }
    val Close by lazy { ui("Close") }
    val Share by lazy { ui("Share") }
    val Star by lazy { ui("Star") }
    val Search by lazy { ui("Search") }
    val Settings by lazy { ui("Settings") }
    val Refresh by lazy { ui("Refresh") }
    val Place by lazy { ui("Place") }
    val Notifications by lazy { ui("Notifications") }
    val Info by lazy { ui("Info") }
    val Home by lazy { ui("Home") }
    val Build by lazy { ui("Build") }
    val Radar by lazy { ui("Radar") }
    val CaretRight by lazy { ui("CaretRight") }
    val CaretDown by lazy { ui("CaretDown") }
    val Library by lazy { ui("Library") }
    val Layers by lazy { ui("Layers") }
    val Trend by lazy { ui("Trend") }
}

/** Separa o emoji do começo do texto, se for um que tem ícone: ("⚠", "NÚMEROS DIVERGENTES"). */
fun splitIcon(text: String): Pair<ImageVector, String>? {
    val trimmed = text.trimStart()
    for (key in EMOJI_ICON_PATHS.keys) {
        if (!trimmed.startsWith(key)) continue
        val rest = trimmed.removePrefix(key).removePrefix("️")
        // Só vale como ícone se vier separado do texto por espaço (ou se for o texto inteiro).
        if (rest.isNotEmpty() && !rest.first().isWhitespace()) return null
        return emojiIcon(key)?.let { it to rest.trimStart() }
    }
    return null
}

/**
 * Text que troca o emoji do começo por um ícone da mesma cor e tamanho da letra. Sem emoji mapeado,
 * é um Text comum.
 */
@Composable
fun IconText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    /** Verdadeiro: ícone com volume numa pastilha de vidro (títulos de cartão). */
    badge: Boolean = false,
) {
    val split = splitIcon(text)
    if (split == null) {
        Text(text, modifier, color = color, style = style, fontWeight = fontWeight, maxLines = maxLines, overflow = overflow)
        return
    }
    val (icon, rest) = split
    val tint = if (color != Color.Unspecified) color else style.color.takeIf { it != Color.Unspecified } ?: LocalContentColor.current
    val size = with(LocalDensity.current) { (if (style.fontSize.isSpecified) style.fontSize else LocalTextStyle.current.fontSize).toDp() * 1.25f }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (badge) GlassIcon(icon, tint, size) else Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size))
        if (rest.isNotEmpty()) {
            Text(
                rest,
                Modifier.padding(start = if (badge) 10.dp else 6.dp),
                color = color,
                style = style,
                fontWeight = fontWeight,
                maxLines = maxLines,
                overflow = overflow,
            )
        }
    }
}

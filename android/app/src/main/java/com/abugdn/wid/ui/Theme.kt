package com.abugdn.wid.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abugdn.wid.R
import com.abugdn.wid.data.ThemeMode

// Identidade Argos, paleta "Ordem" (roxa, 21/12/2026; antes era ouro + vermelho): preto levemente arroxeado,
// roxo-violeta de destaque, lavanda-clara para texto e fúcsia só para alerta. Tensão vai do
// ardósia-lilás (baixa) ao roxo (moderada), orquídea (alta) e fúcsia (crítica): uma família só.

/** Roxo-violeta: destaque em texto (o olho, títulos de seção, rótulos); claro o bastante para ler sobre o preto. */
val Accent = Color(0xFF9479EA)

/** Roxo escuro: fundos, brilho do fundo, aba selecionada. Não use em texto (some no preto). */
val AccentDeep = Color(0xFF4B2FA0)

/** Fúcsia: só para alerta (urgente, anomalia, números divergentes, tensão crítica). */
val Alert = Color(0xFFD6337F)

val Ink = Color(0xFF07060A)
val Bone = Color(0xFFE7E3F0)
val Ash = Color(0xFF8A86A0)

private val dark = darkColorScheme(
    primary = Accent,
    onPrimary = Bone,
    // Faixas de destaque (aviso de versão nova): roxo escuro com texto claro.
    primaryContainer = AccentDeep,
    onPrimaryContainer = Bone,
    secondary = Ash,
    onSecondary = Ink,
    tertiary = Alert,
    background = Ink,
    onBackground = Bone,
    surface = Ink,
    onSurface = Bone,
    surfaceVariant = Color(0xFF0B0B0D),
    onSurfaceVariant = Ash,
    surfaceContainer = Color(0xFF0E0E10),
    surfaceContainerLow = Color(0xFF0A0A0B),
    surfaceContainerHigh = Color(0xFF16161A),
    surfaceContainerHighest = Color(0xFF1C1C20),
    secondaryContainer = Color(0xFF2A1F48),
    onSecondaryContainer = Accent,
    outline = Color(0xFF3A3548),
    outlineVariant = Color(0xFF26232F),
    error = Alert,
)

/** Preto puro: em telas OLED os pixels pretos ficam apagados e economizam bateria. */
private val amoled = dark.copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceVariant = Color(0xFF0C0C0D),
    surfaceContainer = Color(0xFF070708),
    surfaceContainerLow = Color.Black,
    surfaceContainerHigh = Color(0xFF101012),
)

/**
 * Escuro com vidro (padrão): o fundo é o [ArgosBackdrop] (preto com brilhos de roxo), então
 * background e surface ficam transparentes e os cartões (surfaceVariant) são vidro: branco translúcido.
 * Diálogos, menus e folhas (surfaceContainer*) continuam opacos, para o texto não brigar com o fundo.
 */
private val glassDark = dark.copy(
    background = Color.Transparent,
    surface = Color.Transparent,
    surfaceVariant = Color(0x14FFFFFF),
    surfaceContainer = Color(0xFF15131B),
    surfaceContainerLow = Color(0xFF110F16),
    surfaceContainerHigh = Color(0xFF1B1823),
    surfaceContainerHighest = Color(0xFF22202B),
    outline = Color(0x33FFFFFF),
    outlineVariant = Color(0x1FFFFFFF),
)

/** Tema claro: papel lavanda com tinta escura e roxo mais fechado. */
private val light = lightColorScheme(
    primary = Color(0xFF5B3DB0),
    primaryContainer = Color(0xFFE2D8F5),
    onPrimaryContainer = Color(0xFF2E1F5C),
    onPrimary = Color.White,
    secondary = Color(0xFF66617A),
    tertiary = Alert,
    background = Color(0xFFF2EFF7),
    onBackground = Color(0xFF17141F),
    surface = Color(0xFFF2EFF7),
    onSurface = Color(0xFF17141F),
    surfaceVariant = Color(0xFFE5DFEF),
    onSurfaceVariant = Color(0xFF5B5670),
    secondaryContainer = Color(0xFFE2D8F5),
    onSecondaryContainer = Color(0xFF2E1F5C),
    outlineVariant = Color(0xFFCFC7DD),
    error = Alert,
)

// Fontes embutidas (res/font, licença OFL em android/licencas-fontes): arquivos variáveis, um por família.
@OptIn(ExperimentalTextApi::class)
private fun variable(res: Int, vararg weights: Int) = FontFamily(
    weights.map { w -> Font(res, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w))) },
)

/** Texto corrido: Inter. */
val ArgosSans = variable(R.font.inter, 400, 500, 600, 700)

/** Títulos e manchetes: Source Serif 4 (serifa de leitura, mais leve que a serifa do sistema). */
val ArgosSerif = variable(R.font.source_serif, 400, 500, 600, 700)

/** Títulos, manchetes e nomes de tela: Plus Jakarta Sans (a mais vista em interfaces de vidro). */
val ArgosTitle = variable(R.font.plus_jakarta, 500, 600, 700, 800)

/** Números, rótulos e selos: JetBrains Mono. */
val ArgosMono = variable(R.font.jetbrains_mono, 400, 500, 700)

/** Só a marca "ARGOS": Cinzel, letras romanas de inscrição. */
val ArgosLogo = variable(R.font.cinzel, 600, 700)

/** Títulos em Plus Jakarta Sans, texto corrido em Inter, rótulos em mono. */
private fun argosTypography(): Typography {
    val t = Typography()
    val base = t.copy(
        bodyLarge = t.bodyLarge.copy(fontFamily = ArgosSans),
        bodyMedium = t.bodyMedium.copy(fontFamily = ArgosSans),
        bodySmall = t.bodySmall.copy(fontFamily = ArgosSans),
        labelLarge = t.labelLarge.copy(fontFamily = ArgosSans),
        labelSmall = t.labelSmall.copy(fontFamily = ArgosSans),
        displayLarge = t.displayLarge.copy(fontFamily = ArgosSerif),
        displayMedium = t.displayMedium.copy(fontFamily = ArgosSerif),
    )
    // Títulos em Plus Jakarta Sans; a serifa (Source Serif 4) ficou só para o modo de leitura com serifa.
    val serif = ArgosTitle
    return base.copy(
        displaySmall = base.displaySmall.copy(fontFamily = serif),
        headlineLarge = base.headlineLarge.copy(fontFamily = serif),
        headlineMedium = base.headlineMedium.copy(fontFamily = serif),
        headlineSmall = base.headlineSmall.copy(fontFamily = serif),
        titleLarge = base.titleLarge.copy(fontFamily = serif),
        titleMedium = base.titleMedium.copy(fontFamily = serif),
        titleSmall = base.titleSmall.copy(fontFamily = serif),
        // Sala de situação: títulos de cartão e selos em mono, como num painel. O labelSmall (linhas de
        // fonte, dicas, créditos) fica sem serifa: em mono, frase longa ficava larga e difícil de ler.
        labelMedium = base.labelMedium.copy(fontFamily = ArgosMono, letterSpacing = 1.sp),
    )
}

/** Economia de dados: quando verdadeiro, as telas não carregam imagens. */
val LocalDataSaver = staticCompositionLocalOf { false }

@Composable
fun WidTheme(mode: ThemeMode = ThemeMode.DARK, textScale: Float = 1f, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    // Vidro no escuro padrão; AMOLED segue preto puro (bateria) e o claro segue papel.
    val glass = mode == ThemeMode.DARK || (mode == ThemeMode.SYSTEM && systemDark)
    val scheme = when (mode) {
        ThemeMode.AMOLED -> amoled
        ThemeMode.DARK -> glassDark
        ThemeMode.LIGHT -> light
        ThemeMode.SYSTEM -> if (systemDark) glassDark else light
    }
    // Tamanho do texto dos Ajustes, aplicado por cima da escala de fonte do sistema.
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * textScale)) {
        CompositionLocalProvider(LocalGlassUi provides glass) {
            MaterialTheme(colorScheme = scheme, typography = argosTypography(), shapes = ArgosShapes) {
                if (glass) ArgosBackdrop(content) else content()
            }
        }
    }
}

/** Cantos arredondados no app todo (chips e botões viram pílulas, cartões 20 dp). */
private val ArgosShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** Verdadeiro quando o tema atual é o de vidro (cartões translúcidos sobre o [ArgosBackdrop]). */
val LocalGlassUi = staticCompositionLocalOf { false }

/**
 * Fundo do tema de vidro: preto com dois brilhos difusos só da paleta (violeta no alto, roxo
 * profundo embaixo). Fica numa camada própria (graphicsLayer) desenhada uma vez: sem isso, a faixa
 * "AO VIVO" que se move fazia o fundo inteiro ser redesenhado a cada quadro e o app travava.
 */
@androidx.compose.runtime.Composable
private fun ArgosBackdrop(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().graphicsLayer().drawWithCache {
                fun glow(color: Color, x: Float, y: Float, r: Float) =
                    Brush.radialGradient(listOf(color, Color.Transparent), center = Offset(size.width * x, size.height * y), radius = size.width * r)
                val gold = glow(AccentDeep.copy(alpha = 0.55f), 0.15f, 0.04f, 1.0f)
                val deep = glow(Color(0xFF3A2373).copy(alpha = 0.30f), 0.92f, 0.86f, 1.15f)
                onDrawBehind {
                    drawRect(Color(0xFF08070C))
                    drawRect(gold)
                    drawRect(deep)
                }
            },
        )
        content()
    }
}

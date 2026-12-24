package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class OmniColors(
    val isLightMode: Boolean,
    val appBackground: Color,
    val chromeBar: Color,
    val chromeBorder: Color,
    val chromeInk: Color,
    val heroTitle: Color,
    val heroSubtitle: Color,
    val sectionHeading: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val cardTitle: Color,
    val cardSubtitle: Color,
    val cardChevron: Color,
    val cardDivider: Color,
    val navPillActive: Color,
    val navIconActive: Color,
    val navIconInactive: Color,
    val navLabelActive: Color,
    val navLabelInactive: Color,
    val panelSurface: Color,
    val panelBorder: Color,
    val calcNumKey: Color,
    val calcOpKey: Color,
    val calcFnKey: Color,
    val calcKeyInk: Color,
    val calcDisplayBg: Color,
    val calcDisplayInk: Color,
    val calcDisplaySub: Color
)

private val DarkOmniColors = OmniColors(
    isLightMode = false,
    appBackground = IndigoBgDark,
    chromeBar = SlateChromeDark,
    chromeBorder = SlateChromeBorder,
    chromeInk = InkPrimary,
    heroTitle = HeroWhite,
    heroSubtitle = HeroSubtitleDark,
    sectionHeading = SectionHeadingDark,
    cardSurface = PureWhite,
    cardBorder = Color.Transparent,
    cardTitle = InkPrimary,
    cardSubtitle = InkSecondary,
    cardChevron = InkTertiary,
    cardDivider = CardDivider,
    navPillActive = IndigoPillActive,
    navIconActive = PureWhite,
    navIconInactive = InkPrimary,
    navLabelActive = InkPrimary,
    navLabelInactive = InkSecondary,
    panelSurface = IndigoSurfaceElevated,
    panelBorder = Color(0xFF424A75),
    calcNumKey = CalcNumKeyDark,
    calcOpKey = CalcOpKeyDark,
    calcFnKey = CalcFnKeyDark,
    calcKeyInk = HeroWhite,
    calcDisplayBg = IndigoBgDarkDeep,
    calcDisplayInk = PureWhite,
    calcDisplaySub = HeroSubtitleDark
)

private val LightOmniColors = OmniColors(
    isLightMode = true,
    appBackground = SlateBgLight,
    chromeBar = SlateChromeLight,
    chromeBorder = SlateBorderLight,
    chromeInk = InkPrimary,
    heroTitle = InkPrimary,
    heroSubtitle = InkSecondary,
    sectionHeading = InkPrimary,
    cardSurface = PureWhite,
    cardBorder = SlateBorderLight,
    cardTitle = InkPrimary,
    cardSubtitle = InkSecondary,
    cardChevron = InkTertiary,
    cardDivider = CardDivider,
    navPillActive = IndigoPillActive,
    navIconActive = PureWhite,
    navIconInactive = InkPrimary,
    navLabelActive = InkPrimary,
    navLabelInactive = InkSecondary,
    panelSurface = PureWhite,
    panelBorder = SlateBorderLight,
    calcNumKey = CalcNumKeyLight,
    calcOpKey = CalcOpKeyLight,
    calcFnKey = CalcFnKeyLight,
    calcKeyInk = InkPrimary,
    calcDisplayBg = PureWhite,
    calcDisplayInk = InkPrimary,
    calcDisplaySub = InkSecondary
)

val LocalOmniColors = staticCompositionLocalOf { DarkOmniColors }

private val OmniDarkColorScheme = darkColorScheme(
    primary = ShieldBlueTop,
    onPrimary = PureWhite,
    secondary = BadgeMath,
    onSecondary = PureWhite,
    background = IndigoBgDark,
    onBackground = HeroWhite,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = IndigoSurfaceElevated,
    onSurfaceVariant = HeroSubtitleDark,
    outline = SlateChromeBorder
)

private val OmniLightColorScheme = lightColorScheme(
    primary = ShieldBlueBottom,
    onPrimary = PureWhite,
    secondary = BadgeMath,
    onSecondary = PureWhite,
    background = SlateBgLight,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = Color(0xFFE6ECF4),
    onSurfaceVariant = InkSecondary,
    outline = SlateBorderLight
)

val OmniShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun OmniSolveTheme(
    isLightMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val omniColors = if (isLightMode) LightOmniColors else DarkOmniColors
    val colorScheme = if (isLightMode) OmniLightColorScheme else OmniDarkColorScheme

    CompositionLocalProvider(LocalOmniColors provides omniColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = OmniSolveTypography,
            shapes = OmniShapes,
            content = content
        )
    }
}

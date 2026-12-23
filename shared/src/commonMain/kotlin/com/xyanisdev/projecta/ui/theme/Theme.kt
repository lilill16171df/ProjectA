package com.xyanisdev.projecta.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// docs/DESIGN.md에는 다크 테마가 없어 같은 그린 계열로 만든 값이다.
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF82D1AE),
    onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF005236),
    onPrimaryContainer = GreenLight,
    inversePrimary = GreenAccent,
    secondary = Color(0xFFB0CCC2),
    onSecondary = HouseGreen,
    secondaryContainer = GreenUplift,
    onSecondaryContainer = GreenLight,
    tertiary = GoldLight,
    onTertiary = Color(0xFF3F2E0B),
    tertiaryContainer = Color(0xFF574420),
    onTertiaryContainer = GoldLightest,
    background = Color(0xFF101714),
    onBackground = Color(0xFFE6E9E5),
    surface = Color(0xFF101714),
    onSurface = Color(0xFFE6E9E5),
    surfaceVariant = Color(0xFF3B4742),
    onSurfaceVariant = Color(0xFFBCC8C2),
    surfaceTint = Color(0xFF82D1AE),
    inverseSurface = NeutralWarm,
    inverseOnSurface = HouseGreen,
    outline = Color(0xFF87938D),
    outlineVariant = Color(0xFF3B4742),
    surfaceBright = Color(0xFF35403B),
    surfaceDim = Color(0xFF101714),
    surfaceContainerLowest = Color(0xFF0B110F),
    surfaceContainerLow = Color(0xFF18211D),
    surfaceContainer = Color(0xFF1C2622),
    surfaceContainerHigh = Color(0xFF26312C),
    surfaceContainerHighest = Color(0xFF313C37)
)

private val LightColorScheme = lightColorScheme(
    primary = GreenAccent,
    onPrimary = Color.White,
    primaryContainer = GreenLight,
    onPrimaryContainer = HouseGreen,
    inversePrimary = Color(0xFF82D1AE),
    secondary = GreenUplift,
    onSecondary = Color.White,
    secondaryContainer = GreenLight,
    onSecondaryContainer = HouseGreen,
    tertiary = Gold,
    onTertiary = HouseGreen,
    tertiaryContainer = GoldLightest,
    onTertiaryContainer = Color(0xFF574420),
    background = NeutralWarm,
    onBackground = TextBlack,
    surface = NeutralWarm,
    onSurface = TextBlack,
    surfaceVariant = Ceramic,
    onSurfaceVariant = TextBlackSoft,
    surfaceTint = GreenAccent,
    inverseSurface = HouseGreen,
    inverseOnSurface = Color.White,
    error = ErrorRed,
    onError = Color.White,
    outline = Color(0xFF75787A),
    outlineVariant = InputBorder,
    surfaceBright = Color.White,
    surfaceDim = Color(0xFFDEDBD5),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = NeutralCool,
    surfaceContainerHigh = Ceramic,
    surfaceContainerHighest = Color(0xFFE6E3DE)
)

@Composable
fun ProjectATheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = MaterialTypography,
        content = content
    )
}

/** [ProjectATheme] 안에서 사용한다. 밖에서는 colors가 Material 기본색을 반환한다. */
object AppTheme {
    val colors: ProjectAColors
        @Composable
        @ReadOnlyComposable
        get() = ProjectAColors(MaterialTheme.colorScheme)

    val typography: ProjectATypography = DefaultTypography

    val spacing: ProjectASpacing = ProjectASpacing()
}

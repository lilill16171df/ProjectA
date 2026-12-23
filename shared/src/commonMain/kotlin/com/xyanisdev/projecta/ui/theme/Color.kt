package com.xyanisdev.projecta.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// docs/DESIGN.md 팔레트
val BrandGreen = Color(0xFF006241)
val GreenAccent = Color(0xFF00754A)
val HouseGreen = Color(0xFF1E3932)
val GreenUplift = Color(0xFF2B5148)
val GreenLight = Color(0xFFD4E9E2)

val Gold = Color(0xFFCBA258)
val GoldLight = Color(0xFFDFC49D)
val GoldLightest = Color(0xFFFAF6EE)

val NeutralWarm = Color(0xFFF2F0EB)
val Ceramic = Color(0xFFEDEBE9)
val NeutralCool = Color(0xFFF9F9F9)
val InputBorder = Color(0xFFD6DBDE)

val TextBlack = Color(0xDE000000)
val TextBlackSoft = Color(0x94000000)
val ErrorRed = Color(0xFFC82014)
val WarningYellow = Color(0xFFFBBC05)

@Immutable
data class ProjectAColors(
    val primary: Color,
    val onPrimary: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val heading: Color,
    val secondaryText: Color,
    val accent: Color,
    val error: Color,
    val success: Color,
    val warning: Color,
)

/** Material 컴포넌트와 색이 어긋나지 않도록 [ColorScheme]에서 앱 토큰을 만든다. */
internal fun ColorScheme.toProjectAColors(darkTheme: Boolean) = ProjectAColors(
    primary = primary,
    onPrimary = onPrimary,
    background = background,
    onBackground = onBackground,
    // 카드 배경. 라이트에서는 크림색 background 위의 흰색이다.
    surface = surfaceContainerLow,
    onSurface = onSurface,
    heading = if (darkTheme) primary else BrandGreen,
    secondaryText = onSurfaceVariant,
    accent = secondary,
    error = error,
    success = if (darkTheme) Color(0xFF82D1AE) else GreenAccent,
    warning = WarningYellow,
)

internal val LocalProjectAColors = staticCompositionLocalOf<ProjectAColors> {
    error("ProjectATheme으로 감싸야 AppTheme.colors를 쓸 수 있다.")
}

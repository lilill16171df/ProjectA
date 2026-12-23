package com.xyanisdev.projecta.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

@Immutable
data class ProjectATypography(
    val h1: TextStyle,
    val h2: TextStyle,
    val h3: TextStyle,
    val body1: TextStyle,
    val body2: TextStyle,
    val caption: TextStyle,
    val button: TextStyle,
)

private val BaseTextStyle = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight.Normal,
    letterSpacing = (-0.01).em
)

// h1과 h2는 크기가 같고 굵기와 색으로 구분한다. (docs/DESIGN.md)
internal val DefaultTypography = ProjectATypography(
    h1 = BaseTextStyle.copy(fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 36.sp),
    h2 = BaseTextStyle.copy(fontSize = 24.sp, lineHeight = 36.sp),
    h3 = BaseTextStyle.copy(fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 1.75.em),
    body1 = BaseTextStyle.copy(fontSize = 16.sp, lineHeight = 1.5.em),
    body2 = BaseTextStyle.copy(fontSize = 14.sp, lineHeight = 1.5.em),
    caption = BaseTextStyle.copy(fontSize = 13.sp, lineHeight = 1.5.em),
    button = BaseTextStyle.copy(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 1.2.em),
)

// Button, Text 같은 Material 컴포넌트의 기본 글꼴도 앱 토큰을 따르게 한다.
internal val MaterialTypography = Typography(
    bodyLarge = DefaultTypography.body1,
    bodyMedium = DefaultTypography.body2,
    bodySmall = DefaultTypography.caption,
    labelLarge = DefaultTypography.button,
)

internal val LocalProjectATypography = staticCompositionLocalOf { DefaultTypography }

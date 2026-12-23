package com.xyanisdev.projecta.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.jvm.JvmInline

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

/** Material 컴포넌트와 색이 어긋나지 않도록 [ColorScheme]에서 앱 토큰을 읽는다. */
@Immutable
@JvmInline
value class ProjectAColors internal constructor(private val scheme: ColorScheme) {
    // 시스템 설정과 다른 테마를 강제해도 맞도록 실제 적용된 배경색으로 판단한다.
    private val isDark: Boolean get() = scheme.background.luminance() < 0.5f

    val primary: Color get() = scheme.primary
    val onPrimary: Color get() = scheme.onPrimary
    val background: Color get() = scheme.background
    val onBackground: Color get() = scheme.onBackground

    // 카드 배경. 라이트에서는 크림색 background 위의 흰색이다.
    val surface: Color get() = scheme.surfaceContainerLow
    val onSurface: Color get() = scheme.onSurface
    val heading: Color get() = if (isDark) scheme.primary else BrandGreen
    val secondaryText: Color get() = scheme.onSurfaceVariant
    val accent: Color get() = scheme.secondary
    val error: Color get() = scheme.error
    val success: Color get() = if (isDark) Color(0xFF82D1AE) else GreenAccent
    val warning: Color get() = WarningYellow

    // 태그와 칩 배경
    val highlight: Color get() = scheme.primaryContainer
    val onHighlight: Color get() = scheme.onPrimaryContainer
    val muted: Color get() = scheme.surfaceContainerHigh
}

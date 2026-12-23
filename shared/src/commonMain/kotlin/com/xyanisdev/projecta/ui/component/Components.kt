package com.xyanisdev.projecta.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.xyanisdev.projecta.ui.theme.AppTheme
import com.xyanisdev.projecta.ui.theme.GreenAccent
import com.xyanisdev.projecta.ui.theme.HouseGreen

val CardShape = RoundedCornerShape(12.dp)
val PillShape = RoundedCornerShape(50)

/** 넓은 화면에서 글줄이 너무 길어지지 않게 하는 본문 폭. docs/DESIGN.md의 columnWidthLarge. */
val ContentMaxWidth = 720.dp

enum class PillStyle { Filled, Outlined, Inverted, OutlinedOnDark }

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: PillStyle = PillStyle.Filled,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, tween(200))
    val colors = AppTheme.colors
    val container = when (style) {
        PillStyle.Filled -> colors.primary
        PillStyle.Inverted -> Color.White
        PillStyle.Outlined, PillStyle.OutlinedOnDark -> Color.Transparent
    }
    val content = when (style) {
        PillStyle.Filled -> colors.onPrimary
        PillStyle.Outlined -> colors.primary
        PillStyle.Inverted -> GreenAccent
        PillStyle.OutlinedOnDark -> Color.White
    }
    val border = when (style) {
        PillStyle.Outlined, PillStyle.OutlinedOnDark ->
            BorderStroke(1.dp, if (enabled) content else content.copy(alpha = 0.38f))
        else -> null
    }
    Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        enabled = enabled,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = if (border != null) Color.Transparent else Color.Unspecified,
        ),
        border = border,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 7.dp),
        interactionSource = interaction,
    ) {
        Text(text, style = AppTheme.typography.button, textAlign = TextAlign.Center)
    }
}

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .dropShadow(CardShape, Shadow(radius = 0.5.dp, color = Color.Black.copy(alpha = 0.14f)))
            .dropShadow(
                CardShape,
                Shadow(radius = 1.dp, color = Color.Black.copy(alpha = 0.24f), offset = DpOffset(0.dp, 1.dp)),
            )
            .clip(CardShape)
            .background(AppTheme.colors.surface)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(AppTheme.spacing.normal),
        content = content,
    )
}

/** 화면에서 가장 강조할 내용 하나에만 쓰는 짙은 녹색 영역. */
@Composable
fun FeatureBand(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(HouseGreen)
            .padding(AppTheme.spacing.large),
        content = content,
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        style = AppTheme.typography.h2,
        color = AppTheme.colors.onBackground,
    )
}

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, emphasized: Boolean = false) {
    val colors = AppTheme.colors
    Text(
        text = text,
        modifier = modifier
            .clip(PillShape)
            .background(if (emphasized) colors.highlight else colors.muted)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        style = AppTheme.typography.caption,
        color = if (emphasized) colors.onHighlight else colors.onSurface,
    )
}

/** 인원이나 인분을 고르는 - 숫자 + 줄. */
@Composable
fun CountStepper(
    title: String,
    description: String,
    count: Int,
    max: Int,
    onChange: (delta: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = AppTheme.typography.button, color = AppTheme.colors.onSurface)
                Text(description, style = AppTheme.typography.body2, color = AppTheme.colors.secondaryText)
            }
            OutlinedIconButton(onClick = { onChange(-1) }, enabled = count > 1) {
                Icon(AppIcons.Minus, contentDescription = "$title 줄이기")
            }
            Text(
                "$count",
                modifier = Modifier
                    .padding(horizontal = AppTheme.spacing.normal)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = AppTheme.typography.button,
                color = AppTheme.colors.onSurface,
            )
            OutlinedIconButton(onClick = { onChange(1) }, enabled = count < max) {
                Icon(AppIcons.Plus, contentDescription = "$title 늘리기")
            }
        }
    }
}

/** 이름과 양을 양 끝에 두는 줄. 스크린리더는 한 번에 읽는다. */
@Composable
fun AmountRow(
    name: String,
    amount: String,
    modifier: Modifier = Modifier,
    note: String? = null,
    noteColor: Color = Color.Unspecified,
    amountColor: Color = AppTheme.colors.onSurface,
    amountStyle: TextStyle = AppTheme.typography.body2,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = AppTheme.spacing.small)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(name, style = AppTheme.typography.body1, color = AppTheme.colors.onSurface)
            if (note != null) Text(note, style = AppTheme.typography.caption, color = noteColor)
        }
        Text(amount, style = amountStyle, color = amountColor)
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    /** 탭 화면처럼 돌아갈 곳이 없으면 null. */
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    close: Boolean = false,
    action: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
            .heightIn(min = 64.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = if (close) AppIcons.Close else AppIcons.Back,
                    contentDescription = if (close) "닫기" else "뒤로",
                    tint = AppTheme.colors.onBackground,
                )
            }
        }
        Text(
            text = title,
            modifier = Modifier
                .weight(1f)
                .padding(start = if (onBack == null) 12.dp else 0.dp)
                .semantics { heading() },
            style = AppTheme.typography.h1,
            color = AppTheme.colors.heading,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        action()
    }
}

/** 화면 아래에 고정하는 주요 버튼 영역. */
@Composable
fun BottomActionBar(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(horizontal = AppTheme.spacing.normal, vertical = AppTheme.spacing.small),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth()) { content() }
    }
}

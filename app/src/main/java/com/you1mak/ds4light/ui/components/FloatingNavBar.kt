package com.you1mak.ds4light.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.you1mak.ds4light.Ds4ColorMath
import com.you1mak.ds4light.data.AppTab
import com.you1mak.ds4light.data.NavBarConfig

data class FloatingNavItem(
    val tab: AppTab,
    val labelRes: Int,
    val icon: ImageVector
)

/**
 * Modern futuristic floating oval/pill navigation bar with customizable size,
 * position, corner radius, borders, glass opacity, and colors.
 */
@Composable
fun FloatingNavBar(
    items: List<FloatingNavItem>,
    activeTab: AppTab,
    config: NavBarConfig,
    liveLightColorInt: Int,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val eff = config.effective()

    val barShape = RoundedCornerShape(eff.cornerRadiusDp.dp)
    val itemPillShape = RoundedCornerShape((eff.cornerRadiusDp - 6f).coerceAtLeast(6f).dp)

    val rawBg = if (eff.bgColorArgb == NavBarConfig.COLOR_DEFAULT) {
        MaterialTheme.colorScheme.surfaceContainerHigh
    } else {
        Color(eff.bgColorArgb)
    }
    val containerColor = rawBg.copy(alpha = eff.bgAlpha.coerceIn(0.35f, 1.0f))

    val isDarkSurface = rawBg.luminance() < 0.45f
    val inactiveTint = if (isDarkSurface) {
        Color(0xFFA8B3CF)
    } else {
        Color(0xFF475068)
    }

    val rawAccent = when (eff.accentColorArgb) {
        NavBarConfig.COLOR_DEFAULT -> MaterialTheme.colorScheme.primary
        NavBarConfig.COLOR_MATCH_LIGHTBAR -> {
            if (Ds4ColorMath.isAtMinFloor(liveLightColorInt)) {
                MaterialTheme.colorScheme.primary
            } else {
                Color(liveLightColorInt)
            }
        }
        else -> Color(eff.accentColorArgb)
    }
    val accent by animateColorAsState(
        targetValue = rawAccent,
        animationSpec = tween(durationMillis = 220),
        label = "navAccent"
    )

    val borderBrush = Brush.horizontalGradient(
        colors = listOf(
            accent.copy(alpha = 0.55f),
            if (isDarkSurface) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.10f),
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.40f),
            accent.copy(alpha = 0.45f)
        )
    )

    val innerSheen = Brush.verticalGradient(
        colors = listOf(
            if (isDarkSurface) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.35f),
            Color.Transparent
        )
    )

    val heightDp by animateDpAsState(
        targetValue = eff.heightDp.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navHeight"
    )
    val bottomOffset by animateDpAsState(
        targetValue = eff.bottomOffsetDp.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navBottom"
    )
    val xOffset by animateDpAsState(
        targetValue = eff.horizontalOffsetDp.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navX"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = bottomOffset),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(eff.widthPercent.coerceIn(65f, 100f) / 100f)
                .height(heightDp)
                .offset(x = xOffset)
                .shadow(
                    elevation = 16.dp,
                    shape = barShape,
                    ambientColor = accent.copy(alpha = 0.35f),
                    spotColor = accent.copy(alpha = 0.35f)
                ),
            shape = barShape,
            color = containerColor,
            tonalElevation = 0.dp,
            border = if (eff.borderWidthDp > 0.05f) {
                BorderStroke(eff.borderWidthDp.dp, borderBrush)
            } else {
                null
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .background(innerSheen)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { item ->
                        val selected = item.tab == activeTab
                        val itemTint by animateColorAsState(
                            targetValue = if (selected) accent else inactiveTint,
                            animationSpec = tween(180),
                            label = "itemTint"
                        )
                        val pillBg by animateColorAsState(
                            targetValue = if (selected) accent.copy(alpha = 0.16f) else Color.Transparent,
                            animationSpec = tween(200),
                            label = "itemPill"
                        )
                        val interactionSource = remember { MutableInteractionSource() }
                        val showLabelNow = eff.showLabels && eff.heightDp >= 56f
                        val maxIconDp = (eff.heightDp - if (showLabelNow) 30f else 18f).coerceAtLeast(16f)
                        val iconSize = (22f * eff.iconScale.coerceIn(0.8f, 1.35f)).coerceAtMost(maxIconDp).dp

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(itemPillShape)
                                .background(pillBg)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null
                                ) {
                                    if (!selected) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onSelect(item.tab)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = stringResource(item.labelRes),
                                    tint = itemTint,
                                    modifier = Modifier.size(iconSize)
                                )
                                if (showLabelNow) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = stringResource(item.labelRes),
                                        color = itemTint,
                                        fontSize = (10.5f * eff.iconScale.coerceIn(0.85f, 1.15f)).sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (selected) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(width = 14.dp, height = 2.5.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(accent)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

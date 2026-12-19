package com.you1mak.ds4light.ui.components

import android.hardware.BatteryState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryUnknown
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.you1mak.ds4light.Ds4ColorMath
import com.you1mak.ds4light.R
import com.you1mak.ds4light.data.ControllerInfo
import com.you1mak.ds4light.data.EffectMode
import com.you1mak.ds4light.ui.theme.StatusAmber
import com.you1mak.ds4light.ui.theme.StatusGreen
import com.you1mak.ds4light.ui.theme.StatusRed

@Composable
fun ControllerHeroCard(
    previewColorInt: Int,
    brightness: Int,
    serviceRunning: Boolean,
    primaryController: ControllerInfo?,
    activeEffect: EffectMode,
    showControls: Boolean = true,
    onToggleService: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onSavePreset: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val safeColorInt = Ds4ColorMath.enforceMinRgb(previewColorInt)
    val rawGlowColor by animateColorAsState(
        targetValue = Color(safeColorInt),
        animationSpec = tween(durationMillis = 120),
        label = "controllerGlow"
    )
    // Lift visibility slightly ONLY for the screen glow halo when at min floor so the user still sees a subtle outline
    val isMinFloor = Ds4ColorMath.isAtMinFloor(safeColorInt)
    val displayGlow = if (isMinFloor) Color(0xFF1F2433) else rawGlowColor
    val hexText = Ds4ColorMath.toHex(safeColorInt)
    val r = android.graphics.Color.red(safeColorInt)
    val g = android.graphics.Color.green(safeColorInt)
    val b = android.graphics.Color.blue(safeColorInt)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(
                    displayGlow.copy(alpha = 0.45f),
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            displayGlow.copy(alpha = if (isMinFloor) 0.12f else 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(500f, 120f),
                        radius = 750f
                    )
                )
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top status pills row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ConnectionBadge(
                    serviceRunning = serviceRunning,
                    controller = primaryController
                )
                BatteryBadge(controller = primaryController)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive DualShock/DualSense vector illustration with live lightbar glow
            ControllerSilhouette(
                lightbarColor = rawGlowColor,
                haloColor = displayGlow,
                isMinFloor = isMinFloor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Live color readout strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(rawGlowColor)
                        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = hexText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "RGB($r, $g, $b)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Text(
                        text = if (isMinFloor) stringResource(R.string.brightness_min_short) else "$brightness%",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isMinFloor) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (activeEffect != EffectMode.STATIC) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.active_effect_prefix, effectTitleRes(activeEffect)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (showControls) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onToggleService,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (serviceRunning) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            contentColor = if (serviceRunning) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            }
                        )
                    ) {
                        Icon(
                            imageVector = if (serviceRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (serviceRunning) {
                                stringResource(R.string.action_stop_service)
                            } else {
                                stringResource(R.string.action_start_service)
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.action_refresh)
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onSavePreset,
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = stringResource(R.string.action_save_preset)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionBadge(
    serviceRunning: Boolean,
    controller: ControllerInfo?
) {
    val dotColor = when {
        controller != null && controller.hasRgbLight && serviceRunning -> StatusGreen
        controller != null && controller.hasRgbLight -> MaterialTheme.colorScheme.primary
        controller != null -> StatusAmber
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    }

    val label = when {
        controller != null && controller.hasRgbLight && serviceRunning -> controller.name
        controller != null && controller.hasRgbLight -> controller.name
        controller != null -> stringResource(R.string.status_no_rgb)
        serviceRunning -> stringResource(R.string.status_waiting)
        else -> stringResource(R.string.status_stopped)
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(140.dp)
            )
        }
    }
}

@Composable
private fun BatteryBadge(controller: ControllerInfo?) {
    val percent = controller?.batteryPercent
    val status = controller?.batteryStatusCode ?: BatteryState.STATUS_UNKNOWN
    val isCharging = status == BatteryState.STATUS_CHARGING

    val tint = when {
        isCharging -> MaterialTheme.colorScheme.primary
        percent == null -> MaterialTheme.colorScheme.onSurfaceVariant
        percent >= 50 -> StatusGreen
        percent >= 20 -> StatusAmber
        else -> StatusRed
    }

    val icon = when {
        isCharging -> Icons.Rounded.BatteryChargingFull
        percent == null -> Icons.Rounded.BatteryUnknown
        percent < 20 -> Icons.Rounded.BatteryAlert
        else -> Icons.Rounded.BatteryFull
    }

    val text = when {
        controller == null || !controller.batteryPresent -> "--"
        percent == null -> "--"
        isCharging -> "$percent% ⚡"
        else -> "$percent%"
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ControllerSilhouette(
    lightbarColor: Color,
    haloColor: Color,
    isMinFloor: Boolean,
    modifier: Modifier = Modifier
) {
    val bodyFill = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
    val detailFill = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
    val detailOutline = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val unit = minOf(w / 280f, h / 145f)

        // Ambient glow behind lightbar
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    haloColor.copy(alpha = if (isMinFloor) 0.16f else 0.42f),
                    haloColor.copy(alpha = if (isMinFloor) 0.04f else 0.10f),
                    Color.Transparent
                ),
                center = Offset(cx, h * 0.26f),
                radius = 96f * unit
            ),
            radius = 96f * unit,
            center = Offset(cx, h * 0.26f)
        )

        // Controller main silhouette path (symmetrical DS4/DualSense aesthetic)
        val body = Path().apply {
            // Top touchpad bridge
            moveTo(cx - 56f * unit, h * 0.18f)
            lineTo(cx + 56f * unit, h * 0.18f)
            // Right shoulder bump
            cubicTo(
                cx + 76f * unit, h * 0.18f,
                cx + 96f * unit, h * 0.26f,
                cx + 106f * unit, h * 0.44f
            )
            // Right grip outer curve
            cubicTo(
                cx + 118f * unit, h * 0.68f,
                cx + 118f * unit, h * 0.90f,
                cx + 98f * unit, h * 0.94f
            )
            cubicTo(
                cx + 80f * unit, h * 0.97f,
                cx + 68f * unit, h * 0.80f,
                cx + 54f * unit, h * 0.69f
            )
            // Center bottom curve
            cubicTo(
                cx + 38f * unit, h * 0.66f,
                cx - 38f * unit, h * 0.66f,
                cx - 54f * unit, h * 0.69f
            )
            // Left grip inner/outer curve
            cubicTo(
                cx - 68f * unit, h * 0.80f,
                cx - 80f * unit, h * 0.97f,
                cx - 98f * unit, h * 0.94f
            )
            cubicTo(
                cx - 118f * unit, h * 0.90f,
                cx - 118f * unit, h * 0.68f,
                cx - 106f * unit, h * 0.44f
            )
            // Left shoulder bump
            cubicTo(
                cx - 96f * unit, h * 0.26f,
                cx - 76f * unit, h * 0.18f,
                cx - 56f * unit, h * 0.18f
            )
            close()
        }

        drawPath(path = body, color = bodyFill)
        drawPath(
            path = body,
            brush = Brush.verticalGradient(
                listOf(
                    haloColor.copy(alpha = 0.85f),
                    haloColor.copy(alpha = 0.35f),
                    detailOutline
                )
            ),
            style = Stroke(width = 2.6f * unit, cap = StrokeCap.Round)
        )

        // Touchpad
        val tpW = 86f * unit
        val tpH = 34f * unit
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.35f),
            topLeft = Offset(cx - tpW / 2f, h * 0.205f),
            size = Size(tpW, tpH),
            cornerRadius = CornerRadius(7f * unit, 7f * unit)
        )

        // Glowing Lightbar strip (exact live color!)
        val barW = 76f * unit
        val barH = 7.5f * unit
        val barTop = h * 0.125f
        // Soft bloom layers
        drawRoundRect(
            color = haloColor.copy(alpha = if (isMinFloor) 0.14f else 0.36f),
            topLeft = Offset(cx - barW / 2f - 8f * unit, barTop - 5f * unit),
            size = Size(barW + 16f * unit, barH + 10f * unit),
            cornerRadius = CornerRadius(12f * unit, 12f * unit)
        )
        drawRoundRect(
            color = if (isMinFloor) Color(0xFF282D3C) else lightbarColor,
            topLeft = Offset(cx - barW / 2f, barTop),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(5f * unit, 5f * unit)
        )
        // Bright inner specular core
        drawRoundRect(
            color = Color.White.copy(alpha = if (isMinFloor) 0.08f else 0.50f),
            topLeft = Offset(cx - barW / 2f + 10f * unit, barTop + 2f * unit),
            size = Size(barW - 20f * unit, barH * 0.34f),
            cornerRadius = CornerRadius(3f * unit, 3f * unit)
        )

        // Left D-Pad
        val dpadX = cx - 72f * unit
        val dpadY = h * 0.44f
        val dLen = 24f * unit
        val dTh = 8.5f * unit
        drawRoundRect(
            color = detailFill,
            topLeft = Offset(dpadX - dLen / 2f, dpadY - dTh / 2f),
            size = Size(dLen, dTh),
            cornerRadius = CornerRadius(2.5f * unit, 2.5f * unit)
        )
        drawRoundRect(
            color = detailFill,
            topLeft = Offset(dpadX - dTh / 2f, dpadY - dLen / 2f),
            size = Size(dTh, dLen),
            cornerRadius = CornerRadius(2.5f * unit, 2.5f * unit)
        )

        // Right PlayStation-style iconic 4 face buttons (echoing assets/icon.png colors)
        val btnX = cx + 72f * unit
        val btnY = h * 0.44f
        val btnOffset = 11.5f * unit
        val btnRadius = 4.2f * unit
        // Triangle (top) - mint green
        drawCircle(color = Color(0xFF2DF0A8), radius = btnRadius, center = Offset(btnX, btnY - btnOffset), style = Stroke(1.8f * unit))
        // Circle (right) - coral red
        drawCircle(color = Color(0xFFFF4D6D), radius = btnRadius, center = Offset(btnX + btnOffset, btnY), style = Stroke(1.8f * unit))
        // Cross (bottom) - electric blue
        drawCircle(color = Color(0xFF4D9EFF), radius = btnRadius, center = Offset(btnX, btnY + btnOffset), style = Stroke(1.8f * unit))
        // Square (left) - magenta pink
        drawCircle(color = Color(0xFFFF5CD6), radius = btnRadius, center = Offset(btnX - btnOffset, btnY), style = Stroke(1.8f * unit))

        // Twin Analog Sticks
        val stickY = h * 0.57f
        val stickOffset = 34f * unit
        listOf(cx - stickOffset, cx + stickOffset).forEach { sx ->
            drawCircle(color = Color.Black.copy(alpha = 0.42f), radius = 15f * unit, center = Offset(sx, stickY))
            drawCircle(color = detailFill, radius = 11.5f * unit, center = Offset(sx, stickY))
            drawCircle(
                color = haloColor.copy(alpha = 0.45f),
                radius = 11.5f * unit,
                center = Offset(sx, stickY),
                style = Stroke(1.5f * unit)
            )
        }
    }
}

@Composable
fun effectTitleRes(mode: EffectMode): String = when (mode) {
    EffectMode.STATIC -> stringResource(R.string.effect_static)
    EffectMode.BREATHING -> stringResource(R.string.effect_breathing)
    EffectMode.RAINBOW -> stringResource(R.string.effect_rainbow)
    EffectMode.DUAL_PULSE -> stringResource(R.string.effect_dual_pulse)
    EffectMode.STROBE -> stringResource(R.string.effect_strobe)
    EffectMode.BATTERY_SYNC -> stringResource(R.string.effect_battery_sync)
}

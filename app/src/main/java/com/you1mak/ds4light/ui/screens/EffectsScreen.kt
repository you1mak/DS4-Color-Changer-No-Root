package com.you1mak.ds4light.ui.screens

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.you1mak.ds4light.R
import com.you1mak.ds4light.data.BuiltInPresets
import com.you1mak.ds4light.data.ControllerInfo
import com.you1mak.ds4light.data.EffectMode
import com.you1mak.ds4light.ui.components.ControllerHeroCard
import java.util.Locale

private data class EffectCardSpec(
    val mode: EffectMode,
    val titleRes: Int,
    val descRes: Int,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun EffectsScreen(
    baseColorInt: Int,
    secondaryColorInt: Int,
    brightness: Int,
    previewColorInt: Int,
    effectMode: EffectMode,
    effectSpeed: Float,
    serviceRunning: Boolean,
    primaryController: ControllerInfo?,
    onSelectEffect: (EffectMode) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onBaseColorChange: (Int) -> Unit,
    onSecondaryColorChange: (Int) -> Unit,
    onToggleService: () -> Unit,
    onRefresh: () -> Unit,
    onSavePreset: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val effects = listOf(
        EffectCardSpec(EffectMode.STATIC, R.string.effect_static, R.string.effect_static_desc, Icons.Rounded.WbSunny, Color(0xFF4D8DFF)),
        EffectCardSpec(EffectMode.BREATHING, R.string.effect_breathing, R.string.effect_breathing_desc, Icons.Rounded.Waves, Color(0xFF33E6FF)),
        EffectCardSpec(EffectMode.RAINBOW, R.string.effect_rainbow, R.string.effect_rainbow_desc, Icons.Rounded.AutoAwesome, Color(0xFFFF3DA5)),
        EffectCardSpec(EffectMode.DUAL_PULSE, R.string.effect_dual_pulse, R.string.effect_dual_pulse_desc, Icons.Rounded.CompareArrows, Color(0xFF9B6BFF)),
        EffectCardSpec(EffectMode.STROBE, R.string.effect_strobe, R.string.effect_strobe_desc, Icons.Rounded.FlashOn, Color(0xFFFFB300)),
        EffectCardSpec(EffectMode.BATTERY_SYNC, R.string.effect_battery_sync, R.string.effect_battery_sync_desc, Icons.Rounded.BatteryChargingFull, Color(0xFF00E676))
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ControllerHeroCard(
                previewColorInt = previewColorInt,
                brightness = brightness,
                serviceRunning = serviceRunning,
                primaryController = primaryController,
                activeEffect = effectMode,
                showControls = true,
                onToggleService = onToggleService,
                onRefresh = onRefresh,
                onSavePreset = onSavePreset
            )
        }

        item {
            Text(
                text = stringResource(R.string.effects_header),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // 2-column grid built cleanly inside LazyColumn
        items(effects.chunked(2).size) { rowIndex ->
            val pair = effects.chunked(2)[rowIndex]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { spec ->
                    val selected = effectMode == spec.mode
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            width = if (selected) 1.6.dp else 1.dp,
                            color = if (selected) spec.accent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectEffect(spec.mode)
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(spec.accent.copy(alpha = if (selected) 0.25f else 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = spec.icon,
                                    contentDescription = null,
                                    tint = spec.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = stringResource(spec.titleRes),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(spec.descRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                minLines = 2
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Speed slider (for animated modes)
        if (effectMode != EffectMode.STATIC) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = stringResource(R.string.effect_speed_label),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = String.format(Locale.US, "%.2fx", effectSpeed),
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Slider(
                            value = effectSpeed,
                            onValueChange = { onSpeedChange(it.coerceIn(0.25f, 3.0f)) },
                            valueRange = 0.25f..3.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                0.5f to R.string.speed_slow,
                                1.0f to R.string.speed_normal,
                                1.75f to R.string.speed_fast,
                                2.6f to R.string.speed_turbo
                            ).forEach { (valSpeed, labelRes) ->
                                val active = kotlin.math.abs(effectSpeed - valSpeed) < 0.12f
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSpeedChange(valSpeed)
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(labelRes),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dual Pulse Color A & B picker
        if (effectMode == EffectMode.DUAL_PULSE) {
            item {
                val choices = BuiltInPresets.quickSwatches
                    .filter { it.id != "stealth_min" }
                    .map { it.baseColor }
                    .plus(AndroidColor.rgb(255, 220, 0))

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.dual_pulse_colors_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SwatchSelectorRow(
                            label = stringResource(R.string.color_a_label),
                            selectedColor = baseColorInt,
                            choices = choices,
                            onSelect = onBaseColorChange
                        )
                        SwatchSelectorRow(
                            label = stringResource(R.string.color_b_label),
                            selectedColor = secondaryColorInt,
                            choices = choices,
                            onSelect = onSecondaryColorChange
                        )
                    }
                }
            }
        }

        // Safety note
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.effects_safety_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SwatchSelectorRow(
    label: String,
    selectedColor: Int,
    choices: List<Int>,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            choices.forEach { c ->
                val isSelected = c == selectedColor
                Box(
                    modifier = Modifier
                        .size(if (isSelected) 38.dp else 34.dp)
                        .clip(CircleShape)
                        .background(Color(c))
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        )
                        .clickable { onSelect(c) }
                )
            }
        }
    }
}

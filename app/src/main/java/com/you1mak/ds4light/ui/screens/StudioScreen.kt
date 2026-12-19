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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.you1mak.ds4light.Ds4ColorMath
import com.you1mak.ds4light.R
import com.you1mak.ds4light.data.BuiltInPresets
import com.you1mak.ds4light.data.ControllerInfo
import com.you1mak.ds4light.data.EffectMode
import com.you1mak.ds4light.ui.components.ControllerHeroCard
import com.you1mak.ds4light.ui.components.Ds4ColorWheel
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun StudioScreen(
    baseColorInt: Int,
    brightness: Int,
    previewColorInt: Int,
    serviceRunning: Boolean,
    primaryController: ControllerInfo?,
    activeEffect: EffectMode,
    recentColors: List<Int>,
    needsBluetoothPermission: Boolean,
    onRequestBluetoothPermission: () -> Unit,
    onBaseColorChange: (Int) -> Unit,
    onBrightnessChange: (Int) -> Unit,
    onApplyQuickColor: (Int, Int) -> Unit,
    onCopyHex: (String) -> Unit,
    onToggleService: () -> Unit,
    onRefresh: () -> Unit,
    onSavePreset: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val effectiveColorInt = Ds4ColorMath.effectiveColor(baseColorInt, brightness)
    val isMinFloor = Ds4ColorMath.isAtMinFloor(effectiveColorInt)

    var hexDraft by remember { mutableStateOf(Ds4ColorMath.toHex(baseColorInt).removePrefix("#")) }
    var hexError by remember { mutableStateOf(false) }

    LaunchedEffect(baseColorInt) {
        hexDraft = Ds4ColorMath.toHex(baseColorInt).removePrefix("#")
        hexError = false
    }

    fun applyHexInput() {
        val cleaned = hexDraft.trim().removePrefix("#").uppercase()
        if (cleaned.length == 6 && cleaned.all { it in '0'..'9' || it in 'A'..'F' }) {
            val parsed = runCatching { AndroidColor.parseColor("#$cleaned") }.getOrNull()
            if (parsed != null) {
                hexError = false
                onBaseColorChange(Ds4ColorMath.enforceMinRgb(parsed))
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                keyboardController?.hide()
                return
            }
        }
        hexError = true
    }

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
                activeEffect = activeEffect,
                showControls = true,
                onToggleService = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleService()
                },
                onRefresh = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRefresh()
                },
                onSavePreset = onSavePreset
            )
        }

        if (needsBluetoothPermission) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.bt_banner_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = stringResource(R.string.bt_banner_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        FilledTonalButton(onClick = onRequestBluetoothPermission) {
                            Text(stringResource(R.string.action_grant))
                        }
                    }
                }
            }
        }

        // Quick Gaming Swatches
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.quick_colors),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BuiltInPresets.quickSwatches.forEach { preset ->
                        val swatchDisplay = Ds4ColorMath.effectiveColor(preset.baseColor, preset.brightness)
                        val isStealth = preset.id == "stealth_min"
                        val selected = !isStealth &&
                            preset.baseColor == baseColorInt &&
                            brightness == preset.brightness ||
                            (isStealth && isMinFloor)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier.clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onApplyQuickColor(preset.baseColor, preset.brightness)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(if (isStealth) Color(0xFF151822) else Color(swatchDisplay))
                                        .border(
                                            1.dp,
                                            Color.White.copy(alpha = 0.35f),
                                            CircleShape
                                        )
                                )
                                Text(
                                    text = if (isStealth) stringResource(R.string.stealth_chip) else preset.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Color Wheel Card
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.color_wheel_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.color_wheel_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalIconButton(
                                onClick = {
                                    val h = Random.nextFloat() * 360f
                                    val s = 0.75f + Random.nextFloat() * 0.25f
                                    val randomColor = AndroidColor.HSVToColor(floatArrayOf(h, s, 1f))
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onBaseColorChange(Ds4ColorMath.enforceMinRgb(randomColor))
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = stringResource(R.string.action_random_color)
                                )
                            }
                            FilledTonalIconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCopyHex(Ds4ColorMath.toHex(effectiveColorInt))
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.action_copy_hex)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Ds4ColorWheel(
                        baseColorInt = baseColorInt,
                        onColorChanged = { onBaseColorChange(Ds4ColorMath.enforceMinRgb(it)) },
                        modifier = Modifier
                            .fillMaxWidth(0.86f)
                    )
                }
            }
        }

        // Brightness Slider Card with explicit (1,1,1) floor guarantee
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
                                imageVector = if (brightness <= 15) Icons.Rounded.BrightnessLow else Icons.Rounded.LightMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.brightness_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "$brightness%",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // Gradient brightness preview bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF0A0B0F),
                                        Color(Ds4ColorMath.enforceMinRgb(baseColorInt))
                                    )
                                )
                            )
                    )

                    Slider(
                        value = brightness.toFloat(),
                        onValueChange = { value ->
                            val next = value.roundToInt().coerceIn(0, 100)
                            if (next == 0 && brightness != 0) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onBrightnessChange(next)
                        },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    )

                    // Quick brightness steps
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0, 25, 50, 75, 100).forEach { step ->
                            val isSelected = brightness == step
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onBrightnessChange(step)
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (step == 0) "Min" else "$step%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Explicit (1,1,1) floor guarantee badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (isMinFloor) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isMinFloor) {
                                stringResource(R.string.min_floor_active_note)
                            } else {
                                stringResource(R.string.min_floor_guarantee_note)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isMinFloor) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }

        // Precision HEX & RGB Sliders Card
        item {
            val br = AndroidColor.red(baseColorInt)
            val bg = AndroidColor.green(baseColorInt)
            val bb = AndroidColor.blue(baseColorInt)
            val er = AndroidColor.red(effectiveColorInt)
            val eg = AndroidColor.green(effectiveColorInt)
            val eb = AndroidColor.blue(effectiveColorInt)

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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = stringResource(R.string.fine_tune_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = hexDraft,
                            onValueChange = { input ->
                                hexDraft = input.uppercase().filter { it in '0'..'9' || it in 'A'..'F' }.take(6)
                                hexError = false
                            },
                            label = { Text(stringResource(R.string.hex_input_label)) },
                            prefix = { Text("#") },
                            isError = hexError,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { applyHexInput() }),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { applyHexInput() },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.action_apply))
                        }
                    }

                    RgbChannelSlider(
                        label = "R",
                        baseValue = br,
                        effectiveValue = er,
                        accent = Color(0xFFFF4D67),
                        onChange = { newR ->
                            onBaseColorChange(Ds4ColorMath.enforceMinRgb(AndroidColor.rgb(newR, bg, bb)))
                        }
                    )
                    RgbChannelSlider(
                        label = "G",
                        baseValue = bg,
                        effectiveValue = eg,
                        accent = Color(0xFF00E676),
                        onChange = { newG ->
                            onBaseColorChange(Ds4ColorMath.enforceMinRgb(AndroidColor.rgb(br, newG, bb)))
                        }
                    )
                    RgbChannelSlider(
                        label = "B",
                        baseValue = bb,
                        effectiveValue = eb,
                        accent = Color(0xFF4D9EFF),
                        onChange = { newB ->
                            onBaseColorChange(Ds4ColorMath.enforceMinRgb(AndroidColor.rgb(br, bg, newB)))
                        }
                    )
                }
            }
        }

        // Recent Colors Strip
        if (recentColors.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.recent_colors),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        recentColors.forEach { colorInt ->
                            val isFloor = Ds4ColorMath.isAtMinFloor(colorInt)
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isFloor) Color(0xFF161922) else Color(colorInt))
                                    .border(
                                        width = 1.5.dp,
                                        color = MaterialTheme.colorScheme.outline,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (isFloor) {
                                            onApplyQuickColor(AndroidColor.rgb(1, 1, 1), 0)
                                        } else {
                                            onApplyQuickColor(colorInt, 100)
                                        }
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RgbChannelSlider(
    label: String,
    baseValue: Int,
    effectiveValue: Int,
    accent: Color,
    onChange: (Int) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(
                text = if (baseValue == effectiveValue) {
                    "$baseValue"
                } else {
                    "$baseValue  →  $effectiveValue"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = baseValue.toFloat(),
            onValueChange = { onChange(it.roundToInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = accent.copy(alpha = 0.2f)
            )
        )
    }
}

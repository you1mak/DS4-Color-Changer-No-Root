package com.you1mak.ds4light.ui.screens

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.hardware.BatteryState
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.you1mak.ds4light.Ds4ColorMath
import com.you1mak.ds4light.R
import com.you1mak.ds4light.data.AppLanguage
import com.you1mak.ds4light.data.ControllerInfo
import com.you1mak.ds4light.data.NavBarConfig
import com.you1mak.ds4light.data.ThemeMode
import com.you1mak.ds4light.ui.theme.StatusAmber
import com.you1mak.ds4light.ui.theme.StatusGreen
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    language: AppLanguage,
    autoStartOnApply: Boolean,
    allowPureBlack: Boolean,
    navBarConfig: NavBarConfig,
    controllers: List<ControllerInfo>,
    activeColorInt: Int,
    hasBluetoothPermission: Boolean,
    hasNotificationPermission: Boolean,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onAutoStartChange: (Boolean) -> Unit,
    onAllowPureBlackChange: (Boolean) -> Unit,
    onNavBarConfigChange: (NavBarConfig) -> Unit,
    onRefreshScan: () -> Unit,
    onRequestBluetooth: () -> Unit,
    onRequestNotification: () -> Unit,
    bottomContentPadding: Dp = 104.dp
) {
    val context = LocalContext.current
    val safeColor = Ds4ColorMath.enforceMinRgb(activeColorInt)
    val r = AndroidColor.red(safeColor)
    val g = AndroidColor.green(safeColor)
    val b = AndroidColor.blue(safeColor)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Appearance Card
        item {
            SettingsCard(
                icon = Icons.Rounded.Palette,
                title = stringResource(R.string.settings_appearance_title)
            ) {
                Text(
                    text = stringResource(R.string.settings_theme_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        ThemeMode.AMOLED_NEON to R.string.theme_amoled,
                        ThemeMode.DYNAMIC to R.string.theme_dynamic,
                        ThemeMode.SYSTEM to R.string.theme_system,
                        ThemeMode.LIGHT to R.string.theme_light
                    ).forEach { (mode, labelRes) ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { onThemeChange(mode) },
                            label = { Text(stringResource(labelRes)) }
                        )
                    }
                }

                Spacer(modifier = Modifier.size(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.settings_language_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        AppLanguage.SYSTEM to R.string.lang_system,
                        AppLanguage.ENGLISH to R.string.lang_en,
                        AppLanguage.ARABIC to R.string.lang_ar
                    ).forEach { (lang, labelRes) ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { onLanguageChange(lang) },
                            label = { Text(stringResource(labelRes)) }
                        )
                    }
                }
            }
        }

        // Behavior Card
        item {
            SettingsCard(
                icon = Icons.Rounded.Bolt,
                title = stringResource(R.string.settings_behavior_title)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.auto_start_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.auto_start_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = autoStartOnApply,
                        onCheckedChange = onAutoStartChange
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Minimum color toggle: (1, 1, 1) vs (0, 0, 0)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Contrast,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.min_color_mode_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = if (allowPureBlack) {
                                stringResource(R.string.min_color_mode_zero)
                            } else {
                                stringResource(R.string.min_color_mode_one)
                            },
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = allowPureBlack,
                        onCheckedChange = onAllowPureBlackChange
                    )
                }
            }
        }

        // Floating Bottom Bar Customization Card
        item {
            NavBarSettingsCard(
                config = navBarConfig,
                liveLightColorInt = safeColor,
                onConfigChange = onNavBarConfigChange
            )
        }

        // Hardware Diagnostics Card
        item {
            SettingsCard(
                icon = Icons.Rounded.SportsEsports,
                title = stringResource(R.string.diagnostics_title),
                trailing = {
                    IconButton(onClick = onRefreshScan) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.action_refresh)
                        )
                    }
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.diagnostics_output_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "RGB($r, $g, $b)  ${Ds4ColorMath.toHex(safeColor)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (controllers.isEmpty()) {
                    Text(
                        text = stringResource(R.string.diagnostics_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    controllers.forEach { info ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = info.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (info.hasRgbLight) StatusGreen else StatusAmber)
                                    )
                                }
                                Text(
                                    text = String.format(
                                        "VID:PID %04X:%04X  •  RGB: %s",
                                        info.vendorId,
                                        info.productId,
                                        if (info.hasRgbLight) "YES" else "NO"
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val batStatus = when (info.batteryStatusCode) {
                                    BatteryState.STATUS_CHARGING -> stringResource(R.string.battery_charging)
                                    BatteryState.STATUS_FULL -> stringResource(R.string.battery_full)
                                    BatteryState.STATUS_DISCHARGING -> stringResource(R.string.battery_discharging)
                                    BatteryState.STATUS_NOT_CHARGING -> stringResource(R.string.battery_not_charging)
                                    else -> stringResource(R.string.battery_unknown)
                                }
                                Text(
                                    text = if (info.batteryPresent && info.batteryPercent != null) {
                                        "${stringResource(R.string.battery_label)}: ${info.batteryPercent}% ($batStatus)"
                                    } else {
                                        "${stringResource(R.string.battery_label)}: --"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Permissions & Privacy Card
        item {
            SettingsCard(
                icon = Icons.Rounded.Shield,
                title = stringResource(R.string.privacy_title)
            ) {
                Text(
                    text = stringResource(R.string.privacy_badges),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = StatusGreen
                )
                PermissionRow(
                    icon = Icons.Rounded.Bluetooth,
                    title = stringResource(R.string.perm_bt_title),
                    granted = hasBluetoothPermission,
                    onRequest = onRequestBluetooth
                )
                PermissionRow(
                    icon = Icons.Rounded.Notifications,
                    title = stringResource(R.string.perm_notif_title),
                    granted = hasNotificationPermission,
                    onRequest = onRequestNotification
                )
            }
        }

        // About Card
        item {
            SettingsCard(
                icon = Icons.Rounded.Info,
                title = stringResource(R.string.about_title)
            ) {
                Text(
                    text = stringResource(R.string.about_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilledTonalButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/you1mak/DS4-Color-Changer-No-Root"))
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_open_github))
                }
            }
        }
    }
}

@Composable
private fun NavBarSettingsCard(
    config: NavBarConfig,
    liveLightColorInt: Int,
    onConfigChange: (NavBarConfig) -> Unit
) {
    val bgChoices = listOf(
        NavBarConfig.COLOR_DEFAULT,
        AndroidColor.parseColor("#080A12"),
        AndroidColor.parseColor("#111728"),
        AndroidColor.parseColor("#150E2B"),
        AndroidColor.parseColor("#061E26"),
        AndroidColor.parseColor("#241022"),
        AndroidColor.parseColor("#F0F4FC")
    )

    val accentChoices = listOf(
        NavBarConfig.COLOR_DEFAULT,
        NavBarConfig.COLOR_MATCH_LIGHTBAR,
        AndroidColor.parseColor("#33E6FF"),
        AndroidColor.parseColor("#FF3DA5"),
        AndroidColor.parseColor("#8C5CFF"),
        AndroidColor.parseColor("#00E676"),
        AndroidColor.parseColor("#FFB300"),
        AndroidColor.parseColor("#FF4D67")
    )

    SettingsCard(
        icon = Icons.Rounded.ViewStream,
        title = stringResource(R.string.navbar_settings_title),
        trailing = {
            if (!config.useDefault) {
                TextButton(onClick = { onConfigChange(NavBarConfig(useDefault = false)) }) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.navbar_reset))
                }
            }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.navbar_auto_default_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.navbar_auto_default_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = config.useDefault,
                onCheckedChange = { useDef ->
                    onConfigChange(config.copy(useDefault = useDef))
                }
            )
        }

        AnimatedVisibility(visible = !config.useDefault) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                SectionLabel(stringResource(R.string.navbar_size_section))
                ConfigSliderRow(
                    label = stringResource(R.string.navbar_height),
                    valueText = "${config.heightDp.roundToInt()} dp",
                    value = config.heightDp,
                    range = 50f..88f,
                    onChange = { onConfigChange(config.copy(heightDp = it)) }
                )
                ConfigSliderRow(
                    label = stringResource(R.string.navbar_width),
                    valueText = "${config.widthPercent.roundToInt()}%",
                    value = config.widthPercent,
                    range = 65f..100f,
                    onChange = { onConfigChange(config.copy(widthPercent = it)) }
                )
                ConfigSliderRow(
                    label = stringResource(R.string.navbar_icon_scale),
                    valueText = String.format(Locale.US, "%.2fx", config.iconScale),
                    value = config.iconScale,
                    range = 0.8f..1.35f,
                    onChange = { onConfigChange(config.copy(iconScale = it)) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                SectionLabel(stringResource(R.string.navbar_position_section))
                ConfigSliderRow(
                    label = stringResource(R.string.navbar_bottom_offset),
                    valueText = "${config.bottomOffsetDp.roundToInt()} dp",
                    value = config.bottomOffsetDp,
                    range = 0f..48f,
                    onChange = { onConfigChange(config.copy(bottomOffsetDp = it)) }
                )
                ConfigSliderRow(
                    label = stringResource(R.string.navbar_horizontal_offset),
                    valueText = "${config.horizontalOffsetDp.roundToInt()} dp",
                    value = config.horizontalOffsetDp,
                    range = -36f..36f,
                    onChange = { onConfigChange(config.copy(horizontalOffsetDp = it)) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                SectionLabel(stringResource(R.string.navbar_edges_section))
                ConfigSliderRow(
                    label = stringResource(R.string.navbar_corner_radius),
                    valueText = "${config.cornerRadiusDp.roundToInt()} dp",
                    value = config.cornerRadiusDp,
                    range = 8f..44f,
                    onChange = { onConfigChange(config.copy(cornerRadiusDp = it)) }
                )
                ConfigSliderRow(
                    label = stringResource(R.string.navbar_border_width),
                    valueText = String.format(Locale.US, "%.1f dp", config.borderWidthDp),
                    value = config.borderWidthDp,
                    range = 0f..3.5f,
                    onChange = { onConfigChange(config.copy(borderWidthDp = it)) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                SectionLabel(stringResource(R.string.navbar_color_section))
                ConfigSliderRow(
                    label = stringResource(R.string.navbar_opacity),
                    valueText = "${(config.bgAlpha * 100f).roundToInt()}%",
                    value = config.bgAlpha,
                    range = 0.35f..1.0f,
                    onChange = { onConfigChange(config.copy(bgAlpha = it)) }
                )

                Text(
                    text = stringResource(R.string.navbar_bg_color),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    bgChoices.forEach { argb ->
                        val selected = config.bgColorArgb == argb
                        if (argb == NavBarConfig.COLOR_DEFAULT) {
                            FilterChip(
                                selected = selected,
                                onClick = { onConfigChange(config.copy(bgColorArgb = argb)) },
                                label = { Text(stringResource(R.string.navbar_color_default)) }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 36.dp else 32.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    )
                                    .clickable { onConfigChange(config.copy(bgColorArgb = argb)) }
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.navbar_accent_color),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    accentChoices.forEach { argb ->
                        val selected = config.accentColorArgb == argb
                        when (argb) {
                            NavBarConfig.COLOR_DEFAULT -> {
                                FilterChip(
                                    selected = selected,
                                    onClick = { onConfigChange(config.copy(accentColorArgb = argb)) },
                                    label = { Text(stringResource(R.string.navbar_color_default)) }
                                )
                            }
                            NavBarConfig.COLOR_MATCH_LIGHTBAR -> {
                                FilterChip(
                                    selected = selected,
                                    onClick = { onConfigChange(config.copy(accentColorArgb = argb)) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = if (Ds4ColorMath.isAtMinFloor(liveLightColorInt)) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                Color(liveLightColorInt)
                                            },
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text(stringResource(R.string.navbar_color_lightbar)) }
                                )
                            }
                            else -> {
                                Box(
                                    modifier = Modifier
                                        .size(if (selected) 36.dp else 32.dp)
                                        .clip(CircleShape)
                                        .background(Color(argb))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                            shape = CircleShape
                                        )
                                        .clickable { onConfigChange(config.copy(accentColorArgb = argb)) }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.navbar_show_labels),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(
                        checked = config.showLabels,
                        onCheckedChange = { onConfigChange(config.copy(showLabels = it)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun ConfigSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Slider(
            value = value.coerceIn(range),
            onValueChange = { onChange(it.coerceIn(range)) },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        )
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                trailing?.invoke()
            }
            content()
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    granted: Boolean,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (granted) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = StatusGreen,
                modifier = Modifier.size(20.dp)
            )
        } else {
            FilledTonalButton(onClick = onRequest) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_grant))
            }
        }
    }
}

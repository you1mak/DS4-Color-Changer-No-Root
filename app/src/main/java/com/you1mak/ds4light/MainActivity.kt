package com.you1mak.ds4light

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.hardware.BatteryState
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.you1mak.ds4light.data.AppLanguage
import com.you1mak.ds4light.data.AppTab
import com.you1mak.ds4light.data.ColorPreset
import com.you1mak.ds4light.data.ControllerInfo
import com.you1mak.ds4light.data.ControllerScanner
import com.you1mak.ds4light.data.Ds4Preferences
import com.you1mak.ds4light.data.EffectMode
import com.you1mak.ds4light.data.ThemeMode
import com.you1mak.ds4light.ui.components.FloatingNavBar
import com.you1mak.ds4light.ui.components.FloatingNavItem
import com.you1mak.ds4light.ui.screens.EffectsScreen
import com.you1mak.ds4light.ui.screens.PresetsScreen
import com.you1mak.ds4light.ui.screens.SettingsScreen
import com.you1mak.ds4light.ui.screens.StudioScreen
import com.you1mak.ds4light.ui.theme.Ds4LightTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val langTag = runCatching {
            newBase.getSharedPreferences(Ds4LightService.PREFS, Context.MODE_PRIVATE)
                .getString("ui_language", AppLanguage.SYSTEM.key)
                .let { AppLanguage.fromKey(it).tag }
        }.getOrNull()
        if (langTag != null) {
            val locale = Locale.forLanguageTag(langTag)
            Locale.setDefault(locale)
            val config = Configuration(newBase.resources.configuration).apply {
                setLocale(locale)
                setLayoutDirection(locale)
            }
            super.attachBaseContext(newBase.createConfigurationContext(config))
        } else {
            super.attachBaseContext(newBase)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val prefs = Ds4Preferences(this)
        Ds4ColorMath.setAllowPureBlack(prefs.allowPureBlack)

        setContent {
            var themeMode by remember { mutableStateOf(prefs.themeMode) }
            var language by remember { mutableStateOf(prefs.language) }

            Ds4LightTheme(themeMode = themeMode) {
                Ds4LightApp(
                    prefs = prefs,
                    themeMode = themeMode,
                    language = language,
                    onThemeChange = { next ->
                        themeMode = next
                        prefs.themeMode = next
                    },
                    onLanguageChange = { next ->
                        if (next != language) {
                            language = next
                            prefs.language = next
                            recreate()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun Ds4LightApp(
    prefs: Ds4Preferences,
    themeMode: ThemeMode,
    language: AppLanguage,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(AppTab.STUDIO) }
    var baseColor by remember { mutableIntStateOf(prefs.baseColor) }
    var secondaryColor by remember { mutableIntStateOf(prefs.secondaryColor) }
    var brightness by remember { mutableIntStateOf(prefs.brightness) }
    var effectMode by remember { mutableStateOf(prefs.effectMode) }
    var effectSpeed by remember { mutableFloatStateOf(prefs.effectSpeed) }
    var autoStartOnApply by remember { mutableStateOf(prefs.autoStartOnApply) }
    var allowPureBlack by remember { mutableStateOf(prefs.allowPureBlack) }
    var navBarConfig by remember { mutableStateOf(prefs.loadNavBarConfig()) }
    var recentColors by remember { mutableStateOf(prefs.loadRecentColors()) }
    var customPresets by remember { mutableStateOf(prefs.loadCustomPresets()) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var presetNameDraft by remember { mutableStateOf("") }

    // Live foreground service snapshot
    var snapshot by remember { mutableStateOf(Ds4LightService.getCurrentSnapshot()) }
    var controllers by remember { mutableStateOf(ControllerScanner.scanAll()) }
    val primaryController = remember(controllers) { ControllerScanner.pickPrimary(controllers) }

    // Permissions state
    var hasBluetoothPermission by remember {
        mutableStateOf(checkBluetoothGranted(context))
    }
    var hasNotificationPermission by remember {
        mutableStateOf(checkNotificationGranted(context))
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    val btLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasBluetoothPermission = granted
        if (granted && Build.VERSION.SDK_INT >= 33 && !hasNotificationPermission) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun requestBluetooth() {
        if (Build.VERSION.SDK_INT >= 31 && !hasBluetoothPermission) {
            btLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
        }
    }

    fun requestNotification() {
        if (Build.VERSION.SDK_INT >= 33 && !hasNotificationPermission) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Listen to service state changes cleanly
    DisposableEffect(Unit) {
        val listener = Ds4LightService.StateListener { next ->
            snapshot = next
        }
        Ds4LightService.setStateListener(listener)
        onDispose {
            Ds4LightService.setStateListener(null)
        }
    }

    // Poll controller list & battery every second while visible
    LaunchedEffect(Unit) {
        while (true) {
            controllers = ControllerScanner.scanAll()
            hasBluetoothPermission = checkBluetoothGranted(context)
            hasNotificationPermission = checkNotificationGranted(context)
            delay(1000L)
        }
    }

    // Smooth UI preview animation clock when effects are selected & service is stopped
    var previewTickMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(effectMode, effectSpeed, snapshot.running) {
        if (!snapshot.running && effectMode != EffectMode.STATIC) {
            val start = System.currentTimeMillis()
            while (true) {
                previewTickMs = System.currentTimeMillis() - start
                delay(48L)
            }
        } else {
            previewTickMs = 0L
        }
    }

    val effectiveStaticColor = remember(baseColor, brightness, allowPureBlack) {
        Ds4ColorMath.effectiveColor(baseColor, brightness)
    }

    val previewColorInt = remember(
        snapshot.running,
        snapshot.activeColor,
        baseColor,
        secondaryColor,
        brightness,
        effectMode,
        effectSpeed,
        allowPureBlack,
        previewTickMs,
        primaryController
    ) {
        if (snapshot.running) {
            Ds4ColorMath.enforceMinRgb(snapshot.activeColor)
        } else {
            computeLocalPreviewColor(
                mode = effectMode,
                baseColor = baseColor,
                secondaryColor = secondaryColor,
                brightness = brightness,
                speed = effectSpeed,
                elapsedMs = previewTickMs,
                primaryController = primaryController
            )
        }
    }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    fun pushToServiceIfActive(
        nextBase: Int = baseColor,
        nextSecondary: Int = secondaryColor,
        nextBrightness: Int = brightness,
        nextEffect: EffectMode = effectMode,
        nextSpeed: Float = effectSpeed,
        forceStart: Boolean = false
    ) {
        val eff = Ds4ColorMath.effectiveColor(nextBase, nextBrightness)
        prefs.baseColor = nextBase
        prefs.secondaryColor = nextSecondary
        prefs.brightness = nextBrightness
        prefs.effectMode = nextEffect
        prefs.effectSpeed = nextSpeed
        prefs.saveLastColor(eff)

        val shouldStart = (forceStart || autoStartOnApply) && !Ds4LightService.isRunning()
        if (shouldStart) {
            if (!hasBluetoothPermission) {
                if (forceStart) {
                    showMessage(context.getString(R.string.toast_bt_required))
                    requestBluetooth()
                }
                return
            }
            if (nextEffect == EffectMode.STATIC) {
                Ds4LightService.startWithColor(context, eff)
            } else {
                Ds4LightService.setEffect(
                    context,
                    nextEffect.serviceKey,
                    nextBase,
                    nextSecondary,
                    nextBrightness,
                    nextSpeed,
                    true
                )
            }
            return
        }

        if (Ds4LightService.isRunning()) {
            if (nextEffect == EffectMode.STATIC) {
                Ds4LightService.setColor(context, eff)
            } else {
                Ds4LightService.setEffect(
                    context,
                    nextEffect.serviceKey,
                    nextBase,
                    nextSecondary,
                    nextBrightness,
                    nextSpeed,
                    false
                )
            }
        }
    }

    fun toggleService() {
        if (Ds4LightService.isRunning()) {
            Ds4LightService.stop(context)
            showMessage(context.getString(R.string.toast_service_stopped))
        } else {
            if (!hasBluetoothPermission) {
                showMessage(context.getString(R.string.toast_bt_required))
                requestBluetooth()
                return
            }
            pushToServiceIfActive(forceStart = true)
            showMessage(context.getString(R.string.toast_service_started))
        }
    }

    fun refreshControllers() {
        controllers = ControllerScanner.scanAll()
        if (Ds4LightService.isRunning()) {
            Ds4LightService.refresh(context)
        }
        showMessage(context.getString(R.string.toast_refreshing))
    }

    val navItems = remember {
        listOf(
            FloatingNavItem(AppTab.STUDIO, R.string.nav_studio, Icons.Rounded.Palette),
            FloatingNavItem(AppTab.EFFECTS, R.string.nav_effects, Icons.Rounded.AutoAwesome),
            FloatingNavItem(AppTab.PRESETS, R.string.nav_presets, Icons.Rounded.Bookmarks),
            FloatingNavItem(AppTab.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings)
        )
    }

    val effNav = navBarConfig.effective()
    val listBottomPadding = (effNav.heightDp + effNav.bottomOffsetDp + 44f).dp

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = (effNav.heightDp + effNav.bottomOffsetDp + 10f).dp)
                )
            },
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = stringResource(R.string.app_tagline),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val indicator = if (Ds4ColorMath.isAtMinFloor(previewColorInt)) {
                                    Color(0xFF282D3C)
                                } else {
                                    Color(previewColorInt)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(indicator)
                                        .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                )
                                Text(
                                    text = if (snapshot.running) {
                                        stringResource(R.string.pill_live)
                                    } else {
                                        stringResource(R.string.pill_idle)
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                Crossfade(
                    targetState = activeTab,
                    animationSpec = tween(durationMillis = 200),
                    label = "tabTransition"
                ) { tab ->
                    when (tab) {
                        AppTab.STUDIO -> StudioScreen(
                            baseColorInt = baseColor,
                            brightness = brightness,
                            previewColorInt = previewColorInt,
                            serviceRunning = snapshot.running,
                            primaryController = primaryController,
                            activeEffect = effectMode,
                            recentColors = recentColors,
                            needsBluetoothPermission = !hasBluetoothPermission,
                            onRequestBluetoothPermission = { requestBluetooth() },
                            onBaseColorChange = { next ->
                                baseColor = next
                                if (effectMode != EffectMode.STATIC && effectMode != EffectMode.BREATHING && effectMode != EffectMode.DUAL_PULSE && effectMode != EffectMode.STROBE) {
                                    effectMode = EffectMode.STATIC
                                }
                                pushToServiceIfActive(nextBase = next, nextEffect = effectMode)
                            },
                            onBrightnessChange = { next ->
                                brightness = next
                                pushToServiceIfActive(nextBrightness = next)
                            },
                            onApplyQuickColor = { c, br ->
                                baseColor = c
                                brightness = br
                                effectMode = EffectMode.STATIC
                                recentColors = prefs.pushRecentColor(Ds4ColorMath.effectiveColor(c, br))
                                pushToServiceIfActive(nextBase = c, nextBrightness = br, nextEffect = EffectMode.STATIC)
                            },
                            onCopyHex = { hex ->
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("DS4 Color", hex))
                                showMessage(context.getString(R.string.toast_hex_copied, hex))
                            },
                            onToggleService = { toggleService() },
                            onRefresh = { refreshControllers() },
                            onSavePreset = {
                                presetNameDraft = ""
                                showSaveDialog = true
                            },
                            bottomContentPadding = listBottomPadding
                        )

                        AppTab.EFFECTS -> EffectsScreen(
                            baseColorInt = baseColor,
                            secondaryColorInt = secondaryColor,
                            brightness = brightness,
                            previewColorInt = previewColorInt,
                            effectMode = effectMode,
                            effectSpeed = effectSpeed,
                            serviceRunning = snapshot.running,
                            primaryController = primaryController,
                            onSelectEffect = { next ->
                                effectMode = next
                                pushToServiceIfActive(nextEffect = next)
                            },
                            onSpeedChange = { next ->
                                effectSpeed = next
                                pushToServiceIfActive(nextSpeed = next)
                            },
                            onBaseColorChange = { next ->
                                baseColor = next
                                pushToServiceIfActive(nextBase = next)
                            },
                            onSecondaryColorChange = { next ->
                                secondaryColor = next
                                pushToServiceIfActive(nextSecondary = next)
                            },
                            onToggleService = { toggleService() },
                            onRefresh = { refreshControllers() },
                            onSavePreset = {
                                presetNameDraft = ""
                                showSaveDialog = true
                            },
                            bottomContentPadding = listBottomPadding
                        )

                        AppTab.PRESETS -> PresetsScreen(
                            customPresets = customPresets,
                            currentBaseColor = baseColor,
                            currentBrightness = brightness,
                            currentEffect = effectMode,
                            onApplyPreset = { preset ->
                                baseColor = preset.baseColor
                                secondaryColor = preset.secondaryColor
                                brightness = preset.brightness
                                effectMode = preset.effectMode
                                effectSpeed = preset.speed
                                recentColors = prefs.pushRecentColor(
                                    Ds4ColorMath.effectiveColor(preset.baseColor, preset.brightness)
                                )
                                pushToServiceIfActive(
                                    nextBase = preset.baseColor,
                                    nextSecondary = preset.secondaryColor,
                                    nextBrightness = preset.brightness,
                                    nextEffect = preset.effectMode,
                                    nextSpeed = preset.speed
                                )
                                showMessage(context.getString(R.string.toast_preset_applied, preset.name))
                            },
                            onDeletePreset = { preset ->
                                customPresets = customPresets.filterNot { it.id == preset.id }
                                prefs.saveCustomPresets(customPresets)
                                showMessage(context.getString(R.string.toast_preset_deleted))
                            },
                            onRequestSavePreset = {
                                presetNameDraft = ""
                                showSaveDialog = true
                            },
                            bottomContentPadding = listBottomPadding
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            themeMode = themeMode,
                            language = language,
                            autoStartOnApply = autoStartOnApply,
                            allowPureBlack = allowPureBlack,
                            navBarConfig = navBarConfig,
                            controllers = controllers,
                            activeColorInt = previewColorInt,
                            hasBluetoothPermission = hasBluetoothPermission,
                            hasNotificationPermission = hasNotificationPermission,
                            onThemeChange = onThemeChange,
                            onLanguageChange = onLanguageChange,
                            onAutoStartChange = { enabled ->
                                autoStartOnApply = enabled
                                prefs.autoStartOnApply = enabled
                            },
                            onAllowPureBlackChange = { allow ->
                                allowPureBlack = allow
                                prefs.allowPureBlack = allow
                                Ds4LightService.setAllowPureBlack(context, allow)
                            },
                            onNavBarConfigChange = { next ->
                                navBarConfig = next
                                prefs.saveNavBarConfig(next)
                            },
                            onRefreshScan = { refreshControllers() },
                            onRequestBluetooth = { requestBluetooth() },
                            onRequestNotification = { requestNotification() },
                            bottomContentPadding = listBottomPadding
                        )
                    }
                }
            }
        }

        FloatingNavBar(
            items = navItems,
            activeTab = activeTab,
            config = navBarConfig,
            liveLightColorInt = previewColorInt,
            onSelect = { activeTab = it },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(stringResource(R.string.dialog_save_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (Ds4ColorMath.isAtMinFloor(effectiveStaticColor)) {
                                        Color(0xFF1A1D28)
                                    } else {
                                        Color(effectiveStaticColor)
                                    }
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        )
                        Text(
                            text = "${Ds4ColorMath.toHex(effectiveStaticColor)} • $brightness%",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    OutlinedTextField(
                        value = presetNameDraft,
                        onValueChange = { presetNameDraft = it.take(32) },
                        label = { Text(stringResource(R.string.dialog_preset_name_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalName = presetNameDraft.trim().ifEmpty {
                            "DS4 ${Ds4ColorMath.toHex(effectiveStaticColor)}"
                        }
                        val created = ColorPreset(
                            name = finalName,
                            baseColor = baseColor,
                            brightness = brightness,
                            effectMode = effectMode,
                            secondaryColor = secondaryColor,
                            speed = effectSpeed,
                            isBuiltIn = false
                        )
                        customPresets = listOf(created) + customPresets
                        prefs.saveCustomPresets(customPresets)
                        recentColors = prefs.pushRecentColor(effectiveStaticColor)
                        showSaveDialog = false
                        showMessage(context.getString(R.string.toast_preset_saved, finalName))
                    }
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

private fun checkBluetoothGranted(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= 31) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

private fun checkNotificationGranted(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= 33) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

private fun computeLocalPreviewColor(
    mode: EffectMode,
    baseColor: Int,
    secondaryColor: Int,
    brightness: Int,
    speed: Float,
    elapsedMs: Long,
    primaryController: ControllerInfo?
): Int {
    val safeSpeed = speed.coerceIn(0.25f, 3.0f)
    return when (mode) {
        EffectMode.STATIC -> Ds4ColorMath.effectiveColor(baseColor, brightness)
        EffectMode.BREATHING -> {
            val cycleMs = (3200f / safeSpeed).toLong().coerceAtLeast(400L)
            val phase = (elapsedMs % cycleMs).toDouble() / cycleMs.toDouble()
            val wave = (0.5 - 0.5 * cos(phase * PI * 2.0)).toFloat()
            Ds4ColorMath.lerpColor(
                Ds4ColorMath.getMinColor(),
                Ds4ColorMath.effectiveColor(baseColor, brightness),
                wave
            )
        }
        EffectMode.RAINBOW -> {
            val cycleMs = (7000f / safeSpeed).toLong().coerceAtLeast(700L)
            val hue = ((elapsedMs % cycleMs).toDouble() / cycleMs.toDouble() * 360.0).toFloat()
            Ds4ColorMath.effectiveColor(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f)), brightness)
        }
        EffectMode.DUAL_PULSE -> {
            val cycleMs = (2800f / safeSpeed).toLong().coerceAtLeast(400L)
            val phase = (elapsedMs % cycleMs).toDouble() / cycleMs.toDouble()
            val wave = (0.5 - 0.5 * cos(phase * PI * 2.0)).toFloat()
            Ds4ColorMath.lerpColor(
                Ds4ColorMath.effectiveColor(baseColor, brightness),
                Ds4ColorMath.effectiveColor(secondaryColor, brightness),
                wave
            )
        }
        EffectMode.STROBE -> {
            val half = (420f / safeSpeed).toLong().coerceAtLeast(110L)
            val on = ((elapsedMs / half) % 2L) == 0L
            if (on) Ds4ColorMath.effectiveColor(baseColor, brightness) else Ds4ColorMath.getMinColor()
        }
        EffectMode.BATTERY_SYNC -> {
            val target = when {
                primaryController == null || !primaryController.batteryPresent -> baseColor
                primaryController.batteryStatusCode == BatteryState.STATUS_CHARGING -> {
                    val cycleMs = (2400f / safeSpeed).toLong().coerceAtLeast(500L)
                    val phase = (elapsedMs % cycleMs).toDouble() / cycleMs.toDouble()
                    val wave = (0.5 - 0.5 * cos(phase * PI * 2.0)).toFloat()
                    Ds4ColorMath.lerpColor(AndroidColor.rgb(0, 60, 90), AndroidColor.rgb(0, 230, 255), wave)
                }
                (primaryController.batteryPercent ?: 100) >= 60 -> AndroidColor.rgb(0, 230, 118)
                (primaryController.batteryPercent ?: 100) >= 25 -> AndroidColor.rgb(255, 171, 0)
                else -> {
                    val pulse = (0.5 - 0.5 * cos((elapsedMs % 1600L) / 1600.0 * PI * 2.0)).toFloat()
                    Ds4ColorMath.lerpColor(AndroidColor.rgb(40, 2, 6), AndroidColor.rgb(255, 23, 68), pulse)
                }
            }
            Ds4ColorMath.effectiveColor(target, brightness)
        }
    }
}

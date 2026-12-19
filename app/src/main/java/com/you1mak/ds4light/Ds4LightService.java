package com.you1mak.ds4light;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.hardware.BatteryState;
import android.hardware.input.InputManager;
import android.hardware.lights.Light;
import android.hardware.lights.LightState;
import android.hardware.lights.LightsManager;
import android.hardware.lights.LightsRequest;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.view.InputDevice;

import java.util.List;

/**
 * Foreground service that controls DualShock 4 / DualSense / DS4-mode controllers
 * strictly through Android's public InputDevice LightsManager API.
 * No root, no su, no Shizuku, no sysfs, and no extra permissions.
 */
public class Ds4LightService extends Service implements InputManager.InputDeviceListener {
    // Original public contract (preserved verbatim)
    public static final String ACTION_SET_COLOR = "com.you1mak.ds4light.SET_COLOR";
    public static final String ACTION_STOP = "com.you1mak.ds4light.STOP";
    public static final String ACTION_REFRESH = "com.you1mak.ds4light.REFRESH";
    public static final String EXTRA_COLOR = "color";

    // Extended effect actions (non-breaking additions)
    public static final String ACTION_SET_EFFECT = "com.you1mak.ds4light.SET_EFFECT";
    public static final String EXTRA_EFFECT_MODE = "effectMode";
    public static final String EXTRA_EFFECT_SPEED = "effectSpeed";
    public static final String EXTRA_BASE_COLOR = "baseColor";
    public static final String EXTRA_SECONDARY_COLOR = "secondaryColor";
    public static final String EXTRA_BRIGHTNESS = "brightness";

    // Effect identifiers
    public static final String EFFECT_STATIC = "STATIC";
    public static final String EFFECT_BREATHING = "BREATHING";
    public static final String EFFECT_RAINBOW = "RAINBOW";
    public static final String EFFECT_DUAL_PULSE = "DUAL_PULSE";
    public static final String EFFECT_STROBE = "STROBE";
    public static final String EFFECT_BATTERY_SYNC = "BATTERY_SYNC";

    // SharedPreferences keys (original keys preserved verbatim)
    public static final String PREFS = "state";
    public static final String PREF_COLOR = "color";
    public static final String PREF_BASE_COLOR = "baseColor";
    public static final String PREF_BRIGHTNESS = "brightness";
    public static final String PREF_EFFECT_MODE = "effectMode";
    public static final String PREF_SECONDARY_COLOR = "secondaryColor";
    public static final String PREF_EFFECT_SPEED = "effectSpeed";
    public static final String PREF_ALLOW_PURE_BLACK = "allowPureBlack";
    public static final String ACTION_SET_MIN_MODE = "com.you1mak.ds4light.SET_MIN_MODE";
    public static final String EXTRA_ALLOW_PURE_BLACK = "allowPureBlack";

    private static final int NOTIFICATION_ID = 1001;
    private static final String CHANNEL_ID = "ds4_light_service";

    private static volatile boolean running;
    private static volatile Runnable statusListener;
    private static volatile StateListener stateListener;
    private static volatile ServiceSnapshot currentSnapshot = ServiceSnapshot.stopped();

    public interface StateListener {
        void onStateChanged(ServiceSnapshot snapshot);
    }

    public static final class ServiceSnapshot {
        public final boolean running;
        public final boolean deviceConnected;
        public final boolean hasRgbLight;
        public final boolean sessionOpen;
        public final String deviceName;
        public final String statusMessage;
        public final int activeColor;
        public final String effectMode;

        public ServiceSnapshot(
                boolean running,
                boolean deviceConnected,
                boolean hasRgbLight,
                boolean sessionOpen,
                String deviceName,
                String statusMessage,
                int activeColor,
                String effectMode
        ) {
            this.running = running;
            this.deviceConnected = deviceConnected;
            this.hasRgbLight = hasRgbLight;
            this.sessionOpen = sessionOpen;
            this.deviceName = deviceName;
            this.statusMessage = statusMessage;
            this.activeColor = activeColor;
            this.effectMode = effectMode;
        }

        public static ServiceSnapshot stopped() {
            return new ServiceSnapshot(
                    false,
                    false,
                    false,
                    false,
                    "",
                    "Stopped",
                    Ds4ColorMath.enforceMinRgb(Color.rgb(0, 0, 64)),
                    EFFECT_STATIC
            );
        }
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private InputManager inputManager;
    private InputDevice selectedDevice;
    private LightsManager lightsManager;
    private LightsManager.LightsSession lightsSession;
    private Light rgbLight;

    private int color = Color.rgb(0, 0, 64);
    private int baseColor = Color.rgb(0, 120, 255);
    private int secondaryColor = Color.rgb(255, 0, 170);
    private int brightness = 100;
    private String effectMode = EFFECT_STATIC;
    private float effectSpeed = 1.0f;
    private long effectStartMs = SystemClock.elapsedRealtime();
    private long lastNotificationUpdateMs = 0L;
    private String lastNotificationText = "Waiting for DualShock 4";
    private boolean hasRgbLight;
    private boolean sessionOpen;

    private final Runnable reapplyRunnable = this::applyCurrentColorToDevice;
    private final Runnable effectTickRunnable = this::tickEffect;

    public static boolean isRunning() {
        return running;
    }

    public static ServiceSnapshot getCurrentSnapshot() {
        return currentSnapshot;
    }

    public static void setStatusListener(Runnable listener) {
        statusListener = listener;
        if (listener != null) listener.run();
    }

    public static void setStateListener(StateListener listener) {
        stateListener = listener;
        if (listener != null) listener.onStateChanged(currentSnapshot);
    }

    private static void notifyStatusChanged() {
        Runnable listener = statusListener;
        if (listener != null) listener.run();
        StateListener sl = stateListener;
        if (sl != null) sl.onStateChanged(currentSnapshot);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        running = true;

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        Ds4ColorMath.setAllowPureBlack(prefs.getBoolean(PREF_ALLOW_PURE_BLACK, false));
        baseColor = prefs.getInt(PREF_BASE_COLOR, Color.rgb(0, 120, 255));
        secondaryColor = prefs.getInt(PREF_SECONDARY_COLOR, Color.rgb(255, 0, 170));
        brightness = Math.max(0, Math.min(100, prefs.getInt(PREF_BRIGHTNESS, 100)));
        effectMode = sanitizeEffect(prefs.getString(PREF_EFFECT_MODE, EFFECT_STATIC));
        effectSpeed = clampSpeed(prefs.getFloat(PREF_EFFECT_SPEED, 1.0f));
        color = Ds4ColorMath.enforceMinRgb(prefs.getInt(PREF_COLOR, Ds4ColorMath.effectiveColor(baseColor, brightness)));
        effectStartMs = SystemClock.elapsedRealtime();

        publishSnapshot("Waiting for DualShock 4");

        createNotificationChannel();
        startForeground(
                NOTIFICATION_ID,
                buildNotification("Waiting for DualShock 4", color),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
        );

        inputManager = (InputManager) getSystemService(Context.INPUT_SERVICE);
        if (inputManager != null) {
            inputManager.registerInputDeviceListener(this, handler);
        }
        scanForDs4();
        scheduleEffectIfNeeded();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if (ACTION_REFRESH.equals(action)) {
                scanForDs4();
                return START_STICKY;
            }
            if (ACTION_STOP.equals(action)) {
                stopSelf();
                return START_NOT_STICKY;
            }
            if (ACTION_SET_MIN_MODE.equals(action) && intent.hasExtra(EXTRA_ALLOW_PURE_BLACK)) {
                boolean allow = intent.getBooleanExtra(EXTRA_ALLOW_PURE_BLACK, false);
                Ds4ColorMath.setAllowPureBlack(allow);
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                        .putBoolean(PREF_ALLOW_PURE_BLACK, allow)
                        .apply();
                if (EFFECT_STATIC.equals(effectMode)) {
                    color = Ds4ColorMath.effectiveColor(baseColor, brightness);
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit().putInt(PREF_COLOR, color).apply();
                    applyCurrentColorToDevice();
                    updateNotificationThrottled(activeNotificationText(), color, true);
                    publishSnapshot(activeStatusText());
                }
                return START_STICKY;
            }
            if (ACTION_SET_COLOR.equals(action) && intent.hasExtra(EXTRA_COLOR)) {
                int requested = intent.getIntExtra(EXTRA_COLOR, color);
                color = Ds4ColorMath.enforceMinRgb(requested);
                effectMode = EFFECT_STATIC;
                stopEffectLoop();
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                        .putInt(PREF_COLOR, color)
                        .putString(PREF_EFFECT_MODE, EFFECT_STATIC)
                        .apply();
                applyCurrentColorToDevice();
                updateNotificationThrottled(activeNotificationText(), color, true);
                publishSnapshot(activeStatusText());
                return START_STICKY;
            }
            if (ACTION_SET_EFFECT.equals(action)) {
                effectMode = sanitizeEffect(intent.getStringExtra(EXTRA_EFFECT_MODE));
                baseColor = intent.getIntExtra(EXTRA_BASE_COLOR, baseColor);
                secondaryColor = intent.getIntExtra(EXTRA_SECONDARY_COLOR, secondaryColor);
                brightness = Math.max(0, Math.min(100, intent.getIntExtra(EXTRA_BRIGHTNESS, brightness)));
                effectSpeed = clampSpeed(intent.getFloatExtra(EXTRA_EFFECT_SPEED, effectSpeed));

                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                        .putString(PREF_EFFECT_MODE, effectMode)
                        .putInt(PREF_BASE_COLOR, baseColor)
                        .putInt(PREF_SECONDARY_COLOR, secondaryColor)
                        .putInt(PREF_BRIGHTNESS, brightness)
                        .putFloat(PREF_EFFECT_SPEED, effectSpeed)
                        .apply();

                if (EFFECT_STATIC.equals(effectMode)) {
                    stopEffectLoop();
                    color = Ds4ColorMath.effectiveColor(baseColor, brightness);
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit().putInt(PREF_COLOR, color).apply();
                    applyCurrentColorToDevice();
                    updateNotificationThrottled(activeNotificationText(), color, true);
                    publishSnapshot(activeStatusText());
                } else {
                    effectStartMs = SystemClock.elapsedRealtime();
                    scheduleEffectIfNeeded();
                    updateNotificationThrottled(activeNotificationText(), color, true);
                    publishSnapshot(activeStatusText());
                }
                return START_STICKY;
            }
        }
        return START_STICKY;
    }

    public static void start(Context context) {
        Intent intent = new Intent(context, Ds4LightService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    /** Starts the foreground service and applies the requested color in the same request. */
    public static void startWithColor(Context context, int color) {
        int safeColor = Ds4ColorMath.enforceMinRgb(color);
        Intent intent = new Intent(context, Ds4LightService.class)
                .setAction(ACTION_SET_COLOR)
                .putExtra(EXTRA_COLOR, safeColor);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    public static void setColor(Context context, int color) {
        int safeColor = Ds4ColorMath.enforceMinRgb(color);
        Intent intent = new Intent(context, Ds4LightService.class)
                .setAction(ACTION_SET_COLOR)
                .putExtra(EXTRA_COLOR, safeColor);
        context.startService(intent);
    }

    public static void setEffect(
            Context context,
            String mode,
            int baseColor,
            int secondaryColor,
            int brightness,
            float speed,
            boolean startIfNeeded
    ) {
        Intent intent = new Intent(context, Ds4LightService.class)
                .setAction(ACTION_SET_EFFECT)
                .putExtra(EXTRA_EFFECT_MODE, sanitizeEffect(mode))
                .putExtra(EXTRA_BASE_COLOR, baseColor)
                .putExtra(EXTRA_SECONDARY_COLOR, secondaryColor)
                .putExtra(EXTRA_BRIGHTNESS, Math.max(0, Math.min(100, brightness)))
                .putExtra(EXTRA_EFFECT_SPEED, clampSpeed(speed));
        if (startIfNeeded && !running && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    public static void refresh(Context context) {
        Intent intent = new Intent(context, Ds4LightService.class).setAction(ACTION_REFRESH);
        context.startService(intent);
    }

    public static void stop(Context context) {
        context.stopService(new Intent(context, Ds4LightService.class));
    }

    public static void setAllowPureBlack(Context context, boolean allow) {
        Ds4ColorMath.setAllowPureBlack(allow);
        if (!running) return;
        Intent intent = new Intent(context, Ds4LightService.class)
                .setAction(ACTION_SET_MIN_MODE)
                .putExtra(EXTRA_ALLOW_PURE_BLACK, allow);
        context.startService(intent);
    }

    private void scanForDs4() {
        handler.post(() -> {
            InputDevice best = null;
            for (int id : InputDevice.getDeviceIds()) {
                InputDevice device = InputDevice.getDevice(id);
                if (device == null || !isLikelySupportedController(device)) continue;
                if (findRgbLight(device) != null) {
                    best = device;
                    break;
                }
                if (best == null) best = device;
            }
            if (best != null) {
                attach(best);
            } else {
                selectedDevice = null;
                closeSessionSafely();
                updateNotificationThrottled("Waiting for DualShock 4", color, true);
                publishSnapshot("Waiting for DualShock 4");
            }
        });
    }

    public static boolean isLikelySupportedController(InputDevice device) {
        int vid = device.getVendorId();
        int pid = device.getProductId();
        // Sony PlayStation controllers: DS4 v1, DS4 v2, DualSense, DualSense Edge
        if (vid == 0x054C && (pid == 0x05C4 || pid == 0x09CC || pid == 0x0CE6 || pid == 0x0DF2)) {
            return true;
        }
        String name = device.getName() == null ? "" : device.getName().toLowerCase();
        return name.contains("dualshock 4")
                || name.contains("dualshock")
                || name.contains("dualsense")
                || name.contains("wireless controller")
                || name.contains("playstation 4 controller")
                || name.contains("playstation 5 controller");
    }

    public static Light findRgbLight(InputDevice device) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null;
        try {
            List<Light> lights = device.getLightsManager().getLights();
            for (Light light : lights) {
                if (light.hasRgbControl()) return light;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private void attach(InputDevice device) {
        handler.post(() -> {
            if (selectedDevice != null && selectedDevice.getId() == device.getId() && lightsSession != null) {
                applyCurrentColorToDevice();
                publishSnapshot(activeStatusText());
                return;
            }
            closeSessionSafely();
            selectedDevice = device;
            lightsManager = device.getLightsManager();
            rgbLight = findRgbLight(device);
            hasRgbLight = rgbLight != null;
            if (rgbLight == null) {
                sessionOpen = false;
                updateNotificationThrottled("Controller found, no RGB light exposed", color, true);
                publishSnapshot("No RGB light exposed");
                return;
            }
            try {
                lightsSession = lightsManager.openSession();
                sessionOpen = true;
                updateNotificationThrottled("Connected: " + safeName(device), color, true);
                applyCurrentColorToDevice();
                scheduleEffectIfNeeded();
                publishSnapshot(activeStatusText());
            } catch (Throwable t) {
                lightsSession = null;
                sessionOpen = false;
                updateNotificationThrottled("Controller found, light session failed", color, true);
                publishSnapshot("Light session failed");
            }
        });
    }

    private void applyCurrentColorToDevice() {
        int safeColor = Ds4ColorMath.enforceMinRgb(color);
        color = safeColor;
        if (selectedDevice == null || lightsSession == null || rgbLight == null) {
            return;
        }
        try {
            LightState state = new LightState.Builder().setColor(safeColor).build();
            LightsRequest request = new LightsRequest.Builder()
                    .addLight(rgbLight, state)
                    .build();
            lightsSession.requestLights(request);
            if (EFFECT_STATIC.equals(effectMode)) {
                updateNotificationThrottled(activeNotificationText(), safeColor, false);
                publishSnapshot(activeStatusText());
            }
        } catch (Throwable t) {
            handler.removeCallbacks(reapplyRunnable);
            handler.postDelayed(reapplyRunnable, 500);
        }
    }

    private void scheduleEffectIfNeeded() {
        stopEffectLoop();
        if (!EFFECT_STATIC.equals(effectMode) && running) {
            handler.post(effectTickRunnable);
        }
    }

    private void stopEffectLoop() {
        handler.removeCallbacks(effectTickRunnable);
    }

    private void tickEffect() {
        if (!running || EFFECT_STATIC.equals(effectMode)) {
            return;
        }
        long elapsedMs = SystemClock.elapsedRealtime() - effectStartMs;
        float speed = clampSpeed(effectSpeed);
        int nextColor;
        long nextDelayMs = 60L;

        switch (effectMode) {
            case EFFECT_BREATHING: {
                float cycleMs = 3200f / speed;
                double phase = (elapsedMs % (long) Math.max(400f, cycleMs)) / (double) Math.max(400f, cycleMs);
                float wave = (float) (0.5 - 0.5 * Math.cos(phase * Math.PI * 2.0));
                int peak = Ds4ColorMath.effectiveColor(baseColor, brightness);
                nextColor = Ds4ColorMath.lerpColor(Ds4ColorMath.getMinColor(), peak, wave);
                nextDelayMs = 55L;
                break;
            }
            case EFFECT_RAINBOW: {
                float cycleMs = 7000f / speed;
                float hue = (float) ((elapsedMs % (long) Math.max(700f, cycleMs)) / (double) Math.max(700f, cycleMs) * 360.0);
                int pure = Color.HSVToColor(new float[]{hue, 1f, 1f});
                nextColor = Ds4ColorMath.effectiveColor(pure, brightness);
                nextDelayMs = 65L;
                break;
            }
            case EFFECT_DUAL_PULSE: {
                float cycleMs = 2800f / speed;
                double phase = (elapsedMs % (long) Math.max(400f, cycleMs)) / (double) Math.max(400f, cycleMs);
                float wave = (float) (0.5 - 0.5 * Math.cos(phase * Math.PI * 2.0));
                int a = Ds4ColorMath.effectiveColor(baseColor, brightness);
                int b = Ds4ColorMath.effectiveColor(secondaryColor, brightness);
                nextColor = Ds4ColorMath.lerpColor(a, b, wave);
                nextDelayMs = 55L;
                break;
            }
            case EFFECT_STROBE: {
                long halfPeriod = (long) Math.max(110f, 420f / speed);
                boolean on = ((elapsedMs / halfPeriod) % 2L) == 0L;
                nextColor = on ? Ds4ColorMath.effectiveColor(baseColor, brightness) : Ds4ColorMath.getMinColor();
                nextDelayMs = Math.min(halfPeriod, 120L);
                break;
            }
            case EFFECT_BATTERY_SYNC: {
                int target = computeBatteryColor(elapsedMs, speed);
                nextColor = Ds4ColorMath.effectiveColor(target, brightness);
                nextDelayMs = 120L;
                break;
            }
            default: {
                nextColor = Ds4ColorMath.effectiveColor(baseColor, brightness);
                nextDelayMs = 500L;
                break;
            }
        }

        color = Ds4ColorMath.enforceMinRgb(nextColor);
        applyCurrentColorToDevice();
        publishSnapshot(activeStatusText());
        updateNotificationThrottled(activeNotificationText(), color, false);
        handler.postDelayed(effectTickRunnable, nextDelayMs);
    }

    private int computeBatteryColor(long elapsedMs, float speed) {
        if (selectedDevice == null) {
            return baseColor;
        }
        try {
            BatteryState bs = selectedDevice.getBatteryState();
            if (!bs.isPresent()) {
                return baseColor;
            }
            if (bs.getStatus() == BatteryState.STATUS_CHARGING) {
                float cycleMs = 2400f / speed;
                double phase = (elapsedMs % (long) Math.max(500f, cycleMs)) / (double) Math.max(500f, cycleMs);
                float wave = (float) (0.5 - 0.5 * Math.cos(phase * Math.PI * 2.0));
                return Ds4ColorMath.lerpColor(Color.rgb(0, 60, 90), Color.rgb(0, 230, 255), wave);
            }
            float cap = bs.getCapacity();
            if (Float.isNaN(cap)) return baseColor;
            if (cap >= 0.60f) return Color.rgb(0, 230, 118); // Vibrant Emerald
            if (cap >= 0.25f) return Color.rgb(255, 171, 0); // Warm Amber
            // Low battery gentle alert pulse
            float pulse = (float) (0.5 - 0.5 * Math.cos((elapsedMs % 1600L) / 1600.0 * Math.PI * 2.0));
            return Ds4ColorMath.lerpColor(Color.rgb(40, 2, 6), Color.rgb(255, 23, 68), pulse);
        } catch (Throwable ignored) {
            return baseColor;
        }
    }

    private void closeSessionSafely() {
        if (lightsSession != null) {
            try {
                lightsSession.close();
            } catch (Throwable ignored) {
            }
        }
        lightsSession = null;
        rgbLight = null;
        lightsManager = null;
        hasRgbLight = false;
        sessionOpen = false;
    }

    private String safeName(InputDevice device) {
        if (device == null) return "DualShock 4";
        String name = device.getName();
        if (name == null || name.isEmpty()) return "DualShock 4";
        return name;
    }

    private String activeStatusText() {
        if (selectedDevice == null) return "Waiting for controller";
        if (!hasRgbLight) return "No RGB light exposed";
        if (!sessionOpen) return "Light session failed";
        return "Active • " + effectLabel(effectMode);
    }

    private String activeNotificationText() {
        if (selectedDevice == null) return "Waiting for DualShock 4";
        String hex = Ds4ColorMath.toHex(color);
        if (!EFFECT_STATIC.equals(effectMode)) {
            return safeName(selectedDevice) + "  •  " + effectLabel(effectMode) + "  " + hex;
        }
        return "Active: " + safeName(selectedDevice) + "  " + hex;
    }

    private static String effectLabel(String mode) {
        switch (mode) {
            case EFFECT_BREATHING: return "Breathing";
            case EFFECT_RAINBOW: return "Rainbow";
            case EFFECT_DUAL_PULSE: return "Dual Pulse";
            case EFFECT_STROBE: return "Pulse Flash";
            case EFFECT_BATTERY_SYNC: return "Battery Sync";
            default: return "Static";
        }
    }

    private static String sanitizeEffect(String mode) {
        if (mode == null) return EFFECT_STATIC;
        switch (mode) {
            case EFFECT_BREATHING:
            case EFFECT_RAINBOW:
            case EFFECT_DUAL_PULSE:
            case EFFECT_STROBE:
            case EFFECT_BATTERY_SYNC:
                return mode;
            default:
                return EFFECT_STATIC;
        }
    }

    private static float clampSpeed(float speed) {
        if (Float.isNaN(speed) || Float.isInfinite(speed)) return 1.0f;
        return Math.max(0.25f, Math.min(3.0f, speed));
    }

    private void publishSnapshot(String statusMessage) {
        currentSnapshot = new ServiceSnapshot(
                running,
                selectedDevice != null,
                hasRgbLight,
                sessionOpen,
                selectedDevice != null ? safeName(selectedDevice) : "",
                statusMessage,
                color,
                effectMode
        );
        notifyStatusChanged();
    }

    private Notification buildNotification(String text, int swatchColor) {
        Intent stopIntent = new Intent(this, Ds4LightService.class).setAction(ACTION_STOP);
        PendingIntent stopPending = PendingIntent.getService(
                this, 7, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent refreshIntent = new Intent(this, Ds4LightService.class).setAction(ACTION_REFRESH);
        PendingIntent refreshPending = PendingIntent.getService(
                this, 9, refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent openIntent = new Intent(this, MainActivity.class);
        PendingIntent openPending = PendingIntent.getActivity(
                this, 8, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);

        return builder
                .setSmallIcon(R.drawable.ic_stat_ds4)
                .setContentTitle(getString(R.string.notification_title))
                .setContentText(text)
                .setColor(Ds4ColorMath.enforceMinRgb(swatchColor))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(Notification.CATEGORY_SERVICE)
                .setContentIntent(openPending)
                .addAction(new Notification.Action.Builder(null, getString(R.string.action_refresh), refreshPending).build())
                .addAction(new Notification.Action.Builder(null, getString(R.string.action_stop), stopPending).build())
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_LOW);
            channel.setDescription(getString(R.string.notification_channel_desc));
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private void updateNotificationThrottled(String text, int swatchColor, boolean force) {
        long now = SystemClock.elapsedRealtime();
        if (!force && text.equals(lastNotificationText) && (now - lastNotificationUpdateMs) < 1500L) {
            return;
        }
        if (!force && (now - lastNotificationUpdateMs) < 900L) {
            return;
        }
        lastNotificationText = text;
        lastNotificationUpdateMs = now;
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) manager.notify(NOTIFICATION_ID, buildNotification(text, swatchColor));
    }

    @Override
    public void onInputDeviceAdded(int deviceId) {
        InputDevice device = InputDevice.getDevice(deviceId);
        if (device != null && isLikelySupportedController(device)) attach(device);
    }

    @Override
    public void onInputDeviceChanged(int deviceId) {
        InputDevice device = InputDevice.getDevice(deviceId);
        if (device != null && isLikelySupportedController(device)) attach(device);
    }

    @Override
    public void onInputDeviceRemoved(int deviceId) {
        if (selectedDevice != null && selectedDevice.getId() == deviceId) {
            selectedDevice = null;
            closeSessionSafely();
            updateNotificationThrottled("Waiting for DualShock 4", color, true);
            publishSnapshot("Waiting for DualShock 4");
            handler.postDelayed(this::scanForDs4, 150);
        }
    }

    @Override
    public void onDestroy() {
        running = false;
        handler.removeCallbacksAndMessages(null);
        if (inputManager != null) inputManager.unregisterInputDeviceListener(this);
        closeSessionSafely();
        currentSnapshot = ServiceSnapshot.stopped();
        notifyStatusChanged();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

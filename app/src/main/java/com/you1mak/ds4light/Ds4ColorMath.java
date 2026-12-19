package com.you1mak.ds4light;

import android.graphics.Color;

/**
 * Single source of truth for DS4/DualSense lightbar color math.
 * Supports toggling the minimum RGB floor between (1, 1, 1) and (0, 0, 0).
 */
public final class Ds4ColorMath {
    public static final int MIN_CHANNEL = 1;
    public static final int MIN_SAFE_COLOR = Color.rgb(MIN_CHANNEL, MIN_CHANNEL, MIN_CHANNEL);
    public static final int PURE_BLACK_COLOR = Color.rgb(0, 0, 0);

    private static volatile boolean allowPureBlack = false;

    private Ds4ColorMath() {}

    public static boolean isAllowPureBlack() {
        return allowPureBlack;
    }

    public static void setAllowPureBlack(boolean allow) {
        allowPureBlack = allow;
    }

    public static int getMinColor() {
        return allowPureBlack ? PURE_BLACK_COLOR : MIN_SAFE_COLOR;
    }

    /**
     * Clamps channels to 0..255 with opaque alpha (0xFF) and applies the selected minimum floor.
     */
    public static int enforceMinRgb(int color) {
        int r = Math.max(0, Math.min(255, Color.red(color)));
        int g = Math.max(0, Math.min(255, Color.green(color)));
        int b = Math.max(0, Math.min(255, Color.blue(color)));
        if (!allowPureBlack && r == 0 && g == 0 && b == 0) {
            return MIN_SAFE_COLOR;
        }
        return Color.rgb(r, g, b);
    }

    /**
     * Computes effective lightbar color from base color and brightness (0..100).
     */
    public static int effectiveColor(int baseColor, int brightnessPercent) {
        int clamped = Math.max(0, Math.min(100, brightnessPercent));
        if (clamped == 0) {
            return getMinColor();
        }
        float scale = clamped / 100f;
        int r = Math.round(Color.red(baseColor) * scale);
        int g = Math.round(Color.green(baseColor) * scale);
        int b = Math.round(Color.blue(baseColor) * scale);
        return enforceMinRgb(Color.rgb(r, g, b));
    }

    /**
     * Smooth linear blend between two RGB colors using the selected minimum floor.
     */
    public static int lerpColor(int fromColor, int toColor, float t) {
        float f = Math.max(0f, Math.min(1f, t));
        int r = Math.round(Color.red(fromColor) + (Color.red(toColor) - Color.red(fromColor)) * f);
        int g = Math.round(Color.green(fromColor) + (Color.green(toColor) - Color.green(fromColor)) * f);
        int b = Math.round(Color.blue(fromColor) + (Color.blue(toColor) - Color.blue(fromColor)) * f);
        return enforceMinRgb(Color.rgb(r, g, b));
    }

    /**
     * Returns true if the supplied color is at the currently active minimum floor.
     */
    public static boolean isAtMinFloor(int color) {
        if (allowPureBlack) {
            return Color.red(color) == 0 && Color.green(color) == 0 && Color.blue(color) == 0;
        }
        return Color.red(color) <= 1 && Color.green(color) <= 1 && Color.blue(color) <= 1;
    }

    /**
     * Returns uppercase #RRGGBB string without alpha.
     */
    public static String toHex(int color) {
        return String.format("#%02X%02X%02X", Color.red(color), Color.green(color), Color.blue(color));
    }
}

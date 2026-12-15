package org.telegram.feather;

import android.os.Build;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.ActionBar.Theme;

/** FeatherGram: акцентные палитры поверх нативного механизма акцентов Telegram. */
public final class FeatherTheme {

    public static final int PALETTE_FEATHER_BLUE = 0;
    public static final int PALETTE_OCEAN_TEAL = 1;
    public static final int PALETTE_EMERALD = 2;
    public static final int PALETTE_CRIMSON = 3;
    public static final int PALETTE_GRAPHITE = 4;
    public static final int PALETTE_AMBER = 5;
    public static final int PALETTE_MONET = 6;

    public static final String[] PALETTE_NAMES = {
            "Feather Blue (по умолчанию)",
            "Ocean Teal",
            "Emerald",
            "Crimson",
            "Monochrome / Graphite",
            "Amber",
            "System Monet"
    };

    private static final int[] PALETTE_COLORS = {
            0xFF2F80ED,
            0xFF0FA3B1,
            0xFF1DA864,
            0xFFD6465F,
            0xFF7B8794,
            0xFFE8A33D,
            0xFF2F80ED
    };

    private static boolean applied;

    private FeatherTheme() {
    }

    public static int accentColor() {
        final int id = FeatherConfig.accentPalette();
        if (id == PALETTE_MONET && Build.VERSION.SDK_INT >= 31) {
            try {
                return ApplicationLoader.applicationContext.getColor(android.R.color.system_accent1_500);
            } catch (Throwable ignored) {
            }
        }
        if (id < 0 || id >= PALETTE_COLORS.length) {
            return PALETTE_COLORS[PALETTE_FEATHER_BLUE];
        }
        return PALETTE_COLORS[id];
    }

    public static void ensureApplied() {
        if (applied) {
            return;
        }
        applied = true;
        applyAccent();
    }

    public static void reapply() {
        applied = true;
        applyAccent();
    }

    private static void applyAccent() {
        try {
            final Theme.ThemeInfo info = Theme.getActiveTheme();
            if (info == null) {
                return;
            }
            final Theme.ThemeAccent accent = info.getAccent(true);
            if (accent == null) {
                return;
            }
            accent.accentColor = accentColor();
            accent.accentColor2 = 0;
            accent.myMessagesAccentColor = 0;
            accent.myMessagesGradientAccentColor1 = 0;
            accent.myMessagesGradientAccentColor2 = 0;
            accent.myMessagesGradientAccentColor3 = 0;
            accent.myMessagesAnimated = false;
            Theme.refreshThemeColors();
        } catch (Throwable ignored) {
        }
    }
}

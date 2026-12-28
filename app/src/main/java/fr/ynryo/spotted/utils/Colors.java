package fr.ynryo.spotted.utils;

import android.graphics.Color;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;

/**
 * Utilitaire de parsing sécurisé des couleurs.
 */
public final class Colors {
    private Colors() {
    }

    @ColorInt
    public static int parseColorOrDefault(@Nullable String colorStr, @ColorInt int fallback) {
        if (colorStr == null || colorStr.isEmpty()) return fallback;
        try {
            return Color.parseColor(colorStr);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}

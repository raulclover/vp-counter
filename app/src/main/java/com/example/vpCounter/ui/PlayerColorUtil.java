package com.example.vpCounter.ui;

import android.graphics.Color;

public class PlayerColorUtil {

    private static final int[] COLORS = {
            0xFFE53935, // red
            0xFFFB8C00, // orange
            0xFFFDD835, // yellow
            0xFF43A047, // green
            0xFF1E88E5, // blue
            0xFF3949AB, // indigo
            0xFF8E24AA, // violet
            0xFFEC407A, // pink
            0xFF000000, // black
            0xFFFFFFFF, // white
    };

    public static int getColor(int index) {
        return COLORS[Math.floorMod(index, COLORS.length)];
    }

    public static int getColor(android.content.Context context, int index) {
        return COLORS[Math.floorMod(index, COLORS.length)];
    }

    public static int paletteSize() {
        return COLORS.length;
    }

    /** Returns black or white depending on which contrasts better against the given background. */
    public static int contrastingTextColor(int bgColor) {
        double r = Color.red(bgColor) / 255.0;
        double g = Color.green(bgColor) / 255.0;
        double b = Color.blue(bgColor) / 255.0;
        double luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b;
        return luminance > 0.55 ? 0xFF1A1714 : 0xFFFFFFFF;
    }
}

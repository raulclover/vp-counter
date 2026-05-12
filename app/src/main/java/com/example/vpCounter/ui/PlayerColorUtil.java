package com.example.vpCounter.ui;

public class PlayerColorUtil {

    private static final int[] COLORS = {
            0xFF5C6BC0, // Indigo
            0xFF26A69A, // Teal
            0xFFEF5350, // Red
            0xFF66BB6A, // Green
            0xFFFF7043, // Deep Orange
            0xFFAB47BC, // Purple
            0xFF29B6F6, // Light Blue
            0xFFFFCA28, // Amber
            0xFF8D6E63, // Brown
            0xFF78909C, // Blue Grey
    };

    public static int getColor(int index) {
        return (int) COLORS[index % COLORS.length];
    }
}

package me.micahcode.basicpvp;

import java.awt.Color;

public final class Colors {
    public static final int WHITE = 0xFFFFFFFF;
    public static final int RED = 0xFFFF5555;
    public static final int SELECTED = 0xFF6BF178;

    private Colors() {
    }

    public static int solid(int rgb) {
        return 0xFF000000 | rgb;
    }

    public static int mix(int from, int to, float amount) {
        int color = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int a = from >>> shift & 0xFF;
            int b = to >>> shift & 0xFF;
            color |= Math.round(a + (b - a) * amount) << shift;
        }
        return color;
    }

    /** Goes around the color wheel, so red to green passes bright orange and yellow instead of brown. */
    public static int blend(int from, int to, float amount) {
        float[] a = Color.RGBtoHSB(from >>> 16 & 0xFF, from >>> 8 & 0xFF, from & 0xFF, null);
        float[] b = Color.RGBtoHSB(to >>> 16 & 0xFF, to >>> 8 & 0xFF, to & 0xFF, null);
        if (a[1] < 0.1f || b[1] < 0.1f) return mix(from, to, amount);
        float turn = b[0] - a[0];
        if (turn > 0.5f) turn--;
        else if (turn < -0.5f) turn++;
        return Color.HSBtoRGB(a[0] + turn * amount, a[1] + (b[1] - a[1]) * amount, a[2] + (b[2] - a[2]) * amount);
    }
}

package me.micahcode.basicpvp;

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
}

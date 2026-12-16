package com.oneuibook.state;

import android.content.Context;

/**
 * Material 3 color roles built from a tonal palette (m3.material.io/styles/color/roles).
 * The palette comes from a seed color: the wallpaper's (system accent) or one the user picks.
 * Tones are computed in CIE L*C*h, which is close enough to HCT for UI colors.
 */
final class M3 {
    private M3() {}

    static int primary, onPrimary, primaryContainer, onPrimaryContainer;
    static int secondary, secondaryContainer, onSecondaryContainer;
    static int tertiary, tertiaryContainer, onTertiaryContainer;
    static int surface, surfaceDim, surfaceBright;
    static int surfaceContainerLowest, surfaceContainerLow, surfaceContainer, surfaceContainerHigh, surfaceContainerHighest;
    static int onSurface, onSurfaceVariant, outline, outlineVariant;
    static int inverseSurface, inverseOnSurface, inversePrimary, scrim = 0xFF000000;
    static int error, onError, errorContainer;

    /** Builds every role from the seed for the current light/dark mode. */
    private static int darkSurfaceContainer;

    /** surfaceContainer of the dark scheme, for surfaces that sit on video in either theme. */
    static int darkSurfaceContainer() { return darkSurfaceContainer; }

    static void build(int seed, boolean dark) {
        double[] lch = lch(seed);
        double h = lch[2];
        double c = Math.max(36, Math.min(lch[1], 64));
        Palette p = new Palette(h, c);
        Palette s = new Palette(h, 16);
        Palette t = new Palette((h + 60) % 360, 28);
        Palette n = new Palette(h, 5);
        Palette nv = new Palette(h, 10);
        darkSurfaceContainer = n.tone(12);
        Palette e = new Palette(30, 70);
        if (!dark) {
            primary = p.tone(40); onPrimary = p.tone(100); primaryContainer = p.tone(90); onPrimaryContainer = p.tone(10);
            secondary = s.tone(40); secondaryContainer = s.tone(90); onSecondaryContainer = s.tone(10);
            tertiary = t.tone(40); tertiaryContainer = t.tone(90); onTertiaryContainer = t.tone(10);
            surface = n.tone(98); surfaceDim = n.tone(87); surfaceBright = n.tone(98);
            surfaceContainerLowest = n.tone(100); surfaceContainerLow = n.tone(96); surfaceContainer = n.tone(94);
            surfaceContainerHigh = n.tone(92); surfaceContainerHighest = n.tone(90);
            onSurface = n.tone(10); onSurfaceVariant = nv.tone(30); outline = nv.tone(50); outlineVariant = nv.tone(80);
            inverseSurface = n.tone(20); inverseOnSurface = n.tone(95); inversePrimary = p.tone(80);
            error = e.tone(40); onError = e.tone(100); errorContainer = e.tone(90);
        } else {
            primary = p.tone(80); onPrimary = p.tone(20); primaryContainer = p.tone(30); onPrimaryContainer = p.tone(90);
            secondary = s.tone(80); secondaryContainer = s.tone(30); onSecondaryContainer = s.tone(90);
            tertiary = t.tone(80); tertiaryContainer = t.tone(30); onTertiaryContainer = t.tone(90);
            surface = n.tone(6); surfaceDim = n.tone(6); surfaceBright = n.tone(24);
            surfaceContainerLowest = n.tone(4); surfaceContainerLow = n.tone(10); surfaceContainer = n.tone(12);
            surfaceContainerHigh = n.tone(17); surfaceContainerHighest = n.tone(22);
            onSurface = n.tone(90); onSurfaceVariant = nv.tone(80); outline = nv.tone(60); outlineVariant = nv.tone(30);
            inverseSurface = n.tone(90); inverseOnSurface = n.tone(20); inversePrimary = p.tone(40);
            error = e.tone(80); onError = e.tone(20); errorContainer = e.tone(30);
        }
    }

    /** The wallpaper seed: the system's accent at tone 40 (Android 12+). */
    static int systemSeed(Context c) {
        try { return c.getColor(android.R.color.system_accent1_600); } catch (Throwable t) { return 0xFF4C5BA8; }
    }

    /** Color with the same hue as {@code base} at tone {@code tone}. */
    static int tone(int base, double tone) {
        double[] l = lch(base);
        return new Palette(l[2], l[1]).tone(tone);
    }

    static final class Palette {
        final double hue, chroma;
        Palette(double hue, double chroma) { this.hue = hue; this.chroma = chroma; }

        int tone(double t) {
            if (t >= 100) return 0xFFFFFFFF;
            if (t <= 0) return 0xFF000000;
            // reduce chroma until the color is inside sRGB
            double c = chroma;
            for (int i = 0; i < 40; i++) {
                int rgb = fromLch(t, c, hue);
                if (rgb != 0) return rgb;
                c *= 0.9;
            }
            return fromLch(t, 0, hue) | 0xFF000000;
        }
    }

    // ---- CIE Lab <-> sRGB (D65) ----
    private static final double XN = 0.95047, YN = 1.0, ZN = 1.08883;

    static double[] lch(int argb) {
        double r = lin(((argb >> 16) & 255) / 255.0), g = lin(((argb >> 8) & 255) / 255.0), b = lin((argb & 255) / 255.0);
        double x = (0.4124 * r + 0.3576 * g + 0.1805 * b) / XN;
        double y = (0.2126 * r + 0.7152 * g + 0.0722 * b) / YN;
        double z = (0.0193 * r + 0.1192 * g + 0.9505 * b) / ZN;
        double fx = f(x), fy = f(y), fz = f(z);
        double L = 116 * fy - 16, A = 500 * (fx - fy), B = 200 * (fy - fz);
        double h = Math.toDegrees(Math.atan2(B, A));
        if (h < 0) h += 360;
        return new double[]{L, Math.hypot(A, B), h};
    }

    /** Returns 0 when the color is outside sRGB. */
    private static int fromLch(double L, double C, double hDeg) {
        double h = Math.toRadians(hDeg);
        double A = C * Math.cos(h), B = C * Math.sin(h);
        double fy = (L + 16) / 116, fx = fy + A / 500, fz = fy - B / 200;
        double x = XN * fi(fx), y = YN * fi(fy), z = ZN * fi(fz);
        double r = 3.2406 * x - 1.5372 * y - 0.4986 * z;
        double g = -0.9689 * x + 1.8758 * y + 0.0415 * z;
        double b = 0.0557 * x - 0.2040 * y + 1.0570 * z;
        double eps = 0.0005;
        if (r < -eps || g < -eps || b < -eps || r > 1 + eps || g > 1 + eps || b > 1 + eps) return 0;
        return 0xFF000000 | (gam(r) << 16) | (gam(g) << 8) | gam(b);
    }

    private static double f(double t) { return t > 216.0 / 24389 ? Math.cbrt(t) : (24389.0 / 27 * t + 16) / 116; }
    private static double fi(double t) { double t3 = t * t * t; return t3 > 216.0 / 24389 ? t3 : (116 * t - 16) / (24389.0 / 27); }
    private static double lin(double v) { return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4); }
    private static int gam(double v) {
        v = Math.max(0, Math.min(1, v));
        double s = v <= 0.0031308 ? v * 12.92 : 1.055 * Math.pow(v, 1 / 2.4) - 0.055;
        return (int) Math.round(s * 255);
    }
}

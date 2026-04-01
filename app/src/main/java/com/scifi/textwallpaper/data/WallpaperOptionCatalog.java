package com.scifi.textwallpaper.data;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;

import androidx.core.content.res.ResourcesCompat;

import com.scifi.textwallpaper.R;

import java.util.Arrays;

public final class WallpaperOptionCatalog {

    public static final String DEFAULT_TEXT_COLOR = "Neon Cyan";
    public static final String DEFAULT_BACKGROUND = "Midnight Grid";
    public static final String DEFAULT_ANIMATION = "Scroll";
    public static final String DEFAULT_FONT = "Orbitron";

    private static final String[] TEXT_COLORS = new String[]{
            "Neon Cyan",
            "Laser Pink",
            "Quantum Lime",
            "Plasma Orange",
            "Starlight White"
    };

    private static final String[] BACKGROUNDS = new String[]{
            "Midnight Grid",
            "Nebula Pulse",
            "Crimson Rift",
            "Emerald Core",
            "Deep Space"
    };

    private static final String[] ANIMATIONS = new String[]{
            "Scroll",
            "Blink",
            "Typing"
    };

    private static final String[] FONTS = new String[]{
            "Orbitron",
            "Share Tech Mono",
            "Audiowide"
    };

    private WallpaperOptionCatalog() {
    }

    public static String[] getTextColors() {
        return Arrays.copyOf(TEXT_COLORS, TEXT_COLORS.length);
    }

    public static String[] getBackgrounds() {
        return Arrays.copyOf(BACKGROUNDS, BACKGROUNDS.length);
    }

    public static String[] getAnimations() {
        return Arrays.copyOf(ANIMATIONS, ANIMATIONS.length);
    }

    public static String[] getFonts() {
        return Arrays.copyOf(FONTS, FONTS.length);
    }

    public static int getTextColor(String name) {
        if ("Laser Pink".equals(name)) {
            return Color.parseColor("#FF4DD8");
        }
        if ("Quantum Lime".equals(name)) {
            return Color.parseColor("#57FF7A");
        }
        if ("Plasma Orange".equals(name)) {
            return Color.parseColor("#FF9A3D");
        }
        if ("Starlight White".equals(name)) {
            return Color.parseColor("#EFFFFF");
        }
        return Color.parseColor("#16E0FF");
    }

    public static GradientSpec getGradient(String name) {
        if ("Nebula Pulse".equals(name)) {
            return new GradientSpec(
                    Color.parseColor("#130A25"),
                    Color.parseColor("#0C3E66"),
                    Color.parseColor("#A04DFF")
            );
        }
        if ("Crimson Rift".equals(name)) {
            return new GradientSpec(
                    Color.parseColor("#1B0710"),
                    Color.parseColor("#521A2F"),
                    Color.parseColor("#FF5C8A")
            );
        }
        if ("Emerald Core".equals(name)) {
            return new GradientSpec(
                    Color.parseColor("#061B18"),
                    Color.parseColor("#103B32"),
                    Color.parseColor("#5DFFD2")
            );
        }
        if ("Deep Space".equals(name)) {
            return new GradientSpec(
                    Color.parseColor("#01030A"),
                    Color.parseColor("#09182F"),
                    Color.parseColor("#91C8FF")
            );
        }
        return new GradientSpec(
                Color.parseColor("#040913"),
                Color.parseColor("#0E2742"),
                Color.parseColor("#16E0FF")
        );
    }

    public static Typeface getTypeface(Context context, String fontName) {
        int fontRes = R.font.orbitron;
        Typeface fallback = Typeface.SANS_SERIF;
        if ("Share Tech Mono".equals(fontName)) {
            fontRes = R.font.sharetechmono;
            fallback = Typeface.MONOSPACE;
        } else if ("Audiowide".equals(fontName)) {
            fontRes = R.font.audiowide;
        }

        Typeface typeface = ResourcesCompat.getFont(context, fontRes);
        return typeface != null ? typeface : fallback;
    }

    public static final class GradientSpec {
        public final int startColor;
        public final int endColor;
        public final int accentColor;

        public GradientSpec(int startColor, int endColor, int accentColor) {
            this.startColor = startColor;
            this.endColor = endColor;
            this.accentColor = accentColor;
        }
    }
}


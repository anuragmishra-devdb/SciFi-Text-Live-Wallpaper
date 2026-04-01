package com.scifi.textwallpaper.util;

import com.scifi.textwallpaper.data.WallpaperConfig;
import com.scifi.textwallpaper.data.WallpaperOptionCatalog;

import java.util.Random;

public final class SciFiTextGenerator {

    private static final String[] PREFIXES = new String[]{
            "GALACTIC",
            "ORBITAL",
            "NEURAL",
            "PHANTOM",
            "QUANTUM",
            "CYBER",
            "VECTOR",
            "SOLAR"
    };

    private static final String[] NOUNS = new String[]{
            "BEACON",
            "PROTOCOL",
            "CHANNEL",
            "VORTEX",
            "GRID",
            "FLEET",
            "RELAY",
            "SIGNAL"
    };

    private static final String[] STATUSES = new String[]{
            "ONLINE",
            "READY",
            "LOCKED",
            "SYNCED",
            "ENGAGED",
            "TRANSMITTING"
    };

    private SciFiTextGenerator() {
    }

    public static WallpaperConfig randomize(WallpaperConfig baseConfig, Random random) {
        WallpaperConfig config = baseConfig == null ? new WallpaperConfig() : baseConfig.copy();
        config.setText(nextSignal(random));
        config.setTextColorName(randomItem(WallpaperOptionCatalog.getTextColors(), random));
        config.setBackgroundName(randomItem(WallpaperOptionCatalog.getBackgrounds(), random));
        config.setAnimationName(randomItem(WallpaperOptionCatalog.getAnimations(), random));
        config.setFontName(randomItem(WallpaperOptionCatalog.getFonts(), random));
        config.setMatrixRainEnabled(random.nextBoolean() || config.isMatrixRainEnabled());
        config.setParticlesEnabled(random.nextBoolean() || config.isParticlesEnabled());
        return config;
    }

    public static String nextSignal(Random random) {
        return randomItem(PREFIXES, random)
                + " "
                + randomItem(NOUNS, random)
                + " "
                + randomItem(STATUSES, random);
    }

    private static String randomItem(String[] values, Random random) {
        return values[random.nextInt(values.length)];
    }
}

package com.scifi.textwallpaper.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.scifi.textwallpaper.data.WallpaperConfig;

public final class WallpaperPreferences {

    private static final String PREFS_NAME = "scifi_wallpaper_prefs";
    private static final String KEY_TEXT = "text";
    private static final String KEY_TEXT_COLOR = "text_color";
    private static final String KEY_BACKGROUND = "background";
    private static final String KEY_ANIMATION = "animation";
    private static final String KEY_FONT = "font";
    private static final String KEY_MATRIX = "matrix";
    private static final String KEY_PARTICLES = "particles";
    private static final String KEY_PRESETS = "presets";

    private WallpaperPreferences() {
    }

    public static SharedPreferences getPreferences(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void save(Context context, WallpaperConfig config) {
        getPreferences(context)
                .edit()
                .putString(KEY_TEXT, config.getText())
                .putString(KEY_TEXT_COLOR, config.getTextColorName())
                .putString(KEY_BACKGROUND, config.getBackgroundName())
                .putString(KEY_ANIMATION, config.getAnimationName())
                .putString(KEY_FONT, config.getFontName())
                .putBoolean(KEY_MATRIX, config.isMatrixRainEnabled())
                .putBoolean(KEY_PARTICLES, config.isParticlesEnabled())
                .apply();
    }

    public static WallpaperConfig load(Context context) {
        SharedPreferences preferences = getPreferences(context);
        WallpaperConfig config = new WallpaperConfig();
        config.setText(preferences.getString(KEY_TEXT, config.getText()));
        config.setTextColorName(preferences.getString(KEY_TEXT_COLOR, config.getTextColorName()));
        config.setBackgroundName(preferences.getString(KEY_BACKGROUND, config.getBackgroundName()));
        config.setAnimationName(preferences.getString(KEY_ANIMATION, config.getAnimationName()));
        config.setFontName(preferences.getString(KEY_FONT, config.getFontName()));
        config.setMatrixRainEnabled(preferences.getBoolean(KEY_MATRIX, true));
        config.setParticlesEnabled(preferences.getBoolean(KEY_PARTICLES, true));
        return config;
    }

    public static String getPresetsJson(Context context) {
        return getPreferences(context).getString(KEY_PRESETS, "[]");
    }

    public static void savePresetsJson(Context context, String json) {
        getPreferences(context).edit().putString(KEY_PRESETS, json).apply();
    }
}


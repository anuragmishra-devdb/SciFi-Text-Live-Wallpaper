package com.scifi.textwallpaper.data;

import org.json.JSONException;
import org.json.JSONObject;

public class WallpaperConfig {

    private String text;
    private String textColorName;
    private String backgroundName;
    private String animationName;
    private String fontName;
    private boolean matrixRainEnabled;
    private boolean particlesEnabled;

    public WallpaperConfig() {
        this(
                "SYSTEM READY",
                WallpaperOptionCatalog.DEFAULT_TEXT_COLOR,
                WallpaperOptionCatalog.DEFAULT_BACKGROUND,
                WallpaperOptionCatalog.DEFAULT_ANIMATION,
                WallpaperOptionCatalog.DEFAULT_FONT,
                true,
                true
        );
    }

    public WallpaperConfig(
            String text,
            String textColorName,
            String backgroundName,
            String animationName,
            String fontName,
            boolean matrixRainEnabled,
            boolean particlesEnabled
    ) {
        setText(text);
        setTextColorName(textColorName);
        setBackgroundName(backgroundName);
        setAnimationName(animationName);
        setFontName(fontName);
        this.matrixRainEnabled = matrixRainEnabled;
        this.particlesEnabled = particlesEnabled;
    }

    public WallpaperConfig copy() {
        return new WallpaperConfig(
                text,
                textColorName,
                backgroundName,
                animationName,
                fontName,
                matrixRainEnabled,
                particlesEnabled
        );
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        String sanitized = text == null ? "" : text.replace('\n', ' ').trim();
        this.text = sanitized.isEmpty() ? "SYSTEM READY" : sanitized;
    }

    public String getTextColorName() {
        return textColorName;
    }

    public void setTextColorName(String textColorName) {
        this.textColorName = sanitizeChoice(textColorName, WallpaperOptionCatalog.DEFAULT_TEXT_COLOR);
    }

    public String getBackgroundName() {
        return backgroundName;
    }

    public void setBackgroundName(String backgroundName) {
        this.backgroundName = sanitizeChoice(backgroundName, WallpaperOptionCatalog.DEFAULT_BACKGROUND);
    }

    public String getAnimationName() {
        return animationName;
    }

    public void setAnimationName(String animationName) {
        this.animationName = sanitizeChoice(animationName, WallpaperOptionCatalog.DEFAULT_ANIMATION);
    }

    public String getFontName() {
        return fontName;
    }

    public void setFontName(String fontName) {
        this.fontName = sanitizeChoice(fontName, WallpaperOptionCatalog.DEFAULT_FONT);
    }

    public boolean isMatrixRainEnabled() {
        return matrixRainEnabled;
    }

    public void setMatrixRainEnabled(boolean matrixRainEnabled) {
        this.matrixRainEnabled = matrixRainEnabled;
    }

    public boolean isParticlesEnabled() {
        return particlesEnabled;
    }

    public void setParticlesEnabled(boolean particlesEnabled) {
        this.particlesEnabled = particlesEnabled;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("text", text);
        jsonObject.put("textColorName", textColorName);
        jsonObject.put("backgroundName", backgroundName);
        jsonObject.put("animationName", animationName);
        jsonObject.put("fontName", fontName);
        jsonObject.put("matrixRainEnabled", matrixRainEnabled);
        jsonObject.put("particlesEnabled", particlesEnabled);
        return jsonObject;
    }

    public static WallpaperConfig fromJson(JSONObject jsonObject) {
        WallpaperConfig config = new WallpaperConfig();
        if (jsonObject == null) {
            return config;
        }

        config.setText(jsonObject.optString("text", "SYSTEM READY"));
        config.setTextColorName(jsonObject.optString("textColorName", WallpaperOptionCatalog.DEFAULT_TEXT_COLOR));
        config.setBackgroundName(jsonObject.optString("backgroundName", WallpaperOptionCatalog.DEFAULT_BACKGROUND));
        config.setAnimationName(jsonObject.optString("animationName", WallpaperOptionCatalog.DEFAULT_ANIMATION));
        config.setFontName(jsonObject.optString("fontName", WallpaperOptionCatalog.DEFAULT_FONT));
        config.setMatrixRainEnabled(jsonObject.optBoolean("matrixRainEnabled", true));
        config.setParticlesEnabled(jsonObject.optBoolean("particlesEnabled", true));
        return config;
    }

    private String sanitizeChoice(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }
}


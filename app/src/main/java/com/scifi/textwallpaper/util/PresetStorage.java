package com.scifi.textwallpaper.util;

import android.content.Context;

import com.scifi.textwallpaper.data.WallpaperConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class PresetStorage {

    private static final int MAX_PRESETS = 8;

    private PresetStorage() {
    }

    public static String savePreset(Context context, WallpaperConfig config) {
        List<Preset> existing = loadPresets(context);
        String presetName = buildPresetName(config.getText());
        List<Preset> updated = new ArrayList<>();
        updated.add(new Preset(presetName, config.copy()));

        for (Preset preset : existing) {
            if (updated.size() >= MAX_PRESETS) {
                break;
            }
            updated.add(preset);
        }

        persist(context, updated);
        return presetName;
    }

    public static List<Preset> loadPresets(Context context) {
        List<Preset> presets = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(WallpaperPreferences.getPresetsJson(context));
            for (int index = 0; index < array.length(); index++) {
                JSONObject item = array.optJSONObject(index);
                if (item == null) {
                    continue;
                }
                String name = item.optString("name", "");
                JSONObject configJson = item.optJSONObject("config");
                if (name.isEmpty() || configJson == null) {
                    continue;
                }
                presets.add(new Preset(name, WallpaperConfig.fromJson(configJson)));
            }
        } catch (JSONException ignored) {
            // Corrupt preset data falls back to an empty list.
        }
        return presets;
    }

    public static WallpaperConfig findPreset(Context context, String presetName) {
        for (Preset preset : loadPresets(context)) {
            if (preset.getName().equals(presetName)) {
                return preset.getConfig().copy();
            }
        }
        return null;
    }

    private static void persist(Context context, List<Preset> presets) {
        JSONArray array = new JSONArray();
        for (Preset preset : presets) {
            try {
                JSONObject item = new JSONObject();
                item.put("name", preset.getName());
                item.put("config", preset.getConfig().toJson());
                array.put(item);
            } catch (JSONException ignored) {
                // Ignore malformed entries and preserve the rest.
            }
        }
        WallpaperPreferences.savePresetsJson(context, array.toString());
    }

    private static String buildPresetName(String text) {
        String compactText = text.trim().replaceAll("\\s+", " ");
        if (compactText.length() > 16) {
            compactText = compactText.substring(0, 16).trim() + "...";
        }
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        return compactText + " //" + time;
    }

    public static final class Preset {
        private final String name;
        private final WallpaperConfig config;

        public Preset(String name, WallpaperConfig config) {
            this.name = name;
            this.config = config;
        }

        public String getName() {
            return name;
        }

        public WallpaperConfig getConfig() {
            return config;
        }
    }
}


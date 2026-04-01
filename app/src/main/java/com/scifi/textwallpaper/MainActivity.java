package com.scifi.textwallpaper;

import android.app.WallpaperManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.scifi.textwallpaper.data.WallpaperConfig;
import com.scifi.textwallpaper.data.WallpaperOptionCatalog;
import com.scifi.textwallpaper.databinding.ActivityMainBinding;
import com.scifi.textwallpaper.util.PresetStorage;
import com.scifi.textwallpaper.util.SciFiTextGenerator;
import com.scifi.textwallpaper.util.WallpaperPreferences;
import com.scifi.textwallpaper.wallpaper.SciFiWallpaperService;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private final Random random = new Random();
    private boolean suppressUiEvents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        // The editor screen mirrors the persisted wallpaper state so changes can update live immediately.
        configureDropdownMenus();
        configureUiListeners();
        refreshPresets();
        populateUi(WallpaperPreferences.load(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        WallpaperConfig config = WallpaperPreferences.load(this);
        populateUi(config);
        binding.previewView.setConfig(config);
    }

    private void configureDropdownMenus() {
        binding.textColorDropdown.setSimpleItems(WallpaperOptionCatalog.getTextColors());
        binding.backgroundDropdown.setSimpleItems(WallpaperOptionCatalog.getBackgrounds());
        binding.animationDropdown.setSimpleItems(WallpaperOptionCatalog.getAnimations());
        binding.fontDropdown.setSimpleItems(WallpaperOptionCatalog.getFonts());
        binding.presetDropdown.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<String>()));
    }

    private void configureUiListeners() {
        binding.inputEditText.addTextChangedListener(simpleTextWatcher());

        AdapterView.OnItemClickListener liveSyncSelectionListener = new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, android.view.View view, int position, long id) {
                syncPreviewAndPreferences();
            }
        };

        binding.textColorDropdown.setOnItemClickListener(liveSyncSelectionListener);
        binding.backgroundDropdown.setOnItemClickListener(liveSyncSelectionListener);
        binding.animationDropdown.setOnItemClickListener(liveSyncSelectionListener);
        binding.fontDropdown.setOnItemClickListener(liveSyncSelectionListener);

        binding.matrixSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> syncPreviewAndPreferences());
        binding.particlesSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> syncPreviewAndPreferences());

        binding.presetDropdown.setOnItemClickListener((parent, view, position, id) -> {
            if (suppressUiEvents) {
                return;
            }
            Object selected = parent.getItemAtPosition(position);
            if (selected == null) {
                return;
            }
            WallpaperConfig presetConfig = PresetStorage.findPreset(this, selected.toString());
            if (presetConfig != null) {
                populateUi(presetConfig);
                applyConfig(presetConfig, true);
                showMessage("Preset loaded into the live preview.");
            }
        });

        binding.previewButton.setOnClickListener(view -> {
            applyConfig(readUiConfig(), true);
            showMessage("Preview synced with the live wallpaper engine.");
        });

        binding.randomButton.setOnClickListener(view -> {
            WallpaperConfig randomized = SciFiTextGenerator.randomize(readUiConfig(), random);
            populateUi(randomized);
            applyConfig(randomized, true);
            showMessage("Random sci-fi signal generated.");
        });

        binding.savePresetButton.setOnClickListener(view -> {
            WallpaperConfig currentConfig = readUiConfig();
            applyConfig(currentConfig, true);
            String presetName = PresetStorage.savePreset(this, currentConfig);
            refreshPresets();
            binding.presetDropdown.setText(presetName, false);
            showMessage("Preset saved for quick reuse.");
        });

        binding.setWallpaperButton.setOnClickListener(view -> {
            applyConfig(readUiConfig(), true);
            launchWallpaperPicker();
        });
    }

    private void populateUi(@NonNull WallpaperConfig config) {
        suppressUiEvents = true;
        binding.inputEditText.setText(config.getText());
        binding.textColorDropdown.setText(config.getTextColorName(), false);
        binding.backgroundDropdown.setText(config.getBackgroundName(), false);
        binding.animationDropdown.setText(config.getAnimationName(), false);
        binding.fontDropdown.setText(config.getFontName(), false);
        binding.matrixSwitch.setChecked(config.isMatrixRainEnabled());
        binding.particlesSwitch.setChecked(config.isParticlesEnabled());
        suppressUiEvents = false;
        binding.previewView.setConfig(config);
    }

    private WallpaperConfig readUiConfig() {
        WallpaperConfig config = new WallpaperConfig();
        Editable editable = binding.inputEditText.getText();
        config.setText(editable == null ? "" : editable.toString());
        config.setTextColorName(binding.textColorDropdown.getText().toString());
        config.setBackgroundName(binding.backgroundDropdown.getText().toString());
        config.setAnimationName(binding.animationDropdown.getText().toString());
        config.setFontName(binding.fontDropdown.getText().toString());
        config.setMatrixRainEnabled(binding.matrixSwitch.isChecked());
        config.setParticlesEnabled(binding.particlesSwitch.isChecked());
        return config;
    }

    private void syncPreviewAndPreferences() {
        if (suppressUiEvents) {
            return;
        }
        applyConfig(readUiConfig(), true);
    }

    private void applyConfig(@NonNull WallpaperConfig config, boolean savePreferences) {
        binding.previewView.setConfig(config);
        if (savePreferences) {
            // The wallpaper service listens to the same shared preferences for real-time updates.
            WallpaperPreferences.save(this, config);
        }
    }

    private void refreshPresets() {
        List<String> names = new ArrayList<>();
        for (PresetStorage.Preset preset : PresetStorage.loadPresets(this)) {
            names.add(preset.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names);
        binding.presetDropdown.setAdapter(adapter);
    }

    private void launchWallpaperPicker() {
        // Android routes live wallpaper placement, including home/lock options when supported, through the system UI.
        Intent changeIntent = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
        changeIntent.putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                new ComponentName(this, SciFiWallpaperService.class)
        );

        try {
            startActivity(changeIntent);
        } catch (ActivityNotFoundException exception) {
            try {
                startActivity(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER));
            } catch (ActivityNotFoundException ignored) {
                showMessage("Live wallpaper picker is not available on this device.");
            }
        }
    }

    private TextWatcher simpleTextWatcher() {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No-op.
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // No-op.
            }

            @Override
            public void afterTextChanged(Editable s) {
                syncPreviewAndPreferences();
            }
        };
    }

    private void showMessage(@NonNull String message) {
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
    }
}

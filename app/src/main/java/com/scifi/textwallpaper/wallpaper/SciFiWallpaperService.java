package com.scifi.textwallpaper.wallpaper;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

import com.scifi.textwallpaper.data.WallpaperConfig;
import com.scifi.textwallpaper.render.SciFiTextRenderer;
import com.scifi.textwallpaper.util.WallpaperPreferences;

public class SciFiWallpaperService extends WallpaperService {

    @Override
    public Engine onCreateEngine() {
        return new SciFiEngine();
    }

    private final class SciFiEngine extends Engine implements SharedPreferences.OnSharedPreferenceChangeListener {

        private static final long FRAME_DELAY_MS = 33L;

        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Runnable drawRunnable = new Runnable() {
            @Override
            public void run() {
                drawFrame();
            }
        };

        private final BroadcastReceiver screenReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent == null || intent.getAction() == null) {
                    return;
                }

                if (Intent.ACTION_SCREEN_ON.equals(intent.getAction())) {
                    screenInteractive = true;
                    drawFrame();
                } else if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) {
                    screenInteractive = false;
                    handler.removeCallbacks(drawRunnable);
                }
            }
        };

        private final SciFiTextRenderer renderer = new SciFiTextRenderer(SciFiWallpaperService.this);
        private boolean visible;
        private boolean destroyed;
        private boolean screenInteractive = true;
        private WallpaperConfig config = new WallpaperConfig();
        private SharedPreferences preferences;

        @Override
        public void onCreate(SurfaceHolder surfaceHolder) {
            super.onCreate(surfaceHolder);
            // The engine renders from persisted settings so it stays in sync with the editor activity.
            preferences = WallpaperPreferences.getPreferences(SciFiWallpaperService.this);
            preferences.registerOnSharedPreferenceChangeListener(this);
            config = WallpaperPreferences.load(SciFiWallpaperService.this);

            PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
            screenInteractive = powerManager == null || powerManager.isInteractive();
            registerScreenReceiver();
        }

        @Override
        public void onDestroy() {
            destroyed = true;
            handler.removeCallbacks(drawRunnable);
            if (preferences != null) {
                preferences.unregisterOnSharedPreferenceChangeListener(this);
            }
            try {
                unregisterReceiver(screenReceiver);
            } catch (IllegalArgumentException ignored) {
                // Receiver was already released.
            }
            super.onDestroy();
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            this.visible = visible;
            if (visible) {
                drawFrame();
            } else {
                handler.removeCallbacks(drawRunnable);
            }
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            renderer.setSurfaceSize(width, height);
            drawFrame();
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false;
            handler.removeCallbacks(drawRunnable);
            super.onSurfaceDestroyed(holder);
        }

        @Override
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
            config = WallpaperPreferences.load(SciFiWallpaperService.this);
            drawFrame();
        }

        private void drawFrame() {
            handler.removeCallbacks(drawRunnable);
            if (destroyed || !visible || !screenInteractive) {
                return;
            }

            SurfaceHolder holder = getSurfaceHolder();
            if (holder == null || holder.getSurface() == null || !holder.getSurface().isValid()) {
                scheduleNextFrame();
                return;
            }

            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas != null) {
                    // Canvas rendering keeps the wallpaper lightweight and battery friendly.
                    renderer.render(canvas, config, SystemClock.uptimeMillis(), false);
                }
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas);
                }
            }
            scheduleNextFrame();
        }

        private void scheduleNextFrame() {
            if (!destroyed && visible && screenInteractive) {
                handler.postDelayed(drawRunnable, FRAME_DELAY_MS);
            }
        }

        private void registerScreenReceiver() {
            IntentFilter filter = new IntentFilter();
            filter.addAction(Intent.ACTION_SCREEN_OFF);
            filter.addAction(Intent.ACTION_SCREEN_ON);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(screenReceiver, filter);
            }
        }
    }
}

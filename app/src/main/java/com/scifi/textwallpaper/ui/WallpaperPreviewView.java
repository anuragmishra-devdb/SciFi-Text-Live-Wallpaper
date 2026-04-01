package com.scifi.textwallpaper.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.scifi.textwallpaper.data.WallpaperConfig;
import com.scifi.textwallpaper.render.SciFiTextRenderer;

public class WallpaperPreviewView extends View {

    private static final long FRAME_DELAY_MS = 33L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable frameTicker = new Runnable() {
        @Override
        public void run() {
            if (running && isShown()) {
                invalidate();
                handler.postDelayed(this, FRAME_DELAY_MS);
            }
        }
    };

    private final SciFiTextRenderer renderer;
    private WallpaperConfig config = new WallpaperConfig();
    private boolean running;

    public WallpaperPreviewView(Context context) {
        this(context, null);
    }

    public WallpaperPreviewView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public WallpaperPreviewView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        renderer = new SciFiTextRenderer(context);
    }

    public void setConfig(@NonNull WallpaperConfig config) {
        this.config = config.copy();
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startTicker();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopTicker();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onVisibilityChanged(@NonNull View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (visibility == VISIBLE) {
            startTicker();
        } else {
            stopTicker();
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        renderer.setSurfaceSize(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // The preview intentionally uses the exact wallpaper renderer for a true-to-wallpaper result.
        renderer.render(canvas, config, SystemClock.uptimeMillis(), true);
    }

    private void startTicker() {
        if (running) {
            return;
        }
        running = true;
        handler.post(frameTicker);
    }

    private void stopTicker() {
        running = false;
        handler.removeCallbacks(frameTicker);
    }
}

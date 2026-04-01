package com.scifi.textwallpaper.render;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.text.TextPaint;

import com.scifi.textwallpaper.data.WallpaperConfig;
import com.scifi.textwallpaper.data.WallpaperOptionCatalog;

import java.util.Random;

public class SciFiTextRenderer {

    private static final char[] MATRIX_CHARS = "01ABCDEFGHIJKLMNOPQRSTUVWXYZ<>[]{}#%+-".toCharArray();
    private static final float MATRIX_STEP = 34f;

    private final Random random = new Random();
    private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint matrixPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint scanlinePaint = new Paint();
    private final Paint cursorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint glowPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint ghostPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);

    private int width;
    private int height;
    private Particle[] particles = new Particle[0];
    private MatrixColumn[] matrixColumns = new MatrixColumn[0];
    private long lastFrameTimeMs;
    private String cachedBackgroundName = "";
    private LinearGradient cachedGradient;

    private final Typeface orbitron;
    private final Typeface shareTechMono;
    private final Typeface audiowide;

    public SciFiTextRenderer(Context context) {
        orbitron = WallpaperOptionCatalog.getTypeface(context, "Orbitron");
        shareTechMono = WallpaperOptionCatalog.getTypeface(context, "Share Tech Mono");
        audiowide = WallpaperOptionCatalog.getTypeface(context, "Audiowide");

        backgroundPaint.setStyle(Paint.Style.FILL);

        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(1f);

        particlePaint.setStyle(Paint.Style.FILL);

        matrixPaint.setTextSize(24f);
        matrixPaint.setFakeBoldText(true);

        scanlinePaint.setStyle(Paint.Style.FILL);
        scanlinePaint.setColor(Color.argb(28, 240, 255, 255));

        cursorPaint.setStyle(Paint.Style.FILL);

        glowPaint.setSubpixelText(true);
        ghostPaint.setSubpixelText(true);
        textPaint.setSubpixelText(true);
        textPaint.setFakeBoldText(true);
    }

    public void setSurfaceSize(int width, int height) {
        if (this.width == width && this.height == height) {
            return;
        }
        this.width = width;
        this.height = height;
        cachedGradient = null;
        initializeScene();
    }

    public void render(Canvas canvas, WallpaperConfig config, long frameTimeMs, boolean previewMode) {
        if (canvas == null || config == null) {
            return;
        }

        if (width != canvas.getWidth() || height != canvas.getHeight()) {
            setSurfaceSize(canvas.getWidth(), canvas.getHeight());
        }

        float deltaSeconds = computeDeltaSeconds(frameTimeMs);
        updateScene(deltaSeconds);

        drawBackground(canvas, config, frameTimeMs);
        if (config.isParticlesEnabled()) {
            drawParticles(canvas, config);
        }
        if (config.isMatrixRainEnabled()) {
            drawMatrix(canvas, config);
        }
        // The same sci-fi text pass is reused by both the activity preview and the wallpaper engine.
        drawSignalText(canvas, config, frameTimeMs, previewMode);
        drawScanlines(canvas, frameTimeMs);
    }

    private float computeDeltaSeconds(long frameTimeMs) {
        if (frameTimeMs <= 0L) {
            frameTimeMs = SystemClock.uptimeMillis();
        }
        float deltaSeconds = lastFrameTimeMs == 0L ? 0.016f : (frameTimeMs - lastFrameTimeMs) / 1000f;
        lastFrameTimeMs = frameTimeMs;
        return Math.max(0.0f, Math.min(deltaSeconds, 0.05f));
    }

    private void initializeScene() {
        if (width <= 0 || height <= 0) {
            return;
        }

        int particleCount = Math.max(18, (width * height) / 46000);
        particles = new Particle[particleCount];
        for (int index = 0; index < particleCount; index++) {
            particles[index] = new Particle(
                    random.nextFloat() * width,
                    random.nextFloat() * height,
                    1.2f + random.nextFloat() * 3.2f,
                    8f + random.nextFloat() * 24f,
                    -6f + random.nextFloat() * 12f
            );
        }

        int columnCount = Math.max(10, width / 52);
        matrixColumns = new MatrixColumn[columnCount];
        for (int index = 0; index < columnCount; index++) {
            float spacing = (float) width / columnCount;
            matrixColumns[index] = new MatrixColumn(
                    (index * spacing) + random.nextFloat() * spacing,
                    -random.nextFloat() * height,
                    80f + random.nextFloat() * 170f,
                    6 + random.nextInt(6)
            );
        }
    }

    private void updateScene(float deltaSeconds) {
        if (deltaSeconds <= 0f) {
            return;
        }

        for (Particle particle : particles) {
            particle.x += particle.drift * deltaSeconds;
            particle.y += particle.speed * deltaSeconds;
            if (particle.y > height + particle.radius) {
                particle.y = -particle.radius;
                particle.x = random.nextFloat() * width;
            }
            if (particle.x < -particle.radius) {
                particle.x = width + particle.radius;
            } else if (particle.x > width + particle.radius) {
                particle.x = -particle.radius;
            }
        }

        for (MatrixColumn column : matrixColumns) {
            column.y += column.speed * deltaSeconds;
            float resetThreshold = height + (column.trailLength * MATRIX_STEP);
            if (column.y > resetThreshold) {
                column.y = -random.nextFloat() * height;
                column.speed = 80f + random.nextFloat() * 170f;
                column.trailLength = 6 + random.nextInt(6);
            }
        }
    }

    private void drawBackground(Canvas canvas, WallpaperConfig config, long frameTimeMs) {
        WallpaperOptionCatalog.GradientSpec gradientSpec = WallpaperOptionCatalog.getGradient(config.getBackgroundName());
        if (cachedGradient == null || !config.getBackgroundName().equals(cachedBackgroundName)) {
            cachedBackgroundName = config.getBackgroundName();
            cachedGradient = new LinearGradient(
                    0f,
                    0f,
                    width,
                    height,
                    gradientSpec.startColor,
                    gradientSpec.endColor,
                    Shader.TileMode.CLAMP
            );
        }

        backgroundPaint.setShader(cachedGradient);
        canvas.drawRect(0f, 0f, width, height, backgroundPaint);

        // Slow-moving grid lines help sell the holographic console look without heavy GPU work.
        float sweep = (frameTimeMs % 9000L) / 9000f;
        gridPaint.setColor(withAlpha(gradientSpec.accentColor, 46));
        for (int x = -80; x < width + 80; x += 52) {
            float shiftedX = x + (sweep * 24f);
            canvas.drawLine(shiftedX, 0f, shiftedX, height, gridPaint);
        }
        for (int y = -80; y < height + 80; y += 52) {
            float shiftedY = y + (sweep * 16f);
            canvas.drawLine(0f, shiftedY, width, shiftedY, gridPaint);
        }
    }

    private void drawParticles(Canvas canvas, WallpaperConfig config) {
        int color = withAlpha(WallpaperOptionCatalog.getTextColor(config.getTextColorName()), 120);
        particlePaint.setColor(color);
        for (Particle particle : particles) {
            canvas.drawCircle(particle.x, particle.y, particle.radius, particlePaint);
        }
    }

    private void drawMatrix(Canvas canvas, WallpaperConfig config) {
        int baseColor = mixColors(Color.parseColor("#49FF8C"), WallpaperOptionCatalog.getTextColor(config.getTextColorName()), 0.30f);
        matrixPaint.setColor(baseColor);
        matrixPaint.setTypeface(shareTechMono);

        // Each column reuses the same character pool so the background stays animated without per-frame allocations.
        for (MatrixColumn column : matrixColumns) {
            for (int step = 0; step < column.trailLength; step++) {
                float charY = column.y - (step * MATRIX_STEP);
                if (charY < -MATRIX_STEP || charY > height + MATRIX_STEP) {
                    continue;
                }
                int alpha = Math.max(18, 170 - (step * 22));
                matrixPaint.setAlpha(alpha);
                int charIndex = random.nextInt(MATRIX_CHARS.length);
                canvas.drawText(MATRIX_CHARS, charIndex, 1, column.x, charY, matrixPaint);
            }
        }
    }

    private void drawSignalText(Canvas canvas, WallpaperConfig config, long frameTimeMs, boolean previewMode) {
        String message = config.getText();
        int textColor = WallpaperOptionCatalog.getTextColor(config.getTextColorName());
        float baseSize = resolveTextSize(message.length(), previewMode);
        Typeface typeface = resolveTypeface(config.getFontName());
        float letterSpacing = resolveLetterSpacing(config.getFontName());

        prepareTextPaint(glowPaint, typeface, baseSize, letterSpacing);
        prepareTextPaint(ghostPaint, typeface, baseSize, letterSpacing);
        prepareTextPaint(textPaint, typeface, baseSize, letterSpacing);

        float flicker = 0.86f + (0.14f * (float) Math.sin(frameTimeMs * 0.024f));
        int alpha = Math.max(70, Math.min(255, (int) (255f * flicker)));

        glowPaint.setColor(withAlpha(textColor, alpha / 3));
        glowPaint.setShadowLayer(baseSize * 0.28f, 0f, 0f, withAlpha(textColor, 235));

        ghostPaint.setColor(withAlpha(Color.WHITE, alpha / 4));
        ghostPaint.setShadowLayer(0f, 0f, 0f, Color.TRANSPARENT);

        textPaint.setColor(withAlpha(textColor, alpha));
        textPaint.setShadowLayer(baseSize * 0.12f, 0f, 0f, withAlpha(textColor, alpha));

        String animationName = config.getAnimationName();
        if ("Blink".equals(animationName)) {
            drawBlinkingText(canvas, message, frameTimeMs, baseSize);
            return;
        }
        if ("Typing".equals(animationName)) {
            drawTypingText(canvas, message, frameTimeMs, baseSize);
            return;
        }
        drawScrollingText(canvas, message, frameTimeMs);
    }

    private void drawScrollingText(Canvas canvas, String message, long frameTimeMs) {
        float textWidth = textPaint.measureText(message);
        float speed = width > 0 ? Math.max(60f, width * 0.12f) : 90f;
        float x = width - ((frameTimeMs / 1000f) * speed % (textWidth + width + 80f));
        float y = height * 0.58f;
        drawNeonText(canvas, message, 0, message.length(), x, y);
    }

    private void drawBlinkingText(Canvas canvas, String message, long frameTimeMs, float baseSize) {
        boolean dimmed = ((frameTimeMs / 380L) % 2L) == 1L;
        int blinkAlpha = dimmed ? 68 : 255;
        textPaint.setColor(withAlpha(textPaint.getColor(), blinkAlpha));
        glowPaint.setColor(withAlpha(glowPaint.getColor(), Math.max(28, blinkAlpha / 3)));
        ghostPaint.setColor(withAlpha(ghostPaint.getColor(), Math.max(16, blinkAlpha / 5)));

        float textWidth = textPaint.measureText(message);
        float x = (width - textWidth) * 0.5f;
        float y = (height * 0.55f) + (baseSize * 0.2f);
        drawNeonText(canvas, message, 0, message.length(), x, y);
    }

    private void drawTypingText(Canvas canvas, String message, long frameTimeMs, float baseSize) {
        int totalCharacters = message.length();
        int revealWindow = totalCharacters + 6;
        int visibleCount = (int) ((frameTimeMs / 110L) % Math.max(1, revealWindow));
        visibleCount = Math.min(visibleCount, totalCharacters);

        float previewLeft = width * 0.10f;
        float y = (height * 0.58f) + (baseSize * 0.2f);
        drawNeonText(canvas, message, 0, visibleCount, previewLeft, y);

        boolean showCursor = ((frameTimeMs / 240L) % 2L) == 0L;
        if (showCursor) {
            float cursorX = previewLeft + (visibleCount <= 0 ? 0f : textPaint.measureText(message, 0, visibleCount));
            cursorPaint.setColor(withAlpha(textPaint.getColor(), 220));
            canvas.drawRect(cursorX + 6f, y - baseSize, cursorX + 12f, y + 8f, cursorPaint);
        }
    }

    private void drawNeonText(Canvas canvas, String message, int start, int end, float x, float y) {
        if (end <= start) {
            return;
        }

        float ghostOffset = 2f + (float) Math.sin(lastFrameTimeMs * 0.012f) * 2f;
        canvas.drawText(message, start, end, x - ghostOffset, y + 1f, ghostPaint);
        canvas.drawText(message, start, end, x, y, glowPaint);
        canvas.drawText(message, start, end, x + 1f, y, textPaint);
    }

    private void drawScanlines(Canvas canvas, long frameTimeMs) {
        float sweepY = (frameTimeMs % 5000L) / 5000f * height;
        for (int y = 0; y < height; y += 8) {
            int alpha = Math.abs(y - sweepY) < 28 ? 18 : 8;
            scanlinePaint.setAlpha(alpha);
            canvas.drawRect(0f, y, width, y + 2f, scanlinePaint);
        }
    }

    private void prepareTextPaint(TextPaint paint, Typeface typeface, float textSize, float letterSpacing) {
        paint.setTypeface(typeface);
        paint.setTextSize(textSize);
        paint.setLetterSpacing(letterSpacing);
    }

    private Typeface resolveTypeface(String fontName) {
        if ("Share Tech Mono".equals(fontName)) {
            return shareTechMono;
        }
        if ("Audiowide".equals(fontName)) {
            return audiowide;
        }
        return orbitron;
    }

    private float resolveLetterSpacing(String fontName) {
        if ("Share Tech Mono".equals(fontName)) {
            return 0.10f;
        }
        if ("Audiowide".equals(fontName)) {
            return 0.04f;
        }
        return 0.16f;
    }

    private float resolveTextSize(int messageLength, boolean previewMode) {
        float minSize = previewMode ? 34f : 42f;
        float maxSize = previewMode ? 72f : 90f;
        float widthDriven = width / Math.max(5f, messageLength * 0.48f);
        return Math.max(minSize, Math.min(maxSize, widthDriven));
    }

    private int withAlpha(int color, int alpha) {
        return Color.argb(
                Math.max(0, Math.min(255, alpha)),
                Color.red(color),
                Color.green(color),
                Color.blue(color)
        );
    }

    private int mixColors(int colorA, int colorB, float ratio) {
        float inverse = 1f - ratio;
        int red = (int) ((Color.red(colorA) * inverse) + (Color.red(colorB) * ratio));
        int green = (int) ((Color.green(colorA) * inverse) + (Color.green(colorB) * ratio));
        int blue = (int) ((Color.blue(colorA) * inverse) + (Color.blue(colorB) * ratio));
        return Color.rgb(red, green, blue);
    }

    private static final class Particle {
        float x;
        float y;
        final float radius;
        final float speed;
        final float drift;

        private Particle(float x, float y, float radius, float speed, float drift) {
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.speed = speed;
            this.drift = drift;
        }
    }

    private static final class MatrixColumn {
        final float x;
        float y;
        float speed;
        int trailLength;

        private MatrixColumn(float x, float y, float speed, int trailLength) {
            this.x = x;
            this.y = y;
            this.speed = speed;
            this.trailLength = trailLength;
        }
    }
}

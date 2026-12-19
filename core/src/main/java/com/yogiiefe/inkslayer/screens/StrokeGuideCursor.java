package com.yogiiefe.inkslayer.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.yogiiefe.inkslayer.recognition.InkPoint;
import java.util.List;

import static com.yogiiefe.inkslayer.screens.GameScreen.GUIDE_SIZE;
import static com.yogiiefe.inkslayer.screens.GameScreen.GUIDE_X;
import static com.yogiiefe.inkslayer.screens.GameScreen.GUIDE_Y;
import static com.yogiiefe.inkslayer.screens.PixelArtViewport.ART_PIXEL;

/** Animasi kursor kuas yang bergerak menyusuri jalur goresan Kanji pada kanvas panduan. */
final class StrokeGuideCursor {
    // Sinkron dengan 4 frame x 0,12 detik per goresan pada GlossaryWriting.
    private static final double STROKE_SECONDS = 0.48;
    private static final float KANJI_VIEWBOX = 109f;

    private static final Color START_MARKER = Color.valueOf("3e7d80");
    private static final Color CURSOR_OUTLINE = Color.valueOf("282828");
    private static final Color CURSOR_CORE = Color.valueOf("ed1c24");
    private static final Color[] TRAIL_COLORS = {
        new Color(0.93f, 0.11f, 0.14f, 0.25f),
        new Color(0.93f, 0.11f, 0.14f, 0.45f),
        new Color(0.93f, 0.11f, 0.14f, 0.70f)
    };

    void draw(SpriteBatch batch, Texture pixel, List<List<InkPoint>> strokes, double age) {
        if (strokes == null || strokes.isEmpty() || age < 0) return;

        int strokeIndex = (int) (age / STROKE_SECONDS);
        if (strokeIndex >= strokes.size()) return;

        List<InkPoint> activeStroke = strokes.get(strokeIndex);
        if (activeStroke == null || activeStroke.isEmpty()) return;

        double progress = (age % STROKE_SECONDS) / STROKE_SECONDS;

        // 1. Gambar titik awal goresan agar pemain tahu dari mana tarikan dimulai.
        InkPoint start = activeStroke.getFirst();
        dot(batch, pixel, toUiX(start.x()), toUiY(start.y()), 2, START_MARKER);

        // 2. Gambar ekor gerakan di belakang kursor agar arah tarikan terlihat jelas.
        for (int i = 0; i < TRAIL_COLORS.length; i++) {
            double trailProgress = progress - (TRAIL_COLORS.length - i) * 0.08;
            if (trailProgress < 0) continue;
            InkPoint trail = sampleAt(activeStroke, trailProgress);
            dot(batch, pixel, toUiX(trail.x()), toUiY(trail.y()), 2, TRAIL_COLORS[i]);
        }

        // 3. Gambar kepala kursor kuas (bingkai gelap + inti merah menyala).
        InkPoint head = sampleAt(activeStroke, progress);
        float headX = toUiX(head.x());
        float headY = toUiY(head.y());
        dot(batch, pixel, headX, headY, 4, CURSOR_OUTLINE);
        dot(batch, pixel, headX, headY, 2, CURSOR_CORE);

        batch.setColor(Color.WHITE);
    }

    /** Menghitung koordinat titik di sepanjang kurva goresan berdasarkan rasio 0.0 - 1.0. */
    private static InkPoint sampleAt(List<InkPoint> stroke, double progress) {
        if (stroke.size() == 1 || progress <= 0) return stroke.getFirst();
        if (progress >= 1) return stroke.getLast();

        double totalLength = 0;
        for (int i = 1; i < stroke.size(); i++) {
            totalLength += stroke.get(i - 1).distance(stroke.get(i));
        }
        if (totalLength == 0) return stroke.getFirst();

        double target = totalLength * progress;
        double walked = 0;
        for (int i = 1; i < stroke.size(); i++) {
            InkPoint a = stroke.get(i - 1);
            InkPoint b = stroke.get(i);
            double segment = a.distance(b);
            if (walked + segment >= target && segment > 0) {
                double t = (target - walked) / segment;
                return new InkPoint(a.x() + (b.x() - a.x()) * t, a.y() + (b.y() - a.y()) * t);
            }
            walked += segment;
        }
        return stroke.getLast();
    }

    private static float toUiX(double kanjiX) {
        return GUIDE_X + (float) kanjiX * GUIDE_SIZE / KANJI_VIEWBOX;
    }

    private static float toUiY(double kanjiY) {
        return GUIDE_Y + GUIDE_SIZE - (float) kanjiY * GUIDE_SIZE / KANJI_VIEWBOX;
    }

    private static void dot(SpriteBatch batch, Texture pixel, float centerX, float centerY,
                            int artPixels, Color color) {
        int size = artPixels * ART_PIXEL;
        int x = Math.round((centerX - size / 2f) / ART_PIXEL) * ART_PIXEL;
        int y = Math.round((centerY - size / 2f) / ART_PIXEL) * ART_PIXEL;
        batch.setColor(color);
        batch.draw(pixel, x, y, size, size);
    }
}
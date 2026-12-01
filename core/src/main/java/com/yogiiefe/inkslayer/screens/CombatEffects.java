package com.yogiiefe.inkslayer.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;

import static com.yogiiefe.inkslayer.screens.PixelArtViewport.ART_PIXEL;

/** Animates the accepted brush stroke and impact in native art pixels. */
final class CombatEffects {
    private static final double RELEASE = TravelerClip.brushRelease();
    private static final double FLIGHT = .18;
    static final double IMPACT = RELEASE + FLIGHT;
    static final double DISSOLVE_SECONDS = .40;
    private static final double HIT_SECONDS = .12, FADE_SECONDS = .35;
    private static final Color PAPER = Color.valueOf("fff2db"), MINT = Color.valueOf("8ed3b9");
    private static final Color INK = Color.valueOf("3e7d80"), BLUE = Color.valueOf("5e8aab");
    private static final Color RED = Color.valueOf("f26768"), WINE = Color.valueOf("bd405c");

    private final SpriteBatch batch;
    private final Texture pixel;

    CombatEffects(SpriteBatch batch, Texture pixel) {
        this.batch = batch;
        this.pixel = pixel;
    }

    static double answerHold(boolean lethal) {
        return lethal ? IMPACT + HIT_SECONDS + DISSOLVE_SECONDS + FADE_SECONDS : .75;
    }

    static float hit(double castAge) {
        double age = castAge - IMPACT;
        return age >= 0 && age < HIT_SECONDS ? (float) (1 - age / HIT_SECONDS) : 0;
    }

    static double dustAge(double castAge) {
        return castAge - IMPACT - HIT_SECONDS;
    }

    static float dissolve(double castAge) {
        return (float) Math.clamp(dustAge(castAge) / DISSOLVE_SECONDS, 0, 1);
    }

    void cast(double castAge, float brushX, float brushY, float targetX, float targetY) {
        double age = castAge - RELEASE;
        if (age < 0 || age > FLIGHT + .19) return;
        float direction = Math.signum(targetX - brushX);
        // Delayed clusters leave the brush tip as a stream of droplets, then fan out around the impact.
        for (int i = 25; i >= 0; i--) {
            double elapsed = age - i * .004;
            if (elapsed < 0 || elapsed >= FLIGHT + .084) continue;
            float t = (float) Math.min(1, elapsed / FLIGHT);
            float fade = (float) Math.clamp((FLIGHT + .084 - elapsed) / .084, 0, 1);
            float spread = (i % 9 - 4) * (1 + t * 1.4f);
            float peel = (float) Math.max(0, elapsed - FLIGHT) * 55;
            float x = MathUtils.lerp(brushX, targetX, t) - direction * (i % 4 + peel);
            float y = MathUtils.lerp(brushY, targetY, t) + 10 * MathUtils.sin(MathUtils.PI * t)
                + spread * (.2f + t) - peel;
            dot(i % 3 == 0 ? INK : i % 2 == 0 ? BLUE : MINT, fade, x, y, i % 5 == 0 ? 3 : 2, 1);
        }
        if (age < FLIGHT) {
            float t = (float) (age / FLIGHT);
            float x = MathUtils.lerp(brushX, targetX, t);
            float y = MathUtils.lerp(brushY, targetY, t) + 10 * MathUtils.sin(MathUtils.PI * t);
            dot(INK, 1, x - 5 * direction, y, 8, 4);
            dot(MINT, 1, x - 3 * direction, y + 1, 5, 2);
            dot(PAPER, 1, x, y + 1, 3, 1);
        }
    }

    void hitSparks(double castAge, float centerX, float centerY) {
        float age = (float) (castAge - IMPACT);
        if (age < 0 || age >= .25f) return;
        float fade = 1 - age / .25f;
        for (int i = 0; i < 14; i++) {
            float angle = i * MathUtils.PI2 / 14 + .17f;
            float dx = MathUtils.cos(angle), dy = MathUtils.sin(angle);
            float r = 4 + age * (47 + i % 4 * 17);
            float x = centerX + dx * r, y = centerY + dy * r;
            dot(i % 3 == 0 ? RED : WINE, fade, x - dx * 2, y - dy * 2, 2, 2);
            dot(i % 4 == 0 ? PAPER : RED, fade, x, y, 2, 1);
        }
        if (age < .065f) {
            dot(RED, fade, centerX - 7, centerY, 15, 2);
            dot(RED, fade, centerX, centerY - 5, 2, 12);
            dot(PAPER, fade, centerX - 2, centerY, 6, 2);
        }
    }

    void dust(double age, float centerX, float floor, ActorArt.Speck[] specks) {
        if (age < 0) return;
        for (var speck : specks) {
            float t = (float) age - speck.delay();
            if (t < 0 || t >= speck.life()) continue;
            float progress = t / speck.life();
            int size = progress > .47f ? 1 : speck.size();
            float x = centerX + speck.x() + speck.vx() * t;
            float y = floor + speck.y() + speck.vy() * t - 35 * t * t;
            dot(speck.color(), 1 - progress * progress, x, y, size, Math.max(1, size - 1));
        }
    }

    private void dot(Color color, float alpha, float x, float y, int width, int height) {
        batch.setColor(color.r, color.g, color.b, alpha);
        batch.draw(pixel, Math.round(x) * ART_PIXEL, Math.round(y) * ART_PIXEL,
            width * ART_PIXEL, height * ART_PIXEL);
    }
}

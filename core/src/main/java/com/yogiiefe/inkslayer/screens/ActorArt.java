package com.yogiiefe.inkslayer.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.Random;

import static com.yogiiefe.inkslayer.screens.PixelArtViewport.ART_PIXEL;

/** Native-grid actor atlases and the material sampled for each monster's dust. */
final class ActorArt implements Disposable {
    private static final int PLAYER_WIDTH = 96, PLAYER_HEIGHT = 72, PLAYER_FOOT_Y = 68;
    private static final int MONSTER_WIDTH = 120, MONSTER_HEIGHT = 96, MONSTER_FOOT_Y = 94;
    private static final int STAGES = 4, ENCOUNTERS = 10;
    static final int IMPACT_Y = 40;
    private static final double[] IDLE_ENDS = {.38, .63, .93, 1.20, 1.71, 1.80};
    private static final Color DUST = Color.valueOf("bc9b89");

    record Speck(int x, int y, float delay, float vx, float vy, float life, int size, Color color) {}
    record Monster(Speck[] ashes, int impactX) {}

    private final Texture traveler = TitleMenu.load("actors/traveler.png");
    private final Texture[] monsters = new Texture[STAGES];
    private final Monster[][] roster = new Monster[STAGES][ENCOUNTERS];
    private final ShaderProgram impact = new ShaderProgram(
        Gdx.files.internal("shaders/title-monster.vert"), Gdx.files.internal("shaders/monster-impact.frag"));

    ActorArt() {
        if (!impact.isCompiled()) throw new IllegalStateException(impact.getLog());
        for (int stage = 0; stage < STAGES; stage++) {
            var sheet = new Pixmap(Gdx.files.internal("actors/monsters-" + (stage + 1) + ".png"));
            try {
                monsters[stage] = new Texture(sheet);
                monsters[stage].setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
                for (int index = 0; index < ENCOUNTERS; index++) {
                    roster[stage][index] = new Monster(sampleAshes(sheet, index), impactX(sheet, index));
                }
            } finally {
                sheet.dispose();
            }
        }
    }

    void player(SpriteBatch batch, float centerX, float floor, int facing, TravelerClip clip, double position) {
        batch.setColor(Color.WHITE);
        batch.draw(traveler, snap(centerX) - PLAYER_WIDTH * ART_PIXEL / 2f,
            snap(floor) - (PLAYER_HEIGHT - PLAYER_FOOT_Y) * ART_PIXEL,
            PLAYER_WIDTH * ART_PIXEL, PLAYER_HEIGHT * ART_PIXEL,
            clip.frame(position) * PLAYER_WIDTH, clip.row * PLAYER_HEIGHT,
            PLAYER_WIDTH, PLAYER_HEIGHT, facing < 0, false);
    }

    void enemy(SpriteBatch batch, float centerX, float floor, int stage, int index,
               double time, float hit, float dissolve) {
        if (dissolve >= 1) return;
        boolean affected = hit > 0 || dissolve > 0;
        int center = snap(centerX), base = snap(floor);
        if (affected) {
            batch.setShader(impact);
            impact.setUniformf("u_origin", center / (float) ART_PIXEL, base / (float) ART_PIXEL);
            impact.setUniformf("u_hit", hit);
            impact.setUniformf("u_dissolve", dissolve);
        }
        batch.setColor(Color.WHITE);
        int frame = idleFrame(time + index * .117);
        batch.draw(monsters[stage], center - MONSTER_WIDTH * ART_PIXEL / 2f,
            base - (MONSTER_HEIGHT - MONSTER_FOOT_Y) * ART_PIXEL,
            MONSTER_WIDTH * ART_PIXEL, MONSTER_HEIGHT * ART_PIXEL,
            frame * MONSTER_WIDTH, index * MONSTER_HEIGHT, MONSTER_WIDTH, MONSTER_HEIGHT, false, false);
        if (affected) batch.setShader(null);
    }

    private static int idleFrame(double time) {
        double age = time % IDLE_ENDS[IDLE_ENDS.length - 1];
        for (int frame = 0; frame < IDLE_ENDS.length - 1; frame++)
            if (age < IDLE_ENDS[frame]) return frame;
        return IDLE_ENDS.length - 1;
    }

    Monster monster(int stage, int index) {
        return roster[stage][index];
    }

    private static int impactX(Pixmap sheet, int row) {
        int y = row * MONSTER_HEIGHT + MONSTER_FOOT_Y - IMPACT_Y - 1;
        // Aim into the torso even when the space under a wing or fin is transparent.
        for (int x = 48; x < 80; x++) {
            boolean inside = true;
            for (int frame = 0; frame < IDLE_ENDS.length && inside; frame++) {
                int src = frame * MONSTER_WIDTH + x;
                inside = (sheet.getPixel(src - 2, y) & sheet.getPixel(src + 2, y)
                    & sheet.getPixel(src, y - 2) & sheet.getPixel(src, y + 2) & 255) != 0;
            }
            if (inside) return x - MONSTER_WIDTH / 2;
        }
        return -10;
    }

    private static Speck[] sampleAshes(Pixmap sheet, int row) {
        var result = new ArrayList<Speck>();
        var random = new Random(271 + row);
        int rowY = row * MONSTER_HEIGHT;
        for (int y = 2; y + 5 < MONSTER_FOOT_Y; y += 6) {
            for (int x = 2; x + 6 < MONSTER_WIDTH; x += 7) {
                int srcX = x + random.nextInt(7), srcY = y + random.nextInt(6);
                int rgba = sheet.getPixel(srcX, rowY + srcY);
                if ((rgba & 255) == 0) continue;
                int px = srcX - MONSTER_WIDTH / 2, py = MONSTER_FOOT_Y - 1 - srcY;
                float delay = (float) ((.78f * (1 - py / 90f) + random.nextFloat() * .22f)
                    * CombatEffects.DISSOLVE_SECONDS);
                var color = new Color(rgba).lerp(DUST, .70f);
                result.add(new Speck(px, py, delay, px * .85f + 26 * random.nextFloat() - 8,
                    23 + random.nextFloat() * 41, .23f + random.nextFloat() * .12f,
                    random.nextInt(4) == 0 ? 3 : 2, color));
            }
        }
        return result.toArray(Speck[]::new);
    }

    private static int snap(float position) {
        return Math.round(position / ART_PIXEL) * ART_PIXEL;
    }

    @Override public void dispose() {
        traveler.dispose();
        for (Texture stage : monsters) stage.dispose();
        impact.dispose();
    }
}

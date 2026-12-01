package com.yogiiefe.inkslayer.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import java.util.Random;

import static com.yogiiefe.inkslayer.screens.PixelArtViewport.*;

/** Two seamless strips per district. Each source texel occupies one pixel of the art viewport. */
final class DistrictArt implements Disposable {
    private static final int WIDTH = 512, HEIGHT = 112;
    private static final String[] SHADOW = {"442335", "243a39", "263347", "422733"};
    private static final String[] WALL = {"583043", "304842", "354456", "553542"};
    private static final String[] LIGHT = {"d39a66", "80c8ab", "96aee3", "de789b"};
    private final Texture[][] strips = new Texture[4][2];

    DistrictArt() {
        for (int stage = 0; stage < strips.length; stage++) {
            strips[stage][0] = strip(stage, false);
            strips[stage][1] = strip(stage, true);
        }
    }

    private static Texture strip(int stage, boolean near) {
        var p = new Pixmap(WIDTH, HEIGHT, Pixmap.Format.RGBA8888);
        var random = new Random(181 + 73 * stage + (near ? 17 : 0));
        int shadow = Color.rgba8888(Color.valueOf(SHADOW[stage]));
        int wall = Color.rgba8888(Color.valueOf(WALL[stage]));
        int light = Color.rgba8888(Color.valueOf(LIGHT[stage]));
        if (!near) {
            p.setColor(wall);
            p.fillCircle(54 + stage * 55, 19, 10);
            for (int i = 0; i < 58; i++) p.drawPixel(random.nextInt(WIDTH), random.nextInt(70));
        }
        for (int x = 0; x < WIDTH;) {
            int width = 18 + random.nextInt(31);
            int roof = near ? 65 + random.nextInt(28) : 36 + random.nextInt(37);
            p.setColor(near ? 0x19171cff : shadow);
            p.fillRectangle(x, roof, width, HEIGHT - roof);
            if (stage == 1) {
                p.fillTriangle(x - 2, roof, x + width / 2, roof - 10, x + width + 2, roof);
            } else if (stage == 2) {
                p.fillCircle(x + width / 2, roof, width / 2);
            } else {
                p.fillRectangle(x + 3, roof - 5, width / 3, 5);
                p.fillRectangle(x + 5, roof - 12, 1, 9);
            }
            p.setColor(wall);
            p.fillRectangle(x, roof + 1, width, 1);
            for (int y = roof + 5; y < HEIGHT - 2; y += 8) {
                for (int col = x + 4; col < x + width - 3; col += 7) {
                    p.setColor(near && random.nextInt(8) == 0 ? light : wall);
                    p.fillRectangle(col, y, 3, 4);
                }
            }
            x += width + 3 + random.nextInt(9);
        }
        try {
            var texture = new Texture(p);
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            return texture;
        } finally { p.dispose(); }
    }

    void draw(SpriteBatch batch, int stage, float scroll, int floor) {
        batch.setColor(Color.WHITE);
        for (int layer = 0; layer < 2; layer++) {
            int shift = Math.floorMod(Math.round(scroll * (layer == 0 ? .20f : .62f) / ART_PIXEL), WIDTH);
            for (int x = -shift; x < ART_WIDTH; x += WIDTH)
                batch.draw(strips[stage][layer], x * ART_PIXEL, floor, WIDTH * ART_PIXEL, HEIGHT * ART_PIXEL);
        }
    }

    @Override public void dispose() {
        for (Texture[] district : strips) for (Texture strip : district) strip.dispose();
    }
}

package com.yogiiefe.inkslayer.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;

import static com.yogiiefe.inkslayer.screens.PixelArtViewport.*;
import static com.yogiiefe.inkslayer.screens.TitleMenu.drawRegion;

/** Shared star layer and foot-aligned tutorial props, sampled on the art grid. */
final class SceneArt implements Disposable {
    private static final int HOUSE_WIDTH = 136, HOUSE_HEIGHT = 90;
    private static final int DOOR_WIDTH = 52, DOOR_HEIGHT = 82;
    private final Texture sky = TitleMenu.load("scene/stars.png");
    private final Texture houses = TitleMenu.load("scene/tutorial-house.png");
    private final Texture doors = TitleMenu.load("scene/tutorial-exit.png");
    private double doorProgress;

    void stars(SpriteBatch batch) {
        batch.setColor(1, 1, 1, .75f);
        drawRegion(batch, sky, 0, 0, ART_WIDTH, ART_HEIGHT, 0, 0);
        batch.setColor(Color.WHITE);
    }

    void tutorial(SpriteBatch batch, float scroll, float exitX, int floor, double time, boolean opened) {
        int floorY = ART_HEIGHT - floor / ART_PIXEL;
        int cameraX = Math.round(scroll / ART_PIXEL);
        int exit = Math.round((exitX + scroll) / ART_PIXEL);
        batch.setColor(Color.WHITE);
        for (int x = 9, house = 0; x + HOUSE_WIDTH < exit; x += 161, house++) {
            int screenX = x - cameraX;
            if (screenX + HOUSE_WIDTH <= 0 || screenX >= ART_WIDTH) continue;
            int frame = ((int) (time * 4) + house) % 4;
            drawRegion(batch, houses, frame * HOUSE_WIDTH, 0, HOUSE_WIDTH, HOUSE_HEIGHT, screenX, floorY - HOUSE_HEIGHT);
        }

        int frame = opened ? 2 + Math.min(5, (int) (doorProgress * 9)) : (int) (time * 2) % 2;
        drawRegion(batch, doors, frame * DOOR_WIDTH, 0, DOOR_WIDTH, DOOR_HEIGHT,
            exit - cameraX, floorY - DOOR_HEIGHT);
    }

    void updateDoor(double delta, boolean opened) {
        doorProgress = opened ? Math.min(1, doorProgress + delta) : 0;
    }

    @Override public void dispose() {
        sky.dispose();
        houses.dispose();
        doors.dispose();
    }
}

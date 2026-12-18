package com.yogiiefe.inkslayer.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.yogiiefe.inkslayer.recognition.InkPoint;
import com.yogiiefe.inkslayer.screens.GameScreen.Mode;
import com.yogiiefe.inkslayer.screens.KeyBindings.Action;
import com.yogiiefe.inkslayer.world.CampaignRun;
import com.yogiiefe.inkslayer.world.CampaignRun.Phase;
import java.util.List;

import static com.yogiiefe.inkslayer.screens.GameScreen.*;
import static com.yogiiefe.inkslayer.screens.PixelArtViewport.*;

/** Draws the original pixel-art arena and the campaign screens. */
final class ScreenView implements Disposable {
    private static final Color INK = Color.valueOf("19171c"), PAPER = Color.valueOf("fff2db");
    private static final Color BACKDROP = new Color(0.035f, 0.035f, 0.035f, 1);
    private static final Color ACCENT = Color.valueOf("80c8ab");
    private static final Color PINK = Color.valueOf("db819f"), PANEL = Color.valueOf("28212f"), LINE = Color.valueOf("715568");
    private static final Color PAUSE_SHADE = new Color(0, 0, 0, .75f);
    private static final Color TUTORIAL_SKY = Color.valueOf("262132");
    private static final Color[] STAGE = colors("301925", "192f2d", "1f263c", "371c2c");
    // The hint scales a two-pixel atlas stroke to about three art pixels.
    private static final int BRUSH_SIZE = 3 * ART_PIXEL;

    private final GameScreen g;
    private final SpriteBatch batch = new SpriteBatch();
    private final FrameBuffer pixelArt = new FrameBuffer(Pixmap.Format.RGBA8888, ART_WIDTH, ART_HEIGHT, false);
    private final DistrictArt districts = new DistrictArt();
    private final SceneArt scene = new SceneArt();
    private final ActorArt art = new ActorArt();
    private final Texture pixel;
    private final CombatEffects combat;
    private final Texture cinematicSkip = new Texture(Gdx.files.internal("SkipAnim.png"));
    private enum TypeSize {
        LABEL(1), HEADING(2);
        final int pixels;
        TypeSize(int pixels) { this.pixels = pixels; }
    }

    private final BitmapFont gameplayFont = new BitmapFont(Gdx.files.internal("fonts/gameplay.fnt"));
    private final BitmapFont cinematicFont;
    private final TitleMenu titleMenu = new TitleMenu();
    private final GlossaryWriting writing = new GlossaryWriting();
    private final StrokeGuideCursor guideCursor = new StrokeGuideCursor();
    private final MenuView menus;
    private final GlyphLayout layout = new GlyphLayout();

    ScreenView(GameScreen screen) {
        g = screen;
        pixelArt.getColorBufferTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        gameplayFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        cinematicSkip.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        var pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();
        combat = new CombatEffects(batch, pixel);
        var generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/DotGothic16-Regular.ttf"));
        try {
            var chars = new StringBuilder(FreeTypeFontGenerator.DEFAULT_CHARS).append("←→×");
            g.quizzes.forEach(quiz -> chars.append(quiz.japanese()).append(quiz.kanji())
                .append(quiz.reading()).append(quiz.katakana()));
            Kana.IN_ORDER.forEach(kana -> chars.append(kana.hiragana).append(kana.katakana));
            g.content.katakana.forEach(word -> chars.append(word.text()));
            String characters = chars.toString().codePoints().distinct()
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
            cinematicFont = cinematicFont(generator, characters);
        } finally {
            generator.dispose();
        }
        menus = new MenuView(g, batch, pixel, writing);
    }

    private static Color[] colors(String... hex) {
        return java.util.Arrays.stream(hex).map(Color::valueOf).toArray(Color[]::new);
    }

    private BitmapFont cinematicFont(FreeTypeFontGenerator generator, String characters) {
        var font = new BitmapFont(Gdx.files.internal("fonts/cinematic.fnt"));
        // Letters come directly from the supplied alphabet; supplement punctuation and Japanese glyphs.
        StringBuilder supplement = new StringBuilder();
        characters.chars().filter(c -> !font.getData().hasGlyph((char) c))
            .forEach(c -> supplement.append((char) c));
        var style = new FreeTypeFontGenerator.FreeTypeFontParameter();
        style.size = 7;
        style.mono = true;
        style.characters = supplement.toString();
        style.color = Color.valueOf("c9d1d1");
        var fallback = generator.generateFont(style);
        int pageOffset = font.getRegions().size;
        font.getRegions().addAll(fallback.getRegions());
        for (char character : supplement.toString().toCharArray()) {
            var glyph = fallback.getData().getGlyph(character);
            if (glyph == null) continue;
            glyph.page += pageOffset;
            glyph.yoffset += Math.round(fallback.getData().ascent);
            font.getData().setGlyph(character, glyph);
        }
        font.getData().missingGlyph = font.getData().getGlyph('?');
        // The cinematic font owns both texture pages after the transfer.
        fallback.setOwnsTexture(false);
        fallback.dispose();
        font.getRegions().forEach(region -> region.getTexture().setFilter(
            Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest));
        font.getData().setScale(ART_PIXEL);
        return font;
    }

    void render(double delta) {
        scene.updateDoor(g.mode == Mode.GAME ? delta : 0, g.tutorial && g.revealed());
        batch.setProjectionMatrix(g.viewport.getCamera().combined);
        boolean hasArt = switch (g.mode) {
            case TITLE, GAME, PAUSE, PRACTICE, CINEMATIC -> true;
            default -> false;
        };
        if (hasArt) renderPixelArt();

        g.viewport.apply();
        batch.begin();
        if (hasArt) {
            batch.setColor(Color.WHITE);
            batch.disableBlending();
            // OpenGL framebuffer textures have their origin at the bottom.
            batch.draw(pixelArt.getColorBufferTexture(), 0, 0, UI_WIDTH, UI_HEIGHT,
                0, 0, ART_WIDTH, ART_HEIGHT, false, true);
            batch.enableBlending();
        } else {
            box(0, 0, UI_WIDTH, UI_HEIGHT, BACKDROP);
            scene.stars(batch);
        }
        if (g.mode == Mode.PAUSE) box(0, 0, UI_WIDTH, UI_HEIGHT, PAUSE_SHADE);
        switch (g.mode) {
            case CHAPTER_SELECT, SLOTS, SETTINGS, KEYBINDS, PAUSE, JOURNAL -> menus.draw();
            default -> {}
        }
        batch.end();
    }

    private void renderPixelArt() {
        pixelArt.begin();
        if (g.mode == Mode.TITLE) ScreenUtils.clear(0, 0, 0, 1);
        batch.begin();
        switch (g.mode) {
            case TITLE -> titleMenu.draw(batch, g.titleSelection, g.titleHover, g.elapsed - g.titleHoverAt, g.elapsed);
            case GAME -> {
                arenaArt();
                arenaUi();
            }
            case PAUSE -> arenaArt();
            case PRACTICE -> practice();
            case CINEMATIC -> {
                if (g.ending) endingArt();
                else {
                    box(0, 0, UI_WIDTH, UI_HEIGHT, BACKDROP);
                    scene.stars(batch);
                }
                cinematic();
            }
            default -> throw new IllegalStateException("No pixel art pass for " + g.mode);
        }
        batch.end();
        pixelArt.end();
    }

    private void arenaArt() {
        var run = g.run;
        box(0, 0, UI_WIDTH, UI_HEIGHT, g.tutorial ? TUTORIAL_SKY : STAGE[run.stage]);
        if (g.mode != Mode.PAUSE) scene.stars(batch);
        float scroll = walkScroll();
        box(0, 0, UI_WIDTH, CANVAS_TOP, Color.WHITE);
        if (g.tutorial) {
            scene.tutorial(batch, scroll, enemyScreenX(), CANVAS_TOP, g.elapsed, g.revealed());
            drawPlayer();
            drawCast(enemyScreenX() / ART_PIXEL + 26);
            return;
        }

        districts.draw(batch, run.stage, scroll, CANVAS_TOP);
        if (run.phase == Phase.WALK) streetLights(scroll);
        drawPlayer();
        float enemyCenter = enemyScreenX() + 32 * ART_PIXEL;
        if (run.phase != Phase.WON) drawEnemy(enemyCenter);
    }

    private void arenaUi() {
        switch (g.run.phase) {
            case WALK -> chapterProgress();
            case WON, LOST -> outcome();
            default -> drawArea();
        }
    }

    private void chapterProgress() {
        var run = g.run;
        var stage = g.content.stages.get(run.stage);
        int completed = g.tutorial ? 0 : run.encounter + (run.phase == Phase.WON ? 1 : 0);
        center(TypeSize.HEADING, stage.name() + " " + completed + "/" + stage.encounters().size(),
            UI_WIDTH / 2f, 160 * ART_PIXEL, PAPER);
    }

    private float walkScroll() {
        // The camera stops at both boundaries; snap once so every foreground prop shares one origin.
        float worldWidth = (float) CampaignRun.ENCOUNTER_X * 2 + 740;
        float desired = (float) g.run.x * 2 + 60 - 460;
        return Math.round(Math.clamp(desired, 0f, worldWidth - UI_WIDTH) / ART_PIXEL) * ART_PIXEL;
    }

    private float playerScreenX() {
        return (float) g.run.x * 2 + 60 - walkScroll();
    }

    private float enemyScreenX() {
        return (float) CampaignRun.ENCOUNTER_X * 2 + 370 - walkScroll();
    }

    private void streetLights(float scroll) {
        int spacing = 680;
        int first = Math.max(0, (int) (scroll / spacing));
        for (int post = first; post <= first + 2; post++) {
            float x = post * spacing + 332 - scroll;
            int bob = (int) Math.round(Math.sin(g.elapsed * 2 + post)) * ART_PIXEL;
            box(x, CANVAS_TOP, 8, 184, INK);
            box(x - 4, CANVAS_TOP + 180, 52, 8, LINE);
            box(x + 36, CANVAS_TOP + 150 + bob, 4, 32 - bob, INK);
            box(x + 24, CANVAS_TOP + 130 + bob, 28, 32, INK);
            box(x + 28, CANVAS_TOP + 134 + bob, 20, 24, PAPER);
            box(x + 36, CANVAS_TOP + 134 + bob, 4, 24, PINK);
            box(x + 36, CANVAS_TOP + 118 + bob, 4, 12, ACCENT);
        }
    }

    private String movementKeys() {
        return g.bindings.label(Action.LEFT) + " / " + g.bindings.label(Action.RIGHT);
    }

    private void drawPlayer() {
        TravelerClip clip = TravelerClip.IDLE;
        double position = g.playTime;
        if (g.castAge >= 0 && g.castAge < TravelerClip.ATTACK.duration) {
            clip = TravelerClip.ATTACK;
            position = g.castAge;
        } else if (g.run.phase == Phase.WALK && g.playTime - g.lastWalkAt < .05) {
            clip = TravelerClip.WALK;
            position = g.walkDistance;
        }
        art.player(batch, playerScreenX(), CANVAS_TOP, g.run.facing, clip, position);
    }

    private void drawEnemy(float center) {
        var run = g.run;
        var monster = art.monster(run.stage, run.encounter);
        float hit = CombatEffects.hit(g.castAge);
        float dissolve = g.killingCast() ? CombatEffects.dissolve(g.castAge) : 0;
        art.enemy(batch, center, CANVAS_TOP, run.stage, run.encounter, g.playTime, hit, dissolve);
        float target = snap(center) / ART_PIXEL + monster.impactX();
        drawCast(target);
        combat.hitSparks(g.castAge, target, CANVAS_TOP / ART_PIXEL + ActorArt.IMPACT_Y);
        if (g.killingCast()) {
            combat.dust(CombatEffects.dustAge(g.castAge), snap(center) / ART_PIXEL, CANVAS_TOP / ART_PIXEL,
                monster.ashes());
        }
    }

    private void drawCast(float targetX) {
        int floor = CANVAS_TOP / ART_PIXEL;
        combat.cast(g.castAge, snap(playerScreenX()) / ART_PIXEL + 40 * g.run.facing,
            floor + 33, targetX, floor + ActorArt.IMPACT_Y);
    }

    private void drawArea() {
        boolean practice = g.mode == Mode.PRACTICE;
        if (!practice) {
            var quiz = g.quiz();
            int left = (g.tutorial ? 94 : 6) * ART_PIXEL;
            int width = (g.tutorial ? 206 : 198) * ART_PIXEL;
            int inset = (g.tutorial ? 6 : 3) * ART_PIXEL;
            box(left, 136 * ART_PIXEL, width, 36 * ART_PIXEL, PAPER);
            String speaker = g.tutorial ? "Note at the water gate" : g.run.enemy().name();
            text(TypeSize.LABEL, speaker + (g.run.isBoss() ? "  " + g.bossQuestionNumber() + "/" + g.bossQuestionCount() : ""),
                left + inset, 680, LINE);
            write(TypeSize.LABEL, quiz.english(), left + inset, 648, width - 2 * inset, Align.left, INK);
            String sentence = g.revealed() ? quiz.completed()
                : g.run.isBoss() ? quiz.japanese() + "  (" + quiz.kanji() + ")" : quiz.japanese();
            write(TypeSize.LABEL, sentence, left + inset, 600, width - 2 * inset, Align.left, INK);
            if (g.tutorial) center(TypeSize.LABEL, "Water / 水 (みず)", UI_WIDTH / 2f, 128 * ART_PIXEL, PAPER);
        }

        if (!practice && g.run.isBoss()) {
            box(118 * ART_PIXEL, 39 * ART_PIXEL, 84 * ART_PIXEL, 23 * ART_PIXEL, INK);
            center(TypeSize.HEADING, g.kanaInput.isEmpty() ? "[     ]" : g.kanaInput, UI_WIDTH / 2f, 52 * ART_PIXEL, PAPER);
            var tiles = g.tiles();
            for (int i = 0; i < tiles.size(); i++)
                button(tiles.get(i), tileX(i, tiles.size()), TILE_Y, TILE_W, TILE_H, i == g.tileSelection);
            if (g.feedback.isEmpty()) {
                center(TypeSize.LABEL, movementKeys() + " + Space to select", 640, 66, INK);
                center(TypeSize.LABEL, g.bindings.label(Action.SUBMIT) + " to submit / Backspace to undo", 640, 36, INK);
            } else {
                write(TypeSize.LABEL, g.feedback, 32, 55, UI_WIDTH - 64, Align.center, INK);
            }
        } else {
            if (g.guideGlyph != null) {
                writing.drawGuide(batch, g.guideGlyph, g.guideAge, GUIDE_X / ART_PIXEL,
                    (UI_HEIGHT - GUIDE_Y - GUIDE_SIZE) / ART_PIXEL, GUIDE_SIZE / ART_PIXEL);
                guideCursor.draw(batch, pixel, g.guideStrokes(), g.guideAge);
            }
            for (var path : g.drawing.snapshot()) brush(path);
            brush(g.drawing.active());
           if (g.canDraw()) {
                button("ULANGI", REPLAY_X, REPLAY_Y, REPLAY_W, REPLAY_H, false);
                if (g.canPlayPronunciation()) {
                    button("SUARA", REPLAY_X, AUDIO_Y, REPLAY_W, REPLAY_H, false);
                }
            }
            if (!practice && g.revealed()) {
                center(TypeSize.LABEL, "Correct!", UI_WIDTH / 2f, CANVAS_TOP / 2f, INK);
            } else if (!g.feedback.isEmpty()) {
                box(65 * ART_PIXEL, 68 * ART_PIXEL, 190 * ART_PIXEL, 10 * ART_PIXEL, INK);
                center(TypeSize.LABEL, g.feedback, 640, 298, PAPER);
            }
        }
    }

    double guideDuration(String glyph) {
        return writing.duration(glyph);
    }

    private void brush(List<InkPoint> path) {
        if (path.isEmpty()) return;
        var first = path.getFirst();
        stamp(first.x(), first.y());
        for (int index = 1; index < path.size(); index++) {
            var a = path.get(index - 1);
            var b = path.get(index);
            double distance = a.distance(b);
            int steps = Math.max(1, (int) Math.ceil(distance / ART_PIXEL));
            for (int step = 1; step <= steps; step++) {
                double t = (double) step / steps;
                stamp(a.x() + (b.x() - a.x()) * t, a.y() + (b.y() - a.y()) * t);
            }
        }
    }

    private void stamp(double x, double y) {
        int left = (int) Math.round((x - BRUSH_SIZE / 2.0) / ART_PIXEL) * ART_PIXEL;
        int bottom = (int) Math.round((CANVAS_TOP - y - BRUSH_SIZE / 2.0) / ART_PIXEL) * ART_PIXEL;
        int right = Math.min(CANVAS_WIDTH, left + BRUSH_SIZE);
        int top = Math.min(CANVAS_TOP, bottom + BRUSH_SIZE);
        left = Math.max(0, left);
        bottom = Math.max(0, bottom);
        if (right > left && top > bottom) box(CANVAS_X + left, bottom, right - left, top - bottom, INK);
    }

    private void outcome() {
        chapterProgress();
        boolean won = g.run.phase == Phase.WON;
        button(won ? "Continue" : "Retry", RESULT_X, RESULT_Y, RESULT_W, RESULT_H, true);
        if (!g.saveMessage.isEmpty()) center(TypeSize.LABEL, g.saveMessage, UI_WIDTH / 2f, 19 * ART_PIXEL, INK);
    }

    private void practice() {
        box(0, 0, UI_WIDTH, UI_HEIGHT, STAGE[g.run.stage]);
        scene.stars(batch);
        center(TypeSize.HEADING, g.practiceGlyph, 640, 590, ACCENT);
        if (g.glossaryTab == GameScreen.GlossaryTab.KANJI) {
            var quiz = g.quizzes.get(g.journalPage);
            center(TypeSize.LABEL, quiz.reading() + "  /  " + quiz.english(), 640, 486, PAPER);
        } else {
            center(TypeSize.LABEL, g.glossaryRomaji(), 640, 486, PAPER);
        }
        box(0, 0, UI_WIDTH, CANVAS_TOP, Color.WHITE);
        drawArea();
    }

    private void cinematic() {
        if (g.ending) {
            box(0, 0, UI_WIDTH, 220, INK);
        }
        String text = g.cinematicText();
        layout.setText(cinematicFont, text, Color.WHITE, 260 * ART_PIXEL, Align.center, true);
        for (var run : layout.runs) run.x = Math.round(run.x / ART_PIXEL) * ART_PIXEL;
        float textTop = (ART_HEIGHT - 77) * ART_PIXEL;
        if (g.ending) box(24 * ART_PIXEL, textTop - layout.height - 3 * ART_PIXEL,
            272 * ART_PIXEL, layout.height + 6 * ART_PIXEL, Color.BLACK);
        var cache = cinematicFont.getCache();
        // The sample line starts at row 77 of the supplied 320x180 layout.
        cache.setText(layout, 30 * ART_PIXEL, textTop);
        cache.setColors(Color.CLEAR);
        int visible = Math.min(layout.glyphCount, g.cinematicVisibleCharacters());
        if (visible > 0) cache.setColors(Color.WHITE, 0, visible);
        cache.draw(batch);
        boolean skipHovered = g.skipHoverAt >= 0;
        double hoverAge = g.elapsed - g.skipHoverAt;
        float shade = skipHovered ? TitleMenu.hoverShade(hoverAge) : 1f;
        int arrowOffset = skipHovered ? TitleMenu.hoverArrowOffset(hoverAge) : 0;
        batch.setColor(shade, shade, shade, 1f);
        TitleMenu.drawRegion(batch, cinematicSkip, 298, 5, 18, 5, 298, 5);
        batch.setColor(Color.WHITE);
        // The sheet supplies the two endpoints; the shared menu motion adds the middle position.
        int frame = arrowOffset == 2 ? 1 : 0;
        TitleMenu.drawRegion(batch, cinematicSkip, 287 + 2 * frame, 4 + 10 * frame, 7, 7,
            287 + arrowOffset, 4);
        if (!g.saveMessage.isEmpty()) center(TypeSize.LABEL, g.saveMessage, 640, 34, PINK);
    }

    private void endingArt() {
        box(0, 0, UI_WIDTH, UI_HEIGHT, STAGE[3]);
        scene.stars(batch);
        box(0, 220, UI_WIDTH, ART_PIXEL, LINE);
        float drift = (float) Math.min(90, (g.elapsed - g.panelStartedAt) * 10);
        for (int i = 0; i < 7; i++) {
            int height = 70 + (i * 41 + g.panel * 31) % 210;
            float x = i * 212 - drift;
            box(x, 221, 164, height, PANEL);
            box(x + 18, 221 + height - 24, 128, 6, LINE);
        }
        boolean moving = drift < 90;
        art.player(batch, 284 + 32 * g.panel + drift, 221, 1,
            moving ? TravelerClip.WALK : TravelerClip.IDLE, moving ? drift / 2 : g.elapsed);
        if (g.panel >= 2 && g.panel < 4) {
            art.enemy(batch, 952, 221, 3, 9, g.elapsed, 0, 0);
        }
    }

    private void button(String label, float x, float y, float w, float h, boolean primary) {

        boolean hover = hit(g.mouseX, g.mouseY, x, y, w, h);
        box(x, y, w, h, primary ? ACCENT : hover ? LINE : PANEL);
        write(TypeSize.LABEL, label, x + 8, y + h / 2 + 3 * ART_PIXEL, w - 16, Align.center, primary ? INK : PAPER);
    }

    private void box(float x, float y, float w, float h, Color color) {
        batch.setColor(color);
        int left = snap(x), bottom = snap(y);
        batch.draw(pixel, left, bottom, snap(x + w) - left, snap(y + h) - bottom);
    }

    private void write(TypeSize size, String value, float x, float y, float w, int align, Color color) {
        gameplayFont.getData().setScale(size.pixels * ART_PIXEL);
        gameplayFont.setColor(color);
        gameplayFont.draw(batch, value, snap(x), snap(y), w, align, w > 0);
    }

    private void text(TypeSize size, String value, float x, float y, Color color) {
        write(size, value, x, y, 0, Align.left, color);
    }

    private void center(TypeSize size, String value, float x, float y, Color color) {
        gameplayFont.getData().setScale(size.pixels * ART_PIXEL);
        layout.setText(gameplayFont, value);
        text(size, value, x - layout.width / 2, y, color);
    }

    private static int snap(float value) {
        return Math.round(value / ART_PIXEL) * ART_PIXEL;
    }

    @Override public void dispose() {
        gameplayFont.dispose();
        cinematicFont.dispose();
        scene.dispose();
        districts.dispose();
        art.dispose();
        titleMenu.dispose();
        menus.dispose();
        writing.dispose();
        pixelArt.dispose();
        pixel.dispose();
        cinematicSkip.dispose();
        batch.dispose();
    }
}

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Random;
import java.util.TreeMap;
import java.util.TreeSet;
import javax.imageio.ImageIO;

/** Rebuilds the 320x180 UI art, tutorial strips, and gameplay bitmap lettering. */
public final class BuildSceneArt {
    private static final Path ASSETS = Path.of("assets");
    private static final Color INK = color(0x19171c), PLUM = color(0x382638), WALL = color(0x604055);
    private static final Color BERRY = color(0x870935), ROSE = color(0xcf5480), GOLD = color(0xe0ae69);
    private static final Color PAPER = color(0xfff2db), JADE = color(0x80c8ab), BLUE = color(0x48629b);
    private static final int HOUSE_WIDTH = 136, HOUSE_HEIGHT = 90, HOUSE_FRAMES = 4;
    private static final int DOOR_WIDTH = 52, DOOR_HEIGHT = 82, DOOR_FRAMES = 8;

    public static void main(String[] args) throws Exception {
        Files.createDirectories(ASSETS.resolve("scene"));
        stars();
        houses();
        doors();
        lettering();
    }

    private static Color color(int rgb) { return new Color(rgb); }

    private static BufferedImage image(int width, int height) {
        return new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    }

    private static void save(BufferedImage image, String path) throws IOException {
        ImageIO.write(image, "png", ASSETS.resolve(path).toFile());
    }

    private static void rect(Graphics2D g, Color color, int x, int y, int w, int h) {
        g.setColor(color);
        g.fillRect(x, y, w, h);
    }

    private static void polygon(Graphics2D g, Color color, int[] x, int[] y) {
        g.setColor(color);
        g.fillPolygon(x, y, x.length);
    }

    private static void stars() throws IOException {
        var sky = image(320, 180);
        var random = new Random(320180);
        var g = sky.createGraphics();
        for (int i = 0; i < 102; i++) {
            int x = 2 + random.nextInt(316), y = 2 + random.nextInt(176);
            if (i % 13 == 0) {
                rect(g, color(0x56647e), x - 2, y, 5, 1);
                rect(g, color(0x56647e), x, y - 2, 1, 5);
                rect(g, PAPER, x, y, 1, 1);
            } else {
                Color shade = switch (i % 4) {
                    case 0 -> color(0x7d83ab);
                    case 1 -> color(0x88708a);
                    default -> color(0x505268);
                };
                rect(g, shade, x, y, 1, 1);
            }
        }
        g.dispose();
        save(sky, "scene/stars.png");
    }

    private static void houses() throws IOException {
        var sheet = image(HOUSE_WIDTH * HOUSE_FRAMES, HOUSE_HEIGHT);
        for (int frame = 0; frame < HOUSE_FRAMES; frame++) {
            var g = sheet.createGraphics();
            g.translate(frame * HOUSE_WIDTH, 0);
            rect(g, INK, 102, 17, 12, 29);
            rect(g, WALL, 104, 19, 8, 22);
            rect(g, PLUM, 16, 41, 105, 49);
            rect(g, WALL, 20, 46, 95, 42);
            rect(g, INK, 115, 42, 6, 48);
            polygon(g, INK, new int[]{3, 59, 129, 130, 8}, new int[]{47, 21, 41, 48, 53});
            polygon(g, BERRY, new int[]{10, 60, 121, 126, 9}, new int[]{47, 24, 42, 45, 50});
            polygon(g, ROSE, new int[]{17, 59, 100, 61}, new int[]{45, 26, 38, 29});
            rect(g, INK, 55, 55, 25, 35);
            rect(g, PLUM, 58, 58, 19, 32);
            rect(g, GOLD, 71, 75, 2, 2);
            rect(g, INK, 42, 88, 52, 2);
            for (int x : new int[]{26, 88}) {
                rect(g, INK, x, 55, 19, 17);
                rect(g, frame == 2 && x == 88 ? ROSE : GOLD, x + 2, 57, 15, 13);
                rect(g, PAPER, x + 4, 59, 7, 4);
                rect(g, PLUM, x + 9, 57, 2, 13);
                rect(g, PLUM, x + 2, 62, 15, 1);
                rect(g, INK, x - 2, 71, 23, 2);
            }
            for (int puff = 0; puff < 3; puff++) {
                int age = (puff * 4 + frame) % 12;
                rect(g, new Color(187, 156, 180, 155 - age * 9), 106 + age, 14 - age, 3 + age / 4, 2);
            }
            g.dispose();
        }
        save(sheet, "scene/tutorial-house.png");
    }

    private static void doors() throws IOException {
        var sheet = image(DOOR_WIDTH * DOOR_FRAMES, DOOR_HEIGHT);
        for (int frame = 0; frame < DOOR_FRAMES; frame++) {
            var g = sheet.createGraphics();
            g.translate(frame * DOOR_WIDTH, 0);
            rect(g, INK, 0, 13, DOOR_WIDTH, 69);
            rect(g, WALL, 3, 17, 46, 65);
            rect(g, PLUM, 8, 25, 36, 57);
            rect(g, INK, 12, 27, 28, 55);
            rect(g, JADE, 13, 28, 26, 54);
            rect(g, color(0x2c544c), 13, 33, 26, 49);
            polygon(g, JADE, new int[]{14, 20, 35, 38, 38, 14}, new int[]{66, 58, 63, 59, 81, 81});
            int leaf = 26 - Math.max(0, frame - 1) * 4;
            rect(g, BLUE, 13, 28, leaf, 54);
            for (int y = 31; y < 80; y += 7) rect(g, PLUM, 13, y, leaf, 1);
            rect(g, WALL, 13, 28, 2, 54);
            rect(g, GOLD, 11 + leaf, 52, 2, 3);
            rect(g, INK, 15, 5, 22, 16);
            rect(g, frame == 0 ? GOLD : JADE, 17, 7, 18, 12);
            Color signInk = INK;
            rect(g, signInk, 21, 12, 10, 2);
            rect(g, signInk, 27, 10, 2, 6);
            rect(g, signInk, 29, 11, 2, 4);
            g.dispose();
        }
        save(sheet, "scene/tutorial-exit.png");
    }

    private static void lettering() throws Exception {
        var letters = ImageIO.read(ASSETS.resolve("savesLayout.png").toFile());
        var atlas = image(512, 512);
        var g = atlas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
        var dotGothic = Font.createFont(Font.TRUETYPE_FONT, ASSETS.resolve("fonts/DotGothic16-Regular.ttf").toFile());
        var glyphs = new TreeMap<Integer, String>();
        int index = 0;
        for (int top : new int[]{44, 50, 56}) {
            for (int x = 8; x < 60;) {
                if (!column(letters, x, top)) { x++; continue; }
                int left = x;
                while (x < 60 && column(letters, x, top)) x++;
                int ax = index * 16 % 512, ay = index * 16 / 512 * 16;
                for (int y = 0; y < 5; y++) {
                    for (int col = left; col < x; col++) {
                        if ((letters.getRGB(col, top + y) >>> 24) != 0) atlas.setRGB(ax + col - left, ay + y, -1);
                    }
                }
                glyphs.put('A' + index, glyph('A' + index, ax, ay, x - left, 5, 0, 4, x - left + 1));
                glyphs.put('a' + index, glyph('a' + index, ax, ay, x - left, 5, 0, 4, x - left + 1));
                index++;
            }
        }
        if (index != 26) throw new IllegalStateException("Expected 26 painted menu glyphs");
        var characters = new TreeSet<Integer>();
        for (int c = 32; c < 127; c++) characters.add(c);
        ("←→×…ー" + Files.readString(ASSETS.resolve("data/fill-quizzes.tsv"))
            + Files.readString(ASSETS.resolve("data/campaign.json"))).codePoints()
            .filter(c -> c >= 160 && c <= 0xffff).forEach(characters::add);
        for (int c = 0x3041; c <= 0x30fa; c++) {
            if (dotGothic.canDisplay(c)) characters.add(c);
        }
        g.setColor(Color.WHITE);
        for (int c : characters) {
            if (glyphs.containsKey(c)) continue;
            var font = dotGothic.deriveFont(c < 128 ? 7f : 11f);
            var vector = font.createGlyphVector(g.getFontRenderContext(), Character.toString(c));
            var b = vector.getGlyphPixelBounds(0, g.getFontRenderContext(), 0, 0);
            int advance = Math.round(vector.getGlyphMetrics(0).getAdvanceX()) + 1;
            int ax = index * 16 % 512, ay = index * 16 / 512 * 16;
            if (b.width > 16 || b.height > 16 || ay >= 512) throw new IllegalStateException("Glyph outside atlas: " + c);
            g.drawGlyphVector(vector, ax - b.x, ay - b.y);
            glyphs.put(c, glyph(c, ax, ay, b.width, b.height, Math.max(0, b.x), 9 + b.y, advance));
            index++;
        }
        g.dispose();
        save(atlas, "fonts/gameplay.png");
        Files.writeString(ASSETS.resolve("fonts/gameplay.fnt"),
            "info face=\"Inkslayer Gameplay\" size=11 bold=0 italic=0 charset=\"\" unicode=1 stretchH=100 smooth=0 aa=1 padding=0,0,0,0 spacing=1,1\n"
            + "common lineHeight=13 base=9 scaleW=512 scaleH=512 pages=1 packed=0\n"
            + "page id=0 file=\"gameplay.png\"\nchars count=" + glyphs.size() + "\n"
            + String.join("", glyphs.values()));
    }

    private static boolean column(BufferedImage image, int x, int top) {
        for (int y = top; y < top + 5; y++) if (image.getRGB(x, y) >>> 24 != 0) return true;
        return false;
    }

    private static String glyph(int c, int x, int y, int w, int h, int ox, int oy, int advance) {
        return String.format(Locale.ROOT, "char id=%d x=%d y=%d width=%d height=%d xoffset=%d yoffset=%d xadvance=%d page=0 chnl=15\n",
            c, x, y, w, h, ox, oy, advance);
    }
}

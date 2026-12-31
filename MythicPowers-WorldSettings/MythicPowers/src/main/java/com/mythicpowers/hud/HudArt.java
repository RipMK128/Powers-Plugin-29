package com.mythicpowers.hud;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Draws the pictures of the menus (2.7.0) and of the skill bar beside the hotbar (4.2.0), pixel by pixel, when the server starts. HudFont
 * puts them into the resource pack as a font: every sheet is a grid of cells of one size, and every cell is a letter.
 * <p>
 * What a power colours itself (borders, marks, letters) is white and grey here: the game multiplies it with the colour of the
 * text. A cell's last column always has a pixel in it that nobody can see, so that every letter is as wide as its cell.
 */
final class HudArt {

    private HudArt() {}

    /** A sheet of cells. cell() is the next empty one. */
    static final class Sheet {
        final int w;
        final int h;
        final int cols;
        final int rows;
        final int[] pixels;
        private int next;

        Sheet(int w, int h, int cols, int rows) {
            this.w = w;
            this.h = h;
            this.cols = cols;
            this.rows = rows;
            pixels = new int[w * cols * h * rows];
        }

        Cell cell() {
            int i = next++;
            return new Cell(this, i % cols * w, i / cols * h);
        }
    }

    /** One picture of a sheet. Colours are 0xAARRGGBB. */
    record Cell(Sheet sheet, int x0, int y0) {

        private int at(int x, int y) {
            return (y0 + y) * sheet.w * sheet.cols + x0 + x;
        }

        private boolean in(int x, int y) {
            return x >= 0 && y >= 0 && x < sheet.w && y < sheet.h;
        }

        void set(int x, int y, int colour) {
            if (in(x, y)) sheet.pixels[at(x, y)] = colour;
        }

        int get(int x, int y) {
            return in(x, y) ? sheet.pixels[at(x, y)] : 0;
        }

        /** On top of what is there already. */
        void over(int x, int y, int colour) {
            int below = get(x, y);
            double a = (colour >>> 24) / 255.0;
            double b = (below >>> 24) / 255.0 * (1 - a);
            if (a + b <= 0) return;
            int out = 0;
            for (int s = 16; s >= 0; s -= 8) out |= (int) Math.round(((colour >> s & 255) * a + (below >> s & 255) * b) / (a + b)) << s;
            set(x, y, (int) Math.round((a + b) * 255) << 24 | out);
        }

        /** The same colour wherever the rows have a #. */
        void rows(int x, int y, int colour, String... rows) {
            for (int j = 0; j < rows.length; j++) {
                for (int i = 0; i < rows[j].length(); i++) if (rows[j].charAt(i) == '#') set(x + i, y + j, colour);
            }
        }

        /** The same in white with a dark edge around it, so that it can be read on anything. */
        void outlined(int x, int y, String... rows) {
            for (int j = 0; j < rows.length; j++) {
                for (int i = 0; i < rows[j].length(); i++) {
                    if (rows[j].charAt(i) != '#') continue;
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dx = -1; dx <= 1; dx++) {
                            if (get(x + i + dx, y + j + dy) == 0) set(x + i + dx, y + j + dy, argb(dx != 0 && dy != 0 ? 150 : 225, 0x08050D));
                        }
                    }
                }
            }
            for (int j = 0; j < rows.length; j++) {
                int grey = Math.max(170, 255 - 14 * j);
                for (int i = 0; i < rows[j].length(); i++) if (rows[j].charAt(i) == '#') set(x + i, y + j, argb(255, grey * 0x010101));
            }
        }

        /** Makes the letter as wide as its cell. */
        void full() {
            if (get(sheet.w - 1, 0) == 0) set(sheet.w - 1, 0, argb(1, 0));
        }
    }

    private static int argb(int alpha, int rgb) {
        return alpha << 24 | rgb & 0xFFFFFF;
    }

    private static int mix(int a, int b, double f) {
        int out = 0;
        for (int s = 16; s >= 0; s -= 8) out |= (int) Math.round((a >> s & 255) + ((b >> s & 255) - (a >> s & 255)) * f) << s;
        return out;
    }

    /** True inside a rectangle with its corners cut off. */
    private static boolean inside(int x, int y, int w, int h, int cut) {
        int dx = Math.min(x, w - 1 - x);
        int dy = Math.min(y, h - 1 - y);
        return dx >= 0 && dy >= 0 && dx + dy >= cut;
    }

    /** How much of a pixel is inside a circle (1 = all of it): smooth at the edge. */
    private static double disc(double x, double y, double centre, double radius) {
        return Math.max(0, Math.min(1, radius - StrictMath.hypot(x - centre, y - centre) + 0.5));
    }

    // ------------------------------------------------------------------ the menus

    /** meter: a thin bar in 18 steps: the kills on a locked card. */
    static Sheet meter() {
        Sheet s = new Sheet(18, 7, 4, 5);
        for (int k = 0; k <= 18; k++) {
            Cell c = s.cell();
            for (int i = 0; i < 18; i++) {
                c.set(i, 0, argb(210, 0x07050B));
                c.set(i, 1, i < k ? argb(255, 0xFFFFFF) : argb(210, 0x2C2638));
                c.set(i, 2, i < k ? argb(255, 0xB4B4B4) : argb(210, 0x1C1826));
                c.set(i, 3, argb(210, 0x07050B));
            }
        }
        return filled(s);
    }

    private static Sheet filled(Sheet s) {
        for (int i = 0; i < s.next; i++) new Cell(s, i % s.cols * s.w, i / s.cols * s.h).full();
        return s;
    }

    /** As big as a menu of six rows (MenuLook). */
    private static final int MENU_W = 176, MENU_H = 222;

    /** menu: a dark panel, a stage for the buttons with a place for every one of them, and the places of the player's own things. */
    static Sheet menu() {
        Sheet s = new Sheet(MENU_W, MENU_H, 1, 1);
        Cell c = s.cell();
        for (int y = 0; y < MENU_H; y++) {
            double down = y / (MENU_H - 1.0);
            for (int x = 0; x < MENU_W; x++) {
                if (!inside(x, y, MENU_W, MENU_H, 3)) continue;
                int colour = !inside(x - 1, y - 1, MENU_W - 2, MENU_H - 2, 2) ? 0x08060D
                        : inside(x - 2, y - 2, MENU_W - 4, MENU_H - 4, 1) ? mix(0x2C2442, 0x17111F, down)
                        : y < 4 || x < 3 ? mix(0x5B5080, 0x3A3154, down) : 0x100B18;
                c.set(x, y, argb(255, colour));
            }
        }
        well(c, 6, 16, 164, 110, 0x130E1D);
        for (int y = 17; y < 125; y++) {
            for (int x = 7; x < 169; x++) {
                c.set(x, y, argb(255, mix(0x282041, 0x130E1D, Math.min(1, StrictMath.hypot((x - 87.5) / 95, (y - 70.5) / 70)))));
            }
        }
        for (int slot = 0; slot < 54; slot++) {
            int x0 = 8 + slot % 9 * 18, y0 = 18 + slot / 9 * 18;
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    if (!inside(x, y, 16, 16, 1)) continue;
                    boolean top = y == 0 || x == 0, low = y == 15 || x == 15;
                    int was = c.get(x0 + x, y0 + y);
                    c.set(x0 + x, y0 + y, argb(255, mix(was & 0xFFFFFF, top ? 0x07050B : low ? 0x6A5F8C : 0x0B0812, top ? 0.42 : low ? 0.2 : 0.26)));
                }
            }
        }
        for (int slot = 0; slot < 36; slot++) well(c, 7 + slot % 9 * 18, slot < 27 ? 139 + slot / 9 * 18 : 197, 18, 18, 0x110C19);
        return filled(s);
    }

    // ------------------------------------------------------------------ the /power screen (2.8.0, MenuLook.power)

    /** Where the three ability cards are on it (the middle one's buttons are in the fifth column), and how big they are. */
    static final int CARD_W = 52, CARD_H = 60, CARD_Y = 46;
    static final int[] CARD_X = {8, 62, 116};
    /** The place for an ability's icon on its card. */
    private static final int PIT_X = 15, PIT_Y = 5, PIT = 22;

    /** stage: like menu, but the buttons are on a stage: a ring for the orb, a place on both sides of it, and a row at the bottom. */
    static Sheet stage() {
        Sheet s = new Sheet(MENU_W, MENU_H, 1, 1);
        Cell c = s.cell();
        int[] plain = menu().pixels;
        for (int y = 0; y < MENU_H; y++) for (int x = 0; x < MENU_W; x++) c.set(x, y, plain[y * MENU_W + x]);
        java.util.Random dust = new java.util.Random(28);
        for (int y = 17; y < 125; y++) {
            for (int x = 7; x < 169; x++) {
                double light = Math.max(0, 1 - StrictMath.hypot((x - 87.5) / 62, (y - 30) / 50)), far = Math.min(1, StrictMath.hypot((x - 87.5) / 95, (y - 58) / 82));
                c.set(x, y, argb(255, mix(mix(0x241B3D, 0x0C0913, far), 0x3A2C62, light * 0.55)));
            }
        }
        for (int i = 0; i < 70; i++) {
            int x = 8 + dust.nextInt(160), y = 18 + dust.nextInt(88);
            c.set(x, y, argb(255, mix(c.get(x, y) & 0xFFFFFF, 0xD8C8FF, 0.12 + 0.3 * dust.nextDouble() * dust.nextDouble())));
        }
        // the ring for the orb
        for (int y = 17; y < 37; y++) {
            for (int x = 70; x < 106; x++) {
                double r = StrictMath.hypot(x - 87.5, y - 25.5);
                if (r < 12.6) c.set(x, y, argb(255, r < 10.4 ? mix(0x3B2D63, 0x120D1E, r / 10.4) : r < 11.5 ? 0x07050B : 0x4D4270));
            }
        }
        for (int col = 0; col < 9; col++) well(c, 7 + col * 18, 107, 18, 18, 0x120D1C);
        return filled(s);
    }

    /** place: where a button is next to the orb. */
    static Sheet place() {
        Sheet s = new Sheet(18, 18, 1, 1);
        well(s.cell(), 0, 0, 18, 18, 0x120D1C);
        return s;
    }

    /** cards: 0 the body of an ability's card, 1 its lines, 2 an ultimate's lines, 3 the chains across a locked one. */
    static Sheet cards() {
        Sheet s = new Sheet(CARD_W, CARD_H, 4, 1);
        Cell body = s.cell();
        for (int y = 0; y < CARD_H; y++) {
            for (int x = 0; x < CARD_W; x++) {
                if (!inside(x, y, CARD_W, CARD_H, 3)) continue;
                int px = x - PIT_X, py = y - PIT_Y;
                boolean pit = inside(px, py, PIT, PIT, 3);
                double glow = Math.max(0, 1 - StrictMath.hypot(px - 10.5, py - 10.5) / 13);
                boolean top = y == 0 || x == 0 && y < CARD_H - 3, low = y == CARD_H - 1 || x == CARD_W - 1;
                int colour = pit ? mix(0x0B0812, 0x3A2E58, glow * glow) : top ? 0x5A4C82 : low ? 0x0A0710 : mix(0x2A2045, 0x130E1E, y / (CARD_H - 1.0));
                body.set(x, y, argb(pit ? 255 : 236, colour));
            }
        }
        for (int kind = 1; kind <= 2; kind++) {
            Cell c = s.cell();
            boolean ultimate = kind == 2;
            for (int y = 0; y < CARD_H; y++) {
                for (int x = 0; x < CARD_W; x++) {
                    boolean edge = inside(x, y, CARD_W, CARD_H, 3) && !inside(x - 1, y - 1, CARD_W - 2, CARD_H - 2, 2);
                    boolean second = ultimate && inside(x - 2, y - 2, CARD_W - 4, CARD_H - 4, 2) && !inside(x - 3, y - 3, CARD_W - 6, CARD_H - 6, 1) && (y < 12 || y > CARD_H - 13);
                    int px = x - PIT_X, py = y - PIT_Y;
                    boolean ring = inside(px, py, PIT, PIT, 3) && !inside(px - 1, py - 1, PIT - 2, PIT - 2, 2);
                    double down = y / (CARD_H - 1.0);
                    if (edge) c.set(x, y, argb((int) (255 - 120 * down), 0xFFFFFF));
                    else if (second) c.set(x, y, argb(110, 0xFFFFFF));
                    else if (ring) c.set(x, y, argb(ultimate ? 235 : 170, 0xFFFFFF));
                }
            }
            // light in the corners, and a jewel on top of an ultimate
            for (int k = 0; k < 7; k++) {
                int a = 220 - 26 * k;
                c.over(2 + k, 1, argb(a, 0xFFFFFF));
                c.over(CARD_W - 3 - k, 1, argb(a, 0xFFFFFF));
                c.over(1, 2 + k, argb(a, 0xFFFFFF));
                c.over(CARD_W - 2, 2 + k, argb(a, 0xFFFFFF));
            }
            if (ultimate) c.rows(CARD_W / 2 - 4, 0, argb(255, 0xFFFFFF), "...##...", "..####..", ".######.", "..####..", "...##...");
        }
        Cell chains = s.cell();
        for (int way = 0; way < 2; way++) {
            for (int i = 0; i < 9; i++) {
                // links, one flat and one on its edge, by turns; they cross behind the icon, above the name
                int x = Math.min(CARD_W - 7, 1 + i * 6), y = 14 + (way == 0 ? 1 : -1) * (i * 5 / 2 - 10);
                boolean flat = i % 2 == 0;
                String[] link = flat ? new String[]{".####.", "##..##", "##..##", ".####."} : new String[]{"......", "######", "######", "......"};
                for (int ry = 0; ry < 4; ry++) {
                    for (int rx = 0; rx < 6; rx++) {
                        if (link[ry].charAt(rx) != '#') continue;
                        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (chains.get(x + rx + d[0], y + ry + d[1]) == 0) chains.set(x + rx + d[0], y + ry + d[1], argb(200, 0x07050B));
                    }
                }
                for (int ry = 0; ry < 4; ry++) for (int rx = 0; rx < 6; rx++) if (link[ry].charAt(rx) == '#') chains.set(x + rx, y + ry, argb(255, ry == 0 || ry == 1 && !flat ? 0xD5CFE6 : ry == 3 ? 0x6F6787 : 0x9C94B4));
            }
        }
        return filled(s);
    }

    /** menu_lines: the lines of a menu in its own colour: around it with thicker corners, and under the title and the buttons. */
    static Sheet menuLines() {
        Sheet s = new Sheet(MENU_W, MENU_H, 1, 1);
        Cell c = s.cell();
        for (int y = 0; y < MENU_H; y++) {
            for (int x = 0; x < MENU_W; x++) {
                if (inside(x - 1, y - 1, MENU_W - 2, MENU_H - 2, 2) && !inside(x - 2, y - 2, MENU_W - 4, MENU_H - 4, 1)) {
                    c.set(x, y, argb((int) (235 - 150 * (y / (MENU_H - 1.0))), 0xFFFFFF));
                }
            }
        }
        for (int k = 0; k < 11; k++) {
            for (int corner = 0; corner < 4; corner++) {
                boolean right = corner % 2 == 1, down = corner > 1;
                int colour = argb((int) (230 * (1 - k / 13.0)) * (down ? 3 : 4) / 4, 0xFFFFFF);
                c.over(right ? MENU_W - 4 - k : 3 + k, down ? MENU_H - 3 : 2, colour);
                c.over(right ? MENU_W - 3 : 2, down ? MENU_H - 4 - k : 3 + k, colour);
            }
        }
        for (int x = 7; x < 169; x++) {
            double f = Math.max(0, 1 - Math.abs(x - 87.5) / 81);
            int title = (int) (200 * StrictMath.pow(f, 0.6)), low = (int) (110 * StrictMath.pow(f, 0.8));
            if (title >= 28) c.set(x, 15, argb(title, 0xFFFFFF));
            if (low >= 28) c.set(x, 126, argb(low, 0xFFFFFF));
        }
        return filled(s);
    }

    /** A place that is lower than what is around it. */
    private static void well(Cell c, int x0, int y0, int w, int h, int fill) {
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                boolean top = y == 0 || x == 0, low = y == h - 1 || x == w - 1;
                c.set(x0 + x, y0 + y, argb(255, top && low ? 0x1C1628 : top ? 0x07050B : low ? 0x443A60 : fill));
            }
        }
    }

    // ------------------------------------------------------------------ the skill bar beside the hotbar (SkillHud), four times as fine as the game's own pixels (4.3.0)
    // (the tiles themselves and the orbs are painted while the jar is built: the script "hud" in sounds/orbs.html. This is what lies under and over them)

    /** So many pixels of these pictures are one of the game's. All that follows is measured in the game's. */
    static final int S = 4;
    /** How big a tile, the tile of an ultimate and an orb are, and how wide the frame around a tile's field is. */
    static final int TILE = 24, ULT = 30, FACE = 28;
    private static final double TILE_RIM = 2.1, ULT_RIM = 3;
    /** The dial with everything on it, where its middle is, and the ring of light in it. */
    static final int DIAL_W = 40, DIAL_H = 46, DIAL_X = 20, DIAL_Y = 27, RING = 30;
    /** So many heights the energy in a tile can have, so many pictures its waves, and so many steps the ring of the dial. */
    static final int LEVELS = 20, WAVES = 6, STEPS = 36;
    private static final int NIGHT = 0x07050D;

    /** How far a point is from the edge of a shape (below 0 = inside of it), and what colour (0xAARRGGBB) it has there. */
    private interface Shape { double at(double x, double y); }
    private interface Ink { int at(double x, double y, double d); }

    private static double clamp(double v) { return v < 0 ? 0 : v > 1 ? 1 : v; }

    /** 0 below a, 1 over b, and soft in between. */
    private static double rise(double a, double b, double v) { double k = clamp((v - a) / (b - a)); return k * k * (3 - 2 * k); }

    private static double sin(double turns) { return StrictMath.sin(turns * 2 * Math.PI); }

    private static int solid(double alpha, int rgb) { return argb((int) Math.round(255 * clamp(alpha)), rgb); }

    private static int light(double alpha) {
        // (in steps nobody sees: that packs a lot better)
        int a = (int) Math.round(63 * clamp(alpha));
        return a == 0 ? 0 : argb(Math.min(255, a * 4 + 3), 0xFFFFFF);
    }

    /** Paints a shape: smooth at its edge, on top of what is there. */
    private static void paint(Cell c, Shape shape, Ink ink) {
        for (int y = 0; y < c.sheet.h; y++) for (int x = 0; x < c.sheet.w; x++) {
            double X = (x + 0.5) / S, Y = (y + 0.5) / S, d = shape.at(X, Y), cover = clamp(0.5 - d * S);
            if (cover <= 0) continue;
            int colour = ink.at(X, Y, d);
            if (colour >>> 24 != 0) c.over(x, y, argb((int) Math.round((colour >>> 24) * cover), colour));
        }
    }

    /** Light without any edge: how much of it every point has. */
    private static void glow(Cell c, Shape much) {
        for (int y = 0; y < c.sheet.h; y++) for (int x = 0; x < c.sheet.w; x++) {
            int l = light(much.at((x + 0.5) / S, (y + 0.5) / S));
            if (l != 0) c.set(x, y, l);
        }
    }

    // ---- shapes

    private static Shape spot(double cx, double cy, double r) { return (x, y) -> StrictMath.hypot(x - cx, y - cy) - r; }

    private static Shape hoop(double cx, double cy, double r, double w) { return (x, y) -> Math.abs(StrictMath.hypot(x - cx, y - cy) - r) - w / 2; }

    /** A box with round corners: its middle, and from there to its sides. */
    private static Shape pill(double cx, double cy, double w, double h, double r) {
        return (x, y) -> {
            double a = Math.abs(x - cx) - w + r, b = Math.abs(y - cy) - h + r;
            return StrictMath.hypot(Math.max(a, 0), Math.max(b, 0)) + Math.min(Math.max(a, b), 0) - r;
        };
    }

    /** A line with round ends that gets thinner (or not). */
    private static Shape rod(double x0, double y0, double x1, double y1, double w0, double w1) {
        double dx = x1 - x0, dy = y1 - y0, l = Math.max(1e-9, dx * dx + dy * dy);
        return (x, y) -> {
            double k = clamp(((x - x0) * dx + (y - y0) * dy) / l);
            return StrictMath.hypot(x - x0 - dx * k, y - y0 - dy * k) - (w0 + (w1 - w0) * k) / 2;
        };
    }

    /** A line along points (x, y, how wide it is there). */
    private static Shape path(double... p) {
        Shape[] all = new Shape[p.length / 3 - 1];
        for (int i = 0; i < all.length; i++) all[i] = rod(p[i * 3], p[i * 3 + 1], p[i * 3 + 3], p[i * 3 + 4], p[i * 3 + 2], p[i * 3 + 5]);
        return some(all);
    }

    private static Shape poly(double... p) {
        int n = p.length / 2;
        return (x, y) -> {
            double d = 1e9;
            boolean in = false;
            for (int i = 0, j = n - 1; i < n; j = i++) {
                double ax = p[i * 2], ay = p[i * 2 + 1], bx = p[j * 2], by = p[j * 2 + 1], dx = bx - ax, dy = by - ay, k = clamp(((x - ax) * dx + (y - ay) * dy) / Math.max(1e-9, dx * dx + dy * dy));
                d = Math.min(d, StrictMath.hypot(x - ax - dx * k, y - ay - dy * k));
                if (ay > y != by > y && x < (bx - ax) * (y - ay) / (by - ay) + ax) in = !in;
            }
            return in ? -d : d;
        };
    }

    private static Shape some(Shape... s) {
        return (x, y) -> {
            double d = 1e9;
            for (Shape one : s) d = Math.min(d, one.at(x, y));
            return d;
        };
    }

    private static Shape less(Shape s, Shape hole) { return (x, y) -> Math.max(s.at(x, y), -hole.at(x, y)); }

    private static Shape at(double dx, double dy, Shape s) { return (x, y) -> s.at(x - dx, y - dy); }

    /** The same left and right of 0. */
    private static Shape twin(Shape s) { return (x, y) -> s.at(Math.abs(x), y); }

    private static Shape grown(double by, Shape s) { return (x, y) -> s.at(x, y) - by; }

    /** Turned around 0 by a part of a whole turn. */
    private static Shape spin(double turns, Shape s) {
        double c = StrictMath.cos(turns * 2 * Math.PI), k = StrictMath.sin(turns * 2 * Math.PI);
        return (x, y) -> s.at(x * c + y * k, y * c - x * k);
    }

    /** A tile: a square with its corners cut off, like in orbs.html. */
    private static Shape tile(int size) {
        double m = size / 2.0, h = m - 0.25, cut = size == ULT ? 6 : 4;
        return (x, y) -> {
            double a = Math.abs(x - m), b = Math.abs(y - m);
            return Math.max(Math.max(a, b) - h, (a + b - 2 * h + cut) * 0.70710678);
        };
    }

    /** The field in its frame. */
    private static Shape field(int size) { return grown(-(size == ULT ? ULT_RIM : TILE_RIM), tile(size)); }

    /** What the rows of a letter show, as if it was written with a round pen: k pixels for each of its points. */
    private static Shape pen(double x0, double y0, double k, double wide, String... rows) {
        java.util.List<Shape> all = new java.util.ArrayList<>();
        for (int j = 0; j < rows.length; j++) for (int i = 0; i < rows[j].length(); i++) {
            if (!full(rows, i, j)) continue;
            double x = x0 + (i + 0.5) * k, y = y0 + (j + 0.5) * k;
            boolean right = full(rows, i + 1, j), down = full(rows, i, j + 1);
            all.add(spot(x, y, wide / 2));
            if (right) all.add(rod(x, y, x + k, y, wide, wide));
            if (down) all.add(rod(x, y, x, y + k, wide, wide));
            if (right && down && full(rows, i + 1, j + 1)) all.add(pill(x + k / 2, y + k / 2, k / 2, k / 2, 0));
            if (!right && !down && full(rows, i + 1, j + 1)) all.add(rod(x, y, x + k, y + k, wide, wide));
            if (!down && !full(rows, i - 1, j) && full(rows, i - 1, j + 1)) all.add(rod(x, y, x - k, y + k, wide, wide));
        }
        return some(all.toArray(new Shape[0]));
    }

    private static boolean full(String[] rows, int x, int y) { return y >= 0 && y < rows.length && x >= 0 && x < rows[y].length() && rows[y].charAt(x) == '#'; }

    // ---- what they are made of

    /** Metal with a round edge that catches the light from the upper left: bright, plain and dark. */
    private static Ink metal(Shape s, double edge, int hi, int plain, int dark) {
        return (x, y, d) -> {
            double h = 0.1, nx = s.at(x + h, y) - s.at(x - h, y), ny = s.at(x, y + h) - s.at(x, y - h), l = Math.max(1e-9, StrictMath.hypot(nx, ny)), slope = 1 - clamp(-d / edge);
            double sun = -(0.55 * nx + 0.835 * ny) / l * slope;
            int c = sun > 0 ? mix(plain, hi, clamp(sun * 1.15)) : mix(plain, dark, clamp(0.12 - sun * 1.1));
            return argb(255, d > -0.3 ? mix(c, NIGHT, clamp((d + 0.3) * 5) * 0.85) : c);
        };
    }

    private static void metal(Cell c, Shape s, double edge, int hi, int plain, int dark) {
        paint(c, grown(0.55, s), (x, y, d) -> solid(0.92, NIGHT));
        paint(c, s, metal(s, edge, hi, plain, dark));
    }

    /** A stone with light in it. */
    private static void gem(Cell c, Shape s, double cx, double cy, double size, int colour) {
        paint(c, grown(0.5, s), (x, y, d) -> solid(0.95, NIGHT));
        paint(c, s, (x, y, d) -> {
            double k = ((x - cx) * 0.55 + (y - cy) * 0.835) / size;
            int body = k < 0 ? mix(colour, 0xFFFFFF, clamp(-k * 1.1)) : mix(colour, 0x0A0612, clamp(k * 0.7));
            return argb(255, mix(body, 0xFFFFFF, 0.75 * clamp(1 - StrictMath.hypot(x - cx + size * 0.35, y - cy + size * 0.42) / (size * 0.42))));
        });
    }

    // ---- under the tiles

    /** plate: what the tiles are fastened to, in two halves (a letter can't be wider than 64). */
    static final int PLATE = 50, PLATE_H = 24;

    static Sheet plate() {
        Sheet s = new Sheet(PLATE * S, PLATE_H * S, 2, 1);
        for (int half = 0; half < 2; half++) {
            int left = half * PLATE;
            Shape all = (x, y) -> {
                double X = x + left, a = Math.max(X - 99.4, Math.abs(y - 12) - 11), b = (X - 99.4 + Math.abs(y - 12) - 11 + 6) * 0.70710678;
                return Math.max(a, b);
            };
            Cell c = s.cell();
            paint(c, all, (x, y, d) -> {
                double e = -d, down = y / PLATE_H;
                int body = mix(0x2A2242, 0x0C0813, clamp(down * 1.15));
                if (e < 0.5) return solid(0.95, NIGHT);
                if (e < 1.3) return solid(0.96, y < 4 ? 0x7A6BA6 : y > 20 ? 0x1C1530 : 0x3A3058);
                if (e < 1.8) return solid(0.94, 0x0C0814);
                return solid(0.9, mix(body, 0x6E5DA0, 0.18 * clamp(1 - Math.abs(y - 4) / 3)));
            });
            // (a dead straight line would run through behind the halos: it fades away under the dial)
            if (half == 0) for (int y = 0; y < s.h; y++) for (int x = 0; x < 8; x++) c.set(x, y, 0);
        }
        return filled(s);
    }

    /** dial: 0 to 5 the ring around the orb, made of what its rarity is worth, 6 the glass behind the orb, 7 the light in it, 8 what shines on the glass, 9 a light around the dial. */
    static final int GLASS = 6, GLASS_LIGHT = 7, GLOSS = 8, AURA = 9;

    static Sheet dial() {
        Sheet s = new Sheet(DIAL_W * S, DIAL_H * S, 5, 2);
        int[][] metals = {{0xF2F5FA, 0x9BA5B6, 0x353B4A}, {0xE2F5FF, 0x4C9CEB, 0x123064}, {0xF8E6FF, 0xA85DF2, 0x371069}, {0xFFF9D6, 0xFFC440, 0x7C420A}, {0xFFDCE2, 0xEE2F55, 0x4F071B}, {0xCDB0FF, 0x37206B, 0x07030F}};
        for (int kind = 0; kind < 6; kind++) {
            Cell c = s.cell();
            int hi = metals[kind][0], plain = metals[kind][1], dark = metals[kind][2];
            // ---- what is behind the ring
            switch (kind) {
                case 1 -> { for (int k = 0; k < 4; k++) metal(c, at(DIAL_X, DIAL_Y, spin(0.125 + k * 0.25, poly(-2.6, -15.5, 0, -20, 2.6, -15.5))), 1.1, hi, plain, dark); }
                case 2 -> {
                    double[][] shards = {{6.6, -14, 9.6, -22.5, 2.6}, {12.4, -10, 17.4, -15.6, 2.1}, {0, -15, 0, -26, 3.4}};
                    for (double[] q : shards) for (int side : q[0] == 0 ? new int[]{1} : new int[]{-1, 1}) {
                        double bx = q[0] * side, tx = q[2] * side, l = StrictMath.hypot(tx - bx, q[3] - q[1]), ux = (tx - bx) / l, uy = (q[3] - q[1]) / l, w = q[4];
                        Shape whole = at(DIAL_X, DIAL_Y, poly(bx - uy * w, q[1] + ux * w, bx + ux * l * 0.62 - uy * w, q[1] + uy * l * 0.62 + ux * w, tx, q[3], bx + ux * l * 0.62 + uy * w, q[1] + uy * l * 0.62 - ux * w, bx + uy * w, q[1] - ux * w));
                        paint(c, grown(0.55, whole), (x, y, d) -> solid(0.95, NIGHT));
                        paint(c, whole, (x, y, d) -> {
                            double across = (x - DIAL_X - bx) * -uy + (y - DIAL_Y - q[1]) * ux, up = clamp(((x - DIAL_X - bx) * ux + (y - DIAL_Y - q[1]) * uy) / l);
                            int face = across * side * (side > 0 ? 1 : -1) < -w * 0.2 ? mix(0xD9A2FF, 0xFFFFFF, up * 0.75) : across < w * 0.35 ? mix(0x9A4DEB, 0xE3B8FF, up * 0.8) : mix(0x4B1789, 0x9A55E0, up);
                            return argb(255, d > -0.28 ? mix(face, 0xFFFFFF, 0.45) : face);
                        });
                    }
                }
                case 3 -> {
                    // wings of three feathers, and a crown
                    for (int side : new int[]{-1, 1}) for (int f = 0; f < 3; f++) {
                        double y0 = -11 + f * 4.2, x1 = 18.9 - f * 0.4;
                        metal(c, at(DIAL_X, DIAL_Y, twin(path(12.5, y0 + 2, 3.2, x1 - 2, y0 - 2.4 + f * 0.4, 2.6, x1, y0 - 7.4 + f * 1.6, 0.4))), 1.2, hi, plain, dark);
                    }
                    metal(c, at(DIAL_X, DIAL_Y, poly(-7.4, -14, -9.4, -21.4, -4.9, -18.2, 0, -25.4, 4.9, -18.2, 9.4, -21.4, 7.4, -14)), 1.3, hi, plain, dark);
                    for (double[] q : new double[][]{{-9.4, -21.6, 1.1}, {0, -25, 1.3}, {9.4, -21.6, 1.1}}) metal(c, at(DIAL_X, DIAL_Y, spot(q[0], q[1], q[2])), 1, 0xFFFFFF, 0xFFE27A, 0xB06A12);
                }
                case 4 -> {
                    metal(c, at(DIAL_X, DIAL_Y, twin(path(7.4, -13.6, 5.2, 12.4, -16.6, 4.2, 15.6, -20.2, 2.9, 15.4, -26, 0.3))), 1.7, 0xFFC9B8, 0x8E1230, 0x1D030B);
                    metal(c, at(DIAL_X, DIAL_Y, twin(poly(14.4, -8, 19.6, -11.4, 16.6, -4))), 1, hi, plain, dark);
                    metal(c, at(DIAL_X, DIAL_Y, twin(poly(14.8, 5, 19.4, 8.6, 13.6, 9.6))), 1, hi, plain, dark);
                }
                case 5 -> {
                    // a dark moon that carries a star, and splinters that float around it
                    metal(c, at(DIAL_X, DIAL_Y, less(spot(0, -15.6, 10.2), spot(0, -20.4, 9.7))), 1.2, 0xEBDDFF, 0x5B34B0, 0x0C0518);
                    Shape star = at(DIAL_X, DIAL_Y, poly(0, -26.4, 1.05, -22.2, 4.4, -21, 1.05, -19.8, 0, -15.6, -1.05, -19.8, -4.4, -21, -1.05, -22.2));
                    glowOver(c, DIAL_X, DIAL_Y - 21, 6.5, 0xB98CFF, 0.75);
                    paint(c, star, (x, y, d) -> argb(255, mix(0xFFFFFF, 0xC9A2FF, clamp(StrictMath.hypot(x - DIAL_X, y - DIAL_Y + 21) / 4.6))));
                    for (double[] q : new double[][]{{-17.6, -10.4, 0.06}, {17.8, -9.4, -0.09}, {-18.2, 7.4, -0.14}, {17.8, 9, 0.12}}) metal(c, at(DIAL_X + q[0], DIAL_Y + q[1], spin(q[2], poly(0, -2.7, 1.3, 0, 0, 2.7, -1.3, 0))), 0.9, 0xF0E4FF, 0x7A4BD8, 0x1A0A38);
                }
                default -> { }
            }
            // ---- the ring, and the groove for the light
            Shape ring = hoop(DIAL_X, DIAL_Y, 15.45, 3.1), low = hoop(DIAL_X, DIAL_Y, 13, 2);
            paint(c, spot(DIAL_X, DIAL_Y, 17.5), (x, y, d) -> solid(0.95, NIGHT));
            paint(c, ring, metal(ring, 1.55, hi, plain, dark));
            paint(c, low, (x, y, d) -> argb(255, mix(0x05030A, 0x2A2140, clamp((y - DIAL_Y) / 40 + 0.1))));
            // ---- what is fastened on it
            switch (kind) {
                case 0 -> { for (int k = 0; k < 4; k++) metal(c, at(DIAL_X, DIAL_Y, spin(k * 0.25 + 0.125, spot(0, -15.45, 1.15))), 1, 0xFFFFFF, 0xC3CBD8, 0x4A5162); }
                case 1 -> { for (int k = 0; k < 4; k++) if (k != 2) gem(c, at(DIAL_X, DIAL_Y, spin(k * 0.25, poly(0, -18.4, 1.7, -15.6, 0, -12.8, -1.7, -15.6))), DIAL_X + (k == 1 ? 15.6 : k == 3 ? -15.6 : 0), DIAL_Y - (k == 0 ? 15.6 : 0), 2.6, 0x3FB4FF); }
                case 2 -> { for (int k = 0; k < 6; k++) metal(c, at(DIAL_X, DIAL_Y, spin((k + 0.5) / 6, poly(-1.7, -14.2, 0, -16.9, 1.7, -14.2))), 0.9, 0xFFF0FF, 0xD9A2FF, 0x5A2494); }
                case 3 -> {
                    gem(c, at(DIAL_X, DIAL_Y, poly(0, -19.6, 2.5, -16.6, 0, -13.4, -2.5, -16.6)), DIAL_X, DIAL_Y - 16.5, 3, 0xFF3B4E);
                    for (int side : new int[]{-1, 1}) gem(c, spot(DIAL_X + side * 15.45, DIAL_Y + 1, 1.35), DIAL_X + side * 15.45, DIAL_Y + 1, 1.5, 0xFF9A3D);
                }
                case 4 -> {
                    gem(c, at(DIAL_X, DIAL_Y, poly(-4.4, -15.8, 0, -19.4, 4.4, -15.8, 0, -13)), DIAL_X, DIAL_Y - 16, 3.6, 0xFF2348);
                    paint(c, at(DIAL_X, DIAL_Y, poly(0, -18.4, 0.75, -16, 0, -13.7, -0.75, -16)), (x, y, d) -> argb(255, 0x1A0208));
                }
                case 5 -> {
                    // light comes out of the cracks in it
                    java.util.Random r = new java.util.Random(5);
                    for (int k = 0; k < 9; k++) {
                        double a = (k + r.nextDouble() * 0.5) / 9 * 2 * Math.PI, b = a + 0.1 + r.nextDouble() * 0.12, e = b + 0.1 - r.nextDouble() * 0.2;
                        Shape crack = at(DIAL_X, DIAL_Y, path(StrictMath.cos(a) * 14, StrictMath.sin(a) * 14, 0.9, StrictMath.cos(b) * 15.4, StrictMath.sin(b) * 15.4, 0.6, StrictMath.cos(e) * 16.8, StrictMath.sin(e) * 16.8, 0.2));
                        paint(c, grown(0.7, crack), (x, y, d) -> solid(0.4 * clamp(-d / 0.7), 0xA66BFF));
                        paint(c, crack, (x, y, d) -> argb(255, 0xF1E2FF));
                    }
                }
                default -> { }
            }
        }
        // ---- the glass
        paint(s.cell(), spot(DIAL_X, DIAL_Y, 12.7), (x, y, d) -> argb(255, mix(0x1B1430, 0x040208, clamp(StrictMath.hypot(x - DIAL_X, y - DIAL_Y + 1) / 13))));
        glow(s.cell(), (x, y) -> {
            double r = StrictMath.hypot(x - DIAL_X, y - DIAL_Y);
            return r > 12.8 ? 0 : 0.62 * clamp(1 - StrictMath.hypot(x - DIAL_X, (y - DIAL_Y - 5) * 1.1) / 13) + 0.5 * StrictMath.pow(r / 12.8, 6);
        });
        glow(s.cell(), (x, y) -> {
            double r = StrictMath.hypot(x - DIAL_X, y - DIAL_Y), top = StrictMath.hypot(x - DIAL_X, y - DIAL_Y - 5.4);
            double sheet = r < 11.9 && top > 13.2 && y < DIAL_Y ? 0.34 * clamp((DIAL_Y - 1 - y) / 11) : 0;
            return r > 12.4 ? 0 : Math.max(sheet, 0.85 * clamp(1 - StrictMath.hypot((x - DIAL_X + 5.6) / 2.5, (y - DIAL_Y + 7.4) / 1.5)));
        });
        glow(s.cell(), (x, y) -> { double r = StrictMath.hypot(x - DIAL_X, y - DIAL_Y); return r < 14 || r > 20 ? 0 : 0.8 * StrictMath.pow(clamp(1 - Math.abs(r - 17) / 3.4), 1.7); });
        return filled(s);
    }

    /** Light on top of what is there already. */
    private static void glowOver(Cell c, double cx, double cy, double r, int colour, double much) {
        paint(c, spot(cx, cy, r), (x, y, d) -> solid(much * StrictMath.pow(clamp(-d / r), 1.8), colour));
    }

    /** ring: the light in the dial's groove, 1 to 36 steps of it. */
    static Sheet ring() {
        Sheet s = new Sheet(RING * S, RING * S, 9, 4);
        double m = RING / 2.0;
        for (int k = 1; k <= STEPS; k++) {
            double end = k / (double) STEPS;
            glow(s.cell(), (x, y) -> {
                double r = StrictMath.hypot(x - m, y - m), turn = StrictMath.atan2(x - m, m - y) / (2 * Math.PI);
                if (r < 11 || r > 15) return 0;
                if (turn < 0) turn += 1;
                // (round where it ends, and brightest there)
                double past = end >= 1 ? 0 : Math.max(turn - end, 0) * 2 * Math.PI * 13, before = turn > 0.9 && end < 0.9 ? (1 - turn) * 2 * Math.PI * 13 : 99, off = Math.min(turn > end ? past : 0, before), far = StrictMath.hypot(Math.abs(r - 13), off);
                double head = end >= 1 ? 1 : clamp(1 - Math.abs(end - turn) * 5);
                return clamp((0.62 - far) * S + 0.5) * (0.78 + 0.22 * head) + 0.42 * clamp(1 - (far - 0.4) / 1.5);
            });
        }
        return filled(s);
    }

    // ---- in a tile that recharges

    /** fill: the dark over the energy, for every height it can have (0 = nearly full). */
    static Sheet fill(int size) {
        Sheet s = new Sheet(size * S, size * S, 5, LEVELS / 5);
        Shape in = field(size);
        for (int n = 0; n < LEVELS; n++) {
            double top = surface(size, n);
            paint(s.cell(), in, (x, y, d) -> solid(0.1 + 0.6 * (1 - rise(top - 1.2, top + 1.2, y)), NIGHT));
        }
        return filled(s);
    }

    private static double surface(int size, int level) {
        double rim = size == ULT ? ULT_RIM : TILE_RIM, high = size - 2 * rim;
        return rim + (level + 0.6) / LEVELS * high;
    }

    /** crest: that energy: a wave with a bright line on it, light in it, and bubbles. A row for every height, a picture for every moment of the wave. */
    static Sheet crest(int size) {
        Sheet s = new Sheet(size * S, size * S, 12, LEVELS * WAVES / 12);
        Shape in = field(size);
        double low = size - (size == ULT ? ULT_RIM : TILE_RIM);
        for (int n = 0; n < LEVELS; n++) {
            double at = surface(size, n), deep = low - at, calm = clamp(Math.min(deep, size - deep) / 3);
            for (int w = 0; w < WAVES; w++) {
                double t = w / (double) WAVES;
                glow(s.cell(), (x, y) -> {
                    if (in.at(x, y) > 0) return 0;
                    double top = at + calm * (0.85 * sin(x / 11 + t) + 0.35 * sin(x / 6.1 - 2 * t + 0.2)), under = y - top, l;
                    if (under < 0) l = 0.55 * clamp(1 + under / 2);
                    else {
                        l = Math.max(clamp(1.15 - under / 0.75), 0.62 - 0.3 * clamp(under / Math.max(6, deep)) + 0.06 * sin(x / 7 + y / 9 + t));
                        for (int b = 0; b < 4; b++) {
                            double way = (t + b * 0.27) % 1, by = low - way * deep, bx = size * (0.24 + 0.17 * b) + 0.7 * sin(way * 2 + b * 0.3), far = StrictMath.hypot(x - bx, y - by), big = 0.5 + 0.16 * (b % 3);
                            if (deep > 3 && by > top + 0.8) l = Math.max(l, 0.85 * clamp(1.4 - Math.abs(far - big) * 3.4));
                        }
                    }
                    return l * clamp(0.5 - in.at(x, y) * S);
                });
            }
        }
        return filled(s);
    }

    // ---- around a tile that is ready

    static final int HALO = 6, HALOS = 4;

    /** halo: light around a tile that is ready, in four strengths. */
    static Sheet halo() {
        int size = TILE + 2 * HALO;
        Sheet s = new Sheet(size * S, size * S, HALOS, 1);
        Shape tile = at(HALO, HALO, tile(TILE));
        for (int k = 0; k < HALOS; k++) {
            double much = 0.5 + 0.14 * k, wide = 2 + 0.35 * k;
            glow(s.cell(), (x, y) -> { double d = tile.at(x, y); return d < -1 ? 0 : much * StrictMath.exp(-Math.max(0, d) / wide) * clamp((HALO - d) / 2); });
        }
        return filled(s);
    }

    private static double hash(int x, int y) {
        int h = x * 374761393 + y * 668265263;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 0xFFFFFF) / 16777216.0;
    }

    /** Clouds that begin again every `loop` steps downward. */
    private static double cloud(double x, double y, int loop) {
        int i = (int) Math.floor(x), j = (int) Math.floor(y);
        double u = x - i, v = y - j, a = u * u * (3 - 2 * u), b = v * v * (3 - 2 * v);
        int j0 = Math.floorMod(j, loop), j1 = Math.floorMod(j + 1, loop);
        return (hash(i, j0) * (1 - a) + hash(i + 1, j0) * a) * (1 - b) + (hash(i, j1) * (1 - a) + hash(i + 1, j1) * a) * b;
    }

    /** How far the flames around an ultimate go (to its sides, over it, under it), and how many pictures of them there are, in three heats. */
    static final int FLAME_SIDE = 7, FLAME_TOP = 15, FLAME_LOW = 4, FLAMES = 10, HEATS = 3;

    /** flames: fire around an ultimate that is ready: its outside, what is hotter in it, and its white heart. */
    static Sheet flames() {
        Sheet s = new Sheet((ULT + 2 * FLAME_SIDE) * S, (ULT + FLAME_TOP + FLAME_LOW) * S, FLAMES, HEATS);
        Shape tile = at(FLAME_SIDE, FLAME_TOP, tile(ULT));
        double m = FLAME_SIDE + ULT / 2.0;
        for (int heat = 0; heat < HEATS; heat++) for (int f = 0; f < FLAMES; f++) {
            double t = f / (double) FLAMES;
            int hot = heat;
            glow(s.cell(), (x, y) -> {
                double d = tile.at(x, y);
                if (d < -1.2) return 0;
                // (long tongues over it, the longest in the middle, and short ones at its sides that all go up. Its corners are cut off, so they begin lower there)
                double side = Math.abs(x - m), over = FLAME_TOP + 0.25 + Math.max(0, Math.min(6, side - 8.75)) - y, past = Math.max(0, side - 14.75);
                return burn(x, y, t, hot, over > 0 ? StrictMath.hypot(over / (15.5 - 0.42 * Math.min(side, 15)), past / 5.4) : y > FLAME_TOP + ULT - 1 ? d / 2.8 : d / 5.4);
            });
        }
        return filled(s);
    }

    /** Fire: far = how far this point is from what burns (0 to 1), t = the moment, hot = 0 its outside, 1 what is in it, 2 its heart. */
    private static double burn(double x, double y, double t, int hot, double far) {
        if (far >= 1.15) return 0;
        double bend = 0.9 * (cloud(x * 0.16 + 3, y * 0.11 + t * 4, 4) - 0.5);
        double n = 0.72 * cloud(x * 0.4 + bend * 2, y * 0.17 + t * 8, 8) + 0.28 * cloud(x * 0.8 + bend * 3 + 40, y * 0.34 + t * 16, 16);
        double fuel = 1.12 - far * (1 + 0.45 * hot) - 0.2 * hot, v = fuel + (n - 0.5) * 1.3 - 0.4;
        return 0.92 * rise(0, hot == 0 ? 0.26 : 0.2, v);
    }

    /** blaze: fire around the dial: so many kills in a row. */
    static final int BLAZE = 48, BLAZE_H = 54, BLAZE_Y = 33;

    static Sheet blaze() {
        Sheet s = new Sheet(BLAZE * S, BLAZE_H * S, FLAMES, 2);
        for (int heat = 0; heat < 2; heat++) for (int f = 0; f < FLAMES; f++) {
            double t = f / (double) FLAMES;
            int hot = heat;
            glow(s.cell(), (x, y) -> {
                double dx = x - BLAZE / 2.0, dy = y - BLAZE_Y, r = StrictMath.hypot(dx, dy), up = clamp(-dy / Math.max(1, r));
                return r < 15 ? 0 : burn(x + 60, y, t, hot, Math.max(0, r - 16.6) / (4.2 + 10 * up * up));
            });
        }
        return filled(s);
    }

    // ---- over a tile

    /** overs: what lies over a whole tile. 0 to 3 a flash that fades, 4 a lock with chains, 5 a cross (silenced, turned off, nobody hit), 6 a frame and a tint (red: a key pressed too early), 7 and later a shine that runs over it. */
    static final int FLASHES = 4, LOCK = 4, CROSS = 5, DENY = 6, SHINE = 7, SHINES = 8;

    static Sheet overs(int size) {
        Sheet s = new Sheet(size * S, size * S, 5, 3);
        Shape tile = tile(size), in = field(size);
        double m = size / 2.0, k = size == ULT ? 1.2 : 1;
        for (double a : new double[]{0.96, 0.7, 0.42, 0.18}) paint(s.cell(), tile, (x, y, d) -> light(a * (0.7 + 0.3 * clamp(1 + d / 4))));
        Cell lock = s.cell();
        paint(lock, tile, (x, y, d) -> solid(in.at(x, y) < 0 ? 0.66 : 0.5, NIGHT));
        // two chains, links flat and on their edge by turns
        for (int way = 0; way < 2; way++) for (int i = -4; i <= 4; i++) {
            double x0 = m + i * 2.5 * k * (way == 0 ? 1 : -1), y0 = m + i * 2.5 * k, turn = way == 0 ? 0.125 : -0.125;
            boolean flat = i % 2 == 0;
            Shape link = at(x0, y0, spin(turn, flat ? less(pill(0, 0, 2.5 * k, 1.5 * k, 1.5 * k), pill(0, 0, 1.6 * k, 0.6 * k, 0.6 * k)) : pill(0, 0, 2.2 * k, 0.55 * k, 0.55 * k)));
            paint(lock, (x, y) -> Math.max(grown(0.45, link).at(x, y), in.at(x, y)), (x, y, d) -> solid(0.9, NIGHT));
            paint(lock, (x, y) -> Math.max(link.at(x, y), in.at(x, y)), metal(link, 0.6, 0xF5F1FF, 0xA9A1C2, 0x3B3450));
        }
        Shape bow = at(m, m - 2.2 * k, less(less(pill(0, 0, 3.5 * k, 4.4 * k, 3.5 * k), pill(0, 0, 2 * k, 2.9 * k, 2 * k)), (x, y) -> -y));
        metal(lock, bow, 0.8, 0xFFFFFF, 0xB9B2CF, 0x4A4260);
        Shape body = pill(m, m + 2.2 * k, 5 * k, 3.9 * k, 1.2 * k);
        metal(lock, body, 1.3, 0xFFF6CE, 0xF2BE4A, 0x8A5210);
        paint(lock, some(spot(m, m + 1.5 * k, 1.15 * k), rod(m, m + 1.5 * k, m, m + 4 * k, 0.9 * k, 1.2 * k)), (x, y, d) -> argb(255, 0x241204));
        Cell cross = s.cell();
        double r = 5.6 * k;
        Shape x2 = some(rod(m - r, m - r, m + r, m + r, 2.5 * k, 2.5 * k), rod(m - r, m + r, m + r, m - r, 2.5 * k, 2.5 * k));
        paint(cross, grown(0.8, x2), (x, y, d) -> solid(0.9, NIGHT));
        paint(cross, x2, metal(x2, 1.2, 0xFFFFFF, 0xF0F0F0, 0x909090));
        paint(s.cell(), tile, (x, y, d) -> light(in.at(x, y) > 0 ? 0.95 : 0.3 + 0.4 * clamp(1 + in.at(x, y) / 5)));
        for (int f = 0; f < SHINES; f++) {
            double at = 3 + (f + 0.5) * (2 * size - 6.0) / SHINES;
            paint(s.cell(), tile, (x, y, d) -> { double far = (x + y - at) * 0.70710678; return light(0.62 * clamp(1 - Math.abs(far) / 2.6) + 0.4 * clamp(1 - Math.abs(far + 4.2) / 0.9)); });
        }
        return filled(s);
    }

    /** wave: a ring of light that leaves a tile when it is used, and rays that break out of one that is ready again. */
    static final int WAVE = 48, RINGS = 8;

    static Sheet wave() {
        Sheet s = new Sheet(WAVE * S, WAVE * S, RINGS, 2);
        double m = WAVE / 2.0;
        for (int f = 0; f < RINGS; f++) {
            double k = f / (double) RINGS, at = 12.5 + 10.5 * (1 - (1 - k) * (1 - k)), fade = 0.08 + 0.92 * (1 - k) * (1 - k * 0.4), p = 6 - 3.6 * k;
            glow(s.cell(), (x, y) -> {
                // (a square with round corners that gets rounder on its way)
                double r = StrictMath.pow(StrictMath.pow(Math.abs(x - m), p) + StrictMath.pow(Math.abs(y - m), p), 1 / p), far = r - at;
                return fade * (far > 0 ? clamp(1.1 - far / 0.7) : 0.95 * StrictMath.exp(far / 1.6));
            });
        }
        for (int f = 0; f < RINGS; f++) {
            double k = f / (double) RINGS, out = 11 + 13 * (1 - (1 - k) * (1 - k)), in = 9 + 14 * k * k, fade = 1 - k * k;
            glow(s.cell(), (x, y) -> {
                double dx = x - m, dy = y - m, r = StrictMath.hypot(dx, dy), turn = StrictMath.atan2(dy, dx) / (2 * Math.PI) + 0.02, l = 0;
                for (int ray = 0; ray < 14; ray++) {
                    double a = ray / 14.0 + 0.018 * sin(ray * 0.37), far = turn - a;
                    far -= Math.rint(far);
                    double reach = out * (ray % 2 == 0 ? 1 : 0.8), wide = (0.95 - 0.5 * k) * clamp((reach - r) / 5) * (ray % 2 == 0 ? 1 : 0.7);
                    if (r > in && r < reach && wide > 0) l = Math.max(l, clamp(1.25 - Math.abs(far) * 2 * Math.PI * r / wide));
                }
                return fade * Math.max(l, 0.5 * clamp(1 - Math.abs(r - in - 1) / 3) * (1 - k));
            });
        }
        return filled(s);
    }

    /** badge: a key of a keyboard at the foot of a tile, and the light on its edge. */
    static final int BADGE = 10;

    static Sheet badge(int width) {
        Sheet s = new Sheet(width * S, BADGE * S, 2, 1);
        double m = width / 2.0;
        Shape key = pill(m, 5, m - 0.4, 4.6, 1.8), top = pill(m, 4.4, m - 1.3, 3.4, 1.3);
        Cell c = s.cell();
        paint(c, key, (x, y, d) -> d > -0.4 ? solid(0.96, NIGHT) : argb(255, mix(0x3A3054, 0x150F22, clamp((y - 5) / 4))));
        paint(c, top, (x, y, d) -> argb(255, d > -0.35 && y < 3 ? 0x8577B0 : mix(0x4A3F6B, 0x241C39, clamp(y / 8))));
        glow(s.cell(), (x, y) -> { double d = Math.abs(top.at(x, y)); return key.at(x, y) > 0 ? 0 : 0.85 * clamp(1 - d / 0.55) + 0.25 * clamp(1 - d / 2); });
        return filled(s);
    }

    // ---- numbers and signs

    private static final String[][] DIGITS = {{".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."}, {"..#..", ".##..", "..#..", "..#..", "..#..", "..#..", ".###."},
            {".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####"}, {".###.", "#...#", "....#", "..##.", "....#", "#...#", ".###."},
            {"...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#."}, {"#####", "#....", "####.", "....#", "....#", "#...#", ".###."},
            {".###.", "#....", "#....", "####.", "#...#", "#...#", ".###."}, {"#####", "....#", "...#.", "...#.", "..#..", "..#..", "..#.."},
            {".###.", "#...#", "#...#", ".###.", "#...#", "#...#", ".###."}, {".###.", "#...#", "#...#", ".####", "....#", "....#", ".###."},
            {".....", ".....", ".....", ".....", ".....", ".....", "#...."}};
    /** How big the picture of a number is, and how far the next one is from it. */
    static final int DIGIT_W = 8, DIGIT_H = 11, DIGIT = 7;

    /** numbers: 0 to 9 and a point, for the seconds in the middle of a tile. */
    static Sheet numbers() {
        Sheet s = new Sheet(DIGIT_W * S, DIGIT_H * S, 11, 1);
        for (int n = 0; n < DIGITS.length; n++) {
            Shape line = pen(1.55, 1.5, 1.02, n == 10 ? 1.9 : 1.75, DIGITS[n]), tall = (x, y) -> line.at(x, 1.5 + (y - 1.5) / 1.12);
            Cell c = s.cell();
            paint(c, grown(0.95, tall), (x, y, d) -> solid(0.55 + 0.4 * clamp(-d / 0.5), NIGHT));
            paint(c, tall, (x, y, d) -> argb(255, mix(0xFFFFFF, 0xB9B9C6, clamp((y - 3) / 7))));
        }
        return filled(s);
    }

    /** signs: 0 to 3 a heart that beats, 4 a small one. */
    static final int SIGN = 20, BEATS = 4;

    static Sheet signs() {
        Sheet s = new Sheet(SIGN * S, SIGN * S, 5, 1);
        for (int k = 0; k <= BEATS; k++) {
            double big = k == BEATS ? 0.44 : new double[]{1, 1.14, 1.05, 0.96}[k];
            Shape heart = (x, y) -> {
                double X = Math.abs(x - SIGN / 2.0) / big, Y = (y - 9.4) / big, round = StrictMath.hypot(X - 3.5, Y + 2.2) - 4.1, tip = Math.max(X * 0.72 + Y * 0.69 - 5.1, -2.2 - Y);
                return Math.min(round, X < 7.2 ? tip : 9) * big;
            };
            Cell c = s.cell();
            paint(c, grown(k == BEATS ? 0.6 : 0.9, heart), (x, y, d) -> solid(0.92, 0x1A0308));
            paint(c, heart, (x, y, d) -> {
                double X = (x - SIGN / 2.0) / big, Y = (y - 9.4) / big, shine = clamp(1 - StrictMath.hypot((X + 3.8) / 2.3, (Y + 3.6) / 1.6));
                return argb(255, mix(mix(mix(0xFF5A6A, 0xB3081F, clamp((Y + 4) / 11)), 0x7A0416, clamp(1 + d / 1.1) * 0.7), 0xFFFFFF, shine * 0.9));
            });
        }
        return filled(s);
    }

    /** letters: the tiny capitals again, written with a round pen. */
    static Sheet fineKeys() {
        Sheet s = new Sheet(6 * S, 7 * S, KEY_COLS, (LETTERS.length + KEY_COLS - 1) / KEY_COLS);
        for (String l : LETTERS) {
            String[] rows = rows(l);
            int wide = 0;
            for (String row : rows) wide = Math.max(wide, row.lastIndexOf('#') + 1);
            Cell c = s.cell();
            paint(c, pen(0, 7 - rows.length, 1, 1.02, rows), (x, y, d) -> argb(255, 0xFFFFFF));
            // (as wide as the letter it is made after)
            for (int y = 0; y < s.h; y++) for (int x = wide * S; x < s.w; x++) c.set(x, y, 0);
            if (c.get(wide * S - 1, 0) == 0) c.set(wide * S - 1, 0, argb(1, 0));
        }
        return s;
    }

    // ------------------------------------------------------------------ the tiny letters for keys

    static final int KEY_COLS = 16;

    /** Every letter: what it is, and its rows from the top (seven, or the lowest ones of them). */
    private static final String[] LETTERS = {
            "A .##. #..# #### #..# #..#", "B ###. #..# ###. #..# ###.", "C .### #... #... #... .###", "D ###. #..# #..# #..# ###.",
            "E #### #... ###. #... ####", "F #### #... ###. #... #...", "G .### #... #.## #..# .###", "H #..# #..# #### #..# #..#", "I ### .#. .#. .#. ###",
            "J ..## ...# ...# #..# .##.", "K #..# #.#. ##.. #.#. #..#", "L #... #... #... #... ####", "M #...# ##.## #.#.# #...# #...#",
            "N #..# ##.# #.## #..# #..#", "O .##. #..# #..# #..# .##.", "P ###. #..# ###. #... #...", "Q .##. #..# #..# #.#. .#.#",
            "R ###. #..# ###. #.#. #..#", "S .### #... .##. ...# ###.", "T ##### ..#.. ..#.. ..#.. ..#..", "U #..# #..# #..# #..# .##.",
            "V #...# #...# .#.#. .#.#. ..#..", "W #...# #...# #.#.# ##.## #...#", "X #..# #..# .##. #..# #..#", "Y #...# .#.#. ..#.. ..#.. ..#..",
            "Z #### ..#. .#.. #... ####", "0 ### #.# #.# #.# ###", "1 .#. ##. .#. .#. ###", "2 ### ..# ### #.. ###", "3 ### ..# .## ..# ###",
            "4 #.# #.# ### ..# ..#", "5 ### #.. ### ..# ###", "6 ### #.. ### #.# ###", "7 ### ..# ..# .#. .#.", "8 ### #.# ### #.# ###",
            "9 ### #.# ### ..# ###", "/ ..# ..# .#. #.. #..", ". # ", ", .# #.", "- ### ... ...", "+ .#. ### .#. ...", "\u00D7 #.# .#. #.# ...",
            "\u21E7 ..#.. .###. ##### ..#.. ..#..", "\u2303 #.#.. .#.#. ..#.# .#.#. #.#..", "\u2191 .#. ### .#. .#. .#.", "\u2193 .#. .#. .#. ### .#.",
            "\u25A4 .###. ##..# ##..# #...# .###.", "\u25A5 .###. #..## #..## #...# .###.", "\u25B2 ...#.. ..##.. .####. .##### ###.## ##..## .####.", "\u2665 .#.#. ##### ##### .###. ..#..",
            "\u2423 #...# #...# #####", "( .# #. #. #. .#", ") #. .# .# .# #.", "' # # ... ...", "; .# .. .# #.", "\u00C6 .#### #.#.. ####. #.#.. #.###",
            "\u00D8 .### #.## #### ##.# ###.", "\u00C5 .##. .... .##. #..# #### #..# #..#", "\u00C4 #..# .... .##. #..# #### #..# #..#",
            "\u00D6 #..# .... .##. #..# #..# #..# .##.", "\u00DC #..# .... #..# #..# #..# #..# .##.", "\u00C9 ..#. .... #### #... ###. #... ####",
            "\u00C8 .#.. .... #### #... ###. #... ####",
            // other signs that are on keys somewhere in Europe
            "` #. .# .. .. ..", "= ### ... ### ...", "[ ## #. #. #. ##", "] ## .# .# .# ##", "\\ #.. #.. .#. ..# ..#", "# .#.#. ##### .#.#. ##### .#.#.",
            "< ..# .#. #.. .#. ..#", "> #.. .#. ..# .#. #..", "| # # # # #", "^ .#. #.# ... ... ...", "* #.# .#. #.# ... ...", "& .#.. #.#. .#.. #.## .##.",
            "\" #.# #.# ... ... ...", "_ ###", "$ .### ##.. .##. ..## ###.", ": # . #", "! # # # . #", "~ .#.# #.#. .... ....", "? ##. ..# .#. ... .#.",
            "% #.# ..# .#. #.. #.#", "@ .##. #.## #.## #... .###", "\u00A7 .## #.. .#. ..# ##.", "\u00A8 #.# ... ... ... ...", "\u00B4 .# #. .. .. ..",
            "\u00BD #..#. #.#.. .#.## #...# #..##", "\u00B2 ##. ..# .#. ### ...", "\u00B0 .#. #.# .#. ... ...", "\u00A1 # . # # #",
            "\u00AB .#.# #.#. .#.# ....", "\u00D1 .#.# #.#. #..# ##.# #.## #..# #..#", "\u00C7 .### #... #... #... .### ..#.",
            "\u00C0 .#.. .... .##. #..# #### #..# #..#", "\u00D9 .#.. .... #..# #..# #..# #..# .##.",
            // Cyrillic and Greek letters that look like none of the above
            "\u0411 #### #... ###. #..# ###.", "\u0413 #### #... #... #... #...", "\u0414 .##. .##. #..# #### #..#", "\u0416 #.#.# .###. ..#.. .###. #.#.#",
            "\u0417 ###. ...# .##. ...# ###.", "\u0418 #..# #.## #.## ##.# #..#", "\u041B .### .#.# .#.# .#.# #..#", "\u041F #### #..# #..# #..# #..#",
            "\u0424 ..#.. .###. #.#.# .###. ..#..", "\u0426 #..#. #..#. #..#. ##### ....#", "\u0427 #..# #..# .### ...# ...#",
            "\u0428 #.#.# #.#.# #.#.# #.#.# #####", "\u0429 #.#.#. #.#.#. #.#.#. ###### .....#", "\u042A ##... .#... .###. .#..# .###.",
            "\u042B #...# #...# ###.# #..## ###.#", "\u042C #... #... ###. #..# ###.", "\u042D ###. ...# .### ...# ###.",
            "\u042E #..#. #.#.# ###.# #.#.# #..#.", "\u042F .### #..# .### .#.# #..#", "\u0404 .### #... ###. #... .###", "\u0490 ...# #### #... #... #...",
            "\u0394 ..#.. ..#.. .#.#. .#.#. #####", "\u0398 .##. #..# #### #..# .##.", "\u039B ..#.. ..#.. .#.#. .#.#. #...#",
            "\u039E #### .... .##. .... ####", "\u03A3 #### .#.. ..#. .#.. ####", "\u03A8 #.#.# #.#.# .###. ..#.. ..#..",
            "\u03A9 .###. #...# #...# .#.#. ##.##"
    };

    /** Every letter in its order on the sheet, and how wide it is. */
    static Map<Character, Integer> letters() {
        Map<Character, Integer> all = new LinkedHashMap<>();
        for (String l : LETTERS) {
            int wide = 0;
            for (String row : rows(l)) wide = Math.max(wide, row.lastIndexOf('#') + 1);
            all.put(l.charAt(0), wide);
        }
        return all;
    }

    /** keys: the names of keys in tiny capitals. */
    static Sheet keys() {
        Sheet s = new Sheet(6, 7, KEY_COLS, (LETTERS.length + KEY_COLS - 1) / KEY_COLS);
        for (String l : LETTERS) {
            String[] rows = rows(l);
            s.cell().rows(0, 7 - rows.length, argb(255, 0xFFFFFF), rows);
        }
        return s;
    }

    private static String[] rows(String letter) {
        String[] parts = letter.split(" ");
        return Arrays.copyOfRange(parts, 1, parts.length);
    }
}

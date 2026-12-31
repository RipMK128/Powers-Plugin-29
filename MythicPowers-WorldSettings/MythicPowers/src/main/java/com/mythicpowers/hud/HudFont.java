package com.mythicpowers.hud;

import com.mythicpowers.fx.LightFont;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * The pictures of the menus (2.7.0, MenuLook): panels, cards and the tiny letters for keys. In the game they are letters of a font,
 * "mythicpowers:hud", because text is all a server can put there. When the server starts, HudArt draws them, and addTo puts them into the MythicPowers
 * Resource Pack.
 * <p>
 * 4.2.0: the skill bar beside the hotbar (SkillHud) has a font of its own, "mythicpowers:hud_skills". It is written into the line above the hotbar, whose top is 72 pixels over
 * the bottom of the screen, and a letter of a font can be drawn higher or lower than its line: that is how the bar gets down next to the hotbar.
 * <p>
 * (2.8.0: addTo also puts the pictures there that effects are made of, see fx.LightFont.)
 * <p>
 * Letters are measured the way the game does it: a picture letter is as wide as its last column that isn't see-through, plus
 * one. Every picture here fills its cell (a pixel nobody can see in its last column does), so all of them have a known width
 * and can be put on top of each other with spaces that go backwards.
 */
public final class HudFont {

    private HudFont() {}

    /** The font, in the resource pack. */
    static final Key FONT = Key.key("mythicpowers", "hud");
    /**
     * Two fonts with nothing to see in them: every letter for keys goes back by half its width, and by the rest of it. A name
     * written in LEFT, then in FONT, then in REST ends where it began, with its middle there, however long it is (MenuLook).
     */
    static final Key LEFT = Key.key("mythicpowers", "hud_left");
    static final Key REST = Key.key("mythicpowers", "hud_rest");
    /** Where they are in the pack. */
    private static final String FONTS = "assets/mythicpowers/font/";
    private static final String JSON = FONTS + "hud.json";
    private static final String TEXTURES = "assets/mythicpowers/textures/font/";
    /** The sheet with every orb and icon as a letter from U+E900 on (Heads, sounds/orbs.js), 16 x 16 pixels each. */
    private static final String ICONS = TEXTURES + "icons.png";
    /**
     * A sheet of pictures.
     * @param art    draws it
     * @param w      how wide a picture is
     * @param h      how tall its cell is
     * @param ascent how far above the line of the text its top is
     * @param first  the letter of the first picture
     */
    record Sheet(String file, Supplier<HudArt.Sheet> art, int w, int h, int ascent, char first, int count, int cols) {
        char letter(int i) {
            return (char) (first + Math.max(0, Math.min(count - 1, i)));
        }
    }

    static final Sheet METER = new Sheet("meter", HudArt::meter, 18, 7, 7, '\uE070', 19, 4);
    // (a menu is 176 x 222 pixels, and its title's line of text is 13 pixels under its top: see MenuLook)
    static final Sheet MENU = new Sheet("menu", HudArt::menu, 176, 222, 13, '\uE090', 1, 1);
    static final Sheet MENU_LINES = new Sheet("menu_lines", HudArt::menuLines, 176, 222, 13, '\uE091', 1, 1);
    // (2.8.0: the /power screen, MenuLook.power. A picture whose top is y pixels under the menu's top has an ascent of 13 - y)
    static final Sheet STAGE = new Sheet("stage", HudArt::stage, 176, 222, 13, '\uE092', 1, 1);
    static final Sheet CARDS = new Sheet("cards", HudArt::cards, HudArt.CARD_W, HudArt.CARD_H, 13 - HudArt.CARD_Y, '\uE094', 4, 4);
    static final Sheet PLACE = new Sheet("place", HudArt::place, 18, 18, 13 - 17, '\uE098', 1, 1);
    private static final Sheet[] SHEETS = {METER, MENU, MENU_LINES, STAGE, CARDS, PLACE};
    /** The power's magic circle behind the cards: a frame and a sign for each of the eight kinds (LightFont.emblems). */
    static final int EMBLEM = 104;
    private static final int EMBLEM_Y = 19;
    static final char FIRST_EMBLEM = '\uE0A0';
    /** The meter again, for the kills on a locked card. */
    static final char FIRST_KILLS = '\uE0B0';
    static final int KILLS_Y = 100;
    /** Where the tiny letters can be on that screen, and the font for each place: how far their top is under the menu's top. */
    static final int[] ROWS = {38, 76, 82, 88, 94, 96};

    static Key row(int y) {
        return Key.key("mythicpowers", "hud_row_" + y);
    }
    /**
     * The tiny letters for keys (HudArt.keys), and how wide each one is. Small letters and spaces are nothing at all in this font:
     * so "Button 4" is B4 and "Left Shift" is LS, which fits on a card.
     */
    private static final String KEYS = String.join("", HudArt.letters().keySet().stream().map(String::valueOf).toList());
    private static final int[] KEY_WIDTHS = HudArt.letters().values().stream().mapToInt(Integer::intValue).toArray();
    /** Letters without a picture of their own that look like one that has one (accents are left out anyway, see looks). */
    private static final String TWINS = "\u0110\u0141\u0126\u0166\u00BA\u0391\u0392\u0395\u0396\u0397\u0399\u039A\u039C\u039D\u039F\u03A1\u03A4\u03A5\u03A7\u0393\u03A0\u03A6"
            + "\u0410\u0412\u0415\u041A\u041C\u041D\u041E\u0420\u0421\u0422\u0423\u0425\u0406\u0405\u0408";
    private static final String TWIN_OF = "DLHT\u00B0ABEZHIKMNOPTYX\u0413\u041F\u0424ABEKMHOPCTYXISJ";
    /** The letters that names of keys are made of: Latin, Greek and Cyrillic, from one to the other. */
    private static final int[][] ALPHABETS = {{0x21, 0x24F}, {0x370, 0x52F}, {0x1E00, 0x1EFF}, {0x2190, 0x25FF}};
    private static final int KEY_ASCENT = 2;

    /** Spaces that go back or forward by 1, 2, 4... 128 pixels. */
    private static final char BACK = '\uF800';
    private static final char FORWARD = '\uF810';

    // ------------------------------------------------------------------ the skill bar beside the hotbar (4.2.0, SkillHud)

    /** Its font, and those for the names of keys at the foot of a tile and for the words over the tiles. */
    static final Key SKILLS = Key.key("mythicpowers", "hud_skills"), SKILL_KEYS = Key.key("mythicpowers", "hud_skills_keys"), SKILL_WORDS = Key.key("mythicpowers", "hud_skills_words"),
            SKILL_CRY = Key.key("mythicpowers", "hud_skills_cry"), SKILL_SHOUT = Key.key("mythicpowers", "hud_skills_shout");
    /** How tall the letters of the last two are (their cells: a capital is five sevenths of that): what is said about several kills in a row, and the moment it is. */
    static final int CRY = 10, SHOUT = 14;
    /** A letter of the line above the hotbar with this ascent has its top at the very bottom of the screen: 72 pixels of the line's top, minus the 7 that letters stand on. */
    private static final int BOTTOM = -65;
    /** How far the tops of the tiles, of an ultimate and of the plates for keys are over the bottom of the screen, and the middle of the dial. The words have their top (of capitals) there. */
    // (a letter can't begin higher over its line than it is tall: the game refuses the whole font then)
    static final int TILE_UP = 35, ULT_UP = 41, DIAL_UP = 18, BADGE_UP = 12, WORDS_UP = 59, CRY_UP = 72;

    /**
     * A sheet of the skill bar, in the game's pixels: its pictures are drawn finer than that (HudArt.S) and made smaller by the game. `up` is how far its top is over the bottom of the
     * screen. A sheet without art has the picture of another one, perhaps in another size, or it is in the pack already (sounds/orbs.js).
     */
    record Skill(String file, Supplier<HudArt.Sheet> art, int w, int h, int up, char first, int count, int cols) {
        char letter(int i) { return (char) (first + Math.max(0, Math.min(count - 1, i))); }
    }

    private static final List<Skill> SKILL_SHEETS = new ArrayList<>();
    private static char next = '\uE000';

    private static Skill skill(String file, Supplier<HudArt.Sheet> art, int w, int h, int up, int count, int cols) {
        Skill s = new Skill(file, art, w, h, up, next, count, cols);
        next += (char) count;
        SKILL_SHEETS.add(s);
        return s;
    }

    /** The picture of another sheet, this tall now. */
    private static Skill sized(Skill of, int h, int up) { return skill(of.file(), null, (int) (0.5 + of.w() * (double) h / of.h()), h, up, of.count(), of.cols()); }

    /** How many powers the pack has tiles for, and how many pictures of every orb: as many as orbs.html paints. */
    private static final int POWERS = com.mythicpowers.power.Power.values().length;
    static final int FACES = 9;
    static final Skill TILES = skill("tiles", null, HudArt.TILE, HudArt.TILE, TILE_UP, POWERS * 2, 10), ULTS = skill("ults", null, HudArt.ULT, HudArt.ULT, ULT_UP, POWERS, 10),
            ORBS = skill("faces", null, HudArt.FACE, HudArt.FACE, DIAL_UP + HudArt.FACE / 2, POWERS * FACES, 18),
            PLATE = skill("plate", HudArt::plate, HudArt.PLATE, HudArt.PLATE_H, 28, 2, 2), DIAL = skill("dial", HudArt::dial, HudArt.DIAL_W, HudArt.DIAL_H, DIAL_UP + HudArt.DIAL_Y, 10, 5),
            RING = skill("ring", HudArt::ring, HudArt.RING, HudArt.RING, DIAL_UP + HudArt.RING / 2, HudArt.STEPS, 9),
            FILL = skill("fill", () -> HudArt.fill(HudArt.TILE), HudArt.TILE, HudArt.TILE, TILE_UP, HudArt.LEVELS, 5), CREST = skill("crest", () -> HudArt.crest(HudArt.TILE), HudArt.TILE, HudArt.TILE, TILE_UP, HudArt.LEVELS * HudArt.WAVES, 12),
            ULT_FILL = skill("ult_fill", () -> HudArt.fill(HudArt.ULT), HudArt.ULT, HudArt.ULT, ULT_UP, HudArt.LEVELS, 5), ULT_CREST = skill("ult_crest", () -> HudArt.crest(HudArt.ULT), HudArt.ULT, HudArt.ULT, ULT_UP, HudArt.LEVELS * HudArt.WAVES, 12),
            HALO = skill("halo", HudArt::halo, HudArt.TILE + 2 * HudArt.HALO, HudArt.TILE + 2 * HudArt.HALO, TILE_UP + HudArt.HALO, HudArt.HALOS, HudArt.HALOS),
            FLAMES = skill("flames", HudArt::flames, HudArt.ULT + 2 * HudArt.FLAME_SIDE, HudArt.ULT + HudArt.FLAME_TOP + HudArt.FLAME_LOW, ULT_UP + HudArt.FLAME_TOP, HudArt.HEATS * HudArt.FLAMES, HudArt.FLAMES),
            BLAZE = skill("blaze", HudArt::blaze, HudArt.BLAZE, HudArt.BLAZE_H, DIAL_UP + HudArt.BLAZE_Y, 2 * HudArt.FLAMES, HudArt.FLAMES),
            OVERS = skill("overs", () -> HudArt.overs(HudArt.TILE), HudArt.TILE, HudArt.TILE, TILE_UP, HudArt.SHINE + HudArt.SHINES, 5), ULT_OVERS = skill("ult_overs", () -> HudArt.overs(HudArt.ULT), HudArt.ULT, HudArt.ULT, ULT_UP, HudArt.SHINE + HudArt.SHINES, 5),
            WAVE = skill("wave", HudArt::wave, HudArt.WAVE, HudArt.WAVE, TILE_UP + (HudArt.WAVE - HudArt.TILE) / 2, 2 * HudArt.RINGS, HudArt.RINGS), ULT_WAVE = sized(WAVE, 60, ULT_UP + (60 - HudArt.ULT) / 2), DIAL_WAVE = sized(WAVE, 64, DIAL_UP + 32),
            BADGE = skill("badge", () -> HudArt.badge(HudArt.TILE), HudArt.TILE, HudArt.BADGE, BADGE_UP, 2, 2), ULT_BADGE = skill("ult_badge", () -> HudArt.badge(HudArt.ULT), HudArt.ULT, HudArt.BADGE, BADGE_UP, 2, 2),
            NUMBERS = skill("numbers", HudArt::numbers, HudArt.DIGIT_W, HudArt.DIGIT_H, TILE_UP - 6, 11, 11), ULT_NUMBERS = sized(NUMBERS, HudArt.DIGIT_H, ULT_UP - 9), DIAL_NUMBERS = sized(NUMBERS, HudArt.DIGIT_H, DIAL_UP + 6),
            DAMAGE = sized(NUMBERS, HudArt.DIGIT_H, WORDS_UP + 3), DAMAGE_BIG = sized(NUMBERS, 15, WORDS_UP + 5), STREAK = sized(NUMBERS, 9, 9),
            SIGNS = skill("signs", HudArt::signs, HudArt.SIGN, HudArt.SIGN, DIAL_UP + HudArt.SIGN / 2, HudArt.BEATS + 1, HudArt.BEATS + 1), DAMAGE_SIGN = sized(SIGNS, HudArt.SIGN, WORDS_UP + 7);

    /** The font of the skill bar: `drawn` = the sheets HudArt draws are hud_...png, and those that sounds/orbs.js painted skill_...png. */
    static String skillFont() {
        StringBuilder b = new StringBuilder("{\"providers\":[");
        spaces(b);
        for (Skill s : SKILL_SHEETS) {
            boolean painted = s == TILES || s == ULTS || s == ORBS;
            picture(b, (painted ? "skill_" : "hud_skill_") + s.file(), s.h(), BOTTOM + s.up(), run(s.first(), s.count()), s.cols());
        }
        return b.append("]}").toString();
    }

    /** The tiny letters with their top (of capitals) so far over the bottom of the screen, in cells this tall (7 = as they are). */
    static String skillLetters(int up, int tall) {
        StringBuilder b = new StringBuilder("{\"providers\":[");
        Map<Integer, List<Character>> others = spaces(b);
        keys(b, "skill_letters", others, tall, BOTTOM + up + Math.round(2 * tall / 7F));
        return b.append("]}").toString();
    }

    /** How wide a text in the tiny letters is, with the pixel after its last letter. */
    static int keyWidth(String text) {
        int w = 0;
        for (int i = 0; i < text.length(); i++) w += Math.max(0, letterWidth(text.charAt(i)));
        return w;
    }

    /** The same in letters whose cells are this tall. */
    static int keyWidth(String text, int tall) {
        int w = 0;
        for (int i = 0; i < text.length(); i++) if (letterWidth(text.charAt(i)) > 0) w += (int) (0.5 + (letterWidth(text.charAt(i)) - 1) * tall / 7.0) + 1;
        return w;
    }

    /** How far one of the tiny letters moves the next one: 0 for small letters and spaces, -1 for one there is no picture of. */
    private static int letterWidth(char c) {
        int k = KEYS.indexOf(looks(c));
        if (k >= 0) return KEY_WIDTHS[k] + 1;
        return Character.isLowerCase(c) || Character.isSpaceChar(c) ? 0 : -1;
    }

    /** True if there is a picture for this letter (or for one that looks like it). */
    static boolean known(char c) {
        return letterWidth(c) > 0;
    }

    /** The picture a letter has: its own, the one without its accent, or the one of a letter that looks the same. */
    private static char looks(char c) {
        if (KEYS.indexOf(c) >= 0) return c;
        char plain = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD).charAt(0);
        int twin = TWINS.indexOf(plain);
        return twin < 0 ? plain : TWIN_OF.charAt(twin);
    }

    /** Appends spaces that move what comes next by this many pixels (back if it is below 0). */
    static void move(StringBuilder to, int pixels) {
        char first = pixels < 0 ? BACK : FORWARD;
        int left = Math.abs(pixels);
        for (; left > 255; left -= 128) to.append((char) (first + 7));
        for (int bit = 7; bit >= 0; bit--) {
            if ((left >> bit & 1) == 1) to.append((char) (first + bit));
        }
    }

    // ------------------------------------------------------------------ the film (4.6.0, ability.Intro)

    /** One white picture, very large: in black over and under the film (its bars), and in any colour over all of it (a cut that fades). */
    private static final Key FILM = Key.key("mythicpowers", "hud_film");
    /** How many steps the bars take until they are as high as they get, and how high that is. */
    public static final int BARS = 8;
    private static final int BAR = 38, BAR_TALL = 60, BAR_WIDE = 3840, SHEET_TALL = 320, SHEET_WIDE = 640;
    private static final char TOP_BAR = '\uE000', LOW_BAR = '\uE010', WHOLE = '\uE020', HALF_BAR = '\uF820', REST_BAR = '\uF821', HALF_SHEET = '\uF822', REST_SHEET = '\uF823';

    /** The bar over the film, for the name of a boss bar: from 0 (none yet) to BARS. */
    public static Component topBar(int step) { return film(TOP_BAR + Math.max(1, Math.min(BARS, step)) - 1, true, 0x000000); }

    /** The one under it, for the line above the hotbar: whatever else is written there comes after it. */
    public static Component lowBar(int step) { return film(LOW_BAR + Math.max(1, Math.min(BARS, step)) - 1, true, 0x000000); }

    /** The whole screen in one colour, for a title. */
    public static Component whole(int rgb) { return film(WHOLE, false, rgb); }

    /** (it goes half its width back, and the rest of it after that: so it takes no room, and its middle is where it is written) */
    private static Component film(int letter, boolean bar, int rgb) {
        return Component.text(new String(new char[]{bar ? HALF_BAR : HALF_SHEET, (char) letter, bar ? REST_BAR : REST_SHEET}), TextColor.color(rgb)).font(FILM)
                .decoration(TextDecoration.BOLD, false).decoration(TextDecoration.ITALIC, false).shadowColor(ShadowColor.none());
    }

    /** How wide a text in Minecraft's own letters is. */
    public static int width(String text, boolean bold) {
        int w = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            w += (bold ? 1 : 0) + ("!,.:;|'i".indexOf(c) >= 0 ? 2 : "`l".indexOf(c) >= 0 ? 3 : " I[]t\"".indexOf(c) >= 0 ? 4 : "fk(){}<>*".indexOf(c) >= 0 ? 5 : "@~".indexOf(c) >= 0 ? 7 : 6);
        }
        return w;
    }

    /**
     * A few tiny capitals in the lower bar. They take no room either.
     * @param before how wide the line is that comes after them: they stand in its middle
     */
    public static Component hint(String text, int before) {
        StringBuilder b = new StringBuilder();
        int wide = keyWidth(text.replace(" ", ""));
        for (String word : text.split(" ")) wide += word.isEmpty() ? 0 : 3;
        int gone = before / 2 - (wide - 3) / 2;
        move(b, gone);
        String[] words = text.split(" ");
        for (int i = 0; i < words.length; i++) {
            if (i > 0) {
                move(b, 3);
                gone += 3;
            }
            b.append(words[i]);
            gone += keyWidth(words[i]);
        }
        move(b, -gone);
        return Component.text(b.toString(), TextColor.color(0x6B7280)).font(SKILL_KEYS).decoration(TextDecoration.BOLD, false).decoration(TextDecoration.ITALIC, false).shadowColor(ShadowColor.none());
    }

    /** How tall the letters of a name can be, in pixels of a title (each of them is as big as four): the first is for the longest names. */
    private static final int[] NAMES = {6, 8, 10, 12};
    /** Where the foot of a name is, and the top of what stands under it: so many pixels (of its own line) under the middle of the screen. */
    private static final int NAME_FOOT = 17, UNDER_AT = 36;

    /** The name of an ability, in the lower part of the film, as big as there is room for it. */
    public static Component name(String text, TextColor color) {
        int tall = NAMES[text.length() > 17 ? 0 : text.length() > 14 ? 1 : text.length() > 11 ? 2 : 3];
        return Component.text(text, color).font(Key.key("mythicpowers", "hud_film_name_" + tall)).decoration(TextDecoration.BOLD, false).decoration(TextDecoration.ITALIC, false);
    }

    /** What stands under it, for the second line of a title. */
    public static Component under(String text) {
        return Component.text(text, TextColor.color(0xFFFFFF)).font(Key.key("mythicpowers", "hud_film_under")).decoration(TextDecoration.BOLD, false).decoration(TextDecoration.ITALIC, false);
    }

    /** Minecraft's own letters, this tall, and with their top so far under the middle of the line. */
    private static String letters(int tall, int ascent) {
        StringBuilder b = new StringBuilder("{\"providers\":[{\"type\":\"space\",\"advances\":{\" \":").append(Math.round(tall / 2F)).append("}},{\"type\":\"bitmap\",\"file\":\"minecraft:font/ascii.png\",\"height\":")
                .append(tall).append(",\"ascent\":").append(ascent).append(",\"chars\":[");
        for (int row = 0; row < 16; row++) {
            b.append(row == 0 ? "\"" : ",\"");
            for (int col = 0; col < 16; col++) {
                int c = row * 16 + col;
                b.append(escape(c > ' ' && c < 127 ? (char) c : '\0'));
            }
            b.append('"');
        }
        // (an owner can give an ability any name: what isn't in there comes from Minecraft's own font)
        return b.append("]},{\"type\":\"reference\",\"id\":\"minecraft:default\"}]}").toString();
    }

    static String filmFont() {
        StringBuilder b = new StringBuilder("{\"providers\":[{\"type\":\"space\",\"advances\":{\" \":0");
        // (a picture letter moves the next one by its width and one more)
        advance(b, HALF_BAR, -BAR_WIDE / 2);
        advance(b, REST_BAR, BAR_WIDE / 2 - BAR_WIDE - 1);
        advance(b, HALF_SHEET, -SHEET_WIDE / 2);
        advance(b, REST_SHEET, SHEET_WIDE / 2 - SHEET_WIDE - 1);
        b.append("}}");
        for (int i = 0; i < BARS; i++) {
            // (the name of a boss bar has its line 3 pixels under the top of the screen, and letters stand on its 7th pixel. No letter may begin higher over its line than it is tall)
            picture(b, "hud_film", BAR_TALL, 10 + BAR_TALL - (10 + (BAR - 10) * i / (BARS - 1)), String.valueOf((char) (TOP_BAR + i)), 1);
            picture(b, "hud_film", BAR_TALL, BOTTOM + BAR * (i + 1) / BARS, String.valueOf((char) (LOW_BAR + i)), 1);
        }
        // (a title's line is 10 of its own pixels over the middle of the screen, and each of those is as big as four)
        picture(b, "hud_film_whole", SHEET_TALL, SHEET_TALL / 2 - 3, String.valueOf(WHOLE), 1);
        return b.append("]}").toString();
    }

    private static byte[] white(int w, int h) throws IOException {
        int[] all = new int[w * h];
        java.util.Arrays.fill(all, 0xFFFFFFFF);
        return png(all, w, h);
    }

    // ------------------------------------------------------------------ into the resource pack

    /**
     * A copy of the resource pack with the menus' font and pictures in it. The same pack always gives the same bytes, so
     * players' games keep the pack they have after a restart.
     */
    public static byte[] addTo(byte[] pack) throws IOException {
        Map<String, byte[]> files = new LinkedHashMap<>();
        for (Sheet s : SHEETS) files.put(TEXTURES + "hud_" + s.file() + ".png", png(s.art().get()));
        // (they are fine pictures, and many: as many are drawn at the same time as the computer can)
        List<Skill> drawn = SKILL_SHEETS.stream().filter(s -> s.art() != null).toList();
        List<byte[]> pictures = drawn.parallelStream().map(s -> packed(s.art())).toList();
        for (int i = 0; i < drawn.size(); i++) files.put(TEXTURES + "hud_skill_" + drawn.get(i).file() + ".png", pictures.get(i));
        files.put(TEXTURES + "hud_skill_letters.png", packed(HudArt::fineKeys));
        files.put(TEXTURES + "hud_keys.png", png(HudArt.keys()));
        files.put(TEXTURES + "hud_emblems.png", LightFont.emblems(EMBLEM));
        files.put(TEXTURES + "hud_film.png", white(256, BAR_TALL * 256 / BAR_WIDE));
        files.put(TEXTURES + "hud_film_whole.png", white(128, 64));
        // and the pictures effects are made of (2.8.0)
        files.putAll(LightFont.files());
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(pack.length + 65536);
        boolean icons = false;
        try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(pack)); ZipOutputStream out = new ZipOutputStream(bytes)) {
            for (ZipEntry entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                if (entry.isDirectory() || files.containsKey(entry.getName()) || entry.getName().startsWith(FONTS + "hud") || LightFont.mine(entry.getName())) continue;
                write(out, entry.getName(), in.readAllBytes());
                icons |= entry.getName().equals(ICONS);
            }
            if (!icons) throw new IOException("the pack has no " + ICONS);
            files.put(JSON, json().getBytes(StandardCharsets.UTF_8));
            files.put(FONTS + "hud_left.json", unseen(false).getBytes(StandardCharsets.UTF_8));
            files.put(FONTS + "hud_rest.json", unseen(true).getBytes(StandardCharsets.UTF_8));
            files.put(FONTS + "hud_skills.json", skillFont().getBytes(StandardCharsets.UTF_8));
            files.put(FONTS + "hud_skills_keys.json", skillLetters(BADGE_UP - 2, 7).getBytes(StandardCharsets.UTF_8));
            files.put(FONTS + "hud_skills_words.json", skillLetters(WORDS_UP, 7).getBytes(StandardCharsets.UTF_8));
            files.put(FONTS + "hud_skills_cry.json", skillLetters(CRY_UP, CRY).getBytes(StandardCharsets.UTF_8));
            files.put(FONTS + "hud_skills_shout.json", skillLetters(CRY_UP + 2, SHOUT).getBytes(StandardCharsets.UTF_8));
            files.put(FONTS + "hud_film.json", filmFont().getBytes(StandardCharsets.UTF_8));
            // (letters stand on the 7th pixel of a line. A title's line begins 10 pixels over the middle of the screen, the one under it 5 pixels below that)
            for (int tall : NAMES) files.put(FONTS + "hud_film_name_" + tall + ".json", letters(tall, tall - NAME_FOOT - 3).getBytes(StandardCharsets.UTF_8));
            files.put(FONTS + "hud_film_under.json", letters(8, 7 + 5 - UNDER_AT).getBytes(StandardCharsets.UTF_8));
            for (int y : ROWS) files.put(FONTS + "hud_row_" + y + ".json", rowFont(y).getBytes(StandardCharsets.UTF_8));
            for (Map.Entry<String, byte[]> f : files.entrySet()) write(out, f.getKey(), f.getValue());
        }
        return bytes.toByteArray();
    }

    /**
     * True if a pack has these pictures in it: the menus' font and the one effects are made of. And exactly these (4.3.1): the letters of an older pack that a server sends from its own
     * place (sounds.url) stand for other pictures, and the skill bar would be nothing but pieces.
     */
    public static boolean isIn(byte[] pack) {
        boolean hud = false;
        boolean film = false;
        boolean light = false;
        try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(pack))) {
            for (ZipEntry entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                if (entry.getName().equals(FONTS + "hud_skills.json")) hud = java.util.Arrays.equals(in.readAllBytes(), skillFont().getBytes(StandardCharsets.UTF_8));
                // (4.6.0: without its letters the film would be nothing but boxes)
                if (entry.getName().equals(FONTS + "hud_film.json")) film = java.util.Arrays.equals(in.readAllBytes(), filmFont().getBytes(StandardCharsets.UTF_8));
                light |= entry.getName().equals(LightFont.PANEL_JSON);
                if (hud && film && light) return true;
            }
        } catch (IOException | IllegalArgumentException ex) {
            // not a zip file
        }
        return false;
    }

    private static void write(ZipOutputStream out, String name, byte[] file) throws IOException {
        ZipEntry entry = new ZipEntry(name);
        entry.setTimeLocal(LocalDateTime.of(2000, 1, 1, 0, 0));
        // (sounds and pictures are packed already)
        if (name.endsWith(".ogg") || name.endsWith(".png")) {
            CRC32 crc = new CRC32();
            crc.update(file);
            entry.setMethod(ZipEntry.STORED);
            entry.setSize(file.length);
            entry.setCompressedSize(file.length);
            entry.setCrc(crc.getValue());
        }
        out.putNextEntry(entry);
        out.write(file);
        out.closeEntry();
    }

    /** The spaces, and every letter with nothing to see. Returns the letters that have no picture of their own, by the one they look like. */
    private static Map<Integer, List<Character>> spaces(StringBuilder b) {
        b.append("{\"type\":\"space\",\"advances\":{\" \":0,\"\\u00A0\":0,\"\\u202F\":0");
        for (int bit = 0; bit < 8; bit++) {
            advance(b, (char) (BACK + bit), -(1 << bit));
            advance(b, (char) (FORWARD + bit), 1 << bit);
        }
        // the letters that have no picture of their own, and the one each of them looks like
        Map<Integer, List<Character>> others = new LinkedHashMap<>();
        for (int[] range : ALPHABETS) {
            for (int i = range[0]; i <= range[1]; i++) {
                char c = (char) i;
                int w = letterWidth(c);
                if (w == 0) advance(b, c, 0);
                else if (w > 0 && KEYS.indexOf(c) < 0) others.computeIfAbsent(KEYS.indexOf(looks(c)), k -> new ArrayList<>()).add(c);
            }
        }
        b.append("}}");
        return others;
    }

    /** The font: what every letter looks like, how tall it is and where it sits. */
    static String json() {
        StringBuilder b = new StringBuilder("{\"providers\":[");
        Map<Integer, List<Character>> others = spaces(b);
        for (Sheet s : SHEETS) {
            StringBuilder letters = new StringBuilder();
            for (int i = 0; i < s.count(); i++) letters.append(s.letter(i));
            bitmap(b, s.file(), s.h(), s.ascent(), letters.toString(), s.cols());
        }
        bitmap(b, "emblems", EMBLEM, 13 - EMBLEM_Y, run(FIRST_EMBLEM, 16), 4);
        bitmap(b, "meter", METER.h(), 13 - KILLS_Y, run(FIRST_KILLS, METER.count()), METER.cols());
        keys(b, "keys", others, 7, KEY_ASCENT);
        // anything else comes from Minecraft's own font
        return b.append(",{\"type\":\"reference\",\"id\":\"minecraft:default\"}]}").toString();
    }

    private static String run(char first, int count) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < count; i++) b.append((char) (first + i));
        return b.toString();
    }

    /** The tiny letters, and every letter that looks like one of them. */
    private static void keys(StringBuilder b, String file, Map<Integer, List<Character>> others, int tall, int ascent) {
        bitmap(b, file, tall, ascent, KEYS, HudArt.KEY_COLS);
        // (a picture can be of one letter only in every pass over the sheet)
        while (!others.isEmpty()) {
            char[] pass = new char[KEYS.length()];
            others.forEach((picture, letters) -> pass[picture] = letters.remove(0));
            others.values().removeIf(List::isEmpty);
            bitmap(b, file, tall, ascent, new String(pass), HudArt.KEY_COLS);
        }
    }

    /** The tiny letters and the spaces again, with their top (of capitals) y pixels under a menu's top. */
    static String rowFont(int y) {
        StringBuilder b = new StringBuilder("{\"providers\":[");
        Map<Integer, List<Character>> others = spaces(b);
        // (a capital is five pixels tall and stands at the bottom of its cell of seven)
        keys(b, "keys", others, 7, 13 - (y - 2));
        return b.append("]}").toString();
    }

    /** One of the fonts with nothing to see in them: every letter goes back by half its width, or by the rest of it. */
    static String unseen(boolean rest) {
        StringBuilder b = new StringBuilder("{\"providers\":[{\"type\":\"space\",\"advances\":{\" \":0,\"\\u00A0\":0,\"\\u202F\":0");
        for (int[] range : ALPHABETS) {
            for (int i = range[0]; i <= range[1]; i++) {
                int w = letterWidth((char) i);
                if (w >= 0) advance(b, (char) i, -(rest ? w - w / 2 : w / 2));
            }
        }
        return b.append("}}]}").toString();
    }

    private static void advance(StringBuilder b, char c, int pixels) {
        b.append(",\"").append(escape(c)).append("\":").append(pixels);
    }

    private static void bitmap(StringBuilder b, String file, int height, int ascent, String letters, int cols) { picture(b, "hud_" + file, height, ascent, letters, cols); }

    private static void picture(StringBuilder b, String file, int height, int ascent, String letters, int cols) {
        b.append(",{\"type\":\"bitmap\",\"file\":\"mythicpowers:font/").append(file).append(".png\",\"height\":").append(height)
                .append(",\"ascent\":").append(ascent).append(",\"chars\":[");
        for (int row = 0; row * cols < letters.length(); row++) {
            b.append(row == 0 ? "\"" : ",\"");
            for (int col = 0; col < cols; col++) {
                int i = row * cols + col;
                b.append(escape(i < letters.length() ? letters.charAt(i) : '\0'));
            }
            b.append('"');
        }
        b.append("]}");
    }

    private static String escape(char c) {
        return c > ' ' && c < 127 && c != '"' && c != '\\' ? String.valueOf(c) : String.format("\\u%04X", (int) c);
    }

    // ------------------------------------------------------------------ pictures

    private static byte[] packed(Supplier<HudArt.Sheet> art) {
        try {
            return png(art.get());
        } catch (IOException ex) {
            throw new java.io.UncheckedIOException(ex);
        }
    }

    private static byte[] png(HudArt.Sheet art) throws IOException {
        return png(art.pixels, art.w * art.cols, art.h * art.rows);
    }

    /** A PNG picture with these pixels (alpha, red, green, blue). */
    public static byte[] png(int[] pixels, int w, int h) throws IOException {
        ByteBuffer bytes = ByteBuffer.allocate(pixels.length * 4);
        for (int argb : pixels) bytes.putInt(argb << 8 | argb >>> 24);
        return png(bytes.array(), w, h);
    }

    /** A PNG picture with these pixels. */
    private static byte[] png(byte[] pixels, int w, int h) throws IOException {
        byte[] raw = new byte[(w * 4 + 1) * h];
        for (int y = 0; y < h; y++) row(pixels, y * w * 4, w * 4, y > 0, raw, y * (w * 4 + 1));
        // (packing it harder would take a server three times as long, and save almost nothing)
        Deflater deflater = new Deflater(5);
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        try {
            deflater.setInput(raw);
            deflater.finish();
            byte[] part = new byte[8192];
            while (!deflater.finished()) data.write(part, 0, deflater.deflate(part));
        } finally {
            deflater.end();
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DataOutputStream to = new DataOutputStream(out);
        to.writeLong(0x89504E470D0A1A0AL);
        chunk(to, "IHDR", ByteBuffer.allocate(13).putInt(w).putInt(h).put((byte) 8).put((byte) 6).array());
        chunk(to, "IDAT", data.toByteArray());
        chunk(to, "IEND", new byte[0]);
        return out.toByteArray();
    }

    /** One row of a picture, the way it packs best: as it is, or only how it differs from the pixel at its left, over it, or both. */
    private static void row(byte[] pixels, int from, int wide, boolean above, byte[] to, int at) {
        long best = Long.MAX_VALUE;
        byte[] one = new byte[wide];
        for (int kind : above ? new int[]{0, 1, 2, 4} : new int[]{0, 1}) {
            long sum = 0;
            for (int i = 0; i < wide; i++) {
                int a = i < 4 ? 0 : pixels[from + i - 4] & 255, b = above ? pixels[from + i - wide] & 255 : 0, c = above && i >= 4 ? pixels[from + i - wide - 4] & 255 : 0, less = 0;
                if (kind == 1) less = a;
                else if (kind == 2) less = b;
                else if (kind == 4) {
                    int pa = Math.abs(b - c), pb = Math.abs(a - c), pc = Math.abs(a + b - 2 * c);
                    less = pa <= pb && pa <= pc ? a : pb <= pc ? b : c;
                }
                one[i] = (byte) (pixels[from + i] - less);
                sum += Math.abs(one[i]);
            }
            if (sum >= best) continue;
            best = sum;
            to[at] = (byte) kind;
            System.arraycopy(one, 0, to, at + 1, wide);
        }
    }

    private static void chunk(DataOutputStream to, String kind, byte[] data) throws IOException {
        byte[] name = kind.getBytes(StandardCharsets.US_ASCII);
        CRC32 crc = new CRC32();
        crc.update(name);
        crc.update(data);
        to.writeInt(data.length);
        to.write(name);
        to.write(data);
        to.writeInt((int) crc.getValue());
    }
}

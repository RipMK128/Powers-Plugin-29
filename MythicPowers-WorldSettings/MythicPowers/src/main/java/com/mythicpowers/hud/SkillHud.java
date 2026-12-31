package com.mythicpowers.hud;

import com.mythicpowers.hud.MenuLook.KeyName;
import com.mythicpowers.power.Heads;
import com.mythicpowers.power.Power;
import com.mythicpowers.power.Theme;
import com.mythicpowers.util.Text;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

/**
 * The skill bar beside the hotbar (4.2.0; hud.style: tiles, the default). It is made of pictures out of the resource pack (HudFont, HudArt, and the script "hud" in
 * sounds/orbs.html); players without the pack get SkillBar. It is at the foot of the screen next to the hotbar, where neither the chat nor anything of
 * Minecraft's is, and it is never in the way of what they aim at.
 *  - The dial: the power's own orb, which sways in its glass, in a ring that is made of what its rarity is worth (iron, steel, crystal, gold with a crown, horns, a dark moon). The
 *    light in the ring fills up with every kill until the next ability is unlocked, and later until the ultimate is ready. Three or more kills in a row set the dial on fire, and
 *    from the second one on it says what that is called.
 *  - Ready: the ability's tile in all of its colours with a light around it, and now and then a shine runs over it. An ultimate that is ready burns in its power's own colours.
 *  - Recharging: the tile is dark, and energy rises in it like water until it is full, with the seconds on it (tenths in the last three).
 *  - Used: a ring of light leaves the tile, and over the tiles is its name with the damage it has done. Ready again: it flashes.
 *  - Locked: chains and a lock, and the kills so far under it. A key pressed too early: the tile turns red and shakes.
 *  - Silenced: a cross over every tile, and the seconds on the dial. Low health: a heart beats in it, and the glass turns red.
 * <p>
 * Everything is written into the line above the hotbar, one picture on top of the other, and the whole line is no pixel wide: so it begins in the middle of the screen, however wide that is.
 */
final class SkillHud {

    private SkillHud() {}

    /** Where things are, in pixels from the middle of the screen (the hotbar ends at 91). DIAL is the middle of the dial. The last tile ends at 206: most screens are 426 pixels wide or more, some (16:10) only 412. */
    private static final int DIAL = 109, FIRST = 126, SECOND = 151, THIRD = 176, END = 206;
    /** How much further to the side it is while something is in the slot for the other hand there. */
    private static final int OTHER_HAND = 29;

    private static final TextColor WHITE = TextColor.color(0xFFFFFF), GOLD = TextColor.color(0xFFD54A), RED = TextColor.color(0xFF4040), PALE = TextColor.color(0xE9E4F6), DULL = TextColor.color(0x8E87A4),
            FIRE = TextColor.color(0xFF6A14), HOT = TextColor.color(0xFFD65A), NIGHT = TextColor.color(0x4A4460), GLOOM = TextColor.color(0x77718A);
    private static final ShadowColor SHADOW = ShadowColor.shadowColor(8, 5, 14, 255);
    /** How far a tile whose key was pressed too early is moved, run by run. */
    private static final int[] SHAKE = {2, -2, 1, -1};

    /** A line that writes pictures at any place, also back over what is there already. */
    private static final class Line {
        private final TextComponent.Builder out = Component.text();
        private final StringBuilder run = new StringBuilder();
        private final int shift;
        private TextColor colour = WHITE;
        private Key font = HudFont.SKILLS;
        private int x;

        private Line(int shift) { this.shift = shift; }

        private void to(int at) {
            HudFont.move(run, at + shift - x);
            x = at + shift;
        }

        private void style(TextColor c, Key f) {
            if (c.equals(colour) && f.equals(font)) return;
            flush();
            colour = c;
            font = f;
        }

        private void flush() {
            if (run.isEmpty()) return;
            TextComponent part = Component.text(run.toString(), colour);
            out.append(font.equals(HudFont.SKILLS) ? part : part.font(font).shadowColor(SHADOW));
            run.setLength(0);
        }

        /** One picture with its left edge at this place. */
        void put(HudFont.Skill sheet, int picture, int at, TextColor c) {
            style(c, HudFont.SKILLS);
            to(at);
            run.append(sheet.letter(picture));
            x += sheet.w() + 1;
        }

        /** Words in the tiny letters of a font. @return where they end */
        int words(String text, int at, TextColor c, Key f) {
            String tiny = MenuLook.tiny(text);
            style(c, f);
            to(at);
            run.append(tiny);
            x += MenuLook.wide(tiny);
            return x - shift;
        }

        /** The words over the tiles. They end so far before the last tile does. */
        void said(String text, TextColor c, int before) { words(text, END - before - MenuLook.wide(MenuLook.tiny(text)) + 1, c, HudFont.SKILL_WORDS); }

        /** Something about several kills in a row, in big letters over everything else. They end where the last tile does. */
        void cry(String text, TextColor c, boolean loud) {
            int tall = loud ? HudFont.SHOUT : HudFont.CRY, gap = tall / 2, wide = -gap;
            String[] words = text.toUpperCase(java.util.Locale.ROOT).split(" ");
            for (String w : words) wide += HudFont.keyWidth(w, tall) + gap;
            style(c, loud ? HudFont.SKILL_SHOUT : HudFont.SKILL_CRY);
            int at = END - wide + 1;
            for (String w : words) {
                to(at);
                run.append(w);
                x += HudFont.keyWidth(w, tall);
                at += HudFont.keyWidth(w, tall) + gap;
            }
        }

        /** A key with its middle at this place, the way the player's own game calls it (see MenuLook.Page.key: whatever it is called, it moves nothing else). */
        void key(KeyName key, int middle, TextColor c, boolean named) {
            if (key.own() == null || !named) {
                String usual = MenuLook.tiny(key.usual());
                words(key.usual(), middle - (MenuLook.wide(usual) - 1) / 2, c, HudFont.SKILL_KEYS);
                return;
            }
            style(c, HudFont.SKILL_KEYS);
            to(middle - (HudFont.keyWidth(key.usual()) - 1) / 2 + key.middle());
            flush();
            out.append(Component.keybind(key.own()).font(HudFont.LEFT));
            HudFont.move(run, -HudFont.keyWidth(key.before()));
            run.append(key.before());
            flush();
            out.append(Component.keybind(key.own(), c).font(HudFont.SKILL_KEYS).shadowColor(SHADOW));
            run.append(key.after());
            HudFont.move(run, -HudFont.keyWidth(key.after()));
            flush();
            out.append(Component.keybind(key.own()).font(HudFont.REST));
        }

        /** The finished line. It ends where it began, in the middle of the screen. */
        Component end() {
            style(WHITE, HudFont.SKILLS);
            to(-shift);
            flush();
            return out.font(HudFont.SKILLS).decoration(TextDecoration.BOLD, false).decoration(TextDecoration.ITALIC, false).shadowColor(ShadowColor.none()).build();
        }
    }

    /** True if this jar has the pictures for it. */
    static boolean painted(Power power) { return Heads.face(power) >= 0; }

    /**
     * The bar.
     * @param run   the HUD task's run (2 ticks each)
     * @param keys  false = without the keys at the feet of the tiles (/power hud keys)
     * @param named false = keys have the names they usually have (Clients.shortKeys)
     * @param left  it is left of the hotbar and not right of it
     * @param hand  something is in the slot for the other hand on that side: it is a little further away
     * @param calm  the server is busy: nothing moves that doesn't have to
     */
    static Component render(Skills.Picture pic, long run, boolean keys, boolean named, boolean left, boolean hand, boolean calm) {
        Power power = pic.power();
        Theme t = power.theme();
        TextColor main = shining(t.primary()), light = shining(t.accent(), t.primary(), t.secondary());
        // (the same picture on the other side: its last tile is next to the hotbar there)
        Line line = new Line(left ? -91 - END - 4 - (hand ? OTHER_HAND : 0) : hand ? OTHER_HAND : 0);
        boolean silenced = pic.silence() > 0;

        line.put(HudFont.PLATE, 0, DIAL - 3, WHITE);
        line.put(HudFont.PLATE, 1, DIAL - 3 + HudArt.PLATE, WHITE);
        dial(line, pic, main, light, run, calm);

        // ---- the tiles
        for (Skills.Skill s : pic.skills()) {
            int home = s.slot() == 1 ? FIRST : s.slot() == 2 ? SECOND : THIRD;
            tile(line, pic, s, home + (s.denied() < SHAKE.length ? SHAKE[(int) s.denied()] : 0), main, light, run, calm);
            if (keys || s.state() == Skills.State.LOCKED) foot(line, s, home, silenced, light, named);
        }

        // ---- what was used just now, and what it has done so far. Or why nothing was
        String note = pic.note();
        if (silenced) note = "Silenced";
        else if (pic.alarm() && note.isEmpty()) note = "Low health";
        // (it ends where the last tile does: further left the chat can be)
        if (!note.isEmpty()) {
            line.said(MenuLook.plain(note), RED, 0);
        } else {
            Skills.Skill last = null;
            for (Skills.Skill s : pic.skills()) {
                if (s.cast() >= Skills.NAMED && !counts(s)) continue;
                if (last == null || Math.min(s.cast(), s.hit()) < Math.min(last.cast(), last.hit())) last = s;
            }
            if (last != null) line.said(MenuLook.plain(last.spec().name()), last.cast() < 2 ? WHITE : last.ultimate() ? GOLD : light, counts(last) ? damage(line, last) : 0);
        }
        if (pic.streak() >= 2 && pic.struck() < CRIED) line.cry(cry(pic.streak()), pic.struck() < 3 ? WHITE : pic.struck() / 2 % 2 == 0 ? HOT : FIRE, pic.struck() < 3);
        return line.end();
    }

    /** So many runs long the words for several kills in a row are there. */
    private static final int CRIED = 26;

    private static String cry(int streak) {
        return switch (streak) {
            case 2 -> "Double kill";
            case 3 -> "Triple kill";
            case 4 -> "Quad kill";
            case 5, 6 -> "Rampage";
            case 7, 8, 9 -> "Unstoppable";
            default -> "Godlike";
        };
    }

    /** The dial: the orb, the ring of light around it, and what is going on with the player. */
    private static void dial(Line line, Skills.Picture pic, TextColor main, TextColor light, long run, boolean calm) {
        boolean silenced = pic.silence() > 0;
        Skills.Skill ult = pic.skills()[pic.skills().length - 1];
        int at = DIAL - HudArt.DIAL_X, turn = (int) (run / 2 % (2 * HudFont.FACES - 2)), face = calm ? 4 : turn < HudFont.FACES ? turn : 2 * HudFont.FACES - 2 - turn;
        // ---- behind it: fire while they kill one after the other, or light while the ultimate is ready
        if (pic.streak() >= 3) {
            int f = calm ? 0 : (int) (run % HudArt.FLAMES);
            line.put(HudFont.BLAZE, f, DIAL - HudArt.BLAZE / 2, FIRE);
            line.put(HudFont.BLAZE, HudArt.FLAMES + f, DIAL - HudArt.BLAZE / 2, HOT);
        } else if (pic.alarm() || ult.state() == Skills.State.READY && !silenced) line.put(HudFont.DIAL, HudArt.AURA, at, pic.alarm() ? RED : main);
        if (pic.streak() >= 1 && pic.struck() < HudArt.RINGS) line.put(HudFont.DIAL_WAVE, HudArt.RINGS + (int) pic.struck(), DIAL - HudFont.DIAL_WAVE.w() / 2, HOT);
        line.put(HudFont.DIAL, pic.power().rarity().ordinal(), at, WHITE);
        line.put(HudFont.DIAL, HudArt.GLASS, at, WHITE);
        line.put(HudFont.DIAL, HudArt.GLASS_LIGHT, at, silenced ? NIGHT : pic.alarm() ? RED : main);
        // ---- the light in its groove: the way to the next ability that is locked, and once they have all of them, to the next ultimate
        double way = unlock(pic.skills());
        TextColor ring = light;
        if (pic.alarm() || silenced) {
            way = 1;
            ring = silenced ? DULL : RED;
        } else if (way < 0) {
            way = ult.state() == Skills.State.COOLING ? 1 - ult.share() : 1;
            ring = ult.state() == Skills.State.READY ? GOLD : ult.state() == Skills.State.COOLING ? main : DULL;
        }
        if (way > 0) line.put(HudFont.RING, Math.max(1, (int) (HudArt.STEPS * way)) - 1, DIAL - HudArt.RING / 2, ring);
        line.put(HudFont.ORBS, Heads.face(pic.power()) * HudFont.FACES + face, DIAL - HudArt.FACE / 2, silenced ? NIGHT : pic.alarm() ? TextColor.color(0x6A3434) : WHITE);
        line.put(HudFont.DIAL, HudArt.GLOSS, at, WHITE);
        if (silenced) number(line, HudFont.DIAL_NUMBERS, pic.silence(), DIAL, RED);
        else if (pic.alarm()) line.put(HudFont.SIGNS, new int[]{1, 2, 0, 1, 0, 3, 3, 0}[(int) (run % 8)], DIAL - HudArt.SIGN / 2, WHITE);
        if (pic.streak() >= 3) {
            String n = String.valueOf(Math.min(999, pic.streak()));
            int x = DIAL - (6 * n.length() + 1) / 2;
            for (int i = 0; i < n.length(); i++) line.put(HudFont.STREAK, n.charAt(i) - '0', x + 6 * i, HOT);
        }
    }

    /** How far the big digits of the damage are from each other. */
    private static final int BIG_DIGIT = 9;

    /** How much an ability has done so far, big at the moment it hits. @return how much room it takes */
    private static int damage(Line line, Skills.Skill s) {
        boolean big = s.hit() < 3;
        HudFont.Skill digits = big ? HudFont.DAMAGE_BIG : HudFont.DAMAGE;
        String n = Text.num(Math.round(s.dealt() * 5) / 10.0);
        int step = big ? BIG_DIGIT : HudArt.DIGIT, wide = 0, room = 0, x = END - 11;
        line.put(HudFont.DAMAGE_SIGN, HudArt.BEATS, END - HudArt.SIGN + 5, WHITE);
        for (int i = n.length() - 1; i >= 0; i--) {
            boolean point = n.charAt(i) < '0';
            wide += point ? 3 : step;
            room += point ? 3 : BIG_DIGIT;
            line.put(digits, point ? 10 : n.charAt(i) - '0', x - wide, big ? WHITE : RED);
        }
        // (always as much room as the big ones need, so the name in front of them stays where it is)
        return 11 + room + 4;
    }

    /** The first of a power's colours that shines by itself. If all of them are dark: the first one, as bright as a lamp of that colour. */
    private static TextColor shining(org.bukkit.Color... colours) {
        for (org.bukkit.Color c : colours) if ((0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue()) / 255 >= 0.42) return TextColor.color(c.asRGB());
        float[] hsb = java.awt.Color.RGBtoHSB(colours[0].getRed(), colours[0].getGreen(), colours[0].getBlue(), null);
        return TextColor.color(java.awt.Color.HSBtoRGB(hsb[0], Math.min(hsb[1], 0.68f), 1) & 0xFFFFFF);
    }

    private static boolean counts(Skills.Skill s) { return s.dealt() >= 0.05 && s.hit() < Skills.COUNTED; }

    /** How far the player is on their way to the next ability that is locked, 0 to 1, or -1 if none is. */
    private static double unlock(Skills.Skill[] skills) {
        int from = 0, to = Integer.MAX_VALUE, kills = 0;
        for (Skills.Skill s : skills) {
            kills = s.kills();
            if (s.need() <= kills) from = Math.max(from, s.need());
            else to = Math.min(to, s.need());
        }
        return to == Integer.MAX_VALUE ? -1 : (kills - from) / (double) Math.max(1, to - from);
    }

    /** One tile. */
    private static void tile(Line line, Skills.Picture pic, Skills.Skill s, int at, TextColor main, TextColor light, long run, boolean calm) {
        boolean ult = s.ultimate(), silenced = pic.silence() > 0, denied = s.denied() < Skills.DENIED, ready = s.state() == Skills.State.READY && !silenced;
        HudFont.Skill overs = ult ? HudFont.ULT_OVERS : HudFont.OVERS, wave = ult ? HudFont.ULT_WAVE : HudFont.WAVE;
        int face = Heads.face(pic.power()), size = ult ? HudArt.ULT : HudArt.TILE, middle = at + size / 2;
        // ---- under it: fire in the power's own colours, or a light
        if (ready && ult) {
            int f = calm ? 0 : (int) (run % HudArt.FLAMES);
            TextColor[] heats = {main, SkillBar.mix(light, main, 0.25), SkillBar.mix(light, WHITE, 0.75)};
            for (int heat = 0; heat < HudArt.HEATS; heat++) line.put(HudFont.FLAMES, heat * HudArt.FLAMES + f, at - HudArt.FLAME_SIDE, heats[heat]);
        } else if (ready) {
            int[] breath = {0, 1, 2, 3, 2, 1};
            line.put(HudFont.HALO, calm ? 1 : breath[(int) (run / 2 % 6)], at - HudArt.HALO, main);
        }
        // ---- itself
        TextColor lit = s.state() == Skills.State.LOCKED || s.state() == Skills.State.OFF ? NIGHT : silenced ? GLOOM : WHITE;
        if (ult) line.put(HudFont.ULTS, face, at, lit);
        else line.put(HudFont.TILES, face * 2 + s.slot() - 1, at, lit);
        // ---- what is in it
        switch (s.state()) {
            case COOLING -> {
                int level = Math.max(0, Math.min(HudArt.LEVELS - 1, (int) Math.ceil(s.share() * HudArt.LEVELS) - 1));
                line.put(ult ? HudFont.ULT_FILL : HudFont.FILL, level, at, WHITE);
                if (!silenced) line.put(ult ? HudFont.ULT_CREST : HudFont.CREST, level * HudArt.WAVES + (calm ? 0 : (int) (run % HudArt.WAVES)), at, ult ? GOLD : light);
            }
            case LOCKED -> line.put(overs, HudArt.LOCK, at, WHITE);
            default -> { }
        }
        // ---- over it
        if (ready && s.ready() < 2 * HudArt.FLASHES) line.put(overs, (int) s.ready() / 2, at, WHITE);
        else if (ready && !calm) {
            // (one after the other, every five seconds)
            long shine = (run + 60 - 5L * s.slot()) % 50;
            if (shine < HudArt.SHINES) line.put(overs, HudArt.SHINE + (int) shine, at, WHITE);
        }
        if (s.state() == Skills.State.COOLING && s.cast() < HudArt.FLASHES) line.put(overs, (int) s.cast(), at, ult ? GOLD : light);
        if (denied) line.put(overs, HudArt.DENY, at, RED);
        if (s.state() == Skills.State.OFF || silenced && s.state() != Skills.State.LOCKED) line.put(overs, HudArt.CROSS, at, RED);
        else if (s.state() == Skills.State.COOLING) {
            // (used at nobody: a cross for a moment, then the seconds)
            if (denied && s.cast() < Skills.DENIED) line.put(overs, HudArt.CROSS, at, RED);
            else number(line, ult ? HudFont.ULT_NUMBERS : HudFont.NUMBERS, s.left(), middle, WHITE);
        }
        long gone = s.state() == Skills.State.COOLING ? s.cast() : ready ? s.ready() : 99;
        if (gone < HudArt.RINGS) line.put(wave, (ready ? HudArt.RINGS : 0) + (int) gone, middle - wave.w() / 2, ult ? GOLD : light);
    }

    /** Seconds with their middle at this place: 142, 23, 5, and tenths in the last three (2.4). */
    private static void number(Line line, HudFont.Skill digits, double left, int middle, TextColor c) {
        int tenths = Math.max(1, (int) Math.ceil(left * 10));
        // (two digits next to each other share their dark edge)
        if (tenths < 30) {
            line.put(digits, tenths / 10, middle - 9, c);
            line.put(digits, 10, middle - 2, c);
            line.put(digits, tenths % 10, middle + 1, c);
            return;
        }
        String n = String.valueOf(Math.min(999, (int) Math.ceil(left)));
        int x = middle - (HudArt.DIGIT * n.length() + 1) / 2;
        for (int i = 0; i < n.length(); i++) line.put(digits, n.charAt(i) - '0', x + HudArt.DIGIT * i, c);
    }

    /** At the foot of a tile: its key, or the kills so far while it is locked. */
    private static void foot(Line line, Skills.Skill s, int at, boolean silenced, TextColor light, boolean named) {
        boolean ult = s.ultimate(), denied = s.denied() < Skills.DENIED;
        line.put(ult ? HudFont.ULT_BADGE : HudFont.BADGE, 0, at, WHITE);
        if (denied || s.state() == Skills.State.READY && !silenced) line.put(ult ? HudFont.ULT_BADGE : HudFont.BADGE, 1, at, denied ? RED : ult ? GOLD : light);
        int middle = at + (ult ? HudArt.ULT : HudArt.TILE) / 2;
        if (s.state() == Skills.State.LOCKED) {
            String kills = s.kills() + "/" + s.need();
            // (120 kills or more, as config.yml can ask for, don't fit: then only how many are missing)
            if (HudFont.keyWidth(kills) > (ult ? HudArt.ULT : HudArt.TILE) - 1) kills = "-" + (s.need() - s.kills());
            line.words(kills, middle - (HudFont.keyWidth(kills) - 1) / 2, denied ? RED : PALE, HudFont.SKILL_KEYS);
            return;
        }
        line.key(KeyName.of(s.key()), middle, denied ? RED : silenced || s.state() != Skills.State.READY ? DULL : ult ? GOLD : light, named);
    }
}

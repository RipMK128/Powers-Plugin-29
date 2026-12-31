package com.mythicpowers.hud;

import com.mythicpowers.power.Power;
import com.mythicpowers.power.Theme;
import com.mythicpowers.util.Keys;
import com.mythicpowers.util.Text;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.object.ObjectContents;
import org.bukkit.Color;

import java.util.Map;
import java.util.function.IntFunction;

/**
 * The skill bar above the hotbar (4.0.0; hud.style: bar, mini, and tiles for players without the resource pack). It needs no resource pack: it is made of Minecraft's own letters and
 * item pictures (Sprites). For every ability: a picture, the player's own key, and an energy bar of nine cells.
 *  - Ready: the picture is bright, the cells are full in the power's colours, and a light runs over them. A ready ultimate is golden.
 *  - Just cast: the cells are white for a moment, and then the damage it did stands in their place.
 *  - Recharging: the picture is dark, the seconds take the place of the last cells, and the others fill up again.
 *  - Locked: a key instead of the picture, the cells are the kills so far, and behind them is how many are missing.
 *  - A key pressed too early: that ability turns red.
 *  - Silenced: everything is red until it is over. Low health: a beating heart in front.
 * mini is only the pictures and the seconds. (Until 3.1.0 it was a line of pictures in the resource pack's own font, TileBar, and a text for whoever
 * didn't have the pack, PowerBar.)
 * <p>
 * Everything has a fixed width, whatever is written there, so nothing on the bar ever jumps to the side.
 */
final class SkillBar {

    private SkillBar() {}

    /** So many cells when an ability is ready, and while there is a number behind them. */
    private static final int FULL = 9, CELLS = 5;
    private static final String CELL = "▌";
    /** How wide a cell is (4 pixels and a gap), what an ability has room for behind its key, up to the next one, and up to where its number goes. */
    private static final int CELL_WIDE = 5, WIDE = 57, NUMBER = 47, ROOM = 28;

    private static final TextColor WHITE = TextColor.color(0xFFFFFF), BLACK = TextColor.color(0x000000), EMPTY = TextColor.color(0x34323C), GOLD = TextColor.color(0xFFD54A),
            LOCKED = TextColor.color(0x8E8A9C), RED = TextColor.color(0xFF4D4D), DIM = TextColor.color(0x5A5A5A), KEY = TextColor.color(0xF2EEFF), DULL = TextColor.color(0x8C8898);

    /** Runs of the HUD task (2 ticks each) that an ability flashes when it is ready again, and when it was cast. */
    private static final int FLASH = 6, CAST = 3;

    /**
     * One player's bar.
     * @param run     the HUD task's run
     * @param keys    the player's keys are on it
     * @param mini    only the pictures and the seconds
     * @param sprites the player's game can show pictures of items in a text
     */
    static Component render(Skills.Picture pic, long run, boolean keys, boolean mini, boolean sprites) {
        Power power = pic.power();
        TextComponent.Builder b = Component.text();
        // a few words instead of it, for a moment: why an ability didn't work (a key pressed too early only turns red)
        if (!pic.note().isEmpty()) return Component.text("✖ ", RED).append(Component.text(pic.note(), TextColor.color(0xFFB0A8)));
        boolean beat = run / 4 % 2 == 0;
        if (pic.alarm()) b.append(sprites ? Sprites.HEART.color(beat ? WHITE : TextColor.color(0x803030)) : Component.text("❤", beat ? RED : NamedTextColor.DARK_RED));
        else b.append(picture(power, 0, WHITE, sprites));
        for (Skills.Skill s : pic.skills()) {
            b.append(gap(mini ? 8 : 4));
            if (pic.silence() > 0) silenced(b, pic, s, keys, mini, sprites);
            else skill(b, pic, s, run, keys, mini, sprites);
        }
        double r = pic.rebirth();
        if (r >= 0) {
            // Ashborn's rebirth, on a server where it works: lit while it is ready, else how long until it is
            b.append(gap(4)).append(Component.text("❂", r <= 0 ? power.theme().text() : NamedTextColor.DARK_GRAY));
            if (r > 0) b.append(Component.text(" " + (r >= 60 ? (int) Math.ceil(r / 60) + "m" : (int) Math.ceil(r)), NamedTextColor.DARK_GRAY));
        }
        return b.build();
    }

    private static void skill(TextComponent.Builder b, Skills.Picture pic, Skills.Skill s, long run, boolean keys, boolean mini, boolean sprites) {
        Theme t = pic.power().theme();
        boolean denied = s.denied() < Skills.DENIED, ready = s.state() == Skills.State.READY, fresh = ready && s.ready() < FLASH, cast = s.state() == Skills.State.COOLING && s.cast() < CAST;
        TextColor main = s.ultimate() ? GOLD : bright(t.primary()), light = s.ultimate() ? TextColor.color(0xFFF6C8) : bright(t.accent());
        // the picture
        switch (s.state()) {
            case LOCKED -> b.append(sprites ? Sprites.LOCK.color(denied ? RED : LOCKED) : Component.text("⛓", denied ? RED : LOCKED));
            case OFF -> b.append(sprites ? Sprites.NO : Component.text("✖", NamedTextColor.DARK_RED));
            // (a ready ultimate shines a little, on and off)
            default -> b.append(picture(pic.power(), s.slot(), denied ? RED : !ready ? cast ? WHITE : DIM : s.ultimate() && run / 5 % 2 == 0 && !fresh ? TextColor.color(0xFFE9A0) : WHITE, sprites));
        }
        if (keys && !mini) {
            b.append(Component.text(" "));
            TextColor key = denied ? RED : ready ? fresh ? WHITE : s.ultimate() ? GOLD : KEY : DULL;
            b.append(Keys.shortCombo(s.key(), key));
        }
        b.append(Component.text(" "));
        String behind = "";
        Component front = Component.empty();
        int wide = CELLS * CELL_WIDE;
        switch (s.state()) {
            case READY -> {
                if (mini) break;
                long at = (run + s.slot() * 7L) % 34;
                front = cells(FULL, k -> fresh ? WHITE : mix(mix(main, light, k / (FULL - 1.0)), WHITE, k == at ? 0.85 : k == at - 1 || k == at + 1 ? 0.35 : 0));
                wide = FULL * CELL_WIDE;
            }
            case COOLING -> {
                behind = s.left() < 3 ? Text.num(Math.ceil(s.left() * 10) / 10) : String.valueOf((int) Math.ceil(s.left()));
                if (mini) break;
                boolean counts = !cast && s.dealt() >= 0.1 && s.hit() < Skills.COUNTED;
                double full = (1 - s.share()) * CELLS;
                if (counts) {
                    // what this cast did, in hearts
                    String did = (s.dealt() >= 19.9 ? String.valueOf(Math.min(99, Math.round(s.dealt() / 2))) : Text.num(Math.round(s.dealt() * 5) / 10.0)) + "\u2764";
                    front = Component.text(did, light);
                    wide = Text.width(did);
                } else front = cells(CELLS, denied ? k -> k < full ? RED : EMPTY : cast ? k -> WHITE : k -> mix(EMPTY, mix(main, BLACK, 0.3), Math.max(0, Math.min(1, full - k))));
            }
            case LOCKED -> {
                behind = String.valueOf(Math.max(0, s.need() - s.kills()));
                front = cells(CELLS, k -> mix(EMPTY, denied ? RED : LOCKED, Math.max(0, Math.min(1, (double) s.kills() / Math.max(1, s.need()) * CELLS - k))));
            }
            case OFF -> {
                front = cells(FULL, k -> EMPTY);
                wide = FULL * CELL_WIDE;
            }
        }
        TextColor number = denied ? RED : s.state() == Skills.State.LOCKED ? LOCKED : s.left() < 3 ? WHITE : TextColor.color(0xC8C4D4);
        b.append(mini ? padded(behind, ROOM, number) : row(front, wide, behind, number));
    }

    /** Nothing works: every cell is red and drains, and the seconds are behind the last one. */
    private static void silenced(TextComponent.Builder b, Skills.Picture pic, Skills.Skill s, boolean keys, boolean mini, boolean sprites) {
        b.append(sprites ? Sprites.NO : Component.text("⛔", RED));
        if (keys && !mini) b.append(Component.text(" ")).append(Keys.shortCombo(s.key(), TextColor.color(0x8A3A3A)));
        b.append(Component.text(" "));
        double full = pic.silenceShare() * CELLS;
        String left = String.valueOf((int) Math.ceil(pic.silence()));
        b.append(mini ? padded(left, ROOM, RED) : row(cells(CELLS, k -> k < full ? RED : EMPTY), CELLS * CELL_WIDE, left, RED));
    }

    // ------------------------------------------------------------------ what it is made of

    private static Component picture(Power power, int slot, TextColor light, boolean sprites) {
        if (sprites) return Sprites.of(power, slot, light);
        if (slot == 0) return Component.text(power.glyph(), power.theme().text());
        return Component.text("◆", light.equals(WHITE) ? Power.isUltimateSlot(slot) ? GOLD : power.theme().text() : light);
    }

    /** So many cells, colour(k) each; cells of the same colour side by side share one piece of text. */
    private static Component cells(int many, IntFunction<TextColor> colour) {
        TextComponent.Builder out = Component.text();
        TextColor run = null;
        int len = 0;
        for (int k = 0; k <= many; k++) {
            TextColor c = k == many ? null : colour.apply(k);
            if (run != null && !run.equals(c)) {
                out.append(Component.text(CELL.repeat(len), run));
                len = 0;
            }
            run = c;
            len++;
        }
        return out.build();
    }

    /**
     * What is behind the key: the cells (or the damage), so many pixels wide, and the number, whose end is always at the same place. All of it is always WIDE pixels wide. (Not every
     * number of pixels can be made of spaces, so the number can be one or two of them further to the right, and the gap behind it is smaller then.)
     */
    private static Component row(Component front, int wide, String number, TextColor colour) {
        if (number.isEmpty()) return Component.empty().append(front).append(gap(WIDE - wide));
        int letters = Text.width(number), before = Math.max(4, NUMBER - wide - letters);
        while (before < WIDE && !(exact(before) && exact(WIDE - wide - before - letters))) before++;
        return Component.empty().append(front).append(gap(before)).append(Component.text(number, colour)).append(gap(Math.max(0, WIDE - wide - before - letters)));
    }

    private static boolean exact(int pixels) { return pixels >= 0 && pixels % 4 * 5 <= pixels; }

    /** So many pixels of nothing: Minecraft's space is 4 wide and a bold one 5, which adds up to any number from 12 on (and to 4, 5, 8, 9 and 10). */
    private static Component gap(int pixels) {
        int bold = exact(pixels) ? pixels % 4 : 0;
        return Component.text(" ".repeat(Math.max(0, (pixels - bold * 5) / 4))).append(Component.text(" ".repeat(bold)).decoration(TextDecoration.BOLD, true));
    }

    /** A text, and as much of nothing behind it that both are `wide` pixels. */
    static Component padded(String text, int wide, TextColor colour) { return Component.text(text, colour).append(gap(Math.max(0, wide - Text.width(text)))); }

    /** a and b mixed: 0 = a, 1 = b. */
    static TextColor mix(TextColor a, TextColor b, double f) {
        double w = Math.max(0, Math.min(1, f));
        return TextColor.color((int) Math.round(a.red() + (b.red() - a.red()) * w), (int) Math.round(a.green() + (b.green() - a.green()) * w), (int) Math.round(a.blue() + (b.blue() - a.blue()) * w));
    }

    /** A power's colour made light enough to read on the bar (a dark one is mixed with white, like Theme.text). */
    static TextColor bright(Color c) {
        TextColor tc = TextColor.color(c.asRGB());
        return (0.299 * tc.red() + 0.587 * tc.green() + 0.114 * tc.blue()) / 255.0 >= 0.42 ? tc : mix(tc, WHITE, 0.45);
    }
}

/**
 * The pictures on the skill bar (4.0.0): Minecraft's own items and blocks. Since Java 1.21.9 a game can show those inside a text without any resource
 * pack (a sprite out of one of its atlases); the bar uses the names of 1.21.11, so players with an older version (Clients.seesSprites) get symbols.
 */
final class Sprites {

    private Sprites() {}

    /** Every power's own picture, and those of its ability 1, ability 2 and ultimate. A b: in front = a block, everything else is an item. */
    private static final Map<Power, String> ALL = Map.ofEntries(
            Map.entry(Power.EREBUS, "echo_shard shulker_shell ender_pearl black_dye"),
            Map.entry(Power.STARFALL, "mace nether_star firework_star firework_rocket"),
            Map.entry(Power.CIPHER, "structure_void disc_fragment_5 shears comparator"),
            Map.entry(Power.SERAPH, "glowstone_dust golden_sword gold_ingot elytra"),
            Map.entry(Power.NIGHTFALL, "b:wither_rose ghast_tear pointed_dripstone nether_wart"),
            Map.entry(Power.WRAITH, "phantom_membrane soul_lantern iron_sword lantern"),
            Map.entry(Power.UMBRA, "b:sunflower_front magma_cream campfire ender_eye"),
            Map.entry(Power.PANDORA, "end_crystal quartz music_disc_cat bundle"),
            Map.entry(Power.EMBER, "blaze_powder coal flint_and_steel lava_bucket"),
            Map.entry(Power.GLACIER, "b:blue_ice snowball b:packed_ice powder_snow_bucket"),
            Map.entry(Power.VAMPIRE, "redstone fermented_spider_eye dark_oak_door beetroot_soup"),
            Map.entry(Power.TREMOR, "b:dripstone_block b:chiseled_stone_bricks b:piston_side brick"),
            Map.entry(Power.ZEPHYR, "feather wind_charge goat_horn breeze_rod"),
            Map.entry(Power.AEON, "clock_00 recovery_compass_00 repeater bell"),
            Map.entry(Power.GRAVITON, "b:anvil b:iron_block compass_00 chorus_fruit"),
            Map.entry(Power.GEODE, "amethyst_shard prismarine_shard prismarine_crystals b:amethyst_cluster"),
            Map.entry(Power.GRIMOIRE, "enchanted_book paper book writable_book"),
            Map.entry(Power.ASHBORN, "fire_charge blaze_rod egg b:torchflower"),
            Map.entry(Power.ODINSON, "b:heavy_core iron_axe trident lead"),
            Map.entry(Power.TENGU, "diamond_sword netherite_sword arrow bamboo"),
            Map.entry(Power.BRAMBLE, "sweet_berries pitcher_pod glow_berries b:oak_sapling"),
            Map.entry(Power.TORRENT, "heart_of_the_sea pufferfish oak_boat nautilus_shell"),
            Map.entry(Power.MIASMA, "poisonous_potato honeycomb slime_ball suspicious_stew"),
            Map.entry(Power.VOLT, "b:lightning_rod raw_copper string copper_chain"),
            Map.entry(Power.ECHO, "b:sculk_shrieker_side b:note_block goat_horn music_disc_13"),
            Map.entry(Power.ALCHEMIST, "brewing_stand experience_bottle ominous_bottle raw_gold"),
            Map.entry(Power.DRAKON, "dragon_breath porkchop popped_chorus_fruit fire_charge"),
            Map.entry(Power.REAPER, "netherite_hoe iron_hoe white_candle bone_meal"),
            Map.entry(Power.FENRIR, "bone mutton rabbit_foot wolf_armor"),
            Map.entry(Power.DJINN, "glass_bottle gunpowder armor_stand b:sand"),
            Map.entry(Power.ARACHNE, "b:cobweb string spider_eye fermented_spider_eye"),
            Map.entry(Power.CORSAIR, "spyglass gunpowder oak_sign oak_chest_boat"),
            Map.entry(Power.FERRUM, "iron_ingot compass_00 iron_nugget crossbow_arrow"),
            Map.entry(Power.CANVAS, "painting brush magenta_dye stick"),
            Map.entry(Power.PSION, "heart_pottery_sherd ender_eye ink_sac oak_door"),
            Map.entry(Power.PHARAOH, "golden_helmet golden_spear feather b:chiseled_sandstone"),
            Map.entry(Power.MEDUSA, "turtle_scute ender_eye lead clay_ball"),
            Map.entry(Power.ARES, "golden_sword iron_spear iron_chestplate saddle"),
            Map.entry(Power.MORPHEUS, "b:blue_wool b:white_wool ink_sac rabbit_hide"),
            Map.entry(Power.COLOSSUS, "netherite_chestplate firework_rocket iron_boots b:beacon"));

    static final Component LOCK = picture("trial_key", TextColor.color(0x9A9A9A)), NO = picture("barrier", NamedTextColor.WHITE), HEART = gui("hud/heart/full");

    /** The name of a picture: slot 0 is the power itself. */
    static String name(Power power, int slot) { return ALL.get(power).split(" ")[slot]; }

    /** A picture in its own colours (white), or darker (any other colour is mixed into it). */
    static Component of(Power power, int slot, TextColor light) { return picture(name(power, slot), light); }

    private static Component picture(String name, TextColor light) {
        boolean block = name.startsWith("b:");
        return sprite(block ? "blocks" : "items", block ? "block/" + name.substring(2) : "item/" + name, light);
    }

    private static Component gui(String name) { return sprite("gui", name, NamedTextColor.WHITE); }

    private static Component sprite(String atlas, String name, TextColor light) {
        return Component.object(ObjectContents.sprite(Key.key("minecraft", atlas), Key.key("minecraft", name))).color(light)
                .decoration(TextDecoration.BOLD, false).decoration(TextDecoration.ITALIC, false);
    }
}

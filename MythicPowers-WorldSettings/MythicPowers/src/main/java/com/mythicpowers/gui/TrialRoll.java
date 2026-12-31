package com.mythicpowers.gui;

import com.mythicpowers.MythicPowers;
import com.mythicpowers.fx.Displays;
import com.mythicpowers.fx.Fx;
import com.mythicpowers.fx.LightFont;
import com.mythicpowers.fx.Sounds;
import com.mythicpowers.power.AbilitySpec;
import com.mythicpowers.power.Heads.Thing;
import com.mythicpowers.power.Heads;
import com.mythicpowers.power.Power;
import com.mythicpowers.power.Rarity;
import com.mythicpowers.power.Theme;
import io.papermc.paper.math.Position;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.WeatherType;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The Trial (4.0.0): how a player gets a power. Seven powers hear them, six of them break, and one is theirs.
 *
 *  NIGHT   - the player's own sky turns dark, the ground beats like a heart, and a circle burns into it.
 *  RISE    - seven stones as old as the powers break out of the ground in front of them, each with a sealed power.
 *  CHOOSE  - they look at one of them and click (roll.interactive): lightning strikes it, the seal breaks, and they see for a moment which
 *            power that was. It is lost, and its light flies into the others. (Nobody clicks: it strikes by itself.)
 *  DUEL    - the last two leave their stones, circle each other and crash. One is left: it is the one that didn't break.
 *  CHAINS  - it comes to them, with three chains around it. Every click breaks one.
 *  CLIMB   - its light is as grey as Common. It takes a breath, and either that was all, or it flares up in the next rarity, and again, and
 *            again. (After Mythic it can go out: DARK, and what comes back is VoidBorn.)
 *  NAME    - its name is there, but nobody can read it: one letter after the other becomes clear.
 *  REVEAL  - the power bursts out: its stars, the things its abilities are made of, its three abilities, and lights where the stones were.
 *  HOME    - it takes in everything, flies around the player, and stays where their orb floats from now on (Aura).
 *
 * The power was decided (and saved) before any of this starts (RollManager.start), so it doesn't matter which seal they strike first: the one
 * that is left has their power in it. Sneaking skips to the end (roll.skippable). Every part is a display entity, so nothing can hurt anyone,
 * and no block changes.
 */
final class TrialRoll extends BukkitRunnable implements RollAnimation {

    private enum Phase { NIGHT, RISE, CHOOSE, STRUCK, DUEL, CRASH, COME, CHAINS, CLIMB, DARK, NAME, REVEAL, HOME }

    /** One of the seven: its stone, its seal, and where they are. */
    private static final class Seal {
        final ItemDisplay stone, orb;
        final Location foot, at;
        final float yaw;
        boolean lit;

        Seal(ItemDisplay stone, ItemDisplay orb, Location foot, Location at, float yaw) {
            this.stone = stone;
            this.orb = orb;
            this.foot = foot;
            this.at = at;
            this.yaw = yaw;
        }
    }

    /** A shaft of light behind the power, and its angle. */
    private record Shaft(TextDisplay d, float angle) {}

    /** One of the things a power's abilities are made of, on its way around the power. */
    private record Moon(ItemDisplay d, double angle) {}

    private static final double TAU = Math.PI * 2;
    /** How many powers hear them, how far away their stones stand at most, and how far to each side. */
    static final int SEVEN = 7;
    private static final double FAR = 6.3;
    private static final double SPREAD = Math.toRadians(50);
    /** Chains around the last one. */
    static final int CHAINS = 3;
    /** Nobody clicks: so long it waits at first, and then between two hits. */
    private static final int WAIT_FIRST = 100;
    private static final int WAIT = 60;
    /** How long it holds its breath in every rarity, from Common to VoidBorn. */
    private static final int[] BREATH = {16, 18, 21, 25, 29, 32};
    /** Fireworks of light at the end, and falling glitter, from Common to VoidBorn (roll.fireworks). */
    private static final int[] FIREWORKS = {2, 3, 4, 6, 8, 11};
    private static final int[] GLITTER = {14, 18, 24, 32, 40, 48};
    /** How big the power is at the end, in blocks (times zoom). */
    private static final double HERO = 2.1;

    private static final Color STARLIGHT = Color.fromRGB(0xFFE9AE), DUST = Color.fromRGB(0x5A5468);
    private static final TextColor GOLD = TextColor.color(0xFFD54A), PALE = TextColor.color(0xE8DFFF);
    /** Harmonic minor: the steps of the scale in semitones (note), and a fanfare in it. */
    private static final int[] SCALE = {0, 2, 3, 5, 7, 8, 11};
    private static final int[] FANFARE = {0, 2, 4, 7, 9, 11, 14};
    private static final Material[] FLOOR = {Material.SMOOTH_STONE, Material.LAPIS_BLOCK, Material.AMETHYST_BLOCK, Material.GOLD_BLOCK, Material.REDSTONE_BLOCK, Material.CRYING_OBSIDIAN};
    private static final Thing[] CORES = {Thing.CORE_COMMON, Thing.CORE_RARE, Thing.CORE_EPIC, Thing.CORE_LEGENDARY, Thing.CORE_MYTHIC, Thing.CORE_SECRET};
    /** Light in every rarity's colours, and the seals' own before anybody knows a rarity. */
    private static final Theme[] LIGHT = new Theme[Rarity.values().length];
    private static final Theme SEALED = light(0xFFE9AE, 0xE89A3C, 0xFFFFFF);

    static {
        for (Rarity r : Rarity.values()) {
            int rgb = r.color().value();
            LIGHT[r.ordinal()] = light(rgb, mix(rgb, 0x000000, 0.45), mix(rgb, 0xFFFFFF, 0.6));
        }
    }

    private static Theme light(int primary, int secondary, int accent) {
        return Theme.of(primary, secondary, accent, Material.GLASS, Material.GLASS, "✦✧", Sound.BLOCK_AMETHYST_BLOCK_CHIME, Sound.BLOCK_AMETHYST_BLOCK_CHIME);
    }

    private final MythicPowers plugin;
    private final RollManager manager;
    private final Player player;
    private final Power result;
    /** Their very first power: a welcome. */
    private final boolean first;
    private final Displays dsp;
    private final boolean skippable;
    private final boolean dark;
    private final boolean fireworks;
    private final boolean interactive;

    /** Everything this roll put into the world, so that it is always taken away again. */
    private final List<Display> scene = new ArrayList<>();
    /** The seals that are still whole, and the powers that will be in the others. */
    private final List<Seal> seals = new ArrayList<>();
    private final List<Power> lost;
    private final List<Location> places = new ArrayList<>();
    private final List<ItemDisplay> chains = new ArrayList<>();
    private final List<Shaft> shafts = new ArrayList<>();
    private final List<Moon> moons = new ArrayList<>();
    private final List<Display> skills = new ArrayList<>();
    private List<TextDisplay> circle = List.of();
    private BossBar bar;
    private TextDisplay banner, prompt, label, odds;
    /** The last seal, then the power itself; its light in between; and what stands behind it at the end. */
    private ItemDisplay hero, core, giant;

    private Vector ahead, right, back;
    /** The ground in the middle of the scene, and where the last one floats. */
    private Location stand, base, mid;
    /** Free space in front of the player, free height over the scene, and how much smaller everything is in a small room. */
    private double open, ceiling, zoom = 1;
    /** What is out of the way in the player's own game (roll.clear-view), or null. */
    private Clearing clearing;
    /** What the ground around the power looks like while it is there (4.5.0). */
    private Displays.Coat floor;
    private boolean blown;
    private int since;

    private Phase phase = Phase.NIGHT;
    private int tick, age, until, waited, alone, broken, freed, letters;
    /** Goes up when the roll jumps ahead: what was planned before it doesn't happen anymore. */
    private int epoch;
    private boolean skipped, stormy, done, eager;
    private Seal aimed;
    /** The rarity that the light shows (null: still sealed). */
    private Rarity shown;
    private double angle;
    private float turned;

    TrialRoll(MythicPowers plugin, RollManager manager, Player player, Power result, boolean first) {
        this.plugin = plugin;
        this.manager = manager;
        this.player = player;
        this.result = result;
        this.first = first;
        this.dsp = plugin.displays();
        this.lost = manager.others(result, SEVEN - 1);
        this.skippable = plugin.getConfig().getBoolean("roll.skippable", true);
        this.dark = plugin.getConfig().getBoolean("roll.dramatic-sky", true);
        this.fireworks = plugin.getConfig().getBoolean("roll.fireworks", true);
        this.interactive = plugin.getConfig().getBoolean("roll.interactive", true);
    }

    @Override
    public Player player() { return player; }

    // =====================================================================================
    //                                       THE PLACE
    // =====================================================================================

    @Override
    public void begin() {
        stand = player.getLocation();
        stand.setYaw(bestYaw());
        double rad = Math.toRadians(stand.getYaw());
        ahead = new Vector(-Math.sin(rad), 0, Math.cos(rad));
        back = ahead.clone().multiply(-1);
        right = new Vector(-ahead.getZ(), 0, ahead.getX());
        // (with roll.clear-view what stands in the way goes when the stones break out, so there is always room for them)
        boolean clear = plugin.getConfig().getBoolean("roll.clear-view", true);
        double far = clear ? FAR : clamp(open - 1.2, 3.2, FAR), near = Math.min(4.7, far * 0.76);
        Location spot = stand.clone().add(ahead.clone().multiply(near));
        spot.setYaw(0f);
        spot.setPitch(0f);
        if (clear) clearing = new Clearing(player, stand, ahead, right, far - 1.2, 7.4, 1.5);
        boolean buried = clear && !(spot.getBlock().isPassable() && spot.clone().add(0, 1, 0).getBlock().isPassable());
        if (buried) spot.setY(clearing.floor);
        ceiling = clear ? Clearing.HIGH : headroom(spot);
        // (with a high field of view everything in the world looks small; roll.size)
        double size = clamp(plugin.getConfig().getDouble("roll.size", 1.3), 0.6, 1.6);
        zoom = clamp(Math.min(size * near / 4.7, ceiling / 4.5), 0.5, size);
        mid = spot.clone().add(0, clamp(2.25 * zoom, 1.25, ceiling - 0.9), 0);
        base = buried ? spot.clone() : ground(spot);
        for (int i = 0; i < SEVEN; i++) {
            double a = (i - (SEVEN - 1) / 2.0) / ((SEVEN - 1) / 2.0) * SPREAD;
            Location l = stand.clone().add(ahead.clone().multiply(Math.cos(a) * far)).add(right.clone().multiply(Math.sin(a) * far));
            l.setYaw(0f);
            l.setPitch(0f);
            l.setY(base.getY());
            if (!buried) {
                Location g = ground(l);
                if (Math.abs(g.getY() - base.getY()) < 2.2) l = g;
            }
            places.add(l);
        }
        stand.setPitch(-4f);
        player.teleport(stand);

        bar = BossBar.bossBar(Component.text("The ground is listening...", PALE), 0f, BossBar.Color.WHITE, BossBar.Overlay.NOTCHED_6);
        player.showBossBar(bar);
        player.showTitle(Title.title(Component.text("⚔ THE TRIAL ⚔", GOLD).decoration(TextDecoration.BOLD, true),
                Component.text("Six will break. One is yours.", NamedTextColor.GRAY),
                Title.Times.times(Duration.ofMillis(300), Duration.ofMillis(1900), Duration.ofMillis(500))));
        if (dark) plugin.engine().night(player, 20 * 150);
        sound(Sound.BLOCK_BEACON_DEACTIVATE, 0.8f, 0.5f);
        runTaskTimer(plugin, 1L, 1L);
    }

    /** Which way to look so that there is room in front of the player: the way they look already, if possible. */
    private float bestYaw() {
        float look = player.getLocation().getYaw(), best = look;
        Location eye = player.getEyeLocation();
        double most = -1;
        for (int i = 0; i < 8; i++) {
            float yaw = look + (i + 1) / 2 * 45f * (i % 2 == 1 ? 1 : -1);
            double rad = Math.toRadians(yaw);
            Vector way = new Vector(-Math.sin(rad), 0, Math.cos(rad));
            double free = Math.min(clear(eye, way, 8.5), clear(eye.clone().add(0, -1, 0), way, 8.5));
            if (free > most + 0.01) {
                most = free;
                best = yaw;
            }
            if (free >= 8) break;
        }
        open = Math.max(0, most);
        return best;
    }

    /** How far it is to the next wall. */
    private static double clear(Location at, Vector way, double most) {
        RayTraceResult r = at.getWorld().rayTraceBlocks(at, way, most, FluidCollisionMode.NEVER, true);
        return r == null ? most : r.getHitPosition().distance(at.toVector());
    }

    private static double headroom(Location at) { return headroom(at, 7); }

    private static double headroom(Location at, double most) { return 1 + clear(at.clone().add(0, 1, 0), new Vector(0, 1, 0), most); }

    /** The ground there: a little higher or lower than the player stands, or as high as they stand if there is none. */
    private static Location ground(Location at) {
        RayTraceResult r = at.getWorld().rayTraceBlocks(at.clone().add(0, 1.2, 0), new Vector(0, -1, 0), 5.2, FluidCollisionMode.ALWAYS, true);
        Location l = at.clone();
        if (r != null) l.setY(r.getHitPosition().getY());
        return l;
    }

    // =====================================================================================
    //                                       THE CLOCK
    // =====================================================================================

    @Override
    public void run() {
        if (!player.isOnline()) {
            stop();
            cleanup();
            manager.finished(player);
            return;
        }
        advance();
        // (whatever the server sent again in the meantime, because of a click or somebody who builds there)
        if (blown && !done && ++since % 20 == 0) clearing.open();
    }

    private void advance() {
        // somebody (or something) took them away from here: they get their power where they are now
        if (away()) {
            finish();
            return;
        }
        age++;
        tick++;
        switch (phase) {
            case NIGHT -> nightTick();
            case RISE -> riseTick();
            case CHOOSE -> chooseTick();
            case STRUCK -> {
                look();
                bob();
                if (tick >= until) next();
            }
            case DUEL -> duelTick();
            case CRASH -> {
                if (tick >= until) come();
            }
            case COME -> {
                swing();
                if (tick >= until) enter(Phase.CHAINS, 0);
            }
            case CHAINS -> chainsTick();
            case CLIMB -> climbTick();
            case DARK -> darkTick();
            case NAME -> nameTick();
            case REVEAL -> revealTick();
            case HOME -> homeTick();
        }
        if (skippable && phase.ordinal() < Phase.NAME.ordinal() && age % 20 == 5) {
            player.sendActionBar(Component.text("Sneak to skip", NamedTextColor.DARK_GRAY));
        }
    }

    /** They aren't here anymore: they went through a portal, or somebody teleported them. */
    private boolean away() {
        Location now = player.getLocation();
        return now.getWorld() != base.getWorld() || now.distanceSquared(base) > 24 * 24;
    }

    private void enter(Phase next, int lasts) {
        phase = next;
        tick = 0;
        until = lasts;
        waited = 0;
    }

    /** A click (roll.interactive). One that comes a moment too early counts as soon as it can. */
    @Override
    public void press() {
        if (!interactive || done || away()) return;
        alone = 0;
        switch (phase) {
            case CHOOSE -> strike(aimed);
            case STRUCK -> eager = tick >= 3;
            case DUEL -> {
                if (tick >= 14) crash();
            }
            case CHAINS -> {
                if (tick >= 3) unchain();
                else eager = true;
            }
            default -> {
                // nothing to hit right now
            }
        }
    }

    /** The player sneaked: right to the moment when its name becomes clear. */
    @Override
    public void skip() {
        if (done || skipped || phase.ordinal() >= Phase.REVEAL.ordinal() || away()) return;
        skipped = true;
        epoch++;
        if (!blown) clear();
        if (phase == Phase.NAME) {
            reveal();
            return;
        }
        gone(prompt, 3);
        prompt = null;
        for (Seal s : new ArrayList<>(seals)) {
            fall(s);
            gone(s.orb, 4);
        }
        seals.clear();
        for (ItemDisplay d : chains) gone(d, 3);
        chains.clear();
        if (shown != result.rarity()) dress(result.rarity());
        name();
    }

    // =====================================================================================
    //                                     NIGHT AND STONES
    // =====================================================================================

    private void nightTick() {
        Location low = stand.clone();
        low.setY(ground(stand).getY());
        if (tick == 2) {
            // a circle around them, and one where the last one will be
            circle = dsp.carpet(low.clone().add(0, 0.05, 0), LightFont.Pic.FRAME, STARLIGHT, 190, 0f, 6.5f, 18, 0);
            scene.addAll(circle);
            Fx.expandingRing(plugin, low.clone().add(0, 0.1, 0), 7, 16, STARLIGHT, Color.WHITE);
        }
        if (tick == 4 || tick == 13 || tick == 21 || tick == 28) {
            // a heart under the ground, faster and faster
            float k = tick / 28f;
            sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1.2f + k * 0.4f, 0.55f + k * 0.25f);
            dsp.shockwave(low.clone().add(0, 0.2, 0), SEALED, 0.6, 3 + 4 * k, 18, 9, 0.2f);
            if (tick > 13) shake();
        }
        if (tick % 6 == 0) for (Location p : places) dsp.smoke(p.clone().add(some(0.5), 0.2, some(0.5)), DUST, 1f, 18);
        if (tick == 20) for (Location p : places) dsp.cracks(p.clone().add(0, 0.05, 0), SEALED, (float) (2.2 * zoom), 60);
        if (tick >= 32) {
            clear();
            loud(Sound.ITEM_MACE_SMASH_GROUND_HEAVY, 1.2f, 0.6f);
            shake();
            enter(Phase.RISE, 0);
        }
    }

    private double tall() { return 4.3 * Math.min(1.15, zoom) ; }

    /** The size of a seal on its stone. */
    private double big() { return 1.5 * zoom; }

    private void riseTick() {
        int middle = SEVEN / 2, done = 0;
        for (int i = 0; i < SEVEN; i++) {
            // the one in the middle first, then the others to both sides
            int start = 1 + Math.abs(i - middle) * 4;
            Location foot = places.get(i);
            Vector to = stand.toVector().subtract(foot.toVector()).setY(0).normalize();
            float yaw = (float) Math.atan2(to.getX(), to.getZ());
            if (tick == start) {
                double h = tall() * (1 - 0.05 * (Math.abs(i - middle) % 2));
                Location hidden = foot.clone().add(0, -h * 0.5 - 0.3, 0), at = foot.clone().add(to.clone().multiply(1.05)).add(0, Math.min(ceiling - 1, 1.55 + 0.32 * zoom + 0.16 * Math.abs(i - middle)), 0);
                ItemDisplay stone = own(dsp.thing(hidden, Thing.MONOLITH, STARLIGHT, turnTf(yaw, h))), orb = own(dsp.thing(at, Thing.SEAL, STARLIGHT, tiny()));
                if (stone == null || orb == null) continue;
                orb.setTeleportDuration(3);
                seals.add(new Seal(stone, orb, foot, at, yaw));
                dsp.glide(stone, foot.clone().add(0, h * 0.5 - 0.1, 0), 7, 1);
                debris(foot, 4, 0.7);
                for (int k = 0; k < 3; k++) dsp.smoke(foot.clone().add(some(0.8), 0.3, some(0.8)), DUST, 1.7f, 22);
                sound(Sound.ENTITY_WITHER_BREAK_BLOCK, 0.7f, 0.5f + 0.06f * Math.abs(i - middle));
                shake();
            }
            if (tick == start + 9) {
                Seal s = of(foot);
                if (s == null) continue;
                set(s.orb, turnTf(yaw, big()), 6);
                dsp.flash(s.at, STARLIGHT, 2.4f, 7);
                dsp.spark(s.foot.clone().add(0, tall(), 0), s.at, Color.WHITE, 235, 0.3f, 6);
                sound(Sound.BLOCK_END_PORTAL_FRAME_FILL, 0.9f, note(2 + Math.abs(i - middle) * 2));
            }
            if (tick >= start + 15) done++;
        }
        if (done < SEVEN) return;
        bar.name(Component.text("Strike them! One of them won't break", PALE).decoration(TextDecoration.BOLD, true));
        next();
    }

    private Seal of(Location foot) {
        for (Seal s : seals) if (s.foot == foot) return s;
        return null;
    }

    /** They bob up and down on their places. */
    private void bob() {
        if (tick % 4 != 0) return;
        for (int i = 0; i < seals.size(); i++) {
            Seal s = seals.get(i);
            if (s.orb.isValid()) dsp.glide(s.orb, s.at.clone().add(0, 0.09 * Math.sin(age * 0.13 + i * 1.7), 0), 5, 0);
        }
    }

    // =====================================================================================
    //                                       SIX OF THEM BREAK
    // =====================================================================================

    /** On to the next one: with two of them left it is a duel. */
    private void next() {
        if (seals.size() <= 2) {
            duel();
            return;
        }
        enter(Phase.CHOOSE, 0);
        if (interactive && prompt == null && broken == 0) {
            prompt = own(dsp.text(mid.clone().add(0, -0.95 * zoom, 0), Component.text("▶ ", GOLD).append(Component.text("LOOK AT ONE AND CLICK", NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true))
                    .append(Component.text(" ◀", GOLD)), 0.01f, Display.Billboard.CENTER, 0));
            if (prompt != null) dsp.animate(prompt, scaleTf(1.1 * zoom), 4, 1);
        }
        look();
        if (!eager) return;
        eager = false;
        strike(aimed);
    }

    /** The one closest to where they look is lit up. */
    private void look() {
        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection();
        Seal best = null;
        double most = -2;
        for (Seal s : seals) {
            double on = s.at.toVector().subtract(eye.toVector()).normalize().dot(dir);
            if (on <= most) continue;
            most = on;
            best = s;
        }
        if (best == aimed) return;
        for (Seal s : new Seal[]{aimed, best}) {
            if (s == null || !s.orb.isValid() || !seals.contains(s)) continue;
            boolean on = s == best;
            set(s.orb, turnTf(s.yaw, big() * (on ? 1.24 : 1)), 3);
            if (plugin.getConfig().getBoolean("vfx.glow-outlines", true)) {
                s.orb.setGlowing(on);
                s.orb.setGlowColorOverride(STARLIGHT);
            }
        }
        if (best != null && aimed != null && phase == Phase.CHOOSE) sound(Sound.BLOCK_NOTE_BLOCK_HAT, 0.35f, 1.3f);
        aimed = best;
    }

    private void chooseTick() {
        look();
        bob();
        waited++;
        if (!interactive ? waited >= 9 : waited >= (broken == 0 ? WAIT_FIRST : alone > 0 ? 16 : WAIT)) {
            alone++;
            strike(interactive || seals.isEmpty() ? aimed : seals.get(ThreadLocalRandom.current().nextInt(seals.size())));
        }
    }

    /** Lightning strikes one of them, and it breaks: that power is lost. */
    private void strike(Seal s) {
        if (s == null) s = seals.isEmpty() ? null : seals.get(0);
        if (s == null) return;
        gone(prompt, 3);
        prompt = null;
        seals.remove(s);
        aimed = null;
        Power was = lost.get(broken % lost.size());
        broken++;
        enter(Phase.STRUCK, broken < 3 ? 12 : 10);
        bar.progress(Math.min(1f, broken / 6f));
        Theme t = was.theme(), r = LIGHT[was.rarity().ordinal()];
        // out of their hand, and out of the sky
        Location hand = player.getEyeLocation().add(right.clone().multiply(0.5)).add(0, -0.45, 0).add(player.getEyeLocation().getDirection().multiply(0.7));
        Vector way = s.at.toVector().subtract(hand.toVector());
        dsp.beam(hand, way, way.length(), STARLIGHT, 220, 0.24f, 6);
        dsp.beam(hand, way, way.length(), Color.WHITE, 255, 0.08f, 5);
        dsp.strike(s.foot, STARLIGHT, Color.WHITE, 0.4f, 16, 7);
        burst(s.at, SEALED, 1);
        dsp.remove(s.orb);
        shake();
        loud(Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.9f, 1.1f);
        sound(Sound.BLOCK_GLASS_BREAK, 1f, 0.6f);
        sound(Sound.BLOCK_ANVIL_LAND, 0.4f, 0.5f + 0.05f * broken);
        // for a moment they see what they lose
        ItemDisplay orb = own(dsp.orb(s.at, was, 0.02f, 24, new Quaternionf().rotationY(s.yaw)));
        if (orb != null) dsp.animate(orb, Displays.orbTf(new Quaternionf().rotationY(s.yaw), (float) (1.55 * zoom)), 4, 1);
        TextDisplay name = own(dsp.text(s.at.clone().add(0, 1.02 * zoom, 0), Component.text(was.displayName().toUpperCase(Locale.ROOT), readable(t.primary())).decoration(TextDecoration.BOLD, true)
                .append(Component.newline()).append(Component.text(was.rarity().label(), clear(was.rarity())).decoration(TextDecoration.BOLD, false)), 0.01f, Display.Billboard.CENTER, 30));
        if (name != null) dsp.animate(name, scaleTf(1.15 * zoom), 3, 1);
        sound(was.theme().cast(), 0.5f, 1.2f);
        Seal gone = s;
        fall(gone);
        after(15, () -> {
            // and then it is gone, and its light goes to those that are left
            if (orb != null) dsp.animate(orb, tiny(), 4, 0);
            if (name != null) dsp.animate(name, scaleTf(0.01), 6, 4);
            dsp.burst(gone.at, t, 14, 1.6, 9);
            dsp.flash(gone.at, t.primary(), 2f, 6);
            sound(Sound.BLOCK_CONDUIT_DEACTIVATE, 0.7f, 1.1f);
            for (Seal o : seals) {
                for (int i = 0; i < 3; i++) dsp.spark(gone.at.clone().add(some(0.5), some(0.5), some(0.5)), o.at, i == 0 ? r.primary() : i == 1 ? t.primary() : t.accent(), 235, 0.24f, 6 + i * 2);
            }
        });
        after(23, () -> {
            for (Seal o : seals) if (o.orb.isValid()) dsp.flash(o.at, STARLIGHT, 1.7f, 5);
        });
    }

    /** Pieces of a seal fly off. */
    private void burst(Location at, Theme t, double hard) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        dsp.flash(at, Color.WHITE, (float) (3.4 * hard), 5);
        dsp.burst(at, t, 12, 1.7 * hard, 9);
        dsp.pulse(at, t.primary(), 0.5f, (float) (12 * hard), 230, 7, 1, 9);
        for (int i = 0; i < 7; i++) {
            Vector v = sphere(r, 1);
            float s = (float) ((0.42 + r.nextDouble(0.4)) * zoom * hard);
            ItemDisplay d = own(dsp.thing(at, Thing.SEAL_PIECE, STARLIGHT, new Transformation(new Vector3f(), toward(v.toVector3f()), new Vector3f(s), new Quaternionf())));
            if (d == null) continue;
            Vector3f out = v.clone().multiply((1.4 + r.nextDouble(1.6)) * hard).toVector3f().add(0, 0.5f, 0), low = new Vector3f(out).mul(1.5f).add(0, (float) (-1.6 - at.getY() + base.getY() + 0.6), 0);
            Quaternionf q = toward(v.toVector3f()).rotateXYZ(r.nextFloat() * 3, r.nextFloat() * 3, 0);
            dsp.animate(d, new Transformation(out, q, new Vector3f(s), new Quaternionf()), 5, 1);
            dsp.animate(d, new Transformation(low, new Quaternionf(q).rotateXYZ(1.4f, 0.8f, 1), new Vector3f(0.01f), new Quaternionf()), 11, 6);
            dsp.until(d, 19);
        }
    }

    /** Its stone cracks and sinks back into the ground. */
    private void fall(Seal s) {
        if (!s.stone.isValid()) return;
        Quaternionf q = new Quaternionf().rotationY(s.yaw).rotateX(-0.16f).rotateZ((float) some(0.2));
        Transformation t = s.stone.getTransformation();
        dsp.animate(s.stone, new Transformation(new Vector3f(), q, new Vector3f(t.getScale()), new Quaternionf()), 8, 1);
        dsp.glide(s.stone, s.stone.getLocation().add(0, -tall() - 0.4, 0), 18, 2);
        dsp.until(s.stone, 22);
        for (int i = 0; i < 3; i++) dsp.smoke(s.foot.clone().add(some(0.7), 0.3 + i * 0.5, some(0.7)), DUST, 1.5f, 20);
    }

    // =====================================================================================
    //                                       THE DUEL
    // =====================================================================================

    /** The last two leave their stones and come closer. */
    private void duel() {
        if (seals.size() < 2) {
            come();
            return;
        }
        enter(Phase.DUEL, 0);
        eager = false;
        for (Seal s : seals) {
            fall(s);
            s.orb.setGlowing(false);
            s.orb.setTeleportDuration(3);
        }
        slam(Component.text("ONE OF THEM IS YOURS", GOLD).decoration(TextDecoration.BOLD, true), 1.25);
        bar.name(Component.text("The last two", GOLD).decoration(TextDecoration.BOLD, true));
        bar.progress(1f);
        sound(Sound.BLOCK_BELL_RESONATE, 1f, 0.6f);
        sound(Sound.ENTITY_PHANTOM_SWOOP, 1f, 0.6f);
        clear();
    }

    private void duelTick() {
        // around each other, faster and faster, and closer and closer
        double u = Math.min(1, tick / 12.0), fast = 0.09 + Math.min(0.24, tick * 0.004), far = (2.2 - Math.min(0.75, tick * 0.012)) * zoom;
        angle += fast;
        for (int i = 0; i < seals.size(); i++) {
            Seal s = seals.get(i);
            double a = angle + i * Math.PI;
            Location to = mid.clone().add(right.clone().multiply(Math.cos(a) * far)).add(ahead.clone().multiply(Math.sin(a) * far * 0.5)).add(0, Math.sin(a * 2) * 0.22, 0);
            Location at = between(s.at, to, u * u * (3 - 2 * u));
            if (s.orb.isValid()) {
                s.orb.teleport(at);
                if (tick % 3 == 0) set(s.orb, new Transformation(new Vector3f(), new Quaternionf().rotationY((float) (a * 2)).rotateX((float) a), new Vector3f((float) (big() * 1.15)), new Quaternionf()), 3);
            }
            if (tick % 2 == 0) dsp.sprite(at, i == 0 ? Color.fromRGB(0x7EC8FF) : Color.fromRGB(0xFF8A5C), 230, 0.42f, 11);
        }
        if (tick > 12 && tick % 5 == 0) {
            Fx.bolt(seals.get(0).orb.getLocation(), seals.get(1).orb.getLocation(), tick % 10 == 0 ? Color.WHITE : STARLIGHT, 0.9f, 0.4);
            sound(Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 0.8f, Math.min(1.6f, 0.6f + tick * 0.014f));
        }
        if (tick == 14 && interactive) {
            prompt = own(dsp.text(mid.clone().add(0, -1.45 * zoom, 0).add(back.clone().multiply(0.8)), Component.text("▶ ", GOLD).append(Component.text("CLICK!", NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true))
                    .append(Component.text(" ◀", GOLD)), 0.01f, Display.Billboard.CENTER, 0));
            if (prompt != null) dsp.animate(prompt, scaleTf(1.3 * zoom), 4, 1);
        }
        if (tick >= (interactive ? 72 : 30)) crash();
    }

    /** They crash into each other, and one of them is still there. */
    private void crash() {
        gone(prompt, 2);
        gone(banner, 3);
        prompt = null;
        banner = null;
        enter(Phase.CRASH, 16);
        Seal winner = seals.get(0), loser = seals.get(1);
        for (Seal s : seals) if (s.orb.isValid()) dsp.glide(s.orb, mid, 3, 0);
        sound(Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 0.5f);
        after(4, () -> {
            Power was = lost.get(broken % lost.size());
            broken++;
            dsp.remove(loser.orb);
            burst(mid, SEALED, 1.7);
            dsp.flash(mid, Color.WHITE, 9f, 7);
            dsp.shockwave(mid, SEALED, 0.4, 6.5, 32, 11, 0.4f);
            dsp.shockwave(base.clone().add(0, 0.2, 0), SEALED, 0.4, 7, 28, 12, 0.3f);
            Fx.expandingRing(plugin, base.clone().add(0, 0.1, 0), 6, 12, STARLIGHT, Color.WHITE);
            shake();
            loud(Sound.ENTITY_GENERIC_EXPLODE, 0.9f, 0.7f);
            loud(Sound.ITEM_MACE_SMASH_GROUND_HEAVY, 1.4f, 0.8f);
            debris(base, 8, 0.8);
            slam(Component.text(was.displayName().toUpperCase(Locale.ROOT), readable(was.theme().primary())).decoration(TextDecoration.BOLD, true)
                    .append(Component.text(" broke.", NamedTextColor.WHITE).decoration(TextDecoration.BOLD, false)), 1.05);
            if (winner.orb.isValid()) set(winner.orb, turnTf(0, big() * 1.25), 3);
        });
    }

    // =====================================================================================
    //                                       THREE CHAINS
    // =====================================================================================

    /** This one is theirs. It comes to them, and there are chains around it. */
    private void come() {
        enter(Phase.COME, 18);
        gone(banner, 5);
        banner = null;
        if (hero == null) {
            hero = seals.isEmpty() ? own(dsp.thing(mid, Thing.SEAL, STARLIGHT, tiny())) : seals.get(0).orb;
            seals.clear();
        }
        if (hero != null && hero.isValid()) {
            dsp.glide(hero, mid, 6, 0);
            set(hero, turnTf(face(), 2.35 * zoom), 9);
        }
        for (int i = 0; i < CHAINS; i++) {
            ItemDisplay d = own(dsp.thing(mid, Thing.SHACKLE, STARLIGHT, new Transformation(new Vector3f(), ringed(i, 0), new Vector3f((float) (4.6 * zoom)), new Quaternionf())));
            if (d == null) continue;
            chains.add(d);
            dsp.animate(d, new Transformation(new Vector3f(), ringed(i, 1), new Vector3f((float) ((3.5 + 0.35 * i) * zoom)), new Quaternionf()), 8, 1 + i * 3);
            int k = i;
            after(9 + i * 3, () -> {
                sound(Sound.BLOCK_CHAIN_PLACE, 1f, 0.7f - 0.1f * k);
                sound(Sound.BLOCK_ANVIL_LAND, 0.35f, 1.1f - 0.2f * k);
            });
        }
        shine(SEALED, 6);
        bar.name(Component.text("This one didn't break. It is yours", GOLD).decoration(TextDecoration.BOLD, true));
        bar.progress(0f);
        sound(Sound.BLOCK_BEACON_ACTIVATE, 0.9f, 0.6f);
        after(12, () -> {
            if (!interactive || prompt != null || phase.ordinal() > Phase.CHAINS.ordinal()) return;
            prompt = own(dsp.text(mid.clone().add(0, -1.72 * zoom, 0).add(back.clone().multiply(0.9)), Component.text("▶ ", GOLD).append(Component.text("BREAK ITS CHAINS", NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true))
                    .append(Component.text(" ◀", GOLD)), 0.01f, Display.Billboard.CENTER, 0));
            if (prompt != null) dsp.animate(prompt, scaleTf(1.15 * zoom), 4, 1);
        });
    }

    /** Which way things in the middle look: at the player. */
    private float face() { return (float) Math.atan2(back.getX(), back.getZ()); }

    /** How a chain lies around it: every one leans to another side. */
    private Quaternionf ringed(int i, double turn) {
        return new Quaternionf().rotationY(face()).rotateZ((float) (i * Math.PI / 3 + 0.5)).rotateX(0.35f).rotateY((float) turn);
    }

    private void swing() {
        if (tick % 6 != 0 || hero == null) return;
        for (int i = 0; i < chains.size(); i++) {
            ItemDisplay d = chains.get(i);
            if (d.isValid()) set(d, new Transformation(new Vector3f(), ringed(i, 1 + age * 0.02 * (i % 2 == 0 ? 1 : -1)), new Vector3f((float) ((3.5 + 0.35 * i) * zoom)), new Quaternionf()), 6);
        }
        if (hero.isValid()) set(hero, new Transformation(new Vector3f(), new Quaternionf().rotationY(face() + (float) some(0.09 + 0.05 * freed)).rotateX((float) some(0.09)), new Vector3f((float) (2.35 * zoom)), new Quaternionf()), 6);
        if (tick % 12 == 0) sound(Sound.ENTITY_WARDEN_HEARTBEAT, 0.8f, 0.7f + 0.15f * freed);
    }

    private void chainsTick() {
        swing();
        waited++;
        if (eager && tick >= 3) {
            eager = false;
            unchain();
            return;
        }
        if (!interactive ? waited >= 11 : waited >= (freed == 0 ? WAIT : alone > 0 ? 16 : WAIT)) {
            alone++;
            unchain();
        }
    }

    /** One chain less. With the last one its shell goes too. */
    private void unchain() {
        if (chains.isEmpty()) {
            free();
            return;
        }
        ItemDisplay d = chains.remove(chains.size() - 1);
        freed++;
        bar.progress(freed / (float) CHAINS);
        dsp.animate(d, new Transformation(new Vector3f(), new Quaternionf(d.getTransformation().getLeftRotation()), new Vector3f((float) (5 * zoom)), new Quaternionf()), 4, 0);
        dsp.until(d, 5);
        ThreadLocalRandom r = ThreadLocalRandom.current();
        for (int i = 0; i < 9; i++) {
            // its links fly off
            Vector v = sphere(r, 1);
            float s = (float) (0.5 * zoom);
            ItemDisplay link = own(dsp.thing(mid.clone().add(v.clone().multiply(1.5 * zoom)), Thing.LINK, STARLIGHT, new Transformation(new Vector3f(), toward(v.toVector3f()), new Vector3f(s), new Quaternionf())));
            if (link == null) continue;
            Vector3f out = v.multiply(1.6 + r.nextDouble(1.8)).toVector3f();
            dsp.animate(link, new Transformation(out.add(0, -0.7f, 0), new Quaternionf().rotationXYZ(r.nextFloat() * 5, r.nextFloat() * 5, 0), new Vector3f(0.01f), new Quaternionf()), 12, 1);
            dsp.until(link, 14);
        }
        dsp.flash(mid, STARLIGHT, 3.4f + freed, 6);
        dsp.shockwave(mid, SEALED, 0.6, 3 + freed, 18, 8, 0.26f);
        dsp.burst(mid, SEALED, 10 + 4 * freed, 1.8, 10);
        shake();
        loud(Sound.ENTITY_ITEM_BREAK, 1.2f, 0.5f);
        sound(Sound.BLOCK_ANVIL_LAND, 0.7f, 0.6f + 0.18f * freed);
        sound(Sound.BLOCK_CHAIN_PLACE, 1f, 0.5f);
        shine(SEALED, 6 + 4 * freed);
        if (hero != null && hero.isValid()) {
            set(hero, turnTf(face(), 2.75 * zoom), 2);
            // (whoever clicks very fast has freed it by then: 4.6.1)
            after(3, () -> {
                if (hero != null && hero.isValid()) set(hero, turnTf(face(), 2.35 * zoom), 4);
            });
        }
        if (chains.isEmpty()) {
            enter(Phase.CHAINS, 0);
            waited = -999;
            gone(prompt, 3);
            prompt = null;
            after(9, this::free);
        } else {
            enter(Phase.CHAINS, 0);
        }
    }

    /** The shell bursts, and what is left is light: grey, like Common. */
    private void free() {
        if (phase.ordinal() > Phase.CHAINS.ordinal()) return;
        gone(prompt, 3);
        prompt = null;
        burst(mid, SEALED, 1.9);
        dress(Rarity.COMMON);
    }

    // =====================================================================================
    //                                       HOW RARE IS IT?
    // =====================================================================================

    /** The light flares up in a rarity. */
    private void dress(Rarity r) {
        if (hero != null) {
            dsp.remove(hero);
            hero = null;
        }
        shown = r;
        int rank = r.ordinal();
        Theme t = LIGHT[rank];
        double size = size(r);
        if (core == null || !core.isValid()) core = own(dsp.thing(mid, CORES[rank], t.primary(), tiny()));
        else core.setItemStack(Heads.of(CORES[rank], t.primary().asRGB()));
        pump(size * 1.5, 3);
        after(3, () -> pump(size, 5));
        dsp.flash(mid, Color.WHITE, 5f + rank, 6);
        dsp.flash(mid, t.primary(), 5f + 1.3f * rank, 11);
        dsp.shockwave(mid, t, 0.4, 3.6 + 1.1 * rank, 20 + 5 * rank, 10, 0.3f);
        dsp.burst(mid, t, 14 + 6 * rank, 2 + 0.35 * rank, 12);
        Fx.expandingRing(plugin, base.clone().add(0, 0.1, 0), 4 + rank, 10, t.primary(), t.accent());
        for (TextDisplay d : circle) dsp.tint(d, t.primary());
        shine(t, 7 + 2 * rank);
        shake();
        if (skipped) return;
        slam(Component.text(r.label().toUpperCase(Locale.ROOT), clear(r)).decoration(TextDecoration.BOLD, true), 1.55 + 0.17 * rank);
        bar.name(r.display());
        bar.color(barColor(r));
        bar.progress((rank + 1) / 6f);
        loud(Sound.ITEM_MACE_SMASH_GROUND_HEAVY, 0.7f + 0.15f * rank, 1.25f - 0.12f * rank);
        sound(Sound.BLOCK_BELL_RESONATE, 0.8f, 1f - 0.08f * rank);
        chord(Sound.BLOCK_NOTE_BLOCK_BELL, 0.9f, rank);
        if (rank >= Rarity.LEGENDARY.ordinal()) {
            loud(rank == Rarity.LEGENDARY.ordinal() ? Sound.ENTITY_ENDER_DRAGON_GROWL : Sound.ENTITY_WITHER_SPAWN, 0.6f, rank == Rarity.LEGENDARY.ordinal() ? 0.8f : 0.7f);
            dsp.pillar(base.clone(), t.primary(), 120, 1 + 0.3f * (rank - 3), 24f, 4, 26);
            for (Location p : places) dsp.pillar(p, t.primary(), 150, 0.35f, 9f, 5, 24);
            if (rank >= Rarity.MYTHIC.ordinal()) nearby(r);
        }
        if (r == Rarity.SECRET) {
            if (dark) {
                player.setPlayerWeather(WeatherType.DOWNFALL);
                stormy = true;
            }
            for (Location p : places) dsp.strike(p, Displays.VOID_BLACK, t.primary(), 0.5f, 18, 10);
            loud(Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.2f, 0.6f);
        }
        enter(Phase.CLIMB, BREATH[rank]);
    }

    /** How big the light is in a rarity. */
    private double size(Rarity r) { return (1.5 + 0.2 * r.ordinal()) * zoom; }

    /** The light has this size now, in so many ticks, and turns a little on the way. */
    private void pump(double size, int ticks) {
        if (core == null || !core.isValid()) return;
        angle += 0.05 * ticks;
        set(core, new Transformation(new Vector3f(), new Quaternionf().rotationX(0.3f).rotateY((float) angle), new Vector3f((float) size), new Quaternionf()), ticks);
    }

    /** It holds its breath: is that all? */
    private void climbTick() {
        int rank = shown.ordinal();
        double size = size(shown);
        Theme t = LIGHT[rank];
        if (tick < 9 && tick > 3 && tick % 3 == 0) pump(size, 3);
        if (tick == 9) {
            clearShafts(6);
            sound(Sound.BLOCK_BEACON_AMBIENT, 1f, 0.6f);
        }
        if (tick > 8) {
            // it gets smaller, and trembles, and everything flies into it
            double u = (tick - 8) / (double) Math.max(1, until - 8);
            if (tick % 2 == 0) pump(size * (1 - 0.42 * u + some(0.05 * u)), 2);
            if (tick % 2 == 0) {
                Vector v = sphere(ThreadLocalRandom.current(), 3 * zoom);
                dsp.spark(mid.clone().add(v), mid, tick % 4 == 0 ? Color.WHITE : t.primary(), 235, 0.22f, 7);
            }
            if (tick % 4 == 0) sound(Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 0.6f + 0.4f * (float) u, 0.6f + 0.7f * (float) u);
        }
        if (tick < until) return;
        if (shown == result.rarity()) name();
        else if (shown == Rarity.MYTHIC) goDark();
        else dress(Rarity.values()[rank + 1]);
    }

    /** After Mythic: it goes out. Everything goes out. */
    private void goDark() {
        enter(Phase.DARK, 34);
        gone(banner, 2);
        banner = null;
        clearShafts(2);
        pump(0.05, 3);
        for (TextDisplay d : circle) dsp.tint(d, Color.fromRGB(0x120A1E));
        sound(Sound.BLOCK_BEACON_DEACTIVATE, 1.2f, 0.5f);
        sound(Sound.BLOCK_CONDUIT_DEACTIVATE, 1f, 0.5f);
        bar.name(Component.text("...", NamedTextColor.DARK_GRAY));
        bar.progress(0f);
    }

    private void darkTick() {
        if (tick == 12 || tick == 22 || tick == 29) sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1.6f, 0.5f);
        if (tick == 16) sound(Sound.ENTITY_ELDER_GUARDIAN_AMBIENT, 0.8f, 0.5f);
        if (tick > 20 && tick % 2 == 0) {
            Vector v = sphere(ThreadLocalRandom.current(), 4 * zoom);
            dsp.spark(mid.clone().add(v), mid, tick % 4 == 0 ? Color.fromRGB(0xB026FF) : Displays.VOID_BLACK, 240, 0.3f, 7);
        }
        if (tick == 26) dsp.voidHole(mid, LIGHT[Rarity.SECRET.ordinal()], 2.4f, 14);
        if (tick >= until) dress(Rarity.SECRET);
    }

    // =====================================================================================
    //                                       ITS NAME
    // =====================================================================================

    /** Its name is there, but nobody can read it yet. */
    private void name() {
        gone(banner, 4);
        banner = null;
        letters = 0;
        int n = result.displayName().length();
        enter(Phase.NAME, skipped ? 6 + n : 10 + 4 * n);
        label = own(dsp.text(namePoint(), nameText(0, -1), 0.01f, Display.Billboard.CENTER, 0));
        if (label != null) dsp.animate(label, scaleTf(nameSize()), 5, 1);
        bar.name(Component.text("Who are you?", PALE).decoration(TextDecoration.BOLD, true));
        bar.progress(0f);
        shine(LIGHT[result.rarity().ordinal()], 8);
        sound(Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1f, 0.6f);
    }

    private void nameTick() {
        int n = result.displayName().length(), every = skipped ? 1 : 4, start = skipped ? 4 : 8;
        double size = size(result.rarity());
        if (tick % 4 == 0) pump(size * (tick % 8 == 0 ? 1.12 : 0.92), 4);
        if (tick % 22 == 6) turnShafts(22);
        if (tick >= start && (tick - start) % every == 0 && letters < n) {
            // one letter after the other
            letters++;
            if (label != null && label.isValid()) label.text(nameText(letters, letters - 1));
            bar.progress(Math.min(1f, letters / (float) n));
            sound(Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 1f, 0.6f + 0.8f * letters / n);
            sound(Sound.BLOCK_AMETHYST_CLUSTER_PLACE, 0.9f, note(Math.min(14, 2 + letters)));
            Location l = namePoint().add(right.clone().multiply((letters - 0.5 - n / 2.0) * 0.15 * nameSize()));
            dsp.flash(l, Color.WHITE, 1.1f, 4);
            for (int i = 0; i < 3; i++) dsp.spark(l, l.clone().add(some(0.8), some(0.8), some(0.5)), i == 0 ? Color.WHITE : LIGHT[result.rarity().ordinal()].primary(), 235, 0.14f, 7);
        }
        if (tick >= until) reveal();
    }

    // =====================================================================================
    //                                       THE POWER
    // =====================================================================================

    /** It bursts out of the light. */
    private void reveal() {
        enter(Phase.REVEAL, 0);
        Theme t = result.theme();
        Rarity r = result.rarity();
        int rank = r.ordinal();
        Location at = heart();
        if (core != null) dsp.remove(core);
        core = null;
        for (int i = 0; i < 12; i++) {
            // the light breaks into pieces of itself
            Vector v = sphere(ThreadLocalRandom.current(), 1);
            ItemDisplay d = own(dsp.thing(at, CORES[rank], t.primary(), new Transformation(new Vector3f(), new Quaternionf(), new Vector3f((float) (0.5 * zoom)), new Quaternionf())));
            if (d == null) continue;
            dsp.animate(d, new Transformation(v.multiply(2.6 + 0.3 * rank).toVector3f(), new Quaternionf().rotationXYZ(i, i * 2, 0), new Vector3f(0.01f), new Quaternionf()), 13, 1);
            dsp.until(d, 15);
        }
        if (hero != null) dsp.remove(hero);
        hero = own(dsp.orb(at, result, 0.02f, 0, new Quaternionf()));
        if (hero != null) {
            dsp.animate(hero, Displays.frontTf(new Quaternionf(), (float) (3 * zoom)), 4, 1);
            dsp.animate(hero, Displays.frontTf(new Quaternionf(), (float) (HERO * zoom)), 6, 5);
            if (plugin.getConfig().getBoolean("vfx.glow-outlines", true)) {
                hero.setGlowing(true);
                hero.setGlowColorOverride(t.rawPrimary());
            }
        }
        for (TextDisplay d : circle) dsp.tint(d, t.primary());
        dsp.flash(at, Color.WHITE, 9f, 8);
        dsp.flash(at, t.primary(), 7f, 13);
        dsp.shockwave(at, t, 0.4, 7, 38, 12, 0.38f);
        dsp.shockwave(base.clone().add(0, 0.2, 0), t, 0.5, 9, 34, 14, 0.3f);
        dsp.burst(at, t, 40, 3.6, 16);
        floor(rank);
        dsp.cracks(base.clone().add(0, 0.06, 0), t, (float) (4.6 * zoom), 120);
        dsp.lamp(base.clone().add(0, 1.2, 0), 15, 110);
        after(11, () -> dsp.wave(base.clone(), 2, 6, 9));
        shine(t, 9 + 2 * rank);
        shake();
        loud(Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
        loud(t.cast(), 1.1f, 0.9f);
        loud(Sound.ENTITY_GENERIC_EXPLODE, 0.6f, 0.8f);
        fanfare(Sound.BLOCK_NOTE_BLOCK_BELL, 3 + rank);
        if (result.grand()) dsp.voidHole(at.clone().add(ahead.clone().multiply(1.5)), t, 3.2f, 60);
        // where the stones stood there are lights in its colours now
        for (int i = 0; i < places.size(); i++) {
            Location p = places.get(i);
            Color c = i % 2 == 0 ? t.primary() : t.accent();
            after(2 + Math.abs(i - SEVEN / 2) * 3, () -> {
                dsp.pillar(p, c, 170, 0.5f, (float) Math.min(16, 5 + 2.4 * rank), 5, 58);
                dsp.shockwave(p.clone().add(0, 0.2, 0), t, 0.2, 1.6, 8, 8, 0.2f);
                sound(Sound.BLOCK_BEACON_POWER_SELECT, 0.5f, note(4 + ThreadLocalRandom.current().nextInt(6)));
            });
        }
        if (rank >= Rarity.LEGENDARY.ordinal()) {
            dsp.pillar(base.clone(), t.primary(), 130, 1.3f + 0.4f * (rank - 3), 24f, 4, 44);
            dsp.pillar(base.clone(), t.accent(), 235, 0.4f, 26f, 3, 38);
            shower(t);
        }
        // its name is as big as the world for a moment, and slams down
        if (label == null || !label.isValid()) label = own(dsp.text(namePoint(), nameText(99, -1), 0.01f, Display.Billboard.CENTER, 0));
        if (label != null) {
            label.text(nameText(99, -1));
            set(label, scaleTf(7 * zoom), 0);
            dsp.animate(label, scaleTf(nameSize()), 4, 1);
        }
        after(5, () -> {
            shake();
            sound(Sound.ENTITY_IRON_GOLEM_ATTACK, 0.8f, 0.6f);
            sound(Sound.BLOCK_BELL_RESONATE, 0.9f, 0.8f);
        });
        int n = result.displayName().length();
        for (int i = 0; i <= n; i++) {
            int k = i;
            after(12 + i, () -> {
                if (label != null && label.isValid()) label.text(nameText(99, k < n ? k : -1));
            });
        }
        bar.name(result.title());
        bar.color(barColor(r));
        bar.progress(1f);
        moons();
        giant(t);
    }

    /** The ground around it turns into what is worth as much as it: stone, lapis, amethyst, gold, redstone, or something out of the Nether that weeps (4.5.0). */
    private void floor(int rank) {
        if (floor != null) return;
        floor = dsp.coat();
        BlockData what = FLOOR[rank].createBlockData();
        double r = 4.5 + 0.7 * rank;
        int reach = (int) Math.ceil(r);
        Map<Integer, List<Location>> rings = new TreeMap<>();
        for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) {
            Location l = new Location(base.getWorld(), base.getBlockX() + x + 0.5, base.getY() + 0.1, base.getBlockZ() + z + 0.5);
            double far = Math.hypot(l.getX() - base.getX(), l.getZ() - base.getZ());
            // (its edge is ragged, and a wall stays a wall)
            if (far > r || far > r - 1.3 && ThreadLocalRandom.current().nextInt(5) < 2 || l.getBlock().getType().isOccluding()) continue;
            // (what breaks in this very moment is new already)
            if (far < 3.4) floor.add(l, what);
            else rings.computeIfAbsent((int) (far * 1.5) - 3, k -> new ArrayList<>()).add(l);
        }
        rings.forEach((when, all) -> after(when, () -> {
            if (floor != null) for (Location l : all) floor.add(l, what);
        }));
    }

    /** Something that belongs to it stands behind it, as big as a house. */
    private void giant(Theme t) {
        Thing[] own = things(result);
        Location foot = base.clone().add(ahead.clone().multiply(FAR * 0.72));
        double size = Math.min(9, (headroom(foot, 14) - 0.4) * 0.92);
        if (blown) size = Math.min(size, 6.4);
        if (own.length == 0 || size < 2.5) return;
        Location at = foot.clone().add(0, size * 0.5, 0);
        giant = own(dsp.thing(at.clone().add(0, -size * 1.1, 0), own[0], t.primary(), turnTf(face(), size)));
        if (giant == null) return;
        dsp.glide(giant, at, 12, 1);
        for (int i = 0; i < 5; i++) dsp.smoke(foot.clone().add(some(2), 0.4, some(2)), t.secondary(), 2.4f, 26);
    }

    private void revealTick() {
        Theme t = result.theme();
        Rarity r = result.rarity();
        int rank = r.ordinal(), skills = skipped ? 18 : 28, over = skills + (skipped ? 36 : 66);
        if (tick % 3 == 0) orbit(tick < over ? 1 : Math.max(0, 1 - (tick - over) / 12.0));
        if (tick % 22 == 6) turnShafts(22);
        if (giant != null && giant.isValid() && tick % 10 == 0 && tick < over) set(giant, new Transformation(new Vector3f(), new Quaternionf().rotationY(face() + (float) Math.sin(tick * 0.06) * 0.3f), new Vector3f(giant.getTransformation().getScale()), new Quaternionf()), 10);
        // the stars of its rarity light up, one after the other
        if (tick >= 9 && tick <= 9 + 3 * r.stars() && (tick - 9) % 3 == 0) stars((tick - 9) / 3);
        if (tick == 12 + 3 * r.stars()) {
            String one = manager.oneIn(r);
            if (!one.isEmpty()) {
                odds = own(dsp.text(namePoint().add(0, -0.64 * zoom, 0), Component.text(one, NamedTextColor.GRAY), 0.01f, Display.Billboard.CENTER, 0));
                if (odds != null) dsp.animate(odds, scaleTf(0.85 * zoom), 5, 1);
            }
        }
        // its abilities come out of it: two at its sides, the ultimate on top
        for (int slot = 1; slot <= Power.SLOTS; slot++) if (tick == skills + 6 * (slot - 1)) skill(slot);
        if (tick % 5 == 0 && tick < over) {
            ThreadLocalRandom q = ThreadLocalRandom.current();
            dsp.sprite(heart().add(sphere(q, 1.3 * zoom)), q.nextBoolean() ? t.primary() : t.accent(), 230, 0.2f, 12);
        }
        int shots = !fireworks ? 0 : skipped ? (FIREWORKS[rank] + 1) / 2 : FIREWORKS[rank];
        if (tick >= 6 && (tick - 6) % 7 == 0 && (tick - 6) / 7 < shots) firework((tick - 6) / 7);
        if (fireworks && tick > 2 && tick <= 26 && tick % 2 == 0) glitter(Math.max(1, GLITTER[rank] / 12));

        // and then it takes everything in
        if (tick == over) {
            gone(banner, 6);
            banner = null;
            gone(odds, 5);
            odds = null;
            clearShafts(8);
            for (int i = 0; i < this.skills.size(); i++) absorb(this.skills.get(i), 5, 1 + i / 2 * 3);
            absorb(giant, 9, 1);
            sound(Sound.BLOCK_TRIAL_SPAWNER_ABOUT_TO_SPAWN_ITEM, 0.9f, 0.8f);
        }
        if (tick > over && tick <= over + 14 && tick % 2 == 0) {
            int k = (tick - over) / 2;
            for (Location p : places) dsp.spark(p.clone().add(0, 0.5 + 0.5 * k, 0), heart(), k % 2 == 0 ? t.primary() : t.accent(), 235, 0.25f, 6);
            sound(Sound.BLOCK_AMETHYST_CLUSTER_PLACE, 0.6f, note(k));
            if (hero != null && hero.isValid()) dsp.animate(hero, Displays.frontTf(new Quaternionf(), (float) ((HERO + 0.06 * k) * zoom)), 2, 0);
        }
        if (tick >= over + 20) goHome();
    }

    /** The things its abilities are made of come out of it and circle it. */
    private void moons() {
        Thing[] own = things(result);
        int n = own.length == 0 ? 0 : Math.max(4, own.length * 2);
        for (int i = 0; i < n; i++) {
            ItemDisplay d = own(dsp.thing(heart(), own[i % own.length], result.theme().primary(), tiny()));
            if (d == null) continue;
            d.setTeleportDuration(3);
            moons.add(new Moon(d, i * TAU / n));
        }
    }

    /** far: 1 = on their way around it, 0 = back in it. */
    private void orbit(double far) {
        for (Moon m : moons) {
            if (!m.d().isValid()) continue;
            double come = Math.min(1, tick / 12.0), a = m.angle() + tick * 0.075, reach = 2.15 * zoom * come * far;
            m.d().teleport(heart().add(right.clone().multiply(Math.cos(a) * reach)).add(ahead.clone().multiply(Math.sin(a) * reach * 0.55)).add(0, (0.3 - 0.75 * Math.sin(a)) * zoom * come * far, 0));
            Vector along = right.clone().multiply(-Math.sin(a)).add(ahead.clone().multiply(Math.cos(a) * 0.55));
            set(m.d(), new Transformation(new Vector3f(), toward(along.toVector3f().normalize()), new Vector3f((float) Math.max(0.02, 0.68 * zoom * come * far)), new Quaternionf()), 3);
        }
    }

    /** An ability comes out of the power and stays beside it: its icon and its name. */
    private void skill(int slot) {
        Theme t = result.theme();
        AbilitySpec a = plugin.powers().spec(result, slot);
        boolean ultimate = Power.isUltimateSlot(slot);
        Location at = heart().add(right.clone().multiply(slot == 1 ? -3.0 * zoom : slot == 2 ? 3.0 * zoom : 0)).add(0, (ultimate ? 2.0 : 0.2) * zoom, 0);
        if (at.getY() - base.getY() > ceiling - 0.5) at.setY(base.getY() + ceiling - 0.5);
        ItemDisplay icon = own(dsp.item(heart(), Heads.of(result, slot), Displays.orbTf(new Quaternionf(), 0.01f), 0));
        TextDisplay name = own(dsp.text(heart(), Component.text(a.name(), TextColor.color(mix(readable(t.primary()).value(), 0xFFFFFF, 0.45))).decoration(TextDecoration.BOLD, ultimate), 0.01f, Display.Billboard.CENTER, 0));
        if (icon != null) {
            icon.setBillboard(Display.Billboard.CENTER);
            dsp.glide(icon, at, 5, 1);
            dsp.animate(icon, Displays.orbTf(new Quaternionf(), (float) ((ultimate ? 1.35 : 1.25) * zoom)), 6, 1);
            skills.add(icon);
        }
        if (name != null) {
            dsp.glide(name, at.clone().add(0, (ultimate ? 0.62 : -0.92) * zoom, 0).add(back.clone().multiply(0.9)), 5, 1);
            dsp.animate(name, scaleTf((ultimate ? 1.25 : 1.15) * zoom), 6, 1);
            skills.add(name);
        }
        dsp.spark(heart(), at, t.accent(), 240, 0.22f, 5);
        after(5, () -> {
            dsp.burst(at, t, 8, 0.8, 8);
            dsp.flash(at, t.primary(), 1.5f, 5);
        });
        sound(Sound.BLOCK_END_PORTAL_FRAME_FILL, 0.8f, note(4 + 2 * slot));
    }

    private void absorb(Display d, int ticks, int delay) {
        if (d == null || !d.isValid()) return;
        dsp.glide(d, heart(), ticks, delay);
        dsp.animate(d, d instanceof TextDisplay ? scaleTf(0.01) : tiny(), ticks, delay);
        dsp.until(d, ticks + delay + 2);
    }

    /** The stars of its rarity: n of them shine, and once all do, its name stands next to them. */
    private void stars(int n) {
        Rarity r = result.rarity();
        Component text = Component.text("★".repeat(n), clear(r)).append(Component.text("★".repeat(Math.max(0, r.stars() - n)), TextColor.color(0x3A3547)));
        if (n >= r.stars()) text = Component.text("★".repeat(r.stars()) + " " + r.label().toUpperCase(Locale.ROOT) + " " + "★".repeat(r.stars()), clear(r)).decoration(TextDecoration.BOLD, true);
        if (banner == null || !banner.isValid()) banner = own(dsp.text(namePoint().add(0, -0.32 * zoom, 0), text, (float) (1.05 * zoom), Display.Billboard.CENTER, 0));
        else banner.text(text);
        sound(Sound.BLOCK_NOTE_BLOCK_CHIME, 0.7f, note(5 + n));
    }

    // =====================================================================================
    //                                       IT COMES HOME
    // =====================================================================================

    private void goHome() {
        enter(Phase.HOME, 0);
        gone(label, 5);
        label = null;
        for (Moon m : moons) dsp.remove(m.d());
        moons.clear();
        for (TextDisplay d : circle) {
            dsp.fade(d, d.getTransformation(), 10, 8, 0);
            dsp.until(d, 10);
        }
        circle = List.of();
        dsp.flash(heart(), result.theme().primary(), 4f, 8);
        if (hero != null && hero.isValid()) dsp.animate(hero, Displays.frontTf(new Quaternionf(), (float) (0.9 * zoom)), 4, 0);
        sound(Sound.ENTITY_PHANTOM_SWOOP, 1f, 1.1f);
        light();
    }

    /** The ground is as it was, for everybody. */
    private void ground() {
        if (floor == null) return;
        floor.end();
        floor = null;
        dsp.dark(base.clone().add(0, 1.2, 0));
    }

    /** The world is as it was. */
    private void light() {
        if (clearing != null) clearing.close();
        ground();
        if (dark) plugin.engine().day(player);
        if (stormy) player.resetPlayerWeather();
        stormy = false;
    }

    private void homeTick() {
        Theme t = result.theme();
        Location feet = player.getLocation(), home = plugin.aura().home(player);
        // around them, past their right ear, behind their back and to where their orb floats (or into them, if they have none)
        double rad = Math.toRadians(feet.getYaw());
        Vector front = new Vector(-Math.sin(rad), 0, Math.cos(rad)), side = new Vector(-front.getZ(), 0, front.getX());
        if (hero != null && hero.isValid()) {
            Location to = tick == 1 ? feet.clone().add(side.clone().multiply(1.6)).add(front.clone().multiply(1.4)).add(0, 1.7, 0)
                    : tick == 7 ? feet.clone().add(front.clone().multiply(-1.5)).add(side.clone().multiply(0.3)).add(0, 1.8, 0)
                    : tick == 12 ? home != null ? home : feet.clone().add(0, 1.1, 0) : null;
            if (to != null) dsp.glide(hero, to, tick == 1 ? 6 : 5, 0);
            if (tick % 2 == 0) dsp.sprite(hero.getLocation(), tick % 4 == 0 ? t.primary() : t.accent(), 230, 0.3f, 10);
        }
        if (tick == 7) sound(Sound.ENTITY_PLAYER_ATTACK_SWEEP, 0.7f, 0.6f);
        if (tick < 18) return;
        Location last = home != null ? home : feet.add(0, 1.1, 0);
        dsp.burst(last, t, 14, 1.2, 10);
        dsp.pulse(last, t.accent(), 0.4f, 9f, 230, 7, 1, 9);
        chord(Sound.BLOCK_NOTE_BLOCK_BELL, 0.8f, 0);
        finish();
    }

    private void finish() {
        stop();
        cleanup();
        manager.finished(player);
        plugin.powers().setRolling(player, false);
        Reveal.play(plugin, player, result, true);
    }

    @Override
    public void stop() {
        done = true;
        try {
            cancel();
        } catch (IllegalStateException ignored) {
            // it never started
        }
    }

    @Override
    public void cleanup() {
        done = true;
        for (Display d : scene) dsp.remove(d);
        scene.clear();
        seals.clear();
        chains.clear();
        shafts.clear();
        moons.clear();
        skills.clear();
        circle = List.of();
        // (the others see the ground too, also when whoever rolled has left: 4.5.1)
        ground();
        if (bar != null) player.hideBossBar(bar);
        if (player.isOnline()) light();
    }

    // =====================================================================================
    //                                       WHAT IT IS MADE OF
    // =====================================================================================

    /** What stands between them and the stones is gone, in their own game (see Clearing). */
    private void clear() {
        if (clearing == null || blown || clearing.empty()) return;
        List<Block> solid = new ArrayList<>(clearing.solid());
        clearing.open();
        blown = true;
        Collections.shuffle(solid);
        ThreadLocalRandom r = ThreadLocalRandom.current();
        for (Block b : solid.subList(0, Math.min(16, solid.size()))) {
            Location l = b.getLocation().add(0.5, 0.5, 0.5);
            ItemDisplay d = own(dsp.item(l, new ItemStack(b.getType()), new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(0.9f), new Quaternionf()), 26));
            if (d == null) continue;
            Vector away = l.toVector().subtract(stand.toVector()).setY(0);
            if (away.lengthSquared() < 0.01) away = ahead.clone();
            away.normalize().multiply(3 + r.nextDouble(3));
            Quaternionf q = new Quaternionf().rotationXYZ(r.nextFloat() * 4, r.nextFloat() * 4, r.nextFloat() * 4);
            dsp.animate(d, new Transformation(new Vector3f((float) away.getX(), 1.6f + r.nextFloat() * 2.4f, (float) away.getZ()), q, new Vector3f(0.05f), new Quaternionf()), 18, 1);
        }
    }

    /** Pieces of the ground fly up and come down again. */
    private void debris(Location at, int n, double hard) {
        Material m = at.clone().add(0, -0.4, 0).getBlock().getType();
        ItemStack what = new ItemStack(m != null && m.isItem() && m.isSolid() && m.isBlock() ? m : Material.COBBLED_DEEPSLATE);
        ThreadLocalRandom r = ThreadLocalRandom.current();
        for (int i = 0; i < n; i++) {
            double a = r.nextDouble(TAU), far = (0.8 + r.nextDouble(1.9)) * hard * zoom, high = (0.9 + r.nextDouble(1.9)) * hard;
            float big = (float) (0.22 + r.nextDouble(0.36));
            ItemDisplay d = own(dsp.item(at.clone().add(0, 0.2, 0), what, new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(big), new Quaternionf()), 34));
            if (d == null) continue;
            Vector3f top = new Vector3f((float) (Math.cos(a) * far), (float) high, (float) (Math.sin(a) * far)), low = new Vector3f(top).mul(1.8f, 0, 1.8f);
            Quaternionf q = new Quaternionf().rotationXYZ(r.nextFloat() * 3, r.nextFloat() * 3, r.nextFloat() * 3), q2 = new Quaternionf(q).rotateXYZ(1.6f, 1.1f, 0.7f);
            int up = 5 + (int) (high * 1.5);
            dsp.animate(d, new Transformation(top, q, new Vector3f(big), new Quaternionf()), up, 1);
            dsp.animate(d, new Transformation(low, q2, new Vector3f(big), new Quaternionf()), up + 1, 1 + up);
            dsp.animate(d, new Transformation(low, q2, new Vector3f(0.01f), new Quaternionf()), 6, 26);
        }
    }

    /** Turns something so that its front (+z) looks this way. */
    private static Quaternionf toward(Vector3f d) {
        return new Quaternionf().rotationYXZ((float) Math.atan2(d.x, d.z), (float) Math.atan2(-d.y, Math.hypot(d.x, d.z)), 0f);
    }

    private static void set(Display d, Transformation tf, int ticks) {
        d.setInterpolationDelay(0);
        d.setInterpolationDuration(ticks);
        d.setTransformation(tf);
    }

    // ------------------------------------------------------------------ light behind it

    /** Shafts of light come out from behind it, so many of them. */
    private void shine(Theme t, int n) {
        clearShafts(5);
        turned = 0;
        float length = (float) ((1.9 + 0.09 * n) * zoom);
        for (int i = 0; i < n; i++) {
            float a = (float) (i * TAU / n);
            TextDisplay d = own(dsp.light(mid.clone().add(ahead.clone().multiply(0.7)), LightFont.Pic.RAY, i % 2 == 0 ? t.primary() : t.accent(), Math.min(235, 70 + 6 * n), shaftTf(a, 0.12f, 0.01f), Display.Billboard.CENTER, 0));
            if (d == null) continue;
            shafts.add(new Shaft(d, a));
            dsp.animate(d, shaftTf(a, (float) (0.13 * zoom), length * (i % 2 == 0 ? 1.25f : 0.9f)), 7, 1);
        }
    }

    private void turnShafts(int ticks) {
        turned += 0.4f;
        int n = shafts.size();
        float length = (float) ((1.9 + 0.09 * n) * zoom);
        for (int i = 0; i < n; i++) {
            Shaft s = shafts.get(i);
            if (s.d().isValid()) set(s.d(), shaftTf(s.angle() + turned, (float) (0.13 * zoom), length * (i % 2 == 0 ? 1.25f : 0.9f)), ticks);
        }
    }

    private void clearShafts(int ticks) {
        for (Shaft s : shafts) {
            if (!s.d().isValid()) continue;
            dsp.animate(s.d(), shaftTf(s.angle() + turned, 0.01f, 0.01f), ticks, 0);
            dsp.until(s.d(), ticks + 2);
        }
        shafts.clear();
    }

    private static Transformation shaftTf(float a, float wide, float length) {
        Quaternionf q = new Quaternionf().rotationZ(a);
        return Displays.quadTf(q, wide, length, q.transform(new Vector3f(0f, length / 2f, 0f)));
    }

    /** From Legendary up: light rains down around the player for two seconds. */
    private void shower(Theme t) {
        if (!fireworks) return;
        Location feet = player.getLocation();
        double top = Math.min(headroom(feet) - 0.3, 4.2);
        if (top < 1.6) return;
        for (int wave = 0; wave < 9; wave++) {
            after(1 + wave * 5, () -> {
                ThreadLocalRandom r = ThreadLocalRandom.current();
                for (int i = 0; i < 4; i++) {
                    double a = r.nextDouble(TAU), far = r.nextDouble(0.8, 3);
                    Location up = feet.clone().add(Math.cos(a) * far, top, Math.sin(a) * far), low = up.clone();
                    low.setY(feet.getY() + 0.1);
                    dsp.spark(up, low, r.nextInt(3) == 0 ? Color.WHITE : t.primary(), 235, 0.1f, 18 + r.nextInt(8));
                }
            });
        }
    }

    private void glitter(int n) {
        double top = Math.min(ceiling - 0.3, 5);
        if (top < 1.4) return;
        Theme t = result.theme();
        Color[] colours = {t.primary(), t.accent(), rarityColor(result.rarity()), Color.WHITE};
        ThreadLocalRandom r = ThreadLocalRandom.current();
        for (int i = 0; i < n; i++) {
            Location up = base.clone().add(right.clone().multiply(r.nextDouble(-3.4, 3.4))).add(back.clone().multiply(r.nextDouble(-0.6, 1.8))).add(0, top, 0);
            Location low = up.clone().add(r.nextDouble(-0.7, 0.7), 0, r.nextDouble(-0.7, 0.7));
            low.setY(base.getY() + 0.1);
            dsp.spark(up, low, colours[r.nextInt(colours.length)], 235, 0.09f + r.nextFloat() * 0.07f, 22 + r.nextInt(10));
        }
    }

    /** A firework of light: it goes up beside the scene and bursts. It is only light, so it hurts nobody. */
    private void firework(int k) {
        double top = Math.min(ceiling - 0.5, 6.4);
        if (top < 3.4) return;
        Theme t = k % 2 == 0 ? result.theme() : LIGHT[result.rarity().ordinal()];
        ThreadLocalRandom r = ThreadLocalRandom.current();
        Location at = base.clone().add(right.clone().multiply((k % 2 == 0 ? 1 : -1) * r.nextDouble(2.6, 4.8))).add(ahead.clone().multiply(r.nextDouble(0.2, 1.6))).add(0, r.nextDouble(top - 1.6, top), 0);
        Location low = at.clone();
        low.setY(base.getY() + 0.2);
        int up = 7 + r.nextInt(4);
        dsp.spark(low, at, t.accent(), 240, 0.2f, up);
        Sounds.playTo(player, low, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 0.8f, 0.9f + r.nextFloat() * 0.3f);
        after(up + 1, () -> {
            dsp.flash(at, Color.WHITE, 2f, 4);
            dsp.burst(at, t, 20, 1.9, 13);
            dsp.pulse(at, t.primary(), 0.5f, 13f, 230, 7, 1, 10);
            Sounds.playTo(player, at, k % 3 == 0 ? Sound.ENTITY_FIREWORK_ROCKET_LARGE_BLAST : Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1f, 0.9f + r.nextFloat() * 0.2f);
        });
    }

    // =====================================================================================
    //                                       WORDS, SOUNDS, HELPERS
    // =====================================================================================

    /** What a power's abilities are made of: the first one stands behind it, as big as a house. */
    static Thing[] things(Power p) {
        return switch (p) {
            case EREBUS -> new Thing[]{Thing.VOID_EYE, Thing.VOID_SHARD, Thing.TOOTH};
            case UMBRA -> new Thing[]{Thing.SUN, Thing.MOON};
            case STARFALL -> new Thing[]{Thing.MORNINGSTAR, Thing.STAR};
            case PANDORA -> new Thing[]{Thing.JESTER, Thing.DIE, Thing.JACKBOX};
            case AEON -> new Thing[]{Thing.PENDULUM, Thing.CLOCK_HAND};
            case ODINSON -> new Thing[]{Thing.HAMMER, Thing.SERPENT_HEAD};
            case FENRIR -> new Thing[]{Thing.WOLF, Thing.LINK};
            case DJINN -> new Thing[]{Thing.SMOKE_MAN, Thing.LAMP, Thing.FIST};
            case CIPHER -> new Thing[]{Thing.DISK, Thing.SCISSOR};
            case ASHBORN -> new Thing[]{Thing.PHOENIX, Thing.EGG};
            case TENGU -> new Thing[]{Thing.MASK, Thing.FEATHER, Thing.FAN};
            case DRAKON -> new Thing[]{Thing.DRAGON_HEAD, Thing.DRAGON};
            case REAPER -> new Thing[]{Thing.SCYTHE, Thing.CANDLE};
            case SERAPH -> new Thing[]{Thing.LANCE, Thing.FEATHER};
            case NIGHTFALL -> new Thing[]{Thing.SICKLE_MOON, Thing.NAIL};
            case GRAVITON -> new Thing[]{Thing.WEIGHT, Thing.SLAB};
            case GRIMOIRE -> new Thing[]{Thing.BOOK, Thing.QUILL, Thing.PAGE};
            case ECHO -> new Thing[]{Thing.MOUTH, Thing.NOTE};
            case ALCHEMIST -> new Thing[]{Thing.GOLD_MAN, Thing.FLASK, Thing.BREW};
            case WRAITH -> new Thing[]{Thing.GHOST, Thing.LANTERN, Thing.DAGGER};
            case VAMPIRE -> new Thing[]{Thing.COFFIN, Thing.BAT, Thing.CHALICE};
            case GEODE -> new Thing[]{Thing.CRYSTALS, Thing.PRISM, Thing.SHARD};
            case MIASMA -> new Thing[]{Thing.TOAD, Thing.WASP, Thing.BEAK};
            case VOLT -> new Thing[]{Thing.COIL};
            case EMBER -> new Thing[]{Thing.VOLCANO, Thing.COAL};
            case GLACIER -> new Thing[]{Thing.ICICLES, Thing.SNOWBALL, Thing.COTTAGE};
            case TREMOR -> new Thing[]{Thing.PILLAR, Thing.DOMINO};
            case ZEPHYR -> new Thing[]{Thing.CLOUD, Thing.WIND};
            case BRAMBLE -> new Thing[]{Thing.TREE, Thing.JAW, Thing.VINE};
            case TORRENT -> new Thing[]{Thing.TENTACLE, Thing.BREAKER};
            case ARACHNE -> new Thing[]{Thing.SPIDER, Thing.EGG_SAC};
            case CORSAIR -> new Thing[]{Thing.GHOST_SHIP, Thing.CANNON, Thing.CANNONBALL};
            case FERRUM -> new Thing[]{Thing.GEAR, Thing.PLUS, Thing.MINUS};
            case CANVAS -> new Thing[]{Thing.STICKMAN, Thing.BUCKET, Thing.BRUSH};
            case PSION -> new Thing[]{Thing.THOUGHT, Thing.CHAIR, Thing.WARDROBE};
            case PHARAOH -> new Thing[]{Thing.OBELISK, Thing.CAPSTONE, Thing.SCALES};
            case MEDUSA -> new Thing[]{Thing.STARE, Thing.SNAKE};
            case ARES -> new Thing[]{Thing.TROJAN_HORSE, Thing.AEGIS, Thing.SPARTAN};
            case MORPHEUS -> new Thing[]{Thing.TEDDY, Thing.SHEEP, Thing.BED};
            case COLOSSUS -> new Thing[]{Thing.IRON_FOOT, Thing.ROCKET, Thing.ORBITER};
        };
    }

    /** Words that come from close by, too big, and slam into their place over the scene. */
    private void slam(Component text, double scale) {
        gone(banner, 1);
        Location at = mid.clone().add(0, 1.95 * zoom, 0).add(back.clone().multiply(0.4));
        if (at.getY() - base.getY() > ceiling - 0.3) at.setY(base.getY() + ceiling - 0.3);
        banner = own(dsp.text(at, text, (float) (scale * 3.6 * zoom), Display.Billboard.CENTER, 0));
        if (banner != null) dsp.animate(banner, scaleTf(scale * zoom), 4, 1);
    }

    private Location heart() { return mid.clone().add(back.clone().multiply(0.3)); }

    private Location namePoint() { return mid.clone().add(0, -1.55 * zoom, 0).add(back.clone().multiply(0.9)); }

    /** Long names are smaller. */
    private double nameSize() { return Math.min(2.5, 17.0 / Math.max(1, result.displayName().length())) * zoom; }

    /**
     * Its name in the power's colours from one end to the other.
     * @param clear so many letters can be read already, the others are only noise
     * @param shines the letter that shines (-1: none)
     */
    private Component nameText(int clear, int shines) {
        String name = result.displayName().toUpperCase(Locale.ROOT);
        TextColor a = readable(result.theme().primary()), b = readable(result.theme().accent()), r = clear(result.rarity());
        TextComponent.Builder out = Component.text().decoration(TextDecoration.BOLD, true);
        for (int i = 0; i < name.length(); i++) {
            boolean noise = i >= clear;
            TextColor c = i == shines || i == shines - 1 && shines > 0 && clear > name.length() ? NamedTextColor.WHITE : clear <= name.length() ? r : TextColor.color(mix(a.value(), b.value(), name.length() < 2 ? 0 : i / (double) (name.length() - 1)));
            out.append(Component.text(noise ? "#" : String.valueOf(name.charAt(i)), noise ? TextColor.color(0x8A8398) : c).decoration(TextDecoration.OBFUSCATED, noise));
        }
        return out.build();
    }

    /** Whoever is close by hears how far it went. */
    private void nearby(Rarity r) {
        Component text = Component.text("✦ " + player.getName() + "'s trial turned ", NamedTextColor.GRAY).append(r.display());
        for (Player o : player.getWorld().getPlayers()) {
            if (o.equals(player) || o.getLocation().distanceSquared(player.getLocation()) > 48 * 48) continue;
            plugin.hud().news(o, text, r.color(), 60, -1);
        }
    }

    private <T extends Display> T own(T d) {
        if (d != null) scene.add(d);
        return d;
    }

    private void gone(Display d, int ticks) {
        if (d == null || !d.isValid()) return;
        dsp.animate(d, d instanceof ItemDisplay ? tiny() : scaleTf(0.01), ticks, 0);
        dsp.until(d, ticks + 2);
    }

    /** In so many ticks, unless the roll is over or jumped ahead by then. */
    private void after(int ticks, Runnable what) {
        int now = epoch;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!done && epoch == now && player.isOnline() && !away()) what.run();
        }, Math.max(1, ticks));
    }

    /** The player's view shakes a little. (It is the shake of a hit without the hit: nothing is hurt, and nothing turns red.) */
    private void shake() { player.sendHurtAnimation(ThreadLocalRandom.current().nextFloat() * 360f); }

    private void sound(Sound s, float volume, float pitch) { Sounds.playTo(player, s, volume, clampPitch(pitch)); }

    /** A sound that whoever is close by hears too. */
    private void loud(Sound s, float volume, float pitch) {
        sound(s, volume, pitch);
        for (Player o : mid.getWorld().getPlayers()) {
            if (!o.equals(player) && o.getLocation().distanceSquared(mid) < 32 * 32) Sounds.playTo(o, mid, s, SoundCategory.PLAYERS, volume, clampPitch(pitch));
        }
    }

    private static float clampPitch(float p) { return Math.max(0.5f, Math.min(2f, p)); }

    /** The harmonic minor scale from the lowest pitch a sound can have (0) to the highest (14). */
    private static float note(int degree) {
        int d = Math.max(0, Math.min(14, degree));
        return (float) (0.5 * Math.pow(2, (12 * (d / 7) + SCALE[d % 7]) / 12.0));
    }

    /** Three notes at once; every rarity a step higher. */
    private void chord(Sound instrument, float volume, int step) {
        for (int k = 0; k < 3; k++) sound(instrument, volume, note(3 + step + 2 * k));
    }

    private void fanfare(Sound instrument, int notes) {
        int n = Math.min(notes, FANFARE.length);
        for (int i = 0; i < n; i++) {
            float pitch = note(FANFARE[FANFARE.length - n + i]);
            after(1 + 2 * i, () -> sound(instrument, 0.9f, pitch));
        }
    }

    private static double some(double by) { return by <= 0 ? 0 : ThreadLocalRandom.current().nextDouble(-by, by); }

    private static Vector sphere(ThreadLocalRandom r, double far) {
        Vector v = new Vector(r.nextGaussian(), r.nextGaussian(), r.nextGaussian());
        return v.lengthSquared() < 1e-6 ? new Vector(0, far, 0) : v.normalize().multiply(far);
    }

    private static Location between(Location a, Location b, double u) { return a.clone().add(b.toVector().subtract(a.toVector()).multiply(u)); }

    private static Color rarityColor(Rarity r) { return Color.fromRGB(r.color().value()); }

    private static BossBar.Color barColor(Rarity r) {
        return switch (r) {
            case COMMON -> BossBar.Color.WHITE;
            case RARE -> BossBar.Color.BLUE;
            case EPIC -> BossBar.Color.PURPLE;
            case LEGENDARY -> BossBar.Color.YELLOW;
            case MYTHIC -> BossBar.Color.RED;
            case SECRET -> BossBar.Color.PINK;
        };
    }

    private static Transformation tiny() { return new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(0.01f), new Quaternionf()); }

    private static Transformation turnTf(float yaw, double size) { return new Transformation(new Vector3f(), new Quaternionf().rotationY(yaw), new Vector3f((float) size), new Quaternionf()); }

    private static Transformation scaleTf(double s) { return new Transformation(new Vector3f(), new Quaternionf(), new Vector3f((float) s), new Quaternionf()); }

    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }

    /** A rarity's colour, a little lighter: it has to be read in the middle of the night. */
    private static TextColor clear(Rarity r) { return TextColor.color(mix(r.color().value(), 0xFFFFFF, r == Rarity.SECRET ? 0.36 : 0.2)); }

    private static TextColor readable(Color c) {
        int rgb = c.asRGB();
        double bright = (0.299 * (rgb >> 16 & 255) + 0.587 * (rgb >> 8 & 255) + 0.114 * (rgb & 255)) / 255;
        return TextColor.color(bright >= 0.45 ? rgb : mix(rgb, 0xFFFFFF, 0.5));
    }

    private static int mix(int a, int b, double t) {
        int r = (int) Math.round((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t), g = (int) Math.round((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t);
        return r << 16 | g << 8 | (int) Math.round((a & 255) * (1 - t) + (b & 255) * t);
    }
}

/**
 * A roll opens a clearing (3.1.0): in a forest, a cave or a small house nobody could see their own roll, because trees and walls stood in front of it.
 * So what is between a player and the stones of their Trial is gone when those break out of the ground, and back when the roll is over. That is only so in their own
 * game: on the server not one block changes, and nobody else sees it. They can't walk while they roll, so they never bump into what isn't there.
 */
final class Clearing {

    /** How high it is, over the ground they stand on. */
    static final double HIGH = 7.5;

    private final Player player;
    private final World world;
    private final List<Block> blocks = new ArrayList<>();
    /** The lowest blocks that go: right over the ground they stand on. */
    final int floor;

    /**
     * @param stand where they stand, ahead and right as they look
     * @param far   how far away the scene is
     * @param wide  how far it reaches to each side, and
     * @param opens how much wider it gets with every block away from them
     */
    Clearing(Player player, Location stand, Vector ahead, Vector right, double far, double wide, double opens) {
        this.player = player;
        this.world = stand.getWorld();
        this.floor = (int) Math.floor(stand.getY() - 1e-3) + 1;
        int reach = (int) Math.ceil(Math.hypot(far + 3.6, wide)), bx = stand.getBlockX(), bz = stand.getBlockZ();
        for (int x = bx - reach; x <= bx + reach; x++) for (int z = bz - reach; z <= bz + reach; z++) {
            double dx = x + 0.5 - stand.getX(), dz = z + 0.5 - stand.getZ();
            double on = dx * ahead.getX() + dz * ahead.getZ(), side = Math.abs(dx * right.getX() + dz * right.getZ());
            // (it opens like a fan, from them to behind the scene)
            if (on < -0.8 || on > far + 3.6 || side > Math.min(wide, 1.4 + opens * Math.max(0, on))) continue;
            boolean own = Math.abs(dx) < 0.85 && Math.abs(dz) < 0.85;
            double high = Math.min(HIGH, 3 + 1.1 * Math.max(0, on));
            for (int y = floor; y < floor + high && y < world.getMaxHeight(); y++) {
                // (what they stand in themselves stays: a ladder, water, a web)
                if (own && y < floor + 2) continue;
                Block b = world.getBlockAt(x, y, z);
                if (b.getType().isAir() || wet(b)) continue;
                // (a sign or a chest would come back without its words)
                if (b.getState(false) instanceof TileState) continue;
                blocks.add(b);
            }
        }
    }

    /** Water, lava and what grows in it stay: without them there would be holes of air in the sea. */
    private static boolean wet(Block b) {
        if (b.isLiquid() || b.getBlockData() instanceof Waterlogged w && w.isWaterlogged()) return true;
        String name = b.getType().name();
        return name.startsWith("KELP") || name.endsWith("SEAGRASS") || name.equals("BUBBLE_COLUMN");
    }

    boolean empty() { return blocks.isEmpty(); }

    /** The solid ones that go: some of them fly away. */
    List<Block> solid() { return blocks.stream().filter(b -> !b.isPassable() && b.getType().isItem()).toList(); }

    /** They are gone (also once more, if the server sent one of them again). */
    void open() {
        if (blocks.isEmpty()) return;
        BlockData air = Bukkit.createBlockData(Material.AIR);
        Map<Position, BlockData> all = new HashMap<>();
        for (Block b : blocks) all.put(Position.block(b.getX(), b.getY(), b.getZ()), air);
        player.sendMultiBlockChange(all);
    }

    /** They are back, as they are on the server by now. */
    void close() {
        if (blocks.isEmpty()) return;
        // (in another world they don't see these places anymore, and get them new when they come back)
        if (player.isOnline() && player.getWorld() == world) {
            Map<Position, BlockData> all = new HashMap<>();
            for (Block b : blocks) if (world.isChunkLoaded(b.getX() >> 4, b.getZ() >> 4)) all.put(Position.block(b.getX(), b.getY(), b.getZ()), b.getBlockData());
            player.sendMultiBlockChange(all);
        }
        blocks.clear();
    }
}

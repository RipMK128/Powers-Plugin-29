package com.mythicpowers.test;

import com.mythicpowers.MythicPowers;
import com.mythicpowers.fx.LightFont;
import com.mythicpowers.power.AbilitySpec;
import com.mythicpowers.power.Heads;
import com.mythicpowers.power.Power;
import com.mythicpowers.power.PowerManager;
import com.mythicpowers.test.MiniServer.Human;
import com.mythicpowers.test.MiniServer.Thing;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

/**
 * The 120 abilities (4.0.0) on the pretend server: every one of them works, does what its description says, hurts exactly as much as it
 * should, looks the way it should for everybody, and leaves nothing behind and nobody changed, whatever happens in the middle of it.
 * AbilityTest &lt;an empty folder&gt; &lt;src/main/resources&gt; works,damage,does,looks,places,refused,trouble [&lt;part&gt; &lt;of how many&gt;]
 * (one or more of these, with commas between them, for all of them or for a part of them)
 */
public final class AbilityTest {

    private static int ok, bad;

    private static void check(String what, boolean good) {
        if (good) ok++;
        else {
            bad++;
            System.out.println("  FAIL  " + what);
        }
    }

    private static MiniServer s;
    private static MythicPowers plugin;
    private static PowerManager pm;

    /** One of the 120. */
    private record One(Power power, int slot) {
        AbilitySpec spec() { return pm.spec(power, slot); }

        @Override
        public String toString() { return power.displayName() + "'s " + spec().name(); }
    }

    private static final List<One> ALL = new ArrayList<>();

    /** True if Minecraft has a sound with this name. */
    private static boolean exists(String key) {
        try {
            return org.bukkit.Sound.class.getField(key.toUpperCase().replace('.', '_')) != null;
        } catch (NoSuchFieldException ex) {
            return false;
        }
    }

    static {
        for (Power p : Power.values()) for (int slot = 1; slot <= 3; slot++) ALL.add(new One(p, slot));
    }

    private static int part = 0, parts = 1;

    /** The ones this program looks at (several of them run side by side, and each has as many ultimates, which take the longest). */
    private static List<One> mine() {
        List<One> out = new ArrayList<>();
        for (int i = 0; i < ALL.size(); i++) if ((i / 3 + i % 3) % parts == part) out.add(ALL.get(i));
        return out;
    }

    // ------------------------------------------------------------------ who gets hurt

    /** Somebody was hurt: in which tick, by how many hearts, and whether it was a fall. */
    private record Hit(int tick, String who, double hearts, boolean fall) {}

    private static final List<Hit> HITS = new ArrayList<>();
    private static int now;

    public static final class Watch implements Listener {
        @EventHandler(priority = EventPriority.MONITOR)
        public void onHurt(EntityDamageEvent e) {
            // (a hit that takes nothing is only a question: Combat.mayHurt)
            // (burning is no hit: what it takes shows in their health)
            if (!e.isCancelled() && e.getDamage() > 0 && e.getCause() != EntityDamageEvent.DamageCause.FIRE_TICK) HITS.add(new Hit(now, e.getEntity().getName(), e.getFinalDamage() / 2, e.getCause() == EntityDamageEvent.DamageCause.FALL));
        }
    }

    private static double hearts(Human h) { return HITS.stream().filter(x -> x.who.equals(h.name) && !x.fall).mapToDouble(Hit::hearts).sum(); }

    private static int hits(Human h) { return (int) HITS.stream().filter(x -> x.who.equals(h.name) && !x.fall).count(); }

    /** In which tick somebody was hurt first (-1: never). */
    private static int first(Human h) { return HITS.stream().filter(x -> x.who.equals(h.name) && !x.fall).mapToInt(Hit::tick).findFirst().orElse(-1); }

    // ------------------------------------------------------------------ playing

    private static Human ann, bob, cam, dan, eva;

    private static Location at(double x, double z) { return new Location(s.world, x, 64, z); }

    /** Somebody stands here, well, with a power, looking this way (0 = to where z is bigger). */
    private static void put(Human h, double x, double z, double yaw) {
        if (h.health <= 0) s.respawn(h, x, z);
        h.health = 20;
        h.v.zero();
        h.falling = 0;
        h.set.remove("FireTicks");
        Location l = at(x, z);
        l.setYaw((float) yaw);
        h.put(l);
    }

    /** Everybody who isn't asked for is far away. */
    private static void away(Human... them) {
        int i = 0;
        for (Human h : them) put(h, 300 + 20 * i++, 300, 0);
    }

    /** They look right at somebody, or at a place. */
    private static void look(Human h, Human to) { look(h, to.p.getLocation().toVector().add(new Vector(0, 0.9 * to.scale(), 0))); }

    private static void look(Human h, Vector to) {
        Vector v = to.clone().subtract(h.p.getEyeLocation().toVector());
        h.yaw = (float) Math.toDegrees(Math.atan2(-v.getX(), v.getZ()));
        h.pitch = (float) Math.toDegrees(Math.atan2(-v.getY(), Math.hypot(v.getX(), v.getZ())));
    }

    private static double apart(Human x, Human y) { return Math.hypot(x.x - y.x, x.z - y.z); }

    private static double apart(Human x, Location y) { return Math.hypot(x.x - y.getX(), x.z - y.getZ()); }

    /** Ann gets this power, with everything unlocked and nothing on cooldown. */
    private static void give(Human h, Power power) {
        if (pm.get(h.p) != power) pm.set(h.p, power);
        pm.setKills(h.p, 60);
        pm.resetCooldowns(h.p);
    }

    /** Ann uses this ability. Says whether its cooldown began. */
    private static void rested() {
        try {
            ((Map<?, ?>) Fake.get(plugin.combat(), "recent")).clear();
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static boolean cast(One one) {
        // (what was tested before doesn't count toward a combo)
        rested();
        give(ann, one.power);
        // (what the power's own passive and the change of power did is over)
        HITS.clear();
        now = 0;
        pm.cast(ann.p, one.slot);
        return pm.remaining(ann.p, one.slot) > 0;
    }

    /** So many ticks go by. each happens before every one of them. */
    private static void ticks(int n, IntConsumer each) {
        for (int i = 0; i < n; i++) {
            now++;
            if (each != null) each.accept(now);
            s.ticks(1);
        }
    }

    /** Until nothing of any ability is left, or for this long at most. Says how long it took. */
    private static int over(int most, IntConsumer each) {
        int from = now;
        while (now - from < most && (plugin.engine().going() > 0 || s.effects() > quiet || ann.changed() || bob.changed() || !ann.relative || !bob.relative)) ticks(1, each);
        return now - from;
    }

    /** How many displays are there while nobody does anything (everybody's orbs). */
    private static long quiet;

    /** Everything is the way it was: no light, no things, nobody bigger, faster, hidden, or in the wrong time of day. */
    private static void clean(String what) {
        ticks(12, null);
        grounded(what);
        check(what + " is over: " + plugin.engine().going() + " still going on", plugin.engine().going() == 0);
        check(what + " leaves nothing behind: " + (s.effects() - quiet) + (s.effects() <= quiet ? "" : " " + s.things.stream().filter(t -> !t.living() && !(t.entity instanceof org.bukkit.entity.ItemDisplay && t.y > 65 && t.y < 67)).map(t -> t.type.getSimpleName() + " " + (picture(t) ? letter(t) : MiniServer.plain(t.set.get("Text") instanceof Component c ? c : Component.empty()))
                + " at " + Math.round(t.x) + " " + Math.round(t.y) + " " + Math.round(t.z) + " " + t.set.get("ItemStack")).toList()), s.effects() <= quiet);
        for (Human h : List.of(ann, bob, cam, dan, eva)) {
            check(what + ": nobody left the player list of " + h.name + " for " + h.missing + " ticks", h.missing == 0);
            h.missing = 0;
            check(what + ": " + h.name + " is as big and as fast as before", !h.changed());
            check(what + ": " + h.name + " sees the right time of day: " + h.time + " " + h.relative, h.relative && h.time == 0);
            for (Human o : List.of(ann, bob, cam, dan, eva)) if (h != o) check(what + ": " + h.name + " sees " + o.name, h.shows(o));
            check(what + ": " + h.name + " sees the ground as it is: " + h.fakes.entrySet().stream().limit(3).toList(), h.fakes.isEmpty());
            h.fakes.clear();
        }
        double had = ann.health;
        ann.p.damage(1, DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(bob.p).withDirectEntity(bob.p).build());
        check(what + ": Ann can be hurt again", ann.health < had);
        errors(what);
    }

    private static void errors(String what) {
        check(what + ": no errors " + s.problems(), s.problems().isEmpty());
        s.errors.clear();
    }

    public static void main(String[] args) throws Exception {
        Path home = Files.createTempDirectory(Path.of(args[0]), "server");
        s = new MiniServer(home, Path.of(args[1]));
        plugin = s.plugin;
        pm = plugin.powers();
        plugin.getConfig().set("roll.on-first-join", false);
        plugin.getConfig().set("vfx.ambient-particles", false);
        // (Void and Eclipse make their players stronger, and an ability is ready again with a little burst of light)
        plugin.getConfig().set("vfx.aura-orb-cooldowns", false);
        s.listen(new Watch());
        s.ticks(5);
        if (args.length > 4) {
            part = Integer.parseInt(args[3]);
            parts = Integer.parseInt(args[4]);
        }
        ann = s.join("Ann", 0, 0);
        bob = s.join("Bob", 0, 5);
        cam = s.join("Cam", 300, 300);
        dan = s.join("Dan", 320, 300);
        eva = s.join("Eva", 340, 300);
        hearts = plugin.getConfig().get("damage.max-per-cast");
        normal = plugin.getConfig().get("damage.max-per-ability");
        check("there are 120, each with a name of its own", ALL.size() == 120 && ALL.stream().map(o -> o.spec().name().toLowerCase()).distinct().count() == 120);
        check("and with a description and a picture of its own", ALL.stream().map(o -> o.spec().description()).distinct().count() == 120);
        // (4.0.0: every one of them sounds like nothing else)
        check("every ability has two or three real recordings of its own, and no two have the same", ALL.stream().map(o -> com.mythicpowers.fx.Voices.of(o.power, o.slot)).allMatch(l -> l.size() >= 2 && l.size() <= 3)
                && ALL.stream().map(o -> com.mythicpowers.fx.Voices.of(o.power, o.slot)).distinct().count() == 120);
        for (One o : ALL) for (String key : com.mythicpowers.fx.Voices.of(o.power, o.slot)) check(o + ": Minecraft has the sound " + key, exists(key));
        for (String what : args[2].split(",")) {
            long began = System.currentTimeMillis();
            int good = ok, wrong = bad;
            fresh();
            switch (what) {
                case "works" -> works();
                case "damage" -> damage();
                case "does" -> does();
                case "trouble" -> trouble();
                case "numbers" -> {
                    numbers();
                    team();
                }
                case "looks" -> looks();
                case "places" -> places();
                case "refused" -> refused();
                case "lake" -> lake();
                case "ends" -> ends();
                case "ground" -> ground();
                case "films" -> films();
                default -> throw new IllegalArgumentException(what);
            }
            System.out.println("abilities (" + what + (parts > 1 ? " " + (part + 1) + "/" + parts : "") + "): " + (ok - good) + " passed, " + (bad - wrong) + " failed, " + (System.currentTimeMillis() - began) / 1000 + " seconds.");
        }
        System.exit(bad == 0 ? 0 : 1);
    }

    /** What damage.max-per-cast and damage.max-per-ability are on a new server. */
    private static Object hearts, normal;

    /** Everybody is well and has a power, and everything else is like in the beginning, whatever was tested before. */
    private static void fresh() {
        s.clear();
        plugin.getConfig().set("damage.max-per-cast", hearts);
        plugin.getConfig().set("damage.max-per-ability", normal);
        plugin.getConfig().set("damage.protection.enabled", true);
        plugin.getConfig().set("vfx.real-light", false);
        put(ann, 0, 0, 0);
        put(bob, 0, 5, 180);
        away(cam, dan, eva);
        for (Human h : List.of(ann, bob, cam, dan, eva)) give(h, Power.GLACIER);
        forget();
        s.ticks(80);
        quiet = s.effects();
        errors("everybody is there");
    }

    // ------------------------------------------------------------------ every one of them works

    /** Ann uses it at Bob, who stands there: near, far, in between, until it hits him. */
    private static void works() {
        for (One one : mine()) stands(one);
        Thing zombie = s.mob(1.4, 6);
        for (One one : mine()) {
            boolean hurt = false;
            for (double far : new double[]{5, 2.2, 9, 1.4, 13}) {
                put(ann, 0, 0, 0);
                put(bob, 0, far, 180);
                zombie.put(at(1.4, far + 1));
                zombie.health = 20;
                zombie.v.zero();
                look(ann, bob);
                ticks(3, null);
                double[] least = {20};
                Set<Double> sizes = new HashSet<>();
                ann.fell = bob.fell = zombie.fell = 0;
                check(one + " can be used", cast(one));
                int took = over(460, k -> {
                    if (MOVING.contains(one.spec().name()) && bob.health > 0) runs(bob, k / 12 % 2 == 0 ? 0.25 : -0.25, 0);
                    if (bob.health > 0) look(ann, bob);
                    least[0] = Math.min(least[0], bob.health);
                });
                least[0] = Math.min(least[0], bob.health);
                hurt = bob.health < 20;
                check(one + " takes at most " + pm.maxPerCast(one.slot == 3) + " hearts from a player: " + hearts(bob), hearts(bob) <= pm.maxPerCast(one.slot == 3) + 0.01 && pm.maxPerCast(one.slot == 3) == (one.slot == 3 ? 7 : 5.2));
                grounded(one + " at " + far + " blocks");
                double hit = one.spec().damage() / 2, last = one.spec().finaleDamage() / 2, all = 0;
                for (Hit h : HITS) {
                    if (!h.who.equals("Bob") || h.fall) continue;
                    all += h.hearts;
                    // (the last one is what is left of the most that one cast may take)
                    check(one + ": a hit does " + hit + " or " + last + " hearts, not " + h.hearts, Math.abs(h.hearts - hit) < 0.01 || last > 0 && Math.abs(h.hearts - last) < 0.01 || Math.abs(all - pm.maxPerCast(one.slot == 3)) < 0.01);
                }
                check(one + " doesn't let anybody get hurt by falling: Ann " + ann.fell / 2 + ", Bob " + bob.fell / 2 + ", zombie " + zombie.fell / 2, ann.fell + bob.fell + zombie.fell == 0);
                check(one + " is over in good time: " + took + " ticks", took < 400);
                check(one + ": nobody ends up in the ground", !s.world.hasCollisionsIn(ann.box()) && !s.world.hasCollisionsIn(bob.box()));
                clean(one.toString());
                if (hurt) break;
            }
            check(one + " hurts whom it is used at", hurt);
        }
        s.things.remove(zombie);
    }

    // ------------------------------------------------------------------ and hurts exactly as much as it should

    /**
     * What one use of each ability does to somebody who can't be moved, all hits together, without damage.max-per-cast: since 4.4.0 every ability of a rarity about the same. In hearts, with how far away they stand (and whether the caster always looks at them).
     */
    private static final String TABLE = """
            EREBUS     5.2/1.5/s   5.2/1.5/a   49.2/1.5/s
            UMBRA      7.8/1.5/s   10.3/1.5/s  57.0/1.5/s
            ZEPHYR     5.2/1.5/s   5.2/1.5/s   20.4/1.5/s
            ODINSON    6.4/1.5/s   5.0/1.5/s   14.0/1.5/s
            ECHO       4.7/1.5/s   4.7/1.5/s   17.65/1.5/s
            STARFALL   5.0/1.5/s   5.2/1.5/s   44.5/1.5/s
            PANDORA    5.0/1.5/s   5.0/1.5/s   21.1/1.5/s
            AEON       5.0/3.0/s   5.0/1.5/s   13.6/1.5/s
            TENGU      4.8/1.5/s   5.2/1.5/s   14.4/1.5/s
            ALCHEMIST  4.7/1.5/s   4.7/1.5/s   15.2/1.5/s
            CIPHER     4.8/1.5/s   5.2/1.5/s   11.2/1.5/s
            EMBER      3.7/1.5/s   12.0/1.5/s  11.0/1.5/s
            GRAVITON   4.7/1.5/s   4.7/1.5/s   17.7/1.5/s
            BRAMBLE    4.5/1.5/s   4.5/1.5/s   10.4/1.5/s
            DRAKON     3.3/1.5/s   5.2/1.5/s   16.0/1.5/s
            SERAPH     4.7/1.5/s   26.0/1.5/s  12.1/1.5/a
            GLACIER    4.5/1.5/s   4.5/1.5/s   10.4/1.5/s
            GEODE      4.6/1.5/s   20.4/1.5/s  16.0/1.5/s
            TORRENT    4.5/1.5/s   4.5/1.5/s   18.5/1.5/s
            REAPER     4.8/1.5/s   4.8/1.5/s   11.2/1.5/s
            NIGHTFALL  4.8/1.5/s   8.2/1.5/s   13.8/1.5/s
            VAMPIRE    4.6/1.5/s   4.6/1.5/s   16.1/1.5/s
            GRIMOIRE   4.8/1.5/s   4.7/1.5/s   20.7/1.5/s
            MIASMA     4.75/1.5/s   4.6/1.5/s   13.8/1.5/s
            FENRIR     5.0/1.5/s   5.0/1.5/s   5.8/1.5/s
            WRAITH     4.6/1.5/s   4.6/1.5/s   14.4/1.5/s
            TREMOR     5.2/1.5/s   4.5/1.5/s   19.2/1.5/s
            ASHBORN    3.3/1.5/s   3.7/1.5/s   14.8/1.5/a
            VOLT       4.6/1.5/s   4.6/1.5/s   12.0/1.5/s
            DJINN      5.0/1.5/s   5.0/1.5/s   15.6/1.5/s
            ARACHNE    4.5/4/m     4.5/4/s     16.0/4/s
            CORSAIR    4.8/4/s     4.5/4/s     16.9/4/s
            FERRUM     4.6/4/s     4.6/4/s     7.5/4/s
            CANVAS     5.2/4/s     3.6/4/s     8.1/4/s
            PSION      4.7/4/s     4.7/4/s     18.6/4/s
            PHARAOH    4.4/4/s     4.7/4/s     9.8/4/s
            MEDUSA     4.8/4/a     4.8/4/s     8.0/4/m
            ARES       3.6/4/s     4.8/4/s     13.0/4/s
            MORPHEUS   5.0/4/s     5.0/4/s     15.6/4/s
            COLOSSUS   3.6/4/s     5.0/4/s     13.0/4/a
            """;

    /** Every hit does its full damage, whatever came before it. */
    private static void alone() {
        plugin.getConfig().set("damage.max-per-cast", 0);
        plugin.getConfig().set("damage.max-per-ability", 0);
        plugin.getConfig().set("damage.protection.enabled", false);
    }

    /**
     * Combos (2.14.0): one ability always does all it can, at most 5.2 hearts and an ultimate 7. All three at once don't kill somebody who was well, however
     * they are put together, but take most of their hearts; and two players who do that together do kill them.
     */
    private static DamageSource sword(Human by) { return DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(by.p).withDirectEntity(by.p).build(); }

    private static void combos() {
        check("the protection against combos is on", plugin.getConfig().getBoolean("damage.protection.enabled") && pm.maxPerCast(true) == 7 && pm.maxPerCast(false) == 5.2 && pm.comboHint().contains("7") && pm.comboHint().contains("20%"));
        for (Power p : Power.values()) {
            if (p.ordinal() % parts != part) continue;
            // (the last number: so many ticks between them)
            for (int[] order : new int[][]{{3, 2, 1, 8}, {1, 2, 3, 8}, {2, 3, 1, 8}, {1, 2, 3, 20}, {3, 1, 2, 20}}) {
                put(ann, 0, 0, 0);
                put(bob, 0, 5, 180);
                look(ann, bob);
                ticks(170, null);
                give(ann, p);
                double[] least = {20};
                HITS.clear();
                // (until the longest ultimate is over: 2.14.1)
                for (int i = 0; i < 230; i++) {
                    if (i % order[3] == 0 && i / order[3] < 3) pm.cast(ann.p, order[i / order[3]]);
                    look(ann, bob);
                    ticks(1, null);
                    least[0] = Math.min(least[0], bob.health);
                }
                check(p + " " + Arrays.toString(order) + ": all three at once leave somebody who was well alive, and hurt them badly: " + least[0] / 2 + " hearts left, " + hearts(bob) + " taken", least[0] > 0 && hearts(bob) < 9.95);
                ticks(420, null);
                bob.health = 20;
            }
        }
        // (4.4.1: whoever is frozen through is hurt by the cold itself, every two seconds. That came on top, so what Glacier did was a matter of luck)
        if (part == 0) for (int phase = 0; phase < 40; phase += 4) {
            ticks(400 + phase, null);
            put(ann, 0, 0, 0);
            put(bob, 0, 5, 180);
            look(ann, bob);
            give(ann, Power.GLACIER);
            ticks(40 + phase, null);
            bob.health = 20;
            pm.cast(ann.p, 1);
            ticks(90, null);
            double lost = (20 - bob.health) / 2;
            check("the cold does nothing on top of the Snowball: " + lost, near(lost, Power.GLACIER.ability(1).damage() / 2));
        }
        // two abilities one after the other, a little more than four seconds apart, are no combo: both do everything they can (2.14.1)
        for (Power p : new Power[]{Power.EREBUS, Power.TENGU, Power.REAPER, Power.NIGHTFALL, Power.GRIMOIRE, Power.WRAITH, Power.VAMPIRE, Power.VOLT}) {
            if (p.ordinal() % parts != part) continue;
            double[] took = new double[3];
            for (int way = 0; way < 3; way++) {
                ticks(420, null);
                put(ann, 0, 0, 0);
                put(bob, 0, 5, 180);
                look(ann, bob);
                give(ann, p);
                bob.health = 20;
                HITS.clear();
                if (way != 1) pm.cast(ann.p, 1);
                for (int i = 0; i < 86; i++) {
                    bob.health = 20;
                    ticks(1, null);
                }
                put(ann, 0, 0, 0);
                put(bob, 0, 5, 180);
                look(ann, bob);
                if (way != 0) pm.cast(ann.p, 2);
                for (int i = 0; i < 140; i++) {
                    bob.health = 20;
                    ticks(1, null);
                }
                took[way] = hearts(bob);
            }
            check(p + ": ability 2 four seconds after ability 1 does as much as alone: " + Arrays.toString(took), took[0] > 1 && took[1] > 1 && took[2] > took[0] + took[1] - 0.6);
        }
        if (part != 0) return;
        // the same hits again, one after the other, and from two players
        ticks(200, null);
        double[] did = new double[6];
        for (int i = 0; i < did.length; i++) {
            bob.health = 20;
            HITS.clear();
            plugin.combat().trueDamage((i < 3 ? ann : cam).p, bob.p, 10, Power.EMBER, "test", 0);
            did[i] = hearts(bob);
        }
        check("the first 5 hearts count in full, then 2 more, and from there on a fifth of it, whoever hits: " + Arrays.toString(did), near(did[0], 5) && near(did[1], 2.6) && near(did[2], 1) && near(did[5], 1));
        ticks(82, null);
        bob.health = 20;
        HITS.clear();
        plugin.combat().trueDamage(ann.p, bob.p, 10, Power.EMBER, "test", 0);
        check("four seconds later everything counts in full again: " + hearts(bob), near(hearts(bob), 5));
        // a sword right after an ability hits like always, and an ability right after a sword too (2.14.1)
        ticks(100, null);
        bob.health = 20;
        plugin.combat().trueDamage(ann.p, bob.p, 6, Power.EMBER, "test", 0);
        bob.p.damage(5, sword(ann));
        check("a sword right after an ability does its full damage: " + bob.health, near(bob.health, 9));
        ticks(3, null);
        bob.p.damage(5, sword(ann));
        check("and right after a sword another one does nothing, like in Minecraft: " + bob.health, near(bob.health, 9));
        plugin.combat().trueDamage(ann.p, bob.p, 4, Power.EMBER, "test", 0);
        bob.p.damage(5, sword(ann));
        check("an ability in between hits, and doesn't change that: " + bob.health, near(bob.health, 5) && bob.p.getNoDamageTicks() == 17);
        // two of them, with everything they have, on the same one
        int died = 0;
        Power[][] pairs = {{Power.REAPER, Power.VOLT}, {Power.EREBUS, Power.UMBRA}, {Power.DRAKON, Power.ECHO}, {Power.NIGHTFALL, Power.BRAMBLE}};
        for (Power[] two : pairs) {
            ticks(420, null);
            put(ann, 0, 0, 0);
            put(cam, 3, 0, 0);
            put(bob, 1.5, 5, 180);
            ticks(130, null);
            give(ann, two[0]);
            give(cam, two[1]);
            bob.health = 20;
            HITS.clear();
            double[] least = {20};
            for (int i = 0; i < 160; i++) {
                look(ann, bob);
                look(cam, bob);
                if (i % 10 == 0 && i < 30) {
                    pm.cast(ann.p, 3 - i / 10);
                    pm.cast(cam.p, 3 - i / 10);
                }
                ticks(1, null);
                least[0] = Math.min(least[0], bob.health);
            }
            if (least[0] <= 0) died++;
            if (bob.health <= 0) s.respawn(bob, 0, 5);
        }
        check("two players who use everything they have at the same time do kill somebody: " + died + " of " + pairs.length, died == pairs.length);
        away(cam);
        ticks(200, null);
        bob.health = 20;
    }

    private static boolean near(double a, double b) { return Math.abs(a - b) < 0.01; }

    private static void damage() {
        combos();
        alone();
        Map<String, String[]> table = new HashMap<>();
        for (String line : TABLE.lines().toList()) {
            String[] x = line.trim().split("\\s+");
            table.put(x[0], x);
        }
        for (One one : mine()) {
            String[] want = table.get(one.power.name());
            String[] mine = want == null ? null : want[one.slot].split("/");
            check(one + " is in the table", mine != null);
            if (mine == null) continue;
            double far = Double.parseDouble(mine[1]), total = Double.parseDouble(mine[0]);
            // (m: Bob walks from side to side)
            boolean aims = mine[2].equals("a"), walks = mine[2].equals("m");
            // (what is thrown by chance can miss once)
            double did = 0;
            for (int tries = 0; tries < 3 && Math.abs(did - total) > 0.01; tries++) {
                put(ann, 0, 0, 0);
                put(bob, 0, far, 180);
                ann.look(0, far < 2 ? 20 : 6);
                ticks(25, null);
                cast(one);
                over(460, k -> {
                    if (aims) look(ann, bob);
                    put(bob, walks ? Math.sin(k * 0.12) * 2.5 : 0, far, 180);
                });
                did = hearts(bob);
                ticks(20, null);
            }
            check(one + " does " + did + " hearts in all, as it should: " + total, Math.abs(did - total) < 0.01);
            errors(one.toString());
        }
        for (One one : mine()) {
            double want = one.slot == 1 ? 15 : one.slot == 2 ? 30 : 100;
            check(one + " takes " + pm.cooldownSeconds(one.power, one.slot) + " seconds to recharge", pm.cooldownSeconds(one.power, one.slot) == want);
        }
    }

    // ------------------------------------------------------------------ and does what its description says

    /** What an ability promises: a name for it, and whether it is so. */
    private interface Promise {
        void check(One one, Story t);
    }

    /** What happened while Ann used an ability at Bob: where both of them were in every tick (0 = before). */
    private static final class Story {
        final List<Location> a = new ArrayList<>(), b = new ArrayList<>();

        void write() {
            a.add(ann.at());
            b.add(bob.at());
        }

        double highest(List<Location> of) { return of.stream().mapToDouble(Location::getY).max().orElse(0) - 64; }

        /** How far apart they were in this tick, on the ground. */
        double apart(int k) {
            Location x = a.get(Math.min(k, a.size() - 1)), y = b.get(Math.min(k, b.size() - 1));
            return Math.hypot(x.getX() - y.getX(), x.getZ() - y.getZ());
        }

        /** How far somebody got from where they began. */
        double gone(List<Location> of) {
            double far = 0;
            for (Location l : of) far = Math.max(far, Math.hypot(l.getX() - of.get(0).getX(), l.getZ() - of.get(0).getZ()));
            return far;
        }
    }

    private static One one(Power p, int slot) { return new One(p, slot); }

    /** Ann stands at 0 0 and looks at Bob, who stands so far ahead of her, and uses it. */
    private static Story story(One one, double far) { return story(one, 0, far, true, 460, null); }

    private static Story story(One one, double x, double z, boolean aim, int most, IntConsumer each) {
        put(ann, 0, 0, 0);
        put(bob, x, z, 180);
        look(ann, bob);
        ticks(4, null);
        return go(one, aim, most, each);
    }

    /** The same with everybody where they are. */
    private static Story go(One one, boolean aim, int most, IntConsumer each) {
        Story t = new Story();
        ann.fell = bob.fell = 0;
        if (aim) look(ann, bob);
        t.write();
        check(one + " can be used", cast(one));
        int n = 0, over = 0;
        // (and a moment longer: whoever was hit last flies for a bit)
        while (n++ < most && (plugin.engine().going() > 0 || n < 12 || over++ < 8)) {
            ticks(1, k -> {
                if (aim && bob.health > 0) look(ann, bob);
                if (each != null) each.accept(k);
            });
            if (bob.health > 0 && bob.health < 8) bob.health = 20;
            t.write();
        }
        errors(one.toString());
        return t;
    }

    /**
     * Nobody hangs in the air for so long that a server would throw them out ("Flying is not enabled on this server": after 80 ticks in which
     * they don't come down). There is some time left, because a real server and a real player's game are never quite in step.
     */
    private static void grounded(String what) {
        for (Human h : List.of(ann, bob)) {
            check(what + ": " + h.name + " is in the air for " + h.floated + " ticks without coming down at all", h.floated <= 60);
            h.floated = 0;
        }
    }

    /** Bob runs this way, whatever happens to him: his game adds that to whatever he is thrown by. */
    private static void runs(Human h, double x, double z) {
        if (h.v.getX() * Math.signum(x) < Math.abs(x)) h.v.setX(h.v.getX() * 0.5 + x);
        if (h.v.getZ() * Math.signum(z) < Math.abs(z)) h.v.setZ(h.v.getZ() * 0.5 + z);
    }

    /** Seconds pass in no time here, so what is remembered of the last few gets the times it would have on a real server. */
    @SuppressWarnings("unchecked")
    private static void age(Human h) {
        try {
            var all = (Map<java.util.UUID, java.util.Deque<PowerManager.Snapshot>>) Fake.get(pm, "history");
            var was = all.get(h.p.getUniqueId());
            if (was == null) return;
            var then = new java.util.ArrayDeque<PowerManager.Snapshot>();
            long at = System.currentTimeMillis() - was.size() * 200L;
            for (PowerManager.Snapshot x : was) then.addLast(new PowerManager.Snapshot(x.loc(), x.health(), at += 200));
            all.put(h.p.getUniqueId(), then);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** Night falls smoothly: their games are told a new time of day in every tick, never far from the last one, and nothing while it stays. */
    private static void glides(One o) {
        for (Human h : List.of(ann, bob)) {
            List<Long> all = h.handle.connection.times;
            long far = 0;
            for (int i = 1; i < all.size(); i++) {
                long step = Math.floorMod(all.get(i) - all.get(i - 1), 24000L);
                far = Math.max(far, Math.min(step, 24000 - step));
            }
            check(o + ": the sun glides for " + h.name + ": " + all.size() + " steps, the biggest one " + far, all.size() > 30 && all.size() < 40 && far < 1200);
            all.clear();
        }
    }

    /** Would a server that doesn't allow flying throw them out now, because they have been in the air for too long? */
    private static boolean thrownOut(Human h, org.bukkit.event.player.PlayerKickEvent.Cause why) {
        return !s.call(new org.bukkit.event.player.PlayerKickEvent(h.p, Component.text("Flying is not enabled on this server"), Component.text(h.name + " left"), why)).isCancelled();
    }

    private static boolean silenced(Human h) { return pm.silenceRemaining(h.p) > 0; }

    /** What may still bring its player somewhere else: two that teleport, one that goes back to its egg, and three that fly. */
    private static final Set<String> MOVES = Set.of("Bifrost", "Behind You", "Egg of Rebirth", "Skybound", "Six Wings", "Burning Sky");

    /** These two only hurt whoever moves (4.0.0). */
    private static final Set<String> MOVING = Set.of("Tripwires", "Do Not Move");

    /** No ability dashes (2.13.0): whoever uses one stands where they stood, wherever the enemy is. */
    private static void stands(One one) {
        if (MOVES.contains(one.spec().name())) return;
        for (double far : new double[]{2.5, 8, 40}) {
            put(ann, 0, 0, 0);
            put(bob, 0, far, 180);
            look(ann, bob);
            ticks(3, null);
            double x = ann.x, z = ann.z;
            double[] most = {0, 0};
            cast(one);
            over(200, k -> {
                if (bob.health < 8) bob.health = 20;
                most[0] = Math.max(most[0], Math.hypot(ann.x - x, ann.z - z));
                most[1] = Math.max(most[1], ann.y - 64);
            });
            check(one + " doesn't move her with an enemy " + far + " blocks away: " + most[0] + ", " + most[1] + " high", most[0] < 0.05 && most[1] < 0.05);
        }
    }

    private static void does() {
        // (so that every hit counts)
        alone();
        Map<String, Runnable> all = new LinkedHashMap<>();
        // Void
        all.put("Maw of Nothing", () -> {
            One o = one(Power.EREBUS, 1);
            put(cam, -4.4, 6, 0);
            Story t = story(o, 0, 6, false, 460, k -> {
                if (k == 1) bob.put(at(2.4, 6));
            });
            check(o + " snaps after 16 ticks: " + first(bob), first(bob) == 16);
            check(o + " drags whoever is inside to the middle: " + bob.x, bob.x < 1.8);
            check(o + " bites nobody beside it: " + hits(cam), hits(cam) == 0);
            away(cam);
        });
        all.put("Between Worlds", () -> {
            One o = one(Power.EREBUS, 2);
            boolean[] seen = {false, true};
            double[] hurt = {0};
            // (Cam stands next to where Bob is, and Dan next to her)
            put(cam, 4, 12, 180);
            put(dan, 2, 0, 0);
            Story t = story(o, 0, 12, false, 460, k -> {
                if (k < 5 || k > 28) return;
                seen[0] |= bob.shows(ann);
                double had = ann.health;
                ann.p.damage(3, DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(bob.p).withDirectEntity(bob.p).build());
                hurt[0] += had - ann.health;
            });
            check(o + ": nobody sees or hurts her: " + seen[0] + " " + hurt[0], !seen[0] && hurt[0] == 0);
            check(o + ": space folds in where she looked, and not around her: " + first(bob) + " " + first(cam), first(bob) >= 28 && first(bob) <= 32 && hits(bob) == 1 && hits(cam) == 1 && hits(dan) == 0);
            away(cam, dan);
        });
        all.put("The Black Moon", () -> {
            One o = one(Power.EREBUS, 3);
            // (however long the tests before this one took: in the evening the sun goes back another way)
            s.noon();
            ticks(5, null);
            long[] dark = {0};
            for (Human h : List.of(ann, bob, cam)) h.handle.connection.times.clear();
            Story t = story(o, 0, 6, false, 460, k -> {
                if (!bob.relative) dark[0] = Math.max(dark[0], bob.time);
            });
            check(o + " lifts Bob into the air: " + t.highest(t.b), t.highest(t.b) > 1.8 && t.highest(t.b) < 8);
            check(o + ": night falls over him: " + dark[0], dark[0] == 18000);
            glides(o);
            check(o + " collapses twice: " + HITS.stream().filter(h -> h.hearts > 2.9).count(), hits(bob) > 20);
            // whoever is rolling next to it has a sky of their own: their star makes it night, or nothing does (roll.dramatic-sky), and it is day again afterwards
            for (boolean night : new boolean[]{false, true}) {
                plugin.getConfig().set("roll.dramatic-sky", night);
                put(cam, 6, 0, 0);
                cam.handle.connection.times.clear();
                plugin.rolls().start(cam.p, Power.GLACIER);
                long[] most = {0};
                story(o, 0, 6, false, 100, k -> {
                    if (!cam.relative) most[0] = Math.max(most[0], cam.time);
                    if (k == 60) plugin.rolls().skip(cam.p);
                });
                for (int k = 0; k < 900 && plugin.rolls().isRolling(cam.p); k++) s.ticks(1);
                ticks(200, null);
                check(o + ": somebody who rolls next to it keeps their own sky" + (night ? " (night)" : "") + ": " + cam.handle.connection.times.size() + " " + most[0] + " " + cam.time + " " + cam.relative,
                        cam.handle.connection.times.isEmpty() != night && most[0] == (night ? 18000 : 0) && cam.relative && cam.time == 0 && !plugin.rolls().isRolling(cam.p));
            }
            ann.handle.connection.times.clear();
            bob.handle.connection.times.clear();
            away(cam);
        });
        // Starfall
        all.put("Constellation", () -> {
            One o = one(Power.STARFALL, 1);
            put(cam, -5, 9, 180);
            put(dan, 5, 9, 180);
            double before = apart(cam, dan);
            story(o, 0, 12, false, 460, null);
            check(o + " throws them together: " + before + ", then " + apart(cam, dan), hits(bob) == 1 && hits(cam) == 1 && hits(dan) == 1 && apart(cam, dan) < before - 4);
            away(cam, dan);
        });
        all.put("Morningstar", () -> {
            One o = one(Power.STARFALL, 2);
            put(cam, 0, -5, 0);
            boolean[] quietNow = {false};
            Story t = story(o, 0, 4, false, 460, k -> quietNow[0] |= silenced(bob));
            check(o + " swings once around her: " + hits(bob) + " " + hits(cam), hits(bob) == 1 && hits(cam) == 1);
            check(o + " throws them away: " + t.gone(t.b), t.gone(t.b) > 2);
            check(o + " silences them", quietNow[0]);
            away(cam);
        });
        all.put("Zodiac", () -> {
            One o = one(Power.STARFALL, 3);
            story(o, 6);
            check(o + ": lances and then the wheel: " + hits(bob), hits(bob) > 15 && first(bob) > 16);
        });
        // Cipher
        all.put("Save Point", () -> {
            One o = one(Power.CIPHER, 1);
            Story t = story(o, 0, 6, false, 460, k -> {
                if (k < 40) runs(bob, 0.25, 0);
            });
            check(o + " puts Bob back where he stood: he was " + t.gone(t.b) + " away, and is at " + bob.x, t.gone(t.b) > 4 && Math.abs(t.b.get(42).getX()) < 1 && first(bob) == 40);
            // somebody has built a wall there in the meantime (2.10.1)
            int[] stuck = {0};
            story(o, 0, 6, false, 460, k -> {
                if (k < 40) runs(bob, 0.25, 0);
                if (k == 38) for (int x = -1; x <= 0; x++) for (int y = 64; y < 67; y++) for (int z = 5; z <= 6; z++) s.block(x, y, z, Material.STONE);
                if (s.world.hasCollisionsIn(bob.box())) stuck[0]++;
            });
            s.clear();
            check(o + " doesn't put him into a wall: " + stuck[0], stuck[0] == 0 && hits(bob) == 1);
        });
        all.put("Cut and Paste", () -> {
            One o = one(Power.CIPHER, 2);
            story(o, 5);
            check(o + " puts Bob behind her: " + bob.z, bob.z < -1 && hits(bob) == 1);
        });
        all.put("Format", () -> {
            One o = one(Power.CIPHER, 3);
            boolean[] quietNow = {false};
            Story t = story(o, 0, 8, false, 460, k -> {
                if (k > 8) runs(bob, 0.2, 0);
                quietNow[0] |= silenced(bob);
            });
            check(o + " lets nobody out: " + t.b.stream().mapToDouble(Location::getX).max().orElse(0), t.b.subList(0, 78).stream().allMatch(l -> l.getX() < 7) && t.gone(t.b) > 2);
            check(o + ": no power works in there", quietNow[0]);
        });
        // Seraph
        all.put("Dawn's Edge", () -> {
            One o = one(Power.SERAPH, 1);
            put(cam, -7, 5, 0);
            put(dan, 0, -4, 0);
            story(o, 6, 5, false, 460, null);
            HITS.clear();
            put(ann, 0, 0, 0);
            put(bob, 6, 5, 180);
            put(cam, -6, 5, 180);
            go(o, false, 460, null);
            check(o + " cuts from the left (" + first(bob) + ") to the right (" + first(cam) + "), and nobody behind her: " + hits(dan), first(bob) > 0 && first(cam) > first(bob) && hits(dan) == 0);
            away(cam, dan);
        });
        all.put("Halo", () -> {
            One o = one(Power.SERAPH, 2);
            Thing[] arrow = {null};
            Story t = story(o, 0, 7, false, 460, k -> {
                if (k == 20) arrow[0] = s.shot(org.bukkit.entity.Arrow.class, bob, new Location(s.world, 0, 65, 6), new Vector(0, 0, -0.9));
                if (k > 40 && k < 60) runs(bob, 0, -0.3);
            });
            check(o + " burns arrows", arrow[0] != null && !arrow[0].valid);
            check(o + " throws back whoever touches it: " + hits(bob) + ", nearest " + t.b.stream().mapToDouble(l -> l.toVector().distance(new Vector(0, 64, 0))).min().orElse(0), hits(bob) >= 1 && t.b.stream().allMatch(l -> l.getZ() > 1.6));
        });
        all.put("Six Wings", () -> {
            One o = one(Power.SERAPH, 3);
            Story t = story(o, 9);
            check(o + ": she rises " + t.highest(t.a), t.highest(t.a) > 4 && t.highest(t.a) < 7);
            check(o + ": volley after volley hits Bob: " + hits(bob), hits(bob) >= 6);
        });
        // Nightfall
        all.put("Closing Moons", () -> {
            One o = one(Power.NIGHTFALL, 1);
            story(o, 9);
            check(o + " both cut Bob: " + hits(bob), hits(bob) == 2);
        });
        all.put("Shadow Nail", () -> {
            One o = one(Power.NIGHTFALL, 2);
            Story t = story(o, 0, 6, false, 460, k -> {
                if (k > 10) runs(bob, 0.2, 0.2);
            });
            check(o + ": Bob can't get away: " + t.gone(t.b.subList(0, 60)), t.gone(t.b.subList(0, 60)) < 5.2 && hits(bob) == 7);
        });
        all.put("Crimson Hunt", () -> {
            One o = one(Power.NIGHTFALL, 3);
            boolean[] seen = {false};
            story(o, 0, 5, false, 460, k -> {
                if (k > 2 && k < 118) seen[0] |= bob.shows(ann);
            });
            check(o + ": nobody sees her, and her claws find Bob: " + seen[0] + " " + hits(bob), !seen[0] && hits(bob) == 12);
        });
        // Wraith
        all.put("Restless Soul", () -> {
            One o = one(Power.WRAITH, 1);
            // (Bob is far to the side: she turns while it flies)
            Story t = story(o, 12, 12, false, 460, k -> {
                if (k == 1) ann.look(0, 0);
                if (k > 8) look(ann, bob);
            });
            check(o + " goes where she looks: " + first(bob), first(bob) > 10);
        });
        all.put("Behind You", () -> {
            One o = one(Power.WRAITH, 2);
            Story t = story(o, 0, 9, false, 460, null);
            check(o + ": she is behind Bob: " + ann.z, ann.z > 9.5 && t.a.get(1).distance(t.b.get(1)) < 3 && hits(bob) == 1);
            // Bob stands at the end of the world: nobody is sent out of it (2.14.1)
            s.border = 9.4;
            Story u = story(o, 0, 9, false, 460, null);
            check(o + ": at the world border she comes out next to him: " + ann.x + " " + ann.z, ann.z <= 9.4 && Math.abs(ann.x) <= 9.4 && u.a.get(1).distance(u.b.get(1)) < 3 && hits(bob) == 1);
            s.border = 1e7;
        });
        all.put("Funeral March", () -> {
            One o = one(Power.WRAITH, 3);
            for (int x = -9; x <= 9; x++) for (int y = 64; y < 69; y++) s.block(x, y, 4, Material.STONE);
            story(o, 0, 8, false, 460, null);
            s.clear();
            check(o + " goes through walls: " + hits(bob), hits(bob) >= 5);
        });
        // Eclipse
        all.put("Six Suns", () -> {
            One o = one(Power.UMBRA, 1);
            Story t = story(o, 0, 9, true, 460, null);
            check(o + ": one after the other hits Bob: " + hits(bob), hits(bob) == 6);
        });
        all.put("Ring of Fire", () -> {
            One o = one(Power.UMBRA, 2);
            Story t = story(o, 0, 8, false, 460, k -> {
                if (k < 60) runs(bob, 0.2, 0);
            });
            check(o + ": nobody gets out of it: " + t.gone(t.b.subList(0, 60)), t.gone(t.b.subList(0, 60)) < 7 && hits(bob) == 7);
        });
        all.put("Totality", () -> {
            One o = one(Power.UMBRA, 3);
            long[] dark = {0};
            for (Human h : List.of(ann, bob)) h.handle.connection.times.clear();
            // (in the morning: the sun goes back the short way)
            s.day = 24000 + 1000 - s.tick % 24000;
            story(o, 0, 6, false, 460, k -> {
                if (k == 60) dark[0] = bob.time;
            });
            s.day = 6000;
            check(o + ": it turns dark: " + dark[0] + ", and it hits Bob again and again: " + hits(bob), dark[0] == 18000 && hits(bob) > 14);
            glides(o);
        });
        // Pandora
        all.put("Loaded Dice", () -> {
            One o = one(Power.PANDORA, 1);
            story(o, 10);
            check(o + " hits Bob once: " + hits(bob), hits(bob) == 1);
        });
        all.put("Jack-in-the-Box", () -> {
            One o = one(Power.PANDORA, 2);
            Story t = story(o, 0, 8, false, 460, null);
            check(o + " throws Bob into the air after its song: " + first(bob) + " " + t.highest(t.b), first(bob) == 24 && t.highest(t.b) > 1.2);
        });
        all.put("All Evils", () -> {
            One o = one(Power.PANDORA, 3);
            Story t = story(o, 0, 6, false, 460, null);
            check(o + " fly at Bob, and the lid drags him in: " + hits(bob) + " " + t.apart(99), hits(bob) == 14 && t.b.stream().mapToDouble(Location::getZ).min().orElse(9) < 5);
        });
        // Ember
        all.put("Sticky Ember", () -> {
            One o = one(Power.EMBER, 1);
            Story t = story(o, 0, 6, false, 460, k -> {
                if (k > 6 && k < 40) runs(bob, 0.25, 0);
            });
            check(o + " sticks to Bob, wherever he runs: " + bob.x + ", " + hits(bob), hits(bob) == 1 && t.b.get(first(bob)).getX() > 3);
        });
        all.put("Trail of Fire", () -> {
            One o = one(Power.EMBER, 2);
            boolean[] fast = {false};
            Story t = story(o, 0, -3, false, 460, k -> {
                if (k < 100) runs(ann, 0, 0.3);
                if (k < 140) runs(bob, 0, 0.28);
                if (k == 50) fast[0] = ann.changed();
            });
            check(o + ": she runs faster, and Bob, who follows her, burns: " + fast[0] + " " + hits(bob), fast[0] && !ann.changed() && hits(bob) >= 4);
        });
        all.put("Volcano", () -> {
            One o = one(Power.EMBER, 3);
            story(o, 0, 8, false, 460, k -> {
                if (k == 1) bob.put(at(4, 8));
            });
            check(o + " throws bombs at Bob: " + hits(bob), hits(bob) >= 6 && hits(bob) <= 11);
        });
        // Glacier
        all.put("Snowball", () -> {
            One o = one(Power.GLACIER, 1);
            Story t = story(o, 0, 5, false, 460, null);
            check(o + " takes Bob along: " + t.gone(t.b), hits(bob) == 1 && t.gone(t.b) > 5);
        });
        all.put("Black Ice", () -> {
            One o = one(Power.GLACIER, 2);
            Story t = story(o, 0, 7, false, 460, null);
            double slid = 0;
            for (int k = 1; k < 28; k++) slid += t.b.get(k).toVector().distance(t.b.get(k - 1).toVector());
            check(o + ": Bob can't stop sliding: " + slid + ", and flies up: " + t.highest(t.b), slid > 5 && t.highest(t.b) > 0.8 && first(bob) == 29);
        });
        all.put("Snow Globe", () -> {
            One o = one(Power.GLACIER, 3);
            Story t = story(o, 0, 8, false, 460, k -> {
                if (k > 8 && k < 80) runs(bob, 0.2, 0);
            });
            check(o + ": Bob doesn't get out: " + t.gone(t.b.subList(0, 78)) + ", " + hits(bob), t.gone(t.b.subList(0, 78)) < 7 && hits(bob) == 8);
        });
        // Vampire
        all.put("Swarm of Bats", () -> {
            One o = one(Power.VAMPIRE, 1);
            boolean[] seen = {true};
            put(cam, 4, 9.6, 0);
            put(ann, 0, 0, 0);
            Story t = story(o, 0, 5, false, 460, k -> {
                if (k == 1) ann.health = 10;
                if (k > 2 && k < 22) seen[0] &= bob.shows(ann);
            });
            check(o + ": the bats bite Bob on their way out and Cam on their way back, once each, and she feels better: " + first(bob) + " " + first(cam) + " " + ann.health, seen[0] && hits(bob) == 1 && hits(cam) == 1 && first(bob) < 12 && first(cam) > 12 && ann.health > 10);
            away(cam);
        });
        all.put("Buried Alive", () -> {
            One o = one(Power.VAMPIRE, 2);
            Story t = story(o, 0, 7, false, 460, k -> {
                if (k == 1) ann.health = 10;
                if (k > 6 && k < 30) runs(bob, 0.2, 0);
            });
            check(o + ": Bob can't leave: " + t.gone(t.b.subList(0, 30)) + ", and she feels better: " + ann.health, t.gone(t.b.subList(0, 30)) < 1.6 && first(bob) == 30 && ann.health > 10);
        });
        all.put("Blood Chalice", () -> {
            One o = one(Power.VAMPIRE, 3);
            Story t = story(o, 0, 8, false, 460, k -> {
                if (k == 1) {
                    ann.health = 6;
                    bob.put(at(5, 8));
                }
            });
            check(o + " drinks from Bob: " + hits(bob) + ", pulls him: " + bob.x + ", and she drinks too: " + ann.health, hits(bob) == 10 && ann.health > 6 && t.b.stream().mapToDouble(Location::getX).min().orElse(9) < 4);
        });
        // Tremor
        all.put("Dominoes", () -> {
            One o = one(Power.TREMOR, 1);
            put(cam, 2, 14, 180);
            for (double far : new double[]{2, 7, 14}) {
                HITS.clear();
                story(o, 0, far, false, 460, null);
                check(o + ": the last one falls on Bob, " + far + " blocks away, once and after a while: " + hits(bob) + ", " + first(bob), hits(bob) == 1 && first(bob) >= 14 && first(bob) < 45);
                ticks(40, null);
            }
            away(cam);
        });
        all.put("Catapult", () -> {
            One o = one(Power.TREMOR, 2);
            Story t = story(o, 0, 7, false, 460, null);
            check(o + " throws Bob into the sky: " + t.highest(t.b), t.highest(t.b) > 3 && bob.fell == 0);
            // she looks at her own feet: it comes up in front of her, and doesn't throw her (2.13.0)
            put(ann, 0, 0, 0);
            put(bob, 0, 2, 180);
            ann.look(0, 90);
            t = go(o, false, 460, null);
            check(o + " throws whoever is right in front of her, and never her: " + t.highest(t.b) + " " + t.highest(t.a), t.highest(t.b) > 3 && t.highest(t.a) < 0.05 && hits(ann) == 0);
        });
        all.put("Earthquake", () -> {
            One o = one(Power.TREMOR, 3);
            put(cam, 4, 0, 0);
            story(o, 0, 5, false, 460, k -> {
                // (Bob hangs in the air)
                bob.put(new Location(s.world, 0, 66, 5));
                bob.v.zero();
            });
            bob.floated = 0;
            check(o + " hits who stands on the ground (" + hits(cam) + "), and nobody in the air (" + hits(bob) + ")", hits(cam) >= 5 && hits(bob) == 0);
            away(cam);
        });
        // Zephyr
        all.put("Skybound", () -> {
            One o = one(Power.ZEPHYR, 1);
            ann.fell = 0;
            Story t = story(o, 0, 3, false, 460, k -> ann.look(0, 5));
            ticks(80, null);
            check(o + ": she flies up " + t.highest(t.a) + ", glides " + t.gone(t.a) + " and lands softly: " + ann.fell, t.highest(t.a) > 5 && t.gone(t.a) > 10 && ann.fell == 0 && hits(bob) == 1 && t.gone(t.b) > 1.5);
        });
        all.put("Deep Breath", () -> {
            One o = one(Power.ZEPHYR, 2);
            Story t = story(o, 0, 7, false, 460, null);
            check(o + ": Bob comes close: " + t.apart(14) + ", and flies: " + t.gone(t.b), t.apart(14) < 4.5 && bob.z > 7.5 && hits(bob) == 2);
        });
        all.put("Jet Stream", () -> {
            One o = one(Power.ZEPHYR, 3);
            Story t = story(o, 0, 6, false, 460, null);
            check(o + " carries Bob along: " + t.gone(t.b) + ", " + hits(bob), t.gone(t.b) > 15 && hits(bob) >= 2);
            put(ann, 0, 0, 0);
            put(bob, 30, 30, 0);
            t = go(o, false, 130, k -> {
                if (k < 20) runs(ann, 0, 0.3);
            });
            check(o + " doesn't carry her, wherever she runs: " + t.gone(t.a), t.gone(t.a) < 9);
        });
        // Aeon
        all.put("Pendulum", () -> {
            One o = one(Power.AEON, 1);
            story(o, 4);
            check(o + " swings through Bob once: " + hits(bob), hits(bob) == 1);
        });
        all.put("Yesterday", () -> {
            One o = one(Power.AEON, 2);
            put(ann, -12, 0, 0);
            put(bob, 30, 30, 0);
            give(ann, Power.AEON);
            pm.forgetHistory(ann.p);
            // she walks along, and three seconds later Bob stands where she was
            for (int k = 0; k < 80; k++) {
                ann.x += 0.2;
                s.ticks(1);
            }
            put(bob, -2, 0, 0);
            age(ann);
            Story t = go(o, false, 460, null);
            check(o + " runs through Bob: " + hits(bob) + " after " + first(bob), hits(bob) == 1 && first(bob) > 2);
        });
        all.put("Stroke of Midnight", () -> {
            One o = one(Power.AEON, 3);
            boolean[] slow = {false};
            story(o, 0, 8, false, 460, k -> {
                if (k == 40) slow[0] = bob.changed();
            });
            ticks(10, null);
            check(o + ": Bob is slower on it, and not afterwards: " + slow[0] + " " + bob.changed() + ", " + hits(bob), slow[0] && !bob.changed() && hits(bob) >= 5 && hits(bob) <= 8);
        });
        // Graviton
        all.put("One Thousand Tons", () -> {
            One o = one(Power.GRAVITON, 1);
            story(o, 0, 8, false, 460, k -> {
                if (k == 1) bob.put(at(3.4, 8));
            });
            check(o + " pulls Bob into the crater: " + bob.x + " " + bob.z + " " + HITS, first(bob) == 16 && bob.x < 2.6);
        });
        all.put("Satellite", () -> {
            One o = one(Power.GRAVITON, 2);
            Story t = story(o, 0, 7, false, 460, null);
            double around = 0;
            for (int k = 1; k < 30; k++) {
                Vector x = t.b.get(k - 1).toVector().subtract(t.a.get(k - 1).toVector()), y = t.b.get(k).toVector().subtract(t.a.get(k).toVector());
                around += Math.IEEEremainder(Math.atan2(y.getZ(), y.getX()) - Math.atan2(x.getZ(), x.getX()), 2 * Math.PI);
            }
            ticks(30, null);
            check(o + ": Bob circles her: " + Math.round(Math.toDegrees(around)) + " degrees, and flies " + apart(ann, bob), Math.abs(around) > 5 && apart(ann, bob) > 5 && hits(bob) == 1);
        });
        all.put("Fall Up", () -> {
            One o = one(Power.GRAVITON, 3);
            bob.fell = 0;
            boolean[] stays = {false, false, false};
            Story t = story(o, 0, 8, false, 460, k -> {
                if (k == 60) stays[0] = !thrownOut(bob, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_PLAYER);
                if (k == 60) stays[1] = thrownOut(bob, org.bukkit.event.player.PlayerKickEvent.Cause.KICK_COMMAND) && thrownOut(cam, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_PLAYER);
            });
            ticks(20, null);
            stays[2] = thrownOut(bob, org.bukkit.event.player.PlayerKickEvent.Cause.FLYING_PLAYER);
            check(o + ": a server doesn't throw Bob out for hanging there, but for everything else, and afterwards: " + Arrays.toString(stays), stays[0] && stays[1] && stays[2]);
            long up = t.b.stream().filter(l -> l.getY() > 66.5).count();
            check(o + ": Bob hangs in the air for " + up + " ticks, " + t.highest(t.b) + " high, and comes down: " + bob.y, up > 50 && bob.y < 65 && hits(bob) == 11 && bob.fell == 0);
        });
        // Geode
        all.put("Shatterstar", () -> {
            One o = one(Power.GEODE, 1);
            put(cam, -4.6, 17, 180);
            put(dan, 4.6, 17, 180);
            story(o, 0, 18, false, 460, null);
            check(o + " breaks into a fan: " + hits(bob) + " " + hits(cam) + " " + hits(dan), hits(bob) == 1 && hits(cam) == 1 && hits(dan) == 1);
            away(cam, dan);
        });
        all.put("Prism", () -> {
            One o = one(Power.GEODE, 2);
            story(o, 0, 8, false, 460, k -> {
                if (k == 1) bob.put(at(5, 8));
            });
            check(o + ": its beams come round again and again: " + hits(bob), hits(bob) >= 3 && hits(bob) <= 12);
        });
        all.put("Crystal Tide", () -> {
            One o = one(Power.GEODE, 3);
            put(cam, 0, -6, 0);
            story(o, 4);
            check(o + " rolls to every side: " + hits(bob) + " " + hits(cam), hits(bob) >= 4 && hits(cam) >= 4);
            away(cam);
        });
        // Grimoire
        all.put("Paper Cuts", () -> {
            One o = one(Power.GRIMOIRE, 1);
            story(o, 0, 8, false, 460, k -> runs(bob, 0.2, 0));
            check(o + ": three pages follow Bob: " + hits(bob), hits(bob) == 3);
        });
        all.put("Slammed Shut", () -> {
            One o = one(Power.GRIMOIRE, 2);
            boolean[] quietNow = {false};
            story(o, 0, 8, false, 460, k -> quietNow[0] |= silenced(bob));
            check(o + " shuts on Bob and silences him: " + first(bob), first(bob) == 15 && quietNow[0]);
        });
        all.put("The Last Word", () -> {
            One o = one(Power.GRIMOIRE, 3);
            story(o, 0, 6, false, 460, null);
            check(o + ": twelve strokes and the word: " + hits(bob), hits(bob) == 13);
        });
        // Ashborn
        all.put("Firebird", () -> {
            One o = one(Power.ASHBORN, 1);
            put(cam, 0, 13, 180);
            story(o, 0, 6, false, 460, null);
            check(o + " flies through both: " + hits(bob) + " " + hits(cam), hits(bob) == 1 && hits(cam) == 1);
            away(cam);
        });
        all.put("Egg of Rebirth", () -> {
            One o = one(Power.ASHBORN, 2);
            Story t = story(o, 0, 4, false, 460, k -> {
                if (k < 36) runs(ann, -0.3, 0);
                if (k == 30) ann.health = 5;
            });
            check(o + ": she is back at her egg: " + t.gone(t.a) + " away, then " + ann.x + " " + ann.z + ", with " + ann.health, t.gone(t.a) > 6 && Math.abs(ann.x) < 2.2 && Math.abs(ann.z) < 2.5 && ann.health >= 19 && first(bob) == 40);
        });
        all.put("Burning Sky", () -> {
            One o = one(Power.ASHBORN, 3);
            ann.fell = 0;
            Story t = story(o, 0, 9, true, 460, null);
            ticks(40, null);
            check(o + ": she flies " + t.highest(t.a) + " high and " + t.gone(t.a) + " far, fire falls on Bob: " + hits(bob) + ", and she lands softly: " + ann.fell, t.highest(t.a) > 3 && t.gone(t.a) > 5 && hits(bob) >= 4 && ann.fell == 0);
        });
        // Odinson
        all.put("Worthy", () -> {
            One o = one(Power.ODINSON, 1);
            story(o, 0, 9, false, 460, null);
            check(o + " strikes Bob where it lands and on its way home: " + hits(bob), hits(bob) == 2);
        });
        all.put("Bifrost", () -> {
            One o = one(Power.ODINSON, 2);
            Story t = story(o, 0, 14, false, 460, null);
            check(o + " sets her down by Bob: " + ann.z + ", after " + first(bob), ann.z > 11 && first(bob) == 14 && hits(bob) == 1);
        });
        all.put("World Serpent", () -> {
            One o = one(Power.ODINSON, 3);
            Story t = story(o, 0, 9, false, 460, k -> {
                if (k > 12) runs(bob, 0.2, 0);
            });
            check(o + " holds Bob: " + t.gone(t.b.subList(0, 78)) + ", " + hits(bob), t.gone(t.b.subList(0, 78)) < 7 && hits(bob) >= 10);
        });
        // Tengu
        all.put("One Cut", () -> {
            One o = one(Power.TENGU, 1);
            put(cam, 0, 13, 180);
            put(dan, 3, 6, 180);
            story(o, 0, 5, false, 460, null);
            check(o + " cuts everyone in the line at the same time, and nobody beside it: " + first(bob) + " " + first(cam) + " " + hits(dan), first(bob) == 10 && first(cam) == 10 && hits(bob) == 1 && hits(cam) == 1 && hits(dan) == 0);
            away(cam, dan);
        });
        all.put("Homecoming", () -> {
            One o = one(Power.TENGU, 2);
            story(o, 0, 3, false, 460, null);
            check(o + ": at most four feathers hit Bob: " + hits(bob) + ", on their way back: " + first(bob), hits(bob) == 4 && first(bob) > 17);
        });
        all.put("The Great Tengu", () -> {
            One o = one(Power.TENGU, 3);
            Story t = story(o, 0, 4, true, 460, null);
            check(o + " blows Bob away: " + t.gone(t.b) + ", " + hits(bob), t.gone(t.b) > 4 && hits(bob) >= 3);
        });
        // Bramble
        all.put("Flytrap", () -> {
            One o = one(Power.BRAMBLE, 1);
            put(cam, 40, 40, 0);
            put(ann, 0, 0, 0);
            put(bob, 0, 30, 180);
            look(ann, new Vector(0, 64, 8));
            boolean[] held = {false};
            Story t = go(o, false, 460, k -> {
                if (k == 200) bob.put(at(1.5, 8));
                if (k > 210 && k < 220) runs(bob, 0.2, 0);
            });
            check(o + " waits, and snaps when Bob comes: " + first(bob), first(bob) >= 200 && first(bob) < 212);
        });
        all.put("Vine Swing", () -> {
            One o = one(Power.BRAMBLE, 2);
            double[] far = {0, 0, 0};
            put(cam, 2.6, 14, 180);
            story(o, 0, 14, false, 460, k -> {
                if (k > 34) return;
                far[0] = Math.min(far[0], bob.x);
                far[1] = Math.max(far[1], bob.x);
                far[2] = Math.max(far[2], bob.y - 64);
            });
            check(o + " swings Bob to both sides, off the ground, and into Cam: " + far[0] + " " + far[1] + " " + far[2] + " " + first(bob) + " " + first(cam), far[0] < -1.6 && far[1] > 1.6 && far[2] > 0.7 && far[2] < 5 && hits(bob) == 1 && hits(cam) == 1 && first(cam) > first(bob));
            away(cam);
        });
        all.put("Angry Forest", () -> {
            One o = one(Power.BRAMBLE, 3);
            Story t = story(o, 0, 9, false, 460, k -> {
                if (k > 12) runs(bob, 0.2, 0);
            });
            check(o + ": its roots hold Bob: " + t.gone(t.b.subList(0, 78)) + ", " + hits(bob), t.gone(t.b.subList(0, 78)) < 8.5 && hits(bob) >= 7);
        });
        // Torrent
        all.put("Bubble", () -> {
            One o = one(Power.TORRENT, 1);
            Story t = story(o, 0, 7, false, 460, null);
            check(o + " floats up with Bob: " + t.highest(t.b), t.highest(t.b) > 2 && hits(bob) == 1 && bob.fell == 0);
        });
        all.put("Surf's Up", () -> {
            One o = one(Power.TORRENT, 2);
            double[] high = {0};
            Story t = story(o, 0, 5, false, 460, k -> high[0] = Math.max(high[0], bob.y - 64));
            check(o + " carries Bob off on its crest: " + t.gone(t.b) + ", " + high[0] + " high", t.gone(t.b) > 12 && high[0] > 1.6 && high[0] < 6 && hits(bob) == 1);
        });
        all.put("Kraken", () -> {
            One o = one(Power.TORRENT, 3);
            story(o, 0, 9, false, 460, null);
            check(o + " beats Bob, and squeezes: " + hits(bob), hits(bob) == 11);
        });
        // Miasma
        all.put("Wasps", () -> {
            One o = one(Power.MIASMA, 1);
            Story t = story(o, 0, 6, false, 460, k -> runs(bob, 0.27, 0));
            check(o + " follow Bob wherever he runs: " + t.gone(t.b) + ", " + hits(bob), t.gone(t.b) > 8 && hits(bob) == 5);
        });
        all.put("Plague Toad", () -> {
            One o = one(Power.MIASMA, 2);
            story(o, 5, 9, false, 460, k -> {
                if (k == 1) ann.look(0, 5);
            });
            check(o + " hops after Bob: " + first(bob), hits(bob) == 1 && first(bob) > 8);
        });
        all.put("Creeping Fog", () -> {
            One o = one(Power.MIASMA, 3);
            put(cam, 7, 10, 0);
            story(o, 0, 10, false, 460, null);
            check(o + " grows: Bob is in it from the start (" + first(bob) + "), Cam later (" + first(cam) + ")", hits(bob) >= 5 && first(cam) > first(bob) && hits(cam) >= 1);
            away(cam);
        });
        // Volt
        all.put("Ball Lightning", () -> {
            One o = one(Power.VOLT, 1);
            put(cam, 2, 7, 0);
            put(dan, -2, 9, 0);
            put(eva, 2, 11, 0);
            Thing zombie = s.mob(-2, 13), other = s.mob(0, 16);
            story(o, 0, 5, false, 460, null);
            int struck = (int) HITS.stream().map(Hit::who).distinct().count();
            check(o + " strikes four of them, once each: " + struck + " " + HITS.size(), struck == 4 && HITS.size() == 4);
            s.things.remove(zombie);
            s.things.remove(other);
            away(cam, dan, eva);
        });
        all.put("Live Wire", () -> {
            One o = one(Power.VOLT, 2);
            put(cam, 0.8, 9, 0);
            put(dan, -0.8, 12, 0);
            put(eva, 0, 15, 0);
            story(o, 0, 6, false, 460, null);
            check(o + " shocks three of the four in its way, once each: " + hits(bob) + " " + hits(cam) + " " + hits(dan) + " " + hits(eva), hits(bob) == 1 && hits(cam) + hits(dan) + hits(eva) == 2 && Math.max(hits(cam), Math.max(hits(dan), hits(eva))) == 1);
            away(cam, dan, eva);
        });
        all.put("High Voltage", () -> {
            One o = one(Power.VOLT, 3);
            Story t = story(o, 0, 9, false, 460, k -> {
                if (k > 12 && k < 118) runs(bob, 0.2, 0);
            });
            check(o + ": Bob doesn't get out: " + t.gone(t.b.subList(0, 118)) + ", " + hits(bob), t.gone(t.b.subList(0, 118)) < 9 && hits(bob) == 12);
        });
        // Echo
        all.put("Ricochet", () -> {
            One o = one(Power.ECHO, 1);
            // she looks at a wall, and Bob stands far to the side
            for (int x = -12; x <= 12; x++) for (int y = 64; y < 70; y++) s.block(x, y, 9, Material.STONE);
            put(ann, 0, 0, 0);
            put(bob, 7, 1, 0);
            ann.look(0, 0);
            go(o, false, 460, null);
            s.clear();
            check(o + " bounces off the wall and finds Bob: " + first(bob), hits(bob) == 1 && first(bob) > 6);
        });
        all.put("Stolen Voice", () -> {
            One o = one(Power.ECHO, 2);
            put(cam, 3, 9, 0);
            boolean[] quietNow = {false};
            story(o, 0, 8, false, 460, k -> quietNow[0] |= silenced(bob));
            check(o + ": Bob screams, and Cam hears it: " + first(bob) + " " + first(cam), first(bob) == 12 && first(cam) == 12 && quietNow[0]);
            away(cam);
        });
        all.put("Crescendo", () -> {
            One o = one(Power.ECHO, 3);
            put(cam, 0, -8.5, 0);
            story(o, 0, 3, false, 460, null);
            check(o + ": every beat goes further: Bob hears " + hits(bob) + ", Cam " + hits(cam), hits(bob) > hits(cam) && hits(cam) >= 2);
            away(cam);
        });
        // Alchemist
        all.put("Chain Reaction", () -> {
            One o = one(Power.ALCHEMIST, 1);
            for (Human h : List.of(cam, dan, eva)) put(h, h == cam ? 4 : h == dan ? -4 : 0, h == eva ? 12.5 : 8, 0);
            story(o, 0, 8, false, 460, null);
            check(o + " bursts and bursts again: " + hits(bob) + " " + hits(cam) + " " + hits(dan) + " " + hits(eva), hits(bob) == 1 && hits(cam) + hits(dan) + hits(eva) >= 1 && hits(cam) <= 1 && hits(dan) <= 1 && hits(eva) <= 1);
            away(cam, dan, eva);
        });
        all.put("Shrinking Brew", () -> {
            One o = one(Power.ALCHEMIST, 2);
            double[] small = {1};
            story(o, 0, 6, false, 460, k -> small[0] = Math.min(small[0], bob.scale()));
            ticks(110, null);
            check(o + " makes Bob half as big: " + small[0] + ", and he grows again: " + bob.scale(), Math.abs(small[0] - 0.5) < 0.01 && bob.scale() == 1);
        });
        all.put("Midas Touch", () -> {
            One o = one(Power.ALCHEMIST, 3);
            boolean[] slow = {false};
            story(o, 0, 8, false, 460, k -> {
                if (k == 60) slow[0] = bob.changed();
            });
            ticks(10, null);
            check(o + ": Bob gets slower and slower, and then he is free: " + slow[0] + " " + bob.changed(), slow[0] && !bob.changed() && hits(bob) == 8);
        });
        // Drakon
        all.put("Snapping Jaws", () -> {
            One o = one(Power.DRAKON, 1);
            Story t = story(o, 0, 8, false, 460, null);
            check(o + " pull Bob back with them: " + t.apart(0) + ", then " + t.apart(999), hits(bob) == 1 && t.apart(999) < 5);
        });
        all.put("Roar of Dread", () -> {
            One o = one(Power.DRAKON, 2);
            float[] turned = {0};
            Story t = story(o, 0, 4, false, 460, k -> {
                if (k == 4) turned[0] = bob.yaw;
            });
            check(o + ": Bob turns round (" + turned[0] + ") and runs: " + t.gone(t.b), Math.abs(Math.IEEEremainder(turned[0], 360)) < 20 && t.gone(t.b) > 3);
        });
        all.put("Dragonstrafe", () -> {
            One o = one(Power.DRAKON, 3);
            put(cam, 0, 26, 0);
            story(o, 0, 5, false, 460, null);
            check(o + " burns the whole road: Bob from " + first(bob) + ", Cam from " + first(cam), hits(bob) >= 10 && first(cam) > first(bob) && hits(cam) >= 10);
            away(cam);
        });
        // Reaper
        all.put("Harvest", () -> {
            One o = one(Power.REAPER, 1);
            Story t = story(o, 0, 9, false, 460, null);
            check(o + " drags Bob to her feet: " + t.apart(0) + ", then " + t.apart(999) + ", " + hits(bob), t.apart(999) < 6 && hits(bob) == 2);
        });
        all.put("Last Candle", () -> {
            One o = one(Power.REAPER, 2);
            Story t = story(o, 0, 8, false, 460, k -> {
                if (k < 60) runs(bob, 0.27, 0.1);
            });
            check(o + " brings Bob back from " + t.gone(t.b) + " blocks away: " + t.apart(62), t.gone(t.b) > 8 && t.apart(62) < 4 && first(bob) == 60);
        });
        all.put("Death Walks", () -> {
            One o = one(Power.REAPER, 3);
            put(cam, 8, 9, 0);
            story(o, 0, 9, false, 460, null);
            check(o + " from one to the next: " + hits(bob) + " " + hits(cam), hits(bob) >= 2 && hits(cam) >= 2);
            away(cam);
        });
        // Fenrir
        all.put("The Pack", () -> {
            One o = one(Power.FENRIR, 1);
            put(cam, 5, 9, 0);
            put(dan, -5, 9, 0);
            story(o, 0, 8, false, 460, null);
            check(o + ": each wolf bites somebody else: " + hits(bob) + " " + hits(cam) + " " + hits(dan), hits(bob) == 1 && hits(cam) == 1 && hits(dan) == 1);
            away(cam, dan);
        });
        all.put("Over the Shoulder", () -> {
            One o = one(Power.FENRIR, 2);
            for (double far : new double[]{2.5, 7, 13}) {
                double[] high = {0};
                Story t = story(o, 0, far, false, 460, k -> {
                    if (Math.abs(bob.z - ann.z) < 1.5) high[0] = Math.max(high[0], bob.y - 64);
                });
                ticks(30, null);
                check(o + " throws Bob, who was " + far + " away, over her head and far behind her: " + high[0] + " high, she is at " + ann.z + ", he at " + bob.z, bob.z < ann.z - 4 && bob.z > ann.z - 14 && (far < 4 || high[0] > 2.2) && hits(bob) == 1 && first(bob) == 6);
            }
        });
        all.put("True Form", () -> {
            One o = one(Power.FENRIR, 3);
            double[] big = {1};
            story(o, 0, 4, false, 460, k -> big[0] = Math.max(big[0], ann.scale()));
            check(o + ": she is " + big[0] + " times as big for ten seconds, and then she isn't: " + ann.scale(), big[0] > 1.4 && now > 190 && ann.scale() == 1 && hits(bob) == 1);
        });
        // Djinn
        all.put("Genie's Fist", () -> {
            One o = one(Power.DJINN, 1);
            bob.fell = 0;
            Story t = story(o, 0, 5, false, 460, null);
            ticks(30, null);
            check(o + " punches Bob into the distance: " + bob.z, bob.z > 10 && bob.fell == 0);
        });
        all.put("Shell Game", () -> {
            One o = one(Power.DJINN, 2);
            put(cam, 1.5, 12, 180);
            story(o, 0, 12, false, 460, null);
            check(o + " meets at Bob, and whoever is next to him is hit too: " + first(bob) + " " + first(cam), first(bob) == 18 && first(cam) == 18 && hits(bob) == 1);
            away(cam);
        });
        all.put("Worm of the Dunes", () -> {
            One o = one(Power.DJINN, 3);
            Story t = story(o, 0, 10, false, 460, null);
            check(o + " bites Bob again and again: " + hits(bob), hits(bob) >= 5 && hits(bob) <= 12);
        });
        // Arachne
        all.put("Tripwires", () -> {
            One o = one(Power.ARACHNE, 1);
            story(o, 0.6, 6, true, 460, null);
            check(o + " does nothing to somebody who stands still: " + hits(bob), hits(bob) == 0);
            HITS.clear();
            story(o, 0.6, 6, false, 460, k -> runs(bob, k / 14 % 2 == 0 ? 0.25 : -0.25, 0));
            check(o + " cuts whoever runs into a thread: " + hits(bob), hits(bob) >= 1 && hits(bob) <= 5);
        });
        all.put("Egg Sac", () -> {
            One o = one(Power.ARACHNE, 2);
            put(cam, 2.5, 7, 180);
            story(o, 6);
            check(o + " bites everybody close, but nobody more than twice: " + hits(bob) + " " + hits(cam), hits(bob) >= 1 && hits(bob) <= 2 && hits(cam) >= 1 && hits(cam) <= 2);
            away(cam);
        });
        all.put("The Weaver", () -> {
            One o = one(Power.ARACHNE, 3);
            double[] slowest = {1};
            story(o, 0, 8, false, 460, k -> {
                var how = bob.p.getAttribute(org.bukkit.attribute.Attribute.MOVEMENT_SPEED);
                if (how != null) slowest[0] = Math.min(slowest[0], how.getValue());
            });
            check(o + " stabs again and again: " + hits(bob), hits(bob) >= 4);
            check(o + " holds on to their feet: " + slowest[0], slowest[0] < 0.07);
        });
        // Corsair
        all.put("Broadside", () -> {
            One o = one(Power.CORSAIR, 1);
            put(cam, 1, 12, 180);
            story(o, 10);
            check(o + " hits nobody with more than two balls: " + hits(bob) + " " + hits(cam), hits(bob) >= 1 && hits(bob) <= 2 && hits(cam) <= 2);
            away(cam);
        });
        all.put("Walk the Plank", () -> {
            One o = one(Power.CORSAIR, 2);
            Story t = story(o, 8);
            check(o + " lifts them up, and then the shark bites once: " + t.highest(t.b) + ", " + hits(bob), t.highest(t.b) > 1.5 && hits(bob) == 1);
        });
        all.put("The Ghost Ship", () -> {
            One o = one(Power.CORSAIR, 3);
            put(cam, 5, 14, 180);
            story(o, 10);
            check(o + " rams or shoots both of them: " + hits(bob) + " " + hits(cam), hits(bob) >= 3 && hits(cam) >= 2);
            away(cam);
        });
        // Ferrum
        all.put("Opposites Attract", () -> {
            One o = one(Power.FERRUM, 1);
            put(cam, 5, 8, 180);
            double[] close = {9};
            story(o, 0, 8, false, 460, k -> close[0] = Math.min(close[0], bob.at().distance(cam.at())));
            check(o + " crashes them into each other: " + close[0] + " apart, " + hits(bob) + " " + hits(cam), close[0] < 2.6 && hits(bob) == 1 && hits(cam) == 1);
            away(cam);
            ticks(40, null);
            HITS.clear();
            story(o, 8);
            check(o + ": a ball of iron comes for somebody who is alone: " + hits(bob), hits(bob) == 1);
        });
        all.put("Scrapyard", () -> {
            One o = one(Power.FERRUM, 2);
            story(o, 7);
            check(o + " circles her first and then hits once: " + first(bob) + ", " + hits(bob), first(bob) >= 50 && hits(bob) == 1);
        });
        all.put("Railgun", () -> {
            One o = one(Power.FERRUM, 3);
            put(cam, 0, 20, 180);
            story(o, 0, 10, true, 460, k -> put(cam, 0, 20, 180));
            check(o + " goes through both of them, five times: " + hits(bob) + " " + hits(cam), hits(bob) == 5 && hits(cam) >= 4);
            away(cam);
        });
        // Canvas
        all.put("Brushstroke", () -> {
            One o = one(Power.CANVAS, 1);
            Story t = story(o, 7);
            check(o + " paints first and then bursts once: " + first(bob) + ", " + hits(bob) + ", " + t.highest(t.b) + " high", first(bob) >= 36 && hits(bob) == 1 && t.highest(t.b) > 0.8);
        });
        all.put("Three Colours", () -> {
            One o = one(Power.CANVAS, 2);
            story(o, 0, 8, true, 460, null);
            check(o + ": whoever stands where they mix gets all three: " + hits(bob), hits(bob) == 3);
        });
        all.put("Doodle Army", () -> {
            One o = one(Power.CANVAS, 3);
            put(cam, 3, 10, 180);
            story(o, 10);
            check(o + " beats up both of them: " + hits(bob) + " " + hits(cam), hits(bob) >= 4 && hits(cam) >= 4);
            away(cam);
        });
        // Psion
        all.put("Telekinesis", () -> {
            One o = one(Power.PSION, 1);
            Story t = story(o, 0, 7, false, 460, k -> ann.look(Math.min(60, k * 3), k < 38 ? -12 : 20));
            check(o + " carries Bob to where she looks and slams him down once: " + t.highest(t.b) + " high, " + t.gone(t.b) + " away, " + hits(bob), t.highest(t.b) > 1.5 && t.gone(t.b) > 3 && hits(bob) == 1 && first(bob) >= 40);
        });
        all.put("Bad Thought", () -> {
            One o = one(Power.PSION, 2);
            put(cam, 4, 9, 180);
            put(dan, -3, 11, 180);
            story(o, 0, 7, false, 460, null);
            check(o + " jumps from one to the next, and nobody has it twice: " + hits(bob) + " " + hits(cam) + " " + hits(dan), hits(bob) == 1 && hits(cam) == 1 && hits(dan) == 1 && first(cam) > first(bob));
            away(cam, dan);
        });
        all.put("Poltergeist", () -> {
            One o = one(Power.PSION, 3);
            story(o, 9);
            check(o + " hits again and again: " + hits(bob), hits(bob) >= 4);
        });
        // Pharaoh
        all.put("Obelisk", () -> {
            One o = one(Power.PHARAOH, 1);
            story(o, 0, 7, false, 460, k -> ann.look(0, 20));
            check(o + " burns nobody more than four times: " + hits(bob), hits(bob) == 4);
        });
        all.put("Heavy Heart", () -> {
            One o = one(Power.PHARAOH, 2);
            story(o, 8);
            double well = hearts(bob);
            ticks(60, null);
            HITS.clear();
            story(o, 0, 8, true, 460, k -> {
                if (k < 20) bob.health = 9;
            });
            check(o + " hits somebody who is well harder: " + well + " and " + hearts(bob), Math.abs(well - o.spec().damage() / 2) < 0.01 && hearts(bob) < well - 0.3 && hearts(bob) > 0.5);
        });
        all.put("The Pyramid", () -> {
            One o = one(Power.PHARAOH, 3);
            story(o, 9);
            check(o + ": a hit for every layer, and the last one is the hardest: " + hits(bob), hits(bob) >= 4 && Math.abs(HITS.get(HITS.size() - 1).hearts - o.spec().finaleDamage() / 2) < 0.01);
        });
        // Medusa
        all.put("Stone Gaze", () -> {
            One o = one(Power.MEDUSA, 1);
            story(o, 8);
            int looked = hits(bob);
            ticks(60, null);
            HITS.clear();
            story(o, 0, 8, false, 460, k -> {
                if (k > 14) ann.look(180, 0);
                else look(ann, bob);
            });
            check(o + " hurts as long as she looks at him: " + looked + ", and " + hits(bob) + " when she looks away", looked >= 3 && hits(bob) < looked);
        });
        all.put("Snake Charmer", () -> {
            One o = one(Power.MEDUSA, 2);
            Story t = story(o, 0, 10, false, 460, null);
            double[] near = {99};
            for (int i = 0; i < t.b.size(); i++) near[0] = Math.min(near[0], t.apart(i));
            check(o + " makes Bob walk to her, and then they bite once: " + near[0] + " apart, " + hits(bob), near[0] < 4 && hits(bob) == 1);
        });
        all.put("Do Not Move", () -> {
            One o = one(Power.MEDUSA, 3);
            story(o, 8);
            check(o + " doesn't hurt somebody who stands still: " + hits(bob), hits(bob) == 0);
            HITS.clear();
            story(o, 0, 8, false, 460, k -> runs(bob, k / 14 % 2 == 0 ? 0.25 : -0.25, 0));
            check(o + " hurts whoever moves: " + hits(bob), hits(bob) >= 3);
        });
        // Ares
        all.put("Phalanx", () -> {
            One o = one(Power.ARES, 1);
            put(cam, 0, -3, 0);
            story(o, 0, 3.5, false, 460, null);
            check(o + " stabs ahead, at most three times, and not behind her: " + hits(bob) + " " + hits(cam), hits(bob) >= 1 && hits(bob) <= 3 && hits(cam) == 0);
            away(cam);
        });
        all.put("Shield Bash", () -> {
            One o = one(Power.ARES, 2);
            Story t = story(o, 0, 4, false, 460, null);
            check(o + " flies after 2 seconds and takes Bob along: " + first(bob) + ", " + t.gone(t.b), first(bob) >= 40 && hits(bob) == 1 && t.gone(t.b) > 3);
            ticks(60, null);
            double[] took = {0};
            story(o, 0, 12, false, 460, k -> {
                if (k != 10) return;
                ann.health = 20;
                ann.p.damage(10, sword(bob));
                took[0] = 20 - ann.health;
                ann.health = 20;
            });
            check(o + " takes more than half of a hit: " + took[0], took[0] > 0 && took[0] < 5);
        });
        all.put("Trojan Horse", () -> {
            One o = one(Power.ARES, 3);
            story(o, 11);
            check(o + ": spears and then it falls apart: " + hits(bob), hits(bob) >= 4);
        });
        // Morpheus
        all.put("Counting Sheep", () -> {
            One o = one(Power.MORPHEUS, 1);
            story(o, 8);
            check(o + ": four sheep, four kicks: " + hits(bob), hits(bob) == 4);
        });
        all.put("Monster Under the Bed", () -> {
            One o = one(Power.MORPHEUS, 2);
            put(cam, 4, 9, 180);
            Story t = story(o, 0, 8, true, 460, null);
            check(o + " grabs both and throws them out: " + hits(bob) + " " + hits(cam) + ", " + t.gone(t.b), hits(bob) == 1 && hits(cam) == 1 && t.gone(t.b) > 1);
            away(cam);
        });
        all.put("The Bad Dream", () -> {
            One o = one(Power.MORPHEUS, 3);
            story(o, 9);
            check(o + " beats its paws down: " + hits(bob), hits(bob) >= 4);
        });
        // Colossus
        all.put("Heat Seekers", () -> {
            One o = one(Power.COLOSSUS, 1);
            put(cam, 4, 12, 180);
            story(o, 0, 12, false, 460, null);
            check(o + " finds both, nobody more than three times: " + hits(bob) + " " + hits(cam), hits(bob) >= 1 && hits(bob) <= 3 && hits(cam) >= 1 && hits(cam) <= 3);
            away(cam);
        });
        all.put("Giant Steps", () -> {
            One o = one(Power.COLOSSUS, 2);
            Story t = story(o, 0, 9, false, 460, null);
            check(o + " steps on Bob: " + hits(bob) + ", " + t.highest(t.b) + " high", hits(bob) >= 1 && hits(bob) <= 2 && t.highest(t.b) > 0.6);
        });
        all.put("Orbital Laser", () -> {
            One o = one(Power.COLOSSUS, 3);
            story(o, 12);
            int stood = hits(bob);
            ticks(60, null);
            HITS.clear();
            story(o, 0, 12, true, 460, k -> runs(bob, 0.28, 0));
            check(o + " burns whoever stands in it, and is slower than somebody who runs: " + stood + " and " + hits(bob), stood >= 6 && hits(bob) < stood);
        });
        check("there is a check for each of the 120: " + all.size(), all.size() == 120 && ALL.stream().allMatch(o -> all.containsKey(o.spec().name())));
        for (One o : mine()) {
            put(ann, 0, 0, 0);
            put(bob, 0, 5, 180);
            try {
                all.get(o.spec().name()).run();
            } catch (RuntimeException ex) {
                check(o + ": " + ex + " at line " + Arrays.stream(ex.getStackTrace()).filter(x -> x.getClassName().contains("AbilityTest")).findFirst().map(StackTraceElement::getLineNumber).orElse(0), false);
            }
            put(ann, 0, 0, 0);
            put(bob, 0, 5, 180);
            over(460, null);
            ticks(40, null);
            clean(o.toString());
        }
    }

    // ------------------------------------------------------------------ whatever happens in the middle of it

    /** In the middle of every ability somebody dies, leaves or walks through a portal, or the powers are turned off. */
    /** How many abilities are going on that are about Ann herself: how she moves, how big she is, or that nobody sees her. */
    private static int aboutHer() {
        try {
            int n = 0;
            for (Object act : (Set<?>) Fake.get(plugin.engine(), "acts")) if (Boolean.TRUE.equals(Fake.get(act, "self"))) n++;
            return n;
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** Friends in one Minecraft team with friendly fire off: no ability hurts or moves them (2.14.1). */
    private static void team() {
        boolean[] fire = {false};
        Object team = Fake.of(org.bukkit.scoreboard.Team.class, Map.of("allowFriendlyFire", x -> fire[0], "hasEntry", x -> List.of("Ann", "Bob").contains(x[0])));
        Object board = Fake.of(org.bukkit.scoreboard.Scoreboard.class, Map.of("getEntryTeam", x -> List.of("Ann", "Bob").contains(x[0]) ? team : null));
        ann.set.put("Scoreboard", board);
        for (One one : mine()) for (boolean on : new boolean[]{false, true}) {
            if (on && one.slot != 1) continue;
            fire[0] = on;
            fresh();
            look(ann, bob);
            Location was = bob.at();
            HITS.clear();
            cast(one);
            ticks(on ? 60 : 130, null);
            if (!on) check(one + " leaves somebody in the same team alone: " + hits(bob) + " hits, " + was.distance(bob.at()) + " blocks", hits(bob) == 0 && was.distance(bob.at()) < 0.05);
            else if (one.power == Power.TENGU) check(one + " hits them if the team may fight each other", hits(bob) > 0);
            plugin.engine().stop();
        }
        ann.set.remove("Scoreboard");
    }

    /** Whatever numbers an owner gives an ability in config.yml, it works and is over in the end (2.14.1). */
    private static void numbers() throws Exception {
        for (One one : mine()) {
            AbilitySpec was = one.power.ability(one.slot);
            Map<String, double[]> tries = new java.util.LinkedHashMap<>();
            if (was.radius() > 0) tries.put("radius", new double[]{0, 0.3, 300});
            if (was.range() > 0) tries.put("range", new double[]{0, 0.3, 1000});
            if (was.duration() > 0) tries.put("duration", new double[]{0, 1, 7});
            tries.put("damage", new double[]{0, 1000});
            for (Map.Entry<String, double[]> x : tries.entrySet()) for (double v : x.getValue()) {
                String path = "powers." + one.power.id() + ".abilities." + one.slot + "." + x.getKey();
                Object before = plugin.getConfig().get(path);
                plugin.getConfig().set(path, x.getKey().equals("duration") ? (Object) (int) v : v);
                pm.reloadSettings();
                put(ann, 0, 0, 0);
                put(bob, 0, 5, 180);
                look(ann, bob);
                cast(one);
                ticks(60, null);
                check(one + " with " + x.getKey() + " " + v + ": " + s.problems(), s.errors.isEmpty() && Double.isFinite(ann.x + ann.y + ann.z + bob.x + bob.y + bob.z));
                s.errors.clear();
                plugin.engine().stop();
                plugin.getConfig().set(path, before);
                pm.reloadSettings();
                if (bob.health <= 0) s.respawn(bob, 0, 5);
                ann.health = bob.health = 20;
                s.clear();
            }
        }
    }

    private static void trouble() {
        String[] what = {"she dies", "she leaves", "she is in the nether", "Bob dies", "Bob leaves", "Bob is in the nether", "powers are turned off", "she gets another power",
                "both are in the nether", "all abilities are stopped"};
        for (int k = 0; k < what.length; k++) {
            for (int when : new int[]{3, 24}) for (One one : mine()) {
                put(ann, 0, 0, 0);
                put(bob, 0, 4, 180);
                look(ann, bob);
                ticks(2, null);
                String name = one + ", " + what[k] + " after " + when + " ticks";
                cast(one);
                ticks(when, null);
                ann.health = bob.health = 20;
                switch (k) {
                    case 0 -> ann.kill();
                    case 1 -> ann.quit();
                    case 2 -> ann.p.teleport(new Location(s.other, 0, 64, 0));
                    case 3 -> bob.kill();
                    case 4 -> bob.quit();
                    case 5 -> bob.p.teleport(new Location(s.other, 0, 64, 0));
                    case 6 -> plugin.getConfig().set("plugin.enabled", false);
                    case 7 -> pm.set(ann.p, one.power == Power.EMBER ? Power.VOLT : Power.EMBER);
                    case 8 -> {
                        ann.p.teleport(new Location(s.other, 0, 64, 0));
                        bob.p.teleport(new Location(s.other, 0, 64, 4));
                    }
                    default -> {
                        plugin.engine().stop();
                        check(name + ": nothing goes on", plugin.engine().going() == 0 && !ann.changed() && !bob.changed() && ann.relative && bob.relative && bob.shows(ann));
                    }
                }
                ticks(2, null);
                if (k <= 2) check(name + ": what is about her is over", aboutHer() == 0);
                ticks(4, null);
                if (k == 0) s.respawn(ann, 60, 60);
                if (k == 3) s.respawn(bob, 60, 60);
                ticks(30, null);
                Location was = ann.at();
                if (k == 1) ann = s.join("Ann", 60, 60);
                if (k == 4) bob = s.join("Bob", 60, 60);
                over(420, null);
                // somebody who was somewhere else by then isn't moved by what is left of the ability
                if (k == 0 || k == 2) check(name + ": she isn't moved anymore: " + was.toVector() + " " + ann.at().toVector(), ann.world == was.getWorld() && ann.at().distance(was) < 0.5);
                plugin.getConfig().set("plugin.enabled", true);
                if (k == 6) plugin.reloadAll();
                if (k == 6) for (String x : List.of("roll.on-first-join", "vfx.ambient-particles", "vfx.aura-orb-cooldowns")) plugin.getConfig().set(x, false);
                put(ann, 0, 0, 0);
                put(bob, 0, 4, 180);
                // (whoever just came back has to get their orb first)
                ticks(60, null);
                over(200, null);
                clean(name);
            }
        }
    }

    // ------------------------------------------------------------------ how somebody dies

    private static long bodies() { return s.things.stream().filter(t -> t.entity instanceof org.bukkit.entity.Mannequin).count(); }

    /** Every power has an end of its own for whoever it killed (4.5.0, ability.Finishers): it hurts nobody and drops nothing, and whatever happens meanwhile, nothing of it stays. */
    private static void ends() {
        String[] ways = {"", " while they respawn at once", " while she leaves", " right next to her, with ground that doesn't break", " in the air over nothing", " in a low room"};
        for (Power p : Power.values()) if (p.ordinal() % parts == part) for (int way = 0; way < ways.length; way++) {
            String what = p.displayName() + "'s end" + ways[way];
            fresh();
            plugin.getConfig().set("vfx.ground-breaks", way != 3);
            give(ann, p);
            put(ann, 0, 0, 0);
            put(bob, 0, way == 3 ? 1.1 : 4.5, 180);
            put(cam, 5, 4, 90);
            if (way == 4) bob.y += 60;
            // (three blocks high, seven wide)
            if (way == 5) for (int x = -5; x <= 5; x++) for (int z = -3; z <= 10; z++) for (int y = 64; y <= 70; y++) if (y > 66 || Math.abs(x) > 3 || z < -1 || z > 8) s.block(x, y, z, Material.STONE);
            ticks(3, null);
            long before = s.effects();
            HITS.clear();
            bob.p.damage(200, DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(ann.p).withDirectEntity(ann.p).build());
            check(what + ": they are dead", bob.health <= 0);
            HITS.clear();
            ticks(2, null);
            check(what + ": their body is there: " + bodies(), bodies() == 1);
            check(what + ": they themselves aren't seen meanwhile", !cam.shows(bob));
            check(what + ": nobody can hurt the body", s.things.stream().filter(t -> t.entity instanceof org.bukkit.entity.Mannequin).allMatch(t -> Boolean.TRUE.equals(t.set.get("Invulnerable"))));
            if (way == 1) {
                s.respawn(bob, 3, 9);
                ticks(3, null);
                check(what + ": and then everybody sees them again", cam.shows(bob));
            }
            if (way == 2) {
                ann.quit();
                ticks(8, null);
                check(what + ": then it is over, " + (s.effects() - before) + " things and " + bodies() + " bodies", plugin.engine().going() == 0 && bodies() == 0);
                ann = s.join("Ann", 60, 60);
            }
            long[] most = {0};
            Set<String> black = new HashSet<>();
            boolean low = way == 5;
            int took = over(200, k -> {
                most[0] = Math.max(most[0], s.effects() - before);
                if (low) for (Thing t : s.things) {
                    // a body with its head in a wall or the ceiling is drawn black
                    if (t.entity instanceof org.bukkit.entity.Mannequin && !Boolean.TRUE.equals(t.set.get("Invisible")) && s.at((int) Math.floor(t.x), (int) Math.floor(t.y + 1.62 * t.scale()), (int) Math.floor(t.z)) == Material.STONE)
                        black.add(k + ": " + Math.round(t.x) + " " + Math.round(t.y) + " " + Math.round(t.z));
                }
            });
            if (low) check(what + ": nobody is drawn black in the ceiling: " + black.stream().sorted().limit(4).toList(), black.isEmpty());
            check(what + " can be seen: " + most[0] + " things", way == 2 || most[0] > 4);
            check(what + " takes " + took / 20.0 + " seconds", way == 1 || way == 2 || took > 30 && took < 120);
            check(what + " is made of at most " + most[0] + " things", most[0] < 330);
            check(what + ": nobody is hurt " + HITS, HITS.isEmpty());
            check(what + ": no body is left", bodies() == 0);
            if (way != 1) s.respawn(bob, 3, 9);
            put(ann, 0, 0, 0);
            put(bob, 0, 5, 180);
            ticks(60, null);
            over(200, null);
            clean(what);
        }
        plugin.getConfig().set("vfx.ground-breaks", true);
        if (part == 0) {
            likeness();
            atOnce();
        }
        // turned off there is none
        fresh();
        plugin.getConfig().set("vfx.kill-effects", false);
        long before = s.effects();
        bob.p.damage(200, DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(ann.p).withDirectEntity(ann.p).build());
        ticks(2, null);
        check("vfx.kill-effects: false, and they just die", s.effects() <= before && bodies() == 0 && plugin.engine().going() == 0);
        plugin.getConfig().set("vfx.kill-effects", true);
        s.respawn(bob, 0, 5);
        ticks(60, null);
        clean("dying without an end");
    }

    private static void kill(Human whom, Human by) {
        whom.p.damage(200, DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(by.p).withDirectEntity(by.p).build());
    }

    /** The body is as big as they were (somebody shrank them), and whoever kills it with /kill gets nothing out of it (4.5.1). */
    private static void likeness() {
        fresh();
        give(ann, Power.ALCHEMIST);
        bob.p.getAttribute(org.bukkit.attribute.Attribute.SCALE).addTransientModifier(new org.bukkit.attribute.AttributeModifier(new org.bukkit.NamespacedKey("test", "small"), -0.5, org.bukkit.attribute.AttributeModifier.Operation.ADD_SCALAR));
        kill(bob, ann);
        ticks(1, null);
        Thing body = s.things.stream().filter(t -> t.entity instanceof org.bukkit.entity.Mannequin).findFirst().orElseThrow();
        check("the body of somebody who is shrunk is as small: " + body.scale(), Math.abs(body.scale() - 0.5) < 1e-6);
        ticks(28, null);
        double top = s.things.stream().filter(t -> t.entity instanceof org.bukkit.entity.BlockDisplay && t.set.get("Transformation") instanceof org.bukkit.util.Transformation f && f.getScale().x > 0.1 && Math.abs(t.x - body.x) < 0.01).mapToDouble(t -> {
            org.bukkit.util.Transformation f = (org.bukkit.util.Transformation) t.set.get("Transformation");
            return t.y + f.getTranslation().y + f.getScale().y - 64;
        }).max().orElse(9);
        check("and so is what it turns into: " + top, top > 0.7 && top < 1.1);
        var drops = new ArrayList<>(List.of(new org.bukkit.inventory.ItemStack(Material.DIAMOND)));
        Bukkit.getPluginManager().callEvent(new org.bukkit.event.entity.EntityDeathEvent((org.bukkit.entity.LivingEntity) body.entity, DamageSource.builder(DamageType.GENERIC_KILL).build(), drops));
        check("nobody gets anything out of a body: " + drops, drops.isEmpty());
        bob.p.getAttribute(org.bukkit.attribute.Attribute.SCALE).removeModifier(new org.bukkit.NamespacedKey("test", "small"));
        over(200, null);
        s.respawn(bob, 0, 5);
        ticks(60, null);
        clean("a small body");
    }

    /** An ability that kills in the very tick in which it is cast goes on, and so does the end (4.5.1). */
    private static void atOnce() {
        for (One one : ALL) {
            fresh();
            put(bob, 0, 2.2, 180);
            look(ann, bob);
            ticks(2, null);
            bob.health = 0.5;
            cast(one);
            boolean dead = bob.health <= 0;
            int going = plugin.engine().going();
            ticks(1, null);
            if (dead) check(one + " kills at once: " + going + " things go on, " + bodies() + " bodies", going >= 3 && bodies() == 1);
            over(420, null);
            if (bob.health <= 0) s.respawn(bob, 0, 5);
            put(ann, 0, 0, 0);
            put(bob, 0, 5, 180);
            ticks(60, null);
            over(300, null);
            clean(one + " at somebody with half a heart");
        }
    }

    // ------------------------------------------------------------------ the ground

    /** The ground breaks, waves and changes (4.5.0), but only in what players see: no block is touched, there is a limit, and it is back when it is over. */
    private static void ground() {
        fresh();
        Location at = at(0, 8);
        int[] most = {0};
        for (boolean on : new boolean[]{true, false}) {
            plugin.getConfig().set("vfx.ground-breaks", on);
            ticks(2, null);
            long before = blocks();
            plugin.displays().quake(at, 5, 30);
            plugin.displays().wave(at, 2, 6, 8);
            ticks(3, k -> most[0] = (int) Math.max(most[0], blocks() - before));
            check("vfx.ground-breaks: " + on + ": " + most[0] + " blocks fly", on ? most[0] > 20 : most[0] == 0);
            ticks(90, null);
            check("vfx.ground-breaks: " + on + ": the ground is as before, " + (blocks() - before), blocks() == before);
            most[0] = 0;
        }
        plugin.getConfig().set("vfx.ground-breaks", true);
        ticks(2, null);
        // however many blows there are, there is an end to it
        for (int i = 0; i < 40; i++) {
            for (int j = 0; j < 12; j++) {
                plugin.displays().quake(at(j * 5 - 30, i % 8 * 5), 6, 60);
                plugin.displays().wave(at(j * 5 - 30, i % 8 * 5), 2, 7, 6);
            }
            ticks(1, k -> most[0] = (int) Math.max(most[0], blocks()));
        }
        check("480 blows in two seconds: at most " + most[0] + " blocks", most[0] > 100 && most[0] <= 440);
        ticks(140, null);
        check("and then none of them is left: " + blocks(), blocks() == 0);
        // over nothing, and over water, there is no ground
        Location high = at(0, 8).add(0, 40, 0);
        plugin.displays().quake(high, 5, 30);
        plugin.displays().wave(high, 2, 6, 8);
        check("nothing breaks in the air", blocks() == 0 && plugin.displays().plate(high, Bukkit.createBlockData(Material.GOLD_BLOCK)) == null);
        ticks(12, null);
        check("and nothing waves there: " + blocks(), blocks() == 0);
        // ground that looks like something else: the latest coat is on top, and under it there is what was there before
        ann.changes.clear();
        var gold = plugin.displays().coat();
        var sand = plugin.displays().coat();
        for (int x = -2; x <= 2; x++) gold.add(at(x + 0.5, 8.5).add(0, 1, 0), Bukkit.createBlockData(Material.GOLD_BLOCK));
        sand.add(at(0.5, 8.5).add(0, 1, 0), Bukkit.createBlockData(Material.SAND));
        ticks(2, null);
        check("the ground is gold, with sand in the middle: " + ann.changes, ann.changes.size() == 5 && Collections.frequency(ann.changes.values(), Material.GOLD_BLOCK) == 4 && ann.changes.get(List.of(0, 63, 8)) == Material.SAND);
        sand.end();
        check("the sand is gone, and there is the gold again: " + ann.changes, Collections.frequency(ann.changes.values(), Material.GOLD_BLOCK) == 5);
        gold.end();
        check("and now it is as before: " + ann.changes, ann.changes.entrySet().stream().allMatch(x -> s.at(x.getKey().get(0), x.getKey().get(1), x.getKey().get(2)) == x.getValue()));
        gold.add(at(0.5, 8.5).add(0, 1, 0), Bukkit.createBlockData(Material.GOLD_BLOCK));
        ann.changes.clear();
        ticks(2, null);
        check("what has ended begins never again", ann.changes.isEmpty());
        // light: only in the dark, only for a moment, and only in what players see
        for (Human h : List.of(ann, bob)) h.changes.clear();
        plugin.displays().shine(at(0, 8).add(0, 1, 0), 14, 10);
        ticks(1, null);
        check("by day nobody needs light", ann.changes.isEmpty());
        s.light = 3;
        plugin.displays().shine(at(0, 8).add(0, 1, 0), 14, 10);
        ticks(1, null);
        check("in the dark there is light: " + ann.changes, ann.changes.containsValue(Material.LIGHT));
        ticks(14, null);
        check("and then it is dark again: " + ann.changes, !ann.changes.containsValue(Material.LIGHT));
        plugin.getConfig().set("vfx.light-up", false);
        ann.changes.clear();
        ticks(1, null);
        plugin.displays().shine(at(0, 8).add(0, 1, 0), 14, 10);
        ticks(1, null);
        check("vfx.light-up: false, and it stays dark", ann.changes.isEmpty());
        plugin.getConfig().set("vfx.light-up", true);
        // whoever turns the plugin off in the middle of it has their world back at once
        plugin.displays().shine(at(0, 8).add(0, 1, 0), 14, 100);
        plugin.displays().quake(at, 5, 60);
        ticks(3, null);
        plugin.displays().cleanup();
        check("off in the middle: " + blocks() + " blocks, " + ann.changes, blocks() == 0 && !ann.changes.containsValue(Material.LIGHT));
        s.light = 15;
        errors("the ground");
        fresh();
    }

    private static long blocks() { return s.things.stream().filter(t -> t.entity instanceof org.bukkit.entity.BlockDisplay).count(); }

    // ------------------------------------------------------------------ what it looks like

    /** What a display shows is one of the pictures that only the resource pack has. */
    private static String font(Thing t) {
        return t.set.get("Text") instanceof Component c && c.font() != null ? c.font().asString() : "";
    }

    private static boolean picture(Thing t) {
        return t.set.get("Text") instanceof Component c && c.font() != null && c.font().asString().matches("mythicpowers:(light|panels)");
    }

    /**
     * Two pictures that lie or float in exactly the same place in somebody's game: it can't tell which is in front, and flickers.
     * @param since how many ticks each pair has been like that
     * @return the ones that have been for so long that somebody notices: their letters, how big they are, and where
     */
    private static List<String> fights(Eyes eyes, Map<Set<Thing>, Integer> since) {
        List<double[]> all = new ArrayList<>();
        List<Thing> who = new ArrayList<>();
        Set<Set<Thing>> pairs = new HashSet<>();
        for (Map.Entry<Thing, Eyes.Seen> e : eyes.all.entrySet()) {
            Thing t = e.getKey();
            Eyes.Seen seen = e.getValue();
            // (what has faded isn't drawn anymore, and nobody sees it in something small)
            if (!picture(t) || seen.shape == null || seen.opacity < 26 || Math.min(seen.shape.getScale().x, seen.shape.getScale().y) < 5) continue;
            org.joml.Vector3f front = new org.joml.Quaternionf(seen.shape.getLeftRotation()).transform(new org.joml.Vector3f(0, 0, 1)), at = seen.shape.getTranslation();
            boolean faces = t.set.get("Billboard") == org.bukkit.entity.Display.Billboard.CENTER;
            if (!faces && Math.abs(front.y) <= 0.98) continue;
            who.add(t);
            all.add(new double[]{faces ? 2 : 1, seen.x, seen.y, seen.z, at.x, at.y, at.z, Math.min(seen.shape.getScale().x, seen.shape.getScale().y) * 0.1, front.x, front.y, front.z});
        }
        List<String> out = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            for (int j = i + 1; j < all.size(); j++) {
                double[] p = all.get(i), q = all.get(j);
                if (p[0] != q[0]) continue;
                // (what lies: in the very same plane, and over each other. Two bolts that slant differently only cross: 2.9.0)
                double x = p[1] + p[4] - q[1] - q[4], y = p[2] + p[5] - q[2] - q[5], z = p[3] + p[6] - q[3] - q[6];
                if (p[0] == 2 ? Math.abs(p[1] - q[1]) + Math.abs(p[2] - q[2]) + Math.abs(p[3] - q[3]) + Math.abs(p[6] - q[6]) < 1e-4
                        : p[8] * q[8] + p[9] * q[9] + p[10] * q[10] > 0.99999 && Math.abs(x * p[8] + y * p[9] + z * p[10]) < 1e-4 && Math.hypot(x, z) < (p[7] + q[7]) * 0.7) {
                    Set<Thing> pair = Set.of(who.get(i), who.get(j));
                    pairs.add(pair);
                    if (since.merge(pair, 1, Integer::sum) == 4) out.add(letter(who.get(i)) + " and " + letter(who.get(j)) + String.format(Locale.US, ", %.1f and %.1f blocks wide at %.4f", p[7] * 2, q[7] * 2, p[2] + p[5]));
                }
            }
        }
        since.keySet().retainAll(pairs);
        return out;
    }

    private static String letter(Thing t) {
        StringBuilder all = new StringBuilder();
        text((Component) t.set.get("Text"), all);
        return Integer.toHexString(all.isEmpty() ? 0 : all.charAt(0)).toUpperCase(Locale.ROOT);
    }

    private static void text(Component c, StringBuilder to) {
        if (c instanceof net.kyori.adventure.text.TextComponent t) to.append(t.content());
        for (Component k : c.children()) text(k, to);
    }

    /**
     * What effects are made of: flat panels and what is put together from them (2.12.0), or with vfx.real-light on drawn light (2.8.0). Whoever
     * hasn't the resource pack gets dust instead of its pictures and 3D things. Whatever it is, it does the same and nothing of it stays behind.
     */
    private static void looks() throws Exception {
        // every sound, icon and thing there is in the code is in the pack
        Path sounds = Path.of(System.getProperty("user.dir")).resolve("src/main/resources/sounds");
        if (part == 0) {
            for (Heads.Thing thing : Heads.Thing.values()) check("the pack has a " + thing, Heads.of(thing, 0xFFFFFF) != null && Heads.of(thing, 0xFFFFFF).getType() != Material.NETHER_STAR);
            for (One one : ALL) check("the pack has an icon for " + one, Heads.letter(one.power, one.slot) != 0);
        }
        Human zoe = s.join("Zoe", 5, 3);
        zoe.takesPacks = false;
        s.ticks(80);
        quiet = s.effects();
        check("Ann has the pack, Zoe hasn't", plugin.sounds().menus(ann.p) && !plugin.sounds().menus(zoe.p));
        for (boolean real : new boolean[]{true, false}) {
            plugin.getConfig().set("vfx.real-light", real);
            s.ticks(5);
            check("effects are made of " + (real ? "light" : "panels"), plugin.displays().real() == real && plugin.displays().pictures());
            String font = real ? "mythicpowers:light" : "mythicpowers:panels", other = real ? "mythicpowers:panels" : "mythicpowers:light";
            int most = 0, all = 0;
            String busiest = "";
            for (One one : mine()) {
                String what = one + (real ? " in real light" : " in panels");
                put(ann, 0, 0, 0);
                put(bob, 0, 6, 180);
                put(zoe, 5, 3, 0);
                look(ann, bob);
                ticks(5, null);
                long before = s.effects();
                ann.dust = bob.dust = zoe.dust = 0;
                Set<Thing> seen = new HashSet<>(s.things);
                check(what + ": the cooldown began", cast(one));
                int[] count = new int[4];
                List<String> fights = new ArrayList<>();
                // (what somebody else sees: the caster doesn't get what would be right before their eyes)
                Eyes eyes = new Eyes(bob);
                Map<Set<Thing>, Integer> since = new HashMap<>();
                over(420, k -> {
                    if (bob.health < 8) bob.health = 20;
                    if (k < 200) {
                        eyes.tick(s);
                        fights.addAll(fights(eyes, since));
                    }
                    for (Thing t : List.copyOf(s.things)) {
                        if (t.living() || !seen.add(t)) continue;
                        count[2]++;
                        boolean picture = picture(t) || t.entity instanceof org.bukkit.entity.ItemDisplay;
                        if (picture) count[0]++;
                        if (font(t).equals(other)) count[3]++;
                        if (k > 60) continue;
                        // whoever hasn't the pack never gets a picture, and whoever has gets everything
                        boolean toAnn = !s.call(new io.papermc.paper.event.player.PlayerTrackEntityEvent(ann.p, t.entity)).isCancelled();
                        boolean toZoe = !s.call(new io.papermc.paper.event.player.PlayerTrackEntityEvent(zoe.p, t.entity)).isCancelled();
                        if (!toAnn || toZoe && picture(t)) count[1]++;
                    }
                });
                all += count[2];
                check(what + ": " + count[0] + " pictures, all in the look that is on: " + count[3], count[0] > 0 && count[3] == 0);
                check(what + ": " + count[1] + " displays that somebody shouldn't get, or doesn't", count[1] == 0);
                check(what + ": no two pictures in exactly the same place " + fights, fights.isEmpty());
                check(what + ": Zoe sees dust instead of the pictures: " + zoe.dust, zoe.dust > 0);
                check(what + ": nobody else gets dust", ann.dust + bob.dust == 0);
                ticks(30, null);
                check(what + ": " + (s.effects() - before) + " effects stay behind", s.effects() <= before);
                errors(what);
            }
            // how many there are at once: that is what makes a fight lag
            for (One one : mine()) {
                put(ann, 0, 0, 0);
                put(bob, 0, 6, 180);
                look(ann, bob);
                long before = s.effects();
                cast(one);
                long[] top = {0};
                over(420, k -> top[0] = Math.max(top[0], s.effects() - before));
                if (top[0] > most) {
                    most = (int) top[0];
                    busiest = one.toString();
                }
                check(one + (real ? " in real light" : " in panels") + ": " + top[0] + " displays at once are no lag", top[0] < 420);
                ticks(20, null);
            }
            System.out.println("  " + (real ? "light" : "panels") + ": " + all + " displays in all, at most " + most + " at once (" + busiest + ")");
        }
        zoe.quit();
        errors("after looking at every ability");
    }

    // ------------------------------------------------------------------ and wherever they are

    /** A tunnel, three blocks wide and three high, that goes round a corner. */
    private static void tunnel() {
        s.clear();
        for (int x = -4; x <= 9; x++) for (int z = -5; z <= 14; z++) {
            boolean free = x >= -1 && x <= 1 && z >= -3 && z <= 12 || z >= 10 && z <= 12 && x >= -1 && x <= 7;
            for (int y = 64; y <= 69; y++) if (!free || y >= 67) s.block(x, y, z, Material.STONE);
        }
    }

    private static void places() {
        if (part == 0) cliffs();
        // in a cave: nobody ends up in a wall, not even for a moment
        tunnel();
        for (One one : mine()) for (double far : new double[]{3, 7}) {
            put(ann, 0.5, 0.5, 0);
            put(bob, 0.5, 0.5 + far, 180);
            look(ann, bob);
            ticks(3, null);
            cast(one);
            int[] stuck = {0, 0};
            over(420, k -> {
                if (bob.health < 8) bob.health = 20;
                look(ann, bob);
                if (s.world.hasCollisionsIn(ann.box())) stuck[0]++;
                if (s.world.hasCollisionsIn(bob.box())) stuck[1]++;
            });
            check(one + " in a cave: Ann was in a wall for " + stuck[0] + " ticks, Bob for " + stuck[1], stuck[0] + stuck[1] == 0);
            clean(one + " in a cave");
        }
        s.clear();
        // right up, right down, from high up in the air, and all alone
        for (One one : mine()) for (int way = 0; way < 4; way++) {
            String where = List.of("looking up", "looking down", "high in the air", "all alone").get(way);
            put(ann, 0, 0, 0);
            put(bob, way == 3 ? 200 : 0.4, way == 3 ? 200 : 0.4, 180);
            ann.look(0, way == 0 ? -90 : way == 1 ? 90 : 10);
            if (way == 2) {
                ann.put(new Location(s.world, 0, 150, 0, 0, 10));
                bob.put(new Location(s.world, 0, 150, 4, 180, 0));
            }
            ticks(2, null);
            cast(one);
            over(420, k -> {
                if (bob.health < 8) bob.health = 20;
                if (ann.health < 8) ann.health = 20;
            });
            put(ann, 0, 0, 0);
            put(bob, 0, 5, 180);
            clean(one + ", " + where);
        }
        // nothing that flies goes through a wall, however thin (2.7.0)
        List<One> fly = List.of(one(Power.UMBRA, 1), one(Power.EMBER, 1), one(Power.GLACIER, 1), one(Power.GEODE, 1), one(Power.TENGU, 2), one(Power.ODINSON, 1), one(Power.VOLT, 1), one(Power.TORRENT, 1),
                one(Power.ASHBORN, 1), one(Power.DRAKON, 1), one(Power.DJINN, 1), one(Power.NIGHTFALL, 1), one(Power.ALCHEMIST, 1), one(Power.ECHO, 1), one(Power.MIASMA, 2), one(Power.SERAPH, 1), one(Power.SERAPH, 3),
                one(Power.FENRIR, 1), one(Power.ALCHEMIST, 2), one(Power.ZEPHYR, 3));
        for (One one : mine()) {
            if (!fly.contains(one)) continue;
            int through = 0;
            for (int k = 0; k < 8; k++) {
                s.clear();
                for (int x = -14; x <= 14; x++) for (int y = 64; y < 72; y++) s.block(x, y, 4, Material.STONE);
                // from everywhere, so that the steps of the flight fall differently each time
                put(ann, 0.5, -k * 0.17, 0);
                put(bob, 0.5, 6.6 + one.spec().radius(), 180);
                look(ann, bob);
                cast(one);
                over(200, null);
                if (hits(bob) > 0) through++;
                ticks(10, null);
            }
            s.clear();
            check(one + ": " + through + " of 8 went through a wall one block thick", through == 0);
            errors(one + " at a wall");
        }
        // nobody is dragged out of a place where another plugin keeps them safe (2.7.0)
        boolean[] safe = {true};
        s.listen(new Safe(safe));
        for (One one : mine()) {
            double[] moved = new double[2];
            boolean changed = false, quietNow = false;
            for (int round = 0; round < 2; round++) {
                safe[0] = round == 0;
                put(ann, 0, 0, 0);
                put(bob, 0.4, 4.5, 180);
                look(ann, bob);
                ticks(3, null);
                forget();
                Location was = bob.at();
                cast(one);
                double[] far = {0};
                boolean[] odd = {false, false};
                over(200, k -> {
                    if (bob.health < 8) bob.health = 20;
                    look(ann, bob);
                    far[0] = Math.max(far[0], bob.at().distance(was));
                    odd[0] |= bob.changed();
                    odd[1] |= silenced(bob);
                });
                moved[round] = far[0];
                if (round == 0) {
                    changed = odd[0];
                    quietNow = odd[1];
                    check(one + " doesn't hurt Bob where he is safe: " + hits(bob), hits(bob) == 0 && bob.health == 20);
                }
                over(420, null);
                ticks(20, null);
            }
            check(one + " moves somebody who is safe there by " + Math.round(moved[0] * 10) / 10.0 + " blocks (not safe: " + Math.round(moved[1] * 10) / 10.0 + ")", moved[0] < 1.3);
            check(one + " does nothing else to him there: " + changed + " " + quietNow, !changed && !quietNow);
            errors(one + " at a safe place");
        }
        // and nobody's animals are dragged out of their claim (2.10.1)
        safe[0] = true;
        put(bob, 300, 300, 0);
        for (One one : mine()) {
            Thing cow = s.mob(0.4, 4.5);
            put(ann, 0, 0, 0);
            ann.look(0, 12);
            forget();
            ticks(3, null);
            Location was = cow.at();
            double[] far = {0};
            cast(one);
            over(460, k -> far[0] = Math.max(far[0], cow.at().distance(was)));
            check(one + " moves an animal that is safe there by " + Math.round(far[0] * 10) / 10.0 + " blocks, and hurts it: " + cow.health, far[0] < 1.3 && cow.health == 20);
            s.things.remove(cow);
            ticks(20, null);
            errors(one + " at a safe animal");
        }
        safe[0] = false;
    }

    /** Ann stands at the edge of a cliff, eleven blocks over Bob: whatever runs over the ground goes down there, and never climbs into the sky (4.1.0). */
    private static void cliffs() {
        for (One one : List.of(one(Power.FENRIR, 1), one(Power.MIASMA, 2), one(Power.ARACHNE, 2), one(Power.CANVAS, 3), one(Power.ARES, 1), one(Power.TREMOR, 1), one(Power.GLACIER, 1), one(Power.CORSAIR, 1))) {
            s.clear();
            for (int x = -9; x <= 9; x++) for (int z = -9; z <= 2; z++) for (int y = 64; y < 75; y++) s.block(x, y, z, Material.STONE);
            ann.put(new Location(s.world, 0, 75, 0, 0, 50));
            bob.put(new Location(s.world, 0, 64, 7, 180, 0));
            ticks(4, null);
            Set<Thing> were = new HashSet<>(s.things);
            double[] most = {0};
            check(one + " can be used at a cliff", cast(one));
            over(300, k -> {
                if (bob.health < 8) bob.health = 20;
                // (what is thrown flies in an arc, and dominoes are five blocks high)
                for (Thing t : s.things) if (!were.contains(t) && t.entity instanceof org.bukkit.entity.ItemDisplay) most[0] = Math.max(most[0], t.y - 75);
            });
            check(one + " doesn't climb into the sky at a cliff: " + most[0] + " blocks over her", most[0] < 5.5);
            s.clear();
            put(ann, 0, 0, 0);
            put(bob, 0, 5, 180);
            ticks(60, null);
        }
        errors("cliffs");
    }

    /** Bob swims in a deep lake, and Ann stands on the shore: whatever she does happens on the water and not on its bottom (2.10.1). */
    private static void lake() {
        for (One one : mine()) {
            boolean hurt = false;
            for (double far : new double[]{5, 2.4, 9, 13, 1.7}) {
                for (int x = -16; x <= 16; x++) for (int z = 1; z <= 30; z++) for (int y = 54; y < 64; y++) s.block(x, y, z, Material.WATER);
                put(ann, 0, 0, 0);
                Location swims = new Location(s.world, 0, 62.5, far, 180, 0);
                bob.put(swims);
                bob.v.zero();
                look(ann, bob);
                ticks(2, null);
                cast(one);
                over(460, k -> {
                    // (one eye only hurts whoever moves)
                    bob.put(MOVING.contains(one.spec().name()) ? swims.clone().add(Math.sin(k * 0.12) * 2.5, 0, 0) : swims);
                    bob.v.zero();
                    bob.floated = 0;
                    if (bob.health < 8) bob.health = 20;
                    look(ann, bob);
                });
                hurt |= hits(bob) > 0;
                s.clear();
                put(bob, 0, far, 180);
                put(ann, 0, 0, 0);
                ticks(30, null);
                ann.floated = bob.floated = 0;
                if (hurt) break;
            }
            // (an earthquake shakes whoever stands on the ground, and the fire is where Ann walks)
            check(one + " hits somebody who swims", hurt || one.toString().matches(".*(Earthquake|Trail of Fire)"));
            errors(one + " at a lake");
        }
        // what stands on the ground stands on the water, and under it for whoever dives there
        if (part > 0) return;
        for (int x = -16; x <= 16; x++) for (int z = 1; z <= 30; z++) for (int y = 54; y < 64; y++) s.block(x, y, z, Material.WATER);
        for (boolean dives : new boolean[]{false, true}) {
            ann.put(new Location(s.world, 0, dives ? 56 : 64, dives ? 8 : 0, 0, dives ? 30 : 12));
            away(bob);
            Set<Thing> had = new HashSet<>(s.things);
            cast(one(Power.EMBER, 3));
            s.ticks(20);
            double low = s.things.stream().filter(t -> !had.contains(t) && t.entity instanceof org.bukkit.entity.ItemDisplay).mapToDouble(t -> t.y).min().orElse(-1);
            check("a volcano " + (dives ? "at the bottom of the lake, for somebody who dives: " : "on the lake: ") + low, dives ? low > 53 && low < 56 : low > 63 && low < 65);
            plugin.engine().stop();
            s.ticks(40);
        }
        s.clear();
        errors("a volcano in a lake");
    }

    /** Something goes wrong in the middle of a cast: whatever it had begun already is gone, and nobody stays unseen or invulnerable (2.10.1). */
    private static void refused() {
        for (One one : mine()) for (int after : new int[]{1, 3, 9}) {
            put(ann, 0, 0, 0);
            put(bob, 0, 5, 180);
            look(ann, bob);
            ticks(2, null);
            s.refuses = after;
            cast(one);
            ticks(3, null);
            over(460, null);
            s.refuses = 0;
            s.errors.removeIf(ex -> String.valueOf(ex.getMessage()).contains("the world refuses"));
            put(ann, 0, 0, 0);
            put(bob, 0, 5, 180);
            clean(one + " when thing number " + after + " can't be there");
        }
    }

    /** Nobody is silenced anymore, and nobody knows whom another plugin protects (both go by the clock, and here time flies). */
    private static void forget() {
        try {
            ((Map<?, ?>) Fake.get(pm, "silencedUntil")).clear();
            ((Map<?, ?>) Fake.get(plugin.combat(), "safe")).clear();
            ((Map<?, ?>) Fake.get(plugin.combat(), "open")).clear();
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** Another plugin that protects Bob. */
    public static final class Safe implements Listener {
        private final boolean[] on;

        Safe(boolean[] on) { this.on = on; }

        @EventHandler
        public void onHit(EntityDamageByEntityEvent e) {
            if (on[0] && !(e.getEntity() instanceof Player p && !p.getName().equals("Bob"))) e.setCancelled(true);
        }
    }

    // ------------------------------------------------------------------ the film for a new ability (4.6.0)

    /** What Ann's game looks through, whether it thinks that she only watches, and where the camera was. */
    private static Object through;
    private static boolean watching;
    private static final List<Location> shots = new ArrayList<>();

    /** A camera for the films: the server's own classes, which move it, aren't here. false: this server can't do it. */
    private static void camera(boolean works) throws Exception {
        Object intro = Fake.get(plugin.engine(), "intro");
        Class<?> lens = Class.forName("com.mythicpowers.ability.Intro$Lens", true, intro.getClass().getClassLoader());
        Object own = java.lang.reflect.Proxy.newProxyInstance(lens.getClassLoader(), new Class<?>[]{lens}, (me, m, a) -> {
            switch (m.getName()) {
                case "watch" -> watching = (Boolean) a[1];
                case "through" -> through = a[1];
                case "aim" -> {
                    Location l = (Location) a[2];
                    if (!Double.isFinite(l.getX() + l.getY() + l.getZ() + l.getYaw() + l.getPitch())) throw new IllegalStateException("the camera is nowhere: " + l);
                    if (a[1] == through) shots.add(l.clone());
                }
                default -> { }
            }
            return null;
        });
        for (String name : List.of("lens", "asked")) {
            var f = intro.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(intro, name.equals("asked") ? (Object) true : works ? own : null);
        }
    }

    /** A game moves the camera back only until something is behind it: here it is in a barrier, or right next to one. */
    private static boolean walled(Location l) {
        Vector back = l.getDirection().multiply(-1);
        for (double far = 0; far <= 1; far += 0.25) {
            Location x = l.clone().add(back.clone().multiply(far));
            if (ann.fakes.get(List.of(x.getBlockX(), x.getBlockY(), x.getBlockZ())) == Material.BARRIER) return true;
        }
        return false;
    }

    private static int film(int most, IntConsumer each) {
        int took = 0;
        while (plugin.engine().filming(ann.p) && took < most) {
            ticks(1, null);
            took++;
            if (each != null) each.accept(took);
        }
        return took;
    }

    /** After a film, however it ended: her game is her own again. */
    private static void seesAgain(String what) {
        check(what + ": it is over", !plugin.engine().filming(ann.p));
        check(what + ": her game looks through her own eyes again", through == ann.p && !watching);
        check(what + ": nothing of it is left on her screen: " + ann.bars.size(), ann.bars.isEmpty());
        check(what + ": no likeness of anybody is left: " + bodies(), bodies() == 0);
    }

    private static void films() throws Exception {
        camera(true);
        List<One> all = ALL.stream().filter(o -> o.slot > 1).toList();
        for (int i = 0; i < all.size(); i++) if (i % parts == part) {
            One o = all.get(i);
            String what = "the film for " + o;
            fresh();
            give(ann, o.power);
            put(cam, 3, 3, 0);
            ticks(3, null);
            boolean[] over = {false};
            Set<String> seen = new HashSet<>();
            long[] most = {0};
            long before = s.effects();
            ann.hotbar.clear();
            ann.titles.clear();
            shots.clear();
            HITS.clear();
            check(what + " begins", plugin.engine().film(ann.p, o.power, o.slot, true, () -> over[0] = true));
            int[] open = {0};
            int took = film(400, k -> {
                if (plugin.engine().filming(ann.p) && !shots.isEmpty() && !walled(shots.get(shots.size() - 1))) open[0]++;
                most[0] = Math.max(most[0], s.effects() - before + bodies());
                if (k == 60) {
                    check(what + ": nobody sees her meanwhile", !cam.shows(ann));
                    double had = ann.health;
                    ann.p.damage(4, DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(bob.p).withDirectEntity(bob.p).build());
                    check(what + ": and nobody can hurt her", ann.health == had);
                    check(what + ": her game only watches", watching && through != ann.p && ann.bars.size() == 1);
                    check(what + ": there is a black room in it: " + ann.fakes.size(), ann.fakes.size() > 5000 && cam.fakes.isEmpty());
                }
                // (how she goes up and comes down everybody sees)
                if (k > 48 && k < 256) for (Thing t : s.things) if (t.y > 74 && !(t.entity instanceof Player) && cam.p.canSee(t.entity)) seen.add(k + ": " + t);
            });
            List<String> says = plugin.firstWords().film(ann.p, o.power, o.slot);
            check(what + ": the power says something in the dark, and something when it is there: " + says, says.size() == 2 && says.stream().allMatch(x -> ann.hotbar.stream().anyMatch(h -> h.contains(x))));
            check(what + ": what it says is short enough to read: " + says, says.stream().allMatch(x -> x.length() <= 56 && !x.contains("{")));
            check(what + ": its name is on the poster", ann.titles.stream().anyMatch(x -> x.contains(o.spec().name()) && x.contains(o.slot == 3 ? "ULTIMATE UNLOCKED" : "ABILITY UNLOCKED")));
            check(what + " takes " + took / 20.0 + " seconds", took >= 280 && took <= 300 && over[0]);
            check(what + ": nobody else sees anything of it: " + seen.stream().limit(3).toList(), seen.isEmpty());
            check(what + " is made of " + most[0] + " things", most[0] > 12 && most[0] < 330);
            check(what + ": the camera moves all the time: " + shots.size(), shots.size() >= took - 2);
            check(what + ": in the third person (F5) it is the same film: " + open[0] + " of " + took + " ticks not", open[0] <= 3);
            check(what + ": the camera never is in the ground: " + shots.stream().filter(l -> s.at(l.getBlockX(), l.getBlockY(), l.getBlockZ()) != Material.AIR).limit(2).toList(),
                    shots.stream().allMatch(l -> s.at(l.getBlockX(), l.getBlockY(), l.getBlockZ()) == Material.AIR));
            check(what + ": she stands where she stood", Math.abs(ann.x) < 0.01 && Math.abs(ann.z) < 0.01);
            // (a likeness can't be hurt, and here nobody knows that it can't fall either)
            HITS.removeIf(h -> h.who.equals("display"));
            check(what + ": nobody is hurt " + HITS, HITS.isEmpty());
            seesAgain(what);
            put(cam, 300, 300, 0);
            ticks(70, null);
            over(200, null);
            clean(what);
        }
        if (part != 0) return;
        // in a low room, in a corridor, and right under the sky
        for (int k = 0; k < 3; k++) {
            String what = "a film in " + (k == 0 ? "a low room" : k == 1 ? "a narrow corridor" : "a hole in the ground");
            fresh();
            give(ann, Power.REAPER);
            int wide = k == 0 ? 4 : 1, high = k == 2 ? 200 : 67;
            for (int x = -9; x <= 9; x++) for (int z = -9; z <= 9; z++) for (int y = 64; y <= 70; y++) if (y >= high || Math.abs(x) > wide || Math.abs(z) > (k == 2 ? 1 : 7)) s.block(x, y, z, Material.STONE);
            ticks(3, null);
            shots.clear();
            check(what + " begins", plugin.engine().film(ann.p, Power.REAPER, 3, true, null));
            List<String> wrong = new ArrayList<>();
            int took = film(400, tick -> {
                Location l = shots.get(shots.size() - 1);
                if ((tick < 40 || tick > 262) && (s.at(l.getBlockX(), l.getBlockY(), l.getBlockZ()) != Material.AIR || l.getY() > (high == 67 ? 67 : 72) || Math.abs(l.getX()) > wide + 1)) wrong.add(tick + ": " + l.toVector());
            });
            check(what + ": the camera stays inside: " + wrong.stream().limit(4).toList(), wrong.isEmpty() && took > 280);
            seesAgain(what);
            s.clear();
            ticks(60, null);
            clean(what);
        }
        String[] ways = {"she leaves", "she dies", "she goes to another world", "somebody brings her somewhere else", "she gets another power", "MythicPowers stops", "she sneaks", "she sneaks too early", "something hurts her while she only watches it again",
                "powers are turned off in this world", "an admin rolls for her", "she gets another game mode"};
        for (int way = 0; way < ways.length; way++) for (int when : new int[]{12, 70, 150, 230, 275}) {
            String what = "a film, and in tick " + when + " " + ways[way];
            fresh();
            Power p = way % 2 == 0 ? Power.TORRENT : Power.MORPHEUS;
            give(ann, p);
            put(cam, 3, 3, 0);
            ticks(3, null);
            boolean real = way != 8;
            int[] over = {0};
            check(what + ": it begins", plugin.engine().film(ann.p, p, 3, real, () -> over[0]++));
            ticks(when, null);
            check(what + ": others see her as always if she only watches", real || cam.shows(ann));
            check(what + ": there can't be two at once", !plugin.engine().film(ann.p, p, 2, real, null));
            boolean stays = false;
            switch (way) {
                case 0 -> ann.quit();
                case 1 -> {
                    ann.killer = null;
                    ann.kill();
                }
                case 2 -> ann.p.teleport(new Location(s.other, 0, 64, 0));
                case 3 -> ann.p.teleport(at(40, 40));
                case 4 -> {
                    pm.set(ann.p, Power.EMBER);
                    stays = true;
                }
                case 5 -> plugin.engine().stop();
                case 6, 7 -> {
                    s.call(new org.bukkit.event.player.PlayerToggleSneakEvent(ann.p, true));
                    stays = true;
                }
                case 8 -> {
                    double had = ann.health;
                    ann.p.damage(3, DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(bob.p).withDirectEntity(bob.p).build());
                    check(what + ": it does hurt her", ann.health < had);
                }
                case 9 -> plugin.getConfig().set("disabled-worlds", List.of("world"));
                case 10 -> check(what + ": she rolls", plugin.rolls().start(ann.p, Power.EMBER) && !plugin.engine().filming(ann.p));
                default -> s.call(new org.bukkit.event.player.PlayerGameModeChangeEvent(ann.p, org.bukkit.GameMode.CREATIVE, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.PLUGIN, null));
            }
            int left = film(400, null);
            if (way >= 6 && way <= 7) check(what + ": then only the end of it comes: " + left, when < 62 ? left > 200 : when > 262 ? left < 30 : left >= 34 && left <= 44);
            else if (!stays) check(what + ": it is over at once: " + left, left <= 1);
            check(what + ": what comes after it comes once: " + over[0], over[0] == 1);
            plugin.getConfig().set("disabled-worlds", List.of());
            if (way == 10) {
                check(what + ": her game looks through her own eyes again for that", through == ann.p && !watching);
                for (int k = 0; k < 900 && pm.isRolling(ann.p); k++) ticks(1, null);
                ticks(60, null);
            }
            if (way == 0) {
                check(what + ": nothing of it is left", bodies() == 0 && plugin.engine().going() == 0);
                ann = s.join("Ann", 0, 0);
                through = ann.p;
            } else {
                if (way == 1) s.respawn(ann, 0, 0);
                if (way == 2) ann.p.teleport(at(0, 0));
                seesAgain(what);
            }
            ann.fakes.keySet().removeIf(k -> ann.world != s.world);
            put(cam, 300, 300, 0);
            ticks(80, null);
            over(200, null);
            clean(what);
        }
        unlocks();
    }

    /** What really happens: somebody kills somebody, and that was the kill they needed. */
    private static void unlocks() throws Exception {
        Object minutes = plugin.getConfig().get("unlock.same-victim-cooldown-minutes");
        plugin.getConfig().set("unlock.same-victim-cooldown-minutes", 0);
        String[] ways = {"", ", in the air", ", with the film turned off", ", on a server that can't show it", ", without the resource pack", ", under something high up in the sky", " and leaves", " and goes on fighting", " while a server sends an older pack", " with a chest open", ", high up in the air", " and dies of something else"};
        for (int slot = 2; slot <= 3; slot++) for (int way = 0; way < ways.length; way++) {
            int nth = slot;
            String what = "Ann unlocks ability " + slot + " with a kill" + ways[way];
            fresh();
            give(ann, Power.ARACHNE);
            pm.setKills(ann.p, pm.requiredKills(Power.ARACHNE, slot) - 1);
            put(cam, 5, 4, 90);
            put(bob, 0, 4, 180);
            plugin.getConfig().set("unlock.intro", way != 2);
            camera(way != 3);
            Set<Object> packs = new HashSet<>((java.util.Collection<?>) Fake.get(plugin.sounds(), "loaded"));
            if (way == 4) ((java.util.Collection<?>) Fake.get(plugin.sounds(), "loaded")).clear();
            Set<Object> pictures = new HashSet<>((java.util.Collection<?>) Fake.get(plugin.sounds(), "menus"));
            // (4.6.1: a pack without the letters of the film)
            if (way == 4 || way == 8) ((java.util.Collection<?>) Fake.get(plugin.sounds(), "menus")).clear();
            if (way == 5) for (int x = -40; x <= 40; x += 2) for (int z = -40; z <= 40; z += 2) s.block(x, 300, z, Material.STONE);
            ticks(3, null);
            ann.titles.clear();
            ann.chat.clear();
            bob.p.damage(200, DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(ann.p).withDirectEntity(ann.p).build());
            MiniServer.Thing loot = s.item(at(0, 5));
            if (way == 1) ann.y += 3;
            if (way == 9) ann.p.openInventory(Bukkit.createInventory(null, 27, net.kyori.adventure.text.Component.text("Chest")));
            if (way == 10) ann.y += 30;
            boolean none = way == 2 || way == 3 || way == 4 || way == 8;
            if (none) check(what + ": a title at once " + ann.titles, ann.titles.stream().anyMatch(t -> t.contains("UNLOCKED")));
            else check(what + ": not at once", ann.titles.stream().noneMatch(t -> t.contains("UNLOCKED")) && !plugin.engine().filming(ann.p));
            int[] began = {-1};
            for (int k = 0; k < 700 && began[0] < 0 && ann.titles.stream().noneMatch(t -> t.contains("UNLOCKED")); k++) {
                if (way == 6 && k == 20) ann.quit();
                if (way == 10 && k < 300) ann.y = 94;
                ticks(1, null);
                if (plugin.engine().filming(ann.p)) began[0] = k;
                if (way == 7 && k % 40 == 5) {
                    pm.resetCooldowns(ann.p);
                    pm.cast(ann.p, 1);
                }
                if (way == 6 && k > 200) break;
                if (k == 10) check(what + (none ? ": anybody can take what lies there" : ": what lies there waits for her"), (loot.owner() == null) == none);
                if (way == 10 && k == 300) {
                    check(what + ": no film for somebody who falls", !plugin.engine().filming(ann.p));
                    ann.y = 66;
                    ann.p.setFallDistance(0f);
                }
                if (way == 11 && k == 20) {
                    ann.killer = null;
                    ann.kill();
                }
                if (way == 11 && k == 24) {
                    check(what + ": then it doesn't wait for her anymore", loot.owner() == null);
                    s.respawn(ann, 0, 0);
                }
            }
            boolean film = way < 2 || way == 7 || way >= 9;
            if (film) {
                check(what + ": the film begins after " + began[0] / 20.0 + " seconds", began[0] >= 40 && began[0] < (way == 7 ? 420 : way == 10 ? 330 : 160));
                check(what + ": she stands on the ground in it: " + ann.y, Math.abs(ann.y - 64) < 0.01);
                check(what + ": nothing is before the picture", ann.p.getOpenInventory().getTopInventory().getType() == org.bukkit.event.inventory.InventoryType.CRAFTING);
                int took = film(400, null);
                check(what + ": and she sees all of it: " + took, took > 280);
                check(what + ": and what lies there still waits for her", way == 11 || loot.owner() != null);
                for (int k = 0; k < 2; k++) {
                    ticks(k == 0 ? 8 : 40, null);
                    double had = ann.health;
                    ann.p.damage(3, DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(cam.p).withDirectEntity(cam.p).build());
                    check(what + (k == 0 ? ": nobody hits her right when she is back" : ": and then everything is as before"), k == 0 ? ann.health == had && cam.shows(ann) : ann.health < had);
                }
            } else if (way != 6) check(what + ": there is a title instead " + ann.titles, began[0] < 0 && ann.titles.stream().anyMatch(t -> t.contains(nth == 3 ? "ULTIMATE UNLOCKED" : "ABILITY UNLOCKED")));
            if (way != 6) check(what + ": and the chat says how to use it " + ann.chat, ann.chat.stream().filter(c -> c.contains("You unlocked " + pm.spec(Power.ARACHNE, nth).name())).count() == 1);
            if (way == 4) for (Object x : packs) add(Fake.get(plugin.sounds(), "loaded"), x);
            for (Object x : pictures) add(Fake.get(plugin.sounds(), "menus"), x);
            ticks(110, null);
            check(what + ": in the end anybody can take it", loot.owner() == null);
            s.things.remove(loot);
            if (way == 6) ann = s.join("Ann", 0, 0);
            through = ann.p;
            s.clear();
            s.respawn(bob, 0, 5);
            put(ann, 0, 0, 0);
            put(cam, 300, 300, 0);
            ticks(120, null);
            over(200, null);
            clean(what);
        }
        plugin.getConfig().set("unlock.intro", true);
        plugin.getConfig().set("unlock.same-victim-cooldown-minutes", minutes);
        camera(true);
        // once more, with the command
        fresh();
        give(ann, Power.ARACHNE);
        pm.setKills(ann.p, pm.requiredKills(Power.ARACHNE, 2));
        ann.chat.clear();
        s.run(ann, "intro", "3");
        check("/power intro 3 for somebody who hasn't unlocked it: " + ann.chat, !plugin.engine().filming(ann.p) && ann.chat.stream().anyMatch(c -> c.contains("more kill")));
        s.run(ann, "intro", "void", "3");
        check("only an admin sees the films of other powers", !plugin.engine().filming(ann.p));
        s.run(ann, "intro");
        check("/power intro shows the one they have", plugin.engine().filming(ann.p) && cam.shows(ann));
        film(400, null);
        ann.chat.clear();
        s.run(ann, "intro", "2");
        check("not again and again: " + ann.chat, !plugin.engine().filming(ann.p) && ann.chat.stream().anyMatch(c -> c.contains("Wait")));
        ann.op = true;
        s.run(ann, "intro", "void", "3");
        check("an admin sees every film", plugin.engine().filming(ann.p));
        film(400, null);
        ann.chat.clear();
        ann.y += 12;
        s.run(ann, "intro", "void", "3");
        check("not in the air, and it says why: " + ann.chat, !plugin.engine().filming(ann.p) && ann.chat.stream().anyMatch(c -> c.contains("in the air")));
        ann.y -= 9;
        s.run(ann, "intro", "void", "3");
        check("but in the middle of a jump: then she is on the ground " + ann.y, plugin.engine().filming(ann.p) && Math.abs(ann.y - 64) < 0.01);
        film(400, null);
        ann.op = false;
        seesAgain("the film of another power");
        ticks(60, null);
        clean("/power intro");
    }

    @SuppressWarnings("unchecked")
    private static void add(Object to, Object what) { ((java.util.Collection<Object>) to).add(what); }
}

package com.mythicpowers.ability;

import com.mythicpowers.fx.Displays;
import com.mythicpowers.fx.Fx;
import com.mythicpowers.fx.Sounds;
import com.mythicpowers.power.Heads.Thing;
import com.mythicpowers.power.Theme;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * The end of somebody who was killed by a power (4.5.0, vfx.kill-effects): forty of them, one for every power. Until 4.4.1 there was a flash and a pillar of light, whoever it was.
 * <p>
 * What dies is a likeness: their own body as it looked a moment ago (Body), or a figure of blocks in its place (Figure). The player is dead already, and nothing here hurts anybody,
 * drops anything or changes the world. It is over in about two seconds, and gone at once if whoever killed them leaves.
 */
final class Finishers extends Moves {

    Finishers(AbilityEngine engine) { super(engine); }

    @Override
    boolean cast(Cast c) { return false; }

    // =====================================================================================
    //                                     HOW IT GOES
    // =====================================================================================

    /** So far from whoever killed them it happens, if there is room. */
    private static final double ROOM = 4.8;

    /** Everything that one end needs. */
    private final class End {
        final Cast c;
        final Theme t;
        final Act a;
        final Player who;
        /** The ground under them. */
        final Location at;
        /** From whoever killed them to them, and to the right of that. */
        final Vector f, side;
        /** The way that looks at whoever killed them (see yaw). */
        final double back;
        final Body body;

        private End(Cast c, Player who) {
            this.c = c;
            this.who = who;
            this.t = c.theme();
            Location dead = who.getLocation(), from = c.player().getLocation(), g = ground(dead, 24);
            Vector v = g.toVector().subtract(from.toVector()).setY(0);
            boolean away = from.getWorld() != g.getWorld() || v.lengthSquared() > 1e6;
            this.f = away ? flat(dead) : v.lengthSquared() < 1e-3 ? flat(from) : v.clone().normalize();
            // the last blow throws them back: what comes now needs room, and must not be right before the eyes of whoever killed them
            double near = away ? ROOM : v.length();
            if (near < ROOM) {
                Location want = step(g.clone().add(f.clone().multiply(ROOM - near)));
                if (Math.abs(want.getY() - g.getY()) <= 1.6 && !up(want, -0.2).getBlock().isPassable() && wall(up(g, 1), up(want, 1)) == null) g = want;
            }
            this.at = g;
            this.side = right(f);
            this.back = angle(f.clone().multiply(-1));
            this.a = act(c);
            this.body = new Body(a, who, who.getLocation());
            body.rest(at);
        }

        /** A place that isn't right before the eyes of whoever killed them: if it is, the one across from it. */
        Location clear(Location l) {
            Location eye = c.player().getEyeLocation();
            return eye.getWorld() != l.getWorld() || eye.distanceSquared(l) > 9 ? l : new Location(l.getWorld(), 2 * at.getX() - l.getX(), l.getY(), 2 * at.getZ() - l.getZ());
        }

        /** Which side of them has room for something that wants to stand so far away: 1 is their right (seen by the killer), -1 their left. The one asked for, if it will do. */
        int roomy(int want, double far) {
            Location m = up(at, 1);
            double here = free(m, side.clone().multiply(want), far + 1), there = free(m, side.clone().multiply(-want), far + 1);
            return here < far + 0.8 && there > here + 0.2 ? -want : want;
        }

        /** On the ground at that side of them: so far away, or as far as there is room. */
        Location beside(double on, int which, double far) {
            double room = free(up(at, 1), side.clone().multiply(which), far + 1);
            return side(at, by(on, which * Math.min(far, Math.max(0.9, room - 0.9)), 0));
        }

        /** How high over the ground somebody's feet can be at most, if they should be so high: they don't go through the roof. */
        double room(double high) { return Math.max(0, Math.min(high, free(up(at, 1.9), new Vector(0, 1, 0), high + 0.3) - 0.3)); }

        void sound(Sound s, double volume, double pitch) { sound(at, s, volume, pitch); }

        void sound(Location l, Sound s, double volume, double pitch) { Sounds.play(l, s, SoundCategory.PLAYERS, (float) volume, (float) pitch); }

        /** A figure in their place that looks the way they looked. */
        Figure figure() { return new Figure(a, body.at(), angle(body.at().getDirection().setY(0)), body.big); }

        /** Next to them: so far away from the killer, to the right, and up. */
        Location by(double on, double aside, double up) { return at.clone().add(f.clone().multiply(on)).add(side.clone().multiply(aside)).add(0, up, 0); }

        /** Pieces of a block that burst out of a place. */
        void pieces(Location l, Material m, int count, double force) { Finishers.this.pieces(l, at.getY(), m, count, force); }

        /** Sparks that burst out of a place. */
        void sparks(Location l, int count, double far) {
            for (int i = 0; i < count; i++) d().spark(t, l, l.clone().add(some(far), some(far * 0.8) + far * 0.3, some(far)), i % 3 == 0 ? Color.WHITE : i % 2 == 0 ? t.primary() : t.accent(), 235, 0.3f, 12);
        }

        /** The hardest moment of it: the ground breaks, and the orb of whoever killed them rises out of the place. */
        void bang(Location l, double scale) {
            impact(c, l, scale);
            if (scale < 2.2) d().wave(at, 3, 3.5 + scale, 6);
            d().flash(l, Color.WHITE, (float) (1.4 + scale), 6);
            d().shockwave(up(at, 0.3), t, 0.4, 2.2 + 1.6 * scale, 20, 9, 0.3f);
            Quaternionf ahead = Displays.facing(c.power(), f.clone().multiply(-1));
            ItemDisplay o = d().orb(l, c.power(), 0.1f, 34, ahead);
            d().animate(o, Displays.orbTf(ahead, 1f), 5, 1);
            d().glide(o, l.clone().add(0, 2.6, 0), 26, 2);
            d().animate(o, Displays.orbTf(ahead, 0.01f), 6, 27);
            sound(l, Sound.ENTITY_WARDEN_SONIC_BOOM, 0.5, 1.6);
        }
    }

    private static Location mix(Location a, Location b, double u) { return a.clone().add(b.toVector().subtract(a.toVector()).multiply(u)); }

    /** Fast at first and slow in the end, and the other way around. */
    private static double out(double u) { return 1 - (1 - u) * (1 - u); }

    private static double in(double u) { return u * u; }

    /** Somebody was killed by a power: their end begins. */
    void play(Cast c, Player who) {
        End e = new End(c, who);
        veil(c, who);
        later(c, 1, e.body::settle);
        d().shine(up(e.at, 1.5), 14, 44);
        switch (c.power()) {
            case EREBUS -> swallowed(e);
            case UMBRA -> eclipsed(e);
            case STARFALL -> constellation(e);
            case PANDORA -> boxedIn(e);
            case AEON -> dust(e);
            case ODINSON -> hammered(e);
            case FENRIR -> eaten(e);
            case DJINN -> threeWishes(e);
            case MORPHEUS -> goodNight(e);
            case COLOSSUS -> flattened(e);
            case CIPHER -> deleted(e);
            case ASHBORN -> ashes(e);
            case TENGU -> cutInHalf(e);
            case DRAKON -> dragonsMeal(e);
            case REAPER -> reaped(e);
            case MEDUSA -> stone(e);
            case ARES -> pierced(e);
            case SERAPH -> taken(e);
            case NIGHTFALL -> intoTheShadow(e);
            case GRAVITON -> crushed(e);
            case GRIMOIRE -> theEnd(e);
            case ECHO -> shaken(e);
            case ALCHEMIST -> goldStatue(e);
            case PSION -> headache(e);
            case PHARAOH -> entombed(e);
            case WRAITH -> soulless(e);
            case VAMPIRE -> coffin(e);
            case GEODE -> crystal(e);
            case MIASMA -> toadsMeal(e);
            case VOLT -> electrocuted(e);
            case FERRUM -> scrapped(e);
            case CANVAS -> painted(e);
            case EMBER -> erupted(e);
            case GLACIER -> shattered(e);
            case TREMOR -> squeezed(e);
            case ZEPHYR -> blownAway(e);
            case BRAMBLE -> planted(e);
            case TORRENT -> dragged(e);
            case ARACHNE -> cocoon(e);
            case CORSAIR -> firedOff(e);
        }
    }

    /** The dead player themselves is out of sight meanwhile (they would lie next to their own body), until it is over or they are back. */
    private void veil(Cast c, Player who) {
        Act a = act(c);
        plugin.combat().vanish(who, false);
        a.last(() -> plugin.combat().appear(who, false));
        a.go(26, k -> { if (!who.isDead() || !who.isOnline()) a.end(); });
    }

    // =====================================================================================
    //                                      FORTY ENDS
    // =====================================================================================

    /** Void: a hole in the world opens over them, they are pulled into it, smaller and smaller, and it closes with a bang. */
    private void swallowed(End e) {
        Location hole = up(e.at, 1.3 + e.room(2.2)), from = e.body.at().clone();
        Prop black = e.a.thing(Thing.BLACK_MOON, hole, 0.3).size(2.4, 9);
        List<Prop> bits = new ArrayList<>();
        for (int i = 0; i < 9; i++) bits.add(e.a.thing(Thing.VOID_SHARD, up(round(e.at, 2.6, i * TAU / 9), 0.2), 0.7 + 0.15 * (i % 3), yaw(i)).grow(3));
        e.sound(Sound.BLOCK_END_PORTAL_SPAWN, 1, 0.7);
        e.a.go(48, k -> {
            if (k <= 28) {
                double u = in(k / 28.0), s = 1 - 0.92 * u;
                e.body.turn(8 + 40 * u);
                e.body.size(s);
                e.body.to(mix(from, up(hole, -0.9 * s), u));
                for (int i = 0; i < bits.size(); i++) bits.get(i).to(up(round(e.at, 2.6 * (1 - u) + 0.3, i * TAU / 9 + k * 0.2), 0.3 + 2.9 * u), 1);
                black.turn(yaw(k * 0.1), 1);
                if (k % 2 == 0) {
                    Location l = up(round(e.at, 3.2, rnd().nextDouble(TAU)), rnd().nextDouble(0.2, 2));
                    d().spark(e.t, l, hole, k % 4 == 0 ? e.t.primary() : e.t.accent(), 235, 0.34f, 8);
                }
                return;
            }
            if (k == 29) {
                e.body.gone();
                for (Prop x : bits) x.gone(2);
                black.size(3.3, 2);
            }
            if (k == 32) black.size(0.1, 3);
            if (k == 36) {
                e.bang(up(e.at, 1), 2.2);
                d().pillar(e.at, Displays.VOID_BLACK, 240, 1.2f, 46f, 3, 18);
                d().pillar(e.at, e.t.primary(), 140, 2.8f, 48f, 3, 20);
                for (int i = 0; i < 6; i++) Fx.bolt(hole, up(round(e.at, 3.4, i * TAU / 6), 0.1), i % 2 == 0 ? e.t.accent() : e.t.primary(), 1f, 0.5);
                e.sound(Sound.ENTITY_GENERIC_EXPLODE, 1.6, 0.5);
            }
        });
    }

    /** Eclipse: the moon slides in front of the sun behind them. All that is left of them is their shadow, and it burns up from within. */
    private void eclipsed(End e) {
        Location sky = e.by(2.4, 0, 2.1);
        Prop sun = e.a.thing(Thing.SUN, sky, 4).grow(8), moon = e.a.thing(Thing.MOON, e.by(1.9, 4.4, 2.6), 3.5).grow(5);
        Figure man = e.figure();
        e.sound(Sound.BLOCK_BEACON_ACTIVATE, 1.4, 0.6);
        e.a.go(50, k -> {
            sun.turn(yaw(k * 0.06), 1);
            if (k <= 14) moon.to(mix(e.by(1.9, 4.4, 2.6), e.by(1.9, 0, 2.1), out(k / 14.0)), 1);
            if (k == 9) {
                man.make(Material.COAL_BLOCK);
                e.body.gone();
            }
            if (k == 14) {
                e.sound(Sound.BLOCK_BEACON_DEACTIVATE, 1.4, 0.5);
                d().flash(sky, Color.WHITE, 3.4f, 8);
                for (int i = 0; i < 12; i++) {
                    Vector v = e.side.clone().multiply(Math.cos(i * TAU / 12)).add(new Vector(0, Math.sin(i * TAU / 12), 0));
                    d().beam(sky, v, 3.6, i % 2 == 0 ? e.t.primary() : e.t.accent(), 220, 0.22f, 26);
                }
            }
            if (k >= 18 && k <= 33 && k % 3 == 0) {
                int i = new int[]{1, 0, 2, 3, 4, 5}[(k - 18) / 3];
                man.make(i, Material.MAGMA_BLOCK, 1);
                d().spark(e.t, man.middle(i), man.middle(i).add(some(1), 1.2, some(1)), e.t.primary(), 235, 0.36f, 12);
                e.sound(Sound.ITEM_FIRECHARGE_USE, 0.8, 0.7 + k * 0.02);
            }
            if (k == 36) {
                man.shatter(2.6);
                e.sparks(up(e.at, 1.2), 22, 3);
                e.bang(up(e.at, 1), 2);
                sun.gone(6);
                moon.gone(6);
            }
        });
    }

    /** Starfall: they become stars. For a moment their likeness stands there as a constellation, then it goes home. */
    private void constellation(End e) {
        double[][] p = {{0, 1.7}, {0, 1.15}, {0.75, 1.35}, {-0.75, 1.35}, {0.38, 0.1}, {-0.38, 0.1}};
        int[][] lines = {{0, 1}, {1, 2}, {1, 3}, {1, 4}, {1, 5}};
        List<Prop> stars = new ArrayList<>();
        List<Ray> rays = new ArrayList<>();
        Location from = e.body.at().clone();
        e.sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.6, 0.8);
        e.a.go(48, k -> {
            double high = k < 10 ? 1.2 * out(k / 10.0) : k < 30 ? 1.2 + 0.05 * (k - 10) : 2.2 + in((k - 30) / 9.0) * 34;
            if (k <= 9) {
                e.body.shakes();
                e.body.to(up(from, high));
            }
            if (k >= 5 && k <= 10) {
                stars.add(e.a.thing(Thing.STAR, e.at, 1.15).grow(2));
                e.sound(Sound.BLOCK_NOTE_BLOCK_CHIME, 1.4, 0.8 + 0.12 * k);
            }
            if (k == 10) {
                for (int i = 0; i < lines.length; i++) rays.add(e.a.ray(e.at, i % 2 == 0 ? e.t.accent() : e.t.primary(), 235));
                e.sparks(up(from, 2), 16, 2);
                e.body.gone();
            }
            if (k > 38) return;
            Vector aside = e.side;
            for (int i = 0; i < stars.size(); i++) stars.get(i).to(up(e.at, high * 1.02 + p[i][1] * 1.7).add(aside.clone().multiply(p[i][0] * 1.7)), 1).turn(yaw(k * 0.2 + i), 1);
            for (int i = 0; i < rays.size(); i++) {
                Location a = up(e.at, high * 1.02 + p[lines[i][0]][1] * 1.7).add(aside.clone().multiply(p[lines[i][0]][0] * 1.7)), b = up(e.at, high * 1.02 + p[lines[i][1]][1] * 1.7).add(aside.clone().multiply(p[lines[i][1]][0] * 1.7));
                rays.get(i).between(a, b, 0.16, 1);
            }
            if (k == 30) {
                e.bang(up(e.at, 1), 1.8);
                d().pillar(e.at, e.t.primary(), 160, 1.4f, 44f, 3, 16);
                e.sound(Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.6, 0.7);
            }
            if (k == 38) for (Prop x : stars) x.gone(2);
        });
    }

    /** Pandora: a jester jumps out of a box, takes them along, and the box is quiet again. Then it bursts, and there is nothing in it but confetti. */
    private void boxedIn(End e) {
        Location box0 = e.at.clone();
        double size = 2.3;
        Prop box = e.a.standing(Thing.JACKBOX, e.by(1.5, 0, 0), size, yaw(e.back)).grow(4);
        Prop jester = e.a.thing(Thing.JESTER, e.by(1.5, 0, 1), 0.4, yaw(e.back)), spring = e.a.standing(Thing.SPRING, e.by(1.5, 0, 1), 1, yaw(0)).stretch(1, 0.2, 1, 0);
        Location from = e.body.at().clone();
        Material[] paper = {Material.MAGENTA_CONCRETE, Material.LIME_CONCRETE, Material.YELLOW_CONCRETE, Material.LIGHT_BLUE_CONCRETE, Material.ORANGE_CONCRETE, Material.RED_CONCRETE};
        e.a.go(52, k -> {
            if (k < 6 && k % 2 == 1) e.sound(Sound.BLOCK_NOTE_BLOCK_BELL, 1.4, 0.8 + k * 0.1);
            if (k == 6) {
                jester.to(e.by(1.3, 0, 4), 3).size(2.6, 3);
                spring.stretch(1.1, 2.8, 1.1, 3);
                e.sound(Sound.ENTITY_WITCH_CELEBRATE, 1.6, 1.4);
                e.sound(Sound.ENTITY_PUFFER_FISH_BLOW_UP, 1.4, 1.2);
            }
            if (k == 12) {
                jester.to(e.by(0.6, 0, 2.6), 3).turn(yaw(e.back).rotateX(0.7f), 3);
                e.body.hurt();
            }
            if (k >= 16 && k <= 22) {
                double u = (k - 15) / 7.0;
                e.body.turn(40);
                e.body.size(1 - 0.75 * u);
                e.body.to(mix(from, e.by(1.5, 0, 1.2), u));
                jester.to(mix(e.by(0.6, 0, 2.6), e.by(1.5, 0, 1.3), u), 1).size(2.6 - 2 * u, 1);
                spring.stretch(1, 2.8 - 2.6 * u, 1, 1);
            }
            if (k == 23) {
                e.body.gone();
                jester.gone(1);
                spring.gone(1);
                e.sound(Sound.BLOCK_CHEST_CLOSE, 1.6, 0.6);
            }
            if (k > 24 && k < 38 && k % 2 == 0) {
                box.turn(yaw(e.back + some(0.16)).rotateZ((float) some(0.16)), 2);
                e.sound(Sound.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR, 0.6, 1.2);
            }
            if (k == 38) {
                box.burst();
                Location m = e.by(1.5, 0, 1.2);
                for (int i = 0; i < 30; i++) e.pieces(m, paper[i % paper.length], 1, 3);
                e.bang(m, 1.8);
                e.sound(Sound.ENTITY_FIREWORK_ROCKET_TWINKLE, 1.8, 1.2);
                e.sound(Sound.ENTITY_WITCH_CELEBRATE, 1.2, 0.8);
            }
        });
    }

    /** Aeon: all of their time passes at once. They turn to wood, to bone, to sand, and fall apart. */
    private void dust(End e) {
        // a clock as big as a house behind them
        Location face = e.by(1.5, 0, 2.5);
        double wide = 2.5;
        Prop[] hand = {e.a.thing(Thing.CLOCK_HAND, face, wide * 1.8, along(new Vector(0, 1, 0))).grow(4), e.a.thing(Thing.CLOCK_HAND, e.by(1.4, 0, 2.5), wide * 1.2, along(new Vector(0, 1, 0))).grow(4)};
        for (int i = 0; i < 12; i++) {
            Vector v = dial(e, i * TAU / 12);
            e.a.ray(face, i % 3 == 0 ? e.t.accent() : e.t.primary(), 235).aim(face.clone().add(v.clone().multiply(wide * (i % 3 == 0 ? 0.8 : 0.88))), v, wide * (i % 3 == 0 ? 0.2 : 0.12), i % 3 == 0 ? 0.2 : 0.12, 1);
        }
        e.a.keep(d().roundRing(face, e.t.primary(), 30f, 235, 0));
        Figure man = e.figure();
        Material[] age = {Material.STRIPPED_OAK_WOOD, Material.BONE_BLOCK, Material.SAND};
        double[] turned = {0};
        e.a.go(56, k -> {
            if (k <= 40) {
                turned[0] += 0.08 + k * 0.02;
                hand[0].turn(along(dial(e, turned[0])), 1);
                hand[1].turn(along(dial(e, turned[0] / 5)), 1);
                if (k % Math.max(1, 6 - k / 8) == 0) e.sound(Sound.BLOCK_NOTE_BLOCK_HAT, 1.4, 1 + k * 0.02);
            }
            if (k == 8 || k == 16 || k == 24) {
                man.make(age[k / 8 - 1]);
                e.body.gone();
                d().shockwave(up(e.at, 1), e.t, 0.3, 1.6, 10, 6, 0.2f);
                e.sound(Sound.BLOCK_BEACON_POWER_SELECT, 1, 0.6 + k * 0.03);
            }
            if (k >= 27 && k <= 42 && (k - 27) % 3 == 0) {
                // it begins at the head
                int i = (k - 27) / 3;
                if (i < 6) man.breaks(i, 0.9, 5);
                e.sound(Sound.BLOCK_SAND_BREAK, 1.4, 0.8);
            }
            if (k == 42) {
                e.bang(up(e.at, 0.8), 1.6);
                hand[0].gone(4);
                hand[1].gone(4);
                e.sound(Sound.BLOCK_BELL_USE, 1.8, 0.5);
            }
        });
    }

    /** Where a hand of the clock behind them points: up at first, and to the right from there. */
    private static Vector dial(End e, double turned) { return e.side.clone().multiply(Math.sin(turned)).setY(Math.cos(turned)); }

    /** Odinson: the hammer comes down on them, and the rainbow takes them to Valhalla. */
    private void hammered(End e) {
        Prop hammer = e.a.thing(Thing.HAMMER, up(e.at, 26), 4.6, along(new Vector(0.01, -1, 0)));
        Location from = e.body.at().clone();
        Color[] arc = {Color.fromRGB(0xFF3B3B), Color.fromRGB(0xFFA83B), Color.fromRGB(0xFFF23B), Color.fromRGB(0x4CE04C), Color.fromRGB(0x3BA8FF), Color.fromRGB(0x9A5CFF)};
        hammer.to(up(e.at, 1.5), 7);
        e.sound(Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.6, 0.9);
        e.a.go(48, k -> {
            if (k == 8) {
                e.bang(up(e.at, 0.8), 2.6);
                d().strike(e.at, e.t.primary(), e.t.accent(), 0.8f, 30, 9);
                e.sound(Sound.BLOCK_ANVIL_LAND, 2, 0.5);
                e.sound(Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1.8, 0.7);
                for (int i = 0; i < arc.length; i++) {
                    d().pillar(e.at.clone().add(e.side.clone().multiply((i - 2.5) * 0.28)), arc[i], 200, 0.28f, 44f, 3, 26);
                }
            }
            if (k >= 9 && k <= 26) {
                double u = in((k - 8) / 18.0);
                e.body.turn(24);
                e.body.to(up(from, 0.4 + 40 * u));
            }
            if (k == 27) e.body.gone();
            if (k == 16 || k == 23 || k == 30) {
                Location g = side(e.at, round(e.at, 3, k));
                d().strike(g, e.t.primary(), e.t.accent(), 0.4f, 22, 7);
                e.sound(g, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1, 1.2);
            }
            if (k == 36) {
                hammer.to(up(e.at, 40), 9);
                e.sound(Sound.ITEM_TRIDENT_RIPTIDE_3, 1.4, 0.7);
            }
        });
    }

    /** Fenrir: something much bigger than a wolf comes up behind them. */
    private void eaten(End e) {
        double size = 7.2;
        Location den = up(e.at, -size * 0.18).add(e.f.clone().multiply(size * 0.34));
        Prop wolf = e.a.standing(Thing.WOLF, up(den, -size * 0.8), size, yaw(e.back).rotateX(-0.2f));
        d().cracks(up(e.at, 0.05), e.t, 4.6f, 40);
        e.sound(Sound.ENTITY_WOLF_GROWL, 2, 0.5);
        e.body.shakes();
        e.a.go(50, k -> {
            if (k == 5) {
                wolf.to(den, 6).turn(yaw(e.back).rotateX(-0.75f), 6);
                d().debris(e.by(1.5, 0, 0.2), 2.4, 12);
                d().crater(e.by(2, 0, 0.2), 2.2, 34);
                e.sound(Sound.ENTITY_RAVAGER_ROAR, 1.6, 0.7);
            }
            if (k == 14) wolf.turn(yaw(e.back).rotateX(0.12f), 2);
            if (k == 16) {
                e.body.gone();
                e.bang(up(e.at, 1), 2.1);
                d().claws(up(e.at, 1), e.t, 4f);
                e.sound(Sound.ENTITY_PHANTOM_BITE, 2, 0.5);
                e.sound(Sound.ENTITY_GENERIC_EAT, 2, 0.5);
            }
            if (k == 24) {
                wolf.turn(yaw(e.back).rotateX(-1.1f), 5);
                e.sound(Sound.ENTITY_WOLF_GROWL, 2, 0.8);
                e.sound(Sound.ENTITY_RAVAGER_ROAR, 1.2, 1.4);
            }
            if (k >= 26 && k <= 34 && k % 4 == 2) d().pulse(up(den, size * 0.8), e.t.accent(), 1f, 26f, 200, 9, 1, 11);
            if (k == 40) wolf.to(up(den, -size * 1.15), 8);
        });
    }

    /** Djinn: they have no wishes left. They go up in smoke, and the smoke goes into the lamp. */
    private void threeWishes(End e) {
        Location lamp = e.by(-1.7, 0.5, 0.35), from = e.body.at().clone();
        Prop oil = e.a.thing(Thing.LAMP, lamp, 1.5, yaw(e.side)).grow(4);
        e.sound(Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, 1.4, 0.8);
        e.a.go(52, k -> {
            if (k >= 6 && k <= 28) {
                double u = (k - 5) / 23.0, s = 1 - 0.93 * u;
                Location way = mix(from, up(lamp, 0.4), in(u)).add(round(new Location(from.getWorld(), 0, 0, 0), 0.9 * Math.sin(u * Math.PI), k * 0.55)).add(0, 1.5 * Math.sin(u * Math.PI), 0);
                e.body.turn(38);
                e.body.size(s);
                e.body.to(way);
                d().smoke(up(way, 0.8 * s), k % 2 == 0 ? e.t.primary() : e.t.secondary(), (float) (0.6 + 1.2 * s), 14);
            }
            if (k == 29) {
                e.body.gone();
                e.sound(lamp, Sound.ITEM_BOTTLE_FILL_DRAGONBREATH, 1.8, 0.8);
            }
            if (k > 29 && k < 41) {
                double hop = Math.abs(Math.sin(k * 0.9)) * 0.5;
                oil.to(up(lamp, hop), 1).turn(yaw(angle(e.side) + some(0.2)).rotateZ((float) some(0.3)), 1);
                if (k % 3 == 0) e.sound(lamp, Sound.BLOCK_COPPER_HIT, 1.2, 1.4);
            }
            if (k == 41) {
                oil.gone(3);
                for (int i = 0; i < 8; i++) d().smoke(lamp.clone().add(some(0.7), some(0.5), some(0.7)), i % 2 == 0 ? e.t.primary() : e.t.accent(), 1.6f, 18);
                e.sparks(lamp, 14, 2);
                e.bang(up(lamp, 0.3), 1.5);
                e.sound(Sound.ENTITY_ILLUSIONER_CAST_SPELL, 1.4, 1.2);
            }
        });
    }

    /** Morpheus: they are put to bed. What lives under it pulls the blanket over them, and the bed, and everything. */
    private void goodNight(End e) {
        double size = 3.4;
        // (from its foot nobody could see who lies in it)
        double w = e.back + 1.15;
        Prop bed = e.a.standing(Thing.BED, up(e.at, 0.02), size, yaw(w)).grow(5);
        List<Prop> arms = new ArrayList<>();
        Prop[] teddy = {null};
        e.a.keep(d().floor(up(e.at, 0.05), Displays.VOID_BLACK, 235, 5.2f, 0));
        e.sound(Sound.BLOCK_NOTE_BLOCK_CHIME, 1.4, 0.7);
        e.a.go(60, k -> {
            if (k <= 6) e.body.to(up(e.at, 1.62 * k / 6.0));
            if (k == 3) e.body.face(w - TAU / 4);
            if (k == 4) e.body.pose(Pose.SLEEPING);
            if (k == 4 || k == 8 || k == 12) e.sound(Sound.BLOCK_NOTE_BLOCK_CHIME, 1.4, 0.6 + k * 0.03);
            if (k == 15) {
                e.sound(Sound.ENTITY_WARDEN_EMERGE, 1.4, 1.2);
                for (int i = 0; i < 4; i++) {
                    Location foot = up(round(e.at, 2.2, w + i * TAU / 4 + 0.75), -0.2), to = up(e.at, 1.5);
                    arms.add(e.a.thing(Thing.NIGHT_ARM, mix(foot, to, 0.5), 1, along(way(foot, to))).stretch(1.6, 1.6, 0.1, 0).stretch(1.6, 1.6, foot.distance(to) * 1.05, 5));
                }
            }
            if (k >= 24 && k <= 40) {
                double u = in((k - 23) / 17.0) * 4.4;
                bed.to(up(e.at, 0.02 - u), 1).turn(yaw(w).rotateZ((float) some(0.05)), 1);
                e.body.to(up(e.at, 1.62 - u));
                for (int i = 0; i < arms.size(); i++) arms.get(i).to(mix(up(round(e.at, 2.2, w + i * TAU / 4 + 0.75), -0.2), up(e.at, 1.5), 0.5).subtract(0, u, 0), 1);
                if (k % 5 == 0) e.sound(Sound.BLOCK_WOOL_BREAK, 1.6, 0.5);
            }
            if (k == 41) {
                e.body.gone();
                bed.burst();
                for (Prop x : arms) x.burst();
                e.bang(up(e.at, 0.5), 1.6);
                teddy[0] = e.a.standing(Thing.TEDDY, e.at, 1.3, yaw(e.back)).grow(4);
                e.sound(Sound.ENTITY_CAT_PURREOW, 1.4, 0.7);
            }
        });
    }

    /** Colossus: a foot. */
    private void flattened(End e) {
        double size = 5.4;
        Prop foot = e.a.standing(Thing.IRON_FOOT, e.by(-1, 0, 20), size, yaw(e.f).rotateX(-0.25f));
        foot.to(e.at, 7).turn(yaw(e.f), 7);
        e.sound(Sound.ENTITY_IRON_GOLEM_ATTACK, 1.8, 0.5);
        e.a.keep(d().floor(up(e.at, 0.05), Displays.VOID_BLACK, 190, 3.4f, 0));
        e.a.go(58, k -> {
            if (k == 7) {
                e.body.gone();
                e.bang(up(e.at, 0.5), 3);
                d().crater(e.at, 3.4, 46);
                d().dust(e.at, 6, 18, 14);
                e.sound(Sound.ENTITY_GENERIC_EXPLODE, 1.8, 0.6);
                e.sound(Sound.BLOCK_ANVIL_LAND, 2, 0.5);
                e.sound(Sound.BLOCK_SLIME_BLOCK_BREAK, 1.8, 0.6);
                // what is left of them is very flat
                ItemStack head = new ItemStack(Material.PLAYER_HEAD);
                if (head.getItemMeta() instanceof SkullMeta m) {
                    m.setPlayerProfile(e.who.getPlayerProfile());
                    head.setItemMeta(m);
                }
                Quaternionf up = yaw(e.back).rotateX(-1.5708f);
                e.a.keep(d().item(up(e.at, 0.12), head, new Transformation(new Vector3f(), up, new Vector3f(3.4f, 3.4f, 0.12f), new Quaternionf()), 0));
            }
            if (k == 20) {
                foot.to(e.by(1.5, 0, 24), 12).turn(yaw(e.f).rotateX(0.3f), 8);
                e.sound(Sound.BLOCK_PISTON_CONTRACT, 1.8, 0.5);
            }
        });
    }

    /** Cipher: their file is damaged, and somebody presses delete. */
    private void deleted(End e) {
        Figure man = e.figure();
        Location from = e.body.at().clone();
        TextDisplay[] sign = {null};
        String name = e.who.getName();
        e.sound(Sound.BLOCK_BEACON_DEACTIVATE, 1.4, 1.6);
        e.a.go(54, k -> {
            if (k <= 12) {
                e.body.to(k % 2 == 0 ? from : from.clone().add(some(0.35), some(0.1), some(0.35)));
                if (k % 2 == 0) for (int i = 0; i < 3; i++) {
                    Location l = up(from, rnd().nextDouble(0.2, 1.8)).add(some(0.6), 0, some(0.6));
                    d().spark(l, l.clone().add(e.side.clone().multiply(some(1))), i == 0 ? Color.FUCHSIA : e.t.primary(), 235, 0.28f, 7);
                }
                if (k % 3 == 0) e.sound(Sound.BLOCK_NOTE_BLOCK_BIT, 1.4, rnd().nextDouble(0.6, 1.9));
            }
            if (k == 12) {
                // the picture of somebody that a game can't find
                for (int i = 0; i < 6; i++) man.make(i, i % 2 == 0 ? Material.MAGENTA_CONCRETE : Material.BLACK_CONCRETE, 1);
                e.body.gone();
            }
            if (k >= 14 && k <= 36) {
                if (k % 2 == 0) {
                    int done = Math.min(100, (k - 14) * 100 / 22);
                    Component c = Component.text("Deleting " + name + "... " + done + "%", TextColor.color(e.t.accent().asRGB())).decoration(TextDecoration.BOLD, true);
                    if (sign[0] == null) sign[0] = e.a.keep(d().text(up(e.at, 2.6), c, 1.7f, Display.Billboard.CENTER, 0));
                    else if (sign[0].isValid()) sign[0].text(c);
                }
                if (k % 2 == 0) for (int i = 0; i < 6; i++) man.make(i, (i + k / 2) % 2 == 0 ? Material.MAGENTA_CONCRETE : Material.BLACK_CONCRETE, 1);
                if (k >= 18 && (k - 18) % 3 == 0) {
                    int i = (k - 18) / 3;
                    if (i < 6) {
                        Location l = man.middle(i);
                        man.move(i, some(0.3), 0.1, some(0.3), new Quaternionf(), 0.02, 3);
                        for (int n = 0; n < 5; n++) d().spark(l, l.clone().add(some(1.2), some(0.8) + 0.5, some(1.2)), n % 2 == 0 ? e.t.primary() : e.t.accent(), 235, 0.24f, 10);
                        e.sound(Sound.BLOCK_NOTE_BLOCK_BIT, 1.6, 1.6 - 0.15 * i);
                    }
                }
            }
            if (k == 37) {
                if (sign[0] != null && sign[0].isValid()) sign[0].text(Component.text(name + " was deleted.", TextColor.color(0xFF5C6C)).decoration(TextDecoration.BOLD, true));
                e.bang(up(e.at, 1), 1.5);
                e.sound(Sound.BLOCK_NOTE_BLOCK_BIT, 2, 0.5);
            }
        });
    }

    /** Ashborn: they burn down to a heap of ash, and something small and bright flies out of it. */
    private void ashes(End e) {
        Figure man = e.figure();
        BlockDisplay[] heap = {null};
        Prop[] bird = {null};
        e.body.burns();
        e.sound(Sound.ITEM_FIRECHARGE_USE, 1.6, 0.6);
        e.sound(Sound.BLOCK_FIRE_AMBIENT, 2, 0.7);
        e.a.go(62, k -> {
            if (k <= 20 && k % 2 == 0) {
                Location l = up(e.at, rnd().nextDouble(0.3, 1.7)).add(some(0.4), 0, some(0.4));
                d().spark(e.t, l, l.clone().add(some(0.5), 1.4, some(0.5)), k % 4 == 0 ? e.t.primary() : e.t.accent(), 235, 0.36f, 14);
            }
            if (k >= 10 && k <= 15) man.make(15 - k, Material.COAL_BLOCK, 1);
            if (k == 16) e.body.gone();
            if (k == 20) man.make(Material.GRAY_CONCRETE_POWDER);
            if (k == 24) {
                heap[0] = e.a.keep(d().block(up(e.at, 0.6), Material.GRAY_CONCRETE_POWDER.createBlockData(), Displays.blockTf(new Vector3f(0, -0.6f, 0), yaw(e.back), 0.2f, 0.05f, 0.2f), 0));
                d().animate(heap[0], Displays.blockTf(new Vector3f(0, -0.48f, 0), yaw(e.back + 0.4), 1.2f, 0.26f, 1.1f), 12, 1);
                e.sound(Sound.BLOCK_SAND_FALL, 1.6, 0.6);
            }
            if (k >= 24 && k <= 34 && k % 2 == 0) man.breaks((k - 24) / 2, 0.7, 4);
            if (k == 40) {
                e.bang(up(e.at, 0.6), 1.7);
                bird[0] = e.a.thing(Thing.PHOENIX, up(e.at, 0.4), 1.6, yaw(e.back)).grow(4);
                e.sound(Sound.ENTITY_BLAZE_SHOOT, 1.4, 1.5);
            }
            if (k > 40) {
                double u = (k - 40) / 22.0, w = u * 7;
                Location l = up(round(e.at, 1.2 + 1.6 * u, w), 0.6 + 9 * in(u)), next = up(round(e.at, 1.2 + 1.7 * u, w + 0.3), 0.8 + 9.6 * in(u));
                bird[0].to(l, 1).turn(along(way(l, next)), 1);
                if (k % 2 == 0) d().spark(e.t, l, up(l, -0.6), e.t.accent(), 230, 0.3f, 10);
            }
        });
    }

    /** Tengu: nothing happens. Then the blade goes back into its sheath, and they fall apart. */
    private void cutInHalf(End e) {
        Figure man = e.figure();
        Vector cut = e.side.clone().multiply(0.86).setY(0.5);
        d().beam(up(e.at, 1.1).subtract(cut.clone().multiply(5)), cut, 10, Color.WHITE, 255, 0.05f, 5);
        e.sound(Sound.ENTITY_PLAYER_ATTACK_SWEEP, 2, 1.6);
        e.a.go(50, k -> {
            if (k == 14) {
                // (click)
                e.sound(Sound.BLOCK_IRON_TRAPDOOR_CLOSE, 2, 1.7);
                man.make(Material.BLACK_CONCRETE);
                e.body.gone();
                d().beam(up(e.at, 1.1).subtract(cut.clone().multiply(7)), cut, 14, Color.WHITE, 255, 0.16f, 7);
                d().beam(up(e.at, 1.1).subtract(cut.clone().multiply(6)), cut, 12, e.t.primary(), 230, 0.4f, 9);
                d().over(d().crescent(up(e.at, 1.1), e.f, e.t, 5f, 0.5f), 9);
                e.sound(Sound.ENTITY_PLAYER_ATTACK_CRIT, 2, 0.6);
                for (int i = 0; i < 8; i++) e.a.fling(Thing.FEATHER, up(e.at, 1.2), 0.5, new Vector(some(0.24), 0.2 + rnd().nextDouble(0.24), some(0.24)), 0.012, 34);
            }
            if (k >= 16 && k <= 30) {
                // the upper half slides down along the cut
                double u = in((k - 15) / 15.0);
                Quaternionf lean = new Quaternionf().rotationZ((float) (0.9 * u));
                for (int i : new int[]{0, 1, 2, 3}) man.move(i, -0.85 * u, -0.55 * u - (i == 0 ? 0.35 * u : 0), 0, lean, 1, 1);
            }
            if (k == 31) {
                man.shatter(2);
                e.bang(up(e.at, 0.8), 1.8);
            }
        });
    }

    /** Drakon: the ground opens, and it has teeth. */
    private void dragonsMeal(End e) {
        double size = 6;
        Vector high = new Vector(0.02, 1, 0.02).add(e.f.clone().multiply(-0.12)).normalize();
        // (its mouth opens to the left and the right, so everybody sees who is in it)
        Quaternionf up = along(high).rotateZ((float) (Math.PI / 2 + 0.35));
        Location deep = up(e.at, -5.5), mouth = up(e.at, 0.1);
        Prop head = e.a.thing(Thing.DRAGON_HEAD, deep, size, new Quaternionf(up).rotateX(-0.75f)), jaw = e.a.thing(Thing.DRAGON_JAW, deep, size, new Quaternionf(up).rotateX(0.8f));
        e.a.keep(d().floor(up(e.at, 0.05), Displays.VOID_BLACK, 230, 5f, 0));
        d().cracks(up(e.at, 0.06), e.t, 6f, 46);
        e.body.shakes();
        e.sound(Sound.ENTITY_ENDER_DRAGON_GROWL, 1.8, 0.7);
        e.a.go(48, k -> {
            if (k == 4) {
                head.to(mouth, 4);
                jaw.to(mouth, 4);
                d().crater(e.at, 3, 34);
                d().debris(up(e.at, 0.2), 2.8, 16);
            }
            if (k == 13) {
                head.turn(up, 2).to(up(mouth, 1.2), 2);
                jaw.turn(up, 2).to(up(mouth, 1.2), 2);
            }
            if (k == 15) {
                e.body.gone();
                e.bang(up(e.at, 2), 2.3);
                e.sound(Sound.ENTITY_PHANTOM_BITE, 2, 0.5);
                e.sound(Sound.ENTITY_GENERIC_EAT, 2, 0.5);
            }
            if (k == 18 || k == 22) {
                head.turn(new Quaternionf(up).rotateX(-0.18f), 2);
                jaw.turn(new Quaternionf(up).rotateX(0.16f), 2);
                e.sound(Sound.ENTITY_GENERIC_EAT, 1.6, 0.6);
            }
            if (k == 20 || k == 24) {
                head.turn(up, 2);
                jaw.turn(up, 2);
            }
            if (k == 27) {
                for (int i = 0; i < 9; i++) d().spark(e.t, up(e.at, 3.4), up(e.at, 7 + i * 0.4).add(some(2), 0, some(2)), i % 2 == 0 ? e.t.primary() : e.t.accent(), 235, 0.6f, 16);
                for (int i = 0; i < 4; i++) d().smoke(up(e.at, 3.6 + i * 0.5).add(some(0.5), 0, some(0.5)), Color.fromRGB(0x4A4450), 1.6f, 20);
                e.sound(Sound.ENTITY_BLAZE_SHOOT, 1.6, 0.5);
            }
            if (k == 32) {
                head.to(deep, 10);
                jaw.to(deep, 10);
            }
        });
    }

    /** Reaper: one cut, and what falls down is only the body. */
    private void reaped(End e) {
        double size = 5.4;
        Location hand = e.by(1.2, -2.2, 2.4);
        Prop scythe = e.a.thing(Thing.SCYTHE, hand, size, axes(e.side, e.f.clone().multiply(-0.35).setY(0.95))).hold(-0.17f, 0.36f, 0).grow(5);
        Prop[] ghost = {null};
        Prop candle = e.a.thing(Thing.CANDLE, e.by(0, 1.5, 0.02), 1.1).hold(0, -0.5f, 0).grow(5);
        Location from = e.body.at().clone();
        e.sound(Sound.BLOCK_BELL_RESONATE, 1.8, 0.5);
        e.a.go(56, k -> {
            if (k == 9) {
                scythe.to(e.by(0.6, 2.4, 1), 4).turn(axes(e.side, e.f.clone().multiply(-0.35).add(e.side.clone().multiply(-0.9)).setY(0.5)), 4);
                e.sound(Sound.ENTITY_PLAYER_ATTACK_SWEEP, 2, 0.5);
            }
            if (k == 11) {
                d().over(d().crescent(up(e.at, 1.1), e.f.clone().multiply(-1), e.t, 5f, 0.15f), 9);
                e.body.hurt();
                e.bang(up(e.at, 1.1), 1.7);
                ghost[0] = e.a.standing(Thing.GHOST, up(e.at, 0.2), 1.9, yaw(e.back)).grow(3);
                e.sound(Sound.ENTITY_VEX_DEATH, 1.8, 0.6);
            }
            if (k == 13) e.body.pose(Pose.SLEEPING);
            if (k == 15) e.body.to(up(from, 0.12));
            if (k > 14 && k <= 38) {
                double u = (k - 14) / 24.0;
                ghost[0].to(e.by(0, 0.5 * Math.sin(k * 0.35), 0.4 + 3.2 * u), 1).turn(yaw(e.back + 0.4 * Math.sin(k * 0.3)), 1);
                if (k % 4 == 0) d().spark(e.t, ghost[0].at(), up(ghost[0].at(), -0.8), e.t.accent(), 210, 0.3f, 12);
            }
            if (k == 38) {
                // the candle goes out, and so do they
                candle.gone(4);
                ghost[0].gone(3);
                d().smoke(e.by(0, 1.5, 1.2), Color.fromRGB(0x6A6670), 0.9f, 18);
                e.sound(Sound.BLOCK_CANDLE_EXTINGUISH, 2, 0.6);
                e.sparks(up(e.at, 3.8), 10, 1.6);
            }
            if (k >= 40) {
                e.body.size(1 - 0.9 * (k - 39) / 16.0);
                if (k == 40) scythe.gone(8);
            }
        });
    }

    /** Medusa: they looked. */
    private void stone(End e) {
        Figure man = e.figure();
        Material[] rock = {Material.ANDESITE, Material.STONE, Material.STONE, Material.COBBLESTONE, Material.COBBLESTONE, Material.STONE};
        int[] order = {4, 5, 1, 2, 3, 0};
        for (int s = -1; s <= 1; s += 2) d().flash(e.by(-0.5, 0.18 * s, 1.75), e.t.accent(), 1.2f, 8);
        e.body.shakes();
        e.sound(Sound.ENTITY_SPIDER_HURT, 1.8, 0.5);
        e.a.go(58, k -> {
            if (k >= 3 && k <= 18 && k % 3 == 0) {
                int i = order[k / 3 - 1];
                man.make(i, rock[i], 2);
                e.sound(Sound.BLOCK_STONE_PLACE, 1.8, 0.6 + 0.05 * k);
                e.sound(Sound.BLOCK_GRINDSTONE_USE, 0.7, 0.6);
            }
            if (k == 20) e.body.gone();
            if (k == 28 || k == 33) {
                e.pieces(man.middle(k == 28 ? 2 : 1), Material.GRAVEL, 4, 0.9);
                e.sound(Sound.ENTITY_TURTLE_EGG_CRACK, 2, 0.6);
                man.move(HEAD, 0.03, 0, 0.02, new Quaternionf().rotationZ(k == 28 ? 0.09f : 0.22f), 1, 2);
            }
            if (k >= 38 && k <= 44) {
                // its head rolls first
                double u = (k - 37) / 7.0;
                man.move(HEAD, 0.75 * u, -1.36 * in(u), 0.35 * u, new Quaternionf().rotationZ((float) (-2.6 * u)).rotateX((float) (1.2 * u)), 1, 1);
            }
            if (k == 45) e.sound(Sound.BLOCK_STONE_BREAK, 2, 0.6);
            if (k == 48) {
                man.shatter(2.2);
                e.bang(up(e.at, 0.9), 2);
                e.sound(Sound.BLOCK_DEEPSLATE_BREAK, 2, 0.5);
            }
        });
    }

    /** Ares: a whole phalanx agrees about them. */
    private void pierced(End e) {
        int many = 8;
        // (none of them comes right out of the eyes of whoever killed them)
        double turn = Math.atan2(-e.f.getZ(), -e.f.getX()) + Math.PI / many;
        List<Prop> spears = new ArrayList<>();
        for (int i = 0; i < many; i++) {
            Location l = up(round(e.at, 3, turn + i * TAU / many), 1.3);
            spears.add(e.a.thing(Thing.SPEAR, l, 2.6, along(way(l, up(e.at, 1.2)))).grow(4));
        }
        Location from = e.body.at().clone();
        Prop[] shield = {null};
        e.sound(Sound.ENTITY_RAVAGER_ROAR, 1.2, 1.3);
        e.a.go(56, k -> {
            if (k == 5 || k == 8) e.sound(Sound.ITEM_SHIELD_BLOCK, 1.8, 0.7);
            if (k == 11) {
                for (int i = 0; i < many; i++) spears.get(i).to(up(round(e.at, 1, turn + i * TAU / many), 1.35), 2);
                e.sound(Sound.ITEM_TRIDENT_THROW, 2, 0.6);
            }
            if (k == 13) {
                e.body.hurt();
                e.bang(up(e.at, 1.2), 1.9);
                e.sound(Sound.ITEM_TRIDENT_HIT, 2, 0.6);
            }
            if (k >= 14 && k <= 26) {
                // they lift them up
                double u = out((k - 13) / 13.0) * 1.1;
                e.body.to(up(from, u));
                for (int i = 0; i < many; i++) {
                    Location l = up(round(e.at, 1.05, turn + i * TAU / many), 1.1 + u * 0.8);
                    spears.get(i).to(l, 1).turn(along(way(l, up(e.at, 1.5 + u))), 1);
                }
            }
            if (k == 32) {
                e.body.gone();
                for (Prop x : spears) x.gone(3);
                e.pieces(up(e.at, 1.9), Material.REDSTONE_BLOCK, 12, 2);
                e.pieces(up(e.at, 1.9), Material.GOLD_BLOCK, 6, 2.4);
                e.sparks(up(e.at, 2), 12, 2.4);
                shield[0] = e.a.thing(Thing.AEGIS, up(e.at, 9), 2.6, yaw(e.back).rotateX(-1.45f));
                shield[0].to(up(e.at, 0.3), 5);
            }
            if (k == 37) {
                e.sound(Sound.BLOCK_ANVIL_LAND, 1.8, 0.8);
                d().debris(up(e.at, 0.1), 1.6, 8);
                d().dust(e.at, 3, 10, 9);
            }
        });
    }

    /** Seraph: six wings open behind them, and they are light. */
    private void taken(End e) {
        Location from = e.body.at().clone();
        double most = e.room(3.6);
        List<Prop> wings = new ArrayList<>();
        for (int i = 0; i < 6; i++) wings.add(e.a.thing(Thing.LANCE, up(e.at, 1.3), 3.4));
        d().pillar(e.by(0.9, 0, 0), e.t.primary(), 110, 1.5f, 40f, 5, 44);
        d().pillar(e.by(0.9, 0, 0), Color.WHITE, 170, 0.5f, 40f, 5, 44);
        e.sound(Sound.BLOCK_BEACON_ACTIVATE, 1.6, 1.4);
        e.sound(Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1.8, 1);
        e.a.go(56, k -> {
            double high = most * out(Math.min(1, k / 34.0));
            if (k <= 36) {
                e.body.to(up(from, high));
                double open = Math.min(1, k / 10.0) * (1 + 0.12 * Math.sin(k * 0.5));
                for (int i = 0; i < 6; i++) {
                    int s = i % 2 == 0 ? 1 : -1;
                    double lean = (new double[]{0.75, 0.1, -0.55}[i / 2]) * open;
                    Vector v = e.side.clone().multiply(s * Math.cos(lean)).setY(Math.sin(lean));
                    wings.get(i).to(up(from, high + 1.35).add(e.f.clone().multiply(0.35)).add(v.clone().multiply(0.35 + 1.5 * open)), 1).turn(along(v), 1);
                }
            }
            if (k % 5 == 0 && k < 40) e.a.fling(Thing.FEATHER, up(from, high + 1.4).add(some(0.8), 0, some(0.8)), 0.45, new Vector(some(0.08), 0.1, some(0.08)), 0.01, 34);
            if (k == 37) {
                e.body.gone();
                for (Prop x : wings) x.gone(5);
                Location m = up(from, high + 1);
                e.sparks(m, 26, 3.4);
                e.pieces(m, Material.QUARTZ_BLOCK, 10, 2);
                e.bang(m, 1.6);
                d().pulse(m, Color.WHITE, 1f, 60f, 235, 10, 1, 13);
                e.sound(Sound.BLOCK_BEACON_POWER_SELECT, 1.8, 1.8);
            }
        });
    }

    /** Nightfall: two moons cross, and their own shadow swallows them. */
    private void intoTheShadow(End e) {
        Prop[] moon = {e.a.thing(Thing.SICKLE_MOON, e.by(0, 5, 1.4), 2.6, along(e.side.clone().multiply(-1))).grow(4), e.a.thing(Thing.SICKLE_MOON, e.by(0, -5, 1.4), 2.6, along(e.side)).grow(4)};
        List<TextDisplay> shadow = new ArrayList<>();
        Location from = e.body.at().clone();
        TextDisplay pool = e.a.keep(d().floor(up(e.at, 0.05), Displays.VOID_BLACK, 245, 4.4f, 0));
        if (pool != null) shadow.add(pool);
        e.sound(Sound.ENTITY_WARDEN_HEARTBEAT, 2, 0.6);
        e.a.go(52, k -> {
            if (k <= 14) for (int i = 0; i < 2; i++) {
                double u = in(k / 10.0), s = i == 0 ? 1 : -1;
                moon[i].to(e.by(0, s * (5 - 5 * u), 1.4 + 0.3 * s), 1).turn(along(e.side.clone().multiply(-s)).rotateZ((float) (k * 0.7 * s)), 1);
            }
            if (k == 10) {
                e.body.hurt();
                e.bang(up(e.at, 1.2), 1.8);
                d().over(d().crescent(up(e.at, 1.2), e.f.clone().multiply(-1), e.t, 4.4f, 0.7f), 9);
                d().over(d().crescent(up(e.at, 1.2), e.f.clone().multiply(-1), e.t, 4.4f, -0.7f), 9);
                e.sound(Sound.ENTITY_PLAYER_ATTACK_CRIT, 2, 0.5);
            }
            if (k == 15) for (Prop x : moon) x.gone(4);
            if (k >= 17 && k <= 36) {
                double u = in((k - 16) / 20.0);
                e.body.to(up(from, -2.2 * u).add(some(0.04), 0, some(0.04)));
                if (k % 3 == 0) {
                    Location l = round(e.at, rnd().nextDouble(0.4, 1.8), rnd().nextDouble(TAU));
                    d().spark(e.t, l, up(l, 1.6), k % 2 == 0 ? Displays.VOID_BLACK : e.t.primary(), 235, 0.32f, 12);
                }
                if (k % 6 == 0) e.sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1.8, 0.8);
            }
            if (k == 37) {
                e.body.gone();
                d().over(shadow, 5);
                d().pulse(up(e.at, 0.5), e.t.primary(), 1f, 40f, 230, 9, 1, 11);
                e.sparks(up(e.at, 0.4), 14, 2.2);
                e.sound(Sound.ENTITY_ENDERMAN_TELEPORT, 1.6, 0.5);
            }
        });
    }

    /** Graviton: everything around them is pulled up, and then it all wants to be in the same place as they are. */
    private void crushed(End e) {
        List<BlockDisplay> rocks = new ArrayList<>();
        List<double[]> way = new ArrayList<>();
        Location heart = up(e.at, 2.6), from = e.body.at().clone();
        for (int i = 0; i < 12; i++) {
            Location g = side(e.at, round(e.at, rnd().nextDouble(1.6, 3.6), i * TAU / 12));
            BlockData what = up(g, -0.3).getBlock().getBlockData();
            if (!what.getMaterial().isOccluding()) what = Material.STONE.createBlockData();
            float s = (float) rnd().nextDouble(0.3, 0.75);
            rocks.add(e.a.keep(d().block(up(g, 0.6), what, Displays.blockTf(new Vector3f(0, -0.6f, 0), yaw(i), s, s, s), 0)));
            way.add(new double[]{flatDistance(g, e.at), i * TAU / 12, s, rnd().nextDouble(0.6, 3.4)});
        }
        e.sound(Sound.BLOCK_BEACON_POWER_SELECT, 1.8, 0.5);
        TextDisplay[] dot = {null};
        e.a.go(54, k -> {
            if (k <= 30) {
                double u = k <= 18 ? out(k / 18.0) : 1, p = k <= 18 ? 0 : in((k - 18) / 12.0);
                e.body.turn(6 + 60 * p);
                e.body.size(1 - 0.92 * p);
                e.body.to(mix(up(from, 1.5 * u), up(heart, -0.08), p));
                if (k % 2 == 0) for (int i = 0; i < rocks.size(); i++) {
                    double[] w = way.get(i);
                    double r = w[0] * (1 - p) + 0.12, a = w[1] + k * 0.05 + p * 5, y = (w[3] * u) * (1 - p) + 2.6 * p, s = w[2] * (1 - 0.8 * p);
                    BlockDisplay x = rocks.get(i);
                    if (!x.isValid()) continue;
                    x.setInterpolationDelay(0);
                    x.setInterpolationDuration(2);
                    Location g = x.getLocation();
                    x.setTransformation(Displays.blockTf(new Vector3f((float) (e.at.getX() + Math.cos(a) * r - g.getX()), (float) (e.at.getY() + y - g.getY()), (float) (e.at.getZ() + Math.sin(a) * r - g.getZ())),
                            new Quaternionf().rotationXYZ(k * 0.05f + i, k * 0.07f, 0), (float) s, (float) s, (float) s));
                }
            }
            if (k == 19) e.sound(Sound.ENTITY_WARDEN_SONIC_CHARGE, 1.6, 1.3);
            if (k == 31) {
                e.body.gone();
                for (BlockDisplay x : rocks) d().remove(x);
                dot[0] = e.a.keep(d().roundOrb(heart, Displays.VOID_BLACK, 1.6f, 255, 0));
                d().shockwave(heart, e.t, 3, 0.1, 18, 5, 0.26f);
            }
            if (k == 38) {
                // (there was nothing to hear for a moment)
                if (dot[0] != null) d().remove(dot[0]);
                e.bang(up(e.at, 1.2), 2.6);
                d().pulse(heart, e.t.primary(), 1f, 90f, 240, 11, 1, 14);
                d().pulse(heart, e.t.accent(), 1f, 56f, 220, 9, 2, 12);
                e.pieces(heart, Material.OBSIDIAN, 14, 3.4);
                e.sound(Sound.ENTITY_GENERIC_EXPLODE, 1.8, 0.6);
            }
        });
    }

    /** Grimoire: their story is over, and somebody shuts the book. */
    private void theEnd(End e) {
        double size = 4.6;
        Quaternionf w = yaw(e.back);
        Location spine = up(e.at, 0.12);
        Prop left = e.a.thing(Thing.BOOK, spine, size, Arcane.leaf(e.back, 0, 0.04)).grow(5), right = e.a.thing(Thing.BOOK, spine, size, Arcane.leaf(e.back, 1, 0.04)).grow(5);
        List<Prop> pages = new ArrayList<>();
        for (int i = 0; i < 7; i++) pages.add(e.a.thing(Thing.PAGE, up(e.at, 0.3), 0.9, yaw(i)));
        e.sound(Sound.ITEM_BOOK_PAGE_TURN, 2, 0.6);
        e.a.go(58, k -> {
            if (k <= 18) {
                for (int i = 0; i < pages.size(); i++) {
                    double a = i * TAU / 7 + k * 0.32;
                    pages.get(i).to(up(round(e.at, 1.6 - 0.03 * k, a), 0.4 + 0.09 * k + 0.12 * (i % 3)), 1).turn(yaw(-a).rotateZ((float) (0.4 * Math.sin(k * 0.5 + i))), 1);
                }
                if (k % 4 == 0) e.sound(Sound.ITEM_BOOK_PAGE_TURN, 1.6, 0.8 + k * 0.04);
                left.turn(Arcane.leaf(e.back, 0, 0.04 + 0.012 * k), 1);
                right.turn(Arcane.leaf(e.back, 1, 0.04 + 0.012 * k), 1);
            }
            if (k == 19) {
                left.turn(Arcane.leaf(e.back, 0, 1.56), 2);
                right.turn(Arcane.leaf(e.back, 1, 1.56), 2);
            }
            if (k == 21) {
                e.body.gone();
                for (Prop x : pages) x.burst();
                e.bang(up(e.at, 1.3), 2);
                e.sound(Sound.BLOCK_IRON_DOOR_CLOSE, 2, 0.5);
                e.sound(Sound.ITEM_BOOK_PUT, 2, 0.5);
                Component c = Component.text(e.who.getName(), e.t.text()).decoration(TextDecoration.BOLD, true).append(Component.text(" — The End", TextColor.color(0xF2E9D8)).decoration(TextDecoration.BOLD, false));
                TextDisplay sign = e.a.keep(d().text(up(e.at, 3.1), c, 0.1f, Display.Billboard.CENTER, 0));
                d().animate(sign, new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(1.8f), new Quaternionf()), 6, 1);
                for (int i = 0; i < 4; i++) e.a.fling(Thing.PAGE, up(e.at, 1.6), 0.6, new Vector(some(0.2), 0.24, some(0.2)), 0.014, 30);
            }
            if (k == 46) {
                left.gone(8);
                right.gone(8);
            }
        });
    }

    /** Echo: they hear it once more, and once more, and once more. */
    private void shaken(End e) {
        Location from = e.body.at().clone();
        Figure man = e.figure();
        int[] beats = {5, 11, 16, 20};
        e.a.go(48, k -> {
            for (int b = 0; b < beats.length; b++) if (k == beats[b]) {
                e.body.hurt();
                d().pulse(up(e.at, 1), b % 2 == 0 ? e.t.primary() : e.t.accent(), 1f, 22f + 9 * b, 235, 9, 1, 11);
                d().shockwave(up(e.at, 0.3), e.t, 0.3, 2 + 0.8 * b, 14, 7, 0.24f);
                for (int i = 0; i < 2; i++) e.a.fling(Thing.NOTE, up(e.at, 1.2), 0.7, new Vector(some(0.3), 0.26, some(0.3)), 0.03, 22);
                e.sound(Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 2, 0.6 + 0.1 * b);
                e.sound(Sound.BLOCK_NOTE_BLOCK_PLING, 1.6, 0.7 + 0.25 * b);
            }
            if (k < 26) e.body.to(from.clone().add(some(0.02 + 0.008 * k), 0, some(0.02 + 0.008 * k)));
            if (k == 24) e.sound(Sound.ENTITY_WARDEN_SONIC_CHARGE, 1.8, 1.6);
            if (k == 26) {
                man.make(Material.SCULK);
                e.body.gone();
            }
            if (k > 26 && k < 32) for (int i = 0; i < 6; i++) man.move(i, some(0.14), some(0.08), some(0.14), new Quaternionf().rotationXYZ((float) some(0.2), (float) some(0.2), (float) some(0.2)), 1, 1);
            if (k == 32) {
                man.shatter(3);
                e.bang(up(e.at, 1), 2.2);
                for (int i = 0; i < 3; i++) d().pulse(up(e.at, 1), i == 1 ? e.t.accent() : e.t.primary(), 1f, 40f + 26 * i, 230, 10 + 2 * i, 1 + 2 * i, 16);
                e.sound(Sound.BLOCK_GLASS_BREAK, 2, 0.5);
                e.sound(Sound.ENTITY_WARDEN_SONIC_BOOM, 1.4, 1.2);
            }
        });
    }

    /** Alchemist: pure gold. It isn't very stable. */
    private void goldStatue(End e) {
        Figure man = e.figure();
        int[] order = {2, 3, 1, 0, 4, 5};
        Prop flask = e.a.thing(Thing.FLASK, up(c0(e), 1), 0.75);
        e.a.go(58, k -> {
            if (k <= 5) flask.to(mix(up(c0(e), 1), up(e.at, 1.2), k / 5.0).add(0, Math.sin(k * 0.62) * 0.8, 0), 1).turn(yaw(k).rotateX(k * 0.8f), 1);
            if (k == 6) {
                flask.burst();
                e.sound(Sound.ENTITY_SPLASH_POTION_BREAK, 2, 1);
                for (int i = 0; i < 5; i++) d().smoke(up(e.at, 1).add(some(0.5), some(0.5), some(0.5)), e.t.accent(), 1.2f, 14);
                e.body.shakes();
            }
            if (k >= 8 && k <= 18 && k % 2 == 0) {
                int i = order[(k - 8) / 2];
                man.make(i, i == HEAD || i == CHEST ? Material.GOLD_BLOCK : Material.RAW_GOLD_BLOCK, 2);
                d().sprite(man.middle(i).add(some(0.3), some(0.3), some(0.3)), Color.fromRGB(0xFFF1A8), 240, 0.5f, 8);
                e.sound(Sound.ITEM_ARMOR_EQUIP_GOLD, 1.8, 0.7 + 0.05 * k);
            }
            if (k == 19) e.body.gone();
            if (k == 26) {
                man.make(Material.GOLD_BLOCK);
                d().flash(up(e.at, 1.4), Color.fromRGB(0xFFF1A8), 2.2f, 8);
                e.sound(Sound.BLOCK_BELL_USE, 1.6, 1.6);
            }
            if (k >= 34 && k <= 42) {
                double u = in((k - 33) / 9.0) * 1.5;
                man.whole(0, 0, 0, new Quaternionf().rotationX((float) (-u)), 0.02, 1, 1);
            }
            if (k == 43) {
                man.shatter(2.4);
                e.pieces(up(e.at, 0.5), Material.GOLD_BLOCK, 12, 2.6);
                e.bang(up(e.at, 0.7), 1.9);
                e.sound(Sound.BLOCK_ANVIL_LAND, 1.4, 1.4);
                e.sound(Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.6, 0.6);
            }
        });
    }

    /** In front of whoever killed them (or not too far away on that side). */
    private static Location c0(End e) { return e.by(-Math.max(1.5, Math.min(6, flatDistance(e.c.player().getLocation(), e.at) - 2)), 0.6, 0); }

    /** Psion: a thought that is too big for them. */
    private void headache(End e) {
        Location from = e.body.at().clone();
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        if (skull.getItemMeta() instanceof SkullMeta m) {
            m.setPlayerProfile(e.who.getPlayerProfile());
            skull.setItemMeta(m);
        }
        ItemDisplay[] head = {null};
        Quaternionf look = yaw(angle(e.body.at().getDirection().setY(0)) + Math.PI);
        Prop thought = e.a.thing(Thing.THOUGHT, up(e.at, 3.6), 1.1).grow(4);
        e.body.shakes();
        e.sound(Sound.ENTITY_ILLUSIONER_PREPARE_BLINDNESS, 1.6, 0.7);
        e.a.go(54, k -> {
            double high = 1.2 * out(Math.min(1, k / 12.0));
            if (k <= 30) e.body.to(up(from, high + 0.08 * Math.sin(k * 0.4)));
            if (k == 8) head[0] = e.a.keep(d().item(up(from, high + 1.65), skull, new Transformation(new Vector3f(), look, new Vector3f(1.06f), new Quaternionf()), 0));
            if (k >= 10 && k <= 30) {
                double u = (k - 10) / 20.0, s = 1.1 + 3.3 * in(u) + 0.25 * Math.sin(k * 1.3) * u;
                if (head[0] != null && head[0].isValid()) {
                    head[0].setTeleportDuration(1);
                    head[0].teleport(up(from, high + 1.5 + 0.14 * s));
                    head[0].setInterpolationDelay(0);
                    head[0].setInterpolationDuration(1);
                    head[0].setTransformation(new Transformation(new Vector3f(), new Quaternionf(look).rotateZ((float) (some(0.1) * u)), new Vector3f((float) s), new Quaternionf()));
                }
                thought.to(up(from, high + 2.5 + 0.34 * s), 1).size(1.1 + u, 1);
                if (k % 5 == 0) {
                    d().shockwave(up(from, high + 1.7), e.t, 2.4, 0.4, 12, 5, 0.22f);
                    e.sound(Sound.ENTITY_PUFFER_FISH_BLOW_UP, 1.4, 0.7 + u);
                }
            }
            if (k == 31) {
                if (head[0] != null) d().remove(head[0]);
                thought.burst();
                Location m = up(from, high + 1.9);
                e.body.gone();
                e.pieces(m, Material.PINK_CONCRETE, 14, 2.6);
                e.pieces(m, Material.MAGENTA_CONCRETE, 8, 3);
                e.sparks(m, 16, 3);
                e.bang(m, 2);
                e.sound(Sound.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, 2, 0.8);
                e.sound(Sound.BLOCK_SLIME_BLOCK_BREAK, 2, 0.8);
            }
        });
    }

    /** Pharaoh: a pyramid of their own. */
    private void entombed(End e) {
        List<Prop> stones = new ArrayList<>();
        double[] wide = {3.6, 2.7, 1.8}, high = {0, 0.95, 1.9};
        for (int i = 0; i < 3; i++) stones.add(e.a.standing(Thing.SANDSTONE, up(e.at, -4.2 + high[i]), 1, yaw(e.back)).stretch(wide[i], 0.96, wide[i], 0));
        Prop top = e.a.standing(Thing.CAPSTONE, up(e.at, 12), 1.5, yaw(e.back));
        e.sound(Sound.BLOCK_PISTON_EXTEND, 1.8, 0.5);
        e.a.go(62, k -> {
            for (int i = 0; i < 3; i++) if (k == 2 + 4 * i) {
                stones.get(i).to(up(e.at, high[i]), 5);
                e.sound(Sound.BLOCK_STONE_PLACE, 2, 0.5);
            }
            if (k == 7) {
                d().debris(up(e.at, 0.1), 1.8, 10);
                d().dust(e.at, 4, 14, 12);
            }
            if (k == 12) e.body.gone();
            if (k == 14) top.to(up(e.at, 2.84), 4);
            if (k == 18) {
                e.bang(up(e.at, 2.4), 1.8);
                d().crater(e.at, 2.9, 30);
                e.sound(Sound.BLOCK_ANVIL_LAND, 1.8, 0.6);
            }
            if (k == 22) {
                d().pillar(up(e.at, 3.2), e.t.primary(), 200, 0.9f, 40f, 4, 22);
                d().pillar(up(e.at, 3.2), Color.WHITE, 230, 0.35f, 40f, 4, 22);
                e.sound(Sound.BLOCK_BEACON_ACTIVATE, 1.8, 0.8);
            }
            if (k >= 40) {
                // the desert takes it back
                double u = in((k - 39) / 20.0) * 4.6;
                for (int i = 0; i < 3; i++) stones.get(i).to(up(e.at, high[i] - u), 1);
                top.to(up(e.at, 2.84 - u), 1);
                if (k % 4 == 0) {
                    e.pieces(round(e.at, 1.7, k).add(0, 0.3, 0), Material.SAND, 3, 0.9);
                    e.sound(Sound.BLOCK_SAND_BREAK, 1.6, 0.6);
                }
            }
        });
    }

    /** Wraith: their ghost comes out to see what happened, and three others come to take it along. */
    private void soulless(End e) {
        Location from = e.body.at().clone();
        Prop soul = e.a.standing(Thing.GHOST, up(e.at, 0.1), 1.9, yaw(e.back)).grow(6);
        List<Prop> others = new ArrayList<>();
        Prop light = e.a.standing(Thing.LANTERN, e.by(0.4, 1.6, 0.02), 1, yaw(e.back)).grow(5);
        e.sound(Sound.ENTITY_VEX_CHARGE, 1.8, 0.5);
        e.a.go(58, k -> {
            if (k == 3) e.body.pose(Pose.SLEEPING);
            if (k == 5) e.body.to(up(from, 0.12));
            if (k <= 20) soul.to(up(e.at, 0.1 + 1.5 * out(k / 20.0)), 1).turn(yaw(e.back + 0.5 * Math.sin(k * 0.35)), 1);
            if (k == 14) {
                for (int i = 0; i < 3; i++) others.add(e.a.standing(Thing.GHOST, up(round(e.at, 3.4, i * TAU / 3), -2), 2.3, yaw(0)));
                e.sound(Sound.ENTITY_WARDEN_LISTENING_ANGRY, 1.6, 1.4);
            }
            if (k > 14 && k <= 30) for (int i = 0; i < 3; i++) {
                double u = out((k - 14) / 16.0), a = i * TAU / 3 + k * 0.12;
                Location l = up(round(e.at, 3.4 - 2.3 * u, a), -2 + 3.2 * u);
                others.get(i).to(l, 1).turn(yaw(way(l, up(e.at, 1.2)).setY(0)), 1);
            }
            if (k == 30) {
                e.bang(up(e.at, 1.6), 1.7);
                e.sound(Sound.ENTITY_GHAST_SCREAM, 1.4, 0.6);
            }
            if (k > 30 && k <= 46) {
                double u = in((k - 30) / 16.0) * 5;
                soul.to(up(e.at, 1.6 - u).add(some(0.1), 0, some(0.1)), 1);
                for (int i = 0; i < 3; i++) others.get(i).to(up(round(e.at, 1.1, i * TAU / 3 + k * 0.12), 1.2 - u), 1);
                e.body.size(1 - 0.9 * (k - 30) / 16.0);
            }
            if (k == 47) {
                e.body.gone();
                light.gone(5);
                d().smoke(e.by(0.4, 1.6, 0.8), e.t.accent(), 0.9f, 16);
                e.sound(Sound.BLOCK_CANDLE_EXTINGUISH, 2, 0.7);
            }
        });
    }

    /** Vampire: a coffin that fits, and it isn't empty. */
    private void coffin(End e) {
        double size = 3;
        Quaternionf turn = yaw(e.back);
        Vector front = e.f.clone().multiply(-1), side = new Vector(Math.cos(e.back), 0, -Math.sin(e.back));
        Location home = e.by(0.5, 0, 0), hinge = home.clone().add(side.clone().multiply(-0.27 * size)).add(front.clone().multiply(0.2 * size)), from = e.body.at().clone();
        Prop box = e.a.standing(Thing.COFFIN, up(home, -size), size, turn);
        Prop lid = e.a.thing(Thing.COFFIN_LID, up(hinge, -size), size, new Quaternionf(turn).rotateY(-2.1f)).hold(-0.27f, -0.5f, -0.03f);
        box.to(home, 6);
        lid.to(hinge, 6);
        d().debris(up(home, 0.1), 1.6, 8);
        e.sound(Sound.BLOCK_PISTON_EXTEND, 1.4, 0.5);
        List<Prop> bats = new ArrayList<>();
        e.a.go(58, k -> {
            if (k >= 7 && k <= 11) {
                e.body.turn((float) (Math.toDegrees(-e.back) - e.body.yaw()) / 2);
                e.body.to(mix(from, up(home, 0.15), (k - 6) / 5.0));
            }
            if (k == 12) {
                lid.turn(turn, 3);
                e.sound(Sound.BLOCK_WOODEN_DOOR_CLOSE, 2, 0.5);
            }
            if (k == 15) {
                e.body.gone();
                e.sound(Sound.BLOCK_CHEST_LOCKED, 1.8, 0.5);
                d().shockwave(up(home, 1), e.t, 0.6, 2.2, 10, 6, 0.22f);
            }
            if (k > 16 && k < 32) {
                if (k % 4 == 0) {
                    box.turn(new Quaternionf(turn).rotateZ((float) some(0.09)), 2);
                    lid.turn(new Quaternionf(turn).rotateZ((float) some(0.05)), 2);
                    e.sound(Sound.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR, 0.9, 0.6);
                }
                // whoever killed them has a drink
                Location drink = up(e.c.player().getLocation(), 1.1);
                if (k % 2 == 0 && drink.getWorld() == home.getWorld() && drink.distanceSquared(home) < 900) d().spark(up(home, 1.3), drink, k % 4 == 0 ? Color.fromRGB(0xC40024) : e.t.primary(), 235, 0.3f, 9);
            }
            if (k == 32) {
                box.burst();
                lid.burst();
                e.pieces(up(home, 1.2), Material.DARK_OAK_PLANKS, 14, 2.4);
                e.bang(up(home, 1.2), 1.8);
                for (int i = 0; i < 9; i++) bats.add(e.a.thing(Thing.BAT, up(home, 1 + i * 0.12), 1 + 0.2 * (i % 3), yaw(i)));
                e.sound(Sound.ENTITY_BAT_TAKEOFF, 2, 0.7);
                e.sound(Sound.ENTITY_BAT_DEATH, 1.6, 0.6);
            }
            if (k > 32) for (int i = 0; i < bats.size(); i++) {
                double u = (k - 32) / 25.0, a = i * TAU / 9 + k * (0.1 + 0.02 * (i % 3));
                Location l = up(round(home, 0.6 + 5 * u, a), 1.2 + (4 + i % 4) * u + 0.3 * Math.sin(k * 0.9 + i));
                bats.get(i).to(l, 1).turn(yaw(new Vector(-Math.sin(a), 0, Math.cos(a))).rotateX((float) (0.4 * Math.sin(k * 1.4 + i))), 1);
            }
        });
    }

    /** Geode: crystal grows over them. It breaks beautifully. */
    private void crystal(End e) {
        List<Prop> ring = new ArrayList<>();
        for (int i = 0; i < 7; i++) ring.add(e.a.standing(Thing.CRYSTALS, up(round(e.at, 1.5, i * TAU / 7), -2.4), 1.9, yaw(i * 1.9).rotateX(0.2f)));
        Figure man = e.figure();
        e.sound(Sound.BLOCK_AMETHYST_CLUSTER_PLACE, 2, 0.6);
        e.a.go(54, k -> {
            if (k >= 2 && k <= 14 && k % 2 == 0) {
                int i = k / 2 - 1;
                ring.get(i).to(up(round(e.at, 1.5, i * TAU / 7), -0.15), 3);
                e.sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 2, 0.6 + 0.08 * k);
                d().debris(up(round(e.at, 1.5, i * TAU / 7), 0.1), 0.8, 2);
            }
            if (k >= 10 && k <= 20 && k % 2 == 0) man.make(new int[]{4, 5, 1, 2, 3, 0}[(k - 10) / 2], k % 4 == 0 ? Material.AMETHYST_BLOCK : Material.PURPUR_BLOCK, 2);
            if (k == 21) e.body.gone();
            if (k == 26) {
                d().flash(up(e.at, 1.2), Color.WHITE, 2.6f, 8);
                for (int i = 0; i < 7; i++) {
                    Vector v = new Vector(Math.cos(i * TAU / 7), 0.45, Math.sin(i * TAU / 7));
                    d().beam(up(e.at, 1.1), v, 5, Color.fromRGB(java.awt.Color.HSBtoRGB(i / 7f, 0.55f, 1f) & 0xFFFFFF), 210, 0.12f, 12);
                }
                e.sound(Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 2, 1.4);
            }
            if (k == 38) {
                man.shatter(3);
                for (Prop x : ring) x.burst();
                for (int i = 0; i < 9; i++) e.a.fling(Thing.SHARD, up(e.at, 1), 0.7, new Vector(some(0.4), 0.3 + rnd().nextDouble(0.3), some(0.4)), 0.05, 24);
                e.pieces(up(e.at, 1), Material.AMETHYST_BLOCK, 12, 3);
                e.bang(up(e.at, 1), 2.1);
                e.sound(Sound.BLOCK_AMETHYST_CLUSTER_BREAK, 2, 0.6);
                e.sound(Sound.BLOCK_GLASS_BREAK, 2, 0.8);
            }
        });
    }

    /** Miasma: a toad was hungry. */
    private void toadsMeal(End e) {
        double size = 3;
        Location seat = e.beside(1.2, e.roomy(1, 3.8), 3.8), from = e.body.at().clone();
        Quaternionf look = yaw(way(seat, e.at).setY(0));
        Prop toad = e.a.standing(Thing.TOAD, up(seat, 14), size, look);
        Ray tongue = e.a.ray(up(seat, 1), Color.fromRGB(0xE8527A), 255);
        toad.to(seat, 7);
        e.a.go(58, k -> {
            Location mouth = up(seat, 1.35).add(way(seat, e.at).setY(0).multiply(1.2));
            if (k == 7) {
                toad.stretch(size * 1.3, size * 0.7, size * 1.3, 2);
                d().debris(up(seat, 0.1), 1.8, 10);
                d().crater(seat, 2, 30);
                d().dust(seat, 4, 12, 10);
                e.sound(seat, Sound.ENTITY_FROG_STEP, 2, 0.5);
                e.sound(seat, Sound.ENTITY_SLIME_JUMP, 2, 0.5);
            }
            if (k == 9) toad.stretch(size, size, size, 3);
            if (k >= 13 && k <= 15) tongue.between(mouth, mix(mouth, up(from, 1), (k - 12) / 3.0), 0.34, 1);
            if (k == 13) e.sound(seat, Sound.ENTITY_FROG_TONGUE, 2, 0.6);
            if (k == 15) e.body.hurt();
            if (k >= 17 && k <= 21) {
                double u = (k - 16) / 5.0;
                e.body.size(1 - 0.7 * u);
                e.body.to(mix(from, up(mouth, -0.5), u));
                tongue.between(mouth, up(mix(from, up(mouth, -0.5), u), 0.8), 0.34, 1);
            }
            if (k == 22) {
                e.body.gone();
                tongue.aim(mouth, new Vector(0, 1, 0), 0.1, 0.01, 1);
                toad.stretch(size * 1.45, size * 1.25, size * 1.45, 4);
                e.sound(seat, Sound.ENTITY_FROG_EAT, 2, 0.5);
                e.sound(seat, Sound.ENTITY_GENERIC_EAT, 2, 0.5);
            }
            if (k == 27 || k == 33) toad.stretch(size * 1.25, size * 1.45, size * 1.25, 3);
            if (k == 30) toad.stretch(size * 1.45, size * 1.2, size * 1.45, 3);
            if (k == 38) {
                toad.stretch(size, size, size, 3);
                e.sound(seat, Sound.ENTITY_PLAYER_BURP, 2, 0.5);
                for (int i = 0; i < 9; i++) d().smoke(mouth.clone().add(some(0.6), 0.2 * i, some(0.6)), i % 2 == 0 ? e.t.primary() : e.t.accent(), 1.7f, 24);
                e.sparks(up(mouth, 0.6), 12, 1.8);
                e.bang(up(e.at, 0.6), 1.4);
            }
            if (k == 47) {
                toad.to(up(seat, 26), 9);
                d().dust(seat, 3, 9, 9);
                e.sound(seat, Sound.ENTITY_SLIME_JUMP, 2, 0.6);
            }
        });
    }

    /** Volt: for a moment everybody sees their bones. */
    private void electrocuted(End e) {
        Location from = e.body.at().clone();
        Figure bones = e.figure();
        double[] thin = {1, 0.55, 0.6, 0.6, 0.6, 0.6};
        e.a.go(52, k -> {
            if (k <= 26) {
                // light and dark by turns: the body, and what is in it
                if (k % 8 == 4) {
                    e.body.seen(false);
                    for (int i = 0; i < 6; i++) {
                        if (k == 4) bones.glow().make(i, Material.BONE_BLOCK, thin[i], 1);
                        else bones.move(i, some(0.06), some(0.06), some(0.06), new Quaternionf().rotationZ((float) some(0.25)), thin[i], 1);
                    }
                }
                if (k % 8 == 0) {
                    e.body.seen(true);
                    for (int i = 0; i < 6; i++) bones.move(i, 0, 0, 0, new Quaternionf(), 0.02, 1);
                }
                e.body.to(from.clone().add(some(0.12), 0, some(0.12)));
                if (k % 3 == 1) {
                    Location g = up(round(e.at, 1.8, rnd().nextDouble(TAU)), 0.1);
                    Fx.bolt(up(e.at, rnd().nextDouble(0.4, 1.8)), g, k % 2 == 0 ? e.t.primary() : e.t.accent(), 0.9f, 0.45);
                    e.sound(Sound.ENTITY_BEE_STING, 1.2, 0.5);
                    d().shine(up(e.at, 1.5), 15, 3);
                }
            }
            if (k == 27) {
                e.body.gone();
                for (int i = 0; i < 6; i++) {
                    bones.make(i, Material.COAL_BLOCK, 1);
                    bones.move(i, 0, 0, 0, new Quaternionf(), 1, 1);
                }
                d().strike(e.at, e.t.primary(), e.t.accent(), 0.7f, 26, 9);
                e.bang(up(e.at, 1), 2);
                e.sound(Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.8, 1.2);
            }
            if (k > 28 && k < 40 && k % 3 == 0) d().smoke(up(e.at, 1.9).add(some(0.2), 0, some(0.2)), Color.fromRGB(0x55525C), 0.9f, 18);
            if (k == 41) {
                bones.shatter(1.2);
                d().dust(e.at, 2.4, 9, 9);
                e.sound(Sound.BLOCK_SAND_BREAK, 2, 0.6);
            }
        });
    }

    /** Ferrum: everything made of iron comes flying, and in the end they are a cube. */
    private void scrapped(End e) {
        List<Prop> junk = new ArrayList<>();
        List<Location> start = new ArrayList<>();
        for (int i = 0; i < 14; i++) {
            Location l = e.clear(up(round(e.at, rnd().nextDouble(3.6, 5.6), i * TAU / 14), rnd().nextDouble(-0.5, 2.6)));
            start.add(l);
            junk.add(e.a.thing(i % 3 == 0 ? Thing.GEAR : Thing.SCRAP, l, 0.9 + 0.2 * (i % 3), yaw(i).rotateX(1.2f)).grow(3));
        }
        BlockDisplay[] cube = {null};
        Location from = e.body.at().clone();
        e.sound(Sound.BLOCK_BEACON_ACTIVATE, 1.6, 0.5);
        e.a.go(58, k -> {
            if (k <= 24) for (int i = 0; i < junk.size(); i++) {
                double u = in(Math.max(0, Math.min(1, (k - 1 - 0.7 * i) / 9.0)));
                Location goal = up(round(e.at, 0.42, i * 2.4), 0.3 + (i % 5) * 0.38);
                junk.get(i).to(mix(start.get(i), goal, u), 1).turn(yaw(i + k * 0.5 * (1 - u)).rotateX((float) (1.2 + k * 0.4 * (1 - u))), 1);
                if (Math.round(1 + 0.7 * i) + 9 == k) {
                    e.sound(Sound.ENTITY_IRON_GOLEM_HURT, 1.4, 0.8 + 0.05 * i);
                    if (i % 4 == 0) e.body.hurt();
                }
            }
            if (k >= 22 && k <= 27) {
                double u = (k - 21) / 6.0;
                e.body.size(1 - 0.6 * u);
                e.body.to(up(from, 0.3 * u));
                for (int i = 0; i < junk.size(); i++) junk.get(i).to(up(round(e.at, 0.42 - 0.3 * u, i * 2.4), 0.4 + (i % 5) * 0.38 * (1 - 0.6 * u)), 1);
            }
            if (k == 28) {
                e.body.gone();
                for (Prop x : junk) x.burst();
                cube[0] = e.a.keep(d().block(up(e.at, 1.6), Material.IRON_BLOCK.createBlockData(), Displays.blockTf(new Vector3f(0, 0.1f, 0), yaw(e.back + 0.3), 1.05f, 1.05f, 1.05f), 0));
                d().animate(cube[0], Displays.blockTf(new Vector3f(0, -1.08f, 0), yaw(e.back + 0.5), 1.05f, 1.05f, 1.05f), 4, 2);
                d().flash(up(e.at, 1.5), Color.WHITE, 2.4f, 6);
                e.sound(Sound.BLOCK_PISTON_EXTEND, 2, 0.5);
                e.sound(Sound.ENTITY_IRON_GOLEM_DEATH, 1.6, 0.8);
            }
            if (k == 34) {
                e.bang(up(e.at, 0.6), 2);
                e.sound(Sound.BLOCK_ANVIL_LAND, 2, 0.6);
            }
        });
    }

    /** Canvas: a masterpiece. The artist wasn't happy with it. */
    private void painted(End e) {
        Material[] paint = {Material.YELLOW_CONCRETE, Material.RED_CONCRETE, Material.LIGHT_BLUE_CONCRETE, Material.LIME_CONCRETE, Material.MAGENTA_CONCRETE, Material.ORANGE_CONCRETE};
        Color[] ink = {Color.fromRGB(0xFFD93B), Color.fromRGB(0xFF3B4A), Color.fromRGB(0x3BB8FF), Color.fromRGB(0x7CF23B), Color.fromRGB(0xE23BFF), Color.fromRGB(0xFF963B)};
        Figure man = e.figure();
        Prop brush = e.a.standing(Thing.BRUSH, e.by(-0.8, 0, 0.6), 3.4, yaw(e.back)).grow(4);
        e.a.go(56, k -> {
            if (k >= 5 && k <= 25) {
                double u = (k - 5) / 20.0;
                brush.to(e.by(-0.75, 0.9 * Math.sin(k * 0.8), 1.5 - 1.4 * u), 1).turn(yaw(e.back).rotateZ((float) (0.55 * Math.cos(k * 0.8))), 1);
                if (k % 4 == 1) e.sound(Sound.ITEM_BRUSH_BRUSHING_GENERIC, 2, 0.7);
            }
            if (k >= 8 && k <= 23 && (k - 8) % 3 == 0) {
                int i = new int[]{0, 2, 1, 3, 4, 5}[(k - 8) / 3];
                man.make(i, paint[i], 2);
                Location l = man.middle(i);
                for (int n = 0; n < 3; n++) d().spark(l, l.clone().add(some(0.9), some(0.6), some(0.9)), ink[i], 240, 0.26f, 9);
                e.sound(Sound.ENTITY_SLIME_SQUISH, 1.6, 1.3);
            }
            if (k == 24) e.body.gone();
            if (k == 28) brush.gone(5);
            if (k == 36) {
                man.shatter(2.8);
                e.bang(up(e.at, 1), 1.8);
                for (int i = 0; i < 7; i++) d().floor(up(round(e.at, rnd().nextDouble(0.3, 2.6), i * TAU / 7), 0.05 + 0.004 * i), ink[i % 6], 235, (float) rnd().nextDouble(1, 2.2), 40);
                for (int i = 0; i < 6; i++) e.pieces(up(e.at, 1), paint[i], 3, 2.8);
                e.sound(Sound.ENTITY_SPLASH_POTION_BREAK, 2, 0.7);
                e.sound(Sound.ENTITY_SLIME_DEATH, 2, 0.7);
            }
        });
    }

    /** Ember: a small volcano, right under their feet. */
    private void erupted(End e) {
        double size = 3.2;
        Prop hill = e.a.standing(Thing.VOLCANO, up(e.at, -size), size, yaw(e.back));
        Location from = e.body.at().clone();
        d().cracks(up(e.at, 0.05), e.t, 5f, 46);
        e.sound(Sound.BLOCK_LAVA_AMBIENT, 2, 0.6);
        e.sound(Sound.ENTITY_RAVAGER_STEP, 2, 0.5);
        e.a.go(54, k -> {
            if (k <= 10) {
                double u = out(k / 10.0);
                hill.to(up(e.at, -size + size * 0.94 * u), 1).turn(yaw(e.back + some(0.05)), 1);
                e.body.to(up(from, size * 0.72 * u));
                if (k == 4) {
                    d().crater(e.at, 2.4, 40);
                    d().debris(up(e.at, 0.1), 1.8, 10);
                }
            }
            if (k == 15) {
                e.body.burns();
                e.bang(up(e.at, size * 0.8), 2);
                d().strike(up(e.at, 2), e.t.primary(), e.t.accent(), 0.9f, 16, 7);
                e.sound(Sound.ENTITY_GENERIC_EXPLODE, 2, 0.6);
                e.sound(Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.8, 0.6);
            }
            if (k > 15 && k <= 27) {
                double u = out((k - 15) / 12.0);
                e.body.turn(46);
                e.body.to(up(from, size * 0.72 + 13 * u));
                d().spark(e.t, e.body.at(), up(e.body.at(), -1.6), k % 2 == 0 ? e.t.primary() : e.t.accent(), 235, 0.6f, 12);
            }
            if (k >= 16 && k <= 36 && k % 4 == 0) e.a.fling(Thing.COAL, up(e.at, size * 0.85), 0.5, new Vector(some(0.3), 0.45 + rnd().nextDouble(0.25), some(0.3)), 0.05, 26);
            if (k == 28) {
                Location m = up(e.body.at(), 1);
                e.body.gone();
                e.sparks(m, 34, 5);
                d().flash(m, Color.WHITE, 5f, 8);
                d().pulse(m, e.t.primary(), 1f, 70f, 235, 11, 1, 14);
                e.sound(m, Sound.ENTITY_FIREWORK_ROCKET_LARGE_BLAST_FAR, 3, 0.8);
                e.sound(m, Sound.ENTITY_FIREWORK_ROCKET_TWINKLE_FAR, 3, 1);
            }
            if (k == 42) hill.to(up(e.at, -size * 1.1), 9);
        });
    }

    /** Glacier: frozen through. Then a snowball comes along. */
    private void shattered(End e) {
        Figure man = e.figure();
        List<Prop> spikes = new ArrayList<>();
        for (int i = 0; i < 6; i++) spikes.add(e.a.standing(Thing.ICICLES, up(round(e.at, 1.3, i * TAU / 6 + 0.5), -1.9), 1.6, yaw(i * 1.7).rotateX((float) some(0.2))));
        e.body.shakes();
        e.sound(Sound.ENTITY_PLAYER_HURT_FREEZE, 2, 0.6);
        Prop[] ball = {null};
        Location far = e.by(0.4, 9, 0.9), near = e.by(0, 0.6, 0.9);
        e.a.go(54, k -> {
            if (k == 2) for (Prop x : spikes) x.to(up(x.at(), 1.8), 4);
            if (k >= 4 && k <= 14 && k % 2 == 0) {
                int i = new int[]{4, 5, 1, 2, 3, 0}[(k - 4) / 2];
                man.make(i, i == HEAD ? Material.BLUE_ICE : Material.PACKED_ICE, 2);
                e.sound(Sound.BLOCK_GLASS_PLACE, 2, 0.7 + 0.06 * k);
                d().sprite(man.middle(i), Color.WHITE, 230, 0.4f, 8);
            }
            if (k == 15) e.body.gone();
            if (k == 20) {
                ball[0] = e.a.thing(Thing.SNOWBALL, far, 1.9).grow(2);
                e.sound(Sound.BLOCK_SNOW_BREAK, 2, 0.5);
            }
            if (k > 20 && k <= 30) {
                double u = (k - 20) / 10.0;
                ball[0].to(mix(far, near, u), 1).turn(new Quaternionf().rotationAxis((float) (-k * 0.8), (float) e.f.getX(), 0f, (float) e.f.getZ()), 1);
                d().smoke(up(ground(mix(far, near, u), 3), 0.2), Color.WHITE, 0.7f, 9);
            }
            if (k == 31) {
                ball[0].burst();
                man.shatter(3.2);
                for (Prop x : spikes) x.burst();
                e.pieces(up(e.at, 1), Material.PACKED_ICE, 12, 3);
                e.pieces(up(e.at, 1), Material.SNOW_BLOCK, 10, 2.4);
                e.bang(up(e.at, 1), 2.2);
                e.sound(Sound.BLOCK_GLASS_BREAK, 2, 0.6);
                e.sound(Sound.BLOCK_GLASS_BREAK, 2, 1.1);
            }
        });
    }

    /** Tremor: the ground claps its hands. */
    private void squeezed(End e) {
        BlockData rock = up(e.at, -0.4).getBlock().getBlockData();
        if (!rock.getMaterial().isOccluding()) rock = Material.STONE.createBlockData();
        List<BlockDisplay> hand = new ArrayList<>();
        BlockData deep = Material.STONE.createBlockData();
        for (int s = -1; s <= 1; s += 2) for (int x = -1; x <= 1; x++) for (int y = 0; y < 3; y++) hand.add(e.a.keep(d().block(up(e.at, 1.2), y == 2 ? rock : deep, wall(e, s, x, y, 2.3, -3.4), 0)));
        e.sound(Sound.ENTITY_WARDEN_DIG, 1.6, 0.6);
        d().cracks(up(e.at, 0.05), e.t, 5f, 46);
        e.a.go(54, k -> {
            if (k == 2) move(e, hand, 2.3, 0, 7);
            if (k == 6) {
                d().debris(e.by(0, 2.2, 0.1), 1.6, 7);
                d().debris(e.by(0, -2.2, 0.1), 1.6, 7);
                e.sound(Sound.BLOCK_DEEPSLATE_BREAK, 2, 0.5);
            }
            if (k == 14) move(e, hand, 0.48, 0, 3);
            if (k == 17) {
                e.body.gone();
                e.bang(up(e.at, 1), 2.7);
                d().dust(e.at, 6, 18, 13);
                e.sound(Sound.ENTITY_GENERIC_EXPLODE, 1.8, 0.6);
                e.sound(Sound.BLOCK_ANVIL_LAND, 1.8, 0.5);
            }
            if (k == 22 || k == 26) {
                for (BlockDisplay x : hand) if (x.isValid()) x.teleport(x.getLocation().add(some(0.06), 0, some(0.06)));
                e.sound(Sound.BLOCK_GRINDSTONE_USE, 1.8, 0.5);
            }
            if (k == 32) move(e, hand, 1, -3.6, 14);
        });
    }

    /** One block of one of the two hands: which hand, which block of it, how far it is from the middle, and how high. */
    private static Transformation wall(End e, int s, int x, int y, double far, double high) {
        Vector v = e.side.clone().multiply(s * (far + 0.5)).add(e.f.clone().multiply(x));
        return Displays.blockTf(new Vector3f((float) v.getX(), (float) (y + 0.5 + high - 1.2), (float) v.getZ()), yaw(e.back).rotateZ((float) (s * -0.06)), 1.02f, 1.02f, 1.02f);
    }

    private void move(End e, List<BlockDisplay> hand, double far, double high, int ticks) {
        int n = 0;
        for (int s = -1; s <= 1; s += 2) for (int x = -1; x <= 1; x++) for (int y = 0; y < 3; y++) d().animate(hand.get(n++), wall(e, s, x, y, far, high), ticks, 1);
    }

    /** Zephyr: up, up, and away. */
    private void blownAway(End e) {
        Location from = e.body.at().clone();
        d().funnel(e.at, e.t, 2.4f, 6f, 34);
        List<Prop> clouds = new ArrayList<>();
        for (int i = 0; i < 3; i++) clouds.add(e.a.thing(Thing.CLOUD, up(e.at, 1 + i), 1.2, yaw(i)).grow(4));
        e.sound(Sound.ENTITY_BREEZE_IDLE_GROUND, 2, 0.6);
        e.sound(Sound.ITEM_TRIDENT_RIPTIDE_2, 1.4, 0.6);
        e.a.go(54, k -> {
            if (k <= 34) {
                double u = k / 34.0, r = 0.4 + 1.1 * Math.sin(u * Math.PI), high = 20 * in(u);
                Location l = up(round(from, r, k * 0.6), high);
                e.body.turn(20 + 50 * u);
                e.body.to(l);
                for (int i = 0; i < 3; i++) clouds.get(i).to(up(round(e.at, 1.6 + 0.3 * i, -k * 0.4 + i * TAU / 3), 0.5 + 1.2 * i + high * 0.4), 1);
                if (k % 3 == 0) {
                    d().debris(up(e.at, 0.1), 1.2, 2);
                    d().dust(e.at, 2.6, 5, 9);
                }
                if (k == 10 || k == 20) e.sound(Sound.ENTITY_BREEZE_WIND_BURST, 1.8, 0.7 + 0.02 * k);
            }
            if (k == 35) {
                // a hole in the sky, and a small twinkle
                Location m = up(e.body.at(), 1);
                e.body.gone();
                for (Prop x : clouds) x.gone(5);
                d().pulse(m, Color.WHITE, 1f, 90f, 230, 12, 1, 15);
                d().shockwave(m, e.t, 0.5, 7, 26, 11, 0.4f);
                d().flash(m, Color.WHITE, 4f, 9);
                e.sound(Sound.ENTITY_WIND_CHARGE_WIND_BURST, 2, 0.6);
                e.sound(m, Sound.ENTITY_FIREWORK_ROCKET_TWINKLE_FAR, 3, 1.4);
                e.bang(up(e.at, 0.6), 1.4);
            }
        });
    }

    /** Bramble: a plant eats them, and what grows out of it is a tree. */
    private void planted(End e) {
        double size = 3.6;
        Prop left = e.a.thing(Thing.JAW, up(e.at, 0.28), size, Earth.half(e.back, 0, 0.12)).grow(5), right = e.a.thing(Thing.JAW, up(e.at, 0.28), size, Earth.half(e.back, 1, 0.12)).grow(5);
        Prop[] tree = {null};
        e.body.shakes();
        e.sound(Sound.BLOCK_BIG_DRIPLEAF_TILT_DOWN, 2, 0.6);
        e.a.go(74, k -> {
            if (k == 11) {
                left.turn(Earth.half(e.back, 0, 1.25), 2);
                right.turn(Earth.half(e.back, 1, 1.25), 2);
            }
            if (k == 13) {
                e.body.gone();
                e.bang(up(e.at, 1.2), 1.9);
                e.sound(Sound.ENTITY_PHANTOM_BITE, 2, 0.6);
                e.sound(Sound.ENTITY_GENERIC_EAT, 2, 0.6);
            }
            if (k >= 18 && k <= 30 && k % 4 == 2) {
                left.turn(Earth.half(e.back, 0, k % 8 == 2 ? 1.1 : 1.25), 3);
                right.turn(Earth.half(e.back, 1, k % 8 == 2 ? 1.1 : 1.25), 3);
                e.sound(Sound.ENTITY_GENERIC_EAT, 1.6, 0.7);
            }
            if (k == 33) {
                left.to(up(e.at, -3.6), 8);
                right.to(up(e.at, -3.6), 8);
                d().debris(up(e.at, 0.1), 1.4, 8);
            }
            if (k == 38) {
                tree[0] = e.a.standing(Thing.TREE, up(e.at, -4.4), 4.2, yaw(e.back));
                tree[0].to(up(e.at, -0.1), 8);
                d().crater(e.at, 1.5, 30);
                e.sound(Sound.BLOCK_GRASS_BREAK, 2, 0.5);
                e.sound(Sound.ITEM_BONE_MEAL_USE, 2, 0.8);
            }
            if (k > 44 && k % 3 == 0) {
                Location l = up(e.at, rnd().nextDouble(2, 4)).add(some(1.4), 0, some(1.4));
                d().spark(l, l.clone().add(some(0.6), -1.6, some(0.6)), k % 2 == 0 ? Color.fromRGB(0xFFB3D9) : e.t.accent(), 230, 0.2f, 18);
            }
        });
    }

    /** Torrent: something in the dark water has them by the foot. */
    private void dragged(End e) {
        int many = 5;
        double size = 4;
        List<Prop> arms = new ArrayList<>();
        Location from = e.body.at().clone();
        e.a.keep(d().floor(up(e.at, 0.05), Displays.VOID_BLACK, 215, 6f, 0));
        e.a.keep(d().floor(up(e.at, 0.07), e.t.secondary(), 150, 5f, 0));
        for (int i = 0; i < many; i++) arms.add(e.a.standing(Thing.TENTACLE, up(round(e.at, 1.9, i * TAU / many), -size), size * (i % 2 == 0 ? 1 : 0.8), yaw(way(round(e.at, 1.9, i * TAU / many), e.at))));
        e.sound(Sound.ENTITY_ELDER_GUARDIAN_AMBIENT, 2, 0.6);
        e.sound(Sound.AMBIENT_UNDERWATER_ENTER, 2, 0.6);
        e.a.go(56, k -> {
            if (k == 3) for (int i = 0; i < many; i++) arms.get(i).to(up(round(e.at, 1.9, i * TAU / many), -0.3), 7);
            if (k == 12) {
                for (int i = 0; i < many; i++) arms.get(i).turn(yaw(way(round(e.at, 1.9, i * TAU / many), e.at)).rotateX(0.85f), 3);
                e.sound(Sound.ENTITY_PLAYER_ATTACK_STRONG, 2, 0.5);
            }
            if (k == 15) {
                e.body.hurt();
                e.bang(up(e.at, 1), 1.9);
            }
            if (k >= 18 && k <= 34) {
                double u = in((k - 17) / 17.0);
                e.body.turn(some(10));
                e.body.to(up(from, -2.6 * u).add(some(0.06), 0, some(0.06)));
                for (int i = 0; i < many; i++) arms.get(i).to(up(round(e.at, 1.9 - 0.5 * u, i * TAU / many), -0.3 - size * 1.05 * u), 1);
                if (k % 4 == 0) e.sound(Sound.BLOCK_BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 1.6, 0.7);
            }
            if (k == 36) {
                e.body.gone();
                for (int i = 0; i < 16; i++) {
                    double a = i * TAU / 16;
                    d().spark(up(e.at, 0.2), up(round(e.at, 2.2, a), 1.6 + 1.6 * (i % 2)), i % 2 == 0 ? Color.WHITE : e.t.accent(), 230, 0.4f, 13);
                }
                d().shockwave(up(e.at, 0.2), e.t, 0.4, 4.4, 24, 11, 0.32f);
                e.sound(Sound.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 2, 0.6);
            }
            if (k >= 40 && k % 4 == 0) {
                // (that was their last breath)
                TextDisplay o = d().roundRing(up(e.at, 0.2).add(some(0.5), 0, some(0.5)), e.t.accent(), 1.6f, 220, 16);
                if (o != null) d().glide(o, up(o.getLocation(), 1.6), 13, 1);
                e.sound(Sound.BLOCK_BUBBLE_COLUMN_BUBBLE_POP, 2, 1);
            }
        });
    }

    /** Arachne: wrapped up nicely, for later. */
    private void cocoon(End e) {
        Figure silk = e.figure();
        Prop spider = e.a.standing(Thing.SPIDER, up(e.at, 18), 3.4, yaw(e.back));
        Ray thread = e.a.ray(up(e.at, 20), Color.fromRGB(0xF2F2F2), 235);
        Location from = e.body.at().clone();
        e.sound(Sound.ENTITY_SPIDER_AMBIENT, 2, 0.5);
        e.a.go(62, k -> {
            double y = k <= 10 ? 18 - 15.4 * out(k / 10.0) : k <= 34 ? 2.6 : 2.6 + 20 * in((k - 34) / 24.0);
            spider.to(up(e.at, y), 1).turn(yaw(e.back + 0.5 * k * (k > 10 && k <= 30 ? 1 : 0)), 1);
            thread.between(up(e.at, y + 1.4), up(e.at, 40), 0.07, 1);
            if (k >= 12 && k <= 27 && (k - 12) % 3 == 0) {
                int i = new int[]{4, 5, 1, 2, 3, 0}[(k - 12) / 3];
                silk.make(i, i % 2 == 0 ? Material.WHITE_WOOL : Material.WHITE_CONCRETE_POWDER, 2);
                for (int n = 0; n < 2; n++) d().spark(up(e.at, y), silk.middle(i), Color.WHITE, 235, 0.16f, 5);
                e.sound(Sound.BLOCK_WOOL_PLACE, 2, 0.7 + 0.02 * k);
            }
            if (k == 28) {
                e.body.gone();
                e.bang(up(e.at, 1), 1.6);
                // (arms close to the body: a parcel)
                silk.move(2, -0.08, 0, 0, new Quaternionf(), 1.08, 3);
                silk.move(3, 0.08, 0, 0, new Quaternionf(), 1.08, 3);
            }
            if (k > 34 && k <= 58) {
                double up = 20 * in((k - 34) / 24.0);
                silk.whole(0, up, 0, new Quaternionf().rotationZ((float) (0.14 * Math.sin(k * 0.4))), 1.9, 1, 1);
                if (k % 6 == 0) e.sound(Sound.ENTITY_SPIDER_STEP, 2, 0.6);
            }
        });
    }

    /** Corsair: they leave the ship. */
    private void firedOff(End e) {
        int which = e.roomy(-1, 2.3);
        Vector ahead = e.f.clone().multiply(0.62).add(e.side.clone().multiply(-0.78 * which)).normalize(), sky = ahead.clone().multiply(0.8).setY(0.62).normalize();
        double size = 3.2;
        Location gun = e.beside(0.3, which, 2.3), from = e.body.at().clone(), mouth = up(gun, 1.3).add(sky.clone().multiply(1.6));
        Prop cannon = e.a.standing(Thing.CANNON, gun, size, yaw(ahead).rotateX(-0.42f)).grow(4);
        e.sound(Sound.ENTITY_PILLAGER_AMBIENT, 1.8, 0.7);
        Vector[] away = {sky.clone().multiply(1.9)};
        Location[] at = {mouth.clone()};
        e.a.go(54, k -> {
            if (k >= 5 && k <= 10) {
                double u = (k - 4) / 6.0;
                e.body.size(1 - 0.45 * u);
                e.body.to(mix(from, up(mouth, -0.6), u).add(0, 1.6 * Math.sin(u * Math.PI), 0));
            }
            if (k == 11) {
                e.body.seen(false);
                e.sound(Sound.ENTITY_CREEPER_PRIMED, 2, 1.2);
            }
            if (k > 11 && k < 18) {
                cannon.stretch(size * (1 + 0.05 * (k % 2)), size * (1 - 0.05 * (k % 2)), size, 1);
                d().spark(up(gun, 1.6), up(gun, 2.1).add(some(0.3), 0, some(0.3)), Color.fromRGB(0xFFC44D), 240, 0.2f, 6);
            }
            if (k == 18) {
                cannon.to(gun.clone().subtract(ahead.clone().multiply(0.9)), 2);
                d().debris(up(gun, 0.1), 1.6, 8);
                d().dust(gun, 3, 9, 9);
                for (int i = 0; i < 9; i++) d().smoke(mouth.clone().add(sky.clone().multiply(0.3 * i)).add(some(0.5), some(0.5), some(0.5)), i % 3 == 0 ? Color.fromRGB(0xFFB347) : Color.fromRGB(0x77727E), 1.8f, 20);
                d().flash(mouth, Color.fromRGB(0xFFE0A0), 3.4f, 6);
                e.bang(mouth, 1.9);
                e.body.burns();
                e.sound(Sound.ENTITY_GENERIC_EXPLODE, 2, 0.7);
            }
            if (k == 17) e.body.to(mouth);
            if (k > 18 && k <= 40) {
                if (k == 19) {
                    e.body.seen(true);
                    e.body.size(1);
                }
                at[0].add(away[0]);
                away[0].setY(away[0].getY() - 0.045);
                e.body.turn(70);
                e.body.to(at[0]);
                if (k < 28) d().spark(at[0], at[0].clone().subtract(sky), Color.fromRGB(0xFFB347), 230, 0.4f, 9);
            }
            if (k == 41) {
                // (far away: a star twinkles)
                e.body.gone();
                Location m = e.c.player().getEyeLocation().add(at[0].toVector().subtract(e.c.player().getEyeLocation().toVector()).normalize().multiply(26));
                d().flash(m, Color.WHITE, 3f, 9);
                e.sound(e.c.player().getLocation(), Sound.ENTITY_FIREWORK_ROCKET_TWINKLE, 1.6, 1.8);
                e.sound(e.c.player().getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.6, 1.8);
            }
        });
    }
}

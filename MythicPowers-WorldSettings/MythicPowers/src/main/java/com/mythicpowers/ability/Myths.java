package com.mythicpowers.ability;

import com.mythicpowers.fx.Displays;
import com.mythicpowers.fx.Fx;
import com.mythicpowers.fx.LightFont;
import com.mythicpowers.power.AbilitySpec;
import com.mythicpowers.power.Heads.Thing;
import com.mythicpowers.power.Theme;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Display;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** The abilities of Pharaoh, Medusa, Ares, Morpheus and Colossus (4.0.0). */
final class Myths extends Moves {

    Myths(AbilityEngine engine) {
        super(engine);
    }

    @Override
    boolean cast(Cast c) {
        int slot = c.slot();
        return switch (c.power()) {
            case PHARAOH -> slot == 1 ? obelisk(c) : slot == 2 ? weighing(c) : pyramid(c);
            case MEDUSA -> slot == 1 ? stoneGaze(c) : slot == 2 ? snakeCharmer(c) : doNotMove(c);
            case ARES -> slot == 1 ? phalanx(c) : slot == 2 ? shieldBash(c) : trojanHorse(c);
            case MORPHEUS -> slot == 1 ? countingSheep(c) : slot == 2 ? underTheBed(c) : theBadDream(c);
            case COLOSSUS -> slot == 1 ? heatSeekers(c) : slot == 2 ? giantSteps(c) : orbitalLaser(c);
            default -> false;
        };
    }

    private static final Color SAND = Color.fromRGB(0xD8B878), STONE = Color.fromRGB(0x9AA394), FIRE = Color.fromRGB(0xFF8A2C), STEAM = Color.fromRGB(0xB8C0CA);

    // =====================================================================================
    //                                        PHARAOH
    // =====================================================================================

    /** Obelisk: it stands there and burns whoever its golden tip can see. */
    private boolean obelisk(Cast c) {
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        Location at = spot(c);
        double r = Math.max(4, s.radius()), size = 6;
        int dur = Math.max(20, s.duration()), come = 10, every = 20;
        // (never right in front of the caster's own eyes)
        Player p = c.player();
        if (flatDistance(at, p.getLocation()) < 2.4 && Math.abs(at.getY() - p.getLocation().getY()) < 3) at = ground(p.getLocation().add(flat(p.getLocation()).multiply(2.4)), 0.6, 5);
        Location foot = at, tip = up(at, size * 0.94);
        Act a = act(c);
        Prop stone = a.standing(Thing.OBELISK, up(foot, -size - 0.2), size, yaw(way(foot, p.getLocation()).setY(0)));
        d().cracks(up(foot, 0.05), t, 3.4f, 34);
        c.sound(foot, Sound.ENTITY_WITHER_BREAK_BLOCK, 1f, 0.5f);
        c.sound(foot, t.cast(), 1.4f, 0.6f);
        a.go(dur + 12, k -> {
            if (k == 2) stone.to(foot, come);
            if (k <= come && k % 2 == 0) for (int i = 0; i < 3; i++) d().smoke(up(round(foot, 1.2, rnd().nextDouble(TAU)), 0.2), SAND, 1.3f, 16);
            if (k > dur) {
                if (k == dur + 1) stone.to(up(foot, -size - 0.2), 10);
                return;
            }
            int now = k % every;
            if (now >= 10 && now < 18 && k > come && k % 2 == 0) d().spark(t, tip.clone().add(some(1.4), some(1.2), some(1.4)), tip, t.accent(), 235, 0.26f, 5);
            if (now != 0) return;
            LivingEntity e = nearest(c, up(foot, 1), r, x -> c.dealt().getOrDefault(x.getUniqueId(), 0.0) < 4 * s.damage() - 0.05 && wall(tip, middle(x)) == null);
            d().glare(tip, t.accent(), e == null ? 1.6f : 3f, 2, 8);
            if (e == null) return;
            Location m = middle(e);
            Vector way = way(tip, m);
            d().beam(tip, way, tip.distance(m), t.primary(), 210, 0.5f, 10);
            d().beam(tip, way, tip.distance(m), Color.WHITE, 255, 0.16f, 8);
            c.sound(tip, Sound.BLOCK_BEACON_POWER_SELECT, 1.3f, 1.5f);
            if (!c.hit(e, s.damage())) return;
            impact(c, m, 0.7);
            e.setVelocity(new Vector(way.getX() * 0.25, 0.2, way.getZ() * 0.25));
        });
        return true;
    }

    /** Heavy Heart: the healthier somebody is, the heavier is their heart. */
    private boolean weighing(Cast c) {
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        LivingEntity e = aimed(c, s.range());
        if (e == null) return c.miss("no target in sight");
        double r = Math.max(1, s.radius()), size = 4.9;
        int after = Math.max(8, s.duration());
        Location foot = ground(e.getLocation(), 6);
        Vector to = way(foot, c.player().getLocation()).setY(0);
        // it stands behind them, so that the caster sees both
        Location at = step(foot.clone().subtract((to.lengthSquared() < 1e-4 ? flat(c.player().getLocation()).multiply(-1) : to.normalize()).multiply(1.5)));
        double face = angle(way(at, c.player().getLocation()).setY(0));
        Act a = act(c);
        Prop scales = a.standing(Thing.SCALES, at, size, yaw(face)).grow(5);
        c.sound(at, t.cast(), 1.3f, 0.9f);
        c.sound(at, Sound.BLOCK_CHAIN_PLACE, 1.2f, 0.6f);
        a.go(after + 18, k -> {
            if (k < after) {
                // it goes to and fro, less and less
                double w = Math.sin(k * 0.62) * 0.26 * (1 - k / (double) after);
                if (k % 2 == 0) scales.turn(yaw(face).rotateZ((float) w), 2);
                if (k % 5 == 0) c.sound(at, Sound.BLOCK_NOTE_BLOCK_HAT, 1f, 0.6f + 0.02f * k);
                if (there(e) && e.getWorld() == at.getWorld() && k % 2 == 0) d().spark(t, middle(e), up(at, size * 0.36), k % 4 == 0 ? Color.fromRGB(0xE01E3C) : t.accent(), 230, 0.3f, 7);
                return;
            }
            if (k == after) {
                scales.turn(yaw(face).rotateZ(0.42f), 3);
                c.sound(at, Sound.BLOCK_ANVIL_LAND, 1.5f, 0.7f);
                Set<LivingEntity> all = new HashSet<>(tower(c, foot, r, 2, 4));
                // (whoever is weighed can't just walk away from it)
                if (there(e) && e.getWorld() == at.getWorld() && e.getLocation().distanceSquared(foot) < 12 * 12) all.add(e);
                for (LivingEntity x : all) {
                    double heart = Math.max(0, Math.min(1, x.getHealth() / Math.max(1, com.mythicpowers.combat.Combat.maxHealth(x))));
                    if (!c.hit(x, s.damage() * (0.6 + 0.4 * heart))) continue;
                    Location m = middle(x);
                    impact(c, m, 1.2 + heart * 0.8);
                    d().strike(ground(x.getLocation(), 3), t.primary(), t.accent(), 1f, 24, 9);
                    c.sound(m, t.impact(), 1.4f, 0.7f);
                    x.setVelocity(new Vector(0, 0.18, 0));
                }
            }
        });
        return true;
    }

    /** The Pyramid: it is built around everybody, from the outside to the inside, and the golden top comes last. */
    private boolean pyramid(Cast c) {
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        Location at = spot(c);
        double r = Math.max(4, s.radius()), high = 1.9, from = 15;
        int layers = 4, every = Math.max(8, s.duration() / 5), falls = 7;
        double face = angle(way(at, c.player().getLocation()).setY(0));
        Vector f = new Vector(Math.sin(face), 0, Math.cos(face)), side = right(f);
        Act a = act(c);
        a.turf(at, r, Material.SAND, Material.SMOOTH_SANDSTONE);
        c.sound(at, t.cast(), 1.8f, 0.5f);
        a.keep(d().floor(up(at, 0.05), t.secondary(), 150, (float) (r * 2.4), 0));
        Prop[] top = {null};
        List<Prop> all = new ArrayList<>();
        a.go(every * (layers + 1) + 34, k -> {
            for (int i = 0; i < layers; i++) {
                int start = 2 + i * every;
                double half = r * (1 - i / (layers + 0.6)), y = i * (high - 0.12);
                if (k == start) {
                    int n = layers - i;
                    double wide = 2 * half / n;
                    for (int q = 0; q < 4; q++) {
                        Vector out = q == 0 ? f : q == 1 ? side : q == 2 ? f.clone().multiply(-1) : side.clone().multiply(-1), along = right(out);
                        for (int j = 0; j < n; j++) {
                            Location l = at.clone().add(out.clone().multiply(half - high / 2)).add(along.clone().multiply((j - (n - 1) / 2.0) * wide)).add(0, y + high / 2, 0);
                            Prop b = a.thing(Thing.SANDSTONE, up(l, from), high, yaw(out)).stretch(wide * 0.985, high, high, 0);
                            b.to(l, falls);
                            all.add(b);
                        }
                    }
                    c.sound(at, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 0.4f);
                }
                if (k != start + falls + 1) continue;
                d().shockwave(up(at, 0.25 + y), t, half * 0.7, half * 1.25, c.n(12), 8, 0.32f);
                for (int j = 0; j < 8; j++) d().smoke(up(round(at, half, j * TAU / 8), 0.4 + y), SAND, 1.8f, 18);
                c.sound(at, Sound.BLOCK_HEAVY_CORE_PLACE, 2f, 0.5f + i * 0.08f);
                c.sound(at, Sound.ENTITY_WITHER_BREAK_BLOCK, 1.1f, 0.5f + i * 0.08f);
                // whoever is in there, or right under it: every layer is smaller than the last one
                for (LivingEntity e : tower(c, at, half * 1.42, 2.5, 6)) {
                    Vector off = e.getLocation().toVector().subtract(at.toVector());
                    if (Math.max(Math.abs(off.dot(f)), Math.abs(off.dot(side))) > half + 0.4) continue;
                    if (!c.hit(e, s.damage(), third(i + 1))) continue;
                    e.setVelocity(way(e.getLocation(), at).setY(0).multiply(Math.min(0.55, flatDistance(e.getLocation(), at) * 0.12)).setY(0.12));
                }
            }
            int last = 2 + layers * every, end = k - last - falls;
            double cap = r * 0.62;
            if (k == last) {
                top[0] = a.standing(Thing.CAPSTONE, up(at, from + 8), cap, yaw(face));
                top[0].to(up(at, layers * (high - 0.12) - 0.1), falls);
                c.sound(at, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.4f, 0.4f);
            }
            if (k < last && k > 10) for (LivingEntity e : tower(c, at, r * 1.3, 2, 5)) if (k % 2 == 0) fence(c, e, at, r + 0.4);
            if (end == 1) {
                Location m = up(at, 1);
                impact(c, m, 2.8);
                d().pillar(up(at, layers * high), t.primary(), 160, 1.6f, 26, 3, 24);
                d().pillar(up(at, layers * high), Color.WHITE, 250, 0.5f, 28, 2, 22);
                d().shockwave(up(at, 0.4), t, 1, r * 1.5, c.n(24), 11, 0.4f);
                c.sound(at, t.impact(), 2f, 0.5f);
                c.sound(at, Sound.BLOCK_BELL_RESONATE, 2f, 0.6f);
                blow(c, tower(c, at, r * 0.9, 2.5, 6), at, s.finaleDamage(), true, 0.25, 0.3);
            }
            if (end == 15) {
                // it crumbles into sand
                for (Prop b : all) b.to(b.at().add(0, -layers * high - 1, 0), 14);
                top[0].to(up(at, -cap - 1), 14);
                c.sound(at, Sound.ENTITY_WITHER_BREAK_BLOCK, 1f, 0.4f);
                for (int j = 0; j < 14; j++) d().smoke(up(round(at, r * rnd().nextDouble(), rnd().nextDouble(TAU)), 0.4 + rnd().nextDouble(3)), SAND, 2f, 22);
            }
        });
        return true;
    }

    // =====================================================================================
    //                                         MEDUSA
    // =====================================================================================

    /** Stone Gaze: whoever you keep looking at turns to stone. */
    private boolean stoneGaze(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        LivingEntity e = aimed(c, s.range());
        if (e == null) return c.miss("no target in sight");
        int dur = Math.max(12, s.duration()), every = 12;
        Act a = act(c).self();
        // (the light from their own eyes would be all that they see)
        Ray one = a.ray(p.getEyeLocation(), t.primary(), 150).notFor(p), two = a.ray(p.getEyeLocation(), t.accent(), 235).notFor(p);
        c.sound(p.getLocation(), t.cast(), 1.2f, 0.7f);
        int[] away = {0}, seen = {0}, stone = {0};
        a.go(dur * 2, k -> {
            Location eye = p.getEyeLocation();
            if (!there(e) || e.getWorld() != p.getWorld() || seen[0] >= dur) {
                a.end();
                return;
            }
            Location m = middle(e);
            Vector to = m.toVector().subtract(eye.toVector());
            double far = to.length();
            boolean sees = far < s.range() + 4 && to.multiply(1 / Math.max(0.01, far)).dot(eye.getDirection()) > 0.93 && p.hasLineOfSight(e);
            if (!sees) {
                // they looked away: the spell holds for a moment
                if (++away[0] > 14) a.end();
                one.aim(eye, Fx.up(), 0.1, 0.004, 1);
                two.aim(eye, Fx.up(), 0.1, 0.004, 1);
                return;
            }
            away[0] = 0;
            seen[0]++;
            Location from = eye.clone().add(0, -0.05, 0);
            one.between(from, m, 0.24 + 0.06 * Math.sin(k * 0.8), 1);
            two.between(from, m, 0.07, 1);
            if (c.grip(e) > 0) engine.change(e, Attribute.MOVEMENT_SPEED, "stone", -Math.min(0.85, 0.2 + 0.2 * stone[0]), 8);
            if (k % 3 == 0) {
                double y = e.getHeight() * Math.min(1, seen[0] / (double) dur);
                Fx.ring(up(e.getLocation(), y), Fx.up(), 0.55, 10, k * 0.3, STONE, 1.2f);
                d().smoke(up(e.getLocation(), y * rnd().nextDouble()).add(some(0.4), 0, some(0.4)), STONE, 0.7f, 14);
            }
            // (what everybody else sees of their eyes)
            if (k % 8 == 1) d().notFor(p, () -> d().sprite(t, eye.clone().add(eye.getDirection().multiply(0.45)), t.accent(), 220, 0.5f, 8));
            if (seen[0] % every != 0) return;
            stone[0]++;
            // the ground around them turns to stone as well
            if (stone[0] == 1) a.turf(ground(e.getLocation(), 4), 2.8, Material.STONE, Material.ANDESITE, Material.COBBLESTONE);
            if (!c.hit(e, s.damage(), third(stone[0]))) return;
            d().cracks(up(ground(e.getLocation(), 3), 0.05), t, 2.6f + 0.5f * stone[0], 30);
            pieces(m, e.getLocation().getY(), Material.STONE, 5, 1.6);
            for (int i = 0; i < 3; i++) a.fling(Thing.BOULDER, m, 0.5 + rnd().nextDouble(0.3), new Vector(some(0.16), 0.2 + rnd().nextDouble(0.12), some(0.16)), 0.06, 16);
            c.sound(m, t.impact(), 1.3f, 0.6f + 0.1f * stone[0]);
        });
        return true;
    }

    /** Snake Charmer: they can't help it, they walk to you. And you aren't alone. */
    private boolean snakeCharmer(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        LivingEntity e = aimed(c, s.range());
        if (e == null) return c.miss("no target in sight");
        if (c.grip(e) <= 0) return c.fail("They're safe there!");
        int walks = Math.max(10, s.duration()), many = 4;
        Act a = act(c).self();
        List<Prop> snakes = new ArrayList<>();
        Location l0 = p.getLocation();
        double[] lies = {1.05, -1.05, 1.75, -1.75};
        for (int i = 0; i < many; i++) snakes.add(a.thing(Thing.SNAKE, up(l0, 0.4), 1.8, yaw(flat(l0))).grow(6));
        c.sound(l0, t.cast(), 1.4f, 1.1f);
        dismount(e);
        int[] bites = {-1};
        Location[] at = new Location[many];
        a.go(walks + 14, k -> {
            boolean here = there(e) && e.getWorld() == p.getWorld() && e.getLocation().distanceSquared(p.getLocation()) < 34 * 34;
            Location me = p.getLocation();
            Vector to = here ? way(me, e.getLocation()).setY(0) : flat(me);
            if (to.lengthSquared() < 1e-4) to = flat(me);
            to.normalize();
            Vector side = right(to);
            double far = here ? flatDistance(me, e.getLocation()) : 99;
            if (bites[0] < 0) {
                for (int i = 0; i < many; i++) {
                    // they rock from side to side next to your feet
                    at[i] = me.clone().add(side.clone().multiply(lies[i])).add(to.clone().multiply(0.4 - Math.abs(lies[i]) * 0.2)).add(0, 0.55 + 0.12 * Math.sin(k * 0.3 + i), 0);
                    if (k % 2 == 0) snakes.get(i).to(at[i], Displays.WITH_THEM).turn(yaw(to).rotateX(-0.35f + 0.2f * (float) Math.sin(k * 0.3 + i)), 2);
                }
                if (!here) {
                    a.end();
                    return;
                }
                if (far > 2.6 && k <= walks) {
                    // step by step, as if they wanted to
                    double fast = 0.2 + 0.12 * Math.min(1, Math.max(0, far - 6) / 8);
                    boolean wall = e.isOnGround() && !fits(e, e.getLocation().subtract(to.clone().multiply(0.5)), 1);
                    push(c, e, to.clone().multiply(-fast).setY(wall ? 0.42 : Math.min(0.05, e.getVelocity().getY())));
                    if (k % 4 == 0) Fx.ring(up(e.getLocation(), e.getHeight() + 0.35), Fx.up(), 0.45, 9, k * 0.3, t.accent(), 0.9f);
                    if (k % 9 == 1) c.sound(me, Sound.BLOCK_NOTE_BLOCK_FLUTE, 1.3f, new float[]{0.7f, 0.84f, 0.94f, 0.7f, 1.06f}[k / 9 % 5]);
                    return;
                }
                bites[0] = k;
                c.sound(me, Sound.ENTITY_PHANTOM_BITE, 1.4f, 0.8f);
                Location m = middle(e);
                for (int i = 0; i < many; i++) snakes.get(i).to(at[i].clone().add(way(at[i], m).multiply(Math.min(at[i].distance(m), 9))), 3).turn(along(way(at[i], m)), 1);
                return;
            }
            int age = k - bites[0];
            if (age == 3 && here) {
                Location m = middle(e);
                if (far < 11 && c.hit(e, s.damage())) {
                    impact(c, m, 1.3);
                    d().claws(m, t, 2f);
                    c.sound(m, t.impact(), 1.5f, 0.9f);
                    e.setVelocity(to.clone().multiply(0.55).setY(0.32));
                }
            }
            if (age == 6) for (int i = 0; i < many; i++) snakes.get(i).to(up(at[i], -1), 5);
            if (age == 12) a.end();
        });
        return true;
    }

    /** Do Not Move: a giant eye opens and shuts. Whoever moves while it looks turns to stone. */
    private boolean doNotMove(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        Location at = spot(c);
        double r = Math.max(4, s.radius()), size = 5.4, high = Math.max(3.4, Math.min(6.6, free(up(at, 1), Fx.up(), 9)));
        int dur = Math.max(24, s.duration()), beat = 24, shut = 11, looks = Math.max(1, dur / beat);
        Location eye = up(at, high);
        Act a = act(c);
        a.turf(at, r, Material.STONE, Material.ANDESITE, Material.COBBLESTONE);
        // (it looks down at them, a little toward the caster)
        Vector f = way(at, p.getLocation()).setY(0);
        if (f.lengthSquared() < 1e-4) f = flat(p.getLocation());
        Vector down = f.normalize().multiply(0.9).add(new Vector(0, -0.55, 0)).normalize();
        Quaternionf turn = along(down);
        Prop ball = a.thing(Thing.STARE, eye, size, turn).grow(8);
        Prop upper = a.thing(Thing.EYELID, eye, size * 1.2, lid(turn, true, 0)).grow(8), lower = a.thing(Thing.EYELID, eye, size * 1.2, lid(turn, false, 0)).grow(8);
        a.keep(d().carpet(up(at, 0.07), LightFont.Pic.HALO, t.primary(), 160, 0f, (float) (r * 2.05), 10, 0));
        c.sound(at, t.cast(), 1.8f, 0.4f);
        Map<UUID, Location> stood = new HashMap<>(), stone = new HashMap<>();
        Map<UUID, Integer> until = new HashMap<>();
        Set<UUID> caught = new HashSet<>();
        a.go(8 + looks * beat + 12, k -> {
            for (LivingEntity e : c.enemies(at, r + 6)) {
                Integer u = until.get(e.getUniqueId());
                if (u != null && k < u) hold(c, e, stone.get(e.getUniqueId()));
            }
            int t2 = k - 8;
            if (t2 < 0) return;
            if (t2 >= looks * beat) {
                if (t2 == looks * beat) {
                    upper.turn(lid(turn, true, 0), 4);
                    lower.turn(lid(turn, false, 0), 4);
                }
                if (t2 == looks * beat + 5) for (Prop x : List.of(ball, upper, lower)) x.gone(6);
                return;
            }
            int now = t2 % beat;
            boolean open = now >= shut;
            if (now == shut - 5) {
                // it will open in a moment
                c.sound(at, Sound.ENTITY_ELDER_GUARDIAN_AMBIENT, 1.4f, 0.7f);
                for (LivingEntity e : tower(c, at, r, 4, 8)) if (e instanceof Player o) plugin.hud().news(o, Component.text("👁 The eye opens. DON'T MOVE!", t.text()).decoration(TextDecoration.BOLD, true), t.text(), 20, -1);
            }
            if (now == shut - 3) {
                upper.turn(lid(turn, true, 1.15f), 3);
                lower.turn(lid(turn, false, 1.15f), 3);
            }
            if (now == 0 && t2 > 0) {
                upper.turn(lid(turn, true, 0), 3);
                lower.turn(lid(turn, false, 0), 3);
                c.sound(at, Sound.BLOCK_IRON_DOOR_CLOSE, 1.1f, 0.5f);
            }
            if (now == shut) {
                stood.clear();
                caught.clear();
                c.sound(at, Sound.BLOCK_BELL_RESONATE, 1.2f, 1.3f);
                d().glare(eye.clone().add(down.clone().multiply(size * 0.45)), t.accent(), 5f, 2, 12);
                Fx.ring(up(at, 0.15), Fx.up(), r, 40, 0, t.accent(), 1.6f);
            }
            if (!open) return;
            for (LivingEntity e : tower(c, at, r, 4, 8)) {
                Location was = stood.putIfAbsent(e.getUniqueId(), e.getLocation()), l = e.getLocation();
                if (was == null || caught.contains(e.getUniqueId())) continue;
                // (falling isn't their fault, and neither is a hair's breadth)
                if (Math.hypot(l.getX() - was.getX(), l.getZ() - was.getZ()) < 0.16 && l.getY() - was.getY() < 0.3) continue;
                caught.add(e.getUniqueId());
                if (!c.hit(e, s.damage(), third(t2 / beat + 1))) continue;
                Location m = middle(e);
                d().beam(eye, way(eye, m), eye.distance(m), t.primary(), 200, 0.45f, 9);
                d().beam(eye, way(eye, m), eye.distance(m), t.accent(), 250, 0.14f, 8);
                for (int i = 0; i < 5; i++) d().smoke(up(l, i * 0.4).add(some(0.4), 0, some(0.4)), STONE, 0.9f, 16);
                d().cracks(up(ground(l, 3), 0.05), t, 2.2f, 26);
                c.sound(m, t.impact(), 1.4f, 0.6f);
                stone.put(e.getUniqueId(), l);
                until.put(e.getUniqueId(), k + 13);
            }
        });
        return true;
    }

    /** How a lid of the eye is turned: so far open (0 = shut). */
    private static Quaternionf lid(Quaternionf eye, boolean upper, float open) {
        Quaternionf q = new Quaternionf(eye);
        if (!upper) q.rotateZ((float) Math.PI);
        return q.rotateX(-open);
    }

    // =====================================================================================
    //                                          ARES
    // =====================================================================================

    /** Phalanx: a row of old warriors marches ahead of you, and stabs at every step. */
    private boolean phalanx(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        Location l0 = p.getLocation();
        Vector f = flat(l0), side = right(f);
        double wide = Math.max(1.5, s.radius()), size = 2.7;
        int steps = Math.max(1, Math.min(8, s.duration())), beat = 11;
        double[] place = {-0.95, -0.36, 0.36, 0.95};
        Act a = act(c);
        List<Prop> men = new ArrayList<>();
        Location[] at = new Location[place.length];
        for (int i = 0; i < place.length; i++) {
            at[i] = along(l0, l0.clone().add(f.clone().multiply(1.5)).add(side.clone().multiply(place[i] * wide)));
            men.add(a.standing(Thing.SPARTAN, at[i], size, yaw(f)).grow(5));
            d().smoke(up(at[i], 0.8), t.primary(), 1.2f, 12);
        }
        c.sound(l0, t.cast(), 1.5f, 0.8f);
        a.go(6 + steps * beat + 10, k -> {
            int t2 = k - 6;
            if (t2 < 0 || t2 >= steps * beat) return;
            int now = t2 % beat, n = t2 / beat;
            // (a wall in front of the middle of the row stops all of them. Nobody stays behind alone because of a tree or a ledge: whoever did stood right before the caster's eyes, 4.1.0)
            Location front = up(at[1].clone().add(at[2]).multiply(0.5), 1);
            boolean on1 = wall(front, front.clone().add(f.clone().multiply(0.9))) == null;
            for (int i = 0; i < at.length; i++) {
                if (now < 6) {
                    if (on1) at[i] = along(at[i], at[i].clone().add(f.clone().multiply(0.34)));
                    men.get(i).to(up(at[i], now % 3 == 1 ? 0.12 : 0), 1);
                }
                // the thrust, and back
                if (now == 6) men.get(i).to(at[i].clone().add(f.clone().multiply(0.9)), 2).turn(yaw(f).rotateX(0.16f), 2);
                if (now == 9) men.get(i).to(at[i], 2).turn(yaw(f), 2);
            }
            if (now == 2 || now == 5) c.sound(at[1], Sound.ENTITY_IRON_GOLEM_STEP, 1.4f, 0.6f);
            if (now != 7) return;
            Location mid = at[1].clone().add(at[2]).multiply(0.5);
            c.sound(mid, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.6f, 0.6f);
            c.sound(mid, Sound.ITEM_TRIDENT_HIT, 1.1f, 0.8f);
            for (Location l : at) d().beam(up(l, size * 0.62).add(f.clone().multiply(1.4)), f, 1.9, t.accent(), 220, 0.13f, 5);
            for (LivingEntity e : c.enemies(up(mid, 1), wide + 5)) {
                Vector off = e.getLocation().toVector().subtract(mid.toVector());
                double on = off.dot(f), beside = Math.abs(off.dot(side)), over = off.getY();
                // (whoever stands right in front of the caster is behind the row already at the first step: their shields take them along)
                if (on < (n == 0 ? -3.2 : -1.6) || on > 3.7 || beside > wide + 0.5 || over > 3 || over < -2.5) continue;
                if (!c.hit(e, s.damage(), third(n + 1))) continue;
                d().burst(middle(e), t, c.n(5), 1.1, 8);
                c.sound(middle(e), t.impact(), 1f, 1f);
                e.setVelocity(f.clone().multiply(0.42).setY(0.2));
            }
        });
        return true;
    }

    /** Shield Bash: the shield takes what comes from the front, and then it gives it back. */
    private boolean shieldBash(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        int holds = Math.max(8, s.duration());
        double wide = Math.max(1, s.radius()), far = Math.max(3, s.range()), fast = 1.1, size = 3.4;
        Act a = act(c).self();
        Location l0 = p.getLocation();
        // (they look past it: their own one is at their left arm)
        Prop shield = a.thing(Thing.AEGIS, up(l0, 1.2), size, yaw(flat(l0))).notFor(p).grow(4);
        Prop own = a.thing(Thing.AEGIS, up(l0, 1.2), 0.75, yaw(flat(l0)));
        a.mine(own.d);
        plugin.combat().shield(p, 3, holds + 4);
        c.sound(l0, t.cast(), 1.4f, 0.9f);
        c.sound(l0, Sound.BLOCK_ANVIL_LAND, 0.9f, 1.3f);
        Set<UUID> met = new HashSet<>(), hurt = new HashSet<>();
        Location[] at = {l0};
        Vector[] way = {null};
        int flies = (int) Math.ceil(far / fast);
        a.go(holds + flies + 3, k -> {
            if (k <= holds) {
                Location eye = p.getEyeLocation(), m = up(p.getLocation(), 1.15);
                Vector look = eye.getDirection().normalize(), f = flat(eye), side = right(look);
                at[0] = m.clone().add(f.clone().multiply(1.1));
                shield.to(at[0], Displays.WITH_THEM).turn(yaw(f), 2);
                own.to(eye.clone().add(look.clone().multiply(0.95)).subtract(side.clone().multiply(0.95)).subtract(0, 0.6, 0), 2).turn(along(look).rotateY(0.45f), 2);
                ward(c, at[0], 1.7, met, Sound.BLOCK_ANVIL_LAND);
                if (k % 6 == 0) Fx.ring(up(p.getLocation(), 0.12), Fx.up(), 1.5, 18, k * 0.15, t.accent(), 1.1f);
                // nobody comes through it
                for (LivingEntity e : c.enemies(at[0], 1.7)) {
                    Vector off = e.getLocation().toVector().subtract(p.getLocation().toVector()).setY(0);
                    if (off.lengthSquared() > 1e-3 && off.normalize().dot(f) > 0.35) push(c, e, f.clone().multiply(0.3).setY(Math.min(0.1, e.getVelocity().getY())));
                }
                if (k < holds) return;
                // and now it flies
                way[0] = straight(p, m, far);
                own.gone(2);
                shield.size(size * 1.35, 3);
                p.showEntity(plugin, shield.d);
                c.sound(m, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.8f, 0.5f);
                c.sound(m, t.cast(), 1.2f, 0.6f);
                return;
            }
            if (way[0] == null) return;
            Location next = at[0].clone().add(way[0].clone().multiply(fast)), wall = wall(at[0], next);
            shield.to(wall != null ? wall : next, 1).turn(along(way[0]), 1);
            d().quake(ground(at[0], 3), 1.9, 12);
            Fx.ring(at[0], way[0], wide, 20, k * 0.3, k % 2 == 0 ? t.accent() : t.primary(), 1.2f);
            for (LivingEntity e : line(c, at[0], next, wide)) {
                if (!hurt.add(e.getUniqueId()) || !c.hit(e, s.damage())) continue;
                impact(c, middle(e), 1.8);
                c.sound(middle(e), Sound.BLOCK_ANVIL_LAND, 1.6f, 0.7f);
                e.setVelocity(way[0].clone().multiply(1.15).setY(0.42));
                engine.soften(e);
            }
            at[0] = next;
            if (wall != null) {
                impact(c, wall, 1.1);
                a.end();
            }
        });
        return true;
    }

    /** Trojan Horse: it rolls in, its hatch opens, and spears fly out of it on all sides. */
    private boolean trojanHorse(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        Location at = spot(c);
        double r = Math.max(4, s.radius()), size = 6.4, fast = 0.95;
        int dur = Math.max(24, s.duration()), come = 16, every = 12, many = 12;
        Vector look = way(p.getLocation(), at).setY(0);
        if (look.lengthSquared() < 1e-4) look = flat(p.getLocation());
        // from the caster's left, so that they see all of it
        Vector f = right(look.normalize());
        Act a = act(c);
        Location start = at.clone().subtract(f.clone().multiply(11));
        Prop horse = a.standing(Thing.TROJAN_HORSE, start, size, yaw(f)).grow(5);
        c.sound(at, Sound.ENTITY_RAVAGER_STEP, 1.6f, 0.4f);
        c.sound(at, t.cast(), 1.7f, 0.5f);
        /** A spear on its way. */
        final class Spear {
            final Prop what;
            final Vector way;
            final int salvo;
            Location at;
            double left;

            Spear(Prop what, Location at, Vector way, double left, int salvo) {
                this.what = what;
                this.at = at;
                this.way = way;
                this.left = left;
                this.salvo = salvo;
            }
        }
        List<Spear> air = new ArrayList<>();
        Map<UUID, Integer> hit = new HashMap<>();
        a.go(come + dur + 34, k -> {
            if (k <= come) {
                double u = k / (double) come, on = 11 * (1 - u) * (1 - u);
                Location now = step(at.clone().subtract(f.clone().multiply(on)));
                horse.to(up(now, k % 4 < 2 ? 0.07 : 0), 1);
                if (k % 3 == 0) d().smoke(up(now, 0.3).add(some(1), 0, some(1)), SAND, 1.4f, 14);
                if (k % 4 == 1) c.sound(now, Sound.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR, 0.8f, 0.5f);
                if (k == come) {
                    c.sound(at, Sound.BLOCK_WOODEN_DOOR_OPEN, 2f, 0.5f);
                    d().cracks(up(at, 0.05), t, 4.5f, 40);
                }
                return;
            }
            int t2 = k - come;
            for (int i = 0; i < air.size(); i++) {
                Spear x = air.get(i);
                Location next = x.at.clone().add(x.way.clone().multiply(fast)), wall = wall(x.at, next);
                x.what.to(wall != null ? wall : next, 1);
                x.left -= fast;
                for (LivingEntity e : line(c, x.at, next, 0.55)) {
                    // (one spear out of every salvo at most)
                    Integer then = hit.get(e.getUniqueId());
                    if (then != null && then >= x.salvo) continue;
                    hit.put(e.getUniqueId(), x.salvo);
                    if (!c.hit(e, s.damage(), third(x.salvo + 1))) continue;
                    d().burst(middle(e), t, c.n(4), 1, 8);
                    c.sound(middle(e), t.impact(), 1f, 1.1f);
                    e.setVelocity(x.way.clone().multiply(0.3).setY(0.16));
                }
                x.at = next;
                if (wall != null || x.left <= 0) {
                    x.what.gone(3);
                    air.remove(i--);
                }
            }
            if (t2 <= dur && t2 % every == 2) {
                int n = t2 / every;
                c.sound(at, Sound.ENTITY_ARROW_SHOOT, 1.8f, 0.5f);
                c.sound(at, Sound.ENTITY_BREEZE_WIND_BURST, 0.9f, 0.7f);
                for (int i = 0; i < many; i++) {
                    // (every salvo flies through the gaps of the one before)
                    double w = (i + (n % 2) * 0.5) * TAU / many;
                    Vector v = new Vector(Math.cos(w), 0, Math.sin(w));
                    // low, so that they pass at the height of a chest wherever the ground is flat, and out of the middle of the horse:
                    // whoever it stopped on top of is hit too
                    Location from = up(at, 1.15).add(v.clone().multiply(0.2));
                    air.add(new Spear(a.thing(Thing.SPEAR, from, 1.9, along(v)), from, v, r + 1.4, n));
                }
                d().shockwave(up(at, 1.1), t, 1, 3, c.n(8), 6, 0.2f);
            }
            int end = t2 - dur;
            if (end < 0) return;
            if (end < 14) {
                if (end % 2 == 0) for (int i = 0; i < 3; i++) d().sprite(t, up(at, 0.6 + rnd().nextDouble(4.4)).add(some(1.4), 0, some(1.4)), i == 0 ? Color.fromRGB(0xFFE08A) : FIRE, 235, 1f, 13);
                if (end % 5 == 0) c.sound(at, Sound.ENTITY_BLAZE_SHOOT, 1.2f, 0.5f);
            }
            if (end == 6) horse.turn(yaw(f).rotateZ(0.2f), 7);
            if (end == 14) {
                horse.burst();
                impact(c, up(at, 1.2), 2.8);
                d().shockwave(up(at, 0.3), t, 0.6, r * 0.8, c.n(22), 10, 0.36f);
                for (int i = 0; i < 10; i++) a.fling(Thing.PLANK, up(at, 1.5), 1 + rnd().nextDouble(0.8), new Vector(some(0.5), 0.3 + rnd().nextDouble(0.4), some(0.5)), 0.06, 20);
                c.sound(at, Sound.ENTITY_GENERIC_EXPLODE, 1.8f, 0.6f);
                c.sound(at, Sound.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, 1.8f, 0.5f);
                blow(c, tower(c, at, r * 0.6, 2, 5), at, s.finaleDamage(), true, 0.6, 0.45);
            }
        });
        return true;
    }

    // =====================================================================================
    //                                        MORPHEUS
    // =====================================================================================

    /** Counting Sheep: one, two, three, four, and every one of them kicks. */
    private boolean countingSheep(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        LivingEntity e = aimed(c, s.range());
        if (e == null) return c.miss("no target in sight");
        int many = Math.max(1, Math.min(12, s.duration())), every = 9, jump = 14;
        Act a = act(c);
        Prop[] sheep = new Prop[many];
        Vector to = way(p.getLocation(), e.getLocation()).setY(0);
        Vector side = right(to.lengthSquared() < 1e-4 ? flat(p.getLocation()) : to.normalize());
        Location[] last = {e.getLocation()};
        c.sound(last[0], t.cast(), 1.2f, 1.2f);
        a.go(many * every + jump + 4, k -> {
            if (there(e) && e.getWorld() == last[0].getWorld()) last[0] = e.getLocation();
            for (int i = 0; i < many; i++) {
                int age = k - 1 - i * every;
                if (age < 0 || age > jump) continue;
                double u = age / (double) jump, x = (u - 0.5) * 6.4 * (i % 2 == 0 ? 1 : -1);
                Vector way = side.clone().multiply(i % 2 == 0 ? 1 : -1);
                Location at = last[0].clone().add(side.clone().multiply(x)).add(0, 0.25 + Math.sin(Math.PI * u) * (e.getHeight() + 0.35), 0);
                if (age == 0) {
                    // (the last one is the one that counts)
                    sheep[i] = a.standing(Thing.SHEEP, at, i == many - 1 ? 4.2 : 2.3, yaw(way)).grow(3);
                    c.sound(at, Sound.ENTITY_SHEEP_AMBIENT, 1.1f, 0.7f + i * 0.1f);
                    continue;
                }
                sheep[i].to(at, 1).turn(yaw(way).rotateX((float) (0.9 * (u - 0.5))), 1);
                if (age % 2 == 0) d().sprite(t, at, age % 4 == 0 ? t.accent() : t.primary(), 210, 0.36f, 12);
                if (age == jump) {
                    d().smoke(up(at, 0.6), Color.WHITE, 1.3f, 14);
                    sheep[i].gone(3);
                }
                if (age != jump / 2 || !there(e)) continue;
                // right over their head: a kick, and a number
                Location head = up(e.getLocation(), e.getHeight() + 0.9);
                Component number = Component.text(i + 1, NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true);
                d().notFor(e instanceof Player o ? o : null, () -> d().risingText(head, number, 1.6f, 1.2, 18));
                if (!c.hit(e, s.damage(), i == many - 1)) continue;
                d().burst(middle(e), t, c.n(4), 1, 8);
                c.sound(head, t.impact(), 1.1f, 0.8f + i * 0.12f);
                e.setVelocity(way.multiply(0.16).setY(-0.1));
                if (i < many - 1 || c.grip(e) <= 0) continue;
                // and now they are tired
                impact(c, middle(e), 1.9);
                engine.change(e, Attribute.MOVEMENT_SPEED, "sleepy", -0.6, 40);
                c.sound(head, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1.4f, 0.6f);
                for (int n = 0; n < 3; n++) d().risingText(up(head, 0.2 * n).add(some(0.4), 0, some(0.4)), Component.text("z", t.text()).decoration(TextDecoration.BOLD, true), 1f + n * 0.4f, 1.6, 26);
            }
        });
        return true;
    }

    /** Monster Under the Bed: four long arms come out from under it. */
    private boolean underTheBed(Cast c) {
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        Location at = spot(c);
        double r = Math.max(2, s.radius()), size = 4.2;
        int after = Math.max(8, s.duration()), pulls = 9;
        double face = angle(way(at, c.player().getLocation()).setY(0));
        Act a = act(c);
        Prop bed = a.standing(Thing.BED, up(at, 5), size, yaw(face)).grow(3);
        bed.to(at, 6);
        c.sound(at, t.cast(), 1.3f, 0.7f);
        // (only a little wider than the bed: on a slope a bigger one stuck out of the hill like a black sheet, 4.1.0)
        d().floor(up(at, 0.05), Displays.VOID_BLACK, 200, (float) (size * 1.15), after + pulls + 14);
        ring(up(at, 0.12), r, 0, t.primary(), 1.2f);
        List<LivingEntity> prey = new ArrayList<>();
        List<Prop> arms = new ArrayList<>();
        List<Location> hands = new ArrayList<>();
        a.go(after + pulls + 20, k -> {
            if (k == 7) {
                d().shockwave(up(at, 0.25), t, 0.4, 2.6, c.n(8), 8, 0.24f);
                c.sound(at, Sound.BLOCK_WOODEN_DOOR_CLOSE, 1.5f, 0.5f);
            }
            if (k > 8 && k < after) {
                // it shakes, and something breathes under it
                if (k % 2 == 0) bed.to(at.clone().add(some(0.06), 0, some(0.06)), 1).turn(yaw(face).rotateZ((float) some(0.03)), 1);
                if (k % 7 == 0) c.sound(at, Sound.ENTITY_WARDEN_HEARTBEAT, 1.3f, 0.6f);
            }
            if (k == after) {
                c.sound(at, Sound.ENTITY_RAVAGER_ROAR, 1.4f, 0.6f);
                for (LivingEntity e : nearest(c, up(at, 0.8), r, 4)) {
                    if (!c.hit(e, s.damage())) continue;
                    prey.add(e);
                    dismount(e);
                    Location m = middle(e);
                    impact(c, m, 0.9);
                    c.sound(m, t.impact(), 1.3f, 0.8f);
                }
                // (with nobody there the arms only feel around)
                for (int i = 0; i < 4; i++) {
                    Location to = i < prey.size() ? middle(prey.get(i)) : up(round(at, r * 0.7, face + i * TAU / 4 + 0.6), 0.6), from = up(at, 0.45);
                    double far = Math.max(1, from.distance(to));
                    arms.add(a.thing(Thing.NIGHT_ARM, from.clone().add(to).multiply(0.5), 1, along(way(from, to))).stretch(1.7, 1.7, far * 1.04, 0));
                    hands.add(to);
                }
            }
            int age = k - after;
            if (age > 0 && age <= pulls) for (int i = 0; i < arms.size(); i++) {
                Location from = up(at, 0.45), to;
                if (i < prey.size() && there(prey.get(i)) && prey.get(i).getWorld() == at.getWorld()) {
                    LivingEntity e = prey.get(i);
                    carry(c, e, up(at, 0.1).add(way(at, hands.get(i)).setY(0).multiply(1.2)), 0.85);
                    to = middle(e);
                } else {
                    to = hands.get(i).clone().add(some(0.4), some(0.2), some(0.4));
                }
                double far = Math.max(0.8, from.distance(to));
                arms.get(i).to(from.clone().add(to).multiply(0.5), 1).turn(along(way(from, to)), 1).stretch(1.7, 1.7, far * 1.04, 1);
            }
            if (age == pulls + 1) {
                // it doesn't like them: out they go again on the other side
                for (Prop x : arms) x.gone(4);
                for (int i = 0; i < prey.size(); i++) {
                    LivingEntity e = prey.get(i);
                    if (!there(e)) continue;
                    push(c, e, way(hands.get(i), at).setY(0).multiply(0.85).setY(0.55));
                    engine.soften(e);
                }
                bed.to(up(at, 0.5), 2);
                c.sound(at, Sound.ENTITY_PLAYER_BURP, 1.6f, 0.5f);
            }
            if (age == pulls + 4) bed.to(at, 2);
            if (age == pulls + 10) bed.to(up(at, -size), 8);
        });
        return true;
    }

    /** The Bad Dream: a teddy bear as big as a house, and it doesn't want to play. */
    private boolean theBadDream(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        Location at = spot(c);
        double r = Math.max(4, s.radius()), size = 8.2, arm = 6, paw = 2.7;
        int dur = Math.max(28, s.duration()), come = 14, beat = 13;
        Act a = act(c);
        a.tiles(at, r, Material.PURPLE_WOOL, Material.BLACK_WOOL);
        double[] face = {angle(way(at, p.getLocation()).setY(0))};
        // (it sits behind the place, seen from the caster: they see all of it, and it has everybody in front of it)
        Location den = step(at.clone().subtract(new Vector(Math.sin(face[0]), 0, Math.cos(face[0])).multiply(r * 0.5)));
        Prop teddy = a.standing(Thing.TEDDY, up(den, -size), size, yaw(face[0]));
        teddy.to(den, come);
        Prop[] arms = new Prop[2];
        for (int i = 0; i < 2; i++) arms[i] = a.thing(Thing.TEDDY_ARM, shoulder(den, face[0], i, size), arm, yaw(face[0])).hold(0, 0.38f, 0).grow(come);
        engine.night(at, 60, come + dur + 20);
        d().floor(up(at, 0.05), t.secondary(), 180, (float) (r * 2), come + dur + 20);
        c.sound(at, t.cast(), 1.8f, 0.4f);
        c.sound(at, Sound.BLOCK_BELL_RESONATE, 1.6f, 0.5f);
        Location[] aim = {null};
        a.go(come + dur + 26, k -> {
            int t2 = k - come;
            if (t2 < 0) return;
            if (t2 < dur) {
                int n = t2 / beat, now = t2 % beat, i = n % 2;
                Location sh = shoulder(den, face[0], i, size);
                if (now == 0) {
                    LivingEntity e = nearest(c, at, r, x -> true);
                    if (e != null) {
                        // it turns to them, and lifts a paw over where they are now
                        face[0] = angle(way(den, e.getLocation()).setY(0));
                        teddy.turn(yaw(face[0]), 5);
                        arms[1 - i].to(shoulder(den, face[0], 1 - i, size), 5).turn(yaw(face[0]), 5);
                        sh = shoulder(den, face[0], i, size);
                    }
                    aim[0] = e != null ? ground(e.getLocation(), 5) : ground(at.clone().add(new Vector(Math.sin(face[0]), 0, Math.cos(face[0])).multiply(r * 0.6)), 2, 6);
                    arms[i].to(sh, 5).turn(reach(sh, up(aim[0], 9)), 6);
                    c.sound(at, Sound.ENTITY_RAVAGER_ROAR, 0.9f, 0.5f);
                }
                if (now > 0 && now < 9 && now % 2 == 0) ring(up(aim[0], 0.12), paw * (1.25 - now * 0.03), k * 0.2, now % 4 == 0 ? t.accent() : t.primary(), 1.3f);
                if (now == 8) arms[i].to(sh, 1).turn(reach(sh, aim[0]), 2).stretch(arm, Math.max(arm, sh.distance(aim[0]) * 1.12), arm, 2);
                if (now == 10) {
                    d().shockwave(up(aim[0], 0.25), t, 0.4, paw * 1.3, c.n(12), 8, 0.32f);
                    d().cracks(up(aim[0], 0.05), t, (float) (paw * 1.5), 30);
                    for (int j = 0; j < 6; j++) d().smoke(up(round(aim[0], paw * 0.8, j * TAU / 6), 0.3), t.secondary(), 1.5f, 16);
                    c.sound(aim[0], t.impact(), 1.8f, 0.5f);
                    c.sound(aim[0], Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 0.6f);
                    for (LivingEntity e : tower(c, aim[0], paw, 2, 3.5)) {
                        if (!c.hit(e, s.damage(), third(n + 1))) continue;
                        e.setVelocity(away(aim[0], e).multiply(0.3).setY(0.38));
                    }
                }
                if (now == 12) arms[i].turn(yaw(face[0]), 5).size(arm, 5);
                return;
            }
            int end = t2 - dur;
            Vector f = new Vector(Math.sin(face[0]), 0, Math.cos(face[0]));
            if (end == 0) {
                LivingEntity e = nearest(c, at, r, x -> true);
                if (e != null) face[0] = angle(way(den, e.getLocation()).setY(0));
                teddy.turn(yaw(face[0]).rotateX(-0.25f), 5);
                for (Prop x : arms) x.gone(4);
                c.sound(at, Sound.ENTITY_RAVAGER_ROAR, 1.6f, 0.4f);
            }
            // and then it is tired, and falls over
            if (end == 6) teddy.turn(yaw(face[0]).rotateX(1.5f), 7);
            if (end == 13) {
                Location on = den.clone().add(f.clone().multiply(size * 0.45));
                impact(c, up(on, 0.8), 2.8);
                d().shockwave(up(on, 0.3), t, 0.6, r, c.n(24), 11, 0.38f);
                for (int j = 0; j < 12; j++) d().smoke(up(round(on, 3, j * TAU / 12), 0.5), Color.WHITE, 2f, 22);
                c.sound(on, t.impact(), 2f, 0.4f);
                c.sound(on, Sound.ITEM_MACE_SMASH_GROUND_HEAVY, 2f, 0.6f);
                blow(c, tower(c, on, size * 0.7, 2, 5), on, s.finaleDamage(), true, 0.4, 0.4);
            }
            if (end == 18) teddy.to(up(den, -4), 8);
        });
        return true;
    }

    /** Where the bear's left (0) or right (1) shoulder is. */
    private static Location shoulder(Location at, double face, int i, double size) {
        Vector f = new Vector(Math.sin(face), 0, Math.cos(face)), side = right(f);
        return up(at, size * 0.53).add(side.multiply(i == 0 ? -size * 0.27 : size * 0.27)).add(f.multiply(size * 0.05));
    }

    /** How an arm is turned that hangs from a shoulder and points at a place. */
    private static Quaternionf reach(Location shoulder, Location to) {
        Vector v = way(shoulder, to);
        return new Quaternionf().rotationTo(0, -1, 0, (float) v.getX(), (float) v.getY(), (float) v.getZ());
    }

    // =====================================================================================
    //                                        COLOSSUS
    // =====================================================================================

    /** Heat Seekers: rockets go up over your shoulders, turn around, and find somebody. */
    private boolean heatSeekers(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        int many = Math.max(1, Math.min(16, s.duration()));
        double r = Math.max(0.8, s.radius()), far = Math.max(6, s.range()), fast = 0.95;
        List<LivingEntity> prey = ahead(c, far, 0.72, 3);
        Location spot = spot(c);
        Act a = act(c);
        /** One of them. */
        final class Rocket {
            Location at;
            Vector way;
            Prop body;
            LivingEntity to;
            boolean gone;
        }
        Rocket[] all = new Rocket[many];
        Vector f = flat(p.getLocation()), side = right(f);
        a.go(many * 2 + 62, k -> {
            boolean flies = k < many * 2 + 2;
            for (int i = 0; i < many; i++) {
                int age = k - 1 - i * 2;
                if (age < 0) continue;
                if (age == 0) {
                    // (no more of them for a caster who went through a portal in the meantime)
                    if (p.getWorld() != spot.getWorld()) continue;
                    Rocket x = all[i] = new Rocket();
                    x.at = up(p.getLocation(), 1.7).add(side.clone().multiply(i % 2 == 0 ? -0.75 : 0.75)).subtract(f.clone().multiply(0.6));
                    x.way = Fx.up().add(side.clone().multiply((i % 2 == 0 ? -0.3 : 0.3) * (1 + i * 0.12))).subtract(f.clone().multiply(0.12)).normalize();
                    x.body = a.thing(Thing.ROCKET, x.at, 1.7, along(x.way));
                    x.to = prey.isEmpty() ? null : prey.get(i % prey.size());
                    d().smoke(x.at, STEAM, 1f, 14);
                    c.sound(x.at, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.2f, 0.6f + i * 0.05f);
                    flies = true;
                    continue;
                }
                Rocket x = all[i];
                if (x == null || x.gone) continue;
                flies = true;
                Location to = x.to != null && there(x.to) && x.to.getWorld() == x.at.getWorld() ? middle(x.to) : up(spot, 0.3);
                // up first, and then around in a wide bend, tighter and tighter
                if (age > 7) x.way = x.way.multiply(1 - Math.min(0.75, (age - 7) * 0.045)).add(way(x.at, to).multiply(Math.min(0.75, (age - 7) * 0.045)));
                if (x.way.lengthSquared() < 1e-4) x.way = way(x.at, to);
                x.way.normalize();
                double v = age < 8 ? 0.75 : fast + Math.min(0.5, (age - 8) * 0.03);
                Location next = x.at.clone().add(x.way.clone().multiply(v)), wall = age > 7 ? wall(x.at, next) : null;
                boolean there = to.distance(next) < 1 + v * 0.5;
                for (LivingEntity e : line(c, x.at, next, 0.6)) if (age > 7) there |= there(e);
                Location boom = wall != null ? wall : next;
                x.body.to(boom, 1).turn(along(x.way), 1);
                d().smoke(x.at, STEAM, 0.6f, 13);
                if (age % 2 == 0) d().sprite(t, x.at, FIRE, 230, 0.35f, 7);
                x.at = next;
                if (wall == null && !there && age < 58) continue;
                x.gone = true;
                x.body.burst();
                impact(c, boom, 1.2);
                c.sound(boom, Sound.ENTITY_GENERIC_EXPLODE, 1.3f, 1f);
                for (LivingEntity e : c.enemies(boom, r)) {
                    if (a.count(e, 3) == 0 || !c.hit(e, s.damage())) continue;
                    e.setVelocity(away(boom, e).multiply(0.25).setY(0.24));
                }
            }
            if (!flies) a.end();
        });
        return true;
    }

    /** Giant Steps: something as big as a tower walks by. Nobody sees more than its feet. */
    private boolean giantSteps(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        Location l0 = p.getLocation();
        Vector f = flat(l0), side = right(f);
        double r = Math.max(1, s.radius()), far = Math.max(5, s.range()), size = 5.2;
        int steps = 4, beat = 9;
        Act a = act(c);
        Location[] at = new Location[steps];
        Prop[] feet = new Prop[steps];
        Set<UUID> hurt = new HashSet<>();
        c.sound(l0, t.cast(), 1.6f, 0.5f);
        Location from = l0;
        for (int i = 0; i < steps; i++) {
            double on = 4.4 + (far - 4.4) * i / (steps - 1.0);
            // (over hills and down into valleys: from one step to the next)
            from = along(from, l0.clone().add(f.clone().multiply(on)).add(side.clone().multiply(i % 2 == 0 ? -1.05 : 1.05)));
            at[i] = from;
        }
        a.go(steps * beat + 26, k -> {
            for (int i = 0; i < steps; i++) {
                int age = k - 1 - i * beat;
                if (age == 0) {
                    feet[i] = a.standing(Thing.IRON_FOOT, up(at[i], 9).subtract(f.clone().multiply(2.5)), size, yaw(f).rotateX(-0.3f)).grow(3);
                    feet[i].to(up(at[i], 4.5).subtract(f.clone().multiply(0.8)), 5);
                }
                if (age >= 1 && age < 8 && age % 2 == 1) ring(up(at[i], 0.12), r * (1.2 - age * 0.05), k * 0.2, t.accent(), 1.4f);
                if (age == 6) feet[i].to(at[i], 2).turn(yaw(f), 2);
                if (age == 8) {
                    impact(c, up(at[i], 0.4), 2.2);
                    d().cracks(up(at[i], 0.05), t, (float) (r * 1.8), 40);
                    d().shockwave(up(at[i], 0.25), t, 0.5, r * 1.5, c.n(14), 8, 0.32f);
                    for (int j = 0; j < 7; j++) d().smoke(up(round(at[i], r * 0.9, j * TAU / 7), 0.3), STEAM, 1.7f, 18);
                    c.sound(at[i], Sound.ITEM_MACE_SMASH_GROUND_HEAVY, 1.8f, 0.6f);
                    c.sound(at[i], t.impact(), 1.6f, 0.5f);
                    for (LivingEntity e : tower(c, at[i], r, 2, 4)) {
                        if (!hurt.add(e.getUniqueId()) || !c.hit(e, s.damage())) continue;
                        e.setVelocity(away(at[i], e).multiply(0.35).setY(0.3));
                    }
                }
                // nobody stands in the iron
                if (age > 8 && age < 15) for (LivingEntity e : tower(c, at[i], 1.3, 1, 3)) push(c, e, away(at[i], e).multiply(0.28).setY(Math.min(0.05, e.getVelocity().getY())));
                if (age == 15) feet[i].to(up(at[i], 14).add(f.clone().multiply(2)), 9).turn(yaw(f).rotateX(0.35f), 6);
                if (age == 23) feet[i].gone(3);
            }
        });
        return true;
    }

    /** Orbital Laser: a beam as thick as a tree, out of the sky, that goes where you look. */
    private boolean orbitalLaser(Cast c) {
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        double r = Math.max(0.8, s.radius()), fast = 0.36, high = 26;
        int dur = Math.max(20, s.duration()), come = 16;
        Location[] at = {spot(c)};
        Act a = act(c).self();
        Prop orbiter = a.thing(Thing.ORBITER, up(at[0], high + 12), 7, yaw(0)).grow(5);
        orbiter.to(up(at[0], high), 12);
        Ray outer = a.ray(up(at[0], high), t.primary(), 200), mid = a.ray(up(at[0], high), t.accent(), 235), core = a.ray(up(at[0], high), Color.WHITE, 255);
        c.sound(at[0], t.cast(), 1.8f, 0.5f);
        Map<UUID, Integer> last = new HashMap<>();
        Vector down = new Vector(0, -1, 0);
        a.go(come + dur + 12, k -> {
            int t2 = k - come;
            if (t2 < 0) {
                // it aims: a thin red line, and circles that get smaller
                core.aim(up(at[0], high - 3), down, high - 3, 0.05, 1);
                if (k % 4 == 0) ring(up(at[0], 0.14), r * (2.2 - k / (double) come * 1.2), k * 0.3, t.primary(), 1.5f);
                if (k % 4 == 1) c.sound(at[0], Sound.BLOCK_NOTE_BLOCK_BIT, 1.2f, 0.8f + k * 0.06f);
                return;
            }
            if (t2 > dur) {
                if (t2 == dur + 1) {
                    for (Ray x : List.of(outer, mid, core)) x.aim(up(at[0], high - 3), down, high - 3, 0.01, 5);
                    orbiter.to(up(at[0], high + 16), 10);
                    c.sound(at[0], Sound.BLOCK_BEACON_DEACTIVATE, 1.8f, 0.6f);
                }
                return;
            }
            if (t2 == 0) {
                impact(c, up(at[0], 0.6), 2.2);
                c.sound(at[0], Sound.ENTITY_WARDEN_SONIC_BOOM, 1.8f, 0.7f);
            }
            // it can't turn as fast as they can look
            Location want = spot(c);
            Vector way = want.toVector().subtract(at[0].toVector()).setY(0);
            double far = way.length();
            if (far > 0.05) at[0] = ground(at[0].clone().add(way.multiply(Math.min(1, fast / far))), 3.5, 14);
            Location top = up(at[0], high - 3);
            double wide = r * (0.85 + 0.1 * Math.sin(k * 1.1));
            outer.aim(top, down, high - 3, wide, 1);
            mid.aim(top, down, high - 3, wide * 0.55, 1);
            core.aim(top, down, high - 3, wide * 0.24, 1);
            if (k % 2 == 0) orbiter.to(up(at[0], high), 3).turn(yaw(k * 0.02), 2);
            // where it was the ground glows, and is burnt black
            if (k % 2 == 0) for (int i = 0; i < 3; i++) a.paint(round(at[0], r * rnd().nextDouble(1.1), rnd().nextDouble(TAU)), i == 0 ? Material.MAGMA_BLOCK : i == 1 ? Material.COAL_BLOCK : Material.SMOOTH_BASALT);
            if (k % 6 == 0) d().quake(at[0], 2.2, 16);
            if (k % 3 == 0) {
                d().floor(up(at[0], 0.05), k % 2 == 0 ? FIRE : t.primary(), 225, (float) (r * 1.5), 26);
                for (int i = 0; i < 3; i++) d().spark(t, up(at[0], 0.2), up(round(at[0], r * 1.3, rnd().nextDouble(TAU)), 0.8 + rnd().nextDouble(1.8)), i == 0 ? Color.WHITE : FIRE, 235, 0.32f, 9);
                d().smoke(up(at[0], 0.3).add(some(r), 0, some(r)), STEAM, 1.5f, 20);
            }
            if (k % 12 == 0) c.sound(at[0], t.impact(), 1.5f, 0.6f);
            if (k % 20 == 5) c.sound(at[0], Sound.BLOCK_BEACON_AMBIENT, 1.8f, 0.5f);
            for (LivingEntity e : tower(c, at[0], r, 3, 14)) {
                Integer then = last.get(e.getUniqueId());
                if (then != null && k - then < 10) continue;
                last.put(e.getUniqueId(), k);
                if (!c.hit(e, s.damage(), then == null || third(k / 10))) continue;
                d().burst(middle(e), t, c.n(4), 1, 8);
                e.setVelocity(away(at[0], e).multiply(0.12).setY(0.12));
            }
        });
        return true;
    }
}

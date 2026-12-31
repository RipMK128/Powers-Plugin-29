package com.mythicpowers.ability;

import com.mythicpowers.fx.Displays;
import com.mythicpowers.fx.Fx;
import com.mythicpowers.fx.LightFont;
import com.mythicpowers.power.AbilitySpec;
import com.mythicpowers.power.Heads.Thing;
import com.mythicpowers.power.Status;
import com.mythicpowers.power.Theme;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** The abilities of Arachne, Corsair, Ferrum, Canvas and Psion (4.0.0). */
final class Wild extends Moves {

    Wild(AbilityEngine engine) {
        super(engine);
    }

    @Override
    boolean cast(Cast c) {
        int slot = c.slot();
        return switch (c.power()) {
            case ARACHNE -> slot == 1 ? tripwires(c) : slot == 2 ? eggSac(c) : theWeaver(c);
            case CORSAIR -> slot == 1 ? broadside(c) : slot == 2 ? walkThePlank(c) : ghostShip(c);
            case FERRUM -> slot == 1 ? oppositesAttract(c) : slot == 2 ? scrapyard(c) : railgun(c);
            case CANVAS -> slot == 1 ? brushstroke(c) : slot == 2 ? threeColours(c) : doodleArmy(c);
            case PSION -> slot == 1 ? telekinesis(c) : slot == 2 ? badThought(c) : poltergeist(c);
            default -> false;
        };
    }

    private static final Color SILK = Color.fromRGB(0xF2F6EC);
    private static final Color SMOKE = Color.fromRGB(0x8A8A90);

    // =====================================================================================
    //                                        ARACHNE
    // =====================================================================================

    /** Tripwires: five threads between five little spiders. Whoever runs into one is cut, and stuck for a moment. */
    private boolean tripwires(Cast c) {
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        Location mid = spot(c);
        double r = Math.max(1.5, s.radius());
        int dur = Math.max(20, s.duration()), many = 5, holds = 24;
        Act a = act(c);
        double turn = angle(way(c.player().getLocation(), mid).setY(0));
        List<Prop> spiders = new ArrayList<>();
        Location[] post = new Location[many];
        for (int i = 0; i < many; i++) {
            post[i] = ground(round(mid, r, turn + i * TAU / many), 2, 7);
            spiders.add(a.standing(Thing.SPIDER, post[i], 1.15, yaw(way(post[i], mid).setY(0))).grow(5));
            d().smoke(up(post[i], 0.3), t.secondary(), 0.9f, 10);
        }
        Ray[] threads = new Ray[many];
        Location[] from = new Location[many], to = new Location[many];
        for (int i = 0; i < many; i++) {
            // (a star with five points: every thread skips one spider)
            from[i] = up(post[i], 0.62);
            to[i] = up(post[(i + 2) % many], 0.62);
            threads[i] = a.ray(from[i], SILK, 235);
        }
        c.sound(mid, t.cast(), 1.1f, 1.4f);
        Map<UUID, Location> stuck = new HashMap<>();
        Map<UUID, Integer> since = new HashMap<>();
        int[] left = {many};
        a.go(dur + 6, k -> {
            for (LivingEntity e : c.enemies(mid, r + 6)) {
                Location where = stuck.get(e.getUniqueId());
                if (where != null && k - since.get(e.getUniqueId()) <= holds) hold(c, e, where);
            }
            for (int i = 0; i < many; i++) {
                if (threads[i] == null) continue;
                int age = k - 2 - i * 2;
                if (age < 0) continue;
                // it is spun from one spider to the other, and then it is there, hard to see
                double u = Math.min(1, age / 5.0);
                if (age <= 6 || k % 20 == i) threads[i].aim(from[i], to[i].toVector().subtract(from[i].toVector()), from[i].distance(to[i]) * u, u < 1 ? 0.11 : 0.055, 2);
                if (age == 1) c.sound(from[i], Sound.ENTITY_FISHING_BOBBER_THROW, 0.7f, 1.4f + i * 0.1f);
                if (u < 1 || k > dur) continue;
                for (LivingEntity e : line(c, from[i], to[i], 0.22)) {
                    if (stuck.containsKey(e.getUniqueId()) || !c.hit(e, s.damage())) continue;
                    stuck.put(e.getUniqueId(), e.getLocation());
                    since.put(e.getUniqueId(), k);
                    Location m = middle(e);
                    threads[i].aim(m, Fx.up(), 0.1, 0.004, 2);
                    threads[i] = null;
                    left[0]--;
                    // the thread winds around them
                    for (int n = 0; n < 3; n++) ring(up(e.getLocation(), 0.4 + n * 0.5), 0.6, n, SILK, 1.1f);
                    d().burst(m, t, c.n(7), 1.3, 9);
                    c.sound(m, t.impact(), 1.2f, 1.2f);
                    c.sound(m, Sound.ENTITY_ITEM_BREAK, 0.9f, 1.6f);
                    for (int n = 0; n < many; n++) spiders.get(n).turn(yaw(way(post[n], e.getLocation()).setY(0)), 3);
                    break;
                }
            }
            if (left[0] == 0 && since.values().stream().allMatch(then -> k - then > holds)) a.end();
        });
        return true;
    }

    /** Egg Sac: it hatches where it lands, and what comes out runs in all directions. */
    private boolean eggSac(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        int many = Math.max(1, Math.min(16, s.duration()));
        Location from = p.getEyeLocation().subtract(0, 0.3, 0), to = spot(c);
        double far = from.distance(to), size = 1.5, fast = 0.55;
        int flies = (int) Math.max(5, Math.min(16, far * 0.85)), lies = 14, runs = 34;
        Act a = act(c);
        Prop sac = a.thing(Thing.EGG_SAC, from, size);
        c.sound(from, Sound.ENTITY_SNOWBALL_THROW, 1f, 0.5f);
        /** One of the little ones. */
        final class Little {
            Location at;
            Vector dir;
            Prop body;
            boolean gone;
        }
        List<Little> all = new ArrayList<>();
        a.go(flies + lies + runs, k -> {
            if (k <= flies) {
                double u = k / (double) flies;
                sac.to(from.clone().add(to.toVector().subtract(from.toVector()).multiply(u)).add(0, Math.sin(Math.PI * u) * (1 + far * 0.12) + size * 0.42 * u, 0), 1).turn(yaw(k * 0.4).rotateX(k * 0.5f), 1);
                if (k == flies) {
                    c.sound(to, Sound.ENTITY_SLIME_SQUISH, 1.2f, 0.7f);
                    d().floor(up(to, 0.05), SILK, 130, 2.2f, lies + 8);
                }
                return;
            }
            int age = k - flies;
            if (age < lies) {
                // something moves in it, more and more
                if (age % 3 == 1) sac.size(size * (1 + 0.03 * age * (age % 2 == 0 ? 1 : 0.4)), 2);
                if (age % 4 == 0) c.sound(to, Sound.ENTITY_SPIDER_STEP, 0.9f, 1.2f + age * 0.05f);
                return;
            }
            if (age == lies) {
                sac.burst();
                Location at = up(to, 0.6);
                d().burst(at, t, c.n(12), 2, 11);
                d().shockwave(up(to, 0.25), t, 0.3, 2.6, c.n(10), 8, 0.24f);
                for (int i = 0; i < 6; i++) d().sprite(t, at.clone().add(some(0.7), some(0.5), some(0.7)), SILK, 230, 0.5f, 14);
                c.sound(at, t.impact(), 1.4f, 0.9f);
                c.sound(at, t.cast(), 1.1f, 1.7f);
                for (int i = 0; i < many; i++) {
                    Little x = new Little();
                    double w = i * TAU / many + 0.2;
                    x.dir = new Vector(Math.cos(w), 0, Math.sin(w));
                    x.at = to.clone();
                    x.body = a.standing(Thing.SPIDER, x.at, 1.05 + 0.2 * (i % 3), yaw(x.dir));
                    all.add(x);
                }
                return;
            }
            for (int i = 0; i < all.size(); i++) {
                Little x = all.get(i);
                if (x.gone) continue;
                // straight away at first, and then after whoever is close
                LivingEntity prey = age - lies < 4 ? null : nearest(c, up(x.at, 0.6), 6.5, e -> c.dealt().getOrDefault(e.getUniqueId(), 0.0) < 2 * s.damage() - 0.05);
                if (prey != null) {
                    Vector way = prey.getLocation().toVector().subtract(x.at.toVector()).setY(0);
                    if (way.lengthSquared() > 1e-3) x.dir = x.dir.multiply(0.6).add(way.normalize().multiply(0.4));
                }
                if (x.dir.lengthSquared() < 1e-3) x.dir = new Vector(1, 0, 0);
                x.dir.normalize();
                Location next = step(x.at.clone().add(x.dir.clone().multiply(fast)));
                if (Math.abs(next.getY() - x.at.getY()) > 2.3) next = x.at.clone();
                x.at = next;
                x.body.to(up(next, k % 4 < 2 ? 0.08 : 0), 1).turn(yaw(x.dir), 2);
                for (LivingEntity e : c.enemies(up(next, 0.6), 1.1)) {
                    if (a.count(e, 2) == 0) continue;
                    x.gone = true;
                    x.body.gone(4);
                    if (c.hit(e, s.damage())) {
                        d().burst(middle(e), t, c.n(5), 1, 8);
                        c.sound(next, Sound.ENTITY_PHANTOM_BITE, 0.9f, 1.5f);
                    }
                    break;
                }
            }
        });
        return true;
    }

    /** The Weaver: a spider as big as a house stands on her web, and stabs whoever is on it. */
    private boolean theWeaver(Cast c) {
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        Location at = spot(c);
        double r = Math.max(3, s.radius()), big = 7.5, leg = 5.4, high = 3.6;
        int dur = Math.max(20, s.duration()), come = 14, legs = 6, beat = 10;
        double face = angle(way(at, c.player().getLocation()).setY(0));
        // (at the far side of her web, so that the caster sees all of her)
        Location den = step(at.clone().subtract(new Vector(Math.sin(face), 0, Math.cos(face)).multiply(r * 0.5)));
        Act a = act(c);
        // she comes down on her thread
        Prop spider = a.standing(Thing.SPIDER, up(den, 17), big, yaw(face)).grow(4);
        Ray line = a.ray(up(den, 24), SILK, 220);
        c.sound(at, t.cast(), 1.8f, 0.4f);
        List<Ray> web = new ArrayList<>();
        for (int i = 0; i < 4; i++) web.add(a.ray(up(at, 0.1), SILK, 200));
        Net net = new Net(a, at, r);
        List<Prop> spears = new ArrayList<>();
        for (int i = 0; i < legs; i++) spears.add(a.thing(Thing.SPIDER_LEG, up(round(at, r * 0.6, i * TAU / legs), -leg), leg, yaw(i)));
        Location[] aim = new Location[legs];
        a.go(come + dur + 10, k -> {
            if (k <= come) {
                double u = k / (double) come, y = 17 * (1 - u * u);
                spider.to(up(den, y), 1);
                line.aim(up(den, 24), new Vector(0, -1, 0), Math.max(0.2, 24 - y - big * 0.5), 0.12, 1);
                for (int i = 0; i < 4; i++) {
                    double w = i * TAU / 8;
                    web.get(i).aim(up(round(at, r * u, w), 0.1), new Vector(-Math.cos(w), 0, -Math.sin(w)), 2 * r * u, 0.09, 1);
                }
                if (k == 4 || k == 9) net.spin(k == 4 ? 0.55 : 1);
                if (k == come) {
                    line.aim(up(den, 24), Fx.up(), 0.1, 0.004, 5);
                    impact(c, up(den, 0.6), 1.8);
                    c.sound(at, Sound.ENTITY_RAVAGER_ROAR, 1.5f, 0.6f);
                }
                return;
            }
            int t2 = k - come;
            List<LivingEntity> here = tower(c, at, r, 3, 5);
            // the web holds on to their feet
            if (t2 <= dur && k % 3 == 0) for (LivingEntity e : here) if (c.grip(e) > 0) engine.change(e, Attribute.MOVEMENT_SPEED, "web", -0.45, 6);
            if (t2 > dur) {
                if (t2 == dur + 1) spider.to(up(den, 20), 9);
                return;
            }
            LivingEntity prey = nearest(c, at, r, e -> true);
            if (prey != null && k % 8 == 0) spider.turn(yaw(way(den, prey.getLocation()).setY(0)), 8);
            int n = t2 / beat, now = t2 % beat;
            if (now == 1) {
                // three legs go up, each over somebody, or over nobody
                for (int i = 0; i < 3; i++) {
                    int q = (n * 3 + i) % legs;
                    LivingEntity e = here.isEmpty() ? null : here.get((n + i) % here.size());
                    aim[q] = e != null && i < here.size() ? ground(e.getLocation(), 4) : ground(round(at, r * Math.sqrt(rnd().nextDouble()) * 0.9, rnd().nextDouble(TAU)), 2, 6);
                    spears.get(q).to(up(aim[q], leg * 0.5 + high), 5).turn(yaw(way(at, aim[q]).setY(0)).rotateX((float) some(0.2)), 5);
                    ring(up(aim[q], 0.12), 1.2, k * 0.2, t.accent(), 1.2f);
                }
            }
            if (now == 7) for (int i = 0; i < 3; i++) {
                int q = (n * 3 + i) % legs;
                if (aim[q] != null) spears.get(q).to(up(aim[q], leg * 0.5 - 0.5), 2);
            }
            if (now == 9) {
                Set<UUID> hurt = new HashSet<>();
                for (int i = 0; i < 3; i++) {
                    int q = (n * 3 + i) % legs;
                    if (aim[q] == null) continue;
                    d().shockwave(up(aim[q], 0.2), t, 0.2, 1.8, c.n(6), 7, 0.22f);
                    d().cracks(up(aim[q], 0.05), t, 2f, 20);
                    c.sound(aim[q], t.impact(), 1.1f, 0.7f + i * 0.1f);
                    for (LivingEntity e : tower(c, aim[q], 1.5, 1.5, 3.5)) {
                        if (!hurt.add(e.getUniqueId()) || !c.hit(e, s.damage(), third(n + 1))) continue;
                        e.setVelocity(new Vector(some(0.1), 0.22, some(0.1)));
                    }
                }
            }
            if (t2 % 30 == 5) c.sound(at, Sound.ENTITY_SPIDER_STEP, 1.6f, 0.5f);
        });
        return true;
    }

    /** The rings of a web: threads that sag a little between eight others. */
    private final class Net {
        private final Act a;
        private final Location at;
        private final double r;

        private Net(Act a, Location at, double r) {
            this.a = a;
            this.at = at;
            this.r = r;
        }

        private void spin(double part) {
            for (int i = 0; i < 8; i++) {
                Location x = up(round(at, r * part, i * TAU / 8), 0.1), y = up(round(at, r * part, (i + 1) * TAU / 8), 0.1);
                a.ray(x, SILK, 190).between(x, y, 0.07, 3);
            }
        }
    }

    // =====================================================================================
    //                                        CORSAIR
    // =====================================================================================

    /** Broadside: four cannons beside you fire one after the other. */
    private boolean broadside(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        int many = Math.max(1, Math.min(8, s.duration()));
        double r = Math.max(0.8, s.radius()), size = 1.9;
        Location target = look(c, s.range()), here = p.getLocation();
        Vector f = flat(here), side = right(f);
        Act a = act(c);
        List<Prop> guns = new ArrayList<>();
        List<Location> stand = new ArrayList<>();
        double[] beside = new double[many];
        for (int i = 0; i < many; i++) {
            // two on every side of you, a little ahead: you see them, and they are never in your way
            int row = i / 2 + 1;
            beside[i] = (i % 2 == 0 ? -1 : 1) * (0.75 + row * 1.7);
            Location l = side(here, here.clone().add(side.clone().multiply(beside[i])).add(f.clone().multiply(1.1 + 0.9 * row)));
            stand.add(l);
            guns.add(a.standing(Thing.CANNON, l, size, yaw(f)).grow(5));
            d().smoke(up(l, 0.5), t.primary(), 1f, 12);
        }
        c.sound(here, Sound.BLOCK_PISTON_EXTEND, 1.2f, 0.5f);
        /** A ball in the air. */
        record Ball(Prop what, Location from, Location to, int start, int ticks) {}
        List<Ball> balls = new ArrayList<>();
        a.go(9 + many * 4 + 26, k -> {
            for (int i = 0; i < many; i++) {
                if (k != 7 + i * 4) continue;
                Location to = target.clone().add(side.clone().multiply(beside[i] * 0.42)), mouth = up(stand.get(i), size * 0.52).add(way(stand.get(i), to).setY(0.05).multiply(size * 0.5));
                Vector shot = way(mouth, to);
                guns.get(i).turn(yaw(shot), 1);
                balls.add(new Ball(a.thing(Thing.CANNONBALL, mouth, 0.85), mouth, to, k, (int) Math.max(4, Math.min(15, mouth.distance(to) * 0.55))));
                d().flash(mouth, Color.fromRGB(0xFFD08A), 2f, 5);
                for (int n = 0; n < 4; n++) d().smoke(mouth.clone().add(shot.clone().multiply(0.3 * n)).add(some(0.2), some(0.2), some(0.2)), SMOKE, 1.1f + n * 0.25f, 18);
                c.sound(mouth, t.cast(), 1.7f, 0.75f + 0.06f * i);
                c.sound(mouth, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1.3f);
                // it kicks back
                guns.get(i).to(stand.get(i).clone().subtract(f.clone().multiply(0.55)), 2);
            }
            for (int i = 0; i < many; i++) if (k == 11 + i * 4) guns.get(i).to(stand.get(i), 6);
            for (int i = 0; i < balls.size(); i++) {
                Ball b = balls.get(i);
                double u = (k - b.start) / (double) b.ticks, far = b.from.distance(b.to);
                Location at = b.from.clone().add(b.to.toVector().subtract(b.from.toVector()).multiply(Math.min(1, u))).add(0, Math.sin(Math.PI * Math.min(1, u)) * far * 0.09, 0);
                b.what.to(at, 1).turn(yaw(way(b.from, b.to)).rotateX(k * 0.5f), 1);
                d().sprite(t, at, k % 2 == 0 ? SMOKE : t.accent(), 210, 0.4f, 9);
                if (u < 1) continue;
                b.what.burst();
                balls.remove(i--);
                impact(c, at, 1.2);
                c.sound(at, Sound.ENTITY_GENERIC_EXPLODE, 1.4f, 0.8f);
                for (LivingEntity e : c.enemies(at, r)) {
                    if (a.count(e, 2) == 0 || !c.hit(e, s.damage())) continue;
                    e.setVelocity(away(at, e).multiply(0.35).setY(0.28));
                }
            }
        });
        return true;
    }

    /** Walk the Plank: it carries somebody up, and something waits below. */
    private boolean walkThePlank(Cast c) {
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        LivingEntity e = aimed(c, s.range());
        if (e == null) return c.miss("no target in sight");
        if (c.grip(e) <= 0) return c.fail("They're safe there!");
        Location foot = ground(e.getLocation(), 6);
        Vector f = way(c.player().getLocation(), foot).setY(0);
        if (f.lengthSquared() < 1e-4) f = flat(c.player().getLocation());
        // (from the left to the right as the caster sees it: they see who is on it, and what comes out of the ground)
        Vector ahead = right(f.normalize());
        double lift = Math.min(2.6, free(up(foot, e.getHeight() + 0.1), Fx.up(), 2.6)), size = 4.4, sharks = 5.6;
        Location sea = step(foot.clone().add(ahead.clone().multiply(1.6)));
        if (Math.abs(sea.getY() - foot.getY()) > 1.4) sea = foot;
        Location below = sea;
        Act a = act(c);
        Prop plank = a.thing(Thing.PLANK, up(foot, -0.3).subtract(ahead.clone().multiply(1.6)), size, along(ahead));
        Prop shark = a.standing(Thing.SHARK, up(below, -sharks - 1), sharks, yaw(ahead));
        dismount(e);
        d().floor(up(below, 0.06), t.primary(), 190, 4.4f, 44);
        c.sound(foot, Sound.BLOCK_PISTON_EXTEND, 1.3f, 0.7f);
        c.sound(foot, t.cast(), 0.9f, 1.3f);
        boolean[] bitten = {false};
        a.go(42, k -> {
            boolean here = there(e) && e.getWorld() == foot.getWorld() && flatDistance(e.getLocation(), foot) < 7;
            if (k <= 11) {
                double u = Math.min(1, k / 9.0), y = lift * u * u * (3 - 2 * u);
                plank.to(up(foot, y - 0.12).subtract(ahead.clone().multiply(1.6)), 1);
                if (here) carry(c, e, up(foot, y + 0.12), 0.9);
                // a fin goes around down there
                if (k == 2) shark.to(up(below, -sharks + 0.9), 4);
                if (k == 9) shark.to(up(below, -sharks - 0.6), 4);
            }
            if (k == 12) {
                plank.turn(along(ahead.clone().add(new Vector(0, -0.75, 0)).normalize()), 4);
                c.sound(foot, Sound.ENTITY_ITEM_BREAK, 1.2f, 0.6f);
            }
            if (k > 12 && k < 17 && here) carry(c, e, up(below, lift * (1 - (k - 12) / 6.0) + 0.3), 0.8);
            if (k == 15) {
                shark.to(up(below, -0.7), 4);
                c.sound(below, Sound.ENTITY_PLAYER_SPLASH, 1.8f, 0.5f);
            }
            if (k == 18) {
                for (int i = 0; i < 10; i++) d().sprite(t, up(round(below, 1.6, i * TAU / 10), 0.3), i % 2 == 0 ? t.accent() : t.primary(), 225, 0.6f, 14);
                d().shockwave(up(below, 0.25), t, 0.4, 3.4, c.n(14), 9, 0.3f);
                c.sound(below, Sound.ENTITY_RAVAGER_ROAR, 1f, 1.4f);
                c.sound(below, t.impact(), 1.6f, 0.7f);
                for (LivingEntity x : tower(c, below, 1.9, 1.5, 5)) {
                    if (!c.hit(x, s.damage())) continue;
                    bitten[0] = true;
                    impact(c, middle(x), 1.1);
                    x.setVelocity(away(below, x).multiply(0.3).setY(0.5));
                    engine.soften(x);
                }
            }
            if (k == 23) {
                shark.turn(yaw(ahead).rotateX(1.1f), 7);
                shark.to(up(below, -sharks - 1.5).add(ahead.clone().multiply(2.5)), 10);
            }
            if (k == 24) plank.to(up(foot, -1.4).subtract(ahead.clone().multiply(1.6)), 8);
        });
        return true;
    }

    /** The Ghost Ship: she sails right across the place you look at, and her guns fire on both sides. */
    private boolean ghostShip(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        Location mid = spot(c);
        double r = Math.max(3, s.radius()), size = 13, way = 24, deep = size * 0.18;
        int dur = Math.max(20, s.duration()), come = 10;
        Vector look = way(p.getLocation(), mid).setY(0);
        if (look.lengthSquared() < 1e-4) look = flat(p.getLocation());
        // from the left to the right as the caster sees it
        Vector f = right(look.normalize());
        Act a = act(c);
        Location start = mid.clone().subtract(f.clone().multiply(way / 2));
        Prop ship = a.standing(Thing.GHOST_SHIP, up(start, -size), size, yaw(f));
        c.sound(mid, Sound.BLOCK_BELL_RESONATE, 2f, 0.5f);
        c.sound(mid, t.cast(), 1.8f, 0.4f);
        /** A ball in the air, and whom it will hit. */
        record Ball(Prop what, Location from, LivingEntity to, int start, int ticks, boolean effect) {}
        List<Ball> balls = new ArrayList<>();
        Map<UUID, Integer> rammed = new HashMap<>();
        a.go(come + dur + 16, k -> {
            double u = Math.max(0, Math.min(1, (k - come * 0.6) / (double) dur)), up = k < come ? -size * (1 - k / (double) come) - deep : -deep;
            boolean sinks = k > come + dur;
            Location at = start.clone().add(f.clone().multiply(way * u)), sea = step(up(at, 0));
            double y = (Math.abs(sea.getY() - mid.getY()) < 3 ? sea.getY() : mid.getY()) + up + Math.sin(k * 0.13) * 0.25;
            at.setY(sinks ? y - (k - come - dur) * 0.75 : y);
            if (k % 2 == 0) ship.to(at, 2).turn(yaw(f).rotateX((float) (sinks ? 0.05 * (k - come - dur) : Math.sin(k * 0.1) * 0.05)).rotateZ((float) Math.sin(k * 0.08) * 0.07f), 2);
            Location water = at.clone();
            water.setY(at.getY() + deep);
            if (k % 3 == 0 && !sinks) {
                // the bow wave
                for (int i = -1; i <= 1; i += 2) d().sprite(t, water.clone().add(f.clone().multiply(size * 0.4)).add(right(f).multiply(i * (1.4 + rnd().nextDouble(0.8)))).add(0, 0.3, 0), i > 0 ? t.accent() : t.primary(), 215, 0.8f, 14);
                d().smoke(water.clone().add(some(3), 0.4, some(3)), t.primary(), 1.5f, 18);
            }
            for (int i = 0; i < balls.size(); i++) {
                Ball b = balls.get(i);
                double w = (k - b.start) / (double) b.ticks;
                Location to = there(b.to) && b.to.getWorld() == mid.getWorld() ? middle(b.to) : null;
                if (to == null || to.distanceSquared(b.from) > 30 * 30) {
                    b.what.gone(2);
                    balls.remove(i--);
                    continue;
                }
                Location now = b.from.clone().add(to.toVector().subtract(b.from.toVector()).multiply(Math.min(1, w))).add(0, Math.sin(Math.PI * Math.min(1, w)) * 1.4, 0);
                b.what.to(now, 1);
                d().sprite(t, now, t.accent(), 215, 0.32f, 8);
                if (w < 1) continue;
                b.what.burst();
                balls.remove(i--);
                if (!c.hit(b.to, s.damage(), b.effect)) continue;
                d().burst(to, t, c.n(6), 1.4, 9);
                d().flash(to, t.accent(), 1.8f, 6);
                c.sound(to, t.impact(), 1f, 0.9f);
                b.to.setVelocity(away(b.from, b.to).multiply(0.3).setY(0.22));
            }
            if (k < come || sinks) return;
            // whoever is in her way
            for (LivingEntity e : line(c, water.clone().subtract(f.clone().multiply(size * 0.4)).add(0, 0.8, 0), water.clone().add(f.clone().multiply(size * 0.48)).add(0, 0.8, 0), 2)) {
                Integer then = rammed.get(e.getUniqueId());
                push(c, e, f.clone().multiply(0.55).setY(0.2));
                if (then != null && k - then < 12) continue;
                rammed.put(e.getUniqueId(), k);
                if (c.hit(e, s.damage(), then == null)) c.sound(middle(e), Sound.ENTITY_ZOMBIE_ATTACK_IRON_DOOR, 1.1f, 0.6f);
            }
            if ((k - come) % 9 != 3) return;
            // a salvo: at the three closest, from the side they are on
            int n = 0;
            for (LivingEntity e : nearest(c, up(water, 1), r, 3)) {
                Vector to = way(water, e.getLocation());
                double on = to.dot(f);
                Location gun = water.clone().add(f.clone().multiply(Math.max(-0.3, Math.min(0.3, on)) * size + n * 0.8)).add(right(f).multiply(to.dot(right(f)) > 0 ? 1.9 : -1.9)).add(0, 1.3, 0);
                balls.add(new Ball(a.thing(Thing.CANNONBALL, gun, 0.75), gun, e, k, (int) Math.max(4, Math.min(11, gun.distance(middle(e)) * 0.8)), third((k - come) / 9 + 1)));
                d().flash(gun, t.accent(), 1.8f, 5);
                d().smoke(gun, SMOKE, 1.5f, 16);
                n++;
            }
            c.sound(water, Sound.ENTITY_GENERIC_EXPLODE, n > 0 ? 1.5f : 0.7f, 0.9f);
        });
        return true;
    }

    // =====================================================================================
    //                                        FERRUM
    // =====================================================================================

    private static final Color PLUS = Color.fromRGB(0xFF3448), MINUS = Color.fromRGB(0x3C78FF);

    /** Opposites Attract: one of them is plus, the other one is minus. */
    private boolean oppositesAttract(Cast c) {
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        LivingEntity one = aimed(c, s.range());
        if (one == null) return c.miss("no target in sight");
        if (c.grip(one) <= 0) return c.fail("They're safe there!");
        double r = Math.max(1.5, s.radius());
        LivingEntity two = nearest(c, middle(one), r, e -> e != one && c.grip(e) > 0);
        // (nobody else is close: then it is a ball of iron that comes for them)
        Vector aside = right(way(c.player().getLocation(), one.getLocation()).setY(0));
        Location iron = up(ground(one.getLocation().add(aside.multiply(Math.min(6, free(middle(one), aside, 6)))), 1, 6), 1.1);
        int charge = 12, most = 18;
        Act a = act(c);
        Prop plus = a.thing(Thing.PLUS, up(one.getLocation(), one.getHeight() + 1.1), 1.8).grow(4);
        Prop minus = a.thing(Thing.MINUS, two == null ? up(iron, 2.2) : up(two.getLocation(), two.getHeight() + 1.1), 1.8).grow(4);
        Prop ball = two == null ? a.thing(Thing.IRON_BALL, iron, 3).grow(5) : null;
        c.sound(middle(one), t.cast(), 1.4f, 0.8f);
        Location[] at = {iron};
        a.go(charge + most + 4, k -> {
            if (!there(one) || two != null && !there(two) || one.getWorld() != iron.getWorld() || two != null && two.getWorld() != iron.getWorld()) {
                a.end();
                return;
            }
            Location x = middle(one), y = two == null ? at[0] : middle(two);
            Quaternionf turn = yaw(k * 0.25);
            plus.to(up(one.getLocation(), one.getHeight() + 1.1), 1).turn(turn, 1);
            minus.to(two == null ? up(at[0], 2.2) : up(two.getLocation(), two.getHeight() + 1.1), 1).turn(turn, 1);
            if (k % 3 == 0) {
                Fx.bolt(x, y, k % 2 == 0 ? PLUS : MINUS, 0.8f, 0.35);
                d().spark(t, x, y, t.accent(), 225, 0.2f, 5);
            }
            if (k < charge) {
                if (k % 4 == 1) c.sound(x, Sound.BLOCK_NOTE_BLOCK_BASS, 0.8f, 0.6f + k * 0.07f);
                return;
            }
            double far = x.distance(y);
            if (far > 1.9 && k < charge + most) {
                Vector to = way(x, y);
                double fast = Math.min(1.5, 0.35 + (k - charge) * 0.13);
                dismount(one);
                push(c, one, to.clone().multiply(fast).setY(Math.max(-0.2, to.getY() * fast) + 0.08));
                engine.soften(one);
                if (two != null) {
                    dismount(two);
                    push(c, two, to.clone().multiply(-fast).setY(Math.max(-0.2, -to.getY() * fast) + 0.08));
                    engine.soften(two);
                } else {
                    at[0].subtract(to.clone().multiply(Math.min(fast, far - 1)));
                    ball.to(at[0], 1).turn(yaw(k * 0.6).rotateX(k * 0.7f), 1);
                }
                return;
            }
            // clang
            Location m = x.clone().add(y).multiply(0.5);
            impact(c, m, 2.3);
            for (int i = 0; i < 8; i++) d().spark(t, m, m.clone().add(some(3), rnd().nextDouble(2.6), some(3)), i % 2 == 0 ? PLUS : MINUS, 235, 0.28f, 9);
            c.sound(m, Sound.BLOCK_ANVIL_LAND, 1.7f, 0.6f);
            c.sound(m, t.impact(), 1.4f, 0.8f);
            for (LivingEntity e : c.enemies(m, 2.6)) {
                if (!c.hit(e, s.damage())) continue;
                e.setVelocity(away(m, e).multiply(0.4).setY(0.35));
            }
            a.end();
        });
        return true;
    }

    /** Scrapyard: everything that is made of iron flies to you, and then all of it flies where you look. */
    private boolean scrapyard(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        int dur = Math.max(10, s.duration()), many = 10;
        double far = Math.max(4, s.range()), r = 2.3, fast = 1.35;
        Act a = act(c).self();
        List<Prop> junk = new ArrayList<>();
        List<Location> lies = new ArrayList<>();
        Location l0 = p.getLocation();
        for (int i = 0; i < many; i++) {
            Location l = ground(round(l0, 6 + rnd().nextDouble(3), i * TAU / many + some(0.3)), 2, 6);
            lies.add(l);
            junk.add(a.thing(i % 3 == 0 ? Thing.GEAR : Thing.SCRAP, up(l, 0.3), 0.6 + 0.16 * (i % 4), yaw(i).rotateX(1.2f)).grow(4));
        }
        c.sound(l0, t.cast(), 1.4f, 0.6f);
        Set<UUID> met = new HashSet<>(), hurt = new HashSet<>();
        Location[] at = new Location[many];
        Vector[] v = new Vector[many];
        a.go(dur + (int) Math.ceil(far / fast) + 2, k -> {
            Location m = up(p.getLocation(), 1);
            if (k < dur) {
                double turn = k * 0.13;
                for (int i = 0; i < many; i++) {
                    // it comes one after the other, and then it goes around them
                    double u = Math.max(0, Math.min(1, (k - 3 - i * 1.2) / 9.0)), w = turn + i * TAU / many;
                    Location ring = round(m, r, w).add(0, -0.45 + 0.3 * Math.sin(k * 0.1 + i * 2), 0);
                    at[i] = up(lies.get(i), 0.3).add(ring.toVector().subtract(up(lies.get(i), 0.3).toVector()).multiply(u * u));
                    if (k % 2 == 0) junk.get(i).to(at[i], Displays.WITH_THEM).turn(yaw(w * 2 + i).rotateX((float) (k * 0.2 + i)), 2);
                    if (u > 0.9 && u < 1) c.sound(ring, Sound.BLOCK_ANVIL_LAND, 0.35f, 1.4f);
                }
                if (k > 10) ward(c, m, r, met, Sound.ENTITY_ITEM_BREAK);
                if (k % 14 == 1) c.sound(m, Sound.BLOCK_CHAIN_PLACE, 1f, 0.5f);
                return;
            }
            if (k == dur) {
                Location eye = p.getEyeLocation();
                Vector dir = eye.getDirection().normalize();
                Location aim = eye.clone().add(dir.clone().multiply(far));
                for (int i = 0; i < many; i++) {
                    if (at[i] == null) at[i] = m.clone();
                    // (what is behind them doesn't fly through them)
                    v[i] = way(at[i], aim).add(new Vector(some(0.2), some(0.07), some(0.2))).normalize().multiply(fast);
                }
                d().shockwave(m, t, 0.5, 3, c.n(12), 7, 0.28f);
                c.sound(m, Sound.BLOCK_PISTON_EXTEND, 1.8f, 0.5f);
                c.sound(m, Sound.ENTITY_GENERIC_EXPLODE, 1f, 1.2f);
                return;
            }
            for (int i = 0; i < many; i++) {
                if (v[i] == null) continue;
                Location next = at[i].clone().add(v[i]), wall = wall(at[i], next);
                junk.get(i).to(wall != null ? wall : next, 1).turn(yaw(k * 0.7 + i).rotateX(k * 0.9f), 1);
                if (k % 2 == 0) d().sprite(t, at[i], i % 2 == 0 ? t.accent() : t.primary(), 210, 0.28f, 7);
                for (LivingEntity e : line(c, at[i], next, 0.75)) {
                    if (!hurt.add(e.getUniqueId()) || !c.hit(e, s.damage())) continue;
                    impact(c, middle(e), 1);
                    c.sound(middle(e), Sound.BLOCK_ANVIL_LAND, 1.2f, 0.9f);
                    e.setVelocity(v[i].clone().multiply(0.5).setY(0.3));
                }
                at[i] = next;
                if (wall == null) continue;
                v[i] = null;
                d().burst(wall, t, c.n(3), 0.8, 7);
                c.sound(wall, Sound.ENTITY_ITEM_BREAK, 0.7f, 0.8f);
            }
        });
        return true;
    }

    /** Railgun: two rails beside your shoulder, and five shots that go through everybody. */
    private boolean railgun(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        double far = Math.max(5, s.range()), wide = Math.max(0.3, s.radius()), size = 2.1;
        int dur = Math.max(20, s.duration()), every = 20, shots = Math.max(1, dur / every);
        Act a = act(c).self();
        Prop[] rails = new Prop[2];
        Location l0 = p.getEyeLocation();
        for (int i = 0; i < 2; i++) rails[i] = a.thing(Thing.RAIL, l0, size, along(l0.getDirection())).grow(5);
        c.sound(l0, t.cast(), 1.4f, 0.5f);
        a.go(shots * every + 6, k -> {
            Location eye = p.getEyeLocation();
            Vector dir = eye.getDirection().normalize(), side = right(dir), over = side.clone().crossProduct(dir).normalize();
            // at their right shoulder: they see where it points, and past it
            Location base = eye.clone().add(side.clone().multiply(1.35)).subtract(over.clone().multiply(0.85)).add(dir.clone().multiply(1.5));
            int now = k % every, n = k / every;
            double kick = now < 5 && n > 0 ? 0.5 * (1 - now / 5.0) : 0;
            for (int i = 0; i < 2; i++) rails[i].to(base.clone().add(over.clone().multiply(i == 0 ? 0.3 : -0.3)).subtract(dir.clone().multiply(kick)), Displays.WITH_THEM).turn(along(dir), 2);
            if (now == 6 && n < shots) c.sound(eye, Sound.BLOCK_BEACON_POWER_SELECT, 0.8f, 1.2f + n * 0.12f);
            if (now > 8 && now < 18 && k % 2 == 0 && n < shots) d().spark(t, base.clone().subtract(dir), base.clone().add(dir.clone().multiply(1.6)), k % 4 == 0 ? PLUS : MINUS, 235, 0.2f, 3);
            if (now != 0 || n < 1) return;
            // (from the eye, so it hits what they look at; the light comes out of the rails)
            double free = free(eye, dir, far);
            Location end = eye.clone().add(dir.clone().multiply(free)), mouth = base.clone().add(dir.clone().multiply(1.6));
            Vector shot = way(mouth, end);
            double length = mouth.distance(end);
            d().beam(mouth, shot, length, t.primary(), 210, 0.7f, 9);
            d().beam(mouth, shot, length, Color.WHITE, 255, 0.22f, 7);
            for (double at = 2; at < length; at += 4.5) Fx.ring(mouth.clone().add(shot.clone().multiply(at)), shot, 0.55 + at * 0.012, 14, at, at % 9 < 4.5 ? PLUS : MINUS, 1f);
            d().flash(mouth, t.accent(), 1.6f, 5);
            c.sound(mouth, t.impact(), 1.9f, 0.7f);
            c.sound(mouth, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1.3f, 1.5f);
            if (free < far - 0.1) impact(c, end.clone().subtract(dir.clone().multiply(0.3)), 1);
            for (LivingEntity e : line(c, eye, end, wide)) {
                if (!c.hit(e, s.damage(), third(n))) continue;
                d().burst(middle(e), t, c.n(6), 1.4, 9);
                e.setVelocity(dir.clone().multiply(0.7).setY(0.22));
            }
        });
        return true;
    }

    // =====================================================================================
    //                                        CANVAS
    // =====================================================================================

    private static Color hue(double h) { return Theme.hsv((float) h, 0.85f, 1f); }

    /** The colours of the paint, one after the other. */
    private static final Material[] PAINT = {Material.RED_CONCRETE, Material.ORANGE_CONCRETE, Material.YELLOW_CONCRETE, Material.LIME_CONCRETE, Material.LIGHT_BLUE_CONCRETE, Material.BLUE_CONCRETE, Material.PURPLE_CONCRETE, Material.MAGENTA_CONCRETE};

    /** Brushstroke: for a moment the giant brush is where you look, and what it painted bursts. */
    private boolean brushstroke(Cast c) {
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        int paints = Math.max(8, s.duration()), waits = 6;
        double r = Math.max(0.6, s.radius()), size = 4.4, most = 18;
        Act a = act(c).self();
        Location[] at = {spot(c)};
        List<Location> line = new ArrayList<>();
        line.add(at[0].clone());
        Prop brush = a.standing(Thing.BRUSH, at[0], size, new Quaternionf()).grow(3);
        c.sound(at[0], t.cast(), 1.2f, 0.9f);
        double[] painted = {0};
        Set<UUID> hurt = new HashSet<>();
        a.go(paints + waits + 40, k -> {
            if (k <= paints) {
                // it follows their eyes, over the ground
                Location want = spot(c);
                Vector way = want.toVector().subtract(at[0].toVector());
                double far = way.length();
                if (far > 0.05 && painted[0] < most) at[0] = step(at[0].clone().add(way.multiply(Math.min(1, 1.05 / far))));
                brush.to(at[0], 1).turn(new Quaternionf().rotateZ((float) Math.sin(k * 0.5) * 0.25f).rotateX((float) Math.cos(k * 0.4) * 0.2f), 2);
                Location last = line.get(line.size() - 1);
                double gap = last.distance(at[0]);
                if (gap >= 0.8 || k == 1) {
                    if (k > 1) {
                        painted[0] += gap;
                        line.add(at[0].clone());
                    }
                    // (4.5.0: real paint on real blocks)
                    a.turf(at[0], r + 0.3, PAINT[line.size() * PAINT.length / 24 % PAINT.length]);
                    if (!d().breaks()) d().floor(up(at[0], 0.05 + 0.002 * line.size()), hue(line.size() * 0.055), 235, (float) (r * 1.5), paints + waits + 14 - k + line.size());
                    c.sound(at[0], Sound.ENTITY_SLIME_SQUISH, 0.5f, 1.2f);
                }
                if (k == paints) brush.gone(5);
                return;
            }
            int n = (k - paints - waits) * 2;
            if (n < 0) return;
            for (int i = n; i < n + 2; i++) {
                if (i >= line.size()) {
                    a.end();
                    return;
                }
                Location x = line.get(i);
                Color c0 = hue(i * 0.055);
                for (int j = 0; j < 4; j++) d().spark(t, up(x, 0.1), x.clone().add(some(1.1), 1.2 + rnd().nextDouble(1.8), some(1.1)), j % 2 == 0 ? c0 : Color.WHITE, 235, 0.4f, 11);
                d().flash(up(x, 0.6), c0, 1.6f, 6);
                if (i % 2 == 0) c.sound(x, t.impact(), 1f, 0.8f + i * 0.03f);
                for (LivingEntity e : tower(c, x, r, 1.5, 3.2)) {
                    if (!hurt.add(e.getUniqueId()) || !c.hit(e, s.damage())) continue;
                    impact(c, middle(e), 1);
                    e.setVelocity(away(x, e).multiply(0.2).setY(0.55));
                    engine.soften(e);
                }
            }
        });
        return true;
    }

    /** Three Colours: red burns, blue sticks, yellow blinds, and where they mix it hurts the most. */
    private boolean threeColours(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        Color[] paint = {Color.fromRGB(0xFF2B3A), Color.fromRGB(0x2F7BFF), Color.fromRGB(0xFFD21F)};
        double r = Math.max(1, s.radius());
        Location from = p.getEyeLocation().subtract(0, 0.4, 0), mid = spot(c);
        double far = from.distance(mid), turn = angle(way(p.getLocation(), mid).setY(0));
        int flies = (int) Math.max(6, Math.min(16, far * 0.8));
        Act a = act(c);
        Prop[] buckets = new Prop[3];
        Location[] to = new Location[3];
        for (int i = 0; i < 3; i++) {
            // they come down in a triangle, close enough together to mix in its middle
            to[i] = ground(round(mid, r * 0.62, turn + i * TAU / 3), 2, 6);
            buckets[i] = a.thing(Thing.BUCKET, from, 1.05, yaw(turn + i));
        }
        c.sound(from, Sound.ENTITY_SNOWBALL_THROW, 1.2f, 0.6f);
        a.go(flies + 12, k -> {
            for (int i = 0; i < 3; i++) {
                int age = k - i * 3;
                if (age < 0 || age > flies) continue;
                double u = age / (double) flies;
                Location at = from.clone().add(to[i].toVector().subtract(from.toVector()).multiply(u)).add(0, Math.sin(Math.PI * u) * (1.2 + far * 0.14), 0);
                if (age < flies) {
                    buckets[i].to(at, 1).turn(yaw(turn).rotateX(age * 0.55f), 1);
                    d().sprite(t, at, paint[i], 230, 0.4f, 12);
                    continue;
                }
                buckets[i].burst();
                Location b = up(to[i], 0.5);
                d().floor(up(to[i], 0.05 + i * 0.012), paint[i], 235, (float) (r * 1.9), 46);
                d().flash(b, paint[i], 2.4f, 7);
                for (int j = 0; j < 12; j++) d().spark(t, b, up(round(to[i], r * (0.5 + rnd().nextDouble(0.6)), j * TAU / 12), 0.2 + rnd().nextDouble(1.2)), paint[i], 235, 0.42f, 11);
                c.sound(b, t.impact(), 1.4f, 0.8f + i * 0.15f);
                c.sound(b, Sound.ENTITY_SLIME_SQUISH, 1.3f, 0.6f);
                for (LivingEntity e : tower(c, to[i], r, 1.5, 3)) {
                    if (!c.hit(e, s.damage(), false)) continue;
                    plugin.combat().applyStatus(c, e, i == 0 ? Status.BURN : i == 1 ? Status.SLOW : Status.BLIND, s.damage());
                    if (i == 1 && c.grip(e) > 0) engine.change(e, Attribute.MOVEMENT_SPEED, "paint", -0.45, 50);
                    e.setVelocity(new Vector(some(0.08), 0.24, some(0.08)));
                }
            }
        });
        return true;
    }

    /** Doodle Army: stick figures jump out of the sketchbook and fight for you. */
    private boolean doodleArmy(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        int dur = Math.max(20, s.duration()), many = 6, every = 13;
        double r = Math.max(4, s.radius()), fast = 0.46;
        Location den = spot(c);
        Act a = act(c);
        a.turf(den, r * 0.9, Material.WHITE_CONCRETE);
        /** One of them. */
        final class Doodle {
            Location at;
            Vector dir;
            Prop body;
            int punched = -99;
        }
        List<Doodle> army = new ArrayList<>();
        Location l0 = p.getLocation();
        Vector f = flat(l0), side = right(f);
        for (int i = 0; i < many; i++) {
            Doodle x = new Doodle();
            x.dir = f.clone();
            x.at = side(l0, l0.clone().add(side.clone().multiply((i - (many - 1) / 2.0) * 1.25)).add(f.clone().multiply(1.6 + (i % 2) * 0.9)));
            x.body = a.standing(Thing.STICKMAN, x.at, 1.9, yaw(f)).grow(4 + i);
            d().flash(up(x.at, 1), hue(i / (double) many), 1.4f, 7);
            army.add(x);
        }
        c.sound(l0, t.cast(), 1.6f, 1.1f);
        a.go(dur + 6, k -> {
            if (k > dur) return;
            for (int i = 0; i < army.size(); i++) {
                Doodle x = army.get(i);
                int no = i;
                // everybody takes another one, as long as there are enough of them
                List<LivingEntity> all = nearest(c, den, r, 6);
                LivingEntity prey = all.isEmpty() ? null : all.get(no % all.size());
                boolean busy = k - x.punched < 6;
                Vector want = prey != null ? prey.getLocation().toVector().subtract(x.at.toVector()).setY(0) : round(den, 2.6, k * 0.05 + no * TAU / many).toVector().subtract(x.at.toVector()).setY(0);
                double far = want.length();
                if (far > 1e-2) x.dir = x.dir.multiply(0.5).add(want.normalize().multiply(0.5));
                if (x.dir.lengthSquared() < 1e-3) x.dir = f.clone();
                x.dir.normalize();
                // they don't stand in one another
                for (Doodle o : army) if (o != x && o.at.distanceSquared(x.at) < 0.8) x.dir.add(away2(o.at, x.at).multiply(0.35)).normalize();
                double close = prey == null ? 0.4 : 1.05 + prey.getWidth() / 2;
                if (far > close && !busy) {
                    Location next = step(x.at.clone().add(x.dir.clone().multiply(Math.min(fast * (far > 6 ? 1.5 : 1), far - close + 0.1))));
                    if (Math.abs(next.getY() - x.at.getY()) < 2.3) x.at = next;
                    else x.at = prey != null && k % 20 == 0 ? step(prey.getLocation()) : x.at;
                }
                boolean punch = prey != null && !busy && far <= close + 0.35 && k - x.punched >= every && Math.abs(prey.getLocation().getY() - x.at.getY()) < 2.6;
                x.body.to(up(x.at, busy ? 0.25 : Math.abs(Math.sin(k * 0.6 + no)) * 0.14), 1).turn(yaw(x.dir).rotateX(busy ? 0.5f : 0f), 2);
                if (!punch) continue;
                x.punched = k + rnd().nextInt(3);
                int n = a.count(prey, 9);
                if (n == 0 || !c.hit(prey, s.damage(), third(n))) continue;
                Location m = middle(prey);
                d().hitStar(m, t);
                d().burst(m, t, c.n(3), 0.9, 7);
                c.sound(m, Sound.ENTITY_PLAYER_ATTACK_STRONG, 0.9f, 0.95f + rnd().nextFloat() * 0.2f);
                prey.setVelocity(x.dir.clone().multiply(0.12).setY(0.1));
            }
        });
        a.last(() -> {
            // somebody rubs them out
            for (Doodle x : army) d().smoke(up(x.at, 0.9), Color.WHITE, 1.2f, 14);
            c.sound(army.get(0).at, Sound.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.2f, 0.7f);
        });
        return true;
    }

    /** From one place away to another, flat. */
    private static Vector away2(Location from, Location to) {
        Vector v = to.toVector().subtract(from.toVector()).setY(0);
        return v.lengthSquared() < 1e-6 ? new Vector(some(1) + 0.01, 0, some(1)).normalize() : v.normalize();
    }

    // =====================================================================================
    //                                         PSION
    // =====================================================================================

    /** Telekinesis: somebody hangs where you look, until you let them fall. */
    private boolean telekinesis(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        LivingEntity e = aimed(c, s.range());
        if (e == null) return c.miss("no target in sight");
        if (c.grip(e) <= 0) return c.fail("They're safe there!");
        int dur = Math.max(10, s.duration());
        double r = Math.max(1, s.radius());
        double[] far = {Math.max(4.5, Math.min(12, p.getEyeLocation().distance(middle(e))))};
        Act a = act(c).self();
        dismount(e);
        List<Ray> threads = List.of(a.ray(middle(e), t.primary(), 170).notFor(p), a.ray(middle(e), t.accent(), 235).notFor(p));
        c.sound(middle(e), t.cast(), 1.4f, 0.8f);
        // pieces of the ground they stood on come with them
        Location torn = ground(e.getLocation(), 4);
        BlockData soil = up(torn, -0.3).getBlock().getBlockData();
        List<BlockDisplay> rocks = new ArrayList<>();
        if (d().breaks() && soil.getMaterial().isOccluding()) {
            d().quake(torn, 3.2, 40);
            for (int i = 0; i < 7; i++) {
                BlockDisplay x = d().block(up(torn, 0.8), soil, Displays.blockTf(new Vector3f(0, -0.6f, 0), yaw(i), 0.3f, 0.3f, 0.3f), 0);
                x.setTeleportDuration(2);
                rocks.add(a.keep(x));
            }
        }
        a.go(dur + 16, k -> {
            if (!there(e) || e.getWorld() != p.getWorld() || e.getLocation().distanceSquared(p.getLocation()) > 40 * 40) {
                a.end();
                return;
            }
            Location m = middle(e), eye = p.getEyeLocation();
            if (k <= dur) {
                Vector dir = eye.getDirection().normalize();
                double free = Math.max(2.5, free(eye, dir, far[0]) - 0.7);
                Location want = eye.clone().add(dir.multiply(Math.min(far[0], free))).subtract(0, e.getHeight() / 2, 0);
                // (never into the ground, and a little up at first, so that everybody sees it)
                Location g = ground(want, 1, 6);
                if (want.getY() < g.getY() + 0.9) want.setY(g.getY() + 0.9);
                carry(c, e, want, 1.05);
                if (k % 2 == 0) for (int i = 0; i < rocks.size(); i++) {
                    BlockDisplay x = rocks.get(i);
                    if (!x.isValid()) continue;
                    x.teleport(m);
                    double w = k * 0.16 + i * TAU / 7, wide = 1.5 + 0.3 * (i % 3);
                    float big = 0.32f + 0.12f * (i % 3);
                    x.setInterpolationDelay(0);
                    x.setInterpolationDuration(2);
                    x.setTransformation(Displays.blockTf(new Vector3f((float) (Math.cos(w) * wide), (float) (Math.sin(k * 0.1 + i * 2) * 0.8), (float) (Math.sin(w) * wide)), new Quaternionf().rotationXYZ(k * 0.09f + i, k * 0.07f, 0), big, big, big));
                }
                if (k % 2 == 0) {
                    Location head = eye.clone().add(0, 0.25, 0);
                    threads.get(0).between(head, m, 0.16 + 0.05 * Math.sin(k), 2);
                    threads.get(1).between(head, m, 0.05, 2);
                    Fx.ring(m, new Vector(Math.sin(k * 0.13), 1.4, Math.cos(k * 0.13)), 1.15, 18, k * 0.3, k % 4 == 0 ? t.accent() : t.primary(), 1.1f);
                }
                if (k % 10 == 1) c.sound(m, Sound.BLOCK_BEACON_AMBIENT, 1.2f, 1.6f);
                if (k == dur) {
                    for (Ray x : threads) x.aim(m, Fx.up(), 0.1, 0.004, 2);
                    push(c, e, new Vector(0, -2.2, 0));
                    c.sound(m, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.5f, 0.5f);
                }
                return;
            }
            Location g = ground(e.getLocation(), 4);
            boolean down = e.isOnGround() || e.getLocation().getY() - g.getY() < 0.4 || k == dur + 15;
            if (!down) {
                push(c, e, new Vector(0, -2.2, 0));
                return;
            }
            impact(c, up(g, 0.5), 2.3);
            for (BlockDisplay x : rocks) d().remove(x);
            if (!rocks.isEmpty()) pieces(up(g, 0.8), g.getY(), soil.getMaterial(), 10, 3);
            c.sound(g, t.impact(), 1.6f, 0.7f);
            for (LivingEntity x : c.enemies(up(g, 0.8), r)) {
                if (!c.hit(x, s.damage())) continue;
                x.setVelocity(x == e ? new Vector(0, 0.32, 0) : away(g, x).multiply(0.5).setY(0.35));
            }
            a.end();
        });
        return true;
    }

    /** Bad Thought: it sits on somebody's head until it bursts, and then it sits on the next one. */
    private boolean badThought(Cast c) {
        Player p = c.player();
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        LivingEntity first = aimed(c, s.range());
        if (first == null) return c.miss("no target in sight");
        int many = Math.max(1, Math.min(12, s.duration())), sits = 13;
        double jump = 10, fast = 1.15;
        Act a = act(c);
        Location[] at = {p.getEyeLocation().add(p.getEyeLocation().getDirection().multiply(1.2))};
        LivingEntity[] on = {first};
        int[] since = {-1}, done = {0};
        Set<UUID> had = new HashSet<>();
        Prop thought = a.thing(Thing.THOUGHT, at[0], 1.3).grow(4);
        c.sound(at[0], t.cast(), 1.1f, 1.2f);
        a.go(many * (sits + 16), k -> {
            LivingEntity e = on[0];
            if (!there(e) || e.getWorld() != at[0].getWorld() || e.getLocation().distanceSquared(at[0]) > 40 * 40) {
                // (whoever had it is gone: on to somebody else)
                e = nearest(c, at[0], jump, x -> !had.contains(x.getUniqueId()));
                if (e == null) {
                    a.end();
                    return;
                }
                on[0] = e;
                since[0] = -1;
            }
            Location head = up(e.getLocation(), e.getHeight() + 1.15);
            if (since[0] < 0) {
                double far = at[0].distance(head);
                at[0].add(way(at[0], head).multiply(Math.min(far, fast)));
                thought.to(at[0], 1).turn(yaw(way(at[0], p.getEyeLocation()).setY(0)), 2);
                d().sprite(t, at[0], k % 2 == 0 ? t.primary() : t.secondary(), 215, 0.42f, 11);
                if (far <= fast + 0.1) {
                    since[0] = k;
                    c.sound(head, Sound.ENTITY_WARDEN_HEARTBEAT, 1.2f, 1.3f);
                }
                return;
            }
            int age = k - since[0];
            at[0] = head;
            thought.to(head, 1).pose(yaw(way(head, p.getEyeLocation()).setY(0)).rotateZ((float) Math.sin(k * 1.3) * 0.02f * age), 1.3 + age * 0.13, 2);
            if (age % 5 == 0) c.sound(head, Sound.ENTITY_WARDEN_HEARTBEAT, 1f, 1.3f + age * 0.05f);
            if (age < sits) return;
            had.add(e.getUniqueId());
            if (c.hit(e, s.damage())) {
                impact(c, up(e.getLocation(), e.getHeight() * 0.8), 1.6);
                c.sound(head, t.impact(), 1.4f, 1f + done[0] * 0.1f);
                e.setVelocity(new Vector(some(0.1), 0.2, some(0.1)));
            }
            LivingEntity next = ++done[0] >= many ? null : nearest(c, at[0], jump, x -> !had.contains(x.getUniqueId()));
            if (next == null) {
                a.end();
                return;
            }
            thought.size(1.3, 3);
            on[0] = next;
            since[0] = -1;
        });
        return true;
    }

    /** Poltergeist: everything that stood in the room flies around in circles. */
    private boolean poltergeist(Cast c) {
        AbilitySpec s = c.spec();
        Location at = spot(c);
        // (close to the caster the circles are smaller: a wardrobe that flew past right before their eyes hid everything, 4.1.0)
        double r = Math.max(3, s.radius());
        r = Math.max(Math.min(r, 4.4), Math.min(r, (flatDistance(at, c.player().getLocation()) - 2.4) / 0.92));
        poltergeist(c, at, r);
        return true;
    }

    private void poltergeist(Cast c, Location at, double r) {
        AbilitySpec s = c.spec();
        Theme t = c.theme();
        int dur = Math.max(20, s.duration()), come = 12, many = 11;
        Act a = act(c);
        // (the floor of the house it used to live in)
        a.turf(at, r + 1.2, Material.DARK_OAK_PLANKS, Material.SPRUCE_PLANKS);
        Thing[] kind = {Thing.CHAIR, Thing.TABLE, Thing.CHAIR, Thing.WARDROBE};
        double[] size = {1.7, 2.1, 1.7, 2.9};
        List<Prop> all = new ArrayList<>();
        double[] far = new double[many], angle = new double[many], speed = new double[many], high = new double[many];
        for (int i = 0; i < many; i++) {
            // an inner circle and an outer one, one of them goes the other way
            boolean inner = i % 3 == 0;
            far[i] = inner ? r * 0.36 : r * (0.66 + 0.08 * (i % 4));
            angle[i] = i * TAU / many * (inner ? 3 : 1);
            speed[i] = inner ? -0.13 : 0.1;
            high[i] = 1 + 0.5 * (i % 3);
            all.add(a.thing(kind[i % 4], up(round(at, far[i], angle[i]), -2.5), size[i % 4], yaw(i)));
        }
        a.keep(d().carpet(up(at, 0.07), LightFont.Pic.WHIRL, t.primary(), 170, 0f, (float) (r * 2.2), 8, 0));
        c.sound(at, t.cast(), 1.7f, 0.5f);
        c.sound(at, Sound.ENTITY_VEX_CHARGE, 1.4f, 0.5f);
        Map<UUID, Integer> last = new HashMap<>();
        a.go(come + dur + 14, k -> {
            int end = k - come - dur;
            double up = Math.min(1, k / (double) come);
            if (end < 0) {
                Location[] now = new Location[many];
                for (int i = 0; i < many; i++) {
                    angle[i] += speed[i] * up;
                    // (what is on the inner circle dives through the middle again and again, where whoever was looked at stands)
                    double wide = i % 3 == 0 ? far[i] * (0.62 + 0.5 * Math.sin(k * 0.13 + i * 1.3)) : far[i];
                    now[i] = round(at, wide, angle[i]).add(0, -2.5 + (2.5 + high[i] + 0.6 * Math.sin(k * 0.12 + i)) * up, 0);
                    // (over the caster's own head, never through it)
                    double close = flatDistance(now[i], c.player().getLocation());
                    if (close < 4.6 && Math.abs(now[i].getY() - c.player().getLocation().getY()) < 5) now[i].add(0, (4.6 - close) * 1.3, 0);
                    if (k % 2 == 0) all.get(i).to(now[i], 2).turn(yaw(k * 0.11 + i).rotateX((float) (0.5 * Math.sin(k * 0.09 + i))).rotateZ((float) (0.5 * Math.cos(k * 0.07 + i))), 2);
                }
                if (k % 16 == 1) c.sound(at, Sound.ENTITY_PHANTOM_SWOOP, 1.2f, 0.5f);
                if (k < come) return;
                for (LivingEntity e : tower(c, at, r + 1.5, 2, 5)) {
                    Integer then = last.get(e.getUniqueId());
                    if (then != null && k - then < 10) continue;
                    Location m = middle(e);
                    for (int i = 0; i < many; i++) {
                        if (now[i].distanceSquared(m) > (i % 4 == 3 ? 4 : 2.6)) continue;
                        last.put(e.getUniqueId(), k);
                        if (!c.hit(e, s.damage(), third(k / 10))) break;
                        d().burst(m, t, c.n(5), 1.2, 8);
                        c.sound(m, Sound.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR, 1.1f, 0.8f);
                        // along with what hit them, and a little further in
                        Vector on = right(way(at, now[i]).setY(0)).multiply(speed[i] > 0 ? 0.4 : -0.4);
                        e.setVelocity(on.add(way(m, up(at, 1)).multiply(0.14)).setY(0.2));
                        break;
                    }
                }
                return;
            }
            if (end == 0) {
                for (int i = 0; i < many; i++) all.get(i).to(up(round(at, r * 0.5, angle[i]), 7), 6).turn(yaw(i * 2).rotateX(1.2f), 6);
                c.sound(at, Sound.ENTITY_VEX_CHARGE, 1.6f, 0.4f);
            }
            if (end == 6) for (int i = 0; i < many; i++) all.get(i).to(up(round(at, 1.2, i * 2.4), 0.6), 3);
            if (end == 9) {
                impact(c, up(at, 0.8), 2.8);
                d().shockwave(up(at, 0.3), t, 0.5, r, c.n(22), 10, 0.36f);
                c.sound(at, Sound.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, 1.8f, 0.5f);
                c.sound(at, t.impact(), 2f, 0.5f);
                for (int i = 0; i < 9; i++) a.fling(i % 3 == 0 ? Thing.CHAIR : Thing.PLANK, up(at, 1), 0.7 + rnd().nextDouble(0.5), new Vector(some(0.5), 0.35 + rnd().nextDouble(0.35), some(0.5)), 0.06, 26);
                for (Prop x : all) x.burst();
                blow(c, tower(c, at, r * 0.75, 2, 5), at, s.finaleDamage(), true, 0.6, 0.4);
            }
        });
        // (what was flung flies on for a moment)
    }
}

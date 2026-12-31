package com.mythicpowers.ability;

import com.mythicpowers.fx.Displays;
import com.mythicpowers.fx.Fx;
import com.mythicpowers.fx.LightFont.Pic;
import com.mythicpowers.fx.Sounds;
import com.mythicpowers.hud.HudFont;
import com.mythicpowers.power.Heads;
import com.mythicpowers.power.Heads.Thing;
import com.mythicpowers.power.Power;
import com.mythicpowers.power.Theme;
import com.mythicpowers.util.Clients;
import io.papermc.paper.math.Position;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Levelled;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The film somebody sees when they unlock their second or third ability (4.6.0). They are lifted up out of the fight, everything turns black, and out of the dark comes what the new
 * ability is made of: something else for each of the 80. It is a film, not a view out of their own eyes: it has a camera of its own.
 * <p>
 * Nobody else sees any of it but how they go up, and how they come back down. For the server they stand where they stood all the time (nobody can see or hurt them there), and only their
 * own game is told that it looks through another pair of eyes. The black room is only there in their game too. So whatever happens, nothing can get lost and nothing stays behind.
 */
final class Intro extends Moves {

    Intro(AbilityEngine engine) { super(engine); }

    @Override
    boolean cast(Cast c) { return false; }

    // =====================================================================================
    //                                      THE CAMERA
    // =====================================================================================

    /** What a player's own game looks through. The server itself knows nothing about it. */
    interface Lens {
        /** Their game thinks that they only watch: no hand, no hotbar, no crosshair. Or it knows again what they really are. */
        void watch(Player p, boolean yes) throws ReflectiveOperationException;

        /** They see what this entity would see. */
        void through(Player p, Entity e) throws ReflectiveOperationException;

        /** The entity is there now, and looks exactly this way. (A teleport only knows 256 directions, and the picture would jerk.) */
        void aim(Player p, Entity e, Location to) throws ReflectiveOperationException;
    }

    /** With the messages the server itself uses for that. Paper's API has no way to send them, so its classes are asked by name, like for the orb that rides its player (fx.Riding). */
    private record Packets(Method player, Method entity, Field connection, Method send, Constructor<?> event, Object mode, Constructor<?> camera, Constructor<?> sync, Constructor<?> values,
                           Constructor<?> point) implements Lens {

        /** @return null if this server can't do it */
        static Lens create(Player anyone, Logger log) {
            try {
                String game = "net.minecraft.network.protocol.game.Clientbound";
                Class<?> event = Class.forName(game + "GameEventPacket"), camera = Class.forName(game + "SetCameraPacket"), sync = Class.forName(game + "EntityPositionSyncPacket"),
                        values = Class.forName("net.minecraft.world.entity.PositionMoveRotation"), point = Class.forName("net.minecraft.world.phys.Vec3"),
                        entity = Class.forName("net.minecraft.world.entity.Entity");
                Field mode = event.getField("CHANGE_GAME_MODE");
                Method handle = anyone.getClass().getMethod("getHandle"), any = Class.forName(anyone.getClass().getPackageName() + ".CraftEntity").getMethod("getHandle");
                handle.setAccessible(true);
                any.setAccessible(true);
                Field connection = handle.invoke(anyone).getClass().getField("connection");
                Method send = null;
                for (Method m : connection.getType().getMethods()) {
                    if (m.getName().equals("send") && m.getParameterCount() == 1 && m.getParameterTypes()[0].isAssignableFrom(event)) send = m;
                }
                if (send == null) throw new NoSuchMethodException("this server's classes are different");
                send.setAccessible(true);
                return new Packets(handle, any, connection, send, event.getConstructor(mode.getType(), float.class), mode.get(null), camera.getConstructor(entity),
                        sync.getConstructor(int.class, values, boolean.class), values.getConstructor(point, point, float.class, float.class), point.getConstructor(double.class, double.class, double.class));
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                log.log(Level.INFO, "The film for a new ability can't be shown on this server, so there is only a title (" + ex + ").");
                return null;
            }
        }

        private void send(Player p, Object packet) throws ReflectiveOperationException {
            Object to = connection.get(player.invoke(p));
            if (to != null) send.invoke(to, packet);
        }

        @Override
        public void watch(Player p, boolean yes) throws ReflectiveOperationException {
            @SuppressWarnings("deprecation") int own = p.getGameMode().getValue();
            send(p, event.newInstance(mode, (float) (yes ? 3 : own)));
        }

        @Override
        public void through(Player p, Entity e) throws ReflectiveOperationException { send(p, camera.newInstance(entity.invoke(e))); }

        @Override
        public void aim(Player p, Entity e, Location to) throws ReflectiveOperationException {
            send(p, sync.newInstance(e.getEntityId(), values.newInstance(point.newInstance(to.getX(), to.getY(), to.getZ()), point.newInstance(0.0, 0.0, 0.0), to.getYaw(), to.getPitch()), false));
        }
    }

    /** Null until somebody sees the first film, and on a server where it doesn't work. (The tests have one of their own.) */
    private Lens lens;
    private boolean asked;

    // =====================================================================================
    //                                       THE STAGE
    // =====================================================================================

    /**
     * A black room high up in the sky, with black water in it that everything is mirrored in. It is only there in one player's game: on the server not one block changes. The room keeps out the
     * light of the sky, so in it there is only as much light as the film wants.
     */
    private static final class Room {
        private static final int WIDE = 20, HIGH = 25, DEEP = 14;
        private final Player p;
        private final World world;
        private final int x, y, z;
        /** The middle, right on the water. */
        private final Location mid;
        private final Map<Position, BlockData> all = new HashMap<>(), changed = new HashMap<>();
        private boolean open;

        private Room(Player p, int x, int y, int z) {
            this.p = p;
            this.world = p.getWorld();
            this.x = x;
            this.y = y;
            this.z = z;
            // (that is how high water stands)
            this.mid = new Location(world, x + 0.5, y + 0.8889, z + 0.5);
        }

        /** The place for it over somebody: as low as possible, because their game has to work out anew how dark it is under it. Null: there is something up there. */
        private static Room over(Player p) {
            Location l = p.getLocation();
            World w = l.getWorld();
            for (int[] off : new int[][]{{0, 0}, {12, 0}, {-12, 0}, {0, 12}, {0, -12}}) {
                int x = l.getBlockX() + off[0], z = l.getBlockZ() + off[1], y = Math.max(l.getBlockY() + 12, top(w, x, z) + 4) + DEEP;
                if (y <= w.getMaxHeight() - HIGH - 1) return new Room(p, x, y, z);
            }
            return null;
        }

        /** The highest block there. */
        private static int top(World w, int x, int z) {
            int top = w.getMinHeight();
            for (int dx = -WIDE; dx <= WIDE; dx++) for (int dz = -WIDE; dz <= WIDE; dz++) {
                if (!w.isChunkLoaded(x + dx >> 4, z + dz >> 4)) return w.getMaxHeight();
                top = Math.max(top, w.getHighestBlockYAt(x + dx, z + dz));
            }
            return top;
        }

        private void open() {
            if (open) return;
            open = true;
            BlockData black = Material.BLACK_CONCRETE.createBlockData(), water = Material.WATER.createBlockData();
            for (int dx = -WIDE; dx <= WIDE; dx++) for (int dz = -WIDE; dz <= WIDE; dz++) {
                boolean edge = Math.abs(dx) == WIDE || Math.abs(dz) == WIDE;
                for (int dy = -DEEP; dy <= HIGH; dy++) {
                    if (edge || dy == -DEEP || dy == HIGH) all.put(Position.block(x + dx, y + dy, z + dz), black);
                    else if (dy == 0) all.put(Position.block(x + dx, y + dy, z + dz), water);
                }
            }
            p.sendMultiBlockChange(all);
        }

        /** A block looks like this from now on. */
        private void set(Location at, BlockData what) {
            Position b = Position.block(at.getBlockX(), at.getBlockY(), at.getBlockZ());
            if (!what.equals(all.put(b, what))) changed.put(b, what);
        }

        /** So much light comes from this place now (0: none, 15: the most there is). */
        private void light(Location at, int level) {
            BlockData to = (level <= 0 ? Material.AIR : Material.LIGHT).createBlockData();
            if (to instanceof Levelled l) l.setLevel(Math.min(15, level));
            set(at, to);
        }

        /** The same, if there is nothing at all. */
        private void fill(Position b, BlockData what) {
            if (all.putIfAbsent(b, what) == null) changed.put(b, what);
        }

        private void tell() {
            if (!open || changed.isEmpty()) return;
            p.sendMultiBlockChange(changed);
            changed.clear();
        }

        /** They see what is really there again. */
        private void close() {
            if (!open) return;
            open = false;
            if (!p.isOnline() || p.getWorld() != world) return;
            Map<Position, BlockData> back = new HashMap<>();
            for (Position at : all.keySet()) if (world.isChunkLoaded(at.blockX() >> 4, at.blockZ() >> 4)) back.put(at, world.getBlockAt(at.blockX(), at.blockY(), at.blockZ()).getBlockData());
            if (!back.isEmpty()) p.sendMultiBlockChange(back);
        }
    }

    // =====================================================================================
    //                                       THE FILM
    // =====================================================================================

    /** What happens in each tick of a part of the film, from 0 on. */
    private interface Scene {
        void at(int k);
    }

    /** From 0 to 1, softly. */
    private static double ease(double u) {
        double x = Math.max(0, Math.min(1, u));
        return x * x * (3 - 2 * x);
    }

    /** Where something is in tick k that goes from 0 (at `from`) to 1 (at `to`), softly. */
    private static double go(int k, int from, int to) { return ease((k - from) / (double) Math.max(1, to - from)); }

    /** The same, faster and faster, like something that falls. */
    private static double fall(int k, int from, int to) {
        double x = Math.max(0, Math.min(1, (k - from) / (double) Math.max(1, to - from)));
        return x * x;
    }

    /** The same, fast at first, like something that is thrown up. */
    private static double burst(int k, int from, int to) {
        double x = 1 - Math.max(0, Math.min(1, (k - from) / (double) Math.max(1, to - from)));
        return 1 - x * x * x;
    }

    private static double mix(double a, double b, double u) { return a + (b - a) * u; }

    private static final Quaternionf FRONT = new Quaternionf();
    private static final BlockData BARRIER = Material.BARRIER.createBlockData();
    private static final Quaternionf FLAT = new Quaternionf().rotationX((float) -Math.PI / 2);

    /**
     * Starts the film.
     * @param real  false: they only watch it once more (/power intro). Nobody else sees anything of it then, they aren't safe while they watch, and it ends when something hurts them
     * @param after once it is over, however it ends (or null)
     * @return false if there can't be one: not on this server, not here, or not in this player's game
     */
    boolean play(Player p, Power power, int slot, boolean real, Runnable after) {
        if (filming(p) || !can(p) || foot(p) == null) return false;
        Room room = Room.over(p);
        if (room == null) return false;
        if (p.isInsideVehicle()) p.leaveVehicle();
        Location foot = foot(p);
        if (foot == null) return false;
        // (what they have open would be before the picture. Their chat stays)
        if (container(p)) p.closeInventory();
        plugin.firstWords().hush(p);
        Film film = new Film(new Cast(plugin, p, power, plugin.powers().spec(power, slot), slot, plugin.powers().fx(power)), room, foot, real, after);
        films.put(p.getUniqueId(), film);
        try {
            film.start();
        } catch (RuntimeException | LinkageError ex) {
            film.a.end();
            throw ex;
        }
        return true;
    }

    /**
     * True if this player's game can show a film at all: with the letters of the bars and of the poster in its pack (an older pack that a server sends from its own address, sounds.url, doesn't have
     * them), and on a server where the camera works. (Games before 1.21.11 don't know the figure that plays them in it.)
     */
    boolean can(Player p) {
        if (!asked) lens = Packets.create(p, plugin.getLogger());
        asked = true;
        return lens != null && d().pictures() && plugin.sounds().menus(p) && Clients.seesSprites(p) && !plugin.particleView().active(p);
    }

    /** From this height over the ground a film can still begin (somebody jumps while they fight): then it begins on the ground. */
    private static final double JUMP = 3.5;

    /**
     * Where somebody stands while they see a film, or null while they fall or glide. A server that doesn't allow flying throws out whoever was in the air when it last heard of them, and during a
     * film it doesn't hear of them (4.6.1).
     */
    @SuppressWarnings("deprecation")
    static Location foot(Player p) {
        boolean rides = p.isInsideVehicle();
        Location l = p.getLocation();
        if (!rides && (stands(p) || p.isFlying())) return l;
        if (p.isGliding()) return null;
        for (double y = 0; y <= JUMP; y += 0.25) if (up(l, -y).getBlock().isLiquid()) return up(l, -y);
        RayTraceResult ground = wallHit(up(l, 0.1), up(l, -JUMP));
        if (ground == null) return null;
        l.setY(Math.min(l.getY(), ground.getHitPosition().getY()));
        return l;
    }

    /** True while they have a chest, a menu or something like it open. */
    private static boolean container(Player p) {
        InventoryType x = p.getOpenInventory().getTopInventory().getType();
        return x != InventoryType.CRAFTING && x != InventoryType.CREATIVE;
    }

    /** Everybody who sees a film right now. */
    private final Map<UUID, Film> films = new HashMap<>();

    boolean filming(Player p) { return films.containsKey(p.getUniqueId()); }

    /** They have seen enough of it (they sneaked): it goes on with the end. */
    void skip(Player p) {
        Film f = films.get(p.getUniqueId());
        if (f != null && plugin.getConfig().getBoolean("unlock.intro-skippable", true)) f.skip();
    }

    /** It is over at once: they roll, or their game mode is another one now. */
    void end(Player p) {
        Film f = films.get(p.getUniqueId());
        if (f != null) f.a.end();
    }

    /** Somebody who only watches a film once more is hurt, or is somewhere else all of a sudden: it is over at once. */
    void hurt(Player p) {
        Film f = films.get(p.getUniqueId());
        if (f != null && !f.real) f.a.end();
    }

    /** How long the end of whom they killed takes, in ticks, how long their film waits for what they are doing, and how long at most. */
    private static final int FIRST = 44, SOON = 150, PATIENCE = 600;

    /**
     * Somebody has just unlocked an ability by a kill. First everybody sees how that ends, and what they are doing themselves goes on: then their film begins, as soon as they stand somewhere.
     * @param instead there is no film for them: then this has to do
     * @param after   once it is over
     */
    void soon(Player p, Power power, int slot, Runnable instead, Runnable after) {
        boolean[] told = {false};
        Runnable once = () -> {
            if (!told[0]) after.run();
            told[0] = true;
        };
        new BukkitRunnable() {
            private int waited = FIRST;

            @Override
            public void run() {
                waited += 4;
                if (!p.isOnline() || plugin.powers().get(p) != power) {
                    cancel();
                    once.run();
                    return;
                }
                boolean late = waited > PATIENCE;
                // (somebody who goes on fighting has their film in the middle of it. Only an ability that carries or hides them comes first)
                boolean busy = waited < SOON ? engine.busy(p) || !stands(p) || p.isInsideVehicle() || container(p) : plugin.combat().hidden(p) || engine.lifted(p) || foot(p) == null;
                if (!late && (busy || p.isDead() || p.isSleeping() || p.isGliding() || filming(p) || plugin.powers().isRolling(p))) return;
                cancel();
                try {
                    if (!late && play(p, power, slot, true, once)) return;
                } catch (RuntimeException | LinkageError ex) {
                    plugin.getLogger().log(Level.WARNING, "The film for " + p.getName() + " could not start", ex);
                }
                if (told[0]) return;
                instead.run();
                once.run();
            }
        }.runTaskTimer(plugin, FIRST, 4L);
    }

    @SuppressWarnings("deprecation")
    private static boolean stands(Player p) { return p.isOnGround() || p.isInWater() || p.isClimbing(); }

    private final class Film {
        /** How long each part is, in ticks: up into the sky, black, alone in the dark, their face, what comes, the gift, the poster, and back down. */
        private static final int UP = 44, BLACK = 16, ALONE = 40, FACE = 26, COMES = 62, GIFT = 20, POSTER = 50, BACK = 34;
        /** How long nobody can hurt them after it, in ticks. */
        private static final int SAFE = 30;
        /** The tick of COMES in which it is there: it strikes, roars or slams. */
        private static final int BEAT = 40;

        private final Cast c;
        private final Player p;
        private final Room room;
        private final boolean real;
        private final Runnable after;
        private final Act a;
        private final Location start;
        /** How much air they had left (somebody can be under water when it begins). */
        private final int air;
        private final Theme t;
        private final Color own, other;
        private final List<Part> parts = new ArrayList<>();
        private final BossBar bar = BossBar.bossBar(Component.empty(), 0f, BossBar.Color.WHITE, BossBar.Overlay.PROGRESS);
        private Component said = Component.empty();
        private int wide;
        private int bars, now, first;
        /** Where the camera is, and where it is going to be in this tick. */
        private Location eye, aim;
        private double shaking, held = 0.05;
        private final List<Bit> bits = new ArrayList<>();
        private Hero hero;
        /** Everybody on the stage. */
        private final List<Hero> people = new ArrayList<>();
        /** Everything out of the pack that stands or flies there, and whether it has begun to come. */
        private final List<Twin> twins = new ArrayList<>();
        private boolean begun;
        /** How far something has pushed the player back, and lifted them off the water. */
        private double back, high;
        private Scene star = k -> {};
        /** The camera while it comes, if the star has one of its own. */
        private Scene view;

        private Film(Cast c, Room room, Location foot, boolean real, Runnable after) {
            this.c = c;
            this.p = c.player();
            this.room = room;
            this.real = real;
            this.after = after;
            this.a = act(c);
            this.start = foot;
            this.air = p.getRemainingAir();
            this.t = c.theme();
            this.own = t.primary();
            this.other = t.accent();
            this.eye = p.getEyeLocation();
        }

        // ------------------------------------------------------------------ places. The player stands in the middle and looks ahead, to where it comes from

        /** A place on the stage: so far to the player's right, over the water, and ahead of them. */
        private Location at(double side, double up, double far) { return room.mid.clone().add(side, up, -far); }

        /** The same place on the other side of the water. */
        private Location mirror(Location l) {
            Location m = l.clone();
            m.setY(2 * room.mid.getY() - l.getY());
            return m;
        }

        /** How something is turned, as the water shows it: upside down. (Nothing can really be mirrored, but almost everything is the same on its left and on its right.) */
        private static Quaternionf over(Quaternionf q) { return new Quaternionf(-q.x, q.y, -q.z, q.w).rotateZ((float) Math.PI); }

        // ------------------------------------------------------------------ the camera

        private ItemDisplay camera(Location at) {
            ItemDisplay x = at.getWorld().spawn(at, ItemDisplay.class, e -> {
                e.setVisibleByDefault(false);
                e.setPersistent(false);
                e.setTeleportDuration(3);
            });
            p.showEntity(plugin, x);
            a.last(x::remove);
            return x;
        }

        /** The camera is there, and looks at that place. */
        private void look(Location from, Location to) {
            aim = from.clone();
            aim.setDirection(to.toVector().subtract(from.toVector()));
        }

        private void send(ItemDisplay cam, Location to) {
            Location l = to.clone();
            // (somebody holds it in their hands)
            double k = a.tick();
            l.add(Math.sin(k * 0.083) * held, Math.sin(k * 0.117 + 1) * held, Math.sin(k * 0.071 + 2) * held);
            if (shaking > 0.01) {
                Location by = l.clone().add(some(shaking * 0.13), some(shaking * 0.13), some(shaking * 0.13));
                // (in a corridor not into the wall)
                if (by.getBlock().isPassable()) l = by;
                l.setYaw(l.getYaw() + (float) some(shaking * 2.4));
                l.setPitch(Math.max(-90, Math.min(90, l.getPitch() + (float) some(shaking * 2.4))));
                shaking *= 0.87;
            }
            try {
                lens.aim(p, cam, l);
            } catch (ReflectiveOperationException ex) {
                throw new IllegalStateException(ex);
            }
        }

        /** The camera from place to place on the stage. */
        private void look(double side, double up, double far, double toSide, double toUp, double toFar) { look(at(side, up, far), at(toSide, toUp, toFar)); }

        private void shake(double hard) { shaking = Math.max(shaking, hard); }

        // ------------------------------------------------------------------ the screen

        private static Duration ticks(int n) { return Duration.ofMillis(n * 50L); }

        /** The whole screen turns into one colour. */
        private void fade(int rgb, int in, int stay, int out) { p.showTitle(Title.title(HudFont.whole(rgb), Component.empty(), Title.Times.times(ticks(in), ticks(stay), ticks(out)))); }

        private void bars(int step) {
            if (step == bars) return;
            if (bars == 0) p.showBossBar(bar);
            bars = step;
            if (step == 0) {
                p.hideBossBar(bar);
                p.sendActionBar(Component.empty());
                return;
            }
            bar.name(HudFont.topBar(step));
            low();
        }

        private void low() {
            if (bars == 0) return;
            boolean hint = a.tick() > UP + BLACK && now < parts.size() - 1 && plugin.getConfig().getBoolean("unlock.intro-skippable", true);
            p.sendActionBar(Component.empty().append(HudFont.lowBar(bars)).append(hint ? HudFont.hint("SNEAK TO SKIP", wide) : Component.empty()).append(said));
        }

        /** The power says this, under the picture. */
        private void say(String words) {
            String who = c.power().displayName() + "  ";
            boolean quiet = words == null || words.isEmpty();
            wide = quiet ? 0 : HudFont.width(who, true) + HudFont.width(words, false);
            said = quiet ? Component.empty() : Component.text(who, TextColor.color(t.text().value())).decoration(TextDecoration.BOLD, true)
                    .append(Component.text(words, NamedTextColor.WHITE).decoration(TextDecoration.BOLD, false));
            low();
        }

        // ------------------------------------------------------------------ what is heard

        private void sound(Sound s, double volume, double pitch) { Sounds.playTo(p, eye, s, SoundCategory.PLAYERS, (float) volume, (float) pitch); }

        /** Something heavy hits the water. */
        private void slam(double hard) {
            shake(hard);
            sound(Sound.ITEM_MACE_SMASH_GROUND_HEAVY, 1, 0.55);
            sound(Sound.ENTITY_GENERIC_EXPLODE, 0.7, 0.5);
        }

        // ------------------------------------------------------------------ water, light, and what flies about

        /** A ring that runs over the water. */
        private void ripple(double side, double far, double from, double to, Color color, int ticks) {
            Location l = at(side, 0.02 + rnd().nextDouble(0.02), far);
            TextDisplay x = d().sign(l, Pic.WAVE, color, 200, Displays.pictureTf(FLAT, (float) from, (float) from, 1), Display.Billboard.FIXED, ticks + 3);
            if (x != null) d().fade(x, Displays.pictureTf(FLAT, (float) to, (float) to, 1), 14, ticks, 1);
        }

        private void dust(Particle what, double side, double up, double far, int many, double wide, double high, double fast) {
            p.spawnParticle(what, at(side, up, far), many, wide, high, wide, fast, null, true);
        }

        /** Water that is thrown up around something this wide. */
        private void splash(double side, double far, double wide) {
            dust(Particle.SPLASH, side, 0.15, far, (int) (40 + 40 * wide), wide * 0.35, 0.1, 0.1);
            for (int i = 0; i < 6 + 3 * wide; i++) {
                double w = rnd().nextDouble(TAU), out = 0.08 + rnd().nextDouble(0.05) * wide;
                bits.add(new Bit(i % 3 == 0 ? Material.WHITE_CONCRETE : Material.LIGHT_BLUE_CONCRETE, at(side + Math.cos(w) * wide * 0.4, 0.1, far + Math.sin(w) * wide * 0.4), 0.08 + rnd().nextDouble(0.05) * wide,
                        new Vector(Math.cos(w) * out, 0.22 + rnd().nextDouble(0.1) * Math.min(4, wide), -Math.sin(w) * out)));
            }
            ripple(side, far, wide * 0.4, wide * 3.2, Color.fromRGB(0x9FC4E8), 16);
            ripple(side, far, wide * 0.2, wide * 2, Color.WHITE, 11);
            sound(Sound.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 1, 1.1 - 0.05 * Math.min(10, wide));
        }

        /** A small piece of a block that flies, and falls into the water. */
        private final class Bit {
            private final BlockDisplay x;
            private final Location at;
            private final Vector v;
            private int age;

            private Bit(Material what, Location at, double size, Vector v) {
                this.at = at;
                this.v = v;
                Quaternionf q = new Quaternionf().rotationXYZ((float) some(3), (float) some(3), 0);
                x = d().block(at, what.createBlockData(), Displays.blockTf(new Vector3f(), q, (float) size, (float) size, (float) size), 60);
                x.setBrightness(new Display.Brightness(12, 0));
                x.setTeleportDuration(2);
            }

            private boolean flies() {
                if (!x.isValid() || ++age > 50) return false;
                at.add(v);
                v.setY(v.getY() - 0.055);
                if (at.getY() < room.mid.getY() - 0.4 && v.getY() < 0) {
                    d().remove(x);
                    return false;
                }
                x.teleport(at);
                return true;
            }
        }

        /** Something flies apart from here. */
        private void bits(Material what, double side, double up, double far, int many, double size, double fast) {
            for (int i = 0; i < many; i++) {
                bits.add(new Bit(what, at(side, up, far), size * (0.6 + rnd().nextDouble(0.8)), new Vector(some(fast), rnd().nextDouble(fast * 1.4), some(fast))));
            }
        }

        /** Lightning between two places. */
        private void bolt(Location from, Location to, Color color, double wide) { Fx.bolt(from, to, color, (float) wide, 0.7); }

        // ------------------------------------------------------------------ the players

        /** Something out of the pack that stands over the water, and what the water shows of it. */
        private final class Twin {
            private final Prop own, twin;
            private final boolean stands;
            private Location at;
            private int level = -1, shown = -1;
            private boolean waits;
            private double x, y, z;

            private Twin(Thing what, Location at, double size, Quaternionf turn, float holdX, float holdY, float holdZ) {
                this.at = at;
                stands = holdY < -0.4f;
                x = y = z = size;
                own = a.thing(what, at, size, turn).hold(holdX, holdY, holdZ);
                twin = a.thing(what, shown(), size, over(turn)).hold(-holdX, holdY, holdZ);
                twin.stretch(x, tall(), z, 0);
                own.d.setViewRange(8f);
                twin.d.setViewRange(8f);
                twins.add(this);
                bright(1);
            }

            /** How well it is seen: 0 is as dark as everything here, 1 as bright as day. */
            private Twin bright(double u) {
                level = (int) Math.round(15 * Math.max(0, Math.min(1, u)));
                // (what is still deep under the water isn't seen through it)
                boolean deep = up() <= (stands ? -y : -y / 2 - 0.2);
                int to = deep ? 0 : level;
                // (and in the End, where it is never quite dark, what waits for its moment isn't seen either, 4.6.1)
                if (waits != (to == 0 && (deep || !begun))) {
                    waits = !waits;
                    own.d.setViewRange(waits ? 0f : 8f);
                    twin.d.setViewRange(waits ? 0f : 8f);
                }
                if (to == shown) return this;
                shown = to;
                own.d.setBrightness(new Display.Brightness(to, 0));
                twin.d.setBrightness(new Display.Brightness(Math.max(0, to - 2), 0));
                return this;
            }

            /** How far it is over the water, or (below 0) under it. */
            private double up() { return at.getY() - room.mid.getY(); }

            /** Where the water shows it. What is under the water itself isn't seen in it. */
            private Location shown() {
                Location l = mirror(at);
                if (up() < 0) l.setY(stands && up() > -y ? room.mid.getY() : room.mid.getY() - 40);
                return l;
            }

            /** How tall it is there: only as tall as what stands out of the water. */
            private double tall() { return stands && up() < 0 ? Math.max(0.01, y + up()) : y; }

            private Twin to(double side, double up, double far, int ticks) { return to(Film.this.at(side, up, far), ticks); }

            private Twin to(Location l, int ticks) {
                double before = tall();
                boolean hidden = up() < 0 && (!stands || up() <= -y);
                at = l;
                own.to(l, ticks);
                // (out of its hiding place it comes at once)
                twin.to(shown(), hidden ? 0 : ticks);
                if (Math.abs(tall() - before) > 0.005) twin.stretch(x, tall(), z, hidden ? 0 : ticks);
                return bright(level / 15.0);
            }

            private Twin turn(Quaternionf q, int ticks) {
                own.turn(q, ticks);
                twin.turn(over(q), ticks);
                return this;
            }

            private Twin size(double s, int ticks) { return stretch(s, s, s, ticks); }

            private Twin stretch(double x, double y, double z, int ticks) {
                this.x = x;
                this.y = y;
                this.z = z;
                own.stretch(x, y, z, ticks);
                twin.stretch(x, tall(), z, ticks);
                return this;
            }

            private Twin grow(int ticks) {
                own.grow(ticks);
                twin.grow(ticks);
                return this;
            }

            private void gone(int ticks) {
                own.gone(ticks);
                twin.gone(ticks);
            }

            private void burst() {
                own.burst();
                twin.burst();
            }
        }

        /** Something that hangs in the air: its middle is there. */
        private Twin thing(Thing what, double side, double up, double far, double size, Quaternionf turn) { return new Twin(what, at(side, up, far), size, turn, 0, 0, 0); }

        /** Something that stands: its foot is there. turn: 0 = it looks at the player. */
        private Twin stand(Thing what, double side, double up, double far, double size, double turn) { return new Twin(what, at(side, up, far), size, yaw(turn), 0, -0.5f, 0); }

        /** A flat light that looks at the player, and what the water shows of it. */
        private final class Pane {
            private final TextDisplay own, twin;
            private final Pic pic;
            private double w, h;
            private float turn;

            private Pane(Pic pic, int n, Color color, int alpha, Location at, double w, double h, double turn) {
                this.pic = pic;
                this.w = w;
                this.h = h;
                this.turn = (float) turn;
                own = make(n, color, alpha, at, false);
                twin = make(n, color, alpha * 3 / 4, mirror(at), true);
            }

            private TextDisplay make(int n, Color color, int alpha, Location at, boolean over) {
                TextDisplay x = pic == null ? d().quad(at, color, alpha, shape(over), Display.Billboard.FIXED, 0) : d().sign(at, pic, n, color, alpha, shape(over), Display.Billboard.FIXED, 0);
                a.keep(x);
                x.setViewRange(8f);
                return x;
            }

            private org.bukkit.util.Transformation shape(boolean over) {
                Quaternionf q = new Quaternionf().rotationZ(over ? -turn : turn);
                return pic == null ? Displays.quadTf(q, (float) w, (float) h, new Vector3f()) : Displays.pictureTf(q, (float) w, (float) h, 1);
            }

            private Pane shape(double w, double h, double turn, int ticks) {
                this.w = Math.max(0.01, w);
                this.h = Math.max(0.01, h);
                this.turn = (float) turn;
                d().animate(own, shape(false), ticks, 1);
                d().animate(twin, shape(true), ticks, 1);
                return this;
            }

            private Pane to(double side, double up, double far, int ticks) {
                Location l = at(side, up, far);
                own.setTeleportDuration(ticks);
                twin.setTeleportDuration(ticks);
                own.teleport(l);
                twin.teleport(mirror(l));
                return this;
            }

            private Pane paint(Color color, int alpha) {
                d().paint(own, alpha, color);
                d().paint(twin, alpha * 3 / 4, color);
                return this;
            }

            private void gone() {
                d().remove(own);
                d().remove(twin);
            }
        }

        private Pane pane(Color color, int alpha, double side, double up, double far, double w, double h, double turn) { return new Pane(null, 0, color, alpha, at(side, up, far), w, h, turn); }

        private Pane pane(Pic pic, int n, Color color, int alpha, double side, double up, double far, double size, double turn) { return new Pane(pic, n, color, alpha, at(side, up, far), size, size, turn); }

        /** Two eyes in the dark. They are shut until open. */
        private final class Eyes {
            private final Pane[] eye = new Pane[2];
            private final double w, h, lean;

            private Eyes(Color color, double side, double up, double far, double apart, double w, double h, double lean) {
                this.w = w;
                this.h = h;
                this.lean = lean;
                for (int i = 0; i < 2; i++) eye[i] = pane(color, 255, side + (i == 0 ? -apart : apart) / 2, up, far, 0.01, 0.01, i == 0 ? -lean : lean);
            }

            /** How far they are open: 0 to 1. */
            private void open(double u, int ticks) { for (int i = 0; i < 2; i++) eye[i].shape(u <= 0 ? 0.01 : w, u <= 0 ? 0.01 : h * u, i == 0 ? -lean : lean, ticks); }

            private void to(double side, double up, double far, double apart, int ticks) { for (int i = 0; i < 2; i++) eye[i].to(side + (i == 0 ? -apart : apart) / 2, up, far, ticks); }

            private void gone() { for (Pane x : eye) x.gone(); }
        }

        /** Somebody who looks like the player, and what the water shows of them. */
        private final class Hero {
            private final Body own, twin;
            private double small = 1;

            private Hero(Location at) {
                people.add(this);
                own = new Body(a, p, at);
                twin = new Body(a, p, under(at));
                twin.flips();
            }

            /** (upside down they hang from a place a little over their head) */
            private Location under(Location l) { return up(mirror(l), -(1.8 * own.big * small + 0.1)); }

            /** turn: 0 = they look ahead, half a circle: back. nod: how far down they look. */
            private Hero to(double side, double up, double far, double turn, double nod) {
                Location l = at(side, up, far);
                own.face(Math.PI + turn);
                twin.face(Math.PI + turn);
                own.nod(nod);
                twin.nod(-nod);
                own.to(l);
                twin.to(under(l));
                return this;
            }

            private Hero pose(Pose x) {
                own.pose(x);
                twin.pose(x);
                return this;
            }

            private Hero size(double s) {
                small = s;
                own.size(s);
                twin.size(s);
                return this;
            }

            private Hero seen(boolean yes) {
                own.seen(yes);
                twin.seen(yes);
                return this;
            }

            private Hero burns() {
                own.burns();
                twin.burns();
                return this;
            }

            private void gone() {
                own.gone();
                twin.gone();
            }
        }

        // ------------------------------------------------------------------ the parts that every film has

        /**
         * A part of the film.
         * @param cam   what they look through (the same as before: it goes on without a cut), and
         * @param path  where that is, in each tick
         * @param what  what happens
         * @param world everybody else sees it too
         */
        private record Part(int ticks, ItemDisplay cam, Scene path, Scene what, boolean world) {}

        private void part(int ticks, ItemDisplay cam, Scene path, Scene what, boolean world) { parts.add(new Part(ticks, cam, path, what, world && real)); }

        private void start() {
            a.self().last(this::over);
            // (in the middle of a jump: they come down first)
            if (p.getLocation().distanceSquared(start) > 0.0001) p.teleport(start);
            if (real) a.hide(true);
            if (real) lift();
            else d().only(p, this::lift);
            dark();
            land();
            int total = 0;
            for (Part x : parts) total += x.ticks;
            a.go(total + 1, k -> tick(k - 1));
        }

        /** The part with the landing begins in this tick (skip), or -1. */
        private int jump = -1;

        private void skip() {
            // (whoever sneaks in the middle of a fight doesn't mean the film that has just begun)
            if (jump >= 0 || a.tick() < UP + BLACK || now >= parts.size() - 1) return;
            jump = a.tick() + 5;
            fade(0xFFFFFF, 4, 12, 8);
        }

        private void tick(int k) {
            // (another plugin has taken them somewhere else)
            if (p.getLocation().distanceSquared(start) > 36) {
                a.end();
                return;
            }
            if (jump >= 0 && k >= jump) {
                jump = -1;
                strike();
                now = parts.size() - 1;
                first = k;
                parts.get(now).path.at(0);
                send(parts.get(now).cam, aim);
                say("");
            }
            if (bars > 0 && k % 12 == 0) low();
            while (now < parts.size() && k - first >= parts.get(now).ticks) {
                first += parts.get(now).ticks;
                now++;
            }
            if (now >= parts.size()) {
                // (sooner than planned, if they have skipped most of it)
                a.end();
                // and nobody hits them in the very moment they are back
                if (real) {
                    plugin.combat().guard(p, true);
                    act(c).self().last(() -> plugin.combat().guard(p, false)).go(SAFE, n -> {});
                }
                return;
            }
            Part x = parts.get(now);
            int own = k - first;
            x.path.at(own);
            eye = aim;
            if (x.world) x.what.at(own);
            else d().only(p, () -> x.what.at(own));
            if (own == 0 && (now == 0 || parts.get(now - 1).cam != x.cam)) {
                try {
                    lens.through(p, x.cam);
                } catch (ReflectiveOperationException ex) {
                    throw new IllegalStateException(ex);
                }
            }
            send(x.cam, eye);
            fence(eye);
            // (the next camera is in its place before anybody looks through it: a game lets everything glide to where it goes)
            if (x.ticks - own <= 6 && now + 1 < parts.size() && parts.get(now + 1).cam != x.cam) {
                parts.get(now + 1).path.at(0);
                send(parts.get(now + 1).cam, aim);
                fence(aim);
            }
            bits.removeIf(b -> !b.flies());
            room.tell();
        }

        /** The invisible blocks around the camera outside of the room, in their own game only. */
        private final Map<Position, BlockData> fence = new HashMap<>();

        /**
         * Whoever plays in the third person (F5) would see the whole film from four blocks behind the camera. A game moves the camera back only as far as there is room behind it: so in their game it
         * is always inside of a barrier, which nobody sees and no light minds (4.6.1).
         */
        private void fence(Location cam) {
            boolean stage = cam.getY() > room.mid.getY() - Room.DEEP;
            if (stage && !room.open) return;
            Map<Position, BlockData> more = new HashMap<>();
            for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) for (int z = -1; z <= 1; z++) {
                int bx = cam.getBlockX() + x, by = cam.getBlockY() + y, bz = cam.getBlockZ() + z;
                Position at = Position.block(bx, by, bz);
                if (stage) room.fill(at, BARRIER);
                else if (!fence.containsKey(at) && start.getWorld().isChunkLoaded(bx >> 4, bz >> 4) && start.getWorld().getBlockAt(bx, by, bz).getType().isAir()) more.put(at, BARRIER);
            }
            if (more.isEmpty()) return;
            fence.putAll(more);
            p.sendMultiBlockChange(more);
        }

        private void unfence() {
            if (fence.isEmpty()) return;
            Map<Position, BlockData> back = new HashMap<>();
            for (Position at : fence.keySet()) if (start.getWorld().isChunkLoaded(at.blockX() >> 4, at.blockZ() >> 4)) back.put(at, start.getWorld().getBlockAt(at.blockX(), at.blockY(), at.blockZ()).getBlockData());
            fence.clear();
            if (!back.isEmpty() && p.getWorld() == start.getWorld()) p.sendMultiBlockChange(back);
        }

        /** The stage is empty, and the room is gone. */
        private void strike() {
            a.empty();
            for (Hero x : people) x.gone();
            for (Bit x : bits) d().remove(x.x);
            people.clear();
            twins.clear();
            bits.clear();
            room.close();
        }

        private void over() {
            films.remove(p.getUniqueId());
            p.hideBossBar(bar);
            if (!p.isOnline()) {
                if (after != null) after.run();
                return;
            }
            unfence();
            // (they look where they looked before: in their own game their mouse has turned them all the time)
            if (!p.isDead() && p.getWorld() == start.getWorld() && p.getLocation().distanceSquared(start) < 36) p.teleport(start);
            try {
                lens.through(p, p);
                lens.watch(p, false);
            } catch (ReflectiveOperationException ex) {
                plugin.getLogger().log(Level.WARNING, "The film for " + p.getName() + " could not end as it should", ex);
            }
            // (their game has forgotten whether they may fly)
            p.setAllowFlight(p.getAllowFlight());
            // (and until it says that they stand somewhere, the server mustn't think that they fly)
            if (!p.isDead()) engine.soften(p);
            if (p.getRemainingAir() < air) p.setRemainingAir(air);
            // (the times of its titles are what they were, too)
            p.resetTitle();
            p.sendActionBar(Component.empty());
            p.stopSound(Sound.AMBIENT_SOUL_SAND_VALLEY_LOOP);
            strike();
            if (after != null) after.run();
        }

        /** Up: a light takes hold of them, lifts them off the ground, and pulls them into the sky. */
        private void lift() {
            ItemDisplay one = camera(eye);
            Body body = new Body(a, p, start);
            body.seen(false);
            Location ground = ground(start, 6);
            Vector ahead = flat(start), look = start.getDirection();
            double behind = angle(ahead) + Math.PI;
            // around the side with more room
            double left = 0, right = 0;
            for (double w = 0.5; w < 3; w += 0.5) {
                left += free(up(start, 1.3), new Vector(Math.sin(behind + w), 0, Math.cos(behind + w)), 3.4);
                right += free(up(start, 1.3), new Vector(Math.sin(behind - w), 0, Math.cos(behind - w)), 3.4);
            }
            double way = left >= right ? 1 : -1;
            // (under a low ceiling they don't get far before the light has them)
            double most = Math.min(2.7, Math.max(0, free(up(start, 1.85), Fx.up(), 3.2) - 0.3));
            TextDisplay[] beam = new TextDisplay[2];
            int slow = UP - 11;
            part(slow, one, k -> {
                double lift = most * go(k, 5, slow - 1), w = behind + way * Math.PI * 1.12 * go(k, 6, slow - 3), r = mix(0.05, 2.35, burst(k, 0, 13));
                Location chest = up(start, lift + mix(1.62, 1.25, go(k, 0, 12)));
                Vector out = new Vector(Math.sin(w), mix(0, -0.36, go(k, 10, slow - 1)), Math.cos(w));
                r = Math.max(0.05, Math.min(r, free(chest, out.clone().normalize(), 3.2) * 0.82 - 0.15));
                aim = chest.clone().add(out.multiply(r));
                double u = go(k, 0, 9);
                aim.setDirection(look.clone().multiply(1 - u).add(way(aim, chest).multiply(u)));
            }, k -> {
                if (k == 0) {
                    try {
                        lens.watch(p, true);
                    } catch (ReflectiveOperationException ex) {
                        throw new IllegalStateException(ex);
                    }
                    held = 0.02;
                    sound(Sound.BLOCK_PORTAL_TRIGGER, 0.8, 1.5);
                    sound(Sound.BLOCK_BEACON_ACTIVATE, 1, 0.6);
                }
                if (k < HudFont.BARS) bars(k + 1);
                if (k == 2) body.seen(true);
                if (k == 5) {
                    beam[0] = a.keep(d().light(ground, Pic.BAR, own, 70, Displays.barTf(0.1f, 60f), Display.Billboard.VERTICAL, 0));
                    beam[1] = a.keep(d().light(ground, Pic.BAR, other, 110, bar(0.05f), Display.Billboard.VERTICAL, 0));
                    d().animate(beam[0], Displays.barTf(2.1f, 60f), 5, 1);
                    d().animate(beam[1], bar(1.1f), 7, 1);
                    d().quake(ground, 3.4, 70);
                    d().wave(ground, 1, 4.5, 9);
                    d().shine(up(start, 2), 15, 40);
                    lifted(ground);
                }
                body.turn(way * 1.2);
                body.nod(-22 * go(k, 6, 24));
                body.to(up(start, most * go(k, 5, slow - 1)));
            }, true);
            Location[] from = new Location[1];
            part(UP - slow, one, k -> {
                if (from[0] == null) from[0] = eye.clone();
                look(from[0], up(start, most + 1 + k * k * 0.42));
            }, k -> {
                if (k == 0) {
                    shake(1.4);
                    sound(Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1, 0.5);
                    sound(Sound.ITEM_TRIDENT_RIPTIDE_3, 1, 0.6);
                    d().flash(up(start, most + 0.7), other, 4f, 5);
                    d().wave(ground, 1, 6, 8);
                }
                if (k == 1) fade(0, 8, BLACK + 30, 0);
                if (k == 3) room.open();
                body.to(up(start, most + k * k * 0.42));
                if (k == 10) {
                    body.gone();
                    for (TextDisplay x : beam) if (x != null) d().remove(x);
                }
            }, true);
        }

        /** A beam of light into the sky, a hair before another one in the same place. */
        private static org.bukkit.util.Transformation bar(float wide) {
            org.bukkit.util.Transformation x = Displays.barTf(wide, 60f);
            x.getTranslation().add(0f, 0f, 0.05f);
            return x;
        }

        /** Pieces of the ground that rise with them. */
        private void lifted(Location ground) {
            Block b = up(ground, -0.5).getBlock();
            if (!b.getType().isOccluding()) return;
            for (int i = 0; i < 9; i++) {
                double w = i * TAU / 9 + some(0.3), r = 1 + rnd().nextDouble(1.3);
                float s = 0.16f + 0.22f * rnd().nextFloat();
                Location l = up(round(ground, r, w), 1.2);
                BlockDisplay x = d().block(l, b.getBlockData(), Displays.blockTf(new Vector3f(0f, -1.4f, 0f), FRONT, s, s, s), UP + 2);
                Quaternionf q = new Quaternionf().rotationXYZ((float) some(2.5), (float) some(2.5), (float) some(1));
                d().animate(x, Displays.blockTf(new Vector3f(0f, 0.6f + 1.9f * rnd().nextFloat(), 0f), q, s, s, s), UP - 14 - rnd().nextInt(6), 1 + rnd().nextInt(5));
            }
        }

        /** In the dark. */
        private void dark() {
            ItemDisplay[] cam = new ItemDisplay[5];
            for (int i = 0; i < cam.length; i++) cam[i] = camera(at(0, 3, -4));
            // it is black, and there is only a heart that beats
            part(BLACK, cam[0], k -> look(3.9, 6.4, -6, 0, 0.8, 0), k -> {
                if (k == 0) {
                    p.stopSound(Sound.BLOCK_PORTAL_TRIGGER);
                    held = 0.04;
                    hero = new Hero(at(0, 12, 0));
                    star = star();
                }
                if (k == 3 || k == 13) sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1, 0.7);
                if (k == 6) sound(Sound.BLOCK_POINTED_DRIPSTONE_DRIP_WATER, 1, 0.6);
            }, false);
            // a light goes on, and they fall into it
            part(ALONE, cam[0], k -> {
                double u = go(k, 0, ALONE - 1);
                look(mix(3.9, 1.5, u), mix(6.4, 1.6, u), mix(-6, -2, u), 0, mix(0.8, 1.2, u), 0);
            }, k -> {
                if (k == 0) {
                    p.clearTitle();
                    room.light(at(0, 4, 0), 15);
                    sound(Sound.BLOCK_COPPER_BULB_TURN_ON, 1, 0.5);
                    sound(Sound.BLOCK_IRON_TRAPDOOR_OPEN, 0.7, 0.5);
                    sound(Sound.AMBIENT_SOUL_SAND_VALLEY_LOOP, 0.8, 0.7);
                }
                if (k < 6) hero.to(0, 11 * (1 - fall(k, 0, 5)) - 0.05, 0, 0, 0);
                if (k == 5) {
                    hero.pose(Pose.SNEAKING);
                    splash(0, 0, 1.3);
                    sound(Sound.ENTITY_PLAYER_BIG_FALL, 1, 0.7);
                    shake(0.7);
                }
                if (k >= 6) hero.to(0, -0.05, 0, 0.35 * Math.sin(k * 0.11) * go(k, 24, 34), 25 * (1 - go(k, 16, 24)));
                if (k == 21) hero.pose(Pose.STANDING);
                if (k == 12) say(line(0));
                if (k % 14 == 9) sound(Sound.ENTITY_WARDEN_HEARTBEAT, 0.8, 0.7);
            }, false);
            // their face, while they see it before we do
            part(FACE, cam[1], k -> {
                double u = go(k, 0, FACE);
                look(mix(0.36, 0.24, u), mix(1.5, 1.38, u), mix(1.12, 0.84, u), 0, mix(1.54, 1.62, u), 0);
            }, k -> {
                star.at(k - FACE);
                room.light(at(0, 4, 0), (int) Math.round(mix(15, 8, go(k, 4, 20))));
                hero.to(0, -0.05, 0, 0, -26 * go(k, 6, 20));
                if (k == 4 || k == 16) sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1, 0.8);
            }, false);
            // it comes
            part(COMES, cam[2], k -> {
                double u = go(k, 0, COMES);
                if (view != null) view.at(k);
                else look(mix(0.95, 0.75, u), mix(1.3, 1.2, u), mix(-1.9, -1.35, u), 0.2, 3.2, 6);
            }, k -> {
                if (k == 0) {
                    say("");
                    begun = true;
                    for (Twin x : twins) x.bright(x.level / 15.0);
                }
                star.at(k);
                hero.to(0, -0.05 + high, -back, 0, -26);
                if (k == BEAT + 3) say(line(1));
            }, false);
            // it gives them something
            ItemDisplay[] gift = new ItemDisplay[1];
            part(GIFT, cam[3], k -> {
                double u = k / (double) GIFT, lift = 0.55 * go(k, 9, 14);
                look(mix(1.25, 1.05, u), 1.0, mix(1.7, 1.45, u), 0, 1.2 + lift * 0.7, 0);
            }, k -> {
                if (k == 0) {
                    room.light(at(0, 4, 0), 12);
                    gift[0] = d().item(at(0, 3.4, 7), Heads.of(c.power(), c.slot()), Displays.orbTf(FRONT, 0.75f), GIFT);
                    gift[0].setTeleportDuration(2);
                    sound(Sound.ENTITY_ILLUSIONER_CAST_SPELL, 1, 0.8);
                }
                star.at(COMES + k);
                if (k > 0 && k <= 9) {
                    double u = fall(k, 0, 9);
                    gift[0].teleport(at(0.5 * Math.sin(u * Math.PI), mix(3.4, 1.15, u), mix(7, 0.3, u)));
                }
                if (k == 9) {
                    d().animate(gift[0], Displays.orbTf(FRONT, 0.01f), 2, 2);
                    sound(Sound.ITEM_TRIDENT_THUNDER, 0.8, 1.3);
                    sound(Sound.BLOCK_BEACON_POWER_SELECT, 1, 0.7);
                    d().flash(at(0, 1.2, 0.3), other, 2.4f, 5);
                    room.light(at(0, 4, 0), 15);
                    shake(0.9);
                    ripple(0, 0, 0.6, 9, own, 14);
                    ripple(0, 0, 0.3, 6, other, 12);
                }
                hero.to(0, -0.05 + 0.55 * go(k, 9, 14), 0, 0, k < 9 ? -8 : -38);
            }, false);
            // the poster
            part(POSTER, cam[4], k -> {
                double u = k / (double) POSTER;
                look(mix(1.35, 1.1, u), mix(0.45, 0.55, u), mix(-1.3, -1.15, u), 0.1, 3.3, 7.5);
            }, k -> {
                if (k == 0) {
                    room.light(at(0, 4, 0), 14);
                    say("");
                    name();
                }
                star.at(COMES + GIFT + k);
                hero.to(0, -0.05, 0, Math.PI + 0.5, -4);
                if (k == POSTER - 6) fade(0xFFFFFF, 4, 14, 8);
                if (k == POSTER - 1) strike();
            }, false);
        }

        /** The name of the ability falls into the picture. */
        private void name() {
            shake(1.2);
            sound(Sound.ITEM_TRIDENT_THUNDER, 1, 0.6);
            sound(Sound.ENTITY_WARDEN_SONIC_BOOM, 0.6, 0.5);
            sound(Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.7, 0.9);
            p.showTitle(Title.title(HudFont.name(c.spec().name(), t.text()), HudFont.under(c.ultimate() ? "ULTIMATE UNLOCKED" : "ABILITY UNLOCKED"), Title.Times.times(ticks(0), ticks(POSTER), ticks(0))));
        }

        /** Back down, into the fight. */
        private void land() {
            ItemDisplay last = camera(up(start, 1));
            Body[] body = new Body[1];
            Location ground = ground(start, 6);
            Vector side = right(flat(start)).add(flat(start)).normalize();
            double r = Math.max(0.6, Math.min(2.4, free(up(start, 0.6), side, 3.2) * 0.82 - 0.15));
            Location from = up(start, 0.55).add(side.clone().multiply(r)), to = eye.clone();
            part(BACK, last, k -> {
                double u = go(k, 20, BACK - 1);
                if (k < 20) {
                    look(from, up(start, mix(3.4, 1, go(k, 3, 8))));
                    return;
                }
                // into their head: they are themselves again
                aim = from.clone().add(to.toVector().subtract(from.toVector()).multiply(u));
                aim.setDirection(way(from, up(start, 1)).multiply(1 - u).add(start.getDirection().multiply(u)));
            }, k -> {
                if (k == 0) {
                    p.stopSound(Sound.AMBIENT_SOUL_SAND_VALLEY_LOOP);
                    held = 0.02;
                    body[0] = new Body(a, p, up(start, 30));
                }
                if (k <= 7) body[0].to(up(start, 30 * (1 - fall(k, 0, 7))));
                if (k == 7) {
                    body[0].pose(Pose.SNEAKING);
                    slam(2.2);
                    d().crater(ground, 1.9, 46);
                    d().quake(ground, 4.2, 50);
                    d().wave(ground, 1, 6.5, 10);
                    d().dust(ground, 2.6, 9, 18);
                    d().flash(up(start, 0.8), other, 3f, 5);
                    d().shine(up(start, 1.5), 15, 24);
                }
                if (k == 19) body[0].pose(Pose.STANDING);
                if (k == BACK - 5) body[0].seen(false);
                if (k > 20) bars((int) Math.round(HudFont.BARS * (1 - go(k, 20, BACK - 4))));
            }, true);
        }

        /** What the power says: 0 in the dark, 1 when it is there. */
        private String line(int n) {
            List<String> all = plugin.firstWords().film(p, c.power(), c.slot());
            return n < all.size() ? all.get(n) : "";
        }

        // =================================================================================
        //                                    THE 80 STARS
        // =================================================================================

        /**
         * What comes out of the dark, for each ability something else. It is made while it is still black. Its ticks: from -26 on the camera shows the player's face (then it is only heard),
         * from 0 on it is seen, at BEAT it is there, and it stays until the poster is over.
         */
        private Scene star() {
            boolean third = c.slot() == 3;
            return switch (c.power()) {
                case EMBER -> third ? volcano() : burning();
                case GLACIER -> third ? globe() : ice();
                case TREMOR -> third ? stoneGiant() : pillar();
                case ZEPHYR -> third ? tornado() : windFace();
                case BRAMBLE -> third ? forest() : vines();
                case TORRENT -> third ? kraken() : surf();
                case ARACHNE -> third ? spider() : eggSac();
                case CORSAIR -> third ? ghostShip() : shark();
                case WRAITH -> third ? march() : behindYou();
                case VAMPIRE -> third ? chalice() : coffin();
                case GEODE -> third ? crystals() : prism();
                case MIASMA -> third ? plague() : toad();
                case VOLT -> third ? coils() : wire();
                case FERRUM -> third ? railgun() : scrapGiant();
                case CANVAS -> third ? doodles() : paint();
                case SERAPH -> third ? angel() : halo();
                case GRAVITON -> third ? fallUp() : planet();
                case GRIMOIRE -> third ? quill() : book();
                case ECHO -> third ? concert() : mouth();
                case ALCHEMIST -> third ? goldMan() : brew();
                case PSION -> third ? poltergeist() : thought();
                case PHARAOH -> third ? pyramid() : scales();
                case DRAKON -> third ? dragon() : dragonHead();
                case NIGHTFALL -> third ? grin() : nail();
                case CIPHER -> third ? format() : scissors();
                case ASHBORN -> third ? phoenix() : egg();
                case TENGU -> third ? mask() : feathers();
                case REAPER -> third ? death() : candle();
                case MEDUSA -> third ? stare() : snakes();
                case ARES -> third ? horse() : shield();
                case STARFALL -> third ? zodiac() : morningstar();
                case PANDORA -> third ? casket() : jackInTheBox();
                case AEON -> third ? midnight() : yesterdays();
                case ODINSON -> third ? serpent() : bifrost();
                case FENRIR -> third ? wolfMoon() : wolfRuns();
                case DJINN -> third ? worm() : shellGame();
                case MORPHEUS -> third ? teddy() : bed();
                case COLOSSUS -> third ? laser() : foot();
                case EREBUS -> third ? blackMoon() : rift();
                case UMBRA -> third ? totality() : ringOfFire();
            };
        }

        /** True Form: the great wolf, black before a full moon. Then it turns around. */
        private Scene wolfMoon() {
            Pane moon = pane(Pic.DISC, 0, Color.fromRGB(0xE9E4CF), 255, 0, 7, 13, 0.1, 0);
            Twin wolf = stand(Thing.WOLF, 0.6, -0.1, 8, 12, 1.35).bright(0);
            List<Twin> chain = new ArrayList<>();
            for (int i = 0; i < 6; i++) chain.add(thing(Thing.LINK, 0.6 + 3 * Math.cos(i * TAU / 6), 3.2 + 0.5 * Math.sin(i * TAU / 6), 8.5 + 2.4 * Math.sin(i * TAU / 6), 1.5, yaw(-i * TAU / 6)).bright(0));
            return k -> {
                if (k == -20) sound(Sound.ENTITY_WOLF_GROWL, 1, 0.5);
                if (k == 0) {
                    moon.shape(19, 19, 0, 18);
                    room.light(at(0, 7, 15), 9);
                    sound(Sound.ENTITY_WOLF_GROWL, 1, 0.5);
                }
                if (k == 26) wolf.turn(yaw(0.32), 8);
                wolf.bright(go(k, 26, BEAT));
                for (Twin x : chain) x.bright(go(k, 26, BEAT));
                if (k == BEAT) {
                    sound(Sound.ENTITY_RAVAGER_ROAR, 1, 0.5);
                    sound(Sound.ENTITY_ENDER_DRAGON_GROWL, 0.8, 0.7);
                    shake(2.2);
                    ripple(0.6, 8.5, 3, 22, Color.WHITE, 18);
                    for (Twin x : chain) {
                        x.burst();
                        a.fling(Thing.LINK, x.at, 1.5, x.at.toVector().subtract(wolf.at.toVector()).setY(0).multiply(0.1).setY(0.25), 0.05, 26);
                    }
                }
                if (k >= BEAT) wolf.turn(yaw(0.32 + 0.05 * Math.sin(k * 0.09)).rotateX((float) (-0.1 * go(k, BEAT, BEAT + 4) * (1 - go(k, BEAT + 12, BEAT + 20)))), 2);
            };
        }

        /** Roar of Dread: two slits of light, then the head of the last dragon, and then it opens its mouth. */
        private Scene dragonHead() {
            Twin head = thing(Thing.DRAGON_HEAD, 0, 4.4, 16, 16, FRONT).bright(0), jaw = thing(Thing.DRAGON_JAW, 0, 4.4, 16, 16, FRONT).bright(0);
            Eyes eyes = new Eyes(Color.fromRGB(0xFF7BE0), 0, 6.6, 14, 4, 1.5, 0.46, 0.35);
            return k -> {
                if (k == -22) sound(Sound.ENTITY_ENDER_DRAGON_AMBIENT, 1, 0.5);
                if (k == 3) eyes.open(1, 4);
                if (k == 13) eyes.open(0, 2);
                if (k == 16) eyes.open(1, 2);
                if (k == 24) eyes.gone();
                double far = mix(16, 8.6, go(k, 14, BEAT - 4)), open = go(k, BEAT - 2, BEAT + 2) * (1 - 0.6 * go(k, BEAT + 18, BEAT + 26));
                double up = 5 + 0.25 * Math.sin(k * 0.1), side = 0.8 * go(k, 14, BEAT);
                Quaternionf q = yaw(-0.42 + 0.1 * Math.sin(k * 0.05));
                head.to(side, up, far, 3).turn(new Quaternionf(q).rotateX((float) (-0.34 * open + 0.1)), 2).bright(go(k, 16, BEAT - 4));
                jaw.to(side, up, far, 3).turn(new Quaternionf(q).rotateX((float) (0.5 * open + 0.1)), 2).bright(go(k, 16, BEAT - 4));
                if (k == BEAT) {
                    sound(Sound.ENTITY_ENDER_DRAGON_GROWL, 1, 0.5);
                    sound(Sound.ENTITY_RAVAGER_ROAR, 1, 0.5);
                    room.light(at(0, 3, 6), 13);
                }
                if (k >= BEAT && k < BEAT + 16) {
                    shake(1.5);
                    if (k % 4 == 0) ripple(0, far - 2, 2, 20, own, 14);
                }
                if (k > 20 && k % 5 == 0) dust(Particle.LARGE_SMOKE, 0, up - 0.6, far - 4.4, 3, 0.8, 0.2, 0.02);
            };
        }

        /** Dragonstrafe: she flies past high up, turns, and lands before them with her wings wide open. */
        private Scene dragon() {
            Twin dragon = thing(Thing.DRAGON, -14, 12, 12, 19, FRONT).bright(0.1);
            return k -> {
                if (k == -20) sound(Sound.ENTITY_ENDER_DRAGON_FLAP, 1, 0.6);
                double u = go(k, 0, BEAT), w = (1 - u) * 4.6, r = 1 + 11 * (1 - u);
                Location l = at(Math.sin(w) * r, 5 + 5 * (1 - u) + 0.4 * Math.sin(k * 0.35), 7.5 + Math.cos(w) * r - r * 0.8);
                Vector on = l.toVector().subtract(dragon.at.toVector());
                dragon.to(l, 3).bright(0.15 + 0.85 * go(k, 12, BEAT));
                if (k < BEAT - 8 && on.lengthSquared() > 0.001) dragon.turn(along(on.normalize()).rotateZ((float) (0.5 * (1 - u))), 3);
                else dragon.turn(yaw(0.08 * Math.sin(k * 0.06)).rotateX((float) (-0.35 + 0.12 * Math.sin(k * 0.35))), 4);
                if (k >= 0 && k % 9 == 0) sound(Sound.ENTITY_ENDER_DRAGON_FLAP, 0.8, 0.7);
                if (k == BEAT) {
                    sound(Sound.ENTITY_ENDER_DRAGON_GROWL, 1, 0.8);
                    shake(1.8);
                    splash(0, 6.5, 4);
                    room.light(at(0, 3, 6), 13);
                }
                if (k >= BEAT + 4 && k < BEAT + 60 && k % 2 == 0) dust(Particle.FLAME, 0, 5, 4.5, 6, 0.4, 0.3, 0.04);
            };
        }

        /** Kraken: arm after arm comes up out of the water around them, and behind the arms two eyes open. */
        private Scene kraken() {
            double[] side = {-6.4, 6.6, -3.4, 3.7, -8.6, 8.4, 0.4}, far = {5.4, 5.8, 8.6, 8.2, 9.4, 9.8, 11.4}, tall = {11, 10, 13, 12, 12, 13, 15};
            Twin[] arm = new Twin[side.length];
            for (int i = 0; i < arm.length; i++) arm[i] = stand(Thing.TENTACLE, side[i], -tall[i] - 0.5, far[i], tall[i], 0).bright(0.2);
            Eyes eyes = new Eyes(Color.fromRGB(0xFFE066), 0.2, 3.4, 13, 4.4, 1.7, 1.2, 0.4);
            return k -> {
                if (k == -20 || k == -9) {
                    sound(Sound.ENTITY_ELDER_GUARDIAN_AMBIENT, 1, 0.5);
                    ripple(0, 5, 1, 10, own, 16);
                }
                for (int i = 0; i < arm.length; i++) {
                    int from = 2 + i * 4;
                    if (k == from + 2) splash(side[i], far[i], 2.4);
                    double slam = go(k, BEAT - 3, BEAT) * (1 - go(k, BEAT + 8, BEAT + 24));
                    arm[i].to(side[i], mix(-tall[i] - 0.5, -0.4, burst(k, from, from + 12)), far[i], 3).bright(0.2 + 0.8 * go(k, from + 4, from + 16))
                            .turn(yaw(-Math.atan2(side[i], far[i]) * 0.8).rotateX((float) (0.16 * Math.sin(k * 0.13 + i) + 0.6 * slam)).rotateZ((float) (0.14 * Math.sin(k * 0.1 + i * 2))), 3);
                }
                if (k == 30) eyes.open(1, 5);
                if (k == BEAT + 26) eyes.open(0, 2);
                if (k == BEAT + 30) eyes.open(1, 3);
                if (k == BEAT) {
                    slam(1.9);
                    sound(Sound.ENTITY_ELDER_GUARDIAN_CURSE, 0.8, 0.5);
                    splash(0, 6, 5);
                    room.light(at(0, 3, 7), 14);
                }
            };
        }

        /** Shadow Nail: nothing. Then a nail as big as a house. */
        private Scene nail() {
            Twin nail = stand(Thing.NAIL, 0, 34, 5.2, 13, 0.5).bright(0.9);
            return k -> {
                if (k == -18) sound(Sound.BLOCK_ANVIL_PLACE, 0.4, 0.5);
                if (k == 6) sound(Sound.ENTITY_PHANTOM_SWOOP, 1, 0.5);
                double at = mix(34, -3.4, fall(k, 14, 30));
                if (k <= 30) nail.to(0, at, 5.2, 2);
                if (k == 30) {
                    slam(3);
                    sound(Sound.BLOCK_ANVIL_LAND, 1, 0.5);
                    splash(0, 5.2, 6);
                    room.light(at(0, 3, 3.6), 14);
                    for (int i = 0; i < 3; i++) ripple(0, 5.2, 1 + i, 12 + 5 * i, own, 12 + 5 * i);
                }
                if (k > 30 && k < 50) nail.turn(yaw(0.5).rotateZ((float) (0.05 * Math.sin(k * 2.2) * (1 - go(k, 30, 50)))), 1);
                if (k > 30 && k % 18 == 0) ripple(0, 5.2, 1.5, 9, own, 16);
            };
        }

        /** Crimson Hunt: two red eyes, and under them the moon, which smiles. */
        private Scene grin() {
            Eyes eyes = new Eyes(Color.fromRGB(0xFF2A3C), 0, 7.6, 9, 5, 1.9, 0.62, -0.42);
            Twin moon = thing(Thing.SICKLE_MOON, 0, 4.1, 9.2, 0.02, facing(FRONT)).bright(1);
            Pane claws = pane(Pic.CLAWS, 0, own, 255, 0, 1.6, 0.6, 0.01, 0.5);
            return k -> {
                if (k == -18) sound(Sound.ENTITY_WARDEN_NEARBY_CLOSER, 1, 0.6);
                if (k == 5) eyes.open(1, 3);
                if (k == 15) eyes.open(0, 2);
                if (k == 18) eyes.open(1, 2);
                if (k == 5 || k == 18) sound(Sound.BLOCK_SCULK_SENSOR_CLICKING, 1, 0.5);
                if (k == 24) {
                    moon.size(12, 12);
                    sound(Sound.ENTITY_WITCH_CELEBRATE, 0.7, 0.5);
                    room.light(at(0, 5, 7), 9);
                }
                if (k == BEAT) {
                    sound(Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1, 0.5);
                    sound(Sound.ENTITY_WITHER_SPAWN, 0.6, 0.8);
                    shake(1.8);
                    claws.shape(4.4, 4.4, 0.5, 2);
                    eyes.open(0.45, 2);
                }
                if (k == BEAT + 7) claws.gone();
                double y = 0.18 * Math.sin(k * 0.08);
                if (k > 5) {
                    eyes.to(0, 7.6 + y, 9, 5, 3);
                    moon.to(0, 4.1 + y, 9.2, 3);
                    if (k > 38) moon.turn(new Quaternionf().rotationZ((float) (0.08 * Math.sin(k * 0.07))).mul(facing(FRONT)), 3);
                }
            };
        }

        /** Stroke of Midnight: a clock as big as a house. Its hands race, and then it is midnight. */
        private Scene midnight() {
            double high = 8, far = 10;
            Pane face = pane(Pic.CLOCK, 0, own, 255, 0, high, far + 0.6, 0.1, 0);
            Twin[] hand = new Twin[2];
            for (int i = 0; i < 2; i++) hand[i] = thing(Thing.CLOCK_HAND, 0, high, far - 0.3 * i, i == 0 ? 12.6 : 9.2, along(new Vector(0, 1, 0))).bright(0);
            return k -> {
                if (k < BEAT && Math.floorMod(k, k < 8 ? 10 : k < 22 ? 5 : 2) == 0) sound(Sound.BLOCK_NOTE_BLOCK_HAT, 1, Math.floorMod(k, 4) == 0 ? 0.7 : 0.9);
                if (k == 2) face.shape(17, 17, 0, 14);
                double left = 1 - go(k, 4, BEAT);
                for (int i = 0; i < 2; i++) {
                    double w = left * left * TAU * (i == 0 ? 3 : 0.75);
                    hand[i].turn(along(new Vector(-Math.sin(w), Math.cos(w), 0)), 2).bright(go(k, 4, 16));
                }
                if (k == BEAT || k > BEAT && (k - BEAT) % 26 == 0) {
                    sound(Sound.BLOCK_BELL_USE, 1, 0.5);
                    sound(Sound.BLOCK_BELL_RESONATE, 1, 0.5);
                    ripple(0, far - 2, 2, 20, own, 18);
                    shake(k == BEAT ? 1.8 : 0.5);
                    room.light(at(0, 4, 7), 13);
                }
            };
        }

        /** Jack-in-the-Box: it plays its little song, slower and slower. Then nothing. Then. */
        private Scene jackInTheBox() {
            Twin box = stand(Thing.JACKBOX, 0, 0, 5, 5.2, 0).bright(0.25);
            Twin spring = stand(Thing.SPRING, 0, 2.6, 5, 2.4, 0).bright(1).stretch(2.2, 0.01, 2.2, 0), jester = thing(Thing.JESTER, 0, 2, 5, 0.02, FRONT).bright(1);
            // (Pop goes the weasel)
            float[] song = {0.707f, 0.944f, 0.944f, 1.06f, 1.06f, 1.189f, 1.414f, 1.189f, 0.944f, 0.707f, 0.944f, 0.944f, 1.06f, 1.06f, 1.189f};
            int[] when = {-26, -23, -20, -17, -14, -11, -8, -5, -2, 2, 6, 11, 16, 22, 29};
            return k -> {
                for (int i = 0; i < song.length; i++) if (k == when[i]) sound(Sound.BLOCK_NOTE_BLOCK_CHIME, 1, song[i]);
                if (k == 1) room.light(at(0, 5, 4), 11);
                box.bright(0.25 + 0.75 * go(k, 0, 8));
                if (k >= 0 && k < 32) box.turn(new Quaternionf().rotationZ((float) (0.05 * Math.sin(k * 1.1))), 1);
                if (k == BEAT) {
                    sound(Sound.ENTITY_WITCH_CELEBRATE, 1, 1.3);
                    sound(Sound.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, 1, 0.8);
                    sound(Sound.BLOCK_NOTE_BLOCK_CHIME, 1, 1.6);
                    jester.size(7.4, 2);
                    shake(2);
                    bits(Material.PINK_CONCRETE, 0, 4, 4.6, 7, 0.22, 0.3);
                    bits(Material.CYAN_CONCRETE, 0, 4, 4.6, 7, 0.22, 0.3);
                }
                if (k >= BEAT) {
                    int n = k - BEAT;
                    double u = burst(n, 0, 5), swing = 1.1 * Math.exp(-n * 0.06) * Math.sin(n * 0.55), high = 2.4 + 2.5 * u + 1.4 * go(n, 14, 30), near = mix(5, 2.7, u) + 2 * go(n, 14, 30);
                    Vector way = new Vector(swing, high - 2.4, -(near - 5));
                    jester.to(swing, high, near, 2).turn(new Quaternionf().rotationZ((float) (-0.25 * swing)), 2);
                    if (way.length() > 0.05) spring.turn(new Quaternionf().rotationTo(0f, 1f, 0f, (float) way.getX(), (float) way.getY(), (float) way.getZ()), 2);
                    spring.stretch(2.2, Math.max(0.05, way.length() * 0.9), 2.2, 2);
                }
            };
        }

        /** Totality: the sun from one side, the moon from the other. They meet, and then there is only a ring of fire. */
        private Scene totality() {
            Pane crown = pane(Pic.CORONA, 0, own, 255, 0, 7.6, 15.2, 0.1, 0), rays = pane(Pic.STREAMERS, 0, other, 255, 0, 7.6, 15.4, 0.1, 0);
            Twin sun = thing(Thing.SUN, -17, -12, 14, 11, FRONT).bright(1), moon = thing(Thing.MOON, 17, -12, 12.4, 11.4, FRONT).bright(0.7);
            return k -> {
                if (k == -20) sound(Sound.BLOCK_BEACON_AMBIENT, 1, 0.5);
                double u = go(k, -2, BEAT);
                sun.to(mix(-17, 0, u), 7.6 - 9 * (1 - u) * (1 - u), 14, 3).turn(yaw(k * 0.02), 2);
                moon.to(mix(17, 0, u), 7.6 - 9 * (1 - u) * (1 - u), 12.4, 3).turn(yaw(-0.5 + 0.5 * u), 2).bright(mix(0.7, 0, go(k, BEAT - 14, BEAT)));
                room.light(at(0, 5, 10), (int) (13 * go(k, 0, 20) * (1 - go(k, BEAT - 8, BEAT))));
                if (k == BEAT) {
                    sun.gone(1);
                    crown.shape(23, 23, 0, 5);
                    rays.shape(30, 30, 0.3, 9);
                    sound(Sound.ENTITY_WITHER_SPAWN, 0.8, 0.5);
                    sound(Sound.BLOCK_END_PORTAL_SPAWN, 1, 0.6);
                    sound(Sound.ITEM_TRIDENT_THUNDER, 1, 0.5);
                    shake(2);
                    room.light(at(0, 5, 10), 10);
                    ripple(0, 9, 3, 26, own, 20);
                }
                if (k > BEAT + 5 && k % 20 == 0) {
                    crown.shape(k % 40 == 0 ? 23 : 24.5, k % 40 == 0 ? 23 : 24.5, 0, 20);
                    rays.shape(k % 40 == 0 ? 30 : 33, k % 40 == 0 ? 30 : 33, 0.3 + (k - BEAT) * 0.004, 20);
                }
            };
        }

        // ------------------------------------------------------------------ what the stars are made with

        /** The water turns into something else, up to r blocks around a place. Right under the player it stays as it is. */
        private void floor(Material what, double side, double far, double r) {
            BlockData to = what.createBlockData();
            int reach = (int) Math.ceil(r);
            for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) {
                double px = Math.rint(side) + x, pz = Math.rint(far) + z;
                if (Math.abs(px) > Room.WIDE - 1 || Math.abs(pz) > Room.WIDE - 1 || Math.hypot(px, pz) < 2.2) continue;
                // (its edge is ragged, and always in the same places)
                if (Math.hypot(px - side, pz - far) > r - 0.9 * Math.abs(Math.sin(px * 12.9 + pz * 78.2))) continue;
                room.set(at(px, -0.5, pz), to);
            }
        }

        private void fog(Color color, double side, double up, double far, int many, double wide, double high) {
            p.spawnParticle(Particle.DUST, at(side, up, far), many, wide, high, wide, 0, new Particle.DustOptions(color, 4f), true);
        }

        /** A flame that stands there until the end. */
        private TextDisplay flame(double side, double up, double far, double size, Color color) {
            TextDisplay f = a.flame(at(side, up, far), Pic.CROWN, color, (float) (size * 0.7), (float) size);
            if (f != null) f.setViewRange(8f);
            return f;
        }

        private void grow(TextDisplay f, double size, int ticks) { if (f != null) d().fade(f, Displays.pictureTf(FRONT, (float) (size * 0.7), (float) size, 2), 235, ticks, 1); }

        /** A line of light, and what the water shows of it. */
        private final class Line {
            private final Ray own, twin;

            private Line(Color color, int alpha) {
                own = a.ray(at(0, -3, 12), color, alpha);
                twin = a.ray(at(0, -3, 12), color, alpha * 3 / 4);
            }

            private void between(Location a, Location b, double wide, int ticks) {
                own.between(a, b, wide, ticks);
                twin.between(mirror(a), mirror(b), wide, ticks);
            }
        }

        /** Where something is that jumps from one place to the next: u from 0 to 1, and so high in between. */
        private static double hop(double u, double high) { return 4 * high * u * (1 - u); }

        /** How something is turned whose top looks at the player instead of up. */
        private static Quaternionf facing(Quaternionf q) { return new Quaternionf().rotationX((float) Math.PI / 2).mul(q); }

        // ------------------------------------------------------------------ the common ones

        /** Trail of Fire: flames run over the water, straight at them. Then somebody who looks just like them comes out of the fire, as big as a house. */
        private Scene burning() {
            Hero giant = new Hero(at(0, -15, 13)).size(5.6).burns();
            List<TextDisplay> fire = new ArrayList<>();
            return k -> {
                if (k == -18 || k == -8) sound(Sound.ITEM_FIRECHARGE_USE, 0.8, 0.6);
                if (k >= 0 && k <= 18 && k % 2 == 0) {
                    double far = 17 - k * 0.75, side = k % 4 == 0 ? 0.8 : -0.8;
                    TextDisplay f = flame(side, -0.1, far, 0.4, k % 4 == 0 ? own : other);
                    grow(f, 2.6, 5);
                    fire.add(f);
                    sound(Sound.ITEM_FLINTANDSTEEL_USE, 1, 0.8 + k * 0.03);
                    room.light(at(0, 2, far), 10);
                }
                double up = mix(-10.5, -0.3, burst(k, 16, 32));
                giant.to(0, up, mix(12, 6.6, go(k, 18, BEAT)), Math.PI, 30 * go(k, 30, BEAT + 6));
                if (k == 17) splash(0, 11, 4);
                if (k == 25 || k == 33) slam(1);
                if (k == BEAT) {
                    slam(2.2);
                    sound(Sound.ENTITY_BLAZE_SHOOT, 1, 0.5);
                    sound(Sound.ENTITY_BLAZE_DEATH, 1, 0.5);
                    room.light(at(0, 3, 4), 15);
                    for (int i = 0; i < 10; i++) grow(flame(Math.cos(i * TAU / 10) * 3.6, -0.1, 6.4 + Math.sin(i * TAU / 10) * 3, 0.3, i % 2 == 0 ? own : other), 2.4 + i % 3, 6);
                }
                if (k > 0 && k % 6 == 0) for (int i = 0; i < fire.size(); i++) grow(fire.get(i), 2.2 + 0.8 * Math.sin(k + i * 2), 6);
                if (k > 26 && k % 2 == 0) dust(Particle.FLAME, 0, 4, 6.5, 6, 1.4, 2.4, 0.02);
            };
        }

        /** Volcano: a mountain comes out of the water, and the water turns into lava. */
        private Scene volcano() {
            Twin hill = stand(Thing.VOLCANO, 0, -14, 9, 14, 0.5).bright(0.3);
            return k -> {
                if (k == -22 || k == -12 || k == -4) {
                    sound(Sound.ENTITY_WARDEN_DIG, 0.7, 0.5);
                    shake(0.5);
                }
                if (k == 4) splash(0, 9, 7);
                hill.to(0, mix(-14, -0.4, go(k, 2, 34)), 9, 3).bright(0.3 + 0.7 * go(k, 16, BEAT));
                if (k > 2 && k < 34 && k % 4 == 0) {
                    shake(0.7);
                    sound(Sound.ENTITY_WARDEN_DIG, 1, 0.5);
                }
                if (k >= 14 && k < 54) floor(k < 24 ? Material.MAGMA_BLOCK : Material.LAVA, 0, 9, (k - 14) * 0.42);
                if (k == BEAT) {
                    slam(2.6);
                    sound(Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 1, 0.5);
                    sound(Sound.ITEM_TRIDENT_THUNDER, 1, 0.5);
                    d().flash(at(0, 10, 8), other, 7f, 7);
                }
                if (k >= BEAT && k < BEAT + 70 && k % 5 == 0) {
                    double w = rnd().nextDouble(TAU);
                    a.fling(Thing.COAL, at(0, 10.5, 8.6), 1 + rnd().nextDouble(0.8), new Vector(Math.cos(w) * 0.2, 0.55 + rnd().nextDouble(0.2), 0.12 + rnd().nextDouble(0.16)), 0.045, 34);
                    if (k % 10 == 0) sound(Sound.ENTITY_GENERIC_EXPLODE, 0.6, 0.6);
                }
                if (k >= 20 && k % 2 == 0) {
                    dust(Particle.LARGE_SMOKE, 0, 11.5, 8.8, 5, 0.7, 0.5, 0.05);
                    dust(Particle.LAVA, 0, 11, 8.8, k >= BEAT ? 5 : 1, 0.6, 0.2, 0.1);
                }
            };
        }

        /** Black Ice: the water freezes, from far away until it is at their feet. Then ice as sharp as teeth comes up. */
        private Scene ice() {
            double[] side = {-4.6, 4.4, -2.6, 3, 0}, far = {13, 12, 9.6, 8.6, 6.4}, tall = {4, 5, 6.5, 8, 12};
            int[] when = {10, 16, 22, 29, BEAT - 3};
            Twin[] tooth = new Twin[5];
            for (int i = 0; i < 5; i++) tooth[i] = stand(Thing.ICICLES, side[i], -tall[i] - 0.5, far[i], tall[i], i * 0.9).bright(0.6);
            return k -> {
                if (k == -18) sound(Sound.BLOCK_GLASS_BREAK, 0.5, 0.5);
                if (k >= 0 && k <= 30 && k % 2 == 0) {
                    floor(Material.ICE, 0, 17, k * 0.62);
                    if (k % 6 == 0) sound(Sound.BLOCK_GLASS_PLACE, 1, 0.5 + k * 0.02);
                }
                for (int i = 0; i < 5; i++) {
                    if (k == when[i]) {
                        sound(Sound.BLOCK_GLASS_BREAK, 1, 1.3 - i * 0.18);
                        bits(Material.PACKED_ICE, side[i], 0.4, far[i], 5, 0.25, 0.25);
                        shake(0.3 + i * 0.1);
                    }
                    tooth[i].to(side[i], mix(-tall[i] - 0.5, -0.4, burst(k, when[i], when[i] + 5)), far[i], 2).bright(0.6 + 0.4 * go(k, when[i], when[i] + 6));
                }
                if (k == BEAT) {
                    slam(1.8);
                    sound(Sound.BLOCK_GLASS_BREAK, 1, 0.5);
                    room.light(at(0, 3, 4), 14);
                    ripple(0, 6.4, 2, 20, own, 16);
                }
                if (k > 0 && k % 2 == 0) dust(Particle.SNOWFLAKE, 0, 4, 6, 4, 5, 3, 0.01);
            };
        }

        /** Snow Globe: a little house in a ball of glass comes down, and somebody shakes it. */
        private Scene globe() {
            Twin house = stand(Thing.COTTAGE, 0, 24, 8.4, 9.8, 0.4).bright(1);
            Pane glass = pane(Pic.DISC, 0, Color.fromRGB(0xBFE6FF), 34, 0, 26, 8.3, 14.6, 0), rim = pane(Pic.RING, 0, Color.WHITE, 255, 0, 26, 8.2, 15, 0);
            BlockDisplay foot = d().block(at(0, 21, 7.5), Material.DARK_OAK_PLANKS.createBlockData(), Displays.blockTf(new Vector3f(), FRONT, 9.4f, 1.8f, 9.4f), 0);
            a.keep(foot);
            foot.setBrightness(new Display.Brightness(12, 0));
            foot.setViewRange(8f);
            return k -> {
                if (k == -16) sound(Sound.BLOCK_NOTE_BLOCK_CHIME, 1, 0.7);
                double down = mix(24, 0, go(k, 0, 24)), w = k >= 26 && k < BEAT ? 0.22 * Math.sin((k - 26) * 1.35) : 0, aside = w * 3.4;
                house.to(aside, 1.7 + down, 8.4, 3).turn(new Quaternionf().rotationZ((float) -w).rotateY(0.4f), 2);
                glass.to(aside, 6.4 + down, 8.3, 3);
                rim.to(aside, 6.4 + down, 8.2, 3);
                foot.setTeleportDuration(3);
                foot.teleport(at(aside * 0.8, 0.8 + down, 8.4));
                if (k == 24) {
                    slam(0.8);
                    splash(0, 7.5, 6);
                    room.light(at(0, 5, 5), 13);
                }
                if (k >= 26 && k < BEAT && (k - 26) % 4 == 0) sound(Sound.ITEM_ARMOR_EQUIP_CHAIN, 1, 0.6);
                if (k == BEAT) {
                    sound(Sound.BLOCK_NOTE_BLOCK_CHIME, 1, 1.4);
                    sound(Sound.BLOCK_AMETHYST_CLUSTER_BREAK, 1, 0.8);
                    sound(Sound.ITEM_ELYTRA_FLYING, 0.4, 0.8);
                    shake(0.8);
                }
                if (k > 24) dust(Particle.SNOWFLAKE, aside, 7, 7, k < BEAT + 20 ? 14 : 6, 2.4, 2.2, 0.03);
            };
        }

        /** Catapult: the water boils. Then a pillar of stone with an angry face shoots out of it. */
        private Scene pillar() {
            Twin stone = stand(Thing.PILLAR, 0, -15, 6.4, 13, 0.18).bright(0.9);
            return k -> {
                if (k == -14 || k >= 0 && k < BEAT - 6 && k % 7 == 0) {
                    ripple(0, 6.4, 0.5, 3 + k * 0.25, Color.WHITE, 12);
                    sound(Sound.ENTITY_WARDEN_DIG, 0.7, 0.5 + Math.max(0, k) * 0.01);
                    shake(0.2 + Math.max(0, k) * 0.016);
                }
                if (k > 0 && k < BEAT) dust(Particle.BUBBLE_POP, 0, 0.1, 6.4, k / 3, 1.6, 0.1, 0.02);
                if (k == BEAT - 4) {
                    splash(0, 6.4, 9);
                    sound(Sound.ITEM_MACE_SMASH_GROUND_HEAVY, 1, 0.5);
                }
                stone.to(0, mix(-15, -0.5, burst(k, BEAT - 4, BEAT + 2)), 6.4, 2);
                if (k == BEAT - 1) {
                    slam(2.8);
                    room.light(at(0, 4, 3.6), 15);
                    for (int i = 0; i < 7; i++) a.fling(Thing.BOULDER, at(some(2), 1, 5.6 + some(1.5)), 0.7 + rnd().nextDouble(1), new Vector(some(0.22), 0.65 + rnd().nextDouble(0.3), 0.05 + rnd().nextDouble(0.16)), 0.05, 34);
                }
                if (k > BEAT + 2 && k < BEAT + 14) stone.turn(yaw(0.18).rotateZ((float) (0.03 * Math.sin(k * 2.4))), 1);
            };
        }

        /** Earthquake: stones come flying out of the dark, and put themselves together to a giant. */
        private Scene stoneGiant() {
            Thing[] what = {Thing.BOULDER, Thing.BOULDER, Thing.BOULDER, Thing.BOULDER, Thing.BOULDER, Thing.BOULDER, Thing.BOULDER, Thing.BOULDER, Thing.BOULDER, Thing.BOULDER, Thing.PILLAR};
            double[][] own = {{-1.7, 1.1, 8, 3.2}, {1.7, 1.1, 8, 3.2}, {0, 3.6, 8.2, 4}, {0, 6.8, 8.2, 5.8}, {-3.6, 7.9, 8, 3}, {3.6, 7.9, 8, 3}, {-4.5, 5.4, 7.6, 2.6}, {4.5, 5.4, 7.6, 2.6}, {-4.7, 3, 7, 3.2}, {4.7, 3, 7, 3.2}, {0, 10.9, 7.8, 4}};
            Twin[] part = new Twin[own.length];
            double[][] from = new double[own.length][];
            for (int i = 0; i < own.length; i++) {
                double w = i * 2.4;
                from[i] = new double[]{Math.cos(w) * 17, i % 3 == 0 ? -4 : 3 + 9 * Math.abs(Math.sin(w * 1.7)), 9 + Math.sin(w) * 8};
                part[i] = thing(what[i], from[i][0], from[i][1], from[i][2], own[i][3], yaw(i * 1.3)).bright(0);
            }
            return k -> {
                if (k == -18 || k == -6) {
                    shake(0.7);
                    sound(Sound.ENTITY_WARDEN_DIG, 1, 0.5);
                }
                double fists = go(k, BEAT - 7, BEAT - 3) * (1 - fall(k, BEAT - 3, BEAT)), nod = 0.15 * Math.sin(k * 0.08);
                for (int i = 0; i < part.length; i++) {
                    int come = 2 + i * 3;
                    double u = go(k, come - 8, come + 2), up = own[i][1] + (i > 1 ? nod : 0) + (i >= 6 && i <= 9 ? fists * (i >= 8 ? 6 : 3) : 0);
                    part[i].to(mix(from[i][0], own[i][0], u), mix(from[i][1], up, u), mix(from[i][2], own[i][2] - (i >= 8 && i <= 9 ? 1.6 * go(k, BEAT - 2, BEAT) : 0), u), 2).turn(yaw((1 - u) * 5 + (i == 10 ? 0 : i * 1.3)), 2).bright(k < 0 ? 0 : 0.35 + 0.65 * u);
                    if (k == come + 2) {
                        sound(Sound.BLOCK_ANVIL_LAND, 0.35, 0.5);
                        sound(Sound.BLOCK_STONE_PLACE, 1, 0.5);
                        shake(0.5);
                    }
                }
                if (k == BEAT) {
                    slam(2.8);
                    sound(Sound.ENTITY_IRON_GOLEM_DEATH, 1, 0.5);
                    splash(-4.7, 6, 4);
                    splash(4.7, 6, 4);
                    room.light(at(0, 4, 4.4), 15);
                }
            };
        }

        /** Deep Breath: the wind has a face. It breathes in, bigger and bigger, and then it breathes out. */
        private Scene windFace() {
            Twin face = thing(Thing.WIND, 0, 5, 12, 7, FRONT).bright(0.2);
            return k -> {
                if (k == -18) sound(Sound.ITEM_ELYTRA_FLYING, 0.5, 0.6);
                double in = go(k, 10, BEAT - 3), out = go(k, BEAT - 1, BEAT + 2);
                face.to(0.15 * Math.sin(k * 0.1), 5.2, mix(12, 7.6, go(k, 0, 24)) - 0.8 * out, 3).bright(0.2 + 0.8 * go(k, 4, 24)).size(7 + 6 * in - 1.6 * out + 0.2 * Math.sin(k * 0.3), 2);
                if (k == 10) sound(Sound.ENTITY_BREEZE_INHALE, 1, 0.5);
                if (k > 10 && k < BEAT - 3) {
                    for (int i = 0; i < 3; i++) {
                        Location l = at(some(6), rnd().nextDouble(6), some(3));
                        Vector v = way(l, at(0, 4.4, 7)).multiply(0.5);
                        p.spawnParticle(Particle.CLOUD, l, 0, v.getX(), v.getY(), v.getZ(), 1, null, true);
                    }
                }
                back = -0.4 * in + 0.35 * out;
                if (k == BEAT) {
                    sound(Sound.ENTITY_BREEZE_SHOOT, 1, 0.5);
                    sound(Sound.ENTITY_ENDER_DRAGON_FLAP, 1, 0.5);
                    shake(2.4);
                    room.light(at(0, 4, 4), 14);
                    for (int i = 0; i < 4; i++) ripple(0, 7 - i * 2, 1, 14, Color.WHITE, 10 + i * 2);
                }
                if (k >= BEAT && k < BEAT + 16) for (int i = 0; i < 5; i++) {
                    Location l = at(some(1.6), 4 + some(1.6), 6);
                    p.spawnParticle(Particle.CLOUD, l, 0, some(0.3), some(0.25) - 0.15, 1.1, 1, null, true);
                }
            };
        }

        /** Jet Stream: a storm made of clouds comes over the water, and turns and turns. */
        private Scene tornado() {
            int many = 16;
            Twin[] cloud = new Twin[many];
            for (int i = 0; i < many; i++) cloud[i] = thing(i % 5 == 4 ? Thing.WIND : Thing.CLOUD, 0, i * 0.75, 17, 2 + i * 0.24, FRONT).bright(0.2);
            return k -> {
                if (k == -20) sound(Sound.ITEM_ELYTRA_FLYING, 0.8, 0.5);
                double far = mix(17, 7.6, go(k, 0, BEAT)), side = 5 * Math.sin(k * 0.09) * (1 - go(k, 10, BEAT));
                for (int i = 0; i < many; i++) {
                    double w = k * (0.42 - i * 0.012) + i * 2.4, r = 0.5 + i * 0.27, sway = 0.7 * Math.sin(k * 0.12 - i * 0.25);
                    cloud[i].to(side + sway + Math.cos(w) * r, 0.4 + i * 0.78, far + Math.sin(w) * r, 3).bright(0.25 + 0.75 * go(k, 4, 30));
                    if (i % 5 == 4) cloud[i].turn(yaw(-w + Math.PI / 2), 2);
                }
                if (k >= 0 && k % 3 == 0) dust(Particle.SPLASH, side, 0.2, far, 12, 1, 0.2, 0.2);
                if (k >= 0 && k % 12 == 0) sound(Sound.ENTITY_BREEZE_WHIRL, 1, 0.5);
                if (k == BEAT) {
                    slam(1.8);
                    sound(Sound.ENTITY_BREEZE_SHOOT, 1, 0.5);
                    splash(0, 7.6, 7);
                    room.light(at(0, 4, 4), 15);
                    back = 0.25;
                }
            };
        }

        /** Vine Swing: vines come down out of the dark. One of them has teeth. */
        private Scene vines() {
            double[] side = {-5.4, 5.2, -3, 3.4, 0}, far = {8, 8.6, 10.5, 11, 6.6}, end = {2.4, 3.4, 4.4, 5, 5.6};
            Twin[][] vine = new Twin[5][5];
            for (int i = 0; i < 5; i++) for (int j = 0; j < 5; j++) vine[i][j] = thing(Thing.VINE, side[i], 26, far[i], 3.4, along(new Vector(0, -1, 0)).rotateZ(j * 0.9f)).bright(0.35);
            Twin low = thing(Thing.JAW, 0, 24, 6.6, 7, FRONT).bright(0.4), top = thing(Thing.JAW, 0, 24, 6.6, 7, FRONT).bright(0.4);
            return k -> {
                if (k == -18 || k == -8) sound(Sound.BLOCK_VINE_STEP, 1, 0.5);
                for (int i = 0; i < 5; i++) {
                    double down = mix(24, end[i], go(k, i * 4, i * 4 + 18)), sway = Math.sin(k * 0.07 + i * 1.7);
                    for (int j = 0; j < 5; j++) vine[i][j].to(side[i] + sway * 0.16 * (5 - j), down + 1.4 + j * 3, far[i], 3).bright(0.35 + 0.65 * go(k, i * 4, i * 4 + 20));
                    if (k == i * 4 + 6) sound(Sound.BLOCK_CAVE_VINES_PLACE, 1, 0.5);
                }
                double open = mix(1.35, 0.35, go(k, 18, 30)), snap = go(k, BEAT - 3, BEAT) * (1 - go(k, BEAT + 8, BEAT + 18));
                double w = mix(open, 1.45, snap), near = mix(6.6, 2.9, snap), up = mix(24, 4.4, go(k, 16, 34)) - 1.6 * snap;
                for (int i = 0; i < 2; i++) (i == 0 ? low : top).to(0.4 * Math.sin(k * 0.07 + 6.8), up, near, 2).turn(facing(yaw(Math.PI / 2 + i * Math.PI).rotateZ((float) w)), 2).bright(0.4 + 0.6 * go(k, 20, 34));
                if (k == 20) sound(Sound.ENTITY_HOGLIN_ANGRY, 0.7, 0.5);
                if (k == BEAT) {
                    sound(Sound.ENTITY_EVOKER_FANGS_ATTACK, 1, 0.5);
                    sound(Sound.ENTITY_RAVAGER_ROAR, 0.7, 1.2);
                    shake(2);
                    room.light(at(0, 3, 5), 13);
                }
            };
        }

        /** Angry Forest: a tree grows out of the water, and the tree has a face. And it isn't alone. */
        private Scene forest() {
            double[] side = {0, -6.6, 6.8, -9.6, 9.8}, far = {8, 10.5, 11, 8.4, 9}, tall = {15, 9.5, 10, 7, 7.5};
            Twin[] tree = new Twin[5];
            for (int i = 0; i < 5; i++) tree[i] = stand(Thing.TREE, side[i], -tall[i] - 0.5, far[i], tall[i], 0).bright(0.2);
            return k -> {
                if (k == -20 || k == -7) sound(Sound.ENTITY_CREAKING_AMBIENT, 1, 0.5);
                for (int i = 0; i < 5; i++) {
                    int from = i == 0 ? 4 : 16 + i * 4;
                    if (k == from) splash(side[i], far[i], tall[i] * 0.4);
                    double lean = i == 0 ? 0.32 * go(k, BEAT - 4, BEAT) * (1 - 0.6 * go(k, BEAT + 14, BEAT + 24)) : 0.16 * go(k, BEAT, BEAT + 6);
                    tree[i].to(side[i], mix(-tall[i] - 0.5, -0.4, burst(k, from, from + 20)), far[i], 3).bright(0.2 + 0.8 * go(k, from + 4, from + 24))
                            .turn(yaw(-Math.atan2(side[i], far[i])).rotateX((float) (lean + 0.03 * Math.sin(k * 0.09 + i))).rotateZ((float) (0.05 * Math.sin(k * 0.07 + i * 2))), 3);
                }
                if (k == BEAT) {
                    slam(1.6);
                    sound(Sound.ENTITY_CREAKING_ACTIVATE, 1, 0.5);
                    sound(Sound.ENTITY_RAVAGER_ROAR, 0.8, 0.6);
                    room.light(at(0, 4, 4.5), 14);
                }
                if (k > 10 && k % 3 == 0) dust(Particle.CHERRY_LEAVES, 0, 11, 6, 2, 5, 1, 0.01);
            };
        }

        /** Surf's Up: a wall of water rolls up to them, higher and higher, and stops right over their head. */
        private Scene surf() {
            Twin wave = stand(Thing.BREAKER, 0, -1.4, 18, 16, 0).bright(0.3).stretch(16, 1, 16, 0);
            Twin[] more = {stand(Thing.BREAKER, -13, -1.4, 18.5, 13, 0.25).bright(0.2).stretch(13, 1, 13, 0), stand(Thing.BREAKER, 13, -1.4, 18.5, 13, -0.25).bright(0.2).stretch(13, 1, 13, 0)};
            return k -> {
                if (k == -20) sound(Sound.AMBIENT_UNDERWATER_LOOP, 1, 0.6);
                double u = go(k, 0, BEAT - 2), far = mix(18, 8.4, u), tall = mix(1, 15, go(k, 2, BEAT - 4)) + 0.4 * Math.sin(k * 0.12);
                wave.to(0, -0.7, far, 3).stretch(17, tall, 16, 2).bright(0.3 + 0.7 * go(k, 8, 32));
                for (int i = 0; i < 2; i++) more[i].to(i == 0 ? -12.5 : 12.5, -0.7, far + 2.4, 3).stretch(13, tall * 0.7, 13, 2).bright(0.2 + 0.6 * go(k, 12, 36));
                if (k >= 0 && k < BEAT && k % 6 == 0) {
                    sound(Sound.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 1, 0.5);
                    shake(0.3 + k * 0.02);
                }
                if (k > 6 && k % 2 == 0) {
                    dust(Particle.SPLASH, 0, 0.3, far - 5.6, 26, 5, 0.3, 0.2);
                    dust(Particle.CLOUD, 0, tall * 0.8, far - 2, 3, 4, 0.4, 0.02);
                }
                if (k == BEAT) {
                    slam(1.8);
                    sound(Sound.ENTITY_GENERIC_SPLASH, 1, 0.5);
                    room.light(at(0, 4, 3), 15);
                    splash(0, 4, 7);
                    back = 0.25;
                }
            };
        }

        /** Egg Sac: a bundle of silk comes down on a thread, and something in it moves. */
        private Scene eggSac() {
            Twin sac = thing(Thing.EGG_SAC, 0, 24, 5.6, 6.6, FRONT).bright(0.5);
            Pane thread = pane(Color.WHITE, 230, 0, 36, 5.7, 0.09, 20, 0);
            Twin[] young = new Twin[9];
            for (int i = 0; i < young.length; i++) young[i] = stand(Thing.SPIDER, 0, -3, 5.4, 1.4 + 0.2 * (i % 3), 0).bright(1);
            return k -> {
                if (k == -18 || k == -6) sound(Sound.ENTITY_SPIDER_STEP, 1, 0.6);
                double up = mix(24, 4.8, go(k, 0, 26)), w = 0.1 * Math.sin(k * 0.1), beat = Math.max(0, Math.sin(k * 0.9)) * (k > 22 && k < BEAT ? 0.9 : 0.2);
                sac.to(w * 3, up, 5.6, 3).turn(new Quaternionf().rotationZ((float) w).rotateY(k * 0.02f), 3).size(6.6 + beat, 2).bright(0.5 + 0.5 * go(k, 8, 26));
                thread.to(w * 1.5, up + 13, 5.7, 3);
                if (k > 22 && k < BEAT && k % 7 == 0) {
                    sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1, 1.3);
                    shake(0.3);
                }
                if (k == BEAT) {
                    sound(Sound.ENTITY_TURTLE_EGG_HATCH, 1, 0.6);
                    sound(Sound.BLOCK_WOOL_BREAK, 1, 0.5);
                    sound(Sound.ENTITY_SPIDER_AMBIENT, 1, 1.4);
                    room.light(at(0, 3, 4), 14);
                    bits(Material.WHITE_WOOL, 0, 3, 5, 12, 0.3, 0.25);
                    shake(1);
                }
                if (k >= BEAT) for (int i = 0; i < young.length; i++) {
                    double way = (i - 4) * 0.36, out = Math.max(0, Math.min(1, (k - BEAT - i % 4 * 3) / 24.0)), r = 1 + 4.6 * out;
                    // (they fall out of it, and then they run)
                    double high = out <= 0 ? -3 : Math.max(-0.05, 2.6 - (k - BEAT - i % 4 * 3) * 0.5);
                    young[i].to(Math.sin(way) * r, high + (high <= 0 ? 0.08 * Math.abs(Math.sin(k * 0.9 + i)) : 0), 5.4 - Math.cos(way) * r * 0.9, 2).turn(yaw(way + 0.2 * Math.sin(k * 0.5 + i)), 2);
                }
                if (k > BEAT && k % 5 == 0) sound(Sound.ENTITY_SPIDER_STEP, 0.6, 1.6);
            };
        }

        /** The Weaver: she comes down on her thread, as big as a house. */
        private Scene spider() {
            Twin she = stand(Thing.SPIDER, 0, 26, 9, 17, 0.12).bright(0.1);
            Pane thread = pane(Color.WHITE, 230, 0, 46, 9.4, 0.14, 24, 0);
            Pane[] web = new Pane[8];
            for (int i = 0; i < 8; i++) web[i] = pane(Color.fromRGB(0xD8DCE8), 90, 0, 6, 15, 0.07, 0.01, i * Math.PI / 8);
            Eyes eyes = new Eyes(Color.fromRGB(0xE9FF5A), 0, 7, 12, 3.4, 0.7, 0.7, 0);
            return k -> {
                if (k == -20 || k == -9) sound(Sound.ENTITY_SPIDER_AMBIENT, 1, 0.5);
                if (k == 2) for (Pane x : web) x.shape(0.08, 34, x.turn, 12);
                if (k == 4) eyes.open(1, 3);
                if (k == 14) eyes.gone();
                double up = mix(26, 0, k < 30 ? go(k, 8, 30) : 1), leap = go(k, BEAT - 3, BEAT + 1);
                she.to(0, up - 0.4, 9.4 - 2 * leap, 3).bright(0.1 + 0.9 * go(k, 14, 34)).turn(yaw(0.12 * Math.cos(k * 0.05)).rotateX((float) (0.25 * leap * (1 - go(k, BEAT + 6, BEAT + 18)))), 2);
                thread.to(0, up + 20, 9.6, 3);
                if (k == 30) {
                    slam(1.4);
                    splash(0, 9, 7);
                }
                if (k == BEAT) {
                    sound(Sound.ENTITY_SPIDER_DEATH, 1, 0.5);
                    sound(Sound.ENTITY_RAVAGER_ROAR, 1, 0.8);
                    shake(2.2);
                    room.light(at(0, 4, 5), 14);
                }
                if (k > BEAT && k % 16 == 0) sound(Sound.ENTITY_SPIDER_STEP, 1, 0.5);
            };
        }

        /** Walk the Plank: a fin goes around them, once, and another time. Then it is gone. Then. */
        private Scene shark() {
            Twin shark = stand(Thing.SHARK, 0, -15, 5.6, 13, 0.2).bright(0.9);
            BlockDisplay fin = d().block(at(8, -1, 8), Material.POLISHED_ANDESITE.createBlockData(), Displays.blockTf(new Vector3f(), new Quaternionf().rotationX(0.785f), 0.14f, 1.3f, 1.3f), 0);
            a.keep(fin);
            fin.setBrightness(new Display.Brightness(9, 0));
            fin.setTeleportDuration(3);
            return k -> {
                double w = -k * 0.155 - 0.6, r = mix(7.6, 5, go(k, -26, 26));
                Location l = at(Math.cos(w) * r, mix(0.1, -1.6, go(k, 26, 31)), Math.sin(w) * r + 2);
                fin.teleport(l);
                d().animate(fin, Displays.blockTf(new Vector3f(), yaw(w).rotateX(0.785f), 0.14f, 1.3f, 1.3f), 3, 1);
                if (k < 27 && k % 5 == 0) {
                    Vector v = l.toVector().subtract(room.mid.toVector());
                    ripple(v.getX(), -v.getZ(), 0.4, 3, Color.fromRGB(0x9FC4E8), 12);
                    // (dun dun)
                    sound(Sound.BLOCK_NOTE_BLOCK_BASS, 1, k % 10 == 0 ? 0.53 : 0.56);
                }
                if (k == BEAT - 4) {
                    splash(0, 5.6, 10);
                    sound(Sound.ENTITY_GENERIC_SPLASH, 1, 0.5);
                }
                shark.to(0, mix(-15, 0, burst(k, BEAT - 5, BEAT + 3)) - 3.4 * go(k, BEAT + 10, BEAT + 30), 5.6, 2).turn(yaw(0.2 + 0.1 * Math.sin(k * 0.2)).rotateX((float) (0.22 * go(k, BEAT, BEAT + 4))).rotateZ((float) (0.05 * Math.sin(k * 0.5))), 2);
                if (k == BEAT) {
                    slam(2.6);
                    sound(Sound.ENTITY_RAVAGER_ROAR, 1, 0.7);
                    room.light(at(0, 4, 3), 15);
                }
            };
        }

        /** The Ghost Ship: two lanterns in the fog, a bell, and then a ship as big as the night. */
        private Scene ghostShip() {
            Twin ship = stand(Thing.GHOST_SHIP, -5, -1, 17, 21, 0.75).bright(0);
            Twin[] lamp = {thing(Thing.LANTERN, -6, 4, 14, 1.5, FRONT).bright(1), thing(Thing.LANTERN, -3, 3, 15, 1.2, FRONT).bright(1)};
            return k -> {
                if (k == -22 || k == -8 || k == 8 || k == 24) {
                    sound(Sound.BLOCK_BELL_USE, 0.8, 0.5);
                    sound(Sound.BLOCK_BELL_RESONATE, 0.5, 0.5);
                }
                double u = go(k, -4, BEAT), side = mix(-7, 1.2, u), far = mix(19, 10.4, u), rock = 0.05 * Math.sin(k * 0.08);
                ship.to(side, -1.2 + 0.2 * Math.sin(k * 0.1), far, 3).turn(yaw(0.75 - 0.3 * u).rotateZ((float) rock), 3).bright(go(k, 8, 34));
                for (int i = 0; i < 2; i++) lamp[i].to(side + (i == 0 ? 3.2 : 1.4), 5.2 - i * 1.6 + 0.3 * Math.sin(k * 0.13 + i), far - 6.5 + i, 3).turn(new Quaternionf().rotationZ((float) (0.2 * Math.sin(k * 0.13 + i))), 3);
                if (k >= 0 && k % 3 == 0) {
                    dust(Particle.CLOUD, side, 0.4, far - 3, 5, 6, 0.3, 0.01);
                    if (k % 9 == 0) sound(Sound.BLOCK_WOODEN_TRAPDOOR_OPEN, 0.5, 0.5);
                }
                if (k == BEAT || k == BEAT + 5 || k == BEAT + 10) {
                    int i = (k - BEAT) / 5;
                    sound(Sound.ENTITY_GENERIC_EXPLODE, 1, 0.6);
                    shake(1.8);
                    d().flash(at(side - 3 + i * 3, 3.4, far - 5), other, 3f, 5);
                    dust(Particle.LARGE_SMOKE, side - 3 + i * 3, 3.4, far - 5.4, 14, 0.5, 0.3, 0.08);
                    a.fling(Thing.CANNONBALL, at(side - 3 + i * 3, 3.4, far - 5), 1, new Vector((i - 1) * 0.35, 0.16, 1.1), 0.03, 20);
                    room.light(at(0, 4, 5), 14);
                }
            };
        }

        // ------------------------------------------------------------------ the rare ones

        /** Behind You: they look ahead, and there is nobody. The camera turns around them. There is somebody. */
        private Scene behindYou() {
            Twin ghost = stand(Thing.GHOST, 0, -7, -1.9, 5.4, Math.PI).bright(0), knife = thing(Thing.DAGGER, 0, -4, -1, 1.9, along(new Vector(0, -1, 0))).bright(0);
            view = k -> {
                double u = go(k, 12, 28), w = Math.PI * u;
                look(0.9 * Math.cos(w) + 0.1, mix(1.35, 1.5, u), mix(-1.7, 1.75, u) , 0, mix(1.9, 2.1, u), mix(6, -1.2, u));
            };
            return k -> {
                if (k == -14) sound(Sound.ENTITY_VEX_AMBIENT, 0.6, 0.5);
                if (k == 6 || k == 14) sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1, 0.9);
                if (k == 26) sound(Sound.ENTITY_WARDEN_NEARBY_CLOSEST, 1, 0.6);
                // (for the poster it stands on the other side, and there that is behind them again)
                double far = k < COMES + GIFT ? -1.9 : 2.3, turn = k < COMES + GIFT ? Math.PI : 0, face = k < COMES + GIFT ? -1 : 1;
                double up = mix(-7, -0.2, burst(k, 27, 37)) + 0.15 * Math.sin(k * 0.12);
                ghost.to(0, up, far, 3).turn(yaw(turn).rotateX((float) (0.18 * go(k, BEAT - 6, BEAT))), 3).bright(0.8 * go(k, 28, BEAT));
                double raised = go(k, 32, BEAT - 1) - 0.35 * go(k, BEAT, BEAT + 3);
                knife.to(face * -0.9, up + 2.6 + 1.7 * raised, far - face * 1.2, 3).turn(yaw(turn).rotateX((float) (2.2 - 0.9 * raised)), 3).bright(go(k, 32, BEAT - 1));
                if (k == 27) ripple(0, -1.9, 0.6, 7, own, 14);
                if (k == BEAT) {
                    sound(Sound.ENTITY_ENDERMAN_SCREAM, 1, 0.5);
                    sound(Sound.ITEM_TRIDENT_THUNDER, 1, 0.8);
                    shake(2);
                    room.light(at(0, 4, -1), 12);
                }
            };
        }

        /** Funeral March: little lights far away. Then faces over them. Two long rows, and somebody taller between them. */
        private Scene march() {
            int many = 10;
            Twin[] ghost = new Twin[many + 1], lamp = new Twin[many + 1];
            for (int i = 0; i <= many; i++) {
                double tall = i == many ? 9 : 4;
                ghost[i] = stand(Thing.GHOST, 0, -12, 18, tall, 0).bright(0);
                lamp[i] = thing(Thing.LANTERN, 0, -12, 18, i == many ? 1.8 : 1, FRONT).bright(1);
            }
            return k -> {
                if (k >= -24 && k < BEAT && Math.floorMod(k, 12) == 0) {
                    sound(Sound.BLOCK_BELL_USE, 0.6, 0.5);
                    shake(0.15);
                }
                for (int i = 0; i <= many; i++) {
                    boolean last = i == many;
                    double row = i / 2, side = last ? 0 : (i % 2 == 0 ? -1 : 1) * 3.4, far = last ? mix(24, 10.4, go(k, 6, BEAT)) : 4.4 + row * 2.4 + 15 * (1 - go(k, -6, BEAT));
                    double bob = Math.abs(Math.sin(k * 0.2 + row)) * 0.25 * (1 - go(k, BEAT - 4, BEAT)), turn = last ? 0 : (i % 2 == 0 ? 1 : -1) * 0.9 * go(k, BEAT - 6, BEAT + 2);
                    double up = far > 17 ? -14 : -0.1 + bob, bow = last ? 0 : 0.35 * go(k, BEAT, BEAT + 8);
                    ghost[i].to(side, up, far, 3).turn(yaw(turn).rotateX((float) bow), 3).bright(0.85 * go((int) (100 * (15 - far)), 0, 700));
                    lamp[i].to(side + (last ? 1.6 : 0.5 * (i % 2 == 0 ? 1 : -1)), up + (last ? 4.4 : 1.8), far - (last ? 2.6 : 1.3), 3);
                }
                if (k == BEAT) {
                    sound(Sound.BLOCK_BELL_USE, 1, 0.5);
                    sound(Sound.BLOCK_BELL_RESONATE, 1, 0.5);
                    sound(Sound.ENTITY_VEX_CHARGE, 0.8, 0.5);
                    sound(Sound.PARTICLE_SOUL_ESCAPE, 1, 0.5);
                    room.light(at(0, 3, 6), 11);
                    shake(0.8);
                }
            };
        }

        /** Buried Alive: a coffin comes up out of the water, and the lid opens. */
        private Scene coffin() {
            double size = 12;
            Twin box = stand(Thing.COFFIN, 0, -13, 7, size, 0).bright(0.4), lid = new Twin(Thing.COFFIN_LID, at(-0.27 * size, -13, 7 - 0.2 * size), size, FRONT, -0.27f, -0.5f, -0.03f).bright(0.4);
            Eyes eyes = new Eyes(Color.fromRGB(0xFF2A3C), 0, 8.6, 5.2, 1.3, 0.6, 0.26, -0.35);
            Twin[] bat = new Twin[8];
            for (int i = 0; i < bat.length; i++) bat[i] = thing(Thing.BAT, 0, -4, 7, 1.8 + 0.3 * (i % 3), FRONT).bright(1);
            return k -> {
                if (k == -18) sound(Sound.BLOCK_WOODEN_DOOR_CLOSE, 0.8, 0.5);
                if (k == 2) splash(0, 7, 6);
                double up = mix(-13, -0.4, burst(k, 0, 22)), open = go(k, 25, BEAT);
                box.to(0, up, 7, 3).bright(0.4 + 0.6 * go(k, 6, 24));
                lid.to(-0.27 * size, up, 7 - 0.2 * size, 3).turn(new Quaternionf().rotationY((float) (-2.8 * open)), 2).bright(0.4 + 0.6 * go(k, 6, 24));
                if (k == 25) {
                    sound(Sound.BLOCK_WOODEN_DOOR_OPEN, 1, 0.5);
                    sound(Sound.BLOCK_CHEST_LOCKED, 1, 0.5);
                }
                if (k == 32) eyes.open(1, 3);
                if (k == BEAT) {
                    sound(Sound.ENTITY_BAT_TAKEOFF, 1, 0.6);
                    sound(Sound.ENTITY_WITCH_CELEBRATE, 0.7, 0.5);
                    sound(Sound.ENTITY_WITHER_AMBIENT, 0.8, 0.6);
                    shake(1.6);
                    room.light(at(0, 4, 4), 13);
                    ripple(0, 7, 2, 20, own, 18);
                }
                if (k >= BEAT - 2) for (int i = 0; i < bat.length; i++) {
                    double u = Math.min(1, (k - BEAT + 2) / 26.0), w = i * TAU / 8 + k * 0.13, r = 6.4 * ease(u);
                    Location l = at(Math.cos(w) * r, 5 + 3 * Math.sin(i * 1.9) * u + 0.8 * Math.sin(k * 0.4 + i), 7 - 2.6 * (1 - u) + Math.sin(w) * r * 0.5);
                    bat[i].turn(along(new Vector(-Math.sin(w), 0.2 * Math.sin(k * 0.4 + i), -Math.cos(w) * 0.5)).rotateX((float) (0.4 * Math.sin(k * 1.4 + i))), 2).to(l, 2);
                }
                if (k > BEAT && k % 14 == 0) sound(Sound.ENTITY_BAT_AMBIENT, 0.4, 0.7);
            };
        }

        /** Blood Chalice: a cup of gold comes up, blood rains into it, until it runs over. */
        private Scene chalice() {
            Twin cup = stand(Thing.CHALICE, 0, -12, 7, 10.5, 0.3).bright(0.5);
            Pane[] run = new Pane[5];
            for (int i = 0; i < run.length; i++) run[i] = pane(Color.fromRGB(i % 2 == 0 ? 0xD0002A : 0x9A0020), 255, -2.6 + i * 1.3, 8.6, 3.9, 1, 0.01, 0);
            return k -> {
                if (k == -16 || k == -7) sound(Sound.BLOCK_POINTED_DRIPSTONE_DRIP_LAVA, 1, 0.5);
                if (k == 1) splash(0, 7, 5);
                cup.to(0, mix(-12, -0.3, burst(k, 0, 20)), 7, 3).turn(yaw(0.3 + k * 0.012), 3).bright(0.5 + 0.5 * go(k, 6, 22));
                if (k > 14 && k < BEAT + 4 && k % 2 == 0) {
                    bits.add(new Bit(Material.RED_CONCRETE, at(some(2.4), 19, 7 + some(2)), 0.3 + rnd().nextDouble(0.3), new Vector(0, -0.5, 0)));
                    if (k % 6 == 0) sound(Sound.BLOCK_HONEY_BLOCK_FALL, 0.9, 0.5 + k * 0.012);
                }
                if (k == BEAT) {
                    sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1, 0.5);
                    sound(Sound.ENTITY_GENERIC_DRINK, 1, 0.5);
                    sound(Sound.ENTITY_WITHER_SPAWN, 0.5, 0.6);
                    shake(1.4);
                    room.light(at(0, 5, 3.4), 14);
                }
                if (k >= BEAT && k <= BEAT + 16) for (int i = 0; i < run.length; i++) {
                    double u = go(k, BEAT + i % 3 * 2, BEAT + 10 + i % 3 * 2), low = 4.6 + (i % 2);
                    run[i].shape(1, Math.max(0.01, low * u), 0, 2).to(-2.6 + i * 1.3, 8.9 - low * u / 2, 3.9 - (2 - Math.abs(i - 2)) * 0.45, 2);
                }
                if (k >= BEAT && k % 9 == 0) ripple(0, 7, 2, 24, Color.fromRGB(0xB00024), 22);
                if (k >= BEAT + 6 && k < BEAT + 40) floor(Material.RED_STAINED_GLASS, 0, 7, (k - BEAT - 4) * 0.3);
            };
        }

        /** Prism: a stone of glass floats down, a white ray finds it, and it breaks into all colours. */
        private Scene prism() {
            Twin glass = thing(Thing.PRISM, 0, 24, 7.4, 6.4, FRONT).bright(0.5);
            Line in = new Line(Color.WHITE, 255);
            Line[] out = new Line[7];
            for (int i = 0; i < 7; i++) out[i] = new Line(Color.fromRGB(java.awt.Color.HSBtoRGB(i / 8f, 0.85f, 1f) & 0xFFFFFF), 235);
            return k -> {
                if (k == -15) sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 0.6);
                double up = mix(24, 5, go(k, 0, 22)) + 0.2 * Math.sin(k * 0.1);
                glass.to(0, up, 7.4, 3).turn(yaw(k * 0.045), 3).bright(0.5 + 0.5 * go(k, 6, 24));
                Location mid = at(0, up, 7.4), from = at(-17, 17, 13);
                if (k >= 26) {
                    double u = go(k, 26, 31);
                    in.between(from, from.clone().add(mid.toVector().subtract(from.toVector()).multiply(u)), 0.4, 2);
                }
                if (k == 26) sound(Sound.BLOCK_BEACON_ACTIVATE, 1, 1.4);
                if (k == BEAT) {
                    for (int i = 0; i < 5; i++) sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 0.7 + i * 0.25);
                    sound(Sound.BLOCK_BEACON_POWER_SELECT, 1, 1.4);
                    d().flash(at(0, 5, 5), Color.WHITE, 5f, 6);
                    shake(1.4);
                    room.light(at(0, 4, 4), 15);
                }
                if (k >= BEAT) for (int i = 0; i < 7; i++) {
                    double w = -0.75 + i * 0.25 + 0.12 * Math.sin(k * 0.05), r = 17 * go(k, BEAT, BEAT + 5);
                    out[i].between(mid, mid.clone().add(Math.cos(w) * r, Math.sin(w) * r * 0.75, 1.5), 0.3 + 0.08 * Math.sin(k * 0.3 + i), 2);
                }
            };
        }

        /** Crystal Tide: row after row of crystals breaks out of the water, closer and bigger each time. */
        private Scene crystals() {
            int rows = 5;
            Twin[][] all = new Twin[rows][];
            double[] tall = {3.4, 4.6, 6, 7.4, 14}, far = {16, 13.6, 11.2, 9, 8};
            for (int i = 0; i < rows; i++) {
                int many = i == 4 ? 1 : 5;
                all[i] = new Twin[many];
                for (int j = 0; j < many; j++) all[i][j] = stand(Thing.CRYSTALS, i == 4 ? 0 : (j - 2) * (3.6 + i * 0.3) + (i % 2) * 1.2, -tall[i] - 0.5, far[i], tall[i] * (i == 4 ? 1 : 0.8 + 0.3 * (j % 2)), j * 1.7 + i).bright(0.9);
            }
            return k -> {
                if (k == -18 || k == -10 || k == -4) sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 0.6 - k * 0.01);
                for (int i = 0; i < rows; i++) {
                    int from = i == 4 ? BEAT - 3 : 3 + i * 8;
                    double up = mix(-tall[i] - 1, -0.4, burst(k, from, from + 6));
                    for (int j = 0; j < all[i].length; j++) all[i][j].to(i == 4 ? 0 : (j - 2) * (3.6 + i * 0.3) + (i % 2) * 1.2, up, far[i], 2);
                    if (k == from + 1) {
                        sound(Sound.BLOCK_AMETHYST_CLUSTER_BREAK, 1, 1.2 - i * 0.14);
                        for (int j = 0; j < 3; j++) sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 0.6 + i * 0.2 + j * 0.15);
                        shake(0.3 + 0.15 * i);
                        ripple(0, far[i], 2, 16, own, 14);
                        room.light(at(0, 3, far[i] - 3), 8 + i);
                    }
                }
                if (k == BEAT) {
                    slam(2);
                    sound(Sound.BLOCK_GLASS_BREAK, 1, 0.6);
                    room.light(at(0, 4, 4), 15);
                    bits(Material.AMETHYST_BLOCK, 0, 1, 5.6, 14, 0.3, 0.32);
                }
                if (k > 4 && k % 2 == 0) dust(Particle.END_ROD, 0, 4, 8, 2, 5, 3, 0.01);
            };
        }

        /** Plague Toad: something hops. Closer. And closer. */
        private Scene toad() {
            Twin toad = stand(Thing.TOAD, 0, 0, 19, 10.5, 0).bright(0.1);
            double[] far = {19, 15, 11, 6.8};
            int[] from = {-2, 12, 27};
            return k -> {
                if (k == -20 || k == -11) {
                    slam(0.4);
                    sound(Sound.ENTITY_FROG_AMBIENT, 0.8, 0.5);
                }
                int n = k < from[1] ? 0 : k < from[2] ? 1 : 2;
                double u = Math.max(0, Math.min(1, (k - from[n]) / 11.0)), up = hop(u, 4.4), squash = u >= 1 ? Math.max(0, 1 - (k - from[n] - 11) / 4.0) : 0;
                double puff = k > BEAT ? 0.5 * Math.max(0, Math.sin((k - BEAT) * 0.28)) : 0;
                toad.to(0, up - 0.2, mix(far[n], far[n + 1], u), 2).turn(yaw(0.12 * Math.sin(n * 2 + 1)).rotateX((float) (u > 0 && u < 1 ? 0.35 - 0.7 * (1 - u) : 0)), 2).bright(0.1 + 0.9 * go(k, 6, 32))
                        .stretch(10.5 * (1 + 0.16 * squash) + puff, 10.5 * (1 - 0.22 * squash) + puff * 0.4, 10.5, 2);
                if (k == from[n] + 11) {
                    slam(0.9 + n * 0.8);
                    splash(0, far[n + 1], 6);
                    sound(Sound.BLOCK_SLIME_BLOCK_FALL, 1, 0.5);
                }
                if (k == BEAT + 2 || k > BEAT && (k - BEAT) % 24 == 0) {
                    sound(Sound.ENTITY_FROG_LONG_JUMP, 1, 0.5);
                    sound(Sound.ENTITY_FROG_AMBIENT, 1, 0.5);
                    if (k == BEAT + 2) room.light(at(0, 4, 3), 14);
                }
                if (k > 10 && k % 4 == 0) fog(own, 0, 1, mix(far[n], far[n + 1], u), 5, 3, 0.5);
            };
        }

        /** Creeping Fog: green fog, two yellow lenses in it, and the doctor bends down to them. */
        private Scene plague() {
            Twin doctor = stand(Thing.BEAK, 0, -1, 15, 12, 0).bright(0);
            Eyes eyes = new Eyes(other, 0, 7, 13, 2.6, 1, 1, 0);
            return k -> {
                if (k == -18) sound(Sound.ENTITY_WARDEN_LISTENING, 1, 0.5);
                if (k == 4) eyes.open(1, 5);
                if (k == 20) eyes.gone();
                if (k >= -10 && k % 2 == 0) {
                    fog(own, 0, 0.6, 8, 12, 6, 0.5);
                    fog(t.secondary(), 0, 1.4, 11, 8, 6, 1.4);
                }
                double u = go(k, 10, BEAT), bend = go(k, BEAT - 4, BEAT + 4);
                doctor.to(0, -1.2, mix(15, 8.6, u), 3).bright(go(k, 14, BEAT - 4)).turn(yaw(0.1 * Math.sin(k * 0.05)).rotateX((float) (0.2 * bend)).rotateZ((float) (0.24 * bend * Math.cos((k - BEAT) * 0.06))), 3);
                if (k == 16 || k == 26 || k == 36) {
                    sound(Sound.ENTITY_WARDEN_STEP, 1, 0.5);
                    shake(0.4);
                }
                if (k == BEAT) {
                    sound(Sound.ENTITY_WITCH_AMBIENT, 1, 0.5);
                    sound(Sound.ENTITY_PLAYER_BREATH, 1, 0.5);
                    sound(Sound.ENTITY_WITHER_AMBIENT, 0.7, 0.5);
                    shake(1);
                    room.light(at(0, 4, 4), 13);
                }
            };
        }

        /** Live Wire: a power line rises out of the water like a snake, and strikes. */
        private Scene wire() {
            int parts = 9;
            Line[] skin = new Line[parts], core = new Line[parts];
            for (int i = 0; i < parts; i++) {
                skin[i] = new Line(own, 215);
                core[i] = new Line(other, 255);
            }
            Location[] now = new Location[parts + 1];
            return k -> {
                if (k == -18 || k == -9 || k == -3) {
                    sound(Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.4, 1.7);
                    room.light(at(0, 4, 0), k == -9 ? 3 : 15);
                }
                double tall = 14 * go(k, 2, 24), strike = go(k, BEAT - 3, BEAT) * (1 - go(k, BEAT + 5, BEAT + 14));
                if (k >= 0 && k % 2 == 0) {
                    for (int i = 0; i <= parts; i++) {
                        double u = i / (double) parts, w = Math.sin(k * 0.21 - u * 5) * 4 * u * (1 - strike), bow = Math.sin(u * Math.PI) * strike * 6;
                        now[i] = at(w + some(0.1), Math.max(0, mix(u * tall, 0.1 + bow, strike * u)), mix(8 + Math.cos(k * 0.17 - u * 4) * 1.2 * u, 8 - 6 * u, strike));
                    }
                    for (int i = 0; i < parts; i++) {
                        skin[i].between(now[i], now[i + 1], 1.5 - 0.09 * i, 2);
                        core[i].between(now[i], now[i + 1], 0.7 - 0.04 * i, 2);
                    }
                    bolt(now[parts], now[parts].clone().add(some(4), some(3), some(2)), other, 2.4);
                    p.spawnParticle(Particle.ELECTRIC_SPARK, now[parts], 8, 0.3, 0.3, 0.3, 0.3, null, true);
                }
                if (k > 4 && k % 9 == 0) sound(Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.5, 1.6);
                if (k == BEAT) {
                    sound(Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1, 1);
                    sound(Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1, 0.6);
                    d().flash(at(0, 0.6, 2.2), other, 4f, 6);
                    splash(0, 2.4, 4);
                    shake(2.4);
                    room.light(at(0, 3, 4), 15);
                }
            };
        }

        /** High Voltage: three coils come up, one after the other, and then the air between them burns. */
        private Scene coils() {
            double[] side = {-6, 6, 0}, far = {7.4, 7.4, 11.4}, tall = {12.5, 12.5, 15};
            Twin[] coil = new Twin[3];
            Line[] arc = {new Line(own, 235), new Line(other, 255), new Line(own, 235)};
            for (int i = 0; i < 3; i++) coil[i] = stand(Thing.COIL, side[i], -tall[i] - 0.5, far[i], tall[i], 0).bright(0.4);
            return k -> {
                if (k == -16 || k == -6) sound(Sound.BLOCK_BEACON_AMBIENT, 1, 1.4);
                for (int i = 0; i < 3; i++) {
                    int from = 2 + i * 8;
                    if (k == from) {
                        splash(side[i], far[i], 4);
                        sound(Sound.BLOCK_PISTON_EXTEND, 1, 0.5);
                    }
                    if (k == from + 9) {
                        slam(0.6);
                        sound(Sound.BLOCK_COPPER_BULB_TURN_ON, 1, 0.6);
                        room.light(at(side[i] * 0.6, 4, far[i] - 3), 11);
                    }
                    coil[i].to(side[i], mix(-tall[i] - 0.5, -0.3, burst(k, from, from + 10)), far[i], 2).bright(k >= from + 9 ? 1 : 0.4);
                }
                Location[] top = new Location[3];
                for (int i = 0; i < 3; i++) top[i] = at(side[i], tall[i] * 0.86, far[i]);
                if (k >= 26 && k % 2 == 0) {
                    int i = k / 2 % 3;
                    for (int j = 0; j < 3; j++) {
                        boolean on = j != (k / 6) % 3;
                        Location from = on ? up3(top[j]) : at(0, -9, 9), to = on ? up3(top[(j + 1) % 3]) : at(0, -9.1, 9);
                        arc[j].between(from, to, on ? 0.2 + rnd().nextDouble(0.35) : 0.01, 1);
                    }
                    bolt(top[i], top[(i + 1) % 3], k % 4 == 0 ? own : other, 2.6);
                    if (k % 4 == 0) sound(Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.5, 1.5);
                }
                if (k == BEAT || k == BEAT + 6 || k > BEAT + 6 && k % 17 == 0) {
                    bolt(top[2], at(0, 0.2, 4), other, 3);
                    bolt(top[2], at(0.4, 0.2, 4.2), own, 2);
                    d().flash(at(0, 0.8, 4), other, 4f, 5);
                    ripple(0, 4, 1, 14, own, 12);
                    if (k <= BEAT + 6) {
                        sound(Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1, 0.8);
                        shake(2.4);
                    }
                    room.light(at(0, 4, 4), 15);
                }
            };
        }

        private Location up3(Location l) { return l.clone().add(some(0.7), some(0.7), some(0.5)); }

        /** Scrapyard: all the scrap of the world comes flying, and stands up. */
        private Scene scrapGiant() {
            Thing[] what = {Thing.SCRAP, Thing.SCRAP, Thing.IRON_BALL, Thing.GEAR, Thing.PLUS, Thing.MINUS, Thing.SCRAP, Thing.SCRAP, Thing.IRON_BALL, Thing.IRON_BALL, Thing.IRON_BALL, Thing.GEAR, Thing.GEAR};
            double[][] own = {{-1.8, 1.4, 8, 3.6}, {1.8, 1.4, 8, 3.6}, {0, 3.8, 8.2, 3.6}, {0, 6.6, 8, 6}, {-3.7, 8.2, 8, 3.6}, {3.7, 8.2, 8, 3.6}, {-4.6, 5.8, 7.8, 3}, {4.6, 5.8, 7.8, 3}, {-4.8, 3.6, 7.2, 2.8}, {4.8, 3.6, 7.2, 2.8}, {0, 10.6, 7.8, 3.6}, {-1.9, 12, 8.1, 2}, {1.9, 12, 8.1, 2}};
            for (double[] x : own) {
                x[0] *= 1.35;
                x[1] *= 1.35;
                x[2] += 0.8;
                x[3] *= 1.35;
            }
            Twin[] part = new Twin[own.length];
            double[][] from = new double[own.length][];
            for (int i = 0; i < own.length; i++) {
                double w = i * 2.1 + 1;
                from[i] = new double[]{Math.cos(w) * 18, 2 + 10 * Math.abs(Math.sin(w * 1.3)), 8 + Math.sin(w) * 9};
                part[i] = thing(what[i], from[i][0], from[i][1], from[i][2], own[i][3], yaw(i)).bright(0);
            }
            Eyes eyes = new Eyes(Color.fromRGB(0xFF3030), 0, 13.1, 5.8, 1.9, 1, 0.42, -0.25);
            return k -> {
                if (k == -16 || k == -5) sound(Sound.BLOCK_CHAIN_STEP, 1, 0.5);
                for (int i = 0; i < part.length; i++) {
                    int come = 2 + i * 5 / 2;
                    double u = fall(k, come - 9, come + 2);
                    Quaternionf q = u >= 1 ? (what[i] == Thing.GEAR ? new Quaternionf().rotationZ((float) (k * (i == 3 ? 0.06 : i == 11 ? -0.12 : 0.12))) : yaw(i == 10 ? 0 : i * 0.8)) : yaw(k * 0.5 + i).rotateX(k * 0.4f);
                    part[i].to(mix(from[i][0], own[i][0], u), mix(from[i][1], own[i][1] + (i > 1 ? 0.12 * Math.sin(k * 0.1) : 0), u), mix(from[i][2], own[i][2], u), 2).turn(q, 2).bright(k < 0 ? 0 : 0.35 + 0.65 * u);
                    if (k == come + 2) {
                        sound(Sound.BLOCK_ANVIL_LAND, 0.4, 0.8 + 0.06 * i);
                        shake(0.45);
                        p.spawnParticle(Particle.ELECTRIC_SPARK, part[i].at, 10, 0.6, 0.6, 0.6, 0.4, null, true);
                    }
                }
                if (k == BEAT) {
                    eyes.open(1, 2);
                    slam(1.8);
                    sound(Sound.ENTITY_IRON_GOLEM_HURT, 1, 0.5);
                    sound(Sound.BLOCK_PISTON_CONTRACT, 1, 0.5);
                    sound(Sound.BLOCK_BEACON_ACTIVATE, 1, 0.5);
                    room.light(at(0, 4, 4.4), 15);
                }
                if (k > BEAT) eyes.to(0, 13.1 + 0.12 * Math.sin(k * 0.1), 5.8, 1.9, 2);
            };
        }

        /** Railgun: two rails slide out of the dark and point at them. The light between them grows. */
        private Scene railgun() {
            Location goal = at(0, 2.7, -2);
            Twin[] rail = new Twin[2];
            for (int i = 0; i < 2; i++) rail[i] = thing(Thing.RAIL, i == 0 ? -2.6 : 2.6, 5, 26, 21, FRONT).bright(0.2);
            Pane ball = pane(Pic.DISC, 0, own, 255, 0, 4.4, 4.2, 0.02, 0), hot = pane(Pic.DISC, 0, Color.WHITE, 255, 0, 4.4, 4.1, 0.02, 0);
            Line shot = new Line(own, 235), white = new Line(Color.WHITE, 255);
            return k -> {
                if (k == -16) sound(Sound.BLOCK_PISTON_EXTEND, 0.8, 0.5);
                double far = mix(26, 12.4, go(k, 0, 18)) + 1.8 * go(k, BEAT, BEAT + 2) * (1 - go(k, BEAT + 4, BEAT + 18));
                for (int i = 0; i < 2; i++) {
                    Location l = at(i == 0 ? -2.7 : 2.7, 6, far);
                    rail[i].to(l, 3).turn(along(way(at(0, 6, far), goal)).rotateZ(i == 0 ? 0.3f : -0.3f), 3).bright(0.2 + 0.8 * go(k, 4, 22));
                }
                if (k == 18) {
                    slam(0.5);
                    sound(Sound.BLOCK_IRON_TRAPDOOR_CLOSE, 1, 0.5);
                }
                double load = go(k, 20, BEAT - 2) * (1 - go(k, BEAT, BEAT + 2)) + 0.55 * go(k, BEAT + 14, BEAT + 40);
                ball.shape(4.6 * load + 0.02 + some(0.3) * load, 4.6 * load + 0.02, 0, 1);
                hot.shape(2.6 * load + 0.02, 2.6 * load + 0.02, 0, 1);
                if (k >= 20 && k < BEAT && k % 3 == 0) sound(Sound.BLOCK_NOTE_BLOCK_BIT, 0.9, 0.5 + (k - 20) * 0.07);
                if (k == BEAT) {
                    Location from = at(0, 4.9, 6), to = at(1.6, 2.9, -18);
                    shot.between(from, to, 1.5, 1);
                    white.between(from, to, 0.7, 1);
                    sound(Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1, 1.4);
                    sound(Sound.ENTITY_WARDEN_SONIC_BOOM, 1, 1);
                    shake(3);
                    room.light(at(0, 4, 2), 15);
                    d().flash(at(0, 4.6, 4), Color.WHITE, 5f, 5);
                }
                if (k == BEAT + 6) {
                    shot.between(at(0, -8, 6), at(0, -8.2, 6), 0.01, 1);
                    white.between(at(0, -8, 6), at(0, -8.2, 6), 0.01, 1);
                }
                if (k > 20 && k % 3 == 0) bolt(at(-2.6, 5, far - 7), at(2.6, 5, far - 7), other, 1.6);
            };
        }

        /** Three Colours: this black is a canvas. Somebody throws paint at it. */
        private Scene paint() {
            Color[] paint = {Color.fromRGB(0xFF3B30), Color.fromRGB(0x2F7BFF), Color.fromRGB(0xFFD21F)};
            double[][] spot = {{-6, 6.6}, {6.4, 5.6}, {0.4, 10}};
            int[] when = {8, 18, 28};
            Twin[] bucket = new Twin[3];
            Pane[] splat = new Pane[3];
            for (int i = 0; i < 3; i++) {
                bucket[i] = thing(Thing.BUCKET, spot[i][0] * 2.6, -4, 3, 3.6, FRONT).bright(1);
                splat[i] = pane(Pic.SPLAT, 0, paint[i], 255, spot[i][0], spot[i][1], 9 - i * 0.12, 0.02, i * 1.7);
            }
            List<Pane> more = new ArrayList<>();
            return k -> {
                if (k == -14) sound(Sound.ITEM_BUCKET_FILL, 1, 0.6);
                for (int i = 0; i < 3; i++) {
                    double u = Math.max(0, Math.min(1, (k - when[i] + 8) / 8.0));
                    bucket[i].to(mix(spot[i][0] * 2.6, spot[i][0] * 1.25, u), mix(-4, spot[i][1] - 2.6, u) + hop(u, 2), mix(3, 6.4, u), 2).turn(yaw(i).rotateX((float) (u * TAU * 0.8 + 0.1 * Math.sin(k * 0.08 + i))), 2);
                    if (k == when[i]) {
                        splat[i].shape(14, 14, i * 1.7 + 0.3, 2);
                        sound(Sound.BLOCK_SLIME_BLOCK_BREAK, 1, 0.5 + i * 0.12);
                        sound(Sound.ENTITY_PLAYER_SPLASH, 1, 0.8);
                        shake(0.9);
                        bits(i == 0 ? Material.RED_CONCRETE : i == 1 ? Material.BLUE_CONCRETE : Material.YELLOW_CONCRETE, spot[i][0], spot[i][1], 8, 9, 0.3, 0.3);
                        ripple(spot[i][0], 8, 1, 12, paint[i], 14);
                    }
                }
                if (k == BEAT) {
                    for (int i = 0; i < 9; i++) {
                        Color c = Color.fromRGB(java.awt.Color.HSBtoRGB(i / 9f, 0.8f, 1f) & 0xFFFFFF);
                        Pane x = pane(Pic.SPLAT, 0, c, 255, Math.cos(i * 0.7) * (8 + i % 3 * 2.4), 6.6 + Math.sin(i * 0.7) * 6, 8.6 - i * 0.07, 0.02, i);
                        x.shape(6.4 + i % 3 * 2.4, 6.4 + i % 3 * 2.4, i + 0.3, 2 + i % 3);
                        more.add(x);
                    }
                    sound(Sound.ENTITY_FIREWORK_ROCKET_TWINKLE, 1, 0.8);
                    sound(Sound.BLOCK_SLIME_BLOCK_BREAK, 1, 0.5);
                    sound(Sound.ENTITY_GENERIC_EXPLODE, 0.5, 1.2);
                    shake(2);
                    room.light(at(0, 5, 5), 15);
                }
            };
        }

        /** Doodle Army: a brush draws somebody. It has friends. */
        private Scene doodles() {
            Twin brush = thing(Thing.BRUSH, 8, 4, 6, 5.6, FRONT).bright(0), big = stand(Thing.STICKMAN, 0, -0.1, 7.6, 11, 0).bright(1).stretch(11, 0.02, 11, 0);
            double[] side = {-5.4, 5.2, -3.4, 3.6, -7.4, 7.4}, far = {5.6, 6, 8.6, 9, 9, 8.4};
            Twin[] small = new Twin[6];
            for (int i = 0; i < 6; i++) small[i] = stand(Thing.STICKMAN, side[i], -6, far[i], 3.4 + 0.5 * (i % 3), 0).bright(1);
            return k -> {
                if (k == -16) sound(Sound.ITEM_BRUSH_BRUSHING_GENERIC, 1, 0.8);
                if (k >= 0 && k % 5 == 0 && k < 26) sound(Sound.ITEM_BRUSH_BRUSHING_GENERIC, 1, 0.7 + k * 0.02);
                double drawn = go(k, 2, 26);
                brush.bright(k < 0 ? 0 : 1);
                brush.to(k < 28 ? Math.sin(k * 0.8) * 2.6 : mix(2, 14, go(k, 28, 36)), k < 28 ? 0.4 + 10.4 * drawn : 9, 6.6, 2).turn(new Quaternionf().rotationZ((float) (0.5 + 0.35 * Math.cos(k * 0.8))), 2);
                double hop = k > BEAT ? Math.abs(Math.sin((k - BEAT) * 0.22)) : 0;
                big.stretch(11, Math.max(0.02, 11 * drawn) * (1 + (k > BEAT ? 0.06 * Math.sin((k - BEAT) * 0.44) : 0)), 11, 2).to(0, -0.1 + hop * 0.8, 7.6, 2).turn(new Quaternionf().rotationZ((float) (k > 30 ? 0.1 * Math.sin(k * 0.22) : 0)), 2);
                for (int i = 0; i < 6; i++) {
                    int from = 27 + i * 2;
                    double u = Math.max(0, Math.min(1, (k - from) / 7.0)), jump = k > from + 7 ? Math.abs(Math.sin((k + i * 5) * 0.3)) * 0.9 : 0;
                    small[i].to(side[i], mix(-6, -0.1, ease(u)) + hop(u, 2.6) + jump, far[i], 2).turn(yaw(-Math.atan2(side[i], far[i])).rotateZ((float) (0.2 * Math.sin((k + i * 5) * 0.3))), 2);
                    if (k == from + 2) {
                        splash(side[i], far[i], 1);
                        sound(Sound.ENTITY_CHICKEN_EGG, 1, 0.8 + i * 0.12);
                    }
                }
                if (k == 26) sound(Sound.BLOCK_NOTE_BLOCK_XYLOPHONE, 1, 1.4);
                if (k == BEAT) {
                    sound(Sound.ENTITY_PILLAGER_CELEBRATE, 1, 1.5);
                    sound(Sound.ENTITY_VILLAGER_CELEBRATE, 1, 1.6);
                    shake(1);
                    room.light(at(0, 4, 4), 15);
                }
                if (k > BEAT && k % 14 == 0) sound(Sound.ENTITY_CHICKEN_STEP, 1, 0.8);
            };
        }

        // ------------------------------------------------------------------ the epic ones

        /** Halo: a wheel of light goes up like a sun, and then it is so small that it fits over their head. */
        private Scene halo() {
            int many = 12;
            Twin[] ray = new Twin[many];
            for (int i = 0; i < many; i++) ray[i] = thing(Thing.LANCE, 0, -4, 9, 3.6, FRONT).bright(1);
            Pane ring = pane(Pic.RING, 0, own, 255, 0, 6.4, 9.2, 0.02, 0), inner = pane(Pic.HALO, 0, other, 230, 0, 6.4, 9.1, 0.02, 0);
            List<TextDisplay> crown = new ArrayList<>();
            return k -> {
                if (k == -18) sound(Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1, 0.6);
                if (k == 2) sound(Sound.BLOCK_BEACON_ACTIVATE, 1, 0.8);
                double u = go(k, 0, 28), r = 5.4 * u, up = mix(-3, 6.6, u);
                for (int i = 0; i < many; i++) {
                    double w = i * TAU / many + k * 0.035;
                    ray[i].to(Math.cos(w) * r, up + Math.sin(w) * r, 9, 3).turn(along(new Vector(Math.cos(w), Math.sin(w), 0)), 3);
                }
                if (k >= 0 && k % 2 == 0) {
                    ring.shape(r * 1.7 + 0.02, r * 1.7 + 0.02, -k * 0.02, 2).to(0, up, 9.2, 3);
                    inner.shape(r * 1.1 + 0.02, r * 1.1 + 0.02, k * 0.02, 2).to(0, up, 9.1, 3);
                }
                if (k >= 0 && k <= 28) room.light(at(0, 5, 6), (int) (13 * u));
                // the small one comes down on them
                if (k == BEAT - 9) for (int i = 0; i < 2; i++) crown.addAll(a.keep(d().carpet(at(0, 8 - 0.05 * i, 0), i == 0 ? Pic.RING : Pic.HALO, i == 0 ? other : own, 255, 0, i == 0 ? 1.25f : 0.85f, 4, 0)));
                if (k > BEAT - 9) for (TextDisplay x : crown) {
                    Location l = at(0, mix(8, 2.16, go(k, BEAT - 8, BEAT)) + 0.05 * Math.sin(k * 0.12), 0);
                    x.setTeleportDuration(2);
                    x.teleport(l);
                }
                if (k == BEAT) {
                    sound(Sound.BLOCK_BELL_RESONATE, 1, 1.2);
                    sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1.4);
                    sound(Sound.BLOCK_BEACON_POWER_SELECT, 1, 1);
                    d().flash(at(0, 2.3, 0), other, 2f, 6);
                    shake(0.9);
                    room.light(at(0, 4, 0), 15);
                    ripple(0, 0, 1, 16, own, 18);
                }
            };
        }

        /** Six Wings: a light in the dark, and around it six wings open, one pair after the other. */
        private Scene angel() {
            double[] lean = {1.05, 0.12, -0.8}, size = {12, 13.4, 9.4};
            Twin[][] wing = new Twin[6][6];
            for (int i = 0; i < 6; i++) for (int j = 0; j < 6; j++) wing[i][j] = thing(Thing.FEATHER, 0, -4, 9, size[i / 2] * (1 - 0.09 * j), FRONT).bright(1);
            Pane sun = pane(Pic.DISC, 0, Color.WHITE, 255, 0, 6, 8.6, 0.02, 0), rim = pane(Pic.RING, 0, own, 255, 0, 6, 8.5, 0.02, 0);
            Twin eye = stand(Thing.LANCE, 0, -12, 8.4, 6.4, 0).bright(1).turn(along(new Vector(0, -1, 0)), 0);
            return k -> {
                if (k == -20 || k == -8) sound(Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1, 0.5);
                if (k == 0) {
                    sun.shape(3.2, 3.2, 0, 8);
                    rim.shape(5, 5, 0, 12);
                    sound(Sound.BLOCK_BEACON_ACTIVATE, 1, 0.7);
                }
                double hover = 0.25 * Math.sin(k * 0.09);
                if (k >= 0) eye.to(0, 5.2 + hover, 8.3, k == 0 ? 0 : 3);
                sun.to(0, 6.6 + hover, 8.6, 3);
                rim.to(0, 6.6 + hover, 8.5, 3);
                for (int i = 0; i < 6; i++) {
                    int pair = i / 2, side = i % 2 == 0 ? -1 : 1, from = 6 + pair * 9;
                    if (k == from && side > 0) {
                        sound(Sound.ENTITY_ENDER_DRAGON_FLAP, 1, 0.7 + pair * 0.15);
                        sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 0.8 + pair * 0.25);
                        room.light(at(0, 5, 5), 7 + pair * 3);
                    }
                    double open = burst(k, from, from + 14), flap = 0.1 * Math.sin(k * 0.16 + pair) * open;
                    for (int j = 0; j < 6; j++) {
                        double w = mix(-1.5, lean[pair], open) + flap - j * 0.17 * open, half = wing[i][j].own.size() / 2;
                        Vector dir = new Vector(side * Math.cos(w), Math.sin(w), 0);
                        wing[i][j].to(at(0, 6.4 + hover, 8.8 + j * 0.06 + pair * 0.1).add(dir.clone().multiply(0.7 + half * open)), 3).turn(along(dir), 3);
                    }
                }
                if (k == BEAT) {
                    sound(Sound.BLOCK_BEACON_POWER_SELECT, 1, 0.6);
                    sound(Sound.BLOCK_BELL_RESONATE, 1, 0.7);
                    sound(Sound.ITEM_TRIDENT_THUNDER, 0.8, 1.2);
                    sun.shape(5, 5, 0, 3);
                    d().flash(at(0, 6.6, 7), Color.WHITE, 6f, 7);
                    shake(1.4);
                    room.light(at(0, 5, 5), 15);
                    ripple(0, 8, 2, 24, own, 20);
                }
                if (k > 20 && k % 3 == 0) dust(Particle.END_ROD, 0, 7, 8, 2, 5, 3, 0.01);
            };
        }

        /** Satellite: stones come out of the dark, roll up into a planet, and moons begin to go around it. */
        private Scene planet() {
            Twin big = thing(Thing.BOULDER, 0, 6, 9, 0.02, FRONT).bright(0.6);
            int many = 14;
            Twin[] stone = new Twin[many];
            for (int i = 0; i < many; i++) stone[i] = thing(Thing.BOULDER, 0, -5, 9, i < 3 ? 2.6 - 0.4 * i : 0.9 + 0.16 * (i % 4), yaw(i)).bright(0.8);
            return k -> {
                if (k == -16) sound(Sound.BLOCK_BEACON_AMBIENT, 1, 0.5);
                double grown = go(k, 8, 32), near = go(k, 0, 30);
                big.to(0, 5.8 + 0.2 * Math.sin(k * 0.08), 9, 3).turn(yaw(k * 0.03).rotateX(0.3f), 3).size(0.02 + 10.5 * grown, 2).bright(0.6 + 0.4 * grown);
                for (int i = 0; i < many; i++) {
                    double w = i * 2.4 + k * (0.05 + 0.1 * near) * (i < 3 ? 0.7 : 1), r = mix(16, i < 3 ? 9 - i * 0.8 : 6.8 + 0.3 * (i % 5), near), tilt = i < 3 ? 0.5 - i * 0.45 : 0.22;
                    stone[i].to(Math.cos(w) * r, k < 0 ? -5 : 5.8 + Math.cos(w) * r * tilt, 9 + Math.sin(w) * r * 0.75, 3).turn(yaw(w * 2).rotateX((float) w), 3);
                }
                if (k > 6 && k < 32 && k % 4 == 0) {
                    sound(Sound.BLOCK_STONE_PLACE, 1, 0.5);
                    shake(0.3);
                }
                high = 0.5 * go(k, BEAT - 8, BEAT + 2) * (1 - go(k, COMES - 8, COMES - 1));
                if (k == BEAT) {
                    sound(Sound.BLOCK_END_PORTAL_FRAME_FILL, 1, 0.5);
                    sound(Sound.ENTITY_WARDEN_SONIC_BOOM, 0.7, 0.5);
                    shake(1.6);
                    room.light(at(0, 4, 4), 15);
                    for (int i = 0; i < 3; i++) ripple(0, 8, 2 + i * 2, 18 + i * 3, i == 1 ? other : own, 16 + i * 3);
                }
            };
        }

        /** Fall Up: water drops rise, slabs of stone rise, they rise themselves. And something very heavy falls up out of the water. */
        private Scene fallUp() {
            Twin load = thing(Thing.WEIGHT, 0, -11, 7.4, 9.4, new Quaternionf().rotationZ((float) Math.PI).rotateY(0.5f)).bright(0.8);
            double[] side = {-5.4, 5, -3.2, 3.6, -7, 7.2}, far = {6, 6.6, 10, 10.6, 9, 8.6};
            Twin[] slab = new Twin[6];
            for (int i = 0; i < 6; i++) slab[i] = thing(Thing.SLAB, side[i], -4, far[i], 3 + i % 3, yaw(i)).bright(0.9);
            return k -> {
                if (k == -14) sound(Sound.BLOCK_PORTAL_AMBIENT, 1, 0.5);
                if (k >= -4 && k % 2 == 0) bits.add(new Bit(k % 4 == 0 ? Material.LIGHT_BLUE_CONCRETE : Material.WHITE_CONCRETE, at(some(5), -0.2, 4 + some(5)), 0.1 + rnd().nextDouble(0.14), new Vector(0, 0.5 + rnd().nextDouble(0.4), 0)) );
                for (int i = 0; i < 6; i++) {
                    int from = 4 + i * 4;
                    double u = go(k, from, from + 26);
                    slab[i].to(side[i], mix(-4, 4 + i * 1.4, u) + 0.3 * Math.sin(k * 0.09 + i), far[i], 3).turn(yaw(i + k * 0.02).rotateX((float) (0.5 * u + 0.1 * Math.sin(k * 0.07 + i))).rotateZ((float) (0.4 * u)), 3);
                    if (k == from + 4) {
                        splash(side[i], far[i], 2.4);
                        sound(Sound.BLOCK_STONE_BREAK, 1, 0.5);
                    }
                }
                high = 0.9 * go(k, 14, BEAT) * (1 - go(k, COMES - 8, COMES - 1));
                load.to(0, mix(-11, 5.6, burst(k, BEAT - 5, BEAT + 3)) + 0.15 * Math.sin(k * 0.08), 7.4, 2);
                if (k == BEAT - 3) splash(0, 7.4, 8);
                if (k == BEAT) {
                    slam(2.2);
                    sound(Sound.BLOCK_ANVIL_LAND, 1, 0.5);
                    sound(Sound.BLOCK_PORTAL_TRAVEL, 0.3, 1.6);
                    room.light(at(0, 3, 4), 15);
                    ripple(0, 7.4, 2, 22, own, 18);
                }
            };
        }

        /** Slammed Shut: a book as big as a gate opens before them, pages fly out of it, and it slams shut. */
        private Scene book() {
            double size = 9.4;
            Twin[] half = {thing(Thing.BOOK, 0, 16, 7.4, size, FRONT).bright(0.6), thing(Thing.BOOK, 0, 16, 7.4, size, FRONT).bright(0.6)};
            Twin[] page = new Twin[9];
            for (int i = 0; i < page.length; i++) page[i] = thing(Thing.PAGE, 0, -4, 7, 1.7, FRONT).bright(1);
            Pane glow = pane(own, 150, 0, 5, 7.9, 0.02, 0.02, 0);
            return k -> {
                if (k == -16 || k == -6) sound(Sound.ITEM_BOOK_PAGE_TURN, 1, 0.5);
                double up = mix(16, 5.4, go(k, 0, 18)) + 0.15 * Math.sin(k * 0.08), open = go(k, 12, 28), slam = fall(k, BEAT - 4, BEAT) * (1 - go(k, BEAT + 12, BEAT + 26));
                double shut = mix(mix(1.45, 0.16, open), 1.5, slam);
                for (int i = 0; i < 2; i++) half[i].to(0, up, 7.4, 3).turn(facing(yaw(i * Math.PI).rotateZ((float) shut)), 2).bright(0.6 + 0.4 * go(k, 4, 18));
                if (k == 14) {
                    sound(Sound.ITEM_BOOK_PAGE_TURN, 1, 0.5);
                    sound(Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1, 0.6);
                }
                glow.to(0, up, 7.9, 3).shape(0.02 + 7 * open * (1 - slam), 0.02 + 7 * open, 0, 2);
                if (k >= 14 && k < BEAT - 3) room.light(at(0, 5, 5), 12);
                for (int i = 0; i < page.length; i++) {
                    double u = Math.max(0, (k - 16 - i * 2) / 20.0), w = i * 2.4 + u * 3, r = 1 + 5.4 * Math.min(1.3, u);
                    page[i].to(Math.cos(w) * r, u <= 0 ? -4 : 5 + 3.2 * Math.sin(w * 0.7 + i) * Math.min(1, u), 7 - 2.4 * Math.min(1, u) + Math.sin(w), 3).turn(yaw(w).rotateX((float) (k * 0.1 + i)), 3);
                    if (k == 16 + i * 2) sound(Sound.ITEM_BOOK_PAGE_TURN, 1, 0.8 + i * 0.08);
                }
                if (k == BEAT) {
                    slam(2.4);
                    sound(Sound.BLOCK_CHEST_CLOSE, 1, 0.5);
                    sound(Sound.ITEM_BOOK_PUT, 1, 0.5);
                    dust(Particle.CLOUD, 0, 5, 6, 40, 1, 3, 0.25);
                    room.light(at(0, 5, 5), 9);
                    ripple(0, 7, 2, 18, own, 14);
                }
            };
        }

        /** The Last Word: a quill as tall as a tower writes a sign of light into the dark. */
        private Scene quill() {
            int points = 7;
            Location[] dot = new Location[points + 1];
            for (int i = 0; i <= points; i++) {
                double w = Math.PI / 2 + i * 3 * TAU / points;
                dot[i] = at(Math.cos(w) * 5, 6 + Math.sin(w) * 5, 9.4);
            }
            Line[] stroke = new Line[points];
            for (int i = 0; i < points; i++) stroke[i] = new Line(i % 2 == 0 ? own : other, 255);
            Twin quill = stand(Thing.QUILL, 0, 20, 9, 10, 0).bright(1);
            Pane sign = pane(Pic.FRAME, 0, own, 255, 0, 6, 9.8, 0.02, 0);
            return k -> {
                if (k == -14) sound(Sound.ITEM_BOOK_PAGE_TURN, 0.8, 0.6);
                int from = 4, each = 5;
                double at = Math.max(0, Math.min(points, (k - from) / (double) each));
                int n = Math.min(points - 1, (int) at);
                double u = at - n;
                Location tip = dot[n].clone().add(dot[n + 1].toVector().subtract(dot[n].toVector()).multiply(u));
                double off = go(k, BEAT, BEAT + 8);
                quill.to(tip.clone().add(off * 6.4, off * -1.4, 0.4), 2).turn(new Quaternionf().rotationZ((float) (-0.5 + 0.1 * Math.sin(k * 0.9) * (1 - off))), 2);
                for (int i = 0; i < points; i++) {
                    if (at > i && at < i + 1.3) stroke[i].between(dot[i], i < n ? dot[i + 1] : tip, 0.24, 1);
                    if (k == from + i * each) {
                        sound(Sound.ITEM_BOOK_PAGE_TURN, 1, 0.6 + i * 0.1);
                        sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 0.6 + i * 0.12);
                        shake(0.25);
                        room.light(at(0, 5, 6), 6 + i);
                    }
                }
                if (k == BEAT) {
                    sign.shape(13.6, 13.6, 0, 3);
                    sound(Sound.BLOCK_END_PORTAL_SPAWN, 0.8, 1.2);
                    sound(Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1, 0.5);
                    sound(Sound.ITEM_TRIDENT_THUNDER, 1, 0.8);
                    d().flash(at(0, 6, 8), other, 7f, 7);
                    shake(2);
                    room.light(at(0, 5, 5), 15);
                    ripple(0, 9, 2, 24, own, 18);
                }
                if (k > BEAT + 3 && k % 10 == 0) sign.shape(13.6, 13.6, (k - BEAT) * 0.03, 10);
            };
        }

        /** Stolen Voice: a mouth in the dark. It opens wider and wider, and what comes out of it is a scream. */
        private Scene mouth() {
            Twin mouth = thing(Thing.MOUTH, 0, 4.6, 13, 2.4, FRONT).bright(0.1);
            Pane[] cry = new Pane[5];
            for (int i = 0; i < cry.length; i++) cry[i] = pane(Pic.WAVE, 0, i % 2 == 0 ? own : other, 220, 0, -9, 6, 0.02, i);
            return k -> {
                if (k == -20 || k == -12 || k == -4) sound(Sound.ENTITY_VEX_AMBIENT, 0.5, 0.5 + (k + 20) * 0.02);
                double u = go(k, 2, BEAT - 4), scream = k >= BEAT && k < BEAT + 20 ? 1 : 0;
                mouth.to(some(0.1) * scream, 4.8, mix(13, 7.6, u) + some(0.1) * scream, 2).bright(0.1 + 0.9 * go(k, 6, 28))
                        .stretch(mix(3, 15, u) + scream * some(0.5), mix(0.6, 10, u * u) + 7 * go(k, BEAT - 2, BEAT + 1) * (1 - 0.5 * go(k, BEAT + 20, BEAT + 26)) + scream * some(0.8), 10, 2);
                if (k == 8 || k == 18 || k == 26) sound(Sound.ENTITY_WARDEN_SNIFF, 1, 0.5);
                if (k == BEAT) {
                    sound(Sound.ENTITY_WARDEN_ROAR, 1, 0.8);
                    sound(Sound.ENTITY_GHAST_SCREAM, 1, 0.5);
                    sound(Sound.ENTITY_ENDERMAN_SCREAM, 1, 0.5);
                    room.light(at(0, 4, 4), 14);
                }
                if (k >= BEAT && k < BEAT + 20) {
                    shake(1.7);
                    back = 0.3 * go(k, BEAT, BEAT + 12);
                    int i = (k - BEAT) / 4;
                    if ((k - BEAT) % 4 == 0) {
                        cry[i].to(0, 4.8, 6, 1).shape(1, 1, i, 1);
                        ripple(0, 6, 1, 18, i % 2 == 0 ? own : other, 12);
                    } else if ((k - BEAT) % 4 == 2) cry[i].to(0, 3.4, -4, 7).shape(17, 17, i + 0.6, 7);
                }
                if (k == BEAT + 28) for (Pane x : cry) x.gone();
            };
        }

        /** Crescendo: a drum in the dark, and with every beat columns of light jump up, higher each time. */
        private Scene concert() {
            int many = 15;
            Pane[] bar = new Pane[many], cap = new Pane[many];
            for (int i = 0; i < many; i++) {
                double w = (i - 7) * 0.145;
                bar[i] = pane(i % 2 == 0 ? own : Color.fromRGB(0x0D6E70), 255, Math.sin(w) * 13, 0, Math.cos(w) * 13 - 1.4, 1.35, 0.02, 0);
                cap[i] = pane(other, 255, Math.sin(w) * 13, 0, Math.cos(w) * 13 - 1.45, 1.35, 0.02, 0);
            }
            Twin note = thing(Thing.NOTE, 0, 6, 9, 0.02, FRONT).bright(1);
            int[] beat = {-20, -10, 0, 8, 16, 22, 28, 32, 36, BEAT, BEAT + 8, BEAT + 16, BEAT + 24, BEAT + 32, BEAT + 40, BEAT + 48, BEAT + 56, BEAT + 64, BEAT + 72, BEAT + 80, BEAT + 88};
            float[] tune = {0.6f, 0.6f, 0.71f, 0.9f, 0.8f, 1.07f, 0.9f, 1.2f, 1.42f};
            return k -> {
                int last = -99, n = 0;
                for (int i = 0; i < beat.length; i++) if (k >= beat[i]) {
                    last = beat[i];
                    n = i;
                }
                int since = k - last;
                double hard = Math.min(1, Math.max(0, (n - 1) / 8.0)), jump = Math.exp(-since * 0.2);
                if (since == 0) {
                    sound(Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 1, 0.6);
                    sound(Sound.BLOCK_NOTE_BLOCK_BASS, 0.4 + 0.6 * hard, tune[n % tune.length]);
                    if (n > 3) sound(Sound.BLOCK_NOTE_BLOCK_PLING, 0.3 + 0.7 * hard, tune[(n + 4) % tune.length]);
                    if (n > 5) sound(Sound.BLOCK_NOTE_BLOCK_SNARE, 0.8, 1);
                    if (n > 1) ripple(0, 10, 1, 6 + 16 * hard, n % 2 == 0 ? own : other, 12);
                    if (n > 2) shake(0.3 + hard * 0.9);
                    if (n > 1) room.light(at(0, 4, 7), (int) (5 + 10 * hard));
                }
                if (since == 1 || since == 4 || since == 7) {
                    for (int i = 0; i < many; i++) {
                        double tall = n < 2 ? 0.02 : (0.5 + (2 + 9.4 * hard) * jump * (0.35 + 0.65 * Math.abs(Math.sin(i * 1.7 + n * 2.3)))) * (1 - 0.022 * Math.abs(i - 7)), w = (i - 7) * 0.145;
                        bar[i].shape(1.35, tall, 0, 3).to(Math.sin(w) * 13, tall / 2, Math.cos(w) * 13 - 1.4, 3);
                        cap[i].shape(1.35, n < 2 ? 0.02 : 0.3, 0, 3).to(Math.sin(w) * 13, tall + 0.35, Math.cos(w) * 13 - 1.45, 3);
                    }
                }
                if (k >= 20) note.size((8 * go(k, 20, BEAT)) * (1 + 0.22 * jump) + 0.02, 2).to(0, 6.6 + 0.3 * Math.sin(k * 0.1), 8.4, 3).turn(yaw(0.35 * Math.sin(k * 0.07)).rotateZ((float) (0.12 * Math.sin(k * 0.39))), 3);
                if (k == BEAT) {
                    sound(Sound.BLOCK_BELL_USE, 1, 0.7);
                    sound(Sound.ITEM_TRIDENT_THUNDER, 1, 0.8);
                    sound(Sound.ENTITY_GENERIC_EXPLODE, 0.6, 0.8);
                    shake(2);
                }
            };
        }

        /** Shrinking Brew: a bottle stands there. They look at it, and it grows, and grows... or do they shrink? */
        private Scene brew() {
            Twin bottle = stand(Thing.BREW, 0, 14, 2.6, 1.9, 0.4).bright(1);
            view = k -> {
                // (the camera shrinks with them: it is as far away as they are tall)
                double s = mix(1, 0.24, go(k, 14, BEAT - 4)), u = go(k, 0, 12);
                look(mix(1.3, 1, u) * s, mix(1.55, 1.25, u) * s + 0.05, mix(-2.1, -1.8, u) * s, 0, mix(1.1, 1.25 - 0.2 * s, go(k, 14, BEAT)), 2.6);
            };
            return k -> {
                boolean again = k >= COMES;
                if (k < 14) bottle.to(0, mix(14, 0, fall(k, -2, 6)), 2.6, 2);
                if (k == 6) {
                    sound(Sound.BLOCK_GLASS_PLACE, 1, 0.6);
                    splash(0, 2.6, 1.4);
                }
                if (k == 13) {
                    sound(Sound.ENTITY_GENERIC_DRINK, 1, 1);
                    sound(Sound.BLOCK_BREWING_STAND_BREW, 1, 0.7);
                }
                double s = again ? 1 : mix(1, 0.24, go(k, 14, BEAT - 4));
                if (k >= 14 && k <= COMES) hero.size(s);
                // (and when they are as big as ever for the rest of the film, everything else is that much bigger)
                if (k == COMES) bottle.size(9.4, 0).to(0.6, -0.1, 8.4, 0);
                if (k >= 14 && k < BEAT - 4 && k % 4 == 0) {
                    sound(Sound.ENTITY_PUFFER_FISH_BLOW_OUT, 1, 0.8 + (k - 14) * 0.05);
                    ripple(0, 0, 0.4, 3 * s, own, 8);
                }
                if (k > 6 && k % 3 == 0) {
                    if (again) dust(Particle.WITCH, 0.6, 9.6, 8.4, 5, 0.6, 0.4, 0.02);
                    else dust(Particle.WITCH, 0, 2, 2.6, 2, 0.15, 0.1, 0.02);
                }
                if (k == BEAT) {
                    sound(Sound.ENTITY_WITCH_CELEBRATE, 1, 1.2);
                    sound(Sound.ENTITY_PLAYER_LEVELUP, 0.6, 1.9);
                    shake(0.6);
                    room.light(at(0, 3, 2), 15);
                }
            };
        }

        /** Midas Touch: the water turns into gold, and somebody made of gold stands there. */
        private Scene goldMan() {
            Twin man = stand(Thing.GOLD_MAN, 0, -0.1, 8, 14, 0.12).bright(0);
            return k -> {
                if (k == -14) sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.8, 0.8);
                if (k >= 2 && k < 46) {
                    floor(Material.GOLD_BLOCK, 0, 8, (k - 2) * 0.5);
                    if (k % 4 == 0) sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.9, 0.6 + k * 0.025);
                    if (k % 6 == 0) sound(Sound.BLOCK_METAL_PLACE, 1, 0.7);
                }
                man.bright(go(k, 8, BEAT - 4));
                if (k >= 0) room.light(at(0, 3, 4), (int) (4 + 11 * go(k, 4, BEAT)));
                if (k == BEAT) {
                    sound(Sound.BLOCK_BEACON_POWER_SELECT, 1, 1.2);
                    sound(Sound.BLOCK_BELL_RESONATE, 1, 1);
                    sound(Sound.ENTITY_PLAYER_LEVELUP, 0.7, 0.6);
                    d().flash(at(0, 8, 6), Color.fromRGB(0xFFF1A8), 6f, 7);
                    shake(1.4);
                }
                if (k >= BEAT && k < BEAT + 60 && k % 3 == 0) {
                    Bit x = new Bit(Material.GOLD_BLOCK, at(some(7), 13, 6 + some(4)), 0.2 + rnd().nextDouble(0.16), new Vector(0, -0.1, 0));
                    x.x.setBrightness(new Display.Brightness(15, 0));
                    bits.add(x);
                    if (k % 9 == 0) sound(Sound.BLOCK_CHAIN_PLACE, 0.6, 1.6);
                }
                man.turn(yaw(0.12 + 0.04 * Math.sin(k * 0.05)), 3);
            };
        }

        /** Bad Thought: it is very small at first. It sits over their own head. */
        private Scene thought() {
            Twin it = thing(Thing.THOUGHT, 0, 2.5, 0.3, 0.02, FRONT).bright(0.8);
            Pane[] bubble = {pane(Pic.DISC, 0, own, 255, 0.3, 2.1, 0.35, 0.01, 0), pane(Pic.DISC, 0, own, 255, 0.45, 2.35, 0.35, 0.01, 0)};
            return k -> {
                if (k == -16) sound(Sound.ENTITY_CHICKEN_EGG, 1, 0.5);
                if (k == 2) for (Pane x : bubble) x.shape(0.16, 0.16, 0, 3);
                if (k == 18) for (Pane x : bubble) x.gone();
                double u = go(k, 12, BEAT - 4), size = 0.02 + 0.7 * go(k, 3, 8) + 11 * u * u;
                it.size(size + (k > 8 ? 0.05 * size * Math.sin(k * 0.6) : 0), 2).to(mix(0.65, 0, u) + 0.2 * Math.sin(k * 0.11), mix(2.75, 5.8, u), mix(0.35, 8, u), 3).turn(yaw(mix(2.4, 0.1 * Math.sin(k * 0.06), go(k, 14, BEAT - 8))).rotateX((float) (0.18 * go(k, BEAT, BEAT + 4))), 3)
                        .bright(0.8 + 0.2 * u);
                if (k >= 6 && k < BEAT && k % 8 == 0) {
                    sound(Sound.ENTITY_PUFFER_FISH_BLOW_UP, 1, 1.3 - k * 0.02);
                    sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1, 1);
                    shake(0.1 + k * 0.014);
                }
                if (k == BEAT) {
                    sound(Sound.ENTITY_WITCH_CELEBRATE, 1, 0.5);
                    sound(Sound.ENTITY_RAVAGER_ROAR, 0.8, 0.8);
                    shake(2);
                    room.light(at(0, 4, 4), 14);
                    ripple(0, 7, 2, 22, own, 18);
                    ripple(0, 7, 1, 16, other, 14);
                }
            };
        }

        /** Poltergeist: a chair in the light. It moves. Then everything flies, and in the middle of it two eyes open. */
        private Scene poltergeist() {
            Thing[] what = {Thing.CHAIR, Thing.TABLE, Thing.WARDROBE, Thing.CHAIR, Thing.TABLE, Thing.CHAIR, Thing.WARDROBE, Thing.CHAIR};
            double[] size = {3.2, 5.4, 6.8, 4.6, 5.6, 4.2, 7, 4.8};
            Twin[] all = new Twin[what.length];
            for (int i = 0; i < all.length; i++) all[i] = i == 0 ? stand(what[0], 0, -0.1, 5.4, 3.2, 0.5).bright(0.8) : thing(what[i], 0, -5, 9, size[i], yaw(i)).bright(0.9);
            Eyes eyes = new Eyes(other, 0, 6.2, 9, 3.6, 2, 1.1, -0.3);
            return k -> {
                if (k == -10) sound(Sound.BLOCK_WOODEN_DOOR_OPEN, 0.8, 0.5);
                if (k == 6 || k == 13) {
                    sound(Sound.BLOCK_WOOD_HIT, 1, 0.6);
                    all[0].turn(yaw(k == 6 ? 0.1 : 0.9), 2);
                    shake(0.3);
                }
                if (k < 17) return;
                double fast = k < BEAT ? (k - 17) * (k - 17) * 0.007 : 3.7 + (k - BEAT) * 0.022, near = go(k, BEAT - 3, BEAT + 1);
                for (int i = 0; i < all.length; i++) {
                    double u = go(k, 17 + i, 28 + i), w = i * TAU / all.length + fast + 1.6, r = 8 - 0.8 * near;
                    Location l = at(Math.cos(w) * r * u, i == 0 ? mix(1.4, 6 + Math.sin(w) * 3.6, u) : mix(-5, 6 + Math.sin(w + 0.4) * 4.2, u), 9 + Math.sin(w * 1.3 + i) * 1.6 * u - near);
                    all[i].to(l, 2);
                    // (from one moment to the next all of it hangs still, and looks at them)
                    if (k < BEAT) all[i].turn(yaw(k * 0.2 + i).rotateX((float) (k * 0.13 + i)), 2);
                    else all[i].turn(yaw(0.12 * Math.sin(k * 0.8 + i) - Math.cos(w) * 0.4).rotateX((float) (0.35 + 0.04 * Math.sin(k * 0.9 + i))), k == BEAT ? 4 : 2);
                }
                if (k % 6 == 0 && k < BEAT) {
                    sound(Sound.ENTITY_PLAYER_ATTACK_SWEEP, 0.8, 0.5);
                    sound(Sound.BLOCK_WOODEN_TRAPDOOR_OPEN, 0.7, 0.6);
                }
                if (k == BEAT) {
                    eyes.open(1, 2);
                    sound(Sound.ENTITY_ILLUSIONER_PREPARE_BLINDNESS, 1, 0.5);
                    sound(Sound.ENTITY_VEX_CHARGE, 1, 0.5);
                    sound(Sound.BLOCK_WOODEN_DOOR_CLOSE, 1, 0.5);
                    shake(1.8);
                    room.light(at(0, 4, 4.4), 14);
                }
                if (k == BEAT + 30) eyes.open(0, 2);
                if (k == BEAT + 33) eyes.open(1, 2);
            };
        }

        /** Heavy Heart: scales as tall as a temple. On one side a feather, on the other side a heart. */
        private Scene scales() {
            Twin scales = stand(Thing.SCALES, 0.9, -13, 7.8, 13.6, 0).bright(0.4);
            Pane sun = pane(Pic.DISC, 0, Color.fromRGB(0xF4C83E), 255, 1.4, 8, 14, 0.02, 0);
            return k -> {
                if (k == -16 || k == -4) sound(Sound.BLOCK_SAND_BREAK, 1, 0.5);
                if (k >= 0 && k <= 30) floor(Material.SAND, 0, 8, k * 0.5);
                if (k == 2) sun.shape(14, 14, 0, 26);
                scales.to(0.9, mix(-13.6, 0, burst(k, 2, 24)), 7.8, 3).bright(0.4 + 0.6 * go(k, 10, 30));
                if (k >= 2 && k < 24 && k % 4 == 0) {
                    sound(Sound.ENTITY_WARDEN_DIG, 0.8, 0.5);
                    shake(0.4);
                    bits(Material.SANDSTONE, 0, 0.4, 6.4, 3, 0.25, 0.2);
                }
                double swing = k < BEAT ? 0.12 * Math.sin((k - 20) * 0.32) * go(k, 20, 26) : 0.26 * go(k, BEAT - 1, BEAT + 2) + 0.05 * Math.exp(-(k - BEAT) * 0.07) * Math.sin((k - BEAT) * 0.7);
                scales.turn(new Quaternionf().rotationZ((float) swing), 2);
                if (k >= 24 && k < BEAT && k % 8 == 0) sound(Sound.BLOCK_CHAIN_STEP, 1, 0.6);
                if (k == BEAT) {
                    slam(1.6);
                    sound(Sound.BLOCK_BELL_USE, 1, 0.5);
                    sound(Sound.BLOCK_BELL_RESONATE, 1, 0.6);
                    sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1, 0.5);
                    room.light(at(0, 4, 4), 15);
                    ripple(0, 5, 2, 16, own, 16);
                }
                if (k > BEAT && (k - BEAT) % 14 == 0) sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1, 0.7);
            };
        }

        /** The Pyramid: stone upon stone, each of them as big as a house, and then the golden top. */
        private Scene pyramid() {
            int layers = 5;
            Twin[] layer = new Twin[layers];
            double[] wide = {15, 12.2, 9.4, 6.6, 4};
            for (int i = 0; i < layers; i++) layer[i] = stand(Thing.SANDSTONE, 0, 30, 11.4, wide[i], 0).stretch(wide[i], 2, wide[i] * 0.8, 0).bright(0.8);
            Twin top = stand(Thing.CAPSTONE, 0, 34, 11.4, 4.2, 0).bright(1);
            Pane eye = pane(Pic.EYE, 0, other, 255, 0, 12.4, 9.4, 0.02, 0);
            return k -> {
                if (k == -14) sound(Sound.BLOCK_SAND_FALL, 1, 0.5);
                if (k >= 0 && k <= 34) floor(Material.SAND, 0, 11.4, k * 0.62);
                for (int i = 0; i < layers; i++) {
                    int lands = 8 + i * 6;
                    if (k <= lands) layer[i].to(0, mix(30, i * 1.98 - 0.1, fall(k, lands - 8, lands)), 11.4, 2);
                    if (k == lands) {
                        slam(0.8 + i * 0.12);
                        dust(Particle.CLOUD, 0, i * 2 + 0.3, 11.4 - wide[i] * 0.42, 10, wide[i] * 0.3, 0.1, 0.05);
                        room.light(at(0, 4, 5), 8 + i);
                    }
                }
                if (k <= BEAT) top.to(0, mix(34, 9.8, fall(k, BEAT - 9, BEAT)), 11.4, 2);
                if (k == BEAT) {
                    slam(2.4);
                    sound(Sound.BLOCK_BEACON_ACTIVATE, 1, 0.7);
                    sound(Sound.BLOCK_BELL_RESONATE, 1, 0.8);
                    eye.shape(5.4, 5.4, 0, 8);
                    d().flash(at(0, 12, 9), Color.fromRGB(0xFFF1A8), 6f, 7);
                    room.light(at(0, 4, 4.4), 15);
                    ripple(0, 5, 2, 18, own, 16);
                }
            };
        }

        // ------------------------------------------------------------------ the legendary ones

        /** Cut and Paste: a dotted line around them. Scissors as big as a door come along it. And then there are two of them. */
        private Scene scissors() {
            Twin one = thing(Thing.SCISSOR, 9, 4.4, 4.6, 9, FRONT).bright(0), two = thing(Thing.SCISSOR, 9, 4.4, 4.6, 9, FRONT).bright(0);
            List<Pane> dots = new ArrayList<>();
            Hero[] copy = new Hero[2];
            return k -> {
                if (k >= 0 && k < 22) {
                    // (up on the left, over their head, down on the right)
                    double u = k / 22.0 * 3;
                    double x = u < 1 ? -1.1 : u < 2 ? -1.1 + 2.2 * (u - 1) : 1.1, y = u < 1 ? 2.5 * u : u < 2 ? 2.5 : 2.5 * (3 - u);
                    dots.add(pane(other, 255, x, y + 0.1, 0.5, 0.2, 0.09, u < 1 || u > 2 ? Math.PI / 2 : 0));
                    if (k % 2 == 0) sound(Sound.BLOCK_NOTE_BLOCK_BIT, 0.5, 1.6);
                }
                double u = go(k, 6, BEAT - 4), open = k < BEAT ? 0.1 + 0.42 * Math.abs(Math.sin(k * 0.5)) : 0.06 + 0.3 * go(k, BEAT + 8, BEAT + 20);
                double side = mix(12, 0.4, u), up = 5 + 0.3 * Math.sin(k * 0.1), far = mix(6, 6.4, u);
                Quaternionf way = axes(new Vector(-0.25, -1, 0.35), new Vector(1, 0, 0));
                one.to(side, up, far, 2).turn(new Quaternionf(way).rotateX((float) open), 2).bright(go(k, 0, 20));
                two.to(side, up, far, 2).turn(new Quaternionf(way).rotateX((float) -open).rotateZ((float) Math.PI), 2).bright(go(k, 0, 20));
                if (k > 6 && k < BEAT && k % 6 == 0) {
                    sound(Sound.ENTITY_SHEEP_SHEAR, 1, 0.5);
                    shake(0.4);
                }
                if (k == BEAT) {
                    for (Pane x : dots) x.gone();
                    sound(Sound.ENTITY_SHEEP_SHEAR, 1, 0.6);
                    sound(Sound.BLOCK_BEACON_DEACTIVATE, 1, 1.4);
                    sound(Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1, 0.8);
                    d().flash(at(0, 1.2, 0.4), other, 3f, 4);
                    shake(1.6);
                    room.light(at(0, 4, 3), 15);
                    copy[0] = new Hero(at(-1.7, -0.05, 0.9));
                    copy[1] = new Hero(at(1.9, -0.05, 1.3));
                }
                for (int i = 0; i < 2; i++) if (copy[i] != null) {
                    double out = burst(k, BEAT, BEAT + 5), dir = i == 0 ? -1 : 1;
                    boolean poster = k >= COMES + GIFT;
                    // (they do what the first one does)
                    copy[i].to(dir * (poster ? 1.5 : 1.7) * out, -0.05, poster ? 0.7 : 0.9 * out, poster ? Math.PI : 0, poster ? -4 : -26);
                }
            };
        }

        /** Format: a disk as big as a wall slides in, and a line of light looks for everything that has to go. */
        private Scene format() {
            Twin disk = thing(Thing.DISK, 20, 5.6, 8, 10.5, FRONT).bright(0.8);
            Pane grid = pane(Pic.GRID, 0, other, 70, 0, 7, 12, 0.02, 0), line = pane(other, 235, 0, 12, 6.6, 0.02, 0.22, 0), glow = pane(other, 60, 0, 12, 6.7, 0.02, 1.8, 0);
            Twin[] thing = new Twin[8];
            for (int i = 0; i < 8; i++) thing[i] = thing(i % 3 == 0 ? Thing.CHAIR : i % 3 == 1 ? Thing.BOULDER : Thing.TREE, (i - 3.5) * 2.9, 1.6 + 8 * Math.abs(Math.sin(i * 2.3)), 10 + i % 3, 2.2, yaw(i)).bright(0);
            return k -> {
                if (k == -14 || k == -10 || k == -6) sound(Sound.BLOCK_NOTE_BLOCK_BIT, 0.7, 0.8);
                if (k == 0) {
                    grid.shape(26, 26, 0, 10);
                    for (Twin x : thing) x.bright(0.35);
                }
                disk.to(mix(20, 0, go(k, 2, 18)), 5.8 + 0.15 * Math.sin(k * 0.1), 8, 3).turn(yaw(mix(-1.4, 0.35, go(k, 4, 22)) + 0.1 * Math.sin(k * 0.05)), 3);
                if (k == 18) {
                    sound(Sound.BLOCK_PISTON_CONTRACT, 1, 0.8);
                    shake(0.5);
                    room.light(at(0, 4, 5), 12);
                }
                // up and down
                double u = k < 20 ? 1 : 0.5 + 0.5 * Math.cos((k - 20) * 0.157), high = 0.4 + 11.6 * u;
                line.shape(k < 20 ? 0.02 : 24, 0.16, 0, 3).to(0, high, 6.6, 3);
                glow.shape(k < 20 ? 0.02 : 24, 1.4, 0, 3).to(0, high, 6.7, 3);
                if (k >= 20 && k < BEAT && k % 2 == 0) sound(Sound.BLOCK_NOTE_BLOCK_BIT, 0.5, 0.6 + 1.2 * u);
                for (int i = 0; i < 8; i++) if (k == 21 + i * 2) {
                    thing[i].gone(3);
                    Location l = thing[i].at;
                    for (int j = 0; j < 3; j++) bits.add(new Bit(j == 0 ? Material.WHITE_CONCRETE : Material.CYAN_CONCRETE, l.clone().add(some(0.6), some(0.6), 0), 0.3, new Vector(some(0.1), 0.1, some(0.1))));
                    sound(Sound.UI_BUTTON_CLICK, 0.6, 1.8);
                }
                if (k == BEAT || k == BEAT + 5 || k == BEAT + 10) {
                    sound(Sound.BLOCK_NOTE_BLOCK_BIT, 1, 0.5);
                    sound(Sound.BLOCK_BEACON_DEACTIVATE, 1, 1.2);
                    shake(1.2);
                    ripple(0, 7, 2, 20, k == BEAT + 5 ? Color.WHITE : other, 14);
                    room.light(at(0, 4, 5), k == BEAT + 5 ? 6 : 15);
                }
                if (k == BEAT + 14) room.light(at(0, 4, 5), 15);
            };
        }

        /** Egg of Rebirth: an egg in the dark. Something knocks. Then light comes through the cracks. */
        private Scene egg() {
            Twin egg = stand(Thing.EGG, 0, -0.1, 6.6, 8.6, 0.3).bright(0.15), bird = thing(Thing.PHOENIX, 0, -8, 7, 0.02, FRONT).bright(1);
            Pane[] crack = new Pane[7];
            for (int i = 0; i < 7; i++) crack[i] = pane(Color.fromRGB(0xFFF4B0), 255, -0.55 + i * 0.3 + 0.12 * Math.sin(i * 5), 3 + 1.1 * Math.sin(i * 2.3), 2.5, 0.01, 0.01, 0.6 * Math.sin(i * 3.1));
            int[] knock = {-20, -8, 4, 14, 22, 28, 33, 37};
            return k -> {
                for (int i = 0; i < knock.length; i++) if (k == knock[i]) {
                    sound(Sound.BLOCK_WOOD_HIT, 1, 0.5);
                    sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1, 0.8 + i * 0.08);
                    shake(0.2 + i * 0.12);
                    if (i > 1) {
                        crack[i - 2].shape(0.1, 0.8 + 0.25 * (i % 3), 0.6 * Math.sin((i - 2) * 3.1), 2);
                        sound(Sound.ENTITY_TURTLE_EGG_CRACK, 1, 0.6);
                        room.light(at(0, 3, 3), 4 + i);
                    }
                }
                int last = 99;
                for (int x : knock) if (k >= x) last = k - x;
                if (k < BEAT) egg.bright(0.15 + 0.12 * Math.max(0, 5 - last) + 0.5 * go(k, 6, BEAT)).turn(yaw(0.3).rotateZ((float) (0.09 * Math.exp(-last * 0.35) * Math.cos(last * 1.4))), 1);
                if (k == BEAT) {
                    egg.burst();
                    for (Pane x : crack) x.gone();
                    bits(Material.ORANGE_TERRACOTTA, 0, 3.6, 6, 16, 0.5, 0.42);
                    bits(Material.YELLOW_TERRACOTTA, 0, 3.6, 6, 8, 0.4, 0.4);
                    slam(2);
                    sound(Sound.ENTITY_TURTLE_EGG_HATCH, 1, 0.5);
                    sound(Sound.ENTITY_BLAZE_SHOOT, 1, 0.6);
                    sound(Sound.ENTITY_PHANTOM_FLAP, 1, 0.5);
                    d().flash(at(0, 4.4, 5.4), other, 8f, 8);
                    room.light(at(0, 3, 3), 15);
                    bird.size(13, 6);
                    for (int i = 0; i < 9; i++) grow(flame(Math.cos(i * TAU / 9) * 4, -0.1, 7 + Math.sin(i * TAU / 9) * 2.4, 0.3, i % 2 == 0 ? own : other), 2.6 + i % 3, 6);
                }
                if (k >= BEAT) bird.to(0, 2 + 3.8 * burst(k, BEAT, BEAT + 14) + 0.3 * Math.sin(k * 0.3), 7, 2).turn(yaw(0.1 * Math.sin(k * 0.06)).rotateX((float) (-0.45 + 0.13 * Math.sin(k * 0.3))), 2);
                if (k > BEAT && k % 2 == 0) dust(Particle.FLAME, 0, 5, 6.6, 5, 2.4, 1, 0.03);
            };
        }

        /** Burning Sky: the phoenix falls out of the sky like a star, and opens its wings just over the water. */
        private Scene phoenix() {
            Twin bird = thing(Thing.PHOENIX, 0, 30, 14, 18, along(new Vector(0, -1, 0.3))).bright(1);
            return k -> {
                if (k == -18) sound(Sound.ENTITY_PHANTOM_AMBIENT, 1, 0.5);
                if (k == 2) sound(Sound.ENTITY_PHANTOM_SWOOP, 1, 0.5);
                double u = fall(k, 4, 24), open = go(k, 22, 34);
                bird.to(0, k < 24 ? mix(30, 3, u) : 3 + 3.2 * go(k, 24, BEAT) + 0.35 * Math.sin(k * 0.3), k < 24 ? mix(15, 10, u) : mix(10, 7.8, go(k, 24, BEAT)), 2)
                        .turn(along(new Vector(0, -1 + open, 0.3 + 0.7 * open)).rotateX((float) (open * (-0.42 + 0.13 * Math.sin(k * 0.3)))), 2);
                if (k >= 2 && k < 26) dust(Particle.FLAME, 0, mix(30, 3, u) + 3, mix(15, 10, u), 14, 0.7, 1.4, 0.05);
                if (k == 24) {
                    slam(2);
                    splash(0, 10, 7);
                    sound(Sound.ENTITY_BLAZE_SHOOT, 1, 0.5);
                    room.light(at(0, 3, 6), 13);
                    for (int i = 0; i < 14; i++) {
                        double w = i * TAU / 14;
                        grow(flame(Math.cos(w) * 7, -0.1, 9 + Math.sin(w) * 4.4, 0.3, i % 2 == 0 ? own : other), 3 + 1.2 * (i % 3), 8);
                    }
                }
                if (k == BEAT) {
                    sound(Sound.ENTITY_ENDER_DRAGON_GROWL, 0.8, 1.5);
                    sound(Sound.ENTITY_PHANTOM_DEATH, 1, 0.5);
                    sound(Sound.ENTITY_BLAZE_DEATH, 1, 0.6);
                    shake(2);
                    d().flash(at(0, 6, 6), other, 8f, 7);
                    room.light(at(0, 4, 4), 15);
                    ripple(0, 8, 2, 24, own, 18);
                }
                if (k > 26 && k % 2 == 0) dust(Particle.FLAME, 0, 7, 7.4, 7, 4, 1.6, 0.03);
                if (k > 24 && k % 10 == 0) sound(Sound.ENTITY_PHANTOM_FLAP, 1, 0.6);
            };
        }

        /** Homecoming: feathers like knives fly in, one after the other, and stop in the air. Then all of them turn to them at once. */
        private Scene feathers() {
            int many = 13;
            Twin[] feather = new Twin[many];
            for (int i = 0; i < many; i++) feather[i] = thing(Thing.FEATHER, i % 2 == 0 ? -30 : 30, 8, 16, 7, FRONT).bright(0.8);
            return k -> {
                if (k == -14) sound(Sound.ENTITY_PLAYER_ATTACK_SWEEP, 0.7, 1.4);
                double turn = go(k, BEAT - 3, BEAT);
                for (int i = 0; i < many; i++) {
                    double w = Math.PI * (i + 0.5) / many, r = 6.6;
                    int come = 2 + i * 5 / 2;
                    double u = burst(k, come, come + 6);
                    Location goal = at(Math.cos(w) * (r + 1.4), 1.6 + Math.sin(w) * r, 8.2);
                    Vector out = new Vector(Math.cos(w), Math.sin(w), 0), in = way(goal, at(0, 1.4, 0)), now = out.clone().multiply(1 - turn).add(in.multiply(turn));
                    Location from = at(Math.cos(w) * 26, 1.6 + Math.sin(w) * 22, 12);
                    if (now.lengthSquared() < 0.01) now = out;
                    feather[i].to(from.clone().add(goal.toVector().subtract(from.toVector()).multiply(u)).add(turn * some(0.05), turn * some(0.05), 0), 2)
                            .turn(along(u < 1 ? out.clone().multiply(-1) : now.normalize()), k < BEAT - 3 ? 3 : 2);
                    if (k == come + 4) {
                        sound(Sound.ITEM_TRIDENT_HIT, 0.9, 0.8 + i * 0.07);
                        shake(0.3);
                    }
                }
                if (k == 4) room.light(at(0, 5, 5), 9);
                if (k == BEAT) {
                    sound(Sound.ITEM_TRIDENT_RETURN, 1, 0.6);
                    sound(Sound.ENTITY_PLAYER_ATTACK_CRIT, 1, 0.5);
                    sound(Sound.ENTITY_ENDER_DRAGON_FLAP, 1, 0.8);
                    shake(1.5);
                    room.light(at(0, 5, 5), 15);
                    ripple(0, 4, 1, 16, own, 14);
                }
            };
        }

        /** The Great Tengu: a red face as big as a house, and two fans that make the storm. Then it nods. */
        private Scene mask() {
            Twin mask = thing(Thing.MASK, 0, 6.6, 15, 11.4, FRONT).bright(0);
            Twin[] fan = new Twin[2];
            for (int i = 0; i < 2; i++) fan[i] = new Twin(Thing.FAN, at(i == 0 ? -7 : 7, -12, 8.4), 9, FRONT, 0, -0.42f, 0).bright(0.8);
            Eyes eyes = new Eyes(Color.fromRGB(0xFFE14A), 0, 7.4, 12.6, 3, 1, 0.7, -0.2);
            return k -> {
                if (k == -18) sound(Sound.BLOCK_BAMBOO_WOOD_HANGING_SIGN_BREAK, 1, 0.5);
                if (k == -10 || k == 4 || k == 14) sound(Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 1, 0.5);
                if (k == 4) eyes.open(1, 4);
                if (k == 18) eyes.gone();
                double u = go(k, 6, 30), nod = 0.42 * go(k, BEAT + 26, BEAT + 32) * (1 - go(k, BEAT + 38, BEAT + 46));
                mask.to(0, 6.8 + 0.2 * Math.sin(k * 0.09) - 2 * nod, mix(15, 9.4, u), 3).turn(yaw(0.08 * Math.sin(k * 0.05)).rotateX((float) nod), 3).bright(go(k, 8, 32));
                double beat = k < BEAT ? -0.9 * go(k, 28, BEAT - 3) + 2 * go(k, BEAT - 3, BEAT + 1) : 1.1 - 2 * (0.5 - 0.5 * Math.cos((k - BEAT) * 0.21));
                for (int i = 0; i < 2; i++) fan[i].to(i == 0 ? -7 : 7, mix(-12, 3.4, burst(k, 12, 26)), 7.4, 3).turn(new Quaternionf().rotationX((float) (beat * 0.75)).rotateZ(i == 0 ? 0.45f : -0.45f), 3).bright(1);
                if (k == 14) {
                    splash(-7, 7.4, 3);
                    splash(7, 7.4, 3);
                }
                if (k == BEAT || k > BEAT && (k - BEAT) % 30 == 0) {
                    sound(Sound.ENTITY_ENDER_DRAGON_FLAP, 1, 0.5);
                    if (k == BEAT) {
                        sound(Sound.ENTITY_BREEZE_SHOOT, 1, 0.5);
                        sound(Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 1, 0.5);
                        room.light(at(0, 4, 4), 14);
                        back = 0.3;
                        shake(2);
                    }
                    for (int i = 0; i < 26; i++) p.spawnParticle(Particle.CLOUD, at(some(6), 2 + some(2), 6), 0, some(0.1), some(0.1), 0.9, 1, null, true);
                    for (int i = 0; i < 3; i++) ripple(i * 6 - 6, 6, 1, 12, Color.WHITE, 12);
                }
            };
        }

        /** Last Candle: there is only a candle. A breath blows it out. When it burns again, somebody stands behind it. */
        private Scene candle() {
            Twin wax = stand(Thing.CANDLE, 0, -0.1, 4.6, 5.4, 0.4).bright(0.15), death = stand(Thing.GHOST, 0, -20, 8.6, 13, 0).bright(0);
            TextDisplay[] fire = new TextDisplay[3];
            for (int i = 0; i < 3; i++) fire[i] = flame((i - 1) * 0.95, i == 1 ? 6.2 : 5.6, 3.9, 0.05, other);
            return k -> {
                if (k == -20) sound(Sound.ITEM_FLINTANDSTEEL_USE, 1, 0.8);
                if (k == -6) room.light(at(0, 4, 0), 3);
                if (k == 0) {
                    room.light(at(0, 4, 0), 0);
                    room.light(at(0, 5, 3), 9);
                    for (int i = 0; i < 3; i++) grow(fire[i], 2.2, 6);
                    wax.bright(0.8);
                    sound(Sound.BLOCK_CANDLE_AMBIENT, 1, 0.6);
                }
                if (k > 6 && k < 26 && k % 5 == 0) for (int i = 0; i < 3; i++) grow(fire[i], 2 + 0.5 * Math.sin(k * 1.7 + i), 5);
                if (k == 22) sound(Sound.ENTITY_PLAYER_BREATH, 1, 0.5);
                if (k == 26) {
                    // dark
                    for (TextDisplay x : fire) grow(x, 0.05, 2);
                    sound(Sound.BLOCK_CANDLE_EXTINGUISH, 1, 0.6);
                    room.light(at(0, 5, 3), 0);
                    wax.bright(0);
                    death.to(0, -0.3, 8.2, 0);
                }
                if (k == 31 || k == 36) sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1, 0.9);
                if (k == BEAT) {
                    for (int i = 0; i < 3; i++) grow(fire[i], 3, 2);
                    wax.bright(1);
                    room.light(at(0, 4, 0), 11);
                    room.light(at(0, 5, 3), 15);
                    sound(Sound.ITEM_FIRECHARGE_USE, 1, 0.6);
                    sound(Sound.ENTITY_WITHER_SPAWN, 0.8, 0.8);
                    sound(Sound.BLOCK_BELL_USE, 1, 0.5);
                    shake(2);
                }
                if (k >= BEAT) {
                    death.bright(0.9).turn(new Quaternionf().rotationX((float) (0.2 + 0.05 * Math.sin(k * 0.07))), 3);
                    if (k % 5 == 0) for (int i = 0; i < 3; i++) grow(fire[i], 2.8 + 0.6 * Math.sin(k * 1.7 + i), 5);
                }
            };
        }

        /** Death Walks: a bell, and slow steps. He has his scythe with him. */
        private Scene death() {
            Twin he = stand(Thing.GHOST, 0, -0.2, 19, 14, 0).bright(0), blade = new Twin(Thing.SCYTHE, at(0, 6, 18), 14, FRONT, 0.09f, -0.26f, 0).bright(0);
            Pane cut = pane(Pic.CUT, 0, own, 255, 0, 3, 2.6, 0.02, 0);
            return k -> {
                if (k == -22 || k == -10 || k == 2 || k == 14 || k == 26) {
                    sound(Sound.BLOCK_BELL_USE, 0.9, 0.5);
                    sound(Sound.ENTITY_WARDEN_STEP, 1, 0.5);
                    shake(0.35);
                    ripple(0, 12, 2, 12, own, 14);
                }
                double u = (Math.floor(Math.max(0, Math.min(2.999, (k + 10) / 12.0))) + ease((k + 10) / 12.0 - Math.floor((k + 10) / 12.0))) / 3, far = k > 25 ? 8.2 : mix(19, 8.2, Math.min(1, u)), bob = 0.25 * Math.sin((k + 10) * TAU / 12);
                double swing = go(k, BEAT - 4, BEAT + 1), away = go(k, BEAT + 14, BEAT + 30);
                double left = mix(1.35, -1.5, swing) + 2.2 * away, w = left;
                he.to(0, -0.3 + bob, far, 3).bright(0.95 * go(k, 4, 30)).turn(yaw(0.06 * Math.sin(k * 0.05)), 3);
                Vector out = new Vector(Math.sin(w), -0.22 + 0.5 * away, Math.cos(w)), on = new Vector(Math.sin(w + Math.PI / 2), 0, Math.cos(w + Math.PI / 2));
                blade.to(0.4, 5.6 + bob, far - 3, 2).turn(axes(on, out), 2).bright(go(k, 4, 30));
                if (k == BEAT - 2) {
                    cut.shape(9, 9, 0, 2);
                    sound(Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1, 0.5);
                    sound(Sound.ENTITY_WITHER_SHOOT, 0.8, 0.5);
                }
                if (k == BEAT) {
                    sound(Sound.BLOCK_BELL_RESONATE, 1, 0.5);
                    sound(Sound.ITEM_TRIDENT_THUNDER, 1, 0.6);
                    shake(2.2);
                    room.light(at(0, 4, 4), 13);
                }
                if (k == BEAT + 4) cut.gone();
            };
        }

        /** Snake Charmer: a flute. Two green eyes. And what is around them isn't hair. */
        private Scene snakes() {
            int many = 11;
            Twin[] snake = new Twin[many];
            for (int i = 0; i < many; i++) snake[i] = thing(Thing.SNAKE, 0, -6, 9, 5.4, FRONT).bright(0.4);
            Eyes eyes = new Eyes(other, 0, 4.4, 8, 3, 1.4, 0.6, -0.3);
            float[] tune = {0.944f, 1.06f, 1.335f, 1.414f, 1.335f, 1.06f, 0.944f, 0.707f};
            return k -> {
                if (k >= -22 && k < BEAT && Math.floorMod(k, 6) == 2) sound(Sound.BLOCK_NOTE_BLOCK_FLUTE, 1, tune[Math.floorMod(Math.floorDiv(k, 6), tune.length)]);
                if (k == 6) eyes.open(1, 5);
                double lunge = go(k, BEAT - 3, BEAT) * (1 - go(k, BEAT + 8, BEAT + 18));
                for (int i = 0; i < many; i++) {
                    int from = 12 + Math.abs(i - 5) * 3;
                    double u = burst(k, from, from + 12), w = Math.PI * (0.02 + 0.96 * i / (many - 1)), r = (3.9 + 0.7 * (i % 2)) * u, sway = 0.16 * Math.sin(k * 0.13 + i * 1.3);
                    Vector out = new Vector(Math.cos(w + sway), Math.sin(w + sway), 0);
                    Location l = at(out.getX() * r, 4.2 + out.getY() * r, 9 - lunge * 1.8 - 0.3 * u);
                    snake[i].to(u <= 0 ? at(0, -6, 9) : l, 3).turn(along(out.clone().multiply(0.62).add(new Vector(0, 0, 0.8 + lunge * 0.5))), 3).bright(0.4 + 0.6 * u);
                    if (k == from + 3) sound(Sound.ENTITY_CAT_HISS, 0.6, 0.6 + i * 0.05);
                }
                if (k >= 0) room.light(at(0, 4, 5), (int) (4 + 9 * go(k, 6, 30)));
                if (k == BEAT) {
                    sound(Sound.ENTITY_CAT_HISS, 1, 0.5);
                    sound(Sound.ENTITY_SPIDER_DEATH, 1, 0.7);
                    sound(Sound.ENTITY_WARDEN_ANGRY, 1, 0.6);
                    shake(1.9);
                    eyes.open(1.6, 2);
                    ripple(0, 7, 2, 18, own, 16);
                }
                if (k == BEAT + 26 || k == BEAT + 58) eyes.open(0, 2);
                if (k == BEAT + 29 || k == BEAT + 61) eyes.open(1, 2);
            };
        }

        /** Do Not Move: a stone ball hangs in the dark. It is an eye. */
        private Scene stare() {
            double size = 10.6;
            Twin eye = thing(Thing.STARE, 0, 6, 9, size, FRONT).bright(0.7), top = thing(Thing.EYELID, 0, 6, 9, size * 1.2, FRONT).bright(0.5), low = thing(Thing.EYELID, 0, 6, 9, size * 1.2, new Quaternionf().rotationZ((float) Math.PI)).bright(0.5);
            return k -> {
                if (k == -18 || k == -7) {
                    sound(Sound.BLOCK_GRINDSTONE_USE, 0.8, 0.5);
                    shake(0.3);
                }
                // it blinks, it is only half awake. And then it isn't
                double open = 0.3 * go(k, 8, 14) * (1 - go(k, 18, 21)) + 0.5 * go(k, 25, 30) * (1 - go(k, 33, 35)) + 1.25 * go(k, BEAT - 2, BEAT + 1);
                if (k > BEAT + 24 && (k - BEAT) % 34 < 5) open = (k - BEAT) % 34 == 2 ? 0 : 0.5;
                double hang = 6.2 + 0.2 * Math.sin(k * 0.07), look = k < BEAT ? 0.35 * Math.sin(k * 0.3) : 0.02 * Math.sin(k * 0.9);
                eye.to(0, hang, 9, 3).turn(yaw(look).rotateX((float) (0.24 * go(k, BEAT - 2, BEAT))), 3).bright(0.7 + 0.3 * go(k, 20, BEAT));
                top.to(0, hang, 9, 3).turn(new Quaternionf().rotationX((float) -open), 2).bright(0.5 + 0.5 * go(k, 0, 24));
                low.to(0, hang, 9, 3).turn(new Quaternionf().rotationZ((float) Math.PI).rotateX((float) -open), 2).bright(0.5 + 0.5 * go(k, 0, 24));
                if (k == 8 || k == 25) sound(Sound.BLOCK_GRINDSTONE_USE, 1, 0.5);
                if (k == 20 || k == 34) sound(Sound.BLOCK_STONE_PLACE, 1, 0.5);
                if (k == BEAT) {
                    sound(Sound.ENTITY_ELDER_GUARDIAN_CURSE, 1, 0.6);
                    sound(Sound.BLOCK_END_PORTAL_SPAWN, 0.7, 0.5);
                    slam(1.6);
                    room.light(at(0, 4, 4), 15);
                    bits(Material.MOSSY_COBBLESTONE, 0, 6, 5, 12, 0.4, 0.3);
                    ripple(0, 8, 2, 22, other, 16);
                }
            };
        }

        /** Shield Bash: spears come out of the dark, straight at them. Then a shield falls from the sky. */
        private Scene shield() {
            Twin shield = thing(Thing.AEGIS, 0, 32, 4.6, 11.4, FRONT).bright(1);
            Twin[] spear = new Twin[7];
            for (int i = 0; i < 7; i++) spear[i] = thing(Thing.SPEAR, 0, -5, 19, 4, FRONT).bright(0.9);
            return k -> {
                if (k == -14) sound(Sound.EVENT_RAID_HORN, 0.7, 1);
                for (int i = 0; i < 7; i++) {
                    int from = 6 + i * 6;
                    boolean stops = from + 7 > BEAT - 5;
                    double x = (i % 2 == 0 ? 1 : -1) * (1.1 + 0.5 * (i % 3)), y = 1.4 + 1.6 * (i % 3), u = (k - from) / 7.0;
                    if (u < 0 || u > (stops ? 3 : 1.5)) {
                        if (u > 0) spear[i].to(0, -5, 19, 0);
                        continue;
                    }
                    // (the last ones break on it)
                    Location l = stops && u > 0.72 ? null : at(x * (1 + 0.5 * u), y + hop(Math.min(1, u), 0.7), 19 - 21 * u);
                    if (l != null) spear[i].to(l, u < 0.05 ? 0 : 2);
                    else if (u < 0.88) {
                        spear[i].to(0, -5, 19, 0);
                        a.fling(Thing.SPEAR, at(x, y, 5.4), 2, new Vector(some(0.3), 0.3, -0.2), 0.05, 22);
                        sound(Sound.ITEM_SHIELD_BLOCK, 1, 0.6);
                    }
                    if (k == from + 5) sound(Sound.ITEM_TRIDENT_THROW, 1, 0.8);
                }
                if (k <= BEAT - 5) shield.to(0, mix(32, 4.2, fall(k, BEAT - 13, BEAT - 5)), 4.6, 2);
                if (k == BEAT - 5) {
                    slam(2.8);
                    sound(Sound.BLOCK_ANVIL_LAND, 1, 0.5);
                    sound(Sound.ITEM_SHIELD_BLOCK, 1, 0.5);
                    splash(0, 4.6, 7);
                    room.light(at(0, 4, 2.4), 15);
                }
                if (k > BEAT - 5 && k < BEAT + 12) shield.turn(new Quaternionf().rotationX((float) (-0.05 + 0.06 * Math.sin(k * 2.1) * (1 - go(k, BEAT - 5, BEAT + 12)))), 1);
                if (k == BEAT) sound(Sound.EVENT_RAID_HORN, 1, 0.8);
                if (k > BEAT + 12) shield.to(0, 4.2 + 1.2 * go(k, BEAT + 12, BEAT + 26), 4.6 + 2 * go(k, BEAT + 12, BEAT + 26), 3);
            };
        }

        /** Trojan Horse: a horse of wood as tall as a gate rolls up to them. It is a present. */
        private Scene horse() {
            Twin horse = stand(Thing.TROJAN_HORSE, 0, -0.1, 20, 13, 0.4).bright(0.15);
            Eyes eyes = new Eyes(Color.fromRGB(0xFF5A3C), 1.2, 8.6, 5.6, 1, 0.34, 0.2, -0.3);
            return k -> {
                if (k >= -24 && k < BEAT - 6 && Math.floorMod(k, 6) == 0) {
                    sound(Sound.BLOCK_WOODEN_TRAPDOOR_OPEN, 1, 0.5);
                    sound(Sound.ENTITY_RAVAGER_STEP, 0.6 + Math.max(0, k) * 0.01, 0.5);
                    shake(0.25 + Math.max(0, k) * 0.01);
                }
                double u = go(k, -10, BEAT - 8), far = mix(20, 9.4, u);
                horse.to(mix(-3, 0, u), -0.1 + 0.1 * Math.abs(Math.sin(k * 0.5)) * (1 - go(k, BEAT - 12, BEAT - 8)), far, 3).turn(yaw(mix(0.6, 0.3, u)).rotateZ((float) (0.02 * Math.sin(k * 0.5) * (1 - go(k, BEAT - 12, BEAT - 8)))), 3).bright(0.15 + 0.85 * go(k, 6, 32));
                if (k == BEAT - 8) {
                    slam(0.7);
                    eyes.open(1, 3);
                }
                if (k == BEAT - 3) sound(Sound.BLOCK_WOODEN_DOOR_OPEN, 1, 0.5);
                if (k >= BEAT && k < BEAT + 14 && k % 2 == 0) {
                    for (int i = 0; i < 2; i++) {
                        Location from = at(some(1.4), 4.6 + some(1), 7);
                        Vector v = way(from, at(some(5), 1.8 + rnd().nextDouble(3), -3)).multiply(1.25);
                        Prop s = a.thing(Thing.SPEAR, from, 4.6, along(v));
                        s.to(from.clone().add(v.clone().multiply(14)), 14);
                        d().until(s.d, 14);
                    }
                    sound(Sound.ITEM_TRIDENT_THROW, 1, 0.7);
                }
                if (k == BEAT) {
                    sound(Sound.EVENT_RAID_HORN, 1, 0.7);
                    sound(Sound.ENTITY_PILLAGER_CELEBRATE, 1, 0.6);
                    sound(Sound.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, 0.6, 0.6);
                    shake(2.2);
                    room.light(at(0, 4, 4), 15);
                }
            };
        }

        // ------------------------------------------------------------------ the mythic ones

        /** Morningstar: a burning star on a golden chain swings out of the dark, over their head, and back. */
        private Scene morningstar() {
            int links = 11;
            Twin star = thing(Thing.MORNINGSTAR, 0, 30, 7, 6.4, FRONT).bright(1);
            Twin[] chain = new Twin[links];
            for (int i = 0; i < links; i++) chain[i] = thing(Thing.LINK, 0, 30, 7, 1.7, FRONT).bright(1);
            return k -> {
                if (k == -16 || k == -6) sound(Sound.BLOCK_CHAIN_STEP, 1, 0.5);
                // it swings from the far left to the right, once and back again, and then it hangs before them
                double w = k < BEAT ? 1.35 * Math.cos((k - 2) * Math.PI / 19) * (1 - 0.35 * go(k, 20, BEAT)) : 0.85 * Math.exp(-(k - BEAT) * 0.035) * Math.cos((k - 2) * Math.PI / 19);
                if (k < 2) w = 1.5;
                double rope = 12.6, top = 17.6, far = 7.2 - 1.4 * Math.cos((k - 2) * Math.PI / 38) * (1 - go(k, 20, BEAT));
                Location pivot = at(0, top, 8.4), ball = at(-Math.sin(w) * rope, top - Math.cos(w) * rope, far);
                Vector down = ball.toVector().subtract(pivot.toVector());
                star.to(ball, 2).turn(new Quaternionf().rotationZ((float) (-w * 1.4)).rotateY(k * 0.05f), 2);
                for (int i = 0; i < links; i++) chain[i].to(pivot.clone().add(down.clone().multiply((i + 0.3) / links * 0.86)), 2).turn(along(down.clone().normalize()).rotateZ(i % 2 == 0 ? 0 : 1.57f), 2);
                if (k > 0 && k % 2 == 0) p.spawnParticle(Particle.FLAME, ball, 5, 0.6, 0.6, 0.6, 0.02, null, true);
                if (k == 10 || k == 29) {
                    sound(Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1, 0.5);
                    sound(Sound.ENTITY_ENDER_DRAGON_FLAP, 1, 0.6);
                    shake(0.9);
                    room.light(at(0, 5, 4), 13);
                }
                if (k == BEAT) {
                    sound(Sound.BLOCK_BELL_USE, 1, 0.5);
                    sound(Sound.BLOCK_ANVIL_LAND, 0.7, 0.5);
                    sound(Sound.ITEM_TRIDENT_THUNDER, 1, 0.8);
                    d().flash(ball, other, 6f, 6);
                    shake(1.8);
                    room.light(at(0, 5, 4), 15);
                    ripple(0, 6, 2, 20, own, 16);
                }
            };
        }

        /** Zodiac: twelve signs light up one after the other, and the wheel of them begins to turn. */
        private Scene zodiac() {
            Pane[] sign = new Pane[12];
            Twin[] star = new Twin[12];
            for (int i = 0; i < 12; i++) {
                sign[i] = pane(Pic.ZODIAC, i, own, 255, 0, 8, 10, 0.02, 0);
                star[i] = thing(Thing.STAR, 0, 8, 10.2, 0.02, FRONT).bright(1);
            }
            Pane outer = pane(Pic.RING, 0, other, 255, 0, 8, 10.4, 0.02, 0), inner = pane(Pic.RING, 0, own, 255, 0, 8, 10.4, 0.02, 0);
            Twin falling = thing(Thing.STAR, 0, 40, 9, 5, FRONT).bright(1);
            return k -> {
                if (k == -12) sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 0.6);
                if (k == 0) {
                    outer.shape(16.6, 16.6, 0, 26);
                    inner.shape(10, 10, 0, 26);
                }
                double turn = k < BEAT ? 0.0006 * Math.max(0, k - 20) * Math.max(0, k - 20) : 0.24 + (k - BEAT) * 0.016;
                for (int i = 0; i < 12; i++) {
                    double w = Math.PI / 2 - i * TAU / 12 - turn;
                    if (k == 2 + i * 2) {
                        sign[i].shape(2.6, 2.6, 0, 3);
                        star[i].size(0.9, 3);
                        sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 0.6 + i * 0.09);
                        room.light(at(0, 5, 6), 3 + i);
                    }
                    if (k >= 0 && k % 2 == 0) {
                        sign[i].to(Math.cos(w) * 6.6, 7 + Math.sin(w) * 6.6, 10, 3);
                        star[i].to(Math.cos(w + 0.26) * 6.6, 7 + Math.sin(w + 0.26) * 6.6, 10.1, 3).turn(yaw(k * 0.1), 3);
                    }
                }
                if (k == 0) {
                    outer.to(0, 7, 10.4, 1);
                    inner.to(0, 7, 10.4, 1);
                }
                if (k > 26) falling.to(0, mix(40, 0.8, fall(k, BEAT - 12, BEAT)) + 1.6 * go(k, BEAT + 6, BEAT + 20), 6.4, 2).turn(yaw(k * 0.12), 2);
                if (k == BEAT) {
                    slam(2.4);
                    splash(0, 6.4, 6);
                    sound(Sound.ITEM_TRIDENT_THUNDER, 1, 0.6);
                    d().flash(at(0, 1.6, 5.4), other, 6f, 7);
                    room.light(at(0, 5, 6), 15);
                    ripple(0, 6.4, 2, 24, own, 18);
                }
                if (k > BEAT && k % 3 == 0) dust(Particle.END_ROD, 0, 2.4, 6.4, 3, 0.7, 0.7, 0.03);
            };
        }

        /** All Evils: a chest that shouldn't be opened. It shakes, light comes out of it, and then the lid flies up. */
        private Scene casket() {
            double size = 7;
            Twin box = stand(Thing.CASKET, 0, -0.1, 7, size, 0).bright(0.15), lid = thing(Thing.LID, 0, size * (0.5 + 2.6 / 24) - 0.1, 7 + size * 7.6 / 24, size * 32 / 24.0, FRONT).bright(0.15);
            Thing[] what = {Thing.BAT, Thing.WASP, Thing.SNAKE, Thing.VOID_EYE, Thing.BAT, Thing.GHOST, Thing.JESTER, Thing.WASP, Thing.THOUGHT, Thing.BAT};
            Twin[] evil = new Twin[what.length];
            for (int i = 0; i < evil.length; i++) evil[i] = thing(what[i], 0, -9, 7, 0.02, FRONT).bright(1);
            Pane light = pane(Color.fromRGB(0xC04CFF), 200, 0, 5, 7.4, 0.02, 14, 0);
            return k -> {
                if (k == -18 || k == -6) sound(Sound.BLOCK_CHEST_LOCKED, 1, 0.5);
                if (k >= 0) box.bright(0.4 + 0.6 * go(k, 0, 14));
                if (k >= 0) lid.bright(0.4 + 0.6 * go(k, 0, 14));
                if (k == 1) room.light(at(0, 5, 4), 10);
                double rattle = k >= 10 && k < BEAT && k % 10 < 6 ? 0.03 + 0.0012 * k : 0, open = go(k, BEAT - 1, BEAT + 4), hinge = size * (0.5 + 2.6 / 24) - 0.1;
                if (k >= 10) {
                    Quaternionf q = new Quaternionf().rotationZ((float) some(rattle)).rotateY((float) some(rattle));
                    box.turn(q, 1);
                    lid.turn(new Quaternionf(q).rotateX((float) (-0.09 * (rattle > 0 ? rnd().nextDouble() : 0) - 1.95 * open)), k < BEAT ? 1 : 3);
                }
                if (k >= 10 && k < BEAT && k % 10 == 0) {
                    sound(Sound.BLOCK_CHEST_LOCKED, 1, 0.6);
                    sound(Sound.ENTITY_VEX_CHARGE, 0.5, 0.5);
                    shake(0.3 + k * 0.015);
                }
                if (k == BEAT) {
                    light.shape(4.4, 15, 0, 4);
                    sound(Sound.BLOCK_ENDER_CHEST_OPEN, 1, 0.5);
                    sound(Sound.ENTITY_WITHER_SPAWN, 0.8, 0.9);
                    sound(Sound.ENTITY_VEX_DEATH, 1, 0.5);
                    sound(Sound.ENTITY_WITCH_CELEBRATE, 1, 0.8);
                    shake(2.4);
                    room.light(at(0, 5, 4), 15);
                }
                if (k >= BEAT) for (int i = 0; i < evil.length; i++) {
                    double u = Math.min(1, Math.max(0, (k - BEAT - i) / 22.0)), w = i * 2.4 + k * 0.09, r = 8.4 * ease(u);
                    if (k == BEAT + i) evil[i].size(what[i] == Thing.GHOST ? 6 : what[i] == Thing.VOID_EYE ? 4 : 3.8, 8);
                    Location l = at(Math.cos(w) * r, mix(hinge, 7.4 + 3 * Math.sin(i * 1.7), ease(u)) + 0.4 * Math.sin(k * 0.23 + i), 6.4 + Math.sin(w) * r * 0.45 - 1.4 * u);
                    evil[i].to(l, 2).turn(yaw(-Math.cos(w) * 0.5 + 0.3 * Math.sin(k * 0.2 + i)).rotateZ((float) (0.25 * Math.sin(k * 0.17 + i))), 3);
                    if (k == BEAT + i && i % 2 == 0) sound(Sound.ENTITY_VEX_AMBIENT, 0.8, 0.6 + i * 0.06);
                }
                if (k > BEAT && k % 3 == 0) dust(Particle.WITCH, 0, 6, 6.6, 6, 1.4, 2, 0.05);
            };
        }

        /** Yesterday: a clock ticks, and with every tick somebody stands there who they once were, closer and closer. */
        private Scene yesterdays() {
            double[] side = {0, -4.4, 4.4, -7, 7, -2.6, 2.6}, far = {13.5, 11, 11, 7.6, 7.6, 5.6, 5.6}, size = {5.4, 4.2, 4.2, 3, 3, 2, 2};
            Hero[] past = new Hero[side.length];
            for (int i = 0; i < past.length; i++) past[i] = new Hero(at(side[i], -0.05, far[i])).size(size[i]).seen(false);
            Pane face = pane(Pic.CLOCK, 0, own, 255, 0, 9.4, 17, 0.02, 0);
            return k -> {
                if (k >= -24 && k < BEAT && Math.floorMod(k, 6) == 0) sound(Sound.BLOCK_NOTE_BLOCK_HAT, 1, Math.floorMod(k, 12) == 0 ? 0.7 : 0.95);
                if (k == 0) face.shape(23, 23, 0, 20);
                if (k >= 0 && k % 6 == 0) face.shape(23, 23, -k / 6 * TAU / 24, 2);
                boolean poster = k >= COMES + GIFT;
                for (int i = 0; i < past.length; i++) {
                    int from = 4 + i / 2 * 9 + i % 2 * 3;
                    if (k == from) {
                        past[i].seen(true);
                        room.light(at(side[i] * 0.8, 4, far[i]), 11);
                        sound(Sound.BLOCK_BELL_USE, 0.7, 0.7 + i * 0.1);
                        sound(Sound.BLOCK_COPPER_BULB_TURN_ON, 1, 0.6);
                        shake(0.3);
                        d().flash(at(side[i], size[i], far[i]), other, (float) (1.2 * size[i]), 4);
                    }
                    // (they walk toward them, all with the same step. And then they turn around with them)
                    double walk = go(k, BEAT - 6, BEAT + 6) * 1.2, look = poster ? 0 : Math.PI;
                    past[i].to(side[i], -0.05 + 0.05 * Math.abs(Math.sin(k * 0.5)) * (walk > 0 && walk < 1.2 ? 1 : 0), far[i] - walk, look + Math.PI * (poster ? 1 : 0), k > BEAT ? -8 : 14 * (1 - go(k, BEAT - 4, BEAT)));
                }
                if (k == BEAT) {
                    sound(Sound.BLOCK_BELL_USE, 1, 0.5);
                    sound(Sound.BLOCK_BELL_RESONATE, 1, 0.7);
                    sound(Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1, 0.5);
                    shake(1.3);
                    ripple(0, 8, 2, 22, own, 18);
                    ripple(0, 5, 1, 14, other, 14);
                }
            };
        }

        /** Bifrost: the rainbow comes out of the dark like a road, right up to their feet. On it, something comes flying. */
        private Scene bifrost() {
            Color[] rainbow = {Color.fromRGB(0xFF3B3B), Color.fromRGB(0xFF9A2E), Color.fromRGB(0xFFE53B), Color.fromRGB(0x4CE05A), Color.fromRGB(0x35C6FF), Color.fromRGB(0x4A5CFF), Color.fromRGB(0xB14CFF)};
            // (from high up in the dark down to their feet, and its upper side looks at the camera)
            Vector top = new Vector(0, 15, 19), foot = new Vector(0, 0.06, 1.3), down = foot.clone().subtract(top);
            Quaternionf slope = new Quaternionf().rotationX((float) -Math.atan2(-down.getZ(), -down.getY()));
            TextDisplay[] lane = new TextDisplay[7];
            for (int i = 0; i < 7; i++) {
                lane[i] = a.keep(d().quad(at((i - 3) * 0.9, 15, 19), rainbow[i], 245, Displays.quadTf(slope, 0.9f, 0.02f, new Vector3f()), Display.Billboard.FIXED, 0));
                lane[i].setViewRange(8f);
            }
            Twin hammer = stand(Thing.HAMMER, 0, 20, 30, 9.4, 0.4).bright(1);
            return k -> {
                if (k == -12) sound(Sound.BLOCK_BEACON_AMBIENT, 1, 1.4);
                if (k >= 2 && k <= 24) {
                    double u = go(k, 2, 24);
                    Vector mid = top.clone().add(down.clone().multiply(u / 2));
                    for (int i = 0; i < 7; i++) {
                        lane[i].setTeleportDuration(2);
                        lane[i].teleport(at((i - 3) * 0.9, mid.getY(), mid.getZ()));
                        d().animate(lane[i], Displays.quadTf(slope, 0.9f, (float) (down.length() * u), new Vector3f()), 2, 1);
                    }
                    if (k % 3 == 0) sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 0.6 + k * 0.05);
                    room.light(at(0, 4, 5), (int) (6 + 8 * u));
                }
                double u = fall(k, 24, BEAT);
                if (k >= 20 && k <= BEAT) hammer.to(0, mix(17, -0.2, u), mix(22, 5.6, u), 2).turn(yaw(0.4).rotateX((float) ((1 - u) * 9)), 2);
                if (k == 24) sound(Sound.ENTITY_ENDER_DRAGON_FLAP, 1, 0.7);
                if (k == BEAT) {
                    slam(2.6);
                    sound(Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1, 0.8);
                    sound(Sound.BLOCK_ANVIL_LAND, 1, 0.6);
                    splash(0, 5.6, 6);
                    for (int i = 0; i < 3; i++) bolt(at(some(3), 22, 8), at(0, 4, 5.6), i == 1 ? other : own, 2.6);
                    d().flash(at(0, 2, 5), other, 6f, 6);
                    room.light(at(0, 4, 4), 15);
                }
                if (k > BEAT && k % 11 == 0) bolt(at(some(0.6), 6.6, 5.6), at(some(4), 0.2, 5 + some(2)), other, 1.2);
            };
        }

        /** World Serpent: the water has waves. Something very long goes through it, up and down again. Then it lifts its head. */
        private Scene serpent() {
            // the way it goes: out of the far dark, over the water and under it, and up before them
            double[][] way = {{-13, -6, 17}, {-12, -3, 16}, {-8.5, 4.6, 14}, {-4.6, -3.6, 12.4}, {-1, -4, 12}, {4.4, 5.2, 12.6}, {9, -3, 11}, {8, -5, 8.6}, {3.6, -4.4, 8.6}, {0.6, -1, 9.4}, {-0.4, 3.4, 9.4}, {0, 6.6, 7}};
            int parts = 17;
            Twin[] body = new Twin[parts];
            for (int i = 0; i < parts; i++) body[i] = thing(i == 0 ? Thing.SERPENT_HEAD : Thing.SERPENT_BODY, -13, -8, 17, i == 0 ? 9 : i > parts - 5 ? 4.6 - 0.7 * (i - parts + 5) : 4.6, FRONT).bright(0.6);
            Location[] before = new Location[parts];
            return k -> {
                if (k == -20 || k == -8) {
                    sound(Sound.ENTITY_ELDER_GUARDIAN_AMBIENT, 1, 0.5);
                    ripple(-4, 8, 1, 14, own, 18);
                    shake(0.4);
                }
                double at = (way.length - 1) * ease((k + 14) / (double) (BEAT + 12));
                for (int i = 0; i < parts; i++) {
                    double u = Math.max(0, at - i * 0.36), sway = at >= way.length - 1.2 ? 0.25 * Math.sin(k * 0.09 - i * 0.4) : 0;
                    Location now = curve(way, u).add(sway, 0.2 * Math.sin(k * 0.07 - i * 0.3), 0), ahead = curve(way, u + 0.12);
                    boolean head = i == 0;
                    Vector dir = head && at >= way.length - 1.3 ? new Vector(0.1 * Math.sin(k * 0.06), -0.25, 1) : ahead.toVector().subtract(curve(way, u).toVector());
                    if (dir.lengthSquared() < 1e-6) dir = new Vector(0, 0.3, 1);
                    body[i].to(now, 3).turn(along(dir.normalize()), head ? 4 : 3).bright(0.6 + 0.4 * go(k, 0, 24));
                    // (where it goes in and comes out the water jumps)
                    if (before[i] != null && i % 4 == 0 && k >= 0 && (before[i].getY() - room.mid.getY()) * (now.getY() - room.mid.getY()) < 0) splash(now.getX() - room.mid.getX(), room.mid.getZ() - now.getZ(), 2.6);
                    before[i] = now;
                }
                if (k == 4) room.light(at(0, 5, 8), 9);
                if (k == BEAT) {
                    sound(Sound.ENTITY_ENDER_DRAGON_GROWL, 1, 0.6);
                    sound(Sound.ENTITY_ELDER_GUARDIAN_CURSE, 0.7, 0.6);
                    sound(Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1, 0.8);
                    for (int i = 0; i < 2; i++) bolt(at(some(8), 22, 13), at(some(5), 0.4, 11), other, 2.4);
                    shake(2.4);
                    room.light(at(0, 5, 5), 15);
                    ripple(0, 8, 2, 24, own, 18);
                }
                if (k > BEAT && k % 13 == 0) bolt(body[4].at, body[7].at, other, 1.2);
            };
        }

        /** A place on a soft curve through these places: u = 1.5 is halfway from the second to the third. */
        private Location curve(double[][] way, double u) {
            double x = Math.max(0, Math.min(way.length - 1.0001, u)), f = x - Math.floor(x);
            int i = (int) x;
            double[] a = way[Math.max(0, i - 1)], b = way[i], c = way[Math.min(way.length - 1, i + 1)], e = way[Math.min(way.length - 1, i + 2)], out = new double[3];
            for (int n = 0; n < 3; n++) out[n] = 0.5 * (2 * b[n] + (c[n] - a[n]) * f + (2 * a[n] - 5 * b[n] + 4 * c[n] - e[n]) * f * f + (3 * b[n] - a[n] - 3 * c[n] + e[n]) * f * f * f);
            return at(out[0], out[1], out[2]);
        }

        /** Over the Shoulder: something runs in the dark. It runs at them. It doesn't stop until its nose is before their face. */
        private Scene wolfRuns() {
            Twin wolf = stand(Thing.WOLF, 0, -0.1, 20, 8.6, 0).bright(0.1);
            Eyes eyes = new Eyes(Color.fromRGB(0xFF3030), 0, 5, 17, 1.4, 0.5, 0.3, -0.35);
            return k -> {
                if (k == -22 || k == -16 || k == -10 || k == -4) {
                    sound(Sound.ENTITY_WOLF_STEP, 1, 0.5);
                    sound(Sound.ENTITY_WARDEN_STEP, 0.6, 1.2);
                    shake(0.15);
                }
                if (k == -12) sound(Sound.ENTITY_WOLF_GROWL, 1, 0.5);
                if (k == 2) eyes.open(1, 2);
                if (k == 14) eyes.gone();
                double u = go(k, 8, BEAT - 1), far = mix(20, 5.4, Math.pow(u, 1.3)), run = (k - 8) / 9.0, leap = k > 8 && k < BEAT - 2 ? Math.abs(Math.sin(run * Math.PI)) : 0, pitch = k > 8 && k < BEAT - 2 ? 0.22 * Math.cos(run * Math.PI * 2) : 0;
                double bite = go(k, BEAT - 2, BEAT + 1) * (1 - go(k, BEAT + 8, BEAT + 18));
                wolf.to(1.6 * Math.sin(u * 3.1), -0.1 + leap * 2, far, 2).turn(yaw(0.5 * Math.cos(u * 3.1) * (1 - 0.3 * u)).rotateX((float) (pitch + 0.5 * bite)), 2).bright(0.1 + 0.9 * go(k, 12, 34));
                if (k >= 8 && k < BEAT && (k - 8) % 9 == 0) {
                    slam(0.7 + k * 0.02);
                    splash(1.6 * Math.sin(u * 3.1), far, 3);
                }
                if (k == BEAT) {
                    sound(Sound.ENTITY_WOLF_GROWL, 1, 0.5);
                    sound(Sound.ENTITY_RAVAGER_ROAR, 1, 0.7);
                    sound(Sound.ENTITY_RAVAGER_ATTACK, 1, 0.6);
                    splash(0, 4, 5);
                    shake(2.6);
                    back = 0.25;
                    room.light(at(0, 4, 3.4), 14);
                }
                if (k > BEAT + 20) wolf.turn(yaw(0.4 + 0.05 * Math.sin(k * 0.08)).rotateX((float) (0.12 + 0.05 * Math.sin(k * 0.21))), 3);
                if (k > BEAT && (k - BEAT) % 22 == 0) sound(Sound.ENTITY_WOLF_GROWL, 0.8, 0.6);
            };
        }

        /** Shell Game: a lamp smokes, and there are five of them. They change places, faster and faster. Which one was it? */
        private Scene shellGame() {
            Twin lamp = stand(Thing.LAMP, 0, 14, 4, 3.4, 0.5).bright(1);
            Hero[] copy = new Hero[5];
            double[] spot = {-6.4, -3.2, 0, 3.2, 6.4}, from = new double[5], to = new double[5];
            for (int i = 0; i < 5; i++) {
                copy[i] = new Hero(at(spot[i], -0.05, 7)).size(2.5).seen(false);
                from[i] = to[i] = spot[i];
            }
            int[][] swap = {{0, 3}, {4, 1}, {2, 0}, {3, 4}, {1, 2}};
            return k -> {
                if (k < 8) lamp.to(0, mix(14, 0, fall(k, -4, 4)), 4, 2);
                if (k == 4) {
                    sound(Sound.BLOCK_LANTERN_PLACE, 1, 0.7);
                    splash(0, 4, 1.4);
                    room.light(at(0, 4, 4), 11);
                }
                if (k >= 8 && k < 16) dust(Particle.LARGE_SMOKE, 0, 2.4, 4.6, 8, 2.4, 1, 0.03);
                if (k == 13) {
                    for (int i = 0; i < 5; i++) {
                        copy[i].seen(true);
                        d().flash(at(spot[i], 2.4, 6.4), i % 2 == 0 ? own : other, 3.6f, 5);
                    }
                    sound(Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1, 0.8);
                    sound(Sound.ENTITY_FIREWORK_ROCKET_TWINKLE, 1, 1);
                }
                if (k == 10) lamp.gone(6);
                for (int n = 0; n < swap.length; n++) if (k == 17 + n * 4) {
                    for (int i = 0; i < 5; i++) from[i] = to[i];
                    double x = to[swap[n][0]];
                    to[swap[n][0]] = to[swap[n][1]];
                    to[swap[n][1]] = x;
                    sound(Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1, 1 + n * 0.12);
                }
                double u = k < 17 ? 1 : k >= 37 ? 1 : ease(((k - 17) % 4 + 1) / 4.0);
                for (int i = 0; i < 5; i++) {
                    double off = from[i] != to[i] && k < 37 ? Math.sin(u * Math.PI) * (from[i] < to[i] ? -1.8 : 1.8) : 0;
                    copy[i].to(mix(from[i], to[i], u), -0.05, 7 + off - 1.4 * go(k, BEAT - 1, BEAT + 3), Math.PI, k >= BEAT ? 14 : 0);
                }
                if (k == BEAT) {
                    sound(Sound.ENTITY_WITCH_CELEBRATE, 1, 0.8);
                    sound(Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1.4);
                    shake(1.2);
                    room.light(at(0, 4, 4), 15);
                    ripple(0, 5, 2, 16, own, 14);
                }
                // boom
                if (k >= BEAT + 14 && k < BEAT + 14 + 20 && (k - BEAT - 14) % 5 == 0) {
                    int i = (k - BEAT - 14) / 5;
                    if (i == 2) return;
                    copy[i].seen(false);
                    d().flash(at(to[i], 2.4, 5), other, 5f, 6);
                    sound(Sound.ENTITY_GENERIC_EXPLODE, 0.8, 1);
                    dust(Particle.LARGE_SMOKE, to[i], 2.2, 5.4, 24, 0.8, 1.4, 0.06);
                    shake(0.8);
                }
                if (k == COMES + GIFT - 2) for (Hero x : copy) x.seen(true);
            };
        }

        /** Worm of the Dunes: the water turns into sand. Something moves under it. */
        private Scene worm() {
            Twin worm = stand(Thing.WORM, 0, -17, 7.8, 16, 0).bright(0.9);
            return k -> {
                if (k == -16) sound(Sound.BLOCK_SAND_BREAK, 1, 0.5);
                if (k >= 0 && k <= 24) {
                    floor(Material.SAND, 0, 14, k * 0.95);
                    if (k % 3 == 0) sound(Sound.BLOCK_SAND_FALL, 1, 0.5);
                }
                if (k == 1) room.light(at(0, 5, 8), 11);
                // it goes around them under the sand
                if (k >= 6 && k < BEAT - 6 && k % 2 == 0) {
                    double u = (k - 6) / (double) (BEAT - 12), w = 0.4 + u * 4.4, r = mix(11, 1, u);
                    bits(k % 4 == 0 ? Material.SAND : Material.SANDSTONE, Math.cos(w) * r, 0.2, 7.8 + Math.sin(w) * r * 0.6, 4, 0.4, 0.2);
                    if (k % 6 == 0) {
                        sound(Sound.ENTITY_WARDEN_DIG, 1, 0.5);
                        shake(0.3 + k * 0.015);
                    }
                }
                worm.to(0, mix(-17, -0.6, burst(k, BEAT - 5, BEAT + 4)), 7.8, 2).turn(yaw(k * 0.012).rotateX((float) (0.26 * go(k, BEAT + 2, BEAT + 14) + 0.05 * Math.sin(k * 0.12))).rotateZ((float) (0.07 * Math.sin(k * 0.09))), 3);
                if (k == BEAT - 4) for (int i = 0; i < 3; i++) bits(i == 0 ? Material.SANDSTONE : Material.SAND, 0, 0.4, 7, 10, 0.55, 0.45);
                if (k == BEAT) {
                    slam(2.8);
                    sound(Sound.ENTITY_WARDEN_ROAR, 1, 0.5);
                    sound(Sound.ENTITY_RAVAGER_ROAR, 1, 0.5);
                    room.light(at(0, 4, 4), 15);
                }
                if (k > BEAT && k % 3 == 0) bits(Material.SAND, some(3), 12, 7, 1, 0.2, 0.05);
            };
        }

        /** Monster Under the Bed: a bed in the light. Something is under it, and it has very long arms. */
        private Scene bed() {
            Twin bed = stand(Thing.BED, 0, -0.1, 6.4, 7.6, 0.55).bright(0.12);
            Eyes eyes = new Eyes(Color.fromRGB(0xFFF2B0), -0.2, 1.05, 3.6, 0.8, 0.34, 0.24, -0.25);
            Twin[] arm = new Twin[4];
            for (int i = 0; i < 4; i++) arm[i] = thing(Thing.NIGHT_ARM, 0, -5, 6, 0.02, FRONT).bright(0.9);
            double[][] grab = {{-3, 1.4, 1.2}, {3.2, 1.7, 1.4}, {-1.3, 3, 1.6}, {1.5, 2.8, 1.9}};
            return k -> {
                if (k == -14) sound(Sound.BLOCK_WOODEN_TRAPDOOR_OPEN, 0.8, 0.5);
                if (k == 0) {
                    room.light(at(0, 4, 0), 4);
                    room.light(at(0, 5, 5), 12);
                    sound(Sound.BLOCK_COPPER_BULB_TURN_ON, 1, 0.6);
                }
                double rattle = k >= 16 && k < BEAT && k % 9 < 5 ? 0.02 + 0.001 * k : 0;
                bed.bright(k < 0 ? 0.12 : 0.7 + 0.3 * go(k, 0, 6)).turn(yaw(0.55 + some(rattle)).rotateZ((float) some(rattle)), 1);
                if (k >= 16 && k < BEAT && k % 9 == 0) {
                    sound(Sound.BLOCK_WOOD_HIT, 1, 0.5);
                    sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1, 1);
                    shake(0.3 + 0.01 * k);
                }
                if (k == 24) {
                    eyes.open(1, 4);
                    sound(Sound.ENTITY_WARDEN_NEARBY_CLOSE, 1, 0.6);
                }
                if (k == 33) eyes.open(0, 1);
                if (k == 35) eyes.open(1, 1);
                if (k >= BEAT - 1) for (int i = 0; i < 4; i++) {
                    double u = burst(k, BEAT - 1 + i % 2, BEAT + 5 + i % 2), wave = 0.3 * Math.sin(k * 0.19 + i * 1.7);
                    Location from = at((i % 2 == 0 ? -1 : 1) * 1.2, 0.8, 5.4), hand = at(mix(from.getX() - room.mid.getX(), grab[i][0] + wave, u), mix(0.8, grab[i][1] + wave, u), mix(5.4, grab[i][2], u));
                    double far = Math.max(0.3, from.distance(hand));
                    arm[i].to(from.clone().add(hand).multiply(0.5), 2).turn(along(way(from, hand)), 2).stretch(4.4, 4.4, far * 1.06, 2);
                }
                if (k == BEAT) {
                    sound(Sound.ENTITY_ENDERMAN_SCREAM, 1, 0.6);
                    sound(Sound.ENTITY_WARDEN_ROAR, 1, 0.7);
                    shake(2.4);
                    room.light(at(0, 4, 0), 12);
                    room.light(at(0, 5, 5), 15);
                }
            };
        }

        /** The Bad Dream: a little teddy bear in the light. The light flickers, and each time it is on again, he is bigger. */
        private Scene teddy() {
            Twin bear = stand(Thing.TEDDY, 0, -0.1, 3, 1.4, 0).bright(1);
            Twin[] arm = new Twin[2];
            for (int i = 0; i < 2; i++) arm[i] = new Twin(Thing.TEDDY_ARM, at(0, -14, 9), 11, FRONT, 0, 0.38f, 0).bright(1);
            Eyes eyes = new Eyes(Color.fromRGB(0xFF2A2A), 0.9, 10.6, 5, 0.01, 0.9, 0.9, 0);
            double[] size = {1.4, 4, 8, 15}, far = {3, 4.4, 6.4, 9};
            int[] dark = {12, 22, 31};
            return k -> {
                if (k == -16) sound(Sound.BLOCK_NOTE_BLOCK_CHIME, 0.8, 0.7);
                if (k == 0) room.light(at(0, 4, 0), 13);
                int n = k < dark[0] ? 0 : k < dark[1] ? 1 : k < dark[2] ? 2 : 3;
                boolean off = false;
                for (int x : dark) off |= k >= x && k < x + 4;
                if (k >= 0) {
                    room.light(at(0, 4, 0), off ? 0 : 13);
                    room.light(at(0, 5, 5), off || n < 2 ? 0 : 8 + n * 2);
                    bear.bright(off ? 0 : 1);
                }
                for (int x : dark) if (k == x) {
                    sound(Sound.BLOCK_COPPER_BULB_TURN_OFF, 1, 0.6);
                    bear.size(size[n], 0).to(0, -0.2, far[n], 0);
                } else if (k == x + 4) {
                    sound(Sound.BLOCK_COPPER_BULB_TURN_ON, 1, 0.6);
                    sound(Sound.BLOCK_NOTE_BLOCK_CHIME, 0.8, 0.7 - n * 0.06);
                    shake(0.3 * n);
                }
                if (k < BEAT - 4) return;
                double lean = 0.3 * go(k, BEAT - 3, BEAT + 1), blow = go(k, BEAT - 4, BEAT - 1) * (1 - go(k, BEAT - 1, BEAT + 1));
                bear.turn(new Quaternionf().rotationX((float) lean).rotateY((float) (0.05 * Math.sin(k * 0.07))), 2);
                for (int i = 0; i < 2; i++) {
                    Location from = at((i == 0 ? -1 : 1) * 4.2, 7.4, 8), to = at((i == 0 ? -1 : 1) * 3.6, 0.2 + 12 * blow, 3.4);
                    Vector v = way(from, to);
                    arm[i].to(from, 2).turn(new Quaternionf().rotationTo(0f, -1f, 0f, (float) v.getX(), (float) v.getY(), (float) v.getZ()), 2);
                }
                if (k == BEAT) {
                    eyes.open(1, 2);
                    slam(2.8);
                    splash(-3.6, 3.4, 3);
                    splash(3.6, 3.4, 3);
                    sound(Sound.ENTITY_WARDEN_ROAR, 1, 0.5);
                    sound(Sound.BLOCK_WOOL_FALL, 1, 0.5);
                    room.light(at(0, 5, 5), 15);
                }
            };
        }

        /** Giant Steps: a foot of iron comes down far away. Then another one, closer. Then one right before them. */
        private Scene foot() {
            double[] side = {-5.2, 4.6, -0.6}, far = {14, 10.4, 5.8};
            int[] lands = {9, 24, BEAT};
            Twin[] foot = new Twin[3];
            for (int i = 0; i < 3; i++) foot[i] = stand(Thing.IRON_FOOT, side[i], 30, far[i], 12.5, 0.12 * (i == 1 ? -1 : 1)).bright(0.5 + 0.25 * i);
            return k -> {
                if (k == -20 || k == -6) {
                    slam(0.5);
                    ripple(0, 6, 1, 12, Color.WHITE, 14);
                }
                for (int i = 0; i < 3; i++) {
                    double up = k <= lands[i] ? mix(30, 0, fall(k, lands[i] - 8, lands[i])) : i < 2 ? 30 * go(k, lands[i] + 13, lands[i] + 28) : 0;
                    foot[i].to(side[i], up - 0.2, far[i], 2);
                    if (k == lands[i]) {
                        slam(1.3 + i * 0.8);
                        sound(Sound.BLOCK_ANVIL_LAND, 1, 0.5);
                        sound(Sound.ENTITY_IRON_GOLEM_STEP, 1, 0.5);
                        splash(side[i], far[i], 6 + i);
                        room.light(at(side[i] * 0.6, 4, far[i] - 4), 11 + i * 2);
                    }
                    if (i < 2 && k == lands[i] + 14) sound(Sound.BLOCK_PISTON_CONTRACT, 1, 0.5);
                }
                if (k == BEAT + 2) {
                    sound(Sound.BLOCK_BEACON_DEACTIVATE, 1, 0.6);
                    dust(Particle.CLOUD, -0.6, 2, 5, 30, 3, 0.6, 0.1);
                }
                if (k > BEAT && (k - BEAT) % 30 == 0) dust(Particle.CLOUD, some(2), 5, 5, 14, 0.6, 0.3, 0.1);
            };
        }

        /** Orbital Laser: a red dot moves over the water, and stops on them. It moves away again, a little. Then. */
        private Scene laser() {
            Twin orbiter = thing(Thing.ORBITER, 0, 30, 9, 9, new Quaternionf().rotationX(0.5f)).bright(1);
            Line aim = new Line(Color.fromRGB(0xFF2A2A), 235), beam = new Line(own, 215), core = new Line(Color.WHITE, 255);
            Pane dot = pane(Pic.DISC, 0, Color.fromRGB(0xFF2A2A), 0, 0, -8, 0, 0.02, 0);
            return k -> {
                if (k == -16 || k == -10 || k == -4) sound(Sound.BLOCK_NOTE_BLOCK_BIT, 0.7, 1.4);
                double up = mix(30, 12.6, go(k, 0, 24)) + 0.2 * Math.sin(k * 0.07);
                orbiter.to(0, up, 9, 3).turn(new Quaternionf().rotationX(0.45f).rotateY(k * 0.02f), 3);
                double u = go(k, 10, 28), away = go(k, 32, BEAT - 3), side = mix(-9, 0, u), far = mix(13, 0.4, u) + 5.2 * away;
                Location from = at(0, up - 1.6, 8.6), to = at(side, 0.05, far);
                if (k >= 10 && k < BEAT) {
                    aim.between(from, to, 0.1, 2);
                    if (k % 5 == 0) sound(Sound.BLOCK_NOTE_BLOCK_BIT, 0.8, k < 28 ? 1.2 : 1.8);
                    if (k == 28) ripple(0, 0.4, 0.4, 3, Color.fromRGB(0xFF2A2A), 10);
                }
                if (k == BEAT) {
                    dot.gone();
                    aim.between(at(0, -9, 5), at(0, -9.1, 5), 0.01, 1);
                    sound(Sound.BLOCK_BEACON_ACTIVATE, 1, 0.5);
                    sound(Sound.ENTITY_WARDEN_SONIC_BOOM, 1, 0.6);
                    sound(Sound.ENTITY_GENERIC_EXPLODE, 1, 0.5);
                    room.light(at(0, 4, 4), 15);
                    splash(0, 5.6, 8);
                }
                if (k >= BEAT) {
                    double wide = 3 * burst(k, BEAT, BEAT + 3) + 0.25 * Math.sin(k * 1.3);
                    beam.between(at(0, 24, 8.6), at(0, -0.2, 5.6), wide, 2);
                    core.between(at(0, 24, 8.6), at(0, -0.2, 5.6), wide * 0.5, 2);
                    if (k < BEAT + 24) shake(1.3);
                    if (k % 5 == 0) ripple(0, 5.6, 2, 15, k % 10 == 0 ? own : Color.WHITE, 12);
                    if (k % 2 == 0) dust(Particle.CLOUD, 0, 0.5, 5.6, 8, 1.6, 0.2, 0.12);
                    if (k % 12 == 0) sound(Sound.BLOCK_BEACON_AMBIENT, 1, 0.5);
                }
            };
        }

        // ------------------------------------------------------------------ the ones that nobody expects

        /** Between Worlds: a crack in the dark. Two hands come out of it and pull it open, and something looks through. */
        private Scene rift() {
            Pane tear = pane(Pic.TEAR, 0, own, 255, 0, 6, 9, 0.02, 0), hole = pane(Color.fromRGB(0x0A0014), 255, 0, 6, 8.95, 0.02, 0.02, 0);
            Twin[] hand = new Twin[2];
            for (int i = 0; i < 2; i++) hand[i] = stand(Thing.VOID_HAND, 0, -14, 8.6, 8.6, 0).bright(1);
            Twin eye = thing(Thing.VOID_EYE, 0, 6, 8.7, 0.02, FRONT).bright(1);
            List<Twin> shard = new ArrayList<>();
            for (int i = 0; i < 10; i++) shard.add(thing(Thing.VOID_SHARD, 0, -9, 8, 1 + 0.3 * (i % 4), yaw(i)).bright(1));
            return k -> {
                if (k == -18 || k == -9) sound(Sound.BLOCK_GLASS_BREAK, 0.6, 0.5);
                if (k == 2) {
                    tear.shape(1.8, 8, 0, 3);
                    sound(Sound.BLOCK_GLASS_BREAK, 1, 0.5);
                    sound(Sound.ITEM_TRIDENT_THUNDER, 0.6, 1.4);
                    shake(0.8);
                    room.light(at(0, 5, 6), 6);
                }
                if (k == 12) {
                    tear.shape(3.6, 12, 0, 4);
                    sound(Sound.BLOCK_GLASS_BREAK, 1, 0.5);
                    shake(0.8);
                }
                double pull = go(k, 24, BEAT), wide = mix(1.6, 10.4, pull);
                for (int i = 0; i < 2; i++) {
                    int dir = i == 0 ? -1 : 1;
                    double out = burst(k, 16 + i * 3, 22 + i * 3);
                    hand[i].to(dir * (wide * 0.42 + 0.4) + 0.08 * some(pull * (1 - go(k, BEAT, BEAT + 1))), mix(-14, 1.8, out), 8.2, 2).turn(new Quaternionf().rotationZ((float) (dir * (0.25 + 0.55 * pull))).rotateY(dir * -0.9f), 2);
                    if (k == 17 + i * 3) sound(Sound.ENTITY_WARDEN_TENDRIL_CLICKS, 1, 0.5);
                }
                if (k > 24 && k <= BEAT + 2) {
                    tear.shape(wide * 1.45, 12.4 + 4 * pull, 0, 2);
                    if (k % 5 == 0) {
                        sound(Sound.BLOCK_GRINDSTONE_USE, 0.6, 0.5);
                        shake(0.6 + pull);
                    }
                }
                if (k == BEAT) {
                    eye.size(11.6, 5);
                    sound(Sound.ENTITY_WITHER_SPAWN, 1, 0.6);
                    sound(Sound.BLOCK_END_PORTAL_SPAWN, 1, 0.5);
                    sound(Sound.BLOCK_GLASS_BREAK, 1, 0.5);
                    d().flash(at(0, 6, 7.6), other, 8f, 7);
                    shake(2.4);
                    room.light(at(0, 5, 5), 15);
                    ripple(0, 8, 2, 24, own, 18);
                }
                if (k >= BEAT) {
                    eye.to(0, 6.1 + 0.15 * Math.sin(k * 0.09), 8.4, 3).turn(yaw(k < BEAT + 16 ? 0.4 * Math.sin(k * 0.5) : 0.05 * Math.sin(k * 0.1)), 3);
                    for (int i = 0; i < shard.size(); i++) {
                        double w = i * TAU / shard.size() + k * 0.03, r = 9 * burst(k, BEAT, BEAT + 12) + 0.5 * Math.sin(k * 0.08 + i);
                        shard.get(i).to(Math.cos(w) * r, 6 + Math.sin(w) * r * 0.8, 8 - Math.sin(i * 2.1), 3).turn(along(new Vector(Math.cos(w), Math.sin(w), 0.2)).rotateZ(k * 0.05f), 3);
                    }
                }
            };
        }

        /** The Black Moon: there was only black. Now a part of it comes down. */
        private Scene blackMoon() {
            Pane rim = pane(Pic.ACCRETION, 0, own, 255, 0, 30, 15.2, 25, 0), light = pane(Pic.CORONA, 0, other, 200, 0, 30, 15.4, 22, 0);
            Twin moon = thing(Thing.BLACK_MOON, 0, 30, 14, 15, FRONT).bright(0.25);
            Twin[] chunk = new Twin[8];
            for (int i = 0; i < 8; i++) chunk[i] = thing(Thing.CHUNK, (i % 2 == 0 ? -1 : 1) * (4 + i * 0.8), -4, 7 + i % 4, 1.6 + 0.4 * (i % 3), yaw(i)).bright(0.9);
            return k -> {
                if (k == -20) sound(Sound.ENTITY_WARDEN_NEARBY_CLOSER, 1, 0.5);
                if (k == -6) sound(Sound.AMBIENT_CAVE, 1, 0.5);
                double u = go(k, 0, BEAT), up = mix(30, 9.6, u);
                moon.to(0, up, 14, 3).turn(yaw(k * 0.012).rotateX(0.2f), 3).bright(0.25 + 0.75 * go(k, 14, BEAT + 2));
                if (k >= 0 && k % 2 == 0) {
                    rim.to(0, up, 15.2, 3).shape(24, 24, k * 0.02, 2);
                    light.to(0, up, 15.4, 3).shape(29 + Math.sin(k * 0.2), 29 + Math.sin(k * 0.2), -k * 0.012, 2);
                }
                if (k >= 0) room.light(at(0, 6, 8), (int) (12 * go(k, 6, BEAT)));
                for (int i = 0; i < 8; i++) {
                    double rise = go(k, 14 + i * 2, 44 + i * 3), w = k * 0.012 + i;
                    chunk[i].to((i % 2 == 0 ? -1 : 1) * (4 + i * 0.8) * (1 - 0.15 * rise), mix(-4, 2 + i * 1.1, rise) + 0.3 * Math.sin(k * 0.08 + i), 7 + i % 4, 3).turn(yaw(w).rotateX((float) (0.3 * Math.sin(w * 2))), 3);
                    if (k == 17 + i * 2) splash((i % 2 == 0 ? -1 : 1) * (4 + i * 0.8), 7 + i % 4, 1.6);
                }
                if (k > 4 && k < BEAT && k % 8 == 0) {
                    sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1, 0.5);
                    shake(0.3 + 0.02 * k);
                }
                if (k == BEAT) {
                    sound(Sound.ENTITY_WITHER_SPAWN, 1, 0.5);
                    sound(Sound.ENTITY_WARDEN_SONIC_BOOM, 1, 0.5);
                    sound(Sound.ITEM_TRIDENT_THUNDER, 1, 0.5);
                    for (int i = 0; i < 4; i++) bolt(at(some(5), 6, 12), at((i - 1.5) * 4, 0.2, 7 + some(2)), i % 2 == 0 ? own : other, 2.6);
                    shake(3);
                    for (int i = 0; i < 3; i++) ripple(0, 9, 2 + i * 2, 20 + i * 4, i == 1 ? other : own, 16 + i * 4);
                    room.light(at(0, 5, 5), 15);
                }
                if (k > BEAT && k % 12 == 0) bolt(at(some(6), 4, 12), at(some(8), 0.2, 8 + some(3)), k % 24 == 0 ? own : other, 1.6);
            };
        }

        /** Ring of Fire: a small sun goes black over them, and fire comes up all around. */
        private Scene ringOfFire() {
            Pane crown = pane(Pic.CORONA, 0, own, 255, 0, 7.6, 10.2, 0.02, 0);
            Twin sun = thing(Thing.SUN, 0, 7.6, 10, 0.02, FRONT).bright(1), moon = thing(Thing.MOON, 9, 10, 9, 6.2, FRONT).bright(0);
            int many = 11;
            Twin[] arch = new Twin[many];
            for (int i = 0; i < many; i++) arch[i] = stand(Thing.SOLAR_ARCH, 0, 0, 7, 6, 0).bright(1).stretch(6, 0.02, 6, 0);
            return k -> {
                if (k == -14) sound(Sound.ITEM_FIRECHARGE_USE, 0.7, 0.5);
                if (k == 0) {
                    sun.size(6, 12);
                    sound(Sound.BLOCK_BEACON_ACTIVATE, 1, 0.5);
                }
                if (k >= 0) room.light(at(0, 5, 6), (int) (12 * go(k, 0, 12) * (1 - 0.7 * go(k, 20, 32)) + 10 * go(k, BEAT, BEAT + 3)));
                double u = go(k, 10, 32);
                sun.turn(yaw(k * 0.03), 3);
                moon.to(mix(12, 0, u), mix(10, 7.6, u), 8.6, 3).turn(yaw(-0.3 + 0.3 * u), 3).bright(k < 0 ? 0 : 0.5 * (1 - u));
                if (k == 32) {
                    crown.shape(13.4, 13.4, 0, 5);
                    sound(Sound.BLOCK_END_PORTAL_SPAWN, 0.6, 1);
                }
                if (k > 38 && k % 16 == 0) crown.shape(k % 32 == 0 ? 13.4 : 14.6, k % 32 == 0 ? 13.4 : 14.6, 0.2 * Math.sin(k), 16);
                for (int i = 0; i < many; i++) {
                    // (a ring around them, open where the camera is)
                    double w = Math.PI * (0.02 + 0.96 * i / (many - 1)), r = mix(8.6, 6.8, go(k, BEAT, BEAT + 40)), tall = k < BEAT - 2 ? 0.02 : (6.6 + 1.6 * Math.sin(k * 0.24 + i * 1.9)) * go(k, BEAT - 2, BEAT + 4);
                    arch[i].stretch(5, Math.max(0.02, tall), 5, 3).to(Math.cos(w) * r, -0.1, 0.4 + Math.sin(w) * r, 3).turn(yaw(-w + Math.PI / 2 + Math.PI), 3);
                }
                if (k == BEAT) {
                    slam(2);
                    sound(Sound.ENTITY_BLAZE_SHOOT, 1, 0.5);
                    sound(Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 1, 0.6);
                    d().flash(at(0, 7.6, 7), other, 6f, 6);
                    ripple(0, 4, 2, 20, own, 14);
                }
                if (k > BEAT && k % 2 == 0) dust(Particle.FLAME, 0, 1, 6.6, 6, 4, 1, 0.03);
            };
        }
    }
}

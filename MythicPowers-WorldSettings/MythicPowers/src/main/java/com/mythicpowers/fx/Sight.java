package com.mythicpowers.fx;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mythicpowers.power.Heads;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.BitSet;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Whether one of the 3D things abilities are made of hides the fight from somebody (3.1.0). Many of them are as big as a house and stand right where the
 * enemies are, so whoever they hit stood in the middle of them and saw nothing but their inside. ability.Moves asks this for everybody close by,
 * and whoever would see nothing else anymore doesn't see that thing until they are out of it.
 */
public final class Sight {

    private Sight() {}

    /** So many looks into the view of somebody, spread over the middle of their screen. */
    public static final int RAYS = 35;
    /** Only what is this close hides the rest. */
    private static final double REACH = 3;
    /** The things' shapes: which of the small cubes of their grid something is in. */
    private static final int N = 16;
    private static final Map<Heads.Thing, BitSet> SHAPES = new EnumMap<>(Heads.Thing.class);

    /** Reads the shapes out of the resource pack in the jar. Without it nothing is ever in the way. */
    public static void load(Plugin plugin) {
        SHAPES.clear();
        String folder = "assets/mythicpowers/models/item/prop/";
        try (InputStream in = plugin.getResource("sounds/MythicPowers-Resource-Pack.zip")) {
            if (in == null) return;
            ZipInputStream zip = new ZipInputStream(in);
            for (ZipEntry e; (e = zip.getNextEntry()) != null; ) {
                if (!e.getName().startsWith(folder) || !e.getName().endsWith(".json")) continue;
                Heads.Thing what;
                try {
                    what = Heads.Thing.valueOf(e.getName().substring(folder.length(), e.getName().length() - 5).toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException other) {
                    continue;
                }
                SHAPES.put(what, shape(JsonParser.parseString(new String(zip.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject()));
            }
        } catch (IOException | RuntimeException ex) {
            plugin.getLogger().log(Level.WARNING, "Couldn't read the shapes of MythicPowers' 3D things, so they are never hidden from who stands in them", ex);
        }
    }

    /** How many shapes it knows. */
    public static int known() { return SHAPES.size(); }

    private static BitSet shape(JsonObject model) {
        BitSet cells = new BitSet(N * N * N);
        if (!model.has("elements")) return cells;
        for (JsonElement one : model.getAsJsonArray("elements")) {
            JsonArray from = one.getAsJsonObject().getAsJsonArray("from"), to = one.getAsJsonObject().getAsJsonArray("to");
            int[] a = new int[3], b = new int[3];
            for (int i = 0; i < 3; i++) {
                double lo = from.get(i).getAsDouble() * N / 16, hi = to.get(i).getAsDouble() * N / 16;
                a[i] = Math.max(0, Math.min(N - 1, (int) Math.floor(lo + 1e-4)));
                b[i] = Math.max(a[i], Math.min(N - 1, (int) Math.ceil(hi - 1e-4) - 1));
            }
            for (int x = a[0]; x <= b[0]; x++) for (int y = a[1]; y <= b[1]; y++) cells.set((x * N + y) * N + a[2], (x * N + y) * N + b[2] + 1);
        }
        return cells;
    }

    /** Which of the looks of somebody end at this thing: a bit for each of them. at, turn, move and scale are those of its display. */
    public static long blocked(Heads.Thing what, Location at, Vector3f move, Quaternionf turn, Vector3f scale, Location eye) {
        BitSet cells = SHAPES.get(what);
        if (cells == null || eye.getWorld() != at.getWorld()) return 0;
        Vector3f start = new Vector3f((float) (eye.getX() - at.getX()), (float) (eye.getY() - at.getY()), (float) (eye.getZ() - at.getZ())).sub(move);
        double big = Math.max(scale.x, Math.max(scale.y, scale.z));
        if (start.length() > big * 0.87 + REACH) return 0;
        Quaternionf back = new Quaternionf(turn).invert();
        back.transform(start).div(scale).add(0.5f, 0.5f, 0.5f);
        double yaw = Math.toRadians(eye.getYaw()), pitch = Math.toRadians(eye.getPitch()), flat = Math.cos(pitch);
        Vector3f front = new Vector3f((float) (-Math.sin(yaw) * flat), (float) -Math.sin(pitch), (float) (Math.cos(yaw) * flat));
        Vector3f side = new Vector3f((float) -Math.cos(yaw), 0, (float) -Math.sin(yaw)), up = new Vector3f(side).cross(front);
        double step = Math.max(0.06, Math.min(0.25, Math.min(scale.x, Math.min(scale.y, scale.z)) / N * 0.7));
        int steps = (int) Math.min(48, Math.ceil(REACH / step));
        long hit = 0;
        for (int r = 0; r < RAYS; r++) {
            float w = (r % 7 - 3) * 0.27f, h = (r / 7 - 2) * 0.27f;
            Vector3f way = new Vector3f(front).add(side.x * w, side.y * w, side.z * w).add(up.x * h, up.y * h, up.z * h);
            back.transform(way).div(scale).mul((float) step);
            float x = start.x, y = start.y, z = start.z;
            for (int i = 0; i < steps; i++) {
                x += way.x;
                y += way.y;
                z += way.z;
                if (x < 0 || y < 0 || z < 0 || x >= 1 || y >= 1 || z >= 1) continue;
                if (!cells.get(((int) (x * N) * N + (int) (y * N)) * N + (int) (z * N))) continue;
                hit |= 1L << r;
                break;
            }
        }
        return hit;
    }
}

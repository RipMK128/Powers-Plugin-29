package com.mythicpowers.util;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.function.LongSupplier;

/**
 * The clock that key taps are counted with (3.1.0). A server that stood still for a moment makes up for it: it runs the ticks it missed one right after
 * the other. Counted in ticks, the third of a tenth of a second between two taps was over before the player could tap again, so three taps cast the
 * second and then the first ability instead of the ultimate. A beat is one tick, but never shorter than it is on a server without trouble.
 */
public final class Beat {

    private Beat() {}

    /** Ticks aren't all exactly 50 milliseconds long. */
    private static final long LEAST = 38_000_000L;

    /** The time in nanoseconds (the tests have a clock of their own). */
    public static LongSupplier clock = System::nanoTime;

    private static int beats;
    private static long last;

    /** Runs with the plugin. */
    public static void start(Plugin plugin) {
        last = clock.getAsLong() - LEAST;
        new BukkitRunnable() {
            @Override
            public void run() {
                long now = clock.getAsLong();
                if (now - last < LEAST) return;
                last = now;
                beats++;
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    /** Like Bukkit.getCurrentTick(): how many beats there were. */
    public static int now() { return beats; }

    /** Like runTaskLater: once, after so many beats. */
    public static BukkitTask after(Plugin plugin, long wait, Runnable what) {
        int began = beats;
        return new BukkitRunnable() {
            @Override
            public void run() {
                if (beats - began < wait) return;
                cancel();
                what.run();
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }
}

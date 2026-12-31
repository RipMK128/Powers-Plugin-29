package com.mythicpowers.gui;

import com.mythicpowers.MythicPowers;
import com.mythicpowers.power.Power;
import com.mythicpowers.power.Rarity;
import com.mythicpowers.util.Clients;
import com.mythicpowers.util.Text;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Starts and tracks the power rolls: the Trial (TrialRoll, 4.0.0). Players whose game can't show it get the same on their screen (TrialScreen).
 */
public final class RollManager {

    /** The longest a first roll waits for the resource pack, in ticks (the player may be reading the game's question). */
    private static final int PACK_WAIT = 1200;

    private final MythicPowers plugin;
    private final NamespacedKey walk, still;
    private final Map<UUID, RollAnimation> sessions = new HashMap<>();
    private final Map<UUID, Integer> pressed = new HashMap<>();

    public RollManager(MythicPowers plugin) {
        this.plugin = plugin;
        this.walk = new NamespacedKey(plugin, "roll-walk-speed");
        this.still = new NamespacedKey(plugin, "roll-stands-still");
    }

    public boolean isRolling(Player p) {
        return sessions.containsKey(p.getUniqueId());
    }

    /** Starts a normal spin that lands on a random power. */
    public boolean start(Player p) {
        return start(p, null);
    }

    /**
     * Starts the roll. The result is decided (and saved) up front so quitting or skipping mid-roll can't be abused.
     * @param forced the power the roll ends on (/power reroll set), or null for a random one
     * @return false if the roll could not start (already rolling, or powers are off in this world)
     */
    public boolean start(Player p, Power forced) {
        if (sessions.containsKey(p.getUniqueId())) return false;
        if (!plugin.powers().worldEnabled(p.getWorld())) {
            p.sendMessage(Text.msg(plugin.pluginOn() ? "Powers are disabled in this world, so you can't roll here."
                    : "MythicPowers is turned off on this server right now, so you can't roll.", NamedTextColor.RED));
            return false;
        }
        // (an admin rolls for somebody who just sees the film for an ability)
        plugin.engine().endFilm(p);
        // the power menu (for the power they are about to lose) closes before the roll
        Object top = p.getOpenInventory().getTopInventory().getHolder(false);
        if (top instanceof PowersGui.Holder) p.closeInventory();
        Power current = plugin.powers().get(p);
        // their very first power (not a reroll, and not a power that was taken out of the plugin)
        boolean first = current == null && plugin.powers().removedPower(p) == null;
        Power result = forced != null ? forced : plugin.powers().randomPower(current);
        plugin.powers().setRolling(p, true);
        plugin.powers().set(p, result);
        RollAnimation session = null;
        try {
            // 1.42.0: their game may not be able to show anything in the world (Bedrock, Java before 1.19.4): then it plays on the screen
            session = plugin.particleView().active(p) ? new TrialScreen(plugin, this, p, result) : new TrialRoll(plugin, this, p, result, first);
            sessions.put(p.getUniqueId(), session);
            hold(p);
            // its text is for the player who rolls (not for an admin whose command started it)
            try (Clients.View v = Clients.view(p)) {
                session.begin();
            }
        } catch (RuntimeException ex) {
            // 1.45.5: the roll's show broke while starting. Without this the player stayed "rolling" until they left:
            // frozen, unable to cast and unable to be hurt. Their new power is already saved, so they simply get it.
            plugin.getLogger().log(java.util.logging.Level.WARNING,
                    "The roll for " + p.getName() + " could not start, so they get their power right away", ex);
            sessions.remove(p.getUniqueId());
            release(p);
            if (session != null) {
                try {
                    session.stop();
                    session.cleanup();
                } catch (RuntimeException ignored) {
                    // half-built show: whatever it did spawn is removed with the other displays on shutdown
                }
            }
            plugin.powers().setRolling(p, false);
            p.sendMessage(Text.msg(net.kyori.adventure.text.Component.text("Your new power is ", NamedTextColor.GRAY)
                    .append(result.title()).append(net.kyori.adventure.text.Component.text("!", NamedTextColor.GRAY))));
            // (2.3.0: it still says its first words, like after a reveal)
            plugin.firstWords().meet(p, result);
        }
        return true;
    }

    /** The player sneaked while rolling: skip to the end, if roll.skippable allows it. They still get the same power. */
    public void skip(Player p) {
        RollAnimation s = sessions.get(p.getUniqueId());
        if (s != null && plugin.getConfig().getBoolean("roll.skippable", true)) s.skip();
    }

    /** The player clicked while rolling (roll.interactive): they strike a seal or a chain. It never changes which power they get. */
    public void press(Player p) {
        RollAnimation s = sessions.get(p.getUniqueId());
        if (s == null) return;
        // (one click can come in as two: a hit and a swing of the arm)
        int now = Bukkit.getCurrentTick();
        Integer last = pressed.put(p.getUniqueId(), now);
        if (last == null || now - last > 1 || now < last) s.press();
    }

    /**
     * Spins a player who has no power yet (roll.on-first-join), after a delay, but only once they
     * are standing in a world where powers are enabled. Called on join and when changing worlds.
     * A player whose power was taken out of the plugin always gets a new one, even with roll.on-first-join off. Nothing else about them
     * changes: they keep their kills, so what they had unlocked stays unlocked.
     * 2.1.0: it also waits until their game has the resource pack (or they said no to it): the powers' orbs are in it.
     */
    public void autoRollIfNeeded(Player p, long delayTicks) {
        autoRoll(p, delayTicks, PACK_WAIT);
    }

    private void autoRoll(Player p, long delayTicks, int patience) {
        boolean lostPower = plugin.powers().removedPower(p) != null;
        if (!lostPower && !plugin.getConfig().getBoolean("roll.on-first-join", true)) return;
        if (plugin.powers().has(p) || isRolling(p) || !plugin.powers().canUse(p)) return;
        if (!plugin.powers().worldEnabled(p.getWorld())) return;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!p.isOnline() || plugin.powers().has(p) || isRolling(p)) return;
            if (!plugin.powers().worldEnabled(p.getWorld())) return;
            if (p.isDead()) {
                // 2.7.0: they look at the "You died!" screen: the roll waits until they are back
                autoRoll(p, 20L, patience);
                return;
            }
            if (patience > 0 && plugin.sounds().pending(p)) {
                autoRoll(p, 20L, patience - 20);
                return;
            }
            if (patience > 0 && patience < PACK_WAIT) {
                // (3.1.0: the pack is loaded, but its red screen is only just fading away: until 3.0.0 nobody saw how their first roll began)
                autoRoll(p, 40L, 0);
                return;
            }
            String removed = plugin.powers().removedPower(p);
            if (removed != null) {
                p.sendMessage(Text.msg("Your power, " + removed + ", isn't in MythicPowers anymore. You get a new one for free, and you keep "
                        + "all your kills!", NamedTextColor.GOLD));
            }
            start(p);
        }, Math.max(1, delayTicks));
    }

    /** "1 in 13" (or "42%" for what is common): how likely this rarity is right now, or "" if nobody can get it. */
    String oneIn(Rarity r) {
        double c = 0;
        for (Power p : Power.values()) if (p.rarity() == r) c += plugin.powers().chance(p);
        return c <= 0 ? "" : c > 0.22 ? Math.round(c * 100) + "%" : "1 in " + String.format(Locale.US, "%,d", Math.max(1L, Math.round(1 / c)));
    }

    /**
     * The powers that a player sees break in the Trial: all of them others than theirs, no two the same, and one of the rarest is always among the last,
     * so that it hurts a little. Only powers that this server gives out are there.
     */
    List<Power> others(Power result, int many) {
        List<Power> all = new ArrayList<>();
        for (Power p : Power.values()) if (p != result && plugin.powers().chance(p) > 0) all.add(p);
        if (all.isEmpty()) for (Power p : Power.values()) if (p != result) all.add(p);
        Collections.shuffle(all);
        List<Power> out = new ArrayList<>();
        // two common ones, and then one of every rarity, as far as there are any (VoidBorn: once in a while)
        Rarity[] want = {Rarity.COMMON, Rarity.RARE, Rarity.COMMON, Rarity.EPIC, Rarity.LEGENDARY, Math.random() < 0.12 ? Rarity.SECRET : Rarity.MYTHIC};
        for (Rarity r : want) {
            if (out.size() >= many) break;
            for (Power p : all) {
                if (p.rarity() != r || out.contains(p)) continue;
                out.add(p);
                break;
            }
        }
        for (Power p : all) if (out.size() < many && !out.contains(p)) out.add(0, p);
        return out;
    }

    void finished(Player p) {
        sessions.remove(p.getUniqueId());
        pressed.remove(p.getUniqueId());
        release(p);
    }

    // ------------------------------------------------------------------ they stand still

    /**
     * Who rolls stands still (3.1.0). Their own game knows that they can't walk or jump, so nothing pulls them back: until 3.0.0 the server put them back
     * at every step, and on a server far away their whole view shook. A walking speed of 0 doesn't change the field of view like Slowness does.
     * What they had is written down in their player data, so even after a crash in the middle of a roll they can walk again when they join.
     */
    private void hold(Player p) {
        var data = p.getPersistentDataContainer();
        if (!data.has(walk, PersistentDataType.FLOAT)) data.set(walk, PersistentDataType.FLOAT, p.getWalkSpeed());
        p.setWalkSpeed(0f);
        AttributeInstance jump = p.getAttribute(Attribute.JUMP_STRENGTH);
        if (jump != null && jump.getModifier(still) == null) jump.addTransientModifier(new AttributeModifier(still, -1, AttributeModifier.Operation.MULTIPLY_SCALAR_1));
    }

    /** They can walk and jump again, as fast as before the roll. */
    public void release(Player p) {
        var data = p.getPersistentDataContainer();
        Float before = data.get(walk, PersistentDataType.FLOAT);
        if (before == null) return;
        data.remove(walk);
        // (unless something else gave them a speed in the meantime)
        if (p.getWalkSpeed() == 0f) p.setWalkSpeed(Math.max(-1f, Math.min(1f, before)));
        AttributeInstance jump = p.getAttribute(Attribute.JUMP_STRENGTH);
        if (jump != null) jump.removeModifier(still);
    }

    public void onQuit(Player p) {
        RollAnimation s = sessions.remove(p.getUniqueId());
        pressed.remove(p.getUniqueId());
        if (s != null) {
            s.stop();
            s.cleanup();
        }
        release(p);
        plugin.powers().setRolling(p, false);
    }

    public void shutdown() {
        for (RollAnimation s : new ArrayList<>(sessions.values())) {
            s.stop();
            s.cleanup();
            release(s.player());
            plugin.powers().setRolling(s.player(), false);
        }
        sessions.clear();
    }
}

/**
 * One power roll being shown to a player (RollManager keeps one per player). The power itself is already decided and saved before it starts; the
 * animation only shows it: TrialRoll in the world, or TrialScreen on the screen of a player whose game can't show that.
 */
interface RollAnimation {

    /** Faces the player toward open space, builds the scene and starts ticking. */
    void begin();

    /** Stops ticking (safe to call more than once). */
    void stop();

    /** Removes everything it put in the world and gives the player's screen back (boss bar, sky). */
    void cleanup();

    Player player();

    /** The player asked to skip (they sneaked, roll.skippable): jump to the end. */
    void skip();

    /** The player clicked while rolling (roll.interactive): they strike what is there. */
    void press();
}

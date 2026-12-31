package com.mythicpowers.gui;

import com.mythicpowers.MythicPowers;
import com.mythicpowers.fx.Fx;
import com.mythicpowers.fx.Sounds;
import com.mythicpowers.power.Power;
import com.mythicpowers.power.Rarity;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Color;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

/**
 * The Trial (TrialRoll) for players whose game can't show it in the world: Bedrock Edition and Java before 1.19.4 (ParticleView). It plays in the
 * middle of their screen, by the same rules: seven powers, six of them break, the last one has three chains, and then its light climbs from
 * rarity to rarity until its name can be read.
 */
final class TrialScreen extends BukkitRunnable implements RollAnimation {

    private enum Phase { RISE, READY, STRUCK, CHAINS, CLIMB, NAME, LOCKED }

    private static final TextColor SEAL = TextColor.color(0xFFE9AE), GONE = TextColor.color(0x3A3547), CHAIN = TextColor.color(0x9AA3B4);

    private final MythicPowers plugin;
    private final RollManager manager;
    private final Player player;
    private final Power result;
    private final List<Power> lost;
    private final boolean interactive;
    private final boolean skippable;

    private Phase phase = Phase.RISE;
    private int tick, broken, chains = TrialRoll.CHAINS, letters;
    private Rarity shown;

    TrialScreen(MythicPowers plugin, RollManager manager, Player player, Power result) {
        this.plugin = plugin;
        this.manager = manager;
        this.player = player;
        this.result = result;
        this.lost = manager.others(result, TrialRoll.SEVEN - 1);
        this.interactive = plugin.getConfig().getBoolean("roll.interactive", true);
        this.skippable = plugin.getConfig().getBoolean("roll.skippable", true);
    }

    @Override
    public Player player() { return player; }

    @Override
    public void begin() {
        sound(Sound.ENTITY_WARDEN_HEARTBEAT, 1f, 0.6f);
        runTaskTimer(plugin, 1L, 1L);
    }

    @Override
    public void press() {
        if (!interactive || tick < 2) return;
        if (phase == Phase.READY) strike();
        else if (phase == Phase.CHAINS) unchain();
    }

    /** Sneaking (roll.skippable): their power right away. */
    @Override
    public void skip() {
        if (phase != Phase.LOCKED && phase != Phase.RISE) lock();
    }

    @Override
    public void run() {
        if (!player.isOnline()) {
            stop();
            manager.finished(player);
            return;
        }
        tick++;
        switch (phase) {
            case RISE -> {
                int n = tick / 5;
                if (tick % 5 == 1 && n < TrialRoll.SEVEN) {
                    show(Component.text("◆ ".repeat(n + 1).trim(), SEAL), Component.text("Seven powers heard you. One is yours.", NamedTextColor.GRAY));
                    sound(Sound.BLOCK_END_PORTAL_FRAME_FILL, 0.8f, 0.6f + 0.1f * n);
                }
                if (tick >= 42) ready();
            }
            case READY -> {
                // (shown again every second, so that it stays)
                if (tick % 20 == 1) seals(null);
                if (tick >= (interactive ? 60 : 9)) strike();
            }
            case STRUCK -> {
                if (tick >= 15) ready();
            }
            case CHAINS -> {
                if (tick % 20 == 1) last();
                if (tick >= (interactive ? 60 : 9)) unchain();
            }
            case CLIMB -> {
                if (tick % 5 == 0) sound(Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 0.8f, 0.6f + tick * 0.02f);
                if (tick >= 16 + 3 * shown.ordinal()) {
                    if (shown == result.rarity()) name();
                    else turn(Rarity.values()[shown.ordinal() + 1]);
                }
            }
            case NAME -> {
                if (tick % 4 != 0) return;
                letters++;
                word();
                sound(Sound.BLOCK_NOTE_BLOCK_HAT, 0.9f, Math.min(2f, 0.7f + 0.1f * letters));
                if (letters >= result.displayName().length()) lock();
            }
            case LOCKED -> {
                if (tick >= 34) finish();
            }
        }
        if (phase != Phase.LOCKED && phase != Phase.NAME && tick % 10 == 0) {
            player.sendActionBar(Component.text(interactive ? "Click to strike" : "The trial", SEAL).append(Component.text(skippable ? "   (sneak to skip)" : "", NamedTextColor.DARK_GRAY)));
        }
    }

    private void enter(Phase to) {
        phase = to;
        tick = 0;
    }

    private void ready() {
        if (broken < TrialRoll.SEVEN - 1) {
            enter(Phase.READY);
            seals(null);
            return;
        }
        enter(Phase.CHAINS);
        last();
        sound(Sound.BLOCK_CHAIN_PLACE, 1f, 0.7f);
    }

    /** The seven of them, and the one that has just broken. */
    private void seals(Power was) {
        int left = TrialRoll.SEVEN - broken;
        Component row = Component.text("◆ ".repeat(left).trim(), SEAL).append(Component.text(" ◇".repeat(broken), GONE));
        show(row, was != null ? Component.text(was.displayName() + " broke.", was.theme().text()) : Component.text(interactive ? "Click! One of them won't break." : "One of them won't break.", NamedTextColor.GRAY));
    }

    private void strike() {
        Power was = lost.get(broken % lost.size());
        broken++;
        enter(Phase.STRUCK);
        seals(was);
        sound(Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.8f, 1.1f);
        sound(Sound.BLOCK_GLASS_BREAK, 0.9f, 0.6f + 0.05f * broken);
        ring(was.theme().text(), 1.4 + 0.1 * broken);
    }

    /** The last one, with its chains. */
    private void last() {
        Component c = Component.text("⛓ ".repeat(chains), CHAIN);
        show(c.append(Component.text("◆", SEAL).decoration(TextDecoration.BOLD, true)).append(Component.text(" ⛓".repeat(chains), CHAIN)), Component.text(interactive ? "It's yours. Break its chains!" : "It's yours.", NamedTextColor.GRAY));
    }

    private void unchain() {
        chains--;
        sound(Sound.BLOCK_ANVIL_LAND, 0.7f, 1.2f - 0.2f * chains);
        ring(SEAL, 2.4 - 0.4 * chains);
        if (chains <= 0) {
            turn(Rarity.COMMON);
            return;
        }
        enter(Phase.CHAINS);
        last();
    }

    private void turn(Rarity r) {
        enter(Phase.CLIMB);
        shown = r;
        show(Component.text("★ " + r.label().toUpperCase(Locale.ROOT) + " ★", r.color()).decoration(TextDecoration.BOLD, true), Component.text(manager.oneIn(r), NamedTextColor.GRAY));
        sound(Sound.BLOCK_NOTE_BLOCK_BELL, 0.9f, 0.6f + 0.18f * r.ordinal());
        sound(Sound.ITEM_MACE_SMASH_GROUND_HEAVY, 0.8f, 1.2f - 0.1f * r.ordinal());
        ring(r.color(), 1.8 + 0.3 * r.ordinal());
    }

    private void name() {
        enter(Phase.NAME);
        letters = 0;
        word();
        sound(Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1f, 0.6f);
    }

    /** Its name, as much of it as can be read already. */
    private void word() {
        String name = result.displayName().toUpperCase(Locale.ROOT);
        TextComponent.Builder b = Component.text();
        for (int i = 0; i < name.length(); i++) b.append(i < letters ? Component.text(String.valueOf(name.charAt(i)), result.rarity().color()).decoration(TextDecoration.BOLD, true) : Component.text("?", GONE).decoration(TextDecoration.BOLD, true));
        show(b.build(), result.rarity().display());
    }

    private void lock() {
        enter(Phase.LOCKED);
        player.showTitle(Title.title(Component.text("✦ " + result.displayName() + " ✦", result.theme().text()).decoration(TextDecoration.BOLD, true), result.rarity().display(),
                Title.Times.times(Duration.ZERO, Duration.ofMillis(2500), Duration.ofMillis(300))));
        sound(Sound.BLOCK_ANVIL_LAND, 0.4f, 0.7f);
        sound(Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1f);
        ring(result.theme().text(), 2.6);
        player.sendActionBar(Component.empty());
    }

    private void show(Component title, Component under) {
        player.showTitle(Title.title(title, under, Title.Times.times(Duration.ZERO, Duration.ofMillis(1500), Duration.ZERO)));
    }

    private void ring(TextColor c, double r) {
        Fx.ring(player.getLocation().add(0, 0.1, 0), Fx.up(), r, 24, broken * 0.4, Color.fromRGB(c.value()), 1.3f);
    }

    private void sound(Sound s, float volume, float pitch) { Sounds.playTo(player, s, volume, Math.max(0.5f, Math.min(2f, pitch))); }

    private void finish() {
        stop();
        cleanup();
        manager.finished(player);
        plugin.powers().setRolling(player, false);
        Reveal.play(plugin, player, result, true);
    }

    @Override
    public void stop() {
        try {
            cancel();
        } catch (IllegalStateException ignored) {
            // it never started
        }
    }

    /** Nothing was put into the world; the line over the hotbar is given back. */
    @Override
    public void cleanup() {
        if (player.isOnline()) player.sendActionBar(Component.empty());
    }
}

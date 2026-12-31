package com.mythicpowers.command;

import com.mythicpowers.MythicPowers;
import com.mythicpowers.combat.Trust;
import com.mythicpowers.config.ConfigCheck;
import com.mythicpowers.fx.Orbit;
import com.mythicpowers.fx.SoundPack;
import com.mythicpowers.gui.Reveal;
import com.mythicpowers.power.AbilitySpec;
import com.mythicpowers.power.Combo;
import com.mythicpowers.power.Heads;
import com.mythicpowers.power.Power;
import com.mythicpowers.power.PowerManager;
import com.mythicpowers.power.Rarity;
import com.mythicpowers.stats.Stats;
import com.mythicpowers.util.Clients;
import com.mythicpowers.util.Keys;
import com.mythicpowers.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class PowerCommand implements CommandExecutor, TabCompleter {

    private static final String ADMIN = "mythicpowers.admin";
    private static final List<String> PLAYER_SUBS = List.of("help", "info", "list", "cast", "chat", "keybinds", "trust", "untrust",
            "trusted", "hud", "orbs", "particles", "roll", "recipe", "pack", "version", "stats", "top", "intro");
    private static final List<String> ADMIN_SUBS = List.of("reroll", "set", "reset", "resetcd", "kills", "reload",
            "settings", "givecard", "config", "plugin");
    private static final List<String> PLUGIN_ACTIONS = List.of("on", "off", "toggle", "status");
    private static final String PLUGIN_OFF = "MythicPowers is turned off on this server right now.";
    private static final List<String> SETTINGS_ACTIONS = List.of("enable", "disable", "toggle", "list");
    private static final String NO_USE = "You don't have permission to use powers.";

    private final MythicPowers plugin;

    public PowerCommand(MythicPowers plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // everything it shows a player is made for their own game (1.42.0): key names on Bedrock, icons it can show
        try (Clients.View v = Clients.viewOf(sender)) {
            return handle(sender, command, label, args);
        }
    }

    private boolean handle(CommandSender sender, Command command, String label, String[] args) {
        // MythicPowers is turned off (/power plugin off): only admins can still use /power, to turn it back on
        if (!plugin.pluginOn() && !sender.hasPermission(ADMIN)) {
            sender.sendMessage(Text.msg(PLUGIN_OFF, NamedTextColor.RED));
            return true;
        }
        if (args.length == 0) {
            if (!(sender instanceof Player p)) {
                help(sender, "");
                return true;
            }
            if (!plugin.powers().canUse(p) && plugin.pluginOn()) {
                sender.sendMessage(Text.msg(NO_USE, NamedTextColor.RED));
                return true;
            }
            if (plugin.rolls().isRolling(p)) return true;
            if (!plugin.powers().worldEnabled(p.getWorld())) {
                sender.sendMessage(Text.msg(plugin.powers().offReason(p.getWorld()), NamedTextColor.RED));
                // admins still get their settings menu here (that's where powers are turned back on)
                if (p.hasPermission(ADMIN)) {
                    if (!plugin.pluginOn()) pluginStatus(p);
                    plugin.configGui().open(p, "", 0);
                }
                return true;
            }
            if (!plugin.powers().has(p)) plugin.rolls().start(p);
            else plugin.gui().openMain(p);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        // (2.9.2: one letter more or less doesn't matter. It was /power orb until then)
        if (sub.equals("orb")) sub = "orbs";
        else if (sub.equals("particle")) sub = "particles";
        else if (sub.equals("talk")) sub = "chat";
        else if (sub.equals("codex")) sub = "list";
        // every player command except help needs mythicpowers.use (admin commands check mythicpowers.admin)
        if (sender instanceof Player user && PLAYER_SUBS.contains(sub) && !sub.equals("help")
                && !plugin.powers().canUse(user)) {
            sender.sendMessage(Text.msg(NO_USE, NamedTextColor.RED));
            return true;
        }
        switch (sub) {
            case "help" -> help(sender, args.length >= 2 ? args[1].toLowerCase(Locale.ROOT) : "");
            case "chat" -> {
                // 4.0.0: /power chat ember how are you
                Player p = requirePlayer(sender);
                if (p != null) plugin.chat().run(p, Arrays.copyOfRange(args, 1, args.length));
            }
            case "info" -> {
                if (args.length >= 2) {
                    // 2.7.0: any power, by its name
                    Power asked = Power.fromId(args[1]);
                    if (asked == null) sender.sendMessage(Text.msg(noPower(args[1]), NamedTextColor.RED));
                    else Reveal.card(sender instanceof Player p ? p : null, asked).forEach(sender::sendMessage);
                    return true;
                }
                Player p = requirePlayer(sender);
                if (p == null) return true;
                Power power = plugin.powers().get(p);
                if (power == null) sender.sendMessage(Text.msg("You don't have a power yet. Use /power roll", NamedTextColor.RED));
                else Reveal.card(p, power).forEach(sender::sendMessage);
            }
            // (4.0.0: with 40 powers it is too much for the chat, so a player gets the menu with all of them. /power list chat: like before)
            case "list" -> {
                if (sender instanceof Player p && !(args.length >= 2 && args[1].equalsIgnoreCase("chat"))) {
                    if (!plugin.rolls().isRolling(p)) plugin.gui().openCodex(p);
                } else list(sender);
            }
            case "recipe" -> {
                Player p = requirePlayer(sender);
                if (p == null) return true;
                plugin.rerollCard().openRecipe(p);
            }
            case "cast" -> {
                Player p = requirePlayer(sender);
                if (p == null) return true;
                Power own = plugin.powers().get(p);
                String usage = "Usage: /power cast <1-" + (own != null ? own.abilityCount() : 3) + ">";
                if (args.length < 2) {
                    sender.sendMessage(Text.msg(usage, NamedTextColor.RED));
                    return true;
                }
                try {
                    int slot = Integer.parseInt(args[1]);
                    // (2.7.0: a slot that doesn't exist was no answer at all)
                    if (slot >= 1 && slot <= (own != null ? own.abilityCount() : 3)) plugin.powers().cast(p, slot);
                    else sender.sendMessage(Text.msg(usage, NamedTextColor.RED));
                } catch (NumberFormatException ex) {
                    sender.sendMessage(Text.msg(usage, NamedTextColor.RED));
                }
            }
            case "intro" -> intro(sender, args);
            case "plugin" -> {
                if (!admin(sender)) return true;
                // /power plugin on|off|toggle|status: the whole plugin, for everyone, without removing it from the server
                String action = args.length >= 2 ? args[1].toLowerCase(Locale.ROOT) : "status";
                Boolean want = switch (action) {
                    case "on", "enable" -> Boolean.TRUE;
                    case "off", "disable" -> Boolean.FALSE;
                    case "toggle" -> !plugin.pluginOn();
                    default -> null;
                };
                if (want == null) {
                    pluginStatus(sender);
                    return true;
                }
                if (want == plugin.pluginOn()) {
                    sender.sendMessage(Text.msg("MythicPowers is already " + (want ? "ON." : "OFF."), NamedTextColor.GRAY));
                    return true;
                }
                plugin.setPluginOn(want);
                sender.sendMessage(Text.msg(Component.text("MythicPowers is now ", NamedTextColor.GRAY)
                        .append(want ? Component.text("ON", NamedTextColor.GREEN).decoration(TextDecoration.BOLD, true)
                                : Component.text("OFF", NamedTextColor.RED).decoration(TextDecoration.BOLD, true))
                        .append(Component.text(want
                                ? ". Everyone's powers, passives and keys work again."
                                : ". Nobody can use powers until you turn it back on with /power plugin on. "
                                + "Players keep their power and kills.", NamedTextColor.GRAY))));
                plugin.warnIfUnsaved(sender);
            }
            case "keybinds", "keys" -> {
                Player p = requirePlayer(sender);
                if (p == null) return true;
                // "keys" is a short way to type it, so it isn't in PLAYER_SUBS: check the permission here
                if (!plugin.powers().canUse(p)) {
                    sender.sendMessage(Text.msg(NO_USE, NamedTextColor.RED));
                    return true;
                }
                keybinds(p);
            }
            case "trust" -> {
                Player p = requirePlayer(sender);
                if (p == null) return true;
                if (!plugin.trust().enabled()) {
                    sender.sendMessage(Text.msg("Trusting players is turned off on this server.", NamedTextColor.RED));
                    return true;
                }
                if (args.length < 2) {
                    // no name: the Trusted Players menu (the spin wheel is an open menu, so not while rolling)
                    if (!plugin.rolls().isRolling(p)) plugin.gui().openTrust(p, 0);
                    return true;
                }
                OfflinePlayer target = Trust.find(args[1]);
                if (target == null) {
                    sender.sendMessage(Text.msg("Nobody called " + args[1] + " has played on this server.", NamedTextColor.RED));
                    return true;
                }
                plugin.trust().trust(p, target);
            }
            case "untrust" -> {
                Player p = requirePlayer(sender);
                if (p == null) return true;
                if (args.length < 2) {
                    sender.sendMessage(Text.msg("Usage: /power untrust <player>  (see who you trust: /power trusted)", NamedTextColor.RED));
                    return true;
                }
                // a name on their own list first, so it also works for someone the server no longer knows by name
                UUID id = null;
                for (UUID trusted : plugin.trust().trusted(p)) {
                    if (Trust.name(trusted).equalsIgnoreCase(args[1])) {
                        id = trusted;
                        break;
                    }
                }
                if (id == null) {
                    OfflinePlayer target = Trust.find(args[1]);
                    if (target != null) id = target.getUniqueId();
                }
                if (id == null) {
                    sender.sendMessage(Text.msg("You don't trust anyone called " + args[1] + ". See who you trust: /power trusted",
                            NamedTextColor.RED));
                    return true;
                }
                plugin.trust().untrust(p, id);
            }
            case "trusted" -> {
                Player p = requirePlayer(sender);
                if (p == null) return true;
                trusted(p);
            }
            case "pack", "sounds" -> {
                // "sounds" was its name until 2.0.0, so it isn't in PLAYER_SUBS anymore: check the permission here
                if (sender instanceof Player p && !plugin.powers().canUse(p)) {
                    sender.sendMessage(Text.msg(NO_USE, NamedTextColor.RED));
                    return true;
                }
                pack(sender);
            }
            case "stats" -> stats(sender, args);
            case "top" -> top(sender, args);
            case "version" -> version(sender, args);
            case "hud" -> {
                Player p = requirePlayer(sender);
                if (p == null) return true;
                if (args.length >= 2 && args[1].equalsIgnoreCase("keys")) {
                    // 2.7.0: the keys under the skill bar's tiles, for whoever knows them by heart
                    boolean keys = !plugin.powers().hudKeys(p);
                    plugin.powers().setHudKeys(p, keys);
                    sender.sendMessage(Text.msg("Your skill bar shows " + (keys ? "your keys." : "no keys anymore."),
                            keys ? NamedTextColor.GREEN : NamedTextColor.GRAY));
                    return true;
                }
                Boolean on = onOff(args, 1, plugin.powers().hudEnabled(p));
                if (on == null) {
                    sender.sendMessage(Text.msg("Usage: /power hud on, /power hud off or /power hud keys", NamedTextColor.RED));
                    return true;
                }
                plugin.powers().setHud(p, on);
                sender.sendMessage(Text.msg("Skill bar " + (on ? "on" : "off") + ".", on ? NamedTextColor.GREEN : NamedTextColor.GRAY));
            }
            case "orbs" -> {
                Player p = requirePlayer(sender);
                if (p != null) orbs(p, args);
            }
            case "particles" -> {
                // 2.9.2: every player chooses for themselves whether light floats around them
                Player p = requirePlayer(sender);
                if (p == null) return true;
                Boolean on = onOff(args, 1, plugin.powers().particles(p));
                if (on == null) {
                    sender.sendMessage(Text.msg("Usage: /power particles on or /power particles off", NamedTextColor.RED));
                    return true;
                }
                plugin.powers().setParticles(p, on);
                sender.sendMessage(on ? Text.msg("Particles ON: light floats around you, everybody sees it. /power particles off takes it away.", NamedTextColor.GREEN)
                        : Text.msg("Particles OFF: nothing floats around you. Your abilities look the same. /power particles on brings it back.", NamedTextColor.GRAY));
            }
            case "roll" -> {
                Player p = requirePlayer(sender);
                if (p == null) return true;
                if (plugin.powers().has(p)) {
                    sender.sendMessage(Text.msg("You already have a power! Use a Reverse Card (or ask an admin) to reroll.", NamedTextColor.RED));
                } else {
                    plugin.rolls().start(p);
                }
            }
            case "reroll" -> {
                if (!admin(sender)) return true;
                // /power reroll set <player> <power>: the wheel spins as usual, but lands on the power you pick
                boolean rigged = args.length >= 2 && args[1].equalsIgnoreCase("set");
                Power forced = null;
                Player target;
                if (rigged) {
                    if (args.length < 4) {
                        sender.sendMessage(Text.msg("Usage: /power reroll set <player> <power>", NamedTextColor.RED));
                        return true;
                    }
                    target = Bukkit.getPlayerExact(args[2]);
                    forced = Power.fromId(args[3]);
                    if (target == null || forced == null) {
                        sender.sendMessage(Text.msg(target == null ? notOnline(args[2]) : noPower(args[3]), NamedTextColor.RED));
                        return true;
                    }
                } else {
                    target = args.length >= 2 ? Bukkit.getPlayerExact(args[1]) : (sender instanceof Player p ? p : null);
                    if (target == null) {
                        sender.sendMessage(Text.msg("Player not found. Usage: /power reroll [player]", NamedTextColor.RED));
                        return true;
                    }
                }
                if (plugin.rolls().isRolling(target)) {
                    sender.sendMessage(Text.msg(target.getName() + " is already rolling.", NamedTextColor.RED));
                    return true;
                }
                if (target.isDead()) {
                    sender.sendMessage(Text.msg(target.getName() + " is dead right now, try again when they are back.", NamedTextColor.RED));
                    return true;
                }
                if (!plugin.powers().worldEnabled(target.getWorld())) {
                    sender.sendMessage(Text.msg(plugin.pluginOn() ? target.getName() + " is in " + target.getWorld().getName()
                            + ", where powers are disabled. They can't roll there."
                            : "MythicPowers is turned off, so nobody can roll. Turn it on with /power plugin on.", NamedTextColor.RED));
                    return true;
                }
                if (plugin.rolls().start(target, forced)) {
                    if (forced == null) {
                        sender.sendMessage(Text.msg("Rerolling " + target.getName() + "'s power...", NamedTextColor.GREEN));
                    } else {
                        sender.sendMessage(Text.msg(Component.text("Rerolling " + target.getName()
                                + "'s power. The roll will end on ", NamedTextColor.GREEN).append(forced.title())));
                    }
                }
            }
            case "set" -> {
                if (!admin(sender)) return true;
                if (args.length < 3) {
                    sender.sendMessage(Text.msg("Usage: /power set <player> <power>", NamedTextColor.RED));
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                Power power = Power.fromId(args[2]);
                if (target == null || power == null) {
                    sender.sendMessage(Text.msg(target == null ? notOnline(args[1]) : noPower(args[2]), NamedTextColor.RED));
                    return true;
                }
                if (plugin.rolls().isRolling(target)) {
                    sender.sendMessage(Text.msg(target.getName() + " is rolling right now, try again in a moment.", NamedTextColor.RED));
                    return true;
                }
                plugin.powers().set(target, power);
                if (plugin.powers().worldEnabled(target.getWorld())) {
                    Reveal.play(plugin, target, power, false);
                } else {
                    target.sendMessage(Text.msg(Component.text("Your power is now ", NamedTextColor.GRAY).append(power.title())
                            .append(Component.text(plugin.pluginOn() ? ". It works in worlds where powers are enabled."
                                    : ". It works once MythicPowers is turned back on.", NamedTextColor.GRAY))));
                }
                sender.sendMessage(Text.msg(Component.text("Set " + target.getName() + "'s power to ", NamedTextColor.GREEN).append(power.title())));
            }
            case "reset" -> {
                if (!admin(sender)) return true;
                Player target = args.length >= 2 ? Bukkit.getPlayerExact(args[1]) : null;
                if (target == null) {
                    sender.sendMessage(Text.msg("Usage: /power reset <player>", NamedTextColor.RED));
                    return true;
                }
                if (plugin.rolls().isRolling(target)) {
                    // the spin already saved its result; removing it now would show them a power they don't have
                    sender.sendMessage(Text.msg(target.getName() + " is rolling right now, try again in a moment.", NamedTextColor.RED));
                    return true;
                }
                plugin.powers().set(target, null);
                sender.sendMessage(Text.msg("Removed " + target.getName() + "'s power. They can /power roll again.", NamedTextColor.GREEN));
                target.sendMessage(Text.msg("Your power was removed. Type /power roll to spin again!", NamedTextColor.YELLOW));
            }
            case "resetcd" -> {
                if (!admin(sender)) return true;
                Player target = args.length >= 2 ? Bukkit.getPlayerExact(args[1]) : (sender instanceof Player p ? p : null);
                if (target == null) {
                    sender.sendMessage(Text.msg("Player not found.", NamedTextColor.RED));
                    return true;
                }
                plugin.powers().resetCooldowns(target);
                sender.sendMessage(Text.msg("Reset cooldowns for " + target.getName() + ".", NamedTextColor.GREEN));
            }
            case "kills" -> {
                if (!admin(sender)) return true;
                Player target = args.length >= 2 ? Bukkit.getPlayerExact(args[1]) : (sender instanceof Player p ? p : null);
                if (target == null) {
                    sender.sendMessage(Text.msg("Usage: /power kills <player> [amount]", NamedTextColor.RED));
                    return true;
                }
                if (args.length >= 3) {
                    try {
                        plugin.powers().setKills(target, Integer.parseInt(args[2]));
                    } catch (NumberFormatException ex) {
                        sender.sendMessage(Text.msg("Amount must be a number.", NamedTextColor.RED));
                        return true;
                    }
                }
                sender.sendMessage(Text.msg(target.getName() + " has " + plugin.powers().kills(target) + " player kills.", NamedTextColor.GREEN));
            }
            case "reload" -> {
                if (!admin(sender)) return true;
                if (plugin.reloadAll()) {
                    sender.sendMessage(Text.msg("Config reloaded.", NamedTextColor.GREEN));
                    // typos, wrong values and settings that don't exist (each one uses its default until it's fixed)
                    ConfigCheck.report(sender, plugin.configProblems());
                } else {
                    sender.sendMessage(Text.msg("config.yml has a mistake and can't be read (the console says where). "
                            + "Nothing was reloaded and the file was not changed.", NamedTextColor.RED));
                }
            }
            case "settings" -> {
                if (!admin(sender)) return true;
                settings(sender, args);
            }
            case "config" -> {
                if (!admin(sender)) return true;
                Player p = requirePlayer(sender);
                if (p == null) return true;
                // /power config [section], e.g. /power config damage  or  /power config powers.void
                // /power config search <words>, /power config changes, /power config problems
                String path = args.length >= 2 ? args[1] : "";
                if (path.equalsIgnoreCase("power") && args.length >= 3) path = "powers." + args[2].toLowerCase(Locale.ROOT);
                else if (path.equalsIgnoreCase("search")) {
                    if (args.length < 3) {
                        sender.sendMessage(Text.msg("Usage: /power config search <words>, like /power config search void cooldown",
                                NamedTextColor.RED));
                        return true;
                    }
                    path = "?search:" + String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));
                } else if (path.equalsIgnoreCase("changes")) path = "?changes";
                else if (path.equalsIgnoreCase("problems")) path = "?problems";
                plugin.configGui().open(p, path, 0);
            }
            case "givecard" -> {
                if (!admin(sender)) return true;
                Player target = args.length >= 2 ? Bukkit.getPlayerExact(args[1]) : (sender instanceof Player p ? p : null);
                if (target == null) {
                    sender.sendMessage(Text.msg("Usage: /power givecard [player] [amount]", NamedTextColor.RED));
                    return true;
                }
                int amount = 1;
                if (args.length >= 3) {
                    try {
                        amount = Math.max(1, Math.min(64, Integer.parseInt(args[2])));
                    } catch (NumberFormatException ex) {
                        sender.sendMessage(Text.msg("Amount must be a number.", NamedTextColor.RED));
                        return true;
                    }
                }
                target.getInventory().addItem(plugin.rerollCard().create(amount))
                        .values().forEach(left -> target.getWorld().dropItemNaturally(target.getLocation(), left));
                sender.sendMessage(Text.msg("Gave " + target.getName() + " " + amount + " Reverse Card" + (amount == 1 ? "" : "s") + ".", NamedTextColor.GREEN));
            }
            default -> unknown(sender, args);
        }
        return true;
    }

    // ------------------------------------------------------------------ /power something that doesn't exist

    /** 4.0.0: a typo gets the command they meant, with a click to run it, and the name of a power shows that power. (Until 3.1.0 it was the whole help.) */
    private void unknown(CommandSender sender, String[] args) {
        Power power = Power.fromId(args[0]);
        if (power != null) {
            Reveal.card(sender instanceof Player p ? p : null, power).forEach(sender::sendMessage);
            return;
        }
        String word = args[0].toLowerCase(Locale.ROOT), best = null;
        int least = 3;
        List<String> all = new ArrayList<>(PLAYER_SUBS);
        if (sender.hasPermission(ADMIN)) all.addAll(ADMIN_SUBS);
        for (String one : all) {
            int off = one.startsWith(word) && word.length() > 1 ? 1 : typos(word, one);
            if (off < least && off < one.length() - 1) {
                least = off;
                best = one;
            }
        }
        if (best == null) {
            sender.sendMessage(Text.msg(Component.text("There is no /power " + args[0] + ". ", NamedTextColor.RED).append(button("/power help", "/power help", NamedTextColor.YELLOW)).append(Component.text(" shows them all.", NamedTextColor.GRAY))));
            return;
        }
        String meant = "/power " + best + (args.length > 1 ? " " + String.join(" ", Arrays.copyOfRange(args, 1, args.length)) : "");
        sender.sendMessage(Text.msg(Component.text("There is no /power " + args[0] + ". Did you mean ", NamedTextColor.RED).append(button(meant, meant, NamedTextColor.YELLOW)).append(Component.text("?", NamedTextColor.RED))));
    }

    /** How many letters are different between two words (added, left out, changed, or two the wrong way round). */
    private static int typos(String a, String b) {
        int[][] d = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) for (int j = 0; j <= b.length(); j++) {
            if (i == 0 || j == 0) {
                d[i][j] = i + j;
                continue;
            }
            d[i][j] = Math.min(Math.min(d[i - 1][j], d[i][j - 1]) + 1, d[i - 1][j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
            if (i > 1 && j > 1 && a.charAt(i - 1) == b.charAt(j - 2) && a.charAt(i - 2) == b.charAt(j - 1)) d[i][j] = Math.min(d[i][j], d[i - 2][j - 2] + 1);
        }
        return d[a.length()][b.length()];
    }

    private static Component button(String text, String command, TextColor colour) {
        return Component.text(text, colour).clickEvent(ClickEvent.runCommand(command)).hoverEvent(HoverEvent.showText(Component.text("Click: " + command, NamedTextColor.YELLOW)));
    }

    // ------------------------------------------------------------------ /power plugin

    /** "MythicPowers is ON [Turn off]" in chat, with a button that switches it. */
    private void pluginStatus(CommandSender to) {
        boolean on = plugin.pluginOn();
        String cmd = "/power plugin " + (on ? "off" : "on");
        to.sendMessage(Text.msg(Component.text("MythicPowers is ", NamedTextColor.GRAY)
                .append(on ? Component.text("ON", NamedTextColor.GREEN).decoration(TextDecoration.BOLD, true)
                        : Component.text("OFF", NamedTextColor.RED).decoration(TextDecoration.BOLD, true))
                .append(Component.text(on ? " for everyone.  " : ": nobody can use powers.  ", NamedTextColor.GRAY))
                .append(Component.text(on ? "[Turn off]" : "[Turn on]", on ? NamedTextColor.RED : NamedTextColor.GREEN)
                        .decoration(TextDecoration.BOLD, true)
                        .clickEvent(ClickEvent.runCommand(cmd))
                        .hoverEvent(HoverEvent.showText(Component.text(cmd, NamedTextColor.YELLOW))))));
    }

    // ------------------------------------------------------------------ /power orbs

    /** 2.9.2: /power orbs on or off: the orb at this player's side. */
    private void orbs(Player p, String[] args) {
        PowerManager pm = plugin.powers();
        if (!plugin.aura().allowed()) {
            p.sendMessage(Text.msg("This server has no orbs next to players.", NamedTextColor.GRAY));
            return;
        }
        Boolean on = onOff(args, 1, pm.orbOn(p));
        if (on == null) {
            p.sendMessage(Text.msg("Usage: /power orbs on or /power orbs off", NamedTextColor.RED));
            return;
        }
        pm.setOrb(p, on);
        p.sendMessage(on ? Text.msg("Orb ON: it floats at your side. /power orbs off takes it away.", NamedTextColor.GREEN)
                : Text.msg("Orb OFF: nobody sees one around you. /power orbs on brings it back.", NamedTextColor.GRAY));
    }

    /**
     * What somebody typed after a command that turns something on or off: on, off, or nothing (then it changes). Null if it is any other
     * word. (Until 2.9.1 "/power hud off" turned the bar on if it was off.)
     */
    private static Boolean onOff(String[] args, int at, boolean now) {
        if (args.length <= at) return !now;
        return switch (args[at].toLowerCase(Locale.ROOT)) {
            case "on", "enable", "enabled", "show", "true", "yes" -> true;
            case "off", "disable", "disabled", "hide", "false", "no" -> false;
            case "toggle" -> !now;
            default -> null;
        };
    }

    // ------------------------------------------------------------------ /power keybinds

    /** Opens the player's keybinds: every ability of their power with its key, and a click to change it. */
    private void keybinds(Player p) {
        // the spin wheel is an open menu; opening another one would break it
        if (plugin.rolls().isRolling(p)) return;
        Power power = plugin.powers().get(p);
        if (power == null) {
            p.sendMessage(Text.msg("You don't have a power yet! Use /power roll to spin, then pick your keys with /power keybinds.",
                    NamedTextColor.RED));
            return;
        }
        if (!plugin.getConfig().getBoolean("controls.swap-hands", true)) {
            p.sendMessage(Text.msg("Keys don't cast abilities on this server. Use /power cast <1-" + power.abilityCount()
                    + "> (you can bind it to a key with a macro mod).", NamedTextColor.RED));
            return;
        }
        plugin.gui().openKeys(p);
    }

    // ------------------------------------------------------------------ /power trusted

    /** Everyone this player trusts, in chat, each with an [Untrust] button. */
    private void trusted(Player p) {
        List<UUID> list = plugin.trust().trusted(p);
        if (!plugin.trust().enabled()) {
            p.sendMessage(Text.msg("Trusting players is turned off on this server, so your abilities can hurt everyone.",
                    NamedTextColor.GOLD));
        }
        if (list.isEmpty()) {
            p.sendMessage(Text.msg(Component.text("You don't trust anyone yet. ", NamedTextColor.GRAY)
                    .append(Component.text("/power trust <name>", NamedTextColor.YELLOW))
                    .append(Component.text(" keeps your abilities off a player.", NamedTextColor.GRAY))));
            return;
        }
        int max = plugin.trust().max();
        p.sendMessage(Text.msg(Component.text("You trust " + list.size() + (max > 0 ? " of " + max : "")
                + (list.size() == 1 ? " player" : " players") + ". Your abilities won't hurt them:", NamedTextColor.GRAY)));
        for (UUID id : list) {
            String name = Trust.name(id);
            boolean online = Bukkit.getPlayer(id) != null;
            p.sendMessage(Component.text("  ● ", online ? NamedTextColor.GREEN : NamedTextColor.DARK_GRAY)
                    .append(Component.text(name, NamedTextColor.WHITE))
                    .append(Component.text(online ? "  online  " : "  offline  ", NamedTextColor.DARK_GRAY))
                    .append(Component.text("[Untrust]", NamedTextColor.RED)
                            .clickEvent(ClickEvent.runCommand("/power untrust " + name))
                            .hoverEvent(HoverEvent.showText(Component.text("Click: your abilities can hurt " + name + " again",
                                    NamedTextColor.RED)))));
        }
    }

    // ------------------------------------------------------------------ /power settings (per-world on/off)

    /**
     * /power settings                          -> the Worlds menu (from the console: every world in chat)
     * /power settings list                     -> every world in chat with an ON/OFF button
     * /power settings enable  [world]          -> turn powers on (default: the world you are in)
     * /power settings disable [world]          -> turn powers off
     * /power settings toggle  [world]          -> flip it
     * Works with any world name, including Multiverse-Core worlds (loaded or not).
     */
    private void settings(CommandSender sender, String[] args) {
        if (args.length < 2 && sender instanceof Player p) {
            plugin.adminGui().openWorlds(p, 0);
            return;
        }
        if (args.length < 2 || args[1].equalsIgnoreCase("list")) {
            showWorlds(sender);
            return;
        }
        String action = args[1].toLowerCase(Locale.ROOT);
        Boolean enable = switch (action) {
            case "enable", "on" -> Boolean.TRUE;
            case "disable", "off" -> Boolean.FALSE;
            case "toggle" -> null;
            default -> {
                sender.sendMessage(Text.msg("Usage: /power settings <enable|disable|toggle> [world]", NamedTextColor.RED));
                yield null;
            }
        };
        if (enable == null && !action.equals("toggle")) return;

        String worldName;
        if (args.length >= 3) {
            worldName = args[2];
        } else if (sender instanceof Player p) {
            worldName = p.getWorld().getName();
        } else {
            sender.sendMessage(Text.msg("From the console, name the world: /power settings " + action + " <world>", NamedTextColor.RED));
            return;
        }
        World loaded = Bukkit.getWorld(worldName);
        if (loaded == null) {
            // match a loaded world regardless of capital letters
            for (World w : Bukkit.getWorlds()) {
                if (w.getName().equalsIgnoreCase(worldName)) {
                    loaded = w;
                    break;
                }
            }
        }
        if (loaded != null) worldName = loaded.getName();

        boolean target = enable != null ? enable : !plugin.powers().worldEnabled(worldName);
        // saves it and applies it right away to everyone standing in that world
        plugin.powers().changeWorld(worldName, target);

        sender.sendMessage(Text.msg(Component.text("Powers are now ", NamedTextColor.GRAY)
                .append(target ? Component.text("ENABLED", NamedTextColor.GREEN).decoration(TextDecoration.BOLD, true)
                        : Component.text("DISABLED", NamedTextColor.RED).decoration(TextDecoration.BOLD, true))
                .append(Component.text(" in ", NamedTextColor.GRAY))
                .append(Component.text(worldName, NamedTextColor.WHITE))
                .append(Component.text(".", NamedTextColor.GRAY))));
        plugin.warnIfUnsaved(sender);
        if (loaded == null) {
            sender.sendMessage(Text.msg("Note: no world called \"" + worldName + "\" is loaded right now. "
                    + "The setting is saved and applies when it loads (e.g. a Multiverse world).", NamedTextColor.YELLOW));
        }
    }

    private void showWorlds(CommandSender sender) {
        // every loaded world (vanilla + Multiverse), plus disabled worlds that aren't loaded right now
        Map<String, World> worlds = new LinkedHashMap<>();
        for (World w : Bukkit.getWorlds()) worlds.put(w.getName(), w);
        for (String name : plugin.powers().disabledWorlds()) {
            boolean known = worlds.keySet().stream().anyMatch(n -> n.equalsIgnoreCase(name));
            if (!known) worlds.put(name, null);
        }
        String here = sender instanceof Player p ? p.getWorld().getName() : null;

        Component bar = Component.text("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", TextColor.color(0x7A2CFF));
        sender.sendMessage(bar);
        sender.sendMessage(Component.text("  ✦ Power Settings: Worlds ✦", TextColor.color(0xC9A2FF)).decoration(TextDecoration.BOLD, true)
                .append(Component.text("   (click to switch)", NamedTextColor.DARK_GRAY).decoration(TextDecoration.BOLD, false)));
        sender.sendMessage(Component.text("  Disabled worlds: no rolls, abilities, passives, HUD or orbs.", NamedTextColor.GRAY));
        if (!plugin.pluginOn()) {
            sender.sendMessage(Component.text("  ⚠ MythicPowers itself is OFF, so powers work nowhere right now. ", NamedTextColor.RED)
                    .append(Component.text("[Turn it on]", NamedTextColor.GREEN)
                            .clickEvent(ClickEvent.runCommand("/power plugin on"))
                            .hoverEvent(HoverEvent.showText(Component.text("/power plugin on", NamedTextColor.YELLOW)))));
        }
        sender.sendMessage(Component.empty());
        for (Map.Entry<String, World> en : worlds.entrySet()) {
            String name = en.getKey();
            World w = en.getValue();
            boolean on = plugin.powers().worldEnabled(name);
            TextComponent.Builder line = Component.text();
            line.append(Component.text("  ● ", on ? NamedTextColor.GREEN : NamedTextColor.RED));
            line.append(Component.text(name, NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true));
            if (w != null) {
                line.append(Component.text("  " + envLabel(w) + " · " + w.getPlayers().size() + " online", NamedTextColor.DARK_GRAY));
            } else {
                line.append(Component.text("  not loaded", NamedTextColor.DARK_GRAY));
            }
            line.append(Component.text("  "));
            line.append(on ? Component.text("ON", NamedTextColor.GREEN).decoration(TextDecoration.BOLD, true)
                    : Component.text("OFF", NamedTextColor.RED).decoration(TextDecoration.BOLD, true));
            line.append(Component.text("  "));
            String cmd = "/power settings " + (on ? "disable " : "enable ") + name;
            line.append(Component.text(on ? "[Turn off]" : "[Turn on]", on ? NamedTextColor.RED : NamedTextColor.GREEN)
                    .clickEvent(ClickEvent.runCommand(cmd))
                    .hoverEvent(HoverEvent.showText(Component.text(cmd, NamedTextColor.YELLOW))));
            if (name.equals(here)) line.append(Component.text("  ← you are here", NamedTextColor.GOLD));
            sender.sendMessage(line.build());
        }
        sender.sendMessage(Component.empty());
        sender.sendMessage(Component.text("  /power settings <enable|disable|toggle> [world]", NamedTextColor.YELLOW)
                .append(Component.text("  (no world = the one you're in)", NamedTextColor.DARK_GRAY)));
        sender.sendMessage(bar);
    }

    private static String envLabel(World w) {
        return switch (w.getEnvironment()) {
            case NETHER -> "Nether";
            case THE_END -> "End";
            case NORMAL -> "Overworld";
            default -> "Custom";
        };
    }

    // ------------------------------------------------------------------ /power list

    /** Private chat list of every power. Hover a power for its full details. */
    private void list(CommandSender sender) {
        Player viewer = sender instanceof Player p ? p : null;
        Power own = viewer != null ? plugin.powers().get(viewer) : null;
        Component bar = Component.text("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", TextColor.color(0x7A2CFF));
        sender.sendMessage(bar);
        sender.sendMessage(Component.text("  ✦ All " + Power.values().length + " Powers ✦", TextColor.color(0xC9A2FF))
                .decoration(TextDecoration.BOLD, true)
                .append(Component.text("   (hover a power for details)", NamedTextColor.DARK_GRAY)
                        .decoration(TextDecoration.BOLD, false)));
        for (int r = Rarity.values().length - 1; r >= 0; r--) {
            Rarity rarity = Rarity.values()[r];
            sender.sendMessage(Component.empty());
            sender.sendMessage(Component.text(" ").append(rarity.display()));
            for (Power power : Power.values()) {
                if (power.rarity() != rarity) continue;
                TextComponent.Builder line = Component.text();
                line.append(Component.text("   "));
                Component details = details(viewer, power);
                line.append(Heads.icon(power).hoverEvent(HoverEvent.showText(details)));
                line.append(Component.text(" "));
                line.append(power.title().hoverEvent(HoverEvent.showText(details)));
                line.append(Component.text("  ", NamedTextColor.DARK_GRAY));
                // its abilities and ultimate, hover one for what it does
                for (int slot = 1; slot <= power.abilityCount(); slot++) {
                    AbilitySpec a = plugin.powers().spec(power, slot);
                    if (slot > 1) line.append(Component.text(" · ", NamedTextColor.DARK_GRAY));
                    line.append(Component.text((a.ultimate() ? "✦ " : "") + a.name(), a.ultimate() ? NamedTextColor.WHITE : NamedTextColor.GRAY)
                            .hoverEvent(HoverEvent.showText(Component.text(PowerManager.slotLabel(slot), NamedTextColor.DARK_GRAY)
                                    .append(Component.newline())
                                    .append(Component.text(a.description(), NamedTextColor.GRAY)))));
                }
                if (power == own) line.append(Component.text("  ← YOU", NamedTextColor.GOLD).decoration(TextDecoration.BOLD, true));
                sender.sendMessage(line.build());
            }
        }
        sender.sendMessage(bar);
    }

    /** A power's full details for a hover, with the viewer's own keys (null = the server's keys). */
    private Component details(Player viewer, Power power) {
        TextComponent.Builder b = Component.text();
        b.append(Heads.icon(power)).append(Component.text(" "))
                .append(power.title()).append(Component.text("  ")).append(power.rarity().display());
        b.append(Component.newline());
        for (String l : Text.wrap(power.lore(), 40)) {
            b.append(Component.newline()).append(Component.text(l, NamedTextColor.GRAY));
        }
        b.append(Component.newline());
        // its abilities and ultimate, one line each
        for (int slot = 1; slot <= power.abilityCount(); slot++) {
            AbilitySpec a = plugin.powers().spec(power, slot);
            if (slot == 1 || a.ultimate()) b.append(Component.newline()).append(Component.text(a.ultimate() ? "Ultimate:" : "Abilities:", NamedTextColor.WHITE));
            b.append(Component.newline())
                    .append(Component.text((a.ultimate() ? " ✦ " : " • ") + a.name(), power.theme().text()).decoration(TextDecoration.BOLD, a.ultimate()))
                    .append(Component.text("  " + Text.hearts(a.damage()) + (a.hasFinale() ? " (last blow " + Text.hearts(a.finaleDamage()) + ")" : "") + " · "
                            + plugin.powers().cooldownText(power, slot), NamedTextColor.DARK_GRAY));
        }
        double perCast = plugin.powers().maxPerCast();
        if (perCast > 0) {
            b.append(Component.newline()).append(Component.text("✋ One cast never takes more than "
                    + Text.hearts(plugin.powers().maxPerCast(false) * 2) + " from a player, an ultimate " + Text.hearts(perCast * 2), NamedTextColor.DARK_GRAY));
        }
        if (plugin.powers().comboHint() != null) b.append(Component.newline()).append(Component.text("⛨ " + plugin.powers().comboHint(), NamedTextColor.DARK_GRAY));
        // (a passive that does nothing here, like one that only gave potion effects, isn't shown)
        if (plugin.powers().hasPassive(power)) {
            b.append(Component.newline()).append(Component.newline())
                    .append(Component.text("Passive: ", NamedTextColor.WHITE))
                    .append(Component.text(power.passive().name(), power.theme().text()))
                    .append(Component.newline())
                    .append(Component.text("  " + plugin.powers().passiveDescription(power), NamedTextColor.GRAY));
        }
        // 1.37.0: how its orbs fly around you (fx.Orbit), on servers where they still do (vfx.aura-orb-style: circle)
        if (plugin.getConfig().getBoolean("vfx.aura-shards", true) && !plugin.aura().beside()) {
            Orbit orbit = Orbit.of(power);
            b.append(Component.newline()).append(Component.newline())
                    .append(Component.text("Orbs: ", NamedTextColor.WHITE))
                    .append(Component.text(orbit.label(), power.theme().text()));
            for (String l : Text.wrap(orbit.sentence(), 40)) {
                b.append(Component.newline()).append(Component.text("  " + l, NamedTextColor.GRAY));
            }
        }
        return b.build();
    }

    private Player requirePlayer(CommandSender sender) {
        if (sender instanceof Player p) return p;
        sender.sendMessage(Text.msg("Only players can do that.", NamedTextColor.RED));
        return null;
    }

    private boolean admin(CommandSender sender) {
        if (sender.hasPermission(ADMIN)) return true;
        sender.sendMessage(Text.msg("You don't have permission.", NamedTextColor.RED));
        return false;
    }

    /** /power stats [player]: your own statistics, or a player's (by name). */
    private void stats(CommandSender sender, String[] args) {
        List<Component> lines;
        if (args.length >= 2) {
            lines = plugin.stats().lines(args[1]);
            if (lines == null) {
                sender.sendMessage(Text.msg("Nobody called " + args[1] + " has played here yet.", NamedTextColor.RED));
                return;
            }
            sender.sendMessage(Text.msg(Component.text("Statistics of " + plugin.stats().nameOf(args[1]), NamedTextColor.GOLD)));
        } else {
            Player p = requirePlayer(sender);
            if (p == null) return;
            lines = plugin.stats().lines(p);
            sender.sendMessage(Text.msg(Component.text("Your statistics", NamedTextColor.GOLD)));
        }
        for (Component line : lines) sender.sendMessage(Component.text("  ").append(line));
    }

    /** /power top [kills|streak|damage]: the best players in one statistic. */
    private void top(CommandSender sender, String[] args) {
        Stats.Kind kind = Stats.Kind.KILLS;
        if (args.length >= 2) kind = Stats.Kind.of(args[1]);
        if (kind == null) {
            sender.sendMessage(Text.msg("Usage: /power top <kills|streak|damage>", NamedTextColor.RED));
            return;
        }
        sender.sendMessage(Text.msg(Component.text("Top " + kind.label() + " (" + kind.unit() + ")", NamedTextColor.GOLD)));
        List<Stats.Row> rows = plugin.stats().top(kind, 10);
        if (rows.isEmpty()) {
            sender.sendMessage(Component.text("  Nobody yet.", NamedTextColor.GRAY));
            return;
        }
        int place = 1;
        for (Stats.Row row : rows) {
            sender.sendMessage(Component.text("  " + place + ". ", NamedTextColor.GRAY)
                    .append(Component.text(row.name(), NamedTextColor.WHITE))
                    .append(Component.text("  " + Text.num(Math.round(row.value() * 10) / 10.0), NamedTextColor.YELLOW)));
            place++;
        }
    }

    /** When each player last watched a film again. */
    private final Map<UUID, Long> watched = new HashMap<>();

    /**
     * /power intro [2|3]: the film for an ability that they have unlocked, once more (4.6.0). An admin sees the one of any power (/power intro void 3), and can show it to somebody else
     * (/power intro Steve void 3).
     */
    private void intro(CommandSender sender, String[] args) {
        boolean admin = sender.hasPermission(ADMIN);
        Player p = sender instanceof Player x ? x : null;
        Power power = null;
        int slot = 0;
        for (int i = 1; i < args.length; i++) {
            Power named = Power.fromId(args[i]);
            Player other = Bukkit.getPlayerExact(args[i]);
            // (somebody can be called Echo or Volt: with a power after it, the first name is a player's)
            if (args[i].matches("[23]")) slot = args[i].charAt(0) - '0';
            else if (admin && named != null && !(i == 1 && other != null && args.length > 2 && Power.fromId(args[2]) != null)) power = named;
            else if (admin && other != null) p = other;
            else {
                sender.sendMessage(Text.msg("Usage: /power intro " + (admin ? "[player] [power] " : "") + "<2|3>", NamedTextColor.RED));
                return;
            }
        }
        if (p == null) {
            sender.sendMessage(Text.msg("Usage: /power intro <player> [power] <2|3>", NamedTextColor.RED));
            return;
        }
        PowerManager pm = plugin.powers();
        boolean own = power == null;
        if (own) power = pm.get(p);
        if (power == null) {
            sender.sendMessage(Text.msg(p.equals(sender) ? "You don't have a power yet. Use /power roll" : p.getName() + " has no power yet. Say which one: /power intro " + p.getName() + " void 3", NamedTextColor.RED));
            return;
        }
        if (slot == 0) slot = !own || pm.unlocked(p, 3) ? 3 : 2;
        if (!admin && !pm.unlocked(p, slot)) {
            int left = pm.requiredKills(power, slot) - pm.kills(p);
            sender.sendMessage(Text.msg("You see this intro when you unlock " + pm.slotSpec(p, slot).name() + ": " + left + (left == 1 ? " more kill." : " more kills."), NamedTextColor.RED));
            return;
        }
        if (!pm.worldEnabled(p.getWorld())) {
            sender.sendMessage(Text.msg(pm.offReason(p.getWorld()), NamedTextColor.RED));
            return;
        }
        if (pm.isRolling(p) || plugin.engine().filming(p) || p.isDead()) {
            if (!p.equals(sender)) sender.sendMessage(Text.msg(p.getName() + (p.isDead() ? " is dead right now." : pm.isRolling(p) ? " rolls right now." : " sees an intro already."), NamedTextColor.RED));
            return;
        }
        if (plugin.engine().canFilm(p) && plugin.engine().falling(p)) {
            sender.sendMessage(Text.msg((p.equals(sender) ? "You are" : p.getName() + " is") + " in the air. The intro needs somebody who stands on the ground.", NamedTextColor.RED));
            return;
        }
        long now = System.currentTimeMillis(), last = watched.getOrDefault(p.getUniqueId(), 0L);
        if (!admin && now - last < 30_000) {
            sender.sendMessage(Text.msg("You have just seen it. Wait " + (30 - (now - last) / 1000) + " seconds.", NamedTextColor.RED));
            return;
        }
        if (!plugin.engine().film(p, power, slot, false, null)) {
            sender.sendMessage(Text.msg("The intro can't play here: it needs the MythicPowers Resource Pack (/power pack), Minecraft Java Edition 1.21.11 or newer, and some room in the sky above you.", NamedTextColor.RED));
            return;
        }
        watched.put(p.getUniqueId(), now);
        if (!p.equals(sender)) sender.sendMessage(Text.msg(p.getName() + " sees the intro of " + pm.spec(power, slot).name() + " now.", NamedTextColor.GREEN));
    }

    /** One command in the help: click it to type it, and what it does. admin = only for whoever runs the server. */
    private record Entry(String topic, String command, String does) {}

    /** Every command, in topics (4.0.0: until 3.1.0 it was one long list). */
    private List<Entry> entries() {
        boolean trust = plugin.trust().enabled();
        List<Entry> all = new ArrayList<>(List.of(
                new Entry("power", "/power", "Your power menu (or your roll, if you have no power yet)"),
                new Entry("power", "/power roll", "Get a power if you don't have one"),
                new Entry("power", "/power info [power]", "Your power in chat, or any other one"),
                new Entry("power", "/power list [chat]", "Every power there is, in a menu (or in the chat)"),
                new Entry("power", "/power chat <power> <message>", "Talk to your power. It answers"),
                new Entry("power", "/power recipe", "How to craft the Reverse Card, which rerolls your power"),
                new Entry("fight", "/power cast <1|2|3>", "Use an ability (3 = the ultimate). Your keys do the same"),
                new Entry("fight", "/power keybinds", "The key for each ability, and a click to change it"),
                new Entry("fight", "/power intro <2|3>", "Watch the intro of an ability you unlocked again")));
        if (trust) all.addAll(List.of(
                new Entry("fight", "/power trust <player>", "Your abilities won't hurt that player (no name: a menu)"),
                new Entry("fight", "/power untrust <player>", "They can hurt them again"),
                new Entry("fight", "/power trusted", "Who you trust")));
        all.addAll(List.of(
                new Entry("fight", "/power stats [player]", "Kills, streaks, damage and mastery"),
                new Entry("fight", "/power top [kills|streak|damage]", "The best players"),
                new Entry("screen", "/power hud [on|off|keys]", "The skill bar on your screen (keys: only the keys on it)"),
                new Entry("screen", "/power orbs [on|off]", "The orb at your side"),
                new Entry("screen", "/power particles [on|off]", "The light that floats around you"),
                new Entry("screen", "/power pack", "Get the orbs, icons and sounds, if you said no to the resource pack"),
                new Entry("screen", "/power version", "How MythicPowers works with your Minecraft version"),
                new Entry("admin", "/power config", "The settings menu: every setting, worlds and players"),
                new Entry("admin", "/power config search <words>", "Find a setting (also: changes, problems)"),
                new Entry("admin", "/power set <player> <power>", "Give somebody a power"),
                new Entry("admin", "/power reroll [player]", "Roll again"),
                new Entry("admin", "/power reroll set <player> <power>", "Roll again, and you choose what comes out"),
                new Entry("admin", "/power reset <player>", "Take their power away"),
                new Entry("admin", "/power resetcd [player]", "Every ability is ready again"),
                new Entry("admin", "/power kills <player> [amount]", "See or set player kills"),
                new Entry("admin", "/power intro [player] [power] <2|3>", "The intro of any ability, for you or somebody else"),
                new Entry("admin", "/power givecard [player] [amount]", "Give Reverse Cards"),
                new Entry("admin", "/power settings", "Powers on or off in every world"),
                new Entry("admin", "/power plugin <on|off>", "All of MythicPowers on or off (now " + (plugin.pluginOn() ? "ON" : "OFF") + ")"),
                new Entry("admin", "/power reload", "Read config.yml again, and list the mistakes in it")));
        return all;
    }

    private static final Map<String, String> TOPICS = new LinkedHashMap<>();

    static {
        TOPICS.put("power", "✦ Your power");
        TOPICS.put("fight", "⚔ Fighting");
        TOPICS.put("screen", "◉ What you see");
        TOPICS.put("admin", "⚙ Running the server");
    }

    /**
     * /power help: for a player only the words, so that all of it fits on the screen (pointing at one says what it does, a click types it). For one topic,
     * and in the console, what every command does.
     */
    private void help(CommandSender s, String topic) {
        Player viewer = s instanceof Player p ? p : null;
        boolean admin = s.hasPermission(ADMIN), one = TOPICS.containsKey(topic), all = viewer == null || one;
        Component bar = Component.text("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", TextColor.color(0x7A2CFF));
        s.sendMessage(bar);
        s.sendMessage(Component.text("  ✦ MythicPowers ✦", Text.BRAND).decoration(TextDecoration.BOLD, true)
                .append(Component.text("   everything starts with /power", NamedTextColor.DARK_GRAY).decoration(TextDecoration.BOLD, false)));
        for (Map.Entry<String, String> t : TOPICS.entrySet()) {
            if (t.getKey().equals("admin") && !admin || one && !topic.equals(t.getKey())) continue;
            List<Entry> of = entries().stream().filter(e -> e.topic().equals(t.getKey())).toList();
            Component name = Component.text(" " + t.getValue(), NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true);
            if (all) {
                s.sendMessage(name);
                for (Entry e : of) line(s, e.command(), e.does());
            } else {
                s.sendMessage(name.append(Component.text("  ").append(words(of)).decoration(TextDecoration.BOLD, false)));
            }
        }
        if (viewer == null || topic.equals("power")) {
            s.sendMessage(Component.text("  Reverse Card: ", TextColor.color(0xE8202A))
                    .append(Component.text("craft 8 netherite ingots around a nether star, right-click to reroll.", NamedTextColor.GRAY)));
        }
        if (!one || topic.equals("fight")) keys(s, viewer, one);
        if (!all) {
            s.sendMessage(Component.text("  Point at a word to see what it does, or type ", NamedTextColor.DARK_GRAY)
                    .append(Component.text("/power help fight", NamedTextColor.GRAY).clickEvent(ClickEvent.suggestCommand("/power help "))));
        }
    }

    /** The commands of one topic as single words: "roll · info · list". */
    private static Component words(List<Entry> of) {
        TextComponent.Builder out = Component.text();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (Entry e : of) {
            String[] w = e.command().split(" ");
            if (w.length < 2 || !seen.add(w[1])) continue;
            if (seen.size() > 1) out.append(Component.text(" · ", NamedTextColor.DARK_GRAY));
            out.append(Component.text(w[1], NamedTextColor.YELLOW).clickEvent(ClickEvent.suggestCommand("/power " + w[1] + (w.length > 2 ? " " : "")))
                    .hoverEvent(HoverEvent.showText(Component.text(e.command(), NamedTextColor.YELLOW).append(Component.newline()).append(Component.text(e.does(), NamedTextColor.GRAY)))));
        }
        return out.build();
    }

    /** The player's own keys (or those everybody starts with), and what they have to do for their other abilities. */
    private void keys(CommandSender s, Player viewer, boolean more) {
        Power own = viewer != null ? plugin.powers().get(viewer) : null;
        Combo[] keys = own != null ? plugin.powers().combos(viewer, own) : plugin.powers().combos(viewer, 3);
        TextComponent.Builder line = Component.text().append(Component.text(own != null ? "  Your keys: " : "  Controls: ", NamedTextColor.GRAY));
        for (int slot = 1; slot <= 3; slot++) {
            line.append(Keys.combo(keys[slot - 1], NamedTextColor.YELLOW))
                    .append(Component.text(Power.isUltimateSlot(slot) ? " ultimate" : more ? " ability " + slot + "  " : " " + slot + "  ", NamedTextColor.GRAY));
        }
        s.sendMessage(line.build());
        if (!more && viewer != null) return;
        if (own != null) {
            // (Bedrock and Java 1.8 have no swap-hands key)
            if (Combo.slotOf(keys, Combo.F) == 0 && Clients.hasSwapKey(viewer)) {
                s.sendMessage(Component.text("  ", NamedTextColor.GRAY)
                        .append(Keys.combo(Combo.F, NamedTextColor.YELLOW))
                        .append(Component.text(" on its own swaps items between your hands like normal.", NamedTextColor.GRAY)));
            }
            if (plugin.powers().customKeys() && plugin.getConfig().getBoolean("controls.swap-hands", true)) {
                // hover: every key they can choose
                s.sendMessage(Component.text("  Change your keys with ", NamedTextColor.GRAY)
                        .append(Component.text("/power keybinds", NamedTextColor.YELLOW)
                                .clickEvent(ClickEvent.runCommand("/power keybinds"))
                                .hoverEvent(HoverEvent.showText(Keys.choicesHover())))
                        .append(Component.text(" (hover to see every key you can choose).", NamedTextColor.GRAY)));
            }
            // the player's own numbers (powers.<name>.unlock-kills can have their own)
            s.sendMessage(Component.text("  " + own.displayName() + " unlocks ability 2 at " + plugin.powers().requiredKills(own, 2)
                    + " and the ultimate at " + plugin.powers().requiredKills(own, 3) + " player kills.", NamedTextColor.GRAY));
        } else {
            s.sendMessage(Component.text("  Ability 2 unlocks at " + plugin.getConfig().getInt("unlock.ability-2-kills", 5)
                    + " player kills, the ultimate at " + plugin.getConfig().getInt("unlock.ultimate-kills", 20) + ".",
                    NamedTextColor.GRAY));
        }
    }

    /**
     * /power pack (2.1.0; /power sounds since 1.41.0): sends the MythicPowers Resource Pack (every power's own orb, the icons
     * and the sounds) to a player who doesn't have it (they said no, or it failed), and tells admins and the console how it is
     * sent and who has it.
     */
    private void pack(CommandSender s) {
        SoundPack pack = plugin.sounds();
        if (s instanceof Player p) {
            if (!pack.on()) {
                s.sendMessage(Text.msg("This server doesn't send the MythicPowers Resource Pack, so the powers' orbs are small stars "
                        + "and the sounds are Minecraft's.", NamedTextColor.GRAY));
            } else if (pack.has(p)) {
                s.sendMessage(Text.msg("✔ You have the MythicPowers Resource Pack: every power's own orbs, icons and sounds.",
                        NamedTextColor.GREEN));
            } else if (pack.bedrock(p)) {
                s.sendMessage(Text.msg("You play on Bedrock: the powers' own icons and sounds come with the server's Bedrock pack, "
                        + "which isn't in use yet.", NamedTextColor.GRAY));
            } else if (pack.ask(p)) {
                s.sendMessage(Text.msg("Sending you the MythicPowers Resource Pack: say yes when your game asks.", NamedTextColor.YELLOW));
            } else {
                s.sendMessage(Text.msg("The MythicPowers Resource Pack can't be sent right now. Try again in a moment.",
                        NamedTextColor.GRAY));
            }
        }
        if (!(s instanceof Player) || s.hasPermission(ADMIN)) {
            for (String line : pack.status()) s.sendMessage(Component.text("  " + line, NamedTextColor.GRAY));
        }
    }

    /**
     * /power version (1.42.0): what MythicPowers found out about a player's game (Bedrock Edition, or which Java
     * version) and what it does for it: their keys without F, effects as particles, and what they see without the resource
     * pack. Admins (and the console) can ask about anyone, and without a name get everyone online whose game it adapts to.
     */
    private void version(CommandSender s, String[] args) {
        boolean admin = !(s instanceof Player) || s.hasPermission(ADMIN);
        if (args.length >= 2 && admin) {
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                s.sendMessage(Text.msg("Nobody called " + args[1] + " is online.", NamedTextColor.RED));
                return;
            }
            versionOf(s, target);
            return;
        }
        if (s instanceof Player p) versionOf(s, p);
        if (!admin) return;
        List<String> adapted = new ArrayList<>();
        for (Player o : Bukkit.getOnlinePlayers()) {
            if (Clients.adapted(o)) adapted.add(o.getName() + " (" + Clients.describe(o) + ")");
        }
        s.sendMessage(Text.msg(adapted.isEmpty()
                ? "Everyone online plays Java 1.19.4 or newer, so MythicPowers needs no changes for anyone."
                : "MythicPowers adapts to " + adapted.size() + " player" + (adapted.size() == 1 ? "" : "s") + " online: "
                + String.join(", ", adapted) + ". /power version <player> for one of them.", NamedTextColor.GRAY));
    }

    /** One player's game, and what MythicPowers does for it, told to s. */
    private void versionOf(CommandSender s, Player p) {
        boolean self = s.equals(p);
        String who = self ? "You play" : p.getName() + " plays";
        s.sendMessage(Text.msg(Component.text(who + " on ", NamedTextColor.GRAY)
                .append(Component.text(Clients.describe(p), NamedTextColor.YELLOW))
                .append(Component.text(".", NamedTextColor.GRAY))));
        // 2.1.0: the powers' orbs and icons come with the resource pack, on every version
        boolean pack = plugin.sounds().has(p);
        if (!pack && plugin.sounds().on()) {
            s.sendMessage(Component.text(Clients.bedrock(p)
                    ? "  Without the Bedrock pack, the powers' orbs are small stars and their icons in text symbols (/power pack)."
                    : "  Without the MythicPowers Resource Pack, the powers' orbs are small stars and their icons in text symbols. "
                    + "/power pack sends it.", NamedTextColor.GOLD));
        }
        if (!Clients.adapted(p)) {
            if (pack) s.sendMessage(Component.text("  Everything works as it is: nothing needs changing.", NamedTextColor.GREEN));
            return;
        }
        Power power = plugin.powers().get(p);
        if (!Clients.hasSwapKey(p)) {
            // the keys they cast with, in their game's words
            Combo[] keys = plugin.powers().combos(p, power != null ? power.abilityCount() : Power.SLOTS);
            TextComponent.Builder line = Component.text()
                    .append(Component.text("  No swap-hands key (F), so " + (self ? "your" : "their") + " keys are: ", NamedTextColor.GRAY));
            try (Clients.View v = Clients.view(p)) {
                for (int slot = 1; slot <= keys.length; slot++) {
                    line.append(Keys.combo(keys[slot - 1], NamedTextColor.YELLOW))
                            .append(Component.text(Power.isUltimateSlot(slot) ? " ultimate" : " ability " + slot + "  ",
                                    NamedTextColor.GRAY));
                }
            }
            s.sendMessage(line.build());
            if (self && plugin.powers().customKeys()) {
                s.sendMessage(Component.text("  Change them with /power keybinds.", NamedTextColor.GRAY));
            }
        }
        if (!Clients.seesDisplays(p)) {
            s.sendMessage(Component.text(plugin.particleView().active(p)
                    ? "  The effects (abilities, the orbs, the roll) are shown as particles, and the roll on the screen: "
                    + "this game can't show MythicPowers' 3D effects."
                    : "  This game can't show MythicPowers' 3D effects, and particles instead are turned off "
                    + "(vfx.other-versions-particles).", NamedTextColor.GRAY));
        }
        if (pack && !Clients.seesIcons(p)) {
            s.sendMessage(Component.text("  Icons in chat and on the bar are shown as each power's symbol.", NamedTextColor.GRAY));
        }
        if (Clients.bedrock(p)) {
            s.sendMessage(Component.text("  Keys are named by what they do (Sneak, Jump), and the icons and sounds come in the "
                    + "Bedrock pack (/power pack).", NamedTextColor.GRAY));
        }
    }

    /** A command and what it does. Clicking it types it, as far as it is always the same. */
    private void line(CommandSender s, String cmd, String desc) {
        int end = cmd.length();
        for (char c : new char[]{'<', '['}) if (cmd.indexOf(c) > 0) end = Math.min(end, cmd.indexOf(c));
        String type = cmd.substring(0, end);
        s.sendMessage(Component.text("  " + cmd, NamedTextColor.YELLOW).append(Component.text(" - " + desc, NamedTextColor.GRAY))
                .clickEvent(ClickEvent.suggestCommand(type)).hoverEvent(HoverEvent.showText(Component.text("Click to type " + type.trim(), NamedTextColor.YELLOW))));
    }

    private static String notOnline(String name) {
        return "Nobody called " + name + " is online.";
    }

    private static String noPower(String name) {
        return "There is no power called " + name + ". /power list shows them all.";
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        // (the game always sends at least an empty word; another plugin may not)
        if (args.length == 0) return out;
        boolean admin = sender.hasPermission(ADMIN);
        // while MythicPowers is off only admins can use /power
        if (!admin && !plugin.pluginOn()) return out;
        if (args.length == 1) {
            boolean use = !(sender instanceof Player p) || plugin.powers().canUse(p);
            if (use) out.addAll(PLAYER_SUBS);
            else out.add("help");
            if (admin) out.addAll(ADMIN_SUBS);
        } else if (args.length == 2) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            if (sub.equals("cast")) out.addAll(List.of("1", "2", "3"));
            else if (sub.equals("intro")) {
                out.addAll(List.of("2", "3"));
                if (admin) for (Power p : Power.values()) out.add(p.displayName().toLowerCase(Locale.ROOT));
                if (admin) for (Player p : Bukkit.getOnlinePlayers()) out.add(p.getName());
            }
            else if (sub.equals("help")) {
                out.addAll(TOPICS.keySet());
                if (!admin) out.remove("admin");
            }
            else if (sub.equals("list")) out.add("chat");
            else if (sub.equals("hud")) out.addAll(List.of("on", "off", "keys"));
            else if (sub.equals("orbs") || sub.equals("orb") || sub.equals("particles")) out.addAll(List.of("on", "off"));
            else if (sub.equals("info")) {
                for (Power p : Power.values()) out.add(p.displayName().toLowerCase(Locale.ROOT));
            }
            else if (sub.equals("stats")) out.addAll(plugin.stats().names());
            else if (sub.equals("top")) {
                for (Stats.Kind k : Stats.Kind.values()) out.add(k.name().toLowerCase(Locale.ROOT));
            }
            else if (sub.equals("trust") && sender instanceof Player self) {
                // everyone online they can see and don't trust yet
                List<UUID> trusted = plugin.trust().trusted(self);
                for (Player o : Bukkit.getOnlinePlayers()) {
                    if (o.equals(self) || !self.canSee(o) || trusted.contains(o.getUniqueId())) continue;
                    out.add(o.getName());
                }
            }
            else if (sub.equals("untrust") && sender instanceof Player self) {
                for (UUID id : plugin.trust().trusted(self)) out.add(Trust.name(id));
            }
            else if (admin && sub.equals("settings")) out.addAll(SETTINGS_ACTIONS);
            else if (admin && sub.equals("plugin")) out.addAll(PLUGIN_ACTIONS);
            else if (admin && sub.equals("config")) {
                out.addAll(plugin.getConfig().getKeys(false));
                out.remove("config-version");
                out.addAll(List.of("power", "search", "changes", "problems"));
            }
            else if (admin && List.of("reroll", "set", "reset", "resetcd", "kills", "givecard", "version").contains(sub)) {
                for (Player p : Bukkit.getOnlinePlayers()) out.add(p.getName());
                if (sub.equals("reroll")) out.add("set");
            }
        } else if (args.length == 3 && admin && args[0].equalsIgnoreCase("reroll") && args[1].equalsIgnoreCase("set")) {
            for (Player p : Bukkit.getOnlinePlayers()) out.add(p.getName());
        } else if (args.length == 4 && admin && args[0].equalsIgnoreCase("reroll") && args[1].equalsIgnoreCase("set")) {
            for (Power p : Power.values()) out.add(p.id());
        } else if (args.length >= 3 && args.length <= 4 && admin && args[0].equalsIgnoreCase("intro")) {
            out.addAll(List.of("2", "3"));
            if (args.length == 3) for (Power p : Power.values()) out.add(p.displayName().toLowerCase(Locale.ROOT));
        } else if (args.length == 3 && admin && args[0].equalsIgnoreCase("set")) {
            for (Power p : Power.values()) out.add(p.id());
        } else if (args.length == 3 && admin && args[0].equalsIgnoreCase("config") && args[1].equalsIgnoreCase("power")) {
            for (Power p : Power.values()) out.add(p.id());
        } else if (args.length == 3 && admin && args[0].equalsIgnoreCase("settings")
                && List.of("enable", "disable", "toggle", "on", "off").contains(args[1].toLowerCase(Locale.ROOT))) {
            for (World w : Bukkit.getWorlds()) out.add(w.getName());
            for (String name : plugin.powers().disabledWorlds()) if (!out.contains(name)) out.add(name);
        }
        if (args.length >= 2 && args[0].equalsIgnoreCase("chat") && sender instanceof Player p) out.addAll(plugin.chat().complete(p, Arrays.copyOfRange(args, 1, args.length)));
        String last = args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(last));
        return out;
    }
}

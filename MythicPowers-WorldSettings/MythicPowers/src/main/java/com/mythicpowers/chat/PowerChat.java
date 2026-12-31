package com.mythicpowers.chat;

import com.mythicpowers.MythicPowers;
import com.mythicpowers.combat.Combat;
import com.mythicpowers.power.AbilitySpec;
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
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;

/**
 * Talking to a power (4.0.0; it was here before, from 2.3.0 to 2.5.0): /power chat ember how are you. Only the player sees what the two of them say.
 * <p>
 * Every power has a character of its own, and the rarer it is, the prouder. It understands what people usually say (Brain), knows what is going on in
 * the game (Now), tells jokes and stories, remembers what it said already, and is offended if somebody is rude (Talk). All of its words are in
 * src/main/resources/chat/talk.js. It is no AI: nothing is sent anywhere, and it costs nothing.
 */
public final class PowerChat {

    private static final String FILE = "chat/talk.js";
    /** What Tab offers, and what /power chat alone shows as things to try. */
    private static final List<String> STARTERS = List.of("hello", "who are you", "tell me a joke", "tell me a story", "how are you", "what can you do", "tell me a secret",
            "who is the strongest");
    /** The longest message a power reads, in letters. */
    private static final int LONGEST = 200;

    private final MythicPowers plugin;
    private final Lines lines = new Lines();
    /** Null if the text file is missing in the jar: then nobody can talk. */
    private final Brain brain;
    /** Every power's name in small letters: how it is written, and its rarity in small letters. */
    private final Map<String, String> names = new LinkedHashMap<>(), rarities = new HashMap<>();
    /** The conversations since the player joined. Nothing of them is saved. */
    private final Map<UUID, Map<Power, Talk>> talks = new HashMap<>();
    /** When each player wrote their last message. */
    private final Map<UUID, Long> wrote = new HashMap<>();

    public PowerChat(MythicPowers plugin) {
        this.plugin = plugin;
        for (Power power : Power.values()) {
            names.put(FirstWords.id(power), power.displayName());
            rarities.put(FirstWords.id(power), power.rarity().label().toLowerCase(Locale.ROOT));
        }
        brain = read() ? new Brain(lines, names.keySet()) : null;
        if (brain == null) {
            plugin.getLogger().warning("Nobody can talk to their power: this jar has no " + FILE
                    + ". The folder src/main/resources/chat has to be on GitHub too when the jar is built.");
        }
    }

    private boolean read() {
        try (InputStream in = plugin.getResource(FILE)) {
            return in != null && lines.read(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException ex) {
            return false;
        }
    }

    private boolean set(String name) { return plugin.getConfig().getBoolean("chat." + name, true); }

    private double num(String name, double def) { return Math.max(0, plugin.getConfig().getDouble("chat." + name, def)); }

    /** True if players can talk to their power on this server (chat.enabled). */
    public boolean on() { return brain != null && set("enabled"); }

    /** Admins may talk to every power, to get to know them; everyone else only to their own one (chat.only-own-power). */
    private boolean any(Player p) { return !set("only-own-power") || p.hasPermission("mythicpowers.admin"); }

    // ------------------------------------------------------------------ the command

    /** /power chat <args>: "ember how are you", or only "how are you" for the player's own power. */
    public void run(Player p, String[] args) {
        String no = problem(p);
        if (no != null) {
            p.sendMessage(Text.msg(no, NamedTextColor.RED));
            return;
        }
        Power own = plugin.powers().get(p), named = args.length == 0 || compares(args, own) ? null : named(args[0], own), power = named != null ? named : own;
        if (power == null || own == null && !any(p)) {
            p.sendMessage(Text.msg("You don't have a power yet! Use /power roll to get one.", NamedTextColor.RED));
            return;
        }
        if (args.length == 0) {
            help(p, power);
            return;
        }
        long now = System.currentTimeMillis();
        if (now - wrote.getOrDefault(p.getUniqueId(), 0L) < num("cooldown", 1.5) * 1000) {
            p.sendMessage(Text.msg("One thing at a time. Wait a moment.", NamedTextColor.GRAY));
            return;
        }
        wrote.put(p.getUniqueId(), now);
        String said = String.join(" ", named != null ? Arrays.copyOfRange(args, 1, args.length) : args).trim(), message = said.length() > LONGEST ? said.substring(0, LONGEST) : said;
        if (!message.isEmpty()) {
            p.sendMessage(Component.text("You → ", NamedTextColor.DARK_GRAY).append(Component.text(power.displayName(), power.theme().text()))
                    .append(Component.text(": " + message, NamedTextColor.GRAY)));
        }
        // it thinks for a moment before it answers
        long delay = Math.round(Math.min(10, num("answer-delay", 0.8)) * 20);
        if (delay <= 0) answer(p, power, message);
        else Bukkit.getScheduler().runTaskLater(plugin, () -> answer(p, power, message), delay);
    }

    /** Why this player can't talk to a power right now, or null. */
    private String problem(Player p) {
        PowerManager pm = plugin.powers();
        if (brain == null) return "The powers can't talk on this server: their words are missing in the plugin (the console says more).";
        if (!pm.worldEnabled(p.getWorld())) return pm.offReason(p.getWorld());
        if (!on()) return "Talking to powers is turned off on this server.";
        if (!pm.canUse(p)) return "You don't have permission to use powers.";
        if (pm.isRolling(p)) return "Your roll isn't over yet. Your power will talk to you once it is yours.";
        return null;
    }

    /** "ember or void?" asks the player's own power about two others, and isn't a message to the first of them. */
    private static boolean compares(String[] args, Power own) {
        return args.length >= 3 && List.of("or", "vs", "versus", "and").contains(Brain.bare(args[1])) && named(args[0], own) != null && named(args[2], own) != null;
    }

    /** The power this word names (a small typo in the player's own one is fine), or null. */
    private static Power named(String word, Power own) {
        String w = Brain.bare(word);
        for (Power power : Power.values()) if (w.equals(FirstWords.id(power)) || w.equals(power.id()) || w.equalsIgnoreCase(power.name())) return power;
        return own != null && Brain.typo(w, FirstWords.id(own)) ? own : null;
    }

    /** /power chat alone: how it works, with things to try. */
    private void help(Player p, Power power) {
        String start = "/power chat " + FirstWords.id(power) + " ";
        TextColor color = power.theme().text();
        p.sendMessage(Text.msg(Component.text("Talk to your power: ", NamedTextColor.GRAY)
                .append(Component.text(start + "<message>", color).clickEvent(ClickEvent.suggestCommand(start))
                        .hoverEvent(HoverEvent.showText(Component.text("Click to write to " + power.displayName(), NamedTextColor.YELLOW))))));
        TextComponent.Builder tries = Component.text().append(Component.text("  Try: ", NamedTextColor.DARK_GRAY));
        for (int i = 0; i < STARTERS.size(); i++) {
            String one = STARTERS.get(i);
            if (i > 0) tries.append(Component.text(" · ", NamedTextColor.DARK_GRAY));
            tries.append(Component.text(one, color).clickEvent(ClickEvent.runCommand(start + one)).hoverEvent(HoverEvent.showText(Component.text(start + one, NamedTextColor.YELLOW))));
        }
        p.sendMessage(tries.build());
        p.sendMessage(Component.text("  Only you can see what the two of you say. The rarer a power, the prouder it is.", NamedTextColor.DARK_GRAY));
    }

    /** What Tab offers after /power chat: names of powers first, then things to say. */
    public List<String> complete(Player p, String[] args) {
        if (args.length == 0 || problem(p) != null) return List.of();
        Power own = plugin.powers().get(p);
        List<String> all = new ArrayList<>();
        if (args.length == 1) {
            if (own != null) all.add(FirstWords.id(own));
            if (any(p)) for (Power power : Power.values()) if (power != own) all.add(FirstWords.id(power));
        } else if (args.length == 2 && named(args[0], own) != null) all.addAll(STARTERS);
        return all;
    }

    /** A player left: the conversations are over. */
    public void forget(Player p) {
        talks.remove(p.getUniqueId());
        wrote.remove(p.getUniqueId());
    }

    // ------------------------------------------------------------------ the answer

    private void answer(Player p, Power power, String message) {
        if (!p.isOnline() || !on() || !plugin.pluginOn() || !plugin.powers().canUse(p)) return;
        Talk talk = talks.computeIfAbsent(p.getUniqueId(), k -> new EnumMap<>(Power.class)).computeIfAbsent(power, k -> new Talk(lines, brain, names, rarities, FirstWords.id(power)));
        Now facts = new Now(p, power, talk);
        long now = System.currentTimeMillis();
        Talk.Answer a = plugin.powers().get(p) != power && !any(p) ? talk.stranger() : message.isEmpty() ? talk.poke(now) : talk.answer(message, facts, now);
        // (built for this player: their own keys, and the icons only if they have the pack)
        try (Clients.View v = Clients.view(p)) {
            p.sendMessage(name(power, talk, now).append(Component.text(" » ", NamedTextColor.DARK_GRAY)).append(text(facts, a)));
        }
        if (set("sound")) FirstWords.voice(p, power, 0.5f);
    }

    /** The power's name in front of what it says: clicking it writes back, and pointing at it shows its character and how it feels. */
    private Component name(Power power, Talk talk, long now) {
        int mood = talk.mood(now);
        Component name = plugin.firstWords().name(power);
        Component face = mood == 0 ? Component.empty() : Component.text(mood == 1 ? " (annoyed)" : " (offended)", mood == 1 ? NamedTextColor.GOLD : NamedTextColor.RED).decoration(TextDecoration.BOLD, false);
        return Component.empty().append(name).append(face).clickEvent(ClickEvent.suggestCommand("/power chat " + FirstWords.id(power) + " "));
    }

    /** What it says, in a light shade of its colour, and in between what it does (between two stars) in grey. */
    private static Component text(Now facts, Talk.Answer a) {
        TextComponent.Builder out = Component.text();
        String[] parts = a.line().split("\\*", -1);
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].isEmpty()) continue;
            Component part = facts.fill(parts[i], a);
            if (i % 2 == 0) out.append(part);
            else out.append(Component.text("*", NamedTextColor.GRAY).append(part).append(Component.text("*")).decoration(TextDecoration.ITALIC, true));
        }
        return out.color(FirstWords.light(facts.power)).build();
    }

    // ------------------------------------------------------------------ facts

    /** What is true in the game right now, for one player and the power they talk to. */
    private final class Now implements Talk.Facts {
        private final Player p;
        private final Power power;
        private final Talk talk;
        private final PowerManager pm = plugin.powers();
        private final Stats stats = plugin.stats();

        Now(Player p, Power power, Talk talk) {
            this.p = p;
            this.power = power;
            this.talk = talk;
        }

        @Override
        public Map<String, String> players() {
            Map<String, String> out = new HashMap<>();
            // (nobody finds out this way that somebody invisible is online)
            for (Player other : Bukkit.getOnlinePlayers()) if (!other.equals(p) && p.canSee(other)) out.put(Brain.bare(other.getName()), other.getName());
            return out;
        }

        @Override
        public List<String> abilities() { return List.of(spec(1).name(), spec(2).name(), spec(3).name()); }

        @Override
        public boolean moods() { return set("moods"); }

        @Override
        public String now(String topic, int slot) {
            World world = p.getWorld();
            boolean sky = world.getEnvironment() == World.Environment.NORMAL;
            return switch (topic) {
                case "ability" -> pm.kills(p) >= pm.requiredKills(power, Math.max(1, slot)) ? "ability" : "locked";
                case "cooldown" -> cooling().isEmpty() ? "ready" : "cooldown";
                case "passive" -> pm.hasPassive(power) ? "passive" : "nopassive";
                case "kills" -> pm.kills(p) == 0 ? "kills0" : "kills";
                case "streak" -> stats.streak(p) == 0 ? "streak0" : "streak";
                case "mastery" -> !stats.masteryOn() ? "masteryoff" : stats.mastery(p, power) == 0 ? "mastery0" : "mastery";
                case "unlock" -> locked() == 0 ? "unlocked" : "unlock";
                case "healthy" -> p.getHealth() <= Combat.maxHealth(p) * 0.3 ? "healthlow" : "health";
                case "time" -> !sky ? "notime" : world.getTime() >= 13000 && world.getTime() < 23000 ? "timenight" : "timeday";
                case "card" -> plugin.getConfig().getBoolean("reroll-card.enabled", true) && plugin.getConfig().getBoolean("reroll-card.craftable", true) ? "card" : "nocard";
                case "weather" -> !sky ? "noweather" : !world.hasStorm() ? "clear" : world.isThundering() ? "storm" : "rain";
                default -> topic;
            };
        }

        @Override
        public Map<String, String> theirs(String raw) {
            String said = " " + plain(raw) + " ";
            Map<String, String> best = null;
            int most = 4;
            for (Power other : Power.values()) for (int slot = 1; slot <= Power.SLOTS && other != power; slot++) {
                AbilitySpec it = pm.spec(other, slot);
                String name = plain(it.name());
                if (name.length() <= most || !said.contains(" " + name + " ")) continue;
                most = name.length();
                best = Map.of("ability", it.name(), "other", other.displayName(), "info", it.description());
            }
            return best;
        }

        private static String plain(String text) { return text.toLowerCase(Locale.ROOT).replaceAll("['\u2019]", "").replaceAll("[^a-z0-9]+", " ").trim(); }

        /** A piece of a line with everything in { } filled in. */
        Component fill(String text, Talk.Answer a) {
            TextComponent.Builder out = Component.text();
            Matcher blank = Talk.BLANK.matcher(text);
            int at = 0;
            while (blank.find()) {
                if (blank.start() > at) out.append(Component.text(text.substring(at, blank.start())));
                out.append(word(blank.group(1), a));
                at = blank.end();
            }
            if (at < text.length()) out.append(Component.text(text.substring(at)));
            return out.build();
        }

        /** What one of the { } means. {Thing} is the same as {thing}, but with a capital letter. */
        private Component word(String key, Talk.Answer a) {
            String low = key.toLowerCase(Locale.ROOT), text = a.words().get(low);
            int slot = Math.max(1, a.slot());
            if (text == null) switch (low) {
                case "a1", "a2", "a3" -> {
                    return named(low.charAt(1) - '0');
                }
                case "k1", "k2", "k3" -> {
                    return Keys.combo(pm.combo(p, power, low.charAt(1) - '0'), NamedTextColor.YELLOW);
                }
                case "ability" -> {
                    return named(slot);
                }
                case "key" -> {
                    return Keys.combo(pm.combo(p, power, slot), NamedTextColor.YELLOW);
                }
                default -> text = fact(low, slot, a);
            }
            return Component.text(key.equals(low) ? text : Talk.capital(text));
        }

        private String fact(String what, int slot, Talk.Answer a) {
            Location at = p.getLocation();
            return switch (what) {
                case "player" -> talk.nick() != null ? talk.nick() : p.getName();
                case "power" -> power.displayName();
                case "own" -> pm.get(p) == null ? "nobody" : pm.get(p).displayName();
                case "chance" -> percent(pm.chance(power));
                case "secret" -> percent(java.util.Arrays.stream(Power.values()).filter(x -> x.rarity() == com.mythicpowers.power.Rarity.SECRET).mapToDouble(pm::chance).sum());
                case "powers" -> String.valueOf(Power.values().length);
                case "info" -> a.topic().equals("passive") ? pm.passiveDescription(power) : spec(slot).description();
                case "passive" -> power.passive().name();
                case "kills" -> count(pm.kills(p), "kill");
                case "deaths" -> count(stats.deaths(p), "death");
                case "streak" -> count(stats.streak(p), "kill");
                case "best" -> stats.bestStreak(p) == 0 ? "0" : count(stats.bestStreak(p), "kill");
                case "needs" -> count(pm.requiredKills(power, a.topic().equals("unlock") ? Math.max(1, locked()) : slot), "kill");
                case "next" -> spec(Math.max(1, locked())).name();
                case "cooling" -> cooling();
                case "mastery" -> Stats.roman(stats.mastery(p, power));
                case "hp" -> Text.num(Math.round(p.getHealth() * 5) / 10.0);
                case "maxhp" -> Text.num(Math.round(Combat.maxHealth(p) * 5) / 10.0);
                case "clock" -> String.format(Locale.ROOT, "%d:%02d", (p.getWorld().getTime() / 1000 + 6) % 24, p.getWorld().getTime() % 1000 * 60 / 1000);
                case "world" -> place(p.getWorld());
                case "xyz" -> at.getBlockX() + ", " + at.getBlockY() + ", " + at.getBlockZ();
                default -> "...";
            };
        }

        private AbilitySpec spec(int slot) { return pm.spec(power, slot); }

        /** An ability's name in the power's colour. Pointing at it shows what it does. */
        private Component named(int slot) {
            AbilitySpec spec = spec(slot);
            return Component.text(spec.name(), power.theme().text()).hoverEvent(HoverEvent.showText(Component.text(spec.description(), NamedTextColor.GRAY)));
        }

        /** The slot that is unlocked next, or 0 if all of them are. */
        private int locked() {
            int next = 0;
            for (int slot = 1; slot <= Power.SLOTS; slot++) {
                int need = pm.requiredKills(power, slot);
                if (need > pm.kills(p) && (next == 0 || need < pm.requiredKills(power, next))) next = slot;
            }
            return next;
        }

        /** "Broadside (4 s), The Ghost Ship (80 s)", or "" if nothing is recharging. */
        private String cooling() {
            if (pm.get(p) != power) return "";
            List<String> out = new ArrayList<>();
            for (int slot = 1; slot <= Power.SLOTS; slot++) {
                double left = pm.remaining(p, slot);
                if (left > 0) out.add(spec(slot).name() + " (" + (int) Math.ceil(left) + " s)");
            }
            return String.join(", ", out);
        }
    }

    // ------------------------------------------------------------------ small things

    /** "5 kills", "1 kill", "no kills". */
    private static String count(int number, String what) { return (number == 0 ? "no" : String.valueOf(number)) + " " + what + (number == 1 ? "" : "s"); }

    /** 0.013 -> "1.3%". */
    private static String percent(double share) {
        double percent = share * 100;
        return (percent > 0 && percent < 0.05 ? "less than 0.1" : Text.num(Math.round(percent * 10) / 10.0)) + "%";
    }

    /** "the Nether"... for the usual worlds, and the name of any other one. */
    private static String place(World world) {
        String name = world.getName();
        World.Environment kind = world.getEnvironment();
        if (name.equalsIgnoreCase("world") && kind == World.Environment.NORMAL) return "the Overworld";
        if (name.endsWith("_nether") && kind == World.Environment.NETHER) return "the Nether";
        if (name.endsWith("_the_end") && kind == World.Environment.THE_END) return "the End";
        return name;
    }
}

package com.mythicpowers.fx;

import com.mythicpowers.MythicPowers;
import com.mythicpowers.power.Power;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Real recordings under MythicPowers' own sounds (4.0.0). Until 3.1.0 everything a player with the resource pack heard was worked out by a computer
 * (sounds/generate-sounds.js). Those sounds are still there, quieter, for the weight of it, and on top of them are recordings out of the game that everybody
 * has already: thunder, wood, chains, wolves, breath. They are played much deeper than Minecraft plays them, two or three at once, so nobody recognizes
 * them. Nothing has to be downloaded for them, and players without the pack hear them too.
 * <ul>
 * <li>CAST: every one of the 120 abilities has its own when it is used, and no two are the same.
 * <li>REAL: what is under every other sound of the plugin.
 * </ul>
 * How loud each of them is was measured (the way radio stations do it: the loudest 0.4 seconds, weighted like ears do), so that all of them are about
 * as loud as the others. One that is recorded too quietly is played twice at once.
 */
public final class Voices {

    private Voices() {}

    /** One recording: its name in Minecraft, how high, how loud (above 1: twice), and how many ticks later. */
    private record Layer(String key, float pitch, float volume, int delay) {}

    /** How loud the plugin's own sound is where a recording is under it. */
    static final float OWN = 0.6f;

    private static final Map<String, List<Layer>> CASTS = new HashMap<>();
    private static final Map<String, Layer> UNDER = new HashMap<>();

    /** An ability a line: name,pitch,volume,delay of each recording. */
    private static final String CAST = """
            EREBUS_1 entity.warden.dig,0.7,0.56,0 entity.shulker.open,0.5,1,0 block.sculk_sensor.clicking,0.5,0.71,6
            EREBUS_2 block.end_gateway.spawn,0.6,0.36,0 entity.enderman.scream,0.5,0.18,0 block.portal.trigger,1.4,0.29,0
            EREBUS_3 entity.wither.spawn,0.5,0.35,0 entity.warden.roar,0.5,0.37,8 block.portal.travel,0.5,0.38,20
            STARFALL_1 item.trident.thunder,1.5,0.4,0 block.glass.break,0.5,0.93,0 entity.illusioner.mirror_move,0.6,0.67,8
            STARFALL_2 item.mace.smash_air,0.6,0.69,0 block.chain.place,0.5,1.76,0 entity.blaze.shoot,0.6,0.35,4
            STARFALL_3 entity.lightning_bolt.thunder,0.6,0.6,0 block.bell.resonate,0.5,0.82,0 item.trident.thunder,0.7,0.32,12
            CIPHER_1 block.beacon.deactivate,0.5,0.9,0 block.sculk_sensor.clicking,0.5,0.89,0 ui.stonecutter.take_result,0.5,0.84,4
            CIPHER_2 item.shears.snip,0.5,1.62,0 block.shulker_box.close,0.5,0.41,4 ui.stonecutter.take_result,0.5,1,0
            CIPHER_3 block.trial_spawner.close_shutter,0.5,2,0 block.vault.activate,0.5,1.38,4 entity.elder_guardian.curse,0.6,0.36,0
            SERAPH_1 item.trident.throw,0.5,1,0 entity.breeze.deflect,0.5,0.72,0 block.beacon.power_select,0.7,0.51,0
            SERAPH_2 block.conduit.activate,0.6,1.78,0 entity.generic.burn,0.6,0.5,0 block.bell.use,0.5,0.12,0
            SERAPH_3 entity.ender_dragon.flap,0.6,1,0 item.elytra.flying,1.3,1,0 block.beacon.activate,0.6,0.93,4
            NIGHTFALL_1 entity.phantom.swoop,0.6,1,0 entity.wither.shoot,0.6,0.18,0 item.spear.lunge_3,0.5,0.48,3
            NIGHTFALL_2 block.anvil.use,0.5,0.59,0 entity.zombie.infect,0.5,1.27,0 block.creaking_heart.spawn,0.5,0.74,5
            NIGHTFALL_3 entity.warden.nearby_closest,0.6,0.88,0 entity.wolf_angry.growl,0.5,1.3,0 entity.phantom.ambient,0.5,1.41,10
            WRAITH_1 entity.ghast.ambient,0.5,1,0 entity.vex.charge,0.5,1.72,0 entity.ghast.scream,0.5,0.15,6
            WRAITH_2 entity.enderman.teleport,0.5,0.69,0 entity.player.attack.crit,0.6,0.71,4 entity.phantom.bite,0.6,0.34,5
            WRAITH_3 block.bell.resonate,0.5,1.3,0 entity.skeleton.converted_to_stray,0.5,0.97,6 entity.ghast.ambient,0.6,0.8,12
            UMBRA_1 item.firecharge.use,0.5,0.62,0 entity.ghast.shoot,0.6,0.62,0 entity.blaze.ambient,0.5,0.3,0
            UMBRA_2 block.lava.extinguish,0.5,0.7,0 item.firecharge.use,0.6,0.62,0 entity.generic.burn,0.5,0.5,4
            UMBRA_3 entity.ender_dragon.growl,0.5,0.29,0 block.end_portal.spawn,0.5,0.32,0 entity.dragon_fireball.explode,0.5,0.2,14
            PANDORA_1 block.barrel.open,0.7,0.78,0 entity.evoker.cast_spell,0.6,0.84,0 entity.witch.celebrate,0.6,0.47,5
            PANDORA_2 block.chest.open,0.5,1.29,0 block.note_block.banjo,0.6,0.94,4 entity.evoker.prepare_wololo,0.6,0.64,0
            PANDORA_3 block.ender_chest.open,0.5,0.88,0 entity.vex.charge,0.6,1.72,6 entity.ghast.scream,0.6,0.22,10
            EMBER_1 item.flintandsteel.use,0.6,2,0 entity.tnt.primed,0.7,1,0 item.firecharge.use,0.7,0.44,0
            EMBER_2 entity.blaze.ambient,0.6,0.48,0 item.firecharge.use,0.5,0.49,0 entity.breeze.idle_air,0.6,0.65,0
            EMBER_3 entity.generic.explode,0.5,0.36,0 block.lava.ambient,0.5,1.33,0 entity.ravager.roar,0.5,0.18,4
            GLACIER_1 entity.snow_golem.shoot,0.5,1.32,0 block.heavy_core.place,0.7,1.78,0 entity.snowball.throw,0.5,1.32,0
            GLACIER_2 entity.player.hurt_freeze,0.6,1.72,0 item.wolf_armor.crack,0.5,0.44,0 entity.creaking.twitch,0.5,1.4,0
            GLACIER_3 block.glass.break,0.5,0.93,0 entity.breeze.idle_air,0.6,1,0 entity.player.hurt_freeze,0.5,1,5
            VAMPIRE_1 entity.bat.takeoff,0.7,0.73,0 entity.bat.loop,0.7,0.93,0 entity.bat.ambient,0.6,0.22,5
            VAMPIRE_2 block.shulker_box.close,0.5,0.58,0 entity.zombie.attack_wooden_door,0.5,0.24,3 entity.warden.heartbeat,0.7,0.79,8
            VAMPIRE_3 block.brewing_stand.brew,0.5,1,0 entity.witch.drink,0.5,0.86,5 entity.warden.nearby_closer,0.6,0.93,0
            TREMOR_1 block.anvil.destroy,0.5,0.79,0 item.mace.smash_ground,0.6,0.56,0 block.grindstone.use,0.5,1.26,0
            TREMOR_2 block.piston.extend,0.5,1.76,0 item.mace.smash_ground_heavy,0.7,0.58,0 entity.iron_golem.damage,0.5,0.56,0
            TREMOR_3 entity.warden.dig,0.5,0.56,0 entity.lightning_bolt.impact,0.5,0.26,0 entity.ravager.stunned,0.5,0.3,8
            ZEPHYR_1 entity.wind_charge.wind_burst,0.6,0.74,0 entity.breeze.jump,0.6,0.76,0 item.elytra.flying,1.5,0.85,4
            ZEPHYR_2 entity.breeze.inhale,0.6,2,0 entity.breeze.shoot,0.6,0.5,14 entity.ender_dragon.flap,0.7,0.75,14
            ZEPHYR_3 item.trident.riptide_3,0.6,0.65,0 entity.breeze.idle_air,0.5,0.91,0 weather.rain.above,0.6,0.92,0
            AEON_1 block.bell.use,0.5,0.22,0 item.mace.smash_air,0.5,0.55,4 block.lever.click,0.5,1.58,0
            AEON_2 block.portal.trigger,1.6,0.41,0 block.comparator.click,0.5,2,0 entity.illusioner.prepare_mirror,0.5,1.6,0
            AEON_3 block.bell.resonate,0.6,1.3,0 block.respawn_anchor.ambient,0.5,1.6,0 block.bell.use,0.6,0.17,6
            GRAVITON_1 item.mace.smash_air,0.5,0.69,0 entity.firework_rocket.launch,0.5,0.78,0 block.anvil.land,0.5,0.62,14
            GRAVITON_2 entity.shulker.shoot,0.5,0.94,0 block.respawn_anchor.charge,0.5,0.92,0 entity.breeze.idle_air,0.7,0.72,0
            GRAVITON_3 block.respawn_anchor.deplete,0.5,0.89,0 entity.shulker.teleport,0.5,0.69,0 entity.warden.sonic_charge,0.5,0.27,0
            GEODE_1 block.glass.break,0.6,0.93,0 item.trident.throw,0.7,1,0 block.decorated_pot.shatter,0.6,0.99,0
            GEODE_2 block.decorated_pot.shatter,0.5,1.4,0 block.beacon.power_select,0.9,0.58,0 block.glass.break,0.7,0.37,0
            GEODE_3 item.mace.smash_ground,0.5,0.56,0 item.wolf_armor.crack,0.6,0.55,0 block.pointed_dripstone.land,0.5,1.78,3
            GRIMOIRE_1 item.bundle.insert_fail,0.6,1,0 item.trident.throw,0.9,0.62,0 entity.evoker.prepare_summon,0.7,0.56,0
            GRIMOIRE_2 block.barrel.close,0.5,1,0 entity.zombie.attack_wooden_door,0.6,0.24,12 block.enchantment_table.use,0.5,1,0
            GRIMOIRE_3 block.enchantment_table.use,0.6,1.7,0 entity.illusioner.cast_spell,0.5,0.84,0 entity.elder_guardian.curse,0.5,0.45,0
            ASHBORN_1 entity.ender_dragon.flap,0.7,1,0 entity.blaze.shoot,0.5,0.62,0 entity.phantom.ambient,0.7,1.26,0
            ASHBORN_2 item.totem.use,0.5,0.17,0 entity.turtle.egg_crack,0.5,1.95,0 item.firecharge.use,0.6,0.44,0
            ASHBORN_3 entity.blaze.shoot,0.6,0.62,0 item.totem.use,0.7,0.15,0 entity.ender_dragon.flap,0.5,0.94,4
            ODINSON_1 item.trident.thunder,0.8,0.5,0 item.trident.throw,0.5,0.87,0 item.mace.smash_air,0.7,0.49,0
            ODINSON_2 item.trident.riptide_2,0.6,0.76,0 entity.lightning_bolt.thunder,1.2,0.42,10 block.beacon.activate,0.8,0.83,0
            ODINSON_3 entity.lightning_bolt.thunder,0.7,0.6,0 entity.elder_guardian.ambient,0.5,0.62,0 entity.warden.emerge,0.8,0.22,4
            TENGU_1 item.armor.equip_iron,0.6,2,0 entity.player.attack.sweep,0.5,1,2 item.spear.attack,0.5,1,9
            TENGU_2 item.crossbow.shoot,0.6,1,0 entity.phantom.swoop,0.9,0.73,0 entity.bat.takeoff,0.5,0.52,0
            TENGU_3 entity.breeze.wind_burst,0.5,0.64,0 entity.pillager.celebrate,0.5,0.34,0 item.goat_horn.sound.3,0.8,0.16,0
            BRAMBLE_1 entity.panda.bite,0.5,1,0 block.slime_block.break,0.5,1.58,0 entity.slime.squish,0.5,1,0
            BRAMBLE_2 item.lead.tied,0.5,2,0 entity.creaking.sway,0.5,1.97,0 item.crossbow.hit,0.5,0.84,4
            BRAMBLE_3 entity.creaking.activate,0.5,1,0 block.creaking_heart.spawn,0.6,0.93,0 entity.creaking.ambient,0.5,2,8
            TORRENT_1 entity.drowned.swim,0.6,0.95,0 entity.dolphin.play,0.5,0.79,0 entity.generic.drink,0.5,0.66,0
            TORRENT_2 entity.player.splash.high_speed,0.5,0.52,0 item.trident.riptide_1,0.5,0.84,0 entity.player.swim,0.6,0.4,0
            TORRENT_3 entity.elder_guardian.ambient,0.6,0.62,0 block.bubble_column.whirlpool_inside,0.5,1.86,0 entity.squid.squirt,0.5,0.72,5
            MIASMA_1 entity.bee.loop_aggressive,0.7,0.68,0 entity.silverfish.ambient,0.6,1,0 entity.egg.throw,0.5,0.83,0
            MIASMA_2 entity.camel.ambient,0.5,1.4,0 entity.slime.jump,0.5,1.58,0 entity.player.burp,0.6,1,5
            MIASMA_3 block.brewing_stand.brew,0.6,1,0 entity.puffer_fish.blow_out,0.5,1.66,0 entity.witch.ambient,0.5,0.46,0
            VOLT_1 entity.creeper.primed,0.6,1.38,0 entity.guardian.ambient,0.6,0.53,0 entity.breeze.charge,0.6,1,0
            VOLT_2 entity.lightning_bolt.impact,0.9,0.36,0 item.lead.untied,0.5,1.74,0 block.redstone_torch.burnout,0.5,0.56,0
            VOLT_3 block.beacon.power_select,0.5,0.91,0 entity.guardian.ambient,0.6,0.53,0 entity.lightning_bolt.impact,0.7,0.26,6
            ECHO_1 block.note_block.didgeridoo,0.8,1,0 entity.warden.tendril_clicks,0.6,0.65,0 block.bell.use,0.8,0.14,0
            ECHO_2 entity.warden.sniff,0.6,1.27,0 entity.ghast.warn,0.6,0.43,8 block.sculk_shrieker.shriek,0.6,0.4,10
            ECHO_3 entity.warden.sonic_charge,0.6,0.38,0 block.note_block.basedrum,0.5,0.69,0 block.sculk_shrieker.shriek,0.5,0.45,6
            ALCHEMIST_1 entity.splash_potion.throw,0.5,1.32,0 item.bottle.fill,0.5,1.45,0 entity.witch.throw,0.6,0.97,0
            ALCHEMIST_2 item.bottle.fill_dragonbreath,0.5,0.82,0 entity.witch.celebrate,0.5,0.47,0 entity.lingering_potion.throw,0.5,1,0
            ALCHEMIST_3 block.smithing_table.use,0.5,0.95,0 block.beacon.activate,0.5,1,0 block.anvil.use,0.6,0.42,0
            DRAKON_1 entity.ender_dragon.growl,0.8,0.29,0 entity.phantom.bite,0.5,0.48,4 entity.hoglin.attack,0.5,0.43,4
            DRAKON_2 entity.ender_dragon.growl,0.6,0.29,0 entity.ravager.roar,0.6,0.23,0 entity.wind_charge.wind_burst,0.5,0.47,0
            DRAKON_3 entity.ender_dragon.ambient,0.6,0.29,0 entity.ender_dragon.flap,0.5,1,4 entity.ender_dragon.shoot,0.5,0.62,12
            REAPER_1 item.shears.snip,0.5,1.29,0 entity.player.attack.sweep,0.6,1,0 entity.wither_skeleton.ambient,0.5,2,0
            REAPER_2 entity.evoker.ambient,0.5,1,0 entity.blaze.ambient,0.5,0.24,0 entity.wither_skeleton.ambient,0.6,2,5
            REAPER_3 entity.wither.ambient,0.5,0.32,0 block.bell.resonate,0.5,0.92,0 entity.warden.nearby_close,0.5,1.82,8
            FENRIR_1 entity.wolf_big.growl,0.6,0.83,0 entity.wolf_angry.whine,0.7,0.39,0 entity.wolf_grumpy.ambient,0.6,0.68,5
            FENRIR_2 entity.wolf_angry.growl,0.6,1.3,0 entity.ravager.attack,0.6,0.46,4 entity.warden.dig,0.9,0.28,0
            FENRIR_3 entity.ravager.roar,0.5,0.29,0 entity.wolf_big.ambient,0.5,0.38,3 entity.polar_bear.warning,0.5,0.41,0
            DJINN_1 entity.breeze.shoot,0.5,0.63,0 entity.player.attack.knockback,0.5,1.3,4 block.copper_chest.open,0.5,0.6,0
            DJINN_2 entity.illusioner.mirror_move,0.5,0.94,0 entity.illusioner.prepare_blindness,0.5,1,0 entity.pillager.celebrate,0.8,0.21,0
            DJINN_3 entity.sniffer.digging,0.5,1,0 entity.warden.emerge,0.6,0.35,0
            ARACHNE_1 entity.spider.ambient,0.6,1.32,0 item.crossbow.hit,0.5,1,0 block.tripwire.detach,0.5,1.33,4
            ARACHNE_2 entity.spider.ambient,1.4,1.32,0 entity.egg.throw,0.5,1,0 entity.silverfish.ambient,0.8,1,6
            ARACHNE_3 entity.spider.ambient,0.5,1.32,0 entity.creaking.twitch,0.5,1,5 entity.ravager.ambient,0.5,0.29,9
            CORSAIR_1 block.barrel.open,0.5,0.78,0 item.flintandsteel.use,0.5,1.72,3 entity.pillager.ambient,0.5,0.43,0
            CORSAIR_2 block.barrel.close,0.5,1,0 entity.goat.ram_impact,0.5,1.33,0 entity.fishing_bobber.splash,0.5,0.2,9
            CORSAIR_3 item.goat_horn.sound.3,0.6,0.32,0 entity.drowned.ambient,0.5,2,5 block.bell.use,0.6,0.15,0
            FERRUM_1 block.iron_door.close,0.6,1.36,0 block.anvil.use,0.5,0.74,0 entity.guardian.ambient,0.8,0.33,0
            FERRUM_2 entity.horse.armor,0.5,1,0 item.nautilus_saddle_equip,0.5,0.92,4 block.grindstone.use,0.6,1.41,0
            FERRUM_3 block.respawn_anchor.charge,0.5,0.92,0 block.piston.contract,0.5,0.94,0 entity.warden.sonic_charge,0.9,0.24,0
            CANVAS_1 entity.panda.sneeze,0.6,0.88,0 entity.glow_squid.squirt,0.5,0.75,0 ui.loom.take_result,0.5,1.53,0
            CANVAS_2 item.bucket.empty,0.6,1.68,0 entity.squid.squirt,0.6,0.72,0 item.bucket.fill,0.5,1.33,3
            CANVAS_3 entity.piglin.celebrate,1.2,0.7,0 entity.vindicator.celebrate,0.8,0.41,4 item.bundle.insert_fail,0.5,1,0
            PSION_1 entity.shulker.shoot,0.7,0.94,0 entity.evoker.prepare_wololo,0.5,0.64,0 block.portal.ambient,0.8,0.22,0
            PSION_2 entity.illusioner.prepare_blindness,0.6,1.33,0 entity.warden.listening_angry,0.6,0.58,0 entity.endermite.ambient,0.5,1,5
            PSION_3 entity.zombie.destroy_egg,0.5,1.68,0 block.shulker_box.open,0.5,0.54,0 entity.evoker.celebrate,0.5,0.68,6
            PHARAOH_1 entity.zombie.attack_wooden_door,0.5,0.34,0 entity.sniffer.digging_stop,0.5,1,0 block.beacon.activate,0.7,0.93,8
            PHARAOH_2 item.nautilus_saddle_equip,0.7,1,0 block.bell.use,0.7,0.15,0 entity.husk.ambient,0.5,1,0
            PHARAOH_3 entity.husk.ambient,0.6,1.57,0 item.mace.smash_ground_heavy,0.5,0.46,6 entity.sniffer.digging,0.6,0.72,0
            MEDUSA_1 item.wolf_armor.crack,0.5,0.55,0 entity.elder_guardian.curse,0.8,0.4,0 entity.cat.hiss,0.6,0.79,0
            MEDUSA_2 block.note_block.flute,0.6,0.98,0 entity.cat.hiss,0.5,1,0 entity.puffer_fish.sting,0.5,0.83,0
            MEDUSA_3 entity.elder_guardian.curse,0.5,0.64,0 entity.creaking.activate,0.7,1,4 block.vault.open_shutter,0.5,0.66,6
            ARES_1 item.shield.block,0.5,0.51,0 entity.horse.gallop,0.5,0.56,4 entity.pillager.celebrate,0.6,0.3,0
            ARES_2 item.armor.equip_netherite,0.5,1.95,0 item.shield.block,0.6,0.51,0 block.anvil.land,0.7,0.31,0
            ARES_3 item.goat_horn.sound.3,0.9,0.36,0 entity.horse.angry,0.5,1,4 block.barrel.close,0.5,0.79,0
            MORPHEUS_1 entity.goat.screaming.milk,0.7,0.94,0 block.note_block.chime,0.5,1.5,0 entity.phantom.ambient,0.9,1.26,0
            MORPHEUS_2 block.chest.close,0.5,1,0 block.composter.fill_success,0.5,1.33,0 entity.warden.nearby_closest,0.7,0.7,7
            MORPHEUS_3 entity.ravager.celebrate,0.5,0.51,0 block.note_block.bell,0.5,1.26,0 entity.enderman.stare,0.6,0.26,0
            COLOSSUS_1 entity.firework_rocket.shoot,0.5,1.32,0 block.dispenser.launch,0.5,1.32,0 entity.iron_golem.repair,0.6,0.37,0
            COLOSSUS_2 entity.iron_golem.damage,0.6,0.79,0 block.piston.contract,0.6,1,0 entity.warden.agitated,0.5,0.53,0
            COLOSSUS_3 block.respawn_anchor.set_spawn,0.5,1,0 block.trial_spawner.ominous_activate,0.5,0.51,0 entity.breeze.charge,0.5,1,4
            """;

    /** The plugin's own sounds that have the recording of the same name under them: name,pitch,volume. */
    private static final String REAL = """
            block.amethyst_cluster.break,0.7,1 block.amethyst_cluster.place,0.7,1 block.anvil.land,0.7,1 block.beacon.activate,0.7,1
            block.beacon.deactivate,0.7,1 block.beacon.power_select,0.7,1 block.bell.resonate,0.7,1 block.brewing_stand.brew,0.7,1
            block.chest.locked,0.7,1 block.chorus_flower.grow,0.7,1 block.conduit.activate,0.7,1 block.conduit.deactivate,0.7,1
            block.enchantment_table.use,0.7,1 block.end_portal.spawn,0.7,1 block.end_portal_frame.fill,0.7,1 block.fire.extinguish,0.7,0.85
            block.glass.break,0.7,1 block.heavy_core.place,0.7,1 block.iron_door.close,0.7,1 block.piston.extend,0.7,1
            block.respawn_anchor.charge,0.7,1 block.respawn_anchor.deplete,0.7,1 block.sculk_shrieker.shriek,0.7,1 block.trial_spawner.about_to_spawn_item,0.7,1
            block.vault.open_shutter,0.7,1 entity.arrow.shoot,0.8,1 entity.blaze.shoot,0.7,1 entity.breeze.wind_burst,0.7,0.93
            entity.dragon_fireball.explode,0.7,0.62 entity.ender_dragon.flap,0.8,1 entity.ender_dragon.growl,0.75,0.62 entity.ender_dragon.shoot,0.7,1
            entity.enderman.teleport,0.7,1 entity.evoker.cast_spell,0.7,1 entity.evoker.prepare_attack,0.7,1 entity.firework_rocket.blast,0.7,1
            entity.firework_rocket.large_blast,0.7,1 entity.firework_rocket.launch,0.7,1 entity.fishing_bobber.retrieve,0.7,1 entity.fishing_bobber.throw,0.7,1
            entity.generic.explode,0.75,0.67 entity.illusioner.cast_spell,0.7,1 entity.illusioner.mirror_move,0.7,1 entity.iron_golem.attack,0.7,1
            entity.item.break,0.7,0.57 entity.lightning_bolt.impact,0.8,0.46 entity.lightning_bolt.thunder,0.85,0.8 entity.phantom.bite,0.7,0.45
            entity.phantom.flap,0.8,1 entity.phantom.swoop,0.7,1 entity.player.attack.sweep,0.65,1 entity.player.hurt_freeze,0.7,1
            entity.player.hurt_sweet_berry_bush,0.7,1 entity.player.splash,0.7,1 entity.puffer_fish.blow_up,0.7,1 entity.ravager.roar,0.7,0.7
            entity.slime.squish,0.7,1 entity.splash_potion.break,0.7,1 entity.vex.charge,0.7,1 entity.warden.heartbeat,0.85,0.92
            entity.warden.sonic_boom,0.7,0.79 entity.wither.break_block,0.7,0.5 entity.wither.shoot,0.7,0.54 entity.wither.spawn,0.8,0.4
            entity.wolf.growl,0.7,1 entity.zombie.attack_iron_door,0.7,0.72 item.book.page_turn,0.8,1 item.firecharge.use,0.7,0.85
            item.mace.smash_ground_heavy,0.85,1 item.shield.block,0.7,0.55 item.trident.hit,0.7,1 item.trident.return,0.7,1
            item.trident.riptide_1,0.7,1 item.trident.riptide_3,0.7,1 item.trident.thunder,0.85,0.68
            """;

    static {
        for (String line : CAST.strip().split("\\R")) {
            String[] part = line.strip().split(" ");
            List<Layer> all = new ArrayList<>();
            for (int i = 1; i < part.length; i++) all.add(layer(part[i]));
            CASTS.put(part[0], List.copyOf(all));
        }
        for (String one : REAL.strip().split("\\s+")) {
            Layer l = layer(one);
            UNDER.put(l.key, l);
        }
    }

    private static Layer layer(String text) {
        String[] p = text.split(",");
        return new Layer(p[0], Float.parseFloat(p[1]), Float.parseFloat(p[2]), p.length > 3 ? Integer.parseInt(p[3]) : 0);
    }

    /** The recordings of an ability, for the tests: their names, or an empty list. */
    public static List<String> of(Power power, int slot) { return CASTS.getOrDefault(power.name() + "_" + slot, List.of()).stream().map(Layer::key).toList(); }

    /** Somebody uses this ability: everybody close by hears what it sounds like. An ultimate is heard further away. */
    public static void cast(MythicPowers plugin, Player p, Power power, int slot) {
        boolean far = Power.isUltimateSlot(slot);
        for (Layer l : CASTS.getOrDefault(power.name() + "_" + slot, List.of())) {
            if (l.delay <= 0) play(p.getLocation(), l, far);
            else Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (p.isOnline()) play(p.getLocation(), l, far);
            }, l.delay);
        }
    }

    private static void play(Location at, Layer l, boolean far) {
        if (at.getWorld() == null) return;
        double reach = far ? 40 : 24;
        for (Player o : at.getWorld().getPlayers()) {
            double away = Math.sqrt(o.getLocation().distanceSquared(at));
            if (away > reach || Sounds.silent(o)) continue;
            // (Minecraft lets a sound end after 16 blocks: whoever is further away hears it from closer by, and quieter)
            Location from = at;
            float loud = l.volume;
            if (away > 12) {
                from = o.getLocation().add(at.toVector().subtract(o.getLocation().toVector()).multiply(12 / away));
                loud *= (float) (1 - 0.75 * (away - 12) / (reach - 12));
            }
            twice(o, from, l.key, SoundCategory.PLAYERS, loud, l.pitch);
        }
    }

    /** A sound of the plugin is played for this player: the recording under it. Returns how loud the plugin's own one should be. */
    static float under(Player p, Location at, String key, SoundCategory category, float volume, float pitch) {
        Layer l = UNDER.get(key);
        if (l == null) return 1;
        // (above 1 a volume only means that it is heard further away)
        twice(p, at, l.key, category, volume > 1 ? volume : volume * l.volume, Math.max(0.5f, Math.min(2f, pitch * l.pitch)));
        return OWN;
    }

    private static void twice(Player p, Location at, String key, SoundCategory category, float volume, float pitch) {
        if (volume < 0.01f) return;
        if (volume <= 1 || volume > 2) {
            p.playSound(at, "minecraft:" + key, category, volume, pitch);
            return;
        }
        for (int i = 0; i < 2; i++) p.playSound(at, "minecraft:" + key, category, volume / 2, pitch);
    }
}

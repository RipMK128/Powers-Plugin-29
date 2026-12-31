# MythicPowers (Paper 1.21.11)

On their first join every player stands their own **Trial** (4.0.0): seven stones break out of the ground, each with a sealed power in it. Six of them
break, and the one that is left is theirs: 1 of **40 powers** (see below). Every power has **2 abilities and an ultimate**, and no two of the 120 are alike.
The rarest rarity is **VoidBorn**: it holds **Void** and **Eclipse**, 1 roll in 100 lands on one of them, and they are the only powers with a passive (2.4.0).
Your power's orb floats at your left side, a skill bar beside the hotbar shows your abilities, and you can talk to your power:
`/power chat ember how are you?`. Everything starts with one command, `/power`.
Whoever unlocks an ability sees a film about it (4.6.0).
When you get a power it speaks to you, and the rarer it is, the prouder it is (2.3.0).

**4.6.1:** fixes for the film, and one for the roll.
- Whoever was in the middle of a jump when their film began was thrown out by the server when it was over ("Flying is not enabled on this server"). Now they land first, and somebody who
  falls from high up has their film once they are down.
- In the F5 view from behind it is the same film as in first person (it was seen from four blocks further back). In the F5 view from the front the camera still looks the wrong way: a game
  doesn't tell a server which view it has. Pressing F5 once more helps.
- What the dead have dropped doesn't wait for a killer anymore who has died, left or gone far away.
- An open chest or menu closes when the film begins. Whoever was under water has as much air afterwards as before.
- In the End, where it is never quite dark, things could be seen under the water before they came out of it.
- Without the resource pack, on Bedrock Edition, with an older pack from `sounds.url` and with games before 1.21.11 there is the title at once, as until 4.5.1.
- `/power intro` says why it doesn't work: somebody is in the air, dead, rolls, or has no power yet.
- The roll: clicking very fast on the last chain wrote an error into the console.

config.yml and the resource pack are the same as in 4.6.0.

**4.6.0:** **a film for every ability you unlock.** Whoever unlocks their second or third ability is lifted up out of the fight in a beam of light, and everything turns black. A light goes
on, they stand alone on black water that mirrors everything, and out of the dark comes what their new ability is made of.
- **A real film:** it has a camera of its own, with black bars, cuts, shaking and a poster with the name of the ability at the end. It is neither their own eyes nor the F5 view.
- **80 films, each with something else in it:** a spider as big as a house comes down on her thread, a clock strikes midnight, the kraken's arms come out of the water, two red eyes and
  a moon that smiles, a jack-in-the-box, a teddy bear that is bigger each time the light flickers... And each power says something in its own voice.
- **It is fair:** nobody can see or hurt them while they watch (about 15 seconds), what the player they killed has dropped waits for them, and then they fall out of the sky and are back where they stood.
  Others only see how they go up and come down. Sneaking ends it early (`unlock.intro-skippable`).
- `/power intro 2` or `/power intro 3` shows it once more. An admin can watch every one of them (`/power intro void 3`), or show it to somebody (`/power intro Steve void 3`).
- Nothing in the world changes, and nothing is saved: only the player's own game shows the film. Without the resource pack, on Bedrock Edition, and where something is built right under
  the top of the world there is a title, as before (`unlock.intro: false`: always).

config.yml changes over by itself (config-version 76). The resource pack has a few new letters for the film, so players' games download it once more.

**4.5.1:** small fixes for the new finishers and effects.
- **Inside houses and caves:** a body whose head went into the ceiling was drawn pitch black; now it stays under the roof, or nobody sees it there. Corsair's cannon stood on top of the
  ceiling and Miasma's toad in the wall; both look for the side with more room now.
- **Somebody who is shrunk dies as small as they are**, and what they turn into (gold, stone, ice...) is as small too.
- **A clear view:** the die, the hammer and the toad don't start right before the caster's eyes anymore, the fire of Firebird and Trail of Fire is low enough to see whom you fight, and
  whoever is hit doesn't stand inside a beam of light or a jack-in-the-box anymore.
- In the dark, ultimates stay lit until they are over, not only for a second. The light of a roll goes out at once when its player leaves.
- Nobody gets items out of the copy of a player, also not with `/kill @e`.

No setting changed, and neither did the resource pack.

**4.5.0:** **everything looks and feels stronger.** Damage and cooldowns are the same as before.
- **40 finishers:** whoever is killed by a player with a power dies the way that power wants it. A black hole swallows them, a giant foot flattens them, they turn to gold and
  break, a dragon's mouth comes out of the ground, they are deleted... It is a likeness of them that dies there, in their own skin and armor, so they can respawn at once, and nothing
  is dropped twice (`vfx.kill-effects`).
- **The ground breaks:** a hard hit throws up pieces of the real blocks, leaves a ring of broken ones for a moment, and the biggest ones make the ground go up and down like water.
  Nothing in the world is changed (`vfx.ground-breaks`).
- **Ultimates change the ground under them:** gold for Midas Touch, a clock face of quartz for Stroke of Midnight, magma and basalt around the Volcano, a night sky with stars under
  the Zodiac, sculk, crystal, sand, a chessboard... Players only see it, so it costs the server next to nothing.
- **Abilities light up the dark** (`vfx.light-up`), and only players see that light.
- **More than 40 abilities look new:** Shell Game and Yesterday send real copies of you, Save Point leaves a hologram of your enemy, Telekinesis takes pieces of the ground along, the
  wolf of True Form jumps over your head, the genie stands next to his fist, Black Ice is real ice, and what was small is big now.
- **The roll and a new ability:** the ground turns into stone, lapis, amethyst, gold, redstone or crying obsidian, depending on the rarity of your power, and it ripples when you unlock an ability.

config.yml changes over by itself (config-version 75). The resource pack didn't change.

**4.4.1:** Glacier's damage is no matter of luck anymore: Minecraft itself hurts whoever is frozen through, half a heart now and then, and that came on top of its abilities. All
three together took up to 9.9 of 10 hearts from somebody without armor. It counts now, like burning does. No setting changed.

**4.4.0:** **fair damage.** Some players said that abilities do too much, others that they do too little, and both were right: an ability took the same from everybody, while a sword takes
five times as much from somebody in iron as from somebody in the best netherite. So all 120 abilities were measured against somebody who stands, runs away and dodges.
- **Good armor protects a little:** full netherite with Protection IV takes 25% off ability damage, without Protection half of that, weaker armor less, no armor nothing
  (`damage.armor-protects-percent`, 0 = as before).
- **Normal abilities are equally strong:** 4.5 (Common) to 5.2 hearts (VoidBorn), and none takes more (`damage.max-per-ability`). Burning counts for that now: Eclipse's took 7.
- **Ultimates hit people who run away:** Earthquake, Crystal Tide, Kraken, The Pyramid, The Weaver, The Bad Dream, Poltergeist, The Last Word and others do more with every hit. 7 hearts are still the most.
- **Reach:** Skybound, Brushstroke, Halo, Egg of Rebirth, True Form, All Evils, The Last Word, Earthquake and Crystal Tide reach further.

config.yml changes over by itself (config-version 74); numbers that an owner has changed stay as they are. The resource pack didn't change.

**4.3.1:** small fixes for the new skill bar.
- A server that sends an older copy of the resource pack from its own link (`sounds.url`) got a scrambled skill bar. Its players see the simple bar until the new pack is there.
- The name of an ability stays where it is while its damage counts up, and never touches the number. Goals of more than 99 kills fit under the lock.
- `/power help`, `/power config` and the messages in the log say where the bar really is.

No setting changed, and neither did the resource pack.

**4.3.0:** **the skill bar in 16 times the detail.** Its pictures have four pixels where the game has one, so on GUI Scale 4 it is as sharp as the screen.
- **Every ability has a new picture**, cut out of its power's light and metal, and the power's orb turns in 3D in its dial.
- **Every rarity has its own dial:** iron, blue steel, amethyst crystals, gold with a crown and wings, crimson with horns, and for VoidBorn a dark moon that carries a star.
- **An ultimate that is ready burns in the colours of its power**, and the light in the dial shows how far the next one is.
- **The damage** of what you used jumps out in big numbers next to its name.
- **Kills in a row:** DOUBLE KILL, TRIPLE KILL, QUAD KILL, RAMPAGE, UNSTOPPABLE, GODLIKE. From the third one on the dial is on fire, with their number on it.

The settings are the same (config-version 73 only has new explanations). Players' games download the resource pack once more (about 10 MB).

**4.2.0:** **a completely new skill bar, beside the hotbar.** It is made of pictures in the resource pack again, and the chat never covers it.
- **Your power's orb moves in a dial**, with a ring in the colour of your rarity. While an ability is locked, the ring fills up with every kill.
- **Every ability has a big tile** in full colour, with your key under it. Ready: it glows. Recharging: energy rises in it like water, with the seconds on it.
- **An ultimate that is ready burns.** A locked ability is in chains, with your kills under it. Three kills in a row light a flame.
- **What you just used** is over the tiles, with the damage it did. A key pressed too early turns its tile red, and it shakes.
- Players without the resource pack get the bar of 4.1.0 above the hotbar, which needs none.

config.yml: `hud.style: tiles` is new (`bar` brings the old one back for everybody), and so is `hud.side` (config-version 72). Players' games download the resource pack once more.

**4.1.0:** **better on real ground, a fuller skill bar, and a cleverer chat.** Every new ability was filmed on hills, in a forest and in a house.
- **Nothing climbs into the sky anymore.** At a cliff everything that runs over the ground (Fenrir's wolves, the Plague Toad, Arachne's spiders, the Doodle Army...) went up by
  one block with every step, instead of down. Dominoes, the warriors of Phalanx and the cannons of Broadside stand on the ground on a slope too.
- **Nothing blocks the caster's view:** Poltergeist's furniture keeps away from your face, no warrior gets stuck right beside you, and the chains of the Trial fly past
  you smaller. The black floor under Morpheus' bed is only as big as the bed, so it doesn't stick out of a hill.
- **The skill bar** is fuller: nine cells when an ability is ready, and the seconds slide into the bar while it recharges, so there are no empty gaps.
- **/power chat understands much more:** "should I...?", "where is my orb?", "how do I reroll?", "how many powers are there?", "my ability doesn't work", and it knows the
  abilities of all the other powers ("what does Tripwires do?"). If you tell it something about your day it listens, instead of saying that it didn't hear you.
- Its powers count right again: there are eight Mythics now, not six.
- The skill bar and a power's first words wait while you look at the "You died!" screen.

No setting changed, and neither did the resource pack.

**4.0.0:** **ten new powers, a new roll, a new skill bar, and your power talks to you again.**
- **10 new powers with 30 new abilities:** Arachne and Corsair (Common), Ferrum and Canvas (Rare), Psion and Pharaoh (Epic), Medusa and Ares (Legendary), Morpheus
  and Colossus (Mythic). Every rarity comes up as often as before. Tremor's Boulder Belt was too much like Seraph's Halo, so it is something new: **Dominoes**.
- **The Trial**, a completely new roll. The Fallen Star is gone.
- **The skill bar needs no resource pack anymore.** It is made of Minecraft's own item pictures: every ability has one, with your key, cells that fill up while
  it recharges, and the seconds. The menus look like before.
- **Real sounds.** Every one of the 120 abilities has a sound of its own, made of two or three real recordings, and there are recordings under all the other sounds
  too, so nothing sounds like a computer made it.
- **The orb stays where it is.** It is always as big, further away from you, and at exactly the same place at your left when you turn quickly, stop or teleport: your own
  game keeps it there in every frame. You never see it in first person.
- **`/power chat <power> <message>`:** every power has a character of its own, there are nearly 3000 answers, and it knows your kills, your health, the weather and the time.
- **Only one command.** /powers and /mp are gone, everything is /power. `/power help` fits on the screen, a command with a typo tells you what you meant, and `/power
  ember` shows you Ember. `/power list` is a menu in which every rarity has a row.
- Fixed: Heat Seekers gave an error when its caster went through a portal, Poltergeist and Trojan Horse hit whoever stands right in the middle.

**3.1.0:** **you can see what you are doing, and your keys do what you press.** Everything was looked at in the real game, by who casts and by who is hit.
- **Whoever casts has a clear view.** The rings, pillars and flying lights of a cast stood right around the caster, so every ability began with a wall of light
  before their eyes. Everybody else still sees them (`vfx.own-cast-effects: true` brings them back). The same for the light when you unlock an ability, get a
  power, use a Reverse Card or are low on health.
- **Whoever is hit too.** Many things abilities are made of are as big as a house, and who was hit stood inside of them: with Death Walks they saw only
  black for four seconds. What hides more than half of your view is gone for you (only for you) until you are out of it (`fx/Sight.java`). The numbers over your
  own head don't cover your screen anymore.
- **Three taps are three taps.** A server that stood still for a moment catches up with very fast ticks, so the time for the next tap was over too early, and
  Shift + F three times cast ability 2 and then ability 1 instead of the ultimate. Taps are now counted in real time (`util/Beat.java`).
- **The roll fits every place and every screen.** It is bigger (`roll.size`), its words are easier to read, and when the star hits the ground the blast takes along
  the trees and walls between you and it: only in your own game, and they are back when the roll is over (`roll.clear-view`). Every click counts, also with a
  wall in front of you. You stand still without your view shaking, and on the first join the roll waits until the loading screen is gone.
- **Aiming is easier.** An ability that goes to where you look goes to the enemy right beside your crosshair. Until now it landed far behind them, on the next hill.
- **Aim at the head and it hits.** What is thrown or shot (flasks, stars, blades, the lightning wire) only hit near the middle of a body, so it flew right through
  whoever was aimed at above the chest from close by. Now the whole body counts.
- **Nobody is pulled right into your face anymore** (Snapping Jaws, Harvest, Last Candle, Totality), Angry Forest and Kraken are open towards you, Death stands next to
  whom he hunts and not on top of them, and Pandora's box stands where you see it.
- **Constellation** draws the Big Dipper into the sky over your enemies, and its stars are what falls on them.
- /power stats shows how well you know the power you have, not one you only had for a moment.
- The console reads `Shift + F` in /power help, not `key.sneak + key.swapOffhand`.

**3.0.0:** **a completely new roll, the Fallen Star, and the four old ones are gone.**
- Your sky turns to night, something glints far away, and a star comes right at you and crashes into the ground in front of you. Three hits break its shell of
  rock, and a crystal star comes out. From then on every hit makes it hold its breath: it breaks, or it becomes rarer. So every hit counts, and nobody knows
  before the last one.
- Every rarity looks and sounds different: from Legendary up a pillar of light goes up and pieces of the crater float around it, with Mythic lightning strikes,
  and VoidBorn begins with everything going out.
- Then it bursts, its rays stand around the light in the middle like a crown, the powers of that rarity flash past, and one stays. Its name slams down, the
  things its abilities are made of circle it, and at the end it flies around you and stays at your side as your orb.
- In a cave or a house it breaks out of the ground instead. Bedrock and old Java players have it on their screen.
- The Cards of Fate, the Reel of Fate, the Awakening and the wheel are out of the plugin, and so are their settings (`roll.style`, the three intros and
  `roll.signature-endings`): config.yml changes over by itself. The resource pack has 9 new 3D things and 5 new sounds for it.

**2.14.1:** **swords work together with abilities, and a few bugs are gone.**
- **A sword (or an arrow) hits right after an ability.** Minecraft lets nobody be hurt twice within half a second, and an ability started that half second too: a
  sword did nothing right after an ability, and nothing at all while an ability that hits again and again went on. Now abilities leave it alone.
- **A combo really can't kill somebody with full health anymore.** Some long ultimates outlasted the 4 seconds of the protection against combos: after ability 1 and 2
  their last hits did full damage again. Now an ability belongs to its combo until it is over. And burning counts too: flames do nothing beyond 7❤.
- Behind You, and everything else that puts somebody somewhere, never puts them outside the world border.
- Players in the same Minecraft team (`/team`, friendly fire off) aren't aimed at, pulled or thrown by each other's abilities. (They were never hurt.)
- Worthy with a radius below 0.9 and Deep Breath with a range of 3 or less (config.yml) gave an error in the middle of the ability.
- A Crafter and a cartography table don't use up a Reverse Card as if it were paper.

No setting changed, and neither did the resource pack.

**2.14.0:** **the damage is fair now: not too much, and not too little.** Measured with all 90 abilities on somebody who stands, runs away and dodges, both
complaints were right. All three abilities at once took 15 to 21❤ within a second or two, whatever somebody wore, and some abilities never hit anybody who moved.
So less damage for everything could never fix it. Now:
- **One combo doesn't kill anymore.** One ability always does its full damage. After 7❤ in 4 seconds, whoever they came from, more hits do a fifth (their number is
  grey). All three abilities at once take a player from full health to about one heart. Two players together still kill.
- **Abilities 1 and 2 take at most 5.5❤** per cast (`damage.max-per-ability`), an ultimate 7❤ as before. Six Suns, Prism, Shadow Nail, Ring of Fire, Halo and Boulder Belt
  were as strong as ultimates.
- **What was too weak hits now:** Trail of Fire burns whoever you catch, Pendulum hangs where you look, Homecoming's feathers find somebody, Volcano aims ahead
  of whoever runs, Plague Toad is faster, Between Worlds, Jack-in-the-Box and Totality hold on to people, Loaded Dice jumps after them, and Earthquake, Crystal Tide,
  Creeping Fog and Black Ice reach further. Jet Stream hits harder.

To tune it use one setting: `damage.protection.burst-reduction` (0.8). Higher = combos kill slower, lower = faster. A single ability never changes with it.
An existing config.yml changes over by itself, and numbers that its owner had picked stay. The resource pack didn't change.

**2.13.0:** **no power dashes anymore.** Eight abilities threw their player at somebody. They have new versions now, in which you stay where you
stand, with the same name, damage and cooldown:
- Void, **Between Worlds**: you are gone from this world for a moment, and space tears open and folds in where you look.
- Tengu, **One Cut**: the blade goes through everyone in a straight line in front of you, and you don't.
- Fenrir, **Over the Shoulder**: the great wolf bursts out of the ground and throws the enemy over your head.
- Vampire, **Swarm of Bats**: the bats fly out without you and come back in a wide arc.
- Volt, **Live Wire**: a torn power line that cracks like a whip.
- Bramble, **Vine Swing**: the vine swings your enemy to and fro, into the others.
- Torrent, **Surf's Up**: your enemies ride the wave, whether they want to or not.
- Djinn, **Shell Game**: four doubles made of smoke run at the enemy, and none of them is you.

Zephyr's Jet Stream doesn't carry its own player along anymore, and Tremor's Catapult doesn't throw its own. What is left that brings you somewhere
else: Bifrost and Behind You teleport, Egg of Rebirth brings you back to your egg, and with Skybound, Six Wings and Burning Sky you fly.
An existing config.yml changes over by itself. The resource pack didn't change.

**2.12.0:** **the old effects are back, and they fit the 90 new abilities.** Since 2.8.0 light was drawn softly, and it looked like pictures.
Abilities, casts, hits and kills are made of flat panels with hard edges again, like until 2.7.0: pillars, rings made of pieces and diamonds
that fly. What abilities only got after that (the clock of Stroke of Midnight, the wheel of the zodiac, wings, fire, the ring around the Black
Moon) is put together from the same panels, so nothing is missing and nothing looks painted (see "The light" below). Beams are see-through at
their sides and bright inside, a flash is a glint instead of a big square, and nothing big stands right before the caster's eyes. Damage,
cooldowns, orbs, rolls and menus didn't change. An existing config.yml changes over by itself: `vfx.real-light` is `false` now, and whoever
liked the drawn light better sets it to `true`. Players' games download the resource pack once more.

**2.11.4:** **no particles around players anymore, unless they want them.** They were in the way in first person. Whoever likes them types
`/power particles on`, and `vfx.ambient-particles: true` turns them on for everybody who hasn't chosen. The orb and what abilities look like
didn't change. An existing config.yml changes over by itself. The resource pack didn't change.

**2.11.3:** tried on a real Paper server for the first time, with test players who cast all 90 abilities, open the menus and roll: everything works,
and one thing is fixed. After a teleport far away (`/home`, `/spawn`, another world) a player no longer saw their own orb, but the one that is
meant for everybody else, and that one lags behind them when they run. config.yml and the resource pack didn't change.

**2.11.2:** the orb grows and shrinks with its player: a giant (Fenrir's True Form) has a big one, and whoever Alchemist's Shrinking Brew makes
half as big has a small one. Until now it kept its size, so it stuck in the arm of somebody small. config.yml and the resource pack didn't change.

**2.11.1:** **your orb floats at your left side, also for yourself.** Since 2.8.0 your own one was small and in the upper corner of your
view: with F5 it was a speck over your head that went wherever you looked. Now you see it where everybody else sees it, at your left shoulder,
and it is bigger. It doesn't turn with you anymore either, it is just there (see "Your orb" below). In first person it isn't in your view:
press F5 to see it. `/power orbs on` and `off` stay, `/power orbs view` is gone. Also fixed: when an invisibility potion ran out, players saw
two orbs at their side.
An existing config.yml changes over by itself: the orb's size, height and distance get the new numbers, unless you had picked your own
(`vfx.aura-orb-size`, `-height`, `-distance`), and `vfx.aura-orb-own-view` is gone. The resource pack didn't change.

**2.11.0:** **VoidBorn is back, with Void and Eclipse in it.** (2.10.0 had called them Oblivion and Solaris and made them Mythic.) The
rarity has its own straight chance again, like until 2.9.4: 1 roll in 100 lands on it, about 1 in 200 for each of the two, and the six
Mythic powers are as likely as they were then. The two keep their new abilities of 2.10.0; how hard they hit and how fast they recharge
didn't change. The big title for the whole server is for VoidBorn rolls only again. Whoever has one of the two keeps it, with all their
kills, and is told its name once.
An existing config.yml changes over by itself. A file of 2.10.0 or 2.10.1 is kept as `config-before-2.11.yml`, and VoidBorn gets the chance
it had before those versions, if their copy (`config-before-2.10.yml`) is still there; otherwise it is the usual 1%. The resource pack didn't change.

**2.10.1:** a hunt for bugs in 2.10.0. Fixed: whoever an ability hides (Between Worlds, Crimson Hunt, Swarm of Bats...) vanished from
everybody's player list (TAB) too, as if they had left; abilities aimed at water appeared at the bottom of the lake (now they stand on its
surface, and a diver still gets the ground down there); Geode's first ability was called SHAT-TERSTAR on its card in `/power`, and long names
touched the edge of theirs; abilities dragged animals and villagers out of a claim; Save Point could put somebody into a block that had been
built there in the meantime; and if anything ever goes wrong while an ability begins, it still has its cooldown, nothing of it stays behind and
nobody stays invisible.

**2.10.0:** **90 new abilities, and no two of them are alike.** Until now all powers shared 34 kinds of abilities: seven of them had
the same prison, only in other colours. Now each of the 30 powers has three that nobody else has: a flytrap that waits for somebody, a giant
die, a coffin, a kraken, a volcano, a clock on the ground whose hands sweep through everyone (see "The 120 abilities" below). How hard they
hit and how fast they recharge is exactly what it was.
Void was called Oblivion and Eclipse Solaris, both were Mythic, and the VoidBorn rarity was gone (2.11.0 took all of that back). Their
abilities have the grandest looks of all, and while one of their ultimates goes on, night falls for everybody within 80 blocks
(`vfx.dark-sky`). The list of other abilities that a server could let its players choose
from (`choices.enabled`, off since 1.34.0) is gone.
An existing config.yml changes over by itself: the old abilities leave the file, and what was set
about ability 1, ability 2 and the ultimate (how hard they hit, their own cooldown, on or off) counts for the new ones. The old file is
kept as `config-before-2.10.yml`. Players' games download the resource pack once more (about 6 MB).

**2.9.4:** **the same cooldowns for every power:** 15 seconds for ability 1, 30 for ability 2 and 100 for the ultimate. Until now every
ability had its own (12 to 36 seconds, ultimates 2 to 3 minutes). They are three numbers in one place now: `/power config` ›
Abilities, or `abilities:` in config.yml. An existing config.yml changes over by itself, for every power; if somebody had picked
cooldowns, the old file is kept as `config-before-2.9.4.yml`.

**2.9.3:** **the light around players is back.** Specks, sparks, rings, lightning and the orb's stream of light are around everybody
again, exactly like in 2.9.0. Whoever doesn't want them types `/power particles off`, and `/power orbs off` for the orb; what a
player chose in 2.9.2 stays. An existing config.yml changes over by itself.

**2.9.2:** **every player chooses.** `/power orbs on` or `off`: the orb at your side (off = nobody sees one around you).
`/power particles on` or `off`: the light that floats around you. Both are in the `/power` menu too, and they stay when you log out.
Until somebody chooses, they have their orb and no particles (since 2.9.3 they have both). `/power orb`, which only changed your
own view of it, is `/power orbs view` now (2.11.1 took that out).

**2.9.1:** **no more light around players** (2.9.3 brought it back). Specks, sparks, rings and lightning no longer float around
somebody who casts nothing, and the orb no longer leaves a stream of light behind. Only the orb is left, at everybody's side. What
abilities and ultimates look like is the same.

**2.9.0:** **30 powers.** The twenty that 1.40.0 had added are out again (their names are under "The 40 powers" below). Whoever had one of
them gets a new power for free the next time they join, and keeps all their kills. Every rarity is as likely as it was: with fewer
powers a Mythic one would suddenly have been almost twice as likely, so the weights in config.yml go up by themselves
(`rarity-weights`), also where you had changed them. A copy of your old file is kept as `config-before-2.9.yml`. The whole Codex fits on
one page, and the resource pack is about a megabyte smaller (about 4 MB), so players' games download it once more.

**2.8.1:** fixed: **the names over other players' heads were gone** (their orb rode on them in everybody's game, see "Your orb");
wings, shields and signs were a little ahead of somebody who runs; everybody saw only dust where the owner's link (`sounds.url`)
still has an older pack; players without the resource pack saw no effects at all where `vfx.other-versions-particles` is off; the dealer
of the Cards of Fate left with one of Minecraft's sounds; spikes and fire around an ultimate floated or were buried where the
ground isn't flat; ability names with signs like & or ! had little boxes on their cards in `/power`; `/power orb` said that it worked
on a server without orbs. A new test (`tests/ChaosTest.java`) lets eight players do random things all at once for a long time.

**2.8.0:** **real light, dark sounds, and an orb that never leaves you.** Until now every effect was made of flat, coloured
squares. Now it is drawn light: explosions that billow and turn to smoke, lightning, shock waves, a magic circle for every kind
of power, sparks in the shape of each one (flames, snowflakes, skulls, feathers...), tornadoes, portals, and hands and spikes
that come out of the ground (see "The light" below). Every ultimate shows something of its power: wings that beat, a wraith or
a skull over the caster, an eye in the sky, fire. It takes less than half as many entities as before. All 114 sounds are made
anew with models of real throats, bones, iron, stone, storms and caves: darker, scarier, and less like a computer (see
"Sounds"). Your orb rides on you now, so it doesn't lag behind, doesn't vanish, and you also see it yourself (see "Your orb").
The Cards of Fate are bigger, drawn cards with an eye on their back, and a hooded figure deals them. `/power` is a screen of its
own with a card for every ability. The skill bar shows how far it is to your next unlock and how much your last cast did. An
existing config.yml changes over by itself, and players' games download the resource pack once more (about 5 MB).

**2.7.0:** **a new skill bar, dark menus, and a long list of fixed bugs.** The line of text above the hotbar is a real skill
bar now: your orb and a tile for every ability, with the cooldown turning away like the hand of a clock (see "The skill bar"
below). Every menu has the same dark look. What happens around you (an ultimate, a kill, meteors) is in a bar at the top of the
screen, so it never covers your cooldowns. Fixed, among others: shots flew through walls one block thick; a blink could end
half inside a wall and a rewind in blocks that somebody had put there; players hung in the air as if they were stuck when they
came down from an ultimate; a vortex or a tornado dragged players out of a spawn or a claim where nobody can hurt them; the
Reverse Card was lost when its player left right after using it, and used up when they only opened a chest; coming back to the
server ended a silence; and after a `/reload` the items of an open menu could be taken out. An existing config.yml changes over
by itself, and players' games download the resource pack once more. HOW-TO-BUILD.txt lists everything.

**2.6.0:** **a power only speaks when you get it.** It says what it thinks of that, in the chat and on the screen, and
nothing more: `/chat` and talking out loud are gone (see "Its first words" below). The Common powers, which were humble
until now, are proud too. An existing config.yml changes over by itself.

**2.5.0:** **ascending is gone again:** no souls, no forms with wings and gifts, no last blast and no `/power ascend`. Kill
streaks, mastery and the statistics stay.

**2.4.0:** **only the VoidBorn powers have a passive.** Void and Eclipse give Fire Resistance II, Strength II, Speed II and
Dolphin's Grace II, for as long as a player has them. The other 48 powers have no passive effect at all. An existing
config.yml changes over by itself (see "Passives" below). After a teleport or a leap nobody takes fall damage until they
land.

**2.3.1:** bug fixes. Warnings above the hotbar stay long enough to read, leaving a cage or a leap by a teleport no longer
throws players around, Rewind can't undo a death, a death that another plugin cancels is no kill, statistics are always saved
when the server stops, a chat line is never taken for a setting after you opened a menu again, and a power always answers a
serious message, even before its first words.

**2.3.0:** **the powers speak.** Each of the 50 powers has its own personality, and the rarer it is, the more arrogant it is.
When you get it, it says what it thinks of that: "So THIS is the mortal who gets my power." (see "Its first words" below).
Until 2.6.0 you could also talk to it with `/chat`.

**2.2.1:** the orbs that abilities make don't spin either: they point where they fly (see "Your orb" below).

**2.2.0:** **one orb** instead of three that circle you. It floats at your left side, about as big as a head, it doesn't
spin, and it points the way you look. A cast throws it forward (see "Your orb" below). `vfx.aura-orb-style: circle`
brings the circling orbs back.

**2.1.0:** no more Minecraft heads. Every power has **its own 3D orb**, made only for MythicPowers, and every ability type
and menu button its own drawn icon (see "The orbs and icons" below). They come in the MythicPowers Resource Pack, which
now goes through the game's own port, so no other port has to be open. `/power pack` (it was `/power sounds`) sends it
again.

**2.0.0 "Ascension"** (2.5.0 took ascending out again; kill streaks, mastery and the statistics stayed): fight to fill your **souls** (the damage you deal and take, and your kills). When they are full,
stand still and hold Sneak (or type `/power ascend`) and you **ascend**: for 20 seconds you wear your power's form, with
wings, a crown and a sigil of light in the power's own colours. Your abilities recharge twice as fast, you take less
damage and hit harder, pressing Jump in the air beats your wings, and every form has a **gift** of its own (lightning,
fire, frost, a pull, healing, a shield that hits back, faster recharge, or a hit that goes right through you). When the
time is up the form breaks in one last blast. Also new: **kill streaks** (everyone is told), **mastery** of each power
(the more you play it, the bigger its form's wings), and `/power stats` and `/power top`. Every number is in config.yml
(the ascension, streaks and mastery sections).

**1.47.0:** even better sounds: a real-sounding room around every sound, voices and choirs made from a model of
real vocal folds and a five-formant throat, shots and swoops that really fly away or rush past (Doppler), and three
different takes of every power's cast and hit sounds so they never repeat exactly.

**1.46.0:** every sound is darker, heavier and scarier, and less synthetic: no glitter or tinkling (magic crackles
and whispers), war horns and drums in a minor key instead of bright fanfares, deep old bells, creature voices that
drift and croak like real throats. The roll's tunes are in a minor key too.

**1.45.5:** bug fixes: a roll that breaks while starting no longer leaves the player stuck; Swap no longer pulls
players out of protected areas (it hits first and only swaps if the hit counts); one player's error no longer stops
everyone's orbs and HUD; key taps don't carry over to another world.

**1.45.4:** the orbs around a player all look the same (the same size, light and path), whatever their abilities are
doing; an orb only pops for a moment when its ability is ready again.

**1.45.3:** Bedrock players see the Reverse Card's picture too, through Geyser (see "Reverse Card" below).

**1.45.2:** the Reverse Card has its own picture, a red reverse card, in the MythicPowers Resource Pack (see "Reverse
Card" below).

**1.45.1:** the Cards of Fate look a little better: a gold diamond around the star on every card's back, and a soft
light behind the card you look at that follows your picked card, taking each rarity's colour as its back climbs.

**1.45.0:** Void has 3 orbs like every other power and no orb glows (`vfx.aura-orb-glow`); Eclipse's ultimate uses
Eclipse's own orb, like Void's ultimate, instead of a flat black ball; and every sound is deeper and heavier: no more
tiny high tinkles, chirps and squeaks (see "Sounds" below).

**1.44.0:** a new roll, **the Cards of Fate** (`roll.style: cards`, the new default): a deck of five gold-edged cards
shuffles and deals itself out face down; you look at a card and click to pick it. It trembles, its back lights up
through the rarities, and it turns over to show your power; then the other cards show what else was there, often a
rarer power right beside yours. Then the same reveal as the reel (see "The Cards of Fate" below). The Reel of Fate is
still there: `roll.style: reel`.

**1.43.0:** the Reel of Fate is a slot machine you play: you pull its lever and stop the reel yourself, a near miss
creeps toward the rarer card and falls back, the card climbs up the rarities to its own, and your power's name is forged
letter by letter under confetti. It looks the part too: real cards with bright rims, a neon glow, a lit middle slot,
gems on the corners, a "✦ REEL OF FATE ✦" sign with a shine, motion blur at speed and rays of light behind your power
(see "The Reel of Fate" below).

**1.41.0:** MythicPowers has its own sounds: every one of the 114 sounds it plays is made from scratch for it, none is a
Minecraft sound (see "Sounds" below). The GitHub build makes them, so the build file changed: see HOW-TO-BUILD.txt.

**1.40.0:** Eclipse (Umbra) is back in VoidBorn next to Void, and twenty new powers came, five each for Legendary,
Epic, Rare and Common (2.9.0 took these twenty out again), so Mythic is much rarer to roll.

**1.39.0:** an ability you aim at someone (the Chain, Prison, Mark, Tether, Hook, Swap and Hex types, ultimates too)
still goes on cooldown when you miss. Before, "No target in sight" let you try again for free; now it says
"✖ Missed: no target in sight (on cooldown)", fizzles in front of you and the cooldown starts like after any cast (without
the cast effects). `abilities.cooldown-on-miss` (new section `abilities:`, `true`) turns it off again. Other reasons an
ability can't go off (no space to teleport, nothing to rewind, riding something) still cost nothing.

## Every Minecraft version (1.42.0)
The server runs Paper 1.21.11, but players can join on other Java versions (through ViaVersion, plus ViaBackwards for
older ones) and on Bedrock Edition: phones, consoles and Windows (through Geyser and Floodgate). MythicPowers finds out
which game each player has (`util.Clients`: Floodgate or Geyser for Bedrock, also Floodgate's player ids when it only
runs on a proxy, and ViaVersion's API for the Java version; all asked by name, so none of them is needed) and adapts:

- **Keys.** Bedrock and Java 1.8 have no swap-hands key (F). Unless they picked their own keys, they start with
  `controls.bedrock-keys`: Sneak + Jump (ability 1), Jump twice quickly (ability 2), Sneak twice quickly (the
  ultimate); every Bedrock device has those, and ViaBackwards sends them from old Java versions too. `/power keybinds`
  and "Press a key" work for them like for anyone, without the F keys in the list. Bedrock shows key names in text
  as "key.sneak", so its players get words instead: Sneak, Jump, Offhand (and on the bar Sneak+Jump, Jump², Sneak²).
- **Effects.** Every effect is made of display entities. Bedrock shows the floating orbs not at all and every
  panel of light as a square; Java before 1.19.4 gets full-size blocks and armor stands. So those players never get
  the displays (`PlayerTrackEntityEvent` is cancelled for them) and `fx.ParticleView` draws each one near them for them
  alone with dust in its colours every 2 ticks: beams, bars and pillars as dots along their length, sparks as dots,
  rings as circles facing them, the orbs as glowing dots. `vfx.other-versions-particles`
  turns it off, `vfx.other-versions-particle-limit` (60) caps the dust per player per update.
- **The roll.** A reel made of particles can't be read, so their roll plays on the screen (`gui.TitleRoll`): power names
  flash past in their rarity colours, slower and slower, with ticks and a heartbeat, and stop on their power; then the
  normal reveal.
- **Icons.** Icons inside text (the bar, chat) are letters of the resource pack's own font (2.1.0), so only players who
  have the pack get them, on Java from 1.16 and on Bedrock through Geyser. Everyone else gets each power's symbol
  instead (`Heads.icon` while `Clients.view` is open).

## The light (2.12.0)
Everything that shines is a text display, which the game moves, turns, grows and fades smoothly, always at full brightness. Nothing of it
comes from Minecraft, and no picture file is in this folder. There are two looks, and `Displays.real` says which one is on:

- **Flat panels** (`vfx.real-light: false`, the usual one): text displays with a coloured background, so flat squares, turned and stretched
  into pillars, beams and diamonds that fly (`Displays.quad`). What a panel alone can't be is a letter of the resource pack's font whose
  picture is put together from panels: bars, diamonds, wedges and rings of pieces, with hard edges and in one colour (`fx/PanelArt.java`).
- **Drawn light** (`vfx.real-light: true`, the look of 2.8.0 to 2.11.4, and always in the rolls: `Displays.look`): the same letters with
  soft pictures of glows, smoke, fire and lightning (`fx/LightArt.java`). Then every power also has sparks in its own shape, 21 kinds
  (`LightFont.spark`), its own magic circle under every cast, one of eight (`LightFont.circle`), and an omen for its ultimates
  (`Displays.omen`).

Every picture has the same letter, size and middle in both looks (`fx/LightFont.java` picks the font), so an ability doesn't have to know
which one is on. The server draws all of them when it starts (about a second) and puts them into the resource pack.

- **Abilities are light and real things** (2.10.0): 84 things sculpted in code like the orbs, from a coffin to a kraken's arm, stand,
  fly, open and break in the world, with light around them. The Black Moon is ten blocks wide (see "The 120 abilities").
- **Nothing big starts right before anybody's own eyes**: sparks and flashes are small there (`Displays.room`), and nobody sees an explosion
  that they are inside of (`Displays.inside`). What is in front of the caster stays free.
- **Nothing flickers**: a graphics card can't tell which of two pictures is in front if they are in exactly the same place, so no
  two ever are. What is new on the ground lies on top of what is there (`Displays.lay`).
- **Who hasn't got the pack** (it is still loading, or they said no) sees the panels as they are, and coloured dust instead of the pictures
  and the 3D things (`fx/ParticleView.java`). Without a pack (`sounds.pack-host: none`) there are only panels.

For a new ability: `Displays` has a method for every shape of light, and `ability/Moves.java` everything else (see "How they are made"
below). A new picture needs both looks: one in `LightArt`, one in `PanelArt`. To see all of it without the game, MythicPowers-build on the
owner's Mac has a camera (`effects.sh`) that films abilities and rolls.

## The orbs and icons (2.1.0)
Until 2.0.0 every power's orb and icon was a Minecraft player head with a texture from a head database, which any other
plugin can use too. Now all of them are MythicPowers' own:

- **40 orbs**, one for each power: 3D models sculpted in code out of tiny cubes, and most of them move. Void is a black
  hole with a tilted, swirling ring of light, Aeon an hourglass whose sand never stops, Seraph an eye with six burning
  wings, Miasma a plague doctor's mask, Fenrir a wolf's head that bares its teeth...
- **135 things that abilities (and the Trial) are made of** (2.10.0): teeth, moons, a coffin, a volcano, wolves, a kraken's arms... (`Heads.Thing`).
- **120 ability icons**, one for every ability (2.10.0), **and 7 menu icons**, drawn as flat pictures in the colour of the power they
  belong to.

To see them all, open `sounds/orbs.html` in a browser: they are drawn there from the very models and pictures the game
gets, and "In the game" at the top shows a player with the orb of any power at their side (2.2.0). That page holds the
designs themselves. While the jar is built, `sounds/orbs.js` reads them out of it and writes the
models, the textures and the font into the resource pack (`sounds/generate-sounds.js` calls it), so changing a design
there changes the orb in the game.

In the game an orb is a firework star with a custom model data number (`power/Heads.java`). With the pack that star looks
like the orb. Without it (somebody who said no, or whose pack is still loading) it is a small star in the power's colour.
A first roll waits up to a minute for the pack, so new players see it with the real orbs. Bedrock can't show 3D item
models, so Bedrock players see a picture of each orb in menus and text (Geyser's `enable-custom-content` must be on).

## Sounds (1.41.0; made anew in 2.8.0; real recordings since 4.0.0)
**4.0.0: what you hear most of is real** (`fx/Voices.java`). Minecraft has more than a thousand recordings, and everybody has them already: thunder, chains, wood, wolves,
breath, stone. MythicPowers plays them much deeper than Minecraft does, two or three at once, so nobody recognizes them. Every one of the 120 abilities has
its own mix when it is used, and no two are the same (`CAST`). Under every other sound of the plugin is a recording too (`REAL`), and the plugin's own sound, which
is described below, is quieter and gives it its weight. How loud each recording is was measured, so none is much louder than the others. Players without the
resource pack hear the recordings as well.

Every sound MythicPowers plays is its own: casts, hits, blasts, roars, thunder, the rolls, the orbs' chime, menu clicks,
92 sounds in all (210 takes, since most have two to four that the game picks from at random, so nothing repeats exactly).
None is recorded and none comes from Minecraft: `sounds/generate-sounds.js` works each one out sample by sample while the
jar is built (the same seeds always give the same sounds).

Since 2.8.0 it doesn't shape beeps and hiss until they resemble something. It has small models of the things themselves:

- **Throats**: vocal folds that open, slap shut and tire, in a throat and a mouth that move. Growls, roars, screams, choirs and
  whispers are made with them.
- **Things that are struck**: iron, bronze, stone, bone, wood and glass ring the way their size and shape make them ring, with
  the scrape, the crack and the splinters of the moment they are hit.
- **Air, fire, water and earth**: shock waves, rubble that rolls out, storms, boiling, wings, chains, a heart.
- **Places**: every sound is somewhere: in a cave, a crypt, a hall or under an open sky, with the echoes that place would give.
- And every one is balanced like a real recording: deep, but not a rumble without an end, and never shrill.

`oggenc` turns them into .ogg files, and they go into a small resource pack inside the jar, the **MythicPowers Resource Pack**
(`MythicPowers-Resource-Pack.zip`), together with the orbs and icons; the server adds the light and the pictures of the menus
(about 10 MB in all). The note sounds keep Minecraft's tuning (bass F#2, pling and bit F#4, bell and chime F#6), so the tunes
the rolls play stay in key.

In the code every sound is still named after the Minecraft sound whose job it does (`Sound.BLOCK_BEACON_ACTIVATE` is a
power coming on); `fx/Sounds.java` plays MythicPowers' own one instead (`mythicpowers:block.beacon.activate`), to each
player who has the pack. `fx/SoundPack.java` sends the pack when players join (their game asks them once) and keeps
track of who has it.

- `sounds.pack-host: auto` (default): players download the pack from your GitHub Releases page, where the build puts it
  next to the jar, if everyone can get it there (the plugin checks at every start that the very same pack is there; that
  only works with a public repository). Otherwise the server hands it out itself. `github` and `self` pick one of the
  two; `url` uses your own link (`sounds.url`; upload `plugins/MythicPowers/MythicPowers-Resource-Pack.zip` there); `none`
  sends no pack at all.
- `sounds.game-port: true` (2.1.0, the default): the server hands the pack out through the game's own port
  (`fx/GamePort.java`), so whoever can join can also download it and no other port has to be open. Where that isn't
  possible it uses a tiny web server on `sounds.port` (8164, TCP), which must then be open to players like the game port.
  Behind a proxy (Velocity, BungeeCord) players reach the proxy and not this server: use `url` there.
- When a player's game can't download the pack one way, it gets the next one right away, and a way that worked for
  somebody comes first from then on (2.1.0).
- `sounds.required: true` (the default): every player must take the pack, and saying no sends them back to the server
  list, so everyone sees the real orbs and hears the real sounds. The game may also send players back when a required
  pack can't be downloaded, so the pack is only required once it is known to work (the plugin found the very same pack
  on GitHub, or one player got it); until then it is offered as optional. With `false`, whoever says no sees small stars
  instead of the orbs, hears Minecraft's sounds (`sounds.fallback: vanilla`) or nothing (`none`), and gets the pack after
  all with `/power pack`.
- Every Java version from 1.20 on loads the pack: its pack.mcmeta has `min_format`/`max_format` for 1.21.9 and later
  and `pack_format`/`supported_formats` for older versions (players on another version than the server need ViaVersion
  to join). Players on 1.20.2 or older can only have one server pack at a time, so with PocketPhone too they get one.
- Bedrock players (through Geyser) can't use Java packs, so the build also makes `MythicPowers-Resource-Pack.mcpack` with
  the same sounds and pictures of the orbs and icons. Geyser hands sounds it doesn't know to Bedrock by name, so Bedrock players hear
  `mythicpowers.block.beacon.activate` and so on, which that pack defines. `sounds.bedrock: auto` (default): with Geyser
  on this server the plugin puts the pack in Geyser's `packs` folder itself and Geyser sends it to Bedrock players (the
  first time after the next restart or `/geyser reload`; until then they hear Minecraft's sounds, never nothing). `on`:
  Geyser runs on a proxy and you copied the pack there. `off`: Bedrock players hear Minecraft's sounds. Players are
  told apart by Floodgate or Geyser (asked by name, so neither is needed to build or run MythicPowers).
- `/power pack` (`/power sounds` until 2.0.0, which still works) also tells admins where the pack comes from and how many
  players online have it.
- `sounds.enabled: false` plays Minecraft's sounds again. The pack still goes out, for the orbs and icons (2.1.0).
- The game's own sounds stay Minecraft's: getting hurt, burning, footsteps and so on.

## The skill bar and the menus (4.3.0)
**The skill bar** is beside the hotbar (`hud/SkillHud.java`), at the foot of the screen, where neither the chat nor anything of Minecraft's is. First a dial with your
power's own orb turning in it (each of the six rarities has a dial of its own), and then a tile for each ability, with your key under it:

- **Ready**: the tile has all of its colours and a light around it. The ultimate has a golden frame, and it burns in the colours of its power.
- **Just used**: a ring of light leaves the tile, and over the tiles is the ability's name with the damage it did (`4.8❤`).
- **Recharging**: the tile is dark, and energy rises in it until it is full, with the seconds on it (tenths in the last three).
- **Locked**: chains and a lock, and your kills so far under it. The ring of the dial fills up until the next unlock, and later until the next ultimate.
- **A key pressed too early**: that tile turns red and shakes. Why an ability can't be cast ("No target in sight") is over the tiles.
- **Silenced**: a red cross on every tile, and the seconds on the dial. **Low health**: a heart beats in the dial. **Kills in a row**: DOUBLE KILL and so on over the tiles, and from
  the third one on the dial burns, with their number on it (`streaks.enabled`; the same player counts again after `unlock.same-victim-cooldown-minutes`).

It is made of pictures that are four times as fine as the game's own pixels: the tiles and orbs are painted by the script `hud` in `sounds/orbs.html` and are in the resource pack, the rest is drawn when the server starts
(`hud/HudArt.java`). `hud.side: auto` puts it on the side where the slot for the other hand isn't: right for most players, left for left-handed ones. It needs a screen that is
412 of the game's pixels wide. On a smaller one its edge is cut off: Options > Video Settings > GUI Scale, one lower.

**Without the resource pack** (or with `hud.style: bar`) there is a bar above the hotbar instead (`hud/SkillBar.java`): since Minecraft 1.21.9 a text can hold pictures of items, and it is made of those.
First your power's own item, and then for each ability its picture, your key and an energy bar of nine cells:

- **Ready**: the picture is bright and the cells shine in your power's colour, with a light running through them. The ultimate is gold.
- **Just cast**: the cells are white for a moment, and then the damage it did stands in their place (`4.8❤`).
- **Recharging**: the picture is dark, the seconds take the place of the last cells (tenths in the last three), and the others fill up again.
- **Locked**: a trial key instead of the picture, the cells are your kills so far, and behind them is how many are missing.
- **A key pressed too early**: that ability turns red. Why an ability can't be cast ("No target in sight") is there in a few words.
- **Silenced**: everything is red until it is over. **Low health**: a beating heart in front.

Neither of the two ever moves or changes its width, whatever happens. The names of keys come from every player's own game and are made
short: mouse button 4 is `B4`, Left Shift `⇧`. `/power hud` hides the bar and `/power hud keys` only the keys on it, for that
player (or the button in `/power`: click, or right-click). `hud.style: mini` is the bar above the hotbar with only the pictures and the seconds, `text` only letters. Players on Bedrock and on older
versions of Java get symbols instead of the pictures. What happens around you (someone's ultimate, a kill and how many you
still need, meteors) is in a bar at the top of the screen for a few seconds (`hud/News.java`); `hud.news: hotbar` puts it above
the hotbar as before.

**The menus** have the same dark look (`hud/MenuLook.java`, `gui/Menus.java`): a panel with a place for every button and lines
in the power's colour. `hud.menus: false` brings Minecraft's grey chests with glass panes back.

**`/power`** is a screen of its own (2.8.0, `MenuLook.power`): your orb over your power's magic circle, your rarity and your kills,
and a card for each ability with its name and your key for it. A locked one is in chains and says how many kills it still takes;
the ultimate's card is gold. A click on the orb turns the one at your side on or off, and a right-click only hides it from your own
view (`/power orbs`). Next to the switch of the skill bar is one for the light around you (`/power particles`).

The menus are text in a font of its own, because that is what a server can put there. When the server starts, the plugin draws the
pictures (`hud/HudArt.java`) and puts them into the resource pack (`hud/HudFont.java`). So they need the pack and Java 1.20 or
newer. Everybody else, Bedrock too, gets the grey menus.

## Your orb (2.2.0)
Every player with a power has **one** orb of it (its own 3D orb) next to them (`fx/Aura.java`):

- **At your left side**, beside the shoulder and 1.45 blocks from you. It doesn't spin, and it bobs up and down a little. `vfx.aura-orb-side: right` puts it on the
  other side; `vfx.aura-orb-height`, `-distance` and `-size` move and resize it; `vfx.aura-shards: false` takes it away.
- **Always as big as it is** (4.0.0). Until 3.1.0 it grew and shrank with casts, words and walls. Only a giant has a bigger one, and whoever was shrunk a smaller one.
- **It never jumps** (4.0.0): your own game keeps it at the left of what you see in every frame (it rides you, and turns with your view). Until 3.1.0 the server told your
  game where it belongs whenever you turned, which was a moment too late every time, and too far when you stopped. You never see it in first person; F5 shows it.
- **Everybody else sees it at your shoulder.** When you turn it comes along softly, and with a wall at your left it goes around your back.
- **It reacts**: for everybody else a cast throws it forward for a moment, an ultimate further and bigger (3.1.0: not in your own game, where it flew through your view). When an ability is ready again there is
  a little burst of light, with a soft chime only you hear (`vfx.aura-orb-cooldowns` and
  `vfx.aura-orb-chime` turn those off). It flies out of you when it appears, comes down with you while you sneak or swim,
  and leaves a stream of light behind it while you run or fly (not after `/power particles off`).
- **You can do without it** (2.9.2): `/power orbs off`, or a click on the orb in `/power`. Then nobody sees one around you, none
  flares up when you cast, and there is no chime. `/power orbs on` brings it back.
- **It is always there** (2.8.0, `fx/Riding.java`): in your own game it rides on you, so it moves with you every frame, however
  fast you are and however bad the connection is. Until 2.7.0 the server had to send it after you, so it lagged behind when you
  ran, and after a pearl, a `/home` or a portal it was gone for a while. The server knows nothing about the riding, because a
  player that something rides can't be teleported to another world there, and that would break other plugins. If it ever vanishes
  (something like `/kill @e` takes it) it is back within a second. While you are invisible or vanished only you see it.
- **What everybody else sees** (2.8.1, `Aura.follow`): their games glide another player to every new place in 3 steps. The orb is
  sent to the same place and glides in 3 steps too, so the two always move the same way. In 2.8.0 it rode on you in their games
  as well, but Minecraft doesn't show the name over a player whom something rides: everybody's name was gone (except on servers
  with scoreboard teams). Wings, shields and the signs over somebody glide like that now, too (`Displays.WITH_THEM`): they were a
  little ahead of whoever ran.
- **One thing Minecraft does with the orb in your own game**: mobs and other players can't push you while something rides on you.
  Nothing else is different, and hits still knock you back.
- **Lag**: it is less to send than the three orbs before it, and while the server is busy (`vfx.auto-reduce`) it is sent
  half as often.

**The circling orbs from before 2.2.0** come back with `vfx.aura-orb-style: circle` (an `aura-orb-size` of 0.34 suits them
best): `vfx.aura-orbs` of them (3), which turn around themselves and circle you. Every power flies them its own way (23
patterns, `fx/Orbit.java`): Seraph's are a halo over the head, Zephyr's and Djinn's a little tornado, Aeon's a figure
eight, Void's a wide tilted ring that breathes in and out... `/power info` and the power menu show each power's pattern
then. Orb 1 is ability 1, orb 2 is ability 2 and orb 3 the ultimate: each one pops when its ability is ready again.

## Its first words (2.3.0)
A player who gets a power (a roll, a reroll or `/power set`) hears what it thinks of that as soon as the big title with its
name is gone: in the chat, with a voice of its own, and on the screen like
subtitles. If they had another power before, it has something to say about that one too. Only that player sees it.

**The rarer it is, the prouder it is:**

| Rarity | How it talks | For example |
|---|---|---|
| Common | small, but loud about it | "Do you know why I'm Common? Because EVERYBODY wants me!" |
| Rare | cheeky and sure of itself | "You could have got a Common today. You got me. You're welcome." |
| Epic | proud | "You rolled, and I said yes. Never forget which one of us said yes." |
| Legendary | haughty | "So you're the one who gets my power. I've had kings. I've had heroes. ...You'll have to do." |
| Mythic | a god talking to a mortal | "So THIS is the mortal who gets my power. Whole peoples have prayed for it. For ages. And it goes to... you." |
| VoidBorn | cold and short, looks down on everybody | "So. You're the one who gets my power. I've put out suns that deserved it more." |

| Setting | What it does |
|---|---|
| `first-words.enabled` | Whether a power speaks when a player gets it |
| `first-words.on-screen` | Whether that is on the screen too, or only in the chat |
| `first-words.sound` | Its voice |

**Change what they say:** it is all in the text file `src/main/resources/chat/first-words.js`, which explains itself at the
top. In the code: `Lines` in `chat/Talk.java` reads it and `chat/FirstWords.java` does the rest. `tests/` tries it without a server (and the rest of the
plugin too since 2.7.0: every ability, menu, roll and command, and what happens when somebody dies, leaves or walks through a
portal in the middle of them).

## Talking to your power (4.0.0)
`/power chat <power> <message>`, for example `/power chat ember are you scared of water?`. The name can be left out: `/power chat how are you` talks to your own power. Only you see
what the two of you say.

- **Every power has a character of its own**: Ember is loud and warm, Cipher counts everything, Void has no time for you. The rarer, the prouder.
- **It knows what is going on**: your kills and what the next ability still takes, your health, whether your ultimate is ready, the weather, the time, where you are, who is online.
- **It remembers the conversation**: jokes with "why?" and "who's there?", riddles, what it should call you. Whoever insults it finds it offended, and "sorry" helps.
- **It works without the internet and without any AI service**: every answer is in `src/main/resources/chat/talk.js`, a text file that explains itself at the top.
  `chat/Brain.java` finds out what a message is about, `chat/Talk.java` picks the answer.

| Setting | What it does |
|---|---|
| `chat.enabled` | Whether players can talk to their power |
| `chat.only-own-power` | Only to their own one (admins can always try all of them) |
| `chat.cooldown` / `answer-delay` | Seconds between two messages, and how long it thinks |
| `chat.moods` | Whether it can be annoyed or offended |
| `chat.sound` | Its voice when it answers |

## The Trial (how a power is rolled, since 4.0.0)
It plays in the world in front of the player (`gui/TrialRoll.java`), and everybody close by sees it:

1. **Night.** The player's own sky turns dark (`roll.dramatic-sky`), the ground beats like a heart, and a circle burns into it.
2. **Seven stones** as old as the powers break out of the ground around them, each with a sealed power.
3. **Six of them break.** They look at one of them and click (`roll.interactive`; if nobody clicks it goes on by itself): lightning strikes it, its seal breaks, and for a
   moment they see which power that was. It is lost, and its light flies into the others.
4. **The last two** leave their stones, circle each other and crash. One doesn't break: it is theirs. But nobody knows yet which power is in it.
5. **Three chains** are around it. Every click breaks one.
6. **How rare is it?** Its light is as grey as Common. It takes a breath, and either that was all, or it flares up in the next rarity, and again, and again. After
   Mythic it can go out: no light, no sound, a heartbeat, and what comes back is VoidBorn.
7. **Its name** is there, but nobody can read it: one letter after the other becomes clear. Then the power bursts out, with a giant thing from one of its abilities behind it, its stars, how
   likely it was, the things its abilities are made of and its three abilities.
8. **Home.** It takes everything in, flies around the player and stays where their orb floats from now on.

The power is decided and saved before anything is shown, so it doesn't matter which seal they strike first, and skipping (sneak, `roll.skippable`) or leaving can't change
it. What stands between the player and the stones is gone in their own game, and back at the end (`roll.clear-view`, `gui/Clearing.java`);
with that setting off everything gets smaller in a small room. They can't walk or jump meanwhile. Every part is a display, so nothing can hurt anybody and no block
changes on the server. Players on Bedrock and on Java before 1.19.4
get the same in the middle of their screen (`gui/TrialScreen.java`). Reverse Cards and `/power reroll` use the same roll.

Settings under `roll:` in config.yml: `on-first-join`, `delay-ticks`, `skippable`, `interactive`, `dramatic-sky`, `announce-rarities`, `fireworks`, `size` and `clear-view`.

## Turning MythicPowers on and off (1.30.0)
Admins can switch the whole plugin off and on again without removing the jar from the plugins folder:

- `/power plugin off`: nobody can use powers anywhere. No rolls (also no Reverse Cards), no abilities, no passives, no
  HUD, orbs or effects, kills don't count, and every key does its normal Minecraft job again. Rolls that are playing stop
  (the rolled power stays theirs), and abilities that were already cast fade out without hurting anyone. Players who
  type `/power` are told MythicPowers is turned off.
- `/power plugin on`: everything comes back at once: passives and orbs, and rolls for players without a power.
- `/power plugin` (or `status`): shows whether it is on, with a [Turn on] / [Turn off] button. `toggle` flips it.

Nobody loses anything: powers, kills, keybinds and trusted players all stay. The switch is also the first
button in `/power config` (shift+click turns it off, so it can't happen by accident) and `plugin.enabled` at the top of
config.yml (change it by hand, then `/power reload`). It stays the way you set it after a restart, and admins who join
while it is off get a reminder with a [Turn it on] button. Only `mythicpowers.admin` can switch it.

A config.yml from an older version is tidied once when 1.30.0 first starts: Bukkit adds new settings at the very
bottom of an existing file (under every power), so `plugin:` is moved to where a new
config.yml has it (at the top). Every number and comment stays the same.

## Per-world settings (works with Multiverse-Core)
Admins can turn the whole plugin on or off for each world with `/power settings`:

- `/power settings` lists every world (vanilla and Multiverse) with a clickable **[Turn on] / [Turn off]** button.
- `/power settings disable [world]` turns powers off. With no world name, it uses the world you are standing in.
- `/power settings enable [world]` turns them back on, and `/power settings toggle [world]` switches them.

In a **disabled** world:
- nobody rolls: the first-join spin, `/power`, `/power roll` and `/power reroll` all wait
  until the player is in an enabled world;
- abilities can't be cast, and the F key just swaps hands like normal;
- passives (the four effects of the VoidBorn powers) are off;
- the cooldown HUD, the orb at your side and ambient effects don't show;
- kills there don't count toward unlocks, and abilities can't hit anyone standing in it.

Players keep their power. It comes back the moment they walk, portal or `/mv tp` into an enabled world.
The setting is saved by world name in `config.yml` under `disabled-worlds`, so it also works for Multiverse
worlds that aren't loaded yet. MythicPowers loads after Multiverse-Core (`softdepend`) but doesn't need it.

## Settings menu (one menu for everything)
Admins see a **⚙ Server Settings** button in the `/power` menu (also in the Codex). It opens one menu with
**everything**, so nothing needs a command or editing config.yml by hand, and there's no restart:

- **Every setting** in `config.yml`: rolls, rarity chances, unlock kills, damage, protection, ultimates,
  effects, passives, controls, HUD, visual effects, Reverse Card, and a folder for every power. For each power:
  on/off, roll chance (the folder shows the real chance, like "0.5%, about 1 in 200"), visual intensity, unlock
  kills, its passive, and for every ability: on/off, name, damage (in hearts), finale damage (for big final blasts),
  cooldown (in seconds), radius, range, duration and the effect it puts on enemies.
- **🌍 Worlds**: click a world to turn powers on or off there (Multiverse worlds too, even ones that aren't loaded).
- **👥 Players**: click an online player to give them a power, reroll it, do a rigged reroll (you pick what the
  wheel lands on), remove it, set their kills, reset their cooldowns or give them Reverse Cards.
- **⟳ Reload config.yml**: after you edited the file by hand.

Admins in a world where powers are off get the settings menu when they type `/power`. `/power config` and
`/power settings` still work and open the same menus.

Settings added in 1.8.0:

| Setting | What it does |
|---|---|
| `powers.<name>.abilities.<slot>.enabled` | Turn a single ability off. Casting it just says it's turned off |
| `powers.<name>.abilities.<slot>.effect` | What the ability does to whoever it hits: NONE, SLOW, ROOT, BLIND, DARKNESS, WITHER, POISON, BURN, FREEZE, LEVITATE, WEAKNESS, NAUSEA, KNOCKUP, PULL, LIFESTEAL, GLOW, SILENCE or RANDOM |
| `abilities.ability-1-cooldown` / `ability-2-cooldown` / `ultimate-cooldown` | (2.9.4) How many seconds ability 1, ability 2 and the ultimate of every power take to recharge: 15, 30 and 100 |
| `powers.<name>.passive.enabled` | Turn a power's passive on or off. Since 2.4.0 it is `true` for Void and Eclipse only (see "Passives" below) |
| `powers.<name>.passive.effects` | The passive's permanent potion effects, like `[SPEED 2, STRENGTH 1]` (2 = level II), `[]` for none. Only used while the passive is on, and `passives.potion-effects` too (`true` again since 2.4.0) |
| `effects.<effect>-seconds` / `-level` | How long each effect lasts and how strong it is (slow, root, blind, darkness, wither, poison, burn, freeze, levitate, weakness, nausea, glow) |
| `effects.knockup-strength` / `pull-strength` | How hard Knock-up launches and Pull drags enemies |
| `vfx.hit-rings` / `cast-crown` | Turn the rings on hits and the crown of sparks on casts on or off |
| `vfx.ambient-particles` / `ambient-sparks` | Whether light floats around players who haven't chosen with `/power particles`, and whether drifting sparks are a part of it |
| `vfx.aura-orb-style` / `aura-orb-side` | (2.2.0) One orb at the player's side (`side`) or orbs that circle them (`circle`), and which side: `left` or `right` |
| `vfx.aura-orb-size` / `aura-orb-distance` / `aura-orb-height` | How big the orb at each player's side is, how far out and how high it floats |
| `vfx.aura-orb-cooldowns` / `aura-orb-chime` | (1.37.0) Whether the orb pops when an ability is ready again, and the chime |

| Item | How to change it |
|---|---|
| 📁 Folder | Click to open |
| On/off | Click to switch |
| Number | Left click +, right click -. Shift+left click opens a number pad: ±0.01 to ±100, reset, or type an exact number |
| Choice (like an ability's effect) | Left click: next option, right click: previous, shift+left click: type it |
| A passive's potion effects | Its own menu: left click a potion effect for +1 level, right click for -1 (0 = off) |
| Unlock kills | Its own menu: the kills each ability needs, +1/-1 per click (shift: ±5) |
| Announced rarities | Its own menu: click a rarity to switch it |
| Text (ability names, the card's item) | Click, then type the new value in chat |
| Anything | Shift+right click resets it to the default |

Every setting says what it does: its comment from your `config.yml`, the plugin's own comment if your file is older
than the setting, or a built-in explanation. Every power and ability setting is explained, including what radius,
range and duration mean for that very ability ("How wide the mouth is, from its middle to its teeth"), and an ability only has the
numbers that mean something for it. Damage also shows hearts, and durations show seconds.
Changes are saved and applied immediately, like `/power reload`.
You can also jump straight to a section with `/power config damage`, or to a power with `/power config power void`.

Since 1.22.0 every page of the menu also has:

| Button | What it does |
|---|---|
| 🔍 Search | Type a word (like `cooldown`, `void`, `burn` or `lag`) and see every setting that matches, wherever it is. Also `/power config search <words>` |
| ✎ Changed settings | Every setting that isn't at its default, with the folder it's in. Shift+right click one to reset it. Also `/power config changes` |
| ↶ Undo | Takes back your last change (up to 30), including a whole folder reset |
| ⚠ Problems | Mistakes in config.yml: typos, wrong values, settings that don't exist. Click one to go to it; shift+right click a setting that doesn't exist to delete it. Also `/power config problems` |
| ↺ Reset this folder | (top right, in a folder with changes) Puts everything in the folder back to its default. Shift+click |

Changed settings are gold with a ✎, and every folder says how many settings changed inside it. A power's folder lists
its abilities with their damage and cooldown, and an ability's folder shows its damage, final blast, cooldown, radius,
range, duration and effect at a glance. Numbers can't be set outside what they allow (like 0 to 1 for armor bypass).

## Editing config.yml by hand
`config.yml` explains itself: a header with the units (hearts, seconds, ticks, blocks) and a table of contents, then
numbered sections where every setting says what it does and its default. At the bottom, every power has a block that
says its rarity, roll chance and passive, and every ability a block with its name and description; each ability
line ends with what that number means for it (`radius: 3.5 # How wide the mouth is, from its middle to its teeth, in blocks.`), and durations
show their seconds. The plugin rewrites those comments each time it loads, so they always match your numbers (it
never changes a number).

After `/power reload` (and in the console at startup) the plugin lists any mistakes it finds: a setting that doesn't
exist (with "did you mean ...?"), text where a number belongs, an effect or option that doesn't exist, a number out of
range, an unlock list that's too short. Each one uses its default until it's fixed, and admins see a clickable notice
when they join. A file that can't be read at all is never overwritten. The first time 1.22.0 starts it keeps a copy of
your old file as `config-before-1.22.yml` and gives your file the new explanations (your values stay the same).

## Reverse Card (craftable reroll)
A red **⟲ REVERSE CARD ⟳** lets a player reroll their own power. Since 1.45.2 it has its own picture in the
MythicPowers Resource Pack:
- **The picture:** a red reverse card, with a white border, a tilted white oval and two red arrows pointing opposite
  ways. It's drawn by `sounds/generate-sounds.js` and shows on every Java version from 1.20.
- **The setting:** `reroll-card.custom-model-data: 7140` on PAPER. 0 = plain paper; another number = your own pack.
- **Bedrock (1.45.3):** Bedrock players see it too.
  - How: the picture is in the Bedrock pack, and the plugin puts `mythicpowers.json` in Geyser's `custom_mappings`
    folder.
  - When: after the next restart.
  - Geyser setting: `enable-custom-content` must be on.
  - Geyser on a proxy: copy `plugins/MythicPowers/MythicPowers-Geyser-Mappings.json` there as `mythicpowers.json`.
- **Where it doesn't show:** for a player without the pack, the card is plain paper.
- **Old cards:** cards made before 1.45.2 get the picture when their player joins.

Craft it with 8 netherite ingots around a nether star (the star the Wither drops):

```
N N N
N ★ N      N = netherite ingot, ★ = nether star
N N N
```

Right-click the card to use it up. A red "REVERSE!" flash plays, then another Trial begins. You always get a
different power from the one you had, and your player kills are kept. The card won't work while you're rolling or in
a world where powers are disabled (`/power settings`). If you walk into one during the flash, you get the card back.
It can't be used as paper in other recipes.
Admins can give cards with `/power givecard [player] [amount]`. Settings are under `reroll-card:` in config.yml.
Without a resource pack the card is a glowing piece of paper with a red name. If you add a pack with a real
reverse-card texture, put its number in `reroll-card.custom-model-data`.

## VoidBorn: Void and Eclipse, the rarest powers
**VoidBorn** is the rarity above Mythic (★★★★★★), with **Void** and **Eclipse** in it. Unlike the other rarities it has a straight
chance: **1 roll in 100** (1%) lands on VoidBorn, whatever the other weights are, and the two share it (about 1 roll in 200 each); the
other rarities share the other 99%. Change it with `rarity-weights.SECRET` in config.yml or Rarity Weights › VoidBorn in `/power config` (a
percent from 0 to 100; with 2.0 each of the two is 1 in 100). Rerolls use the same chance, but never land on the power you already have.

- **They look the grandest.** Both have 10× the effect intensity of a normal power (their cap is 20, for all others it is 10), pictures of
  their own that no other power uses (`LightArt.wonders`: a corona, streamers, a disk of light around a black hole, light that a hole bends
  around itself, a throat, a wheel of the sun, a sky full of stars, a tear in space), and something special on every cast: around
  Void dark lightning strikes and a pillar of nothing shoots into the sky, around Eclipse fire leaps up and a corona opens.
  `vfx.void-extra-sparks-per-tick` gives both extra sparks once the server-wide `vfx.max-sparks-per-tick` is used up.
- **Their ultimates make it night** (`vfx.dark-sky`, 2.10.0): the sun races down and the stars come out for everybody within 80 blocks, and
  afterwards it is day again. It is only what these players see (their personal time): on the server it is the same time all along, so
  nothing burns or spawns because of it, and another plugin's time for a player (like `/ptime`) comes back afterwards. (A server tells the
  games the time only once a second, so while it changes the plugin does it itself: `AbilityEngine.Clock`.)
- **Their passives**: Void's is called Primordial and Eclipse's Solar Fury, and both give the same four effects (see "Passives" below).
- **They hit like they always did**: Void 5❤ with a single hit, more than any other power, and Eclipse in many small ones.
- **They have a moment of their own in the roll**: after Mythic everything goes out, and a black hole opens (see "The Trial").
- **Everybody hears of it**: when somebody rolls one of them, the whole server sees "VoidBorn HAS AWAKENED" in big letters.

**Their other names:** from 1.26.0 to 1.33.0 the rarity was called ??? and Void Erebus, Eclipse was called Umbra and was Mythic from 1.26.0
to 1.39.0, and in 2.10.0 and 2.10.1 they were called Oblivion and Solaris, both of them Mythic. The commands still know all of these names. In
the code they are `Power.EREBUS` and `Power.UMBRA`, because that is what is saved with the players, and the rarity is `Rarity.SECRET`. Their
folders in config.yml are `powers.void` and `powers.eclipse`, and move over by themselves from any older name.

## Starfall
Starfall has 6× the effect intensity of a normal power, its
players crackle with lightning all the time, and lightning slams down onto every hit they land.

## The 120 abilities (2.10.0, 30 more in 4.0.0)
Every power has two abilities and an ultimate, and no two of the 120 are alike: each has a shape, a way to be aimed and a way to be
dodged that no other one has. Behind the name is what one hit takes, in hearts; one cast never takes more than 5.5❤ from a player, an
ultimate never more than 7❤.

### VoidBorn

| Power | Ability 1 | Ability 2 | Ultimate |
|---|---|---|---|
| ◈ **Void** | **Maw of Nothing** (5❤ when it snaps shut): The ground opens its mouth where you look, with two rows of teeth and eyes around it. Hands reach out for everyone inside, and a moment later it snaps shut and drags them to the middle. | **Between Worlds** (5❤ when you come back): You break like glass and step out of the world for a moment: nobody can see you or hurt you. Space tears open where you look and pulls at everyone there, and when you come back it folds in on everyone there. | **The Black Moon** (1❤ per pull, 3❤ in each of its two collapses): Night falls, and a black moon sinks out of the sky above you. It tears pieces out of the ground, lifts everyone under it into the air, strikes at them with lightning made of nothing, and collapses twice. |
| ◉ **Eclipse** | **Six Suns** (1.3❤ per sun): A wheel of light turns behind your shoulders with six burning suns on it. One after the other they fly where you look. | **Ring of Fire** (1.3❤ per wave of heat, 2.5❤ when the ring closes): A small eclipse hangs over the place you look at, and a wall of fire falls around it. It closes in, nobody gets out of it, and then the eclipse comes down. | **Totality** (1❤ per beam, 3❤ when the diamond ring flashes): It turns dark. A giant sun and a giant moon rise and meet in the sky, and in their shadow spokes of fire sweep over the ground around you, until the diamond ring flashes and the fire of the sun comes down. |

### Mythic

| Power | Ability 1 | Ability 2 | Ultimate |
|---|---|---|---|
| ⚡ **Starfall** | **Constellation** (4.8❤ when it snaps tight): Stars light up over up to five enemies in front of you, and lines of light join them. When the picture is finished it snaps tight and throws them all together. | **Morningstar** (4.8❤ when the star hits): Swing a burning star on a golden chain once around you, wider and wider. Whoever it hits goes flying and can't use their powers for a moment. | **Zodiac** (1❤ per lance of light, 2.9❤ when the wheel falls): The twelve signs of the zodiac light up in a wheel over your head. Lances of light fall out of them on everyone below, and at the end the whole wheel comes down. |
| ✺ **Pandora** | **Loaded Dice** (4.8❤ when it lands next to them): Throw a giant die. It bounces three times, each time with a shock wave, and everyone it hits gets a curse that not even you can guess. | **Jack-in-the-Box** (4.8❤ when the jester jumps out): Put a music box where you look. It plays its little song, nobody close by can walk away from it, and then the jester jumps out and throws everyone around into the air. | **All Evils** (1❤ per evil, 2.9❤ when the lid slams): Open the box that should have stayed shut. Everything bad in the world flies out at everyone around, and then the lid slams and drags them in. |
| ⌛ **Aeon** | **Pendulum** (4.8❤ when it swings through them): A giant pendulum hangs down out of nowhere and swings right through the place you look at, up to twelve blocks away. | **Yesterday** (4.8❤ when it runs through them): Who you were three seconds ago comes running after you, the same way you came, through everyone who stands there now. | **Stroke of Midnight** (1.5❤ per hand): The face of a giant clock lights up on the ground where you look. Time is as thick as honey on it, and its hands sweep through everyone, again and again. |
| ᚦ **Odinson** | **Worthy** (2.9❤ per blow): Throw Mjölnir where you look. It comes down with lightning, waits for a moment, and flies back to your hand through everyone in its way. | **Bifrost** (4.8❤ when you arrive): The rainbow bridge takes you up and sets you down where you look, right among your enemies. | **World Serpent** (1❤ per squeeze): The serpent that lies around the world comes up where you look and winds itself around everyone there, with lightning on its scales. |
| ᚠ **Fenrir** | **The Pack** (4.8❤ per bite): Three wolves run ahead of you. Each of them hunts down an enemy and bites. | **Over the Shoulder** (4.8❤ when it bites): The great wolf bursts out of the ground under the enemy you look at, takes them between its teeth and throws them over your shoulder, far behind you. | **True Form** (5.8❤ when you howl): Howl, and throw everyone around you off their feet. Then you are as big as the wolf of the legends for 10 seconds: your blows are harder, and you shrug off theirs. |
| ⚱ **Djinn** | **Genie's Fist** (4.8❤ when it hits): A giant fist of smoke shoots out of your lamp and punches everyone in its way into the distance. | **Shell Game** (4.8❤ when they meet): Suddenly there are four more of you, one on every side of the enemy you look at. All four run at them at once and burst, and none of them was you. | **Worm of the Dunes** (1❤ per bite): The ground where you look turns into sand, and something moves in it. For 6 seconds it bursts out again and again, right under the enemies who are on it. |
| ☁ **Morpheus** | **Counting Sheep** (1.2❤ per sheep): One, two, three, four: sheep jump over the enemy you look at, and every one of them kicks. After the last one they can hardly keep their eyes open. | **Monster Under the Bed** (4.8❤ when it grabs them): Put a bed where you look. It shakes, and then four long arms come out from under it, grab the four closest enemies, drag them in and throw them out on the other side. | **The Bad Dream** (1.1❤ per paw, 2.8❤ when it falls over): Night falls, and a teddy bear as big as a house sits down where you look. It beats its paws down on whoever is closest, and in the end it falls over on everyone. |
| ⚒ **Colossus** | **Heat Seekers** (1.6❤ per rocket): Six rockets rise from your shoulders, turn around in the sky and dive at the enemies in front of you. Nobody is hit by more than three of them. | **Giant Steps** (4.8❤ when a foot comes down on them): Something as big as a tower walks past you in the direction you look. Four times an iron foot comes down: left, right, left, right. | **Orbital Laser** (1❤ per burn): A machine up in the sky fires a beam as thick as a tree. For 6 seconds it goes where you look, and it burns whoever it touches. It is slower than your eyes, so aim well. |

### Legendary

| Power | Ability 1 | Ability 2 | Ultimate |
|---|---|---|---|
| ∅ **Cipher** | **Save Point** (4.6❤ when they are loaded back): Save up to five enemies in front of you exactly where they stand. Two seconds later they are loaded again: back there, hurt, and without their powers for a moment. | **Cut and Paste** (4.6❤ when they are pasted): Cut a box out of the world right in front of you, and paste everyone in it behind your back. | **Format** (1.4❤ per scan): A cube of light closes around the place you look at. A scanner runs through it eight times and erases a little of everyone inside. Nobody gets out, and no power works in there. |
| ❂ **Ashborn** | **Firebird** (4.6❤ when it flies through them): Let a phoenix fly where you look. It goes through everyone on its way and rises into the sky at the end. | **Egg of Rebirth** (4.6❤ when it hatches): Leave a burning egg where you stand. A little later you are born out of it again, with the health you had, in a blast of fire. | **Burning Sky** (1❤ per rain of fire, 2.8❤ when you land): Become the phoenix and fly where you look for 4 seconds. Fire rains down on everyone below you, and you land in a blast. |
| ⚔ **Tengu** | **One Cut** (4.6❤ when the cut opens): One cut, so quick that nobody sees the blade. It is back in its sheath already when the air opens and everyone in a straight line in front of you is cut. | **Homecoming** (1.2❤ per feather): Throw eight feathers in a fan. They hang in the air for a moment, and then all of them come home to you, through whoever is close to their way. Nobody is hit by more than four of them. | **The Great Tengu** (1❤ per beat): A giant mask appears behind you with two fans of feathers. For 6 seconds it beats them where you look and blows everyone away. |
| ⧫ **Drakon** | **Snapping Jaws** (4.6❤ per bite): A dragon's head shoots out of you on its long neck, snaps at everyone in its way and pulls them back with it. | **Roar of Dread** (4.6❤ once): Roar like the last dragon. Everyone around you turns around and runs, whether they want to or not. | **Dragonstrafe** (1❤ per burn): A dragon comes out of the clouds behind you, flies where you look and burns a road into the ground. The road keeps burning. |
| ☠ **Reaper** | **Harvest** (2.8❤ per cut): A scythe comes down far in front of you and sweeps back to your feet. It cuts everyone it catches, drags them along and cuts them again. | **Last Candle** (4.6❤ when it goes out): Light a candle over the enemy you look at. When it has burned down, death brings them to you, wherever they ran. | **Death Walks** (1.4❤ per swing): Death himself steps out where you look. He goes from one enemy to the next and swings his scythe eight times. |
| ⚕ **Medusa** | **Stone Gaze** (1.15❤ per look): Look somebody in the eyes. As long as you keep looking at them they turn to stone, slower and slower, and it hurts. It ends when they get out of your sight. | **Snake Charmer** (4.6❤ when the snakes bite): The enemy you look at hears the flute and can't help it: they walk to you, step by step. Four snakes wait at your feet. | **Do Not Move** (1.6❤ every time it sees them move): A giant eye of stone hangs over the place you look at. It opens and shuts five times. Whoever moves while it is open turns to stone for a moment. Whoever stands still is safe. |
| ♂ **Ares** | **Phalanx** (1.5❤ per thrust): Four old warriors line up in front of you with shields and spears. Three times they take a step and stab at everyone ahead. | **Shield Bash** (4.6❤ when the shield flies): Raise the shield with the lion for 2 seconds: it takes more than half of every hit, breaks arrows and pushes everyone in front of you back. Then it flies ahead and takes them along. | **Trojan Horse** (1❤ per spear, 2.6❤ when it falls apart): A giant wooden horse rolls to the place you look at. Its hatch opens, and salvo after salvo of spears flies out on all sides. Then it burns down and falls on everyone. |

### Epic

| Power | Ability 1 | Ability 2 | Ultimate |
|---|---|---|---|
| ✦ **Seraph** | **Dawn's Edge** (4.4❤ once): A blade of morning light, twelve blocks long, swings from your left to your right and cuts everyone in front of you. | **Halo** (2.6❤ per touch): A ring of light burns around you for 5 seconds. Whoever touches it is hurt and thrown back, and arrows burn up in it. | **Six Wings** (1.1❤ per volley): Rise into the air on six burning wings. While you hang there, volley after volley of golden lances flies at the spot you look at. |
| ☽ **Nightfall** | **Closing Moons** (2.6❤ per moon): Two crescent moons fly out to your left and to your right, curve around and close on the place you look at like a pair of jaws. | **Shadow Nail** (1.1❤ per bite, 2.2❤ when the nail bursts): Nail the shadow of the enemy you look at to the ground. For 3 seconds they can't get away from it, and it bites them. Then the nail bursts. | **Crimson Hunt** (1❤ per slash): The moon turns red and you become a part of the night: nobody can see you. Every half second your claws find the three enemies closest to you. |
| ⊗ **Graviton** | **One Thousand Tons** (4.4❤ when it lands): An iron weight falls out of the sky where you look. How heavy it is stands on it. Everyone close by is pulled into the crater. | **Satellite** (4.4❤ when you catch them): Catch the enemy you look at and pull them into an orbit around you. After one and a half turns you let go, and they fly where you look. | **Fall Up** (1.1❤ per half second, 2.7❤ when they hit the ground): Turn gravity around where you look. Everyone falls up and hangs there, helpless. Then it comes back, five times as strong. |
| ᚨ **Grimoire** | **Paper Cuts** (1.9❤ per page): Three pages fly out of your book, circle the enemy you look at and cut through them from three sides. | **Slammed Shut** (4.4❤ when it shuts): A giant book lies open under the place you look at. It slams shut on everyone who stands on it, and they lose their words and their powers for a moment. | **The Last Word** (1❤ per stroke, 2.7❤ when the word is spoken): A giant quill writes a rune around you. Everyone inside feels every stroke, and when the last one is done the word is spoken. |
| ♫ **Echo** | **Ricochet** (4.4❤ once): Sing a note. It bounces off walls and off the ground up to five times, always toward the closest enemy, and it gets higher every time. | **Stolen Voice** (4.4❤ when they scream): Steal the voice of the enemy you look at and make it scream. It hits them and everyone around them, and they have no voice left for their powers. | **Crescendo** (1❤ per beat, 2.7❤ with the final chord): The music starts. Beat after beat goes out from you, each of them wider than the last, until the final chord. |
| ⚗ **Alchemist** | **Chain Reaction** (4.4❤ once): Throw a flask. It bursts into five smaller ones, and they burst too. | **Shrinking Brew** (4.4❤ when it breaks): Throw a brew that makes everyone it splashes half as big for 5 seconds. | **Midas Touch** (1.4❤ per half second): Everyone around the place you look at slowly turns into gold, from the feet up, until they can't move at all. |
| Ψ **Psion** | **Telekinesis** (4.4❤ when they hit the ground): Lift the enemy you look at with your mind. For 2 seconds they hang wherever you look, and then you slam them into the ground, on top of whoever is there. | **Bad Thought** (4.4❤ when it bursts): Think of something terrible. It sits down on the head of the enemy you look at, grows, bursts, and jumps to the next one. Nobody has it twice. | **Poltergeist** (1❤ per piece of furniture, 2.6❤ when it comes down): Chairs, tables and wardrobes fly around the place you look at, faster and faster, and hit everyone in their way. At the end all of it comes down in the middle. |
| ☥ **Pharaoh** | **Obelisk** (1.1❤ per ray): An obelisk rises where you look. Once a second its golden tip burns the closest enemy that it can see. Nobody is burned more than four times. | **Heavy Heart** (4.4❤ when the scales tip, if they have all their health): The scales of the dead weigh the heart of the enemy you look at against a feather. The healthier they are, the heavier it is, and the harder it hits them and whoever stands next to them. | **The Pyramid** (1.1❤ per layer, 2.6❤ when the golden top lands): A pyramid is built around everyone where you look, one layer after the other, and each of them is smaller than the last. When its golden top lands, the sun strikes it. |

### Rare

| Power | Ability 1 | Ability 2 | Ultimate |
|---|---|---|---|
| ◐ **Wraith** | **Restless Soul** (4.2❤ when it screams): Send out a ghost and lead it with your eyes: it flies where you look. When it finds somebody it screams, and everyone around is hit. | **Behind You** (4.2❤ per stab): Step into the shadows, step out of them right behind the enemy you look at, and stab. | **Funeral March** (1❤ per row): Twelve rows of ghosts with lanterns march past you and straight on, through walls and through everyone in their way. |
| ✚ **Vampire** | **Swarm of Bats** (4.2❤ per bite): A swarm of bats pours out of your cloak, flies where you look and comes back to you in a wide arc. Everyone in its way is bitten once, and their blood heals you. | **Buried Alive** (4.2❤ when it opens): A coffin rises around the enemy you look at and shuts. When it opens again they are pale, and you feel better. | **Blood Chalice** (1.2❤ per sip, 2.6❤ when it tips over): A giant cup rises where you look and drinks from everyone around it. When it is full it tips over, and you drink too. |
| ❖ **Geode** | **Shatterstar** (4.2❤ once): Throw a crystal as big as your head. On its way it breaks into seven splinters that fly on like a fan. | **Prism** (2.5❤ per beam): A prism floats where you look and breaks the light into three beams. They turn around it for 6 seconds and burn whoever they touch. | **Crystal Tide** (1.3❤ per wave): Stamp on the ground, and crystals roll away from you in eight waves, like rings on a pond. |
| ☣ **Miasma** | **Wasps** (1.1❤ per sting): Throw a nest at the enemy you look at. The wasps follow them wherever they run and sting them five times. | **Plague Toad** (4.2❤ when it bursts): Let go of a toad that is full of poison. It hops after the closest enemy and bursts. | **Creeping Fog** (1.7❤ per second): A green fog comes up where you look. It grows and grows for 6 seconds, and nobody who breathes it stays well. |
| ☇ **Volt** | **Ball Lightning** (4.2❤ once): A ball of lightning floats slowly ahead of you. It strikes up to four enemies who get close to it, once each. | **Live Wire** (4.2❤ per enemy): Tear a power line loose and crack it where you look. It throws itself from side to side like a whip and shocks up to three enemies it touches. | **High Voltage** (1❤ per shock): Three coils rise around the place you look at, with lightning between them. Nobody gets out of the triangle, and everyone in it is shocked twice a second. |
| ⚙ **Ferrum** | **Opposites Attract** (4.2❤ when they crash): The enemy you look at becomes plus, and whoever is closest to them becomes minus. Then they fly into each other. If nobody else is there, a ball of iron comes for them. | **Scrapyard** (4.2❤ once): For 3 seconds all the scrap around flies to you and circles you, and arrows break on it. Then all of it shoots where you look. | **Railgun** (1.5❤ per shot): Two rails light up at your shoulder. Five times they fire a bolt where you look, straight through everyone in the line. |
| ✎ **Canvas** | **Brushstroke** (4.2❤ when the paint bursts): A giant brush comes down, and for almost 2 seconds it paints a line on the ground wherever you look. Then the paint bursts, from one end of the line to the other. | **Three Colours** (1.5❤ per colour): Throw three buckets of paint: red burns, blue is as sticky as glue, and yellow gets into their eyes. Whoever stands where the colours mix gets all three. | **Doodle Army** (0.9❤ per punch): Six stick figures jump out of your sketchbook, run to the place you look at and beat up everyone around it. |

### Common

| Power | Ability 1 | Ability 2 | Ultimate |
|---|---|---|---|
| ♨ **Ember** | **Sticky Ember** (4❤ when it bursts): Throw a glowing coal. It sticks to whatever or whoever it hits, glows faster and faster, and bursts. | **Trail of Fire** (1❤ per burn): For 5 seconds you run faster and you are on fire: whoever you catch burns, and whoever follows you burns too, because every step leaves fire behind. | **Volcano** (1❤ per lava bomb): A volcano breaks out of the ground where you look and throws lava bombs at everyone around it. |
| ❄ **Glacier** | **Snowball** (4❤ when it rolls over them): Roll a snowball away from you. It grows and grows, takes everyone it hits along, and bursts at the end of its way. | **Black Ice** (4❤ when the icicles shoot up): The ground where you look turns into black ice. Nobody on it can stop sliding, and then icicles shoot up out of it. | **Snow Globe** (1.3❤ per shake): Put a snow globe over everyone where you look, and shake it eight times. Nobody gets out before the glass breaks. |
| ▲ **Tremor** | **Dominoes** (4❤ when a domino falls on them): A row of stone dominoes grows out of the ground beside you, each bigger than the last, all the way to the place you look at. Then the smallest one tips over, and the biggest one falls on that place. | **Catapult** (4❤ when it shoots up): A stone pillar shoots out of the ground where you look and throws everyone on it into the sky. | **Earthquake** (1❤ per tremor): The ground around you breaks open and shakes for 6 seconds. It hits everyone who stands on it. Whoever is in the air is safe. |
| ༄ **Zephyr** | **Skybound** (4❤ when you take off): Blast yourself high into the sky and throw everyone around you aside. Then glide where you look. | **Deep Breath** (2.4❤ per breath): Breathe in, and everyone in front of you is pulled close. Breathe out, and they fly. | **Jet Stream** (1.4❤ per gust): A river of wind flows from you to the place you look at. It carries every enemy in it along and batters them. |
| ❦ **Bramble** | **Flytrap** (4❤ when it snaps): Plant a flytrap where you look. It waits for 15 seconds, snaps at the first enemy who comes close and holds them. | **Vine Swing** (4❤ when it catches them): A vine drops down over the enemy you look at, catches them and swings them to and fro. Everyone they are swung into is hit just as hard. | **Angry Forest** (1.3❤ per blow): Five trees with angry faces grow around the place you look at. Their roots hold everyone in there, and they beat down on them with their crowns. |
| ♒ **Torrent** | **Bubble** (4❤ when it catches them): Blow a big bubble. It catches the first enemy it touches, floats up with them and pops. | **Surf's Up** (4❤ when the wave takes them): A wave rises in front of you and rolls away. Everyone in its way has to surf: it lifts them up on its crest, carries them off and breaks under them. | **Kraken** (1❤ per blow, 2.5❤ when they squeeze): Dark water rises where you look, and out of it come the arms of the kraken. They beat everyone in there, and at the end they squeeze. |
| ❋ **Arachne** | **Tripwires** (4❤ when they run into a thread): Five little spiders spin a star of silk around the place you look at. The threads are hard to see. Whoever runs into one is cut and stuck for a moment. | **Egg Sac** (2❤ per bite): Throw a bundle of silk. A moment later it hatches, and eight little spiders run out of it in all directions, after whoever is close. Nobody is bitten more than twice. | **The Weaver** (1❤ per leg): A spider as big as a house comes down on her thread and stands on a giant web. The web holds on to everyone's feet, and her legs stab down at them, three at a time. |
| ⚓ **Corsair** | **Broadside** (2❤ per cannonball): Four ghostly cannons roll out beside you and fire one after the other. The balls come down in a row where you look. Nobody is hit by more than two of them. | **Walk the Plank** (4❤ when the shark bites): A plank slides under the enemy you look at and lifts them up. Then it tips over, and what comes out of the ground below them is a shark. | **The Ghost Ship** (1❤ per hit): A ghost ship breaks out of the ground and sails right across the place you look at. She rams whoever is in her way, and her guns fire at the three enemies closest to her. |

### How they are made
They are in the package `ability`: `Dark` (Void, Eclipse, Nightfall, Wraith, Reaper, Vampire), `Sky` (Starfall, Seraph, Odinson, Tengu,
Zephyr, Volt), `Beasts` (Ember, Ashborn, Drakon, Djinn, Fenrir), `Earth` (Tremor, Geode, Graviton, Bramble, Glacier, Torrent) and `Arcane`
(Cipher, Pandora, Aeon, Grimoire, Echo, Alchemist, Miasma), one method each. `Moves` has what they are made with:

- `Act`: an ability while it goes on. It calls a step every tick, counts whom it hit how often, and takes everything away at its end, however
  that comes. `self()`: it is about the caster, so it ends when they die.
- `Prop`: a 3D thing out of the resource pack (`Heads.Thing`), which can be moved, turned, stretched and hidden from somebody.
- `Ray`, `face`, `Displays`: light.
- `Cast.grip`: how hard somebody may be pushed or held (nothing where they are safe), and `AbilityEngine.soften`: no damage from the fall.

`Power` says what an ability is called, how hard it hits and what its numbers mean; the menus, config.yml and these tables take it from there.
The things themselves are sculpted in `sounds/orbs.html`. `tests/AbilityTest.java` tries every one of the 120: whether it does what its
description says, how much it hurts, what everybody sees, and what happens when somebody dies, leaves or stands in a cave in the middle of it.

(Until 2.9.4 there were 34 kinds of abilities, like beam, vortex or prison, that all powers shared, and every power had a list of 8 to 10 of
them. From 1.29.0 to 1.33.0 players chose three out of that list.)

## Config
Every power has its own section under `powers:` in config.yml, filled in automatically. Each section has:
on/off, roll chance, visual-effect intensity, unlock kills, and the name, damage, cooldown, radius, range and
duration of every ability. An ability's `damage` is in hearts and is exactly what one hit does (`finale-damage` is
exactly what its final blast does, for abilities that have one); its `cooldown` is `-1` (it recharges as fast as in every power, see
`abilities:`) or a number of seconds of its own. Nothing is multiplied on top; the only limit is `damage.max-per-cast` (7❤ by default): one cast never takes
more than that from one player, so nothing one-shots (0 turns it off). Ability damage goes straight through armor,
Protection, potions and beacons; only Fenrir's True Form lowers it while it lasts (`damage.resistance-protects: true` lets
every Resistance effect lower it). Global options include `vfx.intensity`, effect durations,
passive settings and worlds where powers are disabled. Apply changes with `/power reload`.
If config.yml has a mistake (like a missing space after `:`), the plugin says so in the console and never saves over
the file. `/power reload` keeps the current settings until the file is fixed. If the server starts with a broken
config.yml, the default settings are used until you fix it and run `/power reload`.

## Controls
**F** (Swap Item With Offhand) swaps items between your hands like normal Minecraft: weapons, shields, totems,
anything. Abilities are cast by holding **Shift** while tapping F:

| Key | Action |
|---|---|
| **F** | Swaps hands, like normal |
| **Shift + F** | Ability 1 |
| **Shift + double-tap F** | Ability 2 (unlocks at 5 player kills) |
| **Shift + triple-tap F** | Ultimate (unlocks at 20 player kills) |
| `/power cast 1/2/3` | Same, for keybind mods |

Every power uses these 3 keys. Ability 1 fires about a third of a second after the tap,
because the plugin waits to see if more taps follow.

`controls.layout: classic` brings back the controls from before 1.17.1, where F alone casts ability 1 (so F can't swap
hands): F = ability 1, Shift + F = ability 2, Shift + double-tap F = ultimate. Kill requirements, the double-tap speed
and kill-farm protection are set in `config.yml` (`unlock:` and `controls:`).

`unlock.reset-kills-on-death` (1.28.0, off by default; also in `/power config` → Unlock): when it's on, a player who
dies loses all their kills, so their abilities lock again until they get the kills back. Only deaths in worlds where
powers are on count. They get a message telling them how many kills they lost.

### Your own keybinds
Those are the keys everybody starts with. Each player can give every ability their own key with `/power keybinds`
(or Controls in the `/power` menu): it shows every ability with its key. Clicking one opens a list of keys and a
**Press a key** button: click it, press the key (or Shift combo, or 2-3 taps) you want, and it is saved. Picking a key
another ability already has swaps the two. The list has 52 choices (counting "no key"), on two pages:

| Keys | Notes |
|---|---|
| F (1-3 taps), Shift + F (1-3 taps) | F on its own still swaps hands unless 1 tap of F casts something |
| Shift + 1 to 9 | While sneaking that hotbar key casts instead of picking the slot |
| Shift + mouse wheel up / down (1.24.0) | The hotbar slot doesn't move. While sneaking, the number key next to your slot counts as a scroll too |
| Shift + Q, Shift + left click at the air | Q needs an item in your hand; hitting a mob doesn't count as a click |
| Shift + right click at the air (1.24.0) | Needs an item in your hand, and the item isn't used; clicks on blocks still build |
| Shift + Jump, Shift + Sprint | |
| 2 or 3 taps of Shift (3 taps: 1.24.0) | With both in use, a double-tap waits a moment to see if a third tap comes |
| Shift + double-tap W, A, S or D (1.24.0) | You only shuffle a little, so it rarely goes off by accident |
| Double-tap A, S or D (1.24.0) | A dash, like in other games. Not W: double-tapping W is how you sprint |
| Double-tap Jump or Sprint (1.24.0) | Holding Jump down doesn't count |
| Sprint (Ctrl) + F, Q, left click, right click, 1 to 9, mouse wheel up / down (1.25.0) | The sprint key works like a second Shift: these count while it is held and Shift isn't. Sprint + Q casts instead of dropping the whole stack. With toggle sprint on, it counts as held while sprinting is toggled on |
| Shift + double left click / double right click at the air (1.25.0) | With both a single and a double click in use, one click waits a moment for a second. Holding the right button down counts as a double click |
| Hold Shift for 1 second, standing still (1.25.0) | Pressing Shift again, letting go or walking cancels it. Standing still while sneaking (at a ledge) casts it too |
| No key | Only `/power cast` works |

How fast the taps must be is `controls.double-tap-ticks`. A player's keys are saved on them and stay when they log out; "Back to the server's keys"
undoes them. Players see that whole list with their own key names in the "Keys you can choose" book of
`/power keybinds`, on the "Press a key" button, in chat while "Press a key" waits (a countdown shows above the hotbar),
and when they hover `/power keybinds` in `/power help` or in the message after rolling a power.

Any key works, but Minecraft only sends a server the keys that have a Minecraft control on them (swap hands, drop,
attack, use, sneak, jump, sprint, walk forwards/left/backwards/right, hotbar 1-9, and the mouse wheel). For a key like R, a player first puts one of those controls on R in
Options → Controls → Key Binds (for example "Swap Item With Offhand"), then presses R in "Press a key". When nothing
arrives, the plugin explains this in chat. Every menu and the HUD show each player's own keys.
`controls.custom-keybinds: false` turns picking off, so everyone uses `controls.layout` and `/power keybinds` only
shows the keys.

## Trust
`/power trust <name>` (or the Trusted Players button in `/power`) keeps your abilities off a player: no damage, no
effects, no pulls or knockback, and their pets are safe too. Offline players can be trusted as well. It works one way,
so the trusted player gets a message with a [Trust them back] button. Each player's list is saved on them.
`trust.enabled: false` turns it off for everyone; `trust.max-trusted` limits how many players one player can trust
(0 = no limit).

## Commands
Players need `mythicpowers.use` (everyone has it by default) to cast abilities, roll, open the menu and use Reverse Cards.
Take it away with a permissions plugin to keep someone from using powers.

- `/power`: opens your power menu (abilities, live cooldowns, lock status, passive), or spins if you have no power yet
- `/power chat <power> <message>`: talk to your power, and it answers (4.0.0). The name can be left out
- `/power list`: all 40 powers in a menu, every rarity in a row of its own. `/power list chat`: the same in the chat
- `/power help [power|fight|screen|admin]`: every command. A typo is no problem: MythicPowers says what you meant, and `/power ember` shows Ember
- `/power keybinds` (or `/power keys`): see the key for each of your abilities and change it
- `/power trust <player>`: your abilities never hurt that player (or their pets) anymore; `/power untrust <player>`
  undoes it, `/power trusted` lists who you trust, and `/power trust` alone opens the Trusted Players menu
- `/power info [power]`: your power in chat, or any other one (2.7.0), `/power roll`
- `/power orbs on` or `off`: the orb at your side (2.9.2). Without on or off it changes over
- `/power particles on` or `off`: light that floats around you (2.9.2; off until you turn it on, 2.11.4)
- `/power hud` (or `/power hud on` or `off`): the skill bar on or off, only for you; `/power hud keys`: with or without your keys under it (2.7.0). Both are
  on a button in the menu too
- `/power pack`: get the MythicPowers Resource Pack (the orbs, icons and sounds) if you said no to it (admins also see
  where it comes from and how many players have it)
- `/power version`: which game MythicPowers found you on (Bedrock, or which Java version) and what it does for it.
  Admins: `/power version <player>`, or without a name everyone online it adapts to (1.42.0)
- `/power recipe`: opens a menu showing how to craft the Reverse Card (you can't take anything out of it)
- Admin (`mythicpowers.admin`): `/power plugin <on|off|toggle|status>` (all of MythicPowers on or off, see above),
  `/power reroll [player]`,
  `/power reroll set <player> <power>` (the roll plays as usual but ends on the power you pick), `/power set <player> <power>`, `/power reset <player>`,
  `/power resetcd [player]`,
  `/power kills <player> [amount]`, `/power reload`,
  `/power settings [enable|disable|toggle] [world]`, `/power givecard [player] [amount]`, `/power config [section]`

## Passives (2.4.0)
Only the two VoidBorn powers have a passive: **Void** (Primordial) and **Eclipse** (Solar Fury). Both give the same four
effects, for as long as a player has the power:

| Effect | What it does |
|---|---|
| Fire Resistance II | No damage from fire and lava. (In Minecraft, level II does exactly the same as level I) |
| Strength II | Normal hits do 3❤ more. Abilities don't change: they always do the number in config.yml |
| Speed II | 40% faster on foot |
| Dolphin's Grace II | Much faster in water. (Level II does the same as level I, and Bedrock Edition doesn't have this effect) |

There are no particles and no icons on the screen; the inventory (E) lists the effects. They stop when a player gets
another power or walks into a world where powers are off.

The other 28 powers have **no passive at all**. Their old ones are only switched off: `powers.<name>.passive.enabled: true`
gives a power its old one back, and `powers.<name>.passive.effects` changes which potion effects a passive gives, also for
Void and Eclipse. Both are in `/power config` too. The first time 2.4.0 starts, it changes these settings in an existing
config.yml by itself; after that they are yours.

Whoever an ability lifts, throws or carries takes no fall damage until they land (2.4.0 for the caster, 2.10.0 for everybody).

## Damage vs armor
Abilities go through the normal damage event (so claim/region plugins still work). Any damage that armor,
Protection IV or Resistance removed is then put back. With `damage.armor-bypass: 1.0` (the default), full Prot IV netherite
takes the same ability damage as no armor. Lower the value in `config.yml` (for example `0.6`) if that is too strong.

Every ability's damage is set in its power's folder, in hearts: `powers.<power>.abilities.<slot>.damage: 4` means every
hit does exactly 4❤, to players and mobs alike. Nothing is multiplied on top. Abilities that end in one big blow also have
`finale-damage`: exactly what that last blow does. Rarer powers start with harder hits.

Every power has the same cooldowns (2.9.4): 15 seconds for ability 1, 30 for ability 2 and 100 for the ultimate. They are
`abilities.ability-1-cooldown`, `abilities.ability-2-cooldown` and `abilities.ultimate-cooldown`: change one, and it changes in every
power. Should only one ability take longer or shorter, give it a number of its own:
`powers.<power>.abilities.<slot>.cooldown` (`-1` = like every power). Cooldowns are exactly their seconds, counted from the cast, and a
change counts straight away, even for a cooldown that is already running.

What an ability's `duration` (in ticks, 20 = 1 second), `radius` and `range` are is written next to them, for every ability in its own
words, and only the numbers that mean something for it are there.

The default numbers are made for an SMP where everyone wears netherite (1.31.0): ability damage goes straight through
armor, Protection, potions and beacons, and every power hits hard (even a Common one). Nothing one-shots a player either: one cast of ability 1 or 2 never
takes more than 5.5❤ from a player (`damage.max-per-ability`) and an ultimate never more than 7❤ (`damage.max-per-cast`), even if they stand in it the whole time.
And since 2.14.0 all three at once don't kill somebody at full health (see "protection against combos" below). (Burning comes on top: a hit that sets somebody on
fire costs them up to 1.5❤ more, but never beyond the 7❤ of the protection against combos: 2.14.1.) The rarities are close together, so every power can win a fight:

| | Common | Rare | Epic | Legendary | Mythic | VoidBorn |
|---|---|---|---|---|---|---|
| An ability that hits once | 4❤ | 4.2❤ | 4.4❤ | 4.6❤ | 4.8❤ | 5❤ |
| Most one cast of ability 1 or 2 takes from a player | 5.5❤ | 5.5❤ | 5.5❤ | 5.5❤ | 5.5❤ | 5.5❤ |
| Most an ultimate takes from a player | 7❤ | 7❤ | 7❤ | 7❤ | 7❤ | 7❤ |

An ability that hits several times does less with each hit, and ultimates hit again and again, for 1 to 1.7❤, many of them with a last blow
of 2.5 to 3❤ (only Fenrir's howl hits once, for 5.8❤). These are the numbers of 2.9.4: 2.10.0 gave every power new abilities and kept how hard it hits.

Fenrir's True Form lowers ability damage by the Resistance it gives (20% by default) while it lasts; every other Resistance (potions,
beacons, golden apples) only works on normal damage, unless `damage.resistance-protects: true`.

Only Void and Eclipse give Strength just for having them (2.4.0, see "Passives" above). It makes their players' normal hits
stronger, not their abilities. No power gives Resistance that way.

The protection against combos (`damage.protection`) is on (2.14.0): ability damage beyond 7❤ in 4 seconds, from everybody together, is reduced by 80%
(`burst-cap: 7`, `burst-window-seconds: 4`, `burst-reduction: 0.8`), but never below 0.2❤ per hit (`min-per-hit`), and a player above half health can't die to a single
hit. Such hits have a grey number. `enabled: false` turns it off.

## The 40 powers
| Rarity | Chance | Powers |
|---|---|---|
| VoidBorn | 1% (0.5% each) | Void, Eclipse |
| Mythic | 2.3% (0.3% each) | Starfall, Pandora, Aeon, Odinson, Fenrir, Djinn, Morpheus, Colossus |
| Legendary | 8.7% | Cipher, Ashborn, Tengu, Drakon, Reaper, Medusa, Ares |
| Epic | 19.1% | Seraph, Nightfall, Graviton, Grimoire, Echo, Alchemist, Psion, Pharaoh |
| Rare | 26.8% | Wraith, Vampire, Geode, Miasma, Volt, Ferrum, Canvas |
| Common | 42.1% | Ember, Glacier, Tremor, Zephyr, Bramble, Torrent, Arachne, Corsair |

What each of them does is under "The 120 abilities" above.

### The powers that are gone (2.9.0)
From 1.40.0 to 2.8.1 there were twenty more: Spore, Hive, Forge, Reef and Crow (Common), Lodestone, Puppeteer, Sandman, Wisp and Ooze
(Rare), Valkyrie, Siren, Minotaur, Wendigo and Clockwork (Epic), Leviathan, Cerberus, Gryphon, Behemoth and Manticore
(Legendary). 2.9.0 took them out, with their orbs, their first words and the 22 sounds that only they used. The first time it starts:

- **Players** who had one of them get a new roll for free the next time they join, also where `roll.on-first-join` is off. They
  keep all their kills, so what they had unlocked stays unlocked. The experience with the old power stays in `stats.yml`.
- **config.yml** is copied to `config-before-2.9.yml`, and the folders of the twenty leave it.
- **The chances stay the same.** A weight in `rarity-weights` counts once for every power, so each one goes up until its rarity is as
  likely as before: Common 40 → 73, Rare 28 → 56, Epic 18 → 33, Legendary 9 → 18, and Mythic stays 4. With numbers of your own it is worked
  out from those, and powers you had turned off or given a `roll-weight` of their own count the way they did.
- **The orbs of the others keep their numbers** in the resource pack (`FREE` in `sounds/orbs.js`), and every spark keeps its letter
  (`LightFont.Spark`), so an older pack behind your own link (`sounds.url`) still shows the right ones.

Never use one of those names for a new power: saved players and old config files still have them (`Power.java` lists every name that
is taken).

### Their old names
Bramble, Torrent, Miasma, Volt, Echo, Alchemist, Drakon, Reaper, Fenrir and Djinn came with 1.32.0 and were never called anything else.
1.26.0 gave all the others a new name. (Void and Eclipse have their first ones again: they were also called Erebus and Umbra, and in
2.10.0 and 2.10.1 Oblivion and Solaris.)

| Now | Before | | Now | Before |
|---|---|---|---|---|
| Void | Erebus, Oblivion | | Seraph | Light |
| Starfall | StrikeDown | | Nightfall | Dark |
| Eclipse | Umbra, Solaris | | Graviton | Gravity |
| Pandora | Chaos | | Grimoire | Arcane |
| Aeon | Chrono | | Wraith | Shadow |
| Odinson | Thor | | Vampire | Blood |
| Cipher | Null | | Geode | Crystal |
| Ashborn | Phoenix | | Ember | Inferno |
| Tengu | Susanoo | | Glacier | Frost |
| Tremor | Terra | | Zephyr | Gale |

Players keep their power, commands still accept every old name (`/power set Steve void`), and an old config.yml moves every power's folder
to its new name by itself, with a copy of the file before that (`config-before-1.26.yml`, `config-before-2.11.yml`).

1.21.0 took twenty powers out: Astral, Tempest, Verdant, Tidal, Fate, Gorgon, Soul, Venom, Nebula, Abyss, Quantum,
Nightmare, Prism, Anansi, Hydra, Quetzalcoatl, Anubis, Ouroboros, Banshee and Kitsune. Their settings are cleared from
`config.yml` the first time 1.21.0 starts, and a player who had one of them gets a new spin the next time they join.

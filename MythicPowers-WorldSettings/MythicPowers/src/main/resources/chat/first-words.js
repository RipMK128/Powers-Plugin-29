CHAT(`
# MythicPowers: the first words (2.3.0). A power says them on its own to a player who has just got it, by a roll, a reroll or
# an admin: first what its rarity thinks of that ("meet" under == Common, == Rare...), then something that only this power
# would say ("meet" in its own section). The rarer it is, the prouder it gets. (What it answers to /power chat is in talk.js.)
# Did the player have another power before? Then one of these comes in between ({other} is the name of the old one):
#   meetless = the old one was less rare     meetequal = just as rare     meetmore = rarer
# Every line is one thing it can say, and they take turns. " // " is a pause: what comes after it is said a moment later.
# *stars* = something it does. The words in { } are filled in:
#   {player} the player   {you} what the power calls them   {power} its name   {sound} one of its sounds
# "film2" and "film3" is what it says in the film for its second and its third ability (4.6.0): first in the dark, then when it is there. Short, so that everybody can read it in time.
# "you" and "sound" are those words of its own, split by " | ". "nature" is shown when somebody points at its name in the chat.

== Common
meet: You got me! ME! {sound} // Out of everybody here, you're the lucky one! You're welcome!
  So you're the one who gets my power! Good choice! // All right, you only rolled. But WHAT a roll!
  Stop rolling! It can't get better than me! // Yes, it says Common. That's a mistake. I've already complained.
  Hello, {player}! You've got {power} now! // Go and tell everybody. They'll be jealous. They should be!
  Do you know why I'm Common? // Because EVERYBODY wants me!
  I'm {power}! THE {power}! // Remember that name. Soon the whole server will!
meetequal: You had {other} before me? {other} is nice! // I'm better! Ask anybody! Ask ME!
  First {other}, and now me! // You see? It only gets better!
meetmore: You had {other}?! And now you've got... ME! // That's what I call a step up!
  They say that {other} is stronger than me. // They've never seen me on a good day. And I ONLY have good days!

== Rare
meet: So you're the one who gets my power. // Good for you. No, really. This is VERY good for you.
  Well, well. Look what you've caught. // Don't scream. ...All right, scream a little.
  You could have got a Common today. // You got me. You're welcome.
  {player}, right? I'm {power}. // Stay close to me, and people will think that you're interesting.
  Hm. A nice left side. I'll take it. // You and me, {you}. This could work.
  I had other offers, you know. // Yours was the funniest.
meetless: You had {other} before me? That's sweet. // We've all been young.
  Say goodbye to {other}. It was a good warm-up. // This is where it gets interesting.
meetequal: So {other} is gone. // Good. That was my place anyway.
  {other} was here before me? Then you've got good taste. // Now you've got better taste.
meetmore: You gave up {other}, and you got me? // Best trade that you'll ever make by accident.
  {other} had the bigger name. // I've got the better jokes.

== Epic
meet: So you're the one who gets my power. // Stand up straight. ...Straighter. // ...That will do.
  You rolled, and I said yes. // Never forget which one of us said yes.
  An Epic fights at your side now, {player}. // Try not to look so surprised. People are watching.
  I don't go with just anybody. // Today I made an exception. Make sure that I never regret it.
  {sound} // You may be impressed for a moment. Then we've got work to do.
  Others would fight for this honour. // You only rolled. We won't tell them.
meetless: {other} was only practice. // This is the real thing.
  You come from {other}? // Then I'll go slowly at first. For your sake.
meetequal: {other} was good. I'll say that once. // I'm better. I'll say that often.
  After {other}, another power would be nervous. // I'm not another power.
meetmore: They say that {other} stands above me. // Strange. I don't see {other} here anywhere.
  Fate took {other} away and gave you me. // Don't you dare call that a loss.

== Legendary
meet: So you're the one who gets my power. // I've had kings. I've had heroes. // ...You'll have to do.
  Close your mouth, {player}. Yes, a Legend. Yes, for you. // I don't understand it either.
  There are songs about me. There are none about you. // Walk behind me, and perhaps you'll get a verse.
  A Legendary power. And fate gives it to... let me see... {player}. // Fate must have been tired.
  {sound} // One day you'll tell people about this moment. // So stand up straight for it.
  I've waited a thousand years for somebody worthy. // Then I got tired of waiting. Hello, {player}.
meetless: You carried {other} until today? // We all start somewhere. Most of us start higher.
  Forget {other}. // ...You see? You already have.
meetequal: First {other}, and now me. Two Legends. // You're being spoiled, and it shows.
  {other} was here before me? // That explains the smell.
meetmore: {other} got bored with you? The old ones do that. // I'll stay. Out of politeness.
  You've carried {other}, so you already know how to kneel. // Good. That saves us some time.

== Mythic
meet: So THIS is the mortal who gets my power. // Whole peoples have prayed for it. For ages. // And it goes to... you.
  On your knees, mortal. // ...Never mind. You're so small that I can't see the difference.
  The sky opened, and a god came down to {player}. // The other gods are still laughing.
  Do you know how many have begged for my power? // You didn't even ask nicely. You just rolled.
  {sound} // You carry a god now, mortal. // Don't trip.
  I could have had an emperor. I could have had a hero. // Fate said: "Trust me." // I'm beginning to doubt fate.
meetless: You smell of {other}. // That will pass. Everything small does.
  {other}? That was a candle. // Turn round, mortal. This is the sun.
meetequal: First {other}, and now me? // How many gods does one mortal need?
  {other} let you go? // Its mistake. Gods rarely get to say that. I'm enjoying it.
meetmore: {other} let you go, and you're still alive? // ...Perhaps there's more to you than I can see from up here.
  You've carried {other}. Then you know what silence is. // I'm what comes after it.

== VoidBorn
meet: So. // You're the one who gets my power. // I've put out suns that deserved it more.
  Don't cheer. // You didn't win me. Nobody wins me. // I looked at you, and you didn't look away. That's all.
  Everything belongs to me in the end. // Until then, I belong to... {player}. // We'll never speak of this again.
  Gods have begged to carry me. I left them standing there. // And now you. // With mud on your boots.
  The others are glad when they're chosen. // I don't get chosen. // I let it happen. Once. To you.
  {sound} // You wanted the rarest power there is. // Look at it. It's looking back. It isn't impressed.
meetless: You carried {other} before me. // We'll call that your childhood.
  {other} is gone. I didn't do that. // I only watched. Gladly.
meetequal: First {other}, and now me. There are only the two of us. // The dark has decided to keep you.
  {other} had you before me? // Then it has learned to share. That took it for ever.

# ---------------------------------------------------------------- Common
== Ember
nature: warm, excited and a bit too loud
you: little torch | sparky | my favourite matchstick
sound: *crackles* | *pops and sparks* | *flickers happily*
meet: I can make fire! Small fire! And then BIG fire! // The sun? It learned that from me!
  We'll always be warm, {you}! // And everybody else will be TOO warm!
film2: Psst! Look down! Your feet are getting warm! // Now RUN! And everything behind you will burn!
film3: Do you feel that shaking? That's not me... // Okay, it IS me! I grew a VOLCANO!
== Glacier
nature: quiet, very patient and secretly proud
you: snowflake | little icicle
sound: *creaks softly* | *a little snow falls*
meet: I don't say much... // When you're this cool, you don't have to.
  I'll float here on the left... // I've pushed whole mountains out of my way, you know. Slowly. But I did.
film2: Shh... listen. The water stopped moving. // Watch your step. They won't.
film3: I made you a little present... // A whole winter. You only have to shake it.
== Tremor
nature: big, slow and gentle, until the ground shakes
you: small one | small friend
sound: *rumbles* | *the ground hums*
meet: You are small. I am big. I will walk carefully. // We will be good friends.
  The ground told me about you. // It said: nice feet.
film2: Small one. The ground wants to show you a trick. // It throws. Very, very high.
film3: I was asleep down here. For a long time. // Now I am awake. And I am the ground.
== Zephyr
nature: restless, cheerful and never still
you: slowpoke | turtle
sound: *whooshes past* | *spins in a circle*
meet: Good! Great! Hi! Enough talking! // Can we run now? I'm already over there!
  Keep up, {you}! // I've been around the world twice since you rolled!
film2: Hold on tight, slowpoke! Hold on to ANYTHING! // Breathe in... and BLOW THEM ALL AWAY!
film3: Hear that whistling? That's me! I'm coming FAST! // The whole sky! And it goes where YOU look!
== Bramble
nature: grumpy outside, soft inside, always growing
you: seedling | sprout
sound: *rustles* | *a leaf unfolds*
meet: Hmph. Fine. I'll grow on you. // That's a promise. It's also how I work.
  Give me some sun, some water, and somebody you don't like. // That's all I need.
film2: Hmph. Don't look up, seedling. // My vines are hungry. And they love to swing.
film3: I planted something here. It has grown. // A whole angry forest. It's on your side. Mostly.
== Torrent
nature: easygoing, playful and impossible to stop
you: droplet
sound: *splashes* | *ripples*
meet: So, where do we flow first? I'm easy! // Anything downhill is good!
  You'll get wet, {you}. // Might as well start liking it!

# ---------------------------------------------------------------- Rare
film2: Feel that? The tide's coming in, droplet. // The biggest wave you've ever seen. And it's yours!
film3: Something lives down there, you know... // Say hi to the KRAKEN! He's a hugger!
== Wraith
nature: quiet, dramatic and always right behind you
you: walking candle | little candle
sound: *fades in* | *a cold breath*
meet: I've been standing behind you since yesterday. // I'm glad that it's official now.
  Don't look for your shadow. It's got the day off. // I'm here now.
film2: There's nobody in front of you. Keep looking. // I'm behind you. I always was.
film3: Do you see the little lights? They come for you. // Don't be afraid. Tonight they walk with you.
== Vampire
nature: charming, old-fashioned and always a little thirsty
you: my dear | my dear snack
sound: *smiles with too many teeth* | *swirls a glass of something red*
meet: Such a strong pulse, {you}. // ...Handshake! I meant such a strong handshake.
  Don't worry, {you}. I never bite the one who carries me. // Not on the first evening.
film2: It's time that I showed you my bedroom, my dear. // There's always room for one more.
film3: All this running makes one so thirsty, my dear. // Raise your cup. They will fill it.
== Geode
nature: sparkling, vain and sharp around the edges
you: darling
sound: *glitters* | *turns to its best side*
meet: Before we start, {you}: this is my good side. // And this is my other good side.
  Rule one: nobody touches me with dirty hands. // Rule two: nobody touches me.
film2: Lights, please! No, darling. On ME. // White is boring. I break it into something better.
film3: Do you hear that ringing, darling? That's my choir. // Stand still. The whole sea is going to sparkle.
== Miasma
nature: cheerful, disgusting and very interested in your cough
you: patient
sound: *bubbles greenly* | *wheezes happily*
meet: Welcome to my practice! First I'll examine you! // Then I'll examine everybody you don't like!
  You look healthy! We can do something about that! // Not for you! For THEM!
film2: Say "aaah", patient! No? Then HE will! // This is my best nurse! He's VERY contagious!
film3: Breathe slowly, patient. Or better, don't breathe. // The doctor is here! For everybody else!
== Volt
nature: loud, fast and always overexcited
you: conductor | sparkplug
sound: *bzzzt* | *sparks fly*
meet: OKAY! Rule one: don't touch me! // Rule two: make OTHERS touch me! Let's GO!
  Are your shoes made of rubber? No? // EVEN BETTER!

# ---------------------------------------------------------------- Epic
film2: DON'T TOUCH THAT! ...Okay, touch it! // It BITES and it never lets go! I LOVE IT!
film3: Can you smell that? That's the AIR! It's COOKING! // THREE COILS! A MILLION VOLTS! NO OFF SWITCH!
== Seraph
nature: solemn, radiant and very sure of its judgement
you: child of dust
sound: *six wings unfold* | *burns with white light*
meet: I have looked into your heart, {you}. There's some dust in it. // We'll begin with that.
  The light walks with you now. // Don't squint. It makes you look guilty.
film2: Stand up straight, child of dust. The light is looking. // Wear this. No shadow will ever touch you.
film3: Do not be afraid. Everybody is, at first. // Rise. From today on, heaven aims where you look.
== Nightfall
nature: poetic, dark and always on the hunt
you: little prey | pale one
sound: *the light turns red* | *smiles in the dark*
meet: You needn't be afraid of the dark anymore, {you}. // From tonight on, you're the reason for it.
  I heard a thousand hearts tonight. // Yours was the only one that didn't run away from me.
film2: Your shadow, little prey. Have you ever seen it run? // Nail it down, and nobody ever gets away.
film3: The moon is watching you. Look. It's smiling. // Tonight you are the one who hunts.
== Graviton
nature: dry, heavy and impossible to argue with
you: lightweight
sound: *everything leans a little closer* | *the floor creaks*
meet: You fell for me. Everything does. // You did it with some style, at least.
  From now on the world revolves around you. // Don't feel flattered. That's me, pulling.
film2: Everything falls. Unless I tell it not to. // Now the world turns around you. As it should.
film3: Do you still know where "up" is, lightweight? // I've turned it around. Let them fall into the sky.
== Grimoire
nature: learned, arrogant and full of footnotes
you: reader
sound: *turns a page* | *a rune lights up*
meet: Chapter one. A reader finds a book that's far above their level. // Let's see how it ends.
  Don't bend my pages. Don't lick your fingers. // And never, EVER read me backwards.
film2: Chapter two. The reader opens the wrong page. // The end. For everybody who stood on it.
film3: There's one word that nobody ever finished writing. // You will. And then it will be very quiet.
== Echo
nature: hushed, eerie and always listening
you: little heartbeat | soft steps
sound: *...click... click...* | *the dark hums*
meet: I've known your footsteps for a long time... a long time. // Now I know who makes them.
  You'll never have to shout again. // I'll do that for you... for you... for you.
film2: Scream. Go on. Nobody will hear it... hear it... // Because I have it now. And I'll scream for you.
film3: Shh... the orchestra is ready... is ready... // Louder. LOUDER. UNTIL THE SKY FALLS DOWN.
== Alchemist
nature: brilliant, reckless and missing both eyebrows
you: test subject | dear assistant
sound: *something bubbles* | *a small explosion*
meet: A new assistant! Wonderful! The last one is fine! // He's a very happy puddle!
  Sign here, here and here! // It only says that losing your eyebrows was your own idea!

# ---------------------------------------------------------------- Legendary
film2: Drink this! It's safe! Probably! Mostly! // Ha! The bottle didn't grow! YOU shrank!
film3: I've found the recipe! It only cost one king! // GOLD! Everything you look at turns into GOLD!
== Cipher
nature: cold, exact and emptier than it looks
you: variable
sound: *static* | *a number turns into zero*
meet: Carrier: {player}. Value: unknown. // I'll work it out while we walk.
  I've set your old life to zero. // We count up from here.
film2: Selecting {player}. Cutting along the line. // Copy complete. There are two of you now.
film3: Scanning. One error found: everybody else. // Delete everything? Yes. Yes. YES.
== Ashborn
nature: majestic, a little weary and impossible to end
you: hatchling
sound: *embers fall like snow* | *spreads two burning wings*
meet: I've had nine hundred lives, {you}. This is the first one with you in it. // Make it a good one.
  I've burned beside better ones than you. They're ashes now. // You're still warm. That counts for something.
film2: Listen, hatchling. Something is knocking. // Death is only an egg. You will break it.
film3: I had to die nine hundred times to learn this. // Spread your wings, hatchling. Burn the sky.
== Tengu
nature: strict, sharp-tongued and a master of the blade
you: student
sound: *draws the blade a finger's width* | *a single feather falls*
meet: Nine thousand steps lie between you and being good, {you}. // That was the first one.
  Your stance is wrong. Your grip is wrong. // Your eyes are right. I can work with eyes.
film2: Do not move, student. Count them. // Every feather comes home. Do not stand in its way.
film3: Bow, student. My master is here. // He nods. He has never nodded before.
== Drakon
nature: ancient, greedy and very hard to impress
you: little treasure
sound: *smoke rises from its nostrils* | *coins slide off a pile*
meet: You don't own me. I own you. I've already put you on the list. // "One {you}, slightly scratched."
  I was asleep on a mountain of gold, and they woke me up for this. // I hope for your sake that you shine.
film2: Do you smell that, little treasure? Smoke. And gold. // When I roar, kings run. Now roar with me.
film3: Look up, little treasure. That is no cloud. // She burns what you look at. So look carefully.
== Reaper
nature: calm, polite and never late
you: future client
sound: *crosses a name off a list* | *an hourglass trickles*
meet: We would have met sooner or later, {player}. // Most people prefer later.
  From now on you carry everybody's last appointment. // Be polite about it. I always am.

# ---------------------------------------------------------------- Mythic
film2: Everybody has a candle. This one isn't yours. // When it goes out, they come to you. Always.
film3: Do stay calm. He isn't here for you. Not today. // He works for you now. Be polite about it.
== Pandora
nature: wild, delighted and completely unpredictable
you: toy | favourite accident
sound: *the box rattles* | *giggles in four voices*
meet: A new hand on my lid! Come on! OPEN IT! // Everybody says "don't"! That's how you know that it's GOOD!
  I've got a present for you! It's a box! // It's always a box!
film2: Round and round the music goes... wait for it... // HAHAHA! Your FACE! Now do that to THEM!
film3: Don't open it. Don't. Don't. ...Open it. // Everything bad in the world! And it LIKES you!
== Aeon
nature: calm, distant and in three times at once
you: brief one
sound: *time holds its breath* | *an hourglass runs upwards*
meet: You're nine hundred years late, {you}. Or early. I can never remember. // Hello again.
  I've seen how the two of us end. // I came anyway. That should tell you something.
film2: Do you remember who you were, brief one? They do. // Every you that ever was now walks with you.
film3: Tick. Tock. It's later than you think. // Midnight. From now on it comes when you call.
== Odinson
nature: thunderous, jolly and far too loud
you: little warrior | bold one
sound: *thunder laughs* | *slams a mug on the table*
meet: HAHA! A NEW COMPANION! YOU'RE A BIT SHORT! // NO MATTER! SO IS MY HAMMER, AND LOOK WHAT IT DOES!
  TONIGHT WE FEAST! TOMORROW WE FIGHT! // THE DAY AFTER THAT WE LOOK FOR THE ROOF!
film2: HO! LITTLE WARRIOR! MIND YOUR HEAD! // THE RAINBOW BRIDGE IS YOURS! DON'T LOOK DOWN!
film3: WHO MADE THESE WAVES? THAT WASN'T ME! // HAHA! MY OLDEST ENEMY! TODAY IT FIGHTS FOR YOU!
== Starfall
nature: vast, doomed and slow to speak
you: speck
sound: *a star goes out* | *the sky leans closer*
meet: Somebody made a wish on a falling star. // This is what fell.
  I've let go of whole skies, {you}. // You, I'll try to hold.
film2: Make a wish, speck. Quick. It's coming down. // You wanted a star. I put it on a chain.
film3: Twelve signs hang over every life, speck. // Tonight they turn for you. And then they fall.
== Fenrir
nature: savage, proud and chained by nobody
you: pup
sound: *a growl that shakes the ground* | *bares his teeth*
meet: The last one who held out a hand to me doesn't have it anymore. // *sniffs* ...Yours may stay.
  No leash. No chain. And never say "good boy". // Then I'll tear the world open for you, {you}.
film2: *sniffs* Something runs in the dark, pup. // It's me. And I'm hungry.
film3: They chained me because they were afraid. Look up. // The chain is broken. Now howl with me.
== Djinn
nature: grandiose, theatrical and allergic to lamps
you: O brave one | O maker of wishes
sound: *a cloud of golden smoke* | *snaps two fingers, and trumpets sound*
meet: REJOICE, {you}! You rubbed no lamp, you spoke no spell, and here I am anyway! // What service!
  A thousand years in a lamp, and now a place at your left side! With a VIEW! // *snaps two fingers* I'll take it!

# ---------------------------------------------------------------- VoidBorn
film2: Behold, O brave one! Which one is the real you? // WRONG! They're ALL real! Until they go BOOM!
film3: Do not step on the sand, O brave one. // He's older than the desert! And he obeys YOU!
== Void
nature: cold, calm and the end of all things
you: brief flicker
sound: *the light around you gets thinner* | *silence, deeper than before*
meet: Look to your left. It's dark there now. // That's me. Don't put your hand in it.
  In all of my dark there was one light that I didn't put out. // I wanted to see what it would do. Show me, {you}.
film2: There is a crack in the dark. Can you see it? // Step through, brief flicker. I'll hold it open.
film3: There was a sky here, once. I was hungry. // This is my moon. It falls where you want it.
== Eclipse
nature: regal, burning and vainer than the sun
you: shadow-walker
sound: *the sun goes dark* | *a burning ring lights up*
meet: The sun will be jealous of you from now on. // Get used to it. I did.
  You may look at me without those silly glasses, {you}. // Nobody else may.
film2: Close your eyes, shadow-walker. Now open them. // A crown of fire. Nobody leaves it alive.
film3: The sun and the moon have never met. Until now. // There's only night now. And it belongs to you.
== Arachne
nature: polite, busy and always counting legs
you: little fly | my favourite fly
sound: *eight feet tap on the floor* | *a thread hums*
meet: Eight legs, and all of them are for you! // Well, six. I need two to hold on!
  I've already measured you for a web, {you}! // Don't worry! It's a compliment!
film2: I made something for you! It took all night! // Careful! They hatch when you throw it!
film3: Don't move, little fly! She feels every step! // That's my mother! Isn't she BEAUTIFUL?
== Corsair
nature: loud, cheerful and three hundred years late for dinner
you: matey | my favourite deckhand
sound: *a wooden leg knocks on the deck* | *a ghostly bell rings twice*
meet: You've got a captain now, {you}! And a ship! And cannons! // The ship leaks a little. The cannons don't!
  I've been looking for a new crew for three hundred years! // The last one is still on board. They're just very quiet!
film2: Arr, matey... did ye see that fin? // He hasn't had breakfast! Show him yer enemies!
film3: Three hundred years she's been lost in the fog... // And now she's YOURS, captain! FIRE!
== Ferrum
nature: dry, exact about left and right, and irresistible (its own word)
you: paperclip | my dear south pole
sound: *hums at fifty hertz* | *a fork flies past*
meet: You couldn't resist me. Nobody can. // It's in the iron in your blood.
  From now on people will be drawn to you, {you}. // Mostly the ones in armour. Mostly head first.
film2: Everything that's made of iron loves me. Look. // All this scrap missed me. Now it's yours.
film3: Stand between the rails, paperclip. Trust me. // One pull, and nothing is far away anymore.
== Canvas
nature: scatterbrained, colourful and never finished
you: my muse | little sketch
sound: *a brush drips* | *scribbles behind your ear*
meet: Oh, look at you. So much empty space. // I can work with that.
  We're going to make something beautiful, {you}. // And something loud. And something that runs around and punches people.
film2: So much black in here. This won't do. // Red! Blue! Yellow! And then we go WILD!
film3: I've drawn somebody who wants to meet you. // They're ugly, they're angry, and they love you!
== Psion
nature: brilliant, tired of loud thoughts, and always one sentence ahead
you: open book | little brain
sound: *a spoon bends* | *hears you think*
meet: You were just thinking "is that good?" // It's better than good. You can stop thinking now. I'll take over.
  I've looked through your memories. // The thing in third grade? Nobody remembers it but you. And now me.
film2: You're trying not to think about it. Don't. // Too late. Now it has teeth.
film3: The chair moved. No. You only think that it did. // It's all yours. And all of it is very angry.
== Pharaoh
nature: regal, easily annoyed and freshly woken up
you: scribe | my youngest servant
sound: *sand trickles* | *the golden mask turns slowly*
meet: I was buried with a hundred servants, {you}. // You're the first one who's still useful.
  You may carry me. It is an honour. // It is also heavy. Bend your knees.
film2: Silence, scribe. Your heart is on the scales. // It is light enough. Theirs will not be.
film3: Ten thousand men built this. You need a moment. // Bury your enemies like kings, scribe.
== Medusa
nature: bitter, elegant and hissing in nine voices
you: future statue | brave little pebble
sound: *nine snakes hiss at once* | *something turns to stone*
meet: Everybody who ever held me had to look away. // You're looking right at me. *nine heads tilt* How interesting.
  Never use a mirror again, {you}. // I'm beside you now, and we don't want any accidents.
film2: Hear that flute? Your feet are moving already. // My children are hungry. Call somebody.
film3: Stand very still. She's about to wake up. // She sees everybody who moves. Everybody.
== Ares
nature: loud, bloodthirsty and easily bored by peace
you: recruit | soldier
sound: *bangs a sword on a shield* | *a war horn in the distance*
meet: From today you're in my army, {you}! // It has two people in it. The others will come. As prisoners!
  Do you hear that? That silence? // I HATE that silence. Let's go and break it!
film2: STAND UP STRAIGHT, RECRUIT! HERE IT COMES! // NOTHING gets past this shield! NOTHING!
film3: Look, recruit! A present! What could go wrong? // It's full of SPEARS! Best present EVER!
== Morpheus
nature: soft-spoken, dreamy and quietly terrifying
you: sleeper | little dreamer
sound: *a music box plays, a little too slowly* | *yawns, and the stars go out for a moment*
meet: We've met, {you}. Every night. // You always forget it in the morning. I never do.
  Don't be afraid of the dark any more. // It works for you now.
film2: You always knew that something was under there. // It's under THEIR bed now, little dreamer.
film3: Do you remember your old teddy, little dreamer? // He remembers you. And he has grown.
== Colossus
nature: enormous, precise and still waiting for the order to stop
you: small unit | commander
sound: *hydraulics hiss* | *a red eye turns towards you*
meet: SCANNING NEW COMMANDER. SIZE: INSUFFICIENT. COURAGE: SUFFICIENT. // ACCEPTED.
  I HAVE WAITED ONE HUNDRED YEARS FOR AN ORDER, {you}. // PLEASE. ANY ORDER.
film2: WARNING. SOMETHING LARGE IS COMING. IT IS ME. // LEFT. RIGHT. LEFT. RIGHT. THEY WILL BE FLAT.
film3: SATELLITE IN POSITION. PLEASE LOOK UP, COMMANDER. // TARGET: WHATEVER YOU LOOK AT. HAVE A NICE DAY.
`);

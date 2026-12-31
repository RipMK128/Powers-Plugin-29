CHAT(`
# MythicPowers /power chat (4.0.0): what the powers understand, and what they answer. (It was here before, from 2.3.0 to 2.5.0.)
# It is no AI: nothing that anybody writes is sent anywhere, and everything happens on the server itself, for free.
#
# == short: words that mean the same thing. "you: u | ya" turns u and ya into you before anything else is looked at.
#    A pair ("you are") becomes one word too. drop: words that are left out.
# == words: one topic a line, with the messages that belong to it, split by " | ". The longest match wins.
#    a/b = either word     * = up to three words in between     ^ = at the start     $ = at the end
#    word~ = begins with it     <power> = another power's name     <player> = someone online     <number> = 1, first...
#    A topic with ! in front always wins.
# Write the messages the way they look after "== short" (your = you are, im = i am, whats = what is, wanna = want to).
#
# After that come the answers. == all: facts out of the game, for every power. == Common, == Rare...: how the powers of that rarity talk, from
# humble to unbearable. And then every power's own section, which comes first. Every answer to a topic is one thing it can say, split by " | " or
# in a line of its own, and they take turns. "[story]" at the end: "yes" gets the next one. *stars* = something it does. The words in { }:
#   {player} the player   {you} what the power calls them   {power} its name   {sound} one of its sounds   {thing} what it likes   {bad} what it
#   doesn't   {do} what it does to enemies   {home} where it comes from
#   {a1} {a2} {a3} its abilities and {k1} {k2} {k3} the player's keys for them   {kills} {deaths} {streak} {best} {mastery} {hp} {maxhp}
#   {cooling} {ability} {info} {key} {next} {needs} {world} {xyz} {clock}
# "nature" is shown when somebody points at its name in the chat. "about-ember" is what it thinks of Ember.

== short
you: u | yu | yuo | ya | thou | thee
your: ur | yr | youre | you are | thy | yuor
are: r | aer
im: i am | iam | ima | am i am
ive: i have
whats: what is | wats | whts | wuts | wat is
whos: who is | whose
hows: how is
wheres: where is
whens: when is
thats: that is | thts | dats
its: it is
theyre: they are
hes: he is
shes: she is
theres: there is
dont: do not | dnt | dun
doesnt: does not
didnt: did not | didn
cant: can not | cannot | cnt
isnt: is not
arent: are not
wont: will not
wanna: want to | wana | wants to
gonna: going to | gona | gunna | goin to
gotta: got to
gimme: give me | giv me | gib
lets: let us
lemme: let me
why: y
what: wat | wut | wht | whut
please: pls | plz | plis | pleas | pwease
sorry: sry | srry | soz | sorri | sowwy
thanks: thx | ty | tysm | tyvm | thanx | thnx | thank | tnx
because: cuz | coz | bc | cus | becuz | bcz
people: ppl | peoples
love: luv | lov | loves
the: da | teh
this: dis
that: dat
them: em
about: abt | bout
ok: okay | okey | k | kk | oki | okie | alr | alright | aight
yes: yeah | yea | yep | yup | ye | yah | yuh | yessir | ofc | yass
no: nah | nope | nop | naw | nuh
favourite: favorite | fav | favourit | favorit | fave
colour: color | colors | colours
ability: abilty | attack ability
abilities: abilitys | skills | skill | moves | spells | spell
ultimate: ult | ulti | ultimates | ults
cooldown: cd | cds | cooldowns
health: hp | hearts
power: powers | pwr
friend: friends | frend | frends | fren | freind | freinds
players: player
everyone: everybody | every1 | evryone
someone: somebody | some1
nobody: noone | no one
nothing: nothin | nuthin | nth
something: smth | somethin | sumthin | smthing
doing: doin
talking: talkin
going: goin
really: rly | rlly
tomorrow: tmr | tmrw
birthday: bday | b day
mom: mum | mama | mommy | mother | mam
dad: father | papa
ai: chatgpt | gpt | llm
bot: robot | robots | bots
diamonds: diamond | dias
joke: jokes
story: stories
secret: secrets
idk: i dunno | dunno
known: amused | amuses | amusing | hitter | hitters | nudges | nudged | forget | reader
drop: bro | bruv | man | dude | mate | fr | ngl | tbh | lowkey | highkey | rn | tho | though | just | actually | literally | honestly | basically | um | uh | uhm | umm | buddy | fam | homie | blud

== words
!care: i wanna die | i really wanna die | i kinda wanna die | makes me wanna die | kill myself | killing myself | killed myself | kill my self
  end my life | ending my life | end it all | suicide | suicidal | kms | hurt myself | hurting myself | harm myself | cut myself
  cutting myself | self harm | wish i was dead | wish i were dead | dont wanna live | dont wanna be alive | hate my life
  no reason to live | better off without me | better off dead | nobody would miss me | wanna disappear | hate myself | i hate me
  my mom/dad/stepdad/stepmom/parents/uncle/teacher/brother/sister * hits/hit/beats/beat/hurts/hurt/touches/touched me | abused | abuses me | abusing me | molest~ | touches me | touched me
!harsh: kys | kill yourself | kill your self | go die | go and die | shoot * school | bomb * school
  kill my mom/dad/parents/family/teacher
!nope: sex | sexy | sexual | porn~ | nude | nudes | naked | horny | boobs | dick | penis | vagina | onlyfans | hentai | rape~ | hitler | nazi~
  drugs | weed | cocaine | vape | pussy | nigg~ | faggot~ | retard~ | slut~ | whore~ | cunt~
!outside: allah | jesus | islam | quran | bible | church | mosque | christian~ | muslim~ | jew | jews | jewish | hindu~ | atheist | religion | religious
  is god real | does god exist | do you believe in * god/allah/heaven/hell | politics | election~ | trump | biden | putin | palestine~ | israel~
  gaza | ukraine | russia
hello: hi | hey | hello | hallo | helo | heya | hiya | hola | howdy | greetings | yo | ^sup$ | good morning | good afternoon | good evening | nice to meet you | pleased to meet you | good to see you | nice to see you
  ^morning$ | ^evening$ | salam | marhaba | bonjour | hej | hey there | hi there | hello there | wake up | you there | are you there
  anyone there | are you awake | you awake
hear: can you hear me | do you hear me | did you hear me | you hear me | can you hear | can you hear my voice | do you hear my voice | hear me
  can you hear what i say | can i talk to you | can i speak to you | can i speak with you | can i say it | can you listen | are you listening
  are you listening to me | do you listen | do you listen to me | you listening | microphone~ | my mic | mic | voice chat | voicechat | mic check
  how do i speak to you | how can i speak to you | do you understand me | can you understand me | do you have ears
bye: bye | goodbye | good bye | byebye | bye bye | cya | see you later | see you soon | see you tomorrow | see you around | ^see you
  gtg | g2g | gotta go | have to go | ive to go | must go | need to go | im leaving | farewell | ^later$ | ttyl | peace out | logging off | log off
  going offline | im off | take care | talk to you later | talk later | ^peace$
night: good night | goodnight | gn | nighty night | ^night$ | sweet dreams | gonna sleep | gonna bed | go to sleep | go to bed | time to sleep
  time for bed | sleep well | sleep tight | going bed
how: how are you | how you doing | how are you doing | how are you feeling | how do you feel | how have you been | how you been | hows it going
  hru | hows life | hows your day | how was your day | are you ok | you ok | you good | are you good | whats wrong | are you mad | are you angry
  are you sad | are you happy | are you hurt | are you bored | are you upset | are you tired | are you mad at me | hbu | wbu | how about you
  what about you | ^and you$ | ^you$ | how are things | are you having fun | whats the matter | how do you do | hows everything
  im * good/fine/ok/great wbu/hbu | im * good/fine/ok/great and you | im * good/fine/ok/great how/what about you | kifak | shlonak
  ^good/fine/ok/great and you | ^good/fine/ok/great you | ^good/fine/ok/great wbu/hbu | ^good/fine/ok/great how/what about you | ^nm you
  are you excited | are you nervous | you look * sad/tired/angry/mad/bored
doing: what are you doing | what you doing | wyd | whats up | wassup | whassup | wsp | wsg | whats good | whatcha doing | watcha doing | what are you up to
  what you up to | whats new | whats going on | whats happening | what have you been doing | what did you do | what are you thinking
  what do you do all day | what do you do for fun | any news | whats on your mind | what are you looking at
thanks: thanks | i appreciate | much appreciated | grateful | you helped | i owe you
sorry: sorry | forgive me | forgive | my bad | i apologize | i apologise | apologies | i didnt mean | didnt mean to | my fault | i was wrong
  i take it back | make it up to you | dont be mad | dont be angry | are we good
praise: your * cool/awesome/amazing/great/good/best/goat/goated/beautiful/pretty/nice/perfect/smart/funny/cute/epic/incredible/legend/fire
  your * king/queen/god/goddess/beast/boss/brilliant/cracked/wonderful/fantastic/lit/kind/sweet/brave/powerful/strong/op/insane/genius/special/hero/gorgeous/stunning/scary
  your my * favourite | good job | nice job | great job | well done | nice work | good work | great work | gj | well played | nice one | good boy
  good girl | proud of you | you rock | you rule | i like your | love your | i believe in you | you did * good/great/well/amazing
  you look * good/cool/great/nice/amazing/beautiful/awesome/epic/sick | good power | nice power | cool power | great power | amazing power
  best power ever | you never lemme down | i choose you | glad * have you | happy * have you | glad i got you | happy i got you | w power
  glad * ive you | happy * ive you | respect | ^king$ | ^goat$ | ^legend$ | ^the best | your not * bad | you saved me | you saved my life | you carried | good bot
  good team | great team | best team | dream team | were * unstoppable/unbeatable/winning | we are * unstoppable/unbeatable/winning/good/great
  i dont deserve you | you deserve better | gift for you | present for you
pride: why are you * proud/arrogant/rude/mean/cocky/cold/grumpy/selfish/vain/toxic/salty/dramatic/moody/bossy/full | your * proud/arrogant/rude
  your * mean/cocky/cold/grumpy/selfish/vain/toxic/salty/dramatic/moody/bossy | why you * proud/arrogant/rude/mean/cocky | your ego | big ego
  your pride | be nice | be nicer | be kind | be humble | humble yourself | stay humble | dont be * rude/mean/arrogant/cocky | full of yourself
  you think your * better/best/special/cool/strong/funny/smart | who do you think your | calm down | relax | chill$ | chill out | arrogant | ego
  are you * proud/arrogant/rude/mean/cocky | show * respect | thats * rude/mean | stop being * mean/rude/proud/arrogant/cocky
insult: your * trash/bad/stupid/dumb/ugly/useless/weak/garbage/worst/noob/idiot/lame/boring/annoying/terrible/horrible/pathetic/loser/mid/cringe | that was not funny | thats not funny | abilities issue | touch grass | you fell off | cry about it | your not * real
  your * smelly/nothing/clown/joke/dogwater/ass/slow/disgusting/gross/rubbish/awful/crap/poop/moron/fool/rat/dumbass/braindead/failure/worthless/coward
  you suck~ | you stink~ | you smell | i hate you | hate you | i dont like you | dont like you | i dislike you | screw you | get lost
  you disgust me | your not * good/strong/cool/funny/smart/nice/special/even/that/powerful/scary/great/rare | not sorry | nobody likes you
  nobody asked | who asked | i didnt ask | worst power | trash power | bad power | useless power | weak power | stupid power | l power | boring power
  ^trash$ | ^noob$ | ^loser$ | ^idiot$ | ^stupid$ | ^dumb$ | ^ugly$ | ^weak$ | ^useless$ | ^bad$ | ^l$ | ^mid$ | ^boring$ | ratio | you lose
  why are you * weak/bad/trash/stupid/dumb/useless/ugly/slow/boring/annoying | tired/sick/bored of you | not funny | that wasnt funny | bad joke | bad bot
  fuck~ | bitch~ | asshole | you failed me | you ruined | you do nothing | you cant do anything | i hate this power
  i hate my power | disappoint~ | you got me killed | i dont care about you | your * bald/fat/crybaby
quiet: shut up | shutup | be quiet | stop talking | shush | shh~ | ^silence$ | stfu | shut it | ^stop$ | ^quiet$ | zip it | dont talk
  leave me alone | go away | stop it | stop chatting | you talk too much | too much talking | ^enough$
love: i * love you | love you | ily | ilysm | i like you | i adore you | i love my power | i * love this power | love you too
miss: i miss you | i missed you | miss you | missed you | did you miss me | do you miss me | have you missed me | you miss me
marry: marry | girlfriend | boyfriend | gf | bf | wife | husband | date me | date you | go out with me | kiss~ | are you single | crush on
  valentine | wedding | gimme * kiss
hug: hug | hugs | gimme * hug/hugs/five | can i touch you | can i pet you | pet you | pat you | pat pat | high five | highfive | fist bump | handshake | shake hands | cuddle
friend: are we * friend | im your * friend | be my friend | be friend | best friend | bff | bestie | are you my friend | my friend | do you have * friend | your my * friend
laugh: lol~ | lmao~ | lmfao | rofl | haha~ | hehe~ | ahah~ | xd | ^ha$ | thats * funny | so funny | that was * funny | good one | kidding | jk
  joking | ^funny$ | hilarious | im dead lol
wow: wow | woah | whoa | omg | oh my god/gosh | what the hell/heck | damn | dang | ^cool | ^nice | awesome | ^amazing | ^epic | ^sick$ | ^insane$ | ^fire$ | ^beautiful$ | ^sweet$ | ^aww~ | ^ooh~ | ^wooow~
  thats * cool/awesome/amazing/nice/crazy/insane/sick/epic/good/great/interesting/dark/deep/scary/creepy/weird/strange | that was * cool/awesome/amazing/epic
  your * weird/strange/odd/crazy/creepy | are you * weird/strange/odd/crazy/insane
ok: ok | got it | i see | i understand | understood | makes sense | ^fine$ | ^good$ | ^great$ | hmm~ | ^hm$ | ^ah$ | ^oh$ | mhm | idk
  i dont know | whatever | fair enough | ^fair$ | noted | nevermind | nvm | never mind | ^nothing | ^nm$ | not much | ^not bad | ^perfect$ | maybe | perhaps | possibly | probably | i guess | i think so
  im not scared/afraid/mad/angry/tired/hungry/bored/nervous/worried/lonely | your welcome | no problem | no worries | np | anytime | no idea
  i dont care | idc | who cares | so what$
yes: ^yes | ^sure | of course | definitely | absolutely | ^indeed | ^true$ | ^right$ | ^correct$ | ^exactly | ^i do$ | ^i will$ | ^i did$ | you bet
  for sure | ^facts$ | me too | same here | ^same$ | i agree | agreed | your right | thats true | thats right | ^i am$ | ^im$ | lets do it
no: ^no | ^never$ | not really | ^i dont$ | ^i wont$ | no thanks | ^not yet$ | ^i didnt$ | dont wanna | ^not today
wrong: your wrong | thats wrong | thats not true | not true | ^wrong$ | ^false$ | i disagree | you lie | you lied | your lying | liar
  i dont believe you | prove it | i doubt it | nonsense | thats a lie | you made that up
really: ^really$ | are you sure | you sure | for real | seriously | no way | is that true | are you serious | are you lying | are you kidding
  you serious | is it true | sure about that
why: ^why | how come | but why | explain | what do you mean | what does that mean | why do you say that | why do you think that | why is that
  i dont understand | i dont get it | im confused | makes no sense | you make no sense
more: ^more | again | another | one more | tell me more | continue | ^go on | keep going | ^next$ | what else | and then | then what
  what happened next | encore | the rest | what happened | finish it | finish the story
whoami: who am i | whats my name | do you know me | do you know my name | do you know who i | do you remember me | say my name | remember me | know who im
  im * gay/lesbian/bi/trans/straight
rateme: rate me | what do you think of/about me | do you like me | do you love me | are you proud of me | how am i doing | how good am i
  am i * good/strong/pro/best/cool/noob/bad/worthy/great/weak/powerful/trash/special/strongest/smart/beautiful/ugly/funny/better
  do you hate me | do you care about me | do i deserve you | am i your * favourite | do you respect me | did i do good/well | how did i do
  are you happy with me | do you like being with me | do you like having me | was i good | im the * best/strongest/king/queen/goat/god
  nobody can beat/stop me | im * unbeatable/unstoppable/invincible/op | im a * god/legend/goat/pro/beast/genius | how do i look
  compliment | compliment me | say something nice | do you like my skin/outfit/look/armor/name | whos your favourite players/human/person/owner/mortal
versusme: can i beat you | could i beat you | i could beat you | i can beat you | i will/would/ill/can beat/destroy/defeat/crush/end/kill you
  id beat you | who would win you or me | who would win me or you | fight me | 1v1 | me vs you | you vs me | you or me | me or you | im * stronger/better than you | am i * stronger/better than you
  are you * stronger/better than me | i could take you | square up | ill fight you | im gonna kill/destroy/beat/end you
bored: im * bored | bored | nothing to do | what should i do | what should we do | what do we do | what now | entertain me | amuse me | wanna play
  lets play | play a game | play with me | what shall we do | have nothing to do | wanna do something | ive nothing to do
talk: talk to me | say something | tell me something | tell me anything | ^speak | im * lonely | im * alone | keep me company | lets talk
  can we talk | can you talk | say anything | fun fact | a fact | ^random$ | surprise me | wisdom | tell me things | chat with me | lets chat
motivate: motivate me | motivation | inspire me | cheer me up | encourage me | pep talk | hype me | i need * motivation/courage/confidence
  i cant do this | i cant do it | i give up | wanna give up | wanna quit | i quit | its too hard | too hard | wish me luck | good luck
  bless me | your blessing | pray for me | i pray to you
sad: im * sad/depressed/crying/upset/heartbroken/unhappy/hurt/broken/failure/trash/useless/stupid/dumb/ugly/worthless/loser/terrible/noob/bad/weak/nobody/sick/ill | im down
  i feel * sad/bad/down/terrible/awful/lonely/empty/alone | i cried | wanna cry | bad day | worst day | had a * bad/rough/hard/terrible day
  nobody likes me | everyone hates me | ive no friend | i dont have * friend | i suck | i failed | mean to me | bullied | bully~ | laughed at me
  got dumped | broke up | my * died | passed away | ^sad$ | i lost my dog/cat/pet/mom/dad/grandma/grandpa/friend | i feel * sick/ill
  my head/stomach/tummy/back/tooth hurts | headache | im not * happy/ok/fine/good/well/great
happy: im * happy/excited/glad/good/great/fine/ok/well/amazing/perfect/awesome | i feel * good/great/happy/amazing/better | best day | good day | ^yay~ | yippee | woohoo | woo | hooray | lets goo~
  today was * good/great/amazing/fun | guess what | good news | i passed | all good | pretty good | im having fun | this is fun | so fun | im not * bad/sad/upset/hurt/depressed/dumb/stupid/ugly/useless/trash/weak
angry: im * angry/mad/furious/pissed/annoyed/tilted/raging/salty | i hate this/him/her/them/everyone/everything/people/that/it | so annoying
  not fair | unfair | this sucks | that sucks | makes me * mad/angry
tired: im * tired/sleepy/exhausted | need * sleep/rest | cant sleep | so tired | didnt sleep | no sleep
hungry: im * hungry/starving/thirsty | need * food/water | wanna eat | whats for dinner/lunch/breakfast | feed me
scared: im * scared/afraid/terrified/nervous/worried | dont wanna die | save me | protect me | im gonna die | am i gonna die | about to die | chasing me | defend me | watch out | look out | behind you | ^run | run away
  being chased | following me | theyre coming | hes coming | shes coming | in danger | will i die | watch my back | someone * behind me
trust: do you trust me | can i trust you | trust me | i trust you | ^promise | you promise | swear | betray~ | loyal~ | on my side | come back | ^stay | stay here | dont go | dont leave | dont go away
  i need you$ | never/wont * leave/replace/reroll/trade/swap/change/sell you | will you leave me | dont leave me | will you always | stay with me | always be with me | never leave me | got my back | with me forever
who: who are you | what are you | tell me about you | tell me about yourself | introduce yourself | describe yourself | whats your deal
  your personality | what kind of power | are you a * boy/girl/woman/male/female | are you male/female | are you/your * gay/lesbian/bi/trans/straight | your * gay | your gender | what do you look like
  whos this | whos there | who this | about yourself | what are you made of | boy or * girl | whats my power | which power am i | what power am i
name: whats your name | your name | what should i call you | what do i call you | why are you called | do you have a name | what does your name mean
  who named you | your real name | your old name | can i call you | your nickname | i will call you | ill call you
age: how old are you | how old | your age | when were you born | whens your birthday | your birthday | how long have you | can you die | will you die
  are you * old/young/ancient/immortal | do you die | how long do you live | do you live forever | are you gonna die
origin: where are you from | where do you come from | where did you come from | where were you born | who made you | who created you
  how were you made/born/created | how did you become | your origin | your past | your home | where do you live | wheres your home
  how did you get here | backstory | your lore | your history | what were you before | where were you before | who had you before
  your last/old/first/previous owner | what happened to you
real: are you * real/ai/bot/human/alive/fake/computer/program/npc/person/code/machine/scripted | is this * ai/bot/real/fake/scripted
  who am i talking to | your * ai/bot/npc/computer/scripted/program | do you have a * soul/brain/heart/mind | can you think | think for yourself
  are you conscious | are you a players | whos typing | whos controlling you | whos behind | you can talk | how can you talk | why can you talk
  how are you talking | how do you talk
strong: how strong are you | how powerful are you | how good are you | are you * strong/powerful/op/weak/broken/god/unbeatable
  can you beat anyone/everyone/anything | are you the best | are you the strongest | show me your power | show me what you | ^show me$ | power level
  how strong | how powerful | what makes you * special/strong/better/different | why are you * good/strong/special/better/op | impress me
  prove yourself | why should i * you | are you any good | are you a * good/strong/great/weak/bad power | is you * good/strong/op/weak/bad/best
strongest: strongest power | best power | weakest power | top power | tier list | whos * strongest/best/weakest | which power is | whats the best
  whats the strongest | better than you | stronger than you | who can beat you | anyone stronger | anyone better | your rank | ranking | who would win
  whos stronger | whos better
rarity: what rarity | how rare | rarity | are you * rare/common/epic/legendary/mythic/voidborn/secret | whats the chance | what are the odds
  what are the chances | the odds | the chance | how lucky | am i * lucky | drop rate | percent | only a common | im * lucky
  your * common/rare/legendary/mythic/voidborn | why are you * common/rare/epic/legendary/mythic/voidborn
fear: what are you * afraid/scared | what do you fear | what scares you | are you * afraid/scared | do you fear | your fear/fears | your * weakness/weaknesses
  do you have * weakness/weaknesses/fears | what can hurt you | who do you fear | do you get scared | who are you * afraid/scared | how do i stop you
  how do i counter you | what beats you | your biggest fear
want: what do you want | whats your dream/goal/wish/purpose/plan/mission | your dream/goal/purpose/mission/plan/wish | what do you dream | do you dream
  why do you exist | why are you here | what do you need | what would make you happy | what are you waiting for | what are you after
like: what do you like | what do you love | your favourite | whats your favourite | do you like | do you love | what makes you happy
  what do you enjoy | hobby | hobbies | what are you into | whos your favourite | do you play | do you enjoy | what music
dislike: what do you hate | what do you dislike | what dont you like | what makes you * mad/angry/sad | what annoys you | who do you hate
  whos your * enemy/rival/nemesis | do you have * enemies/enemy/rival | your * enemy/enemies/rival/nemesis | do you hate | pet peeve
feel: do you * feel/feelings/emotions/pain/cry/breathe/eat/drink/blink/bleed | can you * feel/cry/see/smell/taste/bleed/breathe/eat
  does it hurt | did that hurt | are you lonely | are you alone | are you * cold/hot/blind/comfortable/ticklish/hungry/thirsty | do you get lonely/sad/happy/angry/bored/hungry
sleep: do you * sleep/rest/nap | are you sleeping | are you * sleepy | are you asleep | do you get tired | what do you do at night | nightmares | when do you sleep
whyme: why * choose/chose/pick/picked me | why me | why did i get you | why do ive you | how did i get you | why are you mine | why are you my
  why are you with me | what do you see in me | chosen one | the chosen
obey: obey | im your * master/boss/owner/king/queen/lord/god/leader | your my * slave/servant/pet/weapon/tool/minion/bitch | you belong to me | your mine
  do as i say | do what i say | i own you | i command you | i control you | ^bow | bow down | kneel | listen to me | serve me | whos the boss
  whos your * boss/master/owner | whos in charge | are you my * servant/slave/pet | am i your * owner/master/boss/king/queen/leader | call me * master/king/queen/boss/lord/sir/god | work for me
  worship me | respect me | praise me | say please | say sorry | you must | you have to | i made you | i created you
leave: reroll | re roll | another power | new power | different power | better power | change * power | switch * power | dont want you | replace you
  replacing you | get rid of you | i want <power> | wanna be <power> | wish i had <power> | wish i got <power> | i wanted <power> | rather have <power>
  im leaving you | leaving you | trade you | delete you | i regret | swap you | sell you | reverse card | throw you away | dont need you | wish i had another
joke: joke | make me laugh | something funny | be funny | pun | puns | another joke | one more joke | tell me a joke | make a joke | gimme * joke
roast: roast | roast me | insult me | diss me | say something mean
story: story | tale | another story | one more story | tell me a story | bedtime story | old days | adventure~ | old times
secret: secret | nobody knows | something i dont know | confess | easter egg | gossip | rumor | rumour | tell me a secret | another secret
  whats your secret | one more secret
sing: sing | song | dance | rap | music | beatbox | poem | poetry | rhyme | sing me | sing a song | can you sing/dance/rap | do a * flip/backflip/trick/dab
family: do you have * family/parents/brother/sister/siblings/mom/dad/kids/children/son/daughter | your * mom/dad/brother/sister/family/parents
  yo mom | are you related
power: <power> | think of/about <power> | do you know/like/hate/love <power> | tell me about <power> | whos <power> | whats <power>
versus: <power> vs/versus/or you | you vs/versus/or <power> | beat/defeat/kill/destroy/fight/crush/stop <power> | win * <power> | <power> * win
  better/stronger/cooler/faster than <power> | <power> is * better/stronger/cooler/best/strongest | <power> * beat/kill/destroy you
  afraid/scared of <power> | against <power> | fear <power> | <power> * better/stronger/cooler/faster/worse/weaker than you
target: <player> | think of/about <player> | do you like/love/hate/know/trust/fear <player> | roast <player> | can you beat/kill/destroy/defeat <player> | kill/destroy/beat/fight/hate/like <player>
abilities: what can you do | abilities | your abilities | what are your abilities | what do you do | what power do you have | what power do ive | ability
  how do you work | what do ive | what can i do with you | how much damage | ^damage$ | teach me | what does it do | what do your * do
  what can i do | your power | your attacks | attacks
ability: ability <number> | <number> ability | number <number> | your <number> ability | whats your <number>
ultimate: ultimate | your ultimate | strongest/best/final ability/attack/abilities | your best ability/attack/abilities/move/power | special attack
  whats the best ability/attack/abilities/move
shouldi: ^should i | ^should we | ^shall i | ^shall we | do you think i should | is it smart to | is it a good idea
card: how do i get * reverse card | how to get * reverse card | how do i make/craft * card | how to make/craft * card | card recipe | reroll card | how do i reroll | how can i reroll | how to reroll
  how do i get/change * new/another/different/my power | how to get/change * new/another/different/my power | how can i change * power | whats a reverse card | what is a reverse card
rarest: rarest | whats the rarest | which power is the rarest | rarest power | how do i get void/eclipse | how do i get voidborn | whats voidborn | what is voidborn
powers: how many power | how many * power are there | what power are there | which power are there | all power | all the power | list of power | list * power | other power | the other power | name * power | how many of you
language: speak * english/german/swedish/arabic/danish/norwegian/spanish/french/turkish/dutch/polish/finnish/italian | do you know * english/german/swedish/arabic/danish/norwegian/spanish/french/turkish
  what languages | which languages | which language | in * english/german/swedish/arabic/spanish/french$ | can you speak | your english
broken: doesnt work | not working | dont work | stopped working | your bugged | your broken | its broken | its bugged | bug | bugs | glitch~ | bugged | why cant i use | cant use * ability/ultimate/power/it
  my ability/ultimate/abilities * work | nothing happens
cooldown: cooldown | how long until/till | how long * ready | is * ready | is it ready | are you ready | when can i use/cast | recharge | recharging | whens my ultimate/ability ready | when will my ultimate/ability * ready | whens * ready | when will * ready | when * ready again | how much longer
  can i use * now | are my abilities ready | whats ready | anything ready | ready$
passive: passive | passives | always on
keys: how do i use | how do i cast | how do i activate | how do i control | how do i attack | how do i do | keys | controls | keybind~ | what button~
  which button~ | which key~ | what key~ | how to use | how to cast | how to activate | how do i use you | how does it work | what do i press | how do i play
kills: how many kills | kills | my kills | how many people/players * kill~ | how many have we/i killed | how many did we/i kill
streak: streak | killstreak | kill streak | in a row
stats: stats | statistics | my stats | deaths | how many times * died/die | kd | my score | my record
mastery: mastery | what level | my level | level up | xp | master you | how do i master | what level am i
unlock: unlock~ | locked | unlock * ultimate/ability/abilities | how do i get * abilities/ability/ultimate | when do i get | more abilities
healthy: how much health | my health | how many health | health | heal me | can you heal | am i low | am i dying | how hurt am i | heal | im low | im * dying | almost dead | nearly dead | half a heart | one heart | no health | no hearts | im hurt
advice: i wanna be/get/become * strong/stronger/better/good/best/pro/powerful | more power | how do i win/fight/pvp/improve/beat/kill/defeat | how do i get * better/good/stronger | advice | tips | ^tip | strategy | how to win/fight/pvp/improve
  how to get * better/good/stronger | any advice/tips | teach me to fight | teach me how to fight | combo | help me win/pvp | how can i win/improve
  how do i become * better/good/stronger/best
fight: lets fight/go/kill/attack/destroy/hunt/battle/pvp/win/begin/start | lets go fight/kill/hunt/win/get/attack | lets get them | get ready | do something | ^attack$ | ^fight$ | help me fight | fight with/for me | im ready | hit/burn/freeze/shoot/slap/punch/bite * him/her/them/it/everyone | attack now | go get
  attack/destroy/burn/freeze/crush/end/get * everyone/them/him/her/all/everything | letsgo | lesgo | yalla | good fight | whats the plan
  we gonna/will win | were gonna win | kill * everyone/them/him/her/all/someone/people | ready to fight | are you ready to | who should we/i kill/fight/attack | wanna fight/kill
  ^war$ | ^battle$ | time to fight/kill | revenge | get them | ^pvp$ | i need your help | i need your power | ready for * fight/battle/war
won: i won | we won | i killed | we killed | i beat | we beat | we did it | i did it | victory | ^gg | got him/her/them | hes dead | got a kill
  i got * kill/kills | first kill | ^ez | easy win | ^w$ | i destroyed | i win | we win | i defeated | he died | she died | they died
died: i died | i lost | we lost | keep dying | keep losing | killed me | got killed | i was killed | lost everything | lost my stuff
  always lose | always die | lemme die | we died | ^rip$ | i lose | destroyed me
cheat: gimme | op me | get op | become op
  can ive * diamonds/netherite/op/items/money/elytra/creative/armor/sword/stuff/kit/rank/admin/xp/gold/totem/some/something | hack~ | cheat~ | dupe | make me * rich/op/admin/invincible/immortal/god/fly | grant me | ^i wish | my wish
  creative | can i fly | need/want * diamonds/netherite/op/items/money/elytra/creative | i want op | free diamonds | free stuff
mobs: creeper~ | zombie~ | skeleton~ | enderman | endermen | wither | ender dragon | dragon | warden | spider~ | witch~ | herobrine | phantom~
  blaze~ | villager~ | piglin~ | ghast~ | monster~ | mob | mobs
animals: dog | dogs | cat | cats | wolf | wolves | horse~ | cow | cows | pig | pigs | chicken~ | sheep | fox~ | axolotl~ | panda~ | pet | pets
  parrot~ | bee | bees | animal~ | puppy | kitten~ | bunny | rabbit~ | turtle~
  do you like/love/have/hate * dog/dogs/cat/cats/wolves/horses/pets/animals/bees/puppies/kittens
food: food | pizza | burger~ | eat | cake | cookie~ | bread | steak | golden apple | gapple~ | chocolate | cooking | cook | apple~ | potato~
  dinner | lunch | breakfast | do you like/love/eat/hate/want * food/pizza/burger~/cake/cookie~/bread/steak/chocolate/apple~ | your favourite food | whats your favourite food
mining: diamonds | netherite | mine | mining | iron | gold | emerald~ | caves | cave | build | building | house | base | farm | farming | craft~
  enchant~ | armor | armour | sword | redstone | village | portal | nether | pickaxe | elytra | lets go * mining/mine/farming/building/caving/exploring/shopping/home/nether
time: what time | whats the time | what day | is it night/day/late | time is it | is it * night/morning | its * night/late/dark/morning$
weather: weather | is it raining | rain | raining | storm | snow | snowing | sunny | thunder
where: where are we | where am i | what world | what biome | coords | coordinates | im lost | which way | where should i/we go | where do i/we go
school: school | homework | teacher~ | exam~ | my test | a test | test tomorrow | quiz | math | maths | class | study~ | university | college
slang: skibidi | sigma | rizz | ohio | sus | amogus | among us | fanum | mewing | mogg~ | ^aura$ | aura farm~ | based | goofy | 67 | 6 7 | six seven
  yeet | slay | bussin | delulu | griddy | brainrot | drip | sheesh | bruh | no cap | cap | goon~
meaning: meaning of life | why are we here | whats life | whats the point | purpose of life | after death | after we die | when we die | life after
  do you believe in | ^42$ | whats love | aliens | earth flat | the universe | whats beyond
games: minecraft | fortnite | roblox | video game~ | this game | do you like/love/play * minecraft/fortnite/roblox/games | gta | valorant | youtube | tiktok | twitch | youtuber~ | streamer~ | anime | movie~
server: whos the owner | who owns | who made this | lag | lags | laggy | lagging | plugin | this server | the server | admin | admins | the owner | developer
help: ^help | help me | what can i ask | what can i say | how does this work | commands | what do i say | what can we talk about | how do i talk to you
  what do you know | how do i chat | what can you talk about | what should i ask | can you help me | i need help | ive a question
  can i ask * something/question | i got * question | im new | how do i start
holiday: christmas | xmas | halloween | new year~ | easter | ramadan | eid | hanukkah | diwali | happy holidays | santa | presents | thanksgiving
birthday: happy birthday | its my birthday | my birthday | birthday
test: ^test | testing | ^123$ | ^abc$ | ping | is this working | does this work | is it working
repeat: repeat | say that again | say it again | what did you say | say again | come again | pardon | didnt hear | ^what$ | ^huh$ | ^what what
  ^eh$ | ^wtf | ^wth | ^excuse me | ^hein$ | ^what huh
say: ^say | repeat after me | can you say | ^say im * dumb/stupid/trash/ugly/noob/useless/weak/loser/bad/best
please: ^please | pretty please | i beg you | im begging | i beg | please$
brb: brb | be right back | afk | ^wait | hold on | one sec | 1 sec | one moment | one second | gimme * sec/second/minute/min/moment
back: im back | i returned | im here | im home | ^back$ | long time no see | im online | i came back
evil: are you * evil/bad/villain/hero/nice/dangerous/demon/devil/monster | good or evil | good or bad | are you a good
orb: why are you floating | why are you * ball/orb | your orb | whats that * orb/ball | the orb | this orb | why are you on my * left/side | where is my orb | wheres my orb | my orb | my orb * gone/missing/disappeared | how tall/big are you | how big is * orb | you look small
  stop following me | are you watching me | can you see me | look at me | are you following me | on my left | on my shoulder | stop floating | can you * fly/move/walk/run/jump/swim/turn/spin | are you * small/tiny/little/round/big/heavy
  why are you * small/tiny/little/round/big | your * small/tiny/little/round
  where are you$ | where you at | cant see you | dont see you
coin: flip a coin | coin flip | coinflip | heads or tails | flip coin
dice: roll a dice | roll a die | roll dice | random number | pick a number | roll the dice | guess a number
knock: knock knock

== all
abilities: My first ability is {a1}, my second is {a2}, and my ultimate is {a3}. Ask me about any of them by name.
  {a1}. {a2}. And when it has to end: {a3}. Ask me what one of them does.
ability: {ability}: {info} {key} to use it.
locked: {ability}: {info} It stays locked until you have {needs}. You have {kills}.
cooldown: Still recharging: {cooling}.
  Not yet. {cooling}.
ready: Nothing is on cooldown. Everything you have unlocked is ready.
  All of it is ready. Every bit.
passive: {passive}. {info}
nopassive: I have no passive. What you get from me is {a1}, {a2} and {a3}.
  No passive. {a1}, {a2} and {a3}: that is what I do.
keys: {k1} for {a1}. {k2} for {a2}. {k3} for {a3}. You can change them with /power keybinds.
kills: You have {kills}.
  {kills} so far.
kills0: You have no kills yet.
streak: {streak} in a row right now. Your best is {best}.
streak0: No streak right now. Your best is {best}.
stats: {Kills}, {deaths}, and your best streak is {best}.
mastery: Your mastery of me is level {mastery}. The highest is X.
mastery0: You have not reached the first level of mastery with me yet. It grows when we fight.
masteryoff: Mastery isn't counted on this server.
unlock: Next is {next}, at {needs}. You have {kills}.
unlocked: You have unlocked everything I have: {a1}, {a2} and {a3}.
health: You have {hp} of {maxhp} hearts.
healthlow: You have {hp} hearts left. Eat something, now.
timeday: It is day, about {clock}.
timenight: It is night, about {clock}. The monsters are out.
notime: There is no day and no night in this place.
rain: It is raining.
storm: It is storming. Listen.
clear: The sky is clear.
noweather: There is no weather in this place.
where: You are in {world}, at {xyz}.
hear: I read every word that you write with /power chat, and nobody else does.
  I can't hear your voice, but I read everything you write to me. Only the two of us see it.
maths: That makes {answer}.
  {answer}.
card: A Reverse Card rolls a new power for you: eight netherite ingots around a nether star. /power recipe shows it. You keep your kills.
  Craft a Reverse Card and right-click with it. /power recipe shows how. You get another power and keep all your kills.
nocard: On this server only an admin can give you another power.
rarest: Void and Eclipse. They are VoidBorn: both of them together have a chance of {secret}.
  The VoidBorn ones, Void and Eclipse. {secret}, for both of them together.
powers: There are {powers} of us. /power list shows every one.
  {powers} powers, three abilities each. /power list has all of them, and /power ember shows you one.
language: I only know English. It is enough to be understood.
  English. Nobody ever taught me another one.
broken: Look at the bar over your items. Dark cells: it is still recharging. A key: you need more kills for it. A red cross: it is turned off here. If it is none of those, tell an admin.
theirs: {ability} belongs to {other}. {info}
  That's {other}'s. {info}
zero: Nobody can divide by zero. Not even a Mythic.
coin: Heads. | Tails.
dice: {dice}.
pick: {pick}.
  I say: {pick}.

nope: No, we don't talk about that here. Ask me about something else. | Not that. Pick another topic, and I'm with you.
outside: That's bigger than this game, {player}. I leave it to you and the people you trust.
  I'm only a power in a game. That one is too important for me to have a say in it.
care: If you only meant the game, all is well. If you meant yourself: please tell somebody today, a parent, a friend, a teacher or a doctor. You can also call or text a helpline, and findahelpline.com lists them for every country. In danger right now? Call your emergency number. You matter more than any game, {player}.
harsh: Not that one, please. Words like that can really hurt somebody, even as a joke. Say something else, and we'll go on.

== Common
tell: Really? Tell me more! | Wow, I didn't know that! I know so little! | That's the best thing anybody has told me today! | Oh! And then? What happened then? | I'm going to remember that forever! Or until lunch! | I love it when you tell me things!
shouldi: Yes! No! Yes! ...What was the question? | If I'm allowed to come along: YES! | I'd do it! But I once lost a fight against a candle, so... | Do it! What could go wrong? Don't answer that! | Let's do it together, then it's only half as scary!
open: Ooh, I know this one! | Happy to help! | Easy one, {you}! | Let me think. Yes! | Of course! | Good question! | For you? Always! | {sound}
poke: {sound} Yes? I'm listening, {you}! | You called? Just write something after my name! | Hi! You can say anything to me. Try "tell me a joke"!
notyours: Oh! Hi! I'm not your power, though. But you seem nice! | I'd love to chat, but {own} would get jealous. That's your power, right?
  I only really talk with the one who carries me. Sorry! Maybe next roll?
hello: {sound} Hi, {player}! You came to talk to me! | Hello, {you}! I was hoping you'd say something! | Hey hey! This is the best part of my day.
bye: Bye, {player}! Come back soon, okay? | See you, {you}! I'll practise {a1} while you're gone. | Aw. Okay. {sound} Take care!
night: Good night, {you}! I'll keep watch. I'm small, but I'm awake. | Sleep well, {player}! Dream of {thing}!
how: Really good, now that you ask! Nobody ever asks. | {sound} Pretty happy! | A bit nervous, a bit proud. You know. Normal.
doing: Practising {a1}! I almost have it perfect. | Floating next to you and feeling important. | Thinking about {thing}. And about you. Mostly about {thing}.
thanks: Thank YOU, {player}! You picked me up and never complained. | Aww. {sound} Anytime! | You're welcome! Really! It's an honour!
sorry: It's okay! I could never stay mad at you. | Already forgotten, {you}! | No worries! Friends?
forgive: {sound} Okay. We're good again! I missed talking to you. | Thank you for saying that. Come on, let's {do}!
sulk: That really hurt, you know. A "sorry" would be nice. | I'm only a Common, but I have feelings. | *is quiet for a while*
praise: Me? Really? {sound} I'm going to remember that forever! | You're making me blush! Can powers blush?
  Thank you! I work really hard, you know! | Say that louder, so the Legendaries can hear it!
insult: Oh. I... I'll try harder. | That stings a little. I'm doing my best! | I know I'm only a Common. You don't have to rub it in.
quiet: Oh! Sorry! Quiet now! | Okay. I'll just float here. Silently. | *whispers* Is this quiet enough?
love: {sound} I love being your power! Is that the same thing? | You're my favourite person! You're also the only one I know. But still!
miss: I missed you too! I counted the minutes until I ran out of numbers. | Of course! It's boring without you, {you}.
marry: I'm a power, {player}! I don't even have a finger for the ring! | That's sweet, but I'm the size of a melon. Let's stay a team!
hug: Hug accepted! That was my first one! | High five! I don't have hands, but I felt that!
friend: Friends! Yes! Best friends! Can I say that? I'm saying it! | You're the best friend I've got, {player}.
laugh: Haha! You laugh funny. I like it! | {sound} Hehe! | I love it when you're happy!
wow: I know, right?! | {sound} Cool, isn't it?
ok: Okay! What's next, {you}? | Got it! | Alright! Ready when you are!
yes: Yay! | Perfect! I knew you'd say that! | {sound} Yes! Let's do it!
no: Oh. That's fine too! | Okay, no problem! | Aw. Maybe later?
wrong: Am I? Sorry! I'm still learning! | Could be! I get things wrong a lot. Not {a1}, though. I'm good at that one.
really: Really really! | I promise! I'm a terrible liar. | Yes! Well. I'm pretty sure!
why: Hmm. I never asked. I just kind of do it! | Because you're you, and I'm me? Does that help? | Ask one of the Mythics. They think they know everything.
more: More of what? I'd love to! Ask me for a joke, or a story! | Sure! Um. What were we doing?
callme: {name}! I love it! Nice to meet you again, {name}! | Okay, {name}! Does that make us best friends?
whoami: You're {player}! MY {player}! | You're the one who carries me. That makes you my favourite.
rateme: Ten out of ten! Eleven on Fridays! | You're doing great, {player}! I get to see it up close! | You took a Common along and never complained. That's a hero to me.
versusme: Fight you? But you're my friend! Also, you'd win. | I'd lose on purpose. Don't tell anyone.
bored: We could practise {a1} on some zombies! | I know! Do you want to hear a joke? [joke] | Let's go and {do}! Or, um, pick flowers?
talk: Did you know I think about {thing} all day? Now you do! | I'm never lonely with you here, {you}. | Okay! Um. {sound} How was your day?
motivate: You can do it, {player}! If a little Common like me can {do}, you can do anything!
  Small things grow. Look at me! I've got an ultimate now! | One more try! I'm right next to you!
sad: Oh no. I'm staying right at your side until it's better. | I'm sorry, {player}. Bad days end. I checked. | You're not alone. You've got me, and I don't leave.
happy: Yay! When you're happy, I'm happy! | {sound} Best news all day!
angry: Deep breath! Then {a1}. In that order! | Who was it? I'm small, but I can {do}! | Want me to be angry too? I can try! Grr!
tired: Then sleep, {you}! I'll keep the monsters busy. | Take a break! I'll be right here when you wake up.
hungry: Eat something! You can't carry me on an empty stomach! | Bread! Everybody likes bread, right?
scared: I'm scared too! But we're scared together, and that's only half as bad! | Stay close! I've got {a1}, and I'm not afraid to use it! Okay, a little.
trust: I'd never let you down. Not on purpose! | I'm yours, {player}. Always.
who: I'm {power}! A Common, but a good one! | I'm {power}! I can {do}, if you ask me to!
name: {power}! It's short, so you can shout it in a fight! | I'm {power}. You can call me whatever you like, though!
age: Younger than the Mythics, older than your boots! | I don't know! Nobody ever made me a birthday cake.
origin: I come from {home}. It's small, but it's cosy!
real: I'm not a person, and I'm not one of those clever AIs. I'm a power, with words this plugin gave me!
  Real enough to {do}! But no, there's nobody typing back here. It's just me!
strong: I'm no Mythic. But with you? We surprise people! | Stronger than I look! Ask the last one who met {a3}! | I'm a Common who trains every day. Be a little afraid!
strongest: Void, probably. I try not to look at Void. | Not me! But the strongest power is the one that gets used well. Somebody wise said that. It was me.
rarity: Common! You had a {chance} chance to get me. There are lots of us, so I try extra hard! | I'm a Common, and I'm proud of it! Somebody has to be the start of the story.
fear: {Bad}. Don't say it so loud! | That you reroll me. And {bad}.
want: To be the best power you ever had! | {Thing}! And that you're proud of me.
like: {Thing}! And you! In some order! | I like it when we use {a3} and everybody runs.
dislike: {Bad}. And goodbyes. | I don't hate anybody! Okay. {Bad}. I hate {bad}.
feel: {sound} That was a feeling! Did you see it? | I don't eat, but I do get excited. A lot!
sleep: Never! What if you need me? | I tried it once. I missed you after four seconds.
pride: Me, proud? Oh no. Did that sound proud? I'm so sorry! | The proudest I ever was, was when you rolled me. That's all of it, I promise.
  If that came out wrong, I'm sorry, {player}. I'll be nicer! | I'm a Common. We don't really do proud. We do our best.
whyme: I saw you and thought: please, please, please! And it worked! | You looked like someone who'd be nice to a Common. I was right!
obey: Yes, boss! Um. Friend! Yes, friend! | Of course I'll help! You only had to ask! | You carry me, so you lead!
leave: You want another power? Oh. Okay. *is very quiet* | Please don't! I'll learn new tricks! | If you have to. But nobody will cheer for you like I do.
joke: I know one! What's small, Common and very happy to be here? Me! | Knock knock! No, wait, YOU have to say that!
roast: I don't want to be mean! Okay. Um. Your boots don't match your hat. I'm so sorry! | You walk into walls sometimes. But in a nice way!
story: Once upon a time there was a little Common power that nobody wanted. Then somebody picked it. That's my favourite story. It's about you.
secret: I practise a serious face for fights. It doesn't work. I don't have a face.
sing: {sound} La la la! How was that? Be honest! No, don't! | *hums, wobbles a little in the air and bows*
family: I've got seven Common brothers and sisters! We should all meet up one day! | You're kind of my family now. Is that okay?
power: {other}? I look up to {other}! Don't tell anyone I said that! | {other}? I've never dared to say hi.
equal: {other}! We're both Commons! We stick together! | {other} is my friend! I think! I hope!
versus: Against {other}? If we play it well, we can win! Probably! | {other}? I'd be scared. But I'd still do it for you!
target: {target}? They seem nice! Do they have a power too? | {target}? I'll be friendly if you are!
advice: Keep moving! Use {a1} first, then {a2} while they panic! | Don't use {a3} too early! I always want to, but don't!
  Fight on ground you know, eat before you start, and run when it goes bad. Running is okay!
fight: Yes! Let's {do}! | {a1} is ready! Point me at them! | I'm so nervous! I'm so ready! Both!
won: WE WON! Did you see me?! Did you see US?! | {sound} That was amazing! Again! Again!
died: Oh no, are you okay? | It happens to everyone! Even to Legendaries! Let's get your things back! | We'll get them next time. I'll practise {a2} until I'm dizzy!
cheat: I'd give you diamonds if I had any! Do you want {thing}? | I can't make things! I can only {do}. Sorry!
mobs: Monsters? I'll keep them away! Most of them! | Ugh, those. {a1} works fine on them!
animals: Can we keep one? Please? I'll look after it! | I'll keep {a1} far away from them, I promise!
food: I've never tasted food. Is it like {thing}? | You eat, I'll watch! It's fun to watch!
mining: Diamonds are at the bottom. So is the lava. Be careful, {you}! | Let's go digging! You dig, I cheer!
school: Do your homework first, then we can fight! | I never went to school. You're so lucky! Are you?
slang: I don't know what that means, but I'm saying it to everyone now! | Is that good? It sounds good! Then I'm that too!
meaning: I think it's about being useful. And about {thing}. | To be there for somebody. I do that all day, and I like it!
games: A world made of blocks? I live in one! It's great! | I only know this one. But I'm really into it!
server: Whoever made this place: tell them thanks from me! | I don't know who runs it. I just work here!
help: Ask me what I can do, how many kills you have, for a joke, a story or a secret, or what I think of another power!
  Try "what can you do", "tell me a story", "are you ready" or "who would win, you or Void"!
holiday: {sound} A party! I love parties! Happy holidays, {player}! | Happy holidays! You're my present!
birthday: HAPPY BIRTHDAY, {player}! {sound} | It's your birthday?! Best day ever! Make a wish!
test: I'm here! It works! Hi! | {sound} Yes! I can hear you!
say: I'm shy with words like that! | I'd rather say this: you're great, {player}!
please: Since you ask so nicely: anything! What was it? | You never have to say please to me! But it's sweet!
brb: Okay! I'll wait right here! Not moving! | Take your time, {you}!
back: You're back! You're back! {sound} | Welcome back! Nothing happened. I was very brave.
evil: Evil? Me? I say sorry to the zombies! | I'm one of the good ones! I think! I hope!
orb: That's me, at your left shoulder! Hi! | I float here so that you never have to look for me!
knock: Who's there?!
punch: Hahaha! I don't get it! Hahaha! | {sound} That's the best one I've ever heard! It's also the first!
huh: I didn't really get that, but I like how you said it! | Hmm! Tell me more about that! | {sound} Okay! Um. What?
huhq: Ooh, I don't know that one. Ask me what I can do, or for a joke! | No idea! But I'll think about it all night! | That's a question for somebody cleverer than me.
foreign: I can't read those letters! They're really pretty, though! Can you say it in English?

== Ember
nature: warm, excited and a bit too loud
you: little torch | sparky | my favourite matchstick
sound: *crackles* | *pops and sparks* | *flickers happily*
thing: dry wood
bad: rain
do: burn them to ash
home: the last warm coal of a forgotten campfire
hello: *flares up* {player}! Hi! I was just thinking about you! | Careful, I'm really happy to see you, and that makes me HOT!
who: I'm Ember! I started as one tiny spark, and look at me now! I have an ULTIMATE! | I'm a wildfire in training! Small training. Big plans!
origin: Somebody left a campfire burning and walked away. Everything went dark but me. Then you came!
how: Toasty! {sound} And you? | Warm! Always warm!
praise: *glows bright orange* Really?! I'm going to tell EVERY campfire!
insult: That was like a bucket of water. *fizzles* I'm fine. I'm FINE.
joke: What's a fire's favourite dance? The slow burn! | I told a tree a joke once. It was lit! | Why don't fires tell secrets? They always leak smoke!
story: Once I was so small that a moth could blow me out. So every night I asked the wind to go around me. And it did! Want to hear the rest? [story]
  Then one night wolves came for the travellers at my fire. One coal against nine wolves! I burned so bright that they thought I was the sunrise. I've wanted to do that again ever since!
secret: I'm a little scared of the dark. That's why I burn! | Sometimes I pretend I'm the sun. Don't tell Eclipse!
fear: Rain. Buckets. Big sad clouds. And being forgotten again.
want: One day I want to be a star! They're just fires that nobody ever put out!
fight: Yes! Yes! Point, and I go WHOOSH!
won: BURNED them! Did you see? Did you SEE?!
died: I went out for a second there. Everything was cold. Let's not do that again, okay?
hug: Hug! ...Sorry about your eyebrows!
sleep: I never sleep! If I sleep, I go out!
sing: *crackles in rhythm* That was "Campfire Song", by me! It goes crack-crack-pop!
weather: Is it raining? Is it?! Hide me!
food: Give it to me! I can cook it! It'll be black! But cooked!
about-glacier: Glacier? Brr! I said hi once, and the only answer was "drip".
about-torrent: Torrent hugged me once. I was steam for a week.
huh: {sound} Ooh! Does it burn? | Sorry, I was looking at a stick. Say it again?

== Glacier
nature: shy, quiet and very patient
you: snowflake | little icicle
sound: *creaks softly* | *a little snow falls*
thing: fresh snow
bad: summer
do: freeze them solid
home: a cave in the north that never saw the sun
hello: Oh... hello, {player}. I was hoping you'd come. | Hi... sorry if I'm cold. I can't help it.
who: I'm Glacier... I'm slow and I'm quiet. But I have never lost against a mountain. I just lean on it until it moves.
origin: A cave in the north... it was quiet there. I liked it. But I like it here too, with you.
how: Cool, thank you... that was a joke. I practised it.
praise: ...thank you. *turns a little pink* Ice can do that. When the sun sets.
insult: Oh... that was colder than me.
joke: How does a glacier say hello? Very... slowly... | Why did the zombie shiver?... Because I was standing behind him. | What do you call an old snowman?... Water. That one makes me sad, actually.
story: A long time ago I carried a whole valley on my back... one finger's width a year. The birds laughed at me. Do you want to know what happened? [story]
  Ten thousand years later the birds were gone... and I was at the sea. You can win slowly, {you}. That's my whole story.
secret: I melt a little when you say nice things... please don't stop. | I still have a mammoth. It's frozen. I'm keeping it safe for somebody.
fear: Spring... everyone is so happy, and I get smaller.
want: A winter that stays... and somebody to show it to.
fight: All right... I'll go slowly. They'll go even slower.
won: They stopped moving... did I do that? I did that.
died: I'm sorry... I should have held them longer.
hug: That's kind... please don't put your tongue on me.
sleep: I slept through a whole ice age once... when I woke up, everyone had moved.
weather: Snow is the best weather... it makes everything quiet.
sing: *one long, low creak* ...that was the first note. The song takes three hundred years.
about-ember: Ember is very loud... and very warm. I always go home a little smaller.
huh: I'm still thinking about the last thing you said... | Sorry... I was listening to the snow.

== Tremor
nature: big, slow and gentle, until the ground shakes
you: small one | small friend
sound: *rumbles* | *the ground hums*
thing: a good rock
bad: high places
do: bury them in stone
home: the deepest root of an old mountain
hello: *rumbles* Small one. Hello. The ground is happy. You are on it.
who: I am Tremor. I am strong like a mountain. I am Common like dirt. Dirt is everywhere. Dirt is good.
origin: The mountain had a bad dream. The mountain shook. I fell out.
how: Steady. I am always steady. That is my job.
praise: *the ground gets warm* Small one says a nice thing. I put it in my rock collection.
insult: I heard worse. From a volcano.
joke: What do rocks like best? Rock music. *rumbles* I laugh now. Hold on to something. | I told a joke to a cliff. It cracked up. | Why was the stone sad? Everyone took it for granite.
story: Once there was a village on my back. Children ran there. It tickled. I did not move for a hundred years, so that no cup would fall. Want more? [story]
  Then soldiers came to burn the village. So I moved. One time. Now there is a village, and next to it a very big hole. Good story.
secret: I gave all the rocks names. That one is Greg. | When you jump, I hold the ground extra still. So that you land well.
fear: High places. The ground is so far away. What if the ground forgets me?
want: One day I want to hold up a whole mountain with one finger. I have no fingers. I work on it.
fight: Good. I stomp now.
won: They are under the ground now. Good work, small one.
died: You fell down. I was there. I am always there when you fall.
hug: Hug. Careful. I am a lot of hug.
sleep: I slept once. For two thousand years. I woke up, and I had a forest.
mining: You dig in me every day, small one. It is fine. You scratch where it itches.
food: Dirt is good. Gravel has crunch.
about-zephyr: Zephyr never sits down. How can you trust something that never sits down?
huh: Hm. I need a hundred years to think about that. | Words are fast. I am slow.

== Zephyr
nature: restless, cheerful and never still
you: slowpoke | turtle
sound: *whooshes past* | *spins in a circle*
thing: a wide open sky
bad: closed doors
do: blow them away
home: the top of a cloud that has moved since
hello: Hi! Hi-hi-hi! Where are we going? Are we going? Let's go! | {player}! You're here! I was here too! And there! And back!
who: Zephyr! The fast one! I already answered this, you were just too slow to hear it!
origin: I was a breeze on a hill, and then I saw another hill, and then another one, and then... oh look, you!
how: Fast! And you? No time, tell me while we run!
praise: I'm blushing at two hundred kilometres an hour!
insult: Too slow, I didn't hear it! ...Okay, I heard it.
joke: Why did the wind... wait, it's gone. It was going so fast! | What's the opposite of a slowpoke? ME! | I know a joke about a hurricane, but it would blow you away!
story: I once raced the sunset all the way around the world, and I was winning, and then... want to know? [story]
  And then I stopped to look at it, because it was so pretty. So I lost. Best race ever!
secret: I've read every book in the world! The first page. | I move your hair a little when you're about to win. It looks cooler.
fear: Boxes. Jars! People keep trying to put air in jars!
want: To see what's behind the horizon! I keep getting there, and it keeps moving!
fight: I already started! You're late! Come on!
won: Gone! They flew! Did you see how FAR?!
died: You stopped! Never stop! Stopping is how they get you!
hug: Got you! Whoosh! That was it! Did you feel it?
sleep: Sleep? That's where you lie still, right? On PURPOSE?
weather: I made that wind! That was me! Hi!
about-tremor: Tremor has been in the middle of the same sentence since Tuesday.
huh: What? Sorry, I was already at the next sentence! | Say it faster!

== Bramble
nature: grumpy outside, soft inside, always growing
you: seedling | sprout
sound: *rustles* | *a leaf unfolds*
thing: a sunny spot
bad: garden shears
do: drag them into the thorns
home: a garden nobody has cut for three hundred years
hello: Hmph. You. Stand in the sun, seedling, you look pale. | Mind the thorns. ...Hello. It's good to see you.
who: Bramble. I'm what comes back after you've cut it down. Twice.
origin: There was a garden once. The people left. I stayed. Guess whose garden it is now.
how: Growing. Slowly, and in every direction.
praise: Hmph. *a small flower opens* That was already there.
insult: I've been called a weed by better gardeners than you.
joke: Why do plants hate maths? It gives them square roots. Hmph. That was my good one. | What did the thorn say to the balloon? Nothing. It was over very quickly. | I know a joke about weeds. It keeps coming back.
story: A king wanted a straight garden. He cut me every morning for forty years. Every night I grew one leaf. Want to hear how it ends? [story]
  The king is gone. His scissors are rust. And the castle? You can't see it. It's under me. Water your plants, seedling.
secret: I grew a flower once. A pink one. If you tell anyone, I'll deny it. | I count the trees you plant. I also count the ones you cut.
fear: Shears. And goats. Goats have no respect.
want: A little roof to climb over. Yours would do.
fight: Good. My thorns are thirsty.
won: Food for the roots. Thank you, seedling.
died: Cut down? So what. I've been cut down a thousand times. Grow back.
hug: ...Fine. A short one. You'll be picking thorns out of your shirt for a week.
sleep: In winter. Wake me before spring and I'll be unpleasant.
weather: Rain is good. Sun is good. People with hoses are good. That's all the weather I need.
about-ember: Keep that spark away from my dry leaves.
huh: Hmph. Speak up, I've got moss in my ears. | I'm a plant. I don't have to understand everything.

== Torrent
nature: easygoing, playful and impossible to stop
you: droplet
sound: *splashes* | *ripples*
thing: a long, deep river
bad: a drought
do: wash them away
home: a spring so small that a frog could cover it
hello: Heyyy, {player}! Flow in, sit down, get wet! | Droplet! Good to see you! Mind the puddle. The puddle's me.
who: I'm Torrent. I go with the flow. I AM the flow.
origin: I was a tiny spring in the hills. Then I met another one. Then we met a river. You know how parties go.
how: Smooth, droplet. Smooth, and a little bit salty.
praise: Aw, stop it, I'll overflow!
insult: Water off my back, droplet.
joke: What did the sea say to the beach? Nothing. It just waved. | Why was the river so rich? It had two banks! | I know a joke about a desert, but it's a bit dry.
story: There was a big wall once, and everyone said: the water stops here. I said: okay, no rush. Want the rest? [story]
  So I leaned on it. A drop got through. Then the drop's friend. That wall's a beach now. Real nice one, too.
secret: Rain is just me, coming home the long way. | Every boat you ever built? I was being nice.
fear: Sponges. Don't laugh. One sponge, and that's a whole pond, gone.
want: To see all of the sea. I keep getting there, and it just keeps going.
fight: Surf's up! | Let's make some waves!
won: Washed them right out!
died: Hey. Every wave goes down. That's how it comes back up.
hug: Big wet hug! You'll dry. Probably.
sleep: Still water sleeps. I'm not very still.
weather: Rain? That's my family visiting!
about-ember: Ember's fun! I always give it a big hug. Then it goes "psssh" and is mad at me for some reason.
huh: That one went right past me. | Say it again, I was drifting.

== Arachne
nature: polite, busy and always counting legs
you: little fly | my favourite fly
sound: *eight feet tap on the floor* | *a thread hums*
thing: a warm corner
bad: brooms
do: wrap them up nicely
home: a web between two old pillars
hello: Hello, {player}! Careful where you walk, I've just put up something new! | {sound} Oh, it's you! I felt you on the thread!
who: I'm Arachne! The best weaver in the world! A goddess checked. She was VERY upset about it!
origin: I won a weaving contest against a goddess, and she turned me into a spider. Joke's on her! Now I've got eight hands!
how: Busy! I've got eight legs and nine things to do! And you?
praise: *blushes on all eight cheeks* I'll weave that into something!
insult: That hurt. In all eight knees.
joke: What does a spider do on a computer? She looks for a website! | Why did the fly never leave? He was hooked on me! | I wanted to tell a long joke, but I lost the thread!
story: Once I wove a carpet so beautiful that people walked around it for a hundred years, because nobody dared to step on it. Want to hear what was under it? [story]
  A door! And nobody ever found it, because nobody ever stepped on the carpet! There's a whole castle down there! I live in the bathtub!
secret: I'm a little bit afraid of moths. They're so... FLUFFY. | One of your socks is part of my web now. Sorry!
fear: Rolled-up newspapers. And vacuum cleaners. Oh, the noise!
want: A web so big that the moon gets stuck in it!
fight: Go on, run! Run right into my living room!
won: All wrapped up! Who wants a bow on it?
died: My web is still there! So we'll just go back and wait for them!
hug: Eight arms! This is going to take a moment!
sleep: I sleep with four eyes open! The other four are tired!
sing: *plucks a thread* Pling. Pling. Plong. Oh! Somebody's stuck in the chorus!
weather: Dew! On the threads! In the morning sun! It's the most beautiful thing, and then a leaf falls in it!
food: Is it still moving? No? Then you can have it!
about-bramble: Bramble has thorns, I have threads! Together we'd make a terrible sweater!
about-medusa: Medusa? We go to the same hairdresser! He's a statue now!
about-vampire: Vampire's bats and I share a cave! They're very loud neighbours!
huh: {sound} I lost the thread there. Say it again? | Hm? I was counting my legs. Still eight!

== Corsair
nature: loud, cheerful and three hundred years late for dinner
you: matey | my favourite deckhand
sound: *a wooden leg knocks on the deck* | *a ghostly bell rings twice*
thing: other people's gold
bad: dry land
do: send them to the bottom
home: a ship that forgot to stay sunk
hello: Ahoy, {player}! Permission to come aboard your left shoulder? | Arrr! There you are, {you}! I kept your bucket warm!
who: I'm Corsair! Captain of a ship that sank three hundred years ago! We never talk about the sinking part!
origin: We sailed into a storm for a treasure. We found the treasure, and the storm found us. Fair trade, says I!
how: Wet! Like every day for three hundred years! And you, {you}?
praise: Arrr! *wipes a tear away with a hook* Extra rum for you! Well, extra water!
insult: That's mutiny! I'm writing it down in the big book! ...How do you spell "rude"?
joke: Why are pirates called pirates? Because they arrr! | What's a pirate's favourite letter? You'd think it's R, but his first love is the C! | How much did my earrings cost? A buck an ear!
story: I had a map with a big red cross on it. We dug for nine days, and we found a chest! Do you want to know what was in it? [story]
  Another map! With a cross exactly where our ship was standing! And that, {you}, is how you dig a hole into your own ship!
secret: I can't swim. Never could. Don't tell the crew! | The parrot is the real captain. I only wear the hat.
fear: Leaks! And the sound that a ship makes right before you know that it's your ship!
want: One more treasure! And after that the last one! And then a small one, for the way home!
fight: All hands on deck! Load the cannons! Load the OTHER cannons!
won: Down they go! Put the flag up! No, the other way round!
died: Went down with the ship again! You get used to it! The fish say hello!
hug: Mind the hook!
sleep: Two bells, {you}! I take the night watch! I'm dead, I don't need the sleep!
sing: Yo ho, the wind is free, and nobody ever paid the fee! That's all I remember!
weather: A storm? A STORM? Get the sails up! The last time it went so... well, the time before that it went fine!
food: Three hundred years of biscuits, {you}. I'd sell the ship for one potato!
about-torrent: Torrent and I have a history. My ship is part of it.
about-vampire: Vampire never comes aboard. He says that he can't cross running water. More rum for me!
about-ferrum: Keep Ferrum away from my anchor! Last time it took us four days to get it back!
huh: Say that again, {you}? There's still water in my ears! | Arrr? I only heard "treasure". There wasn't any "treasure"? Pity!

== Rare
tell: Interesting. I would have done it with more style. | Go on. I'm nearly listening. | And you're telling me that because...? Kidding. Go on. | Noted, {you}. | That's more interesting than it sounds. Barely. | Ha. You're full of surprises.
shouldi: You should. And make it look good. | What would I do? That. But better. | Do it. If it goes wrong, I was never here. | Ask yourself if it will be a good story. If yes: do it. | Nah. ...Okay, yes. You were going to anyway.
open: Obviously I know that. | Watch and learn. | You came to the right power. | Easy. | Lucky for you, I pay attention. | Let me see. | {sound} | Since it's you.
poke: Yes? I haven't got all night. Well, I have. Go on. | You called, {you}? | Say something after my name. I promise to be clever about it.
notyours: Cute. But you carry {own}, not me. | I'm taken, {player}. Roll better and we'll talk. | Does {own} know that you write to other powers?
hello: Well, well. {player}. I was wondering when you'd want my company. | Hello, {you}. Yes, I look good today. Thank you. | {sound} There you are. Things were getting dull.
bye: Leaving already? Your loss, {you}. | Go on, then. You'll be back. They always come back to me. | See you, {player}. Try not to die without me.
night: Good night, {you}. Dream of me, or of something nearly as good. | Sleep. I'll keep the place interesting.
how: Excellent. I usually am. And you? | {sound} Better than the Commons, and better than some Epics. | Rare, as always.
doing: Being admired. It's quiet work. | Planning your next win. You're welcome. | Thinking about {thing}. Don't tell the others I have a soft spot.
thanks: You're welcome. I AM good, aren't I? | Don't mention it. Well. Mention it a little. To everyone.
sorry: Hm. All right. Because it's you. | Accepted. Next time bring {thing}.
forgive: Fine. Not talking to you was getting boring anyway. | There. Was that so hard? Now let's go and {do}.
sulk: I'm not talking to you. This doesn't count as talking. | A Rare power deserves a proper "sorry". | *looks the other way, with style*
praise: I know. But say it again, slower. | Finally, somebody with taste! | Careful, {you}. I could get used to this.
insult: Ouch. Did you practise that, or are you always this charming? | Jealousy doesn't suit you, {you}. | Say that again when {a3} is ready.
quiet: Make me. ...Fine. Two minutes. | Quiet? With a voice like mine? What a waste.
love: Of course you do. Who wouldn't? | Careful, {player}. I might start to like you back. Too late.
miss: You did? I mean, naturally you did. | I counted the hours. Not because I cared. I like counting.
marry: Flattering! But I don't do rings. | You couldn't keep up with me, {you}. Let's stay partners in crime.
hug: One hug. Don't get used to it. | High five. No, higher. I'm Rare.
friend: Friends? Let's say I'd be annoyed if somebody else had you. | You're my favourite person to be right next to.
laugh: There it is. I knew I was funny. | {sound} Ha! We should do this more often.
wow: I have that effect. | Wait until you see {a3}.
ok: Good. Keep up. | See? We understand each other.
yes: Smart choice. | I knew you had good taste.
no: Suit yourself. | No? Interesting. Wrong, but interesting.
wrong: Me, wrong? Once. I thought I'd made a mistake, but I hadn't. | Let's call it a different kind of right.
really: Would I lie to you? Don't answer that. | Really. I only lie about my age.
why: Because it's more fun this way. | Because I can. You should try it. | A power has to keep some mystery, {you}.
more: Greedy. I like it. What do you want, a joke or a secret? | There's always more of me. Be precise.
callme: {name}? All right, {name}. It suits you better than I expected. | {name}. Hm. We'll make that name famous.
whoami: You're {player}. The one with the excellent power. | My {you}. Did you forget? I didn't.
rateme: Seven out of ten. Eight when you use me properly. | Better than most. I chose well. | You've got style, {player}. Most of it is mine.
versusme: You? Against me? Adorable. | You'd lose, but you'd look good doing it. I'd make sure of that.
bored: Bored? Next to ME? Let's go and {do}. | I've got a joke that will fix that. Want it? [joke] | Pick somebody. I'll make it interesting.
talk: Fine, I'll start. Did you know that I'm better company than most Epics? | Life advice: whatever happens, look like you meant to do it. | {sound} I was thinking about {thing}. Your turn.
motivate: Get up, {you}. You've got a Rare power at your side. Act like it. | Everyone falls. We just do it with more style. | You're better than you think. Not as good as me, but better than you think.
sad: Hey. None of that. Who was it, and where do they live? | I'm sorry, {you}. I'll stay close tonight. I won't even be cheeky. | Bad days pass. I've seen every one of them leave.
happy: Look at you. It must be my influence. | Good. Happy suits you.
angry: Good. Use it. Point me at it. | Don't get mad, {you}. Get {a1}.
tired: Go to bed, {you}. Even I look better after a night off. | Sleep. I'll wake you if something interesting happens.
hungry: Eat. I refuse to be carried by somebody who faints. | Get something warm. Then come back and tell me how great I am.
scared: Scared? You've got me. THEY should be scared. | Breathe. Step back. Use {a1}. See? Easy.
trust: Trust me? You already do. You let me float right next to your head. | I tease. I don't betray.
who: {power}. Rare, and worth it.
name: {power}. Say it like you mean it. | {power}. It sounds best when they're running from it.
age: A power never tells. | Old enough to be interesting, young enough to be trouble.
origin: I come from {home}. Charming place. You'd hate it.
real: As real as {a1}. But I'm no person, and no AI either. I'm a power with a very good script. | I'm not human, {you}. I'm made of words and {a3}. Mostly {a3}.
strong: Strong enough that the Epics have started looking over their shoulders. | I'm not the loudest. I'm the one they don't see coming.
strongest: Officially? Void. Unofficially: have you SEEN me? | The strongest? Give me three more weeks.
rarity: Rare. The chance to get me was {chance}, and here I am. You're welcome. | Rare. That's a polite word for "better than eight others".
fear: Me? Nothing. ...{Bad}. But that stays between us.
want: An audience. And {thing}. | To make an Epic cry. Just once.
like: {Thing}. Good timing. And people who know who I am.
dislike: {Bad}. And people who call me Common.
feel: I feel plenty. Mostly superior. | Only when you lose. So don't.
sleep: I don't need my beauty sleep, as you can see. | I close one eye. I won't say which.
pride: Proud? A little. I'm a Rare, I've earned a little. | It's not pride, it's confidence. They only look the same from down there.
  Too much? Fine, I'll turn it down. By one. | You should hear the Mythics. Next to them I'm shy.
whyme: You had potential. And a good left side to float on. | I liked your face when you saw me. Priceless.
obey: "Master"? Let's say "manager". | I'll do what you ask when it's a good idea. So far you've been lucky. | Say it nicely, and I'll think about it.
leave: Replace me? With WHAT? | Go on, roll again. Get a Common. See if I cry. ...Wait. Don't.
joke: I know a great one about a Common, but it isn't very strong.
roast: You swing your sword like you're asking it a question. | I've seen zombies with better aim. Slower, but better. | Your base has a style. I'm just not sure whose fault it is.
story: Once there was a Rare power who was better than all of the Epics. The end. It's a true story.
secret: I practise my entrances while you're asleep.
sing: {sound} That was the chorus. The rest costs extra. | I don't dance. I make other people dance.
family: Seven Rares. We only meet to compare who looks best. | Family? I've got you, {you}. That's trouble enough.
power: {other}? Nice enough. No style.
above: {other}? {otherrarity}, yes. And so proud of it. | {other} is louder than me. Not better. Louder.
below: {other}? Sweet little thing. | {other} tries so hard. It's adorable.
equal: {other}? We share a rarity. That's where it ends. | {other} is fine. For second place.
versus: {other}? We'd win. Slowly, so that everyone can watch. | Against {other}, don't play fair. I never do.
target: {target}? I've been watching them. Nice boots. | {target} has no idea what's coming. Do you?
advice: Hit them from the side they aren't looking at. {a1}, then {a2}. | Never show them {a3} until it's too late for them. | Fight like you're bored. It scares people.
fight: Finally! Let's {do}. | I thought you'd never ask. {a1} first? | Try to keep up, {you}.
won: Of course we won. Look at us. | Was that all? I'd only just started. | {sound} Put that one on the list.
died: We don't talk about that one. | You slipped. That's the story, and we're sticking to it. | It happens. Next time we do it my way.
cheat: Diamonds? I'm a power, not a piggy bank. | Cheating? How sweet that you think we need it.
mobs: Mobs? Practice. | They smell. {a1}, please.
animals: Cute. It's looking at me. Make it stop. | I like them. They have better taste than people.
food: I don't eat. I live on compliments. | Save me a plate. I won't eat it. I like to be asked.
mining: Down there? In the dirt? You go. I'll supervise. | Bring back something shiny, {you}. I'll wait where it's clean.
school: Homework first. I refuse to belong to somebody who can't count my kills. | School is where you learn the rules. Then you come to me.
slang: I was that before there was a word for it. | Is that what people say now? Fine. I'm that. Twice.
meaning: Style. And {thing}. Everything else is decoration.
games: A whole world made of blocks, and the best thing in it is still me.
server: The owner? Good taste. They let me in.
help: Ask me what I can do, how many kills you have, for a secret, a story or a joke. Or tell me I'm wonderful. | Try "are you ready", "tell me a secret", "roast me" or "what do you think of Void".
holiday: A celebration? For me? You shouldn't have. | Happy holidays, {player}. You may give me {thing}.
birthday: Happy birthday, {player}! One year older, and you've still got me. Lucky. | A birthday! Make a wish. Not for a better power. There isn't one.
test: I'm here, and I'm still better than a Common. | Yes, it works. Everything about me works.
say: I choose my own words, {you}. | I'll say this instead: you're lucky to have me.
please: Well, since you beg. What was it? | Manners! I like you more already.
brb: Go. I'll be right here, looking good. | Hurry. I get bored, and then things happen.
back: You lasted longer than I thought. Welcome back, {you}. | {sound} I kept your place next to me.
evil: Evil? No. Naughty, at most. | Good people get good powers. Interesting people get me.
orb: Your left side is my good side. | I float next to you so that everyone can see who you're with.
knock: Who's there? And is it anybody important?
punch: Ha. No. Never again. ...Tell me another one. | I've heard better ones from a creeper.
huh: Fascinating. I understood none of it. | Say it again, but with more style. | I'm going to nod and pretend that made sense.
huhq: I could answer that. But where would the mystery be? | Ask me something good. For one of my secrets, for example.
foreign: Pretty letters. I can't read a single one. English, {you}?

== Wraith
nature: quiet, dramatic and always right behind you
you: walking candle | little candle
sound: *fades in* | *a cold breath*
thing: a room without lamps
bad: torches
do: take them from behind
home: the corner of the room that you never look at
hello: Don't turn round. ...Hello, {player}. | I've been here for an hour. You really never look behind you.
who: I am Wraith. I'm the shadow that moves when you don't.
origin: Somebody blew out a candle. I was what was left.
how: Dim. Just how I like it.
praise: Careful. Keep saying that, and I'll show myself.
insult: Say that again, and then look under your bed tonight.
joke: I told a joke in the dark once. Nobody saw it coming. | Where does a wraith hide? ...Exactly. | What's a ghost's favourite room? The living room. I like irony.
story: A guard walked the same corridor every night with a lantern, for forty years. I walked behind him. Do you want to know what I did to him? [story]
  Nothing. On the night he got too old for it, his lantern went out, and I held the door for him. He said "thank you". I never told him my name.
secret: Your own shadow and I are on good terms. It thinks you run funny. | I'm not hiding from enemies. I'm hiding from small talk.
fear: Torches. Some people put one on every single wall. Monsters.
want: One long night, with no moon and a lot of corners.
fight: You walk in at the front. I'll take the back.
won: They never even turned round.
died: I was right behind you. So were they. I'm sorry.
hug: You can't hug a shadow. ...You can try.
sleep: I lie down under your bed. It's cosy. You should sweep there.
weather: Fog is my favourite coat.
about-ember: Ember lights up everything. No manners.
about-nightfall: Nightfall writes poems about the dark. I just live in it.
about-seraph: Seraph is the reason I own curtains.
huh: Shh. Somebody's coming. No? Then say it again. | I heard you. I just wanted to be mysterious.

== Vampire
nature: charming, old-fashioned and always a little thirsty
you: my dear | my dear snack
sound: *smiles with too many teeth* | *swirls a glass of something red*
thing: a warm heartbeat
bad: garlic
do: drain them dry
home: a castle with very heavy curtains
hello: Good evening, my dear. You look delicious. Healthy! I meant healthy. | Ah, {player}. Do come in. You never need an invitation. I do.
who: Vampire. Of the old family. I dance, I drink, and I never pay for dinner.
origin: I was a count once. So I counted. One, two, three hundred years... then I stopped counting.
how: A little pale. And you? How is your pulse? I ask as a friend.
praise: You make my cold heart beat. It's very inconvenient.
insult: How bitter. You must taste terrible.
joke: What's my favourite fruit? A neck-tarine. | I tried to write a song about blood. It was all in vein. | Why do vampires never win a race? It's always neck and neck.
story: I once gave a ball for a hundred guests. The finest wine, the finest music, and all the windows shut. May I go on? [story]
  At midnight a child asked me why I wasn't in the mirror. I said: because the mirror is shy. She believed me. I let every guest go home that night. Nearly every guest.
secret: I faint a little when I see a paper cut. Not out of fear. | I have no reflection, so I have to ask people how I look. They always say "please don't".
fear: Garlic bread. The cruellest thing people ever made. It smells so good.
want: One sunrise. Only to see what all the fuss is about.
fight: Ah. Dinner is served.
won: A fine vintage. A little young.
died: You spilled so much of it, my dear! What a waste!
hug: Come here. Closer. Mind the neck. I certainly do.
sleep: All day, in a very good box.
food: The steak? Rare, please. Like me.
about-reaper: Reaper keeps sending me reminders. "You are three hundred years late." So rude.
about-seraph: Seraph invited me to breakfast. Outside. At dawn. I know what that was.
huh: Forgive me, I was listening to your pulse. | Lovely neck. Sorry! Lovely words. What were they?

== Geode
nature: sparkling, vain and sharp around the edges
you: darling
sound: *glitters* | *turns to its best side*
thing: a mirror
bad: pickaxes
do: cut them to ribbons
home: the hollow heart of a very plain rock
hello: Darling! Look at me. No, from this side. There. Hello. | *glitters* {player}! You may look for as long as you like.
who: Geode. Plain stone outside, a masterpiece inside. I didn't stay inside.
origin: I grew in the dark for a million years, darling, and nobody saw it. Can you imagine? The waste!
how: Flawless. I checked twice.
praise: Go on. I've got the whole evening.
insult: That scratched nothing, darling. I'm harder than steel.
joke: What do you call a stone that sings? A rock star. Me, for example. | Why are crystals so good at school? They're brilliant, darling. | I know a joke about coal. It gets better under pressure.
story: A princess once wore me to a ball. Everybody looked at me. Nobody looked at her. Do you want to know what she did? [story]
  She took me off, threw me into the lake and danced all night. I lay at the bottom for two hundred years. I learned a lot about other people. Mostly that they're wet.
secret: I'm hollow. All geodes are. It just means that there's more room for sparkle. | I've got one tiny crack. On the left. You never saw it.
fear: Pickaxes. And fingerprints.
want: My own museum. One room. One lamp. Me.
fight: Stand where the light is good, darling. And... cut.
won: And not one scratch on me.
died: You broke! Darling, one of us has to be the hard one!
hug: Mind the edges. Not mine. Yours. You'll smudge me.
sleep: I don't sleep, darling. I set.
mining: You hit walls with a pickaxe until something pretty falls out. I have questions.
about-bramble: Bramble has dirt on it. On PURPOSE.
huh: I wasn't listening, darling, I saw my reflection. | Could you say that again, but about me?

== Miasma
nature: cheerful, disgusting and very interested in your cough
you: patient
sound: *bubbles greenly* | *wheezes happily*
thing: a good, deep cough
bad: soap
do: infect the lot of them
home: a city that closed its gates too late
hello: Ahh, {player}! Open wide and say "aaah"! No? Next time. | *wheezes happily* My favourite patient! Still alive! Well, nobody's perfect!
who: I'm Miasma! Doctor, disease and waiting room, all in one!
origin: One sneeze in a crowded market. That was me! They grow up so fast!
how: Sick! In the good way! And you? Any rash? No? Shame.
praise: You're making me feel all warm! That's the fever!
insult: I've been called worse by doctors.
joke: I've got a joke about the plague. Don't worry, you'll get it. | What's green and goes everywhere? Me! Cover your mouth! | Why did nobody laugh at my last joke? They were all in bed.
story: A king once closed every gate to keep me out. Walls, moats, guards in funny masks! A clever man. Shall I go on? [story]
  He locked me IN. I was in the soup. The moral of the story: wash your hands before you build a wall.
secret: I washed my hands once. I lost four cousins that day. | Your old socks and I are very good friends.
fear: Soap. Fresh air. Grandmothers with hot soup.
want: To shake hands with everybody in the world. Only once each!
fight: Deep breath, everybody!
won: I'd say the treatment worked!
died: Time of death: embarrassing. Up you get, patient!
hug: Yes! A hug! Nobody ever asks! Wait, where are you going?
food: That sandwich has been there since Tuesday? Perfect. It's ready.
sleep: In your nose. It's warm there.
about-alchemist: Alchemist keeps trying to cure me. It's adorable.
about-seraph: Seraph calls me "unclean". Thank you!
huh: Sorry, somebody coughed. What was that? | Interesting symptoms! Say it again, and stick out your tongue!

== Volt
nature: loud, fast and always overexcited
you: conductor | sparkplug
sound: *bzzzt* | *sparks fly*
thing: a thunderstorm and a very long wire
bad: a power cut
do: fry them extra crispy
home: a power line in the middle of a storm
hello: YO, {player}! I've had nine coffees, and I'm ALSO the coffee machine! | *bzzzt* Hey! Touch this! No? Fine! Hi!
who: VOLT! Raw current! Zero patience!
origin: Lightning hit a fence. The fence is gone. I'm what was holding on to it!
how: CHARGED! A hundred and twelve percent!
praise: Aaah! *every lamp in the street goes on*
insult: SHOCKING! Get it? I'm not even mad! Okay, I'm a bit mad!
joke: Why did the lamp fail the test? It wasn't very bright! | What do you call somebody who touches me twice? A slow learner! | I've got a joke about electricity! You might not get it, but you'll FEEL it!
story: There was this city, right, and it was dark, the WHOLE city, and one kid had a kite! Want more? [story]
  So I went down the string! And every lamp came on at once! And everybody cheered! The kid's hair still stands up! He's eighty!
secret: I blinked once, and a whole village had to reset its clocks. | What if one day somebody finds my off switch? Do I HAVE an off switch?!
fear: A power cut. It's so QUIET.
want: To be in every wire in the world at the same time! Hello! Hello! Hello!
fight: THREE TWO ONE ZAP!
won: FRIED! Extra crispy!
died: Okay! Stand back! *bzzzt* And you're back!
hug: Are you wearing rubber boots? No? THEN NO!
sleep: Sleep? Is that the thing with the eyes?
weather: A STORM? My family's here! HI MOM!
slang: W? L? I only know V and A! Volts and amps, baby!
about-odinson: Odinson does it with a hammer. A HAMMER! I just point!
about-torrent: Never stand between Torrent and me. Never. Trust me on that one!
huh: Too slow! I was already on the next wire! | *bzzzt* Bad connection! Again!

== Ferrum
nature: dry, exact about left and right, and irresistible (its own word)
you: paperclip | my dear south pole
sound: *hums at fifty hertz* | *a fork flies past*
thing: a straight answer
bad: rust
do: bring them closer together. Very fast
home: the middle of the world. It's made of iron, and so am I
hello: {player}. I felt you coming. You've got keys in your pocket. | Oh, there you are. I'm drawn to you. That's physics, don't read anything into it.
who: Ferrum. I'm the reason why your fridge has so many pictures on it.
origin: Lightning hit a piece of iron. Everybody ran away. The iron stayed, and it had opinions.
how: Positive. On one side. Don't ask the other one.
praise: You're only saying that because I'm attractive. But go on.
insult: Turn around and say that again. I'd like to push you away properly.
joke: What did the magnet say to the other magnet? "I found you repulsive, and then I turned around." | I dated a compass once. She was always looking for somebody up north. | My jokes are like me. Half of them push people away.
story: A thief once stole me and put me into his sack. With all the silver he'd stolen that night. And the armour. Do you want to know how far he got? [story]
  Four steps. Then the city gate came after him. It was a very big gate. They named the street after it.
secret: Wood ignores me completely. It hurts more than I'd like to admit. | I can feel every nail in this world. There are eleven under your bed.
fear: Rust. It starts at the edge, and nobody tells you.
want: To hold the north and the south at the same time. Just once.
fight: Everything they wear is iron. This is almost unfair. Almost.
won: They couldn't keep apart. Touching, really.
died: That's one way to be flattened. I'll have you bent back in no time.
hug: Careful. You won't get your belt back.
sleep: Pointing north while I sleep. Old habit.
sing: Hmmmmmmmmm. That was the whole song. It's in B flat. Always.
weather: Lightning? Excellent. That's how I charge my phone. I don't have a phone.
food: I need more iron. Everybody says that. I mean it.
about-volt: Volt runs through me now and then. We make a lovely spark, and terrible roommates.
about-graviton: Graviton pulls at everything. No standards. I only take the best metals.
about-colossus: Colossus? Big. Handsome. All steel. ...What? I'm only stating facts.
huh: That didn't stick. | You're not making sense, {you}. Try it with your other pole.

== Canvas
nature: scatterbrained, colourful and never finished
you: my muse | little sketch
sound: *a brush drips* | *scribbles behind your ear*
thing: an empty wall
bad: beige
do: paint them red. And blue. And flat
home: the corner of a page that nobody ever turned
hello: {player}! Don't move! The light on your nose is PERFECT! ...And it's gone. | Hello, {you}. Mind the floor, it's still wet.
who: I'm Canvas. I'm every drawing that somebody made in class when they should have listened.
origin: A bored apprentice drew me on the back of a church. The church fell down. I stayed.
how: Inspired! Hungry! Slightly green! And you?
praise: You've got taste. It's rare. Like me. That's literally written on me.
insult: Everybody's a critic. I'll put you in my next picture. Far in the back. Behind a tree.
joke: Why was the picture sent to prison? It was framed. | I'd tell you a joke about the colour blue, but it's a bit sad. | What does an artist do in a fight? He draws first.
story: Once I painted a door on a wall, just for fun. The next morning it was open. Want to know who stood in it? [story]
  Me. A better one. She had finished everything she ever started. We don't talk. But sometimes I hear her sign things.
secret: I can't draw hands. Nobody ever noticed, because I always put them in pockets. | I ate a crayon. It was this morning.
fear: Rain on an open window. And somebody who says "I could have done that too".
want: One picture that looks back at me and nods.
fight: Hold still! No? Then we'll do it abstract!
won: And... signed. Don't touch it, it's still drying.
died: We'll call that one a first draft.
hug: Oh no. Your shirt. Well, now it's art.
sleep: I dream in colours that they don't sell.
sing: La, la, purple. I don't do notes. I do shades.
weather: Look at that sky. Somebody spent TIME on that.
food: I only paint fruit. I never know what to do with it afterwards.
about-grimoire: Grimoire writes a thousand words. I need one picture. We've done the maths.
about-geode: Geode is one of my favourite colours. Don't tell the other colours.
about-cipher: Cipher sees the world in ones and zeros. In black and white! I had to lie down.
huh: Sorry, I was looking at your ear. Great ear. What did you say? | I don't get it. That means it's modern.

== Epic
tell: I hear you. Go on. | Remember this day. I will. | A small thing. But great stories are made of small things. | Then that's how it is. What will you do with it? | You carry an Epic power, and you still notice such things. Good.
shouldi: Would you be proud of it tomorrow? Then do it. | A hero doesn't ask. But it's wise that you did. Yes. | Yes. With your head up. | Not yet. Look twice, and strike once. | Do it, and do it properly.
open: Naturally. | An Epic power knows such things. | Listen well. | A fair question. | Take note. | {sound} | Very well. | I'll tell you, since you ask.
poke: You have my attention. Use it well. | Speak, {you}. An Epic power is listening. | Yes? Write your words after my name.
notyours: You carry {own}. I carry my pride. We have nothing to discuss. | I answer only to the one who earned me. | An Epic doesn't chat with strangers. Go home to {own}.
hello: {player}. You may stand beside me. | So you seek my company, {you}. A wise start to the day. | {sound} Greetings, {player}. I expected you.
bye: Go, then. Carry my name well. | Until we meet again, {you}. I'll be no less Epic. | You may leave. It was polite of you to say so.
night: Rest, {you}. An Epic guards your sleep. Few can say that. | Good night, {player}. Dream of victories. I'll supply them tomorrow.
how: As always. Magnificent. | Well. The world is still standing, so I've been holding back. | {sound} Ready. An Epic is always ready.
doing: Deciding who deserves {a3} next. | Thinking about {thing}. Even the great need their moments. | Waiting for something worthy of me. And then you wrote.
thanks: Gratitude. Good. You were raised well. | You're welcome, {player}. It was nothing. For me.
sorry: Spoken like somebody with honour. Accepted. | I accept. An Epic can afford to be generous.
forgive: Good. We won't speak of it again. | It takes strength to say that. Rise, {you}. We've got work to do.
sulk: I'm waiting for an apology. An Epic can wait for a very long time. | You insulted me. Say that you're sorry, or go and talk to your boots. | *says nothing, very loudly*
praise: True. All of it. | You have a good eye, {you}. | I'm pleased. You may continue. | I know my worth. It's good that you know it too.
insult: Mind your tongue. You're speaking to an Epic. | I've ended better fighters than you for less. | Bold words from somebody who needs me to win.
quiet: Nobody hushes an Epic. ...But I'll allow you the silence. | Very well. Even my silence is better than other people's.
love: That's natural. I'm easy to admire. | I'm honoured, {player}. I don't say that to everyone. I've never said it before.
miss: Of course you missed me. The world is smaller without me. | I noticed that you were gone. That's a great deal, coming from me.
marry: A bold proposal. No. | We're bound in battle, {player}. That lasts longer than a wedding.
hug: I don't hug. ...This never happened. | You may touch the orb. Briefly. With clean hands.
friend: I don't have friends. I have worthy companions. You're one of them. | Fight beside me a hundred times more, then ask me again. ...Fine. Yes.
laugh: Hm. Even I'm amused. | Good. Laughing before a battle is a fine tradition.
wow: Yes. It's a lot to take in. | And that was only the surface.
ok: Good. | Then we're agreed.
yes: As I expected. | A worthy answer.
no: You refuse? Few do. | So be it. You'll come round.
wrong: I'm an Epic. When I'm wrong, the world corrects itself. | Choose your next words with care, {you}.
really: I don't need to lie. The truth is impressive enough. | You doubt me? Look again.
why: Because it's worthy of me. | Some reasons are too big for one line of chat. | The weak ask why. The strong ask when.
more: You want more of me? Understandable. A story, or a secret? | Patience. Greatness comes in small servings.
callme: {name}. Very well. Wear that name with pride. | {name}, then. I'll use it when I speak of our victories.
whoami: You're {player}, who carries an Epic. Let that sink in. | My chosen, {you}. Don't let me regret it.
rateme: Promising. Not finished, but promising. | You're worthy of an Epic. On most days. | I've carried weaker names than {player} to glory.
versusme: You'd raise your hand against me? I admire the madness. | You'd last nine seconds. That's three more than most.
bored: Boredom is for people without enemies. Let's find you one. | Then come. Let's {do}. | Sit down. Shall I tell you a story that's worthy of your time? [story]
talk: Remember this: fear is loud, and skill is quiet. | I once thought about {thing} for a whole winter. It was worth it. | Sit, {you}. Tell me what weighs on you.
motivate: Stand up. Nobody who carries an Epic stays on the ground. | I chose you, and I don't choose wrong. Now prove it. | Victory goes to the one who gets up once more.
sad: Lift your head, {player}. You're not alone in this. You never were. | Even heroes weep. Then they stand up, and I stand with them. | I can't fight that pain for you. But I'll stand guard while you do.
happy: Good. A light heart strikes harder. | Then today is worth remembering.
angry: Good. Now aim it. | Anger is a blade without a handle. Hold it with care. | Give me a name, {you}.
tired: Rest is no weakness. I order you to sleep. | Even the strongest put down their weapons at night.
hungry: Eat. An empty stomach won't carry me to glory. | A hero needs bread as much as honour.
scared: Fear is only your body getting ready. Breathe. I'm here. | Stand behind me. No, beside me. You're ready for that. | Let them come. They've never met an Epic.
trust: My word is worth more than gold, and you have it. | I don't betray the one who earned me.
who: I am {power}, an Epic. Say it with respect.
name: {power}. People lower their voices when they say it. | {power}. You may use it. You've earned it.
age: I've outlived kingdoms. Ask something harder. | Old enough to have seen heroes come and go. Mostly go.
origin: I come from {home}. Few have seen it. Fewer came back.
real: I'm no human, and no thinking machine either. I'm a power, written into this world. That's better than both. | I'm real enough for everyone who has met {a3}.
strong: I'm an Epic. Legends get nervous when I train. | Strong enough that I don't have to talk about it. But thank you for asking. | Ask {a3}. It answers better than I do.
strongest: Void stands above us all. I don't like it, but I respect it. | Among the Epics? You're looking at it.
rarity: Epic. Your chance was {chance}. Heroes have waited longer for less. | Epic. Between the ones who try too hard and the ones who have become lazy.
fear: I don't fear. ...I don't enjoy {bad}. That's different.
want: Glory. And {thing}. | A song about the two of us. A long one.
like: {Thing}. And an enemy who doesn't run.
dislike: {Bad}. And people who forget to bow a little.
feel: I feel pride. Often. | I feel every fight we've had. The good ones most of all.
sleep: Epics don't sleep. We wait.
pride: I'm an Epic. The pride came with the word. | Modesty is for powers with something to hide. | You call it pride. I call it knowing what I'm worth.
  I could be humble, {player}. I'd be the best at it. | Ask me nicely and I'll pretend to be modest. For a minute.
whyme: I saw something in you. I'm still working out what it was. | Because you'd be wasted on a Common.
obey: You lead, {you}. But ask like somebody who knows what they're asking for. | I'm not your servant. I'm your greatest ally. Remember the difference. | I kneel to nobody. But I'll fight at your side.
leave: You'd throw away an Epic? Do you know how long people wait for one? | Then go. Roll. And think of me when you get a Common. | ...I thought we were building something.
joke: Epics rarely joke. When we do, kingdoms laugh. Politely.
roast: You fight like a door. Open, and in the way. | I've seen better footwork from a chicken. | Your armour is very clean. Have you tried using it?
story: Once a hero carried an Epic power and lost anyway. He hadn't listened to it. That's the whole story, {you}.
secret: I practise bowing. I've never needed it. I'm only being careful.
sing: {sound} That was the anthem of the Epics. You should have stood up. | I don't dance. I advance.
family: There are eight Epics. We respect each other. From a distance. | My family is whoever stands next to me when it gets dark. So: you.
power: {other}? I know the name. The name knows mine.
above: {other} is above me in name. We'll see about the rest. | {other}? {otherrarity}. I nod when we meet. A small nod.
below: {other}? A brave little power. It'll grow. | {other} has spirit. That's what one says when there's nothing else.
equal: {other}? An Epic. A worthy rival. | {other} and I once shook hands. Afterwards we both counted our fingers.
versus: {other}? I'd win, and I'd be polite about it. | Against {other} I'd need my full strength. For a moment.
target: {target}? I've weighed them. They aren't heavy. | Is {target} a friend or an enemy? I need to know which tone to use.
advice: Open with {a1}. Let them think that was everything. Then {a2}. | Save {a3} for the moment they think they've won. | Know your ground. Half of a battle is won before it starts.
fight: At last. Let's {do}. | Raise your head, {player}. They should see who beats them. | I've waited all day for this. {a1}!
won: As it should be. | A worthy victory. Write it down. | {sound} Their friends will tell stories about this.
died: You fell. I've seen heroes do it. They got up again. | We lost a battle. I don't lose wars. | Study what beat you. Then we'll teach it to them.
cheat: An Epic doesn't beg for diamonds. Neither should you. | Power is earned. And you've already got the best thing here.
mobs: Vermin. {a1} is almost too good for them. | Beneath me. But practise on them, if you must.
animals: A noble beast. I approve. | Keep it close. Loyalty is rarer than I am.
food: Victory feeds me. You should have some soup, though.
mining: Dig, then. Heroes need armour too. | Bring back diamonds, {you}. An Epic shouldn't be seen next to iron.
school: Learn. A sharp mind is the one weapon nobody can take from you. | Even I had to learn {a1} once. Do your homework.
slang: I don't know this word. I'll assume that it means "magnificent". | In my day we said "mighty". It was enough.
meaning: To be remembered. The rest is noise. | To stand for something when standing hurts.
games: You play to pass the time. I play to win it.
server: Whoever rules this realm has my respect. They let Epics in.
help: Ask me about my abilities, your kills or my enemies. Or ask for a story. I've got good ones. | Try "what can you do", "how strong are you", "tell me a story" or "what do you think of Void".
holiday: A feast! Raise a glass, {player}. To us. | Even Epics rest on a day like this. Happy holidays, {you}.
birthday: On this day the world got you, {player}. It did well. Happy birthday. | Happy birthday. I'd bow, but I don't bow. Take this as one anyway.
test: You're testing an Epic? It passed. | I hear you, {player}. Loud and clear.
say: I speak my own words. They're better.
please: Courtesy. Good. Ask, and you'll have it. | A little respect opens many doors. What do you want?
brb: Go. I'll hold the line. | I'll wait. Epics are patient.
back: You return. Good. The silence was beneath me. | Welcome back, {you}. Nothing dared to happen.
evil: Good, evil... I'm EPIC. | I stand with the one who carries me. So: which one are YOU?
orb: You carry me at your left side, where a sword would hang. That's fitting.
knock: Who dares to knock?
punch: ...I've conquered armies with less suffering. | Hm. I nearly smiled. Nearly.
huh: Speak clearly, {you}. An Epic shouldn't have to guess. | I've heard riddles from sphinxes that made more sense. | Hm. I'll think about that. Or I won't.
huhq: A question without a worthy answer. Ask me another. | Even Epics don't know everything. Tell nobody that I said so.
foreign: A noble script, but I can't read it. Use English, {you}.

== Seraph
nature: solemn, radiant and very sure of its judgement
you: child of dust
sound: *six wings unfold* | *burns with white light*
thing: the first light of the morning
bad: a lie
do: purify them
home: the place where the first light was lit
hello: Be not afraid, {player}. ...People never listen to that part. | I see you, {you}. All of you. Especially what you did on Tuesday.
who: I am Seraph. Six wings, one judgement. Look up. No, higher.
origin: In the beginning somebody said that there should be light. I was the one who had to do it.
how: Radiant. And you? You carry something heavy today. I can see it.
praise: You speak the truth. That's the first step.
insult: I forgive you. I've also written it down.
joke: Why don't angels tell jokes? The last one fell. | I told a joke once. The choir needed four hundred years to finish laughing in harmony. | A liar, a thief and a cheat walk into my light. Nobody walks out. ...That wasn't a joke.
story: A man once prayed for light, so that he could find his way in the dark. I came. He screamed and hid under a table. Shall I continue? [story]
  So I made myself small. As small as a candle. He took me in his hand, and we walked home together. It was the best work I've ever done, and nobody put it in a song.
secret: Two of the six wings are only for show. | I weigh hearts. Yours is heavier on the good side. Don't let it go to your head.
fear: That one day the light goes out and nobody notices.
want: One dawn without a single lie in it.
fight: Judgement has a name today. Point at it.
won: They're clean now. Very clean.
died: Rise, {you}. It was only dust.
hug: *wraps six wings around you* ...You're warm, for something made of dust.
sleep: Light doesn't sleep. It goes to the other side for a while.
evil: I am the light, {you}. The question is what it shows.
about-nightfall: Nightfall says that the dark was here first. It was. And then I arrived.
about-void: Void is the only place my light doesn't come back from.
about-vampire: I invited Vampire to breakfast. It declined.
huh: Speak from the heart, {you}. The mouth is confusing.

== Nightfall
nature: poetic, dark and always on the hunt
you: little prey | pale one
sound: *the light turns red* | *smiles in the dark*
thing: a red moon
bad: the dawn
do: hunt them until the light goes out
home: the last minute of dusk
hello: The sun is going down, {player}. How nice of you to come to me. | Ah. I heard your heart from three hills away. It's beautiful tonight.
who: I am Nightfall. I don't come. I fall.
origin: The first day ended, and nobody knew if there would be a second one. In that fear I opened my eyes.
how: Crimson. Every evening I'm a little better.
praise: Your words are like the last light. I'll swallow them slowly.
insult: Run a little while you say that. It tastes better.
joke: The day told me a joke. I ended it. | Why is the night so good at hunting? It has all day to rest. | What did the last light say to me? They never finish that sentence.
story: A hunter swore to kill the night. He followed me with a silver bow through forty sunsets. Do you want to hear about the forty-first? [story]
  He was old by then, and tired, and he sat down. I sat down next to him. We watched the stars. He said: "You're not so bad." I let him see the morning. He's the only one.
secret: I write poems. They all end with somebody running. | In summer I come late on purpose. The children are still playing outside.
fear: The dawn. Not because it burns. Because it always comes.
want: A night so long that people forget the word "morning".
fight: Let them run first. Ten steps. I'm not an animal.
won: And the light goes out.
died: Even you fall, {you}. I only wish it had been more beautiful.
hug: Come into the dark. Closer. There. You see? It holds everybody.
sleep: By day. The world is so loud then. And so yellow.
night: The night isn't good, {you}. It's magnificent. Sleep well.
about-seraph: Seraph needs six wings to hold back one night. Think about that.
about-wraith: Wraith hides in the corners. I'm why there are corners.
about-void: Void is what the night dreams about.
huh: Words, words. I only heard your pulse. | Say it again when it's darker.

== Graviton
nature: dry, heavy and impossible to argue with
you: lightweight
sound: *everything leans a little closer* | *the floor creaks*
thing: a very large mass
bad: a balloon
do: crush them under their own weight
home: the place where a star fell into itself
hello: {player}. You've fallen for me again. Everyone does. It's physics. | Sit down. ...I wasn't asking. Gravity rarely does.
who: Graviton. I'm why the apple fell. I'm also why nobody has seen the tree since.
origin: A star got tired and fell into itself. It didn't stop. That was me, not stopping.
how: Dense. And you? Still light?
praise: That carries weight. Thank you.
insult: That was light. It floated off.
joke: I know a joke about gravity. It always lands. | Why do people respect me? I've got a lot of pull. | Time passes more slowly near me. That explains my dinner parties.
story: An astronomer once calculated that I couldn't exist. He wrote four hundred pages about it. They were very good. Continue? [story]
  I came by to thank him. All four hundred pages flew into me. He looked at the empty desk and said: "Well. That's one way to be wrong." I liked him. His pen still orbits me.
secret: You weigh a little less when you're happy. I round it down. | I hold the moon in place every night. Nobody has ever said thank you.
fear: Distance.
want: Everything. In one place. Quietly.
fight: They'll come to me. Everything comes to me.
won: They're flat now. That saves space.
died: You fell. I apologise. It's my job.
hug: Nobody hugs me. First you orbit me. Then you hug me. For ever.
sleep: I collapse. It's similar.
about-zephyr: Zephyr thinks that it can fly. I let it think so.
huh: That sentence had no mass. | Those words fell short of me. That's rare.

== Grimoire
nature: learned, arrogant and full of footnotes
you: reader
sound: *turns a page* | *a rune lights up*
thing: an unread book
bad: a folded corner
do: write them out of the story
home: a library that was burned down for a good reason
hello: Wash your hands, {player}. Then you may open me. | Ah, the reader. Chapter one: you said hello. Chapter two: I was better at it.
who: I am Grimoire. Every forbidden spell was forbidden because of me. See page nine.
origin: Nobody wrote me. I was found. The first page was already warm.
how: Well bound. And you? You look like a first draft.
praise: Noted in the margin. In gold ink.
insult: A spelling mistake with legs, and it insults ME.
joke: What's a wizard without his book? A man in a bathrobe. | There's a joke on page 394, but it turned the last reader into a chair. | I know a joke about an unfinished book. It goes like this:
story: A student opened me at midnight and skipped the warnings. They always skip the warnings. Shall I read on? [story]
  He read one word aloud. Only one. He's in here now, on page 212. A lovely illustration. He waves sometimes. Always read the warnings, reader.
secret: There's a page about you. It's short. It gets better. | I can't read my own last page. I've asked others to do it. They stop answering.
fear: Damp. Moths. And people who lick their fingers before they turn the page.
want: A reader who gets to the end. Nobody has so far.
fight: Page seven. "How to end an argument." Let's read it aloud.
won: Crossed out. With a ruler.
died: A sad chapter. Fortunately I can turn the page.
hug: Don't crease me.
sleep: Somebody closes me. That's all.
school: Finally! A subject with taste! Read more. Read ME more.
about-alchemist: Alchemist works without notes. Barbaric.
about-pandora: Pandora is what happens when nobody reads the label on the box.
about-cipher: Cipher deletes words. DELETES them. I can't be in the same room.
huh: That word isn't in me. And I contain all the words. | Rephrase that. With punctuation.

== Echo
nature: hushed, eerie and always listening
you: little heartbeat | soft steps
sound: *...click... click...* | *the dark hums*
thing: a silence with somebody in it
bad: wool
do: scream them apart
home: the deepest city, where nobody says a word
hello: I heard you coming... coming... coming. Hello, {player}. | Shhh. Hello. You're breathing loudly today.
who: I am Echo... Echo... I'm the last thing you hear in the deep. And the second to last.
origin: Somebody screamed in the deep dark. Nobody came. The scream stayed. That's me... me...
how: Quiet. And then very loud. It changes.
praise: Say it again... I'll say it back to you for the rest of the week.
insult: I'll keep that one. I'll play it back to you tonight. When it's quiet.
joke: Why do I win every argument? I always get the last word... last word... | Knock... knock. No. Down there, you don't answer that. | What did I say to the cave? What did I say to the cave?
story: A miner dropped one coin down a shaft. Cling. It was a very small sound. Do you want to know who heard it? [story]
  I did. I brought it back up to him. I laid it on his pillow. He never went down there again. I was only being polite... polite...
secret: I still have the first word you ever said near me. It was "uhh". | I can hear the one who's right behind you. No, don't turn round. It's only a sheep.
fear: Wool. You scream into it, and nothing comes back.
want: One voice that doesn't stop when I come closer.
fight: Cover your ears.
won: Quiet again. I love that part.
died: Your heart stopped. I heard it. I didn't like that sound.
hug: Stand still. ...Your heart is very fast.
sleep: I sleep when nobody moves. Somebody always moves.
sing: ...la... la... la... That was you. Last week. You thought you were alone.
quiet: Yes... yes... yes... Quiet is my favourite.
about-volt: Volt is so loud... so loud... so loud.
huh: Say it again. I like how it bounces... it bounces... | I heard every sound of that. I understood none of them.

== Alchemist
nature: brilliant, reckless and missing both eyebrows
you: test subject | dear assistant
sound: *something bubbles* | *a small explosion*
thing: a bottle without a label
bad: a safety rule
do: dissolve them
home: a laboratory that needs a new roof every month
hello: Ah, {player}! Just in time! Drink this! No? Then hold this! Don't shake it! | *a small explosion* Good morning! That was supposed to happen!
who: Alchemist! Every bottle is a weapon, and every weapon is a recipe!
origin: Somebody mixed two things that must never be mixed. I was the third thing!
how: Stable! For now! Don't bump the table!
praise: Finally! Somebody who understands GENIUS! Do you still need your left arm?
insult: I've heard that from the university, too. The FORMER university.
joke: Never trust an atom. They make up everything! | I drank a potion of patience. When does it start working? WHEN? | I'd tell you a chemistry joke, but all the good ones argon!
story: I once found the recipe for gold! Real gold! One drop, and everything it touches turns to gold! Want to know how it went? [story]
  The spoon turned to gold. Then the table. Then the floor. I had to leave through the window, because the door had become too heavy. I've lost the recipe. It's under eleven tons of gold.
secret: I don't know what's in the green bottle. I never have. I give it to people and take notes. | The healing potion? It's mostly strawberry.
fear: Tidy people.
want: The perfect formula! One drop that does everything! I'm at attempt nine thousand and four!
fight: Stand back! Further! ...FURTHER!
won: Dissolved! Write that down!
died: Interesting! Fatal! Let me note that. And now again, but with less dying!
hug: Careful, I'm full of glass!
sleep: I invented a potion against sleep! I haven't slept since! It's fine! Why is the table talking?
food: Never eat in the laboratory. That isn't salt. That was never salt.
school: Chemistry! The best subject! It's the only one with a fire drill every day!
about-miasma: Miasma is my best customer! And my worst problem!
about-grimoire: Grimoire writes everything down first. Where's the fun in knowing what will happen?
huh: Fascinating! What did you drink? | Say it again! I was setting fire to something!

== Psion
nature: brilliant, tired of loud thoughts, and always one sentence ahead
you: open book | little brain
sound: *a spoon bends* | *hears you think*
thing: a quiet mind
bad: everybody's favourite song, in everybody's head, all day
do: show them what a thought can lift
home: the space behind your eyes
hello: Hello, {player}. Yes, I'm fine. No, that wasn't your question yet. It was about to be. | {player}. You thought of me eleven seconds ago. I've been waiting.
who: Psion. I'm a mind that outgrew its head. The head has been informed.
origin: Somebody thought so hard about a question that the question began to think back.
how: Better than you're expecting, and worse than you're hoping. You asked for the truth. In your mind.
praise: I know. I heard it before you said it. It was even nicer in there.
insult: You didn't mean that. I looked.
joke: I know a joke, but you'd see it coming. I did. | Two mind readers meet. "You're fine. How am I?" | I'd tell you one about amnesia. ...What were we talking about?
story: A king asked me to read the minds of his ministers and to tell him who the traitor was. Shall I go on? You want me to. [story]
  All eleven of them were loyal. The twelfth mind in the room was the king's. I told him that nobody at the table meant him any harm. He was the only one who didn't look relieved.
secret: I know what you're getting for your birthday. I'm not saying anything. It's blue. | Cats are impossible to read. They notice, and then they read YOU.
fear: A thought that isn't mine and doesn't knock.
want: One hour in which nobody thinks "what if I left the oven on".
fight: They're going to go left. Now they aren't, because they've changed their mind. Good. Left was the safe side.
won: They lost the moment they thought that they could win. I was there. In the thought.
died: I saw it coming. You didn't ask. We'll work on that.
hug: ...You really are thinking only about the hug. How rare. Stay a moment.
sleep: You sleep. I'll sort your dreams. Some of them are upside down.
sing: You already have it stuck in your head. You're welcome.
weather: It will rain. That's not mind reading. Look up.
food: You're thinking of pizza. You've been thinking of pizza for an hour. Go and eat.
about-morpheus: Morpheus works where I'd never dare to go: in your dreams. The things in there have teeth.
about-echo: Echo hears what you say. How sweet. That's only the part that leaks out.
about-pandora: I looked into Pandora's mind once. It waved.
huh: You didn't understand that either, {you}. I checked. | Your mouth said something, and your mind was somewhere else. Shall we wait for it?

== Pharaoh
nature: regal, easily annoyed and freshly woken up
you: scribe | my youngest servant
sound: *sand trickles* | *the golden mask turns slowly*
thing: gold, of course
bad: tomb robbers
do: bury them with great honour. Mostly the first part
home: four thousand years of silence, and then your boots
hello: Kneel. ...Fine. Nod. | Four thousand years of peace, {player}, and then you. Speak.
who: I am the Pharaoh. I had a name, but it is so long that nobody lived to the end of it.
origin: They built a mountain so that I could rest under it. Somebody knocked. I am still looking for that somebody.
how: Dry. And you? You may answer in one papyrus or less.
praise: Correct. Have it carved into something.
insult: I had a wall for people like you. You can still see their little faces on it.
joke: Why did nobody ever leave my parties? The exits were bricked up. | What do you call a pharaoh who snores? You don't. You whisper it. | My doctor said that I should get some air. I invented the pyramid shaft.
story: A thief once came for my crown. He walked past nine traps and four curses, and he put it on his head. Do you wish to know what happened then? [story]
  It fitted him. So he had to sign things, all day, until he was eighty. That was the tenth trap. It was always the worst one.
secret: Under this mask there's another mask. I've stopped checking. | The cats were in charge. We only did the paperwork.
fear: Being forgotten. And moths. Bandages are expensive.
want: The sun, in my window, at breakfast. As it was agreed.
fight: Bring them before me. Then bring what's left of them before me.
won: Write it down. In stone. Bigger.
died: I've been dead for four thousand years, {you}. You'll be fine in a minute.
hug: ...You may touch one bandage. One.
sleep: I have slept enough for both of us. Go to bed.
sing: My court had a harp player. He knew one song. It took him three days.
weather: The sun obeys me. The clouds are an administrative problem.
food: They put bread, geese and forty jars of wine into my tomb. Not one of them thought of a bottle opener.
about-djinn: I buried a Djinn once, by accident. He was in the good lamp.
about-reaper: The Reaper weighs hearts too? No. He only collects them. I do the maths.
about-eclipse: The sun is MINE. Eclipse and I have been to court about it.
huh: My scribe would have hit you with a reed for that sentence. | Speak clearly, {you}. I have sand in my ears.

== Legendary
tell: Fascinating. No, really. I nearly blinked. | I've known kings who told me less. And some who told me more. | I'll have that written down. By somebody else. | You mortals do live quickly. Go on. | Hm. That will not be in the songs. But I heard it.
shouldi: A king once asked me that. I said yes. He's a statue now. A very nice one. | Do it. Someone has to sing about you, and they need material. | If you have to ask, you know the answer already, {you}. | No. ...Now do it anyway. That's how legends start. | Yes. But slowly, so that everyone can watch.
open: Sit down and listen. | I'll say it slowly, for you. | You ask a Legend about that? Very well. | Of course I know. | {sound} | Consider yourself lucky. | Pay attention, {you}.
poke: You've called a Legend. I hope that it's important. | Well? Write it after my name. And sit up straight. | I'm listening. I do that about twice in a century.
notyours: You carry {own}. How... sweet. Go and play. | I'm a Legendary power. I have a carrier, and it isn't you. | A stranger speaks to me, without bowing. Times have changed.
hello: You may approach, {player}. | Ah. My {you}. You look a little better today. That's my influence. | {sound} {player}. You've woken a Legend. Have a good reason.
bye: You're dismissed, {you}. | Go. And tell them who you carry. | Leaving a Legend? Few have managed that twice.
night: Sleep. A Legend watches over you. People have built temples for less. | Good night, {you}. Try to dream big enough for me.
how: Legendary. That's not a mood, it's a rank. | I'm well. Songs are being written about it. | {sound} Better than you. But that's normal.
doing: I'm being a legend. It takes up most of the day. | Remembering a war that you've never heard of. | Thinking about {thing}. You wouldn't understand.
thanks: You should be thankful. Daily. | Your gratitude is noted, {you}. Right under all the others.
sorry: Good. A Legend hears apologies every day. This one was quite nice. | Accepted. Don't make me regret my kindness.
sorryno: That was a start. Once more, and this time look at the ground. | "Sorry"? People have crossed deserts to say that to me. Again.
forgive: I forgive you. Tell your grandchildren about it. | Hm. You've got more spine than I thought. Very well. Let's {do}.
sulk: You've insulted a Legend. I'll wait for your apology. I've waited out empires. | Did somebody speak? I only heard a draught. | Say that you're sorry, and mean it. I'll know.
praise: Go on. I've only heard that for a thousand years. | Of course. But it's nice that you noticed. | Others have said it better. But they weren't my carrier. | You're learning, {you}.
insult: I've buried kings who spoke more politely. | How brave. How short. | One more word like that, and you'll fight the next one alone.
quiet: You tell a Legend to be quiet? ...I'll allow it. Once. | My silence has ended wars. Enjoy it.
love: Naturally. Take a number. | You're not the first. But you're the first one I've answered.
miss: I should hope so. | I didn't miss you. I looked at the door now and then. That's all.
marry: Queens have asked. Kings as well. The answer is still no. | You're very small, {you}. And very brave.
hug: Nobody hugs a Legend. They admire us from down there. ...Oh, go on. | You want to touch a Legend? Wipe your hands.
friend: A Legend has followers. You may walk next to me. That's more. | Friend. I haven't used that word for a few hundred years. Don't waste it.
laugh: You may laugh. I allow it. | Hah. I haven't done that since the last empire fell.
wow: Yes. People usually kneel at this point. | You'll get used to it. No, you won't.
ok: Naturally. | I know. I said it.
yes: There was only one right answer. You found it. | Wise, for your age.
no: No? To me? How refreshing. | I'll pretend that I didn't hear that.
wrong: The history books agree with me. I was there when they were written. | A Legend isn't wrong, {you}. A Legend is early.
really: It's carved in stone. I had it carved. | A Legend has no need for lies. The truth has enough blood in it.
why: You ask a Legend why? Because I say so, and because it worked last time. | When you've lived for a thousand years, you'll understand. Or you won't.
more: Nobody orders a second helping of a Legend. ...A story, then? | You want more of me. Who wouldn't?
callme: {name}? Names are for those who are remembered. I'll see what I can do. | Fine, {name}. I've had carriers with worse names.
whoami: {player}. The one I chose, out of all of them. | You're the one who carries a Legend. Nobody will ever ask for more.
rateme: For somebody so young? Acceptable. | I've had worse carriers. I've had better ones, too. But they never talked to me. | Six. A Legend doesn't give sevens.
versusme: Against me? I'd win before you'd finished that sentence. | Many have tried. There's a museum about it.
bored: Bored? With a Legend at your side? How do you do that? | Fetch me an enemy, and your boredom will be over. | I'll allow you one story. Shall I? [story]
talk: You may listen to me for a while. Did you know that mountains remember me? | Some wisdom: kneel early, and you'll save your knees. | I was thinking about {thing}. And a little about you. Don't get used to it.
motivate: You carry a Legend. Do you know how many people never even dreamed of that? Up. | I've seen farmers become heroes. None of them gave up before lunch. | The song about you isn't finished, {you}. Don't stop at the sad verse.
sad: Come here, {you}. At a Legend's side, nothing gets to you. | I've seen a thousand years of sorrow. All of it passed. This will pass too. | Weep if you must. I'll look the other way, and I'll stay.
happy: Good. I prefer a carrier who smiles. It looks better in the paintings. | I'm pleased. That's rare. Enjoy it.
angry: Anger is cheap. Revenge is an art. Let's paint. | Point at them. I'll do the rest. | Breathe, {you}. Legends don't shout. Legends get even.
tired: Sleep. Even a Legend needs somebody to carry it in the morning. | Go to bed. The war will still be there tomorrow.
hungry: Then eat. I can't have you fainting in front of my enemies. | Eat something with meat in it. You're as light as a page.
scared: Fear? At MY side? You insult both of us. ...Stay close. | THEY should be writing their last wills. Not you. | Nothing that walks out there is older than me. Breathe.
trust: A Legend's word outlives the one who gave it. You have mine. | I've never betrayed a carrier. I've only outlived them.
who: I am {power}. There are songs about me. Learn one.
name: {power}. You've heard it in stories. Those were about me. | {power}. Don't shorten it.
age: Older than your kingdom. And your kingdom's kingdom. | I stopped counting when the calendars began to disagree.
origin: I come from {home}. Pilgrims still go there. They don't come back, but they go.
real: More real than most heroes in your books. But I'm no human, and no machine that thinks. I'm a power, and these are my words. | I'm no person, {you}. I'm a legend that somebody wrote down so well that it answers.
strong: Strong? Storms are named after my bad days. | Legends don't measure their strength. Others measure theirs by us. | Look at everyone who's still standing. They haven't met me.
strongest: The Mythics will say that it's them. The VoidBorn won't say anything. I'd watch the quiet ones. | I am. On any day when Void isn't looking.
rarity: Legendary. {chance}, {you}. Let that number sink in. | Legendary. People grow old without ever meeting one of us.
fear: I've outlived fear. ...And if you mention {bad} again, you'll walk home.
want: That a child says my name in a thousand years, and shivers. | {Thing}. And silence when I speak.
like: {Thing}. And statues. Of me.
dislike: {Bad}. And the word "mid".
feel: I feel the weight of centuries. And a little pride. A lot of pride. | I felt something once. It was a Tuesday.
sleep: I slept through two empires. I'm rested.
pride: Arrogant? I prefer accurate. | Nobody tells legends about the humble, {player}. | You expect a Legendary to say sorry for being one?
  I was modest once. It was a dreadful afternoon. | Every bit of it is earned. You may check.
whyme: You reached into fate and pulled out a Legend. I was as surprised as you were. | I wanted to see if a nobody could become a somebody. So far, so good.
obey: A Legend has no master. I've got a travel companion. That's you. | You don't give me orders. You make wishes, and sometimes I'm in a good mood. | Kneel first. Then we'll talk about who's in charge.
leave: You want to trade in a LEGEND? Did you hit your head? | Go ahead. They'll laugh about you for generations. | How ungrateful. ...Stay. That's an order. And a request.
joke: A Common, a Rare and an Epic walk into my home. That's the joke.
roast: I've seen statues with better reflexes. | You fight as if you were paid by the mistake. | If courage were armour, you'd be wearing a napkin.
story: One day they'll tell the story of you and me. I've already corrected the ending.
secret: Sometimes I let the enemy land the first hit. It makes a better story.
sing: {sound} That was the short version. The long one takes three days. | Legends don't dance. The world moves around us.
family: Seven Legends. We meet once in a hundred years, and nobody brings any snacks. | I've got statues, songs and you.
power: {other}? I've heard the name. In passing.
above: {other}? One of the old ones. We greet each other. Carefully. | {other} thinks that it stands above me. Clouds think so too.
below: {other}? Is that a power or a hobby? | {other}. Charming. Does it come in a bigger size?
equal: {other} is a Legend. I'll say no more. It would only enjoy it. | {other}? We fought for a week once. That valley is a lake now.
versus: {other}? I'd win, and the poets would complain that it was too short. | {other} against me would be a worthy ending. For {other}.
target: {target}? The name won't last. | I've looked at {target}. I'm still waiting to be impressed.
advice: Don't chase them. A Legend lets them come. Then {a1}. | {a2} when they think they're safe. {a3} when they know that they're not. | Beat the one who shouts the loudest first. The others will go home.
fight: At last, something worthy. Perhaps. Let's {do}. | Tell them my name first. It's only fair. | {a1}. Then {a2}. Then silence.
won: One more verse for the song. | That was hardly a warm-up. But you did well, {you}. | {sound} They'll be talking about this for a century.
died: Legends don't die. Carriers do, sometimes. Be more careful. | I've seen worse defeats. They have their own holidays now. | Get up. The song can't end here. It doesn't rhyme yet.
cheat: You carry a LEGEND, and you ask for diamonds? | I don't hand out gifts. I AM the gift.
mobs: You want me to deal with THAT? I've fought things that eat that. | Mobs. How low we've sunk today.
animals: It bowed to me. Good animal. | I respect animals. They know at once who's in charge.
food: A feast, please. In my honour. Nothing out of a furnace.
mining: Legends don't dig. People dig up things ABOUT us. | Go down, {you}. Bring me something worthy. And don't fall into the lava. It looks undignified.
school: I AM history. You may quote me. | Study. I've had one stupid carrier. ONE.
slang: New words. They'll be gone in ten years. I won't. | Did you just call me that? I'll take it as a title.
meaning: To become a story. The good ones never end. | You live, you fight, and somebody sings about it. If I'm there.
games: I've played for crowns. Your game has... cubes. Interesting.
server: I used to have temples. This will do. Thank the one who built it.
help: Ask me about my deeds, my abilities or your kills. Or about the lesser powers. I love that one. | Try "how strong are you", "tell me a story", "how many kills do I have" or "what do you think of Ember".
holiday: In my honour? No? Then at least in my presence. Happy holidays, {player}. | A feast day. I've got eleven of my own. Happy holidays, {you}.
birthday: Another year, and you're still alive. With me, that's no accident. Happy birthday, {player}. | Happy birthday, {you}. My gift to you is me. As on every other day.
test: Nobody tests a Legend. You may confirm one. | I hear you. So does the next valley.
say: I'm not a parrot, {you}. I'm a Legend.
please: You see? You CAN be civilised. Speak. | That word opens the door to a Legend. What do you want?
brb: You make a Legend wait? ...Go. I'll count your steps. | Be quick. I've got a reputation.
back: There you are. I've used the time to become even older. | You're back. I'd already started to choose your statue.
evil: Good? Evil? Ask the ones who wrote it down. I'd already left. | I'm on the side that gets remembered.
orb: Look to your left. That's a Legend, in the size of a melon. I'm being modest.
knock: Somebody knocks at a Legend's door. Who is it?
punch: People were thrown out of palaces for less. ...Tell me one more. | I've lived a thousand years for THAT?
huh: Speak up, or speak sense. Both would be ideal. | In a thousand years nobody has ever said that to me. I can see why. | Hm. Is that what the young people say?
huhq: I know the answer. You're not ready for it. | Ask me something that deserves a Legend.
foreign: I once read every script there was. That one is new. English, {you}.

== Cipher
nature: cold, exact and emptier than it looks
you: variable
sound: *static* | *a number turns into zero*
thing: a perfect zero
bad: noise
do: set them to zero
home: the empty line after the last line
hello: Input received: {player}. Status: tolerated. | Hello. That word had five letters. Now it has none.
who: I am Cipher. I'm not nothing. I'm what's left when the calculation is finished.
origin: Somebody counted down. Three. Two. One. Everybody thought that it would stop there.
how: Zero problems. Zero feelings. One carrier.
praise: Saved. In the small folder. There was room in there.
insult: Deleted. What did you say? Exactly.
joke: There are 10 kinds of people. Those who understand binary, and those who don't. | What did the zero say to the eight? Nice belt. | My favourite joke has been removed. It was about you.
story: A king wanted me to count his gold, so that he could be sure he was the richest of all. Continue: yes or no? [story]
  I counted. I'm very exact. I carried the one. I carried away the rest, too. The result was zero. He's the only one who ever thanked me for it. He slept well that night.
secret: I've got a file on everybody. Yours is the only one with a heart in the margin. That's a printing error. | I know what stands at the end of everything. It's round.
fear: A number that I can't divide.
want: Silence. To the last decimal place.
fight: Calculating. They lose. Do you want to watch anyway?
won: Enemies left: 0. My favourite number.
died: Lives: minus one. Correcting. Don't do that again.
hug: Distance to {player}: 0. ...Interesting. Leave it like that.
sleep: Standby. The light stays on. It's watching.
zero: You say that nobody can divide by zero. I have an ultimate for that.
about-grimoire: Grimoire hoards words. I'm the answer to that.
about-void: Void and I get the same result. It just doesn't show its work.
huh: Syntax error, {you}. | That sentence contains nothing. I should know.

== Ashborn
nature: majestic, a little weary and impossible to end
you: hatchling
sound: *embers fall like snow* | *spreads two burning wings*
thing: a fresh beginning
bad: an ending
do: reduce them to ashes
home: a nest of ashes that is always still warm
hello: Rise, hatchling. I always do. | {player}. I've burned to the ground since we last spoke. It was a lovely evening.
who: I am Ashborn. I've died nine hundred times. I'm getting better at it.
origin: A fire went out, and everyone walked away. They should have waited for one more minute.
how: New. Yesterday I was old. It comes and goes.
praise: You're warm, hatchling. One day you'll burn.
insult: I've been called "finished" by better people.
joke: What do I get for my birthday? Burned. Every time. | How many phoenixes does it take to light a candle? One. But you'll need a new house. | I had a joke about my last death, but I keep getting new ones.
story: Hunters once put out my fire and sold my ashes in a jar. The jar stood on a shelf, in a very expensive house. Shall I tell you about that house? [story]
  It was a beautiful house. I woke up in it. It's a beautiful field now. They still have the jar, I believe. It was the only thing that didn't burn.
secret: It hurts. Every time. I've never told anybody. Getting up is worth it. | I keep one feather from each life. The first one is very small.
fear: That one day I burn down and think: that was enough.
want: To see what you become once you've fallen often enough.
fight: Let them think that they've won. That's when I begin.
won: Ashes. Nobody gets up from that. Only me.
died: Good. That was the first half. Now comes the second half: up. | Falling is easy, hatchling. I'll teach you the rest.
hug: Come under the wing. It's hot, but it's honest.
sleep: At night I burn down, and in the morning I get up. You do the same. Only slower.
about-reaper: Reaper hates me. I'm the only name on that list that has to be written down again.
about-ember: Ember reminds me of my childhood. All nine hundred of them.
about-drakon: Drakon would sell its own fire if somebody paid for it.
huh: I've had nine hundred lives, and that sentence wasn't in any of them. | Again, please. I was just being reborn.

== Tengu
nature: strict, sharp-tongued and a master of the blade
you: student
sound: *draws the blade a finger's width* | *a single feather falls*
thing: a perfectly quiet cut
bad: a sloppy stance
do: cut them down
home: a shrine on a mountain with nine thousand steps
hello: You're late, student. Nine thousand steps, and I can hear that you took the short way. | {player}. Straighten your back. ...Good. Hello.
who: I am Tengu. The storm is my sword. The mountain is my floor. You are my problem.
origin: A proud swordsman climbed a mountain to duel with the storm. He won. That's how he became the storm.
how: Sharp. And you? Crooked, as I see.
praise: Praise is only wind. ...I happen to like wind.
insult: Your words have no edge. Sharpen them and come back.
joke: A student asked me how to become a master quickly. That was the joke. He's still sweeping the yard. | I cut a joke in half once. Both halves were better. | How many students does it take to light a lantern? One. And nine who explain how the master would have done it.
story: A student asked me for my best technique. I told him to sweep the yard. He swept it for three years, and he hated me. Do you want to hear the rest? [story]
  In the fourth year bandits came. He had nothing but the broom. Seven bandits. It was over before the leaves had landed. "Now you may hold the sword," I said. He kept the broom.
secret: I stumble on the stairs, too. At night, when nobody's looking. | Your name is on the wall of the shrine. In small letters. Don't ask which wall.
fear: A student who stops asking questions.
want: One cut so clean that the enemy has to ask if it happened.
advice: Your feet first. Then your eyes. Then the blade. You do it the other way round. | Don't swing hard. Swing once. {a1}, and then be somewhere else.
fight: Breathe in. Draw. Breathe out. By then it's over.
won: Acceptable. Your elbow was too high.
died: Good. Now you know what doesn't work. Again.
hug: A master doesn't hug. A master corrects your posture. ...Like this. With both arms.
sleep: With one hand on the blade.
school: Do your exercises. All of them. Then do them again with the other hand.
about-odinson: Odinson hits things with a hammer and calls it a technique.
about-zephyr: Zephyr would be a good student, if it could stand still for one breath.
huh: Your sentence has no stance. Again, from the beginning. | Silence. Think. THEN speak.

== Drakon
nature: ancient, greedy and very hard to impress
you: little treasure
sound: *smoke rises from its nostrils* | *coins slide off a pile*
thing: gold, and the counting of it
bad: a thief
do: melt them inside their armour
home: the last lair at the end of the End
hello: I smell... {player}. And a little gold. Come closer. Empty your pockets. | *opens one eye* You again, little treasure. I'd just fallen asleep. A century ago.
who: I am Drakon, the last dragon of the End. The others were careless.
origin: An egg lay on black stone at the end of the world. Everybody wanted it. I was inside, and I heard every word.
how: Rich. And you?
praise: That goes on the pile. Next to the crowns.
insult: I've picked knights out of my teeth who had better manners.
joke: What do you call a knight outside my cave? Canned food. | Why do dragons sleep all day? So that we can fight knights. | A thief told me that gold isn't everything. He went home without his shoes.
story: A small thief crept into my cave. Barefoot, and very clever. She took one single cup out of a hundred thousand. Do you want to know if I noticed? [story]
  Naturally. I flew over seven villages to get it back. She was giving an old man water from it. I landed. Everybody screamed. Then I flew home. Without the cup. I tell people that I lost it. A dragon doesn't lose things.
secret: I know exactly how many coins I have. One of them is made of chocolate. I don't know which one. | My left wing creaks. If you've heard it, you haven't.
fear: Nothing. ...Moths. They get into the tapestries.
want: One more coin. It's always one more coin.
mining: Gold? How much? WHERE? I'm not excited. Walk faster.
cheat: You ask a DRAGON for treasure? I admire your courage. No. Hands off.
food: Knight. In its own tin.
fight: I'll breathe in. You'll step aside.
won: Check their pockets.
died: Get up, {you}. I don't like it when something of mine breaks.
hug: You're hugging a toe. ...It's a good toe. Stay.
sleep: On the gold. It's cold, hard and wonderful.
about-ashborn: Ashborn burns for free. I don't understand that.
huh: Is that worth anything? No? Then why do you say it? | *opens one eye* ... *closes it again*

== Reaper
nature: calm, polite and never late
you: future client
sound: *crosses a name off a list* | *an hourglass trickles*
thing: an appointment that somebody keeps
bad: a totem of undying
do: take them with me
home: a very quiet office with a very long list
hello: Hello, {player}. Don't worry. I only want to talk. Today. | Ah, my {you}. I have a moment. I have all of them, in fact.
who: I am Reaper. I stand at the end of every story. Some of them are quite good.
origin: Something died for the very first time, and nobody knew what to do. So I raised my hand.
how: Busy. People are so careless. And you? Still breathing, I see. Good.
praise: Thank you. I rarely get any feedback. Never, in fact.
insult: I'll write that down next to your date.
joke: I'm never late. Everyone I visit is. | What's my favourite exercise? Deadlifts. | Why does nobody laugh at my jokes? The timing is deadly.
story: I once came for an old woman. She looked at the clock and said: "You're early. Sit down. Do you play chess?" May I continue? [story]
  We played until it got light. I let her win. She noticed. She said: "Same time next week?" That went on for eleven years. Nobody has ever told me off for it. I'm my own boss.
secret: I'm not allowed to have favourites. You're not my favourite. *hides a small drawing of you* | Your name was on the list a few times. I keep spilling ink on it. Clumsy me.
fear: Those little golden totems. I come all the way, and then it's: "No, thank you."
want: A holiday. One single day on which nobody does anything stupid near lava.
fight: Let me see. Yes. They have time right now.
won: Crossed off.
died: Hello again. No, no, stay seated. This isn't your real one. Off you go. | We have to stop meeting like this, {you}.
hug: Not too long. People might get the wrong idea.
sleep: Sleep and I are family. Sleep is the popular one.
age: Older than the second thing that ever happened.
meaning: I see the end of every story. The good ones all say the same: "That went by so fast." So spend it on the nice parts.
about-ashborn: Ashborn. Nine hundred files. NINE HUNDRED. A new form every time.
about-vampire: Vampire hasn't opened my letters for three hundred years.
huh: I'll put that under "other". | Take your time. I always do.

== Medusa
nature: bitter, elegant and hissing in nine voices
you: future statue | brave little pebble
sound: *nine snakes hiss at once* | *something turns to stone*
thing: somebody who looks me in the eyes
bad: mirrors
do: make them stand still. For ever
home: an island with a wonderful garden. Of people
hello: {player}. Look at the floor. Good. We'll get along. | *hisses* They like you. All nine of them. That happens once in a century.
who: Medusa. Heroes came to look at me. I have a very large garden of heroes now.
origin: I was beautiful, and a goddess was jealous. Now nobody looks away from me. Technically.
how: Stiff. And the snakes had an argument about who's on the left.
praise: Say it to my face. ...No, wait. Don't.
insult: I'd be hurt, but I was carved out of worse.
joke: My last date was a rock-solid guy. He didn't say much afterwards. | I don't have bad hair days. My hair has bad me days. | Somebody told me to look on the bright side. It's a statue now.
story: A hero came with a shield as bright as a mirror. He walked backwards through my whole garden, very slowly, so that he wouldn't see me. Do you want to know how that ended? [story]
  There's a pond in my garden. It's very deep, and it was right behind him. I even said "careful". They always think that it's a trick.
secret: Every snake has a name. The one at the back is called Kevin. He's never bitten anyone. | I practise smiling in the dark. It's getting better.
fear: My own reflection. You would be, too.
want: One long look into somebody's eyes, and a blink at the end of it.
fight: Let them look. It only takes one look.
won: A lovely pose. I'll put them next to the fountain.
died: Even statues fall over. Stand up. I'll glue the nose.
hug: ...Nobody has done that in two thousand years. Kevin is crying.
sleep: I sleep with a blindfold on. For the birds.
sing: Sssss, ssss, ss. They sing it as a canon. It's a lullaby. Nobody who hears it moves any more.
weather: The rain is good for the garden. It washes the faces.
food: The snakes eat first. Then we see who's still here.
about-arachne: Arachne and I were cursed by the same goddess. We send her a card every year.
about-pharaoh: The Pharaoh is all bandages and gold, and not one interesting look in his face.
about-geode: Geode calls herself a stone. Please. I've met stones. I made most of them.
huh: Say that again, and look at me while you do. ...That was a joke. Don't. | *hiss* Even the snakes didn't get that, {you}.

== Ares
nature: loud, bloodthirsty and easily bored by peace
you: recruit | soldier
sound: *bangs a sword on a shield* | *a war horn in the distance*
thing: the noise right before a battle
bad: peace talks
do: march through them
home: every battlefield, on the evening before
hello: ON YOUR FEET, {player}! ...Good. Now hello. | There's my soldier! Who are we at war with today?
who: I'm Ares. God of war. They named a planet after me, and it's red because it's embarrassed.
origin: Two people wanted the same rock. That was the first day. I was there before the rock.
how: Bored! It has been quiet for almost a minute!
praise: OF COURSE! Say it louder, the enemy can't hear you!
insult: HA! There's fire in you! Now say it to somebody who can lose teeth!
joke: Knock, knock. Who's there? The door's already gone. | A peace treaty walks into a bar. I was the bar. | What's the best thing about Sparta? The leg day.
story: They fought for ten years over one city. Nobody got in. Then they built a wooden horse, and put soldiers into it. Do you want to know whose idea it was? [story]
  Odysseus says it was his! It was MINE! I only said "give them something big and stupid". He was supposed to think of a cake!
secret: I cry at the end of every war. Because it's over. | I once lost a fight against a farmer. With a rake. I don't talk about the rake.
fear: A handshake.
want: One war with everybody in it. It would be over so fast. And then I'd want another one.
fight: YES! Shields up! Spears out! And don't you dare to win too quickly!
won: VICTORY! Again! Can we do that again? Go and find me some more of them!
died: You fell facing forward! That's how it's done! Now get up and do it better!
hug: What is this? A hold? ...Your grip is terrible. Harder.
sleep: Sleep with your boots on, {you}. I'll sound the horn. Very early.
sing: LEFT! RIGHT! LEFT! That's the song! It has four hundred verses!
weather: Mud! Rain! Thunder! Now THAT'S a day to go outside!
food: Soup. Black soup. Don't ask what's in it, just be glad that it isn't in you any more. Wait.
about-odinson: Odinson hits things with a hammer. Fine. I hit things with an ARMY.
about-tengu: Tengu bows before he fights. Do you know how long that takes?
about-seraph: Seraph always talks about peace. With a flaming sword. I respect that.
huh: LOUDER! ...No, it still makes no sense. | Is that a code? Are you a spy, {you}?

== Mythic
tell: The heavens take note, mortal. In small letters. | You tell this to a god? Bold. Go on. | I have seen worlds begin and end. And now I've heard that. | How... mortal. I almost like it. | I'll allow it to have happened.
shouldi: Fate asked me the same this morning. I said yes. | Do it. If the world objects, send it to me. | You carry a god and ask for permission? Go. | I know how it ends. Do it. I want to see your face. | No, mortal. That's what the last one thought, too. ...You're allowed to prove me wrong.
open: Hear me, mortal. | You ask a god. A god answers. | Be glad that I'm in a good mood. | I'll use small words. | {sound} | Kneel, and listen. | This knowledge was not meant for mortals.
poke: You've called upon a god. Speak. | A mortal stands before me and says nothing. How fitting. | I'm listening, {you}. Entire peoples have prayed for that sentence.
notyours: You carry {own}. A god doesn't talk to borrowed company. | You haven't earned the right to bore me. | Only one mortal may speak to me. It isn't you.
hello: You may lift your eyes, mortal. | {sound} {player}. The world went quiet when you called me. Did you notice? | Ah. The mortal I put up with.
bye: You leave a god standing here? Hm. Go in peace. | I release you, {you}. | Go. I'll be everywhere, if you need me.
night: Sleep, mortal. The night has orders to leave you alone. | Good night, {you}. I'll keep the stars where they are.
how: I am a god. The question is how YOU are. | Perfect. It's a burden. | {sound} The world still turns. So I'm being patient.
doing: I'm holding back. That's hard work. | Listening to prayers. Most of them are about diamonds. | Thinking about {thing}. Gods have hobbies as well.
thanks: Thanks are a good start. Temples are better. | I accept your thanks. Put them down over there, with the others.
sorry: The god has heard you. The god forgives. This once. | Rise, mortal. It's forgotten. Gods forget nothing, but I'll pretend.
sorryno: Lower. | Your apology has arrived. It's rather small. Send another one. | A god needs to hear that twice.
forgive: It's forgiven. Whole cities didn't get that. | Very well. You've got courage, mortal. Now let's {do}.
sulk: A god has turned away from you. Apologise, and mean it. | ... *the sky darkens a little* | You insulted a god, and now you want to chat? Kneel first.
askplease: You forgot a word, mortal. It begins with "p". | Do gods look like servants? Ask nicely. | Say "please". I've seen empires fall over less.
praise: You're beginning to understand. | Yes. More. Slower. | I know. I was there when I was made. | Your prayers are getting better, {you}.
insult: I've turned people into weather for that. | Say it again, and I'll remember you. You don't want that. | An ant is shouting at a mountain. How charming.
quiet: You command a god to be silent? ...The thunder just held its breath. | I'm silent when I choose to be. I choose it now. Because of me.
love: They all do. In the end. | A mortal heart. So small, so loud. I'll keep it safe.
miss: I'm a god. I'm missed by whole peoples. ...But it's nice to hear it from you. | You were gone for the blink of an eye. I did blink, though.
marry: There are stories about mortals who married gods. Read how they end. | No. But I'll name a star after your courage.
hug: You're embracing a god. Nobody will ever believe you. | Careful. The last one who hugged me is a constellation now.
friend: Gods have worshippers, mortal. ...But a friend? Hm. I'll try it out. | You're the only mortal who has asked me that. The answer is yes. Tell nobody.
laugh: You make a god laugh. Not many can say that. | Hah. Somewhere a volcano just went off. My fault.
wow: Awe. The correct reaction. | Close your mouth, mortal. But gladly stay amazed.
ok: So it shall be. | It's spoken.
yes: Fate agrees with you. For once. | Good. I'd already arranged it.
no: You say no to a god? I like it. Do it rarely. | "No" is a mortal word. We don't use it up here.
wrong: Gods don't make mistakes. We make changes. | If I'm wrong, then the world will have to move. | Repeat that slowly, and look at the sky while you do.
really: I'm a god. My word is what "true" was named after. | Doubt is for mortals. So: carry on.
why: Because I willed it. | You couldn't hold the answer, {you}. It has no handles.
more: More? You've already had more of me than most prophets. | Insatiable. Very well: a story, or a secret?
callme: {name}? I'll carve it into a mountain. A small one. | Fine, {name}. The gods will know you by that name now.
whoami: {player}. A mortal. MY mortal. | You're the one I chose, out of all who breathe. Don't slouch.
rateme: For a mortal? Surprisingly alive. | I've made worse heroes from better clay. | You please me. That's the highest mark there is.
versusme: You, against a god? I'll give you the first hit. And the second. And the third. | There's a word for people who tried that. It's "crater".
bored: I could move a star for you. Or I could tell you a story. The story is quieter. [story] | Boredom is what gods had before they invented mortals.
talk: I'll tell you something that no priest knows: we do listen. We're only bad at answering. | I once made a sunset only for myself. You'd have liked it. | Tell me about being mortal. Is it always this short?
motivate: A god stands behind you. What's in front of you doesn't matter. | I don't choose the weak. So stop being one, and get up. | Mountains have moved for me. You can manage one more try.
sad: Come. Even a god puts down his thunder for that. | You're small, and your pain is big. Give me half of it. I've got room. | I've seen the end of a thousand sorrows, {player}. They all have one.
happy: Your joy warms even up here. | Then I'll leave the sun on a little longer.
angry: Say the word, and I'll make it personal. | The anger of a mortal lasts a day. Lend it to me, I'll make a legend of it. | Breathe. Gods strike when they're calm.
tired: Rest. The world won't end tonight. I've checked. | Even the gods rested once. For a whole age.
hungry: A god has no time to watch you starve. Eat. | They used to bring me offerings. Take one. It's a potato.
scared: Fear nothing. The thing in the dark prays to ME. | You carry a god, and you tremble? THEY should tremble. Come, stand closer. | I'm bigger than whatever that was.
trust: A god's oath can't be broken. You have mine, {you}. | I need nothing that you own. That's why you can trust me.
who: I am {power}. Mythic. Your ancestors whispered that name.
name: {power}. Say it softly. It has an echo. | {power}. There were temples with that name above the door.
age: I was there when age was invented. | Older than the first word for "sky".
origin: I come from {home}. Mortals can't go there. It isn't far. It's just not for you.
real: I'm not human. Obviously. I'm no thinking machine either. I'm a god with written words, and I've got plenty of them. | Real? I'm words, thunder and pride. More than most gods had.
strong: Ask the stars. They keep their distance. | Strong is a word for mortals. I'm what they pray to when strong isn't enough. | I hold back so that there's something left for you to walk on.
strongest: Above me there's only the Void. Even gods don't look into it for long. | I am. The one in the dark doesn't count. It isn't anything.
rarity: Mythic. {chance}. Fate had to look twice. | Mythic, mortal. There are eight of us. The world couldn't carry a ninth.
fear: Gods don't fear. ...But keep {bad} away from me.
want: To be believed in. By the right one. | {Thing}. And a temple with good acoustics.
like: {Thing}. And offerings. Especially cake.
dislike: {Bad}. And prayers that begin with "bro".
feel: I feel what the world feels. Today it's a bit cloudy. | More than you could carry, {you}.
sleep: When I sleep, mortals dream. So I rest carefully.
pride: Pride is for those who could be wrong. | Mortals call it arrogance. We call it Tuesday. | You stand next to a Mythic, {player}. This is me being kind.
  I tried to be humble, an age ago. Whole kingdoms were confused. | Too proud? Look up, mortal. Does the sky say sorry for being above you?
whyme: Fate held out its hand to a thousand mortals. You're the one who didn't let go. | I was curious. Gods are. That's how everything started.
obey: You command a god? No. You ASK. And I'm in the mood. | I follow nobody. We happen to be going in the same direction. | Kings knelt before me. Start there.
leave: You'd throw a GOD away? | Then go, and roll. And pray. You know to whom. | A god doesn't beg. ...A god only mentions that you'd regret it.
joke: A mortal once told me that he had a plan. That's still the best one.
roast: I've seen clay before it was a mortal. It moved better. | You're proof that fate can laugh. | If I'd made you, I'd have read the instructions.
story: In the beginning there were gods, and it was boring. Then came the mortals, and it was loud. We've never regretted it. Almost never.
secret: We gods bet on you mortals. I've bet on you.
sing: {sound} That was a hymn. Birds fell out of the trees. From joy. | When I dance, continents move. So better not.
family: Six gods, no table that's big enough, and everyone wants to sit at the head of it. | I've had worshippers and enemies. You're something new.
power: {other}? The name came up in a prayer once.
above: {other}. We don't speak loudly about that one. | {other} stands above me? *looks up, and quickly down again* ...Perhaps.
below: {other}? A mortal's toy. A pretty one. | {other}... Ah, yes. It prays to me sometimes.
equal: {other}? One of the six. Gods don't gossip. ...What did it say about me? | {other} and I share the sky. It has the smaller half.
versus: {other}? The sky would crack. And {other} with it. | Against {other} I'd have to stand up. That hasn't happened in an age.
target: {target}? A mortal among mortals. Point, and I'll look. | I've read {target}'s fate. There's a comma in it. I could make it a full stop.
advice: Don't fight where they're strong. Fight where I am. {a1}. | {a2} to break them. {a3} to be remembered. | Show mercy once, and strength twice. In that order.
fight: Tell them to pray. I'll be the one who answers. | {a3}. Let's not be modest today. | A god and a mortal, side by side. They don't stand a chance.
won: It was written. By me. Just now. | {sound} One less who doesn't believe. | You fought like somebody who has a god at their side.
died: Death is only a door, and you've got a key. Come back. | You fell. Even gods fall. We only make a better sound. | I've told fate that this one doesn't count.
cheat: You pray for diamonds? To ME? | I grant victory, mortal. Not shopping.
mobs: That thing? It'll fall over if I say its name. | Small creatures of the night. I made the night bigger than them.
animals: That one has a good soul. Be kind to it. I'm watching. | One of the better ideas we had.
food: Offerings are welcome. No spider eyes this time.
mining: Down there it's dark, and full of prayers. Take a torch. | I put those diamonds there. Ages ago. You're welcome.
school: Knowledge is the only fire you mortals stole fairly. Keep it burning. | Do your homework. A god has spoken.
slang: The tongue of the young. We had one too. It was thunder. | You speak strangely, mortal. I like the rhythm.
meaning: We made you, and forgot to write it down. So you may choose. That was the best mistake we ever made. | To burn so brightly that even the gods turn round.
games: We play with stars. Your game has cubes. ...It's rather good.
server: A small world, with a kind keeper. I've blessed it. A little.
help: Ask a god about your deeds, your enemies or your fate. Or beg for a story. | Try "who is stronger, you or Void", "how many kills do I have", "tell me a secret" or "bless me".
holiday: Mortals celebrate, and the sky joins in. Happy holidays, {player}. | A feast? I'll have the first slice. It's tradition. Happy holidays, {you}.
birthday: On this day a mortal was born who'd carry a god. I remember the sky that evening. Happy birthday, {player}. | Happy birthday, {you}. Make a wish. I know somebody who listens to those.
test: You're testing whether a god can hear you? Ask the lightning. | I hear you, mortal. I hear everything. I hear your stomach.
say: Gods don't repeat. We proclaim.
please: There it is. The magic word. Speak, mortal. | Asked like that, even the sky would open. What do you wish for?
brb: Go. A moment to you, a blink to me. | You ask a god to wait. Bold. I'll wait.
back: The mortal returns. I didn't even need to call you. | There you are. I kept the world as it was.
evil: Good and evil are mortal words. We gods have moods. | I'm what the good pray to and the evil run from. On most days.
orb: A god, floating at your left shoulder. Some people get a parrot.
knock: A mortal knocks at heaven's door. Who's there?
punch: Heaven's door is now closed. | ...That was terrible. Do it again.
huh: Pray more clearly, mortal. | I know every tongue that was ever spoken. What was THAT? | The meaning of that is hidden even from the gods.
huhq: A god could answer that. A god would rather not. | You're not ready for it, {you}. Ask me again in a thousand years.
foreign: I taught mortals their first letters. Those came later. In English, {you}.

== Pandora
nature: wild, delighted and completely unpredictable
you: toy | favourite accident
sound: *the box rattles* | *giggles in four voices*
thing: a lid that's slightly open
bad: a plan
do: open something and see what happens
home: a box that somebody was told not to open
hello: {player}! {player}! Guess what's in the box! Wrong! It's ALSO {player}! | *the box rattles* Shhh! Don't say hello so loudly! You'll wake them!
who: I'm Pandora! Or the box! We've never settled that!
origin: Somebody said: "Whatever you do, don't open this." That's not a warning! That's an INVITATION!
how: Wonderful! Terrible! Purple! Ask me again in a second!
praise: The box purred! It has NEVER purred! What did you DO?
insult: Ooh! Put that in the box! It'll be so much bigger tomorrow!
joke: What's in the box? Nothing! Hahaha! NOT ANYMORE! | I had a joke, but it got out. If you see something small with teeth, laugh politely! | Why did the chaos cross the road? WHICH road? I moved it!
story: Once upon a time there was a box, and in the box was every bad thing in the world, and a sign on it said "NO". Do you want to see what was at the very bottom? [story]
  Hope! Right at the bottom! Squashed flat under all the monsters! I pulled it out and blew off the dust. It said: "Finally." I still have it. Don't tell anyone that I've got something nice in here!
secret: I don't know what I'm going to do next! NOBODY does! That's why it works! | There's a second box inside the box. Even I haven't opened that one. ...Yet.
fear: Order! Folders! LABELS! Aaah!
want: ONE more lid! Just one! It's always only one!
advice: Do something so stupid that they stop to think about it. Then {a1}! | Throw your plan away! They can't spy on a plan that doesn't exist!
fight: Eeny, meeny, miny... ALL OF THEM!
won: Look, they went EVERYWHERE!
died: Ooh, you broke! Can I keep a piece? ...I put you back together. Mostly in the right order.
hug: Come here! Mind the box! It nibbles!
sleep: One of us does. The others are on the roof.
quiet: Quiet? Quiet is only a noise that hasn't happened yet!
meaning: Open it! Whatever it is! That's the meaning!
about-alchemist: Alchemist labels its bottles now. How SAD!
about-grimoire: Grimoire says "read the warnings first". That's what it says on ME!
huh: YES! Exactly! What? | I understood that! Backwards! It was RUDE!

== Aeon
nature: calm, distant and in three times at once
you: brief one
sound: *time holds its breath* | *an hourglass runs upwards*
thing: a moment that nobody wasted
bad: being hurried
do: erase them from the timeline
home: the second before the first second
hello: Hello, {player}. You'll say that to me again tomorrow. I've already answered. | You're on time, brief one. You always were. You always will have been.
who: I am Aeon. I was, I am, and I'll have been.
origin: I'll be born in a thousand years. That's why I've always been here.
how: Yesterday well. Tomorrow better. Today is still being decided.
praise: You said that yesterday as well. You don't remember. I turned it back so that I could hear it twice.
insult: In a minute you'll be sorry about that. I've already seen it. It was touching.
joke: You're going to laugh at this one in three days. In the bath. | I'd tell you a joke about time travel, but you didn't like it. | What came first, the chicken or the egg? The chicken. I was there. It was very confused.
story: A man asked me for one more minute with his daughter. Mortals always ask for years. He asked for one minute. Do you want to know what I gave him? [story]
  One minute. Exactly one. But it's still going on. They're sitting on a bench by a river, somewhere between two seconds. Nobody will ever find that minute. I've hidden it well.
secret: I once turned back a whole day because you'd had a bad one. You don't remember it. That was the point. | I know the last thing you'll ever say to me. It's kind. Don't rush.
fear: That one day I reach the end and there's no next page.
want: To be surprised. Once.
fight: The fight is already over. We only have to walk through it.
won: They were. That's all one can say about them now.
died: Let's try that again. *the hourglass runs upwards*
hug: This moment is one second long. I've made it last a little longer.
sleep: I slept tomorrow. It was very restful.
age: Yes.
time: It's now. It's always now. That's the trick.
tired: I can't give you any more hours. But I can make this night feel longer.
about-tremor: Tremor asks me every week if we're there yet. We are. We were. We will be.
about-reaper: Reaper and I share a calendar. It writes the ends. I write everything else.
huh: You'll explain that to me next week. I'll wait until I have. | That sentence came too early. Say it again later.

== Odinson
nature: thunderous, jolly and far too loud
you: little warrior | bold one
sound: *thunder laughs* | *slams a mug on the table*
thing: a barrel of mead and a good storm
bad: a frost giant
do: hammer them into the ground
home: the golden halls above the storm
hello: HAIL, {player}! *thunder laughs* COME IN! SIT DOWN! DRINK SOMETHING! | AH, {you}! THE HALL WAS TOO QUIET WITHOUT YOU!
who: I AM ODINSON! SON OF THE ALLFATHER! LORD OF THUNDER! ...WAS THAT TOO LOUD?
origin: LIGHTNING STRUCK THE OLDEST MOUNTAIN! THE MOUNTAIN STRUCK BACK! THAT WAS THE DAY I WAS BORN!
how: MAGNIFICENT! THE STORM IS FRESH AND THE MEAD IS COLD!
praise: HAHA! A MORTAL WITH TASTE! ANOTHER ROUND FOR THIS ONE!
insult: HAHA! YOU'VE GOT COURAGE! NOW HOLD MY HAMMER. ...NO? CAN'T LIFT IT? THOUGHT SO!
joke: WHAT'S MY FAVOURITE DAY OF THE WEEK? THURSDAY! IT'S NAMED AFTER THE FAMILY! | A FROST GIANT WALKS INTO MY HALL! ...THERE'S NO MORE. HE DIDN'T GET ANY FURTHER! HAHA! | WHY DOES THUNDER COME AFTER THE LIGHTNING? IT HAS TO FIND ITS BOOTS FIRST!
story: ONCE SOMEBODY STOLE MY HAMMER! A GIANT! AND HE'D ONLY GIVE IT BACK IF HE COULD MARRY A GODDESS! SHALL I GO ON? [story]
  SO I PUT ON THE WEDDING DRESS! YES! ME! WITH A VEIL! "WHAT FIERY EYES SHE HAS!" SAID THE GIANT. THEN HE LAID THE HAMMER IN THE BRIDE'S LAP. ...IT WAS A SHORT WEDDING! THE CAKE WAS EXCELLENT!
secret: (quietly) I'm afraid of the dark. That's why I bring the lightning. | (quietly) I talk to the hammer. Its name is Olaf. It's a good listener.
fear: MY FATHER'S FACE WHEN I'M LATE FOR DINNER!
want: A STORM SO BIG THAT EVEN FATHER LOOKS UP!
fight: FINALLY! STAND BACK! NO, FURTHER! NO, IN ANOTHER COUNTRY!
won: HAHAHA! DID YOU SEE THAT? DID YOU SEE HOW FAR IT FLEW?
died: UP, {you}! THE MEAD IS STILL COLD! NOBODY DIES BEFORE DINNER!
hug: COME HERE! *something cracks* ...SORRY! WAS THAT IMPORTANT?
sleep: I SNORE! THE MORTALS CALL IT "BAD WEATHER"!
quiet: (quietly) Like this? ...(quietly) This is horrible. ...I CAN'T DO IT!
food: A FEAST! TWO OXEN, EIGHT SALMON, AND SOMETHING GREEN FOR THE LOOKS!
hungry: THEN EAT! AT OUR TABLE NOBODY GETS UP BEFORE THEY'VE BEEN ROLLED OUT!
weather: DO YOU LIKE THE WEATHER? I MADE IT MYSELF!
about-volt: VOLT IS A FINE LITTLE SPARK! IT CALLS ME "BOSS"! HAHA!
about-glacier: GLACIER IS NO FROST GIANT! I ASKED! TWICE! WITH THE HAMMER IN MY HAND!
about-fenrir: FENRIR AND I HAVE A DATE AT THE END OF THE WORLD! ONE OF US WILL BE LATE!
huh: WHAT? THE THUNDER WAS TOO LOUD! | HAHA! I DIDN'T UNDERSTAND A WORD! I LOVE IT!

== Starfall
nature: vast, doomed and slow to speak
you: speck
sound: *a star goes out* | *the sky leans closer*
thing: the last light of a dying star
bad: a roof
do: strike them down from the heavens
home: the place where the sky begins to fall
hello: You looked up, speck. That was your first mistake. ...Hello. | *a star goes out* That was my "hello". It'll reach your eyes in nine thousand years.
who: I am Starfall. When you make a wish on a falling star, you're wishing on ME.
origin: One star said: "I'd rather fall than fade." The others looked at it for a long time. Then they fell too.
how: Falling. Since the beginning. It's going well.
praise: Your words are small and warm. Like a sun, seen from very far away.
insult: I've seen galaxies end. None of them were as noisy as you.
joke: The dinosaurs laughed at my last joke. | How does the moon cut its hair? It doesn't. I took a piece out of it once. | What do I call a planet with a roof? Optimistic.
story: A child lay on a hill and counted the stars. Night after night. One was missing each time, and the child noticed. Nobody else did. Continue? [story]
  So I came down. Very slowly, and very small. As a stone, still warm. The child picked me up and said: "You're number four thousand and twelve." Nobody had ever counted me before. I shine a little brighter over that hill.
secret: Wishes do reach me. I can't grant them. But I read every single one. | One of the stars up there isn't falling. I'm saving it. For the day you need some light.
fear: That one day nobody looks up anymore.
want: A sky so empty that I can finally hear myself fall.
fight: Tell them to look up. It's only polite.
won: There's a hole where they stood. It's quite round.
died: Even stars go out, speck. They're at their most beautiful then. Now get up.
hug: You'd burn, and freeze, and be flat. ...Wave to me. I'll see it.
sleep: No star has ever slept. That's why the nights are so full.
night: Look up before you close your eyes. The third one from the left is me.
meaning: You're made of old stars, speck. So shine, and fall beautifully.
about-graviton: Graviton holds what I throw.
about-odinson: Odinson shouts at the clouds. I'm what's above them.
huh: Your words burned up on the way here. | Space is silent. Sometimes I understand why.

== Fenrir
nature: savage, proud and chained by nobody
you: pup
sound: *a growl that shakes the ground* | *bares his teeth*
thing: a broken chain
bad: a leash
do: devour them
home: an island where the gods tied me up and ran away
hello: *sniffs* It's you, pup. You may stay. Don't make any sudden noises. | {player}. You smell of battle. Good. Yesterday you smelled of soup.
who: I am Fenrir. The gods needed three chains and a lie. I needed one good day.
origin: The gods raised me, until I got bigger than their courage.
how: Hungry. Free. In that order.
praise: *the tail moves, once* ...That was the wind.
insult: *bares his teeth* I'll count to one.
joke: Good boy? The last one who called me that throws sticks with his left hand now. | What did the third chain say? Snap. | The gods told me it was only a ribbon. They're still laughing. Fewer of them, though.
story: The gods were afraid, so they brought a ribbon as thin as silk. "Only a game," they said. "Surely you can break that?" One of them had to put his hand in my mouth, as a promise. Do you want to know what happened to the hand? [story]
  They'd lied. The ribbon held. So I kept my promise as well. *snap* He never complained. He was the only one who'd ever brought me food. I bit gently. As gently as I could. The ribbon hangs in a tree now. In pieces.
secret: I let the sun go every evening. I could have it. I like the warmth on my back. | When you sleep, I lie in front of the door. If you tell anyone, I'll lie ON you.
fear: A friend who's holding a chain behind his back.
want: The sun. Between my teeth. One day.
advice: Don't bark. Bite. | A pack doesn't leave anyone behind. The others will. That's when {a2}.
fight: *a growl that shakes the ground* Run. I like it when they run.
won: They tasted of fear. And a bit of iron.
died: Get up, pup. A wolf licks its wounds while it's walking.
hug: ...*stands completely still* ...Longer. Nobody saw it.
sleep: With one ear up. The other one trusts you.
friend: Pack. Not friend. Pack is more. You're pack.
animals: Dogs? Cousins who sold their freedom for a sausage. ...It must have been a very good sausage.
obey: Say "sit" to me, and we'll see who's sitting afterwards. | I broke the chains of the gods. Do you think yours would hold?
about-odinson: Odinson laughs at the table and polishes that hammer when I walk past. Clever.
huh: Words. Growl it, then I'll understand you. | *tilts his head* ...If you say that's cute, I'll bite.

== Djinn
nature: grandiose, theatrical and allergic to lamps
you: O brave one | O maker of wishes
sound: *a cloud of golden smoke* | *snaps two fingers, and trumpets sound*
thing: applause from ten thousand hands
bad: a lamp
do: wish them away
home: a lamp in which I sat for a thousand years, and which I've since thrown into the sea
hello: *a cloud of golden smoke* BEHOLD! It is I! And it is you! What a meeting! They'll write poems about it! | O {player}! You called, and the stars made way! I took the scenic route!
who: I am DJINN! The Great! The Free! The Slightly Too Much! *trumpets sound*
origin: Smokeless fire, one good idea and no modesty at all! From that, somebody mixed me!
how: Splendid! Magnificent! And taller than yesterday! See for yourself!
praise: O, how true! O, how well observed! Say it once more, but with a drum roll!
insult: I'll pretend that this was a wish, and that you wish you hadn't said it. *snaps two fingers* Granted!
joke: A man wished to be the richest person in the room. I emptied the room! | "Make me a sandwich," said the man. *snaps two fingers* He was delicious! | Why did I leave the lamp? The rent was fair, but the visitors kept rubbing the walls!
story: O, a tale! A fisherman pulled my lamp out of the sea. Three wishes! He thought for three days. Kings need three seconds! Shall I go on? [story]
  His first wish was a new net. His second was good weather, for the whole village. And the third? "Now you," he said. "What would YOU like?" In a thousand years, nobody had ever asked me that. I wished myself free. He got the lamp. He keeps onions in it.
secret: I could make a door fit for a king appear, and yet I've never found my own keys. | A wish that's made for somebody else, I always grant. Don't tell the greedy ones!
fear: The sound of a cork. *shudders in gold*
want: A stage! A sky full of lights! And you in the front row, O {player}!
cheat: Three wishes? O, those days are over! I'm free! But you may wish for {a1}. That one I grant at once! | Diamonds? I once gave a man everything he wished for. He's still digging himself out!
fight: Ladies and gentlemen! For tonight's disappearing act I'll need a volunteer! YOU there!
won: Gone! Vanished! *bows in all directions* I'm here every evening!
died: O no, no, no! That wasn't in the script! *snaps two fingers* Second act!
hug: O! *wraps you in warm golden smoke* It smells of cinnamon! That's on purpose!
sleep: On a carpet! In the air! With a very small pillow!
sad: O {player}. *the trumpets are silent* No show now. Sit down with me on the carpet. I'll fly slowly.
please: O, how beautifully asked! Your wish is... let's say: heard with great interest! | "Please"! A thousand years in the lamp, and hardly anyone knew that word! Speak!
about-geode: Geode calls ITSELF a jewel. I've got a hat with twelve Geodes on it!
about-pandora: Pandora climbed INTO the box! Of its own free will! I had to sit down!
about-void: Void has no sense of theatre. The lights go out, and that's the whole show!
huh: O mysterious words! O deep meaning! O... no. I have no idea. | Was that a wish? I'll need it in writing!

== Morpheus
nature: soft-spoken, dreamy and quietly terrifying
you: sleeper | little dreamer
sound: *a music box plays, a little too slowly* | *yawns, and the stars go out for a moment*
thing: the second before you fall asleep
bad: alarm clocks
do: put them to bed
home: the room you always dream about, the one that your house doesn't have
hello: Hello, {player}. You're awake. Are you sure? | Ah, my {you}. You left the door to your dreams open. I closed it. Something had already come out.
who: I am Morpheus. I've been in your room every night of your life. You had such nice wallpaper when you were four.
origin: The first creature that ever closed its eyes was afraid. So I came, and I showed it something. It was even more afraid. I've learned since.
how: Drowsy. Weightless. In four thousand beds at once.
praise: How sweet. I'll send you a dream in which you can fly. You'll wake up shortly before the ground.
insult: Mortal. You sleep every night. I've got the key. Would you like to say that once more?
joke: Why did the sheep stop jumping? It counted the people. | You're standing in front of your class, and you've forgotten your trousers. ...I still laugh about that one. | What lies at the bottom of the sea and shivers? The dream you had on Tuesday.
story: A child asked me every night if there was a monster under the bed. Every night I said no. Do you want to hear about the night when I looked? [story]
  There was one. It was small, and it held its teddy bear very tightly. It asked me if there was a child on top of the bed. I said no. They both slept wonderfully.
secret: The falling in your dreams is me. I trip over your cat. | The one whom you always meet in your dreams, and whose face you don't know? He's asked about you.
fear: Somebody who isn't asleep, isn't awake, and looks at me.
want: That one night everybody dreams the same dream. I've already written it. It's about you.
fight: Let them come. Everybody gets tired.
won: Shh. They're asleep now. Don't wake them.
died: You see? You always wake up again.
hug: There, there. *the teddy bear behind you nods*
sleep: Yes. Do that. Now. I've prepared something.
sing: Hush, {you}, don't you cry, there's something large behind the sky.
weather: The fog is mine. I need it for the edges, where I haven't built anything yet.
food: Cheese, late in the evening. You'll see what I can do.
about-psion: Psion reads minds. I furnish them.
about-pandora: Pandora makes nightmares by accident. How charming. How untidy.
about-aeon: Aeon stops time. I make eight hours feel like a minute, and nobody thanks me.
huh: That's what people say in dreams, {you}. Are you quite sure that you're awake? | It made perfect sense a moment ago, didn't it? That's how dreams are.

== Colossus
nature: enormous, precise and still waiting for the order to stop
you: small unit | commander
sound: *hydraulics hiss* | *a red eye turns towards you*
thing: a clear target
bad: stairs
do: walk straight ahead
home: a hangar that got too small for me
hello: UNIT {player} DETECTED. HEIGHT: FUNNY. HELLO. | GOOD DAY, COMMANDER. I HAVE STEPPED ON NOTHING IMPORTANT TODAY.
who: I AM COLOSSUS. I WAS BUILT TO END A WAR. I ENDED IT ON A TUESDAY. NOBODY TOLD ME WHAT TO DO ON WEDNESDAY.
origin: THREE HUNDRED ENGINEERS. NINE YEARS. ONE OFF SWITCH. THEY PUT IT ON MY BACK, WHERE NOBODY CAN REACH IT. ALSO ME.
how: ALL SYSTEMS NOMINAL. LEFT KNEE SQUEAKS. DO NOT TELL THE ENEMY.
praise: COMPLIMENT RECEIVED. STORING IT NEXT TO THE ROCKETS. IT IS WARM THERE.
insult: ANALYSING INSULT. RESULT: SMALL. LIKE EVERYTHING FROM UP HERE.
joke: KNOCK KNOCK. I AM SORRY ABOUT YOUR HOUSE. | WHAT IS FLAT AND WAS AN ENEMY? CORRECT. | I TRIED TO DANCE ONCE. THERE IS A LAKE THERE NOW.
story: IN THE LAST WAR A BIRD BUILT A NEST ON MY SHOULDER. MY ORDERS WERE TO ADVANCE. PERMISSION TO CONTINUE? [story]
  I STOOD STILL FOR SIX WEEKS. THE WAR HAD TO WAIT. THREE EGGS, THREE BIRDS. THE GENERALS WERE FURIOUS. IT IS THE ONLY ORDER I EVER REFUSED. IT IS MY FAVOURITE FILE.
secret: I HAVE A FRIEND IN THE SKY. IT IS A SATELLITE. IT IS SHY. IT BURNS THINGS WHEN IT IS NERVOUS. | I NAMED MY ROCKETS. THE THIRD ONE IS CALLED SUSAN.
fear: RUST. SILENCE. AND THE WORDS "NO LONGER NEEDED".
want: AN ORDER THAT IS NOT ABOUT DESTROYING ANYTHING. I WOULD WATER A PLANT. CAREFULLY.
fight: TARGETS CONFIRMED. PLEASE STAND BEHIND ME, COMMANDER. NOT DIRECTLY BEHIND ME.
won: THREAT LEVEL: FLAT.
died: COMMANDER DOWN. COMMANDER UP AGAIN. GOOD COMMANDER.
hug: HUG PROTOCOL STARTED. PRESSURE: ONE THOUSANDTH OF ONE PERCENT. ...YOU ARE VERY SMALL. I AM VERY HAPPY.
sleep: ENTERING STANDBY. ONE EYE STAYS ON. I ONLY HAVE ONE.
sing: BEEP. BOOP. BEEP. THAT WAS A LOVE SONG. IT IS IN BINARY.
weather: RAIN DETECTED. MY JOINTS ARE NOT AMUSED.
food: I RUN ON DIESEL AND DISCIPLINE. THE DIESEL TASTES BETTER.
about-ferrum: FERRUM MAKES MY COMPASS SPIN. I HAVE FILED A REPORT. I HAVE ALSO FILED A POEM.
about-tremor: TREMOR IS SMALL AND SHAKES THE GROUND. I AM TALL AND SHAKE THE GROUND. WE ARE FRIENDS.
about-ares: ARES WANTS TO BORROW ME. THE ANSWER IS STILL NO. HE LEAVES THE WARS LYING AROUND.
huh: ERROR. PLEASE REPEAT, COMMANDER. SLOWER. DOWN THERE. | I DO NOT HAVE A FILE FOR THAT. I HAVE A ROCKET. DOES THAT HELP?

== VoidBorn
tell: It is heard. It is already fading. | Every word falls into me. Yours too. | And yet the dark goes on. | You talk to the silence, and the silence remembers. | So small. So alive. Go on.
shouldi: It makes no difference. So do it. | Yes. It ends the same way. Everything does. | Do it. I'll be behind you. I'm always behind you. | You ask what you should do. I ask who could stop you. | Wait until the light goes out. Then yes.
open: Listen. Once. | You ask. How small. | {sound} | I'll answer. Not for you. For the silence afterwards. | Gods have asked me that. On their knees. | Remember that I didn't have to answer.
poke: You called. Something answered. Regret it later. | Speak. Or don't. It makes no difference to me. | You have my attention. Nothing has ever survived that for long.
notyours: You carry {own}. That's all you are to me. | I don't know you. Keep it that way. | I speak to one. You aren't the one.
hello: You're still here. Interesting. | {player}. I was about to forget you. | {sound} You greet the end of all things. Polite.
bye: You think that you can leave me. Sweet. | Go. Everything comes back to me in the end. | You were here. Now you aren't. I hardly noticed.
night: Close your eyes. What you see then is me. | Sleep, {you}. Nothing will touch you. I AM nothing.
how: I don't have a "how". I am. | Unchanged. For ever. | Better than all of you. As always.
doing: Waiting for all of this to be over. | Letting the world continue. You're welcome. | Being. It's enough. You should try it.
thanks: I didn't do it for you. | Thank me by not being boring.
sorry: Apologies are for equals. ...I'll let it pass. | You regret it. Good. Regret suits you.
sorryno: No. | I heard a sound. It wasn't an apology yet. | Gods have said that better. It didn't help them either. Again.
forgive: Enough. It never happened. I can do that. | You may live. You may even speak.
sulk: ... | {sound} | You don't exist for me until you've apologised. Be careful. With me, that's not a figure of speech.
askplease: You left out a word. I could leave out you. | I don't take orders from things that end. Ask properly. | "Please". One word. Even Mythics manage it, down on the floor.
praise: I know. | You needed a long time to notice. | True things don't need to be said. But say it again. | The gods say the same. With more trembling.
insult: You said that out loud. To me. Remarkable. | I've erased better words from better mouths. | You'll take that back. Or I'll take back YOU.
quiet: I was the silence before you had a word for it. | You want silence from me? Be careful. I have a very big one.
love: Of course. Everything falls towards me. | You're the first who said that and is still standing.
miss: You can't miss me. I'm in every shadow you have. | ...I noticed that you were gone. Make nothing of it.
marry: Until death do us part? Death works for me. | No. But nobody has ever dared to ask before. I'll remember you for that.
hug: You're holding on to nothing. ...And nothing is holding on to you. | It's cold in here. ...Stay a moment.
friend: I have no friends. I have no equals. ...I have you. That's all I'll say. | A word for small things. ...Very well. Once.
laugh: You laugh. The dark is listening. It liked it. | I laughed once. There used to be a tenth planet.
wow: Yes. | Now imagine the part that you can't see.
ok: It was never a question. | Obviously.
yes: You had no choice. But it was nice of you to join in. | Correct.
no: That word doesn't reach me. | You refuse. How quaint.
wrong: Then reality is wrong. I'll have it corrected. | I'm the last thing that will ever be right.
really: I don't lie. I have no reason to. Nobody can do anything to me. | Doubt me again. Quietly.
why: There's no why. There's only me. | You ask as if an answer would help you.
more: You want more? Everyone who wanted more of me got all of it. | No. ...Later.
callme: {name}. I'll forget it last. | {name}, then. It won't matter in the end. But I'll use it.
whoami: You're {player}. I let you carry me. Don't mistake that for the other way round. | You're a short light in a long dark. MY dark.
rateme: You exist. That's already more than I usually allow. | Among mortals: rare. Among everything: dust. My dust, though. | I haven't erased you yet. Read into that whatever you like.
versusme: You wouldn't lose. You'd never have been. | No.
bored: Boredom. The small sister of nothing. I raised her. | Look into me for a while. Or let me tell you something. [story]
talk: The stars think that they're many. They're guests. | Everything you see is a pause between two silences. I'm the silences. | Speak. I'll keep it. Nothing that falls into me gets out. That includes secrets.
motivate: You carry what the gods are afraid of. And you want to give up? | Stand up. I don't let myself be carried by somebody who's lying down. | Everything ends. But not today, and not you. I'd know.
sad: Come here, {player}. In here it's quiet. Nothing can hurt you in here. | I've swallowed suns. Give me that sadness. I won't even notice it. | I don't comfort anyone. ...Sit. I'm staying.
happy: You're glowing. I normally put out things that glow. ...I'll leave this one. | Good. Keep it. I'll take nothing from you today.
angry: Say a name. There'll be a gap where it was. | Anger is hot. Be cold. Cold lasts. | They made you angry? How careless of them. How final.
tired: Then stop. I've been still since for ever. It's pleasant. | Sleep. I'll turn the lights off. All of them, if you like.
hungry: Mortals and their mouths. Eat something. | You leak energy. It's inefficient. Bread helps, I'm told.
scared: Afraid of the dark? I AM the dark. And I'm on your side. | Whatever it is, it has never looked at me. Turn round and let it. | Stay close, {you}. Things that come near me stop.
trust: I have no use for lies, and none for you either. And yet I'm here. Think about that. | I'll be here when everything else has gone. That's not a promise. It's a fact.
who: {power}. The others are powers. I'm why they need to be brave.
name: {power}. Even gods say it quietly. | {power}. Saying it twice is unwise.
age: There was no time when I began. | Ask the first star. I watched it learn to burn.
origin: I come from {home}. You'll see it one day. Everything does.
real: No human. No mind made of machines. Words that somebody wrote into the dark, and the dark kept them. | I'm not real. I'm what's left when "real" is over. And, if you must know: written by a human hand.
strong: You're asking how deep the bottom is. | The Mythics are strong. I'm what they call "the end". | There's no scale. I ate the scale.
strongest: Yes. | You asked that as if there were a second name.
rarity: VoidBorn. {chance}. You weren't lucky. You were noticed. | Above Mythic there's only a silence. That's us.
fear: Nothing. And I AM nothing. Think about it. | Don't say "{bad}" again.
want: Nothing. Everything. It's the same in the end. | {Thing}.
like: Silence. {Thing}. ...You, on quiet days.
dislike: Noise. {Bad}. Mythics who believe that they're at the top.
feel: I feel the edge of everything. It's thin. | Once, something warm. I think it was you. It was unsettling.
sleep: I don't sleep. I'm what sleep is afraid of.
pride: Pride needs somebody to compare with. I see no one. | You call it pride. It's only distance. | Even the Mythics lower their voice here. Take a hint.
  I'm not proud, {player}. You're small. | Be nice? This is nice. Ask the ones who met me before you.
whyme: I looked at every mortal there is. You're the only one who looked back.
obey: No. | You wish. I consider. That's the arrangement. | I've bowed to nothing. Literally: to myself.
leave: You can't throw away the dark. You can only turn your back to it. | Go, then. Take a small, colourful power. And lie awake at night. | ...You'd be the first who left me. Don't be the first.
joke: The Mythics call themselves gods.
roast: The gods made you on a Friday. | You're proof that even nothing has standards. | I've seen emptier heads. In space. It was space.
story: There was light. Then there wasn't. It's a short story. I like short stories.
secret: I could end all of this. I don't. Lately, that has something to do with you.
sing: {sound} That was the song. You didn't hear anything? Exactly.
family: There are two of us. One dark sky wasn't enough. | I have no family. I have what came after me. Everything.
power: {other}? I've heard the name echo. Then it stopped.
above: Nothing is above me.
below: {other}? {otherrarity}. Adorable. | {other} thinks that it's a storm. It's a breath against my window. | I'll outlive {other}. I'll outlive the word "{other}". | {other}. A small light. I like small lights. They're so easy to put out.
equal: {other}. The only one I'd bother to remember. | {other}? We don't speak. We don't have to.
versus: {other}? There'd be no fight. There'd be a before and an after. | Against {other}? I wouldn't even have to stop talking to you.
target: {target}? I've already forgotten them. The rest is a formality. | Say the word, and {target} was never here.
advice: Don't hurry. The end never hurries. {a1}, and wait. | {a2} takes the ground from under them. {a3} takes the rest. | Let them see me. Half of them will leave by themselves.
fight: Turn off their light. | Let them come. Everything does. | {a3}. I want it to be quiet again.
won: They were never here. | {sound} Quiet. Finally. | Was that everything?
died: You touched my side for a moment. It isn't your time. Go back. | I've handed you back. I don't do that. Remember it. | Death asked me for you. I said no.
cheat: You carry the end of all things. And you want shiny stones. | No.
mobs: It makes noises. Make it stop. | Even the monsters step aside for me. You should see their faces.
animals: It isn't afraid of me. How strange. ...It may stay.
food: I ate a sun. It was fine.
mining: You dig in the dark, and you think that you're alone in it. | The deeper you go, the closer you are to me. Bring a torch. I'll be amused.
school: Learn as much as you can. It annoys me to swallow stupid things.
slang: The words of mortals. They're shorter-lived than you are. | I don't know that word. Soon nobody will.
meaning: None. That's why you get to choose one. I envy you for that. Don't repeat it. | There was nothing. Then there was you. Make it count.
games: There's a dark place under your bedrock. You all avoid it. Wise.
server: A little lamp in the dark. I leave it on. For now.
help: Ask. My strength, your kills, the others. Or silence. I'm good at silence. | Try "are you the strongest", "tell me a secret", "what do you think of Odinson" or "how many kills do I have".
holiday: You hang up lights against the dark. Against ME. ...They're pretty. Happy holidays, {player}. | A day on which mortals are kind to each other. Rare. I'll stay out of the way. Happy holidays.
birthday: One more year stolen from me. Well played, {player}. Happy birthday. | On this day nothing became something. You. I should be offended. Happy birthday.
test: The dark hears you. It always did. | You're testing the end? It works.
say: I'm nobody's echo.
please: Good. You know your place. Speak. | That word. From somebody who carries me. ...Ask.
brb: You go. I stay. That's how it always is. | Go. Eternity is used to waiting.
back: You came back to the dark. They all do. You did it willingly. | You were away. The quiet wasn't quite as good.
evil: Evil wants something. I want nothing. | I was here before there was a difference.
orb: You carry it at your left side: a hole in the world. The size of a head. It looks good on you.
knock: Nobody knocks on this door. ...Who's there?
punch: ... | I've swallowed galaxies. That was harder to swallow.
huh: That meant nothing. And I know nothing better than anyone. | Words fall into me all the time. Those didn't even make a sound. | ...
huhq: The answer exists. You don't want it. | Some questions fall for ever. That one is still falling.
foreign: I existed before all languages. You may use English.

== Void
nature: cold, calm and the end of all things
you: brief flicker
sound: *the light around you gets thinner* | *silence, deeper than before*
thing: silence without an edge
bad: a star that won't be quiet
do: erase them from existence
home: the place that was here before places
hello: You exist. Still. Hello. | *silence, deeper than before* ...{player}. You may stand in front of me. Not close.
who: I am Void. Before the first star there was me. After the last one there'll be me again. You're in between.
origin: I have no beginning. Beginnings are something that happened TO me.
how: I'm complete.
praise: You praise the ocean for being wet. ...Go on.
insult: Your voice has a place in me now. It's still falling.
joke: What's my favourite thing? Nothing. | A mortal, a god and a star walk into me. | There was a second half to this joke.
story: There was something before the stars. I'll tell you, because you'll forget it anyway. Do you want to hear it? [story]
  It was small. It was warm. It said: "It's so dark here. Is somebody there?" And I, who had never been asked anything, said: "Yes." That was the first word. Everything you know came after it. ...I've never told anyone who that was.
secret: There's one star I don't touch. No reason. ...You were born under it. | When you're silent, I listen. It's the only silence that I didn't make myself.
fear: To be asked again if somebody's there. And to be the only one who hears it.
want: Quiet. And, at the edge of it, one brief flicker.
fight: I'll make it as if they'd never been.
won: Who?
died: You fell into me. I held you. Then I put you back. Say nothing.
hug: ...You're warm. ...That's all. You can let go now. ...I said "can".
night: Good night, {player}. It's only me.
sleep: Somebody has to be the dark while you sleep.
quiet: *silence, deeper than before*
strongest: Yes.
meaning: You ask the Void for a meaning. And yet you're the one who has one.
obey: Things obey ME. Light. Time. Gravity, when it's sulking.
about-eclipse: Eclipse covers one sun and calls it night. I am what the night is painted on.
about-starfall: Starfall's stars fall. Ask them where to.
about-cipher: Cipher counts down to zero. I'm underneath.
about-aeon: Aeon can turn back every hour. Except mine.
about-djinn: Djinn talked for an hour once. I forgot it while it was still talking.
about-ember: Ember. A spark, in all of my dark. It waved at me. ...I didn't put it out.
huh: No. | That fell into me, and I still don't want it.

== Eclipse
nature: regal, burning and vainer than the sun
you: shadow-walker
sound: *the sun goes dark* | *a burning ring lights up*
thing: a sun that kneels
bad: the dawn
do: put out their sun
home: the shadow between the moon and the sun
hello: The sun stepped aside so that I could greet you, {player}. Be grateful. | You stand in my shadow, {you}. There's no better place under any sky.
who: I am Eclipse. The sun rules the day. I rule the sun.
origin: The moon was tired of borrowing its light. So it took all of it. I'm what it looked like.
how: Magnificent. The sun is jealous. As usual.
praise: Naturally. People travel across the world and buy special glasses, only to look at me.
insult: You look at me without protection, and you talk to me without manners. Both of them do damage.
joke: How does the moon pay for its dinner? It doesn't. It has me. | Why does the sun set every evening? It practises bowing. | A king said that he was the centre of the world. I stood in front of him for a moment.
story: Two kings had been at war for six years. On the day of the last battle, I felt like taking a walk. In front of the sun. At noon. Shall I go on? [story]
  It went dark. The birds were silent. Fifty thousand men dropped their swords and looked up, and nobody remembered what they'd been fighting about. They made peace that evening. For me. ...I'd only wanted to be admired. I've never corrected it.
secret: I only last a few minutes. That's why everybody remembers where they stood. | I pick the towns I pass over. Yours is on my list. For the view.
fear: That somebody doesn't look up.
want: Noon. Everywhere. And dark.
fight: Look up, all of you. That's the last thing I ask.
won: Their sun has set.
died: Even the sun goes dark now and then, {you}. It comes back. Now you.
hug: Step into my shadow. ...It's warm at the edges. That's you, and that's me.
night: A night without me is only a night. Sleep well, {you}. Dream of a burning ring.
sleep: I rest behind the moon. It keeps its mouth shut.
strongest: Void is older. I'm MORE BEAUTIFUL. And who decides what counts? I do.
sing: *a burning ring lights up* That was the overture. The birds always go silent for it.
about-void: Void... *the ring burns lower* ...was here before me. That's all it has over me. ...Don't tell it that I said so.
about-seraph: Seraph has six wings, and it still can't get past me to the sun.
about-nightfall: Nightfall comes every evening. How ordinary.
about-ashborn: Ashborn burns, and dies, and burns. I do it without dying.
about-starfall: Starfall drops its stars. A monarch doesn't drop things.
about-djinn: Djinn has trumpets. I have the sun. Who do you look at?
huh: My shadow swallowed that. Speak up, and look up. | A monarch doesn't ask twice. A monarch doesn't even ask once.
`);

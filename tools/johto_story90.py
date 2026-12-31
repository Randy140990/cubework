#!/usr/bin/env python3
"""(0.90, John's 31 Dec 20:04) The story from the end of Kanto to the end of Johto: "once you finish Kanto you will go
over to New Bark and you'll do that story ... plus Red at the end, or the player at the end".

It's our own story, in our own words, with our own people (Kinship's, 28 Nov): PROF. HAZEL WYNN, WREN CORVANE and her
father ELIAS, DIRECTOR SERAPHINE CORVANE and her three, and the RINGERS. John's 28 Nov 07:41 gives it its shape: a
renowned trainer from Kanto who, in Johto, is "kind of starting again". Johto's own GYMs, towers and the lighthouse are
as the mod already has them; these scenes run between them.

Writes, into src/main/resources/retromon/data:
  johto_story.json    the scenes, played by game/Tale.java
  johto_events.tsv    the same as steps for the EVENT PICKER (88 on), as kanto_events.tsv is
and the rows it owns in trainers.tsv, people.tsv and placed.tsv (keys starting tale_ or in OWN below).

    python3 tools/johto_story90.py
"""
import json, os, re, sys

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'retromon')
DATA = os.path.join(ROOT, 'data')

WHO = {  # who: (skin, what they're called over the text)
    'wren': ('wren', 'WREN'), 'wynn': ('prof_wynn', 'PROF. WYNN'), 'elias': ('elias', 'ELIAS'), 'director': ('seraphine', 'DIRECTOR CORVANE'),
    'vance': ('vance', 'VANCE'), 'fenn': ('dr_fenn', 'DR. FENN'), 'mara': ('mara', 'MARA LISK'),
    'ringer_a': ('ringer', 'RINGER'), 'ringer_b': ('ringer_f', 'RINGER'), 'ringer_c': ('ringer_3', 'RINGER'), 'ringer_d': ('ringer_f_3', 'RINGER'),
    'passer_a': ('crowd_034', 'SHOPPER'), 'passer_b': ('crowd_062', 'BOY'), 'echo': ('hero', 'THE ECHO'),
}


def J(k):
    """A mark of the story's in the save: "j:" before it (but for a badge, a battle, or KANTO's own "champion")."""
    n, k = ('!', k[1:]) if k.startswith('!') else ('', k)
    return n + (k if k == 'champion' or k.endswith('BADGE') or ':' in k else 'j:' + k)


def say(who, *lines): return {'say': who, 'lines': list(lines)}
def note(*lines): return {'note': list(lines)}
def walk(who, music=''): return {'walk': who, 'music': music}
def fight(key, by=None, line=None, easy=False): return {k: v for k, v in dict(battle=key, by=by, line=line, easy=easy or None).items() if v is not None}
def leave(*who): return {'leave': list(who)}
def mark(*marks): return {'mark': [J(m) for m in marks]}
def give(item, n=1): return {'give': item, 'n': n}
def do(what, **k): return dict(k, do=what)
def cry(*species): return {'cry': list(species)}
def ask(who, q, *options, no=()): return {'ask': who, 'q': q, 'options': [o[0] for o in options], 'then': [o[1] for o in options], 'no': list(no)}


SCENES = []


def scene(n, id, where, at, needs, cast, beats, *, mons=(), once=None, side=False, stage, name, place, what, need='-', get='-', before, inside, gives=()):
    """where: a room's id, or 'out'; at: (x, z, r) or (x0, z0, x1, z1) for a box (room coordinates in a room, the world's outside)."""
    SCENES.append(dict(n=n, id=id, where=where, at=list(at), needs=[J(k) for k in needs.split()], cast=[dict(key=k, x=x, z=z, yaw=yaw, **({'y': y} if y is not None else {})) for k, x, y, z, yaw in cast],
                       mons=[dict(key=k, species=s, x=x, z=z, yaw=yaw, **({'y': y} if y is not None else {})) for k, s, x, y, z, yaw in mons], beats=beats,
                       _ev=dict(side=side, stage=stage, name=name, place=place, what=what, need=need, get=get, before=before, inside=inside, gives=list(gives))))


def step(n, *, stage, name, place, what, need='-', get='-', before, inside, gives=(), side=False):
    """A step with no scene of ours: a GYM, a cave, the way on."""
    SCENES.append(dict(n=n, _ev=dict(side=side, stage=stage, name=name, place=place, what=what, need=need, get=get, before=before, inside=inside, gives=list(gives))))


# Which way someone faces: 0 south (to the camera), 90 west, 180 north, 270 east.

# ---------- Kanto's last word ----------
scene(85.5, 'hall', 'hall_of_fame', (0, 0, 11, 9.5), 'champion !hall !fresh', [('=hall_of_fame_p0', 6.5, None, 4.5, 0)], [
    say('=PROF. OAK', "Come in, {player}, come in. It's quieter in here, isn't it?", "Every CHAMPION this LEAGUE has ever had is on these walls. I'm on that one, somewhere near the radiator.",
        "It isn't you the machine remembers, mind. It's all of you. Set them down there, one at a time."),
    do('hall', first=True), mark('hall'),
    say('=PROF. OAK', "There. Nobody can ever take that down.", "Now go home, before your MUM hears it from somebody else."),
    do('credits', act=1), do('go', to='room:house1@7,9.5,180|home')],
    stage=9, name='The LEAGUE', place='HALL OF FAME', what="PROF. OAK has your team recorded, one at a time, and the credits roll for KANTO. Then home.", before='room:champions_room|indigo_plateau',
    inside='room:hall_of_fame|indigo_plateau')

# ---------- Home, and over to Johto ----------
scene(88, 'letter', 'house1', (0, 0, 14, 12), 'champion !letter', [('=in_house1_0', 1.5, None, 4.5, 270)], [
    say('=MUM', "There's my CHAMPION! I've told everyone at the shop. Twice.", "This came for you this morning. It's from JOHTO, look at the stamp!"),
    note("It's a letter, in small, quick writing.", "\"To KANTO's new CHAMPION. I study how POKéMON choose the people they stay with.\"",
         "\"I have a question that nobody else can answer for me. Please come and see me, at PROF. ELM's laboratory in NEW BARK TOWN.\"", "\"Yours, HAZEL WYNN.\""),
    say('=MUM', "NEW BARK TOWN! That's through the RECEPTION GATE, west of VIRIDIAN, down ROUTE 26 and along the sea.", "Or there's the S.S. ANNE from VERMILION, or the train from SAFFRON, and walk from there.",
        "Go on, love. Somebody's asked you a question!"),
    mark('letter')],
    stage=9, name='To JOHTO', place='Pallet Town, your house', what="MUM has a letter for you, from a PROF. WYNN in NEW BARK TOWN.", need="You're the CHAMPION", before='out:home', inside='room:house1|home')

scene(89, 'start', 'elms_lab', (0, 0, 16, 12.5), 'letter !fresh', [('wynn', 10.5, None, 5.5, 45), ('=elms_lab_elm', 7.5, None, 3.5, 0)], [
    say('=PROF. ELM', "Oh! It's you! HAZEL, look, it's the CHAMPION! In MY laboratory!"),
    say('wynn', "So it is. Thank you for coming all this way, {player}. I'm HAZEL WYNN.", "I keep a book about how POKéMON choose their people. Not the other way about. How THEY choose.",
        "And I'm stuck on the last chapter. Did your team win the LEAGUE because you told them to, or because they wanted to?",
        "You can't say, can you? You've been together too long. Nobody could unpick it now.", "So I'd like to ask for something hard. I'd like you to start again."),
    say('=PROF. ELM', "We call it a FRESH START. It's the custom here: no GYM in JOHTO will take on a team that was raised somewhere else.", "Your KANTO team would go home to your MUM. I'm told there's a garden."),
    ask('wynn', "One new partner, no badges, and no name to live up to. Will you do it?", ("YES", None), ("NOT YET", 'stop'),
        no=["Of course. It's a great deal to ask. I'll be here, making a mess of PROF. ELM's desk."]),
    do('fresh'),
    say('=PROF. ELM', "These three grew up under my desk. Well. One of them grew up in the sink."),
    do('pick', of=['chikorita', 'cyndaquil', 'totodile']),
    say('wynn', "Did you see that? It was on its feet before you'd said a word."),
    give('poke_ball', 5), give('potion', 3),
    say('=PROF. ELM', "Off you go, then! And do come back. I shan't sleep till I know how it's getting on."),
    mark('fresh')],
    mons=[('pick_chikorita', 'chikorita', 6.0, None, 6.0, 0), ('pick_cyndaquil', 'cyndaquil', 8.0, None, 6.5, 0), ('pick_totodile', 'totodile', 10.0, None, 6.9, 0)],
    stage=9, name='A FRESH START', place="New Bark Town, PROF. ELM's lab", what="PROF. WYNN asks you to start again: your KANTO team goes home, and one of three new partners chooses you.", need='The letter',
    get='CHIKORITA, CYNDAQUIL or TOTODILE', before='out:elms_lab', inside='room:elms_lab|elms_lab')

scene(90, 'wren1', 'out', (-1453, 757.5, 7), 'fresh !wren1', [('wren', -1444.5, None, 758.5, 90)], [
    walk('wren', 'johto_meet_rival'),
    say('wren', "You're the CHAMPION? I thought you'd be taller.", "I'm WREN. We moved in this morning. My dad's putting up the new mast, for CORVANE WORKS.",
        "PROF. ELM let me have the one that was left over. I mean the BEST one.", "So you've got a brand new partner, and I've got a brand new partner. For once in your life it's fair. Come on!"),
    fight('wren_1', 'wren', easy=True),
    say('wren', "Huh. All right. That's one.", "It won't matter soon, you know. When the LINK's finished, nobody will ever lose because of a bad day again. My aunt says so.", "See you around, CHAMPION!"),
    leave('wren'), mark('wren1')],
    stage=10, name='A FRESH START', place='New Bark Town', what="WREN, whose father has come to build a mast, tries her new partner against yours. No harm done if you lose.", need='Your new partner', before='room:elms_lab|elms_lab',
    inside='xz:-1453,756')

# ---------- Cherrygrove to Azalea ----------
scene(91, 'link', 'out', (-1699, 764, 8), 'wren1 !link', [('ringer_a', -1705.5, None, 763.5, 270), ('ringer_b', -1705.5, None, 766.5, 270), ('passer_a', -1701.5, None, 768.5, 180), ('passer_b', -1699.5, None, 769.5, 180)], [
    say('ringer_a', "CORVANE LINK! One little ring for your ear, and you can talk to anyone, anywhere! And today, the first one's free!", "And that's not all a ring can do. Watch! RATTATA, sit. RATTATA, turn round. RATTATA, stay."),
    note("The RATTATA does each thing the moment it's said. There's a grey ring round its neck.", "Its eyes are grey too. It isn't looking at anybody."),
    say('ringer_b', "No training! No treats! No asking twice! ...What are you staring at?"),
    say('ringer_a', "Oh, not one of those. \"It doesn't look happy.\" It doesn't have to BE happy! Here, I'll show you what it has to be!"),
    fight('ringer_1', 'ringer_a'),
    say('ringer_a', "But... it did everything I said! It did EVERYTHING I said!"),
    note("The ring round the RATTATA's neck clicked open and fell in the dust.", "It blinked. It looked up at you. Then it was off, as fast as its legs would go, into the long grass."),
    do('gone', of='rat'), leave('ringer_a', 'ringer_b', 'passer_a', 'passer_b'), mark('link')],
    mons=[('rat', 'rattata', -1703.8, None, 765.0, 270)],
    stage=10, name='To FALKNER', place='Cherrygrove City', what="Two RINGERS from CORVANE WORKS are giving away rings, and showing what a ring does to a RATTATA.", before='xz:-1672,764,90', inside='xz:-1694,765,90')

scene(92, 'tower', 'sprout_tower_3f', (5, 0, 15, 5.8), 'fresh !tower', [('ringer_c', 7.5, None, 3.5, 90), ('ringer_b', 12.5, None, 3.5, 270), ('=sprout_tower_3f_sage_li', 10.5, None, 2.5, 0)], [
    say('ringer_c', "Nearly done, grandad. One relay on your beam, and all of VIOLET CITY's on the LINK."),
    say('=ELDER LI', "That pillar has swayed in every storm since this tower was built. It bends, and so it stands.", "And you have bolted it still."),
    say('ringer_c', "Swaying's bad for the signal. Hello, who's this? A customer!"),
    fight('ringer_2', 'ringer_c'),
    say('ringer_b', "Oh, let ME. It's a child with a pet!"),
    fight('ringer_3', 'ringer_b'),
    say('ringer_b', "Fine! Keep your wobbly tower!"), leave('ringer_b', 'ringer_c'),
    note("You pulled the relay off the beam.", "High up in the dark, the great pillar began to sway again."),
    say('=ELDER LI', "Listen. It's breathing.", "FALKNER is across the pond, looking at the sky. Go and show him what you've shown me."),
    give('rare_candy'), mark('tower')],
    stage=10, name='To FALKNER', place='Violet City, SPROUT TOWER', what="At the top of the tower, RINGERS have bolted the great pillar still to carry the LINK. Two battles, then the sages' ELDER.", get='RARE CANDY',
    before='out:sprout_tower', inside='room:sprout_tower_3f@9.5,7.5|sprout_tower')

step(93, stage=10, name='To FALKNER', place='Violet GYM', what='FALKNER, and his birds.', get='ZEPHYRBADGE', before='out:violet_gym', inside='room:violet_gym|violet_gym',
     gives=['badge:ZEPHYRBADGE', 'beat:violet_gym_leader'])

scene(94, 'well', 'slowpoke_well_b1f', (22, 0, 44, 27.5), 'fresh !well', [('fenn', 32.5, None, 19.5, 0), ('ringer_c', 28.5, None, 23.5, 0), ('ringer_d', 36.0, None, 23.5, 0)], [
    say('fenn', "Subject nine, lift your left foot. Good. Subject ten, your left. Good. Forty SLOWPOKE, and one voice. Beautiful."),
    note("The SLOWPOKE stand in a row, as still as bottles. Not one of them is yawning."),
    say('fenn', "Ah. A visitor. Don't shout, please, it spoils the reading. I am DR. OTHO FENN. I make the rings.", "A bond takes years to grow, and then it dies with you. A TETHER takes one second. Which of us is wasting time?"),
    say('ringer_c', "Boss, isn't that the CHAMPION?"),
    say('fenn', "Is it? Oh, good. I do like data. You first."),
    fight('ringer_4', 'ringer_c', "Me? Right. Right! Mind the machine, boss!"), fight('fenn_1', 'fenn', "Thank you, that was no use at all. Now, me. Do try not to drip on the instruments."),
    say('fenn', "Your partner moved before you spoke. Twice. How very untidy.", "I shall have to think about that. Bring the machine. No, leave the machine, it's wet."),
    leave('fenn', 'ringer_c', 'ringer_d'),
    note("The machine ran down with a hiccup.", "Somewhere in the dark a SLOWPOKE yawned. Then the next one did. Then all of them."), cry('slowpoke'), mark('well')],
    mons=[('slow1', 'slowpoke', 29.5, None, 17.5, 0), ('slow2', 'slowpoke', 31.5, None, 17.0, 0), ('slow3', 'slowpoke', 33.8, None, 17.0, 0), ('slow4', 'slowpoke', 36.0, None, 17.5, 0)],
    stage=11, name='To BUGSY', place='Azalea Town, SLOWPOKE WELL', what="The town's SLOWPOKE walked into the well one night and never came out. DR. FENN is down there with them.", before='out:slowpoke_well', inside='room:slowpoke_well_b1f@27,33|slowpoke_well')

step(95, stage=11, name='To BUGSY', place='Azalea GYM', what='BUGSY, and his bugs.', get='HIVEBADGE', before='out:azalea_gym', inside='room:azalea_gym|azalea_gym', gives=['badge:HIVEBADGE', 'beat:azalea_gym_leader'])

scene(96, 'wren2', 'out', (-2036, 864.5, 6), 'HIVEBADGE wren1 !wren2', [('wren', -2042.0, None, 865.5, 270)], [
    walk('wren', 'johto_meet_rival'),
    say('wren', "There you are! Dad says the masts are going up twice as fast as they planned.", "I tried a ring on mine last night. Only for a minute. It went so quiet...", "Never mind! I've been training. PROPERLY. Look!"),
    fight('wren_2', 'wren'),
    say('wren', "AGAIN? You don't even shout at them! How do they KNOW?", "...I'm going through the forest. Don't follow me. Well, follow me, it's the only way to GOLDENROD. But not too close!"),
    leave('wren'), mark('wren2')],
    stage=12, name='To WHITNEY', place='Azalea Town, by ILEX FOREST', what="WREN stops you at the forest's gate for a second battle.", need='HIVEBADGE', before='xz:-2016,866,90', inside='xz:-2031,866,90')

# ---------- Goldenrod to Olivine ----------
scene(97, 'ribbon', 'radio_tower_1f', (0, 0, 27, 12), 'fresh !ribbon', [('director', 12.5, None, 4.5, 0), ('vance', 15.5, None, 4.5, 0), ('ringer_a', 9.5, None, 4.5, 0), ('ringer_b', 18.5, None, 4.5, 0), ('passer_a', 10.5, None, 7.2, 180), ('passer_b', 14.5, None, 7.2, 180)], [
    say('director', "...and so, from tonight, the RADIO TOWER carries the CORVANE LINK to every town in JOHTO. One voice, and everybody listening.",
        "Ah. We have a real guest. KANTO's CHAMPION, going about with a team you could fit in a shopping bag. How brave.", "I'm SERAPHINE CORVANE. I've read your HALL OF FAME record. I've read it a great many times, in fact.",
        "Now imagine it without the luck. No sulking, no bad days. Imagine a CHAMPION nobody could ever let down."),
    say('vance', "The DIRECTOR's busy. Upstairs is staff only. Off you pop, CHAMPION."),
    say('director', "Be nice, VANCE. We'll meet again, {player}. I'd like you to be there when it works."),
    mark('ribbon')],
    stage=12, name='To WHITNEY', place='Goldenrod City, RADIO TOWER', what="DIRECTOR CORVANE is opening the LINK, and she knows exactly who you are.", before='out:radio_tower_1f', inside='room:radio_tower_1f|radio_tower_1f')

step(98, stage=12, name='To WHITNEY', place='Goldenrod GYM', what='WHITNEY, and the MILTANK nobody forgets.', get='PLAINBADGE', before='out:goldenrod_gym', inside='room:goldenrod_gym|goldenrod_gym',
     gives=['badge:PLAINBADGE', 'beat:goldenrod_gym_leader'])
step(99, stage=13, name='To MORTY', place='Route 36', what="An odd tree stands in the way north. The FLOWER SHOP in GOLDENROD has just the thing for it.", need='PLAINBADGE', get='SQUIRTBOTTLE', before='out:goldenrod_flower_shop',
     inside='xz:-1974,516,90', gives=['item:squirtbottle', 'static:gift:goldenrod_flower_shop_flower_shop_teacher'])

scene(100, 'ash', 'burned_tower_1f', (11, 6, 24, 20), 'wren2 !ash', [('wren', 13.5, None, 14.25, 270)], [
    say('wren', "Don't come any closer, the floor's rotten! ...Oh, it's you. All right, come closer.", "There are three of them asleep down there, right under us. Put your hand flat. Can you feel how warm it is?",
        "Dad's testing the mast on the hill tonight. Do you think it'll wake them up?"),
    note("Far off, something began to hum. It was too low to hear. You felt it in your teeth."),
    cry('raikou', 'entei', 'suicune'),
    note("Under the floor, three voices cried out at once. The whole tower shook.", "Then there was only the wind, and three sets of footprints in the ash, going three different ways."),
    say('wren', "They ran. They went straight through the wall! They were running away from the LINK...", "No. No, the LINK's a GOOD thing! It is! Battle me!"),
    fight('wren_3', 'wren'),
    say('wren', "I don't understand you. I don't understand ANY of it."), leave('wren'), mark('ash')],
    stage=13, name='To MORTY', place='Ecruteak City, BURNED TOWER', what="WREN has found three great POKéMON asleep under the tower. The mast's first test wakes them. They're out in JOHTO from now on.", get='RAIKOU, ENTEI and SUICUNE wander JOHTO',
    before='out:burned_tower_1f', inside='room:burned_tower_1f@16,17|burned_tower_1f')

step(101, stage=13, name='To MORTY', place='Ecruteak GYM', what='MORTY, and his ghosts.', get='FOGBADGE', before='out:ecruteak_gym', inside='room:ecruteak_gym|ecruteak_gym', gives=['badge:FOGBADGE', 'beat:ecruteak_gym_leader'])

scene(102, 'mara', 'olivine_lighthouse_1f', (14, 17.5, 28, 25), 'FOGBADGE !mara', [('mara', 21.5, None, 19.5, 45), ('ringer_a', 24.5, None, 19.5, 45), ('=olivine_lighthouse_1f_sailor', 12.5, None, 3.5, 0)], [
    say('mara', "Light's closed. CORVANE WORKS is taking over the lamp. The poor beast that runs it is worn out anyway."),
    note("Up the stairs, a long way off, something bleats. It doesn't sound worn out. It sounds ill."),
    say('mara', "I'm MARA LISK. I find things for the DIRECTOR. Rare things.", "You're rather rare yourself, CHAMPION. Hold still. I want to see which way you jump."),
    fight('mara_1', 'mara'),
    say('mara', "Good. I do like it when they've some run in them.", "Keep your lamp. There's other ways to light up JOHTO."), leave('mara', 'ringer_a'), mark('mara')],
    stage=14, name='To CHUCK', place='Olivine City, the LIGHTHOUSE', what="MARA LISK has come to take over the lamp. JASMINE is at the top with AMPHY, who isn't well.", need='FOGBADGE', before='out:olivine_lighthouse_1f', inside='room:olivine_lighthouse_1f|olivine_lighthouse_1f')

step(103, stage=14, name='To CHUCK', place='Cianwood GYM', what="Over the sea: SURF by ROUTES 40 and 41, or the ferry once you've been. CHUCK. The PHARMACY has the medicine for AMPHY.", need='SURF', get='STORMBADGE, SECRETPOTION',
     before='out:cianwood_gym', inside='room:cianwood_gym|cianwood_gym', gives=['badge:STORMBADGE', 'beat:cianwood_gym_leader', 'item:secretpotion', 'static:jasmine_explained', 'static:gift:cianwood_pharmacy_cianwood_pharmacist'])
step(104, stage=15, name='To JASMINE', place='Olivine City, the LIGHTHOUSE', what="Take AMPHY the medicine, and JASMINE goes back to her GYM.", need='SECRETPOTION', get='AMPHY well again', before='out:olivine_lighthouse_1f', inside='room:olivine_lighthouse_6f|olivine_lighthouse_1f',
     gives=['static:amphy_healed', 'take:secretpotion'])
step(105, stage=15, name='To JASMINE', place='Olivine GYM', what='JASMINE, and STEELIX.', need='AMPHY well again', get='MINERALBADGE', before='out:olivine_gym', inside='room:olivine_gym|olivine_gym',
     gives=['badge:MINERALBADGE', 'beat:olivine_gym_leader'])

# ---------- the lake, the depot, the tower ----------
scene(106, 'lake', 'out', (-1750, 266, 7), 'FOGBADGE wren2 !lake', [('wynn', -1746.0, None, 263.5, 45), ('elias', -1743.0, None, 265.0, 90)], [
    walk('wynn'),
    say('wynn', "{player}! Mind the edge, the whole lake's boiling. What was a MAGIKARP at breakfast is a GYARADOS by tea."),
    say('elias', "It's my mast. I'm ELIAS CORVANE, WREN's dad. I built it. They told me it was for telephones.", "It doesn't carry calls. It sends one note, too low to hear. My sister's people call it the HUSH."),
    say('wynn', "It's a ring with no ring. Everything that hears it stops choosing. Most go still. That one out there went RED.", "Calm it down if you can. And then somebody has to find where the HUSH comes from."),
    say('elias', "Under MAHOGANY TOWN. I've seen the cable go down, behind the counter in the little shop. I wasn't meant to."),
    mark('lake')],
    stage=16, name='To PRYCE', place='LAKE OF RAGE', what="PROF. WYNN and WREN's father have found out what the masts are really for. The red GYARADOS is out on the lake.", get='The red GYARADOS (SURF)', before='xz:-1746,334,180', inside='xz:-1752,270,180')

scene(107, 'depot', 'team_rocket_base_b3f', (10.5, 2, 23, 17), 'lake !depot', [('vance', 16.5, None, 8.5, 0), ('ringer_a', 13.5, None, 10.5, 0), ('ringer_d', 19.5, None, 10.5, 0)], [
    say('vance', "TEAM ROCKET dug this place and never paid a penny for it. We rent it. Which makes you a burglar.", "The DIRECTOR says I'm to be polite. I was polite last time."),
    fight('vance_1', 'vance'),
    say('vance', "Keep the depot. We only needed it for the practice.", "The big one's on top of the RADIO TOWER. And your little friend's already there."), leave('vance', 'ringer_a', 'ringer_d'),
    note("You pulled out every plug you could find.", "The hum under your feet stopped. You hadn't noticed how loud it was."), mark('depot')],
    stage=16, name='To PRYCE', place='Mahogany Town, under the shop', what="CORVANE WORKS' depot: stairs behind the shop's counter, down and round through three floors of RINGERS to VANCE.", before='out:mahogany_mart_1f',
    inside='room:team_rocket_base_b3f@6,12|mahogany_mart_1f')

step(108, stage=16, name='To PRYCE', place='Mahogany GYM', what='PRYCE, across the ice.', get='GLACIERBADGE', before='out:mahogany_gym', inside='room:mahogany_gym|mahogany_gym', gives=['badge:GLACIERBADGE', 'beat:mahogany_gym_leader'])

scene(109, 'elias', 'out', (-1773, 423.5, 9), 'GLACIERBADGE depot !elias', [('elias', -1764.0, None, 424.5, 90)], [
    walk('elias'),
    say('elias', "{player}! Thank goodness. WREN's gone to GOLDENROD. She's put one of their rings on her partner.", "And my sister switches on the HUSH tonight, from the RADIO TOWER. Not one lake this time. Everywhere.",
        "I can't get past the front desk. You can. They've left the stairs open for the engineers.", "Please. She'll listen to you. She talks about you all the time. She'd be furious if she knew I'd said."),
    leave('elias'), mark('elias')],
    stage=17, name='The HUSH', place='Mahogany Town', what="WREN's father runs to find you: she's at the RADIO TOWER, and the HUSH goes out tonight.", need='GLACIERBADGE', before='room:mahogany_gym|mahogany_gym', inside='xz:-1773,421')

scene(110, 'wren4', 'radio_tower_4f', (0, 2.5, 15, 12), 'elias !wren4', [('wren', 8.5, None, 3.8, 0)], [
    say('wren', "Don't look at it like that. It's never been stronger. It hasn't hesitated once."),
    note("WREN's partner stands quite still beside her. Its eyes are grey."),
    say('wren', "This is what I wanted. This IS what I wanted! Battle me, and I'll prove it!"),
    fight('wren_4', 'wren'),
    note("WREN's partner fell. Then it got up again, because it had been told to."),
    say('wren', "Stop. That's enough, you can stop now. I said STOP! Why won't it stop?", "...It isn't listening to me. It never was. It's listening to the RING."),
    note("You and WREN got your fingers under the ring, and pulled. It came apart like ice.", "Its eyes cleared. It looked at WREN for a long time. Then it leaned against her, all its weight at once."),
    say('wren', "I'm sorry. I'm sorry, I'm sorry.", "...She's on the top floor. Go on! We'll keep the stairs clear for you. Both of us."), mark('wren4')],
    stage=17, name='The HUSH', place='Goldenrod City, RADIO TOWER 4F', what="Up through the RINGERS on each floor to WREN, whose partner wears a ring.", before='out:radio_tower_1f', inside='room:radio_tower_4f@7,10|radio_tower_1f')

scene(111, 'hush', 'radio_tower_5f', (12, 2, 27, 12), 'wren4 !hush', [('director', 19.5, None, 4.0, 0), ('fenn', 15.5, None, 4.0, 0)], [
    say('director', "You're in time. Good. It's better with a witness.", "My great-grandfather made one POKéMON that would obey. The world called it a monster, and him a criminal.", "All he ever wanted was for nobody to be left behind again. Nothing can leave you, {player}, if it can't."),
    say('fenn', "Two minutes to the HUSH, DIRECTOR. If I might have the CHAMPION for one of them?"),
    fight('fenn_2', 'fenn'),
    say('fenn', "Untidy. So very, very untidy."),
    say('director', "Then I'll do it myself. I usually do."),
    fight('director_1', 'director'),
    note("The needle shook, and dropped.", "All over JOHTO, POKéMON looked up. They looked at their people. And they went home for their tea."),
    say('director', "You've pulled out one plug. Shall I tell you what I did with the two minutes? I copied you.", "Every battle you ever won is in the HALL OF FAME's machine. Every choice you ever made. OTHO, has it gone?"),
    say('fenn', "Gone, and standing, DIRECTOR. MT. SILVER has the best reception in two regions."),
    say('director', "Finish collecting your badges. And then come up the mountain, and meet yourself."), leave('director', 'fenn'), mark('hush')],
    stage=17, name='The HUSH', place='Goldenrod City, RADIO TOWER 5F', what="DR. FENN, then DIRECTOR CORVANE. The HUSH is stopped, but she's taken a copy of the best trainer she could find.", before='room:radio_tower_4f@12,10|radio_tower_1f', inside='room:radio_tower_5f@17,10.5|radio_tower_1f')

# ---------- Blackthorn, and the League again ----------
step(112, stage=17, name='To CLAIR', place='ICE PATH (Route 44)', what="Through the ICE PATH to BLACKTHORN CITY.", before='out:ice_path_route_44', inside='room:ice_path_1f|ice_path_route_44')
step(113, stage=17, name='To CLAIR', place='Blackthorn GYM', what='CLAIR, and her dragons.', get='RISINGBADGE', before='out:blackthorn_gym_1f', inside='room:blackthorn_gym_1f|blackthorn_gym_1f', gives=['badge:RISINGBADGE', 'beat:blackthorn_gym_1f_leader'])

scene(114, 'den', 'dragons_den_b1f', (24, 14, 38, 25), 'RISINGBADGE hush !den', [('mara', 28.5, None, 19.5, 0), ('ringer_d', 33.5, None, 19.5, 0), ('=dragons_den_elder', 30.5, None, 16.5, 0)], [
    say('=ELDER', "Child, stand back. This one has wire in her hands."),
    say('mara', "Twenty years I've hunted DRAGONs, and there's a little one here nobody's ever put a name to. It'd look very fine in a ring.", "The DIRECTOR's stopped paying me. This one's for myself."),
    fight('mara_2', 'mara'),
    say('mara', "...It got behind you. In all that, it swam to get behind YOU.", "I never once had one do that. Not in twenty years."), leave('mara', 'ringer_d'),
    say('=ELDER', "She'll think about that for a long while, that one.", "The little one won't go back in the water. It's been watching you since you came in. Will you have it?"),
    do('join', species='dratini', level=20), mark('den')],
    mons=[('dratini', 'dratini', 31.0, None, 18.2, 0)],
    stage=18, name='The LEAGUE again', place="Blackthorn City, DRAGON'S DEN", side=True, what="MARA LISK is after a young DRATINI, for herself this time.", need='RISINGBADGE', get='DRATINI', before='out:dragons_den', inside='room:dragons_den_b1f@31,36|dragons_den')

scene(115, 'eight', 'elms_lab', (0, 0, 16, 12.5), 'RISINGBADGE hush !eight', [('wynn', 10.5, None, 5.5, 45), ('=elms_lab_elm', 7.5, None, 3.5, 0)], [
    say('=PROF. ELM', "Eight badges! EIGHT! And you started with one of mine!"),
    say('wynn', "So. The same question as before. Did they win because you told them to, or because they wanted to?"),
    ask('wynn', "Take your time.", ("THEY WANTED TO", 'a'), ("WE DECIDED", 'b'), ("I DON'T KNOW", 'c')),
    {'a': say('wynn', "Mm. That's what I hoped you'd say. I wonder if they'd say the same about you."), 'b': say('wynn', "WE. Forty years I've been asking, and nobody's ever answered with that word."),
     'c': say('wynn', "Ha! The first honest answer I've had in forty years. I'm putting it in the book just like that.")},
    say('=PROF. ELM', "There's a letter from the LEAGUE. You're still their CHAMPION, you see. And somebody's beaten the ELITE FOUR, and wants your chair.",
        "They'd like you to come and defend it. Only the FOUR want a look at the new team first. House rules."), mark('eight')],
    stage=18, name='The LEAGUE again', place="New Bark Town, PROF. ELM's lab", what="PROF. WYNN asks her question again, and the LEAGUE wants its CHAMPION back.", need='RISINGBADGE', before='out:elms_lab', inside='room:elms_lab|elms_lab')

step(116, stage=18, name='The LEAGUE again', place='INDIGO PLATEAU', what="The ELITE FOUR, with new teams for your new team.", need='All 8 of JOHTO\'s badges', before='out:indigo_plateau', inside='room:loreleis_room|indigo_plateau',
     gives=['beat:loreleis_room_0b,brunos_room_0b,agathas_room_0b,lances_room_0b'])

scene(117, 'wren5', 'champions_room', (0, 3, 13, 12.5), 'eight !wren5 beat:lances_room_0b', [('wren', 6.5, None, 7.5, 0)], [
    say('wren', "You came in by the wrong door. You're meant to be the one standing HERE.", "I beat all four of them. With nobody wearing anything. You should have SEEN it!", "I didn't want you to remember the other me. So. This is the real one."),
    fight('wren_5', 'wren'),
    say('wren', "...That was the best one. That was the best one EVER!", "Go on through. They'll want to put you on the wall again."), mark('wren5')],
    stage=18, name='The LEAGUE again', place="INDIGO PLATEAU, the CHAMPION's room", what="The challenger for your title is WREN.", before='room:lances_room|indigo_plateau', inside='room:champions_room|indigo_plateau')

scene(118, 'hall2', 'hall_of_fame', (0, 0, 11, 9.5), 'wren5 !hall2', [('=hall_of_fame_p0', 6.5, None, 4.5, 0)], [
    say('=PROF. OAK', "Twice! I don't believe anyone's ever done it twice, with two different teams. Set them down, set them down."),
    do('hall'),
    note("The machine hummed, and stopped, and hummed again. Then it printed a second slip."),
    say('=PROF. OAK', "That's odd. It says you've already been in today. From MT. SILVER. With your KANTO team.", "But your KANTO team's in your MUM's garden. ...Isn't it?"),
    mark('hall2'), do('go', to='room:house1@7,9.5,180|home')],
    stage=19, name='MT. SILVER', place='HALL OF FAME', what="Your JOHTO team goes in too. And the machine says you were already there this morning.", before='room:champions_room|indigo_plateau', inside='room:hall_of_fame|indigo_plateau')

scene(119, 'garden', 'house1', (0, 0, 14, 12), 'hall2 !garden', [('=in_house1_0', 1.5, None, 4.5, 270)], [
    say('=MUM', "Oh, love. I was just going to ring you.", "They all stood up at once last night, all of them, and looked at the mountain. And then they went. Right over the fence.",
        "They weren't frightened. They looked like they do when they hear you at the gate."),
    note("MT. SILVER is at the end of ROUTE 28, through the RECEPTION GATE."), mark('garden')],
    stage=19, name='MT. SILVER', place='Pallet Town, your house', what="Your KANTO team has gone over the fence, and off towards the mountain.", before='out:home', inside='room:house1|home')

scene(120, 'summit', 'silver_cave_room_3', (15, 14, 31, 23.5), 'garden !end', [('echo', 24.0, None, 18.5, 0), ('director', 19.5, None, 22.5, 315), ('fenn', 28.5, None, 22.5, 45)], [
    say('director', "You came up on foot. Of course you did.", "This is the ECHO. Every choice you ever made, and none of the doubt. It has your face, because it had to have one.", "It doesn't get tired. It doesn't get lonely. And it has never once been late for tea."),
    say('fenn', "There was one small... irregularity. We gave it a team made of light. Last night a real one walked up the mountain and stood behind it."),
    note("In the snow behind the ECHO stands your KANTO team.", "They look at it. Then they look at you."),
    say('director', "You see? Even they can't tell. Go on. Ask them to choose."),
    fight('hero_echo', 'echo', "The ECHO lifts its head. It stands the way you stand. It's already reaching for the first ball."),
    note("The ECHO waited for its next order. There wasn't one.", "It looked at you, with your own face, and it seemed about to ask you something. Then it was only snow."), do('gone', of='echo'),
    say('fenn', "They held back. At the very end. Did you see it? Every one of them held back."),
    say('director', "Then they knew. They knew all along which one was you.", "So why climb all this way to stand behind the wrong one?"),
    do('arrive', of=['wynn', 'wren'], at=[[22.5, 27.5], [25.5, 27.5]]),
    say('wynn', "Because they'd heard you were up here on your own."),
    note("Your first partner came across the snow, and sat down on your foot."),
    say('director', "...Nobody left behind. That's all he ever wanted.", "Thirty years I've been holding the wrong end of it."),
    say('wren', "AUNT SERAPHINE? Come home. Please. Dad's made soup."),
    leave('director', 'fenn', 'wren', 'wynn'),
    do('home'), mark('end'), do('credits', act=2), do('go', to='room:house1@7,9.5,180|home'),
    say('=MUM', "You're letting the cold in! ...ALL of you?", "Right. I'll get the big pan.")],
    stage=20, name='MT. SILVER', place='The top of MT. SILVER', what="The last battle: the ECHO, which is you, with your own KANTO team behind it.", need='The mountain, on foot', get='Your KANTO team back', before='out:mt_silver', inside='room:silver_cave_room_3@24,36|mt_silver')

step(121, stage=20, name='After', place='The top of MT. SILVER', side=True, what="Go back up, one quiet day. Somebody's standing there who doesn't say much.", need='The end', before='out:mt_silver', inside='room:silver_cave_room_3@24,36|mt_silver',
     gives=['story:j:end'])

# ---------- the battles ----------
# key: (place, title, skin, money a level, team, song). WREN's partner is the one of the three strong against yours: 's1' to 's3'
# in her team is that one, grown that far.
BATTLES = {
    'wren_1': ('new_bark_town', 'WREN', 'wren', 30, 's1:5', 'rival'),
    'ringer_1': ('cherrygrove_city', 'CORVANE RINGER', 'ringer', 30, 'rattata:5,magnemite:6', 'crew'),
    'ringer_2': ('sprout_tower_3f', 'CORVANE RINGER', 'ringer_3', 30, 'voltorb:8,rattata:8', 'crew'),
    'ringer_3': ('sprout_tower_3f', 'CORVANE RINGER', 'ringer_f', 30, 'magnemite:9,ekans:9', 'crew'),
    'ringer_4': ('slowpoke_well_b1f', 'CORVANE RINGER', 'ringer_3', 30, 'grimer:12,voltorb:12', 'crew'),
    'fenn_1': ('slowpoke_well_b1f', 'DR. FENN', 'dr_fenn', 45, 'magnemite:13,voltorb:14,porygon:15', 'crew'),
    'wren_2': ('azalea_town', 'WREN', 'wren', 35, 'mareep:14,hoothoot:14,s2:16', 'rival'),
    'wren_3': ('burned_tower_1f', 'WREN', 'wren', 40, 'noctowl:20,flaaffy:21,furret:20,s2:23', 'rival'),
    'mara_1': ('olivine_lighthouse_1f', 'MARA LISK', 'mara', 50, 'houndour:25,murkrow:25,sneasel:27', 'crew'),
    'vance_1': ('team_rocket_base_b3f', 'VANCE', 'vance', 55, 'arbok:30,golbat:31,muk:31,houndoom:33', 'crew'),
    'wren_4': ('radio_tower_4f', 'WREN', 'wren', 45, 'noctowl:34,furret:34,ampharos:36,s3:38', 'rival'),
    'fenn_2': ('radio_tower_5f', 'DR. FENN', 'dr_fenn', 60, 'electrode:36,magneton:37,forretress:37,porygon2:38', 'crew'),
    'director_1': ('radio_tower_5f', 'DIRECTOR CORVANE', 'seraphine', 80, 'skarmory:39,misdreavus:39,alakazam:40,umbreon:40,steelix:42', 'crew'),
    'mara_2': ('dragons_den_b1f', 'MARA LISK', 'mara', 60, 'murkrow:42,sneasel:43,tyranitar:45,houndoom:44', 'crew'),
    'loreleis_room_0b': ('loreleis_room', 'ELITE FOUR LORELEI', 'lorelei', 90, 'dewgong:48,piloswine:48,lanturn:49,jynx:49,lapras:51', 'final'),
    'brunos_room_0b': ('brunos_room', 'ELITE FOUR BRUNO', 'bruno', 90, 'hitmontop:49,steelix:49,primeape:50,heracross:50,machamp:52', 'final'),
    'agathas_room_0b': ('agathas_room', 'ELITE FOUR AGATHA', 'agatha', 90, 'misdreavus:50,crobat:50,ariados:50,umbreon:51,gengar:53', 'final'),
    'lances_room_0b': ('lances_room', 'ELITE FOUR LANCE', 'lance', 90, 'kingdra:52,aerodactyl:52,charizard:52,dragonite:53,dragonite:55', 'final'),
    'wren_5': ('champions_room', 'WREN', 'wren', 95, 'noctowl:53,azumarill:53,donphan:54,espeon:54,ampharos:55,s3:57', 'final'),
}
FOUR = {
    'loreleis_room_0b': (["Back again, and with a team I don't know. How refreshing.", "I've changed mine as well. It's no fun if you've read the answers. Shall we?"], ["Lovely. Quite lovely."],
                         ["They look at you before every move. Did you know that? The last lot did too."]),
    'brunos_room_0b': (["You again! Good!", "A new team is like a new pair of boots. Let's see if yours are broken in!"], ["HA! They are!"], ["Go on, then. AGATHA's been sharpening her tongue all morning."]),
    'agathas_room_0b': (["So you gave it all up and started from nothing. OAK would never have dared.", "I like you better already. It won't help you."], ["Hmph! Well, well."], ["Don't stand there looking pleased. LANCE is waiting, and he does hate to wait."]),
    'lances_room_0b': (["CHAMPION. It's been strange, having your chair empty.", "Somebody's been through here already today, going like the wind. I'd like to know if you've still got it."], ["You have. Of course you have."],
                       ["She's in there now. Be kind to her. But not in the battle."]),
}


def rows():
    """The rows for trainers.tsv: before (used only where no scene speaks first), defeat, after."""
    out = []
    for k, (place, title, skin, money, team, song) in BATTLES.items():
        b, d, a = FOUR.get(k, (["..."], ["..."], ["..."]))
        real = ','.join(m for m in team.split(',') if not re.match(r's\d:', m)) or 'rattata:5'
        lines = [k, place, title, skin, 'down', '0', str(money), real, '-', ' | '.join(b), ' | '.join(DEFEAT.get(k, d)), ' | '.join(a), '-1', '-1']
        out.append('\t'.join(lines))
    return out


DEFEAT = {
    'wren_1': ["Hey! It wasn't ready!"], 'ringer_1': ["It did what I said! Why did it do what I SAID?"], 'ringer_2': ["Signal lost!"], 'ringer_3': ["That's not a pet. That's NOT a pet!"],
    'ringer_4': ["Data collected, I suppose..."], 'fenn_1': ["Fascinating. Annoying, but fascinating."], 'wren_2': ["How do you DO that?"], 'wren_3': ["It isn't fair! It isn't FAIR!"],
    'mara_1': ["Ooh. Quick."], 'vance_1': ["I should have been rude."], 'wren_4': ["Get up! ...No. No, don't. Don't get up."], 'fenn_2': ["You are ruining a very good graph."],
    'director_1': ["No. No, it was ready. It was READY."], 'mara_2': ["After twenty years..."], 'wren_5': ["Oh, that was GOOD!"],
}


def main():
    ev, out = [], []
    n = 88
    for s in sorted(SCENES, key=lambda s: s['n']):
        e = s.pop('_ev')
        if s.get('id'):
            t = dict(s)
            t['song'] = {k: v[5] for k, v in BATTLES.items()}.get(next((b['battle'] for b in s['beats'] if 'battle' in b), ''), '')
            out.append(t)
        if s['n'] == int(s['n']):
            gives = list(e['gives'])
            if s.get('id'):
                for b in s['beats']:
                    if 'battle' in b and b['battle'] != 'hero_echo': gives.append('beat:' + b['battle'])
                    if 'mark' in b: gives += ['story:' + m for m in b['mark']]
                    if 'give' in b: gives.append('item:%s:%d' % (b['give'], b['n']))
            ev.append('\t'.join(str(x) for x in (int(s['n']), e['stage'], 'Side' if e['side'] else 'Main', e['before'], e['inside'], ' '.join(gives) or '-', e['name'], e['place'], e['what'], e['need'], e['get'])))
    cast = {k: dict(skin=v[0], name=v[1]) for k, v in WHO.items()}
    battles = {k: dict(team=v[4], song=v[5]) for k, v in BATTLES.items()}
    json.dump(dict(cast=cast, battles=battles, scenes=out), open(os.path.join(DATA, 'johto_story.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
    open(os.path.join(DATA, 'johto_events.tsv'), 'w', encoding='utf-8').write(
        "# The EVENT PICKER's steps for JOHTO, our own story (tools/johto_story90.py), as kanto_events.tsv's.\n# step\tstage\tmain\tbefore\tin\tgives\tstage name\twhere\twhat happens\tyou need\tyou get\n" + '\n'.join(ev) + '\n')
    # The rows it owns.
    def own(path, mine, isMine):
        p = os.path.join(DATA, path)
        L = open(p, encoding='utf-8').read().rstrip('\n').split('\n')
        L = [l for l in L if not isMine(l.split('\t')[0])]
        open(p, 'w', encoding='utf-8').write('\n'.join(L + mine) + '\n')
    own('trainers.tsv', rows(), lambda k: k in BATTLES)
    ppl = ['\t'.join(('tale_' + k, 'pallet_town', v[0], 'none', 'stay', '...', '-1', '-1')) for k, v in WHO.items() if v[0] != 'hero']
    own('people.tsv', ppl, lambda k: k.startswith('tale_'))
    words = sum(len(l.split()) for s in out for b in s['beats'] for l in (b.get('lines') or b.get('note') or []))
    print(len(out), 'scenes,', len(ev), 'steps,', len(BATTLES), 'battles,', words, 'words')


if __name__ == '__main__':
    main()

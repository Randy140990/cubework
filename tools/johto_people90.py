#!/usr/bin/env python3
"""(0.90) Everyone outside in JOHTO: the gap analysis (30 Dec) had no trainers and no townsfolk there at all. All our own:
names, teams (from what's caught on each route) and words. Where they stand is tools/johto_outside90.py's.

TRAINERS: place, name, skin, how far they see (in steps of two blocks), money a level, team, what they say first, on
losing, and after. PEOPLE: place, skin, walks about or stays, what they say (and, with "|", what they say later on: after
the RADIO TOWER's HUSH is stopped).
"""

T = [
    # Routes 26 to 28: on the way over from KANTO, with your KANTO team.
    ('route_26', 'COOLTRAINER RHODRI', 'cooltrainer_m', 4, 48, 'arcanine:51,kingler:51,donphan:52', "You've the look of someone who's just won something.", "It was the LEAGUE, wasn't it?", "I got as far as the third room once. I still dream about the door."),
    ('route_26', 'COOLTRAINER INGRID', 'cooltrainer_f_2', 4, 48, 'dewgong:51,rapidash:52,quagsire:52', "This road only goes two ways: up to the LEAGUE, and home again. Which are you?", "Neither! You're something else.", "JOHTO's lovely this time of year. It's lovely every time of year."),
    ('route_26', 'PSYCHIC OTTILIE', 'psychic_f', 3, 32, 'hypno:50,slowbro:51,girafarig:52', "I knew you'd stop here. I've been standing on this exact spot since Tuesday.", "I didn't know THAT, though.", "I also know what you're having for tea. I shan't spoil it."),
    ('route_27', 'BIRD KEEPER MARLOW', 'bird_keeper_2', 4, 30, 'fearow:51,pidgeot:52,noctowl:51', "The wind comes straight off the sea here. My birds go sideways and love it.", "Sideways and DOWN.", "Mind the whirlpools if you SURF. They mind you."),
    ('route_27', 'COOLTRAINER JUNO', 'cooltrainer_f_3', 4, 48, 'tentacruel:52,vileplume:52,ursaring:53', "One foot in KANTO, one foot in JOHTO. Watch!", "Fell over.", "They say everybody starts again when they cross that waterfall. I just got wet."),
    ('route_28', 'BLACK BELT CONRAD', 'black_belt_2', 3, 36, 'primeape:55,hitmontop:55,machamp:57', "I train in the shadow of the mountain. It makes me feel small. That's the point.", "And now I feel smaller. Excellent.", "Somebody goes up there. Nobody's ever seen them come down for bread."),
    # New Bark to Violet
    ('route_29', 'YOUNGSTER ALFIE', 'youngster', 3, 16, 'sentret:3', "I've had my SENTRET for one whole hour! Let's go!", "One hour and five minutes.", "It stands on its tail to see further. I tried it. I can't."),
    ('route_29', 'LASS MAISIE', 'lass_2', 3, 20, 'pidgey:3,hoothoot:4', "One for the day and one for the night. I never have to stop!", "They BOTH stopped!", "HOOTHOOT only ever stands on one foot. I've been waiting all morning for the other one."),
    ('route_30', 'BUG CATCHER BARNABY', 'bug_catcher', 3, 14, 'caterpie:4,weedle:5', "My mum says I can't bring them in the house. So I live out here now. Till tea.", "I might go in for tea early.", "If you see a LEDYBA, tell it I'm sorry."),
    ('route_30', 'SCHOOL KID PERCY', 'school_kid', 3, 20, 'spinarak:5,hoothoot:6', "Question one! Who's going to win?", "Question one was a trick question.", "I've written it down. All of it. Even the embarrassing bit."),
    ('route_30', 'LASS NESTA', 'lass', 3, 20, 'poliwag:6', "Look at its tummy! It goes round! Your turn!", "It's gone all dizzy.", "I look at the swirl when I can't get to sleep. It works on teachers too."),
    ('route_31', 'BUG CATCHER WILF', 'bug_catcher_3', 3, 14, 'metapod:6,kakuna:6,ledyba:7', "They don't DO very much yet. But any minute now!", "Any minute now...", "I'm in no hurry. Good things sit very still first."),
    ('route_31', 'HIKER FERGUS', 'hiker_2', 3, 32, 'geodude:7,geodude:8', "I came out of the DARK CAVE an hour ago and I still can't see a thing. Who's there?", "Ah! It's daytime!", "Take a light if you go in. Or walk like me, with your arms out."),
    # Route 32 to Azalea
    ('route_32', 'PICNICKER POPPY', 'picnicker', 3, 20, 'hoppip:9,mareep:10', "I'd hold on to your hat. HOPPIP go wherever the wind's going, and they take things.", "There goes my sandwich.", "MAREEP's wool crackles before a storm. Better than the forecast."),
    ('route_32', 'FISHER STAN', 'fisher', 3, 40, 'magikarp:9,magikarp:9,poliwag:11', "Three hours. Three hours and I've caught the same MAGIKARP nine times.", "Ten.", "I think it likes me."),
    ('route_32', 'YOUNGSTER TEDDY', 'youngster_3', 3, 16, 'rattata:9,ekans:10', "This is the longest route in the world. I've been on it since breakfast.", "And it's still going!", "There's a POKéMON CENTER at the far end. I'm told. By people who've seen it."),
    ('route_32', 'CAMPER RUFUS', 'camper_2', 3, 20, 'zubat:10,sandshrew:11', "I camped in the cave last night. I didn't get what you'd call sleep.", "I'll get what you'd call a rest now.", "It isn't the dark. It's the tiny little breathing."),
    ('route_33', 'HIKER BRAMWELL', 'hiker', 3, 32, 'geodude:12,onix:13', "It's always raining here. I've never been anywhere so clean.", "Washed away!", "The town's quiet these days. You used to hear SLOWPOKE yawning from here."),
    ('ilex_forest', 'BUG CATCHER HETTIE', 'bug_catcher_2', 3, 14, 'butterfree:14,paras:15', "Shh! You'll wake the trees!", "Too late, they're all looking.", "There's a little shrine in here. I leave it a biscuit. It's always gone in the morning."),
    # Goldenrod and round it
    ('route_34', 'POKéFAN CYRIL', 'pokefan', 3, 40, 'jigglypuff:16,snubbull:17', "Would you like to see six hundred photographs? No? Then a battle!", "I was changing the film!", "I've got you losing your hat from three angles. I mean ME losing my hat."),
    ('route_34', 'BREEDER HESTER', 'breeder_f', 3, 32, 'marill:16,ditto:18', "The DAY-CARE couple taught me all I know. Here's all I know!", "That was all I know.", "A POKéMON looks at you differently if you were there on its bad days."),
    ('route_34', 'YOUNGSTER GUS', 'youngster_2', 3, 16, 'drowzee:16,raticate:17', "I don't have bad dreams any more! He eats them!", "I bet I'll have one tonight.", "He says they taste of mushroom. Well. He makes a face like mushroom."),
    ('route_35', 'JUGGLER ZED', 'juggler', 3, 36, 'voltorb:17,voltorb:17,electrode:19', "I juggle these. Yes. THESE.", "Dropped one!", "You learn not to drop them. You learn that very quickly indeed."),
    ('route_35', 'PICNICKER TAMSIN', 'picnicker_3', 3, 20, 'nidorina:18,nidorino:18', "They bicker the whole way, then share one blanket.", "Now they're bickering at ME.", "The BUG-CATCHING lot will be out in the park. Bring a net and low expectations."),
    ('route_35', 'BIRD KEEPER IDRIS', 'bird_keeper', 4, 30, 'pidgeotto:18,yanma:19', "YANMA can see all the way round itself. It saw you ages ago.", "It didn't see THAT coming.", "Its wings buzz so fast the washing blows off the line."),
    ('national_park', 'SCHOOL KID EDIE', 'school_kid_f', 3, 20, 'sunkern:17,sunflora:20', "I'm doing a project on growing up. This is before, and this is after!", "And this is losing.", "You mustn't rush it, the book says. It says it in capitals."),
    ('national_park', 'JOGGER VINCE', 'jogger', 3, 28, 'doduo:19,growlithe:20', "Can't stop! Twelve laps! All right, one battle, on the spot!", "Puff... thank you... puff...", "The secret's to run with somebody faster than you. I've two of them."),
    ('route_36', 'PSYCHIC DELPHI', 'psychic_m', 3, 32, 'abra:18,natu:19,kadabra:20', "NATU has been staring at that tree for a week. Something's wrong with that tree.", "It never blinked. Not once.", "NATU, or the tree. Either."),
    ('route_36', 'SCHOOL KID QUINCY', 'schoolboy', 3, 20, 'magnemite:18,flaaffy:19', "I've got TWO electric types, so I never pay for heating!", "Power cut!", "My hair used to be flat, you know."),
    ('route_37', 'TWINS BEA & FLO', 'twins', 3, 24, 'ledyba:20,ledian:21', "We do everything together!", "We lost together!", "She started it. No, SHE did."),
    ('route_37', 'GARDENER MABEL', 'gardener', 3, 28, 'gloom:20,weepinbell:21', "Those are APRICORNS on that tree. Hands off till they're ripe!", "Not ripe either, was I?", "Take one, leave one. That's how there's still a tree."),
    # Ecruteak to the sea
    ('route_38', 'FARMER NED', 'farmer', 3, 32, 'tauros:24,miltank:25', "Shut the gate behind you! ...There's no gate? Then who's let them all out?", "They've all come to watch.", "Best milk in JOHTO, up the road at the MOOMOO FARM. Say NED sent you. It won't help."),
    ('route_38', 'BEAUTY PEARL', 'beauty', 3, 56, 'snubbull:23,wigglytuff:25', "Everybody says SNUBBULL's face is a bit much. To its FACE, they say it!", "It's gone to have a sulk. Well done.", "It only looks cross. It's composing a poem."),
    ('route_38', 'SAILOR MAGNUS', 'sailor', 3, 32, 'krabby:23,machoke:25', "Shore leave! Two whole days, and I've spent one and a half of them walking uphill.", "Man overboard!", "The S.S. AQUA's lying off OLIVINE, if you're after a crossing. Best soup on any sea."),
    ('route_39', 'POKéFAN DORA', 'pokefan_f', 3, 40, 'miltank:25,farfetch_d:25', "I came for a glass of milk and I've stayed eleven years.", "I'll stay another one.", "They know their own names, all of them. And yours, if you're here a week."),
    ('route_39', 'PSYCHIC YORICK', 'psychic_m', 3, 32, 'drowzee:24,espeon:27', "The lighthouse went out for a moment last night. Every POKéMON on this road sat up.", "I'm sitting down.", "Something's humming, somewhere. I can hear it in my fillings."),
    ('route_40', 'SWIMMER ODETTE', 'swimmer_f', 3, 20, 'corsola:26,seaking:26', "Come in! It's freezing!", "I meant me. I'm freezing.", "CORSOLA are warm if you hold them. Don't squeeze."),
    ('route_40', 'SWIMMER KIT', 'swimmer', 3, 20, 'tentacool:26,staryu:27', "Halfway to CIANWOOD! Or halfway to OLIVINE. I've turned round so many times.", "Which way was it?", "Follow the little rocks. Whoever put those there was a saint."),
    ('route_41', 'SWIMMER SKYE', 'swimmer_f', 3, 20, 'chinchou:27,mantine:29', "At night the CHINCHOU come up and the sea's full of stars. Upside-down ones.", "Lights out!", "There's something enormous asleep under those islands. We all swim quietly."),
    ('route_41', 'SWIMMER LACHLAN', 'swimmer_2', 3, 20, 'horsea:27,seadra:29', "Watch the whirlpools. They spin the same way for ever.", "Now I'M spinning.", "My ferry ticket's in my other trunks."),
    # Mahogany and the lake
    ('route_42', 'HIKER HAMISH', 'hiker_3', 3, 32, 'graveler:29,mankey:28,machoke:30', "I've been in one side of MT. MORTAR and out of the other three. Now I'm looking for the first one.", "Lost! In both senses.", "It's bigger inside than out. I'll swear to it."),
    ('route_42', 'FISHER WALT', 'fisher_2', 3, 40, 'goldeen:28,seaking:30', "The fish have all gone quiet since they put that mast up. You can't even hear a plop.", "Plop.", "It isn't natural, a quiet river."),
    ('route_43', 'POKéMANIAC IVOR', 'pokemaniac', 3, 36, 'girafarig:31,noctowl:31', "GIRAFARIG's tail has its own brain, you know. It bit me while the front end was apologising.", "They BOTH apologised.", "Don't stand behind it. Don't stand in front of it. Stand over there."),
    ('route_43', 'PICNICKER CLEM', 'picnicker_2', 3, 20, 'flaaffy:30,venomoth:32', "We came to picnic at the lake, but it's boiling. We could have brought eggs!", "Hard-boiled.", "That red one just goes round and round. It doesn't look angry. It looks frightened."),
    ('route_43', 'CAMPER ARLO', 'camper_3', 3, 20, 'raticate:31,pidgeotto:31,mareep:30', "There's a man at the gate who wanted ONE THOUSAND to let me past. I went round by the trees.", "I should've paid the thousand.", "Grey jacket. Ring on the front. He never once looked at his own POKéMON."),
    ('lake_of_rage', 'FISHER CASS', 'fisher_f', 2, 40, 'magikarp:20,magikarp:20,gyarados:33', "Two little ones and a big one. Don't look at the big one. DON'T LOOK AT IT.", "You looked at it.", "He was so small on Monday."),
    # Route 44, and on
    ('route_44', 'BIRD KEEPER URSULA', 'bird_keeper_3', 4, 30, 'dodrio:35,xatu:36', "Three heads and one head. That's four opinions before we've even had breakfast.", "Now all four agree.", "The heads take it in turns to sleep. I wish I could."),
    ('route_44', 'COOLTRAINER LEOPOLD', 'cooltrainer_m_2', 4, 48, 'tangela:35,lickitung:35,politoed:37', "You don't get far in BLACKTHORN without being told you're not ready. You're not ready!", "I wasn't ready.", "Wrap up for the ICE PATH. And stop when you want to. If you can."),
    ('route_45', 'HIKER MORAG', 'hiker_f', 3, 32, 'graveler:38,phanpy:37,donphan:39', "It's a long way down this road, and I've just come UP it.", "Downhill from here.", "You can jump the ledges. You can't jump them back. I've given it some thought."),
    ('route_45', 'BLACK BELT TOBIAS', 'black_belt_3', 3, 36, 'machoke:38,hitmonchan:39', "I hit this cliff every day. It hasn't said a word.", "You hit harder than the cliff!", "Same time tomorrow, cliff."),
    ('route_45', 'COOLTRAINER SORREL', 'cooltrainer_f', 4, 48, 'skarmory:39,gligar:38,quagsire:39', "Look up. No, higher. That's mine.", "It's come down for a look at you.", "SKARMORY line their nests with brambles. And their feathers grow back harder every year. There's a lesson in that."),
    ('route_46', 'PICNICKER LOTTIE', 'picnicker', 3, 20, 'jigglypuff:11,rattata:10', "I climbed all the way up here to eat ONE apple.", "Dropped it.", "That's my apple, all the way down there."),
    ('route_46', 'CAMPER JASPER', 'camper', 3, 20, 'spearow:10,geodude:12', "If you listen at the DARK CAVE you can hear the other end. Honest.", "I can hear me losing. It echoes.", "Losing! Losing! ...osing!"),
    # The cliffs west of Cianwood
    ('route_47', 'RANGER GWEN', 'ranger_f', 4, 40, 'fearow:37,vileplume:38', "Stay on the bridges, please. The view's the same and there's more floor.", "I was admiring the view.", "The SAFARI ZONE's up past the top. They're still building bits of it."),
    ('route_48', 'RANGER HUGO', 'ranger_m', 4, 40, 'girafarig:38,tauros:39', "I count them every morning. Then they move, and I count them again.", "Lost count!", "Forty-one. Or it's one of them forty-one times."),
]

P = [
    ('new_bark_town', 'mum', 'stay', "PROF. ELM forgets to eat. I leave a sandwich on his doorstep, and in the morning there's a very happy SENTRET.", ""),
    ('new_bark_town', 'little_boy', 'walk', "The wind blows here before it blows anywhere else! My grandad says it's how you know something's starting!", ""),
    ('new_bark_town', 'fisherman_old', 'stay', "People go out from here with one POKéMON and come back with a story. I've stayed put, and I've ALL the stories.", ""),
    ('cherrygrove_city', 'gramps', 'walk', "I walk to the sea and back, twice a day. The sea hasn't noticed.", ""),
    ('cherrygrove_city', 'teen_girl', 'stay', "Everyone at school's got a LINK ring. You can hear everybody, all the time! ...I took mine off. You can hear EVERYBODY. All the TIME.", "Nobody wears the rings now. We just shout."),
    ('cherrygrove_city', 'shopkeeper_f', 'stay', "The blossom comes off all at once, in one night. You have to be here for it.", ""),
    ('violet_city', 'sage', 'walk', "The bell in SPROUT TOWER is rung by the wind. When it's quiet, that's the wind listening.", ""),
    ('violet_city', 'student_m', 'stay', "FALKNER says you can always tell a bird's mood from its shadow. I've been drawing shadows all term.", ""),
    ('violet_city', 'middle_aged_woman', 'walk', "They put a mast on the hill and my HOOTHOOT hasn't slept since. It's an owl. It's DAYTIME.", "HOOTHOOT's sleeping like a log! A log that hoots."),
    ('violet_city', 'little_girl', 'walk', "I've got a pet pond! You can't take it for walks!", ""),
    ('azalea_town', 'nan', 'stay', "When a SLOWPOKE yawns, it rains. When all of them yawn, bring the washing in and lock the door.", ""),
    ('azalea_town', 'middle_aged_man', 'walk', "KURT's been carving the same APRICORN for three days. I asked if it was finished. He's not speaking to me now.", ""),
    ('azalea_town', 'boy', 'walk', "I followed a SLOWPOKE all morning! It went from there... to there!", ""),
    ('goldenrod_city', 'businessman', 'walk', "Everything in this city's the biggest, the tallest or the newest. My feet have never hurt more!", ""),
    ('goldenrod_city', 'reporter', 'stay', "I'm covering the CORVANE LINK for the evening programme. \"One voice, and everybody listening.\" It sounds nicer when she says it.", "I was live on air when it went off. Best silence of my career."),
    ('goldenrod_city', 'musician', 'stay', "I play for the people going in, and again for the people coming out. The ones coming out give more.", ""),
    ('goldenrod_city', 'lady', 'walk', "Five floors, that shop, and I only went in for a button.", ""),
    ('goldenrod_city', 'skater', 'walk', "Don't tell the officer, but the MAGNET TRAIN's steps are the best steps in JOHTO.", ""),
    ('goldenrod_city', 'delivery', 'walk', "Parcel for the RADIO TOWER, parcel for the RADIO TOWER... what do they WANT with four hundred grey collars?", "Four hundred grey collars, all sent back. My poor arms."),
    ('national_park', 'photographer', 'stay', "I've been waiting for that BUTTERFREE to land since Thursday. I don't even want the picture any more. It's between me and it.", ""),
    ('national_park', 'grandad', 'stay', "Forty years I've sat on this bench with my GROWLITHE. The grass has grown up round us.", ""),
    ('national_park', 'young_mum', 'walk', "They never run off in the park. They know the ice cream's here.", ""),
    ('ecruteak_city', 'kimono_girl', 'stay', "We dance the old steps slowly and the new ones quickly. My EEVEE does it the other way round.", ""),
    ('ecruteak_city', 'medium', 'stay', "Two towers. One burned and one shines. People only ever ask about the fire.", ""),
    ('ecruteak_city', 'sightseer', 'walk', "I came for a weekend. That was in the autumn. It's always the autumn here!", ""),
    ('ecruteak_city', 'old_man', 'walk', "Three beasts, they say, were asleep under the BURNED TOWER. My mother used to take her shoes off when she walked past.", "They're awake! I heard them go. Like thunder in slippers."),
    ('olivine_city', 'sailor_f', 'stay', "I've sailed by that lighthouse for years. It isn't a lamp up there, you know. It's a friend.", ""),
    ('olivine_city', 'cook', 'walk', "The secret of OLIVINE soup? It's the sea. And onions. Mostly it's onions.", ""),
    ('olivine_city', 'twins', 'stay', "We wave at every ship! One of them waved BACK!", ""),
    ('olivine_city', 'gentleman', 'stay', "I am waiting for the S.S. AQUA. I'm not going anywhere. I just like to see her come in.", ""),
    ('cianwood_city', 'fisher_3', 'stay', "Over the sea they say our water's rough. Our water says it's THEIR water.", ""),
    ('cianwood_city', 'tuber_m', 'walk', "CHUCK broke a boulder with his head! Then he had a lie down.", ""),
    ('cianwood_city', 'granny', 'stay', "My cousin at the PHARMACY can mend anything that's got a pulse. Bring biscuits.", ""),
    ('mahogany_town', 'farmer_f', 'walk', "A little shop, with a little counter, and lorries at the back door all night. Now who needs that many souvenirs?", "It's a proper shop again. I bought a biscuit."),
    ('mahogany_town', 'gramps', 'stay', "Try a RAGECANDYBAR! No? Everyone says no, now. They used to say yes.", ""),
    ('mahogany_town', 'skier', 'stay', "PRYCE told me I hold my shoulders like someone who's in a hurry. I've been thinking about it for two years.", ""),
    ('lake_of_rage', 'tourist', 'stay', "The brochure said \"calm\"!", "NOW it's calm. I might stay."),
    ('blackthorn_city', 'hiker_f', 'stay', "People here don't say hello until they've seen you battle. Then they never stop talking.", ""),
    ('blackthorn_city', 'gentleman', 'walk', "CLAIR has never lost a staring contest. She did one with a cliff.", ""),
    ('blackthorn_city', 'young_dad', 'walk', "You came up through the ICE PATH? In THOSE shoes?", ""),
    ('blackthorn_city', 'girl', 'walk', "There's a cave with DRAGONs in it behind the GYM. We're not allowed to go in. I've been in twice.", ""),
    ('johto_safari_gate', 'safari_zone_worker', 'stay', "The gate's up, the shop's open, and the SAFARI ZONE's nearly ready. You can't hurry a savannah.", ""),
]

# The ferry's two (they've the LOUNGE's own words before; these are their teams, and what they say on losing and after).
FERRY = [
    ('ferry_sailor_bram', 'ferry_lounge', 'SAILOR BRAM', 'sailor', 32, 'machoke:38,tentacruel:39,krabby:38', "Off watch! Fancy a battle while we rock about?", "Man overboard! Metaphorically!", "I'm never seasick. Only landsick. The ground just SITS there."),
    ('ferry_beauty_ines', 'ferry_lounge', 'BEAUTY INES', 'beauty', 56, 'vaporeon:40,azumarill:40', "A sea breeze, a warm lounge... and a rival. Perfect.", "And a soaking. Less perfect.", "I cross twice a week. I've never once got off. The soup, darling."),
]
SAILORS = [('ferry_olivine', 'olivine_city', "The S.S. AQUA runs whenever there's someone to run for."), ('ferry_cinnabar', 'cinnabar_island', "The ferry's lying just off the point."),
           ('ferry_cianwood', 'cianwood_city', "The ferry lies off the beach. We'd scrape the bottom any nearer.")]

# The RINGERS inside, there only while the story has them there: key, place (the room), name, skin, sight, money, team, words,
# where they stand (room coordinates), the way they face, and when.
R = [
    ('ringer_d1', 'team_rocket_base_b1f', 'ringer', 3, 'raticate:28,magnemite:28', "This is a private depot! ...No, I don't know what for either.", "I only do Tuesdays!", "It's something to do with telephones. Or collars. I just carry it.", 24.5, 10.5, 180, 'j:lake !j:depot'),
    ('ringer_d2', 'team_rocket_base_b1f', 'ringer_f', 3, 'golbat:29,koffing:28', "Halt! Have you signed in?", "I'll sign you OUT.", "Mind the third step. Everybody forgets the third step.", 5.5, 13.5, 0, 'j:lake !j:depot'),
    ('ringer_d3', 'team_rocket_base_b2f', 'ringer_4', 3, 'voltorb:28,grimer:29,magneton:29', "You hear that hum? That's money.", "It's a bit flat now.", "My MAGNETON used to spin when I came in. It doesn't now. It's very well behaved.", 18.5, 16.5, 90, 'j:lake !j:depot'),
    ('ringer_d4', 'team_rocket_base_b2f', 'ringer_f_2', 3, 'arbok:30,houndour:29', "Lost? The way out's up. The way in's shut.", "Then go DOWN, see if I care!", "I do care, a bit. It's a horrid job.", 22.5, 2.9, 90, 'j:lake !j:depot'),
    ('ringer_d5', 'team_rocket_base_b3f', 'ringer_3', 3, 'electrode:30,muk:30', "VANCE said nobody gets by. VANCE says it like you've already let him down.", "I've let him down.", "He's through at the west end. He'll have heard. He always has.", 33.5, 22.5, 90, 'j:lake !j:depot'),
    ('ringer_t2', 'radio_tower_2f', 'ringer', 4, 'electrode:33,raticate:33', "The studio's closed! There's only one programme tonight!", "We're experiencing technical difficulties!", "Everyone was so CALM, that was the idea. Nobody'd ever be sad again.", 11.5, 4.5, 90, 'j:elias !j:hush'),
    ('ringer_t3', 'radio_tower_3f', 'ringer_f_3', 4, 'magneton:34,weezing:34', "Going up? Not without a pass. I don't have a pass. Nobody told ME about a pass.", "Oh, go on, then.", "Honestly, I hope you win.", 14.5, 4.5, 270, 'j:elias !j:hush'),
    ('ringer_t5', 'radio_tower_5f', 'ringer_4', 3, 'golbat:35,houndoom:36', "She's in the middle of something! It's the biggest something there's ever been!", "Now it's a bit smaller.", "Listen. When it starts, they all go quiet. I don't like it. I never said. I never said I didn't like it.", 6.5, 3.5, 0, 'j:wren4 !j:hush'),
]

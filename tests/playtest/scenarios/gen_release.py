# Generates tests/playtest/scenarios/release-check.txt: every 2.0 feature with pass/fail checks.
H = "server net.vg.fishingfrenzy.playtest.FishSpawnHooks#"
R = "server net.vg.fishingfrenzy.playtest.ReleaseHooks#"
E = "expect net.vg.fishingfrenzy.playtest.ReleaseHooks#ok "
P = "net.vg.fishingfrenzy.playtest.PlaqueHooks#"
F = "net.vg.fishingfrenzy.playtest.RealHooks#"
N = "run execute in minecraft:the_nether run "
pools = {  # name: biome, x1, z1, y1, y2
    "river": ("river", 40, -12, 50, 62),
    "swamp": ("swamp", -63, -12, 50, 62),
    "warm_ocean": ("warm_ocean", -12, 40, 50, 62),
    "jungle": ("jungle", -12, -63, 50, 62),
    "frozen_river": ("frozen_river", 40, 40, 50, 62),
    "cold_ocean": ("cold_ocean", -63, -63, 50, 62),
    "lush_cave": ("lush_caves", 40, -63, 0, 12),
    "deep_dark": ("deep_dark", -63, 40, -58, -46),
}
L = ["# Fishing Frenzy release check: catch, spawn, journal, Nether/End rods, data packs, food, buckets, recipes, plaque.",
     "world normal 4242", "wait 60", "run gamemode creative", "run tp @s 0 120 0", "wait 60",
     "run effect give @s fire_resistance infinite 0 true", "run effect give @s night_vision infinite 0 true"]
for n, (b, x, z, y1, y2) in pools.items():
    x2, z2 = x + 23, z + 23
    L.append(f"run fill {x} {y1-1} {z} {x2} {y1-1} {z2} minecraft:stone")
    L.append(f"run fill {x} {y1} {z} {x2} {y2} {z2} minecraft:water")
    if y2 >= 62:
        L.append(f"run fill {x} {y2+1} {z} {x2} {y2+28} {z2} minecraft:air")
    L.append(f"run fillbiome {x} {y1-4} {z} {x2} {y2+10} {z2} minecraft:{b}")
L += ["wait 40", "run tp @s 0 120 0"]
def box(n):
    b, x, z, y1, y2 = pools[n]
    return f"{x} {y1} {z} {x+23} {y2} {z+23}"
def centre(n):
    b, x, z, y1, y2 = pools[n]
    return x + 12, (y1 + y2) // 2, z + 12
conds = [("day-clear", "noon", "clear"), ("dusk-clear", "12000", "clear"),
         ("night-rain", "midnight", "rain"), ("night-thunder", "midnight", "thunder")]
reels = {"day-clear": ["river", "jungle", "warm_ocean", "lush_cave"],
         "dusk-clear": ["river"],
         "night-rain": ["river", "swamp", "cold_ocean", "frozen_river"],
         "night-thunder": ["deep_dark", "swamp"]}
kill = ["run kill @e[type=minecraft:cod]", "run kill @e[type=minecraft:salmon]", "run kill @e[type=minecraft:tropical_fish]",
        "run kill @e[type=minecraft:pufferfish]", "run kill @e[type=minecraft:squid]", "run kill @e[type=minecraft:glow_squid]"]
for label, t, w in conds:
    L += [f"echo === {label}", f"run time set {t}", f"run weather {w}", "wait 120", f"run time set {t}"] + kill
    for n in pools:
        cx, cy, cz = centre(n)
        L += [f"run tp @s {cx} {cy} {cz + 30}", "wait 2", R + f"spawn {label}/{n} {box(n)} 600"]
    for n in reels[label]:
        cx, cy, cz = centre(n)
        for rod in ("vanilla", "deluxe"):
            k = 600 if n == "deep_dark" else 1500 if label == "night-rain" and n == "river" else 300  # catfish is legendary
            L += [f"run tp @s {cx} {cy + 6} {cz + 14}", "wait 5",
                  H + f"reel {label}/{n}/{rod} {rod} {cx} {cy + 4} {cz} {k}", "wait 4",
                  R + f"gather {label}/{n}/{rod} {cx} {cy + 4} {cz} 16"]
    L.append("run tp @s 0 120 0")
L += ["run time set noon", "run weather clear"]
# --- Nether: lava pools, lava fish spawn, buckets, Nether rod catches
L += [N + "forceload add -16 -40 80 40", N + "tp @s 30 120 12", "wait 40",
      N + "fill -1 99 -1 24 106 24 minecraft:polished_blackstone", N + "fill -1 104 -9 24 118 -2 minecraft:air",
      N + "fill 0 100 0 23 106 23 minecraft:lava", N + "fill -1 107 -1 24 118 24 minecraft:air",
      N + "fillbiome -1 96 -1 24 118 24 minecraft:nether_wastes",
      N + "fill 39 99 -1 64 106 24 minecraft:polished_blackstone", N + "fill 39 104 -9 64 118 -2 minecraft:air",
      N + "fill 40 100 0 63 106 23 minecraft:lava", N + "fill 39 107 -1 64 118 24 minecraft:air",
      N + "fillbiome 39 96 -1 64 118 24 minecraft:basalt_deltas", "wait 20",
      N + "tp @s 12 110 -20", R + "spawn wastes 0 100 0 23 106 23 600",
      N + "tp @s 52 110 -20", R + "spawn deltas 40 100 0 63 106 23 3000 magma_slimejack",
      N + "summon fishingfrenzy:lava_eel 12 106 12", N + "summon fishingfrenzy:lava_eel 52 106 12",
      N + "summon fishingfrenzy:magma_slimejack 52 106 10", N + "summon fishingfrenzy:magma_slimejack 55 106 14",
      N + "fill 50 109 -6 54 109 -3 minecraft:glass", N + "tp @s 52 110 -4 0 38", "hud off", "wait 100",
      "screenshot lava_fish", "hud on",
      R + "alive lava_fish_live 52 106 12 16 2",
      N + "fill 10 109 -6 14 109 -3 minecraft:glass", N + "tp @s 12 110 -4 0 30",
      H + "reel wastes nether 12 106.9 1 200", "wait 4", R + "gather wastes 12 107 1 16",
      N + "tp @s 52 110 -4 0 30",
      H + "reel deltas nether 52 106.9 1 200", "wait 4", R + "gather deltas 52 107 1 16"]
# --- End: real casts with the End rod over the void
L += ["run execute in minecraft:the_end run forceload add -16 290 16 310", "wait 20",
      "run execute in minecraft:the_end run fill -1 69 299 1 69 301 minecraft:obsidian",
      "run execute in minecraft:the_end run tp @s 0 70 300 180 50", "wait 40",
      "server net.vg.fishingfrenzy.playtest.RodHooks#cast end 0 70 295", "wait 30"]
for i in range(40):
    L += ["wait 10", "server net.vg.fishingfrenzy.playtest.RodHooks#poll"]
    if i == 6:
        L += ["hud off", "screenshot end_void", "hud on"]
L += ["server net.vg.fishingfrenzy.playtest.RodHooks#report end-void", R + "gather end 0 70 300 16", R + "batch end_catch end ANY -"]
# --- back home: verdicts
L += ["run execute in minecraft:overworld run tp @s 52 62 30", "wait 40",
      R + "verdict", "wait 5", E + "catch", E + "spawn", E + "journal", E + "end_catch"]
# --- data pack fish rules, live on /reload (river pool, day)
cx, cy, cz = centre("river")
reel = lambda lab: [f"run tp @s {cx} {cy + 6} {cz + 14}", "wait 5", H + f"reel {lab} deluxe {cx} {cy + 4} {cz} 300", "wait 4",
                    R + f"gather {lab} {cx} {cy + 4} {cz} 16"]
L += reel("builtin") + ["server net.vg.fishingfrenzy.playtest.DataHooks#pack", "run reload", "wait 60"] + reel("pack")
L += ["server net.vg.fishingfrenzy.playtest.DataHooks#unpack", "run reload", "wait 60"] + reel("restored")
L += [R + "batch dp_builtin_bullhead builtin HAS fishingfrenzy:bullhead",
      R + "batch dp_pack_no_bullhead pack LACKS fishingfrenzy:bullhead",
      R + "batch dp_pack_discus pack HAS fishingfrenzy:blue_discus",
      R + "batch dp_restored_bullhead restored HAS fishingfrenzy:bullhead", "wait 5",
      E + "dp_builtin_bullhead", E + "dp_pack_no_bullhead", E + "dp_pack_discus", E + "dp_restored_bullhead"]
# --- food and recipes
L += [R + "recipes nether_fishing_rod end_fishing_rod deluxe_fishing_rod fish_journal trophy_plaque raw_fish_fillet cooked_fish_fillet_from_smelting magnet",
      "wait 5", E + "recipes", E + "lava_fish_live"]
# --- real play: every action below is a real click on the game window (cast, reel, bucket, eat)
cx, cy, cz = centre("river")
L += ["echo === real play", "run time set noon", "run weather clear", "run clear @s", "run gamemode survival",
      "run fill 51 62 12 53 62 14 minecraft:glass", "run fill 51 63 12 53 68 14 minecraft:air", "run tp @s 52.5 63 13.5 180 30", "wait 40"]
for rod in ("minecraft:fishing_rod", "fishingfrenzy:deluxe_fishing_rod"):
    L += ["run clear @s", f"run item replace entity @s weapon.mainhand with {rod}", "wait 5", "aim 52.5 62.6 6.5", "wait 3",
          "click right", "wait 40", f"expect {F}casting yes", f"waitfor 1800 {F}biting", "click right", "wait 60",
          f"expect {F}casting no", f"expect {F}caught"]
# Nether rod in lava, and both lava fish scooped with a lava bucket
# the spawn test filled this pool with lava fish; a cast that lands on one hooks the fish and never gets a bite
L += ["run clear @s", N + "tp @s 12 110 -4 0 30", "wait 40", N + "kill @e[type=!minecraft:player,x=-1,y=99,z=-1,dx=26,dy=20,dz=26]", "wait 5",
      "run item replace entity @s weapon.mainhand with fishingfrenzy:nether_fishing_rod", "wait 5", "aim 12.5 106.6 3.5", "wait 3",
      "click right", "wait 40", f"expect {F}casting yes", f"waitfor 2400 {F}biting", "click right", "wait 60", f"expect {F}caught"]
for i, fish in enumerate(("magma_slimejack", "lava_eel")):
    x = 30 + i * 6
    L += [N + f"fill {x - 1} 117 29 {x + 1} 120 33 minecraft:polished_blackstone", N + f"fill {x} 120 29 {x} 122 30 minecraft:air",
          N + f"setblock {x} 120 31 minecraft:lava", N + f"fill {x - 1} 121 29 {x + 1} 123 33 minecraft:air",
          N + f"fill {x - 1} 120 32 {x + 1} 120 33 minecraft:polished_blackstone",
          N + f"tp @s {x}.5 121 28.5 0 40", N + f"summon fishingfrenzy:{fish} {x}.5 120.2 31.5 {{NoAI:1b}}", "wait 20",
          "run clear @s", "run item replace entity @s weapon.mainhand with minecraft:lava_bucket", "wait 3",
          f"aim @{F}nearest fishingfrenzy:{fish} 6", "wait 3", "click right", "wait 10", f"expect {F}hand fishingfrenzy:{fish}_bucket"]
# eating: hungry, food in hand, hold right click until it is eaten
# a platform (survival players fall); the chunk only loads once the player is there, so arrive in creative first
L += ["run gamemode creative", "run execute in minecraft:overworld run tp @s 0.5 120 0.5", "wait 20",
      "run fill -1 119 -1 1 119 1 minecraft:glass", "run fill -1 120 -1 1 122 1 minecraft:air",
      "run tp @s 0.5 120 0.5", "run gamemode survival", "wait 20"]
for food in ("fishingfrenzy:dorado", "fishingfrenzy:cooked_fish_fillet"):
    L += [f"server {F}hungry 2", "run clear @s", f"run item replace entity @s weapon.mainhand with {food}", "wait 5",
          "look 0 -90", "hold right", "wait 50", "release right", "wait 5", f"expect {F}food 3"]
# lava eel: fire resistance is a 50% chance per eat, so eat up to 8 for real and expect it at least once
L += ["run effect clear @s"]
for i in range(8):
    L += [f"server {F}hungry 2", "run item replace entity @s weapon.mainhand with fishingfrenzy:lava_eel", "wait 3",
          "hold right", "wait 50", "release right", "wait 3"]
L += [f"expect {F}effect minecraft:fire_resistance", "run effect give @s fire_resistance infinite 0 true",
      "run effect give @s night_vision infinite 0 true", "run clear @s", "run gamemode creative"]
# --- trophy plaques, in the air above spawn
L += ["run fill -5 150 -4 5 154 -4 minecraft:stripped_spruce_log[axis=x]", "run fill -5 149 -3 5 149 3 minecraft:spruce_planks",
      "run fill -5 150 -3 5 156 3 minecraft:air"]
for i, (x, fish) in enumerate([(-3, "sturgeon"), (-1, "largemouth_bass"), (1, "angler"), (3, "rainbow_trout")]):
    L.append(f"run setblock {x} 152 -3 fishingfrenzy:trophy_plaque[facing=south]")
for x, fish in [(-2, "lava_eel"), (0, "blue_discus"), (2, "void_salmon")]:
    L.append(f"run setblock {x} 151 -3 fishingfrenzy:trophy_plaque[facing=south]")
L.append("wait 5")
# real right clicks: stand in front, fish in hand, aim at the plaque, click right
# within the 4.5-block reach a survival player has
L += ["run gamemode survival", "run tp @s 0.5 150 -0.5 180 0", "wait 10"]
for x, y, fish in [(-3, 152, "sturgeon"), (-1, 152, "largemouth_bass"), (1, 152, "angler"), (3, 152, "rainbow_trout"),
                   (-2, 151, "lava_eel"), (0, 151, "blue_discus"), (2, 151, "void_salmon")]:
    L += [f"server {F}record {fish}", f"run item replace entity @s weapon.mainhand with fishingfrenzy:{fish}", "wait 2",
          f"aim {x + 0.5} {y + 0.5} -2.95", "wait 3", "click right", "wait 5"]
L += ["wait 20", f"expect {P}holds -3 152 -3 sturgeon", f"expect {P}holds 2 151 -3 void_salmon", f"expect {P}holds 1 152 -3 angler",
      "run time set noon", "hud off", "run tp @s 0.5 150 2.8 180 8", "wait 40", "screenshot plaques", "hud on",
      "run tp @s 0.5 150 -0.5 180 0", "run item replace entity @s weapon.mainhand with minecraft:air", "wait 5",
      "aim 0.5 151.5 -2.95", "wait 3", "click right", "wait 10", f"expect {P}holds 0 151 -3 empty", "run gamemode creative"]
# --- journal and settings screens
J = "net.vg.fishingfrenzy.playtest.JournalHooks#"
L += ["run clear @s", "run item replace entity @s weapon.mainhand with fishingfrenzy:fish_journal", "look 0 -90", "wait 5",
      "click right", "wait 40", f"expect {J}isOpen yes", f"expect {J}selected 0", "screenshot journal",
      "sounds clear", f"click left @{J}slot 20", "wait 10", f"expect {J}selected 20", "heard fishingfrenzy:item.fish_journal.page_turn",
      "screenshot journal_lava", f"click left @{J}slot 4", "wait 5", f"expect {J}selected 4",
      f"click right @{J}slot 9", "wait 5", f"expect {J}selected 4",
      "press escape", "wait 10", f"expect {J}isOpen no",
      "quit"]
import os
open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "release-check.txt"), "w").write("\n".join(L) + "\n")
print(len(L), "lines")

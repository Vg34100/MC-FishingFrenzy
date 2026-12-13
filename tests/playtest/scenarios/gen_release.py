# Generates tests/playtest/scenarios/release-check.txt: every 2.0 feature with pass/fail checks.
H = "server net.vg.fishingfrenzy.playtest.FishSpawnHooks#"
R = "server net.vg.fishingfrenzy.playtest.ReleaseHooks#"
E = "expect net.vg.fishingfrenzy.playtest.ReleaseHooks#ok "
P = "net.vg.fishingfrenzy.playtest.PlaqueHooks#"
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
      R + "alive lava_fish_live 52 106 12 16 2", "run gamemode survival",
      R + "bucket lava_bucket minecraft:lava_bucket fishingfrenzy:magma_slimejack_bucket 52 106 12 20",
      R + "bucket lava_bucket_eel minecraft:lava_bucket fishingfrenzy:lava_eel_bucket 12 106 12 20",
      "run gamemode creative",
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
L += [R + "eat eat_fish fishingfrenzy:dorado", R + "eat eat_lava_eel_fx fishingfrenzy:lava_eel",
      R + "eat eat_fillet fishingfrenzy:cooked_fish_fillet",
      R + "recipes nether_fishing_rod end_fishing_rod deluxe_fishing_rod fish_journal trophy_plaque raw_fish_fillet cooked_fish_fillet_from_smelting magnet",
      "wait 5", E + "eat_fish", E + "eat_lava_eel_fx", E + "eat_fillet", E + "recipes",
      E + "lava_fish_live", E + "lava_bucket", E + "lava_bucket_eel"]
# --- trophy plaques, in the air above spawn
L += ["run fill -5 150 -4 5 154 -4 minecraft:stripped_spruce_log[axis=x]", "run fill -5 149 -3 5 149 3 minecraft:spruce_planks",
      "run fill -5 150 -3 5 156 3 minecraft:air"]
for i, (x, fish) in enumerate([(-3, "sturgeon"), (-1, "largemouth_bass"), (1, "angler"), (3, "rainbow_trout")]):
    L.append(f"run setblock {x} 152 -3 fishingfrenzy:trophy_plaque[facing=south]")
for x, fish in [(-2, "lava_eel"), (0, "blue_discus"), (2, "void_salmon")]:
    L.append(f"run setblock {x} 151 -3 fishingfrenzy:trophy_plaque[facing=south]")
L.append("wait 5")
for x, y, fish in [(-3, 152, "sturgeon"), (-1, 152, "largemouth_bass"), (1, 152, "angler"), (3, 152, "rainbow_trout"),
                   (-2, 151, "lava_eel"), (0, 151, "blue_discus"), (2, 151, "void_salmon")]:
    L.append(f"server {P}mount {x} {y} -3 {fish}")
L += ["wait 20", f"expect {P}holds -3 152 -3 sturgeon", f"expect {P}holds 2 151 -3 void_salmon",
      "run time set noon", "hud off", "run tp @s 0.5 150 2.8 180 8", "wait 40", "screenshot plaques",
      f"server {P}take 0 151 -3", "wait 10", f"expect {P}holds 0 151 -3 empty"]
# --- journal and settings screens
L += ["run clear @s", "run give @s fishingfrenzy:fish_journal", "client net.vg.fishingfrenzy.playtest.JournalHooks#open", "wait 40",
      "screenshot journal", "client net.vg.fishingfrenzy.playtest.JournalHooks#select 20", "wait 10", "screenshot journal_lava",
      "screen close", "client net.vg.fishingfrenzy.playtest.JournalHooks#settings", "wait 20", "screenshot settings", "screen close",
      "quit"]
import os
open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "release-check.txt"), "w").write("\n".join(L) + "\n")
print(len(L), "lines")

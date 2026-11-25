# Generates tests/playtest/scenarios/spawn-and-catch.txt
H = "server net.vg.fishingfrenzy.playtest.FishSpawnHooks#"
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
L = ["# Natural spawn gates, real natural spawns and real rod catches per biome/time/weather.",
     "world normal 4242", "wait 60", "run tp @s 0 120 0", "wait 60",
     "run gamerule doMobSpawning true" ]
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
for label, t, w in conds:
    L += [f"echo === {label}", f"run time set {t}", f"run weather {w}", "wait 120", f"run time set {t}"]
    L += ["run kill @e[type=minecraft:cod]", "run kill @e[type=minecraft:salmon]", "run kill @e[type=minecraft:tropical_fish]",
          "run kill @e[type=minecraft:pufferfish]", "run kill @e[type=minecraft:squid]", "run kill @e[type=minecraft:glow_squid]"]
    for n in pools:
        L.append(H + f"gate {label}/{n} {box(n)}")
    # natural spawns: three rounds, count-and-clear so the mob cap does not fill up
    for r in range(2):
        L += ["wait 300", f"run time set {t}"]
        L += ["run kill @e[type=minecraft:cod]", "run kill @e[type=minecraft:salmon]", "run kill @e[type=minecraft:tropical_fish]",
              "run kill @e[type=minecraft:pufferfish]", "run kill @e[type=minecraft:squid]", "run kill @e[type=minecraft:glow_squid]"]
        for n in pools:
            cx, cy, cz = centre(n)
            L.append(H + f"count {label}/{n}/r{r} {cx} {cy} {cz} 16")
    for n in pools:
        cx, cy, cz = centre(n)
        # stand 30 blocks off (vanilla needs > 24 and < 128 to the nearest player)
        L += [f"run tp @s {cx} {cy} {cz + 30}", "wait 2", H + f"attempt {label}/{n} {box(n)} 400"]
    L.append("run tp @s 0 120 0")
    for n in reels[label]:
        cx, cy, cz = centre(n)
        for rod in ("vanilla", "deluxe"):
            k = 600 if n == "deep_dark" else 300
            L += [f"run tp @s {cx} {cy + 6} {cz + 14}", "wait 5",
                  H + f"reel {label}/{n}/{rod} {rod} {cx} {cy + 4} {cz} {k}", "wait 4",
                  H + f"collect {label}/{n}/{rod} {cx} {cy + 4} {cz} 16"]
    L.append("run tp @s 0 120 0")
L.append("quit")
import os
open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "spawn-and-catch.txt"), "w").write("\n".join(L) + "\n")
print(len(L), "lines")

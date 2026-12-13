# Fishing Frenzy

A fishing mod with 23 new fish, special rods and baits, a fish journal and trophy plaques. Every fish has its own place, time and weather, so finding them all takes some exploring.

Works on Minecraft 1.20.1 (Fabric, Forge), 1.21, 1.21.1, 26.1, 26.1.1, 26.1.2, 26.2 and 26.3 (Fabric, NeoForge). Client and dedicated server.

Requires Architectury API, plus Fabric API on Fabric. Mod Menu is optional.

## Fish

All fish can be caught, spawn naturally, can be bucketed and bred, and drop a matching bait recipe. Most can be cooked and give a small effect when eaten.

| Fish | Where | When |
|---|---|---|
| Anchovy | oceans, beaches, deserts, badlands | any time |
| Albacore | warm and cold oceans, beaches | any time |
| Tuna | warm and cold oceans | any time |
| Angler | warm and cold oceans | night |
| Bonefish | warm oceans | day, clear weather |
| Blue Discus | jungles | any time |
| Dorado | jungles, rivers | day, clear weather |
| Bream | freshwater | night |
| Bullhead | freshwater | any time |
| Woodskip | freshwater | any time |
| Walleye | freshwater | dusk to night |
| Largemouth Bass | freshwater | day |
| Catfish | freshwater | rain |
| Carp | rivers, swamps, plains, forests | any time |
| Sturgeon | rivers | any time |
| Rainbow Trout | rivers, mountains, forests | day |
| Eel | swamps, rivers | night, rain |
| Slimejack | swamps | night, rain |
| Ice Pip | cold water, icy and snowy biomes | any time |
| Cobblestone Fish | caves, y -10 to 30 | any time |
| Void Salmon | deep caves, below y -40 | night, thunder |
| Lava Eel | nether lava | any time |
| Magma Slimejack | basalt delta lava | any time |

The fish journal shows hints for anything you haven't caught yet.

## Rods

- **Deluxe Fishing Rod**: holds bait. Click bait onto it in your inventory, like a bundle.
- **Nether Fishing Rod**: fishes in lava.
- **End Fishing Rod**: fishes in the End void.

## Bait

- **General baits**: worm, deluxe, wild, magic, magnet and challenge. They add lure, luck or a chance at extra catches.
- **Fish bait**: every fish crafts into bait (fish + bone meal) that makes that fish much more likely to bite.

## Fish journal

Tracks every fish you've caught, how many, and your biggest. Uncaught fish show hints on where to look. Filling it unlocks advancements at a quarter, half, three quarters and all of it.

## Trophy plaque

Craft with a stick, a gold nugget and three planks. Hang it on a wall and right-click with a fish to mount it. It shows the fish, its size and who caught it. Right-click with an empty hand to take the fish back.

## Settings

There's a settings screen on every loader (Mod Menu on Fabric, the mods list on Forge/NeoForge):

- turn single fish on or off
- catch rate and spawn rate
- lava fishing in the Overworld
- nether fish cap

## Data packs

Each fish's time, weather, height, catch weight and on/off state lives in `data/fishingfrenzy/fish_rules/<fish>.json` and can be changed with a data pack. Biomes can be changed with biome tags. See [docs/DATAPACKS.md](docs/DATAPACKS.md).

## Recipe viewers

JEI, EMI and REI show info pages for the fish and items.

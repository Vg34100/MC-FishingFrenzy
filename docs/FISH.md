# Fishing Frenzy fish

23 fish. Default rules come from `common/src/main/resources/data/fishingfrenzy/fish_rules/<fish>.json` (time, weather, height, catch weight) and the biomes set in `FishManager.java`. "Freshwater" is the `fishingfrenzy:freshwater_fishing_biomes` tag (rivers, plains, forests, meadows, savannas, cherry groves, oceans and beaches).

Every fish has an item, a bucket, a spawn egg and a bait (fish + bone meal = 2 bait). Breeding item is seagrass. All can be cooked except Bonefish and Cobblestone Fish.

| Fish | Biomes | Time | Weather | Height |
|---|---|---|---|---|
| Anchovy | oceans, beaches, deserts, badlands | any | any | any |
| Albacore | warm and cold oceans, beaches | any | any | any |
| Tuna | warm and cold oceans | any | any | 0 to 70 |
| Angler | warm and cold oceans | night | any | 0 to 70 |
| Bonefish | warm oceans | day | clear | 0 to 70 |
| Blue Discus | jungles | any | any | any |
| Dorado | jungles, rivers | day | clear | 0 to 70 |
| Bream | freshwater | night | any | 0 to 70 |
| Bullhead | freshwater | any | any | 0 to 70 |
| Woodskip | freshwater | any | any | 0 to 70 |
| Walleye | freshwater | 11500 to 23000 | any | 0 to 70 |
| Largemouth Bass | freshwater | day | any | 0 to 70 |
| Catfish | freshwater | any | rain | any |
| Carp | rivers, swamps, plains, forests | any | any | 0 to 70 |
| Sturgeon | rivers | any | any | 0 to 70 |
| Rainbow Trout | rivers, mountains, forests | day | any | 0 to 70 |
| Eel | swamps, rivers | night | rain | 0 to 70 |
| Slimejack | swamps | night | rain | 0 to 70 |
| Ice Pip | cold water, icy and snowy biomes | any | any | 0 to 70 |
| Cobblestone Fish | underground | any | any | -10 to 30 |
| Void Salmon | underground | night | thunder | below -40 |
| Lava Eel | nether (lava, Nether rod) | any | any | any |
| Magma Slimejack | basalt deltas (lava, Nether rod) | any | any | any |

Day is 0 to 12000, night is 12000 to 24000.

The End rod fishes the End void and catches End loot rather than these fish.

# Changing fish with a data pack

Every fish's catch and spawn rules are data files, so a data pack (or a modpack's
KubeJS/OpenLoader data folder) can change them per world without touching the mod.

| What | File |
| --- | --- |
| Where it lives (biomes) | `data/fishingfrenzy/tags/worldgen/biome/fish/<fish>.json` |
| When, how high, how often it bites | `data/fishingfrenzy/fish_rules/<fish>.json` |

`<fish>` is the fish's id without the namespace, for example `sturgeon` or `lava_eel`.
The mod's own files are the defaults; copy one into your pack and change it.

## Rules file

```json
{
  "enabled": true,
  "time": { "min": 11500, "max": 23000 },
  "weather": "any",
  "height": { "min": 0, "max": 70 },
  "catch_weight": 15,
  "catch_quality": 1
}
```

Every key is optional. A key you leave out keeps the mod's value, so
`{ "enabled": false }` is a complete file that removes a fish.

- `enabled`: `false` stops the fish from spawning or being caught. It is also
  hidden from the Fish Journal, the same as switching it off in the settings.
- `time`: day time in ticks, 0 to 24000. Noon is 6000 and midnight is 18000. If
  `min` is larger than `max`, the window wraps past midnight.
- `weather`: `any`, `clear`, `rain` or `thunder`. `rain` also bites during thunder.
- `height`: the Y range. Leave out `min` or `max` for no limit, or write
  `"height": "any"`. A range that does not include sea level makes it a cave
  fish, which spawns in cave water instead of at the surface.
- `catch_weight`: how often it bites compared with other fish. Vanilla's cod,
  salmon, pufferfish and tropical fish add up to 100, so a fish with weight 15
  makes up about 15 of every 115 fish caught where it is allowed. `0` means it
  is never caught; it can still spawn.
- `catch_quality`: extra weight per level of luck (Luck of the Sea, the Luck
  effect, the Master Angler bonus), the same as quality in vanilla loot tables.

## Biome tag

A normal biome tag. Use `"replace": true` to swap the biomes out, or leave it
`false` to add to them:

```json
{
  "replace": true,
  "values": [ "minecraft:river", "#minecraft:is_ocean" ]
}
```

Lava fish (Lava Eel, Magma Slimejack) still need Nether lava; their tag only
picks which Nether biomes.

## When changes apply

- Catching uses the new rules right after `/reload`.
- Spawning uses the new time, weather and height rules right after `/reload`.
  Adding biomes where a fish was never spawning needs the world to be loaded
  again, because the game builds each biome's spawn list when the world loads.
- The Fish Journal and JEI/EMI/REI pages show the pack's rules in single
  player. On a server they show the biomes from the pack and the mod's own
  time and weather hints.

## Not in the rules files

Spawn weight and group size are set when the world loads, before data packs
are read, so they stay in the mod. The **Spawn rate** setting scales them for
every fish. A data pack also can't add a brand new kind of fish, because every
fish needs its own mob, items and art, which are registered when the game
starts.

## How catching works

The fishing loot tables (`minecraft:gameplay/fishing/fish` and
`fishingfrenzy:gameplay/lava_fishing`) hold one "fish slot" entry: a cod (or
magma cream) with the custom data `fishingfrenzy_slot`. When a rod rolls that
entry, the mod picks a fish whose rules allow it at the hook right now, by
catch weight. If you replace those loot tables, keep the slot entry, or Fishing
Frenzy fish can't be caught from them.

#!/usr/bin/env python3
"""Check that every fish registered in FishManager has the data files it needs.

The fishing loot table and biome tags are written by hand, so a new fish can
be registered without ever becoming catchable. Run this after adding a fish.
"""
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
JAVA = ROOT / 'common/src/main/java/net/vg/fishingfrenzy/item/fish/FishManager.java'
RES = ROOT / 'common/src/main/resources'
LOOT = [
    RES / 'data/minecraft/loot_table/gameplay/fishing/fish.json',
    RES / 'data/fishingfrenzy/loot_table/gameplay/lava_fishing.json',
    RES / 'data/fishingfrenzy/loot_table/gameplay/void_fishing.json',
]


def loot_names(path):
    if not path.is_file():
        return {}
    found = {}

    def walk(node):
        if isinstance(node, dict):
            if node.get('type') == 'minecraft:item':
                found[node['name']] = node
            for value in node.values():
                walk(value)
        elif isinstance(node, list):
            for value in node:
                walk(value)

    walk(json.loads(path.read_text(encoding='utf-8')))
    return found


def main():
    fish = re.findall(r'new FishRegistry\(\s*"([a-z_]+)"', JAVA.read_text(encoding='utf-8'))
    entries = {}
    for path in LOOT:
        entries.update(loot_names(path))
    lang = json.loads((RES / 'assets/fishingfrenzy/lang/en_us.json').read_text(encoding='utf-8'))
    problems = []
    for name in fish:
        entry = entries.get('fishingfrenzy:' + name)
        if entry is None:
            problems.append(f'{name}: not in any fishing loot table')
            continue
        for cond in entry.get('conditions', []):
            biomes = cond.get('predicate', {}).get('biomes')
            if isinstance(biomes, str) and biomes.startswith('#fishingfrenzy:'):
                tag = RES / 'data/fishingfrenzy/tags/worldgen/biome' / (biomes.split(':', 1)[1] + '.json')
                if not tag.is_file():
                    problems.append(f'{name}: missing biome tag {tag.name}')
        for key in (f'item.fishingfrenzy.{name}', f'entity.fishingfrenzy.{name}'):
            if key not in lang:
                problems.append(f'{name}: missing lang key {key}')
        if not (RES / f'assets/fishingfrenzy/textures/entity/{name}.png').is_file():
            problems.append(f'{name}: missing entity texture')
    for line in problems:
        print(line)
    print(f'{len(fish)} fish checked, {len(problems)} problem(s)')
    return 1 if problems else 0


if __name__ == '__main__':
    sys.exit(main())

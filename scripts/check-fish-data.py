#!/usr/bin/env python3
"""Check that every fish registered in FishManager has the data files it needs.

Each fish needs a rules file (data/fishingfrenzy/fish_rules) and a biome tag
(tags/worldgen/biome/fish) or it is never caught or spawned. Run this after
adding a fish.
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
    lang = json.loads((RES / 'assets/fishingfrenzy/lang/en_us.json').read_text(encoding='utf-8'))
    problems = []
    # Fish are picked by their rules through one "fish slot" entry per table (FishCatchFilter).
    for path in LOOT[:2]:
        text = path.read_text(encoding='utf-8')
        if 'fishingfrenzy_slot' not in text:
            problems.append(f'{path.name}: no fish slot entry')
    for name in fish:
        rules = RES / f'data/fishingfrenzy/fish_rules/{name}.json'
        if not rules.is_file():
            problems.append(f'{name}: missing fish_rules/{name}.json')
        else:
            data = json.loads(rules.read_text(encoding='utf-8'))
            if data.get('weather', 'any') not in ('any', 'clear', 'rain', 'thunder'):
                problems.append(f'{name}: unknown weather {data["weather"]}')
        tag = RES / f'data/fishingfrenzy/tags/worldgen/biome/fish/{name}.json'
        if not tag.is_file():
            problems.append(f'{name}: missing biome tag fish/{name}.json')
        elif not json.loads(tag.read_text(encoding='utf-8')).get('values'):
            problems.append(f'{name}: biome tag fish/{name}.json is empty')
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

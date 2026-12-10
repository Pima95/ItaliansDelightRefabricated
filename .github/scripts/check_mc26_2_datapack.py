#!/usr/bin/env python3
"""Guard the Minecraft 26.2 loot/advancement codec, not the 26.3 format."""
from pathlib import Path
import json

root = Path("src/main/resources/data/italiansdelight")
def walk(value, path):
    if isinstance(value, dict):
        assert "modifier" not in value, (path, "26.3 modifier")
        assert not isinstance(value.get("condition"), dict), (path, "26.3 condition")
        assert value.get("type") != "minecraft:match_block", (path, "26.3 match_block")
        for condition in value.get("conditions", []):
            assert isinstance(condition.get("condition"), str), (path, condition)
        for function in value.get("functions", []):
            assert isinstance(function.get("function"), str), (path, function)
        for child in value.values():
            walk(child, path)
    elif isinstance(value, list):
        for child in value:
            walk(child, path)
loot = list((root / "loot_table").rglob("*.json"))
for path in loot:
    walk(json.loads(path.read_text(encoding="utf-8")), path)
adv = list((root / "advancement").rglob("*.json"))
for path in adv:
    data = json.loads(path.read_text(encoding="utf-8"))
    for criterion in data["criteria"].values():
        if criterion["trigger"] == "minecraft:recipe_unlocked":
            cond = criterion["conditions"]
            assert isinstance(cond.get("recipe"), str) and "recipes" not in cond, path
            recipe = cond["recipe"].split(":", 1)[1]
            assert (root / "recipe" / (recipe+".json")).is_file(), (path, recipe)
print(f"PASSED: Minecraft 26.2 codec of {len(loot)} loot tables and {len(adv)} advancements")

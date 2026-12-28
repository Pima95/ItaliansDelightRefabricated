#!/usr/bin/env python3
"""Static sanity checks for the native advancement Introduction slice (Minecraft 26.3)."""
import json
import re
import struct
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DATA = ROOT / "src/main/resources/data"
ASSETS = ROOT / "src/main/resources/assets/italiansdelight"
INTRO = DATA / "italiansdelight/advancement/introduction"
TAGS = DATA / "italiansdelight/tags/item/advancements/dishes.json"

def read(path):
    return json.loads(path.read_text(encoding="utf-8"))

catalog = read(TAGS)["values"]
assert len(catalog) == 113 == len(set(catalog)), "The frozen food catalog changed"
assert all(x.startswith("italiansdelight:") for x in catalog)
for item in catalog:
    name = item.split(":", 1)[1]
    assert (ASSETS / "items" / (name + ".json")).is_file(), item
    obj = read(INTRO / "tracking" / (name + ".json"))
    assert "display" not in obj and "parent" not in obj, name
    assert obj["criteria"]["obtain"] == {
        "trigger": "minecraft:inventory_changed",
        "conditions": {"items": [{"items": item}]},
    }, name
    assert obj["rewards"] == {"function": "italiansdelight:advancements/count_dish"}, name
assert len(list((INTRO / "tracking").glob("*.json"))) == len(catalog)

names = ["root", "first_chef", "grandmas_kitchen", "master_chef"]
for i, name in enumerate(names):
    advancement = read(INTRO / (name + ".json"))
    assert advancement["display"]["icon"]["id"].startswith("italiansdelight:")
    icon = advancement["display"]["icon"]["id"].split(":", 1)[1]
    assert (ASSETS / "items" / (icon + ".json")).is_file(), icon
    assert advancement["display"]["frame"] == ["task", "task", "goal", "challenge"][i]
    assert advancement["criteria"]
    assert set(advancement["requirements"][0]) == set(advancement["criteria"])
    if i > 0:
        assert advancement["parent"] == "italiansdelight:introduction/" + names[i - 1]
    else:
        assert "parent" not in advancement
        assert advancement["display"]["background"] == "italiansdelight:gui/advancements/backgrounds/terracotta"
    if i > 1:
        assert advancement["criteria"] == {"complete": {"trigger": "minecraft:impossible"}}
assert read(INTRO / "root.json")["criteria"]["first_ingredient"]["conditions"]["items"][0]["items"] == "#italiansdelight:creative/ingredients"
assert read(INTRO / "first_chef.json")["criteria"]["prepared_dish"]["conditions"]["items"][0]["items"] == "#italiansdelight:advancements/dishes"

for language in ["it_it", "en_us"]:
    strings = read(ASSETS / "lang" / (language + ".json"))
    for name in names:
        for part in ["title", "description"]:
            assert strings.get(f"advancements.italiansdelight.introduction.{name}.{part}"), (language, name, part)
    if language == "it_it":
        assert "piatto" in strings["advancements.italiansdelight.introduction.first_chef.description"].lower()

load_tag = read(DATA / "minecraft/tags/function/load.json")
assert "italiansdelight:advancements/load" in load_tag["values"]
load = (DATA / "italiansdelight/function/advancements/load.mcfunction").read_text()
counter = (DATA / "italiansdelight/function/advancements/count_dish.mcfunction").read_text()
assert "scoreboard objectives add id_dishes dummy" in load
assert "scoreboard players add @s id_dishes 1" in counter
assert "matches 25.." in counter and f"matches {len(catalog)}.." in counter
assert "grandmas_kitchen" in counter and "master_chef" in counter

background = ASSETS / "textures/gui/sprites/advancements/backgrounds/terracotta.png"
blob = background.read_bytes()
assert blob.startswith(b"\x89PNG\r\n\x1a\n")
assert struct.unpack(">II", blob[16:24]) == (32, 32)
print(f"OK: {len(names)} visible advancements; {len(catalog)} unique hidden dish trackers; translations, progress, background.")

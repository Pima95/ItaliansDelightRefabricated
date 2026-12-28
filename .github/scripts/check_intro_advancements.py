#!/usr/bin/env python3
"""Regression checks for the native introduction, pasta/risotto and dessert branches."""
import json
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DATA = ROOT / "src/main/resources/data"
ASSETS = ROOT / "src/main/resources/assets/italiansdelight"
MOD = DATA / "italiansdelight"
ADV = MOD / "advancement"
INTRO = ADV / "introduction"
PASTA = ADV / "pasta"
DESSERTS = ADV / "desserts"
FUNC = MOD / "function/advancements"

def read(path):
    return json.loads(path.read_text(encoding="utf-8"))

def name(item):
    return item.split(":", 1)[1]

def items_for(condition):
    items = condition["conditions"]["items"][0]["items"]
    return items if isinstance(items, list) else [items]

def inventory(items):
    return {"trigger": "minecraft:inventory_changed",
            "conditions": {"items": [{"items": items[0] if len(items) == 1 else items}]}}

def variants(item):
    return [item, item + "_serving"] if name(item) in {"lasagna", "pasta_al_forno"} else [item]

def slots(n):
    return {f"dish_{i:02}": {"trigger": "minecraft:impossible"} for i in range(1, n + 1)}

catalog = read(MOD / "tags/item/advancements/dishes.json")["values"]
pasta = [x for x in read(MOD / "tags/item/creative/pasta.json")["values"]
         if not name(x).startswith("raw_") and not x.endswith("_serving")]
risotto = read(MOD / "tags/item/creative/risottos.json")["values"]
assert len(catalog) == len(set(catalog)) == 113
assert len(pasta) == len(set(pasta)) == 25
assert len(risotto) == len(set(risotto)) == 14
assert set(pasta + risotto) <= set(catalog)
for item in catalog:
    assert item.startswith("italiansdelight:")
    assert (ASSETS / "items" / (name(item) + ".json")).is_file(), item
    obj = read(INTRO / "tracking" / (name(item) + ".json"))
    assert "display" not in obj and "parent" not in obj
    assert obj["criteria"] == {"obtain": inventory([item])}
    assert obj["rewards"] == {"function": "italiansdelight:advancements/count_dish"}
assert len(list((INTRO / "tracking").glob("*.json"))) == 113

tree = {
    "introduction/root": (None, "task", 1),
    "introduction/first_chef": ("introduction/root", "task", 1),
    "introduction/grandmas_kitchen": ("introduction/first_chef", "goal", 25),
    "introduction/master_chef": ("introduction/grandmas_kitchen", "challenge", 113),
    "pasta/first_pasta": ("introduction/root", "task", 1),
    "pasta/al_dente": ("pasta/first_pasta", "goal", 5),
    "pasta/roman_tradition": ("pasta/al_dente", "goal", 2),
    "pasta/layer_by_layer": ("pasta/roman_tradition", "task", 1),
    "pasta/king_of_risotto": ("pasta/first_pasta", "challenge", 14),
    "pasta/pasta_every_day": ("pasta/al_dente", "challenge", 25),
    "desserts/a_little_sweetness": ("introduction/root", "task", 1),
    "desserts/pick_me_up": ("desserts/a_little_sweetness", "task", 1),
    "desserts/from_sicily_with_love": ("desserts/pick_me_up", "task", 1),
    "desserts/christmas/italian_christmas": ("desserts/a_little_sweetness", "goal", 2),
    "desserts/christmas/flavors_of_puglia": ("desserts/christmas/italian_christmas", "goal", 3),
    "desserts/christmas/christmas_dilemma": ("desserts/christmas/italian_christmas", "goal", 2),
    "desserts/christmas/nothing_is_missing": ("desserts/christmas/flavors_of_puglia", "goal", 1),
    "desserts/christmas/pastry_chef": ("desserts/christmas/nothing_is_missing", "challenge", 16),
}
translations = [read(ASSETS / "lang" / (lang + ".json")) for lang in ("it_it", "en_us")]
visible = {}
for branch in (INTRO, PASTA, DESSERTS):
    for path in branch.rglob("*.json"):
        obj = read(path)
        if "display" in obj:
            visible[str(path.relative_to(ADV).with_suffix("")).replace("\\", "/")] = obj
assert set(visible) == set(tree)
for key, (parent, frame, count) in tree.items():
    obj = visible[key]
    display = obj["display"]
    icon = display["icon"]["id"]
    assert icon.startswith("italiansdelight:")
    assert (ASSETS / "items" / (name(icon) + ".json")).is_file()
    assert display["show_toast"] is True and display["announce_to_chat"] is True
    assert display["hidden"] is False and display["frame"] == frame
    assert len(obj["requirements"]) == count == len(obj["criteria"])
    assert all(len(group) == 1 for group in obj["requirements"])
    assert set(group[0] for group in obj["requirements"]) == set(obj["criteria"])
    if parent:
        assert obj["parent"] == "italiansdelight:" + parent
        assert "background" not in display
    else:
        assert "parent" not in obj
        assert display["background"] == "minecraft:block/terracotta"
        assert not (ASSETS / "textures/gui/advancements/backgrounds/terracotta.png").exists()
        assert not (ASSETS / "textures/gui/sprites/advancements/backgrounds/terracotta.png").exists()
    for strings in translations:
        assert strings.get(display["title"]["translate"])
        assert strings.get(display["description"]["translate"])

assert visible["introduction/root"]["criteria"]["first_ingredient"] == inventory(["#italiansdelight:creative/ingredients"])
assert visible["introduction/first_chef"]["criteria"]["prepared_dish"] == inventory(["#italiansdelight:advancements/dishes"])
assert visible["introduction/grandmas_kitchen"]["criteria"] == slots(25)
assert visible["introduction/master_chef"]["criteria"] == {name(x): inventory([x]) for x in catalog}
assert visible["pasta/al_dente"]["criteria"] == slots(5)
assert visible["pasta/pasta_every_day"]["criteria"] == {name(x): inventory(variants(x)) for x in pasta}
assert visible["pasta/king_of_risotto"]["criteria"] == {name(x): inventory([x]) for x in risotto}
assert visible["pasta/first_pasta"]["criteria"] == {"pasta": inventory([v for x in pasta for v in variants(x)])}
for x in ["pasta_alla_carbonara", "pasta_all_amatriciana"]:
    assert visible["pasta/roman_tradition"]["criteria"][x] == inventory(["italiansdelight:" + x])
assert visible["pasta/layer_by_layer"]["criteria"] == {"lasagna": inventory(variants("italiansdelight:lasagna"))}

load = (FUNC / "load.mcfunction").read_text()
assert "italiansdelight:advancements/load" in read(DATA / "minecraft/tags/function/load.json")["values"]
assert "scoreboard objectives add id_dishes dummy" in load
assert "scoreboard objectives add id_pastas dummy" in load
sync = (FUNC / "count_dish.mcfunction").read_text().splitlines()
def tracker(item):
    return "italiansdelight:introduction/tracking/" + name(item)

def has(item):
    return f"@s[advancements={{{tracker(item)}=true}}]"

for score in ("id_dishes", "id_pastas"):
    assert sync.count(f"scoreboard players set @s {score} 0") == 1
for item in catalog:
    assert sync.count(f"execute if entity {has(item)} run scoreboard players add @s id_dishes 1") == 1
assert sum(line.endswith("add @s id_dishes 1") for line in sync) == 113
for item in pasta:
    assert sync.count(f"execute if entity {has(item)} run scoreboard players add @s id_pastas 1") == 1
    if len(variants(item)) == 2:
        assert sync.count(f"execute if entity {has(item + '_serving')} unless entity {has(item)} run scoreboard players add @s id_pastas 1") == 1
assert sum(line.endswith("add @s id_pastas 1") for line in sync) == 27
for adv, score, n in [("introduction/grandmas_kitchen", "id_dishes", 25), ("pasta/al_dente", "id_pastas", 5)]:
    for i in range(1, n + 1):
        key = f"dish_{i:02}"
        target = "italiansdelight:" + adv
        assert f"execute if score @s {score} matches {i}.. if entity @s[advancements={{{target}={{{key}=false}}}}] run advancement grant @s only {target} {key}" in sync
migration = read(INTRO / "migrate_progress_v2.json")
assert "display" not in migration and "parent" not in migration
assert migration["criteria"] == {"join": {"trigger": "minecraft:tick"}}
assert migration["rewards"]["function"] == "italiansdelight:advancements/migrate_progress_v2"
migrate = (FUNC / "migrate_progress_v2.mcfunction").read_text()
assert "function italiansdelight:advancements/count_dish" in migrate
for item in catalog:
    assert f"run advancement grant @s only italiansdelight:introduction/master_chef {name(item)}" in migrate
for key, obj in visible.items():
    if not key.startswith("pasta/") or key == "pasta/al_dente":
        continue
    for criterion, condition in obj["criteria"].items():
        for item in items_for(condition):
            assert f"execute if entity {has(item)}" in migrate
            assert f"run advancement grant @s only italiansdelight:{key} {criterion}" in migrate
# The single root may fan out to thematic branches; avoid wide sibling groups
# inside the thematic trees. Parent changes must not affect unlock criteria.
children = Counter(parent for parent, _, _ in tree.values() if parent)
assert children["introduction/root"] == 3
assert all(count <= 2 for parent, count in children.items() if parent != "introduction/root")
for key in tree:
    seen = set()
    while key is not None:
        assert key in tree and key not in seen, key
        seen.add(key)
        key = tree[key][0]

dessert_items = read(MOD / "tags/item/creative/desserts.json")["values"]
desserts = [x for x in dessert_items if not name(x).endswith(("_shell", "_slice", "_serving"))]
assert len(desserts) == len(set(desserts)) == 16

def dessert_variants(item):
    return [x for x in dessert_items if x in (item, item + "_slice", item + "_serving")]

def crafted(recipe):
    recipe_file = MOD / "recipe" / (recipe + ".json")
    obj = read(recipe_file)
    assert obj["type"].startswith("minecraft:crafting_")
    assert obj["result"]["id"] == "italiansdelight:" + recipe
    return {"trigger": "minecraft:recipe_crafted", "conditions": {"recipes": "italiansdelight:" + recipe}}

def consumed(item):
    return {"trigger": "minecraft:consume_item", "conditions": {"item": {"items": "italiansdelight:" + item}}}

assert visible["desserts/a_little_sweetness"]["criteria"] == {"dessert": inventory([v for x in desserts for v in dessert_variants(x)])}
assert visible["desserts/pick_me_up"]["criteria"] == {"tiramisu": crafted("tiramisu")}
assert visible["desserts/from_sicily_with_love"]["criteria"] == {"cannoli": crafted("sicilian_cannoli")}
assert visible["desserts/christmas/italian_christmas"]["criteria"] == {"panettone": crafted("panettone"), "pandoro": crafted("pandoro")}
assert visible["desserts/christmas/flavors_of_puglia"]["criteria"] == {x: inventory(["italiansdelight:" + x]) for x in ("cartellate", "pettole", "vincotto")}
assert visible["desserts/christmas/christmas_dilemma"]["criteria"] == {"panettone": consumed("panettone_slice"), "pandoro": consumed("pandoro_slice")}
assert visible["desserts/christmas/nothing_is_missing"]["criteria"] == {"platter": crafted("christmas_dessert_platter")}
assert visible["desserts/christmas/pastry_chef"]["criteria"] == {name(x): inventory(dessert_variants(x)) for x in desserts}
for x in dessert_items:
    assert (ASSETS / "items" / (name(x) + ".json")).is_file(), x

print("OK: 18 visible advancements, 113 distinct food trackers, native counters, recipe/consumption criteria, migration, translations, layout and vanilla background.")

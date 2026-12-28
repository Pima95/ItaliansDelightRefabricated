#!/usr/bin/env python3
"""Regression checks for the native introduction, pasta/risotto, dessert and curing branches."""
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
CURING = ADV / "curing"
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
    "curing/art_of_aging": ("introduction/root", "task", 1),
    "curing/patience_is_a_virtue": ("curing/art_of_aging", "task", 1),
    "curing/the_butcher": ("curing/patience_is_a_virtue", "goal", 7),
    "curing/the_cheesemaker": ("curing/art_of_aging", "task", 1),
    "curing/a_matter_of_time": ("curing/the_cheesemaker", "goal", 1),
    "curing/say_cheese": ("curing/the_cheesemaker", "challenge", 11),
    "curing/smoked_to_perfection": ("curing/a_matter_of_time", "task", 1),
    "curing/the_aging_cellar": ("curing/the_butcher", "challenge", 12),
}
translations = [read(ASSETS / "lang" / (lang + ".json")) for lang in ("it_it", "en_us")]
visible = {}
for branch in (INTRO, PASTA, DESSERTS, CURING):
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
    assert len(obj["requirements"]) == count
    assert set(c for group in obj["requirements"] for c in group) == set(obj["criteria"])
    if key != "curing/art_of_aging":
        assert count == len(obj["criteria"])
        assert all(len(group) == 1 for group in obj["requirements"])
    assert all(c["trigger"] != "minecraft:recipe_crafted" for c in obj["criteria"].values())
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
assert children["introduction/root"] == 4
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

def obtained(item):
    return inventory(["italiansdelight:" + item])

def consumed(item):
    return {"trigger": "minecraft:consume_item", "conditions": {"item": {"items": "italiansdelight:" + item}}}

assert visible["desserts/a_little_sweetness"]["criteria"] == {"dessert": inventory([v for x in desserts for v in dessert_variants(x)])}
assert visible["desserts/pick_me_up"]["criteria"] == {"tiramisu": obtained("tiramisu")}
assert visible["desserts/from_sicily_with_love"]["criteria"] == {"cannoli": obtained("sicilian_cannoli")}
assert visible["desserts/christmas/italian_christmas"]["criteria"] == {"panettone": obtained("panettone"), "pandoro": obtained("pandoro")}
assert visible["desserts/christmas/flavors_of_puglia"]["criteria"] == {x: inventory(["italiansdelight:" + x]) for x in ("cartellate", "pettole", "vincotto")}
assert visible["desserts/christmas/christmas_dilemma"]["criteria"] == {"panettone": consumed("panettone_slice"), "pandoro": consumed("pandoro_slice")}
assert visible["desserts/christmas/nothing_is_missing"]["criteria"] == {"platter": obtained("christmas_dessert_platter")}
assert visible["desserts/christmas/pastry_chef"]["criteria"] == {name(x): inventory(dessert_variants(x)) for x in desserts}
for x in dessert_items:
    assert (ASSETS / "items" / (name(x) + ".json")).is_file(), x

# Recover earlier possession without re-granting already completed criteria.
retrofit = [
    ("desserts/pick_me_up", "tiramisu", "tiramisu"),
    ("desserts/from_sicily_with_love", "cannoli", "sicilian_cannoli"),
    ("desserts/christmas/italian_christmas", "panettone", "panettone"),
    ("desserts/christmas/italian_christmas", "pandoro", "pandoro"),
    ("desserts/christmas/nothing_is_missing", "platter", "christmas_dessert_platter"),
]
retro = read(INTRO / "migrate_dessert_possession_v3.json")
assert "display" not in retro and "parent" not in retro
assert retro["criteria"] == {"join": {"trigger": "minecraft:tick"}}
assert retro["rewards"]["function"] == "italiansdelight:advancements/migrate_dessert_possession_v3"
retro_fn = (FUNC / "migrate_dessert_possession_v3.mcfunction").read_text()
for adv, key, item in retrofit:
    assert "italiansdelight:" + item in catalog
    assert visible[adv]["criteria"][key] == obtained(item)
    assert f"execute if entity @s[advancements={{{tracker('italiansdelight:' + item)}=true,italiansdelight:{adv}={{{key}=false}}}}] run advancement grant @s only italiansdelight:{adv} {key}" in retro_fn

# The curing catalog is based on actual dried/aged recipe outputs, not raw meats
# or unrelated cooked mortadella. Whole/portion forms are alternate criteria.
meats = read(MOD / "tags/item/creative/meats.json")["values"]
cheeses = read(MOD / "tags/item/creative/cheeses.json")["values"]
dried = ["prosciutto_crudo", "salame", "pancetta", "guanciale", "bresaola", "coppa", "speck"]
aged = ["parmigiano_reggiano", "pecorino_romano", "gorgonzola", "provolone", "scamorza"]
types = ["mozzarella", "bocconcino", "burrata", "ricotta", "mascarpone"] + aged + ["smoked_scamorza"]
hanging = ["fresh_scamorza", "fresh_provolone", "salted_ham", "raw_salame", "prepared_pancetta", "prepared_guanciale", "prepared_bresaola", "prepared_coppa", "smoked_prepared_speck"]

def curing_variants(item, catalog):
    return [x for x in catalog if name(x) in (item, item + "_slice", item + "_wedge", "grated_" + item)]

def grouped(items, catalog):
    return {x: inventory(curing_variants(x, catalog)) for x in items}

for x in dried:
    assert read(MOD / "recipe/cured_meats/drying" / (x + ".json"))["result"]["id"] == "italiansdelight:" + x
for x in aged:
    folder = "drying" if x == "scamorza" else "aging"
    assert read(MOD / "recipe" / folder / (x + ".json"))["result"]["id"] == "italiansdelight:" + x
for item in meats + cheeses:
    assert (ASSETS / "items" / (name(item) + ".json")).is_file(), item
hook = visible["curing/art_of_aging"]
assert hook["requirements"] == [hanging]
assert hook["criteria"] == {x: {"trigger": "minecraft:item_used_on_block", "conditions": {"location": {"type": "minecraft:location_check", "predicate": {"block": {"blocks": "italiansdelight:cheese_hook", "state": {"cheese": x}}}}}} for x in hanging}
blockstates = read(ASSETS / "blockstates/cheese_hook.json")
assert set(hanging) <= {part.get("when", {}).get("cheese") for part in blockstates["multipart"]}
aged_products = [v for x in dried for v in curing_variants(x, meats)] + [v for x in aged for v in curing_variants(x, cheeses)]
assert visible["curing/patience_is_a_virtue"]["criteria"] == {"aged_product": inventory(aged_products)}
assert visible["curing/the_butcher"]["criteria"] == grouped(dried, meats)
assert visible["curing/the_cheesemaker"]["criteria"] == {"cheese": inventory(cheeses)}
assert visible["curing/a_matter_of_time"]["criteria"] == {"aged_cheese": inventory([v for x in aged for v in curing_variants(x, cheeses)])}
assert visible["curing/say_cheese"]["criteria"] == grouped(types, cheeses)
assert visible["curing/smoked_to_perfection"]["criteria"] == {"smoked": inventory(curing_variants("smoked_scamorza", cheeses))}
assert visible["curing/the_aging_cellar"]["criteria"] == {**grouped(dried, meats), **grouped(aged, cheeses)}

print("OK: 26 visible advancements, native possession/consumption/hanging criteria, 113 trackers, migration, layout and vanilla background.")

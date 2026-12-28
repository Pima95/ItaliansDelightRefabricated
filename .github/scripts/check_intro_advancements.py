#!/usr/bin/env python3
"""Regression checks for the native introduction, pasta/risotto, dessert, curing and remaining thematic branches."""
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
tree.update({
    "agriculture/fertile_soil": ("introduction/root", "task", 1),
    "agriculture/green_gold": ("agriculture/fertile_soil", "task", 1),
    "agriculture/ancient_olive": ("agriculture/green_gold", "goal", 1),
    "agriculture/sweet_harvest": ("agriculture/green_gold", "task", 1),
    "agriculture/almonds_for_everyone": ("agriculture/sweet_harvest", "task", 1),
    "agriculture/winemaker": ("agriculture/fertile_soil", "task", 1),
    "agriculture/among_the_vines": ("agriculture/winemaker", "goal", 2),
    "agriculture/thats_hot": ("agriculture/winemaker", "task", 1),
    "agriculture/ghost_pepper": ("agriculture/thats_hot", "goal", 1),
    "agriculture/italian_farmer": ("agriculture/almonds_for_everyone", "challenge", 9),
    "pizza/hands_in_the_dough": ("introduction/root", "task", 1),
    "pizza/pizza_maker": ("pizza/hands_in_the_dough", "task", 1),
    "pizza/simple_margherita": ("pizza/pizza_maker", "goal", 1),
    "pizza/four_flavors": ("pizza/pizza_maker", "goal", 1),
    "pizza/united_we_pizza": ("pizza/four_flavors", "task", 1),
    "pizza/more_than_pizza": ("pizza/hands_in_the_dough", "goal", 2),
    "pizza/italian_pizzeria": ("pizza/simple_margherita", "challenge", 23),
    "beverages/first_press": ("introduction/root", "task", 1),
    "beverages/drop_of_gold": ("beverages/first_press", "task", 1),
    "beverages/fresh_juice": ("beverages/first_press", "task", 1),
    "beverages/art_of_fermentation": ("beverages/fresh_juice", "task", 1),
    "beverages/cheers": ("beverages/art_of_fermentation", "task", 1),
    "beverages/exceptional_vintage": ("beverages/cheers", "goal", 1),
    "beverages/italian_cellar": ("beverages/art_of_fermentation", "challenge", 7),
    "table/everyone_to_the_table": ("introduction/root", "task", 1),
    "table/perfect_appetizer": ("table/everyone_to_the_table", "task", 1),
    "table/sunday_lunch": ("table/perfect_appetizer", "goal", 4),
    "table/italian_feast": ("table/everyone_to_the_table", "challenge", 10),
    "table/enjoy_your_meal": ("table/sunday_lunch", "challenge", 95),
})
translations = [read(ASSETS / "lang" / (lang + ".json")) for lang in ("it_it", "en_us")]
visible = {}
for branch in (INTRO, PASTA, DESSERTS, CURING, ADV / 'agriculture', ADV / 'pizza', ADV / 'beverages', ADV / 'table'):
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
assert children["introduction/root"] == 8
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

# Remaining themes: immutable catalogs, native counters and trigger contracts.
import re
JAVA = ROOT / "src/main/java/dev/italiansdelight"
def placed(items):
    return {"trigger": "minecraft:placed_block", "conditions": {"location": {
        "type": "minecraft:location_check",
        "predicate": {"block": {"blocks": items[0] if len(items) == 1 else items}}}}}
def mod(items):
    return ["italiansdelight:" + item for item in items]
for key in list(tree)[26:]:
    for c in visible[key]["criteria"].values():
        if c["trigger"] == "minecraft:inventory_changed":
            for item in items_for(c):
                if item.startswith("italiansdelight:"):
                    assert (ASSETS / "items" / (name(item) + ".json")).is_file(), item
        elif c["trigger"] == "minecraft:placed_block":
            blocks = c["conditions"]["location"]["predicate"]["block"]["blocks"]
            for block in [blocks] if isinstance(blocks, str) else blocks:
                assert (ASSETS / "blockstates" / (name(block) + ".json")).is_file(), block
crops = ["olives","almonds","cherries","grapes","white_grapes","chili_pepper","ghost_pepper","basil","cardoon"]
assert visible["agriculture/italian_farmer"]["criteria"] == {x: inventory(mod([x])) for x in crops}
assert visible["agriculture/among_the_vines"]["criteria"] == {"red": placed(mod(["grape_stem"])), "white": placed(mod(["white_grape_stem"]))}
pizza_source = (JAVA / "common/pizza/PizzaDisplayNames.java").read_text()
presets = re.findall(r'add\(presets, "([^"]+)"', pizza_source)
assert len(presets) == len(set(presets)) == 23
assert set(visible["pizza/italian_pizzeria"]["criteria"]) == set(presets)
assert all(c == {"trigger": "minecraft:impossible"} for c in visible["pizza/italian_pizzeria"]["criteria"].values())
events = (JAVA / "common/advancement/AdvancementEvents.java").read_text()
assert "wholePresetId(data)" in events and "slicePresetId(slice)" in events
assert "quarters.size() == 4" in events and "WINE_QUALITY, 0) >= 75" in events
assert len(visible["beverages/italian_cellar"]["criteria"]) == 7
share = ["cooked_pizza","lasagna","pasta_al_forno","pollo_alla_cacciatora","pollo_alla_diavola","frittata_di_patate","frittata_al_formaggio","frittata_con_pancetta","salsiccia_funghi_e_patate","cold_cuts_board","cheese_board","mixed_board","almond_cake","cherry_tart","tiramisu","panettone","pandoro","ciambellone","christmas_dessert_platter"]
assert len(share) == len(set(share)) == 19
assert set(p.stem for p in (ADV / "table/tracking").glob("*.json")) == set(share)
table_sync = (FUNC / "count_table.mcfunction").read_text()
assert "scoreboard objectives add id_table dummy" in load
for item in share:
    tracker = read(ADV / "table/tracking" / (item + ".json"))
    assert "display" not in tracker and "parent" not in tracker
    assert tracker["rewards"] == {"function": "italiansdelight:advancements/count_table"}
    assert tracker["criteria"] == {"placed": {"trigger": "minecraft:impossible"} if item == "cooked_pizza" else placed(mod([item]))}
    assert f"@s[advancements={{italiansdelight:table/tracking/{item}=true}}] run scoreboard players add @s id_table 1" in table_sync
assert table_sync.count("run scoreboard players add @s id_table 1") == 19
for i in range(1, 11):
    key = f"dish_{i:02}"
    assert f"execute if score @s id_table matches {i}.." in table_sync
    assert f"run advancement grant @s only italiansdelight:table/italian_feast {key}" in table_sync
edible = ["pasta_with_tomato_sauce","pasta_with_pesto","pasta_with_almond_pesto","pasta_with_almond_pesto_and_speck","spicy_olive_pasta","pasta_with_ricotta_and_pancetta","pasta_alla_carbonara","pasta_alla_gricia","pasta_all_amatriciana","pasta_with_speck_and_gorgonzola","pasta_all_arrabbiata","pasta_alla_sorrentina","pasta_ai_quattro_formaggi","pasta_alla_boscaiola","pasta_alla_crudaiola","pasta_alla_cenere","pasta_with_mortadella_and_ricotta","pasta_with_mushroom_and_scamorza","pasta_with_ragu","pasta_alla_puttanesca","pasta_with_salmon","pasta_alla_zozzona","lasagna_serving","cannelloni","pasta_al_forno_serving","risotto_with_tomato_sauce","risotto_with_mushroom","risotto_with_scamorza_and_olives","risotto_with_parmigiano","risotto_with_speck_and_gorgonzola","risotto_with_pumpkin","risotto_ai_quattro_formaggi","risotto_with_almonds","risotto_with_pancetta","risotto_with_ragu","risotto_with_salmon","risotto_with_sausage","risotto_with_mushrooms_and_sausage","risotto_with_chili_pepper","pollo_alla_cacciatora_serving","pollo_alla_diavola_serving","frittata_di_patate_slice","frittata_al_formaggio_slice","frittata_con_pancetta_slice","spezzatino_con_patate","salsiccia_e_patate","salsiccia_funghi_e_patate_serving","carne_alla_pizzaiola","merluzzo_gratinato","scamorza_alla_pizzaiola","polpette_al_sugo","polpette_di_ricotta","polpette_fritte","involtini_di_carne","cotoletta_alla_milanese","cotoletta_di_pollo","mozzarella_in_carrozza","bruschetta","olive_bruschetta","mushroom_bruschetta","prosciutto_bruschetta","bresaola_and_parmigiano","mozzarella_salad","burrata_salad","potato_salad","rice_salad","mortadella_sandwich","prosciutto_sandwich","speck_sandwich","salame_sandwich","fried_panzerotto","baked_panzerotto","pettole","calzone","arancino_with_ragu","arancino_with_prosciutto","taralli","grissini","grissini_with_prosciutto","grape_cherry_fruit_salad","cherry_jam_toast","almond_cake_slice","cherry_tart_slice","almond_biscuits","cherry_biscuits","sicilian_cannoli","tiramisu_serving","panettone_slice","pandoro_slice","ciambellone_slice","almond_nougat","chocolate_almonds","cartellate","hot_chocolate","pizza_slice"]
assert len(edible) == len(set(edible)) == 95
assert visible["table/enjoy_your_meal"]["criteria"] == {x: {"trigger": "minecraft:consume_item", "conditions": {"item": {"items": "italiansdelight:" + x}}} for x in edible}
assert all((ASSETS / "items" / (x + ".json")).is_file() for x in edible)
assert len(list(ADV.rglob("*.json"))) >= 55
mixins = read(ROOT / "src/main/resources/italiansdelight.mixins.json")["mixins"]
assert {"InventoryChangeTriggerMixin", "PizzaResultSlotMixin", "OliveBoneMealMixin"} <= set(mixins)
assert read(INTRO / "migrate_remaining_v4.json")["rewards"]["function"] == "italiansdelight:advancements/migrate_remaining_v4"
print("OK: 55 visible advancements, eight sections, native counters, 19 placement trackers, component criteria, migrations and vanilla background.")

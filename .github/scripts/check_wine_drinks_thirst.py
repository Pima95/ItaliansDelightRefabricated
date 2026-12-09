#!/usr/bin/env python3
"""Guard native drinkability, compatibility tags and TWT2 values for the 1.2.0 branch."""
import json
from pathlib import Path

root = Path("src/main/resources/data")
java = Path("src/main/java/dev/italiansdelight/common")
items = (java / "registry/ModItems.java").read_text(encoding="utf-8")
bottle = (java / "item/WineBottleItem.java").read_text(encoding="utf-8")
effects = (java / "item/WineDrinkEffects.java").read_text(encoding="utf-8")
drink_ids = (
    "sheep_milk_bottle", "sheep_milk_bucket",
    "apple_juice_bottle", "golden_apple_juice_bottle",
    "grape_juice_bottle", "white_grape_juice_bottle",
    "cherry_juice_bottle", "olive_oil_bottle",
    "wine_bottle", "white_wine_bottle", "cherry_wine_bottle",
    "mead_bottle", "cider_bottle", "hot_chocolate",
)

def values(path):
    return json.loads((root / path).read_text(encoding="utf-8"))["values"]

tag_drinks = set(values("c/tags/item/drinks.json"))
tag_bottle = set(values("c/tags/item/drink_containing/bottle.json"))
tag_bucket = set(values("c/tags/item/drink_containing/bucket.json"))
thirst = values("italiansdelight/thirstwastaken2/drinks/italiansdelight_beverages.json")

for name in drink_ids:
    key = "italiansdelight:" + name
    assert key in thirst, "Missing Thirst Was Taken 2 entry: " + name
    assert key in (tag_bottle if name.endswith("_bottle") or name == "hot_chocolate" else tag_bucket), name
    assert (key in tag_drinks) == (name != "olive_oil_bottle"), name
    record = thirst[key]
    assert isinstance(record["thirst"], int) and 0 <= record["thirst"] <= 20
    assert isinstance(record.get("quenched", 0), int) and 0 <= record.get("quenched", 0) <= 20

# An oil bottle may be drunk, but cannot hydrate: the explicit TWT2
# override prevents default fallback, and no broad c:drinks tag is given.
assert thirst["italiansdelight:olive_oil_bottle"]["thirst"] == 0
for name in ("whey_bottle", "rennet", "apple_cider_vinegar",
             "red_wine_vinegar_bottle"):
    assert "italiansdelight:" + name not in tag_drinks
    assert "italiansdelight:" + name not in thirst

for name in ("WINE_BOTTLE", "WHITE_WINE_BOTTLE",
             "CHERRY_WINE_BOTTLE", "MEAD_BOTTLE", "CIDER_BOTTLE"):
    start = items.index("public static final Item " + name + " = register(")
    end = items.index(";", start)
    definition = items[start:end]
    assert "DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK" in definition, name
    assert "usingConvertsTo(Items.GLASS_BOTTLE)" in definition, name
    assert "ModDataComponents.WINE_QUALITY, 0" in definition, name

assert "finishUsingItem(ItemStack stack, Level level, LivingEntity user)" in bottle
assert "WineDrinkEffects.apply(stack, user)" in bottle
for token in ("durations(", "potency(", "absorption(",
              "getOrDefault(ModDataComponents.WINE_QUALITY, 0)",
              "MAX_DURATION = 12000", "MAX_AMPLIFIER = 2",
              "MAX_ABSORPTION = 20.0F", "isBeneficial()"):
    assert token in effects, token

# Hot chocolate is a standalone bottled drink with a cup-shaped sprite.
key = "italiansdelight:hot_chocolate"
assert thirst[key] == {"thirst": 4, "quenched": 0}
for path in ("farmersdelight/tags/item/drinks.json",
             "dehydration/tags/item/hydrating_drinks.json",
             "toughasnails/tags/item/thirst/4_thirst_drinks.json",
             "toughasnails/tags/item/hydration/40_hydration_drinks.json"):
    assert key in values(path), path
assert key not in values("dehydration/tags/item/stronger_hydrating_drinks.json")
hydration = json.loads((root / "italiansdelight/hydration_items/italiansdelight_drinks.json").read_text(encoding="utf-8"))
assert key in hydration["4"]["items"]
assert key not in hydration["2"]["items"] and key not in hydration["6"]["items"]
start = items.index("public static final Item HOT_CHOCOLATE = register(")
end = items.index(";", start)
assert "ConsumableItem::new" in items[start:end]
assert "drinkBottleProperties(Consumables.DEFAULT_DRINK)" in items[start:end]
recipe = json.loads((root / "italiansdelight/recipe/cooking/hot_chocolate.json").read_text(encoding="utf-8"))
assert recipe["container"] == {"id": "minecraft:glass_bottle", "count": 1}
assert recipe["result"]["id"] == key
assert recipe["ingredients"] == ["#italiansdelight:custard_milk", "minecraft:cocoa_beans", "minecraft:sugar"]
print("PASSED: all 14 consumable drinks mapped; TWT2, hot chocolate and wine-quality effect hooks checked")

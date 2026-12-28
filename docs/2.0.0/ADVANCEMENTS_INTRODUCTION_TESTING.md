# Advancement introduction — initial playable slice (2.0.0)

Implemented **only the Introduction branch**: four visible advancements, plus invisible per-dish tracking data. No other thematic branch has been implemented.

## Design and verification

- Native Minecraft 26.3 advancement JSONs in `data/italiansdelight/advancement/introduction/`, translated in Italian and English.
- Root uses an Italian's Delight olive icon and a pixelated terracotta background. The actual Italian flag is not an existing registered item.
- First chef uses an existing **prepared pasta dish** icon, never a chef's hat.
- Farm crops and prepared food are matched using vanilla `minecraft:inventory_changed`; **obtaining an item cannot prove that the player personally cooked it**. First-chef wording is deliberately honest about this; detecting actual pot output requires a separate event hook and is deferred.
- Each distinct prepared dish has an **invisible, one-time native advancement**. Its reward function increments `id_dishes`. Once the counter reaches 25, Grandma unlocks; once it reaches 113, Master Chef unlocks. No Java, scoreboard polling or ticking is required.
- The catalog is a **frozen snapshot of 113 unique obtainable prepared dishes** from the 2.0.0 creative tags for pasta, risotti, mains, appetizers, street food, desserts and cooked pizza. Raw dough, shells and ingredients are excluded. Pizza flavors share one cooked-pizza item and count once; servings and whole dishes can be separate item IDs. **Do not silently expand the catalog** without updating tracker JSONs, threshold and test.
- Existing recipe advancements stay untouched. This is a new root tab separate from Farmer's Delight.
- No hotfix, texture, hanging food model or hitbox was modified.

## Manual smoke test

1. On Java 25 with Minecraft 26.3 and the compatible Farmer's Delight build, launch `gradlew.bat runClient`.
2. In a **fresh test world**, acquire `italiansdelight:olives`. Open the Advancements screen: the tab with olive icon and terracotta background should appear and **Benvenuto in Italia!** should be earned.
3. Obtain `italiansdelight:pasta_with_tomato_sauce`. **Un vero chef** should unlock. It reflects obtaining a prepared dish, not the method of preparation.
4. Check `/scoreboard players get @s id_dishes` in a cheats-enabled test world (or inspect the scoreboard using an operator account). Giving the **same food again must not increase the score**; another different prepared food should increase it by 1.
5. Obtain 25 different catalog dishes and check **La cucina della nonna**. For a fast layout preview, use `/advancement grant @s only italiansdelight:introduction/grandmas_kitchen` in a separate temporary world.
6. For **Maestro**, obtain each of the 113 catalog items. The score should reach 113. To preview the frame without collecting everything, use `/advancement grant @s only italiansdelight:introduction/master_chef` in a separate test world.
7. Save/quit, rejoin and verify that the scoreboard and advancement progress persist. Check client resource reload, English and Italian text, and a dedicated server.

**Important test note:** `/advancement revoke` does **not** reset the scoreboard nor all the hidden tracking advancements. Use a fresh test world or explicitly revoke the tracking progress and reset scores together. After a resource reload, the `id_dishes` objective may already exist; the harmless create-objective warning does not clear scores.

## Implementation references

- Vanilla Minecraft's advancement architecture and criteria, including `requirements`, `rewards.function` and display frame semantics.
- Farmer's Delight Refabricated generated examples: `main/root.json`, `main/master_chef.json` and `main/place_cooking_pot.json`; this branch follows their separate root + JSON criterion pattern.
- Minecraft Java Edition 26.3 changes: `recipe_crafted` and `recipe_unlocked` criteria use `recipes`, not legacy `recipe_id` / `recipe`. These are deliberately **not** needed in this first slice.

# Advancements — Introduction + Pasta and Risotto + Desserts (2.0.0)

Three playable sections only: 18 visible advancements in one tab. The remaining planned branches are not implemented.

## Implementation and reference

- Minecraft 26.3 root background references the **vanilla terracotta** texture `minecraft:block/terracotta` directly. Custom terracotta texture removed.
- All eighteen visible advancements explicitly enable toast and chat. The root is deliberately **not silent**, unlike the usual vanilla/Farmer's Delight root, to address maintainer feedback. Already completed advancements do not replay toast on login.
- Follow the [Farmer's Delight Refabricated 26.3 implementation](https://github.com/MehVahdJukaar/FarmersDelightRefabricated/tree/fabric/latest/26.3/src/generated/resources/data/farmersdelight/advancement/main): `root.json` uses bare texture IDs, `master_chef.json` and `plant_all_crops.json` use one AND requirement for each separate collectible/action. IDR uses the same native advancement progress UI.
- Master of Italian Cuisine has 113 independent inventory criteria. The previous frozen catalog treats whole and serving forms as separate IDs and cooked pizza as one ID, as before. No catalog expansion in this change.
- Grandma's Kitchen and Al Dente are arbitrary distinct-count targets, not fixed subsets. Vanilla AND requirements expose 25 and 5 progress slots; hidden per-dish trackers award them through a native reward function. The function derives scores from the actual completed trackers, rather than blindly incrementing a saved score. Same dish repeatedly never adds progress. Pasta counts whole lasagna / serving and whole pasta al forno / serving as alternate forms, once per dish; raw forms do not count.
- A one-time invisible `minecraft:tick` advancement runs migration from the existing 113 hidden trackers; it restores accumulated intro progress and recognizes previously obtained pasta/risotto. It does not poll every tick after completion. Old artificially granted completions without associated tracker history cannot be reconstructed. Achievements completed during migration may produce the normal toast/chat once; previously completed IDs are not intentionally re-announced.
- Pasta and risotto branch uses inventory criteria for prepared dishes. This is intentionally a collection test, not proof of personal cooking (Farmer's Delight cooking pots do not reliably use vanilla crafting criteria; the source awards used recipes on taking the result). Text is honest: obtain, not cook. Dedicated cooking action triggers remain to be implemented/approved separately. The six visible names are those approved.
- No changes to recipes, item registry, models, hitboxes, GUI rendering code, dependencies or the Farmer's Delight advancement tree.

- Layout: three thematic paths from the existing root, at most two children for any non-root advancement. Vanilla arranges the coordinates; panning is still normal when the tree exceeds the viewport. Existing advancement IDs and criteria remain unchanged.
- Desserts/Christmas: craft tiramisu, cannoli, panettone, pandoro and the full Christmas platter using the original crafting recipes; 26.3 uses the `recipes` field. Eat both Christmas cake slices through the native consumption trigger. First dessert, three Puglia products and 16 distinct desserts use inventory criteria; whole food and portions are alternate forms. Raw and fried cannoli shells are excluded; the cooked cannolo counts. No historical migration for the new crafting/consumption advancements because prior actions were not recorded.

## Manual smoke test

1. Use Java 25, Minecraft 26.3, the project's compatible Farmer's Delight, and `gradlew.bat runClient`. Test a **fresh** world with cheats enabled, then a previous test world.
2. Run `/give @s italiansdelight:olives`. Expect the Welcome to Italy toast and chat, and a plain vanilla terracotta background (no brick pattern or magenta checkerboard).
3. Give `italiansdelight:pasta_with_tomato_sauce`. Expect A True Chef and Pasta, Naturally! to complete. Hover over Grandma's Kitchen, Master of Italian Cuisine and Al Dente: expect 1/25, 1/113 and 1/5 respectively.
4. Give the same pasta again: counters unchanged. Give `italiansdelight:pasta_with_pesto`, `italiansdelight:pasta_alla_carbonara`, `italiansdelight:pasta_all_amatriciana`, `italiansdelight:pasta_with_ragu`. Expect Roman Tradition and Al Dente notifications, plus progress 5/25 and 5/113. Five pasta types need not be held simultaneously.
5. Give a cooked lasagna and then a lasagna serving: intro counts each catalog ID, Pasta Every Day counts one logical type. Give a raw lasagna: must not count.
6. Obtain risottos separately: King of Risotto uses 14 requirements; Pasta Every Day uses 25 prepared pasta types. Grandma's Kitchen completes at 25 unique catalog IDs, Master at 113.
7. Save/quit, rejoin and verify progress persists. On a previously used world, the migration should recover progress from the legacy trackers; once migration is complete rejoining again must not increase the count. Check English and Italian, resource reload and dedicated server.
8. For debugging only: `/scoreboard players get @s id_dishes` and `/scoreboard players get @s id_pastas`. No scoreboard display is required.

Use a separate temporary world for `/advancement grant @s everything` preview tests: that command bypasses conditions and can award hidden tracking progress as well. A fresh world is the reliable reset for this test; revoking only a visible advancement does not reset hidden tracker history.

## Dessert and layout smoke test

- Pan the vanilla advancement window; verify Pasta, Introduction and Desserts branch directly from the Italian root and Christmas is a subtree of Desserts. Previous advancement completion must remain intact.
- Obtain any prepared dessert: A Little Sweetness unlocks. A raw or fried cannoli shell must not count.
- Use the crafting table recipes for tiramisu and cannoli; the corresponding achievements should unlock. Merely giving yourself the resulting items should not count for these two crafting achievements.
- Craft panettone and pandoro independently; Italian Christmas displays 1/2 then completes. Eat both cake slices to unlock Christmas Dilemma (1/2 then complete).
- Obtain cartellate, pettole, vincotto (3 separate criteria). Craft the full platter using its existing nine-ingredient recipe; that unlocks Nothing Is Missing.
- Collect the prepared dessert catalog: The Pastry Chef shows 16 native criteria. Collecting a whole cake and its slice cannot count twice. It includes the creative dessert category's hot chocolate and Christmas platter.
- Rejoin the world to ensure native progress persists.

## Automated checks

`python3 .github/scripts/check_intro_advancements.py` validates the 18 visible nodes, actual item IDs, criteria groups and toast flags, threshold slots, distinct catalogs, migrated criteria, translation keys and vanilla background reference, recipe IDs, consume criteria and parent graph. GitHub Actions also builds with Java 25. A successful build alone does not establish in-game rendering or toast behavior.

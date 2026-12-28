# Advancements — Introduction + Pasta and Risotto + Desserts + Curing (2.0.0)

Four playable sections only: 26 visible advancements in one tab. The remaining planned branches are not implemented.

## Implementation and reference

- Minecraft 26.3 root background references the **vanilla terracotta** texture `minecraft:block/terracotta` directly. Custom terracotta texture removed.
- All twenty-six visible advancements explicitly enable toast and chat. The root is deliberately **not silent**, unlike the usual vanilla/Farmer's Delight root, to address maintainer feedback. Already completed advancements do not replay toast on login.
- Follow the [Farmer's Delight Refabricated 26.3 implementation](https://github.com/MehVahdJukaar/FarmersDelightRefabricated/tree/fabric/latest/26.3/src/generated/resources/data/farmersdelight/advancement/main): `root.json` uses bare texture IDs, `master_chef.json` and `plant_all_crops.json` use one AND requirement for each separate collectible/action. IDR uses the same native advancement progress UI.
- Master of Italian Cuisine has 113 independent inventory criteria. The previous frozen catalog treats whole and serving forms as separate IDs and cooked pizza as one ID, as before. No catalog expansion in this change.
- Grandma's Kitchen and Al Dente are arbitrary distinct-count targets, not fixed subsets. Vanilla AND requirements expose 25 and 5 progress slots; hidden per-dish trackers award them through a native reward function. The function derives scores from the actual completed trackers, rather than blindly incrementing a saved score. Same dish repeatedly never adds progress. Pasta counts whole lasagna / serving and whole pasta al forno / serving as alternate forms, once per dish; raw forms do not count.
- A one-time invisible `minecraft:tick` advancement runs migration from the existing 113 hidden trackers; it restores accumulated intro progress and recognizes previously obtained pasta/risotto. It does not poll every tick after completion. Old artificially granted completions without associated tracker history cannot be reconstructed. Achievements completed during migration may produce the normal toast/chat once; previously completed IDs are not intentionally re-announced.
- Pasta and risotto branch uses inventory criteria for prepared dishes. This is intentionally a collection test, not proof of personal cooking (Farmer's Delight cooking pots do not reliably use vanilla crafting criteria; the source awards used recipes on taking the result). Text is honest: obtain, not cook. The maintainer explicitly requested inventory acquisition for production objectives. The six visible names are those approved.
- No changes to recipes, item registry, models, hitboxes, GUI rendering code, dependencies or the Farmer's Delight advancement tree.

- Layout: four thematic paths from the existing root, at most two children for any non-root advancement. Vanilla arranges the coordinates; panning is still normal when the tree exceeds the viewport. Existing advancement IDs remain unchanged; the five recipe criteria below change trigger but retain their criterion names.
- Desserts/Christmas: obtain the whole tiramisu, cannolo, panettone, pandoro and full Christmas platter. All five former recipe crafting criteria use `inventory_changed`. The item just needs to enter the inventory once; it need not be held in the selected hotbar slot or remain there indefinitely. Eat both Christmas cake slices through the native consumption trigger. First dessert, three Puglia products and 16 distinct desserts use inventory criteria; whole food and portions are alternate forms for the general dessert collection. Raw/fried cannoli shells are excluded.
- One-time migration `migrate_dessert_possession_v3` restores the five updated criteria from previously completed per-dish trackers. This preserves existing progress and recognizes recorded historic possession. No unrecorded past events can be reconstructed.
- Curing: actual insertion of one of nine processing products on the hanging hook uses vanilla `item_used_on_block` with a block-state location predicate, following the interaction-based vanilla pattern. Merely owning/placing a hook or removing a product is not the criterion. Collect 7 dried meats, 11 finished cheese types, and 12 matured/dried products (7 meats + 5 cheeses). Whole/portion forms are alternate representations; raw preparations do not count toward finished collections. Cooked mortadella is not a dried meat and smoked scamorza counts as a separate finished cheese but not as a separate aged/dried type. Production goals recognize obtaining finished items, not personal aging or smoking.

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

- Pan the vanilla advancement window; verify Pasta, Introduction, Desserts and Curing branch directly from the Italian root and Christmas is a subtree of Desserts. Previous advancement completion must remain intact.
- Obtain any prepared dessert: A Little Sweetness unlocks. A raw or fried cannoli shell must not count.
- Obtain tiramisu and cannoli through `/give`, trading, picking up, or crafting. The corresponding achievements should unlock once each. On an existing world, previously tracked possession should be restored automatically.
- Obtain panettone and pandoro independently; Italian Christmas displays 1/2 then completes. Eat both cake slices to unlock Christmas Dilemma (1/2 then complete).
- Obtain cartellate, pettole, vincotto (3 separate criteria). Obtain the full platter without requiring its recipe; that unlocks Nothing Is Missing.
- Collect the prepared dessert catalog: The Pastry Chef shows 16 native criteria. Collecting a whole cake and its slice cannot count twice. It includes the creative dessert category's hot chocolate and Christmas platter.
- Rejoin the world to ensure native progress persists.

## Curing smoke test

- Place the hanging hook: this alone must not award The Art of Aging. Hang `raw_salame` on it: expect a toast. Try a mature salame on a fresh hook in a separate world; it is not a processing state and must not unlock The Art of Aging.
- Obtain `salame`, then `salame_slice`: expect 1/7 for The Butcher and 1/12 for The Aging Cellar, not 2/7 or 2/12. Obtain the other six dried meats separately.
- Obtain mozzarella or a fresh cheese: The Cheesemaker. Obtain parmigiano reggiano: A Matter of Time. Obtain smoked scamorza: Smoked to Perfection. Test that fresh precursors do not count toward 11 finished cheese varieties.
- Test the 7/7, 11/11 and 12/12 native counters and toast; use a test world, not forced advancement grants, to validate genuine conditions. Rejoin to check persistence.

## Automated checks

`python3 .github/scripts/check_intro_advancements.py` validates the 26 visible nodes, actual item IDs, criteria groups and toast flags, threshold slots, distinct catalogs, migrated criteria, translation keys and vanilla background reference, possession, hanging-state and consume criteria, catalog membership and parent graph. GitHub Actions also builds with Java 25. A successful build alone does not establish in-game rendering or toast behavior.


## Collaudo dei quattro rami aggiunti (55 avanzamenti visibili)

- Agricoltura: pianta entrambe le viti in momenti diversi, controlla il contatore 2/2; raccogli i 9 prodotti. Pianta quattro alberelli d'ulivo 2×2, lascia ampio spazio, usa farina d'ossa fino alla crescita monumentale.
- Pizza: ottieni impasto, pizza cotta, Margherita intera, quattro quarti diversi; ricomponi quattro fette nella griglia di crafting e prendi il risultato (anche shift-click). Testa gusti duplicati e tutti i 23 gusti, interi o in fetta.
- Bevande: primo salto valido nella vasca con ingrediente; nessuna attribuzione se vasca piena, vuota o incompatibile. Ottieni olio, succhi e prodotti fermentati. Verifica vino a qualità 74 e 75, nonché idromele a 100 (non è vino). 
- Tavola: piazza dieci piatti differenti, ripeti lo stesso piatto senza incremento; prova la pizza cotta. Ottieni quattro portate e consuma cibi e porzioni; controlla i progressi dopo riavvio.
- Tutti i rami: toast/chat, contatori, traduzioni IT/EN, una scheda con sfondo terracotta vanilla.

### Stagionatura accelerata (mondo di prova, comandi abilitati)

```mcfunction
/give @s italiansdelight:cheese_hook
/give @s italiansdelight:raw_salame
```

Piazza il gancio, appendi il salame crudo, mantieni il chunk caricato e lancia:

```mcfunction
/tick sprint 24020t
```

Raccogli il salame. Per il Parmigiano conserva lo stesso procedimento su superficie adatta/rastrelliera, usando:

```mcfunction
/give @s italiansdelight:fresh_parmigiano_reggiano
/tick sprint 72020t
```

Esegui il secondo comando soltanto dopo aver posato il formaggio fresco. I tempi delle ricette sono 24000 e 72000 tick rispettivamente; il margine di 20 tick è opzionale. Per aumentare continuamente la velocità: `/tick rate 100`; ripristino `/tick rate 20`, interruzione sprint `/tick sprint stop`, stato `/tick query`. `/time add` e `randomTickSpeed` non accelerano questi timer delle block entity. 

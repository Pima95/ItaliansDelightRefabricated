# Minecraft 1.20.1 — Release preparation

**Candidate:** `1.2.0-mc1.20.1-forge`. One native JAR for Forge and legacy NeoForge; publish only after author approval. No new branch, tag or published release.

## Validation snapshot

At [0eb2cea](https://github.com/Pima95/ItaliansDelightRefabricated/commit/0eb2ceaad5e571b67e778fa450dcb4b376fe5d7d), [CI 46298383905](https://github.com/Pima95/ItaliansDelightRefabricated/actions/runs/46298383905) passed 8/9 jobs: audit, Java 17 build, Forge 47.1.3 API compile, both Forge client smoke profiles, base GameTests (including pizza oven fuel), and same packaged JAR server startup on Forge 47.4.10 and NeoForge 47.1.106. The Serene Seasons GameTest failed because the fixture was desert; the following commit corrects this obsolete precondition. User reported completing manual Forge testing. No claim that all newer commits are validated.

## Source parity

Compared the source Git trees of main `dd0d7cef35a6d74a3db9448c07172ea57767f64a` and Forge `0eb2ceaad5e571b67e778fa450dcb4b376fe5d7d`.

| Source files | Main | Forge | Notes |
| --- | ---: | ---: | --- |
| Recipe JSON | 283 | 270 | All retained blobs identical |
| Loot table JSON | 182 | 169 | All retained blobs identical |
| Modern item definitions | 380 | 367 | All retained blobs identical |
| Blockstates | 184 | 173 | 12 adapted sign states, almond autumn fruit state, 2 new fluid states |
| Texture directory files | 638 | 633 | 9 unavailable-block textures omitted, 4 sign sprites added; all retained original blobs identical |
| License and attribution files | 5 | 5 | Byte-identical |
| Serene Seasons tag files | 9 | 9 | Byte-identical |

The 13 excluded recipe/item/loot families are pale oak/poplar barrel, brewing barrel, crushing tub, crop stake and cheese aging rack variants, plus olive/almond/fruit cherry shelves (not available in vanilla 1.20.1). Legacy output normalization is intentional; generated resources differ from source JSON. This audit is not proof of complete gameplay equivalence. Generated whey and almond sign texture aliases are documented in the porting log.

## Optional native profiles

Run the following separately in Java 17. Use `runGameTestServer` plus the given arguments or `runClient` to explore manually. Do not combine different thirst mods in one test profile.

| Mod | Native artifact | Arguments | Scope |
| --- | --- | --- | --- |
| JEI 15.20.0.134 | Maven | -Pwith_jei=true | Previous client smoke passed |
| Serene Seasons 9.1.0.2 | CF 6398227 + GlitchCore 5787839 | -Pwith_serene_seasons=true | Calendar, leaf growth, greenhouse, tags; rerun pending |
| Thirst Was Taken 1.4.0 | CF 6660408 | -Pwith_thirst=twt | Native registration and drink values; pending |
| Thirst Was Taken 2 1.10.1 | CF 9340941 | -Pwith_thirst=twt2 | API drink values; pending |
| Tough As Nails 9.2.0.171 | CF 5815863 + GlitchCore | -Pwith_thirst=tan | Thirst API and tags; pending |
| Create 6.0.8 | CF 7178761 | -Pwith_create=true | Actual pipe endpoint + simulated and executed tank transfer; pending |
| Create Crafts & Additions 1.3.3 | CF 7208610 | -Pwith_create=true -Pwith_createaddition=true | Startup and Create endpoint with add-on present; pending |

Dehydration 1.20.1 is Fabric-only, not a native Forge option. No automatic claim of support for any optional profile until its actual test passes. Even successful Create endpoint tests do not certify powered pumps, contraptions or every add-on recipe. Thirst API checks do not certify all live consumption behavior.

## NeoForge client test (author)

Use a fresh Minecraft 1.20.1 instance with NeoForge 47.1.106, Java 17, Farmer's Delight 1.3.4 file 8765179 and the exact non-sources JAR built by Forge. First test without optional mods. Then enable JEI and Serene Seasons/GlitchCore separately. Check creative tab, pizzas, slice stacking, oven fuels, cheese vat, brewing barrel, orchard seasons, boat/sign models and save/reopen. Keep logs. Do not load a newer-version save.

## Release gate

- [x] Forge manual gameplay confirmed by author.
- [x] Source-tree parity audit (see above).
- [x] Prior build and real packaged server startup on both loaders.
- [ ] Latest CI all required checks green; resolve optional profile failures or explicitly document unsupported integrations.
- [ ] NeoForge client manual verification with exact same JAR.
- [ ] Actual multiplayer and full Create automation are not certified; document limitation.
- [ ] Review remaining third-party asset provenance. Original legal files are preserved; unresolved artist-level and Rustic/Alcocraft notices are described in the inherited NeoForge release document. Do not invent attribution.
- [ ] Approve final version, changelog, dependency list and JAR hash.
- [ ] Author explicitly authorizes publication.

Required dependency on CurseForge/Modrinth: original Farmer's Delight. Optional JEI and Serene Seasons (GlitchCore is Serene Seasons' dependency, not mandatory for IDR). Do not advertise unverified optional integrations as certified. Mark Forge and NeoForge only after final client verification.

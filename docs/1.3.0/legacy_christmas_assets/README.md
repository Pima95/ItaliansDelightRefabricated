# Legacy Christmas assets — 1.3.0

Maintainer-supplied assets recovered from the original Italian's Delight on 2026-12-05. Original project credits, declared MIT license and outstanding per-file provenance checks: [CREDIT](../../../CREDIT.md), [THIRD_PARTY_NOTICES](../../../THIRD_PARTY_NOTICES.md). Preserve upstream notices and confirm asset-specific provenance before release.

## Imported resources

Four original 16×16 inventory PNGs (panettone, panettone_slice, pandoro, pandoro_slice) are in `src/main/resources/assets/italiansdelight/textures/item/`. Their four models use the current singular `item/` texture path, `italiansdelight` namespace and `minecraft:item/generated` parent. Four modern item definitions in `items/` point to these models.

Two unmodified 64×64 block atlases, `panettone_texture_block.png` and `pandoro_texture.png`, are in `textures/block/`. All seven original PNGs were verified against the uploaded Git blob hashes.

## Archived resources

- `panettone_block.json` and `pandoro_block.json` are legacy item-model wrappers, not the 3D block models. Their parent references point to missing geometries in the old namespace. Keep these out of the active resource pack until the actual geometries/UVs are recovered or reconstructed.
- `pandoro_dough.json` and `pandoro_dough.png` are preserved as references only: the approved scope explicitly avoids a separate sweet dough ingredient.

## Remaining implementation

The original geometry was not supplied. Reconstructed models now use the unchanged atlases, with new crumb textures based on the slice palettes, four progressive stages, matching grid hitboxes, registrations, translations, creative group, cutting and crafting. In-game placement, rendering and consumption remain to be tested.

Recipe audit at import: existing `farmersdelight:wheat_dough` is used in cherry biscuits; `minecraft:sugar` and `minecraft:egg` are used in existing recipes. Milk is supported through `#c:drinks/milk`; `italiansdelight:cream_bowl` and grapes exist. Raisins are now implemented using a furnace; butter, candied fruit and vanilla are explicitly excluded by the maintainer. Use existing ingredients such as cream, wheat dough, sugar and eggs. Vincotto remains part of the wider Christmas update. No new sweet dough item. If using a baking stage, dedicated raw panettone/pandoro preparations need separate approval and assets; they are not generic sweet dough.

The initial asset import did not include registrations; the subsequent implementation adds them. Build and in-game tests remain pending.

# Guida permanente al porting Forge — Minecraft 1.20.1

Avvio 29/11/2026; branch esclusivo forge/mc-1.20.1. Base NeoForge 5bc28b227f21461c892b5d2c8049fa8762a972d3 (CI 46053554351 success); riferimento Fabric dd0d7cef35a6d74a3db9448c07172ea57767f64a. Non confondere i risultati NeoForge con quelli Forge. Stato: conversione iniziale, non compilata, non collaudata, non pubblicabile.

## Regole
- Non modificare main, NeoForge o altri branch; nessun merge, tag o pubblicazione senza approvazione.
- Forge nativo; niente Fabric API, Sinytra Connector o runtime NeoForge. Conservare mod ID italiansdelight, package dev.italiansdelight, ID dei contenuti, ricette, quantità, bilanciamento, meccaniche, traduzioni e texture approvate.
- Escludere solo varianti di contenuti realmente assenti in vanilla 1.20.1, motivandole. Le 13 esclusioni del porting NeoForge (pioppo, quercia pallida, mensole) restano valide. Non eliminare alberi IDR, ricette, integrazioni o test per far passare il compilatore. Verificare anche i riferimenti a blocchi/item introdotti in 1.21 (tuff, copper, crafter, trial chambers ecc.) prima di decidere ulteriori esclusioni.
- Preservare Apache-2.0, NOTICE, CREDIT, THIRD_PARTY_NOTICES e licenza crate. Attribuzioni legacy ancora da verificare prima della distribuzione.
- Nessuna garanzia di downgrade mondi 26.x/1.21.1; usare un mondo nuovo. Versione 1.2.0-mc1.20.1-forge provvisoria.
- Riutilizzare i test NeoForge adattandoli alla piattaforma, mantenendo i criteri di verifica; non segnare test non effettuati.

## Toolchain e dipendenze
Java 17, Mojang mappings, Forge 47.4.10, FG 6 ([6.0,6.2)), Gradle 8.8. Versioni iniziali da collaudare, non range certificati.
- Farmer's Delight originale 1.3.4 (CF 8765179): obbligatorio. https://www.curseforge.com/minecraft/mc-mods/farmers-delight/files/8765179 ; upstream https://github.com/vectorwing/FarmersDelight/tree/1.20 .
- JEI 15.20.0.134 (CF 8419086): API opzionale, runtime opt-in. https://www.curseforge.com/minecraft/mc-mods/jei/files/8419086 .
- Serene Seasons 9.1.0.2 (CF 6398227): compileOnly; verificare GlitchCore e API prima di attivare runtime. https://www.curseforge.com/minecraft/mc-mods/serene-seasons/files/6398227 .
- Thirst Was Taken, Thirst Was Taken 2, Tough As Nails, Dehydration: cercare versioni native Forge 1.20.1, testare separatamente dati, API, idratazione, consumo e contenitori. Non importare gli artefatti NeoForge. Create/Create Crafts & Additions: mantenere compatibilità dati e capability; test estesi di automazione dopo approvazione, come deciso per NeoForge.
- Riferimenti: https://docs.minecraftforge.net/en/1.20.1/ ; https://docs.minecraftforge.net/en/fg-6.x/ .

## Conversione
1. [x] Branch derivato da CI verde, guida permanente.
2. [x] Prima configurazione ForgeGradle, Java 17, metadata mods.toml, build/run separati, mixin refmap, dipendenze iniziali e CI.
3. [ ] Inventario completo Java/risorse e differenze rispetto allo snapshot NeoForge e al riferimento Fabric. Verificare ID e parità.
4. [ ] Entry point FMLJavaModLoadingContext, registri DeferredRegister/RegisterEvent, Forge bus, client separato. Sostituire ResourceLocation.fromNamespaceAndPath/parse con API 1.20.1, costruttori e firme vanilla; Java 21 -> 17.
5. [ ] Data Components -> NBT tipizzato: pizza intera/cruda, spicchi, cargo pala, qualità vino; preservare copia, stacking, serializzazione, valori e sincronizzazione. PortNbt/BlockEntity/SavedData -> CompoundTag e firme 1.20.1 senza HolderLookup. Non perdere dati o azzerare qualità.
6. [ ] Fluidi -> Forge FluidType, FluidStack NBT, IFluidHandler/IFluidHandlerItem, LazyOptional, invalidateCaps, capability ITEM/BE, conservare 250/1000 mB, simulazione ed esecuzione, no duplicazione.
7. [ ] Ricette -> serializers 1.20.1, Ingredient JSON legacy (item/tag/array), result item/count e NBT solo se previsto, remainder; upstream FD Cooking Pot/Cutting Board; adattare custom ingredient e tool action senza cambiare costi. Loot/advancements/worldgen/tags/biome modifiers e formati legacy. I percorsi plurali sono già rimappati solo in output; gli schemi JSON non sono ancora convertiti. Rivedere integralmente il normalizzatore NeoForge storico prima del runtime.
8. [ ] Rendering e GUI, colori piante, tint e modelli pizza, barche/cartelli (sostituire enumExtensions con equivalente Forge 1.20.1), particelle, fluidi, networking, mixin target e refmap. API JEI 15, Serene Seasons e mod opzionali.
9. [ ] Build pulito senza classi Forge/NeoForge miste, controlli metadata/JAR/Java 17/attribuzioni. Nessun test escluso per far passare la build.
10. [ ] GameTest server, client con/senza JEI, crescita e stagioni, pizze e macchine, formaggi, alberi, viti, peperoncini, fluidi/fermentazione, crafting, salvataggi e multiplayer; mod opzionali separate. CI verde non equivale a verifica gameplay.
11. [ ] README e changelog definitivi, report release e hash del JAR; approvazione utente prima della pubblicazione.

## Registro
- 29/11/2026: primo lotto toolchain. Il sorgente Java NeoForge e i test sono conservati intenzionalmente: compileJava può fallire finché la conversione non è completata. Le trasformazioni JSON NeoForge sono archiviate nel commit base e non applicate a Forge; vanno convertite con schemi 1.20.1. Conservate le riparazioni tecniche delle texture in output. Nessuna prova client/server eseguita.

- Primo commit toolchain: 1a957514242f1fdae7bfd01759ae9f77f91f7e9f; inventario strutturale ricorsivo (non troncato): 2799 file, 196 Java, 1914 JSON, 270 recipe JSON nel sorgente, 633 file texture. Questo non è ancora un audit semantico.
- Secondo lotto: convertiti 8 file Java (helper ResourceLocation, controllo ModList, bus e reload listener delle equivalenze pizza, import RegisterEvent per menu/particelle/ricette, commenti compatibilità). Le registrazioni e i serializer richiedono ancora verifica sul classpath Forge. Non è stato alterato alcun ID, algoritmo, valore, contenuto o texture. Entry point, NBT e registrazioni restanti da convertire; CI non ancora verificata.

- Terzo lotto: verificata CI 46209138529 del secondo commit: audit verde, risoluzione toolchain/dipendenze riuscita, compileJava rosso per API NeoForge/1.21.1 e mapping mixin FD. Convertiti costruttore entry point Forge, registrazioni menu/particelle/cartelli/fluidi con RegisterEvent, estensioni client dei 17 FluidType e della pala tramite initializeClient, MenuScreens nel setup client, eventi tick END per divisione pizza e smoke test. Conservati gli ID, RGB, percorsi texture, regole fluidi e test. Nessun test client/server eseguito; registri componenti, capability, altri registri, NBT, mixin e API vanilla ancora da convertire. Non considerare il lotto una build funzionante.

- Quarto lotto: audit CI 46263779282 verde, compilazione ancora rossa (245 diagnostiche). Registrazioni native per blocchi, item, barche, block entity, ricette, tab creativa, tree placers e feature; adattati tool action, copia proprietà, costruttori legno e grower (ulivo mantiene il 2x2 antico). Sostituito evento NeoForge di estensione valid blocks con accessor Mixin che conserva l'intero set vanilla/FD. Codec, attributi, NBT, classi dei blocchi, barche/renderer e API FD ancora da adattare. Nessuna prova runtime, nessun contenuto eliminato.

- Quinto lotto: introdotto archivio NBT tipizzato sotto italiansdelight con gli stessi quattro nomi e codec dei componenti, lettura senza creazione di tag, scrittura con validazione e default solo sugli item appropriati. Convertiti primi chiamanti pizza e vino, mantenuto NBT anvil/lore/custom al forno; nutrizione fetta calcolata dall'NBT via hook Forge anziché componente FOOD. Restano da migrare gli altri chiamanti (block entity, pala, crafting, JEI, mixin, GameTest e registrazione item), da verificare la firma tooltip FD e la parità stacking tra fette equivalenti. Nessuna compilazione/runtime verificata per questo lotto.

- Sesto lotto: migrati ulteriori accessi NBT in blocchi pizza, forno, fermentazione, crafting, rendering e mixin; default item ora impliciti nell'adattatore NBT. Ripristinati attributi mattarello/pala tramite hook Forge legacy, mantenuti UUID, valori e assenza attributi della pala carica; PotionUtils per acqua. Verificate le firme sorgente upstream FD 1.20 per cutting board, knife tag, advancement e danno utensile; disabilitato remap solo per il metodo FD non vanilla. Rimangono altri chiamanti e test, firme vanilla e persistenza block entity; compilazione ancora da verificare. La parità di stacking delle fette rimane aperta.

- Settimo lotto: persistenti block entity formaggi, vasca, forno, pizze, pigiatoio, fermentatore e SavedData del sale passati alle firme CompoundTag/ContainerHelper 1.20.1, mantenuti campi e codec; adattati i chiamanti del drop con contenuto. Barrel e cauldron con tank verranno convertiti insieme alle capability nel lotto successivo. Test di salvataggio e sincronizzazione ancora da adeguare ed eseguire.

- Ottavo lotto: tank e bridge passati a FluidStack NBT e ForgeCapabilities; LazyOptional con invalidate/revive per barrel e cauldron; provider di item collegato via AttachCapabilitiesEvent, mantenendo contenitori a volume fisso, 250/1000 mB, SIMULATE/EXECUTE e isolamento dei liquidi virtuali. Convertiti salvataggio, renderer/import e guardie contro perdita NBT. I test delle capability e le integrazioni JEI/Create restano da convertire e verificare; nome classe NeoForgeFluidItemContainers temporaneamente conservato per evitare rinomini durante il porting.

- Nono lotto: ricette pizza crafting/smelting/smoking e tre serializer formaggi passati alle firme legacy Container/ResourceLocation/FriendlyByteBuf; mantenuti dati, tempi, quantità, matching, whey, container e remainder. Adattati primi chiamanti macchine e JEI; conversione JSON in output, ulteriori chiamanti (incluso plugin JEI, mixin furnace e GameTest), validazione di rete e build sono ancora aperti. Nessun test escluso.

- Decimo lotto: normalizzatore output Forge per ricette (ingredienti legacy, alternative, acqua con partial NBT, tool action FD, risultati cooking/cutting), alias tag, advancement, loot e biome modifier. Verificati esempi sorgente FD 1.20. Mantiene i file sorgente e fallisce esplicitamente su componenti/predicati non convertiti; richiede verifica processResources e reload in gioco, inclusi eventuali tag esterni non coperti e modelli legacy. Nessuna ricetta o texture rimossa.

- Converted the 1.21 split item/default interactions to Forge 1.20.1 Block#use, preserving the original interaction helpers and main-hand default fallback. Runtime verification of offhand and empty-hand behavior pending.

- Converted remaining placement, cauldron tick and client event subscriptions to Forge; migrated cheese-vat JEI category from RecipeHolder to direct recipe objects. Compile/runtime checks pending.

- Verified Forge's upstream 1.20.1 AbstractFurnaceBlockEntity patch: burn is an instance method with RegistryAccess, Recipe, NonNullList and maxStackSize. Port the remainder hook without MixinExtras and restore the RegistryAccess argument in recipe assembly/result contracts. Verify actual Mixin application and furnace/smoker transactions in a running world.

- Migrate existing network and gameplay GameTest assertions to the Forge 1.20.1 packet/NBT/capability interfaces; empty vanilla cauldron is not a block entity and should not retain the IDR capability. Optional Create API and all actual test runs remain to be verified; no tests are disabled by this migration.

- Ripresa 29/11/2026 dal commit 700871879558700bcd34eb5969dec58c30b0fee4: CI 46267517640 audit verde, compileJava rosso (315 errori). Lotto API legacy: costruttori cartelli, registrazione flammability tramite invoker, confronto ItemStack NBT, accesso NBT menu forno, firme fluidi, danno utensili, cibo, effetti e GameTest. Il flag noTerrainParticles non esiste in 1.20.1: rimosso dalle Properties, resta da ripristinare il comportamento cosmetico equivalente sul client. Nessun ID, ricetta, valore di flammability o test rimosso. Restano da convertire override dei blocchi, GUI/rendering, tree placer, serializer cooking, container forno, integrazioni opzionali e JEI. Compilazione e runtime da verificare.

- Lotto successivo: visibilità override di 15 classi blocco, eliminazione codec blocco non presenti in 1.20.1, firme cloneItemStack legacy e confronto NBT nel pigiatoio. Ripristinate le operazioni Container del forno (lettura, rimozione, sostituzione, clear, dirty e reset progresso input) e migrati accessi NBT delle categorie/esempi JEI e metodi List Java 21. Restano da verificare build e runtime, incluse le transazioni forno e il rendering JEI. Nessun test rimosso; nessuna modifica a main/NeoForge.

- CI 46270472707: audit verde, compileJava 84 errori (prima 315). Convertite firme foglie, viti, peperoncini, bonemeal, blocchi pizza/formaggio e raccolta tramite Block#use main-hand; aggiornato pick-block e acqua in bottiglia. Verificato TomatoBlock upstream FD 1.20: il fallback raccolta vanilla FD produrrebbe pomodori e la sua logica bonemeal riconosce le viti tomato, quindi il peperoncino conserva la propria logica. Restano da verificare interazioni mano secondaria, bonemeal, crescita e pick-block in gioco. Nessuna modifica alle quantità di raccolta.

- Convertiti gli otto registri tree placer tramite MapCodec.codec() senza modificare geometria o JSON. I serializer dinamici forno e affumicatore delegano il formato JSON/rete ai serializer vanilla 1.20.1 e ricostruiscono la ricetta IDR; conservati tempi, esperienza, ingredienti, risultato e categoria. Aggiunto GlitchCore Forge 1.20.1 0.0.1.1 (CF 5787839) come compileOnly per Serene Seasons 9.1; runtime opzionale da verificare. Test ancora da eseguire.

- Rendering legacy: VertexConsumer 1.20.1 con endVertex esplicito, modello pala carica registrato come ResourceLocation aggiuntiva Forge, GUI forno usa le coordinate della texture vanilla furnace, vasca e fermentatore usano sprite animati dal block atlas e percorsi effettivi dei PNG (aceto di mele con sprite cider come ModFluids). JEI 15.20 usa addRecipeArrow/addAnimatedRecipeArrow/addAnimatedRecipeFlame anziché i widget introdotti in 15.56. Restano da verificare visivamente GUI, colori, clipping, animazioni, modello pala e JEI; nessun asset modificato.

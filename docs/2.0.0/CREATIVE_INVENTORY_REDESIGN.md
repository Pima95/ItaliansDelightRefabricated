# 2.0.0 — Riorganizzazione dell'inventario creativo
**Data:** 11 dicembre 2026 — revisione 12 dicembre 2026  
**Stato:** approvati dal maintainer: pannello a una colonna, filtri diretti senza sottocategorie, tutte le varianti visibili e icone ricavate esclusivamente dagli oggetti già presenti nella mod. La scelta puntuale delle icone e la tassonomia restano proposte operative; prima implementazione del pannello e dei tag in corso di collaudo.  
**Base:** Minecraft 26.3 / Fabric, branch `feature/2.0.0`, commit `7f5d433fe7321f1c868cde564e1bbd58d0900f54` (1.3.0).  
**Priorità:** primo intervento della 2.0.0, in risposta al feedback della community.

## 1. Obiettivo
La scheda Italian's Delight è diventata troppo lunga. Il feedback propone una navigazione analoga a MrCrayfish's Furniture Mod: Refurbished, con blocchi e utilità, natura, cibi e ingredienti, ulteriormente suddivisi per tipologia. Conservare tutti gli oggetti oggi disponibili e permettere di raggiungere una famiglia di contenuti senza scorrere centinaia di elementi. Non cambiare ricette, registrazioni di item/blocchi, dati dei mondi, effetti, bilanciamento o asset degli alimenti.

## 2. Studio della soluzione di MrCrayfish
Riferimento ispezionato: repository [MrCrayfishFurnitureMod-Refurbished](https://github.com/MrCrayfish/MrCrayfishFurnitureMod-Refurbished), branch upstream 26.1.2, commit [192af84](https://github.com/MrCrayfish/MrCrayfishFurnitureMod-Refurbished/commit/192af84c84b5cac1b06613d69609a4ddfc1bf15f). Non è codice verificato per Minecraft 26.3.

- [ModCreativeTabs.java](https://github.com/MrCrayfish/MrCrayfishFurnitureMod-Refurbished/blob/192af84c84b5cac1b06613d69609a4ddfc1bf15f/common/src/main/java/com/mrcrayfish/furniture/refurbished/core/ModCreativeTabs.java): una scheda principale raccoglie gli oggetti in ordine esplicito.
- [CreativeFilters.java](https://github.com/MrCrayfish/MrCrayfishFurnitureMod-Refurbished/blob/192af84c84b5cac1b06613d69609a4ddfc1bf15f/common/src/main/java/com/mrcrayfish/furniture/refurbished/client/CreativeFilters.java): categorie tramite tag di item, oggetti-icona e tooltip; widget a sinistra della GUI, quattro filtri visibili alla volta, frecce e rotellina. Clic normale seleziona una categoria, Ctrl/Shift alternano più categorie. All'apertura carica le categorie e aggiorna la griglia selezionando gli stack già presenti nella scheda principale. La lista del menu viene ripopolata e lo scroll riportato all'inizio. Nasconde i pulsanti passando a schede diverse e ripulisce i riferimenti ai widget alla chiusura; reset al logout. Usa eventi e servizi del suo Framework.
- [CreativeModeInventoryScreenMixin.java](https://github.com/MrCrayfish/MrCrayfishFurnitureMod-Refurbished/blob/192af84c84b5cac1b06613d69609a4ddfc1bf15f/common/src/main/java/com/mrcrayfish/furniture/refurbished/mixin/client/CreativeModeInventoryScreenMixin.java): intercetta lo scroll e personalizza il titolo della propria scheda.
- [Filters](https://github.com/MrCrayfish/Filters): progetto separato dello stesso autore che generalizza l'idea dei filtri per tag. Non assumere compatibilità con 26.3 o con tutte le nostre piattaforme; non introdurlo come dipendenza obbligatoria.
- Licenza del codice upstream MIT; [ASSETS_LICENSE](https://github.com/MrCrayfish/MrCrayfishFurnitureMod-Refurbished/blob/192af84c84b5cac1b06613d69609a4ddfc1bf15f/ASSETS_LICENSE) distinta e riservata. Adottare il concetto con codice e grafica originali; nessun riutilizzo degli sprite o del Framework. Se si decidesse di riusare codice MIT, conservare avvisi e attribuzioni.

**Differenza critica:** upstream deduplica usando un insieme di Item (identità dell'item). In Italian's Delight le pizze cruda, cotta e in spicchi condividono gli ID fra i gusti, distinguendosi attraverso data component. Deduplicare per Item o identificatore perderebbe quasi tutte le varianti. Il nostro filtro deve preservare ogni stack distinto per item e componenti.

## 3. Analisi della base attuale
- [ModItemGroups.java](https://github.com/Pima95/ItaliansDelightRefabricated/blob/7f5d433fe7321f1c868cde564e1bbd58d0900f54/src/main/java/dev/italiansdelight/common/item/group/ModItemGroups.java) registra un'unica CreativeModeTab tramite FabricCreativeModeTab, chiave `italiansdelight:italiansdelight_group`, titolo `itemGroup.italiansdelight.main`, icona pizza cotta. Contiene 404 chiamate dirette output.accept di oggetti delle registry class, oltre ai cicli e agli esempi pizza generati dinamicamente. Il numero di chiamate non è un conteggio runtime degli stack distinti.
- La sequenza attuale tiene insieme 16 varianti per diverse attrezzature in legno, tre famiglie di legni/frutteti, colture, ingredienti, liquidi, formaggi, salumi, pizze e piatti. È un catalogo già curato, da preservare come ordine canonico.
- [PizzaCreativeSamples.java](https://github.com/Pima95/ItaliansDelightRefabricated/blob/7f5d433fe7321f1c868cde564e1bbd58d0900f54/src/main/java/dev/italiansdelight/common/pizza/PizzaCreativeSamples.java) costruisce esempi con componenti reali dalle ricette/preset, incluse due pizze miste (cruda e cotta). Non aggiungere copie generiche vuote che duplicano la Bianca; non ricreare gli stack partendo dai soli ID.
- [ItaliansDelightClient.java](https://github.com/Pima95/ItaliansDelightRefabricated/blob/7f5d433fe7321f1c868cde564e1bbd58d0900f54/src/main/java/dev/italiansdelight/ItaliansDelightClient.java) è l'entrypoint per inizializzazioni client; `italiansdelight.mixins.json` ha già una sezione client separata. Nessun riferimento a GUI deve entrare nell'inizializzazione comune/server.

## 4. UX approvata: una scheda, filtri diretti in una colonna
La navigazione a livelli è respinta dal maintainer. Tutte le categorie sono filtri indipendenti allo stesso livello: il clic su qualsiasi pulsante cambia esclusivamente gli stack mostrati nella griglia. Non apre altri menu, non sostituisce i pulsanti con sottocategorie e non richiede Indietro.

Layout approvato (rettifica del 12 dicembre): una sola colonna verticale di pulsanti-icona a sinistra della scheda creativa esistente, nello spirito di Refurbished Furniture. La precedente scelta a due colonne è superata. Tutti fisso in alto e cinque filtri scorrevoli visibili alla volta, approvati dal maintainer; ridurre il numero solo se lo spazio non basta. Frecce e rotellina sul pannello consentono di raggiungere tutti gli altri pulsanti. Dimensioni e numero di pulsanti visibili da verificare in Minecraft 26.3.

```text
 [Tutti]           (fisso)
    ↑
 [Blocchi e utilità]
 [Natura]
 [Cibi e ingredienti]
 [Ingredienti]
 [Formaggi]
    ↓
 --- continuazione tramite scroll ---
 [Carne e salumi]
 [Pizze]
 [Pasta]
 [Risotti]
 [Secondi]
 [Antipasti e contorni]
 [Street food e snack]
 [Dolci]
 [Bevande e liquidi]
 [Piazzabili]
```

Con cinque filtri scorrevoli su quindici, offset 0..10. Le frecce non sono categorie. L'ordine resta fisso: cambiare filtro non modifica la posizione del pannello, ma riporta la griglia degli item all'inizio. Clic Cibi e ingredienti = tutti i cibi, ingredienti e liquidi; clic Pizze = tutte le pizze senza aprire altri filtri. Blocchi e utilità riunisce macchinari, conservazione, costruzione, trasporto e strumenti; Natura riunisce vegetazione, colture, semi e raccolto. Queste famiglie sono ordinate internamente, non pulsanti figli.

Per la prima iterazione selezione singola; Tutti ripristina il catalogo completo. Nessun Ctrl/Shift multiselezione per ora. Tooltip IT/EN con nome della categoria, indicatore della selezione, icone di item esistenti, grafica originale in stile vanilla. Lasciare libero il lato destro per JEI. Il filtro non tocca la ricerca globale, la hotbar salvata, l'inventario giocatore o altre schede. A scale GUI con spazio insufficiente ridurre il numero di pulsanti visibili mantenendo una colonna; se non entra senza sovrapposizioni, ripiegare sulla lista completa. Nessun oggetto fittizio, slot separatore o registro nuovo.

## 5. Tassonomia piatta proposta (da approvare)
I 16 pulsanti (Tutti compreso) sono allo stesso livello; i gruppi descrittivi nella tabella non costituiscono gerarchie UI. Le categorie aggregate sono unioni di insiemi di stack, non menu che contengono pulsanti.

| Pulsante | Contenuto completo | Icona proposta |
|---|---|---|
| Tutti | Catalogo integrale, ordine attuale | Pala della pizza — `ModItems.PIZZA_PEEL` |
| Cibi e ingredienti | Unione di tutti i filtri gastronomici, ogni stack una sola volta | Insalata di mozzarella — `ModItems.MOZZARELLA_SALAD` |
| Blocchi e utilità | Pizza Oven, Cheese Vat, Crushing Tub, Barrel, Brewing Barrel, rastrelliere, gancio, casse, tutti i legni lavorati e derivati, arredo, barche, pali e strumenti; tutte le varianti | Caldaia — `ModBlocks.CHEESE_VAT` |
| Natura | Alberi, tronchi naturali, foglie, arboscelli, piante selvatiche, colture, semi e raccolti di tutte le specie | Arboscello d'ulivo — `ModBlocks.OLIVE_SAPLING` |
| Ingredienti | Sale, ragù, pesti, crema, pangrattato, sfoglie, frutta e verdure, tagli crudi, cagliata, colture, uvetta, vincotto | Ragù — `ModItems.RAGU` |
| Formaggi | Freschi, stagionati, affumicati, spicchi, fette, grattugiati, in ordine per famiglia | Parmigiano Reggiano — `ModItems.PARMIGIANO_REGGIANO` |
| Carne e salumi | Salsiccia, preparazioni intermedie, salumi interi e fette | Salame — `ModItems.SALAME` |
| Pizze | Tutti i preset crudi, cotti e in spicchi, comprese le due pizze miste presenti nel catalogo | Pizza Margherita — `ModItems.COOKED_PIZZA` |
| Pasta | Pasta, lasagna, pasta al forno, cannelloni, comprese preparazioni e porzioni | Carbonara — `ModItems.PASTA_ALLA_CARBONARA` |
| Risotti | Tutti i risotti; insalata di riso se scelta anche come primo | Risotto ai funghi — `ModItems.RISOTTO_WITH_MUSHROOM` |
| Secondi | Carne, pesce, frittate, secondi vegetariani, preparazioni piazzabili e porzioni | Frittata di patate — `ModBlocks.FRITTATA_DI_PATATE` |
| Antipasti e contorni | Bruschette, taglieri, insalate, bresaola e parmigiano | Tagliere misto — `ModBlocks.MIXED_BOARD` |
| Street food e snack | Panini, panzerotti, calzone, arancini, pettole, taralli, grissini; crudi/cotti | Panzerotto al forno — `ModItems.BAKED_PANZEROTTO` |
| Dolci | Torte, biscotti, cannoli, panettone, pandoro, ciambellone, tiramisù, torrone, cartellate, mandorle al cioccolato e vassoio; preparazioni e porzioni | Panettone — `ModBlocks.PANETTONE` |
| Bevande e liquidi | Secchi, bottiglie, latte, siero, caglio, miele, olio, succhi, vini, aceti, idromele, sidro, cioccolata calda; ordine secchio/bottiglia | Succo d'uva — `ModItems.GRAPE_JUICE_BOTTLE` |
| Piazzabili | Pizze intere, forme di formaggio realmente piazzabili, portate intere, frittate, taglieri, torte e dolci; non gli spicchi o i blocchi tecnici | Lasagna — `ModBlocks.LASAGNA` |

### Icone dei pulsanti
Usare gli ItemStack degli oggetti esistenti elencati sopra, verificati nel catalogo creativo o nella sua icona corrente. Per Pizze usare l'aspetto Margherita della pizza cotta già impiegata dalla scheda principale. Per Tutti si propone la pala della pizza al posto di un simbolo grafico personalizzato. Tutte le icone devono essere renderizzate con il renderer item vanilla (senza quantità, senza slot interattivo, senza nuovi sprite di oggetti e senza emoji); il frame e lo stato selezionato sono elementi GUI separati. I singoli abbinamenti sono proposti, non ancora approvati dal maintainer.

### Tutte le varianti, non un campione
Ogni filtro contiene tutti gli stack pertinenti già presenti nella scheda principale, senza comprimere le famiglie in un unico item rappresentativo, senza selettori aggiuntivi e senza aprire un menu delle varianti. L'icona del pulsante è solo un simbolo. Esempi: in Blocchi e utilità tutte le 16 varianti di ciascuna attrezzatura in legno dove presenti; in Formaggi tutte le forme, gli stadi e le porzioni; in Carne e salumi ogni stadio e fetta; in Pizze ogni gusto e formato disponibile, anche quando lo stesso registry ID è condiviso; in Secondi tutte e tre le frittate e rispettivi spicchi; in Bevande entrambe le forme secchio e bottiglia dove registrate. Il normale scroll degli item permette di raggiungere tutti gli stack del filtro, anche oltre le prime 45 celle. Non generare nuove combinazioni arbitrarie di pizza o qualità di bevande assenti dal catalogo; se in futuro si aggiungono campioni, devono essere classificati e visibili anch'essi.

Sovrapposizioni intenzionali: frutta in Natura e Ingredienti, tronchi naturali in Natura e Blocchi, frittate intere in Secondi e Piazzabili, porzioni solo in Secondi, vassoio natalizio in Dolci e Piazzabili, cioccolata calda in Bevande e Dolci se approvato. Le pizze intere possono apparire in Piazzabili se realmente piazzabili. Non classificare soltanto tramite BlockItem. Verificare la piazzabilità reale e non inventare item per le varianti di pittura vanilla. Focacce e altre famiglie future potranno avere filtri diretti aggiuntivi senza trasformare il pannello in una gerarchia.

## 6. Architettura e responsabilità
### 6.1 Catalogo comune e tag
Conservare il builder e la chiave della scheda. Prima fase: non riscrivere il lungo elenco; usare getDisplayItems() della nostra CreativeModeTab quale sorgente canonica dopo che Minecraft ha popolato le schede. Definire un descrittore immutabile con id categoria, chiave traduzione, supplier icona e tag item. Creare tag dedicati sotto `src/main/resources/data/italiansdelight/tags/item/creative/` (es. `italiansdelight:creative/food/pasta`, `italiansdelight:creative/food/placeable`) separati dai tag di ricetta, alimento e compatibilità. Filtri aggregati come unione dei tag pertinenti, Tutti come identità. Nessun parent UI, nessun cambio di livello. Esplicitare tutti i membri e le sovrapposizioni ammesse; non basarsi sul nome dell'item. I tag aiutano manutenzione e datapack; non sono usati per aggiungere oggetti esterni al catalogo. Non cambiare o sovrascrivere tag gameplay. Il filtro Pizze comprende i tre ID crudo/cotto/spicchio; Piazzabili solo gli ID effettivamente piazzabili. Mantenere ogni variante a componenti distinti.
 
Pseudocodice indipendente dalle firme esatte:
```java
List<ItemStack> visible = new ArrayList<>();
for (ItemStack stack : ownTab.getDisplayItems()) {
    if (selection.isAll() || selection.matches(stack)) {
        visible.add(stack.copy());
    }
}
// La sorgente è già ordinata e distinta per item+componenti.
// Non usare Set<Item>, un Map per registry ID o copie di default.
```
Se l'API di output richiede deduplica, usare l'equivalenza vanilla di item e componenti, non il solo Item. Convalidare le firme della 26.3 con le sorgenti Gradle prima di scrivere codice. Nessuna scansione del registro ad ogni frame o ad ogni click.

### 6.2 Client
Proporre `client/creative/CreativeFilterController.java` (stato per singola schermata, selezione piatta, offset dei filtri, calcolo lista), `CreativeFilterButton.java` (widget con icona, tooltip, narratore, focus), `CreativeCategory.java` o catalogo comune, e un accessor/mixin client minimo in `mixin/client/` solo se richiesto dalle API. Registrare in ItaliansDelightClient e/o nella sezione client del file mixins. Riferimento API generale: [Fabric Custom Creative Tabs](https://docs.fabricmc.net/develop/items/custom-creative-tabs). Usare ScreenEvents di Fabric per init/rimozione e gli hook input ove esposti nella versione effettiva; dove necessari, accessor per selectedTab e coordinate GUI o inject dopo la selezione vanilla della scheda e dopo la ricostruzione delle liste. Le firme di CreativeModeInventoryScreen, menu.items, scrollTo e rendering 26.3 devono essere accertate localmente. Non copiare le firme 26.1.2 di Framework/MixinExtras acriticamente. Non sostituire l'intero screen, nessun overwrite globale.

Filtrare esclusivamente il menu visualizzato, non getDisplayItems(), search index, registry o inventario del server. Aggiornare lista e scroll del menu e dello screen in modo coerente, usando i metodi vanilla compatibili. Consumare la rotellina solo sul pannello e se attivo, mai sulla griglia o sulle schede altrui. Reapplicare il filtro dopo rebuild creativo, reload di tag/feature flags/permessi e resize; in caso di tag mancanti o lista inaspettatamente vuota, Tutti sempre disponibile. Ripulire widget, focus e stato al close/logout; riaprendo default Tutti, passando temporaneamente ad altra scheda mantenere la selezione solo nella medesima schermata. Non aggiungere networking né salvare dati nei mondi. La traduzione IT/EN va in lang, con fallback comprensibile.

### 6.3 Compatibilità e alternativa
Testare JEI (overlay, ricerca e ricette), mod che aggiungono creative tab e Filters/altre modifiche GUI. Se due pannelli occupano lo stesso spazio, offrire configurazione client per disabilitare il nostro pannello (in tal caso scheda completa ordinata). Non inviare modifiche al server e non caricare client classes su dedicated server. Se la GUI custom risulta fragile, alternativa a basso rischio: lista completa ordinata senza pannello. Il layout approvato resta a una colonna; ridurre il numero di pulsanti visibili se necessario. Evitare dipendenze obbligatorie nuove. 
Porting dopo approvazione su Fabric 26.2, 26.1.2, 1.21.11, 1.21.1, 1.20.1 e nativi Forge 1.20.1 / NeoForge 1.21.1: riusare i tag e le regole, adattare eventi, mapping, rendering, path tags per versioni che usano tags/items e comparazione NBT anziché componenti nella 1.20.1. Nessuna promessa di equivalenza binaria.

## 7. Piano di implementazione
1. UX a una colonna e riuso delle icone approvati. Confermare gli abbinamenti delle icone e le appartenenze ambigue.
2. Estrarre inventario di baseline dal builder esistente, inclusi campioni dinamici. Classificare tutte le voci e generare/validare tag dedicati.
3. Prototipo client su 26.3: pannello a una colonna, scelta singola, scroll dei filtri, riduzione dei pulsanti visibili mantenendo una colonna, reset e filtro Tutti; collegare ogni filtro direttamente al catalogo.
4. Verificare gli hook con la build reale; introdurre soltanto mixin/accessor indispensabili. Gestire rebuild, resize, cambio scheda e logout. Aggiungere opzione client di disattivazione.
5. Rifinire icone, tooltip, testi IT/EN, accessibilità tastiera, contrasto e compatibilità con JEI. Test automatici e in gioco; aggiornare changelog solo dopo implementazione.
6. Porting separati, dopo stabilizzazione della versione principale.

## 8. Criteri di accettazione e test
- [ ] Tutti mostra esattamente il catalogo 1.3.0 (stesso ordine e stessi componenti); nessun item tecnico aggiunto o item ottenibile precedentemente visibile perso.
- [ ] Ogni stack del catalogo appartiene ad almeno un filtro tematico; tutte le sovrapposizioni sono documentate. Test statico su tag/registry ID e runtime su stack generati.
- [ ] Tutti i preset pizza cruda/cotta/spicchi e misti conservano nome, topping, proprietà e ordine; piazzare, cuocere e tagliare almeno due gusti diversi e una mista selezionati dal filtro. Confrontare set/multiset di item+componenti con il baseline, non contare solo gli ID.
- [ ] Verificare per ogni filtro l'uguaglianza con la sottosequenza del catalogo canonico che soddisfa il predicato: tutte le varianti di legno, materiali, stadi, gusti, forme e porzioni pertinenti devono essere presenti, non soltanto un rappresentante. Nessuna deduplicazione per famiglia o registry ID.
- [ ] Lasagna, frittate, taglieri e dolci interi nelle categorie gastronomiche e Piazzabili; porzioni nella famiglia appropriata; secchi e bottiglie nell'ordine esistente.
- [ ] Filtrare e ritornare a Tutti ripristina l'intera lista, non l'ultima lista già filtrata. Cambio filtro non genera duplicati né slot fantasma. Scorrere fino all'ultima categoria e all'ultimo item. Selezionare qualunque categoria non cambia i pulsanti visibili né l'offset del pannello. Tutti resta fisso in alto; Cibi e ingredienti è un filtro scorrevole.
- [ ] Passaggio a ricerca globale, altre tab, inventario survival, hotbar e ritorno non modifica il comportamento vanilla. Nessun click o scroll catturato fuori dai pulsanti.
- [ ] Resize, scale GUI piccole/grandi, chiusura/riapertura, reload e join/logout non duplicano widget né lasciano riferimenti alla schermata precedente. Tooltip e tastiera funzionano.
- [ ] JEI con e senza overlay e mod di creative tabs: nessuna sovrapposizione bloccante; toggle di disattivazione ripristina il catalogo.
- [ ] Gradle build, client avvio, dedicated server avvio senza classloading client; multiplayer creative con permessi reali, nessuna duplicazione o modifica dei dati. Non dichiarare test multiplayer eseguiti finché non provati.
- [ ] Nessuna nuova dipendenza obbligatoria, modifica ID o ricetta; vecchi mondi e contenuti restano leggibili.
- [ ] Performance: nessuna scansione registry o rebuild per frame; filtro lineare rispetto alla lista, ricalcolo solo su cambi di selezione o lista; verificare apertura e cambio filtro in gioco.
 
## 9. Decisione da prendere
Vincoli confermati il 12 dicembre: nessun menu di sottocategorie e tutte le varianti dei contenuti visibili nei filtri specifici. Approvato in via definitiva un pannello piatto a una sola colonna e il riuso esclusivo di oggetti della mod per le icone. Proposta operativa: 16 pulsanti complessivi, con Tutti fisso e quindici filtri scorrevoli. La disposizione precedente a due colonne è scartata. Restano da confermare gli abbinamenti specifici delle icone, la tassonomia e le misure effettive. Il criterio di completezza vale per tutti i filtri, non solo per le pizze. Prima implementazione salvata nel branch; compilazione e collaudo in gioco ancora da effettuare.

## 10. Prima implementazione — 12 dicembre 2026
- `CreativeCategory`: 16 filtri piatti e icone esistenti, traduzioni IT/EN. `CreativeFilterPanel`: una colonna, Tutti fisso, fino a cinque filtri scorrevoli, frecce e rotellina, tooltip, selezione singola.
- `CreativeInventoryFiltersMixin`: integrazione esclusivamente client, refresh del menu vanilla, reset scroll degli oggetti, ripristino lista completa e reapplicazione su rebuild/cambio scheda. Nessuna modifica al catalogo canonico, ai registri o alle ricette.
- 404 riferimenti diretti nel catalogo 1.3.0 e tre ID dinamici delle pizze classificati (407 ID distinti); verificati contro dichiarazioni registri e file item-model. Il numero di stack reali delle pizze è superiore agli ID. Tag dedicati sotto data/italiansdelight/tags/item/creative; Cibi e ingredienti aggrega gli altri tag gastronomici. Natura e ingredienti, Dolci e Bevande, portate intere e Piazzabili possono sovrapporsi intenzionalmente. Solo i formaggi a ruota posabili su superficie sono inclusi in Piazzabili; Provolone e Scamorza da gancio no.
- Fallback provvisorio: se manca spazio laterale, lista completa; opzione JVM `-Ditaliansdelight.disableCreativeFilters=true`. Nessun nuovo asset o dipendenza obbligatoria. La configurazione client con GUI può essere aggiunta in seguito.
- Verifica statica di copertura tag e risorse; firme GUI confrontate con documentazione API 26.3 e codice upstream 26.1.2. Non compilato né testato in Minecraft o multiplayer. Verificare anche focus, click, refresh, resize, JEI e dedicated server prima di considerare conclusa la funzionalità.

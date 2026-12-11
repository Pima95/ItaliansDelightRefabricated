# 2.0.0 — Riorganizzazione dell'inventario creativo
**Data:** 11 dicembre 2026  
**Stato:** proposta tecnica da approvare; nessuna implementazione in questa fase.  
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

## 4. UX proposta: una scheda principale, filtri gerarchici
Mantenere la scheda italiana esistente (nessuna proliferazione di schede vanilla). Quando è attiva, mostrare una colonna di pulsanti-icona a sinistra. Livello iniziale: Tutti, Blocchi e utilità, Natura, Cibi e ingredienti. Scegliendo una macroarea si vedono tutti i suoi elementi e i suoi sottofiltri, nello stesso pannello, con pulsante Indietro per tornare al livello principale. Il primo sottofiltro è Tutti (della macroarea). Usare una finestra di quattro pulsanti di categoria visibili alla volta, con frecce, scroll locale e tooltip; Indietro separato, non scrollabile. Il numero finale dipende dalla scala GUI. Non aggiungere slot finti, oggetti separatori o nuovi item.
 
Esempio schematico:
```text
 [Tutti]       ┌────────────────────────────┐
 [Blocchi]     │ Italian's Delight          │
 [Natura]      │ □ □ □ □ □ □ □ □ □          │
 [Cibi]        │ □ □ □ □ □ □ □ □ □          │
               └────────────────────────────┘

 clic Cibi → colonna: [Indietro] [Tutti] [Ingredienti]
                      [Formaggi] [Salumi] … (scroll)
 clic Pasta → nella griglia soltanto pasta, cruda/cotta
              e relative porzioni, secondo l'ordine originale.
```

Per la prima iterazione: selezione singola, semplice e prevedibile; niente Ctrl/Shift multi-selezione finché non approvata. Il filtro Piazzabili è trasversale alle categorie gastronomiche: un piatto intero può essere sia Pasta sia Piazzabili. La macroarea Tutti non duplica gli stack. Il filtro non tocca la ricerca creativa globale, la hotbar salvata, l'inventario giocatore o le altre schede. Titoli tradotti, icone di item esistenti, pulsanti in stile vanilla con sprite originali. Se lo spazio laterale è insufficiente, prevedere un selettore compatto o disattivazione temporanea del pannello tornando alla lista completa, senza coprire slot.

## 5. Tassonomia proposta (da approvare)
| Macroarea | Sottofiltro | Esempi e regole | Icona proposta |
|---|---|---|---|
| Blocchi e utilità | Macchinari | Pizza Oven, Cheese Vat, Crushing Tub, Barrel, Brewing Barrel; tutte le varianti | Cheese Vat |
| Blocchi e utilità | Conservazione e arredo | Rastrelliere, gancio, casse, armadietti, mensole | Cassa olive |
| Blocchi e utilità | Costruzione e trasporto | Legni lavorati, assi, scale, lastre, recinzioni, porte, cartelli, barche, pali, decorazioni | Assi d'ulivo |
| Blocchi e utilità | Strumenti | Grattugia, mattarello, pala della pizza | Grattugia |
| Natura | Alberi e vegetazione | Tronchi naturali, foglie, arboscelli, piante selvatiche | Arboscelli d'ulivo |
| Natura | Colture e semi | Basilico, cardo, semi di vite, peperoncino e altri semi ottenibili | Semi uva |
| Natura | Raccolto | Olive, mandorle, ciliegie, uva, peperoncini; solo prodotti naturali, anche in Ingredienti | Uva |
| Cibi e ingredienti | Ingredienti | Sale, ragù, pesti, crema, pangrattato, sfoglie, frutta e verdure, tagli crudi, cagliata, colture, uvetta, vincotto | Ragù |
| Cibi e ingredienti | Formaggi | Freschi, stagionati, affumicati, spicchi, fette, grattugiati, in ordine per famiglia | Parmigiano |
| Cibi e ingredienti | Carne e salumi | Salsiccia, preparazioni intermedie, salumi interi e fette | Salame |
| Cibi e ingredienti | Pizze | Tutte le pizze crude, cotte, miste e spicchi; focacce potranno avere un filtro futuro | Pizza Margherita |
| Cibi e ingredienti | Primi: pasta | Pasta, lasagna, pasta al forno, cannelloni, comprese preparazioni e porzioni | Carbonara |
| Cibi e ingredienti | Primi: risotti | Tutti i risotti e insalata di riso se scelta anche come primo | Risotto |
| Cibi e ingredienti | Secondi | Carne, pesce, frittate, secondi vegetariani, preparazioni piazzabili e porzioni | Frittata |
| Cibi e ingredienti | Antipasti e contorni | Bruschette, taglieri, insalate, bresaola e parmigiano | Tagliere misto |
| Cibi e ingredienti | Street food e snack | Panini, panzerotti, calzone, arancini, pettole, taralli, grissini; crudi/cotti | Panzerotto |
| Cibi e ingredienti | Dolci | Torte, biscotti, cannoli, panettone, pandoro, ciambellone, tiramisù, torrone, cartellate, mandorle al cioccolato e vassoio | Panettone |
| Cibi e ingredienti | Bevande e liquidi | Secchi, bottiglie, latte, siero, caglio, miele, olio, succhi, vini, aceti, idromele, sidro, cioccolata calda; ordine secchio/bottiglia | Succo d'uva |
| Cibi e ingredienti | Piazzabili | Pizze intere, forme di formaggio piazzabili, portate intere, frittate, taglieri, torte e dolci; non gli spicchi o i blocchi tecnici | Lasagna |

Regole: Pasta e Risotti sono due filtri fratelli, così Primi non richiede un terzo livello. Carne e salumi indica ingredienti/prodotti, non tutti i secondi di carne. Tronchi naturali possono comparire anche in costruzione; frutta anche negli ingredienti. Le frittate intere compaiono in Secondi e Piazzabili, le fette in Secondi. Il vassoio natalizio in Dolci e Piazzabili; cioccolata calda in Bevande (facoltativamente Dolci). Non classificare in base al solo tipo BlockItem: molti cibi sono piazzabili. Verificare per ogni caso la reale piazzabilità (incluse pizze crude/cotte e formaggi). Le pitture sono varianti vanilla registrate, non voci item singole: non inventare item per esse. Le icone sono proposte da confermare e devono essere stack validi; nessun nuovo asset alimentare.

## 6. Architettura e responsabilità
### 6.1 Catalogo comune e tag
Conservare il builder e la chiave della scheda. Prima fase: non riscrivere il lungo elenco; usare getDisplayItems() della nostra CreativeModeTab quale sorgente canonica dopo che Minecraft ha popolato le schede. Definire un descrittore immutabile con id categoria, parent, chiave traduzione, supplier icona e tag item. Creare tag dedicati sotto `src/main/resources/data/italiansdelight/tags/item/creative/` (es. `italiansdelight:creative/food/pasta`, `italiansdelight:creative/food/placeable`) separati dai tag di ricetta, alimento e compatibilità. Macroaree come unione dei figli, Tutti come identità. Esplicitare tutti i membri e le sovrapposizioni ammesse; non basarsi sul nome dell'item. I tag aiutano manutenzione e datapack; non sono usati per aggiungere oggetti esterni al catalogo. Non cambiare o sovrascrivere tag gameplay. Le categorie di pizze intere usano i tre ID esistenti secondo il caso; mantenere ogni variante a componenti distinti.
 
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
Proporre `client/creative/CreativeFilterController.java` (stato per singola schermata, selezione, offset, calcolo lista), `CreativeFilterButton.java` (widget con icona, tooltip, narratore, focus), `CreativeCategory.java` o catalogo comune, e un accessor/mixin client minimo in `mixin/client/` solo se richiesto dalle API. Registrare in ItaliansDelightClient e/o nella sezione client del file mixins. Riferimento API generale: [Fabric Custom Creative Tabs](https://docs.fabricmc.net/develop/items/custom-creative-tabs). Usare ScreenEvents di Fabric per init/rimozione e gli hook input ove esposti nella versione effettiva; dove necessari, accessor per selectedTab e coordinate GUI o inject dopo la selezione vanilla della scheda e dopo la ricostruzione delle liste. Le firme di CreativeModeInventoryScreen, menu.items, scrollTo e rendering 26.3 devono essere accertate localmente. Non copiare le firme 26.1.2 di Framework/MixinExtras acriticamente. Non sostituire l'intero screen, nessun overwrite globale.

Filtrare esclusivamente il menu visualizzato, non getDisplayItems(), search index, registry o inventario del server. Aggiornare lista e scroll del menu e dello screen in modo coerente, usando i metodi vanilla compatibili. Consumare la rotellina solo sul pannello e se attivo, mai sulla griglia o sulle schede altrui. Reapplicare il filtro dopo rebuild creativo, reload di tag/feature flags/permessi e resize; in caso di tag mancanti o lista inaspettatamente vuota, Tutti sempre disponibile. Ripulire widget, focus e stato al close/logout; riaprendo default Tutti, passando temporaneamente ad altra scheda mantenere la selezione solo nella medesima schermata. Non aggiungere networking né salvare dati nei mondi. La traduzione IT/EN va in lang, con fallback comprensibile.

### 6.3 Compatibilità e alternativa
Testare JEI (overlay, ricerca e ricette), mod che aggiungono creative tab e Filters/altre modifiche GUI. Se due pannelli occupano lo stesso spazio, offrire configurazione client per disabilitare il nostro pannello (in tal caso scheda completa ordinata). Non inviare modifiche al server e non caricare client classes su dedicated server. Se la GUI custom risulta fragile, alternativa a basso rischio: tre schede creative native (Blocchi e utilità, Natura, Cibi e ingredienti), ordinate e con sottogruppi contigui, rinviando i filtri. Non è equivalente all'UX di Refurbished: la scelta consigliata resta scheda unica + filtri. Evitare dipendenze obbligatorie nuove. 
Porting dopo approvazione su Fabric 26.2, 26.1.2, 1.21.11, 1.21.1, 1.20.1 e nativi Forge 1.20.1 / NeoForge 1.21.1: riusare i tag e le regole, adattare eventi, mapping, rendering, path tags per versioni che usano tags/items e comparazione NBT anziché componenti nella 1.20.1. Nessuna promessa di equivalenza binaria.

## 7. Piano di implementazione
1. Confermare UX e tassonomia con maintainer. Decidere icone e appartenenze ambigue.
2. Estrarre inventario di baseline dal builder esistente, inclusi campioni dinamici. Classificare tutte le voci e generare/validare tag dedicati.
3. Prototipo client su 26.3: pannello, scelta singola, back, scroll, reset e filtro Tutti; implementare prima macroaree, poi sottofiltri.
4. Verificare gli hook con la build reale; introdurre soltanto mixin/accessor indispensabili. Gestire rebuild, resize, cambio scheda e logout. Aggiungere opzione client di disattivazione.
5. Rifinire icone, tooltip, testi IT/EN, accessibilità tastiera, contrasto e compatibilità con JEI. Test automatici e in gioco; aggiornare changelog solo dopo implementazione.
6. Porting separati, dopo stabilizzazione della versione principale.

## 8. Criteri di accettazione e test
- [ ] Tutti mostra esattamente il catalogo 1.3.0 (stesso ordine e stessi componenti); nessun item tecnico aggiunto o item ottenibile precedentemente visibile perso.
- [ ] Ogni stack del catalogo appartiene ad almeno un sottofiltro; tutte le sovrapposizioni sono documentate. Test statico su tag/registry ID e runtime su stack generati.
- [ ] Tutti i preset pizza cruda/cotta/spicchi e misti conservano nome, topping, proprietà e ordine; piazzare, cuocere e tagliare almeno due gusti diversi e una mista selezionati dal filtro. Confrontare set/multiset di item+componenti con il baseline, non contare solo gli ID.
- [ ] Lasagna, frittate, taglieri e dolci interi nelle categorie gastronomiche e Piazzabili; porzioni nella famiglia appropriata; secchi e bottiglie nell'ordine esistente.
- [ ] Filtrare e ritornare a Tutti ripristina l'intera lista, non l'ultima lista già filtrata. Cambio filtro non genera duplicati né slot fantasma. Scorrere fino all'ultima categoria e all'ultimo item.
- [ ] Passaggio a ricerca globale, altre tab, inventario survival, hotbar e ritorno non modifica il comportamento vanilla. Nessun click o scroll catturato fuori dai pulsanti.
- [ ] Resize, scale GUI piccole/grandi, chiusura/riapertura, reload e join/logout non duplicano widget né lasciano riferimenti alla schermata precedente. Tooltip e tastiera funzionano.
- [ ] JEI con e senza overlay e mod di creative tabs: nessuna sovrapposizione bloccante; toggle di disattivazione ripristina il catalogo.
- [ ] Gradle build, client avvio, dedicated server avvio senza classloading client; multiplayer creative con permessi reali, nessuna duplicazione o modifica dei dati. Non dichiarare test multiplayer eseguiti finché non provati.
- [ ] Nessuna nuova dipendenza obbligatoria, modifica ID o ricetta; vecchi mondi e contenuti restano leggibili.
- [ ] Performance: nessuna scansione registry o rebuild per frame; filtro lineare rispetto alla lista, ricalcolo solo su cambi di selezione o lista; verificare apertura e cambio filtro in gioco.
 
## 9. Decisione da prendere
Consiglio una sola scheda principale e navigazione in tre macroaree con sottofiltri laterali; selezione singola nella prima iterazione. Tassonomia, icone, fallback di layout e metodo di integrazione sono proposte, non già implementati. Prima di procedere confermare la struttura con il maintainer. Studio basato su sorgenti reali upstream e del progetto; nessuna prova in gioco della GUI di Furniture Mod, nessun prototipo o compilazione eseguita per questa proposta.

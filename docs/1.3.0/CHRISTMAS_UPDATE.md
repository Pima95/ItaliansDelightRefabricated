# Italian's Delight Refabricated — 1.3.0 Christmas Update

Registro delle decisioni e checklist di sviluppo.

- **Versione prevista:** 1.3.0
- **Branch di lavoro:** `feature/1.3.0`
- **Branch di origine:** `feature/2.0.0`
- **Commit di partenza:** `d62a49b8e20dedf08712ca6bc73f5488b80ab1e4`
- **Versione di Minecraft di partenza:** 26.3 (Fabric)
- **Stato:** candidata al rilascio 1.3.0-mc26.3; quasi tutti i contenuti verificati in gioco dal maintainer; multiplayer, Serene Seasons e mod della sete non collaudati in gioco. Build finale e pubblicazione ancora da effettuare.

## 1. Perimetro della release

La 1.3.0 includerà tutte le novità già sviluppate nel branch 2.0.0 fino al momento della sua derivazione, oltre ai contenuti natalizi approvati in questo documento. Non è un aggiornamento limitato ai soli contenuti di Natale.

Mantenere gli ID esistenti, le ricette, i modelli, le texture approvate, le integrazioni JEI e la compatibilità dei tag già implementati. In particolare, preservare la compatibilità del sale con `c:dusts/salt`, `c:salt` e `c:salts`. La lasagna e la pasta al forno piazzabili devono ancora essere verificate in gioco. Lo sviluppo futuro della 2.0.0 rimane separato; focacce, nuovo bioma e nuove strutture non rientrano automaticamente in questa release.

## 2. Contenuti esclusi

Panna cotta e biscotti crudi alle ciliegie esclusi su indicazione del maintainer del 2026-12-05. Rimosse registrazioni, ricette e risorse; ripristinata la ricetta originale dei biscotti cotti alle ciliegie.

## 3. Nuovi contenuti approvati

### Dolci natalizi

- [x] **Panettone** — alimento piazzabile, quattro porzioni, test pendente.
- [x] **Pandoro** — alimento piazzabile, quattro porzioni, test pendente.
- [x] **Ciambellone** — alimento piazzabile, quattro porzioni, sei PNG originali conservati; test pendente.
- [x] **Tiramisù** — portata piazzabile, quattro porzioni con ciotola; texture originale conservata per le porzioni, test pendente.
- [x] **Torrone alle mandorle** — Cooking Pot, test pendente.
- [x] **Mandorle ricoperte di cioccolato** — Cooking Pot, test pendente.
- [x] **Cartellate** — Cooking Pot con olio e vincotto, test pendente.

Panettone e pandoro erano già presenti nella mod Italian's Delight originale. Il maintainer recupererà e aggiungerà le relative texture. Prima del riutilizzo verificare provenienza, licenza e attribuzioni applicabili. Non sostituire le risorse recuperate senza una decisione esplicita.

### Ingredienti

- [x] **Uvetta** — essiccazione in fornace di uva rossa o bianca; test pendente.
- [x] **Vincotto** — riduzione di due bottiglie di succo d'uva rossa nel Cooking Pot; test pendente.

**Decisione:** non aggiungere un item separato per l'impasto dolce. Nei crafting dei dolci utilizzare l'impasto già disponibile e lo zucchero come ingredienti distinti. Non introdurre burro, canditi o vaniglia: l'uvetta è l'unico nuovo ingrediente dei due lievitati; il vincotto resta previsto per le cartellate.

### Altri piatti

- [x] **Pettole** — Cooking Pot, test pendente.
- [x] **Salsiccia, funghi e patate** — sostituisce l'arrosto di patate; portata piazzabile sul piatto basso FDR, quattro porzioni, test pendente.

### Bevande e creme

- [x] **Cioccolata calda** — Cooking Pot, ampolla vanilla, idratazione compatibile; collaudo pendente.

### Portata natalizia

- [x] **Vassoio natalizio di dolci** — portata piazzabile, otto dolci prelevabili singolarmente; prima versione da collaudare.

Composizione finale: una fetta di panettone, una di pandoro, due torroni, due cartellate, due mandorle ricoperte di cioccolato, una ciotola vanilla. Otto prelievi, nove stati del modello e base quadrata in legno; pettole e ciambellone esclusi.

## 4. Decisioni tecniche ancora da prendere

Le seguenti sono proposte operative, non ricette o meccaniche già approvate.

| Contenuto | Da definire / proposta iniziale |
| --- | --- |
| Uvetta | Fornace, 200 tick; uva rossa o bianca → 1 uvetta. Il gancio di essiccazione è riservato ai prodotti già supportati. |
| Vincotto | Cooking Pot: due bottiglie di succo d'uva rossa, recipiente di vetro; ingrediente con restituzione della bottiglia nel crafting. Solo item in bottiglia vanilla; nessun fluido registrato, bucket o integrazione con Brewing Barrel. |
| Panettone e pandoro | Preparazione e cottura, numero di porzioni (proposta: quattro), modelli dei blocchi e texture delle fette dopo il recupero degli asset originali. |
| Torrone | Cooking Pot: due mandorle, bottiglia di miele, zucchero, uovo → due torroni. |
| Cartellate | Cooking Pot: due sfoglie di pasta (`pasta_sheet`), olio d’oliva in bottiglia e vincotto → due cartellate. Preparazione unica, nessun item crudo aggiuntivo; variante al miele non introdotta. |
| Pettole | Cooking Pot: impasto, olio d’oliva e sale compatibile → tre pettole. |
| Salsiccia, funghi e patate | Cooking Pot: due salsicce, due patate crude intere o a fette, funghi, olio d’oliva; ciotola come recipiente. Una portata, quattro porzioni. |
| Cioccolata calda | Cooking Pot: latte compatibile, un cacao vanilla, zucchero, ampolla di vetro come recipiente; una bevanda, ampolla restituita al consumo. |
| Vassoio natalizio | Definire dolci inclusi, capacità, ordine di prelievo, residui e crafting. |

Non sono approvate ulteriori colture, nuovi ingredienti oltre a uvetta e vincotto, o altri alimenti proposti nella discussione preliminare. Eventuali aggiunte richiedono una decisione successiva.

## 5. Ordine di sviluppo proposto

1. Verificare uvetta e vincotto (implementati, non ancora collaudati).
2. Collaudare panettone, pandoro e tiramisù (implementati).
3. Collaudare torrone e cartellate (implementati).
4. Collaudare pettole e salsiccia, funghi e patate; collaudare cioccolata calda e ciambellone.
5. Implementare il vassoio natalizio dopo aver definito i dolci che conterrà.
6. Completare la rifinitura, i test e la preparazione della release.

## 6. Checklist tecnica per la pubblicazione

- [ ] Registrazioni degli item e dei blocchi, con ID coerenti e stabili.
- [ ] Texture in stile Minecraft/Farmer's Delight Refabricated, sprite inventario 16×16, modelli e blockstate per le portate.
- [ ] Ricette, tag comuni compatibili, contenitori restituiti e bilanciamento di fame/saturazione.
- [ ] Traduzioni almeno in italiano e inglese.
- [ ] Ordinamento coerente nell'inventario creativo e visualizzazione delle ricette in JEI.
- [ ] Test delle portate piazzabili: orientamento, hitbox, prelievo delle porzioni, ultimo stato e comportamento alla rottura.
- [ ] Verificare in Minecraft anche lasagna e pasta al forno ereditate dalla 2.0.0.
- [ ] Test di regressione delle funzionalità già sviluppate, inclusi crafting e compatibilità del sale.
- [x] Aggiornare la versione della mod a 1.3.0 e la documentazione di rilascio quando si procede alla release.
- [ ] Build e test su Minecraft 26.3; eventuale porting alle altre versioni supportate dopo la validazione della build principale.

## 7. Registro delle decisioni

- 2026-12-05 — confermati i contenuti elencati nella sezione 3, il riutilizzo di impasto e zucchero al posto di un nuovo impasto dolce, il recupero delle texture originali di panettone e pandoro e l'inclusione di tutte le novità già sviluppate nel branch di origine.
- Le ricette esatte, i valori nutrizionali, le porzioni e le varianti non sono ancora definiti. Aggiornare questo documento durante lo sviluppo.

- 2026-12-05 — esclusi burro, canditi, vaniglia e impasto dolce dedicato; implementati uvetta e vincotto. Valori nutrizionali e texture nuove provvisori, da verificare in gioco. Panettone e pandoro: asset importati, geometrie originali ancora mancanti.
- 2026-12-05 — su richiesta del maintainer rimossi panna cotta e biscotti crudi alle ciliegie; ripristinato il crafting diretto dei biscotti alle ciliegie. Solo i contenuti approvati della sezione 3 sono nel perimetro natalizio.

- 2026-12-05 — vincotto: adottata la sagoma della bottiglia vanilla già usata per il succo di ciliegia, conservata la palette del liquido; esclusi bucket, registrazione del fluido e Brewing Barrel.

- 2026-12-05 — approvato il tiramisù e implementati i tre dolci. Panettone/pandoro: quattro porzioni, taglio in mondo o Cutting Board, ricomposizione da quattro fette, ricette dirette come la torta alle mandorle (nessun impasto dedicato). Modelli 3D ricostruiti, non originali: atlanti preservati, interno derivato dalla palette delle fette. Tiramisù: due porzioni da biscotti vanilla, mascarpone, uovo, zucchero, cacao; niente caffè dedicato. Ricette e valori nutrizionali iniziali da collaudare. Provenienza tiramisù: PNG e modello forniti dal maintainer dalla mod originale, attribuzione per file da verificare prima della release.

- Revisione grafica: il pandoro riutilizza esattamente il profilo geometrico del precedente panettone. Panettone ridisegnato come cilindro alto con pirottino e cupola a gradini. Modelli su griglia intera 16×16×16, texture attive 16×16 ricavate dagli atlanti originali senza ridimensionamento (pirottino con pieghe scurite), UV 1:1, facce esposte soltanto e hitbox allineate. Atlanti e sprite di inventario originali conservati. Riferimenti visivi: https://www.marcelpaa-shop.com/produkt/panettone-online-kurs/ e https://www.mainapanettoni.com/qualita/la-produzione/ ; solo ispirazione geometrica, nessuna fotografia riutilizzata. Verifica visiva in gioco ancora necessaria.

- Revisione dopo prova in gioco: mantenuta la forma del pandoro e ridisegnata la copertura di zucchero a velo. Tutti i gradini esterni superiori sono coperti, con dissolvenza irregolare negli ultimi due pixel sul fianco inferiore; le superfici di taglio conservano la mollica. Panettone: impronta e pirottino invariati, cupola più bassa e larga (altezza 14, livelli 12/13/14). Aggiornati tutti e quattro gli stati e la hitbox del panettone. UV 1:1 e copertura delle facce verificate; resa in gioco da confermare.

- Revisione proporzioni e zucchero: panettone da 14 a 10 pixel di altezza, diametro 12 invariato, pirottino da 10 a 6 pixel; cupola identica traslata di 4 pixel, verificata anche la corrispondenza dei texel. Riferimento proporzioni: https://www.martesanamilano.com/ e https://www.dolciricorrenze.it/products/panettone-milanese-basso-750-g-tre-marie . Pandoro: stessa geometria e mollica, zucchero a velo meno denso; unica texture laterale con copertura irregolare decrescente, senza cambio netto di materiale fra fasce. Texture 16×16, UV 1:1, tutti gli stati aggiornati. Collaudo visivo in gioco pendente.

- 2026-12-05 — implementati torrone alle mandorle (`almond_nougat`) e cartellate (`cartellate`), texture originali del progetto 16×16, Cooking Pot, traduzioni e inventario creativo. Ricette e valori nutrizionali iniziali da collaudare. Panettone approvato visivamente, pandoro con mollica dorata senza uvetta. Ciambellone: solo sei PNG importati, nessuna implementazione autorizzata per ora.

- 2026-12-05 — cartellate: sostituiti esclusivamente i due impasti con due sfoglie già esistenti, ottenibili con mattarello sul Cutting Board. Implementate pettole e arrosto di patate (`roasted_potatoes`), modelli progressivi e tegame della lasagna riutilizzato. Ricette, sprite e valori nutrizionali iniziali da collaudare. Nessuna modifica al torrone, panettone, pandoro, tiramisù o ciambellone.

## Revisione grafica e prossima modifica del tiramisù

- Rifatte esclusivamente le cinque texture da inventario: torrone, cartellate, pettole, arrosto di patate intero e porzione. Riferimenti interni: biscotti alle mandorle, taralli, panzerotto, fette di patata cotte e recipienti della lasagna. Conservare modello 3D e texture del blocco dell'arrosto fino alla verifica degli sprite in gioco.
- Pettole spostate nello street food / fast food, accanto ai panzerotti.
- Compatibilità uova: usare `#minecraft:eggs` al posto di `minecraft:egg` negli ingredienti. Corrette le ricette di pandoro, panettone, tiramisù, torrone, biscotti alle mandorle, crema pasticcera, carbonara, zozzona e preparazione della mortadella cruda. Controllo completato sui 377 file JSON di ricetta presenti nel branch prima della revisione: 9 file richiedevano la sostituzione del riferimento all’uovo vanilla. I riferimenti già basati sul tag sono rimasti invariati.
- Tiramisù trasformato in portata piazzabile: crafting precedente con aggiunta di `minecraft:bowl`, risultato 1 portata; quattro porzioni da 4 punti fame (valori provvisori), prelevabili con ciotola, recipiente vuoto a fine consumo. PNG originale conservato byte per byte in `tiramisu_serving.png`. Primo modello 3D con strati di crema e biscotto, cinque stati, UV 1:1, da collaudare insieme all'arrosto di patate. Il modello delle patate non è stato modificato.
- 2026-12-07 — torrone: mantenuta la forma e rivista la distribuzione irregolare dei dettagli delle mandorle e dei gruppi di pixel.

- 2026-12-07 — sostituito il piatto semplice di patate con `salsiccia_funghi_e_patate` e relativa porzione. Rimosse le vecchie registrazioni e risorse `roasted_potatoes`; la portata individuale `salsiccia_e_patate` resta invariata. Nuova ricetta nel Cooking Pot, valori nutrizionali provvisori (10 punti fame e 0.7 modificatore saturazione per porzione). Piatto FDR originale a bordo basso (2 px), geometria del recipiente recuperata da `roast_chicken_block_leftovers` della dipendenza FDR; niente ossa o dettagli del pollo. Quattro porzioni miste, texture separate 16×16 e residui nuovi sulla texture del vassoio FDR. Fonte geometria e base dei residui: https://github.com/MehVahdJukaar/FarmersDelightRefabricated/tree/fabric/1.21.1-3.0.0/src/main/resources/assets/farmersdelight (Farmer's Delight / Refabricated; verificare attribuzione e licenza asset prima del rilascio). Tiramisù: sprite intero con coppetta visibile, recipiente identico alla lasagna (bordo 5 px), nuovi residui di mascarpone/cacao e strati, porzione originale invariata. Modelli e UV verificati staticamente; compilazione e resa in gioco da testare. I vecchi ID sono rimossi sul branch di sviluppo: nei mondi di prova eventuali esemplari del vecchio arrosto non verranno conservati.

- 2026-12-09 — implementata `hot_chocolate`: bevanda senza fluido dedicato, texture originale a tazza 16×16, ampolla vanilla richiesta e restituita, stack 16, ricetta Cooking Pot con latte vaccino/ovino, un cacao e zucchero (distinta dalla ricetta FDR con due cacao). Idratazione come il latte: TWT2 4/0, Tough As Nails 4/40, Dehydration hydrating_drinks, hydration_items 4; tag c e FDR. Nessun effetto di stato o nutrizione aggiuntiva per ora; test in gioco e bilanciamento pendenti.

- 2026-12-09 — implementato `zabaione`: crema consumabile in ciotola, 4 punti fame, modificatore saturazione 0.5, stack 16, senza effetti aggiuntivi o integrazione sete (alimento solido). Ricetta Cooking Pot con due `#minecraft:eggs`, zucchero e `#italiansdelight:zabaione_wines` (vino rosso o bianco in bottiglia); texture 16×16 con ciotola standard del mascarpone. Test in gioco e bilanciamento pendenti.

- 2026-12-09 — su richiesta del maintainer, zabaione rinviato: rimossi tutti i file dedicati, registrazione, inventario e traduzioni; crema pasticciera invariata. Implementato ciambellone con i sei PNG già forniti (nessuna modifica grafica), modello ad anello 14×14×8 con foro 6×6, quattro stati, taglio in mondo e Cutting Board, ricomposizione e drop delle sole fette residue. Ricetta provvisoria: due impasti FDR, zucchero, uovo compatibile e latte vaccino/ovino; fame 4, saturazione 0.5 per fetta. Collaudo in gioco pendente.

- 2026-12-09 — aggiunte mandorle ricoperte di cioccolato (`chocolate_almonds`), sprite originale 16×16 ispirato ai grappoli della foto del maintainer; Cooking Pot con due mandorle, cacao e zucchero, resa 2, fame 4 e saturazione 0.5. Inserite accanto al torrone. Pettole escluse dal vassoio natalizio.

- 2026-12-09 — prima implementazione del vassoio natalizio (`christmas_dessert_platter`): riuso base FDR dei taglieri, otto ingredienti individuali, otto prelievi senza ciotole aggiuntive, ricetta shapeless a nove slot, nove modelli progressivi con hitbox ruotate. Riutilizzate texture dei tre dolci da forno; nuovi atlanti per torrone, cartellate e mandorle. La base vuota segue il comportamento degli altri taglieri; loot intero solo a otto dolci, altrimenti ciotola. Collaudo e revisione grafica pendenti.

- 2026-12-10 — sostituita la fetta di ciambellone nel vassoio natalizio con un secondo torrone alle mandorle. Composizione corrente: una fetta di panettone, una di pandoro, due torroni, due cartellate, due mandorle ricoperte di cioccolato e una ciotola; aggiornati ricetta, prelievi, icona e modelli. Il ciambellone separato rimane invariato.

- 2026-12-10 — il maintainer dichiara di aver verificato quasi tutto in gioco; multiplayer, Serene Seasons e mod della sete non testati. Impostata la versione `1.3.0-mc26.3` e compilati i changelog inglese e italiano, includendo i contenuti ereditati dalla 2.0.0. Le note di sviluppo precedenti restano storiche; non si presume il completamento di singoli test non esplicitamente confermati. Build finale, verifica del JAR, attribuzioni residue degli asset e pubblicazione ancora pendenti.

# Italian's Delight Refabricated – 2.0.0: proposte alimentari

**Stato:** progettazione, 24 novembre 2026. Cinque ingredienti, dodici piatti di pasta, nove risotti e diciassette secondi approvati e implementati; le altre categorie restano da valutare.

## Obiettivo e vincoli

La versione 2.0.0 prevede nuovi cibi e, in fasi successive, focacce, un nuovo bioma e nuove strutture. Questa fase riguarda esclusivamente i cibi: le focacce saranno progettate separatamente.

Preferire ingredienti di Minecraft, Farmer's Delight Refabricated e Italian's Delight Refabricated già disponibili. Sono ammessi nuovi ingredienti semplici ottenibili mediante crafting, Cooking Pot, Cutting Board o altri sistemi esistenti. Evitare nuove coltivazioni (es. melanzane), blocchi funzionali, entità e nuove meccaniche.

### Difficoltà

- **Facile:** nuovo alimento, texture e ricetta con ingredienti esistenti.
- **Intermedio:** richiede uno o più nuovi ingredienti semplici; ad esempio il ragù, ottenibile mediante Cooking Pot. Non implica nuove meccaniche.
- **Complesso:** richiede nuove coltivazioni, blocchi funzionali, entità o meccaniche; da evitare per ora.

Le valutazioni sono preliminari: sono stati consultati gli item e le ricette del branch main, ma non tutte le combinazioni con Farmer's Delight sono state verificate. Quantità, ricette effettive, traduzioni, valori nutritivi, texture e compatibilità JEI verranno definiti solo dopo la selezione.

### Modalità di lavoro

Valutare una categoria alla volta. Tutte le proposte sono **da valutare**; segnare la decisione come approvata, scartata o rinviata. Nessun elemento deve essere implementato solo perché presente in questo elenco.

## 1. Primi piatti – Pasta

| Piatto | Ingredienti principali | Difficoltà | Decisione |
| --- | --- | --- | --- |
| Pasta all'arrabbiata | Pasta, pomodoro, peperoncino, olio | Facile | Implementato |
| Pasta alla sorrentina | Pasta, pomodoro, mozzarella, basilico | Facile | Implementato |
| Pasta ai quattro formaggi | Pasta, gorgonzola, parmigiano, provolone, scamorza | Facile | Implementato |
| Pasta alla boscaiola | Pasta, funghi, pancetta, panna | Facile | Implementato |
| Pasta alla crudaiola | Pasta, pomodoro, basilico, ricotta | Facile | Implementato |
| Pasta alla cenere | Pasta, gorgonzola, olive | Facile | Implementato |
| Pasta con mortadella e ricotta | Pasta, mortadella, ricotta | Facile | Implementato |
| Pasta con funghi e scamorza | Pasta, funghi, scamorza | Facile | Implementato |
| Pasta al ragù | Pasta, ragù, parmigiano | Facile | Implementato |
| Pasta alla puttanesca | Pasta, pomodoro, olive, peperoncino, acciughe sostituibili con merluzzo | Facile (adattamento) | Implementato |
| Pasta al salmone | Pasta, salmone, panna | Facile | Implementato |
| Pasta alla zozzona | Pasta, salsiccia, guanciale, uovo, pomodoro, pecorino | Facile | Implementato |

La puttanesca con merluzzo è un adattamento per Minecraft, non la ricetta tradizionale.

## 2. Risotti

| Piatto | Ingredienti principali | Difficoltà | Decisione |
| --- | --- | --- | --- |
| Risotto al vino rosso | Riso, vino rosso, parmigiano | Facile | Rinviato |
| Risotto alla zucca | Riso, zucca, parmigiano | Facile | Implementato |
| Risotto ai quattro formaggi | Riso, quattro formaggi | Facile | Implementato |
| Risotto alle mandorle | Riso, mandorle, panna | Facile | Implementato |
| Risotto alle ciliegie | Riso, ciliegie, parmigiano | Facile | Rinviato |
| Risotto al radicchio | Riso, cavolo rosso come sostituto del radicchio, vino | Intermedio (da rinviare) | Rinviato |
| Risotto alla pancetta | Riso, pancetta, parmigiano | Facile | Implementato |
| Risotto al ragù | Riso, ragù, parmigiano | Facile | Implementato |
| Risotto al salmone | Riso, salmone, panna | Facile | Implementato |
| Risotto alla salsiccia | Riso, salsiccia, parmigiano | Facile | Implementato |
| Risotto ai funghi e salsiccia | Riso, funghi, salsiccia, parmigiano | Facile | Implementato |
| Risotto al peperoncino | Riso, peperoncino, salsa di pomodoro, olio | Facile | Implementato |

Il cavolo rosso non è standard in Farmer's Delight: il risotto al radicchio resta in elenco per valutazione, ma va rinviato se richiede una nuova coltivazione. Verificare anche la distinzione dalle varianti di risotto al vino già esistenti.

## 3. Secondi piatti

| Piatto | Ingredienti effettivi | Formato e metodo | Decisione |
| --- | --- | --- | --- |
| Pollo alla cacciatora | `minecraft:cooked_chicken`, `farmersdelight:tomato_sauce`, `italiansdelight:olive_pitted`, `italiansdelight:wine_bottle`, `#c:crops/onion`, `#italiansdelight:carrot_ingredients`, `#italiansdelight:cooked_potato_ingredients`, `#italiansdelight:cooked_potato_ingredients`, `minecraft:bowl` | Feast (4 porzioni), Crafting Table | Implementato |
| Pollo alla diavola | `minecraft:cooked_chicken`, `italiansdelight:chili_pepper`, `italiansdelight:chili_pepper`, `italiansdelight:olive_oil_bottle`, `#italiansdelight:cooked_potato_ingredients`, `#italiansdelight:cooked_potato_ingredients`, `#italiansdelight:carrot_ingredients`, `#c:foods/bread`, `minecraft:bowl` | Feast (4 porzioni), Crafting Table | Implementato |
| Frittata di patate | `#minecraft:eggs`, `#minecraft:eggs`, `#minecraft:eggs`, `#minecraft:eggs`, `#italiansdelight:raw_potato_ingredients`, `italiansdelight:olive_oil_bottle` | Piazzabile (4 fette), Cooking Pot | Implementato |
| Frittata al formaggio | `#minecraft:eggs`, `#minecraft:eggs`, `#minecraft:eggs`, `italiansdelight:grated_parmigiano_reggiano`, `italiansdelight:scamorza_slice`, `italiansdelight:olive_oil_bottle` | Piazzabile (4 fette), Cooking Pot | Implementato |
| Frittata con pancetta | `#minecraft:eggs`, `#minecraft:eggs`, `#minecraft:eggs`, `italiansdelight:pancetta_slice`, `italiansdelight:grated_parmigiano_reggiano`, `italiansdelight:olive_oil_bottle` | Piazzabile (4 fette), Cooking Pot | Implementato |
| Spezzatino con patate | `#c:foods/raw_beef`, `#italiansdelight:raw_potato_ingredients`, `#italiansdelight:carrot_ingredients`, `#c:crops/onion` | Piatto singolo, Cooking Pot | Implementato |
| Salsiccia e patate | `italiansdelight:sausage`, `#italiansdelight:raw_potato_ingredients`, `italiansdelight:olive_oil_bottle` | Piatto singolo, Cooking Pot | Implementato |
| Carne alla pizzaiola | `#c:foods/raw_beef`, `farmersdelight:tomato_sauce`, `italiansdelight:olive_oil_bottle`, `italiansdelight:basil` | Piatto singolo, Cooking Pot | Implementato |
| Merluzzo gratinato | `#c:foods/raw_cod`, `italiansdelight:breadcrumbs`, `italiansdelight:olive_oil_bottle`, `italiansdelight:basil` | Piatto singolo, Cooking Pot | Implementato |
| Scamorza alla pizzaiola | `italiansdelight:scamorza_slice`, `farmersdelight:tomato_sauce`, `italiansdelight:basil` | Piatto singolo, Cooking Pot | Implementato |
| Polpette al sugo | `farmersdelight:minced_beef`, `#minecraft:eggs`, `italiansdelight:breadcrumbs`, `farmersdelight:tomato_sauce` | Senza recipiente, Cooking Pot | Implementato |
| Involtini di carne | `#c:foods/raw_beef`, `italiansdelight:prosciutto_crudo_slice`, `italiansdelight:scamorza_slice` | Senza recipiente, Cooking Pot | Implementato |
| Polpette di ricotta | `italiansdelight:ricotta`, `#minecraft:eggs`, `italiansdelight:breadcrumbs`, `italiansdelight:grated_parmigiano_reggiano` | Senza recipiente, Cooking Pot | Implementato |
| Cotoletta alla milanese | `#c:foods/raw_beef`, `#minecraft:eggs`, `italiansdelight:breadcrumbs`, `italiansdelight:olive_oil_bottle` | Senza recipiente, Cooking Pot | Implementato |
| Cotoletta di pollo | `#c:foods/raw_chicken`, `#minecraft:eggs`, `italiansdelight:breadcrumbs`, `italiansdelight:olive_oil_bottle` | Senza recipiente, Cooking Pot | Implementato |
| Polpette fritte | `farmersdelight:minced_beef`, `#minecraft:eggs`, `italiansdelight:breadcrumbs`, `italiansdelight:olive_oil_bottle` | Senza recipiente, Cooking Pot | Implementato |
| Mozzarella in carrozza | `italiansdelight:mozzarella_slice`, `minecraft:bread`, `#minecraft:eggs`, `italiansdelight:olive_oil_bottle` | Senza recipiente, Cooking Pot | Implementato |
| Merluzzo alla livornese | — | — | Escluso |
| Frittata di pasta | — | — | Escluso |
| Scaloppine al vino bianco | — | — | Escluso |
| Scaloppine ai funghi | — | — | Escluso |
| Pollo alle mandorle | — | — | Escluso |
| Pollo al vino bianco | — | — | Escluso |
| Salmone in crosta di mandorle | — | — | Escluso |
| Salsiccia al vino bianco | — | — | Escluso |

## 4. Insalate e antipasti

| Piatto | Ingredienti | Formato | Decisione |
| --- | --- | --- | --- |
| Insalata di patate | Patata cotta o fetta cotta, cipolla, olio, ciotola | Piatto singolo | Implementato |
| Insalata di riso | Riso cotto FDR, olive denocciolate, carota intera o fetta, provolone, ciotola | Piatto singolo | Implementato |
| Insalata con burrata | Burrata, pomodoro, basilico, olio, ciotola | Piatto singolo | Implementato |
| Bresaola e parmigiano | Bresaola affettata, parmigiano a spicchio, olio, ciotola | Piatto singolo | Implementato |
| Bruschetta ai funghi | Pane, funghi, olio | Senza recipiente | Implementato |
| Bruschetta con prosciutto | Pane, prosciutto crudo affettato, mozzarella affettata | Senza recipiente | Implementato |
| Tagliere di salumi | 2 fette ciascuno di salame, prosciutto crudo, mortadella e speck, lastra di quercia | Piazzabile, 4 porzioni | Implementato |
| Tagliere di formaggi | 2 pezzi ciascuno di parmigiano, pecorino, gorgonzola e provolone, lastra di quercia | Piazzabile, 4 porzioni | Implementato |
| Tagliere misto | 2 fette di salame, 2 di prosciutto crudo, 2 spicchi di gorgonzola, 2 olive denocciolate, lastra di quercia | Piazzabile, 4 porzioni | Implementato |
| Panzanella | — | — | Escluso |
| Bruschetta alla burrata | — | — | Escluso |
| Insalata di pomodori | — | — | Escluso |
| Bruschetta al gorgonzola | — | — | Escluso |
| Bruschetta piccante | — | — | Escluso |
| Bruschetta con mortadella | — | — | Escluso |
| Involtini di bresaola | — | — | Escluso |
| Prosciutto e burrata | — | — | Escluso |

Tutte le nove ricette sono shapeless nella Crafting Table, con ingredienti esistenti. Il riso dell'insalata è già cotto. I taglieri usano RotatedFeastBlock e PlaceableItem FDR, con quattro porzioni prelevabili direttamente senza ciotola e cinque stadi sulla base del Rice Roll Medley FDR. La rottura a 4 porzioni restituisce l'intero tagliere; da 3 a 0 restituisce solo la lastra di quercia (come il vassoio dei Feast FDR, senza duplicazione del cibo). Valori nutritivi proposti da collaudare. Texture originali di insalata e bruschetta preservate; nuove icone ispirate a mozzarella_salad e bruschetta. Nessuna nuova coltura o ingrediente intermedio.

## 5. Street food

| Piatto | Ingredienti principali | Difficoltà | Decisione |
| --- | --- | --- | --- |
| Panzerotto | Impasto, mozzarella, pomodoro, olio | Facile | Implementato |
| Calzone | Impasto, mozzarella, pomodoro, prosciutto | Facile | Implementato |
| Arancino al ragù | Riso, ragù, mozzarella, pane | Intermedio | Implementato |
| Arancino al prosciutto | Riso, prosciutto, mozzarella | Facile | Implementato |
| Supplì | Riso, pomodoro, mozzarella, pane | Facile | Escluso da questa fase |
| Crocchette di patate | Patate, uovo, pane, olio | Facile | Escluso da questa fase |
| Olive all'ascolana | Olive denocciolate, carne macinata, pane, uovo | Facile | Escluso da questa fase |
| Taralli | Impasto, olio, vino bianco | Facile | Implementato |
| Taralli piccanti | Impasto, olio, vino bianco, peperoncino | Facile | Escluso da questa fase |
| Grissini | Impasto, olio, sale | Facile | Implementato |
| Panino alla mortadella | Pane, mortadella | Facile | Implementato |
| Panino al prosciutto | Pane, prosciutto, mozzarella | Facile | Implementato |
| Panino allo speck | Pane, speck, scamorza | Facile | Implementato |
| Panino al salame | Pane, salame, provolone | Facile | Implementato |

## 6. Dolci

| Piatto | Ingredienti principali | Difficoltà | Decisione |
| --- | --- | --- | --- |
| Cannoli siciliani | Impasto, ricotta, zucchero, cacao | Facile | Implementato |
| Panna cotta | Panna, zucchero | Facile | Rinviato – texture conservata, possibile update di Natale |
| Panna cotta alle ciliegie | Panna, zucchero, marmellata di ciliegie | Facile | Da valutare |
| Panna cotta al cioccolato | Panna, cacao, zucchero | Facile | Da valutare |
| Cantucci | Impasto, mandorle, uova, zucchero | Facile | Da valutare |
| Torrone alle mandorle | Mandorle, miele, zucchero, uova | Facile | Da valutare |
| Struffoli | Impasto, uova, miele | Facile | Da valutare |
| Salame di cioccolato | Biscotti, cacao, zucchero | Facile | Da valutare |
| Biscotti al vino | Impasto, vino, zucchero, olio | Facile | Da valutare |
| Biscotti alle ciliegie | Impasto, zucchero, marmellata | Facile | Implementato |
| Biscotti ripieni di ricotta | Impasto, ricotta, zucchero | Facile | Da valutare |
| Torta di ricotta | Impasto, ricotta, zucchero, uova | Facile | Da valutare |
| Torta della nonna | Impasto, crema pasticcera, mandorle | Intermedio (adattamento) | Da valutare |
| Pasticciotto leccese | Impasto, crema pasticcera | Intermedio | Da valutare |
| Panettone | Impasto, uova, zucchero, uva passa | Intermedio | Da valutare |
| Pandoro | Impasto, uova, zucchero, burro | Intermedio | Da valutare |
| Cartellate pugliesi | Impasto, vino bianco, olio, mosto cotto | Intermedio | Da valutare |

Ricotta, mascarpone, panna, mandorle, ciliegie, uva e miele sono già disponibili. Per la torta della nonna, le mandorle sostituiscono i pinoli come adattamento.

## 7. Nuovi ingredienti semplici

| Ingrediente | Ingredienti principali | Metodo | Decisione |
| --- | --- | --- | --- |
| Ragù | Carne macinata (FDR Minced Beef), pomodoro, olio d'oliva | Cooking Pot | Implementato |
| Besciamella | Latte, farina, burro | Cooking Pot | Rinviato |
| Burro | Panna | Crafting | Rinviato |
| Farina | Grano | Crafting | Rinviato |
| Crema pasticciera | Latte vaccino o di pecora (bottiglia o secchio), uovo, zucchero, grano (in sostituzione della farina) | Cooking Pot | Implementato |
| Pangrattato | Pane, coltello | Cutting Board | Implementato |
| Salsiccia | Carne di maiale, sale | Crafting | Implementato |
| Sfoglia di pasta | Wheat Dough (FDR), mattarello | Cutting Board | Implementato |
| Gnocchi crudi | Patate, farina, uovo | Crafting | Rinviato |
| Ravioli crudi | Sfoglia di pasta, ricotta | Crafting | Rinviato |
| Uva passa | Uva | Essiccazione esistente o cottura | Rinviato |
| Mosto cotto | Succo d'uva | Cooking Pot | Rinviato |

Gli ingredienti sono proposte: riutilizzare i sistemi esistenti, senza creare nuove macchine o meccaniche. Verificare la disponibilità di ciascuna materia prima e la fattibilità dei contenitori e delle ricette.

## 8. Ulteriori piatti sbloccati dai nuovi ingredienti

| Piatto | Ingredienti principali | Difficoltà | Decisione |
| --- | --- | --- | --- |
| Lasagna | Sfoglia, ragù, mozzarella, parmigiano | Facile | Implementato |
| Gnocchi alla sorrentina | Gnocchi, pomodoro, mozzarella, basilico | Intermedio | Rinviato |
| Gnocchi al gorgonzola | Gnocchi, gorgonzola, panna | Intermedio | Rinviato |
| Ravioli al burro | Ravioli di ricotta, burro, parmigiano | Intermedio | Rinviato |
| Cannelloni | Sfoglia, ragù, mozzarella, parmigiano | Facile | Implementato |
| Pasta al forno | Pasta, ragù, mozzarella, parmigiano | Intermedio | Da valutare |

Le difficoltà sono stime riferite all'introduzione delle relative preparazioni intermedie.

## Priorità proposte (non approvate)

- Valutare ragù, farina, burro, besciamella e crema pasticcera: ingredienti semplici che sbloccano famiglie di ricette.
- Valorizzare maggiormente salumi e formaggi già implementati, soprattutto mortadella, bresaola, burrata e provolone.
- Verificare le ricette già presenti per evitare duplicazioni; confermare gli ingredienti realmente disponibili e gli adattamenti prima di implementare.

Per ora: nessuna focaccia, nessuna nuova coltivazione; le categorie pasta, risotti e secondi sono state valutate. Gli altri sette ingredienti non sono stati selezionati per questa fase.

## Riferimenti interni

- [Traduzioni degli item esistenti](../../src/main/resources/assets/italiansdelight/lang/en_us.json)
- [Risorse della mod](../../src/main/resources/)

## Aggiornamento implementazione – ingredienti

Sono stati aggiunti esclusivamente ragù, crema pasticciera, pangrattato, salsiccia e sfoglia di pasta. Nessuna farina, burro o altro ingrediente aggiuntivo. Rimossi i tre crafting alternativi dei risotti con vino: ai funghi con vino rosso/bianco e al parmigiano con vino bianco. Le ricette Cooking Pot originali restano disponibili. La sfoglia riutilizza il mattarello come utensile sul Cutting Board, senza consumarlo.

## 2.0.0 – Pasta: implementazione definitiva

Tutte le 12 ricette usano Cooking Pot, 1 ciotola per il risultato, nessun crafting alternativo. Gli ingredienti sono item già esistenti; tag pasta e funghi come nelle ricette precedenti. Le texture mantengono i pixel del recipiente di `pasta_alla_carbonara.png`, con pasta e condimenti ridisegnati in gruppi distinti. Valori nutrizionali e Nourishment sono da bilanciare durante i test.

| Item | Ingredienti effettivi | Fame | Saturation modifier | Nourishment |
| --- | --- | ---: | ---: | --- |
| `pasta_all_arrabbiata` | `#c:foods/pasta`, `farmersdelight:tomato_sauce`, `italiansdelight:chili_pepper`, `italiansdelight:olive_oil_bottle` | 10 | 0.7 | MEDIUM |
| `pasta_alla_sorrentina` | `#c:foods/pasta`, `farmersdelight:tomato_sauce`, `italiansdelight:mozzarella_slice`, `italiansdelight:basil` | 12 | 0.75 | MEDIUM |
| `pasta_ai_quattro_formaggi` | `#c:foods/pasta`, `italiansdelight:gorgonzola_wedge`, `italiansdelight:grated_parmigiano_reggiano`, `italiansdelight:provolone_slice`, `italiansdelight:scamorza_slice` | 14 | 0.8 | LONG |
| `pasta_alla_boscaiola` | `#c:foods/pasta`, `#c:mushrooms`, `italiansdelight:pancetta_slice`, `italiansdelight:cream_bowl` | 14 | 0.75 | LONG |
| `pasta_alla_crudaiola` | `#c:foods/pasta`, `italiansdelight:tomato_slice`, `italiansdelight:basil`, `italiansdelight:ricotta` | 10 | 0.7 | MEDIUM |
| `pasta_alla_cenere` | `#c:foods/pasta`, `italiansdelight:gorgonzola_wedge`, `italiansdelight:olive_pitted` | 12 | 0.75 | MEDIUM |
| `pasta_with_mortadella_and_ricotta` | `#c:foods/pasta`, `italiansdelight:mortadella_slice`, `italiansdelight:ricotta` | 12 | 0.75 | MEDIUM |
| `pasta_with_mushroom_and_scamorza` | `#c:foods/pasta`, `#c:mushrooms`, `italiansdelight:scamorza_slice` | 12 | 0.75 | MEDIUM |
| `pasta_with_ragu` | `#c:foods/pasta`, `italiansdelight:ragu`, `italiansdelight:grated_parmigiano_reggiano` | 14 | 0.75 | LONG |
| `pasta_alla_puttanesca` | `#c:foods/pasta`, `farmersdelight:tomato_sauce`, `italiansdelight:olive_pitted`, `italiansdelight:chili_pepper`, `#c:foods/raw_cod` | 14 | 0.75 | LONG |
| `pasta_with_salmon` | `#c:foods/pasta`, `#c:foods/raw_salmon`, `italiansdelight:cream_bowl` | 12 | 0.75 | MEDIUM |
| `pasta_alla_zozzona` | `#c:foods/pasta`, `italiansdelight:sausage`, `italiansdelight:guanciale_slice`, `minecraft:egg`, `farmersdelight:tomato_sauce`, `italiansdelight:grated_pecorino_romano` | 16 | 0.8 | LONG |

Verificare in gioco tutte le ricette, i contenitori restituiti, JEI e le texture.

## Compatibilità carne e pesce

Per le ricette che utilizzano carne o pesce vanilla, preferire i tag specifici di Farmer's Delight Refabricated che comprendono l'item intero e il suo taglio equivalente, mantenendo separati crudo e cotto e senza duplicare le ricette. Verificati sul branch `fabric/latest/26.3` (revisione `1b85d66f5e2aba88592d7f4fb203d582f4d3cbe3`): `#c:foods/raw_cod` (cod/cod_slice), `#c:foods/raw_salmon` (salmon/salmon_slice), `#c:foods/raw_beef` (beef/minced_beef), `#c:foods/raw_pork` (porkchop/bacon tramite raw_bacon). Per i futuri piatti verificare analogamente i tag di pollo e montone. Il ragù conserva `farmersdelight:minced_beef` come richiesto esplicitamente; le ricette dei salumi che richiedono specificamente ham o bacon restano invariate. Quantità, metodi e risultati invariati.

## 2.0.0 – Risotti: implementazione

Approvati solo i nove risotti sotto. Gli altri risotti proposti non sono stati implementati. Tutti utilizzano Cooking Pot, una ciotola per il risultato e nessun crafting alternativo. Per il salmone si usa il tag FDR `#c:foods/raw_salmon`, valido per salmone intero o affettato. La zucca usa `farmersdelight:pumpkin_slice`. Le texture 16×16 RGBA mantengono i pixel del recipiente dei risotti originali `risotto_with_tomato_sauce.png` e `risotto_with_mushroom.png`; il riso e i condimenti hanno profili e palette individuali.

| Item | Ingredienti effettivi | Fame | Saturation modifier | Nourishment |
| --- | --- | ---: | ---: | --- |
| `risotto_with_pumpkin` | `#c:crops/rice`, `farmersdelight:pumpkin_slice`, `italiansdelight:grated_parmigiano_reggiano` | 12 | 0.75 | MEDIUM |
| `risotto_ai_quattro_formaggi` | `#c:crops/rice`, `italiansdelight:gorgonzola_wedge`, `italiansdelight:grated_parmigiano_reggiano`, `italiansdelight:provolone_slice`, `italiansdelight:scamorza_slice` | 14 | 0.8 | LONG |
| `risotto_with_almonds` | `#c:crops/rice`, `italiansdelight:chopped_almonds`, `italiansdelight:cream_bowl` | 12 | 0.75 | MEDIUM |
| `risotto_with_pancetta` | `#c:crops/rice`, `italiansdelight:pancetta_slice`, `italiansdelight:grated_parmigiano_reggiano` | 12 | 0.8 | MEDIUM |
| `risotto_with_ragu` | `#c:crops/rice`, `italiansdelight:ragu`, `italiansdelight:grated_parmigiano_reggiano` | 14 | 0.75 | LONG |
| `risotto_with_salmon` | `#c:crops/rice`, `#c:foods/raw_salmon`, `italiansdelight:cream_bowl` | 12 | 0.75 | MEDIUM |
| `risotto_with_sausage` | `#c:crops/rice`, `italiansdelight:sausage`, `italiansdelight:grated_parmigiano_reggiano` | 12 | 0.8 | MEDIUM |
| `risotto_with_mushrooms_and_sausage` | `#c:crops/rice`, `#c:mushrooms`, `italiansdelight:sausage`, `italiansdelight:grated_parmigiano_reggiano` | 14 | 0.75 | LONG |
| `risotto_with_chili_pepper` | `#c:crops/rice`, `italiansdelight:chili_pepper`, `farmersdelight:tomato_sauce`, `italiansdelight:olive_oil_bottle` | 10 | 0.7 | MEDIUM |

Valori nutritivi proposti in continuità con i risotti precedenti. Test in gioco, JEI e compilazione da verificare.

## Uniformazione recipienti

Verificati tutti i 22 piatti di pasta e 14 risotti; aggiornati 21 piatti di pasta e 11 risotti. Carbonara, risotto al sugo, risotto ai funghi e risotto con scamorza e olive mantenuti invariati. Recipienti standard secondo `docs/PROMPTS.md`; sagome e condimenti distinti. Nessuna modifica alle ricette o al codice.

## 2.0.0 – Secondi: implementazione

Diciassette piatti approvati: 2 Feast di pollo, 3 frittate piazzabili, 5 piatti in ciotola e 7 alimenti senza recipiente. Il pollo usa un solo pollo cotto intero, come il Roast Chicken di FDR, e otto ingredienti di accompagnamento in Crafting Table; le frittate e i secondi individuali usano esclusivamente Cooking Pot. Le polpette richiedono carne macinata, mentre gli altri piatti con carne/pesce vanilla usano i tag FDR specifici. Nessun ingrediente intermedio aggiunto. Le porzioni non hanno ricette alternative. Il vassoio pieno è recuperabile; se parzialmente consumato, restituisce solo una ciotola. Le frittate parziali restituiscono soltanto le fette rimaste. JEI mostra le ricette standard e pagine informative sulle porzioni. I valori nutrizionali sono proposti e da collaudare.

### Revisione Feast e crostate

I due Feast di pollo richiedono `minecraft:cooked_chicken` intero, non un singolo taglio, per mantenere il bilanciamento delle quattro porzioni come in FDR. Il nome inglese non contiene più Feast; il BlockItem usa `PlaceableItem` di FDR per il tooltip localizzato in corsivo. Rimossi esclusivamente `fermented/mead_almond_cake.json` e `fermented/mead_cherry_tart.json`; ricette base, ricomposizione, taglio e varianti con sidro invariate.

### Compatibilità carote e patate (2.0.0)

Audit di tutti i 57 file ricetta aggiunti/modificati dal commit iniziale delle proposte: sette ricette interessate. `#italiansdelight:carrot_ingredients` accetta carota o fetta; `#italiansdelight:raw_potato_ingredients` patata cruda o fetta cruda; `#italiansdelight:cooked_potato_ingredients` patata cotta o fetta cotta. Non alterare il requisito crudo/cotto delle ricette. Una patata cotta sul tagliere produce quattro fette cotte; le fette crude possono essere cotte singolarmente in forno, affumicatore o falò. La fetta cotta è un alias del topping canonico `italiansdelight:pizza_toppings/potato_slice`, con la medesima texture della pizza e senza duplicare la tipologia di ingrediente. I taglieri usano la geometria originale della base FDR; i modelli dei salumi e dei formaggi restano provvisori, spostati sopra il nuovo piano. Il giocatore ottiene una porzione commestibile senza recipiente; le quattro porzioni concordate e gli ID precedenti sono conservati.

## 2.0.0 – Street food: panini approvati

Quattro panini implementati con ricette shapeless, tag `#c:foods/bread`, salumi affettati e formaggi esistenti, senza recipiente. Texture originali 16×16 RGBA ispirate alla prospettiva dei panini FDR, senza copiare i pixel. Valori nutrizionali iniziali: mortadella 7/0.7, prosciutto, speck e salame 9/0.8. Verificare in gioco. Gli altri street food restano da valutare; per i prodotti da forno (calzone, grissini, taralli) preferire preparazione cruda e cottura in forno, non Cooking Pot. Per i fritti valutare separatamente il metodo compatibile con FDR (Cooking Pot solo se appropriato, oppure preparazione cruda e cottura). Nessun altro alimento approvato in questa fase.

## 2.0.0 – Street food: frittura e forno

Approvati panzerotto (fritto e al forno), calzone, arancini al ragù e prosciutto, taralli e grissini. Sei preparazioni crude non commestibili, sette risultati commestibili. Frittura esclusivamente nel Cooking Pot FDR: preparazione cruda + una bottiglia di olio d'oliva; nessuna ciotola richiesta. Il Cooking Pot FDR gestisce i contenitori degli ingredienti. Cottura al forno esclusivamente tramite ricette smelting. Panzerotto e calzone usano impasto di grano FDR, mozzarella e salsa di pomodoro; il calzone aggiunge prosciutto crudo. Gli arancini usano riso cotto, mozzarella, pangrattato e il ripieno corrispondente. I taralli usano impasto, olio e vino bianco; i grissini impasto, olio e sale. Le ultime due ricette producono tre preparazioni crude, ciascuna da cuocere singolarmente. Valori nutrizionali iniziali e texture da verificare in gioco. Nessuna nuova macchina. Corrette le sagome del pane dei quattro panini senza alterare i pixel dei ripieni.

### Street food – grissini con prosciutto crudo

Implementati: grissini cotti + una fetta di prosciutto crudo (crafting shapeless, un risultato, 6 punti fame, modificatore 0.65). Texture 16×16, nessun recipiente. Ridisegnati panzerotti e taralli crudi/cotti. Nomi dei 14 risotti uniformati in IT/EN senza modificare gli ID registrati.

### 2.0.0 – Dolci approvati

Solo cannoli siciliani e biscotti alle ciliegie; panna cotta rinviata. Cialda del cannolo cruda (impasto di grano FDR, cacao, zucchero, resa 2), frittura nel Cooking Pot con una bottiglia di olio e farcitura shapeless con ricotta, zucchero e cacao. Biscotti alle ciliegie ottenuti direttamente con crafting shapeless (impasto, zucchero, marmellata, resa 4), senza preparazione cruda né cottura separata. Cinque texture originali 16×16, di cui quattro attive e una conservata per un aggiornamento futuro: il contorno dei biscotti alle mandorle è conservato, con frolla e bordo tostato distinti e marmellata ripristinata pixel per pixel dalla prima versione. La panna cotta non è registrata: resta soltanto il PNG, da riprendere eventualmente nell'update di Natale. Valori nutrizionali iniziali: cannolo 7/0.65, biscotti 3/0.35. Nessun altro dolce implementato.

### 2.0.0 – Ultimi primi al forno

Approvati soltanto lasagna, cannelloni e pasta al forno; nessun ingrediente di base nuovo. Mozzarella sostituisce la besciamella. Lasagna e pasta al forno: quattro sfoglie/porzioni di pasta, due ragù, mozzarella affettata, parmigiano grattugiato, ciotola; crafting shapeless della preparazione cruda e forno vanilla. Risultato piazzabile con quattro porzioni in ciotola, vassoio FDR, cinque stati; vassoio parzialmente consumato restituisce solo la ciotola. Cannelloni: due sfoglie, ragù, mozzarella, parmigiano, ciotola; preparazione cruda e forno, piatto singolo. Eliminati i dieci crafting alternativi in recipe/fermented, conservate le ricette originali; modello bottiglia succo di ciliegie corretto. Valori nutrizionali e resa in gioco da testare.

# Italian's Delight Refabricated 2.0.0 — Decisioni sugli avanzamenti

**Stato:** specifica di progettazione approvata con le modifiche espresse dal maintainer il 28 dicembre 2026. **Tutte le otto sezioni visibili sono implementate per il collaudo (55 avanzamenti); l'unico segreto resta da implementare quando esisterà l'interazione con l'ananas.** Vedi [ADVANCEMENTS_INTRODUCTION_TESTING.md](ADVANCEMENTS_INTRODUCTION_TESTING.md).  
**Branch di riferimento:** `feature/2.0.0`.

## 1. Decisioni vincolanti

- Creare una **scheda di avanzamenti autonoma** per Italian's Delight, separata da Farmer's Delight, con un **unico albero principale** e rami tematici.
- Conservare i nomi in **italiano e inglese**; predisporre entrambe le traduzioni.
- Usare **icone di item/blocchi esistenti** nella mod, senza inventare registrazioni.
- **«Le basi della cucina / Cooking Basics» è escluso:** la farina non esiste nella mod e non va introdotta per questo avanzamento.
- **«Un vero chef / A True Chef» deve utilizzare l'icona di un piatto**, non un cappello da chef.
- **«L'arte del pizzaiolo / The Art of Pizza Making» è escluso**: non creare l'avanzamento finale che richieda tutti quelli del ramo pizza.
- **«Annata eccezionale / Exceptional Vintage» richiede un vino con qualità >= 75%**, non il valore massimo assoluto.
- Gli avanzamenti di **Natale** formano una **sottosezione del ramo Dolci**, non un ramo principale autonomo.
- Prevedere **un solo avanzamento segreto**, «Questo è un crimine! / This Is a Crime!», collegato al tentativo di mettere **ananas sulla pizza**. L'interazione è **da progettare/implementare**: non va considerata già presente; nessun altro segreto.
- Tipi di avanzamento approvati: **task**, **goal**, **challenge** e **hidden** (quest'ultimo solo per il segreto previsto).
- Approvati **sfondo della terracotta vanilla** (`minecraft:block/terracotta`, senza asset personalizzati) e **trigger personalizzati** per azioni reali di stagionatura, fermentazione e composizione delle pizze: evitare di sostituirli indiscriminatamente con il semplice possesso degli item.

## 2. Catalogo pianificato

Le voci seguenti provengono dalla proposta precedente e rimangono nel piano, **salve le esclusioni e le modifiche sopra indicate**. I requisiti e le icone sono specifiche di design, non la prova che esistano già tutti gli item, i trigger o le meccaniche necessarie.

### 2.1 Introduzione — 4 avanzamenti

| Italiano | English | Condizione | Icona proposta |
|---|---|---|---|
| Benvenuto in Italia! | Welcome to Italy! | Ottenere il primo ingrediente della mod | Bandiera italiana, **solo se disponibile come icona valida**; altrimenti scegliere un item esistente |
| Un vero chef | A True Chef | Preparare il primo piatto italiano | **Piatto** |
| La cucina della nonna | Grandma's Kitchen | Ottenere 25 piatti differenti | Lasagna |
| Maestro della cucina italiana | Master of Italian Cuisine | Ottenere tutti i piatti della mod | Piatto di pasta |

### 2.2 Agricoltura e frutteti — 10 avanzamenti

| Italiano | English | Condizione | Icona proposta |
|---|---|---|---|
| Terra fertile | Fertile Soil | Piantare una coltura della mod | Semi |
| L'oro verde | Green Gold | Raccogliere le olive | Oliva |
| Un albero millenario | A Thousand-Year-Old Tree | Far crescere un ulivo monumentale | Alberello d'ulivo |
| Dolce raccolto | Sweet Harvest | Raccogliere le ciliegie | Ciliegie |
| Mandorle per tutti | Almonds for Everyone | Raccogliere le mandorle | Mandorla |
| Il viticoltore | The Winemaker | Raccogliere il primo grappolo d'uva | Uva rossa |
| Tra i filari | Among the Vines | Coltivare uva bianca e rossa | Uva bianca |
| Quanto scotta! | That's Hot! | Raccogliere un peperoncino | Peperoncino |
| Peperoncino fantasma | Ghost Pepper | Ottenere un Ghost Pepper | Ghost Pepper |
| Il contadino italiano | The Italian Farmer | Raccogliere tutti i prodotti agricoli della mod | Icona di prodotto agricolo esistente; «cassetta di olive» solo se disponibile |

### 2.3 Salumi e formaggi — 8 avanzamenti

| Italiano | English | Condizione | Icona proposta |
|---|---|---|---|
| L'arte della stagionatura | The Art of Aging | Appendere il primo alimento da stagionare | Gancio |
| La pazienza è una virtù | Patience Is a Virtue | Completare la prima stagionatura | Salame |
| Il salumiere | The Butcher | Ottenere tutti i salumi stagionati | Prosciutto |
| Il casaro | The Cheesemaker | Produrre il primo formaggio | Formaggio esistente |
| Una questione di tempo | A Matter of Time | Stagionare il primo formaggio | Parmigiano |
| Dici cheese! | Say Cheese! | Ottenere tutti i tipi di formaggio | Gorgonzola |
| Affumicato alla perfezione | Smoked to Perfection | Ottenere una scamorza affumicata | Scamorza affumicata |
| La cantina dei sapori | The Aging Cellar | Completare la stagionatura di tutti i salumi e formaggi | Provolone |

### 2.4 Pizza — 7 avanzamenti (senza completamento dell'intero ramo)

| Italiano | English | Condizione | Icona proposta |
|---|---|---|---|
| Mani in pasta | Hands in the Dough | Preparare il primo impasto | Impasto |
| Il pizzaiolo | The Pizza Maker | Cuocere la prima pizza | Pizza Margherita |
| Una semplice Margherita | A Simple Margherita | Preparare una Margherita | Margherita |
| Quattro gusti, una pizza | Four Flavors, One Pizza | Preparare una pizza con quattro quarti differenti | Pizza mista |
| L'unione fa la pizza | United We Pizza | Ricomporre una pizza usando quattro fette | Fetta di pizza |
| Non solo pizza | More Than Pizza | Preparare calzone e panzerotti | Calzone |
| Pizzeria italiana | Italian Pizzeria | Preparare tutti i **23 gusti** riconosciuti nel catalogo di riferimento | Pizza Principessa |

**Escluso:** «L'arte del pizzaiolo / The Art of Pizza Making».

### 2.5 Pasta e risotti — 6 avanzamenti

| Italiano | English | Condizione | Icona proposta |
|---|---|---|---|
| Pasta, naturalmente! | Pasta, Naturally! | Preparare il primo piatto di pasta | Pasta al pomodoro |
| Al dente | Al Dente | Preparare cinque tipi di pasta | Pasta |
| La tradizione romana | Roman Tradition | Preparare carbonara e amatriciana | Carbonara |
| Strato dopo strato | Layer by Layer | Preparare una lasagna | Lasagna |
| Il re dei risotti | King of Risotto | Preparare tutti i risotti | Risotto |
| Pasta ogni giorno | Pasta Every Day | Preparare tutti i piatti di pasta | Pasta al ragù |

### 2.6 Bevande e fermentazione — 7 avanzamenti

| Italiano | English | Condizione | Icona proposta |
|---|---|---|---|
| La prima spremitura | The First Press | Utilizzare una Crushing Tub | Crushing Tub |
| Una goccia d'oro | A Drop of Gold | Produrre olio d'oliva | Bottiglia di olio |
| Succo fresco | Fresh Juice | Produrre il primo succo | Succo d'uva |
| L'arte della fermentazione | The Art of Fermentation | Completare la prima fermentazione | Brewing Barrel |
| Un brindisi! | Cheers! | Produrre il primo vino | Vino rosso |
| Annata eccezionale | Exceptional Vintage | Produrre un vino con **qualità >= 75%** | Vino |
| La cantina italiana | The Italian Cellar | Produrre tutte le bevande fermentate | Vino bianco |

### 2.7 Dolci — 3 avanzamenti generali e sottosezione Natale di 5

| Italiano | English | Condizione | Icona proposta |
|---|---|---|---|
| Un po' di dolcezza | A Little Sweetness | Preparare il primo dolce | Biscotto |
| Tirami su! | Pick Me Up! | Preparare un tiramisù | Tiramisù |
| Dalla Sicilia con amore | From Sicily with Love | Preparare un cannolo siciliano | Cannolo |

#### Sottosezione: Natale (all'interno di Dolci)

| Italiano | English | Condizione | Icona proposta |
|---|---|---|---|
| Natale all'italiana | Italian Christmas | Preparare panettone e pandoro | Panettone |
| Sapori di Puglia | Flavors of Puglia | Preparare cartellate, pettole e vincotto | Cartellate |
| Il dilemma di Natale | The Christmas Dilemma | Mangiare panettone e pandoro | Pandoro |
| Il pasticcere | The Pastry Chef | Preparare tutti i dolci | Torta alle mandorle |
| Non manca nulla! | Nothing Is Missing! | Comporre un vassoio natalizio completo | Vassoio natalizio |

### 2.8 Tavola e convivialità — 5 avanzamenti

| Italiano | English | Condizione | Icona proposta |
|---|---|---|---|
| Tutti a tavola! | Everyone to the Table! | Piazzare il primo piatto condivisibile | Lasagna |
| L'antipasto perfetto | The Perfect Appetizer | Preparare un tagliere misto | Tagliere |
| Pranzo della domenica | Sunday Lunch | Preparare antipasto, primo, secondo e dolce | Pollo alla cacciatora |
| Un banchetto italiano | An Italian Feast | Piazzare dieci piatti condivisibili differenti | Piatto di portata esistente |
| Buon appetito! | Enjoy Your Meal! | Mangiare tutti i piatti della mod | Tagliere misto |

### 2.9 Unico segreto — 1 avanzamento nascosto

| Italiano | English | Condizione | Icona proposta |
|---|---|---|---|
| Questo è un crimine! | This Is a Crime! | **Tentare di aggiungere ananas a una pizza** | Ananas **solo se disponibile**; altrimenti un item esistente |

**Dipendenza di sviluppo:** oggi la condizione è una *meccanica futura*, non un trigger esistente. Definire un'interazione concreta, limitata e verificabile prima di implementare l'avanzamento. **Non introdurre automaticamente un item ananas o una ricetta di pizza all'ananas** sulla base di questo documento. Gli altri sette segreti precedentemente proposti sono esclusi.

## 3. Regole di implementazione

1. **Niente funzionalità inventate:** mappare ogni requisito a registrazioni, ricette ed eventi reali. Eventuali nomi/icone mancanti richiedono un'alternativa già presente oppure una decisione esplicita.
2. **Trigger corretti:** su richiesta del maintainer, gli avanzamenti di creazione/produzione verificano il possesso dell'oggetto almeno una volta (`inventory_changed`), non il crafting. Distinguere le azioni esplicite di piazzare, usare, mangiare, appendere e ricomporre la pizza. Per azioni non rilevabili con i trigger vanilla, aggiungere criteri personalizzati nel rispetto della compatibilità.
3. **Progressi multipli:** per “tutti i tipi”, “tutti i piatti” e collezioni, definire un insieme di ID verificato e le condizioni `requirements` prima di scrivere i JSON. Evitare conteggi presunti se il catalogo cambia.
4. **Rami e presentazione:** una root “Benvenuto in Italia!”, sette rami tematici più l'introduzione; il Natale è un sotto-ramo di Dolci. Solo “Questo è un crimine!” è `hidden`.
5. **Stile grafico:** usare le icone degli item esistenti e lo sfondo della terracotta vanilla, senza texture custom; verificare resa e leggibilità in gioco.
6. **Localizzazione:** nomi e descrizioni in `it_it` e `en_us`; le traduzioni ulteriori saranno gestite secondo la strategia generale delle lingue del progetto.
7. **Compatibilità:** preservare ID già registrati, comportamento di Farmer's Delight, ricette e modelli/UV/hitbox dei prodotti appesi. Nessuna modifica di gameplay deve derivare automaticamente dalla sola documentazione.
8. **Collaudo:** compilazione, avvio client e server, progressione di ogni criterio, reload del mondo, salvataggio dei progressi e test delle condizioni segrete, se implementate.

### Aggiornamento collaudo — Introduzione e Pasta e risotti

- Tutti gli avanzamenti visibili hanno toast e chat abilitati, root inclusa su richiesta del maintainer.
- Sfondo terracotta vanilla tramite ID di texture `minecraft:block/terracotta`; contatori nativi mediante requisiti separati.
- Pasta e risotti: 25 tipi di pasta e 14 risotti; porzioni e piatti interi di lasagna/pasta al forno valgono come un tipo nel ramo pasta. I criteri verificano l'ottenimento dei piatti cotti, come da decisione del maintainer. Catalogo intro invariato a 113 ID.
- Migrazione una tantum dei progressi storici dai tracker esistenti.

### Aggiornamento collaudo — Dolci e Natale

- Mantenuta una sola scheda. I rami Introduzione, Pasta e risotti e Dolci partono dalla root; dentro ciascun ramo massimo due figli per nodo, evitando quattro avanzamenti impilati nella stessa colonna. Il layout rimane quello automatico di Minecraft; trascinare la schermata per vedere i nodi fuori dall'area visibile.
- Dolci: 16 tipi del catalogo creativo, esclusi i gusci per cannoli e le porzioni come tipi separati. Le porzioni e i piatti interi equivalgono nel ramo Dolci; il catalogo introduttivo resta invariato a 113 ID.
- Tiramisù, cannolo, panettone, pandoro e vassoio: **possesso dell'oggetto finale almeno una volta**, tramite `inventory_changed`; il criterio `recipe_crafted` è stato rimosso per questi avanzamenti dopo il collaudo. Il dilemma di Natale richiede consumo reale delle due fette. Primo dolce, Sapori di Puglia e Pasticcere usano ottenimento degli item, in attesa di trigger per ogni lavorazione non vanilla. Pettole e vincotto appartengono alla sezione Puglia, non al catalogo creativo Dolci.
- Nessun nuovo trigger Java, nessuna nuova texture, nessuna modifica alle ricette.

### Aggiornamento collaudo — possesso e Salumi e formaggi

- Tutti gli avanzamenti di creazione già implementati usano criteri persistenti di ottenimento nell'inventario; non richiedono crafting, oggetti simultaneamente nell'inventario o necessariamente nella mano selezionata. Conservati gli ID e i nomi dei criteri esistenti. Il consumo di panettone/pandoro resta reale.
- Una migrazione invisibile una tantum recupera i cinque criteri dei dolci dai tracker storici esistenti, quando presenti; non può ricostruire oggetti mai registrati.
- Salumi e formaggi: 8 avanzamenti in un quarto ramo dalla root. L'arte della stagionatura verifica l'interazione su un gancio con uno dei 9 stati di prodotto da lavorare; posare soltanto un gancio non basta.
- Il salumiere: 7 prodotti effettivamente essiccati tramite gancio. Mortadella, che viene cotta/affumicata e non essiccata, è esclusa dalla raccolta dei salumi stagionati.
- Dici cheese!: 11 tipi di formaggi finiti, esclusi i precursori freschi come tipi separati. La cantina dei sapori: 7 salumi essiccati + 5 formaggi stagionati/essiccati = 12. Porzioni, spicchi o grattugiato valgono come la rispettiva varietà, non contano due volte.
- Per gli avanzamenti di produzione/stagionatura il possesso del prodotto finale è il criterio, non la prova che il giocatore abbia personalmente eseguito l'intera stagionatura. Le descrizioni dichiarano l'ottenimento. Nessuna modifica alle ricette, ai timer, ai blocchi, ai modelli, alle hitbox o al codice Java.

### Aggiornamento collaudo — completamento delle sezioni visibili

- Agricoltura: 10 avanzamenti; nove prodotti distinti; piantagione reale delle viti, crescita monumentale mediante farina d'ossa verificata sul tronco 2×2. La crescita spontanea non attribuisce l'azione a un giocatore.
- Pizza: 7 avanzamenti; 23 gusti canonici ricavati dai componenti effettivi delle pizze intere o delle fette, Margherita intera, quattro quarti distinti e ricomposizione reale nella griglia di crafting. La creazione generica continua a richiedere ottenimento, non crafting.
- Bevande: 7 avanzamenti; prima spremitura attribuita al giocatore solo se il volume aumenta davvero, 7 prodotti fermentati (5 bevande e 2 aceti); qualità >=75 su vino rosso, bianco o di ciliegia in bottiglia/secchio.
- Tavola: 5 avanzamenti; 19 piatti condivisibili disponibili, contatore nativo 10 con tracker persistenti (anche pizza piazzata tramite interazione custom), 4 portate ottenute indipendentemente, 95 cibi/bevande direttamente consumabili. Piatti interi non commestibili sono rappresentati dalle porzioni; i quattro taglieri/vassoi compositi non sono cibi consumabili direttamente.
- Migrazione una tantum dei nuovi criteri di possesso quando il precedente tracker dei 113 piatti lo consente; nessuna ricostruzione di componenti o azioni non registrate.
- Nessun ananas, ricetta, asset o avanzamento segreto fittizio introdotto; attesa della meccanica prevista.

## 4. Esclusioni esplicite

- ❌ Le basi della cucina / Cooking Basics (farina assente).
- ❌ L'arte del pizzaiolo / The Art of Pizza Making.
- ❌ Gli altri sette segreti: Inferno in bocca, Il formaggio non basta mai, Pizza per colazione, Una cantina ben fornita, Made in Italy, Mamma mia!, Il dolce non va nello stomaco.
- ❌ Qualità massima assoluta per “Annata eccezionale”: soglia corretta **75% o superiore**.

## 5. Riepilogo

| Sezione | Numero |
|---|---:|
| Introduzione | 4 |
| Agricoltura e frutteti | 10 |
| Salumi e formaggi | 8 |
| Pizza | 7 |
| Pasta e risotti | 6 |
| Bevande e fermentazione | 7 |
| Dolci (inclusi 5 natalizi) | 8 |
| Tavola e convivialità | 5 |
| Segreto | 1 |
| **Totale previsto** | **56** |

**Nota:** questo documento fissa le scelte approvate. Le condizioni restano da verificare tecnicamente contro il catalogo effettivo prima di implementare, specialmente le azioni di creazione/consumo, i trigger personalizzati e l'interazione segreta con l'ananas.

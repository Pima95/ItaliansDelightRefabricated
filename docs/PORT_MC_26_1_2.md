# Italian's Delight Refabricated 1.3.0 — Fabric 26.1.x

Branch `feature/mc-26.1.2`, base main 7f5d433fe7321f1c868cde564e1bbd58d0900f54. JAR candidato: `italiansdelight-1.3.0-mc26.1.2.jar`.

Il port conserva gli adattamenti del precedente 1.2.0: niente pioppo (non presente in 26.1.x), API worldgen/registri e codec loot/advancement precedenti. Include le novità di main, compresi taglieri, dolci natalizi, portate, frittate ricomponibili e pizza reassembly.

Java 25, Loader 0.20.1, Fabric API 0.155.4+26.1.2, FDR 26.1-3.6.30+refabricated. JEI 9384703 e Serene Seasons 8351062 sono le coordinate di sviluppo 26.1.2; per le patch precedenti scegliere versioni compatibili delle integrazioni opzionali.

Il metadata consente esclusivamente 26.1, 26.1.1 e 26.1.2; questo non certifica la compatibilità binaria. La CI costruisce il candidato 26.1.2 e il workflow server verifica le tre versioni mediante ambienti di sviluppo separati. Testare anche lo stesso JAR finale su tutte e tre le patch, con e senza JEI, Serene Seasons, in mondi di prova nuovi; non retrocedere salvataggi da versioni più recenti. Nessun rilascio o tag automatico.

```powershell
git fetch origin
git switch feature/mc-26.1.2
git pull --ff-only origin feature/mc-26.1.2
.\gradlew.bat clean build
.\gradlew.bat runClient
```

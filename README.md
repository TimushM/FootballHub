# FootballHub

## Spustenie aplikácie

### Požiadavky

Pred spustením si pripravte:

- nainštalovaný Docker s podporou Docker Compose,
- JDK 21,
- Apache Maven,
- prístupový token pre službu [Football-Data.org](https://www.football-data.org) (token si môžete vytvoriť na tejto stránke).

### Postup

V termináli prejdite do koreňového priečinka projektu, v ktorom sa nachádza súbor `pom.xml`, a vykonajte tieto príkazy postupne:

1. Spustite databázu PostgreSQL:

   ```bash
   docker compose up -d
   ```

2. Nastavte token Football-data.org. Nahraďte `váš_klúč` svojím platným tokenom:

   ```bash
   export FOOTBALL_DATA_TOKEN='váš_klúč'
   ```

3. Načítajte futbalové údaje do databázy:

   ```bash
   mvn -q -DskipTests compile exec:java@import
   ```

4. Vložte údaje o populárnych prestupoch:

   ```bash
   docker exec -i football-db psql -v ON_ERROR_STOP=1 -U football -d football -f - < db/seed-popular-transfers.sql
   ```

5. Vložte ukážkové kurzy:

   ```bash
   docker exec -i football-db psql -U football -d football < db/seed-demo-odds.sql
   ```

6. Spustite aplikáciu:

   ```bash
   mvn clean javafx:run
   ```

Aplikácia sa spustí v okne JavaFX. Token je nastavený iba pre aktuálne otvorený terminál; po jeho zatvorení ho bude potrebné nastaviť znova.

### Manuálne overenie stávky cez PostgreSQL

Najprv treba podať akúkoľvek stávku v aplikácii a potom to vykonať v termináli samotného projektu:

1. Otvorte konzolu databázy:

    ```bash
    docker exec -it football-db psql -U football -d football
   ```
2. V psql vyhľadajte vytvorený tiket a jeho skutočné ID zápasu:

    ```
   SELECT b.id AS ticket_id, m.id AS match_id, o.code, mk.type, mk.line
   FROM bet b
   JOIN bet_selection bs ON bs.bet_id = b.id
   JOIN outcome o ON o.id = bs.outcome_id
   JOIN market mk ON mk.id = o.market_id
   JOIN match m ON m.id = mk.match_id
   WHERE b.status = 'PENDING' AND b.type = 'SINGLE'
   ORDER BY b.placed_at DESC;
   ```
3. Nastavte výsledok zápasu tak, aby zodpovedal tipu:

    ```
   UPDATE match
   SET home_score = 0, away_score = 0, status = 'FINISHED'
   WHERE id = id_stavky;
   ```

Po nastavení výsledku zápasu musíte kliknúť na tlačidlo „Vyhodnotiť zápasy“ na karte „Stávky“. Následne vám bude vyplatená výhra alebo prehráte svoju stávku.

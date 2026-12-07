CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE app_user (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name          VARCHAR(40)   NOT NULL,
    email         VARCHAR(100)  NOT NULL UNIQUE, 
    password_hash VARCHAR(255)  NOT NULL,    
    balance       DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (balance >= 0)
);

CREATE TABLE team (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    external_id  BIGINT UNIQUE, 
    name         VARCHAR(100) NOT NULL, 
    short_name   VARCHAR(50),  
    tla          VARCHAR(10),      
    crest_url    VARCHAR(255),     
    type         VARCHAR(20)  NOT NULL DEFAULT 'CLUB' CHECK (type IN ('CLUB','NATIONAL')), 
    country      VARCHAR(50)  NOT NULL,     
    stadium      VARCHAR(100), 
    founded_year INT   
);

CREATE TABLE player (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    external_id    BIGINT UNIQUE,
    team_id        BIGINT REFERENCES team(id) ON DELETE SET NULL, 
    display_name   VARCHAR(100) NOT NULL, 
    first_name     VARCHAR(100) NOT NULL DEFAULT '',
    last_name      VARCHAR(100) NOT NULL,
    birth_date     DATE,
    country        VARCHAR(50)  NOT NULL,   
    position       VARCHAR(30)  NOT NULL,
    shirt_number   INT, 
    height_cm      INT,
    contract_start DATE,
    contract_until DATE, 
    matches_played INT NOT NULL DEFAULT 0,
    goals          INT NOT NULL DEFAULT 0, 
    assists        INT NOT NULL DEFAULT 0,
    yellow_cards   INT NOT NULL DEFAULT 0, 
    red_cards      INT NOT NULL DEFAULT 0 
);

CREATE TABLE transfer (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    external_id    VARCHAR(100) UNIQUE, 
    player_id      BIGINT NOT NULL REFERENCES player(id) ON DELETE CASCADE,
    from_team_id   BIGINT REFERENCES team(id),
    to_team_id     BIGINT REFERENCES team(id),
    from_team_name VARCHAR(100),
    to_team_name   VARCHAR(100),
    transfer_date  DATE NOT NULL,
    type           VARCHAR(20) NOT NULL
                   CHECK (type IN ('PERMANENT','LOAN','FREE','UNKNOWN')),
    fee_eur        DECIMAL(12,2),
    source         VARCHAR(30) NOT NULL DEFAULT 'MANUAL', 
    fetched_at     TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE TABLE match (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    external_id      BIGINT UNIQUE,
    home_team_id     BIGINT NOT NULL REFERENCES team(id), 
    away_team_id     BIGINT NOT NULL REFERENCES team(id),
    competition      VARCHAR(60) NOT NULL,
    competition_code VARCHAR(10),
    season           VARCHAR(20) NOT NULL,
    kickoff_at       TIMESTAMP   NOT NULL,
    home_score       INT,
    away_score       INT,
    status           VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED'
                     CHECK (status IN ('SCHEDULED','LIVE','FINISHED','POSTPONED','CANCELLED')),
    CHECK (home_team_id <> away_team_id)
);

CREATE TABLE market (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    match_id   BIGINT NOT NULL REFERENCES match(id) ON DELETE CASCADE,
    type       VARCHAR(30) NOT NULL CHECK (type IN ('MATCH_RESULT','TOTAL_GOALS')),
    line       DECIMAL(4,2),
    status     VARCHAR(20) NOT NULL DEFAULT 'OPEN'
               CHECK (status IN ('OPEN','CLOSED','SETTLED')),
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    UNIQUE (match_id, type)
);

CREATE TABLE outcome (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    market_id BIGINT NOT NULL REFERENCES market(id) ON DELETE CASCADE,
    code      VARCHAR(20)  NOT NULL,
    odds      DECIMAL(6,2) NOT NULL CHECK (odds > 1.00),
    result    VARCHAR(20)  NOT NULL DEFAULT 'PENDING'
              CHECK (result IN ('PENDING','WON','LOST','VOID')),
    UNIQUE (market_id, code)
);

CREATE TABLE bet (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id              BIGINT NOT NULL REFERENCES app_user(id),
    type                 VARCHAR(20) NOT NULL CHECK (type IN ('SINGLE','EXPRESS')),
    stake_eur            DECIMAL(12,2) NOT NULL CHECK (stake_eur > 0),
    total_odds           DECIMAL(10,2) NOT NULL CHECK (total_odds >= 1.00),
    potential_payout_eur DECIMAL(12,2) NOT NULL,
    status               VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                         CHECK (status IN ('PENDING','WON','LOST','VOID')),
    placed_at            TIMESTAMP NOT NULL DEFAULT now(),
    settled_at           TIMESTAMP
);

CREATE TABLE bet_selection (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bet_id            BIGINT NOT NULL REFERENCES bet(id) ON DELETE CASCADE,
    outcome_id        BIGINT NOT NULL REFERENCES outcome(id),
    odds_at_placement DECIMAL(6,2) NOT NULL CHECK (odds_at_placement > 1.00),
    result            VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                      CHECK (result IN ('PENDING','WON','LOST','VOID')),
    UNIQUE (bet_id, outcome_id)
);

CREATE TABLE wallet_transaction (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id       BIGINT NOT NULL REFERENCES app_user(id),
    bet_id        BIGINT REFERENCES bet(id),
    type          VARCHAR(20) NOT NULL
                  CHECK (type IN ('DEPOSIT','BET_STAKE','BET_WIN','BET_REFUND')),
    amount_eur    DECIMAL(12,2) NOT NULL,
    balance_after DECIMAL(12,2) NOT NULL,
    created_at    TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_player_team        ON player(team_id);
CREATE INDEX idx_player_name        ON player(display_name);
CREATE INDEX idx_transfer_player    ON transfer(player_id);
CREATE INDEX idx_transfer_date      ON transfer(transfer_date DESC);
CREATE INDEX idx_match_kickoff      ON match(kickoff_at);
CREATE INDEX idx_match_home         ON match(home_team_id);
CREATE INDEX idx_match_away         ON match(away_team_id);
CREATE INDEX idx_market_match       ON market(match_id);
CREATE INDEX idx_bet_user           ON bet(user_id);
CREATE INDEX idx_selection_outcome  ON bet_selection(outcome_id);
CREATE INDEX idx_wallet_user        ON wallet_transaction(user_id);

COMMENT ON TABLE app_user           IS 'Používatelia aplikácie';
COMMENT ON TABLE team               IS 'Futbalové tímy (kluby a reprezentácie)';
COMMENT ON TABLE player             IS 'Hráči a ich štatistika';
COMMENT ON TABLE transfer           IS 'Prestupy hráčov medzi tímami';
COMMENT ON TABLE match              IS 'Zápasy (čas začiatku v UTC)';
COMMENT ON TABLE market             IS 'Stávkové trhy k zápasu (výsledok 1X2, počet gólov)';
COMMENT ON TABLE outcome            IS 'Možnosti trhu s kurzom';
COMMENT ON TABLE bet                IS 'Stávkový tiket používateľa (jednotlivá alebo kombinovaná stávka)';
COMMENT ON TABLE bet_selection      IS 'Jednotlivé tipy v tikete s kurzom zafixovaným v čase stávky';
COMMENT ON TABLE wallet_transaction IS 'Pohyby na virtuálnej peňaženke používateľa (demo zostatok, nie skutočné peniaze)';

INSERT INTO app_user (name, email, password_hash, balance) VALUES
 ('Demo', 'demo@football.local', crypt('demo123', gen_salt('bf', 10)), 1000.00);

INSERT INTO wallet_transaction (user_id, type, amount_eur, balance_after)
SELECT id, 'DEPOSIT', 1000.00, 1000.00 FROM app_user WHERE email = 'demo@football.local';

DO $$
DECLARE t text;
BEGIN
    FOREACH t IN ARRAY ARRAY['team','player','match','market','outcome','transfer'] LOOP
        EXECUTE format(
            'SELECT setval(pg_get_serial_sequence(%L, ''id''), COALESCE((SELECT max(id) FROM %I), 1), (SELECT count(*) > 0 FROM %I))',
            t, t, t);
    END LOOP;
END $$;
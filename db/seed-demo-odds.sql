BEGIN;

WITH new_markets AS (
    INSERT INTO market (match_id, type, line, status)
    SELECT m.id, 'MATCH_RESULT', NULL, 'OPEN'
    FROM match m
    WHERE m.status = 'SCHEDULED'
      AND m.kickoff_at >= CURRENT_TIMESTAMP
      AND NOT EXISTS (
          SELECT 1
          FROM market existing
          WHERE existing.match_id = m.id
            AND existing.type = 'MATCH_RESULT'
      )
    RETURNING id
)
INSERT INTO outcome (market_id, code, odds)
SELECT new_markets.id, demo.code, demo.odds
FROM new_markets
CROSS JOIN (VALUES
    ('HOME', 2.10::DECIMAL(6,2)),
    ('DRAW', 3.20::DECIMAL(6,2)),
    ('AWAY', 3.50::DECIMAL(6,2))
) AS demo(code, odds);

COMMIT;

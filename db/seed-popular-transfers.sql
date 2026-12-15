BEGIN;

WITH transfer_data(
    player_external_id, player_name, from_team_name, to_team_name, transfer_date, transfer_type, fee_eur
) AS (
    VALUES
        (152770::BIGINT, 'Rasmus Højlund', 'Manchester United FC', 'SSC Napoli', DATE '2025-08-31', 'LOAN', NULL::DECIMAL(12,2)),
        (148289::BIGINT, 'Xavi Simons', 'RB Leipzig', 'Tottenham Hotspur FC', DATE '2025-08-29', 'PERMANENT', NULL::DECIMAL(12,2)),
        (7565::BIGINT, 'Noa Lang', 'PSV', 'SSC Napoli', DATE '2025-07-17', 'PERMANENT', NULL::DECIMAL(12,2)),
        (3654::BIGINT, 'Kevin De Bruyne', 'Manchester City FC', 'SSC Napoli', DATE '2025-06-12', 'FREE', NULL::DECIMAL(12,2)),
        (171977::BIGINT, 'Mathys Tel', 'FC Bayern München', 'Tottenham Hotspur FC', DATE '2025-02-03', 'LOAN', NULL::DECIMAL(12,2)),
        (126289::BIGINT, 'Billy Gilmour', 'Brighton & Hove Albion FC', 'SSC Napoli', DATE '2024-08-31', 'PERMANENT', NULL::DECIMAL(12,2)),
        (7905::BIGINT, 'Scott McTominay', 'Manchester United FC', 'SSC Napoli', DATE '2024-08-30', 'PERMANENT', NULL::DECIMAL(12,2)),
        (7571::BIGINT, 'David Neres', 'SL Benfica', 'SSC Napoli', DATE '2024-08-21', 'PERMANENT', NULL::DECIMAL(12,2)),
        (184999::BIGINT, 'Wilson Odobert', 'Burnley FC', 'Tottenham Hotspur FC', DATE '2024-08-16', 'PERMANENT', NULL::DECIMAL(12,2)),
        (7878::BIGINT, 'Dominic Solanke', 'AFC Bournemouth', 'Tottenham Hotspur FC', DATE '2024-08-10', 'PERMANENT', NULL::DECIMAL(12,2)),
        (188487::BIGINT, 'Endrick', 'Palmeiras', 'Real Madrid CF', DATE '2024-07-21', 'PERMANENT', NULL::DECIMAL(12,2)),
        (1842::BIGINT, 'Leonardo Spinazzola', 'AS Roma', 'SSC Napoli', DATE '2024-07-10', 'FREE', NULL::DECIMAL(12,2)),
        (177040::BIGINT, 'Archie Gray', 'Leeds United FC', 'Tottenham Hotspur FC', DATE '2024-07-02', 'PERMANENT', NULL::DECIMAL(12,2)),
        (193622::BIGINT, 'Lucas Bergvall', 'Djurgårdens IF', 'Tottenham Hotspur FC', DATE '2024-07-01', 'PERMANENT', NULL::DECIMAL(12,2)),
        (3374::BIGINT, 'Kylian Mbappé', 'Paris Saint-Germain FC', 'Real Madrid CF', DATE '2024-06-03', 'FREE', NULL::DECIMAL(12,2)),
        (169162::BIGINT, 'Arda Guler', 'Fenerbahçe SK', 'Real Madrid CF', DATE '2023-07-06', 'PERMANENT', NULL::DECIMAL(12,2)),
        (3992::BIGINT, 'James Maddison', 'Leicester City FC', 'Tottenham Hotspur FC', DATE '2023-06-28', 'PERMANENT', NULL::DECIMAL(12,2)),
        (125010::BIGINT, 'Jude Bellingham', 'Borussia Dortmund', 'Real Madrid CF', DATE '2023-06-14', 'PERMANENT', NULL::DECIMAL(12,2)),
        (81037::BIGINT, 'Pedro Porro', 'Sporting Clube de Portugal', 'Tottenham Hotspur FC', DATE '2023-01-31', 'PERMANENT', NULL::DECIMAL(12,2)),
        (8133::BIGINT, 'Richarlison', 'Everton FC', 'Tottenham Hotspur FC', DATE '2022-07-01', 'PERMANENT', NULL::DECIMAL(12,2)),
        (8514::BIGINT, 'Aurélien Tchouameni', 'AS Monaco FC', 'Real Madrid CF', DATE '2022-06-11', 'PERMANENT', NULL::DECIMAL(12,2)),
        (3177::BIGINT, 'Antonio Rüdiger', 'Chelsea FC', 'Real Madrid CF', DATE '2022-06-02', 'FREE', NULL::DECIMAL(12,2)),
        (1859::BIGINT, 'Dejan Kulusevski', 'Juventus FC', 'Tottenham Hotspur FC', DATE '2022-01-31', 'LOAN', NULL::DECIMAL(12,2)),
        (102343::BIGINT, 'Eduardo Camavinga', 'Stade Rennais FC 1901', 'Real Madrid CF', DATE '2021-08-31', 'PERMANENT', NULL::DECIMAL(12,2)),
        (2193::BIGINT, 'Matteo Politano', 'FC Internazionale Milano', 'SSC Napoli', DATE '2021-07-01', 'PERMANENT', NULL::DECIMAL(12,2)),
        (1324::BIGINT, 'Rodrygo', 'Santos', 'Real Madrid CF', DATE '2019-06-15', 'PERMANENT', NULL::DECIMAL(12,2)),
        (8458::BIGINT, 'Ferland Mendy', 'Olympique Lyonnais', 'Real Madrid CF', DATE '2019-06-12', 'PERMANENT', NULL::DECIMAL(12,2)),
        (7887::BIGINT, 'Brahim Diaz', 'Manchester City FC', 'Real Madrid CF', DATE '2019-01-06', 'PERMANENT', NULL::DECIMAL(12,2)),
        (3641::BIGINT, 'Thibaut Courtois', 'Chelsea FC', 'Real Madrid CF', DATE '2018-08-08', 'PERMANENT', NULL::DECIMAL(12,2)),
        (1556::BIGINT, 'Vinicius Junior', 'Flamengo', 'Real Madrid CF', DATE '2018-07-12', 'PERMANENT', NULL::DECIMAL(12,2))
), resolved AS (
    SELECT p.id AS player_id,
           (SELECT t.id FROM team t WHERE lower(btrim(t.name)) = lower(btrim(d.from_team_name)) ORDER BY t.id LIMIT 1) AS from_team_id,
           (SELECT t.id FROM team t WHERE lower(btrim(t.name)) = lower(btrim(d.to_team_name)) ORDER BY t.id LIMIT 1) AS to_team_id,
           d.from_team_name,
           d.to_team_name,
           d.transfer_date,
           d.transfer_type,
           d.fee_eur
    FROM transfer_data d
    JOIN player p ON p.external_id = d.player_external_id
)
INSERT INTO transfer (
    player_id, from_team_id, to_team_id, from_team_name, to_team_name, transfer_date, type, fee_eur
)
SELECT r.player_id, r.from_team_id, r.to_team_id, r.from_team_name, r.to_team_name,
       r.transfer_date, r.transfer_type, r.fee_eur
FROM resolved r
WHERE NOT EXISTS (
    SELECT 1
    FROM transfer existing
    WHERE existing.player_id = r.player_id
      AND existing.transfer_date = r.transfer_date
      AND existing.to_team_name = r.to_team_name
      AND existing.type = r.transfer_type
);

COMMIT;

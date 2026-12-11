BEGIN;
INSERT INTO transfer (
player_id,
    from_team_id,
    to_team_id,
    from_team_name,
    to_team_name,
    transfer_date,
    type,
    fee_eur
)
VALUES
    (1377, 86, 28, 'Paris Saint-Germain FC', 'Real Madrid CF', DATE '2024-06-03', 'FREE', NULL),
    (963, 44, 28, 'Borussia Dortmund', 'Real Madrid CF', DATE '2023-06-14', 'PERMANENT', NULL),
    (741, NULL, 28, 'Flamengo', 'Real Madrid CF', DATE '2018-07-12', 'PERMANENT', NULL),
    (647, NULL, 28, 'Santos', 'Real Madrid CF', DATE '2019-06-15', 'PERMANENT', NULL),
    (47, NULL, 28, 'Palmeiras', 'Real Madrid CF', DATE '2024-07-21', 'PERMANENT', NULL),
    (1458, 3, 28, 'Chelsea FC', 'Real Madrid CF', DATE '2018-08-08', 'PERMANENT', NULL),
    (199, 94, 28, 'AS Monaco FC', 'Real Madrid CF', DATE '2022-06-11', 'PERMANENT', NULL),
    (1614, 88, 28, 'Stade Rennais FC 1901', 'Real Madrid CF', DATE '2021-08-31', 'PERMANENT', NULL),
    (1991, 100, 28, 'Fenerbahçe SK', 'Real Madrid CF', DATE '2023-07-06', 'PERMANENT', NULL),
    (1291, 3, 28, 'Chelsea FC', 'Real Madrid CF', DATE '2022-06-02', 'FREE', NULL),
    (152, 85, 28, 'Olympique Lyonnais', 'Real Madrid CF', DATE '2019-06-12', 'PERMANENT', NULL),
    (2946, 7, 28, 'Manchester City FC', 'Real Madrid CF', DATE '2019-01-06', 'PERMANENT', NULL),
    (3079, 4, 11, 'Everton FC', 'Tottenham Hotspur FC', DATE '2022-07-01', 'PERMANENT', NULL),
    (1596, NULL, 11, 'Leicester City FC', 'Tottenham Hotspur FC', DATE '2023-06-28', 'PERMANENT', NULL),
    (2614, 97, 11, 'Sporting Clube de Portugal', 'Tottenham Hotspur FC', DATE '2023-01-31', 'PERMANENT', NULL),
    (2937, 19, 11, 'AFC Bournemouth', 'Tottenham Hotspur FC', DATE '2024-08-10', 'PERMANENT', NULL),
    (857, 67, 11, 'Juventus FC', 'Tottenham Hotspur FC', DATE '2022-01-31', 'LOAN', NULL),
    (3086, 45, 11, 'FC Bayern München', 'Tottenham Hotspur FC', DATE '2025-02-03', 'LOAN', NULL),
    (475, 58, 11, 'RB Leipzig', 'Tottenham Hotspur FC', DATE '2025-08-29', 'PERMANENT', NULL),
    (1811, NULL, 11, 'Burnley FC', 'Tottenham Hotspur FC', DATE '2024-08-16', 'PERMANENT', NULL),
    (1944, NULL, 11, 'Djurgårdens IF', 'Tottenham Hotspur FC', DATE '2024-07-01', 'PERMANENT', NULL),
    (1891, 13, 11, 'Leeds United FC', 'Tottenham Hotspur FC', DATE '2024-07-02', 'PERMANENT', NULL),
    (1462, 7, 70, 'Manchester City FC', 'SSC Napoli', DATE '2025-06-12', 'FREE', NULL),
    (2957, 8, 70, 'Manchester United FC', 'SSC Napoli', DATE '2024-08-30', 'PERMANENT', NULL),
    (1984, 8, 70, 'Manchester United FC', 'SSC Napoli', DATE '2025-08-31', 'LOAN', NULL),
    (2752, NULL, 70, 'SL Benfica', 'SSC Napoli', DATE '2024-08-21', 'PERMANENT', NULL),
    (2742, 101, 70, 'PSV', 'SSC Napoli', DATE '2025-07-17', 'PERMANENT', NULL),
    (1387, 17, 70, 'Brighton & Hove Albion FC', 'SSC Napoli', DATE '2024-08-31', 'PERMANENT', NULL),
    (851, 61, 70, 'AS Roma', 'SSC Napoli', DATE '2024-07-10', 'FREE', NULL),
    (995, 66, 70, 'FC Internazionale Milano', 'SSC Napoli', DATE '2021-07-01', 'PERMANENT', NULL);

COMMIT;
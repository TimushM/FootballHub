package sk.football.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.football.dao.PlayerDao;
import sk.football.model.Player;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class JdbcPlayerDao implements PlayerDao {

    private static final String COLUMNS = "id, external_id, team_id, display_name, first_name, last_name, "
            + "birth_date, country, position, shirt_number, height_cm, contract_start, contract_until, "
            + "matches_played, goals, assists, yellow_cards, red_cards";

    private static final String INSERT_SQL = """
            INSERT INTO player (external_id, team_id, display_name, first_name, last_name, birth_date,
                                country, position, shirt_number, height_cm, contract_start, contract_until,
                                matches_played, goals, assists, yellow_cards, red_cards)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final RowMapper<Player> PLAYER_ROW_MAPPER = (rs, rowNum) -> new Player(
            rs.getLong("id"),
            rs.getObject("external_id", Long.class),
            rs.getObject("team_id", Long.class),
            rs.getString("display_name"),
            rs.getString("first_name"),
            rs.getString("last_name"),
            rs.getObject("birth_date", java.time.LocalDate.class),
            rs.getString("country"),
            rs.getString("position"),
            rs.getObject("shirt_number", Integer.class),
            rs.getObject("height_cm", Integer.class),
            rs.getObject("contract_start", java.time.LocalDate.class),
            rs.getObject("contract_until", java.time.LocalDate.class),
            rs.getInt("matches_played"),
            rs.getInt("goals"),
            rs.getInt("assists"),
            rs.getInt("yellow_cards"),
            rs.getInt("red_cards")
    );

    private final JdbcTemplate jdbcTemplate;

    public JdbcPlayerDao(JdbcTemplate jdbcTemplate) {
        if (jdbcTemplate == null) {
            throw new IllegalArgumentException("JdbcTemplate nesmie byť null");
        }
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Player> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM player ORDER BY last_name, first_name";
        return jdbcTemplate.query(sql, PLAYER_ROW_MAPPER);
    }

    @Override
    public Optional<Player> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM player WHERE id = ?";
        return jdbcTemplate.query(sql, PLAYER_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Player> findByName(String name) {
        if (name == null || name.isBlank()) {
            return List.of();
        }
        String pattern = "%" + name.trim() + "%";
        String sql = "SELECT p.id, p.external_id, p.team_id, p.display_name, p.first_name, p.last_name, "
                + "p.birth_date, p.country, p.position, p.shirt_number, p.height_cm, p.contract_start, "
                + "p.contract_until, p.matches_played, p.goals, p.assists, p.yellow_cards, p.red_cards "
                + "FROM player p LEFT JOIN team t ON t.id = p.team_id "
                + "WHERE p.display_name ILIKE ? OR p.first_name ILIKE ? OR p.last_name ILIKE ? "
                + "OR t.name ILIKE ? OR t.short_name ILIKE ? OR t.tla ILIKE ? "
                + "ORDER BY p.last_name, p.first_name";
        return jdbcTemplate.query(sql, PLAYER_ROW_MAPPER,
                pattern, pattern, pattern, pattern, pattern, pattern);
    }

    @Override
    public List<Player> findByTeamId(long teamId) {
        String sql = "SELECT " + COLUMNS + " FROM player WHERE team_id = ? ORDER BY last_name, first_name";
        return jdbcTemplate.query(sql, PLAYER_ROW_MAPPER, teamId);
    }
    @Override
    public Player create(Player player) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS);
            bindPlayerFields(statement, player, 1);
            return statement;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException("Databáza nevrátila vygenerované ID hráča");
        }
        return withId(player, generatedId.longValue());
    }

    @Override
    public Player update(Player player) {
        if (player.id() == null) {
            throw new IllegalArgumentException("Nie je možné aktualizovať hráča bez ID");
        }

        String sql = """
                UPDATE player
                SET external_id = ?, team_id = ?, display_name = ?, first_name = ?, last_name = ?,
                    birth_date = ?, country = ?, position = ?, shirt_number = ?, height_cm = ?,
                    contract_start = ?, contract_until = ?, matches_played = ?, goals = ?, assists = ?,
                    yellow_cards = ?, red_cards = ?
                WHERE id = ?
                """;
        int updatedRows = jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql);
            bindPlayerFields(statement, player, 1);
            statement.setLong(18, player.id());
            return statement;
        });

        if (updatedRows == 0) {
            throw new NoSuchElementException("Hráč s ID " + player.id() + " sa nenašiel");
        }
        return player;
    }

    @Override
    public boolean deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM player WHERE id = ?", id) > 0;
    }

    private static void bindPlayerFields(PreparedStatement statement, Player player, int startIndex)
            throws java.sql.SQLException {
        statement.setObject(startIndex, player.externalId());
        statement.setObject(startIndex + 1, player.teamId());
        statement.setString(startIndex + 2, player.displayName());
        statement.setString(startIndex + 3, player.firstName());
        statement.setString(startIndex + 4, player.lastName());
        statement.setObject(startIndex + 5, player.birthDate());
        statement.setString(startIndex + 6, player.country());
        statement.setString(startIndex + 7, player.position());
        statement.setObject(startIndex + 8, player.shirtNumber());
        statement.setObject(startIndex + 9, player.heightCm());
        statement.setObject(startIndex + 10, player.contractStart());
        statement.setObject(startIndex + 11, player.contractUntil());
        statement.setInt(startIndex + 12, player.matchesPlayed());
        statement.setInt(startIndex + 13, player.goals());
        statement.setInt(startIndex + 14, player.assists());
        statement.setInt(startIndex + 15, player.yellowCards());
        statement.setInt(startIndex + 16, player.redCards());
    }

    private static Player withId(Player player, long id) {
        return new Player(
                id,
                player.externalId(),
                player.teamId(),
                player.displayName(),
                player.firstName(),
                player.lastName(),
                player.birthDate(),
                player.country(),
                player.position(),
                player.shirtNumber(),
                player.heightCm(),
                player.contractStart(),
                player.contractUntil(),
                player.matchesPlayed(),
                player.goals(),
                player.assists(),
                player.yellowCards(),
                player.redCards()
        );
    }
}
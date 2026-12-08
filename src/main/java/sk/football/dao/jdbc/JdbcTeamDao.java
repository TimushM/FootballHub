package sk.football.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.football.dao.TeamDao;
import sk.football.model.Team;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class JdbcTeamDao implements TeamDao {

    private static final String COLUMNS = "id, external_id, name, short_name, tla, crest_url, "
            + "type, country, stadium, founded_year";

    private static final String INSERT_SQL = """
            INSERT INTO team (external_id, name, short_name, tla, crest_url, type, country, stadium, founded_year)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final RowMapper<Team> TEAM_ROW_MAPPER = (rs, rowNum) -> new Team(
            rs.getLong("id"),
            rs.getObject("external_id", Long.class),
            rs.getString("name"),
            rs.getString("short_name"),
            rs.getString("tla"),
            rs.getString("crest_url"),
            Team.TeamType.valueOf(rs.getString("type")),
            rs.getString("country"),
            rs.getString("stadium"),
            rs.getObject("founded_year", Integer.class)
    );

    private final JdbcTemplate jdbcTemplate;

    public JdbcTeamDao(JdbcTemplate jdbcTemplate) {
        if (jdbcTemplate == null) {
            throw new IllegalArgumentException("JdbcTemplate nemôže byť null");
        }
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Team> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM team ORDER BY name";
        return jdbcTemplate.query(sql, TEAM_ROW_MAPPER);
    }

    @Override
    public Optional<Team> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM team WHERE id = ?";
        return jdbcTemplate.query(sql, TEAM_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Team> findByName(String name) {
        if (name == null || name.isBlank()) {
            return List.of();
        }
        String pattern = "%" + name.trim() + "%";
        String sql = "SELECT " + COLUMNS + " FROM team "
                + "WHERE name ILIKE ? OR short_name ILIKE ? OR tla ILIKE ? ORDER BY name";
        return jdbcTemplate.query(sql, TEAM_ROW_MAPPER, pattern, pattern, pattern);
    }

    @Override
    public Team create(Team team) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS);
            bindTeamFields(statement, team, 1);
            return statement;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException("Databáza nevrátila vygenerované ID tímu");
        }
        return withId(team, generatedId.longValue());
    }

    @Override
    public Team update(Team team) {
        if (team.id() == null) {
            throw new IllegalArgumentException("Nie je možné aktualizovať tím bez ID");
        }

        String sql = """
                UPDATE team
                SET external_id = ?, name = ?, short_name = ?, tla = ?, crest_url = ?,
                    type = ?, country = ?, stadium = ?, founded_year = ?
                WHERE id = ?
                """;
        int updatedRows = jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql);
            bindTeamFields(statement, team, 1);
            statement.setLong(10, team.id());
            return statement;
        });

        if (updatedRows == 0) {
            throw new NoSuchElementException("Tím s ID " + team.id() + " sa nenašiel");
        }
        return team;
    }

    @Override
    public boolean deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM team WHERE id = ?", id) > 0;
    }

    private static void bindTeamFields(PreparedStatement statement, Team team, int startIndex)
            throws java.sql.SQLException {
        statement.setObject(startIndex, team.externalId());
        statement.setString(startIndex + 1, team.name());
        statement.setString(startIndex + 2, team.shortName());
        statement.setString(startIndex + 3, team.tla());
        statement.setString(startIndex + 4, team.crestUrl());
        statement.setString(startIndex + 5, team.type().name());
        statement.setString(startIndex + 6, team.country());
        statement.setString(startIndex + 7, team.stadium());
        statement.setObject(startIndex + 8, team.foundedYear());
    }

    private static Team withId(Team team, long id) {
        return new Team(
                id,
                team.externalId(),
                team.name(),
                team.shortName(),
                team.tla(),
                team.crestUrl(),
                team.type(),
                team.country(),
                team.stadium(),
                team.foundedYear()
        );
    }
}

package sk.football.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import sk.football.dao.MatchDao;
import sk.football.model.Match;

import java.util.List;
import java.util.Optional;

public class JdbcMatchDao implements MatchDao {

    private static final String COLUMNS = "id, external_id, home_team_id, away_team_id, "
            + "competition, competition_code, season, kickoff_at, home_score, away_score, status";

    private static final RowMapper<Match> MATCH_ROW_MAPPER = (rs, rowNum) -> new Match(
            rs.getLong("id"),
            rs.getObject("external_id", Long.class),
            rs.getLong("home_team_id"),
            rs.getLong("away_team_id"),
            rs.getString("competition"),
            rs.getString("competition_code"),
            rs.getString("season"),
            rs.getTimestamp("kickoff_at").toLocalDateTime(),
            rs.getObject("home_score", Integer.class),
            rs.getObject("away_score", Integer.class),
            Match.MatchStatus.valueOf(rs.getString("status"))
    );

    private final JdbcTemplate jdbcTemplate;

    public JdbcMatchDao(JdbcTemplate jdbcTemplate) {
        if (jdbcTemplate == null) {
            throw new IllegalArgumentException("JdbcTemplate nesmie byť null");
        }
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Match> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM match ORDER BY kickoff_at DESC";
        return jdbcTemplate.query(sql, MATCH_ROW_MAPPER);
    }

    @Override
    public Optional<Match> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM match WHERE id = ?";
        return jdbcTemplate.query(sql, MATCH_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Match> findByCompetition(String competition) {
        if (competition == null || competition.isBlank()) {
            return List.of();
        }
        String sql = "SELECT " + COLUMNS + " FROM match "
                + "WHERE competition ILIKE ? OR competition_code ILIKE ? ORDER BY kickoff_at DESC";
        String pattern = "%" + competition.trim() + "%";
        return jdbcTemplate.query(sql, MATCH_ROW_MAPPER, pattern, pattern);
    }

    @Override
    public List<Match> findUpcoming() {
        String sql = "SELECT " + COLUMNS + " FROM match "
                + "WHERE kickoff_at >= CURRENT_TIMESTAMP AND status = 'SCHEDULED' ORDER BY kickoff_at";
        return jdbcTemplate.query(sql, MATCH_ROW_MAPPER);
    }
}

package sk.football.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.football.dao.OutcomeDao;
import sk.football.model.Outcome;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class JdbcOutcomeDao implements OutcomeDao {

    private static final String COLUMNS = "id, market_id, code, odds, result";

    private static final RowMapper<Outcome> OUTCOME_ROW_MAPPER = (rs, rowNum) -> new Outcome(
            rs.getLong("id"),
            rs.getLong("market_id"),
            rs.getString("code"),
            rs.getBigDecimal("odds"),
            Outcome.OutcomeResult.valueOf(rs.getString("result"))
    );

    private final JdbcTemplate jdbcTemplate;

    public JdbcOutcomeDao(JdbcTemplate jdbcTemplate) {
        if (jdbcTemplate == null) {
            throw new IllegalArgumentException("JdbcTemplate nesmie byť null");
        }
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Outcome> findAll() {
        return jdbcTemplate.query("SELECT " + COLUMNS + " FROM outcome ORDER BY market_id, code",
                OUTCOME_ROW_MAPPER);
    }

    @Override
    public Optional<Outcome> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM outcome WHERE id = ?";
        return jdbcTemplate.query(sql, OUTCOME_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Outcome> findByMarketId(long marketId) {
        String sql = "SELECT " + COLUMNS + " FROM outcome WHERE market_id = ? ORDER BY code";
        return jdbcTemplate.query(sql, OUTCOME_ROW_MAPPER, marketId);
    }

    @Override
    public Outcome create(Outcome outcome) {
        String sql = "INSERT INTO outcome (market_id, code, odds, result) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, outcome.marketId());
            statement.setString(2, outcome.code());
            statement.setBigDecimal(3, outcome.odds());
            statement.setString(4, outcome.result().name());
            return statement;
        }, keyHolder);
        return findCreated(keyHolder.getKey());
    }

    @Override
    public Outcome update(Outcome outcome) {
        if (outcome.id() == null) {
            throw new IllegalArgumentException("Nie je možné aktualizovať výsledok bez ID");
        }
        String sql = "UPDATE outcome SET market_id = ?, code = ?, odds = ?, result = ? WHERE id = ?";
        int updatedRows = jdbcTemplate.update(sql,
                outcome.marketId(), outcome.code(), outcome.odds(), outcome.result().name(), outcome.id());
        if (updatedRows == 0) {
            throw new NoSuchElementException("Výsledok s ID " + outcome.id() + " sa nenašiel");
        }
        return findById(outcome.id()).orElseThrow();
    }

    @Override
    public boolean deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM outcome WHERE id = ?", id) > 0;
    }

    private Outcome findCreated(Number id) {
        if (id == null) {
            throw new IllegalStateException("Databáza nevrátila vygenerované ID výsledku");
        }
        return findById(id.longValue()).orElseThrow(
                () -> new IllegalStateException("Vytvorený výsledok sa nenašiel")
        );
    }
}
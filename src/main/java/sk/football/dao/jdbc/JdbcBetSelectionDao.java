package sk.football.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.football.dao.BetSelectionDao;
import sk.football.model.BetSelection;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class JdbcBetSelectionDao implements BetSelectionDao {

    private static final String COLUMNS = "id, bet_id, outcome_id, odds_at_placement, result";

    private static final RowMapper<BetSelection> SELECTION_ROW_MAPPER = (rs, rowNum) -> new BetSelection(
            rs.getLong("id"),
            rs.getLong("bet_id"),
            rs.getLong("outcome_id"),
            rs.getBigDecimal("odds_at_placement"),
            BetSelection.SelectionResult.valueOf(rs.getString("result"))
    );

    private final JdbcTemplate jdbcTemplate;

    public JdbcBetSelectionDao(JdbcTemplate jdbcTemplate) {
        if (jdbcTemplate == null) {
            throw new IllegalArgumentException("JdbcTemplate nesmie byť null");
        }
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<BetSelection> findAll() {
        return jdbcTemplate.query("SELECT " + COLUMNS + " FROM bet_selection ORDER BY bet_id, id",
                SELECTION_ROW_MAPPER);
    }

    @Override
    public Optional<BetSelection> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM bet_selection WHERE id = ?";
        return jdbcTemplate.query(sql, SELECTION_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<BetSelection> findByBetId(long betId) {
        String sql = "SELECT " + COLUMNS + " FROM bet_selection WHERE bet_id = ? ORDER BY id";
        return jdbcTemplate.query(sql, SELECTION_ROW_MAPPER, betId);
    }

    @Override
    public BetSelection create(BetSelection selection) {
        String sql = "INSERT INTO bet_selection (bet_id, outcome_id, odds_at_placement, result) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, selection.betId());
            statement.setLong(2, selection.outcomeId());
            statement.setBigDecimal(3, selection.oddsAtPlacement());
            statement.setString(4, selection.result().name());
            return statement;
        }, keyHolder);
        return findCreated(keyHolder.getKey());
    }

    @Override
    public BetSelection update(BetSelection selection) {
        if (selection.id() == null) {
            throw new IllegalArgumentException("Nie je možné aktualizovať výber bez ID");
        }
        String sql = "UPDATE bet_selection SET bet_id = ?, outcome_id = ?, odds_at_placement = ?, result = ? "
                + "WHERE id = ?";
        int updatedRows = jdbcTemplate.update(sql, selection.betId(), selection.outcomeId(),
                selection.oddsAtPlacement(), selection.result().name(), selection.id());
        if (updatedRows == 0) {
            throw new NoSuchElementException("Výber s ID " + selection.id() + " sa nenašiel");
        }
        return findById(selection.id()).orElseThrow();
    }

    @Override
    public boolean deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM bet_selection WHERE id = ?", id) > 0;
    }

    private BetSelection findCreated(Number id) {
        if (id == null) {
            throw new IllegalStateException("Databáza nevrátila vygenerované ID výberu");
        }
        return findById(id.longValue()).orElseThrow(
                () -> new IllegalStateException("Vytvorený výber sa nenašiel")
        );
    }
}

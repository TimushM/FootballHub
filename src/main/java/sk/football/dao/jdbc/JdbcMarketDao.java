package sk.football.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.football.dao.MarketDao;
import sk.football.model.Market;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class JdbcMarketDao implements MarketDao {

    private static final String COLUMNS = "id, match_id, type, line, status, created_at";

    private static final RowMapper<Market> MARKET_ROW_MAPPER = (rs, rowNum) -> new Market(
            rs.getLong("id"),
            rs.getLong("match_id"),
            Market.MarketType.valueOf(rs.getString("type")),
            rs.getBigDecimal("line"),
            Market.MarketStatus.valueOf(rs.getString("status")),
            rs.getTimestamp("created_at").toLocalDateTime()
    );

    private final JdbcTemplate jdbcTemplate;

    public JdbcMarketDao(JdbcTemplate jdbcTemplate) {
        if (jdbcTemplate == null) {
            throw new IllegalArgumentException("JdbcTemplate nesmie byť null");
        }
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Market> findAll() {
        return jdbcTemplate.query("SELECT " + COLUMNS + " FROM market ORDER BY match_id, type", MARKET_ROW_MAPPER);
    }

    @Override
    public Optional<Market> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM market WHERE id = ?";
        return jdbcTemplate.query(sql, MARKET_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Market> findByMatchId(long matchId) {
        String sql = "SELECT " + COLUMNS + " FROM market WHERE match_id = ? ORDER BY type";
        return jdbcTemplate.query(sql, MARKET_ROW_MAPPER, matchId);
    }

    @Override
    public Market create(Market market) {
        String sql = "INSERT INTO market (match_id, type, line, status) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, market.matchId());
            statement.setString(2, market.type().name());
            statement.setBigDecimal(3, market.line());
            statement.setString(4, market.status().name());
            return statement;
        }, keyHolder);
        return findCreated(keyHolder.getKey(), "trhu");
    }

    @Override
    public Market update(Market market) {
        if (market.id() == null) {
            throw new IllegalArgumentException("Nie je možné aktualizovať trh bez ID");
        }
        String sql = "UPDATE market SET match_id = ?, type = ?, line = ?, status = ? WHERE id = ?";
        int updatedRows = jdbcTemplate.update(sql,
                market.matchId(), market.type().name(), market.line(), market.status().name(), market.id());
        if (updatedRows == 0) {
            throw new NoSuchElementException("Trh s ID " + market.id() + " sa nenašiel");
        }
        return findById(market.id()).orElseThrow();
    }

    @Override
    public boolean deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM market WHERE id = ?", id) > 0;
    }

    private Market findCreated(Number id, String entityName) {
        if (id == null) {
            throw new IllegalStateException("Databáza nevrátila vygenerované ID " + entityName);
        }
        return findById(id.longValue()).orElseThrow(
                () -> new IllegalStateException("Vytvorený záznam " + entityName + " sa nenašiel")
        );
    }
}
package sk.football.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.football.dao.BetDao;
import sk.football.model.Bet;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class JdbcBetDao implements BetDao {

    private static final String COLUMNS = "id, user_id, type, stake_eur, total_odds, potential_payout_eur, "
            + "status, placed_at, settled_at";

    private static final RowMapper<Bet> BET_ROW_MAPPER = (rs, rowNum) -> {
        Timestamp settledAt = rs.getTimestamp("settled_at");
        return new Bet(
                rs.getLong("id"),
                rs.getLong("user_id"),
                Bet.BetType.valueOf(rs.getString("type")),
                rs.getBigDecimal("stake_eur"),
                rs.getBigDecimal("total_odds"),
                rs.getBigDecimal("potential_payout_eur"),
                Bet.BetStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("placed_at").toLocalDateTime(),
                settledAt == null ? null : settledAt.toLocalDateTime()
        );
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcBetDao(JdbcTemplate jdbcTemplate) {
        if (jdbcTemplate == null) {
            throw new IllegalArgumentException("JdbcTemplate nesmie byť null");
        }
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Bet> findAll() {
        return jdbcTemplate.query("SELECT " + COLUMNS + " FROM bet ORDER BY placed_at DESC", BET_ROW_MAPPER);
    }

    @Override
    public Optional<Bet> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM bet WHERE id = ?";
        return jdbcTemplate.query(sql, BET_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Bet> findByUserId(long userId) {
        String sql = "SELECT " + COLUMNS + " FROM bet WHERE user_id = ? ORDER BY placed_at DESC";
        return jdbcTemplate.query(sql, BET_ROW_MAPPER, userId);
    }

    @Override
    public Bet create(Bet bet) {
        String sql = "INSERT INTO bet (user_id, type, stake_eur, total_odds, potential_payout_eur, status, "
                + "placed_at, settled_at) VALUES (?, ?, ?, ?, ?, ?, COALESCE(?, now()), ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, bet.userId());
            statement.setString(2, bet.type().name());
            statement.setBigDecimal(3, bet.stakeEur());
            statement.setBigDecimal(4, bet.totalOdds());
            statement.setBigDecimal(5, bet.potentialPayoutEur());
            statement.setString(6, bet.status().name());
            statement.setObject(7, bet.placedAt());
            statement.setObject(8, bet.settledAt());
            return statement;
        }, keyHolder);
        return findCreated(keyHolder.getKey());
    }

    @Override
    public Bet update(Bet bet) {
        if (bet.id() == null) {
            throw new IllegalArgumentException("Nie je možné aktualizovať tiket bez ID");
        }
        String sql = "UPDATE bet SET user_id = ?, type = ?, stake_eur = ?, total_odds = ?, "
                + "potential_payout_eur = ?, status = ?, placed_at = ?, settled_at = ? WHERE id = ?";
        int updatedRows = jdbcTemplate.update(sql,
                bet.userId(), bet.type().name(), bet.stakeEur(), bet.totalOdds(), bet.potentialPayoutEur(),
                bet.status().name(), bet.placedAt(), bet.settledAt(), bet.id());
        if (updatedRows == 0) {
            throw new NoSuchElementException("Tiket s ID " + bet.id() + " sa nenašiel");
        }
        return findById(bet.id()).orElseThrow();
    }

    @Override
    public boolean deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM bet WHERE id = ?", id) > 0;
    }

    private Bet findCreated(Number id) {
        if (id == null) {
            throw new IllegalStateException("Databáza nevrátila vygenerované ID tiketu");
        }
        return findById(id.longValue()).orElseThrow(
                () -> new IllegalStateException("Vytvorený tiket sa nenašiel")
        );
    }
}

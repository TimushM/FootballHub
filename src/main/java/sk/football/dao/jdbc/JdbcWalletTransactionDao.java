package sk.football.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.football.dao.WalletTransactionDao;
import sk.football.model.WalletTransaction;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class JdbcWalletTransactionDao implements WalletTransactionDao {

    private static final String COLUMNS = "id, user_id, bet_id, type, amount_eur, balance_after, created_at";

    private static final RowMapper<WalletTransaction> TRANSACTION_ROW_MAPPER = (rs, rowNum) -> {
        Timestamp createdAt = rs.getTimestamp("created_at");
        return new WalletTransaction(
                rs.getLong("id"),
                rs.getLong("user_id"),
                rs.getObject("bet_id", Long.class),
                WalletTransaction.TransactionType.valueOf(rs.getString("type")),
                rs.getBigDecimal("amount_eur"),
                rs.getBigDecimal("balance_after"),
                createdAt == null ? null : createdAt.toLocalDateTime()
        );
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcWalletTransactionDao(JdbcTemplate jdbcTemplate) {
        if (jdbcTemplate == null) {
            throw new IllegalArgumentException("JdbcTemplate nesmie byť null");
        }
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<WalletTransaction> findAll() {
        return jdbcTemplate.query("SELECT " + COLUMNS + " FROM wallet_transaction ORDER BY created_at DESC",
                TRANSACTION_ROW_MAPPER);
    }

    @Override
    public Optional<WalletTransaction> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM wallet_transaction WHERE id = ?";
        return jdbcTemplate.query(sql, TRANSACTION_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<WalletTransaction> findByUserId(long userId) {
        String sql = "SELECT " + COLUMNS + " FROM wallet_transaction WHERE user_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, TRANSACTION_ROW_MAPPER, userId);
    }

    @Override
    public List<WalletTransaction> findByBetId(long betId) {
        String sql = "SELECT " + COLUMNS + " FROM wallet_transaction WHERE bet_id = ? ORDER BY created_at";
        return jdbcTemplate.query(sql, TRANSACTION_ROW_MAPPER, betId);
    }

    @Override
    public WalletTransaction create(WalletTransaction transaction) {
        String sql = "INSERT INTO wallet_transaction (user_id, bet_id, type, amount_eur, balance_after) "
                + "VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, transaction.userId());
            statement.setObject(2, transaction.betId());
            statement.setString(3, transaction.type().name());
            statement.setBigDecimal(4, transaction.amountEur());
            statement.setBigDecimal(5, transaction.balanceAfter());
            return statement;
        }, keyHolder);
        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException("Databáza nevrátila vygenerované ID transakcie");
        }
        return findById(generatedId.longValue()).orElseThrow(
                () -> new IllegalStateException("Vytvorená transakcia sa nenašla")
        );
    }
}

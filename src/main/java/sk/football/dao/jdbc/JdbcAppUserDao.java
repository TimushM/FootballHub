package sk.football.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.football.dao.AppUserDao;
import sk.football.model.AppUser;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class JdbcAppUserDao implements AppUserDao {

    private static final String COLUMNS = "id, name, email, password_hash, balance";

    private static final RowMapper<AppUser> USER_ROW_MAPPER = (rs, rowNum) -> new AppUser(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("password_hash"),
            rs.getBigDecimal("balance")
    );

    private final JdbcTemplate jdbcTemplate;

    public JdbcAppUserDao(JdbcTemplate jdbcTemplate) {
        if (jdbcTemplate == null) {
            throw new IllegalArgumentException("JdbcTemplate nesmie byť null");
        }
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<AppUser> findAll() {
        return jdbcTemplate.query("SELECT " + COLUMNS + " FROM app_user ORDER BY name", USER_ROW_MAPPER);
    }

    @Override
    public Optional<AppUser> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM app_user WHERE id = ?";
        return jdbcTemplate.query(sql, USER_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<AppUser> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT " + COLUMNS + " FROM app_user WHERE LOWER(email) = LOWER(?)";
        return jdbcTemplate.query(sql, USER_ROW_MAPPER, email.trim()).stream().findFirst();
    }

    @Override
    public AppUser create(AppUser user) {
        String sql = "INSERT INTO app_user (name, email, password_hash, balance) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, new String[]{"id"});
            statement.setString(1, user.name());
            statement.setString(2, user.email());
            statement.setString(3, user.passwordHash());
            statement.setBigDecimal(4, user.balance());
            return statement;
        }, keyHolder);
        return findCreated(JdbcGeneratedId.from(keyHolder));
    }

    @Override
    public AppUser update(AppUser user) {
        if (user.id() == null) {
            throw new IllegalArgumentException("Nie je možné aktualizovať používateľa bez ID");
        }
        String sql = "UPDATE app_user SET name = ?, email = ?, password_hash = ?, balance = ? WHERE id = ?";
        int updatedRows = jdbcTemplate.update(sql,
                user.name(), user.email(), user.passwordHash(), user.balance(), user.id());
        if (updatedRows == 0) {
            throw new NoSuchElementException("Používateľ s ID " + user.id() + " sa nenašiel");
        }
        return findById(user.id()).orElseThrow();
    }

    @Override
    public boolean updateBalance(long id, BigDecimal balance) {
        if (balance == null || balance.signum() < 0) {
            throw new IllegalArgumentException("Zostatok nemôže byť prázdny ani záporný");
        }
        return jdbcTemplate.update("UPDATE app_user SET balance = ? WHERE id = ?", balance, id) > 0;
    }

    @Override
    public boolean debitBalance(long id, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Suma na odpočítanie musí byť kladná");
        }
        String sql = "UPDATE app_user SET balance = balance - ? WHERE id = ? AND balance >= ?";
        return jdbcTemplate.update(sql, amount, id, amount) > 0;
    }

    @Override
    public boolean creditBalance(long id, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Suma na pripísanie musí byť kladná");
        }
        return jdbcTemplate.update("UPDATE app_user SET balance = balance + ? WHERE id = ?", amount, id) > 0;
    }

    @Override
    public boolean deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM app_user WHERE id = ?", id) > 0;
    }

    private AppUser findCreated(Number id) {
        if (id == null) {
            throw new IllegalStateException("Databáza nevrátila vygenerované ID používateľa");
        }
        return findById(id.longValue()).orElseThrow(
                () -> new IllegalStateException("Vytvorený používateľ sa nenašiel")
        );
    }
}

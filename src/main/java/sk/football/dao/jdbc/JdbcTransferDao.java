package sk.football.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.football.dao.TransferDao;
import sk.football.model.Transfer;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class JdbcTransferDao implements TransferDao {

    private static final String COLUMNS = "id, external_id, player_id, from_team_id, to_team_id, "
            + "from_team_name, to_team_name, transfer_date, type, fee_eur, source, fetched_at";

    private static final String INSERT_SQL = """
            INSERT INTO transfer (external_id, player_id, from_team_id, to_team_id, from_team_name,
                                  to_team_name, transfer_date, type, fee_eur, source)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final RowMapper<Transfer> TRANSFER_ROW_MAPPER = (rs, rowNum) -> new Transfer(
            rs.getLong("id"),
            rs.getString("external_id"),
            rs.getLong("player_id"),
            rs.getObject("from_team_id", Long.class),
            rs.getObject("to_team_id", Long.class),
            rs.getString("from_team_name"),
            rs.getString("to_team_name"),
            rs.getObject("transfer_date", java.time.LocalDate.class),
            Transfer.TransferType.valueOf(rs.getString("type")),
            rs.getBigDecimal("fee_eur"),
            rs.getString("source"),
            rs.getTimestamp("fetched_at").toLocalDateTime()
    );

    private final JdbcTemplate jdbcTemplate;

    public JdbcTransferDao(JdbcTemplate jdbcTemplate) {
        if (jdbcTemplate == null) {
            throw new IllegalArgumentException("JdbcTemplate nesmie byť null");
        }
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Transfer> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM transfer ORDER BY transfer_date DESC, id DESC";
        return jdbcTemplate.query(sql, TRANSFER_ROW_MAPPER);
    }

    @Override
    public Optional<Transfer> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM transfer WHERE id = ?";
        return jdbcTemplate.query(sql, TRANSFER_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Transfer> findByPlayerId(long playerId) {
        String sql = "SELECT " + COLUMNS + " FROM transfer WHERE player_id = ? "
                + "ORDER BY transfer_date DESC, id DESC";
        return jdbcTemplate.query(sql, TRANSFER_ROW_MAPPER, playerId);
    }

    @Override
    public List<Transfer> findByTeamId(long teamId) {
        String sql = "SELECT " + COLUMNS + " FROM transfer "
                + "WHERE from_team_id = ? OR to_team_id = ? ORDER BY transfer_date DESC, id DESC";
        return jdbcTemplate.query(sql, TRANSFER_ROW_MAPPER, teamId, teamId);
    }

    @Override
    public Transfer create(Transfer transfer) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS);
            bindTransferFields(statement, transfer, 1);
            return statement;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException("Databáza nevrátila vygenerované ID prestupu");
        }
        return withId(transfer, generatedId.longValue());
    }

    @Override
    public Transfer update(Transfer transfer) {
        if (transfer.id() == null) {
            throw new IllegalArgumentException("Nie je možné aktualizovať prestup bez ID");
        }

        String sql = """
                UPDATE transfer
                SET external_id = ?, player_id = ?, from_team_id = ?, to_team_id = ?, from_team_name = ?,
                    to_team_name = ?, transfer_date = ?, type = ?, fee_eur = ?, source = ?
                WHERE id = ?
                """;
        int updatedRows = jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql);
            bindTransferFields(statement, transfer, 1);
            statement.setLong(11, transfer.id());
            return statement;
        });

        if (updatedRows == 0) {
            throw new NoSuchElementException("Prestup s ID " + transfer.id() + " sa nenašiel");
        }
        return transfer;
    }

    @Override
    public boolean deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM transfer WHERE id = ?", id) > 0;
    }

    private static void bindTransferFields(PreparedStatement statement, Transfer transfer, int startIndex)
            throws java.sql.SQLException {
        statement.setString(startIndex, transfer.externalId());
        statement.setLong(startIndex + 1, transfer.playerId());
        statement.setObject(startIndex + 2, transfer.fromTeamId());
        statement.setObject(startIndex + 3, transfer.toTeamId());
        statement.setString(startIndex + 4, transfer.fromTeamName());
        statement.setString(startIndex + 5, transfer.toTeamName());
        statement.setObject(startIndex + 6, transfer.transferDate());
        statement.setString(startIndex + 7, transfer.type().name());
        statement.setBigDecimal(startIndex + 8, transfer.feeEur());
        statement.setString(startIndex + 9, transfer.source());
    }

    private static Transfer withId(Transfer transfer, long id) {
        return new Transfer(
                id,
                transfer.externalId(),
                transfer.playerId(),
                transfer.fromTeamId(),
                transfer.toTeamId(),
                transfer.fromTeamName(),
                transfer.toTeamName(),
                transfer.transferDate(),
                transfer.type(),
                transfer.feeEur(),
                transfer.source(),
                transfer.fetchedAt()
        );
    }
}
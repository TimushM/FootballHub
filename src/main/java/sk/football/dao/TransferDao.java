package sk.football.dao;

import sk.football.model.Transfer;

import java.util.List;
import java.util.Optional;

public interface TransferDao {

    List<Transfer> findAll();

    Optional<Transfer> findById(long id);

    List<Transfer> findByPlayerId(long playerId);

    List<Transfer> findByTeamId(long teamId);

    Transfer create(Transfer transfer);

    Transfer update(Transfer transfer);

    boolean deleteById(long id);
}

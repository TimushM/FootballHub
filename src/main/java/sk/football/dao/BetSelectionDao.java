package sk.football.dao;

import sk.football.model.BetSelection;

import java.util.List;
import java.util.Optional;

public interface BetSelectionDao {

    List<BetSelection> findAll();

    Optional<BetSelection> findById(long id);

    List<BetSelection> findByBetId(long betId);

    BetSelection create(BetSelection selection);

    BetSelection update(BetSelection selection);

    boolean deleteById(long id);
}

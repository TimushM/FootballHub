package sk.football.dao;

import sk.football.model.Outcome;

import java.util.List;
import java.util.Optional;

public interface OutcomeDao {

    List<Outcome> findAll();

    Optional<Outcome> findById(long id);

    List<Outcome> findByMarketId(long marketId);

    Outcome create(Outcome outcome);

    Outcome update(Outcome outcome);

    boolean deleteById(long id);
}

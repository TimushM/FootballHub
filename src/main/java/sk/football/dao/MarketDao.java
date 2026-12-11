package sk.football.dao;

import sk.football.model.Market;

import java.util.List;
import java.util.Optional;

public interface MarketDao {

    List<Market> findAll();

    Optional<Market> findById(long id);

    List<Market> findByMatchId(long matchId);

    Market create(Market market);

    Market update(Market market);

    boolean deleteById(long id);
}
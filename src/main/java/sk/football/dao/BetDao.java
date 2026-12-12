package sk.football.dao;

import sk.football.model.Bet;

import java.util.List;
import java.util.Optional;

public interface BetDao {

    List<Bet> findAll();

    Optional<Bet> findById(long id);

    List<Bet> findByUserId(long userId);

    Bet create(Bet bet);

    Bet update(Bet bet);

    boolean deleteById(long id);
}

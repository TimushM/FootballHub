package sk.football.dao;

import sk.football.model.Player;

import java.util.List;
import java.util.Optional;

public interface PlayerDao {

    List<Player> findAll();

    Optional<Player> findById(long id);

    List<Player> findByName(String name);

    List<Player> findByTeamId(long teamId);

    Player create(Player player);

    Player update(Player player);

    boolean deleteById(long id);
}

package sk.football.dao;

import sk.football.model.Team;

import java.util.List;
import java.util.Optional;

public interface TeamDao {

    List<Team> findAll();

    Optional<Team> findById(long id);

    List<Team> findByName(String name);

    Team create(Team team);

    Team update(Team team);

    boolean deleteById(long id);
}
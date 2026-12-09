package sk.football.dao;

import sk.football.model.Match;

import java.util.List;
import java.util.Optional;

public interface MatchDao {

    List<Match> findAll();

    Optional<Match> findById(long id);

    List<Match> findByCompetition(String competition);

    List<Match> findUpcoming();
}
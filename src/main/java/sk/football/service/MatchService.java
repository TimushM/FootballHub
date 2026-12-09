package sk.football.service;

import sk.football.dao.MatchDao;
import sk.football.factory.Factory;
import sk.football.model.Match;

import java.util.List;
import java.util.Optional;

public class MatchService {

    private final MatchDao matchDao;

    public MatchService() {
        this(Factory.INSTANCE.getMatchDao());
    }

    public MatchService(MatchDao matchDao) {
        if (matchDao == null) {
            throw new IllegalArgumentException("MatchDao nesmie byť null");
        }
        this.matchDao = matchDao;
    }

    public List<Match> findAll() {
        return matchDao.findAll();
    }

    public Optional<Match> findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID zápasu musí byť kladné číslo");
        }
        return matchDao.findById(id);
    }

    public List<Match> findByCompetition(String competition) {
        if (competition == null || competition.isBlank()) {
            return List.of();
        }
        return matchDao.findByCompetition(competition.trim());
    }

    public List<Match> findUpcoming() {
        return matchDao.findUpcoming();
    }
}
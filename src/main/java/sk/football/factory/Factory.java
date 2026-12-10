package sk.football.factory;

import sk.football.dao.MatchDao;
import sk.football.dao.PlayerDao;
import sk.football.dao.TeamDao;
import sk.football.dao.jdbc.JdbcMatchDao;
import sk.football.dao.jdbc.JdbcPlayerDao;
import sk.football.dao.jdbc.JdbcTeamDao;
import sk.football.util.Db;

public enum Factory {
    INSTANCE;

    private TeamDao teamDao;
    private MatchDao matchDao;
    private PlayerDao playerDao;

    public synchronized MatchDao getMatchDao() {
        if (matchDao == null) {
            matchDao = new JdbcMatchDao(Db.jdbcTemplate());
        }
        return matchDao;
    }

    public synchronized PlayerDao getPlayerDao() {
        if (playerDao == null) {
            playerDao = new JdbcPlayerDao(Db.jdbcTemplate());
        }
        return playerDao;
    }

    public synchronized TeamDao getTeamDao() {
        if (teamDao == null) {
            teamDao = new JdbcTeamDao(Db.jdbcTemplate());
        }
        return teamDao;
    }
}
package sk.football.factory;

import sk.football.dao.TeamDao;
import sk.football.dao.jdbc.JdbcTeamDao;
import sk.football.util.Db;

public enum Factory {
    INSTANCE;

    private TeamDao teamDao;

    public synchronized TeamDao getTeamDao() {
        if (teamDao == null) {
            teamDao = new JdbcTeamDao(Db.jdbcTemplate());
        }
        return teamDao;
    }
}
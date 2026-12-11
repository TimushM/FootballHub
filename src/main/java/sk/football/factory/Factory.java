package sk.football.factory;

import sk.football.dao.MatchDao;
import sk.football.dao.MarketDao;
import sk.football.dao.OutcomeDao;
import sk.football.dao.PlayerDao;
import sk.football.dao.TeamDao;
import sk.football.dao.TransferDao;
import sk.football.dao.jdbc.JdbcMatchDao;
import sk.football.dao.jdbc.JdbcMarketDao;
import sk.football.dao.jdbc.JdbcOutcomeDao;
import sk.football.dao.jdbc.JdbcPlayerDao;
import sk.football.dao.jdbc.JdbcTeamDao;
import sk.football.dao.jdbc.JdbcTransferDao;
import sk.football.util.Db;

public enum Factory {
    INSTANCE;

    private TeamDao teamDao;
    private MatchDao matchDao;
    private MarketDao marketDao;
    private OutcomeDao outcomeDao;
    private PlayerDao playerDao;
    private TransferDao transferDao;

    public synchronized MatchDao getMatchDao() {
        if (matchDao == null) {
            matchDao = new JdbcMatchDao(Db.jdbcTemplate());
        }
        return matchDao;
    }

    public synchronized MarketDao getMarketDao() {
        if (marketDao == null) {
            marketDao = new JdbcMarketDao(Db.jdbcTemplate());
        }
        return marketDao;
    }

    public synchronized OutcomeDao getOutcomeDao() {
        if (outcomeDao == null) {
            outcomeDao = new JdbcOutcomeDao(Db.jdbcTemplate());
        }
        return outcomeDao;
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

    public synchronized TransferDao getTransferDao() {
        if (transferDao == null) {
            transferDao = new JdbcTransferDao(Db.jdbcTemplate());
        }
        return transferDao;
    }
}
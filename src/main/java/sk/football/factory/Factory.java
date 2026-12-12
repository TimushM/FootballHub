package sk.football.factory;

import sk.football.dao.MatchDao;
import sk.football.dao.MarketDao;
import sk.football.dao.OutcomeDao;
import sk.football.dao.AppUserDao;
import sk.football.dao.BetDao;
import sk.football.dao.BetSelectionDao;
import sk.football.dao.PlayerDao;
import sk.football.dao.TeamDao;
import sk.football.dao.TransferDao;
import sk.football.dao.WalletTransactionDao;
import sk.football.dao.jdbc.JdbcMatchDao;
import sk.football.dao.jdbc.JdbcMarketDao;
import sk.football.dao.jdbc.JdbcOutcomeDao;
import sk.football.dao.jdbc.JdbcAppUserDao;
import sk.football.dao.jdbc.JdbcBetDao;
import sk.football.dao.jdbc.JdbcBetSelectionDao;
import sk.football.dao.jdbc.JdbcPlayerDao;
import sk.football.dao.jdbc.JdbcTeamDao;
import sk.football.dao.jdbc.JdbcTransferDao;
import sk.football.dao.jdbc.JdbcWalletTransactionDao;
import sk.football.util.Db;

public enum Factory {
    INSTANCE;

    private TeamDao teamDao;
    private MatchDao matchDao;
    private AppUserDao appUserDao;
    private BetDao betDao;
    private BetSelectionDao betSelectionDao;
    private MarketDao marketDao;
    private OutcomeDao outcomeDao;
    private PlayerDao playerDao;
    private TransferDao transferDao;
    private WalletTransactionDao walletTransactionDao;

    public synchronized MatchDao getMatchDao() {
        if (matchDao == null) {
            matchDao = new JdbcMatchDao(Db.jdbcTemplate());
        }
        return matchDao;
    }

    public synchronized AppUserDao getAppUserDao() {
        if (appUserDao == null) {
            appUserDao = new JdbcAppUserDao(Db.jdbcTemplate());
        }
        return appUserDao;
    }

    public synchronized BetDao getBetDao() {
        if (betDao == null) {
            betDao = new JdbcBetDao(Db.jdbcTemplate());
        }
        return betDao;
    }

    public synchronized BetSelectionDao getBetSelectionDao() {
        if (betSelectionDao == null) {
            betSelectionDao = new JdbcBetSelectionDao(Db.jdbcTemplate());
        }
        return betSelectionDao;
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

    public synchronized WalletTransactionDao getWalletTransactionDao() {
        if (walletTransactionDao == null) {
            walletTransactionDao = new JdbcWalletTransactionDao(Db.jdbcTemplate());
        }
        return walletTransactionDao;
    }
}

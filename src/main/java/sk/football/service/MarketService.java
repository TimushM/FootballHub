package sk.football.service;

import sk.football.dao.MarketDao;
import sk.football.factory.Factory;
import sk.football.model.Market;

import java.util.List;
import java.util.Optional;

public class MarketService {

    private final MarketDao marketDao;

    public MarketService() {
        this(Factory.INSTANCE.getMarketDao());
    }

    public MarketService(MarketDao marketDao) {
        if (marketDao == null) {
            throw new IllegalArgumentException("MarketDao nesmie byť null");
        }
        this.marketDao = marketDao;
    }

    public List<Market> findAll() {
        return marketDao.findAll();
    }

    public Optional<Market> findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID trhu musí byť kladné číslo");
        }
        return marketDao.findById(id);
    }

    public List<Market> findByMatchId(long matchId) {
        if (matchId <= 0) {
            throw new IllegalArgumentException("ID zápasu musí byť kladné číslo");
        }
        return marketDao.findByMatchId(matchId);
    }

    public Market create(Market market) {
        if (market == null) {
            throw new IllegalArgumentException("Trh nesmie byť null");
        }
        return marketDao.create(market);
    }

    public Market update(Market market) {
        if (market == null) {
            throw new IllegalArgumentException("Trh nesmie byť null");
        }
        if (market.id() == null || market.id() <= 0) {
            throw new IllegalArgumentException("Trh musí mať platné ID");
        }
        return marketDao.update(market);
    }

    public boolean deleteById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID trhu musí byť kladné číslo");
        }
        return marketDao.deleteById(id);
    }
}

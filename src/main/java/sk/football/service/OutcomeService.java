package sk.football.service;

import sk.football.dao.OutcomeDao;
import sk.football.factory.Factory;
import sk.football.model.Outcome;

import java.util.List;
import java.util.Optional;

public class OutcomeService {

    private final OutcomeDao outcomeDao;

    public OutcomeService() {
        this(Factory.INSTANCE.getOutcomeDao());
    }

    public OutcomeService(OutcomeDao outcomeDao) {
        if (outcomeDao == null) {
            throw new IllegalArgumentException("OutcomeDao nesmie byť null");
        }
        this.outcomeDao = outcomeDao;
    }

    public List<Outcome> findAll() {
        return outcomeDao.findAll();
    }

    public Optional<Outcome> findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID výsledku musí byť kladné číslo");
        }
        return outcomeDao.findById(id);
    }

    public List<Outcome> findByMarketId(long marketId) {
        if (marketId <= 0) {
            throw new IllegalArgumentException("ID trhu musí byť kladné číslo");
        }
        return outcomeDao.findByMarketId(marketId);
    }

    public Outcome create(Outcome outcome) {
        if (outcome == null) {
            throw new IllegalArgumentException("Výsledok nesmie byť null");
        }
        return outcomeDao.create(outcome);
    }

    public Outcome update(Outcome outcome) {
        if (outcome == null) {
            throw new IllegalArgumentException("Výsledok nesmie byť null");
        }
        if (outcome.id() == null || outcome.id() <= 0) {
            throw new IllegalArgumentException("Výsledok musí mať platné ID");
        }
        return outcomeDao.update(outcome);
    }

    public boolean deleteById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID výsledku musí byť kladné číslo");
        }
        return outcomeDao.deleteById(id);
    }
}

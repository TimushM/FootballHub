package sk.football.service;

import sk.football.dao.TransferDao;
import sk.football.factory.Factory;
import sk.football.model.Transfer;

import java.util.List;
import java.util.Optional;

public class TransferService {

    private final TransferDao transferDao;

    public TransferService() {
        this(Factory.INSTANCE.getTransferDao());
    }

    public TransferService(TransferDao transferDao) {
        if (transferDao == null) {
            throw new IllegalArgumentException("TransferDao nesmie byť null");
        }
        this.transferDao = transferDao;
    }

    public List<Transfer> findAll() {
        return transferDao.findAll();
    }

    public Optional<Transfer> findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID prestupu musí byť kladné číslo");
        }
        return transferDao.findById(id);
    }

    public List<Transfer> findByPlayerId(long playerId) {
        if (playerId <= 0) {
            throw new IllegalArgumentException("ID hráča musí byť kladné číslo");
        }
        return transferDao.findByPlayerId(playerId);
    }

    public List<Transfer> findByTeamId(long teamId) {
        if (teamId <= 0) {
            throw new IllegalArgumentException("ID tímu musí byť kladné číslo");
        }
        return transferDao.findByTeamId(teamId);
    }

    public Transfer create(Transfer transfer) {
        if (transfer == null) {
            throw new IllegalArgumentException("Prestup nesmie byť null");
        }
        return transferDao.create(transfer);
    }

    public Transfer update(Transfer transfer) {
        if (transfer == null) {
            throw new IllegalArgumentException("Prestup nesmie byť null");
        }
        if (transfer.id() == null || transfer.id() <= 0) {
            throw new IllegalArgumentException("Prestup musí mať platné ID");
        }
        return transferDao.update(transfer);
    }

    public boolean deleteById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID prestupu musí byť kladné číslo");
        }
        return transferDao.deleteById(id);
    }
}
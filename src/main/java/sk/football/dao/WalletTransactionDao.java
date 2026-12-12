package sk.football.dao;

import sk.football.model.WalletTransaction;

import java.util.List;
import java.util.Optional;

public interface WalletTransactionDao {

    List<WalletTransaction> findAll();

    Optional<WalletTransaction> findById(long id);

    List<WalletTransaction> findByUserId(long userId);

    List<WalletTransaction> findByBetId(long betId);

    WalletTransaction create(WalletTransaction transaction);
}

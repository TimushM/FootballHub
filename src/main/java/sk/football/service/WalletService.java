package sk.football.service;

import org.springframework.transaction.support.TransactionTemplate;
import sk.football.dao.AppUserDao;
import sk.football.dao.WalletTransactionDao;
import sk.football.factory.Factory;
import sk.football.model.AppUser;
import sk.football.model.WalletTransaction;
import sk.football.util.Db;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.NoSuchElementException;

public class WalletService {

    private final AppUserDao appUserDao;
    private final WalletTransactionDao walletTransactionDao;
    private final TransactionTemplate transactionTemplate;

    public WalletService() {
        this(
                Factory.INSTANCE.getAppUserDao(),
                Factory.INSTANCE.getWalletTransactionDao(),
                Db.transactionTemplate()
        );
    }

    public WalletService(
            AppUserDao appUserDao,
            WalletTransactionDao walletTransactionDao,
            TransactionTemplate transactionTemplate
    ) {
        if (appUserDao == null || walletTransactionDao == null || transactionTemplate == null) {
            throw new IllegalArgumentException("Závislosti služby peňaženky nesmú byť null");
        }
        this.appUserDao = appUserDao;
        this.walletTransactionDao = walletTransactionDao;
        this.transactionTemplate = transactionTemplate;
    }

    public WalletTransaction depositDemoCredit(long userId, BigDecimal amountEur) {
        if (userId <= 0) {
            throw new IllegalArgumentException("ID používateľa musí byť kladné číslo");
        }
        if (amountEur == null || amountEur.signum() <= 0) {
            throw new IllegalArgumentException("Suma na dobitie musí byť kladná");
        }
        BigDecimal amount = amountEur.setScale(2, RoundingMode.HALF_UP);
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Suma na dobitie musí byť aspoň 0,01 €");
        }
        WalletTransaction transaction = transactionTemplate.execute(status -> {
            appUserDao.findById(userId)
                    .orElseThrow(() -> new NoSuchElementException("Používateľ sa nenašiel"));
            if (!appUserDao.creditBalance(userId, amount)) {
                throw new NoSuchElementException("Používateľ sa nenašiel");
            }
            AppUser user = appUserDao.findById(userId)
                    .orElseThrow(() -> new NoSuchElementException("Používateľ sa nenašiel"));
            return walletTransactionDao.create(new WalletTransaction(
                    null,
                    userId,
                    null,
                    WalletTransaction.TransactionType.DEPOSIT,
                    amount,
                    user.balance(),
                    null
            ));
        });
        if (transaction == null) {
            throw new IllegalStateException("Dobitie sa nepodarilo zaznamenať");
        }
        return transaction;
    }
}

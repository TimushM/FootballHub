package sk.football.service;

import org.springframework.transaction.support.TransactionTemplate;
import sk.football.dao.AppUserDao;
import sk.football.dao.BetDao;
import sk.football.dao.BetSelectionDao;
import sk.football.dao.MatchDao;
import sk.football.dao.MarketDao;
import sk.football.dao.OutcomeDao;
import sk.football.dao.WalletTransactionDao;
import sk.football.factory.Factory;
import sk.football.model.AppUser;
import sk.football.model.Bet;
import sk.football.model.BetSelection;
import sk.football.model.Match;
import sk.football.model.Market;
import sk.football.model.Outcome;
import sk.football.model.WalletTransaction;
import sk.football.util.Db;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

public class BettingService {

    private final AppUserDao appUserDao;
    private final BetDao betDao;
    private final BetSelectionDao betSelectionDao;
    private final MatchDao matchDao;
    private final MarketDao marketDao;
    private final OutcomeDao outcomeDao;
    private final WalletTransactionDao walletTransactionDao;
    private final TransactionTemplate transactionTemplate;

    public BettingService() {
        this(
                Factory.INSTANCE.getAppUserDao(),
                Factory.INSTANCE.getBetDao(),
                Factory.INSTANCE.getBetSelectionDao(),
                Factory.INSTANCE.getMatchDao(),
                Factory.INSTANCE.getMarketDao(),
                Factory.INSTANCE.getOutcomeDao(),
                Factory.INSTANCE.getWalletTransactionDao(),
                Db.transactionTemplate()
        );
    }

    public BettingService(
            AppUserDao appUserDao,
            BetDao betDao,
            BetSelectionDao betSelectionDao,
            MatchDao matchDao,
            MarketDao marketDao,
            OutcomeDao outcomeDao,
            WalletTransactionDao walletTransactionDao,
            TransactionTemplate transactionTemplate
    ) {
        if (appUserDao == null || betDao == null || betSelectionDao == null || matchDao == null ||
                 marketDao == null || outcomeDao == null || walletTransactionDao == null
                || transactionTemplate == null) {
            throw new IllegalArgumentException("Závislosti stávkovej služby nesmú byť null");
        }
        this.appUserDao = appUserDao;
        this.betDao = betDao;
        this.betSelectionDao = betSelectionDao;
        this.matchDao = matchDao;
        this.marketDao = marketDao;
        this.outcomeDao = outcomeDao;
        this.walletTransactionDao = walletTransactionDao;
        this.transactionTemplate = transactionTemplate;
    }

    public Bet placeBet(long userId, List<Long> outcomeIds, BigDecimal stakeEur) {
        if (userId <= 0) {
            throw new IllegalArgumentException("ID používateľa musí byť kladné číslo");
        }
        if (outcomeIds == null || outcomeIds.isEmpty()) {
            throw new IllegalArgumentException("Vyberte aspoň jednu možnosť stávky");
        }
        if (outcomeIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new IllegalArgumentException("ID možnosti stávky musí byť kladné číslo");
        }
        Set<Long> uniqueOutcomeIds = new HashSet<>(outcomeIds);
        if (uniqueOutcomeIds.size() != outcomeIds.size()) {
            throw new IllegalArgumentException("Rovnakú možnosť nemožno vybrať viackrát");
        }
        if (stakeEur == null || stakeEur.signum() <= 0) {
            throw new IllegalArgumentException("Vklad musí byť kladné číslo");
        }
        BigDecimal stake = stakeEur.setScale(2, RoundingMode.HALF_UP);

        Bet bet = transactionTemplate.execute(status -> {
            AppUser user = appUserDao.findById(userId)
                    .orElseThrow(() -> new NoSuchElementException("Používateľ sa nenašiel"));


List<Outcome> outcomes = outcomeIds.stream()
                    .map(id -> outcomeDao.findById(id)
                            .orElseThrow(() -> new NoSuchElementException("Možnosť stávky sa nenašla")))
                    .toList();

            BigDecimal totalOdds = BigDecimal.ONE;
            Set<Long> selectedMarketIds = new HashSet<>();
            for (Outcome outcome : outcomes) {
                Market market = marketDao.findById(outcome.marketId())
                        .orElseThrow(() -> new NoSuchElementException("Trh stávky sa nenašiel"));
                if (!selectedMarketIds.add(market.id())) {
                    throw new IllegalArgumentException("Z jedného trhu možno vybrať iba jednu možnosť");
                }
                Match match = matchDao.findById(market.matchId())
                        .orElseThrow(() -> new NoSuchElementException("Zápas sa nenašiel"));
                if (market.status() != Market.MarketStatus.OPEN) {
                    throw new IllegalStateException("Trh stávky už nie je otvorený");
                }
                if (outcome.result() != Outcome.OutcomeResult.PENDING) {
                    throw new IllegalStateException("Výsledok stávky už bol uzavretý");
                }
                if (match.status() != Match.MatchStatus.SCHEDULED
                        || !match.kickoffAt().isAfter(LocalDateTime.now())) {
                    throw new IllegalStateException("Na tento zápas už nemožno podať stávku");
                }
                totalOdds = totalOdds.multiply(outcome.odds());
            }
            totalOdds = totalOdds.setScale(2, RoundingMode.HALF_UP);
            BigDecimal potentialPayout = stake.multiply(totalOdds).setScale(2, RoundingMode.HALF_UP);

            if (user.balance().compareTo(stake) < 0 || !appUserDao.debitBalance(userId, stake)) {
                throw new IllegalStateException("Na účte nie je dostatok prostriedkov");
            }
            BigDecimal balanceAfter = appUserDao.findById(userId)
                    .orElseThrow(() -> new NoSuchElementException("Používateľ sa nenašiel"))
                    .balance();

            Bet createdBet = betDao.create(new Bet(
                    null,
                    userId,
                    outcomes.size() == 1 ? Bet.BetType.SINGLE : Bet.BetType.EXPRESS,
                    stake,
                    totalOdds,
                    potentialPayout,
                    Bet.BetStatus.PENDING,
                    null,
                    null
            ));

            for (Outcome outcome : outcomes) {
                betSelectionDao.create(new BetSelection(
                        null,
                        createdBet.id(),
                        outcome.id(),
                        outcome.odds(),
                        BetSelection.SelectionResult.PENDING
                ));
            }

            walletTransactionDao.create(new WalletTransaction(
                    null,
                    userId,
                    createdBet.id(),
                    WalletTransaction.TransactionType.BET_STAKE,
                    stake.negate(),
                    balanceAfter,
                    null
            ));
            return createdBet;
        });

        if (bet == null) {
            throw new IllegalStateException("Tiket sa nepodarilo vytvoriť");
        }
        return bet;
    }
}
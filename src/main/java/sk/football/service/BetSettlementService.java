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
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

public class BetSettlementService {

    private final AppUserDao appUserDao;
    private final BetDao betDao;
    private final BetSelectionDao betSelectionDao;
    private final MatchDao matchDao;
    private final MarketDao marketDao;
    private final OutcomeDao outcomeDao;
    private final WalletTransactionDao walletTransactionDao;
    private final TransactionTemplate transactionTemplate;

    public BetSettlementService() {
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

    public BetSettlementService(
            AppUserDao appUserDao,
            BetDao betDao,
            BetSelectionDao betSelectionDao,
            MatchDao matchDao,
            MarketDao marketDao,
            OutcomeDao outcomeDao,
            WalletTransactionDao walletTransactionDao,
            TransactionTemplate transactionTemplate
    ) {
        if (appUserDao == null || betDao == null || betSelectionDao == null || matchDao == null
                || marketDao == null || outcomeDao == null || walletTransactionDao == null
                || transactionTemplate == null) {
            throw new IllegalArgumentException("Závislosti služby výpočtu stávok nesmú byť null");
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

    public int settleFinishedMatches() {
        Integer settledCount = transactionTemplate.execute(status -> {
            for (Match match : matchDao.findAll()) {
                if (match.status() != Match.MatchStatus.FINISHED
                        || match.homeScore() == null || match.awayScore() == null) {
                    continue;
                }
                settleMarkets(match);
            }
            return settleReadyBets();
        });
        if (settledCount == null) {
            throw new IllegalStateException("Stávky sa nepodarilo vyhodnotiť");
        }
        return settledCount;
    }

    private void settleMarkets(Match match) {
        for (Market market : marketDao.findByMatchId(match.id())) {
            if (market.status() == Market.MarketStatus.SETTLED) {
                continue;
            }
            for (Outcome outcome : outcomeDao.findByMarketId(market.id())) {
                if (outcome.result() == Outcome.OutcomeResult.PENDING) {
                    outcomeDao.update(new Outcome(
                            outcome.id(), outcome.marketId(), outcome.code(), outcome.odds(),
                            resultFor(match, market, outcome)
                    ));
                }
            }
            marketDao.update(new Market(
                    market.id(), market.matchId(), market.type(), market.line(),
                    Market.MarketStatus.SETTLED, market.createdAt()
            ));
        }
    }

    private Outcome.OutcomeResult resultFor(Match match, Market market, Outcome outcome) {
        String code = outcome.code().toUpperCase(Locale.ROOT);
        if (market.type() == Market.MarketType.MATCH_RESULT) {
            int comparison = Integer.compare(match.homeScore(), match.awayScore());
            return switch (code) {
                case "HOME", "1" -> comparison > 0 ? Outcome.OutcomeResult.WON : Outcome.OutcomeResult.LOST;
                case "DRAW", "X" -> comparison == 0 ? Outcome.OutcomeResult.WON : Outcome.OutcomeResult.LOST;
                case "AWAY", "2" -> comparison < 0 ? Outcome.OutcomeResult.WON : Outcome.OutcomeResult.LOST;
                default -> throw new IllegalStateException("Neznámy kód výsledku: " + outcome.code());
            };
        }
        if (market.line() == null) {
            return Outcome.OutcomeResult.VOID;
        }
        int comparison = BigDecimal.valueOf((long) match.homeScore() + match.awayScore())
                .compareTo(market.line());
        return switch (code) {
            case "OVER" -> comparison > 0 ? Outcome.OutcomeResult.WON
                    : comparison == 0 ? Outcome.OutcomeResult.VOID : Outcome.OutcomeResult.LOST;
            case "UNDER" -> comparison < 0 ? Outcome.OutcomeResult.WON
                    : comparison == 0 ? Outcome.OutcomeResult.VOID : Outcome.OutcomeResult.LOST;
            default -> throw new IllegalStateException("Neznámy kód výsledku: " + outcome.code());
        };
    }

    private int settleReadyBets() {
        int settledCount = 0;
        for (Bet bet : betDao.findAll()) {
            if (bet.status() != Bet.BetStatus.PENDING) {
                continue;
            }
            List<BetSelection> selections = betSelectionDao.findByBetId(bet.id());
            if (selections.isEmpty()) {
                continue;
            }
            List<Outcome> outcomes = selections.stream()
                    .map(selection -> outcomeDao.findById(selection.outcomeId())
                            .orElseThrow(() -> new NoSuchElementException("Výsledok stávky sa nenašiel")))
                    .toList();
            if (outcomes.stream().anyMatch(outcome -> outcome.result() == Outcome.OutcomeResult.PENDING)) {
                continue;
            }

            for (int i = 0; i < selections.size(); i++) {
                BetSelection selection = selections.get(i);
                BetSelection.SelectionResult result = switch (outcomes.get(i).result()) {
                    case WON -> BetSelection.SelectionResult.WON;
                    case LOST -> BetSelection.SelectionResult.LOST;
                    case VOID -> BetSelection.SelectionResult.VOID;
                    case PENDING -> BetSelection.SelectionResult.PENDING;
                };
                betSelectionDao.update(new BetSelection(
                        selection.id(), selection.betId(), selection.outcomeId(), selection.oddsAtPlacement(), result
                ));
            }

            boolean lost = outcomes.stream().anyMatch(outcome -> outcome.result() == Outcome.OutcomeResult.LOST);
            boolean hasWin = outcomes.stream().anyMatch(outcome -> outcome.result() == Outcome.OutcomeResult.WON);
            Bet.BetStatus newStatus = lost ? Bet.BetStatus.LOST
                    : hasWin ? Bet.BetStatus.WON : Bet.BetStatus.VOID;
            BigDecimal credit = BigDecimal.ZERO;
            WalletTransaction.TransactionType transactionType = null;
            if (newStatus == Bet.BetStatus.WON) {
                BigDecimal winningOdds = selections.stream()
                        .filter(selection -> outcomes.stream().anyMatch(outcome ->
                                outcome.id().equals(selection.outcomeId())
                                        && outcome.result() == Outcome.OutcomeResult.WON))
                        .map(BetSelection::oddsAtPlacement)
                        .reduce(BigDecimal.ONE, BigDecimal::multiply);
                credit = bet.stakeEur().multiply(winningOdds).setScale(2, RoundingMode.HALF_UP);
                transactionType = WalletTransaction.TransactionType.BET_WIN;
            } else if (newStatus == Bet.BetStatus.VOID) {
                credit = bet.stakeEur();
                transactionType = WalletTransaction.TransactionType.BET_REFUND;
            }

            betDao.update(new Bet(
                    bet.id(), bet.userId(), bet.type(), bet.stakeEur(), bet.totalOdds(),
                    bet.potentialPayoutEur(), newStatus, bet.placedAt(), LocalDateTime.now()
            ));
            if (credit.signum() > 0) {
                if (!appUserDao.creditBalance(bet.userId(), credit)) {
                    throw new NoSuchElementException("Používateľ tiketu sa nenašiel");
                }
                AppUser user = appUserDao.findById(bet.userId()).orElseThrow(
                        () -> new NoSuchElementException("Používateľ tiketu sa nenašiel")
                );
                walletTransactionDao.create(new WalletTransaction(
                        null, bet.userId(), bet.id(), transactionType, credit, user.balance(), null
                ));
            }
            settledCount++;
        }
        return settledCount;
    }
}

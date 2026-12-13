package sk.football.ui.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.control.SelectionMode;
import javafx.stage.Stage;
import sk.football.dao.AppUserDao;
import sk.football.dao.BetDao;
import sk.football.dao.WalletTransactionDao;
import sk.football.factory.Factory;
import sk.football.model.AppUser;
import sk.football.model.Bet;
import sk.football.model.Match;
import sk.football.model.Market;
import sk.football.model.Outcome;
import sk.football.model.Team;
import sk.football.model.WalletTransaction;
import sk.football.service.AuthService;
import sk.football.service.BettingService;
import sk.football.service.BetSettlementService;
import sk.football.service.MatchService;
import sk.football.service.MarketService;
import sk.football.service.OutcomeService;
import sk.football.service.TeamService;
import sk.football.service.WalletService;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class BettingController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label userLabel;

    @FXML
    private Label balanceLabel;

    @FXML
    private TableView<BettingOption> optionTable;

    @FXML
    private TableColumn<BettingOption, String> dateColumn;

    @FXML
    private TableColumn<BettingOption, String> matchColumn;

    @FXML
    private TableColumn<BettingOption, String> marketColumn;

    @FXML
    private TableColumn<BettingOption, String> selectionColumn;

    @FXML
    private TableColumn<BettingOption, String> oddsColumn;

    @FXML
    private TableView<BetRow> betTable;

    @FXML
    private TableColumn<BetRow, String> betDateColumn;

    @FXML
    private TableColumn<BetRow, String> betTypeColumn;

    @FXML
    private TableColumn<BetRow, String> betStakeColumn;

    @FXML
    private TableColumn<BetRow, String> betOddsColumn;

    @FXML
    private TableColumn<BetRow, String> betPayoutColumn;

    @FXML
    private TableColumn<BetRow, String> betStatusColumn;

    @FXML
    private TableView<TransactionRow> transactionTable;

    @FXML
    private TableColumn<TransactionRow, String> transactionDateColumn;

    @FXML
    private TableColumn<TransactionRow, String> transactionTypeColumn;

    @FXML
    private TableColumn<TransactionRow, String> transactionAmountColumn;

    @FXML
    private TableColumn<TransactionRow, String> transactionBalanceColumn;

    @FXML
    private TextField stakeField;

    @FXML
    private Label payoutLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private TabPane bettingTabs;

    @FXML
    private Tab accountHistoryTab;

    @FXML
    private Button settleButton;

    @FXML
    private TextField depositField;

    @FXML
    private Button depositButton;

    private final AuthService authService = new AuthService();
    private final BettingService bettingService = new BettingService();
    private final BetSettlementService betSettlementService = new BetSettlementService();
    private final WalletService walletService = new WalletService();
    private final AppUserDao appUserDao = Factory.INSTANCE.getAppUserDao();
    private final BetDao betDao = Factory.INSTANCE.getBetDao();
    private final WalletTransactionDao walletTransactionDao = Factory.INSTANCE.getWalletTransactionDao();
    private final MatchService matchService = new MatchService();
    private final MarketService marketService = new MarketService();
    private final OutcomeService outcomeService = new OutcomeService();
    private final TeamService teamService = new TeamService();
    private AppUser currentUser;
    @FXML
    private void initialize() {
        dateColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().date()));
        matchColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().match()));
        marketColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().market()));
        selectionColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().selection()));
        oddsColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().odds().toPlainString()));
        betDateColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().date()));
        betTypeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().type()));
        betStakeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().stake()));
        betOddsColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().odds()));
        betPayoutColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().payout()));
        betStatusColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().status()));
        transactionDateColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().date()));
        transactionTypeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().type()));
        transactionAmountColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().amount()));
        transactionBalanceColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().balance()));
        optionTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        stakeField.textProperty().addListener((observable, oldValue, newValue) -> updatePayoutPreview());
        optionTable.getSelectionModel().getSelectedItems().addListener(
                (javafx.collections.ListChangeListener<BettingOption>) change -> updatePayoutPreview()
        );
        loadOptions();
        setBettingEnabled(false);
        settleButton.setDisable(true);
        depositField.setDisable(true);
        depositButton.setDisable(true);
        updatePayoutPreview();
    }

    @FXML
    private void login() {
        try {
            currentUser = authService.authenticate(emailField.getText(), passwordField.getText());
            userLabel.setText("Prihlásený používateľ: " + currentUser.name());
            passwordField.clear();
            updateBalance();
            loadAccountHistory();
            setBettingEnabled(true);
            settleButton.setDisable(false);
            depositField.setDisable(false);
            depositButton.setDisable(false);
            statusLabel.setText("Môžete vybrať možnosti a podať stávku.");
        } catch (RuntimeException e) {
            statusLabel.setText(e.getMessage() == null ? "Prihlásenie sa nepodarilo." : e.getMessage());
        }
    }

    @FXML
    private void logout() {
        currentUser = null;
        userLabel.setText("Nie ste prihlásený.");
        balanceLabel.setText("Zostatok: —");
        betTable.getItems().clear();
        transactionTable.getItems().clear();
        passwordField.clear();
        stakeField.clear();
        depositField.clear();
        optionTable.getSelectionModel().clearSelection();
        setBettingEnabled(false);
        settleButton.setDisable(true);
        depositField.setDisable(true);
        depositButton.setDisable(true);
        statusLabel.setText("Odhlásili ste sa.");
        updatePayoutPreview();
    }

    @FXML
    private void placeBet() {
        if (currentUser == null) {
            statusLabel.setText("Najprv sa prihláste.");
            return;
        }
        List<BettingOption> selectedOptions = List.copyOf(optionTable.getSelectionModel().getSelectedItems());
        if (selectedOptions.isEmpty()) {
            statusLabel.setText("Vyberte aspoň jednu možnosť stávky.");
            return;
        }
        BigDecimal stake;
        try {
            stake = parseStake();
        } catch (IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
            return;
        }

        try {
            var bet = bettingService.placeBet(
                    currentUser.id(),
                    selectedOptions.stream().map(BettingOption::outcomeId).toList(),
                    stake
            );
            updateBalance();
            loadAccountHistory();
            optionTable.getSelectionModel().clearSelection();
            stakeField.clear();
            statusLabel.setText("Stávka č. " + bet.id() + " bola úspešne podaná.");
            updatePayoutPreview();
        } catch (RuntimeException e) {
            statusLabel.setText(e.getMessage() == null ? "Stávku sa nepodarilo podať." : e.getMessage());
        }
    }

    @FXML
    private void showOdds() {
        openScreen("/sk/football/ui/Odds.fxml", "FootballHub — kurzy");
    }

    @FXML
    private void showAccountHistory() {
        bettingTabs.getSelectionModel().select(accountHistoryTab);
        if (currentUser == null) {
            statusLabel.setText("Prihláste sa, aby ste zobrazili históriu účtu.");
        } else {
            loadAccountHistory();
            statusLabel.setText("Zobrazuje sa história vášho účtu.");
        }
    }

    @FXML
    private void settleFinishedMatches() {
        if (currentUser == null) {
            statusLabel.setText("Prihláste sa, aby ste vyhodnotili ukončené zápasy.");
            return;
        }
        try {
            int settled = betSettlementService.settleFinishedMatches();
            updateBalance();
            loadAccountHistory();
            loadOptions();
            statusLabel.setText(settled == 0
                    ? "Nenašli sa nové stávky na vyhodnotenie."
                    : "Vyhodnotili sa tikety: " + settled + ".");
        } catch (RuntimeException e) {
            statusLabel.setText(e.getMessage() == null
                    ? "Stávky sa nepodarilo vyhodnotiť."
                    : e.getMessage());
        }
    }

    @FXML
    private void depositDemoCredit() {
        if (currentUser == null) {
            statusLabel.setText("Prihláste sa, aby ste si dobili demo kredit.");
            return;
        }
        BigDecimal amount;
        try {
            amount = parseAmount(depositField.getText());
        } catch (IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
            return;
        }
        try {
            walletService.depositDemoCredit(currentUser.id(), amount);
            updateBalance();
            loadAccountHistory();
            depositField.clear();
            statusLabel.setText("Demo kredit bol doplnený o " + amount.toPlainString() + " €.");
        } catch (RuntimeException e) {
            statusLabel.setText(e.getMessage() == null ? "Demo kredit sa nepodarilo doplniť." : e.getMessage());
        }
    }

    private void loadOptions() {
        try {
            Map<Long, String> teamNames = teamService.findAll().stream()
                    .collect(Collectors.toMap(Team::id, Team::name, (first, second) -> first));
            Map<Long, Match> matches = matchService.findAll().stream()
                    .collect(Collectors.toMap(Match::id, match -> match, (first, second) -> first));
            Map<Long, Market> markets = marketService.findAll().stream()
                    .collect(Collectors.toMap(Market::id, market -> market, (first, second) -> first));

            List<BettingOption> options = new ArrayList<>();
            for (Outcome outcome : outcomeService.findAll()) {
                Market market = markets.get(outcome.marketId());
                if (market == null || market.status() != Market.MarketStatus.OPEN
                        || outcome.result() != Outcome.OutcomeResult.PENDING) {
                    continue;
                }
                Match match = matches.get(market.matchId());
                if (match == null || match.status() != Match.MatchStatus.SCHEDULED
                        || !match.kickoffAt().isAfter(LocalDateTime.now())) {
                    continue;
                }
                options.add(new BettingOption(
                        outcome.id(),
                        match.kickoffAt().format(DATE_FORMAT),
                        teamName(teamNames, match.homeTeamId()) + " — " + teamName(teamNames, match.awayTeamId()),
                        marketName(market),
                        selectionName(outcome.code()),
                        outcome.odds()
                ));
            }
            optionTable.getItems().setAll(options);
            if (options.isEmpty()) {
                statusLabel.setText("Nie sú dostupné žiadne otvorené možnosti stávok.");
            } else {
                statusLabel.setText("Vyberte jednu alebo viac možností stávky.");
            }
        } catch (RuntimeException e) {
            optionTable.getItems().clear();
            statusLabel.setText("Možnosti stávok sa nepodarilo načítať.");
        }
    }

    private void updateBalance() {
        currentUser = appUserDao.findById(currentUser.id()).orElse(currentUser);
        balanceLabel.setText("Zostatok: " + currentUser.balance().toPlainString() + " €");
    }

    private void loadAccountHistory() {
        if (currentUser == null) {
            return;
        }
        betTable.getItems().setAll(betDao.findByUserId(currentUser.id()).stream()
                .map(bet -> new BetRow(
                        bet.placedAt() == null ? "—" : bet.placedAt().format(DATE_FORMAT),
                        bet.type() == Bet.BetType.SINGLE ? "Jednoduchá" : "Kombinovaná",
                        bet.stakeEur().toPlainString() + " €",
                        bet.totalOdds().stripTrailingZeros().toPlainString(),
                        bet.potentialPayoutEur().toPlainString() + " €",
                        betStatusName(bet.status())
                ))
                .toList());
        transactionTable.getItems().setAll(walletTransactionDao.findByUserId(currentUser.id()).stream()
                .map(transaction -> new TransactionRow(
                        transaction.createdAt() == null ? "—" : transaction.createdAt().format(DATE_FORMAT),
                        transactionTypeName(transaction.type()),
                        transaction.amountEur().toPlainString() + " €",
                        transaction.balanceAfter().toPlainString() + " €"
                ))
                .toList());
    }

    private String betStatusName(Bet.BetStatus status) {
        return switch (status) {
            case PENDING -> "Čaká sa";
            case WON -> "Výherná";
            case LOST -> "Prehraná";
            case VOID -> "Zrušená";
        };
    }

    private String transactionTypeName(WalletTransaction.TransactionType type) {
        return switch (type) {
            case DEPOSIT -> "Vklad na účet";
            case BET_STAKE -> "Stávka";
            case BET_WIN -> "Výhra";
            case BET_REFUND -> "Vrátenie vkladu";
        };
    }

    private void updatePayoutPreview() {
        List<BettingOption> selectedOptions = optionTable.getSelectionModel().getSelectedItems();
        if (selectedOptions.isEmpty()) {
            payoutLabel.setText("Možná výhra: —");
            return;
        }
        try {
            BigDecimal stake = parseStake();
            BigDecimal totalOdds = selectedOptions.stream()
                    .map(BettingOption::odds)
                    .reduce(BigDecimal.ONE, BigDecimal::multiply);
            BigDecimal payout = stake.multiply(totalOdds).setScale(2, RoundingMode.HALF_UP);
            payoutLabel.setText("Možná výhra: " + payout.toPlainString() + " €");
        } catch (IllegalArgumentException e) {
            payoutLabel.setText("Možná výhra: —");
        }
    }

    private BigDecimal parseStake() {
        return parseAmount(stakeField.getText());
    }

    private BigDecimal parseAmount(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Zadajte sumu.");
        }
        try {
            BigDecimal stake = new BigDecimal(value.trim().replace(',', '.'));
            if (stake.signum() <= 0) {
                throw new IllegalArgumentException("Suma musí byť kladné číslo.");
            }
            BigDecimal rounded = stake.setScale(2, RoundingMode.HALF_UP);
            if (rounded.signum() <= 0) {
                throw new IllegalArgumentException("Suma musí byť aspoň 0,01 €.");
            }
            return rounded;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Zadajte platnú sumu, napríklad 10,00.");
        }
    }

    private void setBettingEnabled(boolean enabled) {
        optionTable.setDisable(!enabled);
        stakeField.setDisable(!enabled);
    }

    private String teamName(Map<Long, String> teamNames, long teamId) {
        return teamNames.getOrDefault(teamId, "Tím #" + teamId);
    }

    private String marketName(Market market) {
        return switch (market.type()) {
            case MATCH_RESULT -> "Výsledok zápasu";
            case TOTAL_GOALS -> market.line() == null
                    ? "Počet gólov"
                    : "Počet gólov (" + market.line().toPlainString() + ")";
        };
    }

    private String selectionName(String code) {
        return switch (code.toUpperCase(Locale.ROOT)) {
            case "1", "HOME" -> "Domáci tím";
            case "X", "DRAW" -> "Remíza";
            case "2", "AWAY" -> "Hostia";
            case "OVER" -> "Viac gólov";
            case "UNDER" -> "Menej gólov";
            default -> code;
        };
    }

    private void openScreen(String resource, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(resource));
            Stage stage = (Stage) optionTable.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
        } catch (IOException | RuntimeException e) {
            statusLabel.setText("Obrazovku sa nepodarilo otvoriť.");
        }
    }

    private record BettingOption(
            Long outcomeId,
            String date,
            String match,
            String market,
            String selection,
            BigDecimal odds
    ) {
    }

    private record BetRow(String date, String type, String stake, String odds, String payout, String status) {
    }

    private record TransactionRow(String date, String type, String amount, String balance) {
    }
}

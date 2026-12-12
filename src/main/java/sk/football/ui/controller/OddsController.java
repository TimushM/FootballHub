package sk.football.ui.controller;
 
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sk.football.model.Match;
import sk.football.model.Market;
import sk.football.model.Outcome;
import sk.football.model.Team;
import sk.football.service.MatchService;
import sk.football.service.MarketService;
import sk.football.service.OutcomeService;
import sk.football.service.TeamService;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
 
public class OddsController {
 
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
 
    @FXML
    private TextField searchField;
 
    @FXML
    private TableView<OddsRow> oddsTable;
 
    @FXML
    private TableColumn<OddsRow, String> dateColumn;
 
    @FXML
    private TableColumn<OddsRow, String> matchColumn;
 
    @FXML
    private TableColumn<OddsRow, String> competitionColumn;
 
    @FXML
    private TableColumn<OddsRow, String> marketColumn;
 
    @FXML
    private TableColumn<OddsRow, String> selectionColumn;
 
    @FXML
    private TableColumn<OddsRow, String> oddsColumn;
 
    @FXML
    private TableColumn<OddsRow, String> resultColumn;
 
    @FXML
    private Label statusLabel;
    private final MatchService matchService = new MatchService();
    private final MarketService marketService = new MarketService();
    private final OutcomeService outcomeService = new OutcomeService();
    private final TeamService teamService = new TeamService();

    private List<OddsRow> allRows = List.of();
 
    @FXML
    private void initialize() {

        dateColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().date()));
        matchColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().match()));
        competitionColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().competition()));
        marketColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().market()));
        selectionColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().selection()));
        oddsColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().odds()));
        resultColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().result()));
        loadOdds();
    }
 
    @FXML

    private void searchOdds() {
        String query = searchField.getText();
        if (query == null || query.isBlank()) {
            showRows(allRows);
            return;
        }

        String normalizedQuery = query.trim().toLowerCase(Locale.ROOT);
        showRows(allRows.stream()
                .filter(row -> row.searchableText().contains(normalizedQuery))
                .toList());

    }
 
    @FXML
    private void showAllOdds() {
        searchField.clear();
        showRows(allRows);

    }
 
    @FXML
    private void showMatches() {
        openScreen("/sk/football/ui/Matches.fxml", "FootballHub — zápasy");

    }
 
    @FXML
    private void showBetting() {
        openScreen("/sk/football/ui/Betting.fxml", "FootballHub — stávky");

    }
 
    private void loadOdds() {
        try {

            Map<Long, String> teamNames = teamService.findAll().stream()
                    .collect(Collectors.toMap(Team::id, Team::name, (first, second) -> first));
            Map<Long, Match> matches = matchService.findAll().stream()
                    .collect(Collectors.toMap(Match::id, match -> match, (first, second) -> first));
            Map<Long, Market> markets = marketService.findAll().stream()
                    .collect(Collectors.toMap(Market::id, market -> market, (first, second) -> first));
            List<OddsRow> rows = new ArrayList<>();
            for (Outcome outcome : outcomeService.findAll()) {
                Market market = markets.get(outcome.marketId());
                if (market == null) {
                    continue;
                }
                Match match = matches.get(market.matchId());

                if (match == null) {

                    continue;

                }

                rows.add(new OddsRow(
                        match.kickoffAt().format(DATE_FORMAT),
                        teamName(teamNames, match.homeTeamId()) + " — " + teamName(teamNames, match.awayTeamId()),
                        match.competition(),
                        marketName(market),
                        selectionName(outcome.code()),
                        oddsName(outcome.odds()),
                        resultName(outcome.result())

                ));

            }

            allRows = List.copyOf(rows);

            showRows(allRows);

        } catch (RuntimeException e) {
            oddsTable.getItems().clear();
            statusLabel.setText("Kurzy sa nepodarilo načítať. Skontrolujte databázu.");

        }

    }
 
    private void showRows(List<OddsRow> rows) {
        oddsTable.getItems().setAll(rows);
        if (rows.isEmpty()) {
            statusLabel.setText("Nenašli sa žiadne kurzy.");
        } else {
            statusLabel.setText("Počet možností: " + rows.size());

        }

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
 
    private String oddsName(BigDecimal odds) {
        return odds.stripTrailingZeros().toPlainString();

    }
 
    private String resultName(Outcome.OutcomeResult result) {
        return switch (result) {
            case PENDING -> "Čaká sa";
            case WON -> "Výherný";
            case LOST -> "Prehraný";
            case VOID -> "Zrušený";

        };

    }
 
    private void openScreen(String resource, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(resource));
            Stage stage = (Stage) oddsTable.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
        } catch (IOException | RuntimeException e) {

            statusLabel.setText("Obrazovku sa nepodarilo otvoriť.");

        }

    }
 
    private record OddsRow(
            String date,
            String match,
            String competition,
            String market,
            String selection,
            String odds,
            String result

    ) {

        private String searchableText() {
            return (date + " " + match + " " + competition + " " + market + " " + selection + " " + odds + " " + result)
                    .toLowerCase(Locale.ROOT);

        }

    }

}

 
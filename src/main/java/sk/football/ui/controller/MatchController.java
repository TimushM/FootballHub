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
import sk.football.model.Team;
import sk.football.service.MatchService;
import sk.football.service.TeamService;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MatchController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML
    private TextField competitionField;

    @FXML
    private TableView<Match> matchTable;

    @FXML
    private TableColumn<Match, String> dateColumn;

    @FXML
    private TableColumn<Match, String> homeTeamColumn;

    @FXML
    private TableColumn<Match, String> scoreColumn;

    @FXML
    private TableColumn<Match, String> awayTeamColumn;

    @FXML
    private TableColumn<Match, String> competitionColumn;

    @FXML
    private TableColumn<Match, String> statusColumn;

    @FXML
    private Label statusLabel;

    private final MatchService matchService = new MatchService();
    private final TeamService teamService = new TeamService();
    private Map<Long, String> teamNames = Map.of();

    @FXML
    private void initialize() {
        dateColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().kickoffAt().format(DATE_FORMAT)
        ));
        homeTeamColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                teamName(cell.getValue().homeTeamId())
        ));
        scoreColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(score(cell.getValue())));
        awayTeamColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                teamName(cell.getValue().awayTeamId())
        ));
        competitionColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().competition()
        ));
        statusColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                statusName(cell.getValue().status())
        ));
        loadMatches();
    }

    @FXML
    private void searchMatches() {
        String competition = competitionField.getText();
        if (competition == null || competition.isBlank()) {
            loadMatches();
            return;
        }
        try {
            refreshTeamNames();
            showMatches(matchService.findByCompetition(competition));
        } catch (RuntimeException e) {
            statusLabel.setText("Zápasy sa nepodarilo vyhľadať.");
        }
    }

    @FXML
    private void showAllMatches() {
        competitionField.clear();
        loadMatches();
    }

    @FXML
    private void showUpcomingMatches() {
        try {
            refreshTeamNames();
            showMatches(matchService.findUpcoming());
        } catch (RuntimeException e) {
            statusLabel.setText("Nadchádzajúce zápasy sa nepodarilo načítať.");
        }
    }

    @FXML
    private void showPlayers() {
        openScreen("/sk/football/ui/Players.fxml", "FootballHub — hráči");
    }

    @FXML
    private void showTeams() {
        openScreen("/sk/football/ui/Teams.fxml", "FootballHub — tímy");
    }

    @FXML
    private void showTransfers() {
        openScreen("/sk/football/ui/Transfers.fxml", "FootballHub — prestupy");
    }

    @FXML
    private void showOdds() {
        openScreen("/sk/football/ui/Odds.fxml", "FootballHub — kurzy");
    }

    @FXML
    private void showBetting() {
        openScreen("/sk/football/ui/Betting.fxml", "FootballHub — stávky");
    }


private void loadMatches() {
        try {
            refreshTeamNames();
            showMatches(matchService.findAll());
        } catch (RuntimeException e) {
            matchTable.getItems().clear();
            statusLabel.setText("Zápasy sa nepodarilo načítať. Skontrolujte pripojenie k databáze.");
        }
    }

    private void refreshTeamNames() {
        teamNames = teamService.findAll().stream()
                .collect(Collectors.toMap(Team::id, Team::name, (first, second) -> first));
    }

    private void showMatches(List<Match> matches) {
        matchTable.getItems().setAll(matches);
        if (matches.isEmpty()) {
            statusLabel.setText("Nenašli sa žiadne zápasy.");
        } else {
            statusLabel.setText("Počet zápasov: " + matches.size());
        }
    }

    private String teamName(Long teamId) {
        return teamNames.getOrDefault(teamId, "Tím #" + teamId);
    }

    private String score(Match match) {
        if (match.homeScore() == null || match.awayScore() == null) {
            return "—";
        }
        return match.homeScore() + " : " + match.awayScore();
    }

    private String statusName(Match.MatchStatus status) {
        return switch (status) {
            case SCHEDULED -> "Naplánovaný";
            case LIVE -> "Prebieha";
            case FINISHED -> "Ukončený";
            case POSTPONED -> "Odložený";
            case CANCELLED -> "Zrušený";
        };
    }

    private void openScreen(String resource, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(resource));
            Stage stage = (Stage) matchTable.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
        } catch (IOException | RuntimeException e) {
            statusLabel.setText("Obrazovku sa nepodarilo otvoriť.");
        }
    }
}

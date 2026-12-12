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
import sk.football.model.Player;
import sk.football.model.Team;
import sk.football.service.PlayerService;
import sk.football.service.TeamService;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PlayerController {

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Player> playerTable;

    @FXML
    private TableColumn<Player, String> nameColumn;

    @FXML
    private TableColumn<Player, String> teamColumn;

    @FXML
    private TableColumn<Player, String> positionColumn;

    @FXML
    private TableColumn<Player, String> countryColumn;

    @FXML
    private TableColumn<Player, String> matchesColumn;

    @FXML
    private TableColumn<Player, String> goalsColumn;

    @FXML
    private TableColumn<Player, String> assistsColumn;

    @FXML
    private Label statusLabel;

    private final PlayerService playerService = new PlayerService();
    private final TeamService teamService = new TeamService();
    private Map<Long, String> teamNames = Map.of();

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().displayName()));
        teamColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(teamName(cell.getValue().teamId())));
        positionColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().position()));
        countryColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().country()));
        matchesColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                Integer.toString(cell.getValue().matchesPlayed())
        ));
        goalsColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                Integer.toString(cell.getValue().goals())
        ));
        assistsColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                Integer.toString(cell.getValue().assists())
        ));
        loadPlayers();
    }

    @FXML
    private void searchPlayers() {
        String query = searchField.getText();
        if (query == null || query.isBlank()) {
            loadPlayers();
            return;
        }
        try {
            refreshTeamNames();
            showPlayers(playerService.findByName(query));
        } catch (RuntimeException e) {
            statusLabel.setText("Hráčov sa nepodarilo vyhľadať.");
        }
    }

    @FXML
    private void showAllPlayers() {
        searchField.clear();
        loadPlayers();
    }

    @FXML
    private void showTeams() {
        openScreen("/sk/football/ui/Teams.fxml", "FootballHub — tímy");
    }

    @FXML
    private void showMatches() {
        openScreen("/sk/football/ui/Matches.fxml", "FootballHub — zápasy");
    }

    @FXML
    private void showTransfers() {
        openScreen("/sk/football/ui/Transfers.fxml", "FootballHub — prestupy");
    }

    @FXML
    private void showBetting() {
        openScreen("/sk/football/ui/Betting.fxml", "FootballHub — stávky");
    }

    private void loadPlayers() {
        try {
            refreshTeamNames();
            showPlayers(playerService.findAll());
        } catch (RuntimeException e) {
            playerTable.getItems().clear();
            statusLabel.setText("Hráčov sa nepodarilo načítať. Skontrolujte pripojenie k databáze.");
        }
    }

    private void refreshTeamNames() {
        teamNames = teamService.findAll().stream()
                .collect(Collectors.toMap(Team::id, Team::name, (first, second) -> first));
    }

private void showPlayers(List<Player> players) {
        playerTable.getItems().setAll(players);
        if (players.isEmpty()) {
            statusLabel.setText("Nenašli sa žiadni hráči.");
        } else {
            statusLabel.setText("Počet hráčov: " + players.size());
        }
    }

    private String teamName(Long teamId) {
        if (teamId == null) {
            return "Bez tímu";
        }
        return teamNames.getOrDefault(teamId, "Tím #" + teamId);
    }

    private void openScreen(String resource, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(resource));
            Stage stage = (Stage) playerTable.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
        } catch (IOException | RuntimeException e) {
            statusLabel.setText("Obrazovku sa nepodarilo otvoriť.");
        }
    }
}
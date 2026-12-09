package sk.football.ui.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import sk.football.model.Team;
import sk.football.service.TeamService;

import java.util.List;

public class TeamController {

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Team> teamTable;

    @FXML
    private TableColumn<Team, String> nameColumn;

    @FXML
    private TableColumn<Team, String> countryColumn;

    @FXML
    private TableColumn<Team, String> typeColumn;

    @FXML
    private TableColumn<Team, String> stadiumColumn;

    @FXML
    private Label statusLabel;

    private final TeamService teamService = new TeamService();

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().name()));
        countryColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().country()));
        typeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(typeName(cell.getValue().type())));
        stadiumColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().stadium() == null ? "" : cell.getValue().stadium()
        ));
        loadTeams();
    }

    @FXML
    private void searchTeams() {
        String query = searchField.getText();
        if (query == null || query.isBlank()) {
            loadTeams();
            return;
        }
        showTeams(teamService.findByName(query));
    }

    @FXML
    private void showAllTeams() {
        searchField.clear();
        loadTeams();
    }

    private void loadTeams() {
        try {
            showTeams(teamService.findAll());
        } catch (RuntimeException e) {
            teamTable.getItems().clear();
            statusLabel.setText("Tímy sa nepodarilo načítať. Skontrolujte pripojenie k databáze.");
        }
    }

    private void showTeams(List<Team> teams) {
        teamTable.getItems().setAll(teams);
        if (teams.isEmpty()) {
            statusLabel.setText("Nenašli sa žiadne tímy.");
        } else {
            statusLabel.setText("Počet tímov: " + teams.size());
        }
    }

    private String typeName(Team.TeamType type) {
        return switch (type) {
            case CLUB -> "Klub";
            case NATIONAL -> "Reprezentácia";
        };
    }
}

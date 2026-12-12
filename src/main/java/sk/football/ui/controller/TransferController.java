package sk.football.ui.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sk.football.model.Player;
import sk.football.model.Team;
import sk.football.model.Transfer;
import sk.football.service.PlayerService;
import sk.football.service.TeamService;
import sk.football.service.TransferService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class TransferController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Transfer> transferTable;

    @FXML
    private TableColumn<Transfer, LocalDate> dateColumn;

    @FXML
    private TableColumn<Transfer, String> playerColumn;

    @FXML
    private TableColumn<Transfer, String> fromTeamColumn;

    @FXML
    private TableColumn<Transfer, String> toTeamColumn;

    @FXML
    private TableColumn<Transfer, String> typeColumn;

    @FXML
    private TableColumn<Transfer, String> feeColumn;

    @FXML
    private Label statusLabel;

    private final TransferService transferService = new TransferService();
    private final PlayerService playerService = new PlayerService();
    private final TeamService teamService = new TeamService();
    private List<Transfer> allTransfers = List.of();
    private Map<Long, String> playerNames = Map.of();
    private Map<Long, String> teamNames = Map.of();

    @FXML
    private void initialize() {
        dateColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().transferDate()));
        dateColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setText(empty || date == null ? null : date.format(DATE_FORMAT));
            }
        });
        playerColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(playerName(cell.getValue())));
        fromTeamColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                teamName(cell.getValue().fromTeamId(), cell.getValue().fromTeamName())
        ));
        toTeamColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                teamName(cell.getValue().toTeamId(), cell.getValue().toTeamName())
        ));
        typeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(typeName(cell.getValue().type())));
        feeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(feeName(cell.getValue())));
        loadTransfers();
    }

    @FXML
    private void searchTransfers() {
        String query = searchField.getText();
        if (query == null || query.isBlank()) {
            showTransfers(allTransfers);
            return;
        }
        String normalizedQuery = query.trim().toLowerCase(Locale.ROOT);
        List<Transfer> filteredTransfers = allTransfers.stream()
                .filter(transfer -> searchableText(transfer).contains(normalizedQuery))
                .toList();
        showTransfers(filteredTransfers);
    }

    @FXML
    private void showAllTransfers() {
        searchField.clear();
        showTransfers(allTransfers);
    }

    @FXML
    private void showTeams() {
        openScreen("/sk/football/ui/Teams.fxml", "FootballHub — tímy");
    }

    @FXML
    private void showPlayers() {
        openScreen("/sk/football/ui/Players.fxml", "FootballHub — hráči");
    }


    @FXML
    private void showMatches() {
        openScreen("/sk/football/ui/Matches.fxml", "FootballHub — zápasy");
    }

    @FXML
    private void showBetting() {
        openScreen("/sk/football/ui/Betting.fxml", "FootballHub — stávky");
    }

    private void loadTransfers() {
        try {
            playerNames = playerService.findAll().stream()
                    .collect(Collectors.toMap(Player::id, Player::displayName, (first, second) -> first));
            teamNames = teamService.findAll().stream()
                    .collect(Collectors.toMap(Team::id, Team::name, (first, second) -> first));
            allTransfers = transferService.findAll();
            showTransfers(allTransfers);
        } catch (RuntimeException e) {
            transferTable.getItems().clear();
            statusLabel.setText("Prestupy sa nepodarilo načítať. Skontrolujte databázu.");
        }
    }

    private void showTransfers(List<Transfer> transfers) {
        transferTable.getItems().setAll(transfers);
        if (transfers.isEmpty()) {
            statusLabel.setText("Nenašli sa žiadne prestupy.");
        } else {
            statusLabel.setText("Počet prestupov: " + transfers.size());
        }
    }

    private String playerName(Transfer transfer) {
        return playerNames.getOrDefault(transfer.playerId(), "Hráč #" + transfer.playerId());
    }

    private String teamName(Long teamId, String storedName) {
        if (teamId != null) {
            return teamNames.getOrDefault(teamId, storedName == null ? "Tím #" + teamId : storedName);
        }
        return storedName == null || storedName.isBlank() ? "—" : storedName;
    }

    private String typeName(Transfer.TransferType type) {
        return switch (type) {
            case PERMANENT -> "Trvalý prestup";
            case LOAN -> "Hostovanie";
            case FREE -> "Voľný prestup";
            case UNKNOWN -> "Neznámy";
        };
    }

    private String feeName(Transfer transfer) {
        if (transfer.type() == Transfer.TransferType.FREE) {
            return "Bez poplatku";
        }
        return transfer.feeEur() == null ? "Neuvedené" : transfer.feeEur().toPlainString() + " €";
    }

    private String searchableText(Transfer transfer) {
        return (playerName(transfer) + " "
                + teamName(transfer.fromTeamId(), transfer.fromTeamName()) + " "
                + teamName(transfer.toTeamId(), transfer.toTeamName()) + " "
                + typeName(transfer.type()) + " "
                + transfer.transferDate().format(DATE_FORMAT) + " "
                + feeName(transfer)).toLowerCase(Locale.ROOT);
    }

    private void openScreen(String resource, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(resource));
            Stage stage = (Stage) transferTable.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
        } catch (IOException | RuntimeException e) {
            statusLabel.setText("Obrazovku sa nepodarilo otvoriť.");
        }
    }
}
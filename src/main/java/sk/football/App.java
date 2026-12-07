package sk.football;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import sk.football.util.Db;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Label title = new Label("Football App");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label status = new Label();
        try {
            Integer teams = Db.jdbcTemplate().queryForObject("SELECT count(*) FROM team", Integer.class);
            Integer matches = Db.jdbcTemplate().queryForObject("SELECT count(*) FROM match", Integer.class);
            status.setText("DB je pripojená. Príkazy:" + teams + ", zápasov:" + matches);
        } catch (Exception e) {
            status.setText("Nie je pripojenie k databáze. Je spustený`docker compose up`?\n" + e.getMessage());
        }

        VBox root = new VBox(12, title, status);
        root.setPadding(new Insets(24));
        stage.setTitle("Football App");
        stage.setScene(new Scene(root, 640, 240));
        stage.show();
    }

    @Override
    public void stop() {
        Db.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
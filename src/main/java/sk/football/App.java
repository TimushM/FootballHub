package sk.football;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import sk.football.util.Db;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/football/ui/Teams.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("FootballHub — tímy");
        stage.setScene(scene);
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
package co.edu.univalle.poe.mvc;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MemoryGame extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MemoryGame.class.getResource("view/principalview.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1050, 550);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }
}

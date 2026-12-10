package co.edu.univalle.poe.mvc;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class MemoryGame extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MemoryGame.class.getResource("view/principalview.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1050, 550);
        stage.getIcons().add(new Image(Objects.requireNonNull(
                MemoryGame.class.getResourceAsStream("images/icon.png")
        )));
        stage.setTitle("Memory Game");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}

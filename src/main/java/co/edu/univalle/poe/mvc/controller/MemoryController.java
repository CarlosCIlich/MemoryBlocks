package co.edu.univalle.poe.mvc.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.net.URL;

public class MemoryController {
    @FXML
    private Label welcomeText;
    @FXML
    private Slider sliderVolumen; // Control visual del volumen en el FXML

    private MediaPlayer mediaPlayer;
    @FXML
    private ComboBox<String> DificultadNivel;

    @FXML
    public void initialize() {

        iniciarMusicaFondo();
    }

    private void iniciarMusicaFondo() {
        URL recurso = getClass().getResource("/co/edu/univalle/poe/mvc/music/normal.mp3");
        if (recurso != null) {
            Media media = new Media(recurso.toExternalForm());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.volumeProperty().bind(sliderVolumen.valueProperty()); //se relaciona directamente con el volumen del slider
            mediaPlayer.setOnEndOfMedia(() -> {// fuerza el reinicio desde el segundo 0 cada vez que termina la pista
                mediaPlayer.seek(Duration.ZERO);
                mediaPlayer.play();
            });

            mediaPlayer.play();
        }
    }
    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}

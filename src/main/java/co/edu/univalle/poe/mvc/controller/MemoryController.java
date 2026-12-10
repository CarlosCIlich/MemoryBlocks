package co.edu.univalle.poe.mvc.controller;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.AnimationTimer;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import java.net.URL;

public class MemoryController {
    @FXML
    private Pane capaNieve;
    @FXML
    private Label welcomeText;
    @FXML
    private Slider sliderVolumen;
    @FXML
    private VBox panelIzquierdo;
    @FXML
    private VBox panelDerecho;
    @FXML
    private Label tituloApp;
    @FXML
    private Button NuevaPartida;
    @FXML
    private Label textoTituloTablero;

    private AnimationTimer animacionNieve;
    private final List<Label> copos = new ArrayList<>();
    private final Random random = new Random();
    private MediaPlayer mediaPlayer;
    private boolean activateEE = false;
    private int clicsEasterEgg = 0;

    @FXML
    public void initialize() {
        reproducirMusica("/co/edu/univalle/poe/mvc/music/normal.mp3");
        EasterEgg();

    }

    private void iniciarNieve() {
        detenerNieve();
        int cantidadCopos = 26;

        for (int i = 0; i < cantidadCopos; i++) {
            Label copo = new Label("❄");
            copo.setFont(new Font(13));


            double x = random.nextInt(880); // posicion x aleatoria en toda la ventana (0 a 880)
            copo.setLayoutX(x);
            copo.setLayoutY(0); // arranca desde el tope de la ventana

            if (x < 270) { // color para que contraste en verde y en blanco
                copo.setStyle("-fx-text-fill: #FFFFFF;");
            } else {
                copo.setStyle("-fx-text-fill: #000000;");
            }

            capaNieve.getChildren().add(copo); //se añade el copo creado al pane "capaNieve"

            // Aca ocurre el movimiento
            double duracionSegundos = 2.0 + random.nextInt(3); // tiempo de caida entre 2 y 4 segundos (el 3 no cuenta)
            TranslateTransition caida = new TranslateTransition(Duration.seconds(duracionSegundos), copo); //aca se crea una animación de movimiento para desplazar el copo
            caida.setFromY(0);
            caida.setToY(135); //en donde desaparecerá
            caida.setDelay(Duration.seconds(random.nextDouble() * 3)); // el delay para que no caigan todos al tiempo
            caida.setCycleCount(TranslateTransition.INDEFINITE); // caidas repetidas
            caida.play();

            FadeTransition desvanecer = new FadeTransition(Duration.seconds(duracionSegundos), copo); //aca se crea una animación de desaparecer para el copo
            desvanecer.setFromValue(1); // aca se define la opacidad inicial del copo en 100%
            desvanecer.setToValue(0); //para llegar a una opacidad del 0%;
            desvanecer.setDelay(caida.getDelay()); //aca para que empiece a desaparecer al mismo tiempo que empieza a caer
            desvanecer.setCycleCount(FadeTransition.INDEFINITE); // desapariciones repetidas
            desvanecer.play();
        }
    }

    private void detenerNieve() {
        if (capaNieve != null) {
            capaNieve.getChildren().clear(); // borra todos los copos
        }
    }

    private void EasterEgg() { //easteregg de los 5 clicks
        tituloApp.setOnMouseClicked(event -> {
            clicsEasterEgg++;
            if (clicsEasterEgg >= 5) { //reinicio de los 5 clicks
                clicsEasterEgg = 0;
                alternarEE();
            }
        });
    }

    private void alternarEE() {
        activateEE = !activateEE;

        if (activateEE) {
            panelIzquierdo.setStyle("-fx-background-color: #143628;");
            panelDerecho.setStyle("-fx-background-color: #FFFDF7;");
            NuevaPartida.setStyle("-fx-background-color: #DC2626; -fx-text-fill: #FFFFFF; -fx-background-radius: 8; -fx-font-weight: bold;");
            tituloApp.setText("BLOQUES NAVIDEÑOS");
            textoTituloTablero.setText("¡Feliz Navidad! Encuentra los regalos");
            reproducirMusica("/co/edu/univalle/poe/mvc/music/fondo.mp3");
            iniciarNieve();
        } else {
            panelIzquierdo.setStyle("-fx-background-color: #1E293B;");
            panelDerecho.setStyle("-fx-background-color: #EEF2F6;");
            NuevaPartida.setStyle("-fx-background-color: #10B981; -fx-text-fill: #FFFFFF; -fx-background-radius: 8; -fx-font-weight: bold;");
            tituloApp.setText("BLOQUES DE MEMORIA");
            textoTituloTablero.setText("¡Bienvenido al desafío de memoria!");
            reproducirMusica("/co/edu/univalle/poe/mvc/music/normal.mp3");
            detenerNieve();
        }
    }

    private void reproducirMusica(String rutaMp3) {
        // Si ya había una canción sonando, la detiene y libera memoria
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }

        URL recurso = getClass().getResource(rutaMp3);
        if (recurso != null) {
            Media media = new Media(recurso.toExternalForm());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.volumeProperty().bind(sliderVolumen.valueProperty());
            mediaPlayer.setOnEndOfMedia(() -> {
                mediaPlayer.seek(Duration.ZERO);
                mediaPlayer.play();
            });
            mediaPlayer.play();
        }
    }

    @FXML
    private void onMostrarAyuda() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/co/edu/univalle/poe/mvc/view/help-view.fxml"));
            Stage stage = new Stage();
            stage.getIcons().add(new Image(Objects.requireNonNull(
                    MemoryController.class.getResourceAsStream("/co/edu/univalle/poe/mvc/images/icon.png")
            )));
            stage.setTitle("Ayuda Memory Game");
            stage.setScene(new Scene(loader.load()));
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}

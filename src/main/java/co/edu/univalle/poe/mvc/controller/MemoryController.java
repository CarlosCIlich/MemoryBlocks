package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.*;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.AnimationTimer;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.scene.image.ImageView;
import java.util.*;

import java.io.IOException;

import java.net.URL;

public class MemoryController {
    @FXML
    private Pane capaNieve;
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
    @FXML
    private Label textNivelActual;
    @FXML
    private Label textIntentos;
    @FXML
    private Label textParejas;
    @FXML
    private Label textoMensajeTurno;
    @FXML
    private ComboBox<String> DificultadNivel;
    @FXML
    private GridPane gridTablero;
    @FXML
    private Button GuardarPartida;
    @FXML
    private Button ContinuarPartida;

    private AnimationTimer animacionNieve;
    private final List<Label> copos = new ArrayList<>();
    private final Random random = new Random();
    private MediaPlayer mediaPlayer;
    private boolean activateEE = false;
    private int clicsEasterEgg = 0;
    private Partida partida;
    private Button[][] botonesTablero;
    private PauseTransition pausaActual;
    private GuardarSerializable guardar = new GuardarSerializable();
    private GestorImagenes gestorImagenes = new GestorImagenes();

    @FXML
    public void initialize() {
        gestorImagenes.cargarRecursosIniciales();
        reproducirMusica("/co/edu/univalle/poe/mvc/music/normal.mp3");
        EasterEgg();
        GuardarPartida.setDisable(true);
        ContinuarPartida.setDisable(!guardar.existePartidaGuardada());
    }

    private void animarCarta(Button boton) {
        ScaleTransition animacioncarta = new ScaleTransition(Duration.millis(120), boton);
        animacioncarta.setFromX(1.0);
        animacioncarta.setToX(0.0); // se aplasta horizontalmente como girando
        animacioncarta.setAutoReverse(true);
        animacioncarta.setCycleCount(2); // vuelve a abrirse al tamaño normal
        animacioncarta.play();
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
            gestorImagenes.cargarRecursosNavidad();
            panelIzquierdo.setStyle("-fx-background-color: #143628;");
            panelDerecho.setStyle("-fx-background-color: #FFFDF7;");
            NuevaPartida.setStyle("-fx-background-color: #DC2626; -fx-text-fill: #FFFFFF;-fx-background-radius: 8; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 14;");
            tituloApp.setText("BLOQUES NAVIDEÑOS");
            textoTituloTablero.setText("¡Feliz Navidad! Encuentra los regalos");
            reproducirMusica("/co/edu/univalle/poe/mvc/music/fondo.mp3");
            iniciarNieve();
        } else {
            panelIzquierdo.setStyle("-fx-background-color: #1E293B;");
            panelDerecho.setStyle("-fx-background-color: #EEF2F6;");
            NuevaPartida.setStyle("-fx-background-color: #10B981; -fx-text-fill: #FFFFFF; -fx-background-radius: 8;-fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 14;");
            tituloApp.setText("BLOQUES DE MEMORIA");
            textoTituloTablero.setText("¡Bienvenido al desafío de memoria!");
            reproducirMusica("/co/edu/univalle/poe/mvc/music/normal.mp3");
            detenerNieve();
        }
        if (partida != null && botonesTablero != null) {
            refrescarCartas();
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
    private void onNuevaPartida() {
        detenerPausaActiva();
        Nivel nivelSeleccionado = obtenerNivel();
        partida = new Partida(nivelSeleccionado);
        construirTablero();
        textoTituloTablero.setText("¡Bienvenido al desafío de memoria!");
        actualizarUI("Selecciona la primera carta.");
    }

    @FXML
    private void onGuardarPartida(){
        if(partida == null || !partida.sePuedeGuardar()){
            textoMensajeTurno.setText("Solo puedes guardar al inicio del turno y con la partida en curso.");
            return;
        }
        try{
            guardar.serializarObjeto(partida);
            ContinuarPartida.setDisable(false);
            textoMensajeTurno.setText("Partida Guardada Correctamente!");

        } catch (RuntimeException e) {
            textoMensajeTurno.setText("La partida no se pudo guardar.");
        }
    }

    @FXML
    private void onCargarPartida(){
        try{
            Optional<Partida> partidaOp = guardar.deserializarObjeto(Partida.class);
            if (partidaOp.isEmpty()){
                ContinuarPartida.setDisable(true);
                textoMensajeTurno.setText("No hay ninguna partida guardada.");
                return;
            }

            boolean confirmado = confirmarAccion("Cargar partida",
                    "¿Estás seguro de que quieres cargar tu última partida?");
            if (!confirmado){
                return;
            }
            Partida partidaCargada = partidaOp.get();
            if(!partidaCargada.esEstadoGuardadoValido()){
                mostrarAlerta(Alert.AlertType.ERROR,
                        "Error al cargar",
                        "El archivo guardado está dañado o no es válido.");
                return;
            }
            detenerPausaActiva();
            partida = partidaCargada;
            DificultadNivel.setValue(partida.getNivel().getNombre());
            construirTablero();
            actualizarUI("Partida recuperada. Selecciona la primera carta.");

        } catch (RuntimeException e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al cargar",
                    "No se pudo leer el archivo de partida guardada. Puedes iniciar una nueva partida.");
        }
    }

    private Nivel obtenerNivel() {
        String seleccion = DificultadNivel.getValue();
        return switch (seleccion) {
            case "Intermedio" -> Nivel.INTERMEDIO;
            case "Avanzado" -> Nivel.AVANZADO;
            default -> Nivel.FACIL;
        };
    }

    private void construirTablero() {
        Tablero tablero = partida.getTablero();
        int filas = tablero.getFilas();
        int columnas = tablero.getColumnas();
        double botonSize = (columnas == 6) ? 74.0 : 88.0;

        gridTablero.getChildren().clear();
        botonesTablero = new Button[filas][columnas];

        //Creamos cada boton para representar cada carta en el tablero
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                Button boton = crearBoton(f, c, botonSize);

                botonesTablero[f][c] = boton;
                gridTablero.add(boton, c, f);
            }
        }

        gridTablero.setManaged(true);
        gridTablero.setVisible(true);
        refrescarCartas();
    }

    private Button crearBoton(int fila, int columna, double size) {
        Button boton = new Button();
        boton.setPrefSize(size, size);
        boton.setMinSize(size, size);

        boton.setOnAction(e -> onSeleccionarCarta(fila, columna));

        return boton;
    }

    private void onSeleccionarCarta(int fila, int columna) {
        if (partida == null || pausaActual != null) {
            return;
        }

        ResultadoJugada resultado = partida.seleccionarCarta(fila, columna);
        if (resultado == ResultadoJugada.CARTA_REPETIDA || resultado == ResultadoJugada.JUGADA_IGNORADA) {
            return;
        }
        animarCarta(botonesTablero[fila][columna]);
        switch (resultado) {
            case CARTA_VOLTEADA -> actualizarUI("Selecciona la segunda carta.");
            case PAREJA_ENCONTRADA -> actualizarUI("¡Pareja encontrada! Selecciona el siguiente bloque.");
            case PAREJA_INCORRECTA -> {
                actualizarUI("Las cartas no coinciden. Intentalo de nuevo!");
                iniciarPausa();
            }
            case PARTIDA_GANADA -> {
                actualizarUI("Completaste todas las parejas en " + partida.getIntentos() + " intentos!");
                textoTituloTablero.setText("¡Victoria!");

            }
            default -> {}
        }
    }

    private void actualizarUI(String mensaje) {
        textNivelActual.setText("Nivel: " + partida.getNivel().getNombre());
        textIntentos.setText("Intentos: " + partida.getIntentos());
        textParejas.setText("Parejas: " + partida.getParejasEncontradas() + " de " +
                partida.getTotalParejas());
        textoMensajeTurno.setText(mensaje);

        GuardarPartida.setDisable(!partida.sePuedeGuardar());
        ContinuarPartida.setDisable(!guardar.existePartidaGuardada());
        refrescarCartas();
    }

    private ImageView crearVistaImagen(Image imagen, Button boton) {
        ImageView vista = new ImageView(imagen);
        double imagenSize = boton.getPrefWidth() - 20.0;
        vista.setFitWidth(imagenSize);
        vista.setFitHeight(imagenSize);
        vista.setPreserveRatio(true);
        vista.setSmooth(true);
        return vista;
    }

    private void aplicarEstiloCarta(Button boton, Carta carta) {
        boton.setText(null);

        switch (carta.getEstadoCarta()) {
            case OCULTA -> {
                boton.setGraphic(crearVistaImagen(gestorImagenes.getCartaOculta(activateEE), boton));
                String fondoOculta = activateEE ? "#B91C1C" : "#4F46E5";
                boton.setStyle("-fx-background-color: " + fondoOculta + "; -fx-padding: 0; "
                        + "-fx-background-radius: 10; -fx-cursor: hand;");
            }
            case VOLTEADA -> {
                boton.setGraphic(crearVistaImagen(gestorImagenes.getImage(carta.getSimbolo(), activateEE), boton));
                boton.setStyle("-fx-background-color: #FCE7F3; -fx-padding: 4; "
                        + "-fx-border-color: #DB2777; -fx-border-width: 2; "
                        + "-fx-border-radius: 12; -fx-background-radius: 12;");
            }
            case EMPAREJADA -> {
                boton.setGraphic(crearVistaImagen(gestorImagenes.getImage(carta.getSimbolo(), activateEE), boton));
                boton.setStyle("-fx-background-color: #D1FAE5; -fx-padding: 4; "
                        + "-fx-border-color: #10B981; -fx-border-width: 2; "
                        + "-fx-border-radius: 12; -fx-background-radius: 12;");
            }

        }
    }

    private void refrescarCartas() {
        Tablero tablero = partida.getTablero();
        for (int f = 0; f < tablero.getFilas(); f++) {
            for (int c = 0; c < tablero.getColumnas(); c++) {
                aplicarEstiloCarta(botonesTablero[f][c], tablero.getCarta(f, c));
            }
        }
    }

    private void iniciarPausa(){
        detenerPausaActiva();
        pausaActual = new PauseTransition(Duration.seconds(1));
        pausaActual.setOnFinished( event -> {
            pausaActual = null;
            if(partida != null) {
                partida.finalizarPausa();
                actualizarUI("Selecciona la primera carta.");
            }
                }

        );
        pausaActual.play();
    }

    private void detenerPausaActiva(){
        if (pausaActual != null){
            pausaActual.stop();
            pausaActual = null;
        }
    }

    private boolean confirmarAccion(String titulo, String mensaje){
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.initOwner(ContinuarPartida.getScene().getWindow());
        ButtonType botonSi = new ButtonType("Si", ButtonBar.ButtonData.YES);
        ButtonType botonNo = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        alerta.getButtonTypes().setAll(botonSi, botonNo);

        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == botonSi;
    }

    public void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje){
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

}

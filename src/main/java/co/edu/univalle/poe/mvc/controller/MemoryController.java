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

/**
 * Controlador principal del juego Bloques de Memoria bajo el patron MVC.
 * Coordina la vista JavaFX con el modelo de la partida, administrando la
 * creacion dinamica del tablero, los eventos de usuario, las animaciones,
 * la reproduccion de musica, el modo navideño (Easter Egg), las alertas
 * de confirmacion y la persistencia de partidas serializadas.
 */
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

    /**
     * Metodo de inicializacion invocado automaticamente por JavaFX al cargar
     * la vista principal.
     * Carga los recursos graficos iniciales, inicia la musica de fondo,
     * configura el reconocimiento del Easter Egg y establece el estado
     * inicial de los controles de guardado y recuperacion.
     */
    @FXML
    public void initialize() {
        gestorImagenes.cargarRecursosIniciales();
        reproducirMusica("/co/edu/univalle/poe/mvc/music/normal.mp3");
        EasterEgg();
        GuardarPartida.setDisable(true);
        ContinuarPartida.setDisable(!guardar.existePartidaGuardada());
    }

    /**
     * Aplica una animacion breve de escala horizontal sobre el boton de una
     * carta para simular el efecto visual de volteo.
     * @param boton boton del tablero sobre el cual se reproduce la animacion.
     */
    private void animarCarta(Button boton) {
        ScaleTransition animacioncarta = new ScaleTransition(Duration.millis(120), boton);
        animacioncarta.setFromX(1.0);
        animacioncarta.setToX(0.0); // se aplasta horizontalmente como girando
        animacioncarta.setAutoReverse(true);
        animacioncarta.setCycleCount(2); // vuelve a abrirse al tamaño normal
        animacioncarta.play();
    }

    /**
     * Limpia cualquier efecto de nieve previo y genera los copos animados
     * sobre la capa superior de la interfaz.
     * Asigna posicion inicial aleatoria, color segun el panel de fondo y
     * transiciones indefinidas de caida y desvanecimiento para cada copo.
     */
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

    /**
     * Elimina los nodos de copos de nieve presentes en la capa visual
     * {@code capaNieve} cuando esta se encuentra inicializada.
     */
    private void detenerNieve() {
        if (capaNieve != null) {
            capaNieve.getChildren().clear(); // borra todos los copos
        }
    }

    /**
     * Configura el evento de clic sobre el titulo de la aplicacion para
     * contabilizar cinco pulsaciones consecutivas y disparar el cambio de
     * estado del Easter Egg.
     */
    private void EasterEgg() { //easteregg de los 5 clicks
        tituloApp.setOnMouseClicked(event -> {
            clicsEasterEgg++;
            if (clicsEasterEgg >= 5) { //reinicio de los 5 clicks
                clicsEasterEgg = 0;
                alternarEE();
            }
        });
    }

    /**
     * Alterna entre la tematica estandar y el modo navideño del Easter Egg.
     * Carga los recursos graficos navideños al activarse, actualiza colores,
     * textos, pista musical y animacion de nieve, y refresca el tablero si
     * existe una partida en curso.
     */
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

    /**
     * Detiene y libera la pista de audio en reproduccion, carga el archivo
     * MP3 indicado desde los recursos del proyecto, enlaza su volumen al
     * deslizador de la vista y lo reproduce en bucle continuo.
     * @param rutaMp3 ruta relativa del archivo de audio dentro de resources.
     */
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

    /**
     * Manejador de evento del boton de ayuda.
     * Carga la vista {@code help-view.fxml} y la despliega en una ventana
     * secundaria fija con el icono de la aplicacion.
     */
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

    /**
     * Manejador de evento para iniciar una nueva partida.
     * Cancela cualquier pausa activa, crea una nueva instancia de
     * {@link Partida} con el nivel seleccionado, construye el tablero y
     * restablece los mensajes de la interfaz.
     */
    @FXML
    private void onNuevaPartida() {
        detenerPausaActiva();
        Nivel nivelSeleccionado = obtenerNivel();
        partida = new Partida(nivelSeleccionado);
        construirTablero();
        textoTituloTablero.setText("¡Bienvenido al desafío de memoria!");
        actualizarUI("Selecciona la primera carta.");
    }

    /**
     * Manejador de evento para guardar el progreso de la partida actual.
     * Verifica que la partida este en curso y en un turno guardable,
     * serializa el objeto en disco, habilita el boton de continuar e
     * informa el resultado en el mensaje de turno.
     */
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

    /**
     * Manejador de evento para recuperar la ultima partida guardada.
     * Deserializa el archivo almacenado, solicita confirmacion al usuario,
     * valida que el estado cargado sea consistente y reconstruye el tablero,
     * mostrando una alerta de error si el archivo esta dañado o ilegible.
     */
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

    /**
     * Obtiene la dificultad seleccionada en el selector de la vista y la
     * convierte al valor correspondiente del enum {@link Nivel}.
     * @return nivel de dificultad seleccionado, o {@link Nivel#FACIL} por defecto.
     */
    private Nivel obtenerNivel() {
        String seleccion = DificultadNivel.getValue();
        return switch (seleccion) {
            case "Intermedio" -> Nivel.INTERMEDIO;
            case "Avanzado" -> Nivel.AVANZADO;
            default -> Nivel.FACIL;
        };
    }

    /**
     * Construye dinamicamente la cuadricula de botones en {@code gridTablero}
     * segun las dimensiones del tablero de la partida actual, ajusta el
     * tamaño de las cartas y renderiza su estado inicial.
     */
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

    /**
     * Crea un boton individual para representar una carta en una posicion
     * especifica del tablero, fijando sus dimensiones y asociando el evento
     * de seleccion.
     * @param fila indice de fila de la carta en el tablero.
     * @param columna indice de columna de la carta en el tablero.
     * @param size ancho y alto preferido del boton en pixeles.
     * @return boton configurado listo para insertarse en la cuadricula.
     */
    private Button crearBoton(int fila, int columna, double size) {
        Button boton = new Button();
        boton.setPrefSize(size, size);
        boton.setMinSize(size, size);

        boton.setOnAction(e -> onSeleccionarCarta(fila, columna));

        return boton;
    }

    /**
     * Procesa la seleccion de una carta por parte del jugador.
     * Delega la validacion al modelo, ejecuta la animacion de volteo y
     * actualiza la interfaz, inicia la pausa en caso de fallo o muestra el
     * mensaje de victoria al completar todas las parejas.
     * @param fila indice de fila de la carta seleccionada.
     * @param columna indice de columna de la carta seleccionada.
     */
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

    /**
     * Actualiza los indicadores de estado de la interfaz (nivel, intentos,
     * parejas encontradas y mensaje de turno), ajusta la disponibilidad de
     * los botones de guardado y recuperacion y refresca las cartas visibles.
     * @param mensaje texto informativo que se mostrara en el indicador de turno.
     */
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

    /**
     * Crea una vista de imagen escalada proporcionalmente con suavizado
     * para adaptarse al tamaño interior de un boton de carta.
     * @param imagen recurso grafico que se mostrara dentro de la carta.
     * @param boton boton contenedor usado como referencia para calcular el tamaño.
     * @return nodo {@link ImageView} configurado para asignarse como grafico del boton.
     */
    private ImageView crearVistaImagen(Image imagen, Button boton) {
        ImageView vista = new ImageView(imagen);
        double imagenSize = boton.getPrefWidth() - 20.0;
        vista.setFitWidth(imagenSize);
        vista.setFitHeight(imagenSize);
        vista.setPreserveRatio(true);
        vista.setSmooth(true);
        return vista;
    }

    /**
     * Aplica la imagen y el estilo visual correspondiente a un boton segun
     * el estado actual de su carta ({@code OCULTA}, {@code VOLTEADA} o
     * {@code EMPAREJADA}) y si el modo navideño se encuentra activo.
     * @param boton boton de la vista que representa la carta.
     * @param carta instancia del modelo cuyo estado y simbolo determinan el estilo.
     */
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

    /**
     * Recorre todas las celdas del tablero actual y sincroniza la apariencia
     * de cada boton con el estado actualizado de su carta en el modelo.
     */
    private void refrescarCartas() {
        Tablero tablero = partida.getTablero();
        for (int f = 0; f < tablero.getFilas(); f++) {
            for (int c = 0; c < tablero.getColumnas(); c++) {
                aplicarEstiloCarta(botonesTablero[f][c], tablero.getCarta(f, c));
            }
        }
    }

    /**
     * Inicia una pausa temporal de un segundo tras una jugada incorrecta
     * para impedir nuevas selecciones mientras las cartas permanecen
     * visibles, ocultandolas automaticamente al concluir el temporizador.
     */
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

    /**
     * Detiene y libera la transicion de pausa en ejecucion si existe alguna
     * activa en ese momento.
     */
    private void detenerPausaActiva(){
        if (pausaActual != null){
            pausaActual.stop();
            pausaActual = null;
        }
    }

    /**
     * Muestra un cuadro de dialogo modal de confirmacion con las opciones
     * "Si" y "No" vinculado a la ventana principal de la aplicacion.
     * @param titulo titulo de la ventana de confirmacion.
     * @param mensaje pregunta o descripcion mostrada al usuario.
     * @return {@code true} si el usuario selecciona "Si"; {@code false} en caso contrario.
     */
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

    /**
     * Despliega un cuadro de dialogo de alerta modal sin encabezado para
     * notificar mensajes informativos, advertencias o errores al usuario.
     * @param tipo categoria de la alerta de JavaFX a mostrar.
     * @param titulo titulo de la ventana de alerta.
     * @param mensaje contenido textual que se presentara al usuario.
     */
    public void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje){
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

}

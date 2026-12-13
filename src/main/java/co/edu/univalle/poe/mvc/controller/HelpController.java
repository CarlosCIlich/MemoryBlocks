package co.edu.univalle.poe.mvc.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Controlador encargado de administrar la ventana de ayuda del juego.
 * Gestiona la personalizacion de sus elementos visuales segun el modo de juego
 * activo y permite cerrar la ventana mediante los controles de la interfaz.
 */
public class HelpController {

    @FXML private VBox headerAyuda;
    @FXML private Label lblTituloAyuda;
    @FXML private Button btnCerrarAyuda;

    /**
     * Metodo encargado de adaptar la apariencia de la ventana de ayuda
     * cuando se encuentra activo el modo Navidad.
     * Modifica el encabezado, el titulo y el estilo del boton de cierre.
     * @param navidad Indica si el modo Navidad se encuentra activo.
     */
    public void aplicarModoNavidad(boolean navidad) {
        if (navidad) {
            headerAyuda.setStyle("-fx-background-color: #143628;");
            lblTituloAyuda.setText("GUIA DE JUEGO NAVIDEÑA");
            btnCerrarAyuda.setStyle("-fx-background-color: #DC2626; -fx-text-fill: #FFFFFF; -fx-background-radius: 8; -fx-font-weight: bold; -fx-cursor: hand;");
        }
    }

    /**
     * Metodo encargado de cerrar la ventana de ayuda.
     * Obtiene la ventana asociada al boton de cierre y solicita su cierre.
     */
    @FXML
    private void onCerrarVentana() {
        Stage stage = (Stage) btnCerrarAyuda.getScene().getWindow();
        stage.close();
    }
}
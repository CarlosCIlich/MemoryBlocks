package co.edu.univalle.poe.mvc.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class HelpController {

    @FXML private VBox headerAyuda;
    @FXML private Label lblTituloAyuda;
    @FXML private Button btnCerrarAyuda;

    // Metodo opcional por si abres la ayuda mientras está activo el Modo Navidad
    public void aplicarModoNavidad(boolean navidad) {
        if (navidad) {
            headerAyuda.setStyle("-fx-background-color: #143628;");
            lblTituloAyuda.setText("GUÍA DE JUEGO NAVIDEÑA");
            btnCerrarAyuda.setStyle("-fx-background-color: #DC2626; -fx-text-fill: #FFFFFF; -fx-background-radius: 8; -fx-font-weight: bold; -fx-cursor: hand;");
        }
    }

    @FXML
    private void onCerrarVentana() {
        Stage stage = (Stage) btnCerrarAyuda.getScene().getWindow();
        stage.close();
    }
}
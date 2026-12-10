package co.edu.univalle.poe.mvc.model;

import java.io.Serializable;

public class Partida implements Serializable {

    private static final long SerialVersionUID = 1l;
    private Nivel nivel;
    private Tablero tablero;
    private Carta primera;
    private Carta segunda;
    private int intentos;

}

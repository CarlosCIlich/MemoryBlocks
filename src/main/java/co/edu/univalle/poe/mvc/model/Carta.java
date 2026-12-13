package co.edu.univalle.poe.mvc.model;

import java.io.Serializable;

/**
 * Clase que representa una carta del tablero del juego de memoria.
 * Almacena el simbolo asociado a la carta y su estado actual durante la partida.
 * Implementa Serializable para permitir guardar y recuperar partidas.
 */
public class Carta implements Serializable {

    private static final long serialVersionUID = 1l;

    private EstadoCarta estadoCarta;
    private Simbolo simbolo;

    /**
     * Constructor que inicializa una carta con el simbolo recibido.
     * Establece su estado inicial como OCULTA.
     * @param simbolo Simbolo que identifica la figura representada por la carta.
     */
    public Carta(Simbolo simbolo){;
        this.simbolo = simbolo;
        estadoCarta = EstadoCarta.OCULTA;
    }

    /**
     * Metodo que permite consultar el estado actual de la carta.
     * @return Estado actual de la carta.
     */
    public EstadoCarta getEstadoCarta() {
        return estadoCarta;
    }

    /**
     * Metodo que permite obtener el simbolo asociado a la carta.
     * @return Simbolo que representa la figura de la carta.
     */
    public Simbolo getSimbolo() {
        return simbolo;
    }

    /**
     * Metodo que cambia el estado de la carta a VOLTEADA.
     * Se utiliza cuando el jugador selecciona una carta oculta.
     */
    public void setVolteada(){
        estadoCarta = EstadoCarta.VOLTEADA;
    }

    /**
     * Metodo que cambia el estado de la carta a OCULTA.
     * Se utiliza cuando una pareja de cartas seleccionadas no coincide.
     */
    public void setOculta(){
        estadoCarta = EstadoCarta.OCULTA;
    }

    /**
     * Metodo que cambia el estado de la carta a EMPAREJADA.
     * Se utiliza cuando la carta forma una pareja correcta y debe permanecer descubierta.
     */
    public void setEmparejada(){
        estadoCarta = EstadoCarta.EMPAREJADA;
    }
}

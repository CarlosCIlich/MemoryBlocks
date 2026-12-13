package co.edu.univalle.poe.mvc.model;

/**
 * Enumeracion que representa los posibles estados del turno durante una partida.
 * Permite controlar el orden de seleccion de cartas y las pausas entre jugadas.
 */
public enum EstadoTurno {
    ESPERANDO_PRIMERA_CARTA,
    ESPERANDO_SEGUNDA_CARTA,
    PAUSA
}

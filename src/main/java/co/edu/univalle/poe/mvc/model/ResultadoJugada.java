package co.edu.univalle.poe.mvc.model;

/**
 * Enumeracion que representa los posibles resultados de una jugada
 * al seleccionar una carta durante el desarrollo de la partida.
 */
public enum ResultadoJugada {
    CARTA_REPETIDA,
    CARTA_VOLTEADA,
    PAREJA_ENCONTRADA,
    PAREJA_INCORRECTA,
    PARTIDA_GANADA,
    JUGADA_IGNORADA
}
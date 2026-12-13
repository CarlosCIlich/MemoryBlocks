package co.edu.univalle.poe.mvc.model;

import java.io.Serializable;

/**
 * Clase encargada de administrar el estado y la logica principal de una partida.
 * Controla la seleccion de cartas, la deteccion de parejas, los intentos realizados
 * y el avance de los turnos.
 * Implementa Serializable para permitir almacenar y recuperar el estado de una partida.
 */
public class Partida implements Serializable {

    private static final long serialVersionUID = 1l;
    private Nivel nivel;
    private Tablero tablero;
    private Carta primera;
    private Carta segunda;
    private int intentos;
    private int parejasEncontradas;
    private EstadoTurno estadoTurno;

    /**
     * Constructor que inicializa una nueva partida con el nivel de dificultad recibido.
     * Genera el tablero correspondiente, inicializa los contadores y establece
     * el estado inicial del turno.
     * @param nivel Nivel de dificultad seleccionado para la partida.
     */
    public Partida(Nivel nivel){
        this.nivel = nivel;
        tablero = new Tablero(nivel);
        intentos = 0;
        parejasEncontradas = 0;
        estadoTurno = EstadoTurno.ESPERANDO_PRIMERA_CARTA;
    }

    /**
     * Metodo encargado de procesar la seleccion de una carta en el tablero.
     * Controla el estado de la partida, registra las cartas seleccionadas,
     * verifica si forman una pareja y actualiza los contadores y estados correspondientes.
     * @param fila Posicion de la fila donde se encuentra la carta seleccionada.
     * @param columna Posicion de la columna donde se encuentra la carta seleccionada.
     * @return Resultado de la jugada, indicando si la carta fue volteada, si se encontro
     *         una pareja, si las cartas no coinciden, si la partida fue ganada o si la
     *         seleccion debe ser ignorada.
     */
    public ResultadoJugada seleccionarCarta(int fila, int columna){
        if (partidaTerminada() || estadoTurno == EstadoTurno.PAUSA){
            return ResultadoJugada.JUGADA_IGNORADA;
        }

        Carta cartaSeleccionada = tablero.getCarta(fila, columna);
        if(!(cartaSeleccionada.getEstadoCarta() == EstadoCarta.OCULTA)){
            return ResultadoJugada.CARTA_REPETIDA;
        }
        cartaSeleccionada.setVolteada();

        if(estadoTurno == EstadoTurno.ESPERANDO_PRIMERA_CARTA){
            primera = cartaSeleccionada;
            estadoTurno = EstadoTurno.ESPERANDO_SEGUNDA_CARTA;
            return ResultadoJugada.CARTA_VOLTEADA;
        }
        segunda = cartaSeleccionada;
        intentos++;

        if(primera.getSimbolo() == segunda.getSimbolo()){
            primera.setEmparejada();
            segunda.setEmparejada();
            parejasEncontradas++;
            limpiarCartas();
            estadoTurno = EstadoTurno.ESPERANDO_PRIMERA_CARTA;
            return partidaTerminada() ? ResultadoJugada.PARTIDA_GANADA
                                        : ResultadoJugada.PAREJA_ENCONTRADA;
        }

        estadoTurno = EstadoTurno.PAUSA;
        return ResultadoJugada.PAREJA_INCORRECTA;

    }

    /**
     * Metodo que verifica si se han encontrado todas las parejas del tablero.
     * @return true si todas las parejas han sido encontradas, false en caso contrario.
     */
    public boolean partidaTerminada(){
        return parejasEncontradas >= nivel.getParejas();
    }

    /**
     * Metodo encargado de finalizar el periodo de pausa despues de una pareja incorrecta.
     * Vuelve a ocultar las dos cartas seleccionadas, limpia sus referencias y restablece
     * el estado del turno para permitir una nueva seleccion.
     */
    public void finalizarPausa(){
        if (estadoTurno != EstadoTurno.PAUSA){
            return;
        }

        if (primera != null) {
            primera.setOculta();
        }
        if (segunda != null) {
            segunda.setOculta();
        }

        limpiarCartas();
        estadoTurno = EstadoTurno.ESPERANDO_PRIMERA_CARTA;
    }

    /**
     * Metodo encargado de limpiar las referencias a las cartas seleccionadas durante el turno.
     * Establece ambas referencias en null para permitir iniciar una nueva jugada.
     */
    public void limpiarCartas(){
        primera = null;
        segunda = null;
    }

    /**
     * Metodo que verifica si la partida se encuentra en un estado que permite guardarla.
     * Solo permite realizar el guardado cuando la partida no ha terminado y se encuentra
     * esperando la seleccion de la primera carta.
     * @return true si la partida puede guardarse, false en caso contrario.
     */
    public boolean sePuedeGuardar(){
        return !partidaTerminada() && estadoTurno == EstadoTurno.ESPERANDO_PRIMERA_CARTA;
    }

    /**
     * Metodo que permite consultar el nivel de dificultad de la partida.
     * @return Nivel de dificultad asociado a la partida.
     */
    public Nivel getNivel() {
        return nivel;
    }

    /**
     * Metodo que permite obtener el tablero asociado a la partida.
     * @return Tablero que contiene las cartas del juego.
     */
    public Tablero getTablero() {
        return tablero;
    }

    /**
     * Metodo que permite consultar la cantidad de intentos realizados durante la partida.
     * @return Numero total de intentos realizados.
     */
    public int getIntentos() {
        return intentos;
    }

    /**
     * Metodo que permite consultar la cantidad de parejas encontradas hasta el momento.
     * @return Numero de parejas encontradas.
     */
    public int getParejasEncontradas() {
        return parejasEncontradas;
    }

    /**
     * Metodo que permite consultar la cantidad total de parejas que contiene el nivel actual.
     * @return Numero total de parejas del nivel seleccionado.
     */
    public int getTotalParejas(){
        return nivel.getParejas();
    }

    /**
     * Metodo encargado de verificar la integridad del estado de una partida recuperada.
     * Comprueba que sus atributos principales sean validos, que no existan cartas
     * seleccionadas o volteadas y que los contadores coincidan con el estado del tablero.
     * @return true si el estado de la partida cumple las condiciones de validez para
     *         continuar desde un archivo guardado, false en caso contrario.
     */
    public boolean esEstadoGuardadoValido() {
        if (nivel == null || tablero == null) {
            return false;
        }
        if (estadoTurno != EstadoTurno.ESPERANDO_PRIMERA_CARTA ||
        primera != null || segunda != null){
            return false;
        }
        if (parejasEncontradas < 0 || partidaTerminada()) {
            return false;
        }
        if (intentos < 0 || intentos < parejasEncontradas) {
            return false;
        }
        return tablero.tieneGuardadoValido(nivel, parejasEncontradas);
    }
}

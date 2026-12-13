package co.edu.univalle.poe.mvc.model;

import java.io.Serializable;

public class Partida implements Serializable {

    private static final long serialVersionUID = 1l;
    private Nivel nivel;
    private Tablero tablero;
    private Carta primera;
    private Carta segunda;
    private int intentos;
    private int parejasEncontradas;
    private EstadoTurno estadoTurno;

    public Partida(Nivel nivel){
        this.nivel = nivel;
        tablero = new Tablero(nivel);
        intentos = 0;
        parejasEncontradas = 0;
        estadoTurno = EstadoTurno.ESPERANDO_PRIMERA_CARTA;
    }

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


    public boolean partidaTerminada(){
        return parejasEncontradas >= nivel.getParejas();
    }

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

    public void limpiarCartas(){
        primera = null;
        segunda = null;
    }

    public boolean sePuedeGuardar(){
        return !partidaTerminada() && estadoTurno == EstadoTurno.ESPERANDO_PRIMERA_CARTA;
    }

    public Nivel getNivel() {
        return nivel;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public int getIntentos() {
        return intentos;
    }

    public int getParejasEncontradas() {
        return parejasEncontradas;
    }

    public int getTotalParejas(){
        return nivel.getParejas();
    }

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

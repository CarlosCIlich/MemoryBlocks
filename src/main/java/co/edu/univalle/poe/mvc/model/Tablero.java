package co.edu.univalle.poe.mvc.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Clase encargada de representar y administrar el tablero del juego de memoria.
 * Almacena las cartas en una matriz bidimensional y se encarga de inicializarlas
 * mediante la generacion aleatoria de parejas de simbolos.
 * Implementa Serializable para permitir almacenar y recuperar el tablero
 * como parte del estado de una partida.
 */
public class Tablero implements Serializable {

    private static final long serialVersionUID = 1l;
    private int filas;
    private int columnas;

    private Carta[][] tableroCartas;

    /**
     * Constructor que inicializa el tablero de acuerdo con el nivel de dificultad recibido.
     * Define sus dimensiones, crea la matriz de cartas y distribuye las parejas
     * de simbolos de manera aleatoria.
     * @param nivel Nivel de dificultad que determina las dimensiones y cantidad
     *              de parejas del tablero.
     */
    public Tablero(Nivel nivel){
        filas = nivel.getFilas();
        columnas = nivel.getColumnas();
        tableroCartas = new Carta[filas][columnas];
        inicializarCartas(nivel);
    }

    /**
     * Metodo encargado de generar y distribuir las cartas que conforman el tablero.
     * Selecciona aleatoriamente los simbolos disponibles, crea dos cartas por cada
     * simbolo seleccionado, mezcla el mazo y distribuye sus elementos en la matriz.
     * @param nivel Nivel de dificultad que determina la cantidad de parejas necesarias.
     * @throws IllegalStateException Si no existen suficientes simbolos disponibles
     *                               para completar el nivel seleccionado.
     */
    private void inicializarCartas(Nivel nivel){
        int parejas = nivel.getParejas();
        List<Simbolo> total = new ArrayList<>(List.of(Simbolo.values()));

        //Verificamos que existan suficientes simbolos disponibles
        if (parejas > total.size()){
            throw new IllegalStateException("No hay suficientes simbolos para cargar el nivel " + nivel.getNombre() + ".");
        }

        Collections.shuffle(total);

        List<Carta> mazo = new ArrayList<>();
        for(int i = 0; i < parejas; i++){
            Simbolo simbolo = total.get(i);
            mazo.add(new Carta(simbolo));
            mazo.add(new Carta(simbolo));
        }

        Collections.shuffle(mazo);

        //Creamos la matriz que representa la posicion en el tablero de las cartas.
        int contador = 0;
        for(int i = 0; i < filas; i++){
            for(int j = 0; j < columnas; j++){
                tableroCartas[i][j] = mazo.get(contador++);
            }
        }

    }

    /**
     * Metodo que permite consultar la cantidad de filas del tablero.
     * @return Numero de filas de la matriz.
     */
    public int getFilas() {
        return filas;
    }

    /**
     * Metodo que permite consultar la cantidad de columnas del tablero.
     * @return Numero de columnas de la matriz.
     */
    public int getColumnas() {
        return columnas;
    }

    /**
     * Metodo que permite obtener una carta a partir de su posicion en el tablero.
     * @param fila Indice de la fila donde se encuentra la carta.
     * @param columna Indice de la columna donde se encuentra la carta.
     * @return Carta ubicada en la posicion especificada.
     */
    public Carta getCarta(int fila, int columna){
        return tableroCartas[fila][columna];
    }

    /**
     * Metodo encargado de verificar la integridad del tablero de una partida guardada.
     * Comprueba que sus dimensiones correspondan al nivel seleccionado, que la matriz
     * y sus cartas se encuentren correctamente inicializadas y que no existan cartas
     * en estado VOLTEADA.
     * Finalmente, verifica que la cantidad de cartas EMPAREJADAS coincida con el
     * numero de parejas registradas en la partida.
     * @param nivel Nivel de dificultad al que debe corresponder el tablero.
     * @param parejasEncontradas Cantidad de parejas registradas como encontradas en la partida.
     * @return true si el tablero cumple todas las condiciones de integridad, false en caso contrario.
     */
    public boolean tieneGuardadoValido(Nivel nivel, int parejasEncontradas){
        if (nivel == null || filas != nivel.getFilas() || columnas != nivel.getColumnas()) {
            return false;
        }
        if (tableroCartas == null || tableroCartas.length != filas) {
            return false;
        }

        int cartasEmparejadas = 0;
        for(int f = 0; f < filas; f++){
            if(tableroCartas[f] == null || tableroCartas[f].length != columnas){
                return false;
            }
            for (int c = 0; c < columnas; c++){
                Carta carta = tableroCartas[f][c];
                if(carta == null || carta.getSimbolo() == null || carta.getEstadoCarta() == null){
                    return false;
                }
                if (carta.getEstadoCarta() == EstadoCarta.VOLTEADA){
                    return false;
                }
                if (carta.getEstadoCarta() == EstadoCarta.EMPAREJADA){
                    cartasEmparejadas++;
                }
            }
        }
        return cartasEmparejadas == parejasEncontradas*2;
    }
}

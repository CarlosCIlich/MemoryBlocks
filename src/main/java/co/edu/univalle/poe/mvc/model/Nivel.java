package co.edu.univalle.poe.mvc.model;

/**
 * Enumeracion que representa los niveles de dificultad disponibles en el juego.
 * Cada nivel establece las dimensiones del tablero y determina la cantidad
 * de parejas que el jugador debe encontrar.
 */
public enum Nivel {

    FACIL("Fácil", 2, 4),
    INTERMEDIO("Intermedio", 4, 4),
    AVANZADO("Avanzado", 4, 6);

    private String nombre;
    private int filas;
    private int columnas;

    Nivel (String nombre, int filas, int columnas){
        this.nombre = nombre;
        this.filas = filas;
        this.columnas = columnas;
    }

    public int getColumnas() {
        return columnas;
    }

    public int getFilas() {
        return filas;
    }

    public int getParejas(){
        return (filas*columnas)/2;
    }

    public String getNombre() {
        return nombre;
    }
}

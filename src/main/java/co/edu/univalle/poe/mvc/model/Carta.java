package co.edu.univalle.poe.mvc.model;

import java.io.Serializable;

public class Carta implements Serializable {

    private static final long SerialVersionUID = 1l;

    private EstadoCarta estadoCarta;
    private Simbolo simbolo;

    public Carta(Simbolo simbolo){;
        this.simbolo = simbolo;
        estadoCarta = EstadoCarta.OCULTA;
    }

    public EstadoCarta getEstadoCarta() {
        return estadoCarta;
    }

    public Simbolo getSimbolo() {
        return simbolo;
    }

    public void setVolteada(){
        estadoCarta = EstadoCarta.EMPAREJADA;
    }

    public void setOculta(){
        estadoCarta = EstadoCarta.OCULTA;
    }

    public void setEmparejada(){
        estadoCarta = EstadoCarta.EMPAREJADA;
    }
}

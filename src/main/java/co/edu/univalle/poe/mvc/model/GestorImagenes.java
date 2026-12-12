package co.edu.univalle.poe.mvc.model;

import javafx.scene.image.Image;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public class GestorImagenes {

    private static final String RUTA_SIMBOLOS = "/co/edu/univalle/poe/mvc/images/assets/animals/";
    private static final String EXTENSION_IMAGEN = ".png";
    private static final String RUTA_CARTA_OCULTA = "/co/edu/univalle/poe/mvc/images/assets/oculta.png";
    private static final String RUTA_CARTA_NAVIDAD_OCULTA = "/co/edu/univalle/poe/mvc/images/assets/ocultachristmas.png";

    private Image cartaOculta;
    private Image cartaNavidadOculta;

    private final Map<Simbolo, Image> cacheSimbolos = new EnumMap<>(Simbolo.class);
    //private final Map<SimboloChristmas, Image> cacheChristmas = new EnumMap<>(SimboloChristmas.class);

    public void cargarRecursosIniciales(){
        for (Simbolo simbolo : Simbolo.values()) {
            String ruta = RUTA_SIMBOLOS + simbolo.name().toLowerCase(Locale.ROOT) + EXTENSION_IMAGEN;
            cacheSimbolos.put(simbolo, cargarDesdeRecurso(ruta));
        }
        cartaOculta = cargarDesdeRecurso(RUTA_CARTA_OCULTA);
        cartaNavidadOculta = cargarDesdeRecurso(RUTA_CARTA_NAVIDAD_OCULTA);
    }

    private Image cargarDesdeRecurso(String ruta){
        try(InputStream flujo = getClass().getResourceAsStream(ruta)){
            if(flujo == null) {
                throw new IllegalStateException("No se encontro la imagen: " + ruta);
            }
            return new Image(flujo);
        } catch (IOException e) {
            throw new RuntimeException("Error al cargar la imagen: " + ruta, e);
        }
    }

    public Image getImage(Simbolo simbolo){
        Image imagen = cacheSimbolos.get(simbolo);
        if (imagen == null){
            throw new IllegalStateException("Imagenes principales no cargadas para: " + simbolo);
        }
        return imagen;
    }

    public Image getCartaOculta(){
        if (cartaOculta == null) {
            throw new IllegalStateException("La imagen de carta oculta no ha sido cargada.");
        }
        return cartaOculta;
    }

    public Image getCartaNavidadOculta(){
        if (cartaNavidadOculta == null) {
            throw new IllegalStateException("La imagen de carta oculta no ha sido cargada.");
        }
        return cartaNavidadOculta;
    }

}

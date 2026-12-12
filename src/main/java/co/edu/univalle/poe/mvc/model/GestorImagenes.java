package co.edu.univalle.poe.mvc.model;

import javafx.scene.image.Image;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public class GestorImagenes {

    private static final String RUTA_SIMBOLOS = "/co/edu/univalle/poe/mvc/images/assets/animals/";
    private static final String RUTA_SIMBOLOS_NAVIDAD = "/co/edu/univalle/poe/mvc/images/assets/christmas/";
    private static final String EXTENSION_IMAGEN = ".png";
    private static final String RUTA_CARTA_OCULTA = "/co/edu/univalle/poe/mvc/images/assets/oculta.png";
    private static final String RUTA_CARTA_NAVIDAD_OCULTA = "/co/edu/univalle/poe/mvc/images/assets/ocultachristmas.png";

    private Image cartaOculta;
    private Image cartaNavidadOculta;

    private final Map<Simbolo, Image> cacheSimbolos = new EnumMap<>(Simbolo.class);
    private final Map<Simbolo, Image> cacheNavidad = new EnumMap<>(Simbolo.class);

    public void cargarRecursosIniciales(){
        cargarCatalogo(RUTA_SIMBOLOS, cacheSimbolos);
        cartaOculta = cargarDesdeRecurso(RUTA_CARTA_OCULTA);
        cartaNavidadOculta = cargarDesdeRecurso(RUTA_CARTA_NAVIDAD_OCULTA);
    }

    public void cargarRecursosNavidad(){
        if(cacheNavidad.size() == Simbolo.values().length && cartaNavidadOculta != null){
            return;
        }
        cargarCatalogo(RUTA_SIMBOLOS_NAVIDAD, cacheNavidad);
    }

    private void cargarCatalogo(String rutaBase, Map<Simbolo, Image> destino) {
        for (Simbolo simbolo : Simbolo.values()) {
            String ruta = rutaBase + simbolo.name().toLowerCase(Locale.ROOT) + EXTENSION_IMAGEN;
            destino.put(simbolo, cargarDesdeRecurso(ruta));
        }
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

    public Image getImage(Simbolo simbolo, boolean modoNavidad) {
        Map<Simbolo, Image> cache = modoNavidad ? cacheNavidad : cacheSimbolos;
        Image imagen = cache.get(simbolo);
        if (imagen == null) {
            throw new IllegalStateException("Imagen no cargada para: " + simbolo
                    + (modoNavidad ? " (modo Navidad)" : " (modo normal)"));
        }
        return imagen;
    }

    public Image getCartaOculta(boolean modoNavidad) {
    Image imagen = modoNavidad ? cartaNavidadOculta : cartaOculta;
        if (cartaOculta == null) {
            throw new IllegalStateException("La imagen de carta oculta no ha sido cargada.");
        }
        return imagen;
    }


}

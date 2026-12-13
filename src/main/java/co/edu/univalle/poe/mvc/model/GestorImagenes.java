package co.edu.univalle.poe.mvc.model;

import javafx.scene.image.Image;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Clase encargada de gestionar la carga y almacenamiento de los recursos graficos
 * utilizados en las cartas del juego.
 * Administra dos catalogos de imagenes, correspondientes al modo normal y al modo
 * navideño, utilizando estructuras de cache para facilitar su acceso y reutilizacion.
 */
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

    /**
     * Metodo encargado de cargar los recursos graficos iniciales del juego.
     * Carga el catalogo de animales, la imagen de carta oculta del modo normal
     * y la imagen de carta oculta correspondiente al modo navideño.
     */
    public void cargarRecursosIniciales(){
        cargarCatalogo(RUTA_SIMBOLOS, cacheSimbolos);
        cartaOculta = cargarDesdeRecurso(RUTA_CARTA_OCULTA);
        cartaNavidadOculta = cargarDesdeRecurso(RUTA_CARTA_NAVIDAD_OCULTA);
    }

    /**
     * Metodo encargado de cargar el catalogo de imagenes correspondiente al modo navideño.
     * Verifica previamente si los recursos ya se encuentran almacenados en cache para
     * evitar realizar cargas innecesarias.
     */
    public void cargarRecursosNavidad(){
        if(cacheNavidad.size() == Simbolo.values().length && cartaNavidadOculta != null){
            return;
        }
        cargarCatalogo(RUTA_SIMBOLOS_NAVIDAD, cacheNavidad);
    }

    /**
     * Metodo auxiliar que carga todas las imagenes asociadas a los simbolos del juego.
     * Construye la ruta de cada recurso a partir del nombre del simbolo y almacena
     * las imagenes obtenidas en el mapa de destino.
     * @param rutaBase Directorio donde se encuentran almacenadas las imagenes.
     * @param destino Mapa donde se almacenaran las imagenes cargadas.
     */
    private void cargarCatalogo(String rutaBase, Map<Simbolo, Image> destino) {
        for (Simbolo simbolo : Simbolo.values()) {
            String ruta = rutaBase + simbolo.name().toLowerCase(Locale.ROOT) + EXTENSION_IMAGEN;
            destino.put(simbolo, cargarDesdeRecurso(ruta));
        }
    }

    /**
     * Metodo auxiliar encargado de cargar una imagen a partir de la ruta de un recurso.
     * Utiliza un flujo de entrada para acceder al archivo y construir el objeto Image.
     * @param ruta Ruta del recurso grafico que se desea cargar.
     * @return Imagen obtenida a partir del recurso especificado.
     * @throws IllegalStateException Si no se encuentra el recurso en la ruta indicada.
     * @throws RuntimeException Si ocurre un error durante la lectura de la imagen.
     */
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

    /**
     * Metodo encargado de obtener la imagen asociada a un simbolo determinado.
     * Selecciona el catalogo correspondiente segun el modo de juego activo y recupera
     * la imagen almacenada en cache.
     * @param simbolo Simbolo cuya imagen se desea obtener.
     * @param modoNavidad Indica si se debe utilizar el catalogo del modo navideño.
     * @return Imagen correspondiente al simbolo solicitado.
     * @throws IllegalStateException Si la imagen solicitada no se encuentra cargada.
     */
    public Image getImage(Simbolo simbolo, boolean modoNavidad) {
        Map<Simbolo, Image> cache = modoNavidad ? cacheNavidad : cacheSimbolos;
        Image imagen = cache.get(simbolo);
        if (imagen == null) {
            throw new IllegalStateException("Imagen no cargada para: " + simbolo
                    + (modoNavidad ? " (modo Navidad)" : " (modo normal)"));
        }
        return imagen;
    }

    /**
     * Metodo encargado de obtener la imagen correspondiente a una carta oculta.
     * Selecciona la imagen adecuada segun el modo de juego activo.
     * @param modoNavidad Indica si se debe utilizar la imagen de carta oculta navideña.
     * @return Imagen correspondiente a la carta oculta.
     * @throws IllegalStateException Si la imagen solicitada no ha sido cargada.
     */
    public Image getCartaOculta(boolean modoNavidad) {
    Image imagen = modoNavidad ? cartaNavidadOculta : cartaOculta;
        if (imagen == null) {
            throw new IllegalStateException("La imagen de carta oculta no ha sido cargada.");
        }
        return imagen;
    }


}

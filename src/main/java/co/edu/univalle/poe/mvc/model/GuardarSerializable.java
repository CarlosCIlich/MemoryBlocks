package co.edu.univalle.poe.mvc.model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Clase encargada de gestionar la persistencia de objetos mediante serialización.
 * Permite guardar objetos serializables en un archivo binario y recuperar su
 * contenido posteriormente, verificando que corresponda al tipo esperado.
 */
public class GuardarSerializable {

    private static final Path RUTA_RECORD = Path.of(
            "src", "main", "java",
            "co", "edu", "univalle", "poe", "mvc", "model",
            "guardadoSerializado.ser"
    );

    /**
     * Metodo encargado de serializar y almacenar un objeto en el archivo binario.
     * Utiliza ObjectOutputStream para convertir el objeto en una secuencia de bytes
     * que posteriormente se escribe en el archivo especificado.
     *
     * @param objeto Objeto serializable que se desea almacenar.
     * @throws RuntimeException Si ocurre un error durante la escritura del archivo.
     */
    public void serializarObjeto(Serializable objeto){
        try(ObjectOutputStream escritor = new ObjectOutputStream(Files.newOutputStream(RUTA_RECORD))){
            escritor.writeObject(objeto);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar la partida.", e);
        }
    }

    /**
     * Metodo encargado de recuperar y deserializar un objeto almacenado en el archivo binario.
     * Verifica que el archivo exista y que el objeto recuperado corresponda al tipo solicitado.
     * Utiliza genericos para permitir recuperar diferentes tipos de objetos serializables.
     *
     * @param <T> Tipo de objeto serializable que se desea recuperar.
     * @param tipo Clase correspondiente al tipo de objeto esperado.
     * @return Un Optional que contiene el objeto recuperado si existe y corresponde al tipo
     *         solicitado, o un Optional vacio si el archivo no existe.
     * @throws IllegalStateException Si el objeto almacenado no corresponde al tipo esperado.
     * @throws RuntimeException Si ocurre un error durante la lectura o recuperacion del objeto.
     */
    public <T extends Serializable> Optional<T> deserializarObjeto(Class<T> tipo){

        if(!Files.exists(RUTA_RECORD)){
            return Optional.empty();
        }

        try(ObjectInputStream lector = new ObjectInputStream(Files.newInputStream(RUTA_RECORD))){
            Object objeto = lector.readObject();
            if(tipo.isInstance(objeto)){
                return Optional.of(tipo.cast(objeto));
            }
            throw new IllegalStateException("El archivo contiene un tipo de objeto inesperado.");
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("No se pudo recuperar la partida.", e);
        }
    }

    /**
     * Metodo que verifica si existe un archivo con una partida previamente guardada.
     *
     * @return true si el archivo de guardado existe, false en caso contrario.
     */
    public boolean existePartidaGuardada(){
        return Files.exists(RUTA_RECORD);
    }

}

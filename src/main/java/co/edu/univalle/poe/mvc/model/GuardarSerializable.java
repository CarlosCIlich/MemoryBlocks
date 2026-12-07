package co.edu.univalle.poe.mvc.model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class GuardarSerializable {

    private static final Path RUTA_RECORD = Path.of(
            "src", "main", "java",
            "co", "edu", "univalle", "poe", "mvc", "model",
            "guardadoSerializado.ser"
    );

    public void serializarObjeto(Serializable objeto){
        try(ObjectOutputStream escritor = new ObjectOutputStream(Files.newOutputStream(RUTA_RECORD))){
            escritor.writeObject(objeto);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar la partida.", e);
        }
    }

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

    public boolean existePartidaGuardada(){
        return Files.exists(RUTA_RECORD);
    }

}

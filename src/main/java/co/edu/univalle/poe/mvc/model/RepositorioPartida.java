package co.edu.univalle.poe.mvc.model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class RepositorioPartida {

    private final Path archivo = Path.of("partida.dat");
    private final Path temporal = Path.of("partida.dat.temp");

    public void guardar(EstadoPartida estado) throws PartidaException {
        
        try {
            try(ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temporal))) {
                out.writeObject(estado);
            }
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);

        } catch (Exception e) {
            throw new PartidaException("No se pudo guardar la partida", e);
        }
    }

    public EstadoPartida cargar() throws PartidaException {
        if (!Files.exists(archivo)) {
            throw new PartidaException("No hay una partida guardada");
        }

        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(archivo))) {

            Object obj = in.readObject();

            if (obj instanceof EstadoPartida estado && estado.esValido()) {
                return estado;
            }

            throw new PartidaException("El archivo no contiene una partida válida");
            
        } catch (IOException | ClassNotFoundException e) {
            throw new PartidaException("No se pudo leer la partida", e);
        }
    }

}

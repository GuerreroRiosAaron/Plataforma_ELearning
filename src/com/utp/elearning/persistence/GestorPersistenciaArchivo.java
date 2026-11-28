package com.utp.elearning.persistence;

import com.utp.elearning.exception.PersistenciaException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class GestorPersistenciaArchivo {

    private static final String RUTA_DEFECTO = "datos_elearning.dat";
    private final String rutaArchivo;

    public GestorPersistenciaArchivo() {
        this(RUTA_DEFECTO);
    }

    public GestorPersistenciaArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public boolean existeArchivo() {
        File archivo = new File(rutaArchivo);
        return archivo.exists() && archivo.isFile();
    }

    public void guardar(RepositorioPlataforma repositorio) throws PersistenciaException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(rutaArchivo))) {
            oos.writeObject(repositorio);
        } catch (IOException ex) {
            throw new PersistenciaException("Error al guardar los datos en el archivo: " + rutaArchivo, ex);
        }
    }

    public RepositorioPlataforma cargar() throws PersistenciaException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(rutaArchivo))) {
            Object obj = ois.readObject();
            if (!(obj instanceof RepositorioPlataforma)) {
                throw new PersistenciaException("El archivo de datos no tiene un formato válido.");
            }
            return (RepositorioPlataforma) obj;
        } catch (IOException | ClassNotFoundException ex) {
            throw new PersistenciaException("Error al leer los datos desde el archivo: " + rutaArchivo, ex);
        }
    }

    public void eliminarArchivo() throws PersistenciaException {
        File archivo = new File(rutaArchivo);
        if (archivo.exists() && !archivo.delete()) {
            throw new PersistenciaException("No se pudo eliminar el archivo de datos: " + rutaArchivo);
        }
    }
}

package com.utp.elearning.model.contenido;

import com.utp.elearning.exception.ContenidoInvalidoException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Leaf (Hoja) del patrón Composite y ConcreteProduct del patrón Factory Method.
 */
public class Leccion implements ComponenteCurso {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String titulo;
    private final String tipoMultimedia;
    private final int duracionMinutos;
    private final String contenido;

    public Leccion(String titulo, String tipoMultimedia, int duracionMinutos, String contenido)
            throws ContenidoInvalidoException {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new ContenidoInvalidoException("El título de la lección es obligatorio.");
        }
        if (duracionMinutos <= 0) {
            throw new ContenidoInvalidoException("La duración de la lección debe ser mayor a 0 minutos.");
        }
        this.id = UUID.randomUUID().toString();
        this.titulo = titulo.trim();
        this.tipoMultimedia = (tipoMultimedia == null || tipoMultimedia.trim().isEmpty())
                ? "Lectura"
                : tipoMultimedia.trim();
        this.duracionMinutos = duracionMinutos;
        this.contenido = (contenido == null || contenido.trim().isEmpty())
                ? "Contenido multimedia de la lección."
                : contenido.trim();
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getTitulo() {
        return titulo;
    }

    public String getTipoMultimedia() {
        return tipoMultimedia;
    }

    public String getContenido() {
        return contenido;
    }

    @Override
    public String getTipo() {
        return "Lección";
    }

    @Override
    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    @Override
    public int contarElementos() {
        return 1;
    }

    @Override
    public List<ComponenteCurso> obtenerHijos() {
        return Collections.emptyList();
    }

    @Override
    public String obtenerResumen() {
        return String.format("[%s - %s] %s (%d min)", getTipo(), tipoMultimedia, titulo, duracionMinutos);
    }

    @Override
    public ComponenteCurso duplicar() {
        try {
            return new Leccion(this.titulo, this.tipoMultimedia, this.duracionMinutos, this.contenido);
        } catch (ContenidoInvalidoException e) {
            throw new IllegalStateException("Error al duplicar lección.", e);
        }
    }

    @Override
    public String toString() {
        return obtenerResumen();
    }
}

package com.utp.elearning.model.contenido;

import com.utp.elearning.exception.ContenidoInvalidoException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Composite intermedio: agrupa Lecciones y Exámenes.
 */
public class Modulo implements ComponenteCurso {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String titulo;
    private final List<ComponenteCurso> componentes;

    public Modulo(String titulo) throws ContenidoInvalidoException {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new ContenidoInvalidoException("El título del módulo es obligatorio.");
        }
        this.id = UUID.randomUUID().toString();
        this.titulo = titulo.trim();
        this.componentes = new ArrayList<>();
    }

    public void agregarComponente(ComponenteCurso componente) throws ContenidoInvalidoException {
        if (componente == null) {
            throw new ContenidoInvalidoException("El componente a agregar no puede ser nulo.");
        }
        if (componente instanceof Curso) {
            throw new ContenidoInvalidoException("Un módulo no puede contener un curso completo.");
        }
        componentes.add(componente);
    }

    public void eliminarComponente(ComponenteCurso componente) {
        componentes.remove(componente);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getTitulo() {
        return titulo;
    }

    @Override
    public String getTipo() {
        return "Módulo";
    }

    @Override
    public int getDuracionMinutos() {
        int total = 0;
        for (ComponenteCurso c : componentes) {
            total += c.getDuracionMinutos();
        }
        return total;
    }

    @Override
    public int contarElementos() {
        int total = 0;
        for (ComponenteCurso c : componentes) {
            total += c.contarElementos();
        }
        return total;
    }

    @Override
    public List<ComponenteCurso> obtenerHijos() {
        return Collections.unmodifiableList(componentes);
    }

    @Override
    public String obtenerResumen() {
        return String.format("Módulo: %s (%d elementos, %d min)",
                titulo, contarElementos(), getDuracionMinutos());
    }

    @Override
    public ComponenteCurso duplicar() {
        try {
            Modulo copia = new Modulo(this.titulo);
            for (ComponenteCurso hijo : this.componentes) {
                copia.agregarComponente(hijo.duplicar());
            }
            return copia;
        } catch (ContenidoInvalidoException e) {
            throw new IllegalStateException("Error al duplicar módulo.", e);
        }
    }

    @Override
    public String toString() {
        return obtenerResumen();
    }
}

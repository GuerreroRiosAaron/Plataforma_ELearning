package com.utp.elearning.model.contenido;

import com.utp.elearning.exception.ContenidoInvalidoException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Leaf (Hoja) evaluable del patrón Composite y ConcreteProduct del Factory Method.
 */
public class Examen implements ComponenteCurso {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String titulo;
    private final int duracionMinutos;
    private final double puntajeMaximo;
    private final String pregunta;
    private final List<String> opciones;
    private final int indiceRespuestaCorrecta;

    public Examen(String titulo, int duracionMinutos, double puntajeMaximo,
                  String pregunta, List<String> opciones, int indiceRespuestaCorrecta)
            throws ContenidoInvalidoException {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new ContenidoInvalidoException("El título del examen es obligatorio.");
        }
        if (duracionMinutos <= 0) {
            throw new ContenidoInvalidoException("La duración del examen debe ser mayor a 0 minutos.");
        }
        if (puntajeMaximo <= 0 || puntajeMaximo > 20) {
            throw new ContenidoInvalidoException("El puntaje máximo debe estar entre 1 y 20.");
        }
        if (pregunta == null || pregunta.trim().isEmpty()) {
            throw new ContenidoInvalidoException("La pregunta del examen es obligatoria.");
        }
        if (opciones == null || opciones.size() < 2) {
            throw new ContenidoInvalidoException("El examen debe tener al menos 2 opciones de respuesta.");
        }
        if (indiceRespuestaCorrecta < 0 || indiceRespuestaCorrecta >= opciones.size()) {
            throw new ContenidoInvalidoException("El índice de la respuesta correcta está fuera de rango.");
        }
        this.id = UUID.randomUUID().toString();
        this.titulo = titulo.trim();
        this.duracionMinutos = duracionMinutos;
        this.puntajeMaximo = puntajeMaximo;
        this.pregunta = pregunta.trim();
        this.opciones = new ArrayList<>(opciones);
        this.indiceRespuestaCorrecta = indiceRespuestaCorrecta;
    }

    public double evaluar(int indiceSeleccionado) throws ContenidoInvalidoException {
        if (indiceSeleccionado < 0 || indiceSeleccionado >= opciones.size()) {
            throw new ContenidoInvalidoException("Debe seleccionar una opción válida para responder.");
        }
        return indiceSeleccionado == indiceRespuestaCorrecta ? puntajeMaximo : 0.0;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getTitulo() {
        return titulo;
    }

    public double getPuntajeMaximo() {
        return puntajeMaximo;
    }

    public String getPregunta() {
        return pregunta;
    }

    public List<String> getOpciones() {
        return Collections.unmodifiableList(opciones);
    }

    public int getIndiceRespuestaCorrecta() {
        return indiceRespuestaCorrecta;
    }

    @Override
    public String getTipo() {
        return "Examen";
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
        return String.format("[Examen] %s (%d min | Máx: %.1f pts)", titulo, duracionMinutos, puntajeMaximo);
    }

    @Override
    public ComponenteCurso duplicar() {
        try {
            return new Examen(this.titulo, this.duracionMinutos, this.puntajeMaximo,
                    this.pregunta, this.opciones, this.indiceRespuestaCorrecta);
        } catch (ContenidoInvalidoException e) {
            throw new IllegalStateException("Error al duplicar examen.", e);
        }
    }

    @Override
    public String toString() {
        return obtenerResumen();
    }
}

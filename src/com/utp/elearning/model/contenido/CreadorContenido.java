package com.utp.elearning.model.contenido;

import com.utp.elearning.exception.ContenidoInvalidoException;
import java.util.ArrayList;
import java.util.List;

/**
 * Creator abstracto del patrón Factory Method.
 */
public abstract class CreadorContenido {

    /**
     * Flujo común de creación que delega la instanciación al Factory Method.
     */
    public final ComponenteCurso procesarCreacion(Parametros parametros) throws ContenidoInvalidoException {
        if (parametros == null) {
            throw new ContenidoInvalidoException("Los parámetros de creación no pueden ser nulos.");
        }
        if (parametros.getTitulo() == null || parametros.getTitulo().trim().isEmpty()) {
            throw new ContenidoInvalidoException("El título del elemento educativo no puede estar vacío.");
        }
        return crear(parametros);
    }

    /**
     * Factory Method que implementará cada creador concreto.
     */
    protected abstract ComponenteCurso crear(Parametros parametros) throws ContenidoInvalidoException;

    /**
     * Objeto de parámetros para mantener una firma uniforme en todas las fábricas.
     */
    public static class Parametros {

        private String codigo;
        private String titulo;
        private String descripcion;
        private String ciclo;
        private String nombreDocente;
        private String tipoMultimedia;
        private int duracionMinutos;
        private String contenidoTexto;
        private double puntajeMaximo;
        private String pregunta;
        private List<String> opciones;
        private int indiceRespuestaCorrecta;

        private Parametros() {
        }

        public static Parametros paraCurso(String codigo, String titulo, String descripcion,
                                           String ciclo, String nombreDocente) {
            Parametros p = new Parametros();
            p.codigo = codigo;
            p.titulo = titulo;
            p.descripcion = descripcion;
            p.ciclo = ciclo;
            p.nombreDocente = nombreDocente;
            return p;
        }

        public static Parametros paraLeccion(String titulo, String tipoMultimedia,
                                             int duracionMinutos, String contenidoTexto) {
            Parametros p = new Parametros();
            p.titulo = titulo;
            p.tipoMultimedia = tipoMultimedia;
            p.duracionMinutos = duracionMinutos;
            p.contenidoTexto = contenidoTexto;
            return p;
        }

        public static Parametros paraExamen(String titulo, int duracionMinutos, double puntajeMaximo,
                                            String pregunta, List<String> opciones, int indiceRespuestaCorrecta) {
            Parametros p = new Parametros();
            p.titulo = titulo;
            p.duracionMinutos = duracionMinutos;
            p.puntajeMaximo = puntajeMaximo;
            p.pregunta = pregunta;
            p.opciones = opciones == null ? new ArrayList<>() : new ArrayList<>(opciones);
            p.indiceRespuestaCorrecta = indiceRespuestaCorrecta;
            return p;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getTitulo() {
            return titulo;
        }

        public String getDescripcion() {
            return descripcion;
        }

        public String getCiclo() {
            return ciclo;
        }

        public String getNombreDocente() {
            return nombreDocente;
        }

        public String getTipoMultimedia() {
            return tipoMultimedia;
        }

        public int getDuracionMinutos() {
            return duracionMinutos;
        }

        public String getContenidoTexto() {
            return contenidoTexto;
        }

        public double getPuntajeMaximo() {
            return puntajeMaximo;
        }

        public String getPregunta() {
            return pregunta;
        }

        public List<String> getOpciones() {
            return opciones;
        }

        public int getIndiceRespuestaCorrecta() {
            return indiceRespuestaCorrecta;
        }
    }
}

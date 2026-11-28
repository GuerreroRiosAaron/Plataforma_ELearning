package com.utp.elearning.model.contenido;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.model.notificacion.Notificacion;
import com.utp.elearning.model.notificacion.Observador;
import com.utp.elearning.model.notificacion.SujetoNotificacion;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Composite raíz (contiene módulos), ConcretePrototype y ConcreteSubject (Observer).
 */
public class Curso implements ComponenteCurso, PrototipoCurso, SujetoNotificacion {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String codigo;
    private String titulo;
    private String descripcion;
    private String ciclo;
    private String nombreDocente;
    private final List<Modulo> modulos;
    private final List<Observador> observadores;
    private final Map<String, Double> calificacionesFinales;

    public Curso(String codigo, String titulo, String descripcion, String ciclo, String nombreDocente)
            throws ContenidoInvalidoException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ContenidoInvalidoException("El código del curso es obligatorio.");
        }
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new ContenidoInvalidoException("El título del curso es obligatorio.");
        }
        if (ciclo == null || ciclo.trim().isEmpty()) {
            throw new ContenidoInvalidoException("El ciclo académico es obligatorio.");
        }
        this.id = UUID.randomUUID().toString();
        this.codigo = codigo.trim().toUpperCase();
        this.titulo = titulo.trim();
        this.descripcion = descripcion == null ? "" : descripcion.trim();
        this.ciclo = ciclo.trim();
        this.nombreDocente = (nombreDocente == null || nombreDocente.trim().isEmpty())
                ? "Docente Asignado"
                : nombreDocente.trim();
        this.modulos = new ArrayList<>();
        this.observadores = new ArrayList<>();
        this.calificacionesFinales = new HashMap<>();
    }

    public void agregarModulo(Modulo modulo) throws ContenidoInvalidoException {
        if (modulo == null) {
            throw new ContenidoInvalidoException("El módulo no puede ser nulo.");
        }
        modulos.add(modulo);
    }

    public void publicarNuevoContenido(Modulo modulo, ComponenteCurso nuevoElemento)
            throws ContenidoInvalidoException {
        if (modulo == null || !modulos.contains(modulo)) {
            throw new ContenidoInvalidoException("El módulo seleccionado no pertenece a este curso.");
        }
        modulo.agregarComponente(nuevoElemento);
        notificarObservadores(new Notificacion(
                this.titulo + " (" + this.ciclo + ")",
                "Nuevo contenido agregado en '" + modulo.getTitulo() + "': " + nuevoElemento.getTitulo(),
                null
        ));
    }

    public void registrarCalificacionFinal(String idEstudiante, double nota)
            throws ContenidoInvalidoException {
        if (idEstudiante == null || idEstudiante.trim().isEmpty()) {
            throw new ContenidoInvalidoException("ID de estudiante inválido.");
        }
        if (nota < 0 || nota > 20) {
            throw new ContenidoInvalidoException("La calificación debe estar entre 0 y 20.");
        }
        calificacionesFinales.put(idEstudiante, nota);
        notificarObservadores(new Notificacion(
                this.titulo + " (" + this.ciclo + ")",
                String.format("El docente publicó tu calificación final: %.2f / 20", nota),
                idEstudiante
        ));
    }

    public Double getCalificacionFinal(String idEstudiante) {
        return calificacionesFinales.get(idEstudiante);
    }

    // --- Implementación de Composite ---
    @Override
    public String getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    @Override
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

    @Override
    public String getTipo() {
        return "Curso";
    }

    @Override
    public int getDuracionMinutos() {
        int total = 0;
        for (Modulo m : modulos) {
            total += m.getDuracionMinutos();
        }
        return total;
    }

    @Override
    public int contarElementos() {
        int total = 0;
        for (Modulo m : modulos) {
            total += m.contarElementos();
        }
        return total;
    }

    @Override
    public List<ComponenteCurso> obtenerHijos() {
        return Collections.unmodifiableList(new ArrayList<>(modulos));
    }

    public List<Modulo> getModulos() {
        return Collections.unmodifiableList(modulos);
    }

    @Override
    public String obtenerResumen() {
        return String.format("[%s] %s - Ciclo %s | Docente: %s | %d módulos | %d elementos | %d min",
                codigo, titulo, ciclo, nombreDocente, modulos.size(), contarElementos(), getDuracionMinutos());
    }

    // --- Implementación de Prototype (Copia profunda de contenido, ciclo nuevo sin inscritos) ---
    @Override
    public Curso clonarParaNuevoCiclo(String nuevoCiclo) throws ContenidoInvalidoException {
        if (nuevoCiclo == null || nuevoCiclo.trim().isEmpty()) {
            throw new ContenidoInvalidoException("Debe indicar el nombre del nuevo ciclo para clonar.");
        }
        Curso clon = new Curso(this.codigo, this.titulo, this.descripcion, nuevoCiclo.trim(), this.nombreDocente);
        for (Modulo moduloOriginal : this.modulos) {
            Modulo moduloClonado = (Modulo) moduloOriginal.duplicar();
            clon.agregarModulo(moduloClonado);
        }
        return clon;
    }

    @Override
    public ComponenteCurso duplicar() {
        try {
            return clonarParaNuevoCiclo(this.ciclo + " (Copia)");
        } catch (ContenidoInvalidoException e) {
            throw new IllegalStateException("Error al duplicar curso.", e);
        }
    }

    // --- Implementación de Observer (SujetoNotificacion) ---
    @Override
    public void agregarObservador(Observador observador) {
        if (observador == null) {
            return;
        }
        for (Observador existente : observadores) {
            if (existente.getIdObservador().equals(observador.getIdObservador())) {
                return;
            }
        }
        observadores.add(observador);
    }

    @Override
    public void eliminarObservador(Observador observador) {
        if (observador == null) {
            return;
        }
        observadores.removeIf(o -> o.getIdObservador().equals(observador.getIdObservador()));
    }

    @Override
    public void notificarObservadores(Notificacion notificacion) {
        for (Observador observador : new ArrayList<>(observadores)) {
            observador.actualizar(notificacion);
        }
    }

    public int getCantidadObservadores() {
        return observadores.size();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", codigo, titulo, ciclo);
    }
}

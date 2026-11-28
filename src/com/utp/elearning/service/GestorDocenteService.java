package com.utp.elearning.service;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.exception.CursoNoEncontradoException;
import com.utp.elearning.exception.PersistenciaException;
import com.utp.elearning.model.contenido.CreadorContenido;
import com.utp.elearning.model.contenido.CreadorCurso;
import com.utp.elearning.model.contenido.CreadorExamen;
import com.utp.elearning.model.contenido.CreadorLeccion;
import com.utp.elearning.model.contenido.Curso;
import com.utp.elearning.model.contenido.Examen;
import com.utp.elearning.model.contenido.Leccion;
import com.utp.elearning.model.contenido.Modulo;
import com.utp.elearning.model.progreso.ProgresoCurso;
import com.utp.elearning.model.usuario.Docente;
import com.utp.elearning.model.usuario.Estudiante;
import com.utp.elearning.persistence.GestorPersistenciaArchivo;
import com.utp.elearning.persistence.RepositorioPlataforma;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio del Docente: coordina Factory Method, Prototype, Composite, Observer y Persistencia.
 */
public class GestorDocenteService {

    private final RepositorioPlataforma repositorio;
    private final GestorPersistenciaArchivo persistencia;
    private final CreadorContenido creadorCurso;
    private final CreadorContenido creadorLeccion;
    private final CreadorContenido creadorExamen;

    public GestorDocenteService(RepositorioPlataforma repositorio, GestorPersistenciaArchivo persistencia) {
        this.repositorio = repositorio;
        this.persistencia = persistencia;
        this.creadorCurso = new CreadorCurso();
        this.creadorLeccion = new CreadorLeccion();
        this.creadorExamen = new CreadorExamen();
    }

    public List<Curso> listarTodosLosCursos() {
        return repositorio.listarCursos();
    }

    public List<Docente> listarDocentes() {
        return repositorio.listarDocentes();
    }

    public List<Estudiante> listarEstudiantesInscritos(String idCurso) throws CursoNoEncontradoException {
        obtenerCursoValido(idCurso);
        List<Estudiante> inscritos = new ArrayList<>();
        for (Estudiante e : repositorio.listarEstudiantes()) {
            if (e.estaInscritoEn(idCurso)) {
                inscritos.add(e);
            }
        }
        return inscritos;
    }

    public Curso crearCurso(String codigo, String titulo, String descripcion, String ciclo, String nombreDocente)
            throws ContenidoInvalidoException, PersistenciaException {
        Curso nuevo = (Curso) creadorCurso.procesarCreacion(
                CreadorContenido.Parametros.paraCurso(codigo, titulo, descripcion, ciclo, nombreDocente)
        );
        repositorio.agregarCurso(nuevo);
        persistencia.guardar(repositorio);
        return nuevo;
    }

    public Modulo agregarModuloACurso(String idCurso, String tituloModulo)
            throws CursoNoEncontradoException, ContenidoInvalidoException, PersistenciaException {
        Curso curso = obtenerCursoValido(idCurso);
        Modulo modulo = new Modulo(tituloModulo);
        curso.agregarModulo(modulo);
        persistencia.guardar(repositorio);
        return modulo;
    }

    public Leccion agregarLeccionAModulo(String idCurso, String idModulo, String titulo,
                                         String tipoMultimedia, int duracionMinutos, String contenido)
            throws CursoNoEncontradoException, ContenidoInvalidoException, PersistenciaException {
        Curso curso = obtenerCursoValido(idCurso);
        Modulo modulo = buscarModuloValido(curso, idModulo);

        Leccion leccion = (Leccion) creadorLeccion.procesarCreacion(
                CreadorContenido.Parametros.paraLeccion(titulo, tipoMultimedia, duracionMinutos, contenido)
        );
        curso.publicarNuevoContenido(modulo, leccion); // Dispara Observer
        persistencia.guardar(repositorio);
        return leccion;
    }

    public Examen agregarExamenAModulo(String idCurso, String idModulo, String titulo, int duracionMinutos,
                                       double puntajeMax, String pregunta, List<String> opciones, int respuestaCorrecta)
            throws CursoNoEncontradoException, ContenidoInvalidoException, PersistenciaException {
        Curso curso = obtenerCursoValido(idCurso);
        Modulo modulo = buscarModuloValido(curso, idModulo);

        Examen examen = (Examen) creadorExamen.procesarCreacion(
                CreadorContenido.Parametros.paraExamen(
                        titulo, duracionMinutos, puntajeMax, pregunta, opciones, respuestaCorrecta
                )
        );
        curso.publicarNuevoContenido(modulo, examen); // Dispara Observer
        persistencia.guardar(repositorio);
        return examen;
    }

    public Curso clonarCursoParaNuevoCiclo(String idCursoOrigen, String nuevoCiclo)
            throws CursoNoEncontradoException, ContenidoInvalidoException, PersistenciaException {
        Curso original = obtenerCursoValido(idCursoOrigen);
        Curso clon = original.clonarParaNuevoCiclo(nuevoCiclo); // Patrón Prototype
        repositorio.agregarCurso(clon);
        persistencia.guardar(repositorio);
        return clon;
    }

    public void calificarEstudianteEnCurso(String idCurso, String idEstudiante, double nota)
            throws CursoNoEncontradoException, ContenidoInvalidoException, PersistenciaException {
        Curso curso = obtenerCursoValido(idCurso);
        Estudiante est = repositorio.buscarEstudiantePorId(idEstudiante);
        if (est == null || !est.estaInscritoEn(idCurso)) {
            throw new ContenidoInvalidoException("El estudiante no está inscrito en este curso.");
        }
        curso.registrarCalificacionFinal(idEstudiante, nota); // Dispara Observer
        ProgresoCurso progreso = repositorio.obtenerOCrearProgreso(idEstudiante, idCurso);
        progreso.registrarNota(nota);
        persistencia.guardar(repositorio);
    }

    public ProgresoCurso obtenerProgresoEstudiante(String idEstudiante, String idCurso) {
        return repositorio.buscarProgreso(idEstudiante, idCurso);
    }

    private Curso obtenerCursoValido(String idCurso) throws CursoNoEncontradoException {
        Curso curso = repositorio.buscarCursoPorId(idCurso);
        if (curso == null) {
            throw new CursoNoEncontradoException("Curso no encontrado con ID: " + idCurso);
        }
        return curso;
    }

    private Modulo buscarModuloValido(Curso curso, String idModulo) throws ContenidoInvalidoException {
        for (Modulo m : curso.getModulos()) {
            if (m.getId().equals(idModulo)) {
                return m;
            }
        }
        throw new ContenidoInvalidoException("El módulo seleccionado no existe en el curso.");
    }
}

package com.utp.elearning.service;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.exception.CursoNoEncontradoException;
import com.utp.elearning.exception.InscripcionDuplicadaException;
import com.utp.elearning.exception.PersistenciaException;
import com.utp.elearning.exception.ProgresoNoDisponibleException;
import com.utp.elearning.model.contenido.ComponenteCurso;
import com.utp.elearning.model.contenido.Curso;
import com.utp.elearning.model.contenido.Examen;
import com.utp.elearning.model.contenido.Modulo;
import com.utp.elearning.model.notificacion.Notificacion;
import com.utp.elearning.model.progreso.ProgresoCurso;
import com.utp.elearning.model.progreso.ProgresoMemento;
import com.utp.elearning.model.usuario.Estudiante;
import com.utp.elearning.persistence.GestorPersistenciaArchivo;
import com.utp.elearning.persistence.RepositorioPlataforma;
import java.util.ArrayList;
import java.util.List;

/**
 * Patrón Facade: unifica y simplifica todas las operaciones del portal del estudiante,
 * ocultando la interacción entre Cursos, Observers, Mementos y Persistencia.
 */
public class PortalEstudianteFacade {

    private final RepositorioPlataforma repositorio;
    private final GestorPersistenciaArchivo persistencia;

    public PortalEstudianteFacade(RepositorioPlataforma repositorio, GestorPersistenciaArchivo persistencia) {
        this.repositorio = repositorio;
        this.persistencia = persistencia;
    }

    public List<Estudiante> listarEstudiantes() {
        return repositorio.listarEstudiantes();
    }

    public Estudiante buscarEstudiante(String idEstudiante) {
        return repositorio.buscarEstudiantePorId(idEstudiante);
    }

    public List<Curso> listarCursosDisponibles() {
        return repositorio.listarCursos();
    }

    public List<Curso> listarCursosInscritos(String idEstudiante) {
        Estudiante est = repositorio.buscarEstudiantePorId(idEstudiante);
        List<Curso> resultado = new ArrayList<>();
        if (est == null) {
            return resultado;
        }
        for (String idCurso : est.getIdsCursosInscritos()) {
            Curso c = repositorio.buscarCursoPorId(idCurso);
            if (c != null) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public boolean estaInscrito(String idEstudiante, String idCurso) {
        Estudiante est = repositorio.buscarEstudiantePorId(idEstudiante);
        return est != null && est.estaInscritoEn(idCurso);
    }

    public void inscribirEstudiante(String idEstudiante, String idCurso)
            throws CursoNoEncontradoException, InscripcionDuplicadaException, PersistenciaException {
        Estudiante estudiante = obtenerEstudianteValido(idEstudiante);
        Curso curso = obtenerCursoValido(idCurso);

        if (estudiante.estaInscritoEn(idCurso)) {
            throw new InscripcionDuplicadaException(
                    "El estudiante ya se encuentra inscrito en el curso '" + curso.getTitulo() + "'."
            );
        }

        estudiante.registrarInscripcion(idCurso);
        curso.agregarObservador(estudiante); // Suscripción al patrón Observer
        repositorio.obtenerOCrearProgreso(idEstudiante, idCurso);
        persistencia.guardar(repositorio);
    }

    public ProgresoCurso obtenerProgreso(String idEstudiante, String idCurso)
            throws CursoNoEncontradoException {
        obtenerCursoValido(idCurso);
        return repositorio.obtenerOCrearProgreso(idEstudiante, idCurso);
    }

    public ProgresoCurso completarLeccion(String idEstudiante, String idCurso, String idLeccion)
            throws CursoNoEncontradoException, ContenidoInvalidoException, PersistenciaException {
        Curso curso = obtenerCursoValido(idCurso);
        ComponenteCurso elemento = buscarElementoEnCurso(curso, idLeccion);
        if (elemento == null) {
            throw new ContenidoInvalidoException("No se encontró el elemento educativo en el curso.");
        }

        ProgresoCurso progreso = repositorio.obtenerOCrearProgreso(idEstudiante, idCurso);
        progreso.marcarElementoCompletado(elemento, curso.contarElementos());
        persistencia.guardar(repositorio);
        return progreso;
    }

    public double rendirExamen(String idEstudiante, String idCurso, String idExamen, int opcionSeleccionada)
            throws CursoNoEncontradoException, ContenidoInvalidoException, PersistenciaException {
        Curso curso = obtenerCursoValido(idCurso);
        ComponenteCurso elemento = buscarElementoEnCurso(curso, idExamen);
        if (!(elemento instanceof Examen)) {
            throw new ContenidoInvalidoException("El elemento seleccionado no es un examen válido.");
        }

        Examen examen = (Examen) elemento;
        double puntaje = examen.evaluar(opcionSeleccionada);

        ProgresoCurso progreso = repositorio.obtenerOCrearProgreso(idEstudiante, idCurso);
        progreso.marcarElementoCompletado(examen, curso.contarElementos());
        progreso.registrarNota(puntaje);
        persistencia.guardar(repositorio);
        return puntaje;
    }

    public ProgresoMemento guardarPuntoProgreso(String idEstudiante, String idCurso, String etiqueta)
            throws CursoNoEncontradoException, PersistenciaException {
        obtenerCursoValido(idCurso);
        ProgresoCurso progreso = repositorio.obtenerOCrearProgreso(idEstudiante, idCurso);
        ProgresoMemento memento = progreso.guardarEstado(etiqueta);
        repositorio.getHistorialProgreso().guardarMemento(idEstudiante, idCurso, memento);
        persistencia.guardar(repositorio);
        return memento;
    }

    public ProgresoCurso restaurarUltimoProgreso(String idEstudiante, String idCurso)
            throws CursoNoEncontradoException, ProgresoNoDisponibleException, PersistenciaException {
        obtenerCursoValido(idCurso);
        ProgresoCurso progreso = repositorio.obtenerOCrearProgreso(idEstudiante, idCurso);
        ProgresoMemento memento = repositorio.getHistorialProgreso().extraerUltimoMemento(idEstudiante, idCurso);
        progreso.restaurarEstado(memento);
        persistencia.guardar(repositorio);
        return progreso;
    }

    public List<ProgresoMemento> listarPuntosGuardados(String idEstudiante, String idCurso) {
        return repositorio.getHistorialProgreso().listarMementos(idEstudiante, idCurso);
    }

    public List<Notificacion> obtenerNotificaciones(String idEstudiante) {
        Estudiante est = repositorio.buscarEstudiantePorId(idEstudiante);
        if (est == null) {
            return new ArrayList<>();
        }
        return est.getNotificaciones();
    }

    public void marcarNotificacionesLeidas(String idEstudiante) throws PersistenciaException {
        Estudiante est = repositorio.buscarEstudiantePorId(idEstudiante);
        if (est != null) {
            est.marcarTodasNotificacionesLeidas();
            persistencia.guardar(repositorio);
        }
    }

    private Estudiante obtenerEstudianteValido(String idEstudiante) throws CursoNoEncontradoException {
        Estudiante est = repositorio.buscarEstudiantePorId(idEstudiante);
        if (est == null) {
            throw new CursoNoEncontradoException("Estudiante no encontrado con ID: " + idEstudiante);
        }
        return est;
    }

    private Curso obtenerCursoValido(String idCurso) throws CursoNoEncontradoException {
        Curso curso = repositorio.buscarCursoPorId(idCurso);
        if (curso == null) {
            throw new CursoNoEncontradoException("Curso no encontrado con ID: " + idCurso);
        }
        return curso;
    }

    private ComponenteCurso buscarElementoEnCurso(Curso curso, String idElemento) {
        for (Modulo m : curso.getModulos()) {
            for (ComponenteCurso c : m.obtenerHijos()) {
                if (c.getId().equals(idElemento)) {
                    return c;
                }
            }
        }
        return null;
    }
}

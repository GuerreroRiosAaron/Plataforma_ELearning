package com.utp.elearning.persistence;

import com.utp.elearning.model.contenido.Curso;
import com.utp.elearning.model.progreso.HistorialProgreso;
import com.utp.elearning.model.progreso.ProgresoCurso;
import com.utp.elearning.model.usuario.Docente;
import com.utp.elearning.model.usuario.Estudiante;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RepositorioPlataforma implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<String, Curso> cursos = new LinkedHashMap<>();
    private final Map<String, Estudiante> estudiantes = new LinkedHashMap<>();
    private final Map<String, Docente> docentes = new LinkedHashMap<>();
    private final Map<String, ProgresoCurso> progresos = new LinkedHashMap<>();
    private final HistorialProgreso historialProgreso = new HistorialProgreso();

    public void agregarCurso(Curso curso) {
        if (curso != null) {
            cursos.put(curso.getId(), curso);
        }
    }

    public Curso buscarCursoPorId(String idCurso) {
        return cursos.get(idCurso);
    }

    public List<Curso> listarCursos() {
        return new ArrayList<>(cursos.values());
    }

    public void agregarEstudiante(Estudiante estudiante) {
        if (estudiante != null) {
            estudiantes.put(estudiante.getId(), estudiante);
        }
    }

    public Estudiante buscarEstudiantePorId(String idEstudiante) {
        return estudiantes.get(idEstudiante);
    }

    public List<Estudiante> listarEstudiantes() {
        return new ArrayList<>(estudiantes.values());
    }

    public void agregarDocente(Docente docente) {
        if (docente != null) {
            docentes.put(docente.getId(), docente);
        }
    }

    public List<Docente> listarDocentes() {
        return new ArrayList<>(docentes.values());
    }

    public ProgresoCurso obtenerOCrearProgreso(String idEstudiante, String idCurso) {
        String clave = idEstudiante + "::" + idCurso;
        return progresos.computeIfAbsent(clave, k -> new ProgresoCurso(idEstudiante, idCurso));
    }

    public ProgresoCurso buscarProgreso(String idEstudiante, String idCurso) {
        return progresos.get(idEstudiante + "::" + idCurso);
    }

    public HistorialProgreso getHistorialProgreso() {
        return historialProgreso;
    }

    public void reemplazarDesde(RepositorioPlataforma otro) {
        cursos.clear();
        cursos.putAll(otro.cursos);
        estudiantes.clear();
        estudiantes.putAll(otro.estudiantes);
        docentes.clear();
        docentes.putAll(otro.docentes);
        progresos.clear();
        progresos.putAll(otro.progresos);
    }
}

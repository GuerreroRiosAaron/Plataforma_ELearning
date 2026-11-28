package com.utp.elearning.persistence;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.model.contenido.CreadorContenido;
import com.utp.elearning.model.contenido.CreadorCurso;
import com.utp.elearning.model.contenido.CreadorExamen;
import com.utp.elearning.model.contenido.CreadorLeccion;
import com.utp.elearning.model.contenido.Curso;
import com.utp.elearning.model.contenido.Examen;
import com.utp.elearning.model.contenido.Leccion;
import com.utp.elearning.model.contenido.Modulo;
import com.utp.elearning.model.usuario.Docente;
import com.utp.elearning.model.usuario.Estudiante;
import java.util.Arrays;

public class DatosSemilla {

    private DatosSemilla() {
    }

    public static RepositorioPlataforma crearDatosIniciales() throws ContenidoInvalidoException {
        RepositorioPlataforma repo = new RepositorioPlataforma();

        Docente docente = new Docente("DOC-01", "Ing. Carlos Mendoza", "cmendoza@utp.edu.pe", "Ingeniería de Software");
        repo.agregarDocente(docente);

        Estudiante est1 = new Estudiante("EST-01", "Ana Torres", "atorres@utp.edu.pe");
        Estudiante est2 = new Estudiante("EST-02", "Luis Ramírez", "lramirez@utp.edu.pe");
        repo.agregarEstudiante(est1);
        repo.agregarEstudiante(est2);

        CreadorContenido creadorCurso = new CreadorCurso();
        CreadorContenido creadorLeccion = new CreadorLeccion();
        CreadorContenido creadorExamen = new CreadorExamen();

        // Curso 1: Patrones de Diseño
        Curso cursoPatrones = (Curso) creadorCurso.procesarCreacion(
                CreadorContenido.Parametros.paraCurso(
                        "PAT-101",
                        "Patrones de Diseño en Java",
                        "Aprende patrones creacionales, estructurales y de comportamiento aplicados a sistemas reales.",
                        "2026-I",
                        docente.getNombre()
                )
        );

        Modulo mod1 = new Modulo("Módulo 1: Patrones Creacionales");
        Leccion lec1 = (Leccion) creadorLeccion.procesarCreacion(
                CreadorContenido.Parametros.paraLeccion(
                        "Introducción a Factory Method",
                        "Video HD",
                        15,
                        "El patrón Factory Method define una interfaz para crear objetos, pero deja que las subclases decidan qué clase instanciar."
                )
        );
        Leccion lec2 = (Leccion) creadorLeccion.procesarCreacion(
                CreadorContenido.Parametros.paraLeccion(
                        "Clonación con Prototype",
                        "PDF Interactivo",
                        20,
                        "Prototype permite copiar objetos existentes sin hacer que el código dependa de sus clases concretas."
                )
        );
        Examen exa1 = (Examen) creadorExamen.procesarCreacion(
                CreadorContenido.Parametros.paraExamen(
                        "Evaluación Creacional",
                        15,
                        20.0,
                        "¿Qué patrón permite clonar una configuración base de curso sin acoplarse a su implementación?",
                        Arrays.asList("Observer", "Prototype", "Memento"),
                        1
                )
        );
        mod1.agregarComponente(lec1);
        mod1.agregarComponente(lec2);
        mod1.agregarComponente(exa1);

        Modulo mod2 = new Modulo("Módulo 2: Estructurales y Comportamiento");
        Leccion lec3 = (Leccion) creadorLeccion.procesarCreacion(
                CreadorContenido.Parametros.paraLeccion(
                        "Estructuras en Árbol con Composite",
                        "Video HD",
                        18,
                        "Composite permite componer objetos en estructuras de árbol y trabajar con ellas de forma uniforme."
                )
        );
        Leccion lec4 = (Leccion) creadorLeccion.procesarCreacion(
                CreadorContenido.Parametros.paraLeccion(
                        "Estados de Progreso con Memento",
                        "Lectura",
                        12,
                        "Memento captura y externaliza el estado interno de un objeto para restaurarlo luego sin violar el encapsulamiento."
                )
        );
        mod2.agregarComponente(lec3);
        mod2.agregarComponente(lec4);

        cursoPatrones.agregarModulo(mod1);
        cursoPatrones.agregarModulo(mod2);
        repo.agregarCurso(cursoPatrones);

        // Curso 2: Fundamentos SOLID
        Curso cursoSolid = (Curso) creadorCurso.procesarCreacion(
                CreadorContenido.Parametros.paraCurso(
                        "SOL-102",
                        "Arquitectura Limpia y Principios SOLID",
                        "Diseña software modular, desacoplado y fácil de mantener en Java.",
                        "2026-I",
                        docente.getNombre()
                )
        );
        Modulo modSolid = new Modulo("Módulo 1: Responsabilidad Única y Abierto/Cerrado");
        Leccion lecSolid = (Leccion) creadorLeccion.procesarCreacion(
                CreadorContenido.Parametros.paraLeccion(
                        "Principio Abierto/Cerrado (OCP)",
                        "Video HD",
                        25,
                        "Las entidades de software deben estar abiertas para su extensión, pero cerradas para su modificación."
                )
        );
        Examen exaSolid = (Examen) creadorExamen.procesarCreacion(
                CreadorContenido.Parametros.paraExamen(
                        "Quiz Principios SOLID",
                        10,
                        20.0,
                        "¿Qué principio recomienda que una clase tenga una sola razón para cambiar?",
                        Arrays.asList("Responsabilidad Única (SRP)", "Segregación de Interfaces (ISP)", "Inversión de Dependencias (DIP)"),
                        0
                )
        );
        modSolid.agregarComponente(lecSolid);
        modSolid.agregarComponente(exaSolid);
        cursoSolid.agregarModulo(modSolid);
        repo.agregarCurso(cursoSolid);

        // Inscripción inicial de Ana Torres en Curso 1 (queda suscrita al Observer)
        est1.registrarInscripcion(cursoPatrones.getId());
        cursoPatrones.agregarObservador(est1);
        repo.obtenerOCrearProgreso(est1.getId(), cursoPatrones.getId());

        return repo;
    }
}

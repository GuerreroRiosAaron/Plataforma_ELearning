package com.utp.elearning.patrones;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.model.contenido.ComponenteCurso;
import com.utp.elearning.model.contenido.CreadorContenido;
import com.utp.elearning.model.contenido.CreadorCurso;
import com.utp.elearning.model.contenido.CreadorExamen;
import com.utp.elearning.model.contenido.CreadorLeccion;
import com.utp.elearning.model.contenido.Curso;
import com.utp.elearning.model.contenido.Examen;
import com.utp.elearning.model.contenido.Leccion;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class FactoryMethodTest {

    @Test
    public void debeCrearCursoLeccionYExamenDesdeSusCreadores() throws ContenidoInvalidoException {
        CreadorContenido creadorCurso = new CreadorCurso();
        CreadorContenido creadorLeccion = new CreadorLeccion();
        CreadorContenido creadorExamen = new CreadorExamen();

        ComponenteCurso curso = creadorCurso.procesarCreacion(
                CreadorContenido.Parametros.paraCurso("JAV-01", "Java Avanzado", "Desc", "2026-I", "Docente")
        );
        ComponenteCurso leccion = creadorLeccion.procesarCreacion(
                CreadorContenido.Parametros.paraLeccion("Hilos", "Video HD", 20, "Contenido")
        );
        ComponenteCurso examen = creadorExamen.procesarCreacion(
                CreadorContenido.Parametros.paraExamen(
                        "Parcial", 30, 20.0, "¿Qué es JVM?", Arrays.asList("Máquina virtual", "Base de datos"), 0
                )
        );

        assertTrue(curso instanceof Curso);
        assertTrue(leccion instanceof Leccion);
        assertTrue(examen instanceof Examen);
        assertEquals("Java Avanzado", curso.getTitulo());
        assertEquals(20, leccion.getDuracionMinutos());
    }

    @Test(expected = ContenidoInvalidoException.class)
    public void debeLanzarExcepcionSiTituloEstaVacio() throws ContenidoInvalidoException {
        CreadorContenido creadorLeccion = new CreadorLeccion();
        creadorLeccion.procesarCreacion(
                CreadorContenido.Parametros.paraLeccion("   ", "Video", 10, "Texto")
        );
    }
}

package com.utp.elearning.patrones;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.model.contenido.Curso;
import com.utp.elearning.model.contenido.Leccion;
import com.utp.elearning.model.contenido.Modulo;
import com.utp.elearning.model.usuario.Estudiante;
import org.junit.Test;
import static org.junit.Assert.*;

public class ObserverTest {

    @Test
    public void debeNotificarSoloAEstudiantesSuscritos() throws ContenidoInvalidoException {
        Curso curso = new Curso("OBS-01", "Patrones Observer", "Desc", "2026-I", "Doc");
        Modulo mod = new Modulo("Módulo 1");
        curso.agregarModulo(mod);

        Estudiante suscrito = new Estudiante("E1", "Ana", "ana@utp.edu.pe");
        Estudiante noSuscrito = new Estudiante("E2", "Pedro", "pedro@utp.edu.pe");

        curso.agregarObservador(suscrito);

        curso.publicarNuevoContenido(mod, new Leccion("Nueva Clase", "Video", 15, "Texto"));

        assertEquals(1, suscrito.getNotificaciones().size());
        assertEquals(0, noSuscrito.getNotificaciones().size());

        // Notificación de calificación personal
        curso.registrarCalificacionFinal(suscrito.getId(), 18.5);
        assertEquals(2, suscrito.getNotificaciones().size());
        assertTrue(suscrito.getNotificaciones().get(0).getMensaje().contains("18.50"));
    }
}

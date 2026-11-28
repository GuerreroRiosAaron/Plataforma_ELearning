package com.utp.elearning.patrones;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.model.contenido.Curso;
import com.utp.elearning.model.contenido.Leccion;
import com.utp.elearning.model.contenido.Modulo;
import com.utp.elearning.model.usuario.Estudiante;
import org.junit.Test;
import static org.junit.Assert.*;

public class PrototypeTest {

    @Test
    public void debeClonarEstructuraProfundaSinCompartirReferenciasNiInscritos() throws ContenidoInvalidoException {
        Curso base = new Curso("PAT-101", "Patrones", "Curso base", "2026-I", "Ing. Mendoza");
        Modulo m1 = new Modulo("Módulo 1");
        m1.agregarComponente(new Leccion("Lección 1", "Video", 15, "Intro"));
        base.agregarModulo(m1);

        Estudiante est = new Estudiante("E1", "Ana", "ana@utp.edu.pe");
        base.agregarObservador(est);

        Curso clon = base.clonarParaNuevoCiclo("2026-II");

        assertNotSame(base, clon);
        assertNotEquals(base.getId(), clon.getId());
        assertEquals("2026-II", clon.getCiclo());
        assertEquals(base.contarElementos(), clon.contarElementos());
        assertEquals(base.getDuracionMinutos(), clon.getDuracionMinutos());
        assertEquals(0, clon.getCantidadObservadores()); // Nuevo ciclo inicia sin inscritos

        // Verifica copia profunda: modificar el clon no altera el original
        clon.getModulos().get(0).agregarComponente(new Leccion("Lección Extra", "PDF", 10, "Nuevo"));
        assertEquals(1, base.contarElementos());
        assertEquals(2, clon.contarElementos());
    }
}

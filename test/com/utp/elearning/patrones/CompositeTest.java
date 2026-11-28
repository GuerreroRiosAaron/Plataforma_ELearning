package com.utp.elearning.patrones;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.model.contenido.Curso;
import com.utp.elearning.model.contenido.Examen;
import com.utp.elearning.model.contenido.Leccion;
import com.utp.elearning.model.contenido.Modulo;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompositeTest {

    @Test
    public void debeCalcularDuracionYElementosRecursivamente() throws ContenidoInvalidoException {
        Curso curso = new Curso("CMP-01", "Estructuras", "Desc", "2026-I", "Docente");

        Modulo mod1 = new Modulo("Módulo A");
        mod1.agregarComponente(new Leccion("L1", "Video", 15, "Texto"));
        mod1.agregarComponente(new Leccion("L2", "PDF", 25, "Texto"));

        Modulo mod2 = new Modulo("Módulo B");
        mod2.agregarComponente(new Examen("Ex1", 20, 20.0, "¿Pregunta?", Arrays.asList("A", "B"), 0));

        curso.agregarModulo(mod1);
        curso.agregarModulo(mod2);

        assertEquals(40, mod1.getDuracionMinutos());
        assertEquals(20, mod2.getDuracionMinutos());
        assertEquals(60, curso.getDuracionMinutos());
        assertEquals(3, curso.contarElementos());
    }
}

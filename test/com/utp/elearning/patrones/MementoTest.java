package com.utp.elearning.patrones;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.exception.ProgresoNoDisponibleException;
import com.utp.elearning.model.contenido.Leccion;
import com.utp.elearning.model.progreso.HistorialProgreso;
import com.utp.elearning.model.progreso.ProgresoCurso;
import com.utp.elearning.model.progreso.ProgresoMemento;
import org.junit.Test;
import static org.junit.Assert.*;

public class MementoTest {

    @Test
    public void debeGuardarYRestaurarEstadoAnteriorDelProgreso()
            throws ContenidoInvalidoException, ProgresoNoDisponibleException {
        ProgresoCurso progreso = new ProgresoCurso("EST-1", "CUR-1");
        HistorialProgreso historial = new HistorialProgreso();

        Leccion l1 = new Leccion("Lección 1", "Video", 10, "A");
        Leccion l2 = new Leccion("Lección 2", "Video", 10, "B");

        progreso.marcarElementoCompletado(l1, 2);
        assertEquals(50.0, progreso.getPorcentajeAvance(), 0.01);

        // Guardar punto en 50%
        ProgresoMemento punto = progreso.guardarEstado("Mitad de curso");
        historial.guardarMemento("EST-1", "CUR-1", punto);

        // Avanzar a 100%
        progreso.marcarElementoCompletado(l2, 2);
        assertEquals(100.0, progreso.getPorcentajeAvance(), 0.01);
        assertEquals("Lección 2", progreso.getUltimoElementoTitulo());

        // Restaurar estado guardado
        ProgresoMemento recuperado = historial.extraerUltimoMemento("EST-1", "CUR-1");
        progreso.restaurarEstado(recuperado);

        assertEquals(50.0, progreso.getPorcentajeAvance(), 0.01);
        assertEquals("Lección 1", progreso.getUltimoElementoTitulo());
        assertFalse(progreso.estaCompletado(l2.getId()));
    }

    @Test(expected = ProgresoNoDisponibleException.class)
    public void debeLanzarExcepcionSiNoHayMementosGuardados() throws ProgresoNoDisponibleException {
        HistorialProgreso historial = new HistorialProgreso();
        historial.extraerUltimoMemento("EST-1", "CUR-INEXISTENTE");
    }
}

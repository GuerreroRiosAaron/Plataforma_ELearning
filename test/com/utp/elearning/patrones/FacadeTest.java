package com.utp.elearning.patrones;

import com.utp.elearning.exception.InscripcionDuplicadaException;
import com.utp.elearning.model.contenido.Curso;
import com.utp.elearning.model.contenido.Leccion;
import com.utp.elearning.model.contenido.Modulo;
import com.utp.elearning.model.progreso.ProgresoCurso;
import com.utp.elearning.model.usuario.Estudiante;
import com.utp.elearning.persistence.GestorPersistenciaArchivo;
import com.utp.elearning.persistence.RepositorioPlataforma;
import com.utp.elearning.service.PortalEstudianteFacade;
import java.io.File;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class FacadeTest {

    private File archivoTemporal;
    private PortalEstudianteFacade facade;
    private Curso curso;
    private Estudiante estudiante;
    private Leccion leccion;

    @Before
    public void setUp() throws Exception {
        archivoTemporal = File.createTempFile("elearning_facade_test", ".dat");
        RepositorioPlataforma repo = new RepositorioPlataforma();
        GestorPersistenciaArchivo persistencia = new GestorPersistenciaArchivo(archivoTemporal.getAbsolutePath());

        estudiante = new Estudiante("EST-T1", "Luis", "luis@utp.edu.pe");
        repo.agregarEstudiante(estudiante);

        curso = new Curso("FAC-01", "Curso Facade", "Desc", "2026-I", "Doc");
        Modulo mod = new Modulo("Módulo 1");
        leccion = new Leccion("Lección Facade", "Video", 10, "Contenido");
        mod.agregarComponente(leccion);
        curso.agregarModulo(mod);
        repo.agregarCurso(curso);

        facade = new PortalEstudianteFacade(repo, persistencia);
    }

    @After
    public void tearDown() {
        if (archivoTemporal != null && archivoTemporal.exists()) {
            archivoTemporal.delete();
        }
    }

    @Test
    public void debeInscribirYRegistrarAvanceMedianteFacade() throws Exception {
        facade.inscribirEstudiante(estudiante.getId(), curso.getId());
        assertTrue(facade.estaInscrito(estudiante.getId(), curso.getId()));

        ProgresoCurso progreso = facade.completarLeccion(estudiante.getId(), curso.getId(), leccion.getId());
        assertEquals(100.0, progreso.getPorcentajeAvance(), 0.01);
    }

    @Test(expected = InscripcionDuplicadaException.class)
    public void debeImpedirInscripcionDuplicada() throws Exception {
        facade.inscribirEstudiante(estudiante.getId(), curso.getId());
        facade.inscribirEstudiante(estudiante.getId(), curso.getId());
    }
}

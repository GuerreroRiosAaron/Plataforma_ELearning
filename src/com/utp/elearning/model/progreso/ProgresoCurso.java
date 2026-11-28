package com.utp.elearning.model.progreso;

import com.utp.elearning.model.contenido.ComponenteCurso;
import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Originator del patrón Memento: administra el avance real de un estudiante en un curso.
 */
public class ProgresoCurso implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String idEstudiante;
    private final String idCurso;
    private Set<String> idsElementosCompletados;
    private String ultimoElementoId;
    private String ultimoElementoTitulo;
    private double porcentajeAvance;
    private Double notaObtenida;

    public ProgresoCurso(String idEstudiante, String idCurso) {
        this.idEstudiante = idEstudiante;
        this.idCurso = idCurso;
        this.idsElementosCompletados = new LinkedHashSet<>();
        this.ultimoElementoId = null;
        this.ultimoElementoTitulo = "Sin iniciar";
        this.porcentajeAvance = 0.0;
        this.notaObtenida = null;
    }

    public void marcarElementoCompletado(ComponenteCurso elemento, int totalElementosCurso) {
        if (elemento == null) {
            return;
        }
        idsElementosCompletados.add(elemento.getId());
        this.ultimoElementoId = elemento.getId();
        this.ultimoElementoTitulo = elemento.getTitulo();
        if (totalElementosCurso > 0) {
            this.porcentajeAvance = Math.min(100.0, (idsElementosCompletados.size() * 100.0) / totalElementosCurso);
        }
    }

    public void registrarNota(double nota) {
        this.notaObtenida = nota;
    }

    public boolean estaCompletado(String idElemento) {
        return idsElementosCompletados.contains(idElemento);
    }

    public ProgresoMemento guardarEstado(String etiqueta) {
        return new ProgresoMemento(
                idsElementosCompletados,
                ultimoElementoId,
                ultimoElementoTitulo,
                porcentajeAvance,
                notaObtenida,
                etiqueta
        );
    }

    public void restaurarEstado(ProgresoMemento memento) {
        if (memento == null) {
            return;
        }
        this.idsElementosCompletados = memento.getIdsElementosCompletadosInterno();
        this.ultimoElementoId = memento.getUltimoElementoIdInterno();
        this.ultimoElementoTitulo = memento.getUltimoElementoTituloInterno();
        this.porcentajeAvance = memento.getPorcentajeAvanceInterno();
        this.notaObtenida = memento.getNotaObtenidaInterno();
    }

    public String getIdEstudiante() {
        return idEstudiante;
    }

    public String getIdCurso() {
        return idCurso;
    }

    public Set<String> getIdsElementosCompletados() {
        return Collections.unmodifiableSet(idsElementosCompletados);
    }

    public String getUltimoElementoId() {
        return ultimoElementoId;
    }

    public String getUltimoElementoTitulo() {
        return ultimoElementoTitulo;
    }

    public double getPorcentajeAvance() {
        return porcentajeAvance;
    }

    public Double getNotaObtenida() {
        return notaObtenida;
    }
}

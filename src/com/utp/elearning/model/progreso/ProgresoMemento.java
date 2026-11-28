package com.utp.elearning.model.progreso;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Memento del patrón Memento: captura inmutable y encapsulada del progreso.
 * Los getters de estado interno tienen visibilidad de paquete para que solo
 * el Originator (ProgresoCurso) pueda restaurarlos sin romper el encapsulamiento.
 */
public class ProgresoMemento implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Set<String> idsElementosCompletados;
    private final String ultimoElementoId;
    private final String ultimoElementoTitulo;
    private final double porcentajeAvance;
    private final Double notaObtenida;
    private final String etiqueta;
    private final LocalDateTime fechaGuardado;

    ProgresoMemento(Set<String> idsElementosCompletados,
                    String ultimoElementoId,
                    String ultimoElementoTitulo,
                    double porcentajeAvance,
                    Double notaObtenida,
                    String etiqueta) {
        this.idsElementosCompletados = new LinkedHashSet<>(idsElementosCompletados);
        this.ultimoElementoId = ultimoElementoId;
        this.ultimoElementoTitulo = ultimoElementoTitulo;
        this.porcentajeAvance = porcentajeAvance;
        this.notaObtenida = notaObtenida;
        this.etiqueta = (etiqueta == null || etiqueta.trim().isEmpty())
                ? "Punto guardado"
                : etiqueta.trim();
        this.fechaGuardado = LocalDateTime.now();
    }

    // Visibilidad de paquete: solo ProgresoCurso accede al estado interno completo
    Set<String> getIdsElementosCompletadosInterno() {
        return new LinkedHashSet<>(idsElementosCompletados);
    }

    String getUltimoElementoIdInterno() {
        return ultimoElementoId;
    }

    String getUltimoElementoTituloInterno() {
        return ultimoElementoTitulo;
    }

    double getPorcentajeAvanceInterno() {
        return porcentajeAvance;
    }

    Double getNotaObtenidaInterno() {
        return notaObtenida;
    }

    // Interfaz pública limitada (solo metadatos informativos)
    public String getEtiqueta() {
        return etiqueta;
    }

    public LocalDateTime getFechaGuardado() {
        return fechaGuardado;
    }

    public double getPorcentajeSnapshot() {
        return porcentajeAvance;
    }

    @Override
    public String toString() {
        return String.format("%s | %.0f%% (%s) - %s",
                fechaGuardado.format(FORMATO),
                porcentajeAvance,
                ultimoElementoTitulo == null ? "Inicio" : ultimoElementoTitulo,
                etiqueta);
    }
}

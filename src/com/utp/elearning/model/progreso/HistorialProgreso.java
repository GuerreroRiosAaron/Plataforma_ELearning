package com.utp.elearning.model.progreso;

import com.utp.elearning.exception.ProgresoNoDisponibleException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Caretaker del patrón Memento: almacena el historial de instantáneas por estudiante y curso.
 */
public class HistorialProgreso implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<String, List<ProgresoMemento>> historialPorClave = new HashMap<>();

    private String construirClave(String idEstudiante, String idCurso) {
        return idEstudiante + "::" + idCurso;
    }

    public void guardarMemento(String idEstudiante, String idCurso, ProgresoMemento memento) {
        if (memento == null) {
            return;
        }
        String clave = construirClave(idEstudiante, idCurso);
        historialPorClave.computeIfAbsent(clave, k -> new ArrayList<>()).add(memento);
    }

    public ProgresoMemento extraerUltimoMemento(String idEstudiante, String idCurso)
            throws ProgresoNoDisponibleException {
        String clave = construirClave(idEstudiante, idCurso);
        List<ProgresoMemento> pila = historialPorClave.get(clave);
        if (pila == null || pila.isEmpty()) {
            throw new ProgresoNoDisponibleException(
                    "No existen puntos de progreso guardados para restaurar en este curso."
            );
        }
        return pila.remove(pila.size() - 1);
    }

    public List<ProgresoMemento> listarMementos(String idEstudiante, String idCurso) {
        String clave = construirClave(idEstudiante, idCurso);
        List<ProgresoMemento> pila = historialPorClave.get(clave);
        if (pila == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<>(pila));
    }

    public boolean tieneHistorial(String idEstudiante, String idCurso) {
        String clave = construirClave(idEstudiante, idCurso);
        List<ProgresoMemento> pila = historialPorClave.get(clave);
        return pila != null && !pila.isEmpty();
    }
}

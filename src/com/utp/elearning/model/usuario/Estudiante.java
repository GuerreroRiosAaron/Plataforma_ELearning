package com.utp.elearning.model.usuario;

import com.utp.elearning.model.notificacion.Notificacion;
import com.utp.elearning.model.notificacion.Observador;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ConcreteObserver del patrón Observer.
 */
public class Estudiante extends Usuario implements Observador {

    private static final long serialVersionUID = 1L;

    private final List<String> idsCursosInscritos;
    private final List<Notificacion> notificaciones;
    private transient Runnable receptorUI;

    public Estudiante(String id, String nombre, String correo) {
        super(id, nombre, correo);
        this.idsCursosInscritos = new ArrayList<>();
        this.notificaciones = new ArrayList<>();
    }

    @Override
    public String getRol() {
        return "Estudiante";
    }

    @Override
    public void actualizar(Notificacion notificacion) {
        if (notificacion != null && notificacion.esParaEstudiante(getId())) {
            notificaciones.add(0, notificacion);
            if (receptorUI != null) {
                receptorUI.run();
            }
        }
    }

    @Override
    public String getIdObservador() {
        return getId();
    }

    public void registrarInscripcion(String idCurso) {
        if (idCurso != null && !idsCursosInscritos.contains(idCurso)) {
            idsCursosInscritos.add(idCurso);
        }
    }

    public boolean estaInscritoEn(String idCurso) {
        return idsCursosInscritos.contains(idCurso);
    }

    public List<String> getIdsCursosInscritos() {
        return Collections.unmodifiableList(idsCursosInscritos);
    }

    public List<Notificacion> getNotificaciones() {
        return Collections.unmodifiableList(notificaciones);
    }

    public int contarNotificacionesNoLeidas() {
        int contador = 0;
        for (Notificacion n : notificaciones) {
            if (!n.isLeida()) {
                contador++;
            }
        }
        return contador;
    }

    public void marcarTodasNotificacionesLeidas() {
        for (Notificacion n : notificaciones) {
            n.marcarComoLeida();
        }
    }

    public void setReceptorUI(Runnable receptorUI) {
        this.receptorUI = receptorUI;
    }
}

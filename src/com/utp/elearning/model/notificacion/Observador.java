package com.utp.elearning.model.notificacion;

/**
 * Interfaz Observer: define el contrato para recibir notificaciones del curso.
 */
public interface Observador {

    void actualizar(Notificacion notificacion);

    String getIdObservador();
}

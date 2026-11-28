package com.utp.elearning.model.notificacion;

/**
 * Interfaz Subject del patrón Observer.
 */
public interface SujetoNotificacion {

    void agregarObservador(Observador observador);

    void eliminarObservador(Observador observador);

    void notificarObservadores(Notificacion notificacion);
}

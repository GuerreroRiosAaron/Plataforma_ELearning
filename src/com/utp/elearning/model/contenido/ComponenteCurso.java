package com.utp.elearning.model.contenido;

import java.io.Serializable;
import java.util.List;

/**
 * Component del patrón Composite y Product del patrón Factory Method.
 */
public interface ComponenteCurso extends Serializable {

    String getId();

    String getTitulo();

    String getTipo();

    int getDuracionMinutos();

    int contarElementos();

    List<ComponenteCurso> obtenerHijos();

    String obtenerResumen();

    ComponenteCurso duplicar();
}

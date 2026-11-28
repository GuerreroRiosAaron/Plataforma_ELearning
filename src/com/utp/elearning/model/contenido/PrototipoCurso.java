package com.utp.elearning.model.contenido;

import com.utp.elearning.exception.ContenidoInvalidoException;

/**
 * Interfaz Prototype para duplicar cursos base hacia nuevos ciclos académicos.
 */
public interface PrototipoCurso {

    Curso clonarParaNuevoCiclo(String nuevoCiclo) throws ContenidoInvalidoException;
}

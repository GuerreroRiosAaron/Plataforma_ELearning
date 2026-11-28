package com.utp.elearning.model.contenido;

import com.utp.elearning.exception.ContenidoInvalidoException;

/**
 * ConcreteCreator para objetos Curso.
 */
public class CreadorCurso extends CreadorContenido {

    @Override
    protected ComponenteCurso crear(Parametros params) throws ContenidoInvalidoException {
        return new Curso(
                params.getCodigo(),
                params.getTitulo(),
                params.getDescripcion(),
                params.getCiclo(),
                params.getNombreDocente()
        );
    }
}

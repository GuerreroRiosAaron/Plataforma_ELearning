package com.utp.elearning.model.contenido;

import com.utp.elearning.exception.ContenidoInvalidoException;

/**
 * ConcreteCreator para objetos Leccion.
 */
public class CreadorLeccion extends CreadorContenido {

    @Override
    protected ComponenteCurso crear(Parametros params) throws ContenidoInvalidoException {
        return new Leccion(
                params.getTitulo(),
                params.getTipoMultimedia(),
                params.getDuracionMinutos(),
                params.getContenidoTexto()
        );
    }
}

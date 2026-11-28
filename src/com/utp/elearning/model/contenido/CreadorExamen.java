package com.utp.elearning.model.contenido;

import com.utp.elearning.exception.ContenidoInvalidoException;

/**
 * ConcreteCreator para objetos Examen.
 */
public class CreadorExamen extends CreadorContenido {

    @Override
    protected ComponenteCurso crear(Parametros params) throws ContenidoInvalidoException {
        return new Examen(
                params.getTitulo(),
                params.getDuracionMinutos(),
                params.getPuntajeMaximo(),
                params.getPregunta(),
                params.getOpciones(),
                params.getIndiceRespuestaCorrecta()
        );
    }
}

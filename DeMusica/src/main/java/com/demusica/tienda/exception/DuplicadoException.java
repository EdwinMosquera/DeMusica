package com.demusica.tienda.exception;

/** Se intento guardar un registro que viola una restriccion de unicidad. */
public class DuplicadoException extends RuntimeException {

    public DuplicadoException(String mensaje) {
        super(mensaje);
    }
}

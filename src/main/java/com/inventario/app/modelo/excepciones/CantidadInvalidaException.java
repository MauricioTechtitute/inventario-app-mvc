package com.inventario.app.modelo.excepciones;

/** Excepcion no verificada (unchecked): tema Exception Handling and Assertions. */
public class CantidadInvalidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CantidadInvalidaException(String mensaje) {
        super(mensaje);
    }
}

package com.inventario.app.modelo.excepciones;

/** Excepcion verificada (checked): tema Exception Handling. */
public class StockInsuficienteException extends Exception {

    private static final long serialVersionUID = 1L;

    public StockInsuficienteException(String mensaje) {
        super(mensaje);
    }
}

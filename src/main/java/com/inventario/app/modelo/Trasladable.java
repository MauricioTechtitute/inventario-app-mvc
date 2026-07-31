package com.inventario.app.modelo;

import com.inventario.app.modelo.excepciones.CantidadInvalidaException;
import com.inventario.app.modelo.excepciones.StockInsuficienteException;

/**
 * Contrato para cualquier objeto que pueda recibir entradas y salidas de stock.
 * Tema del curso: Interfaces (metodos default y private, campos constantes).
 */
public interface Trasladable {

    double CANTIDAD_MINIMA = 1.0;

    boolean reabastecer(double cantidad) throws CantidadInvalidaException;

    boolean despachar(double cantidad) throws StockInsuficienteException, CantidadInvalidaException;

    double getStock();

    /** Metodo default: valida y delega en reabastecer(). */
    default boolean reabastecerConValidacion(double cantidad) throws CantidadInvalidaException {
        validarCantidad(cantidad);
        return reabastecer(cantidad);
    }

    /** Metodo default: valida y delega en despachar(). */
    default boolean despacharConValidacion(double cantidad) throws StockInsuficienteException, CantidadInvalidaException {
        validarCantidad(cantidad);
        return despachar(cantidad);
    }

    /** Metodo private de interfaz: logica interna reutilizada por los default. */
    private void validarCantidad(double cantidad) throws CantidadInvalidaException {
        if (cantidad < CANTIDAD_MINIMA) {
            throw new CantidadInvalidaException(
                    "La cantidad debe ser mayor o igual a " + CANTIDAD_MINIMA);
        }
    }
}

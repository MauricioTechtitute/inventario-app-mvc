package com.inventario.app.modelo;

import com.inventario.app.modelo.excepciones.CantidadInvalidaException;
import com.inventario.app.modelo.excepciones.StockInsuficienteException;
import com.inventario.app.modelo.servicio.Auditable;

import java.util.ArrayList;
import java.util.List;

/**
 * Producto de inventario. Implementa Trasladable (interfaces) y guarda su
 * propio historial de movimientos (collections).
 * Los metodos reabastecer/despachar son synchronized: tema Concurrency,
 * para proteger el stock ante acceso concurrente.
 */
public class Producto implements Trasladable {

    private final String codigo;
    private final String nombre;
    private double stock;
    private final List<Movimiento> movimientos = new ArrayList<>();

    public Producto(String codigo, String nombre, double stockInicial) {
        assert stockInicial >= 0 : "El stock inicial no puede ser negativo";
        this.codigo = codigo;
        this.nombre = nombre;
        this.stock = stockInicial;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public double getStock() {
        return stock;
    }

    public List<Movimiento> getMovimientos() {
        return movimientos;
    }

    @Auditable(motivo = "entrada de stock en producto")
    @Override
    public synchronized boolean reabastecer(double cantidad) {
        if (cantidad <= 0) {
            throw new CantidadInvalidaException("La cantidad a reabastecer debe ser positiva");
        }
        stock += cantidad;
        assert stock > 0 : "El stock debe quedar positivo tras un reabastecimiento";
        return true;
    }

    @Auditable(motivo = "salida de stock en producto")
    @Override
    public synchronized boolean despachar(double cantidad) throws StockInsuficienteException {
        if (cantidad <= 0) {
            throw new CantidadInvalidaException("La cantidad a despachar debe ser positiva");
        }
        if (cantidad > stock) {
            throw new StockInsuficienteException(
                    "Stock insuficiente en producto " + codigo + " (stock=" + stock + ", solicitado=" + cantidad + ")");
        }
        stock -= cantidad;
        return true;
    }

    public void registrarMovimiento(Movimiento movimiento) {
        movimientos.add(movimiento);
    }

    @Override
    public String toString() {
        return "Producto{codigo='" + codigo + "', nombre='" + nombre + "', stock=" + stock + "}";
    }
}

package com.inventario.app.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Representa un movimiento (entrada o salida) sobre un producto.
 * Implementa Serializable: tema Java I/O / Serialization.
 */
public class Movimiento implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final String codigoProducto;
    private final TipoMovimiento tipo;
    private final double cantidad;
    private final double costo;
    private final LocalDateTime fecha;

    // Campo transient: no se serializa, se recalcula si hace falta (tema Serialization).
    private transient String notaTemporal;

    public Movimiento(int id, String codigoProducto, TipoMovimiento tipo, double cantidad, double costo) {
        this.id = id;
        this.codigoProducto = codigoProducto;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.costo = costo;
        this.fecha = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public double getCantidad() {
        return cantidad;
    }

    public double getCosto() {
        return costo;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getNotaTemporal() {
        return notaTemporal;
    }

    public void setNotaTemporal(String notaTemporal) {
        this.notaTemporal = notaTemporal;
    }

    @Override
    public String toString() {
        return "Movimiento{id=" + id + ", producto=" + codigoProducto + ", tipo=" + tipo
                + ", cantidad=" + cantidad + ", costo=" + costo + ", fecha=" + fecha + "}";
    }
}

package com.inventario.app.modelo;

/**
 * Clase abstracta base para los items de catalogo asociados a un producto
 * (informacion adicional de manejo, no el stock en si).
 * Tema: Java OOP Review (herencia, clases abstractas, polimorfismo).
 */
public abstract class ItemCatalogo {

    private final int id;
    private final String nombre;
    private final String codigoProductoAsociado;

    protected ItemCatalogo(int id, String nombre, String codigoProductoAsociado) {
        this.id = id;
        this.nombre = nombre;
        this.codigoProductoAsociado = codigoProductoAsociado;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCodigoProductoAsociado() {
        return codigoProductoAsociado;
    }

    /** Cada item define su propia forma de calcular el costo mensual asociado. */
    public abstract double calcularCostoMensual();

    public abstract String getTipoItem();

    @Override
    public String toString() {
        return getTipoItem() + "{id=" + id + ", nombre='" + nombre + "', costoMensual="
                + calcularCostoMensual() + "}";
    }
}

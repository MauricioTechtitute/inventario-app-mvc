package com.inventario.app.modelo;

/** Promocion sobre un producto: genera un costo mensual fijo (presupuesto repartido + inversion). */
public class ItemPromocion extends ItemCatalogo {

    private final double presupuesto;
    private final double tasaInversion;
    private final int duracionMeses;

    public ItemPromocion(int id, String nombre, String codigoProductoAsociado,
                          double presupuesto, double tasaInversion, int duracionMeses) {
        super(id, nombre, codigoProductoAsociado);
        this.presupuesto = presupuesto;
        this.tasaInversion = tasaInversion;
        this.duracionMeses = duracionMeses;
    }

    public double getPresupuesto() {
        return presupuesto;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    @Override
    public double calcularCostoMensual() {
        // Costo simplificado: presupuesto repartido en el plazo + inversion mensual sobre el total.
        return (presupuesto / duracionMeses) + (presupuesto * tasaInversion);
    }

    @Override
    public String getTipoItem() {
        return "Promocion";
    }
}

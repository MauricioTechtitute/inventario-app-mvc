package com.inventario.app.modelo;

/** Lote de producto: genera un costo mensual de depreciacion sobre su valor. */
public class ItemLote extends ItemCatalogo {

    private final double valorLote;
    private final double tasaDepreciacion;
    private final int diasVencimiento;

    public ItemLote(int id, String nombre, String codigoProductoAsociado, double valorLote, double tasaDepreciacion, int diasVencimiento) {
        super(id, nombre, codigoProductoAsociado);
        this.valorLote = valorLote;
        this.tasaDepreciacion = tasaDepreciacion;
        this.diasVencimiento = diasVencimiento;
    }

    public double getValorLote() {
        return valorLote;
    }

    public int getDiasVencimiento() {
        return diasVencimiento;
    }

    @Override
    public double calcularCostoMensual() {
        return valorLote * tasaDepreciacion;
    }

    @Override
    public String getTipoItem() {
        return "Lote";
    }
}

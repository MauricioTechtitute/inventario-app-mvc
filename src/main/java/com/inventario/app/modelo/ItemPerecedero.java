package com.inventario.app.modelo;

/** Item perecedero: genera un costo fijo de manejo/refrigeracion. */
public class ItemPerecedero extends ItemCatalogo {

    private final double costoManejo;
    private final int diasVidaUtil;

    public ItemPerecedero(int id, String nombre, String codigoProductoAsociado, double costoManejo, int diasVidaUtil) {
        super(id, nombre, codigoProductoAsociado);
        this.costoManejo = costoManejo;
        this.diasVidaUtil = diasVidaUtil;
    }

    public int getDiasVidaUtil() {
        return diasVidaUtil;
    }

    @Override
    public double calcularCostoMensual() {
        return costoManejo;
    }

    @Override
    public String getTipoItem() {
        return "Perecedero";
    }
}

package com.inventario.app.vista;

import com.inventario.app.i18n.Mensajes;
import com.inventario.app.modelo.ItemCatalogo;
import com.inventario.app.modelo.Movimiento;
import com.inventario.app.modelo.TipoMovimiento;
import com.inventario.app.modelo.servicio.AuditorReflexion;

import java.util.List;
import java.util.Map;

/**
 * Capa de Vista (MVC): unico lugar del proyecto que hace System.out.
 * No contiene logica de negocio, solo formatea y muestra lo que el
 * Controlador le entrega, apoyandose en Mensajes para localizacion.
 */
public class VistaConsola {

    private final Mensajes mensajes;

    public VistaConsola(Mensajes mensajes) {
        this.mensajes = mensajes;
    }

    public void mostrarTitulo() {
        System.out.println("=== " + mensajes.get("app.titulo") + " ===");
    }

    public void mostrarMenu() {
        System.out.println(mensajes.get("menu.opciones"));
    }

    public void mostrarLinea(String texto) {
        System.out.println(texto);
    }

    public void mostrarMetodosAuditables(String nombreClase, List<AuditorReflexion.MetodoAuditable> metodos) {
        System.out.println("Metodos auditables en " + nombreClase + ":");
        for (AuditorReflexion.MetodoAuditable m : metodos) {
            System.out.println("  - " + m.nombre() + "() -> " + m.motivo());
        }
    }

    public void mostrarMovimientoFallido(String detalle) {
        System.out.println(mensajes.get("movimiento.fallido", detalle));
    }

    public void mostrarStock(String codigoProducto, double stock) {
        System.out.println(mensajes.get("stock.actual", codigoProducto, stock));
    }

    public void mostrarItemCreado(ItemCatalogo item) {
        System.out.println(mensajes.get("item.creado", item));
    }

    public void mostrarAgrupacionPorTipo(Map<TipoMovimiento, List<Movimiento>> porTipo) {
        System.out.println("Movimientos agrupados por tipo: " + porTipo.keySet());
    }

    public void mostrarTotalCostos(double total) {
        System.out.println("Total costos cobrados: " + total);
    }

    public void mostrarTotalCantidadesParalelo(double total) {
        System.out.println("Total cantidades (parallelStream): " + total);
    }

    public void mostrarCantidadProductos(long total) {
        System.out.println("Productos del almacen (via Spliterator propio): " + total);
    }

    public void mostrarStockTrasConcurrencia(double stock) {
        System.out.println("Stock producto1 tras procesamiento concurrente: " + stock);
    }

    public void mostrarRespaldoGenerado() {
        System.out.println("Extracto y respaldo generados en el directorio de ejecucion.");
    }

    public void mostrarErrorIO(String detalle) {
        System.out.println("No se pudo generar el extracto/respaldo: " + detalle);
    }

    public void mostrarPersistenciaExitosa() {
        System.out.println("Datos guardados correctamente en MySQL (inventario).");
    }

    public void mostrarErrorConexion(String detalle) {
        System.out.println(mensajes.get("error.conexion", detalle));
    }
}
